package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorLinhaPesquisa;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * Responsável por realizar as operações que envolvem linhas de pesquisa.
 * 
 * @author Bernardo Souza
 *
 */
@Named
@SessionScoped
public class LinhaPesquisaMBean extends ColetaOnlineMBean<LinhaPesquisa> {
	
	/** Transação para acesso ao caso de uso */
	private static final String TRANSACAO = "coletaOnline.linhaPesquisa.gerenciar";
	
	/** Caminho para o form de cadastro das linhas de pesquisa */
	public final static String CADASTRAR = "/coleta_online/linhaPesquisa/formLinhaPesquisa";
	
	/** Caminho para a página que contém a listagem das linhas de pesquisa */
	public final static String LISTAGEM = "/coleta_online/linhaPesquisa/listaLinhaPesquisa";
	
	/** Caminho para a página que contém os dados a serem visuailzados das linhas de pesquisa */
	public final static String VIEW = "/coleta_online/linhaPesquisa/viewLinhaPesquisa";
	
	/** Caminho para a página que realiza o tratamento das referências das linhas de pesquisa */
	public final static String REFERENCIA = "/coleta_online/linhaPesquisa/alterarReferenciaLinhaPesquisa";
	
	/** Responsável por realizar as operações de persistência referentes a Linha de Pesquisa */
	@EJB
	private ProcessadorLinhaPesquisa processador;
	
	/** Indica se a consulta é por linha de pesquisa */
	private boolean checkLinhaPesquisa;
	
	/** Indica se a consulta é pela área de concentração */
	private boolean checkAreaConcentracao;

	/** Indica se a consulta é pelo período */
	private boolean checkPeriodo;
	
	/** Indica as turmas encontradas na consulta */
	private List<LinhaPesquisa> linhasPesquisa;
	
	/**Usados como filtros de busca*/
	private String nomeLinha, nomeArea, nomeLinhaConsulta, nomeAreaConsulta;

	/** Usados na consulta */
	private Date dataInicio, dataFim, dataInicioConsulta, dataFimConsulta;
	
	private boolean linhasAtivas; 
	
	private boolean checkSomenteLinhasAtivas;
	
	private boolean isProgramaAtivo;
	/**
	 * Construtor padrão
	 */
	public LinhaPesquisaMBean() {
		resetDadosCadastro();
		resetDadosListagem();
	}
	
