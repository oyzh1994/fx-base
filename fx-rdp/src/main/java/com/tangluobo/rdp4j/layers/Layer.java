package com.tangluobo.rdp4j.layers;

public interface Layer<P extends Layer<?>> {
	/**
	 * 获取父级
	 *
	 * @return 获取到的父级
	 */
	P getParent();
}
