<template>
  <div class="login-container">
    <div class="login-box">
      <h1>登录</h1>
      <!-- <form @submit.prevent="handleLogin"> -->
        <div class="input-group">
          <input 
            type="username" 
            v-model="username" 
            placeholder="请输入用户名"
            required
          />
        </div>
        <div class="input-group">
          <input 
            type="password" 
            v-model="password" 
            placeholder="请输入密码"
            required
          />
        </div>
        <div class="options">
          <a href="#" class="forgot" @click.prevent="forgotPassword">忘记密码？</a>
        </div>
        <button class="sign-in" @click="goTodashboard">登录</button>
        <div class="register-link">
          还没有账号？<a @click="goToRegister">立即注册</a>
        </div>
      <!-- </form> -->
    </div>
  </div>
</template>

<script>
export default {
  name: 'Login',
  data() {
    return {
      username: '',
      password: ''
    }
  },
  methods: {
    async handleLogin() {
      // 表单验证
      if (!this.username || !this.password) {
        uni.showToast({
          title: '请输入用户名和密码',
          icon: 'none'
        });
        return;
      }

      // 显示加载提示
      uni.showLoading({
        title: '登录中...'
      });

      try {
        // 模拟API调用，实际项目中应该使用真实后端API
        // 为了演示目的，这里直接保存用户信息并跳转
        setTimeout(() => {
          // 保存用户信息到本地存储
          uni.setStorageSync('isLoggedIn', true);
          uni.setStorageSync('userName', this.username);
          
          uni.showToast({
            title: '登录成功',
            icon: 'success'
          });

          // 跳转到dashboard页面
          uni.reLaunch({
            url: '/pages/dashboard'
          });
          
          uni.hideLoading();
        }, 1000);
        
        /* 真实API调用示例（保留注释）
        const response = await uni.request({
          url: 'http://localhost:8080/api/users/login',
          method: 'POST',
          data: {
            username: this.username,
            password: this.password
          }
        });

        if (response.data.success) {
          // 登录成功
          const userData = response.data.user;
          uni.setStorageSync('isLoggedIn', true);
          uni.setStorageSync('userName', this.username);
          
          uni.showToast({
            title: '登录成功',
            icon: 'success'
          });

          // 跳转到dashboard页面
          uni.reLaunch({
            url: '/pages/dashboard/index'
          });
        } else {
          // 登录失败
          uni.showToast({
            title: response.data.message || '登录失败',
            icon: 'none'
          });
        }
        */
      } catch (error) {
        console.error('登录请求失败:', error);
        uni.showToast({
          title: '网络错误，请稍后重试',
          icon: 'none'
        });
        uni.hideLoading();
      }
    },
    forgotPassword() {
      // TODO: Implement forgot password logic
    },
    goToRegister() {
      uni.navigateTo({
        url: '/pages/register'
      });
    },
    goTodashboard() {
      this.handleLogin(); // 使用handleLogin方法替代原来的直接跳转
    }
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: url('https://s2.loli.net/2024/04/27/tcOJTpgzvYi8XFU.jpg') center/cover no-repeat;
  padding: 20px;
}

.login-box {
  background: rgba(255, 255, 255, 0.95);
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 400px;
  backdrop-filter: blur(10px);
}

h1 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
  font-size: 28px;
}

.input-group {
  margin-bottom: 20px;
}

input[type="username"],
input[type="password"] {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background: #f5f5f5;
  font-size: 16px;
}

.options {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-bottom: 20px;
}

.forgot {
  color: #00c853;
  text-decoration: none;
  font-size: 14px;
}

.sign-in {
  width: 100%;
  padding: 12px;
  background: #00c853;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.sign-in:hover {
  background: #00a844;
}

.register-link {
  text-align: center;
  margin-top: 20px;
  color: #666;
}

.register-link a {
  color: #00c853;
  text-decoration: none;
  cursor: pointer;
}
</style> 