package br.gov.capes.sucupira.pcn.relatoriopautactc.dao;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ReflectionUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.relatoriopautactc.dto.FiltroRelatorioPautaCTCDTO;
import br.gov.capes.sucupira.pcn.relatoriopautactc.dto.RegistroRelatorioPautaCTCDTO;
import br.gov.capes.sucupira.pcn.relatoriopautactc.enumerador.CamposRelatorioPautaCTCEnum;
import br.gov.capes.sucupira.pcn.relatoriopautactc.enumerador.TabelasClausulaWithRelatorioPautaCTCEnum;
import br.gov.capes.sucupira.pcn.relatoriopautactc.enumerador.TabelasRelatorioPautaCTCEnum;

/**
 * Classe responsável por executar as consultas relativas ao relatório de pauta CTC
 */
public class RelatorioPautaCTCDao extends GenericDao {

	private static final long serialVersionUID = 3281217818683458112L;

	@SuppressWarnings("unchecked")
	public List<RegistroRelatorioPautaCTCDTO> consultarRelatorioDePautaCTC(FiltroRelatorioPautaCTCDTO filtro) {
		Query query = getEntityManager().createNativeQuery(montarSQLDeConsulta(filtro).toString());
		definirParametrosDeQuery(filtro, query);
		return converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(filtro, query.getResultList());
	}
	
	private List<RegistroRelatorioPautaCTCDTO> converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(FiltroRelatorioPautaCTCDTO filtro, List<Object[]> resultados) {
		List<RegistroRelatorioPautaCTCDTO> registros = new ArrayList<>();
		
		List<CamposRelatorioPautaCTCEnum> colunas = filtro.getColunasUtilizadasParaConsulta();
		RegistroRelatorioPautaCTCDTO registro = null;
		
		for (Object[] resultado : resultados) {
			registro = new RegistroRelatorioPautaCTCDTO();
			for (CamposRelatorioPautaCTCEnum coluna : colunas) {
				Method set = ReflectionUtil.getMethod(registro.getClass(), "set" + coluna.getCampoDTO().substring(0, 1).toUpperCase() + coluna.getCampoDTO().substring(1));
				try {
					Object valor = resultado[colunas.indexOf(coluna)];
					if (valor != null) {
						if (coluna.getClasseCampoDTO().equals(Integer.class) && valor instanceof BigDecimal) {
							set.invoke(registro, ((BigDecimal) valor).intValue());
						} else if (coluna.getClasseCampoDTO().equals(Integer.class) && valor instanceof String) {
								set.invoke(registro, Integer.parseInt((String) valor));
						} else if (coluna.getClasseCampoDTO().equals(Long.class)) {
							set.invoke(registro, ((BigDecimal) valor).longValue());
						} else if (coluna.getClasseCampoDTO().equals(String.class)) {
							set.invoke(registro, parseString(valor));
						} else if (coluna.getClasseCampoDTO().equals(Date.class)) {
							set.invoke(registro, ((Date) valor));
						}
					}
				} catch (Exception e) {
					e.printStackTrace();
					throw new RuntimeException(e);
				}
			}
			registros.add(registro);
		}
		
		return registros;
	}

	private void adicionarParametroSeCampoPreenchido(Object campo, Query query, String nomeParametro, Boolean condicao) {
		if(ValidatorUtil.isNotEmpty(campo) && (condicao == null || condicao)) {
			query.setParameter(nomeParametro, campo);
		}
	}

