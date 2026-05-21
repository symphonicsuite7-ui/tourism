package com.travel.service;

import com.travel.entity.po.UserComment;

import java.util.List;

/**
 * Author:Jasenon_ce
 * Date: 2025.04.19/下午4:35
 */
public interface UserCommentService {

    void insert(UserComment userComment);

    boolean delete(Long id);

}
