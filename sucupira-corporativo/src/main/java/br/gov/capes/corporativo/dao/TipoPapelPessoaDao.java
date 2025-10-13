package br.gov.capes.corporativo.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;

/**
 * Responsável por realizar as consultas referentes a Tipo de Papel Pessoa
 * 
 * @author Jusabe Samuel
 *
 */
public class TipoPapelPessoaDao extends GenericDao{
	
	public List<TipoPapelPessoa> findTiposPapeisById(List<Long> listaIdsTipoPapel) {
		String sql = " SELECT ID_TIPO_PAPEL, DS_TIPO_PAPEL " +
				" FROM CORPORATIVO.TIPO_PAPEL_PESSOA " +
				" WHERE 1=1 ";
		
		if (ValidatorUtil.isNotEmpty(listaIdsTipoPapel))
			sql += "AND " + SQLUtil.gerarStringIn("ID_TIPO_PAPEL", listaIdsTipoPapel);
		
		sql += " ORDER BY DS_TIPO_PAPEL ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<TipoPapelPessoa> listaTPP = new ArrayList<TipoPapelPessoa>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			TipoPapelPessoa tPP = new TipoPapelPessoa();
			tPP.setId(parseLong(obj[i++]));
			tPP.setDescricao(parseString(obj[i++]));
			
			/* Como não existe o Tipo Papel CTC na base, é utilizado o Papel Representante Área 
			 * para referenciar o mesmo e por isso é trocado o nome */
			if (tPP.getId() == TipoPapelPessoa.REPRESENTANTE_AREA)
				tPP.setDescricao("CTC");
			
			listaTPP.add(tPP);
		}
		
		return listaTPP;
	}
	
	public List<TipoPapelPessoa> findTiposPapeisLogarComo() {
		String sql = " SELECT tpPp.ID_TIPO_PAPEL, " +
				" CASE tpPp.ID_TIPO_PAPEL " +
				" WHEN 21 THEN 'Gestor DAV' " +
				" ELSE tpPp.DS_TIPO_PAPEL " + 
				" END perfil " +
				" FROM CORPORATIVO.TIPO_PAPEL_PESSOA tpPp " +
				" WHERE tpPp.ID_TIPO_PAPEL IN (262,18,14,45,21,305) ";
		
		sql += " ORDER BY 2 ";
				
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<TipoPapelPessoa> listaTPP = new ArrayList<TipoPapelPessoa>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			TipoPapelPessoa tPP = new TipoPapelPessoa();
			tPP.setId(parseLong(obj[i++]));
			tPP.setDescricao(parseString(obj[i++]));
			
			/* Como não existe o Tipo Papel CTC na base, é utilizado o Papel Representante Área 
			 * para referenciar o mesmo e por isso é trocado o nome */
			if (tPP.getId() == TipoPapelPessoa.REPRESENTANTE_AREA)
				tPP.setDescricao("CTC");
			
			listaTPP.add(tPP);
		}
		
		return listaTPP;
	}
}
