package com.cccccl.example.common.service;

import com.cccccl.example.common.model.User;

/**
 * 用户服务
 */
public interface UserService {

    /**
     * 获取用户
     *
     * @param user
     * @return
     */
    User getUser(User user);

    /**
     * 获取数字
     * @return
     */
    default double getNum() {
        return 1.0;
    }
}

