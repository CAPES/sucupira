/**
 * 
 */
package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoCodigoDiscenteSituacao;

/**
 * DAO que realiza a persistência das situações possíveis aos discentes.
 * 
 * @author Daniel Cunha
 *
 */
@Named
public class DiscenteSituacaoDao extends GenericDao{
	
	/**
	 * Retorna o {@link DiscenteSituacao} projetado pelo identificador
	 * 
	 * @param idDiscenteSituacao
	 * @return
	 */
	public DiscenteSituacao findProjetadoById(long idDiscenteSituacao){
		String hql = 	" SELECT situacao.id, situacao.denominacao, " +
						" situacao.codigoValor, situacao.inPossuiTrabalhoAssociado, " +
						" situacao.inAssociadoMatricula " +
						" FROM DiscenteSituacao situacao " +
						" WHERE situacao.id = :idDiscenteSituacao ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDiscenteSituacao", idDiscenteSituacao);
		
		Object[] obj = (Object[]) q.getSingleResult();

		int i = 0;
		
		DiscenteSituacao dc = new DiscenteSituacao();
		dc.setId((Long)obj[i++]);
		dc.setDenominacao((String)obj[i++]);
		dc.setCodigoValor((Character)obj[i++]);
		dc.setInPossuiTrabalhoAssociado((Boolean)obj[i++]);
		dc.setInAssociadoMatricula((Boolean)obj[i++]);
		
