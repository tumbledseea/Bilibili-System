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
          <li class="active"><a href="javascript:;" @click="navigateTo('/pages/video')"><span class="icon">💬</span>视频统计</a></li>
          <li ><a href="javascript:;" @click="navigateTo('/pages/comment')"><span class="icon">💬</span>评论统计</a></li>
          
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
        <div class="page-header">
          <h2>视频数据详情</h2>
        </div>

        <div class="video-search-container">
          <div class="table-toolbar">
            <div class="show-entries">
              <span>显示</span>
              <select v-model="entriesPerPage" @change="handlePageSizeChange">
                <option value="10">10</option>
                <option value="25">25</option>
                <option value="50">50</option>
                <option value="100">100</option>
              </select>
              <span>条目</span>
            </div>
            <div class="search-box">
              <span>搜索:</span>
              <input 
                type="text" 
                v-model="searchQuery" 
                placeholder="搜索视频标题、作者..."
                @keyup.enter="handleSearch" 
              />
              <button class="search-btn" @click="handleSearch">搜索</button>
            </div>
          </div>

          <div v-if="loading" class="loading-state">
            <div class="loading-spinner"></div>
            <p>加载中...</p>
          </div>

          <div v-else-if="error" class="error-state">
            <p>{{ error }}</p>
            <button @click="fetchVideoData(currentPage, entriesPerPage)" class="retry-button">重试</button>
          </div>

          <div v-else>
            <table class="video-table">
              <thead>
                <tr>
                  <th class="sortable" @click="sortByField('title')">
                    视频标题
                    <span class="sort-icon" v-if="sortField === 'title'">
                      {{ sortOrder === 'asc' ? '↑' : '↓' }}
                    </span>
                  </th>
                  <th>标签</th>
                  <th class="sortable" @click="sortByField('category')">
                    分类
                    <span class="sort-icon" v-if="sortField === 'category'">
                      {{ sortOrder === 'asc' ? '↑' : '↓' }}
                    </span>
                  </th>
                  <th class="sortable" @click="sortByField('author')">
                    作者
                    <span class="sort-icon" v-if="sortField === 'author'">
                      {{ sortOrder === 'asc' ? '↑' : '↓' }}
                    </span>
                  </th>
                  <th class="sortable" @click="sortByField('publishTime')">
                    发布时间
                    <span class="sort-icon" v-if="sortField === 'publishTime'">
                      {{ sortOrder === 'asc' ? '↑' : '↓' }}
                    </span>
                  </th>
                  <th>链接</th>
                  <th class="sortable" @click="sortByField('viewCount')">
                    播放量
                    <span class="sort-icon" v-if="sortField === 'viewCount'">
                      {{ sortOrder === 'asc' ? '↑' : '↓' }}
                    </span>
                  </th>
                  <th class="sortable" @click="sortByField('danmuCount')">
                    弹幕数
                    <span class="sort-icon" v-if="sortField === 'danmuCount'">
                      {{ sortOrder === 'asc' ? '↑' : '↓' }}
                    </span>
                  </th>
                  <th class="sortable" @click="sortByField('commentCount')">
                    评论数
                    <span class="sort-icon" v-if="sortField === 'commentCount'">
                      {{ sortOrder === 'asc' ? '↑' : '↓' }}
                    </span>
                  </th>
                  <th class="sortable" @click="sortByField('favoriteCount')">
                    收藏数
                    <span class="sort-icon" v-if="sortField === 'favoriteCount'">
                      {{ sortOrder === 'asc' ? '↑' : '↓' }}
                    </span>
                  </th>
                  <th class="sortable" @click="sortByField('likeCount')">
                    点赞数
                    <span class="sort-icon" v-if="sortField === 'likeCount'">
                      {{ sortOrder === 'asc' ? '↑' : '↓' }}
                    </span>
                  </th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(item, index) in videos" :key="item.id || index">
                  <td class="video-title-cell" :title="item.title">{{ item.title || '未知标题' }}</td>
                  <td class="tags-cell">
                    <span v-for="(tag, tagIndex) in (item.tags ? item.tags.split(',') : [])" :key="tagIndex" class="tag">
                      {{ tag }}
                    </span>
                  </td>
                  <td>{{ item.category || '未分类' }}</td>
                  <td>{{ item.author || '未知作者' }}</td>
                  <td class="time-cell">{{ formatDate(item.publishTime) }}</td>
                  <td class="url-cell">
                    <a v-if="item.url" :href="item.url" target="_blank" class="video-link">
                      观看视频
                    </a>
                    <span v-else>无链接</span>
                  </td>
                  <td class="count-cell">{{ formatNumber(item.viewCount) }}</td>
                  <td class="count-cell">{{ formatNumber(item.danmuCount) }}</td>
                  <td class="count-cell">{{ formatNumber(item.commentCount) }}</td>
                  <td class="count-cell">{{ formatNumber(item.favoriteCount) }}</td>
                  <td class="count-cell">{{ formatNumber(item.likeCount) }}</td>
                </tr>
              </tbody>
            </table>

            <div v-if="videos.length === 0" class="no-data-state">
              <p>暂无视频数据</p>
            </div>

            <div class="pagination-container" v-if="totalElements > 0">
              <div class="page-info">
                显示 {{ (currentPage * entriesPerPage) + 1 }} 到 
                {{ Math.min((currentPage + 1) * entriesPerPage, totalElements) }} 
                条，共 {{ totalElements }} 条记录
              </div>
              <div class="pagination">
                <a 
                  href="#" 
                  :class="{ disabled: currentPage === 0 }" 
                  @click.prevent="currentPage > 0 && handlePageChange(currentPage - 1)"
                >
                  &laquo; 上一页
                </a>
                
                <template v-if="totalPages <= 7">
                  <a 
                    v-for="i in totalPages" 
                    :key="i-1" 
                    href="#" 
                    :class="{ active: currentPage === i-1 }"
                    @click.prevent="handlePageChange(i-1)"
                  >
                    {{ i }}
                  </a>
                </template>
                
                <template v-else>
                  <!-- 始终显示第一页 -->
                  <a 
                    href="#" 
                    :class="{ active: currentPage === 0 }"
                    @click.prevent="handlePageChange(0)"
                  >
                    1
                  </a>
                  
                  <!-- 当前页靠近开始，显示前5页 -->
                  <template v-if="currentPage < 4">
                    <a 
                      v-for="i in 4" 
                      :key="i"
                      href="#" 
                      :class="{ active: currentPage === i }"
                      @click.prevent="handlePageChange(i)"
                    >
                      {{ i+1 }}
                    </a>
                    <span>...</span>
                    <a 
                      href="#" 
                      @click.prevent="handlePageChange(totalPages-1)"
                    >
                      {{ totalPages }}
                    </a>
                  </template>
                  
                  <!-- 当前页靠近结束，显示最后5页 -->
                  <template v-else-if="currentPage >= totalPages - 4">
                    <span>...</span>
                    <a 
                      v-for="i in 4" 
                      :key="totalPages-5+i"
                      href="#" 
                      :class="{ active: currentPage === totalPages-5+i }"
                      @click.prevent="handlePageChange(totalPages-5+i)"
                    >
                      {{ totalPages-4+i }}
                    </a>
                  </template>
                  
                  <!-- 当前页在中间，显示当前页附近的页码 -->
                  <template v-else>
                    <span>...</span>
                    <a 
                      v-for="i in 3" 
                      :key="currentPage-2+i"
                      href="#" 
                      :class="{ active: currentPage === currentPage-1+i }"
                      @click.prevent="handlePageChange(currentPage-1+i)"
                    >
                      {{ currentPage+i }}
                    </a>
                    <span>...</span>
                    <a 
                      href="#" 
                      @click.prevent="handlePageChange(totalPages-1)"
                    >
                      {{ totalPages }}
                    </a>
                  </template>
                </template>
                
                <a 
                  href="#" 
                  :class="{ disabled: currentPage >= totalPages - 1 }" 
                  @click.prevent="currentPage < totalPages - 1 && handlePageChange(currentPage + 1)"
                >
                  下一页 &raquo;
                </a>
              </div>
            </div>
          </div>
        </div>
      </main>
    </div>
  </div>
