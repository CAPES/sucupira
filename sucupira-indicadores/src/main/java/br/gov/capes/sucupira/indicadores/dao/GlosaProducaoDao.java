package br.gov.capes.sucupira.indicadores.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.indicadores.dominio.HistoricoGlosaProducao;
import br.gov.capes.sucupira.indicadores.dominio.ProducaoAmbigua;
import br.gov.capes.sucupira.indicadores.dominio.RelatorioGlosa;
import br.gov.capes.sucupira.indicadores.dominio.SituacaoGlosa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducaoSemelhante;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;

/**
 * Responsável realizar as consultas que diz respeito das glosas de produções.
 *
 * @author Thalisson Muriel / Alysson Lima
 *
 */
public class GlosaProducaoDao extends GenericDao{
	
	/**
	 * Responsável por realizar uma consulta geral de produções glosadas.
	 * 
	 * @param idPrograma
	 * @param idEvento
	 * @param idTipoProducao
	 * @param idSubtipoProducao
	 * @param paginacao
	 * @return
	 */
	public List<?> findGeral(Long idPrograma, Long idEvento, Long idTipoProducao, Long idSubtipoProducao, PaginacaoListagem paginacao){
		return null;
	}
	
	/**
	 * Responsável por realizar uma consulta de produção intelectual à ser usada na listagem de glosa e estorno.
	 * 
	 * @param idArea
	 * @param idInstituicao
	 * @param idPrograma
	 * @param idTipo
	 * @param idSubtipo
	 * @param titulo
	 * @param anos
	 * @param paginacao
	 * @return
	 */
public List<ProducaoAmbigua> findProducoesSemAmbiguas(List<Long> idsArea, Long idInstituicao, Long idPrograma, Long idTipo, Long idSubtipo, String titulo, List<Integer> anos, PaginacaoListagem paginacao) {
	
		String select = 
				" SELECT DISTINCT (producao.ID_ADD_PRODUCAO_INTELECTUAL), producao.NM_PRODUCAO, producao.id_tipo_producao, producao.NM_TIPO_PRODUCAO, " +
				" producao.id_subtipo_producao, producao.NM_SUBTIPO_PRODUCAO, producao.dt_producao, producao.in_glosa, programa.ID_ADD_FOTO_PROGRAMA, " +
				" programa.ID_PROGRAMA, programa.NM_PROGRAMA ";
		
		String sql = 				
				" FROM PPG_COLETA.ADD_PRODUCAO_INTELECTUAL producao " +
				" JOIN PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT programa ON programa.ID_ADD_FOTO_PROGRAMA = producao.ID_ADD_FOTO_PROGRAMA " +
				" WHERE producao.ID_ADD_PRODUCAO_INTELECTUAL NOT IN " +
				" 	(  " +
				"		SELECT p.ID_ADD_PRODUCAO_INTELECTUAL " +
				"		FROM PPG_COLETA.ADD_PRODUCAO_INTELECTUAL p  " +
				"		JOIN PPG_COLETA.ADD_PRODUCAO_SEMELHANTE ps ON (p.ID_ADD_PRODUCAO_INTELECTUAL = ps.ID_ADD_PRODUCAO_INTELECTUAL  OR p.ID_ADD_PRODUCAO_INTELECTUAL = ps.ID_PRODUCAO_SEMELHANTE)  " +
				"		JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL p2 ON ((p.ID_ADD_PRODUCAO_INTELECTUAL = ps.ID_ADD_PRODUCAO_INTELECTUAL AND p2.ID_ADD_PRODUCAO_INTELECTUAL = ps.ID_PRODUCAO_SEMELHANTE) " +
				"			 OR  (p.ID_ADD_PRODUCAO_INTELECTUAL = ps.ID_PRODUCAO_SEMELHANTE AND p2.ID_ADD_PRODUCAO_INTELECTUAL = ps.ID_ADD_PRODUCAO_INTELECTUAL))  " +
				"		JOIN PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT programa ON programa.ID_ADD_FOTO_PROGRAMA = p.ID_ADD_FOTO_PROGRAMA  " +
				"		JOIN PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT programa2 ON programa2.ID_ADD_FOTO_PROGRAMA = p2.ID_ADD_FOTO_PROGRAMA  " +
				"		WHERE programa.TP_SITUACAO = :homologada	" +
				"		AND programa.id_programa = :idPrograma " +
				"		AND programa2.id_programa = :idPrograma " +
				"		AND  " + SQLUtil.gerarStringIn("programa.ID_AREA_AVALIACAO", idsArea)  +
				"		AND  " + SQLUtil.gerarStringIn("EXTRACT(YEAR FROM p.dt_producao)", anos) +
				"	) " +
				" AND programa.TP_SITUACAO = :homologada " +
				" AND programa.id_programa = :idPrograma " +
				" AND  " + SQLUtil.gerarStringIn("programa.ID_AREA_AVALIACAO", idsArea)  +
				" AND  " + SQLUtil.gerarStringIn("EXTRACT(YEAR FROM producao.dt_producao)", anos);			
				
				
								
		if(ValidatorUtil.isNotEmpty(idTipo))
			sql += " AND producao.ID_TIPO_PRODUCAO = :idTipo ";
		
		if (!ValidatorUtil.isEmpty(idSubtipo))
			sql += " AND producao.ID_SUBTIPO_PRODUCAO = :idSubtipo ";
		
		if(!ValidatorUtil.isEmpty(titulo))
			sql += " AND UPPER(producao.NM_PRODUCAO) LIKE :titulo ";
		
		
		String order= " ORDER BY producao.NM_PRODUCAO  ASC ";
								
		Query q = getEntityManager().createNativeQuery(select + sql + order);		
		q.setParameter("homologada", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		q.setParameter("idPrograma", idPrograma);
		
		if (!ValidatorUtil.isEmpty(idTipo))
			q.setParameter("idTipo", idTipo);

		if (!ValidatorUtil.isEmpty(idSubtipo))
			q.setParameter("idSubtipo", idSubtipo);
		
		if(!ValidatorUtil.isEmpty(titulo))
			q.setParameter("titulo", "%"+titulo.toUpperCase().trim()+"%");
							
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT producao.ID_ADD_PRODUCAO_INTELECTUAL) " + sql);
			count.setParameter("homologada", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());			
			count.setParameter("idPrograma", idPrograma);
			
			if (!ValidatorUtil.isEmpty(idTipo))
				count.setParameter("idTipo", idTipo);

			if (!ValidatorUtil.isEmpty(idSubtipo))
				count.setParameter("idSubtipo", idSubtipo);
			
			if(!ValidatorUtil.isEmpty(titulo))
				count.setParameter("titulo", "%"+titulo.toUpperCase().trim()+"%");
									
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
				
		List<ProducaoAmbigua> mapaProducoes = new ArrayList<ProducaoAmbigua>(); 

		for (Object[] obj : lista){
			int i = 0;
			
			AddProducao p = new AddProducao(((BigDecimal) obj[i++]).longValue());			
			p.setNome((String) obj[i++]);
			p.setIdTipoProducao(parseLong(obj[i++]));
			p.setTipoProducao((String) obj[i++]);
			p.setIdSubtipoProducao(parseLong(obj[i++]));
			p.setSubtipoProducao((String) obj[i++]);
			p.setDataProducao(parseDate(obj[i++]));
			
			boolean g = ((BigDecimal) obj[i++]).intValue() == 0 ? false : true;
			p.setGlosa(g);
			AddPrograma foto = new AddPrograma(((BigDecimal) obj[i++]).longValue());
			long programa = ((BigDecimal) obj[i++]).longValue();			
			foto.setIdPrograma(programa);
			foto.setNomePrograma(parseString(obj[i++]));
			p.setAddPrograma(foto);
			ProducaoAmbigua pa = new ProducaoAmbigua(p);
			pa.setVerificado(p.isGlosa());
						
			mapaProducoes.add(pa);
		}
		
		return mapaProducoes;
	}

