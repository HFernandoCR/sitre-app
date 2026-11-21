/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author Equipo SITRE
 */
@Entity
@Table(name = "anteproyecto")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Anteproyecto.findAll", query = "SELECT a FROM Anteproyecto a"),
    @NamedQuery(name = "Anteproyecto.findByIdAnteproyecto", query = "SELECT a FROM Anteproyecto a WHERE a.idAnteproyecto = :idAnteproyecto"),
    @NamedQuery(name = "Anteproyecto.findByVersion", query = "SELECT a FROM Anteproyecto a WHERE a.version = :version"),
    @NamedQuery(name = "Anteproyecto.findByArchivo", query = "SELECT a FROM Anteproyecto a WHERE a.archivo = :archivo"),
    @NamedQuery(name = "Anteproyecto.findByFechaEnvio", query = "SELECT a FROM Anteproyecto a WHERE a.fechaEnvio = :fechaEnvio"),
    @NamedQuery(name = "Anteproyecto.findByEstatus", query = "SELECT a FROM Anteproyecto a WHERE a.estatus = :estatus"),
    @NamedQuery(name = "Anteproyecto.findByComentarios", query = "SELECT a FROM Anteproyecto a WHERE a.comentarios = :comentarios"),
    @NamedQuery(name = "Anteproyecto.findByFechaDictamen", query = "SELECT a FROM Anteproyecto a WHERE a.fechaDictamen = :fechaDictamen")})
public class Anteproyecto implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_anteproyecto")
    private Long idAnteproyecto;
    @Basic(optional = false)
    @NotNull
    @Column(name = "version")
    private short version;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 255)
    @Column(name = "archivo")
    private String archivo;
    @Basic(optional = false)
    @NotNull
    @Column(name = "fecha_envio")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaEnvio;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 2147483647)
    @Column(name = "estatus")
    private String estatus;
    @Size(max = 2147483647)
    @Column(name = "comentarios")
    private String comentarios;
    @Column(name = "fecha_dictamen")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaDictamen;
    @JoinColumn(name = "id_asignacion", referencedColumnName = "id_asignacion")
    @ManyToOne(optional = false)
    private AsignacionDocente idAsignacion;
    @JoinColumn(name = "id_estudiante", referencedColumnName = "id_usuario")
    @ManyToOne(optional = false)
    private Estudiante idEstudiante;
    @JoinColumn(name = "id_proyecto", referencedColumnName = "id_proyecto")
    @ManyToOne(optional = false)
    private Proyecto idProyecto;

    public Anteproyecto() {
    }

    public Anteproyecto(Long idAnteproyecto) {
        this.idAnteproyecto = idAnteproyecto;
    }

    public Anteproyecto(Long idAnteproyecto, short version, String archivo, Date fechaEnvio, String estatus) {
        this.idAnteproyecto = idAnteproyecto;
        this.version = version;
        this.archivo = archivo;
        this.fechaEnvio = fechaEnvio;
        this.estatus = estatus;
    }

    public Long getIdAnteproyecto() {
        return idAnteproyecto;
    }

    public void setIdAnteproyecto(Long idAnteproyecto) {
        this.idAnteproyecto = idAnteproyecto;
    }

    public short getVersion() {
        return version;
    }

    public void setVersion(short version) {
        this.version = version;
    }

    public String getArchivo() {
        return archivo;
    }

    public void setArchivo(String archivo) {
        this.archivo = archivo;
    }

    public Date getFechaEnvio() {
        return fechaEnvio;
    }

    public void setFechaEnvio(Date fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    public String getEstatus() {
        return estatus;
    }

    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }

    public String getComentarios() {
        return comentarios;
    }

    public void setComentarios(String comentarios) {
        this.comentarios = comentarios;
    }

    public Date getFechaDictamen() {
        return fechaDictamen;
    }

    public void setFechaDictamen(Date fechaDictamen) {
        this.fechaDictamen = fechaDictamen;
    }

    public AsignacionDocente getIdAsignacion() {
        return idAsignacion;
    }

    public void setIdAsignacion(AsignacionDocente idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public Estudiante getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(Estudiante idEstudiante) {
        this.idEstudiante = idEstudiante;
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
        hash += (idAnteproyecto != null ? idAnteproyecto.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Anteproyecto)) {
            return false;
        }
        Anteproyecto other = (Anteproyecto) object;
        if ((this.idAnteproyecto == null && other.idAnteproyecto != null) || (this.idAnteproyecto != null && !this.idAnteproyecto.equals(other.idAnteproyecto))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.Anteproyecto[ idAnteproyecto=" + idAnteproyecto + " ]";
    }
    
}
