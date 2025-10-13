package br.gov.capes.sucupira.avaliacao.negocio;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado para o parecer adicional da ficha do CTC
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorParecerAdicionalFicha extends ProcessadorSucupira {
	
	/** Responsável pelas validações de regra de negócio de proposta de programa */
	@Inject
	private ProcessadorPropostaPrograma processador;
	
	/**
	 * Método responsável pelo parecer adicional de ficha de CTC
	 * 
	 * @param ficha
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void liberarParecerAdicional(FichaAvaliacaoProposta ficha) throws DAOException, NegocioException{
	
		PropostaPrograma proposta = getGenericDao().findByPrimaryKey(PropostaPrograma.class, ficha.getProposta().getId());
		
		processador.atualizarSituacao(proposta, TipoSituacaoProposta.EM_DILIGENCIA_A_AREA);
		
	}

}
