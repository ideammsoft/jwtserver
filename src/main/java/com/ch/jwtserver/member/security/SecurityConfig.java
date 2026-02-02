package com.ch.jwtserver.member.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {
//    private final CustomLoginSuccessHandler customLoginSuccessHandler;
//
//    public SecurityConfig(CustomLoginSuccessHandler customLoginSuccessHandler) {
//        this.customLoginSuccessHandler = customLoginSuccessHandler;
//    }
    // AuthenticationManager를 수동으로 등록 (Filter에서 사용하거나 필요시 주입)
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }


    @Bean
    public CorsConfigurationSource corsConfigurationSource(){
        //CORS 정책을 담는 설정(허용할 출처/메서드(GET,POST...)/헤더 등) 객체
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173")); // 금지사항!!!!!!!!!!!!!! * 패턴금지
        config.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
        config.setAllowedHeaders(List.of("*")); //혹시 보안을 더 강화할 일이 있다면, 헤더를 지정하는게 좋다
        config.setAllowCredentials(true);//만일 true로 주지 않으면, 브라우저가 쿠키를 보내지 않거나 응답을 막음
        config.setMaxAge(3600L); //3600초 동안을 동일 조건이라면 preflight 를 매번 하지 않음

        //허용할 URI패턴   우리의 경우   /api/**
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**",  config);

        return source;
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   CustomLoginSuccessHandler successHandler) throws Exception {
        http.cors(cors -> {});
        http.csrf(csrf -> csrf.disable());
        http.httpBasic(basic -> basic.disable());

        // 폼 로그인 설정
        http.formLogin(form -> form
                .loginProcessingUrl("/api/auth/login") // React에서 fetch 보낼 주소
                .usernameParameter("homepageId")       // React에서 보낼 ID 키값
                .passwordParameter("password")         // React에서 보낼 PW 키값
                .successHandler(successHandler) // 분리한 핸들러 연결
                .permitAll()
        );

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .anyRequest().authenticated()
        );

        return http.build();
    }
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http,CustomLoginSuccessHandler successHandler) throws Exception {
//        http
//                .csrf(csrf -> csrf.disable())
//                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
//                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers("/api/auth/**").permitAll() // 로그인 허용
//                        .anyRequest().authenticated()
//                )
//                .formLogin(form -> form
//                        .loginProcessingUrl("/api/auth/login")
//                        .usernameParameter("homepageId") // 리액트 formData 키값과 일치 필수
//                        .successHandler(successHandler)
//                        .failureHandler((req, res, e) -> { // 실패 시 JSON 응답
//                            res.setStatus(401);
//                            res.getWriter().write("{\"error\":\"login failed\"}");
//                        })
//                );
//        // .oauth2Login(...) -> 문제가 해결될 때까지 잠시 주석 처리하세요.
//
//        return http.build();
//    }

}
