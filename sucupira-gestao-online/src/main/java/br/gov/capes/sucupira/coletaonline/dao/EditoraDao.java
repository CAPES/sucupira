package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.ETipoEditora;
import br.gov.capes.sucupira.coletaonline.dominio.ETipoNaturezaEditora;
import br.gov.capes.sucupira.coletaonline.dominio.Editora;

/**
 * Classe Dao relativa a entidade Editora.
 * @author thiagoadelino
 *
 */
public class EditoraDao extends GenericDao{
	
	/**
	 * Consulta que retorna uma lista de editoras com base nos parâmetros 'sigla', 'nome', 'tipoEditora' e 'naturezaEditora'
	 * @param sigla
	 * @param nome
	 * @param tipoEditora
	 * @param naturezaEditora
	 * @return
	 */
	public List<Editora> findBySiglaNomeTipoNatureza(String sigla, String nome, String tipoEditora, String naturezaEditora, PaginacaoListagem paginacao){
		
		String sql = " SELECT editora.id_editora, editora.sg_editora," +
					" editora.nm_editora, editora.tp_editora, editora.tp_natureza, " +
					" editora.ds_url, editora.ds_correio_eletronico ";
		String from = " FROM ppg_online.editora editora " +
					" JOIN corporativo.municipio municipio ON municipio.id_municipio = editora.id_municipio " +
					" WHERE 1=1 ";
		
		if(!ValidatorUtil.isEmpty(sigla))
			from+=" AND upper(editora.sg_editora) LIKE upper(:sigla) ";
		
		if(!ValidatorUtil.isEmpty(nome))
			from+=" AND upper(editora.nm_editora) LIKE upper(:nome) ";
		
		if(!ValidatorUtil.isEmpty(tipoEditora))
			from+=" AND editora.tp_editora = :tipoEditora ";
		
		if(!ValidatorUtil.isEmpty(naturezaEditora))
			from+=" AND editora.tp_natureza = :naturezaEditora ";
		
		Query q = getEntityManager().createNativeQuery(sql+from);
		
		if(!ValidatorUtil.isEmpty(sigla))
			q.setParameter("sigla", "%"+sigla+"%");
		
		if(!ValidatorUtil.isEmpty(nome))
			q.setParameter("nome", "%"+nome+"%");
		
		if(!ValidatorUtil.isEmpty(tipoEditora))
			q.setParameter("tipoEditora", tipoEditora.charAt(0));
		
		if(!ValidatorUtil.isEmpty(naturezaEditora))
			q.setParameter("naturezaEditora", naturezaEditora.charAt(0));
		
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT count(1) " + from);
			
			if(!ValidatorUtil.isEmpty(sigla))
				count.setParameter("sigla", "%"+sigla+"%");
			
			if(!ValidatorUtil.isEmpty(nome))
				count.setParameter("nome", "%"+nome+"%");
			
			if(!ValidatorUtil.isEmpty(tipoEditora))
				count.setParameter("tipoEditora", tipoEditora.charAt(0));
			
			if(!ValidatorUtil.isEmpty(naturezaEditora))
				count.setParameter("naturezaEditora", naturezaEditora.charAt(0));
			
			Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			paginacao.setTotalRegistros(Integer.parseInt(""+quant));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<Editora> editoras = new ArrayList<Editora>();
		
		List<Object[]> result = q.getResultList();
		
		for(Object[] obj: result){
			int i = 0;
			Editora editora = new Editora();
			editora.setId(((BigDecimal)obj[i++]).longValue());
			editora.setSiglaEditora((String)obj[i++]);
			editora.setNomeEditora((String)obj[i++]);
			ETipoEditora tp = ETipoEditora.getByTpEditora(((Character)obj[i++])+ "");
			ETipoNaturezaEditora tne = ETipoNaturezaEditora.getByTpNaturezaEditora(((Character)obj[i++])+ "");
			editora.setTipoEditora(tp);
			editora.setTipoNatureza(tne);
			editora.setDsUrl((String)obj[i++]);
			editora.setDsCorreioEletronico((String)obj[i++]);
			
			editoras.add(editora);
		}
		
		return editoras;
	}
	
	/**
	 * Método que retorna se existe uma editora já cadastrada para os parâmetros selecionados. 
	 * @param sigla
	 * @param nome
	 * @param idMunicipio
	 * @return
	 */
	public boolean existeEditora(String sigla, String nome, long idMunicipio){

		String sql = " SELECT count(1) " +
				" FROM ppg_online.editora " +
				" WHERE UPPER(sg_editora) = :sgEditora " +
				" AND UPPER(nm_Editora) = :nmEditora " + 
				" AND id_municipio = :idMunicipio ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("sgEditora", sigla.toUpperCase());
		q.setParameter("nmEditora", nome.toUpperCase());
		q.setParameter("idMunicipio", idMunicipio);
		
		return ((BigDecimal) q.getSingleResult()).longValue() > 0;
	}
}
