/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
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
@Table(name = "version_proyecto")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "VersionProyecto.findAll", query = "SELECT v FROM VersionProyecto v"),
    @NamedQuery(name = "VersionProyecto.findByIdProyecto", query = "SELECT v FROM VersionProyecto v WHERE v.versionProyectoPK.idProyecto = :idProyecto"),
    @NamedQuery(name = "VersionProyecto.findByNumeroVersion", query = "SELECT v FROM VersionProyecto v WHERE v.versionProyectoPK.numeroVersion = :numeroVersion"),
    @NamedQuery(name = "VersionProyecto.findByTitulo", query = "SELECT v FROM VersionProyecto v WHERE v.titulo = :titulo"),
    @NamedQuery(name = "VersionProyecto.findByAlcance", query = "SELECT v FROM VersionProyecto v WHERE v.alcance = :alcance"),
    @NamedQuery(name = "VersionProyecto.findByFechaCambio", query = "SELECT v FROM VersionProyecto v WHERE v.fechaCambio = :fechaCambio")})
public class VersionProyecto implements Serializable {

    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected VersionProyectoPK versionProyectoPK;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 250)
    @Column(name = "titulo")
    private String titulo;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 2147483647)
    @Column(name = "alcance")
    private String alcance;
    @Basic(optional = false)
    @NotNull
    @Column(name = "fecha_cambio")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCambio;
    @JoinColumn(name = "id_proyecto", referencedColumnName = "id_proyecto", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private Proyecto proyecto;

    public VersionProyecto() {
    }

    public VersionProyecto(VersionProyectoPK versionProyectoPK) {
        this.versionProyectoPK = versionProyectoPK;
    }

    public VersionProyecto(VersionProyectoPK versionProyectoPK, String titulo, String alcance, Date fechaCambio) {
        this.versionProyectoPK = versionProyectoPK;
        this.titulo = titulo;
        this.alcance = alcance;
        this.fechaCambio = fechaCambio;
    }

    public VersionProyecto(long idProyecto, short numeroVersion) {
        this.versionProyectoPK = new VersionProyectoPK(idProyecto, numeroVersion);
    }

    public VersionProyectoPK getVersionProyectoPK() {
        return versionProyectoPK;
    }

    public void setVersionProyectoPK(VersionProyectoPK versionProyectoPK) {
        this.versionProyectoPK = versionProyectoPK;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAlcance() {
        return alcance;
    }

    public void setAlcance(String alcance) {
        this.alcance = alcance;
    }

    public Date getFechaCambio() {
        return fechaCambio;
    }

    public void setFechaCambio(Date fechaCambio) {
        this.fechaCambio = fechaCambio;
    }

    public Proyecto getProyecto() {
        return proyecto;
    }

    public void setProyecto(Proyecto proyecto) {
        this.proyecto = proyecto;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (versionProyectoPK != null ? versionProyectoPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof VersionProyecto)) {
            return false;
        }
        VersionProyecto other = (VersionProyecto) object;
        if ((this.versionProyectoPK == null && other.versionProyectoPK != null) || (this.versionProyectoPK != null && !this.versionProyectoPK.equals(other.versionProyectoPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.VersionProyecto[ versionProyectoPK=" + versionProyectoPK + " ]";
    }
    
}
