package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.Date;

import org.junit.Test;

import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorPromotor;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorReceptor;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterDetalhamento;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMinterDinter;

/**
 * Responsável por realizar os testes sobre o executor de coleta de dados de minter dinter
 * @author Jusabe Samuel
 */
public class ExecutorColetaDadosMinterDinterTest {

	@Test
	public void coletarMinterDinter_ProgramaMinterDinter_CorrectMappingToAddMinterDinter(){
		
		ProgramaMinterDinter programaMinterDinter = buildProgramaMinterDinter();
		
		ExecutorColetaDadosMinterDinter executor = new ExecutorColetaDadosMinterDinter();
		AddMinterDinter addMinterDinter = executor.coletarMinterDinter(programaMinterDinter);
		
		assertEquals(programaMinterDinter.getProgramaIes().getInstituicaoEnsino().getId(), addMinterDinter.getAddProgramaIes().getIdIes());
		assertEquals(programaMinterDinter.getId(), addMinterDinter.getIdMinterDinter());
		assertEquals(programaMinterDinter.getCodigoProposta(), addMinterDinter.getCodigoProposta());
		assertEquals(programaMinterDinter.getTipoPrograma().getId(), addMinterDinter.getTipoPrograma());
		assertEquals(programaMinterDinter.getInicio(), addMinterDinter.getInicio());
		assertEquals(programaMinterDinter.getFim(), addMinterDinter.getFim());
		
		assertNotNull(addMinterDinter.getInstituicoes());
		assertEquals(programaMinterDinter.getInstituicoes().get(0).getInstituicao().getId(), addMinterDinter.getInstituicoes().get(0).getInstituicao().getId());
		assertEquals(programaMinterDinter.getInstituicoes().get(0).getInstituicao().getNmPessoa(), addMinterDinter.getInstituicoes().get(0).getNmInstituicaoReceptora());
		assertEquals(programaMinterDinter.getInstituicoes().get(0).getSgInstituicao(), addMinterDinter.getInstituicoes().get(0).getSgInstituicaoReceptora());
		assertEquals(programaMinterDinter.getInstituicoes().get(0).getCdInstituicao(), addMinterDinter.getInstituicoes().get(0).getCdInstituicaoReceptora());
	}

	/**
	 * Cria um {@link ProgramaMinterDinter} com dados aleatórios
	 * @return
	 */
	private ProgramaMinterDinter buildProgramaMinterDinter() {
		ProgramaMinterDinter prog = new ProgramaMinterDinter();
		
		prog.setId(37);
		prog.setCodigoProposta("cdd");
		prog.setTipoPrograma(new TipoMinterDinter(4));
		prog.setInicio(new Date());
		prog.setFim(new Date());

        prog.setDetalhamento(new MinterDinterDetalhamento());
        prog.setCoordenadorAtual(new MinterDinterCoordenadorPromotor());
        prog.getCoordenadorAtual().setCoordenador(new PessoaFisica());
        prog.getCoordenadorAtual().getCoordenador().setTipoIdentificador(new TipoIdentificadorRegistrado());
        prog.getDetalhamento().setMunicipio(new Municipio());
        prog.getDetalhamento().getMunicipio().setUf(new Uf());

        prog.getDetalhamento().setInicioPrevisto(new Date());
        prog.getDetalhamento().setFimPrevisto(new Date());
        prog.getDetalhamento().setNumeroVagasPrevisto(10L);
        prog.getDetalhamento().getMunicipio().setId(269L);
        prog.getDetalhamento().getMunicipio().setNmMunicipio("Aparecida");
        prog.getDetalhamento().getMunicipio().getUf().setId(15);
        prog.getDetalhamento().getMunicipio().getUf().setNmUf("Estado");
        prog.getDetalhamento().getMunicipio().getUf().setSgUf("UF -Sigla");
        prog.getDetalhamento().setPlanoAcademico("Plano");
        prog.getDetalhamento().setInfraestrutura("infra");
        prog.getDetalhamento().setCronograma("Cronograma");
        prog.setObservacao(" Obsercações :) ");

        prog.getCoordenadorAtual().getCoordenador().setId(1L);
        prog.getCoordenadorAtual().getCoordenador().setNmPessoa("NomePessoa");
        prog.getCoordenadorAtual().getCoordenador().getTipoIdentificador().setId(1);
        prog.getCoordenadorAtual().getCoordenador().getTipoIdentificador().setDsTipoIdentificador("CPF");
        prog.getCoordenadorAtual().getCoordenador().setDsIdentificadorRegistrado("05517004407");
		
		MinterDinterInstituicao mdInst = new MinterDinterInstituicao();
		mdInst.setInstituicao(new PessoaJuridica());
		mdInst.getInstituicao().setId(33);
		mdInst.getInstituicao().setNmPessoa("nome ies recp");
		mdInst.setSgInstituicao("sg_ies");
		mdInst.setCdInstituicao("codigoies");

        mdInst.setCoordenadorAtual(new MinterDinterCoordenadorReceptor());
        mdInst.getCoordenadorAtual().setCoordenador(new PessoaFisica());
        mdInst.getCoordenadorAtual().getCoordenador().setTipoIdentificador(new TipoIdentificadorRegistrado());
		mdInst.getCoordenadorAtual().getCoordenador().setId(10L);
        mdInst.getCoordenadorAtual().getCoordenador().setNmPessoa("NomeCoord");
        mdInst.getCoordenadorAtual().getCoordenador().getTipoIdentificador().setId(1);
        mdInst.getCoordenadorAtual().getCoordenador().getTipoIdentificador().setDsTipoIdentificador("CPF");
        mdInst.getCoordenadorAtual().getCoordenador().setDsIdentificadorRegistrado("05517004407");

		prog.getInstituicoes().add(mdInst);
		
		MinterDinterInstituicao mdInst1 = new MinterDinterInstituicao();
		mdInst1.setInstituicao(new PessoaJuridica());
		mdInst1.getInstituicao().setId(34);
		mdInst1.getInstituicao().setNmPessoa("nome ies recp 2");
		mdInst1.setSgInstituicao("sg_ies 2");
		mdInst1.setCdInstituicao("codigoies 2");

        mdInst1.setCoordenadorAtual(new MinterDinterCoordenadorReceptor());
        mdInst1.getCoordenadorAtual().setCoordenador(new PessoaFisica());
        mdInst1.getCoordenadorAtual().getCoordenador().setTipoIdentificador(new TipoIdentificadorRegistrado());
        mdInst1.getCoordenadorAtual().getCoordenador().setId(11L);
        mdInst1.getCoordenadorAtual().getCoordenador().setNmPessoa("NomeCoord 2");
        mdInst1.getCoordenadorAtual().getCoordenador().getTipoIdentificador().setId(2);
        mdInst1.getCoordenadorAtual().getCoordenador().getTipoIdentificador().setDsTipoIdentificador("CPF");
        mdInst1.getCoordenadorAtual().getCoordenador().setDsIdentificadorRegistrado("05517004407");

		prog.getInstituicoes().add(mdInst1);
		
		prog.getProgramaIes().getInstituicaoEnsino().setId(5455);
		
		return prog;
	}
	
}
