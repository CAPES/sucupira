package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.ParserUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.davi.dto.SolicitacaoAnaliseFichaDTO;
import br.gov.capes.davi.dto.SolicitacaoTipoAnaliseDTO;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dto.ResultadoAnaliseDto;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dto.ResultadoAnaliseIaDto;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.ResultadoAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.SolicitacaoAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.helper.OperadorComparacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

public class AnaliseFichaDao extends GenericDao {

	public Map<AreaAvaliacao,Map<Long,List<Map<Long,Long>>>> getQuantitativoResultadoAnalise(long tipoAvaliacaoId, long periodoAvaliacaoId,
																							 long areaAvaliacaoId, List<Long> tiposSituacaoId, long areaBasicaId, long modalidadeId) {


        String sql = " SELECT av.ID_AREA_AVALIACAO, modelo.ID_MODELO_ANALISE_FICHA, fap.ID_FICHA_AVALIACAO_PREENCHIDA, raf.QT_OCORRENCIA " +
					 " FROM corporativo.area_avaliacao av " + 
					 "	JOIN ppg_avaliacao.ficha_area_avaliacao fav ON ( fav.ID_AREA_AVALIACAO = av.ID_AREA_AVALIACAO ) " + 
					 "	JOIN ppg_avaliacao.ficha_avaliacao_preenchida fap ON ( fap.ID_FICHA_AREA_AVALIACAO = fav.ID_FICHA_AREA_AVALIACAO ) ";
		
		if (ValidatorUtil.isNotEmpty(areaBasicaId) || ValidatorUtil.isNotEmpty(modalidadeId)) {
			
			sql +=  "	JOIN ( " + 
					"		SELECT fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA AS ID, " + 
					"				fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA AS ID_PREENCHIMENTO, " + 
					"				programa.ID_AREA_CONHECIMENTO_ATUAL AS ID_AREA_BASICA, " + 
					"				programa.ID_PROGRAMA_MODALIDADE AS ID_PROGRAMA_MODALIDADE " + 
					"		FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " + 
					"		JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " + 
					"		UNION " + 
					"		SELECT fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA AS ID, " + 
					"				fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA AS ID_PREENCHIMENTO, " + 
					"				COALESCE(programa.ID_AREA_CONHECIMENTO_ATUAL, proposta.ID_AREA_CONHECIMENTO ) AS ID_AREA_BASICA, " + 
					"				COALESCE(programa.ID_PROGRAMA_MODALIDADE , proposta.ID_PROGRAMA_MODALIDADE ) AS ID_PROGRAMA_MODALIDADE " + 
					"		FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta " + 
					"		JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA " + 
					"		LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA " + 
					"		UNION " + 
					"		SELECT fichaMinter.ID_FICHA_AVAL_MINTER_DINTER AS ID, " + 
					"			   fichaMinter.ID_FICHA_AVALIACAO_PREENCHIDA AS ID_PREENCHIMENTO, " + 
					"			   programa.ID_AREA_CONHECIMENTO_ATUAL AS ID_AREA_BASICA, " + 
					"				programa.ID_PROGRAMA_MODALIDADE AS ID_PROGRAMA_MODALIDADE " + 
					"		FROM PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaMinter " + 
					"		JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto ON projeto.ID_PROPOSTA_MINTER_DINTER = fichaMinter.ID_PROPOSTA_MINTER_DINTER " + 
					"		JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = projeto.ID_PROGRAMA " + 
					"	) ficha ON ficha.ID_PREENCHIMENTO = fap.ID_FICHA_AVALIACAO_PREENCHIDA ";
		}
					 
		sql += "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO fa ON fa.ID_FICHA_AVALIACAO = fap.ID_FICHA_AVALIACAO " + 
					 " 	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = fa.ID_ETAPA_AVALIACAO " + 
					 " 	JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sfp ON sfp.ID_SITUACAO_FICHA_PREENCHIDA = fap.ID_SITUACAO_FICHA_PREENCHIDA " +  
					 "	JOIN ppg_avaliacao.sol_analise_ficha saf ON ( saf.ID_FICHA_AVALIACAO_PREENCHIDA = fap.ID_FICHA_AVALIACAO_PREENCHIDA ) " + 
					 "	JOIN ppg_avaliacao.resultado_analise_ficha raf ON ( saf.ID_SOL_ANALISE_FICHA  = raf.ID_SOL_ANALISE_FICHA  ) " +
					 "	JOIN PPG_AVALIACAO.MODELO_ANALISE_FICHA modelo ON modelo.NR_TIPO_ANALISE = raf.TP_ANALISE " + 
					 "		AND modelo.NR_MODELO_TIPO_ANALISE = COALESCE(raf.TP_MODELO_ANALISE,0) " +
					 "		AND modelo.IN_ATIVO = :ativo " +
					 " WHERE 1 = 1 AND "+SQLUtil.gerarStringIn("sfp.ID_TP_SITUACAO_FICHA_PREENCH",tiposSituacaoId);
		
		if (ValidatorUtil.isNotEmpty(areaAvaliacaoId)) {
			sql += " AND fav.ID_AREA_AVALIACAO = :areaAvaliacaoId ";
		}
		if (ValidatorUtil.isNotEmpty(areaBasicaId)) {
			sql += " AND ficha.ID_AREA_BASICA = :areaBasicaId ";
		}
		if (ValidatorUtil.isNotEmpty(modalidadeId)) {
			sql += " AND ficha.ID_PROGRAMA_MODALIDADE = :modalidadeId ";
		}
		if (ValidatorUtil.isNotEmpty(tipoAvaliacaoId)) {
			sql +=  " AND etapa.ID_TP_AVALIACAO = :tipoAvaliacao ";
		}
		if (ValidatorUtil.isNotEmpty(periodoAvaliacaoId)) {			
			sql +=  " AND etapa.ID_PERIODO_AVALIACAO = :periodo ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ativo", Boolean.TRUE);
		
		if (ValidatorUtil.isNotEmpty(areaAvaliacaoId)) {
			q.setParameter("areaAvaliacaoId", areaAvaliacaoId);
		}
		
		if (ValidatorUtil.isNotEmpty(areaBasicaId)) {
			q.setParameter("areaBasicaId", areaBasicaId);
		}
		
		if (ValidatorUtil.isNotEmpty(modalidadeId)) {
			q.setParameter("modalidadeId", modalidadeId);
		}
		
		if (ValidatorUtil.isNotEmpty(tipoAvaliacaoId)) {
			q.setParameter("tipoAvaliacao", tipoAvaliacaoId);
		}
		
		if (ValidatorUtil.isNotEmpty(periodoAvaliacaoId)) {
			q.setParameter("periodo", periodoAvaliacaoId);
		}
		
		Map<AreaAvaliacao,Map<Long,List<Map<Long,Long>>>> result = new HashMap<AreaAvaliacao, Map<Long,List<Map<Long,Long>>>>();
		List<Object[]> list = q.getResultList();
		for (Object[] obj : list) {
			int i = 0;
			
			AreaAvaliacao area = new AreaAvaliacao(ParserUtil.parseLong(obj[i++]));
			if (!result.containsKey(area))
				result.put(area, new HashMap<Long, List<Map<Long,Long>>>());
			
			long tipo = ParserUtil.parseLong(obj[i++]);
			if (!result.get(area).containsKey(tipo))
				result.get(area).put(tipo, new ArrayList<Map<Long,Long>>());
			
			Map<Long,Long> fichas = new HashMap<Long, Long>();
			fichas.put(ParserUtil.parseLong(obj[i++]), ParserUtil.parseLong(obj[i++]));
			
			result.get(area).get(tipo).add(fichas);
		}
		
		return result;
	}
	
