package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducaoRelevante;

/**
 * Realiza os teste unitários sobre o executor de coleta de dados de ProducaoRelevante
 * @author Jusabe Samuel
 */
public class ExecutorColetaDadosProducaoRelevanteTest {

	private ExecutorColetaDadosProducaoRelevante executor;
	
	@Before
	public void init(){
		executor = new ExecutorColetaDadosProducaoRelevante();
	}
	
	@Test
	public void coletarProducaoRelevante_ProducaoRelevante_CorrectMappingToAddProducaoRelevante(){
	
		ProducaoRelevante producao = buildProducaoRelevante();
		
		AddProducaoRelevante addProducao = executor.coletarProducaoRelevante(producao);
		
		assertEquals(producao.getId(), addProducao.getIdProducaoRelevante());
		assertEquals(producao.getProducao().getId(), addProducao.getIdProducaoIntelectual());
		assertEquals(producao.getNrOrdem(), addProducao.getNrOrdem());
		
	}

	/**
	 * Cria uma {@link ProducaoRelevante} com dados aleatórios
	 * @return
	 */
	private ProducaoRelevante buildProducaoRelevante() {
		ProducaoRelevante producao = new ProducaoRelevante();
		producao.setId(1);
		producao.setProducao(new Producao(44));
		producao.setNrOrdem(3);
		return producao;
	}
}
