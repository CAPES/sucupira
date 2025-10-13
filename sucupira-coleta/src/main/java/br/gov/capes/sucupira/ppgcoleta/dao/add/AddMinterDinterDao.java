package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMinterDinterInstituicao;

public class AddMinterDinterDao extends GenericDao {

    public List<AddMinterDinter> findGeralRelatorioXls(long idCalendario, long[] idsIes, long[] idsPrograma, long[] idsAreaAvaliacao, long[] idsAreaConhecimento, long idTipoSituacao) {

        boolean whereIdCalendario = isNotEmpty(idCalendario) ? true : false;
        boolean whereIdsIes = isNotEmpty(idsIes) ? true : false;
        boolean whereIdsPrograma = isNotEmpty(idsPrograma) ? true : false;
        boolean whereIdsAreaAvaliacao = isNotEmpty(idsAreaAvaliacao) ? true : false;
        boolean whereIdsAreaConhecimento = isNotEmpty(idsAreaConhecimento) ? true : false;
        boolean whereIdTipoSituacao = isNotEmpty(idTipoSituacao) ? true : false;

        String select = " SELECT " +
                " addPrograma.ID_ADD_FOTO_PROGRAMA, addPrograma.DH_FOTO, addPrograma.CD_PROGRAMA, addPrograma.NM_PROGRAMA, addPrograma.NM_AREA_AVALIACAO, " +
                " addProgramaIes.SG_IES, addProgramaIes.NM_IES, " +
                " calendario.ID_CALENDARIO_EVENTO, calendario.DS_CALENDARIO, calendario.AN_BASE, " +
                " addMinterDinter.ID_ADD_MINTER_DINTER, addMinterDinter.TP_MINTER_DINTER, addMinterDinter.CD_PROPOSTA, addMinterDinter.DT_INICIO, addMinterDinter.DT_FIM, " +
                " addMinterDinter.NR_VAGA_PREVISTO, addMinterDinter.DT_INICIO_PREVISTO, addMinterDinter.DT_FIM_PREVISTO, addMinterDinter.NM_MUNICIPIO_EXECUCAO, addMinterDinter.NM_UF_EXECUCAO, " +
                " addMinterDinter.NM_PESSOA_COORD_PROMO, addMinterDinter.NM_TP_IDENT_COORD_PROMO, addMinterDinter.DS_IDENT_COORD_PROMO, " +
                " addMinterDinter.TX_PLANO_ACADEMICO, addMinterDinter.TX_INFRAESTRUTURA, addMinterDinter.TX_CRONOGRAMA, addMinterDinter.TX_OBSERVACOES, " +
                " addMinterDinterInst.ID_ADD_MINTER_DINTER_INST, addMinterDinterInst.NM_INSTITUICAO_RECEPTORA, addMinterDinterInst.CD_INSTITUICAO_RECEPTORA, addMinterDinterInst.SG_INSTITUICAO_RECEPTORA, " +
                " addMinterDinterInst.NM_PESSOA_COORD_RECEP, addMinterDinterInst.NM_TP_IDENT_COORD_RECEP, addMinterDinterInst.DS_IDENT_COORD_RECEP ";

        String sql = "";

        if (whereIdTipoSituacao)
            sql += " FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma ";
        else
            sql += " FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma ";

        sql += "    JOIN PPG_COLETA.ADD_MINTER_DINTER addMinterDinter ON addMinterDinter.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA " +
               "    JOIN PPG_COLETA.ADD_MINTER_DINTER_INSTITUICAO addMinterDinterInst ON addMinterDinterInst.ID_ADD_MINTER_DINTER = addMinterDinter.ID_ADD_MINTER_DINTER " +
               "    JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addProgramaIes ON addProgramaIes.ID_ADD_FOTO_PROGRAMA_IES = addMinterDinter.ID_ADD_FOTO_PROGRAMA_IES " +
               "    JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addPrograma.ID_CALENDARIO_EVENTO " +
               " WHERE 1 = 1";

        if (whereIdCalendario)
            sql += " AND addPrograma.ID_CALENDARIO_EVENTO = :idCalendario ";

        if (whereIdsIes)
            sql += " AND EXISTS ( " +
                    "	SELECT 1 " +
                    "	FROM PPG_COLETA.ADD_FOTO_PROGRAMA_IES filtro " +
                    "	WHERE filtro.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA " +
                    "	AND " + SQLUtil.gerarStringIn("filtro.ID_IES", idsIes) +
                    " ) ";

        if (whereIdsPrograma)
            sql += " AND " + SQLUtil.gerarStringIn("addPrograma.ID_PROGRAMA", idsPrograma) + " ";

        if(whereIdsAreaAvaliacao)
            sql += " AND " + SQLUtil.gerarStringIn("addPrograma.ID_AREA_AVALIACAO", idsAreaAvaliacao);

        if(whereIdsAreaConhecimento)
            sql += " AND " + SQLUtil.gerarStringIn("addPrograma.ID_AREA", idsAreaConhecimento);

        if (whereIdTipoSituacao)
            sql += " AND addPrograma.TP_SITUACAO = :idTipoSituacao ";

        sql += " ORDER BY addPrograma.NM_PROGRAMA, addPrograma.CD_PROGRAMA ";

        Query q = getEntityManager().createNativeQuery(select + sql);

        if (whereIdCalendario)
            q.setParameter("idCalendario", idCalendario);

        if (whereIdTipoSituacao)
            q.setParameter("idTipoSituacao", idTipoSituacao);

        List<AddMinterDinter> resultado = new ArrayList<>();

        List<Object[]> lista = q.getResultList();
        for (Object[] obj : lista) {
            int i = 0;

            AddMinterDinter addMinterDinter = new AddMinterDinter();
            addMinterDinter.getAddPrograma().setId(parseLong(obj[i++]));
            addMinterDinter.getAddPrograma().setDataFoto(parseDate(obj[i++]));
            addMinterDinter.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
            addMinterDinter.getAddPrograma().setNomePrograma(parseString(obj[i++]));
            addMinterDinter.getAddPrograma().setNomeAreaAvaliacao(parseString(obj[i++]));

            addMinterDinter.getAddProgramaIes().setSiglaIes(parseString(obj[i++]));
            addMinterDinter.getAddProgramaIes().setNomeIes(parseString(obj[i++]));

            addMinterDinter.getAddPrograma().setCalendario(new CalendarioEvento(parseLong(obj[i++])));
            addMinterDinter.getAddPrograma().getCalendario().setDenominacao(parseString(obj[i++]));
            addMinterDinter.getAddPrograma().getCalendario().setAnoBase(parseInteger(obj[i++]));
            
            addMinterDinter.setId(parseLong(obj[i++]));
            addMinterDinter.setTipoPrograma(parseLong(obj[i++]));
            addMinterDinter.setCodigoProposta(parseString(obj[i++]));
            addMinterDinter.setInicio(parseDate(obj[i++]));
            addMinterDinter.setFim(parseDate(obj[i++]));
            addMinterDinter.setNumeroVagasPrevisto(parseLong(obj[i++]));
            addMinterDinter.setInicioPrevisto(parseDate(obj[i++]));
            addMinterDinter.setFimPrevisto(parseDate(obj[i++]));
            addMinterDinter.setNomeMunicipioExecucao(parseString(obj[i++]));
            addMinterDinter.setNmUfExecucao(parseString(obj[i++]));
            addMinterDinter.setNmPessoaCoordPromo(parseString(obj[i++]));
            addMinterDinter.setNmTpIdentCoordPromo(parseString(obj[i++]));
            addMinterDinter.setDsIdentCoordPromo(parseString(obj[i++]));
            addMinterDinter.setPlanoAcademico(parseString(obj[i++]));
            addMinterDinter.setInfraestrutura(parseString(obj[i++]));
            addMinterDinter.setCronograma(parseString(obj[i++]));
            addMinterDinter.setObservacoes(parseString(obj[i++]));

            if (!resultado.contains(addMinterDinter))
                resultado.add(addMinterDinter);

            AddMinterDinterInstituicao addMinterDinterInstituicao = new AddMinterDinterInstituicao();
            addMinterDinterInstituicao.setId(parseLong(obj[i++]));
            addMinterDinterInstituicao.setNmInstituicaoReceptora(parseString(obj[i++]));
            addMinterDinterInstituicao.setCdInstituicaoReceptora(parseString(obj[i++]));
            addMinterDinterInstituicao.setSgInstituicaoReceptora(parseString(obj[i++]));
            addMinterDinterInstituicao.setNmPessoaCoordRecep(parseString(obj[i++]));
            addMinterDinterInstituicao.setNmTpIdentCoordRecep(parseString(obj[i++]));
            addMinterDinterInstituicao.setDsIdentCoordRecep(parseString(obj[i++]));

            if (resultado.get(resultado.indexOf(addMinterDinter)).getInstituicoes() == null)
                resultado.get(resultado.indexOf(addMinterDinter)).setInstituicoes(new ArrayList<AddMinterDinterInstituicao>());

            if (!resultado.get(resultado.indexOf(addMinterDinter)).getInstituicoes().contains(addMinterDinterInstituicao))
                resultado.get(resultado.indexOf(addMinterDinter)).getInstituicoes().add(addMinterDinterInstituicao);
        }

        return resultado;
    }
}