	private void definirParametrosDeQuery(FiltroRelatorioPautaCTCDTO filtro, Query query) {
		adicionarParametroSeCampoPreenchido(filtro.getNumero(), query, "numero", filtro.isCheckNumeroAno());
		adicionarParametroSeCampoPreenchido(filtro.getAno(), query, "ano", filtro.isCheckNumeroAno());
		adicionarParametroSeCampoPreenchido(filtro.getPrograma(), query, "nomePrograma", filtro.isCheckPrograma());
		adicionarParametroSeCampoPreenchido(filtro.getEtapa().getId(), query, "idetapaavaliacao", filtro.isCheckEtapaAvaliacao());
		adicionarParametroSeCampoPreenchido(filtro.getModalidade().getId(), query, "idModalidade", filtro.isCheckModalidade());
		adicionarParametroSeCampoPreenchido(filtro.getModalidadeEnsino().getId(), query, "idModalidadeEnsino", filtro.isCheckModalidadeEnsino());
		adicionarParametroSeCampoPreenchido(filtro.getDataInicial(), query, "periodoInicial", filtro.isCheckPeriodo());
		adicionarParametroSeCampoPreenchido(filtro.getDataFinal(), query, "periodoFinal", filtro.isCheckPeriodo());
		adicionarParametroSeCampoPreenchido(filtro.getStatusAdmissibilidade(), query, "statusAdmissibilidade", filtro.isCheckStatusAdmissibilidade());
		adicionarParametroSeCampoPreenchido(filtro.getIes().getId(), query, "ies", filtro.isCheckIes());

		if (Boolean.TRUE.equals(filtro.isEncaminhadaCapes())) {
			query.setParameter("situacaoEncaminhamento", filtro.isEncaminhadaCapes());
		}
	}

	private StringBuilder montarSQLDeConsulta(FiltroRelatorioPautaCTCDTO filtro) {
		StringBuilder sql = new StringBuilder();
		sql.append(montarClausulaWith(filtro));
		sql.append(montarClausulaSelect(filtro));
		sql.append(montarClausulaFrom(filtro));
		sql.append(montarClausulaWhere(filtro));
		sql.append(montarClausulaOrderBy(filtro));
		return sql;
	}
	
	private Object montarClausulaOrderBy(FiltroRelatorioPautaCTCDTO filtro) {
		StringBuilder sql = new StringBuilder();
		sql.append(" ORDER BY PROPOSTA.AN_SOLICITACAO, PROPOSTA.NR_SOLICITACAO DESC, PESSOAIES.NM_PESSOA ASC ");
		return sql;
	}

	private void adicionarCondicaoSeCampoPreenchido(Object campo, StringBuilder sql, String condicao, Boolean criterioAdicional) {
		if(ValidatorUtil.isNotEmpty(campo) && (criterioAdicional == null || criterioAdicional)) {
			sql.append(condicao);
		}
	}
			

