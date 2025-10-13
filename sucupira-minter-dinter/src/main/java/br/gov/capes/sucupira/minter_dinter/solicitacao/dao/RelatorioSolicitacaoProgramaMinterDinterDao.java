package br.gov.capes.sucupira.minter_dinter.solicitacao.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dto.RegistroRelatorioSolicitacaoMinterDinterTFSDto;

@Stateless
public class RelatorioSolicitacaoProgramaMinterDinterDao extends GenericDao {

	private static final long serialVersionUID = -3285650688487925277L;

	private static final String SQL_RELATORIO_SOLICITACOES = new StringBuilder()
			.append(" SELECT TIPO.DS_TIPO_SOLICITACAO_ALTERACAO AS TIPO_SOLICITACAO,  ") 
			.append("  	     SOLICITACAO.NR_SOLICITACAO AS NUMERO_SOLICITACAO,  ") 
			.append(" 	     SOLICITACAO.AN_SOLICITACAO AS ANO_SOLICITACAO, ") 
			.append(" 	     PROGRAMA.CD_PROGRAMA_PPG AS CODIGO_PROGRAMA, ") 
			.append(" 	     PROGRAMA.NM_PROGRAMA AS NOME_PROGRAMA,  ") 
			.append(" 	     IES.SG_INSTITUICAO_ENSINO AS SIGLA_IES_PROMOTORA, ") 
			.append("        PESSOA_IES.NM_PESSOA AS NOME_IES_PROMOTORA,  ") 
			.append("        (SELECT LISTAGG(COALESCE(IESREC.SG_INSTITUICAO_ENSINO, 'N/A'), ', ') WITHIN GROUP (ORDER BY PESINST.NM_PESSOA)  ") 
			.append("		    FROM PPG_MINTER_DINTER.SOL_MINTER_DINTER_INSTITUICAO INST ") 
			.append("		         INNER JOIN CORPORATIVO.PESSOA PESINST ON PESINST.ID_PESSOA = INST.ID_PESSOA_JURIDICA ") 
			.append("		         LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO IESREC ON IESREC.ID_INSTITUICAO_ENSINO = INST.ID_PESSOA_JURIDICA ") 
			.append("		   WHERE INST.ID_SOL_PROGRAMA_MINTER_DINTER = SPMD.ID_SOL_PROGRAMA_MINTER_DINTER) AS SIGLA_IES_RECEPTORA, ") 
			.append("        (SELECT LISTAGG(PESINST.NM_PESSOA, ', ') WITHIN GROUP (ORDER BY PESINST.NM_PESSOA)  ") 
			.append("		    FROM PPG_MINTER_DINTER.SOL_MINTER_DINTER_INSTITUICAO INST ") 
			.append("		         INNER JOIN CORPORATIVO.PESSOA PESINST ON PESINST.ID_PESSOA = INST.ID_PESSOA_JURIDICA ") 
			.append("		   WHERE INST.ID_SOL_PROGRAMA_MINTER_DINTER = SPMD.ID_SOL_PROGRAMA_MINTER_DINTER) AS NOME_IES_RECEPTORA, ") 
			.append("        AREAAVALIACAO.NM_AREA_AVALIACAO AS AREA_AVALIACAO,  ") 
			.append("        MODALIDADE.NM_PROGRAMA_MODALIDADE AS MODALIDADE, ") 
			.append("        (SELECT LISTAGG(CASE  ") 
			.append("						    WHEN CPPG.ID_GRAU_ACADEMICO = 27 THEN 'ME'  ") 
			.append("						    WHEN CPPG.ID_GRAU_ACADEMICO = 28 THEN 'DO'  ") 
			.append("						    WHEN CPPG.ID_GRAU_ACADEMICO = 30 THEN 'MP'  ") 
			.append("						    WHEN CPPG.ID_GRAU_ACADEMICO = 31 THEN 'DP'  ") 
			.append("						  END, '/') WITHIN GROUP (ORDER BY CPPG.ID_GRAU_ACADEMICO)  ") 
			.append("		    FROM CURSO.CURSO_PPG CPPG ") 
			.append("		   WHERE CPPG.ID_PROGRAMA = PROGRAMA.ID_PROGRAMA) AS NIVEL, ") 
			.append("        TMD.DS_TIPO_MINTER_DINTER AS TIPO_PROJETO, ") 
			.append("        TO_CHAR(SPMD.DT_INICIO, 'DD/MM/YYYY') AS DATA_INICIO_TURMA, ") 
			.append("        STATUS.ST_SOLICITACAO_ALTERACAO, ") 
			.append(" 	     TO_CHAR(SOLICITACAO.DH_SOLICITACAO, 'DD/MM/YYYY') AS DATA_SOLICITACAO, ") 
			.append(" 	     TO_CHAR( ") 
			.append("	 	    (SELECT MAX(SIT_SOL.DH_SITUACAO) AS MAX_DT_HOMOLOG  ") 
			.append("	       	   FROM PPG_GESTAO.SOL_ALTERACAO_SITUACAO SIT_SOL  ") 
			.append("		      WHERE SIT_SOL.ID_SOLICITACAO = SOLICITACAO.ID_SOLICITACAO  ") 
			.append("		        AND SIT_SOL.ST_SOLICITACAO_ALTERACAO = 2), 'DD/MM/YYYY') AS DATA_HOM_PRO_REITOR, ") 
			.append(" 	     CASE ") 
			.append(" 	       WHEN STATUS.ST_SOLICITACAO_ALTERACAO = 3 ") 
			.append(" 	       THEN TO_CHAR(STATUS.DH_ULTIMA_ALTERACAO, 'DD/MM/YYYY') ") 
			.append(" 	     END AS DATA_HOM_CAPES ") 
			.append("   FROM PPG_GESTAO.SOLICITACAO_ALTERACAO SOLICITACAO  ") 
			.append("        INNER JOIN PPG_MINTER_DINTER.SOL_PROGRAMA_MINTER_DINTER SPMD ON SPMD.ID_SOLICITACAO = SOLICITACAO.ID_SOLICITACAO ") 
			.append("        INNER JOIN PPG_GESTAO.TIPO_MINTER_DINTER TMD ON TMD.ID_TIPO_MINTER_DINTER = SPMD.ID_TIPO_MINTER_DINTER ") 
			.append("        INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA REL_PESSOA  ON REL_PESSOA.ID_RELACIONAMENTO = SOLICITACAO.ID_RELACIONAMENTO ") 
			.append("        INNER JOIN CORPORATIVO.PAPEL_PESSOA SUPER_PAPEL ON SUPER_PAPEL.ID_PAPEL_PESSOA = REL_PESSOA.ID_SUPER_PAPEL ") 
			.append("        INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PIES ON SOLICITACAO.ID_PROGRAMA_INSTITUICAO_ENSINO = PIES.ID_PROGRAMA_INSTITUICAO_ENSINO  ") 
			.append(" 					                                          AND PIES.ID_INSTITUICAO_ENSINO = SUPER_PAPEL.ID_PESSOA ") 
			.append(" 					                                          AND PIES.IN_IES_PRINCIPAL = 1 ") 
			.append("        INNER JOIN PPG_GESTAO.PROGRAMA_PPG PROGRAMA  ON PIES.ID_PROGRAMA = PROGRAMA.ID_PROGRAMA ") 
			.append("        INNER JOIN CORPORATIVO.AREA_CONHECIMENTO AREACONHECIMENTO ON PROGRAMA.ID_AREA_CONHECIMENTO_ATUAL = AREACONHECIMENTO.ID_AREA_CONHECIMENTO ") 
			.append("        INNER JOIN CORPORATIVO.AREA_AVALIACAO AREAAVALIACAO ON AREACONHECIMENTO.ID_AREA_AVALIACAO = AREAAVALIACAO.ID_AREA_AVALIACAO ") 
			.append("        INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON PIES.ID_INSTITUICAO_ENSINO = IES.ID_INSTITUICAO_ENSINO ") 
			.append("        INNER JOIN CORPORATIVO.PESSOA PESSOA_IES ON IES.ID_INSTITUICAO_ENSINO = PESSOA_IES.ID_PESSOA ") 
			.append("        INNER JOIN PPG_GESTAO.TIPO_SOL_ALTERACAO TIPO ON SOLICITACAO.ID_TIPO_SOLICITACAO_ALTERACAO = TIPO.ID_TP_SOL_ALTERACAO ") 
			.append("        INNER JOIN PPG_GESTAO.SOL_ALTERACAO_SITUACAO STATUS ON STATUS.ID_SOL_ALTERACAO_SITUACAO = SOLICITACAO.ID_SOL_ALT_SITUACAO_ATUAL  ") 
			.append("        INNER JOIN PPG_GESTAO.PROGRAMA_MODALIDADE MODALIDADE ON MODALIDADE.ID_PROGRAMA_MODALIDADE = PROGRAMA.ID_PROGRAMA_MODALIDADE  ") 
			.append("  WHERE SOLICITACAO.ID_TIPO_SOLICITACAO_ALTERACAO = 14")
			.toString();
			
