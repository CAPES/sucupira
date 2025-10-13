package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;

/**
 * Dao que opera sobre {@link DocenteRelacionamentoCategoria} para o envio do coleta
 * @author Jusabe Samuel
 *
 */
public class DocenteRelacionamentoCategoriaColetaDao extends GenericDao{

	public HashMap<Docente, List<DocenteRelacionamentoCategoria>> findGeral(Collection<Long> idsDocentes, int ano) {
		
		String sql = 	" SELECT DISTINCT docente_categoria.id_docente, " +
						" docente_categoria.id_docente_categoria, docente_categoria.QT_CARGA_HORARIA_SEM, " +
						" docente_categoria.dt_inicio, docente_categoria.dt_fim, " +
						" categoria_docente.id_categoria_docente, categoria_docente.nm_categoria_docente " +
						
						" FROM ppg_online.docente_categoria docente_categoria " +
						" JOIN ppg_online.categoria_docente categoria_docente ON categoria_docente.id_categoria_docente = docente_categoria.id_categoria_docente " +
						" WHERE " + SQLUtil.gerarStringIn("docente_categoria.id_docente", idsDocentes);
		
		if(ano > 0){
			sql += 	" AND EXTRACT(YEAR FROM docente_categoria.dt_inicio) <= :ano " +
					" AND ( " +
					"	docente_categoria.dt_fim IS NULL " +
					"	OR EXTRACT(YEAR FROM docente_categoria.dt_fim) >= :ano " +
					" ) ";
		}
		
		sql += " ORDER BY docente_categoria.id_docente, docente_categoria.dt_inicio ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		if(ano > 0)
			q.setParameter("ano", ano);
		
		HashMap<Docente, List<DocenteRelacionamentoCategoria>> map =  new HashMap<Docente, List<DocenteRelacionamentoCategoria>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			Docente docente = new Docente(parseLong(obj[i++]));
			
			DocenteRelacionamentoCategoria drc =  new DocenteRelacionamentoCategoria();
			drc.setId(parseLong(obj[i++]));
			drc.setCargaHorariaSemanal(parseInteger(obj[i++]));
			drc.setDtInicio((Date)obj[i++]);
			drc.setDtFim((Date)obj[i++]);
			drc.setCategoriaDocente(new CategoriaDocente(parseLong(obj[i++])));
			drc.getCategoriaDocente().setDenominacao((String)obj[i++]);
			drc.setDocente(docente);
			
			if(!map.containsKey(docente)){
				map.put(docente, new ArrayList<DocenteRelacionamentoCategoria>());
			}
			
			map.get(docente).add(drc);
		}
		
		return map;
	}
	
}
