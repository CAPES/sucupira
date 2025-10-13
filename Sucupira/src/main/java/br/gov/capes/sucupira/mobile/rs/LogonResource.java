package br.gov.capes.sucupira.mobile.rs;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.commons.io.IOUtils;
import org.apache.http.HttpStatus;
import org.jboss.resteasy.util.Base64;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.cliente.SegurancaService;
import br.gov.capes.arq.seguranca.cliente.ServicoAutenticacao;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.seguranca.dominio.RegistroEntrada;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PerfilPessoaFisicaDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.PerfilPessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.mobile.dao.TokenAutenticacaoDao;
import br.gov.capes.sucupira.mobile.dominio.TokenAutenticacao;
import br.gov.capes.sucupira.mobile.dto.LogarComoDTO;
import br.gov.capes.sucupira.mobile.dto.UsuarioMobileDTO;
import br.gov.capes.sucupira.mobile.negocio.ProcessadorTokenAutenticacao;
import br.gov.capes.sucupira.mobile.util.JSONProcessor;
import br.gov.capes.sucupira.mobile.util.TokenUtil;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.acesso.AcessoPortalIes;
import br.gov.capes.sucupirabase.seguranca.acesso.DadosAcesso;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorLogon;



/**
 * Entidade responsável pelo logon do usuário no mobile do Sucupira
 * 
 * @author Thiago Adelino
 *
 */

@Path("/logon")
public class LogonResource extends SucupiraResource{
	@Inject
    private ServicoAutenticacao servico;
	/** Responsável pelas validações de regra de logon no mobile Sucupira */
	@EJB
	private ProcessadorLogon processador;
	
	/** Responsável pelas validações de regra referente a autenticação de tokken */
	@EJB
	private ProcessadorTokenAutenticacao processadorToken;

	/** Responsável pelas consultas referente a pró-reitor */
	@Inject
	private ProReitorDao dao;
	
	@Inject
	private TokenAutenticacaoDao tokenDao;
	
	@Inject
	private EnvioArquivoService envioService;
	
	@Inject
	private PessoaDao pfDao;
	
	@Inject
	private PerfilPessoaFisicaDao perfilPessoaFisicaDao;

	private String fotoPerfilToBase64(long idPessoa) throws Exception{
		
		PerfilPessoaFisica perfilPessoa = perfilPessoaFisicaDao.findFotoByPessoa(idPessoa);
		if(ValidatorUtil.isEmpty(perfilPessoa)){
			return null;
		}
		
		Arquivo a = BeanUtil.getBean(ArquivoMBean.class).getArquivo(perfilPessoa.getIdArquivo());
		InputStream is = envioService.recuperaArquivo(perfilPessoa.getIdArquivo());
		
		byte[] bytes = IOUtils.toByteArray(is);

		return a.getContentType() +";"+ Base64.encodeBytes(bytes);
	}
	
