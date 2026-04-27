-- 抑郁自查系统数据初始化脚本
-- 使用PHQ-9抑郁症筛查量表

USE depression_check;

-- 插入PHQ-9量表
INSERT INTO scales (scale_name, scale_code, description, version, question_count, total_score, status) 
VALUES ('患者健康问卷-9项 (PHQ-9)', 'PHQ9', 'PHQ-9是一个简短的自我报告问卷，用于筛查、诊断、监测和测量抑郁症的严重程度。它由9个项目组成，对应DSM-IV抑郁症诊断标准的9个症状。', '1.0', 9, 27, 1);

-- 获取量表ID
SET @scale_id = LAST_INSERT_ID();

-- 插入PHQ-9题目
INSERT INTO questions (scale_id, question_no, question_text, question_type, dimension, sort_order) VALUES
(@scale_id, 1, '做事时提不起劲或没有兴趣', 1, '兴趣减退', 1),
(@scale_id, 2, '感到心情低落、沮丧或绝望', 1, '情绪低落', 2),
(@scale_id, 3, '入睡困难、易醒或睡眠过多', 1, '睡眠障碍', 3),
(@scale_id, 4, '感觉疲倦或没有活力', 1, '精力缺乏', 4),
(@scale_id, 5, '食欲不振或吃太多', 1, '食欲改变', 5),
(@scale_id, 6, '觉得自己很糟——或觉得自己很失败，让自己或家人失望', 1, '自我评价', 6),
(@scale_id, 7, '对事物专注有困难，例如看报纸或看电视', 1, '注意力', 7),
(@scale_id, 8, '动作或说话速度缓慢到别人可以察觉？或相反——变得比平日更加烦躁或坐立不安、动来动去', 1, '精神运动', 8),
(@scale_id, 9, '有不如死掉或用某种方式伤害自己的念头', 1, '消极意念', 9);

-- 获取题目ID并插入选项
-- 题目1选项
SET @q1_id = (SELECT id FROM questions WHERE scale_id = @scale_id AND question_no = 1);
INSERT INTO options (question_id, option_no, option_text, score, sort_order) VALUES
(@q1_id, 1, '完全不会', 0, 1),
(@q1_id, 2, '几天', 1, 2),
(@q1_id, 3, '一半以上的天数', 2, 3),
(@q1_id, 4, '几乎每天', 3, 4);

-- 题目2选项
SET @q2_id = (SELECT id FROM questions WHERE scale_id = @scale_id AND question_no = 2);
INSERT INTO options (question_id, option_no, option_text, score, sort_order) VALUES
(@q2_id, 1, '完全不会', 0, 1),
(@q2_id, 2, '几天', 1, 2),
(@q2_id, 3, '一半以上的天数', 2, 3),
(@q2_id, 4, '几乎每天', 3, 4);

-- 题目3选项
SET @q3_id = (SELECT id FROM questions WHERE scale_id = @scale_id AND question_no = 3);
INSERT INTO options (question_id, option_no, option_text, score, sort_order) VALUES
(@q3_id, 1, '完全不会', 0, 1),
(@q3_id, 2, '几天', 1, 2),
(@q3_id, 3, '一半以上的天数', 2, 3),
(@q3_id, 4, '几乎每天', 3, 4);

-- 题目4选项
SET @q4_id = (SELECT id FROM questions WHERE scale_id = @scale_id AND question_no = 4);
INSERT INTO options (question_id, option_no, option_text, score, sort_order) VALUES
(@q4_id, 1, '完全不会', 0, 1),
(@q4_id, 2, '几天', 1, 2),
(@q4_id, 3, '一半以上的天数', 2, 3),
(@q4_id, 4, '几乎每天', 3, 4);

-- 题目5选项
SET @q5_id = (SELECT id FROM questions WHERE scale_id = @scale_id AND question_no = 5);
INSERT INTO options (question_id, option_no, option_text, score, sort_order) VALUES
(@q5_id, 1, '完全不会', 0, 1),
(@q5_id, 2, '几天', 1, 2),
(@q5_id, 3, '一半以上的天数', 2, 3),
(@q5_id, 4, '几乎每天', 3, 4);

-- 题目6选项
SET @q6_id = (SELECT id FROM questions WHERE scale_id = @scale_id AND question_no = 6);
INSERT INTO options (question_id, option_no, option_text, score, sort_order) VALUES
(@q6_id, 1, '完全不会', 0, 1),
(@q6_id, 2, '几天', 1, 2),
(@q6_id, 3, '一半以上的天数', 2, 3),
(@q6_id, 4, '几乎每天', 3, 4);

-- 题目7选项
SET @q7_id = (SELECT id FROM questions WHERE scale_id = @scale_id AND question_no = 7);
INSERT INTO options (question_id, option_no, option_text, score, sort_order) VALUES
(@q7_id, 1, '完全不会', 0, 1),
(@q7_id, 2, '几天', 1, 2),
(@q7_id, 3, '一半以上的天数', 2, 3),
(@q7_id, 4, '几乎每天', 3, 4);

-- 题目8选项
SET @q8_id = (SELECT id FROM questions WHERE scale_id = @scale_id AND question_no = 8);
INSERT INTO options (question_id, option_no, option_text, score, sort_order) VALUES
(@q8_id, 1, '完全不会', 0, 1),
(@q8_id, 2, '几天', 1, 2),
(@q8_id, 3, '一半以上的天数', 2, 3),
(@q8_id, 4, '几乎每天', 3, 4);

-- 题目9选项
SET @q9_id = (SELECT id FROM questions WHERE scale_id = @scale_id AND question_no = 9);
INSERT INTO options (question_id, option_no, option_text, score, sort_order) VALUES
(@q9_id, 1, '完全不会', 0, 1),
(@q9_id, 2, '几天', 1, 2),
(@q9_id, 3, '一半以上的天数', 2, 3),
(@q9_id, 4, '几乎每天', 3, 4);

-- 插入风险等级配置（PHQ-9标准评分）
INSERT INTO risk_levels (scale_id, level_name, level_code, min_score, max_score, color, description, suggestion, sort_order) VALUES
(@scale_id, '无抑郁', 'NONE', 0, 4, '#52c41a', '您的测试结果显示目前没有明显的抑郁症状。', '建议您保持良好的生活习惯，定期进行自我评估。', 1),
(@scale_id, '轻度抑郁', 'MILD', 5, 9, '#faad14', '您的测试结果显示存在轻度抑郁症状。', '建议您关注自己的情绪变化，可以尝试一些放松技巧，如深呼吸、冥想或轻度运动。如果症状持续，请考虑咨询专业人士。', 2),
(@scale_id, '中度抑郁', 'MODERATE', 10, 14, '#fa8c16', '您的测试结果显示存在中度抑郁症状。', '建议您及时寻求专业帮助，可以咨询心理医生或心理咨询师。同时，保持规律的作息和适度的运动，与亲友分享您的感受。', 3),
(@scale_id, '中重度抑郁', 'MODERATE_SEVERE', 15, 19, '#fa541c', '您的测试结果显示存在中重度抑郁症状。', '强烈建议您尽快寻求专业医疗帮助。请不要独自面对这些困难，及时联系心理医生或精神科医生进行评估和治疗。', 4),
(@scale_id, '重度抑郁', 'SEVERE', 20, 27, '#f5222d', '您的测试结果显示存在重度抑郁症状。', '紧急建议：请立即寻求专业医疗帮助。如果您有伤害自己的想法，请立即联系危机干预热线或前往医院急诊科。您并不孤单，请相信专业的帮助可以改善您的状况。', 5);
