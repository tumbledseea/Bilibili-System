<template>
  <div class="ipanalysis">
    <aside class="sidebar">
      <div class="sidebar-header">
        <img src="/static/logo.jpeg" alt="B站Logo">
        <h1>B站舆情分析</h1>
      </div>
      <nav>
        <ul>
          <li ><a href="javascript:;" @click="navigateTo('/pages/dashboard')"><span class="icon">🏠</span>首页</a></li>
            <li ><a href="javascript:;" @click="navigateTo('/pages/video')"><span class="icon">💬</span>视频统计</a></li>
            <li><a href="javascript:;" @click="navigateTo('/pages/comment')"><span class="icon">💬</span>评论统计</a></li>

            <div class="nav-category">数据可视化</div>
            <li><a href="javascript:;" @click="navigateTo('/pages/hottag')"><span class="icon">🔥</span>热门标签统计</a></li>
            <li><a href="javascript:;" @click="navigateTo('/pages/sentistat')"><span class="icon">📊</span>B站舆情统计</a></li>
            <li><a href="javascript:;" @click="navigateTo('/pages/videoanalysis')"><span class="icon">📺</span>视频分析</a></li>
            <li class="active"><a href="javascript:;" @click="navigateTo('/pages/ipanalysis')"><span class="icon">🌍</span>IP分析</a></li>
            <li><a href="javascript:;" @click="navigateTo('/pages/sentinsight')"><span class="icon">📈</span>舆情洞察</a></li>
            <li><a href="javascript:;" @click="navigateTo('/pages/lda')"><span class="icon">☁️</span>LDA分析</a></li>

            
            <div class="nav-category">账户</div>
            <li><a href="javascript:;" @click="logout"><span class="icon">🚪</span>退出登录</a></li>
        </ul>
      </nav>
    </aside>

    <div class="main-container">
      <header class="top-bar">
        <div class="menu-toggle" @click="toggleSidebar">☰</div>
        <div class="user-actions">
     
          <div class="user-profile">
            <span class="avatar">B</span>
            <span>{{ username }}</span>
          </div>
        </div>
      </header>

      <main class="content-area">
        <div class="page-header">
          <h2>IP归属地分析</h2>
        </div>

        <div class="ip-layout">
          <div class="card chart-card">
            <div class="chart-header">
              <h3>评论用户IP地理分布图</h3>
            </div>
            <div id="ip-map-chart" class="chart-content map-chart"></div>
          </div>

          <div class="card chart-card">
            <div class="chart-header">
              <h3>IP归属地TOP榜</h3>
            </div>
            <!-- 包裹表格的容器，固定高度，允许滚动 -->
            <div class="ip-table-container">
              <table class="ip-list-table">
                <thead>
                  <tr>
                    <th>排名</th>
                    <th>省份/地区</th>
                    <th>评论数</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(region, index) in ipRankingList.region" :key="index">
                    <td>{{ index + 1 }}</td>
                    <td>{{ region }}</td>
                    <td>{{ ipRankingList.count[index].toLocaleString() }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
        
        <div class="card chart-card">
          <div class="chart-header">
            <h3>不同区域IP评论情感倾向</h3>
          </div>
          <div id="ip-sentiment-chart" class="chart-content"></div>
        </div>
      </main>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts';
// 引入中国地图数据
import chinaJson from '../assets/map/china.json'

// 注册地图数据
echarts.registerMap('china', chinaJson);

export default {
  name: 'IPAnalysis',
  data() {
    return {
      username: '',
      isDarkMode: false,
      isSidebarCollapsed: false,
      ipRankingList: {
        region: [],
        count: [],
        positiveCount:[],
        neutralCount:[],
        negativeCount:[]
      },
      ipMapChart: null,
      ipSentimentChart: null,
      mapData: [],
      sentimentData: []
    }
  },
  onLoad() {
    this.checkLoginStatus();
    // 窗口大小调整时重新调整图表大小
    window.addEventListener('resize', this.resizeCharts);
  },
  onUnload() {
    window.removeEventListener('resize', this.resizeCharts);
  },
  mounted() {
    this.checkLoginStatus();
    this.getSentimentDistributionData();
    this.initCharts();
    this.initIPMapChart();
    this.initIPSentimentChart();
    this.resizeCharts();
  },
  methods: {
    toggleTheme() {
      this.isDarkMode = !this.isDarkMode;
    },
    toggleSidebar() {
      this.isSidebarCollapsed = !this.isSidebarCollapsed;
      const sidebar = document.querySelector('.sidebar');
      const mainContainer = document.querySelector('.main-container');
      if (sidebar && mainContainer) {
        if (this.isSidebarCollapsed) {
          sidebar.style.display = 'none';
          mainContainer.style.marginLeft = '0';
        } else {
          sidebar.style.display = 'flex';
          mainContainer.style.marginLeft = '240px';
        }
      }
    },
    navigateTo(url) {
      uni.navigateTo({
        url: url,
        fail: (err) => {
          console.error('导航失败:', err);
          uni.reLaunch({
            url: url
          });
        }
      });
    },
    checkLoginStatus() {
      const isLoggedIn = uni.getStorageSync('isLoggedIn');
      if (!isLoggedIn) {
        uni.reLaunch({
          url: '/pages/login'
        });
        return;
      }
      // 获取用户名
      const userName = uni.getStorageSync('userName');
      if (userName) {
        this.username = userName;
      }
    },
    logout() {
      uni.showModal({
        title: '提示',
        content: '确定要退出登录吗？',
        success: (res) => {
          if (res.confirm) {
            // 清除登录状态
            uni.removeStorageSync('isLoggedIn');
            uni.removeStorageSync('userName');
            // 跳转到登录页
            uni.reLaunch({
              url: '/pages/login'
            });
          }
        }
      });
    },
    initCharts() {
      // 初始化地图图表
      this.initIPMapChart();
      // 初始化情感倾向图表
      this.initIPSentimentChart();
    },
    async getSentimentDistributionData(){
        this.loading = true;
        this.error = null;
          try {
          const response = await uni.request({
            url: 'http://localhost:8080/api/comment-analysis/getIPData',
            method: 'GET'
          });
          if (response.statusCode === 200 && response.data) {
            this.ipRankingList = response.data;
            this.initIPMapChart();
            this.initIPSentimentChart();
          } else {
            throw new Error('获取评论情感统计数据失败');
          }
        } catch (error) {
          console.error('获取评论情感统计数据失败:', error);
          uni.showToast({
            title: '获取评论情感统计数据失败'})
        }
      },
    initIPMapChart() {
      const chartDom = document.getElementById('ip-map-chart');
      if (!chartDom) return;
      this.ipMapChart = echarts.init(chartDom);

      // 检查数据是否存在且有效
      if (!this.ipRankingList || !this.ipRankingList.region || !this.ipRankingList.count) {
          console.warn('No valid data for map chart');
          return;
      }

      const mapRegionNames = new Set(
          chinaJson.features.map(feature => feature.properties && feature.properties.name).filter(Boolean)
      );

      const normalizeRegionName = (region) => {
          if (!region) return '';
          return String(region)
              .trim()
              .replace(/^中国/, '')
              .replace(/省$/, '')
              .replace(/市$/, '')
              .replace(/壮族自治区$/, '')
              .replace(/回族自治区$/, '')
              .replace(/维吾尔自治区$/, '')
              .replace(/自治区$/, '')
              .replace(/特别行政区$/, '');
      };

      const regionCountMap = new Map();
      this.ipRankingList.region.forEach((region, index) => {
          const name = normalizeRegionName(region);
          if (!mapRegionNames.has(name)) return;
          const count = Number(this.ipRankingList.count[index]) || 0;
          regionCountMap.set(name, (regionCountMap.get(name) || 0) + count);
      });

      const data = Array.from(regionCountMap.entries()).map(([name, value]) => ({ name, value }));

      // 确保有数据才设置最大值
      const maxValue = data.length > 0 ? Math.max(...data.map(item => item.value)) : 100;

      const option = {
          title: {
              text: '评论地理分布',
              left: 'center'
          },
          toolbox: {
          feature: {
            saveAsImage: {}
          }
           },
          tooltip: {
              trigger: 'item',
              formatter: function(params) {
                  return params.name + ': ' + (params.value || 0).toLocaleString() + ' 评论';
              }
          },
          visualMap: {
              min: 0,
              max: maxValue,
              left: 'left',
              top: 'bottom',
              text: ['高', '低'],
              calculable: true,
              inRange: {
                  color: ['#d0e9f2', '#45a7e4', '#1e6091']
              }
          },
          series: [
              {
                  name: '评论数',
                  type: 'map',
                  map: 'china',
                  roam: true,
                  emphasis: {
                      label: {
                          show: true
                      }
                  },
                  data: data,
                  label: {
                      show: true,
                      fontSize: 8
                  }
              }
          ]
      };
      
      this.ipMapChart.setOption(option);
      window.addEventListener('resize', () => {
          this.ipMapChart && this.ipMapChart.resize();
      });
    },
    initIPSentimentChart() {
      const chartDom = document.getElementById('ip-sentiment-chart');
      if (!chartDom) return;
      
      this.ipSentimentChart = echarts.init(chartDom);
      
      // 只取前10个地区的数据
      const top10Regions = this.ipRankingList.region.slice(0, 10);
      const top10Positive = this.ipRankingList.positiveCount.slice(0, 10);
      const top10Neutral = this.ipRankingList.neutralCount.slice(0, 10);
      const top10Negative = this.ipRankingList.negativeCount.slice(0, 10);
      
      const option = {
        title: {
            text: '前十大地区评论情感分布',
            left: 'center'
        },
        tooltip: {
            trigger: 'axis',
            axisPointer: {
                type: 'shadow'
            }
        },
        legend: {
            data: ['正面评论', '中性评论', '负面评论'],
            top: 25
        },
        grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true,
            top: 80
        },
        toolbox: {
          feature: {
            saveAsImage: {}
          }
           },
        xAxis: {
            type: 'value',
            // name: '评论数量'
        },
        yAxis: {
            type: 'category',
            data: top10Regions.reverse(), // 反转数组使最高的显示在顶部
            axisLabel: {
                interval: 0,
                width: 100,
                overflow: 'break'
            }
        },
        series: [
            {
                name: '正面评论',
                type: 'bar',
                stack: 'total',
                label: {
                    show: true,
                    position: 'inside'
                },
                emphasis: {
                    focus: 'series'
                },
                data: top10Positive.reverse(),
                itemStyle: {
                    color: '#67c23a'
                }
            },
            {
                name: '中性评论',
                type: 'bar',
                stack: 'total',
                label: {
                    show: true,
                    position: 'inside'
                },
                emphasis: {
                    focus: 'series'
                },
                data: top10Neutral.reverse(),
                itemStyle: {
                    color: '#909399'
                }
            },
            {
                name: '负面评论',
                type: 'bar',
                stack: 'total',
                label: {
                    show: true,
                    position: 'inside'
                },
                emphasis: {
                    focus: 'series'
                },
                data: top10Negative.reverse(),
                itemStyle: {
                    color: '#f56c6c'
                }
            }
        ]
    };
      
    this.ipSentimentChart.setOption(option);
    window.addEventListener('resize', () => {
        this.ipSentimentChart && this.ipSentimentChart.resize();
    });
    },
    resizeCharts() {
      this.ipMapChart && this.ipMapChart.resize();
      this.ipSentimentChart && this.ipSentimentChart.resize();
    },
    fetchIPData() {
      /*
      uni.request({
        url: 'your-api-endpoint/ip-analysis',
        method: 'GET',
        success: (res) => {
          if (res.statusCode === 200 && res.data) {
            // 处理地图数据
            this.mapData = res.data.mapData;
            // 处理排名数据
            this.ipRankingList = res.data.rankingList;
            // 处理情感倾向数据
            this.sentimentData = res.data.sentimentData;
            
            // 更新图表
            this.updateCharts();
          }
        },
        fail: (err) => {
          console.error('获取IP数据失败:', err);
          uni.showToast({
            title: '数据加载失败',
            icon: 'none'
          });
        }
      });
      */
    },
    updateCharts() {
      // 更新地图图表
      if (this.ipMapChart && this.mapData.length > 0) {
        const option = this.ipMapChart.getOption();
        option.series[0].data = this.mapData;
        this.ipMapChart.setOption(option);
      }
      
      // 更新情感倾向图表
      if (this.ipSentimentChart && this.sentimentData.length > 0) {
        const option = this.ipSentimentChart.getOption();
        option.series[0].data = this.sentimentData;
        this.ipSentimentChart.setOption(option);
      }
    }
  },
  beforeDestroy() {
  }
}
</script>

