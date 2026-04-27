package com.yiyu.depression.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yiyu.depression.entity.Question;
import com.yiyu.depression.entity.Scale;
import com.yiyu.depression.mapper.QuestionMapper;
import com.yiyu.depression.mapper.ScaleMapper;
import com.yiyu.depression.service.ScaleService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class ScaleServiceImpl extends ServiceImpl<ScaleMapper, Scale> implements ScaleService {

    @Resource
    private QuestionMapper questionMapper;

    @Override
    public List<Scale> getEnabledScales() {
        LambdaQueryWrapper<Scale> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Scale::getStatus, 1)
                .orderByAsc(Scale::getId);
        return list(wrapper);
    }

    @Override
    public Scale getScaleByCode(String code) {
        LambdaQueryWrapper<Scale> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Scale::getScaleCode, code)
                .eq(Scale::getStatus, 1);
        return getOne(wrapper);
    }

    @Override
    public List<Question> getQuestionsWithOptions(Long scaleId) {
        return questionMapper.selectByScaleIdWithOptions(scaleId);
    }
}
