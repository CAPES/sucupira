package br.gov.capes.sucupira.lattes.dao;

import java.util.HashMap;
import java.util.List;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.lattes.dominio.CurriculoLattes;

@Named
public class CurriculoDao extends GenericDao {
	
	public CurriculoLattes findCurriculoProjetadoByPessoa(long idPessoa){		
		try {
			String sql = "SELECT ID_CURRICULO_LATTES, ID_PESSOA " +
					"FROM PPG_INTEGRACAO_LATTES.CURRICULO_LATTES " +
					"WHERE ID_PESSOA = :idPessoa";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPessoa", idPessoa);
			
			Object[] obj = (Object[]) q.getSingleResult();
			
			int i = 0;
			
			CurriculoLattes curriculo = new CurriculoLattes();
			curriculo.setId(parseLong(obj[i++]));
			curriculo.setIdPessoa(parseLong(obj[i++]));
			
			return curriculo;
		} catch (NoResultException e) {
			return new CurriculoLattes();
		}
	}
	
	public CurriculoLattes findCurriculoCompleto(long idCurriculo){		
		try {
			String sql = "SELECT ID_CURRICULO_LATTES, ID_PESSOA, DH_ATUALIZACAO, TX_XML_CURRICULO, " +
					"TX_GRAFIA_REF_BIBLIOGRAFICA, ds_usuario_ultima_alteracao, dh_ultima_alteracao " +
					"FROM PPG_INTEGRACAO_LATTES.CURRICULO_LATTES " +
					"WHERE ID_CURRICULO_LATTES = :idCurriculo";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idCurriculo", idCurriculo);
			
			Object[] obj = (Object[]) q.getSingleResult();
			
			int i = 0;
			
			CurriculoLattes curriculo = new CurriculoLattes();
			curriculo.setId(parseLong(obj[i++]));
			curriculo.setIdPessoa(parseLong(obj[i++]));
			curriculo.setDataUltimaAtualizacaoCurriculo(parseDate(obj[i++]));
			curriculo.setXmlCurriculo(parseString(obj[i++]));
			curriculo.setGrafiaReferenciaBibliografica(parseString(obj[i++]));
			curriculo.setDsUsuarioUltimaAlteracao(parseString(obj[i++]));
			curriculo.setDhUltimaAlteracao(parseDate(obj[i++]));
			
			return curriculo;
		} catch (NoResultException e) {
			return new CurriculoLattes();
		}
	}
	
	public CurriculoLattes findCurriculoCompletoByPessoa(long idPessoa){		
		try {
			String sql = "SELECT ID_CURRICULO_LATTES, ID_PESSOA, DH_ATUALIZACAO, TX_XML_CURRICULO, " +
					"TX_GRAFIA_REF_BIBLIOGRAFICA, ds_usuario_ultima_alteracao, dh_ultima_alteracao " +
					"FROM PPG_INTEGRACAO_LATTES.CURRICULO_LATTES " +
					"WHERE ID_PESSOA = :idPessoa";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPessoa", idPessoa);
			
			Object[] obj = (Object[]) q.getSingleResult();
			
			int i = 0;
			
			CurriculoLattes curriculo = new CurriculoLattes();
			curriculo.setId(parseLong(obj[i++]));
			curriculo.setIdPessoa(parseLong(obj[i++]));
			curriculo.setDataUltimaAtualizacaoCurriculo(parseDate(obj[i++]));
			curriculo.setXmlCurriculo(parseString(obj[i++]));
			curriculo.setGrafiaReferenciaBibliografica(parseString(obj[i++]));
			curriculo.setDsUsuarioUltimaAlteracao(parseString(obj[i++]));
			curriculo.setDhUltimaAlteracao(parseDate(obj[i++]));
			
			return curriculo;
		} catch (NoResultException e) {
			return new CurriculoLattes();
		}
	}
	
	public HashMap<Long, CurriculoLattes> getCurriculosByPessoas(List<Long> idsPessoa){		
		String sql = "SELECT curriculo.id_curriculo_lattes, curriculo.id_pessoa, curriculo.dh_atualizacao " +
				"FROM ppg_integracao_lattes.curriculo_lattes curriculo " +
				"WHERE " + SQLUtil.gerarStringIn("curriculo.id_pessoa", idsPessoa);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		HashMap<Long, CurriculoLattes> mapaCurriculos = new HashMap<Long, CurriculoLattes>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			CurriculoLattes curriculo = new CurriculoLattes();
			curriculo.setId(parseLong(obj[i++]));
			curriculo.setIdPessoa(parseLong(obj[i++]));
			curriculo.setDataUltimaAtualizacaoCurriculo(parseDate(obj[i++]));
			
			mapaCurriculos.put(curriculo.getIdPessoa(), curriculo);
		}
		
		return mapaCurriculos;
	}
	
	public HashMap<Long, String> findDataUltimaAtualizacaoCurriculoLattesByDocentes(List<Long> idsPessoa){
		if(ValidatorUtil.isEmpty(idsPessoa))
			return new HashMap<Long, String>();
		
		String sql = "SELECT id_pessoa, TO_CHAR(dh_atualizacao,'DD/MM/YYYY') " +
				"FROM ppg_integracao_lattes.curriculo_lattes " +
				"WHERE " + SQLUtil.gerarStringIn("id_pessoa", idsPessoa);
		
		Query q = getEntityManager().createNativeQuery(sql);	
		
		@SuppressWarnings("unchecked")
		List<Object[]> curriculos = q.getResultList();
		
		HashMap<Long, String> mapa = new HashMap<Long, String>();
		
		for(Object[] obj : curriculos){
			int i = 0;
			mapa.put(parseLong(obj[i++]), parseString(obj[i++]));
		}
		
		return mapa;
	}
	
}