package br.gov.capes.sucupira.avaliacao.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.avaliacao.dominio.RelatorioGeralAvaliacaoProgramaDTO;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;

public class RelatorioGeralAvaliacaoProgramaDTODao extends GenericDao {

	public List<RelatorioGeralAvaliacaoProgramaDTO> findFichasRelatorioGeral(Long idIes, String codigoNomeProgramaConsulta, Long idModalidade, List<Long> listaAreas, Long idPeriodo, 
			Long idEtapa, Long idStAvaliacao, Long idStFicha, Long idTipoEtapa, Long idFase, List<String> listaNotasAvaliacao) {
	
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;
		boolean whereCodigoNomePrograma = ValidatorUtil.isNotEmpty(codigoNomeProgramaConsulta) ? true : false;
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade) ? true : false;
		boolean whereArea = ValidatorUtil.isNotEmpty(listaAreas) ? true : false;
		boolean wherePeriodo = ValidatorUtil.isNotEmpty(idPeriodo) ? true : false;
		boolean whereEtapa = ValidatorUtil.isNotEmpty(idEtapa) ? true : false;
		boolean whereStAvaliacao = ValidatorUtil.isNotEmpty(idStAvaliacao) ? true : false;
		boolean whereStFicha = ValidatorUtil.isNotEmpty(idStFicha) ? true : false;
		boolean whereTipoEtapa = ValidatorUtil.isNotEmpty(idTipoEtapa) ? true : false;
		boolean whereFase = ValidatorUtil.isNotEmpty(idFase) ? true : false;
		boolean whereNotasAvaliacao = ValidatorUtil.isNotEmpty(listaNotasAvaliacao) ? true : false;
		
