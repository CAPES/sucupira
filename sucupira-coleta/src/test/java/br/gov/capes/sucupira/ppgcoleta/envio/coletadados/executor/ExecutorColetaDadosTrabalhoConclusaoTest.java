package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.junit.Before;
import org.junit.Test;

import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoVinculo;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.BancaExaminadora;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoOrientador;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBancaProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciadorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacaoTcc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTrabalhoProducao;

/**
 * Realiza os testes unitários sobre o executor de coleta de dados do Trabalho de Conclusão
 * @author Jusabe Samuel
 */
public class ExecutorColetaDadosTrabalhoConclusaoTest {

	private ExecutorColetaDadosTrabalhoConclusao executor;
	
	@Before
	public void init(){
		executor = new ExecutorColetaDadosTrabalhoConclusao();
	}
	
	@Test
	public void coletaTrabalhoConclusao_TrabalhoConclusao_CorrectMappingToAddProducao(){
		
		TrabalhoConclusao trabalho = buildTrabalhoConclusao();
		AddProducao addProducao = executor.coletaTrabalhoConclusao(trabalho);
		
		assertEquals(trabalho.getProducao().getInstituicaoEnsino().getId(), addProducao.getAddProgramaIes().getIdIes());
		assertEquals(trabalho.getId(), addProducao.getIdProducao());
		assertEquals(trabalho.getProducao().getNome(), addProducao.getNome());
		assertEquals(trabalho.getProducao().getDataProducao(), addProducao.getDataProducao());
		assertEquals(trabalho.getProducao().getTipo().getId(), addProducao.getIdTipoProducao());
		assertEquals(trabalho.getProducao().getTipo().getNome(), addProducao.getTipoProducao());
		assertEquals(trabalho.getProducao().getSubtipo().getId(), addProducao.getIdSubtipoProducao());
		assertEquals(trabalho.getProducao().getSubtipo().getNome(), addProducao.getSubtipoProducao());
		assertEquals(trabalho.getProducao().getDataProducao(), addProducao.getDataDefesa());
		assertEquals(trabalho.getTxResumo(), addProducao.getResumo());
		assertEquals(trabalho.getTxPalavraChave(), addProducao.getPalavrasCrave());
		assertEquals(trabalho.getTxAbstract(), addProducao.getTextoAbstract());
		assertEquals(trabalho.getTxKeyword(), addProducao.getKeywords());
		assertEquals(trabalho.getQtVolume(), addProducao.getVolume());
		assertEquals(trabalho.getQtPagina(), (Long)addProducao.getPaginas());
		assertEquals(trabalho.getIdioma().getId(), addProducao.getIdIdioma());
		assertEquals(trabalho.getIdioma().getNmIdioma(), addProducao.getIdioma());
		assertEquals(trabalho.getDsBibliotecaDepositaria(), addProducao.getBibliotecaDepositaria());
		assertEquals(trabalho.isMesmaArea(), addProducao.isTrabalhoMesmaArea());
		assertEquals(trabalho.isOrienPrincipalPartBanca(), addProducao.getOrienPrincipalPartBanca());
		assertEquals(trabalho.getIdArquivo(), addProducao.getIdArquivo());
		assertEquals(trabalho.isDivulgacaoAutorizada(), addProducao.isDivulgacaoAutorizada());
		
		assertEquals(trabalho.getProducao().getProjeto().getId(), addProducao.getIdProjetoPesquisa());
		assertEquals(trabalho.getProducao().getLinhaPesquisa().getId(), addProducao.getIdLinhaPesquisa());
		assertEquals(trabalho.getProducao().getAreaConcentracao().getId(), addProducao.getIdAreaConcentracao());
		
		assertEquals(trabalho.getAtividadeAtuacao().getTpVinculo(), (Long)addProducao.getIdTipoVinculo());
		assertEquals(trabalho.getAtividadeAtuacao().getDsTpVinculo(), addProducao.getTipoVinculo());
		assertEquals(trabalho.getAtividadeAtuacao().getTipoEntidadeAtuacao().getId(), addProducao.getIdTipoEntidade());
		assertEquals(trabalho.getAtividadeAtuacao().getTipoEntidadeAtuacao().getNmTipoEntidade(), addProducao.getTipoEntidade());
		assertEquals(trabalho.getAtividadeAtuacao().getId(), addProducao.getIdAtividadeAtuacao());
		assertEquals(trabalho.getAtividadeAtuacao().getTipoExpectativaAtuacao().getId(), addProducao.getIdExpectativaAtuacao());
		assertEquals(trabalho.getAtividadeAtuacao().getTipoExpectativaAtuacao().getNmExpectativaAtuacao(), addProducao.getExpectativaAtuacao());
	}
	
