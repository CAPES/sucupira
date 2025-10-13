package br.gov.capes.sucupira.gestaoppg.dominio;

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
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa uma chamada de atendimento
 * 
 * @author Jusabe Samuel
 *
 */

@Entity
@Table(name="chamado_atendimento",schema="ppg_gestao")
public class ChamadoAtendimento implements PersistDBLog {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_chamado_atendimento", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_chamado_atendimento")
	private long id;

	/** Indica o assunto do antendimento */
	@Column(name="DS_CHAMADO_ATENDIMENTO")
	private String assunto;
	
	/** Indica a data da leitura do atendimento */
	@Column(name="DH_LEITURA")
	private Date dataLeitura;
	
	/** Indica o número da chamada */
	@Column(name="nr_chamado_atendimento")
	private long numero;
	
	/** Indica o ano do atendimento */
	@Column(name="an_chamado_atendimento")
	private int ano;
	
	/** Varifica o aviso de leitura */
	@Column(name="IN_AVISO_LEITURA")
	private boolean avisarLeitura;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_tipo_chamado")
	private TipoChamado tipo;
	
	/** Indica a situação atual */
	@OneToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_SITUACAO_CHAMADO_ULTIMA")
	private SituacaoChamado situacaoAtual;
	
	/** Indica uma lista de situação de chamada */
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "chamado")
	private List<SituacaoChamado>  situacoes;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Transient que representa o cabeçalho */
	@Transient
	private String cabecalho;
	
	/** Transient que representa uma mensagem */
	@Transient
	private String mensagem;
	
	/** Transient que representa um arquivo */
	@Transient
	private Arquivo arquivo;
	
	/** Transient que representa a primeira situação de chamada */
	@Transient
	private SituacaoChamado primeiraSituacao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getAssunto() {
		return assunto;
	}

	public void setAssunto(String assunto) {
		this.assunto = assunto;
	}

	public TipoChamado getTipo() {
		return tipo;
	}

	public void setTipo(TipoChamado tipo) {
		this.tipo = tipo;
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

	public boolean isAvisarLeitura() {
		return avisarLeitura;
	}

	public void setAvisarLeitura(boolean avisarLeitura) {
		this.avisarLeitura = avisarLeitura;
	}

	public String getMensagem() {
		return mensagem;
	}

	public void setMensagem(String mensagem) {
		this.mensagem = mensagem;
	}

	public SituacaoChamado getSituacaoAtual() {
		return situacaoAtual;
	}

	public void setSituacaoAtual(SituacaoChamado situacaoAtual) {
		this.situacaoAtual = situacaoAtual;
	}

	public List<SituacaoChamado> getSituacoes() {
		return situacoes;
	}

	public void setSituacoes(List<SituacaoChamado> situacoes) {
		this.situacoes = situacoes;
	}

	public long getNumero() {
		return numero;
	}

	public void setNumero(long numero) {
		this.numero = numero;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public Date getDataLeitura() {
		return dataLeitura;
	}

	public void setDataLeitura(Date dataLeitura) {
		this.dataLeitura = dataLeitura;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	public SituacaoChamado getPrimeiraSituacao() {
		return primeiraSituacao;
	}

	public void setPrimeiraSituacao(SituacaoChamado primeiraSituacao) {
		this.primeiraSituacao = primeiraSituacao;
	}

	public String getCabecalho() {
		return cabecalho;
	}

	public void setCabecalho(String cabecalho) {
		this.cabecalho = cabecalho;
	}

}
