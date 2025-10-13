package br.gov.capes.sucupira.ppgcoleta.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.arq.util.XlsUtil;
import br.gov.capes.sucupira.coletaonline.dao.FormularioDinamicoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.ppgcoleta.dao.EnvioColetaDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddContextoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddCursoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDetalheProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDiscenteDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDisciplinaDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDisciplinaTurmaDocenteDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDocenteDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddEgressoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddFinanciadorDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddFinanciadorProjetoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddMembroProjetoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddParticipanteExternoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddPosDocDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProgramaIesDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProgramaSituacaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBancaProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBolsaDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCategoriaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCurso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDetalheProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplina;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplinaTurmaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddEgresso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciador;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciadorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciadorProjeto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMembroProjeto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPosDoc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTipoParticipacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTrabalhoProducao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.MinterDinterColetaDao;

@Named
@ViewScoped
public class EnvioColetaViewMBean extends ProgramaIesMBean<AddPrograma>{

	private static final long serialVersionUID = -6303228173137904696L;

	@Inject
	private EnvioColetaDao envioColetaDao;

    @Inject
    private AddEgressoDao addEgressoDao;
	
	@Inject
	private AddProgramaSituacaoDao addProgramaSituacaoDao;
	
	@Inject
	private AddProgramaIesDao addProgramaIesDao;

	@Inject
	private AddPosDocDao addPosDocDao;

    @Inject
    private MinterDinterColetaDao minterDinterColetaDao;
	
	@Inject
	private ControladorPaginacaoListagem paginacaoLinha, paginacaoProjeto, paginacaoDisciplina, paginacaoTurma, paginacaoDocente, paginacaoDiscente, paginacaoParticipante, 
			paginacaoFinanciador, paginacaoTrabalho, paginacaoProducaoBibliografica, paginacaoProducaoTecnica, paginacaoProducaoArtistica, paginacaoPosDoc, paginacaoEgresso;
	
	/** Lista de cursos do programa */
	private List<Curso> cursos;
	
	/** Lista das área de concentração de programa */
	private List<AreaConcentracaoPrograma> areasConcentracaoPrograma;
	
	/** Lista das Instituiçães de ensino que estáo vinculadas ao programa */
	private List<ProgramaInstituicaoEnsino> programasInstituicaoEnsino;
	
	/** Lista dos itens e respostas do proposta do programa */
	private List<MetadadosPrograma> listaMetadadosPrograma;
	
	/** Lista das linhas de pesquisa do programa */
	private List<LinhaPesquisa> linhas;
	
	/** Lista dos projetos de pesquisa do programa */
	private List<ProjetoPesquisa> projetos;
	
	/** Lista das disciplinas do programa */
	private List<Disciplina> disciplinas;
	
	/** Lista das turmas do programa */
	private List<Turma> turmas;
	
	/** Lista dos docentes do programa */
	private List<Docente> docentes;
	
	/** Lista dos discentes do programa */
	private List<Discente> discentes;
	
	/** Lista dos participantes externos do programa */
	private List<ParticipanteProgramaIes> participantes;
	
	/** Lista dos financiadores do programa */
	private List<ProgramaFinanciador> financiadores;
	
	/** Lista das produções intelectuais do programa */
	private Map<Long, List<Producao>> producoes;
	
	/** Lista das produçães relevantes do programa */
	private Map<Long, List<ProducaoRelevante>> producoesRelevantes;
	
	/** Lista dos trabalhos de conclusão do programa */
	private List<TrabalhoConclusao> trabalhos;

	private List<PosDoc> listaPosDocs;


    private List<Egresso> listaEgresso;

	private List<AddMinterDinter> listaMinterDinter;
	
	/** Indica as quantidades existentes */
	private long qtdLinhas;
    private long qtdProjetos;
    private long qtdDisciplinas;
    private long qtdTurmas;
    private long qtdDocentes;
    private long qtdDiscentes;
    private long qtdParticipantes;
    private long qtdFinanciadores;
    private long qtdProducoes;
    private long qtdProducoesRelevantes;
    private long qtdTrabalhos;
    private long qtdPosDoc;
    private long qtdEgresso;
    private long qtdMinterDinter;
	
	private boolean exibirProposta, exibirLinhas, exibirProjetos, exibirDisciplinas, exibirTurmas,
            exibirDocentes, exibirDiscentes, exibirParticipantes, exibirFinanciadores,
            exibirTrabalhos, exibirProducoes, exibirProducoesRelevantes, exibirPosDoc, exibirEgresso, exibirMinterDinter;

	
	private List<Producao> producoesBibliograficas, producoesTecnicas, producoesArtisticas;
	
	public void reset(){
		objView = new AddPrograma();
		cursos = new ArrayList<Curso>();
		areasConcentracaoPrograma = new ArrayList<AreaConcentracaoPrograma>();
		programasInstituicaoEnsino = new ArrayList<ProgramaInstituicaoEnsino>();
		listaMetadadosPrograma = new ArrayList<MetadadosPrograma>();
		linhas = new ArrayList<LinhaPesquisa>();
		projetos = new ArrayList<ProjetoPesquisa>();
		disciplinas = new ArrayList<Disciplina>();
		turmas = new ArrayList<Turma>();
		docentes = new ArrayList<Docente>();
		discentes = new ArrayList<Discente>();
		participantes = new ArrayList<ParticipanteProgramaIes>();
		financiadores = new ArrayList<ProgramaFinanciador>();
		producoes = new HashMap<Long, List<Producao>>();
		producoesRelevantes = new HashMap<Long, List<ProducaoRelevante>>();
		trabalhos = new ArrayList<TrabalhoConclusao>();
		listaPosDocs = new ArrayList<>();

		exibirProposta = false;
		exibirLinhas = false;
		exibirProjetos = false;
		exibirDisciplinas = false;
		exibirTurmas = false;
		exibirDocentes = false;
		exibirDiscentes = false;
		exibirParticipantes = false;
		exibirFinanciadores = false;
		exibirTrabalhos = false;
		exibirProducoes = false;
		exibirProducoesRelevantes = false;
		exibirPosDoc = false;
		exibirEgresso = false;
		exibirMinterDinter = false;
		
		producoesBibliograficas = new ArrayList<Producao>();
		producoesTecnicas = new ArrayList<Producao>();
		producoesArtisticas = new ArrayList<Producao>();
		
		paginacaoLinha = new ControladorPaginacaoListagem(new PaginacaoListagem(1));
		paginacaoProjeto = new ControladorPaginacaoListagem(new PaginacaoListagem(1));
		paginacaoDisciplina = new ControladorPaginacaoListagem(new PaginacaoListagem(1));
		paginacaoTurma = new ControladorPaginacaoListagem(new PaginacaoListagem(1));
		paginacaoDocente = new ControladorPaginacaoListagem(new PaginacaoListagem(1));
		paginacaoDiscente = new ControladorPaginacaoListagem(new PaginacaoListagem(1));
		paginacaoParticipante = new ControladorPaginacaoListagem(new PaginacaoListagem(1));
		paginacaoFinanciador = new ControladorPaginacaoListagem(new PaginacaoListagem(1));
		paginacaoTrabalho = new ControladorPaginacaoListagem(new PaginacaoListagem(1));
		paginacaoProducaoBibliografica = new ControladorPaginacaoListagem(new PaginacaoListagem(1));
		paginacaoProducaoTecnica = new ControladorPaginacaoListagem(new PaginacaoListagem(1));
		paginacaoProducaoArtistica = new ControladorPaginacaoListagem(new PaginacaoListagem(1));
		paginacaoPosDoc = new ControladorPaginacaoListagem(new PaginacaoListagem(1));
        paginacaoEgresso = new ControladorPaginacaoListagem(new PaginacaoListagem(1));
	}
	
	public void visualizar() throws DAOException{
		long idAddPrograma = getParameterLong("id_add_programa");
		visualizar(idAddPrograma);
	}
	
	public void visualizar(long idAddPrograma) throws DAOException{
		visualizar(idAddPrograma, false);
	}
	
	public void visualizar(long idAddPrograma, boolean carregarTodasCategorias) throws DAOException{
		getGenericDao().checkExitencia(AddPrograma.class, idAddPrograma);
		
		reset();
		
		carregarDadosAddPrograma(idAddPrograma);
		
		carregarProducoesRelevantes();		

		if(carregarTodasCategorias){
			carregarParticipantes();
			carregarProposta();
			carregarLinhas();
			carregarDisciplinas();
			carregarTurmas();
			carregarDocentes();
			carregarDiscentes();
			carregarProducoes();
			carregarProjetos();
			carregarTrabalhos();
			carregarProducoesRelevantes();
			carregarFinanciadores();
			carregarPosDoc();
			carregarMinterDinter();
		}
		
		carregarQuantitativos(idAddPrograma);
	}
	
	public void visualizarPublico(long idAddPrograma) throws DAOException {
		getGenericDao().checkExitencia(AddPrograma.class, idAddPrograma);
		
		reset();
		
		carregarDadosAddPrograma(idAddPrograma);
		
		carregarQuantitativos(idAddPrograma);
	}


	public Integer getAnoBaseCalendario() {
	    if(ValidatorUtil.isNotEmpty(objView) && ValidatorUtil.isNotEmpty(objView.getCalendario())) {
            return objView.getCalendario().getAnoBase();
        }
        return getAnoAtual();
	}

	/**
	 * Carrega o quantitativo dos dados enviados
	 * @param idAddPrograma
	 */
	private void carregarQuantitativos(long idAddPrograma) {
		qtdLinhas = envioColetaDao.findQtdLinhasPesquisa(idAddPrograma);
		qtdProjetos = envioColetaDao.findQtdProjetos(idAddPrograma);
		qtdDisciplinas = envioColetaDao.findQtdDisciplinas(idAddPrograma);
		qtdTurmas = envioColetaDao.findQtdTurmas(idAddPrograma);
		qtdDocentes = envioColetaDao.findQtdDocentes(idAddPrograma);
		qtdDiscentes = envioColetaDao.findQtdDiscentes(idAddPrograma);
		qtdParticipantes = envioColetaDao.findQtdParticipantes(idAddPrograma);
		qtdFinanciadores = envioColetaDao.findQtdFinanciadores(idAddPrograma);
		qtdProducoes = envioColetaDao.findQtdProducoes(idAddPrograma);
		qtdProducoesRelevantes = envioColetaDao.findQtdProducoesRelevantes(idAddPrograma);
		qtdTrabalhos = envioColetaDao.findQtdTrabalhos(idAddPrograma);
		qtdPosDoc = envioColetaDao.findQtdPosDoc(idAddPrograma);
        qtdEgresso = envioColetaDao.findQtdEgresso(idAddPrograma);
        qtdMinterDinter = minterDinterColetaDao.findQtdMinterDinter(idAddPrograma);
	}

	/**
	 * Carrega os dados do AddProgramaIes
	 * @param idAddPrograma
	 * @throws DAOException
	 */
	private void carregarDadosAddPrograma(long idAddPrograma) throws DAOException {
		objView = getGenericDao().findByPrimaryKey(AddPrograma.class, idAddPrograma);
		objView.setAddProgramaIesPrincipal(addProgramaIesDao.findPrincipal(objView.getId()));
		objView.setSituacoes(addProgramaSituacaoDao.findAll(objView.getId()));
		
		cursos = envioColetaDao.findCursos(objView.getId());
		areasConcentracaoPrograma = envioColetaDao.findAreasConcentracao(objView.getId());
		programasInstituicaoEnsino = envioColetaDao.findInstituicoes(objView.getId());
		carregarMinterDinter();
	}

