package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

import br.gov.capes.sucupira.coletaonline.dominio.ConteudoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPropostaPrograma;

/**
 * Realiza os teste unitários sobre o executor de coleta de dados da Proposta de Programa
 * @author Jusabe Samuel
 */
public class ExecutorColetaDadosPropostaTest {

	private ExecutorColetaDadosProposta executor;
	
	@Before
	public void init(){
		executor = new ExecutorColetaDadosProposta();
	}
	
	@Test
	public void coletarItemPropostaPrograma_ItemPropostaPrograma_CorrectMappingToAddPropostaPrograma(){
		
		MetadadosPrograma metadadosPrograma = buildMetadadoPrograma();
		DetalheMetadadoPrograma detalheMetadado = buildDetalheMetadado();
		ConteudoMetadado conteudoMetadado = builConteudoMetadado();
		
		AddPropostaPrograma addPropostaPrograma = executor.coletarItemPropostaPrograma(metadadosPrograma, detalheMetadado, conteudoMetadado);
		
		assertEquals(metadadosPrograma.getId(), addPropostaPrograma.getIdItemMetadado());
		assertEquals(metadadosPrograma.getNrOrdemApresentacao(), addPropostaPrograma.getOrdemItemMetadado());
		assertEquals(metadadosPrograma.getNmItemPropostaPrograma(), addPropostaPrograma.getItemMetadado());
		assertEquals(detalheMetadado.getId(), addPropostaPrograma.getIdDetalheItemMetadado());
		assertEquals(detalheMetadado.getNrOrdemApresentacao(), addPropostaPrograma.getOrdemDetalheItemMetadado());
		assertEquals(detalheMetadado.getNmDetalheMetadadoPrograma(), addPropostaPrograma.getDetalheItemMetadado());
		assertEquals(conteudoMetadado.getId(), addPropostaPrograma.getIdConteudoMetadado());
		assertEquals(conteudoMetadado.getVlConteudoMetadado(), addPropostaPrograma.getConteudoMetadado());
		
	}

	/**
	 * Cria um {@link ConteudoMetadado} com dados aleatórios
	 * @return
	 */
	private ConteudoMetadado builConteudoMetadado() {
		ConteudoMetadado conteudo = new ConteudoMetadado();
		conteudo.setId(5);
		conteudo.setVlConteudoMetadado("valo conteudo");
		return conteudo;
	}

	/**
	 * Cria um {@link DetalheMetadadoPrograma} com dados aleatórios
	 * @return
	 */
	private DetalheMetadadoPrograma buildDetalheMetadado() {
		DetalheMetadadoPrograma detalhe = new DetalheMetadadoPrograma();
		detalhe.setId(3);
		detalhe.setNrOrdemApresentacao(44);
		detalhe.setNmDetalheMetadadoPrograma("nome detalhe");
		return detalhe;
	}

	/**
	 * Cria um {@link MetadadosPrograma} com dados aleatórios
	 * @return
	 */
	private MetadadosPrograma buildMetadadoPrograma() {
		MetadadosPrograma metadado = new MetadadosPrograma();
		metadado.setId(98);
		metadado.setNrOrdemApresentacao(3);
		metadado.setNmItemPropostaPrograma("nome item");
		return metadado;
	}
	
}
