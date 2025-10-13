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
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTipoParticipacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;

public class AddParticipanteExternoDao extends GenericDao {

	private static final long serialVersionUID = 8175848290627505552L;

	/**
	 * Consulta responsável por pesquisar por participante externo na foto
	 * @param idCalendario
	 * @param idsIes
	 * @param idsPrograma
	 * @param idsAreaAvaliacao
	 * @param paginacao
	 * @return
	 */
	public List<AddParticipanteExterno> findGeral(long idCalendario, long[] idsIes, long[] idsPrograma, long[] idsAreaAvaliacao, long[] idsAreaConhecimento, long idTipoSituacao, PaginacaoListagem paginacao) {
		
		String select =	 " SELECT DISTINCT addPrograma.id_add_foto_programa, addPrograma.dh_foto, " +
						 " calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
						 " addPrograma.cd_programa, addPrograma.nm_programa, addPrograma.nm_area_avaliacao, " +
						 " addProgramaIes.sg_ies, addProgramaIes.nm_ies, " +
						 
						 " addParticipante.id_add_participante_externo, " +
						 " addParticipante.id_pais_nacionalidade, addParticipante.nm_participante_externo, " +
						 
						 " addTipo.id_add_tipo_participacao, " +
						 " addTipo.nm_tp_participacao, addTipo.DT_INICIO, addTipo.DT_FIM ";
		
		StringBuilder sql = new StringBuilder();
		
		if(isNotEmpty(idTipoSituacao)){
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma ");
		}else{
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma ");
		}
					 
		sql.append(	 " LEFT JOIN ppg_coleta.add_participante_externo addParticipante ON addParticipante.id_add_foto_programa = addPrograma.id_add_foto_programa  " +
					 " LEFT JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON addProgramaIes.id_add_foto_programa_ies = addParticipante.id_add_foto_programa_ies " +
					 " LEFT JOIN ppg_coleta.add_tipo_participacao addTipo ON addTipo.id_add_participante_externo = addParticipante.id_add_participante_externo " +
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
		
		sql.append(" ORDER BY addPrograma.nm_programa, addPrograma.cd_programa, addParticipante.nm_participante_externo ");
		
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
		
		LinkedHashMap<Long, AddParticipanteExterno> mapParticipante = new LinkedHashMap<Long, AddParticipanteExterno>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			AddParticipanteExterno addParticipante = new AddParticipanteExterno();
			addParticipante.setAddPrograma(new AddPrograma());
			addParticipante.setAddProgramaIes(new AddProgramaIes());
			addParticipante.setTiposParticipacao(new ArrayList<AddTipoParticipacao>());
			
			addParticipante.getAddPrograma().setId(parseLong(obj[i++]));
			addParticipante.getAddPrograma().setDataFoto(parseDate(obj[i++]));
			
			addParticipante.getAddPrograma().setCalendario(new CalendarioEvento(parseLong(obj[i++])));
			addParticipante.getAddPrograma().getCalendario().setDenominacao(parseString(obj[i++]));
			addParticipante.getAddPrograma().getCalendario().setAnoBase(parseInteger(obj[i++]));
			
			addParticipante.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
			addParticipante.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			addParticipante.getAddPrograma().setNomeAreaAvaliacao(parseString(obj[i++]));
			addParticipante.getAddProgramaIes().setSiglaIes(parseString(obj[i++]));
			addParticipante.getAddProgramaIes().setNomeIes(parseString(obj[i++]));
			
			addParticipante.setId(parseLong(obj[i++]));
			addParticipante.setIdNacionalidade(parseLong(obj[i++]));
			addParticipante.setNome(parseString(obj[i++]));
			
			if(!mapParticipante.containsKey(addParticipante.getId()))
				mapParticipante.put(addParticipante.getId(), addParticipante);
			
			AddTipoParticipacao tipo = new AddTipoParticipacao();
			tipo.setId(parseLong(obj[i++]));
			tipo.setTipoParticipacao(parseString(obj[i++]));
			tipo.setDataInicio(parseDate(obj[i++]));
			tipo.setDataFim(parseDate(obj[i++]));
			
			if(tipo.getId() > 0 && !mapParticipante.get(addParticipante.getId()).getTiposParticipacao().contains(tipo))
				mapParticipante.get(addParticipante.getId()).getTiposParticipacao().add(tipo);
		}
			
		return new ArrayList<AddParticipanteExterno>(mapParticipante.values());
	}
	
