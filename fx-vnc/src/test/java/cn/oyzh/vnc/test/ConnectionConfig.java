// Copyright (C) 2010 - 2014 GlavSoft LLC.
// All rights reserved.
//
// -----------------------------------------------------------------------
// This file is part of the TightVNC software.  Please visit our Web site:
//
//                       http://www.tightvnc.com/
//
// This program is free software; you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by
// the Free Software Foundation; either version 2 of the License, or
// (at your option) any later version.
//
// This program is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License along
// with this program; if not, write to the Free Software Foundation, Inc.,
// 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301 USA.
// -----------------------------------------------------------------------
//
package cn.oyzh.vnc.test;

import java.net.Proxy;

/**
 * VNC 连接配置参数，替代 Termora 插件的 Kotlin 数据类 Host。
 *
 * @author oyzh
 * @since 2026-07-18
 */
public class ConnectionConfig {

    private String host;
    private int port;
    private String password;
    private String encoding;
    private Proxy.Type proxyType;
    private String proxyHost;
    private int proxyPort;
    private String proxyUsername;
    private String proxyPassword;

    /**
     * 构造ConnectionConfig实例
     */
    public ConnectionConfig() {
        this.host = "";
        this.port = 5900;
        this.password = "";
        this.encoding = "ISO-8859-1";
        this.proxyType = Proxy.Type.DIRECT;
        this.proxyHost = "";
        this.proxyPort = 1080;
        this.proxyUsername = "";
        this.proxyPassword = "";
    }

    /**
     * 获取主机
     *
     * @return 获取到的主机
     */
    public String getHost() {
        return host;
    }

    /**
     * 设置主机
     *
     * @param host 主机
     */
    public void setHost(String host) {
        this.host = host;
    }

    /**
     * 获取端口
     *
     * @return 获取到的端口
     */
    public int getPort() {
        return port;
    }

    /**
     * 设置端口
     *
     * @param port 端口
     */
    public void setPort(int port) {
        this.port = port;
    }

    /**
     * 获取密码
     *
     * @return 获取到的密码
     */
    public String getPassword() {
        return password;
    }

    /**
     * 设置密码
     *
     * @param password 密码
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * 获取编码
     *
     * @return 获取到的编码
     */
    public String getEncoding() {
        return encoding;
    }

    /**
     * 设置编码
     *
     * @param encoding 编码
     */
    public void setEncoding(String encoding) {
        this.encoding = encoding;
    }

    /**
     * 获取Proxy类型
     *
     * @return 获取到的Proxy类型
     */
    public Proxy.Type getProxyType() {
        return proxyType;
    }

    /**
     * 设置Proxy类型
     *
     * @param proxyType proxy类型
     */
    public void setProxyType(Proxy.Type proxyType) {
        this.proxyType = proxyType;
    }

    /**
     * 获取Proxy主机
     *
     * @return 获取到的Proxy主机
     */
    public String getProxyHost() {
        return proxyHost;
    }

    /**
     * 设置Proxy主机
     *
     * @param proxyHost proxy主机
     */
    public void setProxyHost(String proxyHost) {
        this.proxyHost = proxyHost;
    }

    /**
     * 获取Proxy端口
     *
     * @return 获取到的Proxy端口
     */
    public int getProxyPort() {
        return proxyPort;
    }

    /**
     * 设置Proxy端口
     *
     * @param proxyPort proxy端口
     */
    public void setProxyPort(int proxyPort) {
        this.proxyPort = proxyPort;
    }

    /**
     * 获取ProxyUsername
     *
     * @return 获取到的ProxyUsername
     */
    public String getProxyUsername() {
        return proxyUsername;
    }

    /**
     * 设置ProxyUsername
     *
     * @param proxyUsername proxyUsername
     */
    public void setProxyUsername(String proxyUsername) {
        this.proxyUsername = proxyUsername;
    }

    /**
     * 获取Proxy密码
     *
     * @return 获取到的Proxy密码
     */
    public String getProxyPassword() {
        return proxyPassword;
    }

    /**
     * 设置Proxy密码
     *
     * @param proxyPassword proxy密码
     */
    public void setProxyPassword(String proxyPassword) {
        this.proxyPassword = proxyPassword;
    }
}
