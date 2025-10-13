package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.Collection;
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
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo_pre.dao.IdentificadorRegistradoPreDao;
import br.gov.capes.corporativo_pre.dao.NomeAbntPreDao;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.sucupira.pcn.dao.PropostaDisciplinaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaDocenteDao;
import br.gov.capes.sucupira.pcn.dao.PropostaDocenteDisciplinaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocenteDisciplina;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaDisciplina;

/**
 * MBean responsável pelas consultas gerais referentes a proposta de Docentes relacionada
 * a Disciplina
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PropostaDocentesDisciplinasMBean extends AbstractPropostaMBean{
	
	private final static String PROPOSTA_DOCENTES_DISCIPLINAS = "/public/proposta/propostaDocenteDisciplinas";
	
	/** Responsável pelas validações de regra de negócio referente as propostas de disciplina */
	@EJB
	private ProcessadorPropostaDisciplina processador;
	
	/** Indica um docente associado à proposta */
	private PropostaDocente docente;
	
	/** Indica o projeto de pesquisa a ser associado à proposta */
	private PropostaDisciplina disciplina;
	
	/**
	 * Construtor padrão
	 */
	public PropostaDocentesDisciplinasMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		disciplina = new PropostaDisciplina();
		disciplina.inicializaDados();
		
		docente = new PropostaDocente();
		docente.inicializaDados();
	}
	
	@Override
	public String iniciar() throws DAOException{
		if(!isAtivo()){
			setAtivo(true);
			
			reset();
			
			if(ValidatorUtil.isEmpty(proposta.getDocentesDisciplinas()))
				proposta.setDocentesDisciplinas(new ArrayList<PropostaDocenteDisciplina>());
		}
		
		carregarDocentesDisciplinas();
		
		return PROPOSTA_DOCENTES_DISCIPLINAS;
	}
	
	/**
	 * Valida os dados obrigatórios da associação entre docente e disciplina
	 * 
	 * @return
	 */
	private boolean validaAssociacao(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(docente, "Docente", erros);
		ValidatorUtil.validateRequired(disciplina, "Disciplina", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		for(PropostaDocenteDisciplina d : proposta.getDocentesDisciplinas()){
			if(d.getPropostaDocente().equals(docente) && d.getPropostaDisciplina().equals(disciplina)){
				erros.addErro("Este docente já foi vinculado a esta disciplina.");
				addMensagens(erros);
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Responsável por associar um docente a uma disciplina
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String associar() throws DAOException{
		if(!validaAssociacao())
			return redirect(PROPOSTA_DOCENTES_DISCIPLINAS);
		
		PropostaDocenteDisciplina d = new PropostaDocenteDisciplina();
		d.setPropostaDisciplina(disciplina);
		d.setPropostaDocente(docente);
		
		try {
			processador.associarDocenteDisciplina(proposta,d);
			addMensagemInformacao("Docente vinculado com sucesso.");
		} catch (NegocioException ne) {
			addMensagemErro(ne.getMessage());
			return redirect(PROPOSTA_DOCENTES_DISCIPLINAS);
		}

		carregarDocentesDisciplinas();
		
		docente = new PropostaDocente();
		docente.inicializaDados();
		
		disciplina = new PropostaDisciplina();
		disciplina.inicializaDados();
		
		return redirect(PROPOSTA_DOCENTES_DISCIPLINAS);
	}
	
	/**
	 * Método que realiza o carregamento das associações entre docente e disciplina 
	 * presentes na proposta
	 * 
	 * @throws DAOException
	 */
	private void carregarDocentesDisciplinas() throws DAOException{
		
		proposta.setDocentes(getDao(PropostaDocenteDao.class).findDocentesByPropostaPrograma(proposta.getId(), null));
		recuperaDadosPessoaisDocentes();
		
		proposta.setDisciplinas(getDao(PropostaDisciplinaDao.class).findByProposta(proposta.getId(), null));
		
		proposta.setDocentesDisciplinas(getDao(PropostaDocenteDisciplinaDao.class).findByProposta(proposta.getId()));
		
	}
	
	/**
	 * Método que recupera os dados pessoais de cada docente
	 */
	private void recuperaDadosPessoaisDocentes(){
		if(!ValidatorUtil.isEmpty(proposta.getDocentes())){
			Collection<Long> idsPessoa = new ArrayList<Long>();

			for(PropostaDocente d : proposta.getDocentes())
				idsPessoa.add(d.getPessoa().getId());

			Map<Long, IdentificadorRegistradoPre> identificadores = getDao(IdentificadorRegistradoPreDao.class).findUltimoIdentificadorByPessoas(idsPessoa);
			Map<Long, List<NomeAbntPre>> abreviaturas = getDao(NomeAbntPreDao.class).findAbreviaturasByPessoas(idsPessoa);

			for(PropostaDocente d : proposta.getDocentes()){
				d.getPessoa().setIdentificador(identificadores.get(d.getPessoa().getId()));
				d.getPessoa().setNomesAbreviados(abreviaturas.get(d.getPessoa().getId()));
			}
		}
	}

	
	/**
	 * Responsável por remover um vínculo de docente e disciplina
	 * 
	 * @param d
	 * @throws DAOException 
	 */
	public String remover(PropostaDocenteDisciplina d) throws DAOException{
		processador.removerDocenteDisciplina(d);
		addMensagemInformacao("Docente desvinculado com sucesso.");
		carregarDocentesDisciplinas();
		return redirect(PROPOSTA_DOCENTES_DISCIPLINAS);
	}
	
	@Override
	public ListaMensagens validate() throws ArqException{
		erros = new ListaMensagens();
		
		carregarDocentesDisciplinas();
		
		Map<PropostaDocente, List<PropostaDisciplina>> mapaDocentesDisciplinas = new HashMap<PropostaDocente, List<PropostaDisciplina>>();
		
		if(ValidatorUtil.isEmpty(proposta.getDocentesDisciplinas()))
			erros.addErro("É necessário associar os docentes à pelo menos uma disciplina.");
		
		if(!erros.isEmpty())
			return erros;
		
		for(PropostaDocente docente : proposta.getDocentes())
			mapaDocentesDisciplinas.put(docente, new ArrayList<PropostaDisciplina>());
		
		for(PropostaDocenteDisciplina docenteDisciplina : proposta.getDocentesDisciplinas())
			mapaDocentesDisciplinas.get(docenteDisciplina.getPropostaDocente()).add(docenteDisciplina.getPropostaDisciplina());
		
		for(PropostaDocente docente : mapaDocentesDisciplinas.keySet())
			if(ValidatorUtil.isEmpty(mapaDocentesDisciplinas.get(docente)))
				erros.addErro(docente.getPessoa().getNome() + ": É necessário associar pelo menos uma disciplina ao docente.");
		
		return erros;
	}
	
	@Override
	public String cadastrar() throws ArqException{
		return redirect(PROPOSTA_DOCENTES_DISCIPLINAS);
	}
	
	/**
	 * Responsável por carregar os dados do docente selecionado
	 * 
	 * @param e
	 * @throws DAOException 
	 */
	public void selecionaDocente(AjaxBehaviorEvent e) throws DAOException{
		if(ValidatorUtil.isEmpty(docente)){
			docente = new PropostaDocente();
			docente.inicializaDados();
			return;
		}
		if (proposta.getDocentes().contains(docente))
			docente = CloneUtil.clone(proposta.getDocentes().get(proposta.getDocentes().indexOf(docente)));

	}
	
	/**
	 * Responsável por carregar os dados da disciplina selecionada
	 * 
	 * @param e
	 * @throws DAOException 
	 */
	public void selecionaDisciplina(AjaxBehaviorEvent e) throws DAOException{
		
		if(ValidatorUtil.isEmpty(disciplina)){
			disciplina = new PropostaDisciplina();
			disciplina.inicializaDados();
			return;
		}
		
		if (proposta.getDisciplinas().contains(disciplina))
			disciplina = CloneUtil.cloneCloneable(proposta.getDisciplinas().get(proposta.getDisciplinas().indexOf(disciplina)));

	}
	
	/**
	 * Indica se foi selecionado algum docente
	 * 
	 * @return
	 */
	public boolean isDocenteSelecionado(){
		return !ValidatorUtil.isEmpty(docente);
	}
	
	/**
	 * Indica se foi selecionada alguma disciplina
	 * 
	 * @return
	 */
	public boolean isDisciplinaSelecionada(){
		return !ValidatorUtil.isEmpty(disciplina);
	}
	
	/**
	 * Responsável por recuperar as disciplinas vinculadas à proposta
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getDisciplinas() throws Exception{
		return toSelectItens(proposta.getDisciplinas(), "id", "nome");
	}

	@Override
	public String getTitulo(){
		return "Vínculo de Docente às Disciplinas";
	}

	public PropostaDocente getDocente() {
		return docente;
	}

	public void setDocente(PropostaDocente docente) {
		this.docente = docente;
	}

	public PropostaDisciplina getDisciplina() {
		return disciplina;
	}

	public void setDisciplina(PropostaDisciplina disciplina) {
		this.disciplina = disciplina;
	}

}
