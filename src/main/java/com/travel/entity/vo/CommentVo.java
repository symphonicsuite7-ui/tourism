package com.travel.entity.vo;

import lombok.Data;

import java.sql.Date;


@Data
/**
 * Author:Jasenon_ce
 * Date: 2025.04.22/下午1:01
 */
public class CommentVo {

    private Integer articleId;

    private String firstName;

    private String lastName;

    private String avatarUrl;

    private String content;

    private Date createTime;

}
