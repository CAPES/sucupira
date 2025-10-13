package br.gov.capes.sucupira.coletaonline.jsf;

import javax.inject.Inject;

import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Managed Bean responsável por realizar toda a centralização da consulta da IES e do 
 * Programa dentro do Coleta Online
 * 
 * @author Mário Melo
 *
 */
public class ProgramaIesMBean<T> extends SucupiraMBean<T>{
	
	@Inject
	private PortalColetaOnlineMBean portalColetaMBean;
	
	/**
	 * Recupera a associação Programa/Instituição de Ensino atual do usuário
	 * 
	 * @return
	 */
	public ProgramaInstituicaoEnsino getProgramaIesAtual(){
		return (ProgramaInstituicaoEnsino) portalColetaMBean.getProgramaIes();
	}
	
	/**
	 * Recupera a Instituição de Ensino atual do usuário
	 * 
	 * @return
	 */
	public InstituicaoEnsino getIesAtual(){
		return getProgramaIesAtual().getInstituicaoEnsino();
	}
	
	/**
	 * Recupera o programa atual do usuário
	 * 
	 * @return
	 */
	public Programa getProgramaAtual(){
		return getProgramaIesAtual().getPrograma();
	}
	
}
