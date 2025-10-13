package br.gov.capes.sucupira.minter_dinter.jsf;

import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dao.DisciplinaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DocenteDisciplinaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DocenteMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteDisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorDocenteDisciplinaProjetoMinterDinter;

/**
 * MBean responsável pelas informações das relações entre docentes e disciplinas do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@ConversationScoped
public class DocenteDisciplinaProjetoMinterDinterMBean extends AbstractCadastroProjetoMinterDinterMBean<DocenteDisciplinaMinterDinter> {
	
	@EJB
	private ProcessadorDocenteDisciplinaProjetoMinterDinter processador;
	
	private final static String FORM = "/gestao_minter_dinter/cadastro/formDocenteDisciplinaMinterDinter";
	
	private final static String FORM_PUBLICO = "/public/minter_dinter/formDocenteDisciplinaMinterDinter";
	
	/** Variável que representa a lista de vinculos entre */
	private List<DocenteDisciplinaMinterDinter> docentesDisciplinas;
	
	public void reset(){
		obj = new DocenteDisciplinaMinterDinter();
		obj.inicializarDados();
	}

	@Override
	public String getTitulo() {
		return "Vínculo de Docentes às Disciplinas";
	}

	@Override
	public String iniciar() throws ArqException {
		
		reset();

		docentesDisciplinas = getDao(DocenteDisciplinaMinterDinterDao.class).findByProjeto(projeto.getId());
		
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}

	@Override
	public ListaMensagens validate() throws ArqException {
		erros = new ListaMensagens();
		
		List<DisciplinaMinterDinter> disciplinas = getDao(DisciplinaMinterDinterDao.class).findByProjeto(projetoMBean.getObj().getId(), false);
		
		if (!ValidatorUtil.isEmpty(disciplinas)){
			Map<Long,List<DocenteDisciplinaMinterDinter>> docentesDisciplinas = getDao(DocenteDisciplinaMinterDinterDao.class).findByDisciplinaMinterDinter(SucupiraUtil.getIdsObjetos(disciplinas));

			for (DisciplinaMinterDinter d : disciplinas)
				if (!docentesDisciplinas.containsKey(d.getId()))
					erros.addErro("A disciplina "+d.getNome().toUpperCase()+" não está vinculada a um docente.");
		}
		
		return erros;
	}

	@Override
	public String cadastrar() throws ArqException {
		
		processador.cadastrar(projeto,docentesDisciplinas);
		
		return null;
	}
	
	public ListaMensagens validateVincular(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDocente(), "Docente", lista);
		ValidatorUtil.validateRequired(obj.getDisciplina(), "Disciplina", lista);
		
		for (DocenteDisciplinaMinterDinter dd : docentesDisciplinas){
			if (dd.getDocente().getId() == obj.getDocente().getId() && dd.getDisciplina().getId() == obj.getDisciplina().getId()){
				lista.addErro("O docente já está vinculado à disciplina selecionada");
				break;
			}
		}
		
		addMensagens(lista);
		
		return lista;
	}
	
	public String vincularDocenteDisciplina() throws ArqException{
		
		if (!validateVincular().isEmpty())
			return null;
		
		obj.setDisciplina(getDao(DisciplinaMinterDinterDao.class).findById(obj.getDisciplina().getId()));
		obj.setDocente(getDao(DocenteMinterDinterDao.class).findSimplificadoById(obj.getDocente().getId()));
		docentesDisciplinas.add(obj);
		addMensagemInformacao("Docente vinculado a disciplina com sucesso.");
		
		reset();
		
		return null;
	}
	
	public String remover(DocenteDisciplinaMinterDinter docenteDisciplina) throws DAOException{
		
		int index = -1;
		for (int i = 0; i < docentesDisciplinas.size(); i++){
			if (docentesDisciplinas.get(i).getDocente().getId() == docenteDisciplina.getDocente().getId() 
					&& docentesDisciplinas.get(i).getDisciplina().getId() == docenteDisciplina.getDisciplina().getId()){
				index = i;
				break;
			}
		}
		
		if (index < 0)
			addMensagemErro("Não foi possível executar a operação. Tente novamente.");
		else {
			docentesDisciplinas.remove(index);
			addMensagemInformacao("Vinculo removido com sucesso!");
		}
		
		return null;
	}

	public List<SelectItem> getAllDocentesProjeto(){

		return toSelectItens(getDao(DocenteMinterDinterDao.class).findByProjeto(projeto.getId()),"id" , "denominacao");
	}
	
	public List<SelectItem> getAllDisciplinasProjeto(){		
		
		return toSelectItens(getDao(DisciplinaMinterDinterDao.class).findByProjeto(projeto.getId(), false), "id", "denominacao");
	}

	public List<DocenteDisciplinaMinterDinter> getDocentesDisciplinas() {
		return docentesDisciplinas;
	}

	public void setDocentesDisciplinas(
			List<DocenteDisciplinaMinterDinter> docentesDisciplinas) {
		this.docentesDisciplinas = docentesDisciplinas;
	}

}
