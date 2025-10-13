package br.gov.capes.sucupira.minter_dinter.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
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
import javax.persistence.Transient;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeComArquivo;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;

/**
 * Entidade responsável pelas informações de proposta Minter/Dinter 
 * 
 * @author Breno Pessoa
 *
 */
@Entity
@Table(name = "proposta_minter_dinter", schema = "ppg_minter_dinter")
public class PropostaMinterDinter implements PersistDBLog,EntidadeComArquivo{

	public static final int ANO_PROJETO_ANTIGO = 2014;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_minter_dinter.sq_proposta_minter_dinter", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name = "id_proposta_minter_dinter")
	private long id;
	
	/** Indica o número da proposta */
	@Column( name = "nr_prop_minter_dinter", nullable = false)
	private long numeroProposta;
	
	/** Indica o ano da realização da proposta */
	@Column( name = "an_prop_minter_dinter", nullable = false)
	private long anoProposta;
	
	/** Representa o programa de pós-graduação associado a proposta Minter/Dinter */
	@ManyToOne
	@JoinColumn(name="id_programa", nullable = false)
	private Programa programa;
	
	/** Indica a Instituição de Enisno promotora */
	@ManyToOne
	@JoinColumn(name="id_ies_promotora", nullable = false)
	private InstituicaoEnsino iesPromotora;
	
	/** Indica a Instituição de Ensino receptora */
	@ManyToOne
	@JoinColumn(name="id_ies_receptora", nullable = true)
	private InstituicaoEnsino iesReceptora;
	
	/** Representa a situação de uma proposta Minter/Dinter */
	@ManyToOne
	@JoinColumn(name="id_situacao_prop_minter_dinter")
	private PropostaSituacaoMinterDinter situacao;

