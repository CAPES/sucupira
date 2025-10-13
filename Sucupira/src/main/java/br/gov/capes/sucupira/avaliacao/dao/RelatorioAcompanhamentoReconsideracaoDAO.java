package br.gov.capes.sucupira.avaliacao.dao;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dto. RelatorioAcompanhamentoReconsideracaoDTO;
import br.gov.capes.sucupira.avaliacao.helper.ParecerCtcHelper;
import br.gov.capes.sucupira.avaliacao.helper.ParecerDto;

public class RelatorioAcompanhamentoReconsideracaoDAO extends GenericDao {

    //protected T obj;

    private ParecerDto primeiroParecer;
    private ParecerDto segundoParecer;
    private ParecerDto finalParecer;


    public List< RelatorioAcompanhamentoReconsideracaoDTO> findFichasRelatorioReconsidracao(Long idIes, Long idPrograma, Long idModalidade,  List<Long> listaAreas, Long idPeriodo, Long idSituacaoFicha) throws IOException {

        boolean whereIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;
        boolean whereCodigoNomePrograma = ValidatorUtil.isNotEmpty(idPrograma) ? true : false;
        boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade) ? true : false;
        boolean whereArea = ValidatorUtil.isNotEmpty(listaAreas) ? true : false;
        boolean wherePeriodo = ValidatorUtil.isNotEmpty(idPeriodo) ? true : false;
        boolean whereStFicha = ValidatorUtil.isNotEmpty(idSituacaoFicha) ? true : false;


 
        String sql = "SELECT programa.CD_PROGRAMA_PPG,\n" +
                "         programa.NM_PROGRAMA,\n" +
                "         CASE dadospreenchimento.idperiodo WHEN 15 THEN 'SIM'\n" +
                "                 ELSE 'NÃO'\n" +
                "         END AS PROF,\n" +
                "         ies.id_instituicao_ensino AS ID_IES,\n" +
                "         ies.CD_INSTITUICAO_CAPES AS CD_IES, \n" +
                "         ies.SG_INSTITUICAO_ENSINO AS SIGLA_IES,\n" +
                "         pessoaies.nm_pessoa AS NM_IES,\n" +
                "         dadospreenchimento.idareaavaliacao AS ID_AREA_AVALIACAO,\n" +
                "         dadospreenchimento.nm_area_avaliacao AS NM_AREA_AVALIACAO,  \n" +
                "         dadospreenchimento.CD_COLEGIO,\n" +
                "         dadospreenchimento.NM_COLEGIO,\n" +
                "         modalidade.NM_PROGRAMA_MODALIDADE AS MODALIDADE_PPG,         \n" +
                "         CASE WHEN ( SELECT COUNT(1) \n" +
                "                       FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pie \n" +
                "                      WHERE pie.ID_PROGRAMA = programaies.ID_PROGRAMA\n" +
                "                   ) > 1 THEN 'SIM'\n" +
                "                   ELSE 'NÃO'\n" +
                "         END AS FORMA_ASSOCIATIVA,\n" +
                "         tpsituacaoficha.ds_tp_situacao_ficha_preenchid AS SITUACAO_FICHA,\n" +
                "         preenchimento.VL_NOTA_MESTRADO AS NOTA_DA_COMISSAO_AVALIACAO,\n" +
                "         preenchimento.VL_NOTA_CTC AS NOTA_CTC_AVALIACAO,\n" +
                "         reconsideracao.VL_NOTA_MESTRADO AS NOTA_DA_COMISSAO_RECONSIDERACAO,\n" +
                "         reconsideracao.VL_NOTA_MESTRADO_CTC AS NOTA_CTC_RECONSIDERACAO, \n " +
                "         reconsideracao.TX_JUSTIFICATIVA_CTC,\n" +
                "         consultor1.NM_PESSOA AS NM_CONSULTOR_1,\n" +
                "         consultor2.NM_PESSOA AS NM_CONSULTOR_2,\n" +
                "         consultorFinal.NM_PESSOA AS NM_CONSULTOR_FINAL       \n" +
                "FROM (\n" +
                "SELECT area.id_area_avaliacao AS idareaavaliacao,\n" +
                "        area.nm_area_avaliacao,\n" +
                "        colegio.CD_COLEGIO , colegio.NM_COLEGIO ,\n" +
                "        modalidade.id_programa_modalidade AS idmodalidade,\n" +
                "        periodo.id_tp_avaliacao AS idtpavaliacao,\n" +
                "        periodo.id_periodo_avaliacao AS idperiodo,\n" +
                "        periodo.NM_PERIODO_AVALIACAO AS nmperiodo, \n" +
                "        etapa.id_etapa_avaliacao AS idetapa,\n" +
                "        etapa.NM_ETAPA_AVALIACAO AS nmetapa,\n" +
                "        ficha.id_ficha_avaliacao AS idficha,\n" +
                "        fichaarea.id_ficha_area_avaliacao AS idfichaarea,\n" +
                "        situacao.tp_sit_ficha_area_avaliacao AS idsituacaoficha,\n" +
                "        situacao.DS_USUARIO_ULTIMA_ALTERACAO  \n" +
                " FROM ppg_avaliacao.ficha_area_avaliacao fichaarea\n" +
                " JOIN ppg_avaliacao.situacao_ficha_area_avaliacao situacao ON situacao.id_sit_ficha_area_avaliacao = fichaarea.id_sit_ficha_area_avaliacao\n" +
                " JOIN ppg_avaliacao.ficha_avaliacao ficha ON ficha.id_ficha_avaliacao = fichaarea.id_ficha_avaliacao\n" +
                " JOIN ppg_gestao.programa_modalidade modalidade ON modalidade.id_programa_modalidade = ficha.id_programa_modalidade\n" +
                " JOIN ppg_avaliacao.etapa_avaliacao etapa ON etapa.id_etapa_avaliacao = ficha.id_etapa_avaliacao\n" +
                " JOIN ppg_avaliacao.periodo_avaliacao periodo ON periodo.id_periodo_avaliacao = etapa.id_periodo_avaliacao\n" +
                " JOIN corporativo.area_avaliacao area ON area.id_area_avaliacao = fichaarea.id_area_avaliacao\n" +
                " LEFT JOIN CORPORATIVO.COLEGIO_AREA_AVALIACAO colegioAv ON colegioAv.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO \n" +
                " LEFT JOIN CORPORATIVO.COLEGIO colegio ON colegio.ID_COLEGIO = colegioAv.ID_COLEGIO \n" +
                ") dadospreenchimento\n" +
                "JOIN ppg_avaliacao.avaliacao_programa avaliacao ON avaliacao.id_periodo_avaliacao = dadospreenchimento.idperiodo\n" +
                "JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA stAvaliacao ON stAvaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA \n" +
                "JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpStAvaliacao ON tpStAvaliacao.ID_TP_SITUACAO_AVAL_PROG = stAvaliacao.ID_TP_SITUACAO_AVAL_PROG \n" +
                "JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = avaliacao.id_programa AND programa.id_programa_modalidade = dadospreenchimento.idmodalidade\n" +
                "JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacaoPPG ON situacaoPPG.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL\n" +
                "JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tpsit ON tpsit.ID_TP_SITUACAO_CURSO_PROGRAMA = situacaoPPG.ID_TP_SITUACAO_PROGRAMA\n" +
                "JOIN PPG_GESTAO.programa_modalidade modalidade ON modalidade.id_programa_modalidade = programa.id_programa_modalidade\n" +
                "JOIN corporativo.area_conhecimento areaconhecimento ON areaconhecimento.id_area_conhecimento = programa.id_area_conhecimento_atual \n" +
                "AND areaconhecimento.id_area_avaliacao = dadospreenchimento.idareaavaliacao\n" +
                "JOIN ppg_avaliacao.situacao_avaliacao_programa situacaoavaliacao ON situacaoavaliacao.id_situacao_avaliacao_programa = avaliacao.id_situacao_avaliacao_programa\n" +
                "JOIN ppg_avaliacao.tp_situacao_avaliacao_programa tpsituacaoavaliacao ON tpsituacaoavaliacao.id_tp_situacao_aval_prog = situacaoavaliacao.id_tp_situacao_aval_prog\n" +
                "JOIN ppg_gestao.programa_instituicao_ensino programaies ON programaies.id_programa = programa.id_programa\n" +
                "JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = programaies.id_instituicao_ensino\n" +
                "JOIN corporativo.pessoa pessoaies ON pessoaies.id_pessoa = ies.id_instituicao_ensino\n" +
                "JOIN ppg_avaliacao.ficha_avaliacao_programa fichaprograma ON fichaprograma.id_programa = avaliacao.id_programa\n" +
                "JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON preenchimento.id_ficha_area_avaliacao = dadospreenchimento.idfichaarea\n" +
                "AND preenchimento.id_ficha_avaliacao_preenchida = fichaprograma.id_ficha_avaliacao_preenchida\n" +
                "JOIN ppg_avaliacao.reconsideracao reconsideracao ON reconsideracao.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida\n" +
                "LEFT JOIN ppg_avaliacao.situacao_ficha_preenchida situacaoficha ON situacaoficha.id_situacao_ficha_preenchida = preenchimento.id_situacao_ficha_preenchida\n" +
                "LEFT JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tpsituacaoficha ON tpsituacaoficha.id_tp_situacao_ficha_preenchid = situacaoficha.id_tp_situacao_ficha_preench\n" +
                "LEFT JOIN ppg_avaliacao.reconsideracao reconsideracao ON reconsideracao.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida\n" +
                "LEFT JOIN CORPORATIVO.PESSOA consultor1 ON consultor1.ID_PESSOA = TO_NUMBER(SUBSTR(reconsideracao.TX_JUSTIFICATIVA_CTC,INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":')+10, INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, '\"parecerFinal\":')-(INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":')+11)))\n" +
                "LEFT JOIN CORPORATIVO.PESSOA consultor2 ON consultor2.ID_PESSOA = TO_NUMBER(SUBSTR(reconsideracao.TX_JUSTIFICATIVA_CTC,INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":',1,2)+10, INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, '\"parecerFinal\":',1,2)-(INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":',1,2)+11)))\n" +
                "LEFT JOIN CORPORATIVO.PESSOA consultorFinal ON consultorFinal.ID_PESSOA = TO_NUMBER(SUBSTR(reconsideracao.TX_JUSTIFICATIVA_CTC,INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":',1,3)+10, INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, '\"parecerFinal\":',1,3)-(INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":',1,3)+11))) " +
                "JOIN (\n" +
                "  SELECT distinct(c.id_area_avaliacao), \n" +
                "        c.nm_area_avaliacao,\n" +
                "                 coordenador.nm_pessoa AS nm_coordenador,\n" +
                "        adjunto.nm_pessoa AS nm_coordenador_adjunto,\n" +
                "                 profissional.nm_pessoa AS nm_coordenador_profissional\n" +
                "         FROM corporativo.area_avaliacao c  \n" +
                "               JOIN corporativo.pessoa coordenador ON coordenador.id_pessoa = c.id_pessoa_coordenador    \n" +
                "               LEFT JOIN corporativo.pessoa adjunto ON adjunto.id_pessoa = c.id_pessoa_adjunto  \n" +
                "               LEFT JOIN corporativo.pessoa profissional ON profissional.id_pessoa = c.id_pessoa_adjunto_profis  \n" +
                "               JOIN corporativo.papel_pessoa ppCoordenador ON ppCoordenador.id_pessoa = c.id_pessoa_coordenador AND ppCoordenador.id_tipo_papel =   18\n" +
                "               JOIN corporativo.relacionamento_pessoa relacionamento ON relacionamento.id_sub_papel = ppCoordenador.id_papel_pessoa AND relacionamento.id_tipo_relacionamento =  12\n" +
                "               JOIN corporativo.relacionamento_ocorrencia relOcorrencia ON  (relacionamento.id_relacionamento = relOcorrencia.id_relacionamento \n" +
                "                   AND relOcorrencia.dt_fim_relacionamento IS NULL)  \n" +
                "               LEFT JOIN corporativo.papel_pessoa ppIes ON ppIes.id_papel_pessoa = relacionamento.id_super_papel  \n" +
                "               LEFT JOIN corporativo.pessoa pessoaIes ON pessoaIes.id_pessoa = ppIes.id_pessoa  \n" +
                "               LEFT JOIN CORPORATIVO.instituicao_ensino ies ON ies.ID_INSTITUICAO_ENSINO = pessoaIes.id_pessoa  \n" +
                "               LEFT JOIN corporativo.pessoa pessoaAdj ON pessoaAdj.id_pessoa = c.id_pessoa_adjunto  \n" +
                "               LEFT JOIN CORPORATIVO.papel_pessoa ppAdj ON ppAdj.id_pessoa = pessoaAdj.id_pessoa AND ppAdj.id_tipo_papel =   18\n" +
                "               LEFT JOIN CORPORATIVO.relacionamento_pessoa relPessoaAdj ON relpessoaAdj.id_sub_papel =  ppAdj.id_papel_pessoa AND relpessoaAdj.id_tipo_relacionamento =   12\n" +
                "               LEFT JOIN CORPORATIVO.papel_pessoa ppIesAdj ON ppIesAdj.id_papel_pessoa = relpessoaAdj.id_super_papel  \n" +
                "               LEFT JOIN corporativo.pessoa pessoaIesAdj ON pessoaIesAdj.id_pessoa = ppIesAdj.id_pessoa \n" +
                "               LEFT JOIN CORPORATIVO.instituicao_ensino iesAdj ON iesAdj.ID_INSTITUICAO_ENSINO = pessoaIesAdj.id_pessoa  \n" +
                "               LEFT JOIN corporativo.coordenacao_area coordenacao ON coordenacao.id_area_avaliacao = c.id_area_avaliacao  \n" +
                ") coordenadores ON coordenadores.id_area_avaliacao = dadospreenchimento.idareaavaliacao\n" +
                "WHERE programaies.in_ies_principal = 1 \n";

