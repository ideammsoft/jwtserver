package com.ch.jwtserver.member.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
    public SecurityFilterChain securityFilterChain(HttpSecurity http)throws Exception{
        //스프링부트에서 설정해놓은 필터체인을 내가 원하는 방식으로 바꿔서 , 바뀐 securityFilterChain 반환
        http.cors(cors->{}); //위에 설정한 빈을 사용
        http.csrf(csrf->csrf.disable());

        //폼 로그인 끄기. jwt수업만을 위해
        http.formLogin(form->form.disable());
        http.httpBasic(basic->basic.disable());

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/test").permitAll()
                .requestMatchers("/api/auth/**", "/api/auth/login", "/api/auth").permitAll()
                .anyRequest().authenticated()
        );
        return http.build();
    }
}
