<template>
  <div class="layout-container">
    <el-header class="header">
      <div class="container flex-between">
        <div class="logo" @click="$router.push('/home')">
          <i class="el-icon-s-opportunity"></i>
          <span>抑郁自查系统</span>
        </div>
        
        <el-menu
          mode="horizontal"
          :default-active="activeMenu"
          background-color="transparent"
          text-color="#606266"
          active-text-color="#409EFF"
          class="nav-menu"
        >
          <el-menu-item index="/home">
            <i class="el-icon-home"></i>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/assessment">
            <i class="el-icon-edit"></i>
            <span>心理测评</span>
          </el-menu-item>
          <el-menu-item index="/history">
            <i class="el-icon-document"></i>
            <span>历史记录</span>
          </el-menu-item>
        </el-menu>
        
        <div class="user-info" v-if="isLoggedIn">
          <el-dropdown @command="handleCommand">
            <span class="el-dropdown-link">
              <el-avatar :size="32" icon="el-icon-user-solid"></el-avatar>
              <span class="username">{{ user.nickname || user.username }}</span>
              <i class="el-icon-arrow-down el-icon--right"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="profile">
                <i class="el-icon-user"></i>
                <span>个人中心</span>
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <i class="el-icon-switch-button"></i>
                <span>退出登录</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
        
        <div class="auth-buttons" v-else>
          <el-button type="text" @click="$router.push('/login')">登录</el-button>
          <el-button type="primary" @click="$router.push('/register')">注册</el-button>
        </div>
      </div>
    </el-header>
    
    <el-main class="main">
      <slot></slot>
    </el-main>
    
    <el-footer class="footer">
      <div class="container text-center">
        <p>© 2024 抑郁自查系统 - 关注心理健康，从自我评估开始</p>
        <p class="disclaimer">本系统仅供自我评估参考，不能替代专业诊断。如有需要，请寻求专业帮助。</p>
      </div>
    </el-footer>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'Layout',
  computed: {
    ...mapGetters(['user', 'isLoggedIn']),
    activeMenu() {
      return this.$route.path
    }
  },
  methods: {
    handleCommand(command) {
      if (command === 'profile') {
        this.$router.push('/profile')
      } else if (command === 'logout') {
        this.$confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$store.dispatch('logout')
          this.$message.success('已退出登录')
          this.$router.push('/home')
        }).catch(() => {})
      }
    }
  }
}
</script>

<style lang="less" scoped>
.layout-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  height: 64px;
  line-height: 64px;
  padding: 0;
  
  .logo {
    display: flex;
    align-items: center;
    font-size: 20px;
    font-weight: 600;
    color: #409EFF;
    cursor: pointer;
    
    i {
      font-size: 28px;
      margin-right: 10px;
    }
  }
  
  .nav-menu {
    border-bottom: none;
    line-height: 64px;
    
    /deep/ .el-menu-item {
      height: 64px;
      line-height: 64px;
      border-bottom: none;
      
      &:hover, &.is-active {
        background: transparent;
      }
      
      &.is-active {
        color: #409EFF;
      }
    }
  }
  
  .user-info {
    .el-dropdown-link {
      display: flex;
      align-items: center;
      cursor: pointer;
      color: #606266;
      
      .username {
        margin-left: 8px;
        margin-right: 5px;
      }
    }
  }
  
  .auth-buttons {
    display: flex;
    align-items: center;
  }
}

.main {
  flex: 1;
  padding: 24px 0;
}

.footer {
  background: #303133;
  color: #909399;
  font-size: 14px;
  padding: 20px 0;
  text-align: center;
  
  .disclaimer {
    font-size: 12px;
    margin-top: 10px;
    color: #606266;
  }
}
</style>
