package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAreaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAreaQuesitoDao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaQuesito;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorChancelaQuesitos;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por realizar a chancela dos quesitos e itens de uma ficha de avaliação.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class ChancelaQuesitosMBean extends SucupiraMBean<FichaAreaAvaliacao>{
	
	private final static String FORM = "/avaliacao/chancelaQuesitosItens/formChancela";
	
	private final static String LISTA = "/avaliacao/chancelaQuesitosItens/listaChancela";
	
	private final static String TRANSACAO = "gestaoCursosNovos.quesitosPesosCoordArea.chancelar";
	
	/** Responsável por validar os dados de CPF e Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas operações */
	@EJB
	private ProcessadorChancelaQuesitos processador;
	
	/** Indica a área de avaliação */
	private AreaAvaliacao area;
	
	/** Indica uma lista da fichas da área de avaliação */
	private List<FichaAreaAvaliacao> fichas;
	
	/** Indica uma lista de fichas da área de quesito */
	private List<FichaAreaQuesito> quesitosArea;
	
	/**
	 * Construtor padrão
	 */
	public ChancelaQuesitosMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new FichaAreaAvaliacao();
		area = new AreaAvaliacao();
		fichas = new ArrayList<FichaAreaAvaliacao>();
		quesitosArea = new ArrayList<FichaAreaQuesito>();
	}
	
	/**
	 * Responsável por redirecionar para a página do caso de uso
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String iniciar() throws DAOException{
		checkTransacao(TRANSACAO);
		
		reset();
		area = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
		
		return consultar();
	}
	
	/**
	 * Responsável por selecionar uma área de avaliação no qual o usuário é coordenador
	 * 
	 * @throws DAOException
	 */
	public void selecionaAreaAvaliacao(ValueChangeEvent e) throws DAOException{
		long idAreaAvaliacao = (Long)e.getNewValue();
		area = getGenericDao().findByPrimaryKey(AreaAvaliacao.class, idAreaAvaliacao);
		consultar();
	}
	
	/**
	 * Responsável por recuperar as fichas de avaliação de acordo com a área do coordenador
	 * 
	 * @return
	 * @throws DAOException
	 */
	private String consultar() throws DAOException{
		long tipoAvaliacao = getParameterLong("tipoAval");
		fichas = getDao(FichaAreaAvaliacaoDao.class).findCadastradasByArea(area.getId(), tipoAvaliacao);
		return redirect(LISTA);
	}
	
	public long getQtdChancelaPesos(int tipoAvaliacao) {
		reset();
		area = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
		fichas = getDao(FichaAreaAvaliacaoDao.class).findCadastradasByArea(area.getId(), tipoAvaliacao);
		return fichas.size();
		//return  getDao(FichaAreaAvaliacaoDao.class).findQtdCadastradasByArea(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId(), tipoAvaliacao);
	}
	/**
	 * Responsável por selecionar a ficha de avaliação que poderá se chancelada
	 * 
	 * @param fichaArea
	 * @return
	 */
	public String selecionaFicha(FichaAreaAvaliacao fichaArea){
		iniciarOperacao();
		
		obj = fichaArea;
		quesitosArea = getDao(FichaAreaQuesitoDao.class).findByFichaAvaliacao(obj.getId(), obj.getFicha().getId());
		
		return redirect(FORM);
	}
	
	/**
	 * Responsável por validar se foi informador o cpf e senha solicitados
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		confirm.validate(lista);
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Responsável por chancelar os pesos dos quesitos e itens
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String chancelar() throws NegocioException, DAOException{
		checkTransacao(TRANSACAO);
		
		if(!validate())
			return null;
		
		processador.chancelar(obj);
		
		addMensagemInformacao("A chancela dos pesos foi realizada com sucesso.");
		
		finalizarOperacao();
		
		return consultar();
	}
	
	/**
	 * Responsável por recusar os pesos dos quesitos e itens
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String recusar() throws NegocioException, DAOException{
		checkTransacao(TRANSACAO);

		if(!validate())
			return null;

		processador.recusar(obj);

		addMensagemInformacao("A chancela dos pesos foi recusada com sucesso.");

		finalizarOperacao();

		return consultar();
	}
	
	/**
	 * Responsável por voltar para a página das fichas de avaliação
	 * 
	 * @return
	 */
	public String voltar(){
		return redirect(LISTA);
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public List<FichaAreaAvaliacao> getFichas() {
		return fichas;
	}

	public void setFichas(List<FichaAreaAvaliacao> fichas) {
		this.fichas = fichas;
	}

	public List<FichaAreaQuesito> getQuesitosArea() {
		return quesitosArea;
	}

	public void setQuesitosArea(List<FichaAreaQuesito> quesitosArea) {
		this.quesitosArea = quesitosArea;
	}

}