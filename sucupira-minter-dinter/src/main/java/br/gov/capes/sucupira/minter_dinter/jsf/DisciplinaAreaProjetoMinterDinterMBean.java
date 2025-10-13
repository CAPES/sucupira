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
import br.gov.capes.sucupira.minter_dinter.dao.AreaConcentracaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DisciplinaAreaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DisciplinaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaAreaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorDisciplinaAreaProjetoMinterDinter;

/**
 * MBean responsável pelas informações dos vínculos das disciplinas com as áreas de concentração do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@ConversationScoped
public class DisciplinaAreaProjetoMinterDinterMBean extends AbstractCadastroProjetoMinterDinterMBean<DisciplinaAreaMinterDinter> {

	@EJB
	private ProcessadorDisciplinaAreaProjetoMinterDinter processador;
	
	private final static String FORM = "/gestao_minter_dinter/cadastro/formDisciplinaAreaMinterDinter";
	
	private final static String FORM_PUBLICO = "/public/minter_dinter/formDisciplinaAreaMinterDinter";
	
	/** Lista com os vinculos de uma determinada disciplina */
	private List<DisciplinaAreaMinterDinter> vinculosDisciplina;
	
	@Override
	public String getTitulo() {
		return "Vínculo de Disciplinas às Áreas de Concentração"; 
	}

	public void reset(){
		
		obj = new DisciplinaAreaMinterDinter();
		obj.inicializarDados();
	}
	
	@Override
	public String iniciar() throws ArqException {
		reset();

		vinculosDisciplina = getDao(DisciplinaAreaMinterDinterDao.class).findByProjetoMinterDinter(projeto.getId());
		
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}

	@Override
	public ListaMensagens validate() throws ArqException {
		
		erros = new ListaMensagens();
		
		List<DisciplinaMinterDinter> disciplinas = getDao(DisciplinaMinterDinterDao.class).findByProjeto(projetoMBean.getObj().getId(), true);
		if (!ValidatorUtil.isEmpty(disciplinas)){
			Map<Long,List<DisciplinaAreaMinterDinter>> disciplinaArea = getDao(DisciplinaAreaMinterDinterDao.class)
					.findByDisciplinas(SucupiraUtil.getIdsObjetos(disciplinas));
			
			for (DisciplinaMinterDinter d : disciplinas)
				if (!disciplinaArea.containsKey(d.getId()))
					erros.addErro("A disciplina "+d.getNome().toUpperCase()
							+" foi marcada como obrigatória mas não está vinculada a uma área de concentração.");
				
		}
		
		return erros;
	}

	@Override
	public String cadastrar() throws ArqException {

		processador.cadastrar(projeto,vinculosDisciplina);
		
		return null;
	}
	
	public String inserir() throws DAOException{
		
		if (!validateInserir().isEmpty())
			return null;
		
		obj.setAreaConcentracao(getDao(AreaConcentracaoMinterDinterDao.class).findById(obj.getAreaConcentracao().getId()));
		obj.setDisciplina(getDao(DisciplinaMinterDinterDao.class).findById(obj.getDisciplina().getId()));
		vinculosDisciplina.add(obj);
		reset();
		
		return null;
	}
	
	public ListaMensagens validateInserir(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getAreaConcentracao(), "Disciplina", lista);
		ValidatorUtil.validateRequired(obj.getDisciplina(), "Área de Concentração", lista);
		
		for (DisciplinaAreaMinterDinter discArea : vinculosDisciplina){
			if (discArea.getAreaConcentracao().getId() == obj.getAreaConcentracao().getId() 
					&& discArea.getDisciplina().getId() == obj.getDisciplina().getId()){
				lista.addErro("A área de concentração selecionada já está vinculada à disciplina.");
				break;
			}
		}

		addMensagens(lista);
		
		return lista;
	}
	
	public String remover(DisciplinaAreaMinterDinter disciplinaArea) throws DAOException{
		
		int index = -1;
		for (int i = 0; i < vinculosDisciplina.size(); i++){
			if (vinculosDisciplina.get(i).getAreaConcentracao().getId() == disciplinaArea.getAreaConcentracao().getId() 
					&& vinculosDisciplina.get(i).getDisciplina().getId() == disciplinaArea.getDisciplina().getId()){
				index = i;
				break;
			}
		}
		
		if (index < 0)
			addMensagemErro("Não foi possível remover o vinculo entre a disciplina e o área de concentração. Tente novamente.");
		else {
			vinculosDisciplina.remove(index);
			addMensagemInformacao("Vínculo removido com sucesso.");
		}
		
		return null;
	}
	
	public List<SelectItem> getDisciplinasProjeto() throws Exception{
		return toSelectItens(getDao(DisciplinaMinterDinterDao.class).findByProjeto(projeto.getId(), false), "id", "denominacao");
	}
	
	public List<SelectItem> getAreasProjeto() throws Exception{
		return toSelectItens(getDao(AreaConcentracaoMinterDinterDao.class).findByProjeto(projeto.getId()), "id", "nome");
	}

	public List<DisciplinaAreaMinterDinter> getVinculosDisciplina() {
		return vinculosDisciplina;
	}

	public void setVinculosDisciplina(
			List<DisciplinaAreaMinterDinter> vinculosDisciplina) {
		this.vinculosDisciplina = vinculosDisciplina;
	}

}
