package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * DAO responsável por realizar consultas referentes ao relacionamento docente categoria
 * 
 * @author Thiago Adelino
 *
 */
public class DocenteRelacionamentoCategoriaDao extends GenericDao {
	
	/**
	 * 
	 * Retorna a maior categoria do docente em um ano específico
	 * 
	 * @param idDocente
	 * @param ano
	 * @return
	 */
	public DocenteRelacionamentoCategoria findProjetadoMaiorCategoriaByAnoDocente(long idDocente, long ano){
		
		String sql = 	" SELECT distinct	docente_categoria.id_docente_categoria, docente_categoria.dt_inicio, docente_categoria.dt_fim, categoria_docente.id_categoria_docente," +
						"  			categoria_docente.nm_categoria_docente   " +
						" FROM ppg_online.docente docente " +  					

						" inner join ppg_online.docente_categoria docente_categoria on (docente_categoria.id_docente_categoria = ( " +
						"          select max(maior_docente_cat.id_docente_categoria) as maior_id_categoria " +
						"          from ppg_online.docente_categoria maior_docente_cat " +
						"          where maior_docente_cat.id_docente = docente.id_docente " +
						"          and maior_docente_cat.dt_inicio = ( " +
						"            select max(dc.dt_inicio) maior_data " +
						"            from ppg_online.docente_categoria dc " +
						"            where (extract(YEAR from dc.dt_inicio) <= :ano) " +
						"            and dc.id_docente = docente.id_docente " +
						"            group by dc.id_docente " +
						"          ) " +
						"          group by maior_docente_cat.id_docente " +
						"          ) " +
						" ) " +
						" INNER JOIN ppg_online.categoria_docente categoria_docente ON categoria_docente.id_categoria_docente = docente_categoria.id_categoria_docente " +
						" WHERE docente.id_docente = :idDocente " +
						" order by docente_categoria.dt_inicio asc  ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idDocente", idDocente);
		q.setParameter("ano", ano);		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			DocenteRelacionamentoCategoria drc = new DocenteRelacionamentoCategoria();
			drc.setId(((BigDecimal)obj[i++]).longValue());
			drc.setDtInicio((Date)obj[i++]);
			drc.setDtFim((Date)obj[i++]);
			drc.setCategoriaDocente(new CategoriaDocente(((BigDecimal)obj[i++]).longValue()));
			drc.getCategoriaDocente().setDenominacao((String)obj[i++]);			
			