        String orderBy = " ORDER BY programa.ID_PROGRAMA";

        if (whereIes)
            sql +=  " AND IES.ID_INSTITUICAO_ENSINO = :idIes ";

        if (whereCodigoNomePrograma)
            sql += 	 " AND ( programa.ID_PROGRAMA = :idPrograma  )  ";

        if (whereModalidade)
            sql +=  " AND MODALIDADE.ID_PROGRAMA_MODALIDADE = :idModalidade ";

        if (whereArea)
            sql +=  " AND  " + SQLUtil.gerarStringIn( "dadospreenchimento.idareaavaliacao", listaAreas);

        if (wherePeriodo)
            sql +=  " AND  dadospreenchimento.idperiodo = :idPeriodo ";



        if (whereStFicha) {
            sql +=  " AND tipoSituacaoPreenchimento.ID_TP_SITUACAO_FICHA_PREENCHID = :idStFicha ";

            if (idSituacaoFicha == TipoSituacaoFichaPreenchida.NAO_PREENCHIDA)
                sql +=  " OR tipoSituacaoPreenchimento.ID_TP_SITUACAO_FICHA_PREENCHID IS NULL  ";
        }


        Query q = getEntityManager().createNativeQuery(sql + orderBy);

        if (whereIes)
            q.setParameter( "idIes", idIes);

