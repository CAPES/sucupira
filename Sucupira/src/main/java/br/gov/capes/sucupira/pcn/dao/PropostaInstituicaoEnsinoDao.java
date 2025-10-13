package br.gov.capes.sucupira.pcn.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.sucupira.pcn.dominio.PropostaIesTelefone;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * Responsável realizar as consultas que diz respeito às instituições de ensino vinculadas às propostas
 * 
 * @author Thalisson Muriel
 *
 */
public class PropostaInstituicaoEnsinoDao extends GenericDao{

	/**
	 * Recupera a instituição principal vinculada à proposta.
	 * 
	 * @param idProposta
	 * @return
	 */
	public PropostaInstituicaoEnsino findPrincipalByProposta(long idProposta){
		try {
			String hql = "SELECT propostaIes " +
					"FROM PropostaInstituicaoEnsino propostaIes " +
					"WHERE propostaIes.proposta.id = :idProposta " +
					"AND propostaIes.principal = :principal";

			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idProposta", idProposta);
			q.setParameter("principal", Boolean.TRUE);

			PropostaInstituicaoEnsino ies = (PropostaInstituicaoEnsino)q.getSingleResult();

			return ies;
		} catch (NoResultException e) {
			return null;
		}
	}

	/**
	 * Recupera a instituição principal vinculada à proposta.
	 * 
	 * @param idProposta
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<PropostaInstituicaoEnsino> findByProposta(long idProposta){
		String hql = "SELECT propostaIes " +
				"FROM PropostaInstituicaoEnsino propostaIes " +
				"WHERE propostaIes.proposta.id = :idProposta ";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProposta", idProposta);

		return q.getResultList();
	}

	/**
	 * Recupera o telefone de uma instituição de ensino vinculada a uma proposta
	 * 
	 * @param idPropostaIes
	 * @return
	 */
	public PropostaIesTelefone findTelefoneIes(long idPropostaIes){
		try {
			String hql = "SELECT telefoneIes " +
					"FROM PropostaIesTelefone telefoneIes " +
					"WHERE telefoneIes.propostaIes.id = :idPropostaIes " +
					"AND telefoneIes.telefone.tipoFinalidadeEndereco.id = :telefone";

			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idPropostaIes", idPropostaIes);
			q.setParameter("telefone", TipoFinalidadeEndereco.CONTATO);

			PropostaIesTelefone telefone = (PropostaIesTelefone)q.getSingleResult();

			return telefone;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	public Map<PropostaPrograma, PropostaInstituicaoEnsino> findPrincipalByPropostas(List<Long> idPropostas){
	
		String hql = "SELECT propostaIes " +
				"FROM PropostaInstituicaoEnsino propostaIes " +
				"WHERE propostaIes.proposta.id IN :idProposta " +
				"AND propostaIes.principal = :principal";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProposta", idPropostas);
		q.setParameter("principal", Boolean.TRUE);

		List<PropostaInstituicaoEnsino> listaIes = q.getResultList();
		
		Map<PropostaPrograma, PropostaInstituicaoEnsino> mapa = new HashMap<PropostaPrograma, PropostaInstituicaoEnsino>();
		
		for (PropostaInstituicaoEnsino ies : listaIes){
			mapa.put(ies.getProposta(), ies);
		}

		return mapa;
	}
	
	public List<PropostaInstituicaoEnsino> findPropostaIesProjetadaByPropostaPrograma(long idProposta) {
		String sql = "SELECT propIes.ID_PROP_PROGRAMA_IES, " +
				"			 propIes.ID_PROP_PROGRAMA," +
				"			 propIes.IN_IES_PRINCIPAL, " +
				"			 ies.ID_INSTITUICAO_ENSINO, " +
				"			 ies.SG_INSTITUICAO_ENSINO, " +
				"			 pessoaIes.NM_PESSOA " +
				"	  FROM PPG_PCN.PROP_PROGRAMA_IES propIes " +
				"		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO" +
				"		JOIN CORPORATIVO.PESSOA pessoaIes ON (pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO AND pessoaIes.TP_PESSOA = :tipoIes)" +
				"	  WHERE propIes.ID_PROP_PROGRAMA = :idProposta ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tipoIes", Pessoa.TIPO_IES);
		q.setParameter("idProposta", idProposta);
		
		List<Object[]> objects = q.getResultList();
		List<PropostaInstituicaoEnsino> result = new ArrayList<PropostaInstituicaoEnsino>();
		
		for (Object[] obj : objects){
			int i = 0;
			
			PropostaInstituicaoEnsino pIes = new PropostaInstituicaoEnsino();
			pIes.inicializaDados();
			
			pIes.setId(parseLong(obj[i++]));
			pIes.getProposta().setId(parseLong(obj[i++]));
			pIes.setPrincipal(parseBoolean(obj[i++]));
			pIes.getInstituicao().setId(parseLong(obj[i++]));
			pIes.getInstituicao().setSgInstituicaoEnsino(parseString(obj[i++]));
			pIes.getInstituicao().setNmPessoa(parseString(obj[i++]));
			
			if (!result.contains(pIes))
				result.add(pIes);
			
		}
		
		return result;
	}
	
	public PropostaInstituicaoEnsino findPropostaIesPrincipalByPropostaPrograma(long idProposta) {
		String sql = "SELECT propIes.ID_PROP_PROGRAMA_IES, " +
				"			 propIes.ID_PROP_PROGRAMA," +
				"			 propIes.IN_IES_PRINCIPAL, " +
				"			 ies.ID_INSTITUICAO_ENSINO, " +
				"			 ies.SG_INSTITUICAO_ENSINO," +
				"			 ies.cd_instituicao_capes, " +
				"			 pessoaIes.NM_PESSOA " +
				"	  FROM PPG_PCN.PROP_PROGRAMA_IES propIes " +
				"		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO" +
				"		JOIN CORPORATIVO.PESSOA pessoaIes ON (pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO AND pessoaIes.TP_PESSOA = :tipoIes)" +
				"	  WHERE propIes.IN_IES_PRINCIPAL = :principal " +
				"		AND propIes.ID_PROP_PROGRAMA = :idProposta ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tipoIes", Pessoa.TIPO_IES);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idProposta", idProposta);
		
		List<Object[]> objects = q.getResultList();
		
		for (Object[] obj : objects){
			int i = 0;
			
			PropostaInstituicaoEnsino pIes = new PropostaInstituicaoEnsino();
			pIes.inicializaDados();
			
			pIes.setId(parseLong(obj[i++]));
			pIes.getProposta().setId(parseLong(obj[i++]));
			pIes.setPrincipal(parseBoolean(obj[i++]));
			pIes.getInstituicao().setId(parseLong(obj[i++]));
			pIes.getInstituicao().setSgInstituicaoEnsino(parseString(obj[i++]));
			pIes.getInstituicao().setCdInstituicaoCapes(parseString(obj[i++]));
			pIes.getInstituicao().setNmPessoa(parseString(obj[i++]));
			
			return pIes;
			
		}
		
		return null;
	}
	
	/**
	 * Retorna um mapa, tendo como chave a proposta, informando se a proposta é em associação.
	 * 
	 */
	public Map<PropostaPrograma,Boolean> isPropostaEmAssociacao(List<PropostaPrograma> propostas){
		
		String sql = " SELECT pIes.ID_PROP_PROGRAMA, COUNT(pIes.ID_INSTITUICAO_ENSINO) " +
					 " FROM PPG_PCN.PROP_PROGRAMA_IES pIes" +
					 " WHERE " +SQLUtil.gerarStringInPersistDB("pIes.ID_PROP_PROGRAMA", propostas)+
					 " GROUP BY pIes.ID_PROP_PROGRAMA";
		
		Map<PropostaPrograma,Boolean> resultado = new HashMap<PropostaPrograma, Boolean>();
		List<Object[]> lista = getEntityManager().createNativeQuery(sql).getResultList();
		
		for (Object[] obj : lista){
			
			PropostaPrograma proposta = new PropostaPrograma(parseLong(obj[0]));
			Integer qnt = parseInteger(obj[1]);
			
			resultado.put(proposta, qnt > 1);
		}
		
		return resultado;
	}
}