	/**
	 * Gera arquivo XLS com as informações do Programa (Cursos)
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSProgramaCursos() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Nome", "Nível", "Créditos em Disciplinas para Titulação", "Créditos em Trabalhos de Conclusão para Titulação",
				"Outros Créditos para Titulação", "Equivalência Hora-Aula/Crédito", "Data de Início", "Data de Recomendação", 
				"Situação", "Data da Situação", "Áreas de Concentração"});
		
		if(!ValidatorUtil.isEmpty(cursos)){
			List<Long> idCursos = new ArrayList<Long>();
			for (Curso curso : cursos){
				idCursos.add(curso.getId());
			}
			
			List<AddCurso> addCursos = getDao(AddCursoDao.class).findByIdsCurso(idCursos);
			for (AddCurso addCurso : addCursos) {
				if (ValidatorUtil.isNotEmpty(addCurso.getAddContextos())) {
					for (AddContexto contexto : addCurso.getAddContextos()) {
						linhasXLS.add(new String[]{	addCurso.getNome(), addCurso.getNmGrauAcademico(), String.valueOf(addCurso.getCreditoDisciplina()), 
							String.valueOf(addCurso.getCreditoTrabalhoConclusao()), String.valueOf(addCurso.getCreditoOutros()),
							String.valueOf(addCurso.getCreditoCargaHoraria()), 
							addCurso.getDataPrevistaFuncionamento() == null ? "-" : CalendarUtil.format(addCurso.getDataPrevistaFuncionamento(), "dd/MM/yyyy"),
							addCurso.getDataRecomendacao() == null ? "-" : CalendarUtil.format(addCurso.getDataRecomendacao(), "dd/MM/yyyy"),
							addCurso.getSituacaoCurso(), CalendarUtil.format(addCurso.getDataSituacaoCurso(), "dd/MM/yyyy"), contexto.getNomeAreaConcentracao()
						});
					}
				} else {
					linhasXLS.add(new String[]{	addCurso.getNome(), addCurso.getNmGrauAcademico(), String.valueOf(addCurso.getCreditoDisciplina()), 
						String.valueOf(addCurso.getCreditoTrabalhoConclusao()), String.valueOf(addCurso.getCreditoOutros()),
						String.valueOf(addCurso.getCreditoCargaHoraria()), 
						addCurso.getDataPrevistaFuncionamento() == null ? "-" : CalendarUtil.format(addCurso.getDataPrevistaFuncionamento(), "dd/MM/yyyy"),
						addCurso.getDataRecomendacao() == null ? "-" : CalendarUtil.format(addCurso.getDataRecomendacao(), "dd/MM/yyyy"),
						addCurso.getSituacaoCurso(), CalendarUtil.format(addCurso.getDataSituacaoCurso(), "dd/MM/yyyy"), ""
					});
				}
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Gera arquivo XLS com as informações do Programa (Instituiçõees de Ensino)
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSProgramaIes() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Principal", "Instituição de Ensino", "CEP", "UF", "Logradouro", "Número", "Complemento", 
				"Bairro", "Município", "FAX", "Telefone", "Ramal", "E-mail", "URL"});
		
		if(!ValidatorUtil.isEmpty(programasInstituicaoEnsino)){
			List<Long> idsAddFotoPrograma = new ArrayList<Long>();
			for (ProgramaInstituicaoEnsino pies : programasInstituicaoEnsino){
				idsAddFotoPrograma.add(pies.getId());
			}
			
			List<AddProgramaIes> programasIes = getDao(AddProgramaIesDao.class).findByIds(idsAddFotoPrograma);
			for (AddProgramaIes programaIes : programasIes) {
				String principal = (programaIes.getProgramaIesPrincipal() ? "Sim" : "Não");
				linhasXLS.add(new String[]{principal, programaIes.getNomeIes(), programaIes.getCepProgramaIes(), programaIes.getUfProgramaIes(),
					programaIes.getLogradouroProgramaIes(), programaIes.getNumeroEnderecoProgramaIes(), programaIes.getComplementoProgramaIes(),
					programaIes.getBairroProgramaIes(), programaIes.getMunicipioProgramaIes(), 
					programaIes.getDddFaxProgramaIes() == null ? "" : programaIes.getDddFaxProgramaIes() + " - " + programaIes.getFaxProgramaIes() == null ? "" : programaIes.getFaxProgramaIes(), 
					"(" + programaIes.getDddTelefoneProgramaIes() + ")" + programaIes.getTelefoneProgramaIes(), programaIes.getRamalProgramaIes(), 
					programaIes.getEmailProgramaIes(), programaIes.getUrlProgramaIes()
				});
			}
		}
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}	
	
	/**
	 * Responsável por carregar os dados da proposta do programa
	 *
	 */
	public void carregarProposta() {
		FormularioMetadadoPrograma formulario = getDao(FormularioMetadadoProgramaDao.class).findProjetadoColetaOnline(objView.getCalendario().getAnoBase(), 0, 
				objView.getIdModalidade(), false, objView.isProgramaFormacao());
		if(ValidatorUtil.isEmpty(listaMetadadosPrograma)){
			if(formulario.isAvancado())
				listaMetadadosPrograma = preparaMetadados(getDao(FormularioMetadadoProgramaDao.class).findMetadados(formulario.getId()));
			else
				listaMetadadosPrograma = envioColetaDao.findProposta(objView.getId());
		}
		exibirProposta = true;
	}
	
	private List<MetadadosPrograma> preparaMetadados(List<MetadadosPrograma> metadados) {
		for (MetadadosPrograma metadado : metadados) {
			metadado.setItens(getDao(FormularioDinamicoProgramaDao.class).findItensComValores(metadado.getId(), objView.getIdPrograma()));
		}
		return metadados;
	}

	public void carregarLinhasPublico() {
		linhas = envioColetaDao.findLinhasPesquisa(objView.getId(), paginacaoLinha.getPaginacao());
		exibirLinhas = true;
	}
	
	/**
	 * Responsável por carregar os dados das linhas de pesquisa
	 *
	 */
	public void carregarLinhas() {
		if(ValidatorUtil.isEmpty(linhas))
			linhas = envioColetaDao.findLinhasPesquisa(objView.getId(), null);
	}
	
	/**
	 * Gera arquivo XLS com as informações das linhas de pesquisa
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSLinhas() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Nome", "Descrição", "Área de Concentração", "Data de Início", "Data de Fim", 
				"Projeto de Pesquisa", "Área de Concentração", "Natureza", "Situação"});
		
		List<AddContexto> addContextos = getDao(AddContextoDao.class).findByIdAddFotoPrograma(objView.getId());
		for (AddContexto addContexto : addContextos) {
			linhasXLS.add(new String[]{addContexto.getNomeLinhaPesquisa(), addContexto.getDescricaoLinhaPesquisa(), addContexto.getNomeAreaConcentracao(), 
				addContexto.getDataInicioLinha() == null ? "-" : CalendarUtil.format(addContexto.getDataInicioLinha(), "dd/MM/yyyy"),
				addContexto.getDataFimLinha() == null ? "-" : CalendarUtil.format(addContexto.getDataFimLinha(), "dd/MM/yyyy"),
				addContexto.getNomeProjeto(), addContexto.getNomeAreaConcentracao(), addContexto.getNomeNaturezaProjeto(),
				addContexto.getNomeTipoSituacaoAtual()
			});
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}


    public String gerarXLSMinterDinter() throws IOException{

        List<String[]> linhasXLS = new ArrayList<String[]>();

        linhasXLS.add(new String[]{"Descrição", "Início", "Fim", "Total de Vagas Previsto", "Local de Execução","Coordenador Promotora"});


        for (AddMinterDinter md : listaMinterDinter) {

            linhasXLS.add(new String[]{
                    md.getDescricao(),
                    md.getInicio() == null ? "-" : CalendarUtil.format(md.getInicio(), "dd/MM/yyyy"),
                    md.getFim() == null ? "-" : CalendarUtil.format(md.getFim(), "dd/MM/yyyy"),
                    md.getNumeroVagasPrevisto()+"",
                    md.getNomeMunicipioExecucao(),
                    md.getNmPessoaCoordPromo()
            });
        }

        return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
    }

	
	public void carregarProjetosPublico() {
		projetos = envioColetaDao.findProjetosPesquisa(objView.getId(), paginacaoProjeto.getPaginacao());
		exibirProjetos = true;
	}
	
	/**
	 * Responsável por carregar os dados dos projetos de pesquisa
	 *
	 */
	public void carregarProjetos(){
		if(ValidatorUtil.isEmpty(projetos))
			projetos = envioColetaDao.findProjetosPesquisa(objView.getId(), null);
		
	}
	