        if (whereCodigoNomePrograma)
            q.setParameter( "idPrograma",  idPrograma);

        if (whereModalidade)
            q.setParameter( "idModalidade", idModalidade);

        if (wherePeriodo)
            q.setParameter( "idPeriodo", idPeriodo);



        if (whereStFicha)
            q.setParameter( "idStFicha", idSituacaoFicha);


        List< RelatorioAcompanhamentoReconsideracaoDTO> listaAcompanhamento = new ArrayList<>();

        @SuppressWarnings( "unchecked")
        List<Object[]> lista = q.getResultList();

        for (Object[] obj : lista) {
            int i = 0;
             RelatorioAcompanhamentoReconsideracaoDTO r = new  RelatorioAcompanhamentoReconsideracaoDTO();


            r.setCdPrograma(parseString(obj[i++]));
            r.setNmPrograma(parseString(obj[i++]));
            r.setProf(parseString(obj[i++]));
            r.setIdIes(parseLong(obj[i++]));
            r.setCdIes(parseString(obj[i++]));
            r.setSiglaIes(parseString(obj[i++]));
            r.setNmIes(parseString(obj[i++]));
            r.setIdAreaAvaliacao(parseLong(obj[i++]));
            r.setNmAreaAvaliacao(parseString(obj[i++]));
            r.setCdColegio(parseString(obj[i++]));
            r.setNmColegio(parseString(obj[i++]));
            r.setModalidadePPG(parseString(obj[i++]));
            r.setFormaAssociativa(parseString(obj[i++]));
            r.setSituacaoFicha(parseString(obj[i++]));
            r.setNotaDaComissaoAvaliacao(parseLong(obj[i++]));
            r.setNotaCTCAvaliacao(parseLong(obj[i++]));
            r.setNotaComissaoReconsideracao(parseLong(obj[i++]));
            r.setNotaCTCReconsideracao(parseLong(obj[i++]));
            r.setTxJustificativaCTC(parseString(obj[i++]));
            r.setNmConsultor1(parseString(obj[i++]));
            r.setNmConsultor2(parseString(obj[i++]));
            r.setNmConsultorFinal(parseString(obj[i++]));

            r = deserealizarParecerCtc(r);
            listaAcompanhamento.add(r);


        }

