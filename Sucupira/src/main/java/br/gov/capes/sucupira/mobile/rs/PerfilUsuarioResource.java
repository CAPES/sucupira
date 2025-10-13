package br.gov.capes.sucupira.mobile.rs;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.http.HttpStatus;

import br.gov.capes.arq.exceptions.SegurancaException;
import br.gov.capes.sucupira.mobile.dto.UsuarioSucupiraDTO;
import br.gov.capes.sucupira.mobile.exception.ExceptionMensagem;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.acesso.AcessoMenu;

@Path("/perfilUsuario")
public class PerfilUsuarioResource extends SucupiraResource{

	@GET
	@Path("/permissoes/")
	@Produces(MediaType.APPLICATION_JSON)
	public Response obtemPermissoes(){
		
		Response response = null; 
		UsuarioSucupira u = usuarioLogado.getUsuarioSucupira();
		
		try {
			AcessoMenu acessoMenu = new AcessoMenu(u);
			
			u = acessoMenu.getDados().getUsuario();
			u.organizarTransacoes();
			
			UsuarioSucupiraDTO usDTO = new UsuarioSucupiraDTO(u);
			response = Response.ok(usDTO).build();
		} catch(SegurancaException se){
			se.printStackTrace();
			response = Response.serverError().entity(new ExceptionMensagem(se.getMessage())).status(HttpStatus.SC_FORBIDDEN).build();
		} catch (Exception e) {
			e.printStackTrace();
			response = Response.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
		}
		
		return response;
			
	}
	
}
