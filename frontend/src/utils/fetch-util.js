import { useAuthStore } from '@/stores/auth-store'

export const getAuthType = () => {
  const authType = localStorage.getItem('auth_type')
  return authType
}

export const getToken = () => {
  const token = localStorage.getItem('token')
  return token
}

export const getRefreshToken = () => {
  const refreshToken = localStorage.getItem('refresh_token')
  return refreshToken
}

export const fetchApi = async (url, options = {}) => {
  const userStore = useAuthStore()
  try {
    const token = getToken()
    const response = await fetch(url, {
      ...options,
      headers: {
        'Content-Type': 'application/json',
        Authorization: token ? `Bearer ${token}` : undefined,
        'Auth-Type': getAuthType()
      }
    })

    if (response.status === 401) {
      const refreshed = await userStore.doRefreshToken()
      if (refreshed) return fetchApi(url, options)
    }

    if (!response.ok) {
      const contentType = response.headers.get('content-type')
      if (contentType && contentType.includes('application/json')) {
        return response.json()
      }

      return { status: response.status, error: true, message: 'An error occurred' }
    }

    const data = await response.json()

    return data
  } catch (error) {
    return { status: 400, error: true, message: 'An error occurred' }
  }
}

export const fetchApiResponse = async (url, options = {}) => {
  const userStore = useAuthStore()
  try {
    const token = getToken()
    const response = await fetch(url, {
      ...options,
      headers: {
        Authorization: token ? `Bearer ${token}` : undefined,
        'Auth-Type': getAuthType()
      }
    })

    if (response.status === 401) {
      const refreshed = await userStore.doRefreshToken()
      if (refreshed) return fetchApi(url, options)
    }

    if (!response.ok) {
      const contentType = response.headers.get('content-type')
      if (contentType && contentType.includes('application/json')) {
        return response.json()
      }

      return { status: response.status, error: true, message: 'An error occurred' }
    }

    return response
  } catch (error) {
    return { status: 400, error: true, message: 'An error occurred' }
  }
}

const getItems = async (url) => {
  return fetchApi(url)
}

const getItemById = async (url, id, options = {}) => {
  const token = getToken()
  return await fetchApi(`${url}/${id}`, {
    ...options,
    headers: {
      Authorization: token ? `Bearer ${token}` : undefined,
      'Auth-Type': getAuthType()
    }
  })
}

const createItem = async (url, item) => {
  const token = getToken()
  return fetchApi(url, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: token ? `Bearer ${token}` : undefined,
      'Auth-Type': getAuthType()
    },
    body: JSON.stringify(item)
  })
}

const updateItemPatch = async (url, id, item) => {
  const token = getToken()
  return fetchApi(`${url}/${id}`, {
    method: 'PATCH',
    headers: {
      'Content-Type': 'application/json',
      Authorization: token ? `Bearer ${token}` : undefined,
      'Auth-Type': getAuthType()
    },
    body: JSON.stringify(item)
  })
}

const updateItemPut = async (url, id, item) => {
  const token = getToken()
  return fetchApi(`${url}/${id}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      Authorization: token ? `Bearer ${token}` : undefined,
      'Auth-Type': getAuthType()
    },
    body: JSON.stringify(item)
  })
}

const deleteItem = async (url, id) => {
  const token = getToken()
  return fetchApi(`${url}/${id}`, {
    method: 'DELETE',
    headers: {
      'Content-Type': 'application/json',
      Authorization: token ? `Bearer ${token}` : undefined,
      'Auth-Type': getAuthType()
    }
  })
}

export { createItem, deleteItem, getItemById, getItems, updateItemPatch, updateItemPut }
