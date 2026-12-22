package com.br.Security;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.OPTIONS;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;

/**
 * Quem acessa cada rota. A primeira regra que combina vale, e rota sem regra é bloqueada:
 * ao criar um endpoint, inclua-o aqui.
 * O filtro por dono do dado (ex.: comunicado só para quem enviou ou recebeu) fica nos services.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String[] GESTAO = {"SUPERVISOR", "COORDENADOR"};
    private static final String[] EQUIPE = {"SUPERVISOR", "COORDENADOR", "TECNICO"};

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtFilter,
                                                   CorsConfigurationSource corsConfigurationSource) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable) // API sem cookie: o token vai no cabeçalho
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Sem token válido: 401, e o front volta ao login. Logado sem permissão continua 403.
                .exceptionHandling(erros -> erros
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(rotas -> rotas
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(OPTIONS, "/**").permitAll()

                        // Públicas
                        .requestMatchers(POST, "/auth/login").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                        // Só o próprio atleta
                        .requestMatchers("/api/atleta/**").hasAuthority("ATLETA")

                        // Atletas
                        .requestMatchers(POST, "/api/cadastro").hasAnyAuthority(GESTAO)
                        .requestMatchers(GET, "/api/supervisor/atletas/**", "/api/atletas/**").hasAnyAuthority(EQUIPE)
                        .requestMatchers(DELETE, "/api/supervisor/atletas/*/documento-pdf").hasAuthority("COORDENADOR")
                        .requestMatchers("/api/supervisor/atletas/**").hasAnyAuthority(GESTAO)
                        .requestMatchers(GET, "/uploads/*").authenticated()

                        // Funcionários e documentos internos
                        .requestMatchers(POST, "/cadastro/funcionarios").hasAnyAuthority(GESTAO)
                        .requestMatchers(GET, "/api/funcionarios/**").hasAnyAuthority(EQUIPE)
                        .requestMatchers("/api/funcionarios/**").hasAnyAuthority(GESTAO)
                        .requestMatchers("/api/cadastrar", "/api/buscar", "/api/atualizar", "/api/apagar/*",
                                "/api/documento/download/*").hasAnyAuthority(GESTAO)

                        // Comunicados
                        .requestMatchers(GET, "/api/usuarios-para-comunicado").hasAnyAuthority(EQUIPE)
                        .requestMatchers(GET, "/api/comunicados/**").authenticated()
                        .requestMatchers(PUT, "/api/comunicados/ocultar/*").authenticated()
                        .requestMatchers(DELETE, "/api/comunicados/*").hasAnyAuthority(GESTAO)
                        .requestMatchers("/api/comunicados/**").hasAnyAuthority(EQUIPE)

                        // Eventos, presença e estoque
                        .requestMatchers(GET, "/api/eventos/*/elegiveis").hasAnyAuthority(EQUIPE)
                        .requestMatchers(GET, "/api/eventos/**").authenticated()
                        .requestMatchers(DELETE, "/api/eventos/**").hasAnyAuthority(GESTAO)
                        .requestMatchers("/api/eventos/**").hasAnyAuthority(EQUIPE)
                        .requestMatchers("/api/presenca/**", "/api/estoque/**").hasAnyAuthority(EQUIPE)

                        // Relatórios e análises de IA
                        .requestMatchers(DELETE, "/api/relatoriogeral/**", "/api/relatorios/**").hasAnyAuthority(GESTAO)
                        .requestMatchers("/api/relatoriogeral/**", "/api/relatorios/**").hasAnyAuthority(EQUIPE)
                        .requestMatchers(PUT, "/api/analises/**").hasAnyAuthority(GESTAO)
                        .requestMatchers("/api/analises/**").hasAnyAuthority(EQUIPE)

                        .anyRequest().denyAll())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${cors.allowed-origins}") List<String> origens) {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(origens);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("*"));
        cors.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors);
        return source;
    }
}
