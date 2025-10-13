package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.coletaonline.dao.QuantitativoDocenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.QuantitativoDocente;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Responsável por centralizar a manipulação do quantitativo dos docentes.
 * 
 * @author Thalisson Muriel
 *
 */
public class QuantitativoHelper {
	
	public static int MENOR_ANO_LIMITE = 2012;
	
	/**
	 * Responsável por recuperar o quantitativo atual do docente
	 * 
	 * @param docente
	 * @return
	 * @throws DAOException
	 */
	public static QuantitativoDocente getQuantitativoAtualDocente(Docente docente) throws DAOException{
		int ano = CalendarUtil.getAnoAtual();
		
		QuantitativoDocente obj = BeanUtil.getBean(QuantitativoDocenteDao.class).findByDocenteCalendario(docente.getId(), ano);
		
		if(obj == null)
			return null;
		
		List<Long> docentes = new ArrayList<Long>();
		docentes.add(docente.getId());
		
		Map<Long, QuantitativoDocente> mapa = BeanUtil.getBean(QuantitativoDocenteDao.class).findOrientacoesByDocentesAno(docentes, ano);
		
		if(!mapa.isEmpty() && mapa.containsKey(docente.getId())){
			QuantitativoDocente quant = mapa.get(docente.getId());
			obj.setQtOrientandoDoutorado(quant.getQtOrientandoDoutorado());
			obj.setQtOrientandoMestrado(quant.getQtOrientandoMestrado());
			obj.setQtOrientandoMestradoProf(quant.getQtOrientandoMestradoProf());
			obj.setQtOrientandoDoutoradoProf(quant.getQtOrientandoDoutoradoProf());
		} else {
			obj.setQtOrientandoDoutorado(0);
			obj.setQtOrientandoMestrado(0);
			obj.setQtOrientandoMestradoProf(0);
			obj.setQtOrientandoDoutoradoProf(0);
		}
		
		return obj;
	}
	
	/**
	 * Responsável por preencher o quantitativo de orientações do docente em um ano
	 * 
	 * @param quantitativo
	 */
	public static void preencherQtOrientacoes(QuantitativoDocente quantitativo){
		
		List<Long> docentes = new ArrayList<Long>();
		docentes.add(quantitativo.getDocente().getId());
		
		Map<Long, QuantitativoDocente> mapa = BeanUtil.getBean(QuantitativoDocenteDao.class).findOrientacoesByDocentesAno(docentes, quantitativo.getAno());
		
		if(!mapa.isEmpty() && mapa.containsKey(quantitativo.getDocente().getId())){
			QuantitativoDocente quant = mapa.get(quantitativo.getDocente().getId());
			quantitativo.setQtOrientandoDoutorado(quant.getQtOrientandoDoutorado());
			quantitativo.setQtOrientandoMestrado(quant.getQtOrientandoMestrado());
			quantitativo.setQtOrientandoMestradoProf(quant.getQtOrientandoMestradoProf());
			quantitativo.setQtOrientandoDoutoradoProf(quant.getQtOrientandoDoutoradoProf());
		} else {
			quantitativo.setQtOrientandoDoutorado(0);
			quantitativo.setQtOrientandoMestrado(0);
			quantitativo.setQtOrientandoMestradoProf(0);
			quantitativo.setQtOrientandoDoutoradoProf(0);
		}
		
	}
	
	/**
	 * Responsável por recuperar o quantitativo do docente em um determinado ano
	 * 
	 * @param docente
	 * @param ano
	 * @return
	 * @throws DAOException
	 */
	public static QuantitativoDocente getQuantitativoDocenteByAno(Docente docente, int ano) throws DAOException{
		QuantitativoDocente obj = BeanUtil.getBean(QuantitativoDocenteDao.class).findByDocenteCalendario(docente.getId(), ano);
		
		if(obj == null)
			obj = new QuantitativoDocente();
		
		List<Long> docentes = new ArrayList<Long>();
		docentes.add(docente.getId());
		
		Map<Long, QuantitativoDocente> mapa = BeanUtil.getBean(QuantitativoDocenteDao.class).findOrientacoesByDocentesAno(docentes, ano);
		
		if(!mapa.isEmpty() && mapa.containsKey(docente.getId())){
			QuantitativoDocente quant = mapa.get(docente.getId());
			obj.setQtOrientandoDoutorado(quant.getQtOrientandoDoutorado());
			obj.setQtOrientandoMestrado(quant.getQtOrientandoMestrado());
			obj.setQtOrientandoMestradoProf(quant.getQtOrientandoMestradoProf());
			obj.setQtOrientandoDoutoradoProf(quant.getQtOrientandoDoutoradoProf());
		} else {
			obj.setQtOrientandoDoutorado(0);
			obj.setQtOrientandoMestrado(0);
			obj.setQtOrientandoMestradoProf(0);
			obj.setQtOrientandoDoutoradoProf(0);
		}
		
		return obj;
	}
	
