package br.gov.capes.sucupirabase.helper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.comum.ppg_gestao.adapter.dao.IProReitorDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;

public class ProReitorUtil{
    @Inject
    IProReitorDao proReitorDao;
    public  List<InstituicaoEnsino> orderIesByMatriz(List<InstituicaoEnsino> instituicoes) {
        List<InstituicaoEnsino> ies = new ArrayList<>();
        if (instituicoes.size() > 0) {
            Map<Long, Boolean> matriz = proReitorDao.findMantenedora(instituicoes);
            for (InstituicaoEnsino list : instituicoes) {
                if (matriz.containsKey(list.getId())) {
                    ies.add(0, list);
                } else {
                    ies.add(list);
                }

            }
        }
        return ies;
    }
}
