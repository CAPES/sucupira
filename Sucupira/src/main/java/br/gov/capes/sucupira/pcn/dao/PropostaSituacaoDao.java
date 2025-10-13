package br.gov.capes.sucupira.pcn.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

public class PropostaSituacaoDao extends GenericDao {

	/**
	 * Responsável por recuperar a situação anterior da proposta
	 * 
	 * @param idProposta
	 * @return
	 */
	public PropostaSituacao findSituacaoAnteriorPropostaPrograma(long idProposta){
		try{
			String sql = "SELECT propSituacao.ID_PROP_SITUACAO,"
					+ "			 tipoSituacao.id_prop_tp_situacao, " +
					"			 tipoSituacao.nm_prop_tp_situacao, "
					+ "			 propSituacao.dh_cadastro "
					+ "	  FROM ppg_pcn.prop_situacao propSituacao "
					+ "		JOIN ppg_pcn.prop_programa propPrograma ON  propSituacao.id_prop_programa = propPrograma.id_prop_programa " +
					"			AND propSituacao.ID_PROP_SITUACAO <> propPrograma.ID_PROP_SITUACAO " +
					"  		JOIN ppg_pcn.prop_tp_situacao tipoSituacao ON  propSituacao.id_prop_tp_situacao = tipoSituacao.id_prop_tp_situacao " +
					"	  WHERE propPrograma.ID_PROP_PROGRAMA = :idProposta " +
					"		ORDER BY propSituacao.dh_cadastro DESC";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idProposta", idProposta);
			q.setMaxResults(1);

			Object[] obj = (Object[]) q.getSingleResult();
			
			PropostaSituacao situacao = new PropostaSituacao();
			situacao.setId(((BigDecimal)obj[0]).longValue());
			situacao.setTipo(new TipoSituacaoProposta(((BigDecimal)obj[1]).longValue()));
			situacao.getTipo().setNome((String) obj[2]);
			situacao.setDataCadastro((Date)obj[3]);

			return situacao;
		}catch(NoResultException e){
			return null;
		}
		
	}
	
