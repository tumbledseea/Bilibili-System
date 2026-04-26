<template>
  <div class="dashboard">
    <aside class="sidebar">
      <div class="sidebar-header">
        <img src="/static/logo.jpeg" alt="B站Logo">
        <h1>B站舆情分析</h1>
      </div>
      <nav>
        <ul>
          <li><a href="javascript:;" @click="navigateTo('/pages/dashboard')"><span class="icon">🏠</span>首页</a></li>
          <li><a href="javascript:;" @click="navigateTo('/pages/video')"><span class="icon">💬</span>视频统计</a></li>
          <li><a href="javascript:;" @click="navigateTo('/pages/comment')"><span class="icon">💬</span>评论统计</a></li>

          <div class="nav-category">数据可视化</div>
          <li><a href="javascript:;" @click="navigateTo('/pages/hottag')"><span class="icon">🔥</span>热门标签统计</a></li>
          <li><a href="javascript:;" @click="navigateTo('/pages/sentistat')"><span class="icon">📊</span>B站舆情统计</a></li>
          <li class="active"><a href="javascript:;" @click="navigateTo('/pages/videoanalysis')"><span class="icon">📺</span>视频分析</a></li>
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
          <h2>视频分析页</h2>
        </div>

        <!-- 视频类型筛选 -->
        <div class="filter-card">
          <div class="form-group">
            <select v-model="selectedVideoType" @change="handleVideoTypeChange">
              <option value="all">所有分区</option>
              <option v-for="category in videoCategories" 
                      :key="category" 
                      :value="category">
                {{ category }}
              </option>
            </select>
          </div>
        </div>

        <!-- 图表网格 -->
        <section class="charts-grid">
          <div class="chart-card">
            <div class="chart-header">
              <h3>视频点赞量区间统计 🔥</h3>

            </div>
            <div id="likes-distribution-chart" style="width: 100%; height: 280px;"></div>
          </div>

          <div class="chart-card">
            <div class="chart-header">
              <h3>视频评论量区间占比 🔥</h3>
            </div>
            <div id="comments-distribution-chart" style="width: 100%; height: 280px;"></div>
          </div>
        </section>

        <section class="charts-grid" style="grid-template-columns: 1fr;">
          <div class="chart-card">
            <div class="chart-header">
              <h3>视频转发量区间分析 🚀</h3>
            </div>
            <div id="shares-distribution-chart" style="width: 100%; height: 280px;"></div>
          </div>
        </section>
      </main>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts';

