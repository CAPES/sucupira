package br.gov.capes.sucupira.avaliacao.analise_ficha.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ParserUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dto.ResultadoAnaliseDto;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreencMetadado;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreencItemQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQualidade;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.GrupoConceito;
import br.gov.capes.sucupira.avaliacao.dominio.ItemGrupoConceito;
import br.gov.capes.sucupira.avaliacao.dominio.QuesitoFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

public class FichaAvaliacaoPreenchidaDao extends GenericDao{
	
	public List<ResultadoAnaliseDto> findResultadoAnalise(long tipoAvaliacaoId, long periodoAvaliacaoId, 
			long areaAvaliacaoId, long areaBasicaId, List<Long> situacaoId, long modalidadeId, long modeloId){
		String sql = " SELECT etapa.ID_TP_AVALIACAO, faa.ID_AREA_AVALIACAO, ficha.ID, " +
					"	ficha.NUMERO, ficha.ANO, ficha.ID_PROGRAMA, ficha.NM_PROGRAMA, ficha.CD_PROGRAMA, " + 
					"	ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA, modalidade.NM_PROGRAMA_MODALIDADE, " +
					"	ficha.NIVEL, areaAvaliacao.NM_AREA_AVALIACAO, areaBasica.NM_AREA_CONHECIMENTO, " + 
					"	ficha.ID_PREENCHIMENTO, tipo.DS_TP_SITUACAO_FICHA_PREENCHID, recon.ID_RECONSIDERACAO, " +
					"	modelo.ID_MODELO_ANALISE_FICHA, modelo.NM_MODELO_ANALISE, " +
					"	raf.TX_RESULTADO" +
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
					"				niveis.nivel AS NIVEL, " +
					"				programa.ID_AREA_CONHECIMENTO_ATUAL AS ID_AREA_BASICA," + 
					"				areaBasica.ID_AREA_AVALIACAO AS ID_AREA_AVALIACAO, " +
					"				programaIes.ID_INSTITUICAO_ENSINO AS ID_INSTITUICAO_ENSINO " + 
					"		FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " + 
					"		JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " + 
					"		JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " + 
					"			AND programaIes.IN_IES_PRINCIPAL = 1 " +
					"		JOIN CORPORATIVO.AREA_CONHECIMENTO areaBasica ON areaBasica.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					"		LEFT JOIN (" + 
					"					SELECT curso.ID_PROGRAMA, " + 
					"						   LISTAGG(SUBSTR(grau.NM_GRAU_ACADEMICO,0,1),'/') WITHIN GROUP (ORDER BY grau.ID_GRAU_ACADEMICO ) AS NIVEL " + 
					"					FROM CURSO.CURSO_PPG curso " + 
					"					JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO " + 
					"					JOIN PPG_GESTAO.CURSO_SITUACAO sit ON sit.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL " + 
					"						AND sit.ID_TIPO_SITUACAO = :situacaoCurso " + 
					"					GROUP BY curso.ID_PROGRAMA " + 
					"				) niveis ON niveis.ID_PROGRAMA = programa.ID_PROGRAMA " + 
					"		UNION " + 
					"		SELECT fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA AS ID, " + 
					"				fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA AS ID_PREENCHIMENTO, " + 
					"				proposta.NR_SOLICITACAO AS NUMERO, " + 
					"				proposta.AN_SOLICITACAO AS ANO, " +
					"				programa.ID_PROGRAMA AS ID_PROGRAMA, " + 
					"				COALESCE(programa.NM_PROGRAMA, proposta.NM_PROGRAMA ) AS NM_PROGRAMA, " + 
					"				programa.CD_PROGRAMA_PPG AS CD_PROGRAMA, " + 
					"				proposta.ID_PROGRAMA_MODALIDADE AS ID_PROGRAMA_MODALIDADE, " +
					"				niveis.nivel AS NIVEL, " +
					"				proposta.ID_AREA_CONHECIMENTO AS ID_AREA_BASICA, " +
					"				proposta.ID_AREA_AVALIACAO AS ID_AREA_AVALIACAO, " + 
					"				propostaIes.ID_INSTITUICAO_ENSINO AS ID_INSTITUICAO_ENSINO " + 
					"		FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta " + 
					"		JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA  " + 
					"		JOIN PPG_PCN.PROP_PROGRAMA_IES propostaIes ON propostaIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " + 
					"			AND propostaIes.IN_IES_PRINCIPAL = 1 " + 
					"		LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA " +
					"	    LEFT JOIN ( " + 
					"				SELECT pc.ID_PROP_PROGRAMA, " + 
					"					   LISTAGG(SUBSTR(grau.NM_GRAU_ACADEMICO,0,1),'/') WITHIN GROUP (ORDER BY grau.ID_GRAU_ACADEMICO ) AS NIVEL " + 
					"				FROM PPG_PCN.PROP_CURSO pc " + 
					"				JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = pc.ID_GRAU_ACADEMICO " + 
					"				GROUP BY pc.ID_PROP_PROGRAMA " + 
					"			) niveis ON niveis.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " + 
					"		UNION " + 
					"		SELECT fichaMinter.ID_FICHA_AVAL_MINTER_DINTER AS ID, " + 
					"				fichaMinter.ID_FICHA_AVALIACAO_PREENCHIDA AS ID_PREENCHIMENTO, " + 
					"				projeto.NR_PROP_MINTER_DINTER AS NUMERO, " + 
					"				projeto.AN_PROP_MINTER_DINTER AS ANO, " +
					"				programa.ID_PROGRAMA AS ID_PROGRAMA," + 
					"				programa.NM_PROGRAMA AS NM_PROGRAMA, " + 
					"				programa.CD_PROGRAMA_PPG AS CD_PROGRAMA, " + 
					"				programa.ID_PROGRAMA_MODALIDADE AS ID_PROGRAMA_MODALIDADE, " +
					"				niveis.nivel AS NIVEL, " +
					"				programa.ID_AREA_CONHECIMENTO_ATUAL AS ID_AREA_BASICA, " +
					"				areaBasica.ID_AREA_AVALIACAO AS ID_AREA_AVALIACAO, " + 
					"				projeto.ID_IES_PROMOTORA AS ID_INSTITUICAO_ENSINO " + 
					"		FROM PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaMinter " + 
					"		JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto ON projeto.ID_PROPOSTA_MINTER_DINTER = fichaMinter.ID_PROPOSTA_MINTER_DINTER " + 
					"		JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = projeto.ID_PROGRAMA " +
					"		JOIN CORPORATIVO.AREA_CONHECIMENTO areaBasica ON areaBasica.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " + 
					"		LEFT JOIN (" + 
					"					SELECT curso.ID_PROGRAMA, " + 
					"						   LISTAGG(SUBSTR(grau.NM_GRAU_ACADEMICO,0,1),'/') WITHIN GROUP (ORDER BY grau.ID_GRAU_ACADEMICO ) AS NIVEL " + 
					"					FROM CURSO.CURSO_PPG curso " + 
					"					JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO " + 
					"					JOIN PPG_GESTAO.CURSO_SITUACAO sit ON sit.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL " + 
					"						AND sit.ID_TIPO_SITUACAO = :situacaoCurso " + 
					"					GROUP BY curso.ID_PROGRAMA " + 
					"				) niveis ON niveis.ID_PROGRAMA = programa.ID_PROGRAMA " + 
					"	) ficha ON ficha.ID_PREENCHIMENTO = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
					"	LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO recon ON recon.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " + 
					"	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = ficha.ID_INSTITUICAO_ENSINO " + 
					"	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					"	JOIN CORPORATIVO.AREA_AVALIACAO areaAvaliacao ON areaAvaliacao.ID_AREA_AVALIACAO = ficha.ID_AREA_AVALIACAO " +
					"	JOIN CORPORATIVO.AREA_CONHECIMENTO areaBasica ON areaBasica.ID_AREA_CONHECIMENTO = ficha.ID_AREA_BASICA " + 
					"	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = ficha.ID_PROGRAMA_MODALIDADE " +
					"	JOIN ppg_avaliacao.sol_analise_ficha saf ON saf.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " + 
					"	JOIN ppg_avaliacao.resultado_analise_ficha raf ON raf.ID_SOL_ANALISE_FICHA = saf.ID_SOL_ANALISE_FICHA " + 
					"	JOIN PPG_AVALIACAO.MODELO_ANALISE_FICHA modelo ON modelo.NR_TIPO_ANALISE = raf.TP_ANALISE " + 
					"		AND modelo.NR_MODELO_TIPO_ANALISE = COALESCE(raf.TP_MODELO_ANALISE,0) " +
					"		AND modelo.IN_ATIVO = :ativo " +
					" WHERE raf.QT_OCORRENCIA > 0 " +
					"	AND faa.ID_AREA_AVALIACAO = :areaAvaliacaoId " +
					"	AND "+SQLUtil.gerarStringIn("tipo.ID_TP_SITUACAO_FICHA_PREENCHID", situacaoId);
		
		if (ValidatorUtil.isNotEmpty(tipoAvaliacaoId))
			sql += "	AND etapa.ID_TP_AVALIACAO = :tipoAvaliacaoId ";
		
		if (ValidatorUtil.isNotEmpty(periodoAvaliacaoId))
			sql += "	AND etapa.ID_PERIODO_AVALIACAO = :periodoAvaliacaoId ";
		
		if (ValidatorUtil.isNotEmpty(areaBasicaId))
			sql += "	AND areaBasica.ID_AREA_CONHECIMENTO = :areaBasicaId ";
		
		if (ValidatorUtil.isNotEmpty(modalidadeId))
			sql += "	AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidadeId ";
		
		if (ValidatorUtil.isNotEmpty(modeloId))
			sql += "	AND modelo.ID_MODELO_ANALISE_FICHA = :modeloId ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ativo", Boolean.TRUE);
		q.setParameter("situacaoCurso", TipoSituacao.EM_FUNCIONAMENTO);
		q.setParameter("areaAvaliacaoId", areaAvaliacaoId);
		
		if (ValidatorUtil.isNotEmpty(tipoAvaliacaoId))
			q.setParameter("tipoAvaliacaoId", tipoAvaliacaoId);
		
		if (ValidatorUtil.isNotEmpty(periodoAvaliacaoId))
			q.setParameter("periodoAvaliacaoId", periodoAvaliacaoId);
		
		if (ValidatorUtil.isNotEmpty(areaBasicaId))
			q.setParameter("areaBasicaId", areaBasicaId);
		
		if (ValidatorUtil.isNotEmpty(modalidadeId))
			q.setParameter("modalidadeId", modalidadeId);
		
		if (ValidatorUtil.isNotEmpty(modeloId))
			q.setParameter("modeloId", modeloId);
		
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
			String niveis = ParserUtil.parseString(obj[i++]);
			String areaAvaliacao = ParserUtil.parseString(obj[i++]);
			String areaBasica = ParserUtil.parseString(obj[i++]);
			
			AbstractFichaAvaliacao ficha = getFicha(tipo, id, numero, ano, idPrograma, nomePrograma, codigoPrograma,
					siglaIes, nomeIes, modalidade, areaAvaliacao, areaBasica);
			
			ficha.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			ficha.getPreenchimentoFicha().setFichaAreaAvaliacao(new FichaAreaAvaliacao());
			ficha.getPreenchimentoFicha().setSituacao(new SituacaoFichaPreenchida());
			
			ficha.getPreenchimentoFicha().setId(ParserUtil.parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(0, ParserUtil.parseString(obj[i++])));
			
			Object recon = obj[i++];
			if (recon != null) {
				ficha.setEmReconsideracao(true);
				ficha.getPreenchimentoFicha().setReconsideracao(new Reconsideracao());
				ficha.getPreenchimentoFicha().getReconsideracao().setId(ParserUtil.parseLong(recon));
			}
			
			ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().setArea(new AreaAvaliacao(area));
			
			ResultadoAnaliseDto dto = new ResultadoAnaliseDto(ficha);
			dto.setNiveis(niveis);
			
			long modeloAnaliseId = parseLong(obj[i++]);
			String modeloAnalise = parseString(obj[i++]);
			String resultado = parseString(obj[i++]);
			
			if (!dto.getModelosAnalise().containsKey(modeloAnaliseId)) {
				dto.getModelosAnalise().put(modeloAnaliseId, modeloAnalise);
			}
			
			if (!dto.getResultadosAnalise().containsKey(modeloAnaliseId)) {
				dto.getResultadosAnalise().put(modeloAnaliseId, resultado);
			}
			
			if (retorno.contains(dto)) {
				int index = retorno.indexOf(dto);
				retorno.get(index).getModelosAnalise().putAll(dto.getModelosAnalise());
				retorno.get(index).getResultadosAnalise().putAll(dto.getResultadosAnalise());
			} else {				
				retorno.add(dto);
			}
			
		}
		return retorno;
	}

	private AbstractFichaAvaliacao getFicha(long tipo, long id, long numero, long ano, long idPrograma,
			String nomePrograma, String codigoPrograma, String siglaIes, String nomeIes, String modalidade,
			String areaAvaliacao, String areaBasica) {
		AbstractFichaAvaliacao ficha = null;
		if (tipo == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS) {
			ficha = new FichaAvaliacaoProposta();
			ficha.setId(id);
			((FichaAvaliacaoProposta) ficha).setProposta(new PropostaPrograma(1));
			((FichaAvaliacaoProposta) ficha).getProposta().setModalidade(new ProgramaModalidade());
			((FichaAvaliacaoProposta) ficha).getProposta().setAreaAvaliacao(new AreaAvaliacao());
			((FichaAvaliacaoProposta) ficha).getProposta().setAreaConhecimento(new AreaConhecimento());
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
			((FichaAvaliacaoProposta) ficha).getProposta().getAreaAvaliacao().setNome(areaAvaliacao);
			((FichaAvaliacaoProposta) ficha).getProposta().getAreaConhecimento().setNome(areaBasica);
		} else if (tipo == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS) {
			ficha = new FichaAvaliacaoPrograma();
			ficha.setId(id);
			
			((FichaAvaliacaoPrograma) ficha).setPrograma(new Programa());
			((FichaAvaliacaoPrograma) ficha).getPrograma().setModalidade(new ProgramaModalidade());
			((FichaAvaliacaoPrograma) ficha).getPrograma().setAreaConhecimento(new AreaConhecimento());
			((FichaAvaliacaoPrograma) ficha).getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			((FichaAvaliacaoPrograma) ficha).getPrograma().setIesPrincipal(new InstituicaoEnsino());
			
			((FichaAvaliacaoPrograma) ficha).getPrograma().setId(idPrograma);
			((FichaAvaliacaoPrograma) ficha).getPrograma().setNome(nomePrograma);
			((FichaAvaliacaoPrograma) ficha).getPrograma().setCodigo(codigoPrograma);
			((FichaAvaliacaoPrograma) ficha).getPrograma().getModalidade().setNome(modalidade);
			((FichaAvaliacaoPrograma) ficha).getPrograma().getIesPrincipal().setNmPessoa(nomeIes);
			((FichaAvaliacaoPrograma) ficha).getPrograma().getIesPrincipal().setSgInstituicaoEnsino(siglaIes);
			((FichaAvaliacaoPrograma) ficha).getPrograma().getAreaConhecimento().setNome(areaBasica);
			((FichaAvaliacaoPrograma) ficha).getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome(areaAvaliacao);
		} else if (tipo == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER) {
			ficha = new FichaAvaliacaoMinterDinter();
			ficha.setId(id);
			
			((FichaAvaliacaoMinterDinter) ficha).setProposta(new PropostaMinterDinter());
			((FichaAvaliacaoMinterDinter) ficha).getProposta().setPrograma(new Programa());
			((FichaAvaliacaoMinterDinter) ficha).getProposta().getPrograma().setModalidade(new ProgramaModalidade());
			((FichaAvaliacaoMinterDinter) ficha).getProposta().getPrograma().setAreaConhecimento(new AreaConhecimento());
			((FichaAvaliacaoMinterDinter) ficha).getProposta().getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			((FichaAvaliacaoMinterDinter) ficha).getProposta().setIesPromotora(new InstituicaoEnsino());
			
			((FichaAvaliacaoMinterDinter) ficha).getProposta().setNumeroProposta(numero);
			((FichaAvaliacaoMinterDinter) ficha).getProposta().setAnoProposta(ano);
			((FichaAvaliacaoMinterDinter) ficha).getProposta().setPrograma(new Programa(idPrograma));
			((FichaAvaliacaoMinterDinter) ficha).getProposta().getPrograma().setNome(nomePrograma);
			((FichaAvaliacaoMinterDinter) ficha).getProposta().getPrograma().setCodigo(codigoPrograma);
			((FichaAvaliacaoMinterDinter) ficha).getProposta().getPrograma().getModalidade().setNome(modalidade);
			((FichaAvaliacaoMinterDinter) ficha).getProposta().getPrograma().getAreaConhecimento().setNome(areaBasica);
			((FichaAvaliacaoMinterDinter) ficha).getProposta().getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome(areaAvaliacao);
			
			((FichaAvaliacaoMinterDinter) ficha).getProposta().getIesPromotora().setNmPessoa(nomeIes);
			((FichaAvaliacaoMinterDinter) ficha).getProposta().getIesPromotora().setSgInstituicaoEnsino(siglaIes);
		} else {
			throw new RuntimeException("Tipo de avaliação não suportado.");
		}
		return ficha;
	}
	
	private static String FROM = 
			" FROM PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento " + 
			"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO fa ON fa.ID_FICHA_AVALIACAO = preenchimento.ID_FICHA_AVALIACAO " + 
			"	JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO faa ON faa.ID_FICHA_AREA_AVALIACAO = preenchimento.ID_FICHA_AREA_AVALIACAO " + 
			"	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = fa.ID_ETAPA_AVALIACAO " + 
			"	JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA situacao ON situacao.ID_SITUACAO_FICHA_PREENCHIDA = preenchimento.ID_SITUACAO_FICHA_PREENCHIDA " + 
			"	JOIN ( " + 
			"		SELECT fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA AS ID, " + 
			"				fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA AS ID_PREENCHIMENTO, " + 
			"				0 AS NUMERO, " + 
			"				0 AS ANO, " + 
			"				programa.ID_PROGRAMA AS ID_PROGRAMA, " +
			"				programa.NM_PROGRAMA AS NM_PROGRAMA, " + 
			"				programa.CD_PROGRAMA_PPG AS CD_PROGRAMA, " + 
			"				programa.ID_PROGRAMA_MODALIDADE AS ID_PROGRAMA_MODALIDADE, " +
			"				programa.ID_AREA_CONHECIMENTO_ATUAL AS ID_AREA_BASICA," + 
			"				areaBasica.ID_AREA_AVALIACAO AS ID_AREA_AVALIACAO, " +
			"				programaIes.ID_INSTITUICAO_ENSINO AS ID_INSTITUICAO_ENSINO " + 
			"		FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " + 
			"		JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " + 
			"		JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " + 
			"			AND programaIes.IN_IES_PRINCIPAL = 1 " +
			"		JOIN CORPORATIVO.AREA_CONHECIMENTO areaBasica ON areaBasica.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
			"		UNION " + 
			"		SELECT fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA AS ID, " + 
			"				fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA AS ID_PREENCHIMENTO, " + 
			"				proposta.NR_SOLICITACAO AS NUMERO, " + 
			"				proposta.AN_SOLICITACAO AS ANO, " +
			"				programa.ID_PROGRAMA AS ID_PROGRAMA, " + 
			"				COALESCE(programa.NM_PROGRAMA, proposta.NM_PROGRAMA ) AS NM_PROGRAMA, " + 
			"				programa.CD_PROGRAMA_PPG AS CD_PROGRAMA, " + 
			"				proposta.ID_PROGRAMA_MODALIDADE AS ID_PROGRAMA_MODALIDADE, " +
			"				proposta.ID_AREA_CONHECIMENTO AS ID_AREA_BASICA, " +
			"				proposta.ID_AREA_AVALIACAO AS ID_AREA_AVALIACAO, " + 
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
			"				programa.ID_AREA_CONHECIMENTO_ATUAL AS ID_AREA_BASICA, " +
			"				areaBasica.ID_AREA_AVALIACAO AS ID_AREA_AVALIACAO, " + 
			"				projeto.ID_IES_PROMOTORA AS ID_INSTITUICAO_ENSINO " + 
			"		FROM PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaMinter " + 
			"		JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto ON projeto.ID_PROPOSTA_MINTER_DINTER = fichaMinter.ID_PROPOSTA_MINTER_DINTER " + 
			"		JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = projeto.ID_PROGRAMA " +
			"		JOIN CORPORATIVO.AREA_CONHECIMENTO areaBasica ON areaBasica.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " + 
			"	) ficha ON ficha.ID_PREENCHIMENTO = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " ;
	
	private String getWhere(long tipoAvaliacaoId, long periodoAvaliacaoId, 
			long areaAvaliacaoId, long areaBasicaId, List<Long> situacaoId, long modalidadeId) {
		
		String where = "WHERE 1 = 1 " + 
				"	AND faa.ID_AREA_AVALIACAO = :areaAvaliacaoId " +
				"	AND " +SQLUtil.gerarStringIn("situacao.ID_TP_SITUACAO_FICHA_PREENCH", situacaoId) +
				"	AND EXISTS ( " + 
				"		SELECT 1 FROM ppg_avaliacao.sol_analise_ficha saf " + 
				"		JOIN ppg_avaliacao.resultado_analise_ficha raf ON raf.ID_SOL_ANALISE_FICHA = saf.ID_SOL_ANALISE_FICHA " + 
				"			AND raf.QT_OCORRENCIA > 0 " + 
				"		JOIN PPG_AVALIACAO.MODELO_ANALISE_FICHA modelo ON modelo.NR_TIPO_ANALISE = raf.TP_ANALISE " + 
				"			AND modelo.NR_MODELO_TIPO_ANALISE = COALESCE(raf.TP_MODELO_ANALISE,0) " + 
				"			AND modelo.IN_ATIVO = :ativo " + 
				"		WHERE saf.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " + 
				"	)"; 
		
		if (ValidatorUtil.isNotEmpty(tipoAvaliacaoId))
			where += "	AND etapa.ID_TP_AVALIACAO = :tipoAvaliacaoId ";
		
		if (ValidatorUtil.isNotEmpty(periodoAvaliacaoId))
			where += "	AND etapa.ID_PERIODO_AVALIACAO = :periodoAvaliacaoId ";
		
		if (ValidatorUtil.isNotEmpty(areaBasicaId))
			where += "	AND ficha.ID_AREA_BASICA = :areaBasicaId ";
		
		if (ValidatorUtil.isNotEmpty(modalidadeId))
			where += "	AND ficha.ID_PROGRAMA_MODALIDADE = :modalidadeId ";
		
		return where;
	}
	
	private void populateQuery(Query q, long tipoAvaliacaoId, long periodoAvaliacaoId, 
			long areaAvaliacaoId, long areaBasicaId, long modalidadeId) {
		
		q.setParameter("ativo", Boolean.TRUE);
		q.setParameter("areaAvaliacaoId", areaAvaliacaoId);
		
		if (ValidatorUtil.isNotEmpty(tipoAvaliacaoId))
			q.setParameter("tipoAvaliacaoId", tipoAvaliacaoId);
		
		if (ValidatorUtil.isNotEmpty(periodoAvaliacaoId))
			q.setParameter("periodoAvaliacaoId", periodoAvaliacaoId);
		
		if (ValidatorUtil.isNotEmpty(areaBasicaId))
			q.setParameter("areaBasicaId", areaBasicaId);
		
		if (ValidatorUtil.isNotEmpty(modalidadeId))
			q.setParameter("modalidadeId", modalidadeId);

	}
	
	public AbstractFichaAvaliacao findFichaByFichaAvaliacaoPreenchidaId(long preenchimentoId) {
		String sql = "SELECT etapa.ID_TP_AVALIACAO, "+
					" ficha.ID, ficha.NUMERO, ficha.ANO, ficha.ID_PROGRAMA, ficha.NM_PROGRAMA, ficha.CD_PROGRAMA, " + 
					" ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA "+
					FROM+
					"	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = ficha.ID_INSTITUICAO_ENSINO " + 
					"	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO "+
					" WHERE ficha.ID_PREENCHIMENTO = :preenchimentoId ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("preenchimentoId", preenchimentoId);
		
		List<Object[]> result = q.getResultList();
		for (Object[] obj : result) {
			int i = 0;
			
			long tipo = ParserUtil.parseLong(obj[i++]);
			
			long id = ParserUtil.parseLong(obj[i++]);
			long numero = ParserUtil.parseLong(obj[i++]);
			long ano = ParserUtil.parseLong(obj[i++]);
			long idPrograma = ParserUtil.parseLong(obj[i++]);
			String nomePrograma = ParserUtil.parseString(obj[i++]);
			String codigoPrograma = ParserUtil.parseString(obj[i++]);
			String siglaIes = ParserUtil.parseString(obj[i++]);
			String nomeIes = ParserUtil.parseString(obj[i++]);
			
			return getFicha(tipo,id, numero, ano, idPrograma, nomePrograma, codigoPrograma, siglaIes, nomeIes, null, null, null);
		}
		
		return null;
	}
	
	public List<FichaAvaliacaoPreenchida> findPreenchimentos(long tipoAvaliacaoId, long periodoAvaliacaoId, 
			long areaAvaliacaoId, long areaBasicaId, List<Long> situacaoId, long modalidadeId) {
		String sql = "SELECT ficha.ID_PREENCHIMENTO, " + 
				"	preenchimento.VL_NOTA_MESTRADO AS NOTA_MESTRADO, preenchimento.VL_NOTA_DOUTORADO AS NOTA_DOUTORADO, " +
				"   preenchimento.VL_NOTA_CTC AS NOTA_MESTRADO_CTC, preenchimento.VL_NOTA_DOUTORADO_CTC AS NOTA_DOUTORADO_CTC, " + 
				"	preenchimento.TX_CONCEITO_NOTA AS PARECER, preenchimento.TX_JUSTIFICATIVA_CTC AS PARECER_CTC, " + 
				"	recon.ID_RECONSIDERACAO, " + 
				"	recon.VL_NOTA_MESTRADO, recon.VL_NOTA_DOUTORADO, recon.VL_NOTA_MESTRADO_CTC, recon.VL_NOTA_DOUTORADO_CTC, " + 
				"	recon.TX_JUSTIFICATIVA, recon.TX_JUSTIFICATIVA_CTC "+
				FROM +
				" LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO recon ON recon.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA "+
				getWhere(tipoAvaliacaoId, periodoAvaliacaoId, areaAvaliacaoId, areaBasicaId, situacaoId, modalidadeId);
		
		Query q = getEntityManager().createNativeQuery(sql);
		populateQuery(q, tipoAvaliacaoId, periodoAvaliacaoId, areaAvaliacaoId, areaBasicaId, modalidadeId);
		
		List<FichaAvaliacaoPreenchida> retorno = new ArrayList<FichaAvaliacaoPreenchida>();
		List<Object[]> result = q.getResultList();
		for (Object[] obj : result) {
			int i = 0;
			
			FichaAvaliacaoPreenchida preenchimento = new FichaAvaliacaoPreenchida();
			preenchimento.setId(ParserUtil.parseLong(obj[i++]));
			preenchimento.setNota(ParserUtil.parseLong(obj[i++]));
			preenchimento.setNotaDoutorado(ParserUtil.parseLong(obj[i++]));
			preenchimento.setNotaCtc(ParserUtil.parseLong(obj[i++]));
			preenchimento.setNotaDoutoradoCtc(ParserUtil.parseLong(obj[i++]));
			preenchimento.setConceitoNota(ParserUtil.parseString(obj[i++]));
			preenchimento.setJustificativaCtc(ParserUtil.parseString(obj[i++]));
			
			Object idRecon = obj[i++];
			if (idRecon != null) {
				preenchimento.setReconsideracao(new Reconsideracao());
				preenchimento.getReconsideracao().setId(ParserUtil.parseLong(idRecon));
				preenchimento.getReconsideracao().setNotaMestrado(ParserUtil.parseLong(obj[i++]));
				preenchimento.getReconsideracao().setNotaDoutorado(ParserUtil.parseLong(obj[i++]));
				preenchimento.getReconsideracao().setNotaMestradoCtc(ParserUtil.parseLong(obj[i++]));
				preenchimento.getReconsideracao().setNotaDoutoradoCtc(ParserUtil.parseLong(obj[i++]));
				preenchimento.getReconsideracao().setJustificativa(ParserUtil.parseString(obj[i++]));
				preenchimento.getReconsideracao().setJustificativaCtc(ParserUtil.parseString(obj[i++]));
			}
			
			retorno.add(preenchimento);
		}
		return retorno;
	}
	
	public FichaAvaliacaoPreenchida findPreenchimentoById(long id) {
		String sql = "SELECT preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA, " + 
				"	preenchimento.VL_NOTA_MESTRADO AS NOTA_MESTRADO, preenchimento.VL_NOTA_DOUTORADO AS NOTA_DOUTORADO, " +
				"   preenchimento.VL_NOTA_CTC AS NOTA_MESTRADO_CTC, preenchimento.VL_NOTA_DOUTORADO_CTC AS NOTA_DOUTORADO_CTC, " + 
				"	preenchimento.TX_CONCEITO_NOTA AS PARECER, preenchimento.TX_JUSTIFICATIVA_CTC AS PARECER_CTC, " + 
				"	recon.ID_RECONSIDERACAO, " + 
				"	recon.VL_NOTA_MESTRADO, recon.VL_NOTA_DOUTORADO, recon.VL_NOTA_MESTRADO_CTC, recon.VL_NOTA_DOUTORADO_CTC, " + 
				"	recon.TX_JUSTIFICATIVA, recon.TX_JUSTIFICATIVA_CTC "+
				" FROM PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento " + 
				" LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO recon ON recon.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
				" WHERE preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = :id ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("id", id);
		
		List<Object[]> result = q.getResultList();
		for (Object[] obj : result) {
			int i = 0;
			
			FichaAvaliacaoPreenchida preenchimento = new FichaAvaliacaoPreenchida();
			preenchimento.setId(ParserUtil.parseLong(obj[i++]));
			preenchimento.setNota(ParserUtil.parseLong(obj[i++]));
			preenchimento.setNotaDoutorado(ParserUtil.parseLong(obj[i++]));
			preenchimento.setNotaCtc(ParserUtil.parseLong(obj[i++]));
			preenchimento.setNotaDoutoradoCtc(ParserUtil.parseLong(obj[i++]));
			preenchimento.setConceitoNota(ParserUtil.parseString(obj[i++]));
			preenchimento.setJustificativaCtc(ParserUtil.parseString(obj[i++]));
			
			Object idRecon = obj[i++];
			if (idRecon != null) {
				preenchimento.setReconsideracao(new Reconsideracao());
				preenchimento.getReconsideracao().setId(ParserUtil.parseLong(idRecon));
				preenchimento.getReconsideracao().setNotaMestrado(ParserUtil.parseLong(obj[i++]));
				preenchimento.getReconsideracao().setNotaDoutorado(ParserUtil.parseLong(obj[i++]));
				preenchimento.getReconsideracao().setNotaMestradoCtc(ParserUtil.parseLong(obj[i++]));
				preenchimento.getReconsideracao().setNotaDoutoradoCtc(ParserUtil.parseLong(obj[i++]));
				preenchimento.getReconsideracao().setJustificativa(ParserUtil.parseString(obj[i++]));
				preenchimento.getReconsideracao().setJustificativaCtc(ParserUtil.parseString(obj[i++]));
			}
			
			return preenchimento;
		}
		return null;
	}
	
	public List<FichaAvaliacaoPreenchida> findQualidadeDados(long tipoAvaliacaoId, long periodoAvaliacaoId, 
			long areaAvaliacaoId, long areaBasicaId, List<Long> situacaoId, long modalidadeId) {
		String sql = "SELECT ficha.ID_PREENCHIMENTO, " + 
				"	preenchimento.ID_CONCEITO_QUALIDADE AS CONCEITO, preenchimento.TX_QUALIDADE_DADOS AS PARECER, " + 
				"	recon.ID_CONCEITO_QUALIDADE AS CONCEITO_RECONSIDERACAO, recon.TX_QUALIDADE_DADOS, " + 
				"	preencQualidade.ID_FICHA_PREENCHIDA_QUALIDADE, " + 
				"	preencQualidade.ID_CONCEITO_AVALIACAO, preencQualidade.ID_CONCEITO_RECONSIDERACAO "+
				FROM +
				" JOIN PPG_AVALIACAO.FICHA_PREENCHIDA_QUALIDADE preencQualidade ON preencQualidade.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
				" JOIN PPG_AVALIACAO.QUESITO_FICHA_AVALIACAO quesito ON quesito.ID_QUESITO_FICHA_AVALIACAO = preencQualidade.ID_QUESITO_FICHA_AVALIACAO " +
				" LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO recon ON recon.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA "+
				getWhere(tipoAvaliacaoId, periodoAvaliacaoId, areaAvaliacaoId, areaBasicaId, situacaoId, modalidadeId) +
				" ORDER BY quesito.NR_ORDEM ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		populateQuery(q, tipoAvaliacaoId, periodoAvaliacaoId, areaAvaliacaoId, areaBasicaId, modalidadeId);
		
		List<FichaAvaliacaoPreenchida> retorno = new ArrayList<FichaAvaliacaoPreenchida>();
		List<Object[]> result = q.getResultList();
		for (Object[] obj : result) {
			int i = 0;
			
			FichaAvaliacaoPreenchida preenchimento = new FichaAvaliacaoPreenchida();
			preenchimento.setId(ParserUtil.parseLong(obj[i++]));
			preenchimento.setConceitoQualidade(new ItemGrupoConceito(ParserUtil.parseLong(obj[i++])));
			preenchimento.setQualidadeDados(ParserUtil.parseString(obj[i++]));
			
			Object idConceitoRecon = obj[i++];
			Object txParecerRecon = obj[i++];
			if (idConceitoRecon != null) {
				preenchimento.setReconsideracao(new Reconsideracao());
				preenchimento.getReconsideracao().setConceitoQualidade(new ItemGrupoConceito(ParserUtil.parseLong(idConceitoRecon)));
				preenchimento.getReconsideracao().setQualidadeDados(ParserUtil.parseString(txParecerRecon));
			}
			
			FichaPreenchidaQualidade qualidade = new FichaPreenchidaQualidade();
			qualidade.setId(ParserUtil.parseLong(obj[i++]));
			qualidade.setConceitoComissao(new ItemGrupoConceito(ParserUtil.parseLong(obj[i++])));
			qualidade.setConceitoReconsideracao(new ItemGrupoConceito(ParserUtil.parseLong(obj[i++])));
			
			preenchimento.setPreenchimentoQualidade(new ArrayList<FichaPreenchidaQualidade>());
			preenchimento.getPreenchimentoQualidade().add(qualidade);
			
			if (retorno.contains(preenchimento)) {
				retorno.get(retorno.indexOf(preenchimento)).getPreenchimentoQualidade().add(qualidade);
				continue;
			}
			
			retorno.add(preenchimento);
		}
		return retorno;
	}
	
	public FichaAvaliacaoPreenchida findQualidadeDadosByPreenchimentoFichaId(long preenchimentoFichaId) {
		String sql = "SELECT " + 
				"	preenchimento.ID_CONCEITO_QUALIDADE AS CONCEITO, preenchimento.TX_QUALIDADE_DADOS AS PARECER, " + 
				"	recon.ID_CONCEITO_QUALIDADE AS CONCEITO_RECONSIDERACAO, recon.TX_QUALIDADE_DADOS, " + 
				"	preencQualidade.ID_FICHA_PREENCHIDA_QUALIDADE, " + 
				"	preencQualidade.ID_CONCEITO_AVALIACAO, preencQualidade.ID_CONCEITO_RECONSIDERACAO "+
				" FROM PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento " + 
				" JOIN PPG_AVALIACAO.FICHA_PREENCHIDA_QUALIDADE preencQualidade ON preencQualidade.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
				" JOIN PPG_AVALIACAO.QUESITO_FICHA_AVALIACAO quesito ON quesito.ID_QUESITO_FICHA_AVALIACAO = preencQualidade.ID_QUESITO_FICHA_AVALIACAO " +
				" LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO recon ON recon.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA "+
				" WHERE preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = :preenchimentoId " +
				" ORDER BY quesito.NR_ORDEM ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("preenchimentoId", preenchimentoFichaId);
		
		FichaAvaliacaoPreenchida preenchimento = new FichaAvaliacaoPreenchida();
		List<Object[]> result = q.getResultList();
		for (Object[] obj : result) {
			int i = 0;
			
			preenchimento.setConceitoQualidade(new ItemGrupoConceito(ParserUtil.parseLong(obj[i++])));
			preenchimento.setQualidadeDados(ParserUtil.parseString(obj[i++]));
			
			Object idConceitoRecon = obj[i++];
			Object txParecerRecon = obj[i++];
			if (idConceitoRecon != null) {
				preenchimento.setReconsideracao(new Reconsideracao());
				preenchimento.getReconsideracao().setConceitoQualidade(new ItemGrupoConceito(ParserUtil.parseLong(idConceitoRecon)));
				preenchimento.getReconsideracao().setQualidadeDados(ParserUtil.parseString(txParecerRecon));
			}
			
			FichaPreenchidaQualidade qualidade = new FichaPreenchidaQualidade();
			qualidade.setId(ParserUtil.parseLong(obj[i++]));
			qualidade.setConceitoComissao(new ItemGrupoConceito(ParserUtil.parseLong(obj[i++])));
			qualidade.setConceitoReconsideracao(new ItemGrupoConceito(ParserUtil.parseLong(obj[i++])));
				
			if (ValidatorUtil.isEmpty(preenchimento.getPreenchimentoQualidade())) {
				preenchimento.setPreenchimentoQualidade(new ArrayList<FichaPreenchidaQualidade>());
			} 
			preenchimento.getPreenchimentoQualidade().add(qualidade);
		}
		
		return preenchimento;
	}
	
	public List<FichaAvaliacaoPreenchida> findQuesitos(long tipoAvaliacaoId, long periodoAvaliacaoId, 
			long areaAvaliacaoId, long areaBasicaId, List<Long> situacaoId, long modalidadeId) {
		String sql = "SELECT ficha.ID_PREENCHIMENTO, " + 
				"	preenQuesito.ID_FICHA_PREENCHIDA_QUESITO, " + 
				"	quesito.ID_QUESITO_FICHA_AVALIACAO, quesito.NR_ORDEM, quesito.IN_EXCELENCIA, " + 
				"	preenQuesito.ID_ITEM_GRUPO_CONCEITO AS CONCEITO, preenQuesito.ID_CONCEITO_RECONSIDERACAO AS CONCEITO_RECONSIDERACAO, " + 
				"	preenQuesito.TX_APRECIACAO , preenQuesito.TX_APRECIACAO_RECONSIDERACAO, " + 
				"	preencItem.ID_FICHA_PREENC_ITEM_QUESITO, " + 
				"	preencItem.ID_ITEM_GRUPO_CONCEITO, preencItem.ID_CONCEITO_RECONSIDERACAO "+
				FROM +
				" JOIN PPG_AVALIACAO.FICHA_PREENCHIDA_QUESITO preenQuesito ON preenQuesito.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " + 
				" JOIN PPG_AVALIACAO.QUESITO_FICHA_AVALIACAO quesito ON quesito.ID_QUESITO_FICHA_AVALIACAO = preenQuesito.ID_QUESITO_FICHA_AVALIACAO " + 
				" JOIN PPG_AVALIACAO.FICHA_PREENC_ITEM_QUESITO preencItem ON preencItem.ID_FICHA_PREENCHIDA_QUESITO = preenQuesito.ID_FICHA_PREENCHIDA_QUESITO "+
				getWhere(tipoAvaliacaoId, periodoAvaliacaoId, areaAvaliacaoId, areaBasicaId, situacaoId, modalidadeId) + 
				" ORDER BY quesito.NR_ORDEM ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		populateQuery(q, tipoAvaliacaoId, periodoAvaliacaoId, areaAvaliacaoId, areaBasicaId, modalidadeId);
		
		List<FichaAvaliacaoPreenchida> retorno = new ArrayList<FichaAvaliacaoPreenchida>();
		List<Object[]> result = q.getResultList();
		for (Object[] obj : result) {
			int i = 0;
			
			FichaAvaliacaoPreenchida preenchimento = new FichaAvaliacaoPreenchida();
			preenchimento.setId(ParserUtil.parseLong(obj[i++]));
			
			FichaPreenchidaQuesito quesito = new FichaPreenchidaQuesito();
			quesito.setId(ParserUtil.parseLong(obj[i++]));
			quesito.setQuesitoFicha(new QuesitoFichaAvaliacao());
			quesito.getQuesitoFicha().setId(ParserUtil.parseLong(obj[i++]));
			quesito.getQuesitoFicha().setOrdem(ParserUtil.parseLong(obj[i++]));
			quesito.getQuesitoFicha().setExcelencia(ParserUtil.parseBoolean(obj[i++]));
			quesito.setConceitoComissao(new ItemGrupoConceito(ParserUtil.parseLong(obj[i++])));
			quesito.setConceitoReconsideracao(new ItemGrupoConceito(ParserUtil.parseLong(obj[i++])));
			quesito.setApreciacao(ParserUtil.parseString(obj[i++]));
			quesito.setApreciacaoReconsideracao(ParserUtil.parseString(obj[i++]));
			
			FichaPreencItemQuesito item = new FichaPreencItemQuesito();
			item.setId(ParserUtil.parseLong(obj[i++]));
			item.setAvaliacao(new ItemGrupoConceito(ParserUtil.parseLong(obj[i++])));
			item.setAvaliacaoReconsideracao(new ItemGrupoConceito(ParserUtil.parseLong(obj[i++])));
			
			quesito.setPreenchimentoItens(new ArrayList<FichaPreencItemQuesito>());
			quesito.getPreenchimentoItens().add(item);
			
			preenchimento.setPreenchimentoQuesitos(new ArrayList<FichaPreenchidaQuesito>());
			preenchimento.setPreenchimentoQuesitosExcelencia(new ArrayList<FichaPreenchidaQuesito>());
			
			if (quesito.getQuesitoFicha().isExcelencia())
				preenchimento.getPreenchimentoQuesitosExcelencia().add(quesito);
			else
				preenchimento.getPreenchimentoQuesitos().add(quesito);
			
			if (retorno.contains(preenchimento)) {
				int indexPreenchimento = retorno.indexOf(preenchimento);
				
				if (quesito.getQuesitoFicha().isExcelencia()) {
					if (retorno.get(indexPreenchimento).getPreenchimentoQuesitosExcelencia().contains(quesito)) {
						int indexQuesito = retorno.get(indexPreenchimento).getPreenchimentoQuesitosExcelencia().indexOf(quesito);
						retorno.get(indexPreenchimento).getPreenchimentoQuesitosExcelencia().get(indexQuesito).getPreenchimentoItens().add(item);
					} else {
						retorno.get(indexPreenchimento).getPreenchimentoQuesitosExcelencia().add(quesito);
					}
				} else {					
					if (retorno.get(indexPreenchimento).getPreenchimentoQuesitos().contains(quesito)) {
						int indexQuesito = retorno.get(indexPreenchimento).getPreenchimentoQuesitos().indexOf(quesito);
						retorno.get(indexPreenchimento).getPreenchimentoQuesitos().get(indexQuesito).getPreenchimentoItens().add(item);
					} else {
						retorno.get(indexPreenchimento).getPreenchimentoQuesitos().add(quesito);
					}
				}
				continue;
			}
			
			retorno.add(preenchimento);
		}
		return retorno;
	}
	
	public List<FichaPreenchidaQuesito> findQuesitosByPreenchimentoFichaId(long preenchimentoFichaId, boolean isQuesitosExcelencia) {
		
		String sql = "SELECT " + 
				"	preenQuesito.ID_FICHA_PREENCHIDA_QUESITO, " + 
				"	quesito.ID_QUESITO_FICHA_AVALIACAO, quesito.NR_ORDEM, quesito.IN_EXCELENCIA, " + 
				"	preenQuesito.ID_ITEM_GRUPO_CONCEITO AS CONCEITO, preenQuesito.ID_CONCEITO_RECONSIDERACAO AS CONCEITO_RECONSIDERACAO, " + 
				"	preenQuesito.TX_APRECIACAO , preenQuesito.TX_APRECIACAO_RECONSIDERACAO, " + 
				"	preencItem.ID_FICHA_PREENC_ITEM_QUESITO, " + 
				"	preencItem.ID_ITEM_GRUPO_CONCEITO, preencItem.ID_CONCEITO_RECONSIDERACAO "+
				" FROM PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento " + 
				" JOIN PPG_AVALIACAO.FICHA_PREENCHIDA_QUESITO preenQuesito ON preenQuesito.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " + 
				" JOIN PPG_AVALIACAO.QUESITO_FICHA_AVALIACAO quesito ON quesito.ID_QUESITO_FICHA_AVALIACAO = preenQuesito.ID_QUESITO_FICHA_AVALIACAO " + 
				" JOIN PPG_AVALIACAO.FICHA_PREENC_ITEM_QUESITO preencItem ON preencItem.ID_FICHA_PREENCHIDA_QUESITO = preenQuesito.ID_FICHA_PREENCHIDA_QUESITO "+
				" WHERE preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = :preenchimentoId " +
				"	AND quesito.IN_EXCELENCIA = :isExcelencia" + 
				" ORDER BY quesito.NR_ORDEM ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("preenchimentoId", preenchimentoFichaId);
		q.setParameter("isExcelencia", isQuesitosExcelencia);
		
		List<FichaPreenchidaQuesito> retorno = new ArrayList<FichaPreenchidaQuesito>();
		List<Object[]> result = q.getResultList();
		for (Object[] obj : result) {
			int i = 0;
			
			FichaPreenchidaQuesito quesito = new FichaPreenchidaQuesito();
			quesito.setId(ParserUtil.parseLong(obj[i++]));
			quesito.setQuesitoFicha(new QuesitoFichaAvaliacao());
			quesito.getQuesitoFicha().setId(ParserUtil.parseLong(obj[i++]));
			quesito.getQuesitoFicha().setOrdem(ParserUtil.parseLong(obj[i++]));
			quesito.getQuesitoFicha().setExcelencia(ParserUtil.parseBoolean(obj[i++]));
			quesito.setConceitoComissao(new ItemGrupoConceito(ParserUtil.parseLong(obj[i++])));
			quesito.setConceitoReconsideracao(new ItemGrupoConceito(ParserUtil.parseLong(obj[i++])));
			quesito.setApreciacao(ParserUtil.parseString(obj[i++]));
			quesito.setApreciacaoReconsideracao(ParserUtil.parseString(obj[i++]));
			
			FichaPreencItemQuesito item = new FichaPreencItemQuesito();
			item.setId(ParserUtil.parseLong(obj[i++]));
			item.setAvaliacao(new ItemGrupoConceito(ParserUtil.parseLong(obj[i++])));
			item.setAvaliacaoReconsideracao(new ItemGrupoConceito(ParserUtil.parseLong(obj[i++])));
			
			quesito.setPreenchimentoItens(new ArrayList<FichaPreencItemQuesito>());
			quesito.getPreenchimentoItens().add(item);
			
			if (retorno.contains(quesito)) {
				int index = retorno.indexOf(quesito);
				if (!retorno.get(index).getPreenchimentoItens().contains(item)) {
					retorno.get(index).getPreenchimentoItens().add(item);
				}
			} else {				
				retorno.add(quesito);
			}
			
		}
		return retorno;
	}
	
	public List<FichaAvaliacaoPreenchida> findComplementos(long tipoAvaliacaoId, long periodoAvaliacaoId, 
			long areaAvaliacaoId, long areaBasicaId, List<Long> situacaoId, long modalidadeId) {
		String sql = "SELECT ficha.ID_PREENCHIMENTO, " + 
				"	preencMeta.ID_FICHA_AVA_PREENC_METADADO, detalhamento.ID_DETALHE_METADADO_PROGRAMA, detalhamento.NR_ORDEM_APRESENTACAO, " + 
				"	preencMeta.TX_CONTEUDO_METADADO "+
				FROM +
				"   JOIN PPG_AVALIACAO.FICHA_AVA_PREENC_METADADO preencMeta ON preencMeta.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " + 
				"	JOIN PPG_ONLINE.DETALHE_METADADO_PROGRAMA detalhamento ON detalhamento.ID_DETALHE_METADADO_PROGRAMA = preencMeta.ID_DETALHE_METADADO_PROGRAMA  "+
				getWhere(tipoAvaliacaoId, periodoAvaliacaoId, areaAvaliacaoId, areaBasicaId, situacaoId, modalidadeId) +
				" ORDER BY detalhamento.NR_ORDEM_APRESENTACAO ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		populateQuery(q, tipoAvaliacaoId, periodoAvaliacaoId, areaAvaliacaoId, areaBasicaId, modalidadeId);
		
		List<FichaAvaliacaoPreenchida> retorno = new ArrayList<FichaAvaliacaoPreenchida>();
		List<Object[]> result = q.getResultList();
		for (Object[] obj : result) {
			int i = 0;
			
			FichaAvaliacaoPreenchida preenchimento = new FichaAvaliacaoPreenchida();
			preenchimento.setId(ParserUtil.parseLong(obj[i++]));
			
			FichaAvaliacaoPreencMetadado metadado = new FichaAvaliacaoPreencMetadado();
			metadado.setId(ParserUtil.parseLong(obj[i++]));
			metadado.setDetalhe(new DetalheMetadadoPrograma());
			metadado.getDetalhe().setId(ParserUtil.parseLong(obj[i++]));
			metadado.getDetalhe().setNrOrdemApresentacao(ParserUtil.parseLong(obj[i++]));
			metadado.setConteudo(ParserUtil.parseString(obj[i++]));
			
			preenchimento.setConteudoMetadados(new ArrayList<FichaAvaliacaoPreencMetadado>());
			preenchimento.getConteudoMetadados().add(metadado);
			
			if (retorno.contains(preenchimento)) {
				retorno.get(retorno.indexOf(preenchimento)).getConteudoMetadados().add(metadado);
				continue;
			}
			
			retorno.add(preenchimento);
		}
		return retorno;
	}
	
	public List<FichaAvaliacaoPreencMetadado> findComplementosByPreenchimentoFichaId(long preenchimentoFichaId) {
		String sql = "SELECT " + 
				"	preencMeta.ID_FICHA_AVA_PREENC_METADADO, detalhamento.ID_DETALHE_METADADO_PROGRAMA, detalhamento.NR_ORDEM_APRESENTACAO, " + 
				"	preencMeta.TX_CONTEUDO_METADADO "+
				" FROM PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento " + 
				"   JOIN PPG_AVALIACAO.FICHA_AVA_PREENC_METADADO preencMeta ON preencMeta.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " + 
				"	JOIN PPG_ONLINE.DETALHE_METADADO_PROGRAMA detalhamento ON detalhamento.ID_DETALHE_METADADO_PROGRAMA = preencMeta.ID_DETALHE_METADADO_PROGRAMA  "+
				" WHERE preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = :preenchimentoId" +
				" ORDER BY detalhamento.NR_ORDEM_APRESENTACAO ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("preenchimentoId", preenchimentoFichaId);
		
		List<FichaAvaliacaoPreencMetadado> retorno = new ArrayList<FichaAvaliacaoPreencMetadado>();
		List<Object[]> result = q.getResultList();
		for (Object[] obj : result) {
			int i = 0;
			
			FichaAvaliacaoPreencMetadado metadado = new FichaAvaliacaoPreencMetadado();
			metadado.setId(ParserUtil.parseLong(obj[i++]));
			metadado.setDetalhe(new DetalheMetadadoPrograma());
			metadado.getDetalhe().setId(ParserUtil.parseLong(obj[i++]));
			metadado.getDetalhe().setNrOrdemApresentacao(ParserUtil.parseLong(obj[i++]));
			metadado.setConteudo(ParserUtil.parseString(obj[i++]));
			
			retorno.add(metadado);
		}
		return retorno;
	}
	
	public List<ItemGrupoConceito> findConceitos(){
		String sql = " SELECT ID_ITEM_GRUPO_CONCEITO, ID_GRUPO_CONCEITO, NM_ITEM_GRUPO_CONCEITO " + 
					 " FROM PPG_AVALIACAO.ITEM_GRUPO_CONCEITO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<ItemGrupoConceito> resultados = new ArrayList<ItemGrupoConceito>();
		List<Object[]> result = q.getResultList();
		for (Object[] obj : result) {
			int i = 0;
			
			ItemGrupoConceito item = new ItemGrupoConceito(ParserUtil.parseLong(obj[i++]));
			item.setGrupoConceito(new GrupoConceito());
			item.getGrupoConceito().setId(ParserUtil.parseLong(obj[i++]));
			item.setNome(ParserUtil.parseString(obj[i++]));
			
			resultados.add(item);
			
		}
		
		return resultados;
	}
}