	/**
	 * Inicializa os dados para a listagem de linha de pesquisa
	 */
	private void resetDadosListagem(){
		checkLinhaPesquisa = false;
		checkAreaConcentracao = false;
		checkPeriodo = false;
		checkSomenteLinhasAtivas = false;
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Inicializa os objetos do cadaastro de uma linha de pequisa
	 */
	private void resetDadosCadastro() {
		obj = new LinhaPesquisa();
		obj.setAreaConcentracaoPrograma(new AreaConcentracaoPrograma());
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String entrarManutencaoLinhaPesquisa() throws DAOException {
		checkTransacao(TRANSACAO); 
		
		resetDadosListagem();
		
		return redirect(consultar());
	}
	
	/**
	 * Responsável por iniciar o cadastro de uma turma
	 * 
	 * @return
	 */
	public String preCadastrar() {
		checkTransacao(TRANSACAO);
		
		if( (getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_PROGRAMA, Grupo.PRO_REITOR) && getProgramaAtual().getSituacaoPrograma().getTipoSituacao().isEmDesativacao()) 
			 || ( getUsuarioLogado().getPrograma().getSituacaoPrograma().getTipoSituacao().isEmDesativacao() )	){
			addMensagemErro("Não é possível cadastrar linhas de pesquisa pois o programa está em desativação.");
			return null;
		}
		
		iniciarOperacao();
		
		resetDadosCadastro();
		
		obj.setPrograma(getProgramaAtual());
		
		return redirect(CADASTRAR);
	}
	
	/**
	 * Valida os campos dos filtros da consulta
	 * @return
	 */
	private boolean validateFiltrosConsulta(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkLinhaPesquisa) 
			ValidatorUtil.validateRequiredFiltroBusca(nomeLinha, "Linha de Pesquisa", lista);
		
		if(checkAreaConcentracao)
			ValidatorUtil.validateRequiredFiltroBusca(nomeArea, "Área de Concentração", lista);
		
		if(checkPeriodo){
			if(ValidatorUtil.validaDatasNoPeriodoInformado(dataInicio, dataFim, "Período", lista)){
				ValidatorUtil.validaOrdemTemporalDatas(dataInicio, dataFim, false, "Período", lista);
			}
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por realizar a consulta de turmas
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultar() throws DAOException {
		checkTransacao(TRANSACAO);
		
		if(!validateFiltrosConsulta())
			return null;
		
		preencherVariaveisConsulta();
		
		carregarDadosListagem();
		
		if(linhasPesquisa.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}
	
	/**
	 * Preenche as variáveis da consulta
	 */
	private void preencherVariaveisConsulta() {
		nomeLinhaConsulta = null; 
		nomeAreaConsulta = null;
		dataInicioConsulta = null;
		dataFimConsulta = null;
		linhasAtivas = false;
		
		if(checkLinhaPesquisa) 
			nomeLinhaConsulta = nomeLinha;
		
		if(checkAreaConcentracao)
			nomeAreaConsulta = nomeArea;
		
		if(checkPeriodo){
			dataInicioConsulta = dataInicio;
			dataFimConsulta = dataFim;
		}
		
		linhasAtivas = checkSomenteLinhasAtivas;		
	}

	/**
	 * Método responsável pelo carregamento dos dados de Linha de Pesquisa na listagem
	 * @throws  
	 * @throws DAOException 
	 */
	public void carregarDadosListagem() throws DAOException {
		linhasPesquisa = getDao(LinhaPesquisaDao.class).findGeralListagem(	nomeLinhaConsulta, 
																			nomeAreaConsulta, 
																			dataInicioConsulta, dataFimConsulta, 
																			getProgramaAtual().getId(), 
																			true, 
																			false, 
																			getPaginacao(),
																			linhasAtivas);
		setIsProgramaAtivo();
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
		
		validaDadosObrigatorios();
		
		boolean alteracao = obj.getId() > 0;

		processador.cadastrar(obj);

		addMensagemInformacao(alteracao ? MensagensArquitetura.ALTERADO_COM_SUCESSO : MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Linha de Pesquisa");
		
		finalizarOperacao();	
		
		return redirect(entrarManutencaoLinhaPesquisa());
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	public void validaDadosObrigatorios() throws NegocioException {
		processador.validaDadosObrigatorios(obj);
	}
	
	/**
	 * Responsável por carregar os dados da visualização da linha de pesquisa
	 * @throws ContentNotFoundException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 * @throws DAOException 
	 */
	public void visualizar() throws ContentNotFoundException, ConfiguracaoAmbienteException, IOException, SQLException, DAOException {
		objView = new LinhaPesquisa();
		
		long idLinhaPequisa = getParameterLong("id_linha_pesquisa");
		getGenericDao().checkExitencia(LinhaPesquisa.class, idLinhaPequisa);
		
		objView = getDao(LinhaPesquisaDao.class).getLinhaPesquisaProjetada(idLinhaPequisa);
		objView.setProjetosPesquisa(getDao(ProjetoPesquisaDao.class).findByLinhaArea(0, objView.getId(), 0, objView.getPrograma().getId()));
		objView.setProducoes(getDao(ProducaoDao.class).findByLinhaPesquisa(objView.getId()));
		objView.setTrabalhosConclusao(getDao(TrabalhoConclusaoDao.class).findByLinhaEProjetoPesquisa(objView.getId(), 0));
	}
	
	/**
	 * Responsável por recuperar uma turma que será alterada.
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String preAlterar() throws Exception{
		checkTransacao(TRANSACAO);
		
		iniciarOperacao();
		
		long idLinhaPequisa = getParameterLong("id_linha_pesquisa");
		if(isAlteracaoColeta()){
			idLinhaPequisa = getIdObj();
			setAlteracaoColeta(false);
		}
		
		getGenericDao().checkExitencia(LinhaPesquisa.class, idLinhaPequisa);
		
		obj = getGenericDao().findByPrimaryKey(LinhaPesquisa.class, idLinhaPequisa);
		
		if(ValidatorUtil.isEmpty(obj.getAreaConcentracaoPrograma())) 
			obj.setAreaConcentracaoPrograma(new AreaConcentracaoPrograma());
		
		return redirect(CADASTRAR);
	}
	
	/**
	 * Cancela a alteração de uma linha de pesquisa
	 * @return
	 * @throws DAOException 
	 */
	public String cancelarAlterar() throws DAOException{
		finalizarOperacao();
		return redirect(entrarManutencaoLinhaPesquisa());
	}
	
	/**
	 * Responsável por remover uma linha de pesquisa
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws ContentNotFoundException 
	 * @throws NegocioException 
	 */
	public String remover() throws DAOException, ContentNotFoundException, NegocioException{
		checkTransacao(TRANSACAO);
		
		long idLinhaPequisa = getParameterLong("id_linha_pesquisa");
		getGenericDao().checkExitencia(LinhaPesquisa.class, idLinhaPequisa);
		
		obj = getGenericDao().findByPrimaryKey(LinhaPesquisa.class, idLinhaPequisa);
		
		processador.remover(obj);
		
		linhasPesquisa.remove(obj);
		
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Linha de Pequisa");
		
		return consultar();
	}
	
	/**
	 * Responsável por voltar para a página de listagem
	 * 
	 * @return
	 */
	public String voltarListagem() {
		obj = new LinhaPesquisa();
		return LISTAGEM;
	}
	
	/**
	 * Retorna um combo com as áreas de concentração do programa
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllAreasConcentracaoCombo() throws Exception{
		List<AreaConcentracaoPrograma> areas = getDao(AreaConcentracaoProgramaDao.class).findGeral(getProgramaAtual().getId(), 0);
		
		if(!isEmpty(obj.getAreaConcentracaoPrograma()) && !areas.contains(obj.getAreaConcentracaoPrograma()))
			areas.add(obj.getAreaConcentracaoPrograma());
		
		return toSelectItens(areas, "id", "nome");
	}
	
	/**
	 * Verifica se o programa é em rede
	 * 
	 * @return
	 */
	public boolean isProgramaRede(){
		return getDadosAcesso().isProgramaRede();
	}
		
	public boolean isCheckLinhaPesquisa() {
		return checkLinhaPesquisa;
	}

	public void setCheckLinhaPesquisa(boolean checkLinhaPesquisa) {
		this.checkLinhaPesquisa = checkLinhaPesquisa;
	}

	public boolean isCheckAreaConcentracao() {
		return checkAreaConcentracao;
	}

	public void setCheckAreaConcentracao(boolean checkAreaConcentracao) {
		this.checkAreaConcentracao = checkAreaConcentracao;
	}

	public List<LinhaPesquisa> getLinhasPesquisa() {
		return linhasPesquisa;
	}

	public void setLinhasPesquisa(List<LinhaPesquisa> linhasPesquisa) {
		this.linhasPesquisa = linhasPesquisa;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public String getNomeLinha() {
		return nomeLinha;
	}

	public void setNomeLinha(String nomeLinha) {
		this.nomeLinha = nomeLinha;
	}

	public String getNomeArea() {
		return nomeArea;
	}

	public void setNomeArea(String nomeArea) {
		this.nomeArea = nomeArea;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public boolean isCheckSomenteLinhasAtivas() {
		return checkSomenteLinhasAtivas;
	}
	
	public void setCheckSomenteLinhasAtivas(boolean checkSomenteLinhasAtivas) {
		this.checkSomenteLinhasAtivas = checkSomenteLinhasAtivas;
	}
	private void setIsProgramaAtivo() {
		this.isProgramaAtivo = getProgramaAtual().getSituacaoPrograma().getTipoSituacao().getId() != TipoSituacao.DESATIVADO;
	}
	
	public boolean isProgramaAtivo() {
		return isProgramaAtivo;
	}
}