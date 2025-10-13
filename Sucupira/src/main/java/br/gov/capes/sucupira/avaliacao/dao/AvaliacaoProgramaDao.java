package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.helper.OperadorComparacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;
import org.slf4j.LoggerFactory;

/**
 * Responsável por conter as consultas referentes a procedimentos da avaliação de programa, como relatórios e listagens. 
 * 
 * @author taeko
 *
 */

public class AvaliacaoProgramaDao extends GenericDao {

	/**
	 * Consulta geral de programas utilizadas nas listagens da avaliação
	 * 
	 * @param nomeCodigo
	 * @param idIes
	 * @param idAreaConhecimento
	 * @param idAreaAvaliacao
	 * @param idModalidade
	 * @param idTpSituacao
	 * @param idProgramasExclusao
	 * @param paginacao
	 * @return
	 */
	public List<Programa> findProgramasByCriteriosAvaliacao(long idPeriodo, List<Long> idSituacaoAvaliacao, long idAreaAvaliacao, long idModalidade, List<Long> idTpSituacao, 
			OperadorComparacao operacao, Date dataInicio, Boolean emAssociacao, boolean excecao, boolean consideraNaoAvaliados, OperadorComparacao operacaoEnvio, 
			Integer quantidadeEnvios, List<String> notasAtual, List<String> notasAvaliacao, boolean reconsideracaoCTC, PaginacaoListagem paginacao){
		
		boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(idAreaAvaliacao);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);
		boolean whereSituacao = ValidatorUtil.isNotEmpty(idTpSituacao);
		boolean whereOperacao = ValidatorUtil.isNotEmpty(operacao) && ValidatorUtil.isNotEmpty(dataInicio);
		boolean whereSituacaoAvaliacao = ValidatorUtil.isNotEmpty(idSituacaoAvaliacao);
		boolean whereAssociacao = ValidatorUtil.isNotEmpty(emAssociacao);
		boolean whereQuantidadeEnvio = quantidadeEnvios != null;
		boolean whereNotasAtual = ValidatorUtil.isNotEmpty(notasAtual);
		boolean whereNotasAvaliacao = ValidatorUtil.isNotEmpty(notasAvaliacao);
		
		String projecao = " SELECT programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, " +
					 	  "		   pessoaIes.NM_PESSOA, areaC.ID_AREA_CONHECIMENTO, areaC.NM_AREA_CONHECIMENTO, areaA.ID_AREA_AVALIACAO, areaA.NM_AREA_AVALIACAO, " +
					 	  "		   modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, situacao.ID_PROGRAMA_SITUACAO, tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA, " +
					 	  "		   tpSituacao.NM_TIPO_SITUACAO ";
		
