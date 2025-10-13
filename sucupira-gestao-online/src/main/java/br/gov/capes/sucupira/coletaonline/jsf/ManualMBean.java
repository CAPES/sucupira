package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.ManualDao;
import br.gov.capes.sucupira.coletaonline.dao.VisualizacaoManualDao;
import br.gov.capes.sucupira.coletaonline.dominio.Manual;
import br.gov.capes.sucupira.coletaonline.dominio.TipoManual;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorManual;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

/**
 * Responsável por atualizar os manuais
 * 
 * @author Rafael Amorim
 *
 */

@Named
@SessionScoped
public class ManualMBean extends SucupiraMBean<Manual>{
	
	public static final String TRANSACAO = "coletaOnLine_manuais_gerenciar";
	public static final String TRANSACAO_GERENCIAR = "gestaoPlanejamento.calendarioEvento.gerenciar";
	public static final String TRANSACAO_CONSULTA = "coletaOnLine_manuais_consulta";

	public static final String FORM = "/coleta_online/manual/formManuais";
	public static final String LISTA = "/coleta_online/manual/listaManuais";
	
	@EJB
	private ProcessadorManual processadorManual;
	
	@Inject
	private ArquivoMBean arquivoMBean;
	
	private Manual novoManual;
	
	private List<Manual> listaManual;
	private Manual manualColeta;
	private Manual manualPCN;
	private Manual tutorialColeta;
	
	private UploadedFile anexo;
	
	private boolean operacaoCadastrar;
	
	private boolean checkPublico, checkCoordernadorPPG, checkIes, checkCoordenadorArea, checkAdjunto;
	private boolean checkPalavraChave, checkNrManual, checkTipoManual, checkAnoManual, checkDescricao;
	private String descricao, descricaoConsulta, palavrasChave, palavrasChaveConsulta;
	private Integer nrManual, nrManualConsulta, anoConsulta;
	private long tpManual, tipoManualConsulta;
	private int ano;
	private boolean disabledTipo;
	private boolean isVisualizacaoBoletins, isVisualizacaoOficios;

