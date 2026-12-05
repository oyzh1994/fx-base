package cn.oyzh.fx.xserver.test;

import cn.oyzh.fx.xserver.Main;

import java.io.IOException;

/**
 *
 * @author oyzh
 * @since 2026-10-16
 */
public class XServerTest {

    /**
     * 程序入口
     *
     * @throws IOException 异常
     */
    public static void main() throws IOException {
        String[] args_single = new String[]{"--display", "10", "--glx", "--single-window", "--geometry", "1300x800", "--log-requests"};
        String[] args_vnc = new String[]{"--display", "10", "--backend", "vnc", "--vnc-password", "123456", "--glx", "--geometry", "1300x800", "--log-requests"};
        String[] args_standard = new String[]{"--display", "10", "--glx", "--log-requests"};
        Main.main(args_standard);
    }
}
