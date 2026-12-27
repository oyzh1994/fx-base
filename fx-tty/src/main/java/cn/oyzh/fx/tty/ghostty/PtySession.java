package cn.oyzh.fx.tty.ghostty;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Consumer;

/**
 * PtySession 类。
 *
 * @author oyzh
 * @since 2026-11-11
 */
final class PtySession implements AutoCloseable {

    private static final ExecutorService IO = Executors.newThreadPerTaskExecutor(
            Thread.ofPlatform().daemon().name("ghosttyfx-pty-io-", 0).factory());

    private final BlockingQueue<Command> commands = new ArrayBlockingQueue<>(16_384);
    private final BlockingQueue<ProcessOutput> processOutputs = new ArrayBlockingQueue<>(256);
    private final Consumer<PtySession> processOutputAvailable;
    private final Future<?> ioTask;

    /**
     * 构造PtySession实例
     *
     * @param terminalFactory 终端工厂
     * @param initialColumns initialColumns
     * @param initialRows initialRows
     * @param processOutputAvailable process输出Available
     */
    PtySession(TerminalFactory terminalFactory, int initialColumns, int initialRows, Consumer<PtySession> processOutputAvailable) {
        this.processOutputAvailable = processOutputAvailable;
        ioTask = IO.submit(() -> runProcess(terminalFactory, initialColumns, initialRows));
    }

    @Override
    public void close() {
        ioTask.cancel(true);
    }

    /**
     * 放入命令
     *
     * @param command 命令
     * @throws InterruptedException 异常
     */
    void putCommand(Command command) throws InterruptedException {
        commands.put(command);
    }

    /**
     * 停止输入
     */
    void stopInput() {
        commands.clear();
        commands.add(new Stop());
    }

    /**
     * 轮询ProcessOutputs
     *
     * @return 结果集合
     */
    List<ProcessOutput> pollProcessOutputs() {
        PtySession.ProcessOutput firstOutput = processOutputs.poll();
        if (firstOutput == null) {
            return List.of();
        }

        ArrayList<PtySession.ProcessOutput> outputs = new ArrayList<ProcessOutput>(1 + processOutputs.size());
        outputs.add(firstOutput);
        processOutputs.drainTo(outputs);
        return outputs;
    }

    /**
     * 运行Process
     *
     * @param terminalFactory 终端工厂
     * @param initialColumns initialColumns
     * @param initialRows initialRows
     * @throws Exception 异常
     */
    private Void runProcess(TerminalFactory terminalFactory, int initialColumns, int initialRows) throws Exception {
        try {
            try (Terminal terminal = terminalFactory.open(initialColumns, initialRows)) {
                // output task, no cleanup since we want to emit closed event when the process exits
                Future<Object> outputTask = IO.submit(() -> {
                    try (InputStream input = terminal.output()) {
                        byte[] buffer = new byte[8 * 1024];
                        int read = input.read(buffer);
                        while (read >= 0) {
                            putProcessOutput(new Chunk(Arrays.copyOf(buffer, read)));
                            read = input.read(buffer);
                        }
                    }
                    return null;
                });
                // input task, no cleanup since we want to consume the proc commands even after the process exits
                IO.submit(() -> {
                    try (OutputStream output = terminal.input()) {
                        while (true) {
                            switch (commands.take()) {
                                case WriteInput(byte[] bytes) -> {
                                    try {
                                        output.write(bytes);
                                    } catch (Exception _) {
                                    }
                                }
                                case ResizePty(int columns, int rows, int widthPx, int heightPx) -> {
                                    try {
                                        terminal.resize(columns, rows, widthPx, heightPx);
                                    } catch (Exception _) {
                                    }
                                }
                                case Stop _ -> {
                                    return null;
                                }
                            }
                        }
                    }
                });
                try {
                    outputTask.get();
                } catch (InterruptedException _) {
                    // proceed to closing the terminal
                }
            }
            putProcessOutput(new Closed(new TerminalState.Closed()));
        } catch (Exception e) {
            putProcessOutput(new Closed(new TerminalState.Failed(e)));
        }
        return null;
    }

    /**
     * 放入Process输出
     *
     * @param processOutput process输出
     * @throws InterruptedException 异常
     */
    private void putProcessOutput(ProcessOutput processOutput) throws InterruptedException {
        processOutputs.put(processOutput);
        processOutputAvailable.accept(this);
    }

    sealed interface Command permits WriteInput, ResizePty, Stop {
    }

    record WriteInput(byte[] bytes) implements Command {
    }

    record ResizePty(int columns, int rows, int widthPx, int heightPx) implements Command {
    }

    private record Stop() implements Command {
    }

    sealed interface ProcessOutput permits Chunk, Closed {
    }

    record Chunk(byte[] bytes) implements ProcessOutput {
    }

    record Closed(TerminalState state) implements ProcessOutput {
    }
}
