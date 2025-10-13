package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.ProgramaCapes;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoAgenciaFomento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciador;

/**
 * Responsável por realizar os testes unitários do executor de coleta de dados da entidade Financiador
 * @author Jusabe Samuel
 */
public class ExecutorColetaDadosFinanciadorTest {

	@Test
	public void coletarFinanciador_ProgramaFinanciador_CorrectMappingToAddFinanciador(){
		
		ProgramaFinanciador programaFinanciador = buildProgramaFinanciador();
		IdentificadorRegistrado ident = ExecutorColetaDadosTestUtil.buildIdentificadorRegistrado();
		
		ExecutorColetaDadosFinanciador executor = new ExecutorColetaDadosFinanciador();
		AddFinanciador addFinanciador = executor.coletarFinanciador(programaFinanciador, ident);
		
		assertEquals(programaFinanciador.getId(), addFinanciador.getIdProgramaFinanciador());
		assertEquals(programaFinanciador.getFinanciador().getId(), addFinanciador.getIdFinanciador());
		assertEquals(programaFinanciador.getFinanciador().getTipoAgenciaFomento().getId(), addFinanciador.getIdTipoAgencia());
		assertEquals(programaFinanciador.getFinanciador().getTipoAgenciaFomento().getNomeTipoAgenciaFomento(), addFinanciador.getTipoAgencia());
		assertEquals(programaFinanciador.getFinanciador().getDescricaoSituacao(), addFinanciador.getSituacao());
		
		assertEquals(ident.getTipoIdentificadorRegistrado().getId(), addFinanciador.getIdTipoDocumento());
		assertEquals(ident.getTipoIdentificadorRegistrado().getDsTipoIdentificador(), addFinanciador.getTipoDocumento());
		assertEquals(ident.getNumeroIdentificadorRegistrado(), addFinanciador.getNumeroDocumento());
		
		assertEquals(ident.getPaisExpedidor().getId(), addFinanciador.getIdPaisDocumento());
		assertEquals(ident.getPaisExpedidor().getNmPais(), addFinanciador.getPaisDocumento());
	}
	
	@Test
	public void coletarPessoaFinanciador_PessoaFisicaAndAddFinanciador_CorrectMappingIntoAddFinanciador(){
		
		String email = "email@email.com";
		AddFinanciador addFinanciador = new AddFinanciador();
		PessoaFisica pessoaFisica = ExecutorColetaDadosTestUtil.buildPessoaFisica();
		
		ExecutorColetaDadosFinanciador executor = new ExecutorColetaDadosFinanciador();
		executor.coletarPessoaFinanciador(email, null, pessoaFisica, null, addFinanciador);
		
		assertEquals(pessoaFisica.getNmPessoa(), addFinanciador.getNome());
		assertEquals(pessoaFisica.getTpGenero(), addFinanciador.getSexo());
		assertEquals(pessoaFisica.getDtNascimento(), addFinanciador.getDataNascimento());
		assertEquals(email, addFinanciador.getEmail());
		assertEquals(pessoaFisica.getPais().getId(), addFinanciador.getIdPaisFinanciador());
		assertEquals(pessoaFisica.getPais().getNmPais(), addFinanciador.getPaisFinanciador());
		
		assertNull(addFinanciador.getStatusJuridico());
		assertEquals(0, addFinanciador.getIdClasseCnae());
		assertNull(addFinanciador.getClasseCnae());
		assertEquals(0, addFinanciador.getIdSubClasseCnae());
		assertNull(addFinanciador.getSubClasseCnae());
		assertEquals(0, addFinanciador.getIdTipoNaturezaJuridica());
		assertNull(addFinanciador.getTipoNaturezaJuridica());
		assertEquals(0, addFinanciador.getIdNaturezaJuridica());
		assertNull(addFinanciador.getNaturezaJuridica());
		assertNull(addFinanciador.getNomeFantasia());
		assertNull(addFinanciador.getSite());
		
	}
	