</template>

<script>
export default {
  name: 'VideoAnalysis',
  data() {
    return {
      username: '未登录',
      isDarkMode: false,
      isSidebarCollapsed: false,
      entriesPerPage: 10,
      currentPage: 0,
      searchQuery: '',
      videos: [],
      loading: false,
      error: null,
      totalElements: 0,
      totalPages: 0,
      sortField: 'publishTime',
      sortOrder: 'desc'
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
          sidebar.style.width = '60px';
          mainContainer.style.marginLeft = '60px';
        } else {
          sidebar.style.width = '240px';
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
    async fetchVideoData(page = 0, size = 10, keyword = '') {
      this.loading = true;
      this.error = null;
      try {
        // 构建排序参数
        const sortParam = this.sortField === 'likeCount' ? 'likeCount,' + this.sortOrder : 
                  this.sortField === 'author' ? 'author,' + this.sortOrder : 
                  this.sortField === 'publishTime' ? 'publishTime,' + this.sortOrder :
                  this.sortField === 'title' ? 'title,' + this.sortOrder :
                  this.sortField === 'category' ? 'category,' + this.sortOrder :
                  this.sortField === 'danmuCount' ? 'danmuCount,' + this.sortOrder :
                  this.sortField === 'viewCount' ? 'viewCount,' + this.sortOrder :
                  this.sortField === 'favoriteCount' ? 'favoriteCount,' + this.sortOrder :
                  this.sortField === 'commentCount' ? 'commentCount,' + this.sortOrder :
                  'likeCount,desc'; // 默认按点赞数降序
                  
        console.log('请求参数:', { page, size, keyword, sort: sortParam });
        
        // 构建URL查询字符串
        const url = `http://localhost:8080/api/video-analysis/videos?page=${page}&size=${size}` + 
                    (keyword ? `&keyword=${encodeURIComponent(keyword)}` : '') + 
                    `&sort=${encodeURIComponent(sortParam)}`;
        
        console.log('请求URL:', url);
        
        const response = await uni.request({
          url: url,
          method: 'GET'
        });
        
        console.log('API Response:', response);
        
        if (response.statusCode === 200 && response.data) {
          this.videos = response.data.content;
          this.totalElements = response.data.totalElements;
          this.totalPages = response.data.totalPages;
          this.currentPage = response.data.currentPage;
          // 移除强制重置排序字段的条件，允许所有字段正常排序
        } else {
          throw new Error('获取数据失败');
        }
      } catch (error) {
        console.error('获取视频数据失败:', error);
        this.error = '获取数据失败，请稍后重试';
        uni.showToast({
          title: '获取数据失败',
          icon: 'none',
          duration: 2000
        });
      } finally {
        this.loading = false;
      }
    },
    formatDate(dateString) {
      if (!dateString) return '';
      const date = new Date(dateString);
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit',
        timeZone:'UTC'
      });
    },
    handleSearch() {
      this.fetchVideoData(0, this.entriesPerPage, this.searchQuery);
    },
    handlePageChange(page) {
      this.fetchVideoData(page, this.entriesPerPage, this.searchQuery);
    },
    handlePageSizeChange() {
      this.fetchVideoData(0, this.entriesPerPage, this.searchQuery);
    },
    sortByField(field) {
      if (this.sortField === field) {
        this.sortOrder = this.sortOrder === 'asc' ? 'desc' : 'asc';
      } else {
        this.sortField = field;
        this.sortOrder = 'desc'; // 默认降序排列
      }
      
      // 通过API重新获取排序后的数据
      this.fetchVideoData(this.currentPage, this.entriesPerPage, this.searchQuery);
    },
    formatNumber(number) {
      if (number === null || number === undefined) return '0';
      
      if (number >= 100000000) {
        return (number / 100000000).toFixed(1) + '亿';
      } else if (number >= 10000) {
        return (number / 10000).toFixed(1) + '万';
      } else {
        return number.toString();
      }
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
    }
  },
  mounted() {
    this.checkLoginStatus();
    this.fetchVideoData();
  }
}
</script>

