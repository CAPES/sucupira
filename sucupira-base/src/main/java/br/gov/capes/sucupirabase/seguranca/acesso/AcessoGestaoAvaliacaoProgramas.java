package br.gov.capes.sucupirabase.seguranca.acesso;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * Classe responsável pelo acesso da gestão de cursos novos
 * 
 * @author Rafael Amorim
 *
 */
@Named
@ApplicationScoped
public class AcessoGestaoAvaliacaoProgramas extends AcessoMenuExecutor {

	@Override
	public void processar(DadosAcesso dados) throws ArqException {
		
		UsuarioSucupira usuario = dados.getUsuario();
		
		if(usuario.isUsuarioInGrupo(Grupo.GESTOR_DAV_CGI,Grupo.GESTOR_DAV_CGPA,
				Grupo.GESTOR_DAV_CGAA,Grupo.TECNICO_DAV_CAA,Grupo.TECNICO_DAV_CGI,Grupo.TECNICO_DAV_CGPA,Grupo.DIRETOR_AVALIACAO)){
			dados.setGestaoAvaliacaoProgramas(true);
			usuario.addAcessoModulo(Modulo.AVALIACAO_PROGRAMAS);
		}

	}
	
}