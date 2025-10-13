package br.gov.capes.sucupira.avaliacao.dominio;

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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

@Entity
@Table(name="AVALIACAO_PROGRAMA", schema="PPG_AVALIACAO")
public class AvaliacaoPrograma implements PersistDBLog {

	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_avaliacao.SQ_AVALIACAO_PROGRAMA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_AVALIACAO_PROGRAMA")
	private long id;
	
	/** Representa um programa de pós-graduacao */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_PROGRAMA")
	private Programa programa;
	
	/** Representa a situação do programa na avaliação */
	@ManyToOne
	@Fetch(FetchMode.JOIN) 
	@JoinColumn(name="ID_SITUACAO_AVALIACAO_PROGRAMA")
	private SituacaoAvaliacaoPrograma situacao;
	
	/** Representa o periodo que o programa está ou foi avaliado */
	@ManyToOne
	@Fetch(FetchMode.JOIN) 
	@JoinColumn(name="ID_PERIODO_AVALIACAO")
	private PeriodoAvaliacao periodoAvaliacao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;
	
	@Column(name="IN_ATIVO_AVALIACAO")
	private boolean programaAtivoAvaliacao;
	
	@Transient
	private SituacaoAvaliacaoPrograma situacaoAnterior;
	
	public AvaliacaoPrograma() {
		programaAtivoAvaliacao = true;
	}
	
	public AvaliacaoPrograma(Long id) {
		this.id = id;
	}
		
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public SituacaoAvaliacaoPrograma getSituacao() {
		return situacao;
	}

	public void setSituacao(SituacaoAvaliacaoPrograma situacao) {
		this.situacao = situacao;
	}

	public PeriodoAvaliacao getPeriodoAvaliacao() {
		return periodoAvaliacao;
	}

	public void setPeriodoAvaliacao(PeriodoAvaliacao periodoAvaliacao) {
		this.periodoAvaliacao = periodoAvaliacao;
	}

	@Override
	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	@Override
	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}
	
	public SituacaoAvaliacaoPrograma getSituacaoAnterior() {
		return situacaoAnterior;
	}

	public void setSituacaoAnterior(SituacaoAvaliacaoPrograma situacaoAnterior) {
		this.situacaoAnterior = situacaoAnterior;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if (obj == null)
			return false;
		
		if (obj instanceof AvaliacaoPrograma)
			if(this.getId() != 0)
				return ((AvaliacaoPrograma) obj).getId() == this.id;
		
		return false;
	}

	public boolean isProgramaAtivoAvaliacao() {
		return programaAtivoAvaliacao;
	}

	public void setProgramaAtivoAvaliacao(boolean programaAtivoAvaliacao) {
		this.programaAtivoAvaliacao = programaAtivoAvaliacao;
	}
}
