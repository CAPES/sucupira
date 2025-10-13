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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.PessoaFisica;

/**
 * Entidade que representa a situação de chamado
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="SITUACAO_CHAMADO",schema="ppg_gestao")
public class SituacaoChamado implements PersistDBLog {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_SITUACAO_CHAMADO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_SITUACAO_CHAMADO")
	private long id;
	
	/** Associa uma Pessoa Física a entidade SituacaoChamado*/
	@ManyToOne
	@JoinColumn(name="id_pessoa_fisica")
	private PessoaFisica pessoaFisica;
	
	/** Representa um chamado */
	@ManyToOne
	@JoinColumn(name="id_chamado_atendimento")
	private ChamadoAtendimento chamado;
	
	/** Representa a descrição de chamado */
	@Column(name="DS_SITUACAO_CHAMADO")
	private String descricao;
	
	/** Representa a data que ocorreu o chamado */
	@Column(name="DH_SITUACAO_CHAMADO")
	private Date dataSituacao;	
	
	/** As situações são descritas na classe StatusChamado */
	@Column(name="ST_SITUACAO_CHAMADO")
	private int situacao;
	
	/** Representa os documentos utilizados no chamado */
	@Column(name="id_documento")
	private Long idDocumento;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez última alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/**
	 * Verifica se o chamado está em aberto
	 * 
	 * @return
	 */
	public boolean isAberto(){
		return (this.situacao == StatusChamado.ABERTO); 
	}
	
	/**
	 * Verifica se o chamado está cancelado 
	 * 
	 * @return
	 */
	public boolean isCancelado(){
		return (this.situacao == StatusChamado.CANCELADO); 
	}

	/**
	 * Verifica se o chamado está finalizado
	 * 
	 * @return
	 */
	public boolean isFinalizado(){
		return (this.situacao == StatusChamado.FINALIZADO); 
	}
	
	/**
	 * Verifica se o chamado foi respondido
	 * 
	 * @return
	 */
	public boolean isRespondido(){
		return (this.situacao == StatusChamado.RESPONDIDO); 
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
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

	public ChamadoAtendimento getChamado() {
		return chamado;
	}

	public void setChamado(ChamadoAtendimento chamado) {
		this.chamado = chamado;
	}

	public int getSituacao() {
		return situacao;
	}

	public void setSituacao(int situacao) {
		this.situacao = situacao;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public PessoaFisica getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisica pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}

	public Date getDataSituacao() {
		return dataSituacao;
	}

	public void setDataSituacao(Date dataSituacao) {
		this.dataSituacao = dataSituacao;
	}

	public Long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(Long idDocumento) {
		this.idDocumento = idDocumento;
	}
}
