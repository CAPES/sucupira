package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaAreaConcentracaoDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaAreaConcentracao;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaCurso;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorDisciplina;
import br.gov.capes.sucupira.coletaonline.validador.DisciplinaValidador;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * Responsável por realizar as operações que envolve disciplinas
 * 
 * @author Thalisson Muriel
 *
 */
@Named("disciplinaMBean")
@SessionScoped
public class DisciplinaMBean extends ColetaOnlineMBean<Disciplina> {
	
	public final static String CADASTRAR = "/coleta_online/disciplina/formDisciplina";
	
	public final static String LISTAGEM = "/coleta_online/disciplina/listaDisciplina";
	
	public final static String VIEW = "/coleta_online/disciplina/viewDisciplina";
	
	public final static String REFERENCIA = "/coleta_online/disciplina/alterarReferenciaDisciplina";
	
	/** Responsável por realizar as consultas referentes as Disciplinas */
	@Inject
	private DisciplinaDao dao;
	
	/** Responsável por realizar as consultas referentes as Intituições de Ensino */
	@Inject
	private ProgramaInstituicaoEnsinoDao programaIEDao;
	
	@Inject
	private DisciplinaValidador validador;
	
	/** Responsável por realizar as validações das regras de negócio referentes as Disciplinas */
	@EJB
	private ProcessadorDisciplina processador;
	
	/** Auxilia nos filtros da consulta */
	private String nomeDisciplinaConsulta;
	private Long idGrauAcademicoConsulta;
	private Date dataInicioConsulta;
	private Date dataFimConsulta;
	private boolean disciplinasAtivas; 
	
	/** Indica as disciplinas encontradas na consulta */
	private List<Disciplina> disciplinas;
	
	/** Utilizado para auxiliar na consulta */
	private Disciplina disciplina;
	
	/** Armazena o grau acadêmico usado na consulta */
	private long idGrauAcademico;
	
	/** Indica se a consulta é pela disciplina */
	private boolean checkDisciplina;
	
	/** Indica se a consulta é pelo nível */
	private boolean checkNivel;
	
	/** Indica se a consulta é pelo período */
	private boolean checkPeriodo;
	
	/** Indica se a consulta é pelo período */
	private boolean checkSomenteDisciplinasAtivas;	
	
	/** Indica a área de concentração que será adicionada a disciplina */
	private AreaConcentracaoPrograma areaConcentracao;
	
	/** Indica uma lista de cursos */
	private List<Curso> cursos;
	
	private boolean isProgramaAtivo;
	/**
	 * Construtor padrão
	 */
	public DisciplinaMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new Disciplina();
		
		disciplina = new Disciplina();
		disciplina.setProgramaInstituicao(new ProgramaInstituicaoEnsino());
		
		disciplinas = new ArrayList<Disciplina>();
		
		areaConcentracao = new AreaConcentracaoPrograma();
		idGrauAcademico = 0;

		checkDisciplina = false;
		checkNivel = false;
		checkPeriodo = false;
		checkSomenteDisciplinasAtivas = false;
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String entrarManutencaoDisciplina() throws DAOException{
		checkTransacao("coletaOnline.disciplinas.gerenciar");
		
		reset();
		setIsProgramaAtivo();
		return redirect(consultar());
	}
	
	/**
	 * Responsável por iniciar o cadastro de uma disciplina
	 * 
	 * @return
	 */
	public String preCadastrar() throws DAOException{
		checkTransacao("coletaOnline.disciplinas.gerenciar");
		
		iniciarOperacao();

		reset();
		
		cursos = programaIEDao.buscarCursosByPrograma(getProgramaAtual().getId());
		
		for(Curso c : cursos)
			c.setSelecionado(false);
		
		return redirect(CADASTRAR);
	}
	
