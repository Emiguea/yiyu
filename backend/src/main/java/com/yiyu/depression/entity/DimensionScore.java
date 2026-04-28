package com.yiyu.depression.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("dimension_scores")
public class DimensionScore implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long recordId;
    
    private String dimension;
    
    private String dimensionName;
    
    private Integer score;
    
    private Integer questionCount;
    
    private Integer maxScore;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(exist = false)
    private Double percentage;
}
