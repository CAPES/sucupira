package br.gov.capes.corporativo_pre.negocio;

import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;

import br.gov.capes.arq.email.MailHelper;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.negocio.ProcessadorCadastro;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo_pre.dao.CorreioEletronicoPreDao;
import br.gov.capes.corporativo_pre.dao.IdentificadorRegistradoPreDao;
import br.gov.capes.corporativo_pre.dao.NomeAbntPreDao;
import br.gov.capes.corporativo_pre.dao.PessoaFisicaPreDao;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;

@Stateless
public class ProcessadorPessoaPre extends ProcessadorCadastro {

	/**
	 * Responsável por atualizar o email, título e abreviaturas da pessoa
	 * 
	 * @param pessoa
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void cadastraPessoaFisicaPre(PessoaFisicaPre pessoa) throws DAOException, NegocioException{
		
		validaCadastro(pessoa);
		
		long idPessoa = getDao(PessoaFisicaPreDao.class).findIdPessoa(
				pessoa.getIdentificador().getTipo().getId(),pessoa.getIdentificador().getNumero());
		
		if(idPessoa > 0)
			pessoa.setId(idPessoa);

		pessoa.setTipo('F');
		
		if(pessoa.getIdentificador().getTipo().isCPF())
			pessoa.getIdentificador().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
		
		saveOrUpdate(pessoa);
		
		cadastraAtualizaIdentificador(pessoa);
		cadastraAtualizaCorreioEletronico(pessoa);
		cadastraAtualizaAbreviatura(pessoa);
	}
	
	/**
	 * Responsável por validar o objeto antes de realizar a persistência.
	 * @param pessoa
	 * @throws NegocioException
	 */
	private void validaCadastro(PessoaFisicaPre pessoa) throws NegocioException {
		if (pessoa == null){
			throw new NegocioException("A pessoa não foi preenchidos.");
		} else {
			if (ValidatorUtil.isEmpty(pessoa)){
				if (ValidatorUtil.isEmpty(pessoa.getNome())
					|| ValidatorUtil.isEmpty(pessoa.getPais())
					|| ValidatorUtil.isEmpty(pessoa.getDtNascimento())
					|| ValidatorUtil.isEmpty(pessoa.getGenero())
					|| ValidatorUtil.isEmpty(pessoa.getNomesAbreviados()))
				throw new NegocioException("Dados obrigatórios não foram preenchidos.");
			
				if (pessoa.getIdentificador() != null) {
					if (ValidatorUtil.isEmpty(pessoa.getIdentificador().getNumero())
						|| ValidatorUtil.isEmpty(pessoa.getIdentificador().getPaisExpedidor())
						|| ValidatorUtil.isEmpty(pessoa.getIdentificador().getTipo()))
						throw new NegocioException("Dados obrigatórios não foram preenchidos.");
				} else
					throw new NegocioException("Dados obrigatórios não foram preenchidos.");
			}
			
			if (pessoa.getCorreioEletronico() != null){
				if (ValidatorUtil.isEmpty(pessoa.getCorreioEletronico().getDsCorreioEletronico()))
					throw new NegocioException("Dados obrigatórios não foram preenchidos.");
				else if (!MailHelper.emailValido(pessoa.getCorreioEletronico().getDsCorreioEletronico()))
					throw new NegocioException("E-mail em formato inválido.");
			} else
				throw new NegocioException("Dados obrigatórios não foram preenchidos.");
		}
	}
	
	/**
	 * Método responsável por atualizar os dados de documento do Docente no cadastro
	 * 
	 * @param pessoa
	 * @throws DAOException
	 */
	private void cadastraAtualizaIdentificador(PessoaFisicaPre pessoa) throws DAOException{
		if(pessoa.getIdentificador() != null){
			long idIdentificador = getDao(IdentificadorRegistradoPreDao.class).findIdIdentificador(
					pessoa.getIdentificador().getTipo().getId(), pessoa.getIdentificador().getNumero());
			
			if(idIdentificador > 0)
				pessoa.getIdentificador().setId(idIdentificador);
			else{
				if(pessoa.getIdentificador().getTipo().isCPF())
					pessoa.getIdentificador().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
				else
					pessoa.getIdentificador().setPaisExpedidor(pessoa.getPais());
				pessoa.getIdentificador().setPessoa(pessoa);
				saveOrUpdate(pessoa.getIdentificador());
			}
		}
	}
	
	/**
	 * Método responsável em atualizar o email do Docente no cadastro
	 * 
	 * @param pessoa
	 * @throws DAOException
	 */
	private void cadastraAtualizaCorreioEletronico(PessoaFisicaPre pessoa) throws DAOException{
		if(pessoa.getCorreioEletronico() != null){
			
			long idEmail = getDao(CorreioEletronicoPreDao.class).findIdCorreioEletronico(
					pessoa.getId(), pessoa.getCorreioEletronico().getDsCorreioEletronico());
			
			if(idEmail > 0)
				pessoa.getCorreioEletronico().setId(idEmail);
			
			List<Long> ids = getDao(CorreioEletronicoPreDao.class).findIdsOutrosEmailsPrincipaisByPessoa(pessoa.getId(), pessoa.getCorreioEletronico().getId());
			if (ids != null && !ids.isEmpty())
				getGenericDao().updateField(CorreioEletronicoPre.class, ids, "inPrincipalFinalidade", 'N');
			
			pessoa.getCorreioEletronico().setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.CONTATO));
			pessoa.getCorreioEletronico().setEmailPrincipal(true);
			pessoa.getCorreioEletronico().setPessoa(pessoa);
			saveOrUpdate(pessoa.getCorreioEletronico());
		}
	}
	
	/**
	 * Método responsável em atualizar a abreviatura de nome do Docente no cadastro
	 * 
	 * @param pessoa
	 * @throws DAOException
	 */
	private void cadastraAtualizaAbreviatura(PessoaFisicaPre pessoa) throws DAOException{
		Map<String, Long> abreviaturas = getDao(NomeAbntPreDao.class).findAbreviaturasByPessoa(pessoa.getId());
		
		if(!ValidatorUtil.isEmpty(pessoa.getNomesAbreviadosRemovidos())){
			for(NomeAbntPre a : pessoa.getNomesAbreviadosRemovidos()){
				if(abreviaturas.containsKey(a.getNmAbreviadoAbnt())){
					a.setId(abreviaturas.get(a.getNmAbreviadoAbnt()));
					remove(a);
				}
			}
		}
		
		if(!ValidatorUtil.isEmpty(pessoa.getNomesAbreviados())){
			for(NomeAbntPre a : pessoa.getNomesAbreviados()){
				if(abreviaturas.containsKey(a.getNmAbreviadoAbnt()))
					a.setId(abreviaturas.get(a.getNmAbreviadoAbnt()));
				
				if(a.isNomeAbntPrincipal())
					a.setInPrincipal('S');
				else
					a.setInPrincipal('N');
				
				a.setPessoaFisica(pessoa);
				saveOrUpdate(a);
			}
		}
	}
}