	@Test
	public void coletarProducoesAssociadas_ListaTrabalhoConclusaoProducao_CorrectMappingToAddTrabalhoProducao(){
		
		AddProducao addProducao = new AddProducao();
		addProducao.setIdProducao(4);
		List<TrabalhoConclusaoProducao> producoesAssociadas = buildProducoesAssociadas(addProducao.getIdProducao());
		
		List<AddTrabalhoProducao> listaAddTrabalhoProducao = executor.coletaProducoesAssociadas(producoesAssociadas, addProducao);
		
		for(int i=0; i<producoesAssociadas.size(); i++){
			
			TrabalhoConclusaoProducao tcp = producoesAssociadas.get(i);
			AddTrabalhoProducao add = listaAddTrabalhoProducao.get(i);
			
			assertSame(addProducao, add.getAddTrabalhoConclusao());
			assertEquals(tcp.getId(), add.getIdTrabalhoConclusaoProducao());
			assertEquals(tcp.getProducao().getId(), add.getIdProducaoIntelectual());
			assertEquals(tcp.getTrabalhoConclusao().getId(), add.getIdTrabalhoConclusao());
			
		}
	}
	
	private List<TrabalhoConclusaoProducao> buildProducoesAssociadas(long idTrabalhoConclusao) {
		List<TrabalhoConclusaoProducao> lista = new ArrayList<>();
		for(long idProducao : new long[]{1, 5}){
			TrabalhoConclusaoProducao tcp = new TrabalhoConclusaoProducao();
			tcp.setId(idProducao+1);
			tcp.setProducao(new Producao(idProducao));
			tcp.setTrabalhoConclusao(new TrabalhoConclusao(idTrabalhoConclusao));
			lista.add(tcp);
		}
		return lista;
	}

	@Test
	public void coletarAutor_DiscenteAddProducaoTese_CorrectMappingToAddAutorProducao(){
		
		AutorProducao autor = new AutorProducao();
		autor.setNumeroOrdem(1);
		
		List<Discente> discentes = buildListaDiscente(GrauAcademico.DOUTORADO);
		AddProducao addProducao = new AddProducao();
		addProducao.setIdSubtipoProducao(SubtipoProducao.TESE);
		
		AddAutorProducao addAutorProducao = executor.coletaAutor(discentes, autor, addProducao);
		
		assertSame(addProducao, addAutorProducao.getAddProducao());
		assertEquals(autor.getNumeroOrdem(), addAutorProducao.getNumeroOrdem());
		assertEquals(discentes.get(0).getId(), addAutorProducao.getIdDiscente());
		
	}
	
	@Test
	public void coletarAutor_DiscenteAddProducaoDissertacao_CorrectMappingToAddAutorProducao(){
		
		AutorProducao autor = new AutorProducao();
		autor.setNumeroOrdem(1);
		
		List<Discente> discentes = buildListaDiscente(GrauAcademico.MESTRADO_ACADEMICO);
		AddProducao addProducao = new AddProducao();
		addProducao.setIdSubtipoProducao(SubtipoProducao.DISSERTACAO);
		
		AddAutorProducao addAutorProducao = executor.coletaAutor(discentes, autor, addProducao);
		
		assertSame(addProducao, addAutorProducao.getAddProducao());
		assertEquals(autor.getNumeroOrdem(), addAutorProducao.getNumeroOrdem());
		assertEquals(discentes.get(0).getId(), addAutorProducao.getIdDiscente());
		
	}
	