	@Test
	public void coletarPessoaFinanciador_PessoaJuridicaAndAddFinanciador_CorrectMappingIntoAddFinanciador(){
		
		String url = "www.qualquer.com.br";
		AddFinanciador addFinanciador = new AddFinanciador();
		PessoaJuridica pessoaJuridica = ExecutorColetaDadosTestUtil.buildPessoaJuridica();
		
		ExecutorColetaDadosFinanciador executor = new ExecutorColetaDadosFinanciador();
		executor.coletarPessoaFinanciador(null, url, null, pessoaJuridica, addFinanciador);
		
		assertEquals(pessoaJuridica.getNmPessoa(), addFinanciador.getNome());
		assertEquals(pessoaJuridica.getPais().getId(), addFinanciador.getIdPaisFinanciador());
		assertEquals(pessoaJuridica.getPais().getNmPais(), addFinanciador.getPaisFinanciador());
		assertEquals(pessoaJuridica.getDenominacaoCsStatusJuridico(), addFinanciador.getStatusJuridico());
		assertEquals(pessoaJuridica.getCnaeClasse().getId(), addFinanciador.getIdClasseCnae());
		assertEquals(pessoaJuridica.getCnaeClasse().getNmClasseCNAE(), addFinanciador.getClasseCnae());
		assertEquals(pessoaJuridica.getCnaeSubClasse().getId(), addFinanciador.getIdSubClasseCnae());
		assertEquals(pessoaJuridica.getCnaeSubClasse().getNmSubClasseCNAE(), addFinanciador.getSubClasseCnae());
		assertEquals(pessoaJuridica.getNaturezaJuridica().getTipoNaturezaJuridica().getId(), addFinanciador.getIdTipoNaturezaJuridica());
		assertEquals(pessoaJuridica.getNaturezaJuridica().getTipoNaturezaJuridica().getNmTipoNaturezaJuridica(), addFinanciador.getTipoNaturezaJuridica());
		assertEquals(pessoaJuridica.getNaturezaJuridica().getId(), addFinanciador.getIdNaturezaJuridica());
		assertEquals(pessoaJuridica.getNaturezaJuridica().getNmNaturezaJuridica(), addFinanciador.getNaturezaJuridica());
		assertEquals(pessoaJuridica.getNmFantasiaPessoaJuridica(), addFinanciador.getNomeFantasia());
		assertEquals(url, addFinanciador.getSite());
		
		assertNull(addFinanciador.getSexo());
		assertNull(addFinanciador.getDataNascimento());
		assertNull(addFinanciador.getEmail());
			
	}
	
	@Test
	public void coletarProgramaFomentoCapes_ProgramaCapesAndAddFinanciador_CorrectMappingIntoAddFinanciador(){
		
		ProgramaCapes programaCapes = buildProgramaCapes();
		AddFinanciador addFinanciador = new AddFinanciador();
		
		ExecutorColetaDadosFinanciador executor = new ExecutorColetaDadosFinanciador();
		executor.coletarProgramaFomentoCapes(programaCapes, null, addFinanciador);
		
		assertEquals(programaCapes.getId(), addFinanciador.getIdProgramaFomento());
		assertEquals(programaCapes.getSgProgramaCapes(), addFinanciador.getSiglaProgramaFomento());
		assertEquals(programaCapes.getNmProgramaCapes(), addFinanciador.getNomeProgramaFomento());
	}
	
	@Test
	public void coletarProgramaFomentoCapes_ProgramaFomentoExternoAndAddFinanciador_CorrectMappingIntoAddFinanciador(){
		
		ProgramaFomentoExterno programaExterno = buildProgramaFomentoExterno();
		AddFinanciador addFinanciador = new AddFinanciador();
		
		ExecutorColetaDadosFinanciador executor = new ExecutorColetaDadosFinanciador();
		executor.coletarProgramaFomentoCapes(null, programaExterno, addFinanciador);
		
		assertEquals(programaExterno.getId(), addFinanciador.getIdProgramaFomento());
		assertEquals(programaExterno.getSgProgramaExterno(), addFinanciador.getSiglaProgramaFomento());
		assertEquals(programaExterno.getNmProgramaExterno(), addFinanciador.getNomeProgramaFomento());
	}

	/**
	 * Cria um {@link ProgramaCapes} com dados aleatórios
	 * @return
	 */
	private ProgramaCapes buildProgramaCapes() {
		ProgramaCapes programaCapes = new ProgramaCapes();
		programaCapes.setId(5);
		programaCapes.setSgProgramaCapes("sg_capes");
		programaCapes.setNmProgramaCapes("nome capes");
		return programaCapes;
	}
	
	/**
	 * Cria um {@link ProgramaFomentoExterno} com dados aleatórios
	 * @return
	 */
	private ProgramaFomentoExterno buildProgramaFomentoExterno() {
		ProgramaFomentoExterno programaExterno = new ProgramaFomentoExterno();
		programaExterno.setId(3);
		programaExterno.setSgProgramaExterno("sigal");
		programaExterno.setNmProgramaExterno("nome ai");
		return programaExterno;
	}

	/**
	 * Cria um {@link ProgramaFinanciador} com dados aleatórios
	 * @return
	 */
	private ProgramaFinanciador buildProgramaFinanciador() {
		ProgramaFinanciador programaFinanciador = new ProgramaFinanciador();
		
		programaFinanciador.setId(78);
		programaFinanciador.getFinanciador().setId(94);
		
		programaFinanciador.getFinanciador().setTipoAgenciaFomento(new TipoAgenciaFomento());
		programaFinanciador.getFinanciador().getTipoAgenciaFomento().setId(32);
		programaFinanciador.getFinanciador().getTipoAgenciaFomento().setNomeTipoAgenciaFomento("nome tipo ");
		
		return programaFinanciador;
	}
	
}