	public List<ResultadoAnaliseDto> getFichas(List<Long> preenchimentosId){
		String sql = " SELECT etapa.ID_TP_AVALIACAO, faa.ID_AREA_AVALIACAO, ficha.ID, " +
					"	ficha.NUMERO, ficha.ANO, ficha.ID_PROGRAMA, ficha.NM_PROGRAMA, ficha.CD_PROGRAMA, " + 
					"	ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA, modalidade.NM_PROGRAMA_MODALIDADE, " + 
					"	ficha.ID_PREENCHIMENTO, tipo.DS_TP_SITUACAO_FICHA_PREENCHID, recon.ID_RECONSIDERACAO, " +
					"	modelo.ID_MODELO_ANALISE_FICHA, modelo.NM_MODELO_ANALISE , " +
					"	SUM(CASE WHEN raf.QT_OCORRENCIA > 0 THEN raf.QT_OCORRENCIA ELSE 0 END) AS OCORRENCIAS, " +
					"   saf.DH_ULTIMA_ALTERACAO " +
					" FROM PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento " + 
					"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO fa ON fa.ID_FICHA_AVALIACAO = preenchimento.ID_FICHA_AVALIACAO " +
					"	JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO faa ON faa.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO " + 
					"	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = fa.ID_ETAPA_AVALIACAO " + 
					"	JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA situacao ON situacao.ID_SITUACAO_FICHA_PREENCHIDA = preenchimento.ID_SITUACAO_FICHA_PREENCHIDA " + 
					"	JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tipo ON tipo.ID_TP_SITUACAO_FICHA_PREENCHID = situacao.ID_TP_SITUACAO_FICHA_PREENCH " + 
					"	JOIN ( " + 
					"		SELECT fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA AS ID, " + 
					"				fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA AS ID_PREENCHIMENTO, " + 
					"				0 AS NUMERO, " + 
					"				0 AS ANO, " + 
					"				programa.ID_PROGRAMA AS ID_PROGRAMA, " +
					"				programa.NM_PROGRAMA AS NM_PROGRAMA, " + 
					"				programa.CD_PROGRAMA_PPG AS CD_PROGRAMA, " + 
					"				programa.ID_PROGRAMA_MODALIDADE AS ID_PROGRAMA_MODALIDADE, " + 
					"				programaIes.ID_INSTITUICAO_ENSINO AS ID_INSTITUICAO_ENSINO " + 
					"		FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " + 
					"		JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " + 
					"		JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " + 
					"			AND programaIes.IN_IES_PRINCIPAL = 1 " + 
					"		UNION " + 
					"		SELECT fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA AS ID, " + 
					"				fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA AS ID_PREENCHIMENTO, " + 
					"				proposta.NR_SOLICITACAO AS NUMERO, " + 
					"				proposta.AN_SOLICITACAO AS ANO, " +
					"				programa.ID_PROGRAMA AS ID_PROGRAMA, " + 
					"				COALESCE(programa.NM_PROGRAMA, proposta.NM_PROGRAMA ) AS NM_PROGRAMA, " + 
					"				programa.CD_PROGRAMA_PPG AS CD_PROGRAMA, " + 
					"				proposta.ID_PROGRAMA_MODALIDADE AS ID_PROGRAMA_MODALIDADE, " + 
					"				propostaIes.ID_INSTITUICAO_ENSINO AS ID_INSTITUICAO_ENSINO " + 
					"		FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta " + 
					"		JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA  " + 
					"		JOIN PPG_PCN.PROP_PROGRAMA_IES propostaIes ON propostaIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " + 
					"			AND propostaIes.IN_IES_PRINCIPAL = 1 " + 
					"		LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA " + 
					"		UNION " + 
					"		SELECT fichaMinter.ID_FICHA_AVAL_MINTER_DINTER AS ID, " + 
					"				fichaMinter.ID_FICHA_AVALIACAO_PREENCHIDA AS ID_PREENCHIMENTO, " + 
					"				projeto.NR_PROP_MINTER_DINTER AS NUMERO, " + 
					"				projeto.AN_PROP_MINTER_DINTER AS ANO, " +
					"				programa.ID_PROGRAMA AS ID_PROGRAMA," + 
					"				programa.NM_PROGRAMA AS NM_PROGRAMA, " + 
					"				programa.CD_PROGRAMA_PPG AS CD_PROGRAMA, " + 
					"				programa.ID_PROGRAMA_MODALIDADE AS ID_PROGRAMA_MODALIDADE, " + 
					"				projeto.ID_IES_PROMOTORA AS ID_INSTITUICAO_ENSINO " + 
					"		FROM PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaMinter " + 
					"		JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto ON projeto.ID_PROPOSTA_MINTER_DINTER = fichaMinter.ID_PROPOSTA_MINTER_DINTER " + 
					"		JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = projeto.ID_PROGRAMA " + 
					"	) ficha ON ficha.ID_PREENCHIMENTO = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
					"	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO recon ON recon.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " + 
					"	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = ficha.ID_INSTITUICAO_ENSINO " + 
					"	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " + 
					"	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = ficha.ID_PROGRAMA_MODALIDADE " +
					"	JOIN ppg_avaliacao.sol_analise_ficha saf ON saf.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " + 
					"	JOIN ppg_avaliacao.resultado_analise_ficha raf ON raf.ID_SOL_ANALISE_FICHA = saf.ID_SOL_ANALISE_FICHA " + 
					"	JOIN PPG_AVALIACAO.MODELO_ANALISE_FICHA modelo ON modelo.NR_TIPO_ANALISE = raf.TP_ANALISE " + 
					"		AND modelo.NR_MODELO_TIPO_ANALISE = COALESCE(raf.TP_MODELO_ANALISE,0) " +
					"		AND modelo.IN_ATIVO = :ativo " +
					" WHERE "+SQLUtil.gerarStringIn("preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA", preenchimentosId);
		
		sql += " GROUP BY etapa.ID_TP_AVALIACAO, faa.ID_AREA_AVALIACAO, ficha.ID, " + 
				"	ficha.NUMERO, ficha.ANO, ficha.ID_PROGRAMA, ficha.NM_PROGRAMA, ficha.CD_PROGRAMA, " + 
				"	ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA, modalidade.NM_PROGRAMA_MODALIDADE, " + 
				"	ficha.ID_PREENCHIMENTO, tipo.DS_TP_SITUACAO_FICHA_PREENCHID, recon.ID_RECONSIDERACAO, " +
				"	modelo.ID_MODELO_ANALISE_FICHA, modelo.NM_MODELO_ANALISE, saf.DH_ULTIMA_ALTERACAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ativo", Boolean.TRUE);
		