	@SuppressWarnings("unchecked")
	public List<RegistroRelatorioSolicitacaoMinterDinterTFSDto> findRelatorioDeSolicitacoesMinterDinter(Long idIes,
			Long idPrograma, Long idAreaAvaliacao, Integer idStatusSituacao, Date dataInicio, Date dataFim) {
		
		Map<String, Object> parametros = new HashMap<String, Object>();

		StringBuilder sql = new StringBuilder(SQL_RELATORIO_SOLICITACOES);
		adicionarCondicaoSePreenchido(sql, " AND IES.ID_INSTITUICAO_ENSINO = :idies ", parametros, "idies", idIes);
		adicionarCondicaoSePreenchido(sql, " AND PROGRAMA.ID_PROGRAMA = :idPrograma ", parametros, "idPrograma", idPrograma);
		adicionarCondicaoSePreenchido(sql, " AND AREAAVALIACAO.ID_AREA_AVALIACAO = :idAreaAvaliacao ", parametros, "idAreaAvaliacao", idAreaAvaliacao);
		adicionarCondicaoSePreenchido(sql, " AND STATUS.ST_SOLICITACAO_ALTERACAO = :idStatusSituacao ", parametros, "idStatusSituacao", idStatusSituacao);
		adicionarCondicaoSePreenchido(sql, " AND TRUNC(SOLICITACAO.DH_SOLICITACAO) >= :dataInicio ", parametros, "dataInicio", dataInicio);
		adicionarCondicaoSePreenchido(sql, " AND TRUNC(SOLICITACAO.DH_SOLICITACAO) <= :dataFim ", parametros, "dataFim", dataFim);
		
		sql.append(" ORDER BY SOLICITACAO.ID_TIPO_SOLICITACAO_ALTERACAO, PESSOA_IES.NM_PESSOA, PROGRAMA.ID_PROGRAMA, SOLICITACAO.NR_SOLICITACAO ");

		Query q = getEntityManager().createNativeQuery(sql.toString());
		adicionarParametrosAQuery(q, parametros);
		
		return criarRegistrosDeRelatorio(q.getResultList());
	}

