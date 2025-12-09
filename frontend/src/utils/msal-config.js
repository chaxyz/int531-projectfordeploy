import { PublicClientApplication } from '@azure/msal-browser'

export const msalConfig = {
  auth: {
    clientId: import.meta.env.VITE_AZURE_CLIENT_ID,
    authority: 'https://login.microsoftonline.com/' + import.meta.env.VITE_AZURE_TENANT_ID,
    redirectUri: window.location.origin + '/ssi2/login',
    postLogoutUri: window.location.origin + '/ssi2/login'
  }
}

export const graphScopes = {
  scopes: ['user.read', 'openid', 'profile', 'offline_access']
}

export const msalInstance = new PublicClientApplication(msalConfig)
