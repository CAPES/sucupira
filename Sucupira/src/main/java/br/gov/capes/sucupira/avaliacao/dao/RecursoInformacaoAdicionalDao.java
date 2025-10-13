package br.gov.capes.sucupira.avaliacao.dao;

import br.gov.capes.sucupira.avaliacao.dominio.RecursoInformacaoAdicional;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.Query;

import java.util.ArrayList;
import java.util.List;

import static br.gov.capes.arq.util.ParserUtil.*;

@Stateless
public class RecursoInformacaoAdicionalDao {

    @Inject
    private EntityManager em;

    public Integer findMaxVersaoByRecurso(Long idRecurso){

        String sql = "SELECT MAX(NR_VERSAO) FROM PPG_AVALIACAO.RECURSO_INFORMACAO_ADICIONAL WHERE ID_RECURSO = :idRecurso";

        return parseInteger(em.createNativeQuery(sql).setParameter("idRecurso", idRecurso).getSingleResult());
    }

    public List<RecursoInformacaoAdicional> findByRecurso(Long idRecurso) {
        String sql = "SELECT informacaoAdicional.ID_RECURSO_INFORMACAO_ADICIONAL," +
                     "informacaoAdicional.CD_PROCESSO_SEI, " +
                     "informacaoAdicional.TX_PARECER_ADICIONAL, " +
                     "informacaoAdicional.NR_VERSAO, " +
                     "informacaoAdicional.DT_INCLUSAO " +
                     "FROM PPG_AVALIACAO.RECURSO_INFORMACAO_ADICIONAL informacaoAdicional " +
                     "WHERE informacaoAdicional.ID_RECURSO = :idRecurso";

        Query q = em.createNativeQuery(sql);
        q.setParameter("idRecurso", idRecurso);

        List<Object[]> lista = q.getResultList();
        List<RecursoInformacaoAdicional> resultado = new ArrayList<RecursoInformacaoAdicional>();

        for (Object[] obj : lista) {
            int i = 0;

            RecursoInformacaoAdicional informacaoAdicional = new RecursoInformacaoAdicional();
            informacaoAdicional.setId(parseLong(obj[i++]));
            informacaoAdicional.setNumeroProcessoSei(parseString(obj[i++]));
            informacaoAdicional.setParecerAdicional(parseString(obj[i++]));
            informacaoAdicional.setVersao(parseInteger(obj[i++]));
            informacaoAdicional.setDataInclusao(parseDate(obj[i++]));

            resultado.add(informacaoAdicional);
        }

        return resultado;
    }

    public String findNumeroProcessoSeiAtualizadoByRecurso(Long idRecurso) {
        try {
            String sql = "SELECT informacaoAdicional.CD_PROCESSO_SEI " +
                    "FROM PPG_AVALIACAO.RECURSO_INFORMACAO_ADICIONAL informacaoAdicional " +
                    "WHERE informacaoAdicional.CD_PROCESSO_SEI IS NOT NULL AND informacaoAdicional.ID_RECURSO = :idRecurso " +
                    "ORDER BY informacaoAdicional.NR_VERSAO DESC";

            Query q = em.createNativeQuery(sql);
            q.setMaxResults(1);

            q.setParameter("idRecurso", idRecurso);

            return  (String) q.getSingleResult();
        } catch (NoResultException nre) {
            return null;
        }
    }


}
