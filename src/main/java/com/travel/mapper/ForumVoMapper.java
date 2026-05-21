package com.travel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.travel.entity.vo.ForumVo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * Author:Jasenon_ce
 * Date: 2025.04.19/下午4:12
 */
@Mapper
public interface ForumVoMapper {

    List<ForumVo> getAllArticle();

}
