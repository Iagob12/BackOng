import React, { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { authService } from '../../services/api';
import { oauth2Service } from '../../services/oauth2';
import { API_CONFIG } from '../../config/api.config';

export default function OAuth2Callback() {
    const [searchParams] = useSearchParams();
    const navigate = useNavigate();
    const [loading, setLoading] = useState(true);
    const [message, setMessage] = useState('Processando login...');

    useEffect(() => {
        const processCallback = async () => {
            try {
                const success = searchParams.get('success');
                const token = searchParams.get('token');
                const email = searchParams.get('email');
                const name = searchParams.get('name');
                const provider = searchParams.get('provider');
                const needsPassword = searchParams.get('needsPassword') === 'true';
                const accountLinked = searchParams.get('accountLinked') === 'true';

                if (success === 'true' && token) {
                    // Salva as informações do usuário no localStorage
                    localStorage.setItem(API_CONFIG.AUTH.TOKEN_KEY, token);
                    localStorage.setItem(API_CONFIG.AUTH.USER_EMAIL_KEY, email);
                    localStorage.setItem('userNome', name);
                    localStorage.setItem('userProvider', provider);
                    localStorage.setItem('userRole', 'USUARIO');

                    if (needsPassword) {
                        // Usuário precisa definir senha
                        setMessage('Login realizado com sucesso! Agora você precisa definir uma senha para sua conta.');
                        setTimeout(() => {
                            navigate('/completar-cadastro', { 
                                state: { 
                                    email, 
                                    name, 
                                    provider,
                                    needsPassword: true 
                                } 
                            });
                        }, 2000);
                    } else {
                        // Usuário já tem senha ou conta vinculada
                        setMessage('Login realizado com sucesso! Redirecionando...');
                        setTimeout(() => {
                            navigate('/inicial');
                        }, 1500);
                    }
                } else {
                    const error = searchParams.get('error');
                    setMessage(`Erro no login: ${error || 'Erro desconhecido'}`);
                    setTimeout(() => {
                        navigate('/login');
                    }, 3000);
                }
            } catch (error) {
                console.error('Erro ao processar callback OAuth2:', error);
                setMessage('Erro ao processar login. Redirecionando...');
                setTimeout(() => {
                    navigate('/login');
                }, 3000);
            } finally {
                setLoading(false);
            }
        };

        processCallback();
    }, [searchParams, navigate]);

    return (
        <div style={{
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            minHeight: '100vh',
            padding: '20px',
            textAlign: 'center'
        }}>
            <div style={{
                background: '#f8f9fa',
                padding: '40px',
                borderRadius: '12px',
                boxShadow: '0 4px 6px rgba(0, 0, 0, 0.1)',
                maxWidth: '500px'
            }}>
                {loading ? (
                    <div className="loading-with-text">
                        <div className="spinner"></div>
                        <h2>Processando...</h2>
                    </div>
                ) : (
                    <div>
                        <h2>OAuth2 Callback</h2>
                        <p style={{ fontSize: '16px', color: '#666' }}>{message}</p>
                    </div>
                )}
            </div>
        </div>
    );
}
