package br.gov.capes.sucupira.coletaonline.dominio;


import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Entidade que representa a Lista de Valores dos Itens de Formulário de produção
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="lista_item", schema="ppg_online")
public class ListaValorItemFormulario implements PersistDBLog, ICloneable<ListaValorItemFormulario>{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -7167391835247580913L;

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_lista_item", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_LISTA_ITEM")
	private long id;
	
	/** Representa o conteúdo da lista de itens */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_lista")
	private ListaValorItem listaValorItem;
	
	/** Representa a classe dos intens */
	@Column(name="ds_classe")
	private String classe;
	
	/** Representa o valor dos intens de formulário */
	@Column(name="ds_valor_item_lista")
	private String valor;
	
	/** Representa uma coleção com os itens de formulário */
	@OneToMany(mappedBy = "listaValor", fetch= FetchType.EAGER)
	private Collection<ItemFormularioProducao> itens;
	
	/** Data de início */
	@Column(name="dh_inicio")
	private Date dataInicio;
	
	/** Data de fim */
	@Column(name="dh_fim")
	private Date dataFim;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Ordem dos itens */
	@Column(name="NR_ORDEM")
	private Integer nrOrdem;
	
	/**
	 * Construtor padrão
	 */
	public ListaValorItemFormulario(){
		itens = new ArrayList<ItemFormularioProducao>();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getClasse() {
		return classe;
	}

	public void setClasse(String classe) {
		this.classe = classe;
	}

	public Collection<ItemFormularioProducao> getItens() {
		return itens;
	}

	public void setItens(Collection<ItemFormularioProducao> itens) {
		this.itens = itens;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public ListaValorItem getListaValorItem() {
		return listaValorItem;
	}

	public void setListaValorItem(ListaValorItem listaValorItem) {
		this.listaValorItem = listaValorItem;
	}

	public String getValor() {
		return valor;
	}

	public void setValor(String valor) {
		this.valor = valor;
	}

	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof ListaValorItemFormulario){
			return ((ListaValorItemFormulario)obj).getId() == id;
		}
		return false;
	}

	@Override
	public String toString() {
		// TODO Auto-generated method stub
		return ValidatorUtil.isEmpty(valor) ? "" : valor;
	}
	
	public ListaValorItemFormulario clone() {
		ListaValorItemFormulario clone = CloneUtil.clone(this);
		clone.listaValorItem = CloneUtil.cloneCloneable(this.listaValorItem);
		clone.itens = CloneUtil.cloneCloneable(this.itens);
		
		return clone;
	}

	public Integer getNrOrdem() {
		return nrOrdem;
	}

	public void setNrOrdem(Integer nrOrdem) {
		this.nrOrdem = nrOrdem;
	}

}
