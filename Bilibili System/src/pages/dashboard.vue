<template>
  <div class="dashboard">
    <aside class="sidebar">
      <div class="sidebar-header">
        <img src="/static/logo.jpeg" alt="B站Logo">
        <h1>B站舆情分析</h1>
      </div>
      <nav>
        <ul>
          <li class="active"><a href="javascript:;" @click="navigateTo('/pages/dashboard')"><span class="icon">🏠</span>首页</a></li>
          <li ><a href="javascript:;" @click="navigateTo('/pages/video')"><span class="icon">💬</span>视频统计</a></li>
          <li><a href="javascript:;" @click="navigateTo('/pages/comment')"><span class="icon">💬</span>评论统计</a></li>

          
          <div class="nav-category">数据可视化</div>
          <li><a href="javascript:;" @click="navigateTo('/pages/hottag')"><span class="icon">🔥</span>热门标签统计</a></li>
          <li><a href="javascript:;" @click="navigateTo('/pages/sentistat')"><span class="icon">📊</span>B站舆情统计</a></li>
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
        <section class="summary-cards">
          <div class="card">
            <h3>总视频个数</h3>
            <div class="value">{{ statistics.totalVideos || 0 }}</div>
          </div>
          <div class="card">
            <h3>最高点赞视频-UP主</h3>
            <div class="value">{{ statistics.mostLikedCreator || '暂无数据' }}</div>
          </div>
          <div class="card">
            <h3>最活跃评论城市</h3>
            <div class="value">{{ statistics.mostActiveCity || '暂无数据' }}</div>
            <div v-if="statistics.activeCities && statistics.activeCities.length > 1" class="sub-text">
              共{{ statistics.activeCities.length }}个活跃城市
            </div>
          </div>
        </section>

        <div class="main-row">
          <section class="chart-container-wrapper">
            <div class="chart-container">
              <div class="chart-header">
                <h2>视频发布时间趋势</h2>
                <div class="chart-actions">
                  <span @click="saveChart" title="保存为图片">💾</span> 
                  <span @click="toggleChartType" title="切换图表类型">📊</span> 
                  <span @click="fetchVideoTimeData" title="刷新数据">🔄</span> 
                  <!-- <span>⚙️</span> -->
                </div>
              </div>
              <div id="video-trend-chart" class="chart-content"></div>
            </div>
          </section>

          <aside class="right-panel">
            <div class="top-comments-card">
              <h2>评论点赞量排行</h2>
              <ul>
                <li v-for="(comment, index) in topComments" :key="index">
                  <div class="comment-info">
                    <div class="comment-user">
                      <span class="avatar-placeholder"></span>{{ comment.user }}
                    </div>
                    <div class="comment-text">{{ comment.text }}</div>
                  </div>
                  <div class="comment-likes">
                    <span class="icon">👍</span>{{ comment.likes }}
                  </div>
                </li>
              </ul>
              <div class="view-all-btn" @click="navigateTo('/pages/comment')">查看全部评论</div>
            </div>
          </aside>
        </div>

        <section class="bottom-row-charts">
          <div class="chart-container">
            <div class="chart-header"><h2>视频分区占比</h2></div>
            <div id="category-pie-chart" class="chart-content"></div>
          </div>
          <div class="chart-container">
            <div class="chart-header"><h2>评论用户词云图</h2></div>
            <div id="comment-wordcloud-chart" class="chart-content"></div>
          </div>
          <div class="chart-container">
            <div class="chart-header"><h2>评论用户活跃时段</h2></div>
            <div id="comment-time-chart" class="chart-content"></div>
          </div>
        </section>
      </main>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts';
import 'echarts-wordcloud';

