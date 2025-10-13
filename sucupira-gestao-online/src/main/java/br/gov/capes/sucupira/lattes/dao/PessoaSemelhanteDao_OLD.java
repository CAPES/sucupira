package br.gov.capes.sucupira.lattes.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.lattes.dominio.ParametrosLattes;
import br.gov.capes.sucupira.lattes.dominio.RelacionamentoPessoaDto;
import br.gov.capes.sucupira.lattes.util.LattesUtil;

/**
 * DAO responsável por construir as consultas de pessoas semelhantes na base do sucupira
 * 
 * @author Jusabe Samuel
 *
 */
public class PessoaSemelhanteDao_OLD extends GenericDao{

	private static final long serialVersionUID = 1857131634441633801L;

	/**
	 * Retorna uma lista de {@link PessoaFisica} semelhantes baseado no nome, número do documento e o id do programa.
	 * 
	 * @param nomePessoa
	 * @param numDocumento
	 * @param nomeAbnt
	 * @param idCategoriaPessoa
	 * @param inPrograma
	 * @param idPrograma
	 * @param nomePrograma
	 * @param idIes
	 * @param ano
	 * @param limite
	 * @return
	 * @throws DAOException
	 */
	public List<RelacionamentoPessoaDto> findPessoasSemelhantes(String nomePessoa, String numDocumento, String nomeAbnt, boolean buscarNomeExato, 
			long idCategoriaPessoa, boolean inPrograma, long idPrograma, String nomePrograma, long idIes, long ano, ControladorLimiteConsulta limite) throws DAOException{
		String select = " SELECT /*+PARALLEL(optimizer_index_caching,20)*/ DISTINCT q.id_pessoa, q.nm_pessoa, q.ds_identificador_registrado, q.id_tipo_identificador, " +
						" q.nm_abreviado_abnt, " +
						" q.id_programa, q.nm_programa, q.cd_programa_ppg, " + 
						" q.nomeIes, " +
						" q.id_relacionamento, q.id_tipo_relacionamento, q.id_grau_academico ";
		
		String sql = 	" FROM ( " + 
						buildQueryCategoria(idCategoriaPessoa, nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, inPrograma, idPrograma, nomePrograma, idIes) +
						" ) q ";
		
		if(!buscarNomeExato){
			List<String> splits = LattesUtil.getNomesByAbreviatura(nomePessoa);
			
			if(ValidatorUtil.isNotEmpty(splits)){
				sql += "WHERE (";
				
				for(String nome : splits)
					if(nome.length() > 1)
						sql += "UTL_MATCH.JARO_WINKLER('" + StringUtil.toAscii(getParametroFormatado(nome)) + "', UPPER(q.nm_pessoa)) >= :semelhancaPessoa OR ";
				
				if(ValidatorUtil.isNotEmpty(nomeAbnt))
					sql += "UTL_MATCH.JARO_WINKLER('" + StringUtil.toAscii(getParametroFormatado(nomeAbnt)) + "', UPPER(q.nm_abreviado_abnt)) >= " + ParametrosLattes.TAXA_SEMELHANCA_ABREVIATURA + " OR ";
				
				sql += "1 = 2)";
			}
		}
		else
			sql += " WHERE UTL_MATCH.JARO_WINKLER(:nomePessoa, q.nm_pessoa) = 1 ";
		
		sql += " ORDER BY UTL_MATCH.JARO_WINKLER(:nomePessoa, q.nm_pessoa)";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		setParametersOnQuery(q, ano, idPrograma, nomePrograma, idIes, nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, idCategoriaPessoa);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		if(limite != null)
			limite.setQuantidadeTotalRegistro(lista.size());
		
		return buildResults(lista);
	}
	
	/**
	 * Preenche os parametros da query
	 * @param q
	 * @param ano
	 * @param idPrograma
	 * @param nomePrograma
	 * @param idIes
	 * @param nomePessoa
	 * @param nomeAbnt
	 * @param numDocumento
	 * @param idCategoriaPessoa
	 */
	private void setParametersOnQuery(Query q, long ano, long idPrograma, String nomePrograma, long idIes, String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, long idCategoriaPessoa){
		q.setParameter("ano", ano);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("nomePessoa", nomePessoa.toUpperCase());
		
		if(buscarNomeExato)
			q.setParameter("semelhancaPessoa", 1);
		else
			q.setParameter("semelhancaPessoa", ParametrosLattes.TAXA_SEMELHANCA_PESSOA);
		
		if(idCategoriaPessoa == 0 || idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_DISCENTE)
			q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
		
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		
		if(isNotEmpty(nomePrograma))
			q.setParameter("nomePrograma", "%"+StringUtil.toAscii(nomePrograma.toUpperCase())+"%");
		
		if(isNotEmpty(nomeAbnt))
			q.setParameter("nomeAbnt", "%"+StringUtil.toAscii(nomeAbnt.toUpperCase())+"%");
		
		if(isNotEmpty(numDocumento))
			q.setParameter("numDocumento", StringUtil.toAscii(numDocumento.toUpperCase()));
	}
	
