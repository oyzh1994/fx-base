package com.tangluobo.rdp4j.rdp5.display;

import com.tangluobo.rdp4j.Packet;

public class MonitorLayout {
	public final static int ORIENTATION_LANDSCAPE = 0;
	public final static int ORIENTATION_LANDSCAPE_FLIPPED = 180;
	public final static int ORIENTATION_PORTRAIT = 90;
	public final static int ORIENTATION_PORTRAIT_FLIPPED = 270;
	private int desktopScale = 100;
	private int deviceScale = 100;
	private int height;
	private int left;
	private int orientation = ORIENTATION_LANDSCAPE;
	private int physicalHeight;
	private int physicalWidth;
	private boolean primary;
	private int top;
	private int width;

	/**
	 * 构造MonitorLayout实例
	 *
	 * @param primary 参数
	 * @param left 参数
	 * @param top 参数
	 * @param width 宽度
	 * @param height 高度
	 */
	public MonitorLayout(boolean primary, int left, int top, int width, int height) {
		super();
		this.primary = primary;
		this.left = left;
		this.top = top;
		this.width = width;
		this.height = height;
	}

	/**
	 * 获取区域
	 *
	 * @return 获取到的区域
	 */
	public long getArea() {
		return width * height;
	}

	/**
	 * 获取DesktopScale
	 *
	 * @return 获取到的DesktopScale
	 */
	public int getDesktopScale() {
		return desktopScale;
	}

	/**
	 * 获取DeviceScale
	 *
	 * @return 获取到的DeviceScale
	 */
	public int getDeviceScale() {
		return deviceScale;
	}

	/**
	 * 获取高度
	 *
	 * @return 获取到的高度
	 */
	public int getHeight() {
		return height;
	}

	/**
	 * 获取Left
	 *
	 * @return 获取到的Left
	 */
	public int getLeft() {
		return left;
	}

	/**
	 * 获取Orientation
	 *
	 * @return 获取到的Orientation
	 */
	public int getOrientation() {
		return orientation;
	}

	/**
	 * 获取Physical高度
	 *
	 * @return 获取到的Physical高度
	 */
	public int getPhysicalHeight() {
		return physicalHeight;
	}

	/**
	 * 获取Physical宽度
	 *
	 * @return 获取到的Physical宽度
	 */
	public int getPhysicalWidth() {
		return physicalWidth;
	}

	/**
	 * 获取Top
	 *
	 * @return 获取到的Top
	 */
	public int getTop() {
		return top;
	}

	/**
	 * 获取宽度
	 *
	 * @return 获取到的宽度
	 */
	public int getWidth() {
		return width;
	}

	/**
	 * 判断是否为Primary
	 *
	 * @return 是否满足条件
	 */
	public boolean isPrimary() {
		return primary;
	}

	/**
	 * 设置DesktopScale
	 *
	 * @param desktopScale desktopScale
	 */
	public void setDesktopScale(int desktopScale) {
		this.desktopScale = desktopScale;
	}

	/**
	 * 设置DeviceScale
	 *
	 * @param deviceScale deviceScale
	 */
	public void setDeviceScale(int deviceScale) {
		this.deviceScale = deviceScale;
	}

	/**
	 * 设置高度
	 *
	 * @param height 高度
	 */
	public void setHeight(int height) {
		this.height = height;
	}

	/**
	 * 设置Left
	 *
	 * @param left 参数
	 */
	public void setLeft(int left) {
		this.left = left;
	}

	/**
	 * 设置Orientation
	 *
	 * @param orientation 参数
	 */
	public void setOrientation(int orientation) {
		this.orientation = orientation;
	}

	/**
	 * 设置Physical高度
	 *
	 * @param physicalHeight physical高度
	 */
	public void setPhysicalHeight(int physicalHeight) {
		this.physicalHeight = physicalHeight;
	}

	/**
	 * 设置Physical宽度
	 *
	 * @param physicalWidth physical宽度
	 */
	public void setPhysicalWidth(int physicalWidth) {
		this.physicalWidth = physicalWidth;
	}

	/**
	 * 设置Primary
	 *
	 * @param primary 参数
	 */
	public void setPrimary(boolean primary) {
		this.primary = primary;
	}

	/**
	 * 设置Top
	 *
	 * @param top 参数
	 */
	public void setTop(int top) {
		this.top = top;
	}

	/**
	 * 设置宽度
	 *
	 * @param width 宽度
	 */
	public void setWidth(int width) {
		this.width = width;
	}

	/**
	 * 执行写入器处理
	 *
	 * @param p 参数
	 */
	public void writer(Packet p) {
		p.setLittleEndian32(left);
		p.setLittleEndian32(top);
		p.setLittleEndian32(width);
		p.setLittleEndian32(height);
		p.setLittleEndian32(physicalWidth);
		p.setLittleEndian32(physicalHeight);
		p.setLittleEndian32(orientation);
		p.setLittleEndian32(desktopScale);
		p.setLittleEndian32(deviceScale);
	}
}
