import React, { useState, useEffect } from 'react';
import './styles.css';

/**
 * Componente para exibir mensagens de erro na interface
 * @param {Object} props - Propriedades do componente
 * @param {string} props.message - Mensagem de erro a ser exibida
 * @param {string} props.type - Tipo de mensagem (error, warning, success)
 * @param {boolean} props.show - Se a mensagem deve ser exibida
 * @param {function} props.onClose - Função a ser chamada ao fechar a mensagem
 * @param {number} props.autoCloseTime - Tempo em ms para fechar automaticamente (0 para não fechar)
 */
const ErrorMessage = ({ 
    message, 
    type = 'error', 
    show = false, 
    onClose = () => {}, 
    autoCloseTime = 5000 
}) => {
    const [visible, setVisible] = useState(show);

    useEffect(() => {
        setVisible(show);
        
        // Configurar timer para fechar automaticamente
        let timer;
        if (show && autoCloseTime > 0) {
            timer = setTimeout(() => {
                setVisible(false);
                onClose();
            }, autoCloseTime);
        }
        
        return () => {
            if (timer) clearTimeout(timer);
        };
    }, [show, autoCloseTime, onClose]);

    const handleClose = () => {
        setVisible(false);
        onClose();
    };

    if (!visible) return null;

    return (
        <div className={`error-message ${type}`}>
            <div className="error-content">
                <span className="error-icon">
                    {type === 'error' && '❌'}
                    {type === 'warning' && '⚠️'}
                    {type === 'success' && '✅'}
                </span>
                <p>{message}</p>
                <button className="close-button" onClick={handleClose}>×</button>
            </div>
        </div>
    );
};

export default ErrorMessage;