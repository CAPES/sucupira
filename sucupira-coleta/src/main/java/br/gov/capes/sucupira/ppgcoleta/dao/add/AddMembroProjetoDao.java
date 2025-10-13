package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCategoriaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddEgresso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMembroProjeto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPosDoc;

/**
 * Responsável por executar consultas em membros de projetos na foto
 * @author Jusabe Samuel
 *
 */
public class AddMembroProjetoDao extends GenericDao{

    private static final long serialVersionUID = 4465315584691093967L;

    /**
     * Retorna os membros de um projeto pelo contexto
     * @param idAddContexto
     * @return
     */
    public List<AddMembroProjeto> findByContexto(long idAddContexto){

        String sql = 	" SELECT DISTINCT membro.ID_ADD_MEMBRO_PROJETO, membro.IN_RESPONSAVEL_PROJETO, " +
                " membro.dt_inicio, membro.dt_fim, membro.ID_ADD_CONTEXTO, " +
                " COALESCE(membro.ID_ADD_DISCENTE, 0), discente.nm_discente, discente.NM_GRAU_ACADEMICO as grauDiscente, " +
                " COALESCE(membro.ID_ADD_DOCENTE, 0), docente.nm_docente, categoriaDocente.NM_CATEGORIA_DOCENTE," +
                " COALESCE(membro.ID_ADD_PARTICIPANTE_EXTERNO, 0), participante.nm_participante_externo, " +
                " COALESCE(membro.ID_ADD_POS_DOC, 0), posDoc.NM_PESSOA_POS_DOC, " +
                " COALESCE(membro.ID_ADD_EGRESSO, 0), egresso.nm_pessoa as nomeEgresso, egresso.NM_GRAU_ACADEMICO as grauEgresso," +
                " COALESCE(discente.nm_discente, COALESCE(docente.nm_docente, COALESCE(participante.nm_participante_externo, posDoc.NM_PESSOA_POS_DOC, egresso.nm_pessoa))) AS nm_pessoa " +

                " FROM ppg_coleta.add_membro_projeto membro " +
                " LEFT JOIN ppg_coleta.add_discente discente ON discente.id_add_discente = membro.id_add_discente " +
                " LEFT JOIN ppg_coleta.add_docente docente ON docente.id_add_docente = membro.id_add_docente " +
                " LEFT JOIN ppg_coleta.ADD_CATEGORIA_DOCENTE categoriaDocente ON categoriaDocente.ID_ADD_DOCENTE = membro.ID_ADD_DOCENTE " +
                " AND (  " +
                " ((membro.DT_INICIO >= categoriaDocente.DT_INICIO AND (membro.DT_INICIO <= categoriaDocente.DT_FIM OR categoriaDocente.DT_FIM is null))   " +
                " OR (membro.DT_INICIO <= categoriaDocente.DT_INICIO AND (membro.DT_FIM >= categoriaDocente.DT_INICIO OR membro.DT_FIM is null))  " +
                " OR (membro.DT_FIM >= categoriaDocente.DT_INICIO AND (membro.DT_FIM <= categoriaDocente.DT_FIM OR categoriaDocente.DT_FIM is null))  " +
                " OR (membro.DT_INICIO <= categoriaDocente.DT_INICIO AND (membro.DT_FIM is null AND categoriaDocente.DT_FIM is null))   " +
                " ))" +
                " LEFT JOIN ppg_coleta.add_participante_externo participante ON participante.ID_ADD_PARTICIPANTE_EXTERNO = membro.ID_ADD_PARTICIPANTE_EXTERNO " +
                " LEFT JOIN PPG_COLETA.ADD_POS_DOC posDoc ON posDoc.ID_ADD_POS_DOC = membro.ID_ADD_POS_DOC " +
                " LEFT JOIN PPG_COLETA.ADD_EGRESSO egresso ON egresso.ID_ADD_EGRESSO = membro.ID_ADD_EGRESSO " +

                " WHERE membro.id_add_contexto = :idAddContexto " +
                " ORDER BY COALESCE(discente.nm_discente, COALESCE(docente.nm_docente, participante.nm_participante_externo)) ";

        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("idAddContexto", idAddContexto);

        List<AddMembroProjeto> membros = new ArrayList<AddMembroProjeto>();

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();
        for(Object[] obj : lista){
            int i = 0;

            AddMembroProjeto m = new AddMembroProjeto();
            m.setId(((BigDecimal)obj[i++]).longValue());
            m.setResponsavelProjeto(((BigDecimal)obj[i++]).longValue() == 1);
            m.setDataInicio((Date)obj[i++]);
            m.setDataFim((Date)obj[i++]);
            m.setAddContexto(new AddContexto(((BigDecimal)obj[i++]).longValue()));
            m.setAddDiscente(new AddDiscente(((BigDecimal)obj[i++]).longValue()));
            m.getAddDiscente().setNome((String)obj[i++]);
            m.getAddDiscente().setNmGrauAcademico((String)obj[i++]);

            m.setAddDocente(new AddDocente(((BigDecimal)obj[i++]).longValue()));
            m.getAddDocente().setNome((String)obj[i++]);


            AddCategoriaDocente categoriaDocente = new AddCategoriaDocente();
            categoriaDocente.setDenominacao(parseString(obj[i++]));

            boolean docenteJaAdicionado = false;
            if(m.getAddDocente().getId() > 0) {
                for(AddMembroProjeto add : membros) {
                    if(add.getAddDocente().getId() == m.getAddDocente().getId()) {
                        add.getAddDocente().getCategorias().add(categoriaDocente);
                        docenteJaAdicionado = true;
                        break;
                    }
                }
            }

            if(!docenteJaAdicionado) {
                m.getAddDocente().setCategorias(new ArrayList<AddCategoriaDocente>());
                m.getAddDocente().getCategorias().add(categoriaDocente);


                m.setAddParticipante(new AddParticipanteExterno(((BigDecimal)obj[i++]).longValue()));
                m.getAddParticipante().setNome((String)obj[i++]);
                m.setAddPosDoc(new AddPosDoc(parseLong(obj[i++])));
                m.getAddPosDoc().setNomePessoaPosDoc(parseString(obj[i++]));

                m.setAddEgresso(new AddEgresso());
                m.getAddEgresso().setId(parseLong(obj[i++]));
                m.getAddEgresso().setNome(parseString(obj[i++]));
                m.getAddEgresso().setNmGrauAcademico(parseString(obj[i++]));

                membros.add(m);
            }
        }

        return membros;
    }

