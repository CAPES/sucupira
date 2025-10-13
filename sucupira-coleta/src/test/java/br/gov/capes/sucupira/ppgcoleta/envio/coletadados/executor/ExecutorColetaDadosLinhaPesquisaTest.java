package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import static org.junit.Assert.assertEquals;

import java.util.Date;

import org.junit.Test;

import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;

/**
 * Responsável por realizar os testes unitários sobre o executor de coleta de dados Linha de Pesquisa
 * @author Jusabe Samuel
 *
 */
public class ExecutorColetaDadosLinhaPesquisaTest {

	@Test
	public void coletaLinhaPesquisa_LinhaPesquisa_CorrectMappingToAddContexto(){
		
		LinhaPesquisa linha = buildLinhaPesquisa();
		
		ExecutorColetaDadosLinhaPesquisa executor = new ExecutorColetaDadosLinhaPesquisa();
		AddContexto addContexto = executor.coletaLinhaPesquisa(linha);
		
		assertEquals((Long)linha.getAreaConcentracaoPrograma().getId(), addContexto.getIdAreaConcentracao());
		assertEquals(linha.getAreaConcentracaoPrograma().getNome(), addContexto.getNomeAreaConcentracao());
		assertEquals(linha.getAreaConcentracaoPrograma().getDataInclusao(), addContexto.getDataInicioArea());
		assertEquals(linha.getAreaConcentracaoPrograma().getDataExclusao(), addContexto.getDataFimArea());
		
		assertEquals((Long)linha.getId(), addContexto.getIdLinhaPesquisa());
		assertEquals(linha.getNome().trim(), addContexto.getNomeLinhaPesquisa());
		assertEquals(linha.getDescricao(), addContexto.getDescricaoLinhaPesquisa());
		assertEquals(linha.getDhInicio(), addContexto.getDataInicioLinha());
		assertEquals(linha.getDhFim(), addContexto.getDataFimLinha());
		
	}

	/**
	 * Cria uma {@link LinhaPesquisa} com dados aleatórios
	 * @return
	 */
	private LinhaPesquisa buildLinhaPesquisa() {
		LinhaPesquisa linha = new LinhaPesquisa();
		
		linha.setId(32);
		linha.setNome("  nome linha ");
		linha.setDescricao("descriacao linha");
		linha.setDhInicio(new Date());
		linha.setDhFim(new Date());
		
		linha.getAreaConcentracaoPrograma().setId(24);
		linha.getAreaConcentracaoPrograma().setNome(" nome area ");
		linha.getAreaConcentracaoPrograma().setDataInclusao(new Date());
		linha.getAreaConcentracaoPrograma().setDataExclusao(new Date());
		
		return linha;
	}
	
}
