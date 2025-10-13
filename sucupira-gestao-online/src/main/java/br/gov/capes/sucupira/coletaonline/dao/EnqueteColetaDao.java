package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioColetaDados;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Responsável por conter as consulta associadas ao caso de uso da enquete da coleta online
 * 
 * @author taeko
 *
 */
public class EnqueteColetaDao extends GenericDao {
	
	public long qntEnvioColetaByClientelaDetalhePeriodoCoordenador(long[] idsClientelaDetalhePeriodo, long coordenador){
		
		String sql = " SELECT COUNT(DISTINCT clientela.ID_CLIENTELA_PROGRAMA) " +
					 " FROM PPG_GESTAO.CLIENTELA_PROGRAMA clientela " +
					 "	JOIN PPG_GESTAO.CLIENTELA_DETALHE_PERIODO clientelaDetalhe ON clientelaDetalhe.ID_CLIENTELA_DETALHE_PERIODO = clientela.ID_CLIENTELA_DETALHE_PERIODO " +
					 "	JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = clientela.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.RELACIONAMENTO_PROGRAMA_IES coordenador ON coordenador.ID_PROGRAMA_SNPG = programa.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = coordenador.ID_RELACIONAMENTO " +
					 "	JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL" +
					 "	JOIN CORPORATIVO.PAPEL_PESSOA superPapel ON superPapel.ID_PAPEL_PESSOA = rel.ID_SUPER_PAPEL" +
					 "		AND superPapel.ID_PESSOA = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	LEFT JOIN PPG_ONLINE.ENQUETE_COLETA enquete ON enquete.ID_PROGRAMA = programa.ID_PROGRAMA" +
					 "		AND enquete.ID_CLIENTELA_DETALHE_PERIODO = clientelaDetalhe.ID_CLIENTELA_DETALHE_PERIODO" +

					 " WHERE programaIes.IN_IES_PRINCIPAL = :principal " +
					 "	AND (coordenador.DT_FIM_VIGENCIA IS NULL OR coordenador.DT_FIM_VIGENCIA >= :hoje)" +
					 "	AND clientelaDetalhe.DH_EXCLUSAO IS NULL" +
					 "	AND clientelaDetalhe.DH_FIM < :hoje  " +
					 "	AND " + SQLUtil.gerarStringIn("clientelaDetalhe.ID_CLIENTELA_DETALHE_PERIODO", idsClientelaDetalhePeriodo) +
					 "	AND subPapel.ID_PESSOA = :coordenador " +
					 "	AND enquete.ID_ENQUETE_COLETA IS NULL " +
					 "	AND EXISTS ( " +
					 "		SELECT 1 " +
					 "		FROM ppg_coleta.add_foto_programa addPrograma_w " +
					 "		WHERE addPrograma_w.id_clientela_programa = clientela.id_clientela_programa " +
					 " 	) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("coordenador", coordenador);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
		
		return parseLong(q.getSingleResult());
	}
	
	public long qntClientelaProgramaByClientelaDetalhePeriodoCoordenador(long[] idsClientelaDetalhePeriodo, long coordenador){
		
		String sql = "SELECT COUNT(DISTINCT clientela.ID_CLIENTELA_PROGRAMA)" +
					 " FROM PPG_GESTAO.CLIENTELA_PROGRAMA clientela " +
					 "	JOIN PPG_GESTAO.CLIENTELA_DETALHE_PERIODO clientelaDetalhe ON clientelaDetalhe.ID_CLIENTELA_DETALHE_PERIODO = clientela.ID_CLIENTELA_DETALHE_PERIODO " +
					 "	JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = clientela.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.RELACIONAMENTO_PROGRAMA_IES coordenador ON coordenador.ID_PROGRAMA_SNPG = programa.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = coordenador.ID_RELACIONAMENTO " +
					 "	JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
					 "	JOIN CORPORATIVO.PAPEL_PESSOA superPapel ON superPapel.ID_PAPEL_PESSOA = rel.ID_SUPER_PAPEL" +
					 "		AND superPapel.ID_PESSOA = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	LEFT JOIN PPG_ONLINE.ENQUETE_COLETA enquete ON enquete.ID_PROGRAMA = programa.ID_PROGRAMA" +
					 "		AND enquete.ID_CLIENTELA_DETALHE_PERIODO = clientelaDetalhe.ID_CLIENTELA_DETALHE_PERIODO" +
					 " WHERE programaIes.IN_IES_PRINCIPAL = :principal " +
					 "	AND (coordenador.DT_FIM_VIGENCIA IS NULL OR coordenador.DT_FIM_VIGENCIA >= :hoje)" +
					 "	AND clientelaDetalhe.DH_EXCLUSAO IS NULL" +
					 "	AND clientelaDetalhe.DH_FIM < :hoje  " +
					 "	AND " + SQLUtil.gerarStringIn("clientelaDetalhe.ID_CLIENTELA_DETALHE_PERIODO", idsClientelaDetalhePeriodo) +
					 "	AND subPapel.ID_PESSOA = :coordenador " +
					 "	AND enquete.ID_ENQUETE_COLETA IS NULL ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("coordenador", coordenador);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
		
		return parseLong(q.getSingleResult());
	}
	
	public boolean existeEnqueteNaoPreenchidaByClientelaDetalhePeriodoCoordenador(long[] idsClientelaDetalhePeriodo, long coordenador){
		return qntClientelaProgramaByClientelaDetalhePeriodoCoordenador(idsClientelaDetalhePeriodo, coordenador) > 0;
	}
	
