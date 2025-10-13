package br.gov.capes.sucupirabase.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.comum.ppg_coleta.adapter.dao.IFilaProcessamentoDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.ICoordenadorProgramaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProgramaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProgramaInstituicaoEnsinoDao;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupirabase.helper.ProReitorUtil;

/**
 * Managed Bean responsável por realizar toda a centralização da consulta da 
 * IES e do Programa dentro do Coleta Online
 * 
 * @author Mário Melo, Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PortalColetaOnlineMBean extends SucupiraMBean<ProgramaInstituicaoEnsinoAdapter>{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Inject
	private IFilaProcessamentoDao filaProcessamentoDao;
	
	@Inject
	private IProgramaInstituicaoEnsinoDao programaIesDao;
	
	@Inject
	private IProgramaDao programaDao;
	
	@Inject
	private ICoordenadorProgramaDao coordenadorProgramaDao;
	
	/** Representa a Intituição de Ensino */
	private ProgramaInstituicaoEnsinoAdapter programaIes;
	
	/** Representa uma lista de programa de pós-graduação */
	private List<ProgramaAdapter> programas;
	
	/** Indica a permição da coleta */
	private boolean permiteColeta;
	
	/** Indica se a ies selecionada é a principal */
	private Boolean iesPrincipal;

	private Boolean existeProgramaRecomendado = true;
	
	private boolean isProgramaAtivo = true;
	/**
	 * Construtor padrão
	 */

	public static final long PROGRAMA_DESATIVADO = 3;
	
	public PortalColetaOnlineMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		programaIes = FacadeFabricaDominio.getFabricaGestao().newProgramaInstituicaoEnsino();
		programaIes.setInstituicaoEnsino( new InstituicaoEnsino());
		programaIes.setPrograma(FacadeFabricaDominio.getFabricaGestao().newPrograma());
		iesPrincipal = programaIes.getPrincipal();
		obj = FacadeFabricaDominio.getFabricaGestao().newProgramaInstituicaoEnsino();
		programas = new ArrayList<ProgramaAdapter>();
	}
	
	/**
	 * Responsável por selecionar um programa no qual o coordenador é responsável
	 * 
	 * @throws DAOException
	 */
	public void selecionaProgramaCoordenador(ValueChangeEvent e) throws DAOException{
		long idProgramaIes = (Long)e.getNewValue();
		
		programaIes = programaIesDao.findByPrimaryKey(idProgramaIes);
		programaIes.getPrograma().setCoordenadorPrograma(getUsuarioLogado().getCoordenador());
		iesPrincipal = programaIes.getPrincipal();
		validatePermissaoColeta();
		
		List<ProgramaInstituicaoEnsinoAdapter> programasInsts = getUsuarioLogado().getProgramasIes();
		
		/** Setando os dados do novo coordenador */
		getUsuarioLogado().setCoordenador(coordenadorProgramaDao.findCoordenadorVigenteByProgramaIes(programaIes.getPrograma().getId(), programaIes.getInstituicaoEnsino().getId()));
		
		getUsuarioLogado().getCoordenador().setProgramasIes(programasInsts);
		getUsuarioLogado().getCoordenador().setProgramaIes(programaIes);
		getUsuarioLogado().getCoordenador().setPrograma(programaIes.getPrograma());
		
		setDadosInUsuarioLogado();
		addMensagemInformacao("Os dados do programa " + programaIes.getPrograma().getNome() + " (" + programaIes.getPrograma().getCodigo() + ") foram carregados com sucesso.");
		
		getGenericDao().detach(programaIes);
		
	}
	
	/**
	 * Responsável por recuperar todos os {@link ProgramaInstituicaoEnsinoAdapter} que o usuário coordena
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getProgramas() throws Exception{
		List<ProgramaInstituicaoEnsinoAdapter> lista = new ArrayList<ProgramaInstituicaoEnsinoAdapter>();
		if(getUsuarioLogado().coordenador())
			lista = getUsuarioLogado().getCoordenador().getProgramasIes();
		else
			lista = getUsuarioLogado().getSecretario().getProgramasIes();
		
		return toSelectItens(SucupiraUtil.getPropertyValueFromList(lista, "programa"), "id", "descricao");
	}
	
	/**
	 * Responsável por recuperar todos os programas que o usuário coordena
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getProgramasCoordenador() throws Exception{
		getDadosAcesso().setCoordenadorPrograma(true);
		getDadosAcesso().setSecretarioPpg(true);
		
		List<SelectItem> retorno = null;
		if(ValidatorUtil.isNotEmpty(getUsuarioLogado().getSecretario())) {
			retorno = toSelectItens(getUsuarioLogado().getSecretario().getProgramasIes(), "id", "descricao");
		}else {
			retorno = toSelectItens(getUsuarioLogado().getCoordenador().getProgramasIes(), "id", "descricao");
		}
		
		 TipoPapelPessoa dsTipoPapel = programaIesDao.findProgramaRelPessoa(programaIes.getPrograma().getId(),getUsuarioLogado().getNome());
			
			if(dsTipoPapel.getDescricao().equals("Coordenador de Programa")) {
				getDadosAcesso().setCoordenadorPrograma(true);
				getDadosAcesso().setSecretarioPpg(false);
			}else if (dsTipoPapel.getDescricao().equals("Secretário de PPG")){
				getDadosAcesso().setSecretarioPpg(true);
				getDadosAcesso().setCoordenadorPrograma(false);
			}
		
		 
		return retorno;
		
	}
	
	
	/**
	 * Responsável por selecionar a instituição em que o pró-reitor é responsável
	 * 
	 * @throws DAOException
	 */
	public void selecionaIesProReitor(ValueChangeEvent e) throws DAOException{
		if(e.getNewValue() == null) {
			addMensagemErroAjax("Erro ao carregar os dados da Instituição de Ensino", "comboSelecionaIes");
			return;
		}
		
		long idIes = (Long)e.getNewValue();
		
		programaIes.setInstituicaoEnsino(getGenericDao().findByPrimaryKey(InstituicaoEnsino.class, idIes));
		programaIes.setPrograma(FacadeFabricaDominio.getFabricaGestao().newPrograma());
		
		getUsuarioLogado().getProReitor().setProgramaIes(programaIes);
		
		getUsuarioLogado().getProReitor().setId(FacadeFabricaDao.getFabricaGestao().getProReitorDao().findIdRelacionamentoByPessoa(getUsuarioLogado().getProReitor().getPessoa().getId(),idIes));
		
		getGenericDao().detach(programaIes.getInstituicaoEnsino());
		
		setDadosProReitorInUsuarioLogado();
		
		programas = FacadeFabricaDao.getFabricaGestao().getProgramaDao().findByInstituicaoEnsino(programaIes.getInstituicaoEnsino().getId());
	}
	
	/**
	 * Responsável por selecionar um programa da instituição em que o pró-reitor é responsável
	 * 
	 * @throws DAOException
	 */
	public void selecionaProgramaProReitor(ValueChangeEvent e) throws DAOException{
		
		Long idPrograma = (Long)e.getNewValue();
		if(idPrograma == null) {
			idPrograma = new Long(0);
			setIsProgramaAtivo(true);
			
		}
		
		programaIes.getPrograma().setId(idPrograma);
		
		if(!ValidatorUtil.isEmpty(programaIes.getPrograma())){
			programaIes = programaIesDao.findAtivoByProgramaInstituicaoEnsino(programaIes.getInstituicaoEnsino().getId(), programaIes.getPrograma().getId());
			
			getUsuarioLogado().setPrograma(programaIes.getPrograma());
			iesPrincipal = programaIes.getPrincipal();
			if(programaIes.getPrograma().getSituacaoPrograma().getTipoSituacao().getId() == PROGRAMA_DESATIVADO) {
				setIsProgramaAtivo(false);
					}else {
						setIsProgramaAtivo(true);
					}
	
	
			addMensagemInformacao("Os dados do programa " + programaIes.getPrograma().getDescricao() + " foram carregados com sucesso.");
		}
		validatePermissaoColeta();
		
		getGenericDao().detach(programaIes);
	}
	
	/**
	 * Responsável por recuperar todas as instituições do pró-reitor
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getInstituicoesProReitor() throws Exception{

		ProReitorUtil proReitorUtil = BeanUtil.getBean(ProReitorUtil.class);
		List<InstituicaoEnsino> listIes = proReitorUtil.orderIesByMatriz(getUsuarioLogado().getProReitor().getInstituicoes());
		return toSelectItens(listIes, "id", "nomeSigla");
	}

	/**
	 * Responsável por recuperar os programas associados a instituição de ensino selecionada
	 * 
	 * @return
	 * @throws Exception
	 */

	public List<SelectItem> getProgramasProReitor() throws Exception {
		List<SelectItem> lista = new ArrayList<SelectItem>();

		if (ValidatorUtil.isEmpty(programas)) {
			existeProgramaRecomendado = false;
			lista.add(new SelectItem(0, "-- NÃO EXISTE NENHUM PROGRAMA PARA A INSTITUIÇÂO --"));
		} else {
			existeProgramaRecomendado = true;
			lista.add(new SelectItem(0, "-- SELECIONE --"));
			lista.addAll(toSelectItensReitor(programas, "id", "descricao"));
		}
		return lista;
	}

	public Boolean getVerificaProgramasProReitor() throws Exception {

		if (ValidatorUtil.isEmpty(programas)) {
			existeProgramaRecomendado = false;

		} else {
			existeProgramaRecomendado = true;

		}

		return existeProgramaRecomendado;
	}

	/**
	 * Verifica se tem permissão pra alterar os dados do módulo do coleta
	 * 
	 * @throws DAOException
	 */
	public void validatePermissaoColeta() throws DAOException{
		if(programaIes == null || ValidatorUtil.isEmpty(programaIes.getPrograma()))
			permiteColeta = false;
		else{
			permiteColeta = !programaIes.getPrograma().getSituacaoPrograma().getTipoSituacao().isEmProjeto() 
					&& !programaIes.getPrograma().getSituacaoPrograma().getTipoSituacao().isPerdaEficacia();
			
			if(permiteColeta)
				permiteColeta = FacadeFabricaDao.getFabricaColeta().getFilaProcessamentoDao().isPermiteColeta(programaIes.getPrograma().getId());
		}
	}
	
	/**
	 * Verifica se é possível entrar na manutenção de docentes
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws DAOException
	 */
	public boolean isPermiteManutencaoDocente() throws ConfiguracaoAmbienteException, DAOException{
		if(programaIes == null || ValidatorUtil.isEmpty(programaIes.getPrograma()))
			return false;
		
		if(!filaProcessamentoDao.isPermiteColeta(programaIes.getPrograma().getId()))
			return false;
		
		if(!programaIes.getPrograma().getSituacaoPrograma().getTipoSituacao().isEmProjeto())
			return true;
		
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR))
			return true;
			
		return 	false;
	}


	public Boolean getPermiteCadastroRegimentoInterno() {
		if(programaIes == null || ValidatorUtil.isEmpty(programaIes.getPrograma()) || !programaIes.getPrincipal() )
			return false;
		else
			return true;
	}
	
	/**
	 * Responsável por selecionar uma Instituição de Ensino
	 * 
	 * @throws Exception
	 */
	public void selecionarIes() throws Exception{
		
		boolean erro = false;
		
		if(programaIes.getInstituicaoEnsino().getId() == 0){
			addMensagemErro("Deve ser informado uma Instituição de Ensino para realizar a mudança.");
			erro = true;
		}
		
		if(!erro){
			programaIes = programaIesDao.findAtivoByProgramaInstituicaoEnsino(programaIes.getInstituicaoEnsino().getId(),getUsuarioLogado().getPrograma().getId());
		}
		
		getGenericDao().detach(obj);
	}
	
	/**
	 * Responsável por setar o programaIes do coordenador no usuário logado
	 * @throws DAOException 
	 */
	public void setDadosInUsuarioLogado() throws DAOException{

		if(ValidatorUtil.isNotEmpty(getUsuarioLogado().getProgramaIes())){
			ProgramaInstituicaoEnsinoAdapter pies = programaIesDao.findByPrimaryKey(getUsuarioLogado().getProgramaIes().getId());
			pies.getPrograma().setRede(programaDao.isProgramaEmAssociacao(pies.getPrograma().getId()));
			getUsuarioLogado().setPrograma(pies.getPrograma());
			getUsuarioLogado().setIes(pies.getInstituicaoEnsino());
			if(getUsuarioLogado().coordenador())
				getUsuarioLogado().getCoordenador().setProgramaIes(pies);
			else 
				getUsuarioLogado().getSecretario().setProgramaIes(pies);
			
			iesPrincipal = pies.getPrincipal();
		}
		
		programaIes = getUsuarioLogado().getProgramaIes();
		iesPrincipal = programaIes.getPrincipal();
	}
	
	/**
	 * Indica se o usuário é coordenador de mais de um programa
	 * 
	 * @return
	 */
	public boolean isCoordenadorVariosProgramas(){
		return  getDadosAcesso()!=null && (getDadosAcesso().isCoordenadorPrograma() || getDadosAcesso().isSecretarioPpg()) &&
				!ValidatorUtil.isEmpty(getUsuarioLogado()) && 
				(!ValidatorUtil.isEmpty(getUsuarioLogado().getCoordenador()) || (!ValidatorUtil.isEmpty(getUsuarioLogado().getSecretario()))) &&			
				!ValidatorUtil.isEmpty(getUsuarioLogado().getProgramasIes()) &&			
				getUsuarioLogado().getProgramasIes().size() > 1;
	}
	
	
	/**
	 * Responsável por setar o programaIes do pró-reitor no usuário logado
	 * 
	 * @throws DAOException 
	 */
	public void setDadosProReitorInUsuarioLogado() throws DAOException{
		programaIes = getUsuarioLogado().getProReitor().getProgramaIes();
		
		if (programaIes.getPrograma() != null && programaIes.getPrograma().getId() > 0)
			programaIes = programaIesDao.findAtivoByProgramaInstituicaoEnsino(programaIes.getInstituicaoEnsino().getId(), programaIes.getPrograma().getId());
		
		programaIes.getPrograma().setRede(programaDao.isProgramaEmAssociacao(programaIes.getPrograma().getId()));
		
		getUsuarioLogado().setIes(programaIes.getInstituicaoEnsino());
		
		getUsuarioLogado().setPrograma(programaIes.getPrograma());
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR)) {
		programas = FacadeFabricaDao.getFabricaGestao().getProgramaDao().findByInstituicaoEnsinoDesativados(programaIes.getInstituicaoEnsino().getId());
		}else {
		programas = FacadeFabricaDao.getFabricaGestao().getProgramaDao().findByInstituicaoEnsino(programaIes.getInstituicaoEnsino().getId());
		}
	}
	
	/**
	 * Indica se o usuário é pró-reitor de mais de uma instituição de ensino
	 * 
	 * @return
	 */
	public boolean isProReitorVariasIes(){
		return getDadosAcesso().isProReitor() &&
			!ValidatorUtil.isEmpty(getUsuarioLogado().getProReitor().getInstituicoes()) &&
			getUsuarioLogado().getProReitor().getInstituicoes().size() > 1;
	}
	
	/**
	 * Indica se é possível selecionar os casos de uso do coleta
	 * 
	 * @return
	 */
	public boolean isPermiteSelecionarIcones(){
		if(isModuloCoordenadorPrograma())
			return !ValidatorUtil.isEmpty(programaIes) && permiteColeta;
		else if(isModuloProReitor())
			return !ValidatorUtil.isEmpty(programaIes.getPrograma()) && permiteColeta;
		else
			return false;
	}
	
	/**
	 * Recuperar as Instituições de Ensino
	 * 
	 * @param idPrograma
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public List<SelectItem> getInstituicoes(Long idPrograma) throws ConfiguracaoAmbienteException, Exception{
		List<SelectItem> instituicoes;
		
		if(idPrograma != null && idPrograma != 0){
			instituicoes = toSelectItens(FacadeFabricaDao.getFabricaGestao().getProgramaInstituicaoEnsinoDao().findProjetadoByPrograma(idPrograma,null, false), "id", "sgInstituicaoEnsino");
		}else{
			instituicoes = toSelectItens(new ArrayList<InstituicaoEnsino>(), "id", "sgInstituicaoEnsino");
		}
		
		return instituicoes;
	}

	public boolean isProgramaRede(){
		if(getUsuarioLogado() != null && getUsuarioLogado().getPrograma() != null){
			return getUsuarioLogado().getPrograma().isRede();
		}
		return false;
	}
	
	public ProgramaInstituicaoEnsinoAdapter getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(ProgramaInstituicaoEnsinoAdapter programaIes) {
		this.programaIes = programaIes;
	}
	
	public boolean isPermiteColeta() {
		return permiteColeta;
	}

	public void setPermiteColeta(boolean permiteColeta) {
		this.permiteColeta = permiteColeta;
	}
	
	/**
	 * Retorna as mensagens de acesso ao Coleta
	 * 
	 * @return
	 */
	public String getMensagemAcessoColeta(){
		if(isEmpty(programaIes) || isEmpty(programaIes.getPrograma()))
			return "É necessário selecionar um Programa de Pós-Graduação";
		
		if(isEmpty(programaIes.getPrograma().getSituacaoPrograma()) || isEmpty(programaIes.getPrograma().getSituacaoPrograma().getTipoSituacao()))
			return "Não foi possível encontrar uma situação válida para o programa.";
		
		if(programaIes.getPrograma().getSituacaoPrograma().getTipoSituacao().isEmProjeto())
			return "Não é possível acessar os dados do programa, pois o programa está com situação \"em projeto\".";
		
		if(programaIes.getPrograma().getSituacaoPrograma().getTipoSituacao().isPerdaEficacia())
			return "Não é possível acessar os dados do programa, pois o programa está com situação \"perda de eficácia\".";
		
		if(!filaProcessamentoDao.isPermiteColeta(programaIes.getPrograma().getId()))
			return "Não é possível inserir novas informações nesse momento. Aguarde o processamento dos dados enviados para a Pró-Reitoria.";
		
		return "Não é possível inserir novas informações nesse momento. Aguarde o processamento dos dados enviados para a Pró-Reitoria.";
	}

	public Boolean getIesPrincipal() {
		return iesPrincipal;
	}

	public void setIesPrincipal(Boolean iesPrincipal) {
		this.iesPrincipal = iesPrincipal;
	}
	
	public boolean isPossuiMinterDinterForaDeSede() {
		if (ValidatorUtil.isNotEmpty(programaIes)) {
			return FacadeFabricaDao.getFabricaGestao().getProgramaMinterDinterDao().existeByProgramaIes(programaIes.getId());
		}
		
		return false;
			
	}
	
	public boolean isHabilitarPCI() {
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.HABILITAR_PCI).equals("true");
	}
	
	public boolean isHabilitarMinterDinter() {
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.HABILITAR_MINTER_DINTER).equals("true");
	}

	public Boolean getExisteProgramaRecomendado() {
		return existeProgramaRecomendado;
	}

	public void setExisteProgramaRecomendado(Boolean existeProgramaRecomendado) {
		this.existeProgramaRecomendado = existeProgramaRecomendado;
	}
	
	private void setIsProgramaAtivo(boolean isAtivo) {
		isProgramaAtivo = isAtivo;
	}
		
	public boolean isProgramaAtivo() {
		return isProgramaAtivo;
	}
	
	/**  --------------------  DESABILITAR MÓDULOS PORTAL ------------------------ */
	/**  --------------------  MÓDULOS PROGRAMA ------------------------ */
	public boolean isDesabilitarModuloDadosCadastrais() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_MODULO_DADOS_CADASTRAIS);
	}
	
	public boolean isDesabilitarModuloProposta() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_MODULO_PROPOSTA);
	}
	
	public boolean isDesabilitarModuloFinanciadores() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_MODULO_FINANCIADORES);
	}
	
	public boolean isDesabilitarModuloLinhasPesquisa() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_MODULO_LINHAS_PESQUISA);
	}
	
	public boolean isDesabilitarModuloProjetosPesquisa() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_MODULO_PROJETOS_PESQUISA);
	}
	
	public boolean isDesabilitarModuloDisciplinas() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_MODULO_DISCIPLINAS);
	}
	
	public boolean isDesabilitarModuloTurmas() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_MODULO_TURMAS);
	}
	
	public boolean isDesabilitarModuloPci() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_MODULO_PROJETOS_PCI);
	}
	
	/**  --------------------  MÓDULOS PESSOAS ------------------------ */
	public boolean isDesabilitarModuloDocentes() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_MODULO_DOCENTES);
	}
	
	public boolean isDesabilitarModuloDiscentes() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_MODULO_DISCENTES);
	}
	
	public boolean isDesabilitarModuloParticipantes() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_MODULO_PARTICIPANTES);
	}
	
	public boolean isDesabilitarModuloPosDoc() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_MODULO_POS_DOC);
	}
	
	public boolean isDesabilitarModuloEgressos() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_MODULO_EGRESSOS);
	}
	
	public boolean isDesabilitarModuloApoioPreenchimento() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_MODULO_APOIO_PREENCHIMENTO);
	}
	
	/**  --------------------  MÓDULOS Produções acadêmicas ------------------------ */
	public boolean isDesabilitarModuloTrabalhosConclusao() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_MODULO_TRABALHOS_CONCLUSAO);
	}
	
	public boolean isDesabilitarModuloProducaoIntelectual() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_MODULO_PRODUCAO_INTELECTUAL);
	}
	
	/**  --------------------  MENU BARRA AZUL ------------------------ */
	public boolean isDesabilitarLinkColetaOnline() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_LINK_COLETA_ONLINE);
	}
	
	public boolean isDesabilitarLinkImportacoes() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_LINK_IMPORTACOES);
	}
	
	public boolean isDesabilitarSolCadastroVeiculos() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_LINK_IMPORTACOES);
	}
	
	public boolean isDesabilitarSolCadastroFinanciadores() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_LINK_IMPORTACOES);
	}
	
	public boolean isDesabilitarSolCadastroPpgFomentoExterno() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_LINK_IMPORTACOES);
	}
}