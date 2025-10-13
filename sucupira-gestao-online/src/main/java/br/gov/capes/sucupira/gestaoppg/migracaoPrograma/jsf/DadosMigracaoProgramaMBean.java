package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.jsf;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ConversationScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoRelevanteDao;
import br.gov.capes.sucupira.coletaonline.dao.ProgramaFinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TurmaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.curso.dao.CursoConceitoDao;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.DadosMigradosDto;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.TipoMigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.negocio.MigracaoProgramaValidador;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.TabButtonMBean;

@Named
@ConversationScoped
public class DadosMigracaoProgramaMBean extends SucupiraMBean implements Serializable, TabButtonMBean{
	
	private static final String FORM = "/gestaoppg/migracaoPrograma/formDadosMigracao";
	
	private Date dataCorte;
	
	private ProgramaInstituicaoEnsino programaIesOrigem;
	
	private List<Curso> cursosOrigem;
	
	private Curso cursoOrigem;
	
	private InstituicaoEnsino iesDestino;
	
	private Programa programaDestino;
	
	private Map<GrauAcademico, String> conceitosDestino;
	
	private boolean migraPropostaPrograma;
	
	private boolean migraAreaConcentracao;
	
	private boolean migraLinhaPesquisa;
	
	private boolean migraFinanciadores;
	
	private boolean migraProjetoPesquisa;
	
	private boolean migraDisciplina;
	
	private boolean migraTurma;
	
	private boolean migraDocente;
	
	private boolean migraDiscente;
	
	private boolean migraParticipante;
	
	private boolean migraProducao;
	
	private boolean migraProducaoRelevante;
	
	private boolean migraTrabalhoConclusao;

	private boolean checkTodosDiscentes;

	private boolean checkTodosDocentes;

	private Map<AreaConcentracaoPrograma,Boolean> areasConcentracaoMarcadas;
	
	private Map<LinhaPesquisa,Boolean> linhasPesquisaMarcadas;
	
	private Map<ProgramaFinanciador,Boolean> financiadoresMarcados;
	
	private Map<FormularioMetadadoPrograma,Boolean> formulariosMarcados;
	
	private Map<ProjetoPesquisa,Boolean> projetosPesquisaMarcados;
	
	private Map<Disciplina,Boolean> disciplinasMarcadas;
	
	private Map<Turma,Boolean> turmasMarcadas;
	
	private Map<Docente,Boolean> docentesMarcados;
	
	private Map<Discente,Boolean> discentesMarcados;
	
	private Map<ParticipanteProgramaIes,Boolean> participantesMarcados;
	
	private Map<Producao,Boolean> producoesMarcadas;
	
	private Map<ProducaoRelevante,Boolean> producoesRelevantesMarcadas;
	
	private Map<TrabalhoConclusao,Boolean> trabalhosConclusaoMarcados;
	
	private List<AreaConcentracaoPrograma> areasConcentracao;
	
	private List<LinhaPesquisa> linhasPesquisa;
	
	private List<ProgramaFinanciador> financiadores;
	
	private List<FormularioMetadadoPrograma> formularios;
	
	private List<ProjetoPesquisa> projetosPesquisa;
	
	private List<Disciplina> disciplinas;
	
	private List<Turma> turmas;
	
	private List<Docente> docentes;
	
	private List<Discente> discentes;
	
	private List<ParticipanteProgramaIes> participantes;
	
	private List<Producao> producoes;
	
	private List<ProducaoRelevante> producoesRelevantes;
	
	private List<TrabalhoConclusao> trabalhosConclusao;
	
	private Map<Class<? extends PersistDBLog>,String> idFormulario;
	
	private DadosMigradosDto dadosMigrados;
	
	@Inject
	private ControladorMigracaoProgramaMBean controlador;
	
	@Inject
	private MigracaoProgramaValidador validador;
	
	@Inject
	private ControladorPaginacaoListagem paginacaoArea;
	
	@Inject
	private ControladorPaginacaoListagem paginacaoLinha;
	
	@Inject
	private ControladorPaginacaoListagem paginacaoFinaciador;
	
	@Inject
	private ControladorPaginacaoListagem paginacaoFormulario;
	
	@Inject
	private ControladorPaginacaoListagem paginacaoProjeto;
	
	@Inject
	private ControladorPaginacaoListagem paginacaoDisciplina;
	
	@Inject
	private ControladorPaginacaoListagem paginacaoTurma;
	
	@Inject
	private ControladorPaginacaoListagem paginacaoDocente;
	
	@Inject
	private ControladorPaginacaoListagem paginacaoDiscente;
	
	@Inject
	private ControladorPaginacaoListagem paginacaoParticipante;
	
	@Inject
	private ControladorPaginacaoListagem paginacaoProducao;
	
	@Inject
	private ControladorPaginacaoListagem paginacaoRelevantes;
	
	@Inject
	private ControladorPaginacaoListagem paginacaoTrabalho;
	
	@PostConstruct
	public void inicia() throws Exception{
		iniciarConversacao();
		reset();
	}
	
