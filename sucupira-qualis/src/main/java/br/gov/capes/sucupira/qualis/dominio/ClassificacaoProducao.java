package br.gov.capes.sucupira.qualis.dominio;

import java.util.Collection;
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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

/**
 * Representa a classifição das produções intelectuais de acordo com a área de avaliação e evento.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="classificacao_producao", schema="ppg_qualis")
public class ClassificacaoProducao implements PersistDBLog, Comparable<ClassificacaoProducao>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_classificacao_producao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_classificacao_producao")
	private long id;
	
	/** Indica a produção intelectual que foi classificada. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_producao_intelectual")
	private AddProducao producao;
	
	/** Indica a produção intelectual que foi dado a permissão. */
	@Column(name="id_producao_intelectual")
	private long idProducaoIntelectual;
	
	@Column(name="ds_titulo_producao")
	private String nomeProducao;
	
	/** Indica a data da produção */
	@Column(name="dt_producao")
	private Date dataProducao;
	
	/** Indica o evento de classificação no qual houve esta classificação. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_evento_area_avaliacao")
	private FaseEventoArea faseEvento;
	
	/** Indica o tipo de produção associado a classificação. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_subtp_producao")
	private SubtipoProducao subtipoProducao;
	
	/** Indica o estrato informado neste classificação. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_estrato", nullable=true)
	private Estrato estrato;
	
	/** Indica a situação atual da classificação. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_situacao_classificacao_prod")
	private SituacaoClassificacaoProducao situacao;
	
	/** Descreve a categoria da produção. */
	@Column(name="ds_categoria_producao")
	private String categoriaProducao;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Representa as sugestões de classificação de produção dadas pelos consultores. */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="classificacao")
	private Collection<SugestaoClassificacaoProducao> sugestoesClassificacao;
	
	@Transient
	private String notaComissao;
	
	@Transient
	private List<String> notasComissao;
	
	@Transient
	private Long idDocumento;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		producao = new AddProducao();
		faseEvento = new FaseEventoArea();
		subtipoProducao = new SubtipoProducao();
		estrato = new Estrato();
		situacao = new SituacaoClassificacaoProducao();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public AddProducao getProducao() {
		return producao;
	}

	public void setProducao(AddProducao producao) {
		this.producao = producao;
	}
	
	public long getProducaoIntelectual() {
		return idProducaoIntelectual;
	}

	public void setProducaoIntelectual(long idProducaoIntelectual) {
		this.idProducaoIntelectual = idProducaoIntelectual;
	}

	public String getNomeProducao() {
		return nomeProducao;
	}

	public void setNomeProducao(String nomeProducao) {
		this.nomeProducao = nomeProducao;
	}

	public Date getDataProducao() {
		return dataProducao;
	}

	public void setDataProducao(Date dataProducao) {
		this.dataProducao = dataProducao;
	}

	public FaseEventoArea getFaseEvento() {
		return faseEvento;
	}

	public void setFaseEvento(FaseEventoArea faseEvento) {
		this.faseEvento = faseEvento;
	}

	public SubtipoProducao getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducao subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
	}

	public Estrato getEstrato() {
		return estrato;
	}

	public void setEstrato(Estrato estrato) {
		this.estrato = estrato;
	}

	public SituacaoClassificacaoProducao getSituacao() {
		return situacao;
	}

	public void setSituacao(SituacaoClassificacaoProducao situacao) {
		this.situacao = situacao;
	}

	public String getCategoriaProducao() {
		return categoriaProducao;
	}

	public void setCategoriaProducao(String categoriaProducao) {
		this.categoriaProducao = categoriaProducao;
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
	
	public Collection<SugestaoClassificacaoProducao> getSugestoesClassificacao() {
		return sugestoesClassificacao;
	}

	public void setSugestoesClassificacao(Collection<SugestaoClassificacaoProducao> sugestoesClassificacao) {
		this.sugestoesClassificacao = sugestoesClassificacao;
	}

	public String getNotaComissao() {
		return notaComissao;
	}

	public void setNotaComissao(String notaComissao) {
		this.notaComissao = notaComissao;
	}

	public Long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(Long idDocumento) {
		this.idDocumento = idDocumento;
	}

	public List<String> getNotasComissao() {
		return notasComissao;
	}

	public void setNotasComissao(List<String> notasComissao) {
		this.notasComissao = notasComissao;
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
		
		if(obj instanceof ClassificacaoProducao){
			if(this.getId() != 0)
				return ((ClassificacaoProducao)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public int compareTo(ClassificacaoProducao c) {
		return c.getProducao().getNome().compareToIgnoreCase(c.getProducao().getNome());
	}
	
}