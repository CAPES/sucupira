package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBolsaDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCurso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscenteAfastamento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPosDoc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;

/**
 * Responsável por realizar consultas sobre {@link AddDiscente}
 * @author Jusabe Samuel
 *
 */
public class AddDiscenteDao extends GenericDao{

	private static final long serialVersionUID = -1614336765766269960L;

	/**
	 * Consulta responsável por pesquisar por discentes na foto
	 * @param idCalendario
	 * @param idsIes
	 * @param idsPrograma
	 * @param idsAreaAvaliacao
	 * @param paginacao
	 * @return
	 */
	public List<AddDiscente> findGeral(long idCalendario, long[] idsIes, long[] idsPrograma, long[] idsAreaAvaliacao, long[] idsAreaConhecimento, long idTipoSituacao, PaginacaoListagem paginacao) {
		
		String select =	 " SELECT DISTINCT addPrograma.id_add_foto_programa, addPrograma.dh_foto, " +
						 " calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
						 " addPrograma.cd_programa, addPrograma.nm_programa, addPrograma.nm_area_avaliacao, " +
						 " addProgramaIes.sg_ies, addProgramaIes.nm_ies, " +
						 
						 " addDiscente.id_add_discente, addDiscente.nm_discente, " +
						 " addDiscente.NM_SITUACAO_DISCENTE, addDiscente.NM_GRAU_ACADEMICO, " +
						 " addDiscente.NM_RACA_COR, addDiscente.IN_NECESSIDADE_ESPECIAL, addDiscente.DT_MATRICULA, " +
						 " addDiscente.ID_TP_DISCENTE_SITUACAO, addDiscente.DT_SITUACAO_DISCENTE, " +
						 " COALESCE(afastamento.id_add_discente_afastamento, 0), " +
						 " afastamento.DS_MOTIVO_AFASTAMENTO, " +
						 " afastamento.DT_INICIO_MOTIVO_AFASTAMENTO, " +
						 " afastamento.DT_FIM_MOTIVO_AFASTAMENTO";
						
		StringBuilder sql = new StringBuilder();
		
		if(isNotEmpty(idTipoSituacao)){
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma ");
		}else{
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma ");
		}
		
		sql.append(	 " JOIN ppg_coleta.add_discente addDiscente ON addDiscente.id_add_foto_programa = addPrograma.id_add_foto_programa  " +
					 " JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON addProgramaIes.id_add_foto_programa_ies = addDiscente.id_add_foto_programa_ies " +
					 " JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addPrograma.ID_CALENDARIO_EVENTO " +
					 " LEFT JOIN ppg_coleta.ADD_DISCENTE_AFASTAMENTO afastamento ON afastamento.ID_ADD_DISCENTE = addDiscente.ID_ADD_DISCENTE " +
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
		
		sql.append(" ORDER BY addPrograma.nm_programa, addPrograma.cd_programa, addDiscente.nm_discente ");
		
		Query q = getEntityManager().createNativeQuery(select+sql.toString());
		
		if(isNotEmpty(idCalendario))
			q.setParameter("idCalendario", idCalendario);
		
		if(isNotEmpty(idTipoSituacao))
			q.setParameter("idTipoSituacao", idTipoSituacao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT addDiscente.id_add_discente)  " + sql.toString());

			if(isNotEmpty(idCalendario))
				count.setParameter("idCalendario", idCalendario);
			
			if(isNotEmpty(idTipoSituacao))
				count.setParameter("idTipoSituacao", idTipoSituacao);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<AddDiscente> discentes = new ArrayList<AddDiscente>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			AddDiscente addDiscente = new AddDiscente();
			addDiscente.setAddPrograma(new AddPrograma());
			addDiscente.setAddProgramaIes(new AddProgramaIes());
			addDiscente.setOrientadores(new ArrayList<AddOrientacao>());
			addDiscente.setAddDiscenteAfastamentos(new ArrayList<AddDiscenteAfastamento>());
			addDiscente.getAddPrograma().setId(parseLong(obj[i++]));
			addDiscente.getAddPrograma().setDataFoto(parseDate(obj[i++]));
			
			addDiscente.getAddPrograma().setCalendario(new CalendarioEvento(parseLong(obj[i++])));
			addDiscente.getAddPrograma().getCalendario().setDenominacao(parseString(obj[i++]));
			addDiscente.getAddPrograma().getCalendario().setAnoBase(parseInteger(obj[i++]));
			
			addDiscente.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
			addDiscente.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			addDiscente.getAddPrograma().setNomeAreaAvaliacao(parseString(obj[i++]));
			addDiscente.getAddProgramaIes().setSiglaIes(parseString(obj[i++]));
			addDiscente.getAddProgramaIes().setNomeIes(parseString(obj[i++]));
			
			addDiscente.setId(parseLong(obj[i++]));
			addDiscente.setNome(parseString(obj[i++]));
			addDiscente.setSituacao(parseString(obj[i++]));
			addDiscente.setNmGrauAcademico(parseString(obj[i++]));
			addDiscente.setNmRacaCor(parseString(obj[i++]));
			if (obj[i] == null) {
				i+=4;
			}else {
			addDiscente.setNecessidadeEspecial(parseBoolean(obj[i++]));
			addDiscente.setDataMatricula(parseDate(obj[i++]));
			addDiscente.setIdSituacao(parseLong(obj[i++]));
			addDiscente.setDataSituacao(parseDate(obj[i++]));
			}
			AddDiscenteAfastamento  addDiscenteAfastamento = new AddDiscenteAfastamento();
			addDiscenteAfastamento.setId(parseLong(obj[i++]));
			if(addDiscenteAfastamento.getId() > 0) {
				addDiscenteAfastamento.setDsMotivoAfastamento(parseString(obj[i++]));
				addDiscenteAfastamento.setDtInicioAfastamento(parseDate(obj[i++]));
				addDiscenteAfastamento.setDtFimAfastamento(parseDate(obj[i++]));
			}
			if(!discentes.contains(addDiscente))
				discentes.add(addDiscente);
			
			int index = discentes.indexOf(addDiscente);
			if(addDiscenteAfastamento.getId() > 0 && !discentes.get(index).getAddDiscenteAfastamentos().contains(addDiscenteAfastamento)) {
				discentes.get(index).getAddDiscenteAfastamentos().add(addDiscenteAfastamento);
			}
		}
			
		return discentes;
	}
	