	/**
	 * Gera arquivo XLS com as informações dos projetos de pesquisa
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSProjetos() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Programa", "Nome", "Linha de Pesquisa", "Área de Concentração", "Data de Início", "Natureza do Projeto", 
				"Situação do Projeto", "Data da Situação", "Descrição", "Alunos de Especialização Envolvidos", "Membro", "Categoria", 
				"Início do Vínculo", "Fim do Vínculo", "Financiador", "Natureza do Financiamento", "Início", "Fim"});
		
		if(ValidatorUtil.isNotEmpty(projetos)){
			List<Long> idsAddContexto = new ArrayList<Long>();
			List<ProjetoPesquisa> projetoXls = envioColetaDao.findProjetosPesquisa(objView.getId(), null);
			for (ProjetoPesquisa projeto : projetoXls){
				idsAddContexto.add(projeto.getId());
			}
			
			List<AddContexto> addContextos = getDao(AddContextoDao.class).findProjetosByIds(idsAddContexto);
			getDao(AddMembroProjetoDao.class).fillMembroProjeto(addContextos);
			getDao(AddFinanciadorProjetoDao.class).fillFinanciadoresProjeto(addContextos);
			
			for (AddContexto addContexto : addContextos) {
				if (ValidatorUtil.isNotEmpty(addContexto.getAddMembros())) {
					for (AddMembroProjeto membro : addContexto.getAddMembros()) {
						String nomeMembro = "";
						if (membro.isResponsavelProjeto())
							nomeMembro = "(Responsável) ";
						String categoriaMembro = null;
							
						if(ValidatorUtil.isNotEmpty(membro.getAddDiscente())) {
							nomeMembro += membro.getAddDiscente().getNome();
							categoriaMembro = "Discente - " + membro.getAddDiscente().getNmGrauAcademico();
						} else if(ValidatorUtil.isNotEmpty(membro.getAddDocente())) {
							nomeMembro += membro.getAddDocente().getNome();
							categoriaMembro = "Docente";
						} else if(ValidatorUtil.isNotEmpty(membro.getAddParticipante())) {
							nomeMembro += membro.getAddParticipante().getNome();
							categoriaMembro = "Participante Externo";
						} else if (ValidatorUtil.isNotEmpty(membro.getAddPosDoc())) {
							nomeMembro += membro.getAddPosDoc().getNomePessoaPosDoc();
							categoriaMembro = "Pós-Doc";
						}
						linhasXLS.add(new String[]{addContexto.getAddPrograma().getNomePrograma(), addContexto.getNomeProjeto(), addContexto.getNomeLinhaPesquisa(),
							addContexto.getNomeAreaConcentracao(), CalendarUtil.format(addContexto.getDataInicio(), "dd/MM/yyyy"), addContexto.getNomeNaturezaProjeto(),
							addContexto.getNomeTipoSituacaoAtual(), CalendarUtil.format(addContexto.getDataSituacaoAtual(), "dd/MM/yyyy"), addContexto.getDescricaoProjeto(),
							String.valueOf(addContexto.getQtdAlunosEspecializacao()), nomeMembro, categoriaMembro, 
							membro.getDataInicio() == null ? "-" : CalendarUtil.format(membro.getDataInicio(), "dd/MM/yyyy"),
							membro.getDataFim() == null ? "-" : CalendarUtil.format(membro.getDataFim(), "dd/MM/yyyy"), "", "", "", ""
						});
					}
				}
				
				if (ValidatorUtil.isNotEmpty(addContexto.getAddFinanciadores())) {
					for (AddFinanciadorProjeto financiador : addContexto.getAddFinanciadores()) {
						linhasXLS.add(new String[]{addContexto.getAddPrograma().getNomePrograma(), addContexto.getNomeProjeto(), addContexto.getNomeLinhaPesquisa(),
							addContexto.getNomeAreaConcentracao(), CalendarUtil.format(addContexto.getDataInicio(), "dd/MM/yyyy"), addContexto.getNomeNaturezaProjeto(),
							addContexto.getNomeTipoSituacaoAtual(), CalendarUtil.format(addContexto.getDataSituacaoAtual(), "dd/MM/yyyy"), addContexto.getDescricaoProjeto(),
							String.valueOf(addContexto.getQtdAlunosEspecializacao()), "", "", "", "",  
							financiador.getAddFinanciador().getNome() + " - (" + financiador.getAddFinanciador().getNomeProgramaFomento() + ")", 
							financiador.getNomeNaturezaFinanciamento(), 
							financiador.getDataInicio() == null ? "-" : CalendarUtil.format(financiador.getDataInicio(), "dd/MM/yyyy"), 
							financiador.getDataFim() == null ? "-" : CalendarUtil.format(financiador.getDataFim(), "dd/MM/yyyy")
						});
					}
				}
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	public void carregarDisciplinasPublico() {
		disciplinas = envioColetaDao.findDisciplinas(objView.getId(), paginacaoDisciplina.getPaginacao());
		exibirDisciplinas = true;
	}
	
	/**
	 * Responsável por carregar os dados das disciplinas
	 *
	 */
	public void carregarDisciplinas() {
		if(ValidatorUtil.isEmpty(disciplinas))
			disciplinas = envioColetaDao.findDisciplinas(objView.getId(), null);
	}
	
	/**
	 * Gera arquivo XLS com as informações das Disciplinas
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSDisciplinas() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Instituição de Ensino", "Programa", "Disciplina", "Sigla", "Número", "Créditos", "Período de Vigência", 
				"Disciplina obrigatória", "Ementa", "Bibliografia", "Curso", "Nível", "Carga Horária"});
		
		if(ValidatorUtil.isNotEmpty(disciplinas)){
			List<Long> idsDisciplina = new ArrayList<Long>();
			List<Disciplina> disciplinasXLS = envioColetaDao.findDisciplinas(objView.getId(), null);
			for (Disciplina d : disciplinasXLS){
				idsDisciplina.add(d.getId());
			}
			
			List<AddDisciplina> disciplinas = getDao(AddDisciplinaDao.class).findByIds(idsDisciplina);
			for (AddDisciplina disciplina : disciplinas) {
				String obrigatoria = "Não";
				if (disciplina.isObrigatoria())
					obrigatoria = "Sim";
				linhasXLS.add(new String[]{disciplina.getAddProgramaIes().getNomeIes(), disciplina.getAddPrograma().getNomePrograma(), 
					disciplina.getNomeDisciplina(), disciplina.getSiglaDisciplina(), disciplina.getNumeroDisciplina(),
					String.valueOf(disciplina.getQtdCreditos()), 
					(disciplina.getDataInicio() == null ? "-" : CalendarUtil.format(disciplina.getDataInicio(), "dd/MM/yyyy")) + " a " +
					(disciplina.getDataFim() == null ? "-" : CalendarUtil.format(disciplina.getDataFim(), "dd/MM/yyyy")), obrigatoria,
					disciplina.getEmenta(), disciplina.getBibliografia(), disciplina.getAddCurso().getNome(), disciplina.getAddCurso().getNmGrauAcademico(), 
					String.valueOf(disciplina.getAddCurso().getCreditoCargaHoraria() * disciplina.getQtdCreditos())
				});
				
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	public void carregarTurmasPublico() {
		turmas = envioColetaDao.findTurmas(objView.getId(), paginacaoTurma.getPaginacao());
		exibirTurmas = true;
	}
	
	/**
	 * Responsável por carregar os dados das turmas
	 *
	 */
	public void carregarTurmas() {
		if(ValidatorUtil.isEmpty(turmas))
			turmas = envioColetaDao.findTurmas(objView.getId(), null);
	}
	
	/**
	 * Gera arquivo XLS com as informações das Turmas
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSTurmas() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Instituição de Ensino", "Programa", "Período/Ano", "Turma", "Disciplina", "Créditos", "Curso", "Carga Horária", 
			"Docente", "Categoria", "Carga Horária", "Carga Horária Total"});
		
		if(!ValidatorUtil.isEmpty(turmas)){
			List<AddDisciplinaTurmaDocente> addTurmas = getDao(AddDisciplinaTurmaDocenteDao.class).findByIdAddPrograma(objView.getId());
			for (AddDisciplinaTurmaDocente addTurma : addTurmas) {
				linhasXLS.add(new String[]{addTurma.getAddProgramaIes().getNomeIes(), addTurma.getAddPrograma().getNomePrograma(), addTurma.getPeriodoAno(),
					addTurma.getNomeTurma(), addTurma.getAddDisciplina().getDescricao(), String.valueOf(addTurma.getAddDisciplina().getQtdCreditos()),
					addTurma.getAddDisciplina().getAddCurso().getNome(), String.valueOf(addTurma.getAddDisciplina().getAddCurso().getCreditoCargaHoraria()),
					addTurma.isResponsavelTurma() ? "(Responsável) " + addTurma.getNome() : addTurma.getNome(), addTurma.getCategoria(), String.valueOf(addTurma.getQtdCargaHoraria()),
					String.valueOf(addTurma.getAddDisciplina().getQtdCreditos() * addTurma.getAddDisciplina().getAddCurso().getCreditoCargaHoraria())
				});
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	public void carregarDocentesPublico() {
		docentes = envioColetaDao.findDocentes(objView.getId(), paginacaoDocente.getPaginacao());
		exibirDocentes = true;
	}
	
	/**
	 * Responsável por carregar os dados dos docentes.
	 *
	 */
	public void carregarDocentes() {
		if(ValidatorUtil.isEmpty(docentes))
			docentes = envioColetaDao.findDocentes(objView.getId(), null);
	}
	
	/**
	 * Gera arquivo XLS com as informações dos Docentes
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSDocentes() throws IOException{
		List<String[]> linhasXLS = new ArrayList<String[]>();
		boolean portalPublico = getParameterBoolean("portalPublico");
		
		if (portalPublico) {
			linhasXLS.add(new String[]{"Nome", "Abreviatura", "Nacionalidade", "Data de Nascimento", "Sexo", "E-mail", "Nível", "Ano da Titulação",  "Área de Conhecimento", "País da Instituição", 
				"Instituição", "Tipo de Vínculo com a Instituição", "Regime de Trabalho", "Categoria", "Carga Horária Semanal", "Ínicio", "Fim", "Mestrado Acadêmico", "Mestrado Profissional", 
				"Doutorado", "Doutorado Profissional", "Tutoria", "Monografia em Graduação", "Iniciação Científica", "Disciplinas na Graduação", "Carga Horária Anual na Graduação", "Motivo do Afastamento", "Data de Ínicio", 
				"Data de Fim", "Instituição de Ensino Superior do Afastamento"});
		} else {
			linhasXLS.add(new String[]{"Nome", "Abreviatura", "Nacionalidade", "Data de Nascimento", "Sexo", "E-mail", "Tipo de Documento", "Número do Documento", "ORCid", "País do Documento", 
				"Nível", "Ano da Titulação",  "Área de Conhecimento", "País da Instituição", "Instituição", "Tipo de Vínculo com a Instituição", "Regime de Trabalho", 
				"Categoria", "Carga Horária Semanal", "Início da Carga horária", "Fim da Carga horária", "Mestrado Acadêmico", "Mestrado Profissional", "Doutorado", "Doutorado Profissional", "Tutoria",
				"Monografia em Graduação", "Iniciação Científica", "Disciplinas na Graduação", "Carga Horária Anual na Graduação",
				"Motivo do Afastamento", "Data de Ínicio", "Data de Fim", "Instituição de Ensino Superior do Afastamento"});
		}
		
		if(ValidatorUtil.isNotEmpty(docentes)){
			List<Long> idsDocentes = new ArrayList<Long>();
			List<Docente> docentesXls = envioColetaDao.findDocentes(objView.getId(), null);
			
			for (Docente d : docentesXls){
				idsDocentes.add(d.getId());
			}

		
		    
			List<AddDocente> addDocentes = getDao(AddDocenteDao.class).findByIds(idsDocentes, portalPublico);

			for (AddDocente addDocente : addDocentes) {
				for (AddCategoriaDocente addCategoria : addDocente.getCategorias()) {
					if (portalPublico) {
						linhasXLS.add(new String[]{addDocente.getNome(), addDocente.getNomeAbnt(), addDocente.getNacionalidade(), CalendarUtil.format(addDocente.getDataNascimento(), "dd/MM/yyyy"),
							addDocente.getDescricaoSexo(), addDocente.getEmail(), addDocente.getNmGrauAcademico(), CalendarUtil.format(addDocente.getDataFimTitulacao(), "yyyy"), 
							addDocente.getNomeAreaFormacao(), addDocente.getPaisIesTitulacao(), addDocente.getNomeIesTitulacao(), addDocente.getNomeTipoVinculoIes(), addDocente.getRegimeTrabalho(), 
							addCategoria.getDenominacao(), String.valueOf(addCategoria.getCargaHorariaSemanal()), CalendarUtil.format(addCategoria.getDataInicio(), "dd/MM/yyyy"), 
							addCategoria.getDataFim() == null ? "" : CalendarUtil.format(addCategoria.getDataFim(), "dd/MM/yyyy"), String.valueOf(addDocente.getQtdOrientacaoMestrado()),
							String.valueOf(addDocente.getQtdOrientacaoMestradoProf()), String.valueOf(addDocente.getQtdOrientacaoDoutorado()), String.valueOf(addDocente.getQtdOrientacaoDoutoradoProf()), String.valueOf(addDocente.getQtdOrientandoTutoria()), 
							String.valueOf(addDocente.getQtdOrientandoProjetoFinal()), String.valueOf(addDocente.getQtdOrientandoIniciacaoCientifica()), String.valueOf(addDocente.getQtdDisciplinas()), 
							String.valueOf(addDocente.getCargaHorariaAnualGraduacao()), addDocente.getMotivoAfastamento() == null ? "" : addDocente.getMotivoAfastamento(), 
							addDocente.getDataInicioAfastamento() == null ? "" : CalendarUtil.format(addDocente.getDataInicioAfastamento(), "dd/MM/yyyy"),
							addDocente.getDataFimAfastamento() == null ? "" : CalendarUtil.format(addDocente.getDataFimAfastamento(), "dd/MM/yyyy"), 
							addDocente.getIesAfastamento() == null ? "" : addDocente.getIesAfastamento() 
						});
					} else {
						linhasXLS.add(new String[]{addDocente.getNome(), addDocente.getNomeAbnt(), addDocente.getNacionalidade(), CalendarUtil.format(addDocente.getDataNascimento(), "dd/MM/yyyy"),
							addDocente.getDescricaoSexo(), addDocente.getEmail(), addDocente.getTipoDocumento(), addDocente.getNumeroDocumento(), addDocente.getNumeroORCid(), addDocente.getPaisDocumento(), addDocente.getNmGrauAcademico(),
							CalendarUtil.format(addDocente.getDataFimTitulacao(), "yyyy"), addDocente.getNomeAreaFormacao(), addDocente.getPaisIesTitulacao(), addDocente.getNomeIesTitulacao(),
							addDocente.getNomeTipoVinculoIes(), addDocente.getRegimeTrabalho(), addCategoria.getDenominacao(), String.valueOf(addCategoria.getCargaHorariaSemanal()), 
							CalendarUtil.format(addCategoria.getDataInicio(), "dd/MM/yyyy"), addCategoria.getDataFim() == null ? "" : CalendarUtil.format(addCategoria.getDataFim(), "dd/MM/yyyy"), 
							String.valueOf(addDocente.getQtdOrientacaoMestrado()), String.valueOf(addDocente.getQtdOrientacaoMestradoProf()), String.valueOf(addDocente.getQtdOrientacaoDoutorado()), String.valueOf(addDocente.getQtdOrientacaoMestradoProf()),
							String.valueOf(addDocente.getQtdOrientandoTutoria()), String.valueOf(addDocente.getQtdOrientandoProjetoFinal()), String.valueOf(addDocente.getQtdOrientandoIniciacaoCientifica()), 
							String.valueOf(addDocente.getQtdDisciplinas()), String.valueOf(addDocente.getCargaHorariaAnualGraduacao()), addDocente.getMotivoAfastamento() == null ? "" : addDocente.getMotivoAfastamento(), 
							addDocente.getDataInicioAfastamento() == null ? "" : CalendarUtil.format(addDocente.getDataInicioAfastamento(), "dd/MM/yyyy"),
							addDocente.getDataFimAfastamento() == null ? "" : CalendarUtil.format(addDocente.getDataFimAfastamento(), "dd/MM/yyyy"), 
							addDocente.getIesAfastamento() == null ? "" : addDocente.getIesAfastamento()
						});
					}
				}
			}
		}
		
		realizarDownloadArquivo(XlsUtil.gerarXLSFile(linhasXLS), "xls", "relatorio");
		return null;
	}
	
	public void carregarDiscentesPublico() {
		discentes = envioColetaDao.findDiscentes(objView.getId(), paginacaoDiscente.getPaginacao());
		exibirDiscentes = true;
	}
	
	/**
	 * Responsável por carregar os dados dos discentes
	 *
	 */
	public void carregarDiscentes() {
		if(ValidatorUtil.isEmpty(discentes))
			discentes = envioColetaDao.findDiscentes(objView.getId(), null);
	}
	
