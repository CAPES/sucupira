package br.gov.capes.sucupira.ppgcoleta.dominio;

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

import br.gov.capes.arq.dominio.PersistDBColeta;

/**
 * Representa uma foto dos principais dados do formulário de uma produção intelectual
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_producao_detalhe", schema="ppg_coleta")
public class AddDetalheProducao implements PersistDBColeta{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.SQ_ADD_PRODUCAO_DETALHE", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_producao_detalhe")
	private long id;
	
	/** Representa os principais dados de produção intelectual e trabalho de conclusão */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_producao_intelectual")
	private AddProducao addProducao;
	
	/** Indica a ordem de item */
	@Column(name="nr_ordem_item")
	private long ordemItem;
	
	/** Identificador do item de formulário */
	@Column(name="id_item_formulario")
	private long idItemFormulario;
	
	/** Indica o item de formulário */
	@Column(name="nm_item_formulario")
	private String itemFormulario;
	
	/** Identificador do valor de item */
	@Column(name="id_vl_item_formulario")
	private long idValorItem;
	
	/** Indica o valor de item */
	@Column(name="vl_item_formulario")
	private String valorItem;
	
	/** Indica a máscara */
	@Column(name="ds_mascara")
	private String mascara;
	
	/** Indica a classe de detalhe de produção */
	@Column(name="ds_classe")
	private String classe;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Indica o tipo do dado */
	@Column(name="ID_TIPO_DADO",nullable=false	)
	private Long idTipoDado;
	
	/** Representa a lista do item utlizada para salvar o item */
	@Column(name="ID_LISTA")
	private Long idLista;
	
	/** Representa o valor selecionado pelo usuário a ser preenchido. */
	@Column(name="ID_VALOR_LISTA")
	private Long idValorLista;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public AddProducao getAddProducao() {
		return addProducao;
	}

	public void setAddProducao(AddProducao addProducao) {
		this.addProducao = addProducao;
	}

	public long getOrdemItem() {
		return ordemItem;
	}

	public void setOrdemItem(long ordemItem) {
		this.ordemItem = ordemItem;
	}

	public long getIdItemFormulario() {
		return idItemFormulario;
	}

	public void setIdItemFormulario(long idItemFormulario) {
		this.idItemFormulario = idItemFormulario;
	}

	public String getItemFormulario() {
		return itemFormulario;
	}

	public void setItemFormulario(String itemFormulario) {
		this.itemFormulario = itemFormulario;
	}

	public long getIdValorItem() {
		return idValorItem;
	}

	public void setIdValorItem(long idValorItem) {
		this.idValorItem = idValorItem;
	}

	public String getValorItem() {
		return valorItem;
	}

	public void setValorItem(String valorItem) {
		this.valorItem = valorItem;
	}

	public String getMascara() {
		return mascara;
	}

	public void setMascara(String mascara) {
		this.mascara = mascara;
	}

	public String getClasse() {
		return classe;
	}

	public void setClasse(String classe) {
		this.classe = classe;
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
		
		if(obj instanceof AddDetalheProducao){
			if(this.getId() != 0)
				return ((AddDetalheProducao)obj).getId() == this.getId();
		}
		return false;
	}

	public long getIdTipoDado() {
		return idTipoDado;
	}

	public void setIdTipoDado(long idTipoDado) {
		this.idTipoDado = idTipoDado;
	}

	public Long getIdLista() {
		return idLista;
	}

	public void setIdLista(Long idLista) {
		this.idLista = idLista;
	}

	public Long getIdValorLista() {
		return idValorLista;
	}

	public void setIdValorLista(Long idValorLista) {
		this.idValorLista = idValorLista;
	}
	
	public boolean isUpload() {
		return idTipoDado.equals(8L);
	}

}
