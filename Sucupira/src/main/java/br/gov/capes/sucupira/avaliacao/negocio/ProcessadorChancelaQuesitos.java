package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.Date;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoFichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFicha;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que 
 * envolve a chancela dos pesos de uma ficha de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorChancelaQuesitos extends ProcessadorSucupira{
	
	/**
	 * Responsável por chancelar os pesos da ficha de avaliação
	 * 
	 * @param fichaArea
	 * @throws DAOException
	 */
	public void chancelar(FichaAreaAvaliacao fichaArea) throws DAOException{
		SituacaoFichaAreaAvaliacao situacao = new SituacaoFichaAreaAvaliacao();
		situacao.setDescricao("Chancelada");
		situacao.setDataCadastro(new Date());
		situacao.setPessoa(getUsuarioLogado().getPessoaFisica());
		situacao.setFichaArea(fichaArea);
		situacao.setTipo(TipoSituacaoFicha.CHANCELADA_PESOS);
		save(situacao);
		
		getGenericDao().updateField(FichaAreaAvaliacao.class, fichaArea.getId(), "situacao.id", situacao.getId());
	}
	
	/**
	 * Responsável por recusar os pesos da ficha de avaliação
	 * 
	 * @param fichaArea
	 * @throws DAOException
	 */
	public void recusar(FichaAreaAvaliacao fichaArea) throws DAOException{
		SituacaoFichaAreaAvaliacao situacao = new SituacaoFichaAreaAvaliacao();
		situacao.setDescricao("Recusada");
		situacao.setDataCadastro(new Date());
		situacao.setPessoa(getUsuarioLogado().getPessoaFisica());
		situacao.setFichaArea(fichaArea);
		situacao.setTipo(TipoSituacaoFicha.RECUSADA);
		save(situacao);
		
		getGenericDao().updateField(FichaAreaAvaliacao.class, fichaArea.getId(), "situacao.id", situacao.getId());
	}

}
