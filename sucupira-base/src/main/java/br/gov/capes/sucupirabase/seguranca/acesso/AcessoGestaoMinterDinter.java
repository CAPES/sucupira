package br.gov.capes.sucupirabase.seguranca.acesso;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * Classe responsável pelo acesso a Gestão Minter/Dinter
 *  
 * @author Breno Pessoa
 *
 */
@Named
@ApplicationScoped
public class AcessoGestaoMinterDinter extends AcessoMenuExecutor {

	@Override
	public void processar(DadosAcesso dados) throws ArqException {
		
		UsuarioSucupira usuario = dados.getUsuario();
		
		if(usuario.isUsuarioInGrupo(Grupo.GESTOR_DAV_CGI,Grupo.GESTOR_DAV_CGPA,
				Grupo.GESTOR_DAV_CGAA,Grupo.TECNICO_DAV_CAA,Grupo.TECNICO_DAV_CGI,Grupo.TECNICO_DAV_CGPA,Grupo.DIRETOR_AVALIACAO)){
			dados.setGestaoMinterDinter(true);
			usuario.addAcessoModulo(Modulo.GESTAO_MINTER_DINTER);
		}

	}
}
