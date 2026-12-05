package com.tangluobo.rdp4j;

import com.tangluobo.rdp4j.State;

import java.io.IOException;

public interface CacheBackend {
	/**
	 * 启动
	 *
	 * @param state 状态
	 */
	void start(com.tangluobo.rdp4j.State state);
	
	/**
	 * 初始化
	 *
	 * @param cache_id 缓存标识
	 * @return 是否满足条件
	 */
	boolean init(int cache_id);

	/**
	 * 判断是否pstcacheputbitmap
	 *
	 * @param state 状态
	 * @param cache_id 缓存标识
	 * @param cache_idx 缓存idx
	 * @param bitmap_id bitmap标识
	 * @param width 宽度
	 * @param height 高度
	 * @param length 长度
	 * @param data 数据
	 * @return 是否满足条件
	 * @throws IOException 异常
	 */
	boolean pstcache_put_bitmap(State state, int cache_id, int cache_idx, byte[] bitmap_id, int width, int height, int length,
                                byte[] data) throws IOException;

	/**
	 * 判断是否为PERSISTENT
	 *
	 * @param id 标识
	 * @return 是否满足条件
	 */
	boolean IS_PERSISTENT(int id);

	/**
	 * 执行touchBitmap处理
	 *
	 * @param cache_id 缓存标识
	 * @param cache_idx 缓存idx
	 * @param stamp 参数
	 */
	void touchBitmap(int cache_id, int cache_idx, int stamp);

	/**
	 * 获取下一个Seq
	 *
	 * @return 处理结果
	 */
	int nextSeq();
}
