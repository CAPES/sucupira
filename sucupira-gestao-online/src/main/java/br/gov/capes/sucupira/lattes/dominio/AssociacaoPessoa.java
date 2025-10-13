package br.gov.capes.sucupira.lattes.dominio;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * 
 * Classe que armazena as associações realizadas de uma produção do Lattes com uma produção da base do Sucupira
 * @author Rafael Amorim
 *
 */
@Entity
@Table(name="associacao_pessoa", schema="ppg_online")
public class AssociacaoPessoa implements PersistDBLog {
	
	/** Indica que o dicionário é do tipo NOME */
	public final static int DICIONARIO_NOME = 1;
	
	/** Indica que o dicionário é do tipo ABREVIATURA */
	public final static int DICIONARIO_ABREVIATURA = 2;
	
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_ASSOCIACAO_PESSOA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_associacao_pessoa")
	private long id;
	
	/** Pessoa Associada */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_pessoa")
	private Pessoa pessoa;
	
	/** Representa o histórico atual da associação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_historico_atual")
	private HistoricoAssociacaoPessoa historicoAtual;
	
	/** Nome ou abreviatura da pessoa que veio do Lattes */
	@Column(name="nm_abreviatura_lattes")
	private String nomeAbreviatura;
	
	/** Tipo de dicionário utilizado (nome ou abreviatura) */
	@Column(name="tp_dicionario")
	private int tipoDicionario;
	
	/** Número do CNPQ que veio do Lattes */
	@Column(name="nr_cnpq_lattes")
	private Long numCNPQ;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_relacionamento")
	private RelacionamentoPessoa relacionamento;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@OneToMany(mappedBy = "associacao", fetch = FetchType.LAZY) 
	@OrderBy("dhUltimaAlteracao DESC")
	List<HistoricoAssociacaoPessoa> historico;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Pessoa getPessoa() {
		return pessoa;
	}

	public void setPessoa(Pessoa pessoa) {
		this.pessoa = pessoa;
	}

	public HistoricoAssociacaoPessoa getHistoricoAtual() {
		return historicoAtual;
	}

	public void setHistoricoAtual(HistoricoAssociacaoPessoa historicoAtual) {
		this.historicoAtual = historicoAtual;
	}

	public String getNomeAbreviatura() {
		return nomeAbreviatura;
	}

	public void setNomeAbreviatura(String nomeAbreviatura) {
		this.nomeAbreviatura = nomeAbreviatura;
	}

	public Long getNumCNPQ() {
		return numCNPQ;
	}

	public void setNumCNPQ(Long numCNPQ) {
		this.numCNPQ = numCNPQ;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public RelacionamentoPessoa getRelacionamento() {
		return relacionamento;
	}

	public void setRelacionamento(RelacionamentoPessoa relacionamento) {
		this.relacionamento = relacionamento;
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

	public int getTipoDicionario() {
		return tipoDicionario;
	}

	public void setTipoDicionario(int tipoDicionario) {
		this.tipoDicionario = tipoDicionario;
	}
	
	public List<HistoricoAssociacaoPessoa> getHistorico() {
		return historico;
	}

	public void setHistorico(List<HistoricoAssociacaoPessoa> historico) {
		this.historico = historico;
	}
	
}