	@Test
	public void coletarBancaExaminador_BancaExaminadora_CorrectMappingToAddBancaExaminadora(){
		
		AddProducao addProducao = new AddProducao();
		
		Map<RelacionamentoPessoa, Docente> mapaDocente = ExecutorColetaDadosTestUtil.buildMapaDocente();
		Map<RelacionamentoPessoa, ParticipanteProgramaIes> mapaParticipante = ExecutorColetaDadosTestUtil.buildMapaParticipante();
		Map<Pessoa, List<Discente>> mapaPessoaDiscente = ExecutorColetaDadosTestUtil.buildMapaDiscente();
		Map<RelacionamentoPessoa, PosDoc> mapaPosDoc = ExecutorColetaDadosTestUtil.buildMapaPosDoc();
		
		LinkedHashSet<BancaExaminadora> membrosBanca = buildBancaExaminadora(mapaDocente, mapaParticipante, mapaPessoaDiscente);
		Iterator<BancaExaminadora> iteratorMembrosBanca = membrosBanca.iterator();
		
		List<AddBancaProducao> listaAddBanca = executor.coletaBancaExaminadora(membrosBanca, mapaDocente, mapaPessoaDiscente, mapaParticipante, mapaPosDoc,null, addProducao);
		
		for(int i=0; i<membrosBanca.size(); i++){
			
			BancaExaminadora membro = iteratorMembrosBanca.next();
			AddBancaProducao addMembro = listaAddBanca.get(i);
			
			assertSame(addProducao, addMembro.getAddProducao());
			assertEquals(membro.getTrabalhoConclusao().getId(), addMembro.getIdProducao());
			
			if(membro.getRelacionamentoPessoa().isDocente()){
				
				assertEquals(mapaDocente.get(membro.getRelacionamentoPessoa()).getId(), addMembro.getIdDocente());
				assertEquals(0, addMembro.getIdDiscente());
				assertEquals(0, addMembro.getIdParticipante());
				assertEquals(0, addMembro.getIdPosDoc());
				
			}else if(membro.getRelacionamentoPessoa().isParticipanteExterno()){
				
				assertEquals(mapaParticipante.get(membro.getRelacionamentoPessoa()).getId(), addMembro.getIdParticipante());
				assertEquals(0, addMembro.getIdDiscente());
				assertEquals(0, addMembro.getIdDocente());
				assertEquals(0, addMembro.getIdPosDoc());
				
			}else if (membro.getRelacionamentoPessoa().isDiscente()) {

				assertEquals(mapaPessoaDiscente.get(membro.getPessoa()).get(0).getId(), addMembro.getIdDiscente());
				assertEquals(0, addMembro.getIdDocente());
				assertEquals(0, addMembro.getIdParticipante());
				assertEquals(0, addMembro.getIdPosDoc());

			} else if (membro.getRelacionamentoPessoa().isPosDoc()) {
				assertEquals(mapaPosDoc.get(membro.getPessoa()).getId(), addMembro.getIdPosDoc());
				assertEquals(0, addMembro.getIdDiscente());
				assertEquals(0, addMembro.getIdDocente());
				assertEquals(0, addMembro.getIdParticipante());

			} else if (membro.getRelacionamentoPessoa().isEgresso()) {
            } else {
				throw new AssertionError("Não achou discente, docente, participante ou pós-doc");
			}
			
		}
	}
	