		return dc;
	}
	
	/**
	 * Método que retorna a situação de Discentes pelo nome
	 * 
	 * @param denominacao
	 * @return
	 */
	public boolean existeSituacaoByName(String denominacao){
		String hql = "SELECT situacao " +
				"FROM DiscenteSituacao situacao " +
				"WHERE lower(situacao.denominacao) = :denominacao ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("denominacao", denominacao.toLowerCase());
		
		@SuppressWarnings("unchecked")
		List<DiscenteSituacao> situacoes = q.getResultList();
		
		return !situacoes.isEmpty();
	}
	
	/**
	 * Método que retorna os {@link DiscenteSituacao} cadastrados, com a possibilidade 
	 * de busca através do nome
	 * 
	 * @param nome
	 * @return
	 */
	public List<DiscenteSituacao> findStatusDiscente(String denominacao){
		
		String hql = " SELECT situacaoDiscente FROM DiscenteSituacao situacaoDiscente WHERE 1 = 1 ";
		
		if(!ValidatorUtil.isEmpty(denominacao))
			hql += " AND UPPER(situacaoDiscente.denominacao) = :denominacao ";

		hql += " ORDER BY situacaoDiscente.denominacao ";
		
		Query q = getEntityManager().createQuery(hql);
		
		if(!ValidatorUtil.isEmpty(denominacao))
			q.setParameter("denominacao", denominacao.toUpperCase());
		
		@SuppressWarnings("unchecked")
		List<DiscenteSituacao> lista = q.getResultList();
		
		return lista;
	}
	
	/**
	 * Método que retorna as {@link DiscenteSituacao} pela denominação
	 * 
	 * @param denominacao
	 * @return
	 */
	public List<DiscenteSituacao> findStatusDiscenteByDenominacao(String denominacao){
		
		String hql = " SELECT situacaoDiscente.id " +
					 " FROM DiscenteSituacao situacaoDiscente " +
					 " WHERE  UPPER(situacaoDiscente.denominacao) =  :denominacao  ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("denominacao", denominacao.toUpperCase());	
		
		
		List<DiscenteSituacao> situacoes = new ArrayList<DiscenteSituacao>();
		
		@SuppressWarnings("unchecked")
		List<Long> lista = q.getResultList();
		for(Long id : lista){						
			DiscenteSituacao ds = new DiscenteSituacao();
			ds.setId(id);			
			situacoes.add(ds);
		}		
		return situacoes;
	}
	
	
	/**
	 * Retorna a lista das {@link DiscenteSituacao} possíveis para a graduação
	 * @return
	 */
	public List<DiscenteSituacao> getPossiveisGraduacao(){
		
		String hql = 	" SELECT dc.id, dc.denominacao, dc.inAssociadoMatricula, dc.codigoValor " +
						" FROM DiscenteSituacao dc " +
						" WHERE dc.dataFim IS NULL " +
						" AND ( " +
						"	dc.grauAcademico IS NULL " +
						"	OR dc.grauAcademico.id = :idGrauAcademico" +
						" ) " +
						" AND ( " +
						"	( " +
						"		dc.codigoValor = :codigoValor " +
						"		AND dc.inPossuiTrabalhoAssociado = :inPossuiTrabalhoAssociado" +
						"	) " +
						"	OR dc.inAssociadoMatricula = :inAssociadoMatricula " +
						" ) ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idGrauAcademico", GrauAcademico.BACHARELADO);
		q.setParameter("codigoValor", DiscenteSituacao.COD_SAIDA);
		q.setParameter("inPossuiTrabalhoAssociado", false);
		q.setParameter("inAssociadoMatricula", true);
		
		List<DiscenteSituacao> situacoes = new ArrayList<DiscenteSituacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i =0;
			
			DiscenteSituacao ds = new DiscenteSituacao();
			ds.setId((Long)obj[i++]);
			ds.setDenominacao((String)obj[i++]);
			ds.setInAssociadoMatricula((Boolean)obj[i++]);
			ds.setCodigoValor((char)obj[i++]);
			
			situacoes.add(ds);
		}
		
		return situacoes;
	}
	
	/**
	 * Retorna a {@link DiscenteSituacao} baseada no grau acadêmico e no tipo da situacao
	 * @param idGrauAcademico
	 * @param inTipoSituacao
	 * @param tipoSituacao
	 * @param codigoValor
	 * @return
	 */
	public List<DiscenteSituacao> findByGrauTipoSituacaoCodigo(long idGrauAcademico, boolean inTipoSituacao, Character tipoSituacao, Character codigoValor){
		
		String hql = 	" SELECT dc.id, dc.denominacao, dc.inAssociadoMatricula, dc.codigoValor" +
						" FROM DiscenteSituacao dc " +
						" WHERE dc.dataFim IS NULL ";
		
		if (idGrauAcademico == GrauAcademico.MESTRADO_PROFISSIONAL)
			hql += " AND (dc.grauAcademico IS NULL OR dc.grauAcademico.id = :idGrauAcademico OR dc.grauAcademico.id = :idGrauMestradoAcademico) ";
		else if(idGrauAcademico > 0)
			hql += " AND (dc.grauAcademico IS NULL OR dc.grauAcademico.id = :idGrauAcademico) ";
		else
			hql += " AND dc.grauAcademico IS NULL ";
		
		
		if(tipoSituacao != null){
			if(tipoSituacao.equals(DiscenteSituacao.CHAR_MATRICULADO)){
				hql += " AND dc.inAssociadoMatricula = :inAssociadoMatricula ";
			}else if(tipoSituacao.equals(DiscenteSituacao.CHAR_TITULADO))
				hql += " AND dc.inPossuiTrabalhoAssociado = :inPossuiTrabalhoAssociado ";
		}
		
		if(codigoValor != null)
			hql += " AND dc.codigoValor = :codigoValor ";
		
		
		Query q = getEntityManager().createQuery(hql);
		
		if(idGrauAcademico > 0)
			q.setParameter("idGrauAcademico", idGrauAcademico);
		
		if (idGrauAcademico == GrauAcademico.MESTRADO_PROFISSIONAL)
			q.setParameter("idGrauMestradoAcademico", GrauAcademico.MESTRADO_ACADEMICO);
		
		if(tipoSituacao != null){
			if(tipoSituacao.equals(DiscenteSituacao.CHAR_MATRICULADO)){
				q.setParameter("inAssociadoMatricula", inTipoSituacao);
			}else if(tipoSituacao.equals(DiscenteSituacao.CHAR_TITULADO)){
				q.setParameter("inPossuiTrabalhoAssociado", inTipoSituacao);
			}
		}
		
		if(codigoValor != null)
			q.setParameter("codigoValor", codigoValor);
		
		List<DiscenteSituacao> situacoes = new ArrayList<DiscenteSituacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i =0;
			
			DiscenteSituacao ds = new DiscenteSituacao();
			ds.setId((Long)obj[i++]);
			ds.setDenominacao((String)obj[i++]);
			ds.setInAssociadoMatricula((Boolean)obj[i++]);
			ds.setCodigoValor((char)obj[i++]);
			
			situacoes.add(ds);
		}
		
		return situacoes;
	}
	
	/**
	 * Retorna todas as {@link DiscenteSituacao} ativas de forma projetada
	 * 
	 * @return
	 */
	public List<DiscenteSituacao> getAllSituacoesDiscenteAtivas() {
		
		String hql = 	" SELECT dc.id, dc.denominacao, dc.codigoValor " +
						" FROM DiscenteSituacao dc " +
						" WHERE dc.dataFim IS NULL " +
						" ORDER BY dc.denominacao ";

		Query q = getEntityManager().createQuery(hql);
		
		List<DiscenteSituacao> situacoes = new ArrayList<DiscenteSituacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i =0;
			
			DiscenteSituacao ds = new DiscenteSituacao();
			ds.setId((Long)obj[i++]);
			ds.setDenominacao((String)obj[i++]);
			ds.setCodigoValor((Character)obj[i++]);
			
			situacoes.add(ds);
		}
		return situacoes;
		
	}
	
	/**
	 * Método que retorna um mapa com o código de {@link DiscenteSituacao} 
	 * 
	 * @return
	 */
	public HashMap<Character, List<DiscenteSituacao>> getMapCodigoDiscenteSituacao(){
		String hql = 	" SELECT dc.id, dc.codigoValor " +
						" FROM DiscenteSituacao dc " +
						" WHERE dc.dataFim IS NULL ";
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		HashMap<Character, List<DiscenteSituacao>> retorno = new HashMap<Character, List<DiscenteSituacao>>();
		retorno.put(TipoCodigoDiscenteSituacao.ENTRADA.getId(), new ArrayList<DiscenteSituacao>());
		retorno.put(TipoCodigoDiscenteSituacao.SAIDA.getId(), new ArrayList<DiscenteSituacao>());
		retorno.put(TipoCodigoDiscenteSituacao.INVARIACAO.getId(), new ArrayList<DiscenteSituacao>());
		
		for(Object[] obj :lista){
			int i = 0;
			DiscenteSituacao ds = new DiscenteSituacao();
			ds.setId((Long)obj[i++]);
			ds.setCodigoValor((Character)obj[i++]);
			
			if(ds.getCodigoValor().equals(TipoCodigoDiscenteSituacao.ENTRADA.getId()))
				retorno.get(TipoCodigoDiscenteSituacao.ENTRADA.getId()).add(ds);
			else if(ds.getCodigoValor().equals(TipoCodigoDiscenteSituacao.SAIDA.getId()))
				retorno.get(TipoCodigoDiscenteSituacao.SAIDA.getId()).add(ds);
			else if(ds.getCodigoValor().equals(TipoCodigoDiscenteSituacao.INVARIACAO.getId()))
				retorno.get(TipoCodigoDiscenteSituacao.INVARIACAO.getId()).add(ds);
		}
		
		return retorno;
	}
	
	public HashMap<Long, String> getHashIdNome() {
		String sql = 	" SELECT dc.ID_TP_DISCENTE_SITUACAO, dc.NM_TP_DISCENTE_SITUACAO " +
						" FROM ppg_online.TP_SITUACAO_DISCENTE dc " +
						" WHERE dc.DH_FIM IS NULL ";

		Query q = getEntityManager().createNativeQuery(sql);
		
		HashMap<Long, String> mapa = new HashMap<Long, String>();
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		for(Object[] obj: resultados){
			int i = 0;
			
			Long id = ((BigDecimal)obj[i++]).longValue();
			String nome = ((String)obj[i++]);
			
			mapa.put(id, nome);
		}
		
		return mapa;
	}
	
	/**
	 * Retorna o nível do {@link DiscenteSituacao}
	 * 
	 * @param idGrauAcademico
	 * @return
	 */
	public HashMap<Character, HashMap<Long, String>> getHashDiscenteSituacaoGrau(long idGrauAcademico){
		String hql = 	" SELECT discenteSituacao.codigoValor, discenteSituacao.id, discenteSituacao.denominacao " +
						" FROM DiscenteSituacao discenteSituacao " +
						" WHERE discenteSituacao.dataFim IS NULL ";
		
		if(idGrauAcademico > 0){
			hql += 	" AND ( " +
					"	discenteSituacao.grauAcademico IS NULL OR " +
					"	discenteSituacao.grauAcademico.id = :idGrauAcademico" +
					" ) ";
		}else{
			hql += " AND (discenteSituacao.grauAcademico IS NULL) ";
		}
		
		Query q = getEntityManager().createQuery(hql);
		
		if(idGrauAcademico>0)
			q.setParameter("idGrauAcademico", idGrauAcademico);
		
		HashMap<Character, HashMap<Long, String>> mapa = new HashMap<Character, HashMap<Long, String>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		for(Object[] obj: resultados){
			int i = 0;
			
			Character character = ((Character)obj[i++]);
			Long idDiscenteSituacao = ((Long)obj[i++]);
			String nome = ((String)obj[i++]);
			
			if(!mapa.containsKey(character))
				mapa.put(character, new HashMap<Long, String>());
			
			if(!mapa.get(character).containsKey(idDiscenteSituacao))
				mapa.get(character).put(idDiscenteSituacao, nome);
		}
		
		return mapa;
	}
	
	
	/**
	 * Método que retorna uma {@link DiscenteSituacao} com base no código valor passado (Se é entrada, invariação ou saída)
	 * 
	 * @return
	 */
	public DiscenteSituacao findByCodigoValorAtivo(Character codigoValor){
		
		String hql = " SELECT ds FROM DiscenteSituacao ds " +
					 " WHERE ds.codigoValor = :codigoValor " +
					 " AND ds.inPossuiTrabalhoAssociado = :valorTrabalhoAssociado " +
					 " AND ds.dataFim IS NULL ";
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("codigoValor", codigoValor);
		q.setParameter("valorTrabalhoAssociado", Boolean.FALSE);
		q.setMaxResults(1);
		List<DiscenteSituacao> resultados = q.getResultList();
		
		if(!ValidatorUtil.isEmpty(resultados))
			return resultados.get(0);
		
		return null;
	}
}