	/**
	 * Cria o corpo da query pela categoria
	 * @param idCategoriaPessoa
	 * @param nomePessoa
	 * @param nomeAbnt
	 * @param numDocumento
	 * @param inPrograma
	 * @param idPrograma
	 * @param nomePrograma
	 * @param idIes
	 * @return
	 */
	private String buildQueryCategoria(long idCategoriaPessoa, String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, boolean inPrograma, long idPrograma, String nomePrograma, long idIes) {
		String query = "";
		
		if(idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_DOCENTE){
			query = buildQueryDocente(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, inPrograma, idPrograma, nomePrograma, idIes);
		
		}else if(idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_DISCENTE){
			query = buildQueryDiscente(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, inPrograma, idPrograma, nomePrograma, idIes);
		
		}else if(idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO){
			query = buildQueryParticipante(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, inPrograma, idPrograma, nomePrograma, idIes);
		
		}else if(idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_PESQUISADOR){
			query = buildQueryPosDoc(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, inPrograma, idPrograma, nomePrograma, idIes);
		
		}else if(idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_EGRESSO){
			query = buildQueryEgresso(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, inPrograma, idPrograma, nomePrograma, idIes);
		
		}else{
			query = buildQueryDocente(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, inPrograma, idPrograma, nomePrograma, idIes) + 
					" UNION " + 
					buildQueryDiscente(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, inPrograma, idPrograma, nomePrograma, idIes) + 
					" UNION " + 
					buildQueryParticipante(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, inPrograma, idPrograma, nomePrograma, idIes) +
					" UNION " +
					buildQueryPosDoc(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, inPrograma, idPrograma, nomePrograma, idIes) +
					" UNION " +
					buildQueryEgresso(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, inPrograma, idPrograma, nomePrograma, idIes);
					 
		}
		
		return query;
	}

	/**
	 * Constroi a consulta de participante externo
	 * @return
	 */
	private String buildQueryParticipante(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, boolean inPrograma, long idPrograma, String nomePrograma, long idIes) {
		return " SELECT /*+PARALLEL(optimizer_index_caching,20)*/ DISTINCT pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador," +
						" NOME_ABNT.NM_ABREVIADO_ABNT as NM_ABREVIADO_ABNT, " +
						" programa.id_programa, programa.nm_programa, programa.cd_programa_ppg," + 
						" pessoaIes.nm_pessoa AS nomeIes," +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, 0 as id_grau_academico "  +
						
						" FROM ppg_online.participante_ppg_ies partProgIes"   +
						" JOIN ppg_online.tp_participacao_participante tipoPartExt ON partProgIes.id_participante_ppg_ies = tipoPartExt.id_participante_ppg_ies" +  
						
		//Programa e Instituição de Ensino
						" JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = partProgIes.id_programa_instituicao_ensino" +  
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = prog_ies.id_programa"   +
						" JOIN corporativo.pessoa pessoaIes ON (pessoaIes.id_pessoa = prog_ies.id_instituicao_ensino AND pessoaIes.tp_pessoa = 'I')" +
						
		//Relacionamento Pessoa, Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = partProgIes.id_relacionamento"   +
						" JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento" +  
						" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel" +  
						" JOIN corporativo.pessoa pessoa ON (pessoa.id_pessoa = papel.id_pessoa)" +
						" LEFT JOIN CORPORATIVO.NOME_ABNT NOME_ABNT ON NOME_ABNT.ID_PESSOA_FISICA = pessoa.id_pessoa" +
						" WHERE rel_ocorrencia.dt_fim_relacionamento IS NULL" +
						" AND ( " +
						"	EXTRACT(YEAR FROM tipoPartExt.dh_inicio) <= :ano " +
						"	AND ( EXTRACT(YEAR FROM tipoPartExt.dh_fim) >= :ano OR  EXTRACT(YEAR FROM tipoPartExt.dh_fim) IS NULL) " +
						" ) " +
						(idIes > 0 ? " AND programa.id_programa IN (select prog_ies2.id_programa from ppg_gestao.programa_instituicao_ensino prog_ies2 where prog_ies2.id_instituicao_ensino = :idIes) " : "") +
						buildFilterPessoa(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato) +
						buildFilterPrograma(inPrograma, idPrograma, nomePrograma) +
						" GROUP BY pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador, " +
						" NOME_ABNT.NM_ABREVIADO_ABNT, programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
						" pessoaIes.nm_pessoa, " +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento ";
	}
	
