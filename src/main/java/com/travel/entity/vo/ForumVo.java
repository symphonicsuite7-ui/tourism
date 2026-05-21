package com.travel.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;


@Data
//@NoArgsConstructor
/**
 * Author:Jasenon_ce
 * Date: 2025.04.19/下午3:06
 */
public class ForumVo {

    private Integer id;

    private String firstName;

    private String lastName;

    private String avatarUrl;

    private String title;

    // 富文本信息
    private String richContent;

    // 点赞数
    private Integer likeCount;

    private Date createTime;

    private Integer category;

    // 是否置顶
    private boolean isTop;

}
