import { msalInstance } from '@/utils/msal-config'

export const useAuthApi = () => {
  const login = async (username, password) => {
    try {
      const response = await fetch(`${import.meta.env.VITE_API_ENDPOINT}/auth/login`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          userName: username,
          password: password
        })
      })
      const data = await response.json()
      return data
    } catch (error) {
      console.error(error)
    }
  }

  const azureLogin = async (code) => {
    try {
      const response = await fetch(
        `${import.meta.env.VITE_API_ENDPOINT}/auth/oauth2/azure/callback`,
        {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({
            code
          })
        }
      )

      const data = await response.json()
      return data
    } catch (error) {
      console.error(error)
    }
  }

  const refreshToken = async (refreshToken) => {
    try {
      const response = await fetch(`${import.meta.env.VITE_API_ENDPOINT}/auth/token`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: refreshToken ? `Bearer ${refreshToken}` : undefined,
          'Auth-Type': window.localStorage.getItem('auth_type') || undefined
        },
        body: JSON.stringify({
          refreshToken
        })
      })
      const data = await response.json()
      return data
    } catch (error) {
      console.error(error)
    }
  }

  const logout = async (refreshToken) => {
    if (!refreshToken) return
    try {
      await fetch(`${import.meta.env.VITE_API_ENDPOINT}/auth/logout`, {
        method: 'POST',
        headers: {
          Authorization: `Bearer ${refreshToken}`
        }
      })
    } catch (error) {
      console.error(error)
    }
  }

  const refreshAzureToken = async () => {
    if (!msalInstance) {
      throw new Error('MSAL not initialized. Call initializeMsal() before using MSAL API.')
    }

    try {
      const accounts = msalInstance.getAllAccounts()
      if (accounts.length === 0) {
        throw new Error('No accounts found. Please login first.')
      }

      const silentRequest = {
        scopes: ['https://graph.microsoft.com/User.Read'],
        account: accounts[0]
      }

      const silentResponse = await msalInstance.acquireTokenSilent(silentRequest)
      return silentResponse.accessToken
    } catch (error) {
      if (error.name === 'InteractionRequiredAuthError') {
        try {
          const interactiveRequest = {
            scopes: ['https://graph.microsoft.com/User.Read']
          }

          const interactiveResponse = await msalInstance.acquireTokenPopup(interactiveRequest)
          return interactiveResponse.accessToken
        } catch (interactiveError) {
          throw new Error('Token acquisition failed. Please login again.')
        }
      }

      throw new Error('Unexpected error during token acquisition.')
    }
  }

  return { login, refreshToken, azureLogin, logout, refreshAzureToken }
}
