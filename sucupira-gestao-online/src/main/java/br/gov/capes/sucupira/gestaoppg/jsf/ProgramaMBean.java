package br.gov.capes.sucupira.gestaoppg.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.inject.Inject;
import javax.inject.Named;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.util.ProgramaUtil;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.jsf.CursoMBean;
import br.gov.capes.sucupira.curso.negocio.ProcessadorCurso;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaIdiomaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaTipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIdioma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaTipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorPrograma;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;

/**
 * Mbean que cuida do CRUD do programa
 * @author Jusabe Samuel
 */
@Named
@SessionScoped
public class ProgramaMBean extends ListagemProgramaMBean<Programa> {
	
	private static final long serialVersionUID = 7620215890222157089L;

	private final String TRANSACAO_GERENCIAR_PROGRAMA = "gestaoppg.programas.gerenciar";
	private final String TRANSACAO_GERENCIAR_PROGRAMA_ONLINE = "coletaOnline.dadosCadastraisPrograma.gerenciar";
	
	private final String FORM_ABA_DADOS_BASICOS = "/gestaoppg/programas/forms/formAbaDadosBasicos";
	private final String FORM_ABA_DADOS_INSTITUICIONAIS = "/gestaoppg/programas/forms/formAbaDadosInstitucionais";
	private final String FORM_ABA_DADOS_CURSO = "/gestaoppg/programas/forms/formAbaDadosCursos";
	
	private final String FORM_PROGRAMA_IES = "/gestaoppg/programas/forms/formDadosInstituicaoEnsino";
	private final String FORM_CURSO = "/gestaoppg/programas/forms/formDadosCurso";
	
	@EJB
	private ProcessadorPrograma processadorPrograma;
	
	@EJB
	private ProcessadorCurso processadorCurso; 
	
	@Inject
	private ProgramaInstituicaoEnsinoMBean programaIesMBean;
	
	@Inject 
	private CursoMBean cursoMBean;

	/** Indica as abas numericamente e seus respectivos destinos */
	private Map<Integer, String> mapAbas;
	
	private AreaConcentracaoPrograma areaConcentracao;
	
	private ProgramaTipoRegimeLetivo programaTipoRegimeLetivo;
	
	private boolean permiteAlterarDadosProgramaEmRede;
	
	public ProgramaMBean(){
		init();
	}
	
	private void init() {
		obj = new Programa();
		mapAbas = new HashMap<Integer, String>();
		mapAbas.put(1, FORM_ABA_DADOS_BASICOS);
		mapAbas.put(2, FORM_ABA_DADOS_INSTITUICIONAIS);
		mapAbas.put(3, FORM_ABA_DADOS_CURSO);
		if(isModuloGestaoPPG()){
			mapAbas.put(4, LISTAGEM);
		}else{
			mapAbas.put(4, getPaginaModuloAtual());
		}
	}
	
