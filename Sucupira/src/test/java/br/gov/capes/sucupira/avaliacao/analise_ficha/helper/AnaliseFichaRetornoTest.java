package br.gov.capes.sucupira.avaliacao.analise_ficha.helper;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.davi.dto.GrupoTextoProcessado;
import br.gov.capes.davi.dto.TextoProcessado;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dto.ProcessamentoTexto;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

public class AnaliseFichaRetornoTest {

	@Test
	public void quandoRealizaAnaliseDeFichaContentoInconsistencias_entaoAlteraConteudoPreenchimento() throws Exception {
		
		String textoOriginal = "Teste teste teste teste teste teste";
		
		FichaAvaliacaoPreenchida preenchimento = new FichaAvaliacaoPreenchida();
		
		// String
		preenchimento.setConceitoNota(textoOriginal);
		
		FichaPreenchidaQuesito quesito1 = new FichaPreenchidaQuesito();
		quesito1.setApreciacao(textoOriginal);
		FichaPreenchidaQuesito quesito2 = new FichaPreenchidaQuesito();
		quesito2.setApreciacao(textoOriginal);
		
		// List
		preenchimento.setPreenchimentoQuesitos(Arrays.asList(quesito1,quesito2));
		
		// Nested Object
		Reconsideracao recon = new Reconsideracao();
		recon.setJustificativa(textoOriginal);
		preenchimento.setReconsideracao(recon);
		
		FichaAvaliacaoPrograma ficha = new FichaAvaliacaoPrograma();
		ficha.setPrograma(new Programa(1));
		ficha.getPrograma().setNome("Teste");
		ficha.getPrograma().setIesPrincipal(new InstituicaoEnsino(1));
		ficha.getPrograma().getIesPrincipal().setNmPessoa("Teste1");
		ficha.setPreenchimentoFicha(preenchimento);

		TextoProcessado processo = new TextoProcessado();
		processo.setInicio(0);
		processo.setFim(5);
		processo.setMensagem("Teste");
		
		LinkedHashMap<String,Object> dados = new LinkedHashMap<String,Object>();
		dados.put("conceitoNota", Arrays.asList(processo));
		
		LinkedHashMap<String,Object> dadosQuesitos = new LinkedHashMap<String,Object>();
		LinkedHashMap<String,Object> dadosQuesito1 = new LinkedHashMap<String,Object>();
		LinkedHashMap<String,Object> dadosQuesito2 = new LinkedHashMap<String,Object>();
		dadosQuesito1.put("preenchimentoQuesitos.apreciacao", Arrays.asList(processo));
		dadosQuesito2.put("preenchimentoQuesitos.apreciacao", Arrays.asList(processo));
		dadosQuesitos.put("0",dadosQuesito1);
		dadosQuesitos.put("1",dadosQuesito2);
		dados.put("preenchimentoQuesitos", dadosQuesitos);
		
		TextoProcessado processoIes = new TextoProcessado();
		processoIes.setInicio(0);
		processoIes.setFim(5);
		processoIes.setMensagem("ies");
		dados.put("reconsideracao.justificativa", Arrays.asList(processoIes));

		GrupoTextoProcessado grupo = new GrupoTextoProcessado();
		grupo.setCount(4);
		grupo.setProcessado(dados);
		
		FichaAvaliacaoPreenchida novoPreenchimento = AnaliseFichaHelper.aplicaAnaliseFicha(ficha, dados, new AnaliseFichaRetorno() {
			
			@Override
			public String processaTextoRetorno(AbstractFichaAvaliacao ficha, String campo, String conteudo, List<ProcessamentoTexto> processados) {
				
				if (conteudo == null)
					return null;
				
				if (processados == null)
					return conteudo;
				
				StringBuilder sb = new StringBuilder(conteudo);
				for (int i = processados.size()-1 ; i >= 0; i--) {					
					ProcessamentoTexto processo = processados.get(i);
					sb.replace(processo.getInicio(), processo.getFim(), "<b 'alt'='"+processo.getMensagem()+"'>"+conteudo.substring(processo.getInicio(), processo.getFim())+"</b>");
				}
				
				return sb.toString();
			}
		});
		StringBuilder sb = new StringBuilder(textoOriginal);
		sb.replace(processo.getInicio(), processo.getFim(), "<b 'alt'='"+processo.getMensagem()+"'>"+textoOriginal.substring(processo.getInicio(), processo.getFim())+"</b>");
		StringBuilder sbIes = new StringBuilder(textoOriginal);
		sbIes.replace(processoIes.getInicio(), processoIes.getFim(), "<b 'alt'='"+processoIes.getMensagem()+"'>"+textoOriginal.substring(processoIes.getInicio(), processoIes.getFim())+"</b>");
		
		Assert.assertEquals(novoPreenchimento.getConceitoNota(), sb.toString());
		Assert.assertEquals(novoPreenchimento.getPreenchimentoQuesitos().get(0).getApreciacao(), sb.toString());
		Assert.assertEquals(novoPreenchimento.getPreenchimentoQuesitos().get(1).getApreciacao(), sb.toString());
		Assert.assertEquals(novoPreenchimento.getReconsideracao().getJustificativa(), sbIes.toString());
	}
	
