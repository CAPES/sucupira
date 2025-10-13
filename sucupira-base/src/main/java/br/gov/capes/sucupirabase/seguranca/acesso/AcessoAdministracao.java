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
 * Classe responsável pelo acesso ao módulo de administração
 * 
 * @author Daniel Cunha
 *
 */
@Named
@ApplicationScoped
public class AcessoAdministracao extends AcessoMenuExecutor{

	@Override
	public void processar(DadosAcesso dados) throws ArqException {
		
		UsuarioSucupira usuario = dados.getUsuario();
		
		if(usuario.isUsuarioInGrupo(Grupo.ADMINISTRADOR)){
			dados.setAdministracao(true);
			dados.setCau(true);
			usuario.addAcessoModulo(Modulo.ADMINISTRACAO);
		}
		
		if(usuario.isUsuarioInGrupo(Grupo.CAU)){
			dados.setCau(true);
			usuario.addAcessoModulo(Modulo.ADMINISTRACAO);
		}
		
	}

}