			return drc;
			
			
		}
		
		return null;
	}

	/**
	 * Recupera o último {@link DocenteRelacionamentoCategoria} de um docente.
	 * 
	 * @param idDocente
	 * @return
	 */
	public DocenteRelacionamentoCategoria findUltimoByDocente(long idDocente){
		String hql = 	" SELECT drc " +
						" FROM DocenteRelacionamentoCategoria drc " +
						" WHERE docente.id = :idDocente " +
						" ORDER BY drc.dtInicio DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDocente", idDocente);
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<DocenteRelacionamentoCategoria> drc = q.getResultList();
		
		if(!drc.isEmpty())
			return drc.get(0);
		
		return null;
	}
	
	/**
	 * Recupera os {@link DocenteRelacionamentoCategoria} com programas de pós-graduação
	 * em uma Instituição de Ensino
	 * 
	 * @param idPrograma
	 * @param idDocente
	 * @param idCategoriaDocente
	 * @param idInstituicaoEnsino
	 * @return
	 */
	public List<DocenteRelacionamentoCategoria> buscaDocentesComProgramaInstituicao(int ano, 
																					long idPrograma, 
																					String nomeDocente, 
																					long idCategoriaDocente, 
																					long idInstituicaoEnsino,
																					PaginacaoListagem paginacao){

		String select = " SELECT DISTINCT docente_categoria.id_docente_categoria, docente_categoria.dt_inicio, docente_categoria.dt_fim, " +
						" categoria_docente.nm_categoria_docente, " +
						" programa.id_programa, programa.nm_programa, " +
						" docente.id_docente, docente.dh_ultima_importacao, rel_pessoa.id_relacionamento, papel.id_papel_pessoa, " +
						" pessoa.id_pessoa, pessoa.nm_pessoa, "+
						" ies.sg_instituicao_ensino, prog_ies.id_programa_instituicao_ensino ";
		
						//Docente
		
		
		String sql = 	" FROM ppg_online.docente docente " +  					

						" inner join ppg_online.docente_categoria docente_categoria on (docente_categoria.id_docente_categoria = ( " +
						"          select max(maior_docente_cat.id_docente_categoria) as maior_id_categoria " +
						"          from ppg_online.docente_categoria maior_docente_cat " +
						"          where maior_docente_cat.id_docente = docente.id_docente " +
						"          and maior_docente_cat.dt_inicio = ( " +
						"            select max(dc.dt_inicio) maior_data " +
						"            from ppg_online.docente_categoria dc " +
						"            where (extract(YEAR from dc.dt_inicio) <= :ano) " +
						"            AND (  dc.dt_Fim IS NULL " +
						"					OR EXTRACT(YEAR FROM dc.dt_Fim) >= :ano " +
						"		          )                                                       " +
						"            and dc.id_docente = docente.id_docente " +
						"            group by dc.id_docente " +
						"          ) " +
						"          group by maior_docente_cat.id_docente " +
						"          ) " +
						") " +
						"INNER JOIN ppg_online.categoria_docente categoria_docente ON categoria_docente.id_categoria_docente = docente_categoria.id_categoria_docente " +
						
						//Programa e Instituição de Ensino
						" JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = prog_ies.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = prog_ies.id_instituicao_ensino " +

						//Relacionamento Pessoa, Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = docente.id_relacionamento " +
						" JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento " +
						" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = papel.id_pessoa " +
						
						" WHERE 1=1 ";
			
		if(!isEmpty(idPrograma)) {
			sql +=" AND programa.id_programa = :idPrograma ";
		}
			
		if(!isEmpty(nomeDocente)) {
			sql += " AND lower(pessoa.nm_pessoa) like lower('%' || :nomeDocente || '%') ";
		}
			
		if(!isEmpty(idCategoriaDocente)) {
			sql += " AND categoria_docente.id_categoria_docente = :idCategoriaDocente ";
		}

		if(!isEmpty(idInstituicaoEnsino)) {
			sql += " AND ies.id_instituicao_ensino = :idInstituicaoEnsino ";
		}
		
		sql += " ORDER BY pessoa.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("ano", ano);
		
		if(!isEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);
		
		if(!isEmpty(nomeDocente))
			q.setParameter("nomeDocente", nomeDocente);
		
		if(!isEmpty(idCategoriaDocente))
			q.setParameter("idCategoriaDocente", idCategoriaDocente);
		
		if(!isEmpty(idInstituicaoEnsino))
			q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT count(distinct docente_categoria.id_docente_categoria) " + sql);
			count.setParameter("ano", ano);
			
			if(!isEmpty(idPrograma))
				count.setParameter("idPrograma", idPrograma);
			
			if(!isEmpty(nomeDocente))
				count.setParameter("nomeDocente", nomeDocente);
			
			if(!isEmpty(idCategoriaDocente))
				count.setParameter("idCategoriaDocente", idCategoriaDocente);
			
			if(!isEmpty(idInstituicaoEnsino))
				count.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
			Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			paginacao.setTotalRegistros(Integer.parseInt(""+quant));
			
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<DocenteRelacionamentoCategoria> relCatProgramas = new ArrayList<DocenteRelacionamentoCategoria>();
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		for(Object[] obj: resultados){
			int i = 0;
			
			DocenteRelacionamentoCategoria drc = new DocenteRelacionamentoCategoria();
			drc.setCategoriaDocente(new CategoriaDocente());
			drc.setDocente(new Docente());
			drc.getDocente().setVinculoAtual(new VinculoEmprego());
			drc.getDocente().setPapelPessoa(new PapelPessoa());
			drc.getDocente().getPapelPessoa().setPessoa(new PessoaFisica());
			drc.getDocente().getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
			drc.getDocente().getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
			drc.getDocente().setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
			drc.getDocente().getProgramaInstituicaoEnsino().setPrograma(new Programa());
			
			drc.setId(((BigDecimal)obj[i++]).longValue());
			drc.setDtInicio(parseDate(obj[i++]));
			drc.setDtFim(parseDate(obj[i++]));
			drc.getCategoriaDocente().setDenominacao((String)obj[i++]);
			
			//Programa
			drc.getDocente().getProgramaInstituicaoEnsino().getPrograma().setId(((BigDecimal)obj[i++]).longValue());
			drc.getDocente().getProgramaInstituicaoEnsino().getPrograma().setNome((String)obj[i++]);
			
			//Docente e Papel Pessoa
			drc.getDocente().setId(((BigDecimal)obj[i++]).longValue());
			drc.getDocente().setDataUltimaImportacao((Date)obj[i++]);
			drc.getDocente().getRelacionamentoPessoa().setId(((BigDecimal)obj[i++]).longValue());
			drc.getDocente().getPapelPessoa().setId(((BigDecimal)obj[i++]).longValue());
			
			//Pessoa do Docente
			drc.getDocente().getPessoa().setId(((BigDecimal)obj[i++]).longValue());
			drc.getDocente().getPessoa().setNmPessoa((String)obj[i++]);
			
			//Instituicao
			drc.getDocente().getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
			
			drc.getDocente().getProgramaInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());
			
			relCatProgramas.add(drc);
		}
		
		return relCatProgramas;
	}
	
	
	/**
	 * Método que retorna a quantidade de docentes com base na instituição, na lista de programas passados como parâmetro e o ano base.
	 */
	public Long getQuantidadeDocentesByPrograma(Long idInstituicaoEnsino, List<Long> idPrograma, int ano){

		String sql = 	" SELECT count(distinct docente_categoria.id_docente_categoria) " + 
						" FROM ppg_online.docente docente " +  					
						" inner join ppg_online.docente_categoria docente_categoria on (docente_categoria.id_docente_categoria = ( " +
						"          select max(maior_docente_cat.id_docente_categoria) as maior_id_categoria " +
						"          from ppg_online.docente_categoria maior_docente_cat " +
						"          where maior_docente_cat.id_docente = docente.id_docente " +
						"          and maior_docente_cat.dt_inicio = ( " +
						"            select max(dc.dt_inicio) maior_data " +
						"            from ppg_online.docente_categoria dc " +
						"            where (extract(YEAR from dc.dt_inicio) <= :ano) " +
						"            AND (  dc.dt_Fim IS NULL " +
						"					OR EXTRACT(YEAR FROM dc.dt_Fim) >= :ano " +
						"		          )                                                       " +
						"            and dc.id_docente = docente.id_docente " +
						"            group by dc.id_docente " +
						"          ) " +
						"          group by maior_docente_cat.id_docente " +
						"          ) " +
						") " +
						"INNER JOIN ppg_online.categoria_docente categoria_docente ON categoria_docente.id_categoria_docente = docente_categoria.id_categoria_docente " +
						" JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = prog_ies.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = prog_ies.id_instituicao_ensino " +
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = docente.id_relacionamento " +
						" JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento " +
						" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = papel.id_pessoa " +
						" WHERE 1=1 ";

		sql += " AND " + SQLUtil.gerarStringIn("programa.id_programa", idPrograma) ;
		sql += " AND ies.id_instituicao_ensino = :idInstituicaoEnsino ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
		
		return ((BigDecimal)q.getSingleResult()).longValue();
	}
	
	
	/**
	 * 
	 * 
	 * 
	 * @param idPessoa
	 * @param idPrograma
	 * @return
	 */
	public List<DocenteRelacionamentoCategoria> buscaDocentesComProgramaInstituicaoVigentes(Long idPessoa, Long idPrograma) {
		
		String sql = 		
		" SELECT DISTINCT docente_categoria.id_docente_categoria, " +
		" docente_categoria.QT_CARGA_HORARIA_SEM, " + 
		" categoria_docente.nm_categoria_docente,  " +
		" programa.id_programa,  " +
		" programa.nm_programa,  " +
		" programa.CD_PROGRAMA_PPG,  " +
		" docente.id_docente,  " +
		" docente.dh_ultima_importacao, " + 
		" rel_pessoa.id_relacionamento,  " +
		" papel.id_papel_pessoa,  " +
		" pessoa.id_pessoa,  " +
		" pessoa.nm_pessoa,  " +
		" ies.sg_instituicao_ensino, " +
		" pessoaIes.nm_pessoa as nmPessoaIes, " + 
		" vinculo_emprego.id_vinculo_emprego, " + 
		" vinculo_emprego.dt_admissao,  " +
		" vinculo_emprego.dt_desligamento, " +
		" vinculo_emprego.CD_CARGA_HORARIA, " + 
		" prog_ies.id_programa_instituicao_ensino, " +
		" docente_categoria.dt_inicio, " +
		" docente_categoria.dt_fim " +
		"  " +
		" FROM   ppg_online.docente docente  " +
		" inner join ppg_online.docente_categoria docente_categoria   ON ( docente_categoria.id_docente_categoria = " + 
		"   ( " +
		"      SELECT Max( maior_docente_cat.id_docente_categoria) AS maior_id_categoria " + 
		"      FROM   ppg_online.docente_categoria maior_docente_cat  " +
		"      WHERE  maior_docente_cat.id_docente =   docente.id_docente AND maior_docente_cat.ID_CATEGORIA_DOCENTE = :PERMANENTE  " +
		"      AND maior_docente_cat.dt_inicio =   (SELECT     Max(dc.dt_inicio) maior_data " + 
		"                                           FROM  ppg_online.docente_categoria dc  " +
		"                                           WHERE  dc.id_docente =   docente.id_docente AND dc.ID_CATEGORIA_DOCENTE = :PERMANENTE  " +
		"                                           GROUP  BY   dc.id_docente " +
		"                                           )  " +
		"     GROUP  BY maior_docente_cat.id_docente " +
		"   )  " +
		" )  " +
		" inner join ppg_online.categoria_docente categoria_docente  ON categoria_docente.id_categoria_docente =   docente_categoria.id_categoria_docente " + 
		" join ppg_gestao.programa_instituicao_ensino prog_ies  ON prog_ies.id_programa_instituicao_ensino =  docente.id_programa_instituicao_ensino  " +
		" join ppg_gestao.programa_ppg programa   ON programa.id_programa = prog_ies.id_programa     " +
		" join corporativo.instituicao_ensino ies     ON ies.id_instituicao_ensino = prog_ies.id_instituicao_ensino " +
		" join corporativo.pessoa pessoaIes on pessoaIes.id_pessoa = ies.id_instituicao_ensino " + 
		" join corporativo.relacionamento_pessoa rel_pessoa    ON rel_pessoa.id_relacionamento = docente.id_relacionamento " + 
		" join corporativo.relacionamento_ocorrencia rel_ocorrencia    ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento " + 
		" join corporativo.papel_pessoa papel   ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel  " +
		" join corporativo.pessoa pessoa     ON pessoa.id_pessoa = papel.id_pessoa  " +
		
		" left join corporativo.vinculo_emprego vinculo_emprego ON ( " +
		"	vinculo_emprego.id_relacionamento = rel_pessoa.id_relacionamento " +
		"	AND vinculo_emprego.id_programa_snpg = programa.id_programa " +
		" ) " +
		
		" WHERE pessoa.id_pessoa = :idPessoa " +
		" AND programa.id_programa <> :idPrograma " +
		" AND categoria_docente.ID_CATEGORIA_DOCENTE = :PERMANENTE " +
		" ORDER  BY docente_categoria.dt_inicio desc ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("PERMANENTE", CategoriaDocente.PERMANENTE);
		

		List<DocenteRelacionamentoCategoria> relCatProgramas = new ArrayList<DocenteRelacionamentoCategoria>();
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		for(Object[] obj: resultados){
			int i = 0;
			
			DocenteRelacionamentoCategoria drc = new DocenteRelacionamentoCategoria();
			drc.setCategoriaDocente(new CategoriaDocente());
			drc.setDocente(new Docente());
			drc.getDocente().setVinculoAtual(new VinculoEmprego());
			drc.getDocente().setPapelPessoa(new PapelPessoa());
			drc.getDocente().getPapelPessoa().setPessoa(new PessoaFisica());
			drc.getDocente().getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
			drc.getDocente().getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
			drc.getDocente().setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
			drc.getDocente().getProgramaInstituicaoEnsino().setPrograma(new Programa());
			
			drc.setId(((BigDecimal)obj[i++]).longValue());
			drc.setCargaHorariaSemanal( ((BigDecimal) obj[i++]).intValue() );
			drc.getCategoriaDocente().setDenominacao((String)obj[i++]);
			
			//Programa
			drc.getDocente().getProgramaInstituicaoEnsino().getPrograma().setId(((BigDecimal)obj[i++]).longValue());
			drc.getDocente().getProgramaInstituicaoEnsino().getPrograma().setNome((String)obj[i++]);
			drc.getDocente().getProgramaInstituicaoEnsino().getPrograma().setCodigo((String)obj[i++]);
			
			//Docente e Papel Pessoa
			drc.getDocente().setId(((BigDecimal)obj[i++]).longValue());
			drc.getDocente().setDataUltimaImportacao((Date)obj[i++]);
			drc.getDocente().getRelacionamentoPessoa().setId(((BigDecimal)obj[i++]).longValue());
			drc.getDocente().getPapelPessoa().setId(((BigDecimal)obj[i++]).longValue());
			
			//Pessoa do Docente
			drc.getDocente().getPessoa().setId(((BigDecimal)obj[i++]).longValue());
			drc.getDocente().getPessoa().setNmPessoa((String)obj[i++]);
			
			//Instituicao
			drc.getDocente().getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
			drc.getDocente().getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa((String)obj[i++]);
			
			//Vinculo do Docente
			drc.getDocente().getVinculoAtual().setId(parseLong(obj[i++]));
			drc.getDocente().getVinculoAtual().setDataInicio(parseDate(obj[i++]));
			drc.getDocente().getVinculoAtual().setDataFim(parseDate(obj[i++]));
			drc.getDocente().getVinculoAtual().setCargaHorariaSemanal(parseString(obj[i++]));
			
			drc.getDocente().getProgramaInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());
			
			drc.setDtInicio(((Date)obj[i++]));
			drc.setDtFim(((Date)obj[i++]));
			
			relCatProgramas.add(drc);
		}
		
		return relCatProgramas;		
		
	}
	
	
	/**
	 * Recupera os {@link DocenteRelacionamentoCategoria} baseado na categoria do 
	 * programa de pós-graduação
	 * 
	 * @param idPrograma
	 * @param idDocente
	 * @param idCategoriaDocente
	 * @param idInstituicaoEnsino
	 * @return
	 */
	public LinkedHashMap<Long, ArrayList<DocenteRelacionamentoCategoria>> findByProgramaCategoria(long idPrograma, long idIesConsulta, int ano){

		String sql  = " SELECT DISTINCT(docente_rel_categoria.id_docente_categoria), " +
					  "	programa.id_programa,  programa.NM_PROGRAMA, " +
					  " pessoa_ies.id_pessoa AS id_pessoa_ies, pessoa_ies.nm_pessoa AS nome_pessoa_ies, " +
					  " ies.sg_instituicao_ensino, " +
					  " docente.id_docente, " +
					  " rel_pessoa.id_relacionamento, " +
					  " papel_pessoa.id_papel_pessoa, " +
					  " pessoa.id_pessoa, pessoa.nm_pessoa, " +
					  " categoria_docente.nm_categoria_docente, " +
					  " grau.id_grau_academico, " +
					  " grau.nm_grau_academico " +
					
						" FROM ppg_online.docente docente " +  					

						" inner join ppg_online.docente_categoria docente_rel_categoria on (docente_rel_categoria.id_docente_categoria = ( " +
						"          select max(maior_docente_cat.id_docente_categoria) as maior_id_categoria " +
						"          from ppg_online.docente_categoria maior_docente_cat " +
						"          where maior_docente_cat.id_docente = docente.id_docente " +
						"          and maior_docente_cat.dt_inicio = ( " +
						"            select max(dc.dt_inicio) maior_data " +
						"            from ppg_online.docente_categoria dc " +
						"            where (extract(YEAR from dc.dt_inicio) <= :ano) " +
						"            AND (  dc.dt_Fim IS NULL " +
						"					OR EXTRACT(YEAR FROM dc.dt_Fim) >= :ano " +
						"		          )                                                       " +
						"            and dc.id_docente = docente.id_docente " +
						"            group by dc.id_docente " +
						"          ) " +
						"          group by maior_docente_cat.id_docente " +
						"          ) " +
						") " +
						"INNER JOIN ppg_online.categoria_docente categoria_docente ON categoria_docente.id_categoria_docente = docente_rel_categoria.id_categoria_docente " +
					  
					  
					  
					  
					  " JOIN PPG_GESTAO.programa_instituicao_ensino programa_ies ON (programa_ies.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino) " +
					  " JOIN PPG_GESTAO.programa_ppg programa ON (programa.id_programa = programa_ies.id_programa) " +
					  " JOIN CORPORATIVO.instituicao_ensino ies ON (programa_ies.id_instituicao_ensino = ies.id_instituicao_ensino) " +
					  " JOIN CORPORATIVO.pessoa pessoa_ies ON (pessoa_ies.id_pessoa = ies.id_instituicao_ensino) " +
					  " JOIN CORPORATIVO.relacionamento_pessoa rel_pessoa ON (docente.id_relacionamento = rel_pessoa.id_relacionamento ) " +
					  " JOIN CORPORATIVO.relacionamento_ocorrencia rel_ocorrencia ON (rel_pessoa.id_relacionamento = rel_ocorrencia.id_relacionamento) " +
					  " JOIN corporativo.papel_pessoa papel_pessoa ON (papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel) " +
					  " JOIN CORPORATIVO.pessoa pessoa ON (pessoa.id_pessoa = papel_pessoa.id_pessoa) " +
					  
					  " LEFT JOIN ( " +
					  "       SELECT titulo_pessoa.id_pessoa_fisica AS id_pessoa_fisica, MAX(titulo_pessoa.id_titulo_pessoa) AS max_id_titulo " +
					  "       FROM corporativo.titulo_pessoa titulo_pessoa " +
					  "       GROUP BY titulo_pessoa.id_pessoa_fisica " +
					  "     ) titulacao ON (titulacao.id_pessoa_fisica = pessoa.id_pessoa) " +
					      
					  " LEFT JOIN corporativo.titulo_pessoa titulo_pessoa_docente ON (titulacao.max_id_titulo = titulo_pessoa_docente.id_titulo_pessoa) " +
					  " LEFT JOIN corporativo.grau_academico grau ON grau.id_grau_academico = titulo_pessoa_docente.id_grau_academico " +
					  
					  " WHERE programa.id_programa = :idPrograma ";
		
		
		if(idIesConsulta > 0) {
			sql += " AND ies.id_instituicao_ensino = :idIes ";
		}
		
		sql += " ORDER BY pessoa_ies.nm_pessoa, pessoa.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		q.setParameter("idPrograma", idPrograma);
		
		
		if(idIesConsulta > 0) {
			q.setParameter("idIes", idIesConsulta);
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		
		LinkedHashMap<Long, ArrayList<DocenteRelacionamentoCategoria>> result = new LinkedHashMap<Long, ArrayList<DocenteRelacionamentoCategoria>>();
		for(Object[] obj: resultados){
			int i = 0;
			
			DocenteRelacionamentoCategoria docenteRelCat = new DocenteRelacionamentoCategoria();
			docenteRelCat.setDocente(new Docente());
			docenteRelCat.setCategoriaDocente(new CategoriaDocente());
			docenteRelCat.getDocente().setGrauAcademico(new GrauAcademico());;
			docenteRelCat.getDocente().setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
			
			docenteRelCat.setId(((BigDecimal)obj[i++]).longValue());

			//Programa e Instituicao de Ensino
			docenteRelCat.getDocente().getProgramaInstituicaoEnsino().getPrograma().setId(((BigDecimal)obj[i++]).longValue());
			docenteRelCat.getDocente().getProgramaInstituicaoEnsino().getPrograma().setNome((String)obj[i++]);
			docenteRelCat.getDocente().getProgramaInstituicaoEnsino().getInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());
			docenteRelCat.getDocente().getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa((String)obj[i++]);
			docenteRelCat.getDocente().getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
			
			//Docente e Pessoa do Docente
			docenteRelCat.getDocente().setId(((BigDecimal)obj[i++]).longValue());
			docenteRelCat.getDocente().getRelacionamentoPessoa().setId(((BigDecimal)obj[i++]).longValue());
			
			docenteRelCat.getDocente().getPapelPessoa().setId(((BigDecimal)obj[i++]).longValue());
			docenteRelCat.getDocente().getPapelPessoa().getPessoa().setId(((BigDecimal)obj[i++]).longValue());
			docenteRelCat.getDocente().getPapelPessoa().getPessoa().setNmPessoa((String)obj[i++]);
			
			//Categoria e Nível
			docenteRelCat.getCategoriaDocente().setDenominacao((String)obj[i++]);
			docenteRelCat.getDocente().getGrauAcademico().setId(parseLong(obj[i++]));
			docenteRelCat.getDocente().getGrauAcademico().setNome((String)obj[i++]);
			
			Long idIes = docenteRelCat.getDocente().getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId();
			
			if(!result.containsKey(idIes))
				result.put(idIes, new ArrayList<DocenteRelacionamentoCategoria>());
			
			boolean existe = false;
			for(DocenteRelacionamentoCategoria drc : result.get(idIes)){
				if(drc.getId() == docenteRelCat.getId()){
					existe = true;
					break;
				}
			}
			
			if(!existe)
				result.get(idIes).add(docenteRelCat);
		}
		
		return result;
	}
	
	/**
	 * Verifica se há duplicidade nos registros do docente
	 * 
	 * @param idDocente
	 * @return
	 */
	public boolean existeDuplicidade(long idDocente){
		String sql = "SELECT count(drc.id_docente_categoria) "
				+ " FROM ppg_online.docente_categoria drc "
				+ " WHERE drc.id_docente = :idDocente "
				+ " AND drc.dt_fim IS NULL ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idDocente", idDocente);
		
		long count = ((BigDecimal) q.getSingleResult()).longValue();
		
		return count > 1;
	}
	
	/**
	 * 
	 * Retorna as categorias do docente de acordo com um ano específico
	 * 
	 * @param idDocente
	 * @param ano
	 * @return
	 */
	public List<DocenteRelacionamentoCategoria> findByDocenteAno(long idDocente, int ano, boolean trazerAnosAnteriores){
		
		List<DocenteRelacionamentoCategoria> categorias = new ArrayList<DocenteRelacionamentoCategoria>();
		
		HashMap<Long, List<DocenteRelacionamentoCategoria>> map = findByDocenteAno(Arrays.asList(idDocente), ano, trazerAnosAnteriores);
		if(map.containsKey(idDocente))
			categorias = map.get(idDocente);
		
		return categorias;
	}

	/**
	 * Busca as categorias de um docente baseado no ano
	 * @param idsDocentes
	 * @param ano
	 * @return
	 */
	public HashMap<Long, List<DocenteRelacionamentoCategoria>> findByDocenteAno(Collection<Long> idsDocentes, int ano, boolean trazerAnosAnteriores) {
		
		String sql = 	" SELECT DISTINCT docente_categoria.id_docente, " +
						" docente_categoria.id_docente_categoria, docente_categoria.QT_CARGA_HORARIA_SEM, " +
						" docente_categoria.dt_inicio, docente_categoria.dt_fim, " +
						" categoria_docente.id_categoria_docente, categoria_docente.nm_categoria_docente " +
						
						" FROM ppg_online.docente_categoria docente_categoria " +
						" JOIN ppg_online.categoria_docente categoria_docente ON categoria_docente.id_categoria_docente = docente_categoria.id_categoria_docente " +
						" WHERE " + SQLUtil.gerarStringIn("docente_categoria.id_docente", idsDocentes);
		
		if(ano > 0){
			sql += 	" AND EXTRACT(YEAR FROM docente_categoria.dt_inicio) <= :ano " +
					" AND ( " +
					"	docente_categoria.dt_fim IS NULL " +
					"	OR EXTRACT(YEAR FROM docente_categoria.dt_fim) >= :ano " +
					(trazerAnosAnteriores ? " OR EXTRACT(YEAR FROM docente_categoria.dt_fim) < :ano " : "") +
					" ) ";
		}
		
		sql += " ORDER BY docente_categoria.id_docente, docente_categoria.dt_inicio ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		if(ano > 0)
			q.setParameter("ano", ano);
		
		HashMap<Long, List<DocenteRelacionamentoCategoria>> map =  new HashMap<Long, List<DocenteRelacionamentoCategoria>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			long idDocente = ((BigDecimal)obj[i++]).longValue();
			if(!map.containsKey(idDocente))
				map.put(idDocente, new ArrayList<DocenteRelacionamentoCategoria>());
			
			DocenteRelacionamentoCategoria drc =  new DocenteRelacionamentoCategoria();
			drc.setId(((BigDecimal)obj[i++]).longValue());
			drc.setCargaHorariaSemanal(((BigDecimal)obj[i++]).intValue());
			drc.setDtInicio((Date)obj[i++]);
			drc.setDtFim((Date)obj[i++]);
			drc.setCategoriaDocente(new CategoriaDocente(((BigDecimal)obj[i++]).longValue()));
			drc.getCategoriaDocente().setDenominacao((String)obj[i++]);
			drc.setDocente(new Docente(idDocente));
			
			map.get(idDocente).add(drc);
		}
		
		return map;
	}
	
	/**
	 * Preenche as categorias dos docentes
	 * @param docentes
	 * @param ano
	 */
	public void fillCategorias(List<Docente> docentes, int ano, boolean trazerAnteriores) {
		HashMap<Long, List<DocenteRelacionamentoCategoria>> map = findByDocenteAno(SucupiraUtil.getIdsObjetos(docentes), ano, trazerAnteriores);
		for(Docente d : docentes)
			d.setCategorias(map.get(d.getId()));
	}
	
	public List<Long> findAtivosByPrograma(long idPrograma) {
		
		List<Long> idDocentes = new ArrayList<Long>();
		
		String sql = " SELECT categoria.ID_DOCENTE_CATEGORIA " +
					" FROM ppg_online.docente_categoria categoria " +
					" JOIN ppg_online.docente docente ON categoria.id_docente=docente.id_docente " +
					" JOIN ppg_gestao.programa_instituicao_ensino pies ON docente.id_programa_instituicao_ensino=pies.ID_PROGRAMA_INSTITUICAO_ENSINO " +
					" JOIN corporativo.relacionamento_pessoa relpessoa ON docente.id_relacionamento=relpessoa.id_relacionamento " +
					" JOIN corporativo.papel_pessoa papelpessoa ON relpessoa.id_sub_papel = papelpessoa.id_papel_pessoa " +
					" JOIN corporativo.pessoa pessoa ON papelpessoa.id_pessoa=pessoa.id_pessoa " +
					" LEFT JOIN corporativo.vinculo_emprego vinculo ON (vinculo.id_relacionamento = relpessoa.id_relacionamento AND vinculo.id_programa_snpg = pies.id_programa) " +
					" WHERE categoria.dt_Fim IS NULL " +
					" AND pies.ID_PROGRAMA = :idPrograma ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
				
		@SuppressWarnings("unchecked")
		List<Long> lista = q.getResultList();
		for(Object obj : lista){
			Long idDocente = parseLong(obj);
			idDocentes.add(idDocente);
		}
		
		return idDocentes;
	}
	
}
