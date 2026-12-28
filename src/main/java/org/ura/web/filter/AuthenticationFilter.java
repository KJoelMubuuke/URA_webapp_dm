package org.ura.web.filter;

import jakarta.inject.Inject;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.ura.web.bean.SessionBean;

import java.io.IOException;

/** Prevents protected JSF views from executing without an authorised session. */
@WebFilter(urlPatterns = {"/taxpayer/*", "/officer/*", "/clearance/*"})
public class AuthenticationFilter implements Filter {

    @Inject
    private SessionBean sessionBean;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        if (sessionBean == null || !sessionBean.isLoggedIn()) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login.xhtml");
            return;
        }

        String path = httpRequest.getServletPath();
        boolean permitted = (path.startsWith("/taxpayer/") && sessionBean.isTaxpayer())
                || (path.startsWith("/officer/") && (sessionBean.isOfficer() || sessionBean.isAdmin()))
                || (path.startsWith("/clearance/") && (sessionBean.isClearanceOfficer() || sessionBean.isAdmin()));

        if (!permitted) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + landingPage());
            return;
        }

        chain.doFilter(request, response);
    }

    private String landingPage() {
        if (sessionBean.isTaxpayer()) return "/taxpayer/dashboard.xhtml";
        if (sessionBean.isClearanceOfficer()) return "/clearance/dashboard.xhtml";
        return "/officer/dashboard.xhtml";
    }
}
