package br.gov.capes.corporativo.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaAvaliacaoConhecimento;
import br.gov.capes.corporativo.dominio.PessoaFisica;

/**
 * Responsável realizar as consultas que diz respeito às áreas de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
public class AreaAvaliacaoDao extends GenericDao {
	
	
	/**
	 * Retorna a {@link AreaAvaliacao} projetada pelo id
	 * 
	 * @param idArea
	 * @return
	 */
	public AreaAvaliacao findProjetadoById(long idArea){
		String hql = 	" SELECT area.id, area.nome " +
						" FROM AreaAvaliacao area " +
						" WHERE area.id = :idArea ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idArea", idArea);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			
			int i = 0;
			
			AreaAvaliacao area = new AreaAvaliacao((Long)obj[i++]);
			area.setNome((String)obj[i++]);
			
			return area;
		}
		
		return null;
	}
	
	/**
	 * Verifica se uma área de conhecimento já está associada a mais de uma área de avaliação
	 *  
	 * @param idArea
	 * @param codigo
	 * @return
	 */
	public boolean existeAreaConhecimentoAssociada(long idAreaAvaliacao, long idAreaConhecimento){
		String hql = "SELECT a " +
				"FROM AreaAvaliacaoConhecimento a " +
				"WHERE a.dtExclusao IS NULL AND " +
				"a.areaAvaliacao.id != :idAreaAvaliacao AND " +
				"a.areaConhecimento.id = :idAreaConhecimento ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		q.setParameter("idAreaConhecimento", idAreaConhecimento);
		
		@SuppressWarnings("unchecked")
		List<AreaAvaliacao> areas = q.getResultList();
		
		if(areas != null && !areas.isEmpty())
			return true;
		else
			return false;
	}
	
	/**
	 * Responsável por recuperar as {@link AreaAvaliacaoConhecimento} de uma área de avaliação
	 * 
	 * @return
	 */
	public List<AreaAvaliacaoConhecimento> findAreasAvaliacaoConhecimento(long idArea){
		String hql = "SELECT a " +
				"FROM AreaAvaliacaoConhecimento a " +
				"WHERE a.dtExclusao IS NULL AND " +
				"a.areaAvaliacao.id = :idArea";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idArea", idArea);
		
		@SuppressWarnings("unchecked")
		List<AreaAvaliacaoConhecimento> areas = q.getResultList();
		
		return areas;
	}
	
	/**
	 * Recupera as {@link AreaAvaliacaoConhecimento} que foram excluídas
	 * 
	 * @param idArea
	 * @return
	 */
	
	public List<AreaAvaliacaoConhecimento> findAreasAvaliacaoConhecimentoExcluidas(long idArea){
		String hql = "SELECT a " +
				"FROM AreaAvaliacaoConhecimento a " +
				"WHERE a.dtExclusao IS NOT NULL AND " +
				"a.areaAvaliacao.id = :idArea";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idArea", idArea);
		
		@SuppressWarnings("unchecked")
		List<AreaAvaliacaoConhecimento> areas = q.getResultList();
		
		return areas;
	}
	
	/**
	 * Responsável por recuperar todas as {@link AreaAvaliacao}
	 * 
	 * @return
	 */
	public List<AreaAvaliacao> findAllAreasAvaliacao(){
		String hql = "SELECT a.id, a.nome " +
					"FROM AreaAvaliacao a " +
					"WHERE a.id < :idAreaMaxima " +
					"ORDER BY a.nome";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAreaMaxima", AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		for(Object[] obj : result) {
			AreaAvaliacao area = new AreaAvaliacao();
			
			area.setId((Long)obj[0]);
			area.setNome((String)obj[1]);
			
			areas.add(area);
		}
		
		return areas;
	}
	
	/**
	 * Método responsável por recuperar todas as {@link AreaAvaliacao} que estão ativas
	 * 
	 * @return
	 */
	public List<AreaAvaliacao> findAllAtivos(){
		String hql =" SELECT a.id, a.nome " +
					" FROM AreaAvaliacao a " +
					" WHERE a.id < 99 " +
					" ORDER BY a.nome ";		
		Query q = getEntityManager().createQuery(hql);	
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();	
		for(Object[] obj : lista){
			int i = 0;
			
			AreaAvaliacao a = new AreaAvaliacao();
			a.setId((Long)obj[i++]);
			a.setNome((String)obj[i++]);
			
			areas.add(a);
		}
		
		return areas;
	}
	
	/**
	 * Recupera as {@link AreaAvaliacao} de acordo com o nome e o código
	 * 
	 * @param codigoNome
	 * @param idTipo
	 * @return
	 */
	public List<AreaAvaliacao> findProjetadoByNomeCodigoTipo(String codigoNome){
		String hql = " SELECT DISTINCT area.id, area.nome " +
					 " FROM AreaAvaliacao area " +
					 " WHERE " + SQLUtil.gerarLikeSemAcentos("area.nome", ":nome") +
					 " AND area.id < 99 " +
					 " ORDER BY area.nome asc ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("nome", "%"+codigoNome+"%");
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		for (Object[] obj : lista){
			areas.add(new AreaAvaliacao(parseLong(obj[0]), parseString(obj[1])));
			
		}
		
		return areas;
	}
	
	/**
	 * Responsável por realizar uma consulta geral das {@link AreaAvaliacao}
	 * 
	 * @param areaAvaliacao
	 * @param idAreaConhecimento
	 * @param periodoInicial
	 * @param periodoFinal
	 * @return
	 */
	public List<AreaAvaliacao> findGeral(String areaAvaliacao, Long idAreaConhecimento, PaginacaoListagem paginacao){
		boolean whereAreaAvaliacao = (areaAvaliacao != null && !areaAvaliacao.isEmpty() ? true : false);
		boolean whereAreaConhecimento = (idAreaConhecimento != null && idAreaConhecimento > 0 ? true : false);
		
		String select = "SELECT DISTINCT area.id, area.nome ";
		
		String hql = 	" FROM AreaAvaliacao area " +
						" JOIN area.areasConhecimento areaAvaliacaoConhecimento " +
						" WHERE areaAvaliacaoConhecimento.dtExclusao IS NULL ";
		
		if(whereAreaAvaliacao)
			hql += " AND " + SQLUtil.gerarLikeSemAcentos("area.nome", ":areaAvaliacao") + " ";
		
		if(whereAreaConhecimento)
			hql += " AND areaAvaliacaoConhecimento.areaConhecimento.id = :idAreaConhecimento ";
			
		hql += "ORDER BY area.nome ";
		
		Query q = getEntityManager().createQuery(select + hql);
		
		if(whereAreaAvaliacao && areaAvaliacao != null)
			q.setParameter("areaAvaliacao", "%"+ areaAvaliacao.toUpperCase()+"%");
		
		if(whereAreaConhecimento)
			q.setParameter("idAreaConhecimento", idAreaConhecimento);
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(DISTINCT area.id) " + hql);
			
			if(whereAreaAvaliacao && areaAvaliacao != null)
				count.setParameter("areaAvaliacao", "%"+ areaAvaliacao.toUpperCase()+"%");
			
			if(whereAreaConhecimento)
				count.setParameter("idAreaConhecimento", idAreaConhecimento);
					
			paginacao.setTotalRegistros(((Long)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		for(int i = 0; i < lista.size(); i++){
			AreaAvaliacao area = new AreaAvaliacao();
			
			Object[] obj = (Object[]) lista.get(i);
			
			area.setId((Long)obj[0]);
			area.setNome((String)obj[1]);

			areas.add(area);
		}
		
		return areas;
	}
	
	/**
	 * Responsável por realizar o autocomplete das {@link AreaAvaliacao}
	 * 
	 * @param nome
	 * @return
	 */
	public List<AreaAvaliacao> findAutoCompleteAreaAvaliacao(String nome) {

		String hql = 	" SELECT a " +
						" FROM AreaAvaliacao a " +
						" WHERE UPPER(a.nome) LIKE :nome ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("nome", "%"+nome.toUpperCase()+"%");
		
		@SuppressWarnings("unchecked")
		List<AreaAvaliacao> areas = q.getResultList();
		
		return areas;
	}
	
	/**
	 * Recupera as {@link AreaAvaliacao} vinculadas à propostas de novos cursos
	 * 
	 * @return
	 */
	public List<AreaAvaliacao> findVinculadasProposta(Long idArea, boolean minterDinter, List<Long> idsSituacoes){
		String hql = 	" SELECT DISTINCT area.id, area.nome ";
		
		if(minterDinter){
			hql +=	" FROM PropostaMinterDinter proposta " +
					" JOIN proposta.programa programa " +
					" JOIN programa.areaConhecimento areaConhecimento " +
					" JOIN areaConhecimento.areaAvaliacao area ";
		}else{
			 hql +=	" FROM PropostaPrograma proposta " +
					" JOIN proposta.areaAvaliacao area ";
					
		}
		
		hql += " WHERE area.id < :idAreaMaxima ";
		
		if(!isEmpty(idsSituacoes))
			hql +=	" AND " + SQLUtil.gerarStringIn("proposta.situacao.tipo.id", idsSituacoes);
		
		if(idArea != null)
			hql += " AND area.id = :idArea ";
		
		hql += " ORDER BY area.nome ";	
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAreaMaxima", AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO);
		
		if(idArea != null)
			q.setParameter("idArea", idArea);
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();	
		for(Object[] obj : lista){
			int i = 0;
			
			AreaAvaliacao a = new AreaAvaliacao();
			a.setId((Long)obj[i++]);
			a.setNome((String)obj[i++]);
			
			areas.add(a);
		}
		
		return areas;
	}
	
	/**
	 * Recupera as {@link AreaAvaliacao} de um coordenador de área.
	 * 
	 * @param idPessoa
	 * @return
	 * @throws DAOException
	 */
	public List<AreaAvaliacao> findByCoordenador(long idPessoa) throws DAOException{
		try {
			String hql = "SELECT area " +
					"FROM AreaAvaliacao area " +
					"INNER JOIN area.coordenador pessoa " +
					"WHERE pessoa.id = :idPessoa";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idPessoa", idPessoa);
			
			@SuppressWarnings("unchecked")
			List<AreaAvaliacao> areas = q.getResultList();
			
			return areas;
		} catch (NoResultException e) {
			return null;
		}		
	}
	
	
	/**
	 * Recupera as {@link AreaAvaliacao} de um coordenador de área adjunto.
	 * 
	 * @param idPessoa
	 * @return
	 * @throws DAOException
	 */
	public List<AreaAvaliacao> findByCoordenadorAdjunto(long idPessoa) throws DAOException{
		try {
			String hql = "SELECT area " +
					"FROM AreaAvaliacao area " +
					"INNER JOIN area.adjunto pessoa " +
					"WHERE pessoa.id = :idPessoa";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idPessoa", idPessoa);
			
			@SuppressWarnings("unchecked")
			List<AreaAvaliacao> areas = q.getResultList();			
			return areas;
		} catch (NoResultException e) {
			return null;
		}		
	}
	
	
	/**
	 * Recupera as {@link AreaAvaliacao} de um coordenador de área temática.
	 * 
	 * @param idPessoa
	 * @return
	 * @throws DAOException
	 */
	public List<AreaAvaliacao> findByCoordenadorTematica(long idPessoa) throws DAOException{
		try {
			
			String hql = "SELECT area.ID_AREA_AVALIACAO, "
					+ "			 area.NM_AREA_AVALIACAO, "
					+ "			 area.ID_PESSOA_COORDENADOR, "
					+ "			 area.ID_PESSOA_ADJUNTO, "
					+ "          area.NR_COTA "
					+ "FROM CORPORATIVO.AREA_AVALIACAO area "
					+ "INNER JOIN CORPORATIVO.COORDENACAO_AREA ca ON ca.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO AND ca.TP_COORDENACAO_AREA = 'P' "
					+ "INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP ON RP.ID_RELACIONAMENTO = ca.ID_RELACIONAMENTO_PESSOA "
					+ "INNER JOIN CORPORATIVO.PAPEL_PESSOA pp ON pp.ID_PAPEL_PESSOA = RP.ID_SUB_PAPEL "
					+ "INNER JOIN CORPORATIVO.PESSOA p ON p.ID_PESSOA = pp.ID_PESSOA "
					+ "WHERE ca.tp_coordenacao_area = 'P' AND (ca.DT_FIM_COORDENACAO IS NULL OR ca.DT_FIM_COORDENACAO >= sysdate ) AND  pp.ID_PESSOA = :idPessoa ";
			/*String hql = "SELECT area " +
					"FROM AreaAvaliacao area " +
					"INNER JOIN area.adjunto pessoa " +
					"WHERE pessoa.id = :idPessoa";*/
			
			Query q = getEntityManager().createNativeQuery(hql);
			q.setParameter("idPessoa", idPessoa);
			
			@SuppressWarnings("unchecked")
			
			List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();	
			List<Object[]> lista = q.getResultList();
			for (Object[] obj : lista) {
				int i = 0;
				
				AreaAvaliacao area = new AreaAvaliacao();
				
				area.setId(parseLong(parseLong(obj[i++])));
				area.setNome(parseString(obj[i++]));
				area.setCoordenador(new PessoaFisica(parseLong(obj[i++])));
				area.setAdjunto(new PessoaFisica(parseLong(obj[i++])));
				area.setNrCota(parseShort(obj[i++]));
				
				areas.add(area);
			}
			return areas;
		} catch (NoResultException e) {
			return null;
		}		
	}
	
	/**
	 * Recupera as {@link AreaAvaliacao} de um coordenador de área adjunto Profissional.
	 * 
	 * @param idPessoa
	 * @return
	 * @throws DAOException
	 */
	public List<AreaAvaliacao> findByCoordenadorAdjuntoProfissional(long idPessoa) throws DAOException{
		try {
			String hql = "SELECT area " +
					"FROM AreaAvaliacao area " +
					"INNER JOIN area.adjuntoProfissional pessoa " +
					"WHERE pessoa.id = :idPessoa";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idPessoa", idPessoa);
			
			@SuppressWarnings("unchecked")
			List<AreaAvaliacao> areas = q.getResultList();			
			return areas;
		} catch (NoResultException e) {
			return null;
		}		
	}
	
	
	
	
	
	/**
	 * Método responsável pelas consultas referentes a {@link AreaAvaliacao}
	 * 
	 * @param nomeAreaAvaliacao
	 * @param idAreaConhecimento
	 * @param paginacao
	 * @return
	 */
	public List<HashMap<String, Object>> consultaPublica(String nomeAreaAvaliacao, long idAreaConhecimento, PaginacaoListagem paginacao){
		
		String select = " SELECT distinct areaAvaliacao.id_area_avaliacao, areaAvaliacao.nm_area_avaliacao, pessoa.nm_pessoa, areaAvaliacao.ds_email_area_avaliacao ";
		
		String sql = " FROM CORPORATIVO.area_avaliacao areaAvaliacao " +
					 " JOIN CORPORATIVO.pessoa pessoa " +
					 " ON areaAvaliacao.id_pessoa_coordenador = pessoa.id_pessoa " +
					 " JOIN CORPORATIVO.area_avaliacao_conhecimento areaAvaliacaoConhecimento " +
					 " ON areaAvaliacao.id_area_avaliacao = areaAvaliacaoConhecimento.id_area_avaliacao " +
					 " WHERE areaAvaliacao.id_area_avaliacao < 99 ";
		
		if (!nomeAreaAvaliacao.equals(""))
			sql += " AND UPPER(areaAvaliacao.nm_area_avaliacao) like :nomeAreaAvaliacao ";
		
		if (idAreaConhecimento > 0)
			sql += " AND areaAvaliacaoConhecimento.id_area_conhecimento = :idAreaConhecimento ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		if (!nomeAreaAvaliacao.equals(""))
			q.setParameter("nomeAreaAvaliacao", "%"+nomeAreaAvaliacao.toUpperCase()+"%");
		
		if (idAreaConhecimento > 0)
			q.setParameter("idAreaConhecimento", idAreaConhecimento);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT areaAvaliacao.id_area_avaliacao) " + sql);
			
			
			if (!nomeAreaAvaliacao.equals(""))
				count.setParameter("nomeAreaAvaliacao", "%"+nomeAreaAvaliacao.toUpperCase()+"%");
			
			if (idAreaConhecimento > 0)
				count.setParameter("idAreaConhecimento", idAreaConhecimento);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<HashMap<String, Object>> areasAvaliacao = new ArrayList<>();
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			HashMap<String, Object> av = new HashMap<String, Object>();
			av.put("idArea", ((BigDecimal) obj[0]).longValue());
			av.put("nome", (String) obj[1]);
			av.put("nomeCoordenador", (String)obj[2]);
			av.put("email",(String)obj[3]);
			
			areasAvaliacao.add(av);
		}
			
		return areasAvaliacao;
	}
	
	/**
	 * Encontra determinada {@link AreaAvaliacao}
	 * 
	 * @param idAreaAvaliacao
	 * @return
	 */
	public AreaAvaliacao findAreaAvaliacao(long idAreaAvaliacao){
		
		String select = " SELECT distinct areaAvaliacao.id_area_avaliacao, " +
						" areaAvaliacao.nm_area_avaliacao, " +
						" areaAvaliacao.ds_email_area_avaliacao, " +
						" pessoa.nm_pessoa, " +
						" pessoa.id_pessoa, " +
						" adjunto.nm_pessoa as nomeAdjunto, " +
						" adjunto.id_pessoa as idAdjunto, " +
						" adjuntoP.nm_pessoa as nomeAdjuntoP, " +
						" adjuntoP.id_pessoa as idAdjuntoP ";
		String sql = " FROM CORPORATIVO.area_avaliacao areaAvaliacao " +
					 " LEFT JOIN CORPORATIVO.pessoa pessoa " +
					 " ON areaAvaliacao.id_pessoa_coordenador = pessoa.id_pessoa" + 
					 " LEFT JOIN CORPORATIVO.pessoa adjunto " +
					 " ON areaAvaliacao.id_pessoa_adjunto = adjunto.id_pessoa " +
					 " LEFT JOIN CORPORATIVO.pessoa adjuntoP " +
					 " ON areaAvaliacao.id_pessoa_adjunto_profis = adjuntoP.id_pessoa " +
					 " JOIN CORPORATIVO.area_avaliacao_conhecimento areaAvaliacaoConhecimento " +
					 " ON areaavaliacao.id_area_avaliacao = areaAvaliacaoConhecimento.id_area_avaliacao ";
		
		sql += " WHERE areaAvaliacao.id_area_avaliacao = :idAreaAvaliacao ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		
		AreaAvaliacao area = new AreaAvaliacao();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		if(ValidatorUtil.isEmpty(lista)){
			return null;
		}
		
		Object[] obj = lista.get(0);
		
		int i = 0;
		
		area.setId(((BigDecimal)obj[i++]).longValue());
		area.setNome((String) obj[i++]);
		area.setEmail((String) obj[i++]);
		
		if(!ValidatorUtil.isEmpty((String)obj[i])){
			PessoaFisica coordenador = new PessoaFisica();
			coordenador.setNmPessoa((String) obj[i++]);
			coordenador.setId(((BigDecimal)obj[i++]).longValue());
			area.setCoordenador(coordenador);
		} else 
			i += 2;
		
		if(!ValidatorUtil.isEmpty((String)obj[i])){
			PessoaFisica adjunto = new PessoaFisica();
			adjunto.setNmPessoa((String) obj[i++]);
			adjunto.setId(((BigDecimal)obj[i++]).longValue());
			area.setAdjunto(adjunto);
		} else
			i += 2;
		
		if(!ValidatorUtil.isEmpty((String)obj[i])){
			PessoaFisica adjuntoP = new PessoaFisica();
			adjuntoP.setNmPessoa((String) obj[i++]);
			adjuntoP.setId(((BigDecimal)obj[i++]).longValue());
			area.setAdjuntoProfissional(adjuntoP);
		}
		
		return area;
		
	}

	
	/**
	 * Método responsável por recuperar as Áreas de Conhecimento associadas as
	 * {@link AreaAvaliacao}
	 * 
	 * @param idAreaAvaliacao
	 * @return
	 */
	public Collection<HashMap<String, Object>> findAreasConhecimento(long idAreaAvaliacao){
		
		String select = " SELECT distinct areaConhecimento.id_area_conhecimento, " +
						" areaConhecimento.cd_area_conhecimento, " +
						" areaConhecimento.nm_area_conhecimento, " +
						" tipoareaconhecimento.nm_tipo_area_conhecimento ";
		
		String sql = " FROM CORPORATIVO.area_avaliacao_conhecimento areaAvaliacaoConhecimento " +
					 " JOIN CORPORATIVO.area_conhecimento areaConhecimento " +
					 " ON areaAvaliacaoConhecimento.id_area_avaliacao = areaConhecimento.id_area_avaliacao " +
					 " JOIN CORPORATIVO.tipo_area_conhecimento tipoAreaConhecimento " +
					 " ON areaConhecimento.id_tipo_area_conhecimento = tipoAreaConhecimento.id_tipo_area_conhecimento " +
					 " WHERE areaavaliacaoconhecimento.id_area_avaliacao = :idAreaAvaliacao ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		
		Collection<HashMap<String, Object>> areasAvaliacaoConhecimento = new ArrayList<HashMap<String, Object>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			HashMap<String, Object> ac = new HashMap<String, Object>();
			ac.put("id", ((BigDecimal)obj[0]).longValue());
			ac.put("codigo",(String) obj[1]);
			ac.put("nome", (String) obj[2]);
			ac.put("tipoArea", (String) obj[3]);
			
			HashMap<String, Object> aac = new HashMap<String, Object>();
			aac.put("areaConhecimento", ac);
			areasAvaliacaoConhecimento.add(aac);
		}
				
		return areasAvaliacaoConhecimento;
	}
	
	public List<AreaAvaliacao> findAllProjetada(){
		
		String select = " SELECT areaAvaliacao.id_area_avaliacao, " +
						" areaAvaliacao.nm_area_avaliacao, " +
						" areaAvaliacao.ds_email_area_avaliacao, " +
						" pessoa.nm_pessoa, " +
						" pessoa.id_pessoa, " +
						" adjunto.nm_pessoa as nomeAdjunto, " +
						" adjunto.id_pessoa as idAdjunto, " +
						" adjuntoP.nm_pessoa as nomeAdjuntoP, " +
						" adjuntoP.id_pessoa as idAdjuntoP ";
		String sql = " FROM CORPORATIVO.area_avaliacao areaAvaliacao " +
					 " LEFT JOIN CORPORATIVO.pessoa pessoa " +
					 " ON areaAvaliacao.id_pessoa_coordenador = pessoa.id_pessoa" + 
					 " LEFT JOIN CORPORATIVO.pessoa adjunto " +
					 " ON areaAvaliacao.id_pessoa_adjunto = adjunto.id_pessoa " +
					 " LEFT JOIN CORPORATIVO.pessoa adjuntoP " +
					 " ON areaAvaliacao.id_pessoa_adjunto_profis = adjuntoP.id_pessoa " ;
		
		sql += " WHERE areaAvaliacao.id_area_avaliacao < :idAreaMaxima ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idAreaMaxima", AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO);
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			AreaAvaliacao area = new AreaAvaliacao();
			area.setId(parseLong(obj[i++]));
			area.setNome(parseString( obj[i++]));
			area.setEmail(parseString( obj[i++]));
			
			PessoaFisica coordenador = new PessoaFisica();
			coordenador.setNmPessoa(parseString( obj[i++]));
			coordenador.setId(parseLong(obj[i++]));
			area.setCoordenador(coordenador);
			
			PessoaFisica adjunto = new PessoaFisica();
			adjunto.setNmPessoa(parseString( obj[i++]));
			adjunto.setId(parseLong(obj[i++]));
			area.setAdjunto(adjunto);
			
			PessoaFisica adjuntoP = new PessoaFisica();
			adjuntoP.setNmPessoa(parseString( obj[i++]));
			adjuntoP.setId(parseLong(obj[i++]));
			area.setAdjuntoProfissional(adjuntoP);
			
			areas.add(area);
		}
		
		return areas;
		
	}

	public Long findAreaAvaliacaoIdByProgramaId(long idPrograma) {
		String sql = "SELECT areaAvaliacao.ID_AREA_AVALIACAO " +
				"FROM ppg_gestao.PROGRAMA_PPG ppg " +
				"         JOIN corporativo.area_conhecimento areaConhecimento " +
				"              ON areaConhecimento.id_area_conhecimento = ppg.ID_AREA_CONHECIMENTO_ATUAL " +
				"         JOIN corporativo.area_avaliacao areaAvaliacao " +
				"              ON areaAvaliacao.id_area_avaliacao = areaConhecimento.id_area_avaliacao " +
				"where ppg.ID_PROGRAMA = :idPrograma ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		return parseLong(q.getSingleResult());
	}
	
}