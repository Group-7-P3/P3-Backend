package com.innovaid.subscriptionmanager.config;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component 
public class ApiKeyFilter extends OncePerRequestFilter {
    
    @Value("${API_KEY}")
    private String apiKey;
 
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // Jeg ved ikke hvad halvdelen af det her lort gør

        String requestApiKey = request.getHeader("X-API-Key");
        
        if (apiKey.equals(requestApiKey)){
            UsernamePasswordAuthenticationToken upaToken = 
            new UsernamePasswordAuthenticationToken("website", null, List.of());

            SecurityContextHolder.getContext().setAuthentication(upaToken);
        }
        
        filterChain.doFilter(request, response);
    }
}