	@Test
	public void coletaFinanciadores_ListaTrabalhoConclusaoFinanciador_CorrectMappingToAddFinanciadorProducao(){
		
		List<TrabalhoConclusaoFinanciador> financiadores = buildFinanciadoresProducao();
		AddProducao addProducao = new AddProducao();
		
		List<AddFinanciadorProducao> listaAddFinanciadorProducao = executor.coletaFinanciadores(financiadores, addProducao);
		
		for(int i=0; i<financiadores.size(); i++){

			TrabalhoConclusaoFinanciador f = financiadores.get(i);
			AddFinanciadorProducao addFinanciadorProducao =  listaAddFinanciadorProducao.get(i);
			
			assertSame(addProducao, addFinanciadorProducao.getAddProducao());
			assertEquals(f.getQtMeses(), addFinanciadorProducao.getQtdMeses());
			assertEquals(f.getTrabalhoConclusao().getId(), addFinanciadorProducao.getIdProducao());
			assertEquals(f.getProgramaFinanciador().getId(), addFinanciadorProducao.getIdProgramaFinanciador());
			
		}
	}
	
	@Test
	public void coletaOrientadorTcc_TrabalhoConclusaoOrientador_CorrectMappingToAddOrientacaoTcc(){
		
		TrabalhoConclusaoOrientador orientador = buildTrabalhoConclusaoOrientador();
		AddProducao addProducao = new AddProducao();
		
		AddOrientacaoTcc addOrientadorTcc = executor.coletaOrientadorTcc(orientador, addProducao);
		
		assertSame(addProducao, addOrientadorTcc.getAddProducao());
		assertEquals(orientador.getOrientacao().getId(), addOrientadorTcc.getAddOrientacao().getIdOrientacao());
		assertTrue(addOrientadorTcc.isPrincipal());
		
	}
	
	/**
	 * Cria uma lista de {@link BancaExaminadora} com dados aleatórios
	 * @param mapaDocente
	 * @param mapaParticipante
	 * @param mapaDiscente
	 * @return
	 */
	private LinkedHashSet<BancaExaminadora> buildBancaExaminadora(	Map<RelacionamentoPessoa, Docente> mapaDocente,
																	Map<RelacionamentoPessoa, ParticipanteProgramaIes> mapaParticipante,
																	Map<Pessoa, List<Discente>> mapaDiscente) {
		LinkedHashSet<BancaExaminadora> banca = new LinkedHashSet<>();
		
		for(Entry<RelacionamentoPessoa, Docente> entry : mapaDocente.entrySet()){
			BancaExaminadora membro = new BancaExaminadora();
			membro.setTrabalhoConclusao(new TrabalhoConclusao(1));
			membro.setRelacionamento(entry.getKey());
			membro.setDocente(entry.getValue());
			banca.add(membro);
		}
		
		for(Entry<RelacionamentoPessoa, ParticipanteProgramaIes> entry : mapaParticipante.entrySet()){
			BancaExaminadora membro = new BancaExaminadora();
			membro.setTrabalhoConclusao(new TrabalhoConclusao(1));
			membro.setRelacionamento(entry.getKey());
			membro.setPartExterno(entry.getValue());
			banca.add(membro);
		}
		
		for(Entry<Pessoa, List<Discente>> entry : mapaDiscente.entrySet()){
			BancaExaminadora membro = new BancaExaminadora();
			membro.setTrabalhoConclusao(new TrabalhoConclusao(1));
			membro.setRelacionamento(new RelacionamentoPessoa(1));
			membro.getRelacionamentoPessoa().setTipoRelacionamento(new TipoRelacionamentoPessoa(TipoRelacionamentoPessoa.TIPO_DISCENCIA));
			membro.getRelacionamentoPessoa().setSubPapel(new PapelPessoa(1));
			membro.getRelacionamentoPessoa().getSubPapel().setPessoa(entry.getKey());
			membro.setDiscente(entry.getValue().get(0));
			banca.add(membro);
		}
		
		return banca;
	}
	
