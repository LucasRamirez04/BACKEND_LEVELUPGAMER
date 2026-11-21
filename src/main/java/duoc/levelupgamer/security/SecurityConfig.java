package duoc.levelupgamer.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import duoc.levelupgamer.repository.UsuarioRepository;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@Configuration
@OpenAPIDefinition(security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtFilter jwtFilter) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // Públicos: autenticación, versión y Swagger
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/registro").permitAll()
                .requestMatchers("/api", "/api/", "/error").permitAll()
                .requestMatchers("/doc/**", "/swagger-ui/**", "/v3/api-docs/**").permitAll()

                // PRODUCTOS: Catálogo público (GET), CRUD solo Administrador
                .requestMatchers(HttpMethod.GET, "/api/v1/productos/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/productos/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.PUT, "/api/v1/productos/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/productos/**").hasRole("ADMINISTRADOR")

                // CATEGORIAS: Lectura pública (GET), CRUD solo Administrador
                .requestMatchers(HttpMethod.GET, "/api/v1/categorias/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/categorias/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.PUT, "/api/v1/categorias/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/categorias/**").hasRole("ADMINISTRADOR")

                // USUARIOS: Todo el CRUD solo Administrador
                .requestMatchers("/api/v1/usuarios/**").hasRole("ADMINISTRADOR")

                // VENTAS: Comprar (POST) cualquier usuario logueado; listar/editar/borrar solo Administrador
                .requestMatchers(HttpMethod.POST, "/api/v1/ventas/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/v1/ventas/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.PUT, "/api/v1/ventas/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/ventas/**").hasRole("ADMINISTRADOR")

                // BOLETAS: Emitir (POST) cualquier usuario logueado; listar/editar/borrar solo Administrador
                .requestMatchers(HttpMethod.POST, "/api/v1/boletas/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/v1/boletas/listar").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.GET, "/api/v1/boletas/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/v1/boletas/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/boletas/**").hasRole("ADMINISTRADOR")

                // DETALLE VENTAS: Crear y ver detalle de compra cualquier logueado; listar todo/editar/borrar solo Administrador
                .requestMatchers(HttpMethod.POST, "/api/v1/detalle-ventas/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/v1/detalle-ventas/listar").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.GET, "/api/v1/detalle-ventas/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/v1/detalle-ventas/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/detalle-ventas/**").hasRole("ADMINISTRADOR")

                // Cualquier otra ruta requiere estar autenticado
                .anyRequest().authenticated()
            )
            // sin token (o con token vencido) responde 401
            .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // evita que Spring cree un usuario en memoria con password generada
    @Bean
    public UserDetailsService userDetailsService(UsuarioRepository usuarioRepository) {
        return username -> usuarioRepository.findByCorreo(username)
                .map(u -> User.withUsername(u.getCorreo())
                        .password(u.getContrasena())
                        .roles(u.getRol())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
    }

    // CORS para todos los endpoints: cualquier origen, metodo y header
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("*"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

}