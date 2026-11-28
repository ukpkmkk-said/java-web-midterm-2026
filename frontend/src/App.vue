<script setup>
import { ref, onMounted } from 'vue'
const page = ref('login'), username = ref(''), password = ref(''), confirmPassword = ref(''), nickname = ref(''), message = ref(''), user = ref(null), busy = ref(false)
async function api(path, method = 'GET', data) {
  const res = await fetch('/api' + path, { method, headers: data ? { 'Content-Type': 'application/json' } : {}, body: data ? JSON.stringify(data) : undefined })
  const result = await res.json()
  if (!res.ok) throw new Error(result.message || '请求失败')
  return result
}
function changePage(value) { page.value = value; message.value = ''; password.value = ''; confirmPassword.value = ''; location.hash = value }
async function currentUser() {
  try { user.value = await api('/me'); changePage('profile') }
  catch { user.value = null; changePage('login') }
}
async function submit() {
  message.value = ''
  if (!/^[a-zA-Z0-9_]{3,30}$/.test(username.value)) { message.value = '登录名须为 3-30 位字母、数字或下划线'; return }
  if (password.value.length < 6 || password.value.length > 32) { message.value = '密码须为 6-32 位'; return }
  if (page.value === 'register' && (!nickname.value.trim() || nickname.value.trim().length > 30 || password.value !== confirmPassword.value)) { message.value = '请检查昵称和确认密码'; return }
  busy.value = true
  try {
    if (page.value === 'register') {
      await api('/register', 'POST', { username: username.value, password: password.value, confirmPassword: confirmPassword.value, nickname: nickname.value })
      changePage('login'); message.value = '注册成功，请登录'
    } else { await api('/login', 'POST', { username: username.value, password: password.value }); await currentUser() }
  } catch (e) { message.value = e.message || '网络连接失败' } finally { busy.value = false }
}
async function logout() { try { await api('/logout', 'POST'); user.value = null; changePage('login'); message.value = '已退出登录' } catch { message.value = '退出失败，请重试' } }
onMounted(() => { currentUser(); window.addEventListener('hashchange', () => { if (location.hash === '#profile' && !user.value) currentUser() }) })
</script>
<template><main><section class="box"><h1>用户管理</h1><p class="subtitle">注册、登录与个人信息</p>
  <template v-if="page === 'profile' && user"><h2>个人信息</h2><p>登录名：{{ user.username }}</p><p>昵称：{{ user.nickname }}</p><p>注册时间：{{ user.createdAt }}</p><button @click="logout">退出登录</button></template>
  <template v-else><h2>{{ page === 'login' ? '登录' : '注册' }}</h2><form @submit.prevent="submit">
    <label>登录名<input v-model="username" autocomplete="username" placeholder="3-30 位字母、数字或下划线" required></label>
    <label v-if="page === 'register'">昵称<input v-model="nickname" maxlength="30" required></label>
    <label>密码<input v-model="password" type="password" :autocomplete="page === 'login' ? 'current-password' : 'new-password'" required></label>
    <label v-if="page === 'register'">确认密码<input v-model="confirmPassword" type="password" autocomplete="new-password" required></label>
    <button :disabled="busy">{{ busy ? '请稍候' : page === 'login' ? '登录' : '注册' }}</button>
  </form><p class="switch"><a href="#" @click.prevent="changePage(page === 'login' ? 'register' : 'login')">{{ page === 'login' ? '没有账号？去注册' : '已有账号？去登录' }}</a></p></template>
  <p class="message" role="status">{{ message }}</p></section></main></template>
<style>body{margin:0;background:#f3f5f8;color:#333;font:15px 'Microsoft YaHei',sans-serif}main{min-height:100vh;display:grid;place-items:center}.box{background:white;width:min(360px,calc(100vw - 64px));padding:28px 32px;border-radius:8px;box-shadow:0 3px 15px #0001}h1{font-size:23px;margin:0}.subtitle{color:#888;font-size:13px}h2{font-size:18px;margin:24px 0 16px}label{display:block;margin:14px 0}input{box-sizing:border-box;display:block;width:100%;margin-top:6px;padding:10px;border:1px solid #ccc;border-radius:4px;font:inherit}button{width:100%;padding:10px;color:white;background:#386db0;border:0;border-radius:4px;font:inherit;cursor:pointer}button:disabled{opacity:.6}.switch{text-align:center;font-size:14px}a{color:#386db0}.message{color:#b23b3b;min-height:22px;font-size:14px}</style>