package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCurso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplina;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;

/**
 * Responsável por realizar as consultas sobre {@link AddDisciplina}
 * @author Jusabe Samuel
 *
 */
public class AddDisciplinaDao extends GenericDao{

	/**
	 * Consulta responsável por pesquisaer as disciplinas na foto
	 * @param idCalendario
	 * @param idsIes
	 * @param idsPrograma
	 * @param idsAreaAvaliacao
	 * @param paginacao
	 * @return
	 */
	public List<AddDisciplina> findGeral(long idCalendario, long[] idsIes, long[] idsPrograma, long[] idsAreaAvaliacao, long[] idsAreaConhecimento, long idTipoSituacao, PaginacaoListagem paginacao) {
		
		String select =	 " SELECT addPrograma.id_add_foto_programa, addPrograma.dh_foto, " +
						 " calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
						 " addPrograma.cd_programa, addPrograma.nm_programa, addPrograma.nm_area_avaliacao, " +
						 " addProgramaIes.sg_ies, addProgramaIes.nm_ies, " +
						 
						 " addCurso.nm_curso, addCurso.cd_curso, " +
						 " addCurso.NM_GRAU_ACADEMICO, " +
						 " addDisciplina.nm_disciplina, addDisciplina.qt_credito ";
		
		StringBuilder sql = new StringBuilder();
		
		if(isNotEmpty(idTipoSituacao)){
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma ");
		}else{
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma ");
		}
		
		sql.append(	 " LEFT JOIN ppg_coleta.add_disciplina addDisciplina ON addDisciplina.id_add_foto_programa = addPrograma.id_add_foto_programa " +
					 " LEFT JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON addProgramaIes.id_add_foto_programa_ies = addDisciplina.id_add_foto_programa_ies " +
					 " LEFT JOIN ppg_coleta.add_curso addCurso ON addCurso.id_add_curso = addDisciplina.id_add_curso " +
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
		
		if(isNotEmpty(idsAreaConhecimento))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_area", idsAreaConhecimento));
		
		if(isNotEmpty(idsAreaAvaliacao))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_area_avaliacao", idsAreaAvaliacao));

		if(isNotEmpty(idCalendario))
			sql.append(" AND addPrograma.id_calendario_evento = :idCalendario ");
		
		sql.append(" ORDER BY addPrograma.nm_programa, addPrograma.cd_programa, addDisciplina.nm_disciplina ");
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		
		if(isNotEmpty(idCalendario))
			q.setParameter("idCalendario", idCalendario);
		
		if(isNotEmpty(idTipoSituacao))
			q.setParameter("idTipoSituacao", idTipoSituacao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(addPrograma.id_add_foto_programa)  " + sql);

			if(isNotEmpty(idCalendario))
				count.setParameter("idCalendario", idCalendario);
			
			if(isNotEmpty(idTipoSituacao))
				count.setParameter("idTipoSituacao", idTipoSituacao);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<AddDisciplina> disciplinas = new ArrayList<AddDisciplina>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			AddDisciplina addDisciplina = new AddDisciplina();
			addDisciplina.setAddPrograma(new AddPrograma());
			addDisciplina.setAddProgramaIes(new AddProgramaIes());
			addDisciplina.setAddCurso(new AddCurso());
			
			addDisciplina.getAddPrograma().setId(parseLong(obj[i++]));
			addDisciplina.getAddPrograma().setDataFoto(parseDate(obj[i++]));
			
			addDisciplina.getAddPrograma().setCalendario(new CalendarioEvento(parseLong(obj[i++])));
			addDisciplina.getAddPrograma().getCalendario().setDenominacao(parseString(obj[i++]));
			addDisciplina.getAddPrograma().getCalendario().setAnoBase(parseInteger(obj[i++]));
			
			addDisciplina.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
			addDisciplina.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			addDisciplina.getAddPrograma().setNomeAreaAvaliacao(parseString(obj[i++]));
			addDisciplina.getAddProgramaIes().setSiglaIes(parseString(obj[i++]));
			addDisciplina.getAddProgramaIes().setNomeIes(parseString(obj[i++]));
			
			addDisciplina.getAddCurso().setNome(parseString(obj[i++]));
			addDisciplina.getAddCurso().setCodigo(parseString(obj[i++]));
			addDisciplina.getAddCurso().setNmGrauAcademico(parseString(obj[i++]));
			
			addDisciplina.setNomeDisciplina(parseString(obj[i++]));
			addDisciplina.setQtdCreditos(parseLong(obj[i++]));
			
			disciplinas.add(addDisciplina);
		}
			
		return disciplinas;
	}
	
	public List<AddDisciplina> findByIds(List<Long> idsDisciplina) {
		String sql = " SELECT addDisciplina.ID_ADD_DISCIPLINA, addDisciplina.NM_DISCIPLINA, addDisciplina.SG_DISCIPLINA, addDisciplina.NR_DISCIPLINA, " +
			" addDisciplina.QT_CREDITO, addDisciplina.DH_INICIO, addDisciplina.DH_FIM, addDisciplina.IN_OBRIGATORIA, addDisciplina.TX_EMENTA, addDisciplina.TX_BIBLIOGRAFIA, " +
			" addCurso.ID_ADD_CURSO, addCurso.NM_CURSO, addCurso.NM_GRAU_ACADEMICO, addCurso.NR_CREDITO_CARGA_HORARIA, addProgramaIes.ID_ADD_FOTO_PROGRAMA_IES, addProgramaIes.NM_IES," +
			" addPrograma.ID_ADD_FOTO_PROGRAMA, addPrograma.NM_PROGRAMA" +
			" FROM PPG_COLETA.ADD_DISCIPLINA addDisciplina " +
			" LEFT JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addProgramaIes ON addProgramaIes.ID_ADD_FOTO_PROGRAMA = addDisciplina.ID_ADD_FOTO_PROGRAMA " +
			" LEFT JOIN PPG_COLETA.ADD_FOTO_PROGRAMA addPrograma ON addPrograma.ID_ADD_FOTO_PROGRAMA = addDisciplina.ID_ADD_FOTO_PROGRAMA " +
			" LEFT JOIN PPG_COLETA.ADD_CURSO addCurso ON addCurso.ID_ADD_FOTO_PROGRAMA = addDisciplina.ID_ADD_FOTO_PROGRAMA " +
			" WHERE " + SQLUtil.gerarStringIn("addDisciplina.ID_ADD_DISCIPLINA", idsDisciplina) +
			" ORDER BY addDisciplina.ID_ADD_DISCIPLINA, addDisciplina.NM_DISCIPLINA, addCurso.NM_GRAU_ACADEMICO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		List<AddDisciplina> resultados = new ArrayList<AddDisciplina>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AddDisciplina addDisciplina = new AddDisciplina(parseLong(obj[i++]));
			addDisciplina.setNomeDisciplina(parseString(obj[i++]));
			addDisciplina.setSiglaDisciplina(parseString(obj[i++]));
			addDisciplina.setNumeroDisciplina(parseString(obj[i++]));
			addDisciplina.setQtdCreditos(parseLong(obj[i++]));
			addDisciplina.setDataInicio(parseDate(obj[i++]));
			addDisciplina.setDataFim(parseDate(obj[i++]));
			addDisciplina.setObrigatoria(parseBoolean(obj[i++]));
			addDisciplina.setEmenta(parseString(obj[i++]));
			addDisciplina.setBibliografia(parseString(obj[i++]));
			
			addDisciplina.setAddCurso(new AddCurso(parseLong(obj[i++])));
			addDisciplina.getAddCurso().setNome(parseString(obj[i++]));
			addDisciplina.getAddCurso().setNmGrauAcademico(parseString(obj[i++]));
			addDisciplina.getAddCurso().setCreditoCargaHoraria(parseLong(obj[i++]));
			
			addDisciplina.setAddProgramaIes(new AddProgramaIes(parseLong(obj[i++])));
			addDisciplina.getAddProgramaIes().setNomeIes(parseString(obj[i++]));
			
			addDisciplina.setAddPrograma(new AddPrograma(parseLong(obj[i++])));
			addDisciplina.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			
			resultados.add(addDisciplina);
		}
		
		return resultados;
	}
	
}
