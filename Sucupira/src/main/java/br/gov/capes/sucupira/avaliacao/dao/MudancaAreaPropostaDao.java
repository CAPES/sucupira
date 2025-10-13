package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ParserUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dominio.MudancaAreaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoMudancaAreaProposta;

/**
 * Responsável realizar as consultas que diz respeito às solicitações de mudança de área 
 * da proposta
 *
 * @author Thalisson Muriel
 *
 */
public class MudancaAreaPropostaDao extends GenericDao{
	
	/**
	 * Verifica se existe alguma solicitação de {@link MudancaAreaProposta}
	 * 
	 * @param idProposta
	 * @param idFicha
	 * @return
	 */
	public boolean existeSolicitacaoMudancaAreaEmAndamento(Long idProposta, Long idFicha){
		String hql = "SELECT COUNT(solicitacao.id) " +
				"FROM MudancaAreaProposta solicitacao " +
				"WHERE solicitacao.proposta.id = :idProposta " +
				"AND solicitacao.ficha.id = :idFicha " +
				"AND " + SQLUtil.gerarStringIn("solicitacao.situacao.id", SituacaoMudancaAreaProposta.getSolicitadas());
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProposta", idProposta);
		q.setParameter("idFicha", idFicha);
		
		Long qtdSolicitacoes = (Long)q.getSingleResult();
		
		return qtdSolicitacoes > 0;
	}
	
	/**
	 * Responsável por recuperar todas as {@link MudancaAreaProposta}
	 * 
	 * @param idAreaOrigem
	 * @param situacao
	 * @return
	 */
	public List<MudancaAreaProposta> findGeral(Long numero, Long ano, String programa, List<Long> idsAreaOrigem, List<Long> idsAreaDestino, long situacao){
		boolean whereNumero = (numero != null && numero > 0 ? true : false);
		boolean whereAno = (ano != null && ano > 0 ? true : false);
		boolean wherePrograma = (programa != null && !programa.isEmpty() ? true : false);
		boolean whereAreaOrigem = (idsAreaOrigem != null && !idsAreaOrigem.isEmpty() ? true : false);
		boolean whereAreaDestino = (idsAreaDestino != null && !idsAreaDestino.isEmpty() ? true : false);
		
		String hql = "SELECT solicitacao " +
				"FROM MudancaAreaProposta solicitacao " +
				"LEFT JOIN solicitacao.proposta.programa prog " +
				"WHERE solicitacao.situacao.id = :situacao ";
		
		if(whereNumero)
			hql += "AND solicitacao.proposta.numero = :numero ";
		
		if(whereAno)
			hql += "AND solicitacao.proposta.ano = :ano ";
		
		if(wherePrograma)
			hql += "AND (" +
					"	" + SQLUtil.gerarLikeSemAcentos("solicitacao.proposta.nomePrograma", "('%' || UPPER(:nomePrograma) || '%')") + " " +
					"	OR " + SQLUtil.gerarLikeSemAcentos("prog.nome", "('%' || UPPER(:nomePrograma) || '%')") + " " +
					") ";
		
		if(whereAreaOrigem)
			hql += "AND " + SQLUtil.gerarStringIn("solicitacao.areaOrigem.areaAvaliacao.id", idsAreaOrigem);
		
		if(whereAreaDestino)
			hql += "AND " + SQLUtil.gerarStringIn("solicitacao.areaDestino.areaAvaliacao.id", idsAreaDestino);
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("situacao", situacao);
		
		if(whereNumero)
			q.setParameter("numero", numero);
		
		if(whereAno)
			q.setParameter("ano", ano);
		
		if(wherePrograma)
			q.setParameter("nomePrograma", programa);
		
		@SuppressWarnings("unchecked")
		List<MudancaAreaProposta> solicitacoes = q.getResultList();
		
		return solicitacoes;
	}
	public long findQtdGeral(Collection<Long> idsAreas, long situacao){
		String hql = "SELECT COUNT(solicitacao) " +
				"FROM MudancaAreaProposta solicitacao " +
				"LEFT JOIN solicitacao.proposta.programa prog " +
				"WHERE solicitacao.situacao.id = :situacao ";
		
		if(!ValidatorUtil.isEmpty(idsAreas))
			hql += "AND " + SQLUtil.gerarStringIn("solicitacao.areaOrigem.areaAvaliacao.id", idsAreas);
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("situacao", situacao);
		
		return ParserUtil.parseLong(q.getSingleResult()).longValue();
	}
	
	/**
	 * Responsável por recuperar as {@link MudancaAreaProposta} de acordo com as propostas
	 * 
	 * @param idsPropostas
	 * @param tpEtapa
	 * @param tpAval
	 * @return
	 */
	public Map<Long, MudancaAreaProposta> findMudancaAreaByPropostas (List<Long> idsPropostas, Long tpEtapa, Long subTpEtapa, Long tpAval){
		String sql = "SELECT prop.ID_PROP_PROGRAMA, "
				+ "			 propMudanca.ID_PROP_MUDANCA_AREA, "
				+ "			 sitMudanca.ID_SITUACAO_PROP_MUDANCA_AREA, "
				+ "			 sitMudanca.DS_SITUACAO_PROP_MUDANCA_AREA "
				+ "	  FROM PPG_AVALIACAO.PROP_MUDANCA_AREA propMudanca "
				+ "		JOIN PPG_AVALIACAO.SITUACAO_PROP_MUDANCA_AREA sitMudanca ON sitMudanca.ID_SITUACAO_PROP_MUDANCA_AREA = propMudanca.ID_SITUACAO_PROP_MUDANCA_AREA "
				+ "		JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreen ON propMudanca.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA "
				+ "		JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = fichaPreen.ID_FICHA_AVALIACAO "
				+ "		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO "
				+ "		JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = propMudanca.ID_PROP_PROGRAMA "
				+ "	  WHERE etapa.ID_TP_ETAPA = :tpEtapa "
				+ "		AND etapa.ID_SUBTP_ETAPA = :subTpEtapa "
				+ "		AND etapa.ID_TP_AVALIACAO = :tipoAval "
				+ "		AND "+SQLUtil.gerarStringIn("prop.ID_PROP_PROGRAMA", idsPropostas)
				+ "ORDER BY propMudanca.ID_PROP_MUDANCA_AREA DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tpEtapa", tpEtapa);
		q.setParameter("subTpEtapa", subTpEtapa);
		q.setParameter("tipoAval", tpAval);
		
		List<Object[]> result = q.getResultList();
		
		Map<Long, MudancaAreaProposta> resultado = new HashMap<Long, MudancaAreaProposta>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			MudancaAreaProposta mudancaArea = new MudancaAreaProposta();
			mudancaArea.inicializaDados();
		
			mudancaArea.getProposta().setId(((BigDecimal) obj[i++]).longValue());
			mudancaArea.setId(((BigDecimal) obj[i++]).longValue());
			mudancaArea.getSituacao().setId(((BigDecimal) obj[i++]).longValue());
			mudancaArea.getSituacao().setDescricao((String) obj[i++]);
			
			if (!resultado.containsKey(mudancaArea.getProposta().getId()));
				resultado.put(mudancaArea.getProposta().getId(), mudancaArea);
			
		}
		
		return resultado;
	}
	
}