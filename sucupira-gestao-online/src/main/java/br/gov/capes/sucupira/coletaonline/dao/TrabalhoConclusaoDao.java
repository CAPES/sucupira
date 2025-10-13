package br.gov.capes.sucupira.coletaonline.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Idioma;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.ProgramaCapes;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoVinculo;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AtividadeAtuacao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.BancaExaminadora;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoEntidadeAtuacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoExpectativaAtuacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoOrientador;
import br.gov.capes.sucupira.coletaonline.dto.TrabalhoConclusaoDto;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoAgenciaFomento;

/**
 * DAO responsável por realizar consultas referentes ao trabalho de conclusão
 * 
 * @author Thiago Adelino
 *
 */
public class TrabalhoConclusaoDao extends GenericDao{

	private static final long serialVersionUID = 3977190400672601623L;

	/**
	 * Retorna o {@link TrabalhoConclusao} pelo período do programa instituição ensino
	 * 
	 * @param idIes
	 * @param idPrograma
	 * @param inicio
	 * @param fim
	 * @return
	 */
	public Map<String, Map<String, ArrayList<TrabalhoConclusao>>> findByPeriodoProgramaIes(Long idIes, Long idPrograma, Date inicio, Date fim){
		
		StringBuilder hql = new StringBuilder();
		hql.append( " SELECT ie.nmPessoa, p.nome,p.codigo, tc, autor  " +
					" FROM TrabalhoConclusao tc " +
					" JOIN tc.producao prod  " +
					" JOIN prod.autores autor " +
					" JOIN prod.programa p " +
					" JOIN prod.instituicaoEnsino ie " +
					" WHERE prod.dataExclusao IS NULL ");
		
		if(!isEmpty(inicio)&&!isEmpty(fim)){
			hql.append("AND prod.dataProducao BETWEEN :inicio AND :fim ");
		}
		
		if(!isEmpty(idIes) && idIes != -1){
			hql.append(" AND ie.id = :idIes ");
		}
		
		if(!isEmpty(idPrograma) && idPrograma != -1){
			hql.append(" AND p.id = :idPrograma ");
		}
		
		Query q = getEntityManager().createQuery(hql.toString());
		
		if(!isEmpty(inicio)&&!isEmpty(fim)){
			q.setParameter("inicio", inicio);
			q.setParameter("fim", fim);
		}
		
		if(!isEmpty(idPrograma) && idPrograma != -1){
			q.setParameter("idPrograma", idPrograma);
		}
		
		if(!isEmpty(idIes) && idIes != -1){
			q.setParameter("idIes", idIes);
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();

		Map<String,Map<String, ArrayList<TrabalhoConclusao>>> mapa = new HashMap<String, Map<String, ArrayList<TrabalhoConclusao>>>();
		
		for(Object[] obj: result){
			int i = 0;
			
			String nomeIes = (String)obj[i++];
			String nomePrograma = (String)obj[i++]+"("+(String)obj[i++]+")";
			
			TrabalhoConclusao tc = (TrabalhoConclusao)obj[i++];
			AutorProducao autor = (AutorProducao)obj[i++];
			tc.setAutorSelecionado(autor);
			
			if(isEmpty(tc))
				tc = new TrabalhoConclusao();
			
			if(!mapa.containsKey(nomeIes))
				mapa.put(nomeIes, new HashMap<String, ArrayList<TrabalhoConclusao>>());
			
			if(!mapa.get(nomeIes).containsKey(nomePrograma))
				mapa.get(nomeIes).put(nomePrograma, new ArrayList<TrabalhoConclusao>());
			
			boolean existeTrabalho = false;
			for(TrabalhoConclusao trabalho: mapa.get(nomeIes).get(nomePrograma)){
				if(trabalho.getId() == tc.getId()){
					existeTrabalho = true;
					break;
				}
			}
			
			if(!existeTrabalho)
				mapa.get(nomeIes).get(nomePrograma).add(tc);			
		}
		
		return mapa;
	}
	
	/**
	 * Retorna um HashMap com o {@link TrabalhoConclusao} geral pelo título do período
	 * 
	 * @param titulo
	 * @param idSubtipoProducao
	 * @param idLinhaPesquisa
	 * @param idProjetoPesquisa
	 * @param idPrograma
	 * @param idIes
	 * @param idAreaConcentracao
	 * @param dtInicio
	 * @param dtFim
	 * @param limite
	 * @return
	 */
	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<TrabalhoConclusao>>> findGeralTrabalhoConclusaoByTituloPeriodo(
			
			String titulo,
			Long idSubtipoProducao, 
			Long idLinhaPesquisa, 
			Long idProjetoPesquisa, 
			Long idPrograma,
			Long idIes,
			Long idAreaConcentracao,
			Date dtInicio, 
			Date dtFim,
			ControladorLimiteConsulta limite){
		
		
		String select = " select tc.ID_TRABALHO_CONCLUSAO, "+
						" p.NM_PRODUCAO, "+
						" subTp.NM_TP_SUBTP_PRODUCAO, "+ 
						" p.DT_PRODUCAO, "+ 
						" p.ID_PROGRAMA, "+  
						" p.ID_INSTITUICAO_ENSINO, "+
						" pessoa.NM_PESSOA ";

		String sql = " FROM ppg_online.trabalho_conclusao tc "+
					 "  JOIN ppg_online.producao p "+
					 "      ON p.ID_PRODUCAO_INTELECTUAL = tc.ID_TRABALHO_CONCLUSAO "+
					 "  JOIN ppg_online.autor autor "+
					 "     ON autor.ID_PRODUCAO_INTELECTUAL = p.ID_PRODUCAO_INTELECTUAL "+
					 "  JOIN  corporativo.relacionamento_pessoa rel "+
					 "     ON rel.ID_RELACIONAMENTO = autor.ID_REL_AUTOR "+
					 "  JOIN corporativo.papel_pessoa subPapel "+
					 "     ON subPapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL "+
					 "  JOIN ppg_online.TP_SUBTP_PRODUCAO subTp "+
					 "     ON subTp.ID_TP_SUBTP_PRODUCAO = p.ID_TP_SUBTP_PRODUCAO "+
					 "  JOIN corporativo.pessoa pessoa "+
					 "     ON subPapel.ID_PESSOA = pessoa.ID_PESSOA "+
					 "  LEFT JOIN ppg_online.area_concentracao_programa area "+
					 "     ON area.ID_AREA_CONCENTRACAO_PROGRAMA = p.ID_AREA_CONCENTRACAO_PROGRAMA "+
					 "  LEFT JOIN ppg_online.linha_pesquisa  linha "+
					 "    ON linha.ID_LINHA_PESQUISA = p.ID_LINHA_PESQUISA "+
					 "  JOIN corporativo.pessoa pessoaIes "+
					 "    ON p.ID_INSTITUICAO_ENSINO = pessoaIes.ID_PESSOA "+
					 "  JOIN ppg_gestao.PROGRAMA_PPG programa  "+
					 "   ON p.ID_PROGRAMA = programa.ID_PROGRAMA "+
					 "  WHERE p.DH_EXCLUSAO IS NULL ";	
		
		if(!isEmpty(titulo)){
			sql+=" AND " + SQLUtil.gerarLikeSemAcentos("p.NM_PRODUCAO", "'%' || :titulo || '%'") + " ";
		}
		
		if(!isEmpty(idSubtipoProducao)){
			sql+=" AND p.ID_TP_SUBTP_PRODUCAO = :idSubtipoProducao ";
		}
		
		if(!isEmpty(idLinhaPesquisa)){
			sql+=" AND  p.ID_LINHA_PESQUISA = :idLinhaPesquisa";
		}
		
		if(!isEmpty(idProjetoPesquisa)){
			sql+=" AND p.ID_PROJETO_PESQUISA = :idProjetoPesquisa ";
		}
		
		if(!isEmpty(idPrograma)){
			sql+=" AND p.ID_PROGRAMA = :idPrograma ";
		}
		
		if(!isEmpty(idIes)){
			sql+=" AND p.ID_INSTITUICAO_ENSINO = :idIes ";
		}
		
		if(!isEmpty(idAreaConcentracao)){
			sql+=" AND p.ID_AREA_CONCENTRACAO_PROGRAMA = :idAreaConcentracao ";
		}
		
		if(!isEmpty(dtInicio) && !isEmpty(dtFim)){
			sql+=" AND ( p.dt_producao BETWEEN :inicio AND :fim ) ";
		} else if(!isEmpty(dtInicio)){
			sql+=" AND :inicio <= p.dt_producao ";
		} else if(!isEmpty(dtFim)){
			sql+=" AND p.dt_producao <= :fim ";
		}
		
		sql+=" ORDER BY pessoaIes.NM_PESSOA, programa.NM_PROGRAMA ";
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		
		if(!isEmpty(titulo)){
			q.setParameter("titulo", titulo.toUpperCase());
		}
		if(!isEmpty(idSubtipoProducao)){
			q.setParameter("idSubtipoProducao", idSubtipoProducao);
		}
		if(!isEmpty(idLinhaPesquisa)){
			q.setParameter("idLinhaPesquisa", idLinhaPesquisa);
		}
		if(!isEmpty(idProjetoPesquisa)){
			q.setParameter("idProjetoPesquisa", idProjetoPesquisa);
		}		
		if(!isEmpty(idPrograma)){
			q.setParameter("idPrograma", idPrograma);
		}
		if(!isEmpty(idIes)){
			q.setParameter("idIes", idIes);
		}
		if(!isEmpty(idAreaConcentracao)){
			q.setParameter("idAreaConcentracao", idAreaConcentracao);
		}		
		if(!isEmpty(dtInicio) && !isEmpty(dtFim)){
			q.setParameter("inicio", dtInicio);
			q.setParameter("fim", dtFim);
		} else if(!isEmpty(dtInicio)){
			q.setParameter("inicio", dtInicio);
		} else if(!isEmpty(dtFim)){
			q.setParameter("fim", dtFim);
		} 
		
		if(limite != null){
		
			Query count = getEntityManager().createNativeQuery("SELECT Count(tc.ID_TRABALHO_CONCLUSAO)  " + sql);
			
			if(!isEmpty(titulo)){
				count.setParameter("titulo", titulo.toUpperCase());
			}
			if(!isEmpty(idSubtipoProducao)){
				count.setParameter("idSubtipoProducao", idSubtipoProducao);
			}
			if(!isEmpty(idLinhaPesquisa)){
				count.setParameter("idLinhaPesquisa", idLinhaPesquisa);
			}
			if(!isEmpty(idProjetoPesquisa)){
				count.setParameter("idProjetoPesquisa", idProjetoPesquisa);
			}
			if(!isEmpty(idPrograma)){
				count.setParameter("idPrograma", idPrograma);
			}
			if(!isEmpty(idIes)){
				count.setParameter("idIes", idIes);
			}
			if(!isEmpty(idAreaConcentracao)){
				count.setParameter("idAreaConcentracao", idAreaConcentracao);
			}
			if(!isEmpty(dtInicio) && !isEmpty(dtFim)){
				count.setParameter("inicio", dtInicio);
				count.setParameter("fim", dtFim);
			} else if(!isEmpty(dtInicio)){
				count.setParameter("inicio", dtInicio);
			} else if(!isEmpty(dtFim)){
				count.setParameter("fim", dtFim);				
			}
		
			Long quant = ((BigDecimal)count.getSingleResult()).longValue();
			limite.setQuantidadeTotalRegistro(Integer.parseInt(quant.toString()));
		}
		if(limite != null){
			q.setMaxResults(limite.getLimiteMaximoConsulta());
		}
		
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<TrabalhoConclusao>>>  mapa = new LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<TrabalhoConclusao>>>();
		
		for(int j = 0; j < lista.size(); j++){
			Object[] obj = (Object[]) lista.get(j);
			int i = 0;
			
			long 	idTrabalhoConclusao =  ((BigDecimal)obj[i++]).longValue();
			String 	nomeProducao = (String)obj[i++];			
			String 	nomeSubtTipoProducao = (String)obj[i++];
			Date 	dataproducao = (Date)obj[i++];
			long 	idPro =  ((BigDecimal)obj[i++]).longValue();
			long 	idInstituicaoEnsino =  ((BigDecimal)obj[i++]).longValue();
			String 	nomeAutor = (String)obj[i++];
			
			TrabalhoConclusao trabalho = new TrabalhoConclusao();
			trabalho.setProducao(new Producao());
			trabalho.setId(idTrabalhoConclusao);			
			trabalho.getProducao().setNome(nomeProducao);
			trabalho.getProducao().getSubtipo().setNome(nomeSubtTipoProducao);
			trabalho.getProducao().setDataProducao(dataproducao);
			trabalho.getProducao().setPrograma(new Programa());
			trabalho.getProducao().getPrograma().setId(idPro);
			trabalho.getProducao().setInstituicaoEnsino(new InstituicaoEnsino());
			trabalho.getProducao().getInstituicaoEnsino().setId(idInstituicaoEnsino);
			AutorProducao autor = new AutorProducao();
			autor.getRelacionamento().getSubPapel().getPessoa().setNmPessoa(nomeAutor);
			
			trabalho.setAutorSelecionado(autor);			
			
			Long idPessoaIes = trabalho.getProducao().getInstituicaoEnsino().getId();
			Long idProg = trabalho.getProducao().getPrograma().getId();
						
			
			if(!mapa.containsKey(idPessoaIes))
				mapa.put(idPessoaIes, new LinkedHashMap<Long, ArrayList<TrabalhoConclusao>>());
			
			if(!mapa.get(idPessoaIes).containsKey(idProg))
				mapa.get(idPessoaIes).put(idProg, new ArrayList<TrabalhoConclusao>());
			
			boolean existeProducao = false;
			for(TrabalhoConclusao trab : mapa.get(idPessoaIes).get(idProg)) {
				if(trab.getId() == trabalho.getId()){
					existeProducao = true;
					break;
				}
			}
			
			if(!existeProducao) {
				mapa.get(idPessoaIes).get(idProg).add(trabalho);
			} 
		}
		
		return mapa;
		
	}
	
	/**
	 * Recupera {@link TrabalhoConclusao} de acordo com o programa e instituição de ensino
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @return
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public List<TrabalhoConclusao> findProjetadoByProgramaIes(long idPrograma, long idIes, int ano, long idRelacionamentoOrientadorTrabalho) throws IOException, SQLException{
		String sql = " SELECT trabalho.id_trabalho_conclusao, producao.nm_producao, producao.dt_producao, " +
				" trabalho.tx_resumo, trabalho.tx_palavra_chave, trabalho.tx_abstract, trabalho.tx_keyword, trabalho.ds_justificativa, " +
				" trabalho.qt_volume, COALESCE(trabalho.qt_pagina,0),trabalho.IN_ORIEN_PRINCIPAL_PART_BANCA, ds_biblioteca_depositaria, " +
				
				//Área Concentração, Linha de Pesquisa, Projeto Pesquisa
				" COALESCE(projeto_pesquisa.id_projeto_pesquisa,0), COALESCE(projeto_pesquisa.nm_projeto,''), " +
				" COALESCE(area_concentracao.id_area_concentracao_programa,0), COALESCE(area_concentracao.NM_AREA_CONCENTRACAO_PROGRAMA,'')," +
				" COALESCE(linha_pesquisa.id_linha_pesquisa,0), COALESCE(linha_pesquisa.NM_LINHA_PESQUISA,''), " +

				" COALESCE(idioma.id_idioma,0), COALESCE(idioma.nm_idioma, ''), " +
				" trabalho.in_trabalho_mesma_area, tipoProducao.id_tp_producao, tipoProducao.nm_tp_producao, " +
				" subTipoProducao.id_tp_subtp_producao, subTipoProducao.nm_tp_subtp_producao, " +
				" COALESCE(atividadeAtuacao.id_atividade_atuacao,0), COALESCE(atividadeAtuacao.tp_vinculo,0), " +
				" COALESCE(entidadeAtuacao.id_tipo_entidade,0), COALESCE(entidadeAtuacao.nm_tipo_entidade,''), " +
				" COALESCE(expectativaAtuacao.id_tp_expectativa_atuacao,0), COALESCE(expectativaAtuacao.nm_expectativa_atuacao,''), " +
				" expectativaAtuacao.dh_fim, " +
				
				//Autor
				" autor.id_autor, autor.id_rel_autor, autor.nr_ordem, " +
				" pessoa_autor.id_pessoa, pessoa_autor.nm_pessoa, " +
				
				//Orientador
				" COALESCE(orientador.id_trabalho_conc_orientador,0), COALESCE(orientacao.id_rel_orientador,0), " +
				" COALESCE(orientador.in_principal,0), " +
				" pessoa_orientador.id_pessoa AS id_pessoa_orientador, pessoa_orientador.nm_pessoa AS nome_orientador, " +
				
				//Banca examinadora
				" banca.id_banca_examinadora, banca.id_rel_membro, " +
				" pessoa_banca.id_pessoa AS id_pessoa_banca, pessoa_banca.nm_pessoa AS nome_pessoa_banca, " +
				" rel_pessoa_banca.id_tipo_relacionamento AS id_tipo_rel_banca, tpRelacionamentoBanca.ds_tipo_relacionamento, " +
				
				" COALESCE(financiador.id_trab_conclusao_ag_fomento,0), COALESCE(financiador.id_programa_financiador,0), " +
				" COALESCE(financiador.qt_mes,0) " +
				
				" FROM ppg_online.trabalho_conclusao trabalho " +
				" JOIN ppg_online.producao producao " +
				" 	ON producao.id_producao_intelectual = trabalho.id_trabalho_conclusao " +
				
				//IES Principal
				" INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = TRABALHO.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +
				
				//Autor
				" JOIN ppg_online.autor autor " +
				"	ON (autor.id_producao_intelectual = producao.ID_PRODUCAO_INTELECTUAL AND autor.nr_ordem = :autorPrincipal) " +
				" JOIN corporativo.relacionamento_pessoa rel_pessoa " +
				"	ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR " +
				" JOIN corporativo.papel_pessoa papel_pessoa " +
				"	ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel " +
				" JOIN corporativo.pessoa pessoa_autor " +
				"	ON pessoa_autor.id_pessoa = papel_pessoa.id_pessoa " +
				
				//Orientador
				" JOIN ppg_online.trabalho_conclusao_orientacao orientador " +
				"	ON trabalho.id_trabalho_conclusao = orientador.id_trabalho_conclusao " +
				" JOIN ppg_online.orientacao orientacao " +
				"	ON orientador.id_orientacao = orientacao.id_orientacao " +
				" JOIN corporativo.relacionamento_pessoa rel_pessoa_orientador " +
				"	ON rel_pessoa_orientador.id_relacionamento = orientacao.id_rel_orientador " +
				" JOIN corporativo.papel_pessoa papel_pessoa_orientador " +
				"	ON papel_pessoa_orientador.id_papel_pessoa = rel_pessoa_orientador.id_sub_papel " +
				" JOIN corporativo.pessoa pessoa_orientador " +
				"	ON pessoa_orientador.id_pessoa = papel_pessoa_orientador.id_pessoa " +
				
				//Área Concentração, Linha de Pesquisa, Projeto Pesquisa
				" LEFT JOIN ppg_online.area_concentracao_programa area_concentracao " +
				"	ON area_concentracao.id_area_concentracao_programa = producao.id_area_concentracao_programa " +
				" LEFT JOIN ppg_online.linha_pesquisa linha_pesquisa " +
				"	ON linha_pesquisa.id_linha_pesquisa = producao.id_linha_pesquisa " +
				" LEFT JOIN ppg_online.projeto_pesquisa projeto_pesquisa " +
				"	ON projeto_pesquisa.id_projeto_pesquisa = producao.id_projeto_pesquisa " +
				
				" LEFT JOIN ppg_online.atividade_atuacao atividadeAtuacao " +
				"	ON trabalho.id_trabalho_conclusao = atividadeAtuacao.id_trabalho_conclusao " +
				" LEFT JOIN ppg_online.tipo_entidade_atuacao entidadeAtuacao " +
				"	ON atividadeAtuacao.id_tipo_entidade = entidadeAtuacao.id_tipo_entidade " +
				" LEFT JOIN ppg_online.tp_expectativa_atuacao expectativaAtuacao " +
				"	ON atividadeAtuacao.id_tp_expectativa_atuacao = expectativaAtuacao.id_tp_expectativa_atuacao " +
				
				//Banca Examinadora
				" LEFT JOIN ppg_online.banca_examinadora banca " +
				"	ON trabalho.id_trabalho_conclusao = banca.id_trabalho_conclusao " +
				" LEFT JOIN corporativo.relacionamento_pessoa rel_pessoa_banca " +
				"	ON rel_pessoa_banca.id_relacionamento = banca.id_rel_membro " +
				" LEFT JOIN CORPORATIVO.tipo_relacionamento_pessoa tpRelacionamentoBanca " +
				"	ON tpRelacionamentoBanca.id_tipo_relacionamento = rel_pessoa_banca.id_tipo_relacionamento " +
				" LEFT JOIN corporativo.papel_pessoa papel_pessoa_banca " +
				"	ON papel_pessoa_banca.id_papel_pessoa = rel_pessoa_banca.id_sub_papel " +
				" LEFT JOIN corporativo.pessoa pessoa_banca " +
				"	ON pessoa_banca.id_pessoa = papel_pessoa_banca.id_pessoa " +
				
				" JOIN ppg_online.tp_producao tipoProducao " +
				"	ON producao.id_tp_producao = tipoProducao.id_tp_producao " +
				" JOIN ppg_online.tp_subtp_producao subTipoProducao " +
				"	ON producao.id_tp_subtp_producao = subTipoProducao.id_tp_subtp_producao " +
				" LEFT JOIN corporativo.idioma idioma " +
				"	ON trabalho.id_idioma = idioma.id_idioma " +
				" LEFT JOIN ppg_online.trabalho_conclusao_ag_fomento financiador " +
				"	ON trabalho.id_trabalho_conclusao = financiador.id_trabalho_conclusao " +
				" WHERE orientacao.dh_exclusao is null " +
				" AND producao.dh_exclusao IS NULL " +
				" AND producao.id_programa = :idPrograma " +
				" AND EXTRACT( YEAR FROM producao.dt_producao ) = :ano ";
		
		if(idIes > 0)
			sql += " AND (PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes " +
		    	   "      OR PRODUCAO.ID_INSTITUICAO_ENSINO = :idIes) ";
		
		if(idRelacionamentoOrientadorTrabalho > 0)
			sql += " AND rel_pessoa_orientador.id_relacionamento = :idRelacionamentoOrientadorTrabalho ";
		
		sql += " ORDER BY producao.nm_producao, pessoa_banca.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		q.setParameter("autorPrincipal", 1);
		
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		
		if(idRelacionamentoOrientadorTrabalho > 0)
			q.setParameter("idRelacionamentoOrientadorTrabalho", idRelacionamentoOrientadorTrabalho);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<TrabalhoConclusao> trabalhos = new ArrayList<TrabalhoConclusao>();
		
		for(int i = 0; i < lista.size(); i++){
			TrabalhoConclusao trabalho = new TrabalhoConclusao();
			trabalho.setProducao(new Producao());
			trabalho.getProducao().setTipo(new TipoProducao());
			trabalho.getProducao().setSubtipo(new SubtipoProducao());
			trabalho.getProducao().setProjeto(new ProjetoPesquisa());
			trabalho.getProducao().setLinhaPesquisa(new LinhaPesquisa());
			trabalho.getProducao().setAreaConcentracao(new AreaConcentracaoPrograma());
			trabalho.setIdioma(new Idioma());
			trabalho.setAutorSelecionado(new AutorProducao());
			trabalho.setOrientador(new TrabalhoConclusaoOrientador());
			trabalho.getOrientador().setOrientacao(new Orientacao());
			trabalho.getOrientador().getOrientacao().setRelacionamentoOrientador(new RelacionamentoPessoa());
			trabalho.getOrientador().getOrientacao().getRelacionamentoOrientador().setSubPapel(new PapelPessoa());
			trabalho.getOrientador().getOrientacao().getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica());
			trabalho.setAtividadeAtuacao(new AtividadeAtuacao());
			trabalho.getAtividadeAtuacao().setTipoEntidadeAtuacao(new TipoEntidadeAtuacao());
			trabalho.getAtividadeAtuacao().setTipoExpectativaAtuacao(new TipoExpectativaAtuacao());
			trabalho.setMembrosBancaExaminadora(new ArrayList<BancaExaminadora>());
			trabalho.setFinanciadores(new ArrayList<TrabalhoConclusaoFinanciador>());
			
			BancaExaminadora banca = new BancaExaminadora();
			banca.setRelacionamentoPessoa(new RelacionamentoPessoa());
			banca.getRelacionamentoPessoa().setTipoRelacionamento(new TipoRelacionamentoPessoa());
			banca.getRelacionamentoPessoa().setSubPapel(new PapelPessoa());
			banca.getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica());
			
			TrabalhoConclusaoFinanciador financiador = new TrabalhoConclusaoFinanciador();
			financiador.setProgramaFinanciador(new ProgramaFinanciador());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			trabalho.setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getProducao().setNome((String)obj[j++]);
			trabalho.getProducao().setId(trabalho.getId());
			trabalho.getProducao().setDataProducao((Date)obj[j++]);
			trabalho.setTxResumo(parseString(obj[j++]));
			trabalho.setTxPalavraChave((String)obj[j++]);
			trabalho.setTxAbstract(parseString(obj[j++]));
			
			trabalho.setTxKeyword((String)obj[j++]);
			trabalho.setDsJustificativa((String)obj[j++]);
			trabalho.setQtVolume((String)obj[j++]);
			trabalho.setQtPagina(((BigDecimal)obj[j++]).longValue());
			
			Long orientPartBanca = ((BigDecimal) obj[j++]).longValue();
			
			trabalho.setOrienPrincipalPartBanca( orientPartBanca == 1 ? true : false );
			
			trabalho.setDsBibliotecaDepositaria((String)obj[j++]);
			trabalho.getProducao().getProjeto().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getProducao().getProjeto().setNome((String)obj[j++]);
			trabalho.getProducao().getAreaConcentracao().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getProducao().getAreaConcentracao().setNome((String)obj[j++]);
			trabalho.getProducao().getLinhaPesquisa().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getProducao().getLinhaPesquisa().setNome((String)obj[j++]);
			trabalho.getIdioma().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getIdioma().setNmIdioma((String)obj[j++]);
			trabalho.setMesmaArea(((BigDecimal)obj[j++]).longValue() > 0 ? true : false);
			trabalho.getProducao().getTipo().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getProducao().getTipo().setNome((String)obj[j++]);
			trabalho.getProducao().getSubtipo().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getProducao().getSubtipo().setNome((String)obj[j++]);
			trabalho.getAtividadeAtuacao().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getAtividadeAtuacao().setTpVinculo(((BigDecimal)obj[j++]).longValue());
			trabalho.getAtividadeAtuacao().getTipoEntidadeAtuacao().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getAtividadeAtuacao().getTipoEntidadeAtuacao().setNmTipoEntidade((String)obj[j++]);
			trabalho.getAtividadeAtuacao().getTipoExpectativaAtuacao().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getAtividadeAtuacao().getTipoExpectativaAtuacao().setNmExpectativaAtuacao((String)obj[j++]);
			
			Object dataFimExpectativa = obj[j++];
			trabalho.getAtividadeAtuacao().getTipoExpectativaAtuacao().setDhFim(dataFimExpectativa != null ? (Date)dataFimExpectativa : null);
			
			trabalho.getAutorSelecionado().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getAutorSelecionado().getRelacionamento().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getAutorSelecionado().setNumeroOrdem(((BigDecimal)obj[j++]).longValue());
			trabalho.getAutorSelecionado().getPessoa().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getAutorSelecionado().getPessoa().setNmPessoa((String)obj[j++]);
			
			trabalho.getOrientador().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getOrientador().getOrientacao().getRelacionamentoOrientador().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getOrientador().setInPrincipal(((BigDecimal)obj[j++]).longValue() > 0 ? true : false);
			trabalho.getOrientador().getOrientacao().getRelacionamentoOrientador().getSubPapel().getPessoa().setId(((BigDecimal)obj[j++]).longValue());
			trabalho.getOrientador().getOrientacao().getRelacionamentoOrientador().getSubPapel().getPessoa().setNmPessoa((String)obj[j++]);
			
			Object idMembroBanca = obj[j++];
			if(idMembroBanca != null){
				banca.setId(((BigDecimal)idMembroBanca).longValue());
				banca.getRelacionamentoPessoa().setId(((BigDecimal)obj[j++]).longValue());
				banca.getPessoa().setId(((BigDecimal)obj[j++]).longValue());
				banca.getPessoa().setNmPessoa((String)obj[j++]);
				
				// Se o tipo de relacionamento estiver mapeado na entidade, a descrição será pelo mapa descrito na entidade, se não, usa a descrição recuperada do banco
				Long idTpRelMembro = ((BigDecimal)obj[j++]).longValue();
				String dsTpRelBanco = parseString(obj[j++]);
				banca.getRelacionamentoPessoa().getTipoRelacionamento().setId(idTpRelMembro);
				if (TipoRelacionamentoPessoa.getTipoDescricao(idTpRelMembro) != null)
					banca.getRelacionamentoPessoa().getTipoRelacionamento().setDsTipoRelacionamento(TipoRelacionamentoPessoa.getTipoDescricao(idTpRelMembro));
				else
					banca.getRelacionamentoPessoa().getTipoRelacionamento().setDsTipoRelacionamento(dsTpRelBanco);
			}else
				j+=5;
			
			financiador.setId(((BigDecimal)obj[j++]).longValue());
			financiador.getProgramaFinanciador().setId(((BigDecimal)obj[j++]).longValue());
			
			if(!trabalhos.contains(trabalho))
				trabalhos.add(trabalho);
			
			trabalho = trabalhos.get(trabalhos.indexOf(trabalho));
			
			if(!ValidatorUtil.isEmpty(banca) && !ValidatorUtil.isEmpty(banca.getRelacionamentoPessoa()) && !trabalho.getMembrosBancaExaminadora().contains(banca))
				trabalho.getMembrosBancaExaminadora().add(banca);
			
			if(!ValidatorUtil.isEmpty(financiador) && !trabalho.getFinanciadores().contains(financiador))
				trabalho.getFinanciadores().add(financiador);
		}
		
		return trabalhos;
	}
	
	/**
	 * Recupera {@link TrabalhoConclusao} de acordo com o programa e instituição de ensino
	 * 
	 * @param idPrograma
	 * @param ano
	 * @return
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public long findTotalProjetadoByProgramaIes(long idPrograma, int ano) throws IOException, SQLException{
		String sql = " SELECT COUNT (distinct trabalho.id_trabalho_conclusao)" +
				" FROM ppg_online.trabalho_conclusao trabalho " +
				" JOIN ppg_online.producao producao " +
				" 	ON producao.id_producao_intelectual = trabalho.id_trabalho_conclusao " +
				" WHERE producao.dh_exclusao IS NULL " +
				" AND producao.id_programa = :idPrograma " +
				" AND EXTRACT( YEAR FROM producao.dt_producao ) = :ano ";
				
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
				
		return ((BigDecimal) q.getSingleResult()).longValue();
	}
	
	/**
	 * Recupera o autor do {@link TrabalhoConclusao}
	 * 
	 * @param idTrabalho
	 * @return
	 * @throws DAOException 
	 */
	public AutorProducao findAutor(long idTrabalho) throws DAOException{
		try {
			String hql = "SELECT autor " +
					"FROM AutorProducao autor " +
					"WHERE autor.producao.id = :idTrabalho";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idTrabalho", idTrabalho);
			
			AutorProducao autores = (AutorProducao) q.getSingleResult();
			
			return autores;
		} catch (NoResultException e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Retorna os {@link TrabalhoConclusao} a partir da Linha e Projeto de Pesquisa informada
	 * 
	 * @param idLinhaPesquisa
	 * @param idProjetoPesquisa
	 * @return
	 */
	public List<TrabalhoConclusao> findByLinhaEProjetoPesquisa(long idLinhaPesquisa, long idProjetoPesquisa){
		
		String sql = 	" SELECT DISTINCT producao.ID_PRODUCAO_INTELECTUAL, " +
						" producao.nm_producao, producao.dt_producao, " +
						" tipo_producao.ID_TP_PRODUCAO, tipo_producao.NM_TP_PRODUCAO, " +
						" sub_tipo_producao.ID_TP_SUBTP_PRODUCAO, sub_tipo_producao.NM_TP_SUBTP_PRODUCAO, " +
						
						" programa.id_programa, programa.NM_PROGRAMA, " +
						" ies.id_instituicao_ensino, ies.sg_instituicao_ensino, " +
						" pessoa_ies.nm_pessoa AS nome_pessoa_ies, " +
						
						" autor.id_autor, " +
						" pessoa_autor.id_pessoa, pessoa_autor.nm_pessoa, " +
						" autorIes.nm_pessoa AS nomeIesAutor " +
						
						" FROM ppg_online.trabalho_conclusao trabalho_conclusao " +
						" JOIN ppg_online.producao producao ON trabalho_conclusao.id_trabalho_conclusao = producao.ID_PRODUCAO_INTELECTUAL " +
						" JOIN ppg_online.tp_producao tipo_producao ON tipo_producao.ID_TP_PRODUCAO = producao.id_tp_producao " +
						" JOIN ppg_online.TP_SUBTP_PRODUCAO sub_tipo_producao ON sub_tipo_producao.ID_TP_SUBTP_PRODUCAO = producao.id_tp_subtp_producao " +
						
						//Programa e Ies
						" JOIN ppg_gestao.PROGRAMA_PPG programa ON programa.id_programa = producao.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = producao.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " + 
						
						//Autor
						" JOIN ppg_online.autor autor ON autor.id_producao_intelectual = producao.ID_PRODUCAO_INTELECTUAL " +
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR " +
						" JOIN corporativo.papel_pessoa papel_pessoa ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" JOIN corporativo.pessoa pessoa_autor ON pessoa_autor.id_pessoa = papel_pessoa.id_pessoa " +
						" JOIN corporativo.papel_pessoa super_papel_pessoa ON rel_pessoa.id_super_papel = super_papel_pessoa.id_papel_pessoa " +
						" JOIN corporativo.pessoa autorIes ON autorIes.id_pessoa = super_papel_pessoa.id_pessoa " +  
						
						" WHERE producao.dh_exclusao IS NULL " +
						" AND producao.id_tp_producao = :trabalhoConclusao " +
						//Autor principal
						" AND autor.nr_ordem = ( " +
						" 	SELECT MIN(menor_autor.nr_ordem) as menor_nr_ordem " +
						"	FROM ppg_online.autor menor_autor " +
						"	WHERE menor_autor.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
						" ) ";
				
		if(idLinhaPesquisa > 0)
			sql += " AND producao.id_linha_pesquisa = :idLinhaPesquisa ";
		if(idProjetoPesquisa > 0)
			sql += " AND producao.id_projeto_pesquisa = :idProjetoPesquisa ";
				
		sql += " ORDER BY producao.nm_producao " ;
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("trabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
		
		if(idLinhaPesquisa > 0)
			q.setParameter("idLinhaPesquisa", idLinhaPesquisa);
		if(idProjetoPesquisa > 0)
			q.setParameter("idProjetoPesquisa", idProjetoPesquisa);
		
		List<TrabalhoConclusao> trabalhos = new ArrayList<TrabalhoConclusao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for(Object[] obj: result){
			int i = 0;
			
			TrabalhoConclusao trabalho = new TrabalhoConclusao();
			Producao p = new Producao();
			p.setPrograma(new Programa());
			p.setInstituicaoEnsino(new InstituicaoEnsino());
			
			p.setId(((BigDecimal)obj[i++]).longValue());
			trabalho.setId(p.getId());
			p.setNome((String)obj[i++]);
			p.setDataProducao((Date)obj[i++]);
			p.getTipo().setId(((BigDecimal)obj[i++]).longValue());
			p.getTipo().setNome((String)obj[i++]);
			p.getSubtipo().setId(((BigDecimal)obj[i++]).longValue());
			p.getSubtipo().setNome((String)obj[i++]);
			
			p.getPrograma().setId(((BigDecimal)obj[i++]).longValue());
			p.getPrograma().setNome((String)obj[i++]);
			p.getInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());
			p.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
			p.getInstituicaoEnsino().setNmPessoa((String)obj[i++]);
			trabalho.setProducao(p);
			
			AutorProducao a = new AutorProducao();
			a.setId(((BigDecimal)obj[i++]).longValue());
			a.getPessoa().setId(((BigDecimal)obj[i++]).longValue());
			a.getPessoa().setNmPessoa((String)obj[i++]);
			a.getIes().setNome((String)obj[i++]);
			p.setAutorPrincipal(a);
			trabalho.setAutorSelecionado(a);
			
			trabalhos.add(trabalho);
		}
		
		return trabalhos;
	}
	
	/**
	 * Verifica se a pessoa possui {@link TrabalhoConclusao}
	 * 
	 * @param idPessoa
	 * @return
	 * @throws DAOException
	 */
	public boolean possuiTrabalho(long idDiscente) throws DAOException {
		try {
			String hql = 	" SELECT COUNT(DISTINCT producao.id) " +
							" FROM TrabalhoConclusaoOrientador tco " +
							" JOIN tco.trabalhoConclusao trabalhoConclusao " +
							" JOIN trabalhoConclusao.producao producao " +
							" JOIN producao.subtipo subtipo " +
							" JOIN tco.orientacao orientacao " +
							" WHERE orientacao.discente.id = :idDiscente " +
							" AND producao.dataExclusao IS NULL ";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idDiscente", idDiscente);
			
			Long result = (Long)q.getSingleResult();
			
			return result > 0;
		} catch (NoResultException e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Retorna os {@link TrabalhoConclusao} em que a pessoa informada possui participação como 
	 * membro da banca
	 * 
	 * @param idPessoa
	 * @param idPrograma
	 * @return
	 * @throws DAOException 
	 */
	public List<TrabalhoConclusao> findByMembroBancaPeriodo(long idRelacionamento, long idPrograma, Date dataInicial, Date dataFinal) throws DAOException {
		try{
			String hql = 	" SELECT prod.nome, subtipo.nome, prod.dataProducao, " +
							" ies.sgInstituicaoEnsino, pessoa.nmPessoa, trabConcl.id " +
							
							" FROM BancaExaminadora banca " +
							" JOIN banca.relacionamentoPessoa relPessoaBanca " +
							
							" JOIN banca.trabalhoConclusao trabConcl " + 
							" JOIN trabConcl.producao prod " +
							" JOIN prod.subtipo subtipo " +
							
							" JOIN prod.instituicaoEnsino ies " +
							
							" JOIN prod.autores autor " +
							" JOIN autor.relacionamento relacionamento " +
							" JOIN relacionamento.subPapel subPapel " +
							" JOIN subPapel.pessoa pessoa " +
							
							" JOIN prod.programa prog " +
							
							" WHERE relPessoaBanca.id = :idRelacionamento " +
							" AND prod.dataExclusao IS NULL " + 
							" AND prog.id = :idPrograma ";

			if(dataInicial != null && dataFinal != null)
				hql +=	" AND prod.dataProducao BETWEEN :dataInicial AND :dataFinal ";
				
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idRelacionamento", idRelacionamento);
			q.setParameter("idPrograma", idPrograma);
			
			if(dataInicial != null && dataFinal != null) {
				q.setParameter("dataInicial", dataInicial);
				q.setParameter("dataFinal", dataFinal);
			}
			
			List<TrabalhoConclusao> trabalhos = new ArrayList<TrabalhoConclusao>();
			
			@SuppressWarnings("unchecked")			
			List<Object[]> result = q.getResultList();
			for(Object[] obj: result){
				int i = 0;
				TrabalhoConclusao trabalho = new TrabalhoConclusao();
				trabalho.setProducao(new Producao());
				trabalho.getProducao().setInstituicaoEnsino(new InstituicaoEnsino());
				
				trabalho.getProducao().setNome((String)obj[i++]);
				trabalho.getProducao().getSubtipo().setNome((String)obj[i++]);
				trabalho.getProducao().setDataProducao((Date)obj[i++]);
				trabalho.getProducao().getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
				
				AutorProducao autor = new AutorProducao();
				autor.getPessoa().setNmPessoa((String)obj[i++]);
				trabalho.setAutorSelecionado(autor);
				trabalho.setId((long) obj[i++]);
				
				trabalhos.add(trabalho);
			}
		
			return trabalhos;
			
		} catch (NoResultException e) {
			throw new DAOException(e);
		}
	}
	
	
	private String selectByMembroBanca() {
		String hql = 	" SELECT prod.nome, subtipo.nome, prod.dataProducao, " +
				" ies.sgInstituicaoEnsino, pessoa.nmPessoa, trabConcl.id " +

				" FROM BancaExaminadora banca " +
				" JOIN banca.relacionamentoPessoa relPessoaBanca " +

				" JOIN banca.trabalhoConclusao trabConcl " +
				" JOIN trabConcl.producao prod " +
				" JOIN prod.subtipo subtipo " +

				" JOIN prod.instituicaoEnsino ies " +

				" JOIN prod.autores autor " +
				" JOIN autor.relacionamento relacionamento " +
				" JOIN relacionamento.subPapel subPapel " +
				" JOIN subPapel.pessoa pessoa " +

				" JOIN prod.programa prog " +

				" WHERE relPessoaBanca.id = :idRelacionamento " +
				" AND prod.dataExclusao IS NULL " +
				" AND prog.id = :idPrograma ";

		return hql;
	}
	
	/**
	 * Retorna os {@link TrabalhoConclusao} em que a pessoa informada possui participação como
	 * membro da banca
	 *
	 * @param idPessoa
	 * @param idPrograma
	 * @param dataInicial
	 * @param dataFinal
	 * @return
	 * @throws DAOException
	 */
	public List<TrabalhoConclusao> findByMembroBanca(long idRelacionamento, long idPrograma, int ano) throws DAOException {
		try{
			String hql = selectByMembroBanca();

			if(ano > 0)
				hql +=	" AND EXTRACT(YEAR FROM prod.dataProducao) = :ano  ";
				
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idRelacionamento", idRelacionamento);
			q.setParameter("idPrograma", idPrograma);
			
			if(ano > 0)
				q.setParameter("ano", ano);
			
			@SuppressWarnings("unchecked")
			List<Object[]> result = q.getResultList();

			return preparaListaByResultado(result);

		} catch (NoResultException e) {
			throw new DAOException(e);
		}
	}


	/**
	 * Retorna os {@link TrabalhoConclusao} em que a pessoa informada possui participação como
	 * membro da banca
	 *
	 * @param idRelacionamento
	 * @param idPrograma
	 * @param dataInicial
	 * @param dataFinal
	 * @return
	 * @throws DAOException
	 */
	public List<TrabalhoConclusao> findByMembroBanca(long idRelacionamento, long idPrograma, Date dataInicial, Date dataFinal) throws DAOException {
		try{
			String hql = selectByMembroBanca();

			if(dataInicial != null && dataFinal != null) {
				int anoInicial = CalendarUtil.getAno(dataInicial);
				int anoFinal = CalendarUtil.getAno(dataFinal);

				if(anoInicial==anoFinal)
					hql += " AND EXTRACT(YEAR FROM prod.dataProducao) = :anoInicial ";
				else
					hql += " AND EXTRACT(YEAR FROM prod.dataProducao) BETWEEN :anoInicial AND :anoFinal ";
			}

			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idRelacionamento", idRelacionamento);
			q.setParameter("idPrograma", idPrograma);

			if(dataInicial != null && dataFinal != null) {
				int anoInicial = CalendarUtil.getAno(dataInicial);
				int anoFinal = CalendarUtil.getAno(dataFinal);

				q.setParameter("anoInicial", anoInicial);
				if(anoInicial != anoFinal)
					q.setParameter("anoFinal", anoFinal);
			}
			
			@SuppressWarnings("unchecked")			
			List<Object[]> result = q.getResultList();

			return preparaListaByResultado(result);

		} catch (NoResultException e) {
			throw new DAOException(e);
		}
	}

	private List<TrabalhoConclusao> preparaListaByResultado(List<Object[]> result) {
		List<TrabalhoConclusao> trabalhos = new ArrayList<TrabalhoConclusao>();
			for(Object[] obj: result){
				int i = 0;
				TrabalhoConclusao trabalho = new TrabalhoConclusao();
				trabalho.setProducao(new Producao());
				trabalho.getProducao().setInstituicaoEnsino(new InstituicaoEnsino());
				
				trabalho.getProducao().setNome((String)obj[i++]);
				trabalho.getProducao().getSubtipo().setNome((String)obj[i++]);
				trabalho.getProducao().setDataProducao((Date)obj[i++]);
				trabalho.getProducao().getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
				
				AutorProducao autor = new AutorProducao();
				autor.getPessoa().setNmPessoa((String)obj[i++]);
				trabalho.setAutorSelecionado(autor);
				trabalho.setId((long) obj[i++]);
				
				trabalhos.add(trabalho);
			}
		
			return trabalhos;
	}
	
	/**
	 * Retorna os {@link TrabalhoConclusao} em que a pessoa informada Ã© um {@link Autor}
	 * 
	 * @param idRelacionamento
	 * @param idPrograma
	 * @param ano
	 * @return
	 * @throws DAOException 
	 */
	public List<TrabalhoConclusao> findByDiscente(long idPessoa, long idRelacionamento, long idPrograma, int ano, Date dataInicial, Date dataFinal ) throws DAOException {
		try{
			String hql = 	" SELECT distinct prod.nome, subtipo.nome, prod.dataProducao, " +
							" ies.sgInstituicaoEnsino, pessoa.nmPessoa, trabConcl.id " +
							
							" FROM TrabalhoConclusao trabConcl " + 
							" JOIN trabConcl.producao prod " +
							" JOIN prod.subtipo subtipo " +
							
							" JOIN prod.instituicaoEnsino ies " +
							
							" JOIN prod.autores autor " +
							" JOIN autor.relacionamento relacionamento " +
							" JOIN relacionamento.subPapel subPapel " +
							" JOIN subPapel.pessoa pessoa " +
							
							" JOIN prod.programa prog " +
							
							" WHERE 1=1 " +
							" AND prod.dataExclusao IS NULL " + 
							" AND prog.id = :idPrograma ";
			if(ano > 0)
				hql +=	" AND EXTRACT(YEAR FROM prod.dataProducao) = :ano  ";
				
			if(dataInicial != null && dataFinal != null) {
				int anoInicial = CalendarUtil.getAno(dataInicial);
				int anoFinal = CalendarUtil.getAno(dataFinal);

				if(anoInicial==anoFinal)
					hql += " AND  EXTRACT(YEAR FROM prod.dataProducao) = :anoInicial ";
				else
					hql += " AND  EXTRACT(YEAR FROM prod.dataProducao) BETWEEN :anoInicial AND :anoFinal ";

			}

			if(idPessoa > 0)
				hql += "AND pessoa.id = :idPessoa ";
			
			if(idRelacionamento>0)
				hql += " AND relacionamento.id = :idRelacionamento ";
			
			Query q = getEntityManager().createQuery(hql);
			
			if(idPessoa > 0)
				q.setParameter("idPessoa", idPessoa);
				
			if(idRelacionamento>0)
				q.setParameter("idRelacionamento", idRelacionamento);
			
			q.setParameter("idPrograma", idPrograma);
			
			if(ano > 0)
				q.setParameter("ano", ano);
			
			if(dataInicial != null && dataFinal != null) {
				int anoInicial = CalendarUtil.getAno(dataInicial);
				int anoFinal = CalendarUtil.getAno(dataFinal);

				q.setParameter("anoInicial", anoInicial);
				if(anoInicial != anoFinal)
					q.setParameter("anoFinal", anoFinal);
			}

			List<TrabalhoConclusao> trabalhos = new ArrayList<TrabalhoConclusao>();
			
			@SuppressWarnings("unchecked")			
			List<Object[]> result = q.getResultList();
			for(Object[] obj: result){
				int i = 0;
				TrabalhoConclusao trabalho = new TrabalhoConclusao();
				trabalho.setProducao(new Producao());
				trabalho.getProducao().setInstituicaoEnsino(new InstituicaoEnsino());
				
				trabalho.getProducao().setNome((String)obj[i++]);
				trabalho.getProducao().getSubtipo().setNome((String)obj[i++]);
				trabalho.getProducao().setDataProducao((Date)obj[i++]);
				trabalho.getProducao().getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
				
				AutorProducao autor = new AutorProducao();
				autor.getPessoa().setNmPessoa((String)obj[i++]);
				trabalho.setAutorSelecionado(autor);
				trabalho.setId((long) obj[i++]);
				
				trabalhos.add(trabalho);
			}
		
			return trabalhos;
			
		} catch (NoResultException e) {
			throw new DAOException(e);
		}
	}

	/**
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param anoReferencia
	 * @return
	 */
	public HashMap<Long, Long> findTotalTrabalhosConclusao(long idPrograma, long idIes, int anoReferencia) {
		
		String sql = 	
				"SELECT DISCENTE.ID_GRAU_ACADEMICO, COUNT(DISTINCT PROD.ID_PRODUCAO_INTELECTUAL) " + 
				"  FROM PPG_ONLINE.TRABALHO_CONCLUSAO TC  " + 
				"       INNER JOIN PPG_ONLINE.PRODUCAO PROD ON TC.ID_TRABALHO_CONCLUSAO = PROD.ID_PRODUCAO_INTELECTUAL " + 
				"       INNER JOIN PPG_ONLINE.EGRESSO EG ON EG.ID_TRABALHO_CONCLUSAO = TC.ID_TRABALHO_CONCLUSAO " + 
				"       INNER JOIN PPG_ONLINE.DISCENTE DISCENTE ON DISCENTE.ID_DISCENTE = EG.ID_DISCENTE " + 
				"       INNER JOIN PPG_ONLINE.DISCENTE_IES DIS_IES ON DIS_IES.ID_DISCENTE = DISCENTE.ID_DISCENTE " + 
				" WHERE PROD.DH_EXCLUSAO IS NULL " + 
				"   AND PROD.ID_PROGRAMA = :idPrograma " + 
				"   AND EXTRACT(YEAR FROM prod.dt_producao) = :anoReferencia " +  
				DiscenteDao.FILTRO_SITUACAO_ANO_IES;
		
		if(idIes > 0)
			sql += " AND dis_ies.id_instituicao_ensino = :idIes ";
		
		sql +=" GROUP BY discente.id_grau_academico ";
				
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("anoReferencia", anoReferencia);
		q.setParameter("ano", anoReferencia);
		
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		
		HashMap<Long, Long> map = new HashMap<Long, Long>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			map.put(parseLong(obj[0]), parseLong(obj[1]));
		}
		
		return map;
	}
	
	/**
	 * Recupera os {@link TrabalhoConclusao} de forma otimizada
	 * 
	 * @param titulo
	 * @param idSubtipoProducao
	 * @param idLinhaPesquisa
	 * @param idProjetoPesquisa
	 * @param idPrograma
	 * @param idIes
	 * @param idAreaConcentracao
	 * @param idRelOrientador
	 * @param dtInicio
	 * @param dtFim
	 * @param paginacao
	 * @param nmAutor
	 * @return
	 */
	public List<TrabalhoConclusao> findTrabalhoConclusaoOtimizado(	String titulo,
																	long idSubtipoProducao, 
																	long idLinhaPesquisa, 
																	long idProjetoPesquisa, 
																	long idPrograma,
																	long idIes,
																	long idAreaConcentracao,
																	long idRelOrientador,
																	Date dtInicio, 
																	Date dtFim,
																	boolean apenasInconsistentes,
																	PaginacaoListagem paginacao,
																	String nmAutor){
		String hql =	"";
		
		if(idRelOrientador > 0)
			hql += " FROM TrabalhoConclusaoOrientador tco " +
					" JOIN tco.orientacao orientacao " +
					" JOIN orientacao.relacionamentoOrientador relacionamentoOrientador " +
					" JOIN tco.trabalhoConclusao tc ";
		else
			hql += " FROM TrabalhoConclusao tc " ;
		
		hql +=	" JOIN tc.producao p " +
				" JOIN p.instituicaoEnsino ies " +
				" JOIN p.subtipo subtipo  " +
				" JOIN p.autores autor " +
				" JOIN autor.relacionamento rel " +
				" JOIN rel.subPapel subPapel " +
				" JOIN subPapel.pessoa pessoa " +
				" WHERE p.dataExclusao IS NULL ";
		
		if(!isEmpty(titulo)){
			hql += " AND " + SQLUtil.gerarLikeSemAcentos("p.nome", "'%' || :titulo || '%'") + " ";
		}
		
		if(!isEmpty(nmAutor)){
			hql += " AND " + SQLUtil.gerarLikeSemAcentos("autor.relacionamento.subPapel.pessoa.nmPessoa", ":nmAutor") + " ";
		}
		
		if(idRelOrientador > 0)
			hql += " AND relacionamentoOrientador.id = :idRelOrientador ";
		
		if(!isEmpty(idSubtipoProducao)){
			hql += " AND p.subtipo.id = :idSubtipoProducao ";
		}
		
		if(!isEmpty(idLinhaPesquisa)){
			hql += " AND p.linhaPesquisa.id = :idLinhaPesquisa";
		}
		
		if(!isEmpty(idProjetoPesquisa)){
			hql += " AND p.projeto.id = :idProjetoPesquisa ";
		}
		
		if(!isEmpty(idPrograma)){
			hql += " AND p.programa.id = :idPrograma ";
		}
		
		if(!isEmpty(idIes)){
			hql += " AND p.instituicaoEnsino.id = :idIes ";
		}
		
		if(!isEmpty(idAreaConcentracao)){
			hql += " AND p.areaConcentracao.id = :idAreaConcentracao ";
		}
		
		if(!isEmpty(dtInicio) && !isEmpty(dtFim)){
			hql += " AND p.dataProducao BETWEEN :inicio AND :fim ";
		} else if(!isEmpty(dtInicio)){
			hql += " AND :inicio <= p.dataProducao ";
		} else if(!isEmpty(dtFim)){
			hql += " AND p.dataProducao <= :fim ";
		}
		
		if(apenasInconsistentes)
			hql += " AND p.consistente = :filtroConsistente ";
		
		hql += " ORDER BY ies.nmPessoa ASC, p.dataProducao DESC, p.nome ASC ";
		
		String select = " SELECT DISTINCT p.nome, pessoa.nmPessoa, " +
						" subtipo.nome, p.dataProducao, p.consistente, " +
						" tc.id, ies.id, ies.nmPessoa, autor.id ";
		
		Query q = getEntityManager().createQuery(select + hql);
		
		if(!isEmpty(titulo)){
			q.setParameter("titulo", titulo.toUpperCase());
		}
		if(!isEmpty(nmAutor)){
			q.setParameter("nmAutor", "%"+nmAutor.toUpperCase()+"%");
		}
		if(idRelOrientador > 0)
			q.setParameter("idRelOrientador", idRelOrientador);
		if(!isEmpty(idSubtipoProducao)){
			q.setParameter("idSubtipoProducao", idSubtipoProducao);
		}
		if(!isEmpty(idLinhaPesquisa)){
			q.setParameter("idLinhaPesquisa", idLinhaPesquisa);
		}
		if(!isEmpty(idProjetoPesquisa)){
			q.setParameter("idProjetoPesquisa", idProjetoPesquisa);
		}
		if(!isEmpty(idPrograma)){
			q.setParameter("idPrograma", idPrograma);
		}
				
		if(!isEmpty(idIes)){
			q.setParameter("idIes", idIes);
		}
		if(!isEmpty(idAreaConcentracao)){
			q.setParameter("idAreaConcentracao", idAreaConcentracao);
		}
		
		if(!isEmpty(dtInicio) && !isEmpty(dtFim)){
			q.setParameter("inicio", dtInicio);
			q.setParameter("fim", dtFim);
		} else if(!isEmpty(dtInicio)){
			q.setParameter("inicio", dtInicio);
		} else if(!isEmpty(dtFim)){
			q.setParameter("fim", dtFim);
		}
		
		if(apenasInconsistentes)
			q.setParameter("filtroConsistente", !apenasInconsistentes);
		
		List<TrabalhoConclusao> resultados = new ArrayList<TrabalhoConclusao>();
		
		if(paginacao != null){
		
			Query count = getEntityManager().createQuery("SELECT Count(tc.id)  " + hql.toString());
			
			if(!isEmpty(titulo)){
				count.setParameter("titulo", titulo.toUpperCase());
			}
			if(!isEmpty(nmAutor)){
				count.setParameter("nmAutor", "%"+nmAutor.toUpperCase()+"%");
			}
			if(idRelOrientador > 0)
				count.setParameter("idRelOrientador", idRelOrientador);
			if(!isEmpty(idSubtipoProducao)){
				count.setParameter("idSubtipoProducao", idSubtipoProducao);
			}
			if(!isEmpty(idLinhaPesquisa)){
				count.setParameter("idLinhaPesquisa", idLinhaPesquisa);
			}
			if(!isEmpty(idProjetoPesquisa)){
				count.setParameter("idProjetoPesquisa", idProjetoPesquisa);
			}
			if(!isEmpty(idPrograma)){
				count.setParameter("idPrograma", idPrograma);
			}
			
			if(!isEmpty(idIes)){
				count.setParameter("idIes", idIes);
			}
			if(!isEmpty(idAreaConcentracao)){
				count.setParameter("idAreaConcentracao", idAreaConcentracao);
			}
			if(!isEmpty(dtInicio) && !isEmpty(dtFim)){
				count.setParameter("inicio", dtInicio);
				count.setParameter("fim", dtFim);
			} else if(!isEmpty(dtInicio)){
				count.setParameter("inicio", dtInicio);
			} else if(!isEmpty(dtFim)){
				count.setParameter("fim", dtFim);
			}
			
			if(apenasInconsistentes)
				count.setParameter("filtroConsistente", apenasInconsistentes);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		for(Object[] obj: result) {
			int i = 0;			
			
			TrabalhoConclusao tc = new TrabalhoConclusao();
			tc.setAutorSelecionado(new AutorProducao());
			tc.setProducao(new Producao());
			
			tc.getProducao().setNome(StringUtil.removeQuebraLinha((String) obj[i++]));
			tc.getAutorSelecionado().getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String) obj[i++]);
			tc.getProducao().getSubtipo().setNome((String) obj[i++]);
			tc.getProducao().setDataProducao((Date) obj[i++]);
			tc.getProducao().setConsistente((Boolean)obj[i++]);
			tc.setId((Long) obj[i++]);
			tc.getProducao().setInstituicaoEnsino(new InstituicaoEnsino((Long) obj[i++]));
			tc.getProducao().getInstituicaoEnsino().setNmPessoa((String) obj[i++]);
			tc.getAutorSelecionado().setId((Long) obj[i++]);
			
			resultados.add(tc);
		}
		
		return resultados;
	}
	
	/**
	 * Recupera os {@link TrabalhoConclusao} pela linha de projeto
	 * 
	 * @param idLinha
	 * @param idProjeto
	 * @return
	 */
	public List<TrabalhoConclusao> findTrabalhoByLinhaProjeto(Long idLinha, Long idProjeto){
		String sql = " SELECT prod.ID_PRODUCAO_INTELECTUAL, prod.nm_producao " +
					 " FROM ppg_online.producao prod " +
					 " JOIN ppg_online.tp_producao tipo " +
					 "	ON (tipo.ID_TP_PRODUCAO = prod.id_tp_producao) " +
					 " JOIN ppg_online.linha_pesquisa linha " +
					 "	ON (linha.id_linha_pesquisa = prod.id_linha_pesquisa) " +
					 " JOIN ppg_online.projeto_pesquisa proj " +
					 "	ON (proj.id_projeto_pesquisa = prod.id_projeto_pesquisa) " +
					 " WHERE 1=1 " +
					 " AND tipo.ID_TP_PRODUCAO = " + TipoProducao.TRABALHO_CONCLUSAO +
					 " AND linha.id_linha_pesquisa = :idLinha " +
					 " AND proj.id_projeto_pesquisa = :idProjeto ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idLinha", idLinha);
		q.setParameter("idProjeto", idProjeto);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		List<TrabalhoConclusao> trabalhos = new ArrayList<TrabalhoConclusao>();
		for(Object[] obj : lista){
			int i = 0;
			
			TrabalhoConclusao trabalho = new TrabalhoConclusao();
			trabalho.setProducao(new Producao());
			
			trabalho.setId(((BigDecimal)obj[i++]).longValue());
			trabalho.getProducao().setNome((String) obj[i++]);
			
			trabalhos.add(trabalho);
		}
		
		return trabalhos;
	}
	
	/**
	 * Retorna o {@link TrabalhoConclusao} de forma projetada baseado no discente
	 * 
	 * @param idDiscente
	 * @return
	 */
	public TrabalhoConclusao findProjetadoByDiscente(long idDiscente){
		
		String hql = 	" SELECT DISTINCT producao.id, producao.nome, " +
						" producao.dataProducao, subtipo.nome " +
						" FROM TrabalhoConclusaoOrientador tco " +
						" JOIN tco.trabalhoConclusao trabalhoConclusao " +
						" JOIN trabalhoConclusao.producao producao " +
						" JOIN producao.subtipo subtipo " +
						" JOIN tco.orientacao orientacao " +
						" WHERE orientacao.discente.id = :idDiscente " +
						" AND producao.dataExclusao IS NULL ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDiscente", idDiscente);
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			TrabalhoConclusao t = new TrabalhoConclusao();
			t.setProducao(new Producao());
			t.setId((Long)obj[i++]);
			t.getProducao().setId(t.getId());
			t.getProducao().setNome((String)obj[i++]);
			t.getProducao().setDataProducao((Date)obj[i++]);
			t.getProducao().getSubtipo().setNome((String)obj[i++]);
			
			return t;
		}
		
		return null;
	}
	
