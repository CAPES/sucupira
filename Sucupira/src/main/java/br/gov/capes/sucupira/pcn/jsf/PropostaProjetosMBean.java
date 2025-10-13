package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dao.PropostaDocenteDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProjetoPesquisaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocenteProjeto;
import br.gov.capes.sucupira.pcn.dominio.PropostaLinhaPesquisa;
import br.gov.capes.sucupira.pcn.dominio.PropostaProjetoPesquisa;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaProjeto;

/**
 * MBean responsável pelas consultas gerais referentes as propostas de projeto
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PropostaProjetosMBean extends AbstractPropostaMBean{
	
	private final static String PROPOSTA_PROJETOS = "/public/proposta/propostaProjetos";
	
	/** Responsável pelas validações de regra de negócio referentes a proposta de projeto */
	@EJB
	private ProcessadorPropostaProjeto processador;
	
	/** Indica o projeto de pesquisa a ser associado à proposta */
	private PropostaProjetoPesquisa projeto;
	
	/** Indica um docente associado à proposta */
	private PropostaDocente docente;
	
	/** Indica se é uma operação de alteração de um projeto de pesquisa associado à proposta */
	private boolean alterarProjeto;
	
	/**
	 * Construtor padrão
	 */
	public PropostaProjetosMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		projeto = new PropostaProjetoPesquisa();
		projeto.inicializaDados();
		
		docente = new PropostaDocente();
		docente.inicializaDados();
	}

	@Override
	public String iniciar(){
		reset();

		if(!isAtivo()){
			setAtivo(true);
			
			if(ValidatorUtil.isEmpty(proposta.getProjetos()))
				proposta.setProjetos(new ArrayList<PropostaProjetoPesquisa>());
		}
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(PROPOSTA_PROJETOS);
		
		carregarDocentes();
		carregarDadosListagem();
		carregarLinhas();
		
		alterarProjeto = false;
		
		return redirect(PROPOSTA_PROJETOS);
	}
	/**
	 * Método responsável em carregar os dados referente aos Docentes
	 */
	private void carregarDocentes(){
		proposta.setDocentes(getDao(PropostaDocenteDao.class).findDocentesByPropostaPrograma(proposta.getId()));
	}
	
	/**
	 * Método responsável por carregar os dados referente a linhas de pesquisa
	 */
	private void carregarLinhas() {
		/* Carrega os dados das linhas de pesquisas. */
		try{
			proposta.setLinhas(getGenericDao().findByField(PropostaLinhaPesquisa.class, "propostaPrograma.id", proposta.getId()));
		}catch(Exception e){
			proposta.setLinhas(new ArrayList<PropostaLinhaPesquisa>());
			e.printStackTrace();
		}
	}
	
	@Override
	public void carregarDadosListagem(){
		proposta.setProjetos(getDao(PropostaProjetoPesquisaDao.class).findByProposta(proposta.getId(), getPaginacao()));
	}
	
	/**
	 * Valida os dados do docente adicionado ao projeto
	 * 
	 * @return
	 */
	private boolean validaDocente(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(docente, "Docente", erros);
		
		for(PropostaDocenteProjeto dp : projeto.getDocentes()){
			if(dp.getPropostaDocente().getId() == docente.getId()){
				erros.addErro("Este docente já foi adicionado.");
				break;
			}
		}
		
		return erros.isEmpty();
	}
	
	/**
	 * Responsável por adicionar um docente ao projeto de pesquisa
	 * 
	 * @param e
	 * @return
	 * @throws DAOException
	 */
	public void adicionarDocente(AjaxBehaviorEvent e) throws DAOException{
		if(!validaDocente()){
			addMensagensAjax(erros, e.getComponent().getClientId());
			return;
		}
		
		PropostaDocenteProjeto dp = new PropostaDocenteProjeto();
		dp.setPropostaDocente(getGenericDao().findByPrimaryKey(docente));
		dp.setPropostaPrograma(proposta);
		
		if(ValidatorUtil.isEmpty(projeto.getDocentes()))
			projeto.setDocentes(new ArrayList<PropostaDocenteProjeto>());
		
		projeto.getDocentes().add(dp);
		
		docente = new PropostaDocente();
		docente.inicializaDados();
	}
	
	/**
	 * Responsável por remover um docente do projeto de pesquisa
	 */
	public void removerDocente(PropostaDocenteProjeto dp){
		if(!ValidatorUtil.isEmpty(projeto.getDocentes())){
			if(ValidatorUtil.isEmpty(projeto.getDocentesRemovidos()))
				projeto.setDocentesRemovidos(new ArrayList<PropostaDocenteProjeto>());
			
			if(dp.getId() != 0) {
				projeto.getDocentes().remove(dp);
				projeto.getDocentesRemovidos().add(dp);
			} else {
				for(int i=0; i < projeto.getDocentes().size(); i++) {
					if(projeto.getDocentes().get(i).getPropostaDocente().equals(dp.getPropostaDocente())) {
						projeto.getDocentes().remove(i);
						break;
					}
				}
			}
		}
	}
	
	/**
	 * Valida os dados obrigatórios do projeto de pesquisa
	 * 
	 * @return
	 */
	private boolean validaProjeto(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(projeto.getNome(), "Nome", erros);
		ValidatorUtil.validateRequired(projeto.getPropostaLinha(), "Linha de Pesquisa", erros);
		ValidatorUtil.validateRequired(projeto.getInicio(), "Data de Início", erros);
		ValidatorUtil.validateRequired(projeto.getDescricao(), "Descrição", erros);
		
		if(ValidatorUtil.isEmpty(projeto.getDocentes()))
			erros.addErro("É necessário informar pelo menos um docente.");
		else{
			boolean existeResponsavel = false;
			for(PropostaDocenteProjeto dp : projeto.getDocentes()){
				if(dp.isResponsavel()){
					existeResponsavel = true;
					break;
				}
			}
			if(!existeResponsavel)
				erros.addErro("É necessário informar um responsável para o projeto de pesquisa.");
		}
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		for(PropostaProjetoPesquisa p : proposta.getProjetos()){
			if(p.getNome().toLowerCase().equals(projeto.getNome().toLowerCase())
				&& p.getPropostaLinha().equals(projeto.getPropostaLinha())
				&& CalendarUtil.equals(p.getInicio(), projeto.getInicio(), true)){
				if(!alterarProjeto){
					erros.addErro("Este projeto já foi adicionado.");
					addMensagens(erros);
					return false;
				}else{
					int index = proposta.getProjetos().indexOf(p);
					if(index >= 0)
						proposta.getProjetos().set(index, projeto);
					return true;
				}
			}
		}
		
		return true;
	}
	
	/**
	 * Responsável por adicionar um projeto de pesquisa à proposta
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String adicionarProjeto() throws DAOException{
		
		if(!validaProjeto())
			return redirect(PROPOSTA_PROJETOS);
		
		if (proposta.getLinhas().contains(projeto.getPropostaLinha()))
			projeto.setPropostaLinha(proposta.getLinhas().get(proposta.getLinhas().indexOf(projeto.getPropostaLinha())));
		
		projeto.setPropostaPrograma(proposta);
		
		String mensagem = null;
		
		if(projeto.getId()>0)
			mensagem =  MensagensArquitetura.ALTERADO_COM_SUCESSO;
		else
			mensagem =  MensagensArquitetura.CADASTRADO_COM_SUCESSO;
		
		processador.cadastrarProjeto(projeto);
		addMensagemInformacao(mensagem, "Projeto de Pesquisa");
		
		projeto = new PropostaProjetoPesquisa();
		projeto.inicializaDados();
		
		carregarDocentes();
		carregarLinhas();
		carregarDadosListagem();
		
		alterarProjeto = false;
		
		return redirect(PROPOSTA_PROJETOS);
	}
	
	/**
	 * Responsável por atualizar um projeto de pesquisa já adicionado
	 * 
	 * @param p
	 * @return
	 */
	public String atualizarProjeto(PropostaProjetoPesquisa p){
		alterarProjeto = true;
		
		projeto = CloneUtil.cloneCloneable(p);
		
		return null;
	}
	
	/**
	 * Responsável por remover um projeto de pesquisa já adicionado
	 * 
	 * @param p
	 * @throws DAOException 
	 */
	public void removerProjeto(PropostaProjetoPesquisa p) throws DAOException{
		processador.removerProjeto(p);
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Projeto de Pesquisa");
		
		alterarProjeto = false;
		
		carregarDocentes();
		carregarLinhas();
		carregarDadosListagem();
		
		cancelarAtualizarProjeto();
		
		return;
	}
	
	/**
	 * Responsável por cancelar a atualização de um projeto de pesquisa já adicionado
	 */
	public void cancelarAtualizarProjeto(){
		alterarProjeto = false;
		projeto = new PropostaProjetoPesquisa();
		projeto.inicializaDados();
	}
	
	@Override
	public ListaMensagens validate() throws ArqException{
		erros = new ListaMensagens();
		
		if(getGenericDao().countByField(PropostaProjetoPesquisa.class, "propostaPrograma.id", proposta.getId()) == 0)
			erros.addErro("É necessário informar pelo menos um projeto de pesquisa.");
		
		return erros;
	}
	
	@Override
	public String cadastrar() throws ArqException{
		try {
			processador.cadastrar(proposta);
			
			return redirect(PROPOSTA_PROJETOS);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por visualizar um projeto de pesquisa associado à proposta
	 */
	public void visualizar(PropostaProjetoPesquisa propostaProjeto){
		this.projeto = propostaProjeto;
	}
	
	/**
	 * Responsável por recuperar as linhas de pesquisa vinculadas à proposta.
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getLinhas() throws Exception{
		return toSelectItens(proposta.getLinhas(), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar os docentes vinculados à proposta
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getDocentes() throws Exception{
		return toSelectItens(proposta.getDocentes(), "id", "pessoa.nomeCpf");
	}

	@Override
	public String getTitulo(){
		return "Projetos de Pesquisa";
	}
	
	public String getDescricaoBotaoAdd() {
		if(alterarProjeto)
			return "Atualizar Projeto";
		else
			return "Inserir Projeto";
	}

	public PropostaProjetoPesquisa getProjeto() {
		return projeto;
	}

	public void setProjeto(PropostaProjetoPesquisa projeto) {
		this.projeto = projeto;
	}

	public PropostaDocente getDocente() {
		return docente;
	}

	public void setDocente(PropostaDocente docente) {
		this.docente = docente;
	}

	public boolean isAlterarProjeto() {
		return alterarProjeto;
	}

	public void setAlterarProjeto(boolean alterarProjeto) {
		this.alterarProjeto = alterarProjeto;
	}
	
}