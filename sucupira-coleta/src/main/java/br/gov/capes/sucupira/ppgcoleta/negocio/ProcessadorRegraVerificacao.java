package br.gov.capes.sucupira.ppgcoleta.negocio;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.sucupira.ppgcoleta.dao.RegraVerificacaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.RegraVerificacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por persistir os dados da regra de verificação
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorRegraVerificacao extends ProcessadorSucupira{
	
	/** Responsável por realizar as consultas de regras de verificação */
	@Inject
	private RegraVerificacaoDao dao;
	
	/**
	 * Responsável por salvar as alterações de regra no banco de dados
	 * 
	 * @param regra
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrarAlterar(RegraVerificacao regra) throws NegocioException, DAOException{
		validate(regra);
		
		save(regra);
	}

	/**
	 * Responsável por verificar se os campos obrigatórios de regra de verificação foram 
	 * preenchidos
	 * 
	 * @param regra
	 * @throws NegocioException
	 */
	private void validate(RegraVerificacao regra) throws NegocioException {
		RegraVerificacao fromBanco = dao.findByNome(regra.getNome().trim());
		
		if(fromBanco != null && fromBanco.getId() != regra.getId()){
			throw new NegocioException(MensagensArquitetura.CAMPO_JA_INFORMADO, "Nome");
		}
	}

	/**
	 * Método responsável por ativar ou desativar a regra de verificação
	 * 
	 * @param regra
	 * @throws DAOException
	 */
	public void ativarDesativar(RegraVerificacao regra) throws DAOException {
		update(regra);
	}

}
