package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.TreeSet;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.util.ProgramaUtil;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorTurma;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaTipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaTipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.RegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * Responsável por realizar as operações que envolve turmas
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class TurmaMBean extends ColetaOnlineMBean<Turma> {
	
	private final String TRANSACAO = "coletaOnline.turmas.gerenciar";
	
	public final static String CADASTRAR = "/coleta_online/turma/formTurma";
	
	public final static String LISTAGEM = "/coleta_online/turma/listaTurma";
	
	public final static String VIEW = "/coleta_online/turma/viewTurma";
	
	/** Realiza as validações de regra referentes a Turma */
	@EJB
	private ProcessadorTurma processador;
	
	/** Utilizado para auxiliar na consulta */
	private Turma turma;
	
	/** Indica o período utilizado na consulta */
	private Integer periodo;
	
	/** Indica o ano utilizado na consulta */
	private Integer ano;
	
	/** Indica o nome do docente a ser buscado */
	private String nomeDocente;
	
	/** Limitadores de filtros */
	private boolean checkAno;
	private boolean checkPeriodo;
	private boolean checkTurma;
	private boolean checkDisciplina;
	private boolean checkDocente;
	private boolean checkMinterDinter;
	private boolean isProgramaAtivo;
	/** Indica as turmas encontradas na consulta */
	private List<Turma> turmas;
	
	/** Indica os cursos de uma disciplina */
	private List<Curso> cursos;
	
	/**Variaveis usadas como filtros na consulta*/
	private Integer numPeriodoConsulta;
	private Integer numAnoConsulta;
	private String nomeTurmaConsulta;
	private String nomeDocenteConsulta;
	private Long idDisciplinaConsulta;
	private Long idMinterDinterConsulta;
	private Long idProgramaIes;
	
	/** Representa um programa Minter/Dinter */
	private ProgramaMinterDinter minterDinter; 
	
	/** Docente a ser inserido na turma. */
	private DocenteTurma docenteTurma;
	
	/** Programa Tipo Regime Letivo para verificar na consulta de turmas */
	private TreeSet<ProgramaTipoRegimeLetivo> programaTipoRegimeLetivoConsulta;
	
	/** Programa Tipo Regime Letivo para verificar no cadastro da turma */
	private ProgramaTipoRegimeLetivo programaTipoRegimeLetivoCadastro;



	private int anoInicial;

	private int anoFinal;
	
	/**
	 * Construtor padrão
	 */
	public TurmaMBean(){
		resetDadosCadastro();
		resetDadosListagem();
	}
	
	/**
	 * Reset nos dados para listagem de turma
	 */
	private void resetDadosListagem(){
		checkAno = false;
		checkTurma = false;
		checkDisciplina = false;
		checkDocente = false;
		checkMinterDinter = false;

		periodo = null;
		ano = CalendarUtil.getAnoAtual();
		programaTipoRegimeLetivoConsulta = null;
		
		turma = new Turma();
		minterDinter = new ProgramaMinterDinter();
		
		turmas = new ArrayList<Turma>();
		
		anoInicial = getAnoAtual();
		anoFinal = getAnoAtual();
		
	}
	
	/**
	 * Reset nos dados relacionados ao cadastro de uma turma
	 */
	private void resetDadosCadastro(){
		obj = new Turma();
		
		obj.setRegimeLetivo(new RegimeLetivo());
		obj.getRegimeLetivo().setTipoRegimeLetivo(new TipoRegimeLetivo());
		
		resetDocenteTurma();
		
		cursos = new ArrayList<Curso>();
	}
	
	public boolean isMostrarMinterDinter() throws ConfiguracaoAmbienteException, Exception { 
		return obj.getMinterDinter() != null && !ValidatorUtil.isEmpty(getAllComboMinterDinter());
	} 
	
	/**
	 * Representa se existe um minter/dinter associado à turma
	 */
	public boolean isExisteMinterDinter() throws ConfiguracaoAmbienteException, Exception { 
		return getAllMinterDinter().size() > 0;
	}
	
	
	/**
	 * Limpa os dados do Docente vinculado a turma
	 */
	public void resetDocenteTurma(){
		docenteTurma = new DocenteTurma();
		docenteTurma.setRelacionamento(new RelacionamentoPessoa());
		docenteTurma.getRelacionamento().setSubPapel(new PapelPessoa());
		docenteTurma.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
		docenteTurma.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public String entrarManutencaoTurma() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO);
		finalizarOperacao();
		resetDadosListagem();
		return redirect(consultar());
	}
	
	/**
	 * Responsável por iniciar o cadastro de uma turma
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String preCadastrar() throws DAOException, ConfiguracaoAmbienteException, NegocioException{
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		
		resetDadosCadastro();
		
		validateRegimeLetivo();
		
		return redirect(CADASTRAR);
	}
	
	/**
	 * Valida se o programa possui regime letivo
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	public void validateRegimeLetivo() throws NegocioException{
		processador.validaRegimeLetivo(getProgramaAtual().getId());
	}
	
	/**
	 * Valida os campos da consulta
	 * 
	 * @return
	 */
	public boolean validateConsulta(){
		ListaMensagens lista = new ListaMensagens();

		if(anoInicial > 0 && anoFinal > 0 && anoFinal < anoInicial)
			lista.addErro("Ano: Ano final deve ser posterior ou igual ao ano inicial.");
		
		if(checkPeriodo)
			ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período", lista);			
		
		if(checkTurma){
			ValidatorUtil.validateRequiredFiltroBusca(turma.getNome(), "Turma", lista);
			ValidatorUtil.validateMaxCaracteres(turma.getNome(), 255, "Turma", lista);
		}
		
		if(checkDisciplina)
			ValidatorUtil.validateRequiredFiltroBusca(turma.getDisciplina(), "Disciplina", lista);
		
		if(checkDocente)
			ValidatorUtil.validateRequiredFiltroBusca(nomeDocente, "Docente", lista);
		
		if(checkMinterDinter)
			ValidatorUtil.validateRequiredFiltroBusca(minterDinter, "Proposta Minter/Dinter - Instituição Receptora", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por realizar a consulta de turmas
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public String consultar() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO);
		
		if(!validateConsulta())
			return null;
		
		setVariaveisCarregarDadosListagem();
		
		programaTipoRegimeLetivoConsulta = getDao(ProgramaTipoRegimeLetivoDao.class).findByPrograma(getProgramaAtual().getId());
		
		carregarDadosListagem();
		
		if(turmas.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}
		
		return LISTAGEM;
	}

	/**
	 * Seta as variáveis da consulta para o carregamento dos dados listagem
	 */
	private void setVariaveisCarregarDadosListagem() {
		nomeTurmaConsulta = null;
		nomeDocenteConsulta = null;
		numPeriodoConsulta = null;
		idDisciplinaConsulta = null;
		idMinterDinterConsulta = null;
		idProgramaIes = null;
		
		numAnoConsulta = ano;
		
		if(checkPeriodo)
			numPeriodoConsulta = periodo;
		
		if(checkTurma)
			nomeTurmaConsulta = turma.getNome();
		
		if(checkDisciplina)
			idDisciplinaConsulta = turma.getDisciplina().getId();
		
		if(checkDocente)
			nomeDocenteConsulta = nomeDocente;
		
		if(checkMinterDinter)
			idMinterDinterConsulta = minterDinter.getId();
		
		if (!isPermiteAlterarDadosTurma())
			idProgramaIes = getProgramaIesAtual().getId();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}

	private boolean isPermiteAlterarDadosTurma() {
		if (ProgramaUtil.isProgramaEmAssociacao(getProgramaAtual()) && !getProgramaIesAtual().getPrincipal() && !ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.PERMITE_COORD_LOCAL_ALTERAR_TURMAS))
			return false;
		return true;
	}
	
	/**
	 * Método responsável por carregar os dados usados na listagem
	 */
	public void carregarDadosListagem() throws DAOException, ConfiguracaoAmbienteException{
		
		boolean isCoordenadorDeProgramaEmRede = getDao(ProgramaDao.class).isCoordenadoraDeProgramaEmAssociacao(
				getProgramaAtual().getId(), getProgramaIesAtual().getInstituicaoEnsino().getId());
		
		turmas = TurmaHelper.findGeral(	true, true, 
										numPeriodoConsulta != null ? numPeriodoConsulta : 0, 
										0, 
										nomeTurmaConsulta, 
										idDisciplinaConsulta != null ? idDisciplinaConsulta : 0, 
										nomeDocenteConsulta, 
										getProgramaAtual().getId(), 
										0, 
										idMinterDinterConsulta != null ? idMinterDinterConsulta : 0,
										isCoordenadorDeProgramaEmRede ? 0 : getProgramaIesAtual().getId(),
										anoInicial,
										anoFinal,
										getPaginacao());
		setIsProgramaAtivo();
	}
	
	/**
	 * Responsável por adicionar um docente a turma
	 * 
	 * @throws DAOException
	 */
	public void addDocente(AjaxBehaviorEvent abe) throws DAOException{
		
		if(!validateDocente(abe.getComponent().getClientId()))
			return;
		
		docenteTurma.setTurma(obj);
		
		if(obj.getDocentesTurma().isEmpty())
			docenteTurma.setInResponsavel(true);
		
		obj.getDocentesTurma().add(docenteTurma);
		
		resetDocenteTurma();
	}
	
	/**
	 * Valida a adição do Docente na turma
	 * 
	 * @param
	 * @return
	 * @throws DAOException
	 */
	private boolean validateDocente(String compId) throws DAOException {
		ListaMensagemNegocio erros = processador.validaAddDocente(docenteTurma, obj, getProgramaAtual().getId());
		
		ListaMensagens lista = new ListaMensagens();
		lista.addAllErro(erros.getMensagens());

		if(!lista.isEmpty())
			addMensagensAjax(lista, compId);
		
		return lista.isEmpty();
	}

	/**
	 * Responsável por remover um Docente da turma
	 * 
	 * @throws DAOException
	 */
	public void removerDocente(long idPessoaDocente) throws DAOException{
		int idx = -1;
		for(DocenteTurma dt : obj.getDocentesTurma()){
			idx++;
			if(dt.getPessoa().getId() == idPessoaDocente){
				if(ValidatorUtil.isEmpty(obj.getDocentesTurmaRemovidos()))
					obj.setDocentesTurmaRemovidos(new ArrayList<DocenteTurma>());
				
				obj.getDocentesTurmaRemovidos().add(dt);
				obj.getDocentesTurma().remove(idx);
				break;
			}
		}
	}
	
	/**
	 * Autocomplete dos docentes da turma
	 * 
	 * @param nome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteDocenteTurma(String nome) throws Exception{
		
		int anoConsulta = obj.getAno() > 0 ? obj.getAno() : CalendarUtil.getAnoAtual();
		long idIes = isPermiteAlterarDadosTurma() ? 0 : getProgramaAtual().isRede() ? 0 : getProgramaIesAtual().getPrincipal() ? 0 : getProgramaIesAtual().getInstituicaoEnsino().getId();
		if(docenteTurma.getCategoria().isDocente())
			return getMBean(AutocompleteColetaMBean.class).docentesByProgramaAno(nome, anoConsulta, null, idIes);
		else if(docenteTurma.getCategoria().isDiscente())
			return getMBean(AutocompleteColetaMBean.class).discentesByProgramaAno(nome, false, anoConsulta, null, idIes);
		else if(docenteTurma.getCategoria().isParticipanteExterno())
			return getMBean(AutocompleteColetaMBean.class).participantesExternoByProgramaAno(nome, anoConsulta, null, idIes);
        else if (docenteTurma.getCategoria().isPosDoc()) {
            return getMBean(AutocompleteColetaMBean.class).posDocsByProgramaAno(anoConsulta, nome, 0);
        } else if (docenteTurma.getCategoria().isEgresso()) {
            return getMBean(AutocompleteColetaMBean.class).egressosByProgramaAno(anoConsulta, nome,true, 0);
        }
		
		return new ArrayList<SelectItem>();
	}
	
	/**
	 * Inicializa o membro do projeto a ser adicionado
	 * 
	 * @param e
	 */
	public void selecionaCategoria(AjaxBehaviorEvent e){
		docenteTurma.getRelacionamento().setId(0);
		docenteTurma.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
		docenteTurma.setIdPessoaSelecionada(0);
	}
	
	/**
	 * Responsável por recuperar todas as categorias dos membros de um projeto de pesquisa
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getCategoriasDocenteTurma() throws Exception{		
			
		SelectItem selecione = new SelectItem();
		selecione.setValue(0);
		selecione.setLabel("-- SELECIONE --");
		
		SelectItem item = new SelectItem();
		item.setValue(TipoPapelPessoa.TIPO_PAPEL_DISCENTE);
		item.setLabel("Discente");
		
		SelectItem item2 = new SelectItem();
		item2.setValue(TipoPapelPessoa.TIPO_PAPEL_DOCENTE);
		item2.setLabel("Docente");			
		
		SelectItem item3 = new SelectItem();
		item3.setValue(TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO);
		item3.setLabel("Participante Externo");

        SelectItem item4 = new SelectItem();
        item4.setLabel("Pós-Doc");
        item4.setValue(TipoPapelPessoa.TIPO_PAPEL_PESQUISADOR);

        SelectItem item5 = new SelectItem();
        item5.setLabel("Egresso");
        item5.setValue(TipoPapelPessoa.TIPO_PAPEL_EGRESSO);

		List<SelectItem> categoriasMembroProjeto = new ArrayList<SelectItem>();
		
		categoriasMembroProjeto.add(selecione);
		categoriasMembroProjeto.add(item);
		categoriasMembroProjeto.add(item2);
		categoriasMembroProjeto.add(item3);
        categoriasMembroProjeto.add(item4);
        categoriasMembroProjeto.add(item5);
		
		return categoriasMembroProjeto;

	}
	
	/**
	 * Responsável por cadastrar uma turma
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String cadastrar() throws NegocioException, DAOException{
		checkTransacao(TRANSACAO);
		
		obj.setNome(obj.getNome().trim());
		
		validaDadosObrigatorios();
		
		obj.setCursos(getCursosSelecionados());
		
		if(obj.getId() == 0){
			obj.setProgramaInstituicaoEnsino(getProgramaIesAtual());
			obj.setPrograma(getProgramaAtual());
		}
		
		obj.setRegimeLetivo(getGenericDao().findByPrimaryKey(obj.getRegimeLetivo()));
		obj.setTipoRegimeLetivo(obj.getRegimeLetivo().getTipoRegimeLetivo());

		boolean alteracao = isAlterar();

		processador.cadastrar(obj);
		
		addMensagemInformacao(alteracao ? MensagensArquitetura.ALTERADO_COM_SUCESSO : MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Turma");
		
		finalizarOperacao();	
		
		consultar();
		
		return LISTAGEM;
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void validaDadosObrigatorios() throws DAOException, NegocioException {
		processador.validaDadosObrigatorios(obj, getCursosSelecionados());
	}
	
	/**
	 * Responsável por visualizar os dados de uma turma
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO, "coletaOnline.consultaGeral.turma");
		
		long idTurma = getParameterLong("idTurma");
		getGenericDao().checkExitencia(Turma.class, idTurma);
		
		objView = getGenericDao().findByPrimaryKey(Turma.class, idTurma);
		objView.getTurmaDisciplinaCurso();
		objView.setDocentesTurma(getDao(DocenteTurmaDao.class).findByTurma(idTurma));
	}
	
	/**
	 * Responsável por recuperar uma turma que será alterada
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String preAlterar() throws Exception{
		checkTransacao(TRANSACAO);
		
		iniciarOperacao();
		
		resetDocenteTurma();
		
		long idTurma = getParameterLong("id_turma");
		
		if(isAlteracaoColeta()){
			idTurma = getIdObj();
			resetDadosListagem();
			setAlteracaoColeta(false);
		}
		
		obj = getGenericDao().findByPrimaryKey(Turma.class, idTurma);
		
		if(obj.getMinterDinter() == null){
			obj.setMinterDinter(new ProgramaMinterDinter());
		}
		
		obj.setDocentesTurma(getGenericDao().findByField(DocenteTurma.class, "turma.id", obj.getId(), "relacionamento.subPapel.pessoa.nmPessoa", "asc"));
		
		inicializarDescricaoDeDocentesDeTurma();
		
		cursos = getDao(CursoDao.class).findByDisciplina(obj.getDisciplina().getId());
		
		setCursosSelecionandos();
		
		atualizaProgramaTipoRegimeLetivo(obj.getPrograma().getId(), obj.getAno());
		
		return redirect(CADASTRAR);
	}

	private void inicializarDescricaoDeDocentesDeTurma() {
		if (obj.getDocentesTurma() != null) {
			for (DocenteTurma docenteTurma : obj.getDocentesTurma()) {
				docenteTurma.getDescricaoCategoria();
			}
		}
	}
	
	/**
	 * Responsável por remover uma turma
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String remover() throws DAOException{
		checkTransacao(TRANSACAO);
		
		long idTurma = getParameterLong("id_turma");
		
		Turma turma = getGenericDao().findByPrimaryKey(Turma.class, idTurma);
		
		if(turma != null){
			processador.remover(turma);
		}
		
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Turma");
		
		return redirect(consultar());
	}
	
	/**
	 * Responsável por voltar para a página de listagem
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public String voltarListagem() throws DAOException, ConfiguracaoAmbienteException{
		finalizarOperacao();
		return redirect(consultar());
	}
	
	/**
	 * Inicializa a disciplina caso não seja selecionada nenhuma no autocomplete
	 * 
	 * @param e
	 * @throws DAOException 
	 */
	public void selecionaDisciplina(AjaxBehaviorEvent e) throws DAOException{
		if(obj.getDisciplina().getId() > 0){
			obj.setDisciplina(getGenericDao().findByPrimaryKey(obj.getDisciplina()));
			cursos = getDao(CursoDao.class).findByDisciplina(obj.getDisciplina().getId());
		}else {
			obj.setDisciplina(new Disciplina());
			cursos = new ArrayList<Curso>();
		}
	}
	
	public void triggerMudancaAnoTurma(AjaxBehaviorEvent e){
		atualizaProgramaTipoRegimeLetivo(getProgramaAtual().getId(), obj.getAno());
		atualizaComboDisciplinas();
	}

	/**
	 * Atualiza o tipo de regime letivo do programa
	 */
	private void atualizaProgramaTipoRegimeLetivo(long idPrograma, int ano) {
		if(ano > 0){
			programaTipoRegimeLetivoCadastro = getDao(ProgramaTipoRegimeLetivoDao.class).findByProgramaAno(idPrograma, ano);
		}else{
			programaTipoRegimeLetivoCadastro = null;
		}
	}
	
	/**
	 * Atualiza o combo das disciplinas de acordo com o ano base escolhido.
	 * @param
	 */
	private void atualizaComboDisciplinas(){
		obj.setDisciplina(new Disciplina());
		cursos = new ArrayList<Curso>();
	}
	
	public Collection<SelectItem> getAllComboMinterDinter() throws ConfiguracaoAmbienteException, Exception{
		if (isAlterar())
			return toSelectItens(getDao(ProgramaMinterDinterDao.class).findPropostasByProgramaIesSemVigencia(getProgramaIesAtual().getId()), "id", "descricao");
		else
			return toSelectItens(getDao(ProgramaMinterDinterDao.class).findPropostasByProgramaIes(getProgramaIesAtual().getId()), "id", "descricao");
	}
	
	public Collection<SelectItem> getAllMinterDinter() throws ConfiguracaoAmbienteException, Exception{
		return toSelectItens(getDao(ProgramaMinterDinterDao.class).findPropostasByProgramaIesSemVigencia(getProgramaIesAtual().getId()), "id", "descricao");
	}
	
	/**
	 * Responsável por recuperar os períodos existentes de acordo com o tipo de 
	 * regime letivo do programa
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getComboDisciplina() throws Exception{		
		return toSelectItens(getDao(DisciplinaDao.class).findDisciplinaByProgramaIes(null,getProgramaAtual().getId(),null,null,null, obj.getAno()), "id", "nome");
	}
		
	/**
	 * Responsável por recuperar os períodos existentes de acordo com o 
	 * tipo de regime letivo do programa
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getPeriodos() throws Exception{
		List<SelectItem> lista = new ArrayList<>();
		if(ValidatorUtil.isNotEmpty(programaTipoRegimeLetivoCadastro)){
			lista = toSelectItens(getGenericDao().findByField(RegimeLetivo.class, "tipoRegimeLetivo.id", programaTipoRegimeLetivoCadastro.getTipoRegimeLetivo().getId()), "id", "codigoRegimeLetivo");
		}
		return lista;
	}
	
	/**
	 * Recupera o curso selecionado para associação com a turma
	 * 
	 * @return
	 */
	public List<Curso> getCursosSelecionados(){
		List<Curso> lista = new ArrayList<Curso>();
		
		for(Curso curso : cursos)
			if(curso.isSelecionado())
				lista.add(curso);
		
		return lista;
	}
	
	public void setCursosSelecionandos(){
		if(!isEmpty(cursos)){
			
			for(Curso c : cursos){
				c.setSelecionado(	c.getId() == obj.getTurmaDisciplinaCurso().get(0).getDisciplinaCurso().getCurso().getId() ||
									c.getId() == obj.getTurmaDisciplinaCurso().get(obj.getTurmaDisciplinaCurso().size() -1).getDisciplinaCurso().getCurso().getId());
					
			}
		}
	}
	
	/**
	 * Recupera o programa do usuário logado
	 * 
	 * @return
	 */
	public Programa getPrograma() {
		if(isModuloCoordenadorPrograma() && getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_PROGRAMA))
			return (Programa) getUsuarioLogado().getPrograma();
		else
			return getProgramaAtual();
	}
	
	/**
	 * Responsável por mostrar os dados da turma ao selecionar uma disciplina
	 * 
	 * @return
	 */
	public boolean isVisualizarDadosTurma(){
		if(obj.getDisciplina() != null && obj.getDisciplina().getId() > 0)
			return true;
		else
			return false;
	}
	
	public boolean isCheckOnlyOne(){
		if(!isEmpty(cursos))
			return (cursos.get(0).getEquivalenciaCreditoCargaHoraria() != cursos.get(cursos.size()-1).getEquivalenciaCreditoCargaHoraria());
			
		return true;
	}
	
	public String descricaoTurmasInconsistentes(){
		return "Linhas em vermelho indicam que a turma está inconsistente. Para remover a inconsistência, " +
				"é necessário alterar a turma ajustando o período para um correspondente no regime letivo do programa e salvar a alteração.";
	}
	
	public boolean isTurmaInconsistente(Turma t){
		if(ValidatorUtil.isEmpty(programaTipoRegimeLetivoConsulta)){
			return true;
		}
		
		for(ProgramaTipoRegimeLetivo p : programaTipoRegimeLetivoConsulta) {
			if(p.getTipoRegimeLetivo().equals(t.getRegimeLetivo().getTipoRegimeLetivo()) && p.getAnoInicio() <= t.getAno())
				return false;
		}
			
		return true;
	}
	
	public Turma getTurma() {
		return turma;
	}

	public void setTurma(Turma turma) {
		this.turma = turma;
	}

	public Integer getPeriodo() {
		return periodo;
	}

	public void setPeriodo(Integer periodo) {
		this.periodo = periodo;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public boolean isCheckAno() {
		return checkAno;
	}

	public void setCheckAno(boolean checkAno) {
		this.checkAno = checkAno;
	}

	public boolean isCheckTurma() {
		return checkTurma;
	}

	public void setCheckTurma(boolean checkTurma) {
		this.checkTurma = checkTurma;
	}

	public boolean isCheckDisciplina() {
		return checkDisciplina;
	}

	public void setCheckDisciplina(boolean checkDisciplina) {
		this.checkDisciplina = checkDisciplina;
	}

	public boolean isCheckDocente() {
		return checkDocente;
	}

	public void setCheckDocente(boolean checkDocente) {
		this.checkDocente = checkDocente;
	}

	public List<Turma> getTurmas() {
		return turmas;
	}

	public void setTurmas(List<Turma> turmas) {
		this.turmas = turmas;
	}

	public List<Curso> getCursos() {
		return cursos;
	}

	public void setCursos(List<Curso> cursos) {
		this.cursos = cursos;
	}

	public boolean isCheckMinterDinter() {
		return checkMinterDinter;
	}

	public void setCheckMinterDinter(boolean checkMinterDinter) {
		this.checkMinterDinter = checkMinterDinter;
	}

	public ProgramaMinterDinter getMinterDinter() {
		return minterDinter;
	}

	public void setMinterDinter(ProgramaMinterDinter minterDinter) {
		this.minterDinter = minterDinter;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public DocenteTurma getDocenteTurma() {
		return docenteTurma;
	}

	public void setDocenteTurma(DocenteTurma docenteTurma) {
		this.docenteTurma = docenteTurma;
	}

	public String getNomeDocente() {
		return nomeDocente;
	}

	public void setNomeDocente(String nomeDocente) {
		this.nomeDocente = nomeDocente;
	}

	public int getAnoInicial() {
		return anoInicial;
	}

	public void setAnoInicial(int anoInicial) {
		this.anoInicial = anoInicial;
	}

	public int getAnoFinal() {
		return anoFinal;
	}

	public void setAnoFinal(int anoFinal) {
		this.anoFinal = anoFinal;
	}

	private void setIsProgramaAtivo() {
		this.isProgramaAtivo = getProgramaAtual().getSituacaoPrograma().getTipoSituacao().getId() != TipoSituacao.DESATIVADO;
	}
	
	public boolean isProgramaAtivo() {
		return isProgramaAtivo;
	}

}
