package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciador;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciadorProjeto;

/**
 * Realiza consultas na base de dados sobre a entidade {@link AddFinanciadorProjeto}
 * @author Jusabe Samuel
 *
 */
public class AddFinanciadorProjetoDao extends GenericDao{

	/**
	 * Preenche os financiadores do projeto
	 * @param projetos
	 */
	public void fillFinanciadoresProjeto(List<AddContexto> projetos){
		String sql = " SELECT DISTINCT addFinanciadorContexto.id_add_contexto, " +
					 " addFinanciadorContexto.id_add_financiador_contexto, " +
				 	 " addFinanciadorContexto.DT_INICIO as dt_inicio_fin, addFinanciadorContexto.DT_FIM as dt_fim_fin, addFinanciadorContexto.nm_natureza_financiamento," +
				 	 " addFinanciador.id_add_agencia_fomento, addFinanciador.nm_agencia, addFinanciador.nr_documento_agencia, addFinanciador.id_pais, " +
				 	 " addFinanciador.NM_PROGRAMA_FOMENTO " +
				 	 
				 	 " FROM ppg_coleta.add_financiador_contexto addFinanciadorContexto " +
					 " JOIN ppg_coleta.add_programa_agencia_fomento addFinanciador ON addFinanciador.id_add_agencia_fomento = addFinanciadorContexto.id_add_agencia_fomento " +
					 
					 " WHERE " + SQLUtil.gerarStringInPersistDB("addFinanciadorContexto.id_add_contexto", projetos) +
					 " ORDER BY addFinanciadorContexto.id_add_contexto, addFinanciador.nm_agencia ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		HashMap<Long, List<AddFinanciadorProjeto>> mapFinanciadores = new HashMap<Long, List<AddFinanciadorProjeto>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			long idAddContexto = parseLong(obj[i++]);
			
			AddFinanciadorProjeto financiador = new AddFinanciadorProjeto();
			financiador.setAddFinanciador(new AddFinanciador());
			financiador.setId(parseLong(obj[i++]));
			financiador.setDataInicio(parseDate(obj[i++]));
			financiador.setDataFim(parseDate(obj[i++]));
			financiador.setNomeNaturezaFinanciamento(parseString(obj[i++]));
			financiador.getAddFinanciador().setId(parseLong(obj[i++]));
			financiador.getAddFinanciador().setNome(parseString(obj[i++]));
			financiador.getAddFinanciador().setNumeroDocumento(parseString(obj[i++]));
			financiador.getAddFinanciador().setIdPaisFinanciador(parseLong(obj[i++]));
			financiador.getAddFinanciador().setNomeProgramaFomento(parseString(obj[i++]));
			
			if(!mapFinanciadores.containsKey(idAddContexto))
				mapFinanciadores.put(idAddContexto, new ArrayList<AddFinanciadorProjeto>());
			
			List<AddFinanciadorProjeto> listaFinanciadores = mapFinanciadores.get(idAddContexto);
			if(!listaFinanciadores.contains(financiador))
				listaFinanciadores.add(financiador);
		}
		
		for(AddContexto p : projetos)
			p.setAddFinanciadores(mapFinanciadores.get(p.getId()));
	}
}
