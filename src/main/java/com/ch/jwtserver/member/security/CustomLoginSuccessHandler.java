package com.ch.jwtserver.member.security;

import com.ch.jwtserver.member.jwt.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class CustomLoginSuccessHandler implements AuthenticationSuccessHandler {

    private final JwtTokenProvider jwtTokenProvider;
    private final ObjectMapper objectMapper = new ObjectMapper(); // JSON 변환용

    public CustomLoginSuccessHandler(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        // 1. 인증된 사용자 정보 추출 (UserDetails를 구현했다면 getName()에 ID가 들어있음)
        String homepageId = authentication.getName();

        // 2. JWT 토큰 생성
        String token = jwtTokenProvider.createAccessToken(homepageId, List.of("ROLE_USER"));

        // 3. 응답 데이터 구성
        Map<String, String> responseData = new HashMap<>();
        responseData.put("accessToken", token);
        responseData.put("tokenType", "Bearer");

        // 4. JSON 응답 전송
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().write(objectMapper.writeValueAsString(responseData));
    }
}