	public List<AddDiscente> findByIds(List<Long> idsDiscente, boolean portalPublico) {
		String sql = " SELECT addDiscente.ID_ADD_DISCENTE, addDiscente.NM_DISCENTE, ";
		if (!portalPublico)
			sql += " addDiscente.NM_TP_IDENTIFICADOR_DISCENTE, addDiscente.NR_DOCUMENTO_DISCENTE,  addDiscente.DT_NASCIMENTO_DISCENTE, addDiscente.NR_ORCID_DISCENTE, ";
		sql += " addDiscente.ID_PESSOA, addDiscente.ID_TP_DISCENTE_SITUACAO, addDiscente.TP_SEXO_DISCENTE, addDiscente.NM_PAIS_NACIONALIDADE_DISCENTE, addDiscente.NM_ABNT, addDiscente.DS_EMAIL_DISCENTE, addDiscente.NM_RACA_COR, addDiscente.IN_NECESSIDADE_ESPECIAL," +
			" addDiscente.NM_GRAU_ACADEMICO, addCurso.ID_ADD_CURSO, addCurso.NM_CURSO, addDiscente.DT_MATRICULA, addDiscente.NM_SITUACAO_DISCENTE, addDiscente.DT_SITUACAO_DISCENTE,  " +
			" addDiscente.IN_AUTORIZA_COMPL_FINANCEIRA, addOrientador.ID_ADD_ORIENTACAO, addDocente.ID_ADD_DOCENTE, addDocente.NM_DOCENTE, addParticipante.ID_ADD_PARTICIPANTE_EXTERNO, " +
			" addParticipante.NM_PARTICIPANTE_EXTERNO, addPosDoc.ID_ADD_POS_DOC, addPosDoc.NM_PESSOA_POS_DOC, addOrientador.DT_INICIO_ORIENTACAO, addOrientador.DT_FIM_ORIENTACAO, addOrientador.IN_PRINCIPAL, " +
			" addBolsa.ID_ADD_BOLSA_DISCENTE, addBolsa.NM_FINANCIADOR, addBolsa.SG_PROGRAMA_CAPES, addBolsa.SG_IES, addBolsa.NM_IES, addBolsa.DS_SITUACAO, " +
			" addBolsa.DT_INICIO, addBolsa.DT_FIM, addBolsa.NM_MODALIDADE_BOLSA, addBolsa.TP_BOLSA " +
			" FROM PPG_COLETA.ADD_DISCENTE addDiscente " +
			" LEFT JOIN PPG_COLETA.ADD_CURSO addCurso ON addCurso.ID_ADD_CURSO = addDiscente.ID_ADD_CURSO " +
			" LEFT JOIN PPG_COLETA.ADD_ORIENTACAO addOrientador ON addOrientador.ID_ADD_DISCENTE = addDiscente.ID_ADD_DISCENTE " +
			" LEFT JOIN PPG_COLETA.ADD_DOCENTE addDocente ON addDocente.ID_ADD_DOCENTE = addOrientador.ID_ADD_DOCENTE " +
			" LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO addParticipante ON addParticipante.ID_ADD_PARTICIPANTE_EXTERNO = addOrientador.ID_ADD_PARTICIPANTE_EXTERNO " +
			" LEFT JOIN PPG_COLETA.ADD_POS_DOC addPosDoc ON addPosDoc.ID_ADD_POS_DOC = addOrientador.ID_ADD_POS_DOC  " +
			" LEFT JOIN PPG_COLETA.ADD_BOLSA_DISCENTE addBolsa ON addBolsa.ID_ADD_DISCENTE = addDiscente.ID_ADD_DISCENTE " +
			" WHERE " + SQLUtil.gerarStringIn("addDiscente.ID_ADD_DISCENTE", idsDiscente) +
			" ORDER BY addDiscente.NM_DISCENTE ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		List<AddDiscente> resultados = new ArrayList<AddDiscente>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AddDiscente addDiscente = new AddDiscente(parseLong(obj[i++]));
			addDiscente.setNome(parseString(obj[i++]));
			if (!portalPublico) {
				addDiscente.setTipoDocumento(parseString(obj[i++]));
				addDiscente.setNumeroDocumento(parseString(obj[i++]));
				addDiscente.setDataNascimento(parseDate(obj[i++]));
				addDiscente.setNumeroORCid(parseString(obj[i++]));
			}
			addDiscente.setIdPessoa(parseLong(obj[i++]));
			addDiscente.setIdSituacao(parseLong(obj[i++]));
			addDiscente.setSexo(parseString(obj[i++]));
			addDiscente.setPaisNacionalidade(parseString(obj[i++]));
			addDiscente.setAbreviatura(parseString(obj[i++]));
			addDiscente.setEmail(parseString(obj[i++]));
			addDiscente.setNmRacaCor(parseString(obj[i++]));
			if (obj[i] == null)
				i++;
			else
				addDiscente.setNecessidadeEspecial(parseBoolean(obj[i++]));
			addDiscente.setNmGrauAcademico(parseString(obj[i++]));
			
			addDiscente.setAddCurso(new AddCurso(parseLong(obj[i++])));
			addDiscente.getAddCurso().setNome(parseString(obj[i++]));
			
			addDiscente.setDataMatricula(parseDate(obj[i++]));
			addDiscente.setSituacao(parseString(obj[i++]));
			addDiscente.setDataSituacao(parseDate(obj[i++]));
			addDiscente.setAutorizaComplFinanceira(parseBoolean(obj[i++]));
			
			addDiscente.setAddOrientacao(new AddOrientacao(parseLong(obj[i++])));
			addDiscente.getAddOrientacao().setAddDocente(new AddDocente(parseLong(obj[i++])));
			addDiscente.getAddOrientacao().getAddDocente().setNome(parseString(obj[i++]));
			addDiscente.getAddOrientacao().setAddParticipante(new AddParticipanteExterno());
			addDiscente.getAddOrientacao().getAddParticipante().setId(parseLong(obj[i++]));
			addDiscente.getAddOrientacao().getAddParticipante().setNome(parseString(obj[i++]));
			addDiscente.getAddOrientacao().setAddPosDoc(new AddPosDoc(parseLong(obj[i++])));
			addDiscente.getAddOrientacao().getAddPosDoc().setNomePessoaPosDoc(parseString(obj[i++]));
			addDiscente.getAddOrientacao().setDataInicio(parseDate(obj[i++]));
			addDiscente.getAddOrientacao().setDataFim(parseDate(obj[i++]));
			addDiscente.getAddOrientacao().setPrincipal(parseBoolean(obj[i++]));
			
			AddBolsaDiscente addBolsa = new AddBolsaDiscente();
			addBolsa.setId(parseLong(obj[i++]));
			addBolsa.setNomeFinanciador(parseString(obj[i++]));
			addBolsa.setSgProgramaCapes(parseString(obj[i++]));
			addBolsa.setSgIes(parseString(obj[i++]));
			addBolsa.setNmIes(parseString(obj[i++]));
			addBolsa.setSituacao(parseString(obj[i++]));
			addBolsa.setDataInicio(parseDate(obj[i++]));
			addBolsa.setDataFim(parseDate(obj[i++]));
			addBolsa.setModalidadeBolsa(parseString(obj[i++]));
			addBolsa.setTipoBolsa(parseLong(obj[i++]));
			
			if (!resultados.contains(addDiscente)) {
				addDiscente.setBolsas(new ArrayList<AddBolsaDiscente>());
				addDiscente.getBolsas().add(addBolsa);
				resultados.add(addDiscente);
			} else if (resultados.contains(addDiscente) && ValidatorUtil.isEmpty((resultados.get(resultados.indexOf(addDiscente)).getBolsas()))) {
				resultados.get(resultados.indexOf(addDiscente)).setBolsas(new ArrayList<AddBolsaDiscente>());
				resultados.get(resultados.indexOf(addDiscente)).getBolsas().add(addBolsa);
			} else if (resultados.contains(addDiscente) && ValidatorUtil.isNotEmpty((resultados.get(resultados.indexOf(addDiscente)).getBolsas())))
				resultados.get(resultados.indexOf(addDiscente)).getBolsas().add(addBolsa);
				
		}
		
