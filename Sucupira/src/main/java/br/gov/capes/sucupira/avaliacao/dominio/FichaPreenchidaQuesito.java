package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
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
 * Representa o conteúdo preenchido para um quesito da ficha de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="ficha_preenchida_quesito", schema="ppg_avaliacao")
public class FichaPreenchidaQuesito implements PersistDBLog,ICloneable<FichaPreenchidaQuesito>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_ficha_preenchida_quesito", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_ficha_preenchida_quesito")
	private long id;
	
	/** Representa o preechimento de ficha de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_avaliacao_preenchida")
	private FichaAvaliacaoPreenchida preenchimentoFicha;
	
	/** Representa a ficha de avaliação a ser preenchida */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_avaliacao")
	private FichaAvaliacao fichaAvaliacao;
	
	/** Representa a ficha de área de avaliação a ser preenchida */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_area_avaliacao")
	private FichaAreaAvaliacao fichaAreaAvaliacao;
	
	/** Representa o quesito de ficha */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_quesito_ficha_avaliacao")
	private QuesitoFichaAvaliacao quesitoFicha;
	
	/** Representa o quesito para preechimento */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_area_quesito")
	private FichaAreaQuesito quesito;
	
	/** Representa a comissão do grupo de conceito */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_item_grupo_conceito")
	private ItemGrupoConceito conceitoComissao;
	
	/** Indica a apreciação de ficha de área de quesito */
	@Lob
	@Column(name="tx_apreciacao", columnDefinition="clob")
	private String apreciacao;
	
	/** Representa a comissão do grupo de conceito da reconsideração*/
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_conceito_reconsideracao")
	private ItemGrupoConceito conceitoReconsideracao;
	
	/** Indica a apreciação de ficha de área de quesito */
	@Lob
	@Column(name="tx_apreciacao_reconsideracao", columnDefinition="clob")
	private String apreciacaoReconsideracao;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_CONCEITO_DILIGENCIA")
	private ItemGrupoConceito conceitoComissaoAposDiligencia;
	
	@Lob
	@Column(name="TX_APRECIACAO_DILIGENCIA", columnDefinition="clob")
	private String apreciacaoAposDiligencia;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient que representa o preenchimento de itens */
	@OneToMany(mappedBy = "preenchimentoQuesito")
	private List<FichaPreencItemQuesito> preenchimentoItens;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		preenchimentoFicha = new FichaAvaliacaoPreenchida();
		quesito = new FichaAreaQuesito();
		conceitoComissao = new ItemGrupoConceito();
		preenchimentoItens = new ArrayList<FichaPreencItemQuesito>();
		conceitoReconsideracao = new ItemGrupoConceito();
		conceitoComissaoAposDiligencia = new ItemGrupoConceito(); 
	}
	@Override
	public FichaPreenchidaQuesito clone(){
		
		FichaPreenchidaQuesito preenchimentoQuesito = CloneUtil.clone(this);
		
		preenchimentoQuesito.preenchimentoFicha = CloneUtil.clone(this.preenchimentoFicha);
		preenchimentoQuesito.fichaAvaliacao = CloneUtil.cloneCloneable(this.fichaAvaliacao);
		preenchimentoQuesito.fichaAreaAvaliacao = CloneUtil.cloneCloneable(this.fichaAreaAvaliacao);
		preenchimentoQuesito.quesitoFicha = CloneUtil.cloneCloneable(this.quesitoFicha);
		preenchimentoQuesito.quesito = CloneUtil.cloneCloneable(this.quesito);
		preenchimentoQuesito.conceitoComissao = CloneUtil.cloneCloneable(this.conceitoComissao);
		preenchimentoQuesito.conceitoReconsideracao = CloneUtil.cloneCloneable(this.conceitoReconsideracao);
		preenchimentoQuesito.preenchimentoItens = (List<FichaPreencItemQuesito>) CloneUtil.cloneCloneable(this.preenchimentoItens);
		preenchimentoQuesito.conceitoComissaoAposDiligencia = CloneUtil.cloneCloneable(this.conceitoComissaoAposDiligencia);
		return preenchimentoQuesito;
	}	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public FichaAvaliacaoPreenchida getPreenchimentoFicha() {
		return preenchimentoFicha;
	}

	public void setPreenchimentoFicha(FichaAvaliacaoPreenchida preenchimentoFicha) {
		this.preenchimentoFicha = preenchimentoFicha;
	}

	public FichaAreaQuesito getQuesito() {
		return quesito;
	}

	public void setQuesito(FichaAreaQuesito quesito) {
		this.quesito = quesito;
	}

	public ItemGrupoConceito getConceitoComissao() {
		return conceitoComissao;
	}

	public void setConceitoComissao(ItemGrupoConceito conceitoComissao) {
		this.conceitoComissao = conceitoComissao;
	}

	public String getApreciacao() {
		return apreciacao;
	}

	public void setApreciacao(String apreciacao) {
		this.apreciacao = apreciacao;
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

	public List<FichaPreencItemQuesito> getPreenchimentoItens() {
		return preenchimentoItens;
	}

	public void setPreenchimentoItens(
			List<FichaPreencItemQuesito> preenchimentoItens) {
		this.preenchimentoItens = preenchimentoItens;
	}
	
	public FichaAvaliacao getFichaAvaliacao() {
		return fichaAvaliacao;
	}

	public void setFichaAvaliacao(FichaAvaliacao fichaAvaliacao) {
		this.fichaAvaliacao = fichaAvaliacao;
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

	public ItemGrupoConceito getConceitoReconsideracao() {
		return conceitoReconsideracao;
	}

	public void setConceitoReconsideracao(ItemGrupoConceito conceitoReconsideracao) {
		this.conceitoReconsideracao = conceitoReconsideracao;
	}

	public String getApreciacaoReconsideracao() {
		return apreciacaoReconsideracao;
	}

	public void setApreciacaoReconsideracao(String apreciacaoReconsideracao) {
		this.apreciacaoReconsideracao = apreciacaoReconsideracao;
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
		
		if(obj instanceof FichaPreenchidaQuesito){
			if(this.getId() != 0)
				return ((FichaPreenchidaQuesito)obj).getId() == this.getId();
		}
		return false;
	}
	
	public String getApreciacaoAposDiligencia() {
		return apreciacaoAposDiligencia;
	}
	public void setApreciacaoAposDiligencia(String apreciacaoAposDiligencia) {
		this.apreciacaoAposDiligencia = apreciacaoAposDiligencia;
	}
	public ItemGrupoConceito getConceitoComissaoAposDiligencia() {
		return conceitoComissaoAposDiligencia;
	}
	public void setConceitoComissaoAposDiligencia(ItemGrupoConceito conceitoComissaoAposDiligencia) {
		this.conceitoComissaoAposDiligencia = conceitoComissaoAposDiligencia;
	}

	

}