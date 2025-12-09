import { useAuthApi } from '@/composables/auth-api'
import { useUiStore } from '@/stores/ui-store'
import { msalInstance } from '@/utils/msal-config'
import { jwtDecode } from 'jwt-decode'
import { defineStore } from 'pinia'
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

export const useAuthStore = defineStore('auth', () => {
  const user = ref(null)
  const route = useRoute()
  const router = useRouter()
  const uiStore = useUiStore()
  const authApi = useAuthApi()

  const token = ref(window.localStorage.getItem('token'))
  const refreshToken = ref(window.localStorage.getItem('refresh_token'))
  const authType = ref(window.localStorage.getItem('auth_type'))

  const isLogged = computed(() => {
    if (!token.value) return false
    try {
      const decoded = jwtDecode(token.value)
      const isAccessTokenExpired = decoded.exp * 1000 < Date.now()
      if (isAccessTokenExpired) {
        newTokenByRefreshToken(refreshToken.value).then((result) => {
          if (!result) {
            logout()
          }

          return !!result
        })
      }

      return !isAccessTokenExpired
    } catch (error) {
      return false
    }
  })

  const decodeUser = (token) => {
    if (!token) return null

    try {
      const decoded = jwtDecode(token)
      if (authType.value === 'AZURE') {
        return { ...decoded, email: decoded.upn }
      }
      return decoded
    } catch {
      return null
    }
  }

  const updateToken = (xRefreshToken, xToken, xAuthType = 'LOCAL') => {
    window.localStorage.setItem('token', xToken)
    window.localStorage.setItem('refresh_token', xRefreshToken)
    window.localStorage.setItem('auth_type', xAuthType)

    token.value = xToken
    refreshToken.value = xRefreshToken
    authType.value = xAuthType
  }

  const newTokenByRefreshToken = async (refreshToken) => {
    if (!refreshToken) return false

    let newAccessToken = null
    let xRefreshToken = null
    if (authType.value === 'AZURE') {
      newAccessToken = await authApi.refreshAzureToken()

      const keys = JSON.parse(
        window.sessionStorage.getItem(`msal.token.keys.${import.meta.env.VITE_AZURE_CLIENT_ID}`)
      )
      xRefreshToken = JSON.parse(window.sessionStorage.getItem(keys.refreshToken[0])).secret
    } else {
      const dataToken = await authApi.refreshToken(refreshToken)
      if (!dataToken) return false

      newAccessToken = dataToken['access_token']
      xRefreshToken = dataToken['refresh_token']
    }

    updateToken(xRefreshToken, newAccessToken, authType.value)

    return true
  }

  const doRefreshToken = async () => {
    if (!refreshToken.value) {
      logout()
      return false
    }

    let newAccessToken = null
    let xRefreshToken = null
    if (authType.value === 'AZURE') {
      newAccessToken = await authApi.refreshAzureToken()

      const keys = JSON.parse(
        window.sessionStorage.getItem(`msal.token.keys.${import.meta.env.VITE_AZURE_CLIENT_ID}`)
      )
      xRefreshToken = JSON.parse(window.sessionStorage.getItem(keys.refreshToken[0])).secret
    } else {
      const dataToken = await authApi.refreshToken(refreshToken.value)

      if (!dataToken) {
        logout()
        return false
      }

      newAccessToken = dataToken['access_token']
      xRefreshToken = dataToken['refresh_token']
    }

    updateToken(xRefreshToken, newAccessToken, authType.value)

    return true
  }

  const login = async (username, password) => {
    const data = await authApi.login(username, password)
    if (!data || data.status === 401) {
      uiStore.addToast(data.message || 'Login failed', 'error')
      return false
    }

    const xRefreshToken = data['refresh_token']
    const xToken = data['access_token']
    const xAuthType = data['type']

    if (!xToken || !xRefreshToken) return false

    updateToken(xRefreshToken, xToken, xAuthType)

    const redirect = route.query.redirect || '/'

    router.push(redirect)
    return true
  }

  const loginAzure = async () => {
    try {
      if (!msalInstance) {
        throw new Error('MSAL not initialized. Call initializeMsal() before using MSAL API.')
      }

      await msalInstance.loginPopup()

      const keys = JSON.parse(
        window.sessionStorage.getItem(`msal.token.keys.${import.meta.env.VITE_AZURE_CLIENT_ID}`)
      )
      const xRefreshToken = JSON.parse(window.sessionStorage.getItem(keys.refreshToken[0])).secret
      const xToken = JSON.parse(window.sessionStorage.getItem(keys.accessToken[0])).secret
      const xAuthType = 'AZURE'

      if (!xToken || !xRefreshToken) return uiStore.addToast('Login with Azure failed', 'error')

      updateToken(xRefreshToken, xToken, xAuthType)

      const redirect = route.query.redirect || '/'

      router.push(redirect)

      uiStore.addToast('Login with Azure successful', 'success')
    } catch (error) {
      console.error('Login failed:', error)
      uiStore.addToast('Login with Azure failed', 'error')
      router.push({ name: 'login' })
    }
  }

  const logout = async (fn = null) => {
    if (typeof fn === 'function') {
      fn()
    }

    if (authType.value === 'AZURE') {
      if (!msalInstance) {
        throw new Error('MSAL not initialized. Call initializeMsal() before using MSAL API.')
      }
      await msalInstance.logoutPopup()
    } else {
      await authApi.logout(refreshToken.value)
    }

    window.localStorage.removeItem('token')
    window.localStorage.removeItem('refresh_token')
    window.localStorage.removeItem('auth_type')

    token.value = null
    refreshToken.value = null
    authType.value = null

    user.value = null

    router.push({ name: 'login', query: { redirect: '/' } })
  }

  const initProfile = () => {
    user.value = decodeUser(token.value)
  }

  watch(token, (newToken) => {
    user.value = decodeUser(newToken)
  })

  return {
    user,
    login,
    logout,
    initProfile,
    isLogged,
    doRefreshToken,
    loginAzure,
    authType
  }
})
