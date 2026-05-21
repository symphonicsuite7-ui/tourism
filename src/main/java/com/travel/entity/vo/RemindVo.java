package com.travel.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 提醒VO对象
 * 用于向前端返回提醒数据
 */
@Data
@NoArgsConstructor
@ApiModel(description = "提醒信息")
public class RemindVo {
    
    @ApiModelProperty("提醒ID")
    private Integer id;
    
    @ApiModelProperty("用户ID")
    private Integer userId;
    
    @ApiModelProperty("提醒内容")
    private String content;
    
    @ApiModelProperty("提醒日期")
    private LocalDate time;
} 