	/**
	 * Responsável por inicializa os objetos 
	 */
	@PostConstruct
	public void reset(){
		listaManual = new ArrayList<>();
		novoManual = new Manual();
		novoManual.setArquivo(null);
		novoManual.setTipoManual(new TipoManual());
		anexo = null;
		
		checkPublico = checkCoordernadorPPG = checkIes = checkCoordenadorArea = checkAdjunto = false;
		operacaoCadastrar = checkPalavraChave = checkNrManual = checkTipoManual = checkAnoManual = checkDescricao = false;
		palavrasChave = descricao = "";
		isVisualizacaoBoletins = isVisualizacaoOficios = false;
		tpManual = 0;
		nrManual = null;
		ano = CalendarUtil.getAnoAtual();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTA);
	}
	
	/**
	 * Método responsável pela listagem dos Manuais
	 * @return 
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String listarManuais() throws DAOException{
		checkTransacao(TRANSACAO, TRANSACAO_CONSULTA);
		
		if(getAcessoGestorDAV()) {
			carregarDadosListagem();
		}else{
			checkTipoManual = disabledTipo = true;
			tpManual = TipoManual.BOLETIM;
			isVisualizacaoBoletins = true;
			isVisualizacaoOficios = false;
			
			carregarDadosListagem();
			
			marcarDocumentosVisualizados();
		}		
		if (listaManual.isEmpty())
            addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTA);
	}

	private void marcarDocumentosVisualizados() {
		for(Manual m : listaManual) {
			if(isArquivoVisualizado(m.getIdArquivo()))
				m.setVisualizado(true);
			else
				m.setVisualizado(false);
		}
	}
	
	public String listarOficios() throws DAOException{
		
		checkTipoManual = disabledTipo = true;
		tpManual = TipoManual.OFICIO;
		isVisualizacaoOficios = true;
		isVisualizacaoBoletins = false;
		
		carregarDadosListagem();
		
		marcarDocumentosVisualizados();
		
		if (listaManual.isEmpty())
	        addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTA);
	}

	private void inserirArquivosManuais() {
		for (Manual manual : listaManual) {
			if(manual.getNrManual() == 0)
				manual.setNrManual(null);
			try {
				manual.setArquivo(arquivoMBean.getArquivo(manual.getIdArquivo()));
			} catch (ServicoDocumentosException e) {
				addMensagemErro("Houve um erro ao tentar recuperar o arquivo.");
			}
		}
	}
	
	
	/**
	 * Método responsável pela listagem dos Manuais na vista pelo portal público
	 * 
	 * @return
	 * */
	public List<Manual> getListarManualPublicado(){
		return getDao(ManualDao.class).findManualPublicado();	
	}
	
	/**
	 * Método responsável pela a inicialização do cadastro de Manual na PCN
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO);
		reset();
		operacaoCadastrar = true;
		novoManual.setAnoManual(ano);
		novoManual.setNrManual(null);
		
		return FORM;
	}
	
	/**
	 * Método responsável pela inicialização da alteração do manual
	 * 
	 * @Param
	 * @return
	 * @throws ServicoDocumentosException 
	 */
	public String preAlterar(Long idManual) throws ServicoDocumentosException{
		checkTransacao(TRANSACAO);
		
		getGenericDao().checkExitencia(Manual.class, idManual);
		novoManual = getGenericDao().findByPrimaryKey(Manual.class, idManual);
		novoManual.setArquivo(arquivoMBean.getArquivo(novoManual.getIdArquivo()));
		
		if(ValidatorUtil.isEmpty(novoManual.getAnoManual()))
			novoManual.setAnoManual(ano);
				
		return redirect(FORM);
	}
	
	/**
	 * Método responsável pelo anexo de arquivos
	 * 
	 * @throws Exception
	 */
	public void anexarArquivo() throws Exception {
		if(validateAnexarArquivo()) 
			novoManual.setArquivo(new Arquivo(anexo));
		return;
	}
	
	public boolean validateAnexarArquivo() throws NegocioException, IOException{
		ListaMensagens erros = new ListaMensagens();
		
		if(anexo == null) {
			addMensagemErro("O arquivo não foi anexado.");
			return false;
		}
		
		if(anexo.getSize() > Manual.TAMANHO_MAXIMO_ARQUIVO_BYTE)
			erros.addErro("Não é possível anexar um arquivo cujo tamanho seja superior a 400MB.");
		
		Arquivo a = new Arquivo(anexo);
		if(!Manual.EXTENSOES_COMPATIVEIS.contains(a.getExtensao()))
			erros.addErro("Extensão de arquivo incompativel.");
		
		if(!erros.isEmpty()) {
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Responsável por remover um arquivo anexado.
	 */
	public void removerAnexo(){
		novoManual.setArquivo(null);
		novoManual.setIdArquivo(0);
	}
	
	/**
	 * Método responsável por remover o manual selecionado
	 * 
	 * @return
	 * @throws DAOEXception
	 */
	public String removerManual(Long idManual) throws DAOException{
		checkTransacao(TRANSACAO);
		
		getGenericDao().checkExitencia(Manual.class, idManual);
		Manual manual = getGenericDao().findByPrimaryKey(Manual.class, idManual);
		
		processadorManual.removerManual(manual);
		addMensagemInformacao("Manual removido com sucesso.");
		
		return redirect(LISTA);
	}
	
	public void abrirManualNaoVisualizado(long id, Manual m) throws Exception{
		if (ValidatorUtil.isNotEmpty(id) && id > 0) {
			if((getAcessoCoordPpg() || getAcessoCoordArea() || getAcessoPortalIes()) || getAcessoCoordAdjunto()
					&& (isVisualizacaoBoletins || isVisualizacaoOficios) ){
				
				long idPessoa = getUsuarioLogado().getPessoaFisica().getId();
				boolean isArquivoVisualizado = getDao(VisualizacaoManualDao.class).isArquivoVisualizado(idPessoa, id);
				
				if(isArquivoVisualizado)
					arquivoMBean.recuperaArquivo(id);
				else {
					 processadorManual.inserirVisualizacaoArquivo(idPessoa, id);
					 arquivoMBean.recuperaArquivo(id);
					 m.setVisualizado(true);
				}
			}
		} else
			addMensagemErro("Houve um erro ao tentar recuperar o arquivo.");
	}
	
	public void abrirManualPorId(long id) throws Exception{
		if (ValidatorUtil.isNotEmpty(id) && id > 0) {
				arquivoMBean.recuperaArquivo(id);
		} else
			addMensagemErro("Houve um erro ao tentar recuperar o arquivo.");
	}
	/**
	 * Método responsável pela validação dos campos de cadastro
	 * 
	 * @return
	 * @throws NegocioException 
	 * @throws IOException 
	 */
	public boolean validateCadastrar() throws NegocioException, IOException{
		ListaMensagens erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(novoManual.getDescricao(), "Descrição do Manual", erros);		
		ValidatorUtil.validateRequired(novoManual.getTipoManual().getId(), "Tipo Manual", erros);
		ValidatorUtil.validateRequired(novoManual.getArquivo(), "Arquivo", erros);
		ValidatorUtil.validateRequired(novoManual.getAnoManual(), "Ano", erros);
		ValidatorUtil.validateRequired(novoManual.getPalavrasChave(), "Palavra-chave", erros);
		ValidatorUtil.validateMaxCaracteres(novoManual.getPalavrasChave(), 500, "Palavra-chave", erros);
		
		if(!novoManual.isPortalPublico() && !novoManual.isPortalCoordPpg() && !novoManual.isPortalIes() && !novoManual.isPortalCoordArea() && !novoManual.isPortalCoordAdjunto())
			erros.addErro("Comunicado a ser publicado nos portais: Campo de preenchimento obrigatório.");
		
		if(novoManual.isPortalPublico() && !novoManual.isModuloApcn() && !novoManual.isModuloQualis()
				&& !novoManual.isModuloAvaliacao() && !novoManual.isModuloAvaliacaoQuadrienal()
					&& !novoManual.isModuloColeta() && !novoManual.isModuloCursosAvaliados()
						&& !novoManual.isModuloDadosEstatisticas() && !novoManual.isModuloPci())
			erros.addErro("Comunicado a ser publicado nos módulos: Campo de preenchimento obrigatório.");
		
		if (!erros.isEmpty()) {
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	public void abrirManualPorId() throws Exception{
		if (ValidatorUtil.isNotEmpty(novoManual) && novoManual.getIdArquivo() > 0)
				arquivoMBean.recuperaArquivo(novoManual.getIdArquivo());
		else
			addMensagemErro("Houve um erro ao tentar recuperar o arquivo.");
	}
	
	/**
	 * Método responsável pela visualização dos dados de Manual no coleta
	 * 
	 * @throws Exception
	 */
	public void abrirManualColeta() throws Exception{
		manualColeta = getDao(ManualDao.class).findUltimoManualByTipoManual(TipoManual.MANUAL_COLETA);
		if (ValidatorUtil.isNotEmpty(manualColeta) && manualColeta.getIdArquivo() > 0)
				arquivoMBean.recuperaArquivo(manualColeta.getIdArquivo());
		else
			addMensagemErro("O Manual do Coleta não está disponível, pois está sendo atualizado.");
	}
	
	/**
	 * Método responsável pela visualização do dados de Manual na PCN
	 * 
	 * @throws Exception
	 */
	public void abrirManualPCN() throws Exception{
		manualPCN = getDao(ManualDao.class).findUltimoManualByTipoManual(TipoManual.MANUAL_APCN);
		if (ValidatorUtil.isNotEmpty(manualPCN) && manualPCN.getIdArquivo() > 0)
				arquivoMBean.recuperaArquivo(manualPCN.getIdArquivo());
		else
			addMensagemErro("O Manual da Proposta de Cursos Novos não está disponível, pois está sendo atualizado.");
	}
	
	public void abrirTutorialColeta() throws Exception{
		tutorialColeta = getDao(ManualDao.class).findUltimoManualByTipoManual(TipoManual.TUTORIAL);
		if (ValidatorUtil.isNotEmpty(tutorialColeta) && tutorialColeta.getIdArquivo() > 0)
				arquivoMBean.recuperaArquivo(tutorialColeta.getIdArquivo());
		else
			addMensagemErro("O Tutorial (Treinamento do Coleta) não está disponível, pois está sendo atualizado.");
	}
	
	/**
	 * Método responsável por atualizar os dados do Manual
	 * 
	 * @return
	 * @throws Exception
	 */
	public String cadastrar() throws Exception{
		checkTransacao(TRANSACAO);
		
		if(!validateCadastrar())
			return null;		
		
		if (operacaoCadastrar)
			novoManual.setDhCadastro(new Date());
		
		if(novoManual.getNrManual() == 0)
			novoManual.setNrManual(null);
		
		if(!novoManual.isPortalPublico()) {
			setModulosPortaisToFalse();
		}
		
		processadorManual.cadastrar(novoManual);
		
		if (operacaoCadastrar)
			addMensagemInformacao("Documento cadastrado com sucesso.");
		else
			addMensagemInformacao("Documento atualizado com sucesso.");
		
		novoManual = new Manual();
		novoManual.setArquivo(null);
		novoManual.setTipoManual(new TipoManual());
		anexo = null;
		
		return redirect(LISTA);
	}

	private void setModulosPortaisToFalse() {
		novoManual.setModuloApcn(false);
		novoManual.setModuloAvaliacao(false);
		novoManual.setModuloAvaliacaoQuadrienal(false);
		novoManual.setModuloColeta(false);
		novoManual.setModuloCursosAvaliados(false);
		novoManual.setModuloDadosEstatisticas(false);
		novoManual.setModuloPci(false);
		novoManual.setModuloQualis(false);
	}
	
	public String realizarConsulta() throws DAOException{
		checkTransacao(TRANSACAO, TRANSACAO_CONSULTA);
		
		if(!validateConsulta())
			return null;
		
		carregarDadosListagem();

        if (listaManual.isEmpty())
            addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTA);
	}
	
	private boolean validateConsulta(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano", lista);
		
		if(checkPalavraChave)
			ValidatorUtil.validateRequiredFiltroBusca(palavrasChave, "Palavra-chave", lista);
		if(checkNrManual)
			ValidatorUtil.validateRequiredFiltroBusca(nrManual, "Número do Manual", lista);
		if(checkTipoManual)
			ValidatorUtil.validateRequiredFiltroBusca(tpManual, "Tipo de Manual", lista);
		if(checkAnoManual)
			ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano", lista);
		if(checkDescricao)
			ValidatorUtil.validateRequiredFiltroBusca(descricao, "Descrição", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	public void carregarDadosListagem() throws DAOException{
		
		nrManualConsulta = 0;
		palavrasChaveConsulta = "";
		tipoManualConsulta = 0;
		anoConsulta = 0;
		descricaoConsulta = "";
	
		if(checkNrManual)
			nrManualConsulta = nrManual;
		if(checkPalavraChave)
			palavrasChaveConsulta = palavrasChave;
        if (checkTipoManual)
            tipoManualConsulta = tpManual;
        if(checkAnoManual)
        	anoConsulta = ano;
        if(checkDescricao)
        	descricaoConsulta = descricao;
		
		listaManual = getDao(ManualDao.class).
				findManuais(anoConsulta, palavrasChaveConsulta, tipoManualConsulta, nrManualConsulta, descricaoConsulta, getPaginacao(), getAcessoCoordArea(), getAcessoCoordPpg(), 
						getAcessoPortalIes(), getAcessoCoordAdjunto());
		
		if(ValidatorUtil.isNotEmpty(listaManual))
			inserirArquivosManuais();
	}
	
	public void visualizarManual() {
		checkTransacao(TRANSACAO);
		
		long idManual = getParameterLong("id_manual");
		
		getGenericDao().checkExitencia(Manual.class, idManual);
		
		novoManual = getGenericDao().findByPrimaryKey(Manual.class, idManual);
		
		try {
			novoManual.setArquivo(arquivoMBean.getArquivo(novoManual.getIdArquivo()));
		} catch (ServicoDocumentosException e) {
			addMensagemErro("Houve um erro ao tentar recuperar o arquivo.");
		}
	}
	
	public String voltarListagem(){
		return redirect(LISTA);
	}
	
	public String getPortaisVisiveis() {
		String portais = null;
		
		if(novoManual.isPortalPublico())
			portais = "Público";
		if(novoManual.isPortalCoordArea() && portais != null)
			portais += ", Coordenador de área";
		if(novoManual.isPortalCoordArea() && portais == null)
			portais = "Coordenador de área";
		if(novoManual.isPortalIes() && portais != null)
			portais += ", Instituição de ensino";
		if(novoManual.isPortalIes() && portais == null)
			portais = "Instituição de ensino";
		if(novoManual.isPortalCoordPpg() && portais != null)
			portais += ", Coordenador de programa";
		if(novoManual.isPortalCoordPpg() && portais == null)
			portais = "Coordenador de programa";
		if(novoManual.isPortalCoordAdjunto() && portais != null)
			portais += ", Coordenador de área adjunto";
		if(novoManual.isPortalCoordAdjunto() && portais == null)
			portais = "Coordenador de de área adjunto";
			
		return portais;
	}
	
	public String isManualPublicado() {
		return novoManual.isPublicado() ? "Sim" : "Não";
	}
	
	public List<Manual> getManuaisAvaliacao() throws Exception{		
		return getDao(ManualDao.class).findManuaisAvaliacao();
	}
	
	public List<Manual> getManuaisCursosAvaliados() throws Exception{		
		return getDao(ManualDao.class).findManuaisCursosAvaliados();
	}
	
	public List<Manual> getManuaisColeta() throws Exception{		
		return getDao(ManualDao.class).findManuaisColeta();
	}
	
	public List<Manual> getManuaisQuadrienal() throws Exception{		
		return getDao(ManualDao.class).findManuaisQuadrienal();
	}
	
	public List<Manual> getManuaisAPCN() throws Exception{		
		return getDao(ManualDao.class).findManuaisAPCN();
	}
	
	public List<Manual> getManuaisPCI() throws Exception{		
		return getDao(ManualDao.class).findManuaisPci();
	}
	
	public List<Manual> getManuaisQualis() throws Exception{		
		return getDao(ManualDao.class).findManuaisQualis();
	}
	
	public List<Manual> getManuaisDadosEstatisticas() throws Exception{		
		return getDao(ManualDao.class).findManuaisDadosEstatisticas();
	}
	
	public long getQtdNovosBoletins(){
		long idPessoa = getUsuarioLogado().getPessoaFisica().getId();
		List<Long> idsArquivos = getDao(ManualDao.class).findIdsArquivosByTipoManual(TipoManual.BOLETIM, getAcessoCoordArea(), getAcessoCoordPpg(), getAcessoPortalIes(),
				getAcessoCoordAdjunto());
		long qtd = 0;
		
		if(ValidatorUtil.isNotEmpty(idPessoa) && ValidatorUtil.isNotEmpty(idsArquivos))
			qtd = getDao(VisualizacaoManualDao.class).findQtdDocumentosVisualizados(idPessoa, idsArquivos);
		
		if(qtd == 0) 
			return idsArquivos.size();
		
		return (idsArquivos.size() - qtd);
	}
	
	public long getQtdNovosOficios() {
		long idPessoa = getUsuarioLogado().getPessoaFisica().getId();
		List<Long> idsArquivos = getDao(ManualDao.class).findIdsArquivosByTipoManual(TipoManual.OFICIO, getAcessoCoordArea(), getAcessoCoordPpg(), getAcessoPortalIes(),
				getAcessoCoordAdjunto());
		
		long qtd = 0;
		
		if(ValidatorUtil.isNotEmpty(idPessoa) && ValidatorUtil.isNotEmpty(idsArquivos))
			qtd = getDao(VisualizacaoManualDao.class).findQtdDocumentosVisualizados(idPessoa, idsArquivos);
		
		if(qtd == 0) 
			return idsArquivos.size();
		
		return (idsArquivos.size() - qtd);
	}
	
	public long getQtdNovosOficiosEBoletins() {
		
		long idPessoa = getUsuarioLogado().getPessoaFisica().getId();
		List<Long> idsArquivos = getDao(ManualDao.class).findIdsArquivosManuais(getAcessoCoordArea(), getAcessoCoordPpg(), getAcessoPortalIes(), getAcessoCoordAdjunto());
		long qtd = 0;
		
		if(ValidatorUtil.isNotEmpty(idPessoa) && ValidatorUtil.isNotEmpty(idsArquivos))
			qtd = getDao(VisualizacaoManualDao.class).findQtdDocumentosVisualizados(idPessoa, idsArquivos);
		
		if(qtd == 0) 
			return idsArquivos.size();
		
		return (idsArquivos.size() - qtd);
	}
	
	public boolean isArquivoVisualizado(long idArquivo) {
		long idPessoa = getUsuarioLogado().getPessoaFisica().getId();
		
		return getDao(VisualizacaoManualDao.class).isArquivoVisualizado(idPessoa, idArquivo);
	}
	
	public boolean isExisteOficioPortal() {
		return getDao(ManualDao.class).findQtdOficioByPortal(getAcessoCoordArea(), getAcessoCoordPpg(), getAcessoPortalIes()) > 0 ? true : false;
	}
	
	public String getDescricaoMigalha() {
		
		if (getAcessoCoordArea() && isVisualizacaoBoletins)
			return "Listar Boletins";
		if (getAcessoCoordArea() && isVisualizacaoOficios)
			return "Listar Ofícios";
		if (getAcessoCoordPpg() && isVisualizacaoBoletins)
			return "Listar Boletins";
		if (getAcessoCoordPpg() && isVisualizacaoOficios)
			return "Listar Ofícios";
		if (getAcessoPortalIes() && isVisualizacaoBoletins)
			return "Listar Boletins";
		if (getAcessoPortalIes() && isVisualizacaoOficios)
			return "Listar Ofícios";
		if (getAcessoCoordAdjunto() && isVisualizacaoBoletins)
			return "Listar Boletins";
		
		return "Listar/Alterar Documentos";
	}
	
	/**
	 * Retorna os tipo de manuais
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getTipoManual() throws Exception{		
		return toSelectItens(getDao(ManualDao.class).findAllTipoManual(), "id", "nome");
	}
	
	public String getDescricaoBotao() {
		if (operacaoCadastrar)
			return "Cadastrar";
		return "Alterar";
	}

	public boolean showDocumentosAvaliacaoOption() {
		return getUsuarioLogado().getPrograma() != null && getUsuarioLogado().getPrograma().getId() > 0;
	}
	
	public String cancelar() {
		return redirect(LISTA);
		
	}
	
	public boolean isAutorizadoCadastrarAlterar(){
		return isUsuarioAutorizado(TRANSACAO_GERENCIAR);
	}
	
	public String getLinkCatalogoTeses() {
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.LINK_CATALOGO_TESES);
	}

	public String getLinkMaisInformacoesMinterDinter() {
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.LINK_MAIS_INFORMACOES_MINTER_DINTER);
	}	
	
	public String getLinkTutorialTreinamentoColeta() {
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.TUTORIAL_TREINAMENTO_COLETA_URL);
	}
	
	public boolean getAcessoCoordArea(){
		return getDadosAcesso().isCoordenadorArea() && getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA;
	}
	
	public boolean getAcessoGestorDAV(){
		return getModuloAtual() == Modulo.COLETA_ONLINE;
	}
	
	public boolean getAcessoCoordPpg(){
		return getModuloAtual() == Modulo.PORTAL_COORDENADOR_PPG;
	}
	
	public boolean getAcessoPortalIes(){
		return getModuloAtual() == Modulo.PORTAL_PRO_REITOR;
	}
	
	public boolean getAcessoCoordAdjunto(){
		if((getDadosAcesso().isCoordenadorAreaAdjuntoProfissional() || getDadosAcesso().isCoordenadorAreaAdjunto()) 
				&& getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA)
				return true;
		return false;		
		
	}

	public Manual getNovoManual() {
		return novoManual;
	}

	public void setNovoManual(Manual novoManual) {
		this.novoManual = novoManual;
	}

	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}

	public boolean isOperacaoCadastrar() {
		return operacaoCadastrar;
	}

	public void setOperacaoCadastrar(boolean operacaoCadastrar) {
		this.operacaoCadastrar = operacaoCadastrar;
	}

	public boolean isCheckPalavraChave() {
		return checkPalavraChave;
	}

	public void setCheckPalavraChave(boolean checkPalavraChave) {
		this.checkPalavraChave = checkPalavraChave;
	}

	public boolean isCheckNrManual() {
		return checkNrManual;
	}

	public void setCheckNrManual(boolean checkNrManual) {
		this.checkNrManual = checkNrManual;
	}

	public boolean isCheckTipoManual() {
		return checkTipoManual;
	}

	public void setCheckTipoManual(boolean checkTipoManual) {
		this.checkTipoManual = checkTipoManual;
	}

	public String getPalavrasChaveConsulta() {
		return palavrasChaveConsulta;
	}

	public void setPalavrasChaveConsulta(String palavrasChaveConsulta) {
		this.palavrasChaveConsulta = palavrasChaveConsulta;
	}

	public long getTipoManualConsulta() {
		return tipoManualConsulta;
	}

	public void setTipoManualConsulta(long tipoManualConsulta) {
		this.tipoManualConsulta = tipoManualConsulta;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public boolean isCheckPublico() {
		return checkPublico;
	}

	public void setCheckPublico(boolean checkPublico) {
		this.checkPublico = checkPublico;
	}

	public boolean isCheckCoordernadorPPG() {
		return checkCoordernadorPPG;
	}

	public void setCheckCoordernadorPPG(boolean checkCoordernadorPPG) {
		this.checkCoordernadorPPG = checkCoordernadorPPG;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckCoordenadorArea() {
		return checkCoordenadorArea;
	}

	public void setCheckCoordenadorArea(boolean checkCoordenadorArea) {
		this.checkCoordenadorArea = checkCoordenadorArea;
	}

	public Integer getNrManualConsulta() {
		return nrManualConsulta;
	}

	public void setNrManualConsulta(Integer nrManualConsulta) {
		this.nrManualConsulta = nrManualConsulta;
	}

	public boolean isCheckAnoManual() {
		return checkAnoManual;
	}

	public void setCheckAnoManual(boolean checkAnoManual) {
		this.checkAnoManual = checkAnoManual;
	}

	public Integer getAnoConsulta() {
		return anoConsulta;
	}

	public void setAnoConsulta(Integer anoConsulta) {
		this.anoConsulta = anoConsulta;
	}

	public String getPalavrasChave() {
		return palavrasChave;
	}

	public void setPalavrasChave(String palavrasChave) {
		this.palavrasChave = palavrasChave;
	}

	public Integer getNrManual() {
		return nrManual;
	}

	public void setNrManual(Integer nrManual) {
		this.nrManual = nrManual;
	}

	public long getTpManual() {
		return tpManual;
	}

	public void setTpManual(long tpManual) {
		this.tpManual = tpManual;
	}

	public boolean isCheckDescricao() {
		return checkDescricao;
	}

	public void setCheckDescricao(boolean checkDescricao) {
		this.checkDescricao = checkDescricao;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public String getDescricaoConsulta() {
		return descricaoConsulta;
	}

	public void setDescricaoConsulta(String descricaoConsulta) {
		this.descricaoConsulta = descricaoConsulta;
	}
	
	public String getLinkGlossarioColeta() {
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.LINK_GLOSSARIO_COLETA); 
	}

	public String getLinkTutorialOrcid(){
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.LINK_TUTORIAL_ORCID);
	}

	public boolean isDisabledTipo() {
		return disabledTipo;
	}

	public void setDisabledTipo(boolean disabledTipo) {
		this.disabledTipo = disabledTipo;
	}

	public List<Manual> getListaManual() {
		return listaManual;
	}

	public void setListaManual(List<Manual> listaManual) {
		this.listaManual = listaManual;
	}

	public boolean isVisualizacaoBoletins() {
		return isVisualizacaoBoletins;
	}

	public void setVisualizacaoBoletins(boolean isVisualizacaoBoletins) {
		this.isVisualizacaoBoletins = isVisualizacaoBoletins;
	}

	public boolean isVisualizacaoOficios() {
		return isVisualizacaoOficios;
	}

	public void setVisualizacaoOficios(boolean isVisualizacaoOficios) {
		this.isVisualizacaoOficios = isVisualizacaoOficios;
	}

	public boolean isCheckAdjunto() {
		return checkAdjunto;
	}

	public void setCheckAdjunto(boolean checkAdjunto) {
		this.checkAdjunto = checkAdjunto;
	}
	
	public String getLinkObservatorioPos() {
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.OBSERVATORIO_POS_LINK);
	}
	
	public String getLinkPainelObservatorio() {
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.PAINEL_OBSERVATORIO_LINK);
	}
	
	public String getLinkCursosAvaliados() {
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.CURSOS_AVALIADOS_LINK);
	}

	
}