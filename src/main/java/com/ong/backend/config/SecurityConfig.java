package com.ong.backend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import com.ong.backend.services.AutenticacaoService;
import com.ong.backend.services.CustomOAuth2UserService;
import com.ong.backend.services.OAuth2AuthenticationSuccessHandler;
import com.ong.backend.services.OAuth2AuthenticationFailureHandler;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private SecurityFilter securityFilter;
    
    @Autowired
    private AutenticacaoService autenticacaoService;
    
    @Autowired
    @Lazy
    private CustomOAuth2UserService customOAuth2UserService;
    
    @Autowired
    @Lazy
    private OAuth2AuthenticationSuccessHandler oAuth2AuthenticationSuccessHandler;
    
    @Autowired
    @Lazy
    private OAuth2AuthenticationFailureHandler oAuth2AuthenticationFailureHandler;
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12); // Aumentando a força do hash para 12 rounds
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configure(http))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .headers(headers -> headers
                .xssProtection().and()
                .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'self'; script-src 'self'; object-src 'none'; frame-ancestors 'none';"))
            )
            // Configuração para tratamento de erros de autenticação e autorização
            .exceptionHandling(exceptionHandling -> exceptionHandling
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setContentType("application/json;charset=UTF-8");
                    response.setStatus(401);
                    response.getWriter().write("{\"status\":401,\"error\":\"Não autorizado\",\"message\":\"Autenticação necessária para acessar este recurso\"}");
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setContentType("application/json;charset=UTF-8");
                    response.setStatus(403);
                    response.getWriter().write("{\"status\":403,\"error\":\"Acesso negado\",\"message\":\"Você não tem permissão para acessar este recurso\"}");
                })
            )
            .authorizeHttpRequests(authorize -> authorize
                // Rotas públicas da AuthController
                .requestMatchers(new AntPathRequestMatcher("/auth/register"), new AntPathRequestMatcher("/auth/login")).permitAll()
                
                // Rotas para completar cadastro
                .requestMatchers(new AntPathRequestMatcher("/completar-cadastro/definir-senha")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/vincular-conta")).permitAll()
                
                // Rotas OAuth2 públicas
                .requestMatchers(new AntPathRequestMatcher("/oauth2/**"), new AntPathRequestMatcher("/login/oauth2/**")).permitAll()

                // Usuário
                .requestMatchers(new AntPathRequestMatcher("/usuario/todos", HttpMethod.GET.toString())).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/usuario/deletar/**")).hasAnyRole("USUARIO", "ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/usuario/atualizar/**")).hasAnyRole("USUARIO", "ADMIN")

                // Blog
                .requestMatchers(new AntPathRequestMatcher("/blog/criar", HttpMethod.POST.toString())).authenticated()
                .requestMatchers(new AntPathRequestMatcher("/blog/listar", HttpMethod.GET.toString())).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/blog/buscar", HttpMethod.GET.toString())).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/blog/blogs", HttpMethod.GET.toString())).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/blog/atualizar/**", HttpMethod.PUT.toString())).authenticated()
                .requestMatchers(new AntPathRequestMatcher("/blog/deletar/**", HttpMethod.DELETE.toString())).authenticated()

                // Aprovação e negação — apenas ADMIN
                .requestMatchers(new AntPathRequestMatcher("/blog/aprovar/**", HttpMethod.PUT.toString())).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/blog/negar/**", HttpMethod.DELETE.toString())).hasRole("ADMIN")
                
                // Curso
                .requestMatchers(new AntPathRequestMatcher("/curso/cadastrar", HttpMethod.POST.toString())).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/curso/atualizar/**", HttpMethod.PUT.toString())).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/curso/deletar/**", HttpMethod.DELETE.toString())).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/curso/listar", HttpMethod.GET.toString())).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/curso/buscar", HttpMethod.GET.toString())).permitAll()
                
                // Comentarios
                .requestMatchers(new AntPathRequestMatcher("/comentario/postar", HttpMethod.POST.toString())).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/comentario/listar", HttpMethod.GET.toString())).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/comentario/blog/**", HttpMethod.GET.toString())).permitAll()
                
                // Apenas seus comentários(atualizar ou deletar apenas o que você comentou)
                .requestMatchers(new AntPathRequestMatcher("/comentario/**", HttpMethod.PUT.toString())).authenticated()
                .requestMatchers(new AntPathRequestMatcher("/comentario/**", HttpMethod.DELETE.toString())).authenticated()
                
                // Doação
                .requestMatchers(new AntPathRequestMatcher("/doacao/doar", HttpMethod.POST.toString())).authenticated()
                .requestMatchers(new AntPathRequestMatcher("/doacao/deletar/**", HttpMethod.DELETE.toString())).authenticated()
                .requestMatchers(new AntPathRequestMatcher("/doacao/usuario/**", HttpMethod.GET.toString())).authenticated()
                .requestMatchers(new AntPathRequestMatcher("/doacao/doacoes", HttpMethod.GET.toString())).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/doacao/{id}", HttpMethod.GET.toString())).hasRole("ADMIN")
                
                // Evento
                .requestMatchers(new AntPathRequestMatcher("/evento/marcar", HttpMethod.POST.toString())).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/evento/atualizar/**", HttpMethod.PUT.toString())).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/evento/deletar/**", HttpMethod.DELETE.toString())).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/evento/**", HttpMethod.GET.toString())).permitAll()
                
                // Inscrição
                .requestMatchers(new AntPathRequestMatcher("/inscricao/inscrever", HttpMethod.POST.toString())).authenticated()
                .requestMatchers(new AntPathRequestMatcher("/inscricao/deletar/**", HttpMethod.DELETE.toString())).authenticated()
                .requestMatchers(new AntPathRequestMatcher("/inscricao/listar", HttpMethod.GET.toString())).hasRole("ADMIN")
                
                // Pagamento
                .requestMatchers(new AntPathRequestMatcher("/pagamento/efetuar", HttpMethod.POST.toString())).authenticated()
                .requestMatchers(new AntPathRequestMatcher("/pagamento/listar", HttpMethod.GET.toString())).hasRole("ADMIN")
                
                // Participações
                .requestMatchers(new AntPathRequestMatcher("/participar", HttpMethod.POST.toString())).hasAnyRole("ADMIN", "USUARIO")
                .requestMatchers(new AntPathRequestMatcher("/participar/deletar/**", HttpMethod.DELETE.toString())).hasAnyRole("ADMIN", "USUARIO")
                .requestMatchers(new AntPathRequestMatcher("/participar/listar", HttpMethod.GET.toString())).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/participar/{id}", HttpMethod.GET.toString())).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/participar/usuario/**", HttpMethod.GET.toString())).hasRole("ADMIN")
                
                //Voluntario 
                .requestMatchers(new AntPathRequestMatcher("/voluntario/tornar", HttpMethod.POST.toString())).hasAnyRole("ADMIN", "USUARIO")
                .requestMatchers(new AntPathRequestMatcher("/voluntario/listar", HttpMethod.GET.toString())).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/voluntario/cancelar/**", HttpMethod.DELETE.toString())).hasAnyRole("ADMIN", "USUARIO")
                .requestMatchers(new AntPathRequestMatcher("/voluntario/listar/aprovados", HttpMethod.GET.toString())).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/voluntario/aprovar/**", HttpMethod.PUT.toString())).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/voluntario/negar/**", HttpMethod.DELETE.toString())).hasRole("ADMIN")
                
                // Notificações
                .requestMatchers(new AntPathRequestMatcher("/notificacao/criar", HttpMethod.POST.toString())).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/notificarUsuario/notificar", HttpMethod.POST.toString())).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/notificarUsuario/listar/usuario/**", HttpMethod.GET.toString())).hasAnyRole("ADMIN", "USUARIO")
            );
        
        http.userDetailsService(autenticacaoService);
        http.addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class);
            
        // Configuração OAuth2
        http.oauth2Login(oauth2Login -> oauth2Login
            .userInfoEndpoint(userInfo -> userInfo
                .userService(customOAuth2UserService)
            )
            .successHandler(oAuth2AuthenticationSuccessHandler)
            .failureHandler(oAuth2AuthenticationFailureHandler)
        );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
