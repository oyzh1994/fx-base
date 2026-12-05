package cn.oyzh.fx.tty.zmodem;

import cn.oyzh.common.file.FileUtil;
import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.NumberUtil;
import cn.oyzh.fx.plus.chooser.DirChooserHelper;
import cn.oyzh.fx.plus.chooser.FXChooser;
import cn.oyzh.fx.plus.chooser.FileChooserHelper;
import cn.oyzh.fx.plus.information.MessageBox;
import cn.oyzh.fx.plus.window.StageManager;
import cn.oyzh.i18n.I18nHelper;
import com.jediterm.terminal.Terminal;
import org.apache.commons.net.io.CopyStreamEvent;
import org.apache.commons.net.io.CopyStreamListener;
import zmodem.FileCopyStreamEvent;
import zmodem.ZModem;
import zmodem.util.CustomFile;
import zmodem.util.EmptyFileAdapter;
import zmodem.util.FileAdapter;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.BufferUnderflowException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/**
 * ZModem处理器，负责接收（sz）或发送（rz）文件，并在终端上刷新传输进度。
 *
 * <p>刷新进度只依赖 {@link TtyZModemTerminal}，不直接依赖 JediTerm 或 Ghostty。</p>
 *
 * @author oyzh
 * @since 2026-07-06
 */
public class TtyZModemProcessor implements CopyStreamListener {

    /** 如果为 true 表示是接收（sz）文件 */
    private final boolean sz;

    /** ZModem 协议对象 */
    private final ZModem zmodem;

    /** 上次刷新进度的时间戳 */
    private long lastRefreshTime;

    /** 终端效果适配器，用于输出进度 */
    private final TtyZModemTerminal terminal;

    /** 接收文件保存目录提供者，测试时可注入 */
    private final Supplier<FileAdapter> receiveSupplier;

    /** 发送文件列表提供者，测试时可注入 */
    private final Supplier<List<FileAdapter>> sendSupplier;

    /**
     * 构造 ZModem 处理器，根据帧数据判断本次为接收还是发送。
     *
     * @param frame     ZModem 帧数据
     * @param input     输入流
     * @param output    输出流
     * @param terminal  终端对象
     */
    public TtyZModemProcessor(byte[] frame, InputStream input, OutputStream output, TtyZModemTerminal terminal) {
        this(frame, input, output, terminal, null, null);
    }

    /**
     * 构造 ZModem 处理器（兼容旧版 JediTerm 终端对象）。
     *
     * @param frame     ZModem 帧数据
     * @param input     输入流
     * @param output    输出流
     * @param terminal  JediTerm 终端对象
     * @deprecated 使用 {@link #TtyZModemProcessor(byte[], InputStream, OutputStream, TtyZModemTerminal)}
     */
    @Deprecated
    public TtyZModemProcessor(byte[] frame, InputStream input, OutputStream output, Terminal terminal) {
        this(frame, input, output, TtyZModemTerminal.ofJediTerm(terminal), null, null);
    }

    /**
     * 构造 ZModem 处理器，允许注入文件提供者以便自动化测试。
     *
     * @param frame           ZModem 帧数据
     * @param input           输入流
     * @param output          输出流
     * @param terminal        终端对象
     * @param receiveSupplier 接收文件保存目录提供者
     * @param sendSupplier    发送文件列表提供者
     */
    TtyZModemProcessor(byte[] frame, InputStream input, OutputStream output, TtyZModemTerminal terminal,
                       Supplier<FileAdapter> receiveSupplier, Supplier<List<FileAdapter>> sendSupplier) {
        // sz: * * 0x18 B 0 0
        // rz: * * 0x18 B 0 1
        this.sz = TtyZModemDetectingInputStream.isReceiveRequest(frame);
        this.terminal = terminal != null ? terminal : TtyZModemTerminal.noop();
        this.receiveSupplier = receiveSupplier;
        this.sendSupplier = sendSupplier;
        TtyZModemInputStream in = new TtyZModemInputStream(input, frame);
        this.zmodem = new ZModem(in, output);
    }

    /**
     * 构造 ZModem 处理器（兼容旧版 JediTerm 终端对象）。
     *
     * @param frame           ZModem 帧数据
     * @param input           输入流
     * @param output          输出流
     * @param terminal        JediTerm 终端对象
     * @param receiveSupplier 接收文件保存目录提供者
     * @param sendSupplier    发送文件列表提供者
     * @deprecated 使用 {@link #TtyZModemProcessor(byte[], InputStream, OutputStream, TtyZModemTerminal, Supplier, Supplier)}
     */
    @Deprecated
    TtyZModemProcessor(byte[] frame, InputStream input, OutputStream output, Terminal terminal,
                       Supplier<FileAdapter> receiveSupplier, Supplier<List<FileAdapter>> sendSupplier) {
        this(frame, input, output, TtyZModemTerminal.ofJediTerm(terminal), receiveSupplier, sendSupplier);
    }