<style scoped>
.ipanalysis {
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, "Noto Sans", sans-serif, "Apple Color Emoji", "Segoe UI Emoji", "Segoe UI Symbol", "Noto Color Emoji";
  margin: 0;
  display: flex;
  background-color: #f0f2f5;
  color: #333;
  min-height: 100vh;
}

.sidebar {
  width: 240px;
  background-color: #001529;
  color: rgba(255, 255, 255, 0.65);
  padding: 20px 0;
  display: flex;
  flex-direction: column;
  height: 100vh;
  position: fixed;
  left: 0;
  top: 0;
  z-index: 1000;
}

.sidebar-header {
  padding: 0 20px 20px 20px;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
}

.sidebar-header img {
  width: 32px;
  height: 32px;
  margin-right: 12px;
}

.sidebar-header h1 {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.sidebar nav ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.sidebar nav ul li a {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  text-decoration: none;
  color: rgba(255, 255, 255, 0.65);
  transition: background-color 0.3s, color 0.3s;
  font-size: 14px;
}

.sidebar nav ul li a .icon {
  margin-right: 10px;
  font-size: 16px;
}

.sidebar nav ul li a:hover,
.sidebar nav ul li.active a {
  background-color: #1890ff;
  color: #fff;
}

.sidebar .nav-category {
  padding: 15px 20px 5px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.45);
  text-transform: uppercase;
}

