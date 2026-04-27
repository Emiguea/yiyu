package com.yiyu.depression.vo;

import com.yiyu.depression.entity.DimensionScore;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AssessmentResultVO implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Long recordId;
    private Integer totalScore;
    private Integer maxScore;
    private String riskLevelName;
    private String riskLevelCode;
    private String color;
    private String description;
    private String suggestion;
    private LocalDateTime assessmentTime;
    private List<DimensionScore> dimensionScores;
}
