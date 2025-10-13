package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.ppgcoleta.dao.helper.DaoHelper;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;

/**
 * Dao responsável por buscar as linhas de pesquisa na foto
 * @author Jusabe Samuel
 *
 */
public class AddContextoDao extends GenericDao{

	/**
	 * Retorna as linhas de pesquisa na foto, com a situação homologado pela capes
	 * @param idCalendario
	 * @param idsIes
	 * @param idsPrograma
	 * @param idsAreaAvaliacao
	 * @param paginacao
	 * @return
	 */
	public List<AddContexto> findGeralLinhas(long idCalendario, long[] idsIes, long[] idsPrograma, long[] idsAreaAvaliacao, long[] idsAreaConhecimento, long idTipoSituacao, PaginacaoListagem paginacao) {
		
		List<AddContexto> linhas = new ArrayList<AddContexto>();
		
		String select =	 " SELECT DISTINCT addPrograma.id_add_foto_programa, addPrograma.dh_foto, " +
						 " calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
						 " addPrograma.cd_programa, addPrograma.nm_programa, addPrograma.nm_area_avaliacao, " +
						 " addProgramaIes.sg_ies, addProgramaIes.nm_ies, " +
						 
						 " addContexto.id_add_contexto, addContexto.nm_area_concentracao, " +
						 " addContexto.nm_linha_pesquisa ";
		
		StringBuilder sql = new StringBuilder();
		
		if(isNotEmpty(idTipoSituacao)){
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma ");
		}else{
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma ");
		}
					 
		sql.append(	 " JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON addProgramaIes.id_add_foto_programa = addPrograma.id_add_foto_programa " +
					 " JOIN ppg_coleta.add_contexto addContexto ON ( " +
					 "	addContexto.id_add_foto_programa = addPrograma.id_add_foto_programa " +
					 "	AND COALESCE(addContexto.id_linha_pesquisa, 0) > 0 " +
					 "	AND COALESCE(addContexto.id_area_concentracao, 0) > 0 " +
					 "	AND COALESCE(addContexto.id_projeto, 0) = 0 " +
					 "	AND addContexto.id_add_curso IS NULL " +
					 " ) " +
					 " JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addPrograma.ID_CALENDARIO_EVENTO " +
			
					" WHERE addProgramaIes.in_principal_programa_ies = :principal ");
		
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
		
		sql.append(" ORDER BY addPrograma.nm_programa, addPrograma.cd_programa, addContexto.nm_linha_pesquisa ");
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		q.setParameter("principal", Boolean.TRUE);
		
		if(isNotEmpty(idCalendario))
			q.setParameter("idCalendario", idCalendario);
		
		if(isNotEmpty(idTipoSituacao))
			q.setParameter("idTipoSituacao", idTipoSituacao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT addContexto.id_add_contexto)  " + sql);
			count.setParameter("principal", Boolean.TRUE);

			if(isNotEmpty(idCalendario))
				count.setParameter("idCalendario", idCalendario);
			
			if(isNotEmpty(idTipoSituacao))
				count.setParameter("idTipoSituacao", idTipoSituacao);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			AddContexto add = new AddContexto();
			
			add.setAddPrograma(new AddPrograma(parseLong(obj[i++])));
			add.getAddPrograma().setDataFoto(parseDate(obj[i++]));
			
			add.getAddPrograma().setCalendario(new CalendarioEvento(parseLong(obj[i++])));
			add.getAddPrograma().getCalendario().setDenominacao(parseString(obj[i++]));
			add.getAddPrograma().getCalendario().setAnoBase(parseInteger(obj[i++]));
			
			add.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
			add.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			add.getAddPrograma().setNomeAreaAvaliacao(parseString(obj[i++]));

			add.getAddPrograma().setAddProgramaIesPrincipal(new AddProgramaIes());
			add.getAddPrograma().getAddProgramaIesPrincipal().setSiglaIes(parseString(obj[i++]));
			add.getAddPrograma().getAddProgramaIesPrincipal().setNomeIes(parseString(obj[i++]));
			
			add.setId(parseLong(obj[i++]));
			add.setNomeAreaConcentracao(parseString(obj[i++]));
			add.setNomeLinhaPesquisa(parseString(obj[i++]));
			
			linhas.add(add);
		}
			
