import Vue from 'vue'
import Vuex from 'vuex'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || '{}')
  },
  getters: {
    token: state => state.token,
    user: state => state.user,
    isLoggedIn: state => !!state.token
  },
  mutations: {
    SET_TOKEN(state, token) {
      state.token = token
      if (token) {
        localStorage.setItem('token', token)
      } else {
        localStorage.removeItem('token')
      }
    },
    SET_USER(state, user) {
      state.user = user
      if (user && Object.keys(user).length > 0) {
        localStorage.setItem('user', JSON.stringify(user))
      } else {
        localStorage.removeItem('user')
      }
    },
    LOGOUT(state) {
      state.token = ''
      state.user = {}
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    }
  },
  actions: {
    login({ commit }, loginData) {
      commit('SET_TOKEN', loginData.token)
      commit('SET_USER', loginData.user)
    },
    logout({ commit }) {
      commit('LOGOUT')
    },
    updateUser({ commit }, user) {
      commit('SET_USER', user)
    }
  },
  modules: {
  }
})