		String projecao =  " SELECT programa.id_programa AS id_programa, " + 
				"       curso.id_curso, " + 
				"       curso.nm_curso, " + 
				"       curso.cd_curso_ppg AS cd_curso, " + 
				"       nivel.id_grau_academico, " + 
				"       ( " + 
				"        SELECT conceito_atual.ds_conceito " + 
				"        FROM PPG_GESTAO.PROGRAMA_PPG_CONCEITO conceito_atual " + 
				"        WHERE conceito_atual.id_programa = programa.id_programa " +
				"          AND conceito_atual.AN_BASE = (select MAX(AN_BASE) " +
				"                                          from PPG_GESTAO.PROGRAMA_PPG_CONCEITO ppc "+
				"                                         where ppc.id_programa = programa.id_programa)" +
				"       ) AS nota_curso, " + 
				"       curso.dt_funcionamento_prevista AS inicio_funcionamento_ppg, " + 
				"       programa.nm_programa, " + 
				"       programa.cd_programa_ppg, " + 
				"       CASE " + 
				"        WHEN EXISTS ( " + 
				"         SELECT 1 " + 
				"         FROM ppg_gestao.programa_instituicao_ensino pies " + 
				" 		  JOIN ppg_gestao.programa_ies_periodo progIesPeriodo " + 
				"         ON progIesPeriodo.id_programa_ies_periodo = pies.id_programa_ies_periodo " +
				"         WHERE pies.id_programa = programa.id_programa " +
				"  		  AND (progIesPeriodo.dh_fim IS NULL " + 
				"               OR progIesPeriodo.dh_fim >= SYSDATE) " +
				"         HAVING COUNT(pies.id_programa_instituicao_ensino) > 1 " + 
				"        ) THEN " + 
				"         1 " + 
				"        ELSE " + 
				"         0 " + 
				"       END AS programa_associacao, " + 
				"       areac.nm_area_conhecimento, " + 
				"       areaavalicao.nm_area_avaliacao, " +
				"       colegio.NM_COLEGIO, " + 
				"       modalidade.nm_programa_modalidade, " + 
				"       pessoaies.nm_pessoa, " + 
				"       ies.sg_instituicao_ensino, " + 
				"       uf.sg_uf, " + 
				"       regiao.nm_regiao, " + 
				"       pessoaj.cs_status_juridico, " + 
				"       CASE " + 
				"        WHEN fichaprograma.in_desmembramento_curso = 1 THEN " + 
				"         1 " + 
				"        ELSE " + 
				"         0 " + 
				"       END AS descredenciar, " + 
				"       CASE " + 
				"        WHEN fichaprograma.in_desmembra_curso_ctc = 1 THEN " + 
				"         1 " + 
				"        ELSE " + 
				"         0 " + 
				"       END AS descredenciar_ctc, " + 
				"       CASE " + 
				"        WHEN fichaprograma.in_desmembramento_curso_recon = 1 THEN " + 
				"         1 " + 
				"        ELSE " + 
				"         0 " + 
				"       END AS descredenciar_recon, " + 
				"       CASE " + 
				"        WHEN fichaprograma.in_desmembra_curso_recon_ctc = 1 THEN " + 
				"         1 " + 
				"        ELSE " + 
				"         0 " + 
				"       END AS descredenciar_recon_ctc, " + 
				"       etapa.nm_etapa_avaliacao, " + 
				"       tipoEtapa.nm_tp_etapa, " + 
				"       subTipoEtapa.nm_subtp_etapa, " + 
				"       periodoa.nm_periodo_avaliacao, " + 
				"       tpsituacaoaval.ds_tp_situacao_aval_prog, " + 
				"       coalesce( " + 
				"        tiposituacaopreenchimento.ds_tp_situacao_ficha_preenchid, " + 
				"        'NÃO PREENCHIDA' " + 
				"       ) AS ds_tp_situacao_ficha_preenchid, " + 
				"       coalesce( " + 
				"        reconsideracao.dt_disponivel, " + 
				"        preenchimento.dt_disponivel " + 
				"       ) AS data_publicacao_resultado, " + 
				"       CASE " + 
				"        WHEN coalesce( " + 
				"         reconsideracao.vl_nota_mestrado_ctc, " + 
				"         0 " + 
				"        ) <> 0 THEN " + 
				"         reconsideracao.vl_nota_mestrado_ctc " + 
				"        WHEN coalesce( " + 
				"         reconsideracao.vl_nota_mestrado, " + 
				"         0 " + 
				"        ) <> 0 THEN " + 
				"         reconsideracao.vl_nota_mestrado " + 
				"        WHEN coalesce( " + 
				"         preenchimento.vl_nota_ctc, " + 
				"         0 " + 
				"        ) <> 0 THEN " + 
				"         preenchimento.vl_nota_ctc " + 
				"        WHEN coalesce( " + 
				"         preenchimento.vl_nota_mestrado, " + 
				"         0 " + 
				"        ) <> 0 THEN " + 
				"         preenchimento.vl_nota_mestrado " + 
				"        ELSE " + 
				"         0 " + 
				"       END AS nota_final_comissao, " + 
				"       preenchimento.vl_nota_mestrado AS nota, " + 
				"       preenchimento.vl_nota_ctc AS nota_ctc, " + 
				"       reconsideracao.vl_nota_mestrado AS nota_reconsideracao, " + 
				"       reconsideracao.vl_nota_mestrado_ctc AS nota_reconsideracao_ctc, " + 
				"       CASE " + 
				"        WHEN ( " + 
				"         SELECT COUNT(sit.id_situacao_avaliacao_programa) " + 
				"         FROM ppg_avaliacao.situacao_avaliacao_programa sit " + 
				"         JOIN ppg_avaliacao.avaliacao_programa aval ON aval.id_avaliacao_programa = sit.id_avaliacao_programa " + 
				"         WHERE aval.id_programa = programa.id_programa AND aval.id_periodo_avaliacao = periodo.id_periodo_avaliacao AND sit.id_tp_situacao_aval_prog = " + 
				"         7 " + 
				"        ) > 0 THEN " + 
				"         1 " + 
				"        ELSE " + 
				"         0 " + 
				"       END AS existe_reconsideracao, " + 
				"       recursoprograma.id_recurso_avaliacao_programa, " + 
				"       recursoprograma.vl_nota_recurso, " + 				
				"       case when (situacaoaval.ID_TP_SITUACAO_AVAL_PROG in (17,20)) then situacaoaval.DH_CADASTRO else null end as dt_conclusao, " + 
				"       detalhe.nr_ordem_apresentacao, " + 
				"       metadado.tx_conteudo_metadado AS justificativa, " + 
				"       recursoprograma.in_altera_nota "; 
		String sql =  " FROM ppg_avaliacao.ficha_area_avaliacao     fichaarea " + 
				"JOIN ppg_avaliacao.ficha_avaliacao          ficha           ON fichaarea.id_ficha_avaliacao = ficha.id_ficha_avaliacao " + 
				"JOIN corporativo.area_avaliacao             areaavalicao    ON fichaarea.id_area_avaliacao  = areaavalicao.id_area_avaliacao " + 
				"JOIN corporativo.COLEGIO_AREA_AVALIACAO colarea             ON colarea.id_area_avaliacao = areaavalicao.id_area_avaliacao " + 
				"JOIN corporativo.colegio colegio                            ON colegio.ID_COLEGIO = colarea.ID_COLEGIO " +
				"JOIN ppg_avaliacao.situacao_ficha_area_avaliacao    situacaoficha   ON situacaoficha.id_sit_ficha_area_avaliacao = fichaarea.id_sit_ficha_area_avaliacao " + 
				"JOIN ppg_avaliacao.etapa_avaliacao          etapa           ON ficha.id_etapa_avaliacao     = etapa.id_etapa_avaliacao " +
				"JOIN ppg_avaliacao.tp_etapa 				 tipoEtapa 		 ON  tipoEtapa.id_tp_etapa = etapa.id_tp_etapa " +
				"JOIN ppg_avaliacao.subtp_etapa              subTipoEtapa    ON subTipoEtapa.id_subtp_etapa = etapa.id_subtp_etapa " +
				"JOIN ppg_avaliacao.periodo_avaliacao        periodo         ON etapa.id_periodo_avaliacao = periodo.id_periodo_avaliacao AND periodo.id_tp_avaliacao = 1 " + 
				"JOIN ppg_avaliacao.contexto_avaliacao       clientela       ON etapa.id_etapa_avaliacao = clientela.id_etapa_avaliacao AND clientela.id_area_avaliacao = areaavalicao.id_area_avaliacao " + 
				"JOIN ppg_avaliacao.entidade_avaliativa_programa entidade 	 ON clientela.id_contexto_avaliacao = entidade.id_contexto_avaliacao " + 
				"JOIN ppg_gestao.programa_ppg                programa        ON entidade.id_programa = programa.id_programa " + 
				"JOIN ppg_gestao.programa_instituicao_ensino programaies     ON programaies.id_programa = programa.id_programa " + 
				"JOIN corporativo.instituicao_ensino         ies             ON programaies.id_instituicao_ensino = ies.id_instituicao_ensino " + 
				"JOIN corporativo.pessoa                     pessoaies       ON ies.id_instituicao_ensino = pessoaies.id_pessoa " + 
				"JOIN corporativo.endereco_fisico            endereco        ON endereco.id_endereco_fisico = programaies.id_endereco_fisico " + 
				"JOIN corporativo.municipio                  municipio       ON municipio.id_municipio = endereco.id_municipio " + 
				"JOIN corporativo.uf                         uf              ON uf.id_uf = municipio.id_uf " + 
				"JOIN corporativo.regiao                     regiao          ON regiao.id_regiao = uf.id_regiao " + 
				"JOIN corporativo.pessoa_juridica            pessoaj         ON pessoaj.id_pessoa_juridica = programaies.id_instituicao_ensino " + 
				"JOIN ppg_gestao.programa_modalidade         modalidade      ON modalidade.id_programa_modalidade = programa.id_programa_modalidade " + 
				"JOIN curso.curso_ppg                        curso           ON curso.id_programa = programa.id_programa " + 
				"JOIN curso.curso_conceito              conceito        ON conceito.id_curso = curso.id_curso " + 
				"JOIN ppg_gestao.curso_situacao crs ON crs.id_curso_situacao = curso.id_curso_situacao_atual " + 
				"JOIN corporativo.grau_academico             nivel           ON nivel.id_grau_academico = curso.id_grau_academico " + 
				"JOIN corporativo.area_conhecimento          areac           ON programa.id_area_conhecimento_atual = areac.id_area_conhecimento " + 
				"JOIN ppg_avaliacao.avaliacao_programa       avaliacao       ON avaliacao.id_programa = programa.id_programa AND avaliacao.id_periodo_avaliacao = periodo.id_periodo_avaliacao " + 
				"JOIN ppg_avaliacao.situacao_avaliacao_programa      situacaoaval    ON situacaoaval.id_situacao_avaliacao_programa = avaliacao.id_situacao_avaliacao_programa " + 
				"JOIN ppg_avaliacao.tp_situacao_avaliacao_programa   tpsituacaoaval  ON tpsituacaoaval.id_tp_situacao_aval_prog = situacaoaval.id_tp_situacao_aval_prog " + 
				"LEFT JOIN ( " + 
				"    SELECT fichaprograma2.id_ficha_avaliacao_programa, " + 
				"        fichaprograma2.id_programa, " + 
				"        preenchimento2.id_ficha_avaliacao_preenchida, " + 
				"        preenchimento2.id_ficha_avaliacao, " + 
				"        preenchimento2.id_ficha_area_avaliacao, " + 
				"        preenchimento2.id_situacao_ficha_preenchida, " + 
				"        preenchimento2.dt_disponivel " + 
				"    FROM ppg_avaliacao.ficha_avaliacao_programa   fichaprograma2 " + 
				"    JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento2 ON fichaprograma2.id_ficha_avaliacao_preenchida = preenchimento2.id_ficha_avaliacao_preenchida " + 
				"    JOIN ppg_avaliacao.ficha_avaliacao            ficha          ON preenchimento2.id_ficha_avaliacao = ficha.id_ficha_avaliacao " + 
				"    )                                               fichabase       ON fichabase.id_programa = programa.id_programa AND fichabase.id_ficha_avaliacao = ficha.id_ficha_avaliacao AND fichabase.id_ficha_area_avaliacao = fichaarea.id_ficha_area_avaliacao " + 
				"LEFT JOIN ppg_avaliacao.ficha_avaliacao_preenchida  preenchimento   ON preenchimento.id_ficha_avaliacao_preenchida = fichabase.id_ficha_avaliacao_preenchida " + 
				"LEFT JOIN ppg_avaliacao.ficha_avaliacao_programa    fichaprograma   ON fichaprograma.id_ficha_avaliacao_programa = fichabase.id_ficha_avaliacao_programa " + 
				"LEFT JOIN ppg_avaliacao.recurso_avaliacao_programa  recursoprograma ON recursoprograma.id_ficha_avaliacao_programa = fichaprograma.id_ficha_avaliacao_programa " + 
				"LEFT JOIN ppg_avaliacao.recurso                     recurso         ON recurso.id_recurso = recursoprograma.id_recurso_avaliacao_programa " + 
				"LEFT JOIN ppg_avaliacao.ficha_ava_preenc_metadado   metadado        ON metadado.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida AND metadado.tx_conteudo_metadado IS NOT NULL " + 
				"LEFT JOIN ppg_online.detalhe_metadado_programa      detalhe         ON detalhe.id_detalhe_metadado_programa = metadado.id_detalhe_metadado_programa " + 
				"LEFT JOIN ppg_avaliacao.reconsideracao              reconsideracao  ON reconsideracao.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida " + 
				"LEFT JOIN ppg_avaliacao.situacao_ficha_preenchida   situacaopreenchimento           ON fichabase.id_situacao_ficha_preenchida = situacaopreenchimento.id_situacao_ficha_preenchida " + 
				"LEFT JOIN ppg_avaliacao.tp_situacao_ficha_preenchida    tiposituacaopreenchimento   ON situacaopreenchimento.id_tp_situacao_ficha_preench = tiposituacaopreenchimento.id_tp_situacao_ficha_preenchid " + 
				"LEFT JOIN ( " + 
				"    SELECT p.id_ficha_avaliacao_preenchida, " + 
				"        CASE " + 
				"         WHEN rec.vl_nota_mestrado_ctc IS NOT NULL AND rec.vl_nota_mestrado_ctc <> 0 THEN " + 
				"          rec.vl_nota_mestrado_ctc " + 
				"         WHEN rec.vl_nota_mestrado IS NOT NULL AND rec.vl_nota_mestrado <> 0 THEN " + 
				"          rec.vl_nota_mestrado " + 
				"         WHEN p.vl_nota_ctc <> 0 THEN " + 
				"          p.vl_nota_ctc " + 
				"         ELSE " + 
				"          p.vl_nota_mestrado " + 
				"        END AS nota_final " + 
				"    FROM ppg_avaliacao.ficha_avaliacao_preenchida p " + 
				"    LEFT JOIN ppg_avaliacao.reconsideracao rec ON rec.id_ficha_avaliacao_preenchida = p.id_ficha_avaliacao_preenchida " + 
				"    )                       nota ON nota.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida " + 
				"JOIN ( " + 
				"    SELECT MAX(contexto.id_contexto_avaliacao) AS id_contexto_avaliacao, " + 
				"        entidade.id_programa, " + 
				"        periodo2.id_periodo_avaliacao " + 
				"    FROM ppg_avaliacao.contexto_avaliacao contexto " + 
				"    JOIN ppg_avaliacao.entidade_avaliativa_programa entidade ON entidade.id_contexto_avaliacao = contexto.id_contexto_avaliacao " + 
				"    JOIN ppg_avaliacao.etapa_avaliacao etapa ON etapa.id_etapa_avaliacao = contexto.id_etapa_avaliacao " + 
				"    JOIN ppg_avaliacao.periodo_avaliacao periodo2 ON periodo2.id_periodo_avaliacao = etapa.id_periodo_avaliacao " + 
				"    GROUP BY entidade.id_programa, " + 
				"          periodo2.id_periodo_avaliacao " + 
				"    )       etapaclientela                              ON etapaclientela.id_periodo_avaliacao = periodo.id_periodo_avaliacao AND etapaclientela.id_programa = programa.id_programa " + 
				"JOIN ppg_avaliacao.contexto_avaliacao   ultimaclientela ON ultimaclientela.id_contexto_avaliacao = etapaclientela.id_contexto_avaliacao " + 
				"JOIN ppg_avaliacao.etapa_avaliacao      etapaa          ON etapaa.id_etapa_avaliacao = ultimaclientela.id_etapa_avaliacao " + 
				"JOIN ppg_avaliacao.periodo_avaliacao    periodoa        ON periodoa.id_periodo_avaliacao = etapaa.id_periodo_avaliacao " + 
				"JOIN ppg_avaliacao.tp_etapa             tpetapa         ON tpetapa.id_tp_etapa = etapaa.id_tp_etapa " + 
				"JOIN ppg_avaliacao.subtp_etapa          subtpetapa      ON subtpetapa.id_subtp_etapa = etapaa.id_subtp_etapa " + 
				"WHERE   programaies.in_ies_principal = 1  " + 
				"AND     ficha.in_ativo               = 1  " + 
				"AND     situacaoficha.tp_sit_ficha_area_avaliacao = 4  " + 
				"AND     conceito.an_base = ( " + 
				"    SELECT MAX(conceito_maior_ano.an_base) " + 
				"    FROM curso.curso_conceito conceito_maior_ano " + 
				"    WHERE conceito_maior_ano.id_curso = conceito.id_curso " + 
				"    ) " + 
				"AND fichaprograma.id_ficha_avaliacao_programa IS NOT NULL  " +
				"AND avaliacao.IN_ATIVO_AVALIACAO = :true ";
		
