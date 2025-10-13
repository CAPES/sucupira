package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;

/**
 * Representa o histórico das solicitações do coordenador
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="sol_alteracao_situacao", schema="ppg_gestao")
public class HistoricoSolicitacao implements PersistDBLog{


	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_sol_alteracao_situacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_SOL_ALTERACAO_SITUACAO")
	private long id;
	
	/** Representa a solicitação do coordenador */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_solicitacao")
	private SolicitacaoCoordenador solicitacao;
	
	/** Representa o status de alteração da solicitação */
	@Column(name="ST_SOLICITACAO_ALTERACAO")
	private int status;
	
	/** Representa a data de cadastro da solicitação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_situacao")
	private Date dataCadastro;

	/** Papel do usuário Logado que realizou o registro no histórico */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_papel_pessoa")
	private PapelPessoa papelPessoa;
	
	/** Representa a observação em relação a solicitação */
	@Lob
	@Column(name="ds_observacao",columnDefinition="CLOB")
	private String observacao;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa o status da solicitação */
	@Transient
	private StatusSolicitacao statusSolicitacao;
	
	/** Transient que representa a pessoa física */
	@Transient
	private PessoaFisica pessoa;

	public HistoricoSolicitacao() {
	}
	
	public HistoricoSolicitacao(Long id) {
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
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
		HistoricoSolicitacao other = (HistoricoSolicitacao) obj;
		if (id != other.id)
			return false;
		return true;
	}
	
	public SolicitacaoCoordenador getSolicitacao() {
		return solicitacao;
	}

	public void setSolicitacao(SolicitacaoCoordenador solicitacao) {
		this.solicitacao = solicitacao;
	}

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
		statusSolicitacao = new StatusSolicitacao(status);
	}
	
	public String getDescricaoStatus(){
		return StatusSolicitacao.getDescricao(status);
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
	}

	public StatusSolicitacao getStatusSolicitacao() {
		return statusSolicitacao;
	}

	public void setStatusSolicitacao(StatusSolicitacao statusSolicitacao) {
		this.statusSolicitacao = statusSolicitacao;
	}

	public String getObservacao() {
		return observacao;
	}

	public void setObservacao(String observacao) {
		this.observacao = observacao;
	}

	public PessoaFisica getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFisica pessoa) {
		this.pessoa = pessoa;
	}
	
	public String getNomePessoa() {
		return getPapelPessoa().getPessoa().getNmPessoa();
	}
	
	public String getNomeFuncao() {
		if(getPapelPessoa().getTipoPapel().isCoordenadorPrograma() || getPapelPessoa().getTipoPapel().isProReitor() || 
				getPapelPessoa().getTipoPapel().isCoordenadorArea())
			return getPapelPessoa().getTipoPapel().getDescricao();
		else if( getPapelPessoa().getTipoPapel().getId() == TipoPapelPessoa.CONSULTOR || getPapelPessoa().getTipoPapel().getId() == TipoPapelPessoa.REPRESENTANTE_AREA)
			return "Coordenador de Área";
		return "Gestor de Avaliação";
	}

	public PapelPessoa getPapelPessoa() {
		return papelPessoa;
	}

	public void setPapelPessoa(PapelPessoa papelPessoa) {
		this.papelPessoa = papelPessoa;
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
	
	public String getNomePessoaFuncao(){
		String retorno = "";
		
		if (!getNomePessoa().trim().isEmpty())
			retorno += getNomePessoa();
		if (!getNomeFuncao().trim().isEmpty()){
			if (retorno.isEmpty())
				return getNomeFuncao();
			else
				retorno += " ("+getNomeFuncao()+")";
		}
		
		return retorno;
	}
}
