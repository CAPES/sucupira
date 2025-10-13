package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoAgenciaFomento;

/**
 * Processador que realiza o cadastro de Financiadores
 * 
 * @author Thiago Adelino
 *
 */
@Stateless
public class ProcessadorCadastroFinanciadores extends ProcessadorPessoa {

	/** Realiza as consultas referente a Financiador */
	@Inject
	private FinanciadorDao daoFinanciador;
	
	/**
	 * Método responsável pelo cadastro de Financiador sendo pessoa Jurídica
	 * 
	 * @param financiador
	 * @param pessoaJuridica
	 * @param enderecoUrl
	 * @param identificadorRegistrado
	 * @param tipoAgenciaFomento
	 * @param tipoIdentificadorRegistrado
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrarFinanciadorPessoaJuridica(Financiador financiador, Pessoa pessoaJuridica, EnderecoURL enderecoUrl, 
			IdentificadorRegistrado identificadorRegistrado, long tipoAgenciaFomento, long tipoIdentificadorRegistrado) throws NegocioException, DAOException {
		
		validarCadastro(pessoaJuridica);
		cadastrarFinanciadoJuridico(financiador, pessoaJuridica, enderecoUrl, identificadorRegistrado, tipoAgenciaFomento, tipoIdentificadorRegistrado);
	}
	
	/**
	 * Método responsável pelo cadastro de Financiador sendo pessoa Física
	 * 
	 * @param financiador
	 * @param pessoaFisica
	 * @param correioEletronico
	 * @param identificadorRegistrado
	 * @param tipoAgenciaFomento
	 * @param tipoIdentificadorRegistrado
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrarFinanciadorPessoaFisica(Financiador financiador, PessoaFisica pessoaFisica, CorreioEletronico correioEletronico, 
			IdentificadorRegistrado identificadorRegistrado, long tipoAgenciaFomento, long tipoIdentificadorRegistrado) throws NegocioException, DAOException {
		
		validarCadastro(pessoaFisica);
		cadastrarFinanciadorFisico(financiador, pessoaFisica, correioEletronico, identificadorRegistrado, tipoAgenciaFomento, tipoIdentificadorRegistrado);
	}
	
	/**
	 * Responsável pelo cadastro de Financiador pessoa Física
	 * 
	 * @param financiador
	 * @param pessoaFisica
	 * @param correioEletronico
	 * @param identificadorRegistrado
	 * @param tipoAgenciaFomento
	 * @param tipoIdentificadorRegistrado
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void cadastrarFinanciadorFisico(Financiador financiador, PessoaFisica pessoaFisica, CorreioEletronico correioEletronico,
			IdentificadorRegistrado identificadorRegistrado, long tipoAgenciaFomento, long tipoIdentificadorRegistrado) throws DAOException, NegocioException {
		
		if(pessoaFisica.getId() == 0){
			pessoaFisica.setTpPessoa('F');
			pessoaFisica.setDhUltimaAlteracao(new Date());
			pessoaFisica.setDsUsuarioUltimaAlteracao(financiador.getDsUsuarioUltimaAlteracao());
			
			if(pessoaFisica.getIdentificadoresRegistrados() == null || pessoaFisica.getIdentificadoresRegistrados().isEmpty()){
				identificadorRegistrado.setPessoa(pessoaFisica);
				identificadorRegistrado.setDhUltimaAlteracao(new Date());
				identificadorRegistrado.setNrVersao(1);
				identificadorRegistrado.setDsUsuarioUltimaAlteracao(pessoaFisica.getDsUsuarioUltimaAlteracao());
				identificadorRegistrado.setPaisExpedidor(pessoaFisica.getPais());
				TipoIdentificadorRegistrado tipoIdent = new TipoIdentificadorRegistrado(tipoIdentificadorRegistrado);
				identificadorRegistrado.setTipoIdentificadorRegistrado(tipoIdent);
				
				pessoaFisica.setIdentificadorRegistrado(identificadorRegistrado);
				pessoaFisica.setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
				pessoaFisica.getIdentificadoresRegistrados().add(identificadorRegistrado);
				pessoaFisica.setPaisExpedidor(identificadorRegistrado.getPaisExpedidor());
				pessoaFisica.setTipoIdentificador(identificadorRegistrado.getTipoIdentificadorRegistrado());
				pessoaFisica.setDsIdentificadorRegistrado(identificadorRegistrado.getNumeroIdentificadorRegistrado());
			}
		}
		
		
		correioEletronico.setDsUsuarioUltimaAlteracao(pessoaFisica.getDsUsuarioUltimaAlteracao());
		correioEletronico.setDhUltimaAlteracao(new Date());
		correioEletronico.setInPrincipalFinalidade('S');
		correioEletronico.setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.CONTATO));
		correioEletronico.setNrVersao(1);
		correioEletronico.setPessoa(pessoaFisica);
		
		
		atualizarEmails(pessoaFisica,correioEletronico);
		
		servicoPessoa.cadastrarPessoaFisica(pessoaFisica, pessoaFisica.getDsUsuarioUltimaAlteracao());
		
		PapelPessoa p = new PapelPessoa();
		p.setPessoa(pessoaFisica);
		p.setNrVersao(1);
		p.setDsUsuarioUltimaAlteracao(financiador.getDsUsuarioUltimaAlteracao());
		TipoPapelPessoa tpp = new TipoPapelPessoa(TipoPapelPessoa.TIPO_PAPEL_FINANCIADOR);
		p.setTipoPapel(tpp);
			
		servicoPessoa.cadastrarPapel(p);
		
		financiador.setId(p.getId());
		financiador.setPapelPessoa(p);
		financiador.setDhInicio(new Date());
		financiador.setDhFim(null);
		
		TipoAgenciaFomento taf = new TipoAgenciaFomento();
		taf.setId(tipoAgenciaFomento);
		financiador.setTipoAgenciaFomento(taf);
		
		getGenericDao().persist(financiador);
	}

	/**
	 * Responsável pelo cadastro de Financiador pessoa Jurídica
	 * 
	 * @param financiador
	 * @param pessoaJuridica
	 * @param enderecoUrl
	 * @param identificadorRegistrado
	 * @param tipoAgenciaFomento
	 * @param tipoIdentificadorRegistrado
	 * @throws DAOException
	 */
	private void cadastrarFinanciadoJuridico(Financiador financiador, Pessoa pessoaJuridica, 
			EnderecoURL enderecoUrl, IdentificadorRegistrado identificadorRegistrado, long tipoAgenciaFomento, long tipoIdentificadorRegistrado) throws DAOException {
		
		
		if(pessoaJuridica.getId() == 0 && !pessoaJuridica.isIES()){
			if(!ValidatorUtil.isEmpty(pessoaJuridica.getIdentificadoresRegistrados())){
				for(IdentificadorRegistrado i : pessoaJuridica.getIdentificadoresRegistrados()){
					identificadorRegistrado = i;
					
					if(!ValidatorUtil.isEmpty(identificadorRegistrado)){
						pessoaJuridica.setIdentificadorRegistrado(identificadorRegistrado);
						pessoaJuridica.setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
						pessoaJuridica.getIdentificadoresRegistrados().add(identificadorRegistrado);
						pessoaJuridica.setPaisExpedidor(identificadorRegistrado.getPaisExpedidor());
						pessoaJuridica.setTipoIdentificador(identificadorRegistrado.getTipoIdentificadorRegistrado());
						pessoaJuridica.setDsIdentificadorRegistrado(identificadorRegistrado.getNumeroIdentificadorRegistrado());
					}
					
					break;
				}
			}
			
			pessoaJuridica.setTpPessoa('J');
			pessoaJuridica.setDhUltimaAlteracao(new Date());
			pessoaJuridica.setDsUsuarioUltimaAlteracao(financiador.getDsUsuarioUltimaAlteracao());
			
			
		}
		
		identificadorRegistrado.setPessoa(pessoaJuridica);
		identificadorRegistrado.setDhUltimaAlteracao(new Date());
		identificadorRegistrado.setNrVersao(1);
		identificadorRegistrado.setDsUsuarioUltimaAlteracao(pessoaJuridica.getDsUsuarioUltimaAlteracao());
		identificadorRegistrado.setPaisExpedidor(pessoaJuridica.getPais());
		
		TipoIdentificadorRegistrado tipoIdent = new TipoIdentificadorRegistrado(tipoIdentificadorRegistrado);
		identificadorRegistrado.setTipoIdentificadorRegistrado(tipoIdent);
		
		if(ValidatorUtil.isEmpty(pessoaJuridica.getDsIdentificadorRegistrado())){
			pessoaJuridica.setPaisExpedidor(identificadorRegistrado.getPaisExpedidor());
			pessoaJuridica.setTipoIdentificador(identificadorRegistrado.getTipoIdentificadorRegistrado());
			pessoaJuridica.setDsIdentificadorRegistrado(identificadorRegistrado.getNumeroIdentificadorRegistrado());
		}
		
		if(!pessoaJuridica.isIES()){
			enderecoUrl.setInPrincipalFinalidade("S");
			enderecoUrl.setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.COMERCIAL));
			enderecoUrl.setNrVersao(0L);
			enderecoUrl.setPessoa(pessoaJuridica);
			atualizarOuCriarEnderecoUrl(enderecoUrl, getUsuarioLogado().getLogin());
		}
		
		if(pessoaJuridica.isIES())
			servicoPessoa.cadastrarInstuicaoEnsino((InstituicaoEnsino) pessoaJuridica, pessoaJuridica.getDsUsuarioUltimaAlteracao());
		else
			servicoPessoa.cadastrarPessoaJuridica((PessoaJuridica) pessoaJuridica, pessoaJuridica.getDsUsuarioUltimaAlteracao());
		
		PapelPessoa p = new PapelPessoa();
		p.setPessoa(pessoaJuridica);
		p.setNrVersao(1);
		p.setDsUsuarioUltimaAlteracao(financiador.getDsUsuarioUltimaAlteracao());
		TipoPapelPessoa tpp = new TipoPapelPessoa(TipoPapelPessoa.TIPO_PAPEL_FINANCIADOR);
		p.setTipoPapel(tpp);
		
		servicoPessoa.cadastrarPapel(p);

		financiador.setId(p.getId());
		financiador.setPapelPessoa(p);
		financiador.setDhInicio(new Date());
		financiador.setDhFim(null);
		
		TipoAgenciaFomento taf = new TipoAgenciaFomento();
		taf.setId(tipoAgenciaFomento);
		financiador.setTipoAgenciaFomento(taf);
		
		getGenericDao().persist(financiador);
	}

	private void validarCadastro(Pessoa pessoa) throws NegocioException {
		//Verificar se já existe um financiador cadastrado com a pessoa juridica...
		if (pessoa != null && !isEmpty(daoFinanciador.findFinanciadoresByPessoa(pessoa.getId())))
			throw new NegocioException("O financiador informado já consta na base de dados do sistema.");
	}
	
	/**
	 * Método que ativa/desativa um registro de Financiador
	 * 
	 * @param financiador
	 * @throws DAOException
	 */
	public void ativarDesativarFinanciador(Financiador financiador) throws DAOException{
		if(financiador.getDhFim() == null){
			financiador.setDhFim(new Date());
		}else{
			financiador.setDhFim(null);
		}
		update(financiador);
			
	}

	/**
	 * Método que altera um Financiador pessoa jurídica
	 * 
	 * @param financiador
	 * @param pessoaJuridica
	 * @param enderecoUrl
	 * @throws DAOException
	 */
	public void alterarFinanciadorPessoaJuridica(Financiador financiador, PessoaJuridica pessoaJuridica, EnderecoURL enderecoUrl) throws DAOException {
		
		if(enderecoUrl.getId() == 0){
			enderecoUrl.setInPrincipalFinalidade("S");
			enderecoUrl.setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.COMERCIAL));
			enderecoUrl.setNrVersao(0L);
			enderecoUrl.setPessoa(pessoaJuridica);
		}
		
		if(pessoaJuridica.isIES()) {
			enderecoUrl.setPessoa(pessoaJuridica);
			servicoPessoa.cadastrarEnderecoURL(enderecoUrl);
			pessoaJuridica.setEnderecosURL(getGenericDao().findByField(EnderecoURL.class, "pessoa.id", pessoaJuridica.getId()));
			pessoaJuridica.setEmails(getGenericDao().findByField(CorreioEletronico.class, "pessoa.id", pessoaJuridica.getId()));
			servicoPessoa.cadastrarInstuicaoEnsino((InstituicaoEnsino) pessoaJuridica, pessoaJuridica.getDsUsuarioUltimaAlteracao());
		}else{
			enderecoUrl.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			enderecoUrl.setPessoa(pessoaJuridica);
			atualizarOuCriarEnderecoUrl(enderecoUrl, pessoaJuridica.getDsUsuarioUltimaAlteracao());
			servicoPessoa.cadastrarPessoaJuridica((PessoaJuridica) pessoaJuridica, pessoaJuridica.getDsUsuarioUltimaAlteracao());
		}
		
		save(financiador);
	}
	
	/**
	 * Método que altera um Financiador pessoa física
	 * 
	 * @param financiador
	 * @param pessoaFisica
	 * @param correioEletronico
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void alterarFinanciadorPessoaFisica(Financiador financiador, PessoaFisica pessoaFisica, CorreioEletronico correioEletronico) throws DAOException, NegocioException {
		if(correioEletronico.getId() == 0){
			correioEletronico.setInPrincipalFinalidade('S');
			correioEletronico.setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.CONTATO));
			correioEletronico.setNrVersao(1);
			correioEletronico.setPessoa(pessoaFisica);
			pessoaFisica.setCorreioEletronico(correioEletronico);
		}
		correioEletronico.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		correioEletronico.setPessoa(pessoaFisica);
		atualizarOuCriarEmail(correioEletronico, pessoaFisica.getDsUsuarioUltimaAlteracao());
		
		servicoPessoa.cadastrarPessoaFisica(pessoaFisica, financiador.getDsUsuarioUltimaAlteracao());
		save(financiador);
	}
	
	/**
	 * Método responsável pela atualização ou criação de endereço eletrônico
	 * 
	 * @param endereco
	 * @param usuarioLogado
	 * @throws DAOException
	 */
	private void atualizarOuCriarEnderecoUrl(EnderecoURL endereco, String usuarioLogado) throws DAOException {
		Pessoa pessoaJuridica = (Pessoa) endereco.getPessoa();
		if(pessoaJuridica.getEnderecosURL() != null){
			if(pessoaJuridica.getEnderecosURL().contains(endereco)) {
				pessoaJuridica.getEnderecosURL().remove(endereco);			
			}
		
		}else{
			pessoaJuridica.setEnderecosURL(new ArrayList<EnderecoURL>());
		}
		endereco.setDsUsuarioUltimaAlteracao(usuarioLogado);
		pessoaJuridica.getEnderecosURL().add(endereco);
	}
	
	/**
	 * Método responsável pela atualização ou criação de correio eletrônico
	 * 
	 * @param endereco
	 * @param usuarioLogado
	 * @throws DAOException
	 */
	private void atualizarOuCriarEmail(CorreioEletronico endereco, String usuarioLogado) throws DAOException {
		Pessoa pessoa = (Pessoa) endereco.getPessoa();
		if(pessoa.getEmails() != null){
			if(pessoa.getEmails().contains(endereco)) {
				pessoa.getEmails().remove(endereco);			
			}
		}else{
			pessoa.setEmails(new ArrayList<CorreioEletronico>());
		}
		endereco.setDsUsuarioUltimaAlteracao(usuarioLogado);
		pessoa.getEmails().add(endereco);
	}
}