		if (whereIes)
			sql +=  " AND IES.ID_INSTITUICAO_ENSINO = :idIes ";
		
		if (whereCodigoNomePrograma)
				sql += 	 " AND (  " + SQLUtil.gerarLikeSemAcentos( "programa.NM_PROGRAMA", ":codigoNomePrograma ") +
						 "		OR  " + SQLUtil.gerarLikeSemAcentos( "programa.CD_PROGRAMA_PPG", ":codigoNomePrograma ") +
						 " )  ";
		
		if (whereModalidade)
			sql +=  " AND MODALIDADE.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		
		if (whereArea)
			sql +=  " AND  " + SQLUtil.gerarStringIn( "areaAvalicao.ID_AREA_AVALIACAO", listaAreas);
		
		if (wherePeriodo)
			sql +=  " AND periodoA.ID_PERIODO_AVALIACAO = :idPeriodo ";
		
		if (whereEtapa)
			sql +=  " AND etapaA.ID_ETAPA_AVALIACAO = :idEtapa ";
		
		if (whereStAvaliacao)
			sql +=  " AND tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = :idStAvaliacao ";
		
		if (whereStFicha) {
			sql +=  " AND tipoSituacaoPreenchimento.ID_TP_SITUACAO_FICHA_PREENCHID = :idStFicha ";
			
			if (idStFicha == TipoSituacaoFichaPreenchida.NAO_PREENCHIDA)
				sql +=  " OR tipoSituacaoPreenchimento.ID_TP_SITUACAO_FICHA_PREENCHID IS NULL  ";
		}
		
