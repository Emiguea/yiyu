<template>
  <Layout>
    <div class="result-page">
      <div class="container">
        <div class="result-card" v-loading="loading">
          <template v-if="result">
            <div class="result-header text-center">
              <h2 class="result-title">测评结果</h2>
              <p class="result-time">{{ formatTime(result.assessmentTime) }}</p>
            </div>
            
            <div class="score-section" :style="{ background: `linear-gradient(135deg, ${result.color}33 0%, ${result.color}11 100%)` }">
              <div class="score-display">
                <div class="score-value">{{ result.totalScore }}</div>
                <div class="score-total">/ {{ result.maxScore }}</div>
              </div>
              <div class="risk-level" :style="{ color: result.color }">
                <i class="el-icon-warning-outline"></i>
                <span>{{ result.riskLevelName }}</span>
              </div>
            </div>
            
            <div class="description-section">
              <h3><i class="el-icon-document"></i> 结果说明</h3>
              <p>{{ result.description }}</p>
            </div>
            
            <div class="suggestion-section" v-if="result.suggestion">
              <h3><i class="el-icon-lightbulb"></i> 专业建议</h3>
              <el-alert
                :title="result.suggestion"
                :type="getAlertType(result.riskLevelCode)"
                :closable="false"
                show-icon
              ></el-alert>
            </div>
            
            <div class="dimension-section" v-if="result.dimensionScores && result.dimensionScores.length > 0">
              <h3><i class="el-icon-data-analysis"></i> 各维度得分</h3>
              <div class="dimension-list">
                <div 
                  class="dimension-item" 
                  v-for="(dim, index) in result.dimensionScores" 
                  :key="index"
                >
                  <div class="dimension-header">
                    <span class="dimension-name">{{ dim.dimensionName || dim.dimension }}</span>
                    <span class="dimension-score">{{ dim.score }} / {{ dim.maxScore }}</span>
                  </div>
                  <el-progress 
                    :percentage="getDimensionPercentage(dim)"
                    :color="getProgressColor(dim)"
                    :stroke-width="12"
                  ></el-progress>
                </div>
              </div>
            </div>
            
            <div class="actions-section">
              <el-button @click="goToHistory">
                <i class="el-icon-document"></i>
                查看历史记录
              </el-button>
              <el-button type="primary" @click="goToAssessment">
                <i class="el-icon-edit"></i>
                重新测评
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
import { getResult } from '@/api/assessment'

export default {
  name: 'Result',
  components: { Layout },
  data() {
    return {
      loading: false,
      result: null
    }
  },
  created() {
    this.loadResult()
  },
  methods: {
    loadResult() {
      const recordId = this.$route.params.recordId
      if (!recordId) {
        this.$message.error('缺少记录ID')
        this.$router.push('/home')
        return
      }
      
      this.loading = true
      getResult(recordId)
        .then(res => {
          this.result = res.data
        })
        .catch(() => {
          this.$message.error('加载结果失败')
          this.$router.push('/home')
        })
        .finally(() => {
          this.loading = false
        })
    },
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    getAlertType(levelCode) {
      const typeMap = {
        'NONE': 'success',
        'MILD': 'warning',
        'MODERATE': 'warning',
        'MODERATE_SEVERE': 'error',
        'SEVERE': 'error'
      }
      return typeMap[levelCode] || 'info'
    },
    getDimensionPercentage(dim) {
      if (!dim.maxScore) return 0
      return Math.round((dim.score / dim.maxScore) * 100)
    },
    getProgressColor(dim) {
      const percentage = this.getDimensionPercentage(dim)
      if (percentage < 25) return '#67C23A'
      if (percentage < 50) return '#E6A23C'
      if (percentage < 75) return '#F56C6C'
      return '#F5222D'
    },
    goToHistory() {
      this.$router.push('/history')
    },
    goToAssessment() {
      this.$router.push('/assessment')
    }
  }
}
</script>

<style lang="less" scoped>
.result-page {
  .result-card {
    max-width: 700px;
    margin: 0 auto;
    background: #fff;
    border-radius: 12px;
    padding: 40px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  }
  
  .result-header {
    margin-bottom: 30px;
    
    .result-title {
      font-size: 28px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 8px;
    }
    
    .result-time {
      font-size: 14px;
      color: #909399;
    }
  }
  
  .score-section {
    text-align: center;
    padding: 40px;
    border-radius: 12px;
    margin-bottom: 30px;
    
    .score-display {
      display: flex;
      justify-content: center;
      align-items: baseline;
      margin-bottom: 16px;
      
      .score-value {
        font-size: 72px;
        font-weight: 700;
        color: #303133;
        line-height: 1;
      }
      
      .score-total {
        font-size: 24px;
        color: #909399;
        margin-left: 8px;
      }
    }
    
    .risk-level {
      font-size: 24px;
      font-weight: 600;
      
      i {
        margin-right: 8px;
      }
    }
  }
  
  .description-section {
    margin-bottom: 30px;
    
    h3 {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 12px;
      
      i {
        margin-right: 8px;
        color: #409EFF;
      }
    }
    
    p {
      font-size: 15px;
      color: #606266;
      line-height: 1.8;
      background: #f5f7fa;
      padding: 16px 20px;
      border-radius: 8px;
    }
  }
  
  .suggestion-section {
    margin-bottom: 30px;
    
    h3 {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 12px;
      
      i {
        margin-right: 8px;
        color: #E6A23C;
      }
    }
  }
  
  .dimension-section {
    margin-bottom: 30px;
    
    h3 {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 20px;
      
      i {
        margin-right: 8px;
        color: #67C23A;
      }
    }
    
    .dimension-list {
      display: flex;
      flex-direction: column;
      gap: 20px;
    }
    
    .dimension-item {
      .dimension-header {
        display: flex;
        justify-content: space-between;
        margin-bottom: 8px;
        
        .dimension-name {
          font-size: 15px;
          color: #303133;
        }
        
        .dimension-score {
          font-size: 14px;
          color: #909399;
        }
      }
    }
  }
  
  .actions-section {
    display: flex;
    justify-content: center;
    gap: 16px;
    padding-top: 20px;
    border-top: 1px solid #EBEEF5;
    
    .el-button {
      padding: 12px 30px;
      font-size: 16px;
    }
  }
}
</style>
