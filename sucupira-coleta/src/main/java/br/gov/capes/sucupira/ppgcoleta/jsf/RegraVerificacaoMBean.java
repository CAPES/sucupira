package br.gov.capes.sucupira.ppgcoleta.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.ppgcoleta.dao.RegraCalendarioDao;
import br.gov.capes.sucupira.ppgcoleta.dao.RegraVerificacaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.RegraVerificacao;
import br.gov.capes.sucupira.ppgcoleta.negocio.ProcessadorRegraVerificacao;

/**
 * Bean responsável pelo CRUD das regras de verificação.
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
public class RegraVerificacaoMBean extends ProgramaIesMBean<RegraVerificacao>{
	
	/** Transação */
	private final static String TRANSACAO_GERENCIAR = "gestaoPlanejamento.regrasVerificacaoInformacoes.gerenciar";
	
	/** páginas para o CRUD */
	public final static String INDEX = "/gestao_planejamento/index";
	public final static String CADASTRO = "/gestao_planejamento/regraVerificacao/formRegraVerificacao";
	public final static String LISTAGEM = "/gestao_planejamento/regraVerificacao/listaRegraVerificacao";
	
	/** Responsável por persistir os dados de regra de verificação */
	@Inject
	private ProcessadorRegraVerificacao processador;
	
	/** Map com o retorno da execução do parâmetro */
	private HashMap<Integer, String> retornoOperacao;
	
	/** Lista de regras resultante da consulta */
	private List<RegraVerificacao> regras;
	
	/**
	 * Usados no filtro da busca das regras
	 */
	private boolean checkRegra, checkTipo, checkSituacao;
	private String nomeRegra;
	private Character tipoRegra;
	private int situacaoRegra;
	
	/** Indica os tipos de realização de consulta */
	private String nomeConsulta;
	private Character tipoConsulta;
	private Boolean situacaoConsulta;
	

	/**
	 * Inicializa as variáveis para o cadastro ou alteração
	 */
	private void init(){
		obj = new RegraVerificacao();

		retornoOperacao = new HashMap<Integer, String>();
		retornoOperacao.put(RegraVerificacao.VAZIO, " ");
	}
	
	/**
	 * Inicializa as variáveis para a consulta
	 */
	private void reset(){
		nomeRegra = "";
		tipoRegra = ' ';
		situacaoRegra = -1;
		
		nomeConsulta = null;
		tipoConsulta = null;
		situacaoConsulta = null;
		
		checkRegra = false;
		checkTipo = false;
		checkSituacao = false;
		
		regras = new ArrayList<RegraVerificacao>();
		model = new ListDataModel<RegraVerificacao>(regras);
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Método chamado tanto no cadastrar, como no alterar
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String cadastrar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		obj.setNome(obj.getNome().trim());
		
		if(!validate())
			return "";
		
		try {
			
			if(isAlterar()){
				processador.cadastrarAlterar(obj);
				addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Regra Verificação");
			}else{
				obj.setInAtivo(true);
				processador.cadastrarAlterar(obj);
				addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Regra Verificação");
			}
			finalizarOperacao();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
		
		return consultar();
	}
	
	/**
	 * Método responsável por iniciar a realização da consulta
	 * 
	 * @return
	 */
	public String preConsultar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		reset();
		return consultar();
	}
	
	/**
	 * Valida o início da consulta
	 * 
	 * @return
	 */
	public String consultar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		
		if(!validateConsulta())
			return "";
		
		nomeConsulta = null;
		tipoConsulta = null;
		situacaoConsulta = null;
		
		if(checkRegra)
			nomeConsulta = nomeRegra.trim();
		if(checkTipo)
			tipoConsulta = tipoRegra;
		if(checkSituacao)
			situacaoConsulta = (situacaoRegra == 1);
		
		carregarDadosListagem();
		
		if(regras.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}
		
		return LISTAGEM;
	}
	
	/**
	 * Método que carrega os dados da listagem na paginação
	 */
	@Override
	public void carregarDadosListagem(){
		checkTransacao(TRANSACAO_GERENCIAR);
		
		regras = getDao(RegraVerificacaoDao.class).findByNomeSituacaoTipo(nomeConsulta, situacaoConsulta, tipoConsulta, getPaginacao());
		model = new ListDataModel<RegraVerificacao>(regras);
	}
	
	/**
	 * Usado para validar os filtros da consulta
	 * 
	 * @return
	 */
	private boolean validateConsulta() {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkRegra)
			ValidatorUtil.validateRequiredFiltroBusca(nomeRegra, "Regra", lista);
		if(checkTipo){
			if(tipoRegra.equals('N'))
				lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Tipo da Regra");
		}
		if(checkSituacao){
			if(situacaoRegra == -1)
				lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Situação");
		}
		
		addMensagens(lista);
		return lista.isEmpty();
	}

	/**
	 * Responsável por cancelar uma alteração
	 * 
	 * @return
	 */
	public String cancelarAlterar(){
		return LISTAGEM;
	}
	
	/**
	 * Onde inicia o cadastro da regra
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		
		init();
		reset();
		iniciarOperacao();
		return CADASTRO;
	}
	
	/**
	 * Onde inicia a alteração da regra
	 * 
	 * @return
	 */
	public String preAlterar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		
		init();
		iniciarOperacao();
		
		obj = model.getRowData();
		
		return CADASTRO;
	}
	
	/**
	 * Chamado para visualização da regra
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		long idRegraVerificacao = getParameterLong("idRegraVerificacao");
		
		obj = getGenericDao().findByPrimaryKey(RegraVerificacao.class, idRegraVerificacao);
	}
	
	/**
	 * Responsável por verificar se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	private boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Regra", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getNome(), 255, "Regra", lista);
		ValidatorUtil.validateRequired(obj.getDescricao(), "Descrição", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Descrição", lista);
		ValidatorUtil.validateRequired(obj.getTxOperacao(), "Operação", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getTxOperacao(), 20000, "Operação", lista);
		ValidatorUtil.validateRequired(obj.getTipoRegra(), "Tipo da Regra", lista);
		
		if(lista.isEmpty() && (obj.getTxOperacao().toLowerCase().contains("insert") ||
				   obj.getTxOperacao().toLowerCase().matches("update"))){
			lista.addErro("Não é permitido comandos sql que não sejam do tipo SELECT.");
		}
		
		if(lista.isEmpty() && isAlterar()){
			//Verifica se a regra possui associação com algum calendário
			if(getDao(RegraCalendarioDao.class).isAssociadaCalendario(obj.getId()) && !obj.getTipoRegra().equals(RegraVerificacao.TIPO_ERRO))
				lista.addErro("A regra deve ser do tipo Erro, pois está associada a um calendário.");
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Ativa ou desativa uma regra de negócio
	 * 
	 * @throws DAOException
	 */
	public void ativarDesativar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		obj = model.getRowData();
		
		if(obj.isInAtivo()){
			//Verifica se a regra possui associação com algum calendário
			if(getDao(RegraCalendarioDao.class).isAssociadaCalendario(obj.getId())){
				addMensagemErro("A regra possui associação com um calendário.");
				return;
			}
		}
		
		obj.setInAtivo(!obj.isInAtivo());
		
		processador.ativarDesativar(obj);
		
		if(obj.isInAtivo())
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Regra de Verificação");
		else
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Regra de Verificação");
	}
	
	/**
	 * Recupera o combo com os tipo de regra possíveis
	 * 
	 * @return
	 */
	public List<SelectItem> getComboTipoRegra(){
		List<SelectItem> lista = new ArrayList<SelectItem>();
		SelectItem item = new SelectItem(RegraVerificacao.TIPO_AVISO, "Aviso");
		SelectItem item2 = new SelectItem(RegraVerificacao.TIPO_ERRO, "Erro");
		lista.add(item);
		lista.add(item2);
		return lista;
	}

	/**
	 * Recupera o combo com as situações possíveis para a regra
	 * 
	 * @return
	 */
	public List<SelectItem> getComboSituacao(){
		List<SelectItem> lista = new ArrayList<SelectItem>();
		SelectItem item = new SelectItem(1, "Ativo");
		SelectItem item2 = new SelectItem(0, "Inativo");
		lista.add(item);
		lista.add(item2);
		return lista;
	}
	
	/**
	 * Retorna o texto de ajuda para a operação
	 * 
	 * @return
	 */
	public String getTextoAjudaOperacao(){
		return "		O campo de operação deve conter scripts SQLs que definem as regras a serem utilizadas. " +
				"Caso o script informado possua parâmetros em sua estrutura, os mesmos devem ser circundados por aspas simples (') e começar com arroba (@)." +
				" Por exemplo, considere o código sql abaixo: "+
				"<br/><br/> SELECT * FROM tabela WHERE id_campo = '@idCampo' ";
	}
	
	public Character getTipoErro(){
		return RegraVerificacao.TIPO_ERRO;
	}
	
	public Character getTipoAviso(){
		return RegraVerificacao.TIPO_AVISO;
	}

	public List<RegraVerificacao> getRegras() {
		return regras;
	}

	public void setRegras(List<RegraVerificacao> regras) {
		this.regras = regras;
	}

	public HashMap<Integer, String> getRetornoOperacao() {
		return retornoOperacao;
	}

	public void setRetornoOperacao(HashMap<Integer, String> retornoOperacao) {
		this.retornoOperacao = retornoOperacao;
	}

	public boolean isCheckRegra() {
		return checkRegra;
	}

	public void setCheckRegra(boolean checkRegra) {
		this.checkRegra = checkRegra;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public String getNomeRegra() {
		return nomeRegra;
	}

	public void setNomeRegra(String nomeRegra) {
		this.nomeRegra = nomeRegra;
	}

	public Character getTipoRegra() {
		return tipoRegra;
	}

	public void setTipoRegra(Character tipoRegra) {
		this.tipoRegra = tipoRegra;
	}

	public int getSituacaoRegra() {
		return situacaoRegra;
	}

	public void setSituacaoRegra(int situacaoRegra) {
		this.situacaoRegra = situacaoRegra;
	}

}
