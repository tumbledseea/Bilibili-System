<template>
    <div class="sentinsight">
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
            <li><a href="javascript:;" @click="navigateTo('/pages/videoanalysis')"><span class="icon">📺</span>视频分析</a></li>
            <li><a href="javascript:;" @click="navigateTo('/pages/ipanalysis')"><span class="icon">🌍</span>IP分析</a></li>
            <li class="active"><a href="javascript:;" @click="navigateTo('/pages/sentinsight')"><span class="icon">📈</span>舆情洞察</a></li>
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
            <h2>舆情洞察与专题分析</h2>
          </div>
  
          <div class="insights-grid">
            <div class="card chart-card">
              <div class="chart-header">
                <h3>评论关键词权重气泡图</h3>
              </div>
              <div id="event-trend-chart" class="chart-content"></div>
            </div>
          </div>
          
          <div class="card chart-card">
            <div class="chart-header">
              <h3>各情感评论词云图</h3>
            </div>
            <div class="wordcloud-container">
              <div class="wordcloud-item">
                <h4>正面评论词云</h4>
                <div id="positive-wordcloud-chart" class="chart-content"></div>
              </div>
              <div class="wordcloud-item">
                <h4>负面评论词云</h4>
                <div id="negative-wordcloud-chart" class="chart-content"></div>
              </div>
              <div class="wordcloud-item">
                <h4>中性评论词云</h4>
                <div id="neutral-wordcloud-chart" class="chart-content"></div>
              </div>
            </div>
          </div>
          
          
        </main>
      </div>
    </div>
  </template>
  
  <script>
  import * as echarts from 'echarts';
  import 'echarts-wordcloud';
  export default {
    name: 'SentimentInsight',
    data() {
      return {
        username: '未登录',
        isDarkMode: false,
        isSidebarCollapsed: false,
        eventTrendChart: null,
        uploaderSentimentChart: null,
        negativeClusterChart: null,
        userActivityChart: null,
        wordWeightsdata: {
          words:[],
          weights:[]
        },
        commentWordcloudData: [],
        positiveWordsData: [],
        negativeWordsData: [],
        neutralWordsData: [],
        user_sentiment_activity: {
            user_sentiment_activity: [],
            statistics: {
                total_comments: 0,
                sentiment_distribution: {
                    negative_ratio: 0,
                    positive_ratio: 0,
                    neutral_ratio: 0
                },
                total_users: 0,
                avg_comments_per_user: 0
            }
        },
        user_sentiment_activity_chart: null,
        positiveWordcloudChart: null,
        negativeWordcloudChart: null,
        neutralWordcloudChart: null,
        keywordNetworkData: {
          nodes: [
            {
              name: '',
              symbolSize: null,
              value: null,
            }
          ],
          links: [
            {
              source: '',
              target: '',
              value: null,
            }
          ]
        }
      }
    },
    mounted() {
      this.checkLoginStatus();
      this.initCharts();
      window.addEventListener('resize', this.resizeCharts);
      this.getPositiveWordsData();
      this.getNegativeWordsData();
      this.getNeutralWordsData();
      this.getwordWeightsData();
    },
    beforeDestroy() {
      window.removeEventListener('resize', this.resizeCharts);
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
              uni.removeStorageSync('isLoggedIn');
              uni.removeStorageSync('userName');
              uni.reLaunch({
                url: '/pages/login'
              });
            }
          }
        });
      },
      initCharts() {
        this.getwordWeightsData();
        this.getPositiveWordsData();
        this.getNegativeWordsData();
        this.getNeutralWordsData();
        this.initEventTrendChart();
        this.initPositiveWordChart();
        this.initNegativeWordChart();
        this.initNeutralWordChart();
        this.getUserActivityData();
        this.initActivitySentimentScatter();
      },
      async getPositiveWordsData(){
        this.loading = true;
        this.error = null;
          try {
          const response = await uni.request({
            url: 'http://localhost:8080/api/comment-analysis/getPositiveWordCloud',
            method: 'GET'
          });

          if (response.statusCode === 200 && response.data) {
            this.positiveWordsData = response.data;

            this.initPositiveWordChart();
          } else {
            throw new Error('获取评论情感统计数据失败');
          }
        } catch (error) {
          console.error('获取评论情感统计数据失败:', error);
          uni.showToast({
            title: '获取评论情感统计数据失败'})
        }
      },
      async getNegativeWordsData(){
        
        this.loading = true;
        this.error = null;
          try {
          const response = await uni.request({
            url: 'http://localhost:8080/api/comment-analysis/getNegativeWordCloud',
            method: 'GET'
          });
          if (response.statusCode === 200 && response.data) {
            this.negativeWordsData = response.data;
            this.initNegativeWordChart();
          } else {
            throw new Error('获取评论情感统计数据失败');
          }
        } catch (error) {
          console.error('获取评论情感统计数据失败:', error);
          uni.showToast({
            title: '获取评论情感统计数据失败'})
        }
      },
      async getNeutralWordsData(){
        this.loading = true;
        this.error = null;
          try {
          const response = await uni.request({
            url: 'http://localhost:8080/api/comment-analysis/getNeutralWordCloud',
            method: 'GET'
          });
          if (response.statusCode === 200 && response.data) {
            this.neutralWordsData = response.data;
         
            this.initNeutralWordChart();
          } else {
            throw new Error('获取评论情感统计数据失败');
          }
        } catch (error) {
          console.error('获取评论情感统计数据失败:', error);
          uni.showToast({
            title: '获取评论情感统计数据失败'})
        }
      },
      initPositiveWordChart(){
        const chartDom = document.getElementById('positive-wordcloud-chart');
        if (!chartDom) return;
        this.positiveWordcloudChart = echarts.init(chartDom);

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
              data: this.positiveWordsData.map(item => ({
                name: item.word,
                value: item.count
              }))
            }]
        };
        this.positiveWordcloudChart.setOption(option);
        window.addEventListener('resize', () => this.positiveWordcloudChart && this.positiveWordcloudChart.resize());
      },
      initNegativeWordChart(){
        const chartDom = document.getElementById('negative-wordcloud-chart');
        if (!chartDom) return;
        this.negativeWordcloudChart = echarts.init(chartDom);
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
              data: this.negativeWordsData.map(item => ({
                name: item.word,
                value: item.count
              }))
            }]
        };
        this.negativeWordcloudChart.setOption(option);
        window.addEventListener('resize', () => this.negativeWordcloudChart && this.negativeWordcloudChart.resize());
      },
      initNeutralWordChart(){
        const chartDom = document.getElementById('neutral-wordcloud-chart');
        if (!chartDom) return;
        this.neutralWordcloudChart = echarts.init(chartDom);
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
              data: this.neutralWordsData.map(item => ({
                name: item.word,
                value: item.count
              }))
            }]
        };
        this.neutralWordcloudChart.setOption(option);
        window.addEventListener('resize', () => this.neutralWordcloudChart && this.neutralWordcloudChart.resize());
      },
      async getwordWeightsData(){
        this.loading = true;
        this.error = null;
          try {
          const response = await uni.request({
            url: 'http://localhost:8080/api/comment-analysis/getwordweights',
            method: 'GET'
          });
          if (response.statusCode === 200 && response.data) {
            this.wordWeightsdata = response.data;
            this.initEventTrendChart();
          } else {
            throw new Error('获取评论情感统计数据失败');
          }
        } catch (error) {
          console.error('获取评论情感统计数据失败:', error);
          uni.showToast({
            title: '获取评论情感统计数据失败'})
        }
      },
      initEventTrendChart() {
        const chartDom = document.getElementById('event-trend-chart');
        if (!chartDom) return;
        this.eventTrendChart = echarts.init(chartDom);
        // 定义一组颜色
        const colors = [
            '#8A2BE2', '#FF69B4', '#32CD32', '#4169E1', '#FFA500', 
            '#FF6347', '#7B68EE', '#00CED1', '#FF1493', '#00FA9A',
            '#FFD700', '#9370DB', '#20B2AA', '#FF4500', '#BA55D3'
        ];

        // 生成气泡图数据
        const data = this.wordWeightsdata.words.map((word, index) => ({
            name: word,
            value: [
                index,                                    // x轴：词的索引位置
                this.wordWeightsdata.weights[index],     // y轴：词的权重
                this.wordWeightsdata.weights[index] * 1000  // 气泡大小：权重放大
            ],
            itemStyle: {
                color: colors[index % colors.length],    // 循环使用颜色
                opacity: 0.5                             // 设置透明度
            }
        }));

        const option = {
           
            tooltip: {
                formatter: function (param) {
                    return `关键词:${param.data.name}
权重:${param.data.value[1].toFixed(4)}`;
                }
            },
            toolbox: {
          feature: {
            saveAsImage: {}
          }
           },
            xAxis: {
                type: 'value',
                splitLine: {
                    show: true,
                    lineStyle: {
                        type: 'dashed',
                        opacity: 0.3
                    }
                }
            },
            yAxis: {
                type: 'value',
                name: '权重',
                axisLabel: {
                    formatter: function(value) {
                        return value.toFixed(2);
                    }
                },
                splitLine: {
                    show: true,
                    lineStyle: {
                        type: 'dashed',
                        opacity: 0.3
                    }
                }
            },
            series: [{
                name: '关键词权重',
                type: 'scatter',
                symbolSize: function (data) {
                    return Math.sqrt(data[2]) * 3; // 调整气泡大小
                },
                data: data,
                emphasis: {
                    focus: 'series',
                    label: {
                        show: true,
                        formatter: function (param) {
                            return `词语=${param.data.name}\n权重=${param.data.value[1].toFixed(4)}`;
                        },
                        position: 'top',
                        backgroundColor: 'rgba(255,255,255,0.8)',
                        padding: [4, 8],
                        borderRadius: 4
                    }
                }
            }],
            grid: {
                left: '5%',
                right: '5%',
                bottom: '10%',
                top: '10%',
                containLabel: true
            },
            animation: true,
            legend: {
                orient: 'horizontal',
                right: 10,
                top: 'center',
                data: this.wordWeightsdata.words
            }
        };
        
        this.eventTrendChart.setOption(option);
      },
      async getUserActivityData(){
        // this.loading = true;
        // this.error = null;
        //   try {
        //   const response = await uni.request({
        //     url: 'http://localhost:8080/api/comment-analysis/getUserSentimentActivity',
        //     method: 'GET'
        //   });
        //   if (response.statusCode === 200 && response.data) {
        //     this.user_sentiment_activity = response.data;
        //     console.log("this.user_sentiment_activity",this.user_sentiment_activity);
        //     this.initActivitySentimentScatter();
        //   } else {
        //     throw new Error('获取评论情感统计数据失败');
        //   }
        // } catch (error) {
        //   console.error('获取评论情感统计数据失败:', error);
        //   uni.showToast({
        //     title: '获取评论情感统计数据失败'})
        // }
      },
      // 用户活跃度-情感倾向散点图
      initActivitySentimentScatter() {
          const chartDom = document.getElementById('user-activity-chart');
          if (!chartDom) return;
          this.user_sentiment_activity_chart = echarts.init(chartDom);
          
          const userData = this.user_sentiment_activity.user_sentiment_activity || [];
          const statistics = this.user_sentiment_activity.statistics || {};
          
          const data = userData.map(user => ({
              name: user.username,
              value: [
                  user.activity_score,
                  user.sentiment_tendency,
                  user.comment_count,
                  user.activity_score
              ]
          }));

          const option = {
      
              tooltip: {
                  formatter: function(params) {
                      return [
                          `用户: ${params.data.name}`,
                          `活跃度: ${(params.data.value[0] * 100).toFixed(2)}%`,
                          `情感倾向: ${(params.data.value[1] * 100).toFixed(2)}%`,
                          `评论数: ${params.data.value[2]}`
                      ].join('');
                  }
              },
              toolbox: {
                  feature: {
                      saveAsImage: {}
                  }
              },
              xAxis: {
                  name: '活跃度',
                  type: 'value',
                  min: 0,
                  max: 1,
                  axisLabel: {
                      formatter: value => (value * 100).toFixed(0) + '%'
                  },
                  splitLine: {
                      lineStyle: {
                          type: 'dashed'
                      }
                  }
              },
              yAxis: {
                  name: '情感倾向',
                  type: 'value',
                  min: -1,
                  max: 1,
                  axisLabel: {
                      formatter: value => (value * 100).toFixed(0) + '%'
                  },
                  splitLine: {
                      lineStyle: {
                          type: 'dashed'
                      }
                  }
              },
              series: [{
                  name: '用户分布',
                  type: 'scatter',
                  symbolSize: function(data) {
                      const activityScore = data[0];
                      const commentCount = data[2];
                      const size = Math.sqrt(commentCount) * 5 + activityScore * 50;
                      return Math.max(20, Math.min(80, size));
                  },
                  data: data,
                  itemStyle: {
                      color: function(params) {
                          const sentiment = params.data.value[1];
                          if (sentiment > 0.3) {
                              return {
                                  type: 'radial',
                                  x: 0.5,
                                  y: 0.5,
                                  r: 0.5,
                                  colorStops: [{
                                      offset: 0,
                                      color: 'rgba(145, 204, 117, 0.9)'
                                  }, {
                                      offset: 1,
                                      color: 'rgba(145, 204, 117, 0.3)'
                                  }]
                              };
                          } else if (sentiment < -0.3) {
                              return {
                                  type: 'radial',
                                  x: 0.5,
                                  y: 0.5,
                                  r: 0.5,
                                  colorStops: [{
                                      offset: 0,
                                      color: 'rgba(238, 102, 102, 0.9)'
                                  }, {
                                      offset: 1,
                                      color: 'rgba(238, 102, 102, 0.3)'
                                  }]
                              };
                          } else {
                              return {
                                  type: 'radial',
                                  x: 0.5,
                                  y: 0.5,
                                  r: 0.5,
                                  colorStops: [{
                                      offset: 0,
                                      color: 'rgba(250, 200, 88, 0.9)'
                                  }, {
                                      offset: 1,
                                      color: 'rgba(250, 200, 88, 0.3)'
                                  }]
                              };
                          }
                      },
                      opacity: 0.8,
                      borderColor: 'rgba(255, 255, 255, 0.4)',
                      borderWidth: 1
                  },
                  emphasis: {
                      focus: 'series',
                      label: {
                          show: true,
                          formatter: function(param) {
                              return param.data.name;
                          },
                          position: 'top',
                          backgroundColor: 'rgba(255, 255, 255, 0.8)',
                          padding: [4, 8],
                          borderRadius: 4
                      },
                      itemStyle: {
                          opacity: 1
                      }
                  }
              }],
              grid: {
                  left: '10%',
                  right: '10%',
                  top: '10%',
                  bottom: '10%',
                  containLabel: true
              },
              animation: true,
              animationDuration: 1000,
              animationEasing: 'elasticOut'
          };
          
          this.user_sentiment_activity_chart.setOption(option);
      },
      resizeCharts() {
        this.eventTrendChart && this.eventTrendChart.resize();
        this.uploaderSentimentChart && this.uploaderSentimentChart.resize();
        this.negativeClusterChart && this.negativeClusterChart.resize();
        this.user_sentiment_activity_chart && this.user_sentiment_activity_chart.resize();
      },
    
      
    }
  }
  </script>
  
  <style scoped>
  /* 复用原有的样式 */
  .sentinsight {
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
    margin: 0;
    display: flex;
    background-color: #f0f2f5;
    color: #333;
    min-height: 100vh;
  }
  
  .insights-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
    gap: 24px;
  }
  
  .chart-content {
    min-height: 300px;
    width: 100%;
  }
  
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

.wordcloud-container {
    display: flex;
    justify-content: space-between;
    gap: 20px;
    margin-top: 20px;
}

.wordcloud-item {
    flex: 1;
    min-width: 0;
}

.wordcloud-item h4 {
    text-align: center;
    margin-bottom: 10px;
    color: #333;
}

#positive-wordcloud-chart,
#negative-wordcloud-chart,
#neutral-wordcloud-chart {
    height: 300px;
    width: 100%;
}

/* 响应式布局 */
@media (max-width: 1200px) {
    .wordcloud-container {
        flex-direction: column;
    }
    
    .wordcloud-item {
        width: 100%;
    }
}
  </style>