	/**
	 * Gera arquivo XLS com as informações dos Discentes
	 * 
	 * @return
	 * @throws IOException 
	 * @throws DAOException 
	 */
	public String gerarXLSDiscentes() throws IOException {
		List<String[]> linhasXLS = new ArrayList<String[]>();
		boolean portalPublico = getParameterBoolean("portalPublico");
		
		if (portalPublico) {
			linhasXLS.add(new String[]{"Nome", "Sexo", "Nacionalidade", "Abreviatura", "E-mail", /*"Raça/Cor", "Portador de Necessidades Especiais", */ "Nível", "Curso", "Data da Matrícula", "Situação", "Data da Situação", 
				"Possui autorização para complementação de bolsa", "Orientador", "Período de Orientação", "Principal", "Tipo da Bolsa", "Financiador", "Programa de Fomento", "IES", "Nível da Bolsa", "Situação", "Período"});
		} else {
			linhasXLS.add(new String[]{"Tipo de Documento", "Número do Documento", "ORCid", "Nome", "Data de Nascimento", "Sexo", "Nacionalidade", "Abreviatura", "E-mail", "Raça/Cor", "Portador de Necessidades Especiais", "Nível", "Curso",
				"Data da Matrícula", "Situação", "Data da Situação", "Possui autorização para complementação de bolsa", "Orientador", "Período de Orientação", "Principal", "Tipo da Bolsa", "Financiador",
				"Programa de Fomento", "IES", "Nível da Bolsa", "Situação", "Período"});
		}
		
		if(ValidatorUtil.isNotEmpty(discentes)){
			List<Long> idsDiscente = new ArrayList<Long>();
			List<Discente> discenteXls = envioColetaDao.findDiscentes(objView.getId(), null);
			for (Discente d : discenteXls){
				idsDiscente.add(d.getId());
			}
			
			List<AddDiscente> addDiscentes = getDao(AddDiscenteDao.class).findByIds(idsDiscente, portalPublico);
			for (AddDiscente addDiscente : addDiscentes) {
				String autorizaComplFinanceira = "Não";
				if (addDiscente.isAutorizaComplFinanceira())
					autorizaComplFinanceira = "Sim";
				String principal = "Não";
				if (addDiscente.getAddOrientacao().isPrincipal())
					principal = "Sim";
				
				if (portalPublico) {
					if (ValidatorUtil.isNotEmpty(addDiscente.getBolsas())) {
						for (AddBolsaDiscente addBolsa : addDiscente.getBolsas()) {
							linhasXLS.add(new String[]{addDiscente.getNome(), addDiscente.getDescricaoSexo(), addDiscente.getPaisNacionalidade(), addDiscente.getAbreviatura(), addDiscente.getEmail(), 
								/*addDiscente.getNmRacaCor() == null ? "-" : addDiscente.getNmRacaCor(), addDiscente.getNecessidadeEspecial() == null ? "-" : (addDiscente.getNecessidadeEspecial() == true ? "Sim" : "Não"), */
								addDiscente.getDenominacao(), addDiscente.getAddCurso().getNome(),
								CalendarUtil.format(addDiscente.getDataMatricula(), "dd/MM/yyyy"), addDiscente.getSituacao(), CalendarUtil.format(addDiscente.getDataSituacao(), "dd/MM/yyyy"), autorizaComplFinanceira,
								addDiscente.getAddOrientacao().getNome(), addDiscente.getAddOrientacao().getDataInicio() == null ? "" : CalendarUtil.format(addDiscente.getAddOrientacao().getDataInicio(), "dd/MM/yyyy") 
								+ " a " + (addDiscente.getAddOrientacao().getDataFim() == null ? "" : CalendarUtil.format(addDiscente.getAddOrientacao().getDataFim(), "dd/MM/yyyy")), principal,
								addBolsa.getTipoBolsaString(), addBolsa.getNomeFinanciador(), addBolsa.getSgProgramaCapes(), 
								addBolsa.getSiglaOuNomeIes(), addBolsa.getModalidadeBolsa(), 
								addBolsa.getSituacao(),	addBolsa.getDataInicio() == null ? "" : CalendarUtil.format(addBolsa.getDataInicio(), "dd/MM/yyyy") + " a " + 
								(addBolsa.getDataFim() == null ? "" : CalendarUtil.format(addBolsa.getDataFim(), "dd/MM/yyyy"))
							});
						}
					} else {
						linhasXLS.add(new String[]{addDiscente.getNome(), addDiscente.getDescricaoSexo(), addDiscente.getPaisNacionalidade(), addDiscente.getAbreviatura(), addDiscente.getEmail(), 
							addDiscente.getNmRacaCor() == null ? "-" : addDiscente.getNmRacaCor(), addDiscente.getNecessidadeEspecial() == null ? "-" : (addDiscente.getNecessidadeEspecial() == true ? "Sim" : "Não"), 
							addDiscente.getDenominacao(), addDiscente.getAddCurso().getNome(), CalendarUtil.format(addDiscente.getDataMatricula(), "dd/MM/yyyy"), addDiscente.getSituacao(), 
							CalendarUtil.format(addDiscente.getDataSituacao(), "dd/MM/yyyy"), autorizaComplFinanceira,
							addDiscente.getAddOrientacao().getNome(), addDiscente.getAddOrientacao().getDataInicio() == null ? "" : CalendarUtil.format(addDiscente.getAddOrientacao().getDataInicio(), "dd/MM/yyyy") 
							+ " a " + (addDiscente.getAddOrientacao().getDataFim() == null ? "" : CalendarUtil.format(addDiscente.getAddOrientacao().getDataFim(), "dd/MM/yyyy")), principal, "", "", "", "", ""
						});
					}
				} else {
					if (ValidatorUtil.isNotEmpty(addDiscente.getBolsas())) {
						for (AddBolsaDiscente addBolsa : addDiscente.getBolsas()) {
							linhasXLS.add(new String[]{addDiscente.getTipoDocumento(), addDiscente.getNumeroDocumento(), addDiscente.getNumeroORCid(), addDiscente.getNome(), CalendarUtil.format(addDiscente.getDataNascimento(), "dd/MM/yyyy"), 
								addDiscente.getDescricaoSexo(), addDiscente.getPaisNacionalidade(), addDiscente.getAbreviatura(), addDiscente.getEmail(), addDiscente.getNmRacaCor() == null ? "-" : addDiscente.getNmRacaCor(), 
								(addDiscente.getNecessidadeEspecial() == null ? "-" : (addDiscente.getNecessidadeEspecial() == true ? "Sim" : "Não")), addDiscente.getDenominacao(), addDiscente.getAddCurso().getNome(),
								CalendarUtil.format(addDiscente.getDataMatricula(), "dd/MM/yyyy"), addDiscente.getSituacao(), CalendarUtil.format(addDiscente.getDataSituacao(), "dd/MM/yyyy"), autorizaComplFinanceira,
								addDiscente.getAddOrientacao().getNome(), addDiscente.getAddOrientacao().getDataInicio() == null ? "" : CalendarUtil.format(addDiscente.getAddOrientacao().getDataInicio(), "dd/MM/yyyy") 
								+ " a " + (addDiscente.getAddOrientacao().getDataFim() == null ? "" : CalendarUtil.format(addDiscente.getAddOrientacao().getDataFim(), "dd/MM/yyyy")), principal,
								addBolsa.getTipoBolsaString(), addBolsa.getNomeFinanciador(), addBolsa.getSgProgramaCapes(), 
								addBolsa.getSiglaOuNomeIes(), addBolsa.getModalidadeBolsa(), 
								addBolsa.getSituacao(), addBolsa.getDataInicio() == null ? "" : CalendarUtil.format(addBolsa.getDataInicio(), "dd/MM/yyyy") + " a " + 
								addBolsa.getNomeFinanciador(), addBolsa.getSgProgramaCapes(), addBolsa.getSgIes(), addBolsa.isBolsaSgbCapes()?"-":addBolsa.getSituacao(), 
								addBolsa.getDataInicio() == null ? "" : CalendarUtil.format(addBolsa.getDataInicio(), "dd/MM/yyyy") + " a " + 
								(addBolsa.getDataFim() == null ? "" : CalendarUtil.format(addBolsa.getDataFim(), "dd/MM/yyyy"))
							});
						}
					} else {
						linhasXLS.add(new String[]{addDiscente.getTipoDocumento(), addDiscente.getNumeroDocumento(), addDiscente.getNome(), CalendarUtil.format(addDiscente.getDataNascimento(), "dd/MM/yyyy"), 
							addDiscente.getDescricaoSexo(), addDiscente.getPaisNacionalidade(), addDiscente.getAbreviatura(), addDiscente.getEmail(), addDiscente.getNmRacaCor() == null ? "-" : addDiscente.getNmRacaCor(),
							(addDiscente.getNecessidadeEspecial() == null ? "-" : (addDiscente.getNecessidadeEspecial() == true ? "Sim" : "Não")), addDiscente.getDenominacao(), addDiscente.getAddCurso().getNome(),
							CalendarUtil.format(addDiscente.getDataMatricula(), "dd/MM/yyyy"), addDiscente.getSituacao(), CalendarUtil.format(addDiscente.getDataSituacao(), "dd/MM/yyyy"), autorizaComplFinanceira,
							addDiscente.getAddOrientacao().getNome(), addDiscente.getAddOrientacao().getDataInicio() == null ? "" : CalendarUtil.format(addDiscente.getAddOrientacao().getDataInicio(), "dd/MM/yyyy") 
							+ " a " + (addDiscente.getAddOrientacao().getDataFim() == null ? "" : CalendarUtil.format(addDiscente.getAddOrientacao().getDataFim(), "dd/MM/yyyy")), principal, "", "", "", "", ""
						});
					}
				}
			}
		}
		
		realizarDownloadArquivo(XlsUtil.gerarXLSFile(linhasXLS), "xls", "relatorio");
		return null;
	}
	
