package br.gov.capes.sucupira.pcn.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItemFormulario;

/**
 * Representa o valor de um item do formulário de uma produção intelectual da proposta.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_item_form_prod_docente", schema="ppg_pcn")
public class PropostaItemValorProducao implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_item_form_prod_docente", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_item_form_prod_docente")
	private long id;
	
	/** Representa a proposta de produção intelectual */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_prop_producao_docente")
	private PropostaProducao producao;
	
	/** Representa o valor do item da lista de formulário */
	@Column(name="tx_valor")
	private String valor;
	
	/** Representa a lista de item de formulário */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_lista_item")
	private ListaValorItemFormulario listaValorItemFormulario;
	
	/** Representa a lista de valor de item */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_lista")
	private ListaValorItem listaValorItem;
	
	/** Representa o identificador do valor da classe */
	@Column(name="id_valor_classe")
	private Long idValorClasse;
	
	/** Representa o item do formulário */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_item_formulario_producao")
	private ItemFormularioProducao itemFormulario;
	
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
		producao = new PropostaProducao();
		itemFormulario = new ItemFormularioProducao();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaProducao getProducao() {
		return producao;
	}

	public void setProducao(PropostaProducao producao) {
		this.producao = producao;
	}

	public String getValor() {
		return valor;
	}

	public void setValor(String valor) {
		this.valor = valor;
	}

	public ListaValorItemFormulario getListaValorItemFormulario() {
		return listaValorItemFormulario;
	}

	public void setListaValorItemFormulario(ListaValorItemFormulario listaValorItemFormulario) {
		this.listaValorItemFormulario = listaValorItemFormulario;
	}

	public ListaValorItem getListaValorItem() {
		return listaValorItem;
	}

	public void setListaValorItem(ListaValorItem listaValorItem) {
		this.listaValorItem = listaValorItem;
	}

	public Long getIdValorClasse() {
		if(idValorClasse == null)
			idValorClasse = 0l;
		return idValorClasse;
	}

	public void setIdValorClasse(Long idValorClasse) {
		this.idValorClasse = idValorClasse;
	}

	public ItemFormularioProducao getItemFormulario() {
		return itemFormulario;
	}

	public void setItemFormulario(ItemFormularioProducao itemFormulario) {
		this.itemFormulario = itemFormulario;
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

	public void parseToProposta(ItemFormularioProducao i) throws DAOException {
		if(i.getTipoDado().isAutocomplete() || i.getTipoDado().isCombo()){
			
			this.setIdValorClasse(i.getIdValor());
			this.setValor(i.getValor());
			
		}else if(i.getTipoDado().isData()){
			
			if(i.getValorData() != null)
				this.setValor(CalendarUtil.format(i.getValorData(), "dd/MM/yyyy"));
			else if(i.getValor() != null)
				this.setValor(i.getValor());
			else
				this.setValor("");
		
		}else
			this.setValor(i.getValor());
	}

}
