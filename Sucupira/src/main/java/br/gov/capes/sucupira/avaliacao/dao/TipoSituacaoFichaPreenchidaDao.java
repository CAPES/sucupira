package br.gov.capes.sucupira.avaliacao.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;

/**
 * Responsável por realizar consultas relacionadas aos tipos de situação de ficha preenchida
 * 
 * @author Alysson Lima
 *
 */
public class TipoSituacaoFichaPreenchidaDao extends GenericDao{

	/**
	 * Responsável por recuperar os {@link TipoSituacaoFichaPreenchida} de acordo 
	 * com o módulo 
	 * 
	 * @param moduloCursosNovos
	 * @return
	 */
	public List<TipoSituacaoFichaPreenchida> findTipoSituacaoByModulo(boolean moduloCursosNovos){				
		
		String hql =" SELECT situacao " +
					" FROM TipoSituacaoFichaPreenchida situacao " +
					" Order by situacao.descricao ASC ";

		Query q = getEntityManager().createQuery(hql.toString());

		@SuppressWarnings("unchecked")
		List<TipoSituacaoFichaPreenchida> resultado = q.getResultList();
		List<TipoSituacaoFichaPreenchida> tipoSituacao = new ArrayList<TipoSituacaoFichaPreenchida>();
		
		for(TipoSituacaoFichaPreenchida situacao : resultado){
			if(moduloCursosNovos)
				tipoSituacao.add(situacao);
			else 
				if(!situacao.isChanceladaAvaliacao() && !situacao.isNaoPreenchida() && !situacao.isHomologadaCTC() )
					tipoSituacao.add(situacao);					
		}
				
		return tipoSituacao;		
	}
	
}