export default {
  name: 'VideoAnalysisPage',
  data() {
    return {
      username: '未登录',
      isDarkMode: false,
      isSidebarCollapsed: false,
      selectedVideoType: 'all',
      chartdata: [],
      videoCategories: [],
      loading: false,
      error: null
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
    async handleVideoTypeChange() {
      await this.fetchVideoAnalysisData();
    },
    updateVideoCategories() {
      // 从 chartdata 中提取所有不重复的分区
      const categories = [...new Set(this.chartdata.map(item => item.category))];
      this.videoCategories = categories;
    },

    async fetchVideoAnalysisData() {
      try {
        const response = await uni.request({
          url: `http://localhost:8080/api/video-analysis/video_stats`,
          method: 'GET',
          data: {
            category: this.selectedVideoType === 'all' ? null : this.selectedVideoType
          }
        });
        
        if (response.statusCode === 200 && response.data) {
          this.chartdata = response.data;
          this.updateVideoCategories();
          this.initLikesChart();
          this.initCommentsChart();
          this.initSharesChart();
        }
      } catch (error) {
        console.error('获取视频分析数据失败:', error);
        uni.showToast({
          title: '获取数据失败',
          icon: 'none'
        });
      }
    },
    initLikesChart() {
      const chartDom = document.getElementById('likes-distribution-chart');
      if (!chartDom) return;
      if (this.likesChart) {
        this.likesChart.dispose();
      }
      this.likesChart = echarts.init(chartDom);
      
      // 根据选择的分区过滤数据
      let filteredData = this.chartdata;
      if (this.selectedVideoType !== 'all') {
        filteredData = this.chartdata.filter(item => item.category === this.selectedVideoType);
      }

      // 处理数据
      const data = filteredData.map((item, index) => ({
        index: index + 1,
        title: item.title,
        category: item.category,
        playCount: item.playCount,
        likes: item.likes,
        likePlayRatio: parseFloat(item.likePlayRatio.replace('%', ''))
      }));

      const option = {
        
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross',
            crossStyle: {
              color: '#999'
            }
          },
          formatter: function(params) {
            // 获取当前数据点的索引
            const dataIndex = params[0].dataIndex;
            // 获取完整的视频信息
            const videoInfo = data[dataIndex];
            
            let result = `标题:${videoInfo.title} 
分区:${videoInfo.category}`;           
            // 添加各项数据
            params.forEach(param => {
              let value = param.value;
              if (param.seriesName === '播放量' || param.seriesName === '点赞数') {
                value = value >= 10000 ? (value/10000).toFixed(1) + 'w' : value;
              } else {
                value = value + '%';
              }
              result += `\n`;
              result += `${param.seriesName}:${value}`;
            });
            
            return result;
          }
        },
        legend: {
          data: ['播放量', '点赞数', '点赞播放比'],
          top: 'top'
        },
        toolbox: {
          feature: {
            saveAsImage: {}
          }
           },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '15%',
          containLabel: true
        },
        dataZoom: [
          {
            type: 'slider',
            show: true,
            xAxisIndex: [0],
            start: 0,
            end: 20
          },
          {
            type: 'inside',
            xAxisIndex: [0],
            start: 0,
            end: 20
          }
        ],
        xAxis: [
          {
            type: 'category',
            data: data.map(item => `视频${item.index}`), // 使用视频序号
            axisLabel: {
              interval: 0,
              rotate: 0 // 不再需要旋转
            }
          }
        ],
        yAxis: [
          {
            type: 'value',
            name: '数量',
            min: 0,
            position: 'left',
            axisLabel: {
              formatter: value => value >= 10000 ? (value/10000).toFixed(1) + 'w' : value
            }
          },
          {
            type: 'value',
            name: '点赞播放比(%)',
            min: 0,
            max: 20,
            position: 'right'
          }
        ],
        series: [
          {
            name: '播放量',
            type: 'bar',
            data: data.map(item => item.playCount),
            itemStyle: {
              color: '#5470C6',
              opacity: 0.8
            }
          },
          {
            name: '点赞数',
            type: 'bar',
            data: data.map(item => item.likes),
            itemStyle: {
              color: '#91CC75',
              opacity: 0.8
            }
          },
          {
            name: '点赞播放比',
            type: 'line',
            yAxisIndex: 1,
            data: data.map(item => item.likePlayRatio),
            itemStyle: {
              color: '#EE6666'
            },
            smooth: true,
            symbol: 'circle',
            symbolSize: 6,
            lineStyle: {
              width: 2
            }
          }
        ]
      };

      this.likesChart.setOption(option);
      window.addEventListener('resize', () => {
        this.likesChart && this.likesChart.resize();
      });
    },
    initCommentsChart() {
      const chartDom = document.getElementById('comments-distribution-chart');
      if (!chartDom) return;
      if (this.commentsChart) {
        this.commentsChart.dispose();
      }
      this.commentsChart = echarts.init(chartDom);
      
      // 根据选择的分区过滤数据
      let filteredData = this.chartdata;
      if (this.selectedVideoType !== 'all') {
        filteredData = this.chartdata.filter(item => item.category === this.selectedVideoType);
      }

      // 定义评论数区间
      const commentRanges = [
        { min: 0, max: 100, label: '0-100' },
        { min: 100, max: 500, label: '100-500' },
        { min: 500, max: 1000, label: '500-1000' },
        { min: 1000, max: 5000, label: '1000-5000' },
        { min: 5000, max: Infinity, label: '5000+' }
      ];

      // 统计每个区间的视频数量
      const commentDistribution = commentRanges.map(range => {
        const count = filteredData.filter(item => 
          item.commentCount >= range.min && item.commentCount < range.max
        ).length;
        return {
          name: range.label,
          value: count
        };
      });

      const option = {
        
        tooltip: {
          trigger: 'item',
          formatter: function(params) {
            const percent = ((params.value / filteredData.length) * 100).toFixed(1);
            return `${params.name}条评论: ${params.value}个视频 (${percent}%)`;
          }
        },
        toolbox: {
          feature: {
            saveAsImage: {}
          }
           },
        legend: {
          orient: 'vertical',
          left: 'left',
          top: 'middle'
        },
        series: [
          {
            name: '评论数量分布',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: true,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: true,
              formatter: '{b}: {c}个\n({d}%)'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: '14',
                fontWeight: 'bold'
              }
            },
            data: commentDistribution,
            color: ['#91CC75', '#5470C6', '#FAC858', '#EE6666', '#73C0DE']
          }
        ]
      };

      this.commentsChart.setOption(option);
      window.addEventListener('resize', () => {
        this.commentsChart && this.commentsChart.resize();
      });
    },
    initSharesChart() {
      const chartDom = document.getElementById('shares-distribution-chart');
      if (!chartDom) return;
      if (this.sharesChart) {
        this.sharesChart.dispose();
      }
      this.sharesChart = echarts.init(chartDom);
      
      // 根据选择的分区过滤数据
      let filteredData = this.chartdata;
      if (this.selectedVideoType !== 'all') {
        filteredData = this.chartdata.filter(item => item.category === this.selectedVideoType);
      }

      // 定义转发数区间
      const favoriteRanges = [
        { min: 0, max: 500, label: '0-500' },
        { min: 500, max: 1000, label: '500-1000' },
        { min: 1000, max: 2000, label: '1000-2000' },
        { min: 2000, max: 5000, label: '2000-5000' },
        { min: 5000, max: Infinity, label: '5000+' }
      ];

      // 统计每个区间的视频数量和具体视频
      const favoriteDistribution = favoriteRanges.map(range => {
        const videos = filteredData.filter(item => 
          item.favoriteCount >= range.min && item.favoriteCount < range.max
        );
        return {
          range: range.label,
          count: videos.length,
          videos: videos
        };
      });

      const option = {
        title: {
          text: '视频转发量分布',
          left: 'center',
          top: 0
        },
        toolbox: {
          feature: {
            saveAsImage: {}
          }
           },
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          },
          formatter: function(params) {
            const data = params[0];
            const videos = favoriteDistribution[data.dataIndex].videos;
            let tooltip = ``;
            
            // 添加前3个视频的具体信息
            const topVideos = videos.slice(0, 3);
            if (topVideos.length > 0) {
              tooltip += '代表视频:';
              topVideos.forEach(video => {
                tooltip += `
${video.title.substring(0, 20)}
转发数:${video.favoriteCount}`;
              });
            }
            return tooltip ;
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
          data: favoriteDistribution.map(item => item.range),
          axisLabel: {
            interval: 0,
            rotate: 0
          }
        },
        yAxis: {
          type: 'value',
          name: '视频数量'
        },
        series: [
          {
            name: '视频数量',
            type: 'bar',
            data: favoriteDistribution.map(item => item.count),
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#83bff6' },
                { offset: 0.5, color: '#188df0' },
                { offset: 1, color: '#188df0' }
              ]),
              borderRadius: [5, 5, 0, 0]
            },
            emphasis: {
              itemStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  { offset: 0, color: '#2378f7' },
                  { offset: 0.7, color: '#2378f7' },
                  { offset: 1, color: '#83bff6' }
                ])
              }
            },
            label: {
              show: true,
              position: 'top',
              formatter: '{c}个'
            }
          }
        ]
      };

      this.sharesChart.setOption(option);
      window.addEventListener('resize', () => {
        this.sharesChart && this.sharesChart.resize();
      });
    }
  },
  mounted(){
    this.checkLoginStatus();
    this.fetchVideoAnalysisData();
    this.initLikesChart();
    this.initCommentsChart();
    this.initSharesChart();
  },
  beforeDestroy() {
      window.removeEventListener('resize', this.handleALLChartResize);
      if (this.likesChart) {
        this.likesChart.dispose();
      }
    }
}
</script>

<style scoped>
/* 保持原有样式，只需要添加一些新的样式 */
.filter-card {
  background-color: #fff;
  padding: 20px 24px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  margin-bottom: 24px;
}

.form-group select {
  width: 100%;
  padding: 10px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
  box-sizing: border-box;
  min-width: 250px;
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.chart-card {
  background-color: #fff;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.chart-header h3 {
  font-size: 16px;
  font-weight: 600;
  margin: 0;
  color: #262626;
}

.legend {
  display: flex;
  align-items: center;
}

.legend .icon {
  display: inline-block;
  width: 10px;
  height: 10px;
  background-color: #1890ff;
  border-radius: 2px;
  margin-right: 5px;
}

.legend span {
  font-size: 12px;
  color: #595959;
}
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