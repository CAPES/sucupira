package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.Test;

import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.saclegado.dominio.SicaBolsa;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.MotivoAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.QuantitativoDocente;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCategoriaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;

/**
 * Responsável por realizar os testes sobre o executor de coleta de dados de Docente
 * @author Jusabe Samuel
 */
public class ExecutorColetaDadosDocenteTest {

	@Test
	public void coletarDocente_Docente_CorrectMappingToAddDocente(){
		
		Docente docente = buildDocente();
		IdentificadorRegistrado ident = ExecutorColetaDadosTestUtil.buildIdentificadorRegistrado();
		NomeAbnt nomeAbnt = ExecutorColetaDadosTestUtil.buildNomeAbnt();
		SicaBolsa sicaBolsa = ExecutorColetaDadosTestUtil.buildSicaBolsa();
		String email = "email_docente@email.com";
		
		ExecutorColetaDadosDocente executor = new ExecutorColetaDadosDocente();
		AddDocente addDocente = executor.coletarDocente(docente, ident, nomeAbnt, sicaBolsa, email);
		
		assertEquals(docente.getId(), addDocente.getIdDocente());
		assertEquals(docente.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId(), addDocente.getAddProgramaIes().getIdIes());
		
		PessoaFisica pessoaFisica = docente.getRelacionamentoPessoa().getPessoaFisica();
		assertEquals(pessoaFisica.getId(), addDocente.getIdPessoa());
		assertEquals(pessoaFisica.getNmPessoa(), addDocente.getNome());
		assertEquals(pessoaFisica.getTpGenero(), addDocente.getSexo());
		assertEquals(pessoaFisica.getDtNascimento(), addDocente.getDataNascimento());
		assertEquals(pessoaFisica.getPais().getId(), addDocente.getIdNacionalidade());
		assertEquals(pessoaFisica.getPais().getNmPais(), addDocente.getNacionalidade());
		assertEquals(email, addDocente.getEmail());
		
		assertEquals(ident.getTipoIdentificadorRegistrado().getId(), addDocente.getIdTipoDocumento());
		assertEquals(ident.getTipoIdentificadorRegistrado().getDsTipoIdentificador(), addDocente.getTipoDocumento());
		assertEquals(ident.getNumeroIdentificadorRegistrado(), addDocente.getNumeroDocumento());
		assertEquals(ident.getPaisExpedidor().getId(), addDocente.getIdPaisDocumento());
		assertEquals(ident.getPaisExpedidor().getNmPais(), addDocente.getPaisDocumento());
		
		assertEquals(nomeAbnt.getNmAbreviadoAbnt(), addDocente.getNomeAbnt());
		assertEquals(sicaBolsa.getCategoria(), addDocente.getCategoriaBolsaProdutividade());
		
	}
	
	@Test
	public void coletaTituloPessoaDocente_AddDocenteAndTitulo_correctMappingIntoAddDocente(){
		
		TituloPessoaFisica titulo = ExecutorColetaDadosTestUtil.buildTituloPessoaFisica();
		AddDocente addDocente = new AddDocente();
		
		ExecutorColetaDadosDocente executor = new ExecutorColetaDadosDocente();
		executor.coletaTituloPessoaDocente(titulo, addDocente);
		
		assertEquals((Long)titulo.getGrauAcademico().getId(), addDocente.getIdGrauAcademico());
		assertEquals(titulo.getGrauAcademico().getNome(), addDocente.getNmGrauAcademico());
		assertEquals(titulo.getDataInicioTitulo(), addDocente.getDataInicioTitulacao());
		assertEquals(titulo.getDataFimTitulo(), addDocente.getDataFimTitulacao());
		
		assertEquals(titulo.getAreaConhecimento().getId(), addDocente.getIdAreaFormacao());
		assertEquals(titulo.getAreaConhecimento().getCodigo(), addDocente.getCodigoAreaFormacao());
		assertEquals(titulo.getAreaConhecimento().getNome(), addDocente.getNomeAreaFormacao());
		
		assertEquals(titulo.getInstituicaoEnsino().getId(), addDocente.getIdIesTitulacao());
		assertEquals(titulo.getInstituicaoEnsino().getSgInstituicaoEnsino(), addDocente.getSiglaIesTitulacao());
		assertEquals(titulo.getInstituicaoEnsino().getNmPessoa(), addDocente.getNomeIesTitulacao());
		assertEquals(titulo.getInstituicaoEnsino().getPais().getId(), addDocente.getIdPaisIesTitulacao());
		assertEquals(titulo.getInstituicaoEnsino().getPais().getNmPais(), addDocente.getPaisIesTitulacao());
		
	}
	