export default {
  name: 'Dashboard',
  data() {
    return {
      username: '',
      isDarkMode: false,
      isSidebarCollapsed: false,
      topComments: [
      ],
      statistics: {
        totalVideos: 0,
        mostLikedCreator: '',
        mostActiveCity: ''
      },
      videoTimeData: [],
      videoTrendChart: null,
      chartType: 'line', // 默认图表类型为折线图
      categoryData: [], // 视频分区数据
      categoryChart: null, // 分区占比图表实例
      commentTimeData: [],
      commentTimeChart: null,
      commentWordcloudData: [],
      commentWordcloudChart: null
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
            
            uni.reLaunch({
              url: '/pages/login'
            });
          }
        }
      });
    },
    async fetchcomments(){
      try {
        const response = await uni.request({
          url: 'http://localhost:8080/api/comment-analysis/comments',
          method: 'GET',
          data: {
            page: 0,
            size: 10,  // 只需要前5条
            sort: 'likes,desc'  // 按点赞数降序排序
          }
        });
        
        if (response.statusCode === 200 && response.data) {
          // 从分页响应中提取评论数据
          if (response.data.content && Array.isArray(response.data.content)) {
            // 将评论数据转换为需要的格式
            this.topComments = response.data.content.map(comment => ({
              user: comment.author || '未知用户',
              text: comment.content || '',
              likes: this.formatLikes(comment.likes || 0)
            }));
          } else {
            console.error('评论数据格式不正确:', response.data);
            this.topComments = [];
          }
        } else {
          throw new Error('获取数据失败');
        }
      } catch (error) {
        console.error('获取评论排行失败:', error);
        uni.showToast({
          title: '获取评论排行失败',
          icon: 'none'
        });
      }
    },
    // 格式化点赞数为友好显示
    formatLikes(number) {
      if (number >= 10000) {
        return (number / 1000).toFixed(1) + 'k';
      } else {
        return number.toString();
      }
    },
    async fetchStatistics() {
      try {
        const response = await uni.request({
          url: 'http://localhost:8080/api/statistics/dashboard',
          method: 'GET'
        });
        
        if (response.data) {
          this.statistics = response.data;
        }
      } catch (error) {
        console.error('获取统计数据失败:', error);
        uni.showToast({
          title: '获取数据失败',
          icon: 'none'
        });
      }
    },
    // 获取视频发布时间趋势数据
    async fetchVideoTimeData() {
      try {
        const response = await uni.request({
          url: 'http://localhost:8080/api/video-analysis/time-trend',
          method: 'GET'
        });
        
        if (response.statusCode === 200 && response.data) {
          this.videoTimeData = response.data;
          this.initVideoTrendChart();
        } else {
          throw new Error('获取视频时间趋势数据失败');
        }
      } catch (error) {
        console.error('获取视频时间趋势数据失败:', error);
        uni.showToast({
          title: '获取视频时间趋势数据失败',
          icon: 'none'
        });
      }
    },
    
    // 初始化视频发布时间趋势图
    initVideoTrendChart() {
      // 确保DOM已渲染
      if (!document.getElementById('video-trend-chart')) {
        return setTimeout(() => this.initVideoTrendChart(), 100);
      }
      
      // 如果图表实例已存在，销毁它
      if (this.videoTrendChart) {
        this.videoTrendChart.dispose();
      }
      
      // 初始化图表
      this.videoTrendChart = echarts.init(document.getElementById('video-trend-chart'));
      
      // 解析数据为x轴（日期）和y轴（视频数量）
      const dates = this.videoTimeData.map(item => item.date);
      const counts = this.videoTimeData.map(item => item.count);
      
      // 设置图表配置
      const option = {
        tooltip: {
          trigger: 'axis',
          formatter: (params) => {
            const dataIndex = params[0].dataIndex;
            const date = dates[dataIndex];
            const count = counts[dataIndex];
            return `${date}<br>发布视频数: <strong>${count}</strong>`;
          },
          axisPointer: {
            type: 'cross',
            label: {
              backgroundColor: '#6a7985'
            }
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
          data: dates,
          axisLabel: {
            rotate: 45,
            interval: 'auto'
          }
        },
        yAxis: {
          type: 'value',
          name: '视频数量',
          nameTextStyle: {
            padding: [0, 0, 0, 40]
          }
        },
        series: [{
          name: '发布视频数',
          type: this.chartType,
          data: counts,
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          itemStyle: {
            color: '#1890ff'
          },
          areaStyle: this.chartType === 'line' ? {
            color: {
              type: 'linear',
              x: 0,
              y: 0,
              x2: 0,
              y2: 1,
              colorStops: [{
                offset: 0, color: 'rgba(24,144,255,0.5)'
              }, {
                offset: 1, color: 'rgba(24,144,255,0.05)'
              }]
            }
          } : undefined
        }]
      };
      
      // 渲染图表
      this.videoTrendChart.setOption(option);
      
      // 处理窗口大小变化
      window.addEventListener('resize', () => {
        this.videoTrendChart && this.videoTrendChart.resize();
      });
    },
    
    // 切换图表类型
    toggleChartType() {
      this.chartType = this.chartType === 'line' ? 'bar' : 'line';
      
      uni.showToast({
        title: this.chartType === 'line' ? '已切换为折线图' : '已切换为柱状图',
        icon: 'none',
        duration: 1500
      });
      
      this.initVideoTrendChart(); // 重新初始化图表
    },
    
    // 保存图表为图片
    saveChart() {
      if (!this.videoTrendChart) return;
      
      try {
        // 获取图表的base64图片URL
        const imgUrl = this.videoTrendChart.getDataURL({
          type: 'png',
          pixelRatio: 2,
          backgroundColor: '#fff'
        });
        
        // 在移动设备上，使用uni-app的接口保存图片
        // 注意：web端无法直接保存，需要用户手动右键保存
        if (uni.getSystemInfoSync().platform === 'android' || uni.getSystemInfoSync().platform === 'ios') {
          uni.saveImageToPhotosAlbum({
            filePath: imgUrl,
            success: () => {
              uni.showToast({
                title: '图表已保存到相册',
                icon: 'success'
              });
            },
            fail: (err) => {
              console.error('保存图表失败:', err);
              uni.showToast({
                title: '保存失败，请检查权限',
                icon: 'none'
              });
            }
          });
        } else {
          // web端创建一个临时链接并模拟点击下载
          const link = document.createElement('a');
          link.href = imgUrl;
          link.download = `视频发布趋势_${new Date().toISOString().split('T')[0]}.png`;
          document.body.appendChild(link);
          link.click();
          document.body.removeChild(link);
          
          uni.showToast({
            title: '图表已开始下载',
            icon: 'success'
          });
        }
      } catch (error) {
        console.error('保存图表失败:', error);
        uni.showToast({
          title: '保存图表失败',
          icon: 'none'
        });
      }
    },
    // 获取视频分区分布数据
    async fetchCategoryDistribution() {
      try {
        const response = await uni.request({
          url: 'http://localhost:8080/api/video-analysis/category-distribution',
          method: 'GET'
        });
        
        if (response.statusCode === 200 && response.data) {
          this.categoryData = response.data;
          this.initCategoryPieChart();
        } else {
          throw new Error('获取视频分区数据失败');
        }
      } catch (error) {
        console.error('获取视频分区数据失败:', error);
        uni.showToast({
          title: '获取视频分区数据失败',
          icon: 'none'
        });
      }
    },
    
    // 初始化视频分区占比饼图
    initCategoryPieChart() {
      // 确保DOM已渲染
      if (!document.getElementById('category-pie-chart')) {
        return setTimeout(() => this.initCategoryPieChart(), 100);
      }
      
      // 如果图表实例已存在，销毁它
      if (this.categoryChart) {
        this.categoryChart.dispose();
      }
      
      // 初始化图表
      this.categoryChart = echarts.init(document.getElementById('category-pie-chart'));
      
      // 设置图表配置
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          right: 10,
          top: 'center',
          type: 'scroll',
          formatter: (name) => {
            const item = this.categoryData.find(item => item.name === name);
            if (item) {
              return `${name}: ${item.value}`;
            }
            return name;
          }
        },
        series: [
          {
            name: '视频分区',
            type: 'pie',
            radius: ['40%', '70%'],
            center: ['35%', '50%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: false,
              position: 'center'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: '18',
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: false
            },
            data: this.categoryData
          }
        ]
      };
      
      // 渲染图表
      this.categoryChart.setOption(option);
      
      // 处理窗口大小变化
      window.addEventListener('resize', () => {
        this.categoryChart && this.categoryChart.resize();
      });
    },
    async fetchcommentTimeData() {
      try {
        const response = await uni.request({
          url: 'http://localhost:8080/api/comment-analysis/commentTime',
          method: 'GET'
        });
        
        if (response.statusCode === 200 && response.data) {
          this.commentTimeData = response.data;
          this.initCommentTimeChart();
        } else {
          throw new Error('获取评论时间数据失败');
        }
      } catch (error) {
        console.error('获取评论时间数据失败:', error);
        uni.showToast({
          title: '获取评论时间数据失败' ,
          icon: 'none'
        });
      }
    },
    initCommentTimeChart() {
      if (!document.getElementById('comment-time-chart')) {
        return setTimeout(() => this.initCommentTimeChart(), 100);
      }
      if (this.commentTimeChart) {
        this.commentTimeChart.dispose();
      }
      this.commentTimeChart = echarts.init(document.getElementById('comment-time-chart'));
      const option = {
        tooltip: {
          trigger: 'axis',
          formatter: '{b}: {c}'
        },
        grid: {
          left: 40,
          right: 20,
          top: 40,
          bottom: 36 // 让滑块更贴近主图
        },
        xAxis: { 
          type: 'category',
          data: this.commentTimeData.map(item => item.date)
        },
        yAxis: {
          type: 'value'
        },
        series: [{
          data: this.commentTimeData.map(item => item.count),
          type: 'bar',
          itemStyle: {
            color: '#5470c6'
          }
        }],
      };

      this.commentTimeChart.setOption(option);
      window.addEventListener('resize', () => this.commentTimeChart && this.commentTimeChart.resize()); 
    },
    async fetchCommentWordcloudData() {
      try {
        const response = await uni.request({
          url: 'http://localhost:8080/api/comment-analysis/CommentWordCloud',
          method: 'GET'
        });
        if (response.statusCode === 200 && response.data) {
          this.commentWordcloudData = response.data;
          this.initCommentWordcloudChart();
        } else {
          throw new Error('获取评论词云数据失败');
        }
      } catch (error) {
        console.error('获取评论词云数据失败:', error);
        uni.showToast({
          title: '获取评论词云数据失败',
          icon: 'none'
        });
      }
    },
    initCommentWordcloudChart() {
      if (!document.getElementById('comment-wordcloud-chart')) {
        return setTimeout(() => this.initCommentWordcloudChart(), 100);
      }
      if (this.commentWordcloudChart) {
        this.commentWordcloudChart.dispose();
      }
      this.commentWordcloudChart = echarts.init(document.getElementById('comment-wordcloud-chart'));
      const option = {
        tooltip: {},
        series: [{
          type: 'wordCloud',
          gridSize: 10,
          sizeRange: [12, 50],
          rotationRange: [-90, 90],
          shape: 'circle',
          textStyle: {
            fontFamily: 'Microsoft YaHei, SimHei, Arial, sans-serif',
            color: function () {
              return 'rgb(' + [
                Math.round(Math.random() * 160),
                Math.round(Math.random() * 160),
                Math.round(Math.random() * 160)
              ].join(',') + ')';
            }
          },
          emphasis: {
          //  focus: 'self',
           textStyle: {
            color: '#fg4d4f',
            shadowBlur: 10,
            fontWeight: 'bold',
            shadowColor: '#333'
           }
          },
          data: this.commentWordcloudData.map(item => ({
            name: item.name || item.word,
            value: item.value || item.count
          }))
        }]
      };
      this.commentWordcloudChart.setOption(option);
      window.addEventListener('resize', () => this.commentWordcloudChart && this.commentWordcloudChart.resize());
    }
  },
  mounted() {
    this.checkLoginStatus();
    this.fetchStatistics();
    this.fetchcomments();
    this.fetchVideoTimeData(); 
    this.fetchCategoryDistribution(); // 获取视频分区分布数据
    this.fetchcommentTimeData();
    this.fetchCommentWordcloudData();
  },
  beforeDestroy() {
    // 销毁图表实例，避免内存泄漏
    if (this.videoTrendChart) {
      this.videoTrendChart.dispose();
      this.videoTrendChart = null;
    }
    // 销毁分区占比图表实例
    if (this.categoryChart) {
      this.categoryChart.dispose();
      this.categoryChart = null;
    }
    // 移除resize事件监听
    window.removeEventListener('resize', this.videoTrendChart && this.videoTrendChart.resize);
    window.removeEventListener('resize', this.categoryChart && this.categoryChart.resize);
    window.removeEventListener('resize', this.commentTimeChart && this.commentTimeChart.resize);
    window.removeEventListener('resize', this.commentWordcloudChart && this.commentWordcloudChart.resize);
  }
}
</script>

