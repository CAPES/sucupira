package br.gov.capes.sucupira.ppgcoleta.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.comum.ppg_coleta.adapter.dao.IFilaProcessamentoDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioColetaDados;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.FilaProcessamento;

/**
 * Dao responsável por realizar consultas sobre a fila de processamento
 * 
 * @author Jusabe Samuel
 *
 */
public class FilaProcessamentoDao extends GenericDao implements IFilaProcessamentoDao{

	/**
	 * Verifica se o {@link Programa} está liberado para edição
	 * 
	 * @param idPrograma
	 * @return
	 */
	public boolean isPermiteColeta(long idPrograma) {
		
		String sql = " SELECT COUNT(DISTINCT fila.id_fila_processamento) " +
					 
					 " FROM ppg_coleta.fila_processamento fila " +
					 
					 " WHERE fila.id_programa = :idPrograma " +
					 " AND " + SQLUtil.gerarStringIn("fila.situacao", FilaProcessamento.NAO_PROCESSADO, FilaProcessamento.EM_PROCESSAMENTO);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		return parseLong(q.getSingleResult()) == 0;
	}
	
	/**
	 * Recupera o próximo número de solicitação
	 * 
	 * @param ano
	 * @return
	 * @throws DAOException
	 */
	public int getNextNumeroSolicitacao() throws DAOException {		
		
		String sql = 	" select max(NR_SOLICITACAO_PROCESSAMENTO) " +
						" from ppg_coleta.fila_processamento " +
						" where AN_SOLICITACAO_PROCESSAMENTO = :anoAtual ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("anoAtual", CalendarUtil.getAnoAtual());
		
		BigDecimal max = ((BigDecimal)q.getSingleResult());
		
		if(max == null || max.longValue() == 0) {
			return 1;
		} else {
			return max.intValue()+1;
		}
		
	}
	
