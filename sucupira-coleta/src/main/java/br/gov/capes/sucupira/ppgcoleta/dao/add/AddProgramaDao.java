package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.comum.ppg_coleta.adapter.dao.IAddProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCurso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaSituacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.FilaProcessamento;

/**
 * Dao de consultas sobre a entidade de {@link AddPrograma}
 * @author Jusabe Samuel
 */
public class AddProgramaDao extends GenericDao implements IAddProgramaDao{

	/**
	 * Retorn a lista geral dos envios do coleta {@link AddPrograma}
	 * @param filtrarIesPelaPrincipal
	 * @param idIes
	 * @param idPrograma
	 * @param idsCalendarios
	 * @param idTipoSituacao
	 * @param periodoInicial
	 * @param periodoFinal
	 * @param considerarApenasUltimoEnvio
	 * @param paginacao
	 * @return
	 */
	public List<AddPrograma> findGeral(	boolean filtrarIesPelaPrincipal, 
										long idIes, 
										long idPrograma, 
										List<Long> idsCalendarios, 
										long idTipoSituacao, 
										Date periodoInicial, Date periodoFinal, 
										boolean considerarApenasUltimoEnvio, 
										long idSituacaoProcessamento,
										List<Long> idsClientelas,
										PaginacaoListagem paginacao,
										boolean isGeracaoXls){
		
		String select =	" SELECT DISTINCT addPrograma.id_add_foto_programa, " +
						" addPrograma.id_programa, ppg.nm_programa, addPrograma.cd_programa, addPrograma.NM_AREA_AVALIACAO, " +
						" addPrograma.dh_foto, " +
						" addProgramaIes.id_ies, addProgramaIes.nm_ies, addProgramaIes.sg_ies," +
						" addProgramaIes.id_pessoa_coordenador, addProgramaIes.id_pessoa_dirigente, " +
						" calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
						" clientela.id_clientela_detalhe_periodo, clientela.nm_clientela, clientela.dh_fim, clientela.dh_fim_homologacao, " +
						" addPrograma.ID_ADD_FOTO_PROGRAMA_SITUACAO, addSituacao.tp_situacao, addSituacao.dh_situacao ";
		
		if(isGeracaoXls) {
			select = " SELECT DISTINCT addPrograma.id_add_foto_programa, " +
					 " addPrograma.id_programa, ppg.nm_programa, addPrograma.cd_programa, addPrograma.NM_AREA_AVALIACAO, " +
					 " addPrograma.dh_foto, " + " addProgramaIes.id_ies, addProgramaIes.nm_ies, addProgramaIes.sg_ies," +
					 " addProgramaIes.id_pessoa_coordenador, addProgramaIes.id_pessoa_dirigente, " +
					 " calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
					 " clientela.id_clientela_detalhe_periodo, clientela.nm_clientela, clientela.dh_fim, clientela.dh_fim_homologacao, " +
					 " addPrograma.ID_ADD_FOTO_PROGRAMA_SITUACAO, addSituacao.tp_situacao, addSituacao.dh_situacao, " +
					 " fila.id_fila_processamento, fila.NR_SOLICITACAO_PROCESSAMENTO, fila.AN_SOLICITACAO_PROCESSAMENTO, fila.DH_ULTIMA_ALTERACAO, fila.SITUACAO ";
		}

		StringBuilder sql = new StringBuilder();


		if( (isGeracaoXls && !considerarApenasUltimoEnvio) || !isGeracaoXls) {
			sql.append(	" FROM ppg_coleta.add_foto_programa addPrograma " +
						" JOIN ppg_gestao.programa_ppg ppg ON ppg.id_programa = addprograma.id_programa " +
						" JOIN ppg_coleta.add_foto_programa_situacao addSituacao ON addSituacao.id_add_foto_programa_situacao = addPrograma.id_add_foto_programa_situacao " +
						" JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addPrograma.ID_CALENDARIO_EVENTO " +
						" JOIN ppg_gestao.clientela_detalhe_periodo clientela ON clientela.id_clientela_detalhe_periodo = addPrograma.id_clientela_detalhe_periodo " +
						
						" JOIN ppg_gestao.clientela_programa clientela_programa ON clientela_programa.id_clientela_detalhe_periodo = clientela.id_clientela_detalhe_periodo " + 
						" AND clientela_programa.id_programa = addprograma.id_programa " + 
						" JOIN ppg_coleta.fila_processamento fila ON fila.id_clientela_programa = clientela_programa.id_clientela_programa " + 
						" AND fila.situacao <> " + FilaProcessamento.ERRO_PROCESSAMENTO + 
						" AND TRUNC(fila.dh_ultima_alteracao) = TRUNC(addprograma.dh_foto) " +
						" JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON ( " +
						"	addProgramaIes.id_add_foto_programa = addPrograma.id_add_foto_programa " +
						"	AND addProgramaIes.in_principal_programa_ies = :principal " +
						" ) ");
		} else if(isGeracaoXls && considerarApenasUltimoEnvio) {
			sql.append(" FROM ppg_coleta.add_foto_programa addprograma  " + 
					" JOIN ppg_gestao.programa_ppg ppg ON ppg.id_programa = addprograma.id_programa " +
					" JOIN ppg_coleta.add_foto_programa_situacao    addsituacao ON addsituacao.id_add_foto_programa_situacao = addprograma.id_add_foto_programa_situacao  " + 
					" JOIN ppg_gestao.calendario_evento             calendario ON calendario.id_calendario_evento = addprograma.id_calendario_evento  " + 
					" JOIN ppg_gestao.clientela_detalhe_periodo     clientela ON clientela.id_clientela_detalhe_periodo = addprograma.id_clientela_detalhe_periodo  " + 
					" JOIN ppg_gestao.clientela_programa            clientela_programa ON clientela_programa.id_clientela_detalhe_periodo = clientela.id_clientela_detalhe_periodo  " + 
					" AND clientela_programa.id_programa = addprograma.id_programa  " + 
					" JOIN (SELECT MAX(NR_SOLICITACAO_PROCESSAMENTO) AS NR_SOLICITACAO_PROCESSAMENTO,  " + 
					"            ID_PROGRAMA,  " + 
					"            id_clientela_programa  " + 
					"        FROM ppg_coleta.fila_processamento  " + 
					"        WHERE situacao <> " + FilaProcessamento.ERRO_PROCESSAMENTO + 
					"        GROUP BY ID_PROGRAMA, id_clientela_programa) ultimaFila ON ultimaFila.id_programa = clientela_programa.id_programa   " + 
					" AND ultimaFila.id_clientela_programa = clientela_programa.id_clientela_programa  " + 
					" JOIN ppg_coleta.fila_processamento            fila ON fila.NR_SOLICITACAO_PROCESSAMENTO = ultimaFila.NR_SOLICITACAO_PROCESSAMENTO  " + 
					" AND  fila.id_clientela_programa = clientela_programa.id_clientela_programa  " + 
					" JOIN ppg_coleta.add_foto_programa_ies         addprogramaies ON ( addprogramaies.id_add_foto_programa = addprograma.id_add_foto_programa  " + 
					" AND addprogramaies.in_principal_programa_ies = :principal )");
		}
		
		if((considerarApenasUltimoEnvio) && (idsClientelas == null)){
			sql.append(" JOIN ppg_coleta.v_maior_add_foto_programa ultima_foto " +
					   " ON (ultima_foto.id_add_foto_programa = addPrograma.id_add_foto_programa AND ultima_foto.id_calendario_evento = calendario.id_calendario_evento) ");
		}

		if(idsClientelas != null && !idsClientelas.isEmpty())
			sql.append(" WHERE " + SQLUtil.gerarStringIn("clientela.id_clientela_detalhe_periodo ", idsClientelas));


		if(idTipoSituacao > 0){
			sql.append(" AND addSituacao.tp_situacao = :idTipoSituacao ");
		}
		
		if(idIes > 0){
			if(filtrarIesPelaPrincipal){
				sql.append(" AND addProgramaIes.id_ies = :idIes ");
			}else{
				sql.append(" AND EXISTS ( " +
						"	SELECT 1 " +
						"	FROM PPG_COLETA.ADD_FOTO_PROGRAMA_IES filtro " +
						"	WHERE filtro.id_add_foto_programa = addPrograma.id_add_foto_programa " + 
						"	AND filtro.id_ies = :idIes " +
						" ) ");
			}
		}
		
		if(idPrograma > 0){
			sql.append(" AND addPrograma.id_programa = :idPrograma ");
		}
		
		if(isNotEmpty(idsCalendarios)){
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_calendario_evento ", idsCalendarios));
		}
		
		if(periodoInicial != null){
			sql.append(" AND addPrograma.dh_foto >= :periodoInicial ");
		}
		if(periodoFinal != null){
			sql.append(" AND addPrograma.dh_foto <= :periodoFinal ");
		}

		if(idSituacaoProcessamento > 0)
			sql.append(" AND fila.situacao = :idSituacaoProcessamento ");
		
		if((considerarApenasUltimoEnvio) && (idsClientelas !=null)) {
			sql.append(" AND addPrograma.DH_FOTO = (SELECT MAX (maior_foto.DH_FOTO) "+ 
		               " FROM PPG_COLETA.ADD_FOTO_PROGRAMA maior_foto " +
					   " WHERE maior_foto.ID_PROGRAMA = addPrograma.id_programa " +
					   " AND maior_foto.ID_CLIENTELA_DETALHE_PERIODO = " +
					   " clientela_programa.ID_CLIENTELA_DETALHE_PERIODO)");
		}
		
		sql.append(" ORDER BY ppg.nm_programa, addPrograma.dh_foto ASC ");
		
		if(isGeracaoXls)
			sql.append(", fila.DH_ULTIMA_ALTERACAO ASC");

		Query q = getEntityManager().createNativeQuery(select + sql.toString());
		setParametersFindGeral(idIes, idPrograma, idTipoSituacao, periodoInicial, periodoFinal, idSituacaoProcessamento, q);
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT( DISTINCT addPrograma.id_add_foto_programa)  " + sql.toString());
			setParametersFindUltimoEnvio(idIes, idPrograma, 0, idTipoSituacao, periodoInicial, periodoFinal, idSituacaoProcessamento, count);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<AddPrograma> listaAddPrograma = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;

			AddPrograma addPrograma = new AddPrograma();
			addPrograma.setSituacaoAtual(new AddProgramaSituacao());
			addPrograma.setAddProgramaIesPrincipal(new AddProgramaIes());
			addPrograma.setCalendario(new CalendarioEvento());
			
			addPrograma.setId(parseLong(obj[i++]));
			addPrograma.setIdPrograma(parseLong(obj[i++]));
			addPrograma.setNomePrograma((String)obj[i++]);
			addPrograma.setCodigoPrograma((String)obj[i++]);
			addPrograma.setNomeAreaAvaliacao((String)obj[i++]);
			addPrograma.setDataFoto(parseDate(obj[i++]));

			addPrograma.getAddProgramaIesPrincipal().setIdIes(parseLong(obj[i++]));
			addPrograma.getAddProgramaIesPrincipal().setNomeIes((String)obj[i++]);
			addPrograma.getAddProgramaIesPrincipal().setSiglaIes((String)obj[i++]);
			addPrograma.getAddProgramaIesPrincipal().setIdPessoaCoordenador(parseLong(obj[i++]));
			addPrograma.getAddProgramaIesPrincipal().setIdPessoaDirigente(parseLong(obj[i++]));
			
			addPrograma.setCalendario(new CalendarioEvento(parseLong(obj[i++])));
			addPrograma.getCalendario().setDenominacao((String)obj[i++]);
			addPrograma.getCalendario().setAnoBase(parseInteger(obj[i++]));
			
			addPrograma.setClientelaDetalhePeriodo(new ClientelaDetalhePeriodo());
			addPrograma.getClientelaDetalhePeriodo().setId(parseLong(obj[i++]));
			addPrograma.getClientelaDetalhePeriodo().setDenominacao(parseString(obj[i++]));
			addPrograma.getClientelaDetalhePeriodo().setDataFim(parseDate(obj[i++]));
			addPrograma.getClientelaDetalhePeriodo().setDataFinalHomologacao(parseDate(obj[i++]));
			
			addPrograma.getSituacaoAtual().setId(parseLong(obj[i++]));
			addPrograma.getSituacaoAtual().setTipoSituacao(parseLong(obj[i++]));
			addPrograma.getSituacaoAtual().setDataSituacao(parseDate(obj[i++]));
			
			if(isGeracaoXls) {
				addPrograma.setFila(new FilaProcessamento(parseLong(obj[i++])));
				addPrograma.getFila().setNumero(parseLong(obj[i++]));
				addPrograma.getFila().setAno(parseInteger(obj[i++]));
				addPrograma.getFila().setDhUltimaAlteracao(parseDate(obj[i++]));
				addPrograma.getFila().setSituacao(parseInteger(obj[i++]));
			}
			
			listaAddPrograma.add(addPrograma);
		}
		
