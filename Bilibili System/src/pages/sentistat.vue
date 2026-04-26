<template>
    <div class="dashboard">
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
            <li class="active"><a href="javascript:;" @click="navigateTo('/pages/sentistat')"><span class="icon">📊</span>B站舆情统计</a></li>
            <li><a href="javascript:;" @click="navigateTo('/pages/videoanalysis')"><span class="icon">📺</span>视频分析</a></li>
            <li><a href="javascript:;" @click="navigateTo('/pages/ipanalysis')"><span class="icon">🌍</span>IP分析</a></li>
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
            <h2>B站整体舆情统计</h2>
          </div>

          <section class="stats-grid">
            <div class="stat-card">
              <div class="stat-title">总评论数</div>
              <div class="stat-value">{{ sentimentStats.totalComments || 'N/A' }}</div>
              <!-- <div class="stat-change" :class="getChangeClass(sentimentStats.totalCommentsChange)"></div> -->
            </div>
            <div class="stat-card">
              <div class="stat-title">正面评论占比</div>
              <div class="stat-value" style="color: #5470C6;">{{ sentimentStats.positivePercentage || 'N/A' }}%</div>
              <!-- <div class="stat-change" :class="getChangeClass(sentimentStats.positivePercentageChange)">
                {{ formatChange(sentimentStats.positivePercentageChange) }} 昨日
              </div> -->
            </div>
            <div class="stat-card">
              <div class="stat-title">负面评论占比</div>
              <div class="stat-value" style="color: #E17070;">{{ sentimentStats.negativePercentage || 'N/A' }}%</div>
              <!-- <div class="stat-change" :class="getChangeClass(sentimentStats.negativePercentageChange)"> -->
                <!-- {{ formatChange(sentimentStats.negativePercentageChange) }} 昨日 -->
              <!-- </div> -->
            </div>
            <div class="stat-card">
              <div class="stat-title">中性评论占比</div>
              <div class="stat-value" style="color: #73C0DE;">{{ sentimentStats.neutralPercentage || 'N/A' }}%</div>
              <!-- <div class="stat-change" :class="getChangeClass(sentimentStats.neutralPercentageChange)"> -->
                <!-- {{ formatChange(sentimentStats.neutralPercentageChange) }} 昨日 -->
              <!-- </div> -->
            </div>
          </section>


          <section class="charts-grid">
   
            <div class="chart-card">
              <div class="chart-header">
                <h3>评论情感类型分布</h3>
              </div>
              <div id="sentiment-rose-chart" style="width: 100%; height: 300px;"></div>
            </div>

            <div class="chart-card">
              <div class="chart-header">
                <h3>评论情感分布 (按视频分区)</h3>
              </div>
              <div id="sentiment-distribution-chart" style="width: 100%; height: 300px;"></div>
            </div>
   
        </section>


          <div class="card chart-container">
            <div class="chart-header">
              <h3>整体情感趋势 (近3个月)</h3>
            </div>
            <div id="sentiment-all-chart" style="width: 100%; height: 300px;"></div>
          </div>

          <div class="card chart-container">
              <div class="chart-header">
                <h3>评论与文本情感对比趋势图</h3>
              </div>
              <div id="sentiment-trend-chart" style="width: 100%; height :300px;"></div>
            </div>
        </main>
      </div>
    </div>
  </template>
  
  <script>
  import * as echarts from 'echarts';
  export default {
    name: 'SentimentStatisticsPage',
    data() {
    return {
      username: '未登录',
      isDarkMode: false,
      isSidebarCollapsed: false,
        sentimentStats: {
          totalComments: 0,
          totalCommentsChange: 0,
          positivePercentage: 0,
          positivePercentageChange: 0,
          negativePercentage: 0,
          negativePercentageChange: 0,
          neutralPercentage: 0,
          neutralPercentageChange: 0,
        },
        sentimentTrendData: {
        likeScores: [],
        categories: [],
        sentimentScores: []
        },
        sentimentALLData: {
          dates: [],
          positivePercentages: [],
          neutralPercentages: [],
          negativePercentages: [],
          totalComments:[]
        },
        sentimentDistributionData: {
          partitions: [],
          positiveCounts: [],
          neutralCounts: [],
          negativeCounts: []
        },
      loading: false,
      error: null,
    }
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
            uni.reLaunch({ url: url });
        }
      });
    },
    logout() {
      uni.showModal({
        title: '提示',
        content: '确定要退出登录吗？',
        success: (res) => {
          if (res.confirm) {
            uni.removeStorageSync('isLoggedIn');
            uni.removeStorageSync('userName');
              uni.reLaunch({ url: '/pages/login' });
          }
        }
      });
    },
    checkLoginStatus() {
      const isLoggedIn = uni.getStorageSync('isLoggedIn');
      if (!isLoggedIn) {
          uni.reLaunch({ url: '/pages/login' });
        return;
      }
      const userName = uni.getStorageSync('userName');
      if (userName) {
        this.username = userName;
      }
      },
      async fetchSentimentSummaryStats() {
        this.loading = true;
        this.error = null;
        // console.log("Fetching sentiment summary stats...");
          try {
          const response = await uni.request({
            url: 'http://localhost:8080/api/comment-analysis/getsentimentStats',
            method: 'GET'
          });
          
          if (response.statusCode === 200 && response.data) {
            this.sentimentStats = response.data;
            this.initSentimentRoseChart();
          } else {
            throw new Error('获取评论情感统计数据失败');
          }
        } catch (error) {
          console.error('获取评论情感统计数据失败:', error);
          uni.showToast({
            title: '获取评论情感统计数据失败',
            icon: 'none'
          });
        }
      },
      initSentimentRoseChart() {
        if (!document.getElementById('sentiment-rose-chart')) {
          return setTimeout(() => this.initSentimentRoseChart(), 100);
        }
        if (this.sentimentRoseChart) {
          this.sentimentRoseChart.dispose();
        }
        this.sentimentRoseChart = echarts.init(document.getElementById('sentiment-rose-chart'));
        const data = this.getRoseChartData();
        // console.log(data);
        const option = {
          title: {
            text: '评论情感类型分布',
            left: 'center'
          },
          toolbox: {
          feature: {
            saveAsImage: {}
          }
           },
          tooltip: {
            trigger: 'item',
            formatter: '{b}: {c} ({d}%)'
          },
          legend: {
            orient: 'vertical',
            left: 'left',
            data: data.map(item => item.name)
          },
          
          series: [
            {
              name: '评论情感',
              type: 'pie',
              radius: [30, 120],
              center: ['50%', '55%'],
              roseType: 'area',
              data: data,
              label: {
                formatter: '{b}\n{d}%'
              }
            }
          ]
        };
        this.sentimentRoseChart.setOption(option);
        window.addEventListener('resize', () => {
          this.sentimentRoseChart && this.sentimentRoseChart.resize();
        });
      },
      async getSentimentTrendData(){
        this.loading = true;
        this.error = null;
        // console.log("Fetching sentiment trend data...");
          try {
          const response = await uni.request({
            url: 'http://localhost:8080/api/comment-analysis/getsentimentTrend',
            method: 'GET'
          });
          if (response.statusCode === 200 && response.data) {
            this.sentimentTrendData = response.data;
            this.initSentimentTrendChart();
          } else {
            throw new Error('获取评论情感统计数据失败');
          }
        } catch (error) {
          console.error('获取评论情感统计数据失败:', error);
          uni.showToast({
            title: '获取评论情感统计数据失败',
            icon: 'none'
          });
        }
      },
      initSentimentTrendChart() {
        const chartDom = document.getElementById('sentiment-trend-chart');
        const myChart = echarts.init(chartDom);
        // console.log("sentimentTrendData",this.sentimentTrendData);
        const chartData=this.sentimentTrendData

        const normalizedLikeScores = chartData.likeScores;

        const option = {
          title: {
                    left: 'center'
          },
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'shadow'
            }
          },
          legend: {
            type: 'scroll',
            left: '80%',
            top: '2%',
            orient: 'vertical',
            data: ['文本情感得分', '点赞(标准化)']
          },
          toolbox: {
          feature: {
            saveAsImage: {}
          }
        },
          grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: {
            type: 'category',
            data: chartData.categories,
            axisLabel: {
              interval: 0,
              rotate: 45,
              fontSize: 10
            }
          },
          yAxis: [
            {
              type: 'value',
              name: '情感得分',
              min: 0,
              max: 100,
              axisLabel: {
                formatter: '{value}'
              }
            },
            {
              type: 'value',
              name: '点赞(标准化)',
              min: 0,
              max: 1,
              axisLabel: {
                formatter: '{value}'
              }
            }
          ],
          dataZoom: [
            {
              type: 'slider',
              show: true,
              xAxisIndex: [0],
              start: 0,
              end: 30
            },
            {
              type: 'inside',
              xAxisIndex: [0],
              start: 0,
              end: 30
            }
          ],
          series: [
            {
              name: '文本情感得分',
              type: 'line',
              data: chartData.sentimentScores,
              markLine: {
                data: [
                  { type: 'average', name: '平均值' }
                ]
              },
              itemStyle: {
                color: '#5470C6'
              }
            },
            {
              name: '点赞(标准化)',
              type: 'line',
              yAxisIndex: 1,
              smooth: true,
              data: normalizedLikeScores,
              itemStyle: {
                color: '#91CC75'
              }
            }
          ]
        };
        myChart.setOption(option);
        window.addEventListener('resize', () => {
          this.myChart && myChart.resize();
        });
      },
      async getSentimentALLData(){
        this.loading = true;
        this.error = null;
        // console.log("Fetching sentiment trend data...");
          try {
          const response = await uni.request({
            url: 'http://localhost:8080/api/comment-analysis/ALLSentiTend ',
            method: 'GET'
          });
          if (response.statusCode === 200 && response.data) {
            this.sentimentALLData = response.data;
            this.initSentimentALLChart();
          } else {
            throw new Error('获取评论情感统计数据失败');
          }
        } catch (error) {
          console.error('获取评论情感统计数据失败:', error);
          uni.showToast({
            title: '获取评论情感统计数据失败',
            icon: 'none'
          });
        }
      },
      initSentimentALLChart() {
        const chartDom = document.getElementById('sentiment-all-chart');
        if (!chartDom) return;
        // 销毁旧实例
        if (this.sentimentALLChart) {
          this.sentimentALLChart.dispose();
        }
        this.sentimentALLChart = echarts.init(chartDom);
        const chartdata2 = this.sentimentALLData || {};        
        const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross',
            label: {
              backgroundColor: '#6a7985'
            }
          }
        },
        legend: {
          data: ['正面', '中性', '负面']
        },
        toolbox: {
          feature: {
            saveAsImage: {}
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: [
          {
            type: 'category',
            name: '日期',
            boundaryGap: false,
            data: chartdata2.dates || []
          }
        ],
        yAxis: [
          {
            type: 'value'
          }
        ],
        series: [
          {
            name: '中性',
            type: 'line',
            stack: 'Total',
            areaStyle: {},
            emphasis: {
              focus: 'series'
            },
            data: chartdata2.neutralPercentages || []
          },
          {
            name: '负面',
            type: 'line',
            stack: 'Total',
            areaStyle: {},
            emphasis: {
              focus: 'series'
            },
            data: chartdata2.negativePercentages || []
          },
          {
            name: '正面',
            type: 'line',
            stack: 'Total',
            areaStyle: {},
            emphasis: {
              focus: 'series'
            },
            data: chartdata2.positivePercentages || [],
          },
          ]
        };
        this.sentimentALLChart.setOption(option);
        window.addEventListener('resize', () => {
          this.sentimentALLChart && this.sentimentALLChart.resize();
        });
      },
      handleALLChartResize() {
        this.sentimentALLChart && this.sentimentALLChart.resize();
      },
      formatChange(value) {
        if (value === null || typeof value === 'undefined') return '';
        const sign = value > 0 ? '+' : '';
        return `${sign}${value}%`;
      },
      getChangeClass(value) {
        if (value === null || typeof value === 'undefined') return '';
        return value > 0 ? 'positive' : (value < 0 ? 'negative' : '');
      },
      async getSentimentDistributionData(){
        this.loading = true;
        this.error = null;
        // console.log("Fetching sentiment trend data...");
          try {
          const response = await uni.request({
            url: 'http://localhost:8080/api/comment-analysis/getsentimentDistribution',
            method: 'GET'
          });
          if (response.statusCode === 200 && response.data) {
            this.sentimentDistributionData = response.data;
            this.initSentimentDistributionChart();
          } else {
            throw new Error('获取评论情感统计数据失败');
          }
        } catch (error) {
          console.error('获取评论情感统计数据失败:', error);
          uni.showToast({
            title: '获取评论情感统计数据失败'})
        }
      },
      initSentimentDistributionChart() {
        const chartDom = document.getElementById('sentiment-distribution-chart');
        if (!chartDom) return;
        // 销毁旧实例
        if (this.sentimentDistributionChart) {
          this.sentimentDistributionChart.dispose();
        }
        this.sentimentDistributionChart = echarts.init(chartDom);
        const chartdata3 = this.sentimentDistributionData || {};        
        const option = {
          angleAxis: {
            type: 'category',
            data: chartdata3.partitions || []
          },
          radiusAxis: {},
          polar: {},
          series: [
            {
              type: 'bar',
              data: chartdata3.neutralCounts || [],
              coordinateSystem: 'polar',
              name: '中性',
              stack: 'a',
              emphasis: {
                focus: 'series'
              }
            },
            {
              type: 'bar',
              data: chartdata3.negativeCounts || [],
              coordinateSystem: 'polar',
              name: '负面',
              stack: 'a',
              emphasis: {
                focus: 'series'
              }
            },
            {
              type: 'bar',
              data: chartdata3.positiveCounts || [],
              coordinateSystem: 'polar',
              name: '正面',
              stack: 'a',
              emphasis: {
                focus: 'series'
              }
            }
          ],
          legend: {
            show: true,
            data: ['正面', '中性', '负面'],
            left: 'left',
            orient: 'vertical'
          },
          toolbox: {
          feature: {
            saveAsImage: {}
          }
        },

        };

        this.sentimentDistributionChart.setOption(option);
        window.addEventListener('resize', () => {
          this.sentimentDistributionChart && this.sentimentDistributionChart.resize();
        });
      },
      getRoseChartData() {
        return [
          { value: this.sentimentStats.positivePercentage || 0, name: '正面', itemStyle: { color: '#5470C6' } },
          { value: this.sentimentStats.neutralPercentage || 0, name: '中性', itemStyle: { color: '#73C0DE' } },
          { value: this.sentimentStats.negativePercentage || 0, name: '负面', itemStyle: { color: '#E17070' } }
        ];
      }
    },
    mounted() {
      this.checkLoginStatus();
      this.fetchSentimentSummaryStats();
      this.initSentimentRoseChart();
      this.getRoseChartData();
      this.getSentimentTrendData();
      this.getSentimentALLData();
      this.getSentimentDistributionData();
    },
    beforeDestroy() {
      window.removeEventListener('resize', this.handleALLChartResize);
      if (this.sentimentALLChart) {
        this.sentimentALLChart.dispose();
      }
    }
}
</script>

  
<style scoped>
/* Re-use existing dashboard styles and add new ones if necessary */
.dashboard {
  display: flex;
  min-height: 100vh;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, "Noto Sans", sans-serif;
  background-color: #f0f2f5;
  color: #333;
  user-select: text;
  -webkit-user-select: text;
  -moz-user-select: text;
  -ms-user-select: text;
}
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 24px;
  margin-top: 15px;
  margin-bottom: 24px;
}
.stat-card {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
  text-align: center;
}
.stat-card .stat-title {
  font-size: 14px;
  color: #8c8c8c;
  margin-bottom: 8px;
}
.stat-card .stat-value {
  font-size: 26px;
  font-weight: 700;
  color: #262626;
}
.stat-card .stat-change {
  font-size: 13px;
  margin-top: 4px;
}
.stat-card .stat-change.positive { color: #52c41a; }
.stat-card .stat-change.negative { color: #f5222d; }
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
  user-select: text; /* Allow text selection in sidebar */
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
  user-select: none; /* Prevent text selection on links for better UX */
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

.nav-category {
  padding: 15px 20px 5px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.45);
  text-transform: uppercase;
}

.main-container {
  margin-left: 240px; /* Same as sidebar width */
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

.menu-toggle {
  font-size: 20px;
  cursor: pointer;
  color: #595959;
}

.user-actions {
  display: flex;
  align-items: center;
}

.theme-switcher span {
  font-size: 20px;
  margin: 0 8px;
  cursor: pointer;
  color: #595959;
}

.user-profile {
  display: flex;
  align-items: center;
  margin-left: 20px;
}

.avatar {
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
}

.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  font-size: 20px;
  font-weight: 600;
  color: #262626;
  margin-top: 0;
}

.summary-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.card {
  background-color: #fff;
  padding: 20px 24px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  margin-bottom: 24px;
  user-select: text; /* Allow text selection in cards */
}

.card h3 {
  font-size: 14px;
  color: #8c8c8c;
  margin-top: 0;
  margin-bottom: 8px;
  font-weight: 500;
}

.card .value {
  font-size: 28px;
  font-weight: 700;
  color: #262626;
  user-select: text; /* Allow text selection for values */
}

.main-chart-section {
  margin-bottom: 24px;
}

.chart-container-wrapper {
  flex: 3; /* If used in a flex row */
}

.chart-container {
  height: 350px;
  user-select: none;
  display: flex;
  flex-direction: column;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  flex-shrink: 0;
}

.chart-header h3 {
  font-size: 16px;
  font-weight: 600;
  margin: 0;
  color: #262626;
}

.chart-actions span {
  margin-left: 10px;
  font-size: 16px;
  cursor: pointer;
  color: #8c8c8c;
}

.chart-content {
  height: 100%;
  width: 100%;
}

.chart-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #e6f7ff;
  border: 1px dashed #91d5ff;
  color: #1890ff;
  font-size: 14px;
  border-radius: 4px;
  margin-top: 0;
  flex-grow: 1;
  min-height: 0;
}