	@Test
	public void quandoRealizaAnaliseDasInconsistenciasDeUmaFicha_entaoRemoveFalsosPositivos() throws Exception {
		
		String textoOriginal = "Teste teste teste teste teste teste";
		
		FichaAvaliacaoPreenchida preenchimento = new FichaAvaliacaoPreenchida();
		
		// String
		preenchimento.setConceitoNota(textoOriginal);
		
		FichaPreenchidaQuesito quesito1 = new FichaPreenchidaQuesito();
		quesito1.setApreciacao(textoOriginal);
		FichaPreenchidaQuesito quesito2 = new FichaPreenchidaQuesito();
		quesito2.setApreciacao(textoOriginal);
		
		// List
		preenchimento.setPreenchimentoQuesitos(Arrays.asList(quesito1,quesito2));
		
		// Nested Object
		Reconsideracao recon = new Reconsideracao();
		recon.setJustificativa(textoOriginal);
		preenchimento.setReconsideracao(recon);
		
		FichaAvaliacaoPrograma ficha = new FichaAvaliacaoPrograma();
		ficha.setPrograma(new Programa(1));
		ficha.getPrograma().setNome("Teste");
		ficha.getPrograma().setIesPrincipal(new InstituicaoEnsino(1));
		ficha.getPrograma().getIesPrincipal().setNmPessoa("Teste1");
		ficha.setPreenchimentoFicha(preenchimento);

		TextoProcessado processo = new TextoProcessado();
		processo.setInicio(0);
		processo.setFim(5);
		processo.setMensagem("Teste");
		
		LinkedHashMap<String,Object> dados = new LinkedHashMap<String,Object>();
		dados.put("conceitoNota", Arrays.asList(processo));
		
		LinkedHashMap<String,Object> dadosQuesitos = new LinkedHashMap<String,Object>();
		LinkedHashMap<String,Object> dadosQuesito1 = new LinkedHashMap<String,Object>();
		LinkedHashMap<String,Object> dadosQuesito2 = new LinkedHashMap<String,Object>();
		dadosQuesito1.put("preenchimentoQuesitos.apreciacao", Arrays.asList(processo));
		dadosQuesito2.put("preenchimentoQuesitos.apreciacao", Arrays.asList(processo));
		dadosQuesitos.put("0",dadosQuesito1);
		dadosQuesitos.put("1",dadosQuesito2);
		dados.put("preenchimentoQuesitos", dadosQuesitos);
		
		TextoProcessado processoIes = new TextoProcessado();
		processoIes.setInicio(0);
		processoIes.setFim(5);
		processoIes.setMensagem("ies");
		dados.put("reconsideracao.justificativa", Arrays.asList(processoIes));

		GrupoTextoProcessado grupo = new GrupoTextoProcessado();
		grupo.setCount(4);
		grupo.setProcessado(dados);
		
		GrupoTextoProcessado novoGrupo = AnaliseFichaHelper.getInconscistenciaFicha(ficha, grupo.getProcessado());
		
		Assert.assertEquals(novoGrupo.getCount(), 3);
		Assert.assertEquals(((List) novoGrupo.getProcessado().get("reconsideracao.justificativa")).size(),0 );
		
	}
}
