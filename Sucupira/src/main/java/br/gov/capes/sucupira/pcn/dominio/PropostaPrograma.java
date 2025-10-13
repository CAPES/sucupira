package br.gov.capes.sucupira.pcn.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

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

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeComArquivo;
import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_pcn.adapter.dominio.PropostaInstituicaoEnsinoAdapter;
import br.gov.capes.comum.ppg_pcn.adapter.dominio.PropostaProgramaAdapter;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.MudancaAreaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;

/**
 * Representa uma proposta de programa/curso
 * 
 * @author Thalisson Muriel
 *
 */
@SuppressWarnings("rawtypes")
@Entity
@Table(name="prop_programa", schema="ppg_pcn")
public class PropostaPrograma implements PropostaProgramaAdapter, EntidadeComArquivo, ICloneable<PropostaPrograma> {
	
	private static final long serialVersionUID = -1397590650511503980L;

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_programa", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_programa")
	private long id;
	
	/** Representa o número da solicitação */
	@Column(name="nr_solicitacao")
	private long numero;
	
	/** Representa o ano da solicitação */
	@Column(name="an_solicitacao")
	private long ano;
	
	/** Representa a data de cadastro da solicitação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_cadastro")
	private Date dataCadastro;
	
	/** Representa a pessoa física */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pessoa_fisica_coordenador")
	private PessoaFisica pessoa;
	
	/** Representa o calendário de evento */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_calendario_evento")
	private CalendarioEvento calendario;
	
	/** Representa a modalidade referente a um prograna */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa_modalidade")
	private ProgramaModalidade modalidade;
	
	/** Representa o programa de pós-graduação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Representa o nome do programa de pós-graduação */
	@Column(name="nm_programa")
	private String nomePrograma;
	
	/** Representa a área de conhecimento */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_area_conhecimento")
	private AreaConhecimento areaConhecimento;
	
	/** Representa a área de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_area_avaliacao")
	private AreaAvaliacao areaAvaliacao;
	
	/** Representa a modalidade de ensino */
	@Fetch(FetchMode.JOIN)
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_modalidade_ensino")
	private ModalidadeEnsino modalidadeEnsino;
	
	/** Representa o municipio em que o programa será ofertado */
	@Fetch(FetchMode.JOIN)
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_municipio_ofertado")
	private Municipio municipioOfertado;
	
	/** Representa a situação de proposta de programa */
	@Fetch(FetchMode.JOIN) 
	@ManyToOne
	@JoinColumn(name="id_prop_situacao")
	private PropostaSituacao situacao;
	
	/** Indica o ano de início do curso de graduação */
	@Column(name="an_inicio_graduacao")
	private long anoInicioGraduacao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração  */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Representa a área de conhecimento informada na submissão da proposta*/
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_area_conhecimento_submissao")
	private AreaConhecimento areaConhecimentoSubmissao;
	
	/** Representa a área de avaliação informada na submissão da proposta*/
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_area_avaliacao_submissao")
	private AreaAvaliacao areaAvaliacaoSubmissao;

	@OneToOne(mappedBy = "propostaPrograma")
	private StatusAdmissibilidade statusAdmissibilidade;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_suspensao")
	private Date dataSuspensao;

	@Column(name="in_suspensa")
	private boolean isSuspensa;

	@Lob
	@Column(name="tx_justificativa_suspensao ",columnDefinition = "clob")
	private String justificativaSuspensao;

	/** Representa o arquivo */
	@Transient
	private Arquivo arquivoAnalise;
	
	/** Transient que indica justificativa */
	@Transient
	private String justificativa;
	
	/** Transient que representa a proposta de Instituição de Ensino */
	@Transient
	private PropostaInstituicaoEnsinoAdapter intituicaoEnsino;
	
	/** Transient que representa a proposta de Instituição de Ensino */
	@Transient
	private ContextoAvaliacao contexto;

	/** Indica os cursos associados à proposta */
	@OneToMany(mappedBy = "propostaPrograma")
	private List<PropostaCurso> propostasCurso;
	
	/** Indica os polos associados à proposta */
	@OneToMany(mappedBy = "propostaPrograma")
	private List<PropostaPolo> polos;
	
	/** Indica os cursos removidos da proposta */
	@Transient
	private List<PropostaCurso> propostasCursoRemovidos;
	
	/** Indica as instituições de ensino adicionadas à proposta */
	@Transient
	private List<PropostaInstituicaoEnsino> instituicoes;
	
	/** Indica as instituições de ensino removidas da proposta */
	@Transient
	private List<PropostaInstituicaoEnsino> instituicoesRemovidas;
	
	/** Indica as áreas de concentração associadas à proposta */
	@Transient
	private List<PropostaAreaConcentracao> areas;
	
	/** Indica as áreas de concentração removidas da proposta */
	@Transient
	private List<PropostaAreaConcentracao> areasRemovidas;
	
	/** Indica as linhas de pesquisas associadas à proposta */
	@Transient
	private List<PropostaLinhaPesquisa> linhas;
	
	/** Indica as linhas de pesquisas removidas da proposta */
	@Transient
	private List<PropostaLinhaPesquisa> linhasRemovidas;
	
	/** Indica as disciplinas associadas à proposta */
	@Transient
	private List<PropostaDisciplina> disciplinas;
	
	/** Indica as disciplinas removidas da proposta */
	@Transient
	private List<PropostaDisciplina> disciplinasRemovidas;
	
	/** Indica os docentes associados à proposta */
	@Transient
	private List<PropostaDocente> docentes;
	
	/** Indica os docentes removidos da proposta */
	@Transient
	private List<PropostaDocente> docentesRemovidos;
	
	/** Indica os projetos de pesquisa associados à proposta */
	@Transient
	private List<PropostaProjetoPesquisa> projetos;
	
	/** Indica os projetos de pesquisa removidos da proposta */
	@Transient
	private List<PropostaProjetoPesquisa> projetosRemovidos;
	
	/** Indica os vínculos entre docentes e disciplinas */
	@Transient
	private List<PropostaDocenteDisciplina> docentesDisciplinas;
	
	/** Indica os vínculos removidos entre docentes e disciplinas */
	@Transient
	private List<PropostaDocenteDisciplina> docentesDisciplinasRemovidos;
	
	/** Indica as produções intelectuais associadas à proposta */
	@Transient
	private List<PropostaProducao> producoes;
	
	/** Indica as produções intelectuais removidas da proposta */
	@Transient
	private List<PropostaProducao> producoesRemovidas;
	
	/** Indica os conteúdos dos metadados assocociados à proposta */
	@Transient
	private List<PropostaConteudoMetadado> conteudoMetadados;
	
	/** Indica os documentos associados à proposta */
	@Transient
	private List<PropostaDocumento> documentos;
	
	/** Indica o histórico da proposta, ou seja, todas as situações que ela já possuiu */
	@OneToMany(mappedBy = "proposta")
	private List<PropostaSituacao> historico;
	
	/** Indica a situação anterior da proposta */
	@Transient
	private PropostaSituacao situacaoAnterior;
	
	/** Transient que representa o Abstract de Ficha de Avaliação*/
	@Transient
	private AbstractFichaAvaliacao abstractFichaAvaliacao;
	
	/** Indica a caracteriação associado a proposta */
	@Transient
	private PropostaCaracterizacao caracterizacao;
	
	@Transient
	private PropostaContextualizacao contextualizacao;
	
	/** Usado no auxílio da consulta em relação as produções intelectuais */
	@Transient
	private List<Object[]> producoesConsulta;
	
	/** Indica os quesitos associados a proposta */
	@Transient
	private Map<MetadadosPrograma, List<PropostaConteudoMetadado>> mapaMetadados;
	
	/** Representa a situação da triagem */
	@Transient
	private SituacaoTriagem situacaoTriagem;
	
	/** Representa a solicitação de mudança de área */
	@Transient
	private MudancaAreaProposta solicitacaoMudancaArea;
	
	/** Representa a reconsideração associado a proposta */
	@Transient
	private Reconsideracao reconsideracao;
	
	/** Indica se possui mestrado */
	@Transient
	protected boolean possuiMestrado;
	
	/** Indica se possui doutorado */
	@Transient
	protected boolean possuiDoutorado;
	
	@Transient
	private Programa programaCriado;
	
	@Transient
	private String nivel;
	
	@Transient
	private String colegio;
	
	@Transient
	private String calendarioProposta;

	@Transient
	private Date dataHomologacaoDAV;
	@Transient
	private String nmGrauAcademico;

	@Transient
	private String situacaoDiligencia;
	@Transient
	private Date dataSolicitacaoDiligencia;
	@Transient
	private TipoEtapa tipoEtapa;
	@Transient
	private Long anoDiligencia;
	@Transient
	private Long numeroDiligencia;



	@Transient
	private String tipoSituacaoSubDiligencia;

	public String getNivel() {
		return nivel;
	}

	public void setNivel(String nivel) {
		this.nivel = nivel;
	}

	public PropostaPrograma(){
		
	}
	
	public PropostaPrograma(long id){
		this.id = id;
	}
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		pessoa = new PessoaFisica();
		calendario = new CalendarioEvento();
		modalidade = new ProgramaModalidade();
		programa = new Programa();
		programa.inicializarVariaveis();
		areaConhecimento = new AreaConhecimento();
		areaAvaliacao = new AreaAvaliacao();
		intituicaoEnsino = new PropostaInstituicaoEnsino();
		intituicaoEnsino.inicializaDados();
		situacao = new PropostaSituacao();
		situacao.inicializaDados();
	}
	
	/**
	 * Responsável por inicializar as listas transientes
	 */
	public void inicializaListas(){
		propostasCurso = new ArrayList<PropostaCurso>();
		instituicoes = new ArrayList<PropostaInstituicaoEnsino>();
		areas = new ArrayList<PropostaAreaConcentracao>();
		linhas = new ArrayList<PropostaLinhaPesquisa>();
		disciplinas = new ArrayList<PropostaDisciplina>();
		docentes = new ArrayList<PropostaDocente>();
		projetos = new ArrayList<PropostaProjetoPesquisa>();
		docentesDisciplinas = new ArrayList<PropostaDocenteDisciplina>();
		producoes = new ArrayList<PropostaProducao>();
		conteudoMetadados = new ArrayList<PropostaConteudoMetadado>();
		documentos = new ArrayList<PropostaDocumento>();
	}

	public PropostaPrograma clone(){
		PropostaPrograma proposta = CloneUtil.clone(this);
		
		proposta.areaAvaliacao = CloneUtil.clone(this.areaAvaliacao);
		proposta.areaConhecimento = CloneUtil.clone(this.areaConhecimento);
		proposta.pessoa = CloneUtil.clone(this.pessoa);
		proposta.modalidade = CloneUtil.clone(this.modalidade);
		proposta.programa = CloneUtil.clone(this.programa);
		proposta.situacao = CloneUtil.clone(this.situacao);

		return proposta;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getNumero() {
		return numero;
	}

	public void setNumero(long numero) {
		this.numero = numero;
	}

	public long getAno() {
		return ano;
	}

	public void setAno(long ano) {
		this.ano = ano;
	}
	
	public String getNumeroAno(){
		return numero + "/" + ano;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
	}

	public PessoaFisica getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFisica pessoa) {
		this.pessoa = pessoa;
	}

	public CalendarioEvento getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioEvento calendario) {
		this.calendario = calendario;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}
	
	public String getDescricaoPrograma(){
		if(!ValidatorUtil.isEmpty(programa))
			return programa.getDescricao();
		else
			return nomePrograma;
	}

	public AreaConhecimento getAreaConhecimento() {
		return areaConhecimento;
	}

	public void setAreaConhecimento(AreaConhecimento areaConhecimento) {
		this.areaConhecimento = areaConhecimento;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public long getAnoInicioGraduacao() {
		return anoInicioGraduacao;
	}

	public void setAnoInicioGraduacao(long anoInicioGraduacao) {
		this.anoInicioGraduacao = anoInicioGraduacao;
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

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public PropostaInstituicaoEnsinoAdapter getIntituicaoEnsino() {
		return intituicaoEnsino;
	}

	public void setIntituicaoEnsino(PropostaInstituicaoEnsinoAdapter intituicaoEnsino) {
		this.intituicaoEnsino = intituicaoEnsino;
	}
	
	public void inicializaIntituicaoEnsino() {
		this.intituicaoEnsino = new PropostaInstituicaoEnsino();
	}
	

	public PropostaSituacao getSituacao() {
		return situacao;
	}

	public void setSituacao(PropostaSituacao situacao) {
		this.situacao = situacao;
	}
	
	public boolean isPermiteAlterar(){
		return (situacao != null && situacao.getTipo() != null) && situacao.getTipo().isPermiteAlterar();
	}

	public List<PropostaCurso> getPropostasCurso() {
		return propostasCurso;
	}

	public void setPropostasCurso(List<PropostaCurso> propostasCurso) {
		this.propostasCurso = propostasCurso;
	}

	public List<PropostaInstituicaoEnsino> getInstituicoes() {
		return instituicoes;
	}

	public void setInstituicoes(List<PropostaInstituicaoEnsino> instituicoes) {
		this.instituicoes = instituicoes;
	}

	public List<PropostaAreaConcentracao> getAreas() {
		return areas;
	}

	public void setAreas(List<PropostaAreaConcentracao> areas) {
		this.areas = areas;
	}

	public List<PropostaLinhaPesquisa> getLinhas() {
		return linhas;
	}

	public void setLinhas(List<PropostaLinhaPesquisa> linhas) {
		this.linhas = linhas;
	}

	public List<PropostaDisciplina> getDisciplinas() {
		return disciplinas;
	}

	public void setDisciplinas(List<PropostaDisciplina> disciplinas) {
		this.disciplinas = disciplinas;
	}

	public TipoEtapa getTipoEtapa() {
		return tipoEtapa;
	}

	public void setTipoEtapa(TipoEtapa tipoEtapa) {
		this.tipoEtapa = tipoEtapa;
	}

	public List<PropostaCurso> getPropostasCursoRemovidos() {
		return propostasCursoRemovidos;
	}

	public void setPropostasCursoRemovidos(
			List<PropostaCurso> propostasCursoRemovidos) {
		this.propostasCursoRemovidos = propostasCursoRemovidos;
	}

	public List<PropostaInstituicaoEnsino> getInstituicoesRemovidas() {
		return instituicoesRemovidas;
	}

	public void setInstituicoesRemovidas(
			List<PropostaInstituicaoEnsino> instituicoesRemovidas) {
		this.instituicoesRemovidas = instituicoesRemovidas;
	}

	public List<PropostaAreaConcentracao> getAreasRemovidas() {
		return areasRemovidas;
	}

	public void setAreasRemovidas(List<PropostaAreaConcentracao> areasRemovidas) {
		this.areasRemovidas = areasRemovidas;
	}

	public List<PropostaLinhaPesquisa> getLinhasRemovidas() {
		return linhasRemovidas;
	}

	public void setLinhasRemovidas(List<PropostaLinhaPesquisa> linhasRemovidas) {
		this.linhasRemovidas = linhasRemovidas;
	}

	public List<PropostaDisciplina> getDisciplinasRemovidas() {
		return disciplinasRemovidas;
	}

	public void setDisciplinasRemovidas(
			List<PropostaDisciplina> disciplinasRemovidas) {
		this.disciplinasRemovidas = disciplinasRemovidas;
	}

	public List<PropostaDocente> getDocentes() {
		return docentes;
	}

	public void setDocentes(List<PropostaDocente> docentes) {
		this.docentes = docentes;
	}

	public List<PropostaDocente> getDocentesRemovidos() {
		return docentesRemovidos;
	}

	public void setDocentesRemovidos(List<PropostaDocente> docentesRemovidos) {
		this.docentesRemovidos = docentesRemovidos;
	}

	public List<PropostaProjetoPesquisa> getProjetos() {
		return projetos;
	}

	public void setProjetos(List<PropostaProjetoPesquisa> projetos) {
		this.projetos = projetos;
	}

	public List<PropostaProjetoPesquisa> getProjetosRemovidos() {
		return projetosRemovidos;
	}

	public void setProjetosRemovidos(List<PropostaProjetoPesquisa> projetosRemovidos) {
		this.projetosRemovidos = projetosRemovidos;
	}

	public List<PropostaDocenteDisciplina> getDocentesDisciplinas() {
		return docentesDisciplinas;
	}

	public void setDocentesDisciplinas(
			List<PropostaDocenteDisciplina> docentesDisciplinas) {
		this.docentesDisciplinas = docentesDisciplinas;
	}

	public List<PropostaDocenteDisciplina> getDocentesDisciplinasRemovidos() {
		return docentesDisciplinasRemovidos;
	}

	public void setDocentesDisciplinasRemovidos(
			List<PropostaDocenteDisciplina> docentesDisciplinasRemovidos) {
		this.docentesDisciplinasRemovidos = docentesDisciplinasRemovidos;
	}

	public List<PropostaProducao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<PropostaProducao> producoes) {
		this.producoes = producoes;
	}

	public List<PropostaProducao> getProducoesRemovidas() {
		return producoesRemovidas;
	}

	public void setProducoesRemovidas(List<PropostaProducao> producoesRemovidas) {
		this.producoesRemovidas = producoesRemovidas;
	}

	public List<PropostaConteudoMetadado> getConteudoMetadados() {
		return conteudoMetadados;
	}

	public void setConteudoMetadados(
			List<PropostaConteudoMetadado> conteudoMetadados) {
		this.conteudoMetadados = conteudoMetadados;
	}

	public List<PropostaDocumento> getDocumentos() {
		return documentos;
	}

	public void setDocumentos(List<PropostaDocumento> documentos) {
		this.documentos = documentos;
	}

	public List<PropostaSituacao> getHistorico() {
		return historico;
	}

	public void setHistorico(List<PropostaSituacao> historico) {
		this.historico = historico;
	}

	public PropostaSituacao getSituacaoAnterior() {
		return situacaoAnterior;
	}

	public void setSituacaoAnterior(PropostaSituacao situacaoAnterior) {
		this.situacaoAnterior = situacaoAnterior;
	}

	public void setAbstractFichaAvaliacao(AbstractFichaAvaliacao abstractFichaAvaliacao) {
		this.abstractFichaAvaliacao = abstractFichaAvaliacao;
	}

	public AbstractFichaAvaliacao getAbstractFichaAvaliacao() {
		return abstractFichaAvaliacao;
	}

	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof PropostaPrograma){
			if(this.getId() != 0)
				return ((PropostaPrograma)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public PropostaCaracterizacao getCaracterizacao() {
		return caracterizacao;
	}

	public void setCaracterizacao(PropostaCaracterizacao caracterizacao) {
		this.caracterizacao = caracterizacao;
	}
	
	public PropostaContextualizacao getContextualizacao() {
		return contextualizacao;
	}

	public void setContextualizacao(PropostaContextualizacao contextualizacao) {
		this.contextualizacao = contextualizacao;
	}

	public List<Object[]> getProducoesConsulta() {
		return producoesConsulta;
	}

	public void setProducoesConsulta(List<Object[]> producoesConsulta) {
		this.producoesConsulta = producoesConsulta;
	}

	public Map<MetadadosPrograma, List<PropostaConteudoMetadado>> getMapaMetadados() {
		return mapaMetadados;
	}

	public void setMapaMetadados(
			Map<MetadadosPrograma, List<PropostaConteudoMetadado>> mapaMetadados) {
		this.mapaMetadados = mapaMetadados;
	}

	public SituacaoTriagem getSituacaoTriagem() {
		return situacaoTriagem;
	}

	public void setSituacaoTriagem(SituacaoTriagem situacaoTriagem) {
		this.situacaoTriagem = situacaoTriagem;
	}

	public MudancaAreaProposta getSolicitacaoMudancaArea() {
		return solicitacaoMudancaArea;
	}

	public void setSolicitacaoMudancaArea(MudancaAreaProposta solicitacaoMudancaArea) {
		this.solicitacaoMudancaArea = solicitacaoMudancaArea;
	}

	public Reconsideracao getReconsideracao() {
		return reconsideracao;
	}

	public void setReconsideracao(Reconsideracao reconsideracao) {
		this.reconsideracao = reconsideracao;
	}

	public boolean isPossuiMestrado() {
		return possuiMestrado;
	}

	public void setPossuiMestrado(boolean possuiMestrado) {
		this.possuiMestrado = possuiMestrado;
	}

	public boolean isPossuiDoutorado() {
		return possuiDoutorado;
	}

	public void setPossuiDoutorado(boolean possuiDoutorado) {
		this.possuiDoutorado = possuiDoutorado;
	}

	public Arquivo getArquivoAnalise() {
		return arquivoAnalise;
	}

	public void setArquivoAnalise(Arquivo arquivoAnalise) {
		this.arquivoAnalise = arquivoAnalise;
	}

	public Programa getProgramaCriado() {
		return programaCriado;
	}

	public void setProgramaCriado(Programa programaCriado) {
		this.programaCriado = programaCriado;
	}

	@Override
	public String getDescritorArquivo() {
		return numero+"_"+ano;
	}

	@Override
	public List<? extends EntidadeArquivo> getArquivos() {
		// TODO Auto-generated method stub
		return documentos;
	}

	@Override
	public List<? extends EntidadeArquivo> getArquivosRemovidos() {
		// TODO Auto-generated method stub
		return null;
	}
	
	public ContextoAvaliacao getContexto() {
		return contexto;
	}

	public void setContexto(ContextoAvaliacao contexto) {
		this.contexto = contexto;
	}
	
	public AreaConhecimento getAreaConhecimentoSubmissao() {
		return areaConhecimentoSubmissao;
	}

	public void setAreaConhecimentoSubmissao(AreaConhecimento areaConhecimentoSubmissao) {
		this.areaConhecimentoSubmissao = areaConhecimentoSubmissao;
	}

	public AreaAvaliacao getAreaAvaliacaoSubmissao() {
		return areaAvaliacaoSubmissao;
	}

	public void setAreaAvaliacaoSubmissao(AreaAvaliacao areaAvaliacaoSubmissao) {
		this.areaAvaliacaoSubmissao = areaAvaliacaoSubmissao;
	}

	public StatusAdmissibilidade getStatusAdmissibilidade() {
		return statusAdmissibilidade;
	}

	public void setStatusAdmissibilidade(StatusAdmissibilidade statusAdmissibilidade) {
		this.statusAdmissibilidade = statusAdmissibilidade;
	}

	public List<PropostaPolo> getPolos() {
		return polos;
	}

	public void setPolos(List<PropostaPolo> polos) {
		this.polos = polos;
	}

	public ModalidadeEnsino getModalidadeEnsino() {
		return modalidadeEnsino;
	}

	public void setModalidadeEnsino(ModalidadeEnsino modalidadeEnsino) {
		this.modalidadeEnsino = modalidadeEnsino;
	}
	
	public boolean isEnsinoDistancia(){
		return (modalidadeEnsino != null && modalidadeEnsino.getId() == ModalidadeEnsino.MODALIDADE_EAD);
	}

	public Municipio getMunicipioOfertado() {
		return municipioOfertado;
	}

	public void setMunicipioOfertado(Municipio municipioOfertado) {
		this.municipioOfertado = municipioOfertado;
	}

	public String getColegio() {
		return colegio;
	}

	public void setColegio(String colegio) {
		this.colegio = colegio;
	}

	public String getCalendarioProposta() {
		return calendarioProposta;
	}

	public void setCalendarioProposta(String calendarioProposta) {
		this.calendarioProposta = calendarioProposta;
	}

	public Date getDataSuspensao() {
		return dataSuspensao;
	}

	public void setDataSuspensao(Date dataSuspensao) {
		this.dataSuspensao = dataSuspensao;
	}

	public boolean isSuspensa() {
		return isSuspensa;
	}

	public void setSuspensa(boolean isSuspensa) {
		this.isSuspensa = isSuspensa;
	}

	public String getJustificativaSuspensao() {
		return justificativaSuspensao;
	}

	public void setJustificativaSuspensao(String justificativaSuspensao) {
		this.justificativaSuspensao = justificativaSuspensao;
	}

    public Date getDataHomologacaoDAV() {
        return dataHomologacaoDAV;
    }

    public void setDataHomologacaoDAV(Date dataHomologacaoDAV) {
        this.dataHomologacaoDAV = dataHomologacaoDAV;
    }

	public String getNomeNivel() {
		return nmGrauAcademico;
	}

	public void setNomeNivel(String nmGrauAcademico) {
		this.nmGrauAcademico = nmGrauAcademico;
	}

	public String getSituacaoDaDiligencia() {
		return situacaoDiligencia;
	}

	public void setSituacaoDiligencia(String situacaoDiligencia) {
		this.situacaoDiligencia = situacaoDiligencia;
	}




	public Date getDataSolicitacaoDiligencia() {
		return dataSolicitacaoDiligencia;
	}

	public void setDataSolicitacaoDiligencia(Date dataSolicitacaoDiligencia) {
		this.dataSolicitacaoDiligencia = dataSolicitacaoDiligencia;
	}

	public Long getAnoDiligencia() {
		return anoDiligencia;
	}

	public void setAnoDiligencia(Long anoDiligencia) {
		this.anoDiligencia = anoDiligencia;
	}


	public Long getNumeroDiligencia() {
		return numeroDiligencia;
	}

	public void setNumeroDiligencia(Long numeroDiligencia) {
		this.numeroDiligencia = numeroDiligencia;
	}


	public String getNumeroAnoDiligencia(){
		return numeroDiligencia + "/" + anoDiligencia;
	}

	public String getTipoSituacaoDiligencia(){
		return tipoSituacaoSubDiligencia ;
	}

	public void setTipoSituacaoDiligencia(String tipoSituacaoSubDiligencia) {
		this.tipoSituacaoSubDiligencia = tipoSituacaoSubDiligencia;
	}
}