	public List<ProducaoAmbigua> findProducoesEstornar(List<Long> idsArea, Long idInstituicao, Long idPrograma, Long idTipo, Long idSubtipo, String titulo, List<Integer> anos, PaginacaoListagem paginacao) {
		
		String select =
				" SELECT DISTINCT (p.ID_ADD_PRODUCAO_INTELECTUAL), p.NM_PRODUCAO, p.id_tipo_producao, p.NM_TIPO_PRODUCAO, " +
				" p.id_subtipo_producao, p.NM_SUBTIPO_PRODUCAO, p.dt_producao, p.in_glosa, programa.ID_ADD_FOTO_PROGRAMA, " +
				" programa.ID_PROGRAMA, programa.NM_PROGRAMA ";
		
		String sql = 
				" FROM PPG_COLETA.ADD_PRODUCAO_INTELECTUAL p " +
				" JOIN PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT programa ON programa.ID_ADD_FOTO_PROGRAMA = p.ID_ADD_FOTO_PROGRAMA  " +				
				" WHERE programa.TP_SITUACAO = :homologada " +
				" AND programa.id_programa = :idPrograma " +
				" AND p.IN_GLOSA = :glosa " +
				" AND " + SQLUtil.gerarStringIn("programa.ID_AREA_AVALIACAO", idsArea) +
				" AND " + SQLUtil.gerarStringIn("EXTRACT(YEAR FROM p.dt_producao)", anos);
				
		
		if(ValidatorUtil.isNotEmpty(idTipo))
			sql += " AND p.ID_TIPO_PRODUCAO = :idTipo ";
		
		if (!ValidatorUtil.isEmpty(idSubtipo))
			sql += " AND p.ID_SUBTIPO_PRODUCAO = :idSubtipo ";
		
		if(!ValidatorUtil.isEmpty(titulo))
			sql += " AND UPPER(p.NM_PRODUCAO) LIKE :titulo ";
				
		String order= " ORDER BY p.NM_PRODUCAO  ASC ";
								
		Query q = getEntityManager().createNativeQuery(select + sql + order);		
		q.setParameter("homologada", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("glosa", Boolean.TRUE);
		
		if (!ValidatorUtil.isEmpty(idTipo))
			q.setParameter("idTipo", idTipo);

		if (!ValidatorUtil.isEmpty(idSubtipo))
			q.setParameter("idSubtipo", idSubtipo);
		
		if(!ValidatorUtil.isEmpty(titulo))
			q.setParameter("titulo", "%"+titulo.toUpperCase().trim()+"%");
						
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT p.ID_ADD_PRODUCAO_INTELECTUAL) " + sql);
			count.setParameter("homologada", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());				
			count.setParameter("idPrograma", idPrograma);
			count.setParameter("glosa", Boolean.TRUE);
			
			if (!ValidatorUtil.isEmpty(idTipo))
				count.setParameter("idTipo", idTipo);

			if (!ValidatorUtil.isEmpty(idSubtipo))
				count.setParameter("idSubtipo", idSubtipo);
			
			if(!ValidatorUtil.isEmpty(titulo))
				count.setParameter("titulo", "%"+titulo.toUpperCase().trim()+"%");
						
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
				
		List<ProducaoAmbigua> mapaProducoes = new ArrayList<ProducaoAmbigua>(); 

		for (Object[] obj : lista){
			int i = 0;
			
			AddProducao p = new AddProducao(((BigDecimal) obj[i++]).longValue());			
			p.setNome((String) obj[i++]);
			p.setIdTipoProducao(parseLong(obj[i++]));
			p.setTipoProducao((String) obj[i++]);
			p.setIdSubtipoProducao(parseLong(obj[i++]));
			p.setSubtipoProducao((String) obj[i++]);
			p.setDataProducao(parseDate(obj[i++]));
			
			boolean g = ((BigDecimal) obj[i++]).intValue() == 0 ? false : true;
			p.setGlosa(g);
			AddPrograma foto = new AddPrograma(((BigDecimal) obj[i++]).longValue());
			long programa = ((BigDecimal) obj[i++]).longValue();			
			foto.setIdPrograma(programa);
			foto.setNomePrograma(parseString(obj[i++]));
			p.setAddPrograma(foto);
						
			ProducaoAmbigua pa = new ProducaoAmbigua(p);
			pa.setSelecionado(false);

			mapaProducoes.add(pa);			
		}
		
		return mapaProducoes;
	}


public List<AddProducaoSemelhante> findProducoesAmbiguas(List<Long> idsArea, Long idInstituicao, Long idPrograma, Long idTipo, Long idSubtipo, String titulo, List<Integer> anos) {
			
		String select = " SELECT Distinct ps.ID_ADD_PRODUCAO_SEMELHANTE, prod.ID_ADD_PRODUCAO_INTELECTUAL, prod.NM_PRODUCAO, prod.id_tipo_producao , prod.NM_TIPO_PRODUCAO, prod.id_subtipo_producao, prod.NM_SUBTIPO_PRODUCAO, prod.dt_producao, prod.in_glosa, " +
				" prog.ID_ADD_FOTO_PROGRAMA,  prog.ID_PROGRAMA, prog.NM_PROGRAMA, " +
				" prodS.ID_ADD_PRODUCAO_INTELECTUAL as idSemelhante, prodS.NM_PRODUCAO as nomeSemelhante, prodS.id_tipo_producao as idTipoSemelhante, prodS.NM_TIPO_PRODUCAO as nmTipoSemelhante, prodS.id_subtipo_producao as idSubTipoSemelhante, " +
				" prodS.NM_SUBTIPO_PRODUCAO as nmSubTipoSemelhante, prodS.dt_producao as dtSemelhante, prodS.in_glosa as inGlosaSemelhante, " +
				" progSemelhante.ID_ADD_FOTO_PROGRAMA as idAddProgramaSemelhante,  progSemelhante.ID_PROGRAMA as idProgramasemelhante, progSemelhante.NM_PROGRAMA as nmProgramaSemelhante  ";
		
		String sql = 
				" FROM PPG_COLETA.ADD_PRODUCAO_SEMELHANTE ps " +
				" JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL prod ON prod.ID_ADD_PRODUCAO_INTELECTUAL = ps.ID_ADD_PRODUCAO_INTELECTUAL " +
				" JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL prodS ON prodS.ID_ADD_PRODUCAO_INTELECTUAL = ps.ID_PRODUCAO_SEMELHANTE " +
				" JOIN PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT prog ON prog.ID_ADD_FOTO_PROGRAMA = prod.ID_ADD_FOTO_PROGRAMA " +
				" JOIN PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT progSemelhante ON progSemelhante.ID_ADD_FOTO_PROGRAMA = prodS.ID_ADD_FOTO_PROGRAMA " +				
				" WHERE prog.id_programa = :idPrograma " +								 
				" AND prod.ID_TIPO_PRODUCAO = prodS.ID_TIPO_PRODUCAO " +
				" AND prod.ID_SUBTIPO_PRODUCAO = prodS.ID_SUBTIPO_PRODUCAO " +
				" AND prog.ID_PROGRAMA = progSemelhante.ID_PROGRAMA " +
				" AND prog.TP_SITUACAO = :homologada " +
				" AND progSemelhante.TP_SITUACAO = :homologada " +
				" AND " + SQLUtil.gerarStringIn("prog.ID_AREA_AVALIACAO", idsArea) +
				" AND " + SQLUtil.gerarStringIn("EXTRACT(YEAR FROM prod.dt_producao)", anos) +	
				" AND " + SQLUtil.gerarStringIn("EXTRACT(YEAR FROM prodS.dt_producao)", anos);					
				 
		
		if(ValidatorUtil.isNotEmpty(idTipo))
			sql += " AND prod.ID_TIPO_PRODUCAO = :idTipo ";
		
		if (!ValidatorUtil.isEmpty(idSubtipo))
			sql += " AND prod.ID_SUBTIPO_PRODUCAO = :idSubtipo ";
		
		if(!ValidatorUtil.isEmpty(titulo))
			sql += " AND UPPER(prod.NM_PRODUCAO) LIKE :titulo ";
										
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("homologada", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		if (!ValidatorUtil.isEmpty(idTipo))
			q.setParameter("idTipo", idTipo);

		if (!ValidatorUtil.isEmpty(idSubtipo))
			q.setParameter("idSubtipo", idSubtipo);
		
		if(!ValidatorUtil.isEmpty(titulo))
			q.setParameter("titulo", "%"+titulo.toUpperCase().trim()+"%");
												
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
				
		List<AddProducaoSemelhante> producoes = new ArrayList<AddProducaoSemelhante>(); 
		
		for (Object[] obj : lista){
			int i = 0;
			
			AddProducaoSemelhante aps = new AddProducaoSemelhante(((BigDecimal) obj[i++]).longValue());
			
			AddProducao p = new AddProducao(((BigDecimal) obj[i++]).longValue());			
			p.setNome((String) obj[i++]);
			p.setIdTipoProducao(parseLong(obj[i++]));
			p.setTipoProducao((String) obj[i++]);
			p.setIdSubtipoProducao(parseLong(obj[i++]));
			p.setSubtipoProducao((String) obj[i++]);
			p.setDataProducao(parseDate(obj[i++]));
			
			boolean g = ((BigDecimal) obj[i++]).intValue() == 0 ? false : true;
			p.setGlosa(g);
			AddPrograma foto = new AddPrograma(((BigDecimal) obj[i++]).longValue());
			long programa = ((BigDecimal) obj[i++]).longValue();			
			foto.setIdPrograma(programa);
			foto.setNomePrograma(parseString(obj[i++]));
			p.setAddPrograma(foto);
			
			//Produção Semelhante
			AddProducao ps = new AddProducao(((BigDecimal) obj[i++]).longValue());			
			ps.setNome((String) obj[i++]);
			ps.setIdTipoProducao(parseLong(obj[i++]));
			ps.setTipoProducao((String) obj[i++]);
			ps.setIdSubtipoProducao(parseLong(obj[i++]));
			ps.setSubtipoProducao((String) obj[i++]);
			ps.setDataProducao(parseDate(obj[i++]));
			
			boolean gS = ((BigDecimal) obj[i++]).intValue() == 0 ? false : true;
			ps.setGlosa(gS);
			AddPrograma fotoS = new AddPrograma(((BigDecimal) obj[i++]).longValue());
			long programaS = ((BigDecimal) obj[i++]).longValue();			
			fotoS.setIdPrograma(programaS);
			fotoS.setNomePrograma(parseString(obj[i++]));
			ps.setAddPrograma(fotoS);
					
			aps.setProducao(p);
			aps.setProducaoSemelhante(ps);
			producoes.add(aps);
									
		}
		
		return producoes;
	}
	

	/**
	 * Busca os ids das produções ambíguas a uma produção em todos os programas
	 * 
	 * @param idAddProducao
	 * @return
	 */
	public List<Long> findIdsProducoesAmbiguas(List<Long> idsAmbiguas){
		
		String sql =
				" SELECT  ps.ID_ADD_PRODUCAO_INTELECTUAL, ps.ID_PRODUCAO_SEMELHANTE " +
				" FROM PPG_COLETA.ADD_PRODUCAO_SEMELHANTE ps " +
				" WHERE ( " + SQLUtil.gerarStringIn("ps.ID_ADD_PRODUCAO_INTELECTUAL", idsAmbiguas)  +
				"		 OR " + SQLUtil.gerarStringIn("ps.ID_PRODUCAO_SEMELHANTE", idsAmbiguas) +" ) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
				
		 List<Object[]> lista = q.getResultList();
		 List<Long> ids = new ArrayList<Long>();
		
		 for (Object[] obj : lista){			 
			 int i = 0;
			 
			 Long producao = parseLong(obj[i++]);
			 Long producaoSemelhante = parseLong(obj[i++]);
			 
			 if(!ids.contains(producao) && !idsAmbiguas.contains(producao))
				 ids.add(producao);
			 			 
			 if(!ids.contains(producaoSemelhante) && !idsAmbiguas.contains(producaoSemelhante))
				 ids.add(producaoSemelhante);			 
		 }
		
		 return ids;
	}


	/**
	 * Responsável por realizar uma consulta das produções ambíguas de uma determinada produção.
	 * 
	 * @param producao
	 * @param anos
	 * @param consideraPrograma
	 * @return
	 */
	public List<AddProducao> findAmbiguasTodosProgramas(List<Long> idsArea, AddProducao producao, List<Integer> anos, List<Long> idsProducoes){
				
		String sql = 
				" SELECT distinct(producao.ID_ADD_PRODUCAO_INTELECTUAL), producao.NM_PRODUCAO, producao.ID_TIPO_PRODUCAO, producao.NM_TIPO_PRODUCAO, " +
				" producao.ID_SUBTIPO_PRODUCAO, producao.NM_SUBTIPO_PRODUCAO, producao.DT_PRODUCAO, producao.IN_GLOSA, programa.ID_ADD_FOTO_PROGRAMA, " +
				" programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.cd_programa " +
				
				" FROM PPG_COLETA.ADD_PRODUCAO_INTELECTUAL producao " +
				" JOIN PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT programa ON programa.ID_ADD_FOTO_PROGRAMA = producao.ID_ADD_FOTO_PROGRAMA " +
				" WHERE programa.TP_SITUACAO = :homologada " +
				" AND programa.ID_PROGRAMA != :idPrograma " +
				" AND producao.ID_TIPO_PRODUCAO = :idTipo " +
				" AND producao.ID_SUBTIPO_PRODUCAO = :idSubtipo " +
				" AND " + SQLUtil.gerarStringIn("programa.ID_AREA_AVALIACAO", idsArea) +
				" AND " + SQLUtil.gerarStringIn("EXTRACT(YEAR FROM producao.dt_producao)", anos) + 
				" AND " + SQLUtil.gerarStringIn("producao.ID_ADD_PRODUCAO_INTELECTUAL", idsProducoes);
						
								
		sql += " ORDER BY producao.NM_PRODUCAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("homologada", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		q.setParameter("idPrograma", producao.getAddPrograma().getIdPrograma());
		q.setParameter("idTipo", producao.getIdTipoProducao());
		q.setParameter("idSubtipo", producao.getIdSubtipoProducao());		
				 		 		 
		 List<Object[]> lista = q.getResultList();
		 List<AddProducao> producoes = new ArrayList<AddProducao>();
		 
		 for (Object[] obj : lista){
			 
			 int i = 0;
			 AddProducao p = new AddProducao(parseLong(obj[i++]));
			 p.setNome(parseString(obj[i++]));
			 p.setIdTipoProducao(parseLong(obj[i++]));
			 p.setTipoProducao(parseString(obj[i++]));
			 p.setIdSubtipoProducao(parseLong(obj[i++]));
			 p.setSubtipoProducao(parseString(obj[i++]));
			 p.setDataProducao(parseDate(obj[i++]));
			 p.setGlosa(parseBoolean(obj[i++]));		 
			 
			 AddPrograma programa = new AddPrograma(parseLong(obj[i++]));
			 programa.setIdPrograma(parseLong(obj[i++]));
			 programa.setNomePrograma(parseString(obj[i++]));
			 programa.setCodigoPrograma(parseString(obj[i++]));
			 p.setAddPrograma(programa);
			 			 			 
			 producoes.add(p);			 
		 }
		
		return producoes;
	}
	
	/**
	 * Responsável por recuperar os identificadores das produções glosadas.
	 * 
	 * @param idPrograma
	 * @param idEvento
	 * @param idTipoProducao
	 * @param idSubtipoProducao
	 * @param paginacao
	 * @return
	 */
	public List<RelatorioGlosa> findProducoesGlosadas(Long idPrograma, Long idEvento, Long idArea, Long idTipoProducao, Long idSubtipoProducao, PaginacaoListagem paginacao){
		boolean whereTipoProducao = ValidatorUtil.isNotEmpty(idTipoProducao);
		boolean whereSubtipoProducao = ValidatorUtil.isNotEmpty(idSubtipoProducao);
		boolean wherePrograma = ValidatorUtil.isNotEmpty(idPrograma);
		
		String sqlProducoes = "SELECT DISTINCT(id_add_producao_intelectual) AS ID_ADD_PRODUCAO, MAX(nr_versao) AS VERSAO " +
				 "FROM PPG_PAINEL_INDICADORES.historico_glosa_producao " +
				 "WHERE id_evento_glosa = :idEvento " +
				 "AND in_adicionou = :glosada ";
				 
		if(wherePrograma)
			sqlProducoes += " AND id_programa = :idPrograma ";
		
		sqlProducoes += "GROUP BY id_add_producao_intelectual";
		
		
		String select = "SELECT DISTINCT(h.id_add_producao_intelectual), addProducao.nm_producao, " +
				"addProducao.nm_tipo_producao, p.nm_pessoa, h.dh_ultima_alteracao, MAX(h.nr_versao) ";
		
		String from = "FROM PPG_PAINEL_INDICADORES.historico_glosa_producao h " +
				"JOIN (" + sqlProducoes + ") hp " +
				"	ON h.nr_versao = hp.versao AND h.id_add_producao_intelectual = hp.id_add_producao " +
				"JOIN corporativo.pessoa p " +
				"	ON p.id_pessoa = h.id_usuario_glossa " +
				"JOIN ppg_coleta.add_producao_intelectual addProducao " +
				"	ON h.id_add_producao_intelectual = addProducao.id_add_producao_intelectual " +
				"JOIN ppg_coleta.add_foto_programa_ies addProgramaIes " +
				"	ON addProducao.id_add_foto_programa_ies = addProgramaIes.id_add_foto_programa_ies " +
				"JOIN ppg_coleta.add_foto_programa addPrograma " +
				"	ON addPrograma.id_add_foto_programa = addProgramaIes.id_add_foto_programa " +
				"WHERE addProducao.in_glosa = :glosada " +
				"AND addPrograma.id_area_avaliacao = :idArea ";
				
		
		if(whereTipoProducao)
			from += " AND addProducao.id_tipo_producao = :idTipoProducao ";
		
		if(whereSubtipoProducao)
			from += " AND addProducao.id_subtipo_producao = :idSubtipoProducao ";
		
		if(wherePrograma)
			from += " AND addProgramaIes.id_programa = :idPrograma ";
		
		String groupBy = "GROUP BY h.id_add_producao_intelectual, addProducao.nm_producao, " +
				"addProducao.nm_tipo_producao, p.nm_pessoa, h.dh_ultima_alteracao " +
				"ORDER BY addProducao.nm_producao, p.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(select + from + groupBy);		
		q.setParameter("idEvento", idEvento);
		q.setParameter("idArea", idArea);
		q.setParameter("glosada", Boolean.TRUE);
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(whereTipoProducao)
			q.setParameter("idTipoProducao", idTipoProducao);
		
		if(whereSubtipoProducao)
			q.setParameter("idSubtipoProducao", idSubtipoProducao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT h.id_add_producao_intelectual) " + from);			
			count.setParameter("idEvento", idEvento);
			count.setParameter("idArea", idArea);
			count.setParameter("glosada", Boolean.TRUE);
			
			if(wherePrograma)
				count.setParameter("idPrograma", idPrograma);
			
			if(whereTipoProducao)
				count.setParameter("idTipoProducao", idTipoProducao);
			
			if(whereSubtipoProducao)
				count.setParameter("idSubtipoProducao", idSubtipoProducao);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		List<RelatorioGlosa> producoes = new ArrayList<RelatorioGlosa>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			RelatorioGlosa r = new RelatorioGlosa();
			
			r.setIdAddProducao(parseLong(obj[i++]));
			r.setNomeProducao(parseString(obj[i++]));
			r.setNomeTipoProducao(parseString(obj[i++]));
			r.setNomeResponsavel(parseString(obj[i++]));
			r.setData(parseDate(obj[i++]));

			producoes.add(r);
		}

		return producoes;
	}
	