.table-section {
  background-color: #fff;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  margin-bottom: 24px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.table-header h3 {
  font-size: 16px;
  font-weight: 600;
  margin: 0;
  color: #262626;
}

.search-input {
  padding: 8px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
}
.chart-card {
  background-color: #fff;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.search-input:focus {
  border-color: #1890ff;
  outline: none;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
}

.table-responsive {
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
  user-select: text; /* Allow text selection in table */
}

th, td {
  padding: 12px 15px;
  text-align: left;
  border-bottom: 1px solid #f0f0f0;
}

th {
  background-color: #f8f8f9;
  font-weight: 500;
  color: #595959;
  cursor: pointer;
  user-select: none;
}
th:hover {
  background-color: #f0f0f0;
}

td {
  color: #333;
}

tr:hover {
  background-color: #e6f7ff;
}

.pagination-controls {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-top: 16px;
  user-select: none;
}

.pagination-controls button {
  padding: 6px 12px;
  margin: 0 5px;
  border: 1px solid #d9d9d9;
  background-color: #fff;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  color: #595959;
}
.charts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.pagination-controls button:disabled {
  color: #bfbfbf;
  cursor: not-allowed;
  background-color: #f5f5f5;
}
.pagination-controls button:not(:disabled):hover {
  border-color: #1890ff;
  color: #1890ff;
}