	public Map<ClientelaDetalhePeriodo,List<Programa>> findProgramasByClientelaDetalhePeriodoCoordenador(long[] idsClientelaDetalhePeriodo, long idCoordenador, boolean enviados){
		
		String sql = " SELECT clientelaDetalhe.ID_CLIENTELA_DETALHE_PERIODO, " +
					 "		  clientelaDetalhe.nm_clientela, " +
					 "		  clientelaDetalhe.DH_INICIO, " +
					 "		  clientelaDetalhe.DH_FIM, " +
					 "		  calendario.ID_CALENDARIO_EVENTO," +
					 "		  calendario.DS_CALENDARIO, " +
					 "		  calendario.AN_BASE," +
					 "		  programa.ID_PROGRAMA," +
					 "		  programa.CD_PROGRAMA_PPG," +
					 "		  programa.NM_PROGRAMA " +
					 " FROM PPG_GESTAO.CLIENTELA_PROGRAMA clientela " +
					 "	JOIN PPG_GESTAO.CLIENTELA_DETALHE_PERIODO clientelaDetalhe ON clientelaDetalhe.ID_CLIENTELA_DETALHE_PERIODO = clientela.ID_CLIENTELA_DETALHE_PERIODO " +
					 "	JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = clientela.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.RELACIONAMENTO_PROGRAMA_IES coordenador ON coordenador.ID_PROGRAMA_SNPG = programa.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = coordenador.ID_RELACIONAMENTO " +
					 "	JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
					 "	JOIN CORPORATIVO.PAPEL_PESSOA superPapel ON superPapel.ID_PAPEL_PESSOA = rel.ID_SUPER_PAPEL" +
					 "		AND superPapel.ID_PESSOA = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	LEFT JOIN PPG_ONLINE.ENQUETE_COLETA enquete ON enquete.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "		AND enquete.ID_CLIENTELA_DETALHE_PERIODO = clientelaDetalhe.ID_CLIENTELA_DETALHE_PERIODO " + 
		
					" WHERE programaIes.IN_IES_PRINCIPAL = :principal " +
					"	AND (coordenador.DT_FIM_VIGENCIA IS NULL OR coordenador.DT_FIM_VIGENCIA >= :hoje)" +
					"	AND clientelaDetalhe.DH_EXCLUSAO IS NULL" +
					"	AND clientelaDetalhe.DH_FIM < :hoje  " +
					"	AND " + SQLUtil.gerarStringIn("clientelaDetalhe.ID_CLIENTELA_DETALHE_PERIODO", idsClientelaDetalhePeriodo) +
					"	AND subPapel.ID_PESSOA = :coordenador " +
					"	AND enquete.ID_ENQUETE_COLETA IS NULL " +
					"	AND " + (enviados ? " EXISTS " : " NOT EXISTS ") + " ( " +
					" 		SELECT 1 " +
					"		FROM ppg_coleta.add_foto_programa addPrograma_w " +
					"		WHERE addPrograma_w.id_clientela_programa = clientela.id_clientela_programa " +
					" ) "; 
				
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("coordenador", idCoordenador);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
		
		List<Object[]> lista = q.getResultList();
		Map<ClientelaDetalhePeriodo,List<Programa>> resultado = new HashMap<ClientelaDetalhePeriodo,List<Programa>>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			ClientelaDetalhePeriodo clientela = new ClientelaDetalhePeriodo();
			
			clientela.setId(parseLong(obj[i++]));
			clientela.setDataInicio(parseDate(obj[i++]));
			clientela.setDataFim(parseDate(obj[i++]));
			
			CalendarioColetaDados calendario = new CalendarioColetaDados();
			calendario.setId(parseLong(obj[i++]));
			calendario.setDenominacao(parseString(obj[i++]));
			calendario.setAnoBase(parseInteger(obj[i++]));
			clientela.setCalendario(calendario);
			
			Programa programa = new Programa(parseLong(obj[i++]));
			programa.setCodigo(parseString(obj[i++]));
			programa.setNome(parseString(obj[i++]));
			
			
			if (!resultado.containsKey(clientela))
				resultado.put(clientela, new ArrayList<Programa>());
			
			if (!resultado.get(clientela).contains(programa))
				resultado.get(clientela).add(programa);
		}
		
		return resultado;
	}
	
	public boolean existeRespotaEnqueteByClientelaDetalhePeriodoPrograma(long idClientelaDetalhePeriodo, long idPrograma){
		
		String sql = " SELECT COUNT(DISTINCT enquete.ID_ENQUETE_COLETA) " +
					 " FROM PPG_ONLINE.ENQUETE_COLETA enquete " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = enquete.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.CLIENTELA_DETALHE_PERIODO clientelaDetalhe ON clientelaDetalhe.ID_CLIENTELA_DETALHE_PERIODO = enquete.ID_CLIENTELA_DETALHE_PERIODO " +
					 "	JOIN PPG_GESTAO.CLIENTELA_PROGRAMA clientela ON clientela.ID_CLIENTELA_DETALHE_PERIODO = clientelaDetalhe.ID_CLIENTELA_DETALHE_PERIODO " +
					 "		AND clientela.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 " WHERE clientelaDetalhe.ID_CLIENTELA_DETALHE_PERIODO = :idClientelaDetalhePeriodo " +
					 "	AND programa.ID_PROGRAMA = :programa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idClientelaDetalhePeriodo", idClientelaDetalhePeriodo);
		q.setParameter("programa", idPrograma);
		
		return parseLong(q.getSingleResult()) > 0;
		
	}
	
}
