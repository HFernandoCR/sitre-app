package admon;

import java.io.Serializable;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import logica_negocio.Constantes;
import logica_negocio.ReglaNegocioException;
import logica_negocio.Usuarios;
import modelo.Docente;
import modelo.Estudiante;
import modelo.Organizacion;
import modelo.Usuario;

@Named("admSesion")
@SessionScoped
public class AdmSesion implements Serializable {

    @EJB private Usuarios lnUsuarios;

    private String correo;
    private String contrasena;
    private Usuario usuario;
    private Estudiante estudiante;
    private Docente docente;
    private Organizacion organizacion;

    public void iniciarSesion() {
        try {
            usuario = lnUsuarios.autenticar(correo, contrasena);
            FacesContext fc = FacesContext.getCurrentInstance();
            HttpServletRequest request =
                (HttpServletRequest) fc.getExternalContext().getRequest();
            if (request.getSession(false) != null) {
                request.changeSessionId();
            }
            cargarSubentidad();
            contrasena = null;
            fc.getExternalContext()
              .redirect(fc.getExternalContext().getRequestContextPath() + "/faces/index.xhtml");
        } catch (ReglaNegocioException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "No se pudo iniciar sesión.", e.getMessage()));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error al iniciar sesión.", e.getMessage()));
        }
    }

    private void cargarSubentidad() {
        if (usuario == null) return;
        switch (usuario.getRol()) {
            case Constantes.ROL_ESTUDIANTE:
                estudiante = lnUsuarios.getEstudiante(usuario.getIdUsuario());
                break;
            case Constantes.ROL_DOCENTE:
                docente = lnUsuarios.getDocente(usuario.getIdUsuario());
                break;
            case Constantes.ROL_ORGANIZACION:
                organizacion = lnUsuarios.getOrganizacion(usuario.getIdUsuario());
                break;
            default:
                break;
        }
    }

    public void cerrarSesion() {
        try {
            HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                                                            .getExternalContext().getSession(false);
            if (session != null) {
                session.invalidate();
            }
            FacesContext.getCurrentInstance().getExternalContext()
                        .redirect(FacesContext.getCurrentInstance()
                                              .getExternalContext()
                                              .getRequestContextPath() + "/faces/Vista/login.xhtml");
        } catch (Exception e) {
            // sesion ya invalida
        }
    }

    public boolean esRol(String rol) {
        return usuario != null && rol.equals(usuario.getRol());
    }

    public String getNombreMostrado() {
        if (usuario == null) return "";
        if (estudiante != null) return estudiante.getNombre();
        if (docente != null) return docente.getNombre();
        if (organizacion != null) return organizacion.getNombre();
        return usuario.getCorreo();
    }

    // Usar en f:viewAction para proteger páginas por rol.
    // Ejemplo: action="#{admSesion.verificarRol('ESTUDIANTE')}"
    public String verificarRol(String... rolesPermitidos) {
        if (usuario == null) {
            return "/Vista/login?faces-redirect=true";
        }
        for (String r : rolesPermitidos) {
            if (r.equals(usuario.getRol())) return null;
        }
        return "/index?faces-redirect=true";
    }

    public void refrescarEstudiante() {
        if (usuario != null && Constantes.ROL_ESTUDIANTE.equals(usuario.getRol())) {
            estudiante = lnUsuarios.getEstudiante(usuario.getIdUsuario());
        }
    }

    // Getters y setters
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
    public Usuario getUsuario() { return usuario; }
    public Estudiante getEstudiante() { return estudiante; }
    public Docente getDocente() { return docente; }
    public Organizacion getOrganizacion() { return organizacion; }
}