.pagination-controls span {
  font-size: 14px;
  color: #595959;
  margin: 0 10px;
}

/* Ensure user-select is generally text, but none for specific interactive elements */
* {
  user-select: text !important;
  -webkit-user-select: text !important;
  -moz-user-select: text !important;
  -ms-user-select: text !important;
}

button, 
.sidebar nav ul li a, 
.menu-toggle, 
.theme-switcher span,
.chart-actions span,
.pagination-controls button,
th /* for sort icon */
 {
  user-select: none !important;
  -webkit-user-select: none !important;
  -moz-user-select: none !important;
  -ms-user-select: none !important;
}

/* NEW STYLES for the container holding two charts side-by-side */
.dual-chart-container {
  display: flex;
  flex-direction: row;
  height: 350px;
  gap: 24px;
}

/* NEW STYLES for each individual sub-chart area */
.sub-chart-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.sentiment-subtitle {
  font-size: 18px;
  font-weight: 600;
  color: #1890ff;
  margin: 24px 0 12px 0;
  text-align: left;
  letter-spacing: 1px;
}

.positive-text {
  color: 	#5470C6;
}
.negative-text {
  color: 	#E17070; /* 红色，负面 */
}
.neutral-text {
  color: #73C0DE; /* 橙色，中性 */
}
</style>