	@Test
	public void coletaVinculoAtualDocente_AddDocenteAndVinculoEmprego_correctMappingIntoAddDocente(){
		
		VinculoEmprego vinculo = ExecutorColetaDadosTestUtil.buildVinculoEmprego();
		AddDocente addDocente = new AddDocente();
		
		ExecutorColetaDadosDocente executor = new ExecutorColetaDadosDocente();
		executor.coletaVinculoAtualDocente(vinculo, addDocente);
		
		assertEquals(vinculo.getDataInicio(), addDocente.getDataInicioVinculo());
		assertEquals(vinculo.getDataFim(), addDocente.getDataFimVinculo());
		
		assertEquals(vinculo.getTipoVinculo().toString(), addDocente.getTipoVinculo());
		assertEquals(vinculo.getDsTipoVinculo(), addDocente.getNomeTipoVinculoIes());
		
		assertEquals(vinculo.getTipoRegimeTrabalho().toString(), addDocente.getTipoRegimeTrabalho());
		assertEquals(vinculo.getDsTipoRegimeTrabalho(), addDocente.getRegimeTrabalho());
		assertEquals(vinculo.getCargaHorariaSemanal(), addDocente.getQtHorasVinculo());
	}
	
	@Test
	public void coletaQuantitativoDocente_AddDocenteAndQuantitativo_correctMappingIntoAddDocente(){
		
		QuantitativoDocente quantitativo = buildQuantitativoDocente();
		AddDocente addDocente = new AddDocente();
		
		ExecutorColetaDadosDocente executor = new ExecutorColetaDadosDocente();
		executor.coletaQuantitativoDocente(quantitativo, addDocente);
		
		assertEquals(quantitativo.getQtCargaHorariaAnualGrad(), addDocente.getCargaHorariaAnualGraduacao());
		assertEquals(quantitativo.getNrDisciplina(), addDocente.getQtdDisciplinas());
		assertEquals(quantitativo.getQtOrientandoIniciacaoCientifica(), addDocente.getQtdOrientandoIniciacaoCientifica());
		assertEquals(quantitativo.getQtOrientandoProjetoFinal(), addDocente.getQtdOrientandoProjetoFinal());
		assertEquals(quantitativo.getQtOrientandoTutoria(), addDocente.getQtdOrientandoTutoria());
		assertEquals(quantitativo.getQtOrientandoDoutorado(), addDocente.getQtdOrientacaoDoutorado());
		assertEquals(quantitativo.getQtOrientandoMestrado(), addDocente.getQtdOrientacaoMestrado());
		assertEquals(quantitativo.getQtOrientandoMestradoProf(), addDocente.getQtdOrientacaoMestradoProf());
		assertEquals(quantitativo.getQtOrientandoDoutoradoProf(), addDocente.getQtdOrientacaoDoutoradoProf());
	}
	
	@Test
	public void coletaAfastamentoDocente_AddDocenteAndAfastamento_correctMappingIntoAddDocente(){
		
		DocenteAfastamento afastamento = builDocenteAfastamento();
		AddDocente addDocente = new AddDocente();
		MotivoAfastamento motivo = new MotivoAfastamento();
		motivo.setId(5);
		motivo.setDenominacao("OUTRO MOTIVO");
		
		addDocente.setIdMotivoAfastamento(5l);
		addDocente.setMotivoAfastamento("OUTRO MOTIVO");
		addDocente.setDataInicioAfastamento(new Date());
		addDocente.setDataFimAfastamento(new Date());
		addDocente.setIdIesAfastamento(new Long(5119));
		
		List<DocenteAfastamento> afastamentos = new ArrayList<DocenteAfastamento>();
		DocenteAfastamento docAfastamentoUm = new DocenteAfastamento();
		
		docAfastamentoUm.setDataFimAfastamento(new Date());
		docAfastamentoUm.setDataInicioAfastamento(new Date());
		docAfastamentoUm.setDhUltimaAlteracao(new Date());
		docAfastamentoUm.setDocente(new Docente(189230));
		docAfastamentoUm.setDsUsuarioUltimaAlteracao("WEBSUCUPIRA");
		docAfastamentoUm.setId(92764);
		InstituicaoEnsino ies = new InstituicaoEnsino();
		ies.setId(5119);
		docAfastamentoUm.setIesAfastamento(ies);
		
		docAfastamentoUm.setMotivoAfastamento(motivo);
		
		
		
		afastamentos.add(docAfastamentoUm);
		
		ExecutorColetaDadosDocente executor = new ExecutorColetaDadosDocente();
		//executor.coletaAfastamentoDocente(afastamento, addDocente);
		executor.coletaAfastamentosDocente(afastamentos,addDocente); //11/10/22 - necessario fazer refactory do codigo.
		assertEquals((Long)afastamentos.get(0).getMotivoAfastamento().getId(), addDocente.getIdMotivoAfastamento());
		assertEquals(afastamentos.get(0).getMotivoAfastamento().getDenominacao(), addDocente.getMotivoAfastamento());
		assertEquals(afastamentos.get(0).getDataInicioAfastamento(), addDocente.getDataInicioAfastamento());
		assertEquals(afastamentos.get(0).getDataFimAfastamento(), addDocente.getDataFimAfastamento());
		assertEquals((Long)afastamentos.get(0).getIesAfastamento().getId(), addDocente.getIdIesAfastamento());
		assertEquals(afastamentos.get(0).getIesAfastamento().getNmPessoa(), addDocente.getIesAfastamento());
	}
	
