package br.gov.capes.sucupira.lattes.dao;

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
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.lattes.dominio.PessoaForaPrograma;
import br.gov.capes.sucupira.lattes.util.LattesUtil;

/**
 * DAO responsável por construir as consultas de pessoas semelhantes na base do sucupira
 * 
 * @author Jusabe Samuel
 *
 */
public class PessoasSemelhantesForaDao_OLD extends GenericDao{

	/**
	 * Retorna uma lista de {@link PessoaFisica} semelhantes baseado no nome, número do documento e o id do programa
	 * @param nomePessoa
	 * @param numDocumento
	 * @param nomeAbnt
	 * @param idCategoriaPessoa
	 * @param inPrograma
	 * @param idPrograma
	 * @param nomePrograma
	 * @param idIes
	 * @param ano
	 * @param idProgramaAtual 
	 * @param limite
	 * @return
	 * @throws DAOException
	 */
	public List<PessoaForaPrograma> findPessoasSemelhantes(String nomePessoa, String numDocumento, String nomeAbnt, boolean buscarNomeExato, long idCategoriaPessoa, String nomePrograma, long idIes, long ano, List<Long> idsPessoa, long idProgramaAtual, ControladorLimiteConsulta limite) throws DAOException{
		String select = " SELECT /*+PARALLEL(optimizer_index_caching,20)*/ DISTINCT q.id_pessoa, q.nm_pessoa, q.ds_identificador_registrado, q.id_tipo_identificador, " +
						" q.nm_abreviado_abnt, " +
						" q.id_programa, q.nm_programa, q.cd_programa_ppg, " + 
						" q.nomeIes, " +
						" q.id_relacionamento, q.id_tipo_relacionamento, q.id_grau_academico ";
		
		String sql = 	" FROM ( " + 
						buildQueryCategoria(idCategoriaPessoa, nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes, idsPessoa, idProgramaAtual) +
						" ) q " +
						" WHERE ROWNUM < 1000 " ;
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		if (idCategoriaPessoa != TipoPapelPessoa.TIPO_PAPEL_EGRESSO)
			q.setParameter("ano", ano);
		
		if(idCategoriaPessoa == 0 || idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_DISCENTE)
			q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);

		if(idIes > 0)
			q.setParameter("idIes", idIes);
		
		if(isNotEmpty(nomePrograma))
			q.setParameter("nomePrograma", "%"+StringUtil.toAscii(nomePrograma.toUpperCase())+"%");
		
