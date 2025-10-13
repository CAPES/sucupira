package br.gov.capes.sucupirabase.seguranca.acesso;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * Responsável pela verificação do acesso ao módulo de integração das instituições de ensino.
 *
 * @author Thalisson Muriel
 *
 */
public class AcessoModuloIntegracaoIes extends AcessoMenuExecutor{
	
	@Override
	public void processar(DadosAcesso dados) throws ArqException {
		UsuarioSucupira usuario = dados.getUsuario();
		
		if(usuario.isUsuarioInGrupo(Grupo.COORDENADOR_PROGRAMA, Grupo.GERENTE_DTI)){
			dados.setModuloIntegracaoIes(true);
			usuario.addAcessoModulo(Modulo.MODULO_INTEGRACAO_IES);
		}
	}
	
}