package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCurso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;

/**
 * Realiza as consultas sobre a entidade de {@link AddCurso}
 * @author Jusabe Samuel
 */
public class AddCursoDao extends GenericDao{

	/**
	 * Recupera os {@link AddCurso} de um {@link AddPrograma} já enviado pelo coleta
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<AddCurso> findByAddPrograma(long idAddPrograma){
		AddPrograma addPrograma = new AddPrograma(idAddPrograma);
		Map<AddPrograma, List<AddCurso>> mapaAddCurso = findByAddPrograma(Arrays.asList(addPrograma));
		return mapaAddCurso.get(addPrograma);
	}
	
	/**
	 * Retorna os {@link AddCurso} agrupado pelo {@link AddPrograma}
	 * @param listaAddPrograma
	 * @return
	 */
	public Map<AddPrograma, List<AddCurso>> findByAddPrograma(List<AddPrograma> listaAddPrograma){
		
		Map<Long, AddPrograma> mapaAddPrograma = new HashMap<>();
		for(AddPrograma addPrograma : listaAddPrograma){
			mapaAddPrograma.put(addPrograma.getId(), addPrograma);
		}
		
		String hql = " SELECT addCurso.id, addCurso.nome, " +
					 " addCurso.idGrauAcademico, addCurso.nmGrauAcademico, " +
					 " addCurso.situacaoCurso, addCurso.dataSituacaoCurso, " +
					 " addCurso.dataPrevistaFuncionamento, addCurso.dataRecomendacao, " +
					 " addCurso.addPrograma.id " +
					 
					 " FROM AddCurso addCurso " +
					 
					 " WHERE " + SQLUtil.gerarStringIn("addCurso.addPrograma.id", mapaAddPrograma.keySet());
		
		Query q = getEntityManager().createQuery(hql);
		
		Map<AddPrograma, List<AddCurso>> mapaAddCurso = new HashMap<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AddCurso addCurso = new AddCurso();
			addCurso.setId(parseLong(obj[i++]));
			addCurso.setNome(parseString(obj[i++]));
			addCurso.setIdGrauAcademico(parseLong(obj[i++]));
			addCurso.setNmGrauAcademico(parseString(obj[i++]));
			addCurso.setSituacaoCurso(parseString(obj[i++]));
			addCurso.setDataSituacaoCurso(parseDate(obj[i++]));
			addCurso.setDataPrevistaFuncionamento(parseDate(obj[i++]));
			addCurso.setDataRecomendacao(parseDate(obj[i++]));

			long idAddPrograma = parseLong(obj[i++]);
			
			AddPrograma addPrograma = mapaAddPrograma.get(idAddPrograma);
			if(!mapaAddCurso.containsKey(addPrograma)){
				mapaAddCurso.put(addPrograma, new ArrayList<AddCurso>());
			}
			
			List<AddCurso> listaAddCurso = mapaAddCurso.get(addPrograma);
			listaAddCurso.add(addCurso);
		}
		
		return mapaAddCurso;
	}
	
	/**
	 * Preenche os dados de curso de cada envio {@link AddPrograma}
	 * @param listaAddPrograma
	 */
	public void fillAddCurso(List<AddPrograma> listaAddPrograma){
		
		Map<AddPrograma, List<AddCurso>> mapaAddCurso = findByAddPrograma(listaAddPrograma);
		for(AddPrograma addPrograma : listaAddPrograma){
			addPrograma.setAddCursos(mapaAddCurso.get(addPrograma));
		}
		
	}
	
	public List<AddCurso> findByIdsCurso(List<Long> idCursos) {
		String sql = " SELECT addCurso.ID_ADD_CURSO, addCurso.NM_CURSO, addCurso.NM_GRAU_ACADEMICO, addCurso.NR_CREDITO_DISCIPLINA, " +
			" addCurso.NR_CREDITO_TRABALHO_CONCL, addCurso.NR_CREDITO_OUTROS, addCurso.NR_CREDITO_CARGA_HORARIA, addCurso.DT_FUNCIONAMENTO_PREVISTA, " +
			" addCurso.DT_RECOMENDACAO_CURSO, addCurso.DS_SITUACAO_CURSO, addCurso.DT_SITUACAO_CURSO, addContexto.ID_ADD_CONTEXTO, addContexto.NM_AREA_CONCENTRACAO" +
			" FROM PPG_COLETA.ADD_CURSO addCurso " +
			" LEFT JOIN PPG_COLETA.ADD_CONTEXTO addContexto ON addContexto.ID_ADD_CURSO = addCurso.ID_ADD_CURSO  " +
			" AND (ID_LINHA_PESQUISA = 0 OR ID_LINHA_PESQUISA IS NULL) AND (ID_PROJETO = 0 OR ID_PROJETO IS NULL) " +
			" WHERE " + SQLUtil.gerarStringIn("addCurso.ID_ADD_CURSO", idCursos) +
			" ORDER BY addCurso.ID_ADD_CURSO, addContexto.NM_AREA_CONCENTRACAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		List<AddCurso> resultados = new ArrayList<AddCurso>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AddCurso addCurso = new AddCurso(parseLong(obj[i++]));
			addCurso.setNome(parseString(obj[i++]));
			addCurso.setNmGrauAcademico(parseString(obj[i++]));
			addCurso.setCreditoDisciplina(parseLong(obj[i++]));
			addCurso.setCreditoTrabalhoConclusao(parseLong(obj[i++]));
			addCurso.setCreditoOutros(parseLong(obj[i++]));
			addCurso.setCreditoCargaHoraria(parseLong(obj[i++]));
			addCurso.setDataPrevistaFuncionamento(parseDate(obj[i++]));
			addCurso.setDataRecomendacao(parseDate(obj[i++]));
			addCurso.setSituacaoCurso(parseString(obj[i++]));
			addCurso.setDataSituacaoCurso(parseDate(obj[i++]));
			
			AddContexto addContexto = new AddContexto(parseLong(obj[i++]));
			addContexto.setNomeAreaConcentracao(parseString(obj[i++]));
			
			if (!resultados.contains(addCurso)) {
				addCurso.setAddContextos(new ArrayList<AddContexto>());
				addCurso.getAddContextos().add(addContexto);
				resultados.add(addCurso);
			} else
				resultados.get(resultados.indexOf(addCurso)).getAddContextos().add(addContexto);
		}
		
		return resultados;
	}
	
}
