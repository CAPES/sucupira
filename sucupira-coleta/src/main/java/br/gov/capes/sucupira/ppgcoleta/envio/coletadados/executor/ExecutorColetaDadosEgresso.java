package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.ppgcoleta.dao.DadosColetaDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddEgresso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.EgressoColetaDao;
import br.gov.capes.sucupira.ppgcoleta.util.EgressoUtil;

public class ExecutorColetaDadosEgresso extends AbstractExecutorColetaDados {

    @Inject
    private EgressoColetaDao egressoColetaDao;

    @Inject
    private DadosColetaDao coletaDao;

    @Inject
    private IdentificadorRegistradoDao identificadorRegistradoDao;

    @Inject
    private CorreioEletronicoDao correioEletronicoDao;

    @Inject
    private EgressoUtil egressoUtil;

    @Override
    public void executarColetaDados() {

        List<Egresso> listaEgressos = egressoColetaDao.findGeral(getAnoBaseCalendario(), null, null, getIdPrograma(), null);

        if(ValidatorUtil.isNotEmpty(listaEgressos)) {

            Collection<Long> idsPessoa = new ArrayList<Long>();
            for(Egresso e : listaEgressos) {
                idsPessoa.add(e.getPessoa().getId());
            }

            Map<Pessoa, String>  mapaPessoaEmailPrincipal = coletaDao.findEmailsByPessoa(idsPessoa);
            Map<Pessoa, IdentificadorRegistrado> mapaPessoaIdentificador = coletaDao.findUltimoIdentificadorByPessoa(idsPessoa);
            Map<Pessoa, NomeAbnt> mapaPessoaAbreviatura = coletaDao.findAbreviaturasByPessoa(idsPessoa);

            egressoUtil.setarEgressosComParticipacoes(listaEgressos, getAnoBaseCalendario(), getIdPrograma());

            if (isNotEmpty(listaEgressos)) {
                for (Egresso egresso : listaEgressos) {
                    if(egresso.isComParticipacoes()) {
                        AddEgresso addEgresso = coletaEgresso(egresso, mapaPessoaIdentificador,mapaPessoaEmailPrincipal, mapaPessoaAbreviatura);
                        getDadosEnvioColeta().getListaAddEgresso().add(addEgresso);
                    }
                }
            }

        }


    }

    public AddEgresso coletaEgresso(Egresso egresso, Map<Pessoa, IdentificadorRegistrado> mapaPessoaIdentificador,  Map<Pessoa, String>  mapaPessoaEmailPrincipal, Map<Pessoa, NomeAbnt> mapaPessoaAbreviatura) {
        AddEgresso addEgresso = new AddEgresso();
        addEgresso.setAddProgramaIes(new AddProgramaIes());
        addEgresso.setAddPrograma(new AddPrograma());

        addEgresso.setIdEgresso(egresso.getId());
        addEgresso.setIdPessoa(egresso.getPessoa().getId());
        addEgresso.setNome(egresso.getPessoa().getNmPessoa());
        addEgresso.setAno(egresso.getAno());
        addEgresso.setIdDiscente(egresso.getDiscente().getId());
        addEgresso.getAddProgramaIes().setIdIes(egresso.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId());
        addEgresso.getAddProgramaIes().setIdPrograma(egresso.getPrograma().getId());
        addEgresso.getAddPrograma().setIdPrograma(egresso.getPrograma().getId());

        addEgresso.setNumeroDocumento(mapaPessoaIdentificador.get(egresso.getPessoa()).getNumeroIdentificadorRegistrado());
        addEgresso.setTipoDocumento(mapaPessoaIdentificador.get(egresso.getPessoa()).getTipoIdentificadorRegistrado().getDsTipoIdentificador());
        addEgresso.setIdTipoDocumento(mapaPessoaIdentificador.get(egresso.getPessoa()).getTipoIdentificadorRegistrado().getId());

        addEgresso.setIdPaisDocumento(mapaPessoaIdentificador.get(egresso.getPessoa()).getPaisExpedidor().getId());
        addEgresso.setPaisDocumento(mapaPessoaIdentificador.get(egresso.getPessoa()).getPaisExpedidor().getNmPais());

        addEgresso.setDataNascimento(((PessoaFisica)egresso.getPessoa()).getDtNascimento());
        addEgresso.setSexo(((PessoaFisica)egresso.getPessoa()).getTpGenero());
        addEgresso.setEmail(mapaPessoaEmailPrincipal.get(egresso.getPessoa()));
        addEgresso.setAbreviatura(mapaPessoaAbreviatura.get(egresso.getPessoa()).getNmAbreviadoAbnt());

        addEgresso.setPaisNacionalidade(egresso.getPessoa().getPais().getNmPais());
        addEgresso.setIdPaisNacionalidade(egresso.getPessoa().getPais().getId());

        addEgresso.setNmGrauAcademico(egresso.getDiscente().getGrauAcademico().getDenominacao());
        addEgresso.setIdGrauAcademico(egresso.getDiscente().getGrauAcademico().getId());

        return addEgresso;
    }
}