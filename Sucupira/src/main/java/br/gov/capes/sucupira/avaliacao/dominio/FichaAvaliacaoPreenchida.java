package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.avaliacao.helper.ParecerDto;

/**
 * Representa os dados preenchidos de uma ficha de avaliação pelo consultor
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="ficha_avaliacao_preenchida", schema="ppg_avaliacao")
public class FichaAvaliacaoPreenchida implements PersistDBLog, ICloneable<FichaAvaliacaoPreenchida>{
	
	public static final int APCN_NOTA_APROVAR = 3;
	public static final int APCN_NOTA_NAO_APROVAR = 2;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_ficha_avaliacao_preenchida", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_ficha_avaliacao_preenchida")
	private long id;
	
	/** Representa a ficha de avaliação a ser preenchida */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_avaliacao")
	private FichaAvaliacao fichaAvaliacao;
	
	/** Indica a ficha de área de avaliação a ser preenchida */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_area_avaliacao")
	private FichaAreaAvaliacao fichaAreaAvaliacao;
	
	/** Representa a comissão de conceito */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_item_grupo_conceito")
	private ItemGrupoConceito conceitoFinalComissao;
	
	/** Indica se ficha está aprovada */
	@Column(name="in_aprovada")
	private Integer aprovada;
	
	/** Indica a nota dada pelo consultor */
	@Column(name="vl_nota_mestrado")
	private long nota;
	
	/** Representa o item de conceito de doutorado */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_conceito_final_doutorado")
	private ItemGrupoConceito conceitoFinalDoutorado;
	
	/** Representa o item de conceito de doutorado */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_conceito_qualidade")
	private ItemGrupoConceito conceitoQualidade;
	
	/** Verifica a aprovação no título de doutorado */
	@Column(name="in_aprovada_doutorado")
	private Integer aprovadaDoutorado;
	
	/** Verifica a nota em relação ao título de doutorado */
	@Column(name="vl_nota_doutorado")
	private long notaDoutorado;
	
	/** Indica a data que a ficha ficou disponível para visualização do coordenador */
	@Column(name="dt_disponivel")
	private Date dataDisponivel;
	
	/** Representa a nota em relação ao CTC */
	@Column(name="vl_nota_ctc")
	private long notaCtc;
	
	/** Representa a nota de doutorado em relação ao CTC */
	@Column(name="vl_nota_doutorado_ctc")
	private long notaDoutoradoCtc;
	
	/** Representa a qualidade de dados */
	@Lob
	@Column(name="tx_qualidade_dados", columnDefinition="clob")
	private String qualidadeDados;
	
	/** Indica o conceito de nota dada pelo consutador */
	@Lob
	@Column(name="tx_conceito_nota", columnDefinition="clob")
	private String conceitoNota;
	
	/** Representa a justificativa em relação ao CTC */
	@Lob
	@Column(name="tx_justificativa_ctc", columnDefinition="clob")
	private String justificativaCtc;
	
	/** Indica se o curso de mestrado da proposta desta ficha está aprovada pelo CTC */
	@Column(name="in_aprovada_ctc")
	private Integer aprovadaCtc;
	
	/** Indica se o curso de doutorado da proposta desta ficha está aprovada pelo CTC */
	@Column(name="in_aprovada_doutorado_ctc")
	private Integer aprovadaDoutoradoCtc;
	
	/** Indica se é um programa elegível */
	@Column(name="in_programa_elegivel")
	private boolean programaElegivel;
	
	/** Representa a situação da ficha */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_situacao_ficha_preenchida")
	private SituacaoFichaPreenchida situacao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Representa o relator do parecer final da reconsideração emitido pelo CTC */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pessoa_relator_ctc")
	private PessoaFisica pessoaRelator;
	
	/** Indica o preechimento de questios nas fichas */
	@OneToMany(mappedBy = "preenchimentoFicha")
	private List<FichaPreenchidaQuesito> preenchimentoQuesitos;
	
	/** Indica o preechimento da qualidade dos dados nas fichas */
	@OneToMany(mappedBy = "preenchimentoFicha")
	private List<FichaPreenchidaQualidade> preenchimentoQualidade;
	
	@Column(name="in_aprovada_m_diligencia")
	private Integer aprovadaAposDiligencia;
	
	@Column(name="in_aprovada_d_diligencia")
	private Integer aprovadaDoutoradoAposDiligencia;
	
	@Lob
	@Column(name="tx_conceito_nota_diligencia", columnDefinition="clob")
	private String conceitoNotaAposDiligencia;
	
	/** Transient que representa o histórico da situação de preenchimento das fichas */
	@Transient
	private List<SituacaoFichaPreenchida> historico;
	
	/** Transient que representa os dados preenchidos dos complementos
	 *  de uma ficha de avaliação */
	@Transient
	private List<FichaAvaliacaoPreencMetadado> conteudoMetadados;
	
	/** Transient que representa o preechimento de quesitos */
	@Transient
	private List<FichaPreenchidaQuesito> preenchimentoQuesitosExcelencia;
	
	/** Transient que representa seleção */
	@Transient
	private boolean selecionado;
	
	/** Transient que representa uma lista de diligências de avaliação */
	@Transient
	private List<AbstractDiligencia> diligenciasAvaliacao;
	
	/** Transient que representa uma lista de diligências de CTC */
	@Transient
	private List<AbstractDiligencia> diligenciasCTC;
	
	/** Transient que representa a comissão de avaliação */
	@Transient
	private List<ContextoRelacionamento> comissaoAvaliacao;
	
	/** Representa a reconsideração de avaliação */
	@OneToOne(mappedBy = "preenchimentoFicha", fetch = FetchType.LAZY, optional = true)
	private Reconsideracao reconsideracao;
	
	@Transient
	private ParecerDto parecerPrimeiroRelator;
	
	@Transient
	private ParecerDto parecerSegundoRelator;
	
	@Transient
	private boolean isVisualizacao;
	
	@Transient
	private boolean publico;
	
	@Transient
	private boolean isCoordenadorArea;
	

	/** Indica se uma ficha esta em uso por um consultor */
	@Column(name="in_uso_ficha_ctc")
	private boolean inUsoFichaCtc; 
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		fichaAvaliacao = new FichaAvaliacao();
		fichaAreaAvaliacao = new FichaAreaAvaliacao();
		conceitoFinalComissao = new ItemGrupoConceito();
		conceitoFinalDoutorado = new ItemGrupoConceito();
		conceitoQualidade = new ItemGrupoConceito();
		situacao = new SituacaoFichaPreenchida();
		preenchimentoQuesitos = new ArrayList<FichaPreenchidaQuesito>();
		preenchimentoQualidade = new ArrayList<FichaPreenchidaQualidade>();
		conteudoMetadados = new ArrayList<FichaAvaliacaoPreencMetadado>();
		reconsideracao = new Reconsideracao();
	}
	
	public FichaAvaliacaoPreenchida clone(){
		FichaAvaliacaoPreenchida preenchimento = CloneUtil.clone(this);
		
		preenchimento.fichaAvaliacao = CloneUtil.cloneCloneable(this.fichaAvaliacao);
		preenchimento.fichaAreaAvaliacao = CloneUtil.cloneCloneable(this.fichaAreaAvaliacao);
		preenchimento.conceitoFinalComissao = CloneUtil.cloneCloneable(this.conceitoFinalComissao);
		preenchimento.conceitoFinalDoutorado = CloneUtil.cloneCloneable(this.conceitoFinalDoutorado);
		preenchimento.situacao = CloneUtil.cloneCloneable(this.situacao);
		preenchimento.reconsideracao = CloneUtil.clone(this.reconsideracao);
		preenchimento.preenchimentoQuesitos = (List<FichaPreenchidaQuesito>) CloneUtil.cloneCloneable(this.preenchimentoQuesitos);
		preenchimento.preenchimentoQualidade = (List<FichaPreenchidaQualidade>) CloneUtil.cloneCloneable(this.preenchimentoQualidade);
		
		if (this.preenchimentoQuesitosExcelencia != null && !this.preenchimentoQuesitosExcelencia.isEmpty()) {
			preenchimento.preenchimentoQuesitosExcelencia = (List<FichaPreenchidaQuesito>) CloneUtil.cloneCloneable(this.preenchimentoQuesitosExcelencia);
		}
		
		if (this.conteudoMetadados != null && !this.conteudoMetadados.isEmpty()) {
			preenchimento.conteudoMetadados = (List<FichaAvaliacaoPreencMetadado>) CloneUtil.cloneCloneable(this.conteudoMetadados);
		}
		
		return preenchimento;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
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

	public ItemGrupoConceito getConceitoFinalComissao() {
		return conceitoFinalComissao;
	}

	public void setConceitoFinalComissao(ItemGrupoConceito conceitoFinalComissao) {
		this.conceitoFinalComissao = conceitoFinalComissao;
	}

	public boolean isAprovada() {
		return aprovada.equals(1);
	}
	
	public Integer getAprovadaB() {
		return aprovada;
	}

	public void setAprovada(Boolean aprovada) {
		this.aprovada = aprovada ? 1 : 0;
	}

	public void setAprovadaB(Integer aprovada) {
		this.aprovada = aprovada;
	}

	public long getNota() {
		return nota;
	}

	public void setNota(long nota) {
		this.nota = nota;
	}

	public long getNotaDoutorado() {
		return notaDoutorado;
	}

	public void setNotaDoutorado(long notaDoutorado) {
		this.notaDoutorado = notaDoutorado;
	}

	public long getNotaCtc() {
		return notaCtc;
	}

	public void setNotaCtc(long notaCtc) {
		this.notaCtc = notaCtc;
	}

	public String getQualidadeDados() {
		return qualidadeDados;
	}

	public void setQualidadeDados(String qualidadeDados) {
		this.qualidadeDados = qualidadeDados;
	}

	public String getConceitoNota() {
		return conceitoNota;
	}

	public void setConceitoNota(String conceitoNota) {
		this.conceitoNota = conceitoNota;
	}

	public String getJustificativaCtc() {
		return justificativaCtc;
	}

	public void setJustificativaCtc(String justificativaCtc) {
		this.justificativaCtc = justificativaCtc;
	}

	public boolean isAprovadaCtc() {
		return aprovadaCtc.equals(1);
	}

	public Integer getAprovadaCtcB() {
		return aprovadaCtc;
	}

	public void setAprovadaCtc(Boolean aprovadaCtc) {
		this.aprovadaCtc = aprovadaCtc ? 1 : 0;
	}

	public void setAprovadaCtcB(Integer aprovadaCtc) {
		this.aprovadaCtc = aprovadaCtc;
	}

	public SituacaoFichaPreenchida getSituacao() {
		return situacao;
	}

	public void setSituacao(SituacaoFichaPreenchida situacao) {
		this.situacao = situacao;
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

	public List<FichaPreenchidaQuesito> getPreenchimentoQuesitos() {
		return preenchimentoQuesitos;
	}

	public void setPreenchimentoQuesitos(
			List<FichaPreenchidaQuesito> preenchimentoQuesitos) {
		this.preenchimentoQuesitos = preenchimentoQuesitos;
	}
	
	public List<SituacaoFichaPreenchida> getHistorico() {
		return historico;
	}

	public void setHistorico(List<SituacaoFichaPreenchida> historico) {
		this.historico = historico;
	}

	public List<FichaAvaliacaoPreencMetadado> getConteudoMetadados() {
		return conteudoMetadados;
	}

	public void setConteudoMetadados(
			List<FichaAvaliacaoPreencMetadado> conteudoMetadados) {
		this.conteudoMetadados = conteudoMetadados;
	}

	public List<FichaPreenchidaQuesito> getPreenchimentoQuesitosExcelencia() {
		return preenchimentoQuesitosExcelencia;
	}

	public void setPreenchimentoQuesitosExcelencia(
			List<FichaPreenchidaQuesito> preenchimentoQuesitosExcelencia) {
		this.preenchimentoQuesitosExcelencia = preenchimentoQuesitosExcelencia;
	}

	public List<FichaPreenchidaQualidade> getPreenchimentoQualidade() {
		return preenchimentoQualidade;
	}

	public void setPreenchimentoQualidade(
			List<FichaPreenchidaQualidade> preenchimentoQualidade) {
		this.preenchimentoQualidade = preenchimentoQualidade;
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
		
		if(obj instanceof FichaAvaliacaoPreenchida){
			if(this.getId() != 0)
				return ((FichaAvaliacaoPreenchida)obj).getId() == this.getId();
		}
		return false;
	}

	public Date getDataDisponivel() {
		return dataDisponivel;
	}

	public void setDataDisponivel(Date dataDisponivel) {
		this.dataDisponivel = dataDisponivel;
	}

	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}

	public List<AbstractDiligencia> getDiligenciasAvaliacao() {
		return diligenciasAvaliacao;
	}

	public void setDiligenciasAvaliacao(
			List<AbstractDiligencia> diligenciasAvaliacao) {
		this.diligenciasAvaliacao = diligenciasAvaliacao;
	}

	public List<AbstractDiligencia> getDiligenciasCTC() {
		return diligenciasCTC;
	}

	public void setDiligenciasCTC(List<AbstractDiligencia> diligenciasCTC) {
		this.diligenciasCTC = diligenciasCTC;
	}

	public ItemGrupoConceito getConceitoFinalDoutorado() {
		return conceitoFinalDoutorado;
	}

	public void setConceitoFinalDoutorado(ItemGrupoConceito conceitoFinalDoutorado) {
		this.conceitoFinalDoutorado = conceitoFinalDoutorado;
	}

	public boolean isAprovadaDoutorado() {
		return aprovadaDoutorado.equals(1);
	}

	public Integer getAprovadaDoutoradoB() {
		return aprovadaDoutorado;
	}

	public void setAprovadaDoutorado(Boolean aprovadaDoutorado) {
		this.aprovadaDoutorado = aprovadaDoutorado ? 1 : 0;
	}

	public void setAprovadaDoutoradoB(Integer aprovadaDoutorado) {
		this.aprovadaDoutorado = aprovadaDoutorado;
	}

	public long getNotaDoutoradoCtc() {
		return notaDoutoradoCtc;
	}

	public void setNotaDoutoradoCtc(long notaDoutoradoCtc) {
		this.notaDoutoradoCtc = notaDoutoradoCtc;
	}

	public boolean isAprovadaDoutoradoCtc() {
		return aprovadaDoutoradoCtc.equals(1);
	}

	public Integer getAprovadaDoutoradoCtcB() {
		return aprovadaDoutoradoCtc;
	}

	public void setAprovadaDoutoradoCtc(Boolean aprovadaDoutoradoCtc) {
		this.aprovadaDoutoradoCtc = aprovadaDoutoradoCtc ? 1 : 0;
	}

	public void setAprovadaDoutoradoCtcB(Integer aprovadaDoutoradoCtc) {
		this.aprovadaDoutoradoCtc = aprovadaDoutoradoCtc;
	}

	public boolean isProgramaElegivel() {
		return programaElegivel;
	}

	public void setProgramaElegivel(boolean programaElegivel) {
		this.programaElegivel = programaElegivel;
	}

	public List<ContextoRelacionamento> getComissaoAvaliacao() {
		return comissaoAvaliacao;
	}

	public void setComissaoAvaliacao(List<ContextoRelacionamento> comissaoAvaliacao) {
		this.comissaoAvaliacao = comissaoAvaliacao;
	}

	public Reconsideracao getReconsideracao() {
		return reconsideracao;
	}

	public void setReconsideracao(Reconsideracao reconsideracao) {
		this.reconsideracao = reconsideracao;
	}

	public ItemGrupoConceito getConceitoQualidade() {
		return conceitoQualidade;
	}

	public void setConceitoQualidade(ItemGrupoConceito conceitoQualidade) {
		this.conceitoQualidade = conceitoQualidade;
	}

	public ParecerDto getParecerPrimeiroRelator() {
		return parecerPrimeiroRelator;
	}

	public void setParecerPrimeiroRelator(ParecerDto parecerPrimeiroRelator) {
		this.parecerPrimeiroRelator = parecerPrimeiroRelator;
	}

	public ParecerDto getParecerSegundoRelator() {
		return parecerSegundoRelator;
	}

	public void setParecerSegundoRelator(ParecerDto parecerSegundoRelator) {
		this.parecerSegundoRelator = parecerSegundoRelator;
	}

	public boolean isPublico() {
		return publico;
	}

	public void setPublico(boolean publico) {
		this.publico = publico;
	}

	public PessoaFisica getPessoaRelator() {
		return pessoaRelator;
	}

	public void setPessoaRelator(PessoaFisica pessoaRelator) {
		this.pessoaRelator = pessoaRelator;
	}

	public boolean isCoordenadorArea() {
		return isCoordenadorArea;
	}

	public void setCoordenadorArea(boolean isCoordenadorArea) {
		this.isCoordenadorArea = isCoordenadorArea;
	}

	public boolean isVisualizacao() {
		return isVisualizacao;
	}

	public void setVisualizacao(boolean isVisualizacao) {
		this.isVisualizacao = isVisualizacao;
	}

	public boolean isInUsoFichaCtc() {
		return inUsoFichaCtc;
	}

	public void setInUsoFichaCtc(boolean inUsoFichaCtc) {
		this.inUsoFichaCtc = inUsoFichaCtc;
	}

	public boolean isAprovadaAposDiligencia() {
		return aprovadaAposDiligencia.equals(1);
	}

	public Integer getAprovadaAposDiligenciaB() {
		return aprovadaAposDiligencia;
	}

	public void setAprovadaAposDiligencia(Boolean aprovadaAposDiligencia) {
		this.aprovadaAposDiligencia = aprovadaAposDiligencia ? 1 : 0;
	}

	public void setAprovadaAposDiligenciaB(Integer aprovadaAposDiligencia) {
		this.aprovadaAposDiligencia = aprovadaAposDiligencia;
	}

	public boolean isAprovadaDoutoradoAposDiligencia() {
		return aprovadaDoutoradoAposDiligencia.equals(1);
	}

	public Integer getAprovadaDoutoradoAposDiligenciaB() {
		return aprovadaDoutoradoAposDiligencia;
	}

	public void setAprovadaDoutoradoAposDiligencia(Boolean aprovadaDoutoradoAposDiligencia) {
		this.aprovadaDoutoradoAposDiligencia = aprovadaDoutoradoAposDiligencia ? 1 : 0;
	}

	public void setAprovadaDoutoradoAposDiligenciaB(Integer aprovadaDoutoradoAposDiligencia) {
		this.aprovadaDoutoradoAposDiligencia = aprovadaDoutoradoAposDiligencia;
	}

	public String getConceitoNotaAposDiligencia() {
		return conceitoNotaAposDiligencia;
	}

	public void setConceitoNotaAposDiligencia(String conceitoNotaAposDiligencia) {
		this.conceitoNotaAposDiligencia = conceitoNotaAposDiligencia;
	}
	
	
}