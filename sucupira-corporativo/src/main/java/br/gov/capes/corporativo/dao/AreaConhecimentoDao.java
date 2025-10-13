package br.gov.capes.corporativo.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.TipoAreaConhecimento;

/**
 * Responsável realizar as consultas que diz respeito às áreas de conhecimento
 * 
 * @author Thalisson Muriel
 *
 */
public class AreaConhecimentoDao extends GenericDao{
	
	
	public static final int  CODIGO_GRANDE_AREA = 1;
	public static final int  NOME_GRANDE_AREA = 2;
	public static final int  ID_GRANDE_AREA = 3;
	
	/**
	 * Retorna todas as {@link AreaConhecimento} baseado de forma projetada
	 * 
	 * @return
	 * @throws DAOException
	 */
	public List<AreaConhecimento> findAllProjetado() throws DAOException{
		
		String hql = "SELECT area.id, area.nome, area.codigo " +
					" FROM AreaConhecimento area " +
					" WHERE area.codigo NOT IN "+ SQLUtil.gerarStringIn(ParametroHelper.getInstance().getParametroLongArray(ParametrosGerais.DADOS_NAO_EXIBIDOS_ARVORE_CONHECIMENTO))
					+ " ORDER BY area.nome ";
		Query q = getEntityManager().createQuery(hql);
		
		List<AreaConhecimento> areas = new ArrayList<AreaConhecimento>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			AreaConhecimento area = new AreaConhecimento();
			area.setId((Long)obj[i++]);
			area.setNome((String)obj[i++]);
			area.setCodigo((String)obj[i++]);
			
			areas.add(area);
		}
		
