package com.travel.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Author:Jasenon_ce
 * Date: 2025.05.29/下午4:53
 */
@TableName("city_info")
@Data
@NoArgsConstructor
@JsonNaming(value = PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CityInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String cityName;

    private String notice;

    private String custom;

    private String overview;

}
