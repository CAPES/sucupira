package br.gov.capes.sucupira.ppgcoleta.util;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.EgressoColetaDao;

public class EgressoUtil implements Serializable {

    @Inject
    private EgressoColetaDao egressoColetaDao;

    public  void setarEgressosComParticipacoes(List<Egresso> listaEgresso, int anoBaseCalendario, long idPrograma) {

        if(ValidatorUtil.isNotEmpty(listaEgresso)) {

            List<Long> idsEgresso = new ArrayList<Long>();
            List<Long> idsRelacionamento = new ArrayList<>();

            for(Egresso e : listaEgresso) {
                idsEgresso.add(e.getId());
                idsRelacionamento.add(e.getRelacionamentoPessoa().getId());
            }

            Map<Long,Long> mapaEgressoTotalTurmas = egressoColetaDao.getQuantidadeParticipacoesTurma(idsEgresso, anoBaseCalendario);
            Map<Long,Long> mapaEgressoTotalProjetos = egressoColetaDao.getQuantidadeParticipacoesMembroProjeto(idsEgresso, anoBaseCalendario);
            Map<Long,Long> mapaEgressoTotalProducoes = egressoColetaDao.getQuantidadeParticipacoesAutorProducao(idsRelacionamento, anoBaseCalendario, idPrograma);
            Map<Long,Long> mapaEgressoTotalTrabalhos = egressoColetaDao.getQuantidadeParticipacoesBancaExaminadora(idsEgresso, anoBaseCalendario);

            for(Egresso e : listaEgresso) {
                if (
                        (mapaEgressoTotalTurmas.containsKey(e.getId()) && mapaEgressoTotalTurmas.get(e.getId()) > 0) ||
                                (mapaEgressoTotalProjetos.containsKey(e.getId()) && mapaEgressoTotalProjetos.get(e.getId()) > 0) ||
                                (mapaEgressoTotalProducoes.containsKey(e.getRelacionamentoPessoa().getId()) && mapaEgressoTotalProducoes.get(e.getRelacionamentoPessoa().getId()) > 0) ||
                                (mapaEgressoTotalTrabalhos.containsKey(e.getId()) && mapaEgressoTotalTrabalhos.get(e.getId()) > 0)
                ) {
                    e.setComParticipacoes(true);
                } else {
                    e.setComParticipacoes(false);
                }
            }

        }
    }


}
