package com.travel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.travel.entity.po.CityInfo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * Author:Jasenon_ce
 * Date: 2025.05.29/下午4:57
 */
@Mapper
public interface CityInfoMapper extends BaseMapper<CityInfo> {

    List<String> getAllSupportedCities();

}
