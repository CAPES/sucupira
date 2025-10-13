package br.gov.capes.sucupira.lattes.negocio;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.lattes.dominio.CurriculoProducaoLattes;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorDependenciasLattes extends ProcessadorSucupira{
	
	@Inject
	private ProcessadorAssociarProducao processadorAssociacao;
	
	public void removeDependenciasByProducaoIntelectual(Producao producao) throws DAOException{
		if(ValidatorUtil.isNotEmpty(producao)){
			removerCurriculoProducaoLattes(producao);
			
			removerAssociacoesProducao(producao);
		}
	}
	
	private void removerCurriculoProducaoLattes(Producao producao) throws DAOException{
		if(ValidatorUtil.isNotEmpty(producao))
			getGenericDao().updateFields(CurriculoProducaoLattes.class, new String[]{"producao.id"}, new Object[]{null}, new String[]{"producao.id"}, new Object[]{producao.getId()});
	}
	
	private void removerAssociacoesProducao(Producao producao) throws DAOException{
		processadorAssociacao.removerAssociacoesByProducao(producao);
	}
	
}