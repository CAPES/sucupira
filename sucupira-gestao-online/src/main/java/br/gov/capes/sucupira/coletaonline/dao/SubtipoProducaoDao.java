package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.comum.ppg_online.adapter.dominio.TipoProducaoAdapter;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.webqualislegado.dominio.TipoProducaoQualis;

/**
 * Responsável realizar as consultas que diz respeito aos subtipos de produção
 * 
 * @author Thalisson Muriel
 *
 */
public class SubtipoProducaoDao extends GenericDao{
	
	private static final long serialVersionUID = 5235868017649536343L;

	/**
	 * Verifica se já existe um subtipo de produção com o mesmo nome
	 * 
	 * @param idSubtipo
	 * @param idTipo
	 * @param nome
	 * @return
	 */
	public boolean existeSubtipoProducao(long idSubtipo, long idTipo, String nome){
		try {
			String hql = "SELECT COUNT(subtipo.id) " +
					"FROM SubtipoProducao subtipo " +
					"WHERE subtipo.nome = :nome AND " +
					"subtipo.tipo.id = :idTipo ";
			
			if(idSubtipo > 0)
				hql += "AND subtipo.id != :idSubtipo";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("nome", nome.trim().toUpperCase());
			q.setParameter("idTipo", idTipo);
			
			if(idSubtipo > 0)
				q.setParameter("idSubtipo", idSubtipo);
			
			Long subtipos = (Long)q.getSingleResult();
			
			if(subtipos > 0)
				return true;
			else
				return false;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Responsável por recuperar todos os {@link SubtipoProducao}
	 * 
	 * @return
	 */
	public List<SubtipoProducao> findAll(){
		String hql = "SELECT subtipo " +
				"FROM SubtipoProducao subtipo " +
				"WHERE 1 = 1 " +
				"ORDER BY subtipo.tipo.nome, subtipo.nome ";
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<SubtipoProducao> subtipos = q.getResultList();
		
		return subtipos;
	}
	
	/**
	 * Responsável por recuperar todos os {@link SubtipoProducao} de forma projetada
	 * 
	 * @return
	 */
	public List<SubtipoProducao> findAllProjetado(){
		String hql = " SELECT subtipo.id, subtipo.nome " +
				" FROM SubtipoProducao subtipo " +
				" WHERE subtipo.tipo != " + TipoProducao.TRABALHO_CONCLUSAO +
				" AND subtipo.inAtivo = :ativo " +
				" ORDER BY subtipo.tipo.nome, subtipo.nome ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("ativo", true);
		
		List<SubtipoProducao> subtipos = new ArrayList<SubtipoProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj :lista){
			int i = 0;
			SubtipoProducao subTipo = new SubtipoProducao();
			subTipo.setId((Long)obj[i++]);
			subTipo.setNome((String)obj[i++]);
			
			subtipos.add(subTipo);
		}
		
		return subtipos;
	}
	
	/**
	 * Responsável por recuperar todos os {@link SubtipoProducao} ativos de acordo com 
	 * o tipo da produção
	 * 
	 * @param idTipo
	 * @return
	 */
	public List<SubtipoProducao> findByTipoProducao(long idTipo){
		String hql = "SELECT subtipo " +
				"FROM SubtipoProducao subtipo " +
				"WHERE subtipo.inAtivo = :ativo AND " +
				"subtipo.tipo.id = :idTipo " +
				"ORDER BY subtipo.tipo.nome, subtipo.nome ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTipo", idTipo);
		q.setParameter("ativo", true);
		
		@SuppressWarnings("unchecked")
		List<SubtipoProducao> subtipos = q.getResultList();
		
		return subtipos;
	}
	
	
	/**
	 * Responsável por recuperar todos os {@link SubtipoProducao} ativos de acordo com 
	 * a modalidade do programa
	 * 
	 * @param idTipo
	 * @return
	 */
	public List<SubtipoProducao> findTipoProducaoByTipoModalidade(long idTipo, boolean profissional){
		String hql = "SELECT subtipo " +
					 " FROM SubtipoProducao subtipo " +
					 " WHERE subtipo.inAtivo = :ativo " +
					 " AND subtipo.tipo.id = :idTipo " +
					 (profissional ? " " : " AND subtipo.id IN ( :idTese, :idDissertacao ) ") +
					 " ORDER BY  subtipo.nome ";
	
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTipo", idTipo);
		q.setParameter("ativo", true);
		
		if(!profissional) {
			q.setParameter("idTese", SubtipoProducao.TESE);
			q.setParameter("idDissertacao", SubtipoProducao.DISSERTACAO);			
		}
		
		@SuppressWarnings("unchecked")
		List<SubtipoProducao> subtipos = q.getResultList();
		
		return subtipos;
	}
	
	
	
	
	/**
	 * Responsável por recuperar todos os {@link SubtipoProducao} ativos de acordo com o 
	 * tipo da produção de forma projetada
	 * 
	 * @param idTipo
	 * @return
	 */
	public List<SubtipoProducao> findProjetadoByTipoProducao(long idTipo){
		String hql = "SELECT subtipo.id, subtipo.nome " +
				"FROM SubtipoProducao subtipo " +
				"WHERE subtipo.inAtivo = :ativo AND " +
				"subtipo.tipo.id = :idTipo " +
				"ORDER BY subtipo.tipo.nome, subtipo.nome ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTipo", idTipo);
		q.setParameter("ativo", true);
		