	@Test
	public void coletaCategoriaDocente_listaCategoriasDocente_correctMappingToAddCategoriaDocente(){
		
		AddDocente addDocente = new AddDocente();
		List<DocenteRelacionamentoCategoria> categorias = buildListaCategorias();
		
		ExecutorColetaDadosDocente executor = new ExecutorColetaDadosDocente();
		List<AddCategoriaDocente> listaAddCategoriaDocente = executor.coletaCategoriaDocente(categorias, addDocente);
		
		for(int i=0; i<categorias.size(); i++) {
			DocenteRelacionamentoCategoria drc = categorias.get(i);
			AddCategoriaDocente addCat = listaAddCategoriaDocente.get(i);
			
			assertSame(addDocente, addCat.getAddDocente());
			assertEquals(drc.getDtInicio(), addCat.getDataInicio());
			assertEquals(drc.getDtFim(), addCat.getDataFim());
			assertEquals(drc.getCategoriaDocente().getDenominacao(), addCat.getDenominacao());
			assertEquals(drc.getCargaHorariaSemanal(), addCat.getCargaHorariaSemanal());
		}
	}
	
	/**
	 * Cria um {@link Docente} com dados aleatórios
	 * @return
	 */
	private Docente buildDocente(){
		Docente docente = new Docente();
		
		docente.setId(8);
		docente.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
		docente.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(55));
		
		PessoaFisica pessoaFisica = ExecutorColetaDadosTestUtil.buildPessoaFisica();
		docente.getRelacionamentoPessoa().getSubPapel().setPessoa(pessoaFisica);
		
		return docente;
	}
	
	/**
	 * Cria um {@link QuantitativoDocente} com dados aleatórios
	 * @return
	 */
	private QuantitativoDocente buildQuantitativoDocente() {
		QuantitativoDocente quantitativo = new QuantitativoDocente();
		quantitativo.setQtCargaHorariaAnualGrad(33);
		quantitativo.setNrDisciplina(53);
		quantitativo.setQtOrientandoIniciacaoCientifica(5);
		quantitativo.setQtOrientandoProjetoFinal(2);
		quantitativo.setQtOrientandoTutoria(22);
		quantitativo.setQtOrientandoDoutorado(12);
		quantitativo.setQtOrientandoMestrado(5);
		quantitativo.setQtOrientandoMestradoProf(99);
		quantitativo.setQtOrientandoDoutoradoProf(61);
		return quantitativo;
	}

	/**
	 * Cria um {@link DocenteAfastamento} com dados aleatórios
	 * @return
	 */
	private DocenteAfastamento builDocenteAfastamento() {
		DocenteAfastamento afastamento = new DocenteAfastamento();
		afastamento.setId(4);
		
		afastamento.setMotivoAfastamento(new MotivoAfastamento());
		afastamento.getMotivoAfastamento().setId(43);
		afastamento.getMotivoAfastamento().setDenominacao("sei nao");

		afastamento.setDataInicioAfastamento(new Date());
		afastamento.setDataFimAfastamento(new Date());
		
		afastamento.setIesAfastamento(new InstituicaoEnsino());
		afastamento.getIesAfastamento().setId(54);
		afastamento.getIesAfastamento().setNmPessoa("nome da ies");
		
		return afastamento;
	}
	
	/**
	 * Cria uma lista de 
	 * @return
	 */
	private List<DocenteRelacionamentoCategoria> buildListaCategorias() {
		List<DocenteRelacionamentoCategoria> lista = new ArrayList<>();
		for(long idCategoria : new long[]{CategoriaDocente.COLABORADOR, CategoriaDocente.PERMANENTE}){
			DocenteRelacionamentoCategoria drc = new DocenteRelacionamentoCategoria();
			drc.setId(idCategoria+5);
			drc.setDtInicio(new Date());
			drc.setDtFim(new Date());
			drc.setCargaHorariaSemanal(new Long(idCategoria).intValue()+8);
			drc.setCategoriaDocente(new CategoriaDocente(idCategoria));
			drc.getCategoriaDocente().setDenominacao("denominacao"+idCategoria);
		}
		return lista;
	}
}
