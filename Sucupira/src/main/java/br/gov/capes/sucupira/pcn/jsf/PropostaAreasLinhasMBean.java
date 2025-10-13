package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dao.PropostaAreaConcentracaoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaLinhaPesquisaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaLinhaPesquisa;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorAreaLinha;

/**
 * MBean responsável pelas propostas de áreas de concentração associados a linhas de pesquisa
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PropostaAreasLinhasMBean extends AbstractPropostaMBean{
	
	private final static String PROPOSTA_AREAS_LINHAS = "/public/proposta/propostaAreasLinhas";
	
	/** Responsável pelas validações de regra de negócio referente a área de pesquisa
	 * associado a linha de pesquisa */
	@EJB
	private ProcessadorAreaLinha processador;
	
	/** Indica a área de concentração a ser associada a proposta */
	private PropostaAreaConcentracao area;
	
	/** Indica a linha de pesquisa a ser associada a proposta */
	private PropostaLinhaPesquisa linha;
	
	/** Indica se é uma operação de alteração de uma área de concentração associada a proposta */
	private boolean alterarArea;
	
	/**Indica se é uma operação de alteração de uma linha de pesquisa associada a proposta */
	private boolean alterarLinha;
	
	/**
	 * Construtor padrão
	 */
	public PropostaAreasLinhasMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		area = new PropostaAreaConcentracao();
		linha = new PropostaLinhaPesquisa();
		linha.inicializaDados();
	}
	
	@Override
	public String iniciar() throws DAOException{
		if(!isAtivo()){
			setAtivo(true);
		}

		reset();
		
		carregarAreas();
		carregarLinhas();
		
		alterarArea = false;
		alterarLinha = false;
		
		return redirect(PROPOSTA_AREAS_LINHAS);
	}
	
	/**
	 * Valida os dados obrigatórios da área de concentração
	 * 
	 * @return
	 */
	private boolean validaArea(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(area.getNome(), "Nome da Área de Concentração", erros);
		ValidatorUtil.validateRequired(area.getDescricao(), "Descrição da Área de Concentração", erros);
		ValidatorUtil.validateMaxCaracteres(area.getDescricao(), 4000, "Descrição da Área de Concentração", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}

		return true;
	}
	
	/**
	 * Responsável por adicionar uma área de concentração
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String adicionarArea() throws DAOException{
		if(!validaArea())
			return null;
		
		area.setPropostaPrograma(proposta);
		area.setDsUsuarioUltimaAlteracao(proposta.getDsUsuarioUltimaAlteracao());
		
		try{
			
			String mensagem = null;
			
			if(area.getId()>0)
				mensagem =  MensagensArquitetura.ALTERADO_COM_SUCESSO;
			else
				mensagem =  MensagensArquitetura.CADASTRADO_COM_SUCESSO;
			
			processador.cadastrarAlterarArea(area);
			addMensagemInformacao(mensagem, "Área de Concentração");
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
		
		area = new PropostaAreaConcentracao();
		
		alterarArea = false;
		
		carregarAreas();
		carregarLinhas();
		return redirect(PROPOSTA_AREAS_LINHAS);
	}
	
	/**
	 * Carrega os dados das áreas de concentração
	 * 
	 * @throws DAOException
	 */
	private void carregarAreas() throws DAOException{
		proposta.setAreas(getDao(PropostaAreaConcentracaoDao.class).findAreasByProposta(proposta.getId()));
	}
	
	/**
	 * Carrega os dados das linhas de pesquisas
	 * 
	 * @throws DAOException
	 */
	private void carregarLinhas() throws DAOException{
		proposta.setLinhas(getDao(PropostaLinhaPesquisaDao.class).findLinhasPesquisaByProposta(proposta.getId()));
	}
	
	/**
	 * Responsável por atualizar uma área de concentração já adicionada
	 * 
	 * @param a
	 */
	public void atualizarArea(PropostaAreaConcentracao a){
		alterarArea = true;
		
		area = CloneUtil.clone(a);
	}
	
	/**
	 * Responsável por remover uma área de concentração já adicionada
	 * 
	 * @param a
	 * @throws DAOException 
	 */
	public String removerArea(PropostaAreaConcentracao a) throws DAOException{
		erros = new ListaMensagens();
		
		try {
			processador.removerArea(a);
			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Área de Concentração");
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
		
		carregarAreas();
		
		alterarArea = false;
		cancelarAtualizarArea();
		return redirect(PROPOSTA_AREAS_LINHAS);
		
	}
	
	/**
	 * Responsável por cancelar a atualização de uma área de concentração já adicionada
	 */
	public void cancelarAtualizarArea(){
		alterarArea = false;
		area = new PropostaAreaConcentracao();
	}
	
	/**
	 * Valida os dados obrigatórios da linha de pesquisa
	 * 
	 * @return
	 */
	private boolean validaLinha(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(linha.getNome(), "Nome da Linha de Pesquisa", erros);
		ValidatorUtil.validateRequired(linha.getAreaConcentracao(), "Área de Concentração da Linha de Pesquisa", erros);
		ValidatorUtil.validateRequired(linha.getDescricao(), "Descrição da Linha de Pesquisa", erros);
		ValidatorUtil.validateMaxCaracteres(linha.getDescricao(), 4000, "Descrição da Linha de Pesquisa", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Responsável por adicionar uma linha de pesquisa
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String adicionarLinha() throws DAOException{
		if(!validaLinha())
			return null;
		
		linha.setPropostaPrograma(proposta);

		try{
			String mensagem = null;
			
			if(linha.getId()>0)
				mensagem =  "Linha de Pesquisa foi alterado(a) com sucesso.";
			else
				mensagem =  "Linha de Pesquisa foi cadastrado(a) com sucesso.";
			
			processador.cadastrarAlterarLinha(linha);
			addMensagemInformacao(mensagem);
			
		}catch(NegocioException ne){
			
			ListaMensagens lmsg = new ListaMensagens();
			lmsg.addAllErro(ne.getListaMensagens().getMensagens());
			addMensagens(lmsg);
			return null;
			
		}
		
		linha = new PropostaLinhaPesquisa();
		linha.inicializaDados();
		
		alterarLinha = false;
		
		carregarLinhas();
		return null;
	}
	
	/**
	 * Responsável por atualizar uma linha de pesquisa já adicionada
	 * 
	 * @param l
	 */
	public void atualizarLinha(PropostaLinhaPesquisa l){
		alterarLinha = true;
		
		linha = CloneUtil.clone(l);
	}
	
	/**
	 * Responsável por remover uma linha de pesquisa já adicionada
	 * 
	 * @param l
	 * @throws DAOException 
	 */
	public String removerLinha(PropostaLinhaPesquisa l) throws DAOException{
		erros = new ListaMensagens();
		
		try {
			processador.removerLinha(l);
			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Linha de Pesquisa");
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
		
		carregarLinhas();
		
		alterarArea = false;
		cancelarAtualizarArea();
		return redirect(PROPOSTA_AREAS_LINHAS);
	}
	
	/**
	 * Responsável por cancelar a atualização de uma linha de pesquisa já adicionada
	 */
	public void cancelarAtualizarLinha(){
		alterarLinha = false;
		linha = new PropostaLinhaPesquisa();
		linha.inicializaDados();
	}
	
	@Override
	public ListaMensagens validate() throws ArqException{
		erros = new ListaMensagens();
		
		if(getGenericDao().countByField(PropostaAreaConcentracao.class, "propostaPrograma.id", proposta.getId()) == 0)
			erros.addErro("É necessário informar pelo menos uma área de concentração.");
		
		if(getGenericDao().countByField(PropostaLinhaPesquisa.class, "propostaPrograma.id", proposta.getId()) == 0)
			erros.addErro("É necessário informar pelo menos uma linha de pesquisa.");
		
		return erros;
	}
	
	@Override
	public String cadastrar() throws ArqException{
		try {
			processador.cadastrar(proposta);
			
			return redirect(PROPOSTA_AREAS_LINHAS);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por visualizar uma área ou linha de pesquisa
	 */
	public void visualizar(Object areaLinha){
		if(areaLinha instanceof PropostaAreaConcentracao){
			area = (PropostaAreaConcentracao)areaLinha;
			linha = new PropostaLinhaPesquisa();
		}
		else if(areaLinha instanceof PropostaLinhaPesquisa){
			linha = (PropostaLinhaPesquisa)areaLinha;
			area = new PropostaAreaConcentracao();
		}
		else
			return;
	}
	
	/**
	 * Recupera todas as áreas de concentração inseridas até o momento
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getAreasConcentracao() throws Exception{
		if(!ValidatorUtil.isEmpty(proposta.getAreas()))
			return toSelectItens(proposta.getAreas(), "id", "nome");
		else
			return toSelectItens(new ArrayList<PropostaAreaConcentracao>(), "id", "nome");
	}

	@Override
	public String getTitulo(){
		return "Áreas de Concentração e Linhas de Pesquisa";
	}
	
	/**
	 * Método responsável pela descrição de área de concentração
	 * 
	 * @return
	 */
	public String getDescricaoBotaoArea() {
		if(alterarArea)
			return "Atualizar Área";
		else
			return "Inserir Área";
	}
	
	/**
	 * Método responsável pela descrição de linha de pesquisa
	 * 
	 * @return
	 */
	public String getDescricaoBotaoLinha() {
		if(alterarLinha)
			return "Atualizar Linha";
		else
			return "Inserir Linha";
	}

	public void setArea(PropostaAreaConcentracao area) {
		this.area = area;
	}

	public PropostaLinhaPesquisa getLinha() {
		return linha;
	}

	public void setLinha(PropostaLinhaPesquisa linha) {
		this.linha = linha;
	}

	public List<PropostaAreaConcentracao> getAreas() {
		return proposta.getAreas();
	}

	public List<PropostaLinhaPesquisa> getLinhas() {
		return proposta.getLinhas();
	}

	public boolean isAlterarArea() {
		return alterarArea;
	}

	public void setAlterarArea(boolean alterarArea) {
		this.alterarArea = alterarArea;
	}

	public boolean isAlterarLinha() {
		return alterarLinha;
	}

	public void setAlterarLinha(boolean alterarLinha) {
		this.alterarLinha = alterarLinha;
	}

	public PropostaAreaConcentracao getArea() {
		return area;
	}

}