package br.gov.capes.sucupira.minter_dinter.negocio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dao.DocenteDisciplinaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DocenteMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteDisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.QuantitativoDocenteMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado nas operações do corpo docente promotor do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorCorpoDocentePromotorProjetoMinterDinter extends ProcessadorSucupira {

	public void cadastrar(PropostaMinterDinter projeto, List<DocenteMinterDinter> docentes) throws DAOException{

		List<DocenteMinterDinter> docentesBanco = getDao(DocenteMinterDinterDao.class).findDocentesPromotoraByProjeto(projeto.getId());
		List<DocenteMinterDinter> docentesRemovidos = new ArrayList<DocenteMinterDinter>();
		
		for(DocenteMinterDinter docente : docentes ){
			docente.setProposta(projeto);
			boolean existeDocente = false;
			for (DocenteMinterDinter docenteBanco : docentesBanco){
				if (docente.getIdDocente().equals(docenteBanco.getIdDocente())){
					if (docente.isSelecionado()){
						update(docente);
						docente.getComplemento().setDocenteMinterDinter(docente);
						saveOrUpdate(docente.getComplemento());
						for (QuantitativoDocenteMinterDinter qnt : docente.getQuantitativos()){
							qnt.setDocente(docente);
							saveOrUpdate(qnt);
						}
					} else 
						docentesRemovidos.add(docente);
					existeDocente = true;
					break;
				}
			}
			if (!existeDocente && docente.isSelecionado()){
				docente.setDocenteIesPromotora(true);
				docente.setProposta(projeto);
				save(docente);
				docente.getComplemento().setDocenteMinterDinter(docente);
				save(docente.getComplemento());
				for (QuantitativoDocenteMinterDinter qnt : docente.getQuantitativos()){
					qnt.setDocente(docente);
					save(qnt);
				}
			}
		}
		
		removerDocentes(projeto,docentesRemovidos);
		
	}

	private void removerDocentes(PropostaMinterDinter projeto, List<DocenteMinterDinter> docentesRemovidos) throws DAOException {
		
		Map<Long, List<DocenteDisciplinaMinterDinter>> mapaDocDisc = new HashMap<Long, List<DocenteDisciplinaMinterDinter>>();
		if (ValidatorUtil.isNotEmpty(docentesRemovidos))
			mapaDocDisc = getDao(DocenteDisciplinaMinterDinterDao.class)
					.findByDocentesMinterDinter(SucupiraUtil.getIdsObjetos(docentesRemovidos));
		
		for (DocenteMinterDinter d : docentesRemovidos){
			if (mapaDocDisc.containsKey(d.getId())){
				for (DocenteDisciplinaMinterDinter dd : mapaDocDisc.get(d.getId()))
					remove(dd);
			}
			for (QuantitativoDocenteMinterDinter qnt : d.getQuantitativos()){
				remove(qnt);
			}
			remove(d.getComplemento());
			remove(d);
		}
		
	}
	
}
