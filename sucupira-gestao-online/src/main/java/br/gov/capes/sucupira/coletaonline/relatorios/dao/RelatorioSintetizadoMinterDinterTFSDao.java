package br.gov.capes.sucupira.coletaonline.relatorios.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.FiltroRelatorioSintetizadoMinterDinterTFSDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.RegistroRelatorioSintetizadoMinterDinterTFSDTO;

/**
 * Classe responsável por consultar os dados para o Relatório Sintetizado de
 * Projetos Minter/Dinter/Turma Fora de Sede.
 * 
 * @author Cayo Prado
 */
public class RelatorioSintetizadoMinterDinterTFSDao extends ConsultaGeralDao {

	private static final long serialVersionUID = -2323814992604264720L;
	
	private static final String SQL_RELATORIO_MINTER_DINTER_TFS = new StringBuilder()
			.append(" SELECT AV.NM_AREA_AVALIACAO AS AREA_AVALIACAO, ")
			.append("        PP.NM_PROGRAMA AS NOME_PROGRAMA, ")
			.append("        PP.CD_PROGRAMA_PPG AS CODIGO_PROGRAMA, ")
			.append("        NOTA.DS_CONCEITO AS NOTA_PPG, ")
			.append("        IES.SG_INSTITUICAO_ENSINO AS SIGLA_IES_PROMOTORA, ")
			.append("        PES.NM_PESSOA AS NOME_IES_PROMOTORA, ")
			.append("        (SELECT LISTAGG(IES2.SG_INSTITUICAO_ENSINO, ', ') WITHIN GROUP (ORDER BY PESINST.NM_PESSOA) ")
			.append(" 		    FROM PPG_GESTAO.MINTER_DINTER_INSTITUICAO INST ")
			.append(" 		         INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES2 ON IES2.ID_INSTITUICAO_ENSINO = INST.ID_PESSOA_JURIDICA ")
			.append(" 		         INNER JOIN CORPORATIVO.PESSOA PESINST ON PESINST.ID_PESSOA = INST.ID_PESSOA_JURIDICA ")
			.append(" 		   WHERE INST.ID_MINTER_DINTER = MD.ID_MINTER_DINTER) AS SIGLA_IES_RECEPTORA, ")
			.append("        (SELECT LISTAGG(PESINST.NM_PESSOA, ', ') WITHIN GROUP (ORDER BY PESINST.NM_PESSOA) ")
			.append(" 		    FROM PPG_GESTAO.MINTER_DINTER_INSTITUICAO INST ")
			.append(" 		         INNER JOIN CORPORATIVO.PESSOA PESINST ON PESINST.ID_PESSOA = INST.ID_PESSOA_JURIDICA ")
			.append(" 		   WHERE INST.ID_MINTER_DINTER = MD.ID_MINTER_DINTER) AS NOME_IES_RECEPTORA, ")
			.append(" 	     TMD.DS_TIPO_MINTER_DINTER AS TIPO_PROJETO, ")
			.append(" 	     TO_CHAR(MD.DT_INICIO, 'DD/MM/YYYY') AS DATA_INICIO_PROJETO, ")
			.append(" 	     TO_CHAR(MD.DT_FIM, 'DD/MM/YYYY') AS DATA_FIM_PROJETO, ")
			.append(" 	     MDD.NR_VAGA_PREVISTO AS NUMERO_VAGAS, ")
			.append(" 	     MUN.NM_MUNICIPIO AS CIDADE_PROJETO ")
			.append("   FROM PPG_GESTAO.PROGRAMA_PPG PP ")
			.append("        INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PIE ON PIE.ID_PROGRAMA = PP.ID_PROGRAMA ")
			.append("        INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON IES.ID_INSTITUICAO_ENSINO = PIE.ID_INSTITUICAO_ENSINO ")
			.append("        INNER JOIN CORPORATIVO.PESSOA PES ON PES.ID_PESSOA = IES.ID_INSTITUICAO_ENSINO ")
			.append("        INNER JOIN PPG_GESTAO.MINTER_DINTER MD ON MD.ID_PROGRAMA_INSTITUICAO_ENSINO = PIE.ID_PROGRAMA_INSTITUICAO_ENSINO ")
			.append("        INNER JOIN PPG_GESTAO.TIPO_MINTER_DINTER TMD ON TMD.ID_TIPO_MINTER_DINTER = MD.ID_TIPO_MINTER_DINTER ")
			.append("        INNER JOIN CORPORATIVO.AREA_CONHECIMENTO AC ON AC.ID_AREA_CONHECIMENTO = PP.ID_AREA_CONHECIMENTO_ATUAL ")
			.append("        INNER JOIN CORPORATIVO.AREA_AVALIACAO AV ON AC.ID_AREA_AVALIACAO = AV.ID_AREA_AVALIACAO ")
			.append("        LEFT JOIN PPG_GESTAO.MINTER_DINTER_DETALHAMENTO MDD ON MDD.ID_MINTER_DINTER = MD.ID_MINTER_DINTER ")
			.append("        LEFT JOIN PPG_GESTAO.V_PROGRAMA_PPG_CONCEITO_ATUAL NOTA ON NOTA.ID_PROGRAMA = PP.ID_PROGRAMA ")
			.append("        LEFT JOIN CORPORATIVO.MUNICIPIO MUN ON MUN.ID_MUNICIPIO = MDD.ID_MUNICIPIO ")
			.append("  WHERE 1 = 1  ")
			.toString();