		return listaAddPrograma;
	}
	
	/**
	 * Coloca os parametros na consulta de FindGeral
	 * @param idIes
	 * @param idPrograma
	 * @param idCalendario
	 * @param idTipoSituacao
	 * @param periodoInicial
	 * @param periodoFinal
	 * @param idSituacaoProcessamento 
	 * @param idClientela 
	 * @param query
	 */
	private void setParametersFindGeral(long idIes, long idPrograma, long idTipoSituacao, Date periodoInicial, Date periodoFinal, long idSituacaoProcessamento, Query query) {
		query.setParameter("principal", Boolean.TRUE);
		if(idIes > 0){
			query.setParameter("idIes", idIes);
		}
		if(idPrograma > 0){
			query.setParameter("idPrograma", idPrograma);
		}
		if(idTipoSituacao > 0){
			query.setParameter("idTipoSituacao", idTipoSituacao);
		}
		if(periodoInicial != null){
			query.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
		}
		if(periodoFinal != null){
			query.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
		}
		if(idSituacaoProcessamento > 0){
			query.setParameter("idSituacaoProcessamento", idSituacaoProcessamento);
		}
	}
	
	/**
	 * Busca a última foto homologada do programa e calendário
	 * @param idPrograma
	 * @param idCalendario
	 * @return
	 */
	public AddPrograma findByProgramaCalendarioPUBLICO(long idPrograma, long idCalendario){
		
		String sql = 	" SELECT addPrograma.id_add_foto_programa, " +
						" addPrograma.nm_programa, addPrograma.cd_programa, " +
						" addPrograma.id_calendario_evento " +
						
						" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma " +
						
						" WHERE addPrograma.id_programa = :idPrograma " +
						" AND addPrograma.id_calendario_evento = :idCalendario " +
						" AND addPrograma.tp_situacao = :homologadoProReitor ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idCalendario", idCalendario);
		q.setParameter("homologadoProReitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista){
			
			int i = 0;
			
			AddPrograma addPrograma = new AddPrograma();
			addPrograma.setId(parseLong(obj[i++]));
			addPrograma.setNomePrograma((String) obj[i++]);
			addPrograma.setCodigoPrograma((String) obj[i++]);
			addPrograma.setCalendario(new CalendarioEvento(parseLong(obj[i++])));

			return addPrograma;
		}
		
		return null;		
	}	
	
	/**
	 * Recupera o último envio do @ {@link Programa} para um {@link CalendarioEvento}
	 * @param filtrarIesPelaPrincipal
	 * @param idIes
	 * @param idPrograma
	 * @param idCalendario
	 * @param idTipoSituacao
	 * @param periodoInicial
	 * @param periodoFinal
	 * @param paginacao
	 * @return
	 */
	public List<AddPrograma> findUltimoEnvio(boolean filtrarIesPelaPrincipal, long idIes, long idPrograma, long idCalendario, long idTipoSituacao, Date periodoInicial, Date periodoFinal, PaginacaoListagem paginacao){
		
		String select = " SELECT DISTINCT addPrograma.id_add_foto_programa, " +
						" addPrograma.id_programa, addPrograma.nm_programa, addPrograma.cd_programa," +
						" addPrograma.dh_foto, " +
						" addProgramaIes.id_ies, addProgramaIes.nm_ies, " +
						" addProgramaIes.id_pessoa_coordenador, addProgramaIes.id_pessoa_dirigente, " +
						" calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
						" clientela.id_clientela_detalhe_periodo, clientela.dh_fim_homologacao, " +
						" addPrograma.ID_ADD_FOTO_PROGRAMA_SITUACAO, addPrograma.tp_situacao ";
		
		String sql = 	" FROM ppg_coleta.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma " +
						" JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addPrograma.ID_CALENDARIO_EVENTO " +
						" JOIN ppg_gestao.clientela_detalhe_periodo clientela ON clientela.id_clientela_detalhe_periodo = addPrograma.id_clientela_detalhe_periodo " +
						" JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON ( " +
						"	addProgramaIes.id_add_foto_programa = addPrograma.id_add_foto_programa " +
						"	AND addProgramaIes.in_principal_programa_ies = :principal " +
						" ) " +
						
						" WHERE 1=1 ";
		
		if(idIes > 0){
			if(filtrarIesPelaPrincipal){
				sql += " AND addProgramaIes.id_ies = :idIes ";
			}else{
				sql += 	" AND EXISTS ( " +
						"	SELECT 1 " +
						"	FROM ppg_coleta.add_foto_programa_ies addProgramaIes_w " +
						"	WHERE addProgramaIes_w.id_add_foto_programa = addPrograma.id_add_foto_programa" +
						"	AND addProgramaIes_w.id_ies = :idIes " +
						" ) ";
			}
		}
		if(idPrograma > 0){
			sql += " AND addPrograma.id_programa = :idPrograma ";
		}
		if(idCalendario > 0){
			sql += " AND calendario.id_calendario_evento = :idCalendario";
		}
		if(idTipoSituacao > 0){
			sql += " AND addPrograma.TP_SITUACAO = :idTipoSituacao ";
		}
		if(periodoInicial != null){
			sql += " AND addPrograma.dh_foto >= :periodoInicial ";
		}
		if(periodoFinal != null){
			sql += " AND addPrograma.dh_foto <= :periodoFinal ";
		}
		
		sql+=" ORDER BY calendario.an_base DESC, addPrograma.nm_programa, addPrograma.cd_programa ";
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		setParametersFindUltimoEnvio(idIes, idPrograma, idCalendario, idTipoSituacao, periodoInicial, periodoFinal, 0l, q);
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT( DISTINCT addPrograma.id_add_foto_programa)  " + sql);
			setParametersFindUltimoEnvio(idIes, idPrograma, idCalendario, idTipoSituacao, periodoInicial, periodoFinal, 0l, count);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		List<AddPrograma> envios = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;

			AddPrograma addPrograma = new AddPrograma();
			addPrograma.setSituacaoAtual(new AddProgramaSituacao());
			addPrograma.setAddProgramaIesPrincipal(new AddProgramaIes());
			addPrograma.setCalendario(new CalendarioEvento());
			
			addPrograma.setId(parseLong(obj[i++]));
			addPrograma.setIdPrograma(parseLong(obj[i++]));
			addPrograma.setNomePrograma((String)obj[i++]);
			addPrograma.setCodigoPrograma((String)obj[i++]);
			addPrograma.setDataFoto(parseDate(obj[i++]));
			
			addPrograma.getAddProgramaIesPrincipal().setIdIes(parseLong(obj[i++]));
			addPrograma.getAddProgramaIesPrincipal().setNomeIes((String)obj[i++]);
			addPrograma.getAddProgramaIesPrincipal().setIdPessoaCoordenador(parseLong(obj[i++]));
			addPrograma.getAddProgramaIesPrincipal().setIdPessoaDirigente(parseLong(obj[i++]));
			
			addPrograma.setCalendario(new CalendarioEvento(parseLong(obj[i++])));
			addPrograma.getCalendario().setDenominacao((String)obj[i++]);
			addPrograma.getCalendario().setAnoBase(parseInteger(obj[i++]));
			
			addPrograma.setClientelaDetalhePeriodo(new ClientelaDetalhePeriodo());
			addPrograma.getClientelaDetalhePeriodo().setId(parseLong(obj[i++]));
			addPrograma.getClientelaDetalhePeriodo().setDataFinalHomologacao(parseDate(obj[i++]));
			
			addPrograma.getSituacaoAtual().setId(parseLong(obj[i++]));
			addPrograma.getSituacaoAtual().setTipoSituacao(parseLong(obj[i++]));
			
			envios.add(addPrograma);
		}
		
		return envios;
	}

	/**
	 * Seta os parametros da consulta FindUltimoEnvio
	 * @param idIes
	 * @param idPrograma
	 * @param idCalendario
	 * @param idTipoSituacao
	 * @param periodoInicial
	 * @param periodoFinal
	 * @param idSituacaoProcessamento 
	 * @param idClientela 
	 * @param query
	 */
	private void setParametersFindUltimoEnvio(long idIes, long idPrograma, long idCalendario, long idTipoSituacao, Date periodoInicial, Date periodoFinal,
												long idSituacaoProcessamento, Query query) {
		query.setParameter("principal", Boolean.TRUE);
		if(idIes > 0){
			query.setParameter("idIes", idIes);
		}
		if(idPrograma > 0){
			query.setParameter("idPrograma", idPrograma);
		}
		if(idCalendario > 0){
			query.setParameter("idCalendario", idCalendario);
		}
		if(idTipoSituacao > 0){
			query.setParameter("idTipoSituacao", idTipoSituacao);
		}
		if(periodoInicial != null){
			query.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
		}
		if(periodoFinal != null){
			query.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
		}
		if(idSituacaoProcessamento > 0){
			query.setParameter("idSituacaoProcessamento", idSituacaoProcessamento);
		}
	}
	
	/**
	 * Recupera o ultimo envio do {@link Programa} agrupado por situação para um {@link CalendarioEvento}
	 * @param filtrarIesPelaPrincipal
	 * @param idIes
	 * @param idPrograma
	 * @param idCalendario
	 * @param paginacao
	 * @return
	 */
	public List<AddPrograma> findUltimoEnvioHomologado(boolean filtrarIesPelaPrincipal, long idIes, long idPrograma, long idCalendario, PaginacaoListagem paginacao){
		return findUltimoEnvioPorSituacao(filtrarIesPelaPrincipal, idIes, idPrograma, idCalendario, ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId(), null, null, paginacao);
	}
	
	/**
	 * Recupera o último envio do @ {@link Programa} situação para um {@link CalendarioEvento}
	 * @param filtrarIesPelaPrincipal
	 * @param idIes
	 * @param idPrograma
	 * @param idCalendario
	 * @param idTipoSituacao
	 * @param periodoInicial
	 * @param periodoFinal
	 * @param paginacao
	 * @return
	 */
	public List<AddPrograma> findUltimoEnvioPorSituacao(boolean filtrarIesPelaPrincipal, long idIes, long idPrograma, long idCalendario, long idTipoSituacao, Date periodoInicial, Date periodoFinal, PaginacaoListagem paginacao){
		
		String select = " SELECT DISTINCT addPrograma.id_add_foto_programa, " +
						" addPrograma.id_programa, addPrograma.nm_programa, addPrograma.cd_programa," +
						" addPrograma.dh_foto, " +
						" addProgramaIes.id_ies, addProgramaIes.nm_ies, " +
						" calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
						" clientela.id_clientela_detalhe_periodo, clientela.dh_fim_homologacao, " +
						" addPrograma.ID_ADD_FOTO_PROGRAMA_SITUACAO, addPrograma.tp_situacao ";
		
		String sql = 	" FROM ppg_coleta.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma " +
						" JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addPrograma.ID_CALENDARIO_EVENTO " +
						" JOIN ppg_gestao.clientela_detalhe_periodo clientela ON clientela.id_clientela_detalhe_periodo = addPrograma.id_clientela_detalhe_periodo " +
						" JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON ( " +
						"	addProgramaIes.id_add_foto_programa = addPrograma.id_add_foto_programa " +
						"	AND addProgramaIes.in_principal_programa_ies = :principal " +
						" ) " +
						
						" WHERE 1=1 ";
		
		if(idIes > 0){
			if(filtrarIesPelaPrincipal){
				sql += 	" AND addProgramaIes.id_ies = :idIes ";
			}else{
				sql += 	" AND EXISTS ( " +
						"	SELECT 1 " +
						"	FROM ppg_coleta.add_foto_programa_ies addProgramaIes_w " +
						"	WHERE addProgramaIes_w.id_add_foto_programa = addPrograma.id_add_foto_programa" +
						"	AND addProgramaIes_w.id_ies = :idIes " +
						" ) ";
			}
		}
		if(idPrograma > 0){
			sql += " AND addPrograma.id_programa = :idPrograma ";
		}
		if(idCalendario > 0){
			sql += " AND calendario.id_calendario_evento = :idCalendario ";
		}
		if(idTipoSituacao > 0){
			sql += " AND addPrograma.TP_SITUACAO = :idTipoSituacao ";
		}
		if(periodoInicial != null){
			sql += " AND addPrograma.dh_foto >= :periodoInicial ";
		}
		if(periodoFinal != null){
			sql += " AND addPrograma.dh_foto <= :periodoFinal ";
		}
		
		sql+=" ORDER BY calendario.an_base DESC, addPrograma.nm_programa, addPrograma.cd_programa ";
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		setParametersFindUltimoEnvioPorSituacao(idIes, idPrograma, idCalendario, idTipoSituacao, periodoInicial, periodoFinal, q);
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT( DISTINCT addPrograma.id_add_foto_programa)  " + sql);
			setParametersFindUltimoEnvioPorSituacao(idIes, idPrograma, idCalendario, idTipoSituacao, periodoInicial, periodoFinal, count);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		List<AddPrograma> envios = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;

			AddPrograma addPrograma = new AddPrograma();
			addPrograma.setSituacaoAtual(new AddProgramaSituacao());
			addPrograma.setAddProgramaIesPrincipal(new AddProgramaIes());
			addPrograma.setCalendario(new CalendarioEvento());
			
			addPrograma.setId(parseLong(obj[i++]));
			addPrograma.setIdPrograma(parseLong(obj[i++]));
			addPrograma.setNomePrograma((String)obj[i++]);
			addPrograma.setCodigoPrograma((String)obj[i++]);
			addPrograma.setDataFoto(parseDate(obj[i++]));
			
			addPrograma.getAddProgramaIesPrincipal().setIdIes(parseLong(obj[i++]));
			addPrograma.getAddProgramaIesPrincipal().setNomeIes((String)obj[i++]);
			
			addPrograma.setCalendario(new CalendarioEvento(parseLong(obj[i++])));
			addPrograma.getCalendario().setDenominacao((String)obj[i++]);
			addPrograma.getCalendario().setAnoBase(parseInteger(obj[i++]));
			
			addPrograma.setClientelaDetalhePeriodo(new ClientelaDetalhePeriodo());
			addPrograma.getClientelaDetalhePeriodo().setId(parseLong(obj[i++]));
			addPrograma.getClientelaDetalhePeriodo().setDataFinalHomologacao(parseDate(obj[i++]));
			
			addPrograma.getSituacaoAtual().setId(parseLong(obj[i++]));
			addPrograma.getSituacaoAtual().setTipoSituacao(parseLong(obj[i++]));
			
			envios.add(addPrograma);
		}
		
		return envios;
	}
	
	/**
	 * Seta os parametros da consulta FindUltimoEnvio
	 * @param idIes
	 * @param idPrograma
	 * @param idCalendario
	 * @param idTipoSituacao
	 * @param periodoInicial
	 * @param periodoFinal
	 * @param query
	 */
	private void setParametersFindUltimoEnvioPorSituacao(long idIes, long idPrograma, long idCalendario, long idTipoSituacao, Date periodoInicial, Date periodoFinal, Query query) {
		query.setParameter("principal", Boolean.TRUE);
		if(idIes > 0){
			query.setParameter("idIes", idIes);
		}
		if(idPrograma > 0){
			query.setParameter("idPrograma", idPrograma);
		}
		if(idCalendario > 0){
			query.setParameter("idCalendario", idCalendario);
		}
		if(idTipoSituacao > 0){
			query.setParameter("idTipoSituacao", idTipoSituacao);
		}
		if(periodoInicial != null){
			query.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
		}
		if(periodoFinal != null){
			query.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
		}
	}

	/**
	 * Retorna os programa e seus cursos para o relatório XLS
	 * @param idCalendario
	 * @param idsIes
	 * @param idsPrograma
	 * @param idsAreaAvaliacao
	 * @param idSituacao
	 * @return
	 */
	public List<AddPrograma> findGeralRelatorioXls(long idCalendario, long[] idsIes, long[] idsPrograma, long[] idsAreaAvaliacao, long[] idsAreaConhecimento, long idSituacao) {
		StringBuilder sql = new StringBuilder();
		
		sql.append(		" SELECT addPrograma.id_add_foto_programa, addPrograma.dh_foto, " +
						" calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
						" addPrograma.cd_programa, addPrograma.nm_programa, " +
						" addPrograma.nm_area_avaliacao, addPrograma.nm_area, addPrograma.nm_tp_regime_letivo_programa, " +
						" addProgramaIes.id_add_foto_programa_ies, addProgramaIes.sg_ies, addProgramaIes.nm_ies, " +
						" addProgramaIes.dt_inicio_vigencia, addProgramaIes.dt_fim_vigencia, " +
						" addCurso.id_add_curso, addCurso.cd_curso, addCurso.nm_curso, addCurso.NM_GRAU_ACADEMICO ");
						
		if(isNotEmpty(idSituacao)){
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma ");
		}else{
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma ");
		}
		
		sql.append(		" JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON addProgramaIes.id_add_foto_programa = addPrograma.id_add_foto_programa " +
						" JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addPrograma.ID_CALENDARIO_EVENTO " +
						" LEFT JOIN ppg_coleta.add_curso addCurso ON addCurso.id_add_foto_programa = addPrograma.id_add_foto_programa " +
						
						" WHERE 1=1 ");
		
		
		if(isNotEmpty(idSituacao)){
			sql.append(" AND addPrograma.tp_situacao = :idSituacao ");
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
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		
		if(isNotEmpty(idCalendario))
			q.setParameter("idCalendario", idCalendario);
		
		if(isNotEmpty(idSituacao))
			q.setParameter("idSituacao", idSituacao);
		
		HashMap<Long, AddPrograma> mapPrograma = new HashMap<Long, AddPrograma>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			AddPrograma p = new AddPrograma();
			p.setAddCursos(new ArrayList<AddCurso>());
			p.setAddProgramaInstituicoes(new ArrayList<AddProgramaIes>());
			
			p.setId(parseLong(obj[i++]));
			p.setDataFoto(parseDate(obj[i++]));
			
			p.setCalendario(new CalendarioEvento(parseLong(obj[i++])));
			p.getCalendario().setDenominacao(parseString(obj[i++]));
			p.getCalendario().setAnoBase(parseInteger(obj[i++]));
			
			p.setCodigoPrograma(parseString(obj[i++]));
			p.setNomePrograma(parseString(obj[i++]));
			p.setNomeAreaAvaliacao(parseString(obj[i++]));
			p.setNomeAreaBasica(parseString(obj[i++]));
			p.setNomeTipoRegimeLetivo(parseString(obj[i++]));
			
			if(mapPrograma.containsKey(p.getId())){
				p = mapPrograma.get(p.getId());
			}else{
				mapPrograma.put(p.getId(), p);
			}
			
			AddProgramaIes ies = new AddProgramaIes(parseLong(obj[i++]));
			ies.setSiglaIes(parseString(obj[i++]));
			ies.setNomeIes(parseString(obj[i++]));
			ies.setDataInicioVigencia(parseDate(obj[i++]));
			ies.setDataFimVigencia(parseDate(obj[i++]));
			
			if(ies.getId() > 0 && !p.getAddProgramaInstituicoes().contains(ies)){
				p.getAddProgramaInstituicoes().add(ies);
			}
			
			AddCurso curso = new AddCurso(parseLong(obj[i++]));
			curso.setCodigo(parseString(obj[i++]));
			curso.setNome(parseString(obj[i++]));
			curso.setNmGrauAcademico(parseString(obj[i++]));
			if(curso.getId() > 0 && !p.getAddCursos().contains(curso)){
				p.getAddCursos().add(curso);
			}
		}
		
		return new ArrayList<AddPrograma>(mapPrograma.values());
	}
	
	/**
	 * Verifica se existe algum envio do coleta para a {@link ClientelaDetalhePeriodo}
	 * @param idClientelaDetalhePeriodo
	 * @return
	 */
	public boolean existeEnvioParaClientelaDetalhePeriodo(long idClientelaDetalhePeriodo){
		String hql = " SELECT COUNT(1) FROM ppg_coleta.add_foto_programa WHERE id_clientela_detalhe_periodo = :idClientelaDetalhePeriodo ";
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("idClientelaDetalhePeriodo", idClientelaDetalhePeriodo);
		long qtd = parseLong(q.getSingleResult());
		return qtd > 0;
	}

	/**
	 * Verifica se existe algum envio do coleta para o {@link AddPrograma}
	 * @param idPrograma
	 * @return
	 */
	public boolean existeEnvioParaPrograma(long idPrograma){
		String hql = " SELECT COUNT(1) FROM ppg_coleta.add_foto_programa WHERE id_programa = :idPrograma ";
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		long qtd = parseLong(q.getSingleResult());
		return qtd > 0;
	}	
	
	/**
	 * Verifica se existe situação retornada para o {@link AddPrograma} no calendário {@link CalendarioEvento}
	 * @param idPrograma
	 * @return
	 */
	public boolean existeSituacaoRetornadaParaProgramaNoCalendario(long idPrograma, long idCalendario){
		String hql = " SELECT COUNT(1) "  +
				     "   FROM ppg_coleta.add_foto_programa addPrograma" +
				     "   JOIN ppg_coleta.add_foto_programa_situacao addSituacao ON addSituacao.id_add_foto_programa_situacao = addPrograma.id_add_foto_programa_situacao " +
				     "   JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addPrograma.ID_CALENDARIO_EVENTO " +
				     "  WHERE addPrograma.id_programa = :idPrograma " +
				     "    AND calendario.id_calendario_evento = :idCalendario " +
				     "    AND addSituacao.tp_situacao = 4 ";
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idCalendario", idCalendario);
		long qtd = parseLong(q.getSingleResult());
		return qtd > 0;
	}
	
}
