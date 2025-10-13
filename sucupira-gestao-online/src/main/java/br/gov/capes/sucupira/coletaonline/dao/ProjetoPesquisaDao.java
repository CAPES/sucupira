package br.gov.capes.sucupira.coletaonline.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.Query;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.ProgramaCapes;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.FinanciadorProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.HistoricoProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.IPessoaCategoriaMembro;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.NaturezaProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoLinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SituacaoProjeto;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoAgenciaFomento;

/**
 * Responsável realizar as consultas que diz respeito aos projetos de pesquisa
 * 
 * @author Jusabe Samuel
 *
 */
public class ProjetoPesquisaDao extends GenericDao{
	
	private static final Logger LOGGER = LoggerFactory.getLogger(ProjetoPesquisaDao.class);
	
	public static String SITUACAO_ANO = " 	SELECT MAX(max_id.id_projeto_pesquisa_situacao) as maior_id_situacao " +
										" 	FROM PPG_ONLINE.PROJETO_PESQUISA_SITUACAO max_id " +
										" 	WHERE max_id.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
										" 	AND (TRUNC(max_id.DT_SITUACAO), max_id.ID_TIPO_SITUACAO_PROJETO) = ( " +
										" 		SELECT TRUNC(max_tipo.DT_SITUACAO), MAX(max_tipo.ID_TIPO_SITUACAO_PROJETO) " +
										" 		FROM PPG_ONLINE.PROJETO_PESQUISA_SITUACAO max_tipo " +
										" 		WHERE max_tipo.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
										" 		AND TRUNC(max_tipo.DT_SITUACAO) = ( " +
										" 			SELECT TRUNC(MAX(max_date.dt_situacao)) " + 
										" 			FROM PPG_ONLINE.PROJETO_PESQUISA_SITUACAO max_date " +
										" 			WHERE max_date.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
										" 			AND EXTRACT(YEAR FROM max_date.DT_SITUACAO) <= :ano " +
										" 			GROUP BY max_date.ID_PROJETO_PESQUISA " +
										" 		) " +
										" 		GROUP BY max_tipo.ID_PROJETO_PESQUISA, TRUNC(max_tipo.DT_SITUACAO) " +
										" 	) " +
										"   GROUP BY max_id.id_projeto_pesquisa ";
	
	public static String SITUACAO_ATUAL = 	" 	SELECT MAX(max_id.id_projeto_pesquisa_situacao) as maior_id_situacao " +
											" 	FROM PPG_ONLINE.PROJETO_PESQUISA_SITUACAO max_id " +
											" 	WHERE max_id.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
											" 	AND (TRUNC(max_id.DT_SITUACAO), max_id.ID_TIPO_SITUACAO_PROJETO) = ( " +
											" 		SELECT TRUNC(max_tipo.DT_SITUACAO), MAX(max_tipo.ID_TIPO_SITUACAO_PROJETO) " +
											" 		FROM PPG_ONLINE.PROJETO_PESQUISA_SITUACAO max_tipo " +
											" 		WHERE max_tipo.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
											" 		AND TRUNC(max_tipo.DT_SITUACAO) = ( " +
											" 			SELECT TRUNC(MAX(max_date.dt_situacao)) " + 
											" 			FROM PPG_ONLINE.PROJETO_PESQUISA_SITUACAO max_date " +
											" 			WHERE max_date.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
											" 			AND EXTRACT(YEAR FROM max_date.DT_SITUACAO) <= EXTRACT(YEAR FROM SYSDATE) " +
											" 			GROUP BY max_date.ID_PROJETO_PESQUISA " +
											" 		) " +
											" 		GROUP BY max_tipo.ID_PROJETO_PESQUISA, TRUNC(max_tipo.DT_SITUACAO) " +
											" 	) " +
											"   GROUP BY max_id.id_projeto_pesquisa ";
	
