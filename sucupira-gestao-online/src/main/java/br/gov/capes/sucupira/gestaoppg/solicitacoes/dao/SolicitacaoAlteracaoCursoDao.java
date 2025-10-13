package br.gov.capes.sucupira.gestaoppg.solicitacoes.dao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;

/**
 * Realiza as consultas que diz respeito as solicitações de alteração de curso
 * 
 * @author Thalisson Muriel
 *
 */
public class SolicitacaoAlteracaoCursoDao extends GenericDao {
	
	/**
	 * Recupera as solicitações de curso associadas a uma solicitação
	 * 
	 * @param idSolicitacao
	 * @return
	 */
	public Collection<SolicitacaoAlteracaoCurso> findBySolicitacaoAlteracaoProgramaCurso(long idSolicitacao){
		String hql = "SELECT solCurso " +
				"FROM SolicitacaoAlteracaoCurso solCurso " +
				"WHERE solCurso.solicitacao.id = :idSolicitacao";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSolicitacao", idSolicitacao);
		
		@SuppressWarnings("unchecked")
		List<SolicitacaoAlteracaoCurso> solicitacoes = q.getResultList();
		
		return solicitacoes;
	}
	
	/**
	 * Recupera as solicitações de curso associadas a um curso e um tipo
	 * @param idSolicitacao
	 * @return
	 */
	public Collection<SolicitacaoAlteracaoCurso> findByCurso(long idCurso, long idTipo, int idStatus){
		String hql = " SELECT solCurso " +
				" FROM SolicitacaoAlteracaoCurso solCurso " +
				" JOIN solCurso.solicitacao sol " +
				" WHERE solCurso.curso.id = :idCurso " +
				" AND sol.tipo.id = :idTipo " +
				" AND sol.situacao.status = :idStatus " +
				" ORDER BY sol.dataSolicitacao asc ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idCurso", idCurso);
		q.setParameter("idTipo", idTipo);
		q.setParameter("idStatus", idStatus);
		
		@SuppressWarnings("unchecked")
		List<SolicitacaoAlteracaoCurso> solicitacoes = q.getResultList();
		
		return solicitacoes;
	}
	
	/**
	 * Retorna todas as solicitacoes de acordo com os filtros passados
	 * @param idTipoSolicitacao
	 * @param statusSolicitacao
	 * @param somenteNaoExecutados
	 * @param inicioFuncionamentoMenorIgualHoje
	 * @return
	 */
	public List<SolicitacaoAlteracaoCurso> findGeral(long idTipoSolicitacao, int statusSolicitacao, boolean somenteNaoExecutados, boolean inicioFuncionamentoMenorIgualHoje){
		String hql = " SELECT solCurso.id, curso, solCurso.solicitacao.id, solCurso.solicitacao.tipo.id, " +
				" solCurso.nomeAntigoCurso, solCurso.nomeNovoCurso, " +
				" solCurso.novaDataFuncionamento, solCurso.antigaDataFuncionamento, " +
				" solCurso.dataExecucao " +
				
				" FROM SolicitacaoAlteracaoCurso solCurso " +
				" JOIN solCurso.solicitacao solicitacao " +
				" JOIN solicitacao.situacao situacaoSolicitacao " +
				" JOIN solCurso.curso curso " +
				" JOIN curso.programa programa " +
				
				" WHERE solicitacao.tipo.id = :idTipoSolicitacao ";
		
		if(statusSolicitacao > 0){
			hql += " AND situacaoSolicitacao.status = :statusSolicitacao ";
		}
		if(somenteNaoExecutados){
			hql += " AND solCurso.dataExecucao IS NULL ";
		}
		if(inicioFuncionamentoMenorIgualHoje){
			hql += " AND TRUNC(solCurso.novaDataFuncionamento) <= TRUNC(SYSDATE) ";
		}
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTipoSolicitacao", idTipoSolicitacao);
		if(statusSolicitacao > 0){
			q.setParameter("statusSolicitacao", statusSolicitacao);
		}
		
		List<SolicitacaoAlteracaoCurso> solicitacoes = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			SolicitacaoAlteracaoCurso sc = new SolicitacaoAlteracaoCurso();
			sc.setId(parseLong(obj[i++]));
			sc.setCurso((Curso) obj[i++]);
			sc.setSolicitacao(new SolicitacaoCoordenador(parseLong(obj[i++])));
			sc.getSolicitacao().setTipo(new TipoSolicitacao(parseLong(obj[i++])));
			
			sc.setNomeAntigoCurso(parseString(obj[i++]));
			sc.setNomeNovoCurso(parseString(obj[i++]));
			sc.setNovaDataFuncionamento(parseDate(obj[i++]));
			sc.setAntigaDataFuncionamento(parseDate(obj[i++]));
			sc.setDataExecucao(parseDate(obj[i++]));
			
			solicitacoes.add(sc);
		}
		
		return solicitacoes;
	}

}