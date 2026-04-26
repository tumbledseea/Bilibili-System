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
          <li class="active"><a href="javascript:;" @click="navigateTo('/pages/hottag')"><span class="icon">🔥</span>热门标签统计</a></li>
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
        <h2 class="page-title">热门标签分析</h2>

        <section class="summary-cards">
          <div class="card">
            <h3>总标签数量</h3>
            <div class="value">{{ hotTagStats.totalTags || 0 }}</div>
          </div>
          <div class="card">
            <h3>最热门标签</h3>
            <div class="value">{{ hotTagStats.mostPopularTag || '暂无数据' }}</div>
          </div>
          <div class="card">
            <h3>平均标签热度</h3>
            <div class="value">{{ hotTagStats.averageTagPopularity || '暂无数据' }}</div>
          </div>
        </section>

        <section class="chart-container-wrapper main-chart-section">
          <div class="chart-container" style="height: 400px;">
            <div class="chart-header">
              <h2>热门标签趋势图</h2>
              <div class="chart-actions">
                
              </div>
            </div>
            <div id="hot-tag-treemap" style="width:100%;height:100%;"></div>
          </div>
        </section>
        
        <section class="table-section">
          <div class="table-header">
            <h3>热门标签列表</h3>
            <div class="table-controls">
              <input type="text" v-model="tagSearchKeyword" placeholder="搜索标签..." @input="handleTagSearch" class="search-input">
            </div>
          </div>
          <div class="table-responsive">
            <table>
              <thead>
                <tr>
                  <th @click="handleTagSort('name')">标签名称 <span v-if="tagTableSort.column === 'name'">{{ tagTableSort.order === 'asc' ? '▲' : '▼' }}</span></th>
                  <th @click="handleTagSort('count')">出现次数 <span v-if="tagTableSort.column === 'count'">{{ tagTableSort.order === 'asc' ? '▲' : '▼' }}</span></th>
                  <th @click="handleTagSort('videoCount')">关联视频数 <span v-if="tagTableSort.column === 'videoCount'">{{ tagTableSort.order === 'asc' ? '▲' : '▼' }}</span></th>
                  <th @click="handleTagSort('trend')">热度趋势 <span v-if="tagTableSort.column === 'trend'">{{ tagTableSort.order === 'asc' ? '▲' : '▼' }}</span></th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="loadingTags">
                  <td colspan="4" style="text-align: center;">加载中...</td>
                </tr>
                <tr v-else-if="hotTags.length === 0">
                  <td colspan="4" style="text-align: center;">暂无数据</td>
                </tr>
                <tr v-for="tag in hotTags" :key="tag.id">
                  <td>{{ tag.name }}</td>
                  <td>{{ tag.count }}</td>
                  <td>{{ tag.videoCount }}</td>
                  <td>{{ tag.trend }}</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="pagination-controls">
            <button @click="changeTagPage(tagTablePage - 1)" :disabled="tagTablePage <= 1">上一页</button>
            <span>第 {{ tagTablePage }} 页 / 共 {{ totalTagPages }} 页</span>
            <button @click="changeTagPage(tagTablePage + 1)" :disabled="tagTablePage >= totalTagPages">下一页</button>
          </div>
        </section>
      </main>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts';