	public void carregarParticipantesPublico() {
		participantes = envioColetaDao.findParticipantes(objView.getId(), paginacaoParticipante.getPaginacao());
		exibirParticipantes = true;
	}
	
	/**
	 * Responsável por carregar os dados dos participantes externos
	 * 
	 * @throws DAOException
	 */
	public void carregarParticipantes() {
		if(ValidatorUtil.isEmpty(participantes))
			participantes = envioColetaDao.findParticipantes(objView.getId(), null);
	}
	
	/**
	 * Gera arquivo XLS com as informações dos Participantes Externos
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSParticipantes() throws IOException{
		List<String[]> linhasXLS = new ArrayList<String[]>();
		boolean portalPublico = getParameterBoolean("portalPublico");
		
		if (portalPublico) {
			linhasXLS.add(new String[]{"Nome", "Sexo", "Nacionalidade", "Abreviatura", "E-mail", "País da Instituição de Origem", "Instituição de Origem", 
				"Tipo de Participação", "Período", "Nível", "Ano da Titulação", "Área de Conhecimento", "País da Instituição", "Instituição da Titulaçao"});
		} else {
			linhasXLS.add(new String[]{"Tipo de Documento", "Número do Documento", "ORCid", "Nome", "Data de Nascimento", "Sexo", "Nacionalidade", "Abreviatura", "E-mail",
				"País da Instituição de Origem", "Instituição de Origem", "Tipo de Participação", "Período", "Nível", "Ano da Titulação", "Área de Conhecimento",
				"País da Instituição", "Instituição da Titulaçao"});
		}
		
		if(ValidatorUtil.isNotEmpty(participantes)){
			List<Long> idsParticipante = new ArrayList<Long>();
			List<ParticipanteProgramaIes> participanteXls = envioColetaDao.findParticipantes(objView.getId(), null);
			for (ParticipanteProgramaIes p : participanteXls){
				idsParticipante.add(p.getIdAddParticipante());
			}
			
			List<AddParticipanteExterno> addParticipantes = getDao(AddParticipanteExternoDao.class).findByIds(idsParticipante, portalPublico);
			for (AddParticipanteExterno addParticipante : addParticipantes) {
				for (AddTipoParticipacao tipoParticipacao : addParticipante.getTiposParticipacao()) {
					if (portalPublico) {
						linhasXLS.add(new String[]{addParticipante.getNome(), addParticipante.getDescricaoSexo(), 
							addParticipante.getNacionalidade(), addParticipante.getAbreviatura(), addParticipante.getEmail(), addParticipante.getPaisIesOrigem(), addParticipante.getNomeIesOrigem(), 
							tipoParticipacao.getTipoParticipacao(), (tipoParticipacao.getDataInicio() == null ? "" : CalendarUtil.format(tipoParticipacao.getDataInicio(), "dd/MM/yyyy")) + " a " +
							(tipoParticipacao.getDataFim() == null ? "" : CalendarUtil.format(tipoParticipacao.getDataFim(), "dd/MM/yyyy")),
							addParticipante.getNmGrauAcademico(), addParticipante.getDataFimTitulacao() == null ? " - " : CalendarUtil.format(addParticipante.getDataFimTitulacao(), "yyyy"),
							addParticipante.getNomeAreaFormacao(), addParticipante.getPaisIesTitulacao(), addParticipante.getNomeIesTitulacao()
						});
					} else {
						linhasXLS.add(new String[]{addParticipante.getTipoDocumento(), addParticipante.getNumeroDocumento(), addParticipante.getNumeroORCid(), addParticipante.getNome(),
							CalendarUtil.format(addParticipante.getDataNascimento(), "dd/MM/yyyy"), addParticipante.getDescricaoSexo(), addParticipante.getNacionalidade(),
							addParticipante.getAbreviatura(), addParticipante.getEmail(), addParticipante.getPaisIesOrigem(), addParticipante.getNomeIesOrigem(), tipoParticipacao.getTipoParticipacao(),
							(tipoParticipacao.getDataInicio() == null ? "" : CalendarUtil.format(tipoParticipacao.getDataInicio(), "dd/MM/yyyy")) + " a " +
							(tipoParticipacao.getDataFim() == null ? "" : CalendarUtil.format(tipoParticipacao.getDataFim(), "dd/MM/yyyy")),
							addParticipante.getNmGrauAcademico(), addParticipante.getDataFimTitulacao() == null ? " - " : CalendarUtil.format(addParticipante.getDataFimTitulacao(), "yyyy"),
							addParticipante.getNomeAreaFormacao(), addParticipante.getPaisIesTitulacao(), addParticipante.getNomeIesTitulacao()
						});
					}
				}
			}
		}
		
		realizarDownloadArquivo(XlsUtil.gerarXLSFile(linhasXLS), "xls", "relatorio");
		return null;
	}
	
	public void carregarFinanciadoresPublico() {
		financiadores = envioColetaDao.findFinanciadores(objView.getId(), paginacaoFinanciador.getPaginacao());
		exibirFinanciadores = true;
	}
	
	/**
	 * Responsável por carregar os dados dos financiadores
	 *
	 */
	public void carregarFinanciadores() {
		if(ValidatorUtil.isEmpty(financiadores))
			financiadores = envioColetaDao.findFinanciadores(objView.getId(), null);
	}

	/**
	 * Gera arquivo XLS com as informações dos Financiadores
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSFinanciadores() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Tipo Documento", "Número do Documento", "Nome", "Status Jurídico", "Classe CNAE", "SubClasse CNAE", "Natureza Jurídica", "Sexo", 
				"País", "Site", "Situação", "Programa Fomento"});
		
		if(ValidatorUtil.isNotEmpty(financiadores)){
			List<Long> idsFinanciador = new ArrayList<Long>();
			List<ProgramaFinanciador> financiadoreXls = envioColetaDao.findFinanciadores(objView.getId(), null);
			for (ProgramaFinanciador pf : financiadoreXls){
				idsFinanciador.add(pf.getFinanciador().getId());
			}
			
			List<AddFinanciador> addFinanciadores = getDao(AddFinanciadorDao.class).findByIds(idsFinanciador);
			for (AddFinanciador addFinanciador : addFinanciadores) {
				linhasXLS.add(new String[]{addFinanciador.getTipoDocumento(), addFinanciador.getNumeroDocumento(), addFinanciador.getNome(), addFinanciador.getStatusJuridico(),
					addFinanciador.getClasseCnae(), addFinanciador.getSubClasseCnae(), addFinanciador.getNaturezaJuridica(), addFinanciador.getSexo(), addFinanciador.getPaisDocumento(),
					addFinanciador.getSite(), addFinanciador.getSituacao(), addFinanciador.getNomeProgramaFomento()
				});
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Responsável por carregar os dados das produções intelectuais.
	 *
	 */
	public void carregarProducoes() {
		if(ValidatorUtil.isEmpty(producoes)){
			producoes = new HashMap<Long, List<Producao>>();
			
			List<Producao> listaProducoes = envioColetaDao.findProducoes(objView.getId(), 0, null);
			for (Producao p : listaProducoes){
				if (!producoes.containsKey(p.getTipo().getId())){
					producoes.put(p.getTipo().getId(), new ArrayList<Producao>());
				}
				producoes.get(p.getTipo().getId()).add(p);
			}
		}
	}
	
	/**
	 * Responsável por carregar os dados das produçães intelectuais.
	 *
	 */
	public void carregarProducoesPublico() {
		carregarProducoesBibliograficas();
		carregarProducoesTecnicas();
		carregarProducoesArtisticas();
		
		exibirProducoes = true;
	}

	public void carregarProducoesBibliograficas() {
		producoesBibliograficas = envioColetaDao.findProducoesBibliograficas(objView.getId(), paginacaoProducaoBibliografica.getPaginacao());
	}
	
	public void carregarProducoesTecnicas() {
		producoesTecnicas = envioColetaDao.findProducoesTecnicas(objView.getId(), paginacaoProducaoTecnica.getPaginacao());
	}

	public void carregarProducoesArtisticas() {
		producoesArtisticas = envioColetaDao.findProducoesArtisticas(objView.getId(), paginacaoProducaoArtistica.getPaginacao());
	}
	