	/**
	 * Responsável por recuperar os quantitativos do docente dos últimos anos
	 * 
	 * @param docente
	 * @param programa
	 * @param anoBase
	 * @param ultimosAnos
	 * @return
	 * @throws DAOException
	 */
	public static List<QuantitativoDocente> getHistoricoQuantitativos(Docente docente, Programa programa, Integer anoBase, int ultimosAnos) throws DAOException{
		QuantitativoDocenteDao dao = BeanUtil.getBean(QuantitativoDocenteDao.class);
		
		int ano = (anoBase == null ? CalendarUtil.getAnoAtual()+1 : anoBase);
		
		Map<Integer, QuantitativoDocente> mapaQuantitativosExistentes = dao.findQuantitativosUltimosAnosByAno(docente.getId(), ano, ultimosAnos);
		
		List<QuantitativoDocente> quantitativos = new ArrayList<QuantitativoDocente>();
		for(int a = 0; a < ultimosAnos; a++){
			QuantitativoDocente q = new QuantitativoDocente();
			
			if((ano - a - 1) >= MENOR_ANO_LIMITE){
				q.setAno(ano - a - 1);
				quantitativos.add(q);
			}
		}
		
		List<Integer> anos = new ArrayList<Integer>();
		
		for(QuantitativoDocente q : quantitativos){
			if(mapaQuantitativosExistentes.containsKey(q.getAno()))
				q.copy(mapaQuantitativosExistentes.get(q.getAno()));
			
			anos.add(q.getAno());
			
			Map<Long, QuantitativoDocente> mapa = dao.findOrientacoesByDocentesAno(Arrays.asList(docente.getId()), q.getAno());
			
			if(!mapa.isEmpty()){
				QuantitativoDocente quant = mapa.get(docente.getId());
				
				if(quant != null){
					q.setQtOrientandoDoutorado(quant.getQtOrientandoDoutorado());
					q.setQtOrientandoMestrado(quant.getQtOrientandoMestrado());
					q.setQtOrientandoMestradoProf(quant.getQtOrientandoMestradoProf());
					q.setQtOrientandoDoutoradoProf(quant.getQtOrientandoDoutoradoProf());
				}else{
					q.setQtOrientandoDoutorado(0);
					q.setQtOrientandoMestrado(0);
					q.setQtOrientandoMestradoProf(0);
					q.setQtOrientandoDoutoradoProf(0);
				}
			} else {
				q.setQtOrientandoDoutorado(0);
				q.setQtOrientandoMestrado(0);
				q.setQtOrientandoMestradoProf(0);
				q.setQtOrientandoDoutoradoProf(0);
			}
		}
		
		return quantitativos;
	}
	
	/**
	 * Responsável por recuperar os quantitativos dos docentes dos últimos anos
	 * 
	 * @param docente
	 * @param programa
	 * @param anoBase
	 * @param ultimosAnos
	 * @return
	 * @throws DAOException
	 */
	public static Map<Long, List<QuantitativoDocente>> getHistoricoQuantitativosDocentes(List<Long> idsDocentes, Programa programa, Integer anoBase, int ultimosAnos) throws DAOException{
		QuantitativoDocenteDao dao = BeanUtil.getBean(QuantitativoDocenteDao.class);
		
		int ano = (anoBase == null ? CalendarUtil.getAnoAtual()+1 : anoBase);
		
		Map<Long, Map<Integer, QuantitativoDocente>> mapaQuantitativosExistentes = dao.findQuantitativosUltimosAnosByAnoDocentes(idsDocentes, ano, ultimosAnos);
		
		Map<Long, List<QuantitativoDocente>> mapaQuant = new HashMap<Long, List<QuantitativoDocente>>(); 
		
		for (Long idDocente : idsDocentes){
			List<QuantitativoDocente> quantitativos = new ArrayList<QuantitativoDocente>();
			for(int a = 0; a < ultimosAnos; a++){
				QuantitativoDocente q = new QuantitativoDocente();
				
				if((ano - a - 1) >= MENOR_ANO_LIMITE){
					q.setAno(ano - a - 1);
					quantitativos.add(q);
				}
			}
			
			List<Integer> anos = new ArrayList<Integer>();
			
			Map<Integer, QuantitativoDocente> m = mapaQuantitativosExistentes.get(idDocente);
				
			for(QuantitativoDocente q : quantitativos){
				if(m != null && m.containsKey(q.getAno()))
					q.copy(m.get(q.getAno()));
				
				anos.add(q.getAno());
				
				Docente doc = new Docente(idDocente);
				Map<Long, QuantitativoDocente> mapa = dao.findOrientacoesByDocentesAno(Arrays.asList(doc.getId()), q.getAno());
				
				if(!mapa.isEmpty()){
					QuantitativoDocente quant = mapa.get(doc.getId());
					
					if(quant != null){
						q.setQtOrientandoDoutorado(quant.getQtOrientandoDoutorado());
						q.setQtOrientandoMestrado(quant.getQtOrientandoMestrado());
						q.setQtOrientandoMestradoProf(quant.getQtOrientandoMestradoProf());
						q.setQtOrientandoDoutoradoProf(quant.getQtOrientandoDoutoradoProf());
					}else{
						q.setQtOrientandoDoutorado(0);
						q.setQtOrientandoMestrado(0);
						q.setQtOrientandoMestradoProf(0);
						q.setQtOrientandoDoutoradoProf(0);
					}
				} else {
					q.setQtOrientandoDoutorado(0);
					q.setQtOrientandoMestrado(0);
					q.setQtOrientandoMestradoProf(0);
					q.setQtOrientandoDoutoradoProf(0);
				}
			}
			
			mapaQuant.put(idDocente, quantitativos);
		}
		
		return mapaQuant;
	}
	
}