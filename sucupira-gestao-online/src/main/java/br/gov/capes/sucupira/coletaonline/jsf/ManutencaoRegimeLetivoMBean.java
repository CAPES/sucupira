package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.ListDataModel;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.Transient;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.RegimeLetivoDao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Managedbean que controla a manutenção do regime letivo
 * 
 * @author Daniel Cunha, Jusabe Samuel
 *
 */

@Named
@SessionScoped
public class ManutencaoRegimeLetivoMBean extends SucupiraMBean<TipoRegimeLetivo>{
	
	/** Páginas e transação */
	private final static String TRANSACAO_GERENCIAR = "coletaOnline.regimeLetivo.gerenciar";
	
	private static final String TRANSACAO_LISTAR_VISUALIZAR = "coletaOnline_regimeLetivo_listarVisualizar";
	
	public final static String INDEX = "/coleta_online/index";
	public final static String CADASTRO = "/coleta_online/regimeLetivo/formRegimeLetivo";
	public final static String LISTAGEM = "/coleta_online/regimeLetivo/listaRegimeLetivo";
	
	/** Represente as ocorrências de períodos no ano */
	@Transient
	private int qtdOcorrenciasAno;
	
	@Transient
	private String denominacaoSeletionada;
	
	/** Responsável por realizar as operações de persistência referentes ao Regime Letivo */
	@EJB
	private ProcessadorRegimeLetivo processadorRegimeLetivo;
	
	/** Responsável pelas consultas referentes ao regime letivo */
	@Inject
	private RegimeLetivoDao regimeLetivoDao;
	
	/** Indica os Regimes Letivos encontradas na consulta */
	private List<TipoRegimeLetivo> regimesLetivos;
	
	/**
	 * Limpa os dados do tipo do regime letivo
	 * 
	 * @return
	 */
	public String init(){
		checkTransacao(TRANSACAO_GERENCIAR);
		
		obj = new TipoRegimeLetivo();
		return CADASTRO;
	}
	
	/**
	 * Limpa os dados e direciona para o cadastro
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		iniciarOperacao();
		init();
		return CADASTRO;
	}
	
	/**
	 * Limpa os dados e direciona para alterar
	 * 
	 * @return
	 */
	public String preAlterar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		iniciarOperacao();
		init();
		obj = model.getRowData();
		return CADASTRO;
	}
	
	/**
	 * Responsável por persistir os dados do regime letivo
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String cadastrar() throws DAOException {
		checkTransacao(TRANSACAO_GERENCIAR);
		
		obj.setDenominacao(obj.getDenominacao().trim());
		
		if(!validate())
			return null;
		
		obj.setDataInicio(new Date());
		processadorRegimeLetivo.cadastrarRegimeLetivo(obj);
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Regime Letivo");
		finalizarOperacao();
		
		return INDEX;
	}
	
	/**
	 * Método responsável pelas alterações de dados referentes ao Regime Letivo
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String alterar() throws DAOException {
		checkTransacao(TRANSACAO_GERENCIAR);
		
		if(!validateAlterar())
			return null;
		
		processadorRegimeLetivo.alterar(obj);
		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Regime Letivo");
		finalizarOperacao();
		
		return LISTAGEM;
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDenominacao(), "Regime Letivo", lista);
		ValidatorUtil.validateRequired(obj.getQuantidadeOcorrenciasAnual(), "Quantidade de Períodos", lista);
		
		if(regimeLetivoDao.existeRegimebyNome(obj.getDenominacao(), obj.getId()))
			lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Regime Letivo");
		
		if(obj.getDescricao().replaceAll("\\n|\\r", "").length()>4000)
			ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Descrição", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validateAlterar(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDenominacao(), "Regime Letivo", lista);
		ValidatorUtil.validateRequired(obj.getQuantidadeOcorrenciasAnual(), "Quantidade de Períodos", lista);
		
		if(regimeLetivoDao.existeRegimebyNome(obj.getDenominacao(), obj.getId()))
			lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Regime Letivo");
		
		if(obj.getDescricao().replaceAll("\\n|\\r", "").length()>4000)
			ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Descrição", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}
	
	
	/**
	 * Responsável por carregar os dados do regime para visualização
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		long idRegimeLetivo = getParameterLong("idRegimeLetivo");
		
		obj = getGenericDao().findByPrimaryKey(TipoRegimeLetivo.class, idRegimeLetivo);
	}
	
	public void preencherListaRegimesLetivos() throws DAOException{
		regimesLetivos = regimeLetivoDao.getAll(TipoRegimeLetivo.class);
		
		model = new ListDataModel<TipoRegimeLetivo>(regimesLetivos);
	}
	
	/**
	 * Realiza a ativação ou desativação de uma Situação Discente
	 *  
	 * @throws DAOException 
	 */
	public void ativarDesativar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		obj = model.getRowData();
		
		if(obj.getDataFim() == null)
			obj.setDataFim(new Date());
		else
			obj.setDataFim(null);
		
		processadorRegimeLetivo.alterar(obj);
		
		if(obj.getDataFim() == null)
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Regime Letivo");
		else
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Regime Letivo");
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem
	 * 
	 * @return
	 */
	public String listar(){
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		return LISTAGEM;
	}

	public int getQtdPeriodos() {
		return qtdOcorrenciasAno;
	}

	public void setQtdPeriodos(int qtdPeriodos) {
		this.qtdOcorrenciasAno = qtdPeriodos;
	}

	public String getDenominacaoSeletionada() {
		return denominacaoSeletionada;
	}

	public void setDenominacaoSeletionada(String denominacaoSeletionada) {
		this.denominacaoSeletionada = denominacaoSeletionada;
	}

	public List<TipoRegimeLetivo> getRegimesLetivos() {
		return regimesLetivos;
	}

	public void setRegimesLetivos(List<TipoRegimeLetivo> regimesLetivos) {
		this.regimesLetivos = regimesLetivos;
	}
}
