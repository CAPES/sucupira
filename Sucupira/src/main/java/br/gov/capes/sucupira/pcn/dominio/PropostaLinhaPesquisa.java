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

/**
 * Representa uma linha de pesquisa de uma proposta.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_linha_pesquisa", schema="ppg_pcn")
public class PropostaLinhaPesquisa implements PersistDBLog{
	
	/** Idenficador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_linha_pesquisa", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_linha_pesquisa")
	private long id;
	
	/** Representa uma proposta de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma propostaPrograma;
	
	/** Representa a propostas de área de concentração */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_prop_area_concentracao")
	private PropostaAreaConcentracao areaConcentracao;
	
	/** Representa o nome da linha de pesquisa */
	@Column(name="nm_prop_linha_pesquisa")
	private String nome;
	
	/** Representa a descrição da linha de pesquisa */
	@Lob
	@Column(name="DS_LINHA_PESQUISA")
	private String descricao;
	
	/** Representa o usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa a data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		propostaPrograma = new PropostaPrograma();
		areaConcentracao = new PropostaAreaConcentracao();
	}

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

	public PropostaAreaConcentracao getAreaConcentracao() {
		return areaConcentracao;
	}

	public void setAreaConcentracao(PropostaAreaConcentracao areaConcentracao) {
		this.areaConcentracao = areaConcentracao;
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
		
		if(obj instanceof PropostaLinhaPesquisa){
			if(this.getId() != 0)
				return ((PropostaLinhaPesquisa)obj).getId() == this.getId();
		}
		return false;
	}

}
