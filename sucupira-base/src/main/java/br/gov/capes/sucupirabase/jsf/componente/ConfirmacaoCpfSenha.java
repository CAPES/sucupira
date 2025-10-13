package br.gov.capes.sucupirabase.jsf.componente;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.seguranca.cliente.SegurancaService;
import br.gov.capes.arq.seguranca.cliente.ServicoAutenticacao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

/**
 * Responsável por validar o cpf e senha informados no componente de confirmação
 * 
 * @author Thalisson Muriel
 *
 */
@Named("confirmacaoCpfSenha")
@RequestScoped
public class ConfirmacaoCpfSenha extends AbstractSucupiraMBean{
	
	/** Indica o cpf informado do usuário para confirmação */
	private String cpf;
	
	/** Indica a senha informada do usuário para confirmação */
	private String senha;
	
	/** Indica os erros encontrados durante a validação do cpf e senha informados */
	private ListaMensagens erros;
	

	/** Responsável por realizar o serviço de autenticação do usuário */
	@Inject
    private ServicoAutenticacao servico;
	
	/**
	 * Construtor
	 */
	public ConfirmacaoCpfSenha(){
		erros = new ListaMensagens();
	}
	
	/**
	 * Verifica o cpf e senha
	 * 
	 * @return
	 */
	private boolean validaCpfSenha(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(cpf, "CPF", erros);
		ValidatorUtil.validateRequired(senha, "Senha", erros);
		
		if(!erros.isEmpty())
			return false;
		
		try {
			if(!ValidatorUtil.isEmpty(cpf) && !ValidatorUtil.isEmpty(senha)){
				//Indica o usuário logado.
				UsuarioSucupira usuarioLogado = getUsuarioLogado();
				
				SegurancaService service = servico.getService();
				
				//Indica o usuário recuperado de acordo com o CPF e senha informados.
				UsuarioSucupira usuarioRecuperado = new UsuarioSucupira(service.autenticaByUsuarioSenha(cpf,senha));
				
				if(ValidatorUtil.isEmpty(usuarioRecuperado.getId())){
					erros.addErro("CPF e/ou senha incorretos.");
					return false;
				}
				
				if(ValidatorUtil.isNotEmpty(usuarioRecuperado)){
					PessoaFisica pf = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(cpf, TipoIdentificadorRegistrado.CPF);
					
					if(pf != null){
						usuarioRecuperado.setPessoaFisica(pf);
						usuarioRecuperado.setId(pf.getId());
					}
					
					if(!usuarioRecuperado.getId().equals(usuarioLogado.getId())){
						erros.addErro("O CPF informado não corresponde ao usuário logado.");
						return false;
					}
				}
				
				return true;
			}
			else
				return false;
		} catch(Exception e){
			erros.addErro("CPF e/ou senha incorretos.");
			return false;
		}
	}
	
	/**
	 * Verifica se existe algum erro na validação do cpf e senha informados
	 * 
	 * @return
	 */
	public boolean validate(ListaMensagens lista){
		if(!validaCpfSenha()){
			lista.addAll(getErros());
			return false;
		}
		else
			return true;
	}
	
	/**
	 * Verifica se existe usuário de acordo com o CPF e a Senha
	 * 
	 * @param pessoa
	 * @return
	 * @throws NegocioException 
	 */
	private boolean validaCpfSenha(Pessoa pessoa) throws NegocioException{
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(cpf, "CPF", erros);
		ValidatorUtil.validateRequired(senha, "Senha", erros);
		
		if(!erros.isEmpty())
			return false;
		
		SegurancaService service = servico.getService();
		
		try {
			if(!ValidatorUtil.isEmpty(cpf) && !ValidatorUtil.isEmpty(senha)){
				
				//Indica o usuário recuperado de acordo com o CPF e senha informados.
				UsuarioSucupira usuarioRecuperado = new UsuarioSucupira(service.autenticaByUsuarioSenha(cpf,senha));
				
				if(ValidatorUtil.isEmpty(usuarioRecuperado.getId())){
					erros.addErro("CPF e/ou senha incorretos.");
					return false;
				}
				
				if(ValidatorUtil.isNotEmpty(usuarioRecuperado)){
					PessoaFisica pf = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(cpf, TipoIdentificadorRegistrado.CPF);
					
					if(pf != null){
						usuarioRecuperado.setPessoaFisica(pf);
						usuarioRecuperado.setId(pf.getId());
					}
					
					if(usuarioRecuperado.getPessoaFisica().getId() != pessoa.getId()){
						erros.addErro("O CPF informado não corresponde ao usuário logado.");
						return false;
					}
				}
				
				return true;
			}
			else
				return false;
		} catch(Exception e){
			erros.addErro("CPF e/ou senha incorretos.");
			return false;
		}
	}
	
	/**
	 * Responsável por verificar se os campos obrigatórios foram preenchidos
	 * 
	 * @param pessoa
	 * @param lista
	 * @return
	 * @throws NegocioException 
	 */
	public boolean validate(Pessoa pessoa, ListaMensagens lista) throws NegocioException{
		if(!validaCpfSenha(pessoa)){
			lista.addAll(getErros());
			return false;
		}
		else
			return true;
	}

	public String getCpf() {
		return cpf;
	}

	public void setCpf(String cpf) {
		this.cpf = cpf;
	}

	public String getSenha() {
		return senha;
	}

	public void setSenha(String senha) {
		this.senha = senha;
	}

	public ListaMensagens getErros() {
		return erros;
	}

	public void setErros(ListaMensagens erros) {
		this.erros = erros;
	}

}
