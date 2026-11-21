/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinColumns;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

/**
 *
 * @author Equipo SITRE
 */
@Entity
@Table(name = "estudiante")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Estudiante.findAll", query = "SELECT e FROM Estudiante e"),
    @NamedQuery(name = "Estudiante.findByIdUsuario", query = "SELECT e FROM Estudiante e WHERE e.idUsuario = :idUsuario"),
    @NamedQuery(name = "Estudiante.findByNumeroControl", query = "SELECT e FROM Estudiante e WHERE e.numeroControl = :numeroControl"),
    @NamedQuery(name = "Estudiante.findByNombre", query = "SELECT e FROM Estudiante e WHERE e.nombre = :nombre"),
    @NamedQuery(name = "Estudiante.findByPorcentajeCreditos", query = "SELECT e FROM Estudiante e WHERE e.porcentajeCreditos = :porcentajeCreditos"),
    @NamedQuery(name = "Estudiante.findByEstatusElegibilidad", query = "SELECT e FROM Estudiante e WHERE e.estatusElegibilidad = :estatusElegibilidad")})
public class Estudiante implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @NotNull
    @Column(name = "id_usuario")
    private Long idUsuario;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 10)
    @Column(name = "numero_control")
    private String numeroControl;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 150)
    @Column(name = "nombre")
    private String nombre;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Basic(optional = false)
    @NotNull
    @Column(name = "porcentaje_creditos")
    private BigDecimal porcentajeCreditos;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 2147483647)
    @Column(name = "estatus_elegibilidad")
    private String estatusElegibilidad;
    @JoinColumns({
        @JoinColumn(name = "id_usuario", referencedColumnName = "id_usuario", insertable = false, updatable = false),
        @JoinColumn(name = "rol", referencedColumnName = "rol")})
    @ManyToOne(optional = false)
    private Usuario usuario;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idEstudiante")
    private List<Anteproyecto> anteproyectoList;
    @OneToMany(mappedBy = "idEstudiante")
    private List<AsignacionDocente> asignacionDocenteList;
    @OneToMany(mappedBy = "idEstudiante")
    private List<Documento> documentoList;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idEstudiante")
    private List<Reserva> reservaList;

    public Estudiante() {
    }

    public Estudiante(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Estudiante(Long idUsuario, String numeroControl, String nombre, BigDecimal porcentajeCreditos, String estatusElegibilidad) {
        this.idUsuario = idUsuario;
        this.numeroControl = numeroControl;
        this.nombre = nombre;
        this.porcentajeCreditos = porcentajeCreditos;
        this.estatusElegibilidad = estatusElegibilidad;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNumeroControl() {
        return numeroControl;
    }

    public void setNumeroControl(String numeroControl) {
        this.numeroControl = numeroControl;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getPorcentajeCreditos() {
        return porcentajeCreditos;
    }

    public void setPorcentajeCreditos(BigDecimal porcentajeCreditos) {
        this.porcentajeCreditos = porcentajeCreditos;
    }

    public String getEstatusElegibilidad() {
        return estatusElegibilidad;
    }

    public void setEstatusElegibilidad(String estatusElegibilidad) {
        this.estatusElegibilidad = estatusElegibilidad;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    @XmlTransient
    public List<Anteproyecto> getAnteproyectoList() {
        return anteproyectoList;
    }

    public void setAnteproyectoList(List<Anteproyecto> anteproyectoList) {
        this.anteproyectoList = anteproyectoList;
    }

    @XmlTransient
    public List<AsignacionDocente> getAsignacionDocenteList() {
        return asignacionDocenteList;
    }

    public void setAsignacionDocenteList(List<AsignacionDocente> asignacionDocenteList) {
        this.asignacionDocenteList = asignacionDocenteList;
    }

    @XmlTransient
    public List<Documento> getDocumentoList() {
        return documentoList;
    }

    public void setDocumentoList(List<Documento> documentoList) {
        this.documentoList = documentoList;
    }

    @XmlTransient
    public List<Reserva> getReservaList() {
        return reservaList;
    }

    public void setReservaList(List<Reserva> reservaList) {
        this.reservaList = reservaList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idUsuario != null ? idUsuario.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Estudiante)) {
            return false;
        }
        Estudiante other = (Estudiante) object;
        if ((this.idUsuario == null && other.idUsuario != null) || (this.idUsuario != null && !this.idUsuario.equals(other.idUsuario))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.Estudiante[ idUsuario=" + idUsuario + " ]";
    }
    
}
