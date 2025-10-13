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
 * Classe responsável pelo acesso do gerente de DTI
 * 
 * @author Daniel Cunha
 *
 */
@Named
@ApplicationScoped
public class AcessoGerenteDTI extends AcessoMenuExecutor {

	@Override
	public void processar(DadosAcesso dados) throws ArqException {
		
		UsuarioSucupira usuario = dados.getUsuario();
		
		if(usuario.isUsuarioInGrupo(Grupo.GERENTE_DTI)){
			dados.setGestaoInformacao(true);
			dados.setGerenteDTI(true);
			usuario.addAcessoModulo(Modulo.COLETA_ONLINE);
		}


	}
	
}