	/**
	 * Constroi a consulta de Pos-Doc
	 * @return
	 */
	private String buildQueryPosDoc(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, boolean inPrograma, long idPrograma, String nomePrograma, long idIes) {
		return " SELECT /*+PARALLEL(optimizer_index_caching,20)*/ DISTINCT pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador," +
						" NOME_ABNT.NM_ABREVIADO_ABNT as NM_ABREVIADO_ABNT, " +
						" programa.id_programa, programa.nm_programa, programa.cd_programa_ppg," + 
						" pessoaIes.nm_pessoa AS nomeIes," +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, 0 as id_grau_academico "  +
						
						" FROM ppg_online.pos_doc posDoc " +
						" JOIN ppg_online.POS_DOC_VINCULO vinculo ON vinculo.ID_POS_DOC = posDoc.ID_POS_DOC " +
						
		//Programa e Instituição de Ensino
						" JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = posDoc.id_programa_instituicao_ensino" +
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = prog_ies.id_programa"   +
						" JOIN corporativo.pessoa pessoaIes ON (pessoaIes.id_pessoa = prog_ies.id_instituicao_ensino AND pessoaIes.tp_pessoa = 'I')" +
						
		//Relacionamento Pessoa, Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = posDoc.id_relacionamento"   +
						" JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento" +  
						" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel" +  
						" JOIN corporativo.pessoa pessoa ON (pessoa.id_pessoa = papel.id_pessoa)" +
						" LEFT JOIN CORPORATIVO.NOME_ABNT NOME_ABNT ON NOME_ABNT.ID_PESSOA_FISICA = pessoa.id_pessoa" +
						" WHERE rel_ocorrencia.dt_fim_relacionamento IS NULL" +
						" AND ( " +
						"	EXTRACT(YEAR FROM vinculo.dh_inicio) <= :ano " +
						"	AND ( EXTRACT(YEAR FROM vinculo.dh_fim) >= :ano OR  EXTRACT(YEAR FROM vinculo.dh_fim) IS NULL) " +
						" ) " +
						(idIes > 0 ? " AND programa.id_programa IN (select prog_ies2.id_programa from ppg_gestao.programa_instituicao_ensino prog_ies2 where prog_ies2.id_instituicao_ensino = :idIes) " : "") +
						buildFilterPessoa(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato) +
						buildFilterPrograma(inPrograma, idPrograma, nomePrograma) +
						" GROUP BY pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador, " +
						" NOME_ABNT.NM_ABREVIADO_ABNT, programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
						" pessoaIes.nm_pessoa, " +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento ";
	}
	
