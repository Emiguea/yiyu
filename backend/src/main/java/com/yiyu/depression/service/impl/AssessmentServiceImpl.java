package com.yiyu.depression.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yiyu.depression.dto.AssessmentSubmitDTO;
import com.yiyu.depression.entity.*;
import com.yiyu.depression.mapper.*;
import com.yiyu.depression.service.AssessmentService;
import com.yiyu.depression.service.UserService;
import com.yiyu.depression.vo.AssessmentResultVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AssessmentServiceImpl extends ServiceImpl<AssessmentRecordMapper, AssessmentRecord> implements AssessmentService {

    @Resource
    private UserService userService;
    
    @Resource
    private OptionMapper optionMapper;
    
    @Resource
    private QuestionMapper questionMapper;
    
    @Resource
    private RiskLevelMapper riskLevelMapper;
    
    @Resource
    private AssessmentAnswerMapper answerMapper;
    
    @Resource
    private DimensionScoreMapper dimensionScoreMapper;
    
    @Resource
    private ScaleMapper scaleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AssessmentResultVO submitAssessment(AssessmentSubmitDTO submitDTO) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("用户未登录");
        }
        
        Long scaleId = submitDTO.getScaleId();
        List<AssessmentSubmitDTO.AnswerDTO> answers = submitDTO.getAnswers();
        
        if (CollUtil.isEmpty(answers)) {
            throw new RuntimeException("答案列表不能为空");
        }
        
        List<Long> optionIds = answers.stream()
                .map(AssessmentSubmitDTO.AnswerDTO::getOptionId)
                .collect(Collectors.toList());
        List<Option> options = optionMapper.selectBatchIds(optionIds);
        Map<Long, Option> optionMap = options.stream()
                .collect(Collectors.toMap(Option::getId, o -> o));
        
        List<Long> questionIds = answers.stream()
                .map(AssessmentSubmitDTO.AnswerDTO::getQuestionId)
                .collect(Collectors.toList());
        List<Question> questions = questionMapper.selectBatchIds(questionIds);
        Map<Long, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getId, q -> q));
        
        int totalScore = 0;
        Map<String, List<Integer>> dimensionScores = new HashMap<>();
        
        for (AssessmentSubmitDTO.AnswerDTO answer : answers) {
            Option option = optionMap.get(answer.getOptionId());
            Question question = questionMap.get(answer.getQuestionId());
            
            if (option != null) {
                totalScore += option.getScore();
                
                String dimension = question != null ? question.getDimension() : "其他";
                dimensionScores.computeIfAbsent(dimension, k -> new ArrayList<>()).add(option.getScore());
            }
        }
        
        RiskLevel riskLevel = riskLevelMapper.selectByScore(scaleId, totalScore);
        if (riskLevel == null) {
            throw new RuntimeException("无法评估风险等级");
        }
        
        AssessmentRecord record = new AssessmentRecord();
        record.setUserId(currentUser.getId());
        record.setScaleId(scaleId);
        record.setTotalScore(totalScore);
        record.setRiskLevelId(riskLevel.getId());
        record.setRiskLevelName(riskLevel.getLevelName());
        record.setAssessmentTime(LocalDateTime.now());
        record.setDuration(submitDTO.getDuration());
        record.setRemark(submitDTO.getRemark());
        save(record);
        
        for (AssessmentSubmitDTO.AnswerDTO answer : answers) {
            Option option = optionMap.get(answer.getOptionId());
            Question question = questionMap.get(answer.getQuestionId());
            
            if (option != null) {
                AssessmentAnswer assessmentAnswer = new AssessmentAnswer();
                assessmentAnswer.setRecordId(record.getId());
                assessmentAnswer.setQuestionId(answer.getQuestionId());
                assessmentAnswer.setOptionId(answer.getOptionId());
                assessmentAnswer.setScore(option.getScore());
                assessmentAnswer.setDimension(question != null ? question.getDimension() : null);
                answerMapper.insert(assessmentAnswer);
            }
        }
        
        List<DimensionScore> dimensionScoreList = new ArrayList<>();
        for (Map.Entry<String, List<Integer>> entry : dimensionScores.entrySet()) {
            String dimension = entry.getKey();
            List<Integer> scores = entry.getValue();
            int dimScore = scores.stream().mapToInt(Integer::intValue).sum();
            
            DimensionScore dimensionScore = new DimensionScore();
            dimensionScore.setRecordId(record.getId());
            dimensionScore.setDimension(dimension);
            dimensionScore.setDimensionName(dimension);
            dimensionScore.setScore(dimScore);
            dimensionScore.setQuestionCount(scores.size());
            dimensionScore.setMaxScore(scores.size() * 3);
            dimensionScoreMapper.insert(dimensionScore);
            dimensionScoreList.add(dimensionScore);
        }
        
        Scale scale = scaleMapper.selectById(scaleId);
        
        AssessmentResultVO resultVO = new AssessmentResultVO();
        resultVO.setRecordId(record.getId());
        resultVO.setTotalScore(totalScore);
        resultVO.setMaxScore(scale != null ? scale.getTotalScore() : 27);
        resultVO.setRiskLevelName(riskLevel.getLevelName());
        resultVO.setRiskLevelCode(riskLevel.getLevelCode());
        resultVO.setColor(riskLevel.getColor());
        resultVO.setDescription(riskLevel.getDescription());
        resultVO.setSuggestion(riskLevel.getSuggestion());
        resultVO.setAssessmentTime(record.getAssessmentTime());
        resultVO.setDimensionScores(dimensionScoreList);
        
        return resultVO;
    }

    @Override
    public AssessmentResultVO getAssessmentResult(Long recordId, Long userId) {
        AssessmentRecord record = getRecordByIdAndUserId(recordId, userId);
        if (record == null) {
            throw new RuntimeException("测评记录不存在或无权访问");
        }
        
        RiskLevel riskLevel = riskLevelMapper.selectById(record.getRiskLevelId());
        if (riskLevel == null) {
            riskLevel = riskLevelMapper.selectByScore(record.getScaleId(), record.getTotalScore());
        }
        
        LambdaQueryWrapper<DimensionScore> dimWrapper = new LambdaQueryWrapper<>();
        dimWrapper.eq(DimensionScore::getRecordId, recordId);
        List<DimensionScore> dimensionScores = dimensionScoreMapper.selectList(dimWrapper);
        
        Scale scale = scaleMapper.selectById(record.getScaleId());
        
        AssessmentResultVO resultVO = new AssessmentResultVO();
        resultVO.setRecordId(record.getId());
        resultVO.setTotalScore(record.getTotalScore());
        resultVO.setMaxScore(scale != null ? scale.getTotalScore() : 27);
        
        if (riskLevel != null) {
            resultVO.setRiskLevelName(riskLevel.getLevelName());
            resultVO.setRiskLevelCode(riskLevel.getLevelCode());
            resultVO.setColor(riskLevel.getColor());
            resultVO.setDescription(riskLevel.getDescription());
            resultVO.setSuggestion(riskLevel.getSuggestion());
        }
        
        resultVO.setAssessmentTime(record.getAssessmentTime());
        resultVO.setDimensionScores(dimensionScores);
        
        return resultVO;
    }
    
    @Override
    public AssessmentRecord getRecordByIdAndUserId(Long recordId, Long userId) {
        LambdaQueryWrapper<AssessmentRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssessmentRecord::getId, recordId)
                .eq(AssessmentRecord::getUserId, userId);
        return getOne(wrapper);
    }

    @Override
    public Page<AssessmentRecord> getUserAssessmentPage(Long userId, Integer pageNum, Integer pageSize) {
        Page<AssessmentRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<AssessmentRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssessmentRecord::getUserId, userId)
                .orderByDesc(AssessmentRecord::getAssessmentTime);
        return page(page, wrapper);
    }

    @Override
    public List<AssessmentRecord> getUserAssessmentHistory(Long userId) {
        LambdaQueryWrapper<AssessmentRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssessmentRecord::getUserId, userId)
                .orderByDesc(AssessmentRecord::getAssessmentTime);
        return list(wrapper);
    }

    @Override
    public Map<String, Object> getTrendAnalysis(Long userId, Long scaleId) {
        LambdaQueryWrapper<AssessmentRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssessmentRecord::getUserId, userId);
        if (scaleId != null) {
            wrapper.eq(AssessmentRecord::getScaleId, scaleId);
        }
        wrapper.orderByAsc(AssessmentRecord::getAssessmentTime);
        
        List<AssessmentRecord> records = list(wrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalCount", records.size());
        
        List<Map<String, Object>> trendData = new ArrayList<>();
        for (AssessmentRecord record : records) {
            Map<String, Object> item = new HashMap<>();
            item.put("date", record.getAssessmentTime().toLocalDate().toString());
            item.put("time", record.getAssessmentTime().toLocalTime().toString());
            item.put("score", record.getTotalScore());
            item.put("riskLevel", record.getRiskLevelName());
            item.put("recordId", record.getId());
            trendData.add(item);
        }
        result.put("trendData", trendData);
        
        if (!records.isEmpty()) {
            AssessmentRecord latest = records.get(records.size() - 1);
            result.put("latestScore", latest.getTotalScore());
            result.put("latestRiskLevel", latest.getRiskLevelName());
            result.put("latestAssessmentTime", latest.getAssessmentTime());
            
            if (records.size() > 1) {
                AssessmentRecord previous = records.get(records.size() - 2);
                int scoreChange = latest.getTotalScore() - previous.getTotalScore();
                result.put("scoreChange", scoreChange);
                result.put("scoreChangeDirection", scoreChange < 0 ? "down" : scoreChange > 0 ? "up" : "same");
            }
        }
        
        Map<String, Long> riskLevelCount = records.stream()
                .collect(Collectors.groupingBy(
                        AssessmentRecord::getRiskLevelName,
                        Collectors.counting()
                ));
        result.put("riskLevelDistribution", riskLevelCount);
        
        return result;
    }
}
