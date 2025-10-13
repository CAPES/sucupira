package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciador;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;

/**
 * Dao para consultas sobre {@link AddFinanciador}
 * @author Jusabe Samuel
 *
 */
public class AddFinanciadorDao extends GenericDao {

	/**
	 * Consulta responsável por pesquisar por financiador na foto
	 * @param idCalendario
	 * @param idsIes
	 * @param idsPrograma
	 * @param idsAreaAvaliacao
	 * @param paginacao
	 * @return
	 */
	public List<AddFinanciador> findGeral(long idCalendario, long[] idsIes, long[] idsPrograma, long[] idsAreaAvaliacao, long[] idsAreaConhecimento, long idTipoSituacao, PaginacaoListagem paginacao) {
		
		String select =	 " SELECT DISTINCT addPrograma.id_add_foto_programa, addPrograma.dh_foto, " +
						 " calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
						 " addPrograma.cd_programa, addPrograma.nm_programa, addPrograma.nm_area_avaliacao, " +
						 " addProgramaIes.sg_ies, addProgramaIes.nm_ies, " +
						 
						 " addFinanciador.id_add_agencia_fomento, " +
						 " addFinanciador.id_pais, addFinanciador.nm_tp_identificador_agencia, addFinanciador.nr_documento_agencia, " +
						 " addFinanciador.nm_agencia, addFinanciador.nm_programa_fomento ";

		StringBuilder sql = new StringBuilder();
		
		if(isNotEmpty(idTipoSituacao)){
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma ");
		}else{
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma ");
		}
		
		sql.append(	 " JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON addProgramaIes.id_add_foto_programa = addPrograma.id_add_foto_programa " +
					 " LEFT JOIN ppg_coleta.add_programa_agencia_fomento addFinanciador ON addFinanciador.id_add_foto_programa = addPrograma.id_add_foto_programa " +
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
		
		sql.append(" ORDER BY addPrograma.nm_programa, addPrograma.cd_programa, addFinanciador.nm_agencia ");
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		q.setParameter("principal", Boolean.TRUE);
		
		if(isNotEmpty(idCalendario))
			q.setParameter("idCalendario", idCalendario);
		
		if(isNotEmpty(idTipoSituacao))
			q.setParameter("idTipoSituacao", idTipoSituacao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT addFinanciador.id_add_agencia_fomento)  " + sql);
			count.setParameter("principal", Boolean.TRUE);

			if(isNotEmpty(idCalendario))
				count.setParameter("idCalendario", idCalendario);
			
			if(isNotEmpty(idTipoSituacao))
				count.setParameter("idTipoSituacao", idTipoSituacao);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<AddFinanciador> financiadores = new ArrayList<AddFinanciador>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			AddFinanciador addFinanciador = new AddFinanciador();
			addFinanciador.setAddPrograma(new AddPrograma());
			addFinanciador.getAddPrograma().setAddProgramaIesPrincipal(new AddProgramaIes());
			
			addFinanciador.getAddPrograma().setId(parseLong(obj[i++]));
			addFinanciador.getAddPrograma().setDataFoto(parseDate(obj[i++]));
			
			addFinanciador.getAddPrograma().setCalendario(new CalendarioEvento(parseLong(obj[i++])));
			addFinanciador.getAddPrograma().getCalendario().setDenominacao(parseString(obj[i++]));
			addFinanciador.getAddPrograma().getCalendario().setAnoBase(parseInteger(obj[i++]));
			
			addFinanciador.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
			addFinanciador.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			addFinanciador.getAddPrograma().setNomeAreaAvaliacao(parseString(obj[i++]));
			addFinanciador.getAddPrograma().getAddProgramaIesPrincipal().setSiglaIes(parseString(obj[i++]));
			addFinanciador.getAddPrograma().getAddProgramaIesPrincipal().setNomeIes(parseString(obj[i++]));
			
			addFinanciador.setId(parseLong(obj[i++]));
			addFinanciador.setIdPaisFinanciador(parseLong(obj[i++]));
			addFinanciador.setTipoDocumento(parseString(obj[i++]));
			addFinanciador.setNumeroDocumento(parseString(obj[i++]));
			addFinanciador.setNome(parseString(obj[i++]));
			addFinanciador.setNomeProgramaFomento(parseString(obj[i++]));
			
			financiadores.add(addFinanciador);
		}
			
		return financiadores;
	}
	
	public List<AddFinanciador> findByIds(List<Long> idsFinanciador) {
		String sql = " SELECT ID_ADD_AGENCIA_FOMENTO, NM_TP_IDENTIFICADOR_AGENCIA, NR_DOCUMENTO_AGENCIA, NM_AGENCIA, " +
			" DS_STATUS_JURIDICO, DS_CLASSE_CNAE, DS_SUBCLASSE_CNAE, DS_TIPO_NATUREZA_JURIDICA, TP_SEXO_FINANCIADOR, " +
			" NM_PAIS_IDENTIFICADOR, DS_URL, DS_SITUACAO, NM_PROGRAMA_FOMENTO " +
			" FROM PPG_COLETA.ADD_PROGRAMA_AGENCIA_FOMENTO " +
			" WHERE " + SQLUtil.gerarStringIn("ID_ADD_AGENCIA_FOMENTO", idsFinanciador) +
			" ORDER BY NM_AGENCIA ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		List<AddFinanciador> resultados = new ArrayList<AddFinanciador>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AddFinanciador addFinanciador = new AddFinanciador(parseLong(obj[i++]));
			addFinanciador.setTipoDocumento(parseString(obj[i++]));
			addFinanciador.setNumeroDocumento(parseString(obj[i++]));
			addFinanciador.setNome(parseString(obj[i++]));
			addFinanciador.setStatusJuridico(parseString(obj[i++]));
			addFinanciador.setClasseCnae(parseString(obj[i++]));
			addFinanciador.setSubClasseCnae(parseString(obj[i++]));
			addFinanciador.setNaturezaJuridica(parseString(obj[i++]));
			addFinanciador.setSexo(parseString(obj[i++]));
			addFinanciador.setPaisDocumento(parseString(obj[i++]));
			addFinanciador.setSite(parseString(obj[i++]));
			addFinanciador.setSituacao(parseString(obj[i++]));
			addFinanciador.setNomeProgramaFomento(parseString(obj[i++]));
			
			resultados.add(addFinanciador);
		}
		
		return resultados;
	}
}
