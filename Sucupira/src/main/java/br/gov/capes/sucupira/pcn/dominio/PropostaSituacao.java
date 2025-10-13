package br.gov.capes.sucupira.pcn.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.PessoaFisica;

/**
 * Representa a situação da proposta de programa/curso
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_situacao", schema="ppg_pcn")
public class PropostaSituacao implements PersistDBLog{
	
	/** Identificador da entidade*/
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_situacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_situacao")
	private long id;
	
	/** Representa a proposta de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma proposta;
	
	/** Indica o tipo de situação da proposta */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_tp_situacao")
	private TipoSituacaoProposta tipo;
	
	/** Representa a pessoa física */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_pessoa_fisica")
	private PessoaFisica pessoa;
	
	/** Representa a descrição sobre a situação da proposta */
	@Lob
	@Column(name="ds_prop_situacao",columnDefinition = "clob")
	private String descricao;
	
	/** Representa a data de cadastro da proposta */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_cadastro")
	private Date dataCadastro;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	public PropostaSituacao() {
		proposta = new PropostaPrograma();
		tipo = new TipoSituacaoProposta();
	}
	
	public PropostaSituacao(long id) {
		this();
		this.id = id;
	}
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		proposta = new PropostaPrograma();
		tipo = new TipoSituacaoProposta();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaPrograma getProposta() {
		return proposta;
	}

	public void setProposta(PropostaPrograma proposta) {
		this.proposta = proposta;
	}

	public TipoSituacaoProposta getTipo() {
		return tipo;
	}

	public void setTipo(TipoSituacaoProposta tipo) {
		this.tipo = tipo;
	}

	public PessoaFisica getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFisica pessoa) {
		this.pessoa = pessoa;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}
	
	/**
	 * Método que verifica se o último status da proposta foi devido a sua inclusão 
	 * em uma clientela
	 * 
	 * @return
	 */
	public boolean isInclusoClientelaTriagemAtualmente(){
		return descricao.equalsIgnoreCase("Inclusão em Clientela de Triagem.");
	}

	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof PropostaSituacao){
			if(this.getId() != 0)
				return ((PropostaSituacao)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
}