	/** Indica a data de cadastro de uma proposta Minter/Dinter */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_cadastro")
	private Date dataCadastro;

	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dataUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name = "ds_usuario_ultima_alteracao")
	private String usuarioUltimaAlteracao;
	
	/** Represnta o tipo de proposta Minter/Dinter */
	@ManyToOne
	@JoinColumn(name="id_tipo_minter_dinter", nullable = false)
	private TipoMinterDinter tipo;
	
	/** Representa uma lista de Documentos relacionados ao Minter/Dinter */
	@OneToMany(mappedBy = "proposta",cascade = CascadeType.ALL)
	private List<DocumentoMinterDinter> documentos;
	
	/** Representa uma lista de situação de proposta Minter/Dinter */
	@OneToMany(mappedBy = "proposta" , cascade = CascadeType.ALL)
	private List<PropostaSituacaoMinterDinter> historico;
	
	/** Indica a quantidade de vagas previstas */
	@Column(name="qt_vaga_prevista")
	private Long qtVagasPrevistas;
	
	/** Indica a quantidade de vagas de docentes previstas */
	@Column(name="qt_vaga_docente_prevista")
	private Long qtvagasDocentesPrevistas;
	
	/** Justificativa do projeto minter dinter */
	@Column(name="tx_justificativa")
	private String justificativaProjeto;
	
	/** Indica a relevância do projeto minter dinter */
	@Column(name="tx_relevancia")
	private String relevancia;
	
	/** Indica o impacto do projeto minter dinter */
	@Column(name="tx_impacto_projeto")
	private String impacto;
	
	/** Indica os objetivos e metas do projeto minter dinter */
	@Column(name="tx_objetivo_meta")
	private String objetivos;
	
	/** Indica os critérios e sistemática de seleção dos alunos */
	@Column(name="tx_criterio_selecao")
	private String criteriosSelecao;
	
	/** Planejamento do estágio obrigatório dos alunos junto ao programa promotor */
	@Column(name="tx_planejamento_estagio")
	private String planejamentoEstagio;
	
	/** Ações voltadas para a minimização dos riscos de endogenia na formação de mestres e doutores */
	@Column(name="tx_acao_minimizacao_endogenia")
	private String acoesMinimizacaoEndogenia;
	
	/** Indica se o projeto minter dinter fará uso de tecnologia */
	@Column(name="in_uso_tecnologia")
	private Boolean usoTecnologia;
	
	/** Descrição das tecnologias usadas no projeto minter dinter */
	@Column(name="tx_uso_tecnologia")
	private String dsUsoTecnologia;
	
	/** Planejamento básico de como serão efetuadas as atividades de orientação */
	@Column(name="tx_orientacao")
	private String orientacao;
	
	/** Cronograma do projeto minter dinter */
	@Column(name="tx_cronograma")
	private String cronograma;
	
	/** Indica o cargo/função do coordenador da IES receptoraa */
	@ManyToOne
	@JoinColumn(name="id_infraestrutura")
	private InfraestruturaMinterDinter infraestrutura;
	
	@ManyToOne
	@JoinColumn(name="id_calendario_evento")
	private CalendarioMinterDinter calendario;
	
	@Column(name="tx_justificativa_diligencia")
	private String justificativaDiligencia;
	
	@Lob
	@Column(name="tx_oferta", columnDefinition="CLOB")
	private String oferta;

    @Column(name = "tx_justificativa_cancelamento")
    private String justificativaCancelamento;
	
	/** Representa uma lista de Documentos removidos associados a proposta Minter/Dinter */
	@Transient
	private List<DocumentoMinterDinter> documentosRemovidos;
	
	/** Indica a situação anterior da proposta */
	@Transient
	private PropostaSituacaoMinterDinter situacaoAnterior;
	
	/** Representa o arquivo em anexo */
	@Transient
	private Arquivo arquivo;
	
	/** Indica a justificativa */
	@Transient
	private String justificativa;
	
	@Transient
	private List<Long> arquivosReconsideracao;
	
	/** Guarda as áreas de concentração do projeto minter/dinter */
	@Transient
	private List<AreaConcentracaoMinterDinter> areasConcentracao;
	
	@Transient
	private List<LinhaPesquisaMinterDinter> linhasPesquisa;
	
	@Transient
	private List<DocenteMinterDinter> docentesPromotora;
	
	@Transient
	private List<DocenteMinterDinter> docentesReceptora;
	
	@Transient
	private List<DisciplinaMinterDinter> disciplinas;
	
	@Transient
	private List<DocenteDisciplinaMinterDinter> docenteDisciplina;
	
	/** Guarda o Programa Minter/Dinter que foi criado com este projeto */
	@Transient
	private ProgramaMinterDinter programaCriado;
	
	/** Guarda os projetos solicitadas pelo programa promotor*/
	@Transient
	private List<PropostaMinterDinter> projetosPromotor;
	
	/** Guarda os projetos solicitadas pela instituição receptora*/
	@Transient
	private List<PropostaMinterDinter> projetosReceptor;
	
	/** Guarda os projetos implantados pelo programa promotor*/
	@Transient
	private List<ProgramaMinterDinter> programasPromotor;
	
	/** Guarda os projetos implantados pela instituição receptora*/
	@Transient
	private List<ProgramaMinterDinter> programasReceptor;
	
	@Transient
	private List<ProjetoMinterDinterAntigo> projetosAntigosPromotor;
	
	@Transient
	private List<ProjetoMinterDinterAntigo> projetosAntigosReceptora;
	
	@Transient
	private ProReitor proReitorPromotora;
	
	@Transient
	private ProReitor proReitorReceptora;
	
	@Transient
	private ProgramaInstituicaoEnsino programaIesPromotor;
	
	@Transient
	private CoordenadorMinterDinter coordenadorPromotora;
	
	@Transient
	private CoordenadorMinterDinter coordenadorReceptora;
	
	@Transient
	private int anoInicioFuncionamento;
	
	@Transient
	private Date dataRecomendacaoCurso;
	
	@Transient
	private DocumentoMinterDinter docDiligecia;
	
	@Transient
	private long idContextoClientela;
	
	@Transient
	private Date dataPublicacao;
	
	//05/12/24
	@Transient
	private boolean projetoAprovado;
	
	@Transient
	private String descricaoExecucao;

	
	/**
	 * Construtor
	 */
	public PropostaMinterDinter() {
		
	}
	
	public PropostaMinterDinter(long id) {
		this.id = id;
	}
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		programa = new Programa();
		programa.setAreaConhecimento(new AreaConhecimento());
		iesPromotora = new InstituicaoEnsino();
		iesReceptora = new InstituicaoEnsino();
		situacao = new PropostaSituacaoMinterDinter();
		tipo = new TipoMinterDinter();
	}
	
	public void inicializarListas(){
		areasConcentracao = new ArrayList<AreaConcentracaoMinterDinter>();
		linhasPesquisa = new ArrayList<LinhaPesquisaMinterDinter>();
		projetosPromotor = new ArrayList<PropostaMinterDinter>();
		projetosReceptor = new ArrayList<PropostaMinterDinter>();
		programasPromotor = new ArrayList<ProgramaMinterDinter>();
		programasReceptor = new ArrayList<ProgramaMinterDinter>();
		projetosAntigosPromotor = new ArrayList<ProjetoMinterDinterAntigo>();
		projetosAntigosReceptora = new ArrayList<ProjetoMinterDinterAntigo>();
	}
	
	/**
	 * Recupera o número da proposta e o ano da proposta
	 * 
	 * @return
	 */
	public String getNumeroAno(){
		return numeroProposta + "/" + anoProposta;
	}
	
	/**
	 * Retorna o programa associado a proposta
	 * 
	 * @return
	 */
	public String getDescricaoPrograma(){
		if(!ValidatorUtil.isEmpty(programa))
			return programa.getDescricao();
		else
			return "sem programa associado";
	}
	
	public String getdescricaoAnoNumIesReceptora(){
		String descricao = numeroProposta + " / " + anoProposta;
		if (!ValidatorUtil.isEmpty(iesReceptora) && iesReceptora.getNmPessoa() != null)
			descricao += " - " + iesReceptora.getNmPessoa();
		
		return descricao;
	}
	
	public String getdescricaoAnoNumIesPromotora(){
		String descricao = numeroProposta + " / " + anoProposta;
		if (!ValidatorUtil.isEmpty(iesPromotora) && iesPromotora.getNmPessoa() != null)
			descricao += " - " + iesPromotora.getNmPessoa();
		
		return descricao;
	}
	
	public boolean isAprovado(){
		return situacao.getTipo().getId() == TipoSituacaoProjeto.PROJETO_RECOMENDADO;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getNumeroProposta() {
		return numeroProposta;
	}

	public void setNumeroProposta(long numeroProposta) {
		this.numeroProposta = numeroProposta;
	}

	public long getAnoProposta() {
		return anoProposta;
	}

	public void setAnoProposta(long anoProposta) {
		this.anoProposta = anoProposta;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}
	
	public AreaAvaliacao getAreaAvaliacao(){
		return programa.getAreaConhecimento().getAreaAvaliacao();
	}

	public InstituicaoEnsino getIesPromotora() {
		return iesPromotora;
	}

	public void setIesPromotora(InstituicaoEnsino iesPromotora) {
		this.iesPromotora = iesPromotora;
	}

	public InstituicaoEnsino getIesReceptora() {
		return iesReceptora;
	}

	public void setIesReceptora(InstituicaoEnsino iesReceptora) {
		this.iesReceptora = iesReceptora;
	}

	public PropostaSituacaoMinterDinter getSituacao() {
		return situacao;
	}

	public void setSituacao(PropostaSituacaoMinterDinter situacao) {
		this.situacao = situacao;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
	}

	public Date getDhUltimaAlteracao() {
		return dataUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dataUltimaAlteracao) {
		this.dataUltimaAlteracao = dataUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return usuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String usuarioUltimaAlteracao) {
		this.usuarioUltimaAlteracao = usuarioUltimaAlteracao;
	}

	public List<DocumentoMinterDinter> getDocumentos() {
		return documentos;
	}

	public void setDocumentos(List<DocumentoMinterDinter> documentos) {
		this.documentos = documentos;
	}

	public List<PropostaSituacaoMinterDinter> getHistorico() {
		return historico;
	}

	public void setHistorico(List<PropostaSituacaoMinterDinter> historico) {
		this.historico = historico;
	}

	public PropostaSituacaoMinterDinter getSituacaoAnterior() {
		return situacaoAnterior;
	}

	public void setSituacaoAnterior(PropostaSituacaoMinterDinter situacaoAnterior) {
		this.situacaoAnterior = situacaoAnterior;
	}
	
	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public List<Long> getArquivosReconsideracao() {
		return arquivosReconsideracao;
	}

	public void setArquivosReconsideracao(List<Long> arquivosReconsideracao) {
		this.arquivosReconsideracao = arquivosReconsideracao;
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
		
		if(obj instanceof PropostaMinterDinter){
			if(this.getId() != 0)
				return ((PropostaMinterDinter)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public String getDescritorArquivo() {
		return getNumeroAno();
	}

	@Override
	public List<? extends EntidadeArquivo> getArquivos() {
		return documentos;
	}

	@Override
	public List<? extends EntidadeArquivo> getArquivosRemovidos() {
		return documentosRemovidos;
	}
	
	public boolean isResponderAnaliseTecnica(){
		return situacao.getId() == TipoSituacaoProjeto.EM_DILIGENCIA_TECNICA;
	}

	/**
	 * Verifica a situação de homologação da proposta
	 * 
	 * @return
	 */
	public boolean isHomologar(){
		
		if(situacaoAnterior == null)
			return false;

		boolean situacaoAtualEnviadaProReitoria = situacao.getTipo().getId() == TipoSituacaoProjeto.ENVIADA;
		boolean situacaoAnteriorEmDiligencia = situacao.getTipo().getId() == TipoSituacaoProjeto.EM_DILIGENCIA_TECNICA;
		
		return  situacaoAtualEnviadaProReitoria && situacaoAnteriorEmDiligencia;
		
	}

	public TipoMinterDinter getTipo() {
		return tipo;
	}

	public void setTipo(TipoMinterDinter tipo) {
		this.tipo = tipo;
	}

	public Long getQtVagasPrevistas() {
		return qtVagasPrevistas;
	}

	public void setQtVagasPrevistas(Long qtVagasPrevistas) {
		this.qtVagasPrevistas = qtVagasPrevistas;
	}

	public Long getQtvagasDocentesPrevistas() {
		return qtvagasDocentesPrevistas;
	}

	public void setQtvagasDocentesPrevistas(Long qtvagasDocentesPrevistas) {
		this.qtvagasDocentesPrevistas = qtvagasDocentesPrevistas;
	}

	public String getJustificativaProjeto() {
		return justificativaProjeto;
	}

	public void setJustificativaProjeto(String justificativaProjeto) {
		this.justificativaProjeto = justificativaProjeto;
	}

	public String getRelevancia() {
		return relevancia;
	}

	public void setRelevancia(String relevancia) {
		this.relevancia = relevancia;
	}

	public String getImpacto() {
		return impacto;
	}

	public void setImpacto(String impacto) {
		this.impacto = impacto;
	}

	public String getObjetivos() {
		return objetivos;
	}

	public void setObjetivos(String objetivos) {
		this.objetivos = objetivos;
	}

	public String getCriteriosSelecao() {
		return criteriosSelecao;
	}

	public void setCriteriosSelecao(String criteriosSelecao) {
		this.criteriosSelecao = criteriosSelecao;
	}

	public String getPlanejamentoEstagio() {
		return planejamentoEstagio;
	}

	public void setPlanejamentoEstagio(String planejamentoEstagio) {
		this.planejamentoEstagio = planejamentoEstagio;
	}

	public String getAcoesMinimizacaoEndogenia() {
		return acoesMinimizacaoEndogenia;
	}

	public void setAcoesMinimizacaoEndogenia(String acoesMinimizacaoEndogenia) {
		this.acoesMinimizacaoEndogenia = acoesMinimizacaoEndogenia;
	}

	public Boolean isUsoTecnologia() {
		return usoTecnologia;
	}

	public void setUsoTecnologia(Boolean usoTecnologia) {
		this.usoTecnologia = usoTecnologia;
	}

	public String getDsUsoTecnologia() {
		return dsUsoTecnologia;
	}

	public void setDsUsoTecnologia(String dsUsoTecnologia) {
		this.dsUsoTecnologia = dsUsoTecnologia;
	}

	public String getOrientacao() {
		return orientacao;
	}

	public void setOrientacao(String orientacao) {
		this.orientacao = orientacao;
	}

	public String getCronograma() {
		return cronograma;
	}

	public void setCronograma(String cronograma) {
		this.cronograma = cronograma;
	}

	public List<DocumentoMinterDinter> getDocumentosRemovidos() {
		return documentosRemovidos;
	}

	public void setDocumentosRemovidos(
			List<DocumentoMinterDinter> documentosRemovidos) {
		this.documentosRemovidos = documentosRemovidos;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}
	
	/**
	 * Indica se o projeto minter/dinter é internacional
	 * @return
	 */
	public boolean isInternacional(){
		return (this.getTipo().getId() == TipoMinterDinter.MINTER_INTERNACIONAL 
				|| this.getTipo().getId() == TipoMinterDinter.DINTER_INTERNACIONAL
					|| this.getTipo().getId() == TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL
						|| this.getTipo().getId() == TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL
							|| this.getTipo().getId() == TipoMinterDinter.PCI_DINTER_INTERNACIONAL
								|| this.getTipo().getId() == TipoMinterDinter.PCI_MINTER_INTERNACIONAL);
	}

	public InfraestruturaMinterDinter getInfraestrutura() {
		return infraestrutura;
	}

	public void setInfraestrutura(InfraestruturaMinterDinter infraestrutura) {
		this.infraestrutura = infraestrutura;
	}

	public List<AreaConcentracaoMinterDinter> getAreasConcentracao() {
		return areasConcentracao;
	}

	public void setAreasConcentracao(
			List<AreaConcentracaoMinterDinter> areasConcentracao) {
		this.areasConcentracao = areasConcentracao;
	}
	
	public boolean isPodeRemover(){
		return (getSituacao() != null && getSituacao().getTipo() != null && getSituacao().getTipo().getId() == TipoSituacaoProjeto.PROJETO_CRIADO);
	}

	public CalendarioMinterDinter getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioMinterDinter calendario) {
		this.calendario = calendario;
	}

	public Boolean getUsoTecnologia() {
		return usoTecnologia;
	}
	
	public boolean isProjetoAntigo(){
		return (anoProposta <= ANO_PROJETO_ANTIGO);
	}

	public ProgramaMinterDinter getProgramaCriado() {
		return programaCriado;
	}

	public void setProgramaCriado(ProgramaMinterDinter programaCriado) {
		this.programaCriado = programaCriado;
	}

	public List<PropostaMinterDinter> getProjetosPromotor() {
		return projetosPromotor;
	}

	public void setProjetosPromotor(List<PropostaMinterDinter> projetosPromotor) {
		this.projetosPromotor = projetosPromotor;
	}

	public List<PropostaMinterDinter> getProjetosReceptor() {
		return projetosReceptor;
	}

	public void setProjetosReceptor(List<PropostaMinterDinter> projetosReceptor) {
		this.projetosReceptor = projetosReceptor;
	}

	public List<ProgramaMinterDinter> getProgramasPromotor() {
		return programasPromotor;
	}

	public void setProgramasPromotor(List<ProgramaMinterDinter> programasPromotor) {
		this.programasPromotor = programasPromotor;
	}

	public List<ProgramaMinterDinter> getProgramasReceptor() {
		return programasReceptor;
	}

	public void setProgramasReceptor(List<ProgramaMinterDinter> programasReceptor) {
		this.programasReceptor = programasReceptor;
	}

	public List<ProjetoMinterDinterAntigo> getProjetosAntigosPromotor() {
		return projetosAntigosPromotor;
	}

	public void setProjetosAntigosPromotor(
			List<ProjetoMinterDinterAntigo> projetosAntigosPromotor) {
		this.projetosAntigosPromotor = projetosAntigosPromotor;
	}

	public List<ProjetoMinterDinterAntigo> getProjetosAntigosReceptora() {
		return projetosAntigosReceptora;
	}

	public void setProjetosAntigosReceptora(
			List<ProjetoMinterDinterAntigo> projetosAntigosReceptora) {
		this.projetosAntigosReceptora = projetosAntigosReceptora;
	}

	public ProReitor getProReitorPromotora() {
		return proReitorPromotora;
	}

	public void setProReitorPromotora(ProReitor proReitorPromotora) {
		this.proReitorPromotora = proReitorPromotora;
	}

	public ProReitor getProReitorReceptora() {
		return proReitorReceptora;
	}

	public void setProReitorReceptora(ProReitor proReitorReceptora) {
		this.proReitorReceptora = proReitorReceptora;
	}

	public List<LinhaPesquisaMinterDinter> getLinhasPesquisa() {
		return linhasPesquisa;
	}

	public void setLinhasPesquisa(List<LinhaPesquisaMinterDinter> linhasPesquisa) {
		this.linhasPesquisa = linhasPesquisa;
	}

	public List<DocenteMinterDinter> getDocentesPromotora() {
		return docentesPromotora;
	}

	public void setDocentesPromotora(List<DocenteMinterDinter> docentesPromotora) {
		this.docentesPromotora = docentesPromotora;
	}

	public List<DocenteMinterDinter> getDocentesReceptora() {
		return docentesReceptora;
	}

	public void setDocentesReceptora(List<DocenteMinterDinter> docentesReceptora) {
		this.docentesReceptora = docentesReceptora;
	}

	public List<DisciplinaMinterDinter> getDisciplinas() {
		return disciplinas;
	}

	public void setDisciplinas(List<DisciplinaMinterDinter> disciplinas) {
		this.disciplinas = disciplinas;
	}

	public List<DocenteDisciplinaMinterDinter> getDocenteDisciplina() {
		return docenteDisciplina;
	}

	public void setDocenteDisciplina(
			List<DocenteDisciplinaMinterDinter> docenteDisciplina) {
		this.docenteDisciplina = docenteDisciplina;
	}
	
	public boolean isPossuiPromotor(){
		return ValidatorUtil.isNotEmpty(projetosPromotor);
	}
	
	public boolean isPossuiReceptor(){
		return ValidatorUtil.isNotEmpty(projetosReceptor);
	}

	public ProgramaInstituicaoEnsino getProgramaIesPromotor() {
		return programaIesPromotor;
	}

	public void setProgramaIesPromotor(ProgramaInstituicaoEnsino programaIesPromotor) {
		this.programaIesPromotor = programaIesPromotor;
	}

	public CoordenadorMinterDinter getCoordenadorPromotora() {
		return coordenadorPromotora;
	}

	public void setCoordenadorPromotora(CoordenadorMinterDinter coordenadorPromotora) {
		this.coordenadorPromotora = coordenadorPromotora;
	}

	public CoordenadorMinterDinter getCoordenadorReceptora() {
		return coordenadorReceptora;
	}

	public void setCoordenadorReceptora(CoordenadorMinterDinter coordenadorReceptora) {
		this.coordenadorReceptora = coordenadorReceptora;
	}

	public int getAnoInicioFuncionamento() {
		return anoInicioFuncionamento;
	}

	public void setAnoInicioFuncionamento(int anoInicioFuncionamento) {
		this.anoInicioFuncionamento = anoInicioFuncionamento;
	}

	public Date getDataRecomendacaoCurso() {
		return dataRecomendacaoCurso;
	}

	public void setDataRecomendacaoCurso(Date dataRecomendacaoCurso) {
		this.dataRecomendacaoCurso = dataRecomendacaoCurso;
	}

	public String getJustificativaDiligencia() {
		return justificativaDiligencia;
	}

	public void setJustificativaDiligencia(String justificativaDiligencia) {
		this.justificativaDiligencia = justificativaDiligencia;
	}

	public DocumentoMinterDinter getDocDiligecia() {
		return docDiligecia;
	}

	public void setDocDiligecia(DocumentoMinterDinter docDiligecia) {
		this.docDiligecia = docDiligecia;
	}

	public long getIdContextoClientela() {
		return idContextoClientela;
	}

	public void setIdContextoClientela(long idContextoClientela) {
		this.idContextoClientela = idContextoClientela;
	}
	
	public Date getDataPublicacao() {
		return dataPublicacao;
	}

	public void setDataPublicacao(Date dataPublicacao) {
		this.dataPublicacao = dataPublicacao;
	}

	public boolean isProjetoAprovado() {
		return projetoAprovado;
	}

	public void setProjetoAprovado(boolean projetoAprovado) {
		this.projetoAprovado = projetoAprovado;
	}

	public String getDescricaoExecucao() {
		return descricaoExecucao;
	}

	public void setDescricaoExecucao(String descricaoExecucao) {
		this.descricaoExecucao = descricaoExecucao;
	}

	public String getOferta() {
		return oferta;
	}

	public void setOferta(String oferta) {
		this.oferta = oferta;
	}


    public String getJustificativaCancelamento() {
        return justificativaCancelamento;
    }

    public void setJustificativaCancelamento(String justificativaCancelamento) {
        this.justificativaCancelamento = justificativaCancelamento;
    }
	
}
