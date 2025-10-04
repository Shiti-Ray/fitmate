package com.fitmate.user.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Value("auth0-role-claims")
    private String roleClaims;

    private final static List<String> ROLE_LIST = List.of("USER", "TRAINER", "ADMIN");

    @Override
    protected void doFilterInternal(final HttpServletRequest request, final HttpServletResponse response, final FilterChain filterChain) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");
        if(StringUtils.isNotEmpty(authHeader) && authHeader.startsWith("Bearer ")) {
            final String token = authHeader.substring(7);
            try {
                final String[] parts = token.split("\\.");
                final String payLoad = new String(Base64.getUrlDecoder().decode(parts[1]));
                final JSONObject json = new JSONObject(payLoad);
                final String username = json.getString("sub");
                final List<SimpleGrantedAuthority> authorities = ROLE_LIST.stream().filter(
                        role -> json.optJSONArray(roleClaims) != null && json.getJSONArray(roleClaims).toList().contains(role))
                                .map(role -> new SimpleGrantedAuthority("ROLE_" + role)).collect(Collectors.toList());
                if(authorities.isEmpty()) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                }
                final UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(username, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (Exception e) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            }
            filterChain.doFilter(request, response);
        }
    }
}
