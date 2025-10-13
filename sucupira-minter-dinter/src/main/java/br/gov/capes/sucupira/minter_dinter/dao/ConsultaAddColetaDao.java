package br.gov.capes.sucupira.minter_dinter.dao;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.jsf.QuantitativoHelper;
import br.gov.capes.sucupira.minter_dinter.dominio.AddQuantitativoDocenteDto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCategoriaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCurso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplina;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;

/**
 * 
 * Responsável por conter as consultas utilizadas na submissão de projetos minter/dinter. 
 * Recuperam dados coletados da ultima foto do programa no calendário de maior ano base.
 * 
 * AVISO - As consultas devem ser usada apenas para submissão de projetos Minter/Dinter
 * 
 * @author Taeko Elias
 *
 */
public class ConsultaAddColetaDao extends GenericDao {
	
	private static final long serialVersionUID = 3177207218536853734L;

	private final String ALIAS_ADD_FOTO = "addFoto";
	
	private final String BASE_CONSULTA =   " PPG_COLETA.ADD_FOTO_PROGRAMA " + ALIAS_ADD_FOTO +
										   "	JOIN ( " +
										   "			SELECT MAX(foto.ID_ADD_FOTO_PROGRAMA) AS ID_MAX_FOTO " +
										   "			FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT foto " +
										   "			JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = foto.ID_CALENDARIO_EVENTO " +
										   
										   "			WHERE foto.ID_PROGRAMA = :idPrograma" +
										   "			AND foto.TP_SITUACAO = :homologada " +
										   "			AND calendario.AN_BASE = (	" +
										   "				SELECT MAX(cal_maior_ano.AN_BASE) " +
										   "				FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT foto_maior_ano " +
										   "				JOIN PPG_GESTAO.CALENDARIO_EVENTO cal_maior_ano ON cal_maior_ano.ID_CALENDARIO_EVENTO = foto_maior_ano.ID_CALENDARIO_EVENTO " +
										   "				WHERE foto_maior_ano.ID_PROGRAMA = :idPrograma " +
										   "				AND foto_maior_ano.TP_SITUACAO = :homologada " +
										   "			) " +
										   "	) maxFoto ON maxFoto.ID_MAX_FOTO = "+ ALIAS_ADD_FOTO +".ID_ADD_FOTO_PROGRAMA ";
	