		List<SubtipoProducao> subtipos = new ArrayList<SubtipoProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj :lista){
			int i = 0;
			SubtipoProducao subTipo = new SubtipoProducao();
			subTipo.setId((Long)obj[i++]);
			subTipo.setNome((String)obj[i++]);
			
			subtipos.add(subTipo);
		}
		
		return subtipos;
	}
	
	/**
	 * Responsável por recuperar todos os {@link SubtipoProducao} ativos de acordo com o 
	 * tipo da produção estejam associados a algum formulário
	 * 
	 * @param idTipo
	 * @return
	 */
	public List<SubtipoProducao> findByTipoProducaoFormulario(long idTipo){
		String hql = "SELECT DISTINCT(subtipo) " +
				"FROM FormularioProducao formulario " +
				"JOIN formulario.subtipo subtipo " +
				"JOIN subtipo.tipo tipo " +
				"WHERE subtipo.inAtivo = :ativo AND tipo.id = :idTipo " +
				"ORDER BY subtipo.nome ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTipo", idTipo);
		q.setParameter("ativo", true);
		
		@SuppressWarnings("unchecked")
		List<SubtipoProducao> subtipos = q.getResultList();
		
		return subtipos;
	}

	/**
	 * Método que retorna a lista de {@link SubtipoProducao} ativos que possuam referência 
	 * com algum registro de tipo de produção qualis
	 * 
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<SubtipoProducao> findAtivosQualis() {
		String hql = 

				" select distinct subtipo.ID_TP_SUBTP_PRODUCAO, subtipo.NM_TP_SUBTP_PRODUCAO, tipo_producao.nm_tipo_producao " +
				" from ppg_online.TP_SUBTP_PRODUCAO subtipo " +
				" inner join webqualis.tipo_producao tipo_producao on tipo_producao.id_tipo_producao = subtipo.id_tp_producao_qualis " +
				" where subtipo.IN_ATIVO = :ativo and subtipo.ID_TP_PRODUCAO_QUALIS is not null and subtipo.ID_TP_PRODUCAO_QUALIS in ( " +
				  " ( " +
				    " select tipoProducaoQualis.id_tipo_producao " +
					" from WEBQUALIS.TP_IDENTIFICADOR_TP_PROD tipoIdentTipoProd " +
					" inner join webqualis.tipo_producao tipoProducaoQualis on tipoProducaoQualis.id_tipo_producao = tipoIdentTipoProd.ID_TIPO_PRODUCAO " +
					" inner join webqualis.tipo_identificador_veiculo tipoIdentificadorVeiculo on tipoIdentTipoProd.ID_TIPO_IDENTIFICADOR_VEICULO = tipoIdentificadorVeiculo.id_tipo_identificador " +
				  " ) " +
				" ) ";
		
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("ativo", true);
		
		List<SubtipoProducao> subtipos = new ArrayList<SubtipoProducao>();
		
		List<Object[]> lista = q.getResultList();
		for(Object[] obj :lista){
			int i = 0;
			SubtipoProducao subTipo = new SubtipoProducao();
			subTipo.setId( ((BigDecimal)obj[i++]).longValue() );
			subTipo.setNome((String)obj[i++]);
			subTipo.setTipoProducaoQualis(new TipoProducaoQualis());
			subTipo.getTipoProducaoQualis().setNmTipoProducao((String)obj[i++]);
			
			subtipos.add(subTipo);
		}
		
		return subtipos;
	}

	/**
	 * Retorna um hashMap contendo os {@link SubtipoProducao} do lattes relacionada com o 
	 * subtipo Sucupira
	 * 
	 * @return
	 */
	public HashMap<String, SubtipoProducao> getHashSubtipoLattes(){
		String hql = 	" SELECT subTipo.id, subTipo.nome, subTipo.campoLattes " +
						" FROM SubtipoProducao subTipo " +
						" WHERE subTipo.inAtivo = :ativo " +
						" AND subTipo.campoLattes IS NOT NULL ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("ativo", true);

		HashMap<String, SubtipoProducao> map = new HashMap<String, SubtipoProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			SubtipoProducao sub = new SubtipoProducao();
			sub.setId((Long)obj[i++]);
			sub.setNome((String)obj[i++]);
			sub.setCampoLattes((String)obj[i++]);
			
			map.put(sub.getCampoLattes(), sub);
		}
		
		return map;
	}
	
	/**
	 * Responsável por recuperar todos os {@link SubtipoProducao} ativos com exceção aqueles de 
	 * trabalho de conclusão
	 * 
	 * @return
	 */
	public List<SubtipoProducao> findAllExcetoTrabalhoConclusao(){
		String hql = "SELECT subtipo.id, subtipo.nome " +
				"FROM SubtipoProducao subtipo " +
				"WHERE subtipo.inAtivo = :ativo AND " +
				"subtipo.tipo.id != :idTipo " +
				"ORDER BY subtipo.tipo.nome, subtipo.nome ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTipo", TipoProducao.TRABALHO_CONCLUSAO);
		q.setParameter("ativo", true);
		
		List<SubtipoProducao> subtipos = new ArrayList<SubtipoProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj :lista){
			int i = 0;
			SubtipoProducao subTipo = new SubtipoProducao();
			subTipo.setId((Long)obj[i++]);
			subTipo.setNome((String)obj[i++]);
			
			subtipos.add(subTipo);
		}
		
		return subtipos;
	}
	
	/**
	 * Responsável por recuperar todos os {@link SubtipoProducao} de forma projetada
	 * 
	 * @return
	 */
	public Map<TipoProducaoAdapter, List<SubtipoProducao>> findAllTipoSubTipo(){
		String hql = "SELECT subtipo " +
				"FROM SubtipoProducao subtipo " +
				"WHERE subtipo.tipo != " + TipoProducao.TRABALHO_CONCLUSAO +
				"ORDER BY subtipo.tipo.nome, subtipo.nome ";
		
		Query q = getEntityManager().createQuery(hql);
		
		Map<TipoProducaoAdapter, List<SubtipoProducao>> subtipos = new HashMap<TipoProducaoAdapter, List<SubtipoProducao>>();
		
		@SuppressWarnings("unchecked")
		List<SubtipoProducao> lista = q.getResultList();
		for(SubtipoProducao obj :lista){
			
			if (!subtipos.containsKey(obj.getTipo()))
				subtipos.put(obj.getTipo(), new ArrayList<SubtipoProducao>());
			
			if (!subtipos.get(obj.getTipo()).contains(obj))
				subtipos.get(obj.getTipo()).add(obj);
			
		}
		
		return subtipos;
	}
	
}