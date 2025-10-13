package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.ChamadoAtendimentoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ChamadoAtendimento;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoChamado;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorChamadoAtendimento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por controlar o fluxo do cadastro de uma resposta pro 
 * chamado de atendimento
 * 
 * @author Jusabe Samuel
 *
 */

@Named("respostaChamadoMBean")
@SessionScoped
public class RespostaChamadoMBean extends SucupiraMBean<ChamadoAtendimento> {

	/** Transação para responder chamados de atendimento */
	private static final String TRANSACAO_CONSULTAR = "chamadaAtendimento.consultar";
	
	private static final String TRANSACAO_LISTAR_VISUALIZAR = "chamadaAtendimento_listarVisualizar";
	
	/** xhtmls para a resposta do chamado de atendimento. */
	private final static String CADASTRO = "/gestaoppg/respostaChamado/formRespostaChamado";
	private final static String LISTAGEM = "/gestaoppg/respostaChamado/listaChamadoAtendimento";
	
	/** Lista dos chamados */
	private List<ChamadoAtendimento> chamados;
	
	/** Lista dos combos que serão usados na seleção */
	private List<SelectItem> comboTipo;
	
	/** Variáveis usadas nos filtros da listagem (dentro do xhtml) */
	private boolean checkAssunto, checkTipo, checkPeriodo, checkSituacao, checkSolicitante;
	private String assunto;
	private String solicitante;
	private Date dataInicial, dataFinal;
	private int idSituacao;
	private long idTipo;
	
	/** Variáveis usadas nos filtros da listagem (vai para o DAO)*/
	private String assuntoFitro;
	private String solicitanteFiltro;
	private Date dataInicialFitro, dataFinalFitro;
	private int idSituacaoFitro;
	private long idTipoFitro;
	
	/** Processador do chamado de atendimento */
	@EJB
	private ProcessadorChamadoAtendimento processador;
	
