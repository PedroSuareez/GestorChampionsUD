package filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final String[] PUBLICAS = {
        "/login.xhtml",
        "/login.jsf",
        "/jakarta.faces.resource",
        "/javax.faces.resource",
        ".css",
        ".js",
        ".png",
        ".jpg",
        ".ico",
        ".woff",
        ".ttf"
    };

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest)  request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String uri = req.getRequestURI();

        for (String publica : PUBLICAS) {
            if (uri.contains(publica)) {
                chain.doFilter(request, response);
                return;
            }
        }

        HttpSession session  = req.getSession(false);
        boolean     logueado = session != null
                && Boolean.TRUE.equals(session.getAttribute("logueado"));

        if (logueado) {
            chain.doFilter(request, response);
        } else {
            resp.sendRedirect(req.getContextPath() + "/login.xhtml");
        }
    }
}