    /**
     * Preenche os membros de projeto da lista de projetos passada
     * @param projetos
     */
    public void fillMembroProjeto(List<AddContexto> projetos){

        String sql = " SELECT DISTINCT addMembro.id_add_contexto, " +
                " addMembro.id_add_membro_projeto, addMembro.in_responsavel_projeto, " +
                " addMembro.DT_INICIO as dt_inicio_membro, addMembro.DT_FIM as dt_fim_membro, " +
                " addDocente.id_add_docente, addDocente.NM_DOCENTE, addDocente.NR_DOCUMENTO_DOCENTE, addDocente.NR_ORCID_DOCENTE, " +
                " addParticipante.id_add_participante_externo, addParticipante.nm_participante_externo, addParticipante.nr_documento, addParticipante.NR_ORCID_PARTICIPANTE_EXTERNO, " +
                " addPosDoc.ID_ADD_POS_DOC, addPosDoc.NM_PESSOA_POS_DOC, " +
                " addPosDoc.NR_DOCUMENTO AS NR_DOCUMENTO_POS_DOC, addPosDoc.NR_ORCID_POS_DOC,  " +
                " addEgresso.ID_ADD_EGRESSO, addEgresso.nm_pessoa as nm_egresso, addEgresso.NR_DOCUMENTO as documento_egresso, " +
                " addDiscente.id_add_discente, addDiscente.nm_discente, addDiscente.NR_DOCUMENTO_DISCENTE, addDiscente.NM_GRAU_ACADEMICO, addDiscente.NR_ORCID_DISCENTE, categoriaDocente.NM_CATEGORIA_DOCENTE " +

                " FROM ppg_coleta.add_membro_projeto addMembro " +
                " LEFT JOIN ppg_coleta.add_docente addDocente ON addDocente.id_add_docente = addMembro.id_add_docente " +

                // JOIN CATEGORIA DOCENTE
                " LEFT JOIN ppg_coleta.ADD_CATEGORIA_DOCENTE categoriaDocente ON categoriaDocente.ID_ADD_DOCENTE = addDocente.ID_ADD_DOCENTE " +
                " AND (  " +
                " ((addMembro.DT_INICIO >= categoriaDocente.DT_INICIO AND (addMembro.DT_INICIO <= categoriaDocente.DT_FIM OR categoriaDocente.DT_FIM is null))   " +
                " OR (addMembro.DT_INICIO <= categoriaDocente.DT_INICIO AND (addMembro.DT_FIM >= categoriaDocente.DT_INICIO OR addMembro.DT_FIM is null))  " +
                " OR (addMembro.DT_FIM >= categoriaDocente.DT_INICIO AND (addMembro.DT_FIM <= categoriaDocente.DT_FIM OR categoriaDocente.DT_FIM is null))  " +
                " OR (addMembro.DT_INICIO <= categoriaDocente.DT_INICIO AND (addMembro.DT_FIM is null AND categoriaDocente.DT_FIM is null))   " +
                " ))" +
                " LEFT JOIN ppg_coleta.add_participante_externo addParticipante ON addParticipante.id_add_participante_externo = addMembro.id_add_participante_externo " +
                " LEFT JOIN PPG_COLETA.ADD_POS_DOC addPosDoc ON addPosDoc.ID_ADD_POS_DOC = addMembro.ID_ADD_POS_DOC " +
                " LEFT JOIN ppg_coleta.add_discente addDiscente ON addDiscente.id_add_discente = addMembro.id_add_discente " +

                " LEFT JOIN PPG_COLETA.ADD_EGRESSO addEgresso ON addEgresso.ID_ADD_EGRESSO = addMembro.ID_ADD_EGRESSO " +


                " WHERE " + SQLUtil.gerarStringInPersistDB("addMembro.id_add_contexto", projetos) +
                " ORDER BY addMembro.id_add_contexto, addDocente.NM_DOCENTE, addParticipante.nm_participante_externo, addDiscente.nm_discente ";

        Query q = getEntityManager().createNativeQuery(sql);

        HashMap<Long, List<AddMembroProjeto>> mapMembros = new HashMap<Long, List<AddMembroProjeto>>();

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();
        for(Object[] obj: lista){
            int i = 0;

            long idAddContexto = parseLong(obj[i++]);

            AddMembroProjeto membro = new AddMembroProjeto();
            membro.setId(parseLong(obj[i++]));
            membro.setResponsavelProjeto(parseBoolean(obj[i++]));
            membro.setDataInicio(parseDate(obj[i++]));
            membro.setDataFim(parseDate(obj[i++]));

            membro.setAddDocente(new AddDocente(parseLong(obj[i++])));
            membro.getAddDocente().setNome(parseString(obj[i++]));
            membro.getAddDocente().setNumeroDocumento(parseString(obj[i++]));
            membro.getAddDocente().setNumeroORCid(parseString(obj[i++]));


            membro.setAddParticipante(new AddParticipanteExterno(parseLong(obj[i++])));
            membro.getAddParticipante().setNome(parseString(obj[i++]));
            membro.getAddParticipante().setNumeroDocumento(parseString(obj[i++]));
            membro.getAddParticipante().setNumeroORCid(parseString(obj[i++]));

            membro.setAddPosDoc(new AddPosDoc(parseLong(obj[i++])));
            membro.getAddPosDoc().setNomePessoaPosDoc(parseString(obj[i++]));
            membro.getAddPosDoc().setNumeroDocumento(parseString(obj[i++]));
            membro.getAddPosDoc().setNumeroORCid(parseString(obj[i++]));

            membro.setAddEgresso(new AddEgresso());
            membro.getAddEgresso().setId(parseLong(obj[i++]));
            membro.getAddEgresso().setNome(parseString(obj[i++]));
            membro.getAddEgresso().setNumeroDocumento(parseString(obj[i++]));


            membro.setAddDiscente(new AddDiscente(parseLong(obj[i++])));
            membro.getAddDiscente().setNome(parseString(obj[i++]));
            membro.getAddDiscente().setNumeroDocumento(parseString(obj[i++]));
            membro.getAddDiscente().setNmGrauAcademico(parseString(obj[i++]));
            membro.getAddDiscente().setNumeroORCid(parseString(obj[i++]));


            AddCategoriaDocente categoriaDocente = new AddCategoriaDocente();
            categoriaDocente.setDenominacao(parseString(obj[i++]));
            List<AddCategoriaDocente> list = new ArrayList<>();
            list.add(categoriaDocente);
            membro.getAddDocente().setCategorias(list);
            
            if(!mapMembros.containsKey(idAddContexto))
                mapMembros.put(idAddContexto, new ArrayList<AddMembroProjeto>());

            List<AddMembroProjeto> listaMembros = mapMembros.get(idAddContexto);
            if(!listaMembros.contains(membro))
                listaMembros.add(membro);
        }

        for(AddContexto p : projetos)
            p.setAddMembros(mapMembros.get(p.getId()));
    }

}
