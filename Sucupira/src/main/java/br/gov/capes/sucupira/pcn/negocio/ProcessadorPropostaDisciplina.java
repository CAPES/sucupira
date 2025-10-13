package br.gov.capes.sucupira.pcn.negocio;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dao.PropostaDisciplinaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaDocenteDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocenteDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve as disciplinas vinculadas à proposta.
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorPropostaDisciplina extends ProcessadorSucupira{
	
	/**
	 * Método que realiza o cadastro/alteração de uma disciplina
	 * 
	 * @param propostaDisciplina
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void cadastrarAlterarDisciplina(PropostaDisciplina propostaDisciplina) throws DAOException, NegocioException {
		validarCadastroAlteracaoDisciplina(propostaDisciplina);

		if(!ValidatorUtil.isEmpty(propostaDisciplina.getAreasDisciplinaRemovidas()))
			removerAreasDisciplina(propostaDisciplina);
		
		saveOrUpdate(propostaDisciplina);
		
		
		for(PropostaAreaConcDisciplina area : propostaDisciplina.getAreasDisciplina())
			saveOrUpdate(area);
	}
	
	/**
	 * Método que realiza a validação para realização do cadastro/alteração de uma disciplina
	 * 
	 * @param propostaDisciplina
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void validarCadastroAlteracaoDisciplina(PropostaDisciplina propostaDisciplina) throws DAOException, NegocioException {
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		List<PropostaDisciplina> disciplinas = getGenericDao().findByFields(PropostaDisciplina.class, 
													new String[]{"nome", "propostaCurso.id"}, 
													new Object[]{propostaDisciplina.getNome(), propostaDisciplina.getId()});
				
		if(!ValidatorUtil.isEmpty(disciplinas)){
			PropostaDisciplina pd = disciplinas.get(0);
			if(pd.getId() != propostaDisciplina.getId())
				erros.addErro("Esta disciplina já foi adicionada.");
		}
		
		if(!erros.isEmpty())
			throw new NegocioException(erros);
	}

	/**
	 * Método responsável pela remoção de associação de área de concentração em relação a Disciplina
	 * 
	 * @param propostaDisciplina
	 * @throws DAOException
	 */
	private void removerAreasDisciplina(PropostaDisciplina propostaDisciplina) throws DAOException {
		for(PropostaAreaConcDisciplina areaDisciplina : propostaDisciplina.getAreasDisciplinaRemovidas()){
			if(areaDisciplina.getId() > 0)
				remove(areaDisciplina);
		}
		propostaDisciplina.setAreasDisciplinaRemovidas(new ArrayList<PropostaAreaConcDisciplina>());
	}
	
	/**
	 * Método responsável pela remoção de Disciplina
	 * 
	 * @param propostaDisciplina
	 * @throws DAOException
	 */
	public void removerDisciplina(PropostaDisciplina propostaDisciplina) throws DAOException {
		/*
		 * Remove as associações entre a disciplina e a área de concentração.
		 */
		List<PropostaAreaConcDisciplina> areasDisc = getGenericDao().findByField(PropostaAreaConcDisciplina.class, "propostaDisciplina.id", propostaDisciplina.getId()); 
		
		if(!ValidatorUtil.isEmpty(areasDisc)){
			for(PropostaAreaConcDisciplina areaDisciplina : areasDisc)
				if(areaDisciplina.getId() > 0)
					remove(areaDisciplina);
		}
		
		/*
		 * Remove as associações entre a disciplina e o docente.
		 */
		List<PropostaDocenteDisciplina> docentesDisc = getGenericDao().findByField(PropostaDocenteDisciplina.class, "propostaDisciplina.id", propostaDisciplina.getId()); 
		
		if(!ValidatorUtil.isEmpty(docentesDisc))
			for(PropostaDocenteDisciplina docenteDisciplina : docentesDisc)
				if(docenteDisciplina.getId() > 0)
					remove(docenteDisciplina);
		
		/*
		 * Remove a disciplina.
		 */
		if(propostaDisciplina.getId() > 0)
			remove(propostaDisciplina);
	}
	
	/**
	 * Responsável por cadastrar as disciplinas da proposta
	 * 
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public void cadastrar(PropostaPrograma proposta) throws NegocioException, DAOException{

	}
	
	/**
	 * Responsável por vincular um docente a uma disciplina
	 * 
	 * @param proposta
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void associarDocente(PropostaPrograma proposta) throws NegocioException, DAOException{

	}
	
	/**
	 * Método que realiza a remoção da vinculação de uma disciplina a um docente
	 * 
	 * @param docenteDisciplina
	 * @throws DAOException
	 */
	public void removerDocenteDisciplina(PropostaDocenteDisciplina docenteDisciplina) throws DAOException {
		if(docenteDisciplina.getId()>0){
			remove(docenteDisciplina);
		}
	}

	/**
	 * Método responsável em realizar a associação entre Docente e Disciplina
	 * 
	 * @param propostaDocenteDisciplina
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void associarDocenteDisciplina(PropostaPrograma proposta, PropostaDocenteDisciplina propostaDocenteDisciplina) throws DAOException, NegocioException{
		validarAssociacao(proposta,propostaDocenteDisciplina);
		saveOrUpdate(propostaDocenteDisciplina);
	}
	
	
	/**
	 * Método que realiza as validações de negócio relativas a associação entre docente 
	 * e disciplina
	 * 
	 * @param propostaDocenteDisciplina
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void validarAssociacao(PropostaPrograma proposta, PropostaDocenteDisciplina propostaDocenteDisciplina) throws DAOException, NegocioException {
		
		PropostaDisciplina disciplina = getDao(PropostaDisciplinaDao.class)
				.findById(propostaDocenteDisciplina.getPropostaDisciplina().getId());
		
		if (ValidatorUtil.isEmpty(disciplina))
			throw new NegocioException("Não foi encontrada disciplina na associação.");
		
		if (!disciplina.getPropostaCurso().getPropostaPrograma().equals(proposta))
			throw new NegocioException("A disciplina selecionada não faz parte da proposta.");
		
		PropostaDocente docente = getDao(PropostaDocenteDao.class)
				.findById(propostaDocenteDisciplina.getPropostaDocente().getId());
		
		if (ValidatorUtil.isEmpty(docente))
			throw new NegocioException("Não foi encontrada docente na associação.");
		
		if (!disciplina.getPropostaCurso().getPropostaPrograma().equals(proposta))
			throw new NegocioException("O docente selecionada não faz parte da proposta.");
		
		Long quantPropostas = getGenericDao().countByFields(PropostaDocenteDisciplina.class, 
				new String[]{"propostaDisciplina.id", "propostaDocente.id"}, 
				new Object[]{propostaDocenteDisciplina.getPropostaDisciplina().getId(),
						propostaDocenteDisciplina.getPropostaDocente().getId()});
		
		if(quantPropostas > 0){
			throw new NegocioException("Este docente já foi vinculado a esta disciplina.");
		}
	}

}
