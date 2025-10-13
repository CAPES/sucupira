package br.gov.capes.corporativo.negocio;

import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.negocio.ProcessadorCadastro;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaAvaliacaoConhecimento;
import br.gov.capes.corporativo.dominio.AreaConhecimento;

/**
 * Responsável realizar as validações das regras de negócio da Área de Conhecimento.
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorAreaConhecimento extends ProcessadorCadastro{
	
	/** Realiza as consultas referente a área de conhecimento */
	@Inject
	private AreaConhecimentoDao dao;
	
	public void cadastrar(AreaConhecimento area, AreaAvaliacao areaAvaliacao) throws Exception{
		/**
		 * TODO 
		 * 
		 * Falta implementar:
		 * 
		 * Caso_Uso_PLA_06_Manutencao_Area_Conhecimento
		 *  # RN02 - A escolha da área de avaliação irá refletir em todo o triênio corrente.
		 * 
		 */
		validate(area);
		
		area.setAreaConhecimento(dao.findByPrimaryKey(AreaConhecimento.class, area.getAreaConhecimento().getId()));
		
		area.setDhUltimaAlteracao(new Date());
		area.setNrVersao((short)1);
		
		dao.save(area);
		
		if(areaAvaliacao.getAreasConhecimento() != null){
			for(AreaAvaliacaoConhecimento a : areaAvaliacao.getAreasConhecimento())
				a.setAreaConhecimento(area);
			
			area.setAreaAvaliacao(areaAvaliacao);
			
			dao.update(area);
		}
	}
	
	public void alterar(AreaConhecimento area) throws Exception{
		validate(area);
		area.setDhUltimaAlteracao(new Date());
		area.setAreaConhecimento(getGenericDao().findByPrimaryKey(area.getAreaConhecimento()));
		dao.update(area);
	}
	
	/*public void remover(AreaConhecimento area) throws Exception{
		if(dao.existeProgramaEmFuncionamentoAssociado(area.getId()))
			throw new NegocioException("Não é possível remover a área de conhecimento, pois existem programas associados a ela.");
		
		List<AreaAvaliacaoConhecimento> areas = dao.findAreasAvaliacaoConhecimento(area.getId());
		for(AreaAvaliacaoConhecimento a : areas){
			a.setDtExclusao(new Date());
			a.setDhUltimaAlteracao(new Date());
			a.setDsUsuarioUltimaAlteracao(area.getDsUsuarioUltimaAlteracao());
			dao.update(a);
		}
		
		area.setInAtivo(false);
		area.setDhUltimaAlteracao(new Date());
		dao.update(area);
	}*/
	
	private void validate(AreaConhecimento area) throws Exception {
		if(dao.existeAreaConhecimento(area.getId(), area.getNome()))
			throw new NegocioException("O nome informado já está associado a uma Área de Conhecimento.");
	}
	
}