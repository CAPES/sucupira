package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPosDoc;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;

public class AddPosDocDao extends GenericDao {

	private static final long serialVersionUID = 1204752071801603760L;

	public List<AddPosDoc> findGeral(long idCalendario, long[] idsIes, long[] idsPrograma, long[] idsAreaAvaliacao, long[] idsAreaConhecimento, long idTipoSituacao, PaginacaoListagem paginacao) {

        boolean whereIdCalendario = isNotEmpty(idCalendario) ? true : false;
        boolean whereIdsIes = isNotEmpty(idsIes) ? true : false;
        boolean whereIdsPrograma = isNotEmpty(idsPrograma) ? true : false;
        boolean whereIdsAreaAvaliacao = isNotEmpty(idsAreaAvaliacao) ? true : false;
        boolean whereIdsAreaConhecimento = isNotEmpty(idsAreaConhecimento) ? true : false;
        boolean whereIdTipoSituacao = isNotEmpty(idTipoSituacao) ? true : false;

        String select = " SELECT " +
                " addPrograma.ID_ADD_FOTO_PROGRAMA, addPrograma.DH_FOTO, addPrograma.CD_PROGRAMA, addPrograma.NM_PROGRAMA, addPrograma.NM_AREA_AVALIACAO, " +
                " addProgramaIes.SG_IES, addProgramaIes.NM_IES,  " +
                " calendario.ID_CALENDARIO_EVENTO, calendario.DS_CALENDARIO, calendario.AN_BASE, " +
                " addPosDoc.ID_ADD_POS_DOC, addPosDoc.ID_PAIS_NACIONALIDADE, addPosDoc.NM_PESSOA_POS_DOC, addPosDoc.DH_INICIO_POS_DOC, addPosDoc.DH_FIM_POS_DOC ";

        String sql = "";

        if (whereIdTipoSituacao)
            sql += " FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma ";
        else
            sql += " FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma ";

        sql += "    JOIN PPG_COLETA.ADD_POS_DOC addPosDoc ON addPosDoc.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA " +
               "    JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addProgramaIes ON addProgramaIes.ID_ADD_FOTO_PROGRAMA_IES = addPosDoc.ID_ADD_FOTO_PROGRAMA_IES " +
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

        sql += " ORDER BY addPrograma.NM_PROGRAMA, addPrograma.CD_PROGRAMA, addPosDoc.NM_PESSOA_POS_DOC ";

        Query q = getEntityManager().createNativeQuery(select + sql);

        if (whereIdCalendario)
            q.setParameter("idCalendario", idCalendario);

        if (whereIdTipoSituacao)
            q.setParameter("idTipoSituacao", idTipoSituacao);

        if (paginacao != null) {
            Query count = getEntityManager().createNativeQuery("SELECT COUNT(addPrograma.ID_ADD_FOTO_PROGRAMA) " + sql);

            if (whereIdCalendario)
                count.setParameter("idCalendario", idCalendario);

            if (whereIdTipoSituacao)
                count.setParameter("idTipoSituacao", idTipoSituacao);

            paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        List<AddPosDoc> resultado = new ArrayList<>();

        List<Object[]> lista = q.getResultList();
        for (Object[] obj : lista) {
            int i = 0;

            AddPosDoc addPosDoc = new AddPosDoc();
            addPosDoc.getAddPrograma().setId(parseLong(obj[i++]));
            addPosDoc.getAddPrograma().setDataFoto(parseDate(obj[i++]));
            addPosDoc.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
            addPosDoc.getAddPrograma().setNomePrograma(parseString(obj[i++]));
            addPosDoc.getAddPrograma().setNomeAreaAvaliacao(parseString(obj[i++]));

            addPosDoc.getAddProgramaIes().setSiglaIes(parseString(obj[i++]));
            addPosDoc.getAddProgramaIes().setNomeIes(parseString(obj[i++]));

            addPosDoc.getAddPrograma().setCalendario(new CalendarioEvento(parseLong(obj[i++])));
            addPosDoc.getAddPrograma().getCalendario().setDenominacao(parseString(obj[i++]));
            addPosDoc.getAddPrograma().getCalendario().setAnoBase(parseInteger(obj[i++]));

            addPosDoc.setId(parseLong(obj[i++]));
            addPosDoc.setIdPaisNacionalidade(parseLong(obj[i++]));
            addPosDoc.setNomePessoaPosDoc(parseString(obj[i++]));
            addPosDoc.setDataInicioPosDoc(parseDate(obj[i++]));
            addPosDoc.setDataFimPosDoc(parseDate(obj[i++]));

            resultado.add(addPosDoc);
        }

        return resultado;
    }

    public List<AddPosDoc> findByIds(List<Long> idsPosDoc, boolean portalPublico) {
        String sql = " SELECT addPosDoc.ID_ADD_POS_DOC, addPosDoc.NM_PESSOA_POS_DOC, addPosDoc.DH_INICIO_POS_DOC, addPosDoc.DH_FIM_POS_DOC, ";

        if (!portalPublico)
            sql += " addPosDoc.NM_TP_IDENTIFICADOR, addPosDoc.NR_DOCUMENTO, addPosDoc.DT_NASCIMENTO, addPosDoc.NR_ORCID_POS_DOC, ";

        sql += "    addPosDoc.TP_SEXO, addPosDoc.NM_PAIS_NACIONALIDADE, addPosDoc.NM_ABNT, addPosDoc.DS_EMAIL, " +
               "    addPosDoc.NM_PAIS_IES_ORIGEM, addPosDoc.NM_IES_ORIGEM, addPosDoc.NM_GRAU_ACADEMICO, " +
               "    addPosDoc.DT_FIM_TITULACAO, addPosDoc.NM_AREA_CONHECIMENTO_FORMACAO, addPosDoc.NM_PAIS_IES_TITULACAO, addPosDoc.NM_IES_TITULACAO " +
               " FROM PPG_COLETA.ADD_POS_DOC addPosDoc " +
               " WHERE " + SQLUtil.gerarStringIn("addPosDoc.ID_ADD_POS_DOC", idsPosDoc) +
               " ORDER BY addPosDoc.NM_PESSOA_POS_DOC ";

        Query q = getEntityManager().createNativeQuery(sql);

        List<AddPosDoc> resultados = new ArrayList<>();
        List<Object[]> lista = q.getResultList();
        for(Object[] obj : lista) {
            int i = 0;

            AddPosDoc addPosDoc = new AddPosDoc();
            addPosDoc.setId(parseLong(obj[i++]));
            addPosDoc.setNomePessoaPosDoc(parseString(obj[i++]));
            addPosDoc.setDataInicioPosDoc(parseDate(obj[i++]));
            addPosDoc.setDataFimPosDoc(parseDate(obj[i++]));

            if (!portalPublico) {
                addPosDoc.setTipoDocumento(parseString(obj[i++]));
                addPosDoc.setNumeroDocumento(parseString(obj[i++]));
                addPosDoc.setDataNascimento(parseDate(obj[i++]));
                addPosDoc.setNumeroORCid(parseString(obj[i++]));
            }

            addPosDoc.setSexo(parseString(obj[i++]));
            addPosDoc.setNomePaisNacionalidade(parseString(obj[i++]));
            addPosDoc.setAbreviatura(parseString(obj[i++]));
            addPosDoc.setEmail(parseString(obj[i++]));
            addPosDoc.setPaisIesOrigem(parseString(obj[i++]));
            addPosDoc.setNomeIesOrigem(parseString(obj[i++]));
            addPosDoc.setNmGrauAcademico(parseString(obj[i++]));
            addPosDoc.setDataFimTitulacao(parseDate(obj[i++]));
            addPosDoc.setNomeAreaFormacao(parseString(obj[i++]));
            addPosDoc.setPaisIesTitulacao(parseString(obj[i++]));
            addPosDoc.setNomeIesTitulacao(parseString(obj[i++]));

            resultados.add(addPosDoc);
        }


        return resultados;
    }
    
    public Map<Long, AddPosDoc> findParticipacoesPosDocByPessoaPrograma(long idPrograma, long idPessoa){
		
		String sql = 	" SELECT posdoc.ID_POS_DOC, posdoc.DH_INICIO_POS_DOC, posdoc.DH_FIM_POS_DOC " + 
						" FROM PPG_COLETA.ADD_POS_DOC posdoc " + 
						" JOIN PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT foto ON foto.ID_ADD_FOTO_PROGRAMA = posdoc.ID_ADD_FOTO_PROGRAMA " + 
						" JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON foto.ID_CALENDARIO_EVENTO = calendario.ID_CALENDARIO_EVENTO " + 
						" WHERE posdoc.ID_PESSOA_POS_DOC = :idPessoa " + 
						" AND foto.TP_SITUACAO = :sitHomologadaProReitor " + 
						" AND (foto.ID_PROGRAMA = :idPrograma OR :idPrograma = 0) " + 
						" ORDER BY calendario.AN_BASE DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("sitHomologadaProReitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		List<Object[]> lista = q.getResultList();
		Map<Long, AddPosDoc> mapa = new HashMap<>();
		
		for (Object[] obj: lista) {
			
			int i = 0;
			
			long idPosDoc = parseLong(obj[i++]);
			if (!mapa.containsKey(idPosDoc)) {
				AddPosDoc addPosDoc = new AddPosDoc();
				addPosDoc.setDataInicioPosDoc(parseDate(obj[i++]));
				addPosDoc.setDataFimPosDoc(parseDate(obj[i++]));
				
				mapa.put(idPosDoc, addPosDoc);
			}
			
		}
		
		return mapa;
	}
}