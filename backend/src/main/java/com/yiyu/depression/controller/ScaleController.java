package com.yiyu.depression.controller;

import com.yiyu.depression.common.Result;
import com.yiyu.depression.entity.Question;
import com.yiyu.depression.entity.Scale;
import com.yiyu.depression.service.ScaleService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/scales")
public class ScaleController {

    @Resource
    private ScaleService scaleService;

    @GetMapping("/list")
    public Result<List<Scale>> list() {
        List<Scale> scales = scaleService.getEnabledScales();
        return Result.success(scales);
    }

    @GetMapping("/detail/{id}")
    public Result<Scale> detail(@PathVariable Long id) {
        Scale scale = scaleService.getById(id);
        if (scale == null || scale.getStatus() != 1) {
            return Result.error("量表不存在或已禁用");
        }
        return Result.success(scale);
    }

    @GetMapping("/{scaleId}/questions")
    public Result<List<Question>> getQuestions(@PathVariable Long scaleId) {
        List<Question> questions = scaleService.getQuestionsWithOptions(scaleId);
        return Result.success(questions);
    }

    @GetMapping("/code/{code}")
    public Result<Scale> getByCode(@PathVariable String code) {
        Scale scale = scaleService.getScaleByCode(code);
        if (scale == null) {
            return Result.error("量表不存在");
        }
        return Result.success(scale);
    }
}