	@SuppressWarnings("unchecked")
	public List<RegistroRelatorioSintetizadoMinterDinterTFSDTO> findDadosRelatorioSintetizadoMinterDinterTFS(
			FiltroRelatorioSintetizadoMinterDinterTFSDTO filtro) throws SQLException, IOException {
		
		Map<String, Object> parametros = new HashMap<>();
		StringBuilder sql = new StringBuilder(SQL_RELATORIO_MINTER_DINTER_TFS);
		adicionarFiltrosAoRelatorioSintetizadoMinterDinterTFS(filtro, parametros, sql);
		sql.append(" ORDER BY PES.NM_PESSOA, PP.NM_PROGRAMA ");
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		adicionarParametrosAQuery(q, parametros);
		
		return montarRegistrosDeRelatorioSintetizadoMinterDinterTFS(q.getResultList()); 
	}

	private List<RegistroRelatorioSintetizadoMinterDinterTFSDTO> montarRegistrosDeRelatorioSintetizadoMinterDinterTFS(List<Object[]> resultados) {
		List<RegistroRelatorioSintetizadoMinterDinterTFSDTO> registros = new ArrayList<>();
		for(Object[] obj : resultados){
			registros.add(montarRegistroDeRelatorioSintetizadoMinterDinterTFS(obj));
		}
		return registros;
	}

	private RegistroRelatorioSintetizadoMinterDinterTFSDTO montarRegistroDeRelatorioSintetizadoMinterDinterTFS(Object[] obj) {
		int i = 0;
		
		RegistroRelatorioSintetizadoMinterDinterTFSDTO registro = new RegistroRelatorioSintetizadoMinterDinterTFSDTO();
		registro.setAreaAvaliacao((String) obj[i++]);
		registro.setNomePrograma((String) obj[i++]);
		registro.setCodigoPrograma((String) obj[i++]);
		registro.setNotaPrograma(((Character) obj[i++]).toString());
		registro.setSiglaIESPromotora((String) obj[i++]);
		registro.setNomeIESPromotora((String) obj[i++]);
		registro.setSiglaIESReceptora((String) obj[i++]);
		registro.setNomeIESReceptora((String) obj[i++]);
		registro.setTipoProjeto((String) obj[i++]);
		registro.setDataInicio((String) obj[i++]);
		registro.setDataFim((String) obj[i++]);
		
		BigDecimal numeroVagas = (BigDecimal) obj[i++];
		registro.setNumeroVagas(numeroVagas != null ? numeroVagas.longValue() : null);
		registro.setCidadeProjeto(((String) obj[i++]));
		
		return registro;
	}

