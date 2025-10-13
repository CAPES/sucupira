package br.gov.capes.sucupira.pcn.dominio;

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

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProReitorAdapter;
import br.gov.capes.comum.ppg_pcn.adapter.dominio.PropostaInstituicaoEnsinoAdapter;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;

/**
 * Representa a instituição vinculada a proposta de programa/curso
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_programa_ies", schema="ppg_pcn")
public class PropostaInstituicaoEnsino implements PropostaInstituicaoEnsinoAdapter, ICloneable<PropostaInstituicaoEnsino> {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_programa_ies", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_programa_ies")
	private long id;
	
	/** Representa proposta de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma proposta;
	
	/** Representa a Intituição de Enisno */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_instituicao_ensino")
	private InstituicaoEnsino instituicao;
	
	/**  Representa o correio eletrônico associado a Intituição de Enisno */
	@Transient
	private CorreioEletronico email;
	
	/** Transient que representa o endereço eletrônico */
	@Transient
	private EnderecoURL url;
	
	/** Transient que representa o endereço físico */
	@Transient
	private EnderecoFisico endereco;
	
	/** Indica a Instituição de Ensino principal */
	@Column(name="in_ies_principal")
	private boolean principal;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient que representa os telefones de uma determinada Instituição
	 * de Ensino */
	@Transient
	private PropostaIesTelefone telefoneIes;
	
	/** Transient que represent o fax de uma determinada Instituição de Ensino */
	@Transient
	private PropostaIesTelefone faxIes;
	
	/** Transient que representa um pró-reitor */
	@Transient
	private ProReitor proReitor;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		proposta = new PropostaPrograma();
		instituicao = new InstituicaoEnsino();
		email = new CorreioEletronico();
		url = new EnderecoURL();
		endereco = new EnderecoFisico();
		telefoneIes = new PropostaIesTelefone();
		faxIes = new PropostaIesTelefone();
		proReitor = new ProReitor();
	}

	public PropostaInstituicaoEnsino clone(){
		PropostaInstituicaoEnsino propInstituicao = CloneUtil.clone(this);
		
		propInstituicao.instituicao = CloneUtil.clone(this.instituicao);
		propInstituicao.proposta = CloneUtil.cloneCloneable(this.proposta);
		
		return propInstituicao;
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

	public InstituicaoEnsino getInstituicao() {
		return instituicao;
	}

	public void setInstituicao(InstituicaoEnsino instituicao) {
		this.instituicao = instituicao;
	}

	public CorreioEletronico getEmail() {
		return email;
	}

	public void setEmail(CorreioEletronico email) {
		this.email = email;
	}

	public EnderecoURL getUrl() {
		return url;
	}

	public void setUrl(EnderecoURL url) {
		this.url = url;
	}

	public EnderecoFisico getEndereco() {
		return endereco;
	}

	public void setEndereco(EnderecoFisico endereco) {
		this.endereco = endereco;
	}

	public boolean isPrincipal() {
		return principal;
	}

	public void setPrincipal(boolean principal) {
		this.principal = principal;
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

	public PropostaIesTelefone getTelefoneIes() {
		return telefoneIes;
	}

	public void setTelefoneIes(PropostaIesTelefone telefoneIes) {
		this.telefoneIes = telefoneIes;
	}

	public PropostaIesTelefone getFaxIes() {
		return faxIes;
	}

	public void setFaxIes(PropostaIesTelefone faxIes) {
		this.faxIes = faxIes;
	}

	public ProReitor getProReitor() {
		return proReitor;
	}

	public void setProReitor(ProReitorAdapter proReitor) {
		this.proReitor = (ProReitor) proReitor;
	}
	
	public Telefone getTelefone() {
		return telefoneIes.getTelefone();
	}
	
}