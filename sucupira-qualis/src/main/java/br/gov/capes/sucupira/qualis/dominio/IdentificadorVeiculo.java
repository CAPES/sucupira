package br.gov.capes.sucupira.qualis.dominio;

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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.comum.ppg_qualis.adapter.dominio.IdentificadorVeiculoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.TipoIdentificadorVeiculoPublicacaoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;

/**
 * Representa um identificador único para um veículo de publicação.
 * 
 * Exemplo: ISSN, ISBN.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="identificador_veiculo", schema="ppg_qualis")
public class IdentificadorVeiculo implements IdentificadorVeiculoAdapter {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_identificador_veiculo", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_identificador_veiculo")
	private long id;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tipo_identificador")
	private TipoIdentificadorVeiculoPublicacao tipo;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_veiculo_publicacao")
	private VeiculoPublicacao veiculo;
	
	@Column(name="cd_identificador_veiculo")
	public String codigo;
	
	@Column(name="in_ativo")
	public boolean ativo;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		tipo = new TipoIdentificadorVeiculoPublicacao();
		veiculo = new VeiculoPublicacao();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public TipoIdentificadorVeiculoPublicacaoAdapter getTipo() {
		return tipo;
	}

	public void setTipo(TipoIdentificadorVeiculoPublicacaoAdapter tipo) {
		this.tipo = (TipoIdentificadorVeiculoPublicacao) tipo;
	}	

	public VeiculoPublicacaoAdapter getVeiculo() {
		return veiculo;
	}

	public void setVeiculo(VeiculoPublicacaoAdapter veiculo) {
		this.veiculo = (VeiculoPublicacao)veiculo;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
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
		
		if(obj instanceof IdentificadorVeiculo){
			if(this.getId() != 0)
				return ((IdentificadorVeiculo)obj).getId() == this.getId();
		}
		return false;
	}
	
}