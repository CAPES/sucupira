package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;

/**
 * Entidade que representa os tipos de dados que os itens de um Formulário de Produção podem ter
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="TIPO_DADO_ITEM_FORMULARIO", schema="ppg_online")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class TipoDadoItemFormulario implements PersistDBLog, ICloneable<TipoDadoItemFormulario>{
	
	private static final long serialVersionUID = 5518635672248348941L;

	/** Constante que indica que o tipo de dado é Inteiro. */
	public final static long INTEIRO = 1;
	
	/** Constante que indica que o tipo de dado é Numérico. */
	public final static long NUMERICO = 2;
	
	/** Constante que indica que o tipo de dado é String. */
	public final static long STRING = 3;
	
	/** Constante que indica que o tipo de dado é Data. */
	public final static long DATA = 4;
	
	/** Constante que indica que o tipo de dado é Boolean. */
	public final static long BOOLEAN = 5;
	
	/** Constante que indica que o tipo de dado é Combo. */
	public final static long COMBO = 6;
	
	/** Constante que indica que o tipo de dado é Autocomplete. */
	public final static long AUTOCOMPLETE = 7;
	
	/** Constante que indica que o tipo de dado é Upload. */
	public final static long UPLOAD = 8;
	
	/** Identificador da entidade */
	@Id
	@Column(name="ID_TIPO_DADO_ITEM_FORMULARIO")
	private long id;
	
	/** Representa a denominação do item de formulário */
	@Column(name="NM_TIPO_DADO_ITEM_FORMULARIO")
	private String nome;
	
	/** Representa a classe */
	@Column(name="ds_classe")
	private String classe;
	
	/** Representa uma coleção de itens de formulário */
	@OneToMany(mappedBy = "tipoDado", fetch= FetchType.LAZY)
	private Collection<ItemFormularioProducao> itens;
	
	/** Representa uma coleção de valor de itens */
	@OneToMany(mappedBy = "tipoDado", fetch= FetchType.LAZY)
	private Collection<ListaValorItem> listaValor;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/**
	 * Construtor 
	 */
	public TipoDadoItemFormulario(){
		itens = new ArrayList<ItemFormularioProducao>();
		listaValor = new ArrayList<ListaValorItem>();
	}
	
	@Override
	public TipoDadoItemFormulario clone(){
		return CloneUtil.clone(this);
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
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

	public Collection<ListaValorItem> getListaValor() {
		return listaValor;
	}

	public void setListaValor(Collection<ListaValorItem> listaValor) {
		this.listaValor = listaValor;
	}
	
	public boolean isInteiro(){
		return id == INTEIRO;
	}
	
	public boolean isNumerico(){
		return id == NUMERICO;
	}
	
	public boolean isString(){
		return id == STRING;
	}
	
	public boolean isUpload(){
		return id == UPLOAD;
	}
	
	public boolean isData(){
		return id == DATA;
	}
	
	public boolean isBoolean(){
		return id == BOOLEAN;
	}
	
	public boolean isCombo(){
		return id == COMBO;
	}
	
	public boolean isAutocomplete(){
		return id == AUTOCOMPLETE;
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

}
