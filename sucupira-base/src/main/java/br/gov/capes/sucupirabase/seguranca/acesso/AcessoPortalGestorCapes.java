/**
 * 
 */
package br.gov.capes.sucupirabase.seguranca.acesso;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * Classe responsável pelo acesso dos gestores da CAPES (presidentes e diretores)
 * 
 * @author Daniel Cunha
 *
 */
@Named
@ApplicationScoped
public class AcessoPortalGestorCapes extends AcessoMenuExecutor{
	@Override
	public void processar(DadosAcesso dados) throws ArqException {
		
		UsuarioSucupira usuario = dados.getUsuario();
		
		if(usuario.isUsuarioInGrupo(Grupo.GESTOR_CAPES)){
			dados.setGestorCapes(true);
			usuario.addAcessoModulo(Modulo.PORTAL_GESTOR_CAPES);
		}
	}

}