	private List<RegistroRelatorioSolicitacaoMinterDinterTFSDto> criarRegistrosDeRelatorio(List<Object[]> resultList) {
		List<RegistroRelatorioSolicitacaoMinterDinterTFSDto> retorno = new ArrayList<>();
		for (Object[] obj : resultList) {
			retorno.add(criarRegistroDeRelatorio(obj));
		}
		return retorno;
	}

	private RegistroRelatorioSolicitacaoMinterDinterTFSDto criarRegistroDeRelatorio(Object[] obj) {
		int i = 0;
		
		RegistroRelatorioSolicitacaoMinterDinterTFSDto registro = new RegistroRelatorioSolicitacaoMinterDinterTFSDto();
		registro.setTipoSolicitacao(parseString(obj[i++]));
		registro.setNumeroSolicitacao(parseLong(obj[i++]));
		registro.setAnoSolicitacao(parseLong(obj[i++]));
		registro.setCodigoPrograma(parseString(obj[i++]));
		registro.setNomePrograma(parseString(obj[i++]));
		registro.setSiglaIESPromotora(parseString(obj[i++]));
		registro.setNomeIESPromotora(parseString(obj[i++]));
		registro.setSiglaIESReceptora(parseString(obj[i++]));
		registro.setNomeIESReceptora(parseString(obj[i++]));
		registro.setAreaAvaliacao(parseString(obj[i++]));
		registro.setModalidade(parseString(obj[i++]));
		registro.setNivel(parseString(obj[i++]));
		registro.setTipoProjeto(parseString(obj[i++]));
		registro.setDataInicioTurma(parseString(obj[i++]));
		registro.setCodigoStatusSolicitacao(parseInteger(obj[i++]));
		registro.setDataSolicitacao(parseString(obj[i++]));
		registro.setDataHomologacaoProReitor(parseString(obj[i++]));
		registro.setDataHomologacaoCapes(parseString(obj[i++]));
		return registro;
	}

	private void adicionarParametrosAQuery(Query q, Map<String, Object> parametros) {
		for (String variavel : parametros.keySet()) {
			q.setParameter(variavel, parametros.get(variavel));
		}
	}

	private void adicionarCondicaoSePreenchido(StringBuilder sql, String clausula, Map<String, Object> parametros, String variavel, Object campo) {
		if (ValidatorUtil.isNotEmpty(campo)) {
			sql.append(clausula);
			parametros.put(variavel, campo);
		}
	}
	
}
