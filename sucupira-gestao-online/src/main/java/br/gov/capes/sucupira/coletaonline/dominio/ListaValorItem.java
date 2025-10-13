package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;
import java.util.List;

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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;

/**
 * Entidade que representa o conteúdo de uma Lista de Itens
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="lista", schema="ppg_online")
public class ListaValorItem implements PersistDBLog, ICloneable<ListaValorItem>{
	
	/** ID da lista referente a veículo */
	public static final long ID_VEICULO = 45;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_lista", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_lista")
	private long id;
	
	/** Representa o tipo de dado dos itens de um formulário */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tipo_dado_item_formulario")
	private TipoDadoItemFormulario tipoDado;
	
	/** Representa a denominação dos itens da lista */
	@Column(name="NM_LISTA")
	private String nome;
	
	/** Lista os itens presentes no formulário */
	@OneToMany(mappedBy = "listaValorItem", fetch= FetchType.LAZY)
	private List<ListaValorItemFormulario> listaValoresItemFormulario;
	
	/** Representa a data de início */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_INICIO")
	private Date dataInicio;
	
	/** Representa a data de fim */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_FIM")
	private Date dataFim;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Transient
	private String classeListaItem;
	
	@Override
	public ListaValorItem clone(){
		ListaValorItem listaValorItem = CloneUtil.clone(this);
		listaValorItem.tipoDado = CloneUtil.cloneCloneable(this.tipoDado);
		return listaValorItem;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getClasse(){
		return listaValoresItemFormulario.get(0).getClasse();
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

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public TipoDadoItemFormulario getTipoDado() {
		return tipoDado;
	}

	public void setTipoDado(TipoDadoItemFormulario tipoDado) {
		this.tipoDado = tipoDado;
	}

	public List<ListaValorItemFormulario> getListaValoresItemFormulario() {
		return listaValoresItemFormulario;
	}

	public void setListaValoresItemFormulario(
			List<ListaValorItemFormulario> listaValoresItemFormulario) {
		this.listaValoresItemFormulario = listaValoresItemFormulario;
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

	public String getClasseListaItem() {
		return classeListaItem;
	}

	public void setClasseListaItem(String classeListaItem) {
		this.classeListaItem = classeListaItem;
	}

}