	/**
	 * Ponto de entrada para se alterar um programa
	 * @return
	 * @throws DAOException
	 */
	public String preAlterar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR_PROGRAMA, TRANSACAO_GERENCIAR_PROGRAMA_ONLINE);
		
		long idPrograma = getParameterLong("id_programa");
		getGenericDao().checkExitencia(Programa.class, idPrograma);
		
		obj = getGenericDao().findByPrimaryKey(Programa.class, idPrograma);
		obj.setProgramasInstituicaoEnsino(null);
		obj.setCursos(getDao(CursoDao.class).findGeralProjetado(obj.getId()));
		obj.setHistoricoTipoRegimeLetivo(getDao(ProgramaTipoRegimeLetivoDao.class).findByPrograma(obj.getId()));
		obj.setAreasConcentracaoPrograma(getDao(AreaConcentracaoProgramaDao.class).findByPrograma(obj.getId()));
		obj.setDataRecomendacao(getDao(ProgramaDao.class).findDataRecomendacao(obj.getId()));
		obj.setDataInicioFuncionamento(getDao(ProgramaDao.class).findDataInicioFuncionamento(obj.getId()));
		
		if(ValidatorUtil.isNotEmpty(getUsuarioLogado().getIes())){
			long idIes = getUsuarioLogado().getIes().getId();
			obj.setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(obj.getId(),idIes));
		}
		else
			obj.setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(obj.getId(),0));
		
		ProgramaIdioma progIdioma = getDao(ProgramaIdiomaDao.class).findProgramaIdiomaByIdPrograma(obj.getId());
		if(ValidatorUtil.isNotEmpty(progIdioma)) {
			obj.setNomeIngles(progIdioma.getNomeIngles());
		}
		
		areaConcentracao = new AreaConcentracaoPrograma();
		
		programaTipoRegimeLetivo = new ProgramaTipoRegimeLetivo();
		programaTipoRegimeLetivo.setTipoRegimeLetivo(new TipoRegimeLetivo());
		
		permiteAlterarDadosProgramaEmRede = isPermiteAlterarInformacoesProgramaEmRede();
		
		return redirect(mapAbas.get(1));
	}
	
	/**
	 * Ponto de entrada para se alterar um programa instituição de ensino
	 * @return
	 * @throws DAOException
	 */
	public String preAlterarProgramaInstituicaoEnsino() throws DAOException{
		programaIesMBean.preAlterar();
		return redirect(FORM_PROGRAMA_IES);
	}
	
	/**
	 * Ponto de entrada para se cadastrar um novo programa instituição de ensino
	 * @return
	 */
	public String preCadastrarProgramaInstituicaoEnsino(){
		programaIesMBean.preCadastrar(obj);
		return redirect(FORM_PROGRAMA_IES);
	}
	
	/**
	 * Cadastra ou altera um programa instituição de ensino
	 * @return
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public String cadastrarProgramaInstituicaoEnsino() throws DAOException, NegocioException{
		if(programaIesMBean.cadastrar()){
			carregarDadosAba(2);
			return redirect(mapAbas.get(2));
		}
		return redirect(FORM_PROGRAMA_IES);
	}
	
	/**
	 * Remove uma Instituição de Ensino do programa
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String removerProgramaInstituicaoEnsino() throws DAOException, NegocioException{
		long idProgramaIes = getParameterLong("id_programa_instituicao_ensino");
		programaIesMBean.removerProgramaInstituicaoEnsino(idProgramaIes);
		carregarDadosAba(2);
		return redirect(mapAbas.get(2));
	}
	
	/**
	 * Ponto de entrara para alterar um curso
	 * @return
	 * @throws DAOException 
	 * @throws ServicoDocumentosException 
	 */
	public String preAlterarCurso() throws DAOException, ServicoDocumentosException{
		cursoMBean.preAlterar();
		return redirect(FORM_CURSO);
	}
	
	/**
	 * Ponto de entrada para se cadastrar um novo curso
	 * @return
	 */
	public String preCadastrarCurso(){
		cursoMBean.preCadastrar(obj);
		return redirect(FORM_CURSO);
	}
	
	/**
	 * Cadastrar ou altera um curso
	 * @return
	 * @throws ServicoDocumentosException 
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String cadastrarCurso() throws DAOException, IOException, SQLException, ServicoDocumentosException, NegocioException{
		if(cursoMBean.cadastrar()){
			carregarDadosAba(3);
			return redirect(mapAbas.get(3));
		}
		return null;
	}
	
	/**
	 * Cancela o cadastro de um curso
	 * @return
	 */
	public String cancelarCadastrarCurso(){
		cursoMBean.cancelar();
		carregarDadosAba(3);
		return redirect(mapAbas.get(3));
	}
	
	/**
	 * Cancela o cadastro de um programa instituição de ensino
	 * @return
	 */
	public String cancelarCadastrarProgramaInstituicaoEnsino(){
		programaIesMBean.cancelar();
		carregarDadosAba(2);
		return redirect(mapAbas.get(2));
	}
	
	/**
	 * Retorna para a tela de listagem
	 * @return
	 */
	public String cancelarAlteracaoPrograma(){
		if(isModuloGestaoPPG()){
			return redirect(LISTAGEM);
		}else{
			return redirect(getModuloObjAtual().getPagina());
		}
	}
	
	/**
	 * Resposável por redirecionar para a próxima aba
	 * @param nrAbaAtual
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String proximaAba(int nrAbaAtual) throws DAOException, NegocioException {
		String retorno = null;
		
		
		if(validateAba(nrAbaAtual)){
			cadastrar(nrAbaAtual);
			
			int nrProxAba = nrAbaAtual+1;
			carregarDadosAba(nrProxAba);
			
			retorno = mapAbas.get(nrProxAba);
			
		}
		
		return redirect(retorno);
	}
	
	/**
	 * Carrega os dados da aba passada por parametros
	 * @param proximaAba
	 */
	private void carregarDadosAba(int nrAba) {
		if(nrAba == 1){
			obj.setHistoricoTipoRegimeLetivo(getDao(ProgramaTipoRegimeLetivoDao.class).findByPrograma(obj.getId()));
			obj.setAreasConcentracaoPrograma(getDao(AreaConcentracaoProgramaDao.class).findByPrograma(obj.getId()));
			areaConcentracao = new AreaConcentracaoPrograma();
		}else if(nrAba == 2){
			obj.setProgramasInstituicaoEnsino(getDao(ProgramaInstituicaoEnsinoDao.class).findProgramaIesComEnderecoFisicoByPrograma(obj.getId()));
		}else if(nrAba == 3){
			obj.setCursos(getDao(CursoDao.class).findGeralProjetado(obj.getId()));
		}else if(nrAba == 4){
			if(isModuloGestaoPPG()){
				carregarDadosListagem();
			}
		}
	}

	/**
	 * Cadastra os dados de uma determinada aba
	 * @param nrAbaAtual
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	private void cadastrar(int nrAbaAtual) throws DAOException, NegocioException {
		if(nrAbaAtual == 1){
			processadorPrograma.cadastrar(obj);
			addMensagemInformacao("Dados básicos do programa foram gravados com sucesso.");
		}else if(nrAbaAtual == 2){
			programaIesMBean.atualizarInstituicaoEnsinoPrincipal(obj.getProgramasInstituicaoEnsino(), obj.getId());
			atualizarUsuarioLogado();
			addMensagemInformacao("Dados da(s) Instituição(ões) de Ensino foram gravadas com sucesso.");
		}else if(nrAbaAtual == 3){
			addMensagemInformacao("Operação concluída com sucesso.");
		}
	}
	
	/**
	 * Atualiza o usuário logado da aplicação com os novos dados do {@link ProgramaInstituicaoEnsino}
	 * @throws DAOException
	 */
	private void atualizarUsuarioLogado() throws DAOException {
		
		if(getUsuarioLogado().coordenador() && getModuloObjAtual().isPortalCoordenadorPpg()){
			
			BeanUtil.getBean(PortalColetaOnlineMBean.class).setDadosInUsuarioLogado();
		
		}else if(getUsuarioLogado().proReitor() && getModuloObjAtual().isPortalProReitor()){

			BeanUtil.getBean(PortalColetaOnlineMBean.class).setDadosProReitorInUsuarioLogado();
			
		}
	}
	
	/**
	 * Valida a inserção de um novo tipo de regime letivo no programa
	 * @param e 
	 * @return
	 */
	public boolean validateAdicionarTipoRegimeLetivo(AjaxBehaviorEvent e){
		
		ListaMensagens lista = processadorPrograma.validaAdicionarTipoRegimeLetivo(programaTipoRegimeLetivo, obj);
		
		if(!lista.isEmpty()){
			addMensagensAjax(lista, e.getComponent().getClientId());
		}
		
		return lista.isEmpty();
	}
	
	/**
	 * Adiciona um novo tipo de regime letivo ao programa
	 * @return
	 */
	public void adicionarTipoRegimeLetivo(AjaxBehaviorEvent e){
		
		if(!validateAdicionarTipoRegimeLetivo(e)){
			return;
		}
		
		programaTipoRegimeLetivo.setPrograma(obj);
		programaTipoRegimeLetivo.setTipoRegimeLetivo(getGenericDao().findByPrimaryKey(programaTipoRegimeLetivo.getTipoRegimeLetivo()));
		
		obj.getHistoricoTipoRegimeLetivo().add(programaTipoRegimeLetivo);
		
		programaTipoRegimeLetivo = new ProgramaTipoRegimeLetivo();
		programaTipoRegimeLetivo.setTipoRegimeLetivo(new TipoRegimeLetivo());
	}
	
	/**
	 * Remove o tipo de regime letivo de um programa
	 * @param pt
	 * @return
	 */
	public void removerTipoRegimeLetivo(ProgramaTipoRegimeLetivo pt){
		obj.getHistoricoTipoRegimeLetivo().remove(pt);
	}

	/**
	 * Valida a adição de uma área de avaliação
	 * @return
	 * @throws NegocioException 
	 */
	public boolean validateAdicionarAreaConcentracao() throws NegocioException{
		
		processadorPrograma.validaAdicionarAreaConcentracao(areaConcentracao, obj);
		
		return true;		
	}
	
	/**
	 * Adiciona uma área de concentração ao programa
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	public String adicionarAreaConcentracao() throws NegocioException {
		checkTransacao(TRANSACAO_GERENCIAR_PROGRAMA, TRANSACAO_GERENCIAR_PROGRAMA_ONLINE);

		if(!validateAdicionarAreaConcentracao()){
			return null;
		}
		
		obj.getAreasConcentracaoPrograma().add(areaConcentracao);
		
		areaConcentracao = new AreaConcentracaoPrograma();
		
		return null;
	}

	/**
	 * Responsável por remover uma área de concentração do programa
	 * @return
	 * @throws NegocioException
	 */
	public String removerAreaConcentracao() throws NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR_PROGRAMA, TRANSACAO_GERENCIAR_PROGRAMA_ONLINE);

		Integer index = getParameterInt("index");

		if(index != null && index >= 0){
			if(index < obj.getAreasConcentracaoPrograma().size()){
				
				AreaConcentracaoPrograma areaToRemove = obj.getAreasConcentracaoPrograma().get(index.intValue());
				
				validateRemoverAreaConcentracao(areaToRemove);
				
				if(areaToRemove.getId() > 0){
					if(ValidatorUtil.isEmpty(obj.getAreasConcentracaoRemovidas())){
						obj.setAreasConcentracaoRemovidas(new ArrayList<AreaConcentracaoPrograma>());
					}
					obj.getAreasConcentracaoRemovidas().add(areaToRemove);
				}
				
				obj.getAreasConcentracaoPrograma().remove(index.intValue());
			}
		}
		
		areaConcentracao = new AreaConcentracaoPrograma();

		return null;	
	}

	/**
	 * Valida a remoção de uma área de concentração
	 * @param areaToRemove
	 * @throws NegocioException
	 */
	private void validateRemoverAreaConcentracao(AreaConcentracaoPrograma areaToRemove) throws NegocioException {
		
		processadorPrograma.validaRemoverAreaConcentracao(areaToRemove);
	}

	/**
	 * Valida os dados da aba atual
	 * @param numeroAba
	 * @return
	 * @throws NegocioException 
	 */
	private boolean validateAba(int numeroAba) throws NegocioException {
		
		boolean valid = true; 
		
		if(numeroAba == 1){
			validateAbaDadosBasicos();
		}else if(numeroAba == 2){
			validateAbaDadosInstitucionais();
		}else if(numeroAba == 3){
			validateAbaDadosCursos();
		}
		
		return valid;
	}
	
	/**
	 * Valida a aba de cursos
	 * @return
	 * @throws NegocioException 
	 */
	private void validateAbaDadosCursos() throws NegocioException {
		processadorPrograma.validaAbaDadosCursos(obj, processadorCurso.recuperaUltimaAlteracaoCursoByPrograma(obj.getId()));
	}

	/**
	 * Valida a aba de cursos
	 * @return
	 * @throws NegocioException 
	 */
	private void validateAbaDadosInstitucionais() throws NegocioException {
		processadorPrograma.validaAbaDadosInstitucionais(obj);
	}

	/**
	 * Valida os dados básicos do programa
	 * @return
	 * @throws NegocioException 
	 */
	public void validateAbaDadosBasicos() throws NegocioException {
		processadorPrograma.validaDadosObrigatorios(obj, isPerfilDAV());
	}

	/**
	 * Valida os dados das áreas de concentração do programa
	 * E retorna uma lista com as mensagens de erro encontradas.
	 * @return
	 */
	private HashSet<String> validateListaAreaConcentracaoPrograma() {
		HashSet<String> mensagensArea = new HashSet<String>();
		for(AreaConcentracaoPrograma area : obj.getAreasConcentracaoPrograma()){
			if(ValidatorUtil.isEmpty(area.getNome())){
				mensagensArea.add("Existe uma ou mais áreas de concentração com o nome vazio.");
			}
			if(!ValidatorUtil.validateCampoDate(area.getDataInclusao(), "", null)){
				mensagensArea.add("Existe uma ou mais áreas de concentração com a data de início inválida.");
			}else{
				if(ValidatorUtil.isNotEmpty(area.getDataExclusao()) && !ValidatorUtil.validateCampoDate(area.getDataExclusao(), "", null)){
					mensagensArea.add("Existe uma ou mais áreas de concentração com a data de fim inválida.");
				}
			}
			if(!CalendarUtil.isOrdemTemporal(obj.getDataInicioFuncionamento(), area.getDataInclusao(), true))
				mensagensArea.add("A data de início da área de concentração deve ser maior ou igual a data de início do programa.");
		}
		return mensagensArea;
	}
	
	/**
	 * Responsável por mudar de aba
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String mudarAba(int nrAbaAtual, int nrProxAba) throws DAOException, NegocioException{
		String retorno = null;
		if(validateAba(nrAbaAtual)){
			carregarDadosAba(nrProxAba);
			retorno = mapAbas.get(nrProxAba);
		}
		return redirect(retorno);
	}
	
	/**
	 * Verifica se está na ultima aba do cadastro
	 * @return
	 */
	public boolean ultimaAba(int nrAba){
		return (mapAbas.size() - nrAba) == 1;
	}
	
	/**
	 * Verifica se é permitido alterar o nome a área de concentração
	 * @param area
	 * @return
	 */
	public boolean isPermiteAlterarNomeArea(AreaConcentracaoPrograma area){
		return area.getId() == 0;
	}
	
	/**
	 * Verifica se é permitido alterar a vigência de uma área de concentração
	 * @param area
	 * @return
	 */
	public boolean isPermiteAlterarVigenciaArea(AreaConcentracaoPrograma area){
		if (getProgramaIesAtual() != null && getProgramaIesAtual().getPrograma().getSituacaoPrograma() != null && getProgramaIesAtual().getPrograma().getSituacaoPrograma().getTipoSituacao() != null 
			&&	getProgramaIesAtual().getPrograma().getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.DESATIVADO){
			return false;
		}
		if(area.getId() == 0 || CalendarUtil.isPosteriorDataAtual(area.getDataInclusao())){
			return true;
		}
		if(area.getId() > 0){
			Pair<Date, Date> periodoArea = new Pair<>(area.getDataInclusao(), area.getDataExclusao());
			return PeriodoUtil.isDataContidoPeriodoDescartandoHoras(new Date(), periodoArea);
		}
		return true;
	}
	
	/**
	 * Verifica se é permitido remover uma área de concentração
	 * @param area
	 * @return
	 */
	public boolean isPermiteRemoverArea(AreaConcentracaoPrograma area){
		if (getProgramaIesAtual().getPrograma() != null && getProgramaIesAtual().getPrograma().getSituacaoPrograma() != null  && 
				getProgramaIesAtual().getPrograma().getSituacaoPrograma().getTipoSituacao() != null &&	getProgramaIesAtual().getPrograma().getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.DESATIVADO){
			return false;
		}
		if(!isModuloCoordenadorProgramaOrProReitor()){
			return false;
		}
		if(area.getId() > 0){
			Pair<Date, Date> periodoArea = new Pair<>(area.getDataInclusao(), area.getDataExclusao());
			if(!PeriodoUtil.isDataContidoPeriodoDescartandoHoras(new Date(), periodoArea)){
				return false;
			}
		}
		return true;
	}
	
	/**
	 * Verifica se é permitido alterar a IES principal de uma rede
	 * @return
	 */
	public boolean isPermiteAlterarIesPrincipal(){
		if (getProgramaIesAtual() != null && getProgramaIesAtual().getPrograma() != null &&	getProgramaIesAtual().getPrograma().getSituacaoPrograma() != null
			&&	getProgramaIesAtual().getPrograma().getSituacaoPrograma().getTipoSituacao() != null &&	getProgramaIesAtual().getPrograma().getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.DESATIVADO){
			return false;
		}
		//Se é DAV então pode alterar os dados da IES
		if(isModuloGestaoPPG()){
			return true;
		}
		
		if(isModuloCoordenadorProgramaOrProReitor() && isProgramaRede(obj)){
			if(getProgramaIesAtual() != null && getProgramaIesAtual().getPrincipal()){
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Verifica se é permitido alterar o curso
	 * @return
	 */
	public boolean isPermiteAlterarCurso(long idTipoSituacao){
		if (getProgramaIesAtual().getPrograma().getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.DESATIVADO){
			return false;
		}
		
		if( idTipoSituacao == TipoSituacao.PROJETO ||  idTipoSituacao == TipoSituacao.PERDA_EFICACIA 
			|| idTipoSituacao == TipoSituacao.DESATIVADO || idTipoSituacao == TipoSituacao.EM_DESATIVACAO){
			return false;
		}
		
		//Se é DAV então pode alterar os dados do curso
		if(isModuloGestaoPPG()){
			return true;
		}
		
		if(isModuloCoordenadorProgramaOrProReitor() && getProgramaIesAtual() != null){
			ProgramaInstituicaoEnsino piesPrincipal = getDao(ProgramaInstituicaoEnsinoDao.class).findPrincipalProjetadoByPrograma(obj.getId());
			if(ValidatorUtil.isNotEmpty(piesPrincipal)){
				if(piesPrincipal.getInstituicaoEnsino().getId() == getProgramaIesAtual().getInstituicaoEnsino().getId()){
					return true;
				}
			}
		}
		
		return false;
	}
	
	/**
	 * Verifica se é permitido alterar uma Instituição de Ensino
	 * @param pIes
	 * @return
	 * @throws DAOException
	 */
	public boolean isPermiteAlterarInstituicaoEnsino(ProgramaInstituicaoEnsino pIes) throws DAOException {
		if (getProgramaIesAtual() != null && getProgramaIesAtual().getPrograma() !=null && getProgramaIesAtual().getPrograma().getSituacaoPrograma() != null 
			&& getProgramaIesAtual().getPrograma().getSituacaoPrograma().getTipoSituacao()!= null && getProgramaIesAtual().getPrograma().getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.DESATIVADO){
			return false;
		}
		
		//Se é DAV então pode alterar os dados da IES
		if(isModuloGestaoPPG()){
			return true;
		}
		
		if(getProgramaIesAtual() != null){
			if(getProgramaIesAtual().getId() == pIes.getId()){
				return true;
			}else if(getProgramaIesAtual().getPrincipal() != null && getProgramaIesAtual().getPrincipal()){
				return true;
			}
		}
		
		return false;
	}
	
	public boolean isPermiteAlterarInformacoesProgramaEmRede() {
		if (getProgramaIesAtual() != null && getProgramaIesAtual().getPrograma() != null && getProgramaIesAtual().getPrograma().getSituacaoPrograma() != null 
				&& getProgramaIesAtual().getPrograma().getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.DESATIVADO){
			return false;
		}
		
		if (isModuloGestaoPPG() )
			return true;
		
		if (ProgramaUtil.isProgramaEmAssociacao(obj) && getProgramaIesAtual() != null && !getProgramaIesAtual().getPrincipal() && !ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.PERMITE_COORD_LOCAL_ALTERAR_DADOS_CADASTRAIS))
			return false;
					
		return true;
	}

	/**
	 * Verifica se é permitido adicionar um novo curso ao programa
	 * @return
	 */
	public boolean isPermiteAdicionarNovoCurso() {
		if (getProgramaIesAtual() != null && getProgramaIesAtual().getPrograma() != null && getProgramaIesAtual().getPrograma().getSituacaoPrograma() != null 
				&& getProgramaIesAtual().getPrograma().getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.DESATIVADO){
			return false;
		}
		//Se não for a DAV, então não pode adicionar um novo curso
		if(!isModuloGestaoPPG()){
			return false;
		}
		
		if(ValidatorUtil.isNotEmpty(obj.getCursos())){
			
			if(obj.getModalidade().isProfissional()){
				return false;
			}
			
			if(obj.getModalidade().isAcademica() && obj.getCursos().size() >= 2){
				return false;
			}
			
		}
		
		return true;
	}
	
	/**
	 * Verifica se o programa é em rede
	 * @return
	 */
	public boolean isProgramaRede(Programa programa){
		return 	programa != null && 
				ValidatorUtil.isNotEmpty(programa.getProgramasInstituicaoEnsino()) && 
				programa.getProgramasInstituicaoEnsino().size() > 1;
	}
	
	/**
	 * Verifica se é permitido remover uma IES do Programa
	 * @return
	 */
	public boolean isPermiteRemoverProgramaInstituicaoEnsino(){
		if (getProgramaIesAtual() != null && getProgramaIesAtual().getPrograma() !=  null &&  
				getProgramaIesAtual().getPrograma().getSituacaoPrograma() != null && getProgramaIesAtual().getPrograma().getSituacaoPrograma().getTipoSituacao() != null && getProgramaIesAtual().getPrograma().getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.DESATIVADO){
			return false;
		}
		//Se não for a DAV, então não pode remover uma IES
		if(!isModuloGestaoPPG()){
			return false;
		}
		
		return isProgramaRede(obj); 
	}
	
	/**
	 * Informa se deve ser mostrado ou não a coluna de IES principal
	 * @return
	 */
	public boolean isShowColunaInstituicaoEnsinoPrincipal(){
		
		//Se for DAV, então sempre mostra
		if(isModuloGestaoPPG()){
			return true;
		}
		
		return isProgramaRede(obj);
	}
	
	public boolean isExibeProgramaFormacao(){
		if(isModuloGestaoPPG())
			return ValidatorUtil.isNotEmpty(obj) 
					&& (ValidatorUtil.isNotEmpty(obj.getModalidade()) && obj.getModalidade().isProfissional()) 
					&& ProgramaUtil.isProgramaEmAssociacao(obj); 
		
		return false;
	}
	
	public boolean isHabilitaCampoNomeIngles() {
		return obj.getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.DESATIVADO;
	}
	
	/**
	 * Retorna um texto explicativo sobre o preenchimento do fim da área de concentração
	 * @return
	 */
	public String getTextoExplicativoDataFimAreaConcentracao(){
		return 	"Todas as linhas de pesquisa, projetos de pesquisa, teses/dissertações e produções associadas " +
				"a esta área de concentração terão o campo área de concentração desvinculado, após a data de fim fornecida. " +
				"Como este campo é obrigatório é importante vincular em TODOS eles uma nova área de concentração.";
	}

	public Map<Integer, String> getMapAbas() {
		return mapAbas;
	}

	public void setMapAbas(Map<Integer, String> mapAbas) {
		this.mapAbas = mapAbas;
	}

	public AreaConcentracaoPrograma getAreaConcentracao() {
		return areaConcentracao;
	}

	public void setAreaConcentracao(AreaConcentracaoPrograma areaConcentracao) {
		this.areaConcentracao = areaConcentracao;
	}

	public ProgramaTipoRegimeLetivo getProgramaTipoRegimeLetivo() {
		return programaTipoRegimeLetivo;
	}

	public void setProgramaTipoRegimeLetivo(ProgramaTipoRegimeLetivo programaTipoRegimeLetivo) {
		this.programaTipoRegimeLetivo = programaTipoRegimeLetivo;
	}

	public boolean isPermiteAlterarDadosProgramaEmRede() {
		return permiteAlterarDadosProgramaEmRede;
	}

	public void setPermiteAlterarDadosProgramaEmRede(boolean permiteAlterarDadosProgramaEmRede) {
		this.permiteAlterarDadosProgramaEmRede = permiteAlterarDadosProgramaEmRede;
	}
	
	public boolean isPerfilDAV() {
		return getUsuarioLogado().isUsuarioDav();
	}
	
	public boolean isProReitor() {
		return getUsuarioLogado().proReitor();
	}
	
}
