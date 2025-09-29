# 🔐 Integração OAuth2 - Frontend React

Este documento explica como configurar e usar a integração OAuth2 para login social (Google e Facebook) no frontend React do projeto.

## 📋 Pré-requisitos

- Node.js 16+
- npm ou yarn
- Backend Spring Boot rodando na porta 8080
- Contas de desenvolvedor no Google e Facebook

## 🚀 Configuração

### 1. Configurar Google OAuth2

1. Acesse [Google Cloud Console](https://console.cloud.google.com/)
2. Crie um novo projeto ou selecione um existente
3. Ative a API "Google+ API"
4. Vá para "Credenciais" → "Criar credenciais" → "ID do cliente OAuth 2.0"
5. Configure:
   - Tipo de aplicativo: Aplicativo da Web
   - Nome: BackCorreção
   - URIs de redirecionamento autorizados:
     - `http://localhost:8080/login/oauth2/code/google`
     - `http://localhost:3000/oauth2-callback`
6. Copie o **Client ID** e **Client Secret**

### 2. Configurar Facebook OAuth2

1. Acesse [Facebook Developers](https://developers.facebook.com/)
2. Crie um novo aplicativo
3. Adicione o produto "Login do Facebook"
4. Configure:
   - URIs de redirecionamento OAuth válidos:
     - `http://localhost:8080/login/oauth2/code/facebook`
     - `http://localhost:3000/oauth2-callback`
5. Copie o **App ID** e **App Secret**

### 3. Atualizar configurações do backend

No arquivo `application.properties` do backend, substitua os valores pelos valores reais:

```properties
# Google OAuth2
spring.security.oauth2.client.registration.google.client-id=SEU_GOOGLE_CLIENT_ID
spring.security.oauth2.client.registration.google.client-secret=SEU_GOOGLE_CLIENT_SECRET

# Facebook OAuth2
spring.security.oauth2.client.registration.facebook.client-id=SEU_FACEBOOK_APP_ID
spring.security.oauth2.client.registration.facebook.client-secret=SEU_FACEBOOK_APP_SECRET
```

## 🏃‍♂️ Como Executar

### 1. Instalar dependências

```bash
npm install
```

### 2. Executar o frontend

```bash
npm start
```

O frontend estará disponível em: `http://localhost:3000`

### 3. Executar o backend

Certifique-se de que o backend Spring Boot esteja rodando na porta 8080.

## 🧪 Testando o Login OAuth2

### 1. Teste com Google

1. Acesse `http://localhost:3000/login`
2. Clique no ícone do Google
3. Será redirecionado para a página de login do Google
4. Faça login com sua conta Google
5. Autorize o acesso ao aplicativo BackCorreção
6. Será redirecionado de volta para o frontend
7. Seu token JWT será salvo e você será redirecionado para a página inicial

### 2. Teste com Facebook

1. Acesse `http://localhost:3000/login`
2. Clique no ícone do Facebook
3. Será redirecionado para a página de login do Facebook
4. Faça login com sua conta Facebook
5. Autorize o acesso ao aplicativo BackCorreção
6. Será redirecionado de volta para o frontend
7. Seu token JWT será salvo e você será redirecionado para a página inicial

## 🏗️ Arquitetura da Solução

### Componentes Principais

1. **oauth2Service** - Serviço para gerenciar autenticação OAuth2
2. **OAuth2Callback** - Página para processar o retorno do login social
3. **Login/Cadastro** - Páginas atualizadas com ícones funcionais
4. **oauth2.config.js** - Configurações centralizadas OAuth2

### Fluxo de Autenticação

1. Usuário clica em "Entrar com Google/Facebook"
2. Frontend redireciona para o backend (`/oauth2/authorization/{provider}`)
3. Backend redireciona para o provedor OAuth2
4. Usuário faz login no provedor
5. Provedor redireciona de volta para o backend
6. Backend processa a resposta e redireciona para o frontend (`/oauth2-callback`)
7. Frontend processa o callback e salva o token JWT
8. Usuário é redirecionado para a página inicial

## 🔧 Configurações

### Arquivo de Configuração OAuth2

```javascript
// src/config/oauth2.config.js
export const OAUTH2_CONFIG = {
    BACKEND_URL: 'http://localhost:8080',
    ENDPOINTS: {
        GOOGLE_LOGIN: '/oauth2/authorization/google',
        FACEBOOK_LOGIN: '/oauth2/authorization/facebook',
        CALLBACK: '/oauth2-callback'
    },
    REDIRECT_AFTER_SUCCESS: '/inicial',
    REDIRECT_AFTER_ERROR: '/login'
};
```

### URLs de Redirecionamento

- **Google**: `http://localhost:8080/oauth2/authorization/google`
- **Facebook**: `http://localhost:8080/oauth2/authorization/facebook`
- **Callback**: `http://localhost:3000/oauth2-callback`

## 🔒 Segurança

### Medidas Implementadas

- Tokens JWT com expiração configurável
- Validação de provedores OAuth2
- Tratamento seguro de erros
- Redirecionamentos seguros
- Limpeza de parâmetros da URL

### Armazenamento de Dados

- Token JWT no localStorage
- Informações do usuário (email, nome, provedor)
- Role padrão: USUARIO

## 🐛 Solução de Problemas

### Erro: "CORS policy"
- ✅ **RESOLVIDO**: CORS configurado no backend para `http://localhost:3000`

### Erro: "URI de redirecionamento não autorizado"
- Verifique se as URIs estão configuradas corretamente no Google Cloud Console e Facebook Developers
- URIs necessárias:
  - `http://localhost:8080/login/oauth2/code/google`
  - `http://localhost:8080/login/oauth2/code/facebook`
  - `http://localhost:3000/oauth2-callback`

### Erro: "Página não carrega"
- Verifique se o backend está rodando na porta 8080
- Verifique se o frontend está rodando na porta 3000
- Verifique os logs do console do navegador

### Erro: "Token não encontrado"
- Verifique se o callback OAuth2 está funcionando corretamente
- Verifique se o backend está gerando tokens JWT
- Verifique os logs do backend

## 📚 Recursos Adicionais

### Documentação Oficial

- [React Router](https://reactrouter.com/)
- [Google OAuth2](https://developers.google.com/identity/protocols/oauth2)
- [Facebook OAuth2](https://developers.facebook.com/docs/facebook-login)

### Logs de Debug

Para habilitar logs detalhados no frontend, abra o console do navegador (F12) e verifique as mensagens do oauth2Service.

## 🤝 Contribuição

Para contribuir com melhorias na integração OAuth2:

1. Mantenha a compatibilidade com o sistema existente
2. Adicione testes para novas funcionalidades
3. Documente mudanças no código
4. Siga os padrões de código existentes

## 📄 Licença

Este projeto mantém a mesma licença do projeto principal.

---

**Nota**: Esta integração OAuth2 foi projetada para funcionar em paralelo com o sistema de autenticação existente, sem quebrar funcionalidades atuais.
