-- 抑郁自查系统数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS depression_check DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE depression_check;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
    nickname VARCHAR(50) COMMENT '昵称',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    gender TINYINT COMMENT '性别：0-未知，1-男，2-女',
    age INT COMMENT '年龄',
    avatar VARCHAR(255) COMMENT '头像URL',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 量表表
CREATE TABLE IF NOT EXISTS scales (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '量表ID',
    scale_name VARCHAR(100) NOT NULL COMMENT '量表名称',
    scale_code VARCHAR(50) NOT NULL UNIQUE COMMENT '量表编码',
    description TEXT COMMENT '量表描述',
    version VARCHAR(20) COMMENT '版本',
    question_count INT NOT NULL COMMENT '题目数量',
    total_score INT NOT NULL COMMENT '总分',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='量表表';

-- 题目表
CREATE TABLE IF NOT EXISTS questions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '题目ID',
    scale_id BIGINT NOT NULL COMMENT '所属量表ID',
    question_no INT NOT NULL COMMENT '题目序号',
    question_text TEXT NOT NULL COMMENT '题目内容',
    question_type TINYINT DEFAULT 1 COMMENT '题目类型：1-单选题',
    dimension VARCHAR(50) COMMENT '维度分类（如：情绪、睡眠等）',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    INDEX idx_scale_id (scale_id),
    FOREIGN KEY (scale_id) REFERENCES scales(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目表';

-- 选项表
CREATE TABLE IF NOT EXISTS options (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '选项ID',
    question_id BIGINT NOT NULL COMMENT '所属题目ID',
    option_no INT NOT NULL COMMENT '选项序号',
    option_text VARCHAR(255) NOT NULL COMMENT '选项内容',
    score INT NOT NULL COMMENT '选项分值',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    INDEX idx_question_id (question_id),
    FOREIGN KEY (question_id) REFERENCES questions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选项表';

-- 风险等级配置表
CREATE TABLE IF NOT EXISTS risk_levels (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '等级ID',
    scale_id BIGINT NOT NULL COMMENT '所属量表ID',
    level_name VARCHAR(50) NOT NULL COMMENT '等级名称',
    level_code VARCHAR(20) NOT NULL COMMENT '等级编码',
    min_score INT NOT NULL COMMENT '最低分数',
    max_score INT NOT NULL COMMENT '最高分数',
    color VARCHAR(20) COMMENT '标识颜色',
    description TEXT COMMENT '等级描述',
    suggestion TEXT COMMENT '建议',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    INDEX idx_scale_id (scale_id),
    FOREIGN KEY (scale_id) REFERENCES scales(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风险等级配置表';

-- 测评记录表
CREATE TABLE IF NOT EXISTS assessment_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    scale_id BIGINT NOT NULL COMMENT '量表ID',
    total_score INT NOT NULL COMMENT '总分',
    risk_level_id BIGINT COMMENT '风险等级ID',
    risk_level_name VARCHAR(50) COMMENT '风险等级名称',
    assessment_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '测评时间',
    duration INT COMMENT '答题时长（秒）',
    remark TEXT COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    INDEX idx_user_id (user_id),
    INDEX idx_scale_id (scale_id),
    INDEX idx_assessment_time (assessment_time),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (scale_id) REFERENCES scales(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测评记录表';

-- 测评答案明细表
CREATE TABLE IF NOT EXISTS assessment_answers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '答案ID',
    record_id BIGINT NOT NULL COMMENT '测评记录ID',
    question_id BIGINT NOT NULL COMMENT '题目ID',
    option_id BIGINT NOT NULL COMMENT '选项ID',
    score INT NOT NULL COMMENT '得分',
    dimension VARCHAR(50) COMMENT '维度',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_record_id (record_id),
    INDEX idx_question_id (question_id),
    FOREIGN KEY (record_id) REFERENCES assessment_records(id),
    FOREIGN KEY (question_id) REFERENCES questions(id),
    FOREIGN KEY (option_id) REFERENCES options(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测评答案明细表';

-- 维度评分表
CREATE TABLE IF NOT EXISTS dimension_scores (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    record_id BIGINT NOT NULL COMMENT '测评记录ID',
    dimension VARCHAR(50) NOT NULL COMMENT '维度名称',
    dimension_name VARCHAR(100) COMMENT '维度显示名称',
    score INT NOT NULL COMMENT '得分',
    question_count INT NOT NULL COMMENT '题目数量',
    max_score INT NOT NULL COMMENT '该维度满分',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_record_id (record_id),
    FOREIGN KEY (record_id) REFERENCES assessment_records(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维度评分表';