	@SuppressWarnings("unchecked")
	private List<Object[]> realizarConsultaNativa (Query q, Long idPrograma){
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("homologada", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		return q.getResultList();
	}

	/**
	 * Retorna as areas de concentração do programa passado na base do coleta.
	 * 
	 * @param idPrograma
	 * @param areasExcluidas - [Opcional] exclui os itens do resultado
	 * @return
	 */
	
	public List<AddContexto> findAreaConcentracaoByProgramaExcludeAreas(Long idPrograma, List<Long> areasExcluidas){
		
		String sql = "SELECT DISTINCT " +
				"			 contexto.ID_ADD_CONTEXTO, " +
				"			 contexto.ID_AREA_CONCENTRACAO, " +
				"			 contexto.NM_AREA_CONCENTRACAO, " +
				"			 contexto.DH_INICIO_AREA_CONC, " +
				"			 contexto.DH_FIM_AREA_CONC "+
				"	  FROM "+ BASE_CONSULTA +
				"		JOIN PPG_COLETA.ADD_CONTEXTO contexto ON contexto.ID_ADD_FOTO_PROGRAMA = "+ALIAS_ADD_FOTO+".ID_ADD_FOTO_PROGRAMA " +
				"	  WHERE (contexto.DH_FIM_AREA_CONC IS NULL OR contexto.DH_FIM_AREA_CONC >= :hoje)" +
				"		AND contexto.ID_AREA_CONCENTRACAO <> 0 " +
				"		AND contexto.DH_INICIO_AREA_CONC IS NOT NULL ";
		
		if (ValidatorUtil.isNotEmpty(areasExcluidas))
				sql += "		AND "+SQLUtil.gerarStringNotIn("contexto.ID_AREA_CONCENTRACAO", areasExcluidas);
			
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		
		List<Object[]> lista = realizarConsultaNativa(q, idPrograma);
		List<AddContexto> resultado = new ArrayList<AddContexto>();
		
		List<Long> areasInseridas = new ArrayList<Long>();
		for (Object[] obj : lista){
			int i = 0;
			
			AddContexto area = new AddContexto(parseLong(obj[i++]));
			area.setIdAreaConcentracao(parseLong(obj[i++]));
			area.setNomeAreaConcentracao(parseString(obj[i++]));
			area.setDataInicioArea(parseDate(obj[i++]));
			area.setDataFimArea(parseDate(obj[i++]));
			
			if (!areasInseridas.contains(area.getIdAreaConcentracao())){
				resultado.add(area);
				areasInseridas.add(area.getIdAreaConcentracao());
			}
			
		}
		
		return resultado;
	}
	
	/**
	 * Retorna as linhas de pesquisa do programa passado na base do coleta.
	 * 
	 * @param idPrograma
	 * @param linhasExcluidas - [Opcional] exclui os itens do resultado
	 * @return
	 * @throws SQLException
	 */
	public List<AddContexto> findLinhaPesquisaByProgramaExcludeLinhas(Long idPrograma, List<Long> linhasExcluidas){
		String sql = " SELECT contexto.ID_ADD_CONTEXTO, " +
					 "		 contexto.ID_LINHA_PESQUISA, " +
					 "		 contexto.NM_LINHA_PESQUISA, " +
					 "		 contexto.DS_LINHA_PESQUISA, " +
					 "		 contexto.DH_INICIO_LINHA, " +
					 "		 contexto.DH_FIM_LINHA, " +
					 "		 contexto.ID_AREA_CONCENTRACAO, " +
					 "		 contexto.NM_AREA_CONCENTRACAO " +
					 " FROM "+ BASE_CONSULTA +
					 "	JOIN PPG_COLETA.ADD_CONTEXTO contexto ON contexto.ID_ADD_FOTO_PROGRAMA = "+ALIAS_ADD_FOTO+".ID_ADD_FOTO_PROGRAMA " +
					 " WHERE contexto.ID_LINHA_PESQUISA IS NOT NULL " +
					 "	AND (contexto.DH_FIM_LINHA IS NULL OR contexto.DH_FIM_LINHA >= :hoje)";
		
		if (ValidatorUtil.isNotEmpty(linhasExcluidas))
			sql += "		AND "+SQLUtil.gerarStringNotIn("contexto.ID_LINHA_PESQUISA", linhasExcluidas);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		List<Object[]> lista = realizarConsultaNativa(q, idPrograma);
		List<AddContexto> resultado = new ArrayList<AddContexto>();
		
		List<Long> linhasInseridas = new ArrayList<Long>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			AddContexto linha = new AddContexto(parseLong(obj[i++]));
			linha.setIdLinhaPesquisa(parseLong(obj[i++]));
			linha.setNomeLinhaPesquisa(parseString(obj[i++]));
			linha.setDescricaoLinhaPesquisa(parseString(obj[i++]));
			linha.setDataInicioLinha(parseDate(obj[i++]));
			linha.setDataFimLinha(parseDate(obj[i++]));
			linha.setIdAreaConcentracao(parseLong(obj[i++]));
			linha.setNomeAreaConcentracao(parseString(obj[i++]));
			
			if (!linhasInseridas.contains(linha.getIdLinhaPesquisa())){
				resultado.add(linha);
				linhasInseridas.add(linha.getIdLinhaPesquisa());
			}
		}
		
		return resultado;
	}
	
