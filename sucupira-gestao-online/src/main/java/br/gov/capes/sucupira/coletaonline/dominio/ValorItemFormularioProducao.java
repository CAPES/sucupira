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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Associação entre os valores dos itens de um formulário com a produção intelectual.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="item_form_producao_valor", schema="ppg_online")
public class ValorItemFormularioProducao implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_item_form_producao_valor", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_item_form_producao_valor")
	private long id;
	
	@Column(name="tx_valor")
	private String valor;
	
	/** Representa a produção intelectual associada ao formulário */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_PRODUCAO_INTELECTUAL")
	private Producao producao;
	
	/** Representa uma lista dos itens no formulário */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_LISTA_ITEM")
	private ListaValorItemFormulario listaItem;
	
	/** Representa a lista com os valores dos itens */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_LISTA")
	private ListaValorItem listaValorItem;
	
	/** Identificador do ValorClasse */
	@Column(name="id_valor_classe")
	private Long idValorClasse;
	
	/** Representa o item do formulário de produção */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_item_formulario_producao")
	@NotFound(action = NotFoundAction.IGNORE) 
	private ItemFormularioProducao item;
	
	/** Indica a data de cadastro da produção */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_cadastro")
	private Date dataCadastro;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Transient
	private Arquivo arquivo;
	
	/**
	 * Constutor
	 */
	public ValorItemFormularioProducao(){
		producao = new Producao();
		item = new ItemFormularioProducao();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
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

	public Producao getProducao() {
		return producao;
	}

	public void setProducao(Producao producao) {
		this.producao = producao;
	}

	public ItemFormularioProducao getItem() {
		return item;
	}

	public void setItem(ItemFormularioProducao item) {
		this.item = item;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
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

	public ListaValorItemFormulario getListaItem() {
		return listaItem;
	}

	public void setListaItem(ListaValorItemFormulario listaItem) {
		this.listaItem = listaItem;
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
		
		if(obj instanceof ValorItemFormularioProducao){
			if(this.getId() != 0)
				return ((ValorItemFormularioProducao)obj).getId() == this.getId();
		}
		return false;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

}
