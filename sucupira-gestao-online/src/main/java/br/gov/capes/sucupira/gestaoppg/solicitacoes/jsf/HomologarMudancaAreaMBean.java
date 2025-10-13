package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.commons.io.FilenameUtils;
import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorMudancaArea;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por realizar a homologação de mudança de área de conhecimento do programa
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class HomologarMudancaAreaMBean extends SucupiraMBean<SolicitacaoCoordenador> implements ConsultadorSolicitacaoCoordenador{
	
	private static final String TRANSACAO_PRO_REITOR_COLETA = "portais.proReitor.homologarDadosColeta";
	private static final String TRANSACAO_LISTAGEM = "gestaoppg_homologacoes_mudancaAreaBasica_listar";
	private static final String TRANSACAO_COORD_AREA = "portais.coordAreaAvaliacao.homologarMudancaArea";
	private static final String TRANSACAO_DAV = "gestaoppg.homologacoes.mudancaAreaBasica";
	private static final String TRANSACAO_PRO_REITOR = "portais.proReitor.homologarMudancaArea";

	private final static String INDEX_COORD_AREA = "/portais/coord_area/index";
	
	private final static String HOMOLOGACAO = "/portais/ies/mudanca_area/formHomologar";
	
	private final static String COMPROVANTE = "/portais/ies/mudanca_area/comprovanteHomologacao";
	
	private final static int OPERACAO_HOMOLOGAR = 1;
	
	private final static int OPERACAO_RECUSAR = 2;
	
	private final static int OPERACAO_RETORNAR = 3;
	
	/** Responsável pelas consultas de solicitação referente ao coordenador */
	@Inject
	private SolicitacaoCoordenadorDao dao;
	
	@Inject
	private HistoricoSolicitacaoDao historicoSolicitacaoDao;
	
	/** Responsável pelas validações de regra de negócio referentes a mudança de área de programa */
	@EJB
	private ProcessadorMudancaArea processador;
	
	/** Realiza as validações de informações de CPF/Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas operações de arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Responsável pela consulta geral referente as solicitações do consultador */
	@Inject
	private ConsultadorSolicitacaoMBean consultador;
	
	private Arquivo arquivoSolicitacaoAlteracao;
	
	private UploadedFile anexoSolicitacao;
	
	/**
	 * Indica qual é a operação selecionada: homologar, recusar ou retornar
	 */
	private int operacao;
	
	/**
	 * Construtor padrão
	 */
	public HomologarMudancaAreaMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new SolicitacaoCoordenador();
		operacao = 0;
		arquivoSolicitacaoAlteracao = null;
		anexoSolicitacao = null;
	}
	
	/**
	 * Responsável por recuperar as solicitações de mudança de área 
	 * pendentes de homologação pelo coordenador da área de origem
	 * 
	 * @return
	 * @throws Exception 
	 */
	public Collection<SolicitacaoCoordenador> getPendentesHomologacaoCoordenadorAreaOrigem() throws Exception{
		return dao.mudancasAreaPendentesHomologacaoCoordenadorArea(
				getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId(), 
				StatusSolicitacao.HOMOLOGAR_COORD_AREA_ORIGEM);
	}
	
	/**
	 * Responsável por recuperar as solicitações de mudança de área 
	 * pendentes de homologação pelo coordenador da área de destino
	 * 
	 * @return
	 * @throws Exception 
	 */
	public Collection<SolicitacaoCoordenador> getPendentesHomologacaoCoordenadorAreaDestino() throws Exception{
		return dao.mudancasAreaPendentesHomologacaoCoordenadorArea(
				getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId(), 
				StatusSolicitacao.HOMOLOGAR_COORD_AREA_DESTINO);
	}
	
	/**
	 * Retorna a quantidade de solicitações de mudança de área pendentes de homomologação pela CAPES
	 * 
	 * @return
	 */
	public long getHomologacoesCapes(){
		return dao.qtdSolicitacoesPendentesHomologacaoCapes(TipoSolicitacao.MUDANCA_AREA_BASICA);
	}
	
	/**
	 * Retorna a quantidade de solicitações de mudança de área pendentes de homomologação pelo pró-reitor
	 * 
	 * @return
	 */
	public long getHomologacoesProReitor(){
		return dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.MUDANCA_AREA_BASICA, getUsuarioLogado().getProReitor().getInstituicoes());
	}
	
	/**
	 * Retorna a quantidade de solicitações de mudança de área pendentes de publicação pela CAPES
	 * 
	 * @return
	 */
	public long getSolicitacoesAPublicar(){
		return dao.qtdSolicitacoesAPublicarCapes();
	}
	
	@Override
	public String iniciarConsulta() throws Exception {
		checkTransacao(TRANSACAO_PRO_REITOR, TRANSACAO_DAV, TRANSACAO_COORD_AREA, TRANSACAO_LISTAGEM, TRANSACAO_PRO_REITOR_COLETA);
		
		reset();
		
		consultador.reset();
		consultador.setConsultador(this);
		
		consultador.verificaHomologacao();
		Boolean origem = getParameterBoolean("origem");
		
		if(isModuloProReitor()){
			consultador.setRenderedIes(true);

			if(getUsuarioLogado().getProReitor().getInstituicoes().size() == 1){
				consultador.setIes(getUsuarioLogado().getIes());
				consultador.setCheckIes(true);
				consultador.setDisabledIes(true);
			} else {
				consultador.setInstituicoesEnsino(getUsuarioLogado().getProReitor().getInstituicoes());
				consultador.setCheckIes(false);
				consultador.setDisabledIes(false);
			}
			
			if(consultador.isHomologacao())
				consultador.setSituacao(StatusSolicitacao.ENVIADA);
		}else if(isModuloGestaoPPG()){
			if(consultador.isHomologacao())
				consultador.setSituacao(StatusSolicitacao.AUTORIZADA);
			else if(getParameter("aPublicar") != null){
				consultador.setSituacao(StatusSolicitacao.A_PUBLICAR);
				consultador.setHomologacao(true);
			}
		}else if(isModuloCoordenadorArea()){
			if (consultador.isHomologacao()){
				if (origem)
					consultador.setSituacao(StatusSolicitacao.HOMOLOGAR_COORD_AREA_ORIGEM);
				else
					consultador.setSituacao(StatusSolicitacao.HOMOLOGAR_COORD_AREA_DESTINO);
			}
			consultador.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
			consultador.setCheckAreaAvaliacao(true);
			consultador.setDisabledArea(true);
		}
		
		if(consultador.isHomologacao()){
			consultador.setRenderedSituacao(false);
			consultador.setCheckSituacao(true);
		}
		
		consultador.setCheckTipo(true);
		consultador.setTipo(TipoSolicitacao.MUDANCA_AREA_BASICA);
		consultador.setDisabledTipo(true);
		
		if(consultador.isHomologacao())
			return consultador.consultar();
		else
			return consultador.redirectConsulta();
	}

	@Override
	public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
		obj = solicitacao;
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO_PRO_REITOR, TRANSACAO_DAV, TRANSACAO_COORD_AREA,TRANSACAO_LISTAGEM, TRANSACAO_PRO_REITOR_COLETA);
		
		iniciarOperacao();
		
		obj = getGenericDao().findByPrimaryKey(SolicitacaoCoordenador.class, obj.getId());
		obj.setSolicitacaoAlteracaoPrograma(dao.findByPrimaryKey(obj).getSolicitacaoAlteracaoPrograma());
		obj.setHistoricoSolicitacao(historicoSolicitacaoDao.findHistorico(obj.getId()));
		obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		if (obj.getSolicitacaoAlteracaoPrograma() != null)
			obj.setPrograma(obj.getSolicitacaoAlteracaoPrograma().getPrograma());

		if (ValidatorUtil.isEmpty(obj.getIes()))
			obj.getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(obj.getPrograma().getId(), obj.getRelacionamento().getSuperPapel().getPessoa().getId()));
		else
			obj.getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(obj.getPrograma().getId(), obj.getIes().getId()));

		
		carregarDocumentos();
		
		return redirect(HOMOLOGACAO);
	}
	
	/**
	 * Método responsável pelo carregamento de documentos associados a Solicitação
	 * 
	 * @throws ArqException
	 */
	private void carregarDocumentos() throws ArqException {
		List<SolicitacaoDocumento> documentos = getGenericDao().findByField(SolicitacaoDocumento.class, "solicitacao.id", obj.getId());
		obj.setDocumentos(new ArrayList<SolicitacaoDocumento>());
		for (SolicitacaoDocumento d : documentos) {
			try {
				if (d.getTipoDocumento().getId() == TipoDocumento.ARQUIVO_ANEXO_SOLICITACAO) {
					arquivoSolicitacaoAlteracao = arquivoMBean.getArquivo(d.getIdDocumento());
					d.setArquivo(arquivoSolicitacaoAlteracao);
					obj.getDocumentos().add(d);
				}
			} catch (Exception e) {
				throw new ArqException(e);
			}
		}
	}
	
	/**
	 * Responsável realizar a homologação da mudança de área básica de um programa
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String homologar() throws NegocioException, DAOException{
		try {
			checkTransacao(TRANSACAO_PRO_REITOR, TRANSACAO_DAV, TRANSACAO_COORD_AREA, TRANSACAO_PRO_REITOR_COLETA);
			
			if(!validate())
				return null;
			
			processador.homologar(obj);
			
			if(isModuloProReitor()){
				addMensagemInformacao("A solicitação de mudança de área foi autorizada e enviada com sucesso.");
			}
			else if(isModuloGestaoPPG()){
				if(obj.getSituacao().getStatus() == StatusSolicitacao.HOMOLOGAR_COORD_AREA_ORIGEM)
					addMensagemInformacao("A solicitação de mudança de área foi homologada e enviada à " +
							"área de avaliação de origem com sucesso.");
				else if(obj.getSituacao().getStatus() == StatusSolicitacao.PUBLICADA)
					addMensagemInformacao("A solicitação de mudança de área foi publicada com sucesso.");
			}
			else if(isModuloCoordenadorArea()){
				if(obj.getSituacao().getStatus() == StatusSolicitacao.HOMOLOGAR_COORD_AREA_DESTINO){
					addMensagemInformacao("A solicitação de mudança de área foi homologada e enviada à " +
						"área de avaliação de destino com sucesso.");
				}
				else if(obj.getSituacao().getStatus() == StatusSolicitacao.A_PUBLICAR){
					addMensagemInformacao("A solicitação de mudança de área foi homologada com sucesso.");
				}
			}
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por retornar uma solicitação de mudança de área básica do programa
	 * 
	 * @return
	 * @throws ArqException 
	 */
	public String retornar() throws ArqException{
		try {
			checkTransacao(TRANSACAO_PRO_REITOR, TRANSACAO_DAV, TRANSACAO_COORD_AREA);
			
			if(!validate())
				return null;
			
			processador.retornar(obj);
			
			addMensagemInformacao("A solicitação de mudança de área foi retornada com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por retornar uma solicitação de mudança de área básica para o 
	 * coordenador da área de origem
	 * 
	 * @return
	 * @throws ArqException 
	 */
	public String retornarParaCoordenadorAreaOrigem() throws ArqException{
		try {
			checkTransacao(TRANSACAO_PRO_REITOR, TRANSACAO_DAV, TRANSACAO_COORD_AREA);
			
			if(!validate())
				return null;
			
			processador.retornarCoordArea(obj, StatusSolicitacao.RETORNADA_COORD_AREA_ORIGEM);
			
			addMensagemInformacao("A solicitação de mudança de área foi retornada para o coordenador de área de origem com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por retornar uma solicitação de mudança de área básica para o coordenador 
	 * da área de destino
	 * 
	 * @return
	 * @throws ArqException 
	 */
	public String retornarParaCoordenadorAreaDestino() throws ArqException{
		try {
			checkTransacao(TRANSACAO_PRO_REITOR, TRANSACAO_DAV, TRANSACAO_COORD_AREA);
			
			if(!validate())
				return null;
			
			processador.retornarCoordArea(obj, StatusSolicitacao.RETORNADA_COORD_AREA_DESTINO);
			
			addMensagemInformacao("A solicitação de mudança de área foi retornada para o coordenador de área de destino com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por recusar uma solicitação de mudança de área básica do programa
	 * 
	 * @return
	 * @throws ArqException 
	 */
	public String recusar() throws ArqException{
		try {
			checkTransacao(TRANSACAO_PRO_REITOR, TRANSACAO_DAV, TRANSACAO_COORD_AREA);
			
			if(!validate())
				return null;
			
			processador.recusar(obj);
			
			addMensagemInformacao("A solicitação de mudança de área foi recusada com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por cancelar uma operação de homologação
	 */
	public String cancelar(){
		reset();
		finalizarOperacao();
		
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR) ||
			getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()))
			return consultador.redirectConsulta();
		else
			return INDEX_COORD_AREA;
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		operacao = getParameterInt("operacao");
		
		if(!isModuloGestaoPPG())
			ValidatorUtil.validateRequired(obj.getObservacao(), "Descrição", lista);
		
		if(!ValidatorUtil.isEmpty(obj.getObservacao()))
			ValidatorUtil.validateMaxCaracteres(obj.getObservacao(), 4000, "Descrição", lista);
		
		if(isModuloProReitor())
			if(!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.MUDANCA_AREA_BASICA))
				lista.addErro(String.format("Não existe calendário ativo para solicitação de mudança de área básica."));
		
		confirm.validate(lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	
	/**
	 * Responsável por gerar o comprovante da homologação
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private String gerarComprovante() throws DAOException{
		return redirect(COMPROVANTE);
	}
	
	public void anexarArquivoSolicitacao() throws NegocioException, IOException {
		validarAnexo();
		
		Arquivo arquivo = new Arquivo(anexoSolicitacao);
		SolicitacaoDocumento solicitacaoDocumento = new SolicitacaoDocumento();
		solicitacaoDocumento.setArquivo(arquivo);
		solicitacaoDocumento.setTipoDocumento(new TipoDocumento(TipoDocumento.ARQUIVO_ANEXO_SOLICITACAO));
		
		obj.getDocumentos().add(solicitacaoDocumento);
	}
	
	public void removerArquivoSolicitacao(Arquivo documento) {
		Iterator<SolicitacaoDocumento> i = obj.getDocumentos().iterator();
		while (i.hasNext()) {
			if (isMesmoConteudoArquivo(i.next().getArquivo(), documento)) {
				i.remove();
				break;
			}
		}
	}
	
	private boolean isMesmoConteudoArquivo(Arquivo a, Arquivo b){
		if (a.getId() > 0 && b.getId() > 0)
			return a.equals(b);
		
		return a.getNome().equalsIgnoreCase(b.getNome()) && a.getTamanho() == b.getTamanho() && a.getTipo() == b.getTipo();
	}

	private void validarAnexo() throws NegocioException {
		ListaMensagens erros = new ListaMensagens();
		
		if (ValidatorUtil.isNotEmpty(anexoSolicitacao)) {
			if (anexoSolicitacao.getSize() > SolicitacaoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE)
				erros.addErro(String.format("Não é possível enviar um arquivo cujo tamanho seja superior a %s MB.", ArquivoUtil.byteToMbyte(SolicitacaoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE)));
			
			String extensao = FilenameUtils.getExtension(anexoSolicitacao.getName()).toLowerCase();
			if (!SolicitacaoDocumento.EXTENSOES_COMPATIVEIS.contains(extensao))
				erros.addErro(String.format("Não é possível anexar este documento. Extensão inválida. Extensões válidas: %s.", StringUtil.geraStringUnicaSeparadaPorVirgula(SolicitacaoDocumento.EXTENSOES_COMPATIVEIS)));

			validaExistenciaDocumento(erros);
		} else
			erros.addErro("É necessário informar um arquivo para enviar.");
		
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

	private void validaExistenciaDocumento(ListaMensagens erros) {
		for (SolicitacaoDocumento sd : obj.getDocumentos()) {
			if (anexoSolicitacao.getName().equalsIgnoreCase(sd.getArquivo().getNome()) && anexoSolicitacao.getSize() == sd.getArquivo().getTamanho()) {
				erros.addErro("O arquivo já foi associado anteriormente.");
				break;
			}
		}
	}
	
	/**
	 * Responsável por gerar o comprovante de homologação
	 * 
	 * @return
	 */
	public boolean isApenasVisualizar(){
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_AREA_AVALIACAO) && consultador.isHomologacao() &&
			(((obj.getSituacao().getStatus()  == StatusSolicitacao.HOMOLOGAR_COORD_AREA_ORIGEM || obj.getSituacao().getStatus() == StatusSolicitacao.RETORNADA_COORD_AREA_ORIGEM) && 
					obj.getSolicitacaoAlteracaoPrograma().getAreaAntiga().getAreaAvaliacao().getId() == getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId()) || 
			 ((obj.getSituacao().getStatus() == StatusSolicitacao.HOMOLOGAR_COORD_AREA_DESTINO || obj.getSituacao().getStatus() == StatusSolicitacao.RETORNADA_COORD_AREA_DESTINO) && 
					obj.getSolicitacaoAlteracaoPrograma().getNovaAreaConhecimento().getAreaAvaliacao().getId() == getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId())))
			return false;
		else if(!consultador.isHomologacao())
			return true;
		else if(isModuloCoordenadorPrograma() && getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_PROGRAMA) && obj.getSituacao().getStatus() == StatusSolicitacao.RETORNADA)
			return false;
		else if(isModuloProReitor() && getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR) && obj.getSituacao().getStatus() == StatusSolicitacao.ENVIADA)
			return false;
		else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()) && obj.getSituacao().getStatus() == StatusSolicitacao.AUTORIZADA)
			return false;
		else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()) && obj.getSituacao().getStatus() == StatusSolicitacao.A_PUBLICAR)
			return false;
		else
			return true;
	}
	
	public boolean isPublicar(){
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()) && obj.getSituacao().getStatus() == StatusSolicitacao.A_PUBLICAR && !isApenasVisualizar())
			return true;
		else
			return false;
	}
	
	/**
	 * Recupera todos as situações das solicitações de alteração
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getSituacoes() throws Exception {
		return toSelectItens(StatusSolicitacao.getSituacoes(), "status", "descricao");
	}
	
	/**
	 * Verifica se a operação é responsável pelo coordenador de área
	 * 
	 * @return
	 */
	public boolean isOperacaoCoordenadorArea(){
		return obj.getSituacao().getStatus() == StatusSolicitacao.HOMOLOGAR_COORD_AREA_ORIGEM || obj.getSituacao().getStatus() == StatusSolicitacao.HOMOLOGAR_COORD_AREA_DESTINO ||
			obj.getSituacao().getStatus() == StatusSolicitacao.RETORNADA_COORD_AREA_ORIGEM || obj.getSituacao().getStatus() == StatusSolicitacao.RETORNADA_COORD_AREA_DESTINO;
	}
	
	/**
	 * Retorna a descrição do link localizado abaixo do comprovante de homologação
	 * 
	 * @return
	 */
	public String getDescricaoLink() {
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR))
			return "Portal da Instituição de Ensino";
		else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()))
			return "Gestão de Programas";
		else
			return "";
	}
	
	/**
	 * Retorna a operação de homologar
	 * 
	 * @return
	 */
	public int getOperacaoHomologar(){
		return OPERACAO_HOMOLOGAR;
	}
	
	/**
	 * Retorna a operação de recusar
	 * 
	 * @return
	 */
	public int getOperacaoRecusar(){
		return OPERACAO_RECUSAR;
	}
	
	/**
	 * Retorna a operação de retornar
	 * 
	 * @return
	 */
	public int getOperacaoRetornar(){
		return OPERACAO_RETORNAR;
	}

	public int getOperacao() {
		return operacao;
	}

	public void setOperacao(int operacao) {
		this.operacao = operacao;
	}

	public long getQtdSolicitacoesOrigem(){
		return dao.qtdmudancasAreaPendentesHomologacaoCoordenadorArea(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId(), StatusSolicitacao.HOMOLOGAR_COORD_AREA_ORIGEM);
	}
	
	public long getQtdSolicitacoesDestino(){
		return dao.qtdmudancasAreaPendentesHomologacaoCoordenadorArea(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId(), StatusSolicitacao.HOMOLOGAR_COORD_AREA_DESTINO);
	}

	public Arquivo getArquivoSolicitacaoAlteracao() {
		return arquivoSolicitacaoAlteracao;
	}

	public void setArquivoSolicitacaoAlteracao(Arquivo arquivoSolicitacaoAlteracao) {
		this.arquivoSolicitacaoAlteracao = arquivoSolicitacaoAlteracao;
	}
	
	public boolean isExisteArquivoSolicitacao() {
		return ValidatorUtil.isNotEmpty(arquivoSolicitacaoAlteracao);
	}

	public UploadedFile getAnexoSolicitacao() {
		return anexoSolicitacao;
	}

	public void setAnexoSolicitacao(UploadedFile anexoSolicitacao) {
		this.anexoSolicitacao = anexoSolicitacao;
	}

	@Override
	public String visualizacao() throws ArqException {
		// TODO Auto-generated method stub
		return null;
	}
	
}
