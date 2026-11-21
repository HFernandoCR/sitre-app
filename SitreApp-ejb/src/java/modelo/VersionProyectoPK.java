/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.validation.constraints.NotNull;

/**
 *
 * @author Equipo SITRE
 */
@Embeddable
public class VersionProyectoPK implements Serializable {

    @Basic(optional = false)
    @NotNull
    @Column(name = "id_proyecto")
    private long idProyecto;
    @Basic(optional = false)
    @NotNull
    @Column(name = "numero_version")
    private short numeroVersion;

    public VersionProyectoPK() {
    }

    public VersionProyectoPK(long idProyecto, short numeroVersion) {
        this.idProyecto = idProyecto;
        this.numeroVersion = numeroVersion;
    }

    public long getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(long idProyecto) {
        this.idProyecto = idProyecto;
    }

    public short getNumeroVersion() {
        return numeroVersion;
    }

    public void setNumeroVersion(short numeroVersion) {
        this.numeroVersion = numeroVersion;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (int) idProyecto;
        hash += (int) numeroVersion;
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof VersionProyectoPK)) {
            return false;
        }
        VersionProyectoPK other = (VersionProyectoPK) object;
        if (this.idProyecto != other.idProyecto) {
            return false;
        }
        if (this.numeroVersion != other.numeroVersion) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.VersionProyectoPK[ idProyecto=" + idProyecto + ", numeroVersion=" + numeroVersion + " ]";
    }
    
}
