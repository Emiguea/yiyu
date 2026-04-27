package com.yiyu.depression.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yiyu.depression.common.PageResult;
import com.yiyu.depression.common.Result;
import com.yiyu.depression.dto.AssessmentSubmitDTO;
import com.yiyu.depression.entity.AssessmentRecord;
import com.yiyu.depression.service.AssessmentService;
import com.yiyu.depression.service.UserService;
import com.yiyu.depression.vo.AssessmentResultVO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assessment")
@PreAuthorize("isAuthenticated()")
public class AssessmentController {

    @Resource
    private AssessmentService assessmentService;
    
    @Resource
    private UserService userService;

    @PostMapping("/submit")
    public Result<AssessmentResultVO> submit(@Validated @RequestBody AssessmentSubmitDTO submitDTO) {
        AssessmentResultVO result = assessmentService.submitAssessment(submitDTO);
        return Result.success("测评完成", result);
    }

    @GetMapping("/result/{recordId}")
    public Result<AssessmentResultVO> getResult(@PathVariable Long recordId) {
        AssessmentResultVO result = assessmentService.getAssessmentResult(recordId);
        return Result.success(result);
    }

    @GetMapping("/history")
    public Result<PageResult<AssessmentRecord>> getHistory(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = userService.getCurrentUser().getId();
        Page<AssessmentRecord> page = assessmentService.getUserAssessmentPage(userId, pageNum, pageSize);
        
        PageResult<AssessmentRecord> pageResult = new PageResult<>();
        pageResult.setRecords(page.getRecords());
        pageResult.setTotal(page.getTotal());
        pageResult.setSize(page.getSize());
        pageResult.setCurrent(page.getCurrent());
        pageResult.setPages(page.getPages());
        
        return Result.success(pageResult);
    }

    @GetMapping("/history/all")
    public Result<List<AssessmentRecord>> getAllHistory() {
        Long userId = userService.getCurrentUser().getId();
        List<AssessmentRecord> records = assessmentService.getUserAssessmentHistory(userId);
        return Result.success(records);
    }

    @GetMapping("/trend")
    public Result<Map<String, Object>> getTrend(
            @RequestParam(required = false) Long scaleId) {
        Long userId = userService.getCurrentUser().getId();
        Map<String, Object> trend = assessmentService.getTrendAnalysis(userId, scaleId);
        return Result.success(trend);
    }

    @GetMapping("/record/{id}")
    public Result<AssessmentRecord> getRecord(@PathVariable Long id) {
        AssessmentRecord record = assessmentService.getById(id);
        if (record == null) {
            return Result.error("记录不存在");
        }
        Long userId = userService.getCurrentUser().getId();
        if (!record.getUserId().equals(userId)) {
            return Result.error("无权访问该记录");
        }
        return Result.success(record);
    }
}
