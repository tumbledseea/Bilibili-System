<template>
  <div class="lda-analysis">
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
          <li ><a href="javascript:;" @click="navigateTo('/pages/videoanalysis')"><span class="icon">📺</span>视频分析</a></li>
          <li><a href="javascript:;" @click="navigateTo('/pages/ipanalysis')"><span class="icon">🌍</span>IP分析</a></li>
          <li><a href="javascript:;" @click="navigateTo('/pages/sentinsight')"><span class="icon">📈</span>舆情洞察</a></li>
          <li class="active"><a href="javascript:;" @click="navigateTo('/pages/lda')"><span class="icon">☁️</span>LDA分析</a></li>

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
          <h2>LDA主题分析</h2>
        </div>

        <!-- 主题数量选择和模型训练控制 -->
        <div class="control-panel">
          <div class="control-group">
            <div class="control-item">
              <label>主题数量：</label>
              <el-select v-model="numTopics" class="topic-select">
                <el-option :value="3" label="3个主题" />
                <el-option :value="4" label="4个主题" />
                <el-option :value="5" label="5个主题" />
              </el-select>
              <el-button type="primary" class="model-button" @click="startTopicModeling" :loading="isLoading">
                点击主题建模
              </el-button>
              <el-button type="danger" @click="clearLDAData">
                清除数据
              </el-button>
            </div>
          </div>
        </div>

        <div class="analysis-grid">
          <!-- 主题分布饼图 -->
          <div class="card chart-card">
            <div class="chart-header">
              <h3>主题分布概览</h3>
            </div>
            <div id="topic-distribution-chart" class="chart-content"></div>
          </div>

          <!-- 主题词云图 -->
          <div class="card chart-card">
            <div class="chart-header">
              <h3>主题词云图</h3>
              <div class="topic-selector">
                <el-select v-model="selectedTopic" placeholder="选择主题" size="small">
                  <el-option
                    v-for="i in numTopics"
                    :key="i-1"
                    :label="`主题${i}`"
                    :value="i-1"
                  ></el-option>
                </el-select>
              </div>
            </div>
            <div id="topic-wordcloud-chart" class="chart-content"></div>
          </div>

          <!-- 文档-主题分布表格 -->
          <div class="card full-width">
            <div class="chart-header">
              <h3>文档主题分布</h3>
            </div>
            <el-table
              :data="documentTopics"
              style="width: 100%"
              height="400"
              border
              fit
            >
              <el-table-column
                prop="documentId"
                label="文档ID"
                width="100"
                align="center"
              ></el-table-column>
              <el-table-column
                prop="content"
                label="文档内容"
                min-width="400"
                show-overflow-tooltip
              ></el-table-column>
              <el-table-column
                prop="dominantTopic"
                label="主导主题"
                width="120"
                align="center"
              ></el-table-column>
            </el-table>
          </div>

          <!-- pyLDAvis可视化 -->
          <div class="card full-width">
            <div class="chart-header">
              <h3>主题交互式可视化</h3>
            </div>
            <div class="pyldavis-container">
              <iframe 
                v-if="ldaVisUrl"
                :src="ldaVisUrl"
                frameborder="0"
                class="pyldavis-frame"
              ></iframe>
              <div v-else class="pyldavis-placeholder">
                请先进行LDA主题分析以查看可视化结果
              </div>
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
  name: 'LDAAnalysis',
  data() {
    return {
      username: '未登录',
      isDarkMode: false,
      isSidebarCollapsed: false,
      numTopics: 3,
      selectedTopic: 0,
      isLoading: false,
      topicDistributionChart: null,
      topicWordcloudChart: null,
      topicWordHeatmap: null,
      ldaResults: {
        topicDistribution: [],
        topicWords: [],
        documentTopics: []
      },
      documentTopics: [],
      ldaVisUrl: ''
    }
  },
  mounted() {
    this.checkLoginStatus();
    this.$nextTick(() => {
      // 检查是否有已保存的数据
      const savedResults = uni.getStorageSync('ldaResults');
      const savedNumTopics = uni.getStorageSync('ldaNumTopics');
      const savedVisUrl = uni.getStorageSync('ldaVisUrl');
      
      if (savedResults && savedNumTopics) {
        this.ldaResults = savedResults;
        this.numTopics = savedNumTopics;
        this.ldaVisUrl = savedVisUrl;
        this.initCharts();
        this.updateCharts();
      } else {
        this.initCharts();
      }
      
      window.addEventListener('resize', this.resizeCharts);
    });
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeCharts);
    // 组件销毁时不需要清除数据，保持数据持久化
    this.topicDistributionChart && this.topicDistributionChart.dispose();
    this.topicWordcloudChart && this.topicWordcloudChart.dispose();
  },
  methods: {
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
    async getLDAResults() {
      try {
        const response = await uni.request({
          url: 'http://localhost:8080/api/comment-analysis/predictLDA',
          method: 'GET',
          data: {
            numTopics: this.numTopics
          }
        });

        if (response.statusCode === 200 && response.data) {
          this.ldaResults = response.data;
          // 设置pyLDAvis可视化URL
          this.ldaVisUrl = `http://localhost:8080/api/comment-analysis/lda_vis.html?t=${new Date().getTime()}`;
          // 保存数据到本地存储
          uni.setStorageSync('ldaResults', this.ldaResults);
          uni.setStorageSync('ldaNumTopics', this.numTopics);
          uni.setStorageSync('ldaVisUrl', this.ldaVisUrl);
          console.log('LDA Results:', this.ldaResults);
          this.updateCharts();
        }
      } catch (error) {
        console.error('获取LDA分析结果失败:', error);
        uni.showToast({
          title: '获取LDA分析结果失败',
          icon: 'none'
        });
      }
    },
    initCharts() {
      this.initTopicDistributionChart();
      this.initTopicWordcloudChart();
      this.initTopicWordHeatmap();
    },
    initTopicDistributionChart() {
      const chartDom = document.getElementById('topic-distribution-chart');
      if (!chartDom) return;
      this.topicDistributionChart = echarts.init(chartDom);
      
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          right: '5%',
          top: 'center'
        },
        series: [{
          name: '主题分布',
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['55%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: true,
            formatter: '{b}: {d}%'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: '16',
              fontWeight: 'bold'
            }
          },
          data: this.ldaResults.topicDistribution
        }]
      };
      
      this.topicDistributionChart.setOption(option);
    },
    initTopicWordcloudChart() {
      const chartDom = document.getElementById('topic-wordcloud-chart');
      if (!chartDom) return;
      this.topicWordcloudChart = echarts.init(chartDom);
      
      const option = {
        tooltip: {},
        series: [{
          type: 'wordCloud',
          shape: 'circle',
          left: 'center',
          top: 'center',
          width: '95%',
          height: '95%',
          right: null,
          bottom: null,
          sizeRange: [20, 80],
          rotationRange: [-45, 45],
          rotationStep: 45,
          gridSize: 15,
          drawOutOfBound: false,
          textStyle: {
            fontFamily: 'sans-serif',
            fontWeight: 'bold',
            color: function () {
              return 'rgb(' + [
                Math.round(Math.random() * 160) + 95,
                Math.round(Math.random() * 160) + 95,
                Math.round(Math.random() * 160) + 95
              ].join(',') + ')';
            }
          },
          emphasis: {
            textStyle: {
              shadowBlur: 10,
              shadowColor: '#333'
            }
          },
          data: []
        }]
      };
      
      this.topicWordcloudChart.setOption(option);
    },
    initTopicWordHeatmap() {
      const chartDom = document.getElementById('topic-word-heatmap');
      if (!chartDom) return;
      this.topicWordHeatmap = echarts.init(chartDom);
      
      const option = {
        tooltip: {
          position: 'top',
          formatter: function(params) {
            return `主题: ${params.name}<br/>词语: ${params.data[1]}<br/>权重: ${params.data[2].toFixed(4)}`;
          }
        },
        grid: {
          height: '50%',
          top: '10%'
        },
        xAxis: {
          type: 'category',
          data: [],
          splitArea: {
            show: true
          }
        },
        yAxis: {
          type: 'category',
          data: [],
          splitArea: {
            show: true
          }
        },
        visualMap: {
          min: 0,
          max: 1,
          calculable: true,
          orient: 'horizontal',
          left: 'center',
          bottom: '15%'
        },
        series: [{
          name: '主题-词语分布',
          type: 'heatmap',
          data: [],
          label: {
            show: true
          },
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }]
      };
      
      this.topicWordHeatmap.setOption(option);
    },
    updateCharts() {
      this.updateTopicDistribution();
      this.updateTopicWordcloud();
      this.updateTopicWordHeatmap();
      this.updateDocumentTopics();
    },
    updateTopicDistribution() {
      if (!this.topicDistributionChart || !this.ldaResults.topicDistribution) return;
      
      const data = this.ldaResults.topicDistribution.map(topic => ({
        name: topic.topicName,
        value: parseFloat((topic.proportion * 100).toFixed(2))  // 转换为百分比
      }));

      console.log('转换后的图表数据:', data);  // 用于调试
      
      this.topicDistributionChart.setOption({
        series: [{
          data: data
        }]
      });
    },
    updateTopicWordcloud() {
      if (!this.topicWordcloudChart || !this.ldaResults.topicWords[this.selectedTopic]) return;
      
      const words = this.ldaResults.topicWords[this.selectedTopic];
      const data = words.map(word => ({
        name: word.term,
        value: word.weight * 1000
      }));
      
      this.topicWordcloudChart.setOption({
        series: [{
          data: data
        }]
      });
    },
    updateTopicWordHeatmap() {
      if (!this.topicWordHeatmap) return;
      
      const topics = Array.from({ length: this.numTopics }, (_, i) => `主题${i + 1}`);
      const words = this.ldaResults.topicWords.reduce((acc, curr) => {
        curr.forEach(word => {
          if (!acc.includes(word.term)) acc.push(word.term);
        });
        return acc;
      }, []);
      
      const data = [];
      topics.forEach((topic, i) => {
        words.forEach((word, j) => {
          const weight = this.ldaResults.topicWords[i].find(w => w.term === word)?.weight || 0;
          data.push([i, j, weight]);
        });
      });
      
      this.topicWordHeatmap.setOption({
        xAxis: { data: topics },
        yAxis: { data: words },
        series: [{
          data: data
        }]
      });
    },
    updateDocumentTopics() {
      this.documentTopics = this.ldaResults.documentTopics;
    },
    resizeCharts() {
      this.topicDistributionChart && this.topicDistributionChart.resize();
      this.topicWordcloudChart && this.topicWordcloudChart.resize();
      this.topicWordHeatmap && this.topicWordHeatmap.resize();
    },
    async startTopicModeling() {
      this.isLoading = true;
      try {
        await this.getLDAResults();
      } catch (error) {
        console.error('主题建模失败:', error);
        uni.showToast({
          title: '主题建模失败',
          icon: 'none'
        });
      } finally {
        this.isLoading = false;
      }
    },
    clearLDAData() {
      uni.removeStorageSync('ldaResults');
      uni.removeStorageSync('ldaNumTopics');
      uni.removeStorageSync('ldaVisUrl');
      this.ldaResults = {
        topicDistribution: [],
        topicWords: [],
        documentTopics: []
      };
      this.numTopics = 3;
      this.ldaVisUrl = '';
      this.updateCharts();
      uni.showToast({
        title: '数据已清除',
        icon: 'success'
      });
    }
  },
  watch: {
    selectedTopic() {
      this.updateTopicWordcloud();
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
  min-height: 400px;
  display: flex;
  flex-direction: column;
}

.chart-header {
  margin-bottom: 20px;
}

.chart-content {
  height: 400px;
  width: 100%;
  flex: 1;
  position: relative;
}

#topic-distribution-chart {
  width: 100%;
  height: 100%;
  min-height: 350px;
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
  height: 400px;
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

/* 添加新的样式 */
.analysis-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
  margin: 24px 0;
}

