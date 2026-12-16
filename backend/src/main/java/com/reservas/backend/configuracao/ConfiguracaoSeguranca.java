package com.reservas.backend.configuracao;

import com.reservas.backend.repositorio.UsuarioRepositorio;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// Login com e-mail e senha usando sessão: depois do login, o navegador guarda um cookie
// (JSESSIONID) e o manda em toda requisição; é por ele que a API sabe quem está chamando.
@Configuration
public class ConfiguracaoSeguranca {

    @Bean
    public SecurityFilterChain filtrosDeSeguranca(HttpSecurity http) throws Exception {
        http
            // CSRF desligado porque o cookie de sessão é SameSite=Strict (ver application.properties):
            // o navegador não manda o cookie em requisições que venham de outros sites
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(configuracaoCors()))
            .authorizeHttpRequests(regras -> regras
                .requestMatchers("/api/autenticacao/cadastro", "/api/autenticacao/entrar").permitAll()
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers("/api/**").authenticated()
                .anyRequest().permitAll())
            // Sem login: responde 401 em vez de redirecionar para uma página de login HTML
            .exceptionHandling(erros -> erros
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            // POST /api/autenticacao/sair: o próprio Spring Security encerra a sessão e responde 200
            .logout(sair -> sair
                .logoutUrl("/api/autenticacao/sair")
                .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler()));
        return http.build();
    }

    @Bean
    public PasswordEncoder codificadorSenha() {
        return new BCryptPasswordEncoder();
    }

    // Ensina o Spring Security a achar um usuário pelo e-mail na nossa tabela usuarios
    @Bean
    public UserDetailsService buscadorDeUsuarios(UsuarioRepositorio repositorio) {
        return email -> repositorio.buscarPorEmail(email)
            .map(u -> User.withUsername(u.getEmail()).password(u.getSenhaHash()).roles("USUARIO").build())
            .orElseThrow(() -> new UsernameNotFoundException(email));
    }

    // Confere e-mail + senha: usado pelo AutenticacaoControlador no POST /entrar
    @Bean
    public AuthenticationManager gerenciadorAutenticacao(UserDetailsService buscador, PasswordEncoder codificador) {
        DaoAuthenticationProvider provedor = new DaoAuthenticationProvider(buscador);
        provedor.setPasswordEncoder(codificador);
        return new ProviderManager(provedor);
    }

    // Substitui o antigo ConfiguracaoCors: agora o Angular também precisa mandar o cookie (allowCredentials)
    @Bean
    public CorsConfigurationSource configuracaoCors() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of("http://localhost:4200", "http://127.0.0.1:4200"));
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("*"));
        cors.setExposedHeaders(List.of("Location"));
        cors.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource fonte = new UrlBasedCorsConfigurationSource();
        fonte.registerCorsConfiguration("/api/**", cors);
        return fonte;
    }
}
