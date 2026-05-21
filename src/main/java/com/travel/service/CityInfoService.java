package com.travel.service;

import com.travel.entity.po.CityInfo;

import java.util.List;

/**
 * Author:Jasenon_ce
 * Date: 2025.05.29/下午4:58
 */
public interface CityInfoService {

    List<String> getAllSupportedCities();

    boolean insert(CityInfo cityInfo);

    CityInfo getCityInfoByCityName(String cityName);

}
