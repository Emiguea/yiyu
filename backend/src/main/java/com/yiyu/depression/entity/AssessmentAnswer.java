package com.yiyu.depression.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("assessment_answers")
public class AssessmentAnswer implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long recordId;
    
    private Long questionId;
    
    private Long optionId;
    
    private Integer score;
    
    private String dimension;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
}
