package com.example.inventory.security;

import com.example.inventory.model.AppPage;
import com.example.inventory.model.User;
import com.example.inventory.repository.AppPageRepository;
import com.example.inventory.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;
import java.util.Set;

@Component
public class AccessControlInterceptor implements HandlerInterceptor {

    @Autowired
    private UserService userService;

    @Autowired
    private AppPageRepository pageRepository;

    private AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // If not authenticated or anonymous, let SecurityConfig handle it (or return
        // true)
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return true;
        }

        String requestURI = request.getRequestURI();

        // Skip static resources and common paths if not already excluded by filters
        if (requestURI.startsWith("/css") || requestURI.startsWith("/js") || requestURI.startsWith("/images")) {
            return true;
        }

        // Skip dashboard, settings, logout, error to prevent lockout
        if (requestURI.equals("/") || requestURI.equals("/dashboard") || requestURI.startsWith("/settings")
                || requestURI.startsWith("/logout") || requestURI.startsWith("/error")) {
            return true;
        }

        // Fetch User and their permissions
        User user = userService.getByUsername(auth.getName());
        if (user == null)
            return true; // Should not happen

        // If Admin, usually allow all, but requirement implies specifically giving
        // access.
        if ("ADMIN".equals(user.getRole())) {
            return true; // Simple override for now.
        }

        // Get all defined restricted pages
        List<AppPage> allPages = pageRepository.findAll();

        // Check if current URL matches any defined page URL pattern.
        // We find the MOST SPECIFIC match, not just the first one.
        AppPage matchedPage = null;
        String bestMatchPattern = null;

        for (AppPage page : allPages) {
            String[] patterns = page.getUrlPattern().split(",");
            for (String pattern : patterns) {
                String p = pattern.trim();
                if (pathMatcher.match(p, requestURI)) {
                    // If this pattern matches, check if it is more specific than the previous best
                    // match
                    if (bestMatchPattern == null
                            || pathMatcher.getPatternComparator(requestURI).compare(p, bestMatchPattern) < 0) {
                        bestMatchPattern = p;
                        matchedPage = page;
                    }
                }
            }
        }

        // If the URL corresponds to a restricted page...
        if (matchedPage != null) {
            // Check if user has this page in valid pages
            Set<AppPage> allowedPages = user.getAccessiblePages();
            boolean isAllowed = false;
            for (AppPage allowed : allowedPages) {
                if (allowed.getId().equals(matchedPage.getId())) {
                    isAllowed = true;
                    break;
                }
            }

            if (!isAllowed) {
                // Access Denied
                response.sendRedirect("/dashboard?error=AccessDenied");
                return false;
            }
        }

        return true;
    }
}
