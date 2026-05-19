package com.fashion.common.dubbo;

import com.fashion.common.R;

/**
 * 用户服务 Dubbo 接口
 * 提供跨服务的用户信息查询能力
 */
public interface UserDubboService {

    /**
     * 根据用户ID获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    R<Object> getUserById(Long userId);

    /**
     * 根据邮箱获取用户信息
     *
     * @param email 邮箱
     * @return 用户信息
     */
    R<Object> getUserByEmail(String email);

    /**
     * 更新用户最后活跃时间
     *
     * @param userId 用户ID
     */
    void updateLastActiveTime(Long userId);

    /**
     * 更新用户积分
     *
     * @param userId 用户ID
     * @param points 积分变化量（可正可负）
     * @return 更新后的积分
     */
    R<Integer> updatePoints(Long userId, Integer points);

    /**
     * 获取用户积分
     *
     * @param userId 用户ID
     * @return 用户积分
     */
    R<Integer> getPoints(Long userId);
}