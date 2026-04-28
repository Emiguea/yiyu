package com.yiyu.depression.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yiyu.depression.dto.AssessmentSubmitDTO;
import com.yiyu.depression.entity.AssessmentRecord;
import com.yiyu.depression.vo.AssessmentResultVO;

import java.util.List;
import java.util.Map;

public interface AssessmentService extends IService<AssessmentRecord> {
    
    AssessmentResultVO submitAssessment(AssessmentSubmitDTO submitDTO);
    
    AssessmentResultVO getAssessmentResult(Long recordId, Long userId);
    
    AssessmentRecord getRecordByIdAndUserId(Long recordId, Long userId);
    
    Page<AssessmentRecord> getUserAssessmentPage(Long userId, Integer pageNum, Integer pageSize);
    
    List<AssessmentRecord> getUserAssessmentHistory(Long userId);
    
    Map<String, Object> getTrendAnalysis(Long userId, Long scaleId);
}
