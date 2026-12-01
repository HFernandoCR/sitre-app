package logica_negocio;

import acceso_datos.EstudianteFacade;
import acceso_datos.DocenteFacade;
import acceso_datos.OrganizacionFacade;
import acceso_datos.UsuarioFacade;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import modelo.Docente;
import modelo.Estudiante;
import modelo.Organizacion;
import modelo.Usuario;

@Stateless
@LocalBean
public class Usuarios {

    @EJB private UsuarioFacade usuarioF;
    @EJB private EstudianteFacade estudianteF;
    @EJB private DocenteFacade docenteF;
    @EJB private OrganizacionFacade organizacionF;

    public Usuario autenticar(String correo, String contrasena) throws ReglaNegocioException {
        Usuario u = usuarioF.buscarPorCorreo(correo);
        // Las contraseñas se comparan en texto plano por decisión del equipo para pruebas locales.
        if (u == null || !u.getContrasenaHash().equals(contrasena)) {
            throw new ReglaNegocioException("Correo o contraseña incorrectos.");
        }
        return u;
    }

    public Estudiante getEstudiante(Long idUsuario) {
        return estudianteF.find(idUsuario);
    }

    public Docente getDocente(Long idUsuario) {
        return docenteF.find(idUsuario);
    }

    public Organizacion getOrganizacion(Long idUsuario) {
        return organizacionF.find(idUsuario);
    }

    public List<Usuario> getUsuariosPorRol(String rol) {
        return usuarioF.buscarPorRol(rol);
    }
}
