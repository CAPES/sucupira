package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.ProgramaCapes;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoFinanciador;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;

/**
 * Dao responsável por realizar consultas sobre TrabalhoConclusaoFinanciador
 * @author Jusabe Samuel
 */
public class TrabalhoConclusaoFinanciadorColetaDao extends GenericDao{

	/**
	 * Busca os financiadores do trabalho de conclusão
	 * @param idsTrabalhoConclusao
	 * @param idPrograma
	 * @return
	 */
	public Map<TrabalhoConclusao, HashSet<TrabalhoConclusaoFinanciador>> findGeral(Collection<Long> idsTrabalhoConclusao){
		
		String sql = 	" SELECT DISTINCT fin_trab.id_trab_conclusao_ag_fomento, fin_trab.qt_mes, " +
						" fin_trab.id_trabalho_conclusao, " +
						" agencia_fomento.id_programa_financiador, agencia_fomento.id_programa, " +
						" agencia_fomento.dt_inicio, agencia_fomento.dt_fim, " +
						" programa_capes.id_programa_capes, programa_capes.nm_programa_capes, " +
						" programa_externo.id_programa_externo, programa_externo.nm_programa_externo," +
						" programa_externo.DH_INICIO, programa_externo.DH_FIM, " +
						" pessoa_financiador.id_pessoa, pessoa_financiador.nm_pessoa " +
						
						" FROM ppg_online.trabalho_conclusao_ag_fomento fin_trab " +
						" JOIN ppg_online.agencia_fomento_programa agencia_fomento ON agencia_fomento.id_programa_financiador = fin_trab.id_programa_financiador " +
						" JOIN corporativo.papel_pessoa papel_financiador ON papel_financiador.id_papel_pessoa = agencia_fomento.id_agencia_fomento " +
						" JOIN corporativo.pessoa pessoa_financiador ON pessoa_financiador.id_pessoa = papel_financiador.id_pessoa " +
						
						" LEFT JOIN corporativo.programa_capes programa_capes ON programa_capes.id_programa_capes = agencia_fomento.id_programa_capes " +
						" LEFT JOIN ppg_gestao.programa_fomento_externo programa_externo ON programa_externo.id_programa_externo = agencia_fomento.id_programa_externo " +
						
						" WHERE " + SQLUtil.gerarStringIn("fin_trab.id_trabalho_conclusao", idsTrabalhoConclusao);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		Map<TrabalhoConclusao, HashSet<TrabalhoConclusaoFinanciador>> mapa = new HashMap<TrabalhoConclusao, HashSet<TrabalhoConclusaoFinanciador>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			TrabalhoConclusaoFinanciador trabFinanciador = new TrabalhoConclusaoFinanciador();
			trabFinanciador.init();
			trabFinanciador.getProgramaFinanciador().setProgramaCapes(new ProgramaCapes());
			trabFinanciador.getProgramaFinanciador().setProgramaExterno(new ProgramaFomentoExterno());
			
			trabFinanciador.setId(parseLong(obj[i++]));
			trabFinanciador.setQtMeses(parseLong(obj[i++]));
			trabFinanciador.getTrabalhoConclusao().setId(parseLong(obj[i++]));
			trabFinanciador.getProgramaFinanciador().setId(parseLong(obj[i++]));
			trabFinanciador.getProgramaFinanciador().getPrograma().setId(parseLong(obj[i++]));
			trabFinanciador.getProgramaFinanciador().setDtInicio(parseDate(obj[i++]));
			trabFinanciador.getProgramaFinanciador().setDtFim(parseDate(obj[i++]));
			
			trabFinanciador.getProgramaFinanciador().setProgramaCapes(new ProgramaCapes(parseLong(obj[i++])));
			trabFinanciador.getProgramaFinanciador().getProgramaCapes().setNmProgramaCapes(parseString(obj[i++]));
			
			trabFinanciador.getProgramaFinanciador().setProgramaExterno(new ProgramaFomentoExterno(parseLong(obj[i++])));
			trabFinanciador.getProgramaFinanciador().getProgramaExterno().setNmProgramaExterno(parseString(obj[i++]));
			trabFinanciador.getProgramaFinanciador().getProgramaExterno().setDataInicio(parseDate(obj[i++]));
			trabFinanciador.getProgramaFinanciador().getProgramaExterno().setDataFim(parseDate(obj[i++]));
			
			trabFinanciador.getProgramaFinanciador().getFinanciador().getPessoa().setId(parseLong(obj[i++]));
			trabFinanciador.getProgramaFinanciador().getFinanciador().getPessoa().setNmPessoa(parseString(obj[i++]));
			
			if(!mapa.containsKey(trabFinanciador.getTrabalhoConclusao())){
				mapa.put(trabFinanciador.getTrabalhoConclusao(), new HashSet<TrabalhoConclusaoFinanciador>());
			}
			
			mapa.get(trabFinanciador.getTrabalhoConclusao()).add(trabFinanciador);
		}
		
		return mapa;
	}
	
}