		return areas;
	}
	
	/**
	 * Recupera todos os tipos de {@link AreaConhecimento} com exceção da Grande Área
	 * 
	 * @return
	 */
	public List<TipoAreaConhecimento> findTiposAreasConhecimento(){
		String hql = "SELECT tipo " +
				"FROM TipoAreaConhecimento tipo " +
				"WHERE tipo.id != :tipo";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("tipo", TipoAreaConhecimento.GRANDE_AREA);
		
		@SuppressWarnings("unchecked")
		List<TipoAreaConhecimento> tipos = q.getResultList();
		
		return tipos;
	}
	
	/**
	 * Recupera todas as {@link AreaConhecimento} de acordo com os tipos.
	 * 
	 * @param idTipo
	 * @return
	 */
	public List<AreaConhecimento> findByTipo(long idTipo, long[] excluidosDaConsulta){
		long[] param = new long[excluidosDaConsulta.length];
		for(int i = 0; i<excluidosDaConsulta.length; i++){
			param[i] = excluidosDaConsulta[i];
		}
		
		String hql = "SELECT area " +
				" FROM AreaConhecimento area " +
				" WHERE area.tipoAreaConhecimento.id = :idTipo " +
				" AND area.codigo NOT IN "+SQLUtil.gerarStringIn(param);
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTipo", idTipo);
		
		@SuppressWarnings("unchecked")
		List<AreaConhecimento> areas = q.getResultList();
		return areas;
}
	
	/**
	 * Verifica se existe uma {@link AreaConhecimento} com o mesmo código
	 * 
	 * @return
	 */
	public boolean existeAreaConhecimento(long idArea, String nome){
		String hql = "SELECT area " +
				"FROM AreaConhecimento area " +
				"WHERE (1=1) ";
		
		if(idArea > 0)
			hql += " AND area.id != :idArea ";
		
		if(nome != null)
			hql += " AND upper ( area.nome ) = :nome ";
		
		Query q = getEntityManager().createQuery(hql);
		
		if(idArea > 0)
			q.setParameter("idArea", idArea);
		
		if(nome != null)
			q.setParameter("nome", nome.toUpperCase());
		
		@SuppressWarnings("unchecked")
		List<AreaConhecimento> areas = q.getResultList();
		
		if(areas != null && !areas.isEmpty())
			return true;
		else
			return false;
	}

	/**
	 * Método que busca a {@link AreaConhecimento} com base no nome
	 * 
	 * @param nome
	 * @return
	 */
	public AreaConhecimento findAreaConhecimentoByCodigo(String codigo){
		String sql = "SELECT " +
					 "	area.id_area_conhecimento, area.cd_area_conhecimento " +
					 " FROM corporativo.area_conhecimento area " +
					 " WHERE upper (trim(area.cd_area_conhecimento)) = :codigo ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("codigo", codigo.toUpperCase());
		q.setMaxResults(1);
		@SuppressWarnings("unchecked")
		List<Object[]> resultados = q.getResultList();
		
		List<AreaConhecimento> areas = new ArrayList<AreaConhecimento>();
		
		for(Object[]obj: resultados){
			int i = 0;
			AreaConhecimento area = new AreaConhecimento();
			area.setId(((BigDecimal)obj[i++]).longValue());
			area.setNome((String)obj[i++]);
			areas.add(area);
		}
		
		if(!ValidatorUtil.isEmpty(areas))
			return areas.get(0);
		
		return null;		
	}
	
	
	/**
	 * Recupera todas as {@link AreaConhecimento} filhas de uma determinada área pai de conhecimento
	 * 
	 * @param idAreaPai
	 * @return
	 */
	public List<AreaConhecimento> findByAreaPai(long idAreaPai) {
		String hql = "SELECT area.id, area.nome, area.codigo, " +
				" area.areaConhecimento.id, area.tipoAreaConhecimento.id " +
				" FROM AreaAvaliacaoConhecimento aac " +
				" JOIN aac.areaConhecimento area " +
				" WHERE area.areaConhecimento.id = :idAreaPai " +
				" AND aac.dtExclusao is null";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAreaPai", idAreaPai);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<AreaConhecimento> areas = new ArrayList<AreaConhecimento>();
		
		for (int i = 0; i < lista.size(); i++) {
			AreaConhecimento a = new AreaConhecimento();
			a.setTipoAreaConhecimento(new TipoAreaConhecimento());
			a.setAreaConhecimento(new AreaConhecimento());
			
			Object[] obj = (Object[]) lista.get(i);
			
			a.setId((Long)obj[0]);
			a.setNome((String)obj[1]);
			a.setCodigo((String)obj[2]);
			a.getAreaConhecimento().setId(((Long)obj[3]) > 0 ? (Long)obj[3] : 0);
			a.getTipoAreaConhecimento().setId((Long)obj[4]);
			
			areas.add(a);
		}
		
		
		return areas;
	}
	
	/**
	 * Recupera todas as áreas filhas de uma determinada área pai de conhecimento.
	 * Utilizado ao gerar o código de uma área de conhecimento, logo criei um método para
	 * ser utilizado somente lá (Mário Melo)
	 * 
	 * @param idAreaPai
	 * @return
	 */
	public List<AreaConhecimento> findByAreaPaiGeracaoCodigo(long idAreaPai) {
		String hql = "SELECT area.id, area.nome, area.codigo, " +
				"area.areaConhecimento.id, area.tipoAreaConhecimento.id " +
				"FROM AreaConhecimento area " +
				"WHERE area.areaConhecimento.id = :idAreaPai ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAreaPai", idAreaPai);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<AreaConhecimento> areas = new ArrayList<AreaConhecimento>();
		
		for (int i = 0; i < lista.size(); i++) {
			AreaConhecimento a = new AreaConhecimento();
			a.setTipoAreaConhecimento(new TipoAreaConhecimento());
			a.setAreaConhecimento(new AreaConhecimento());
			
			Object[] obj = (Object[]) lista.get(i);
			
			a.setId((Long)obj[0]);
			a.setNome((String)obj[1]);
			a.setCodigo((String)obj[2]);
			a.getAreaConhecimento().setId(((Long)obj[3]) > 0 ? (Long)obj[3] : 0);
			a.getTipoAreaConhecimento().setId((Long)obj[4]);
			
			areas.add(a);
		}
		
		
		return areas;
	}
	
	/**
	 * Recupera as {@link AreaConhecimento} que são grande áreas, de acordo com o nome/código
	 * 
	 * @param codigoNome
	 * @param idTipo
	 * @param excetoGrandeAreas
	 * @return
	 * @throws DAOException 
	 */
	public List<AreaConhecimento> findGrandeAreaNomeCodigoTipo(String codigoNome) throws DAOException{
		boolean whereCodigoNome = (codigoNome != null && !codigoNome.isEmpty() ? true : false);
		
		String hql = "SELECT area.id, area.nome, area.codigo, area.tipoAreaConhecimento.id " +
				"FROM AreaConhecimento area " +
				"WHERE (1=1) ";
		
		if(whereCodigoNome)
			hql += "AND (UPPER(area.nome) LIKE :nome OR area.codigo LIKE :codigo) " ;
		
		hql += " AND area.tipoAreaConhecimento.id = :idTipo ";
		hql += " AND area.codigo NOT IN "+ SQLUtil.gerarStringIn(ParametroHelper.getInstance().getParametroLongArray(ParametrosGerais.DADOS_NAO_EXIBIDOS_ARVORE_CONHECIMENTO));
		
		Query q = getEntityManager().createQuery(hql);
		
		if(whereCodigoNome) {
			q.setParameter("nome", "%"+codigoNome.toUpperCase()+"%");
			q.setParameter("codigo", "%"+codigoNome.toUpperCase()+"%");
		}
		
		q.setParameter("idTipo", TipoAreaConhecimento.GRANDE_AREA);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<AreaConhecimento> areas = new ArrayList<AreaConhecimento>();
		
		for(int i = 0; i < lista.size(); i++){
			AreaConhecimento area = new AreaConhecimento();
			area.setTipoAreaConhecimento(new TipoAreaConhecimento());
			
			Object[] obj = (Object[]) lista.get(i);
			
			area.setId((Long)obj[0]);
			area.setNome((String)obj[1]);
			area.setCodigo((String)obj[2]);
			
			area.getTipoAreaConhecimento().setId((Long)obj[3]);

			areas.add(area);
		}
		
		return areas;
	}
	
	/**
	 * Recupera as {@link AreaConhecimento}, com exceção das grande áreas, de acordo 
	 * com o nome/código e o tipo
	 * 
	 * @param codigoNome
	 * @param idTipo
	 * @param excetoGrandeAreas
	 * @return
	 */
	public List<AreaConhecimento> findByNomeCodigoTipo(String codigoNome, Long idTipo, boolean excetoGrandeAreas){
		boolean whereCodigoNome = (codigoNome != null && !codigoNome.isEmpty() ? true : false);
		boolean whereTipo = (idTipo != null && idTipo > 0 ? true : false);
		
		String hql = "SELECT area.id, area.nome, area.codigo, area.tipoAreaConhecimento.id " +
				"FROM AreaAvaliacaoConhecimento aac " +
				"JOIN aac.areaConhecimento area " +
				"WHERE aac.dtExclusao IS NULL ";
		
		if(excetoGrandeAreas)
			hql += "AND area.tipoAreaConhecimento.id != :grandeArea ";
		
		if(whereCodigoNome)
			hql += "AND (" + SQLUtil.gerarLikeSemAcentos("area.nome", ":nome") + " OR "
					+ SQLUtil.gerarLikeSemAcentos("area.codigo", ":codigo") + ") ";
		
		if(whereTipo)
			hql += "AND area.tipoAreaConhecimento.id = :idTipo ";
		
		Query q = getEntityManager().createQuery(hql);
		
		if(excetoGrandeAreas)
			q.setParameter("grandeArea", TipoAreaConhecimento.GRANDE_AREA);
		
		if(whereCodigoNome){
			q.setParameter("nome", "%"+codigoNome.toUpperCase()+"%");
			q.setParameter("codigo", "%"+codigoNome.toUpperCase()+"%");
		}
		
		if(whereTipo)
			q.setParameter("idTipo", idTipo);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<AreaConhecimento> areas = new ArrayList<AreaConhecimento>();
		
		for(int i = 0; i < lista.size(); i++){
			AreaConhecimento area = new AreaConhecimento();
			area.setTipoAreaConhecimento(new TipoAreaConhecimento());
			
			Object[] obj = (Object[]) lista.get(i);
			
			area.setId((Long)obj[0]);
			area.setNome((String)obj[1]);
			area.setCodigo((String)obj[2]);
			
			area.getTipoAreaConhecimento().setId((Long)obj[3]);

			areas.add(area);
		}
		
		return areas;
	}
	
	/**
	 * Responsável por realizar uma consulta de acordo com a {@link AreaConhecimento}
	 * e o seu tipo
	 * 
	 * @param nomeAreaConhecimento
	 * @param idTipo
	 * @return
	 */
	public List<AreaConhecimento> findByAreaConhecimentoTipo(String nomeAreaConhecimento, Long idTipo, PaginacaoListagem paginacao){
		boolean whereAreaConhecimento = (nomeAreaConhecimento != null && !nomeAreaConhecimento.isEmpty() ? true : false);
		boolean whereTipo = (idTipo != null && idTipo > 0 ? true : false);
		
		String hql = " SELECT " +
				     "	 DISTINCT area.id_area_conhecimento AS id_area_conhecimento2, "+
					 " area.cd_area_conhecimento AS cd_area_conhecimento2, "+
					 " area.nm_area_conhecimento AS nm_area_conhecimento2, "+ 
					 " area.id_area_pai AS id_area_pai2 , "+
					 " area.ds_usuario_ultima_alteracao AS ds_usuario_ultima_alteracao2, "+
					 " area.dh_ultima_alteracao AS dh_ultima_alteracao2, "+
					 " area.id_area_avaliacao AS id_area_avaliacao2, "+
					 " tac.id_tipo_area_conhecimento AS id_tipo_area_conhecimento2, "+
					 " tac.NM_TIPO_AREA_CONHECIMENTO AS NM_TIPO_AREA_CONHECIMENTO2 ";
		
		String hql2 = " from corporativo.area_conhecimento area " +
					  " LEFT join corporativo.area_avaliacao_conhecimento aac ON (aac.id_area_conhecimento = area.id_area_conhecimento) " +
					  " JOIN corporativo.tipo_area_conhecimento tac on tac.id_tipo_area_conhecimento = area.id_tipo_area_conhecimento "+
			 		  " WHERE (" +
			 		  " (area.id_tipo_area_conhecimento <> " + TipoAreaConhecimento.GRANDE_AREA + " " + 
			 		  " 	AND ( " +
			 		  "		(aac.id_area_avaliacao_conhecimento is not null AND aac.dt_exclusao IS NULL) " +
			 		  " ) " +
			 		  " OR area.id_tipo_area_conhecimento = " + TipoAreaConhecimento.GRANDE_AREA + 
			 		  " ))";
		
		if(whereAreaConhecimento)
			hql2 += "AND UPPER(area.nm_area_conhecimento) LIKE :nomeAreaConhecimento ";
		
		if(whereTipo){
			hql2 += "AND area.id_tipo_area_conhecimento = :idTipo ";
		}
		
		
		
		hql2 += "ORDER BY area.nm_area_conhecimento";
		
		Query q = getEntityManager().createNativeQuery(hql + hql2);
		
		if(whereAreaConhecimento)
			q.setParameter("nomeAreaConhecimento", "%"+nomeAreaConhecimento.toUpperCase()+"%");
		
		if(whereTipo)
			q.setParameter("idTipo", idTipo);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT area.id_area_conhecimento) " + hql2);
			
			if(whereAreaConhecimento)
				count.setParameter("nomeAreaConhecimento", "%"+nomeAreaConhecimento.toUpperCase()+"%");
			
			if(whereTipo)
				count.setParameter("idTipo", idTipo);
			
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		List<AreaConhecimento> areas = new ArrayList<AreaConhecimento>();
 		for(Object[] obj: result){
 			
 			
 			
			int i = 0;
			AreaConhecimento area = new AreaConhecimento();
			area.setId(((BigDecimal)obj[i++]).longValue());
			area.setCodigo((String)obj[i++]);
			area.setNome((String)obj[i++]);
			
			Object idAreaPai = obj[i++];
			area.setAreaConhecimento(new AreaConhecimento());
			
			if(!ValidatorUtil.isEmpty(idAreaPai))
				area.getAreaConhecimento().setId(((BigDecimal)idAreaPai).longValue());
			
			area.setDsUsuarioUltimaAlteracao((String)obj[i++]);
			area.setDhUltimaAlteracao((Date)obj[i++]);
			
			Object idAreaAvaliacao = obj[i++];
			area.setAreaAvaliacao(new AreaAvaliacao());
			
			if(!ValidatorUtil.isEmpty(idAreaAvaliacao))
				area.getAreaAvaliacao().setId(((BigDecimal)idAreaAvaliacao).longValue());
			
			area.setTipoAreaConhecimento(new TipoAreaConhecimento());
			area.getTipoAreaConhecimento().setId(((BigDecimal)obj[i++]).longValue());
			area.getTipoAreaConhecimento().setDenominacao((String)obj[i++]);
			areas.add(area);
		}
 		return areas;
	}
	
	
	public List<AreaConhecimento> findByGrandeArea(){
		
		String hql = " SELECT " +
		             " area.id_area_conhecimento, "+
				     " area.nm_area_conhecimento AS grande_area " +
		             " from corporativo.area_conhecimento area " +
					 " LEFT join corporativo.area_avaliacao_conhecimento aac ON (aac.id_area_conhecimento = area.id_area_conhecimento) " +
					 " JOIN corporativo.tipo_area_conhecimento tac on tac.id_tipo_area_conhecimento = area.id_tipo_area_conhecimento " +
			 		 " WHERE (" +
			 		 " (area.id_tipo_area_conhecimento <> " + TipoAreaConhecimento.GRANDE_AREA + " " + 
			 		 " 	AND ( " +
			 		 "		(aac.id_area_avaliacao_conhecimento is not null AND aac.dt_exclusao IS NULL) " +
			 		 " ) " +
			 		 " OR area.id_tipo_area_conhecimento = " + TipoAreaConhecimento.GRANDE_AREA + 
			 		 " ))" +
		             " AND area.id_tipo_area_conhecimento = 1 " +
			         " ORDER BY area.nm_area_conhecimento " ;
		
		Query q = getEntityManager().createNativeQuery(hql);
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		List<AreaConhecimento> areas = new ArrayList<AreaConhecimento>();
 		for(Object[] obj: result){
 			
 			
 			
			int i = 0;
			AreaConhecimento area = new AreaConhecimento();
			area.setId(((BigDecimal)obj[i++]).longValue());
			area.setNome((String)obj[i++]);
			areas.add(area);
		}
		
		return areas;
	}
	
	
	
	
	/**
	 * Recupera as {@link AreaConhecimento} que são grande áreas
	 * 
	 * @param idAreaConhecimento
	 * @param nomeCodigo
	 * @return
	 */
	public AreaConhecimento findGrandeAreaByIdCodigoNome(Long idAreaConhecimento, String nomeCodigo){
		
		boolean whereIdArea = ValidatorUtil.isEmpty(idAreaConhecimento) ? false : true;
		boolean whereNomeCodigo = ValidatorUtil.isEmpty(nomeCodigo) ? false : true;
		
		String sql = "select distinct ga.id_area_conhecimento, ga.nm_area_conhecimento "
				+ "from corporativo.area_conhecimento ga "
				+ "left join corporativo.area_conhecimento area on (area.id_area_pai = ga.id_area_conhecimento and area.id_tipo_area_conhecimento = "+TipoAreaConhecimento.AREA+") "
				+ "left join corporativo.area_conhecimento subarea on (subarea.id_area_pai = area.id_area_conhecimento and subarea.id_tipo_area_conhecimento = "+TipoAreaConhecimento.SUB_AREA+") "
				+ "left join corporativo.area_conhecimento especialidade on (especialidade.id_area_pai = subarea.id_area_conhecimento and especialidade.id_tipo_area_conhecimento = "+TipoAreaConhecimento.ESPECIALIDADE+") "
				+ "where ga.id_tipo_area_conhecimento = "+TipoAreaConhecimento.GRANDE_AREA+" ";
		
		if (whereIdArea){
			sql+= "   and (ga.id_area_conhecimento = :idAreaConhecimento "
					+ "       or area.id_area_conhecimento = :idAreaConhecimento "
					+ "       or subarea.id_area_conhecimento = :idAreaConhecimento "
					+ "       or especialidade.id_area_conhecimento = :idAreaConhecimento) ";
		}
		
		if (whereNomeCodigo){
			sql+= "   and ((ga.CD_AREA_CONHECIMENTO LIKE :nomeCodigo or ga.NM_AREA_CONHECIMENTO LIKE :nomeCodigo)  "
					+ "       or (area.CD_AREA_CONHECIMENTO LIKE :nomeCodigo or area.NM_AREA_CONHECIMENTO LIKE :nomeCodigo) "
					+ "       or (subarea.CD_AREA_CONHECIMENTO LIKE :nomeCodigo or subarea.NM_AREA_CONHECIMENTO LIKE :nomeCodigo) "
					+ "       or (especialidade.CD_AREA_CONHECIMENTO LIKE :nomeCodigo or especialidade.NM_AREA_CONHECIMENTO LIKE :nomeCodigo))";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (whereIdArea)
			q.setParameter("idAreaConhecimento", idAreaConhecimento);
		
		if (whereNomeCodigo)
			q.setParameter("nomeCodigo", "%"+nomeCodigo+"%");
		
		q.setMaxResults(1);
		
		Object[] result = (Object[]) q.getSingleResult();
		
		AreaConhecimento grandeArea = new AreaConhecimento();
		grandeArea.setId(((BigDecimal)result[0]).longValue());
		grandeArea.setNome((String) result[1]);
		
		return grandeArea;
		
	}
	
	/**
	 * 
	 * Este método retorna todas as hierarquias de áreas de conhecimento para cada grande área.
	 * 
	 * @return
	 */
	public HashMap<AreaConhecimento, List<ArrayList<Long>>> getMapaAreaConhecimentoHierarquias(){		
		
		String sql =
				
				" select distinct ga.id_area_conhecimento, ga.nm_area_conhecimento, trim(SYS_CONNECT_BY_PATH(ga.id_area_conhecimento, ' ')) path "
				+ " from CORPORATIVO.area_conhecimento ga "
				+ " where ga.id_tipo_area_conhecimento =  " + TipoAreaConhecimento.GRANDE_AREA + " "
				+ " connect by prior ga.id_area_pai = ga.id_area_conhecimento "
				+ " order by ga.id_area_conhecimento ";		
		
		Query q = getEntityManager().createNativeQuery(sql);		
		
		HashMap<AreaConhecimento, List<ArrayList<Long>>> mapaAreaConhecimentoHierarquias = new HashMap<AreaConhecimento, List<ArrayList<Long>>>();
		
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){		
			
			int  i = 0;
			Long idAreaConhecimento = ((BigDecimal)obj[i++]).longValue();
			String nomeAreaConhecimento = ( (String) obj[i++] );
			String hierarquiaString = ( (String) obj[i++] );
			
			ArrayList<Long> hierarquia = new ArrayList<Long>();				
			String[] idsArea = hierarquiaString.split(" ");
			for(String idArea : idsArea) {				
				Long id = Long.parseLong(idArea);
				hierarquia.add(id);				
			}							
			
			AreaConhecimento area = new AreaConhecimento(idAreaConhecimento);
			area.setNome(nomeAreaConhecimento);
			
			if(mapaAreaConhecimentoHierarquias.containsKey(area)) {				
				List<ArrayList<Long>> listaHierarquias = mapaAreaConhecimentoHierarquias.get(area);				
				listaHierarquias.add(hierarquia);				
			} else {
				ArrayList<ArrayList<Long>> listaHierarquias = new ArrayList<ArrayList<Long>>();
				listaHierarquias.add(hierarquia);
				mapaAreaConhecimentoHierarquias.put(area, listaHierarquias);				
			}			
		}		
		return mapaAreaConhecimentoHierarquias;		
	}	
	
	
	
	
	/**
	 * 
	 * Função que recebe como entrada o código da área básica do programa e devolve como 
	 * saída um mapa com as seguintes informações sobre área básica:
	 * CODIGO_GRANDE_AREA, NOME_GRANDE_AREA e ID_GRANDE_AREA.
	 * 
	 * @param codigoArea
	 * @return
	 * 
	 */
	public AreaConhecimento getInformacoesGrandeArea(String codigoArea) {		
		
		String sql = "  select corporativo.fc_grande_area_conhecimento(:codigoArea, :CODIGO_GRANDE_AREA), " +
					 "	corporativo.fc_grande_area_conhecimento(:codigoArea, :NOME_GRANDE_AREA), " +
					 "	corporativo.fc_grande_area_conhecimento(:codigoArea, :ID_GRANDE_AREA) " +
					 "	from dual ";		
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("codigoArea", ""+codigoArea+"");
		q.setParameter("CODIGO_GRANDE_AREA", AreaConhecimentoDao.CODIGO_GRANDE_AREA);
		q.setParameter("NOME_GRANDE_AREA", AreaConhecimentoDao.NOME_GRANDE_AREA);
		q.setParameter("ID_GRANDE_AREA", AreaConhecimentoDao.ID_GRANDE_AREA);
		
		q.setMaxResults(1);		
		Object[] result = (Object[]) q.getSingleResult();
		
		AreaConhecimento area = new AreaConhecimento();
		area.setCodigo((String) result[0]);
		area.setNome((String) result[1]);
		area.setId(Long.parseLong((String) result[2]));
		
		return area;
		
	}	
	
	
	 // Método utilizado no portal público.	
	/**
	 * Método responsável pelas consultas de {@link AreaConhecimento}
	 * 
	 * @param nomeArea
	 * @param abrangencia
	 * @param paginacao
	 * @return
	 */
	public List<HashMap<String, Object>> consultaPublica(String nomeArea, long abrangencia, PaginacaoListagem paginacao){
		
		String select = " SELECT area.NM_AREA_CONHECIMENTO, " +
						" area.cd_area_conhecimento, " +
						" tipo.nm_tipo_area_conhecimento ";
		
		String sql = 	" FROM CORPORATIVO.area_conhecimento area " +
						" JOIN CORPORATIVO.tipo_area_conhecimento tipo " +
						" ON area.id_tipo_area_conhecimento = tipo.id_tipo_area_conhecimento " +
						" LEFT JOIN corporativo.area_avaliacao_conhecimento aac " +
						" ON (aac.id_area_conhecimento = area.id_area_conhecimento) " +
						" WHERE (" +
						  " area.id_area_conhecimento NOT IN ( " + 
						  		AreaConhecimento.AREA_NAO_INFORMADA + ", " + AreaConhecimento.GRANDE_AREA_NAO_INFORMADA + ", " + AreaConhecimento.SUB_AREA_NAO_INFORMADA + 
						  		" ) AND " +
				 		  " (area.id_tipo_area_conhecimento <> " + TipoAreaConhecimento.GRANDE_AREA + " " + 
				 		  " 	AND ( " +
				 		  "		(aac.id_area_avaliacao_conhecimento is not null AND aac.dt_exclusao IS NULL) " +
				 		  " ) " +
				 		  " OR area.id_tipo_area_conhecimento = " + TipoAreaConhecimento.GRANDE_AREA + 
				 		  " )) ";
		
		if (!nomeArea.equals(""))
			sql += " AND UPPER(area.NM_AREA_CONHECIMENTO) like :nomeArea";
		
		if (abrangencia > 0)
			sql += " AND tipo.id_tipo_area_conhecimento = :abrangencia ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		if (!nomeArea.equals(""))
			q.setParameter("nomeArea", "%"+nomeArea.toUpperCase()+"%");
		
		if (abrangencia > 0)
			q.setParameter("abrangencia", abrangencia);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(area.id_area_conhecimento) " + sql);
			
			
			if(!nomeArea.equals(""))
				count.setParameter("nomeArea", "%"+nomeArea.toUpperCase()+"%");
			
			if (abrangencia > 0)
				count.setParameter("abrangencia", abrangencia);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<HashMap<String, Object>> areas = new ArrayList<HashMap<String, Object>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			HashMap<String, Object> ac = new HashMap<String, Object>();
			int i = 0;
			ac.put("nome", (String)obj[i++]);
			ac.put("codigo", (String) obj[i++]);
			ac.put("tipoArea", (String)obj[i++]);
			
			areas.add(ac);
		}
		
		return areas;
	}
	
	public List<AreaConhecimento> findAutoCompleteAreaConhecimento(String nome) {

		String hql = 	" SELECT a " +
						" FROM AreaConhecimento a " +
						" WHERE UPPER(a.nome) LIKE :nome ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("nome", "%"+nome.toUpperCase()+"%");
		
		@SuppressWarnings("unchecked")
		List<AreaConhecimento> areas = q.getResultList();
		
		return areas;
	}
	
	public AreaConhecimento findByIdOrCodigo(long id, String codigo) {
		String sql = " SELECT " +
					 "	ac.ID_AREA_CONHECIMENTO, " +
					 "	ac.NM_AREA_CONHECIMENTO, " +
					 "	ac.CD_AREA_CONHECIMENTO " + 
					 " FROM CORPORATIVO.AREA_CONHECIMENTO ac " + 
					 " WHERE 1=2 ";
		
		if (id > 0) {			
			sql += " OR ac.ID_AREA_CONHECIMENTO = :id ";
		}
		if (ValidatorUtil.isNotEmpty(codigo)) {
			sql += " OR ac.CD_AREA_CONHECIMENTO = :codigo ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (id > 0) {			
			q.setParameter("id", id);
		}
		if (ValidatorUtil.isNotEmpty(codigo)) {
			q.setParameter("codigo", codigo);
		}
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			
			AreaConhecimento area = new AreaConhecimento();
			area.setId(parseLong(obj[0]));
			area.setNome(parseString(obj[1]));
			area.setCodigo(parseString(obj[2]));
			
			return area;
		} catch (NoResultException e) {
			return null;
		}
	}
	
}