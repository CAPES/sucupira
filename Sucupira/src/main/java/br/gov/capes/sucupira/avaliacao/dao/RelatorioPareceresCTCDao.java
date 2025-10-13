package br.gov.capes.sucupira.avaliacao.dao;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.avaliacao.dto.RelatorioPareceresCTCDTO;
import br.gov.capes.sucupira.avaliacao.helper.ParecerCtcHelper;
import br.gov.capes.sucupira.avaliacao.helper.ParecerDto;

public class RelatorioPareceresCTCDao extends GenericDao {
	

	private static final long serialVersionUID = -5357293780300907142L;

	public List<RelatorioPareceresCTCDTO> findGeral(long idIes, long idPrograma, long idModalidade, List<Long> idsAreas, long idPeriodo, long idEtapa, long idSituacaoFicha) {
		
		String sql = "SELECT ppg.CD_PROGRAMA_PPG,  " +
				"        ppg.NM_PROGRAMA, " + 
				"		 proposta.NR_SOLICITACAO, " +
				" 		 proposta.AN_SOLICITACAO, " +
				" 		 grau.ID_GRAU_ACADEMICO, " +
				"        ies.SG_INSTITUICAO_ENSINO AS SIGLA_IES, " + 
				"        pessoaies.nm_pessoa AS NM_IES, " + 
				"        colegio.NM_COLEGIO, " + 
				"        avProposta.NM_AREA_AVALIACAO AS NM_AREA_AVALIACAO,  " + 
				"        modalidadePpg.NM_PROGRAMA_MODALIDADE, " + 
				"        etapa.NM_ETAPA_AVALIACAO, " +
				"                CASE WHEN ( SELECT COUNT(1)  " + 
				"                      FROM PPG_PCN.PROP_PROGRAMA_IES propIes    " + 
				"                     WHERE propIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " + 
				"                  ) > 1 THEN 'SIM' " + 
				"                  ELSE 'NÃO' " + 
				"        END AS FORMA_ASSOCIATIVA,   " + 
				"        tpsituacaoficha.ds_tp_situacao_ficha_preenchid AS SITUACAO_FICHA,  " +
				"        preenchimento.TX_JUSTIFICATIVA_CTC, " +
				" 		 consultor1.NM_PESSOA AS NM_CONSULTOR_1, " + 
				"        consultor2.NM_PESSOA AS NM_CONSULTOR_2, " + 
				"        consultorFinal.NM_PESSOA AS NM_CONSULTOR_FINAL " +
				"  FROM PPG_PCN.PROP_PROGRAMA proposta " +
				"  JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA propClientela  ON propClientela.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA   " + 
				"  JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela  ON clientela.ID_CONTEXTO_AVALIACAO = propClientela.ID_CONTEXTO_AVALIACAO    " + 
				"  JOIN CORPORATIVO.AREA_AVALIACAO avProposta ON avProposta.ID_AREA_AVALIACAO = proposta.ID_AREA_AVALIACAO " + 
				"  JOIN PPG_PCN.PROP_CURSO propCurso ON propCurso.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " + 
				"  JOIN CORPORATIVO.grau_academico grau ON grau.ID_grau_academico = propCurso.ID_grau_academico   " + 
				"  LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fap ON proposta.ID_PROP_PROGRAMA = fap.ID_PROP_PROGRAMA  " + 
				"  JOIN CORPORATIVO.MODALIDADE_ENSINO modalidade ON modalidade.ID_MODALIDADE_ENSINO = proposta.ID_MODALIDADE_ENSINO  " + 
				"  LEFT JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidadePpg ON modalidadePpg.ID_PROGRAMA_MODALIDADE = proposta.ID_PROGRAMA_MODALIDADE " + 
				"  JOIN PPG_PCN.PROP_SITUACAO propostaSit ON propostaSit.ID_PROP_SITUACAO = proposta.ID_PROP_SITUACAO  " + 
				"  JOIN PPG_PCN.PROP_TP_SITUACAO tpPropostaSit ON tpPropostaSit.ID_PROP_TP_SITUACAO = propostaSit.ID_PROP_TP_SITUACAO  " + 
				"  JOIN PPG_PCN.PROP_PROGRAMA_IES propostaIes ON propostaIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA  " + 
				"  JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propostaIes.ID_INSTITUICAO_ENSINO  " + 
				"  JOIN CORPORATIVO.PESSOA pessoaies ON pessoaies.id_pessoa = ies.id_instituicao_ensino " + 
				"  JOIN CORPORATIVO.ENDERECO_FISICO endIes ON endIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO   " + 
				"      AND endIes.ID_FINALIDADE_ENDERECO = 5 " + 
				"      AND endIes.IN_PRINCIPAL_FINALIDADE = 'S' " + 
				"  JOIN CORPORATIVO.MUNICIPIO municipio ON municipio.ID_MUNICIPIO = endIes.ID_MUNICIPIO  " + 
				"  JOIN CORPORATIVO.UF uf ON uf.ID_UF = municipio.ID_UF  " + 
				"  JOIN CORPORATIVO.REGIAO regiao ON regiao.ID_REGIAO = uf.ID_REGIAO  " + 
				"  LEFT JOIN PPG_GESTAO.PROGRAMA_PPG ppg ON ppg.ID_PROGRAMA = proposta.ID_PROGRAMA  " + 
				"  LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fap.ID_FICHA_AVALIACAO_PREENCHIDA    " + 
				"      AND NOT EXISTS ( SELECT 1 " + 
				"                         FROM PPG_AVALIACAO.RECONSIDERACAO reconsideracao  " + 
				"                        WHERE reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA  " + 
				"                     ) " + 
				"  LEFT JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA situacaoficha ON situacaoficha.id_situacao_ficha_preenchida = preenchimento.id_situacao_ficha_preenchida " + 
				"  LEFT JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpsituacaoficha ON tpsituacaoficha.id_tp_situacao_ficha_preenchid = situacaoficha.id_tp_situacao_ficha_preench " + 
				"  LEFT JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea ON fichaArea.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO AND fichaArea.ID_FICHA_AVALIACAO = preenchimento.ID_FICHA_AVALIACAO  " + 
				"  LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = fichaArea.ID_FICHA_AVALIACAO  " + 
				"  LEFT JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = clientela.ID_ETAPA_AVALIACAO  " + 
				"  LEFT JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON periodo.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO  " + 
				"  LEFT JOIN CORPORATIVO.COLEGIO_AREA_AVALIACAO colegioAv ON colegioAv.ID_AREA_AVALIACAO = avProposta.ID_AREA_AVALIACAO  " + 
				"  LEFT JOIN CORPORATIVO.COLEGIO colegio ON colegio.ID_COLEGIO = colegioAv.ID_COLEGIO  " + 
				"  LEFT JOIN CORPORATIVO.PESSOA consultor1 ON consultor1.ID_PESSOA = TO_NUMBER(SUBSTR(preenchimento.TX_JUSTIFICATIVA_CTC,INSTR(preenchimento.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":')+10, INSTR(preenchimento.TX_JUSTIFICATIVA_CTC, '\"parecerFinal\":')-(INSTR(preenchimento.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":')+11))) " + 
				"  LEFT JOIN CORPORATIVO.PESSOA consultor2 ON consultor2.ID_PESSOA = TO_NUMBER(SUBSTR(preenchimento.TX_JUSTIFICATIVA_CTC,INSTR(preenchimento.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":',1,2)+10, INSTR(preenchimento.TX_JUSTIFICATIVA_CTC, '\"parecerFinal\":',1,2)-(INSTR(preenchimento.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":',1,2)+11))) " + 
				"  LEFT JOIN CORPORATIVO.PESSOA consultorFinal ON consultorFinal.ID_PESSOA = TO_NUMBER(SUBSTR(preenchimento.TX_JUSTIFICATIVA_CTC,INSTR(preenchimento.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":',1,3)+10, INSTR(preenchimento.TX_JUSTIFICATIVA_CTC, '\"parecerFinal\":',1,3)-(INSTR(preenchimento.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":',1,3)+11))) " + 
				" WHERE 1=1";
		
		if(ValidatorUtil.isNotEmpty(idIes))
			sql += " AND ies.id_instituicao_ensino = :idIes ";
		
		if(ValidatorUtil.isNotEmpty(idPrograma))
			sql += " AND ppg.id_programa = :idPrograma ";
		
		if(ValidatorUtil.isNotEmpty(idModalidade))
			sql += " AND modalidadePpg.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		
		if(ValidatorUtil.isNotEmpty(idsAreas))
			sql += " AND " +SQLUtil.gerarStringIn("avProposta.ID_AREA_AVALIACAO", idsAreas);
		
		if(ValidatorUtil.isNotEmpty(idPeriodo))
			sql += " AND periodo.ID_PERIODO_AVALIACAO = :idPeriodo ";
		
		if(ValidatorUtil.isNotEmpty(idSituacaoFicha))
			sql += " AND tpsituacaoficha.id_tp_situacao_ficha_preenchid = :idSituacaoFicha ";
		
		if(ValidatorUtil.isNotEmpty(idEtapa))
			sql += " AND etapa.ID_ETAPA_AVALIACAO = :idEtapa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(ValidatorUtil.isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if(ValidatorUtil.isNotEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);
		
		if(ValidatorUtil.isNotEmpty(idModalidade))
			q.setParameter("idModalidade", idModalidade);
		
		if(ValidatorUtil.isNotEmpty(idPeriodo))
			q.setParameter("idPeriodo", idPeriodo);
		
		if(ValidatorUtil.isNotEmpty(idEtapa))
			q.setParameter("idEtapa", idEtapa);
		
		if(ValidatorUtil.isNotEmpty(idSituacaoFicha))
			q.setParameter("idSituacaoFicha", idSituacaoFicha);
		
		List<RelatorioPareceresCTCDTO> resultado = new ArrayList<>();
		List<Object[]> list = q.getResultList();
		
		for(Object[] obj : list) {
			int i = 0;
			
			RelatorioPareceresCTCDTO dto = new RelatorioPareceresCTCDTO();
			dto.setCdPrograma(parseString(obj[i++]));
			dto.setNmPrograma(parseString(obj[i++]));
			dto.setNrProposta(parseString(obj[i++]));
			dto.setAnoProposta(parseString(obj[i++]));
			dto.setIdGrauAcademico(parseLong(obj[i++]));
			dto.setSiglaIes(parseString(obj[i++]));
			dto.setNmIes(parseString(obj[i++]));
			dto.setNmColegio(parseString(obj[i++]));
			dto.setNmAreaAvaliacao(parseString(obj[i++]));
			dto.setModalidadePPG(parseString(obj[i++]));
			dto.setEtapaAvaliacao(parseString(obj[i++]));
			dto.setFormaAssociativa(parseString(obj[i++]));
			dto.setSituacaoFicha(parseString(obj[i++]));
			dto.setJustificativaCTC(parseString(obj[i++]));
			dto.setNmConsultor1(parseString(obj[i++]));
			dto.setNmConsultor2(parseString(obj[i++]));
			dto.setNmConsultorFinal(parseString(obj[i++]));
			
			try {
				deserealizarParecerCtc(dto);
			} catch (IOException e) {
				e.printStackTrace();
			}
			
			if(!resultado.contains(dto))
				resultado.add(dto);
		}
		
		return resultado;
	}
	
