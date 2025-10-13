package br.gov.capes.corporativo.negocio;

import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.negocio.ProcessadorCadastro;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaAvaliacaoConhecimento;

/**
 * Responsável realizar as validações das regras de negócio da Área de Avaliação
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorAreaAvaliacao extends ProcessadorCadastro{
	
	@Inject
	private AreaAvaliacaoDao dao;
	
	public void cadastrar(AreaAvaliacao area) throws Exception{
		area.setDhUltimaAlteracao(new Date());
		area.setNrVersao((short)1);
		area.setAreasConhecimentoRemovidas(null);
		dao.save(area);
		
		if(area.getAreasConhecimento() != null){
			for(AreaAvaliacaoConhecimento a : area.getAreasConhecimento()){
				a.setAreaAvaliacao(area);
				a.getAreaConhecimento().setAreaAvaliacao(area);
				dao.save(a.getAreaConhecimento());
			}
		}
		
		validate(area);
	}
	
	/**
	 * Método responsável pela alteração de área de avaliação
	 * 
	 * @param area
	 * @throws Exception
	 */
	public void alterar(AreaAvaliacao area) throws Exception{
		if(area.getAreasConhecimentoRemovidas() != null){
			for(AreaAvaliacaoConhecimento a : area.getAreasConhecimentoRemovidas()){
				a.setAreaAvaliacao(area);
				a.getAreaConhecimento().setAreaAvaliacao(null);
				if(a.getId() > 0)
					dao.update(a.getAreaConhecimento());
			}
		}
		
		if(area.getAreasConhecimento() != null){
			for(AreaAvaliacaoConhecimento a : area.getAreasConhecimento()){
				a.setAreaAvaliacao(area);
				a.getAreaConhecimento().setAreaAvaliacao(area);
				if(a.getId() <= 0)
					dao.update(a.getAreaConhecimento());
			}
		}
		
		validate(area);
		
		area.setDhUltimaAlteracao(new Date());
		area.setAreasConhecimentoRemovidas(null);
		dao.update(area);
	}
	
	/**
	 * Método responsável por validar os dados da área de avaliação
	 * 
	 * @param area
	 * @throws NegocioException
	 */
	private void validate(AreaAvaliacao area) throws NegocioException{
		for(AreaAvaliacaoConhecimento a : area.getAreasConhecimento()){
			if(dao.existeAreaConhecimentoAssociada(a.getAreaAvaliacao().getId(), a.getAreaConhecimento().getId())){
				throw new NegocioException("A área de conhecimento " + a.getAreaConhecimento() +
						" já está associada a outra área de avaliação.");
			}
		}
	}

}
