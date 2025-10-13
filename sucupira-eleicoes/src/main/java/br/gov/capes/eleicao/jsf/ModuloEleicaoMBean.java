package br.gov.capes.eleicao.jsf;

import javax.enterprise.context.RequestScoped;
import javax.inject.Named;

import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por verificar quais casos de uso estarão disponíveis para o usuário do módulo.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@RequestScoped
public class ModuloEleicaoMBean extends SucupiraMBean{
	
	public boolean isPermissaoGerenciar(){
		return getUsuarioLogado().isUsuarioDav();
	}
	
	public boolean isPermissaoIndicar(){
		return getDadosAcesso().isEleitor();
	}
	
}