	public PropostaSituacao findSituacaoAtualPropostaPrograma(long idProposta) {
		try {
			String sql = "SELECT propSituacao.ID_PROP_SITUACAO,"
					+ "			 tipoSituacao.id_prop_tp_situacao, " 
					+ "			 tipoSituacao.nm_prop_tp_situacao, "
					+ "			 propSituacao.dh_cadastro "
					+ "	  FROM ppg_pcn.prop_situacao propSituacao "
					+ "		JOIN ppg_pcn.prop_programa propPrograma ON propSituacao.ID_PROP_SITUACAO = propPrograma.ID_PROP_SITUACAO " +
					"  		JOIN ppg_pcn.prop_tp_situacao tipoSituacao ON  propSituacao.id_prop_tp_situacao = tipoSituacao.id_prop_tp_situacao " +
					"	  WHERE propPrograma.ID_PROP_PROGRAMA = :idProposta ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idProposta", idProposta);
			q.setMaxResults(1);

			Object[] obj = (Object[]) q.getSingleResult();
			
			PropostaSituacao situacao = new PropostaSituacao();
			situacao.setId(((BigDecimal)obj[0]).longValue());
			situacao.setTipo(new TipoSituacaoProposta(((BigDecimal)obj[1]).longValue()));
			situacao.getTipo().setNome((String) obj[2]);
			situacao.setDataCadastro((Date)obj[3]);
	
			return situacao;
		}catch(NoResultException e){
			return null;
		}
	}
	
	public boolean existeSituacaoHistoricoProposta(long idProposta, long idTipoSituacao){
		
		String sql = "SELECT COUNT(sitAnterior.ID_PROP_SITUACAO)" +
				"	  FROM PPG_PCN.PROP_SITUACAO sitAnterior " +
				"	  WHERE sitAnterior.ID_PROP_TP_SITUACAO = :tpSitucao" +
				"		AND sitAnterior.ID_PROP_PROGRAMA = :idProposta";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tpSitucao", idTipoSituacao);
		q.setParameter("idProposta", idProposta);
		
		return parseInteger(q.getSingleResult()) > 0;
		
	}
	
	public boolean existeSituacaoAssociadaProposta(long idProposta, long idSituacao){
		
		String sql = "SELECT COUNT(sitAnterior.ID_PROP_SITUACAO)" +
				"	  FROM PPG_PCN.PROP_SITUACAO sitAnterior " +
				"	  WHERE sitAnterior.ID_PROP_SITUACAO = :idSitucao" +
				"		AND sitAnterior.ID_PROP_PROGRAMA = :idProposta";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idSitucao", idSituacao);
		q.setParameter("idProposta", idProposta);
		
		return parseInteger(q.getSingleResult()) > 0;
		
	}
	
	public Map<PropostaPrograma, Boolean> existeSituacaoHistoricoProposta(List<Long> idsProposta, long idTipoSituacao){
		
		String sql = " SELECT prop.ID_PROP_PROGRAMA, sit.ID_PROP_SITUACAO " +
					 " FROM PPG_PCN.PROP_PROGRAMA prop" +
					 " 	LEFT JOIN PPG_PCN.PROP_SITUACAO sit ON sit.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA" +
					 "	AND sit.ID_PROP_TP_SITUACAO = :tpSitucao " +
					 " WHERE "+SQLUtil.gerarStringIn("prop.ID_PROP_PROGRAMA", idsProposta);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tpSitucao", idTipoSituacao);
		
		List<Object[]> lista = q.getResultList();
		Map<PropostaPrograma, Boolean> resultado = new HashMap<PropostaPrograma, Boolean>();
		
		for (Object[] obj : lista){
			resultado.put(new PropostaPrograma(parseLong(obj[0])), ValidatorUtil.isNotEmpty(obj[1]) ? true : false);
		}
		
		return resultado;
		
	}
	
	public Map<PropostaPrograma,PropostaSituacao> existeSituacaoAssociadaProposta(List<Long> idsProposta, List<Long> idsSituacao){
		
		String sql = "SELECT sitAnterior.ID_PROP_PROGRAMA,sitAnterior.ID_PROP_SITUACAO" +
				"	  FROM PPG_PCN.PROP_SITUACAO sitAnterior " +
				"	  WHERE " + SQLUtil.gerarStringIn("sitAnterior.ID_PROP_SITUACAO", idsSituacao)+
				"		AND " + SQLUtil.gerarStringIn("sitAnterior.ID_PROP_PROGRAMA", idsProposta);
		
		Query q = getEntityManager().createNativeQuery(sql);
		List<Object[]> lista = q.getResultList();
		
		Map<PropostaPrograma,PropostaSituacao> resultado = new HashMap<>();
		
		for (Object[] obj : lista){
			resultado.put(new PropostaPrograma(parseLong(obj[0])), new PropostaSituacao(parseLong(obj[1])));
		}
		
		return resultado;
		
	}


    /**
     *
     * Retorna as últimas situações de determinada proposta para determinado usuario
     *
     * @param idProposta
     * @param idPessoa
     * @param idsSituacao
     * @return
     */
    public List<PropostaSituacao> getSituacoesPropostaByResponsavelTipos(Long idProposta, Long idPessoa, List<Long> idsSituacao){

        String sql =
                "     SELECT sit.ID_PROP_PROGRAMA, sit.ID_PROP_SITUACAO, sit.ds_prop_situacao, tipoSit.nm_prop_tp_situacao " +
                "	  FROM PPG_PCN.PROP_SITUACAO sit " +
                "     INNER JOIN ppg_pcn.prop_tp_situacao tipoSit on tipoSit.id_prop_tp_situacao = sit.id_prop_tp_situacao  " +
                "	  WHERE " + SQLUtil.gerarStringIn("sit.id_prop_tp_situacao", idsSituacao) +  "" +
                "     AND   sit.ID_PROP_PROGRAMA =  " + idProposta +
                "     AND   sit.id_pessoa_fisica =  " + idPessoa ;

        sql += " ORDER BY sit.dh_cadastro DESC ";


        Query q = getEntityManager().createNativeQuery(sql);
        List<Object[]> lista = q.getResultList();

        List<PropostaSituacao> resultado = new ArrayList<PropostaSituacao>();

        for (Object[] obj : lista){

            int i = 0;

            Long   idProp = parseLong(obj[i++]);
            Long   idSitProp = parseLong(obj[i++]);
            String descricaoSit = parseString(obj[i++]);
            String nomeTipoSituacaoProposta = parseString(obj[i++]);

            PropostaSituacao propostaSituacao = new PropostaSituacao();
            propostaSituacao.setProposta(new PropostaPrograma());
            propostaSituacao.setTipo(new TipoSituacaoProposta());

            propostaSituacao.setId(idSitProp);
            propostaSituacao.getProposta().setId(idProp);
            propostaSituacao.setDescricao(descricaoSit);
            propostaSituacao.getTipo().setNome(nomeTipoSituacaoProposta);

            resultado.add(propostaSituacao);
        }

        return resultado;
    }

	/**
	 * Recupera a situação atual das propostas passadas como parâmetro
	 * 
	 */
	public Map<PropostaPrograma, PropostaSituacao> findSituacaoAtualByPropostas(List<Long> idPropostas) {
		
		String sql = "SELECT propPrograma.ID_PROP_PROGRAMA, " +
				  "			 propSituacao.ID_PROP_SITUACAO," +
				  "			 tipoSituacao.id_prop_tp_situacao, " +
				  "			 tipoSituacao.nm_prop_tp_situacao, " +
				  "			 propSituacao.dh_cadastro, " +
				  "			 pessoaFisica.ID_PESSOA_FISICA, " +
				  "			 pessoa.NM_PESSOA " +
				  "	  FROM ppg_pcn.prop_programa propPrograma " +
				  "		JOIN ppg_pcn.prop_situacao propSituacao ON propSituacao.ID_PROP_SITUACAO = propPrograma.ID_PROP_SITUACAO " + 
				  "  	JOIN ppg_pcn.prop_tp_situacao tipoSituacao ON  propSituacao.id_prop_tp_situacao = tipoSituacao.id_prop_tp_situacao " +
				  "		JOIN corporativo.pessoa_fisica pessoaFisica ON pessoaFisica.ID_PESSOA_FISICA = propSituacao.ID_PESSOA_FISICA " +
				  "		JOIN corporativo.pessoa pessoa ON pessoa.ID_PESSOA = pessoaFisica.ID_PESSOA_FISICA " + 
				  "	  WHERE "+SQLUtil.gerarStringIn("propPrograma.ID_PROP_PROGRAMA",idPropostas);
		
		Query q = getEntityManager().createNativeQuery(sql);

		List<Object[]> lista = q.getResultList();
		Map<PropostaPrograma, PropostaSituacao> resultado = new HashMap<PropostaPrograma, PropostaSituacao>();
		
		for (Object[] obj : lista){
			int i = 0;
			PropostaPrograma proposta = new PropostaPrograma(parseLong(obj[i++]));
			
			PropostaSituacao situacao = new PropostaSituacao();
			situacao.setProposta(proposta);
			situacao.setId(((BigDecimal)obj[i++]).longValue());
			situacao.setTipo(new TipoSituacaoProposta(((BigDecimal)obj[i++]).longValue()));
			situacao.getTipo().setNome((String) obj[i++]);
			situacao.setDataCadastro((Date)obj[i++]);
			situacao.setPessoa(new PessoaFisica(parseLong(obj[i++])));
			situacao.getPessoa().setNmPessoa(parseString(obj[i++]));
			
			if (!resultado.containsKey(proposta))
				resultado.put(proposta, situacao);
		}
		
		return resultado;
	}
}