	/**
	 * Gera arquivo XLS com as informações das produções intelectuais
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSProducoes() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Sigla da IES", "Instituição de Ensino", "Código do Programa", "Programa", "Ano da Publicação", "Título", "Produção Glosada?", "Ordem", "Autor", "Categoria", "Tipo de Produção", "Subtipo", "Nome do Detalhamento", 
				"Valor do Detalhamento", "Área de Concentração", "Linha de Pesquisa", "Projeto de Pesquisa", "A Produção é vinculada a Trabalho de Conclusão?"});
		
		List<AddProducao> addProducoes = getDao(AddProducaoDao.class).findProducoesByIdFoto(objView.getId());
		getDao(AddDetalheProducaoDao.class).fillDetalhesProducao(addProducoes);
		
		for (AddProducao addProducao : addProducoes) {
			
			if (ValidatorUtil.isNotEmpty(addProducao.getAutores())) {
				for (AddAutorProducao addAutor : addProducao.getAutores()) {
					linhasXLS.add(new String[] {addProducao.getAddProgramaIes().getSiglaIes(), addProducao.getAddProgramaIes().getNomeIes(), addProducao.getAddPrograma().getCodigoPrograma(), 
						addProducao.getAddPrograma().getNomePrograma(), CalendarUtil.format(addProducao.getDataProducao(), "yyyy"), addProducao.getNome(), addProducao.isGlosa() ? "Sim" : "Não", 
						String.valueOf(addAutor.getNumeroOrdem()), addAutor.getNome(), addAutor.getCategoria(), addProducao.getTipoProducao(), addProducao.getSubtipoProducao(),  
						"", "", ValidatorUtil.isNotEmpty(addProducao.getAddContexto()) ? addProducao.getAddContexto().getNomeAreaConcentracao() : "NÃO INFORMADO", 
						ValidatorUtil.isNotEmpty(addProducao.getAddContexto()) ? addProducao.getAddContexto().getNomeLinhaPesquisa() : "NÃO INFORMADO", 
						ValidatorUtil.isNotEmpty(addProducao.getAddContexto()) ? addProducao.getAddContexto().getNomeProjeto() : "NÃO INFORMADO", addProducao.isTrabalhoVinculado() ? "Sim" : "Não"
					});
				}
			}
			
			if (ValidatorUtil.isNotEmpty(addProducao.getDetalhes())) {
				for (AddDetalheProducao addDetalhe : addProducao.getDetalhes()) {

				    if(addDetalhe.getValorItem().contains("2357-8114")) {
				        System.out.println("ITEM");
                    }

					linhasXLS.add(new String[] {addProducao.getAddProgramaIes().getSiglaIes(), addProducao.getAddProgramaIes().getNomeIes(), addProducao.getAddPrograma().getCodigoPrograma(), 
						addProducao.getAddPrograma().getNomePrograma(), CalendarUtil.format(addProducao.getDataProducao(), "yyyy"), addProducao.getNome(), addProducao.isGlosa() ? "Sim" : "Não", 
						"", "", "", addProducao.getTipoProducao(), addProducao.getSubtipoProducao(), addDetalhe.getItemFormulario(), addDetalhe.getValorItem(), 
						ValidatorUtil.isNotEmpty(addProducao.getAddContexto()) ? addProducao.getAddContexto().getNomeAreaConcentracao() : "NÃO INFORMADO", 
						ValidatorUtil.isNotEmpty(addProducao.getAddContexto()) ? addProducao.getAddContexto().getNomeLinhaPesquisa() : "NÃO INFORMADO", 
						ValidatorUtil.isNotEmpty(addProducao.getAddContexto()) ? addProducao.getAddContexto().getNomeProjeto() : "NÃO INFORMADO", addProducao.isTrabalhoVinculado() ? "Sim" : "Não"
					});
				}
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Responsável por carregar os dados das produçães relevantes
	 *
	 */
	public void carregarProducoesRelevantes() {
		if(ValidatorUtil.isEmpty(producoesRelevantes)){
			producoesRelevantes = new HashMap<Long, List<ProducaoRelevante>>();
			
			List<ProducaoRelevante> listaProducoesRelevantes = envioColetaDao.findProducoesRelevantes(objView.getId());
			for (ProducaoRelevante p : listaProducoesRelevantes){
				if (!producoesRelevantes.containsKey(p.getProducao().getTipo().getId())){
					producoesRelevantes.put(p.getProducao().getTipo().getId(), new ArrayList<ProducaoRelevante>());
				}
				producoesRelevantes.get(p.getProducao().getTipo().getId()).add(p);
			}
		}
		
		if(!ValidatorUtil.isEmpty(producoesRelevantes)) {
			exibirProducoesRelevantes = true;
		}
	}
	
	/**
	 * Gera arquivo XLS com as informações das produções relevantes
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSProducoesRelevantes() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Sigla da IES", "Instituição de Ensino", "Código do Programa", "Programa", "Ano da Publicação", "Título", "Produção Glosada?", "Ordem", "Autor", "Categoria", "Tipo de Produção", "Subtipo", "Nome do Detalhamento", 
				"Valor do Detalhamento", "Área de Concentração", "Linha de Pesquisa", "Projeto de Pesquisa", "A Produção é vinculada a Trabalho de Conclusão?"});
		
		if(!ValidatorUtil.isEmpty(producoesRelevantes)){
			for (Long item : producoesRelevantes.keySet()){
				List<Long> idsProducao = new ArrayList<Long>();
				for (ProducaoRelevante p : producoesRelevantes.get(item)){
					idsProducao.add(p.getProducao().getIdAddProducao());
				}
		
				List<AddProducao> addProducoes = getDao(AddProducaoDao.class).findProducoesByIds(idsProducao);
				getDao(AddDetalheProducaoDao.class).fillDetalhesProducao(addProducoes);
				for (AddProducao addProducao : addProducoes) {
					
					if (ValidatorUtil.isNotEmpty(addProducao.getAutores())) {
						for (AddAutorProducao addAutor : addProducao.getAutores()) {
							linhasXLS.add(new String[] {addProducao.getAddProgramaIes().getSiglaIes(), addProducao.getAddProgramaIes().getNomeIes(), addProducao.getAddPrograma().getCodigoPrograma(), 
								addProducao.getAddPrograma().getNomePrograma(), CalendarUtil.format(addProducao.getDataProducao(), "yyyy"), addProducao.getNome(), addProducao.isGlosa() ? "Sim" : "Não", 
								String.valueOf(addAutor.getNumeroOrdem()), addAutor.getNome(), addAutor.getCategoria(), addProducao.getTipoProducao(), addProducao.getSubtipoProducao(),  
								"", "", ValidatorUtil.isNotEmpty(addProducao.getAddContexto()) ? addProducao.getAddContexto().getNomeAreaConcentracao() : "NÃO INFORMADO", 
								ValidatorUtil.isNotEmpty(addProducao.getAddContexto()) ? addProducao.getAddContexto().getNomeLinhaPesquisa() : "NÃO INFORMADO", 
								ValidatorUtil.isNotEmpty(addProducao.getAddContexto()) ? addProducao.getAddContexto().getNomeProjeto() : "NÃO INFORMADO", addProducao.isTrabalhoVinculado() ? "Sim" : "Não"
							});
						}
					}
					
					if (ValidatorUtil.isNotEmpty(addProducao.getDetalhes())) {
						for (AddDetalheProducao addDetalhe : addProducao.getDetalhes()) {
							linhasXLS.add(new String[] {addProducao.getAddProgramaIes().getSiglaIes(), addProducao.getAddProgramaIes().getNomeIes(), addProducao.getAddPrograma().getCodigoPrograma(), 
								addProducao.getAddPrograma().getNomePrograma(), CalendarUtil.format(addProducao.getDataProducao(), "yyyy"), addProducao.getNome(), addProducao.isGlosa() ? "Sim" : "Não", 
								"", "", "", addProducao.getTipoProducao(), addProducao.getSubtipoProducao(), addDetalhe.getItemFormulario(), addDetalhe.getValorItem(), 
								ValidatorUtil.isNotEmpty(addProducao.getAddContexto()) ? addProducao.getAddContexto().getNomeAreaConcentracao() : "NÃO INFORMADO", 
								ValidatorUtil.isNotEmpty(addProducao.getAddContexto()) ? addProducao.getAddContexto().getNomeLinhaPesquisa() : "NÃO INFORMADO", 
								ValidatorUtil.isNotEmpty(addProducao.getAddContexto()) ? addProducao.getAddContexto().getNomeProjeto() : "NÃO INFORMADO", addProducao.isTrabalhoVinculado() ? "Sim" : "Não"
							});
						}
					}
				}
			}
		}

		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	public void carregarTrabalhosPublico() {
		trabalhos = envioColetaDao.findTrabalhosConclusao(objView.getId(), paginacaoTrabalho.getPaginacao());
		exibirTrabalhos = true;
	}
	
	/**
	 * Responsável por carregar os dados dos trabalhos de conclusão
	 *
	 */
	public void carregarTrabalhos() {
		if(ValidatorUtil.isEmpty(trabalhos))
			trabalhos = envioColetaDao.findTrabalhosConclusao(objView.getId(), null);
	}
	
