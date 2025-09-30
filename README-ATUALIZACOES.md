# Documentação das Atualizações

## Novas Funcionalidades Implementadas

### 1. Verificação de Usuário Ativo
- Adicionado campo `ativo` na entidade `Usuario`
- Implementada verificação de status ativo durante autenticação
- Usuários inativos não podem fazer login no sistema

### 2. Fluxo de Definição de Senha para Usuários OAuth2
- Adicionado campo `requirePasswordChange` na entidade `Usuario`
- Implementada verificação durante autenticação para redirecionar usuários que precisam definir senha
- Criada tela de CompletarCadastro para definição de senha
- Atualizado controlador para marcar `requirePasswordChange` como `false` após definição de senha

### 3. Vinculação de Contas Sociais
- Implementada funcionalidade para vincular contas sociais (Google, Facebook) a contas tradicionais
- Criada tela de VincularConta para o processo de vinculação
- Adicionados endpoints no backend para suportar a vinculação

### 4. Melhorias de Segurança
- Atualizado `SecurityConfig.java` para proteger rotas adequadamente
- Implementadas medidas contra CSRF, XSS e clickjacking
- Adicionado rate limiting para endpoints sensíveis
- Melhorada a política de segurança de conteúdo (CSP)

### 5. Refatoração de Código
- Criada classe `ValidationUtils.java` para centralizar lógica de validação
- Refatorados validadores para reduzir código redundante
- Melhorada organização do código e reusabilidade

## Como Usar as Novas Funcionalidades

### Completar Cadastro (Definir Senha)
Quando um usuário se autentica via OAuth2 (Google ou Facebook) e ainda não definiu uma senha:
1. O sistema detecta automaticamente a necessidade de definir senha
2. O usuário é redirecionado para a tela de CompletarCadastro
3. Após definir a senha, o usuário pode acessar normalmente o sistema

### Vincular Conta Social
Para vincular uma conta social a uma conta tradicional existente:
1. O usuário tenta fazer login via OAuth2 (Google ou Facebook)
2. Se o email já existe como conta tradicional, o sistema oferece a opção de vincular
3. Na tela de VincularConta, o usuário informa as credenciais da conta tradicional
4. Após a vinculação, o usuário pode acessar a mesma conta usando login tradicional ou social

## Arquivos Modificados

### Backend
- `Usuario.java`: Adicionados campos `ativo` e `requirePasswordChange`
- `AuthController.java`: Implementada verificação de senha necessária
- `CompletarCadastroController.java`: Atualizado para marcar `requirePasswordChange` como `false`
- `SecurityConfig.java`: Atualizadas regras de acesso para novas rotas
- `SecurityEnhancementConfig.java`: Melhorada política de segurança
- `RateLimitFilter.java`: Adicionados endpoints sensíveis para rate limiting
- `ValidationUtils.java`: Nova classe para centralizar validações
- Diversos validadores: Refatorados para usar `ValidationUtils`

### Frontend
- `CompletarCadastro/index.js`: Verificada e melhorada implementação
- `VincularConta/index.js`: Nova tela para vinculação de contas
- `services/api.js`: Adicionados serviços para vincular conta
- `config/api.config.js`: Adicionados endpoints para vincular conta