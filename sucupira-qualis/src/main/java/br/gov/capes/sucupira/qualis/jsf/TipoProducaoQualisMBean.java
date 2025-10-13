package br.gov.capes.sucupira.qualis.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dao.SubtipoProducaoQualisDao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class TipoProducaoQualisMBean extends SucupiraMBean<ClassificacaoVeiculo>{
	
	/**
	 * Responsável por recuperar todos os subtipos de produção existentes no qualis.
	 * 
	 * TODO 
	 * Quando realizar o aprimoramento para utilizar os outros subtipos, 
	 * remover este método estático e utilizar o método getAllSubtiposProducao renomeando-o para getSubtiposProducao
	 * 
	 * @return
	 */
	public Collection<SelectItem> getSubtiposProducao(){
		SubtipoProducao s = new SubtipoProducao(SubtipoProducao.ARTIGO_EM_PERIODICO);
		s.setNome("ARTIGO EM PERIÓDICO");
		
		List<SubtipoProducao> lista = new ArrayList<SubtipoProducao>();
		lista.add(s);
		
		return toSelectItens(lista, "id", "nome");
	}
	
	public Collection<SelectItem> getTiposProducao(){
		TipoProducao t = new TipoProducao(TipoProducao.ARTISTICA);
		t.setNome("ARTÍSTICA");		
		List<TipoProducao> lista = new ArrayList<TipoProducao>();
		lista.add(t);
		
		return toSelectItens(lista, "id", "nome");
	}
	
	
	
	
	/**
	 * Responsável por recuperar todos os subtipos de produção existentes no qualis.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllSubtiposProducao(){
		return toSelectItens(getDao(SubtipoProducaoQualisDao.class).findAllQualis(), "id", "nome");
	}
	
	
	/**
	 * Responsável por recuperar todos os subtipos de produção artística do qualis.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllSubtiposProducaoArtistica(){
		return toSelectItens(getDao(SubtipoProducaoQualisDao.class).findAllSubtiposQualisArtistico(), "id", "nome");
	}
	
	

}