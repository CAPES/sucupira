package br.gov.capes.sucupira.avaliacao.negocio;

import java.nio.ByteBuffer;
import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.google_auth.GoogleAuthenticatorUtil;
import br.gov.capes.arq.negocio.ProcessadorCadastro;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.PessoaFisicaDao;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.avaliacao.dao.TokenAcessoFichaDao;
import br.gov.capes.sucupira.avaliacao.dominio.TokenAcessoFicha;

@Stateless
public class ProcessadorTokenAcessoFicha extends ProcessadorCadastro{

	public static final int VALIDADE_TOKEN_SEGUNDOS = 300;
	
	@Inject
	private TokenAcessoFichaDao dao;
	
	@Inject
	private PessoaFisicaDao daoPessoaFisica;
	
	public void geraTokenAcesso(PessoaFisica pf) throws NegocioException {
		
		if (pf == null)
			throw new NegocioException("Dados da pessoa não informados");
		
		PessoaFisica pessoaBase = daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, pf.getId());
		if (ValidatorUtil.isEmpty(pessoaBase)) 
			throw new NegocioException("A pessoa informada não existe ou é inválida.");
		
		if (dao.existeTokenAtivo(pf.getId())) {
			throw new NegocioException("Já foi gerado um token de acesso para o usuário.");
		}
		
		Date current = new Date();
		String secret = GoogleAuthenticatorUtil.generateSecretKey(longToBytes(pf.getId()+current.getTime()));
		
		TokenAcessoFicha tokenAcesso = new TokenAcessoFicha();
		tokenAcesso.setPessoa(pf);
		tokenAcesso.setSecretKey(secret);
		tokenAcesso.setAtivo(true);
		tokenAcesso.setUtilizado(false);
		tokenAcesso.setDataCriacao(current);
		try {
			dao.persist(tokenAcesso);
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao persistir o token de acesso.");
		}
		
	}

	public void marcaAcesso(PessoaFisica pf) throws NegocioException {
		if (pf == null)
			throw new NegocioException("Dados da pessoa não informados");
		
		PessoaFisica pessoaBase = daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, pf.getId());
		if (ValidatorUtil.isEmpty(pessoaBase)) 
			throw new NegocioException("A pessoa informada não existe ou é inválida.");
		
		TokenAcessoFicha tokenBase = dao.findAtivoByIdPessoa(pf.getId());
		if (tokenBase == null) {
			throw new NegocioException("O usuário não possui token de acesso.");
		}
		
		tokenBase.setUtilizado(true);
		try {
			dao.update(tokenBase);
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao atualizar o token de acesso.");
		}
	}
	
	public void inativarTokenAcesso(PessoaFisica pf) throws NegocioException {
		if (pf == null)
			throw new NegocioException("Dados da pessoa não informados");
		
		PessoaFisica pessoaBase = daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, pf.getId());
		if (ValidatorUtil.isEmpty(pessoaBase)) 
			throw new NegocioException("A pessoa informada não existe ou é inválida.");
		
		TokenAcessoFicha tokenBase = dao.findAtivoByIdPessoa(pf.getId());
		if (tokenBase == null) {
			throw new NegocioException("O usuário não possui token de acesso.");
		}
		
		tokenBase.setAtivo(false);
		try {
			dao.update(tokenBase);
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao inativar o token de acesso.");
		}
	}
	
	private byte[] longToBytes(long x) {
	    ByteBuffer buffer = ByteBuffer.allocate(Long.SIZE);
	    buffer.putLong(x);
	    return buffer.array();
	}
	
}