		List<ResultadoAnaliseDto> retorno = new ArrayList<ResultadoAnaliseDto>();
		List<Object[]> result = q.getResultList();
		for (Object[] obj : result) {
			int i = 0;
			
			long tipo = ParserUtil.parseLong(obj[i++]);
			long area = ParserUtil.parseLong(obj[i++]);
			
			long id = ParserUtil.parseLong(obj[i++]);
			long numero = ParserUtil.parseLong(obj[i++]);
			long ano = ParserUtil.parseLong(obj[i++]);
			long idPrograma = ParserUtil.parseLong(obj[i++]);
			String nomePrograma = ParserUtil.parseString(obj[i++]);
			String codigoPrograma = ParserUtil.parseString(obj[i++]);
			String siglaIes = ParserUtil.parseString(obj[i++]);
			String nomeIes = ParserUtil.parseString(obj[i++]);
			String modalidade = ParserUtil.parseString(obj[i++]);
			
			AbstractFichaAvaliacao ficha = getFicha(tipo, id, numero, ano, idPrograma, nomePrograma, codigoPrograma,
					siglaIes, nomeIes, modalidade, null);
			
			ficha.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			ficha.getPreenchimentoFicha().setFichaAreaAvaliacao(new FichaAreaAvaliacao());
			ficha.getPreenchimentoFicha().setSituacao(new SituacaoFichaPreenchida());
			
			ficha.getPreenchimentoFicha().setId(ParserUtil.parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(0, ParserUtil.parseString(obj[i++])));
			
			Long reconId = ParserUtil.parseLong(obj[i++]);
			if (reconId > 0) {
				ficha.setEmReconsideracao(true);
			}
			
			ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().setArea(new AreaAvaliacao(area));
			
			long modeloId = ParserUtil.parseLong(obj[i++]);
			String modeloNome = ParserUtil.parseString(obj[i++]);
			int ocorrencias = ParserUtil.parseInteger(obj[i++]);
			
			ResultadoAnaliseDto dto = new ResultadoAnaliseDto(ficha);
			dto.getOcorrencias().put(modeloNome, ocorrencias);
			dto.setUltimaAtualizacao(ParserUtil.parseDate(obj[i++]));
			if (retorno.contains(dto)) {
				retorno.get(retorno.indexOf(dto)).getOcorrencias().put(modeloNome, ocorrencias);
			} else {				
				retorno.add(dto);
			}
			
		}
		return retorno;
	}

	public List<ResultadoAnaliseIaDto> findAnaliseFichaIa(long tipoAvaliacaoId, long periodoAvaliacaoId, 
			long areaAvaliacaoId, List<Long> tiposSituacaoId, long areaBasicaId, long modalidadeId, 
			long nivelId, Boolean emAssociacao, Boolean emReconsideracao, boolean apenasConcluidos,
			boolean apenasNaoLidas,
			OperadorComparacao operadorPrioridadeConsulta, Integer prioridadeConsulta, 
			List<Long> tiposAnaliseId, PaginacaoListagem listagem){
		String sql = " SELECT etapa.ID_TP_AVALIACAO, aa.NM_AREA_AVALIACAO, ficha.ID, " +
					"	ficha.NUMERO, ficha.ANO, ficha.ID_PROGRAMA, ficha.NM_PROGRAMA, ficha.CD_PROGRAMA, " + 
					"	ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA, modalidade.NM_PROGRAMA_MODALIDADE, " + 
					"	ficha.ID_PREENCHIMENTO, tipo.DS_TP_SITUACAO_FICHA_PREENCHID, recon.ID_RECONSIDERACAO, " +
					"	saf.in_solicitacao_lida, " +
					"	raf.errors," +
					"	raf.prioridadeMax," +
					"	raf.prioridadeMedia," +
					"	raf.prioridadeMediana," +
					"	raf.ocorrencias," +
					"	raf.classificacoes," +
					"	CASE WHEN raf.analisado < 0 THEN 0 ELSE 1 END," +
					"	raf.ultimaAlteracao " +
					" FROM PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento " + 
					"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO fa ON fa.ID_FICHA_AVALIACAO = preenchimento.ID_FICHA_AVALIACAO " +
					"	JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO faa ON faa.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO " +
					"   JOIN CORPORATIVO.AREA_AVALIACAO aa ON aa.ID_AREA_AVALIACAO = faa.ID_AREA_AVALIACAO " +
					"	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = fa.ID_ETAPA_AVALIACAO " + 
					"	JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA situacao ON situacao.ID_SITUACAO_FICHA_PREENCHIDA = preenchimento.ID_SITUACAO_FICHA_PREENCHIDA " + 
					"	JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tipo ON tipo.ID_TP_SITUACAO_FICHA_PREENCHID = situacao.ID_TP_SITUACAO_FICHA_PREENCH " + 
					"	JOIN ( " + 
					"		SELECT fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA AS ID, " + 
					"				fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA AS ID_PREENCHIMENTO, " + 
					"				0 AS NUMERO, " + 
					"				0 AS ANO, " + 
					"				programa.ID_PROGRAMA AS ID_PROGRAMA, " +
					"				programa.NM_PROGRAMA AS NM_PROGRAMA, " + 
					"				programa.CD_PROGRAMA_PPG AS CD_PROGRAMA, " + 
					"				programa.ID_PROGRAMA_MODALIDADE AS ID_PROGRAMA_MODALIDADE, " + 
					"				programaIes.ID_INSTITUICAO_ENSINO AS ID_INSTITUICAO_ENSINO, " +
					"				programa.ID_AREA_CONHECIMENTO_ATUAL as ID_AREA_BASICA " +
					"		FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " + 
					"		JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " + 
					"		JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " + 
					"			AND programaIes.IN_IES_PRINCIPAL = 1 " + 
					"		UNION " + 
					"		SELECT fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA AS ID, " + 
					"				fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA AS ID_PREENCHIMENTO, " + 
					"				proposta.NR_SOLICITACAO AS NUMERO, " + 
					"				proposta.AN_SOLICITACAO AS ANO, " +
					"				programa.ID_PROGRAMA AS ID_PROGRAMA, " + 
					"				COALESCE(programa.NM_PROGRAMA, proposta.NM_PROGRAMA ) AS NM_PROGRAMA, " + 
					"				programa.CD_PROGRAMA_PPG AS CD_PROGRAMA, " + 
					"				proposta.ID_PROGRAMA_MODALIDADE AS ID_PROGRAMA_MODALIDADE, " + 
					"				propostaIes.ID_INSTITUICAO_ENSINO AS ID_INSTITUICAO_ENSINO, " +
					"				COALESCE(programa.ID_AREA_CONHECIMENTO_ATUAL, proposta.id_area_conhecimento ) AS ID_AREA_BASICA " +
					"		FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta " + 
					"		JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA  " + 
					"		JOIN PPG_PCN.PROP_PROGRAMA_IES propostaIes ON propostaIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " + 
					"			AND propostaIes.IN_IES_PRINCIPAL = 1 " + 
					"		LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA " + 
					"		UNION " + 
					"		SELECT fichaMinter.ID_FICHA_AVAL_MINTER_DINTER AS ID, " + 
					"				fichaMinter.ID_FICHA_AVALIACAO_PREENCHIDA AS ID_PREENCHIMENTO, " + 
					"				projeto.NR_PROP_MINTER_DINTER AS NUMERO, " + 
					"				projeto.AN_PROP_MINTER_DINTER AS ANO, " +
					"				programa.ID_PROGRAMA AS ID_PROGRAMA," + 
					"				programa.NM_PROGRAMA AS NM_PROGRAMA, " + 
					"				programa.CD_PROGRAMA_PPG AS CD_PROGRAMA, " + 
					"				programa.ID_PROGRAMA_MODALIDADE AS ID_PROGRAMA_MODALIDADE, " + 
					"				projeto.ID_IES_PROMOTORA AS ID_INSTITUICAO_ENSINO, " +
					"				programa.ID_AREA_CONHECIMENTO_ATUAL as ID_AREA_BASICA " +
					"		FROM PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaMinter " + 
					"		JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto ON projeto.ID_PROPOSTA_MINTER_DINTER = fichaMinter.ID_PROPOSTA_MINTER_DINTER " + 
					"		JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = projeto.ID_PROGRAMA " + 
					"	) ficha ON ficha.ID_PREENCHIMENTO = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
					"	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO recon ON recon.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " + 
					"	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = ficha.ID_INSTITUICAO_ENSINO " + 
					"	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " + 
					"	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = ficha.ID_PROGRAMA_MODALIDADE " +
					"	JOIN ppg_avaliacao.sol_analise_ficha saf ON saf.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " + 
					"	JOIN ( " +
					"		SELECT "
					+ "			saf.ID_FICHA_AVALIACAO_PREENCHIDA, "
					+ "			JSON_ARRAYAGG(metadata.erro) AS errors, "
					+ "			MAX(metadata.prioridade) AS prioridadeMax, "
					+ "			CEIL(AVG(NULLIF(metadata.prioridade, 0))) AS prioridadeMedia, "
					+ "			MEDIAN(NULLIF(metadata.prioridade, 0)) AS prioridadeMediana, "
					+ "			JSON_ARRAYAGG(metadata.ocorrencias) AS ocorrencias, "
					+ "			LISTAGG(DISTINCT metadata.classificacao, ',') AS classificacoes, "
					+ "			MIN(raf.QT_OCORRENCIA) AS analisado, "
					+ "			MAX(raf.DH_ULTIMA_ALTERACAO) AS ultimaAlteracao "
					+ "		FROM PPG_AVALIACAO.SOL_ANALISE_FICHA saf "
					+ "		JOIN ppg_avaliacao.resultado_analise_ficha raf ON "
					+ "			saf.ID_SOL_ANALISE_FICHA = raf.ID_SOL_ANALISE_FICHA "
					+ "		JOIN PPG_AVALIACAO.MODELO_ANALISE_FICHA modelo ON "
					+ "			modelo.NR_TIPO_ANALISE = raf.TP_ANALISE "
					+ "			AND modelo.NR_MODELO_TIPO_ANALISE = COALESCE(raf.TP_MODELO_ANALISE, 0) "
					+ "			AND modelo.IN_ATIVO = :ativo "
					+ "		LEFT OUTER JOIN JSON_TABLE( "
					+ "			raf.TX_RESULTADO, "
					+ "			'$.processado[*].*' "
					+ "			COLUMNS( "
					+ "				erro VARCHAR2(5) PATH '$.erro', "
					+ "				NESTED PATH '$.metadados' "
					+ "				COLUMNS ( "
					+ "					prioridade NUMBER PATH '$.prioridade', "
					+ "					classificacao VARCHAR2(100) PATH '$.classificacao', "
					+ "					ocorrencias VARCHAR2(4000) PATH '$.ocorrencias[*]') "
					+ "				) "
					+ "			) metadata ON 1 = 1 "
					+ "		WHERE 1 = 1 ";
					if (ValidatorUtil.isNotEmpty(tiposAnaliseId)) {
						sql += " AND "+SQLUtil.gerarStringIn("modelo.NR_TIPO_ANALISE",tiposAnaliseId);
					}
		sql += 		"	GROUP BY saf.ID_FICHA_AVALIACAO_PREENCHIDA " +
				    " ) raf ON raf.ID_FICHA_AVALIACAO_PREENCHIDA = saf.ID_FICHA_AVALIACAO_PREENCHIDA "+
					" WHERE "+SQLUtil.gerarStringIn("tipo.ID_TP_SITUACAO_FICHA_PREENCHID",tiposSituacaoId);
		
		if (ValidatorUtil.isNotEmpty(areaAvaliacaoId)) {
			sql += " AND faa.ID_AREA_AVALIACAO = :areaAvaliacaoId ";
		}
		if (ValidatorUtil.isNotEmpty(areaBasicaId)) {
			sql += " AND ficha.ID_AREA_BASICA = :areaBasicaId ";
		}
		if (ValidatorUtil.isNotEmpty(modalidadeId)) {
			sql += " AND ficha.ID_PROGRAMA_MODALIDADE = :modalidadeId ";
		}
		if (ValidatorUtil.isNotEmpty(tipoAvaliacaoId)) {
			sql +=  " AND etapa.ID_TP_AVALIACAO = :tipoAvaliacao ";
		}
		if (ValidatorUtil.isNotEmpty(periodoAvaliacaoId)) {			
			sql +=  " AND etapa.ID_PERIODO_AVALIACAO = :periodo ";
		}
		
		if (apenasConcluidos) {
			sql +=  " AND raf.analisado >= 0 ";
		}
		
		if (apenasNaoLidas) {
			sql += " AND saf.in_solicitacao_lida = 0";
		}
		
		if (ValidatorUtil.isNotEmpty(emReconsideracao)) {
			if (emReconsideracao)
				sql +=  " AND recon.ID_RECONSIDERACAO IS NOT NULL ";
			else
				sql +=  " AND recon.ID_RECONSIDERACAO IS NULL ";
		}
		
		if (ValidatorUtil.isNotEmpty(emAssociacao)) {
			sql +=  " AND (EXISTS ( "
					+ " 	SELECT 1 FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pie "
					+ " 	JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO pip ON pip.ID_PROGRAMA_IES_PERIODO = pie.ID_PROGRAMA_IES_PERIODO "
					+ "	WHERE pie.ID_PROGRAMA = ficha.ID_PROGRAMA "
					+ "	AND pip.DH_INICIO <= CURRENT_DATE AND (pip.DH_FIM IS NULL OR pip.DH_FIM > CURRENT_DATE) "
					+ "	HAVING COUNT(DISTINCT pie.ID_INSTITUICAO_ENSINO) "+(emAssociacao ? ">" : "=")+" 1 "
					+ " ) "
					+ " OR EXISTS ( "
					+ " 	SELECT 1 FROM PPG_PCN.PROP_PROGRAMA prop "
					+ " 	JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA "
					+ " 	WHERE prop.NR_SOLICITACAO = ficha.NUMERO AND prop.AN_SOLICITACAO = ficha.ANO "
					+ " 	AND etapa.ID_TP_AVALIACAO = :tipoAvaliacaoAPCN "
					+ " 	HAVING COUNT(DISTINCT propIes.ID_INSTITUICAO_ENSINO) "+(emAssociacao ? ">" : "=")+" 1 "
					+ " ))";
		}
		
		if (ValidatorUtil.isNotEmpty(nivelId)) {
			sql +=  " AND (EXISTS ( "
					+ " 	SELECT 1 FROM CURSO.CURSO_PPG curso "
					+ " 	JOIN PPG_GESTAO.CURSO_SITUACAO situacao ON situacao.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL "
					+ " 	WHERE curso.ID_PROGRAMA = ficha.ID_PROGRAMA "
					+ "		AND "+SQLUtil.gerarStringIn("situacao.ID_TIPO_SITUACAO",Arrays.asList(TipoSituacao.EM_FUNCIONAMENTO, TipoSituacao.PROJETO, TipoSituacao.EM_DESATIVACAO))
					+ "		AND curso.ID_GRAU_ACADEMICO = :nivel "
					+ " ) "
					+ " OR EXISTS ( "
					+ " 	SELECT 1 FROM PPG_PCN.PROP_PROGRAMA prop "
					+ " 	JOIN PPG_PCN.PROP_CURSO curso ON curso.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA "
					+ " 	WHERE prop.NR_SOLICITACAO = ficha.NUMERO AND prop.AN_SOLICITACAO = ficha.ANO "
					+ " 	AND etapa.ID_TP_AVALIACAO = :tipoAvaliacaoAPCN "
					+ " 	AND curso.ID_GRAU_ACADEMICO = :nivel "
					+ " ))";
		}
		
		if (operadorPrioridadeConsulta != null && prioridadeConsulta != null) {
			sql += String.format(" AND raf.prioridadeMax %s %d",operadorPrioridadeConsulta.getValor(), prioridadeConsulta); 
		}
		
		sql += " ORDER BY raf.prioridadeMax DESC NULLS LAST, raf.ultimaAlteracao DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ativo", Boolean.TRUE);
		
		if (ValidatorUtil.isNotEmpty(areaAvaliacaoId)) {
			q.setParameter("areaAvaliacaoId", areaAvaliacaoId);
		}
		
		if (ValidatorUtil.isNotEmpty(areaBasicaId)) {
			q.setParameter("areaBasicaId", areaBasicaId);
		}
		
		if (ValidatorUtil.isNotEmpty(modalidadeId)) {
			q.setParameter("modalidadeId", modalidadeId);
		}
		
		if (ValidatorUtil.isNotEmpty(tipoAvaliacaoId)) {
			q.setParameter("tipoAvaliacao", tipoAvaliacaoId);
		}
		
		if (ValidatorUtil.isNotEmpty(periodoAvaliacaoId)) {
			q.setParameter("periodo", periodoAvaliacaoId);
		}
		
		if (ValidatorUtil.isNotEmpty(emAssociacao)) {
			q.setParameter("tipoAvaliacaoAPCN", TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
		}
		
		if (ValidatorUtil.isNotEmpty(nivelId)) {
			q.setParameter("tipoAvaliacaoAPCN", TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
			q.setParameter("nivel", nivelId);
		}
		
		if (listagem != null) {			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+sql+")");
			count.setParameter("ativo", Boolean.TRUE);
			
			if (ValidatorUtil.isNotEmpty(areaAvaliacaoId)) {
				count.setParameter("areaAvaliacaoId", areaAvaliacaoId);
			}
			
			if (ValidatorUtil.isNotEmpty(areaBasicaId)) {
				count.setParameter("areaBasicaId", areaBasicaId);
			}
			
			if (ValidatorUtil.isNotEmpty(modalidadeId)) {
				count.setParameter("modalidadeId", modalidadeId);
			}
			
			if (ValidatorUtil.isNotEmpty(tipoAvaliacaoId)) {
				count.setParameter("tipoAvaliacao", tipoAvaliacaoId);
			}
			
			if (ValidatorUtil.isNotEmpty(periodoAvaliacaoId)) {
				count.setParameter("periodo", periodoAvaliacaoId);
			}
			
			if (ValidatorUtil.isNotEmpty(emAssociacao)) {
				count.setParameter("tipoAvaliacaoAPCN", TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
			}
			
			if (ValidatorUtil.isNotEmpty(nivelId)) {
				count.setParameter("tipoAvaliacaoAPCN", TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
				count.setParameter("nivel", nivelId);
			}
			
			BigDecimal total = (BigDecimal) count.getSingleResult();
			listagem.setTotalRegistros(total.intValue());
			
			q.setMaxResults(listagem.getMaxResult());
			q.setFirstResult(listagem.getFirstResult());
		}
		
		List<ResultadoAnaliseIaDto> retorno = new ArrayList<ResultadoAnaliseIaDto>();
		List<Object[]> result = q.getResultList();
		for (Object[] obj : result) {
			int i = 0;
			
			long tipo = ParserUtil.parseLong(obj[i++]);
			String area = ParserUtil.parseString(obj[i++]);
			
			long id = ParserUtil.parseLong(obj[i++]);
			long numero = ParserUtil.parseLong(obj[i++]);
			long ano = ParserUtil.parseLong(obj[i++]);
			long idPrograma = ParserUtil.parseLong(obj[i++]);
			String nomePrograma = ParserUtil.parseString(obj[i++]);
			String codigoPrograma = ParserUtil.parseString(obj[i++]);
			String siglaIes = ParserUtil.parseString(obj[i++]);
			String nomeIes = ParserUtil.parseString(obj[i++]);
			String modalidade = ParserUtil.parseString(obj[i++]);
			
			AbstractFichaAvaliacao ficha = getFicha(tipo, id, numero, ano, idPrograma, nomePrograma, codigoPrograma,
					siglaIes, nomeIes, modalidade, area);
			
			ficha.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			ficha.getPreenchimentoFicha().setFichaAreaAvaliacao(new FichaAreaAvaliacao());
			ficha.getPreenchimentoFicha().setSituacao(new SituacaoFichaPreenchida());
			
			ficha.getPreenchimentoFicha().setId(ParserUtil.parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(0, ParserUtil.parseString(obj[i++])));
			
			Long reconId = ParserUtil.parseLong(obj[i++]);
			if (reconId > 0) {
				ficha.setEmReconsideracao(true);
			}
			
			Character solicitacaoLida = ParserUtil.parseCharacter(obj[i++]);
			
			String errors = ParserUtil.parseString(obj[i++]);
			Integer priorizacaoMax = ParserUtil.parseInteger(obj[i++]);
			Integer priorizacaoMedia = ParserUtil.parseInteger(obj[i++]);
			Integer priorizacaoMediana = ParserUtil.parseInteger(obj[i++]);
			String ocorrencias = ParserUtil.parseString(obj[i++]);
			String classificacoes = ParserUtil.parseString(obj[i++]);
			
			boolean analisesConcluidas = ParserUtil.parseBoolean(obj[i++]);
			Date ultimaAlteracao = ParserUtil.parseDate(obj[i++]);
			
			ResultadoAnaliseIaDto dto = new ResultadoAnaliseIaDto(ficha);
			dto.setSolicitacaoLida(solicitacaoLida.equals('1'));
			dto.setAnaliseConcluida(analisesConcluidas);
			dto.setUltimaAtualizacao(ultimaAlteracao);
			dto.setClassificacoes(classificacoes);
			dto.setPriorizacaoMax(priorizacaoMax);
			dto.setPriorizacaoMedia(priorizacaoMedia);
			dto.setPriorizacaoMediana(priorizacaoMediana);
			dto.setOcorrencias(ValidatorUtil.isNotEmpty(ocorrencias) && !"[]".equals(ocorrencias) ? ocorrencias : null);
			dto.setErros(errors);
			
			retorno.add(dto);			
		}
		return retorno;
	}
	
	private AbstractFichaAvaliacao getFicha(long tipo, long id, long numero, long ano, long idPrograma,
			String nomePrograma, String codigoPrograma, String siglaIes, String nomeIes, String modalidade,
			String area) {
		AbstractFichaAvaliacao ficha = null;
		if (tipo == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS) {
			ficha = new FichaAvaliacaoProposta();
			ficha.setId(id);
			((FichaAvaliacaoProposta) ficha).setProposta(new PropostaPrograma(1));
			((FichaAvaliacaoProposta) ficha).getProposta().setModalidade(new ProgramaModalidade());
			((FichaAvaliacaoProposta) ficha).getProposta().setIntituicaoEnsino(new PropostaInstituicaoEnsino());
			((FichaAvaliacaoProposta) ficha).getProposta().getIntituicaoEnsino().setInstituicao(new InstituicaoEnsino());
			
			((FichaAvaliacaoProposta) ficha).getProposta().setNumero(numero);
			((FichaAvaliacaoProposta) ficha).getProposta().setAno(ano);
			((FichaAvaliacaoProposta) ficha).getProposta().setNomePrograma(nomePrograma);
			if (idPrograma != 0) {
				((FichaAvaliacaoProposta) ficha).getProposta().setPrograma(new Programa(idPrograma));
				((FichaAvaliacaoProposta) ficha).getProposta().getPrograma().setNome(nomePrograma);
				((FichaAvaliacaoProposta) ficha).getProposta().getPrograma().setCodigo(codigoPrograma);
			}
			
			((FichaAvaliacaoProposta) ficha).getProposta().getIntituicaoEnsino().getInstituicao().setNmPessoa(nomeIes);
			((FichaAvaliacaoProposta) ficha).getProposta().getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino(siglaIes);
			((FichaAvaliacaoProposta) ficha).getProposta().getModalidade().setNome(modalidade);
			((FichaAvaliacaoProposta) ficha).getProposta().setAreaAvaliacao(new AreaAvaliacao(0, area));
		} else if (tipo == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS) {
			ficha = new FichaAvaliacaoPrograma();
			ficha.setId(id);
			
			((FichaAvaliacaoPrograma) ficha).setPrograma(new Programa());
			((FichaAvaliacaoPrograma) ficha).getPrograma().setModalidade(new ProgramaModalidade());
			((FichaAvaliacaoPrograma) ficha).getPrograma().setIesPrincipal(new InstituicaoEnsino());
			
			((FichaAvaliacaoPrograma) ficha).getPrograma().setId(idPrograma);
			((FichaAvaliacaoPrograma) ficha).getPrograma().setNome(nomePrograma);
			((FichaAvaliacaoPrograma) ficha).getPrograma().setCodigo(codigoPrograma);
			((FichaAvaliacaoPrograma) ficha).getPrograma().getModalidade().setNome(modalidade);
			((FichaAvaliacaoPrograma) ficha).getPrograma().getIesPrincipal().setNmPessoa(nomeIes);
			((FichaAvaliacaoPrograma) ficha).getPrograma().getIesPrincipal().setSgInstituicaoEnsino(siglaIes);
			((FichaAvaliacaoPrograma) ficha).getPrograma().setAreaConhecimento(new AreaConhecimento());
			((FichaAvaliacaoPrograma) ficha).getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(0, area));
		} else if (tipo == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER) {
			ficha = new FichaAvaliacaoMinterDinter();
			ficha.setId(id);
			
			((FichaAvaliacaoMinterDinter) ficha).setProposta(new PropostaMinterDinter());
			((FichaAvaliacaoMinterDinter) ficha).getProposta().setPrograma(new Programa());
			((FichaAvaliacaoMinterDinter) ficha).getProposta().setIesPromotora(new InstituicaoEnsino());
			
			((FichaAvaliacaoMinterDinter) ficha).getProposta().setNumeroProposta(numero);
			((FichaAvaliacaoMinterDinter) ficha).getProposta().setAnoProposta(ano);
			((FichaAvaliacaoMinterDinter) ficha).getProposta().setPrograma(new Programa(idPrograma));
			((FichaAvaliacaoMinterDinter) ficha).getProposta().getPrograma().setNome(nomePrograma);
			((FichaAvaliacaoMinterDinter) ficha).getProposta().getPrograma().setCodigo(codigoPrograma);
			((FichaAvaliacaoMinterDinter) ficha).getProposta().getPrograma().getModalidade().setNome(modalidade);

			((FichaAvaliacaoMinterDinter) ficha).getPrograma().setAreaConhecimento(new AreaConhecimento());
			((FichaAvaliacaoMinterDinter) ficha).getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(0, area));
			
			((FichaAvaliacaoMinterDinter) ficha).getProposta().getIesPromotora().setNmPessoa(nomeIes);
			((FichaAvaliacaoMinterDinter) ficha).getProposta().getIesPromotora().setSgInstituicaoEnsino(siglaIes);
		} else {
			throw new RuntimeException("Tipo de avaliação não suportado.");
		}
		return ficha;
	}
	
	public void criarSolicitacao(SolicitacaoAnaliseFichaDTO analiseFichaDTO, UsuarioSucupira usuarioLogado) throws DAOException {
		SolicitacaoAnaliseFicha solicitacaoAnaliseFicha = findByExactField(SolicitacaoAnaliseFicha.class, "idFichaAvaliacaoPreenchida", analiseFichaDTO.getIdFichaPreenchida());

		String dados = null;
		if (analiseFichaDTO.getDados() != null) {			
			ObjectMapper mapper = new ObjectMapper();
			try {
				dados = mapper.writeValueAsString(analiseFichaDTO.getDados());
			} catch (JsonProcessingException e) {
                LoggerFactory.getLogger(AnaliseFichaDao.class).error("Erro ao criar a Solicitação.", e.getMessage());
			}
		}
		
		if ( solicitacaoAnaliseFicha == null ) {
			solicitacaoAnaliseFicha = new SolicitacaoAnaliseFicha();
			solicitacaoAnaliseFicha.setNumeroSolicitacaoDavi( analiseFichaDTO.getIdSolicitacaoFicha() );
			solicitacaoAnaliseFicha.setIdFichaAvaliacaoPreenchida( analiseFichaDTO.getIdFichaPreenchida() );
			solicitacaoAnaliseFicha.setDhSolicitacao(new Date());
			solicitacaoAnaliseFicha.setDhUltimaAlteracao(new Date());
			solicitacaoAnaliseFicha.setDsUsuarioUltimaAlteracao(usuarioLogado.getLogin());
			solicitacaoAnaliseFicha.setDadosAnalise(dados);
			solicitacaoAnaliseFicha.setLida(false);

			save(solicitacaoAnaliseFicha);
			criarResultadoFicha(analiseFichaDTO, solicitacaoAnaliseFicha, usuarioLogado);
		} else {
			Long antigaSolicitacao = solicitacaoAnaliseFicha.getId(); 
			solicitacaoAnaliseFicha.setDhUltimaAlteracao(new Date());
			solicitacaoAnaliseFicha.setDsUsuarioUltimaAlteracao(usuarioLogado.getLogin());			
			solicitacaoAnaliseFicha.setNumeroSolicitacaoDavi( analiseFichaDTO.getIdSolicitacaoFicha() );
			solicitacaoAnaliseFicha.setDadosAnalise(dados);
			solicitacaoAnaliseFicha.setLida(false);
					
			update(solicitacaoAnaliseFicha);		
			atualizarResultadoFicha(analiseFichaDTO, solicitacaoAnaliseFicha, usuarioLogado, antigaSolicitacao);
		}
	}
	
	private void atualizarResultadoFicha(SolicitacaoAnaliseFichaDTO analiseFichaDTO, SolicitacaoAnaliseFicha solicitacaoAnaliseFicha, UsuarioSucupira usuarioLogado, Long antigaSolicitacao) throws DAOException {

		List<ResultadoAnaliseFicha> resultadoAnaliseFichas = findByFields(ResultadoAnaliseFicha.class, new String[]{"solicitaoAnaliseFicha.id"}, new Object[]{antigaSolicitacao});
		for (int i = 0; i < analiseFichaDTO.getTiposAnalise().size(); i++) {
			SolicitacaoTipoAnaliseDTO sol = analiseFichaDTO.getTiposAnalise().get(i);
			
			ResultadoAnaliseFicha resultadoAnaliseFicha = new ResultadoAnaliseFicha();
			resultadoAnaliseFicha.setDhUltimaAlteracao(new Date());
			resultadoAnaliseFicha.setSolicitaoAnaliseFicha(new SolicitacaoAnaliseFicha());
			resultadoAnaliseFicha.getSolicitaoAnaliseFicha().setId(solicitacaoAnaliseFicha.getId());
			resultadoAnaliseFicha.setDsUsuarioUltimaAlteracao(usuarioLogado.getLogin());
			resultadoAnaliseFicha.setTipoAnalise(sol.getTipoAnaliseId());
			resultadoAnaliseFicha.setTipoModeloAnalise(sol.getModeloTipoAnaliseId());
			resultadoAnaliseFicha.setQuantidadeOcorrencia(-1);

			//If para reaproveitar os Ids pra não sair gerando id sempre que um novo processamento para uma mesma ficha for solicitado.
			if ( !resultadoAnaliseFichas.isEmpty() ) {
				ResultadoAnaliseFicha resultadoAnterior = null;
				for (ResultadoAnaliseFicha resultado : resultadoAnaliseFichas) {
					if (resultado.getTipoAnalise() == sol.getTipoAnaliseId()
							&& resultado.getTipoModeloAnalise() == sol.getModeloTipoAnaliseId()) {
						resultadoAnterior = resultado;
						break;
					}
				}
				
				if (resultadoAnterior == null) {
					save(resultadoAnaliseFicha);
					continue;
				}
				
				detach(resultadoAnterior);
				resultadoAnaliseFicha.setId( resultadoAnterior.getId() );
			}
			
			saveOrUpdate(resultadoAnaliseFicha);	
		}
		
	}

	private void criarResultadoFicha(SolicitacaoAnaliseFichaDTO analiseFichaDTO, SolicitacaoAnaliseFicha solicitacaoAnaliseFicha, UsuarioSucupira usuarioLogado) throws DAOException {
		for (SolicitacaoTipoAnaliseDTO tipoAnalise : analiseFichaDTO.getTiposAnalise()) {
			ResultadoAnaliseFicha resultadoAnaliseFicha = new ResultadoAnaliseFicha();
			resultadoAnaliseFicha.setDhUltimaAlteracao(new Date());
			resultadoAnaliseFicha.setSolicitaoAnaliseFicha(new SolicitacaoAnaliseFicha());
			resultadoAnaliseFicha.getSolicitaoAnaliseFicha().setId(solicitacaoAnaliseFicha.getId());
			resultadoAnaliseFicha.setDsUsuarioUltimaAlteracao(usuarioLogado.getLogin());
			resultadoAnaliseFicha.setTipoAnalise(tipoAnalise.getTipoAnaliseId());
			if (tipoAnalise.getModeloTipoAnaliseId() != 0)
				resultadoAnaliseFicha.setTipoModeloAnalise(tipoAnalise.getModeloTipoAnaliseId());
			resultadoAnaliseFicha.setQuantidadeOcorrencia(-1);
			
			save(resultadoAnaliseFicha);
		}
	}

	public void atualizarProcessamento(ResultadoAnaliseFicha resultadoAnaliseFicha) throws DAOException {
		update(resultadoAnaliseFicha);
	}
	
	public List<ResultadoAnaliseFicha> findAllResultadoAnaliseNaoAtualizadosByTipoAnaliseId(Collection<Long> tipoAnaliseId){
		String sql = "SELECT raf, saf FROM ResultadoAnaliseFicha raf "+
					 " JOIN raf.solicitaoAnaliseFicha saf " +
					 " WHERE raf.quantidadeOcorrencia = -1 ";
		if (tipoAnaliseId != null && !tipoAnaliseId.isEmpty()) {
			sql += " AND "+SQLUtil.gerarStringIn("raf.tipoAnalise", tipoAnaliseId);
		}
		sql += " ORDER BY saf.dhSolicitacao DESC";
		Query q = getEntityManager().createQuery(sql);
		List<Object[]> result = q.getResultList();
		List<ResultadoAnaliseFicha> retorno = new ArrayList<>();
		for (Object[] obj : result) {
			ResultadoAnaliseFicha raf = (ResultadoAnaliseFicha) obj[0];
			SolicitacaoAnaliseFicha saf = (SolicitacaoAnaliseFicha) obj[1];
			
			raf.setSolicitaoAnaliseFicha(saf);
			retorno.add(raf);
		}
		return retorno;
	}

	public SolicitacaoAnaliseFicha findByPreenchimentoFichaId(long preenchimentoFichaId) {
		return findByExactField(SolicitacaoAnaliseFicha.class, "idFichaAvaliacaoPreenchida", preenchimentoFichaId);
	}
}