	public long findMaxVersaoByAddProducao(long idAddProducao){
		
		String sql = " SELECT MAX(NR_VERSAO) FROM PPG_PAINEL_INDICADORES.HISTORICO_GLOSA_PRODUCAO WHERE ID_ADD_PRODUCAO_INTELECTUAL = :idAddProducao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idAddProducao", idAddProducao);
		
		BigDecimal versao = (BigDecimal)q.getSingleResult();
		
		return (versao != null ? versao.longValue() : 0);
		
	}
	
	/**
	 * Responsável por recuperar as produções de acordo com a Ies e a área de avaliação.
	 * 
	 * @param idIES
	 * @param iesPrincipal
	 * @param somenteAtivos
	 * @param idsArea
	 * @return
	 */
	public List<Programa> findByIesAreaAvaliacao(long idIES, Boolean iesPrincipal, boolean somenteAtivos, List<Long> idsArea) {	
		
		StringBuilder hql = new StringBuilder(	" select distinct p.id, p.nome,p.codigo, p.codigoSNPG, p.modalidade " +
												" from ProgramaInstituicaoEnsino progIes " +
												" inner join progIes.programa p " +
												" inner join progIes.instituicaoEnsino ies " +
												" inner join p.situacaoPrograma situacao " +
												" inner join p.areaConhecimento areaCon " +
												" where progIes.periodoAtual.dataExclusao IS NULL " +
												" and ies.id = :idIES " +
												" and p.codigo is not null " +
												" and progIes.periodoAtual.dataExclusao is null ");
		
		if(somenteAtivos)
			hql.append(" AND situacao.tipoSituacao.id NOT IN " + SQLUtil.gerarStringIn(TipoSituacao.CADASTRO_EM_ANDAMENTO, TipoSituacao.DESATIVADO));
		
		
		if(!ValidatorUtil.isEmpty(iesPrincipal))
			hql.append(" AND progIes.principal = :iesPrincipal ");
		
		if(!idsArea.isEmpty())
			hql.append(" AND " + SQLUtil.gerarStringIn("areaCon.areaAvaliacao.id", idsArea));
		
		hql.append(" ORDER BY upper(p.nome) ");
		
		Query q = getEntityManager().createQuery(hql.toString());			
		q.setParameter("idIES", idIES);
		
		if(!ValidatorUtil.isEmpty(iesPrincipal)){
			q.setParameter("iesPrincipal", iesPrincipal);
		}
		
		List<Programa> resultado = new ArrayList<Programa>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object obj[] :lista){
			int i = 0;
			
			Programa p = new Programa();
			
			p.setId((long) obj[i++]);
			p.setNome((String) obj[i++]);
			p.setCodigo((String) obj[i++]);			
			p.setCodigoSNPG((String) obj[i++]);
			p.setModalidade((ProgramaModalidade)obj[i++]);
			
			resultado.add(p);
		}
		
		return resultado;

	}
	
	public List<Programa> findProgramasAcesso(RelacionamentoPessoa relacionamento, long idEvento, long idIes){
		
		String sql =
				" SELECT DISTINCT programa.id_programa, programa.cd_programa_ppg, programa.nm_programa " +
				" FROM ppg_gestao.programa_ppg programa " +
				" JOIN ppg_painel_indicadores.acesso_glosa acesso ON acesso.id_programa = programa.id_programa " +
				" JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.ID_PROGRAMA = programa.id_programa " +
				" JOIN ppg_painel_indicadores.fase_evento_glosa_area fase ON fase.id_fase_evento_glosa_area = acesso.id_fase_evento_glosa_area " +
				" JOIN ppg_painel_indicadores.evento_glosa evento ON evento.id_evento_glosa = fase.id_evento_glosa " +
				" WHERE acesso.id_relacionamento = :idRelacionamento " +
				" AND evento.dt_inicio_evento_glosa <= :hoje " +
				" AND evento.dt_fim_evento_glosa >= :hoje  ";
				 	
		if(ValidatorUtil.isNotEmpty(idEvento))
			sql += " AND fase.id_evento_glosa = :idEvento ";
		
		if(ValidatorUtil.isNotEmpty(idIes))
			sql += " AND pies.id_instituicao_ensino = :idIes";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idRelacionamento", relacionamento.getId());
		q.setParameter("hoje", new Date());
		
		if(ValidatorUtil.isNotEmpty(idEvento))
			q.setParameter("idEvento", idEvento);
		
		if(ValidatorUtil.isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
			
		List<Programa> programas = new ArrayList<Programa>();
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			Programa p = new Programa(parseLong(obj[i++]));
			p.setCodigo((String)obj[i++]);
			p.setNome((String)obj[i++]);
			
			programas.add(p);
		}		
		
		return programas;
	}
	
	public List<Long> findAreaAvaliacaoGlosa(long idConsultor, long idEvento) throws DAOException{
		try {
			String hql = " SELECT area.id " +
					" FROM AcessoGlosa acesso " +
					" INNER JOIN acesso.faseEvento.area area " +
					" WHERE acesso.consultor.id = :idConsultor ";
					
			if(ValidatorUtil.isNotEmpty(idEvento))
				hql += " AND acesso.faseEvento.evento.id = :idEvento ";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idConsultor", idConsultor);
			if(ValidatorUtil.isNotEmpty(idEvento))
				q.setParameter("idEvento", idEvento);
			
			@SuppressWarnings("unchecked")
			List<Long> areas = q.getResultList();
			
			return areas;
		} catch (NoResultException e) {
			return null;
		}		
	}
	
	public List<RelacionamentoPessoa> findConsultores(long idEvento, List<Long> idsArea){
		
		String sql = 
				" SELECT distinct (REL.ID_RELACIONAMENTO), SUBPAPEL.ID_PAPEL_PESSOA, PESSOA.ID_PESSOA, PESSOA.NM_PESSOA " +
				" FROM CORPORATIVO.RELACIONAMENTO_PESSOA rel " +
				" JOIN ppg_painel_indicadores.acesso_glosa acesso ON ACESSO.ID_RELACIONAMENTO = REL.ID_RELACIONAMENTO " +
				" JOIN ppg_painel_indicadores.fase_evento_glosa_area fase ON FASE.ID_FASE_EVENTO_GLOSA_AREA = ACESSO.ID_FASE_EVENTO_GLOSA_AREA " +
				" JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON rel.ID_SUB_PAPEL = subPapel.ID_PAPEL_PESSOA " +
				" JOIN CORPORATIVO.PESSOA pessoa ON subPapel.ID_PESSOA = pessoa.ID_PESSOA " +
				" WHERE FASE.ID_EVENTO_GLOSA = :idEvento " +
				" AND " + SQLUtil.gerarStringIn("FASE.ID_AREA_AVALIACAO", idsArea);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
				
		List<RelacionamentoPessoa> consultores = new ArrayList<RelacionamentoPessoa>();
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			RelacionamentoPessoa rp = new RelacionamentoPessoa(parseLong(obj[i++]));
			rp.setSubPapel(new PapelPessoa(parseLong(obj[i++])));
			rp.getSubPapel().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			rp.getSubPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			
			consultores.add(rp);
		}		
		
		return consultores;
	}
	
	public List<ProducaoAmbigua> findProducoesPendenteHomologacao(long idUsuario, long idEvento, long idSituacao, long idTipoGlosa,PaginacaoListagem paginacao){
				
		String select =
				" SELECT DISTINCT (HIS.ID_HISTORICO_GLOSA_PRODUCAO), prod.ID_ADD_PRODUCAO_INTELECTUAL, prod.NM_PRODUCAO, prod.id_tipo_producao, prod.NM_TIPO_PRODUCAO, " +
				" prod.id_subtipo_producao, prod.NM_SUBTIPO_PRODUCAO, prod.dt_producao, programa.id_add_foto_programa, programa.cd_programa, programa.nm_programa, " +
				" HIS.IN_ADICIONOU ";
		
		String sql =
				" FROM ppg_painel_indicadores.historico_glosa_producao his " +
				" JOIN ppg_coleta.add_producao_intelectual prod ON PROD.ID_ADD_PRODUCAO_INTELECTUAL = HIS.ID_ADD_PRODUCAO_INTELECTUAL " +
				" JOIN ppg_coleta.add_foto_programa programa ON programa.id_add_foto_programa = prod.id_add_foto_programa " +
				" INNER JOIN ( " +
				" 		SELECT MAX(HISTORICO.NR_VERSAO) as numero, HISTORICO.ID_ADD_PRODUCAO_INTELECTUAL " +
				" 		FROM PPG_PAINEL_INDICADORES.HISTORICO_GLOSA_PRODUCAO HISTORICO " +
				"  		group by HISTORICO.ID_ADD_PRODUCAO_INTELECTUAL " +
				"	) versao ON (VERSAO.ID_ADD_PRODUCAO_INTELECTUAL = HIS.ID_ADD_PRODUCAO_INTELECTUAL AND VERSAO.NUMERO = HIS.NR_VERSAO) " +
				" WHERE HIS.ID_USUARIO_GLOSSA = :idUsuario " +
				" AND HIS.ID_EVENTO_GLOSA = :idEvento " +
				" AND HIS.ID_SITUACAO_GLOSA = :idSituacao ";
		
		if(ValidatorUtil.isNotEmpty(idTipoGlosa))
			sql += " AND his.id_tipo_glosa = :idTipoGlosa ";
					
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idUsuario", idUsuario);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idSituacao", idSituacao);
		
		if(ValidatorUtil.isNotEmpty(idTipoGlosa))
			q.setParameter("idTipoGlosa", idTipoGlosa);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery(" SELECT COUNT( DISTINCT HIS.ID_HISTORICO_GLOSA_PRODUCAO) " + sql);
			count.setParameter("idUsuario", idUsuario);
			count.setParameter("idEvento", idEvento);
			count.setParameter("idSituacao", idSituacao);
			
			if(ValidatorUtil.isNotEmpty(idTipoGlosa))
				count.setParameter("idTipoGlosa", idTipoGlosa);
			
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());			
		}		
		
		List<ProducaoAmbigua> producoes = new ArrayList<ProducaoAmbigua>();
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			long idHistorico = parseLong(obj[i++]);
			AddProducao p = new AddProducao(parseLong(obj[i++]));
			p.setNome(parseString(obj[i++]));
			p.setIdTipoProducao(parseLong(obj[i++]));
			p.setTipoProducao(parseString(obj[i++]));
			p.setIdSubtipoProducao(parseLong(obj[i++]));
			p.setSubtipoProducao(parseString(obj[i++]));
			p.setDataProducao(parseDate(obj[i++]));
			p.setAddPrograma(new AddPrograma(parseLong(obj[i++])));
			p.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
			p.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			
			HistoricoGlosaProducao h = new HistoricoGlosaProducao();
			h.setId(idHistorico);
			h.setAdicionou(parseBoolean(obj[i++]));
			
			ProducaoAmbigua pa = new ProducaoAmbigua(p);
			pa.setHistorico(h);
						
			producoes.add(pa);
			
		}		
		
		
		return producoes;
	}
	
	public Map<Long, HistoricoGlosaProducao> findSituacaoByProducao(List<Long> idsAddProducoes, Long idEvento){
		
		String sql = " SELECT HISTORICO.ID_HISTORICO_GLOSA_PRODUCAO, HISTORICO.ID_ADD_PRODUCAO_INTELECTUAL, SITUACAO.ID_SITUACAO_GLOSA, SITUACAO.DS_SITUACAO_GLOSA " +
				" FROM ppg_painel_indicadores.historico_glosa_producao historico " +
				" INNER JOIN ppg_painel_indicadores.situacao_glosa situacao ON SITUACAO.ID_SITUACAO_GLOSA = HISTORICO.ID_SITUACAO_GLOSA " +
				" INNER JOIN ( " +
				" 		SELECT MAX(his.NR_VERSAO) as numero, his.ID_ADD_PRODUCAO_INTELECTUAL " +
				"		FROM PPG_PAINEL_INDICADORES.HISTORICO_GLOSA_PRODUCAO his " +
				"		group by his.ID_ADD_PRODUCAO_INTELECTUAL " +
				" ) versao ON VERSAO.ID_ADD_PRODUCAO_INTELECTUAL = HISTORICO.ID_ADD_PRODUCAO_INTELECTUAL AND VERSAO.NUMERO = HISTORICO.NR_VERSAO " +
				" WHERE HISTORICO.ID_EVENTO_GLOSA = :idEvento " +
				" AND " + SQLUtil.gerarStringIn("HISTORICO.ID_ADD_PRODUCAO_INTELECTUAL", idsAddProducoes);
		
		Query q = getEntityManager().createNativeQuery(sql);		
		q.setParameter("idEvento", idEvento);
				
		Map<Long, HistoricoGlosaProducao> historicos = new HashMap<Long, HistoricoGlosaProducao>();
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			HistoricoGlosaProducao h = new HistoricoGlosaProducao();
			h.setId(parseLong(obj[i++]));
			h.setIdAddProducao(parseLong(obj[i++]));
			h.setSituacaoGlosa(new SituacaoGlosa(parseLong(obj[i++])));
			h.getSituacaoGlosa().setNome(parseString(obj[i++]));
			
			historicos.put(h.getIdAddProducao(), h);
		}
		
		return historicos;
	}
	
	
}