	/**
	 * Inicialização das variáveis dos filtros da listagem.
	 */
	private void reset() {
		checkAssunto = false;
		checkTipo = false; 
		checkPeriodo = false; 
		checkSituacao = false;
		checkSolicitante = false;
		assunto = "";
		solicitante = "";
		dataInicial = null;
		dataFinal = null;
		idSituacao = 0;
		idTipo = 0;
		
		comboTipo = new ArrayList<SelectItem>();
		chamados = new ArrayList<ChamadoAtendimento>();
		setPaginacao(new PaginacaoListagem(1, 50));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Método responsável por iniciar o rediricionamento para a página de listagem
	 * 
	 * @return
	 * @throws Exception 
	 * @throws DAOException 
	 */
	public String preListar() throws DAOException, Exception{
		checkTransacao(TRANSACAO_CONSULTAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		reset();
		
		comboTipo = toSelectItens(getGenericDao().findAll(TipoChamado.class), "id", "nome");
		
		return redirect(consultar());
	}

	/**
	 * Método usado para consultar e preencher a lista dos chamados
	 * 
	 * @return
	 */
	private String consultar() {
		checkTransacao(TRANSACAO_CONSULTAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		solicitanteFiltro = null;
		assuntoFitro = null;
		dataInicialFitro = null;
		dataFinalFitro = null;
		idSituacaoFitro = 0;
		idTipoFitro = 0;
		
		if(!validateConsulta())
			return "";
		
		if(checkSolicitante)
			solicitanteFiltro = solicitante;
		if(checkAssunto)
			assuntoFitro = assunto;
		if(checkPeriodo){
			dataInicialFitro = dataInicial;
			dataFinalFitro = dataFinal;
		}
		if(checkSituacao)
			idSituacaoFitro = idSituacao;
		if(checkTipo)
			idTipoFitro = idTipo;
		
		carregarDadosListagem();
		
		if(chamados.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}
	
	/**
	 * Responsável por carregar os dados da listagem
	 */
	@Override
	public void carregarDadosListagem(){
		checkTransacao(TRANSACAO_CONSULTAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		chamados = getDao(ChamadoAtendimentoDao.class).
				consultaGeral(0, solicitanteFiltro, assuntoFitro, idTipoFitro, dataInicialFitro, dataFinalFitro, idSituacaoFitro, getPaginacao());
	}
	
	/**
	 * Valida os os filtros da consulta.
	 * @return
	 */
	private boolean validateConsulta() {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkSolicitante)
			ValidatorUtil.validateRequiredFiltroBusca(solicitante, "Solicitante", lista);
		if(checkAssunto)
			ValidatorUtil.validateRequiredFiltroBusca(assunto, "Assunto", lista);
		if(checkTipo)
			ValidatorUtil.validateRequiredFiltroBusca(idTipo, "Tipo de Chamado", lista);
		if(checkPeriodo){
			if(dataInicial == null || dataFinal == null)
				lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Período do Envio");
			else{
				ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período do Envio", lista);
			}
		}
		if(checkSituacao)
			ValidatorUtil.validateRequiredFiltroBusca(idSituacao, "Situação", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método usado para preencher os dados do chamado antes da resposta
	 * 
	 * @return
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String preResponderChamado() throws ConfiguracaoAmbienteException, Exception{
		checkTransacao(TRANSACAO_CONSULTAR);
		
		long idChamadoAtendimento = getParameterLong("idChamadoAtendimento");
		
		obj = getGenericDao().findByPrimaryKey(ChamadoAtendimento.class, idChamadoAtendimento);
		obj.setPrimeiraSituacao(getDao(ChamadoAtendimentoDao.class).findPrimeiraSituacao(idChamadoAtendimento));
		
		if(obj.getPrimeiraSituacao().getIdDocumento() != null && obj.getPrimeiraSituacao().getIdDocumento() > 0)
			obj.setArquivo(getMBean(ArquivoMBean.class).getArquivo(obj.getPrimeiraSituacao().getIdDocumento()));
		else
			obj.setArquivo(null);
		
		obj.getPrimeiraSituacao().setDescricao(obj.getPrimeiraSituacao().getDescricao().replace("\r\n", "<br/>"));
		
		return CADASTRO;
	}
	
	/**
	 * Método usado para responder um chamado de atendimento
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String responderChamado() throws DAOException{
		checkTransacao(TRANSACAO_CONSULTAR);
		
		if(obj.getMensagem() == null || obj.getMensagem().trim().equals("")){
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Mensagem");
			return "";
		}
		
		processador.responderChamado(obj, getUsuarioLogado().getPessoaFisica());
		addMensagemInformacao("Chamado de atendimento respondido com sucesso.");
		
		return consultar();
	}

	public List<ChamadoAtendimento> getChamados() {
		return chamados;
	}

	public void setChamados(List<ChamadoAtendimento> chamados) {
		this.chamados = chamados;
	}

	public List<SelectItem> getComboTipo() {
		return comboTipo;
	}

	public void setComboTipo(List<SelectItem> comboTipo) {
		this.comboTipo = comboTipo;
	}

	public boolean isCheckAssunto() {
		return checkAssunto;
	}

	public void setCheckAssunto(boolean checkAssunto) {
		this.checkAssunto = checkAssunto;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public String getAssunto() {
		return assunto;
	}

	public void setAssunto(String assunto) {
		this.assunto = assunto;
	}

	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public int getIdSituacao() {
		return idSituacao;
	}

	public void setIdSituacao(int idSituacao) {
		this.idSituacao = idSituacao;
	}

	public long getIdTipo() {
		return idTipo;
	}

	public void setIdTipo(long idTipo) {
		this.idTipo = idTipo;
	}

	public boolean isCheckSolicitante() {
		return checkSolicitante;
	}

	public void setCheckSolicitante(boolean checkSolicitante) {
		this.checkSolicitante = checkSolicitante;
	}

	public String getSolicitante() {
		return solicitante;
	}

	public void setSolicitante(String solicitante) {
		this.solicitante = solicitante;
	}

}
