import React, { useState, useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { vincularContaService } from '../../services/api';
import { API_CONFIG } from '../../config/api.config';
import ErrorMessage from '../../components/ErrorMessage';
import '../../Styles/Cadastro/style.css';
import '../../Styles/shared/forms.css';
import logo from '../../assets/Cadastro/logo.png';

export default function VincularConta() {
    const navigate = useNavigate();
    const location = useLocation();
    const [formData, setFormData] = useState({
        email: '',
        senha: ''
    });
    const [loading, setLoading] = useState(false);
    const [message, setMessage] = useState({ text: '', type: '' });
    const [errorVisible, setErrorVisible] = useState(false);
    const [socialInfo, setSocialInfo] = useState(null);

    useEffect(() => {
        // Verifica se as informações vieram pelo location.state ou pela URL
        if (location.state?.socialEmail) {
            setSocialInfo({
                email: location.state.socialEmail,
                provider: location.state.provider
            });
        } else {
            // Tenta obter informações da URL
            const urlParams = new URLSearchParams(window.location.search);
            const socialEmail = urlParams.get('socialEmail');
            const provider = urlParams.get('provider');
            
            if (socialEmail && provider) {
                setSocialInfo({
                    email: socialEmail,
                    provider
                });
                // Limpa os parâmetros da URL para segurança
                window.history.replaceState({}, document.title, window.location.pathname);
            } else {
                // Se não tem as informações necessárias, redireciona para login
                navigate('/login');
            }
        }
    }, [location.state, navigate]);

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData(prev => ({
            ...prev,
            [name]: value
        }));
    };

    const validateForm = () => {
        if (!formData.email.trim()) {
            setMessage({ 
                text: 'Por favor, informe seu email.', 
                type: 'error' 
            });
            setErrorVisible(true);
            return false;
        }
        
        if (!formData.senha.trim()) {
            setMessage({ 
                text: 'Por favor, informe sua senha.', 
                type: 'error' 
            });
            setErrorVisible(true);
            return false;
        }
        
        return true;
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!validateForm()) return;

        setLoading(true);
        setMessage({ text: '', type: '' });
        setErrorVisible(false);

        try {
            // Chama a API para vincular a conta
            const result = await vincularContaService.vincular(
                formData.email,
                formData.senha,
                socialInfo.email,
                socialInfo.provider
            );

            if (result.success) {
                setMessage({ 
                    text: 'Conta vinculada com sucesso! Redirecionando...', 
                    type: 'success' 
                });
                setErrorVisible(true);
                
                // Atualiza o token se necessário
                if (result.token) {
                    localStorage.setItem('token', result.token);
                }
                if (result.usuario) {
                    localStorage.setItem('userNome', result.usuario.nome);
                }
                
                setTimeout(() => {
                    navigate('/inicial');
                }, 2000);
            } else {
                throw new Error(result.error || 'Erro ao vincular conta');
            }
        } catch (error) {
            console.error('Erro ao vincular conta:', error);
            setMessage({ 
                text: error.message || error.details || 'Erro ao vincular conta. Verifique suas credenciais e tente novamente.', 
                type: 'error' 
            });
            setErrorVisible(true);
        } finally {
            setLoading(false);
        }
    };

    if (!socialInfo) {
        return (
            <div className="loading-spinner">
                <div className="spinner"></div>
            </div>
        );
    }

    return (
        <>
            <div className="container-cadastro">
                <div className="img-pessoas">
                    <div className="overlay"></div>
                    <div className="topo">
                        <img src={logo} alt="Logo da ONG" />
                        <p>Fazer o Bem <br /> Faz Muito Bem</p>
                    </div>
                    <h2>Vincular <br /> Conta</h2>
                </div>
                <div className="cadastro">
                    <h1>Vincular Conta</h1>
                    <p style={{ textAlign: 'center', marginBottom: '20px', color: '#666' }}>
                        Detectamos que você já possui uma conta tradicional.<br />
                        Vincule sua conta do {socialInfo.provider} informando suas credenciais:
                    </p>
                    
                    <ErrorMessage 
                        message={message.text}
                        type={message.type}
                        visible={errorVisible}
                        onClose={() => setErrorVisible(false)}
                        autoCloseTime={message.type === 'success' ? 5000 : 0}
                    />
                    
                    <form onSubmit={handleSubmit}>
                        <div className="inputs">
                            <div className="input">
                                <label>Email</label>
                                <input 
                                    type="email" 
                                    name="email" 
                                    value={formData.email} 
                                    onChange={handleChange} 
                                    required
                                    placeholder="Digite seu email"
                                />
                            </div>
                            <div className="input">
                                <label>Senha</label>
                                <input 
                                    type="password" 
                                    name="senha" 
                                    value={formData.senha} 
                                    onChange={handleChange} 
                                    required
                                    placeholder="Digite sua senha"
                                />
                            </div>
                            <button type="submit" disabled={loading} className={loading ? 'btn-loading' : ''}>
                                {loading ? 'Vinculando...' : 'Vincular Conta'}
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </>
    );
}