package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.ppgcoleta.dao.helper.DaoHelper;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCategoriaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;

/**
 * Responsável por realizar as consultas sobre {@link Docente} na foto
 * @author Jusabe Samuel
 *
 */
public class AddDocenteDao extends GenericDao{

	private static final long serialVersionUID = 8203123184525899574L;

	/**
	 * Consulta responsável por pesquisar por docentes na foto
	 * @param idCalendario
	 * @param idsIes
	 * @param idsPrograma
	 * @param idsAreaAvaliacao
	 * @param paginacao
	 * @return
	 */
	public List<AddDocente> findGeral(long idCalendario, long[] idsIes, long[] idsPrograma, long[] idsAreaAvaliacao, long[] idsAreaConhecimento, long idTipoSituacao, PaginacaoListagem paginacao) {
		
		String select =	 " SELECT DISTINCT addPrograma.id_add_foto_programa, addPrograma.dh_foto, " +
						 " calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
						 " addPrograma.cd_programa, addPrograma.nm_programa, addPrograma.nm_area_avaliacao, " +
						 " addProgramaIes.sg_ies, addProgramaIes.nm_ies, " +
						 
						 " addDocente.id_add_docente, " +
						 " addDocente.nm_docente, addDocente.DT_FIM_TITULACAO, " +
						 " addDocente.NM_REGIME_TRABALHO, " +
						 
						 " addCategoria.ID_ADD_CATEGORIA_DOCENTE, " +
						 " addCategoria.NM_CATEGORIA_DOCENTE, addCategoria.DT_INICIO, " +
						 " addCategoria.DT_FIM, addCategoria.QT_CARGA_HORARIA_SEM ";
		
		StringBuilder sql = new StringBuilder();
		
		if(isNotEmpty(idTipoSituacao)){
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma ");
		}else{
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma ");
		}
		
		sql.append(	 " LEFT JOIN ppg_coleta.add_docente addDocente ON addDocente.id_add_foto_programa = addPrograma.id_add_foto_programa  " +
					 " LEFT JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON addProgramaIes.id_add_foto_programa_ies = addDocente.id_add_foto_programa_ies " +
					 " LEFT JOIN ppg_coleta.ADD_CATEGORIA_DOCENTE addCategoria ON addCategoria.id_add_docente = addDocente.id_add_docente " +
					 " JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addPrograma.ID_CALENDARIO_EVENTO " +
					 
					 " WHERE 1=1 ");
		
		if(isNotEmpty(idTipoSituacao)){
			sql.append(" AND addPrograma.tp_situacao = :idTipoSituacao ");
		}
	
		if(isNotEmpty(idsIes)){
			sql.append(" AND EXISTS ( " +
					"	SELECT 1 " +
					"	FROM PPG_COLETA.ADD_FOTO_PROGRAMA_IES filtro " +
					"	WHERE filtro.id_add_foto_programa = addPrograma.id_add_foto_programa " + 
					"	AND " + SQLUtil.gerarStringIn("filtro.id_ies", idsIes) +
					" ) ");
		}
		
		if(isNotEmpty(idsPrograma))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_programa", idsPrograma));
		
		if(isNotEmpty(idsAreaAvaliacao))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_area_avaliacao", idsAreaAvaliacao));
		
		if(isNotEmpty(idsAreaConhecimento))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_area", idsAreaConhecimento));
		
		if(isNotEmpty(idCalendario))
			sql.append(" AND addPrograma.id_calendario_evento = :idCalendario ");
		
		sql.append(" ORDER BY addPrograma.nm_programa, addPrograma.cd_programa, addDocente.nm_docente ");
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		
		if(isNotEmpty(idCalendario))
			q.setParameter("idCalendario", idCalendario);
		
		if(isNotEmpty(idTipoSituacao))
			q.setParameter("idTipoSituacao", idTipoSituacao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(addDocente.id_add_docente)  " + sql);

			if(isNotEmpty(idCalendario))
				count.setParameter("idCalendario", idCalendario);
			
			if(isNotEmpty(idTipoSituacao))
				count.setParameter("idTipoSituacao", idTipoSituacao);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		LinkedHashMap<Long, AddDocente> mapDocente = new LinkedHashMap<Long, AddDocente>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			AddDocente addDocente = new AddDocente();
			addDocente.setAddPrograma(new AddPrograma());
			addDocente.setAddProgramaIes(new AddProgramaIes());
			addDocente.setCategorias(new ArrayList<AddCategoriaDocente>());
			
			addDocente.getAddPrograma().setId(parseLong(obj[i++]));
			addDocente.getAddPrograma().setDataFoto(parseDate(obj[i++]));
			
			addDocente.getAddPrograma().setCalendario(new CalendarioEvento(parseLong(obj[i++])));
			addDocente.getAddPrograma().getCalendario().setDenominacao(parseString(obj[i++]));
			addDocente.getAddPrograma().getCalendario().setAnoBase(parseInteger(obj[i++]));
			
			addDocente.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
			addDocente.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			addDocente.getAddPrograma().setNomeAreaAvaliacao(parseString(obj[i++]));
			addDocente.getAddProgramaIes().setSiglaIes(parseString(obj[i++]));
			addDocente.getAddProgramaIes().setNomeIes(parseString(obj[i++]));
			
			addDocente.setId(parseLong(obj[i++]));
			addDocente.setNome(parseString(obj[i++]));
			addDocente.setDataFimTitulacao(parseDate(obj[i++]));
			addDocente.setRegimeTrabalho(parseString(obj[i++]));
			
			if(!mapDocente.containsKey(addDocente.getId()))
				mapDocente.put(addDocente.getId(), addDocente);
			
			AddCategoriaDocente categoria = new AddCategoriaDocente();
			categoria.setId(parseLong(obj[i++]));
			categoria.setDenominacao(parseString(obj[i++]));
			categoria.setDataInicio(parseDate(obj[i++]));
			categoria.setDataFim(parseDate(obj[i++]));
			categoria.setCargaHorariaSemanal(parseInteger(obj[i++]));
			
			if(categoria.getId() > 0 && !mapDocente.get(addDocente.getId()).getCategorias().contains(categoria))
				mapDocente.get(addDocente.getId()).getCategorias().add(categoria);
		}
			
		return new ArrayList<AddDocente>(mapDocente.values());
	}
	
