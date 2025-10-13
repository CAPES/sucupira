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
import br.gov.capes.corporativo.dominio.Pessoa;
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
public class PessoasSemelhantesForaDao extends GenericDao{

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
	 * @param limite
	 * @return
	 * @throws DAOException
	 */
	public List<PessoaForaPrograma> findPessoasSemelhantes(String nomePessoa, String numDocumento, String nomeAbnt, boolean buscarNomeExato, 
			long idCategoriaPessoa, String nomePrograma, long idIes, long ano, List<Long> idsPessoa, long idPrograma, ControladorLimiteConsulta limite) throws DAOException{
		
		boolean isParticipanteExterno = idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO;
		String select = "";
		String sql = "";
		
		if(!isParticipanteExterno) {
			select = " SELECT DISTINCT q.id_pessoa, " +
					 		" q.nm_pessoa, " +
					 		" q.ds_identificador_registrado, " +
					 		" q.id_tipo_identificador, " +
							" q.nm_abreviado_abnt, " +
							" q.id_programa, " +
							" q.nm_programa, " +
							" q.cd_programa_ppg, " + 
							" q.nomeIes, " +
							" q.id_relacionamento, " +
							" q.id_tipo_relacionamento, " +
							" q.id_grau_academico ";
			
			sql = 	" FROM ( " + 
							buildQueryCategoria(idCategoriaPessoa, nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes, idsPessoa, idPrograma) +
							" ) q " +
							" WHERE ROWNUM < 1000 " ;
		} else {
			select = " WITH pes as (   SELECT pes2.id_pessoa   " + 
					"                FROM corporativo.pessoa pes2   " + 
					"                WHERE CONTAINS( pes2.nm_pessoa, :nomePessoa , 1) > 0      " + 
					"            UNION   " + 
					"                 SELECT id_pessoa_fisica   " + 
					"                 FROM CORPORATIVO.NOME_ABNT NOME_ABNT   " + 
					"                 WHERE CONTAINS(NOME_ABNT.NM_ABREVIADO_ABNT, :nomeAbnt , 1) > 0  " ;
			
			if(ValidatorUtil.isNotEmpty(idsPessoa)) {
				select += "            UNION   " + 
						"              SELECT pes3.id_pessoa   " + 
						"              FROM corporativo.pessoa pes3   " + 
						"              WHERE "  + SQLUtil.gerarStringIn("pes3.id_pessoa", idsPessoa) +
						"               ),  " ;
			} else {
				select += " UNION " + 
						" SELECT pes3.id_pessoa " +
						" FROM corporativo.pessoa pes3 " +
						" WHERE UPPER(pes3.DS_IDENTIFICADOR_REGISTRADO) = :numDocumento " +
						" AND pes3.ID_TIPO_IDENTIFICADOR IN  ( " + TipoIdentificadorRegistrado.CPF + "," + TipoIdentificadorRegistrado.PASSAPORTE + " )" +
						"               ),";
			}
					
			select += " rel AS ( SELECT rel2.id_relacionamento,   " + 
			"                pes2.id_pessoa,   " + 
			" 				 rel2.id_tipo_relacionamento" +
			"         FROM pes pes2  " + 
			"         JOIN CORPORATIVO.PAPEL_PESSOA pap2 ON pap2.id_pessoa = pes2.id_pessoa   " + 
			"            AND pap2.id_tipo_papel =   " + TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO +
			"         JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel2 on rel2.id_sub_papel = pap2.id_papel_pessoa   " + 
			"            AND rel2.id_tipo_relacionamento = " + TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO + ")";
			
			sql = " SELECT pes4.id_pessoa,   " + 
					"        pes4.nm_pessoa,   " + 
					"        pes4.ds_identificador_registrado,   " + 
					"        pes4.id_tipo_identificador,   " + 
					"        NOME_ABNT.nm_abreviado_abnt,   " + 
					"        programa.id_programa,  " + 
					"        programa.nm_programa,  " + 
					"        programa.cd_programa_ppg,  " + 
					"        pessoaIes.nm_pessoa AS nomeIes,   " + 
					"  		 rel_pessoa.id_relacionamento, " + 
					"        rel_pessoa.id_tipo_relacionamento, " + 
					"        0 as id_grau_academico " +
					" FROM pes  " + 
					" JOIN rel rel_pessoa on rel_pessoa.id_pessoa = pes.id_pessoa  " + 
					" JOIN corporativo.pessoa pes4 on pes4.id_pessoa = pes.id_pessoa     " + 
					" JOIN ppg_online.participante_ppg_ies partProgIes on rel_pessoa.id_relacionamento = partProgIes.id_relacionamento  " + 
					" JOIN ppg_online.tp_participacao_participante tipoPartExt on partProgIes.id_participante_ppg_ies = tipoPartExt.id_participante_ppg_ies   " + 
					" AND ( EXTRACT(YEAR FROM tipoPartExt.dh_inicio) <= :ano        " + 
					" AND ( EXTRACT(YEAR FROM tipoPartExt.dh_fim) >= :ano  " + 
					" OR  tipoPartExt.dh_fim IS NULL) OR partprogies.id_programa = :idPrograma  )   " + 
					" JOIN ppg_gestao.programa_instituicao_ensino prog_ies on prog_ies.id_programa_instituicao_ensino = partProgIes.id_programa_instituicao_ensino                       " + 
					" JOIN ppg_gestao.programa_ppg programa on programa.id_programa = prog_ies.id_programa  " + 
					" JOIN corporativo.pessoa pessoaIes ON (pessoaIes.id_pessoa = prog_ies.id_instituicao_ensino AND pessoaIes.tp_pessoa = '" + Pessoa.TIPO_IES + "')   " + 
					" LEFT JOIN CORPORATIVO.NOME_ABNT NOME_ABNT on NOME_ABNT.ID_PESSOA_FISICA = pes.id_pessoa ";
			
			if(idIes > 0)
				sql += " AND prog_ies.id_instituicao_ensino = :idIes " ;
			
			sql += buildFilterPrograma(nomePrograma);
		}
		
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
		
		if(idPrograma > 0 && idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO)
			q.setParameter("idPrograma", idPrograma);
		
		if(isParticipanteExterno) {
			if(isNotEmpty(nomeAbnt))
				q.setParameter("nomeAbnt", "%"+LattesUtil.getParametroFormatado(nomeAbnt)+"%");
			
			if(isNotEmpty(nomePessoa)){
				if(buscarNomeExato)
					q.setParameter("nomePessoa", "%"+LattesUtil.getParametroFormatado(nomePessoa)+"%");
				else
					q.setParameter("nomePessoa", LattesUtil.getNomesLike(nomePessoa));
			}
			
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
	 * @return
	 */
	private String buildQueryCategoria(long idCategoriaPessoa, String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, String nomePrograma, long idIes, List<Long> idsPessoa, long idPrograma) {
		String query = "";
		String query2 = "";
		
		if(idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_DOCENTE){
			query = buildQueryDocente(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes,idsPessoa);
		
		}else if(idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_DISCENTE){
			query = buildQueryDiscente(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes,idsPessoa);
		
		}else if(idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO) {
			query = buildQueryParticipante(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes, idsPessoa, idPrograma);

		} else if (idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_PESQUISADOR) {
			query = buildQueryPosDoc(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes, idsPessoa);
		
		}else if (idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_EGRESSO) {
			query = buildQueryEgresso(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes,idsPessoa);
		
		}else{
			query = buildQueryDocente(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes,idsPessoa) + 
					" UNION " + 
					buildQueryDiscente(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes,idsPessoa) + 
					" UNION " + 
					buildQueryParticipante(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes,idsPessoa, idPrograma) +
                    " UNION " +
                    buildQueryPosDoc(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes,idsPessoa) +
					" UNION " +
					buildQueryEgresso(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, nomePrograma, idIes,idsPessoa);
		}
		
		query2 = " with consulta as ( " + query + 
				 " ) select distinct pes2.id_pessoa, pes2.nm_pessoa, pes2.ds_identificador_registrado, pes2.id_tipo_identificador, " +
				 " NOME_ABNT.NM_ABREVIADO_ABNT as NM_ABREVIADO_ABNT, " + 
				 " consulta.nomeIes, consulta.id_relacionamento, consulta.id_tipo_relacionamento, consulta.id_grau_academico, " + 
				 " consulta.id_programa, consulta.nm_programa, consulta.cd_programa_ppg " +
				 " from consulta join corporativo.pessoa pes2 on pes2.id_pessoa = consulta.id_pessoa " + 
				 " LEFT JOIN CORPORATIVO.NOME_ABNT NOME_ABNT ON NOME_ABNT.ID_PESSOA_FISICA = pes2.id_pessoa" +
				 " WHERE 1=1 " +
				 buildFilterPessoa(nomePessoa, nomeAbnt, numDocumento, buscarNomeExato, idsPessoa);

		return query2;
	}

	private String buildQueryPosDoc(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, String nomePrograma, long idIes, List<Long> idsPessoa) {
		return " SELECT papel.id_pessoa, programa.id_programa, programa.nm_programa, programa.cd_programa_ppg," +
				" pessoaIes.nm_pessoa AS nomeIes," +
				" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, 0 as id_grau_academico "  +

				" FROM PPG_ONLINE.POS_DOC posDoc "   +
				" JOIN ppg_online.POS_DOC_VINCULO vinculo ON vinculo.ID_POS_DOC = posDoc.ID_POS_DOC " +
				
				" AND ( " +
				"	EXTRACT(YEAR FROM vinculo.dh_inicio) <= :ano " +
				"	AND ( EXTRACT(YEAR FROM vinculo.dh_fim) >= :ano OR  EXTRACT(YEAR FROM vinculo.dh_fim) IS NULL) " +
				" ) " +

				//Programa e Instituição de Ensino
				" JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = posDoc.id_programa_instituicao_ensino" +
				" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = prog_ies.id_programa"   +
				" JOIN corporativo.pessoa pessoaIes ON (pessoaIes.id_pessoa = prog_ies.id_instituicao_ensino AND pessoaIes.tp_pessoa = 'I')" +

				//Relacionamento Pessoa, Pessoa
				" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = posDoc.id_relacionamento"   +
				" JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento and rel_ocorrencia.dt_fim_relacionamento IS NULL" +
				" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel" +
				" WHERE 1=1 " +
				(idIes > 0 ? " AND prog_ies.id_instituicao_ensino = :idIes " : "") +
				buildFilterPrograma(nomePrograma);
	}
	
	/**
	 * Constroi a consulta de Egresso
	 * @return
	 */
	private String buildQueryEgresso(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, String nomePrograma, long idIes, List<Long> idsPessoa) {
		return " SELECT papel.id_pessoa, programa.id_programa, programa.nm_programa, programa.cd_programa_ppg," + 
						" pessoaIes.nm_pessoa AS nomeIes," +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, 0 as id_grau_academico "  +
						
						" FROM ppg_online.egresso egresso " +
						
		//Programa e Instituição de Ensino
						" JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = egresso.ID_PROGRAMA_INSTITUICAO_ENSINO" +
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = prog_ies.id_programa"   +
						" JOIN corporativo.pessoa pessoaIes ON (pessoaIes.id_pessoa = prog_ies.id_instituicao_ensino AND pessoaIes.tp_pessoa = 'I')" +
						
		//Relacionamento Pessoa, Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = egresso.ID_RELACIONAMENTO"   +
						" JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento and rel_ocorrencia.dt_fim_relacionamento IS NULL" +  
						" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel" +  
						" WHERE 1=1 " +
						(idIes > 0 ? " AND prog_ies.id_instituicao_ensino = :idIes " : "") +
						buildFilterPrograma(nomePrograma);
	}

	/**
	 * Constroi a consulta de participante externo
	 * @return
	 */
	private String buildQueryParticipante(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, String nomePrograma, long idIes,List<Long> idsPessoa, long idPrograma) {
		return " SELECT papel.id_pessoa, programa.id_programa, programa.nm_programa, programa.cd_programa_ppg," + 
						" pessoaIes.nm_pessoa AS nomeIes, rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, 0 as id_grau_academico "  +
						
						" FROM ppg_online.participante_ppg_ies partProgIes"   +
						" JOIN ppg_online.tp_participacao_participante tipoPartExt ON partProgIes.id_participante_ppg_ies = tipoPartExt.id_participante_ppg_ies" +  
						" AND ( " +
						"	EXTRACT(YEAR FROM tipoPartExt.dh_inicio) <= :ano " +
						"	AND ( EXTRACT(YEAR FROM tipoPartExt.dh_fim) >= :ano OR  EXTRACT(YEAR FROM tipoPartExt.dh_fim) IS NULL) " +
						(idPrograma > 0 ? "OR partprogies.id_programa = :idPrograma )" : " ) ") + 
						
		//Programa e Instituição de Ensino
						" JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = partProgIes.id_programa_instituicao_ensino" +  
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = prog_ies.id_programa"   +
						" JOIN corporativo.pessoa pessoaIes ON (pessoaIes.id_pessoa = prog_ies.id_instituicao_ensino AND pessoaIes.tp_pessoa = 'I')" +
						
		//Relacionamento Pessoa, Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = partProgIes.id_relacionamento"   +
						" JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento and rel_ocorrencia.dt_fim_relacionamento IS NULL" +  
						" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel" +  
						" WHERE 1=1 " +
						(idIes > 0 ? " AND prog_ies.id_instituicao_ensino = :idIes " : "") +
						buildFilterPrograma(nomePrograma);

	}

	/**
	 * Constroi a consulta de discente
	 * @return
	 */
	private String buildQueryDiscente(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, String nomePrograma, long idIes,List<Long> idsPessoa) {
		return " SELECT papel.id_pessoa, programa.id_programa, programa.nm_programa, programa.cd_programa_ppg," + 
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
						" 		EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
						"		OR ( sit_discente_ano.cd_valor <> :codSaida " +
						"				 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
						"		   ) " + 
						"   ) " +
						DiscenteDao.FILTRO_SITUACAO_ANO_IES +
						(idIes > 0 ? " AND dis_ies.id_instituicao_ensino = :idIes " : "") +
						buildFilterPrograma(nomePrograma);
	}

	/**
	 * Constroi a consulta de Docente
	 * @return
	 */
	private String buildQueryDocente(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscarNomeExato, String nomePrograma, long idIes,List<Long> idsPessoa) {
		return " SELECT papel.id_pessoa, programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
				" pessoaIes.nm_pessoa AS nomeIes," +
				" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, 0 as id_grau_academico " +

						" FROM ppg_online.docente docente    					" +
						" JOIN ppg_online.docente_categoria dc on dc.id_docente = docente.id_docente " +
						" AND EXTRACT(YEAR FROM dc.dt_inicio) <= :ano " +
						" AND ( " +
						"	EXTRACT(YEAR FROM dc.dt_fim) >= :ano " +
						"	OR EXTRACT(YEAR FROM dc.dt_fim) IS NULL " +
						" ) " +
						
		//Programa e Instituição de Ensino 
						" JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino  " +
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = prog_ies.id_programa  " +
						" JOIN corporativo.pessoa pessoaIes ON pessoaIes.id_pessoa = prog_ies.id_instituicao_ensino" +  
						
		//Relacionamento Pessoa, Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = docente.id_relacionamento"   +
						" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel" +  
						" WHERE 1=1 " +
						(idIes > 0 ? " AND prog_ies.id_instituicao_ensino = :idIes " : "") +
						buildFilterPrograma(nomePrograma);
	}
	
	/**
	 * Monta o subFiltro para Nome e Abreviatura
	 * @param nomePessoa
	 * @return
	 */
	private String buildFilterPessoa(String nomePessoa, String nomeAbnt, String numDocumento, boolean buscaNomeExato, List<Long> idsPessoa) {
		String subFilterNmPessoa = new String();
		
		if(ValidatorUtil.isNotEmpty(idsPessoa)){
			subFilterNmPessoa = " AND " + SQLUtil.gerarStringIn("pes2.id_pessoa", idsPessoa);
		}else{
			subFilterNmPessoa += " AND (";
			
			subFilterNmPessoa += "UPPER(pes2.nm_pessoa) LIKE :nomePessoa ";
			
			if(isNotEmpty(nomeAbnt))
				subFilterNmPessoa += "OR UPPER(nome_abnt.NM_ABREVIADO_ABNT) LIKE :nomeAbnt ";
			
			if(isNotEmpty(numDocumento)){
				subFilterNmPessoa += "OR (" +
						"	UPPER(pes2.DS_IDENTIFICADOR_REGISTRADO) = :numDocumento " +
						" 	AND " + SQLUtil.gerarStringIn("pes2.ID_TIPO_IDENTIFICADOR", Arrays.asList(TipoIdentificadorRegistrado.CPF,TipoIdentificadorRegistrado.PASSAPORTE)) +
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
	public List<Long> getIdsPessoasSemelhantes(String nomePessoa, String nomeAbnt, String numDocumento, Integer ano, Long idIes, Long idCategoria, String nomePrograma, boolean buscaNomeExato, long idPrograma) {
		boolean whereDiscente = idCategoria == TipoPapelPessoa.TIPO_PAPEL_DISCENTE;
		boolean whereDocente = idCategoria == TipoPapelPessoa.TIPO_PAPEL_DOCENTE;
		boolean whereParticipante = idCategoria == TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO;
		boolean wherePosDoc = idCategoria == TipoPapelPessoa.TIPO_PAPEL_PESQUISADOR;
		boolean whereEgresso = idCategoria == TipoPapelPessoa.TIPO_PAPEL_EGRESSO;
		
		Long tipoPapel = whereDiscente ? TipoPapelPessoa.TIPO_PAPEL_DISCENTE : 
			whereParticipante ? TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO :
				whereDocente ? TipoPapelPessoa.TIPO_PAPEL_DOCENTE : 
					whereEgresso ? TipoPapelPessoa.TIPO_PAPEL_EGRESSO : TipoPapelPessoa.TIPO_PAPEL_PESQUISADOR ;
		
		Long tipoRelacionamento = whereDiscente ? TipoRelacionamentoPessoa.TIPO_DISCENCIA : 
			whereParticipante ? TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO :
				whereDocente ? TipoRelacionamentoPessoa.TIPO_DOCENCIA : 
					whereEgresso ? TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO : TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC;
		
		String sql = "with pes as ( " + 
				"    	SELECT pes2.id_pessoa " + 
				"    	from corporativo.pessoa pes2 " + 
				"    	WHERE CONTAINS( pes2.nm_pessoa, :nomePessoa , 1) > 0 " + 
				"	union      " + 
				"    	select id_pessoa_fisica " + 
				"    	from CORPORATIVO.NOME_ABNT NOME_ABNT " + 
				"    	where CONTAINS(NOME_ABNT.NM_ABREVIADO_ABNT, :nomeAbnt , 1) > 0 ),  " + 
				"	rel as ( " + 
				"    select pes.ID_PESSOA , " + 
				"        id_relacionamento " + 
				"    from pes " + 
				"    join CORPORATIVO.PAPEL_PESSOA subPapel on pes.ID_PESSOA = subPapel.ID_PESSOA  " + 
				"        and subPapel.id_tipo_papel = " + tipoPapel +
				"    join CORPORATIVO.RELACIONAMENTO_PESSOA rel on subPapel.id_papel_pessoa = rel.ID_SUB_PAPEL  " + 
				"        and rel.id_tipo_relacionamento = " + tipoRelacionamento + ")";
				
		if(whereDiscente)
			sql += ", dis as (  " + 
					"	select rel.id_relacionamento,   " + 
					"	d.id_discente,   " + 
					"	dsc_ano.id_discente_situacao_curso,   " + 
					"	dsc_ano.id_tp_discente_situacao,   " + 
					"    dis_ies.ID_PROGRAMA_INSTITUICAO_ENSINO,   " + 
					"    dsc_ano.dt_situacao  " + 
					" from rel  " + 
					" join PPG_ONLINE.discente_ies dis_ies on dis_ies.id_relacionamento = rel.id_relacionamento   " + 
					" join PPG_ONLINE.DISCENTE d on d.id_discente = dis_ies.id_discente   " + 
					" join ppg_online.discente_situacao_curso dsc_ano on dsc_ano.id_discente = d.id_discente) ";
		
			sql +=  " select pes.ID_PESSOA " + 
					" from pes " + 
					" join rel on rel.id_pessoa = pes.id_pessoa ";
				
				if(whereDiscente)
					sql += " join dis on dis.id_relacionamento = rel.id_relacionamento   " + 
							" join ppg_online.tp_situacao_discente sit_discente_ano ON dis.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao    " + 
							" join PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pies on pies.ID_PROGRAMA_INSTITUICAO_ENSINO= dis.ID_PROGRAMA_INSTITUICAO_ENSINO   " + 
							" join ppg_gestao.programa_ppg prog on prog.id_programa = pies.id_programa ";
				
				else if(whereDocente)
					sql += "inner join PPG_ONLINE.DOCENTE do on do.ID_RELACIONAMENTO = rel.ID_RELACIONAMENTO " +
							"inner join ppg_online.docente_categoria dc on dc.id_docente = do.id_docente " +
							"inner join PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pies on pies.ID_PROGRAMA_INSTITUICAO_ENSINO in (do.ID_PROGRAMA_INSTITUICAO_ENSINO) ";
				
				else if(whereParticipante)
					sql += " inner join PPG_ONLINE.PARTICIPANTE_PPG_IES ppies on ppies.ID_RELACIONAMENTO = rel.ID_RELACIONAMENTO " +
							" inner join ppg_online.tp_participacao_participante tipoPartExt ON ppies.id_participante_ppg_ies = tipoPartExt.id_participante_ppg_ies " +
							" inner join PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pies on pies.ID_PROGRAMA_INSTITUICAO_ENSINO in (ppies.ID_PROGRAMA_INSTITUICAO_ENSINO) ";

				else if (wherePosDoc)
					sql += " inner JOIN PPG_ONLINE.POS_DOC posDoc ON posDoc.ID_RELACIONAMENTO = rel.ID_RELACIONAMENTO " +
							" JOIN ppg_online.POS_DOC_VINCULO vinculo ON vinculo.ID_POS_DOC = posDoc.ID_POS_DOC " +
							" JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pies ON pies.ID_PROGRAMA_INSTITUICAO_ENSINO = posDoc.ID_PROGRAMA_INSTITUICAO_ENSINO ";
				 
				else if (whereEgresso)
					sql +=" inner JOIN PPG_ONLINE.EGRESSO egresso ON egresso.ID_RELACIONAMENTO = rel.ID_RELACIONAMENTO "   +
							" JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pies ON pies.ID_PROGRAMA_INSTITUICAO_ENSINO = egresso.ID_PROGRAMA_INSTITUICAO_ENSINO ";
				
				sql += "inner join ppg_gestao.programa_ppg prog on prog.id_programa = pies.id_programa ";
				
				sql += "WHERE 1 = 1 ";
				
				if(whereDocente)
					sql += "AND (do.ID_RELACIONAMENTO is null or (EXTRACT(YEAR FROM dc.dt_inicio) <= :ano " + 
			                 "AND (  " +
			                  "EXTRACT(YEAR FROM dc.dt_fim) >= :ano " + 
			                  "OR EXTRACT(YEAR FROM dc.dt_fim) IS NULL  " +
			                 ") " +
			             ")) ";
				else if(whereDiscente)
					sql += "  AND ( EXTRACT(YEAR FROM dis.dt_situacao) <= :ano  " + 
							" OR ( sit_discente_ano.cd_valor <> :codSaida   " +
							" AND EXTRACT(YEAR FROM dis.dt_situacao) <= :ano  )  )  " + 
							" AND dis.id_discente_situacao_curso in ( SELECT max(sit_ano.id_discente_situacao_curso)   " + 
							"                         FROM ppg_online.discente_situacao_curso sit_ano  " + 
							"                          WHERE EXTRACT(YEAR FROM sit_ano.dt_situacao) <= :ano  " + 
							"                           AND sit_ano.id_discente = dis.id_discente )";
				else if(whereParticipante)
					sql += "AND (ppies.id_relacionamento is null or " +
				              "(  " +
				                "EXTRACT(YEAR FROM tipoPartExt.dh_inicio) <= :ano " + 
				                "AND ( EXTRACT(YEAR FROM tipoPartExt.dh_fim) >= :ano OR  EXTRACT(YEAR FROM tipoPartExt.dh_fim) IS NULL ) " + 
				               ")" + (idPrograma > 0 ? "OR ppies.id_programa = :idPrograma )" : " )");
				else if (wherePosDoc)
					sql += "AND EXTRACT(YEAR FROM vinculo.DH_INICIO) <= :ano " +
							" AND ( " +
							"   vinculo.DH_FIM IS NULL OR EXTRACT(YEAR FROM vinculo.DH_FIM) >= :ano " +
							" ) ";
		
		if(ValidatorUtil.isNotEmpty(nomePrograma))
			sql+= " AND " + SQLUtil.gerarLikeSemAcentos( "prog.nm_programa", ":nomePrograma") + " ";
		
		if(idIes != null && idIes > 0)
			sql+= " and pies.id_instituicao_ensino = :idIes ";
		
//		sql += buildFilterPessoa(nomePessoa, nomeAbnt, numDocumento, buscaNomeExato, null);
		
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
		
		if(idPrograma > 0 && whereParticipante)
			q.setParameter("idPrograma", idPrograma);
		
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