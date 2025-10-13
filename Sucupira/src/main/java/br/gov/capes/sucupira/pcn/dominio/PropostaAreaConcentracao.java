package br.gov.capes.sucupira.pcn.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.comum.ppg_pcn.adapter.dominio.PropostaAreaConcentracaoAdapter;

/**
 * Representa uma área de concentração de uma proposta.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_area_concentracao", schema="ppg_pcn")
public class PropostaAreaConcentracao implements PersistDBLog, PropostaAreaConcentracaoAdapter{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_area_concentracao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_area_concentracao")
	private long id;
	
	/** Representa as propostas de programa ou curso */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma propostaPrograma;
	
	/** Representa o nome da área de concentração */
	@Column(name="nm_prop_area_concentracao")
	private String nome;
	
	/** Representa a descrição da área de concentração */
	@Lob
	@Column(name="ds_prop_area_concentracao")
	private String descricao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaPrograma getPropostaPrograma() {
		return propostaPrograma;
	}

	public void setPropostaPrograma(PropostaPrograma propostaPrograma) {
		this.propostaPrograma = propostaPrograma;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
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
		
		if(obj instanceof PropostaAreaConcentracao){
			if(this.getId() != 0)
				return ((PropostaAreaConcentracao)obj).getId() == this.getId();
			else
				return ((PropostaAreaConcentracao)obj).getDescricao().equalsIgnoreCase(this.getDescricao()) && 
						((PropostaAreaConcentracao)obj).getPropostaPrograma().getId() == this.getPropostaPrograma().getId();
		}
		return false;
	}

	@Override
	public String toString() {
		if (this.nome != null)
			return this.nome;
		else
			return "-";
	}
	
}
