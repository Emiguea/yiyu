package com.yiyu.depression.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yiyu.depression.entity.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface QuestionMapper extends BaseMapper<Question> {
    
    List<Question> selectByScaleIdWithOptions(@Param("scaleId") Long scaleId);
}