.full-width {
  grid-column: 1 / -1;
  margin-top: 24px;
}

.full-width .el-table {
  margin: -15px -22px;  /* 抵消card的padding */
  width: calc(100% + 48px) !important;  /* 计算实际宽度 */
}

.full-width .chart-header {
  margin-bottom: 20px;
}

.full-width .el-table__header-wrapper th {
  background-color: #f5f7fa;
  color: #606266;
  font-weight: 500;
}

.full-width .el-table__row:hover td {
  background-color: #f5f7fa;
}

.control-panel {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  margin-bottom: 24px;
}

.control-group {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.control-item {
  display: flex;
  align-items: center;
}

.control-item label {
  font-size: 14px;
  color: #606266;
  margin-right: 10px;
  white-space: nowrap;
}

.topic-select {
  width: 200px;
  margin-right: 20px;
}

.model-button {
  min-width: 120px;
}

/* 确保 Element Plus 样式生效 */
:deep(.el-select) {
  width: 200px;
}

:deep(.el-button) {
  margin-left: 20px;
}

/* 暗色主题支持 */
.dark-mode {
  background-color: #1f1f1f;
  color: #fff;
}

.dark-mode .card {
  background-color: #2d2d2d;
  box-shadow: 0 2px 8px rgba(0,0,0,0.2);
}

.dark-mode .chart-header h3 {
  color: #fff;
}

.dark-mode .el-table {
  background-color: #2d2d2d;
  color: #fff;
}

.dark-mode .el-table th,
.dark-mode .el-table td {
  background-color: #2d2d2d;
  border-bottom-color: #3d3d3d;
}

.dark-mode .el-table--border {
  border-color: #3d3d3d;
}

/* 响应式布局 */
@media (max-width: 1200px) {
  .analysis-grid {
    grid-template-columns: 1fr;
  }
}

/* 加载状态样式 */
.loading {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 400px;
  background-color: rgba(255, 255, 255, 0.8);
}

.loading-text {
  font-size: 16px;
  color: #1890ff;
}

.pyldavis-container {
  height: 800px;  /* 增加高度从350px到800px */
  position: relative;
  margin: 20px 0;  /* 添加上下边距 */
  border: 1px solid #e8e8e8;  /* 添加边框 */
  border-radius: 4px;  /* 圆角边框 */
}

.pyldavis-frame {
  width: 100%;
  height: 100%;
  border: none;
  border-radius: 4px;  /* 圆角边框 */
}

.pyldavis-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;  /* 确保占满容器高度 */
  background-color: #e6f7ff;
  border: 1px dashed #91d5ff;
  color: #1890ff;
  font-size: 14px;
  border-radius: 4px;
  margin-top: 0;
  flex-grow: 1;
  min-height: 0;
}
</style>