	public List<AddDocente> findByIds(List<Long> idsDocentes, boolean portalPublico) {
		String sql = " SELECT addDocente.ID_ADD_DOCENTE, addDocente.NM_DOCENTE, addDocente.NM_ABNT, addDocente.NM_PAIS_NACIONALIDADE_DOCENTE, " +
			" addDocente.DT_NASCIMENTO_DOCENTE, addDocente.TP_SEXO_DOCENTE, addDocente.DS_EMAIL_DOCENTE, ";
			if (!portalPublico) 
				sql += " addDocente.NM_TP_IDENTIFICADOR_DOCENTE, addDocente.NR_DOCUMENTO_DOCENTE, addDocente.NM_PAIS_IDENTIFICADOR, addDocente.NR_ORCID_DOCENTE,";
			sql += " addDocente.NM_GRAU_ACADEMICO, addDocente.DT_FIM_TITULACAO, " +
			" addDocente.NM_AREA_CONHECIMENTO_FORMACAO, addDocente.NM_PAIS_IES_TITULACAO, addDocente.NM_IES_TITULACAO, addDocente.TP_VINCULO, " +
			" addDocente.NM_REGIME_TRABALHO, addCategoria.ID_ADD_CATEGORIA_DOCENTE, addCategoria.NM_CATEGORIA_DOCENTE, addCategoria.QT_CARGA_HORARIA_SEM, " +
			" addCategoria.DT_INICIO, addCategoria.DT_FIM, addDocente.QT_ORIENTACAO_MESTRADO, addDocente.QT_ORIENTACAO_MESTRADO_PROF, addDocente.QT_ORIENTACAO_DOUTORADO, addDocente.QT_ORIENTACAO_DOUTORADO_PROF, " +
			" addDocente.QT_ORIENTANDO_TUTORIA, addDocente.QT_ORIENTANDO_PROJETO_FINAL, addDocente.QT_ORIENTANDO_INICIACAO_CIENTI, " +
			" addDocente.QT_DISCIPLINA, addDocente.QT_CARGA_HORARIA_ANUAL_GRAD, addDocente.DS_MOTIVO_AFASTAMENTO, addDocente.DT_INICIO_AFASTAMENTO, " +
			" addDocente.DT_FIM_AFASTAMENTO, addDocente.NM_IES_AFASTAMENTO " +
			" FROM PPG_COLETA.ADD_DOCENTE addDocente " +
			" LEFT JOIN PPG_COLETA.ADD_CATEGORIA_DOCENTE addCategoria ON addCategoria.ID_ADD_DOCENTE = addDocente.ID_ADD_DOCENTE " +
			" WHERE " + SQLUtil.gerarStringIn("addDocente.ID_ADD_DOCENTE", idsDocentes) +
			" ORDER BY addDocente.NM_DOCENTE ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		List<AddDocente> resultados = new ArrayList<AddDocente>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AddDocente addDocente = new AddDocente(parseLong(obj[i++]));
			addDocente.setNome(parseString(obj[i++]));
			addDocente.setNomeAbnt(parseString(obj[i++]));
			addDocente.setNacionalidade(parseString(obj[i++]));
			addDocente.setDataNascimento(parseDate(obj[i++]));
			addDocente.setSexo(parseString(obj[i++]));
			addDocente.setEmail(parseString(obj[i++]));
			if (!portalPublico) {
				addDocente.setTipoDocumento(parseString(obj[i++]));
				addDocente.setNumeroDocumento(parseString(obj[i++]));
				addDocente.setPaisDocumento(parseString(obj[i++]));
				addDocente.setNumeroORCid(parseString(obj[i++]));
			}
			addDocente.setNmGrauAcademico(parseString(obj[i++]));
			addDocente.setDataFimTitulacao(parseDate(obj[i++]));
			addDocente.setNomeAreaFormacao(parseString(obj[i++]));
			addDocente.setPaisIesTitulacao(parseString(obj[i++]));
			addDocente.setNomeIesTitulacao(parseString(obj[i++]));
			addDocente.setTipoVinculo(parseString(obj[i++]));
			addDocente.setRegimeTrabalho(parseString(obj[i++]));
			
			AddCategoriaDocente addCategoria = new AddCategoriaDocente();
			addCategoria.setId(parseLong(obj[i++]));
			addCategoria.setDenominacao(parseString(obj[i++]));
			addCategoria.setCargaHorariaSemanal(parseInteger(obj[i++]));
			addCategoria.setDataInicio(parseDate(obj[i++]));
			addCategoria.setDataFim(parseDate(obj[i++]));
			
			if (!resultados.contains(addDocente)) {
				addDocente.setCategorias(new ArrayList<AddCategoriaDocente>());
				addDocente.getCategorias().add(addCategoria);
				resultados.add(addDocente);
			} else
				resultados.get(resultados.indexOf(addDocente)).getCategorias().add(addCategoria);
			
			addDocente.setQtdOrientacaoMestrado(parseLong(obj[i++]));
			addDocente.setQtdOrientacaoMestradoProf(parseLong(obj[i++]));
			addDocente.setQtdOrientacaoDoutorado(parseLong(obj[i++]));
			addDocente.setQtdOrientacaoDoutoradoProf(parseLong(obj[i++]));
			addDocente.setQtdOrientandoTutoria(parseLong(obj[i++]));
			addDocente.setQtdOrientandoProjetoFinal(parseLong(obj[i++]));
			addDocente.setQtdOrientandoIniciacaoCientifica(parseLong(obj[i++]));
			addDocente.setQtdDisciplinas(parseLong(obj[i++]));
			addDocente.setCargaHorariaAnualGraduacao(parseLong(obj[i++]));
			addDocente.setMotivoAfastamento(parseString(obj[i++]));
			addDocente.setDataInicioAfastamento(parseDate(obj[i++]));
			addDocente.setDataFimAfastamento(parseDate(obj[i++]));
			addDocente.setIesAfastamento(parseString(obj[i++]));
			
		}
		