export default {
  name: 'HotTagAnalysis',
  data() {
    return {
      username: '',
      isDarkMode: false,
      isSidebarCollapsed: false,
      hotTagStats: {
        totalTags: 0,
        mostPopularTag: 'N/A',
        averageTagPopularity: 0
      },
      hotTags: [], // For the table
      tagSearchKeyword: '',
      tagTablePage: 1,
      tagTableSize: 10,
      tagTableTotal: 0,
      tagTableSort: {
        column: 'count', // Default sort
        order: 'desc'
      },
      loadingTags: false,
      hotTagTreemapData: [], // 新增：用于存储treemap数据
    }
  },
  computed: {
    totalTagPages() {
      return Math.ceil(this.tagTableTotal / this.tagTableSize);
    }
  },
  methods: {
    toggleTheme() {
      this.isDarkMode = !this.isDarkMode;
      // Add theme persistence if needed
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
    async fetchHotTagStats() {     
      try {
        const response = await uni.request({
          url: 'http://localhost:8080/api/video-analysis/hottags_stat',
          method: 'GET'
        });
        
        if (response.data) {
          this.hotTagStats = response.data;
          
        }
      } catch (error) {
        console.error('获取统计数据失败:', error);
        uni.showToast({
          title: '获取数据失败',
          icon: 'none'
        });
      }
        

    },
    initHotTagTrendChart() {
      // Placeholder for chart initialization
      // e.g., using ECharts
      // if (document.getElementById('hot-tag-trend-chart')) {
      //   this.hotTagTrendChart = echarts.init(document.getElementById('hot-tag-trend-chart'));
      //   const option = { ... }; // Your ECharts option
      //   this.hotTagTrendChart.setOption(option);
      //   window.addEventListener('resize', () => this.hotTagTrendChart && this.hotTagTrendChart.resize());
      // }
      console.log("Initializing hot tag trend chart (placeholder)...");
    },
    async fetchHotTagsTableData() {
      this.loadingTags = true;
      try {
        const response = await uni.request({
          url: 'http://localhost:8080/api/video-analysis/hottags_table',
          method: 'GET',
          data: {
            page: this.tagTablePage - 1,
            size: this.tagTableSize,
            keyword: this.tagSearchKeyword,
            sort: `${this.tagTableSort.column === 'count' ? 'value' : this.tagTableSort.column},${this.tagTableSort.order}`
          }
        });
        const apiData=response.data
        console.log('API response:',apiData);
        if (apiData) {
          
          console.log("conse",apiData);
          if (Array.isArray(apiData.content)) {
            this.hotTags = apiData.content.map(item => ({
              id: item.id || Math.random().toString(36).substr(2, 9),
              name: item.name,
              count: item.value, // 出现次数
              videoCount: item.videoCount,
              trend: item.trend
            }));
            console.log('hotTags:', this.hotTags);
            this.tagTableTotal = apiData.totalElements || apiData.content.length;
          } else if (Array.isArray(apiData)) {
            this.hotTags = apiData.map(item => ({
              id: item.id || Math.random().toString(36).substr(2, 9),
              name: item.name,
              count: item.value,
              videoCount: item.videoCount,
              trend: item.trend
            }));
            this.tagTableTotal = apiData.length;
          } else {
            this.hotTags = [];
            this.tagTableTotal = 0;
          }
        } else {
          this.hotTags = [];
          this.tagTableTotal = 0;
        }
      } catch (error) {
        console.error('获取热门标签数据失败:', error);
        this.hotTags = [];
        this.tagTableTotal = 0;
      } finally {
        this.loadingTags = false;
      }
    },
    handleTagSearch() {
      this.tagTablePage = 1; // Reset to first page on search
      this.fetchHotTagsTableData();
    },
    changeTagPage(newPage) {
      if (newPage > 0 && newPage <= this.totalTagPages) {
        this.tagTablePage = newPage;
        this.fetchHotTagsTableData();
      }
    },
    async fetchHotTagsTreemapData() {
      try {
        const response = await uni.request({
          url: 'http://localhost:8080/api/video-analysis/hottag_wordcloud',
          method: 'GET'
        });
        // 假设后端返回数组 [{word: '搞笑', count: 150}, ...] 或 [{name: '搞笑', value: 150}, ...]
        let data = response.data;
        // 兼容后端返回格式
        if (Array.isArray(data)) {
          // 如果是name/value结构，转为word/count
          if (data.length > 0 && data[0].name && data[0].value !== undefined) {
            data = data.map(item => ({ word: item.name, count: item.value }));
          }
          this.hotTagTreemapData = data;
          this.renderTreemap(this.hotTagTreemapData);
        } else {
          this.hotTagTreemapData = [];
          this.renderTreemap([]);
        }
      } catch (error) {
        console.error('获取Treemap数据失败:', error);
        this.hotTagTreemapData = [];
        this.renderTreemap([]);
      }
    },
    handleTagSort(column) {
      if (this.tagTableSort.column === column) {
        this.tagTableSort.order = this.tagTableSort.order === 'asc' ? 'desc' : 'asc';
      } else {
        this.tagTableSort.column = column;
        this.tagTableSort.order = 'desc'; // Default to desc for new column
      }
      this.fetchHotTagsTableData();
    },
    renderTreemap(data) {
      console.log('renderTreemap', data);
      const chartDom = document.getElementById('hot-tag-treemap');
      if (!chartDom) return;
      const myChart = echarts.init(chartDom);
      const option = {
        title: {
          text: '前200个高词频的标签',
          left: 'center',
          textStyle: { fontSize: 20 }
        },
        toolbox: {
          feature: {
            saveAsImage: {}
          }
           },
        tooltip: {
          show: true,
          trigger: 'item',
          formatter: function(params) {
            return params.name + ': ' + params.value;
          }
        },
        series: [{
          type: 'treemap',
          data: data.map(item => ({
            name: item.word,
            value: item.count
          })),
          label: {
            show: true,
            fontSize: 15,
            formatter: '{b}: {c}'
          },
          roam: false, // 禁止缩放和拖拽
          nodeClick: false, // 禁止点击节点
          emphasis: { disabled: true }, // 禁止高亮
          blur: { disabled: true },
          select: { disabled: true },
          upperLabel: { show: false },
          breadcrumb: { show: false }
        }]
      };
      myChart.setOption(option);
      myChart.resize(); // 保证初始自适应
      // 监听窗口resize
      window.addEventListener('resize', () => {
        myChart.resize();
      });
    }
  },
  mounted() {
    this.checkLoginStatus();
    this.fetchHotTagStats();
    this.fetchHotTagsTableData();
    this.fetchHotTagsTreemapData(); // 只在数据加载后渲染Treemap
    this.initHotTagTrendChart(); // Call placeholder for chart
  },
  beforeDestroy() {
    // if (this.hotTagTrendChart) {
    //   this.hotTagTrendChart.dispose();
    //   this.hotTagTrendChart = null;
    // }
    // window.removeEventListener('resize', this.hotTagTrendChart && this.hotTagTrendChart.resize);
    console.log("HotTagAnalysis component destroyed, cleanup if needed.");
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

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #262626;
  margin-bottom: 24px;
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
  background-color: #fff;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  height: 400px; /* 固定高度 */
  user-select: none; /* Prevent selection on chart area */
  display: flex;
  flex-direction: column;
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
  height: calc(100% - 40px); /* Adjust if header height changes */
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

#hot-tag-treemap {
  width: 100%;
  height: 100%;
  min-height: 200px;
  flex: 1;
}

</style> 