	public List<AddParticipanteExterno> findByIds(List<Long> idsParticipanteExterno, boolean portalPublico) {
		String sql = " SELECT addParticipante.ID_ADD_PARTICIPANTE_EXTERNO, addParticipante.NM_PARTICIPANTE_EXTERNO, ";
			if(!portalPublico)
				sql += " addParticipante.NM_TP_IDENTIFICADOR, addParticipante.NR_DOCUMENTO, addParticipante.DT_NASCIMENTO, addParticipante.NR_ORCID_PARTICIPANTE_EXTERNO, ";
			sql += "  addParticipante.TP_SEXO, addParticipante.NM_PAIS_NACIONALIDADE, " +
			" addParticipante.NM_ABNT, addParticipante.DS_EMAIL, addParticipante.NM_PAIS_IES_ORIGEM, addParticipante.NM_IES_ORIGEM, addParticipante.NM_GRAU_ACADEMICO, " +
			" addParticipante.DT_FIM_TITULACAO, addParticipante.NM_AREA_CONHECIMENTO_FORMACAO, addParticipante.NM_PAIS_IES_TITULACAO, addParticipante.NM_IES_TITULACAO, " +
			" tipoParticipacao.ID_ADD_TIPO_PARTICIPACAO, tipoParticipacao.NM_TP_PARTICIPACAO, tipoParticipacao.DT_INICIO, tipoParticipacao.DT_FIM " +
			" FROM PPG_COLETA.ADD_PARTICIPANTE_EXTERNO addParticipante " +
			" LEFT JOIN PPG_COLETA.ADD_TIPO_PARTICIPACAO tipoParticipacao ON tipoParticipacao.ID_ADD_PARTICIPANTE_EXTERNO = addParticipante.ID_ADD_PARTICIPANTE_EXTERNO " +
			" WHERE " + SQLUtil.gerarStringIn("addParticipante.ID_ADD_PARTICIPANTE_EXTERNO", idsParticipanteExterno) +
			" ORDER BY addParticipante.NM_PARTICIPANTE_EXTERNO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		List<AddParticipanteExterno> resultados = new ArrayList<AddParticipanteExterno>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AddParticipanteExterno addParticipante = new AddParticipanteExterno(parseLong(obj[i++]));
			addParticipante.setNome(parseString(obj[i++]));
			if (!portalPublico) {
				addParticipante.setTipoDocumento(parseString(obj[i++]));
				addParticipante.setNumeroDocumento(parseString(obj[i++]));
				addParticipante.setDataNascimento(parseDate(obj[i++]));
				addParticipante.setNumeroORCid(parseString(obj[i++]));
			}
			addParticipante.setSexo(parseString(obj[i++]));
			addParticipante.setNacionalidade(parseString(obj[i++]));
			addParticipante.setAbreviatura(parseString(obj[i++]));
			addParticipante.setEmail(parseString(obj[i++]));
			addParticipante.setPaisIesOrigem(parseString(obj[i++]));
			addParticipante.setNomeIesOrigem(parseString(obj[i++]));
			addParticipante.setNmGrauAcademico(parseString(obj[i++]));
			addParticipante.setDataFimTitulacao(parseDate(obj[i++]));
			addParticipante.setNomeAreaFormacao(parseString(obj[i++]));
			addParticipante.setPaisIesTitulacao(parseString(obj[i++]));
			addParticipante.setNomeIesTitulacao(parseString(obj[i++]));
			
			AddTipoParticipacao tipoParticipacao = new AddTipoParticipacao();
			tipoParticipacao.setId(parseLong(obj[i++]));
			tipoParticipacao.setTipoParticipacao(parseString(obj[i++]));
			tipoParticipacao.setDataInicio(parseDate(obj[i++]));
			tipoParticipacao.setDataFim(parseDate(obj[i++]));
			
			if(!resultados.contains(addParticipante)) {
				addParticipante.setTiposParticipacao(new ArrayList<AddTipoParticipacao>());
				addParticipante.getTiposParticipacao().add(tipoParticipacao);
				resultados.add(addParticipante);
			} else
				resultados.get(resultados.indexOf(addParticipante)).getTiposParticipacao().add(tipoParticipacao);
		}
		
		return resultados;
	}
	
	public Map<Long, AddParticipanteExterno> findParticipacoesParticipanteByPessoaPrograma(long idPrograma, long idPessoa){
		
		String sql = 	" SELECT participante.ID_PARTICIPANTE_PPG_IES, participante.ID_ADD_PARTICIPANTE_EXTERNO " + 
						" FROM PPG_COLETA.ADD_PARTICIPANTE_EXTERNO participante " + 
						" JOIN PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT foto ON foto.ID_ADD_FOTO_PROGRAMA = participante.ID_ADD_FOTO_PROGRAMA " + 
						" JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON foto.ID_CALENDARIO_EVENTO = calendario.ID_CALENDARIO_EVENTO " + 
						" WHERE participante.ID_PESSOA = :idPessoa " + 
						" AND foto.TP_SITUACAO = :sitHomologadaProReitor " + 
						" AND (foto.ID_PROGRAMA = :idPrograma OR :idPrograma = 0) " + 
						" ORDER BY calendario.AN_BASE DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("sitHomologadaProReitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		List<Object[]> lista = q.getResultList();
		Map<Long, AddParticipanteExterno> mapa = new HashMap<>();
		
		for (Object[] obj: lista) {
			
			int i = 0;
			
			long idParticipante = parseLong(obj[i++]);
			long idAddParticipante = parseLong(obj[i++]);
			if (!mapa.containsKey(idParticipante)) {
				AddParticipanteExterno addParticipante = new AddParticipanteExterno(idAddParticipante);
				addParticipante.setIdParticipanteProgramaIes(idParticipante);
				
				mapa.put(idParticipante, addParticipante);
			}
			
		}
		
		return mapa;
	}
	
}
