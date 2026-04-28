<template>
  <Layout>
    <div class="profile-page">
      <div class="container">
        <h2 class="page-title">个人中心</h2>
        
        <el-row :gutter="24">
          <el-col :span="8">
            <el-card class="avatar-card">
              <div class="avatar-section text-center">
                <el-avatar :size="120" icon="el-icon-user-solid"></el-avatar>
                <h3 class="username">{{ user.username }}</h3>
                <p class="nickname" v-if="user.nickname">{{ user.nickname }}</p>
              </div>
              <el-divider></el-divider>
              <div class="stats-section">
                <div class="stat-item">
                  <div class="stat-value">{{ stats.totalCount || 0 }}</div>
                  <div class="stat-label">测评次数</div>
                </div>
                <div class="stat-item">
                  <div class="stat-value" v-if="stats.latestScore !== undefined">{{ stats.latestScore }}</div>
                  <div class="stat-value" v-else>-</div>
                  <div class="stat-label">最近得分</div>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="16">
            <el-card class="info-card">
              <div slot="header">
                <span>个人信息</span>
              </div>
              
              <el-form
                ref="profileForm"
                :model="form"
                :rules="rules"
                label-width="80px"
              >
                <el-form-item label="用户名">
                  <el-input :value="user.username" disabled></el-input>
                </el-form-item>
                
                <el-form-item label="昵称" prop="nickname">
                  <el-input v-model="form.nickname" placeholder="请输入昵称"></el-input>
                </el-form-item>
                
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="form.email" placeholder="请输入邮箱"></el-input>
                </el-form-item>
                
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="form.phone" placeholder="请输入手机号"></el-input>
                </el-form-item>
                
                <el-form-item label="性别" prop="gender">
                  <el-radio-group v-model="form.gender">
                    <el-radio :label="1">男</el-radio>
                    <el-radio :label="2">女</el-radio>
                    <el-radio :label="0">保密</el-radio>
                  </el-radio-group>
                </el-form-item>
                
                <el-form-item label="年龄" prop="age">
                  <el-input-number v-model="form.age" :min="1" :max="150" placeholder="请输入年龄"></el-input-number>
                </el-form-item>
                
                <el-form-item>
                  <el-button 
                    type="primary" 
                    :loading="saving"
                    @click="handleSave"
                  >
                    保存修改
                  </el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </div>
  </Layout>
</template>

<script>
import Layout from '@/components/Layout.vue'
import { mapGetters } from 'vuex'
import { getUserInfo, updateUserInfo } from '@/api/auth'
import { getTrend } from '@/api/assessment'

export default {
  name: 'Profile',
  components: { Layout },
  data() {
    const validateEmail = (rule, value, callback) => {
      if (value && !/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(value)) {
        callback(new Error('请输入正确的邮箱地址'))
      } else {
        callback()
      }
    }
    
    const validatePhone = (rule, value, callback) => {
      if (value && !/^1[3-9]\d{9}$/.test(value)) {
        callback(new Error('请输入正确的手机号'))
      } else {
        callback()
      }
    }
    
    return {
      saving: false,
      stats: {
        totalCount: 0,
        latestScore: undefined
      },
      form: {
        nickname: '',
        email: '',
        phone: '',
        gender: 0,
        age: null
      },
      rules: {
        email: [
          { validator: validateEmail, trigger: 'blur' }
        ],
        phone: [
          { validator: validatePhone, trigger: 'blur' }
        ]
      }
    }
  },
  computed: {
    ...mapGetters(['user'])
  },
  created() {
    this.initForm()
    this.loadStats()
  },
  methods: {
    initForm() {
      this.form.nickname = this.user.nickname || ''
      this.form.email = this.user.email || ''
      this.form.phone = this.user.phone || ''
      this.form.gender = this.user.gender || 0
      this.form.age = this.user.age || null
    },
    loadStats() {
      getTrend()
        .then(res => {
          this.stats.totalCount = res.data.totalCount || 0
          this.stats.latestScore = res.data.latestScore
        })
    },
    handleSave() {
      this.$refs.profileForm.validate(valid => {
        if (valid) {
          this.saving = true
          updateUserInfo(this.form)
            .then(res => {
              this.$store.dispatch('updateUser', res.data)
              this.$message.success('保存成功')
            })
            .finally(() => {
              this.saving = false
            })
        }
      })
    }
  }
}
</script>

<style lang="less" scoped>
.profile-page {
  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 24px;
  }
  
  .avatar-card {
    /deep/ .el-card__body {
      padding: 30px 20px;
    }
    
    .avatar-section {
      .username {
        font-size: 20px;
        font-weight: 600;
        color: #303133;
        margin: 16px 0 8px;
      }
      
      .nickname {
        font-size: 14px;
        color: #909399;
      }
    }
    
    .stats-section {
      display: flex;
      justify-content: space-around;
      
      .stat-item {
        text-align: center;
        
        .stat-value {
          font-size: 28px;
          font-weight: 700;
          color: #409EFF;
          margin-bottom: 8px;
        }
        
        .stat-label {
          font-size: 14px;
          color: #909399;
        }
      }
    }
  }
  
  .info-card {
    /deep/ .el-card__header {
      font-size: 18px;
      font-weight: 600;
    }
  }
}
</style>