	/**
	 * Constroi a consulta de Egresso
	 * @return
	 */
	private String buildQueryEgresso(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, boolean inPrograma, long idPrograma, String nomePrograma, long idIes) {
		return " SELECT /*+PARALLEL(optimizer_index_caching,20)*/ DISTINCT pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador," +
						" NOME_ABNT.NM_ABREVIADO_ABNT as NM_ABREVIADO_ABNT, " +
						" programa.id_programa, programa.nm_programa, programa.cd_programa_ppg," + 
						" pessoaIes.nm_pessoa AS nomeIes," +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, discente.id_grau_academico "  +
						
						" FROM ppg_online.egresso egresso " +
						
		//Programa e Instituição de Ensino
						" JOIN ppg_online.discente discente ON discente.id_discente = egresso.id_discente" +
						" JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = egresso.ID_PROGRAMA_INSTITUICAO_ENSINO" +
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = prog_ies.id_programa"   +
						" JOIN corporativo.pessoa pessoaIes ON (pessoaIes.id_pessoa = prog_ies.id_instituicao_ensino AND pessoaIes.tp_pessoa = 'I')" +
						
		//Relacionamento Pessoa, Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = egresso.ID_RELACIONAMENTO"   +
						" JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento" +  
						" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel" +  
						" JOIN corporativo.pessoa pessoa ON (pessoa.id_pessoa = papel.id_pessoa)" +
						" LEFT JOIN CORPORATIVO.NOME_ABNT NOME_ABNT ON NOME_ABNT.ID_PESSOA_FISICA = pessoa.id_pessoa" +
						" WHERE rel_ocorrencia.dt_fim_relacionamento IS NULL" +
						(idIes > 0 ? " AND programa.id_programa IN (select prog_ies2.id_programa from ppg_gestao.programa_instituicao_ensino prog_ies2 where prog_ies2.id_instituicao_ensino = :idIes) " : "") +
						buildFilterPessoa(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato) +
						buildFilterPrograma(inPrograma, idPrograma, nomePrograma) +
						" GROUP BY pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador, " +
						" NOME_ABNT.NM_ABREVIADO_ABNT, programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
						" pessoaIes.nm_pessoa, " +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, discente.id_grau_academico";
	}


	/**
	 * Constroi a consulta de discente
	 * @return
	 */
	private String buildQueryDiscente(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, boolean inPrograma, long idPrograma, String nomePrograma, long idIes) {
		return " SELECT /*+PARALLEL(optimizer_index_caching,20)*/ DISTINCT pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador," +
						" NOME_ABNT.NM_ABREVIADO_ABNT as NM_ABREVIADO_ABNT, " +
						" programa.id_programa, programa.nm_programa, programa.cd_programa_ppg," + 
						" pessoaIes.nm_pessoa AS nomeIes," +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, " +
						" discente.id_grau_academico"  +

		//Programa e Instituição de Ensino
						" FROM ppg_online.discente discente" +  
						" JOIN ppg_online.discente_ies dis_ies ON dis_ies.id_discente = discente.id_discente " +  
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = dis_ies.id_instituicao_ensino" +
						" JOIN corporativo.pessoa pessoaIes ON (pessoaIes.id_pessoa = ies.id_instituicao_ensino AND pessoaIes.tp_pessoa = 'I' AND pessoaIes.id_pais = 31)" +
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = discente.id_programa" +
						
		//Relacionamento Pessoa, Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = dis_ies.id_relacionamento"   +
						" JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento" +  
						" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel" +  
						" JOIN corporativo.pessoa pessoa ON (pessoa.id_pessoa = papel.id_pessoa)" +
						" LEFT JOIN CORPORATIVO.NOME_ABNT NOME_ABNT ON NOME_ABNT.ID_PESSOA_FISICA = pessoa.id_pessoa" +

		//Situação do discente no ANO 
						" JOIN ( " +
						"  SELECT max(sit_ano.id_discente_situacao_curso) as maior_id_situacao, sit_ano.id_discente" +  
						"  FROM ppg_online.discente_situacao_curso sit_ano"   +
						"  WHERE EXTRACT(YEAR FROM sit_ano.dt_situacao) <= :ano" +
						"  GROUP BY sit_ano.id_discente" +
						" ) situacao_no_ano on situacao_no_ano.id_discente = discente.id_discente"   +
						" JOIN ppg_online.discente_situacao_curso dsc_ano on (dsc_ano.id_discente = discente.id_discente" +
						"                                                    AND dsc_ano.id_discente_situacao_curso = situacao_no_ano.maior_id_situacao)"       +                 
						" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao" + 
						
						" WHERE rel_ocorrencia.dt_fim_relacionamento IS NULL " +
						" AND ( " +
						" 		EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
						"		OR ( sit_discente_ano.cd_valor <> :codSaida " +
						"				 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
						"				 AND dsc_ano.id_discente NOT IN ( " +
						"									SELECT ID_DISCENTE " + 
						"									FROM PPG_ONLINE.DISCENTE_SITUACAO_CURSO sitdisc " + 
						"									JOIN PPG_ONLINE.TP_SITUACAO_DISCENTE tpSitDisc ON sitdisc.ID_TP_DISCENTE_SITUACAO = tpSitDisc.ID_TP_DISCENTE_SITUACAO " + 
						"									WHERE tpSitDisc.CD_VALOR = :codSaida " + 
						"									AND EXTRACT (YEAR FROM sitdisc.DT_SITUACAO) < :ano " + 
						"									AND sitdisc.DT_SITUACAO > dsc_ano.DT_SITUACAO " + 
						"									) " +
						"		   ) " + 
						"   ) " +
						DiscenteDao.FILTRO_SITUACAO_ANO_IES +
						(idIes > 0 ? " AND programa.id_programa IN (select prog_ies2.id_programa from ppg_gestao.programa_instituicao_ensino prog_ies2 where prog_ies2.id_instituicao_ensino = :idIes) " : "") +
						buildFilterPessoa(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato) +
						buildFilterPrograma(inPrograma, idPrograma, nomePrograma) +						
						" GROUP BY pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador, " +
						" NOME_ABNT.NM_ABREVIADO_ABNT, programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
						" pessoaIes.nm_pessoa, " +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, discente.id_grau_academico ";
	}