		if (whereTipoEtapa)
			sql +=  " AND tpEtapa.ID_TP_ETAPA = :idTipoEtapa ";
		
		if (whereFase)
			sql +=  " AND subTpEtapa.ID_SUBTP_ETAPA = :idFase ";
		
		if (whereNotasAvaliacao)
			sql +=  " AND  " + SQLUtil.gerarStringIn( "NOTA_FINAL", listaNotasAvaliacao);
		
		sql +=  " ORDER BY areaAvalicao.NM_AREA_AVALIACAO, pessoaIes.NM_PESSOA, programa.NM_PROGRAMA, programa.ID_PROGRAMA, nivel.ID_GRAU_ACADEMICO, detalhe.NR_ORDEM_APRESENTACAO  ";

		Query q = getEntityManager().createNativeQuery(projecao + sql);
		q.setParameter("true", Boolean.TRUE);
		
		if (whereIes)
			q.setParameter( "idIes", idIes);
		
		if (whereCodigoNomePrograma)
			q.setParameter( "codigoNomePrograma",  "%"+codigoNomeProgramaConsulta+ "%");
		
		if (whereModalidade)
			q.setParameter( "idModalidade", idModalidade);
		
		if (wherePeriodo)
			q.setParameter( "idPeriodo", idPeriodo);
		