	public List<AddDisciplina> findDisciplinaByProgramaExcludeDisciplinas(long idPrograma, List<Long> disciplinasExcluidas){
		
		String sql = " SELECT disciplina.ID_DISCIPLINA, " +
					 "		 disciplina.NR_DISCIPLINA, " +
					 "		 disciplina.SG_DISCIPLINA, " +
					 "		 disciplina.NM_DISCIPLINA, " +
					 "		 disciplina.QT_CREDITO, " +
					 "		 disciplina.IN_OBRIGATORIA, " +
					 "		 disciplina.TX_BIBLIOGRAFIA, " +
					 "		 disciplina.TX_EMENTA " +
					 " FROM "+ BASE_CONSULTA +
					 "	JOIN PPG_COLETA.ADD_DISCIPLINA disciplina ON disciplina.ID_ADD_FOTO_PROGRAMA = "+ALIAS_ADD_FOTO+".ID_ADD_FOTO_PROGRAMA " +
					 " WHERE (disciplina.DH_FIM IS NULL OR disciplina.DH_FIM >= :hoje) ";
		
		if (ValidatorUtil.isNotEmpty(disciplinasExcluidas))
			sql += " AND "+SQLUtil.gerarStringNotIn("disciplina.ID_DISCIPLINA", disciplinasExcluidas);
		
		sql += "ORDER BY disciplina.NM_DISCIPLINA ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		
		List<Object[]> lista = realizarConsultaNativa(q, idPrograma);
		List<AddDisciplina> resultado = new ArrayList<AddDisciplina>();
		
		List<Long> disciplinasInseridas = new ArrayList<Long>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			AddDisciplina disc = new AddDisciplina();
			disc.setIdDisciplina(parseLong(obj[i++]));
			disc.setNumeroDisciplina(parseString(obj[i++]));
			disc.setSiglaDisciplina(parseString(obj[i++]));
			disc.setNomeDisciplina(parseString(obj[i++]));
			disc.setQtdCreditos(parseInteger(obj[i++]));
			disc.setObrigatoria(parseBoolean(obj[i++]));
			disc.setBibliografia(parseString(obj[i++]));
			disc.setEmenta(parseString(obj[i++]));
			
			if (!disciplinasInseridas.contains(disc.getIdDisciplina())){
				resultado.add(disc);
				disciplinasInseridas.add(disc.getIdDisciplina());
			}
			
		}
		
