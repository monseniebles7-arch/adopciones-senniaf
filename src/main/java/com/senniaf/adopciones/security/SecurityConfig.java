package com.senniaf.adopciones.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuracion central de seguridad (HU-01):
 * - Sesiones sin estado (stateless), autenticacion via JWT.
 * - Contrasenas con BCrypt.
 * - Reglas de autorizacion por rol.
 *
 * El frontend (login, registro de menor y creacion de usuarios) se sirve
 * desde src/main/resources/static, en el mismo puerto 8080, asi que no
 * hace falta configurar CORS.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * Sprint 10: la consola H2 viene apagada. Solo se abre en una maquina de
     * desarrollo con la variable H2_CONSOLE=true (ver application.properties).
     */
    private final boolean consolaH2;

    public SecurityConfig(CustomUserDetailsService userDetailsService,
                           JwtAuthenticationFilter jwtAuthenticationFilter,
                           @Value("${spring.h2.console.enabled:false}") boolean consolaH2) {
        this.userDetailsService = userDetailsService;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.consolaH2 = consolaH2;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> {
                    // Pantallas y recursos del frontend. El navegador los pide
                    // sin encabezado Authorization, asi que deben ser publicos.
                    // No contienen datos de nadie: los expedientes viajan por la
                    // API, que si exige token y rol.
                    //
                    // "/*.html" en vez de nombrar cada pagina: antes cada pantalla
                    // nueva daba 401 hasta que alguien se acordaba de agregarla aqui
                    // (paso en los Sprints 3 y 5). "/img/**" es para la decoracion
                    // del Sprint 6. "/error" evita que un recurso inexistente, como
                    // favicon.ico, se convierta en 401 en lugar de 404.
                    auth.requestMatchers("/", "/*.html", "/css/**", "/js/**", "/img/**",
                                         "/favicon.ico", "/error").permitAll();
                    auth.requestMatchers("/api/auth/**", "/api/solicitudes/familias",
                                         "/api/solicitudes/familias/token").permitAll();
                    // Sprint 10: la consola H2 ya no es publica. Si esta apagada
                    // (lo normal), la ruta exige sesion como cualquier otra.
                    if (consolaH2) {
                        auth.requestMatchers("/h2-console/**").permitAll();
                    }
                    auth.requestMatchers("/api/admin/**").hasRole("ADMINISTRADOR");
                    auth.requestMatchers("/api/tecnico/**").hasRole("TECNICO");
                    auth.requestMatchers("/api/juez/**").hasRole("JUEZ");
                    // Sprint 10: el panel de la familia. Solo su propia solicitud.
                    auth.requestMatchers("/api/familia/**").hasRole("FAMILIA");
                    // El acceso a expedientes y familias corresponde al Equipo Tecnico y al Juez.
                    // El Administrador consulta metadatos de auditoria, no fichas ni documentos.
                    // Las familias tampoco: solo ven su panel.
                    auth.requestMatchers("/api/expedientes", "/api/expedientes/**",
                                         "/api/familias", "/api/familias/**")
                        .hasAnyRole("TECNICO", "JUEZ");
                    auth.anyRequest().authenticated();
                })
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Sin token -> 401 (no te identificaste).
                // Con token pero sin el rol -> 403 (lo maneja Spring aparte).
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                // La consola H2 se muestra en un iframe de su mismo origen; nada
                // de otro sitio puede incrustar las pantallas (clickjacking).
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }
}