		return linhas;
	}

	/**
	 * Consulta responsável por popular os projetos de pesquisa na foto
	 * @param idCalendario
	 * @param idsIes
	 * @param idsPrograma
	 * @param idsAreaAvaliacao
	 * @param paginacao
	 * @return
	 */
	public List<AddContexto> findGeralProjetos(long idCalendario, long[] idsIes, long[] idsPrograma, long[] idsAreaAvaliacao, long[] idsAreaConhecimento, long idTipoSituacao, PaginacaoListagem paginacao) {
		
		String select =	 " SELECT DISTINCT addPrograma.id_add_foto_programa, addPrograma.dh_foto, " +
						 " calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
						 " addPrograma.cd_programa, addPrograma.nm_programa, addPrograma.nm_area_avaliacao, " +
						 " addProgramaIes.sg_ies, addProgramaIes.nm_ies, " +
						 
						 " addContexto.id_add_contexto, addContexto.nm_area_concentracao, " +
						 " addContexto.nm_linha_pesquisa, addContexto.nm_projeto, " +
						 " addContexto.nm_natureza_projeto, addContexto.nm_tipo_situacao_atual, " +
						 " addContexto.dh_inicio ";
		
		StringBuilder sql = new StringBuilder();
		
		if(isNotEmpty(idTipoSituacao)){
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma ");
		}else{
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma ");
		}
		
		sql.append(	 " JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON addProgramaIes.id_add_foto_programa = addPrograma.id_add_foto_programa " +
					 " JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addPrograma.ID_CALENDARIO_EVENTO " +
					 " JOIN ppg_coleta.add_contexto addContexto ON ( " +
					 "	addContexto.id_add_foto_programa = addPrograma.id_add_foto_programa " +
					 "	AND COALESCE(addContexto.id_projeto, 0) <> 0 " +
					 "	AND addContexto.id_add_curso IS NULL " +
					 " ) " +
					 
					" WHERE addProgramaIes.in_principal_programa_ies = :principal ");

		
		if(isNotEmpty(idsIes)){
			sql.append(" AND EXISTS ( " +
					"	SELECT 1 " +
					"	FROM PPG_COLETA.ADD_FOTO_PROGRAMA_IES filtro " +
					"	WHERE filtro.id_add_foto_programa = addPrograma.id_add_foto_programa " + 
					"	AND " + SQLUtil.gerarStringIn("filtro.id_ies", idsIes) +
					" ) ");
		}
		
		if(isNotEmpty(idTipoSituacao)){
			sql.append(" AND addPrograma.tp_situacao = :idTipoSituacao ");
		}
		
		if(isNotEmpty(idsPrograma))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_programa", idsPrograma));
		
		if(isNotEmpty(idsAreaConhecimento))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_area", idsAreaConhecimento));
		
		if(isNotEmpty(idsAreaAvaliacao))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_area_avaliacao", idsAreaAvaliacao));

		if(isNotEmpty(idCalendario))
			sql.append(" AND addPrograma.id_calendario_evento = :idCalendario ");
		
		sql.append(" ORDER BY addPrograma.nm_programa, addPrograma.cd_programa, addContexto.nm_projeto ");
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		q.setParameter("principal", Boolean.TRUE);
		
		if(isNotEmpty(idCalendario))
			q.setParameter("idCalendario", idCalendario);
		
		if(isNotEmpty(idTipoSituacao))
			q.setParameter("idTipoSituacao", idTipoSituacao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT addContexto.id_add_contexto)  " + sql);
			count.setParameter("principal", Boolean.TRUE);

			if(isNotEmpty(idCalendario))
				count.setParameter("idCalendario", idCalendario);
			
			if(isNotEmpty(idTipoSituacao))
				count.setParameter("idTipoSituacao", idTipoSituacao);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<AddContexto> projetos = new ArrayList<AddContexto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			AddContexto add = new AddContexto();
			
			add.setAddPrograma(new AddPrograma(parseLong(obj[i++])));
			add.getAddPrograma().setDataFoto(parseDate(obj[i++]));
			
			add.getAddPrograma().setCalendario(new CalendarioEvento(parseLong(obj[i++])));
			add.getAddPrograma().getCalendario().setDenominacao(parseString(obj[i++]));
			add.getAddPrograma().getCalendario().setAnoBase(parseInteger(obj[i++]));
			
			add.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
			add.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			add.getAddPrograma().setNomeAreaAvaliacao(parseString(obj[i++]));

			add.getAddPrograma().setAddProgramaIesPrincipal(new AddProgramaIes());
			add.getAddPrograma().getAddProgramaIesPrincipal().setSiglaIes(parseString(obj[i++]));
			add.getAddPrograma().getAddProgramaIesPrincipal().setNomeIes(parseString(obj[i++]));
			
			add.setId(parseLong(obj[i++]));
			add.setNomeAreaConcentracao(parseString(obj[i++]));
			add.setNomeLinhaPesquisa(parseString(obj[i++]));
			add.setNomeProjeto(parseString(obj[i++]));
			add.setNomeNaturezaProjeto(parseString(obj[i++]));
			add.setNomeTipoSituacaoAtual(parseString(obj[i++]));
			add.setDataInicio(parseDate(obj[i++]));
			
			projetos.add(add);
		}
			
		return projetos;
	}
	
	public List<AddContexto> findByIdAddFotoPrograma(Long idAddFotoPrograma) {
		String sql = " SELECT ID_ADD_CONTEXTO, NM_LINHA_PESQUISA, DS_LINHA_PESQUISA, NM_AREA_CONCENTRACAO, DH_INICIO, DH_FIM, " +
			" NM_PROJETO, NM_NATUREZA_PROJETO, NM_TIPO_SITUACAO_ATUAL " +
			" FROM PPG_COLETA.ADD_CONTEXTO " +
			" WHERE ID_LINHA_PESQUISA != 0 AND ID_PROJETO != 0 " +
			" AND " + SQLUtil.gerarStringIn("ID_ADD_FOTO_PROGRAMA", idAddFotoPrograma);
		
		Query q = getEntityManager().createNativeQuery(sql);
		List<AddContexto> resultados = new ArrayList<AddContexto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AddContexto addContexto = new AddContexto(parseLong(obj[i++]));
			addContexto.setNomeLinhaPesquisa(parseString(obj[i++]));
			addContexto.setDescricaoLinhaPesquisa(parseString(obj[i++]));
			addContexto.setNomeAreaConcentracao(parseString(obj[i++]));
			addContexto.setDataInicioLinha(parseDate(obj[i++]));
			addContexto.setDataFimLinha(parseDate(obj[i++]));
			addContexto.setNomeProjeto(parseString(obj[i++]));
			addContexto.setNomeNaturezaProjeto(parseString(obj[i++]));
			addContexto.setNomeTipoSituacaoAtual(parseString(obj[i++]));
			
			resultados.add(addContexto);
		}
		
		return resultados;
	}
	
	public List<AddContexto> findProjetosByIds(List<Long> idsAddContexto) {
		String sql = " SELECT addContexto.ID_ADD_CONTEXTO, addContexto.ID_PROJETO, addPrograma.ID_PROGRAMA, addPrograma.NM_PROGRAMA, addContexto.NM_PROJETO, " +
			" addContexto.NM_LINHA_PESQUISA, addContexto.NM_AREA_CONCENTRACAO, addContexto.DH_INICIO, addContexto.NM_NATUREZA_PROJETO, " +
			" addContexto.NM_TIPO_SITUACAO_ATUAL, addContexto.DT_SITUACAO_ATUAL, addContexto.DS_PROJETO, addContexto.QT_ALUNO_ESPECIALIZACAO" +
			" FROM PPG_COLETA.ADD_CONTEXTO addContexto " +
			" LEFT JOIN PPG_COLETA.ADD_FOTO_PROGRAMA addPrograma ON addPrograma.ID_ADD_FOTO_PROGRAMA = addContexto.ID_ADD_FOTO_PROGRAMA " +
			" WHERE " + SQLUtil.gerarStringIn("addContexto.ID_ADD_CONTEXTO", idsAddContexto) +
			" ORDER BY addContexto.ID_ADD_CONTEXTO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		List<AddContexto> resultados = new ArrayList<AddContexto>();
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AddContexto addContexto = new AddContexto(parseLong(obj[i++]));
			addContexto.setIdProjeto(parseLong(obj[i++]));
			addContexto.setAddPrograma(new AddPrograma(parseLong(obj[i++])));
			addContexto.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			addContexto.setNomeProjeto(parseString(obj[i++]));
			addContexto.setNomeLinhaPesquisa(parseString(obj[i++]));
			addContexto.setNomeAreaConcentracao(parseString(obj[i++]));
			addContexto.setDataInicio(parseDate(obj[i++]));
			addContexto.setNomeNaturezaProjeto(parseString(obj[i++]));
			addContexto.setNomeTipoSituacaoAtual(parseString(obj[i++]));
			addContexto.setDataSituacaoAtual(parseDate(obj[i++]));
			addContexto.setDescricaoProjeto(parseString(obj[i++]));
			addContexto.setQtdAlunosEspecializacao(parseLong(obj[i++]));
			
			resultados.add(addContexto);
		}
		
		return resultados;
	}
	
	public List<AddContexto> findAreaConcentracaoByProgramaInstituicaoAnoBase(long programaId, long iesId, List<Integer> anos) {
		String sql = " SELECT contexto.ID_ADD_CONTEXTO, contexto.ID_AREA_CONCENTRACAO, contexto.NM_AREA_CONCENTRACAO " + 
					 " FROM PPG_COLETA.ADD_CONTEXTO contexto " + 
					 DaoHelper.getFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase("contexto.ID_ADD_FOTO_PROGRAMA", null, true, null) +
					 " AND COALESCE(contexto.ID_AREA_CONCENTRACAO,0) > 0 ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		DaoHelper.setFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase(q, programaId, iesId, anos, true,null);
		
		List<Object[]> list = q.getResultList();
		List<AddContexto> result = new ArrayList<AddContexto>();
		
		for (Object[] obj : list) {
			int i = 0;
			AddContexto contexto = new AddContexto(parseLong(obj[i++]));
			contexto.setIdAreaConcentracao(parseLong(obj[i++]));
			contexto.setNomeAreaConcentracao(parseString(obj[i++]));
			
			result.add(contexto);
		}
		
		return result;
	}
	
	public List<AddContexto> findLinhaPesquisaByProgramaInstituicaoAnoBase(long programaId, long iesId, List<Integer> anos) {
		String sql = " SELECT contexto.ID_ADD_CONTEXTO, contexto.ID_AREA_CONCENTRACAO, " +
					 "		contexto.ID_LINHA_PESQUISA, contexto.NM_LINHA_PESQUISA " + 
					 " FROM PPG_COLETA.ADD_CONTEXTO contexto " + 
					 DaoHelper.getFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase("contexto.ID_ADD_FOTO_PROGRAMA", null, true, null) +
					 " AND contexto.ID_LINHA_PESQUISA IS NOT NULL ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		DaoHelper.setFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase(q, programaId, iesId, anos, true,null);
		
		List<Object[]> list = q.getResultList();
		List<AddContexto> result = new ArrayList<AddContexto>();
		
		for (Object[] obj : list) {
			int i = 0;
			AddContexto contexto = new AddContexto(parseLong(obj[i++]));
			contexto.setIdAreaConcentracao(parseLong(obj[i++]));
			contexto.setIdLinhaPesquisa(parseLong(obj[i++]));
			contexto.setNomeLinhaPesquisa(parseString(obj[i++]));
			
			result.add(contexto);
		}
		
		return result;
	}
	
	public List<AddContexto> findProjetoPesquisaByProgramaInstituicaoAnoBase(long programaId, long iesId, List<Integer> anos) {
		String sql = " SELECT contexto.ID_ADD_CONTEXTO, contexto.ID_PROJETO, contexto.NM_PROJETO " + 
					 " FROM PPG_COLETA.ADD_CONTEXTO contexto " + 
					 DaoHelper.getFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase("contexto.ID_ADD_FOTO_PROGRAMA", null, true, null) +
					 " AND contexto.ID_PROJETO IS NOT NULL ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		DaoHelper.setFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase(q, programaId, iesId, anos, true,null);
		
		List<Object[]> list = q.getResultList();
		List<AddContexto> result = new ArrayList<AddContexto>();
		
		for (Object[] obj : list) {
			int i = 0;
			AddContexto contexto = new AddContexto(parseLong(obj[i++]));
			contexto.setIdProjeto(parseLong(obj[i++]));
			contexto.setNomeProjeto(parseString(obj[i++]));
			
			result.add(contexto);
		}
		
		return result;
	}
	
	public List<AddContexto> findByProgramaInstituicaoAnoBase(long programaId, long iesId, List<Integer> anos) {
		String sql = " SELECT contexto.ID_ADD_CONTEXTO, " +
					 "		  contexto.ID_AREA_CONCENTRACAO, contexto.NM_AREA_CONCENTRACAO, " + 
					 "		  contexto.ID_LINHA_PESQUISA, contexto.NM_LINHA_PESQUISA, " +
					 "		  contexto.ID_PROJETO, contexto.NM_PROJETO " + 
					 " FROM PPG_COLETA.ADD_CONTEXTO contexto " +
					DaoHelper.getFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase("contexto.ID_ADD_FOTO_PROGRAMA", null, true, null);
		
		Query q = getEntityManager().createNativeQuery(sql);
		DaoHelper.setFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase(q, programaId, iesId, anos, true,null);
		
		List<Object[]> list = q.getResultList();
		List<AddContexto> result = new ArrayList<AddContexto>();
		
		for (Object[] obj : list) {
			int i = 0;
			AddContexto contexto = new AddContexto(parseLong(obj[i++]));
			contexto.setIdAreaConcentracao(parseLong(obj[i++]));
			contexto.setNomeAreaConcentracao(parseString(obj[i++]));
			contexto.setIdLinhaPesquisa(parseLong(obj[i++]));
			contexto.setNomeLinhaPesquisa(parseString(obj[i++]));
			contexto.setIdProjeto(parseLong(obj[i++]));
			contexto.setNomeProjeto(parseString(obj[i++]));
			
			result.add(contexto);
		}
		
		return result;
	}
}
