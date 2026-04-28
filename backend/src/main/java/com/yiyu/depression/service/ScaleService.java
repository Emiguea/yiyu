package com.yiyu.depression.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yiyu.depression.entity.Question;
import com.yiyu.depression.entity.Scale;

import java.util.List;

public interface ScaleService extends IService<Scale> {
    
    List<Scale> getEnabledScales();
    
    Scale getScaleByCode(String code);
    
    List<Question> getQuestionsWithOptions(Long scaleId);
}
