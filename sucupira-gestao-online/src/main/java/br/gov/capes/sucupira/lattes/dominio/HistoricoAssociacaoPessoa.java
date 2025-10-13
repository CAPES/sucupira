package br.gov.capes.sucupira.lattes.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.Pessoa;

/**
 * 
 * Classe que guarda o histórico de operações de associação de produção
 * @author Rafael Amorim
 *
 */

@Entity
@Table(name="historico_associacao_pessoa", schema="ppg_online")
public class HistoricoAssociacaoPessoa implements PersistDBLog {

	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_HISTORICO_ASSOCIACAO_PESSOA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_historico_associacao_pessoa")
	private long id;
	
	/** Pessoa que realizou a operação */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_pessoa_operacao")
	private Pessoa pessoaOperacao;
	
	/** Representa a associação na qual o histórico se refere */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_associacao_pessoa")
	private AssociacaoPessoa associacao;
	
	/** Indica se a operação foi de associação (true) ou desassociação (false) */
	@Column(name="in_ativo")
	private boolean ativo;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Pessoa getPessoaOperacao() {
		return pessoaOperacao;
	}

	public void setPessoaOperacao(Pessoa pessoaOperacao) {
		this.pessoaOperacao = pessoaOperacao;
	}

	public AssociacaoPessoa getAssociacao() {
		return associacao;
	}

	public void setAssociacao(AssociacaoPessoa associacao) {
		this.associacao = associacao;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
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
	
	
	
}
