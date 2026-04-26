<template>
  <div class="register-container">
    <div class="register-box">
      <h1>注册</h1>
      <form @submit.prevent="handleRegister">
        <div class="input-group">
          <input 
            type="text" 
            v-model="username" 
            placeholder="请输入用户名"
            required
          />
        </div>
        <div class="input-group">
          <input 
            type="email" 
            v-model="email" 
            placeholder="请输入邮箱"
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
        <div class="input-group">
          <input 
            type="password" 
            v-model="confirmPassword" 
            placeholder="请确认密码"
            required
          />
        </div>
        <button type="submit" class="register-btn">注册</button>
        <div class="login-link">
          已有账号？<a @click="goToLogin">立即登录</a>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Register',
  data() {
    return {
      username: '',
      email: '',
      password: '',
      confirmPassword: ''
    }
  },
  methods: {
    handleRegister() {
      if (this.password !== this.confirmPassword) {
        uni.showToast({
          title: '两次输入的密码不一致！',
          icon: 'none'
        });
        return;
      }
      // TODO: Implement register logic
      console.log('Register attempt:', { 
        username: this.username,
        email: this.email,
        password: this.password 
      });
    },
    goToLogin() {
      uni.navigateTo({
        url: '/pages/login'
      });
    }
  }
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: url('https://s2.loli.net/2024/04/27/tcOJTpgzvYi8XFU.jpg') center/cover no-repeat;
  padding: 20px;
}

.register-box {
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

input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background: #f5f5f5;
  font-size: 16px;
}

.register-btn {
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

.register-btn:hover {
  background: #00a844;
}

.login-link {
  text-align: center;
  margin-top: 20px;
  color: #666;
}

.login-link a {
  color: #00c853;
  text-decoration: none;
  cursor: pointer;
}
</style> 