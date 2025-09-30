import React, { useState } from "react";
import { useNavigate } from 'react-router-dom';
import '../../Styles/Cadastro/style.css'
import '../../Styles/shared/forms.css'
import logo from '../../assets/Cadastro/logo.png';
import facebook from '../../assets/Cadastro/facebook.png'
import google from '../../assets/Cadastro/google.png'
import apple from '../../assets/Cadastro/apple.png'
import { authService } from '../../services/api';
import { oauth2Service } from '../../services/oauth2';
import { OAUTH2_CONFIG } from '../../config/oauth2.config';
import { API_CONFIG } from '../../config/api.config';
import ErrorMessage from '../../components/ErrorMessage';

export default function Cadastro() {
    const navigate = useNavigate();
    const [formData, setFormData] = useState({
        nome: '',
        email: '',
        senha: ''
    });
    const [loading, setLoading] = useState(false);
    const [message, setMessage] = useState({ text: '', type: '' });
    const [errorVisible, setErrorVisible] = useState(false);

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData(prev => ({
            ...prev,
            [name]: value
        }));
    };

    const validateForm = () => {
        if (!formData.nome.trim()) {
            setMessage({ text: 'Por favor, informe seu nome completo.', type: 'error' });
            setErrorVisible(true);
            return false;
        }
        if (!formData.email.trim() || !API_CONFIG.VALIDATION.EMAIL_REGEX.test(formData.email)) {
            setMessage({ text: 'Por favor, informe um e-mail válido.', type: 'error' });
            setErrorVisible(true);
            return false;
        }
        if (!formData.senha.trim() || formData.senha.length < API_CONFIG.VALIDATION.PASSWORD_MIN_LENGTH) {
            setMessage({ text: `A senha deve ter pelo menos ${API_CONFIG.VALIDATION.PASSWORD_MIN_LENGTH} caracteres.`, type: 'error' });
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
            const result = await authService.register(formData);
            if (result.success) {
                setMessage({ text: 'Cadastro realizado com sucesso! Redirecionando para o login...', type: 'success' });
                setErrorVisible(true);
                setTimeout(() => {
                    navigate('/login');
                }, 2000);
            } else {
                throw new Error(result.error || 'Erro ao realizar cadastro');
            }
        } catch (error) {
            console.error('Erro no cadastro:', error);
            setMessage({ 
                text: error.message || error.details || 'Erro ao realizar cadastro. Tente novamente.', 
                type: 'error' 
            });
            setErrorVisible(true);
        } finally {
            setLoading(false);
        }
    };

    const redirectToLogin = () => {
        navigate('/login');
    };

    // Handlers para cadastro social
    const handleGoogleSignup = () => {
        setMessage({ text: OAUTH2_CONFIG.MESSAGES.REDIRECTING_GOOGLE, type: 'info' });
        oauth2Service.loginWithGoogle();
    };

    const handleFacebookSignup = () => {
        setMessage({ text: OAUTH2_CONFIG.MESSAGES.REDIRECTING_FACEBOOK, type: 'info' });
        oauth2Service.loginWithFacebook();
    };

    return (
        <>
            <div className="container-cadastro">
                <div className="img-pessoas">
                    <div className="overlay"></div>
                    <div className="topo">
                        <img src={logo} alt="Logo da ONG" />
                        <p>Fazer o Bem <br /> Faz Muito Bem</p>
                    </div>
                    <h2>Quem ajuda <br /> transforma <br /> vidas.</h2>
                </div>
                <div className="cadastro">
                    <h1>Cadastrar-se</h1>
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
                                <label>Nome Completo</label>
                                <input 
                                    name="nome" 
                                    value={formData.nome} 
                                    onChange={handleChange} 
                                    required
                                />
                            </div>
                            <div className="input">
                                <label>E-mail</label>
                                <input 
                                    type="email" 
                                    name="email" 
                                    value={formData.email} 
                                    onChange={handleChange} 
                                    required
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
                                    minLength={API_CONFIG.VALIDATION.PASSWORD_MIN_LENGTH}
                                />
                            </div>
                            <button type="submit" disabled={loading}>
                                {loading ? 'Cadastrando...' : 'Cadastrar-se'}
                            </button>
                            <p>ou faça login com</p>
                            <div className="opcoes-login">
                                <img 
                                    src={facebook} 
                                    alt="Cadastrar com Facebook" 
                                    onClick={handleFacebookSignup}
                                    style={{ cursor: 'pointer' }}
                                    title="Cadastrar com Facebook"
                                />
                                <img 
                                    src={google} 
                                    alt="Cadastrar com Google" 
                                    onClick={handleGoogleSignup}
                                    style={{ cursor: 'pointer' }}
                                    title="Cadastrar com Google"
                                />
                                <img src={apple} alt="Cadastrar com Apple" />
                            </div>
                            <div className="cadastre-se-aqui">
                                <p>Já tem uma conta? <span onClick={redirectToLogin}>Faça login aqui</span></p>
                            </div>
                        </div>
                    </form>
                </div>
            </div>
        </>
    )
}