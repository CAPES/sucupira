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
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;

/**
 * Representa o conteúdo informado para cada metadado da proposta
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_conteudo_metadado", schema="ppg_pcn")
public class PropostaConteudoMetadado implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_conteudo_metadado", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_conteudo_metadado")
	private long id;
	
	/** Representa a proposta de programa ou de curso */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma proposta;
	
	/** Representa um quesito a ser preenchido pelos coordenadores de programa */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_detalhe_metadado")
	private DetalheMetadadoPrograma detalhe;
	
	/** Representa o conteúdo de quesito */
	@Lob
	@Column(name="tx_conteudo_metadado")
	private String conteudo;
	
	/** Representa a data início do quesito */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_inicio")
	private Date dhInicio;
	
	/** Representa a data de fim do quesito */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim")
	private Date dhFim;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		proposta = new PropostaPrograma();
		detalhe = new DetalheMetadadoPrograma();
		detalhe.inicializaDados();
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

	public DetalheMetadadoPrograma getDetalhe() {
		return detalhe;
	}

	public void setDetalhe(DetalheMetadadoPrograma detalhe) {
		this.detalhe = detalhe;
	}

	public String getConteudo() {
		return conteudo;
	}

	public void setConteudo(String conteudo) {
		this.conteudo = conteudo;
	}

	public Date getDhInicio() {
		return dhInicio;
	}

	public void setDhInicio(Date dhInicio) {
		this.dhInicio = dhInicio;
	}

	public Date getDhFim() {
		return dhFim;
	}

	public void setDhFim(Date dhFim) {
		this.dhFim = dhFim;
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
		
		if(obj instanceof PropostaConteudoMetadado){
			if(this.getId() != 0)
				return ((PropostaConteudoMetadado)obj).getId() == this.getId();
		}
		return false;
	}

}
