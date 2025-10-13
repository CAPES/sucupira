package br.gov.capes.sucupira.curso.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaCursoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoProgramaCurso;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorAreaConcentracaoProgramaCurso extends ProcessadorSucupira{

	/**
	 * Salva ou atualiza as áreas de concentração de um curso
	 * @param programa
	 * @param areas
	 * @throws DAOException
	 */
	public void saveAreas(Curso curso, List<AreaConcentracaoProgramaCurso> areas) throws DAOException{

		if(isNotEmpty(areas)){		
			for(AreaConcentracaoProgramaCurso area : areas){
				if(area.getId() == 0){
					area.setCurso(curso);
					area.setPrograma(curso.getPrograma());
				}
				save(area);
			}
		}
		
	}
	
	/**
	 * Remove as áreas de concentração associadas ao curso
	 * @param areasRemovidas
	 * @throws DAOException 
	 */
	public void removerAreas(List<AreaConcentracaoProgramaCurso> areasRemovidas) throws DAOException{
		
		if(isNotEmpty(areasRemovidas)){
			for(AreaConcentracaoProgramaCurso area : areasRemovidas){
				if(area.getId() > 0){
					remove(area);
				}
			}
		}
		
	}
	
	public void migraAreaConcentracaoProgramaCurso(Map<Curso,Curso> cursoDePara, Map<AreaConcentracaoPrograma,AreaConcentracaoPrograma> areaDePara) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(cursoDePara))
			throw new NegocioException("Nenhum curso foi informado.");
		
		if (ValidatorUtil.isEmpty(areaDePara))
			throw new NegocioException("Nenhuma área de concentração foi informado.");
		
		/** Busca das associações de área de concentração com o curso*/
		List<AreaConcentracaoProgramaCurso> areasCurso = getDao(AreaConcentracaoProgramaCursoDao.class).findByCursoArea(SucupiraUtil.getIdsObjetos(cursoDePara.keySet()));
		Map<Curso,List<AreaConcentracaoProgramaCurso>> cursoArea = new HashMap<>();
		for (AreaConcentracaoProgramaCurso areaCurso : areasCurso){
			
			if (!cursoArea.containsKey(areaCurso.getCurso()))
				cursoArea.put(areaCurso.getCurso(), new ArrayList<AreaConcentracaoProgramaCurso>());
			
			cursoArea.get(areaCurso.getCurso()).add(areaCurso);
		}
		
		/** Migração da associação de área de concentração com o curso */
			
		for (Entry<Curso,Curso> pares : cursoDePara.entrySet()){
			try {
				if (cursoArea.containsKey(pares.getKey())){
					
					List<AreaConcentracaoProgramaCurso> novoAreasCurso = new ArrayList<>();
					for (AreaConcentracaoProgramaCurso areaCurso : cursoArea.get(pares.getKey())){
						
						if (areaDePara.containsKey(areaCurso.getAreaConcentracaoPrograma())){
							AreaConcentracaoProgramaCurso ac = CloneUtil.clone(areaCurso);
							ac.setId(0);
							ac.setAreaConcentracaoPrograma(areaDePara.get(areaCurso.getAreaConcentracaoPrograma()));
							ac.setPrograma(pares.getValue().getPrograma());
							ac.setCurso(pares.getValue());

							novoAreasCurso.add(ac);
						}
						
					}
					
					saveAreas(pares.getValue(), novoAreasCurso);
				}
			} catch (Exception e) {
				if (e instanceof NegocioException){
					NegocioException ex = new NegocioException("Ocorreu um erro ao tentar salva as associações entre o curso e área de concentração.", e);
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
					throw ex;
				}
				
				throw new NegocioException("Ocorreu um erro ao tentar salva as associações entre curso e área de concentração.", e);
			}
		}
	}
	
	public void fundiAreaConcentracaoProgramaCurso(Map<Curso,Curso> cursoDePara, Map<AreaConcentracaoPrograma,AreaConcentracaoPrograma> areaDePara, 
			Date dataReferencia) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(cursoDePara))
			throw new NegocioException("Nenhum curso foi informado.");
		
		if (ValidatorUtil.isEmpty(areaDePara))
			throw new NegocioException("Nenhuma área de concentração foi informado.");
		
		/** Busca das associações de área de concentração com o curso*/
		List<AreaConcentracaoProgramaCurso> areasCurso = getDao(AreaConcentracaoProgramaCursoDao.class).findByCursoArea(SucupiraUtil.getIdsObjetos(cursoDePara.keySet()));
		Map<Curso,List<AreaConcentracaoProgramaCurso>> cursoArea = new HashMap<>();
		for (AreaConcentracaoProgramaCurso areaCurso : areasCurso){
			
			if (!cursoArea.containsKey(areaCurso.getCurso()))
				cursoArea.put(areaCurso.getCurso(), new ArrayList<AreaConcentracaoProgramaCurso>());
			
			cursoArea.get(areaCurso.getCurso()).add(areaCurso);
		}
		
		/** Migração da associação de área de concentração com o curso */
			
		List<AreaConcentracaoProgramaCurso> areasCursoDestino = getDao(AreaConcentracaoProgramaCursoDao.class).findByCursoArea(SucupiraUtil.getIdsObjetos(cursoDePara.values()));
		Map<Curso,List<AreaConcentracaoPrograma>> cursoAreaDestino = new HashMap<>();
		for (AreaConcentracaoProgramaCurso areaCurso : areasCursoDestino){
			
			if (!cursoArea.containsKey(areaCurso.getCurso()))
				cursoAreaDestino.put(areaCurso.getCurso(), new ArrayList<AreaConcentracaoPrograma>());
			
			cursoAreaDestino.get(areaCurso.getCurso()).add(areaCurso.getAreaConcentracaoPrograma());
		}
		
		for (Entry<Curso,Curso> pares : cursoDePara.entrySet()){
			try {
				if (cursoArea.containsKey(pares.getKey())){
					
					List<AreaConcentracaoProgramaCurso> novoAreasCurso = new ArrayList<>();
					for (AreaConcentracaoProgramaCurso areaCurso : cursoArea.get(pares.getKey())){
						
						if (areaDePara.containsKey(areaCurso.getAreaConcentracaoPrograma()) 
								&& MigracaoProgramaHelper.isDataReferenciaNoPeriodo(dataReferencia, areaCurso.getDataInclusao(), areaCurso.getDataExclusao())){
						
							if (!cursoAreaDestino.containsKey(pares.getValue()) 
									|| (cursoAreaDestino.containsKey(pares.getValue()) 
											&& !cursoAreaDestino.get(pares.getValue()).contains(areaDePara.get(areaCurso.getAreaConcentracaoPrograma())))){
								AreaConcentracaoProgramaCurso ac = CloneUtil.clone(areaCurso);
								ac.setId(0);
								ac.setAreaConcentracaoPrograma(areaDePara.get(areaCurso.getAreaConcentracaoPrograma()));
								ac.setPrograma(pares.getValue().getPrograma());
								ac.setCurso(pares.getValue());
								ac.setDataInclusao(dataReferencia);
								
								novoAreasCurso.add(ac);
							}
							
						}
						
					}
					
					if (!novoAreasCurso.isEmpty())
						saveAreas(pares.getValue(), novoAreasCurso);
				}
			} catch (Exception e) {
				if (e instanceof NegocioException){
					NegocioException ex = new NegocioException("Ocorreu um erro ao tentar salva as associações entre o curso e área de concentração.", e);
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
					throw ex;
				}
				
				throw new NegocioException("Ocorreu um erro ao tentar salva as associações entre curso e área de concentração.", e);
			}
		}
	}
}
