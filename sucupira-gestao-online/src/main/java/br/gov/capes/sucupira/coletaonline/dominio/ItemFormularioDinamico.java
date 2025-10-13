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

@Entity
@Table(name="item_formulario_dinamico", schema="ppg_online")
public class ItemFormularioDinamico implements PersistDBLog,Comparable<ItemFormularioDinamico>,ICloneable<ItemFormularioDinamico> {
	
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_item_formulario_dinamico", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_item_formulario_dinamico")
	private long id;
	
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tipo_dado_item_formulario")
	private TipoDadoItemFormulario tipoDado;

	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_METADADOS_PROGRAMA")
	private MetadadosPrograma metadado;
	
	@Column(name="ds_titulo_item")
	private String label;

	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) 
	@ManyToOne
	@JoinColumn(name="id_lista")
	private ListaValorItem listaValor;
	
	@Column(name="nr_ordem")
	private long numeroOrdem;
	
	@Column(name="ds_ajuda")
	private String textoAjuda;
	
	@Column(name="QT_CARACTER")
	private long qtCaracter;

	@Column(name="in_obrigatorio")
	private boolean obrigatorio;
	
	@Column(name="ds_mascara")
	private String mascara;
	
	@Column(name="DS_CAMPO_LATTES")
	private String campoLattes;
	
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Column(name="IN_ATIVO")
	private boolean ativo;
	
	@Column(name="dh_exclusao")
	@Temporal(TemporalType.TIMESTAMP)
	private Date dataExclusao;
	
	@Column(name="IN_UPLOAD_DINAMICO")
	private boolean uploadProducao;
	
	@Column(name="ID_ITEM_FORMULARIO_CONDICIONAL")
	private Long idItemCondicional;
	
	@Column(name="DS_VALOR_ITEM_CONDICIONAL")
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
	
	/** Representa a entidade de valor que está associada ao item */
	@Transient
	private ValorItemFormularioDinamico valorItem;
	
	@Transient
	ItemFormularioDinamico itemCondicional;
	
	/**
	 * Construtor padrão
	 */
	public ItemFormularioDinamico(){
		metadado = new MetadadosPrograma();
		tipoDado = new TipoDadoItemFormulario();
		listaValor = new ListaValorItem();
	}
	
	public ItemFormularioDinamico clone() {
		ItemFormularioDinamico clone = CloneUtil.clone(this);
		clone.tipoDado = CloneUtil.cloneCloneable(this.tipoDado);
		clone.metadado = CloneUtil.clone(this.metadado);
		clone.listaValor = CloneUtil.cloneCloneable(this.listaValor);
		
		return clone;
	}
	
	public void inicializaDados(){
		metadado = new MetadadosPrograma();
		valorItem = new ValorItemFormularioDinamico();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public MetadadosPrograma getMetadado() {
		return metadado;
	}

	public void setMetadado(MetadadosPrograma metadado) {
		this.metadado = metadado;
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

	public ValorItemFormularioDinamico getValorItem() {
		return valorItem==null ? new ValorItemFormularioDinamico() : valorItem;
	}

	public void setValorItem(ValorItemFormularioDinamico valorItem) {
		this.valorItem = valorItem;
	}

	public boolean getAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}

	public int compareTo(ItemFormularioDinamico o) {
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

	/*public boolean isUploadProducao() {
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
	}*/

	public ItemFormularioDinamico getItemCondicional() {
		return itemCondicional;
	}

	public void setItemCondicional(ItemFormularioDinamico itemCondicional) {
		this.itemCondicional = itemCondicional;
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

}
