package admon;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.ejb.EJBException;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import logica_negocio.Periodos;
import logica_negocio.ReglaNegocioException;
import logica_negocio.Reglas;
import modelo.PeriodoResidencia;

@Named("admPeriodos")
@ViewScoped
public class AdmPeriodos implements Serializable {

    private static final Logger LOG = Logger.getLogger(AdmPeriodos.class.getName());
    private static final ZoneId ZONA = ZoneId.of("America/Mexico_City");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @EJB private Periodos lnPeriodos;
    @Inject private AdmSesion admSesion;

    private List<PeriodoResidencia> periodos;
    private Long idPeriodo;
    private Date fechaInicio;
    private Date fechaFin;
    private LocalDate ventanaInicio;
    private LocalDate ventanaFin;

    @PostConstruct
    public void init() {
        periodos = lnPeriodos.getPeriodos();
        PeriodoResidencia vigente = lnPeriodos.getVigente();
        if (vigente != null) {
            idPeriodo = vigente.getIdPeriodo();
            fechaInicio = aDatePicker(aLocalDate(vigente.getFechaInicioOficial()));
            fechaFin = aDatePicker(aLocalDate(vigente.getFechaFinOficial()));
            calcularVentana();
        }
    }

    // Al cambiar de periodo solo se recalcula la ventana; las fechas elegidas se conservan.
    public void cambiarPeriodo() {
        calcularVentana();
    }

    private void calcularVentana() {
        ventanaInicio = null;
        ventanaFin = null;
        if (idPeriodo == null) {
            return;
        }
        try {
            LocalDate[] v = lnPeriodos.getVentana(idPeriodo);
            ventanaInicio = v[0];
            ventanaFin = v[1];
        } catch (ReglaNegocioException e) {
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al calcular la ventana del periodo", e);
            addError("Ocurrió un error al calcular los límites del periodo. Intenta de nuevo.");
        }
    }

    public void guardar() {
        try {
            lnPeriodos.asignarFechas(idPeriodo, fechaInicio, fechaFin, admSesion.getUsuario());
            periodos = lnPeriodos.getPeriodos();
            addInfo("Las fechas del periodo se guardaron y el periodo quedó como vigente.");
        } catch (ReglaNegocioException e) {
            periodos = lnPeriodos.getPeriodos();
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al guardar las fechas del periodo", e);
            addError("Ocurrió un error al guardar las fechas del periodo. Intenta de nuevo.");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al guardar las fechas del periodo", e);
            addError("Error inesperado al guardar las fechas del periodo.");
        }
    }

    // Etiqueta del selector: el ciclo y una marca para el vigente.
    public String etiqueta(PeriodoResidencia p) {
        return p.getCicloEscolar() + (p.getVigente() ? " (vigente)" : "");
    }

    // Duración en vivo; null si falta una fecha o el fin no es posterior al inicio.
    public Long getDuracion() {
        if (fechaInicio == null || fechaFin == null) {
            return null;
        }
        LocalDate inicio = aLocalDate(fechaInicio);
        LocalDate fin = aLocalDate(fechaFin);
        return fin.isAfter(inicio) ? Reglas.mesesCompletos(inicio, fin) : null;
    }

    public String getTextoDuracion() {
        Long meses = getDuracion();
        if (meses == null) {
            return "Elige las dos fechas (el fin debe ser posterior al inicio) para ver la duración.";
        }
        return "Duración: " + meses + (meses == 1 ? " mes completo." : " meses completos.");
    }

    public String getTextoVentana() {
        if (ventanaInicio == null) {
            return "Elige un periodo.";
        }
        return "Fechas permitidas: del " + ventanaInicio.format(FORMATO_FECHA)
            + " al " + ventanaFin.format(FORMATO_FECHA) + ".";
    }

    // Mismo texto que el EJB, para el validatorMessage de los datePicker.
    public String getMensajeFueraDePeriodo() {
        if (ventanaInicio == null) {
            return "Las fechas deben estar dentro del periodo elegido.";
        }
        return "Las fechas deben estar dentro del periodo: del " + ventanaInicio.format(FORMATO_FECHA)
            + " al " + ventanaFin.format(FORMATO_FECHA) + ".";
    }

    public Date getMinDate() {
        return aDatePicker(ventanaInicio);
    }

    public Date getMaxDate() {
        return aDatePicker(ventanaFin);
    }

    // Las fechas de la entidad son java.sql.Date; las del datePicker son java.util.Date en la zona del Tecnológico.
    private LocalDate aLocalDate(Date fecha) {
        if (fecha instanceof java.sql.Date) {
            return ((java.sql.Date) fecha).toLocalDate();
        }
        return fecha.toInstant().atZone(ZONA).toLocalDate();
    }

    private Date aDatePicker(LocalDate fecha) {
        return fecha == null ? null : Date.from(fecha.atStartOfDay(ZONA).toInstant());
    }

    private void addInfo(String msg) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, msg, msg));
    }

    private void addError(String msg) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, msg));
    }

    public List<PeriodoResidencia> getPeriodos() { return periodos; }
    public Long getIdPeriodo() { return idPeriodo; }
    public void setIdPeriodo(Long idPeriodo) { this.idPeriodo = idPeriodo; }
    public Date getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(Date fechaInicio) { this.fechaInicio = fechaInicio; }
    public Date getFechaFin() { return fechaFin; }
    public void setFechaFin(Date fechaFin) { this.fechaFin = fechaFin; }
}