	public void deserealizarParecerCtc(RelatorioPareceresCTCDTO obj) throws IOException {
		boolean isMestrado = obj.getIdGrauAcademico() == GrauAcademico.MESTRADO_ACADEMICO || obj.getIdGrauAcademico() == GrauAcademico.MESTRADO_PROFISSIONAL;
		
        if (ParecerCtcHelper.isConjuntoPareceres(obj.getJustificativaCTC())) {
            List<ParecerDto> pareceres = ParecerCtcHelper.parseObjeto(obj.getJustificativaCTC());
            for (ParecerDto parecer : pareceres) {
                if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_PRIMEIRO_PARECER) {
                    obj.setParecer1(parecer.getTexto());
                    if(isMestrado)
                    	obj.setAprovado1(parecer.isAprovacaoMestrado() ? "Sim" : "Não");
                    else 
                    	obj.setAprovado1(parecer.isAprovacaoDoutorado() ? "Sim" : "Não");
                } else if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_SEGUNDO_PARECER) {
                    obj.setParecer2(parecer.getTexto());
                    if(isMestrado)
                    	obj.setAprovado2(parecer.isAprovacaoMestrado() ? "Sim" : "Não");
                    else 
                    	obj.setAprovado2(parecer.isAprovacaoDoutorado() ? "Sim" : "Não");
                } else if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_PARECER_FINAL && parecer.isParecerFinal()) {
                    obj.setParecerFinal(parecer.getTexto());
                    if(isMestrado)
                    	obj.setAprovadoFinal(parecer.isAprovacaoMestrado() ? "Sim" : "Não");
                    else 
                    	obj.setAprovadoFinal(parecer.isAprovacaoDoutorado() ? "Sim" : "Não");
                }
            }

        }
    }

	public List<RelatorioPareceresCTCDTO> findReconsideracao(long idIes, long idPrograma, long idModalidade, List<Long> idsAreas, long idPeriodo, long idEtapa, long idSituacaoFicha) {

		String sql = "SELECT ppg.CD_PROGRAMA_PPG,\n" +
				"       ppg.NM_PROGRAMA,\n" +
				"       proposta.NR_SOLICITACAO,\n" +
				"       proposta.AN_SOLICITACAO,\n" +
				"       grau.ID_GRAU_ACADEMICO,\n" +
				"       ies.SG_INSTITUICAO_ENSINO                      AS SIGLA_IES,\n" +
				"       pessoaies.nm_pessoa                            AS NM_IES,\n" +
				"       colegio.NM_COLEGIO,\n" +
				"       avProposta.NM_AREA_AVALIACAO                   AS NM_AREA_AVALIACAO,\n" +
				"       modalidadePpg.NM_PROGRAMA_MODALIDADE,\n" +
				"       etapa.NM_ETAPA_AVALIACAO,\n" +
				"       CASE\n" +
				"           WHEN (SELECT COUNT(1)\n" +
				"                 FROM PPG_PCN.PROP_PROGRAMA_IES propIes\n" +
				"                 WHERE propIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA) > 1 THEN 'SIM'\n" +
				"           ELSE 'NÃO' END                             AS FORMA_ASSOCIATIVA,\n" +
				"       tpsituacaoficha.ds_tp_situacao_ficha_preenchid AS SITUACAO_FICHA,\n" +
				"       reconsideracao.TX_JUSTIFICATIVA_CTC,\n" +
				"       consultor1.NM_PESSOA                           AS NM_CONSULTOR_1,\n" +
				"       consultor2.NM_PESSOA                           AS NM_CONSULTOR_2,\n" +
				"       consultorFinal.NM_PESSOA                       AS NM_CONSULTOR_FINAL\n" +
				"FROM PPG_PCN.PROP_PROGRAMA proposta\n" +
				"         JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA propClientela\n" +
				"              ON propClientela.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA\n" +
				"         JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela\n" +
				"              ON clientela.ID_CONTEXTO_AVALIACAO = propClientela.ID_CONTEXTO_AVALIACAO\n" +
				"         JOIN CORPORATIVO.AREA_AVALIACAO avProposta ON avProposta.ID_AREA_AVALIACAO = proposta.ID_AREA_AVALIACAO\n" +
				"         JOIN PPG_PCN.PROP_CURSO propCurso ON propCurso.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA\n" +
				"         JOIN CORPORATIVO.grau_academico grau ON grau.ID_grau_academico = propCurso.ID_grau_academico\n" +
				"         LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fap ON proposta.ID_PROP_PROGRAMA = fap.ID_PROP_PROGRAMA\n" +
				"         JOIN CORPORATIVO.MODALIDADE_ENSINO modalidade\n" +
				"              ON modalidade.ID_MODALIDADE_ENSINO = proposta.ID_MODALIDADE_ENSINO\n" +
				"         LEFT JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidadePpg\n" +
				"                   ON modalidadePpg.ID_PROGRAMA_MODALIDADE = proposta.ID_PROGRAMA_MODALIDADE\n" +
				"         JOIN PPG_PCN.PROP_SITUACAO propostaSit ON propostaSit.ID_PROP_SITUACAO = proposta.ID_PROP_SITUACAO\n" +
				"         JOIN PPG_PCN.PROP_TP_SITUACAO tpPropostaSit\n" +
				"              ON tpPropostaSit.ID_PROP_TP_SITUACAO = propostaSit.ID_PROP_TP_SITUACAO\n" +
				"         JOIN PPG_PCN.PROP_PROGRAMA_IES propostaIes ON propostaIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA\n" +
				"         JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propostaIes.ID_INSTITUICAO_ENSINO\n" +
				"         JOIN CORPORATIVO.PESSOA pessoaies ON pessoaies.id_pessoa = ies.id_instituicao_ensino\n" +
				"         JOIN CORPORATIVO.ENDERECO_FISICO endIes\n" +
				"              ON endIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO AND endIes.ID_FINALIDADE_ENDERECO = 5 AND\n" +
				"                 endIes.IN_PRINCIPAL_FINALIDADE = 'S'\n" +
				"         JOIN CORPORATIVO.MUNICIPIO municipio ON municipio.ID_MUNICIPIO = endIes.ID_MUNICIPIO\n" +
				"         JOIN CORPORATIVO.UF uf ON uf.ID_UF = municipio.ID_UF\n" +
				"         JOIN CORPORATIVO.REGIAO regiao ON regiao.ID_REGIAO = uf.ID_REGIAO\n" +
				"         LEFT JOIN PPG_GESTAO.PROGRAMA_PPG ppg ON ppg.ID_PROGRAMA = proposta.ID_PROGRAMA\n" +
				"         JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fap.ID_FICHA_AVALIACAO_PREENCHIDA\n" +
				"         Join PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA\n" +
				"         LEFT JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA situacaoficha\n" +
				"                   ON situacaoficha.id_situacao_ficha_preenchida = preenchimento.id_situacao_ficha_preenchida\n" +
				"         LEFT JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpsituacaoficha\n" +
				"                   ON tpsituacaoficha.id_tp_situacao_ficha_preenchid = situacaoficha.id_tp_situacao_ficha_preench\n" +
				"         LEFT JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea\n" +
				"                   ON fichaArea.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO AND\n" +
				"                      fichaArea.ID_FICHA_AVALIACAO = preenchimento.ID_FICHA_AVALIACAO\n" +
				"         LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = fichaArea.ID_FICHA_AVALIACAO\n" +
				"         LEFT JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = clientela.ID_ETAPA_AVALIACAO\n" +
				"         LEFT JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON periodo.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO\n" +
				"         LEFT JOIN CORPORATIVO.COLEGIO_AREA_AVALIACAO colegioAv\n" +
				"                   ON colegioAv.ID_AREA_AVALIACAO = avProposta.ID_AREA_AVALIACAO\n" +
				"         LEFT JOIN CORPORATIVO.COLEGIO colegio ON colegio.ID_COLEGIO = colegioAv.ID_COLEGIO\n" +
				"         LEFT JOIN CORPORATIVO.PESSOA consultor1 ON consultor1.ID_PESSOA =\n" +
				"                                                    TO_NUMBER(SUBSTR(reconsideracao.TX_JUSTIFICATIVA_CTC,\n" +
				"                                                                     INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":') +\n" +
				"                                                                     10,\n" +
				"                                                                     INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, '\"parecerFinal\":') -\n" +
				"                                                                     (INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":') + 11)))\n" +
				"         LEFT JOIN CORPORATIVO.PESSOA consultor2 ON consultor2.ID_PESSOA =\n" +
				"                                                    TO_NUMBER(SUBSTR(reconsideracao.TX_JUSTIFICATIVA_CTC,\n" +
				"                                                                     INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":', 1, 2) +\n" +
				"                                                                     10,\n" +
				"                                                                     INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, '\"parecerFinal\":', 1, 2) -\n" +
				"                                                                     (INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":', 1, 2) + 11)))\n" +
				"         LEFT JOIN CORPORATIVO.PESSOA consultorFinal ON consultorFinal.ID_PESSOA =\n" +
				"                                                        TO_NUMBER(SUBSTR(reconsideracao.TX_JUSTIFICATIVA_CTC,\n" +
				"                                                                         INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":', 1, 3) +\n" +
				"                                                                         10,\n" +
				"                                                                         INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, '\"parecerFinal\":', 1, 3) -\n" +
				"                                                                         (INSTR(reconsideracao.TX_JUSTIFICATIVA_CTC, ',\"pessoa\":', 1, 3) + 11)))\n" +
				"WHERE 1 = 1";

		if(ValidatorUtil.isNotEmpty(idIes))
			sql += " AND ies.id_instituicao_ensino = :idIes ";

		if(ValidatorUtil.isNotEmpty(idPrograma))
			sql += " AND ppg.id_programa = :idPrograma ";

		if(ValidatorUtil.isNotEmpty(idModalidade))
			sql += " AND modalidadePpg.ID_PROGRAMA_MODALIDADE = :idModalidade ";

		if(ValidatorUtil.isNotEmpty(idsAreas))
			sql += " AND " +SQLUtil.gerarStringIn("avProposta.ID_AREA_AVALIACAO", idsAreas);

		if(ValidatorUtil.isNotEmpty(idPeriodo))
			sql += " AND periodo.ID_PERIODO_AVALIACAO = :idPeriodo ";

		if(ValidatorUtil.isNotEmpty(idSituacaoFicha))
			sql += " AND tpsituacaoficha.id_tp_situacao_ficha_preenchid = :idSituacaoFicha ";

		if(ValidatorUtil.isNotEmpty(idEtapa))
			sql += " AND etapa.ID_ETAPA_AVALIACAO = :idEtapa ";

		Query q = getEntityManager().createNativeQuery(sql);

		if(ValidatorUtil.isNotEmpty(idIes))
			q.setParameter("idIes", idIes);

		if(ValidatorUtil.isNotEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);

		if(ValidatorUtil.isNotEmpty(idModalidade))
			q.setParameter("idModalidade", idModalidade);

		if(ValidatorUtil.isNotEmpty(idPeriodo))
			q.setParameter("idPeriodo", idPeriodo);

		if(ValidatorUtil.isNotEmpty(idEtapa))
			q.setParameter("idEtapa", idEtapa);

		if(ValidatorUtil.isNotEmpty(idSituacaoFicha))
			q.setParameter("idSituacaoFicha", idSituacaoFicha);

		List<RelatorioPareceresCTCDTO> resultado = new ArrayList<>();
		List<Object[]> list = q.getResultList();

		for(Object[] obj : list) {
			int i = 0;

			RelatorioPareceresCTCDTO dto = new RelatorioPareceresCTCDTO();
			dto.setCdPrograma(parseString(obj[i++]));
			dto.setNmPrograma(parseString(obj[i++]));
			dto.setNrProposta(parseString(obj[i++]));
			dto.setAnoProposta(parseString(obj[i++]));
			dto.setIdGrauAcademico(parseLong(obj[i++]));
			dto.setSiglaIes(parseString(obj[i++]));
			dto.setNmIes(parseString(obj[i++]));
			dto.setNmColegio(parseString(obj[i++]));
			dto.setNmAreaAvaliacao(parseString(obj[i++]));
			dto.setModalidadePPG(parseString(obj[i++]));
			dto.setEtapaAvaliacao(parseString(obj[i++]));
			dto.setFormaAssociativa(parseString(obj[i++]));
			dto.setSituacaoFicha(parseString(obj[i++]));
			dto.setJustificativaCTC(parseString(obj[i++]));
			dto.setNmConsultor1(parseString(obj[i++]));
			dto.setNmConsultor2(parseString(obj[i++]));
			dto.setNmConsultorFinal(parseString(obj[i++]));

			try {
				deserealizarParecerCtc(dto);
			} catch (IOException e) {
				e.printStackTrace();
			}

			if(!resultado.contains(dto))
				resultado.add(dto);
		}

		return resultado;
	}

}
