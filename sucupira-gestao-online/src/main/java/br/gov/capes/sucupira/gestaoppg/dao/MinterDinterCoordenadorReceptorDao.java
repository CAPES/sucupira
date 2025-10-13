package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorReceptor;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;

public class MinterDinterCoordenadorReceptorDao extends GenericDao {

	public List<MinterDinterCoordenadorReceptor> findAtualByMinterDinter(long idMinterDinter) {
		String hql = " SELECT coord.ID_MINTER_DINTER_COORD_RECEP, coord.ID_MINTER_DINTER_INSTITUICAO, coord.ID_PESSOA_FISICA " + 
					 " FROM PPG_GESTAO.MINTER_DINTER_COORD_RECEP coord " + 
					 "	JOIN PPG_GESTAO.MINTER_DINTER_INSTITUICAO minterDinterIes ON minterDinterIes.ID_MINTER_DINTER_INSTITUICAO = coord.ID_MINTER_DINTER_INSTITUICAO " + 
					 " WHERE minterDinterIes.ID_MINTER_DINTER = :id " + 
					 "	AND coord.DT_FIM IS NULL ";
		
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("id", idMinterDinter);

		List<MinterDinterCoordenadorReceptor> retorno = new ArrayList<>();
		List<Object[]> lista =  q.getResultList();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			MinterDinterCoordenadorReceptor receptor = new MinterDinterCoordenadorReceptor(parseLong(obj[i++]));
			receptor.setMinterDinterInstituicao(new MinterDinterInstituicao());
			receptor.getMinterDinterInstituicao().setId(parseLong(obj[i++]));
			receptor.setCoordenador(new PessoaFisica(parseLong(obj[i++])));
			
			retorno.add(receptor);
		}
		
		return retorno;
	}
	
}
