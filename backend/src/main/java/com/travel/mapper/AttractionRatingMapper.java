package com.travel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.travel.entity.AttractionRating;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AttractionRatingMapper extends BaseMapper<AttractionRating> {

    @Select("SELECT COALESCE(AVG(score), 0) FROM attraction_ratings WHERE attraction_id = #{attractionId}")
    Double selectAvgScoreByAttractionId(Long attractionId);
}
