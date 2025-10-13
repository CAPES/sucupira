package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.saclegado.dominio.SicaBolsa;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTipoParticipacao;

/**
 * Responsável por realizar os testes do executor de coleta de dados Participante Externo 
 * @author Jusabe Samuel
 */
public class ExecutorColetaDadosParticipanteExternoTest {

	private ExecutorColetaDadosParticipanteExterno executor;
	
	@Before
	public void init(){
		executor = new ExecutorColetaDadosParticipanteExterno();
	}
	
	@Test
	public void coletarParticipanteExterno_ParicipanteExterno_CorrectMappingToAddParticipanteExterno(){

		NomeAbnt nomeAbnt = ExecutorColetaDadosTestUtil.buildNomeAbnt();
		SicaBolsa sicaBolsa = ExecutorColetaDadosTestUtil.buildSicaBolsa();
		IdentificadorRegistrado ident = ExecutorColetaDadosTestUtil.buildIdentificadorRegistrado();
		ParticipanteProgramaIes p = buildParticipanteExterno();
		String email = "email@email.com";
		
		AddParticipanteExterno addParticipante = executor.coletarParticipanteExterno(p, email, ident, sicaBolsa, nomeAbnt);
		
		assertEquals(p.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId(), addParticipante.getAddProgramaIes().getIdIes());
		
		PessoaFisica pessoa = p.getRelacionamentoPessoa().getPessoaFisica();
		assertEquals(pessoa.getId(), addParticipante.getIdPessoa());
		assertEquals((Long)p.getId(), addParticipante.getIdParticipanteProgramaIes());
		assertEquals(pessoa.getNmPessoa(), addParticipante.getNome());
		assertEquals(pessoa.getTpGenero(), addParticipante.getSexo());
		assertEquals(pessoa.getDtNascimento(), addParticipante.getDataNascimento());
		assertEquals(pessoa.getPais().getId(), addParticipante.getIdNacionalidade());
		assertEquals(pessoa.getPais().getNmPais(), addParticipante.getNacionalidade());
		assertEquals(email, addParticipante.getEmail());
		
		assertEquals(ident.getTipoIdentificadorRegistrado().getId(), addParticipante.getIdTipoDocumento());
		assertEquals(ident.getTipoIdentificadorRegistrado().getDsTipoIdentificador(), addParticipante.getTipoDocumento());
		assertEquals(ident.getNumeroIdentificadorRegistrado(), addParticipante.getNumeroDocumento());
		
		assertEquals(ident.getPaisExpedidor().getId(), addParticipante.getIdPaisDocumento());
		assertEquals(ident.getPaisExpedidor().getNmPais(), addParticipante.getPaisDocumento());
		
		assertEquals(nomeAbnt.getNmAbreviadoAbnt(), addParticipante.getAbreviatura());
		
		assertEquals(sicaBolsa.getCategoria(), addParticipante.getCategoriaBolsaProdutividade());
		
	}
	
	@Test
	public void coletarTituloPessoaFisica_TituloPessoaFisica_CorrectMappingIntoAddParticipanteExterno(){
		
		TituloPessoaFisica titulo = ExecutorColetaDadosTestUtil.buildTituloPessoaFisica();
		AddParticipanteExterno addParticipante = new AddParticipanteExterno();
		
		executor.coletarTituloPessoaFisica(titulo, addParticipante);
		
		assertEquals((Long)titulo.getGrauAcademico().getId(), addParticipante.getIdGrauAcademico());
		assertEquals(titulo.getGrauAcademico().getNome(), addParticipante.getNmGrauAcademico());
		assertEquals(titulo.getDataInicioTitulo(), addParticipante.getDataInicioTitulacao());
		assertEquals(titulo.getDataFimTitulo(), addParticipante.getDataFimTitulacao());
		
		assertEquals(titulo.getAreaConhecimento().getId(), addParticipante.getIdAreaFormacao());
		assertEquals(titulo.getAreaConhecimento().getCodigo(), addParticipante.getCodigoAreaFormacao());
		assertEquals(titulo.getAreaConhecimento().getNome(), addParticipante.getNomeAreaFormacao());
		
		assertEquals(titulo.getInstituicaoEnsino().getId(), addParticipante.getIdIesTitulacao());
		assertEquals(titulo.getInstituicaoEnsino().getSgInstituicaoEnsino(), addParticipante.getSiglaIesTitulacao());
		assertEquals(titulo.getInstituicaoEnsino().getNmPessoa(), addParticipante.getNomeIesTitulacao());
		assertEquals(titulo.getInstituicaoEnsino().getPais().getId(), addParticipante.getIdPaisIesTitulacao());
		assertEquals(titulo.getInstituicaoEnsino().getPais().getNmPais(), addParticipante.getPaisIesTitulacao());
		
	}
	