	public LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<ProjetoPesquisa>>> findListagemProjetosPesquisaMap(int ano, String nomeProjeto, long idLinha, long idAreaConcentracao, long idNatureza, long idSituacao, long idPrograma, long idIes,
																																 long idFinanciador, String membroProjeto, String responsavelProjeto, PaginacaoListagem paginacao, ControladorLimiteConsulta limite,
																																 Date dataInicial, Date dataFinal) throws DAOException{
		
		/** TODO REMOVER
		 * Só imprimir o erro quando todos os valores forem nulos*/
		if(ValidatorUtil.isEmpty(ano) && 
				ValidatorUtil.isEmpty(nomeProjeto) && 
				ValidatorUtil.isEmpty(idLinha) &&
				ValidatorUtil.isEmpty(idAreaConcentracao) &&
				ValidatorUtil.isEmpty(idNatureza) &&
				ValidatorUtil.isEmpty(idSituacao) &&
				ValidatorUtil.isEmpty(idPrograma) &&
				ValidatorUtil.isEmpty(idIes) &&
				ValidatorUtil.isEmpty(idFinanciador) &&
				ValidatorUtil.isEmpty(membroProjeto) &&
				ValidatorUtil.isEmpty(responsavelProjeto) ) {
			String stackTrace = Arrays.toString(Thread.currentThread().getStackTrace());
			String valores = String.format("ano=%d, nomeProjeto=%s, idLinha=%d, idAreaConcentracao=%d, idNatureza=%d, idSituacao=%d, idPrograma=%d, idIes=%d, idFinanciador=%d, membroProjeto=%s, responsavelProjeto=%s ",
					ano, nomeProjeto, idLinha, idAreaConcentracao, idNatureza, idSituacao, idPrograma, idIes, idFinanciador, membroProjeto, responsavelProjeto);
			StringBuilder logConsulta = new StringBuilder("Executando a query 8sfx0z4sd7gbn. ");
			logConsulta.append("Valores Informados: " + valores);
			logConsulta.append("Stacktrace: ");
			logConsulta.append(stackTrace);
			logConsulta.append("Fim query 8sfx0z4sd7gbn\n");
			LOGGER.error(logConsulta.toString());
			throw new DAOException("Informe pelo menos um parâmetro na consulta.");
		}
		
		
		String select = " SELECT DISTINCT programa.id_programa, programa.cd_programa_ppg, programa.nm_programa, " +
						" ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoa_ies.nm_pessoa, " +
						" projeto.id_projeto_pesquisa AS idProjeto, projeto.nm_projeto, projeto.dt_inicio, " +
						" natureza.nm_natureza_projeto, " +
						
						" situacaoAno.id_projeto_pesquisa_situacao, situacaoAno.dt_situacao,  " +
						" tipoAno.id_tipo_situacao_projeto AS idSituacao, tipoAno.nm_TIPO_SITUACAO_PROJETO, " +

						" situacaoAtual.id_projeto_pesquisa_situacao as id_proj_pesq_sit_atual, situacaoAtual.dt_situacao as dt_situacao_atual,  " +
						" tipoAtual.id_tipo_situacao_projeto AS idSituacaoAtual, tipoAtual.nm_TIPO_SITUACAO_PROJETO as nm_TP_SIT_PROJ_atual ";
				
		String sql = 	" FROM ppg_online.projeto_pesquisa projeto " +
						" JOIN ppg_gestao.PROGRAMA_PPG programa ON projeto.id_programa = programa.ID_PROGRAMA " + 
						" JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.ID_PROGRAMA = programa.ID_PROGRAMA " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = pies.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " +
						
						//Situações ANO e Atual
						" JOIN ppg_online.projeto_pesquisa_situacao situacaoAno ON situacaoAno.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
						" JOIN ppg_online.TIPO_SITUACAO_PROJETO tipoAno ON tipoAno.ID_TIPO_SITUACAO_PROJETO = situacaoAno.ID_TIPO_SITUACAO_PROJETO " +
						" JOIN ppg_online.projeto_pesquisa_situacao situacaoAtual ON situacaoAtual.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
						" JOIN ppg_online.TIPO_SITUACAO_PROJETO tipoAtual ON tipoAtual.ID_TIPO_SITUACAO_PROJETO = situacaoAtual.ID_TIPO_SITUACAO_PROJETO " +

						//Natureza do Projeto
						" JOIN ppg_online.natureza_projeto natureza ON projeto.id_natureza_projeto = natureza.id_natureza_projeto " +
						
						" __MEMBRO_PROJETO__ " +
						
						" __FINANCIADOR__ " + 
						
						" WHERE (1=1) " +
						
						" __SITUACAO_ANO__ " + 
						
						" AND situacaoAtual.id_projeto_pesquisa_situacao = ( " +
							SITUACAO_ATUAL + 
						" ) " ;
		
		if(ano > 0){
			sql += " AND situacaoAno.id_projeto_pesquisa_situacao = ( " +
					SITUACAO_ANO +
					" ) " ;
			sql = sql.replaceFirst("__SITUACAO_ANO__", 	" AND (   " +
														" 	tipoAno.id_tipo_situacao_projeto NOT IN (:idTipoDesativado, :idTipoConcluido) " +  
														" 	OR EXTRACT(YEAR FROM situacaoAno.dt_situacao) = :ano " +  
														" ) ");
		} else if(ValidatorUtil.isNotEmpty(dataInicial) && ValidatorUtil.isNotEmpty(dataFinal)) {
			sql = sql.replaceFirst("__SITUACAO_ANO__", 	" AND ( EXISTS (Select 1  " + 
					"                    from ppg_online.projeto_pesquisa_situacao situacaoano1  " + 
					"                    where situacaoano1.id_projeto_pesquisa = projeto.id_projeto_pesquisa  " + 
					"                    and situacaoano1.id_tipo_situacao_projeto <> 1)  " + 
					"         AND( :dataInicial  BETWEEN situacaoano.dt_situacao and  " + 
					"         (Select situacaoano2.dt_situacao  " + 
					"             from ppg_online.projeto_pesquisa_situacao   situacaoano2   " + 
					"             where situacaoano2.id_projeto_pesquisa = projeto.id_projeto_pesquisa " + 
					"             and situacaoano2.id_tipo_situacao_projeto <> 1  " + 
					"             order by situacaoano2.dt_situacao desc fetch first 1 rows only)  " + 
					"         OR :dataFinal BETWEEN situacaoano.dt_situacao  " + 
					"         and  (Select situacaoano3.dt_situacao  " + 
					"         from ppg_online.projeto_pesquisa_situacao   situacaoano3 " + 
					"         where situacaoano3.id_projeto_pesquisa = projeto.id_projeto_pesquisa " + 
					"         and situacaoano3.id_tipo_situacao_projeto <> 1  " + 
					"         order by situacaoano3.dt_situacao desc fetch first 1 rows only))  " + 
					"        OR ( (situacaoano.dt_situacao >=  :dataInicial " + 
					"        AND situacaoano.dt_situacao <= :dataFinal ) " + 
					"        OR (tipoatual.id_tipo_situacao_projeto = 1  " + 
					"        and situacaoano.dt_situacao <= :dataFinal ) " + 
					"        ) ) ");
		} else 
			sql = sql.replaceFirst("__SITUACAO_ANO__", " ");
		
		if(isNotEmpty(nomeProjeto))
			sql += "AND " + SQLUtil.gerarLikeSemAcentos("projeto.nm_projeto", ":nomeProjeto") + " ";
		
		if(idLinha > 0){
			sql += 	" AND EXISTS ( " +
					"	SELECT 1 " +
					"	FROM ppg_online.projeto_linha_pesquisa plq " +
					"	WHERE plq.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
					"	AND plq.id_linha_pesquisa = :idLinha " +
					" ) ";
		}
		
		if(idAreaConcentracao > 0){
			sql += 	" AND EXISTS ( " +
					"	SELECT 1 " +
					"	FROM ppg_online.projeto_linha_pesquisa plq " +
					"	JOIN ppg_online.linha_pesquisa linha ON linha.id_linha_pesquisa = plq.id_linha_pesquisa " +
					"	WHERE plq.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
					"	AND linha.id_area_concentracao_programa = :idAreaConcentracao " +
					" ) ";
		}
		
		if(idNatureza > 0)
			sql += "AND natureza.id_natureza_projeto = :idNatureza ";
		
		if(idSituacao > 0)
			sql += "AND tipoAno.id_tipo_situacao_projeto = :idSituacao ";
		
		if(idPrograma > 0)
			sql += "AND projeto.id_programa = :idPrograma ";
		
		if(idIes > 0)
			sql += "AND pies.id_instituicao_ensino = :idIes ";
		else
			sql += "AND pies.IN_IES_PRINCIPAL = :inPrincipal ";
		
		if(isNotEmpty(membroProjeto) || isNotEmpty(responsavelProjeto)){
			
			sql = sql.replaceFirst("__MEMBRO_PROJETO__", 	" JOIN ppg_online.membro_projeto membro ON projeto.id_projeto_pesquisa = membro.id_projeto_pesquisa " +
															" JOIN corporativo.relacionamento_pessoa rel ON membro.id_relacionamento = rel.id_relacionamento " +
															" JOIN corporativo.papel_pessoa papel ON rel.id_sub_papel = papel.id_papel_pessoa " +
															" JOIN corporativo.pessoa p ON p.id_pessoa = papel.id_pessoa ");
			
			if(isNotEmpty(membroProjeto) && ano > 0){
				sql += 	" AND " + SQLUtil.gerarLikeSemAcentos("p.nm_pessoa", ":membroProjeto") + " " +
						" AND (membro.dt_fim IS NULL OR (EXTRACT(YEAR FROM membro.dt_fim) >= :ano)) "+
						" AND ( EXTRACT(YEAR FROM membro.dt_inicio) <= :ano)";
			} else if(isNotEmpty(membroProjeto) && ValidatorUtil.isNotEmpty(dataInicial) && ValidatorUtil.isNotEmpty(dataFinal)){
				sql += 	" AND " + SQLUtil.gerarLikeSemAcentos("p.nm_pessoa", ":membroProjeto") + " " +
						" AND ( membro.dt_fim IS NULL OR (EXTRACT(YEAR FROM membro.dt_fim)) >= (EXTRACT(YEAR FROM :dataFinal)) ) "+
						" AND (EXTRACT(YEAR FROM membro.dt_inicio)) <= (EXTRACT(YEAR FROM :dataInicial))";
			}
			if(isNotEmpty(responsavelProjeto))
				sql += "AND " + SQLUtil.gerarLikeSemAcentos("p.nm_pessoa", ":responsavelProjeto") + " AND membro.TP_RESPONSABILIDADE_MEMBRO = 1 ";
			
		}else{
			sql = sql.replaceFirst("__MEMBRO_PROJETO__", " ");
		}
		
		if(idFinanciador > 0){
			sql = sql.replaceFirst("__FINANCIADOR__", 	" JOIN ppg_online.agencia_fomento_projeto financiadorProjeto ON financiadorProjeto.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
														" JOIN ppg_online.agencia_fomento_programa programaFinanciador ON programaFinanciador.id_programa_financiador = financiadorProjeto.id_programa_financiador ");
			
			sql += " AND programaFinanciador.id_agencia_fomento = :idFinanciador ";
		}else
			sql = sql.replaceFirst("__FINANCIADOR__", " ");
		
		sql += " ORDER BY UPPER(projeto.nm_projeto) ";
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		setParamsFindGeral(q, ano, nomeProjeto, idLinha, idAreaConcentracao, idNatureza, idSituacao, idPrograma, idIes, idFinanciador, membroProjeto, responsavelProjeto, dataInicial, dataFinal);
	
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT(projeto.id_projeto_pesquisa)) " + sql);
			setParamsFindGeral(count, ano, nomeProjeto, idLinha, idAreaConcentracao, idNatureza, idSituacao, idPrograma, idIes, idFinanciador, membroProjeto, responsavelProjeto, dataInicial, dataFinal);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		if(limite != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT(projeto.id_projeto_pesquisa)) " + sql);
			setParamsFindGeral(count, ano, nomeProjeto, idLinha, idAreaConcentracao, idNatureza, idSituacao, idPrograma, idIes, idFinanciador, membroProjeto, responsavelProjeto,dataInicial, dataFinal);
			
			Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			limite.setQuantidadeTotalRegistro(Integer.parseInt(quant.toString()));
			q.setMaxResults(limite.getLimiteMaximoConsulta());
		}

		LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<ProjetoPesquisa>>> projetos = new LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<ProjetoPesquisa>>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			Programa programa = new Programa(parseLong(obj[i++]));
			programa.setCodigo((String)obj[i++]);
			programa.setNome((String)obj[i++]);
			
			InstituicaoEnsino ies = new InstituicaoEnsino(parseLong(obj[i++]));
			ies.setSgInstituicaoEnsino((String)obj[i++]);
			ies.setNmPessoa((String)obj[i++]);
			
			if(!projetos.containsKey(ies)){
				projetos.put(ies, new LinkedHashMap<Programa, ArrayList<ProjetoPesquisa>>());
			}
			
			if(!projetos.get(ies).containsKey(programa)){
				projetos.get(ies).put(programa, new ArrayList<ProjetoPesquisa>());
			}
			
			ProjetoPesquisa projeto = new ProjetoPesquisa();
			projeto.setId(((BigDecimal)obj[i++]).longValue());
			projeto.setNome((String)obj[i++]);
			projeto.setDataInicio((Date) obj[i++]);
			projeto.getNatureza().setNome((String)obj[i++]);
			
			projeto.setSituacaoAno(new HistoricoProjetoPesquisa());
			projeto.getSituacaoAno().setId(((BigDecimal)obj[i++]).longValue());
			projeto.getSituacaoAno().setDataSituacao((Date)obj[i++]);
			projeto.getSituacaoAno().setSituacao(new SituacaoProjeto());
			projeto.getSituacaoAno().getSituacao().setId(((BigDecimal)obj[i++]).longValue());
			projeto.getSituacaoAno().getSituacao().setNome((String)obj[i++]);
			
			projeto.setSituacaoAtual(new HistoricoProjetoPesquisa());
			projeto.getSituacaoAtual().setId(((BigDecimal)obj[i++]).longValue());
			projeto.getSituacaoAtual().setDataSituacao((Date)obj[i++]);
			projeto.getSituacaoAtual().setSituacao(new SituacaoProjeto());				
			projeto.getSituacaoAtual().getSituacao().setId(((BigDecimal)obj[i++]).longValue());
			projeto.getSituacaoAtual().getSituacao().setNome((String)obj[i++]);
			projeto.setNomeSituacaoProjeto(projeto.getNome() + " (" + projeto.getSituacaoAtual().getSituacao().getNome() + ")");
			
			projetos.get(ies).get(programa).add(projeto);
		}
		
		return projetos;
	}
	
	/**
	 * Método responsável por retornar o quantitativo dos Projetos de Pesquisa
	 * 
	 * @param nomePrograma
	 * @param idIes
	 * @return
	 */
	public long findQuantitativoProjetoPesquisa (long ano, long idIes, long idPrograma, long idLinha){
		
		String select = "SELECT COUNT(DISTINCT(projeto.id_projeto_pesquisa)) ";
		
		String sql = 	" FROM ppg_online.projeto_pesquisa projeto " +
				" JOIN ppg_gestao.PROGRAMA_PPG programa ON projeto.id_programa = programa.ID_PROGRAMA " +
				" INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = PROGRAMA.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +
				" JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.ID_PROGRAMA = programa.ID_PROGRAMA " +
				" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = pies.id_instituicao_ensino " +
				" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " +
				
				//Situações ANO e Atual
				" JOIN ppg_online.projeto_pesquisa_situacao situacaoAno ON situacaoAno.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
				" JOIN ppg_online.TIPO_SITUACAO_PROJETO tipoAno ON tipoAno.ID_TIPO_SITUACAO_PROJETO = situacaoAno.ID_TIPO_SITUACAO_PROJETO " +
				" JOIN ppg_online.projeto_pesquisa_situacao situacaoAtual ON situacaoAtual.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
				" JOIN ppg_online.TIPO_SITUACAO_PROJETO tipoAtual ON tipoAtual.ID_TIPO_SITUACAO_PROJETO = situacaoAtual.ID_TIPO_SITUACAO_PROJETO " +

				//Natureza do Projeto
				" JOIN ppg_online.natureza_projeto natureza ON projeto.id_natureza_projeto = natureza.id_natureza_projeto ";
		
		if (idLinha > 0)
			sql +=  " LEFT JOIN PPG_ONLINE.PROJETO_LINHA_PESQUISA PLP ON PLP.ID_PROJETO_PESQUISA = projeto.ID_PROJETO_PESQUISA ";
		
		 sql += " WHERE (1=1) " +
				
				" AND situacaoAno.id_projeto_pesquisa_situacao = ( " +
					SITUACAO_ANO + 
				" ) " +
				
				" __SITUACAO_ANO__ " + 
				
				" AND situacaoAtual.id_projeto_pesquisa_situacao = ( " +
					SITUACAO_ATUAL + 
				" ) " ;
		
		if(ano > 0){
			sql = sql.replaceFirst("__SITUACAO_ANO__", 	" AND (   " +
														" 	tipoAno.id_tipo_situacao_projeto NOT IN (:idTipoDesativado, :idTipoConcluido) " +  
														" 	OR EXTRACT(YEAR FROM situacaoAno.dt_situacao) = :ano " +  
														" ) ");
		}else
			sql = sql.replaceFirst("__SITUACAO_ANO__", " ");
		
		if(idPrograma > 0)
			sql += "AND projeto.id_programa = :idPrograma ";
		
		if(idIes > 0)
			sql += "AND (pies.id_instituicao_ensino = :idIes OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes) ";
		else
			sql += "AND pies.IN_IES_PRINCIPAL = :inPrincipal ";
		
		if (idLinha > 0)
			sql += " AND PLP.ID_LINHA_PESQUISA = :idLinha ";
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		
		q.setParameter("ano", ano > 0 ? ano : CalendarUtil.getAnoAtual());

		if(ano > 0){
			q.setParameter("idTipoConcluido", SituacaoProjeto.CONCLUIDO);
			q.setParameter("idTipoDesativado", SituacaoProjeto.DESATIVADO);
		}
		
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		else
			q.setParameter("inPrincipal", Boolean.TRUE);
		
		if(idLinha > 0)
			q.setParameter("idLinha", idLinha);
		
		Long quant = ((BigDecimal) q.getSingleResult()).longValue();
		
		return quant;
	}
	
	/**
	 * Preenche os parametros da consulta geral de projetos
	 * @param q
	 * @param ano
	 * @param nomeProjeto
	 * @param idLinha
	 * @param idAreaConcentracao
	 * @param idNatureza
	 * @param idSituacao
	 * @param idPrograma
	 * @param idIes
	 * @param idFinanciador
	 * @param membroProjeto
	 * @param responsavelProjeto
	 * @param dataInicial
	 * @param dataFinal
	 */
	private void setParamsFindGeral(Query q, int ano, String nomeProjeto, long idLinha, long idAreaConcentracao, long idNatureza, long idSituacao, long idPrograma, long idIes, long idFinanciador, String membroProjeto, String responsavelProjeto, Date dataInicial, Date dataFinal){

		if(ano > 0){
			q.setParameter("ano", ano > 0 ? ano : CalendarUtil.getAnoAtual());
			q.setParameter("idTipoConcluido", SituacaoProjeto.CONCLUIDO);
			q.setParameter("idTipoDesativado", SituacaoProjeto.DESATIVADO);
		}
		
		if(isNotEmpty(nomeProjeto))
			q.setParameter("nomeProjeto", "%"+nomeProjeto.toUpperCase()+"%");
		
		if(idLinha > 0)
			q.setParameter("idLinha", idLinha);
		
		if(idAreaConcentracao > 0)
			q.setParameter("idAreaConcentracao", idAreaConcentracao);
		
		if(idNatureza > 0)
			q.setParameter("idNatureza", idNatureza);
		
		if(idSituacao > 0)
			q.setParameter("idSituacao", idSituacao);

		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		else
			q.setParameter("inPrincipal", Boolean.TRUE);
		
		if(idFinanciador > 0)
			q.setParameter("idFinanciador", idFinanciador);
		
		if(isNotEmpty(membroProjeto))
			q.setParameter("membroProjeto", "%"+membroProjeto.toUpperCase()+"%");
		
		if(isNotEmpty(responsavelProjeto))
			q.setParameter("responsavelProjeto", "%"+responsavelProjeto.toUpperCase()+"%");

		if(isNotEmpty(dataInicial))
			q.setParameter("dataInicial", dataInicial);
		
		if(isNotEmpty(dataFinal))
			q.setParameter("dataFinal", dataFinal);

	}
	
	public List<ProjetoPesquisa> findGeral(int ano, String nomeProjeto, long idLinha, long idAreaConcentracao, long idNatureza, long idSituacao, long idPrograma, long idIes, long idFinanciador, String membroProjeto,
										   String responsavelProjeto, PaginacaoListagem paginacao, ControladorLimiteConsulta limite, Date dataInicial, Date dataFinal) throws DAOException{
		LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<ProjetoPesquisa>>> mapa = findListagemProjetosPesquisaMap(ano, 
																													nomeProjeto, 
																													idLinha, 
																													idAreaConcentracao, 
																													idNatureza, 
																													idSituacao, 
																													idPrograma, 
																													idIes,
																													idFinanciador,
																													membroProjeto, 
																													responsavelProjeto, 
																													paginacao,
																													limite,
																													dataInicial,
																													dataFinal);
		
		List<ProjetoPesquisa> projetos = new ArrayList<ProjetoPesquisa>();
		for(InstituicaoEnsino ies : mapa.keySet()){
			for(Programa programa : mapa.get(ies).keySet()){
				projetos.addAll(mapa.get(ies).get(programa));
			}
		}
		
		return projetos;
	}
	
	/**
	 * Busca os {@link ProjetoPesquisa} de um programa que foram criados até a data ou ano passado
	 * @param idPrograma
	 * @param data
	 * @param ano
	 * @return
	 * @throws DAOException 
	 */
	public List<ProjetoPesquisa> findByProgramaCriadoAteDataAno(long idPrograma, Date data, int ano) throws DAOException {
		List<ProjetoPesquisa> projetosRetorno = new ArrayList<>();
		List<ProjetoPesquisa> projetos = findGeral(0, null, 0, 0, 0, 0, idPrograma, 0, 0, null, null, null, null, null, null);
		for(ProjetoPesquisa projeto : projetos){
			if(data != null){
				if(CalendarUtil.isOrdemTemporal(projeto.getDataInicio(), data, true)){
					projetosRetorno.add(projeto);
				}
			}else if(CalendarUtil.getAno(projeto.getDataInicio()) <= ano){
				projetosRetorno.add(projeto);
			}
		}
		return projetosRetorno;
	}
	
	/**
	 * Recupera os {@link ProjetoPesquisa} de acordo com o programa
	 * 
	 * @param idPrograma
	 * @return
	 * @throws DAOException
	 */
	public List<ProjetoPesquisa> findByPrograma(long idPrograma, long idProjetoAtual) throws DAOException{
		List<ProjetoPesquisa> projetos = findGeral(0, null, 0, 0, 0, 0, idPrograma, 0, 0, null, null, null, null, null, null);
		if(idProjetoAtual > 0){
			projetos.remove(new ProjetoPesquisa(idProjetoAtual));
		}
		return projetos;
	}
	
	/**
	 * Retorna os projetos de pesquisa do financiador
	 * @param idFinanciador
	 * @param idPrograma
	 * @return
	 * @throws DAOException 
	 */
	public List<ProjetoPesquisa> findProjetobyFinanciadores (long idFinanciador, long idPrograma) throws DAOException{
		return findGeral(0, null, 0, 0, 0, 0, idPrograma, 0, idFinanciador, null, null, null, null, null, null);
	}
	
	/**
	 * R do financiador
	 * @param idFinanciador
	 * @param idPrograma
	 * @return
	 * @throws DAOException 
	 */
	public List<ProjetoPesquisa> findByLinhaArea (int ano, long idLinhaPesquisa, long idAreaConcentracao, long idPrograma) throws DAOException{
		return findGeral(ano, null, idLinhaPesquisa, idAreaConcentracao, 0, 0, idPrograma, 0, 0, null, null, null, null, null, null);
	}
	
	/**
	 * Retorna o número de participações em {@link ProjetoPesquisa}
	 * @param ano
	 * @param idPrograma
	 * @param idDocente
	 * @param responsavel
	 * @return
	 */
	public int findQuantitativoProjetoDocente(int ano, long idPrograma, long idDocente, Boolean responsavel){
		HashMap<Long, Integer> mapa = findQuantitativoProjetoDocente(ano, idPrograma, Arrays.asList(idDocente), responsavel);
		return mapa.containsKey(idDocente) ? mapa.get(idDocente).intValue() : 0;
	}
	
	/**
	 * Retorna o número de participações em {@link ProjetoPesquisa}
	 * @param ano
	 * @param idPrograma
	 * @param idsDocente
	 * @param responsavel
	 * @return
	 */
	public HashMap<Long, Integer> findQuantitativoProjetoDocente(int ano, long idPrograma, List<Long> idsDocente, Boolean responsavel){
		
		String sql = 	" SELECT DISTINCT COUNT(DISTINCT projeto.id_projeto_pesquisa), membro.id_docente " +
				 
						" FROM ppg_online.projeto_pesquisa projeto " +
						" JOIN ppg_online.membro_projeto membro ON membro.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
						
						" JOIN ppg_online.projeto_pesquisa_situacao situacaoAno ON situacaoAno.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
						" JOIN ppg_online.TIPO_SITUACAO_PROJETO tipoAno ON tipoAno.ID_TIPO_SITUACAO_PROJETO = situacaoAno.ID_TIPO_SITUACAO_PROJETO " +
						
						" WHERE membro.id_docente IS NOT NULL " +
						" AND projeto.id_programa = :idPrograma " +
						" AND situacaoAno.id_projeto_pesquisa_situacao = ( " +
							SITUACAO_ANO + 
						" ) ";
		
		if(ano > 0){
			sql += 	" AND EXTRACT(YEAR FROM membro.dt_inicio) <= :ano " +
					" AND ( " +
					"	membro.dt_fim IS NULL" +
					"	OR EXTRACT(YEAR FROM membro.dt_fim) >= :ano" +
					" ) ";
		}
		
		if(isNotEmpty(idsDocente))
			sql += " AND " + SQLUtil.gerarStringIn("membro.id_docente", idsDocente);
		
		if(responsavel != null)
			sql += " AND membro.tp_responsabilidade_membro = :responsavel ";
		
		sql += " GROUP BY membro.id_docente ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);			
		if(responsavel != null)
			q.setParameter("responsavel", responsavel);
		
		HashMap<Long, Integer> result = new HashMap<Long, Integer>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultados = q.getResultList();
		for(Object[] obj: resultados){
			result.put(parseLong(obj[1]), parseInteger(obj[0]));
		}
		
		return result;
	}
	
	
	/**
	 * Método que retorna um mapa com o quantitativo de participação em projeto como docente em projetos de pesquisa em programas externos ao programa do docente.
	 * @param ano
	 * @param idPrograma
	 * @param idsDocente
	 * @param responsavel
	 * @return
	 */
	public HashMap<Long, Integer> findQuantitativoProjetoDocenteEmOutrosProgramas(int ano, long idPrograma, long idPessoa, Boolean responsavel){
		
		StringBuilder sql = new StringBuilder();
		
		sql.append(" SELECT DISTINCT COUNT(DISTINCT projeto.id_projeto_pesquisa), projeto.id_programa " +
				 
						" FROM ppg_online.projeto_pesquisa projeto " +
						" JOIN ppg_online.membro_projeto membro ON membro.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
						
						" JOIN ppg_online.docente docente on docente.id_docente = membro.id_docente " +
						" JOIN ppg_online.docente_categoria dc on docente.id_docente = dc.id_docente " +
						" JOIN corporativo.relacionamento_pessoa rp on rp.id_relacionamento = docente.id_relacionamento " +
						" JOIN corporativo.papel_pessoa sub on sub.id_papel_pessoa = rp.id_sub_papel " +
						" JOIN corporativo.pessoa p on p.id_pessoa = sub.id_pessoa " +
						" JOIN ppg_online.projeto_pesquisa_situacao situacaoAno ON situacaoAno.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
						" JOIN ppg_online.TIPO_SITUACAO_PROJETO tipoAno ON tipoAno.ID_TIPO_SITUACAO_PROJETO = situacaoAno.ID_TIPO_SITUACAO_PROJETO " +
						
						" WHERE membro.id_docente IS NOT NULL " +
						" AND projeto.id_programa <> :idPrograma " +
						" AND situacaoAno.id_projeto_pesquisa_situacao = ( " +
							SITUACAO_ANO + 
						" ) ");
		
		if(ano > 0){
			
			sql.append(" AND EXTRACT(YEAR FROM dc.dt_inicio) <= :ano " +
					" AND ( " +
					"	dc.dt_fim IS NULL " +
					"	OR EXTRACT(YEAR FROM dc.dt_fim) >= :ano " +
					" ) ");
			
			sql.append(" AND EXTRACT(YEAR FROM membro.dt_inicio) <= :ano " +
					" AND ( " +
					"	membro.dt_fim IS NULL" +
					"	OR EXTRACT(YEAR FROM membro.dt_fim) >= :ano" +
					" ) ");
		}
		
		sql.append(" AND p.id_pessoa = :idPessoa");
		
		if(responsavel != null)
			sql.append(" AND membro.tp_responsabilidade_membro = :responsavel ");
		
		sql.append(" GROUP BY projeto.id_programa ");
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);			
		if(responsavel != null)
			q.setParameter("responsavel", responsavel);
		
		HashMap<Long, Integer> result = new HashMap<Long, Integer>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultados = q.getResultList();
		for(Object[] obj: resultados){
			result.put(parseLong(obj[1]), parseInteger(obj[0]));
		}
		
		return result;
	}
	
	public long findQuantitativoProjetoExistente(String nome, long natureza, Date dtInicio, long situacao, long programaId, long idProjeto) {
		String select = " SELECT COUNT(DISTINCT(pesquisa.id_projeto_pesquisa)) " +
					"	FROM ppg_online.projeto_pesquisa pesquisa";
					
		String sql ="	JOIN ppg_online.projeto_pesquisa_situacao situacao ON situacao.id_projeto_pesquisa_situacao = pesquisa.id_projeto_pesquisa_situacao " +
					"	JOIN ppg_online.tipo_situacao_projeto tipoProjeto ON tipoProjeto.id_tipo_situacao_projeto = situacao.id_tipo_situacao_projeto " +
					"	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = pesquisa.ID_PROGRAMA " +
					"	WHERE  " + SQLUtil.gerarLikeSemAcentos("pesquisa.nm_projeto", ":nome") +
					"	AND pesquisa.id_natureza_projeto = :natureza" + 
					"	AND programa.id_programa = :programa " +
					"	AND pesquisa.dt_inicio = :inicio " +
					"	AND tipoProjeto.id_tipo_situacao_projeto = :situacao";

		if(idProjeto > 0)
			sql += " AND pesquisa.id_projeto_pesquisa <> :idProjeto";
			
		Query q = getEntityManager().createNativeQuery(select+sql);
		q.setParameter("nome", nome.trim());
		q.setParameter("natureza", natureza);
		q.setParameter("inicio", dtInicio);
		q.setParameter("situacao", situacao);
		q.setParameter("programa", programaId);
		
		if(idProjeto > 0)
			q.setParameter("idProjeto", idProjeto);
		
		Long quant = ((BigDecimal) q.getSingleResult()).longValue();
		
		return quant;
	}
	
	/**
	 * Retorna os projetos de pesquisa, baseado no ano, discente, docente ou participante externo
	 * @param ano
	 * @param idDiscente
	 * @param idDocente
	 * @param idParticipanteExterno
	 * @return
	 * @throws DAOException
	 */
	public List<ProjetoPesquisa> findByCategoriaPrograma(int ano, long idDiscente, long idDocente, long idParticipanteExterno, long idPosDoc, long idEgresso) {
		return findByCategoriaPrograma(ano, 0, idDiscente, idDocente, idParticipanteExterno, idPosDoc,idEgresso);
	}

	public List<ProjetoPesquisa> findByDocente(long idPrograma, long idDocente){

		String sql = 	selectByCategoriaPrograma();

		//Linha e Área de Concentração
		sql +=	" LEFT JOIN ( " +
				"	SELECT plp.id_projeto_pesquisa, plp.id_linha_pesquisa " +
				"	FROM ppg_online.projeto_linha_pesquisa plp " +
				"	WHERE plp.dt_inicio = ( " +
				"		SELECT MAX(plp_max.dt_inicio) " +
				"		FROM ppg_online.projeto_linha_pesquisa plp_max " +
				"		WHERE EXTRACT(YEAR FROM plp_max.dt_inicio) <= :anoLinha " +
				"		AND plp_max.id_projeto_pesquisa = plp.id_projeto_pesquisa " +
				"	) " +
				" ) projeto_linha ON projeto_linha.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
				" LEFT JOIN ppg_online.linha_pesquisa linha ON linha.id_linha_pesquisa = projeto_linha.id_linha_pesquisa " +
				" LEFT JOIN ppg_online.area_concentracao_programa area ON linha.id_area_concentracao_programa = area.id_area_concentracao_programa " +

				" WHERE situacaoAtual.id_projeto_pesquisa_situacao = ( " +
				SITUACAO_ATUAL +
				" ) ";

		/*if(ano > 0){
			sql += 	" AND EXTRACT(YEAR FROM membro.dt_inicio) <= :ano " +
					" AND ( " +
					"	membro.dt_fim IS NULL" +
					"	OR EXTRACT(YEAR FROM membro.dt_fim) >= :ano" +
					" ) ";
		}*/


		if(idPrograma > 0)
			sql += " AND projeto.id_programa = :idPrograma ";

		if(idDocente > 0)
			sql += " AND membro.id_docente = :idDocente ";




		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("anoLinha", CalendarUtil.getAnoAtual());

		if(idDocente > 0)
			q.setParameter("idPrograma", idPrograma);

		if(idDocente > 0)
			q.setParameter("idDocente", idDocente);





		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		return preparaListaByResultado(lista);

	}
	private String selectByCategoriaPrograma() {
		String sql = 	" SELECT DISTINCT projeto.id_projeto_pesquisa, " +
						" projeto.nm_projeto, projeto.dt_inicio, " +
						" natureza.nm_natureza_projeto, " +
						" linha.nm_linha_pesquisa, area.nm_area_concentracao_programa," +
						
						" situacaoAtual.id_projeto_pesquisa_situacao, situacaoAtual.dt_situacao,  " +
						" tipoAtual.id_tipo_situacao_projeto AS idSituacao, tipoAtual.nm_TIPO_SITUACAO_PROJETO " +
		
						//Projeto e Membros
						" FROM ppg_online.projeto_pesquisa projeto " +
						" JOIN ppg_online.membro_projeto membro ON projeto.id_projeto_pesquisa = membro.id_projeto_pesquisa " +
						
						//Situação Atual do Projeto
						" JOIN ppg_online.projeto_pesquisa_situacao situacaoAtual ON situacaoAtual.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
						" JOIN ppg_online.TIPO_SITUACAO_PROJETO tipoAtual ON tipoAtual.ID_TIPO_SITUACAO_PROJETO = situacaoAtual.ID_TIPO_SITUACAO_PROJETO " +
						
						//Natureza
				" JOIN ppg_online.natureza_projeto natureza ON projeto.id_natureza_projeto = natureza.id_natureza_projeto ";
		return sql;
	}

	public List<ProjetoPesquisa> findByCategoriaProgramaPeriodo(Date dataInicial, Date dataFinal, int ano, long idDiscente, long idDocente, long idParticipanteExterno, long idPosDoc, long idEgresso) {
		String sql = "SELECT DISTINCT projeto.id_projeto_pesquisa, " + 
				"                projeto.nm_projeto, " + 
				"                projeto.dt_inicio, " + 
				"                situacaoatual.dt_situacao, " + 
				"                tipoatual.nm_tipo_situacao_projeto, " +
				"                membro.dt_inicio as inicio_membro, " + 
				"                membro.dt_fim " + 
				" FROM ppg_online.projeto_pesquisa projeto " + 
				" JOIN ppg_online.membro_projeto                membro ON projeto.id_projeto_pesquisa = membro.id_projeto_pesquisa " + 
				" JOIN ppg_online.projeto_pesquisa_situacao     situacaoatual ON situacaoatual.id_projeto_pesquisa_situacao = projeto.id_projeto_pesquisa_situacao " + 
				" JOIN ppg_online.tipo_situacao_projeto         tipoatual ON tipoatual.id_tipo_situacao_projeto = situacaoatual.id_tipo_situacao_projeto " + 
				" WHERE 1 = 1 ";
		
		if(dataInicial != null && dataFinal != null) {
			sql +=  "  AND (  " + 
					"        (membro.dt_inicio <= :dataInicial  " + 
					"            AND (membro.dt_fim >= :dataInicial OR membro.dt_fim IS NULL) )   " + 
					"        OR (membro.dt_inicio  >= :dataInicial " + 
					"            AND membro.dt_inicio  <= :dataFinal )    " + 
					"        )";
		}
		
		if(ano > 0)
			sql += "AND ( (EXTRACT(YEAR FROM membro.dt_inicio) <= :ano) " +
						"AND (membro.dt_fim IS NULL OR EXTRACT(YEAR FROM membro.dt_fim) >= :ano) )";

		if(idDiscente > 0)
			sql += " AND membro.id_discente = :idDiscente ";

		if(idDocente > 0)
			sql += " AND membro.id_docente = :idDocente ";

		if(idParticipanteExterno > 0)
			sql += " AND membro.ID_PARTICIPANTE_PPG_IES = :idParticipanteExterno ";

		if (idPosDoc > 0)
			sql += " AND membro.ID_POS_DOC = :idPosDoc ";


        if (idEgresso > 0)
            sql += " AND membro.ID_EGRESSO = :idEgresso ";
        
        sql += " ORDER BY membro.dt_inicio, membro.dt_fim";

		Query q = getEntityManager().createNativeQuery(sql);
		
		if(dataInicial != null && dataFinal != null) {
			q.setParameter("dataInicial", dataInicial);
			q.setParameter("dataFinal", dataFinal);
		}
		
		if(ano > 0)
			q.setParameter("ano", ano);
			
		if(idDiscente > 0)
			q.setParameter("idDiscente", idDiscente);
		
		if(idDocente > 0)
			q.setParameter("idDocente", idDocente);
		
		if(idParticipanteExterno > 0)
			q.setParameter("idParticipanteExterno", idParticipanteExterno);
		
		if(idPosDoc > 0)
			q.setParameter("idPosDoc", idPosDoc);
		
        if(idEgresso > 0)
            q.setParameter("idEgresso", idEgresso);

        List<ProjetoPesquisa> projetos = new ArrayList<>();

        @SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		for(Object[] obj : lista){
			int i = 0;
			
			ProjetoPesquisa projeto = new ProjetoPesquisa();
			projeto.setId(parseLong(obj[i++]));
			projeto.setNome((String)obj[i++]);
			projeto.setDataInicio((Date) obj[i++]);
			
			projeto.setSituacaoAtual(new HistoricoProjetoPesquisa());
			projeto.getSituacaoAtual().setDataSituacao((Date)obj[i++]);
			projeto.getSituacaoAtual().setSituacao(new SituacaoProjeto());
			projeto.getSituacaoAtual().getSituacao().setNome((String)obj[i++]);
			
			projeto.setMembroResponsavel(new MembroProjeto());
			projeto.getMembroResponsavel().setDataInicio(parseDate(obj[i++]));
			projeto.getMembroResponsavel().setDataFim(parseDate(obj[i++]));

			projetos.add(projeto);
		}
		
		return projetos;
	}

	/**
	 * Retorna os projetos de pesquisa, baseado no ano, discente, docente ou participante externo
	 * @param ano
	 * @param idLinhaPesquisa
	 * @param idDiscente
	 * @param idDocente
	 * @param idParticipanteExterno
	 * @return
	 * @throws DAOException
	 */
	public List<ProjetoPesquisa> findByCategoriaPrograma(int ano, long idLinhaPesquisa, long idDiscente, long idDocente, long idParticipanteExterno, long idPosDoc, long idEgresso) {
		String sql = 	selectByCategoriaPrograma();
						
						//Linha e Área de Concentração
		sql +=	" LEFT JOIN ( " +
						"	SELECT plp.id_projeto_pesquisa, plp.id_linha_pesquisa " +
						"	FROM ppg_online.projeto_linha_pesquisa plp " +
						"	WHERE plp.dt_inicio = ( " +
						"		SELECT MAX(plp_max.dt_inicio) " +
						"		FROM ppg_online.projeto_linha_pesquisa plp_max " +
						"		WHERE EXTRACT(YEAR FROM plp_max.dt_inicio) <= :anoLinha " +
						"		AND plp_max.id_projeto_pesquisa = plp.id_projeto_pesquisa " +
						"	) " +
						" ) projeto_linha ON projeto_linha.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
						" LEFT JOIN ppg_online.linha_pesquisa linha ON linha.id_linha_pesquisa = projeto_linha.id_linha_pesquisa " +
						" LEFT JOIN ppg_online.area_concentracao_programa area ON linha.id_area_concentracao_programa = area.id_area_concentracao_programa " +
						
						" WHERE situacaoAtual.id_projeto_pesquisa_situacao = ( " +
							SITUACAO_ATUAL + 
						" ) ";
		
		if(ano > 0){
			sql += 	" AND EXTRACT(YEAR FROM membro.dt_inicio) <= :ano " +
					" AND ( " +
					"	membro.dt_fim IS NULL" +
					"	OR EXTRACT(YEAR FROM membro.dt_fim) >= :ano" +
					" ) ";
		}
		
		if(idLinhaPesquisa > 0){
			sql += 	" AND linha.id_linha_pesquisa = :idLinhaPesquisa ";
		}
		
		if(idDiscente > 0)
			sql += " AND membro.id_discente = :idDiscente ";
		
		if(idDocente > 0)
			sql += " AND membro.id_docente = :idDocente ";
		
		if(idParticipanteExterno > 0)
			sql += " AND membro.ID_PARTICIPANTE_PPG_IES = :idParticipanteExterno ";

		if (idPosDoc > 0)
			sql += " AND membro.ID_POS_DOC = :idPosDoc ";


        if (idEgresso > 0)
            sql += " AND membro.ID_EGRESSO = :idEgresso ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("anoLinha", ano > 0 ? ano : CalendarUtil.getAnoAtual());
		
		if(ano > 0)
			q.setParameter("ano", ano);
		if(idLinhaPesquisa > 0)
			q.setParameter("idLinhaPesquisa", idLinhaPesquisa);
		if(idDiscente > 0)
			q.setParameter("idDiscente", idDiscente);
		if(idDocente > 0)
			q.setParameter("idDocente", idDocente);
		if(idParticipanteExterno > 0)
			q.setParameter("idParticipanteExterno", idParticipanteExterno);
		if (idPosDoc > 0)
			q.setParameter("idPosDoc", idPosDoc);
        if (idEgresso > 0)
            q.setParameter("idEgresso", idEgresso);
		

		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		return preparaListaByResultado(lista);
	}

	private List<ProjetoPesquisa> preparaListaByResultado(List<Object[]> lista){
		List<ProjetoPesquisa> projetos = new ArrayList<>();

		for(Object[] obj : lista){
			
			int i = 0;
			
			ProjetoPesquisa projeto = new ProjetoPesquisa();

			projeto.setId(((BigDecimal)obj[i++]).longValue());
			projeto.setNome((String)obj[i++]);
			projeto.setDataInicio((Date) obj[i++]);
			projeto.getNatureza().setNome((String)obj[i++]);
			
			projeto.setLinhaPesquisa(new LinhaPesquisa());
			projeto.getLinhaPesquisa().setNome((String)obj[i++]);
			projeto.getLinhaPesquisa().setAreaConcentracaoPrograma(new AreaConcentracaoPrograma());
			projeto.getLinhaPesquisa().getAreaConcentracaoPrograma().setNome((String)obj[i++]);
			
			projeto.setSituacaoAtual(new HistoricoProjetoPesquisa());
			projeto.getSituacaoAtual().setId(((BigDecimal)obj[i++]).longValue());
			projeto.getSituacaoAtual().setDataSituacao((Date)obj[i++]);
			projeto.getSituacaoAtual().setSituacao(new SituacaoProjeto());
			projeto.getSituacaoAtual().getSituacao().setId(((BigDecimal)obj[i++]).longValue());
			projeto.getSituacaoAtual().getSituacao().setNome((String)obj[i++]);

			projetos.add(projeto);
		}
		
		return projetos;
	}
	
	/**
	 * Retorna os projetos de pesquisa agrupados pelos membros do projeto
	 * @param ano
	 * @param idPrograma
	 * @param idLinha
	 * @param pessoasCategoriaMembro
	 * @return
	 */
	public <T extends IPessoaCategoriaMembro> HashMap<IPessoaCategoriaMembro, Set<ProjetoPesquisa>> findGeralByMembros(int ano, long idPrograma, long idLinha, List<T> pessoasCategoriaMembro){
		
		String sql = 	" SELECT DISTINCT membro.id_discente, membro.id_docente, membro.id_participante_ppg_ies, " +
						" projeto.id_projeto_pesquisa, " +
						" projeto.nm_projeto, projeto.dt_inicio, " +
						" linha.NM_LINHA_PESQUISA, area.nm_area_concentracao_programa, natureza.nm_natureza_projeto, " +
						
						" situacaoAno.id_projeto_pesquisa_situacao, situacaoAno.dt_situacao,  " +
						" tipoAno.id_tipo_situacao_projeto AS idSituacao, tipoAno.nm_TIPO_SITUACAO_PROJETO " +
		
						" FROM ppg_online.projeto_pesquisa projeto " +
						" JOIN ppg_gestao.PROGRAMA_PPG programa ON projeto.id_programa = programa.ID_PROGRAMA " + 
						" JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.ID_PROGRAMA = programa.ID_PROGRAMA " +
						
						//Situações ANO
						" JOIN ppg_online.projeto_pesquisa_situacao situacaoAno ON situacaoAno.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
						" JOIN ppg_online.TIPO_SITUACAO_PROJETO tipoAno ON tipoAno.ID_TIPO_SITUACAO_PROJETO = situacaoAno.ID_TIPO_SITUACAO_PROJETO " +
						
						//Linha, Area, Natureza
						" LEFT JOIN ( " +
						"	SELECT plp.id_projeto_pesquisa, plp.id_linha_pesquisa " +
						"	FROM ppg_online.projeto_linha_pesquisa plp " +
						"	WHERE plp.dt_inicio = ( " +
						"		SELECT MAX(plp_max.dt_inicio) " +
						"		FROM ppg_online.projeto_linha_pesquisa plp_max " +
						"		WHERE EXTRACT(YEAR FROM plp_max.dt_inicio) <= :ano " +
						"		AND plp_max.id_projeto_pesquisa = plp.id_projeto_pesquisa " +
						"	) " +
						" ) projeto_linha ON projeto_linha.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
						" LEFT JOIN ppg_online.linha_pesquisa linha ON linha.id_linha_pesquisa = projeto_linha.id_linha_pesquisa " +
						" LEFT JOIN ppg_online.area_concentracao_programa area ON linha.id_area_concentracao_programa = area.id_area_concentracao_programa " +
						" JOIN ppg_online.natureza_projeto natureza ON projeto.id_natureza_projeto = natureza.id_natureza_projeto " +
						
						" JOIN ppg_online.membro_projeto membro ON projeto.id_projeto_pesquisa = membro.id_projeto_pesquisa " +
						
						" WHERE EXTRACT(YEAR FROM membro.DT_INICIO) <= :ano " +
						" AND ( " +
						"   membro.dt_fim IS NULL " +
						"   OR EXTRACT(YEAR FROM membro.DT_FIM) >= :ano " +
						" ) " +
						" AND situacaoAno.id_projeto_pesquisa_situacao = ( " +
							SITUACAO_ANO + 
						" ) " +
						" AND ( " +
						" 	tipoAno.id_tipo_situacao_projeto NOT IN (:idTipoDesativado, :idTipoConcluido) " +  
						" 	OR EXTRACT(YEAR FROM situacaoAno.dt_situacao) = :ano " +  
						" ) ";
		
		T pessoaCategoriaMembroLista = pessoasCategoriaMembro.get(0);
		
		if(pessoaCategoriaMembroLista instanceof Discente){
			
			sql += " AND " + SQLUtil.gerarStringInPersistDB("membro.id_discente", pessoasCategoriaMembro);
			
		}else if(pessoaCategoriaMembroLista instanceof Docente){
			
			sql += " AND " + SQLUtil.gerarStringInPersistDB("membro.id_docente", pessoasCategoriaMembro);
			
		}else if(pessoaCategoriaMembroLista instanceof ParticipanteProgramaIes){
			
			sql += " AND " + SQLUtil.gerarStringInPersistDB("membro.id_participante_ppg_ies", pessoasCategoriaMembro);
			
		}
		
		if(idPrograma > 0){
			sql += " AND projeto.id_programa = :idPrograma ";
		}
		if(idLinha > 0){
			sql += " AND linha.id_linha_pesquisa = :idLinha ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano > 0 ? ano : CalendarUtil.getAnoAtual());
		q.setParameter("idTipoConcluido", SituacaoProjeto.CONCLUIDO);
		q.setParameter("idTipoDesativado", SituacaoProjeto.DESATIVADO);
		
		if(idPrograma > 0){
			q.setParameter("idPrograma", idPrograma);
		}
		if(idLinha > 0){
			q.setParameter("idLinha", idLinha);
		}
		
		HashMap<IPessoaCategoriaMembro, Set<ProjetoPesquisa>> mapaProjetos = new HashMap<IPessoaCategoriaMembro, Set<ProjetoPesquisa>>();
		
		int i;
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			
			IPessoaCategoriaMembro pessoaCategoriaMembro = null;
			if(parseLong(obj[0]) > 0){
				pessoaCategoriaMembro = new Discente(parseLong(obj[0]));
			}else if(parseLong(obj[1]) > 0){
				pessoaCategoriaMembro = new Docente(parseLong(obj[1]));
			}else if(parseLong(obj[2]) > 0){
				pessoaCategoriaMembro = new ParticipanteProgramaIes(parseLong(obj[2]));
			}
			
			i= 3;
			
			if(!mapaProjetos.containsKey(pessoaCategoriaMembro)){
				mapaProjetos.put(pessoaCategoriaMembro, new LinkedHashSet<ProjetoPesquisa>());
			}
			
			ProjetoPesquisa projeto = new ProjetoPesquisa();
			projeto.setId(parseLong(obj[i++]));
			projeto.setNome((String)obj[i++]);
			projeto.setDataInicio((Date) obj[i++]);
			
			projeto.setLinhaPesquisa(new LinhaPesquisa());
			projeto.getLinhaPesquisa().setNome((String)obj[i++]);
			projeto.getLinhaPesquisa().setAreaConcentracaoPrograma(new AreaConcentracaoPrograma());
			projeto.getLinhaPesquisa().getAreaConcentracaoPrograma().setNome((String)obj[i++]);
			
			projeto.getNatureza().setNome((String)obj[i++]);
			
			projeto.setSituacaoAno(new HistoricoProjetoPesquisa());
			projeto.getSituacaoAno().setId(((BigDecimal)obj[i++]).longValue());
			projeto.getSituacaoAno().setDataSituacao((Date)obj[i++]);
			projeto.getSituacaoAno().setSituacao(new SituacaoProjeto());
			projeto.getSituacaoAno().getSituacao().setId(((BigDecimal)obj[i++]).longValue());
			projeto.getSituacaoAno().getSituacao().setNome((String)obj[i++]);
			
			mapaProjetos.get(pessoaCategoriaMembro).add(projeto);
		}
		
		return mapaProjetos;
	}
	
	/**
	 * Retorna o total de {@link ProjetoPesquisa} baseado na situação atual
	 * 
	 * @param idPrograma
	 * @param idSituacao
	 * @param ano
	 * @return
	 */
	public int findTotalProjetosPesquisaBySituacao(long idPrograma, long idSituacao, int ano) {
		HashMap<Long, Long> mapa = findTotalProjetosPesquisaBySituacao(Arrays.asList(idPrograma), idSituacao, ano);
		return mapa.containsKey(idPrograma) ? mapa.get(idPrograma).intValue() : 0;
	}
	
	/**
	 * Retorna o total de {@link ProjetoPesquisa} baseado na situação atual
	 * 
	 * @param idsPrograma
	 * @param idCalendario
	 * @param idSituacao
	 * @param anoReferencia
	 * @param allProgramas 
	 * @return
	 */
	public HashMap<Long,Long> findTotalProjetosPesquisaBySituacao(List<Long> idsPrograma, long idSituacao, int ano) {
		String sql = 	" SELECT COUNT(DISTINCT projeto.id_projeto_pesquisa), projeto.id_programa " +
				 
						" FROM ppg_online.projeto_pesquisa projeto " +
						
						" JOIN ppg_online.projeto_pesquisa_situacao situacaoAno ON situacaoAno.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
						" JOIN ppg_online.TIPO_SITUACAO_PROJETO tipoAno ON tipoAno.ID_TIPO_SITUACAO_PROJETO = situacaoAno.ID_TIPO_SITUACAO_PROJETO " +
						
						" WHERE " + SQLUtil.gerarStringIn("projeto.id_programa", idsPrograma) +
						" AND situacaoAno.id_projeto_pesquisa_situacao = ( " +
							SITUACAO_ANO + 
						" ) " +
						" AND (   " +
						" 	tipoAno.id_tipo_situacao_projeto NOT IN (:idTipoDesativado, :idTipoConcluido) " +  
						" 	OR EXTRACT(YEAR FROM situacaoAno.dt_situacao) = :ano " +  
						" ) " +
						" AND tipoAno.id_tipo_situacao_projeto = :idSituacao " +
						
						" GROUP BY projeto.id_programa ";	
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);			
		q.setParameter("idTipoConcluido", SituacaoProjeto.CONCLUIDO);
		q.setParameter("idTipoDesativado", SituacaoProjeto.DESATIVADO);
		q.setParameter("idSituacao", idSituacao);
		
		HashMap<Long, Long> mapa = new HashMap<Long, Long>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista)
			mapa.put(((BigDecimal)obj[1]).longValue(), ((BigDecimal)obj[0]).longValue());
		
		return mapa;
	}

	/**
	 * Retorna todas as descrições dos projetos de pesquisa
	 * @param ids
	 * @return
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public HashMap<Long, String> findDescricao(List<Long> ids) throws IOException, SQLException {

		String sql = " SELECT id_projeto_pesquisa, ds_projeto " +
					 " FROM ppg_online.projeto_pesquisa " +
					 " WHERE " + SQLUtil.gerarStringIn("id_projeto_pesquisa", ids);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		HashMap<Long, String> mapa = new HashMap<Long, String>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista)
			mapa.put(((BigDecimal)obj[0]).longValue(), parseString(obj[1]));
		
		return mapa;
	}

	public List<ProjetoPesquisa> findByProgramaDataSituacao(long idPrograma, Date dataSituacao, boolean incluirEgressoPosDoc, PaginacaoListagem paginacao){
		String projecaoBase = " SELECT projeto.ID_PROJETO_PESQUISA " ;
		
		String sqlBase = " FROM ppg_online.projeto_pesquisa projeto " +
						 "	JOIN ppg_online.natureza_projeto natureza ON projeto.id_natureza_projeto = natureza.id_natureza_projeto " +
						 "	JOIN ppg_online.projeto_pesquisa_situacao situacaoAno ON situacaoAno.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
						 "	JOIN ppg_online.TIPO_SITUACAO_PROJETO tipoAno ON tipoAno.ID_TIPO_SITUACAO_PROJETO = situacaoAno.ID_TIPO_SITUACAO_PROJETO ";
		
		String whereBase = " WHERE situacaoAno.id_projeto_pesquisa_situacao = (" + SITUACAO_ATUAL + ") " ;
		
		String whereComplemento = "	AND projeto.ID_PROGRAMA = :idPrograma " +
						   		  "	AND ( tipoAno.ID_TIPO_SITUACAO_PROJETO = :andamento OR TRUNC(situacaoAno.DT_SITUACAO) >= :dataSituacao )";
		
		String orderBase = " ORDER BY projeto.NM_PROJETO ";
		
		String projecao = " SELECT projeto.ID_PROJETO_PESQUISA, " +
						  "		  projeto.NM_PROJETO, " +
						  "		  natureza.NM_NATUREZA_PROJETO, " +
						  "		  tipoAno.ID_TIPO_SITUACAO_PROJETO, " +
						  "		  tipoAno.NM_TIPO_SITUACAO_PROJETO, " +
						  "		  situacaoAno.DT_SITUACAO, " +
						  "		  membro.ID_MEMBRO_PROJETO, " +
						  "		  membro.TP_RESPONSABILIDADE_MEMBRO, " +
						  "		  membro.ID_RELACIONAMENTO, " +
						  "		  membro.ID_PAPEL_PESSOA, " +
						  "		  membro.ID_TIPO_PAPEL, " +
						  "		  membro.DS_TIPO_PAPEL," +
						  "		  membro.ID_PESSOA, " +
						  "		  membro.NM_PESSOA, " +
						  "		  membro.id_discente, " +
						  "		  projetoLinha.ID_PROJETO_LINHA_PESQUISA, " +
						  "		  linha.ID_LINHA_PESQUISA, " +
						  "		  linha.NM_LINHA_PESQUISA, " +
						  "		  financiador.ID_FINANCIADOR_PROJETO, financiador.ID_PROGRAMA_FINANCIADOR, " +
						  "		  financiador.ID_AGENCIA_FOMENTO, financiador.ID_TIPO_AGENCIA_FOMENTO, financiador.NM_TIPO_AGENCIA_FOMENTO, " +
						  "		  financiador.ID_PESSOA AS ID_PESSOA_FIN, financiador.NM_PESSOA AS NM_PESSOA_FIN, " +
						  "		  financiador.ID_PROGRAMA_CAPES,financiador.NM_PROGRAMA_CAPES, " +
						  "		  financiador.ID_PROGRAMA_EXTERNO, financiador.NM_PROGRAMA_EXTERNO ";
		
		String join = " LEFT JOIN ( " +
					  "		SELECT plp.ID_PROJETO_LINHA_PESQUISA ,plp.id_projeto_pesquisa, plp.id_linha_pesquisa " +
					  "		FROM ppg_online.projeto_linha_pesquisa plp " +
					  "		WHERE plp.dt_inicio = ( " +
					  "			SELECT MAX(plp_max.dt_inicio) " +
					  "			FROM ppg_online.projeto_linha_pesquisa plp_max " +
					  "			WHERE plp_max.id_projeto_pesquisa = plp.id_projeto_pesquisa " +
					  "			) " +
					  " 	) projetoLinha ON projetoLinha.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
					  " LEFT JOIN ppg_online.linha_pesquisa linha ON linha.id_linha_pesquisa = projetoLinha.id_linha_pesquisa " +
					  " LEFT JOIN (" +
					  "		SELECT membro.ID_MEMBRO_PROJETO, " +
					  "			   membro.ID_PROJETO_PESQUISA, " +
					  "			   membro.TP_RESPONSABILIDADE_MEMBRO, " +
					  "			   membro.ID_RELACIONAMENTO, " +
					  "		       membro.id_discente, " +
					  "		  	   subPapel.ID_PAPEL_PESSOA, " +
					  "		  	   tpPapel.ID_TIPO_PAPEL, " +
					  "		  	   tpPapel.DS_TIPO_PAPEL," +
					  "		  	   pessoaMembro.ID_PESSOA, " +
					  "		  	   pessoaMembro.NM_PESSOA " +
					  "		FROM ppg_online.MEMBRO_PROJETO membro " +
					  "			JOIN corporativo.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = membro.ID_RELACIONAMENTO " +
					  "			JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
					  "			JOIN CORPORATIVO.TIPO_PAPEL_PESSOA tpPapel ON tpPapel.ID_TIPO_PAPEL = subPapel.ID_TIPO_PAPEL " +
					  "			JOIN CORPORATIVO.PESSOA pessoaMembro ON pessoaMembro.ID_PESSOA = subPapel.ID_PESSOA " +
					  "			LEFT JOIN PPG_ONLINE.DISCENTE discente ON discente.ID_DISCENTE = membro.ID_DISCENTE " + 
					  "				AND discente.ID_GRAU_ACADEMICO = :graduacao " +
					  "		WHERE ((TRUNC(membro.dt_inicio) <= :dataSituacao AND (membro.dt_fim IS NULL OR TRUNC(membro.dt_fim) >= :dataSituacao)) " +
					  "				OR TRUNC(membro.dt_inicio) > :dataSituacao) " +
					  "			AND discente.ID_DISCENTE IS NULL " +
					  "			AND rel.id_tipo_relacionamento != :idTpRelEgresso " +
					  "			AND rel.id_tipo_relacionamento != :idTpRelPosDoc " +
					  "	) membro ON membro.ID_PROJETO_PESQUISA = projeto.ID_PROJETO_PESQUISA " +
					  "	LEFT JOIN (" +
					  " 		SELECT  projetoFinanciador.ID_FINANCIADOR_PROJETO, projetoFinanciador.ID_PROJETO_PESQUISA, financiador.ID_PROGRAMA_FINANCIADOR," +
					  "				agencia.ID_AGENCIA_FOMENTO, tpAgencia.ID_TIPO_AGENCIA_FOMENTO, tpAgencia.NM_TIPO_AGENCIA_FOMENTO, " +
					  "				pessoa.ID_PESSOA, pessoa.NM_PESSOA, programaCapes.ID_PROGRAMA_CAPES,programaCapes.NM_PROGRAMA_CAPES, " +
					  "				programaFomento.ID_PROGRAMA_EXTERNO, programaFomento.NM_PROGRAMA_EXTERNO " +
					  "		FROM PPG_ONLINE.AGENCIA_FOMENTO_PROJETO projetoFinanciador " +
					  "			JOIN PPG_ONLINE.AGENCIA_FOMENTO_PROGRAMA financiador ON financiador.ID_PROGRAMA_FINANCIADOR = projetoFinanciador.ID_PROGRAMA_FINANCIADOR " +
					  "			JOIN PPG_GESTAO.AGENCIA_FOMENTO agencia ON agencia.ID_AGENCIA_FOMENTO = financiador.ID_AGENCIA_FOMENTO " +
					  "			JOIN PPG_GESTAO.TIPO_AGENCIA_FOMENTO tpAgencia ON tpAgencia.ID_TIPO_AGENCIA_FOMENTO = agencia.ID_TIPO_AGENCIA_FOMENTO " +
					  "			JOIN CORPORATIVO.PAPEL_PESSOA papel ON papel.ID_PAPEL_PESSOA = agencia.ID_AGENCIA_FOMENTO " +
					  "			JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = papel.ID_PESSOA " +
					  "			LEFT JOIN CORPORATIVO.PROGRAMA_CAPES programaCapes ON programaCapes.ID_PROGRAMA_CAPES = financiador.ID_PROGRAMA_CAPES " +
					  "			LEFT JOIN PPG_GESTAO.PROGRAMA_FOMENTO_EXTERNO programaFomento ON programaFomento.ID_PROGRAMA_EXTERNO = financiador.ID_PROGRAMA_EXTERNO" +
					  "	) financiador ON financiador.ID_PROJETO_PESQUISA = projeto.ID_PROJETO_PESQUISA ";
		
		Query q = null;
		
		if (paginacao != null){
			
			String sql = projecaoBase+sqlBase+whereBase+whereComplemento+orderBase;
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+sql+")");
			count.setParameter("idPrograma", idPrograma);
			count.setParameter("dataSituacao", dataSituacao);
			count.setParameter("andamento", SituacaoProjeto.EM_ANDAMENTO);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			Query base = getEntityManager().createNativeQuery(sql);
			base.setParameter("idPrograma", idPrograma);
			base.setParameter("dataSituacao", dataSituacao);
			base.setParameter("andamento", SituacaoProjeto.EM_ANDAMENTO);
			base.setFirstResult(paginacao.getFirstResult());
			base.setMaxResults(paginacao.getMaxResult());
			
			List<Object> lista = base.getResultList();
			if (ValidatorUtil.isEmpty(lista))
				return new ArrayList<>();
			
			List<Long> ids = new ArrayList<>();
			for (Object obj : lista){
				if (obj instanceof Object[])
					ids.add(parseLong(((Object[]) obj)[0]));
				else
					ids.add(parseLong(obj));
			}
			q = getEntityManager().createNativeQuery(projecao+sqlBase+join+whereBase+" AND "+SQLUtil.gerarStringIn("projeto.ID_PROJETO_PESQUISA", ids)+orderBase);
		} else {
			q = getEntityManager().createNativeQuery(projecao+sqlBase+join+whereBase+whereComplemento+orderBase);
			
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("andamento", SituacaoProjeto.EM_ANDAMENTO);
		}
		q.setParameter("dataSituacao", dataSituacao);
		q.setParameter("graduacao", GrauAcademico.BACHARELADO);
		q.setParameter("idTpRelEgresso", incluirEgressoPosDoc ? 0 : TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO);
		q.setParameter("idTpRelPosDoc", incluirEgressoPosDoc ? 0 : TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC);
		
		List<ProjetoPesquisa> resultado = new ArrayList<>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			ProjetoPesquisa projeto = new ProjetoPesquisa(parseLong(obj[i++]));
			projeto.setNome(parseString(obj[i++]));
			projeto.setNatureza(new NaturezaProjeto());
			projeto.getNatureza().setNome(parseString(obj[i++]));
			projeto.setSituacaoAtual(new HistoricoProjetoPesquisa());
			projeto.getSituacaoAtual().setSituacao(new SituacaoProjeto(parseLong(obj[i++])));
			projeto.getSituacaoAtual().getSituacao().setNome(parseString(obj[i++]));
			projeto.getSituacaoAtual().setDataSituacao(parseDate(obj[i++]));
			MembroProjeto membro = new MembroProjeto();
			membro.setId(parseLong(obj[i++]));
			membro.setResponsavelProjeto(parseBoolean(obj[i++]));
			membro.setRelacionamento(new RelacionamentoPessoa(parseLong(obj[i++])));
			membro.getRelacionamento().setSubPapel(new PapelPessoa(parseLong(obj[i++])));
			membro.setCategoria(new TipoPapelPessoa(parseLong(obj[i++])));
			membro.getCategoria().setDescricao(parseString(obj[i++]));
			membro.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			membro.getRelacionamento().getSubPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			
			Long idDiscente = parseLong(obj[i++]);
			if (idDiscente != null && idDiscente > 0)
				membro.setDiscente(new Discente(idDiscente));
			
			projeto.setMembros(new ArrayList<MembroProjeto>());
			
			if (ValidatorUtil.isNotEmpty(membro)){
				projeto.getMembros().add(membro);
				if (membro.isResponsavelProjeto())
					projeto.setMembroResponsavel(membro);
			}
			
			ProjetoLinhaPesquisa projetoLinha = new ProjetoLinhaPesquisa();
			projetoLinha.setId(parseLong(obj[i++]));
			projetoLinha.setLinhaPesquisa(new LinhaPesquisa());
			projetoLinha.getLinhaPesquisa().setId(parseLong(obj[i++]));
			projetoLinha.getLinhaPesquisa().setNome(parseString(obj[i++]));
			
			FinanciadorProjeto financiador = new FinanciadorProjeto();
			financiador.setId(parseLong(obj[i++]));
			financiador.setProgramaFinanciador(new ProgramaFinanciador());
			financiador.getProgramaFinanciador().setId(parseLong(obj[i++]));
			financiador.getProgramaFinanciador().setFinanciador(new Financiador());
			financiador.getProgramaFinanciador().getFinanciador().setId(parseLong(obj[i++]));
			financiador.getProgramaFinanciador().getFinanciador().setTipoAgenciaFomento(new TipoAgenciaFomento());
			financiador.getProgramaFinanciador().getFinanciador().getTipoAgenciaFomento().setId(parseLong(obj[i++]));
			financiador.getProgramaFinanciador().getFinanciador().getTipoAgenciaFomento().setNomeTipoAgenciaFomento(parseString(obj[i++]));
			financiador.getProgramaFinanciador().getFinanciador().setPessoa(new PessoaJuridica());
			financiador.getProgramaFinanciador().getFinanciador().getPessoa().setId(parseLong(obj[i++]));
			financiador.getProgramaFinanciador().getFinanciador().getPessoa().setNmPessoa(parseString(obj[i++]));
			financiador.getProgramaFinanciador().setProgramaCapes(new ProgramaCapes(parseLong(obj[i++])));
			financiador.getProgramaFinanciador().getProgramaCapes().setNmProgramaCapes(parseString(obj[i++]));
			financiador.getProgramaFinanciador().setProgramaExterno(new ProgramaFomentoExterno(parseLong(obj[i++])));
			financiador.getProgramaFinanciador().getProgramaExterno().setNmProgramaExterno(parseString(obj[i++]));
			
			projeto.setHistoricoLinha(new ArrayList<ProjetoLinhaPesquisa>());
			if (ValidatorUtil.isNotEmpty(projetoLinha))
				projeto.getHistoricoLinha().add(projetoLinha);
			
			projeto.setFinanciadores(new ArrayList<FinanciadorProjeto>());
			if (ValidatorUtil.isNotEmpty(financiador))
				projeto.getFinanciadores().add(financiador);
			
			if (!resultado.contains(projeto))
				resultado.add(projeto);
			else{
				int index = resultado.indexOf(projeto);
				
				if (ValidatorUtil.isNotEmpty(membro) && !resultado.get(index).getMembros().contains(membro)){
					resultado.get(index).getMembros().add(membro);
					if (membro.isResponsavelProjeto())
						resultado.get(index).setMembroResponsavel(membro);
				}
				
				if (ValidatorUtil.isNotEmpty(projetoLinha) && !resultado.get(index).getHistoricoLinha().contains(projetoLinha))
					resultado.get(index).getHistoricoLinha().add(projetoLinha);
				
				if (ValidatorUtil.isNotEmpty(financiador) && !resultado.get(index).getFinanciadores().contains(financiador))
					resultado.get(index).getFinanciadores().add(financiador);
			}
		}
		
		return resultado;
	}
	
	public List<ProjetoPesquisa> findProjetosByLinhaOrPrograma(int ano, long idLinha, long idPrograma, long idIes) throws DAOException{

		String sql = " SELECT DISTINCT projeto.id_projeto_pesquisa, " +
				 " projeto.nm_projeto, projeto.dt_inicio, " +
				 " situacaoAtual.id_projeto_pesquisa_situacao as id_proj_pesq_sit_atual, situacaoAtual.dt_situacao as dt_situacao_atual, " +
				 " tipoAtual.id_tipo_situacao_projeto AS idSituacaoAtual, tipoAtual.nm_TIPO_SITUACAO_PROJETO as nm_TP_SIT_PROJ_atual " +

				 " FROM ppg_online.projeto_pesquisa projeto " +
				 " JOIN ppg_gestao.PROGRAMA_PPG programa ON projeto.id_programa = programa.ID_PROGRAMA " +
				 " JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.ID_PROGRAMA = programa.ID_PROGRAMA " +
				 " JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = pies.id_instituicao_ensino " +
				 " JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " +

				 " JOIN ppg_online.projeto_pesquisa_situacao situacaoAno ON situacaoAno.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
				 " JOIN ppg_online.TIPO_SITUACAO_PROJETO tipoAno ON tipoAno.ID_TIPO_SITUACAO_PROJETO = situacaoAno.ID_TIPO_SITUACAO_PROJETO " +
				 " JOIN ppg_online.projeto_pesquisa_situacao situacaoAtual ON situacaoAtual.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
				 " JOIN ppg_online.TIPO_SITUACAO_PROJETO tipoAtual ON tipoAtual.ID_TIPO_SITUACAO_PROJETO = situacaoAtual.ID_TIPO_SITUACAO_PROJETO " +
				 " JOIN ppg_online.natureza_projeto natureza ON projeto.id_natureza_projeto = natureza.id_natureza_projeto " +

				 " WHERE (1=1) " +

				 " __SITUACAO_ANO__ " +

				 " AND situacaoAtual.id_projeto_pesquisa_situacao = ( " + SITUACAO_ATUAL + " ) ";

		if (ano > 0) {
			sql += " AND situacaoAno.id_projeto_pesquisa_situacao = ( " + SITUACAO_ANO + " ) ";
			sql = sql.replaceFirst("__SITUACAO_ANO__",
					" AND (   " + " 	tipoAno.id_tipo_situacao_projeto NOT IN (:idTipoDesativado, :idTipoConcluido) "
							+ " 	OR EXTRACT(YEAR FROM situacaoAno.dt_situacao) = :ano " + " ) ");
		}  else
			sql = sql.replaceFirst("__SITUACAO_ANO__", " ");

		if (idLinha > 0) {
			sql += " AND EXISTS ( " + "	SELECT 1 " + "	FROM ppg_online.projeto_linha_pesquisa plq "
					+ "	WHERE plq.id_projeto_pesquisa = projeto.id_projeto_pesquisa "
					+ "	AND plq.id_linha_pesquisa = :idLinha " + " ) ";
		}

		if (idPrograma > 0)
			sql += "AND projeto.id_programa = :idPrograma ";

		if (idIes > 0)
			sql += "AND pies.id_instituicao_ensino = :idIes ";
		else
			sql += "AND pies.IN_IES_PRINCIPAL = :inPrincipal ";

		sql += " ORDER BY UPPER(projeto.nm_projeto) ";

		Query q = getEntityManager().createNativeQuery(sql);
		setParamsFindGeral(q, ano, null, idLinha, 0, 0, 0, idPrograma, idIes, 0, null, null, null, null);

		List<ProjetoPesquisa> projetos = new ArrayList<ProjetoPesquisa>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {

			int i = 0;

			ProjetoPesquisa projeto = new ProjetoPesquisa();
			projeto.setId(((BigDecimal) obj[i++]).longValue());
			projeto.setNome((String) obj[i++]);
			projeto.setDataInicio((Date) obj[i++]);
			projeto.setSituacaoAtual(new HistoricoProjetoPesquisa());
			projeto.getSituacaoAtual().setId(((BigDecimal) obj[i++]).longValue());
			projeto.getSituacaoAtual().setDataSituacao((Date) obj[i++]);
			projeto.getSituacaoAtual().setSituacao(new SituacaoProjeto());
			projeto.getSituacaoAtual().getSituacao().setId(((BigDecimal) obj[i++]).longValue());
			projeto.getSituacaoAtual().getSituacao().setNome((String) obj[i++]);
			projeto.setNomeSituacaoProjeto(projeto.getNome() + " (" + projeto.getSituacaoAtual().getSituacao().getNome() + ")");

			projetos.add(projeto);
		}

		return projetos;
	}
	
}