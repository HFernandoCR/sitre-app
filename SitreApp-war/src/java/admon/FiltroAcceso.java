package admon;

import java.io.IOException;
import javax.inject.Inject;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebFilter("/faces/*")
public class FiltroAcceso implements Filter {

    @Inject
    private AdmSesion admSesion;

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  request  = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String servletPath = request.getServletPath();
        String pathInfo    = request.getPathInfo();
        String ruta        = (servletPath != null ? servletPath : "")
                           + (pathInfo != null ? pathInfo : "");

        boolean esLogin   = "/faces/Vista/login.xhtml".equals(ruta);
        boolean esRecurso = ruta.startsWith("/faces/javax.faces.resource/");

        if (esRecurso) {
            chain.doFilter(req, res);
            return;
        }

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");

        if (esLogin) {
            chain.doFilter(req, res);
            return;
        }

        if (admSesion.getUsuario() == null) {
            response.sendRedirect(request.getContextPath() + "/faces/Vista/login.xhtml");
            return;
        }

        chain.doFilter(req, res);
    }

    @Override public void init(FilterConfig fc) throws ServletException {}
    @Override public void destroy() {}
}
