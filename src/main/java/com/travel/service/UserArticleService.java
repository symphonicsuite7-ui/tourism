package com.travel.service;

import com.travel.entity.po.UserArticle;

/**
 * Author:Jasenon_ce
 * Date: 2025.04.19/下午4:34
 */
public interface UserArticleService {

    void insert(UserArticle userArticle);

    boolean delete(Long articleId, Long userId);

    void like(Long articleId);

    void top(Long articleId, Boolean isTop);
}
