package com.travel.service;

import com.travel.entity.dto.UserUpdateDTO;
import com.travel.entity.vo.UserVo;
import com.travel.result.PageResult;

/**
 * @Author:Jasenon_ce
 * @Date: 2025/03/13/下午3:15
 */
public interface UserService {
    PageResult<UserVo> getUsers(Integer pageNum, Integer pageSize);
    
    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param userUpdateDTO 用户更新信息
     * @return 更新后的用户信息
     */
    UserVo updateUserInfo(Long userId, UserUpdateDTO userUpdateDTO);
}
