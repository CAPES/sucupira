package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.junit.Before;
import org.junit.Test;

import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.FinanciadorProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.NaturezaFinanciamento;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoLinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciadorProjeto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMembroProjeto;

/**
 * Realiza os testes unitários do executor de coleta de dados {@link ProjetoPesquisa}
 * @author Jusabe Samuel
 */
public class ExecutorColetaDadosProjetoPesquisaTest {

	private ExecutorColetaDadosProjetoPesquisa executor;
	
	@Before
	public void init(){
		executor = new ExecutorColetaDadosProjetoPesquisa();
	}
	
	@Test
	public void coletaProjetoPesquisa_ProjetoPesquisa_CorrectMappingToAddContexto(){
		
		ProjetoPesquisa projeto = buildProjetoPesquisa();
		ProjetoLinhaPesquisa plp = buildProjetoLinhaPesquisa();
		
		AddContexto addContexto = executor.coletaProjetoPesquisa(projeto, plp);
		
		AreaConcentracaoPrograma areaConcentracao = plp.getLinhaPesquisa().getAreaConcentracaoPrograma();
		assertEquals((Long)areaConcentracao.getId(), addContexto.getIdAreaConcentracao());
		assertEquals(areaConcentracao.getNome().trim(), addContexto.getNomeAreaConcentracao());
		assertEquals(areaConcentracao.getDataInclusao(), addContexto.getDataInicioArea());
		assertEquals(areaConcentracao.getDataExclusao(), addContexto.getDataFimArea());
		
		LinhaPesquisa linhaPesquisa = plp.getLinhaPesquisa();
		assertEquals((Long)linhaPesquisa.getId(), addContexto.getIdLinhaPesquisa());
		assertEquals(linhaPesquisa.getNome().trim(), addContexto.getNomeLinhaPesquisa());
		assertEquals(linhaPesquisa.getDescricao().trim(), addContexto.getDescricaoLinhaPesquisa());
		assertEquals(linhaPesquisa.getDhInicio(), addContexto.getDataInicioLinha());
		assertEquals(linhaPesquisa.getDhFim(), addContexto.getDataFimLinha());
		
		assertEquals((Long)projeto.getId(), addContexto.getIdProjeto());
		assertEquals(projeto.getNome().trim(), addContexto.getNomeProjeto());
		assertEquals(projeto.getDescricao().trim(), addContexto.getDescricaoProjeto());
		assertEquals(projeto.getQtdAlunosEspecializacao(), addContexto.getQtdAlunosEspecializacao());
		assertEquals((Long)projeto.getNatureza().getId(), addContexto.getIdNaturezaPesquisa());
		assertEquals(projeto.getNatureza().getNome(), addContexto.getNomeNaturezaProjeto());
		assertEquals(projeto.getDataInicio(), addContexto.getDataInicio());
		assertEquals(projeto.getSituacao().isInativo() ? projeto.getSituacaoAtual().getDataSituacao() : null, addContexto.getDataFim());
		assertEquals(projeto.getSituacaoAtual().getDataSituacao(), addContexto.getDataSituacaoAtual());
		assertEquals(projeto.getSituacao().getId(), addContexto.getIdTipoSituacaoAtual());
		assertEquals(projeto.getSituacao().getNome(), addContexto.getNomeTipoSituacaoAtual());
	}
	
