package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.util.List;

import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.ppgcoleta.dao.DadosColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DiscenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DocenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.EgressoColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ParticipanteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.PosDocColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;
import br.gov.capes.sucupira.ppgcoleta.util.EgressoUtil;

public class ExecutorVerificacaoPendenciaEgresso extends AbstractExecutorVerificacaoPendencia {

    @Inject
    private PosDocColetaDao posDocColetaDao;

    @Inject
    private DiscenteColetaDao discenteColetaDao;

    @Inject
    private DocenteColetaDao docenteColetaDao;

    @Inject
    private ParticipanteColetaDao participanteColetaDao;

    @Inject
    private DadosColetaDao dadosColetaDao;

    @Inject
    private EgressoColetaDao egressoColetaDao;

    @Inject
    private EgressoUtil egressoUtil;

    @Override
    public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
        this.categoria = ECategoriaVerificacaoPendencia.EGRESSO;
        this.parametros = parametros;
        this.observer = observer;
    }

    @Override
    public void executarVerificacao() {

        List<Egresso> listaEgresso = egressoColetaDao.findGeral(getAnoBaseCalendario(), null, null, getIdPrograma(), null);


        if (isNotEmpty(listaEgresso)) {

            egressoUtil.setarEgressosComParticipacoes(listaEgresso, getAnoBaseCalendario(), getIdPrograma());

            for (Egresso egresso : listaEgresso) {
                String sgIes = isProgramaEmRede() ? egresso.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getSgInstituicaoEnsino() : null;
                Pendencia pendencia = criarPendencia(egresso.getPessoa().getNmPessoa().toUpperCase(), sgIes, null);

                if( ! egresso.isComParticipacoes()) {
                    pendencia.addMensagemAviso("O egresso não será coletado, pois não possui associação com turma, projeto, produção ou trabalho de conclusão.");
                }

                addPendencia(pendencia);
            }
        }

    }





}