package br.gov.capes.sucupira.avaliacao.dominio;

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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;

/**
 * Entidade que representa o conteúdo preenchido para um item de um quesito da 
 * ficha de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="ficha_preenc_item_quesito", schema="ppg_avaliacao")
public class FichaPreencItemQuesito implements PersistDBLog, ICloneable<FichaPreencItemQuesito>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_ficha_preenc_item_quesito", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_ficha_preenc_item_quesito")
	private long id;
	
	/** Atributo que representa o preenchimento de quesito de ficha de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_preenchida_quesito")
	private FichaPreenchidaQuesito preenchimentoQuesito;
	
	/** Representa a ficha de área de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_area_avaliacao")
	private FichaAreaAvaliacao fichaAreaAvaliacao;
	
	/** Representa o item de quesito */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_area_item_quesito")
	private FichaAreaItemQuesito itemQuesito;
	
	/** Representa o quesito de ficha */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_quesito_ficha_avaliacao")
	private QuesitoFichaAvaliacao quesitoFicha;
	
	/** Representa o item de quesito da ficha */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_item_quesito_ficha")
	private ItemQuesitoFichaAvaliacao itemQuesitoFicha;
	
	/** Representa a item de grupo de conceito */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_item_grupo_conceito")
	private ItemGrupoConceito avaliacao;
	
	/** Representa a item de grupo de conceito da reconsideração */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_conceito_reconsideracao")
	private ItemGrupoConceito avaliacaoReconsideracao;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_CONCEITO_DILIGENCIA")
	private ItemGrupoConceito avaliacaoAposDiligencia;
	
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
		preenchimentoQuesito = new FichaPreenchidaQuesito();
		itemQuesito = new FichaAreaItemQuesito();
		avaliacao = new ItemGrupoConceito();
		avaliacaoReconsideracao = new ItemGrupoConceito();
		avaliacaoAposDiligencia = new ItemGrupoConceito();
	}

	public FichaPreencItemQuesito clone(){
		FichaPreencItemQuesito preenchimentoItem = CloneUtil.clone(this);
		
		preenchimentoItem.fichaAreaAvaliacao = CloneUtil.cloneCloneable(this.fichaAreaAvaliacao);
		preenchimentoItem.itemQuesito = CloneUtil.cloneCloneable(this.itemQuesito);
		preenchimentoItem.itemQuesitoFicha = CloneUtil.clone(this.itemQuesitoFicha);
		preenchimentoItem.quesitoFicha = CloneUtil.cloneCloneable(this.quesitoFicha);
		preenchimentoItem.preenchimentoQuesito = CloneUtil.clone(this.preenchimentoQuesito);
		preenchimentoItem.avaliacao = CloneUtil.cloneCloneable(this.avaliacao);
		preenchimentoItem.avaliacaoReconsideracao = CloneUtil.cloneCloneable(this.avaliacaoReconsideracao);
		preenchimentoItem.avaliacaoAposDiligencia = CloneUtil.cloneCloneable(this.avaliacaoAposDiligencia);
		
		return preenchimentoItem;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public FichaPreenchidaQuesito getPreenchimentoQuesito() {
		return preenchimentoQuesito;
	}

	public void setPreenchimentoQuesito(
			FichaPreenchidaQuesito preenchimentoQuesito) {
		this.preenchimentoQuesito = preenchimentoQuesito;
	}

	public FichaAreaItemQuesito getItemQuesito() {
		return itemQuesito;
	}

	public void setItemQuesito(FichaAreaItemQuesito itemQuesito) {
		this.itemQuesito = itemQuesito;
	}

	public ItemGrupoConceito getAvaliacao() {
		return avaliacao;
	}

	public void setAvaliacao(ItemGrupoConceito avaliacao) {
		this.avaliacao = avaliacao;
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
	
	public FichaAreaAvaliacao getFichaAreaAvaliacao() {
		return fichaAreaAvaliacao;
	}

	public void setFichaAreaAvaliacao(FichaAreaAvaliacao fichaAreaAvaliacao) {
		this.fichaAreaAvaliacao = fichaAreaAvaliacao;
	}

	public QuesitoFichaAvaliacao getQuesitoFicha() {
		return quesitoFicha;
	}

	public void setQuesitoFicha(QuesitoFichaAvaliacao quesitoFicha) {
		this.quesitoFicha = quesitoFicha;
	}

	public ItemQuesitoFichaAvaliacao getItemQuesitoFicha() {
		return itemQuesitoFicha;
	}

	public void setItemQuesitoFicha(ItemQuesitoFichaAvaliacao itemQuesitoFicha) {
		this.itemQuesitoFicha = itemQuesitoFicha;
	}

	public ItemGrupoConceito getAvaliacaoReconsideracao() {
		return avaliacaoReconsideracao;
	}

	public void setAvaliacaoReconsideracao(ItemGrupoConceito avaliacaoReconsideracao) {
		this.avaliacaoReconsideracao = avaliacaoReconsideracao;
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
		
		if(obj instanceof FichaPreencItemQuesito){
			if(this.getId() != 0)
				return ((FichaPreencItemQuesito)obj).getId() == this.getId();
		}
		return false;
	}

	public ItemGrupoConceito getAvaliacaoAposDiligencia() {
		return avaliacaoAposDiligencia;
	}

	public void setAvaliacaoAposDiligencia(ItemGrupoConceito avaliacaoAposDiligencia) {
		this.avaliacaoAposDiligencia = avaliacaoAposDiligencia;
	}

}
