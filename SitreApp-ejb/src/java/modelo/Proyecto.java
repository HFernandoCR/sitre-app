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
@Table(name = "proyecto")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Proyecto.findAll", query = "SELECT p FROM Proyecto p"),
    @NamedQuery(name = "Proyecto.findByIdProyecto", query = "SELECT p FROM Proyecto p WHERE p.idProyecto = :idProyecto"),
    @NamedQuery(name = "Proyecto.findByTitulo", query = "SELECT p FROM Proyecto p WHERE p.titulo = :titulo"),
    @NamedQuery(name = "Proyecto.findByDescripcion", query = "SELECT p FROM Proyecto p WHERE p.descripcion = :descripcion"),
    @NamedQuery(name = "Proyecto.findByObjetivos", query = "SELECT p FROM Proyecto p WHERE p.objetivos = :objetivos"),
    @NamedQuery(name = "Proyecto.findByPerfilRequerido", query = "SELECT p FROM Proyecto p WHERE p.perfilRequerido = :perfilRequerido"),
    @NamedQuery(name = "Proyecto.findByArea", query = "SELECT p FROM Proyecto p WHERE p.area = :area"),
    @NamedQuery(name = "Proyecto.findByAsesorExterno", query = "SELECT p FROM Proyecto p WHERE p.asesorExterno = :asesorExterno"),
    @NamedQuery(name = "Proyecto.findByCorreoAsesorExterno", query = "SELECT p FROM Proyecto p WHERE p.correoAsesorExterno = :correoAsesorExterno"),
    @NamedQuery(name = "Proyecto.findByCuposTotales", query = "SELECT p FROM Proyecto p WHERE p.cuposTotales = :cuposTotales"),
    @NamedQuery(name = "Proyecto.findByCuposDisponibles", query = "SELECT p FROM Proyecto p WHERE p.cuposDisponibles = :cuposDisponibles"),
    @NamedQuery(name = "Proyecto.findByEstado", query = "SELECT p FROM Proyecto p WHERE p.estado = :estado"),
    @NamedQuery(name = "Proyecto.findByFechaRegistro", query = "SELECT p FROM Proyecto p WHERE p.fechaRegistro = :fechaRegistro")})
public class Proyecto implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_proyecto")
    private Long idProyecto;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 250)
    @Column(name = "titulo")
    private String titulo;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 2147483647)
    @Column(name = "descripcion")
    private String descripcion;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 2147483647)
    @Column(name = "objetivos")
    private String objetivos;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 200)
    @Column(name = "perfil_requerido")
    private String perfilRequerido;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 100)
    @Column(name = "area")
    private String area;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 150)
    @Column(name = "asesor_externo")
    private String asesorExterno;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 150)
    @Column(name = "correo_asesor_externo")
    private String correoAsesorExterno;
    @Basic(optional = false)
    @NotNull
    @Column(name = "cupos_totales")
    private short cuposTotales;
    @Basic(optional = false)
    @NotNull
    @Column(name = "cupos_disponibles")
    private short cuposDisponibles;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 2147483647)
    @Column(name = "estado")
    private String estado;
    @Basic(optional = false)
    @NotNull
    @Column(name = "fecha_registro")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaRegistro;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idProyecto")
    private List<Anteproyecto> anteproyectoList;
    @OneToMany(mappedBy = "idProyecto")
    private List<AsignacionDocente> asignacionDocenteList;
    @OneToMany(mappedBy = "idProyecto")
    private List<Documento> documentoList;
    @JoinColumn(name = "id_organizacion", referencedColumnName = "id_usuario")
    @ManyToOne(optional = false)
    private Organizacion idOrganizacion;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idProyecto")
    private List<Reserva> reservaList;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "proyecto")
    private List<VersionProyecto> versionProyectoList;

    public Proyecto() {
    }

    public Proyecto(Long idProyecto) {
        this.idProyecto = idProyecto;
    }

    public Proyecto(Long idProyecto, String titulo, String descripcion, String objetivos, String perfilRequerido, String area, String asesorExterno, String correoAsesorExterno, short cuposTotales, short cuposDisponibles, String estado, Date fechaRegistro) {
        this.idProyecto = idProyecto;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.objetivos = objetivos;
        this.perfilRequerido = perfilRequerido;
        this.area = area;
        this.asesorExterno = asesorExterno;
        this.correoAsesorExterno = correoAsesorExterno;
        this.cuposTotales = cuposTotales;
        this.cuposDisponibles = cuposDisponibles;
        this.estado = estado;
        this.fechaRegistro = fechaRegistro;
    }

    public Long getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Long idProyecto) {
        this.idProyecto = idProyecto;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getObjetivos() {
        return objetivos;
    }

    public void setObjetivos(String objetivos) {
        this.objetivos = objetivos;
    }

    public String getPerfilRequerido() {
        return perfilRequerido;
    }

    public void setPerfilRequerido(String perfilRequerido) {
        this.perfilRequerido = perfilRequerido;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getAsesorExterno() {
        return asesorExterno;
    }

    public void setAsesorExterno(String asesorExterno) {
        this.asesorExterno = asesorExterno;
    }

    public String getCorreoAsesorExterno() {
        return correoAsesorExterno;
    }

    public void setCorreoAsesorExterno(String correoAsesorExterno) {
        this.correoAsesorExterno = correoAsesorExterno;
    }

    public short getCuposTotales() {
        return cuposTotales;
    }

    public void setCuposTotales(short cuposTotales) {
        this.cuposTotales = cuposTotales;
    }

    public short getCuposDisponibles() {
        return cuposDisponibles;
    }

    public void setCuposDisponibles(short cuposDisponibles) {
        this.cuposDisponibles = cuposDisponibles;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Date getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Date fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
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

    public Organizacion getIdOrganizacion() {
        return idOrganizacion;
    }

    public void setIdOrganizacion(Organizacion idOrganizacion) {
        this.idOrganizacion = idOrganizacion;
    }

    @XmlTransient
    public List<Reserva> getReservaList() {
        return reservaList;
    }

    public void setReservaList(List<Reserva> reservaList) {
        this.reservaList = reservaList;
    }

    @XmlTransient
    public List<VersionProyecto> getVersionProyectoList() {
        return versionProyectoList;
    }

    public void setVersionProyectoList(List<VersionProyecto> versionProyectoList) {
        this.versionProyectoList = versionProyectoList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idProyecto != null ? idProyecto.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Proyecto)) {
            return false;
        }
        Proyecto other = (Proyecto) object;
        if ((this.idProyecto == null && other.idProyecto != null) || (this.idProyecto != null && !this.idProyecto.equals(other.idProyecto))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.Proyecto[ idProyecto=" + idProyecto + " ]";
    }
    
}
