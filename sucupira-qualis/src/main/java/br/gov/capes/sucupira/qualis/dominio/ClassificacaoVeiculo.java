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

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_online.adapter.dominio.SubtipoProducaoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.ClassificacaoVeiculoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.EstratoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;

/**
 * Representa a classifição dos veículos publicados de acordo com a área de avaliação e tipo de veículo.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="classificacao_veiculo", schema="ppg_qualis")
public class ClassificacaoVeiculo implements ClassificacaoVeiculoAdapter, Comparable<ClassificacaoVeiculo>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_classificacao_veiculo", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_classificacao_veiculo")
	private long id;
	
	/** Indica o veículo de publicação que foi classificado. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_veiculo_publicacao")
	private VeiculoPublicacao veiculo;
	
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
	@JoinColumn(name="id_estrato")
	private Estrato estrato;
	
	/** Indica a situação atual da classificação. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_situacao_classificacao_veic")
	private SituacaoClassificacaoVeiculo situacao;
	
	/** Indica o veículo unificado com o veículo classificado inicialmente. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_veiculo_unificado")
	private VeiculoPublicacao veiculoUnificado;
	
	/** Indica a origem desta classificação (C - Coleta; I - Indicado; N - Novo). */
	@Column(name="sg_origem")
	private String origem;
	
	/** 
	 * Indica uma priorização dos títulos para serem classificados por uma determinada área. 
	 * É utilzado em conjunto com o 'indicePareto' para identificar os veículos que juntos representam mais de 80% da produção acadêmica da área de avaliação. 
	 */
	@Column(name="sg_lote")
	private String lote;
	
	/** 
	 * Indica o número de produções divulgadas em um veículo, informadas através do coleta pelos programas de 
	 * determinada área de avaliação que serão afetadas pela classificação, de acordo com o ano base que o evento referência. 
	 */
	@Column(name="qt_producao_divulgada")
	private Integer producoesDivulgadas;
	
	/** 
	 * Indica uma priorização dos títulos a serem classificados por uma determinada área de avaliação. 
	 * Utilizado em conjunto com o 'lote' para identificar os veículos que juntos representam mais de 80% da produção acadêmica da área de avaliação. 
	 */
	@Column(name="nr_indice_pareto")
	private Long indicePareto;
	
	@Column(name="in_periodico")
	private boolean periodico;
	
	@Column(name="ds_titulo_veiculo")
	private String tituloVeiculo;
	
	@Column(name="cd_identificador_veiculo")
	private String issn;
	
	@Column(name="cd_identificador_veiculo_l")
	private String issnL;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Representa as sugestões de classificação de veículos dadas pelos consultores. */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="classificacao")
	private Collection<SugestaoClassificacaoVeiculo> sugestoesClassificacao;
	
	@Transient
	private AcessoVeiculoPublicacao acesso;
	
	@Transient
	private String notaComissao;
	
	@Transient
	private List<String> notasComissao;
	
	@Transient
	private Long idDocumento;
	
	@Transient
	private boolean alterado;
	
	@Transient
	private String areaMae;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		veiculo = new VeiculoPublicacao();
		faseEvento = new FaseEventoArea();
		subtipoProducao = new SubtipoProducao();
		estrato = new Estrato();
		situacao = new SituacaoClassificacaoVeiculo();
		veiculoUnificado = new VeiculoPublicacao();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public VeiculoPublicacao getVeiculo() {
		return veiculo;
	}

	public void setVeiculo(VeiculoPublicacaoAdapter veiculo) {
		this.veiculo = (VeiculoPublicacao) veiculo;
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

	public void setSubtipoProducao(SubtipoProducaoAdapter subtipoProducao) {
		this.subtipoProducao = (SubtipoProducao) subtipoProducao;
	}

	public Estrato getEstrato() {
		return estrato;
	}

	public void setEstrato(EstratoAdapter estrato) {
		this.estrato = (Estrato) estrato;
	}

	public SituacaoClassificacaoVeiculo getSituacao() {
		return situacao;
	}

	public void setSituacao(SituacaoClassificacaoVeiculo situacao) {
		this.situacao = situacao;
	}

	public VeiculoPublicacao getVeiculoUnificado() {
		return veiculoUnificado;
	}

	public void setVeiculoUnificado(VeiculoPublicacao veiculoUnificado) {
		this.veiculoUnificado = veiculoUnificado;
	}

	public String getOrigem() {
		return origem;
	}

	public void setOrigem(String origem) {
		this.origem = origem;
	}

	public String getLote() {
		return lote;
	}

	public void setLote(String lote) {
		this.lote = lote;
	}

	public Integer getProducoesDivulgadas() {
		return producoesDivulgadas;
	}

	public void setProducoesDivulgadas(Integer producoesDivulgadas) {
		this.producoesDivulgadas = producoesDivulgadas;
	}

	public Long getIndicePareto() {
		return indicePareto;
	}

	public void setIndicePareto(Long indicePareto) {
		this.indicePareto = indicePareto;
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
	
	public Collection<SugestaoClassificacaoVeiculo> getSugestoesClassificacao() {
		return sugestoesClassificacao;
	}

	public void setSugestoesClassificacao(
			Collection<SugestaoClassificacaoVeiculo> sugestoesClassificacao) {
		this.sugestoesClassificacao = sugestoesClassificacao;
	}

	public String getNotaComissao() {
		return notaComissao;
	}

	public void setNotaComissao(String notaComissao) {
		this.notaComissao = notaComissao;
	}

	public boolean isPeriodico() {
		return periodico;
	}

	public void setPeriodico(boolean periodico) {
		this.periodico = periodico;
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

	public boolean isAlterado() {
		return alterado;
	}

	public void setAlterado(boolean alterado) {
		this.alterado = alterado;
	}

	public String getTituloVeiculo() {
		return tituloVeiculo;
	}

	public void setTituloVeiculo(String tituloVeiculo) {
		this.tituloVeiculo = tituloVeiculo;
	}

	public String getIssn() {
		return issn;
	}

	public void setIssn(String issn) {
		this.issn = issn;
	}

	public String getIssnL() {
		return issnL;
	}

	public void setIssnL(String issnL) {
		this.issnL = issnL;
	}

	public AcessoVeiculoPublicacao getAcesso() {
		return acesso;
	}
	
	public boolean isAcessoCoordenador() {
		if(ValidatorUtil.isEmpty(acesso))
			return false;
		
		return acesso.isAcessoCoordenador();
	}
	
	public boolean isAcessoConsultor() {
		if(ValidatorUtil.isEmpty(acesso))
			return false;
		
		return acesso.isAcessoComissao();
	}

	public void setAcesso(AcessoVeiculoPublicacao acesso) {
		this.acesso = acesso;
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
		
		if(obj instanceof ClassificacaoVeiculo){
			if(this.getId() != 0)
				return ((ClassificacaoVeiculo)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public int compareTo(ClassificacaoVeiculo c) {
		return c.getVeiculo().getTitulo().compareToIgnoreCase(c.getVeiculo().getTitulo());
	}

	public String getAreaMae() {
		return areaMae;
		
	}

	public void setAreaMae(String areaMae) {
		this.areaMae = areaMae;
		
	}
	
}