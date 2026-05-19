package com.fashion.user.service.impl;

import com.fashion.common.R;
import com.fashion.common.dubbo.UserDubboService;
import com.fashion.user.entity.User;
import com.fashion.user.mapper.UserMapper;
import com.fashion.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

/**
 * 用户服务 Dubbo 实现
 * 提供跨服务的用户信息查询能力
 */
@Slf4j
@DubboService
@RequiredArgsConstructor
public class UserDubboServiceImpl implements UserDubboService {

    private final UserMapper userMapper;
    private final UserService userService;

    @Override
    public R<Object> getUserById(Long userId) {
        log.info("Dubbo调用: 根据ID获取用户信息, userId={}", userId);
        User user = userMapper.selectById(userId);
        if (user != null) {
            return R.ok(user);
        }
        return R.fail("用户不存在");
    }

    @Override
    public R<Object> getUserByEmail(String email) {
        log.info("Dubbo调用: 根据邮箱获取用户信息, email={}", email);
        User user = userMapper.selectOne(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.<User>query()
                .eq(User::getEmail, email));
        if (user != null) {
            return R.ok(user);
        }
        return R.fail("用户不存在");
    }

    @Override
    public void updateLastActiveTime(Long userId) {
        log.info("Dubbo调用: 更新用户最后活跃时间, userId={}", userId);
        userService.updateLastActiveTime(userId);
    }

    @Override
    public R<Integer> updatePoints(Long userId, Integer points) {
        log.info("Dubbo调用: 更新用户积分, userId={}, points={}", userId, points);
        User user = userMapper.selectById(userId);
        if (user == null) {
            return R.fail("用户不存在");
        }
        user.setPoints(user.getPoints() + points);
        userMapper.updateById(user);
        return R.ok(user.getPoints());
    }

    @Override
    public R<Integer> getPoints(Long userId) {
        log.info("Dubbo调用: 获取用户积分, userId={}", userId);
        User user = userMapper.selectById(userId);
        if (user != null) {
            return R.ok(user.getPoints());
        }
        return R.fail("用户不存在");
    }
}