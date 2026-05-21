package com.travel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.travel.entity.vo.CommentVo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


/**
 * Author:Jasenon_ce
 * Date: 2025.04.22/下午1:04
 */
@Mapper
public interface CommentVoMapper {

    List<CommentVo> getCommentByArticleId(Integer articleId);

}
