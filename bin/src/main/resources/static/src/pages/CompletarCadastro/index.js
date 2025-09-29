import React, { useState, useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { authService } from '../../services/api';
import { API_CONFIG } from '../../config/api.config';
import '../../Styles/Cadastro/style.css';
import '../../Styles/shared/forms.css';
import logo from '../../assets/Cadastro/logo.png';

export default function CompletarCadastro() {
    const navigate = useNavigate();
    const location = useLocation();
    const [formData, setFormData] = useState({
        senha: '',
        confirmarSenha: ''
    });
    const [loading, setLoading] = useState(false);
    const [message, setMessage] = useState({ text: '', type: '' });
    const [userInfo, setUserInfo] = useState(null);

    useEffect(() => {
        if (location.state?.needsPassword) {
            setUserInfo({
                email: location.state.email,
                name: location.state.name,
                provider: location.state.provider
            });
        } else {
            // Se não tem as informações necessárias, redireciona para login
            navigate('/login');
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
        if (!formData.senha.trim() || formData.senha.length < API_CONFIG.VALIDATION.PASSWORD_MIN_LENGTH) {
            setMessage({ 
                text: `A senha deve ter pelo menos ${API_CONFIG.VALIDATION.PASSWORD_MIN_LENGTH} caracteres.`, 
                type: 'error' 
            });
            return false;
        }
        
        if (formData.senha !== formData.confirmarSenha) {
            setMessage({ 
                text: 'As senhas não coincidem.', 
                type: 'error' 
            });
            return false;
        }
        
        return true;
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!validateForm()) return;

        setLoading(true);
        setMessage({ text: '', type: '' });

        try {
            // Chama a API para definir a senha
            const response = await fetch(`${API_CONFIG.BASE_URL}/completar-cadastro/definir-senha`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${localStorage.getItem(API_CONFIG.AUTH.TOKEN_KEY)}`
                },
                body: JSON.stringify({
                    email: userInfo.email,
                    senha: formData.senha
                })
            });

            const data = await response.json();

            if (response.ok && data.success) {
                setMessage({ 
                    text: 'Senha definida com sucesso! Redirecionando...', 
                    type: 'success' 
                });
                
                // Atualiza o token se necessário
                if (data.usuario) {
                    localStorage.setItem('userNome', data.usuario.nome);
                }
                
                setTimeout(() => {
                    navigate('/inicial');
                }, 2000);
            } else {
                throw new Error(data.error || 'Erro ao definir senha');
            }
        } catch (error) {
            console.error('Erro ao definir senha:', error);
            setMessage({ 
                text: error.message || 'Erro ao definir senha. Tente novamente.', 
                type: 'error' 
            });
        } finally {
            setLoading(false);
        }
    };

    if (!userInfo) {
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
                    <h2>Complete seu <br /> cadastro</h2>
                </div>
                <div className="cadastro">
                    <h1>Definir Senha</h1>
                    <p style={{ textAlign: 'center', marginBottom: '20px', color: '#666' }}>
                        Olá <strong>{userInfo.name}</strong>!<br />
                        Para completar seu cadastro via {userInfo.provider}, defina uma senha:
                    </p>
                    
                    {message.text && (
                        <div className={`message ${message.type}`}>
                            {message.text}
                        </div>
                    )}
                    
                    <form onSubmit={handleSubmit}>
                        <div className="inputs">
                            <div className="input">
                                <label>Nova Senha</label>
                                <input 
                                    type="password" 
                                    name="senha" 
                                    value={formData.senha} 
                                    onChange={handleChange} 
                                    required
                                    minLength={API_CONFIG.VALIDATION.PASSWORD_MIN_LENGTH}
                                    placeholder="Digite sua nova senha"
                                />
                            </div>
                            <div className="input">
                                <label>Confirmar Senha</label>
                                <input 
                                    type="password" 
                                    name="confirmarSenha" 
                                    value={formData.confirmarSenha} 
                                    onChange={handleChange} 
                                    required
                                    placeholder="Confirme sua nova senha"
                                />
                            </div>
                            <button type="submit" disabled={loading} className={loading ? 'btn-loading' : ''}>
                                {loading ? 'Definindo senha...' : 'Definir Senha'}
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </>
    );
}