		return resultados;
	}
	
	public List<AddDocente> findByProgramaInstituicaoAnoBase(long programaId, long iesId, List<Integer> anos, boolean filtrarIes, List<Long> programasOrigemMigracao) {
		String sql = " SELECT " + 
					 "	docente.ID_ADD_docente," + 
					 "	docente.id_docente," + 
					 "	docente.nm_docente " + 
					 " FROM " + 
					 "	PPG_COLETA.ADD_DOCENTE docente " +	
					 DaoHelper.getFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase("docente.ID_ADD_FOTO_PROGRAMA", "docente.ID_ADD_FOTO_PROGRAMA_IES", filtrarIes, programasOrigemMigracao);
					 
					 if (ValidatorUtil.isNotEmpty(programasOrigemMigracao)) {
						 List<Long> ids = new ArrayList<>(programasOrigemMigracao);
						 ids.add(programaId);
						 
						 sql += " AND " + SQLUtil.gerarStringIn(" maiorAdd.ID_PROGRAMA ", ids);
					 }
		
					 sql += " AND exists(select 1 from PPG_COLETA.ADD_CATEGORIA_DOCENTE cat where cat.ID_ADD_DOCENTE = docente.ID_ADD_DOCENTE  and cat.NM_CATEGORIA_DOCENTE = :categoria )";
		
		Query q = getEntityManager().createNativeQuery(sql);
		DaoHelper.setFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase(q, ValidatorUtil.isNotEmpty(programasOrigemMigracao) ? 0 : programaId, iesId, anos, filtrarIes,null);
		q.setParameter("categoria", "PERMANENTE");
		
		List<Object[]> list = q.getResultList();
		List<AddDocente> result = new ArrayList<AddDocente>();
		
		for (Object[] obj : list) {
			int i = 0;
			AddDocente docente = new AddDocente(parseLong(obj[i++]));
			docente.setIdDocente(parseLong(obj[i++]));
			docente.setNome(parseString(obj[i++]));
			
			result.add(docente);
		}
		
		return result;
	}
	
	public Map<Long, AddDocente> findParticipacoesDocenteByPessoaPrograma(long idPrograma, long idPessoa){
		
		String sql = 	" SELECT docente.ID_DOCENTE, docente.ID_ADD_DOCENTE " + 
						" FROM PPG_COLETA.ADD_DOCENTE docente " + 
						" JOIN PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT foto ON foto.ID_ADD_FOTO_PROGRAMA = docente.ID_ADD_FOTO_PROGRAMA " + 
						" JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON foto.ID_CALENDARIO_EVENTO = calendario.ID_CALENDARIO_EVENTO " + 
						" WHERE docente.ID_PESSOA = :idPessoa " + 
						" AND foto.TP_SITUACAO = :sitHomologadaProReitor " + 
						" AND (foto.ID_PROGRAMA = :idPrograma OR :idPrograma = 0) " + 
						" ORDER BY calendario.AN_BASE DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("sitHomologadaProReitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		List<Object[]> lista = q.getResultList();
		Map<Long, AddDocente> mapa = new HashMap<>();
		
		for (Object[] obj: lista) {
			
			int i = 0;
			
			long idDocente = parseLong(obj[i++]);
			long idAddDocente = parseLong(obj[i++]);
			
			if (!mapa.containsKey(idDocente)) {
				AddDocente addDocente = new AddDocente(idAddDocente);
				addDocente.setIdDocente(idDocente);
				
				mapa.put(idDocente, addDocente);
			}
		}
		
		return mapa;
	}
}
