package br.gov.capes.sucupira.pcn.relatoriogeral.dao;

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
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.relatoriogeral.dto.FiltroRelatorioGeralPropostaDTO;
import br.gov.capes.sucupira.pcn.relatoriogeral.dto.RegistroRelatorioGeralPropostaDTO;
import br.gov.capes.sucupira.pcn.relatoriogeral.enumerador.CamposRelatorioGeralPropostaEnum;
import br.gov.capes.sucupira.pcn.relatoriogeral.enumerador.TabelasClausulaWithRelatorioGeralPropostaEnum;
import br.gov.capes.sucupira.pcn.relatoriogeral.enumerador.TabelasRelatorioGeralPropostaEnum;

/**
 * Classe responsável por executar as consultas relativas ao relatório geral de
 * propostas
 *
 * @author Cayo Prado
 *
 */
public class RelatorioGeralPropostaDao extends GenericDao {

	private static final long serialVersionUID = 3281217818683458112L;

	@SuppressWarnings("unchecked")
	public List<RegistroRelatorioGeralPropostaDTO> consultarRelatorioGeralDePropostas(FiltroRelatorioGeralPropostaDTO filtro) {
		Query query = getEntityManager().createNativeQuery(montarSQLDeConsulta(filtro).toString());
		definirParametrosDeQuery(filtro, query);
		return converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(filtro, query.getResultList());
	}
	
