package br.gov.capes.sucupira.gestaoppg.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.comum.ppg_gestao.adapter.dao.ISociedadeCientificaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.SociedadeAdapter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoAssuntoNormativo;

public class SociedadeCientificaDao extends GenericDao implements ISociedadeCientificaDao{

	/**
	 * Método responsável por consultar o {@link TipoAssuntoNormativo}
	 * @param nome
	 * @param somenteAtivos
	 * @return
	 */
	public List<SociedadeAdapter> findGeral() {
		
		String sql = " SELECT DISTINCT sociedade.ID_PESSOA, sociedade.NM_PESSOA AS NM_SOCIEDADE_CIENTIFICA, dirigente.NM_PESSOA AS NM_DIRIGENTE "
				+ "  FROM INSTITUICAO.SOCIEDADE_CIENTIFICA sc "
				+ "  JOIN CORPORATIVO.PAPEL_PESSOA papelsc ON PAPELsc.ID_PAPEL_PESSOA = SC.ID_PAPEL_PESSOA "
				+ "  JOIN CORPORATIVO.PESSOA sociedade ON SOCIEDADE.ID_PESSOA = PAPELsc.ID_PESSOA "
				+ "  JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rp ON RP.ID_SUPER_PAPEL = PAPELsc.ID_PAPEL_PESSOA and RP.ID_TIPO_RELACIONAMENTO = 58 "
				+ "  JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA oc ON oc.ID_RELACIONAMENTO = rp.ID_RELACIONAMENTO and oc.DT_FIM_RELACIONAMENTO IS NULL "
				+ "  JOIN CORPORATIVO.PAPEL_PESSOA papeldir ON PAPELDIR.ID_PAPEL_PESSOA = RP.ID_SUB_PAPEL "
				+ "  JOIN CORPORATIVO.PESSOA dirigente ON DIRIGENTE.ID_PESSOA = PAPELDIR.ID_PESSOA ";
		
		
		sql += " ORDER BY sociedade.NM_PESSOA  ";
			
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		List<SociedadeAdapter> sociedades = new ArrayList<SociedadeAdapter>();
		
		for (int i = 0; i < lista.size(); i++) {
			SociedadeAdapter sociedade = FacadeFabricaDominio.getFabricaGestao().newSociedade();
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			sociedade.setId(((BigDecimal)obj[j++]).longValue());
			sociedade.setNome((String)obj[j++]);
			sociedades.add(sociedade);
		}
		
		return sociedades;
	}
	
}

