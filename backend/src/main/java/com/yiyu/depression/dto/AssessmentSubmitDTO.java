package com.yiyu.depression.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class AssessmentSubmitDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @NotNull(message = "量表ID不能为空")
    private Long scaleId;
    
    @NotEmpty(message = "答案列表不能为空")
    private List<AnswerDTO> answers;
    
    private Integer duration;
    
    private String remark;
    
    @Data
    public static class AnswerDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private Long questionId;
        private Long optionId;
    }
}