.main-container {
  margin-left: 240px;
  flex-grow: 1;
  display: flex;
  flex-direction: column;
}

.top-bar {
  background-color: #fff;
  padding: 0 24px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #f0f0f0;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.top-bar .menu-toggle {
  font-size: 20px;
  cursor: pointer;
  color: #595959;
}

.top-bar .user-actions {
  display: flex;
  align-items: center;
}

.top-bar .theme-switcher span {
  font-size: 20px;
  margin: 0 8px;
  cursor: pointer;
  color: #595959;
}

.top-bar .user-profile {
  display: flex;
  align-items: center;
  margin-left: 20px;
}

.top-bar .user-profile .avatar {
  width: 32px;
  height: 32px;
  background-color: #1890ff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
  margin-right: 8px;
}

.content-area {
  padding: 24px;
  flex-grow: 1;
  background-color: #f0f2f5;
}

.page-header h2 {
  font-size: 20px;
  font-weight: 600;
  color: #262626;
  margin-top: 0;
  margin-bottom: 24px;
}

.card {
  background-color: #fff;
  padding: 20px 24px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  margin-bottom: 24px;
}

.chart-card .chart-header h3 {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 20px 0;
  color: #262626;
}

.chart-content {
  min-height: 300px;
  width: 100%;
}

.map-chart {
  min-height: 400px;
}

.ip-layout {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 24px;
}

/* 表格容器，固定高度，允许滚动 */
.ip-table-container {
  max-height: calc(13 * 36px); 
  overflow-y: auto; /* 垂直滚动 */
  border: 1px solid #f0f0f0; /* 可选边框 */
}

/* 表格样式保持不变 */
.ip-list-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.ip-list-table th, 
.ip-list-table td {
  border: 1px solid #f0f0f0;
  padding: 8px 10px;
  text-align: left;
}

.ip-list-table th {
  background-color: #fafafa;
}

/* 固定表头 */
.ip-list-table thead {
  position: sticky;
  top: 0;
  background-color: #fafafa;
  z-index: 1;
}

@media (max-width: 992px) {
  .sidebar {
    display: none;
  }
  
  .main-container {
    margin-left: 0;
  }
  
  .ip-layout {
    grid-template-columns: 1fr;
  }
}
</style>

