package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.coletaonline.dominio.AtividadeAtuacao;

/**
 * DAO responsável por realizar consultas referentes à atividade da atuação
 * 
 * @author Thiago Adelino
 */
public class AtividadeAtuacaoDao extends GenericDao{

	/**
	 * Responsável por encontrar uma {@link AtividadeAtuacao} associada a uma produção
	 * 
	 * @param idTrabalhoConclusao
	 * @return
	 * @throws DAOException
	 */
	public AtividadeAtuacao findByTrabalhoConclusao(long idTrabalhoConclusao) throws DAOException{
		
		String sql = " SELECT aa " +
					 " FROM AtividadeAtuacao aa " +
					 " WHERE aa.trabalhoConclusao.id = :idTrabalhoConclusao ";
		Query q = getEntityManager().createQuery(sql);
		q.setParameter("idTrabalhoConclusao", idTrabalhoConclusao);

		@SuppressWarnings("unchecked")
		List<AtividadeAtuacao> resultados = q.getResultList();
		if(!resultados.isEmpty()){
			return resultados.get(0);
		}

		return null;
	}

	/**
	 * Retorna a {@link AtividadeAtuacao} projetada, por trabalho de conclusão
	 * @param idTrabalhoConclusao
	 * @return
	 * @throws DAOException
	 */
	public Collection<AtividadeAtuacao> findProjetadoByTrabalhoConclusao(long idTrabalhoConclusao) throws DAOException{
		
		String sql = " SELECT " +
					 "  aa.id " +
					 " FROM AtividadeAtuacao aa " +
					 " WHERE aa.trabalhoConclusao.id = :idTrabalhoConclusao ";
		Query q = getEntityManager().createQuery(sql);
		q.setParameter("idTrabalhoConclusao", idTrabalhoConclusao);

		List<AtividadeAtuacao> membros = new ArrayList<AtividadeAtuacao>();
		
		@SuppressWarnings("unchecked")
		List<Long> lista = q.getResultList();
		
		for(Long obj : lista){						
			AtividadeAtuacao membro = new AtividadeAtuacao();						
			membro.setId(obj);
			membros.add(membro);
		}
		
		return membros;
	}
		
	
}
	
	
	
