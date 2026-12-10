package com.ticketseckill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ticketseckill.dto.LoginFormDTO;
import com.ticketseckill.dto.Result;
import com.ticketseckill.entity.User;

import javax.servlet.http.HttpSession;

/**
 * 用户服务接口
 */
public interface IUserService extends IService<User> {

    Result sendCode(String phone, HttpSession session);

    Result login(LoginFormDTO loginForm, HttpSession session);

}