	private List<RegistroRelatorioGeralPropostaDTO> converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(FiltroRelatorioGeralPropostaDTO filtro, List<Object[]> resultados) {
		List<RegistroRelatorioGeralPropostaDTO> registros = new ArrayList<>();
		
		List<CamposRelatorioGeralPropostaEnum> colunas = filtro.getColunasUtilizadasParaConsulta();
		RegistroRelatorioGeralPropostaDTO registro = null;
		
		for (Object[] resultado : resultados) {
			registro = new RegistroRelatorioGeralPropostaDTO();
			for (CamposRelatorioGeralPropostaEnum coluna : colunas) {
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

	private void adicionarParametroSeCampoPreenchido(Object campo, Query query, String nomeParametro) {
		if(ValidatorUtil.isNotEmpty(campo)) {
			query.setParameter(nomeParametro, campo);
		}
	}

	private void definirParametrosDeQuery(FiltroRelatorioGeralPropostaDTO filtro, Query query) {
		adicionarParametroSeCampoPreenchido(filtro.getNumeroProposta(), query, "numero");
		adicionarParametroSeCampoPreenchido(filtro.getAnoProposta(), query, "ano");
		adicionarParametroSeCampoPreenchido(filtro.getNomePrograma(), query, "nomePrograma");
		adicionarParametroSeCampoPreenchido(filtro.getIdEtapaAvaliacao(), query, "idetapaavaliacao");
		adicionarParametroSeCampoPreenchido(filtro.getIdModalidade(), query, "idModalidade");
		adicionarParametroSeCampoPreenchido(filtro.getIdModalidadeEnsino(), query, "idModalidadeEnsino");
		adicionarParametroSeCampoPreenchido(filtro.getDataInicial(), query, "periodoInicial");
		adicionarParametroSeCampoPreenchido(filtro.getDataFinal(), query, "periodoFinal");
		adicionarParametroSeCampoPreenchido(filtro.getDataFinal(), query, "periodoFinal");
		adicionarParametroSeCampoPreenchido(filtro.getStatusAdmissibilidade(), query, "statusAdmissibilidade");
		//26/10/21 - Novo campo status jurídico.
		adicionarParametroSeCampoPreenchido(filtro.getStatusJuridico(), query, "statusJuridico");

		if (Boolean.TRUE.equals(filtro.getEncaminhadaCapes())) {
			query.setParameter("situacaoEncaminhamento", TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR);
		}
		if (Boolean.TRUE.equals(filtro.getEncaminhadaProReitoria())) {
			query.setParameter("situacaoEncaminhamento", filtro.getEncaminhadaProReitoria());
		}
	}

	private StringBuilder montarSQLDeConsulta(FiltroRelatorioGeralPropostaDTO filtro) {
		StringBuilder sql = new StringBuilder();
		sql.append(montarClausulaWith(filtro));
		sql.append(montarClausulaSelect(filtro));
		sql.append(montarClausulaFrom(filtro));
		sql.append(montarClausulaWhere(filtro));
		sql.append(montarClausulaOrderBy(filtro));
		return sql;
	}
	
	private Object montarClausulaOrderBy(FiltroRelatorioGeralPropostaDTO filtro) {
		StringBuilder sql = new StringBuilder();
		sql.append(" ORDER BY PROPOSTA.AN_SOLICITACAO, PROPOSTA.NR_SOLICITACAO DESC, PESSOAIES.NM_PESSOA ASC ");
		return sql;
	}

	private void adicionarCondicaoSeCampoPreenchido(Object campo, StringBuilder sql, String condicao) {
		if(ValidatorUtil.isNotEmpty(campo)) {
			sql.append(condicao);
		}
	}
			

	private StringBuilder montarClausulaWhere(FiltroRelatorioGeralPropostaDTO filtro) {
		StringBuilder sql = new StringBuilder();
		
		sql.append(" WHERE PROPOSTAIES.IN_IES_PRINCIPAL = 1 ");
		adicionarCondicaoSeCampoPreenchido(filtro.getNumeroProposta(), sql, " AND PROPOSTA.NR_SOLICITACAO = :numero ");
		adicionarCondicaoSeCampoPreenchido(filtro.getAnoProposta(), sql, " AND PROPOSTA.AN_SOLICITACAO = :ano ");
		adicionarCondicaoSeCampoPreenchido(filtro.getNomePrograma(), sql, 
				" AND (" + SQLUtil.gerarLikeSemAcentos("PROPOSTA.NM_PROGRAMA", "'%' || :nomePrograma || '%'") + " " +
			    "	OR " + SQLUtil.gerarLikeSemAcentos("PROG.NM_PROGRAMA", "'%' || :nomePrograma || '%'") + ") ");
		adicionarCondicaoSeCampoPreenchido(filtro.getIdEtapaAvaliacao(), sql, " AND ETAPA.ID_ETAPA_AVALIACAO = :idetapaavaliacao ");
		adicionarCondicaoSeCampoPreenchido(filtro.getIdModalidade(), sql, " AND MODALIDADE.ID_PROGRAMA_MODALIDADE = :idModalidade ");
		adicionarCondicaoSeCampoPreenchido(filtro.getIdModalidadeEnsino(), sql, " AND MODALIDADE_ENSINO.ID_MODALIDADE_ENSINO = :idModalidadeEnsino ");
		adicionarCondicaoSeCampoPreenchido(filtro.getDataInicial(), sql, " AND :periodoInicial <= TRUNC(PROPOSTA.DH_CADASTRO) ");
		adicionarCondicaoSeCampoPreenchido(filtro.getDataInicial(), sql, " AND TRUNC(PROPOSTA.DH_CADASTRO) <= :periodoFinal ");
		adicionarCondicaoSeCampoPreenchido(filtro.getStatusAdmissibilidade(), sql, " AND STATUS.ST_ADMISSIBILIDADE = :statusAdmissibilidade ");
		adicionarCondicaoSeCampoPreenchido(filtro.getStatusJuridico(), sql, " AND INSTITUICAO.CS_STATUS_JURIDICO = :statusJuridico ");
		
		
		if (ValidatorUtil.isNotEmpty(filtro.getIdsInstituicoes())) {
			adicionarCondicaoSeCampoPreenchido(filtro.getIdsInstituicoes(), sql, " AND " + SQLUtil.gerarStringIn("INSTITUICAO.ID_INSTITUICAO_ENSINO", filtro.getIdsInstituicoes()));
		}
		//26/10/21 - Novo filtro statusJuridico
//		if (ValidatorUtil.isNotEmpty(filtro.getStatusJuridico())) {
//			adicionarCondicaoSeCampoPreenchido(filtro.getStatusJuridico(), sql, " AND " + SQLUtil.gerarLikeSemAcentos("INSTITUICAO.CS_STATUS_JURIDICO ", filtro.getStatusJuridico()));
//		}
		
		if (ValidatorUtil.isNotEmpty(filtro.getIdsCalendarios())) {
			adicionarCondicaoSeCampoPreenchido(filtro.getIdsCalendarios(), sql, " AND " + SQLUtil.gerarStringIn("CALENDARIO.ID_CALENDARIO_EVENTO", filtro.getIdsCalendarios()));
		}
		if (ValidatorUtil.isNotEmpty(filtro.getIdsAreasAvaliacao())) {
			adicionarCondicaoSeCampoPreenchido(filtro.getIdsAreasAvaliacao(), sql, " AND " + SQLUtil.gerarStringIn("AREAAVALIACAO.ID_AREA_AVALIACAO", filtro.getIdsAreasAvaliacao()));
		}
		if (ValidatorUtil.isNotEmpty(filtro.getIdsSituacoes())) {
			adicionarCondicaoSeCampoPreenchido(filtro.getIdsSituacoes(), sql, " AND " + SQLUtil.gerarStringIn("TIPOSIT.ID_PROP_TP_SITUACAO", filtro.getIdsSituacoes()));
		}
		
		if (Boolean.TRUE.equals(filtro.getEncaminhadaCapes()) || Boolean.TRUE.equals(filtro.getEncaminhadaProReitoria())) {
			sql.append(" AND EXISTS(SELECT 1 " +
					   "              FROM PPG_PCN.PROP_SITUACAO SIT " +
					   "				   INNER JOIN PPG_PCN.PROP_TP_SITUACAO TPSIT ON TPSIT.ID_PROP_TP_SITUACAO = SIT.ID_PROP_TP_SITUACAO" +
					   "			 WHERE SIT.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA" +
					   "			   AND TPSIT.ID_PROP_TP_SITUACAO = :situacaoEncaminhamento) ");
		}
		
		return sql;
	}

	private StringBuilder montarClausulaSelect(FiltroRelatorioGeralPropostaDTO filtro) {
		StringBuilder sql = new StringBuilder();
		List<CamposRelatorioGeralPropostaEnum> colunas = filtro.getColunasUtilizadasParaConsulta();
		if (colunas.size() > 0) {
			sql.append(" SELECT ");
			for (CamposRelatorioGeralPropostaEnum coluna : colunas) {
				sql.append(coluna.getSql() + " AS " + coluna.getNomeColunaSQL());
				if (!colunas.get(colunas.size() - 1).equals(coluna)) {
					sql.append(", ");
				}
			}
		}
		return sql;
	}

	private StringBuilder montarClausulaFrom(FiltroRelatorioGeralPropostaDTO filtro) {
		StringBuilder sql = new StringBuilder();
		List<TabelasRelatorioGeralPropostaEnum> tabelas = filtro.getTabelasUtilizadas();
		if (tabelas.size() > 0) {
			for (TabelasRelatorioGeralPropostaEnum tabela : tabelas) {
				sql.append(tabela.getClausulaJoin());
			}
		}
		return sql;
	}

	private StringBuilder montarClausulaWith(FiltroRelatorioGeralPropostaDTO filtro) {
		StringBuilder sql = new StringBuilder();
		List<TabelasClausulaWithRelatorioGeralPropostaEnum> clausulasWith =  new ArrayList<>(filtro.getClausulasWithUtilizadas());
		if (clausulasWith.size() > 0) {
			sql.append(" WITH ");
			for (TabelasClausulaWithRelatorioGeralPropostaEnum with : clausulasWith) {
				sql.append(with.getQuery());
				if (!clausulasWith.get(clausulasWith.size() - 1).equals(with)) {
					sql.append(", ");
				}
			}
		}
		return sql;
	}

}
