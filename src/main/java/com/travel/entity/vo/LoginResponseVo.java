package com.travel.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "登录响应DTO")
public class LoginResponseVo {
    @ApiModelProperty("用户名")
    private String username;
    
    @ApiModelProperty("JWT令牌")
    private String token;
} 