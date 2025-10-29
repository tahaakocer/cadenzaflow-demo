package com.pia.example_service.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pia.example_service.controller.GeneralResponse;
import com.pia.example_service.exception.InvalidJwtException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class CustomAuthEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {

        HttpStatus httpStatus = HttpStatus.UNAUTHORIZED;
        String code = "UNAUTHORIZED";
        String message = "Kimlik dogrulama basarısız.";

        Throwable cause = authException.getCause();

        if (cause instanceof JwtValidationException jwtValidationEx) {
            boolean expired = jwtValidationEx.getErrors().stream()
                    .anyMatch(err -> err.getDescription() != null &&
                            err.getDescription().toLowerCase().contains("expired"));

            if (expired) {
                code = "TOKEN_EXPIRED";
                message = "Token süresi dolmuş.";
            } else {
                code = "INVALID_TOKEN";
                message = "Token geçersiz veya doğrulaması başarısız.";
            }
        } else if (cause instanceof BadJwtException) {
            code = "MALFORMED_TOKEN";
            message = "Token formatı hatalı veya çözülemedi.";

        } else if (cause instanceof InvalidJwtException invalidJwtEx) {
            code = "INVALID_CLAIMS";
            message = invalidJwtEx.getMessage();
        }
        GeneralResponse<Object> body = GeneralResponse.builder()
                .code(code)
                .message(message)
                .data(null)
                .build();

        response.setStatus(httpStatus.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
