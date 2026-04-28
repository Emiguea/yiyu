<template>
  <Layout>
    <div class="assessment-page">
      <div class="container">
        <div class="assessment-card">
          <template v-if="!started">
            <div class="welcome-section text-center">
              <i class="el-icon-s-opportunity welcome-icon"></i>
              <h2 class="welcome-title">心理测评</h2>
              <p class="welcome-desc">
                请仔细阅读每个问题，根据您最近两周的实际情况，选择最符合您的选项。
                答案没有对错之分，只需真实反映您的感受。
              </p>
              
              <div class="scale-info" v-if="currentScale">
                <el-card>
                  <div slot="header">
                    <span>{{ currentScale.scaleName }}</span>
                  </div>
                  <p><strong>题目数量：</strong>{{ currentScale.questionCount }}题</p>
                  <p><strong>预计用时：</strong>约5-10分钟</p>
                  <p><strong>量表描述：</strong>{{ currentScale.description }}</p>
                </el-card>
              </div>
              
              <el-button 
                type="primary" 
                size="large"
                :loading="loading"
                @click="startAssessment"
                style="margin-top: 30px"
              >
                开始测评
              </el-button>
            </div>
          </template>
          
          <template v-else-if="!finished">
            <div class="progress-section">
              <el-progress 
                :percentage="progressPercentage" 
                :text-inside="true"
                :stroke-width="20"
              ></el-progress>
              <p class="progress-text">第 {{ currentIndex + 1 }} 题 / 共 {{ questions.length }} 题</p>
            </div>
            
            <div class="question-section">
              <h3 class="question-text">
                <span class="question-number">{{ currentIndex + 1 }}.</span>
                {{ currentQuestion.questionText }}
              </h3>
              
              <div class="dimension-tag" v-if="currentQuestion.dimension">
                <el-tag size="small" type="info">{{ currentQuestion.dimension }}</el-tag>
              </div>
              
              <el-radio-group 
                v-model="answers[currentQuestion.id]"
                class="options-group"
              >
                <el-radio 
                  v-for="option in currentQuestion.options" 
                  :key="option.id" 
                  :label="option.id"
                  class="option-item"
                >
                  <span class="option-label">{{ option.optionNo }}.</span>
                  <span class="option-text">{{ option.optionText }}</span>
                  <span class="option-score">({{ option.score }}分)</span>
                </el-radio>
              </el-radio-group>
            </div>
            
            <div class="nav-section">
              <el-button 
                @click="prevQuestion"
                :disabled="currentIndex === 0"
              >
                <i class="el-icon-arrow-left"></i>
                上一题
              </el-button>
              <el-button 
                type="primary"
                @click="nextQuestion"
                v-if="currentIndex < questions.length - 1"
                :disabled="!answers[currentQuestion.id]"
              >
                下一题
                <i class="el-icon-arrow-right"></i>
              </el-button>
              <el-button 
                type="success"
                @click="submitAssessment"
                v-else
                :loading="submitting"
              >
                <i class="el-icon-check"></i>
                提交测评
              </el-button>
            </div>
          </template>
        </div>
      </div>
    </div>
  </Layout>
</template>

<script>
import Layout from '@/components/Layout.vue'
import { getScaleList, getQuestions } from '@/api/scale'
import { submitAssessment } from '@/api/assessment'