    /**
     * 处理文件传输，接收模式下接收文件，否则发送文件。
     */
    public void process() {
        try {
            if (this.sz) {
                this.receive();
            } else {
                this.send();
            }
        } catch (BufferUnderflowException ex) {
            // 远端中止或连接被切断时协议包会不完整，这种情况只记录日志，不再弹出错误窗口。
            JulLog.warn("ZModem数据不完整，传输已中止", ex);
        } catch (Exception ex) {
            // 取消传输时底层流可能因远端退出而抛出异常，不属于需要提示用户的错误。
            if (this.isCancelled()) {
                return;
            }
            ex.printStackTrace();
            MessageBox.exception(ex, StageManager.getFrontWindow());
        }
    }

    /**
     * 接收文件，由用户选择保存目录。
     *
     * @throws IOException IO 异常
     */
    private void receive() throws IOException {
        Supplier<FileAdapter> supplier = this.receiveSupplier != null ? this.receiveSupplier : () -> {
            File file = this.openDirDialog();
            if (file != null) {
                FileUtil.forceMkdir(file);
            }
            return file == null ? EmptyFileAdapter.INSTANCE : new CustomFile(file);
        };
        this.zmodem.receive(supplier, this);
    }

    /**
     * 发送文件，由用户选择待发送的文件。
     *
     * @throws Exception 异常
     */
    private void send() throws Exception {
        Supplier<List<FileAdapter>> supplier = this.sendSupplier != null ? this.sendSupplier : () -> {
            List<FileAdapter> files = new ArrayList<>();
            List<File> fileList = this.openFileDialog();
            for (File file : fileList) {
                files.add(new CustomFile(file));
            }
            return files;
        };
        this.zmodem.send(supplier, this);
    }

    /**
     * 当前文件索引
     */
    private int curIndex = -1;

    /**
     * 在终端上刷新文件传输进度。
     *
     * @param event 文件传输事件
     * @throws IOException IO 异常
     */
    private void refreshProgress(FileCopyStreamEvent event) throws IOException {
        // 文件索引变化，则换行
        if (this.curIndex != event.getIndex()) {
            this.curIndex = event.getIndex();
            this.terminal.nextLine();
        }
        // 是否跳过
        boolean skip = event.isSkip();
        // 文件总数
        long total = Math.max(event.getIndex(), event.getRemaining() + event.getIndex());
        StringBuilder sb = new StringBuilder();

        // 文件索引
        sb.append("\t");
        sb.append(event.getIndex());
        sb.append("/");
        sb.append(total);

        // 文件名
        sb.append("\t");
        sb.append(event.getFilename());

        // 文件大小
        sb.append("\t");
        sb.append(event.getBytesTransferred()).append("/").append(event.getTotalBytesTransferred());
        // 当前传输是否完成
        boolean completed = false;
        // 是否全部结束了
        boolean allFinished;
        // 处理进度
        sb.append("\t");
        if (skip) {// 跳过
            sb.append(I18nHelper.skip());
            allFinished = event.getIndex() == total;
        } else {// 进度
            completed = event.getBytesTransferred() >= event.getTotalBytesTransferred();
            double rate = event.getTotalBytesTransferred() > 0
                    ? (event.getBytesTransferred() * 1.0 / event.getTotalBytesTransferred()) * 100.0 : 0.0;
            sb.append(NumberUtil.scale(rate, 2)).append('%');
            allFinished = completed && event.getIndex() >= total;
        }

        // 刷新屏幕
        long now = System.currentTimeMillis();
        // 达到刷新阈值或当前文件传输完成或跳过，则执行刷新
        if (now - this.lastRefreshTime > 200 || completed || skip || allFinished) {
            this.lastRefreshTime = now;
            this.terminal.saveCursor();
            this.terminal.clearLine();
            this.terminal.writeCharacters(sb.toString());
            this.terminal.restoreCursor();
        }
        if (allFinished) {
            this.terminal.nextLine();
        }
    }

    /**
     * 弹出文件选择器，选择待发送的文件。
     *
     * @return 选中的文件列表
     */
    private List<File> openFileDialog() {
        CompletableFuture<List<File>> future = new CompletableFuture<>();
        try {
            List<File> files = FileChooserHelper.chooseMultiple(
                    I18nHelper.pleaseChooseFile(),
                    FXChooser.allExtensionFilter(),
                    StageManager.getFrontWindow()
            );
            future.complete(files);
            return future.get();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return Collections.emptyList();
    }

    /**
     * 弹出目录选择器，选择接收文件的保存目录。
     *
     * @return 选中的目录
     */
    private File openDirDialog() {
        CompletableFuture<File> future = new CompletableFuture<>();
        try {
            File file = DirChooserHelper.chooseDownload(I18nHelper.pleaseChooseDir());
            future.complete(file);
            return future.get();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    @Override
    public void bytesTransferred(CopyStreamEvent event) {
        if (event instanceof FileCopyStreamEvent) {
            try {
                this.refreshProgress((FileCopyStreamEvent) event);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public void bytesTransferred(long totalBytesTransferred, int bytesTransferred, long streamSize) {
    }

    /**
     * 取消文件传输。
     *
     * @throws IOException IO 异常
     */
    public void cancel() throws IOException {
        this.zmodem.cancel();
    }

    /**
     * 判断是否为Cancelled
     *
     * @return 是否满足条件
     */
    public boolean isCancelled() {
        return this.zmodem.isCancelled();
    }
}
