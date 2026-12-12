package br.com.esig.taskmanager.util;

import br.com.esig.taskmanager.controller.LoginBean;
import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebFilter(urlPatterns = { "*.xhtml" })
public class AutenticacaoFilter implements Filter {

    @Inject
    private LoginBean loginBean;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String contextPath = req.getContextPath();
        String uri = req.getRequestURI();

        // Permite o acesso à página de login e aos recursos (CSS, imagens, JS do PrimeFaces)
        if (uri.contains("/login.xhtml") || uri.contains("/resources/") || uri.contains("/jakarta.faces.resource/")) {
            chain.doFilter(request, response);
            return;
        }

        // Se o usuário não estiver logado, manda ele para o login
        if (loginBean == null || !loginBean.isLogado()) {
            res.sendRedirect(contextPath + "/login.xhtml");
            return;
        }

        // Se estiver logado, continua a requisição
        chain.doFilter(request, response);
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}
    @Override
    public void destroy() {}
}