	@Test
	public void coletaMembroProjeto_MembroProjeto_CorrectMappingToAddMembroProjeto(){
		
		Map<RelacionamentoPessoa, Docente> mapaDocente = ExecutorColetaDadosTestUtil.buildMapaDocente();
		Map<Pessoa, List<Discente>> mapaDiscente = ExecutorColetaDadosTestUtil.buildMapaDiscente();
		Map<RelacionamentoPessoa, ParticipanteProgramaIes> mapaParticipante = ExecutorColetaDadosTestUtil.buildMapaParticipante();
		Map<RelacionamentoPessoa, PosDoc> mapaPosDoc = ExecutorColetaDadosTestUtil.buildMapaPosDoc();
		List<MembroProjeto> membros = buildMembrosProjeto(mapaDocente, mapaDiscente, mapaParticipante, mapaPosDoc);
		
		AddContexto addContexto = new AddContexto();
		
		List<AddMembroProjeto> listaAddMembro = executor.coletaMembroProjeto(mapaDocente, mapaParticipante, mapaDiscente, mapaPosDoc,null, membros, addContexto);
		
		for(int i=0; i<membros.size(); i++){
			
			AddMembroProjeto addMembro = listaAddMembro.get(i);
			MembroProjeto membro = membros.get(i);
			
			assertEquals(membro.getId(), addMembro.getIdMembroProjeto());
			assertEquals(membro.isResponsavelProjeto(), addMembro.isResponsavelProjeto());
			assertEquals(membro.getDataInicio(), addMembro.getDataInicio());
			assertEquals(membro.getDataFim(), addMembro.getDataFim());
			assertSame(addContexto, addMembro.getAddContexto());
			
			if(membro.getRelacionamento().isDocente()){
				
				Docente docente = mapaDocente.get(membro.getRelacionamento());
				assertEquals(docente.getId(), addMembro.getIdDocente());
				assertEquals(0, addMembro.getIdDiscente());
				assertEquals(0, addMembro.getIdParticipante());
				assertEquals(0, addMembro.getIdPosDoc());
			
			}else if(membro.getRelacionamento().isDiscente()){

				Discente discente = mapaDiscente.get(membro.getPessoa()).get(0);
				assertEquals(discente.getId(), addMembro.getIdDiscente());
				assertEquals(0, addMembro.getIdDocente());
				assertEquals(0, addMembro.getIdParticipante());
				assertEquals(0, addMembro.getIdPosDoc());
			
			}else if(membro.getRelacionamento().isParticipanteExterno()) {

				ParticipanteProgramaIes participante = mapaParticipante.get(membro.getRelacionamento());
				assertEquals(participante.getId(), addMembro.getIdParticipante());
				assertEquals(0, addMembro.getIdDiscente());
				assertEquals(0, addMembro.getIdDocente());
				assertEquals(0, addMembro.getIdPosDoc());

			} else if (membro.getRelacionamento().isPosDoc()) {
				PosDoc posDoc = mapaPosDoc.get(membro.getRelacionamento());
				assertEquals(posDoc.getId(), addMembro.getIdPosDoc());
				assertEquals(0, addMembro.getIdDiscente());
				assertEquals(0, addMembro.getIdDocente());
				assertEquals(0, addMembro.getIdParticipante());
			} else if (membro.getRelacionamento().isEgresso()) {
            } else {
				throw new AssertionError("Não achou discente, docente, participante ou pós-doc");
			}
		}
		
	}
	
	@Test
	public void coletaFinanciador_FinanciadorProjeto_CorrectMappingToAddFinanciadorProjeto(){
		
		FinanciadorProjeto financiadorProjeto = buildFinanciadorProjeto();
		AddContexto addContexto = new AddContexto();
		
		AddFinanciadorProjeto addFinanciadorProjeto = executor.coletaFinanciador(addContexto, financiadorProjeto);
		
		assertSame(addContexto, addFinanciadorProjeto.getAddContexto());
		assertEquals(financiadorProjeto.getId(), addFinanciadorProjeto.getIdFinanciadorProjeto());
		assertEquals(financiadorProjeto.getProgramaFinanciador().getId(), addFinanciadorProjeto.getIdProgramaFinanciador());
		assertEquals(financiadorProjeto.getNatureza().getId(), addFinanciadorProjeto.getIdNaturezaFinanciamento());
		assertEquals(financiadorProjeto.getNatureza().getDenominacao(), addFinanciadorProjeto.getNomeNaturezaFinanciamento());
		assertEquals(financiadorProjeto.getDataInicio(), addFinanciadorProjeto.getDataInicio());
		assertEquals(financiadorProjeto.getDataFim(), addFinanciadorProjeto.getDataFim());
		
	}

	/**
	 * Cria um {@link FinanciadorProjeto} com dados aleatórios
	 * @return
	 */
	private FinanciadorProjeto buildFinanciadorProjeto() {
		FinanciadorProjeto fp = new FinanciadorProjeto();

		fp.setId(549);
		fp.setDataInicio(new Date());
		fp.setDataFim(new Date());
		
		fp.setProgramaFinanciador(new ProgramaFinanciador());
		fp.getProgramaFinanciador().setId(445);
		
		fp.setNatureza(new NaturezaFinanciamento());
		fp.getNatureza().setId(33);
		fp.getNatureza().setDenominacao(" Nome dnatureza ");
		
		return fp;
	}

