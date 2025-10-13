package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;

/**
 * DAO para consultas referentes ao Tipo de Participação
 * para o Participante Externo
 * 
 * @author Jusabe Samuel
 *
 */
public class TipoParticipacaoParticipanteExternoDao extends GenericDao{
	
	/**
	 * Responsável por retornar uma lista de {@link TipoParticipacaoParticipanteExterno} 
	 * associadas ao participante de forma projetada
	 * 
	 * @param idParticipante
	 * @return
	 */
	public List<TipoParticipacaoParticipanteExterno> findProjetadoByParticipanteProgIes(long idParticipanteProgIes){
		String hql =	" SELECT tppe.id, tppe.dataInicio, tppe.dataFim, " +
						" tipoParticipacao.id, tipoParticipacao.nome " +
						" FROM TipoParticipacaoParticipanteExterno tppe " +
						" JOIN tppe.tipoParticipacao tipoParticipacao " +
						" WHERE tppe.participanteProgramaIes.id = :idParticipanteProgIes ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idParticipanteProgIes", idParticipanteProgIes);
		
		List<TipoParticipacaoParticipanteExterno> participacoes = new ArrayList<TipoParticipacaoParticipanteExterno>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			TipoParticipacaoParticipanteExterno tppe = new TipoParticipacaoParticipanteExterno();
			tppe.setId((Long)obj[i++]);
			tppe.setDataInicio((Date)obj[i++]);
			tppe.setDataFim((Date)obj[i++]);
			
			tppe.setTipoParticipacao(new TipoParticipacao((Long)obj[i++]));
			tppe.getTipoParticipacao().setNome((String)obj[i++]);
			
			tppe.setParticipanteProgramaIes(new ParticipanteProgramaIes(idParticipanteProgIes));
			
			participacoes.add(tppe);
		}
		
		return participacoes;
	}
	
	/**
	 * Responsável por retornar uma lista de {@link TipoParticipacaoParticipanteExterno} associadas 
	 * ao participante
	 * 
	 * @param idParticipante
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<TipoParticipacaoParticipanteExterno> findByParticipanteProgIes(long idParticipanteProgIes){
		String hql =" SELECT tppe FROM TipoParticipacaoParticipanteExterno tppe " +
				" WHERE tppe.participanteProgramaIes.id = :idParticipanteProgIes ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idParticipanteProgIes", idParticipanteProgIes);
		
		return q.getResultList();
	}

	/**
	 * Responsável por encontrar todos os {@link TipoParticipacaoParticipanteExterno}
	 * 
	 * @param idsParticipanteProgramaIes
	 * @param tiposPartiConsulta
	 * @return
	 */
	public Map<Long, List<TipoParticipacaoParticipanteExterno>> findTiposParticipacaoByParticipantes(Collection<ParticipanteProgramaIes> idsParticipanteProgramaIes, List<TipoParticipacao> tiposPartiConsulta) {
		
		String sql = " SELECT " +
						" tpp.ID_TP_PART_PARTICIPANTE, " +
						" tpp.ID_PARTICIPANTE_PPG_IES, " +
						" tp.id_tp_participacao, " +
						" tp.NM_TP_PARTICIPACAO " +
						
						" FROM ppg_online.TP_PARTICIPACAO_PARTICIPANTE tpp " +
						" INNER JOIN ppg_online.tp_participacao tp ON tp.id_tp_participacao = tpp.ID_TP_PARTICIPACAO " +
						
						" WHERE " + SQLUtil.gerarStringInPersistDB("tpp.ID_PARTICIPANTE_PPG_IES", idsParticipanteProgramaIes);
		
		if(isNotEmpty(tiposPartiConsulta)){
			sql += " AND " + SQLUtil.gerarStringInPersistDB("tpp.ID_TP_PARTICIPACAO", tiposPartiConsulta);
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		
		Map<Long, List<TipoParticipacaoParticipanteExterno>> retorno = new HashMap<Long, List<TipoParticipacaoParticipanteExterno>>();
		for(Object[] obj: resultados){
			int i = 0;
			
			Long idTipoPartPart = ((BigDecimal)obj[i++]).longValue();
			Long idParticipante = ((BigDecimal)obj[i++]).longValue();
			Long idTipoParticipacao = ((BigDecimal)obj[i++]).longValue();
			String nomeTipoParticipacao = ((String)obj[i++]);
			
			TipoParticipacaoParticipanteExterno tpp = new TipoParticipacaoParticipanteExterno();
			tpp.setId(idTipoPartPart);
			tpp.getParticipanteProgramaIes().setId(idParticipante);
			tpp.getTipoParticipacao().setId(idTipoParticipacao);
			tpp.getTipoParticipacao().setNome(nomeTipoParticipacao);
			
			List<TipoParticipacaoParticipanteExterno> tppList = new ArrayList<TipoParticipacaoParticipanteExterno>();
			if(retorno.get(idParticipante) == null){
				tppList.add(tpp);
			}else{
				tppList = retorno.get(idParticipante);
				
				boolean existe = false;
				for(TipoParticipacaoParticipanteExterno tppe : tppList){
					if(tppe.getTipoParticipacao().getId() == idTipoParticipacao){
						existe = true;
						break;
					}
				}
				if(!existe)
					tppList.add(tpp);
			}
			
			retorno.put(idParticipante, tppList);
		}
	
		return retorno;
	}

	/**
	 * Retorna o ultimo tipo de participação do participante externo
	 * @param idParticipanteExterno
	 * @return
	 */
	public TipoParticipacaoParticipanteExterno findUltimoByParticipanteExterno(long idParticipanteExterno) {
		String hql = 	" SELECT tipo " +
						" FROM TipoParticipacaoParticipanteExterno tipo " +
						" WHERE tipo.participanteProgramaIes.id = :idParticipanteExterno " +
						" ORDER BY tipo.dataInicio DESC ";
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idParticipanteExterno", idParticipanteExterno);
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<TipoParticipacaoParticipanteExterno> tipos = q.getResultList();
		if(tipos.isEmpty())
			return null;
		
		return tipos.get(0);
	}
	
	public TipoParticipacaoParticipanteExterno findCoAutorByParticipanteProgramaIes(long idParticipanteProgramaIes, int ano) {
		try {
			String hql = "SELECT tipo " +
					"FROM TipoParticipacaoParticipanteExterno tipo " +
					"WHERE tipo.tipoParticipacao.id = :idTipoParticipacao " +
					"AND tipo.participanteProgramaIes.id = :idParticipanteProgramaIes " +
					"AND (EXTRACT(YEAR FROM tipo.dataInicio) <= :ano AND (tipo.dataFim IS NULL OR EXTRACT(YEAR FROM tipo.dataFim) >= :ano)) " +
					"ORDER BY tipo.dataFim DESC";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idTipoParticipacao", new Long(TipoParticipacao.COAUTOR));
			q.setParameter("ano", ano);
			q.setParameter("idParticipanteProgramaIes", idParticipanteProgramaIes);
			q.setMaxResults(1);
			
			TipoParticipacaoParticipanteExterno tipo = (TipoParticipacaoParticipanteExterno) q.getSingleResult();
			
			return tipo;
		} catch (NoResultException e) {
			return null;
		}
	}
	
}