	/**
	 * Responsável por recuperar todas as áres de concentração de um programa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllAreasConcentracao() throws Exception{
		List<Curso> cursosSelecionados = new ArrayList<Curso>();
		for(Curso cursoInterador : cursos){
			if(cursoInterador.isSelecionado())
				cursosSelecionados.add(cursoInterador);
		}
		if(ValidatorUtil.isNotEmpty(cursosSelecionados))
			return toSelectItens(programaIEDao.buscarAreasConcentracaoByCursos(cursosSelecionados), "id", "nome");
		else
		   return null;
	}
	
	/**
	 * Responsável por remover os espaços em branco da sigla
	 * 
	 * @param e
	 */
	public void formataSigla(AjaxBehaviorEvent e){
		if(!ValidatorUtil.isEmpty(obj.getSigla()))
			obj.setSigla(obj.getSigla().replace(" ", ""));
	}
	
	/**
	 * Responsável por remover os espaços em branco do número
	 * 
	 * @param e
	 */
	public void formataNumero(AjaxBehaviorEvent e){
		if(!ValidatorUtil.isEmpty(obj.getNumero()))
			obj.setNumero(obj.getNumero().replace(" ", ""));
	}
	
	/**
	 * Responsável por associar uma área de concentração a disciplina
	 * 
	 * @throws DAOException 
	 */
	public void addArea(AjaxBehaviorEvent e) throws DAOException{
		checkTransacao("coletaOnline.disciplinas.gerenciar");
		
		ListaMensagens lista = new ListaMensagens();
		
		if(ValidatorUtil.isNotEmpty(areaConcentracao))
			areaConcentracao =  getGenericDao().findByPrimaryKey(areaConcentracao);
		
		ValidatorUtil.validateRequired(areaConcentracao, "Área de Concentração", lista);
		
		List<DisciplinaAreaConcentracao> objTeste = new ArrayList<DisciplinaAreaConcentracao>(obj.getDisciplinaAreaConcentracao());
		
		DisciplinaAreaConcentracao d = new DisciplinaAreaConcentracao();
		d.setAreaConcentracaoPrograma(areaConcentracao);
		objTeste.add(d);
		List<String> msg = validador.validaAdicaoAreaConcentracao(objTeste);
		
		if (ValidatorUtil.isNotEmpty(msg))
			lista.addAllErro(msg);
		
		
		if(!lista.isEmpty()){
			addMensagensAjax(lista, e.getComponent().getClientId());
			return;
		}
		
		Disciplina disciplina = new Disciplina();
		disciplina.setId(obj.getId());
		
		d.setDisciplina(disciplina);
		d.setPrograma(getProgramaAtual());
		
		obj.getDisciplinaAreaConcentracao().add(d);
		
		areaConcentracao = new AreaConcentracaoPrograma();
	}
	
	/**
	 * Responsável por remover uma área de concentração da disciplina
	 * 
	 * @param e
	 */
	public void removerArea(long idArea){
		checkTransacao("coletaOnline.disciplinas.gerenciar");

		if(idArea > 0){
			
			int index = 0;
			for(DisciplinaAreaConcentracao dis : obj.getDisciplinaAreaConcentracao()){
				if(dis.getAreaConcentracaoPrograma().getId() == idArea){
					
					if(dis.getId() > 0)
						obj.getDisciplinaAreaConcentracaoRemovidas().add(dis);
					
					obj.getDisciplinaAreaConcentracao().remove(index);
					break;
				}
				
				index++;
			}
		}
	}
	
