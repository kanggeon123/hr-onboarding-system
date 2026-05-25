package org.beaconfire.housingservice.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Reads the user identity headers injected by the API Gateway after JWT validation,
 * and populates the Spring Security context so that @PreAuthorize works correctly.
 *
 * Headers set by the Gateway:
 *   X-User-Id    – numeric user ID
 *   X-User-Name  – username
 *   X-User-Email – email
 *   X-User-Roles – roles serialised via String.valueOf(List), e.g. "[HR]"
 */
@Component
public class GatewayHeaderAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String rolesHeader    = request.getHeader("X-User-Roles");
        String userNameHeader = request.getHeader("X-User-Name");
        String userIdHeader   = request.getHeader("X-User-Id");

        if (rolesHeader != null && !rolesHeader.isBlank()) {
            // Gateway uses String.valueOf(List<String>), producing e.g. "[HR]" or "[HR, EMPLOYEE]"
            // Strip brackets and whitespace, then split on commas.
            String cleaned = rolesHeader.replaceAll("[\\[\\]\\s]", "");

            List<SimpleGrantedAuthority> authorities = Arrays.stream(cleaned.split(","))
                    .filter(role -> !role.isEmpty())
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.trim()))
                    .collect(Collectors.toList());

            String principal = (userNameHeader != null) ? userNameHeader : userIdHeader;

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(principal, null, authorities);

            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }
}
