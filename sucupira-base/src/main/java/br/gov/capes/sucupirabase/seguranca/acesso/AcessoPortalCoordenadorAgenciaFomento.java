package br.gov.capes.sucupirabase.seguranca.acesso;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * Classe responsável pelo acesso do portal do coordenador financiamento
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@ApplicationScoped
public class AcessoPortalCoordenadorAgenciaFomento extends AcessoMenuExecutor {

	@Override
	public void processar(DadosAcesso dados) throws ArqException {
		
		UsuarioSucupira usuario = dados.getUsuario();
		
		if(usuario.isUsuarioInGrupo(Grupo.COORDENADOR_AGENCIA_FOMENTO)){
			dados.setCoordenadorAgenciaFomento(true);
			usuario.addAcessoModulo(Modulo.PORTAL_COORDENADOR_AGENCIA_FOMENTO);
		}
	}
	
}
