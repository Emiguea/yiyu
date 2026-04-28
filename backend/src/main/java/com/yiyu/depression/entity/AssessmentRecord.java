package com.yiyu.depression.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("assessment_records")
public class AssessmentRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private Long scaleId;
    
    private Integer totalScore;
    
    private Long riskLevelId;
    
    private String riskLevelName;
    
    private LocalDateTime assessmentTime;
    
    private Integer duration;
    
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(exist = false)
    private RiskLevel riskLevel;
    
    @TableField(exist = false)
    private List<DimensionScore> dimensionScores;
    
    @TableField(exist = false)
    private Scale scale;
}
