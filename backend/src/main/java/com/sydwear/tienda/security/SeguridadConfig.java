package com.sydwear.tienda.security;

import com.sydwear.tienda.repository.UsuarioRepository;
import com.sydwear.tienda.service.JwtService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SeguridadConfig {

    @Bean
    public SecurityFilterChain seguridad(
            HttpSecurity http,
            JwtService jwtService,
            UsuarioRepository usuarioRepository) throws Exception {

        JwtFiltro filtro = new JwtFiltro(jwtService, usuarioRepository);

        // Desactivamos CSRF porque usamos tokens JWT
        http.csrf(csrf -> csrf.disable());

        // No guardamos sesiones de usuarios
        http.sessionManagement(sesion ->
                sesion.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS
                )
        );

        // Indicamos las rutas publicas y protegidas
        http.authorizeHttpRequests(permisos -> permisos

                // Paginas y documentacion de Swagger
                .requestMatchers(
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/v3/api-docs/**"
                ).permitAll()

                // Dejamos que Spring muestre los errores
                .requestMatchers("/error").permitAll()

                // Registro y login publicos
                .requestMatchers(HttpMethod.POST,
                        "/api/auth/registro",
                        "/api/auth/login"
                ).permitAll()

                // Solo los administradores pueden acceder
                .requestMatchers("/api/admin/**").hasRole("ADMIN")

                // El resto necesita iniciar sesion
                .anyRequest().authenticated()
        );

        // Comprobamos el token antes de autorizar
        http.addFilterBefore(
                filtro,
                UsernamePasswordAuthenticationFilter.class
        );

        // Respondemos con 401 o 403 segun el problema
        http.exceptionHandling(errores -> errores

                .authenticationEntryPoint((request, response, error) ->
                        response.sendError(401, "No autenticado")
                )

                .accessDeniedHandler((request, response, error) ->
                        response.sendError(403, "Acceso prohibido")
                )
        );

        return http.build();
    }
}