	private void reset() throws NegocioException {

		idFormulario = new HashMap<>();
		idFormulario.put(AreaConcentracaoPrograma.class, "form:areasConcentracao");
		idFormulario.put(LinhaPesquisa.class, "form:linhasPesquisa");
		idFormulario.put(ProgramaFinanciador.class, "form:financiadores");
		idFormulario.put(FormularioMetadadoPrograma.class, "form:formularios");
		idFormulario.put(ProjetoPesquisa.class, "form:projetosPesquisa");
		idFormulario.put(Disciplina.class, "form:disciplinas");
		idFormulario.put(Turma.class, "form:turmas");
		idFormulario.put(Docente.class, "form:docentes");
		idFormulario.put(Discente.class, "form:discentes");
		idFormulario.put(ParticipanteProgramaIes.class, "form:participantes");
		idFormulario.put(Producao.class, "form:producoes");
		idFormulario.put(ProducaoRelevante.class, "form:relevantes");
		idFormulario.put(TrabalhoConclusao.class, "form:trabalhosConclusao");
		
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getDataReferencia()))
			dataCorte = controlador.getObj().getDataReferencia();
		else
			dataCorte = CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual());
		
		programaIesOrigem = getDao(ProgramaInstituicaoEnsinoDao.class).findByProgramaIntituicaoEnsino(controlador.getObj().getIesOrigem().getId(), 
				controlador.getObj().getProgramaOrigem().getId());
		cursosOrigem = getDao(CursoDao.class).findAtivosByPrograma(controlador.getObj().getProgramaOrigem().getId(), false);
		
		Map<Curso,CursoConceito> conceitos = getDao(CursoConceitoDao.class).findByCurso(SucupiraUtil.getIdsObjetos(cursosOrigem));
		for (Curso c : cursosOrigem){
			if (conceitos.containsKey(c))
				c.setCursoConceito(conceitos.get(c));
		}
		programaIesOrigem.getPrograma().setCursos(cursosOrigem);
		
		iesDestino = getDao(InstituicaoEnsinoDao.class).findByIdInstituicaoEnsino(controlador.getObj().getIesDestino().getId());
		
		if (controlador.getObj().getTipo() == TipoMigracaoPrograma.DESMEMBRAMENTO)
			cursoOrigem = getDao(CursoDao.class).findById(controlador.getObj().getCursoOrigem().getId());
		else if (controlador.getObj().getTipo() == TipoMigracaoPrograma.FUSAO){
			programaDestino = getDao(ProgramaDao.class).findById(controlador.getObj().getProgramaDestino().getId());
			programaDestino.setCursos(getDao(CursoDao.class).findAtivosByPrograma(programaDestino.getId(), true));
			
			Map<Curso,CursoConceito> conceitosDestino = getDao(CursoConceitoDao.class).findByCurso(SucupiraUtil.getIdsObjetos(programaDestino.getCursos()));
			for (Curso c : programaDestino.getCursos()){
				if (conceitosDestino.containsKey(c)){
					c.setCursoConceito(conceitosDestino.get(c));
				}
			}
			
			this.conceitosDestino = new HashMap<>();
			if (ValidatorUtil.isEmpty(controlador.getObj().getConceitos())){
				for (Curso c : programaDestino.getCursos()){
					if (conceitosDestino.containsKey(c)){
						this.conceitosDestino.put(c.getGrauAcademico(), String.valueOf(c.getId()));
					}
				}
			} else {
				for (Entry<GrauAcademico, Curso> pares : controlador.getObj().getConceitos().entrySet())
					this.conceitosDestino.put(pares.getKey(), String.valueOf(pares.getValue().getId()));
			}
		}
		
		areasConcentracao = new ArrayList<>();
		linhasPesquisa = new ArrayList<>();
		financiadores = new ArrayList<>();
		formularios = new ArrayList<>();
		projetosPesquisa = new ArrayList<>();
		disciplinas = new ArrayList<>();
		turmas = new ArrayList<>();
		docentes = new ArrayList<>();
		discentes = new ArrayList<>();
		participantes = new ArrayList<>();
		producoes = new ArrayList<>();
		producoesRelevantes = new ArrayList<>();
		trabalhosConclusao = new ArrayList<>();
		
		areasConcentracaoMarcadas = new HashMap<>();
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getAreasConcentracao())){
			migraAreaConcentracao = true;
			carregaAreaConcentracao();
			for (AreaConcentracaoPrograma area : controlador.getObj().getAreasConcentracao())
				areasConcentracaoMarcadas.put(area, Boolean.TRUE);
		}
		
		linhasPesquisaMarcadas = new HashMap<>();
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getLinhasPesquisa())){
			migraLinhaPesquisa = true;
			carregaLinhaPesquisa();
			for (LinhaPesquisa linha : controlador.getObj().getLinhasPesquisa())
				linhasPesquisaMarcadas.put(linha, Boolean.TRUE);
		}
		
		financiadoresMarcados = new HashMap<>();
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getFinanciadores())){
			migraFinanciadores = true;
			carregaFinanciadores();
			for (ProgramaFinanciador financiador : controlador.getObj().getFinanciadores())
				financiadoresMarcados.put(financiador, Boolean.TRUE);
		}
		
		formulariosMarcados = new HashMap<>();
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getFormularios())){
			migraPropostaPrograma = true;
			carregaPropostaPrograma();
			for (FormularioMetadadoPrograma form : controlador.getObj().getFormularios())
				formulariosMarcados.put(form, Boolean.TRUE);
		}
			
		projetosPesquisaMarcados = new HashMap<>();
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getProjetosPesquisa())){
			migraProjetoPesquisa = true;
			carregaProjetosPesquisa();
			for (ProjetoPesquisa projeto : controlador.getObj().getProjetosPesquisa()){
				projetosPesquisaMarcados.put(projeto, Boolean.TRUE);
			}
		}
		
		disciplinasMarcadas = new HashMap<>();
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getDisciplinas())){
			migraDisciplina = true;
			carregaDisciplinas();
			for (Disciplina disciplina : controlador.getObj().getDisciplinas()){
				disciplinasMarcadas.put(disciplina, Boolean.TRUE);
			}
		}
		
		turmasMarcadas = new HashMap<>();
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getTurmas())){
			migraTurma = true;
			carregaTurmas();
			for (Turma turma : controlador.getObj().getTurmas()){
				turmasMarcadas.put(turma, Boolean.TRUE);
			}
		}
		
		docentesMarcados = new HashMap<>();
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getDocentes())){
			migraDocente = true;
			carregaDocentes();
			for (Docente docente : controlador.getObj().getDocentes()){
				docentesMarcados.put(docente, Boolean.TRUE);
			}
		}
			
		discentesMarcados = new HashMap<>();
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getDiscentes())){
			migraDiscente = true;
			carregaDiscentes();
			for (Discente discente : controlador.getObj().getDiscentes()){
				discentesMarcados.put(discente, Boolean.TRUE);
			}
		}
		
		participantesMarcados = new HashMap<>();
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getParticipantes())){
			migraParticipante = true;
			carregaParticipantes();
			for (ParticipanteProgramaIes participante : controlador.getObj().getParticipantes()){
				participantesMarcados.put(participante, Boolean.TRUE);
			}
		}
		
		producoesMarcadas = new HashMap<>();
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getProducoes())){
			migraProducao = true;
			carregaProducoes();
			for (Producao producao : controlador.getObj().getProducoes()){
				producoesMarcadas.put(producao, Boolean.TRUE);
			}
		}
		
		producoesRelevantesMarcadas = new HashMap<>();
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getProducoesRelevantes())){
			migraProducaoRelevante = true;
			carregaProducoesRelevantes();
			for (ProducaoRelevante relevante : controlador.getObj().getProducoesRelevantes()){
				producoesRelevantesMarcadas.put(relevante, Boolean.TRUE);
			}
		}
		
		trabalhosConclusaoMarcados = new HashMap<>();
		if (ValidatorUtil.isNotEmpty(controlador.getObj().getTrabalhosConclusao())){
			migraTrabalhoConclusao = true;
			carregaTrabalhosConclusao();
			for (TrabalhoConclusao trabalho : controlador.getObj().getTrabalhosConclusao()){
				trabalhosConclusaoMarcados.put(trabalho, Boolean.TRUE);
			}
		}
		
		if (ValidatorUtil.isNotEmpty(controlador.getObj()))
			dadosMigrados = MigracaoProgramaHelper.StringToDadosMigracaoDto(controlador.getObj().getDetalheMigracao());
		
	}
	
	public void carregaDadosPrograma(){
		if (migraAreaConcentracao)
			carregaAreaConcentracao();
		
		if (migraLinhaPesquisa)
			carregaLinhaPesquisa();
		
		if (migraPropostaPrograma)
			carregaPropostaPrograma();
		
		if (migraFinanciadores)
			carregaFinanciadores();
		
		if (migraProjetoPesquisa)
			carregaProjetosPesquisa();
		
		if (migraDisciplina)
			carregaDisciplinas();
		
		if (migraTurma)
			carregaTurmas();
		
		if (migraPropostaPrograma)
			carregaPropostaPrograma();
		
		if (migraDocente)
			carregaDocentes();
		
		if (migraDiscente)
			carregaDiscentes();
		
		if (migraParticipante)
			carregaParticipantes();
		
		if (migraProducao)
			carregaProducoes();
		
		if (migraProducaoRelevante)
			carregaProducoesRelevantes();
		
		if (migraTrabalhoConclusao)
			carregaTrabalhosConclusao();
	}
	
	public void carregaAreaConcentracao(){
		areasConcentracao.clear();
		areasConcentracaoMarcadas = new HashMap<>();
		
		if (migraAreaConcentracao){
			paginacaoArea.setPaginacao(new PaginacaoListagem(1));
			getConsultaArea();
		}
	}

	public void getConsultaArea() {
		areasConcentracao = getDao(AreaConcentracaoProgramaDao.class).findByProgramaPeriodo(programaIesOrigem.getPrograma().getId(), dataCorte, paginacaoArea.getPaginacao());
	}
	
	public void carregaLinhaPesquisa(){
		linhasPesquisa.clear();
		linhasPesquisaMarcadas = new HashMap<>();
		
		if (migraLinhaPesquisa){
			paginacaoLinha.setPaginacao(new PaginacaoListagem(1));
			getConsultaLinha();
		}
	}

	public void getConsultaLinha() {
		linhasPesquisa = getDao(LinhaPesquisaDao.class).findByProgramaPeriodo(programaIesOrigem.getPrograma().getId(), dataCorte, paginacaoLinha.getPaginacao());
	}
	
	public void carregaPropostaPrograma(){
		formularios.clear();
		formulariosMarcados = new HashMap<>();
		
		if (migraPropostaPrograma){
			paginacaoFormulario.setPaginacao(new PaginacaoListagem(1));
			getConsultaFormulario();
		}
	}

	public void getConsultaFormulario() {
		formularios = getDao(FormularioMetadadoProgramaDao.class).findByPrograma(programaIesOrigem.getPrograma().getId(),paginacaoFormulario.getPaginacao());
	}
	
	public void carregaFinanciadores(){
		financiadores.clear();
		financiadoresMarcados = new HashMap<>();
		
		if (migraFinanciadores){
			paginacaoFinaciador.setPaginacao(new PaginacaoListagem(1));
			getConsultaFinanciador();
		}
	}

	public void getConsultaFinanciador() {
		financiadores = getDao(ProgramaFinanciadorDao.class).findByProgramaPeriodo(programaIesOrigem.getPrograma().getId(), dataCorte, paginacaoFinaciador.getPaginacao());
	}
	
	public void carregaProjetosPesquisa(){
		projetosPesquisa.clear();
		projetosPesquisaMarcados = new HashMap<>();
		
		if (migraProjetoPesquisa){
			paginacaoProjeto.setPaginacao(new PaginacaoListagem(1));
			getConsultaProjeto();
		}
	}

	public void getConsultaProjeto() {
		projetosPesquisa = getDao(ProjetoPesquisaDao.class).findByProgramaDataSituacao(programaIesOrigem.getPrograma().getId(), dataCorte, false, paginacaoProjeto.getPaginacao());
	}
	
	public void carregaDisciplinas(){
		disciplinas.clear();
		disciplinasMarcadas = new HashMap<>();
		
		if (migraDisciplina){
			paginacaoDisciplina.setPaginacao(new PaginacaoListagem(1));
			getConsultaDisciplina();
		}
	}

	public void getConsultaDisciplina() {
		disciplinas = getDao(DisciplinaDao.class).findByProgramaPeriodo(programaIesOrigem.getPrograma().getId(), dataCorte, paginacaoDisciplina.getPaginacao());
	}
	
	public void carregaTurmas(){
		turmas.clear();
		turmasMarcadas = new HashMap<>();
		
		if (migraTurma){
			paginacaoTurma.setPaginacao(new PaginacaoListagem(1));
			getConsultaTurma();
		}
	}

	public void getConsultaTurma() {
		turmas = getDao(TurmaDao.class).findByProgramaPeriodo(programaIesOrigem.getPrograma().getId(), dataCorte, paginacaoTurma.getPaginacao());
	}
	
	public void carregaDocentes(){
		docentes.clear();
		docentesMarcados = new HashMap<>();

		if (migraDocente){
			paginacaoDocente.setPaginacao(new PaginacaoListagem(1));
			getConsultaDocente();
		}
	}

	public void getConsultaDocente() {
		docentes = getDao(DocenteDao.class).findByProgramaPeriodo(programaIesOrigem.getPrograma().getId(), dataCorte, paginacaoDocente.getPaginacao());
	}
	
	public void carregaDiscentes(){
		discentes.clear();
		discentesMarcados = new HashMap<>();
		
		if (migraDiscente){
			paginacaoDiscente.setPaginacao(new PaginacaoListagem(1));
			getConsultaDiscente();
		}
	}

	public void gerenciaSelecaoTodosDiscentes() {
		for (Discente discente : discentes) {
			if (!isDiscenteMigrado(discente.getId())) {
				discentesMarcados.put(discente, checkTodosDiscentes);
			}
		}
	}

	public void gerenciaSelecaoTodosDocentes() {
		for (Docente docente : docentes) {
			if (!isDocenteMigrado(docente.getId())) {
				docentesMarcados.put(docente, checkTodosDocentes);
			}
		}
	}

	public void getConsultaDiscente() {
		discentes = getDao(DiscenteDao.class).findByProgramaDataSituacao(programaIesOrigem.getPrograma().getId(), dataCorte, paginacaoDiscente.getPaginacao());
	}
	
	public void carregaParticipantes(){
		participantes.clear();
		participantesMarcados = new HashMap<>();
		
		if (migraParticipante){
			paginacaoParticipante.setPaginacao(new PaginacaoListagem(1));
			getConsultaParticipante();
		}
	}

	public void getConsultaParticipante() {
		participantes = getDao(ParticipanteExternoDao.class).findByProgramaPeriodo(programaIesOrigem.getPrograma().getId(), dataCorte, paginacaoParticipante.getPaginacao());
		
		Collections.sort(participantes, new Comparator<ParticipanteProgramaIes>(){
			public int compare(ParticipanteProgramaIes o1, ParticipanteProgramaIes o2) {
				return o1.getPessoa().getNmPessoa().compareToIgnoreCase(o2.getPessoa().getNmPessoa());
			}
		});
	}
	
	public void carregaProducoes(){
		producoes.clear();
		producoesMarcadas = new HashMap<>();
		
		if (migraProducao){
			paginacaoProducao.setPaginacao(new PaginacaoListagem(1));
			getConsultaProducao();
		}
	}

	public void getConsultaProducao() {
		producoes = getDao(ProducaoDao.class).findByProgramaDataProducao(programaIesOrigem.getPrograma().getId(), dataCorte, false, paginacaoProducao.getPaginacao());
	}
	
	public void carregaProducoesRelevantes(){
		producoesRelevantes.clear();
		producoesRelevantesMarcadas = new HashMap<>();
		
		if (migraProducaoRelevante){
			paginacaoRelevantes.setPaginacao(new PaginacaoListagem(1));
			getConsultaRelevante();
		}
	}

	public void getConsultaRelevante() {
		producoesRelevantes = getDao(ProducaoRelevanteDao.class).findByProgramaDataProducao(programaIesOrigem.getPrograma().getId(), dataCorte, paginacaoRelevantes.getPaginacao());
	}
	
	public void carregaTrabalhosConclusao(){
		trabalhosConclusao.clear();
		trabalhosConclusaoMarcados = new HashMap<>();
		
		if (migraTrabalhoConclusao){
			paginacaoTrabalho.setPaginacao(new PaginacaoListagem(1));
			getConsultaTrabalho();
		}
	}

	public void getConsultaTrabalho() {
		trabalhosConclusao = getDao(TrabalhoConclusaoDao.class).findByProgramaDataProducao(programaIesOrigem.getPrograma().getId(), dataCorte, false, paginacaoTrabalho.getPaginacao());
	}
	
	public boolean valida() {
		
		List<Docente> docentesSelecionados = getDocentesSelecionados();
		
		List<ParticipanteProgramaIes> participantesSelecionados = getParticipantesSelecionados();
		List<Discente> discentesSelecionados = getDiscentesSelecionados();
		List<AreaConcentracaoPrograma> areasSelecionadas = getAreasConcentracaoSelecionadas();
		List<LinhaPesquisa> linhasSelecionadas = getLinhasPesquisaSelecionados();
		List<ProgramaFinanciador> financiadoresSelecionadas = getFinanciadoresSelecionados();
		List<ProjetoPesquisa> projetosSelecionados = getProjetosPesquisaSelecionados();
		List<Disciplina> disciplinasSelecionadas = getDisciplinasSelecionadas();
		List<Turma> turmasSelecionadas = getTurmasSelecionadas();
		List<Producao> producoesSelecionadas = getProducoesSelecionadas();
		List<ProducaoRelevante> relevantesSelecionadas = getProducoesRelevantesSelecionadas();
		List<TrabalhoConclusao> trabalhosSelecionados = getTrabalhosConclusaoSelecionados();

		List<RelacionamentoPessoa> relacionamentos = MigracaoProgramaHelper.getRelacionamentosSelecionados(discentesSelecionados, docentesSelecionados, participantesSelecionados);
		
		Map<Class<? extends PersistDBLog>, ListaMensagens> errosDados = new HashMap<>();
		if (migraLinhaPesquisa)
			errosDados.put(LinhaPesquisa.class,validador.validaLinhaPesquisa(linhasSelecionadas, areasSelecionadas));
		
		if (migraProjetoPesquisa) 
			errosDados.put(ProjetoPesquisa.class, validador.validaProjetoPesquisa(projetosSelecionados, linhasSelecionadas, 
					financiadoresSelecionadas, relacionamentos, discentesSelecionados));
		
		if (migraTurma)
			errosDados.put(Turma.class,validador.validaTurma(turmasSelecionadas, disciplinasSelecionadas, relacionamentos));
		
		if (migraDisciplina)
			errosDados.put(Disciplina.class,validador.validaDisciplina(disciplinasSelecionadas, areasSelecionadas));
		
		if (migraDiscente)
			errosDados.put(Discente.class,validador.validaDiscente(discentesSelecionados, trabalhosSelecionados));
		
		if (migraProducao)
			errosDados.put(Producao.class,validador.validaProducao(producoesSelecionadas, areasSelecionadas, 
					linhasSelecionadas, projetosSelecionados, relacionamentos));
		
		if (migraProducaoRelevante)
			errosDados.put(ProducaoRelevante.class,validador.validaProducaoRelevante(relevantesSelecionadas, areasSelecionadas, 
					linhasSelecionadas, projetosSelecionados, relacionamentos));
		
		if (migraTrabalhoConclusao)
			errosDados.put(TrabalhoConclusao.class,validador.validaTrabalhoConclusao(trabalhosSelecionados, areasSelecionadas, 
					linhasSelecionadas, projetosSelecionados, financiadoresSelecionadas, relacionamentos));
		
		FacesContext fc = FacesContext.getCurrentInstance();
		for (Entry<Class<? extends PersistDBLog>,ListaMensagens> pares : errosDados.entrySet()){
			
			if (idFormulario.containsKey(pares.getKey())){
				String id = idFormulario.get(pares.getKey());
				for (FacesMessage fm : pares.getValue().iterator()){
					fc.addMessage(id, fm);
				}
			}
			
		}
		
		if (!fc.getMessageList().isEmpty())
			return false;
			
		return true;
	}

	/**
	 * @return
	 */
	private List<FormularioMetadadoPrograma> getFormulariosSelecionados() {
		List<FormularioMetadadoPrograma> formulariosSelecionados = new ArrayList<>();
		if (migraPropostaPrograma)
			for (Entry<FormularioMetadadoPrograma,Boolean> pares : formulariosMarcados.entrySet()){
				if (pares.getValue()){
					formulariosSelecionados.add(pares.getKey());
				}
			}
		return formulariosSelecionados;
	}
	
	/**
	 * @return
	 */
	private List<TrabalhoConclusao> getTrabalhosConclusaoSelecionados() {
		List<TrabalhoConclusao> trabalhosSelecionados = new ArrayList<>();
		if (migraTrabalhoConclusao)
			for (Entry<TrabalhoConclusao,Boolean> pares : trabalhosConclusaoMarcados.entrySet()){
				if (pares.getValue()){
					trabalhosSelecionados.add(pares.getKey());
				}
			}
		return trabalhosSelecionados;
	}

	/**
	 * @return
	 */
	private List<ProducaoRelevante> getProducoesRelevantesSelecionadas() {
		List<ProducaoRelevante> relevantesSelecionadas = new ArrayList<>();
		if (migraProducaoRelevante)
			for (Entry<ProducaoRelevante,Boolean> pares : producoesRelevantesMarcadas.entrySet()){
				if (pares.getValue()){
					relevantesSelecionadas.add(pares.getKey());
				}
			}
		return relevantesSelecionadas;
	}

	/**
	 * @return
	 */
	private List<Producao> getProducoesSelecionadas() {
		List<Producao> producoesSelecionadas = new ArrayList<>();
		if (migraProducao)
			for (Entry<Producao,Boolean> pares : producoesMarcadas.entrySet()){
				if (pares.getValue()){
					pares.getKey().setMigrado(isProducaoMigrada(pares.getKey().getId()));
					producoesSelecionadas.add(pares.getKey());
				}
			}
		return producoesSelecionadas;
	}

	/**
	 * @return
	 */
	private List<Turma> getTurmasSelecionadas() {
		List<Turma> turmasSelecionadas = new ArrayList<>();
		if (migraTurma)
			for (Entry<Turma,Boolean> pares : turmasMarcadas.entrySet()){
				if (pares.getValue()){
					turmasSelecionadas.add(pares.getKey());
				}
			}
		return turmasSelecionadas;
	}

	/**
	 * @return
	 */
	private List<Disciplina> getDisciplinasSelecionadas() {
		List<Disciplina> disciplinasSelecionadas = new ArrayList<Disciplina>();
		if (migraDisciplina)
			for (Entry<Disciplina,Boolean> pares : disciplinasMarcadas.entrySet()){
				if (pares.getValue()){
					disciplinasSelecionadas.add(pares.getKey());
				}
			}
		return disciplinasSelecionadas;
	}

	/**
	 * @return
	 */
	private List<ProjetoPesquisa> getProjetosPesquisaSelecionados() {
		List<ProjetoPesquisa> projetosSelecionados = new ArrayList<>();
		if (migraProjetoPesquisa)
			for (Entry<ProjetoPesquisa, Boolean> pares : projetosPesquisaMarcados.entrySet()){
				if (pares.getValue()){
					pares.getKey().setMigrado(isProjetoPesquisaMigrado(pares.getKey().getId()));
					projetosSelecionados.add(pares.getKey());
				}
			}
		return projetosSelecionados;
	}

	/**
	 * @return
	 */
	private List<ProgramaFinanciador> getFinanciadoresSelecionados() {
		List<ProgramaFinanciador> financiadoresSelecionadas = new ArrayList<>();
		if (migraFinanciadores)
			for (Entry<ProgramaFinanciador,Boolean> pares : financiadoresMarcados.entrySet()){
				if (pares.getValue()){
					financiadoresSelecionadas.add(pares.getKey());
				}
			}
		return financiadoresSelecionadas;
	}

	/**
	 * @return
	 */
	private List<LinhaPesquisa> getLinhasPesquisaSelecionados() {
		List<LinhaPesquisa> linhasSelecionadas = new ArrayList<>();
		if (migraLinhaPesquisa)
			for (Entry<LinhaPesquisa,Boolean> pares : linhasPesquisaMarcadas.entrySet()){
				if (pares.getValue()){
					linhasSelecionadas.add(pares.getKey());
				}
			}
		return linhasSelecionadas;
	}

	/**
	 * @return
	 */
	private List<AreaConcentracaoPrograma> getAreasConcentracaoSelecionadas() {
		List<AreaConcentracaoPrograma> areasSelecionadas = new ArrayList<>();
		if (migraAreaConcentracao)
			for (Entry<AreaConcentracaoPrograma,Boolean> pares : areasConcentracaoMarcadas.entrySet()){
				if (pares.getValue()){
					areasSelecionadas.add(pares.getKey());
				}
			}
		return areasSelecionadas;
	}

	/**
	 * @return
	 */
	private List<Discente> getDiscentesSelecionados() {
		List<Discente> discentesSelecionados = new ArrayList<>();
		if (migraDiscente)
			for (Entry<Discente,Boolean> pares : discentesMarcados.entrySet()){
				if (pares.getValue()){
					discentesSelecionados.add(pares.getKey());
				}
			}
		return discentesSelecionados;
	}

	/**
	 * @return
	 */
	private List<ParticipanteProgramaIes> getParticipantesSelecionados() {
		List<ParticipanteProgramaIes> participantesSelecionados = new ArrayList<>();
		if (migraParticipante)
			for (Entry<ParticipanteProgramaIes,Boolean> pares : participantesMarcados.entrySet()){
				if (pares.getValue())
					participantesSelecionados.add(pares.getKey());
			}
		return participantesSelecionados;
	}

	/**
	 * @return
	 */
	private List<Docente> getDocentesSelecionados() {
		List<Docente> docentesSelecionados = new ArrayList<>();
		if (migraDocente)
			for (Entry<Docente,Boolean> pares : docentesMarcados.entrySet()){
				if (pares.getValue())
					docentesSelecionados.add(pares.getKey());
			}
		return docentesSelecionados;
	}

	public String iniciaAba() {
		return redirect(FORM);
	}

	public void carregaObj() {
		
		controlador.getObj().setDataReferencia(dataCorte);
		
		controlador.getObj().setDisciplinas(getDisciplinasSelecionadas());
		controlador.getObj().setFinanciadores(getFinanciadoresSelecionados());
		controlador.getObj().setFormularios(getFormulariosSelecionados());
		controlador.getObj().setTurmas(getTurmasSelecionadas());
		controlador.getObj().setDocentes(getDocentesSelecionados());
		controlador.getObj().setParticipantes(getParticipantesSelecionados());
		controlador.getObj().setDiscentes(getDiscentesSelecionados());
		controlador.getObj().setAreasConcentracao(getAreasConcentracaoSelecionadas());
		controlador.getObj().setLinhasPesquisa(getLinhasPesquisaSelecionados());
		controlador.getObj().setProjetosPesquisa(getProjetosPesquisaSelecionados());
		controlador.getObj().setProducoes(getProducoesSelecionadas());
		controlador.getObj().setProducoesRelevantes(getProducoesRelevantesSelecionadas());
		controlador.getObj().setTrabalhosConclusao(getTrabalhosConclusaoSelecionados());
		
		if (controlador.getObj().getTipo() == TipoMigracaoPrograma.FUSAO){
			List<Curso> cursos = new ArrayList<>();
			cursos.addAll(programaIesOrigem.getPrograma().getCursos());
			cursos.addAll(programaDestino.getCursos());
			
			Map<GrauAcademico,Curso> conceitos = new HashMap<>();
			
			if (programaIesOrigem.getPrograma().getModalidade().equals(programaDestino.getModalidade())){
				for (Curso c : cursos){
					if (conceitosDestino.containsKey(c.getGrauAcademico())){
						long id = new Long(conceitosDestino.get(c.getGrauAcademico()).toString());
						Curso curso = new Curso(id);
						if (c.equals(curso))
							conceitos.put(c.getGrauAcademico(), c);
					} else {
						conceitos.put(c.getGrauAcademico(), c);
					}
				}
			} else {
				
				for (Curso c : cursos){
					if (conceitosDestino.containsKey(MigracaoProgramaHelper.EQUIVALENCIA_GRAU_ACADEMICO.get(c.getGrauAcademico()))){
						long id = new Long(conceitosDestino.get(MigracaoProgramaHelper.EQUIVALENCIA_GRAU_ACADEMICO.get(c.getGrauAcademico())).toString());
						Curso curso = new Curso(id);
						if (c.equals(curso))
							conceitos.put(c.getGrauAcademico(), c);
					} else {
						conceitos.put(c.getGrauAcademico(), c);
					}
				}
			}

			controlador.getObj().setConceitos(conceitos);
		}
		
	}
	
	public Curso getCursoOrigemPorGrau(GrauAcademico grau){

		if (programaIesOrigem.getPrograma().getModalidade().equals(programaDestino.getModalidade())){
			for (Curso c : programaIesOrigem.getPrograma().getCursos()){
				if (c.getGrauAcademico().equals(grau)){
					return c;
				}
			}
			
			return null;
		} else {
			
			for (Curso c : programaIesOrigem.getPrograma().getCursos()){
				if (c.getGrauAcademico().equals(MigracaoProgramaHelper.EQUIVALENCIA_GRAU_ACADEMICO.get(grau))){
					return c;
				}
			}
			
			return null;
		}
		
	}
	
	public Map<GrauAcademico,Curso> getMapaCursoDestino(){
		Map<GrauAcademico, Curso> resultado = new HashMap<>();
		
		for (Curso c : programaDestino.getCursos()){
			resultado.put(c.getGrauAcademico(), c);
		}
		
		return resultado;
	}
	
	public boolean isAlteracao() {
		return ValidatorUtil.isNotEmpty(controlador.getObj());
	}
	
	public boolean isAreasConcentracaoMigradas() {
		return isAlteracao() && ValidatorUtil.isNotEmpty(dadosMigrados) 
				&& ValidatorUtil.isNotEmpty(dadosMigrados.getAreasConcentracao());
	}
	
	public boolean isAreaConcentracaoMigrada(long id) {
		return isAreasConcentracaoMigradas()
				&& dadosMigrados.getAreasConcentracao().containsKey(id);
	}
	
	public boolean isLinhasPesquisaMigradas() {
		return isAlteracao() && ValidatorUtil.isNotEmpty(dadosMigrados) 
				&& ValidatorUtil.isNotEmpty(dadosMigrados.getLinhasPesquisa());
	}
	
	public boolean isLinhaPesquisaMigrada(long id) {
		return isLinhasPesquisaMigradas()
				&& dadosMigrados.getLinhasPesquisa().containsKey(id);
	}
	
	public boolean isFinanciadoresMigrados() {
		return isAlteracao() && ValidatorUtil.isNotEmpty(dadosMigrados) 
				&& ValidatorUtil.isNotEmpty(dadosMigrados.getFinanciadores());
	}
	
	public boolean isFinanciadorMigrado(long id) {
		return isFinanciadoresMigrados()
				&& dadosMigrados.getFinanciadores().containsKey(id);
	}
	
	public boolean isProjetosPesquisaMigrados() {
		return isAlteracao() && ValidatorUtil.isNotEmpty(dadosMigrados) 
				&& ValidatorUtil.isNotEmpty(dadosMigrados.getProjetosPesquisa());
	}
	
	public boolean isProjetoPesquisaMigrado(long id) {
		return isProjetosPesquisaMigrados()
				&& dadosMigrados.getProjetosPesquisa().containsKey(id);
	}
	
	public boolean isDisciplinasMigradas() {
		return isAlteracao() && ValidatorUtil.isNotEmpty(dadosMigrados) 
				&& ValidatorUtil.isNotEmpty(dadosMigrados.getDisciplinas());
	}
	
	public boolean isDisciplinaMigrada(long id) {
		return isDisciplinasMigradas()
				&& dadosMigrados.getDisciplinas().containsKey(id);
	}
	
	public boolean isTurmasMigradas() {
		return isAlteracao() && ValidatorUtil.isNotEmpty(dadosMigrados) 
				&& ValidatorUtil.isNotEmpty(dadosMigrados.getTurmas());
	}
	
	public boolean isTurmaMigrada(long id) {
		return isTurmasMigradas()
				&& dadosMigrados.getTurmas().containsKey(id);
	}
	
	public boolean isFormulariosMigrados() {
		return isAlteracao() && ValidatorUtil.isNotEmpty(dadosMigrados) 
				&& ValidatorUtil.isNotEmpty(dadosMigrados.getFormularios());
	}
	
	public boolean isFormularioMigrado(long id) {
		return isFormulariosMigrados()
				&& dadosMigrados.getFormularios().containsKey(id);
	}
	
	public boolean isDiscentesMigrados() {
		return isAlteracao() && ValidatorUtil.isNotEmpty(dadosMigrados) 
				&& ValidatorUtil.isNotEmpty(dadosMigrados.getDiscentes());
	}
	
	public boolean isDiscenteMigrado(long id) {
		return isDiscentesMigrados()
				&& dadosMigrados.getDiscentes().containsKey(id);
	}
	
	public boolean isDocentesMigrados() {
		return isAlteracao() && ValidatorUtil.isNotEmpty(dadosMigrados) 
				&& ValidatorUtil.isNotEmpty(dadosMigrados.getDocentes());
	}
	
	public boolean isDocenteMigrado(long id) {
		return isDocentesMigrados()
				&& dadosMigrados.getDocentes().containsKey(id);
	}
	
	public boolean isParticipantesMigrados() {
		return isAlteracao() && ValidatorUtil.isNotEmpty(dadosMigrados) 
				&& ValidatorUtil.isNotEmpty(dadosMigrados.getParticipantes());
	}
	
	public boolean isParticipanteMigrado(long id) {
		return isParticipantesMigrados()
				&& dadosMigrados.getParticipantes().containsKey(id);
	}
	
	public boolean isProducoesMigradas() {
		return isAlteracao() && ValidatorUtil.isNotEmpty(dadosMigrados) 
				&& ValidatorUtil.isNotEmpty(dadosMigrados.getProducoes());
	}
	
	public boolean isProducaoMigrada(long id) {
		return isProducoesMigradas()
				&& dadosMigrados.getProducoes().containsKey(id);
	}
	
	public boolean isProducoesRelevantesMigradas() {
		return isAlteracao() && ValidatorUtil.isNotEmpty(dadosMigrados) 
				&& ValidatorUtil.isNotEmpty(dadosMigrados.getProducoesRelevantes());
	}
	
	public boolean isProducaoRelevanteMigrada(long id) {
		return isProducoesRelevantesMigradas()
				&& dadosMigrados.getProducoesRelevantes().containsKey(id);
	}
	
	public boolean isTrabalhosConclusaoMigrados() {
		return isAlteracao() && ValidatorUtil.isNotEmpty(dadosMigrados) 
				&& ValidatorUtil.isNotEmpty(dadosMigrados.getTrabalhosConclusao());
	}
	
	public boolean isTrabalhoConclusaoMigrado(long id) {
		return isTrabalhosConclusaoMigrados()
				&& dadosMigrados.getTrabalhosConclusao().containsKey(id);
	}
	
	public ControladorMigracaoProgramaMBean getControlador() {
		return controlador;
	}
	
	public void setControlador(ControladorMigracaoProgramaMBean controlador) {
		this.controlador = controlador;
	}

	public Date getDataCorte() {
		return dataCorte;
	}

	public void setDataCorte(Date dataCorte) {
		this.dataCorte = dataCorte;
	}

	public ProgramaInstituicaoEnsino getProgramaIesOrigem() {
		return programaIesOrigem;
	}

	public void setProgramaIesOrigem(ProgramaInstituicaoEnsino programaIesOrigem) {
		this.programaIesOrigem = programaIesOrigem;
	}

	public Curso getCursoOrigem() {
		return cursoOrigem;
	}

	public void setCursoOrigem(Curso cursoOrigem) {
		this.cursoOrigem = cursoOrigem;
	}

	public InstituicaoEnsino getIesDestino() {
		return iesDestino;
	}

	public void setIesDestino(InstituicaoEnsino iesDestino) {
		this.iesDestino = iesDestino;
	}

	public Programa getProgramaDestino() {
		return programaDestino;
	}

	public void setProgramaDestino(Programa programaDestino) {
		this.programaDestino = programaDestino;
	}
	
	public boolean isMigraAreaConcentracao() {
		return migraAreaConcentracao;
	}
	
	public void setMigraAreaConcentracao(boolean migraAreaConcentracao) {
		this.migraAreaConcentracao = migraAreaConcentracao;
	}

	public Map<AreaConcentracaoPrograma, Boolean> getAreasConcentracaoMarcadas() {
		return areasConcentracaoMarcadas;
	}

	public void setAreasConcentracaoMarcadas(Map<AreaConcentracaoPrograma, Boolean> areasConcentracaoMarcadas) {
		this.areasConcentracaoMarcadas = areasConcentracaoMarcadas;
	}

	public boolean isMigraLinhaPesquisa() {
		return migraLinhaPesquisa;
	}

	public void setMigraLinhaPesquisa(boolean migraLinhaPesquisa) {
		this.migraLinhaPesquisa = migraLinhaPesquisa;
	}

	public Map<LinhaPesquisa, Boolean> getLinhasPesquisaMarcadas() {
		return linhasPesquisaMarcadas;
	}

	public void setLinhasPesquisaMarcadas(Map<LinhaPesquisa, Boolean> linhasPesquisaMarcadas) {
		this.linhasPesquisaMarcadas = linhasPesquisaMarcadas;
	}

	public boolean isMigraPropostaPrograma() {
		return migraPropostaPrograma;
	}

	public void setMigraPropostaPrograma(boolean migraPropostaPrograma) {
		this.migraPropostaPrograma = migraPropostaPrograma;
	}

	public boolean isMigraFinanciadores() {
		return migraFinanciadores;
	}

	public void setMigraFinanciadores(boolean migraFinanciadores) {
		this.migraFinanciadores = migraFinanciadores;
	}

	public boolean isMigraProjetoPesquisa() {
		return migraProjetoPesquisa;
	}

	public void setMigraProjetoPesquisa(boolean migraProjetoPesquisa) {
		this.migraProjetoPesquisa = migraProjetoPesquisa;
	}

	public boolean isMigraDisciplina() {
		return migraDisciplina;
	}

	public void setMigraDisciplina(boolean migraDisciplina) {
		this.migraDisciplina = migraDisciplina;
	}

	public boolean isMigraTurma() {
		return migraTurma;
	}

	public void setMigraTurma(boolean migraTurma) {
		this.migraTurma = migraTurma;
	}

	public Map<ProgramaFinanciador, Boolean> getFinanciadoresMarcados() {
		return financiadoresMarcados;
	}

	public void setFinanciadoresMarcados(Map<ProgramaFinanciador, Boolean> financiadoresMarcados) {
		this.financiadoresMarcados = financiadoresMarcados;
	}

	public Map<FormularioMetadadoPrograma, Boolean> getFormulariosMarcados() {
		return formulariosMarcados;
	}

	public void setFormulariosMarcados(Map<FormularioMetadadoPrograma, Boolean> formulariosMarcados) {
		this.formulariosMarcados = formulariosMarcados;
	}

	public Map<ProjetoPesquisa, Boolean> getProjetosPesquisaMarcados() {
		return projetosPesquisaMarcados;
	}

	public void setProjetosPesquisaMarcados(Map<ProjetoPesquisa, Boolean> projetosPesquisaMarcados) {
		this.projetosPesquisaMarcados = projetosPesquisaMarcados;
	}

	public Map<Disciplina, Boolean> getDisciplinasMarcadas() {
		return disciplinasMarcadas;
	}

	public void setDisciplinasMarcadas(Map<Disciplina, Boolean> disciplinasMarcadas) {
		this.disciplinasMarcadas = disciplinasMarcadas;
	}

	public Map<Turma, Boolean> getTurmasMarcadas() {
		return turmasMarcadas;
	}

	public void setTurmasMarcadas(Map<Turma, Boolean> turmasMarcadas) {
		this.turmasMarcadas = turmasMarcadas;
	}

	public boolean isMigraDocente() {
		return migraDocente;
	}

	public void setMigraDocente(boolean migraDocente) {
		this.migraDocente = migraDocente;
	}

	public boolean isMigraDiscente() {
		return migraDiscente;
	}

	public void setMigraDiscente(boolean migraDiscente) {
		this.migraDiscente = migraDiscente;
	}

	public boolean isMigraParticipante() {
		return migraParticipante;
	}

	public void setMigraParticipante(boolean migraParticipante) {
		this.migraParticipante = migraParticipante;
	}

	public Map<Docente, Boolean> getDocentesMarcados() {
		return docentesMarcados;
	}

	public void setDocentesMarcados(Map<Docente, Boolean> docentesMarcados) {
		this.docentesMarcados = docentesMarcados;
	}

	public Map<Discente, Boolean> getDiscentesMarcados() {
		return discentesMarcados;
	}

	public void setDiscentesMarcados(Map<Discente, Boolean> discentesMarcados) {
		this.discentesMarcados = discentesMarcados;
	}

	public Map<ParticipanteProgramaIes, Boolean> getParticipantesMarcados() {
		return participantesMarcados;
	}

	public void setParticipantesMarcados(Map<ParticipanteProgramaIes, Boolean> participantesMarcados) {
		this.participantesMarcados = participantesMarcados;
	}

	public boolean isMigraProducao() {
		return migraProducao;
	}

	public void setMigraProducao(boolean migraProducao) {
		this.migraProducao = migraProducao;
	}

	public boolean isMigraProducaoRelevante() {
		return migraProducaoRelevante;
	}

	public void setMigraProducaoRelevante(boolean migraProducaoRelevante) {
		this.migraProducaoRelevante = migraProducaoRelevante;
	}

	public boolean isMigraTrabalhoConclusao() {
		return migraTrabalhoConclusao;
	}

	public void setMigraTrabalhoConclusao(boolean migraTrabalhoConclusao) {
		this.migraTrabalhoConclusao = migraTrabalhoConclusao;
	}

	public Map<Producao, Boolean> getProducoesMarcadas() {
		return producoesMarcadas;
	}

	public void setProducoesMarcadas(Map<Producao, Boolean> producoesMarcadas) {
		this.producoesMarcadas = producoesMarcadas;
	}

	public Map<ProducaoRelevante, Boolean> getProducoesRelevantesMarcadas() {
		return producoesRelevantesMarcadas;
	}

	public void setProducoesRelevantesMarcadas(Map<ProducaoRelevante, Boolean> producoesRelevantesMarcadas) {
		this.producoesRelevantesMarcadas = producoesRelevantesMarcadas;
	}

	public Map<TrabalhoConclusao, Boolean> getTrabalhosConclusaoMarcados() {
		return trabalhosConclusaoMarcados;
	}

	public void setTrabalhosConclusaoMarcados(Map<TrabalhoConclusao, Boolean> trabalhosConclusaoMarcados) {
		this.trabalhosConclusaoMarcados = trabalhosConclusaoMarcados;
	}

	public List<Curso> getCursosOrigem() {
		return cursosOrigem;
	}

	public void setCursosOrigem(List<Curso> cursosOrigem) {
		this.cursosOrigem = cursosOrigem;
	}

	public Map<GrauAcademico, String> getConceitosDestino() {
		return conceitosDestino;
	}

	public void setConceitosDestino(Map<GrauAcademico, String> conceitosDestino) {
		this.conceitosDestino = conceitosDestino;
	}

	public ControladorPaginacaoListagem getPaginacaoArea() {
		return paginacaoArea;
	}

	public void setPaginacaoArea(ControladorPaginacaoListagem paginacaoArea) {
		this.paginacaoArea = paginacaoArea;
	}

	public ControladorPaginacaoListagem getPaginacaoLinha() {
		return paginacaoLinha;
	}

	public void setPaginacaoLinha(ControladorPaginacaoListagem paginacaoLinha) {
		this.paginacaoLinha = paginacaoLinha;
	}

	public ControladorPaginacaoListagem getPaginacaoFinaciador() {
		return paginacaoFinaciador;
	}

	public void setPaginacaoFinaciador(ControladorPaginacaoListagem paginacaoFinaciador) {
		this.paginacaoFinaciador = paginacaoFinaciador;
	}

	public ControladorPaginacaoListagem getPaginacaoFormulario() {
		return paginacaoFormulario;
	}

	public void setPaginacaoFormulario(ControladorPaginacaoListagem paginacaoFormulario) {
		this.paginacaoFormulario = paginacaoFormulario;
	}

	public ControladorPaginacaoListagem getPaginacaoProjeto() {
		return paginacaoProjeto;
	}

	public void setPaginacaoProjeto(ControladorPaginacaoListagem paginacaoProjeto) {
		this.paginacaoProjeto = paginacaoProjeto;
	}

	public ControladorPaginacaoListagem getPaginacaoDisciplina() {
		return paginacaoDisciplina;
	}

	public void setPaginacaoDisciplina(ControladorPaginacaoListagem paginacaoDisciplina) {
		this.paginacaoDisciplina = paginacaoDisciplina;
	}

	public ControladorPaginacaoListagem getPaginacaoTurma() {
		return paginacaoTurma;
	}

	public void setPaginacaoTurma(ControladorPaginacaoListagem paginacaoTurma) {
		this.paginacaoTurma = paginacaoTurma;
	}

	public ControladorPaginacaoListagem getPaginacaoDocente() {
		return paginacaoDocente;
	}

	public void setPaginacaoDocente(ControladorPaginacaoListagem paginacaoDocente) {
		this.paginacaoDocente = paginacaoDocente;
	}

	public ControladorPaginacaoListagem getPaginacaoDiscente() {
		return paginacaoDiscente;
	}

	public void setPaginacaoDiscente(ControladorPaginacaoListagem paginacaoDiscente) {
		this.paginacaoDiscente = paginacaoDiscente;
	}

	public ControladorPaginacaoListagem getPaginacaoParticipante() {
		return paginacaoParticipante;
	}

	public void setPaginacaoParticipante(ControladorPaginacaoListagem paginacaoParticipante) {
		this.paginacaoParticipante = paginacaoParticipante;
	}

	public ControladorPaginacaoListagem getPaginacaoProducao() {
		return paginacaoProducao;
	}

	public void setPaginacaoProducao(ControladorPaginacaoListagem paginacaoProducao) {
		this.paginacaoProducao = paginacaoProducao;
	}

	public ControladorPaginacaoListagem getPaginacaoRelevantes() {
		return paginacaoRelevantes;
	}

	public void setPaginacaoRelevantes(ControladorPaginacaoListagem paginacaoRelevantes) {
		this.paginacaoRelevantes = paginacaoRelevantes;
	}

	public ControladorPaginacaoListagem getPaginacaoTrabalho() {
		return paginacaoTrabalho;
	}

	public void setPaginacaoTrabalho(ControladorPaginacaoListagem paginacaoTrabalho) {
		this.paginacaoTrabalho = paginacaoTrabalho;
	}

	public List<AreaConcentracaoPrograma> getAreasConcentracao() {
		return areasConcentracao;
	}

	public void setAreasConcentracao(List<AreaConcentracaoPrograma> areasConcentracao) {
		this.areasConcentracao = areasConcentracao;
	}

	public List<LinhaPesquisa> getLinhasPesquisa() {
		return linhasPesquisa;
	}

	public void setLinhasPesquisa(List<LinhaPesquisa> linhasPesquisa) {
		this.linhasPesquisa = linhasPesquisa;
	}

	public List<ProgramaFinanciador> getFinanciadores() {
		return financiadores;
	}

	public void setFinanciadores(List<ProgramaFinanciador> financiadores) {
		this.financiadores = financiadores;
	}

	public List<FormularioMetadadoPrograma> getFormularios() {
		return formularios;
	}

	public void setFormularios(List<FormularioMetadadoPrograma> formularios) {
		this.formularios = formularios;
	}

	public List<ProjetoPesquisa> getProjetosPesquisa() {
		return projetosPesquisa;
	}

	public void setProjetosPesquisa(List<ProjetoPesquisa> projetosPesquisa) {
		this.projetosPesquisa = projetosPesquisa;
	}

	public List<Disciplina> getDisciplinas() {
		return disciplinas;
	}

	public void setDisciplinas(List<Disciplina> disciplinas) {
		this.disciplinas = disciplinas;
	}

	public List<Turma> getTurmas() {
		return turmas;
	}

	public void setTurmas(List<Turma> turmas) {
		this.turmas = turmas;
	}

	public List<Docente> getDocentes() {
		return docentes;
	}

	public void setDocentes(List<Docente> docentes) {
		this.docentes = docentes;
	}

	public List<Discente> getDiscentes() {
		return discentes;
	}

	public void setDiscentes(List<Discente> discentes) {
		this.discentes = discentes;
	}

	public List<ParticipanteProgramaIes> getParticipantes() {
		return participantes;
	}

	public void setParticipantes(List<ParticipanteProgramaIes> participantes) {
		this.participantes = participantes;
	}

	public List<Producao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<Producao> producoes) {
		this.producoes = producoes;
	}

	public List<ProducaoRelevante> getProducoesRelevantes() {
		return producoesRelevantes;
	}

	public void setProducoesRelevantes(List<ProducaoRelevante> producoesRelevantes) {
		this.producoesRelevantes = producoesRelevantes;
	}

	public List<TrabalhoConclusao> getTrabalhosConclusao() {
		return trabalhosConclusao;
	}

	public void setTrabalhosConclusao(List<TrabalhoConclusao> trabalhosConclusao) {
		this.trabalhosConclusao = trabalhosConclusao;
	}

	public boolean isCheckTodosDiscentes() {
		return checkTodosDiscentes;
	}

	public void setCheckTodosDiscentes(boolean checkTodosDiscentes) {
		this.checkTodosDiscentes = checkTodosDiscentes;
	}

	public boolean isCheckTodosDocentes() {
		return checkTodosDocentes;
	}

	public void setCheckTodosDocentes(boolean checkTodosDocentes) {
		this.checkTodosDocentes = checkTodosDocentes;
	}
}