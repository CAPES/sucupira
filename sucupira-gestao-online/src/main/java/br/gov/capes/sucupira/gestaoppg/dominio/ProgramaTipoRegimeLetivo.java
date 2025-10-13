package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Tabela responsável por guardar os histórico de todos os regimes letivos de um programa
 * @author Jusabe Samuel
 */
@Entity
@Table(name="PROGRAMA_TIPO_REGIME_LETIVO",schema="ppg_gestao")
public class ProgramaTipoRegimeLetivo implements PersistDBLog, Comparable<ProgramaTipoRegimeLetivo> {

	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.SQ_PROGRAMA_TIPO_REGIME_LETIVO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_PROGRAMA_TIPO_REGIME_LETIVO")
	private long id;
	
	/** Programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_PROGRAMA")
	private Programa programa;
	
	/** Tipo de Regime Letivo do Programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_TIPO_REGIME_LETIVO")
	private TipoRegimeLetivo tipoRegimeLetivo;
	
	/** Ano de início que o regime letivo passou a vigorar */
	@Column(name="ano_inicio")
	private int anoInicio;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	//17/11/21 Novos campos
	@Transient
	private Date dhMigracao;
	@Transient
	private long tipoMigracao;
	@Transient
	private long idMigracaoPrograma;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public TipoRegimeLetivo getTipoRegimeLetivo() {
		return tipoRegimeLetivo;
	}

	public void setTipoRegimeLetivo(TipoRegimeLetivo tipoRegimeLetivo) {
		this.tipoRegimeLetivo = tipoRegimeLetivo;
	}

	public int getAnoInicio() {
		return anoInicio;
	}

	public void setAnoInicio(int anoInicio) {
		this.anoInicio = anoInicio;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Date getDhMigracao() {
		return dhMigracao;
	}

	public void setDhMigracao(Date dhMigracao) {
		this.dhMigracao = dhMigracao;
	}

	public long getTipoMigracao() {
		return tipoMigracao;
	}

	public void setTipoMigracao(long tipoMigracao) {
		this.tipoMigracao = tipoMigracao;
	}

	public long getIdMigracaoPrograma() {
		return idMigracaoPrograma;
	}

	public void setIdMigracaoPrograma(long idMigracaoPrograma) {
		this.idMigracaoPrograma = idMigracaoPrograma;
	}

	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof ProgramaTipoRegimeLetivo)
			return ((ProgramaTipoRegimeLetivo)obj).getId() == id;
		
		return false;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}

	@Override
	public int compareTo(ProgramaTipoRegimeLetivo o) {
		return Integer.compare(this.getAnoInicio(), o.getAnoInicio());
	}
	
}
