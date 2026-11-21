package logica_negocio;

import acceso_datos.ProyectoFacade;
import java.util.Date;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import modelo.Organizacion;
import modelo.Proyecto;

@Stateless
@LocalBean
public class Proyectos {

    @EJB private ProyectoFacade proyectoF;

    public List<Proyecto> getProyectos() {
        return proyectoF.findAll();
    }

    public List<Proyecto> getProyectosVigentes() {
        return proyectoF.buscarVigentes();
    }

    public Proyecto getProyecto(Long id) {
        return proyectoF.find(id);
    }

    public List<Proyecto> getProyectosDeOrganizacion(Organizacion org) {
        return proyectoF.buscarPorOrganizacion(org);
    }

    public void registrar(Proyecto p, Organizacion org) throws ReglaNegocioException {
        validarCamposObligatorios(p);
        p.setIdOrganizacion(org);
        p.setCuposDisponibles(p.getCuposTotales());
        p.setEstado(Constantes.ESTADO_DISPONIBLE);
        p.setFechaRegistro(new Date());
        proyectoF.create(p);
    }

    public void modificar(Proyecto p) throws ReglaNegocioException {
        validarCamposObligatorios(p);
        Proyecto actual = proyectoF.find(p.getIdProyecto());
        if (actual == null) {
            throw new ReglaNegocioException("El proyecto no existe.");
        }
        long ocupados = proyectoF.contarOcupadas(actual);
        int nuevosDisponibles = p.getCuposTotales() - (int) ocupados;
        if (nuevosDisponibles < 0) {
            throw new ReglaNegocioException(
                "Los cupos totales no pueden ser menores que las reservas activas y confirmadas ("
                + ocupados + ").");
        }
        actual.setTitulo(p.getTitulo());
        actual.setDescripcion(p.getDescripcion());
        actual.setObjetivos(p.getObjetivos());
        actual.setPerfilRequerido(p.getPerfilRequerido());
        actual.setArea(p.getArea());
        actual.setAsesorExterno(p.getAsesorExterno());
        actual.setCorreoAsesorExterno(p.getCorreoAsesorExterno());
        actual.setCuposTotales(p.getCuposTotales());
        actual.setCuposDisponibles((short) nuevosDisponibles);
        proyectoF.edit(actual);
    }

    private void validarCamposObligatorios(Proyecto p) throws ReglaNegocioException {
        if (p.getCuposTotales() < 1) {
            throw new ReglaNegocioException("Los cupos totales deben ser al menos 1.");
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
