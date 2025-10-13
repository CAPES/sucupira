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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.SituacaoProgramaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.TipoSituacaoAdapter;
import br.gov.capes.corporativo.dominio.Pessoa;

/**
 * Entidade que representa a situação do programa
 * 
 * @author Igor Linnik
 *
 */
@Entity
@Table(name="PROGRAMA_SITUACAO",schema="PPG_GESTAO")
public class SituacaoPrograma implements SituacaoProgramaAdapter {
	
	/** Identificador da entidade */		
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.SQ_PROGRAMA_SITUACAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_PROGRAMA_SITUACAO")
	private long id;
	
	/** Representa um programa de pós-graduação */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_PROGRAMA")
	private Programa programa;
	
	/** Representa as informações do tipo de situação */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_TP_SITUACAO_PROGRAMA")
	private TipoSituacao tipoSituacao;
		
	/** Representa a data de cadastro da situação do programa */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_CADASTRO")
	private Date dataCadastro;
	
	/** Indica a data de alteração de situação do programa */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DT_SITUACAO_PROGRAMA")
	private Date dataAlteracaoSituacao;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Transient que relaciona a entidade Pessoa a entidade SituacaoPrograma */
	@Transient
	private Pessoa pessoa;
	
	@Transient 
	private SituacaoPrograma situacoes;

	@Transient
	private Date dataDesativacao;

	@Transient
	private Date dataHomologaDesativacaoCapes;


	@Override
	public long getId() {
		return this.id;
	}

	@Override
	public void setId(long id) {
		this.id = id;		
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(ProgramaAdapter programa) {
		this.programa = (Programa) programa;
	}

	public TipoSituacao getTipoSituacao() {
		return tipoSituacao;
	}

	public void setTipoSituacao(TipoSituacaoAdapter tipoSituacao) {
		this.tipoSituacao = (TipoSituacao) tipoSituacao;
	}
	
	public void setTipoSituacao(TipoSituacao tipoSituacao) {
		this.tipoSituacao = tipoSituacao;
	}


	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
	}
	
	public Pessoa getPessoa() {
		return pessoa;
	}

	public void setPessoa(Pessoa pessoa) {
		this.pessoa = pessoa;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		SituacaoPrograma other = (SituacaoPrograma) obj;
		if (id != other.id)
			return false;
		return true;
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

	public Date getDataAlteracaoSituacao() {
		return dataAlteracaoSituacao;
	}

	public void setDataAlteracaoSituacao(Date dataAlteracaoSituacao) {
		this.dataAlteracaoSituacao = dataAlteracaoSituacao;
	}

	public SituacaoPrograma getSituacoes() {
		return situacoes;
	}

	public void setSituacoes(SituacaoPrograma situacoes) {
		this.situacoes = situacoes;
	}

	public Date getDataDesativacao() {
		return dataDesativacao;
	}

	public void setDataDesativacao(Date dataDesativacao) {
		this.dataDesativacao = dataDesativacao;
	}

	public Date getDataHomologaDesativacaoCapes() {
		return dataHomologaDesativacaoCapes;
	}

	public void setDataHomologaDesativacaoCapes(Date dataHomologaDesativacaoCapes) {
		this.dataHomologaDesativacaoCapes = dataHomologaDesativacaoCapes;
	}
}
