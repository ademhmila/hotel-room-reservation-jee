package com.hotel.reservation.security;

import com.hotel.reservation.service.SettingsService;
import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

@WebFilter("/*")
public class SiteSettingsFilter implements Filter {

    @Inject
    private SettingsService settingsService;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request instanceof HttpServletRequest req) {
            String path = req.getServletPath();
            if (path != null && !path.startsWith("/api") && !path.startsWith("/assets")) {
                req.setAttribute("siteSettings", settingsService.getSettings());
            }
        }
        chain.doFilter(request, response);
    }
}
