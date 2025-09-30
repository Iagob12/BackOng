import { API_CONFIG } from '../config/api.config';
import { OAUTH2_CONFIG } from '../config/oauth2.config';

/**
 * Serviço para gerenciar autenticação OAuth2 (Google e Facebook)
 */
export const oauth2Service = {
    /**
     * Inicia o processo de login com Google
     */
    loginWithGoogle: () => {
        console.log('Redirecionando para Google OAuth2:', OAUTH2_CONFIG.GOOGLE_LOGIN_URL);
        window.location.href = OAUTH2_CONFIG.GOOGLE_LOGIN_URL;
    },

    /**
     * Inicia o processo de login com Facebook
     */
    loginWithFacebook: () => {
        console.log('Redirecionando para Facebook OAuth2:', OAUTH2_CONFIG.FACEBOOK_LOGIN_URL);
        window.location.href = OAUTH2_CONFIG.FACEBOOK_LOGIN_URL;
    },

    /**
     * Processa o callback OAuth2 após login bem-sucedido
     * Esta função é chamada quando o usuário retorna do provedor OAuth2
     */
    processOAuth2Callback: () => {
        const urlParams = new URLSearchParams(window.location.search);
        const success = urlParams.get('success');
        const token = urlParams.get('token');
        const email = urlParams.get('email');
        const name = urlParams.get('name');
        const provider = urlParams.get('provider');
        const needsPassword = urlParams.get('needsPassword') === 'true';

        if (success === 'true' && token) {
            console.log('OAuth2 login bem-sucedido:', { email, name, provider, needsPassword });
            
            // Salva as informações do usuário no localStorage
            localStorage.setItem(API_CONFIG.AUTH.TOKEN_KEY, token);
            localStorage.setItem(API_CONFIG.AUTH.USER_EMAIL_KEY, email);
            localStorage.setItem('userNome', name);
            localStorage.setItem('userProvider', provider);
            localStorage.setItem('userRole', 'USUARIO'); // Role padrão para usuários OAuth2

            // Limpa os parâmetros da URL
            window.history.replaceState({}, document.title, window.location.pathname);

            // Se o usuário precisa definir senha, redireciona para a página de completar cadastro
            if (needsPassword) {
                // Redireciona para a página de completar cadastro com as informações necessárias
                window.location.href = '/completar-cadastro?email=' + encodeURIComponent(email) + 
                    '&name=' + encodeURIComponent(name) + 
                    '&provider=' + encodeURIComponent(provider) +
                    '&needsPassword=true';
            } else {
                // Redireciona para a página inicial
                window.location.href = OAUTH2_CONFIG.REDIRECT_AFTER_SUCCESS;
            }
            
            return { success: true, user: { email, name, provider, needsPassword } };
        } else {
            const error = urlParams.get('error');
            console.error('Erro no login OAuth2:', error);
            
            // Limpa os parâmetros da URL
            window.history.replaceState({}, document.title, window.location.pathname);
            
            // Redireciona para login com mensagem de erro
            window.location.href = OAUTH2_CONFIG.REDIRECT_AFTER_ERROR + '?error=' + encodeURIComponent(error || 'Erro no login social');
            
            return { success: false, error };
        }
    },

    /**
     * Verifica se o usuário está logado via OAuth2
     */
    isOAuth2User: () => {
        return !!localStorage.getItem('userProvider');
    },

    /**
     * Obtém informações do usuário OAuth2
     */
    getOAuth2UserInfo: () => {
        const provider = localStorage.getItem('userProvider');
        if (!provider) return null;

        return {
            email: localStorage.getItem(API_CONFIG.AUTH.USER_EMAIL_KEY),
            name: localStorage.getItem('userNome'),
            provider: provider,
            role: localStorage.getItem('userRole')
        };
    },

    /**
     * Logout para usuários OAuth2
     */
    logout: () => {
        localStorage.removeItem(API_CONFIG.AUTH.TOKEN_KEY);
        localStorage.removeItem(API_CONFIG.AUTH.USER_EMAIL_KEY);
        localStorage.removeItem('userNome');
        localStorage.removeItem('userProvider');
        localStorage.removeItem('userRole');
        
        // Redireciona para login
        window.location.href = OAUTH2_CONFIG.REDIRECT_AFTER_ERROR;
    },

    /**
     * Verifica se um usuário existe pelo email
     */
    checkUserExists: async (email) => {
        try {
            const response = await fetch(`${OAUTH2_CONFIG.BACKEND_URL}/oauth2/user/exists?email=${encodeURIComponent(email)}`);
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Erro ao verificar usuário:', error);
            return { error: 'Erro ao verificar usuário' };
        }
    },

    /**
     * Obtém configurações OAuth2 do backend
     */
    getConfig: async () => {
        try {
            const response = await fetch(`${OAUTH2_CONFIG.BACKEND_URL}/oauth2/config`);
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Erro ao obter configurações OAuth2:', error);
            return null;
        }
    }
};

export default oauth2Service;
