package br.gov.capes.sucupira.pcn.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPolo;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dto.PoloSisuabDTO;

/**
 * Responsável realizar as consultas que que dizem respeito aos polos da proposta
 */
public class PropostaPoloDao extends GenericDao {
	
	private static final long serialVersionUID = -7603432254169214490L;

	private static final String HQL_FIND_BY_PROPOSTA = new StringBuilder()
			.append(" SELECT polo ")
			.append("   FROM PropostaPolo polo ")
			.append("  WHERE polo.propostaPrograma.id = :idProposta ")
			.toString();
	
	private static final String SQL_FIND_TIPOS_POLO = new StringBuilder()
			.append(" SELECT DISTINCT(TIPO_PLO) ")
			.append("   FROM SISUAB2.VW_POLO_DADOS_GERAIS VW ")
			.toString();
	
	private static final String SQL_FIND_POLOS_SISUAB_POR_MUNICIPIO = new StringBuilder()
			.append(" SELECT VW.ID_POLO, ")
			.append("        VW.NO_POLO ")
			.append("   FROM SISUAB2.VW_POLO_DADOS_GERAIS VW ")
			.append("  WHERE MUNICIPIO_ID = :idMunicipio ")
			.toString();
	
	private static final String SQL_FIND_POLOS_SISUAB_POR_ID = new StringBuilder()
			.append(" SELECT VW.ID_POLO, ")
			.append("        VW.NO_POLO, ")
			.append("        VW.ID_TIPO_POLO, ")
			.append("        VW.TIPO_PLO, ")
			// DADOS DO MUNICIPIO
			.append("        M.ID_MUNICIPIO, ")
			.append("        M.NM_MUNICIPIO, ")
			.append("        U.SG_UF, ")
			.append("        VW.POLO_BAIRRO, ")
			// DADOS DO MANTENEDOR
			.append("        P.ID_PESSOA, ")
			.append("        P.NM_PESSOA, ")
			// LATITUDE E LONGITUDE
			.append("        VW.DS_LATITUDE, ")
			.append("        VW.DS_LONGITUDE ")
			.append("   FROM SISUAB2.VW_POLO_DADOS_GERAIS VW ")
			.append("        INNER JOIN CORPORATIVO.MUNICIPIO M ON M.ID_MUNICIPIO = VW.MUNICIPIO_ID ")
			.append("        INNER JOIN CORPORATIVO.UF U ON U.ID_UF = M.ID_UF ")
			.append("        INNER JOIN CORPORATIVO.PESSOA P ON P.ID_PESSOA = VW.ID_PESSOA ")
			.append("  WHERE ID_POLO = :idPolo ")
			.toString();
	
	@SuppressWarnings("unchecked")
	public List<PropostaPolo> findByProposta(PropostaPrograma proposta){
		Query q = getEntityManager().createQuery(HQL_FIND_BY_PROPOSTA);
		q.setParameter("idProposta", proposta.getId());
		return q.getResultList();
	}
	
	@SuppressWarnings("unchecked")
	public List<String> findTiposPolo(){
		return getEntityManager().createNativeQuery(SQL_FIND_TIPOS_POLO).getResultList();
	}
	
	@SuppressWarnings("unchecked")
	public List<PoloSisuabDTO> findPolosSisuabPorMunicipio(long idMunicipio) {
		Query q = getEntityManager().createNativeQuery(SQL_FIND_POLOS_SISUAB_POR_MUNICIPIO);
		q.setParameter("idMunicipio", idMunicipio);
		return converterResultadoEmPoloSisuabDTO(q.getResultList());
	}

	private List<PoloSisuabDTO> converterResultadoEmPoloSisuabDTO(List<Object[]> resultList) {
		List<PoloSisuabDTO> polos = new ArrayList<>();
		PoloSisuabDTO polo = null;
		if (resultList != null) {
			for (Object[] resultado : resultList) {
				int i = 0;
				polo = new PoloSisuabDTO();
				polo.setIdPolo(parseLong(resultado[i++]));
				polo.setNomePolo(parseString(resultado[i++]));
				if (resultado.length > 2) {
					polo.setIdTipoPolo(parseLong(resultado[i++]));
					polo.setDescricaoTipoPolo(parseString(resultado[i++]));
					polo.setIdMunicipio(parseLong(resultado[i++]));
					polo.setNomeMunicipio(parseString(resultado[i++]));
					polo.setUf(parseString(resultado[i++]));
					polo.setNomeBairro(parseString(resultado[i++]));
					polo.setIdPessoaMantenedora(parseLong(resultado[i++]));
					polo.setNomePessoaMantenedora(parseString(resultado[i++]));
					polo.setLatitude(parseString(resultado[i++]));
					polo.setLongitude(parseString(resultado[i++]));
				}
				polos.add(polo);
			}
		}
		return polos;
	}

	@SuppressWarnings("unchecked")
	public PoloSisuabDTO findPoloSisuabPorId(long idPoloSisuab) {
		Query q = getEntityManager().createNativeQuery(SQL_FIND_POLOS_SISUAB_POR_ID);
		q.setParameter("idPolo", idPoloSisuab);
		return (PoloSisuabDTO) converterResultadoEmPoloSisuabDTO(q.getResultList()).get(0);
	}
	
}