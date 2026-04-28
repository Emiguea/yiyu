<template>
  <Layout>
    <div class="home-page">
      <div class="hero-section">
        <div class="container">
          <div class="hero-content">
            <h1 class="hero-title">关注心理健康</h1>
            <h2 class="hero-subtitle">从自我评估开始</h2>
            <p class="hero-desc">
              使用专业的心理测评量表，了解自己的心理健康状态。
              系统将根据您的答题情况，给出科学的评估结果和建议。
            </p>
            <div class="hero-buttons">
              <el-button 
                type="primary" 
                size="large" 
                :disabled="!isLoggedIn"
                @click="startAssessment"
              >
                <i class="el-icon-edit-outline"></i>
                开始测评
              </el-button>
              <el-button 
                size="large" 
                v-if="!isLoggedIn"
                @click="$router.push('/login')"
              >
                登录账号
              </el-button>
            </div>
            <p class="login-tip" v-if="!isLoggedIn">
              <i class="el-icon-info"></i>
              登录后即可开始心理测评
            </p>
          </div>
        </div>
      </div>
      
      <div class="features-section">
        <div class="container">
          <h2 class="section-title">为什么选择我们</h2>
          <div class="features-grid">
            <div class="feature-item">
              <div class="feature-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
                <i class="el-icon-edit"></i>
              </div>
              <h3>专业量表</h3>
              <p>采用国际通用的PHQ-9抑郁症筛查量表，经过科学验证</p>
            </div>
            
            <div class="feature-item">
              <div class="feature-icon" style="background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);">
                <i class="el-icon-data-analysis"></i>
              </div>
              <h3>多维评估</h3>
              <p>从情绪、睡眠、精力等多个维度全面评估您的心理健康</p>
            </div>
            
            <div class="feature-item">
              <div class="feature-icon" style="background: linear-gradient(135deg, #eb3349 0%, #f45c43 100%);">
                <i class="el-icon-warning-outline"></i>
              </div>
              <h3>风险预警</h3>
              <p>自动判定风险等级，为您提供及时的健康提醒和专业建议</p>
            </div>
            
            <div class="feature-item">
              <div class="feature-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
                <i class="el-icon-trend-charts"></i>
              </div>
              <h3>趋势追踪</h3>
              <p>记录您的历史测评数据，帮助您了解心理健康的变化趋势</p>
            </div>
          </div>
        </div>
      </div>
      
      <div class="scale-section">
        <div class="container">
          <h2 class="section-title">可用测评量表</h2>
          <div class="scale-list" v-loading="loading">
            <div class="scale-card" v-for="scale in scales" :key="scale.id">
              <div class="scale-header">
                <h3>{{ scale.scaleName }}</h3>
                <el-tag type="primary">{{ scale.questionCount }}题</el-tag>
              </div>
              <p class="scale-desc">{{ scale.description }}</p>
              <div class="scale-footer">
                <span class="version">版本: {{ scale.version }}</span>
                <el-button 
                  type="primary" 
                  size="small"
                  :disabled="!isLoggedIn"
                  @click="goToAssessment(scale.id)"
                >
                  开始测评
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </Layout>
</template>

<script>
import Layout from '@/components/Layout.vue'
import { getScaleList } from '@/api/scale'
import { mapGetters } from 'vuex'

export default {
  name: 'Home',
  components: { Layout },
  data() {
    return {
      loading: false,
      scales: []
    }
  },
  computed: {
    ...mapGetters(['isLoggedIn'])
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
        })
        .finally(() => {
          this.loading = false
        })
    },
    startAssessment() {
      if (!this.isLoggedIn) {
        this.$message.warning('请先登录')
        return
      }
      this.$router.push('/assessment')
    },
    goToAssessment(scaleId) {
      if (!this.isLoggedIn) {
        this.$message.warning('请先登录')
        return
      }
      this.$router.push(`/assessment?scaleId=${scaleId}`)
    }
  }
}
</script>

<style lang="less" scoped>
.home-page {
  .hero-section {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 80px 0;
    color: #fff;
    
    .hero-content {
      max-width: 600px;
      
      .hero-title {
        font-size: 48px;
        font-weight: 700;
        margin-bottom: 10px;
      }
      
      .hero-subtitle {
        font-size: 28px;
        font-weight: 500;
        margin-bottom: 24px;
        opacity: 0.9;
      }
      
      .hero-desc {
        font-size: 16px;
        line-height: 1.8;
        margin-bottom: 32px;
        opacity: 0.85;
      }
      
      .hero-buttons {
        margin-bottom: 16px;
        
        .el-button {
          margin-right: 16px;
          height: 50px;
          padding: 0 30px;
          font-size: 16px;
        }
        
        .el-button--primary {
          background: #fff;
          border-color: #fff;
          color: #667eea;
          
          &:hover {
            background: rgba(255, 255, 255, 0.9);
            border-color: rgba(255, 255, 255, 0.9);
          }
        }
      }
      
      .login-tip {
        font-size: 14px;
        opacity: 0.7;
      }
    }
  }
  
  .features-section {
    padding: 80px 0;
    background: #fff;
    
    .section-title {
      text-align: center;
      font-size: 32px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 60px;
    }
    
    .features-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 30px;
      
      .feature-item {
        text-align: center;
        
        .feature-icon {
          width: 80px;
          height: 80px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          margin: 0 auto 20px;
          
          i {
            font-size: 36px;
            color: #fff;
          }
        }
        
        h3 {
          font-size: 18px;
          font-weight: 600;
          color: #303133;
          margin-bottom: 12px;
        }
        
        p {
          font-size: 14px;
          color: #606266;
          line-height: 1.6;
        }
      }
    }
  }
  
  .scale-section {
    padding: 80px 0;
    background: #f5f7fa;
    
    .section-title {
      text-align: center;
      font-size: 32px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 40px;
    }
    
    .scale-list {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 24px;
    }
    
    .scale-card {
      background: #fff;
      border-radius: 12px;
      padding: 24px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
      transition: all 0.3s;
      
      &:hover {
        box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
        transform: translateY(-4px);
      }
      
      .scale-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;
        
        h3 {
          font-size: 20px;
          font-weight: 600;
          color: #303133;
          margin: 0;
        }
      }
      
      .scale-desc {
        font-size: 14px;
        color: #606266;
        line-height: 1.6;
        margin-bottom: 20px;
      }
      
      .scale-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        .version {
          font-size: 12px;
          color: #909399;
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .home-page {
    .features-section .features-grid {
      grid-template-columns: repeat(2, 1fr);
    }
    
    .scale-section .scale-list {
      grid-template-columns: 1fr;
    }
  }
}
</style>
