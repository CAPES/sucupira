package br.gov.capes.sucupira.minter_dinter.jsf;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaAreaConcentracaoDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaDao;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaAreaConcentracao;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaCurso;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.minter_dinter.dao.AreaConcentracaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DisciplinaAreaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DisciplinaMinterDinterCursoDao;
import br.gov.capes.sucupira.minter_dinter.dao.DisciplinaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DocenteDisciplinaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.AreaConcentracaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaAreaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaMinterDinterCurso;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteDisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorDisciplinasProjetoMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCurso;

/**
 * MBean responsável pelas informações das disciplinas do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@ConversationScoped
public class DisciplinasProjetoMinterDinterMBean extends AbstractCadastroProjetoMinterDinterMBean<DisciplinaMinterDinter> {
	
	@EJB
	private ProcessadorDisciplinasProjetoMinterDinter processador;
	
	private final static String FORM = "/gestao_minter_dinter/cadastro/formDisciplinasMinterDinter";
	
	private final static String FORM_PUBLICO = "/public/minter_dinter/formDisciplinasMinterDinter";

	private final static String FORM_ALTERAR = "/gestao_minter_dinter/cadastro/disciplina/formAlterarDisciplina";
	
	private final static String FORM_PUBLICO_ALTERAR = "/public/minter_dinter/disciplina/formAlterarDisciplina";
	
	/** Disciplinas que já estavam selecionadas */
	private List<DisciplinaMinterDinter> disciplinas;
	
	/** Lista com os ids das disciplinas que não podem ser desmarcadas */
	private List<Long> idsDisciplinasNaoRemoviveis;
	
	private AreaConcentracaoMinterDinter areaSelecionada;
	
	private List<AreaConcentracaoMinterDinter> areasSelecionadas;
	
	private DisciplinaMinterDinterCurso cursoSelecionado;
	
	private List<DisciplinaMinterDinterCurso> cursosSelecionados;
	
	@Override
	public String getTitulo() {
		return "Disciplinas";
	}

	public void reset(){
		
		obj = new DisciplinaMinterDinter();
	}
	
	@Override
	public String iniciar() throws ArqException {
		reset();

		// Carrega as disciplinas já associadas ao projeto e seus vinculos com área de concetração e curso
		disciplinas = getDao(DisciplinaMinterDinterDao.class).findByProjeto(projeto.getId(), false);
		if (ValidatorUtil.isNotEmpty(disciplinas)) {
			Map<Long,List<DisciplinaAreaMinterDinter>> disciplinaArea = getDao(DisciplinaAreaMinterDinterDao.class).findByDisciplinas(SucupiraUtil.getIdsObjetos(disciplinas));
			Map<Long,List<DisciplinaMinterDinterCurso>> disciplinaCurso = getDao(DisciplinaMinterDinterCursoDao.class).findByDisciplinas(SucupiraUtil.getIdsObjetos(disciplinas));
			
			for(DisciplinaMinterDinter d : disciplinas){
				if (disciplinaArea.containsKey(d.getId()))
					d.setDisciplinaAreas(disciplinaArea.get(d.getId()));
				else
					d.setDisciplinaAreas(new ArrayList<DisciplinaAreaMinterDinter>());
				
				if (disciplinaCurso.containsKey(d.getId()))
					d.setDisciplinaCurso(disciplinaCurso.get(d.getId()));
				else
					d.setDisciplinaCurso(new ArrayList<DisciplinaMinterDinterCurso>());
			}
		}
		
		List<Long> idsDiciplinasProposta = SucupiraUtil.getIdsObjetos(disciplinas, "idDisciplina");
		
		List<Disciplina> disciplinasOnline = getDao(DisciplinaDao.class).findByProgramaExcludeDisciplinasProposta(projeto.getPrograma().getId(), idsDiciplinasProposta);
		if(!disciplinasOnline.isEmpty()) {
			//Map<Long, List<DisciplinaAreaConcentracao>> areasAssociadas = getDao(DisciplinaAreaConcentracaoDao.class).findByDisciplinas(disciplinasOnline);
			Map<Long, List<DisciplinaAreaConcentracao>> areasAssociadas = getDao(DisciplinaAreaConcentracaoDao.class).findByAreasDisciplinas(disciplinasOnline);
			Map<Long, List<DisciplinaCurso>> cursosAssociados = getDao(DisciplinaCursoDao.class).findByDisciplinas(disciplinasOnline);
			
			for(Disciplina disciplinaOnline: disciplinasOnline){
				DisciplinaMinterDinter disciplina = new DisciplinaMinterDinter(disciplinaOnline);
				
				disciplina.setDisciplinaAreas(new ArrayList<DisciplinaAreaMinterDinter>());
				if (areasAssociadas.containsKey(disciplina.getIdDisciplina())){
					for (DisciplinaAreaConcentracao disciplinaAreaConcentracao: areasAssociadas.get(disciplina.getIdDisciplina())){
						AreaConcentracaoMinterDinter ac = new AreaConcentracaoMinterDinter(disciplinaAreaConcentracao.getAreaConcentracaoPrograma());
						ac.setProposta(projeto);
						
						DisciplinaAreaMinterDinter da = new DisciplinaAreaMinterDinter();
						da.setDisciplina(disciplina);
						da.setAreaConcentracao(ac);
						disciplina.getDisciplinaAreas().add(da);
					}
				} 				
				
				disciplina.setDisciplinaCurso(new ArrayList<DisciplinaMinterDinterCurso>());
				if (cursosAssociados.containsKey(disciplina.getIdDisciplina())){
					for (DisciplinaCurso disciplinaCurso: cursosAssociados.get(disciplina.getIdDisciplina())){
						DisciplinaMinterDinterCurso dc = new DisciplinaMinterDinterCurso();
						Curso curso = disciplinaCurso.getCurso();
						
						dc.setDisciplinaMinterDinter(disciplina);
						dc.setIdCurso(curso.getId());
						dc.setNomeCurso(curso.getNome());
						dc.setCodigoCurso(curso.getCodigo());
						dc.setGrauAcademico(curso.getGrauAcademico());
						disciplina.getDisciplinaCurso().add(dc);
					}
				}				
				
				disciplinas.add(disciplina);
			}
		}
		
		// Reuni todas as disciplinas que possuem vinculos e não podem ser desassociadas até desfaze-los
		idsDisciplinasNaoRemoviveis = new ArrayList<Long>();
		if (!ValidatorUtil.isEmpty(disciplinas)){
			List<DocenteDisciplinaMinterDinter> docentesDisciplinas = getDao(DocenteDisciplinaMinterDinterDao.class).findByProjeto(projeto.getId());
			for (DocenteDisciplinaMinterDinter dd : docentesDisciplinas){
				idsDisciplinasNaoRemoviveis.add(dd.getDisciplina().getId());
			}
			
			List<DisciplinaAreaMinterDinter> disciplinasAreas = getDao(DisciplinaAreaMinterDinterDao.class).findByProjetoMinterDinter(projeto.getId());
			for (DisciplinaAreaMinterDinter da : disciplinasAreas)
				if (!idsDisciplinasNaoRemoviveis.contains(da.getDisciplina().getId()))
					idsDisciplinasNaoRemoviveis.add(da.getDisciplina().getId());
		}
		
		if (!ValidatorUtil.isEmpty(idsDisciplinasNaoRemoviveis))
			addMensagemAviso("Alguma(s) Disciplina(s) possui(em) vínculo(s) com docente(s) e/ou área(s) de concentração." +
					" Essa(s) não pode(m) ser desassociada(s) até que esse(s) vínculo(s) seja(m) desfeito(s).");

		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}

	
	public void visualizar(DisciplinaMinterDinter disciplina) throws DAOException{
		
		objView = disciplina;
		
	}

	public String preAlterar(DisciplinaMinterDinter disciplina){
		obj = CloneUtil.cloneCloneable(disciplina);
		
		areaSelecionada = new AreaConcentracaoMinterDinter();
		areasSelecionadas = new ArrayList<AreaConcentracaoMinterDinter>();
		if (ValidatorUtil.isNotEmpty(obj.getDisciplinaAreas()))
			for (DisciplinaAreaMinterDinter da : obj.getDisciplinaAreas())
				areasSelecionadas.add(da.getAreaConcentracao());
		
		cursoSelecionado = new DisciplinaMinterDinterCurso();
		cursosSelecionados = new ArrayList<DisciplinaMinterDinterCurso>();
		if (ValidatorUtil.isNotEmpty(obj.getDisciplinaCurso())){
			//List<AddCurso> cursosBase = addColetaDao.findCursosByPrograma(projeto.getPrograma().getId());
			for (DisciplinaMinterDinterCurso dc : obj.getDisciplinaCurso())
				//for (AddCurso curso : cursosBase)
					//if (curso.getIdCurso() == dc.getIdCurso()){
						cursosSelecionados.add(dc);
					//	break;
					//}
		}
		
		if (getUsuarioLogado() != null)
			return redirect(FORM_ALTERAR);
		else
			return redirect(FORM_PUBLICO_ALTERAR);
	}
	
	public String alterar(){
		
		if (!validarAlteracao())
			return null;
		
		obj.setDisciplinaAreas(new ArrayList<DisciplinaAreaMinterDinter>());
		obj.setDisciplinaCurso(new ArrayList<DisciplinaMinterDinterCurso>());
		
		for (AreaConcentracaoMinterDinter a : areasSelecionadas){
			DisciplinaAreaMinterDinter da = new DisciplinaAreaMinterDinter();
			da.setAreaConcentracao(a);
			obj.getDisciplinaAreas().add(da);
		}
		
		for (DisciplinaMinterDinterCurso dc: cursosSelecionados){
			//DisciplinaMinterDinterCurso dc = new DisciplinaMinterDinterCurso();
			//dc.setIdCurso(c.getId());
			//dc.setNomeCurso(c.getNome());
			//dc.setCodigoCurso(c.getCodigo());
			//dc.setGrauAcademico(c.getGrauAcademico());
			obj.getDisciplinaCurso().add(dc);
		}
		
		int index = -1;
		for (int i = 0; i < disciplinas.size(); i++){
			if (disciplinas.get(i).getIdDisciplina() == obj.getIdDisciplina()){
				index = i;
				break;
			}
		}
		
		if (index < 0){
			addMensagemErro("Não foi possivel alterar a disciplina selecionada. Por favor, tente novamente.");
			return null;
		}
		
		disciplinas.set(index, obj);
		
		addMensagemInformacao("Disciplina alterada com sucesso! A alteração só será salva após clicar no botão 'Salvar e Avançar'.");
		
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}

	private boolean validarAlteracao() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Nome", lista);
		ValidatorUtil.validateRequired(obj.getNumero(), "Número", lista);
		ValidatorUtil.validateRequired(obj.getSigla(), "Sigla", lista);
		ValidatorUtil.validateRequired(obj.getCreditos(), "Créditos", lista);
		ValidatorUtil.validateRequired(obj.getBibliografia(), "Bibliografia", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getBibliografia(), 32000, "Bibliografia", lista);
		ValidatorUtil.validateRequired(obj.getEmenta(), "Ementa", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getEmenta(), 32000, "Ementa", lista);
		
		if (obj.isObrigatoria()){
			if (ValidatorUtil.isEmpty(areasSelecionadas))
				lista.addErro("Disciplinas obrigatórias precisam ter ao menos uma área de concentração associada.");
		}
		
		if (lista.isEmpty())
			return true;
		
		addMensagens(lista);
		return false;	
	}
	
	public String cancelarAlteracao(){
		reset();
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}
	
	public void addAreaDisciplina(AjaxBehaviorEvent e) throws DAOException{
		
		if (ValidatorUtil.isEmpty(areaSelecionada)){
			addMensagemErroAjax("Não foi encontrada área de concetração para adicionar.", e.getComponent().getClientId());
			return;
		}
		
		if (areasSelecionadas.contains(areaSelecionada)){
			addMensagemErroAjax("A área de concentração já foi adicionada anteriormente.", e.getComponent().getClientId());
			return;
		}
		
		areasSelecionadas.add(getDao(AreaConcentracaoMinterDinterDao.class).findById(areaSelecionada.getId()));
		areaSelecionada = new AreaConcentracaoMinterDinter();
	}
	
	public void removerArea(AreaConcentracaoMinterDinter arae){
		if (ValidatorUtil.isNotEmpty(arae) && areasSelecionadas.contains(arae))
			areasSelecionadas.remove(arae);
	}
	
	public void addCursoDisciplina(AjaxBehaviorEvent e) throws DAOException{
		
		if (ValidatorUtil.isEmpty(cursoSelecionado)){
			addMensagemErroAjax("Não foi encontrado curso para adicionar.", e.getComponent().getClientId());
			return;
		}
		
		if (cursosSelecionados.contains(cursoSelecionado)){
			addMensagemErroAjax("O curso já foi adicionada anteriormente.", e.getComponent().getClientId());
			return;
		}
		
		//cursosSelecionados.add(addColetaDao.findCursoByProgramaAddCurso(projeto.getPrograma().getId(), cursoSelecionado.getId()));
		//cursoSelecionado = new AddCurso();
		cursoSelecionado = new DisciplinaMinterDinterCurso();
	}
	
	public void removerCurso(AddCurso curso){
		if (ValidatorUtil.isNotEmpty(curso) && cursosSelecionados.contains(curso))
			cursosSelecionados.remove(curso);
	}
	
	@Override
	public ListaMensagens validate() throws ArqException {
		
		erros = new ListaMensagens();
		
		List<DisciplinaMinterDinter> disciplinas = getDao(DisciplinaMinterDinterDao.class).findByProjeto(projetoMBean.getObj().getId(), false);
		
		if (ValidatorUtil.isEmpty(disciplinas))
			erros.addErro("É necessário selecionar pelo menos uma disciplina.");
		
		return erros;
	}

	private boolean validarCadastro(DisciplinaMinterDinter disciplina) {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(disciplina.getNumero(), "Número"+" ("+disciplina.getNome()+")", lista);
		ValidatorUtil.validateRequired(disciplina.getSigla(), "Sigla"+" ("+disciplina.getNome()+")", lista);
		ValidatorUtil.validateRequired(disciplina.getCreditos(), "Créditos"+" ("+disciplina.getNome()+")", lista);
		ValidatorUtil.validateRequired(disciplina.getBibliografia(), "Bibliografia"+" ("+disciplina.getNome()+")", lista);
		ValidatorUtil.validateMaxCaracteres(disciplina.getBibliografia(), 32000, "Bibliografia"+" ("+disciplina.getNome()+")", lista);
		ValidatorUtil.validateRequired(disciplina.getEmenta(), "Ementa"+" ("+disciplina.getNome()+")", lista);
		ValidatorUtil.validateMaxCaracteres(disciplina.getEmenta(), 32000, "Ementa"+" ("+disciplina.getNome()+")", lista);
		
		if (disciplina.isObrigatoria()){
			if (ValidatorUtil.isEmpty(disciplina.getDisciplinaAreas()))
				lista.addErro("Disciplinas obrigatórias precisam ter ao menos uma área de concentração associada."+" ("+disciplina.getNome()+")");
		}
		
		if (lista.isEmpty())
			return true;
		else
			addMensagemAviso("Alguma(s) disciplina(s) apresenta(m) incosistência(s). Clique no botão 'Alterar' para realizar a(s) correção(ões) necessária(s).");
		
		addMensagens(lista);
		return false;	
	}
	
	@Override
	public String proximo() throws ArqException {
		
		boolean prosseguirCadastro = true;
		/*for (DisciplinaMinterDinter disciplina : disciplinas){
			if (disciplina.isSelecionado() && !validarCadastro(disciplina))
				prosseguirCadastro = false;
		}*/
		
		if (!prosseguirCadastro)
			return null;
		
		return super.proximo();
	}
	
	@Override
	public String cadastrar() throws ArqException {
		
		processador.cadastrar(projeto,disciplinas);
		
		return null;
	}
	
	public List<SelectItem> getAreasProjeto(){
		List<AreaConcentracaoMinterDinter> areasBase = getDao(AreaConcentracaoMinterDinterDao.class).findByProjeto(projeto.getId());
		if (ValidatorUtil.isNotEmpty(areasSelecionadas))
			areasBase.removeAll(areasSelecionadas);
		return toSelectItens(areasBase, "id", "nome");
	}
	
	public List<SelectItem> getCursosProjeto(){
		List<AddCurso> cursosBase = addColetaDao.findCursosByPrograma(projeto.getPrograma().getId());
		if (ValidatorUtil.isNotEmpty(cursosSelecionados))
			cursosBase.removeAll(cursosSelecionados);
		return toSelectItens(cursosBase, "id", "descricao");
	}

	public List<DisciplinaMinterDinter> getDisciplinas() {
		return disciplinas;
	}

	public void setDisciplinas(List<DisciplinaMinterDinter> disciplinas) {
		this.disciplinas = disciplinas;
	}

	public List<Long> getIdsDisciplinasNaoRemoviveis() {
		return idsDisciplinasNaoRemoviveis;
	}

	public void setIdsDisciplinasNaoRemoviveis(
			List<Long> idsDisciplinasNaoRemoviveis) {
		this.idsDisciplinasNaoRemoviveis = idsDisciplinasNaoRemoviveis;
	}

	public AreaConcentracaoMinterDinter getAreaSelecionada() {
		return areaSelecionada;
	}

	public void setAreaSelecionada(AreaConcentracaoMinterDinter areaSelecionada) {
		this.areaSelecionada = areaSelecionada;
	}

	public List<AreaConcentracaoMinterDinter> getAreasSelecionadas() {
		return areasSelecionadas;
	}

	public void setAreasSelecionadas(
			List<AreaConcentracaoMinterDinter> areasSelecionadas) {
		this.areasSelecionadas = areasSelecionadas;
	}

	public DisciplinaMinterDinterCurso getCursoSelecionado() {
		return cursoSelecionado;
	}

	public void setCursoSelecionado(DisciplinaMinterDinterCurso cursoSelecionado) {
		this.cursoSelecionado = cursoSelecionado;
	}

	public List<DisciplinaMinterDinterCurso> getCursosSelecionados() {
		return cursosSelecionados;
	}

	public void setCursosSelecionados(List<DisciplinaMinterDinterCurso> cursosSelecionados) {
		this.cursosSelecionados = cursosSelecionados;
	}

}