	/**
	 * Retorna um mapa com os ids das linhas de pesquisa e seus {@link TrabalhoConclusao} a 
	 * partir da lista de ids de Linha e Projeto de Pesquisa informada
	 * 
	 * @param idLinhaPesquisa
	 * @param idProjetoPesquisa
	 * @return
	 */
	public Map<Long, List<TrabalhoConclusao>> findByListaIdsLinha(List<Long> idsLinhaPesquisa, Integer anoReferencia){
		
		String sql = 	" SELECT distinct(producao.ID_PRODUCAO_INTELECTUAL), " +
						" producao.nm_producao, producao.dt_producao, " +
						" tipo_producao.ID_TP_PRODUCAO, tipo_producao.NM_TP_PRODUCAO, " +
						" sub_tipo_producao.ID_TP_SUBTP_PRODUCAO, sub_tipo_producao.NM_TP_SUBTP_PRODUCAO, " +
						
						" programa.id_programa, programa.NM_PROGRAMA, " +
						" ies.id_instituicao_ensino, ies.sg_instituicao_ensino, " +
						" pessoa_ies.nm_pessoa AS nome_pessoa_ies, " +
						
						" autor.id_autor, " +
						" pessoa_autor.id_pessoa, pessoa_autor.nm_pessoa, " +
						" autorIes.nm_pessoa AS nomeIesAutor, linha_pesquisa.id_linha_pesquisa " +
						
						" FROM ppg_online.trabalho_conclusao trabalho_conclusao " +
						" JOIN ppg_online.producao producao ON trabalho_conclusao.id_trabalho_conclusao = producao.ID_PRODUCAO_INTELECTUAL " +
						" JOIN ppg_online.tp_producao tipo_producao ON tipo_producao.ID_TP_PRODUCAO = producao.id_tp_producao " +
						" JOIN ppg_online.TP_SUBTP_PRODUCAO sub_tipo_producao ON sub_tipo_producao.ID_TP_SUBTP_PRODUCAO = producao.id_tp_subtp_producao " +
						
						//Programa e Ies
						" JOIN ppg_gestao.PROGRAMA_PPG programa ON programa.id_programa = producao.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = producao.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " + 
						
						//Autor
						" JOIN ppg_online.autor autor ON (autor.id_producao_intelectual = producao.ID_PRODUCAO_INTELECTUAL) " +
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR " +
						" JOIN corporativo.papel_pessoa papel_pessoa ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" JOIN corporativo.pessoa pessoa_autor ON pessoa_autor.id_pessoa = papel_pessoa.id_pessoa " +
						" JOIN corporativo.papel_pessoa super_papel_pessoa ON rel_pessoa.id_super_papel = super_papel_pessoa.id_papel_pessoa " +
						" JOIN corporativo.pessoa autorIes ON autorIes.id_pessoa = super_papel_pessoa.id_pessoa " + 
						" JOIN ppg_online.linha_pesquisa linha_pesquisa ON linha_pesquisa.id_linha_pesquisa = producao.id_linha_pesquisa " +
						" WHERE producao.dh_exclusao IS NULL " +
						" AND producao.id_tp_producao = :trabalhoConclusao " +
						" AND autor.nr_ordem = :Principal " +
						" AND " + SQLUtil.gerarStringIn("linha_pesquisa.id_linha_pesquisa", idsLinhaPesquisa);
		
		if( ! ValidatorUtil.isEmpty(anoReferencia) ) {
			sql += " AND EXTRACT( YEAR FROM producao.dt_producao ) = :anoReferencia ";
		}
		
		
		sql +=" ORDER BY producao.nm_producao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("trabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
		q.setParameter("Principal", new Long(1));
		
		if( ! ValidatorUtil.isEmpty(anoReferencia) ) {
			q.setParameter("anoReferencia",anoReferencia);
		}
		
		Map<Long, List<TrabalhoConclusao>> trabalhos = new HashMap<Long, List<TrabalhoConclusao>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		for(Object[] obj: result){
			int i = 0;
			
			TrabalhoConclusao trabalho = new TrabalhoConclusao();
			Producao p = new Producao();
			p.setPrograma(new Programa());
			p.setInstituicaoEnsino(new InstituicaoEnsino());
			
			p.setId(((BigDecimal)obj[i++]).longValue());
			trabalho.setId(p.getId());
			p.setNome((String)obj[i++]);
			p.setDataProducao((Date)obj[i++]);
			p.getTipo().setId(((BigDecimal)obj[i++]).longValue());
			p.getTipo().setNome((String)obj[i++]);
			p.getSubtipo().setId(((BigDecimal)obj[i++]).longValue());
			p.getSubtipo().setNome((String)obj[i++]);
			
			p.getPrograma().setId(((BigDecimal)obj[i++]).longValue());
			p.getPrograma().setNome((String)obj[i++]);
			p.getInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());
			p.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
			p.getInstituicaoEnsino().setNmPessoa((String)obj[i++]);
			trabalho.setProducao(p);
			
			AutorProducao a = new AutorProducao();
			a.setId(((BigDecimal)obj[i++]).longValue());
			a.getPessoa().setId(((BigDecimal)obj[i++]).longValue());
			a.getPessoa().setNmPessoa((String)obj[i++]);
			a.getIes().setNome((String)obj[i++]);
			p.setAutorPrincipal(a);
			trabalho.setAutorSelecionado(a);
			
			Long idLinhaPesquisa = ((BigDecimal)obj[i++]).longValue();
			
			if (!trabalhos.containsKey(idLinhaPesquisa))
				trabalhos.put(idLinhaPesquisa, new ArrayList<TrabalhoConclusao>());
			
			trabalhos.get(idLinhaPesquisa).add(trabalho);
			
		}
		
