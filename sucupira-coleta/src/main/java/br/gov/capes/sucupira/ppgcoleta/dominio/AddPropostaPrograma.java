package br.gov.capes.sucupira.ppgcoleta.dominio;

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

import br.gov.capes.arq.dominio.PersistDBColeta;

/**
 * Representa uma foto dos principais dados da proposta do programa
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_proposta_programa", schema="ppg_coleta")
public class AddPropostaPrograma implements PersistDBColeta{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.SQ_ADD_PROPOSTA_PROGRAMA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_proposta_programa")
	private long id;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Identificador do metadado */
	@Column(name="id_item_metadado")
	private long idItemMetadado;
	
	/** Indica a ordem do metadado */
	@Column(name="nr_ordem_item_metadado")
	private long ordemItemMetadado;
	
	/** Indica o item de metadado */
	@Column(name="nm_item_metadado")
	private String itemMetadado;
	
	/** Indica o detalhe de metadado */
	@Column(name="id_detalhe_item_metadado")
	private long idDetalheItemMetadado;
	
	/** Indica a ordem de detalhe de metadado */
	@Column(name="nr_ordem_detalhe_item_metadado")
	private long ordemDetalheItemMetadado;
	
	/** Indica o detalhe de item de metadado */
	@Column(name="nm_detalhe_item_metadado")
	private String detalheItemMetadado;
	
	/** Identificador de conteúdo de metadado */
	@Column(name="id_conteudo_metadado")
	private long idConteudoMetadado;
	
	/** Indica o conteúdo de metadado */
	@Lob
	@Column(name="TX_CONTEUDO_METADADO")
	private String conteudoMetadado;
	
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

	public long getIdItemMetadado() {
		return idItemMetadado;
	}

	public void setIdItemMetadado(long idItemMetadado) {
		this.idItemMetadado = idItemMetadado;
	}

	public long getOrdemItemMetadado() {
		return ordemItemMetadado;
	}

	public void setOrdemItemMetadado(long ordemItemMetadado) {
		this.ordemItemMetadado = ordemItemMetadado;
	}

	public String getItemMetadado() {
		return itemMetadado;
	}

	public void setItemMetadado(String itemMetadado) {
		this.itemMetadado = itemMetadado;
	}

	public long getIdDetalheItemMetadado() {
		return idDetalheItemMetadado;
	}

	public void setIdDetalheItemMetadado(long idDetalheItemMetadado) {
		this.idDetalheItemMetadado = idDetalheItemMetadado;
	}

	public long getOrdemDetalheItemMetadado() {
		return ordemDetalheItemMetadado;
	}

	public void setOrdemDetalheItemMetadado(long ordemDetalheItemMetadado) {
		this.ordemDetalheItemMetadado = ordemDetalheItemMetadado;
	}

	public String getDetalheItemMetadado() {
		return detalheItemMetadado;
	}

	public void setDetalheItemMetadado(String detalheItemMetadado) {
		this.detalheItemMetadado = detalheItemMetadado;
	}
	
	public String getDescricao(){
		return itemMetadado + " - " + detalheItemMetadado;
	}

	public long getIdConteudoMetadado() {
		return idConteudoMetadado;
	}

	public void setIdConteudoMetadado(long idConteudoMetadado) {
		this.idConteudoMetadado = idConteudoMetadado;
	}

	public String getConteudoMetadado() {
		return conteudoMetadado;
	}

	public void setConteudoMetadado(String conteudoMetadado) {
		this.conteudoMetadado = conteudoMetadado;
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

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

}
