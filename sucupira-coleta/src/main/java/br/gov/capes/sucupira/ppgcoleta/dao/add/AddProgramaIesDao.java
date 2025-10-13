package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;

/**
 * Realiza as consultas sobre a entidade {@link AddProgramaIes}
 * @author Jusabe Samuel
 */
public class AddProgramaIesDao extends GenericDao{

	/**
	 * Retorna o {@link AddProgramaIes} principal do {@link AddPrograma}
	 * @param idAddPrograma
	 * @return
	 */
	public AddProgramaIes findPrincipal(long idAddPrograma){
		
		String hql = " SELECT addProgramaIes.id, " +
					 " addProgramaIes.idIes, addProgramaIes.nomeIes, addProgramaIes.siglaIes, " +
					 " addProgramaIes.nomeCoordenador " +
					 
					 " FROM AddProgramaIes addProgramaIes " +
					 
					 " WHERE addProgramaIes.addPrograma.id = :idAddPrograma " +
					 " AND addProgramaIes.programaIesPrincipal = :principal ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			AddProgramaIes addProgramaIes = new AddProgramaIes(parseLong(obj[i++]));
			addProgramaIes.setIdIes(parseLong(obj[i++]));
			addProgramaIes.setNomeIes(parseString(obj[i++]));
			addProgramaIes.setSiglaIes(parseString(obj[i++]));
			addProgramaIes.setNomeCoordenador(parseString(obj[i++]));
			
			return addProgramaIes;
		}
		
		return null;
	}
	
	public List<AddProgramaIes> findByIds(List<Long> idsAddProgramaIes) {
		String sql = " SELECT ID_ADD_FOTO_PROGRAMA_IES, IN_PRINCIPAL_PROGRAMA_IES, NM_IES, SG_UF_PROGRAMA_IES, " +
			" NR_CEP_PROGRAMA_IES, DS_LOGRADOURO_PROGRAMA_IES, NR_ENDERECO_PROGRAMA_IES, DS_COMPLEMENTO_PROGRAMA_IES,  " +
			" DS_BAIRRO_PROGRAMA_IES, NM_MUNICIPIO_PROGRAMA_IES, NR_DDD_FAX_PROGRAMA_IES, NR_FAX_PROGRAMA_IES,  " +
			" NR_DDD_TELEFONE_PROGRAMA_IES, NR_TELEFONE_PROGRAMA_IES, NR_RAMAL_PROGRAMA_IES, DS_EMAIL_PROGRAMA_IES, DS_URL_PROGRAMA_IES " +
			" FROM PPG_COLETA.ADD_FOTO_PROGRAMA_IES addFoto " +
			" WHERE " + SQLUtil.gerarStringIn("ID_ADD_FOTO_PROGRAMA_IES", idsAddProgramaIes);
		
		Query q = getEntityManager().createNativeQuery(sql);
		List<AddProgramaIes> resultados = new ArrayList<AddProgramaIes>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AddProgramaIes addProgramaIes = new AddProgramaIes(parseLong(obj[i++]));
			addProgramaIes.setProgramaIesPrincipal(parseBoolean(obj[i++]));
			addProgramaIes.setNomeIes(parseString(obj[i++]));
			addProgramaIes.setUfProgramaIes(parseString(obj[i++]));
			addProgramaIes.setCepProgramaIes(parseString(obj[i++]));
			addProgramaIes.setLogradouroProgramaIes(parseString(obj[i++]));
			addProgramaIes.setNumeroEnderecoProgramaIes(parseString(obj[i++]));
			addProgramaIes.setComplementoProgramaIes(parseString(obj[i++]));
			addProgramaIes.setBairroProgramaIes(parseString(obj[i++]));
			addProgramaIes.setMunicipioProgramaIes(parseString(obj[i++]));
			addProgramaIes.setDddFaxProgramaIes(parseString(obj[i++]));
			addProgramaIes.setFaxProgramaIes(parseString(obj[i++]));
			addProgramaIes.setDddTelefoneProgramaIes(parseString(obj[i++]));
			addProgramaIes.setTelefoneProgramaIes(parseString(obj[i++]));
			addProgramaIes.setRamalProgramaIes(parseString(obj[i++]));
			addProgramaIes.setEmailProgramaIes(parseString(obj[i++]));
			addProgramaIes.setUrlProgramaIes(parseString(obj[i++]));
			
			resultados.add(addProgramaIes);
		}
		
		return resultados;
	}
}