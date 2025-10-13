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
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dao.PropostaDisciplinaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.AssociacaoCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaDisciplina;
import br.gov.capes.sucupira.pcn.dominio.TipoHistoricoCurso;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaDisciplina;

/**
 * MBean responsável pelas consultas gerais de propostas de Disciplina
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PropostaDisciplinasMBean extends AbstractPropostaMBean{
	
	private final static String PROPOSTA_DISCIPLINAS = "/public/proposta/propostaDisciplinas";
	
	/** Responsável pelas validações de regra de negócio de propostas de Disciplina */
	@EJB
	private ProcessadorPropostaDisciplina processador;
	
	/** Indica a disciplina a ser associada à proposta */
	private PropostaDisciplina disciplina;
	
	/** Indica se é uma operação de alteração de uma disciplina associada à proposta */
	private boolean alterarDisciplina;
	
	/** Indica a área de concentração a ser associada à disciplina */
	private PropostaAreaConcCurso area;
	/** identificador utilizado para verificar a mudança de nível na alteração da disciplina */
	private long idPropostaAlteracao;
	
	/**
	 * Construtor padrão
	 */
	public PropostaDisciplinasMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		disciplina = new PropostaDisciplina();
		disciplina.inicializaDados();
		
		area = new PropostaAreaConcCurso();
		area.setPropostaArea(new PropostaAreaConcentracao());
		
		idPropostaAlteracao = 0;
	}
	
	@Override
	public String iniciar() throws DAOException{
		reset();

		if(!isAtivo()){
			setAtivo(true);
			
			if(ValidatorUtil.isEmpty(proposta.getDisciplinas()))
				proposta.setDisciplinas(new ArrayList<PropostaDisciplina>());
		}
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(PROPOSTA_DISCIPLINAS);
		
		carregarDadosListagem();
		carregarPropostaCursos();
		
		alterarDisciplina = false;
		
		return redirect(PROPOSTA_DISCIPLINAS);
	}
	
	/**
	 * Método que carrega as propostasCurso associadas a proposta
	 */
	private void carregarPropostaCursos() {
		proposta.setPropostasCurso(getDao(PropostaProgramaDao.class).findPropostasCurso(proposta.getId()));
		for(PropostaCurso curso : proposta.getPropostasCurso()){
			curso.setTipo(new TipoHistoricoCurso(curso.getTipoHistorico()));
			if(curso.getTipo().isDesmembramentoCurso() || curso.getTipo().isFusaoCurso()){
				curso.setAssociacoesCurso(getGenericDao().findByField(AssociacaoCurso.class, "propostaCurso.id", curso.getId()));
			}
		}
	}
	
	/**
	 * Método que realiza a chamada a consulta de disciplina para popular a listagem
	 */
	@Override
	public void carregarDadosListagem() {
		proposta.setDisciplinas(getDao(PropostaDisciplinaDao.class).findByProposta(proposta.getId(), getPaginacao()));
	}
	
	/**
	 * Responsável por selecionar o grau da disciplina
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void selecionaGrau(AjaxBehaviorEvent e) throws DAOException{
		area = new PropostaAreaConcCurso();
		area.setPropostaArea(new PropostaAreaConcentracao());
		
		for(PropostaCurso curso : proposta.getPropostasCurso()){
			if(disciplina.getPropostaCurso().equals(curso)){
				disciplina.setPropostaCurso(CloneUtil.clone(curso));
				return;
			}
		}
		disciplina.setPropostaCurso(new PropostaCurso());
		disciplina.getPropostaCurso().inicializaDados();
	}
	
	/**
	 * Listener executado no momento da seleção do grau na alteração da disciplina
	 */
	public void selecionaGrauAlteracao(AjaxBehaviorEvent e) throws DAOException{
		
		if(ValidatorUtil.isEmpty(disciplina.getAreasDisciplinaRemovidas()))
				disciplina.setAreasDisciplinaRemovidas(new ArrayList<PropostaAreaConcDisciplina>());
		
		if(disciplina.getPropostaCurso().getId() != idPropostaAlteracao){
			disciplina.getAreasDisciplinaRemovidas().addAll(disciplina.getAreasDisciplina());
			disciplina.setAreasDisciplina(new ArrayList<PropostaAreaConcDisciplina>());
		}
		
		selecionaGrau(e);
		idPropostaAlteracao = disciplina.getPropostaCurso().getId();
	}
	
	
	/**
	 * Responsável por associar uma área de concentração à disciplina
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void adicionarArea(AjaxBehaviorEvent e) throws DAOException{
		erros = new ListaMensagens();
		
		if(ValidatorUtil.isEmpty(area)){
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Área de Concentração");
			addMensagensAjax(erros, e.getComponent().getClientId());
			return;
		}
		
		if(ValidatorUtil.isEmpty(disciplina.getAreasDisciplina()))
			disciplina.setAreasDisciplina(new ArrayList<PropostaAreaConcDisciplina>());
			
		for(PropostaAreaConcDisciplina a : disciplina.getAreasDisciplina()){
			if(a.getAreaConcCurso().equals(area)){
				erros.addErro("Esta área de concentração já foi adicionada.");
				addMensagensAjax(erros, e.getComponent().getClientId());
				return;
			}
		}
		
		PropostaAreaConcDisciplina areaDisciplina = new PropostaAreaConcDisciplina();
		areaDisciplina.setPropostaDisciplina(disciplina);
		areaDisciplina.setAreaConcCurso(getGenericDao().findByPrimaryKey(area));
		areaDisciplina.setPropostaCurso(disciplina.getPropostaCurso());
		
		disciplina.getAreasDisciplina().add(areaDisciplina);
		
		area = new PropostaAreaConcCurso();
	}
	
	/**
	 * Responsável por desassociar uma área de concentração da disciplina
	 * 
	 * @param area
	 */
	public String removerArea(PropostaAreaConcDisciplina area){
		
		int index = getParameterInt("index");
		
		if(!ValidatorUtil.isEmpty(disciplina.getAreasDisciplina())){
			if(area.getId()>0){
				disciplina.getAreasDisciplina().remove(area);
				
				if(ValidatorUtil.isEmpty(disciplina.getAreasDisciplinaRemovidas()))
					disciplina.setAreasDisciplinaRemovidas(new ArrayList<PropostaAreaConcDisciplina>());
				
				disciplina.getAreasDisciplinaRemovidas().add(area);
			}else{
				if(disciplina.getAreasDisciplina().size()>index)
					disciplina.getAreasDisciplina().remove(index);
			}
		}
		
		return redirect(PROPOSTA_DISCIPLINAS);
	}
	
	/**
	 * Valida os dados obrigatórios da disciplina
	 * 
	 * @return
	 */
	private boolean validaDisciplina(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(disciplina.getNome(), "Nome", erros);
		ValidatorUtil.validateRequired(disciplina.getPropostaCurso(), "Nível", erros);
		ValidatorUtil.validateRequired(disciplina.getCreditos(), "Créditos", erros);
		ValidatorUtil.validateRequired(disciplina.getEmenta(), "Ementa", erros);
		ValidatorUtil.validateRequired(disciplina.getBibliografia(), "Bibliografia", erros);
		
		if(disciplina.isObrigatorio())
			ValidatorUtil.validateRequired(disciplina.getAreasDisciplina(), "Área de Concentração", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		for(PropostaDisciplina d : proposta.getDisciplinas()){
			if(disciplina.getPropostaCurso().equals(d.getPropostaCurso()) &&
			   disciplina.getNome().equals(d.getNome()) && disciplina.getId()!= d.getId()){
				erros.addErro("Esta disciplina já foi adicionada.");
				addMensagens(erros);
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Responsável por adicionar uma disciplina à proposta
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String adicionarDisciplina() throws DAOException{
		if(!validaDisciplina())
			return redirect(PROPOSTA_DISCIPLINAS);
		
		try{

			if(!disciplina.isObrigatorio()){
				if(!ValidatorUtil.isEmpty(disciplina.getAreasDisciplina())){
					List<PropostaAreaConcDisciplina> areas = disciplina.getAreasDisciplina();
					
					if(ValidatorUtil.isEmpty(disciplina.getAreasDisciplinaRemovidas()))
						disciplina.setAreasDisciplinaRemovidas(new ArrayList<PropostaAreaConcDisciplina>());
					
					disciplina.getAreasDisciplinaRemovidas().addAll(areas);
				}
				disciplina.setAreasDisciplina(new ArrayList<PropostaAreaConcDisciplina>());
			}
			
			processador.cadastrarAlterarDisciplina(disciplina);
			if(alterarDisciplina)
				addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO,"Disciplina");
			else
				addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO,"Disciplina");
			
		}catch(NegocioException ne){
			addMensagens(ne.getListaMensagens());
			return null;
		}
		
		disciplina = new PropostaDisciplina();
		disciplina.inicializaDados();
		
		alterarDisciplina = false;
		
		idPropostaAlteracao = 0;
		
		carregarDadosListagem();
		
		return redirect(PROPOSTA_DISCIPLINAS);
	}
	
	/**
	 * Responsável por atualizar uma disciplina já adicionada
	 * 
	 * @param d
	 * @throws DAOException 
	 */
	public String atualizarDisciplina(PropostaDisciplina d) throws DAOException{
		alterarDisciplina = true;
		
		disciplina = CloneUtil.cloneCloneable(d);
		
		idPropostaAlteracao = disciplina.getPropostaCurso().getId();
		
		return null;
	}
	
	/**
	 * Responsável por remover uma disciplina já adicionada
	 * 
	 * @param d
	 * @throws DAOException 
	 */
	public String removerDisciplina(PropostaDisciplina d) throws DAOException{
		processador.removerDisciplina(d);
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Disciplina");
		cancelarAtualizarDisciplina();
		alterarDisciplina = false;
		carregarDadosListagem();
		return redirect(PROPOSTA_DISCIPLINAS);
	}
	
	/**
	 * Responsável por cancelar a atualização de uma disciplina já adicionada
	 */
	public void cancelarAtualizarDisciplina(){
		alterarDisciplina = false;
		disciplina = new PropostaDisciplina();
		disciplina.inicializaDados();
		idPropostaAlteracao = 0;
	}
	
	@Override
	public ListaMensagens validate() throws ArqException{
		erros = new ListaMensagens();
		
		if(getGenericDao().countByField(PropostaDisciplina.class, "propostaCurso.propostaPrograma.id", proposta.getId())==0)
			erros.addErro("É necessário informar pelo menos uma disciplina.");

		return erros;
	}
	
	@Override
	public String cadastrar() throws ArqException{
		try {
			processador.cadastrar(proposta);
			
			return redirect(PROPOSTA_DISCIPLINAS);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por visualizar uma disciplina associada à proposta
	 */
	public void visualizar(PropostaDisciplina propostaDisciplina){
		this.disciplina = propostaDisciplina;
	}
	
	/**
	 * Responsável por recuperar os possíveis níveis das disciplinas
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getNiveis() throws Exception{
		return toSelectItens(proposta.getPropostasCurso(), "id", "grauAcademico.nome");
	}
	
	/**
	 * Responsável por recuperar as áreas de concentração do curso já selecionado
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getAreas() throws Exception{
		return toSelectItens(getGenericDao().findByField(PropostaAreaConcCurso.class, 
				"propostaCurso.id", disciplina.getPropostaCurso().getId()), "id", "propostaArea.nome");
	}
	
	/**
	 * Responsável por calcular e retornar a carga horária de uma disciplina
	 * 
	 * @return
	 */
	public long getCargaHoraria(){
		return disciplina.getCreditos() * disciplina.getPropostaCurso().getQtdEquivalencia();
	}

	@Override
	public String getTitulo(){
		return "Disciplinas";
	}
	
	/**
	 * Método responsável pela descrição do botão de adição
	 * 
	 * @return
	 */
	public String getDescricaoBotaoAdd() {
		if(alterarDisciplina)
			return "Atualizar Disciplina";
		else
			return "Inserir Disciplina";
	}

	public PropostaDisciplina getDisciplina() {
		return disciplina;
	}

	public void setDisciplina(PropostaDisciplina disciplina) {
		this.disciplina = disciplina;
	}

	public boolean isAlterarDisciplina() {
		return alterarDisciplina;
	}

	public void setAlterarDisciplina(boolean alterarDisciplina) {
		this.alterarDisciplina = alterarDisciplina;
	}

	public PropostaAreaConcCurso getArea() {
		return area;
	}

	public void setArea(PropostaAreaConcCurso area) {
		this.area = area;
	}

	public long getIdPropostaAlteracao() {
		return idPropostaAlteracao;
	}

	public void setIdPropostaAlteracao(long idPropostaAlteracao) {
		this.idPropostaAlteracao = idPropostaAlteracao;
	}

}