	private StringBuilder montarClausulaWhere(FiltroRelatorioPautaCTCDTO filtro) {
		StringBuilder sql = new StringBuilder();
		
		sql.append(" WHERE PROPOSTAIES.IN_IES_PRINCIPAL = 1 ");
		adicionarCondicaoSeCampoPreenchido(filtro.getNumero(), sql, " AND PROPOSTA.NR_SOLICITACAO = :numero ", filtro.isCheckNumeroAno());
		adicionarCondicaoSeCampoPreenchido(filtro.getAno(), sql, " AND PROPOSTA.AN_SOLICITACAO = :ano ", filtro.isCheckNumeroAno());
		adicionarCondicaoSeCampoPreenchido(filtro.getPrograma(), sql, 
				" AND (" + SQLUtil.gerarLikeSemAcentos("PROPOSTA.NM_PROGRAMA", "'%' || :nomePrograma || '%'") + " " +
			    "	OR " + SQLUtil.gerarLikeSemAcentos("PROG.NM_PROGRAMA", "'%' || :nomePrograma || '%'") + ") ", filtro.isCheckPrograma());
		adicionarCondicaoSeCampoPreenchido(filtro.getEtapa().getId(), sql, " AND ETAPA.ID_ETAPA_AVALIACAO = :idetapaavaliacao ", filtro.isCheckEtapaAvaliacao());
		adicionarCondicaoSeCampoPreenchido(filtro.getModalidade().getId(), sql, " AND MODALIDADE.ID_PROGRAMA_MODALIDADE = :idModalidade ", filtro.isCheckModalidade());
		adicionarCondicaoSeCampoPreenchido(filtro.getModalidadeEnsino().getId(), sql, " AND MODALIDADE_ENSINO.ID_MODALIDADE_ENSINO = :idModalidadeEnsino ", filtro.isCheckModalidadeEnsino());
		adicionarCondicaoSeCampoPreenchido(filtro.getDataInicial(), sql, " AND :periodoInicial <= TRUNC(PROPOSTA.DH_CADASTRO) ", filtro.isCheckPeriodo());
		adicionarCondicaoSeCampoPreenchido(filtro.getDataFinal(), sql, " AND TRUNC(PROPOSTA.DH_CADASTRO) <= :periodoFinal ", filtro.isCheckPeriodo());
		adicionarCondicaoSeCampoPreenchido(filtro.getStatusAdmissibilidade(), sql, " AND STATUS.ST_ADMISSIBILIDADE = :statusAdmissibilidade ", filtro.isCheckStatusAdmissibilidade());
		adicionarCondicaoSeCampoPreenchido(filtro.getIes().getId(), sql, " AND INSTITUICAO.ID_INSTITUICAO_ENSINO = :ies ", filtro.isCheckIes());
		
		if (ValidatorUtil.isNotEmpty(filtro.getIdsCalendarioAdicionados())) {
			adicionarCondicaoSeCampoPreenchido(filtro.getIdsCalendarioAdicionados(), sql, " AND " + SQLUtil.gerarStringIn("CALENDARIO.ID_CALENDARIO_EVENTO", filtro.getIdsCalendarioAdicionados()), filtro.isCheckCalendario());
		}
		if (ValidatorUtil.isNotEmpty(filtro.getIdsAreasAdicionadas())) {
			adicionarCondicaoSeCampoPreenchido(filtro.getIdsAreasAdicionadas(), sql, " AND " + SQLUtil.gerarStringIn("AREAAVALIACAO.ID_AREA_AVALIACAO", filtro.getIdsAreasAdicionadas()), filtro.isCheckAreaAvaliacao());
		}
		if (ValidatorUtil.isNotEmpty(filtro.getIdsSituacoesAdicionadas())) {
			adicionarCondicaoSeCampoPreenchido(filtro.getIdsSituacoesAdicionadas(), sql, " AND " + SQLUtil.gerarStringIn("SITUACAO.ID_PROP_TP_SITUACAO", filtro.getIdsSituacoesAdicionadas()), filtro.isCheckSituacao());
		}
		
		if (Boolean.TRUE.equals(filtro.isEncaminhadaCapes())) {
			sql.append(" AND EXISTS(SELECT 1 " +
					   "              FROM PPG_PCN.PROP_SITUACAO SIT " +
					   "				   INNER JOIN PPG_PCN.PROP_TP_SITUACAO TPSIT ON TPSIT.ID_PROP_TP_SITUACAO = SIT.ID_PROP_TP_SITUACAO" +
					   "			 WHERE SIT.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA" +
					   "			   AND TPSIT.ID_PROP_TP_SITUACAO = :situacaoEncaminhamento) ");
		}
		
		return sql;
	}

	private StringBuilder montarClausulaSelect(FiltroRelatorioPautaCTCDTO filtro) {
		StringBuilder sql = new StringBuilder();
		List<CamposRelatorioPautaCTCEnum> colunas = filtro.getColunasUtilizadasParaConsulta();
		if (colunas.size() > 0) {
			sql.append(" SELECT ");
			for (CamposRelatorioPautaCTCEnum coluna : colunas) {
				sql.append(coluna.getSql() + " AS " + coluna.getNomeColunaSQL());
				if (!colunas.get(colunas.size() - 1).equals(coluna)) {
					sql.append(", ");
				}
			}
		}
		return sql;
	}

	private StringBuilder montarClausulaFrom(FiltroRelatorioPautaCTCDTO filtro) {
		StringBuilder sql = new StringBuilder();
		List<TabelasRelatorioPautaCTCEnum> tabelas = filtro.getTabelasUtilizadas();
		if (tabelas.size() > 0) {
			for (TabelasRelatorioPautaCTCEnum tabela : tabelas) {
				sql.append(tabela.getClausulaJoin());
			}
		}
		return sql;
	}

	private StringBuilder montarClausulaWith(FiltroRelatorioPautaCTCDTO filtro) {
		StringBuilder sql = new StringBuilder();
		List<TabelasClausulaWithRelatorioPautaCTCEnum> clausulasWith =  new ArrayList<>(filtro.getClausulasWithUtilizadas());
		if (clausulasWith.size() > 0) {
			sql.append(" WITH ");
			for (TabelasClausulaWithRelatorioPautaCTCEnum with : clausulasWith) {
				sql.append(with.getQuery());
				if (!clausulasWith.get(clausulasWith.size() - 1).equals(with)) {
					sql.append(", ");
				}
			}
		}
		return sql;
	}

}
