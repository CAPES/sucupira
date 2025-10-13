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

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;

/**
 * 
 * Entidade que armazena dados relacionados a pessoa física de uma solicitação de financiador.
 * 
 * @author Rafael Amorim
 *
 */
@Entity
@Table(name="sol_agencia_fomento_pf",schema="ppg_gestao")
@PrimaryKeyJoinColumn(name="id_sol_agencia_fomento_pf")
@DiscriminatorValue(SolicitacaoFinanciador.TIPO_FISICA)
public class SolAgenciaFomentoPF extends SolicitacaoFinanciador {
	
	@ManyToOne
	@JoinColumn(name="id_tp_identificador_registrado")
	private TipoIdentificadorRegistrado tipoIdentificadorRegistrado;
	
	@Column( name="ds_identificador_registrado" )
	private String dsIdentificadorRegistrado;
	
	@Column( name="nm_pessoa" )
	private String nomePessoa;
	
	@Column( name="dt_nascimento" )
	private Date dataNascimento;
	
	@Column( name="tp_genero" )
	private String genero;
	
	@ManyToOne
	@JoinColumn(name="id_pais")
	private Pais pais;
	
	@Column( name="ds_correio_eletronico" )
	private String email;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String usuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date ultimaAlteracao;
	
	public SolAgenciaFomentoPF() {
		pais = new Pais();
		email = "";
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

	public Date getDataNascimento() {
		return dataNascimento;
	}

	public void setDataNascimento(Date dataNascimento) {
		this.dataNascimento = dataNascimento;
	}
	
	public String getGenero() {
		return genero;
	}

	public void setGenero(String genero) {
		this.genero = genero;
	}
	
	public String getDescricaoGenero(){
		if (ValidatorUtil.isEmpty(genero))
			return " ";
		else if (genero.equals("M"))
			return "Masculino";
		else if (genero.equals("F"))
			return "Feminino";
		else if (genero.equals("X"))
			return "Não Informado";
		return " ";
	}

	public Pais getPais() {
		return pais;
	}

	public void setPais(Pais pais) {
		this.pais = pais;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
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
	
}