<style scoped>
.dashboard {
  display: flex;
  min-height: 100vh;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, "Noto Sans", sans-serif;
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
  transition: width 0.3s;
  overflow-x: hidden;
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
  margin-top: 0;
  white-space: nowrap;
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
  white-space: nowrap;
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
  white-space: nowrap;
}

.main-container {
  margin-left: 240px;
  flex-grow: 1;
  display: flex;
  flex-direction: column;
  transition: margin-left 0.3s;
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
  z-index: 900;
}

.menu-toggle {
  font-size: 20px;
  cursor: pointer;
  padding: 0 8px;
}

.content-area {
  padding: 24px;
  flex-grow: 1;
  background-color: #f0f2f5;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  font-size: 20px;
  font-weight: 600;
  margin-top: 0;
  margin-bottom: 16px;
  color: #1890ff;
}

.video-search-container {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  padding: 24px;
  overflow-x: auto;
}

.table-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.show-entries {
  display: flex;
  align-items: center;
  gap: 8px;
}

.show-entries select {
  padding: 6px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  background-color: #fff;
  outline: none;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 8px;
}

.search-box input {
  padding: 6px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  min-width: 200px;
  outline: none;
}

.search-box input:focus {
  border-color: #1890ff;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
}

.search-btn {
  background-color: #1890ff;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 6px 12px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.search-btn:hover {
  background-color: #40a9ff;
}