<style scoped>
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
  user-select: text;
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
  user-select: none;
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
  user-select: text;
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
  user-select: text;
}

.card .sub-text {
  font-size: 12px;
  color: #595959;
}

.main-row {
  display: flex;
  gap: 24px;
  margin-bottom: 24px;
}

.chart-container-wrapper {
  flex: 3;
}

.chart-container {
  background-color: #fff;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  height: 350px;
  user-select: none;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.chart-header h2 {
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
  height: calc(100% - 40px);
  width: 100%;
}

.right-panel {
  flex: 1;
  min-width: 300px;
}

.top-comments-card {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  height: 350px;
  display: flex;
  flex-direction: column;
}

.top-comments-card h2 {
  font-size: 16px;
  font-weight: 600;
  margin-top: 0;
  margin-bottom: 15px;
  color: #262626;
}

.top-comments-card ul {
  list-style: none;
  padding: 0;
  margin: 0;
  overflow-y: auto;
  flex-grow: 1;
}

.top-comments-card ul li {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
  font-size: 13px;
}

.top-comments-card ul li:last-child {
  border-bottom: none;
}

.comment-info {
  flex-grow: 1;
}

.comment-user {
  font-weight: 500;
  color: #595959;
  margin-bottom: 4px;
  display: flex;
  align-items: center;
}

.avatar-placeholder {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background-color: #bae0ff;
  margin-right: 6px;
  display: inline-block;
}

.comment-text {
  color: #8c8c8c;
  line-height: 1.4;
  max-width: 200px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  user-select: text;
}

.comment-likes {
  display: flex;
  align-items: center;
  font-weight: 600;
  color: #ff4d4f;
  font-size: 14px;
  margin-left: 10px;
}

.comment-likes .icon {
  margin-right: 4px;
}

.view-all-btn {
  margin-top: 15px;
  padding: 8px 15px;
  background-color: #f0f2f5;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  text-align: center;
  color: #595959;
  cursor: pointer;
  font-size: 13px;
  transition: background-color 0.3s;
}

.view-all-btn:hover {
  background-color: #e6e6e6;
}

.bottom-row-charts {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
}

.bottom-row-charts .chart-container {
  height: 300px;
}

* {
  user-select: text !important;
}

button, 
a, 
input, 
select, 
textarea {
  user-select: none;
}

.chart-placeholder {
  height: calc(100% - 40px);
  background-color: #e6f7ff;
  border: 1px dashed #91d5ff;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #1890ff;
  font-size: 14px;
}
</style> 