		return resultado;
	}
	
	public Map<Long,List<AddContexto>> findDisciplinaAreaByProgramaDisciplinas(Long idPrograma, List<Long> idDisciplinas) {
		String sql = " SELECT DISTINCT " +
					 "		  disciplina.ID_DISCIPLINA, " +
					 "		  contexto.ID_ADD_CONTEXTO, " +
					 "		  contexto.ID_AREA_CONCENTRACAO, " +
					 "		  contexto.NM_AREA_CONCENTRACAO " +
					 " FROM "+ BASE_CONSULTA +
					 "	JOIN PPG_COLETA.ADD_DISCIPLINA disciplina ON disciplina.ID_ADD_FOTO_PROGRAMA = "+ALIAS_ADD_FOTO+".ID_ADD_FOTO_PROGRAMA " +
					 "	JOIN PPG_COLETA.ADD_DISCIPLINA_CONTEXTO discContexto ON discContexto.ID_ADD_DISCIPLINA = disciplina.ID_ADD_DISCIPLINA" +
					 "	JOIN PPG_COLETA.ADD_CONTEXTO contexto ON contexto.ID_ADD_CONTEXTO = discContexto.ID_ADD_CONTEXTO" +
					 " WHERE "+SQLUtil.gerarStringIn("disciplina.ID_DISCIPLINA",idDisciplinas);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> lista = realizarConsultaNativa(q, idPrograma);
		Map<Long,List<AddContexto>> resultado = new HashMap<Long,List<AddContexto>>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			Long idDisciplina = parseLong(obj[i++]);
			AddContexto contexto = new AddContexto(parseLong(obj[i++]));
			contexto.setIdAreaConcentracao(parseLong(obj[i++]));
			contexto.setNomeAreaConcentracao(parseString(obj[i++]));
			
			if (!resultado.containsKey(idDisciplina))
				resultado.put(idDisciplina, new ArrayList<AddContexto>());
			
			if (!resultado.get(idDisciplina).contains(contexto))
				resultado.get(idDisciplina).add(contexto);
		}
		
		return resultado;
	}
	
	public Map<Long,List<AddCurso>> findDisciplinaCursoByProgramaDisciplinas(Long idPrograma, List<Long> idDisciplinas) {
		String sql = " SELECT disciplina.ID_DISCIPLINA, " +
					 "		  curso.ID_ADD_CURSO, " +
					 "		  curso.ID_CURSO, " +
					 "		  curso.CD_CURSO, " +
					 "		  curso.NM_CURSO, " +
					 "		  curso.ID_GRAU_ACADEMICO, " +
					 "		  curso.NM_GRAU_ACADEMICO  " +
					 " FROM "+ BASE_CONSULTA +
					 "	JOIN PPG_COLETA.ADD_DISCIPLINA disciplina ON disciplina.ID_ADD_FOTO_PROGRAMA = "+ALIAS_ADD_FOTO+".ID_ADD_FOTO_PROGRAMA " +
					 "	JOIN PPG_COLETA.ADD_CURSO curso ON curso.ID_ADD_CURSO = disciplina.ID_ADD_CURSO " +
					 " WHERE "+SQLUtil.gerarStringIn("disciplina.ID_DISCIPLINA",idDisciplinas);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> lista = realizarConsultaNativa(q, idPrograma);
		Map<Long,List<AddCurso>> resultado = new HashMap<Long,List<AddCurso>>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			Long idDisciplina = parseLong(obj[i++]);
			AddCurso curso = new AddCurso(parseLong(obj[i++]));
			curso.setIdCurso(parseLong(obj[i++]));
			curso.setCodigo(parseString(obj[i++]));
			curso.setNome(parseString(obj[i++]));
			curso.setIdGrauAcademico(parseLong(obj[i++]));
			curso.setNmGrauAcademico(parseString(obj[i++]));
			
			if (!resultado.containsKey(idDisciplina))
				resultado.put(idDisciplina, new ArrayList<AddCurso>());
			
			if (!resultado.get(idDisciplina).contains(curso))
				resultado.get(idDisciplina).add(curso);
		}
		
		return resultado;
	}
	
	public List<AddCurso> findCursosByPrograma(Long idPrograma) {
		String sql = " SELECT curso.ID_ADD_CURSO, " +
					 "		  curso.ID_CURSO, " +
					 "		  curso.CD_CURSO, " +
					 "		  curso.NM_CURSO, " +
					 "		  curso.ID_GRAU_ACADEMICO, " +
					 "		  curso.NM_GRAU_ACADEMICO  " +
					 " FROM "+ BASE_CONSULTA +
					 "	JOIN PPG_COLETA.ADD_CURSO curso ON curso.ID_ADD_FOTO_PROGRAMA = "+ALIAS_ADD_FOTO+".ID_ADD_FOTO_PROGRAMA ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> lista = realizarConsultaNativa(q, idPrograma);
		List<AddCurso> resultado = new ArrayList<AddCurso>();
		
		for (Object[] obj : lista){
			
			int i = 0;

			AddCurso curso = new AddCurso(parseLong(obj[i++]));
			curso.setIdCurso(parseLong(obj[i++]));
			curso.setCodigo(parseString(obj[i++]));
			curso.setNome(parseString(obj[i++]));
			curso.setIdGrauAcademico(parseLong(obj[i++]));
			curso.setNmGrauAcademico(parseString(obj[i++]));

			if (!resultado.contains(curso))
				resultado.add(curso);
		}
		
		return resultado;
	}
	
	public AddCurso findCursoByProgramaAddCurso(Long idPrograma, Long idAddCurso) {
		String sql = " SELECT curso.ID_ADD_CURSO, " +
					 "		  curso.ID_CURSO, " +
					 "		  curso.CD_CURSO, " +
					 "		  curso.NM_CURSO, " +
					 "		  curso.ID_GRAU_ACADEMICO, " +
					 "		  curso.NM_GRAU_ACADEMICO  " +
					 " FROM "+ BASE_CONSULTA +
					 "	JOIN PPG_COLETA.ADD_CURSO curso ON curso.ID_ADD_FOTO_PROGRAMA = "+ALIAS_ADD_FOTO+".ID_ADD_FOTO_PROGRAMA " +
					 " WHERE curso.ID_ADD_CURSO = :idAddCurso";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idAddCurso", idAddCurso);
		
		List<Object[]> lista = realizarConsultaNativa(q, idPrograma);
		for (Object[] obj : lista){
			
			int i = 0;

			AddCurso curso = new AddCurso(parseLong(obj[i++]));
			curso.setIdCurso(parseLong(obj[i++]));
			curso.setCodigo(parseString(obj[i++]));
			curso.setNome(parseString(obj[i++]));
			curso.setIdGrauAcademico(parseLong(obj[i++]));
			curso.setNmGrauAcademico(parseString(obj[i++]));

			return curso;
		}
		
		return null;
	}
	
	public List<AddDocente> findDocentesByProgramaExcludeDocentes(Long idPrograma, List<Long> docentesExcluidos) {
		String sql = " SELECT docente.ID_ADD_DOCENTE," +
					 "		  docente.ID_DOCENTE," +
					 "		  docente.ID_PESSOA," +
					 "		  docente.NM_TP_IDENTIFICADOR_DOCENTE," +
					 "		  docente.NR_DOCUMENTO_DOCENTE," +
					 "		  docente.NR_ORCID_DOCENTE," +
					 "		  docente.NM_DOCENTE," +
					 "		  docente.ID_PAIS_IES_TITULACAO," +
					 "		  docente.NM_PAIS_IES_TITULACAO," +
					 "		  docente.ID_GRAU_ACADEMICO," +
					 "		  docente.NM_GRAU_ACADEMICO," +
					 "		  docente.ID_AREA_CONHECIMENTO_FORMACAO," +
					 "		  docente.NM_AREA_CONHECIMENTO_FORMACAO," +
					 "		  docente.ID_IES_TITULACAO," +
					 "		  docente.NM_IES_TITULACAO," +
					 "		  docente.DT_FIM_TITULACAO," +
					 "		  docente.CATEGORIA_BOLSA_PRODUTIVIDADE," +
					 "		  addProgramaIes.id_ies, " +
					 "		  categoria.ID_ADD_CATEGORIA_DOCENTE," +
					 "		  categoria.ID_CATEGORIA_DOCENTE," +
					 "		  categoria.NM_CATEGORIA_DOCENTE, " +
					 "		  categoria.QT_CARGA_HORARIA_SEM " +
					 " FROM "+ BASE_CONSULTA +
					 " 	JOIN PPG_COLETA.ADD_DOCENTE docente ON docente.ID_ADD_FOTO_PROGRAMA = "+ALIAS_ADD_FOTO+".ID_ADD_FOTO_PROGRAMA " +
					 "  JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addProgramaIes ON addProgramaIes.ID_ADD_FOTO_PROGRAMA_IES = docente.ID_ADD_FOTO_PROGRAMA_IES " +
					 "	JOIN PPG_COLETA.ADD_CATEGORIA_DOCENTE categoria ON categoria.ID_ADD_DOCENTE = docente.ID_ADD_DOCENTE" +
					 " WHERE 1=1 ";
		
		if (ValidatorUtil.isNotEmpty(docentesExcluidos))
			sql += " AND "+SQLUtil.gerarStringNotIn("docente.ID_DOCENTE", docentesExcluidos);
		
		sql += " ORDER BY categoria.DT_FIM DESC, docente.DT_FIM_VINCULO DESC,  docente.NM_DOCENTE ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		List<Object[]> lista = realizarConsultaNativa(q, idPrograma);
		
		List<AddDocente> resultado = new ArrayList<AddDocente>();
		List<Long> docentesInseridos = new ArrayList<Long>();
		for (Object[] obj : lista){
			int i = 0;
			
			AddDocente docente = new AddDocente(parseLong(obj[i++]));
			docente.setIdDocente(parseLong(obj[i++]));
			docente.setIdPessoa(parseLong(obj[i++]));
			docente.setTipoDocumento(parseString(obj[i++]));
			docente.setNumeroDocumento(parseString(obj[i++]));
			docente.setNumeroORCid(parseString(obj[i++]));
			docente.setNome(parseString(obj[i++]));
			docente.setIdPaisIesTitulacao(parseLong(obj[i++]));
			docente.setPaisIesTitulacao(parseString(obj[i++]));
			docente.setIdGrauAcademico(parseLong(obj[i++]));
			docente.setNmGrauAcademico(parseString(obj[i++]));
			docente.setIdAreaFormacao(parseLong(obj[i++]));
			docente.setNomeAreaFormacao(parseString(obj[i++]));
			docente.setIdIesTitulacao(parseLong(obj[i++]));
			docente.setNomeIesTitulacao(parseString(obj[i++]));
			docente.setDataFimTitulacao(parseDate(obj[i++]));
			docente.setCategoriaBolsaProdutividade(parseString(obj[i++]));
			
			docente.setAddProgramaIes(new AddProgramaIes());
			docente.getAddProgramaIes().setIdIes(parseLong(obj[i++]));
			
			AddCategoriaDocente categoria = new AddCategoriaDocente();
			categoria.setId(parseLong(obj[i++]));
			categoria.setIdCategoriaDocente(parseLong(obj[i++]));
			categoria.setDenominacao(parseString(obj[i++]));
			categoria.setCargaHorariaSemanal(parseInteger(obj[i++]));
			
			docente.setCategorias(new ArrayList<AddCategoriaDocente>());
			docente.getCategorias().add(categoria);
			
			if (!docentesInseridos.contains(docente.getIdDocente())){
				resultado.add(docente);
				docentesInseridos.add(docente.getIdDocente());
			}
		}
		
		return resultado;
	}
 	
	/**
	 * Recupera o quantitativo dos docentes no programa correspondente aos 3 ultimos anos;
	 * 
	 * @param idPrograma
	 * @param idDocentes
	 * @return
	 */
