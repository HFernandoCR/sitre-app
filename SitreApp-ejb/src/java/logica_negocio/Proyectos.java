package logica_negocio;

import acceso_datos.ProyectoFacade;
import acceso_datos.ReservaFacade;
import acceso_datos.VersionProyectoFacade;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import modelo.Organizacion;
import modelo.Proyecto;
import modelo.VersionProyecto;
import modelo.VersionProyectoPK;

@Stateless
@LocalBean
public class Proyectos {

    @EJB private ProyectoFacade proyectoF;
    @EJB private ReservaFacade reservaF;
    @EJB private VersionProyectoFacade versionF;

    public List<Proyecto> getProyectosVigentes() {
        return proyectoF.buscarVigentes();
    }

    public List<Proyecto> getProyectosDeOrganizacion(Organizacion org) {
        return proyectoF.buscarPorOrganizacion(org);
    }

    public void registrar(Proyecto p, Organizacion org) throws ReglaNegocioException {
        if (org == null) {
            throw new ReglaNegocioException("La organización es obligatoria.");
        }
        validarCamposObligatorios(p);
        Date ahora = new Date();
        p.setIdOrganizacion(org);
        p.setCuposDisponibles(p.getCuposTotales());
        p.setEstado(Constantes.ESTADO_DISPONIBLE);
        p.setFechaRegistro(ahora);
        proyectoF.create(p);
        proyectoF.flush();
        crearVersion(p, (short) 1, ahora);
    }

    public void modificar(Proyecto p, Organizacion org) throws ReglaNegocioException {
        if (org == null) {
            throw new ReglaNegocioException("La organización es obligatoria.");
        }
        validarCamposObligatorios(p);
        Proyecto actual = proyectoF.buscarParaActualizar(p.getIdProyecto());
        if (actual == null) {
            throw new ReglaNegocioException("El proyecto no existe.");
        }
        if (actual.getIdOrganizacion() == null || !actual.getIdOrganizacion().equals(org)) {
            throw new ReglaNegocioException(
                "Solo puedes modificar proyectos de tu organización.");
        }
        if (Constantes.ESTADO_RETIRADO.equals(actual.getEstado())) {
            throw new ReglaNegocioException(
                "No se puede modificar un proyecto retirado.");
        }

        // Consultar ocupadas y activas antes de mutar la entidad para evitar flush
        // prematuro que viole el CHECK de estado y cupos_disponibles.
        long ocupados = proyectoF.contarOcupadas(actual);
        int nuevosDisponibles = p.getCuposTotales() - (int) ocupados;
        if (nuevosDisponibles < 0) {
            throw new ReglaNegocioException(
                "Los cupos totales no pueden ser menores que las reservas activas y confirmadas ("
                + ocupados + ").");
        }
        long activas = nuevosDisponibles == 0 ? reservaF.contarActivasPorProyecto(actual) : 0;
        boolean retirado = Constantes.ESTADO_RETIRADO.equals(actual.getEstado());

        boolean requiereVersion = !Objects.equals(actual.getTitulo(), p.getTitulo())
                || !Objects.equals(actual.getDescripcion(), p.getDescripcion())
                || !Objects.equals(actual.getObjetivos(), p.getObjetivos());

        actual.setTitulo(p.getTitulo());
        actual.setDescripcion(p.getDescripcion());
        actual.setObjetivos(p.getObjetivos());
        actual.setPerfilRequerido(p.getPerfilRequerido());
        actual.setArea(p.getArea());
        actual.setAsesorExterno(p.getAsesorExterno());
        actual.setCorreoAsesorExterno(p.getCorreoAsesorExterno());
        actual.setCuposTotales(p.getCuposTotales());
        actual.setCuposDisponibles((short) nuevosDisponibles);
        // El estado se calcula con las consultas ya hechas: sin consultas tras mutar
        // la entidad, no hay flush prematuro que viole proyecto_check1.
        actual.setEstado(Reglas.estadoProyecto(nuevosDisponibles, activas, retirado));
        proyectoF.edit(actual);

        if (requiereVersion) {
            short siguiente = versionF.siguienteNumeroVersion(actual.getIdProyecto());
            crearVersion(actual, siguiente, new Date());
        }
    }

    private void crearVersion(Proyecto p, short numeroVersion, Date fecha) {
        VersionProyectoPK pk = new VersionProyectoPK(p.getIdProyecto(), numeroVersion);
        String alcance = p.getDescripcion() + "\nObjetivos: " + p.getObjetivos();
        VersionProyecto version = new VersionProyecto(pk, p.getTitulo(), alcance, fecha);
        version.setProyecto(p);
        versionF.create(version);
    }

    private void validarCamposObligatorios(Proyecto p) throws ReglaNegocioException {
        if (p == null) {
            throw new ReglaNegocioException("Los datos del proyecto son obligatorios.");
        }
        validarTexto(p.getTitulo(), "El título es obligatorio.");
        validarTexto(p.getDescripcion(), "La descripción es obligatoria.");
        validarTexto(p.getObjetivos(), "Los objetivos son obligatorios.");
        validarTexto(p.getPerfilRequerido(), "El perfil requerido es obligatorio.");
        validarTexto(p.getArea(), "El área es obligatoria.");
        validarTexto(p.getAsesorExterno(), "El nombre del asesor externo es obligatorio.");
        validarTexto(p.getCorreoAsesorExterno(), "El correo del asesor externo es obligatorio.");
        if (!Reglas.esCorreoValido(p.getCorreoAsesorExterno())) {
            throw new ReglaNegocioException(
                "El correo del asesor externo no tiene un formato válido.");
        }
        Reglas.validarCupos((int) p.getCuposTotales());
        // Ya validado: se guardan los textos sin espacios sobrantes
        p.setTitulo(p.getTitulo().trim());
        p.setDescripcion(p.getDescripcion().trim());
        p.setObjetivos(p.getObjetivos().trim());
        p.setPerfilRequerido(p.getPerfilRequerido().trim());
        p.setArea(p.getArea().trim());
        p.setAsesorExterno(p.getAsesorExterno().trim());
        p.setCorreoAsesorExterno(p.getCorreoAsesorExterno().trim());
    }

    private void validarTexto(String valor, String mensaje) throws ReglaNegocioException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ReglaNegocioException(mensaje);
        }
    }

    public List<Proyecto> getTodos() {
        return proyectoF.findAll();
    }

    public long contarDisponibles() {
        return proyectoF.contarPorEstado(Constantes.ESTADO_DISPONIBLE);
    }

    public long contarReservados() {
        return proyectoF.contarPorEstado(Constantes.ESTADO_RESERVADO);
    }

    public long contarRetirados() {
        return proyectoF.contarPorEstado(Constantes.ESTADO_RETIRADO);
    }

    public long contarSinCupo() {
        return proyectoF.contarSinCupo();
    }

    // Proyectos disponibles para el selector de reasignación.
    public List<Proyecto> getProyectosParaReasignar() {
        return proyectoF.buscarConCupos();
    }
}
