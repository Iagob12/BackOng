import React, { useState, useEffect } from 'react';
import logo from '../../assets/Header/logo.png';
import '../../Styles/Header/style.css'
import { useNavigate, Link } from 'react-router-dom';
import { authService } from '../../services/api';

export default function Header() {
    const navigate = useNavigate();
    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        // Verifica se o usuário está logado
        const checkAuth = () => {
            if (authService.isAuthenticated()) {
                const currentUser = authService.getCurrentUser();
                setUser(currentUser);
            }
            setLoading(false);
        };

        checkAuth();
        
        // Listener para mudanças no localStorage
        const handleStorageChange = () => {
            checkAuth();
        };

        window.addEventListener('storage', handleStorageChange);
        return () => window.removeEventListener('storage', handleStorageChange);
    }, []);

    const handleCadastroClick = () => {
        navigate('/cadastro');
    };
    
    const handleDoarClick = () => {
        navigate('/como-ajudar');
    };

    const handleLogout = () => {
        authService.logout();
        setUser(null);
        navigate('/login');
    };

    const handleProfileClick = () => {
        navigate('/inicial');
    };

    if (loading) {
        return (
            <header className="header">
                <img src={logo} className="logo" alt="Logo da ONG" onClick={() => navigate('/inicial')} style={{cursor: 'pointer'}} />
                <nav className="navegacao">
                    <ul>
                        <li><Link to="/eventos">Eventos</Link></li>
                        <li><Link to="/sobre-nos">Quem Somos?</Link></li>
                        <li><Link to="/blog">Blog</Link></li>
                        <li><Link to="/como-ajudar">Como ajudar</Link></li>
                    </ul>
                </nav>
                <div className="botoes">
                    <div className="skeleton skeleton-button"></div>
                </div>
            </header>
        );
    }

    return (
        <header className="header">
            <img src={logo} className="logo" alt="Logo da ONG" onClick={() => navigate('/inicial')} style={{cursor: 'pointer'}} />
            <nav className="navegacao">
                <ul>
                    <li><Link to="/eventos">Eventos</Link></li>
                    <li><Link to="/sobre-nos">Quem Somos?</Link></li>
                    <li><Link to="/blog">Blog</Link></li>
                    <li><Link to="/como-ajudar">Como ajudar</Link></li>
                </ul>
            </nav>
            <div className="botoes">
                <button className='doar' onClick={handleDoarClick}>Doe agora</button>
                
                {user ? (
                    <div style={{ display: 'flex', alignItems: 'center', gap: '15px' }}>
                        <span style={{ 
                            color: '#333', 
                            fontSize: '14px',
                            fontWeight: '500'
                        }}>
                            Olá, {user.nome || user.email?.split('@')[0] || 'Usuário'}!
                        </span>
                        <button 
                            className='cadastrar' 
                            onClick={handleProfileClick}
                            style={{ 
                                background: '#28a745',
                                border: 'none',
                                color: 'white'
                            }}
                        >
                            Meu Perfil
                        </button>
                        <button 
                            onClick={handleLogout}
                            style={{
                                background: '#dc3545',
                                border: 'none',
                                color: 'white',
                                padding: '8px 16px',
                                borderRadius: '6px',
                                cursor: 'pointer',
                                fontSize: '14px'
                            }}
                        >
                            Sair
                        </button>
                    </div>
                ) : (
                    <button className='cadastrar' onClick={handleCadastroClick}>
                        Cadastrar-se →
                    </button>
                )}
            </div>
        </header>
    );
}