	/**
	 * Busca pelo próximo da {@link FilaProcessamento} a ser processado
	 * 
	 * @return
	 */
	public List<FilaProcessamento> findGeral(long idInstituicao, long idPrograma, int situacao, long calendario, int ano, long numero,long clientela ,boolean exibirUltimoProcessamento ,PaginacaoListagem paginacao){
		
		String select = " SELECT fila.id_fila_processamento, " +
						" fila.NR_SOLICITACAO_PROCESSAMENTO, fila.AN_SOLICITACAO_PROCESSAMENTO, " +
						" fila.situacao, fila.ds_correio_eletronico, fila.dh_ultima_alteracao, " +
						" programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, tsit.NM_TIPO_SITUACAO, " +
						" ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoa.nm_pessoa, " +
						" clientela_programa.ID_CLIENTELA_PROGRAMA, clientela.ID_CLIENTELA_DETALHE_PERIODO, clientela.NM_CLIENTELA ";
		
		String sql = 	" FROM ppg_coleta.fila_processamento fila " +
						" JOIN ppg_gestao.clientela_programa clientela_programa ON clientela_programa.id_clientela_programa = fila.id_clientela_programa " +
						" JOIN PPG_GESTAO.CLIENTELA_DETALHE_PERIODO clientela ON clientela.ID_CLIENTELA_DETALHE_PERIODO = clientela_programa.ID_CLIENTELA_DETALHE_PERIODO " +
						
						
						//Programa e sua situação
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = fila.id_programa " +
						" JOIN ppg_gestao.PROGRAMA_SITUACAO sit on sit.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL   "+
						" JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tsit on tsit.ID_TP_SITUACAO_CURSO_PROGRAMA = sit.ID_TP_SITUACAO_PROGRAMA "+
						
						//Instituição de ensino
						" JOIN ppg_gestao.programa_instituicao_ensino pies ON ( " +
						"	pies.id_programa = programa.id_programa " +
						"	AND pies.IN_IES_PRINCIPAL = :principal " +
						" ) " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = pies.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = ies.id_instituicao_ensino " +
						
						" WHERE clientela_programa.id_calendario_evento = :idCalendario ";
						
		if(idInstituicao > 0)
			sql += " AND ies.id_instituicao_ensino = :idInstituicao ";
		
		if(idPrograma > 0)
			sql += " AND programa.id_programa = :idPrograma ";
		
		if(situacao > 0)
			sql += " AND fila.situacao = :situacao ";
		
		if(ano > 0 && numero > 0)
			sql += " AND (fila.NR_SOLICITACAO_PROCESSAMENTO = :numero and fila.AN_SOLICITACAO_PROCESSAMENTO = :ano) ";
		
		if(clientela > 0)
			sql += " AND clientela_programa.ID_CLIENTELA_DETALHE_PERIODO = :clientela ";
	
		if(exibirUltimoProcessamento) 
			sql += "AND fila.NR_SOLICITACAO_PROCESSAMENTO = (SELECT MAX(filaUlt.NR_SOLICITACAO_PROCESSAMENTO) " + 
					"                                           FROM ppg_coleta.fila_processamento filaUlt " + 
					"                                           JOIN ppg_gestao.clientela_programa clientela_programaUlt ON clientela_programaUlt.id_clientela_programa = filaUlt.id_clientela_programa " + 
					"                                          WHERE filaUlt.ID_PROGRAMA = clientela_programa.ID_PROGRAMA " + 
					"                                            AND filaUlt.ID_CLIENTELA_PROGRAMA = clientela_programa.id_clientela_programa " + 
					"                                            AND clientela_programaUlt.ID_CLIENTELA_DETALHE_PERIODO = clientela_programa.ID_CLIENTELA_DETALHE_PERIODO " + 
					"                                            AND clientela_programaUlt.ID_CALENDARIO_EVENTO = clientela_programa.ID_CALENDARIO_EVENTO" + 
					"                                         )";
		
		sql += " ORDER BY fila.AN_SOLICITACAO_PROCESSAMENTO DESC, fila.NR_SOLICITACAO_PROCESSAMENTO DESC ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
//		q.setMaxResults(2);
		
		q.setParameter("idCalendario", calendario);
		q.setParameter("principal", Boolean.TRUE);

		if(idInstituicao > 0)
			q.setParameter("idInstituicao", idInstituicao);
		
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(situacao > 0)
			q.setParameter("situacao", situacao);
		
		if(clientela > 0)
			q.setParameter("clientela", clientela);
		
		if(ano > 0 && numero > 0){
			q.setParameter("ano", ano);
			q.setParameter("numero", numero);
		}
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT fila.id_fila_processamento)  " + sql);
			
			count.setParameter("idCalendario", calendario);
			count.setParameter("principal", Boolean.TRUE);

			if(idInstituicao > 0)
				count.setParameter("idInstituicao", idInstituicao);
			
			if(idPrograma > 0)
				count.setParameter("idPrograma", idPrograma);
			
			if(situacao > 0)
				count.setParameter("situacao", situacao);
			
			if(clientela > 0)
				count.setParameter("clientela", clientela);
			
			if(ano > 0 & numero > 0){
				count.setParameter("ano", ano);
				count.setParameter("numero", numero);
			}
			
			
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		List<FilaProcessamento> filas = new ArrayList<FilaProcessamento>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0; 
			
			FilaProcessamento fila = new FilaProcessamento();
			fila.setId(parseLong(obj[i++]));
			fila.setNumero(parseLong(obj[i++]));
			fila.setAno(parseInteger(obj[i++]));
			fila.setSituacao(parseInteger(obj[i++]));
			fila.setEmailCoordenador((String)obj[i++]);
			fila.setDhUltimaAlteracao(parseDate(obj[i++]));
			
			fila.setPrograma(new Programa(parseInteger(obj[i++])));
			fila.getPrograma().setNome((String)obj[i++]);
			fila.getPrograma().setCodigo((String)obj[i++]);
			
			fila.getPrograma().setSituacaoPrograma(new SituacaoPrograma());
			fila.getPrograma().getSituacaoPrograma().setTipoSituacao(new TipoSituacao());
			fila.getPrograma().getSituacaoPrograma().getTipoSituacao().setDenominacao((String)obj[i++]);
			
			fila.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			fila.getPrograma().getIesPrincipal().setNmPessoa((String)obj[i++]);
			fila.getPrograma().getIesPrincipal().setSgInstituicaoEnsino((String)obj[i++]);
			
