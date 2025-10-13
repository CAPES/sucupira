package br.gov.capes.corporativo.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.MappedSuperclass;
import javax.persistence.SequenceGenerator;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa o relacionamento de um programa de pós-graduação com a Instituição de Enisno.
 * 
 * @author Mário Melo
 *
 */
@MappedSuperclass
public class RelacionamentoProgramaIES implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo.sq_relacionamento_programa_ies", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_relacionamento_programa_ies")
	private long id;
	
	/** Representa o relacionamento pessoa */
	@Fetch(FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_relacionamento")
	protected RelacionamentoPessoa relacionamento;
	
	/** Representa o programa de pós-graduação */
	@Column(name="id_programa_snpg")
	private long idPrograma;
	
	/** Indica situação atual do programa com a instituição de ensino */
	@Column(name="st_situacao",columnDefinition="char")
	private String situacao;
	
	/** Indica a data de início da vigência */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "dt_inicio_vigencia")
	private Date inicioVigencia;
	
	/** Indica a data de fim da vigência */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "dt_fim_vigencia")
	private Date fimVigencia;
	
	/** Versão */
	@Column(name="nr_versao")
	private Short nrVersao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Observação */
	@Column(name="ds_observacao")
	private String observacoes;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome(){
		return relacionamento.getSubPapel().getPessoa().getNmPessoa();
	}
	
	public void setNome(String nome){
		relacionamento.getSubPapel().getPessoa().setNmPessoa(nome);
	}

	public String getSituacao() {
		return situacao;
	}

	public void setSituacao(String situacao) {
		this.situacao = situacao;
	}

	public Date getInicioVigencia() {
		return inicioVigencia;
	}

	public void setInicioVigencia(Date inicioVigencia) {
		this.inicioVigencia = inicioVigencia;
	}

	public Date getFimVigencia() {
		return fimVigencia;
	}

	public void setFimVigencia(Date fimVigencia) {
		this.fimVigencia = fimVigencia;
	}

	public Short getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(Short nrVersao) {
		this.nrVersao = nrVersao;
	}

	public RelacionamentoPessoa getRelacionamento() {
		return relacionamento;
	}

	public void setRelacionamento(RelacionamentoPessoa relacionamento) {
		this.relacionamento = relacionamento;
	}
	
	public long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public Pessoa getPessoaIes(){
		if(relacionamento != null && relacionamento.getSuperPapel() != null)
			return relacionamento.getSuperPapel().getPessoa();
		
		return null;
	}

	public String getObservacoes() {
		return observacoes;
	}

	public void setObservacoes(String observacoes) {
		this.observacoes = observacoes;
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
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof RelacionamentoProgramaIES){
			if(this.getId() != 0)
				return ((RelacionamentoProgramaIES)obj).getId() == this.getId();
		}
		return false;
	}
	
}