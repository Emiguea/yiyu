package com.yiyu.depression.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yiyu.depression.entity.RiskLevel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RiskLevelMapper extends BaseMapper<RiskLevel> {
    
    RiskLevel selectByScore(@Param("scaleId") Long scaleId, @Param("score") Integer score);
}
