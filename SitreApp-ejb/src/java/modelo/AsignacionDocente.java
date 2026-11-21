/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

/**
 *
 * @author Equipo SITRE
 */
@Entity
@Table(name = "asignacion_docente")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "AsignacionDocente.findAll", query = "SELECT a FROM AsignacionDocente a"),
    @NamedQuery(name = "AsignacionDocente.findByIdAsignacion", query = "SELECT a FROM AsignacionDocente a WHERE a.idAsignacion = :idAsignacion"),
    @NamedQuery(name = "AsignacionDocente.findByTipo", query = "SELECT a FROM AsignacionDocente a WHERE a.tipo = :tipo"),
    @NamedQuery(name = "AsignacionDocente.findByFechaAsignacion", query = "SELECT a FROM AsignacionDocente a WHERE a.fechaAsignacion = :fechaAsignacion"),
    @NamedQuery(name = "AsignacionDocente.findByPlazoSla", query = "SELECT a FROM AsignacionDocente a WHERE a.plazoSla = :plazoSla"),
    @NamedQuery(name = "AsignacionDocente.findByActiva", query = "SELECT a FROM AsignacionDocente a WHERE a.activa = :activa")})
public class AsignacionDocente implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_asignacion")
    private Long idAsignacion;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 2147483647)
    @Column(name = "tipo")
    private String tipo;
    @Basic(optional = false)
    @NotNull
    @Column(name = "fecha_asignacion")
    @Temporal(TemporalType.DATE)
    private Date fechaAsignacion;
    @Column(name = "plazo_sla")
    private Short plazoSla;
    @Basic(optional = false)
    @NotNull
    @Column(name = "activa")
    private boolean activa;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idAsignacion")
    private List<Anteproyecto> anteproyectoList;
    @JoinColumn(name = "id_docente", referencedColumnName = "id_usuario")
    @ManyToOne(optional = false)
    private Docente idDocente;
    @JoinColumn(name = "id_estudiante", referencedColumnName = "id_usuario")
    @ManyToOne
    private Estudiante idEstudiante;
    @JoinColumn(name = "id_periodo", referencedColumnName = "id_periodo")
    @ManyToOne(optional = false)
    private PeriodoResidencia idPeriodo;
    @JoinColumn(name = "id_proyecto", referencedColumnName = "id_proyecto")
    @ManyToOne
    private Proyecto idProyecto;

    public AsignacionDocente() {
    }

    public AsignacionDocente(Long idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public AsignacionDocente(Long idAsignacion, String tipo, Date fechaAsignacion, boolean activa) {
        this.idAsignacion = idAsignacion;
        this.tipo = tipo;
        this.fechaAsignacion = fechaAsignacion;
        this.activa = activa;
    }

    public Long getIdAsignacion() {
        return idAsignacion;
    }

    public void setIdAsignacion(Long idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Date getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(Date fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    public Short getPlazoSla() {
        return plazoSla;
    }

    public void setPlazoSla(Short plazoSla) {
        this.plazoSla = plazoSla;
    }

    public boolean getActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    @XmlTransient
    public List<Anteproyecto> getAnteproyectoList() {
        return anteproyectoList;
    }

    public void setAnteproyectoList(List<Anteproyecto> anteproyectoList) {
        this.anteproyectoList = anteproyectoList;
    }

    public Docente getIdDocente() {
        return idDocente;
    }

    public void setIdDocente(Docente idDocente) {
        this.idDocente = idDocente;
    }

    public Estudiante getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(Estudiante idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public PeriodoResidencia getIdPeriodo() {
        return idPeriodo;
    }

    public void setIdPeriodo(PeriodoResidencia idPeriodo) {
        this.idPeriodo = idPeriodo;
    }

    public Proyecto getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Proyecto idProyecto) {
        this.idProyecto = idProyecto;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idAsignacion != null ? idAsignacion.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof AsignacionDocente)) {
            return false;
        }
        AsignacionDocente other = (AsignacionDocente) object;
        if ((this.idAsignacion == null && other.idAsignacion != null) || (this.idAsignacion != null && !this.idAsignacion.equals(other.idAsignacion))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.AsignacionDocente[ idAsignacion=" + idAsignacion + " ]";
    }
    
}