export default {
  name: 'Assessment',
  components: { Layout },
  data() {
    return {
      loading: false,
      submitting: false,
      started: false,
      finished: false,
      scales: [],
      currentScale: null,
      questions: [],
      currentIndex: 0,
      answers: {},
      startTime: null
    }
  },
  computed: {
    currentQuestion() {
      return this.questions[this.currentIndex] || {}
    },
    progressPercentage() {
      return Math.round(((this.currentIndex + 1) / this.questions.length) * 100)
    }
  },
  created() {
    this.loadScales()
  },
  methods: {
    loadScales() {
      this.loading = true
      getScaleList()
        .then(res => {
          this.scales = res.data
          if (this.scales.length > 0) {
            const scaleId = this.$route.query.scaleId
            if (scaleId) {
              this.currentScale = this.scales.find(s => s.id === Number(scaleId)) || this.scales[0]
            } else {
              this.currentScale = this.scales[0]
            }
          }
        })
        .finally(() => {
          this.loading = false
        })
    },
    startAssessment() {
      if (!this.currentScale) {
        this.$message.error('请选择测评量表')
        return
      }
      
      this.loading = true
      getQuestions(this.currentScale.id)
        .then(res => {
          this.questions = res.data
          this.answers = {}
          this.currentIndex = 0
          this.started = true
          this.startTime = Date.now()
        })
        .catch(() => {
          this.$message.error('加载题目失败')
        })
        .finally(() => {
          this.loading = false
        })
    },
    prevQuestion() {
      if (this.currentIndex > 0) {
        this.currentIndex--
      }
    },
    nextQuestion() {
      if (!this.answers[this.currentQuestion.id]) {
        this.$message.warning('请选择一个选项')
        return
      }
      if (this.currentIndex < this.questions.length - 1) {
        this.currentIndex++
      }
    },
    submitAssessment() {
      const unanswered = this.questions.filter(q => !this.answers[q.id])
      if (unanswered.length > 0) {
        this.$message.warning(`还有 ${unanswered.length} 题未作答`)
        const firstUnanswered = this.questions.findIndex(q => !this.answers[q.id])
        if (firstUnanswered !== -1) {
          this.currentIndex = firstUnanswered
        }
        return
      }
      
      this.$confirm('确定提交测评吗？提交后将无法修改。', '确认提交', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.doSubmit()
      }).catch(() => {})
    },
    doSubmit() {
      this.submitting = true
      
      const answerList = this.questions.map(q => ({
        questionId: q.id,
        optionId: this.answers[q.id]
      }))
      
      const duration = this.startTime ? Math.round((Date.now() - this.startTime) / 1000) : null
      
      const submitData = {
        scaleId: this.currentScale.id,
        answers: answerList,
        duration: duration
      }
      
      submitAssessment(submitData)
        .then(res => {
          this.finished = true
          this.$message.success('测评完成')
          this.$router.push(`/result/${res.data.recordId}`)
        })
        .catch(() => {
          this.submitting = false
        })
    }
  }
}
</script>

<style lang="less" scoped>
.assessment-page {
  .assessment-card {
    max-width: 800px;
    margin: 0 auto;
    background: #fff;
    border-radius: 12px;
    padding: 40px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  }
  
  .welcome-section {
    .welcome-icon {
      font-size: 64px;
      color: #409EFF;
      margin-bottom: 20px;
    }
    
    .welcome-title {
      font-size: 28px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 16px;
    }
    
    .welcome-desc {
      font-size: 16px;
      color: #606266;
      line-height: 1.8;
      margin-bottom: 30px;
    }
    
    .scale-info {
      text-align: left;
      max-width: 500px;
      margin: 0 auto;
    }
  }
  
  .progress-section {
    margin-bottom: 40px;
    
    .progress-text {
      text-align: center;
      margin-top: 12px;
      color: #606266;
      font-size: 14px;
    }
  }
  
  .question-section {
    margin-bottom: 40px;
    
    .question-text {
      font-size: 20px;
      font-weight: 500;
      color: #303133;
      line-height: 1.6;
      margin-bottom: 16px;
      
      .question-number {
        color: #409EFF;
      }
    }
    
    .dimension-tag {
      margin-bottom: 24px;
    }
    
    .options-group {
      display: flex;
      flex-direction: column;
      gap: 12px;
      
      .option-item {
        padding: 16px 20px;
        background: #f5f7fa;
        border-radius: 8px;
        margin: 0;
        transition: all 0.3s;
        
        &:hover {
          background: #ecf5ff;
        }
        
        /deep/ .el-radio__label {
          display: flex;
          align-items: center;
          width: 100%;
        }
        
        .option-label {
          font-weight: 600;
          color: #409EFF;
          margin-right: 8px;
        }
        
        .option-text {
          flex: 1;
          color: #303133;
        }
        
        .option-score {
          color: #909399;
          font-size: 14px;
        }
      }
      
      /deep/ .el-radio__input.is-checked + .el-radio__label {
        .option-item {
          background: #ecf5ff;
          border: 1px solid #409EFF;
        }
      }
    }
  }
  
  .nav-section {
    display: flex;
    justify-content: space-between;
    
    .el-button {
      padding: 12px 30px;
      font-size: 16px;
    }
  }
}
</style>