	/**
	 * Constroi a consulta de Docente
	 * @return
	 */
	private String buildQueryDocente(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, boolean inPrograma, long idPrograma, String nomePrograma, long idIes) {
		return " SELECT /*+PARALLEL(optimizer_index_caching,20)*/ DISTINCT pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador," +
						" NOME_ABNT.NM_ABREVIADO_ABNT as NM_ABREVIADO_ABNT, " +
						" programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
						" pessoaIes.nm_pessoa AS nomeIes," +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, 0 as id_grau_academico " +

						" FROM ppg_online.docente docente    					" +
						" JOIN ppg_online.docente_categoria dc on dc.id_docente = docente.id_docente " +
						
		//Programa e Instituição de Ensino 
						" JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino  " +
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = prog_ies.id_programa  " +
						" JOIN corporativo.pessoa pessoaIes ON pessoaIes.id_pessoa = prog_ies.id_instituicao_ensino" +  
						
		//Relacionamento Pessoa, Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = docente.id_relacionamento"   +
						" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel" +  
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = papel.id_pessoa"   +
						" LEFT JOIN CORPORATIVO.NOME_ABNT NOME_ABNT ON NOME_ABNT.ID_PESSOA_FISICA = pessoa.id_pessoa" +
						
						" WHERE EXTRACT(YEAR FROM dc.dt_inicio) <= :ano " +
						" AND ( " +
						"	EXTRACT(YEAR FROM dc.dt_fim) >= :ano " +
						"	OR EXTRACT(YEAR FROM dc.dt_fim) IS NULL " +
						" ) " +
						(idIes > 0 ? " AND programa.id_programa IN (select prog_ies2.id_programa from ppg_gestao.programa_instituicao_ensino prog_ies2 where prog_ies2.id_instituicao_ensino = :idIes) " : "") +
						buildFilterPessoa(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato) +
						buildFilterPrograma(inPrograma, idPrograma, nomePrograma) +
						" GROUP BY pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador, " +
						" NOME_ABNT.NM_ABREVIADO_ABNT, programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
						" pessoaIes.nm_pessoa, " +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento ";
	}
	
	/**
	 * Monta o subFiltro para Nome e Abreviatura
	 * @param nomePessoa
	 * @return
	 */
	private String buildFilterPessoa(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscaNomeExato) {
		String subFilterNmPessoa = " AND ( UTL_MATCH.JARO_WINKLER(:nomePessoa, UPPER(pessoa.nm_pessoa)) >=  :semelhancaPessoa ";
		
		if(isNotEmpty(numDocumento))
			subFilterNmPessoa += 	" OR (" +
									"	UPPER(pessoa.DS_IDENTIFICADOR_REGISTRADO) LIKE :numDocumento " +
									" 	AND " + SQLUtil.gerarStringIn("pessoa.ID_TIPO_IDENTIFICADOR", Arrays.asList(TipoIdentificadorRegistrado.CPF,TipoIdentificadorRegistrado.PASSAPORTE)) +
									" ) ";
		
		if(isNotEmpty(nomeAbnt))
			subFilterNmPessoa += " OR (UPPER(nome_abnt.NM_ABREVIADO_ABNT) LIKE :nomeAbnt) ";
		
		if(!buscaNomeExato){
			List<String> splits = LattesUtil.getNomesByAbreviatura(nomePessoa);
			
			if(ValidatorUtil.isNotEmpty(splits)){
				String subFilterAbreviatura = "";
				
				for(int i =0; i < splits.size(); i++){
					if(splits.get(i).length() > 2){
						subFilterAbreviatura += isEmpty(subFilterAbreviatura) ? " OR ( " : " OR ";
						//subFilterAbreviatura += " UPPER(pessoa.nm_pessoa) LIKE :splits"+ j++ +" ";
						subFilterAbreviatura += "UTL_MATCH.JARO_WINKLER('" + StringUtil.toAscii(getParametroFormatado(splits.get(i))) + "', UPPER(pessoa.nm_pessoa)) >= :semelhancaPessoa ";
						subFilterAbreviatura += "OR UTL_MATCH.JARO_WINKLER('" + StringUtil.toAscii(getParametroFormatado(splits.get(i))) + "', UPPER(nome_abnt.NM_ABREVIADO_ABNT)) >= " + ParametrosLattes.TAXA_SEMELHANCA_ABREVIATURA + " ";
					}
				}
				
				if(isNotEmpty(subFilterAbreviatura)){
					subFilterAbreviatura += " ) ";
					subFilterNmPessoa += subFilterAbreviatura;
				}
			}
		}
		
		subFilterNmPessoa += " ) ";
		
		return subFilterNmPessoa;
	}
	
