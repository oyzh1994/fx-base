package zmodem.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public interface FileAdapter {
    /**
     * 获取名称
     *
     * @return 获取到的名称
     */
    public String getName();

    /**
     * 获取输入流
     *
     * @return 获取到的输入流
     * @throws IOException 异常
     */
    public InputStream getInputStream() throws IOException;

    /**
     * 获取输出流
     *
     * @return 获取到的输出流
     * @throws IOException 异常
     */
    public OutputStream getOutputStream() throws IOException;

    /**
     * 获取输出流
     *
     * @param append 参数
     * @return 获取到的输出流
     * @throws IOException 异常
     */
    public OutputStream getOutputStream(boolean append) throws IOException;

    /**
     * 获取子级
     *
     * @param name 名称
     * @return 获取到的子级
     */
    public FileAdapter getChild(String name);

    /**
     * 获取长度
     *
     * @return 处理结果
     */
    public long length();

    /**
     * 判断是否为目录
     *
     * @return 是否满足条件
     */
    public boolean isDirectory();

    /**
     * 判断是否exists
     *
     * @return 是否满足条件
     */
    public boolean exists();

    /**
     * 转换为字符串
     *
     * @return 结果字符串
     */
    public String toString();
}