	@Test
	public void coletarIesOrigem_IesOrigem_CorrectMappingIntoAddParticipanteExterno(){
		
		AddParticipanteExterno addParticipante = new AddParticipanteExterno();
		InstituicaoEnsino iesOrigem = ExecutorColetaDadosTestUtil.buildInstituicaoEnsino();
		
		executor.coletarIesOrigem(iesOrigem, addParticipante);
		
		assertEquals(iesOrigem.getId(), addParticipante.getIdIesOrigem());
		assertEquals(iesOrigem.getSgInstituicaoEnsino(), addParticipante.getSiglaIesOrigem());
		assertEquals(iesOrigem.getNmPessoa(), addParticipante.getNomeIesOrigem());
		assertEquals(iesOrigem.getPais().getId(), addParticipante.getIdPaisIesOrigem());
		assertEquals(iesOrigem.getPais().getNmPais(), addParticipante.getPaisIesOrigem());
	}

	@Test
	public void coletarTipoParticipacao_ListaTipoParticipacao_CorrectMappingToAddTipoParticipacao(){
		
		AddParticipanteExterno addParticipante = new AddParticipanteExterno();
		List<TipoParticipacaoParticipanteExterno> tipos = buildTiposParticipacao();
		
		List<AddTipoParticipacao> listaAddTipoParticipacao = executor.coletarTipoParticipacao(tipos, addParticipante);
		
		for(int i=0; i<tipos.size(); i++){
			
			AddTipoParticipacao addTipo = listaAddTipoParticipacao.get(i);
			TipoParticipacaoParticipanteExterno tipo = tipos.get(i);
			
			Assert.assertSame(addParticipante, addTipo.getAddParticipante());
			assertEquals(tipo.getId(), addTipo.getIdTipoPartParticipante());
			assertEquals(tipo.getDataInicio(), addTipo.getDataInicio());
			assertEquals(tipo.getDataFim(), addTipo.getDataFim());
			assertEquals(tipo.getTipoParticipacao().getId(), addTipo.getIdTipoParticipacao());
			assertEquals(tipo.getTipoParticipacao().getNome(), addTipo.getTipoParticipacao());
			
			listaAddTipoParticipacao.add(addTipo);
		}
	}
	
	/**
	 * Cria uma lista de {@link TipoParticipacaoParticipanteExterno} com dados aleatórios
	 * @return
	 */
	private List<TipoParticipacaoParticipanteExterno> buildTiposParticipacao() {
		List<TipoParticipacaoParticipanteExterno> lista = new ArrayList<>();
		for(long idTipo : new long[]{TipoParticipacao.EXAMINADOR_EXTERNO, TipoParticipacao.COAUTOR}){
			TipoParticipacaoParticipanteExterno tipo = new TipoParticipacaoParticipanteExterno();
			tipo.setId(idTipo+99);
			tipo.setDataInicio(new Date());
			tipo.setDataFim(new Date());
			tipo.setTipoParticipacao(new TipoParticipacao(idTipo));
			tipo.getTipoParticipacao().setNome("nome "+idTipo);
		}
		return lista;
	}

	/**
	 * Cria um {@link ParticipanteProgramaIes} com dados aleatórios
	 * @return
	 */
	private ParticipanteProgramaIes buildParticipanteExterno() {
		ParticipanteProgramaIes participante = new ParticipanteProgramaIes();
		participante.inicializaObjs();
		participante.setId(44);
		participante .setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
		participante.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(43));
		participante.getRelacionamentoPessoa().getSubPapel().setPessoa(ExecutorColetaDadosTestUtil.buildPessoaFisica());
		return participante;
	}
	
}
