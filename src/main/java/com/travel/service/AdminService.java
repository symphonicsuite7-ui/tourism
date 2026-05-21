package com.travel.service;

import com.travel.entity.dto.LoginRequestDTO;
import com.travel.entity.vo.LoginResponseVo;

public interface AdminService {
    /**
     * 管理员登录
     * @param loginRequestDTO 登录请求参数
     * @return 登录结果
     */
    LoginResponseVo login(LoginRequestDTO loginRequestDTO);
} 