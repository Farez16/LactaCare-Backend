package ista.M4A2.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuración de seguridad.
 *
 * - Sin sesión solo se puede: iniciar sesión, registrarse, recuperar la contraseña,
 *   validar datos del registro y cambiar la contraseña temporal del personal.
 * - Todo lo demás exige un JWT válido (Authorization: Bearer ...). Sin token: 401.
 * - Los roles salen del token (claim "rol"): PACIENTE, MEDICO y ADMINISTRADOR.
 *   Un rol sin permiso para la ruta recibe 403.
 * - CORS: usa el bean "corsFilter" de CorsConfig (orígenes permitidos de la web).
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private static final String ADMIN = "ADMINISTRADOR";
    private static final String MEDICO = "MEDICO";

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // API sin cookies: el token va en el header
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .authorizeHttpRequests(auth -> auth
                // --- Público ---
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/error").permitAll()
                .requestMatchers("/api/auth/generate-hash/**").hasRole(ADMIN) // herramienta de depuración
                .requestMatchers("/api/auth/**").permitAll() // login, registro, Google y recuperación
                .requestMatchers("/api/validacion/**").permitAll() // validaciones del formulario de registro
                .requestMatchers("/api/admin/empleados/cambiar-password-inicial",
                                 "/api/admin/empleados/verificar-estado/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()

                // --- Solo administrador ---
                .requestMatchers("/api/admin/**", "/api/roles/**", "/api/documentos/**",
                                 "/api/horarios-empleado/**", "/api/dias-laborables-empleado/**",
                                 "/api/dias-laborables/**", "/api/movil/doctor/test/**").hasRole(ADMIN)
                .requestMatchers(HttpMethod.POST, "/api/empleados/**").hasRole(ADMIN)
                .requestMatchers(HttpMethod.DELETE, "/api/empleados/**").hasRole(ADMIN)
                // Catálogos: cualquiera con sesión los lee, solo el administrador los cambia
                .requestMatchers(HttpMethod.GET, "/api/lactarios/**", "/api/instituciones/**", "/api/cubiculos/**",
                                 "/api/sugerencias/**", "/api/horarios-sala/**", "/api/dias-laborables-sala/**",
                                 "/api/sistema/**", "/api/imagenes/**").authenticated()
                .requestMatchers("/api/lactarios/**", "/api/instituciones/**", "/api/cubiculos/**",
                                 "/api/sugerencias/**", "/api/horarios-sala/**", "/api/dias-laborables-sala/**",
                                 "/api/sistema/**", "/api/imagenes/**").hasRole(ADMIN)
                .requestMatchers(HttpMethod.GET, "/api/refrigeradores/**").hasAnyRole(MEDICO, ADMIN)
                .requestMatchers("/api/refrigeradores/**").hasRole(ADMIN)

                // --- Personal de salud (médico y administrador) ---
                .requestMatchers("/api/movil/doctor/**", "/api/atenciones/**", "/api/contenedores-leche/**",
                                 "/api/ubicacionescontenedor/**", "/api/estadosrefrigerador/**",
                                 "/api/sistema-alertas/**", "/api/pacientes/**", "/api/empleados/**")
                    .hasAnyRole(MEDICO, ADMIN)

                // --- Reservas: la paciente solo crea, cancela y consulta las suyas (AccesoPaciente
                //     comprueba que sean de ella); los listados generales son del personal ---
                .requestMatchers(HttpMethod.GET, "/api/reservas/paciente/**", "/api/reservas/disponibilidad/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/reservas").authenticated()
                .requestMatchers(HttpMethod.PATCH, "/api/reservas/*/cancelar").authenticated()
                .requestMatchers("/api/reservas/**", "/api/movil/reservas/**",
                                 "/api/lactantes/**", "/api/contactos-emergencia/**").hasAnyRole(MEDICO, ADMIN)

                // --- Cualquier usuario con sesión (paciente incluida) ---
                // Inventario y perfil de paciente: AccesoPaciente limita a la paciente a sus propios datos
                // también cubículos móviles, chat y /api/user
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * El filtro JWT es un @Component: sin esto Spring Boot también lo registraría como filtro
     * de servlet normal, fuera de la cadena de seguridad. Solo debe correr dentro de ella.
     */
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(JwtAuthenticationFilter filter) {
        FilterRegistrationBean<JwtAuthenticationFilter> registro = new FilterRegistrationBean<>(filter);
        registro.setEnabled(false);
        return registro;
    }

    /**
     * Bean de PasswordEncoder usando BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