			fila.setClientelaPrograma(new ClientelaPrograma());
			fila.getClientelaPrograma().setId(parseLong(obj[i++]));
			fila.getClientelaPrograma().setClientela(new ClientelaDetalhePeriodo());
			fila.getClientelaPrograma().getClientela().setId(parseLong(obj[i++]));
			fila.getClientelaPrograma().getClientela().setDenominacao(parseString(obj[i++]));
			
			filas.add(fila);
		}
		
		return filas;		
	}

	public List<ClientelaDetalhePeriodo> listFiltroClientela(long idCalendario){
	
											
		String select = "SELECT DISTINCT cDt.NM_CLIENTELA , cdt.ID_CLIENTELA_DETALHE_PERIODO " + 
				"  FROM PPG_GESTAO.PROGRAMA_PPG ppg " + 
				"  JOIN PPG_GESTAO.CLIENTELA_PROGRAMA clPpg ON clPpg.ID_PROGRAMA = ppg.ID_PROGRAMA " + 
				"  JOIN PPG_GESTAO.CALENDARIO_EVENTO ce ON ce.ID_CALENDARIO_EVENTO = clPpg.ID_CALENDARIO_EVENTO " + 
				"  JOIN PPG_GESTAO.CLIENTELA_DETALHE_PERIODO cDt ON cDt.ID_CALENDARIO_EVENTO = ce.ID_CALENDARIO_EVENTO " + 
				"  AND cDt.ID_CLIENTELA_DETALHE_PERIODO = clPpg.ID_CLIENTELA_DETALHE_PERIODO "+
				"  AND cdt.ID_CALENDARIO_EVENTO = :idCalendario"
				   ;
		
		Query q = getEntityManager().createNativeQuery(select);
		
		q.setParameter("idCalendario", idCalendario);
		
		List<ClientelaDetalhePeriodo> listas = new ArrayList<ClientelaDetalhePeriodo>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			ClientelaDetalhePeriodo clientelaDetalhePeriodo = new ClientelaDetalhePeriodo();
			clientelaDetalhePeriodo.setDenominacao(String.valueOf(obj[i++]));
			clientelaDetalhePeriodo.setId(parseInteger(obj[i++]));
			
			listas.add(clientelaDetalhePeriodo);
		}
		
		return listas;
	}
	
	public List<FilaProcessamento> findGeralToXls(long idInstituicao, long idPrograma, int situacao, long calendario, int ano, long numero,long clientela ,boolean exibirUltimoProcessamento){
		
		String sql = " SELECT fila.id_fila_processamento,  " + 
						" fila.NR_SOLICITACAO_PROCESSAMENTO, fila.AN_SOLICITACAO_PROCESSAMENTO,   " + 
						" fila.situacao, fila.dh_ultima_alteracao,   " + 
						" programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG,   " + 
						" ies.id_instituicao_ensino, pessoa.nm_pessoa, ies.sg_instituicao_ensino,   " + 
						" clientela_programa.ID_CLIENTELA_PROGRAMA, clientela.ID_CLIENTELA_DETALHE_PERIODO,  " + 
						" clientela.NM_CLIENTELA, calendario.DS_CALENDARIO " + 
						" FROM ppg_coleta.fila_processamento fila   " + 
						" INNER JOIN ppg_gestao.clientela_programa clientela_programa ON clientela_programa.id_clientela_programa = fila.id_clientela_programa   " + 
						" INNER JOIN PPG_GESTAO.CLIENTELA_DETALHE_PERIODO clientela ON clientela.ID_CLIENTELA_DETALHE_PERIODO = clientela_programa.ID_CLIENTELA_DETALHE_PERIODO   " + 
						" INNER JOIN ppg_gestao.calendario_evento calendario ON calendario.id_calendario_evento = clientela.ID_CALENDARIO_EVENTO			 " + 
						" INNER JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = fila.id_programa " + 
						" INNER JOIN ppg_gestao.programa_instituicao_ensino pies ON (pies.id_programa = programa.id_programa  							 " + 
						" AND pies.IN_IES_PRINCIPAL = :principal)   " + 
						" INNER JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = pies.id_instituicao_ensino   " + 
						" INNER JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = ies.id_instituicao_ensino " + 
						" WHERE clientela_programa.id_calendario_evento = :idCalendario ";
								
		if(idInstituicao > 0)
			sql += " AND ies.id_instituicao_ensino = :idInstituicao ";
		
		if(idPrograma > 0)
			sql += " AND programa.id_programa = :idPrograma ";
		
		if(situacao > 0)
			sql += " AND fila.situacao = :situacao ";
		
		if(ano > 0 && numero > 0)
			sql += " AND (fila.NR_SOLICITACAO_PROCESSAMENTO = :numero and fila.AN_SOLICITACAO_PROCESSAMENTO = :ano) ";
		
		if(clientela > 0)
			sql += " AND clientela_programa.ID_CLIENTELA_DETALHE_PERIODO = :clientela ";
	
		if(exibirUltimoProcessamento)
			sql += " AND fila.NR_SOLICITACAO_PROCESSAMENTO = (SELECT MAX(filaUlt.NR_SOLICITACAO_PROCESSAMENTO) " + 
					"					                        FROM ppg_coleta.fila_processamento filaUlt " + 
					"					                        JOIN ppg_gestao.clientela_programa clientela_programaUlt ON clientela_programaUlt.id_clientela_programa = filaUlt.id_clientela_programa " + 
					"					                       WHERE filaUlt.ID_PROGRAMA = clientela_programa.ID_PROGRAMA " + 
					"					                         AND filaUlt.ID_CLIENTELA_PROGRAMA = clientela_programa.id_clientela_programa " + 
					"					                         AND clientela_programaUlt.ID_CLIENTELA_DETALHE_PERIODO = clientela_programa.ID_CLIENTELA_DETALHE_PERIODO " + 
					"					                         AND clientela_programaUlt.ID_CALENDARIO_EVENTO = clientela_programa.ID_CALENDARIO_EVENTO " + 
					"					                      )";
		sql += " ORDER BY fila.AN_SOLICITACAO_PROCESSAMENTO DESC, fila.NR_SOLICITACAO_PROCESSAMENTO DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCalendario", calendario);
		q.setParameter("principal", Boolean.TRUE);

		if(idInstituicao > 0)
			q.setParameter("idInstituicao", idInstituicao);
		
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(situacao > 0)
			q.setParameter("situacao", situacao);
		
		if(clientela > 0)
			q.setParameter("clientela", clientela);
		
		if(ano > 0 && numero > 0){
			q.setParameter("ano", ano);
			q.setParameter("numero", numero);
		}

		List<FilaProcessamento> filas = new ArrayList<FilaProcessamento>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			FilaProcessamento fila = new FilaProcessamento();
			fila.setId(parseLong(obj[i++]));
			fila.setNumero(parseLong(obj[i++]));
			fila.setAno(parseInteger(obj[i++]));
			fila.setSituacao(parseInteger(obj[i++]));
			fila.setDhUltimaAlteracao(parseDate(obj[i++]));
			
			fila.setPrograma(new Programa(parseInteger(obj[i++])));
			fila.getPrograma().setNome((String)obj[i++]);
			fila.getPrograma().setCodigo((String)obj[i++]);
			
			fila.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			fila.getPrograma().getIesPrincipal().setNmPessoa((String)obj[i++]);
			fila.getPrograma().getIesPrincipal().setSgInstituicaoEnsino((String)obj[i++]);
			
			fila.setClientelaPrograma(new ClientelaPrograma());
			fila.getClientelaPrograma().setId(parseLong(obj[i++]));
			fila.getClientelaPrograma().setClientela(new ClientelaDetalhePeriodo());
			fila.getClientelaPrograma().getClientela().setId(parseLong(obj[i++]));
			fila.getClientelaPrograma().getClientela().setDenominacao(parseString(obj[i++]));
			fila.getClientelaPrograma().setCalendario(new CalendarioColetaDados());
			fila.getClientelaPrograma().getCalendario().setDenominacao(parseString(obj[i++]));
			
			filas.add(fila);
		}
		
		return filas;		
	}
}
