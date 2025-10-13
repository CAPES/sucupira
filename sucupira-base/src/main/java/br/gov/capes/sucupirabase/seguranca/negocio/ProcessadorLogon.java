package br.gov.capes.sucupirabase.seguranca.negocio;

import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.exceptions.WebServiceException;
import br.gov.capes.arq.seguranca.cliente.SegurancaService;
import br.gov.capes.arq.seguranca.cliente.ServicoAutenticacao;
import br.gov.capes.arq.seguranca.dominio.RegistroEntrada;
import br.gov.capes.arq.seguranca.dominio.Usuario;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.PerfilPessoaFisicaDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.PerfilPessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
/**
 * Processador responsável pelo serviço de autenticação
 * 
 * @author Mário Melo
 *
 */
@Stateless
public class ProcessadorLogon extends ProcessadorSucupira{
	
	/** Responsável pelo serviço de autenticação do usuário */
	@Inject
    private ServicoAutenticacao servico;
	
    /**
     * Método responsável pela realização do login
     * 
     * @param login
     * @param senha
     * @param registroEntrada
     * @return
     * @throws Exception
     */
	public UsuarioSucupira realizarLogin(String login, RegistroEntrada registroEntrada) throws Exception{
		
		try{
			SegurancaService service = servico.getService();
			
			if(service == null){
	    		throw new  WebServiceException("O Serviço de autenticação está fora do ar.");
			}
			
			PessoaFisica pf = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(login, TipoIdentificadorRegistrado.LOGIN);
			
			if(ValidatorUtil.isNotEmpty(pf)){
				UsuarioSucupira usuario = new UsuarioSucupira(service.permissoesByPessoa(pf.getId()));
				
				if(ValidatorUtil.isNotEmpty(usuario)){
					
					if(pf != null && pf.getId() != 0) {
						usuario.setPessoaFisica(pf);
						usuario.setId(pf.getId());
						PerfilPessoaFisica ppf = getDao(PerfilPessoaFisicaDao.class).findFotoByPessoa(pf.getId());
						usuario.getPessoaFisica().setPerfilPessoaFisica(ppf);
					} else {
						throw new NegocioException("Este usuário não está associado a uma pessoa física.");
					}
					
					registroEntrada.setDataEntrada(new Date());
					registroEntrada.setIdPessoa(usuario.getPessoaFisica().getId());
					registroEntrada.setNomePessoa(usuario.getPessoaFisica().getNmPessoa());
					registroEntrada.setDsUsuarioUltimaAlteracao(usuario.getLogin());
					registroEntrada.setDhUltimaAlteracao(new Date());
					
					save(registroEntrada);
					
					usuario.setRegistroEntrada(registroEntrada);
					
					return usuario;
				}
			}
			throw new NegocioException("Login e/ou senha incorretos.");
		}catch(Exception e){
			throw e;
		} 
	}
	
	/**
	 * Utilizando usuário e senha para logar
	 * @param login
	 * @param senha
	 * @param registroEntrada
	 * @return
	 * @throws Exception
	 */
	public UsuarioSucupira realizarLogin(String login, String senha,RegistroEntrada registroEntrada) throws Exception{
		
		try{
			SegurancaService service = servico.getService();
			
			if(service == null){
	    		throw new  WebServiceException("O Serviço de autenticação está fora do ar.");
			}
			
			Usuario u = service.autenticaByUsuarioSenha(login, senha);
			
			
			if(ValidatorUtil.isNotEmpty(u)){
				PessoaFisica pf = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(u.getLogin(), TipoIdentificadorRegistrado.LOGIN);
				UsuarioSucupira usuario = new UsuarioSucupira(service.permissoesByPessoa(pf.getId()));
				
				if(ValidatorUtil.isNotEmpty(usuario)){
					
					if(pf != null && pf.getId() != 0) {
						usuario.setPessoaFisica(pf);
						usuario.setId(pf.getId());
						PerfilPessoaFisica ppf = getDao(PerfilPessoaFisicaDao.class).findFotoByPessoa(pf.getId());
						usuario.getPessoaFisica().setPerfilPessoaFisica(ppf);
					} else {
						throw new NegocioException("Este usuário não está associado a uma pessoa física.");
					}
					
					registroEntrada.setDataEntrada(new Date());
					registroEntrada.setIdPessoa(usuario.getPessoaFisica().getId());
					registroEntrada.setNomePessoa(usuario.getPessoaFisica().getNmPessoa());
					registroEntrada.setDsUsuarioUltimaAlteracao(usuario.getLogin());
					registroEntrada.setDhUltimaAlteracao(new Date());
					
					save(registroEntrada);
					
					usuario.setRegistroEntrada(registroEntrada);
					
					return usuario;
				}
			}
			throw new NegocioException("Login e/ou senha incorretos.");
		}catch(Exception e){
			throw e;
		} 
	}
	
	/**
	 * Método responsável pelo tipo de usuário que vai fazer o login
	 * 
	 * @param idPessoa
	 * @param usuario
	 * @return
	 * @throws Exception
	 */
	public UsuarioSucupira realizarLogarComo(long idPessoa, UsuarioSucupira usuario) throws Exception{
		
		try{
			//"00448782146", "ana220300"
			SegurancaService service = servico.getService();
			
			if(service == null){
	    		throw new  WebServiceException("O Serviço de autenticação está fora do ar.");
			}
			
			UsuarioSucupira usuarioALogar = new UsuarioSucupira(service.permissoesByPessoa(idPessoa));

			if(ValidatorUtil.isNotEmpty(usuarioALogar)){
				
				PessoaFisica pf = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(usuarioALogar.getLogin(), TipoIdentificadorRegistrado.LOGIN);
				
				if(pf != null && pf.getId() != 0) {
					usuarioALogar.setPessoaFisica(pf);
					usuarioALogar.setId(pf.getId());
					PerfilPessoaFisica ppf = getDao(PerfilPessoaFisicaDao.class).findFotoByPessoa(pf.getId());
					usuarioALogar.getPessoaFisica().setPerfilPessoaFisica(ppf);
				} else {
					throw new NegocioException("Este usuário não está associado a uma pessoa física.");
				}
				
				usuarioALogar.setUsuarioLogado(usuario);
				usuarioALogar.setRegistroEntrada(usuario.getRegistroEntrada());
				
				return usuarioALogar;
			}
			
			throw new NegocioException("Login e/ou senha incorretos.");
		}catch(Exception e){
			throw e;
		} 
		
		
	}
	
	/**
	 * Método responsável por realizar o logout do usuário
	 * 
	 * @param usuario
	 * @throws Exception
	 */
	public void realizarLogout(UsuarioSucupira usuario) throws Exception{
		getGenericDao().updateField(RegistroEntrada.class, usuario.getRegistroEntrada().getId(), "dataSaida", new Date());
	}
	
	public static void main(String[] args) throws Exception {
		SegurancaService service = new SegurancaService();
		
		try {
			service.getSegurancaServiceImplPort().autenticaByUsuarioSenha("00448782146", "ana220300");
		} catch (Exception e) {
			// TODO Auto-generated catch block
			throw new Exception();
		}
		
	}
}