		return trabalhos;
	}
	
	/**
	 * Responsável por realizar uma consulta geral dos Trabalhos de Conclusão para a 
	 * consulta pública
	 * 
	 * @param idPrograma
	 * @param titulo
	 * @param idtipo
	 * @param inicio
	 * @param fim
	 * @param paginacaoListagem
	 * @param ano
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public List<HashMap<String, Object>> consultaPUBLICO(long idPrograma, String titulo, long idtipo, Date inicio, Date fim,PaginacaoListagem paginacaoListagem, int ano) throws IOException, SQLException {
		String select = " SELECT distinct(trabalho.id_trabalho_conclusao), producao.nm_producao, producao.dt_producao, sub_tipo.nm_tp_subtp_producao, " +
						"pessoa.nm_pessoa ";
					
		String sql =	" FROM ppg_online.trabalho_conclusao trabalho " +
						" JOIN ppg_online.producao producao " +
						"	ON trabalho.id_trabalho_conclusao = producao.id_producao_intelectual" +
						" JOIN ppg_online.autor autor_producao " +
						"	ON producao.id_producao_intelectual = autor_producao.id_producao_intelectual" +
						" JOIN corporativo.relacionamento_pessoa relacionamento " +
						"	ON autor_producao.ID_REL_AUTOR = relacionamento.id_relacionamento" +
						" JOIN corporativo.papel_pessoa papel_pessoa" +
						"	ON relacionamento.id_sub_papel = papel_pessoa.id_papel_pessoa" +
						" JOIN corporativo.pessoa pessoa" +
						"	ON papel_pessoa.id_pessoa = pessoa.id_pessoa" +
						" JOIN ppg_gestao.programa_ppg programa" +
						"	ON producao.id_programa = programa.id_programa" +
						" JOIN ppg_online.tp_subtp_producao sub_tipo " +
						"	ON producao.id_tp_subtp_producao = sub_tipo.id_tp_subtp_producao " +
			 			" WHERE programa.id_programa = :idPrograma " +
						" AND producao.id_tp_producao = " + TipoProducao.TRABALHO_CONCLUSAO +
						" AND EXTRACT(YEAR FROM producao.dt_producao) = :ano AND producao.dh_exclusao is null  ";
		
		String sqlTipo   = " AND producao.id_tp_subtp_producao = :idTipo";
		String sqlTitulo = " AND " + SQLUtil.gerarLikeSemAcentos("producao.nm_producao", "'%' || :titulo || '%'") + " ";
		String sqlInicio = " AND producao.dt_producao >= :dataInicio";
		String sqlFim    = " AND producao.dt_producao <= :dataFim";
		
		Query q = null;
		
		String sqlGeral = sql;
		
		
		if(idtipo > 0){
			sqlGeral = sqlGeral + sqlTipo;
		}
		if(!titulo.isEmpty()){
			sqlGeral = sqlGeral + sqlTitulo;
		}
		if(inicio != null){
			sqlGeral = sqlGeral + sqlInicio;
		}if(fim != null){
			sqlGeral = sqlGeral + sqlFim;
		}
		
		q = getEntityManager().createNativeQuery(select + sqlGeral);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		if(idtipo > 0){
			q.setParameter("idTipo", idtipo);
		}
		if(!titulo.isEmpty()){
			q.setParameter("titulo", titulo);
		}
		if(inicio != null){
			q.setParameter("dataInicio", inicio);
		}if(fim != null){
			q.setParameter("dataFim", fim);
		}
		
		if(paginacaoListagem != null){
			Query count = getEntityManager().createNativeQuery(" SELECT Count( distinct producao.id_producao_intelectual) " + sqlGeral);
			count.setParameter("idPrograma", idPrograma);
			count.setParameter("ano", ano);
			
			if(idtipo > 0){
				count.setParameter("idTipo", idtipo);
			}
			if(!titulo.isEmpty()){
				count.setParameter("titulo", titulo);
			}
			if(inicio != null){
				count.setParameter("dataInicio", inicio);
			}if(fim != null){
				count.setParameter("dataFim", fim);
			}
			
			paginacaoListagem.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			q.setFirstResult(paginacaoListagem.getFirstResult());
			q.setMaxResults(paginacaoListagem.getMaxResult());
		}
		
		
		
		List<HashMap<String, Object>> trabalhos = new ArrayList<HashMap<String, Object>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			HashMap<String, Object> trabalho = new HashMap<>();
			trabalho.put("id", ((BigDecimal)obj[i++]).longValue());
			trabalho.put("titulo", ((String)(obj[i++])));
			trabalho.put("dataDefesa", ((Date)(obj[i++])));
			trabalho.put("tipoTrabalho", ((String)(obj[i++])));
			trabalho.put("autor", ((String)obj[i++]));
			
			trabalhos.add(trabalho);
		}
	
		return trabalhos;
	}
	
	/**
	 * Método responsável por retornar o quantitativo dos Trabalhos de Conclusão 
	 * 
	 * @param nomePrograma
	 * @param idIes
	 * @return
	 */
	public long findQuantitativoTrabalhoConclusao(long ano, long idPrograma, long idIes) {
		String select = "SELECT COUNT(DISTINCT producao.id_producao_intelectual) ";
		
		String sql =	" FROM ppg_online.trabalho_conclusao trabalho " +
				" JOIN ppg_online.producao producao " +
				"	ON trabalho.id_trabalho_conclusao = producao.id_producao_intelectual" +
				" JOIN ppg_online.autor autor_producao " +
				"	ON producao.id_producao_intelectual = autor_producao.id_producao_intelectual" +
				" JOIN corporativo.relacionamento_pessoa relacionamento " +
				"	ON autor_producao.ID_REL_AUTOR = relacionamento.id_relacionamento" +
				" JOIN corporativo.papel_pessoa papel_pessoa" +
				"	ON relacionamento.id_sub_papel = papel_pessoa.id_papel_pessoa" +
				" JOIN corporativo.pessoa pessoa" +
				"	ON papel_pessoa.id_pessoa = pessoa.id_pessoa" +
				" JOIN ppg_gestao.programa_ppg programa" +
				"	ON producao.id_programa = programa.id_programa" +
				" INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL " +
				"   ON PROG_IES_PRINCIPAL.ID_PROGRAMA = PROGRAMA.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +
				" JOIN ppg_online.tp_subtp_producao sub_tipo " +
				"	ON producao.id_tp_subtp_producao = sub_tipo.id_tp_subtp_producao " +
	 			" WHERE producao.id_tp_producao = " + TipoProducao.TRABALHO_CONCLUSAO +
				" AND EXTRACT(YEAR FROM producao.dt_producao) = :ano AND producao.dh_exclusao is null  ";
		
		if (idPrograma > 0)
			sql += " AND programa.id_programa = :idPrograma ";
		
		if (idIes > 0)
			sql += " AND (PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes " +
		    	   "      OR PRODUCAO.ID_INSTITUICAO_ENSINO = :idIes) ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		if (idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		if (idIes > 0)
			q.setParameter("idIes", idIes);
		
		q.setParameter("ano", ano);
		
		Long quant = ((BigDecimal) q.getSingleResult()).longValue();
		
		return quant;
	}
	
	/**
	 * Método responsável pela visualção de informações referente ao Trabalho de Conclusão no portal público
	 * 
	 * @param idTrabalho
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public HashMap<String, Object> visualizarPUBLICO(long idTrabalho) throws IOException, SQLException{
		
		String select = " SELECT trabalho.id_trabalho_conclusao, producao.nm_producao, pessoa.nm_pessoa, pessoaIes.nm_pessoa as nome_ies, " +
				" producao.dt_producao, sub_tipo.nm_tp_subtp_producao, trabalho.tx_resumo, trabalho.tx_palavra_chave," +
				" trabalho.tx_abstract, trabalho.tx_keyword, trabalho.qt_volume, trabalho.qt_pagina, " +
				" trabalho.IN_ORIEN_PRINCIPAL_PART_BANCA, trabalho.in_trabalho_mesma_area, " +
				" trabalho.in_divulgacao_autorizada, trabalho.id_documento, " +
				" idioma.nm_idioma," +
				" trabalho.ds_biblioteca_depositaria, programa.nm_programa, programa.cd_programa_ppg, programa.id_programa_modalidade, " +
				" area_concentracao.nm_area_concentracao_programa, linha_pesquisa.nm_linha_pesquisa, projeto.nm_projeto,"+
				" pessoa_orientador.nm_pessoa as nome_orientador, " +
				" CASE " + 
				"    when(tipo.id_tipo_papel = 5)" + 
				"    then (UPPER(tipo.ds_tipo_papel || ' - ' || categoria.NM_CATEGORIA_DOCENTE))" + 
				"    " + 
				"    when(tipo.id_tipo_papel = 3)" + 
				"    then (UPPER(tipo.ds_tipo_papel || ' - ' || grau.NM_GRAU_ACADEMICO))" + 
				"    " + 
				"    when(tipo.id_tipo_papel = 307)" + 
				"    then (UPPER(tipo.ds_tipo_papel || ' - ' || grauEgresso.NM_GRAU_ACADEMICO))" + 
				"    " + 
				"    when(tipo.id_tipo_papel = 286)" + 
				"    then (UPPER(tipo.ds_tipo_papel))" + 
				"    " + 
				"    else COALESCE(tipo.ds_tipo_papel, 'Sem categoria')" + 
				"  END AS categoria_autor," + 
				//Vinculo
				" atividade.tp_vinculo, tp_entidade.nm_tipo_entidade, tipo_expec.nm_expectativa_atuacao, " +
				//Financiador
				" financiador.id_agencia_fomento, financiador_pessoa.nm_pessoa as nome_financiador, programa_fomento_externo.nm_programa_externo," +
				" programa_capes.nm_programa_capes, financiador_trabalho.qt_mes, me.nm_modalidade_ensino ";
		
		//Dados produção
		String sql =	" FROM ppg_online.trabalho_conclusao trabalho " +
				" JOIN ppg_online.producao producao " +
				"	ON trabalho.id_trabalho_conclusao = producao.id_producao_intelectual" +
				" JOIN ppg_online.autor autor_producao " +
				"	ON producao.id_producao_intelectual = autor_producao.id_producao_intelectual" +
				" JOIN corporativo.relacionamento_pessoa relacionamento " +
				"	ON autor_producao.ID_REL_AUTOR = relacionamento.id_relacionamento" +
				" JOIN corporativo.papel_pessoa papel_pessoa" +
				"	ON relacionamento.id_sub_papel = papel_pessoa.id_papel_pessoa" +
				" JOIN CORPORATIVO.papel_pessoa papelIes " +
			    "	ON relacionamento.id_super_papel = papelies.id_papel_pessoa " +
			    " JOIN CORPORATIVO.pessoa pessoaIes " +
			    "   ON pessoaies.id_pessoa = papelies.id_pessoa " +
				" JOIN corporativo.pessoa pessoa" +
				"	ON papel_pessoa.id_pessoa = pessoa.id_pessoa" +
				" JOIN ppg_gestao.programa_ppg programa" +
				"	ON producao.id_programa = programa.id_programa" +
				" JOIN ppg_online.tp_subtp_producao sub_tipo " +
				"	ON producao.id_tp_subtp_producao = sub_tipo.id_tp_subtp_producao" +
				" JOIN corporativo.idioma idioma" +
				"	ON trabalho.id_idioma = idioma.id_idioma" +
	 			
				//Contexto
				" LEFT JOIN ppg_online.area_concentracao_programa area_concentracao ON producao.id_area_concentracao_programa = area_concentracao.id_area_concentracao_programa" +
				" LEFT JOIN ppg_online.linha_pesquisa linha_pesquisa ON producao.id_linha_pesquisa = linha_pesquisa.id_linha_pesquisa" +
				" LEFT JOIN ppg_online.projeto_pesquisa projeto ON producao.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
				
				//Orientador
				" LEFT JOIN ppg_online.trabalho_conclusao_orientacao trabalho_orientacao" +
				"	ON trabalho.id_trabalho_conclusao = trabalho_orientacao.id_trabalho_conclusao" +
				" LEFT JOIN ppg_online.orientacao orientacao" +
				"	ON trabalho_orientacao.id_orientacao = orientacao.id_orientacao" +
				" LEFT JOIN corporativo.relacionamento_pessoa rel_orientador" +
				"	ON orientacao.id_rel_orientador = rel_orientador.id_relacionamento" +
				" LEFT JOIN corporativo.papel_pessoa papel_orientador " +
				"	ON rel_orientador.id_sub_papel = papel_orientador.id_papel_pessoa" +
				" LEFT JOIN corporativo.pessoa pessoa_orientador" +
				"	ON papel_orientador.id_pessoa = pessoa_orientador.id_pessoa" +
				
				//Categoria discente, egresso, docente
				" LEFT JOIN corporativo.tipo_papel_pessoa tipo ON tipo.id_tipo_papel = papel_orientador.id_tipo_papel " + 
				" LEFT JOIN PPG_ONLINE.DOCENTE docente ON docente.ID_RELACIONAMENTO = rel_orientador.ID_RELACIONAMENTO " +
				" AND docente.ID_PROGRAMA = programa.ID_PROGRAMA " + 
				" LEFT JOIN PPG_ONLINE.DOCENTE_CATEGORIA docenteCategoria ON docenteCategoria.ID_DOCENTE = docente.ID_DOCENTE " + 
				" AND ((producao.DT_PRODUCAO >= docenteCategoria.DT_INICIO AND producao.DT_PRODUCAO <= docenteCategoria.DT_FIM) " + 
				" OR (producao.DT_PRODUCAO >= docenteCategoria.DT_INICIO AND docenteCategoria.DT_FIM  is null)) " + 
				" LEFT JOIN PPG_ONLINE.CATEGORIA_DOCENTE categoria ON categoria.ID_CATEGORIA_DOCENTE = docenteCategoria.ID_CATEGORIA_DOCENTE " + 
				" LEFT JOIN PPG_ONLINE.EGRESSO egresso ON egresso.ID_RELACIONAMENTO = rel_orientador.ID_RELACIONAMENTO " + 
				" LEFT JOIN PPG_ONLINE.DISCENTE dis ON dis.id_discente = egresso.id_discente " + 
				" LEFT JOIN CORPORATIVO.GRAU_ACADEMICO grauEgresso ON grauEgresso.id_grau_academico = dis.id_grau_academico " + 
				" LEFT JOIN ppg_online.discente discente ON discente.ID_DISCENTE_IES_ATUAL = rel_orientador.ID_RELACIONAMENTO " + 
				" LEFT JOIN corporativo.grau_academico grau ON grau.id_grau_academico = discente.id_grau_academico " + 
				
				//Vínculo
				" LEFT JOIN ppg_online.atividade_atuacao atividade ON trabalho.id_trabalho_conclusao = atividade.id_trabalho_conclusao" +
				" LEFT JOIN ppg_online.tp_expectativa_atuacao tipo_expec ON atividade.id_tp_expectativa_atuacao = tipo_expec.id_tp_expectativa_atuacao" +
				" LEFT JOIN ppg_online.tipo_entidade_atuacao tp_entidade ON atividade.id_tipo_entidade = tp_entidade.id_tipo_entidade" +
				
				//Financiador
				" LEFT JOIN ppg_online.trabalho_conclusao_ag_fomento financiador_trabalho " +
				"	ON trabalho.id_trabalho_conclusao = financiador_trabalho.id_trabalho_conclusao" +
				" LEFT JOIN ppg_online.agencia_fomento_programa financiador_programa" +
				"	ON financiador_trabalho.id_programa_financiador = financiador_programa.id_programa_financiador" +
				" LEFT JOIN ppg_gestao.agencia_fomento financiador" +
				"	ON financiador_programa.id_agencia_fomento = financiador.id_agencia_fomento" +
				" LEFT JOIN corporativo.papel_pessoa papel_pessoa_financiador" +
				"	ON papel_pessoa_financiador.id_papel_pessoa = financiador.id_agencia_fomento" +
				" LEFT JOIN corporativo.pessoa financiador_pessoa" +
				"	ON papel_pessoa_financiador.id_pessoa = financiador_pessoa.id_pessoa" +
				
				//Programa externo financiador
				" LEFT JOIN corporativo.programa_capes programa_capes" +
				"	ON programa_capes.id_programa_capes = financiador_programa.id_programa_capes" +
				" LEFT JOIN ppg_gestao.programa_fomento_externo programa_fomento_externo" +
				"	ON programa_fomento_externo.id_programa_externo = financiador_programa.id_programa_externo" +
				
				//modalidade de ensino
				" LEFT JOIN corporativo.modalidade_ensino me " +
				" ON programa.id_modalidade_ensino   = me.id_modalidade_ensino "+
	 			
	 			" WHERE trabalho.id_trabalho_conclusao = :idTrabalho ";
		
		Query q = null;
		q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idTrabalho", idTrabalho);
		
		List<HashMap<String, Object>> financiadores = new ArrayList<>();
		HashMap<String, Object> trabalho = new HashMap<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			if(trabalho.containsKey("id")){
				i += 29;
			}else{
				trabalho.put("id", ((BigDecimal)obj[i++]).longValue());
				trabalho.put("titulo", ((String)(obj[i++])));
				trabalho.put("autor", ((String)obj[i++]));
				trabalho.put("ies", ((String)obj[i++]));
				trabalho.put("dataDefesa", ((Date)(obj[i++])));
				trabalho.put("tipoTrabalho", ((String)(obj[i++])));
				trabalho.put("resumo", parseString(obj[i++]));
				trabalho.put("palavrasChave", ((String)(obj[i++])));
				trabalho.put("abstract", parseString(obj[i++]));
				trabalho.put("keyword", ((String)(obj[i++])));
				trabalho.put("volume", ((String)(obj[i++])));
				trabalho.put("paginas", parseLong(obj[i++]));
				
				trabalho.put("orienPrincipalPartBanca", parseBoolean(obj[i++]));
				trabalho.put("mesmaArea", parseBoolean(obj[i++]) ? "Sim" : "Não");
				
				trabalho.put("divulgacaoAutorizada", parseBoolean(obj[i++]));
				trabalho.put("idArquivo", parseLong(obj[i++]));
				
				trabalho.put("idioma", ((String)(obj[i++])));
				trabalho.put("biblioteca", ((String)(obj[i++])));
				trabalho.put("nomePrograma", ((String)(obj[i++])));
				trabalho.put("codigoPrograma", ((String)(obj[i++])));
				trabalho.put("idProgramaModalidade", parseLong(obj[i++]));
				
				trabalho.put("areaConcentracao", ((String)(obj[i++])));
				trabalho.put("linhaPesquisa", ((String)(obj[i++])));
				trabalho.put("projeto", ((String)(obj[i++])));
				trabalho.put("nomeOrientador", ((String)(obj[i++])));
				trabalho.put("categoriaOrientador", ((String)(obj[i++])));
				
				Object tipoVinculo = obj[i++];
				if(tipoVinculo != null){
					trabalho.put("tipoVinculo", TipoVinculo.getDenominacaoById(((BigDecimal)tipoVinculo).longValue()));
					trabalho.put("tipoIes", ((String)(obj[i++])));
					trabalho.put("tipoExpec", ((String)(obj[i++])));
					
				}else{
					trabalho.put("tipoVinculo", "-");
					trabalho.put("tipoIes", "-");
					trabalho.put("tipoExpec", "-");
					i += 2;
				}
			}
			
			long idFinanciadorAtual = parseLong(obj[i++]);
			if(idFinanciadorAtual > 0){
				
				boolean existeFinanciador = false;
				for (HashMap<String,Object> f : financiadores) {
					if(idFinanciadorAtual == (long)f.get("idFinanciador")){
						existeFinanciador = true;
						break;
					}
				}
				
				if(existeFinanciador){
					i += 4;
				}else{
					HashMap<String, Object> financiador = new HashMap<>();
					financiador.put("idFinanciador", idFinanciadorAtual);
					financiador.put("nomeFinanciador", (String)(obj[i++]));
					financiador.put("programaFomento", (String)(obj[i++]));
					financiador.put("programaCapes", (String)(obj[i++]));
					financiador.put("qtMeses", parseLong(obj[i++]));
					financiadores.add(financiador);
				}
			
			}
			trabalho.put("nmModalidadeEnsino", (String)(obj[i++]));
		}
		
		trabalho.put("financiadores", financiadores);
		

		return trabalho;
	}

	public List<TrabalhoConclusao> findByProgramaDataProducao(long idPrograma, Date dataProducao, boolean incluirEgressoPosDoc, PaginacaoListagem paginacao){
		
		String projecaoBase = " SELECT tcc.ID_TRABALHO_CONCLUSAO ";
		
		String sqlBase =  " FROM PPG_ONLINE.TRABALHO_CONCLUSAO tcc " +
				 		  "		JOIN PPG_ONLINE.PRODUCAO producao ON tcc.ID_TRABALHO_CONCLUSAO = producao.ID_PRODUCAO_INTELECTUAL ";
		
		String whereBase =  " WHERE tcc.ID_PROGRAMA = :idPrograma " +
				 			"	AND producao.DH_EXCLUSAO IS NULL " +
				 			"	AND TRUNC(producao.DT_PRODUCAO) >= :dataProducao ";
		
		String orderBase = " ORDER BY producao.ID_TP_PRODUCAO, producao.ID_TP_SUBTP_PRODUCAO ";
		
		String projecao = " SELECT tcc.ID_TRABALHO_CONCLUSAO, " +
						  "		  producao.ID_PRODUCAO_INTELECTUAL, producao.NM_PRODUCAO, producao.DT_PRODUCAO, tipo.NM_TP_PRODUCAO, subTipo.NM_TP_SUBTP_PRODUCAO," +
						  "		  area.ID_AREA_CONCENTRACAO_PROGRAMA, area.NM_AREA_CONCENTRACAO_PROGRAMA, linha.ID_LINHA_PESQUISA, linha.NM_LINHA_PESQUISA, " +
						  "		  projeto.ID_PROJETO_PESQUISA, projeto.NM_PROJETO," +
						  "		  orientacao.ID_TRABALHO_CONC_ORIENTADOR, orientacao.ID_RELACIONAMENTO_AUTOR ,orientacao.ID_PESSOA_AUTOR, orientacao.NM_PESSOA_AUTOR, " +
						  "		  orientacao.ID_ORIENTACAO, orientacao.REL_ORIENTADOR, orientacao.TP_REL_ORIENTADOR, " +
						  "		  orientacao.ID_PESSOA_ORIENTADOR, orientacao.NM_PESSOA_ORIENTADOR," +
						  "		  banca.ID_BANCA_EXAMINADORA, banca.REL_BANCA, banca.TP_REL_BANCA, " +
						  "		  banca.ID_PESSOA_BANCA, banca.NM_PESSOA_BANCA, " +
						  "		  financiador.ID_TRAB_CONCLUSAO_AG_FOMENTO, financiador.ID_PROGRAMA_FINANCIADOR, " +
						  "		  financiador.ID_AGENCIA_FOMENTO, financiador.ID_TIPO_AGENCIA_FOMENTO, financiador.NM_TIPO_AGENCIA_FOMENTO, " +
						  "		  financiador.ID_PESSOA AS ID_PESSOA_FIN, financiador.NM_PESSOA AS NM_PESSOA_FIN, " +
						  "		  financiador.ID_PROGRAMA_CAPES,financiador.NM_PROGRAMA_CAPES, " +
						  "		  financiador.ID_PROGRAMA_EXTERNO, financiador.NM_PROGRAMA_EXTERNO ";
		
		String join = " JOIN PPG_ONLINE.TP_PRODUCAO tipo ON tipo.ID_TP_PRODUCAO = producao.ID_TP_PRODUCAO "+
					 "	JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO subTipo ON subTipo.ID_TP_SUBTP_PRODUCAO = producao.ID_TP_SUBTP_PRODUCAO "+
					 "	LEFT JOIN ( "+
					 "			SELECT orientacao.ID_TRABALHO_CONC_ORIENTADOR, orientacao.ID_TRABALHO_CONCLUSAO, "+
					 "				   rel_pessoa.ID_RELACIONAMENTO AS ID_RELACIONAMENTO_AUTOR ,pessoa_autor.ID_PESSOA AS ID_PESSOA_AUTOR, pessoa_autor.NM_PESSOA AS NM_PESSOA_AUTOR, "+
					 "		  		   orientador.ID_ORIENTACAO, rel_orientador.ID_RELACIONAMENTO AS REL_ORIENTADOR, rel_orientador.ID_TIPO_RELACIONAMENTO AS TP_REL_ORIENTADOR, "+
					 "		  		   pessoa_orientador.ID_PESSOA AS ID_PESSOA_ORIENTADOR, pessoa_orientador.NM_PESSOA AS NM_PESSOA_ORIENTADOR "+
					 "			FROM PPG_ONLINE.TRABALHO_CONCLUSAO_ORIENTACAO orientacao "+
					 "				JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = orientacao.ID_REL_AUTOR "+
					 "				JOIN corporativo.papel_pessoa papel_pessoa ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel "+
					 "				JOIN corporativo.pessoa pessoa_autor ON pessoa_autor.id_pessoa = papel_pessoa.id_pessoa "+
					 "				JOIN PPG_ONLINE.ORIENTACAO orientador ON orientador.ID_ORIENTACAO = orientacao.ID_ORIENTACAO "+
					 "				JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel_orientador ON rel_orientador.ID_RELACIONAMENTO = orientador.ID_REL_ORIENTADOR "+
					 "				JOIN corporativo.papel_pessoa papel_pessoa_orientador ON papel_pessoa_orientador.id_papel_pessoa = rel_orientador.id_sub_papel "+
					 "				JOIN corporativo.pessoa pessoa_orientador ON pessoa_orientador.id_pessoa = papel_pessoa_orientador.id_pessoa "+
					 "			WHERE orientacao.IN_PRINCIPAL = :principal "+
					 "		) orientacao ON orientacao.ID_TRABALHO_CONCLUSAO = tcc.ID_TRABALHO_CONCLUSAO "+
					 "	LEFT JOIN ( "+
					 "			SELECT banca.ID_BANCA_EXAMINADORA, banca.ID_TRABALHO_CONCLUSAO, "+
					 "				   rel_pessoa_banca.ID_RELACIONAMENTO AS REL_BANCA, rel_pessoa_banca.ID_TIPO_RELACIONAMENTO AS TP_REL_BANCA, "+
					 "		  		   pessoa_banca.ID_PESSOA AS ID_PESSOA_BANCA, pessoa_banca.NM_PESSOA AS NM_PESSOA_BANCA "+
					 "			FROM PPG_ONLINE.BANCA_EXAMINADORA banca "+
					 "				JOIN corporativo.relacionamento_pessoa rel_pessoa_banca ON rel_pessoa_banca.id_relacionamento = banca.ID_REL_MEMBRO "+
					 "				JOIN corporativo.papel_pessoa papel_pessoa_banca ON papel_pessoa_banca.id_papel_pessoa = rel_pessoa_banca.id_sub_papel "+
					 "				JOIN corporativo.pessoa pessoa_banca ON pessoa_banca.id_pessoa = papel_pessoa_banca.id_pessoa "+
					 "			WHERE rel_pessoa_banca.id_tipo_relacionamento != :idTpRelEgresso " +
					 "				AND rel_pessoa_banca.id_tipo_relacionamento != :idTpRelPosDoc " +
					 "		) banca ON banca.ID_TRABALHO_CONCLUSAO = tcc.ID_TRABALHO_CONCLUSAO "+
					 "	LEFT JOIN ( "+
					 "		SELECT  tccFinanciador.ID_TRAB_CONCLUSAO_AG_FOMENTO, tccFinanciador.ID_TRABALHO_CONCLUSAO, financiador.ID_PROGRAMA_FINANCIADOR, "+
					 "				agencia.ID_AGENCIA_FOMENTO, tpAgencia.ID_TIPO_AGENCIA_FOMENTO, tpAgencia.NM_TIPO_AGENCIA_FOMENTO, "+
					 "				pessoa.ID_PESSOA, pessoa.NM_PESSOA, programaCapes.ID_PROGRAMA_CAPES,programaCapes.NM_PROGRAMA_CAPES, "+
					 "				programaFomento.ID_PROGRAMA_EXTERNO, programaFomento.NM_PROGRAMA_EXTERNO "+
					 "		FROM PPG_ONLINE.TRABALHO_CONCLUSAO_AG_FOMENTO tccFinanciador "+
					 "			JOIN PPG_ONLINE.AGENCIA_FOMENTO_PROGRAMA financiador ON financiador.ID_PROGRAMA_FINANCIADOR = tccFinanciador.ID_PROGRAMA_FINANCIADOR "+
					 "			JOIN PPG_GESTAO.AGENCIA_FOMENTO agencia ON agencia.ID_AGENCIA_FOMENTO = financiador.ID_AGENCIA_FOMENTO "+
					 "			JOIN PPG_GESTAO.TIPO_AGENCIA_FOMENTO tpAgencia ON tpAgencia.ID_TIPO_AGENCIA_FOMENTO = agencia.ID_TIPO_AGENCIA_FOMENTO "+
					 "			JOIN CORPORATIVO.PAPEL_PESSOA papel ON papel.ID_PAPEL_PESSOA = agencia.ID_AGENCIA_FOMENTO "+
					 "			JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = papel.ID_PESSOA "+
					 "			LEFT JOIN CORPORATIVO.PROGRAMA_CAPES programaCapes ON programaCapes.ID_PROGRAMA_CAPES = financiador.ID_PROGRAMA_CAPES "+
					 "			LEFT JOIN PPG_GESTAO.PROGRAMA_FOMENTO_EXTERNO programaFomento ON programaFomento.ID_PROGRAMA_EXTERNO = financiador.ID_PROGRAMA_EXTERNO "+
					 "	) financiador ON financiador.ID_TRABALHO_CONCLUSAO = tcc.ID_TRABALHO_CONCLUSAO "+
					 "	LEFT JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA area ON area.ID_AREA_CONCENTRACAO_PROGRAMA = producao.ID_AREA_CONCENTRACAO_PROGRAMA "+
					 "	LEFT JOIN PPG_ONLINE.LINHA_PESQUISA linha ON linha.ID_LINHA_PESQUISA = producao.ID_LINHA_PESQUISA "+
					 "	LEFT JOIN PPG_ONLINE.PROJETO_PESQUISA projeto ON projeto.ID_PROJETO_PESQUISA = producao.ID_PROJETO_PESQUISA";
		
		Query q = null;
		
		if (paginacao != null){
			String sql = projecaoBase+sqlBase+whereBase+orderBase;
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+sql+")");
			count.setParameter("idPrograma", idPrograma);
			count.setParameter("dataProducao", dataProducao, TemporalType.DATE);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			Query base = getEntityManager().createNativeQuery(sql);
			base.setParameter("idPrograma", idPrograma);
			base.setParameter("dataProducao", dataProducao, TemporalType.DATE);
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
			
			q = getEntityManager().createNativeQuery(projecao+sqlBase+join+" WHERE "+SQLUtil.gerarStringIn("tcc.ID_TRABALHO_CONCLUSAO", ids)+orderBase);
			q.setParameter("principal", Boolean.TRUE);
		} else {
		
			q = getEntityManager().createNativeQuery(projecao+sqlBase+join+whereBase+orderBase);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("dataProducao", dataProducao, TemporalType.DATE);
			q.setParameter("principal", Boolean.TRUE);
		}
		
		q.setParameter("idTpRelEgresso", incluirEgressoPosDoc ? 0 : TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO);
		q.setParameter("idTpRelPosDoc", incluirEgressoPosDoc ? 0 : TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC);
		
		List<Object[]> lista = q.getResultList();
		List<TrabalhoConclusao> resultado = new ArrayList<>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			TrabalhoConclusao tcc = new TrabalhoConclusao(parseLong(obj[i++]));
			
			Producao producao = new Producao(parseLong(obj[i++]));
			producao.setNome(parseString(obj[i++]));
			producao.setDataProducao(parseDate(obj[i++]));
			producao.setTipo(new TipoProducao(0));
			producao.getTipo().setNome(parseString(obj[i++]));
			producao.setSubtipo(new SubtipoProducao(0));
			producao.getSubtipo().setNome(parseString(obj[i++]));
			producao.setAreaConcentracao(new AreaConcentracaoPrograma(parseLong(obj[i++])));
			producao.getAreaConcentracao().setNome(parseString(obj[i++]));
			producao.setLinhaPesquisa(new LinhaPesquisa());
			producao.getLinhaPesquisa().setId(parseLong(obj[i++]));
			producao.getLinhaPesquisa().setNome(parseString(obj[i++]));
			producao.setProjeto(new ProjetoPesquisa(parseLong(obj[i++])));
			producao.getProjeto().setNome(parseString(obj[i++]));
			
			
			TrabalhoConclusaoOrientador orientacao = new TrabalhoConclusaoOrientador();
			orientacao.setId(parseLong(obj[i++]));
			orientacao.setRelacionamentoPessoa(new RelacionamentoPessoa(parseLong(obj[i++])));
			orientacao.getRelacionamentoPessoa().setSubPapel(new PapelPessoa());
			orientacao.getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			orientacao.getRelacionamentoPessoa().getSubPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			orientacao.setOrientacao(new Orientacao(parseLong(obj[i++])));
			orientacao.getOrientacao().setRelacionamentoOrientador(new RelacionamentoPessoa(parseLong(obj[i++])));
			orientacao.getOrientacao().getRelacionamentoOrientador().setTipoRelacionamento(new TipoRelacionamentoPessoa(parseLong(obj[i++])));
			orientacao.getOrientacao().getRelacionamentoOrientador().setSubPapel(new PapelPessoa());
			orientacao.getOrientacao().getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			orientacao.getOrientacao().getRelacionamentoOrientador().getSubPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			
			BancaExaminadora banca = new BancaExaminadora();
			banca.setId(parseLong(obj[i++]));
			banca.setRelacionamento(new RelacionamentoPessoa(parseLong(obj[i++])));
			banca.getRelacionamentoPessoa().setTipoRelacionamento(new TipoRelacionamentoPessoa(parseLong(obj[i++])));
			banca.getRelacionamentoPessoa().setSubPapel(new PapelPessoa());
			banca.getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			banca.getRelacionamentoPessoa().getSubPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			
			TrabalhoConclusaoFinanciador financiador = new TrabalhoConclusaoFinanciador();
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
			
			tcc.setProducao(producao);
			tcc.setOrientador(orientacao);
			
			tcc.setFinanciadores(new ArrayList<TrabalhoConclusaoFinanciador>());
			if (ValidatorUtil.isNotEmpty(financiador))
				tcc.getFinanciadores().add(financiador);
			
			tcc.setMembrosBancaExaminadora(new ArrayList<BancaExaminadora>());
			if (ValidatorUtil.isNotEmpty(banca))
				tcc.getMembrosBancaExaminadora().add(banca);
			
			if (!resultado.contains(tcc)){
				resultado.add(tcc);
			} else {
				int index = resultado.indexOf(tcc);
				
				if (ValidatorUtil.isNotEmpty(banca) && !resultado.get(index).getMembrosBancaExaminadora().contains(banca))
					resultado.get(index).getMembrosBancaExaminadora().add(banca);
				
				if (ValidatorUtil.isNotEmpty(financiador) && !resultado.get(index).getFinanciadores().contains(financiador))
					resultado.get(index).getFinanciadores().add(financiador);
			}
			
		}
		
		return resultado;
	}
	
	public List<TrabalhoConclusao> findByNomeDiscente(String nmDiscente, long idPrograma) throws DAOException {

			String sql = 	" SELECT DISTINCT tcc.ID_TRABALHO_CONCLUSAO, prod.NM_PRODUCAO, pessoa.NM_PESSOA  " +
							
							" FROM PPG_ONLINE.TRABALHO_CONCLUSAO tcc " + 
							" JOIN ppg_online.PRODUCAO prod ON prod.ID_PRODUCAO_INTELECTUAL = tcc.ID_TRABALHO_CONCLUSAO " +
							" JOIN PPG_ONLINE.AUTOR autor ON autor.ID_PRODUCAO_INTELECTUAL = prod.ID_PRODUCAO_INTELECTUAL " +
							" JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = autor.ID_REL_AUTOR " +
							" JOIN CORPORATIVO.PAPEL_PESSOA papel ON papel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
							" JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = papel.ID_PESSOA " +
							" JOIN PPG_GESTAO.PROGRAMA_PPG ppg ON ppg.ID_PROGRAMA = prod.ID_PROGRAMA " +
							
							" WHERE ppg.id_programa = :idPrograma " +
							" AND " + SQLUtil.gerarLikeSemAcentos("pessoa.NM_PESSOA", "'%' || :nmAutor || '%'") + " ";

			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("nmAutor", nmDiscente);
			
			List<TrabalhoConclusao> trabalhos = new ArrayList<TrabalhoConclusao>();
			
			@SuppressWarnings("unchecked")			
			List<Object[]> result = q.getResultList();
			for(Object[] obj: result){
				int i = 0;
				TrabalhoConclusao trabalho = new TrabalhoConclusao();
				trabalho.setProducao(new Producao());
				trabalho.setId(parseLong(obj[i++]));
				trabalho.getProducao().setNome((String)obj[i++]);
				
				AutorProducao autor = new AutorProducao();
				autor.setNomeAutor((String)obj[i++]);				
				trabalho.setAutorSelecionado(autor);
				
				trabalhos.add(trabalho);
			}
		
			return trabalhos;
	}
	
	public List<TrabalhoConclusaoDto> findByParams(Date dataInicial, Date dataFinal, int ano, long idRelacionamento, long idPrograma) {
		String sql = "SELECT tcc.id_trabalho_conclusao,  " + 
				"       prod.nm_producao,  " + 
				"       prod.dt_producao,  " + 
				"       tcc.IN_ORIEN_PRINCIPAL_PART_BANCA,  " + 
				"       subtipo.NM_TP_SUBTP_PRODUCAO,  " + 
				"       pessoa.nm_pessoa,  " + 
				"       banca.id_rel_membro, " + 
				"       ori.id_rel_orientador " + 
				"FROM ppg_online.trabalho_conclusao tcc  " + 
				"LEFT JOIN (  " + 
				"    SELECT b.id_trabalho_conclusao,  " + 
				"        b.id_rel_membro    " + 
				"    FROM ppg_online.banca_examinadora b  " + 
				"    where b.id_rel_membro  = :idRelacionamento  " + 
				") banca ON banca.id_trabalho_conclusao = tcc.id_trabalho_conclusao  " + 
				"LEFT JOIN (  " + 
				"   SELECT tccOrientacao.id_trabalho_conclusao,  " + 
				"                orientacao.ID_ORIENTACAO,  " + 
				"                orientacao.id_rel_orientador  " + 
				"   FROM ppg_online.trabalho_conclusao_orientacao tccOrientacao  " + 
				"   JOIN ppg_online.orientacao orientacao ON orientacao.ID_ORIENTACAO = tccOrientacao.ID_ORIENTACAO  " + 
				"   where orientacao.id_rel_orientador = :idRelacionamento  " + 
				") ori ON ori.id_trabalho_conclusao = tcc.id_trabalho_conclusao  " + 
				"  " + 
				"LEFT JOIN corporativo.relacionamento_pessoa rel ON (rel.id_relacionamento = banca.id_rel_membro    " + 
				"OR rel.id_relacionamento = ori.id_rel_orientador)  " + 
				"JOIN ppg_online.producao prod ON prod.ID_PRODUCAO_INTELECTUAL = tcc.id_trabalho_conclusao  " + 
				"JOIN ppg_online.TP_SUBTP_PRODUCAO subtipo ON subtipo.ID_TP_SUBTP_PRODUCAO = prod.ID_TP_SUBTP_PRODUCAO  " + 
				"JOIN ppg_gestao.PROGRAMA_PPG prog ON prog.id_programa = prod.id_programa  " + 
				"JOIN ppg_online.autor autor ON autor.id_producao_intelectual = prod.id_producao_intelectual   " + 
				"JOIN corporativo.relacionamento_pessoa relacionamento ON relacionamento.id_relacionamento =  autor.ID_REL_AUTOR   " + 
				"JOIN corporativo.papel_pessoa subpapel  ON subpapel.id_papel_pessoa = relacionamento.id_sub_papel  " + 
				"JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = subpapel.id_pessoa  " + 
				"WHERE rel.id_relacionamento = :idRelacionamento    " + 
				"        AND prod.dh_exclusao IS NULL  " + 
				"          AND prog.id_programa = :idPrograma" +
				(ano > 0 ? " AND EXTRACT(YEAR FROM prod.dt_producao) = :ano " : " ") +
				(dataInicial != null && dataFinal != null ? "AND prod.dt_producao BETWEEN :dataInicial AND :dataFinal " : "") +
				" ORDER BY prod.dt_producao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idRelacionamento", idRelacionamento);
		q.setParameter("idPrograma", idPrograma);
		
		if(ano > 0)
			q.setParameter("ano", ano);
		
		if(dataInicial != null && dataFinal != null) {
			q.setParameter("dataInicial", dataInicial);
			q.setParameter("dataFinal", dataFinal);
		}
		
		List<Object[]> result = q.getResultList();
		List<TrabalhoConclusaoDto> tccs = new ArrayList<>();
		
		for(Object[] obj : result) {
			int i =0;
			
			TrabalhoConclusaoDto tcc = new TrabalhoConclusaoDto();
			tcc.setIdProducao(parseLong(obj[i++]));
			tcc.setNmProducao(parseString(obj[i++]));
			tcc.setDtProducao(parseDate(obj[i++]));
			tcc.setIsOrienPartBanca(parseBoolean(obj[i++]));
			tcc.setNmTipoProducao(parseString(obj[i++]));
			tcc.setNmAutor(parseString(obj[i++]));
			tcc.setIdRelMembroBanca(parseLong(obj[i++]));
			tcc.setIdRelOrientador(parseLong(obj[i++]));
			tcc.setTipoParticipacao(tcc.getIsOrienPartBanca() && tcc.getIdRelOrientador() > 0 ? "Orientador na Banca"
					: !tcc.getIsOrienPartBanca() && tcc.getIdRelOrientador() > 0 ? "Orientador" : "Membro de banca");
			
			tccs.add(tcc);
		}
		
		return tccs;
	}
	
}