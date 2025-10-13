package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.TipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;
import br.gov.capes.sucupira.pcn.dao.PropostaAreaConcentracaoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.AssociacaoCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.TipoHistoricoCurso;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;

/**
 * MBean responsável pela consulta geral de propostas de curso
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PropostaCursosMBean extends AbstractPropostaMBean{
	
	private final static String PROPOSTA_CURSOS = "/public/proposta/propostaCursos";
	
	/** Responsável pelas validações de regra referentes a proposta de programa */
	@EJB
	private ProcessadorPropostaPrograma processador;
	
	/** Indica o curso a ser associado a proposta */
	private PropostaCurso curso;
	
	/** Indica a área de concentração a ser associada a um curso */
	private Map<PropostaCurso, PropostaAreaConcentracao> mapaArea;
	
	/**
	 * Construtor padrão
	 */
	public PropostaCursosMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		curso = new PropostaCurso();
		curso.inicializaDados();
		
		mapaArea = new HashMap<PropostaCurso, PropostaAreaConcentracao>();
	}
	

	/**
	 * Método que carrega as áreas de concentração associadas a proposta
	 */
	private void carregarAreas(){
		/* Carrega os dados das áreas de concentração. */
		proposta.setAreas(getDao(PropostaAreaConcentracaoDao.class).findAreasByProposta(proposta.getId()));
	}
	
	@Override
	public String iniciar(){
		if(!isAtivo()){
			setAtivo(true);
			
			reset();
			
			if(ValidatorUtil.isEmpty(proposta.getPropostasCurso()))
				proposta.setPropostasCurso(new ArrayList<PropostaCurso>());
		}
		carregarAreas();
		carregarPropostaCursos();
		
		if (ValidatorUtil.isNotEmpty(proposta.getPropostasCurso())) {
			for (PropostaCurso c : proposta.getPropostasCurso()) {
				if(ValidatorUtil.isEmpty(c.getTipoRegime()))
					c.setTipoRegime(new TipoRegimeLetivo());
				
				mapaArea.put(c, new PropostaAreaConcentracao());
			}
		}
		
		return redirect(PROPOSTA_CURSOS);
	}
	
	/**
	 * Método que carrega as Propostas de Curso associadas a proposta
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
	 * Responsável por associar uma área de concentração ao curso
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void adicionarArea(AjaxBehaviorEvent e) throws DAOException{
		Long idCurso = getParameterLong("cursoArea");
		
		erros = new ListaMensagens();
		
		PropostaCurso propostaCurso = new PropostaCurso();
		propostaCurso.setId(idCurso);
		
		if(ValidatorUtil.isEmpty(mapaArea.get(propostaCurso))){
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Área de Concentração");
			addMensagensAjax(erros, e.getComponent().getClientId());
			return;
		}
		
		for (PropostaCurso c : proposta.getPropostasCurso()) {
			if (c.getId() == idCurso) {
				if(ValidatorUtil.isEmpty(c.getAreas()))
					c.setAreasCurso(new ArrayList<PropostaAreaConcCurso>());
				
				for(PropostaAreaConcentracao a : c.getAreas()){
					if(a.equals(mapaArea.get(propostaCurso))){
						erros.addErro("Esta área de concentração já foi adicionada.");
						addMensagensAjax(erros, e.getComponent().getClientId());
						return;
					}
				}
				
				PropostaAreaConcCurso area = new PropostaAreaConcCurso();
				area.setPropostaArea(getGenericDao().findByPrimaryKey(mapaArea.get(propostaCurso)));
				
				c.getAreasCurso().add(area);
				
				break;
			}
		}
		
		mapaArea.put(propostaCurso, new PropostaAreaConcentracao());
	}
	
	/**
	 * Responsável por desassociar uma área de concentração do curso
	 * 
	 * @param area
	 */
	public void removerArea(PropostaAreaConcentracao area){
		Long idCurso = getParameterLong("cursoArea");
		
		PropostaCurso propostaCurso = new PropostaCurso();
		propostaCurso.setId(idCurso);
		
		for (PropostaCurso c : proposta.getPropostasCurso()) {
			if (c.equals(propostaCurso)) {
				for(int i = 0; i < c.getAreasCurso().size(); i++){
					if (c.getAreasCurso().get(i).getPropostaArea().equals(area)) {
						if(ValidatorUtil.isEmpty(c.getAreasCursoRemovidas()))
							c.setAreasCursoRemovidas(new ArrayList<PropostaAreaConcCurso>());
						c.getAreasCursoRemovidas().add(c.getAreasCurso().remove(i));
						break;
					}
				}
			}
		}
	}
	
	/**
	 * Valida os dados obrigatórios do curso
	 * 
	 * @return
	 */
	private boolean validaCurso(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(curso.getGrauAcademico(), "Nível", erros);
		ValidatorUtil.validateRequired(curso.getNomeCurso(), "Nome", erros);		
		ValidatorUtil.validateRequired(curso.getTipoRegime(), "Periodicidade da seleção", erros);
		
		if(!ValidatorUtil.isEmpty(curso.getNomeCurso())){
			if(StringUtil.containsIgnoreCase(curso.getNomeCurso(), "Mestrado")
				||StringUtil.containsIgnoreCase(curso.getNomeCurso(), "Doutorado")
				||StringUtil.containsIgnoreCase(curso.getNomeCurso(), "Programa")
				||StringUtil.containsIgnoreCase(curso.getNomeCurso(), "Pós-Graduação")
				||StringUtil.containsIgnoreCase(curso.getNomeCurso(), "Curso de")
				||StringUtil.containsIgnoreCase(curso.getNomeCurso(), "Programa de")
				||StringUtil.containsIgnoreCase(curso.getNomeCurso(), "Profissional")
				||StringUtil.containsIgnoreCase(curso.getNomeCurso(), "Acadêmico")
				||StringUtil.containsIgnoreCase(curso.getNomeCurso(), "Profissionalizante")
				||StringUtil.containsIgnoreCase(curso.getNomeCurso(), "Doutorado acadêmico em")
				||StringUtil.containsIgnoreCase(curso.getNomeCurso(), "Mestrado acadêmico em") ) {
					erros.addErro("Não são permitidas propostas que contenham como parte do nome as seguintes palavras: "
						+ "'Mestrado', 'Doutorado', 'Programa', 'Pós-Graduação', 'Curso de', 'Programa de', 'Profissional', 'Acadêmico'" 
						+ "'Profissionalizante', 'Doutorado acadêmico em', 'Mestrado acadêmico em'.");
					
			}
		}
		
		if(curso.getTipoRegime().getId() == TipoRegimeLetivo.OUTRO_NAO_INFORMADO){
			if(curso.getOutroTipoRegime() <= 0)
				erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Frequência");
		}
		
		ValidatorUtil.validateRequired(curso.getObjetivo(), "Objetivo do curso/perfil do profissional a ser formado", erros);
		ValidatorUtil.validateRequired(curso.getCreditoDisciplina(), "Créditos Disciplinas", erros);
		ValidatorUtil.validateRequired(curso.getVagasSelecao(), "Vagas por seleção", erros);
		ValidatorUtil.validateRequired(curso.getQtdEquivalencia(), "Equivalência hora/crédito", erros);
		
		if(ValidatorUtil.isEmpty(curso.getAreasCurso()))
			erros.addErro("É necessário informar pelo menos uma área de concentração.");
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Responsável por adicionar um curso
	 * 
	 * @return
	 * @throws ArqException 
	 */
	public String alterar(PropostaCurso c) throws ArqException{
		curso = CloneUtil.cloneCloneable(c);
		
		if(!validaCurso())
			return null;
		
		curso.setGrauAcademico(getGenericDao().findByPrimaryKey(curso.getGrauAcademico()));
		
		proposta.getPropostasCurso().set(proposta.getPropostasCurso().indexOf(curso), curso);
		
		curso = new PropostaCurso();
		curso.inicializaDados();
		
		return cadastrar();
	}
	
	/**
	 * Responsável por cancelar a atualização de um curso já adicionado
	 */
	public void cancelarAtualizarCurso(PropostaCurso c){
		mapaArea.put(c, new PropostaAreaConcentracao());
		
		curso = new PropostaCurso();
		curso.inicializaDados();
	}
	
	@Override
	public ListaMensagens validate() throws ArqException{
		erros = new ListaMensagens();
		
		proposta.setPropostasCurso(getDao(PropostaProgramaDao.class).findPropostasCurso(proposta.getId()));
		
		for(PropostaCurso curso : proposta.getPropostasCurso()){
			curso.setTipo(new TipoHistoricoCurso(curso.getTipoHistorico()));
			if(curso.getTipo().isDesmembramentoCurso() || curso.getTipo().isFusaoCurso())
				curso.setAssociacoesCurso(getGenericDao().findByField(AssociacaoCurso.class, "propostaCurso.id", curso.getId()));
		}
		
		if(!ValidatorUtil.isEmpty(proposta.getPropostasCurso())){
			for(PropostaCurso propostaCurso : proposta.getPropostasCurso()){
				ListaMensagens pendencias = new ListaMensagens();
				
				ValidatorUtil.validateRequired(propostaCurso.getGrauAcademico(), "Nível", pendencias);
				ValidatorUtil.validateRequired(propostaCurso.getNomeCurso(), "Nome", pendencias);
				
				ValidatorUtil.validateRequired(propostaCurso.getTipoRegime(), "Periodicidade da seleção", pendencias);
				
				if(ValidatorUtil.isEmpty(propostaCurso.getTipoRegime()) || propostaCurso.getTipoRegime().getId() == TipoRegimeLetivo.OUTRO_NAO_INFORMADO)
					ValidatorUtil.validateRequired(propostaCurso.getTipoRegime(), "Outra", pendencias);
				
				ValidatorUtil.validateRequired(propostaCurso.getObjetivo(), "Objetivo do curso/perfil do profissional a ser formado", pendencias);
				ValidatorUtil.validateRequired(propostaCurso.getCreditoDisciplina(), "Créditos Disciplinas", pendencias);
				ValidatorUtil.validateRequired(propostaCurso.getVagasSelecao(), "Vagas por seleção", pendencias);
				ValidatorUtil.validateRequired(propostaCurso.getQtdEquivalencia(), "Equivalência hora/crédito", pendencias);
				
				if(!ValidatorUtil.isEmpty(propostaCurso.getNomeCurso())){
					if(StringUtil.containsIgnoreCase(propostaCurso.getNomeCurso(), "Mestrado")
						||StringUtil.containsIgnoreCase(propostaCurso.getNomeCurso(), "Doutorado")
						||StringUtil.containsIgnoreCase(propostaCurso.getNomeCurso(), "Programa")
						||StringUtil.containsIgnoreCase(propostaCurso.getNomeCurso(), "Pós-Graduação")
						||StringUtil.containsIgnoreCase(propostaCurso.getNomeCurso(), "Curso de")
						||StringUtil.containsIgnoreCase(propostaCurso.getNomeCurso(), "Programa de")
						||StringUtil.containsIgnoreCase(propostaCurso.getNomeCurso(), "Profissional")
						||StringUtil.containsIgnoreCase(propostaCurso.getNomeCurso(), "Acadêmico")
						||StringUtil.containsIgnoreCase(propostaCurso.getNomeCurso(), "Profissionalizante")
						||StringUtil.containsIgnoreCase(propostaCurso.getNomeCurso(), "Doutorado acadêmico em")
						||StringUtil.containsIgnoreCase(propostaCurso.getNomeCurso(), "Mestrado acadêmico em") ) {
						
						pendencias.addErro("Nome: Não são permitidas propostas que contenham como parte do nome as seguintes palavras: "
							+ "'Mestrado', 'Doutorado', 'Programa', 'Pós-Graduação', 'Curso de', 'Programa de', 'Profissional', 'Acadêmico'" 
							+ "'Profissionalizante', 'Doutorado acadêmico em', 'Mestrado acadêmico em'.");
							
					}
				}
				
				if(!pendencias.isEmpty()){
					erros.addErro("<b>" + propostaCurso.getGrauAcademico() + "</b>");
					erros.addAll(pendencias);
				}
			}
		}
		
		return erros;
	}
	
	@Override
	public String cadastrar() throws ArqException{
		try {
			processador.atualizarCursos(proposta);
			return iniciar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por visualizar uma proposta de curso
	 * 
	 * @throws DAOException 
	 */
	public void visualizar(PropostaCurso propostaCurso) throws DAOException{
		curso = propostaCurso;
		if (curso.getSituacao() == PropostaCurso.SITUACAO_EM_FUNCIONAMENTO && curso.getInicioFuncionamento() == null){
			curso = getGenericDao().findByPrimaryKey(curso);
		}
	}
	
	/**
	 * Recupera todas as áreas de concentração inseridas até o momento
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getAreasConcentracao() throws Exception{
		if(ValidatorUtil.isEmpty(proposta.getAreas()))
			return toSelectItens(new ArrayList<PropostaAreaConcentracao>(), "id", "nome");
		else
			return toSelectItens(proposta.getAreas(), "id", "nome");
	}
	
	/**
	 * Recupera as periodicidades da seleção
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getPeriodicidades() throws Exception{
		List<TipoRegimeLetivo> tiposRegime = getDao(TipoRegimeLetivoDao.class).findAnualSemestral();
		
		TipoRegimeLetivo tipo = new TipoRegimeLetivo();
		tipo.setId(TipoRegimeLetivo.OUTRO_NAO_INFORMADO);
		tipo.setDenominacao("OUTRA");
		
		tiposRegime.add(tipo);
					
		return toSelectItens(tiposRegime, "id", "denominacao");
	}
	
	/**
	 * Método responsável por recuperar outro tipo de regime letivo
	 * 
	 * @return
	 */
	public boolean isOutro(){
		if(!ValidatorUtil.isEmpty(curso.getTipoRegime()) && curso.getTipoRegime().getId() == TipoRegimeLetivo.OUTRO_NAO_INFORMADO)
			return true;
		else
			return false;
	}
	
	@Override
	public String getTitulo(){
		return "Caracterização do Curso";
	}

	public PropostaCurso getCurso() {
		return curso;
	}

	public void setCurso(PropostaCurso curso) {
		this.curso = curso;
	}

	public Map<PropostaCurso, PropostaAreaConcentracao> getMapaArea() {
		return mapaArea;
	}

	public void setMapaArea(Map<PropostaCurso, PropostaAreaConcentracao> mapaArea) {
		this.mapaArea = mapaArea;
	}

}