/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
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
@Table(name = "periodo_residencia")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "PeriodoResidencia.findAll", query = "SELECT p FROM PeriodoResidencia p"),
    @NamedQuery(name = "PeriodoResidencia.findByIdPeriodo", query = "SELECT p FROM PeriodoResidencia p WHERE p.idPeriodo = :idPeriodo"),
    @NamedQuery(name = "PeriodoResidencia.findByCicloEscolar", query = "SELECT p FROM PeriodoResidencia p WHERE p.cicloEscolar = :cicloEscolar"),
    @NamedQuery(name = "PeriodoResidencia.findByFechaInicioOficial", query = "SELECT p FROM PeriodoResidencia p WHERE p.fechaInicioOficial = :fechaInicioOficial"),
    @NamedQuery(name = "PeriodoResidencia.findByFechaFinOficial", query = "SELECT p FROM PeriodoResidencia p WHERE p.fechaFinOficial = :fechaFinOficial"),
    @NamedQuery(name = "PeriodoResidencia.findByDuracionMinimaMeses", query = "SELECT p FROM PeriodoResidencia p WHERE p.duracionMinimaMeses = :duracionMinimaMeses"),
    @NamedQuery(name = "PeriodoResidencia.findByDuracionMaximaMeses", query = "SELECT p FROM PeriodoResidencia p WHERE p.duracionMaximaMeses = :duracionMaximaMeses"),
    @NamedQuery(name = "PeriodoResidencia.findByPorcentajeCreditosMinimo", query = "SELECT p FROM PeriodoResidencia p WHERE p.porcentajeCreditosMinimo = :porcentajeCreditosMinimo"),
    @NamedQuery(name = "PeriodoResidencia.findByVigente", query = "SELECT p FROM PeriodoResidencia p WHERE p.vigente = :vigente")})
public class PeriodoResidencia implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_periodo")
    private Long idPeriodo;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 30)
    @Column(name = "ciclo_escolar")
    private String cicloEscolar;
    @Basic(optional = false)
    @NotNull
    @Column(name = "fecha_inicio_oficial")
    @Temporal(TemporalType.DATE)
    private Date fechaInicioOficial;
    @Basic(optional = false)
    @NotNull
    @Column(name = "fecha_fin_oficial")
    @Temporal(TemporalType.DATE)
    private Date fechaFinOficial;
    @Basic(optional = false)
    @NotNull
    @Column(name = "duracion_minima_meses")
    private short duracionMinimaMeses;
    @Basic(optional = false)
    @NotNull
    @Column(name = "duracion_maxima_meses")
    private short duracionMaximaMeses;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Basic(optional = false)
    @NotNull
    @Column(name = "porcentaje_creditos_minimo")
    private BigDecimal porcentajeCreditosMinimo;
    @Basic(optional = false)
    @NotNull
    @Column(name = "vigente")
    private boolean vigente;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idPeriodo")
    private List<AsignacionDocente> asignacionDocenteList;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idPeriodo")
    private List<Reserva> reservaList;

    public PeriodoResidencia() {
    }

    public PeriodoResidencia(Long idPeriodo) {
        this.idPeriodo = idPeriodo;
    }

    public PeriodoResidencia(Long idPeriodo, String cicloEscolar, Date fechaInicioOficial, Date fechaFinOficial, short duracionMinimaMeses, short duracionMaximaMeses, BigDecimal porcentajeCreditosMinimo, boolean vigente) {
        this.idPeriodo = idPeriodo;
        this.cicloEscolar = cicloEscolar;
        this.fechaInicioOficial = fechaInicioOficial;
        this.fechaFinOficial = fechaFinOficial;
        this.duracionMinimaMeses = duracionMinimaMeses;
        this.duracionMaximaMeses = duracionMaximaMeses;
        this.porcentajeCreditosMinimo = porcentajeCreditosMinimo;
        this.vigente = vigente;
    }

    public Long getIdPeriodo() {
        return idPeriodo;
    }

    public void setIdPeriodo(Long idPeriodo) {
        this.idPeriodo = idPeriodo;
    }

    public String getCicloEscolar() {
        return cicloEscolar;
    }

    public void setCicloEscolar(String cicloEscolar) {
        this.cicloEscolar = cicloEscolar;
    }

    public Date getFechaInicioOficial() {
        return fechaInicioOficial;
    }

    public void setFechaInicioOficial(Date fechaInicioOficial) {
        this.fechaInicioOficial = fechaInicioOficial;
    }

    public Date getFechaFinOficial() {
        return fechaFinOficial;
    }

    public void setFechaFinOficial(Date fechaFinOficial) {
        this.fechaFinOficial = fechaFinOficial;
    }

    public short getDuracionMinimaMeses() {
        return duracionMinimaMeses;
    }

    public void setDuracionMinimaMeses(short duracionMinimaMeses) {
        this.duracionMinimaMeses = duracionMinimaMeses;
    }

    public short getDuracionMaximaMeses() {
        return duracionMaximaMeses;
    }

    public void setDuracionMaximaMeses(short duracionMaximaMeses) {
        this.duracionMaximaMeses = duracionMaximaMeses;
    }

    public BigDecimal getPorcentajeCreditosMinimo() {
        return porcentajeCreditosMinimo;
    }

    public void setPorcentajeCreditosMinimo(BigDecimal porcentajeCreditosMinimo) {
        this.porcentajeCreditosMinimo = porcentajeCreditosMinimo;
    }

    public boolean getVigente() {
        return vigente;
    }

    public void setVigente(boolean vigente) {
        this.vigente = vigente;
    }

    @XmlTransient
    public List<AsignacionDocente> getAsignacionDocenteList() {
        return asignacionDocenteList;
    }

    public void setAsignacionDocenteList(List<AsignacionDocente> asignacionDocenteList) {
        this.asignacionDocenteList = asignacionDocenteList;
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
        hash += (idPeriodo != null ? idPeriodo.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof PeriodoResidencia)) {
            return false;
        }
        PeriodoResidencia other = (PeriodoResidencia) object;
        if ((this.idPeriodo == null && other.idPeriodo != null) || (this.idPeriodo != null && !this.idPeriodo.equals(other.idPeriodo))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.PeriodoResidencia[ idPeriodo=" + idPeriodo + " ]";
    }
    
}