	/**
	 * Cria uma lista de {@link TrabalhoConclusaoFinanciador} com dados aleatórios
	 * @return
	 */
	private List<TrabalhoConclusaoFinanciador> buildFinanciadoresProducao() {
		List<TrabalhoConclusaoFinanciador> lista = new ArrayList<>();
		for(long idTrabalhoFinanciador : new long[]{1, 5}){
			
			TrabalhoConclusaoFinanciador tf = new TrabalhoConclusaoFinanciador();
			tf.setId(idTrabalhoFinanciador);
			tf.setQtMeses(idTrabalhoFinanciador+3);
			tf.setTrabalhoConclusao(new TrabalhoConclusao(9));
			tf.setProgramaFinanciador(new ProgramaFinanciador());
			tf.getProgramaFinanciador().setId(idTrabalhoFinanciador+4);
			
			lista.add(tf);
		}
		return lista;
	}

	/**
	 * Cria um {@link TrabalhoConclusaoOrientador} com dados aleatórios
	 * @return
	 */
	private TrabalhoConclusaoOrientador buildTrabalhoConclusaoOrientador() {
		TrabalhoConclusaoOrientador tco = new TrabalhoConclusaoOrientador();
		tco.setOrientacao(new Orientacao(43));
		return tco;
	}
	
	/**
	 * Cria uma lista de {@link Discente} com dados aleatórios
	 * @param idGrauAcademico
	 * @return
	 */
	private List<Discente> buildListaDiscente(long idGrauAcademico) {
		List<Discente> lista = new ArrayList<>();
		Discente discente = new Discente(idGrauAcademico+1);
		discente.setGrauAcademico(new GrauAcademico(idGrauAcademico));
		lista.add(discente);
		return lista;
	}
	
	/**
	 * Cria um {@link TrabalhoConclusao} com dados aleatórios
	 * @return
	 */
	private TrabalhoConclusao buildTrabalhoConclusao() {
		TrabalhoConclusao trabalho = new TrabalhoConclusao();
		trabalho.init();
		
		trabalho.setId(4);
		trabalho.getProducao().setNome("nome trabalho");
		trabalho.getProducao().setDataProducao(new Date());
		trabalho.getProducao().getTipo().setId(34);
		trabalho.getProducao().getTipo().setNome("nome tipo");
		trabalho.getProducao().getSubtipo().setId(45);
		trabalho.getProducao().getSubtipo().setNome("nome subtipo");
		trabalho.setTxResumo("resumo tx");
		trabalho.setTxPalavraChave("tx palavra chave");
		trabalho.setTxAbstract("tx abstract");
		trabalho.setTxKeyword("tx keyword");
		trabalho.setQtVolume("5");
		trabalho.setQtPagina(45L);
		trabalho.setIdArquivo(6521L);
		trabalho.setDivulgacaoAutorizada(true);
		
		trabalho.getIdioma().setId(34);
		trabalho.getIdioma().setNmIdioma("nsa");
		
		trabalho.setDsBibliotecaDepositaria("biblioteca");
		trabalho.setMesmaArea(true);
		trabalho.setOrienPrincipalPartBanca(true);
		
		trabalho.getProducao().getProjeto().setId(32);
		
		trabalho.getProducao().setInstituicaoEnsino(new InstituicaoEnsino(3345));
		
		trabalho.getAtividadeAtuacao().setTpVinculo(new Long(""+TipoVinculo.SERVIDOR_CLT.getId()));
		trabalho.getAtividadeAtuacao().getTipoEntidadeAtuacao().setId(344);
		trabalho.getAtividadeAtuacao().getTipoEntidadeAtuacao().setNmTipoEntidade("nome entidade");
		trabalho.getAtividadeAtuacao().setId(31);
		trabalho.getAtividadeAtuacao().getTipoExpectativaAtuacao().setId(55);
		trabalho.getAtividadeAtuacao().getTipoExpectativaAtuacao().setNmExpectativaAtuacao("nome expectativa");
		
		return trabalho;
	}
	
}
