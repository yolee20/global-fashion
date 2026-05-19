package com.fashion.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fashion.common.enums.BusinessCode;
import com.fashion.common.exception.BusinessException;
import com.fashion.common.security.JwtTool;
import com.fashion.user.dto.request.LoginRequest;
import com.fashion.user.dto.request.RegisterRequest;
import com.fashion.user.dto.request.UpdateUserRequest;
import com.fashion.user.dto.response.AuthResponse;
import com.fashion.user.dto.response.UserResponse;
import com.fashion.user.entity.User;
import com.fashion.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService extends ServiceImpl<UserMapper, User> {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtTool jwtTool;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String USER_CACHE_KEY = "user:cache:";
    private static final String TOKEN_BLACKLIST_KEY = "token:blacklist:";

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, request.getEmail());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(BusinessCode.USER_EMAIL_EXISTS);
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName());
        user.setCountry(request.getCountry());
        user.setLanguage(request.getLanguage());
        user.setPoints(0);
        user.setVipLevel((byte) 0);

        userMapper.insert(user);
        log.info("用户注册成功: userId={}, email={}", user.getId(), user.getEmail());

        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = findByEmail(request.getEmail());
        if (user == null) {
            throw new BusinessException(BusinessCode.USER_EMAIL_NOT_EXISTS);
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(BusinessCode.USER_PASSWORD_ERROR);
        }

        user.setLastActiveTime(java.time.LocalDateTime.now());
        userMapper.updateById(user);
        log.info("用户登录成功: userId={}, email={}", user.getId(), user.getEmail());

        return buildAuthResponse(user);
    }

    public UserResponse getUserInfo(Long userId) {
        String cacheKey = USER_CACHE_KEY + userId;
        UserResponse cached = (UserResponse) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(BusinessCode.USER_NOT_FOUND);
        }

        UserResponse response = convertToResponse(user);
        redisTemplate.opsForValue().set(cacheKey, response, 30, TimeUnit.MINUTES);
        return response;
    }

    @Transactional
    public UserResponse updateUserInfo(Long userId, UpdateUserRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(BusinessCode.USER_NOT_FOUND);
        }

        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getBodyType() != null) {
            user.setBodyType(request.getBodyType());
        }
        if (request.getSkinTone() != null) {
            user.setSkinTone(request.getSkinTone());
        }
        if (request.getStylePreferences() != null) {
            user.setStylePreferences(request.getStylePreferences());
        }

        userMapper.updateById(user);
        redisTemplate.delete(USER_CACHE_KEY + userId);
        log.info("用户信息更新成功: userId={}", userId);

        return convertToResponse(user);
    }

    public void logout(String token) {
        redisTemplate.opsForValue().set(TOKEN_BLACKLIST_KEY + token, "1", 24, TimeUnit.HOURS);
        log.info("用户登出成功: token={}", token.substring(0, Math.min(20, token.length())));
    }

    public User findByEmail(String email) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        return userMapper.selectOne(wrapper);
    }

    public boolean isTokenBlacklisted(String token) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(TOKEN_BLACKLIST_KEY + token));
    }

    private AuthResponse buildAuthResponse(User user) {
        String accessToken = jwtTool.generateToken(user.getId(), user.getEmail());
        String refreshToken = jwtTool.generateRefreshToken(user.getId());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(86400L)
                .user(convertToResponse(user))
                .build();
    }

    private UserResponse convertToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .avatarUrl(user.getAvatarUrl())
                .phone(user.getPhone())
                .country(user.getCountry())
                .language(user.getLanguage())
                .bodyType(user.getBodyType())
                .skinTone(user.getSkinTone())
                .stylePreferences(user.getStylePreferences())
                .points(user.getPoints())
                .vipLevel(user.getVipLevel())
                .lastActiveTime(user.getLastActiveTime())
                .createTime(user.getCreateTime())
                .build();
    }
}
