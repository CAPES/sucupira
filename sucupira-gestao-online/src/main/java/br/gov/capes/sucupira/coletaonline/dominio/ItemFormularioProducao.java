package br.gov.capes.sucupira.coletaonline.dominio;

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
import javax.persistence.Transient;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;

/**
 * Entidade que representa os Itens de um Formulário de Produção
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="item_formulario_producao", schema="ppg_online")
public class ItemFormularioProducao implements PersistDBLog,Comparable<ItemFormularioProducao>,ICloneable<ItemFormularioProducao> {
	
	private static final long serialVersionUID = 4084837919774680187L;

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_item_formulario_producao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_item_formulario_producao")
	private long id;
	
	
	/** Representa o tipo de dado de itens de formulário */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tipo_dado_item_formulario")
	private TipoDadoItemFormulario tipoDado;

	/** Representa o formulário de produção */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_formulario_producao")
	private FormularioProducao formulario;
	
	/** Representa o título do formulário */
	@Column(name="ds_titulo_item")
	private String label;

	/** Representa os valores de item associado ao formulário */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) 
	@ManyToOne
	@JoinColumn(name="id_lista")
	private ListaValorItem listaValor;
	
	/** Representa o número da ordem */
	@Column(name="nr_ordem")
	private long numeroOrdem;
	
	/** Texto de ajuda para o quesito */
	@Column(name="tx_ajuda")
	private String textoAjuda;
	
	/** Representa a quantidade de caracteres presentes no formulário */
	@Column(name="QT_CARACTER")
	private long qtCaracter;

	/** Indica um item obrigatório */
	@Column(name="in_obrigatorio")
	private boolean obrigatorio;
	
	/** Representa a máscara do formulário */
	@Column(name="ds_mascara")
	private String mascara;
	
	/** Indica a área de texto de informação do Lattes */
	@Column(name="TX_CAMPO_LATTES")
	private String campoLattes;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Column(name="IN_ATIVO")
	private boolean ativo;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_exclusao")
	@Temporal(TemporalType.TIMESTAMP)
	private Date dataExclusao;
	
	@Column(name="IN_UPLOAD_PRODUCAO")
	private boolean uploadProducao;
	
	@Column(name="ID_ITEM_FORMULARIO_CONDICIONAL")
	private Long idItemCondicional;
	
	@Column(name="VALOR_ITEM_CONDICIONAL")
	private String valorItemCondicional;
	
	/** Representa o valor dos itens */
	@Transient
	private String valor;
	
	/** Representa o valor dos itens */
	@Transient
	private Arquivo arquivo;
	
	/** Data associada ao valor */
	@Transient
	private Date valorData;
	
	/** Transient que representa o identificador do valor */
	@Transient
	private long idValor;
	
	/** Representa a entidade de valor que está associada ao item e a produção */
	@Transient
	private ValorItemFormularioProducao valorItem;
	
	@Transient
	ItemFormularioProducao itemCondicional;
	
	/**
	 * Construtor padrão
	 */
	public ItemFormularioProducao(){
		formulario = new FormularioProducao();
		tipoDado = new TipoDadoItemFormulario();
		listaValor = new ListaValorItem();
	}
	
	public ItemFormularioProducao clone() {
		ItemFormularioProducao clone = CloneUtil.clone(this);
		clone.tipoDado = CloneUtil.cloneCloneable(this.tipoDado);
		clone.formulario = CloneUtil.clone(this.formulario);
		clone.listaValor = CloneUtil.cloneCloneable(this.listaValor);
		
		return clone;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public FormularioProducao getFormulario() {
		return formulario;
	}

	public void setFormulario(FormularioProducao formulario) {
		this.formulario = formulario;
	}

	public TipoDadoItemFormulario getTipoDado() {
		return tipoDado;
	}

	public void setTipoDado(TipoDadoItemFormulario tipoDado) {
		this.tipoDado = tipoDado;
	}

	public long getNumeroOrdem() {
		return numeroOrdem;
	}

	public void setNumeroOrdem(long numeroOrdem) {
		this.numeroOrdem = numeroOrdem;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public String getTextoAjuda() {
		return textoAjuda;
	}

	public void setTextoAjuda(String textoAjuda) {
		this.textoAjuda = textoAjuda;
	}

	public boolean isObrigatorio() {
		return obrigatorio;
	}

	public void setObrigatorio(boolean obrigatorio) {
		this.obrigatorio = obrigatorio;
	}

	public String getMascara() {
		return mascara;
	}

	public void setMascara(String mascara) {
		this.mascara = mascara;
	}

	public String getCampoLattes() {
		return campoLattes;
	}

	public void setCampoLattes(String campoLattes) {
		this.campoLattes = campoLattes;
	}

	public String getValor() {
		return valor;
	}
	
	public Long getValorLong() {
		return valor != null ? new Long(valor) : null;
	}

	public void setValor(String valor) {
		this.valor = valor;
	}
	
	/**
	 * Faz a contagem da quantidade de caracteres
	 * 
	 * @return
	 */
	public int getTamanhoGrid(){
		if (getTipoDado().isUpload()) {
			return 4;
		}
		
		if(qtCaracter <= 29)
			return 1;
		else if(29 < qtCaracter && qtCaracter <= 60)
			return 2;
		else if(60 < qtCaracter && qtCaracter <= 92)
			return 3;
		else
			return 4;
	}
	
	public int getTamanhoCaracterCorreto (long qtCaracter){
		if(qtCaracter <= 9)
			return (int) qtCaracter;
		return 9;
	}
	public boolean isTextArea(){
		return qtCaracter > 123;
	}
	
	public boolean isExisteAjuda(){
		return textoAjuda != null && !textoAjuda.isEmpty();
	}

	public long getIdValor() {
		return idValor;
	}

	public void setIdValor(long idValor) {
		this.idValor = idValor;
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

	public long getQtCaracter() {
		return qtCaracter;
	}

	public void setQtCaracter(long qtCaracter) {
		this.qtCaracter = qtCaracter;
	}

	public ListaValorItem getListaValor() {
		return listaValor;
	}

	public void setListaValor(ListaValorItem listaValor) {
		this.listaValor = listaValor;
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
		
		if(obj instanceof ItemFormularioProducao){
			if(this.getId() != 0)
				return ((ItemFormularioProducao)obj).getId() == this.getId();
		}
		return false;
	}

	public Date getValorData() {
		return valorData;
	}

	public void setValorData(Date valorData) {
		this.valorData = valorData;
	}

	public ValorItemFormularioProducao getValorItem() {
		return valorItem;
	}

	public void setValorItem(ValorItemFormularioProducao valorItem) {
		this.valorItem = valorItem;
	}

	public boolean getAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}

	public int compareTo(ItemFormularioProducao o) {
		return (new Long(this.numeroOrdem)).intValue() - (new Long(o.getNumeroOrdem())).intValue();
	}

	public Date getDataExclusao() {
		return dataExclusao;
	}

	public void setDataExclusao(Date dataExclusao) {
		this.dataExclusao = dataExclusao;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	public boolean isUploadProducao() {
		return uploadProducao;
	}

	public void setUploadProducao(boolean uploadProducao) {
		this.uploadProducao = uploadProducao;
	}

	public Long getIdItemCondicional() {
		return idItemCondicional;
	}

	public void setIdItemCondicional(Long idItemCondicional) {
		this.idItemCondicional = idItemCondicional;
	}

	public String getValorItemCondicional() {
		return valorItemCondicional;
	}

	public void setValorItemCondicional(String valorItemCondicional) {
		this.valorItemCondicional = valorItemCondicional;
	}

	public ItemFormularioProducao getItemCondicional() {
		return itemCondicional;
	}

	public void setItemCondicional(ItemFormularioProducao itemCondicional) {
		this.itemCondicional = itemCondicional;
	}

}