	/**
	 * Gera arquivo XLS com as informações dos trabalhos de conclusão
	 * 
	 * @return
	 * @throws IOException 
	 * @throws DAOException 
	 */
	public String gerarXLSTrabalhos() throws IOException {
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Título", "Tipo de Trabalho de Conclusão", "Autor", "Abreviatura", "Data de Defesa", "Resumo", "Palavras-chave", "Abstract", "Keywords", "Volume", "Páginas",
				"Idioma", "Biblioteca depositada", "Área de Concentração", "Linha de Pesquisa", "Projeto de Pesquisa", "Orientador", "O orientador principal compôs a banca do discente?",
				"Banca", "Categoria", "CNPJ/Código Governamental Internacional do Financiador", "Descrição", "Número de Meses", "Produção Associada", "Tipo da Produção", "Subtipo da Produção", 
				"Tipo de Vínculo Empregatício", "Tipo de Instituição", "Expectativa de Atuação", "Mesma área de Atuação?"});
		
		if(ValidatorUtil.isNotEmpty(trabalhos)){
			List<Long> idsTrabalho = new ArrayList<Long>();
			List<TrabalhoConclusao> trabalhosXls = envioColetaDao.findTrabalhosConclusao(objView.getId(), null);
			for (TrabalhoConclusao trab : trabalhosXls){
				idsTrabalho.add(trab.getId());
			}
			
			List<AddProducao> addProducoes = getDao(AddProducaoDao.class).findTCCByIds(idsTrabalho);
			for (AddProducao addProducao : addProducoes) {
				String orienPrincipalPartBanca = "Não";
				if (ValidatorUtil.isNotEmpty(addProducao.getOrienPrincipalPartBanca()))
					orienPrincipalPartBanca = "Sim";
				String trabalhoMesmaArea = "Não";
				if (ValidatorUtil.isNotEmpty(addProducao.isTrabalhoMesmaArea()))
					trabalhoMesmaArea = "Sim";
				
				if (ValidatorUtil.isNotEmpty(addProducao.getFinanciadores())) {
					for (AddFinanciadorProducao addFinanciadorProducao : addProducao.getFinanciadores()) {
						linhasXLS.add(new String[]{addProducao.getNome(), addProducao.getSubtipoProducao(), addProducao.getAddAutorPrincipal().getNome(), addProducao.getAddAutorPrincipal().getAbreviatura(), 
							CalendarUtil.format(addProducao.getDataProducao(), "dd/MM/yyyy"), addProducao.getResumo(), addProducao.getPalavrasCrave(), addProducao.getTextoAbstract(), addProducao.getKeywords(), 
							addProducao.getVolume(), String.valueOf(addProducao.getPaginas()), addProducao.getIdioma(), addProducao.getBibliotecaDepositaria(), addProducao.getAddContexto().getNomeAreaConcentracao(), 
							addProducao.getAddContexto().getNomeLinhaPesquisa(), addProducao.getAddContexto().getNomeProjeto(), addProducao.getAddOrientacaoTcc().getAddOrientacao().getNome(), orienPrincipalPartBanca, "", "", 
							addFinanciadorProducao.getAddFinanciador().getNumeroDocumento(), addFinanciadorProducao.getAddFinanciador().getNome() + " - " +  addFinanciadorProducao.getAddFinanciador().getNomeProgramaFomento(), 
							String.valueOf(addFinanciadorProducao.getQtdMeses()), "", "", "", addProducao.getTipoVinculo(), addProducao.getTipoEntidade(), addProducao.getExpectativaAtuacao(), trabalhoMesmaArea
						});
					}
				}
				
				if (ValidatorUtil.isNotEmpty(addProducao.getBanca())) {
					for (AddBancaProducao addBanca : addProducao.getBanca()) {
						linhasXLS.add(new String[]{addProducao.getNome(), addProducao.getSubtipoProducao(), addProducao.getAddAutorPrincipal().getNome(), addProducao.getAddAutorPrincipal().getAbreviatura(), 
							CalendarUtil.format(addProducao.getDataProducao(), "dd/MM/yyyy"), addProducao.getResumo(), addProducao.getPalavrasCrave(), addProducao.getTextoAbstract(), addProducao.getKeywords(), 
							addProducao.getVolume(), String.valueOf(addProducao.getPaginas()), addProducao.getIdioma(), addProducao.getBibliotecaDepositaria(), addProducao.getAddContexto().getNomeAreaConcentracao(), 
							addProducao.getAddContexto().getNomeLinhaPesquisa(), addProducao.getAddContexto().getNomeProjeto(), addProducao.getAddOrientacaoTcc().getAddOrientacao().getNome(), orienPrincipalPartBanca, 
							addBanca.getNome(), addBanca.getCategoria(), "", "", "", "", "", "", addProducao.getTipoVinculo(), addProducao.getTipoEntidade(), addProducao.getExpectativaAtuacao(), trabalhoMesmaArea
						});
					}
				}
				
				if (ValidatorUtil.isNotEmpty(addProducao.getProducoesAssociadas())) {
					for (AddTrabalhoProducao addProducaoAssociada : addProducao.getProducoesAssociadas()) {
						linhasXLS.add(new String[]{addProducao.getNome(), addProducao.getSubtipoProducao(), addProducao.getAddAutorPrincipal().getNome(), addProducao.getAddAutorPrincipal().getAbreviatura(), 
							CalendarUtil.format(addProducao.getDataProducao(), "dd/MM/yyyy"), addProducao.getResumo(), addProducao.getPalavrasCrave(), addProducao.getTextoAbstract(), addProducao.getKeywords(), 
							addProducao.getVolume(), String.valueOf(addProducao.getPaginas()), addProducao.getIdioma(), addProducao.getBibliotecaDepositaria(), addProducao.getAddContexto().getNomeAreaConcentracao(), 
							addProducao.getAddContexto().getNomeLinhaPesquisa(), addProducao.getAddContexto().getNomeProjeto(), addProducao.getAddOrientacaoTcc().getAddOrientacao().getNome(), orienPrincipalPartBanca, 
							"", "", "", "", "", addProducaoAssociada.getAddProducao().getNome(), addProducaoAssociada.getAddProducao().getTipoProducao(), addProducaoAssociada.getAddProducao().getSubtipoProducao(), 
							addProducao.getTipoVinculo(), addProducao.getTipoEntidade(), addProducao.getExpectativaAtuacao(), trabalhoMesmaArea
						});
					}
				}
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}


	public void carregarPosDocPublico() {
		listaPosDocs = envioColetaDao.findPosDocs(objView.getId(), paginacaoPosDoc.getPaginacao());
		exibirPosDoc = true;
	}


	public void carregarPosDoc() {
		if (ValidatorUtil.isEmpty(listaPosDocs))
			listaPosDocs = envioColetaDao.findPosDocs(objView.getId(), null);
	}

    public void carregarEgressoPublico() {
        listaEgresso = envioColetaDao.findEgressos(objView.getId(), paginacaoEgresso.getPaginacao());
        exibirEgresso = true;
    }

    public void carregarEgresso() {
	    listaEgresso = envioColetaDao.findEgressos(objView.getId(), null);
    }


    public void carregarMinterDinter() {
        if (ValidatorUtil.isEmpty(listaMinterDinter))
            listaMinterDinter = minterDinterColetaDao.findByAddPrograma(objView.getId());
    }

    public void carregarMinterDinterPortalPublico() {
        if (ValidatorUtil.isEmpty(listaMinterDinter))
            listaMinterDinter = minterDinterColetaDao.findByAddPrograma(objView.getId());
        exibirMinterDinter = true;
    }

	public String gerarXLSPosDocs() throws IOException {
		List<String[]> linhasXLS = new ArrayList<>();
		boolean portalPublico = getParameterBoolean("portalPublico");

		if (portalPublico)
			linhasXLS.add(new String[] {"Nome", "Sexo", "Nacionalidade", "Abreviatura", "E-mail", "País da Instituição de Origem", "Instituição de Origem",
				"Período", "Nível", "Ano da Titulação", "Área de Conhecimento", "País da Instituição", "Instituição da Titulaçao"
			});
		else
			linhasXLS.add(new String[]{"Tipo de Documento", "Número do Documento", "ORCid", "Nome", "Data de Nascimento", "Sexo", "Nacionalidade", "Abreviatura", "E-mail",
				"País da Instituição de Origem", "Instituição de Origem", "Período", "Nível", "Ano da Titulação", "Área de Conhecimento", "País da Instituição", "Instituição da Titulaçao"
			});

		if (ValidatorUtil.isNotEmpty(listaPosDocs)) {
			List<Long> idsPosDoc = new ArrayList<>();
			List<PosDoc> posDocXLS = envioColetaDao.findPosDocs(objView.getId(), null);
			for (PosDoc p : posDocXLS)
				idsPosDoc.add(p.getIdAddPosDoc());

			List<AddPosDoc> addPosDocs = addPosDocDao.findByIds(idsPosDoc, portalPublico);
			for (AddPosDoc addPosDoc : addPosDocs) {
				if (portalPublico) {
					linhasXLS.add(new String[] {addPosDoc.getNomePessoaPosDoc(), addPosDoc.getDescricaoSexo(), addPosDoc.getNomePaisNacionalidade(), addPosDoc.getAbreviatura(), addPosDoc.getEmail(),
						ValidatorUtil.isNotEmpty(addPosDoc.getPaisIesOrigem()) ? addPosDoc.getPaisIesOrigem() : "-", ValidatorUtil.isNotEmpty(addPosDoc.getNomeIesOrigem()) ? addPosDoc.getNomeIesOrigem() : "-", (addPosDoc.getDataInicioPosDoc() == null ? "" : CalendarUtil.format(addPosDoc.getDataInicioPosDoc(), "dd/MM/yyyy")) + " a " +
						(addPosDoc.getDataFimPosDoc() == null ? "" : CalendarUtil.format(addPosDoc.getDataFimPosDoc(), "dd/MM/yyyy")), addPosDoc.getNmGrauAcademico(),
						addPosDoc.getDataFimTitulacao() == null ? " - " : CalendarUtil.format(addPosDoc.getDataFimTitulacao(), "yyyy"), addPosDoc.getNomeAreaFormacao(), addPosDoc.getPaisIesTitulacao(), addPosDoc.getNomeIesTitulacao()
					});
				} else {
					linhasXLS.add(new String[]{addPosDoc.getTipoDocumento(), addPosDoc.getNumeroDocumento(), addPosDoc.getNumeroORCid(), addPosDoc.getNomePessoaPosDoc(), CalendarUtil.format(addPosDoc.getDataNascimento(), "dd/MM/yyyy"),
						addPosDoc.getDescricaoSexo(), addPosDoc.getNomePaisNacionalidade(), addPosDoc.getAbreviatura(), addPosDoc.getEmail(), ValidatorUtil.isNotEmpty(addPosDoc.getPaisIesOrigem()) ? addPosDoc.getPaisIesOrigem() : "-",
						ValidatorUtil.isNotEmpty(addPosDoc.getNomeIesOrigem()) ? addPosDoc.getNomeIesOrigem() : "-",
						(addPosDoc.getDataInicioPosDoc() == null ? "" : CalendarUtil.format(addPosDoc.getDataInicioPosDoc(), "dd/MM/yyyy")) + " a " +
						(addPosDoc.getDataFimPosDoc() == null ? "" : CalendarUtil.format(addPosDoc.getDataFimPosDoc(), "dd/MM/yyyy")), addPosDoc.getNmGrauAcademico(),
						addPosDoc.getDataFimTitulacao() == null ? " - " : CalendarUtil.format(addPosDoc.getDataFimTitulacao(), "yyyy"), addPosDoc.getNomeAreaFormacao(), addPosDoc.getPaisIesTitulacao(), addPosDoc.getNomeIesTitulacao()
					});
				}
			}
		}

		realizarDownloadArquivo(XlsUtil.gerarXLSFile(linhasXLS), "xls", "relatorio");
		return null;
	}






    public String gerarXLSEgresso() throws IOException {

	    List<String[]> linhasXLS = new ArrayList<>();

        boolean portalPublico = getParameterBoolean("portalPublico");

        if (portalPublico)
            linhasXLS.add(new String[] {
                    "Nome",
                    "Sexo",
                    "Nacionalidade",
                    "Abreviatura",
                    "E-mail",
                    "Nível",
                    "Ano da Titulação"
            });


        if (ValidatorUtil.isNotEmpty(listaEgresso)) {
            List<Long> idsEgresso = new ArrayList<>();


            List<AddEgresso> egressosXLS = addEgressoDao.findEgressos(objView.getId());



            for (AddEgresso addEgresso : egressosXLS) {

                if (portalPublico) {
                    linhasXLS.add(new String[] {
                            addEgresso.getNome(),
                            addEgresso.getDescricaoSexo(),
                            addEgresso.getPaisNacionalidade(),
                            addEgresso.getAbreviatura(),
                            addEgresso.getEmail(),
                            addEgresso.getNmGrauAcademico(),
                            addEgresso.getAno()+""});
                }
            }
        }

        return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
    }


	
	/**
	 * Indica que a visualização não é da foto e sim do online
	 * @return
	 */
	public boolean isVisualizacaoFoto(){
		return true;
	}

	public List<AreaConcentracaoPrograma> getAreasConcentracaoPrograma() {
		return areasConcentracaoPrograma;
	}

	public void setAreasConcentracaoPrograma(
			List<AreaConcentracaoPrograma> areasConcentracaoPrograma) {
		this.areasConcentracaoPrograma = areasConcentracaoPrograma;
	}

	public List<ProgramaInstituicaoEnsino> getProgramasInstituicaoEnsino() {
		return programasInstituicaoEnsino;
	}

	public void setProgramasInstituicaoEnsino(List<ProgramaInstituicaoEnsino> programasInstituicaoEnsino) {
		this.programasInstituicaoEnsino = programasInstituicaoEnsino;
	}

	public List<MetadadosPrograma> getListaMetadadosPrograma() {
		return listaMetadadosPrograma;
	}

	public void setListaMetadadosPrograma(
			List<MetadadosPrograma> listaMetadadosPrograma) {
		this.listaMetadadosPrograma = listaMetadadosPrograma;
	}

	public List<LinhaPesquisa> getLinhas() {
		return linhas;
	}

	public void setLinhas(List<LinhaPesquisa> linhas) {
		this.linhas = linhas;
	}

	public List<ProjetoPesquisa> getProjetos() {
		return projetos;
	}

	public void setProjetos(List<ProjetoPesquisa> projetos) {
		this.projetos = projetos;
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

	public List<ProgramaFinanciador> getFinanciadores() {
		return financiadores;
	}

	public void setFinanciadores(List<ProgramaFinanciador> financiadores) {
		this.financiadores = financiadores;
	}

	public Map<Long, List<ProducaoRelevante>> getProducoesRelevantes() {
		return producoesRelevantes;
	}

	public void setProducoesRelevantes(
			Map<Long, List<ProducaoRelevante>> producoesRelevantes) {
		this.producoesRelevantes = producoesRelevantes;
	}

	public List<TrabalhoConclusao> getTrabalhos() {
		return trabalhos;
	}

	public void setTrabalhos(List<TrabalhoConclusao> trabalhos) {
		this.trabalhos = trabalhos;
	}

	public List<Curso> getCursos() {
		return cursos;
	}

	public void setCursos(List<Curso> cursos) {
		this.cursos = cursos;
	}

	public long getQtdLinhas() {
		return qtdLinhas;
	}

	public void setQtdLinhas(long qtdLinhas) {
		this.qtdLinhas = qtdLinhas;
	}

	public long getQtdProjetos() {
		return qtdProjetos;
	}

	public void setQtdProjetos(long qtdProjetos) {
		this.qtdProjetos = qtdProjetos;
	}

	public long getQtdDisciplinas() {
		return qtdDisciplinas;
	}

	public void setQtdDisciplinas(long qtdDisciplinas) {
		this.qtdDisciplinas = qtdDisciplinas;
	}

	public long getQtdTurmas() {
		return qtdTurmas;
	}

	public void setQtdTurmas(long qtdTurmas) {
		this.qtdTurmas = qtdTurmas;
	}

	public long getQtdDocentes() {
		return qtdDocentes;
	}

	public void setQtdDocentes(long qtdDocentes) {
		this.qtdDocentes = qtdDocentes;
	}

	public long getQtdDiscentes() {
		return qtdDiscentes;
	}

	public void setQtdDiscentes(long qtdDiscentes) {
		this.qtdDiscentes = qtdDiscentes;
	}

	public long getQtdParticipantes() {
		return qtdParticipantes;
	}

	public void setQtdParticipantes(long qtdParticipantes) {
		this.qtdParticipantes = qtdParticipantes;
	}

	public long getQtdFinanciadores() {
		return qtdFinanciadores;
	}

	public void setQtdFinanciadores(long qtdFinanciadores) {
		this.qtdFinanciadores = qtdFinanciadores;
	}

	public long getQtdProducoes() {
		return qtdProducoes;
	}

	public void setQtdProducoes(long qtdProducoes) {
		this.qtdProducoes = qtdProducoes;
	}

	public long getQtdProducoesRelevantes() {
		return qtdProducoesRelevantes;
	}

	public void setQtdProducoesRelevantes(long qtdProducoesRelevantes) {
		this.qtdProducoesRelevantes = qtdProducoesRelevantes;
	}

	public long getQtdTrabalhos() {
		return qtdTrabalhos;
	}

	public void setQtdTrabalhos(long qtdTrabalhos) {
		this.qtdTrabalhos = qtdTrabalhos;
	}

	public long getQtdPosDoc() {
		return qtdPosDoc;
	}

	public void setQtdPosDoc(long qtdPosDoc) {
		this.qtdPosDoc = qtdPosDoc;
	}

	public boolean isExibirProducoes() {
		return exibirProducoes;
	}

	public void setExibirProducoes(boolean exibirProducoes) {
		this.exibirProducoes = exibirProducoes;
	}

	public boolean isExibirProposta() {
		return exibirProposta;
	}

	public void setExibirProposta(boolean exibirProposta) {
		this.exibirProposta = exibirProposta;
	}

	public boolean isExibirLinhas() {
		return exibirLinhas;
	}

	public void setExibirLinhas(boolean exibirLinhas) {
		this.exibirLinhas = exibirLinhas;
	}

	public boolean isExibirProjetos() {
		return exibirProjetos;
	}

	public void setExibirProjetos(boolean exibirProjetos) {
		this.exibirProjetos = exibirProjetos;
	}

	public boolean isExibirDisciplinas() {
		return exibirDisciplinas;
	}

	public void setExibirDisciplinas(boolean exibirDisciplinas) {
		this.exibirDisciplinas = exibirDisciplinas;
	}

	public boolean isExibirTurmas() {
		return exibirTurmas;
	}

	public void setExibirTurmas(boolean exibirTurmas) {
		this.exibirTurmas = exibirTurmas;
	}

	public boolean isExibirDocentes() {
		return exibirDocentes;
	}

	public void setExibirDocentes(boolean exibirDocentes) {
		this.exibirDocentes = exibirDocentes;
	}

	public boolean isExibirDiscentes() {
		return exibirDiscentes;
	}

	public void setExibirDiscentes(boolean exibirDiscentes) {
		this.exibirDiscentes = exibirDiscentes;
	}

	public boolean isExibirParticipantes() {
		return exibirParticipantes;
	}

	public void setExibirParticipantes(boolean exibirParticipantes) {
		this.exibirParticipantes = exibirParticipantes;
	}

	public boolean isExibirFinanciadores() {
		return exibirFinanciadores;
	}

	public void setExibirFinanciadores(boolean exibirFinanciadores) {
		this.exibirFinanciadores = exibirFinanciadores;
	}

	public boolean isExibirTrabalhos() {
		return exibirTrabalhos;
	}

	public void setExibirTrabalhos(boolean exibirTrabalhos) {
		this.exibirTrabalhos = exibirTrabalhos;
	}

	public boolean isExibirProducoesRelevantes() {
		return exibirProducoesRelevantes;
	}

	public void setExibirProducoesRelevantes(boolean exibirProducoesRelevantes) {
		this.exibirProducoesRelevantes = exibirProducoesRelevantes;
	}

	public ControladorPaginacaoListagem getPaginacaoProducaoBibliografica() {
		return paginacaoProducaoBibliografica;
	}

	public void setPaginacaoProducaoBibliografica(ControladorPaginacaoListagem paginacaoProducaoBibliografica) {
		this.paginacaoProducaoBibliografica = paginacaoProducaoBibliografica;
	}

	public ControladorPaginacaoListagem getPaginacaoProducaoTecnica() {
		return paginacaoProducaoTecnica;
	}

	public void setPaginacaoProducaoTecnica(ControladorPaginacaoListagem paginacaoProducaoTecnica) {
		this.paginacaoProducaoTecnica = paginacaoProducaoTecnica;
	}

	public ControladorPaginacaoListagem getPaginacaoProducaoArtistica() {
		return paginacaoProducaoArtistica;
	}

	public void setPaginacaoProducaoArtistica(ControladorPaginacaoListagem paginacaoProducaoArtistica) {
		this.paginacaoProducaoArtistica = paginacaoProducaoArtistica;
	}

	public ControladorPaginacaoListagem getPaginacaoPosDoc() {
		return paginacaoPosDoc;
	}

	public void setPaginacaoPosDoc(ControladorPaginacaoListagem paginacaoPosDoc) {
		this.paginacaoPosDoc = paginacaoPosDoc;

	}

    public ControladorPaginacaoListagem getPaginacaoEgresso() {    return paginacaoEgresso;   }

    public void setPaginacaoEgresso(ControladorPaginacaoListagem paginacaoEgresso) {     this.paginacaoEgresso = paginacaoEgresso;  }

    public List<PosDoc> getListaPosDocs() {
		return listaPosDocs;
	}

	public void setListaPosDocs(List<PosDoc> listaPosDocs) {
		this.listaPosDocs = listaPosDocs;
	}

	public boolean isExibirPosDoc() {
		return exibirPosDoc;
	}

	public void setExibirPosDoc(boolean exibirPosDoc) {
		this.exibirPosDoc = exibirPosDoc;
	}

    public boolean isExibirEgresso() {     return exibirEgresso;   }

    public void setExibirEgresso(boolean exibirEgresso) {    this.exibirEgresso = exibirEgresso;   }

    public List<Producao> getProducoesBibliograficas() {
		return producoesBibliograficas;
	}

	public void setProducoesBibliograficas(List<Producao> producoesBibliograficas) {
		this.producoesBibliograficas = producoesBibliograficas;
	}

	public List<Producao> getProducoesTecnicas() {
		return producoesTecnicas;
	}

	public void setProducoesTecnicas(List<Producao> producoesTecnicas) {
		this.producoesTecnicas = producoesTecnicas;
	}

	public List<Producao> getProducoesArtisticas() {
		return producoesArtisticas;
	}

	public void setProducoesArtisticas(List<Producao> producoesArtisticas) {
		this.producoesArtisticas = producoesArtisticas;
	}

	public Map<Long, List<Producao>> getProducoes() {
		return producoes;
	}

	public void setProducoes(Map<Long, List<Producao>> producoes) {
		this.producoes = producoes;
	}

	public ControladorPaginacaoListagem getPaginacaoLinha() {
		return paginacaoLinha;
	}

	public void setPaginacaoLinha(ControladorPaginacaoListagem paginacaoLinha) {
		this.paginacaoLinha = paginacaoLinha;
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

	public ControladorPaginacaoListagem getPaginacaoFinanciador() {
		return paginacaoFinanciador;
	}

	public void setPaginacaoFinanciador(ControladorPaginacaoListagem paginacaoFinanciador) {
		this.paginacaoFinanciador = paginacaoFinanciador;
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

	public ControladorPaginacaoListagem getPaginacaoTrabalho() {
		return paginacaoTrabalho;
	}

	public void setPaginacaoTrabalho(ControladorPaginacaoListagem paginacaoTrabalho) {
		this.paginacaoTrabalho = paginacaoTrabalho;
	}

    public List<AddMinterDinter> getListaMinterDinter() {
        return listaMinterDinter;
    }

    public void setListaMinterDinter(List<AddMinterDinter> listaMinterDinter) {
        this.listaMinterDinter = listaMinterDinter;
    }

    public long getQtdMinterDinter() {
        return qtdMinterDinter;
    }

    public void setQtdMinterDinter(long qtdMinterDinter) {
        this.qtdMinterDinter = qtdMinterDinter;
    }

    public boolean isExibirMinterDinter() {
        return exibirMinterDinter;
    }

    public void setExibirMinterDinter(boolean exibirMinterDinter) {
        this.exibirMinterDinter = exibirMinterDinter;
    }

    public long getQtdEgresso() {     return qtdEgresso;  }

    public void setQtdEgresso(long qtdEgresso) {      this.qtdEgresso = qtdEgresso;  }

    public List<Egresso> getListaEgresso() {      return listaEgresso;   }

    public void setListaEgresso(List<Egresso> listaEgresso) {       this.listaEgresso = listaEgresso;   }
    
}