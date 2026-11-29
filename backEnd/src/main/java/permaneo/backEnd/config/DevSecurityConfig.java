package permaneo.backEnd.config;

import permaneo.backEnd.security.DevAuthenticationFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@Profile("dev & !prod & !production")
@EnableMethodSecurity
public class DevSecurityConfig {

    private final DevAuthenticationFilter devAuthenticationFilter;

    public DevSecurityConfig(DevAuthenticationFilter devAuthenticationFilter) {
        this.devAuthenticationFilter = devAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain devSecurityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(e -> e.authenticationEntryPoint((req, res, falha) -> permaneo.backEnd.security.ErroAutenticacao.responder(res,401))
                        .accessDeniedHandler((req, res, falha) -> permaneo.backEnd.security.ErroAutenticacao.responder(res,403)))
                .authorizeHttpRequests(auth ->
                        auth.requestMatchers("/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**").permitAll().requestMatchers(org.springframework.http.HttpMethod.POST, "/api/auth/login").permitAll().anyRequest().authenticated()
                )
                .addFilterBefore(
                        devAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