.video-table {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 16px;
}

.video-table th,
.video-table td {
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
  text-align: left;
}

.video-table th {
  background-color: #fafafa;
  font-weight: 500;
  color: #595959;
}

.sortable {
  cursor: pointer;
  position: relative;
}

.sortable:hover {
  background-color: #e6f7ff;
}

.sort-icon {
  margin-left: 4px;
  font-size: 12px;
  display: inline-block;
}

.video-title-cell {
  max-width: 300px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.tags-cell {
  max-width: 200px;
  white-space: normal;
}

.tag {
  display: inline-block;
  background-color: #e6f7ff;
  color: #1890ff;
  padding: 2px 6px;
  border-radius: 4px;
  margin-right: 4px;
  margin-bottom: 4px;
  font-size: 12px;
}

.time-cell {
  white-space: nowrap;
}

.count-cell {
  text-align: right;
  font-family: monospace;
  white-space: nowrap;
}

.url-cell {
  white-space: nowrap;
  text-align: center;
}

.video-link {
  color: #1890ff;
  text-decoration: none;
}

.video-link:hover {
  text-decoration: underline;
}

.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  flex-wrap: wrap;
  gap: 16px;
}

.page-info {
  color: #595959;
  font-size: 14px;
}

.pagination {
  display: flex;
  gap: 4px;
}

.pagination a, .pagination span {
  padding: 6px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  text-decoration: none;
  color: #595959;
  transition: all 0.3s;
  font-size: 14px;
}

.pagination a:hover:not(.disabled, .active) {
  border-color: #1890ff;
  color: #1890ff;
}

.pagination a.active {
  background-color: #1890ff;
  color: #fff;
  border-color: #1890ff;
}

.pagination a.disabled {
  color: #d9d9d9;
  cursor: not-allowed;
}

.pagination span {
  border: none;
  padding: 6px 4px;
}

.user-actions {
  display: flex;
  align-items: center;
}

.theme-switcher span {
  cursor: pointer;
  font-size: 20px;
  margin: 0 8px;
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

.loading-state,
.error-state,
.no-data-state {
  text-align: center;
  padding: 40px;
  margin: 20px 0;
  border-radius: 8px;
  background-color: #fff;
}

.loading-spinner {
  border: 4px solid rgba(0, 0, 0, 0.1);
  border-top: 4px solid #1890ff;
  border-radius: 50%;
  width: 40px;
  height: 40px;
  animation: spin 1s linear infinite;
  margin: 0 auto 16px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.error-state {
  color: #ff4d4f;
}

.retry-button {
  margin-top: 16px;
  background-color: #1890ff;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 8px 16px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.retry-button:hover {
  background-color: #40a9ff;
}

* {
  user-select: text !important;
  -webkit-user-select: text !important;
  -moz-user-select: text !important;
  -ms-user-select: text !important;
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


@media screen and (max-width: 768px) {
  .sidebar {
    width: 60px;
  }
  
  .sidebar-header h1,
  .sidebar nav ul li a span:not(.icon),
  .nav-category {
    display: none;
  }
  
  .main-container {
    margin-left: 60px;
  }
  
  .table-toolbar {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .search-box {
    width: 100%;
  }
  
  .search-box input {
    flex-grow: 1;
  }
  
  .pagination-container {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style> 