public Map<Long, List<AddQuantitativoDocenteDto>> findQuantitativoDocenteByProgramaDocentes(long idPrograma, int ultimosAnos){
		
		String sql = " SELECT docente.ID_DOCENTE, " +
					 "		 calendario.AN_BASE, " +
					 "		 docente.QT_ORIENTACAO_MESTRADO, " +
					 "		 docente.QT_ORIENTACAO_DOUTORADO, " +
					 "		 docente.QT_ORIENTACAO_MESTRADO_PROF, " +
					 "		 docente.QT_ORIENTANDO_TUTORIA, " +
					 "		 docente.QT_ORIENTANDO_PROJETO_FINAL, " +
					 "		 docente.QT_ORIENTANDO_INICIACAO_CIENTI " +
					 
					 " FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addFoto " +
					 "	JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addFoto.ID_CALENDARIO_EVENTO " +
					 "	JOIN PPG_COLETA.ADD_DOCENTE docente ON docente.ID_ADD_FOTO_PROGRAMA = addFoto.ID_ADD_FOTO_PROGRAMA " +
					 
					 " WHERE addFoto.id_programa = :idPrograma " +
					 "	AND addFoto.tp_situacao = :homologada " +
					 "	AND calendario.AN_BASE >= (EXTRACT(YEAR FROM SYSDATE) - :ultimosAnos) " +
					 "	AND (calendario.AN_BASE >= :menorAno) " +
					 " ORDER BY docente.ID_DOCENTE , calendario.AN_BASE ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("homologada", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		q.setParameter("ultimosAnos", ultimosAnos);
		q.setParameter("menorAno", QuantitativoHelper.MENOR_ANO_LIMITE);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		Map<Long, List<AddQuantitativoDocenteDto>> resultado = new HashMap<Long, List<AddQuantitativoDocenteDto>>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			AddQuantitativoDocenteDto dto = new AddQuantitativoDocenteDto();
			dto.setIdDocente(parseLong(obj[i++]));
			dto.setAnoBase(parseInteger(obj[i++]));
			dto.setOrientacaoMestrado(parseInteger(obj[i++]));
			dto.setOrientacaoDoutorado(parseInteger(obj[i++]));
			dto.setOrientacaoMestradoProf(parseInteger(obj[i++]));
			dto.setOrientacaoTutotia(parseInteger(obj[i++]));
			dto.setOrientacaoProjetoFinal(parseInteger(obj[i++]));
			dto.setOrientacaoIniciacao(parseInteger(obj[i++]));
			
			if (!resultado.containsKey(dto.getIdDocente()))
				resultado.put(dto.getIdDocente(), new ArrayList<AddQuantitativoDocenteDto>());
			
			resultado.get(dto.getIdDocente()).add(dto);
		}
		
		return resultado;
	}
	
}
