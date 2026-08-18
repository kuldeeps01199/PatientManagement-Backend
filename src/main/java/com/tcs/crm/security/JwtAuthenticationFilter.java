package com.tcs.crm.security;

import com.tcs.crm.entity.User;
import com.tcs.crm.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository) {

        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        System.out.println("REQUEST = " + request.getMethod() + " " + request.getRequestURI());
        System.out.println("AUTH HEADER PRESENT = " + (authHeader != null));

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("NO BEARER TOKEN");
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            String username = jwtService.extractUsername(token);

            System.out.println("JWT USERNAME = " + username);

            if (username != null &&
                    SecurityContextHolder.getContext().getAuthentication() == null) {

                User user = userRepository.findByUsername(username)
                        .orElse(null);

                if (user == null) {
                    System.out.println("USER NOT FOUND IN DATABASE");
                    filterChain.doFilter(request, response);
                    return;
                }

                System.out.println("DATABASE USER = " + user.getUsername());
                System.out.println("DATABASE ROLE = " + user.getRole());

                if (jwtService.isTokenValid(token, user)) {

                    UserDetails userDetails =
                            org.springframework.security.core.userdetails.User
                                    .withUsername(user.getUsername())
                                    .password(user.getPassword())
                                    .roles(user.getRole().name())
                                    .build();

                    System.out.println(
                            "AUTHORITIES = " + userDetails.getAuthorities()
                    );

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    SecurityContextHolder
                            .getContext()
                            .setAuthentication(authentication);

                    System.out.println(
                            "SECURITY CONTEXT = "
                                    + SecurityContextHolder.getContext()
                                    .getAuthentication()
                    );

                } else {
                    System.out.println("JWT TOKEN INVALID");
                }
            }

        } catch (Exception e) {
            System.out.println("JWT ERROR = " + e.getClass().getName());
            System.out.println("JWT ERROR MESSAGE = " + e.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}