		return resultados;
	}
	
	public Map<Long, AddDiscente> findParticipacoesDiscenteByPessoaPrograma(long idPrograma, long idPessoa){
		
		String sql = 	" SELECT discente.ID_DISCENTE, discente.NM_GRAU_ACADEMICO, discente.NM_SITUACAO_DISCENTE, discente.DT_SITUACAO_DISCENTE " + 
						" FROM PPG_COLETA.ADD_DISCENTE discente " + 
						" JOIN PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT foto ON foto.ID_ADD_FOTO_PROGRAMA = discente.ID_ADD_FOTO_PROGRAMA " + 
						" JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON foto.ID_CALENDARIO_EVENTO = calendario.ID_CALENDARIO_EVENTO " + 
						" WHERE discente.ID_PESSOA = :idPessoa " + 
						" AND foto.TP_SITUACAO = :sitHomologadaProReitor " + 
						" AND (foto.ID_PROGRAMA = :idPrograma OR :idPrograma = 0) " + 
						" ORDER BY calendario.AN_BASE DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("sitHomologadaProReitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		List<Object[]> lista = q.getResultList();
		Map<Long,AddDiscente> mapa = new HashMap<>();
		
		for (Object[] obj: lista) {
			
			int i = 0;
			
			long idDiscente = parseLong(obj[i++]);
			if (!mapa.containsKey(idDiscente)) {
				AddDiscente addDiscente = new AddDiscente();
				addDiscente.setIdDiscente(idDiscente);
				addDiscente.setNmGrauAcademico(parseString(obj[i++]));
				addDiscente.setSituacao(parseString(obj[i++]));
				addDiscente.setDataSituacao(parseDate(obj[i++]));
				
				mapa.put(idDiscente, addDiscente);
			}
			
		}
		
		return mapa;
	}
	
}
