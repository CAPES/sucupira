package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCurso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplina;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplinaTurmaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddEgresso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPosDoc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;

public class AddDisciplinaTurmaDocenteDao extends GenericDao {

	/**
	 * Consulta responsável por pesquisr por turmas na foto
	 * @param idCalendario
	 * @param idsIes
	 * @param idsPrograma
	 * @param idsAreaAvaliacao
	 * @param paginacao
	 * @return
	 */
	public List<AddDisciplinaTurmaDocente> findGeralTurmas(long idCalendario, long[] idsIes, long[] idsPrograma, long[] idsAreaAvaliacao, long[] idsAreaConhecimento, long idTipoSituacao, PaginacaoListagem paginacao) {
		
		String select =	 " SELECT addPrograma.id_add_foto_programa, addPrograma.dh_foto, " +
						 " calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
						 " addPrograma.cd_programa, addPrograma.nm_programa, addPrograma.nm_area_avaliacao, " +
						 " addProgramaIes.sg_ies, addProgramaIes.nm_ies, " +
						 
						 " addCurso.nm_curso, addCurso.cd_curso, " +
						 " addCurso.NM_GRAU_ACADEMICO, " +
						 " addTurma.cd_regime_letivo, addTurma.tx_sub_titulo, " +
						 " addDisciplina.nm_disciplina, " +
						 
						 " addTurma.in_responsavel_turma, " +
						 " addDocente.id_add_docente, addDocente.NM_DOCENTE, " +
						 " addParticipante.id_add_participante_externo, addParticipante.nm_participante_externo, " +
						 " addPosDoc.ID_ADD_POS_DOC, addPosDoc.NM_PESSOA_POS_DOC, " +
                         " addEgresso.ID_ADD_EGRESSO, addEgresso.NM_PESSOA as nm_egresso, " +


						 " addDiscente.id_add_discente, addDiscente.nm_discente, addDiscente.NM_GRAU_ACADEMICO as nm_grau_discente ";
		
		StringBuilder sql = new StringBuilder();
		
		if(isNotEmpty(idTipoSituacao)){
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma ");
		}else{
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma ");
		}
		
					 //Disciplina
		sql.append(	 " LEFT JOIN ppg_coleta.add_disciplina_turma_docente addTurma ON addTurma.id_add_foto_programa = addPrograma.id_add_foto_programa " +
					 " LEFT JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON addProgramaIes.id_add_foto_programa_ies = addTurma.id_add_foto_programa_ies " +
					 " LEFT JOIN ppg_coleta.add_disciplina addDisciplina ON addDisciplina.id_add_disciplina = addTurma.id_add_disciplina " +
					 " LEFT JOIN ppg_coleta.add_curso addCurso ON addCurso.id_add_curso = addDisciplina.id_add_curso " +
					 
					 //Participantes da Turma
					 " LEFT JOIN ppg_coleta.add_discente addDiscente ON addDiscente.id_add_discente = addTurma.id_add_discente  " +
					 " LEFT JOIN ppg_coleta.add_docente addDocente ON addDocente.ID_ADD_DOCENTE = addTurma.ID_ADD_DOCENTE  " +
					 " LEFT JOIN ppg_coleta.add_participante_externo addParticipante ON addParticipante.ID_ADD_PARTICIPANTE_EXTERNO = addTurma.ID_ADD_PARTICIPANTE_EXTERNO  " +
					 " LEFT JOIN PPG_COLETA.ADD_POS_DOC addPosDoc ON addPosDoc.ID_ADD_POS_DOC = addTurma.ID_ADD_POS_DOC " +
                     " LEFT JOIN PPG_COLETA.ADD_EGRESSO addEgresso ON addEgresso.ID_ADD_EGRESSO = addTurma.ID_ADD_EGRESSO " +
					 
					 " JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addPrograma.ID_CALENDARIO_EVENTO " +
					 
					 " WHERE ( " +
					 "	addTurma.id_add_discente IS NOT NULL" +
					 "	OR addTurma.ID_ADD_DOCENTE IS NOT NULL " +
					 "	OR addTurma.ID_ADD_PARTICIPANTE_EXTERNO IS NOT NULL " +
					 " 	OR addTurma.ID_ADD_POS_DOC IS NOT NULL " +
					 " ) ");
		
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
		
		List<AddDisciplinaTurmaDocente> turmas = new ArrayList<AddDisciplinaTurmaDocente>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			AddDisciplinaTurmaDocente addTurma = new AddDisciplinaTurmaDocente();
			addTurma.setAddPrograma(new AddPrograma());
			addTurma.setAddProgramaIes(new AddProgramaIes());
			addTurma.setAddDisciplina(new AddDisciplina());
			addTurma.getAddDisciplina().setAddCurso(new AddCurso());
			
			addTurma.getAddPrograma().setId(parseLong(obj[i++]));
			addTurma.getAddPrograma().setDataFoto(parseDate(obj[i++]));
			
			addTurma.getAddPrograma().setCalendario(new CalendarioEvento(parseLong(obj[i++])));
			addTurma.getAddPrograma().getCalendario().setDenominacao(parseString(obj[i++]));
			addTurma.getAddPrograma().getCalendario().setAnoBase(parseInteger(obj[i++]));
			
			addTurma.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
			addTurma.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			addTurma.getAddPrograma().setNomeAreaAvaliacao(parseString(obj[i++]));
			addTurma.getAddProgramaIes().setSiglaIes(parseString(obj[i++]));
			addTurma.getAddProgramaIes().setNomeIes(parseString(obj[i++]));
			
			addTurma.getAddDisciplina().getAddCurso().setNome(parseString(obj[i++]));
			addTurma.getAddDisciplina().getAddCurso().setCodigo(parseString(obj[i++]));
			addTurma.getAddDisciplina().getAddCurso().setNmGrauAcademico(parseString(obj[i++]));
			
			addTurma.setCodigoRegimeLetivo(parseInteger(obj[i++]));
			addTurma.setNomeTurma(parseString(obj[i++]));
			
			addTurma.getAddDisciplina().setNomeDisciplina(parseString(obj[i++]));
			
			addTurma.setResponsavelTurma(parseBoolean(obj[i++]));
			addTurma.setAddDocente(new AddDocente(parseLong(obj[i++])));
			addTurma.getAddDocente().setNome(parseString(obj[i++]));
			addTurma.setAddParticipanteExterno(new AddParticipanteExterno(parseLong(obj[i++])));
			addTurma.getAddParticipanteExterno().setNome(parseString(obj[i++]));

			addTurma.setAddPosDoc(new AddPosDoc(parseLong(obj[i++])));
			addTurma.getAddPosDoc().setNomePessoaPosDoc(parseString(obj[i++]));

            addTurma.setAddEgresso(new AddEgresso());
            addTurma.getAddEgresso().setId(parseLong(obj[i++]));
            addTurma.getAddEgresso().setNome(parseString(obj[i++]));


			addTurma.setAddDiscente(new AddDiscente(parseLong(obj[i++])));
			addTurma.getAddDiscente().setNome(parseString(obj[i++]));
			addTurma.getAddDiscente().setNmGrauAcademico(parseString(obj[i++]));
			
			turmas.add(addTurma);
		}
			