	/**
	 * Método responsável pelo logon de usuário no mobile Sucupira
	 * 
	 * @param headers
	 * @return
	 * @throws Exception
	 */
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Response logon(@Context HttpHeaders headers) throws Exception{
		
		Response response = null;
		try{
			String[] usuario = getCredenciais(headers);
			
			if(usuario== null || usuario.length <2)
				throw new NegocioException("Usuário e senhas inválidas na requisição.");
			
			RegistroEntrada re = new RegistroEntrada();
			re.setIp(request.getRemoteAddr());
			List<String> versaoIos = headers.getRequestHeader("iosversion");
			
			
			if(versaoIos!= null && !versaoIos.isEmpty())
				re.setNavegador(versaoIos.get(0));
			else
				re.setNavegador("Não identificado");
			re.setServidor("127.0.0.1");
			
			UsuarioSucupira user = processador.realizarLogin(usuario[0], usuario[1], re);
			
			AcessoPortalIes acesso = new AcessoPortalIes();
			acesso.processar(new DadosAcesso(user));
			user.organizarTransacoes();
			
			if(user.isUsuarioInGrupo(Grupo.PRO_REITOR) || user.isUsuarioInGrupo(Grupo.GERENTE_DTI)) {
			
		 		UsuarioMobileDTO userProReitor = recuperarProReitor(user);
				TokenAutenticacao token = processadorToken.gerarResgatarToken(user);
				userProReitor.setIdsGrupoUsuario(new ArrayList<Long>());

				if(user.isUsuarioInGrupo(Grupo.PRO_REITOR))
					userProReitor.getIdsGrupoUsuario().add(Grupo.PRO_REITOR);
				if(user.isUsuarioInGrupo(Grupo.GERENTE_DTI))
					userProReitor.getIdsGrupoUsuario().add(Grupo.GERENTE_DTI);
				
				userProReitor.setToken(
						token.getIdUsuario()+":"+
						token.getToken());
				userProReitor.setFotoPerfil(fotoPerfilToBase64(userProReitor.getIdUsuario()));
				
				userProReitor.setAnosReferencia(getAnosReferencia());
				userProReitor.setEmailUsuario(getEmailUsuario(userProReitor.getIdUsuario()));
				response = Response.ok(JSONProcessor.toJSON(userProReitor)).build();
			}else {
				response = Response.serverError().entity("Usuário não é um pró-reitor.").status(HttpStatus.SC_PRECONDITION_FAILED).build();
			}
		}catch(NegocioException e){
			response = Response.serverError().entity(e.getMessage()).status(HttpStatus.SC_PRECONDITION_FAILED).build();
			e.printStackTrace();
		}catch(Exception e){
			e.printStackTrace();
		}
		return response;
	}
	
	
	/**
	 * Método que retorna o e-mail do usuário passado como parâmetro.
	 * @param idUsuario
	 * @return
	 */
	private String getEmailUsuario(long idUsuario){
		String email = "";
		CorreioEletronico ce = BeanUtil.getBean(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(idUsuario);
		if(!ValidatorUtil.isEmpty(ce))
			email = ce.getDsCorreioEletronico();
		
		return email;
	}
	
	/**
	 * Método que retorna uma lista com os anos de referência a serem utilizados no aplicativo.
	 * @return
	 */
	private List<Integer> getAnosReferencia(){

		int anoBase = 2013;//Ano Default
		try {
			anoBase = ParametroHelper.getInstance().getParametroInt(ParametrosGerais.ANO_BASE_CONSULTAS);
		} catch (DAOException e) {
			e.printStackTrace();
		}

		int anoAtual = CalendarUtil.getAnoAtual();
		List<Integer> anos = new ArrayList<Integer>();
		
		for(int i = anoBase; i <= anoAtual; i++)
			anos.add(i);
		
		return  anos;
	}
	
	/**
	 * Método responsável pelo logon de usuário no mobile Sucupira
	 * 
	 * @param headers
	 * @return
	 * @throws Exception
	 */
	@POST
	@Path("/logarComo")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public Response logarComo(@Context HttpHeaders headers, LogarComoDTO logarComo) throws Exception{
		
		Response response = null;
		
		try{
		
			Long idUsuarioLogadoDTI = logarComo.getIdUsuarioDTI();
			String cpfUsuarioALogar = logarComo.getCpfUsuarioALogar();
			
			if(ValidatorUtil.isEmpty(idUsuarioLogadoDTI))
				throw new NegocioException("Usuário inválido");
			
			if(ValidatorUtil.isEmpty(cpfUsuarioALogar))
				throw new NegocioException("CPF inválido");
			
			RegistroEntrada re = new RegistroEntrada();
			re.setIp(request.getRemoteAddr());
			List<String> versaoIos = headers.getRequestHeader("iosversion");
			
			if(versaoIos!= null && !versaoIos.isEmpty())
				re.setNavegador(versaoIos.get(0));
			else
				re.setNavegador("Não identificado");
			re.setServidor("127.0.0.1");
			
			PessoaFisica pf = pfDao.findPessoaByIdentificadorRegistrado(cpfUsuarioALogar, TipoIdentificadorRegistrado.CPF);
			if(ValidatorUtil.isEmpty(pf))
				throw new NegocioException("CPF inválido");
 
			if(!TokenUtil.validaTokenUsuario(headers.getRequestHeader("token").get(0), tokenDao, idUsuarioLogadoDTI))
				throw new NegocioException("Acesso não autorizado. Token inválido.");
			
			long idPessoa = pf.getId();
			
			SegurancaService service = servico.getService();
			UsuarioSucupira usDTI = new UsuarioSucupira(service.permissoesByPessoa(idUsuarioLogadoDTI));
			
			if(usDTI.isUsuarioInGrupo(Grupo.GERENTE_DTI)){
				UsuarioSucupira user = processador.realizarLogarComo(idPessoa, usDTI);
			
				AcessoPortalIes acesso = new AcessoPortalIes();
				acesso.processar(new DadosAcesso(user));
				user.organizarTransacoes();
				
				if(user.isUsuarioInGrupo(Grupo.PRO_REITOR)) {
				
			 		UsuarioMobileDTO userProReitor = recuperarProReitor(user);
			 		userProReitor.setIdsGrupoUsuario(new ArrayList<Long>());
					userProReitor.getIdsGrupoUsuario().add(Grupo.PRO_REITOR);
					
					userProReitor.setFotoPerfil(fotoPerfilToBase64(userProReitor.getIdUsuario()));
					userProReitor.setAnosReferencia(getAnosReferencia());
					userProReitor.setEmailUsuario(getEmailUsuario(userProReitor.getIdUsuario()));
					
					response = Response.ok(JSONProcessor.toJSON(userProReitor)).build();
					
				}else{
					response = Response.serverError().entity("Usuário não é um pró-reitor.").status(HttpStatus.SC_PRECONDITION_FAILED).build();
				}
			}else{
				response = Response.serverError().entity("Usuário não possui o perfil de Gerente DTI.").status(HttpStatus.SC_PRECONDITION_FAILED).build();
			}
		}catch(NegocioException e){
			response = Response.serverError().entity(e.getMessage()).status(HttpStatus.SC_PRECONDITION_FAILED).build();
			e.printStackTrace();
		}catch(Exception e){
			e.printStackTrace();
		}
		return response;
	}
	
	/**
	 * Método responsável pelas validação de dados de usuário no mobile Sucupira
	 * 
	 * @param headers
	 * @return
	 * @throws Exception
	 */
	private String[] getCredenciais(HttpHeaders headers) throws Exception{
		String auth = null;
		if(headers.getRequestHeader("authorization") != null && !headers.getRequestHeader("authorization").isEmpty())
			auth = headers.getRequestHeader("authorization").get(0);
		else
			throw new Exception("Não foi possível recuperar os dados do usuário.");
		auth = auth.substring("Basic ".length());
		String[] values = new String(Base64.decode(auth)).split(":");
		
		return values;
	}
	
	/**
	 * Método responsável por recuperar os dados de pró-reitor
	 * 
	 * @param usuario
	 * @return
	 */
	private UsuarioMobileDTO recuperarProReitor(UsuarioSucupira usuario){
		
		ProReitor proReitor = new ProReitor();
		proReitor.inicializaDados();
		
		/* Recupera as informações da pessoa do pró-reitor. */
		proReitor.setPessoa(usuario.getPessoaFisica());
		
		/* Recupera todas as instituições de ensino que o usuário é responsável. */
		proReitor.setInstituicoes(dao.findInstituicoes(usuario.getId()));
		
		UsuarioMobileDTO dto = new UsuarioMobileDTO();
		dto.parseProReitorToDTO(proReitor);
		
		dto.setIdUsuario(usuario.getId());
		dto.setLogin(usuario.getLogin());
		dto.setNome(usuario.getNome());
		return dto;
	}
}
