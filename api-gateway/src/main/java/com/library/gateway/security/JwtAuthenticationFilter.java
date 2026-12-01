package com.library.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;


public class JwtAuthenticationFilter implements WebFilter {

    private static final String USER_ID = "X-User-Id";
    private static final String USER_ROLE = "X-User-Role";

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        String userId = null;
        String role = null;
        if (auth != null && auth.startsWith("Bearer ")) {
            try {
                Claims claims = jwtUtil.parse(auth.substring(7));
                userId = claims.getSubject();
                role = claims.get("role", String.class);
            } catch (JwtException | IllegalArgumentException e) {
                // bad or expired token: continue without authentication, Security answers 401
                userId = null;
                role = null;
            }
        }

        final String finalUserId = userId;
        final String finalRole = role;

        
        ServerHttpRequest request = new ServerHttpRequestDecorator(exchange.getRequest()) {
            @Override
            public HttpHeaders getHeaders() {
                HttpHeaders headers = new HttpHeaders();
                headers.putAll(super.getHeaders());
                headers.remove(USER_ID);
                headers.remove(USER_ROLE);
                if (finalUserId != null && finalRole != null) {
                    headers.set(USER_ID, finalUserId);
                    headers.set(USER_ROLE, finalRole);
                }
                return headers;
            }
        };

        if (finalUserId == null || finalRole == null) {
            return chain.filter(exchange.mutate().request(request).build());
        }

        var authentication = new UsernamePasswordAuthenticationToken(
                finalUserId, null, List.of(new SimpleGrantedAuthority("ROLE_" + finalRole)));
        return chain.filter(exchange.mutate().request(request).build())
                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication));
    }
}