	/**
	 * Controi o filtro de programa
	 * @param inPrograma
	 * @param idPrograma
	 * @return
	 */
	private String buildFilterPrograma(boolean inPrograma, long idPrograma, String nomePrograma) {
		String filter = "";
		
		if(idPrograma > 0)
			filter += " AND programa.id_programa " + (inPrograma ? "=" : "<>") + " :idPrograma ";
		
		if(isNotEmpty(nomePrograma)){
			filter += 	" AND ( " +
							SQLUtil.gerarLikeSemAcentos( "programa.nm_programa", ":nomePrograma")   +
						"	OR programa.cd_programa_ppg LIKE :nomePrograma " +
						" ) ";
		}
		
		return filter;
	}
	
	/**
	 * Monta os resultados
	 * @param q
	 * @return
	 */
	private List<RelacionamentoPessoaDto> buildResults(List<Object[]> lista) {
		List<RelacionamentoPessoaDto> relacionamentos = new ArrayList<RelacionamentoPessoaDto>();

		for(Object[] obj : lista){
			int i = 0;

			PessoaFisica pf = new PessoaFisica();
			pf.setInstituicaoEnsino(new InstituicaoEnsino());

			pf.setId(((BigDecimal)obj[i++]).longValue());
			pf.setNmPessoa((String)obj[i++]);

			IdentificadorRegistrado ident = new IdentificadorRegistrado();
			ident.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
			ident.setNumeroIdentificadorRegistrado((String)obj[i++]);
			ident.getTipoIdentificadorRegistrado().setId(((BigDecimal)obj[i++]).longValue());

			pf.setIdentificadorRegistrado(ident);

			NomeAbnt abreviatura = new NomeAbnt();			
			abreviatura.setNmAbreviadoAbnt((String)obj[i++]);
			pf.setAbreviatura(abreviatura);

			i++;
			pf.setPrograma((String)obj[i++]);			
			i++;
					
			pf.getInstituicaoEnsino().setNmPessoa((String)obj[i++]);

			RelacionamentoPessoaDto rel = new RelacionamentoPessoaDto();
			rel.setId(((BigDecimal)obj[i++]).longValue());			
			rel.setTipoRelacionamento(new TipoRelacionamentoPessoa(((BigDecimal)obj[i]).longValue()));
			rel.setCategoria(TipoRelacionamentoPessoa.getTipoDescricao(((BigDecimal)obj[i++]).longValue()));
			
			Integer idGrauAcademico = parseInteger(obj[i++]);
			if((rel.isDiscente() || rel.isEgresso()) && ValidatorUtil.isNotEmpty(idGrauAcademico))
				rel.setCategoria(pf.getCategoria() + " (" + GrauAcademico.getDescricao(idGrauAcademico.longValue()).toUpperCase() + ")");
			
			if(!relacionamentos.contains(rel)) {
				rel.setSubPapel(new PapelPessoa());
				rel.getSubPapel().setPessoa(pf);
				relacionamentos.add(rel);
			}	
		}

		return relacionamentos;
	}
	
	public String getParametroFormatado(String texto){
		if(ValidatorUtil.isNotEmpty(texto))
			return StringUtil.replace(texto, "'", "''").trim().toUpperCase();
		else
			return texto;
	}
	
}