	/**
	 * Responsável por cadastrar uma disciplina
	 * 
	 * @return
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String cadastrar() throws ConfiguracaoAmbienteException, Exception{
		checkTransacao("coletaOnline.disciplinas.gerenciar");
		
		obj.setNome(obj.getNome().trim());
		obj.setSigla(obj.getSigla().trim());
		
		try {
			preencherCursosSelecionados();
			if(!validate())
				return null;
			
			
			boolean alterar = obj.getId() > 0;
			
			if(!alterar){
				obj.setProgramaInstituicao(getProgramaIesAtual());
				obj.setPrograma(getProgramaAtual());
			}
			
			processador.cadastrarAlterar(obj);
			
			addMensagemInformacao(alterar ? MensagensArquitetura.ALTERADO_COM_SUCESSO : MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Disciplina");
			
			for (Curso curso : getDao(CursoDao.class).findByPrograma(obj.getPrograma().getId())) {
				if(ValidatorUtil.isNotEmpty(curso.getInicioFuncionamento()) && obj.getDataInclusao().before(curso.getInicioFuncionamento()))
					addMensagemAviso("A disciplina foi cadastrada com uma data de início menor que a data de início do(s) curso(s) selecionado(s). "
							+ "A data deve ser igual ou posterior a data de início do curso.");
			}
			
			finalizarOperacao();
			reset();
			return consultar();

		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por preencher os cursos Selecionados e os Removidos
	 */
	private void preencherCursosSelecionados(){
		
		if(obj.getId() > 0)
			obj.setDisciplinasCurso(getDao(DisciplinaCursoDao.class).findProjetadoByDisciplina(obj.getId()));
		else
			obj.setDisciplinasCurso(new ArrayList<DisciplinaCurso>());
		
		obj.setDisciplinasCursoRemovidas(new ArrayList<DisciplinaCurso>());
		
		for(Curso c : cursos){
			
			//Caso foi selecionado vai para a lista de removidos
			if(!c.isSelecionado()){
				
				for(DisciplinaCurso dc : obj.getDisciplinasCurso()){
					if(dc.getId() > 0 && dc.getCurso().getId() == c.getId()){
						obj.getDisciplinasCursoRemovidas().add(dc);
						obj.getDisciplinasCurso().remove(dc);
						break;
					}
				}
				
			//Caso foi selecionado
			}else{
				
				boolean existe = false;
				for(DisciplinaCurso dc : obj.getDisciplinasCurso()){
					if(dc.getCurso().getId() == c.getId()){
						existe = true;
						break;
					}
				}
				
				if(!existe){
					DisciplinaCurso d = new DisciplinaCurso();
					d.setCurso(c);
					
					Disciplina disciplina = new Disciplina();
					disciplina.setId(obj.getId());
					
					d.setDisciplina(disciplina);
					d.setProgramaInstituicao(getProgramaIesAtual());
					d.setPrograma(getProgramaAtual());
					d.setDataInclusao(new Date());
					d.setDataExclusao(null);
					
					
				
					obj.getDisciplinasCurso().add(d);
				}
			}
		}
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public boolean validate() throws ConfiguracaoAmbienteException, Exception{
		ListaMensagens lista = new ListaMensagens();
		
		List<String> erros = validador.validaRegrasDadosObrigatorios(obj);
		
		if (!erros.isEmpty())
			lista.addErro(erros);
	
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por realizar a consulta das disciplinas
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultar() throws DAOException{
		
		if(!validateConsulta())
			return null;
		
		preencherVariaveisConsulta();
		
		getPaginacao().setPaginaAtual(1);
		
		carregarDadosListagem();
		
		if(disciplinas.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}
	
	/**
	 * Preenche as variáveis para a consulta
	 */
	private void preencherVariaveisConsulta() {
		nomeDisciplinaConsulta = null;
		idGrauAcademicoConsulta = null;
		dataInicioConsulta = null;
		dataFimConsulta = null;
		disciplinasAtivas = false;
		
		if(checkDisciplina)
			nomeDisciplinaConsulta = disciplina.getNome();
		if(checkNivel)
			idGrauAcademicoConsulta = idGrauAcademico;
		if(checkPeriodo){
			dataInicioConsulta = disciplina.getDataInclusao();
			dataFimConsulta = disciplina.getDataExclusao();
		}
		
		disciplinasAtivas = checkSomenteDisciplinasAtivas;
	}

	/**
	 * Valida os campos de consulta
	 * 
	 * @return
	 */
	private boolean validateConsulta() {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkDisciplina)
			ValidatorUtil.validateRequiredFiltroBusca(disciplina.getNome(), "Disciplina", lista);

		if(checkNivel)
			ValidatorUtil.validateRequiredFiltroBusca(idGrauAcademico, "Nível", lista);
		
		if(checkPeriodo){
			ValidatorUtil.validaDatasNoPeriodoInformado(disciplina.getDataInclusao(), disciplina.getDataExclusao(), "Período de vigência", lista);
			if(!ValidatorUtil.isEmpty(disciplina.getDataExclusao()))
				ValidatorUtil.validaOrdemTemporalDatas(disciplina.getDataInclusao(), disciplina.getDataExclusao(), false, "Período de vigência", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	public void carregarDadosListagem() throws DAOException{
		disciplinas = dao.findGeral(getProgramaAtual().getId(),
									null, 
									nomeDisciplinaConsulta, 
									idGrauAcademicoConsulta, 
									dataInicioConsulta, 
									dataFimConsulta, 
									getPaginacao(),
									disciplinasAtivas);
	}
	
	/**
	 * Responsável por visualizar os dados de uma disciplina
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public void visualizar() throws DAOException{
		checkTransacao("coletaOnline.disciplinas.gerenciar", "coletaOnline.disciplinas.visualizar", "coletaOnline.consultaGeral.disciplina");
			
		long idDisciplina = getParameterLong("idDisciplina");
		getGenericDao().checkExitencia(Disciplina.class, idDisciplina);
		
		objView = getGenericDao().findByPrimaryKey(Disciplina.class, idDisciplina);
		objView.setTurmas(TurmaHelper.findGeral(true, false, 0, 0, null, objView.getId(), null, 0, 0, 0, 0, 0, 0, null));
		objView.getPrograma().setRede(getDao(ProgramaDao.class).isProgramaEmAssociacao(objView.getPrograma().getId()));
		objView.setDisciplinasCurso(getDao(DisciplinaCursoDao.class).findByDisciplina(objView.getId()));
		objView.setDisciplinaAreaConcentracao(getDao(DisciplinaAreaConcentracaoDao.class).findByDisciplina(objView.getId()));
	}
	
	/**
	 * Responsável por recuperar a disciplina que será alterada
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String preAlterar() throws Exception{
		checkTransacao("coletaOnline.disciplinas.gerenciar");
		
		iniciarOperacao();
		
		long idDisciplina = getParameterLong("id_disciplina");

		if(isAlteracaoColeta()){
			idDisciplina = getIdObj();
			setAlteracaoColeta(false);
		}
		
		obj = getGenericDao().findByPrimaryKey(Disciplina.class, idDisciplina);
		
		if(!ValidatorUtil.isEmpty(obj.getDisciplinaAreaConcentracao()))
				obj.getDisciplinaAreaConcentracao().iterator();
		
		preencherColecoes();
		
		cursos = programaIEDao.buscarCursosByPrograma(obj.getPrograma().getId());
		
		for(Curso c : cursos){
			for(DisciplinaCurso dc : obj.getDisciplinasCurso())
				if(c.getId() == dc.getCurso().getId())
					c.setSelecionado(true);
		}
		
		areaConcentracao = new AreaConcentracaoPrograma();
		
		return redirect(CADASTRAR);
	}
	
	public String preCopiar() throws Exception{
		preAlterar();
		
		obj.setId(0);
		obj.setTurmas(new ArrayList<Turma>());
		
		for(DisciplinaCurso dc : obj.getDisciplinasCurso())
			dc.setId(0);
		
		for(DisciplinaAreaConcentracao dac : obj.getDisciplinaAreaConcentracao())
			dac.setId(0);
				
		return redirect(CADASTRAR); 
	}
	
	/**
	 * Responsável por recuperar os atributos lazy
	 */
	private void preencherColecoes(){
		obj.setDisciplinasCurso(getDao(DisciplinaCursoDao.class).findByDisciplina(obj.getId()));
		obj.setDisciplinaAreaConcentracao(getDao(DisciplinaAreaConcentracaoDao.class).findByDisciplina(obj.getId()));
		obj.setDisciplinaAreaConcentracaoRemovidas(new ArrayList<DisciplinaAreaConcentracao>());
	}
	
	/**
	 * Responsável por remover uma disciplina
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String remover() throws DAOException{
		checkTransacao("coletaOnline.disciplinas.gerenciar");
		
		try{
			
			long idDisciplina = getParameterLong("id_disciplina");
			
			obj = getGenericDao().findByPrimaryKey(Disciplina.class, idDisciplina);
			if(ValidatorUtil.isEmpty(obj))
					return consultar();
			processador.remover(obj);
			
			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Disciplina");
			
			return consultar();
			
		} catch (NegocioException e){
			addMensagens(e.getListaMensagens());
			
			return null;
		}
	}
	
	/**
	 * Responsável por voltar para a página de listagem
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String voltarListagem() throws DAOException{
		checkTransacao("coletaOnline.disciplinas.gerenciar");
		
		finalizarOperacao();
		return redirect(consultar());
	}
	
	/**
	 * Cancela o cadastro de uma disciplina
	 * 
	 * @return
	 */
	public String cancelar(){
		reset();
		return super.cancelar();
	}
	
	/**
	 * Autocomplete da disciplinas utilizado na consulta de disciplinas
	 * 
	 * @param codigoNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteDisciplina(String codigoNome) throws Exception{
		return toSelectItens(dao.findCodigoNome(codigoNome, getProgramaIesAtual().getId()), "id", "descricao");
	}
	
	/**
	 * Verifica se o programa é em rede
	 * 
	 * @return
	 */
	public boolean isProgramaRede(){
		return getDadosAcesso().isProgramaRede();
	}
	
	/**
	 * Exibe o texto descritivo sobre as referências
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String getTextoDescritivoReferencias() throws DAOException{
		return "Caro(a) Coordenador(a),<br/><br/>" + 
			"<p>O gerenciamento de referências é uma funcionalidade que apresenta as referências " +
			"associadas à disciplina selecionada e permite, desta forma, que tais referências possam " +
			"ser realocadas para outras disciplinas, possibilitando o gerenciamento entre as referências " +
			"e a integridade das informações. Para que seja possível gerenciar as turmas associadas à disciplina, o sistema apresenta como opções " +
			"as demais disciplinas vinculadas ao programa, respeitando as seguintes regras:" +
			"<ul>" +
			"<li>Deve pertencer ao mesmo curso da disciplina selecionada;</li>" +
			"<li>Deve possuir a mesma quantidade de créditos da disciplina selecionada;</li>" +
			"</ul>" +
			"</p>";
	}
	
	public List<Curso> getCursos() throws Exception{
		return cursos;
	}
	
	public List<Disciplina> getDisciplinas() {
		return disciplinas;
	}

	public void setDisciplinas(List<Disciplina> disciplinas) {
		this.disciplinas = disciplinas;
	}

	public Disciplina getDisciplina() {
		return disciplina;
	}

	public void setDisciplina(Disciplina disciplina) {
		this.disciplina = disciplina;
	}

	public boolean isCheckDisciplina() {
		return checkDisciplina;
	}

	public void setCheckDisciplina(boolean checkDisciplina) {
		this.checkDisciplina = checkDisciplina;
	}

	public boolean isCheckSomenteDisciplinasAtivas() {
		return checkSomenteDisciplinasAtivas;
	}
	
	public void setCheckSomenteDisciplinasAtivas(boolean checkSomenteDisciplinasAtivas) {
		this.checkSomenteDisciplinasAtivas = checkSomenteDisciplinasAtivas;
	}
	
	public boolean isCheckNivel() {
		return checkNivel;
	}

	public void setCheckNivel(boolean checkNivel) {
		this.checkNivel = checkNivel;
	}

	public AreaConcentracaoPrograma getAreaConcentracao() {
		return areaConcentracao;
	}

	public void setAreaConcentracao(AreaConcentracaoPrograma areaConcentracao) {
		this.areaConcentracao = areaConcentracao;
	}

	public double getCalculoCH(double equivalencia, double creditos){
		return equivalencia * creditos;
	}

	public String getDescricaoHora(double equivalencia, double creditos){
		if (equivalencia * creditos <= 1)
			return " (h)";
		else
			return " (hs)";
			
	}

	public void setCursos(List<Curso> cursos) {
		this.cursos = cursos;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public long getIdGrauAcademico() {
		return idGrauAcademico;
	}

	public void setIdGrauAcademico(long idGrauAcademico) {
		this.idGrauAcademico = idGrauAcademico;
	}
	private void setIsProgramaAtivo() {
		this.isProgramaAtivo = getProgramaAtual().getSituacaoPrograma().getTipoSituacao().getId() != TipoSituacao.DESATIVADO;
	}
	
	public boolean isProgramaAtivo() {
		return isProgramaAtivo;
	}

}
