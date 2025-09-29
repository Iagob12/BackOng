// Configurações OAuth2 para o frontend
export const OAUTH2_CONFIG = {
    // URLs do backend
    BACKEND_URL: 'http://localhost:8080',
    
    // Endpoints OAuth2
    ENDPOINTS: {
        GOOGLE_LOGIN: '/oauth2/authorization/google',
        FACEBOOK_LOGIN: '/oauth2/authorization/facebook',
        CALLBACK: '/login/oauth2/code/google',
        STATUS: '/oauth2/status',
        PROVIDERS: '/oauth2/providers',
        CONFIG: '/oauth2/config'
    },
    
    // URLs completas
    GOOGLE_LOGIN_URL: 'http://localhost:8080/oauth2/authorization/google',
    FACEBOOK_LOGIN_URL: 'http://localhost:8080/oauth2/authorization/facebook',
    
    // Configurações de redirecionamento
    REDIRECT_AFTER_SUCCESS: '/inicial',
    REDIRECT_AFTER_ERROR: '/login',
    
    // Configurações de timeout
    LOGIN_TIMEOUT: 30000, // 30 segundos
    
    // Mensagens
    MESSAGES: {
        REDIRECTING_GOOGLE: 'Redirecionando para Google...',
        REDIRECTING_FACEBOOK: 'Redirecionando para Facebook...',
        PROCESSING: 'Processando autenticação social...',
        SUCCESS: 'Login realizado com sucesso! Redirecionando...',
        ERROR: 'Erro no login social. Tente novamente.',
        TIMEOUT: 'Tempo limite excedido. Tente novamente.'
    }
};

export default OAUTH2_CONFIG;
