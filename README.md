# 抑郁自查系统

一个基于 Spring Boot + Vue.js 的心理健康测评系统，采用专业的 PHQ-9 抑郁症筛查量表，提供标准化的在线测评、多维度评分计算和风险等级自动判定功能。

## 技术栈

### 后端
- **Spring Boot 2.7.x** - 核心框架
- **MyBatis-Plus** - 持久层框架
- **Spring Security** - 安全认证
- **JWT** - Token 认证
- **MySQL** - 数据库
- **Druid** - 数据库连接池

### 前端
- **Vue.js 2.x** - 前端框架
- **Element UI** - UI 组件库
- **Vue Router** - 路由管理
- **Vuex** - 状态管理
- **Axios** - HTTP 客户端
- **ECharts** - 图表库

## 核心功能

1. **标准化量表在线答题**
   - 采用 PHQ-9 抑郁症筛查量表
   - 支持逐题答题，进度显示
   - 答案即时保存

2. **多维度评分计算**
   - 自动计算总分
   - 按维度（情绪、睡眠、精力等）分项统计
   - 详细的维度得分展示

3. **风险等级自动判定**
   - 五级风险等级：无抑郁、轻度抑郁、中度抑郁、中重度抑郁、重度抑郁
   - 基于 PHQ-9 标准评分规则
   - 提供专业的健康建议

4. **历史测评趋势对比**
   - 测评记录分页查询
   - ECharts 趋势图展示
   - 风险等级分布统计
   - 与上次测评对比分析

## 项目结构

```
yiyu/
├── backend/                    # 后端项目
│   ├── src/main/
│   │   ├── java/com/yiyu/depression/
│   │   │   ├── common/         # 通用类
│   │   │   ├── config/         # 配置类
│   │   │   ├── controller/     # 控制器
│   │   │   ├── dto/            # 数据传输对象
│   │   │   ├── entity/         # 实体类
│   │   │   ├── exception/      # 异常处理
│   │   │   ├── mapper/         # Mapper 接口
│   │   │   ├── security/       # 安全认证
│   │   │   ├── service/        # 服务层
│   │   │   ├── util/           # 工具类
│   │   │   └── vo/             # 视图对象
│   │   └── resources/
│   │       ├── mapper/         # MyBatis XML
│   │       └── application.yml # 配置文件
│   └── pom.xml
├── database/                   # 数据库脚本
│   ├── schema.sql             # 表结构
│   └── data.sql               # 初始化数据
└── frontend/                   # 前端项目
    ├── public/
    ├── src/
    │   ├── api/               # API 接口
    │   ├── assets/styles/     # 样式文件
    │   ├── components/        # 公共组件
    │   ├── router/            # 路由配置
    │   ├── store/             # 状态管理
    │   ├── utils/             # 工具函数
    │   ├── views/             # 页面组件
    │   ├── App.vue
    │   └── main.js
    ├── package.json
    └── vue.config.js
```

## 快速开始

### 环境要求

- JDK 1.8+
- Node.js 14+
- MySQL 5.7+
- Maven 3.6+

### 步骤 1：初始化数据库

```bash
# 登录 MySQL
mysql -u root -p

# 执行数据库脚本
source /path/to/yiyu/database/schema.sql
source /path/to/yiyu/database/data.sql
```

或者使用 MySQL 客户端工具导入 `database/` 目录下的 SQL 文件。

### 步骤 2：配置数据库连接

修改 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/depression_check?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root      # 改为你的用户名
    password: root      # 改为你的密码
```

### 步骤 3：启动后端服务

```bash
cd backend

# 使用 Maven 启动
mvn spring-boot:run

# 或先打包再运行
mvn clean package
java -jar target/depression-check-1.0.0.jar
```

后端服务将在 `http://localhost:8080` 启动。

### 步骤 4：启动前端服务

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run serve
```

前端服务将在 `http://localhost:3000` 启动。

### 步骤 5：访问应用

打开浏览器访问：`http://localhost:3000`

## API 接口

### 认证接口
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册
- `GET /api/auth/info` - 获取用户信息
- `PUT /api/auth/info` - 更新用户信息

### 量表接口
- `GET /api/scales/list` - 获取量表列表
- `GET /api/scales/detail/{id}` - 获取量表详情
- `GET /api/scales/{scaleId}/questions` - 获取量表题目

### 测评接口
- `POST /api/assessment/submit` - 提交测评
- `GET /api/assessment/result/{recordId}` - 获取测评结果
- `GET /api/assessment/history` - 获取历史记录（分页）
- `GET /api/assessment/history/all` - 获取所有历史记录
- `GET /api/assessment/trend` - 获取趋势分析

## 数据库表结构

| 表名 | 说明 |
|------|------|
| users | 用户表 |
| scales | 量表表 |
| questions | 题目表 |
| options | 选项表 |
| risk_levels | 风险等级配置表 |
| assessment_records | 测评记录表 |
| assessment_answers | 测评答案明细表 |
| dimension_scores | 维度评分表 |

## 风险等级说明

| 等级 | 分数范围 | 说明 |
|------|----------|------|
| 无抑郁 | 0-4 | 目前没有明显的抑郁症状 |
| 轻度抑郁 | 5-9 | 存在轻度抑郁症状，建议关注 |
| 中度抑郁 | 10-14 | 存在中度抑郁症状，建议寻求帮助 |
| 中重度抑郁 | 15-19 | 存在中重度抑郁症状，强烈建议就医 |
| 重度抑郁 | 20-27 | 存在重度抑郁症状，需立即寻求专业帮助 |

## 注意事项

⚠️ **重要声明**：本系统仅供自我评估参考，不能替代专业诊断。如果您或您身边的人存在抑郁症状，请及时寻求专业心理医生或精神科医生的帮助。

## 许可证

本项目仅供学习和研究使用。
