<template>
  <div class="start-page">
    <div class="header" style="flex-direction: column; gap: 5px; margin-bottom: 40px; border-radius: 8px;">
      <h1>Student Name: Hamza Yuksel</h1>
      <h2>Group: P3232</h2>
      <h2>Variant: 93845</h2>
    </div>
    
    <div class="auth-container">
      <div class="tabs">
        <button :class="{ active: isLogin }" @click="isLogin = true">Login</button>
        <button :class="{ active: !isLogin }" @click="isLogin = false">Register</button>
      </div>
      
      <form @submit.prevent="handleSubmit">
        <div class="form-group">
          <label>Username</label>
          <input v-model="username" type="text" required />
        </div>
        <div class="form-group">
          <label>Password</label>
          <input v-model="password" type="password" required />
        </div>
        <button type="submit" class="submit-btn">{{ isLogin ? 'Login' : 'Register' }}</button>
        <p v-if="error" class="error">{{ error }}</p>
        <p v-if="successMessage" class="success">{{ successMessage }}</p>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const route = useRoute()
const isLogin = ref(true)
const username = ref('')
const password = ref('')
const error = ref('')
const successMessage = ref('')

onMounted(() => {
  if (route.query.error === 'login_required') {
    error.value = 'Please log in to access the application.'
  }
})

const API_URL = '/lab-jsf-app/api/auth'

const handleSubmit = async () => {
  error.value = ''
  successMessage.value = ''
  try {
    const endpoint = isLogin.value ? '/login' : '/register'
    const response = await axios.post(`${API_URL}${endpoint}`, {
      username: username.value,
      passwordHash: password.value // Sending raw password, hashed on server
    })
    
    if (isLogin.value) {
      localStorage.setItem('token', response.data.token)
      localStorage.setItem('username', response.data.username)
      router.push('/main')
    } else {
      successMessage.value = 'Registration successful! Please login.'
      isLogin.value = true
    }
  } catch (e) {
    error.value = e.response?.data?.error || 'An error occurred'
  }
}
</script>

<style scoped>
.start-page {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
}


.auth-container {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 400px;
}

.tabs {
  display: flex;
  margin-bottom: 1.5rem;
  border-bottom: 1px solid #eee;
}

.tabs button {
  flex: 1;
  padding: 0.75rem;
  border: none;
  background: none;
  cursor: pointer;
  font-weight: 600;
  color: #666;
}

.tabs button.active {
  color: #4f46e5; /* Updated to match global theme */
  border-bottom: 2px solid #4f46e5;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: #555;
}

.form-group input {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
}

.submit-btn {
  width: 100%;
  padding: 0.75rem;
  background: #4f46e5; /* Updated to match global theme */
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 1rem;
  cursor: pointer;
  transition: background 0.2s;
}

.submit-btn:hover {
  background: #3b82f6;
}

.error {
  color: #ff4444;
  margin-top: 1rem;
  text-align: center;
}

.success {
  color: #4caf50;
  margin-top: 1rem;
  text-align: center;
  font-weight: bold;
}
</style>
