package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import static org.junit.Assert.assertEquals;

import java.util.Date;

import org.junit.Before;
import org.junit.Test;

import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.PosDocVinculo;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPosDoc;

public class ExecutorColetaDadosPosDocTest {

    private ExecutorColetaDadosPosDoc executor;

    @Before
    public void init() {
        executor = new ExecutorColetaDadosPosDoc();
    }

    @Test
    public void coletaPosDoc_CorrectMappingToAddPosDoc() {
        PosDoc posDoc = constroiPosDoc();
        String email = "email@email.com";
        IdentificadorRegistrado identificadorRegistrado = ExecutorColetaDadosTestUtil.buildIdentificadorRegistrado();
        NomeAbnt nomeAbnt = ExecutorColetaDadosTestUtil.buildNomeAbnt();

        AddPosDoc addPosDoc = executor.coletaPosDoc(posDoc, email, identificadorRegistrado, nomeAbnt);

        assertEquals(posDoc.getId(), addPosDoc.getIdPosDoc());
        assertEquals(posDoc.getVinculoAtual().getDataInicio(), addPosDoc.getDataInicioPosDoc());
        assertEquals((posDoc.getVinculoAtual()!=null ? posDoc.getVinculoAtual().getDataFim() : null), addPosDoc.getDataFimPosDoc());

        assertEquals(posDoc.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId(), addPosDoc.getAddProgramaIes().getIdIes());

        PessoaFisica pessoa = posDoc.getRelacionamentoPessoa().getPessoaFisica();
        assertEquals(pessoa.getId(), addPosDoc.getIdPessoaPosDoc());
        assertEquals(pessoa.getNmPessoa(), addPosDoc.getNomePessoaPosDoc());
        assertEquals(pessoa.getTpGenero(), addPosDoc.getSexo());
        assertEquals(pessoa.getDtNascimento(), addPosDoc.getDataNascimento());
        assertEquals(pessoa.getPais().getId(), addPosDoc.getIdPaisNacionalidade());
        assertEquals(pessoa.getPais().getNmPais(), addPosDoc.getNomePaisNacionalidade());
        assertEquals(email, addPosDoc.getEmail());

        assertEquals(identificadorRegistrado.getTipoIdentificadorRegistrado().getId(), addPosDoc.getIdTipoDocumento());
        assertEquals(identificadorRegistrado.getTipoIdentificadorRegistrado().getDsTipoIdentificador(), addPosDoc.getTipoDocumento());
        assertEquals(identificadorRegistrado.getNumeroIdentificadorRegistrado(), addPosDoc.getNumeroDocumento());

        assertEquals(identificadorRegistrado.getPaisExpedidor().getId(), addPosDoc.getIdPaisIdentificador());
        assertEquals(identificadorRegistrado.getPaisExpedidor().getNmPais(), addPosDoc.getNomePaisIdentificador());

        assertEquals(nomeAbnt.getNmAbreviadoAbnt(), addPosDoc.getAbreviatura());
    }

    @Test
    public void coletaTituloPessoaFisica_correctMappingIntoAddPosDoc() {
        TituloPessoaFisica titulo = ExecutorColetaDadosTestUtil.buildTituloPessoaFisica();
        AddPosDoc addPosDoc = new AddPosDoc();

        executor.coletaTituloPessoaFisica(addPosDoc, titulo);

        assertEquals((Long) titulo.getGrauAcademico().getId(), addPosDoc.getIdGrauAcademico());
        assertEquals(titulo.getGrauAcademico().getDenominacao(), addPosDoc.getNmGrauAcademico());
        assertEquals(titulo.getDataInicioTitulo(), addPosDoc.getDataInicioTitulacao());
        assertEquals(titulo.getDataFimTitulo(), addPosDoc.getDataFimTitulacao());

        assertEquals(titulo.getAreaConhecimento().getId(), addPosDoc.getIdAreaFormacao());
        assertEquals(titulo.getAreaConhecimento().getCodigo(), addPosDoc.getCodigoAreaFormacao());
        assertEquals(titulo.getAreaConhecimento().getNome(), addPosDoc.getNomeAreaFormacao());

        assertEquals(titulo.getInstituicaoEnsino().getId(), addPosDoc.getIdIesTitulacao());
        assertEquals(titulo.getInstituicaoEnsino().getSgInstituicaoEnsino(), addPosDoc.getSiglaIesTitulacao());
        assertEquals(titulo.getInstituicaoEnsino().getNmPessoa(), addPosDoc.getNomeIesTitulacao());
        assertEquals(titulo.getInstituicaoEnsino().getPais().getId(), addPosDoc.getIdPaisIesTitulacao());
        assertEquals(titulo.getInstituicaoEnsino().getPais().getNmPais(), addPosDoc.getPaisIesTitulacao());
    }

    @Test
    public void coletaIesOrigem_correctMappingIntoAddPosDoc(){

        AddPosDoc addPosDoc = new AddPosDoc();
        InstituicaoEnsino instituicaoEnsinoOrigem = ExecutorColetaDadosTestUtil.buildInstituicaoEnsino();

        executor.coletaIesOrigem(addPosDoc, instituicaoEnsinoOrigem);

        assertEquals(instituicaoEnsinoOrigem.getId(), addPosDoc.getIdIesOrigem());
        assertEquals(instituicaoEnsinoOrigem.getSgInstituicaoEnsino(), addPosDoc.getSiglaIesOrigem());
        assertEquals(instituicaoEnsinoOrigem.getNmPessoa(), addPosDoc.getNomeIesOrigem());
        assertEquals(instituicaoEnsinoOrigem.getPais().getId(), addPosDoc.getIdPaisIesOrigem());
        assertEquals(instituicaoEnsinoOrigem.getPais().getNmPais(), addPosDoc.getPaisIesOrigem());
    }

    private PosDoc constroiPosDoc() {
        PosDoc posDoc = new PosDoc();
        posDoc.setId(3);
        posDoc.setVinculoAtual(new PosDocVinculo());
        posDoc.getVinculoAtual().setDataInicio(new Date());
        posDoc.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(2));
        posDoc.getRelacionamentoPessoa().getSubPapel().setPessoa(ExecutorColetaDadosTestUtil.buildPessoaFisica());

        return posDoc;
    }
}