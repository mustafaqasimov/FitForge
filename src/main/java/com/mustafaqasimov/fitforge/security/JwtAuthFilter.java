package com.mustafaqasimov.fitforge.security;

import com.mustafaqasimov.fitforge.enums.ActiveStatus;
import com.mustafaqasimov.fitforge.repository.RevokedAccessTokenRepository;
import com.mustafaqasimov.fitforge.repository.UserRepository;
import com.mustafaqasimov.fitforge.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final RevokedAccessTokenRepository revokedAccessTokenRepository;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String header = req.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith("Bearer ")) {
            jwt.verify(header.substring(7)).ifPresent(decoded -> {
                String jti = decoded.getId();
                if (jti != null && revokedAccessTokenRepository.existsByJti(jti)) {
                    return;
                }
                Long userId = Long.valueOf(decoded.getSubject());
                Integer tokenVer = decoded.getClaim("ver").isMissing() ? 0 : decoded.getClaim("ver").asInt();
                userRepository.findByIdAndActiveStatus(userId, ActiveStatus.ACTIVE).ifPresent(user -> {
                    int currentVer = user.getTokenVersion() != null ? user.getTokenVersion() : 0;
                    if (tokenVer != null && tokenVer == currentVer) {
                        SecurityContextHolder.getContext().setAuthentication(
                                new UsernamePasswordAuthenticationToken(
                                        userId, null,
                                        List.of(new SimpleGrantedAuthority("ROLE_" + decoded.getClaim("role").asString()))));
                    }
                });
            });
        }
        chain.doFilter(req, res);
    }
}
