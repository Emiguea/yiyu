<template>
  <Layout>
    <div class="history-page">
      <div class="container">
        <h2 class="page-title">历史测评记录</h2>
        
        <el-card v-loading="loading" class="history-card">
          <template v-if="records.length > 0">
            <div class="trend-section" v-if="trendData">
              <h3><i class="el-icon-trend-charts"></i> 趋势分析</h3>
              <div class="trend-stats">
                <div class="stat-item">
                  <div class="stat-value">{{ trendData.totalCount || 0 }}</div>
                  <div class="stat-label">总测评次数</div>
                </div>
                <div class="stat-item" v-if="trendData.latestScore !== undefined">
                  <div class="stat-value">{{ trendData.latestScore }}</div>
                  <div class="stat-label">最近得分</div>
                </div>
                <div class="stat-item" v-if="trendData.scoreChange !== undefined">
                  <div class="stat-value" :class="trendData.scoreChangeDirection">
                    <span v-if="trendData.scoreChange > 0">+</span>
                    {{ trendData.scoreChange }}
                  </div>
                  <div class="stat-label">较上次变化</div>
                </div>
              </div>
              
              <div class="chart-container" ref="chartRef" style="height: 300px; margin-top: 20px;"></div>
            </div>
            
            <el-table :data="records" style="width: 100%" v-if="records.length > 0">
              <el-table-column prop="assessmentTime" label="测评时间" width="180">
                <template slot-scope="scope">
                  {{ formatTime(scope.row.assessmentTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="totalScore" label="得分" width="120">
                <template slot-scope="scope">
                  <span class="score-text">{{ scope.row.totalScore }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="riskLevelName" label="风险等级" width="150">
                <template slot-scope="scope">
                  <el-tag :type="getTagType(scope.row.riskLevelName)">
                    {{ scope.row.riskLevelName }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="duration" label="用时" width="100">
                <template slot-scope="scope">
                  <span v-if="scope.row.duration">{{ formatDuration(scope.row.duration) }}</span>
                  <span v-else>-</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="150">
                <template slot-scope="scope">
                  <el-button 
                    type="text" 
                    size="small"
                    @click="viewResult(scope.row.id)"
                  >
                    查看详情
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            
            <el-pagination
              class="pagination"
              background
              layout="total, prev, pager, next"
              :total="total"
              :current-page="currentPage"
              :page-size="pageSize"
              @current-change="handlePageChange"
            ></el-pagination>
          </template>
          
          <el-empty v-else description="暂无测评记录">
            <el-button type="primary" @click="$router.push('/assessment')">去测评</el-button>
          </el-empty>
        </el-card>
      </div>
    </div>
  </Layout>
</template>

<script>
import Layout from '@/components/Layout.vue'
import { getHistory, getTrend } from '@/api/assessment'
import * as echarts from 'echarts'

export default {
  name: 'History',
  components: { Layout },
  data() {
    return {
      loading: false,
      records: [],
      total: 0,
      currentPage: 1,
      pageSize: 10,
      trendData: null,
      chart: null
    }
  },
  created() {
    this.loadData()
    this.loadTrend()
  },
  methods: {
    loadData() {
      this.loading = true
      getHistory(this.currentPage, this.pageSize)
        .then(res => {
          this.records = res.data.records || []
          this.total = res.data.total || 0
        })
        .finally(() => {
          this.loading = false
        })
    },
    loadTrend() {
      getTrend()
        .then(res => {
          this.trendData = res.data
          this.$nextTick(() => {
            this.initChart()
          })
        })
    },
    initChart() {
      if (!this.trendData || !this.trendData.trendData || this.trendData.trendData.length === 0) {
        return
      }
      
      const chartDom = this.$refs.chartRef
      if (!chartDom) return
      
      this.chart = echarts.init(chartDom)
      
      const dates = this.trendData.trendData.map(item => item.date)
      const scores = this.trendData.trendData.map(item => item.score)
      
      const option = {
        tooltip: {
          trigger: 'axis',
          formatter: '{b}<br/>得分: {c}'
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: dates,
          axisLabel: {
            rotate: 45
          }
        },
        yAxis: {
          type: 'value',
          max: 27,
          splitLine: {
            lineStyle: {
              type: 'dashed'
            }
          }
        },
        visualMap: {
          show: false,
          pieces: [
            { gt: 0, lte: 4, color: '#67C23A' },
            { gt: 4, lte: 9, color: '#E6A23C' },
            { gt: 9, lte: 14, color: '#F56C6C' },
            { gt: 14, color: '#F5222D' }
          ]
        },
        series: [
          {
            name: '得分',
            type: 'line',
            smooth: true,
            symbol: 'circle',
            symbolSize: 8,
            data: scores,
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
                { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
              ])
            },
            lineStyle: {
              color: '#409EFF',
              width: 3
            },
            itemStyle: {
              color: '#409EFF'
            }
          }
        ]
      }
      
      this.chart.setOption(option)
      
      window.addEventListener('resize', () => {
        this.chart && this.chart.resize()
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
    formatDuration(seconds) {
      if (!seconds) return '-'
      const mins = Math.floor(seconds / 60)
      const secs = seconds % 60
      return `${mins}分${secs}秒`
    },
    getTagType(levelName) {
      if (levelName === '无抑郁') return 'success'
      if (levelName === '轻度抑郁') return 'warning'
      return 'danger'
    },
    handlePageChange(page) {
      this.currentPage = page
      this.loadData()
    },
    viewResult(recordId) {
      this.$router.push(`/result/${recordId}`)
    }
  },
  beforeDestroy() {
    if (this.chart) {
      this.chart.dispose()
    }
  }
}
</script>

<style lang="less" scoped>
.history-page {
  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 24px;
  }
  
  .history-card {
    background: #fff;
    border-radius: 12px;
    
    .trend-section {
      margin-bottom: 30px;
      padding-bottom: 30px;
      border-bottom: 1px solid #EBEEF5;
      
      h3 {
        font-size: 18px;
        font-weight: 600;
        color: #303133;
        margin-bottom: 20px;
        
        i {
          margin-right: 8px;
          color: #409EFF;
        }
      }
      
      .trend-stats {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 20px;
        
        .stat-item {
          text-align: center;
          padding: 20px;
          background: #f5f7fa;
          border-radius: 8px;
          
          .stat-value {
            font-size: 32px;
            font-weight: 700;
            color: #303133;
            margin-bottom: 8px;
            
            &.up {
              color: #F56C6C;
            }
            
            &.down {
              color: #67C23A;
            }
            
            &.same {
              color: #909399;
            }
          }
          
          .stat-label {
            font-size: 14px;
            color: #909399;
          }
        }
      }
    }
    
    .score-text {
      font-size: 18px;
      font-weight: 600;
      color: #409EFF;
    }
    
    .pagination {
      margin-top: 20px;
      text-align: center;
    }
  }
}
</style>