        return listaAcompanhamento;
    }

    /**
     * Inicializa os objetos
     */
    public void reset(){

        primeiroParecer = new ParecerDto(ParecerCtcHelper.ORDEM_PRIMEIRO_PARECER);
        primeiroParecer.setParecerFinal(false);
        segundoParecer = new ParecerDto(ParecerCtcHelper.ORDEM_SEGUNDO_PARECER);
        segundoParecer.setParecerFinal(false);
        finalParecer = new ParecerDto(ParecerCtcHelper.ORDEM_PARECER_FINAL);
        finalParecer.setParecerFinal(true);

    }

    public  RelatorioAcompanhamentoReconsideracaoDTO deserealizarParecerCtc( RelatorioAcompanhamentoReconsideracaoDTO obj) throws IOException {
        reset();
        if (ParecerCtcHelper.isConjuntoPareceres(obj.getTxJustificativaCTC())) {
            List<ParecerDto> pareceres = ParecerCtcHelper.parseObjeto(obj.getTxJustificativaCTC());
            for (ParecerDto parecer : pareceres) {
                if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_PRIMEIRO_PARECER) {
                    obj.setParecer1(parecer.getTexto());
                    obj.setAprovado1(parecer.isAprovacaoMestrado() ? "Sim" : "Não");
                    obj.setNota1(parecer.getNotaMestrado());
                    primeiroParecer = parecer;
                } else if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_SEGUNDO_PARECER) {
                    obj.setParecer2(parecer.getTexto());
                    obj.setAprovado2(parecer.isAprovacaoMestrado() ? "Sim" : "Não");
                    obj.setNota2(parecer.getNotaMestrado());
                    segundoParecer = parecer;
                } else if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_PARECER_FINAL && parecer.isParecerFinal()) {
                    obj.setParecerFinal(parecer.getTexto());
                    obj.setAprovadoFinal(parecer.isAprovacaoMestrado() ? "Sim" : "Não");
                    obj.setNotaFinal(parecer.getNotaMestrado());
                    finalParecer = parecer;
                }
            }

        }
        return obj;
    }


}
