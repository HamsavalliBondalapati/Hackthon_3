package com.eduassess.evaluation.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class InstanceHeaderFilter extends OncePerRequestFilter {

    private final Environment environment;

    public InstanceHeaderFilter(Environment environment) {
        this.environment = environment;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String port = environment.getProperty("local.server.port",
                environment.getProperty("server.port", "8084"));
        response.setHeader("X-Service-Instance", "evaluation-service:" + port);
        filterChain.doFilter(request, response);
    }
}