		if (whereEtapa)
			q.setParameter( "idEtapa", idEtapa);
		
		if (whereStAvaliacao)
			q.setParameter( "idStAvaliacao", idStAvaliacao);
		
		if (whereStFicha)
			q.setParameter( "idStFicha", idStFicha);
		
		if (whereTipoEtapa)
			q.setParameter( "idTipoEtapa", idTipoEtapa);
		
		if (whereFase)
			q.setParameter( "idFase", idFase);
		
		List<RelatorioGeralAvaliacaoProgramaDTO> listaRelatorios = new ArrayList<RelatorioGeralAvaliacaoProgramaDTO>();
		
		@SuppressWarnings( "unchecked")
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			RelatorioGeralAvaliacaoProgramaDTO r = new RelatorioGeralAvaliacaoProgramaDTO();
			
			r.setIdPrograma(parseLong(obj[i++]));
			
			if (!listaRelatorios.contains(r)) {
				r.setListaIdCursos(new ArrayList<Long>());
				r.getListaIdCursos().add(parseLong(obj[i++]));
				r.setNomeCurso(parseString(obj[i++]));
				r.setCodigoCurso(parseString(obj[i++]));
				
				r.setIdGrauAcademico(parseLong(obj[i++]));
				if (r.getIdGrauAcademico() == GrauAcademico.MESTRADO_ACADEMICO) {
					r.setNotaMestrado(parseString(obj[i++]));
					r.setAnoInicioMestrado(CalendarUtil.getAno(parseDate(obj[i++])));
					r.setNomeGrauAcademico( "ME");
					r.setPossuiMestrado(true);
				} else if (r.getIdGrauAcademico() == GrauAcademico.MESTRADO_PROFISSIONAL) {
					r.setNotaMestrado(parseString(obj[i++]));
					r.setAnoInicioMestrado(CalendarUtil.getAno(parseDate(obj[i++])));
					r.setNomeGrauAcademico( "MP");
					r.setPossuiMestrado(true);
				} else if (r.getIdGrauAcademico() == GrauAcademico.DOUTORADO) {
					r.setNotaDoutorado(parseString(obj[i++]));
					r.setAnoInicioDoutorado(CalendarUtil.getAno(parseDate(obj[i++])));
					r.setNomeGrauAcademico( "DO");
					r.setPossuiDoutorado(true);
				} else if (r.getIdGrauAcademico() == GrauAcademico.DOUTORADO_PROFISSIONAL) {
					r.setNotaDoutorado(parseString(obj[i++]));
					r.setAnoInicioDoutorado(CalendarUtil.getAno(parseDate(obj[i++])));
					r.setNomeGrauAcademico( "DP");
					r.setPossuiDoutorado(true);
				}
				
				r.setNomePrograma(parseString(obj[i++]));
				r.setCodigoPrograma(parseString(obj[i++]));
				r.setFormaAssociativa(parseBoolean(obj[i++]));
				r.setNomeAreaBasica(parseString(obj[i++]));
				r.setNomeAreaAvaliacao(parseString(obj[i++]));
				r.setNomeColegio(parseString(obj[i++]));
				r.setNomeModalidade(parseString(obj[i++]));
				r.setNomeIes(parseString(obj[i++]));
				r.setSiglaIes(parseString(obj[i++]));
				r.setUf(parseString(obj[i++]));
				r.setRegiao(parseString(obj[i++]));
				r.setStatusJuridico(parseCharacter(obj[i++]));
				r.setDescredenciarCA(parseBoolean(obj[i++]));
				r.setDescredenciarCTC(parseBoolean(obj[i++]));
				r.setDescredenciarCAReconsideracao(parseBoolean(obj[i++]));
				r.setDescredenciarCTCReconsideracao(parseBoolean(obj[i++]));
				r.setEtapaAvaliacao(parseString(obj[i++]));
				r.setTipoEtapa(parseString(obj[i++]));
				r.setFase(parseString(obj[i++]));
				r.setPeriodoAvaliacao(parseString(obj[i++]));
				r.setSituacaoAvaliacao(parseString(obj[i++]));
				r.setSituacaoFicha(parseString(obj[i++]));
				r.setDataPublicacaoResultado(parseDate(obj[i++]));
				r.setNotaFinal(parseLong(obj[i++]));
				r.setNotaCA(parseLong(obj[i++]));
				r.setNotaCTC(parseLong(obj[i++]));
				r.setNotaCAReconsideracao(parseLong(obj[i++]));
				r.setNotaCTCReconsideracao(parseLong(obj[i++]));
				r.setPossuiReconsideracao(parseBoolean(obj[i++]));
				r.setIdRecursoAvalPrograma(parseLong(obj[i++]));
				r.setNotaRecurso(parseInteger(obj[i++]));
				r.setDataConclusao(parseDate(obj[i++]));

				if (ValidatorUtil.isNotEmpty(r.getDataPublicacaoResultado()))
					r.setPossuiResultadoPublicado(true);
				
				// Verifica a ordem de apresentação. 3 = Recomendação de Visita, 4 = Mudança Área, 5 = Mudança Modalidade
				Long ordemApresentacao = parseLong(obj[i++]); 
				if (ordemApresentacao == 3) {
					r.setRecomendaVisita(true);
					r.setJustificativaMudancaVisita(parseString(obj[i++]));
				} else if (ordemApresentacao == 4) {
					r.setRecomendaMudancaArea(true);
					r.setAreaDestino(parseString(obj[i++]));
				} else if (ordemApresentacao == 5) {
					r.setRecomendaMudancaModalidade(true);
					r.setJustificativaMudancaModalidade(parseString(obj[i++]));
				} else if (ordemApresentacao == 6) {
					r.setRecomendaFusaoComOutroPrograma(true);
					r.setJustificativaFusao(parseString(obj[i++]));
				}else {
					i++;
				}
				r.setAlteraNota(parseBoolean(obj[i++]));
				listaRelatorios.add(r);
			} else {	
				Long idCurso = parseLong(obj[i++]);
				
				if (!listaRelatorios.get(listaRelatorios.indexOf(r)).getListaIdCursos().contains(idCurso)) {
					listaRelatorios.get(listaRelatorios.indexOf(r)).getListaIdCursos().add(idCurso);
					listaRelatorios.get(listaRelatorios.indexOf(r)).setNomeCurso(listaRelatorios.get(listaRelatorios.indexOf(r)).getNomeCurso() +  "/" + parseString(obj[i++]));
					listaRelatorios.get(listaRelatorios.indexOf(r)).setCodigoCurso(listaRelatorios.get(listaRelatorios.indexOf(r)).getCodigoCurso() +  "/" + parseString(obj[i++]));
					
					Long idGrauAcademico = parseLong(obj[i++]);
					if (idGrauAcademico == GrauAcademico.MESTRADO_ACADEMICO) {
						listaRelatorios.get(listaRelatorios.indexOf(r)).setNotaMestrado(parseString(obj[i++]));
						listaRelatorios.get(listaRelatorios.indexOf(r)).setAnoInicioMestrado(CalendarUtil.getAno(parseDate(obj[i++])));
						listaRelatorios.get(listaRelatorios.indexOf(r)).setNomeGrauAcademico(listaRelatorios.get(listaRelatorios.indexOf(r)).getNomeGrauAcademico() +  "/ME");
						listaRelatorios.get(listaRelatorios.indexOf(r)).setPossuiMestrado(true);
					} else if (idGrauAcademico == GrauAcademico.MESTRADO_PROFISSIONAL) {
						listaRelatorios.get(listaRelatorios.indexOf(r)).setNotaMestrado(parseString(obj[i++]));
						listaRelatorios.get(listaRelatorios.indexOf(r)).setAnoInicioMestrado(CalendarUtil.getAno(parseDate(obj[i++])));
						listaRelatorios.get(listaRelatorios.indexOf(r)).setNomeGrauAcademico(listaRelatorios.get(listaRelatorios.indexOf(r)).getNomeGrauAcademico() +  "/MP");
						listaRelatorios.get(listaRelatorios.indexOf(r)).setPossuiMestrado(true);
					} else if (idGrauAcademico == GrauAcademico.DOUTORADO) {
						listaRelatorios.get(listaRelatorios.indexOf(r)).setNotaDoutorado(parseString(obj[i++]));
						listaRelatorios.get(listaRelatorios.indexOf(r)).setAnoInicioDoutorado(CalendarUtil.getAno(parseDate(obj[i++])));
						listaRelatorios.get(listaRelatorios.indexOf(r)).setNomeGrauAcademico(listaRelatorios.get(listaRelatorios.indexOf(r)).getNomeGrauAcademico() +  "/DO");
						listaRelatorios.get(listaRelatorios.indexOf(r)).setPossuiDoutorado(true);
					} else if (idGrauAcademico == GrauAcademico.DOUTORADO_PROFISSIONAL) {
						listaRelatorios.get(listaRelatorios.indexOf(r)).setNotaDoutorado(parseString(obj[i++]));
						listaRelatorios.get(listaRelatorios.indexOf(r)).setAnoInicioDoutorado(CalendarUtil.getAno(parseDate(obj[i++])));
						listaRelatorios.get(listaRelatorios.indexOf(r)).setNomeGrauAcademico(listaRelatorios.get(listaRelatorios.indexOf(r)).getNomeGrauAcademico() +  "/DP");
						listaRelatorios.get(listaRelatorios.indexOf(r)).setPossuiDoutorado(true);
					}
				}
				
				i = 39;
				// Verifica a ordem de apresentação. 3 = Recomendação de Visita, 4 = Mudança Área, 5 = Mudança Modalidade
				Long ordemApresentacao = parseLong(obj[i++]); 
				if (ordemApresentacao == 3) {
					listaRelatorios.get(listaRelatorios.indexOf(r)).setRecomendaVisita(true);
					listaRelatorios.get(listaRelatorios.indexOf(r)).setJustificativaMudancaVisita(parseString(obj[i++]));;
				} else if (ordemApresentacao == 4) {
					listaRelatorios.get(listaRelatorios.indexOf(r)).setRecomendaMudancaArea(true);
					listaRelatorios.get(listaRelatorios.indexOf(r)).setAreaDestino(parseString(obj[i++]));
				} else if (ordemApresentacao == 5) {
					listaRelatorios.get(listaRelatorios.indexOf(r)).setRecomendaMudancaModalidade(true);
					listaRelatorios.get(listaRelatorios.indexOf(r)).setJustificativaMudancaModalidade(parseString(obj[i++]));
				} else if (ordemApresentacao == 6) {
					listaRelatorios.get(listaRelatorios.indexOf(r)).setRecomendaFusaoComOutroPrograma(true);
					listaRelatorios.get(listaRelatorios.indexOf(r)).setJustificativaFusao(parseString(obj[i++]));
				}
			}
			
		}
		
		return listaRelatorios;
	}
}
