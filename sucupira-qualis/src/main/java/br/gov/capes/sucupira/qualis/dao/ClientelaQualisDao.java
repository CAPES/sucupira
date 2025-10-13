package br.gov.capes.sucupira.qualis.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_qualis.adapter.dao.IClientelaQualisDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dominio.ClientelaQualis;

/**
 * Responsável realizar as consultas que diz respeito às clientelas do qualis.
 *
 * @author Thalisson Muriel
 *
 */
public class ClientelaQualisDao extends GenericDao implements IClientelaQualisDao{
	
	/**
	 * Verifica se já existe uma clientela qualis já cadastrada.
	 * 
	 * @param idClientela
	 * @param idEvento
	 * @param idArea
	 * @return
	 */
	public boolean existeClientelaQualis(long idClientela, long idEvento, long idArea){
		try {
			String hql = " SELECT COUNT(clientela.id) " +
					"FROM ClientelaQualis clientela " +
					"WHERE clientela.evento.id = :idEvento " +
					"AND clientela.area.id = :idArea ";
			
			if(idClientela > 0)
				hql += "AND clientela.id != :idClientela ";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idEvento", idEvento);
			q.setParameter("idArea", idArea);
			
			if(idClientela > 0)
				q.setParameter("idClientela", idClientela);
			
			Long clientelas = (Long)q.getSingleResult();
			
			return clientelas > 0;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Verifica se uma clientela pode ser removida.
	 * 
	 * @param idEvento
	 * @param idArea
	 * @param idTipoClientela
	 * @return
	 */
	public boolean verificaRemocaoClientela(long idEvento, long idArea, long idTipoClientela){
		if(idTipoClientela == TipoProducao.ARTISTICA)
			return verificaRemocaoClientelaArtistico(idEvento, idArea);
		else if(idTipoClientela == TipoProducao.BIBLIOGRAFICA)
			return verificaRemocaoClientelaPeriodico(idEvento, idArea);
		else 
			return false;
	}
	
	/**
	 * Verifica se uma clientela do qualis periódico pode ser removida.
	 * 
	 * @param idEvento
	 * @param idArea
	 * @return
	 */
	private boolean verificaRemocaoClientelaPeriodico(long idEvento, long idArea){
		try {
			String sql = "SELECT COUNT(a.id_acesso_veiculo_publicacao) " +
					"FROM ppg_qualis.acesso_veiculo_publicacao a " +
					"JOIN ppg_qualis.fase_evento_area f " +
					"	ON a.id_evento_area_avaliacao = f.id_fase_evento_area " +
					"where f.id_area_avaliacao = :idArea " +
					"AND f.id_evento_classificacao = :idEvento";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idEvento", idEvento);
			q.setParameter("idArea", idArea);
			
			Long clientelas = parseLong(q.getSingleResult());
			
			return clientelas > 0;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Verifica se uma clientela do qualis artístico pode ser removida.
	 * 
	 * @param idEvento
	 * @param idArea
	 * @return
	 */
	private boolean verificaRemocaoClientelaArtistico(long idEvento, long idArea){
		try {
			String sql = "SELECT COUNT(a.id_acesso_producao_intelectual) " +
					"FROM ppg_qualis.acesso_producao_intelectual a " +
					"JOIN ppg_qualis.fase_evento_area f " +
					"	ON a.id_fase_evento_area = f.id_fase_evento_area " +
					"where f.id_area_avaliacao = :idArea " +
					"AND f.id_evento_classificacao = :idEvento";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idEvento", idEvento);
			q.setParameter("idArea", idArea);
			
			Long clientelas = parseLong(q.getSingleResult());
			
			return clientelas > 0;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Responsável por realizar uma consulta geral de clientelas do qualis.
	 * 
	 * @param idEvento
	 * @param idArea
	 * @param dataInicial
	 * @param dataFinal
	 * @param paginacao
	 * @return
	 */
	public List<ClientelaQualis> findGeral(Long idEvento, Long idArea, Date dataInicial, Date dataFinal, PaginacaoListagem paginacao){
		boolean whereEvento = (idEvento != null && idEvento > 0 ? true : false);
		boolean whereArea = (idArea != null && idArea > 0 ? true : false);
		boolean wherePeriodoData = (!isEmpty(dataInicial) && !isEmpty(dataFinal) ? true : false);
		
		String select = "SELECT clientela.id, clientela.evento.id, clientela.evento.nome, " +
				"clientela.area.id, clientela.area.nome, clientela.dataInicial, clientela.dataFinal ";
				
		String hql = " FROM ClientelaQualis clientela " +
					 " WHERE 1 = 1 ";
		
		if(whereEvento)
			hql += "AND clientela.evento.id = :idEvento ";
		
		if(whereArea)
			hql += "AND clientela.area.id = :idArea ";
		
		if(wherePeriodoData)
			hql += "AND  (	(:dataInicial between clientela.dataInicial and clientela.dataFinal) or " +
					 " 		(:dataFinal between clientela.dataInicial and clientela.dataFinal) or " +
					 "		(clientela.dataInicial >= :dataInicial AND clientela.dataFinal <= :dataFinal) )   ";
		else if (dataInicial != null )
			hql += "AND (clientela.dataInicial >= :dataInicial) ";
		else if (dataFinal != null)
			hql += "AND (clientela.dataFinal <= :dataFinal) ";
		
		hql += "ORDER BY clientela.area.nome ";
		
		Query q = getEntityManager().createQuery(select + hql);
		
		if(whereEvento)
			q.setParameter("idEvento", idEvento);
		
		if(whereArea)
			q.setParameter("idArea", idArea);
		
		if(wherePeriodoData) {
			q.setParameter("dataInicial", dataInicial);
			q.setParameter("dataFinal", dataFinal);
		} else if (dataInicial != null ){
			q.setParameter("dataInicial", dataInicial);
		} else if (dataFinal != null) {
			q.setParameter("dataFinal", dataFinal);
		}
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery(" SELECT COUNT(DISTINCT clientela.id) " + hql);
			
			if(whereEvento)
				count.setParameter("idEvento", idEvento);
			
			if(whereArea)
				count.setParameter("idArea", idArea);
			
			if(wherePeriodoData) {
				count.setParameter("dataInicial", dataInicial);
				count.setParameter("dataFinal", dataFinal);
			} else if (dataInicial != null ){
				count.setParameter("dataInicial", dataInicial);
			} else if (dataFinal != null) {
				count.setParameter("dataFinal", dataFinal);
			}
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<ClientelaQualis> clientelas = new ArrayList<ClientelaQualis>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			ClientelaQualis clientela = new ClientelaQualis();
			clientela.inicializaDados();
			clientela.setId((Long)obj[i++]);
			clientela.getEvento().setId((Long)obj[i++]);
			clientela.getEvento().setNome((String)obj[i++]);
			clientela.getArea().setId((Long)obj[i++]);
			clientela.getArea().setNome((String)obj[i++]);
			clientela.setDataInicial((Date)obj[i++]);
			clientela.setDataFinal((Date)obj[i++]);
			
			clientelas.add(clientela);
		}
		
		return clientelas;
	}
	
	/**
	 * Verifica se o consultor possui acesso aos veículos de publicação.
	 * 
	 * @param idPessoa
	 * @return
	 */
	public boolean possuiAcessoVeiculoPublicacao(long idPessoa){
		String sql = "SELECT consultor.id_comissao_clientela_qualis " +
				"FROM ppg_qualis.comissao_clientela_qualis consultor " +
				"JOIN ppg_qualis.clientela_qualis clientela " +
				"	ON consultor.id_clientela_qualis = clientela.id_clientela_qualis " +
				"JOIN corporativo.relacionamento_pessoa relPessoa " +
				"	ON consultor.id_relacionamento = relPessoa.id_relacionamento " +
				"JOIN corporativo.papel_pessoa papel " +
				"	ON relPessoa.id_sub_papel = papel.id_papel_pessoa " +
				"JOIN corporativo.pessoa pessoa " +
				"	ON papel.id_pessoa = pessoa.id_pessoa " +
				"WHERE consultor.in_acesso = :possuiAcesso " +
				"AND pessoa.id_pessoa = :idPessoa " +
				"AND (clientela.dh_inicio_clientela >= :dataAtual OR :dataAtual <= clientela.dh_fim_clientela)";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("possuiAcesso", Boolean.TRUE);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("dataAtual", new Date(), TemporalType.DATE);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		return ValidatorUtil.isNotEmpty(lista);
	}
	
	/**
	 * Recupera as área de avaliação que o consultor possui acesso aos veículos de publicação.
	 * 
	 * @param idRelacionamento
	 * @return
	 */
	public List<AreaAvaliacao> findAreasPossuiAcessoVeiculoPublicacao(long idRelacionamento){
		String sql = "SELECT DISTINCT area.id_area_avaliacao, area.nm_area_avaliacao " +
				"FROM ppg_qualis.comissao_clientela_qualis consultor " +
				"JOIN ppg_qualis.clientela_qualis clientela " +
				"	ON consultor.id_clientela_qualis = clientela.id_clientela_qualis " +
				"JOIN corporativo.area_avaliacao area " +
				"	ON clientela.id_area_avaliacao = area.id_area_avaliacao " +
				"WHERE consultor.in_clientela = :possuiAcesso " +
				"AND consultor.in_acesso = :possuiAcesso " +
				"AND consultor.id_relacionamento = :idRelacionamento " +
				"AND (clientela.dh_inicio_clientela >= :dataAtual OR :dataAtual <= clientela.dh_fim_clientela)";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("possuiAcesso", Boolean.TRUE);
		q.setParameter("idRelacionamento", idRelacionamento);
		q.setParameter("dataAtual", new Date(), TemporalType.DATE);
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			AreaAvaliacao area = new AreaAvaliacao();
			int i = 0;
			
			area.setId(((BigDecimal) obj[i++]).longValue());
			area.setNome((String)obj[i++]);
			
			areas.add(area);
		}
		
		return areas;
	}
	
}