package br.gov.capes.sucupira.coletaonline.negocio;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.sucupira.coletaonline.dao.TipoParticipacaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve tipo de participação
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorTipoParticipacao extends ProcessadorSucupira{

	/** Responsável pelas consultas do tipo de participação */
	@Inject
	private TipoParticipacaoDao dao;
	
	/**
	 * Método responsável por salvar o {@link TipoParticipacao}
	 * 
	 * @param tipoParticipacao
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void salvar(TipoParticipacao tipoParticipacao) throws DAOException, NegocioException{
		validate(tipoParticipacao);
		save(tipoParticipacao);
	}
	
	/**
	 * Método responsável pela alteração do {@link TipoParticipacao}
	 * 
	 * @param tipoParticipacao
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void alterar(TipoParticipacao tipoParticipacao) throws DAOException, NegocioException{
		validate(tipoParticipacao);
		update(tipoParticipacao);
	}

	/**
	 * Método responsável pela ativação ou desativação do {@link TipoParticipacao}
	 * 
	 * @param tipoParticipacao
	 * @throws DAOException
	 */
	public void ativarDesativar(TipoParticipacao tipoParticipacao)  throws DAOException{
		update(tipoParticipacao);
	}
	
	/**
	 * Verifica campos obrigatórios referente a {@link TipoParticipacao} foram preechidos 
	 * 
	 * @param tipoParticipacao
	 * @throws NegocioException
	 */
	private void validate(TipoParticipacao tipoParticipacao) throws NegocioException{
		TipoParticipacao aux = dao.findTipoParticipacaoByNome(tipoParticipacao.getNome());
		if(aux != null && aux.getId() != tipoParticipacao.getId())
			throw new NegocioException(MensagensArquitetura.CAMPO_JA_INFORMADO, "Participação do Participante Externo");
	}
}
