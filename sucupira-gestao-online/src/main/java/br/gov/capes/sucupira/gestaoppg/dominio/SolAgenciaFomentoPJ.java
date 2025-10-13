package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.corporativo.dominio.CNAEClasse;
import br.gov.capes.corporativo.dominio.CNAESubClasse;
import br.gov.capes.corporativo.dominio.NaturezaJuridica;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoStatusJuridico;

/**
 * 
 * Entidade que armazena dados relacionados a pessoa jurídica de uma solicitação de financiador.
 * 
 * @author Rafael Amorim
 *
 */
@Entity
@Table(name="sol_agencia_fomento_pj",schema="ppg_gestao")
@PrimaryKeyJoinColumn(name="id_sol_agencia_fomento_pj")
@DiscriminatorValue(SolicitacaoFinanciador.TIPO_JURIDICA)
public class SolAgenciaFomentoPJ extends SolicitacaoFinanciador {

	@ManyToOne
	@JoinColumn(name="id_tp_identificador_registrado")
	private TipoIdentificadorRegistrado tipoIdentificadorRegistrado;
	
	@Column( name="ds_identificador_registrado" )
	private String dsIdentificadorRegistrado;
	
	@Column( name="nm_pessoa" )
	private String nomePessoa;
	
	@Column( name="nm_fantasia" )
	private String nomeFantasia;
	
	@ManyToOne
	@JoinColumn(name="id_pais")
	private Pais pais;
	
	@Column( name="ds_endereco_eletronico" )
	private String dsEnderecoEletronico;
	
	@Column( name="cs_status_juridico" )
	private char statusJuridico;
	
	@ManyToOne
	@JoinColumn( name="id_natureza_juridica" )
	private NaturezaJuridica naturezaJuridica;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String usuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date ultimaAlteracao;
	
	@Transient
	private CNAEClasse cnaeClasse;
	
	@Transient
	private CNAESubClasse cnaeSubClasse;
	
	public SolAgenciaFomentoPJ() {
		pais = new Pais();
		naturezaJuridica = new NaturezaJuridica();
	}

	public TipoIdentificadorRegistrado getTipoIdentificadorRegistrado() {
		return tipoIdentificadorRegistrado;
	}

	public void setTipoIdentificadorRegistrado(TipoIdentificadorRegistrado tipoIdentificadorRegistrado) {
		this.tipoIdentificadorRegistrado = tipoIdentificadorRegistrado;
	}

	public String getDsIdentificadorRegistrado() {
		return dsIdentificadorRegistrado;
	}

	public void setDsIdentificadorRegistrado(String dsIdentificadorRegistrado) {
		this.dsIdentificadorRegistrado = dsIdentificadorRegistrado;
	}

	public String getNomePessoa() {
		return nomePessoa;
	}

	public void setNomePessoa(String nomePessoa) {
		this.nomePessoa = nomePessoa;
	}

	public String getNomeFantasia() {
		return nomeFantasia;
	}

	public void setNomeFantasia(String nomeFantasia) {
		this.nomeFantasia = nomeFantasia;
	}

	public Pais getPais() {
		return pais;
	}

	public void setPais(Pais pais) {
		this.pais = pais;
	}

	public String getDsEnderecoEletronico() {
		return dsEnderecoEletronico;
	}

	public void setDsEnderecoEletronico(String dsEnderecoEletronico) {
		this.dsEnderecoEletronico = dsEnderecoEletronico;
	}

	public char getStatusJuridico() {
		return statusJuridico;
	}

	public void setStatusJuridico(char statusJuridico) {
		this.statusJuridico = statusJuridico;
	}
	
	public NaturezaJuridica getNaturezaJuridica() {
		return naturezaJuridica;
	}

	public void setNaturezaJuridica(NaturezaJuridica naturezaJuridica) {
		this.naturezaJuridica = naturezaJuridica;
	}

	public CNAEClasse getCnaeClasse() {
		return cnaeClasse;
	}

	public void setCnaeClasse(CNAEClasse cnaeClasse) {
		this.cnaeClasse = cnaeClasse;
	}

	public CNAESubClasse getCnaeSubClasse() {
		return cnaeSubClasse;
	}

	public void setCnaeSubClasse(CNAESubClasse cnaeSubClasse) {
		this.cnaeSubClasse = cnaeSubClasse;
	}
	
	public String getUsuarioUltimaAlteracao() {
		return usuarioUltimaAlteracao;
	}

	public void setUsuarioUltimaAlteracao(String usuarioUltimaAlteracao) {
		this.usuarioUltimaAlteracao = usuarioUltimaAlteracao;
	}

	public Date getUltimaAlteracao() {
		return ultimaAlteracao;
	}

	public void setUltimaAlteracao(Date ultimaAlteracao) {
		this.ultimaAlteracao = ultimaAlteracao;
	}

	public boolean isEstrangeiro() {
		
		return !pais.isPaisBrasil();
	}
	
	public String getDenominacaoCsStatusJuridico(){
		return TipoStatusJuridico.getDenominacaoById(statusJuridico);
	}
	
}