		if(ValidatorUtil.isEmpty(idsPessoa)) {
			if(isNotEmpty(nomePessoa)){
				if(buscarNomeExato)
					q.setParameter("nomePessoa", "%"+LattesUtil.getParametroFormatado(nomePessoa)+"%");
				else
					q.setParameter("nomePessoa", LattesUtil.getNomesLike(nomePessoa));
			}
			
			if(isNotEmpty(nomeAbnt))
				q.setParameter("nomeAbnt", "%"+LattesUtil.getParametroFormatado(nomeAbnt)+"%");
			
			if(isNotEmpty(numDocumento))
				q.setParameter("numDocumento", LattesUtil.getParametroFormatado(numDocumento));
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		if(limite != null)
			limite.setQuantidadeTotalRegistro(lista.size());
		
		return buildResults(lista);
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
	 * @param idProgramaAtual 
	 * @return
	 */
	private String buildQueryCategoria(long idCategoriaPessoa, String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, String nomePrograma, long idIes, List<Long> idsPessoa, long idProgramaAtual) {
		String query = "";
		
		if(idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_DOCENTE){
			query = buildQueryDocente(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes,idsPessoa);
		
		}else if(idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_DISCENTE){
			query = buildQueryDiscente(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes,idsPessoa);
		
		}else if(idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO) {
			query = buildQueryParticipante(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes, idsPessoa, idProgramaAtual);

		} else if (idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_PESQUISADOR) {
			query = buildQueryPosDoc(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes, idsPessoa);
		
		}else if (idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_EGRESSO) {
			query = buildQueryEgresso(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes,idsPessoa);
		
		}else{
			query = buildQueryDocente(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes,idsPessoa) + 
					" UNION " + 
					buildQueryDiscente(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes,idsPessoa) + 
					" UNION " + 
					buildQueryParticipante(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes,idsPessoa, idProgramaAtual) +
                    " UNION " +
                    buildQueryPosDoc(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes,idsPessoa) +
					" UNION " +
					buildQueryEgresso(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes,idsPessoa);
		}
		
		return query;
	}

	private String buildQueryPosDoc(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, String nomePrograma, long idIes, List<Long> idsPessoa) {
		return " SELECT /*+PARALLEL(optimizer_index_caching,20)*/ DISTINCT pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador," +
				" max(NOME_ABNT.NM_ABREVIADO_ABNT) as NM_ABREVIADO_ABNT, " +
				" programa.id_programa, programa.nm_programa, programa.cd_programa_ppg," +
				" pessoaIes.nm_pessoa AS nomeIes," +
				" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, 0 as id_grau_academico "  +

				" FROM PPG_ONLINE.POS_DOC posDoc "   +
				" JOIN ppg_online.POS_DOC_VINCULO vinculo ON vinculo.ID_POS_DOC = posDoc.ID_POS_DOC " +

				//Programa e Instituição de Ensino
				" JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = posDoc.id_programa_instituicao_ensino" +
				" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = prog_ies.id_programa"   +
				" JOIN corporativo.pessoa pessoaIes ON (pessoaIes.id_pessoa = prog_ies.id_instituicao_ensino AND pessoaIes.tp_pessoa = 'I')" +

				//Relacionamento Pessoa, Pessoa
				" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = posDoc.id_relacionamento"   +
				" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel" +
				" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = papel.id_pessoa " +
				" LEFT JOIN CORPORATIVO.NOME_ABNT NOME_ABNT ON NOME_ABNT.ID_PESSOA_FISICA = pessoa.id_pessoa" +
				" WHERE " +
				" EXTRACT(YEAR FROM vinculo.DH_INICIO) <= :ano " +
				" AND ( " +
				"   vinculo.DH_FIM IS NULL OR EXTRACT(YEAR FROM vinculo.DH_FIM) >= :ano " +
				" ) " +
				(idIes > 0 ? " AND prog_ies.id_instituicao_ensino = :idIes " : "") +
				buildFilterPessoa(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, idsPessoa) +
				buildFilterPrograma(nomePrograma) +
				" GROUP BY pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador, " +
				" programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
				" pessoaIes.nm_pessoa, " +
				" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento ";
	}
	
	/**
	 * Constroi a consulta de Egresso
	 * @return
	 */
	private String buildQueryEgresso(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, String nomePrograma, long idIes, List<Long> idsPessoa) {
		return " SELECT /*+PARALLEL(optimizer_index_caching,20)*/ DISTINCT pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador," +
						" NOME_ABNT.NM_ABREVIADO_ABNT as NM_ABREVIADO_ABNT, " +
						" programa.id_programa, programa.nm_programa, programa.cd_programa_ppg," + 
						" pessoaIes.nm_pessoa AS nomeIes," +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, 0 as id_grau_academico "  +
						
						" FROM ppg_online.egresso egresso " +
						
		//Programa e Instituição de Ensino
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
						(idIes > 0 ? " AND prog_ies.id_instituicao_ensino = :idIes " : "") +
						buildFilterPessoa(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, idsPessoa) +
						buildFilterPrograma(nomePrograma) +
						" GROUP BY pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador, " +
						" NOME_ABNT.NM_ABREVIADO_ABNT, programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
						" pessoaIes.nm_pessoa, " +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento ";
	}

	/**
	 * Constroi a consulta de participante externo
	 * @param idProgramaAtual 
	 * @return
	 */
	private String buildQueryParticipante(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, String nomePrograma, long idIes,List<Long> idsPessoa, long idProgramaAtual) {
		return " SELECT /*+PARALLEL(optimizer_index_caching,20)*/ DISTINCT pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador," +
						" max(NOME_ABNT.NM_ABREVIADO_ABNT) as NM_ABREVIADO_ABNT, " +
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
						(idProgramaAtual > 0 ? "OR partprogies.id_programa = :idPrograma " : "") +
						" ) " +
						(idIes > 0 ? " AND prog_ies.id_instituicao_ensino = :idIes " : "") +
						buildFilterPessoa(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, idsPessoa) +
						buildFilterPrograma(nomePrograma) +
						" GROUP BY pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador, " +
						" programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
						" pessoaIes.nm_pessoa, " +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento ";
	}

	/**
	 * Constroi a consulta de discente
	 * @return
	 */
	private String buildQueryDiscente(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, String nomePrograma, long idIes,List<Long> idsPessoa) {
		return " SELECT /*+PARALLEL(optimizer_index_caching,20)*/ DISTINCT pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador," +
						" max(NOME_ABNT.NM_ABREVIADO_ABNT) as NM_ABREVIADO_ABNT, " +
						" programa.id_programa, programa.nm_programa, programa.cd_programa_ppg," + 
						" pessoaIes.nm_pessoa AS nomeIes," +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, " +
						" discente.id_grau_academico"  +

		//Programa e Instituição de Ensino
						" FROM ppg_online.discente discente" +  
						" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente" +  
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
						"		   ) " + 
						"   ) " +
						DiscenteDao.FILTRO_SITUACAO_ANO_IES +
						(idIes > 0 ? " AND dis_ies.id_instituicao_ensino = :idIes " : "") +
						buildFilterPessoa(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, idsPessoa) +
						buildFilterPrograma(nomePrograma) +						
						" GROUP BY pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador, " +
						" programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
						" pessoaIes.nm_pessoa, " +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, discente.id_grau_academico ";
	}

	/**
	 * Constroi a consulta de Docente
	 * @return
	 */
	private String buildQueryDocente(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, String nomePrograma, long idIes,List<Long> idsPessoa) {
		return " SELECT /*+PARALLEL(optimizer_index_caching,20)*/ DISTINCT pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador," +
						" max(NOME_ABNT.NM_ABREVIADO_ABNT) as NM_ABREVIADO_ABNT, " +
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
						(idIes > 0 ? " AND prog_ies.id_instituicao_ensino = :idIes " : "") +
						buildFilterPessoa(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, idsPessoa) +
						buildFilterPrograma(nomePrograma) +
						" GROUP BY pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador, " +
						" programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
						" pessoaIes.nm_pessoa, " +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento ";
	}
	
	/**
	 * Monta o subFiltro para Nome e Abreviatura
	 * @param nomePessoa
	 * @return
	 */
	private String buildFilterPessoa(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscaNomeExato, List<Long> idsPessoa) {
		String subFilterNmPessoa = new String();
		
		if(ValidatorUtil.isNotEmpty(idsPessoa)){
			subFilterNmPessoa = " AND " + SQLUtil.gerarStringIn("pessoa.id_pessoa", idsPessoa);
		}else{
			subFilterNmPessoa += " AND (";
			
			subFilterNmPessoa += "UPPER(pessoa.nm_pessoa) LIKE :nomePessoa ";
			
			if(isNotEmpty(nomeAbnt))
				subFilterNmPessoa += "OR UPPER(nome_abnt.NM_ABREVIADO_ABNT) LIKE :nomeAbnt ";
			
			if(isNotEmpty(numDocumento)){
				subFilterNmPessoa += "OR (" +
						"	UPPER(pessoa.DS_IDENTIFICADOR_REGISTRADO) = :numDocumento " +
						" 	AND " + SQLUtil.gerarStringIn("pessoa.ID_TIPO_IDENTIFICADOR", Arrays.asList(TipoIdentificadorRegistrado.CPF,TipoIdentificadorRegistrado.PASSAPORTE)) +
						" ) ";
			}
			
			subFilterNmPessoa += ") ";
		}
		
		return subFilterNmPessoa;
	}
	
	/**
	 * 
	 * @param nomePessoa
	 * @param buscaNomeExato
	 * @return
	 */
	public List<Long> getIdsPessoasSemelhantes(String nomePessoa, String nomeAbnt, String numDocumento, Integer ano, Long idIes, Long idCategoria, String nomePrograma, boolean buscaNomeExato) {
		boolean whereDiscente = idCategoria == TipoPapelPessoa.TIPO_PAPEL_DISCENTE;
		boolean whereDocente = idCategoria == TipoPapelPessoa.TIPO_PAPEL_DOCENTE;
		boolean whereParticipante = idCategoria == TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO;
		boolean wherePosDoc = idCategoria == TipoPapelPessoa.TIPO_PAPEL_PESQUISADOR;
		boolean whereEgresso = idCategoria == TipoPapelPessoa.TIPO_PAPEL_EGRESSO;
		
		String sql =
				"SELECT /*+PARALLEL(optimizer_index_caching,20)*/ distinct pessoa.id_pessoa " +
				"from CORPORATIVO.RELACIONAMENTO_PESSOA rel " +
				"inner join CORPORATIVO.PAPEL_PESSOA subPapel on subPapel.id_papel_pessoa = rel.ID_SUB_PAPEL " +
				"inner join corporativo.pessoa pessoa on pessoa.ID_PESSOA = subPapel.ID_PESSOA " +
				"LEFT JOIN CORPORATIVO.NOME_ABNT NOME_ABNT ON NOME_ABNT.ID_PESSOA_FISICA = pessoa.id_pessoa " ;
				
				if(whereDiscente)
					sql += "LEFT JOIN PPG_ONLINE.discente_ies dis_ies on dis_ies.id_relacionamento = rel.id_relacionamento " +
						"left join PPG_ONLINE.DISCENTE d on d.id_discente = dis_ies.id_discente " +
						"left join ( " +
						"						SELECT max(sit_ano.id_discente_situacao_curso) as maior_id_situacao, sit_ano.id_discente " +
						"						FROM ppg_online.discente_situacao_curso sit_ano " +
						"						WHERE EXTRACT(YEAR FROM sit_ano.dt_situacao) <= :ano " +
						"						GROUP BY sit_ano.id_discente " +
						"						) situacao_no_ano on situacao_no_ano.id_discente = d.id_discente " +
						"left join ppg_online.discente_situacao_curso dsc_ano " +
						"	on (dsc_ano.id_discente = d.id_discente AND dsc_ano.id_discente_situacao_curso = situacao_no_ano.maior_id_situacao) " +
						"left join ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
						"inner join PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pies on pies.ID_PROGRAMA_INSTITUICAO_ENSINO in (dis_ies.ID_PROGRAMA_INSTITUICAO_ENSINO) ";
				
				else if(whereDocente)
					sql += "left join PPG_ONLINE.DOCENTE do on do.ID_RELACIONAMENTO = rel.ID_RELACIONAMENTO " +
							"left join ppg_online.docente_categoria dc on dc.id_docente = do.id_docente " +
							"inner join PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pies on pies.ID_PROGRAMA_INSTITUICAO_ENSINO in (do.ID_PROGRAMA_INSTITUICAO_ENSINO) ";
				
				else if(whereParticipante)
					sql += "left join PPG_ONLINE.PARTICIPANTE_PPG_IES ppies on ppies.ID_RELACIONAMENTO = rel.ID_RELACIONAMENTO " +
							"left join ppg_online.tp_participacao_participante tipoPartExt ON ppies.id_participante_ppg_ies = tipoPartExt.id_participante_ppg_ies " +
							"inner join PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pies on pies.ID_PROGRAMA_INSTITUICAO_ENSINO in (ppies.ID_PROGRAMA_INSTITUICAO_ENSINO) ";

				else if (wherePosDoc)
					sql += " LEFT JOIN PPG_ONLINE.POS_DOC posDoc ON posDoc.ID_RELACIONAMENTO = rel.ID_RELACIONAMENTO " +
							" JOIN ppg_online.POS_DOC_VINCULO vinculo ON vinculo.ID_POS_DOC = posDoc.ID_POS_DOC " +
							" JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pies ON pies.ID_PROGRAMA_INSTITUICAO_ENSINO = posDoc.ID_PROGRAMA_INSTITUICAO_ENSINO ";
				
				else if (whereEgresso)
					sql +=" LEFT JOIN PPG_ONLINE.EGRESSO egresso ON egresso.ID_RELACIONAMENTO = rel.ID_RELACIONAMENTO "   +
							" JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pies ON pies.ID_PROGRAMA_INSTITUICAO_ENSINO = egresso.ID_PROGRAMA_INSTITUICAO_ENSINO ";
				
				sql += "inner join ppg_gestao.programa_ppg prog on prog.id_programa = pies.id_programa ";
				
				sql += "WHERE 1 = 1";
				
				if(whereDocente)
					sql += "AND (do.ID_RELACIONAMENTO is null or (EXTRACT(YEAR FROM dc.dt_inicio) <= :ano " + 
			                 "AND (  " +
			                  "EXTRACT(YEAR FROM dc.dt_fim) >= :ano " + 
			                  "OR EXTRACT(YEAR FROM dc.dt_fim) IS NULL  " +
			                 ") " +
			             ")) ";
				else if(whereDiscente)
					sql += "AND (dis_ies.ID_RELACIONAMENTO is null or " +
					              "( " +
					                  "( " +
					                    "EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
					                    "OR ( sit_discente_ano.cd_valor <> :codSaida  " +
					                         "AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " + 
					                       ")  " +
					                   ") " +
					              ")) ";
				else if(whereParticipante)
					sql += "AND (ppies.id_relacionamento is null or " +
				              "(  " +
				                "EXTRACT(YEAR FROM tipoPartExt.dh_inicio) <= :ano " + 
				                "AND ( EXTRACT(YEAR FROM tipoPartExt.dh_fim) >= :ano OR  EXTRACT(YEAR FROM tipoPartExt.dh_fim) IS NULL ) " + 
				               ")) ";
				else if (wherePosDoc)
					sql += "AND EXTRACT(YEAR FROM vinculo.DH_INICIO) <= :ano " +
							" AND ( " +
							"   vinculo.DH_FIM IS NULL OR EXTRACT(YEAR FROM vinculo.DH_FIM) >= :ano " +
							" ) ";
		
		if(ValidatorUtil.isNotEmpty(nomePrograma))
			sql+= " AND " + SQLUtil.gerarLikeSemAcentos( "prog.nm_programa", ":nomePrograma") + " ";
		
		if(idIes != null && idIes > 0)
			sql+= " and pies.id_instituicao_ensino = :idIes ";
		
		sql += buildFilterPessoa(nomePessoa, nomeAbnt, numDocumento, buscaNomeExato, null);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(!whereEgresso)
			q.setParameter("ano", ano);
		
		if(isNotEmpty(nomePessoa)){
			if(buscaNomeExato)
				q.setParameter("nomePessoa", "%"+LattesUtil.getParametroFormatado(nomePessoa)+"%");
			else
				q.setParameter("nomePessoa", LattesUtil.getNomesLike(nomePessoa));
		}
		
		if(isNotEmpty(nomeAbnt))
			q.setParameter("nomeAbnt", "%"+LattesUtil.getParametroFormatado(nomeAbnt)+"%");
		
		if(isNotEmpty(numDocumento))
			q.setParameter("numDocumento", LattesUtil.getParametroFormatado(numDocumento));
		
		if(whereDiscente)
			q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
			
		if(idIes != null && idIes > 0)
			q.setParameter("idIes", idIes);
		
		if(ValidatorUtil.isNotEmpty(nomePrograma))
			q.setParameter("nomePrograma", "%"+StringUtil.toAsciiAndUpperCase(nomePrograma)+"%");
		
		List<Long> ids = new ArrayList<Long>();
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		for(Object obj : lista)	
			ids.add(parseLong(obj));
		
		return ids;
	}

	/**
	 * Controi o filtro de programa
	 * @param inPrograma
	 * @param idPrograma
	 * @return
	 */
	private String buildFilterPrograma(String nomePrograma) {
		String filter = "";
		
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
	private List<PessoaForaPrograma> buildResults(List<Object[]> lista) {
		List<PessoaForaPrograma> pessoas = new ArrayList<PessoaForaPrograma>();

		for(Object[] obj : lista){
			int i = 0;
			
			PessoaForaPrograma pessoa = new PessoaForaPrograma();
			pessoa.inicializaDados();

			pessoa.getPessoa().setId(parseLong(obj[i++]));
			pessoa.getPessoa().setNmPessoa(parseString(obj[i++]));

			pessoa.getIdentificador().setNumeroIdentificadorRegistrado(parseString(obj[i++]));
			pessoa.getIdentificador().getTipoIdentificadorRegistrado().setId(parseLong(obj[i++]));

			pessoa.getAbreviatura().setNmAbreviadoAbnt(parseString(obj[i++]));
			
			pessoa.getPrograma().setId(parseLong(obj[i++]));
			pessoa.getPrograma().setNome(parseString(obj[i++]));
			pessoa.getPrograma().setCodigo(parseString(obj[i++]));
			
			pessoa.getIes().setNmPessoa(parseString(obj[i++]));

			pessoa.getRelacionamento().setId(parseLong(obj[i++]));
			pessoa.getRelacionamento().getTipoRelacionamento().setId(parseLong(obj[i++]));
			
			Integer idGrauAcademico = parseInteger(obj[i++]);
			
			pessoa.setCategoria(TipoRelacionamentoPessoa.getTipoDescricao(pessoa.getRelacionamento().getTipoRelacionamento().getId()));
			
			if(pessoa.getRelacionamento().isDiscente() && ValidatorUtil.isNotEmpty(idGrauAcademico))
				pessoa.setCategoria(pessoa.getCategoria() + " (" + GrauAcademico.getDescricao(idGrauAcademico.longValue()).toUpperCase() + ")");
			
			if(!pessoas.contains(pessoa)) {
				pessoa.loadRelacionamentoPessoa();
				pessoas.add(pessoa);
			}
		}

		return pessoas;
	}
	
}