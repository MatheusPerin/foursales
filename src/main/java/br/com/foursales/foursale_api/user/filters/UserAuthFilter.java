package br.com.foursales.foursale_api.user.filters;

import java.io.IOException;
import java.util.Collections;
import java.util.Optional;

import br.com.foursales.foursale_api.config.ConfigTokenProvider;
import br.com.foursales.foursale_api.user.UserRepository;
import br.com.foursales.foursale_api.user.enums.UserRole;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserAuthFilter extends OncePerRequestFilter {

    private final ConfigTokenProvider configJwtProvider;
    private final UserRepository userRepository;

    @SuppressWarnings("null")
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            String token = getToken(request);

            if (ObjectUtils.isEmpty(token)) {
                SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(null, null, Collections.singletonList(UserRole.PUBLIC))
                );

                filterChain.doFilter(request, response);
                return;
            }

            String username = configJwtProvider.getValueByToken(token);

            userRepository.findByUsername(username)
                .ifPresent(user ->
                    SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities())
                    )
                );
        } catch (Exception e) {
            SecurityContextHolder.clearContext();
            log.error("Error in AuthFilter", e);
        }

        filterChain.doFilter(request, response);
    }

    private String getToken(HttpServletRequest request) {
        return Optional
            .ofNullable(request.getHeader("Authorization"))
            .map(token -> token.replace("Bearer ", "").trim())
            .orElse(null);
    }

}
