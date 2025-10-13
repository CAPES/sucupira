package br.gov.capes.sucupira.avaliacao.dao;

import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;

@Stateless
public class TipoAvaliacaoDao {

	@Inject
	private EntityManager em;
	
	@Inject
	@Named("genericDao")
	private GenericDao dao;
	
	public List<TipoAvaliacao> findByIds(long... idsTipo){
		String hql = "SELECT  tipo FROM TipoAvaliacao tipo WHERE "+SQLUtil.gerarStringIn("tipo.id", idsTipo);
		return em.createQuery(hql).getResultList();
	}
	
	public List<TipoAvaliacao> findAll(){
		return dao.findAll(TipoAvaliacao.class);
	}
}