	/**
	 * Cria a lista de {@link MembroProjeto} com dados aleatórios
	 * @param mapaDocente
	 * @param mapaDiscente
	 * @param mapaParticipante
	 * @return
	 */
	private List<MembroProjeto> buildMembrosProjeto(Map<RelacionamentoPessoa, Docente> mapaDocente,
													Map<Pessoa, List<Discente>> mapaDiscente,
													Map<RelacionamentoPessoa, ParticipanteProgramaIes> mapaParticipante,
													Map<RelacionamentoPessoa, PosDoc> mapaPosDoc) {
		
		List<MembroProjeto> membros = new ArrayList<>();
		
		for(Entry<RelacionamentoPessoa, Docente> entry : mapaDocente.entrySet()){
			MembroProjeto membro = new MembroProjeto();
			membro.setDataInicio(CalendarUtil.criarData(1, 1, 2015));
			membro.setDataFim(CalendarUtil.criarData(2, 1, 2015));
			membro.setRelacionamento(entry.getKey());
			membro.setDocente(entry.getValue());
			membros.add(membro);
		}
		
		for(Entry<RelacionamentoPessoa, ParticipanteProgramaIes> entry : mapaParticipante.entrySet()){
			MembroProjeto membro = new MembroProjeto();
			membro.setDataInicio(CalendarUtil.criarData(1, 2, 2015));
			membro.setDataFim(CalendarUtil.criarData(2, 2, 2015));
			membro.setRelacionamento(entry.getKey());
			membro.setPartExterno(entry.getValue());
			membros.add(membro);
		}

		for(Entry<Pessoa, List<Discente>> entry : mapaDiscente.entrySet()){
			MembroProjeto membro = new MembroProjeto();
			membro.setDataInicio(CalendarUtil.criarData(1, 3, 2015));
			membro.setDataFim(CalendarUtil.criarData(2, 4, 2015));
			membro.setRelacionamento(new RelacionamentoPessoa(1));
			membro.getRelacionamento().setTipoRelacionamento(new TipoRelacionamentoPessoa(TipoRelacionamentoPessoa.TIPO_DISCENCIA));
			membro.getRelacionamento().setSubPapel(new PapelPessoa(1));
			membro.getRelacionamento().getSubPapel().setPessoa(entry.getKey());
			membro.setDiscente(entry.getValue().get(0));
			membros.add(membro);
		}

		for (Entry<RelacionamentoPessoa, PosDoc> entry : mapaPosDoc.entrySet()) {
			MembroProjeto membro = new MembroProjeto();
			membro.setDataInicio(CalendarUtil.criarData(1, 4, 2015));
			membro.setDataFim(CalendarUtil.criarData(2, 5, 2015));
			membro.setRelacionamento(entry.getKey());
			membro.setPosDoc(entry.getValue());
			membros.add(membro);
		}
		
		return membros;
	}

	/**
	 * Cria um {@link ProjetoPesquisa} com dados aleatórios
	 * @return
	 */
	private ProjetoPesquisa buildProjetoPesquisa() {
		ProjetoPesquisa projeto = new ProjetoPesquisa();
		
		projeto.setId(1);
		projeto.setNome(" nome projeto ");
		projeto.setDescricao(" descriçao ");
		projeto.setQtdAlunosEspecializacao(5);
		projeto.setDataInicio(new Date());
		projeto.setDataFim(null);

		projeto.getNatureza().setId(93);
		projeto.getNatureza().setNome(" nome natureza ");
		
		projeto.getSituacaoAtual().setDataSituacao(new Date());
		projeto.getSituacao().setId(21);
		projeto.getSituacao().setNome(" Nome situacao ");
		
		return projeto;
	}
	
	/**
	 * Cria uma {@link ProjetoLinhaPesquisa} com dados aleatórios
	 * @return
	 */
	private ProjetoLinhaPesquisa buildProjetoLinhaPesquisa() {
		ProjetoLinhaPesquisa plp = new ProjetoLinhaPesquisa();
		plp.setLinhaPesquisa(builLinhaPesquisa());
		return plp;
	}

	/**
	 * Cria uma {@link LinhaPesquisa} com dados aleatórios
	 * @return
	 */
	private LinhaPesquisa builLinhaPesquisa() {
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
