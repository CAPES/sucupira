package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorAvaliacaoPrograma extends ProcessadorSucupira {	
	
	@EJB
	private ProcessadorSituacaoAvaliacaoPrograma processadorSituacao;
	
	/**
	 * Cadastra uma relação entre o programa e o periodod de avaliação e registra sua situação atual
	 * 
	 * @param programa
	 * @param periodo
	 * @throws NegocioException
	 */
	public AvaliacaoPrograma cadastrar (Programa programa, PeriodoAvaliacao periodo) throws NegocioException {
		validate(programa,periodo);
		
		AvaliacaoPrograma avaliacao = new AvaliacaoPrograma();
		avaliacao.setPrograma(programa);
		avaliacao.setPeriodoAvaliacao(periodo);
		avaliacao.setSituacao(null);
	
		try {
			save(avaliacao);
		} catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao salvar o registro da avaliação do programa '"+programa.getDescricao()+"'.",e);
		}
		
		return avaliacao;
	}

	/**
	 * Cadastra uma relação entre os programas e o periodo de avaliação e registra sua situação atual
	 * 
	 * @param programa
	 * @param periodo
	 * @throws NegocioException
	 */
	public Map<Programa, AvaliacaoPrograma> cadastrar(List<Programa> programas, PeriodoAvaliacao periodo) throws NegocioException {

		Map<Programa,AvaliacaoPrograma> avaliacaoProgramas = new HashMap<Programa, AvaliacaoPrograma>();
		for (Programa programa : programas){
			validate(programa, periodo);
			
			AvaliacaoPrograma avaliacaoPrograma = new AvaliacaoPrograma();
			avaliacaoPrograma.setPrograma(programa);
			avaliacaoPrograma.setPeriodoAvaliacao(periodo);
			avaliacaoPrograma.setSituacao(null);
			avaliacaoProgramas.put(programa,avaliacaoPrograma);
		}
		try {
			save(avaliacaoProgramas.values());
		} catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao salvar os registros da avaliação dos programas",e);
		}
		
		return avaliacaoProgramas;
	}
	
	private void validate(Programa programa, PeriodoAvaliacao periodo) throws NegocioException {
		if (getDao(AvaliacaoProgramaDao.class).existeAvaliacaoPrograma(programa.getId(), periodo.getId()))
			throw new NegocioException("Já existe uma um registro de avaliação para o programa '"+programa.getDescricao()+"' no período informado.");
		
	}
}
