package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.util.HashSet;
import java.util.List;

import javax.inject.Inject;

import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.ppgcoleta.dao.DadosColetaDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPosDoc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.InformacoesContextoEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.PosDocColetaDao;

public class ExecutorColetaDadosPosDoc extends AbstractExecutorColetaDados {

    @Inject
    private PosDocColetaDao posDocColetaDao;

    @Inject
    private DadosColetaDao coletaDao;

    @Override
    public void executarColetaDados() {
        List<PosDoc> listaPosDocs = posDocColetaDao.findGeral(getAnoBaseCalendario(), getIdPrograma(), 0);

        if (isNotEmpty(listaPosDocs)) {
            InformacoesContextoEnvioColeta info = preencheInfo(listaPosDocs);
            
            for (PosDoc posDoc : listaPosDocs) {
                if (isEmpty(info.getIdentificadoresPessoa().get(posDoc.getPessoa())))
                    continue;
                
                AddPosDoc addPosDoc = coletaPosDoc(posDoc, info.getEmailsPessoa().get(posDoc.getPessoa()), info.getIdentificadoresPessoa().get(posDoc.getPessoa()), info.getAbreviaturasPessoa().get(posDoc.getPessoa()));
                coletaTituloPessoaFisica(addPosDoc, info.getTitulosPessoa().get(posDoc.getPessoa()));
                coletaIesOrigem(addPosDoc, posDoc.getInstituicaoEnsinoOrigem());

                getDadosEnvioColeta().getListaAddPosDoc().add(addPosDoc);
            }
        }
    }

    private InformacoesContextoEnvioColeta preencheInfo(List<PosDoc> listaPosDocs) {
        InformacoesContextoEnvioColeta info = new InformacoesContextoEnvioColeta();

        HashSet<Long> idsPosDoc = new HashSet<>();
        HashSet<Long> idsPessoa = new HashSet<>();
        HashSet<Long> idsRelacionamento = new HashSet<>();

        for (PosDoc posDoc : listaPosDocs) {
            idsPosDoc.add(posDoc.getId());
            idsPessoa.add(posDoc.getPessoa().getId());
            idsRelacionamento.add(posDoc.getRelacionamentoPessoa().getId());
        }

        info.setEmailsPessoa(coletaDao.findEmailsByPessoa(idsPessoa));
        info.setTitulosPessoa(coletaDao.findTituloMaisRecenteByPessoa(idsPessoa,getAnoBaseCalendario()));
        info.setAbreviaturasPessoa(coletaDao.findAbreviaturasByPessoa(idsPessoa));
        info.setIdentificadoresPessoa(coletaDao.findUltimoIdentificadorByPessoa(idsPessoa));

        return info;
    }

    public AddPosDoc coletaPosDoc(PosDoc posDoc, String email, IdentificadorRegistrado identificadorRegistrado, NomeAbnt nomeAbnt) {
        AddPosDoc addPosDoc = new AddPosDoc();
        addPosDoc.setAddProgramaIes(new AddProgramaIes());
        addPosDoc.setAddPrograma(new AddPrograma());

        addPosDoc.setIdPosDoc(posDoc.getId());
        addPosDoc.setDataInicioPosDoc(posDoc.getVinculoAtual().getDataInicio());
        addPosDoc.setDataFimPosDoc(posDoc.getVinculoAtual().getDataFim());

        addPosDoc.getAddProgramaIes().setIdIes(posDoc.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId());

        PessoaFisica pessoa = posDoc.getRelacionamentoPessoa().getPessoaFisica();
        addPosDoc.setIdPessoaPosDoc(pessoa.getId());
        addPosDoc.setNomePessoaPosDoc(pessoa.getNmPessoa());
        addPosDoc.setSexo(pessoa.getTpGenero());
        addPosDoc.setDataNascimento(pessoa.getDtNascimento());
        addPosDoc.setIdPaisNacionalidade(pessoa.getPais().getId());
        addPosDoc.setNomePaisNacionalidade(pessoa.getPais().getNmPais());
        addPosDoc.setEmail(email);

        addPosDoc.setIdTipoDocumento(identificadorRegistrado.getTipoIdentificadorRegistrado().getId());
        addPosDoc.setTipoDocumento(identificadorRegistrado.getTipoIdentificadorRegistrado().getDsTipoIdentificador());
        addPosDoc.setNumeroDocumento(identificadorRegistrado.getNumeroIdentificadorRegistrado());
        addPosDoc.setNumeroORCid(posDoc.getPessoaFisica().getNumeroOrcid());

        if(isNotEmpty(identificadorRegistrado.getPaisExpedidor())){
            addPosDoc.setIdPaisIdentificador(identificadorRegistrado.getPaisExpedidor().getId());
            addPosDoc.setNomePaisIdentificador(identificadorRegistrado.getPaisExpedidor().getNmPais());
        }

        if (nomeAbnt != null)
            addPosDoc.setAbreviatura(nomeAbnt.getNmAbreviadoAbnt());

        return addPosDoc;
    }

    public void coletaTituloPessoaFisica(AddPosDoc addPosDoc, TituloPessoaFisica tituloPessoaFisica) {
        if (isNotEmpty(tituloPessoaFisica)) {
            addPosDoc.setIdGrauAcademico(tituloPessoaFisica.getGrauAcademico().getId());
            addPosDoc.setNmGrauAcademico(tituloPessoaFisica.getGrauAcademico().getDenominacao());
            addPosDoc.setDataInicioTitulacao(tituloPessoaFisica.getDataInicioTitulo());
            addPosDoc.setDataFimTitulacao(tituloPessoaFisica.getDataFimTitulo());

            if(isNotEmpty(tituloPessoaFisica.getAreaConhecimento())){
                addPosDoc.setIdAreaFormacao(tituloPessoaFisica.getAreaConhecimento().getId());
                addPosDoc.setCodigoAreaFormacao(tituloPessoaFisica.getAreaConhecimento().getCodigo());
                addPosDoc.setNomeAreaFormacao(tituloPessoaFisica.getAreaConhecimento().getNome());
            }

            if(isNotEmpty(tituloPessoaFisica.getInstituicaoEnsino())){
                addPosDoc.setIdIesTitulacao(tituloPessoaFisica.getInstituicaoEnsino().getId());
                addPosDoc.setSiglaIesTitulacao(tituloPessoaFisica.getInstituicaoEnsino().getSgInstituicaoEnsino());
                addPosDoc.setNomeIesTitulacao(tituloPessoaFisica.getInstituicaoEnsino().getNmPessoa());
                addPosDoc.setIdPaisIesTitulacao(tituloPessoaFisica.getInstituicaoEnsino().getPais().getId());
                addPosDoc.setPaisIesTitulacao(tituloPessoaFisica.getInstituicaoEnsino().getPais().getNmPais());
            }
        }
    }

    public void coletaIesOrigem(AddPosDoc addPosDoc, InstituicaoEnsino instituicaoEnsinoOrigem) {
        if (isNotEmpty(instituicaoEnsinoOrigem)) {
            addPosDoc.setIdIesOrigem(instituicaoEnsinoOrigem.getId());
            addPosDoc.setSiglaIesOrigem(instituicaoEnsinoOrigem.getSgInstituicaoEnsino());
            addPosDoc.setNomeIesOrigem(instituicaoEnsinoOrigem.getNmPessoa());
            addPosDoc.setIdPaisIesOrigem(instituicaoEnsinoOrigem.getPais().getId());
            addPosDoc.setPaisIesOrigem(instituicaoEnsinoOrigem.getPais().getNmPais());
        }
    }

}