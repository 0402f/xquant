import { defineStore } from 'pinia'
import { loginApi, meApi } from '../api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('xquant_token') || '',
    user: JSON.parse(localStorage.getItem('xquant_user') || 'null')
  }),
  getters: {
    isLogin: (state) => !!state.token,
    isAdmin: (state) => state.user?.role === 'ADMIN'
  },
  actions: {
    async login(payload) {
      const data = await loginApi(payload)
      this.token = data.token
      this.user = data.user
      localStorage.setItem('xquant_token', this.token)
      localStorage.setItem('xquant_user', JSON.stringify(this.user))
    },
    async fetchMe() {
      const user = await meApi()
      this.user = user
      localStorage.setItem('xquant_user', JSON.stringify(this.user))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('xquant_token')
      localStorage.removeItem('xquant_user')
    }
  }
})