		return turmas;
	}
	
	public List<AddDisciplinaTurmaDocente> findByIdAddPrograma(Long idAddFotoPrograma) {
		String sql = " SELECT addTurma.ID_ADD_DISCIPLINA_TURMA_DOCENT, addTurma.CD_REGIME_LETIVO, addTurma.ANO_TURMA, addTurma.TX_SUB_TITULO, " +
			" addTurma.IN_RESPONSAVEL_TURMA, addTurma.QT_CARGA_HORARIA, " +
			" addProgramaIes.ID_ADD_FOTO_PROGRAMA_IES, addProgramaIes.NM_IES, addPrograma.ID_ADD_FOTO_PROGRAMA, addPrograma.NM_PROGRAMA, " +
			" addDisciplina.ID_ADD_DISCIPLINA, addDisciplina.NM_DISCIPLINA, addDisciplina.QT_CREDITO, addDisciplina.SG_DISCIPLINA, addDisciplina.NR_DISCIPLINA," +
			" addCurso.ID_ADD_CURSO, addCurso.NM_CURSO, addCurso.NM_GRAU_ACADEMICO, addCurso.NR_CREDITO_CARGA_HORARIA, " +
			" addDocente.ID_ADD_DOCENTE, addDocente.NM_DOCENTE, " +
			" addParticipante.ID_ADD_PARTICIPANTE_EXTERNO, addParticipante.NM_PARTICIPANTE_EXTERNO, " +
			" addPosDoc.ID_ADD_POS_DOC, addPosDoc.NM_PESSOA_POS_DOC, " +
            " addEgresso.ID_ADD_EGRESSO, addEgresso.NM_PESSOA " +
			" FROM PPG_COLETA.ADD_DISCIPLINA_TURMA_DOCENTE addTurma " +
			" LEFT JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addProgramaIes ON addProgramaIes.ID_ADD_FOTO_PROGRAMA_IES = addTurma.ID_ADD_FOTO_PROGRAMA_IES " +
			" LEFT JOIN PPG_COLETA.ADD_FOTO_PROGRAMA addPrograma ON addPrograma.ID_ADD_FOTO_PROGRAMA = addTurma.ID_ADD_FOTO_PROGRAMA " +
			" LEFT JOIN PPG_COLETA.ADD_DISCIPLINA addDisciplina ON addDisciplina.ID_ADD_DISCIPLINA = addTurma.ID_ADD_DISCIPLINA " +
			" LEFT JOIN PPG_COLETA.ADD_CURSO addCurso ON addCurso.ID_ADD_CURSO = addDisciplina.ID_ADD_CURSO " +
			" LEFT JOIN PPG_COLETA.ADD_DOCENTE addDocente ON addDocente.ID_ADD_DOCENTE = addTurma.ID_ADD_DOCENTE " +
			" LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO addParticipante ON addParticipante.ID_ADD_PARTICIPANTE_EXTERNO = addTurma.ID_ADD_PARTICIPANTE_EXTERNO " +
			" LEFT JOIN PPG_COLETA.ADD_POS_DOC addPosDoc ON addPosDoc.ID_ADD_POS_DOC = addTurma.ID_ADD_POS_DOC " +
            " LEFT JOIN PPG_COLETA.ADD_EGRESSO addEgresso ON addEgresso.ID_ADD_EGRESSO = addTurma.ID_ADD_EGRESSO " +
			" WHERE addPrograma.ID_ADD_FOTO_PROGRAMA = :idAddFotoPrograma " +
			" ORDER BY addTurma.ID_ADD_DISCIPLINA_TURMA_DOCENT, addTurma.TX_SUB_TITULO, addDocente.NM_DOCENTE, addParticipante.NM_PARTICIPANTE_EXTERNO, addPosDoc.NM_PESSOA_POS_DOC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idAddFotoPrograma", idAddFotoPrograma);
		List<AddDisciplinaTurmaDocente> resultados = new ArrayList<AddDisciplinaTurmaDocente>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AddDisciplinaTurmaDocente addTurma = new AddDisciplinaTurmaDocente();
			addTurma.setId(parseLong(obj[i++]));
			addTurma.setCodigoRegimeLetivo(parseInteger(obj[i++]));
			addTurma.setAnoBaseCalendario(parseLong(obj[i++]));
			addTurma.setNomeTurma(parseString(obj[i++]));
			addTurma.setResponsavelTurma(parseBoolean(obj[i++]));
			addTurma.setQtdCargaHoraria(parseLong(obj[i++]));
			
			addTurma.setAddProgramaIes(new AddProgramaIes(parseLong(obj[i++])));
			addTurma.getAddProgramaIes().setNomeIes(parseString(obj[i++]));
			
			addTurma.setAddPrograma(new AddPrograma(parseLong(obj[i++])));
			addTurma.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			
			addTurma.setAddDisciplina(new AddDisciplina(parseLong(obj[i++])));
			addTurma.getAddDisciplina().setNomeDisciplina(parseString(obj[i++]));
			addTurma.getAddDisciplina().setQtdCreditos(parseLong(obj[i++]));
			addTurma.getAddDisciplina().setSiglaDisciplina(parseString(obj[i++]));
			addTurma.getAddDisciplina().setNumeroDisciplina(parseString(obj[i++]));
			
			addTurma.getAddDisciplina().setAddCurso(new AddCurso(parseLong(obj[i++])));
			addTurma.getAddDisciplina().getAddCurso().setNome(parseString(obj[i++]));
			addTurma.getAddDisciplina().getAddCurso().setNmGrauAcademico(parseString(obj[i++]));
			addTurma.getAddDisciplina().getAddCurso().setCreditoCargaHoraria(parseLong(obj[i++]));
			
			addTurma.setAddDocente(new AddDocente(parseLong(obj[i++])));
			addTurma.getAddDocente().setNome(parseString(obj[i++]));
			addTurma.setAddParticipanteExterno(new AddParticipanteExterno(parseLong(obj[i++])));
			addTurma.getAddParticipanteExterno().setNome(parseString(obj[i++]));
			addTurma.setAddPosDoc(new AddPosDoc(parseLong(obj[i++])));
			addTurma.getAddPosDoc().setNomePessoaPosDoc(parseString(obj[i++]));

            addTurma.setAddEgresso(new AddEgresso());
            addTurma.getAddEgresso().setId(parseLong(obj[i++]));
            addTurma.getAddEgresso().setNome(parseString(obj[i++]));
			
			if (ValidatorUtil.isNotEmpty(addTurma.getAddDocente()) || ValidatorUtil.isNotEmpty(addTurma.getAddParticipanteExterno()) || ValidatorUtil.isNotEmpty(addTurma.getAddPosDoc()))
				resultados.add(addTurma);
		}
		
		return resultados;
	}
	
}