	private void adicionarFiltrosAoRelatorioSintetizadoMinterDinterTFS(
			FiltroRelatorioSintetizadoMinterDinterTFSDTO filtro, Map<String, Object> parametros, StringBuilder sql) {
		adicionarCondicaoSePreenchido(sql, " AND TMD.ID_TIPO_MINTER_DINTER = :idTipoProjeto", parametros, "idTipoProjeto", filtro.getCheckTipoProjeto(), filtro.getIdTipoProjeto());
		adicionarCondicaoSePreenchido(sql, " AND IES.ID_INSTITUICAO_ENSINO = :idIESPromotora", parametros, "idIESPromotora", filtro.getCheckIESPromotora(), filtro.getIdIESPromotora());
		adicionarCondicaoSePreenchido(sql, " AND UPPER(PP.NM_PROGRAMA) LIKE '%' || UPPER(:nomePrograma) || '%' ", parametros, "nomePrograma", filtro.getCheckPrograma(), filtro.getNomePrograma());
		
		String condicaoIESReceptora = " AND EXISTS (SELECT 1 " 
				+ "             FROM PPG_GESTAO.MINTER_DINTER_INSTITUICAO INST " 
				+ "            WHERE INST.ID_MINTER_DINTER = MD.ID_MINTER_DINTER " 
				+ "              AND INST.ID_PESSOA_JURIDICA = :idIESReceptora) ";
		adicionarCondicaoSePreenchido(sql, condicaoIESReceptora, parametros, "idIESReceptora", filtro.getCheckIESReceptora(), filtro.getIdIESReceptora());

		String condicaoAreaAvaliacao = " AND EXISTS (SELECT 1 "
                 					   + "             FROM CORPORATIVO.AREA_CONHECIMENTO AC "
                                       + "            WHERE AC.ID_AREA_CONHECIMENTO = PP.ID_AREA_CONHECIMENTO_ATUAL "
                                       + "              AND AC.ID_AREA_AVALIACAO = :idAreaAvaliacao)";
		adicionarCondicaoSePreenchido(sql, condicaoAreaAvaliacao, parametros, "idAreaAvaliacao", filtro.getCheckAreaAvaliacao(), filtro.getIdAreaAvaliacao());
		
		if (filtro.getCheckPeriodo()) {
			if (ValidatorUtil.isNotEmpty(filtro.getPeriodoVigenciaInicial()) && ValidatorUtil.isNotEmpty(filtro.getPeriodoVigenciaFinal())) {
				String condicaoPeriodo = " AND (MD.DT_INICIO IS NOT NULL AND MD.DT_INICIO BETWEEN :periodoInicial and :periodoFinal "
						                 + "    OR MD.DT_FIM IS NOT NULL AND MD.DT_INICIO IS NOT NULL AND MD.DT_FIM BETWEEN :periodoInicial and :periodoFinal) ";
				sql.append(condicaoPeriodo);
				parametros.put("periodoInicial", filtro.getPeriodoVigenciaInicial());
				parametros.put("periodoFinal", filtro.getPeriodoVigenciaFinal());
			} else {
				adicionarCondicaoSePreenchido(sql, " AND MD.DT_INICIO IS NOT NULL AND MD.DT_INICIO >= :periodoInicial ", parametros, "periodoInicial", filtro.getCheckPeriodo(), filtro.getPeriodoVigenciaInicial());
				adicionarCondicaoSePreenchido(sql, " AND MD.DT_FIM IS NOT NULL AND MD.DT_FIM <= :periodoFinal ", parametros, "periodoFinal", filtro.getCheckPeriodo(), filtro.getPeriodoVigenciaFinal());
			}
		}
	}
	
	private void adicionarParametrosAQuery(Query q, Map<String, Object> parametros) {
		for (String variavel : parametros.keySet()) {
			q.setParameter(variavel, parametros.get(variavel));
		}
	}

	private void adicionarCondicaoSePreenchido(StringBuilder sql, String clausula, Map<String, Object> parametros, String variavel, Boolean check, Object campo) {
		if (check && ValidatorUtil.isNotEmpty(campo)) {
			sql.append(clausula);
			parametros.put(variavel, campo);
		}
	}

}
