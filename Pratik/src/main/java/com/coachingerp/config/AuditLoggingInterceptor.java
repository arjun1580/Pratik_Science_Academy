package com.coachingerp.config;

import com.coachingerp.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
public class AuditLoggingInterceptor implements HandlerInterceptor {

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        String method = request.getMethod();
        if (!("POST".equals(method) || "PUT".equals(method) || "DELETE".equals(method))) {
            return;
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String actor = "anonymous";
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal principal) {
            actor = principal.getUsername();
        }
        log.debug("audit actor={} method={} path={} status={}", actor, method, request.getRequestURI(), response.getStatus());
    }
}
