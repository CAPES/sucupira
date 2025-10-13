package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciador;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciadorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

/**
 * Responsável por fazer consultas no banco de dados sobre a entidade {@link AddFinanciadorProducao}
 * @author Gabriel Rodrigues
 *
 */
public class AddFinanciadorProducaoDao extends GenericDao {
	
	/**
	 * Retornas os {@link Financiador} de um {@link TrabalhoConclusao}
	 * 
	 * @param trabalhos
	 * @return
	 */
	public void fillFinanciador(List<AddProducao> addProducao){
		
		String hql = 	" SELECT finTrab.addProducao.id, addFinanciador.id, " +
						" addFinanciador.tipoDocumento, addFinanciador.numeroDocumento, " +
						" addFinanciador.nome, finTrab.qtdMeses " +
						" FROM AddFinanciadorProducao finTrab " +
						" JOIN finTrab.addFinanciador addFinanciador " +
						" WHERE " + SQLUtil.gerarStringIn("finTrab.addProducao.id", SucupiraUtil.getIdsObjetos(addProducao, "id"));
		
		Query q = getEntityManager().createQuery(hql);
		
		HashMap<Long, List<AddFinanciadorProducao>> mapFinanciador = new HashMap<Long, List<AddFinanciadorProducao>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			AddProducao prod = new AddProducao();
			prod.setId((Long)obj[i++]);
			
			if(!mapFinanciador.containsKey(prod.getId()))
				mapFinanciador.put(prod.getId(), new ArrayList<AddFinanciadorProducao>());
			
			AddFinanciadorProducao financiador = new AddFinanciadorProducao();
			financiador.setAddFinanciador(new AddFinanciador());
			financiador.setId((Long)obj[i++]);
			financiador.getAddFinanciador().setTipoDocumento((String)obj[i++]);
			financiador.getAddFinanciador().setNumeroDocumento((String)obj[i++]);
			financiador.getAddFinanciador().setNome((String)obj[i++]);
			financiador.setQtdMeses((long)obj[i++]);
			
			if(financiador.getId() > 0){
				List<AddFinanciadorProducao> listaFinanciador = mapFinanciador.get(prod.getId());
				if(!listaFinanciador.contains(financiador))
					listaFinanciador.add(financiador);
			}
		}
		
		for(AddProducao p : addProducao)
			p.setFinanciadores(mapFinanciador.get(p.getId()));
	}

}