		String sql = " FROM PPG_GESTAO.PROGRAMA_PPG programa " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
					 "	JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA " +
					 "	LEFT JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avalPrograma ON avalPrograma.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "		AND avalPROGRAMA.ID_PERIODO_AVALIACAO = :periodo " +
					 "	LEFT JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA = avalPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA ";
		if (reconsideracaoCTC) {
			sql += 	 "	LEFT JOIN (SELECT reconsideracao.VL_NOTA_MESTRADO, fichaPrograma.ID_PROGRAMA, etapa.ID_PERIODO_AVALIACAO " +
					 "				FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " +
					 "				JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreenchida ON fichaPreenchida.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 "				JOIN PPG_AVALIACAO.FICHA_AVALIACAO fichaAvaliacao ON fichaAvaliacao.ID_FICHA_AVALIACAO = fichaPreenchida.ID_FICHA_AVALIACAO " +
					 "				JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = fichaAvaliacao.ID_ETAPA_AVALIACAO " +
					 "				JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreenchida.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 " 			  ) fichaBase ON fichaBase.ID_PROGRAMA = programa.ID_PROGRAMA AND fichaBase.ID_PERIODO_AVALIACAO = avalPrograma.ID_PERIODO_AVALIACAO ";
		} else {
			sql += 	 "	LEFT JOIN (SELECT fichaPreenchida.VL_NOTA_MESTRADO, fichaPrograma.ID_PROGRAMA, etapa.ID_PERIODO_AVALIACAO " +
					 "				FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " +
					 "				JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreenchida ON fichaPreenchida.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 "				JOIN PPG_AVALIACAO.FICHA_AVALIACAO fichaAvaliacao ON fichaAvaliacao.ID_FICHA_AVALIACAO = fichaPreenchida.ID_FICHA_AVALIACAO " +
					 "				JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = fichaAvaliacao.ID_ETAPA_AVALIACAO " +
					 " 			  ) fichaBase ON fichaBase.ID_PROGRAMA = programa.ID_PROGRAMA AND fichaBase.ID_PERIODO_AVALIACAO = avalPrograma.ID_PERIODO_AVALIACAO ";
		}
		
		String clausulas = " WHERE programaIes.IN_IES_PRINCIPAL = :principal ";
		
		if (whereAreaAvaliacao)
			clausulas += "	AND areaA.ID_AREA_AVALIACAO = :areaA ";
		
		if (whereModalidade)
			clausulas += "	AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if (!excecao){
			if (whereSituacao)
				clausulas += "	AND "+SQLUtil.gerarStringIn("tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA",idTpSituacao);
			
			if (whereOperacao)
				clausulas += " AND (SELECT MIN(cursoPPG.DT_FUNCIONAMENTO_PREVISTA) " +
						 "		FROM CURSO.CURSO_PPG cursoPPG " +
						 "		WHERE cursoPPG.ID_PROGRAMA = programa.ID_PROGRAMA) "+operacao.getValor()+" :dataInicio";
			
			if (whereAssociacao){
				if (emAssociacao)
					clausulas += " AND EXISTS(SELECT 1 FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes " +
							 "			  WHERE pIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
							 "			  HAVING COUNT(pIes.ID_PROGRAMA_INSTITUICAO_ENSINO) > 1) ";
				else
					clausulas += " AND EXISTS(SELECT 1 FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes " +
							 "			  WHERE pIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
							 "			  HAVING COUNT(pIes.ID_PROGRAMA_INSTITUICAO_ENSINO) = 1) ";
			} 
			
			if (whereQuantidadeEnvio)
				clausulas += " AND EXISTS(SELECT 1 FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT fotoPrograma " +
							 " 			  WHERE fotoPrograma.TP_SITUACAO = :homologadaProreitor" +
							 "				AND fotoPrograma.ID_CALENDARIO_EVENTO IN (SELECT periodoCalendario.ID_CALENDARIO_EVENTO " +
							 "														  FROM PPG_AVALIACAO.PERIODO_AVAL_CALENDARIO periodoCalendario " +
							 "														  WHERE periodoCalendario.ID_PERIODO_AVALIACAO = :periodo) " +
							 "			  AND fotoPrograma.ID_PROGRAMA = programa.ID_PROGRAMA " +
							 "			  HAVING COUNT(fotoPrograma.ID_ADD_FOTO_PROGRAMA) "+operacaoEnvio.getValor()+" :qntColeta " +
							 "			 ) ";
			
			if (whereNotasAtual)
				clausulas += SQLUtil.gerarStringInAsString(" AND (SELECT CONCEITO.DS_CONCEITO FROM PPG_GESTAO.V_PROGRAMA_PPG_CONCEITO_ATUAL CONCEITO WHERE CONCEITO.ID_PROGRAMA = programa.ID_PROGRAMA) ", notasAtual);
			if (whereNotasAvaliacao)
				clausulas += " AND " + SQLUtil.gerarStringIn("fichaBase.VL_NOTA_MESTRADO", notasAvaliacao);
			
		} else {
			
			String clausulaExcecao = "";
			
			if (whereSituacao)
				clausulaExcecao += (ValidatorUtil.isEmpty(clausulaExcecao) ? "" : " AND ") +SQLUtil.gerarStringNotIn("tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA",idTpSituacao);
			
			if (whereOperacao)
				clausulaExcecao += (ValidatorUtil.isEmpty(clausulaExcecao) ? "" : " AND ") +" ((SELECT MIN(cursoPPG.DT_FUNCIONAMENTO_PREVISTA) " +
							 "		FROM CURSO.CURSO_PPG cursoPPG " +
							 "		WHERE cursoPPG.ID_PROGRAMA = programa.ID_PROGRAMA) IS NULL " +
							 "			OR (SELECT MIN(cursoPPG.DT_FUNCIONAMENTO_PREVISTA) " +
							 "		FROM CURSO.CURSO_PPG cursoPPG " +
							 "		WHERE cursoPPG.ID_PROGRAMA = programa.ID_PROGRAMA) "+OperadorComparacao.getOperacaoOposta(operacao).getValor()+" :dataInicio )";
			
			if (whereAssociacao){
				if (emAssociacao)
					clausulaExcecao += (ValidatorUtil.isEmpty(clausulaExcecao) ? "" : " AND ") + " EXISTS(SELECT 1 FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes " +
							 "			  WHERE pIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
							 "			  HAVING COUNT(pIes.ID_PROGRAMA_INSTITUICAO_ENSINO) = 1) ";
				else
					clausulaExcecao += (ValidatorUtil.isEmpty(clausulaExcecao) ? "" : " AND ") +" EXISTS(SELECT 1 FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes " +
							 "			  WHERE pIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
							 "			  HAVING COUNT(pIes.ID_PROGRAMA_INSTITUICAO_ENSINO) > 1) ";
			} 
			
			if (whereQuantidadeEnvio)
				clausulaExcecao += (ValidatorUtil.isEmpty(clausulaExcecao) ? "" : " AND ") + " EXISTS(SELECT 1 FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT fotoPrograma " +
							 " 			  WHERE fotoPrograma.TP_SITUACAO = :homologadaProreitor" +
							 "				AND fotoPrograma.ID_CALENDARIO_EVENTO IN (SELECT periodoCalendario.ID_CALENDARIO_EVENTO " +
							 "														  FROM PPG_AVALIACAO.PERIODO_AVAL_CALENDARIO periodoCalendario " +
							 "														  WHERE periodoCalendario.ID_PERIODO_AVALIACAO = :periodo) " +
							 "			  AND fotoPrograma.ID_PROGRAMA = programa.ID_PROGRAMA " +
							 "			  HAVING COUNT(fotoPrograma.ID_ADD_FOTO_PROGRAMA) "+OperadorComparacao.getOperacaoOposta(operacaoEnvio).getValor()+" :qntColeta " +
							 "			 ) ";
			
			if (whereNotasAtual) {
				clausulaExcecao += (ValidatorUtil.isEmpty(clausulaExcecao) ? "" : " AND ") + SQLUtil.gerarStringNotInAsString(" (SELECT CONCEITO.DS_CONCEITO FROM PPG_GESTAO.V_PROGRAMA_PPG_CONCEITO_ATUAL CONCEITO WHERE CONCEITO.ID_PROGRAMA = programa.ID_PROGRAMA) ", notasAtual);
				clausulaExcecao += " OR (SELECT CONCEITO.DS_CONCEITO FROM PPG_GESTAO.V_PROGRAMA_PPG_CONCEITO_ATUAL CONCEITO WHERE CONCEITO.ID_PROGRAMA = programa.ID_PROGRAMA) IS NULL ";
			}
				
			if (whereNotasAvaliacao) {
				clausulaExcecao += (ValidatorUtil.isEmpty(clausulaExcecao) ? "" : " AND ") + SQLUtil.gerarStringNotIn(" fichaBase.VL_NOTA_MESTRADO ", notasAvaliacao);
				clausulaExcecao += " OR fichaBase.VL_NOTA_MESTRADO IS NULL";
			}
			
			if (ValidatorUtil.isNotEmpty(clausulaExcecao))
				clausulas += " AND "+clausulaExcecao;
		}
		
		if (consideraNaoAvaliados){
			if (whereSituacaoAvaliacao)
				clausulas += " AND (avalPrograma.ID_AVALIACAO_PROGRAMA IS NULL OR "+SQLUtil.gerarStringIn("situacaoAval.ID_TP_SITUACAO_AVAL_PROG", idSituacaoAvaliacao)+") ";
			else
				clausulas += " AND avalPrograma.ID_AVALIACAO_PROGRAMA IS NULL ";
		} else {
			if (whereSituacaoAvaliacao)
				clausulas += " AND "+SQLUtil.gerarStringIn("situacaoAval.ID_TP_SITUACAO_AVAL_PROG", idSituacaoAvaliacao);
		}
		
		String ordem = " ORDER BY pessoaIes.NM_PESSOA ASC ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql + clausulas + ordem);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("periodo", idPeriodo);
		
		if (whereAreaAvaliacao)
			q.setParameter("areaA",idAreaAvaliacao);
		
		if (whereModalidade)
			q.setParameter("modalidade",idModalidade);
		
		if (whereOperacao)
			q.setParameter("dataInicio", dataInicio, TemporalType.DATE);
		
		if (whereQuantidadeEnvio){
			q.setParameter("homologadaProreitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
			q.setParameter("qntColeta", quantidadeEnvios);
		}
		
		if (paginacao != null) {
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT programa.ID_PROGRAMA) "+sql+clausulas);
			
			count.setParameter("principal", Boolean.TRUE);
			count.setParameter("periodo", idPeriodo);
			
			if (whereAreaAvaliacao)
				count.setParameter("areaA",idAreaAvaliacao);
			
			if (whereModalidade)
				count.setParameter("modalidade",idModalidade);
			
			if (whereOperacao)
				count.setParameter("dataInicio", dataInicio, TemporalType.DATE);
			
			if (whereQuantidadeEnvio){
				count.setParameter("homologadaProreitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
				count.setParameter("qntColeta", quantidadeEnvios);
			}
			
			paginacao.setTotalRegistros(((BigDecimal) count.getSingleResult()).intValue());

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<Object[]> lista = q.getResultList();
		List<Programa> programas = new ArrayList<Programa>();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			
			Programa ppg = new Programa();
			ppg.setId(parseLong(obj[i++]));
			ppg.setNome(parseString(obj[i++]));
			ppg.setCodigo(parseString(obj[i++]));
			
			ppg.setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ppg.getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ppg.getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			
			ppg.setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			ppg.getAreaConhecimento().setNome(parseString(obj[i++]));
			ppg.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			
			ppg.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ppg.getModalidade().setNome(parseString(obj[i++]));
			
			ppg.setSituacaoPrograma(new SituacaoPrograma());
			ppg.getSituacaoPrograma().setId(parseLong(obj[i++]));
			ppg.getSituacaoPrograma().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			ppg.getSituacaoPrograma().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			
			if (!programas.contains(ppg))
				programas.add(ppg);
			
		}
		
		return programas;
	}
	
	public List<AvaliacaoPrograma> findGeral(long idPrograma, String nomeCodigo, long idIes, long idAreaConhecimento, long idAreaAvaliacao, 
			long idModalidade, long idTpSituacao, long idTpSituacaoAval, long idPeriodoAvaliacao, PaginacaoListagem paginacao){
		
		boolean wherePrograma = ValidatorUtil.isNotEmpty(idPrograma);
		boolean whereNomeCodigo = ValidatorUtil.isNotEmpty(nomeCodigo);
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes);
		boolean whereAreaConhecimento = ValidatorUtil.isNotEmpty(idAreaConhecimento);
		boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(idAreaAvaliacao);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);
		boolean whereSituacao = ValidatorUtil.isNotEmpty(idTpSituacao);
		boolean whereSituacaoAval = ValidatorUtil.isNotEmpty(idTpSituacaoAval);
		boolean wherePeriodo = ValidatorUtil.isNotEmpty(idPeriodoAvaliacao);
		
		String projecao = " SELECT programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, " +
					 	  "		   pessoaIes.NM_PESSOA, areaC.ID_AREA_CONHECIMENTO, areaC.NM_AREA_CONHECIMENTO, areaA.ID_AREA_AVALIACAO, areaA.NM_AREA_AVALIACAO, " +
					 	  "		   modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, situacao.ID_PROGRAMA_SITUACAO, tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA, " +
					 	  "		   tpSituacao.NM_TIPO_SITUACAO, situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA, tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG, " +
					 	  "		   tpSituacaoAval.DS_TP_SITUACAO_AVAL_PROG, avalPrograma.ID_AVALIACAO_PROGRAMA ";
		
		String sql = " FROM PPG_AVALIACAO.AVALIACAO_PROGRAMA avalPrograma " +
					 "	JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON avalPrograma.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON avalPrograma.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaC.id_area_avaliacao = areaA.id_area_avaliacao " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
					 "	JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA  = avalPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA " +
					 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG ";
		
		String clausulas = " WHERE programaIes.IN_IES_PRINCIPAL = :principal " +
						   "	AND periodo.ID_TP_AVALIACAO = :avaliacaoPrograma ";

		if (wherePrograma)
			clausulas += " AND programa.ID_PROGRAMA = :programa ";
		
		if (whereNomeCodigo) 
			clausulas += " AND ("+SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", ":nomeCodigo")+
						 " OR "+SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG", ":nomeCodigo")+") ";
		
		if (whereIes)
			clausulas += " AND ies.ID_INSTITUICAO_ENSINO = :ies";
		
		if (whereAreaConhecimento)
			clausulas += " AND areaC.ID_AREA_CONHECIMENTO = :areaC";
		
		if (whereAreaAvaliacao)
			clausulas += "	AND areaA.ID_AREA_AVALIACAO = :areaA ";
		
		if (whereModalidade)
			clausulas += "	AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if (whereSituacao)
			clausulas += "	AND tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = :situacao ";
		
		if (whereSituacaoAval)
			clausulas += "	AND tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = :situacaoAval";
		
		if (wherePeriodo)
			clausulas += "	AND periodo.ID_PERIODO_AVALIACAO = :periodo ";
		
		String ordem = " ORDER BY pessoaIes.NM_PESSOA ASC ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql + clausulas + ordem);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("avaliacaoPrograma", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		
		if (wherePrograma)
			q.setParameter("programa", idPrograma);
		
		if (whereNomeCodigo) 
			q.setParameter("nomeCodigo", "%"+nomeCodigo+"%");
		
		if (whereIes)
			q.setParameter("ies",idIes);
		
		if (whereAreaConhecimento)
			q.setParameter("areaC",idAreaConhecimento);
		
		if (whereAreaAvaliacao)
			q.setParameter("areaA",idAreaAvaliacao);
		
		if (whereModalidade)
			q.setParameter("modalidade",idModalidade);
		
		if (whereSituacao)
			q.setParameter("situacao",idTpSituacao);
		
		if (whereSituacaoAval)
			q.setParameter("situacaoAval", idTpSituacaoAval);
		
		if (wherePeriodo)
			q.setParameter("periodo", idPeriodoAvaliacao);
		
		if (paginacao != null) {
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT programa.ID_PROGRAMA) "+ sql + clausulas);
			
			count.setParameter("principal", Boolean.TRUE);
			count.setParameter("avaliacaoPrograma", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
			
			if (wherePrograma)
				count.setParameter("programa", idPrograma);
			
			if (whereNomeCodigo) 
				count.setParameter("nomeCodigo", "%"+nomeCodigo+"%");
			
			if (whereIes)
				count.setParameter("ies",idIes);
			
			if (whereAreaConhecimento)
				count.setParameter("areaC",idAreaConhecimento);
			
			if (whereAreaAvaliacao)
				count.setParameter("areaA",idAreaAvaliacao);
			
			if (whereModalidade)
				count.setParameter("modalidade",idModalidade);
			
			if (whereSituacao)
				count.setParameter("situacao",idTpSituacao);
			
			if (whereSituacaoAval)
				count.setParameter("situacaoAval", idTpSituacaoAval);
			
			if (wherePeriodo)
				count.setParameter("periodo", idPeriodoAvaliacao);
			
			paginacao.setTotalRegistros(((BigDecimal) count.getSingleResult()).intValue());

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<Object[]> lista = q.getResultList();
		List<AvaliacaoPrograma> programas = new ArrayList<AvaliacaoPrograma>();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			
			Programa ppg = new Programa();
			ppg.setId(parseLong(obj[i++]));
			ppg.setNome(parseString(obj[i++]));
			ppg.setCodigo(parseString(obj[i++]));
			
			ppg.setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ppg.getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ppg.getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			
			ppg.setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			ppg.getAreaConhecimento().setNome(parseString(obj[i++]));
			ppg.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			
			ppg.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ppg.getModalidade().setNome(parseString(obj[i++]));
			
			ppg.setSituacaoPrograma(new SituacaoPrograma());
			ppg.getSituacaoPrograma().setId(parseLong(obj[i++]));
			ppg.getSituacaoPrograma().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			ppg.getSituacaoPrograma().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			
			SituacaoAvaliacaoPrograma situacaoAval = new SituacaoAvaliacaoPrograma();
			situacaoAval.setId(parseLong(obj[i++]));
			situacaoAval.setTipo(new TipoSituacaoAvaliacaoPrograma(parseLong(obj[i++]), parseString(obj[i++])));
			
			AvaliacaoPrograma avalPrograma = new AvaliacaoPrograma();
			avalPrograma.setId(parseLong(obj[i++]));
			avalPrograma.setPrograma(ppg);
			avalPrograma.setSituacao(situacaoAval);
			programas.add(avalPrograma);
			
		}
		
		return programas;
	}
	
	public Map<Programa,AvaliacaoPrograma> findByProgramasPeriodo(List<Long> idsPrograma, long idPerido){
		
		String projecao = " SELECT programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, " +
					 	  "		   pessoaIes.NM_PESSOA, areaC.ID_AREA_CONHECIMENTO, areaC.NM_AREA_CONHECIMENTO, areaA.ID_AREA_AVALIACAO, areaA.NM_AREA_AVALIACAO, " +
					 	  "		   modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, situacao.ID_PROGRAMA_SITUACAO, tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA, " +
					 	  "		   tpSituacao.NM_TIPO_SITUACAO, situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA, tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG, " +
					 	  "		   tpSituacaoAval.DS_TP_SITUACAO_AVAL_PROG, avalPrograma.ID_AVALIACAO_PROGRAMA, periodo.ID_PERIODO_AVALIACAO ";
		
		String sql = " FROM PPG_AVALIACAO.AVALIACAO_PROGRAMA avalPrograma " +
					 "	JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON avalPrograma.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON avalPrograma.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaC.id_area_avaliacao = areaA.id_area_avaliacao " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
					 "	JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA  = avalPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA " +
					 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG ";
		
		String clausulas = " WHERE programaIes.IN_IES_PRINCIPAL = :principal " +
						   "	AND "+SQLUtil.gerarStringIn("programa.ID_PROGRAMA",idsPrograma) +
						   " 	AND periodo.ID_PERIODO_AVALIACAO = :periodo ";
		
		String ordem = " ORDER BY pessoaIes.NM_PESSOA ASC ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql + clausulas + ordem);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("periodo", idPerido);
		
		List<Object[]> lista = q.getResultList();
		Map<Programa,AvaliacaoPrograma> programas = new HashMap<Programa,AvaliacaoPrograma>();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			
			Programa ppg = new Programa();
			ppg.setId(parseLong(obj[i++]));
			ppg.setNome(parseString(obj[i++]));
			ppg.setCodigo(parseString(obj[i++]));
			
			ppg.setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ppg.getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ppg.getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			
			ppg.setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			ppg.getAreaConhecimento().setNome(parseString(obj[i++]));
			ppg.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			
			ppg.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ppg.getModalidade().setNome(parseString(obj[i++]));
			
			ppg.setSituacaoPrograma(new SituacaoPrograma());
			ppg.getSituacaoPrograma().setId(parseLong(obj[i++]));
			ppg.getSituacaoPrograma().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			ppg.getSituacaoPrograma().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			
			SituacaoAvaliacaoPrograma situacaoAval = new SituacaoAvaliacaoPrograma();
			situacaoAval.setId(parseLong(obj[i++]));
			situacaoAval.setTipo(new TipoSituacaoAvaliacaoPrograma(parseLong(obj[i++]), parseString(obj[i++])));
			
			AvaliacaoPrograma avalPrograma = new AvaliacaoPrograma();
			avalPrograma.setId(parseLong(obj[i++]));
			avalPrograma.setPeriodoAvaliacao(new PeriodoAvaliacao());
			avalPrograma.getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			avalPrograma.setPrograma(ppg);
			avalPrograma.setSituacao(situacaoAval);
			
			if (!programas.containsKey(ppg))
				programas.put(ppg, avalPrograma);
			
		}
		
		return programas;
	}
	
	public AvaliacaoPrograma findByProgramaPeriodo(long idPrograma, long idPerido){
		
		String projecao = " SELECT programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, " +
					 	  "		   pessoaIes.NM_PESSOA, areaC.ID_AREA_CONHECIMENTO, areaC.NM_AREA_CONHECIMENTO, areaA.ID_AREA_AVALIACAO, areaA.NM_AREA_AVALIACAO, " +
					 	  "		   modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, situacao.ID_PROGRAMA_SITUACAO, tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA, " +
					 	  "		   tpSituacao.NM_TIPO_SITUACAO, situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA, tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG, " +
					 	  "		   tpSituacaoAval.DS_TP_SITUACAO_AVAL_PROG, avalPrograma.ID_AVALIACAO_PROGRAMA, periodo.ID_PERIODO_AVALIACAO ";
		
		String sql = " FROM PPG_AVALIACAO.AVALIACAO_PROGRAMA avalPrograma " +
					 "	JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON avalPrograma.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON avalPrograma.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaC.id_area_avaliacao = areaA.id_area_avaliacao " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
					 "	JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA  = avalPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA " +
					 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG ";
		
		String clausulas = " WHERE programaIes.IN_IES_PRINCIPAL = :principal " +
						   "	AND programa.ID_PROGRAMA = :programa " +
						   " 	AND periodo.ID_PERIODO_AVALIACAO = :periodo ";
		
		String ordem = " ORDER BY pessoaIes.NM_PESSOA ASC ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql + clausulas + ordem);
		q.setMaxResults(1);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("programa", idPrograma);
		q.setParameter("periodo", idPerido);
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			int i = 0;
			
			Programa ppg = new Programa();
			ppg.setId(parseLong(obj[i++]));
			ppg.setNome(parseString(obj[i++]));
			ppg.setCodigo(parseString(obj[i++]));
			
			ppg.setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ppg.getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ppg.getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			
			ppg.setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			ppg.getAreaConhecimento().setNome(parseString(obj[i++]));
			ppg.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			
			ppg.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ppg.getModalidade().setNome(parseString(obj[i++]));
			
			ppg.setSituacaoPrograma(new SituacaoPrograma());
			ppg.getSituacaoPrograma().setId(parseLong(obj[i++]));
			ppg.getSituacaoPrograma().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			ppg.getSituacaoPrograma().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			
			SituacaoAvaliacaoPrograma situacaoAval = new SituacaoAvaliacaoPrograma();
			situacaoAval.setId(parseLong(obj[i++]));
			situacaoAval.setTipo(new TipoSituacaoAvaliacaoPrograma(parseLong(obj[i++]), parseString(obj[i++])));
			
			AvaliacaoPrograma avalPrograma = new AvaliacaoPrograma();
			avalPrograma.setId(parseLong(obj[i++]));
			avalPrograma.setPeriodoAvaliacao(new PeriodoAvaliacao());
			avalPrograma.getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			avalPrograma.setPrograma(ppg);
			avalPrograma.setSituacao(situacaoAval);
			return avalPrograma;
		} catch (NoResultException e) {
			return null;
		}
		
	}
	
	public AvaliacaoPrograma findById(long idAvaliacaoPrograma){
		
		String projecao = " SELECT programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, " +
					 	  "		   pessoaIes.NM_PESSOA, areaC.ID_AREA_CONHECIMENTO, areaC.NM_AREA_CONHECIMENTO, areaA.ID_AREA_AVALIACAO, areaA.NM_AREA_AVALIACAO, " +
					 	  "		   modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, situacao.ID_PROGRAMA_SITUACAO, tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA, " +
					 	  "		   tpSituacao.NM_TIPO_SITUACAO, situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA, situacaoAval.DH_CADASTRO , tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG, " +
					 	  "		   tpSituacaoAval.DS_TP_SITUACAO_AVAL_PROG, avalPrograma.ID_AVALIACAO_PROGRAMA, periodo.ID_PERIODO_AVALIACAO, periodo.NM_PERIODO_AVALIACAO ";
		
		String sql = " FROM PPG_AVALIACAO.AVALIACAO_PROGRAMA avalPrograma " +
					 "	JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON avalPrograma.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON avalPrograma.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaC.id_area_avaliacao = areaA.id_area_avaliacao " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
					 "	JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA  = avalPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA " +
					 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG ";
		
		String clausulas = " WHERE programaIes.IN_IES_PRINCIPAL = :principal " +
						   "	AND avalPrograma.ID_AVALIACAO_PROGRAMA = :avaliacaoPrograma ";
		
		String ordem = " ORDER BY pessoaIes.NM_PESSOA ASC ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql + clausulas + ordem);
		q.setMaxResults(1);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("avaliacaoPrograma", idAvaliacaoPrograma);
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			int i = 0;
			
			Programa ppg = new Programa();
			ppg.setId(parseLong(obj[i++]));
			ppg.setNome(parseString(obj[i++]));
			ppg.setCodigo(parseString(obj[i++]));
			
			ppg.setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ppg.getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ppg.getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			
			ppg.setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			ppg.getAreaConhecimento().setNome(parseString(obj[i++]));
			ppg.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			
			ppg.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ppg.getModalidade().setNome(parseString(obj[i++]));
			
			ppg.setSituacaoPrograma(new SituacaoPrograma());
			ppg.getSituacaoPrograma().setId(parseLong(obj[i++]));
			ppg.getSituacaoPrograma().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			ppg.getSituacaoPrograma().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			
			SituacaoAvaliacaoPrograma situacaoAval = new SituacaoAvaliacaoPrograma();
			situacaoAval.setId(parseLong(obj[i++]));
			situacaoAval.setDataCadastro(parseDate(obj[i++]));
			situacaoAval.setTipo(new TipoSituacaoAvaliacaoPrograma(parseLong(obj[i++]), parseString(obj[i++])));
			
			AvaliacaoPrograma avalPrograma = new AvaliacaoPrograma();
			avalPrograma.setId(parseLong(obj[i++]));
			avalPrograma.setPeriodoAvaliacao(new PeriodoAvaliacao());
			avalPrograma.getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			avalPrograma.getPeriodoAvaliacao().setNmPeriodoAvaliacao(parseString(obj[i++]));
			avalPrograma.setPrograma(ppg);
			avalPrograma.setSituacao(situacaoAval);
			return avalPrograma;
		} catch (NoResultException e) {
            LoggerFactory.getLogger(AvaliacaoProgramaDao.class).error("Erro ao recuperar avaliação programa.", e.getMessage());
			return null;
		}
		
	}
	
	public boolean existeAvaliacaoPrograma(long idPrograma, long idPeriodo) {
		
		String sql = " SELECT COUNT(ID_AVALIACAO_PROGRAMA) FROM PPG_AVALIACAO.AVALIACAO_PROGRAMA " +
					 " WHERE ID_PROGRAMA = :programa " +
					 "	AND ID_PERIODO_AVALIACAO = :periodo ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("programa", idPrograma);
		q.setParameter("periodo", idPeriodo);
		
		return parseLong(q.getSingleResult()) > 0;
	}
	
	public Map<AreaAvaliacao, Map<TipoSituacaoAvaliacaoPrograma, List<Programa>>> quantitativoAvaliacaoPrograma(long idPrograma, String nomeCodigo, 
			long idIes, long idAreaConhecimento, long idAreaAvaliacao, long idModalidade, long idTpSituacao, long idTpSituacaoAval, long idPeriodoAvaliacao){
		
		boolean wherePrograma = ValidatorUtil.isNotEmpty(idPrograma);
		boolean whereNomeCodigo = ValidatorUtil.isNotEmpty(nomeCodigo);
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes);
		boolean whereAreaConhecimento = ValidatorUtil.isNotEmpty(idAreaConhecimento);
		boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(idAreaAvaliacao);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);
		boolean whereSituacao = ValidatorUtil.isNotEmpty(idTpSituacao);
		boolean whereSituacaoAval = ValidatorUtil.isNotEmpty(idTpSituacaoAval);
		
		String sql = "SELECT areaA.ID_AREA_AVALIACAO, areaA.NM_AREA_AVALIACAO," +
					 "		 tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG, programa.ID_PROGRAMA, " +
					 "		 programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, " +
					 "		 ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA " +
					 " FROM PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = avaliacao.ID_PROGRAMA " +
					 "	JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON periodo.ID_PERIODO_AVALIACAO = avaliacao.ID_PERIODO_AVALIACAO " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
					 "	JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA  = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA " +
					 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG " +
					 " WHERE programaIes.IN_IES_PRINCIPAL = :principal " +
					 "	AND periodo.ID_PERIODO_AVALIACAO = :periodo ";
		
		if (wherePrograma)
			sql += " AND programa.ID_PROGRAMA = :programa ";
		
		if (whereNomeCodigo) 
			sql += " AND ("+SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", ":nomeCodigo")+
						 " OR "+SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG", ":nomeCodigo")+") ";
		
		if (whereIes)
			sql += " AND ies.ID_INSTITUICAO_ENSINO = :ies";
		
		if (whereAreaConhecimento)
			sql += " AND areaC.ID_AREA_CONHECIMENTO = :areaC";
		
		if (whereAreaAvaliacao)
			sql += "	AND areaA.ID_AREA_AVALIACAO = :areaA ";
		
		if (whereModalidade)
			sql += "	AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if (whereSituacao)
			sql += "	AND tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = :situacao ";
		
		if (whereSituacaoAval)
			sql += "	AND tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = :situacaoAval";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("periodo", idPeriodoAvaliacao);
		
		if (wherePrograma)
			q.setParameter("programa",idPrograma);
		
		if (whereNomeCodigo) 
			q.setParameter("nomeCodigo", "%"+nomeCodigo+"%");
		
		if (whereIes)
			q.setParameter("ies",idIes);
		
		if (whereAreaConhecimento)
			q.setParameter("areaC",idAreaConhecimento);
		
		if (whereAreaAvaliacao)
			q.setParameter("areaA",idAreaAvaliacao);
		
		if (whereModalidade)
			q.setParameter("modalidade",idModalidade);
		
		if (whereSituacao)
			q.setParameter("situacao",idTpSituacao);
		
		if (whereSituacaoAval)
			q.setParameter("situacaoAval", idTpSituacaoAval);
		
		List<Object[]> lista = q.getResultList();
		Map<AreaAvaliacao, Map<TipoSituacaoAvaliacaoPrograma, List<Programa>>> programas = new HashMap<AreaAvaliacao, Map<TipoSituacaoAvaliacaoPrograma, List<Programa>>>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			AreaAvaliacao area = new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++]));
			TipoSituacaoAvaliacaoPrograma tipo = new TipoSituacaoAvaliacaoPrograma(parseLong(obj[i++]));
			Programa ppg = new Programa(parseLong(obj[i++]));
			ppg.setNome(parseString(obj[i++]));
			ppg.setCodigo(parseString(obj[i++]));
			ppg.setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ppg.getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ppg.getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			
			if (!programas.containsKey(area))
				programas.put(area, new HashMap<TipoSituacaoAvaliacaoPrograma, List<Programa>>());
			
			if (!programas.get(area).containsKey(tipo))
				programas.get(area).put(tipo, new ArrayList<Programa>());
			
			if (!programas.get(area).get(tipo).contains(ppg))
				programas.get(area).get(tipo).add(ppg);
		}
		
		return programas;
	}
	
	public Map<FichaAvaliacaoPreenchida, AvaliacaoPrograma> findByPreenchimentoFicha(List<Long> idsPreenchimento){
		
		String sql = " SELECT preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA," +
					 "		  avalPrograma.ID_AVALIACAO_PROGRAMA, " +
					 "		  situacao.ID_SITUACAO_AVALIACAO_PROGRAMA," +
					 "		  situacao.ID_TP_SITUACAO_AVAL_PROG " +
					 " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento" +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma ON fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = preenchimento.ID_FICHA_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avalPrograma ON avalPrograma.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " +
					 "		AND avalPrograma.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacao ON situacao.ID_SITUACAO_AVALIACAO_PROGRAMA = avalPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA " +
					 " WHERE "+SQLUtil.gerarStringIn("preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA", idsPreenchimento);
		
		List<Object[]> lista = getEntityManager().createNativeQuery(sql).getResultList();
		Map<FichaAvaliacaoPreenchida, AvaliacaoPrograma> resultado = new HashMap<FichaAvaliacaoPreenchida, AvaliacaoPrograma>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			FichaAvaliacaoPreenchida preenchimento = new FichaAvaliacaoPreenchida();
			preenchimento.setId(parseLong(obj[i++]));
			AvaliacaoPrograma avaliacao = new AvaliacaoPrograma(parseLong(obj[i++]));
			avaliacao.setSituacao(new SituacaoAvaliacaoPrograma());
			avaliacao.getSituacao().setId(parseLong(obj[i++]));
			avaliacao.getSituacao().setTipo(new TipoSituacaoAvaliacaoPrograma(parseLong(obj[i++])));
			
			resultado.put(preenchimento, avaliacao);
		}
		
		return resultado;
	}
	
	public List<AvaliacaoPrograma> findGeralByConsultor(long idConsultor, long idPrograma, String nomeCodigo, long idIes, long idAreaConhecimento, 
			long idAreaAvaliacao, long idModalidade, long idTpSituacao, long idTpSituacaoAval, long idPeriodoAvaliacao, PaginacaoListagem paginacao){
		
		boolean wherePrograma = ValidatorUtil.isNotEmpty(idPrograma);
		boolean whereNomeCodigo = ValidatorUtil.isNotEmpty(nomeCodigo);
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes);
		boolean whereAreaConhecimento = ValidatorUtil.isNotEmpty(idAreaConhecimento);
		boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(idAreaAvaliacao);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);
		boolean whereSituacao = ValidatorUtil.isNotEmpty(idTpSituacao);
		boolean whereSituacaoAval = ValidatorUtil.isNotEmpty(idTpSituacaoAval);
		boolean wherePeriodo = ValidatorUtil.isNotEmpty(idPeriodoAvaliacao);
		
		String projecao = " SELECT programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, " +
			 	  "		   pessoaIes.NM_PESSOA, areaC.ID_AREA_CONHECIMENTO, areaC.NM_AREA_CONHECIMENTO, areaA.ID_AREA_AVALIACAO, areaA.NM_AREA_AVALIACAO, " +
			 	  "		   modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, situacao.ID_PROGRAMA_SITUACAO, tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA, " +
			 	  "		   tpSituacao.NM_TIPO_SITUACAO, situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA, tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG, " +
			 	  "		   tpSituacaoAval.DS_TP_SITUACAO_AVAL_PROG, avaliacao.ID_AVALIACAO_PROGRAMA ";
		
		String sql = " FROM PPG_AVALIACAO.ACESSO_AVALIACAO_PROGRAMA acesso"
				   + " JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROGRAMA entidade ON entidade.ID_CONTEXTO_AVALIACAO = acesso.ID_CONTEXTO_AVALIACAO "
				   + " JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela ON clientela.ID_CONTEXTO_AVALIACAO = acesso.ID_CONTEXTO_AVALIACAO "
				   + " JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = clientela.ID_ETAPA_AVALIACAO "
				   + " JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = entidade.ID_PROGRAMA "
				   + " 		AND avaliacao.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO "
				   + " JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON avaliacao.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO "
				   + " JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA  = avaliacao.ID_PROGRAMA "
				   + " JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA "
				   + " JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO "
				   + " JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO "
				   + " JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL "
				   + " JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaC.id_area_avaliacao = areaA.id_area_avaliacao "
				   + " JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE "
				   + " JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL "
				   + " JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA "
				   + " JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA  = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA "
				   + " JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG ";
		
		String clausulas = " WHERE (acesso.DT_INICIO <= :hoje AND (acesso.DT_FIM IS NULL OR acesso.DT_FIM >= :hoje)) "
						 + " AND EXISTS (SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO consultoria "
						 + " JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relacionamento ON relacionamento.ID_RELACIONAMENTO = consultoria.ID_RELACIONAMENTO "
						 + " JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = relacionamento.ID_SUB_PAPEL "
						 + " WHERE consultoria.ID_CONTEXTO_AVALIACAO = acesso.ID_CONTEXTO_AVALIACAO "
						 + " AND subPapel.ID_PESSOA = :idConsultor) "
						 + " AND programaIes.IN_IES_PRINCIPAL = :principal "
						 + " AND periodo.ID_TP_AVALIACAO = :avaliacaoPrograma ";

		if (wherePrograma)
			clausulas += " AND programa.ID_PROGRAMA = :programa ";
		
		if (whereNomeCodigo) 
			clausulas += " AND ("+SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", ":nomeCodigo")+
						 " OR "+SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG", ":nomeCodigo")+") ";
		
		if (whereIes)
			clausulas += " AND ies.ID_INSTITUICAO_ENSINO = :ies";
		
		if (whereAreaConhecimento)
			clausulas += " AND areaC.ID_AREA_CONHECIMENTO = :areaC";
		
		if (whereAreaAvaliacao)
			clausulas += "	AND areaA.ID_AREA_AVALIACAO = :areaA ";
		
		if (whereModalidade)
			clausulas += "	AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if (whereSituacao)
			clausulas += "	AND tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = :situacao ";
		
		if (whereSituacaoAval)
			clausulas += "	AND tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = :situacaoAval";
		
		if (wherePeriodo)
			clausulas += "	AND periodo.ID_PERIODO_AVALIACAO = :periodo ";
		
		String ordem = " ORDER BY pessoaIes.NM_PESSOA ASC ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql + clausulas + ordem);
		
		q.setParameter("idConsultor", idConsultor);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("avaliacaoPrograma", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		
		if (wherePrograma)
			q.setParameter("programa", idPrograma);
		
		if (whereNomeCodigo) 
			q.setParameter("nomeCodigo", "%"+nomeCodigo+"%");
		
		if (whereIes)
			q.setParameter("ies",idIes);
		
		if (whereAreaConhecimento)
			q.setParameter("areaC",idAreaConhecimento);
		
		if (whereAreaAvaliacao)
			q.setParameter("areaA",idAreaAvaliacao);
		
		if (whereModalidade)
			q.setParameter("modalidade",idModalidade);
		
		if (whereSituacao)
			q.setParameter("situacao",idTpSituacao);
		
		if (whereSituacaoAval)
			q.setParameter("situacaoAval", idTpSituacaoAval);
		
		if (wherePeriodo)
			q.setParameter("periodo", idPeriodoAvaliacao);
		
		if (paginacao != null) {
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT programa.ID_PROGRAMA) "+ sql + clausulas);
			
			count.setParameter("idConsultor", idConsultor);
			count.setParameter("principal", Boolean.TRUE);
			count.setParameter("avaliacaoPrograma", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
			count.setParameter("hoje", new Date(), TemporalType.DATE);
			
			if (wherePrograma)
				count.setParameter("programa", idPrograma);
			
			if (whereNomeCodigo) 
				count.setParameter("nomeCodigo", "%"+nomeCodigo+"%");
			
			if (whereIes)
				count.setParameter("ies",idIes);
			
			if (whereAreaConhecimento)
				count.setParameter("areaC",idAreaConhecimento);
			
			if (whereAreaAvaliacao)
				count.setParameter("areaA",idAreaAvaliacao);
			
			if (whereModalidade)
				count.setParameter("modalidade",idModalidade);
			
			if (whereSituacao)
				count.setParameter("situacao",idTpSituacao);
			
			if (whereSituacaoAval)
				count.setParameter("situacaoAval", idTpSituacaoAval);
			
			if (wherePeriodo)
				count.setParameter("periodo", idPeriodoAvaliacao);
			
			paginacao.setTotalRegistros(((BigDecimal) count.getSingleResult()).intValue());
		
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<Object[]> lista = q.getResultList();
		List<AvaliacaoPrograma> programas = new ArrayList<AvaliacaoPrograma>();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			
			Programa ppg = new Programa();
			ppg.setId(parseLong(obj[i++]));
			ppg.setNome(parseString(obj[i++]));
			ppg.setCodigo(parseString(obj[i++]));
			
			ppg.setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ppg.getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ppg.getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			
			ppg.setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			ppg.getAreaConhecimento().setNome(parseString(obj[i++]));
			ppg.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			
			ppg.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ppg.getModalidade().setNome(parseString(obj[i++]));
			
			ppg.setSituacaoPrograma(new SituacaoPrograma());
			ppg.getSituacaoPrograma().setId(parseLong(obj[i++]));
			ppg.getSituacaoPrograma().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			ppg.getSituacaoPrograma().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			
			SituacaoAvaliacaoPrograma situacaoAval = new SituacaoAvaliacaoPrograma();
			situacaoAval.setId(parseLong(obj[i++]));
			situacaoAval.setTipo(new TipoSituacaoAvaliacaoPrograma(parseLong(obj[i++]), parseString(obj[i++])));
			
			AvaliacaoPrograma avalPrograma = new AvaliacaoPrograma();
			avalPrograma.setId(parseLong(obj[i++]));
			avalPrograma.setPrograma(ppg);
			avalPrograma.setSituacao(situacaoAval);
			programas.add(avalPrograma);
			
		}
		
		return programas;
		
	}
	
	private String montaSqlGeralByAreaAvaliacao() {
		String sql = " FROM PPG_AVALIACAO.ACESSO_AVALIACAO_PROGRAMA acesso"
				   + " JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROGRAMA entidade ON entidade.ID_CONTEXTO_AVALIACAO = acesso.ID_CONTEXTO_AVALIACAO "
				   + " JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela ON clientela.ID_CONTEXTO_AVALIACAO = acesso.ID_CONTEXTO_AVALIACAO "
				   + " JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = clientela.ID_ETAPA_AVALIACAO "
				   + " JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = entidade.ID_PROGRAMA "
				   + " 		AND avaliacao.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO "
				   + " JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON avaliacao.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO "
				   + " JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA  = avaliacao.ID_PROGRAMA "
				   + " JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA "
				   + " JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO "
				   + " JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO "
				   + " JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL "
				   + " JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaC.id_area_avaliacao = areaA.id_area_avaliacao "
				   + " JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE "
				   + " JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL "
				   + " JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA "
				   + " JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA  = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA "
				   + " JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG ";
		
		String clausulas = " WHERE (acesso.DT_INICIO <= :hoje AND (acesso.DT_FIM IS NULL OR acesso.DT_FIM >= :hoje)) "
				 + " AND EXISTS (SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO consultoria "
				 + " JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relacionamento ON relacionamento.ID_RELACIONAMENTO = consultoria.ID_RELACIONAMENTO "
				 + " JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = relacionamento.ID_SUB_PAPEL "
				 + " WHERE consultoria.ID_CONTEXTO_AVALIACAO = acesso.ID_CONTEXTO_AVALIACAO) "
				 + " AND programaIes.IN_IES_PRINCIPAL = :principal "
				 + " AND periodo.ID_TP_AVALIACAO = :avaliacaoPrograma "
				 + " AND areaA.ID_AREA_AVALIACAO = :areaA ";
		
		return sql + clausulas;
	}
	
	public List<AvaliacaoPrograma> findGeralByAreaAvaliacao(long idAreaAvaliacao, long idPrograma, String nomeCodigo, long idIes, long idAreaConhecimento, 
			long idModalidade, long idTpSituacao, long idTpSituacaoAval, long idPeriodoAvaliacao, PaginacaoListagem paginacao){
		
		boolean wherePrograma = ValidatorUtil.isNotEmpty(idPrograma);
		boolean whereNomeCodigo = ValidatorUtil.isNotEmpty(nomeCodigo);
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes);
		boolean whereAreaConhecimento = ValidatorUtil.isNotEmpty(idAreaConhecimento);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);
		boolean whereSituacao = ValidatorUtil.isNotEmpty(idTpSituacao);
		boolean whereSituacaoAval = ValidatorUtil.isNotEmpty(idTpSituacaoAval);
		boolean wherePeriodo = ValidatorUtil.isNotEmpty(idPeriodoAvaliacao);
		
		String projecao = " SELECT programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, " +
			 	  "		   pessoaIes.NM_PESSOA, areaC.ID_AREA_CONHECIMENTO, areaC.NM_AREA_CONHECIMENTO, areaA.ID_AREA_AVALIACAO, areaA.NM_AREA_AVALIACAO, " +
			 	  "		   modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, situacao.ID_PROGRAMA_SITUACAO, tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA, " +
			 	  "		   tpSituacao.NM_TIPO_SITUACAO, situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA, tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG, " +
			 	  "		   tpSituacaoAval.DS_TP_SITUACAO_AVAL_PROG, avaliacao.ID_AVALIACAO_PROGRAMA ";
		
		String sql = montaSqlGeralByAreaAvaliacao();

		if (wherePrograma)
			sql += " AND programa.ID_PROGRAMA = :programa ";
		
		if (whereNomeCodigo) 
			sql += " AND ("+SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", ":nomeCodigo")+
						 " OR "+SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG", ":nomeCodigo")+") ";
		
		if (whereIes)
			sql += " AND ies.ID_INSTITUICAO_ENSINO = :ies";
		
		if (whereAreaConhecimento)
			sql += " AND areaC.ID_AREA_CONHECIMENTO = :areaC";
		
		if (whereModalidade)
			sql += "	AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if (whereSituacao)
			sql += "	AND tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = :situacao ";
		
		if (whereSituacaoAval)
			sql += "	AND tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = :situacaoAval";
		
		if (wherePeriodo)
			sql += "	AND periodo.ID_PERIODO_AVALIACAO = :periodo ";
		
		String ordem = " ORDER BY pessoaIes.NM_PESSOA ASC ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql + ordem);
		
		q.setParameter("areaA", idAreaAvaliacao);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("avaliacaoPrograma", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		
		if (wherePrograma)
			q.setParameter("programa", idPrograma);
		
		if (whereNomeCodigo) 
			q.setParameter("nomeCodigo", "%"+nomeCodigo+"%");
		
		if (whereIes)
			q.setParameter("ies",idIes);
		
		if (whereAreaConhecimento)
			q.setParameter("areaC",idAreaConhecimento);
		
		if (whereModalidade)
			q.setParameter("modalidade",idModalidade);
		
		if (whereSituacao)
			q.setParameter("situacao",idTpSituacao);
		
		if (whereSituacaoAval)
			q.setParameter("situacaoAval", idTpSituacaoAval);
		
		if (wherePeriodo)
			q.setParameter("periodo", idPeriodoAvaliacao);
		
		if (paginacao != null) {
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT programa.ID_PROGRAMA) "+ sql);
			
			count.setParameter("areaA", idAreaAvaliacao);
			count.setParameter("principal", Boolean.TRUE);
			count.setParameter("avaliacaoPrograma", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
			count.setParameter("hoje", new Date(), TemporalType.DATE);
			
			if (wherePrograma)
				count.setParameter("programa", idPrograma);
			
			if (whereNomeCodigo) 
				count.setParameter("nomeCodigo", "%"+nomeCodigo+"%");
			
			if (whereIes)
				count.setParameter("ies",idIes);
			
			if (whereAreaConhecimento)
				count.setParameter("areaC",idAreaConhecimento);
			
			if (whereModalidade)
				count.setParameter("modalidade",idModalidade);
			
			if (whereSituacao)
				count.setParameter("situacao",idTpSituacao);
			
			if (whereSituacaoAval)
				count.setParameter("situacaoAval", idTpSituacaoAval);
			
			if (wherePeriodo)
				count.setParameter("periodo", idPeriodoAvaliacao);
			
			paginacao.setTotalRegistros(((BigDecimal) count.getSingleResult()).intValue());
		
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<Object[]> lista = q.getResultList();
		List<AvaliacaoPrograma> programas = new ArrayList<AvaliacaoPrograma>();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			
			Programa ppg = new Programa();
			ppg.setId(parseLong(obj[i++]));
			ppg.setNome(parseString(obj[i++]));
			ppg.setCodigo(parseString(obj[i++]));
			
			ppg.setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ppg.getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ppg.getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			
			ppg.setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			ppg.getAreaConhecimento().setNome(parseString(obj[i++]));
			ppg.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			
			ppg.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ppg.getModalidade().setNome(parseString(obj[i++]));
			
			ppg.setSituacaoPrograma(new SituacaoPrograma());
			ppg.getSituacaoPrograma().setId(parseLong(obj[i++]));
			ppg.getSituacaoPrograma().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			ppg.getSituacaoPrograma().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			
			SituacaoAvaliacaoPrograma situacaoAval = new SituacaoAvaliacaoPrograma();
			situacaoAval.setId(parseLong(obj[i++]));
			situacaoAval.setTipo(new TipoSituacaoAvaliacaoPrograma(parseLong(obj[i++]), parseString(obj[i++])));
			
			AvaliacaoPrograma avalPrograma = new AvaliacaoPrograma();
			avalPrograma.setId(parseLong(obj[i++]));
			avalPrograma.setPrograma(ppg);
			avalPrograma.setSituacao(situacaoAval);
			programas.add(avalPrograma);
			
		}
		
		return programas;
		
	}
	public long findQtdAvaliacaoByArea(long idAreaAvaliacao) {
		
		Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT programa.ID_PROGRAMA) "+ montaSqlGeralByAreaAvaliacao());
		
		count.setParameter("areaA", idAreaAvaliacao);
		count.setParameter("principal", Boolean.TRUE);
		count.setParameter("avaliacaoPrograma", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		count.setParameter("hoje", new Date(), TemporalType.DATE);
		
		return ((BigDecimal) count.getSingleResult()).longValue();
	}
	
	public long qtdProgramasBySituacao(List<InstituicaoEnsino> listaIes, long idSituacao){
		String sql = " SELECT COUNT( DISTINCT avaliacao.ID_AVALIACAO_PROGRAMA ) " + 
					 " FROM PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao " +
					 " JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO ies ON ies.ID_PROGRAMA = avaliacao.ID_PROGRAMA " +
					 " JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA sitAval ON sitAval.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA " +
					 " JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSit ON tpSit.ID_TP_SITUACAO_AVAL_PROG = sitAval.ID_TP_SITUACAO_AVAL_PROG " +
					 
					 " WHERE ies.IN_IES_PRINCIPAL = 1 " +
					 " AND tpSit.ID_TP_SITUACAO_AVAL_PROG = :idSituacao ";
		
		if (listaIes != null && !listaIes.isEmpty())
			sql += " AND ies.ID_INSTITUICAO_ENSINO IN :listaIes ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idSituacao", idSituacao);
		
		if (listaIes != null && !listaIes.isEmpty())
	 		q.setParameter("listaIes", listaIes);
		
		return ((BigDecimal) q.getSingleResult()).longValue();
	}
	
	public List<AvaliacaoPrograma> findByIds(List<Long> idsAvaliacaoPrograma){
		
		String projecao = " SELECT programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, " +
					 	  "		   pessoaIes.NM_PESSOA, areaC.ID_AREA_CONHECIMENTO, areaC.NM_AREA_CONHECIMENTO, areaA.ID_AREA_AVALIACAO, areaA.NM_AREA_AVALIACAO, " +
					 	  "		   modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, situacao.ID_PROGRAMA_SITUACAO, tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA, " +
					 	  "		   tpSituacao.NM_TIPO_SITUACAO, situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA, situacaoAval.DH_CADASTRO , tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG, " +
					 	  "		   tpSituacaoAval.DS_TP_SITUACAO_AVAL_PROG, avalPrograma.ID_AVALIACAO_PROGRAMA, periodo.ID_PERIODO_AVALIACAO ";
		
		String sql = " FROM PPG_AVALIACAO.AVALIACAO_PROGRAMA avalPrograma " +
					 "	JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON avalPrograma.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON avalPrograma.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaC.id_area_avaliacao = areaA.id_area_avaliacao " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
					 "	JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAval ON situacaoAval.ID_SITUACAO_AVALIACAO_PROGRAMA  = avalPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA " +
					 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAval ON tpSituacaoAval.ID_TP_SITUACAO_AVAL_PROG = situacaoAval.ID_TP_SITUACAO_AVAL_PROG ";
		
		String clausulas = " WHERE programaIes.IN_IES_PRINCIPAL = :principal " +
						   "	AND " + SQLUtil.gerarStringIn("avalPrograma.ID_AVALIACAO_PROGRAMA", idsAvaliacaoPrograma);
		
		String ordem = " ORDER BY pessoaIes.NM_PESSOA ASC ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql + clausulas + ordem);
		q.setParameter("principal", Boolean.TRUE);
		
		List<AvaliacaoPrograma> list = new ArrayList<>();
		
		List<Object[]> result = q.getResultList();
		
		for(Object[] obj : result) {
			int i = 0;
			
			Programa ppg = new Programa();
			ppg.setId(parseLong(obj[i++]));
			ppg.setNome(parseString(obj[i++]));
			ppg.setCodigo(parseString(obj[i++]));
			
			ppg.setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ppg.getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ppg.getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			
			ppg.setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			ppg.getAreaConhecimento().setNome(parseString(obj[i++]));
			ppg.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			
			ppg.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ppg.getModalidade().setNome(parseString(obj[i++]));
			
			ppg.setSituacaoPrograma(new SituacaoPrograma());
			ppg.getSituacaoPrograma().setId(parseLong(obj[i++]));
			ppg.getSituacaoPrograma().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			ppg.getSituacaoPrograma().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			
			SituacaoAvaliacaoPrograma situacaoAval = new SituacaoAvaliacaoPrograma();
			situacaoAval.setId(parseLong(obj[i++]));
			situacaoAval.setDataCadastro(parseDate(obj[i++]));
			situacaoAval.setTipo(new TipoSituacaoAvaliacaoPrograma(parseLong(obj[i++]), parseString(obj[i++])));
			
			AvaliacaoPrograma avalPrograma = new AvaliacaoPrograma();
			avalPrograma.setId(parseLong(obj[i++]));
			avalPrograma.setPeriodoAvaliacao(new PeriodoAvaliacao());
			avalPrograma.getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			avalPrograma.setPrograma(ppg);
			avalPrograma.setSituacao(situacaoAval);
			
			list.add(avalPrograma);
		}
		
		return list;
	}
}
