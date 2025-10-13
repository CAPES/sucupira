package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioColetaDados;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * Responsável por realizar as consultas sobre a entidade {@link ClientelaPrograma}
 * @author Jusabe Samuel
 */
public class ClientelaProgramaDao extends GenericDao{

	/**
	 * 
	 */
	private static final long serialVersionUID = -7707842986819322913L;

	/**
	 * Retorna a clientela programa vigente para o programa e o calendário
	 * @param idPrograma
	 * @param idCalendario
	 * @return
	 */
	public ClientelaPrograma findVigente(long idPrograma, long idCalendario){
		
		String hql = " SELECT cp " +
					 " FROM ClientelaPrograma cp " +
					 " JOIN cp.clientela clientela " +
					 " WHERE clientela.dataExclusao IS NULL " +
					 " AND cp.calendario.id = :idCalendario " +
					 " AND cp.programa.id = :idPrograma " +
					 " AND ( " +
					 "	SYSDATE BETWEEN clientela.dataInicio AND clientela.dataFim " +
					 " ) " +
					 " ORDER BY clientela.dataFim DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setMaxResults(1);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idCalendario", idCalendario);
		
		@SuppressWarnings("unchecked")
		List<ClientelaPrograma> result = q.getResultList();
		
		if(!result.isEmpty()){
			return result.get(0);
		}
		
		return null;
	}
	
	/**
	 * Retorna a clientela de programa coletado e com calendário em período de Homologação, 
	 * @param idPrograma
	 * @param idCalendario
	 * @return
	 */
	public ClientelaPrograma findClientelaDeProgramaColetadoComCalendarioEmPeriodoDeHomologacao(long idPrograma, long idCalendario){	
		
		String hql = " SELECT cp " +
				     "   FROM ClientelaPrograma cp " +
				     "   JOIN cp.clientela clientela " +
				     "  WHERE clientela.dataExclusao IS NULL " +
				     "    AND cp.calendario.id = :idCalendario " +
				     "    AND cp.programa.id = :idPrograma " +
				     "    AND clientela.dataExclusao IS NULL " +
				     "    AND SYSDATE > clientela.dataFim " + 
			         "    AND SYSDATE <= clientela.dataFinalHomologacao " +
				     "  ORDER BY clientela.dataFim DESC ";
	
		Query q = getEntityManager().createQuery(hql);
		q.setMaxResults(1);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idCalendario", idCalendario);
		
		@SuppressWarnings("unchecked")
		List<ClientelaPrograma> result = q.getResultList();
		
		if(!result.isEmpty()){
			return result.get(0);
		}
	
		return null;		
		
	}	
	
	
	/**
	 * Retorna a {@link ClientelaPrograma} para o programa e a {@link ClientelaDetalhePeriodo}
	 * @param idPrograma
	 * @param idCalendario
	 * @return
	 */
	public ClientelaPrograma findByProgramaClientelaDetalhePeriodo(long idPrograma, long idClientelaDetalhePeriodo){
		HashSet<ClientelaPrograma> lista = findGeral(idPrograma, idClientelaDetalhePeriodo);
		if(lista.isEmpty()){
			return null;
		}
		return lista.iterator().next();
	}
	
	/**
	 * Retorna o conjunto da {@link ClientelaPrograma} de uma {@link ClientelaDetalhePeriodo} e/ou {@link Programa}
	 * @param idPrograma
	 * @param idClientelaDetalhePeriodo
	 * @return
	 */
	public HashSet<ClientelaPrograma> findGeral(long idPrograma, long idClientelaDetalhePeriodo){
		return privateFindGeral(idPrograma, idClientelaDetalhePeriodo, false, null);
	}
	
	/**
	 * Retorna o conjunto de {@link ClientelaPrograma} de uma {@link ClientelaDetalhePeriodo} que não está presente da lista fornecida
	 * @param idClientelaDetalhePeriodo
	 * @param idsClientelaPrograma
	 * @return
	 */
	public HashSet<ClientelaPrograma> findGeralNotInClientelaPrograma(long idClientelaDetalhePeriodo, Collection<Long> idsClientelaPrograma){
		return privateFindGeral(0, idClientelaDetalhePeriodo, false, idsClientelaPrograma);
	}
	
	/**
	 * Retorna o conjunto de {@link ClientelaPrograma} de acordo com os filtros informados
	 * @param idPrograma
	 * @param idClientelaDetalhePeriodo
	 * @param inOuNotInClientelaPrograma
	 * @param idsClientelaPrograma
	 * @return
	 */
	public HashSet<ClientelaPrograma> privateFindGeral(long idPrograma, long idClientelaDetalhePeriodo, boolean inOuNotInClientelaPrograma, Collection<Long> idsClientelaPrograma){
		
		String hql = " SELECT cp.id, cp.programa.id, cp.clientela.id, cp.calendario.id " +
					 " FROM ClientelaPrograma cp " +
					 " JOIN cp.clientela clientela " +
					 " WHERE 1=1 ";
					 
		if(idPrograma > 0){
			hql += " AND cp.programa.id = :idPrograma ";
		}
		if(idClientelaDetalhePeriodo > 0){
			hql += " AND cp.clientela.id = :idClientelaDetalhePeriodo ";
		}
		if(isNotEmpty(idsClientelaPrograma)){
			if(inOuNotInClientelaPrograma){
				hql += " AND " + SQLUtil.gerarStringIn("cp.id", idsClientelaPrograma);
			}else{
				hql += " AND NOT " + SQLUtil.gerarStringIn("cp.id", idsClientelaPrograma);
			}
		}
					 
		hql += " ORDER BY clientela.dataFim DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		
		if(idPrograma > 0){
			q.setParameter("idPrograma", idPrograma);
		}
		if(idClientelaDetalhePeriodo > 0){
			q.setParameter("idClientelaDetalhePeriodo", idClientelaDetalhePeriodo);
		}
		
		HashSet<ClientelaPrograma> result = new LinkedHashSet<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			ClientelaPrograma clientela = new ClientelaPrograma();
			clientela.setId(parseLong(obj[i++]));
			clientela.setPrograma(new Programa(parseLong(obj[i++])));
			clientela.setClientela(new ClientelaDetalhePeriodo());
			clientela.getClientela().setId(parseLong(obj[i++]));
			clientela.setCalendario(new CalendarioColetaDados(parseLong(obj[i++])));
			result.add(clientela);
		}
		
		return result;
	}
	
	/**
	 * Retorna todas os programas associados a clientela agrupado pela instituição de ensino
	 * @param idClientelaDetalhePeriodo
	 * @return
	 */
	public Map<InstituicaoEnsino, Collection<Programa>> findMapaProgramaIesByClientelaDetalhePeriodo(long idClientelaDetalhePeriodo){
		
		String sql =  	" SELECT ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoa_ies.nm_pessoa, " +
						" prog.id_programa, prog.NM_PROGRAMA, prog.CD_PROGRAMA_PPG, " +
						" sit.ID_TP_SITUACAO_CURSO_PROGRAMA, sit.NM_TIPO_SITUACAO, " +
						" areaAv.id_area_avaliacao, areaAv.nm_area_avaliacao " +
						
						" FROM ppg_gestao.clientela_programa clientelaProg " +
						" JOIN ppg_gestao.programa_ppg prog on prog.id_programa = clientelaProg.id_programa " +
						" JOIN PPG_GESTAO.PROGRAMA_SITUACAO progSit on progSit.ID_PROGRAMA_SITUACAO = prog.ID_PROGRAMA_SITUACAO_ATUAL " +
						" JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA sit on sit.ID_TP_SITUACAO_CURSO_PROGRAMA = progSit.ID_TP_SITUACAO_PROGRAMA " +
						" JOIN corporativo.area_conhecimento areaC on areaC.id_area_conhecimento = prog.ID_AREA_CONHECIMENTO_ATUAL " +
						" JOIN corporativo.area_avaliacao areaAv on areaAv.id_area_avaliacao = areaC.id_area_avaliacao  " +
						
						" JOIN ppg_gestao.programa_instituicao_ensino pies ON ( " +
						"	pies.id_programa = prog.id_programa " +
						" 	AND pies.IN_IES_PRINCIPAL = :principal " +
						" ) " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = pies.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " +
						
						" WHERE clientelaProg.id_clientela_detalhe_periodo = :idClientelaDetalhePeriodo ";


		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idClientelaDetalhePeriodo", idClientelaDetalhePeriodo);
		
		Comparator<InstituicaoEnsino> comparatorIes = new Comparator<InstituicaoEnsino>() {
			public int compare(InstituicaoEnsino o1, InstituicaoEnsino o2) {
				return o1.getNomeSigla().compareTo(o2.getNomeSigla());
			}
		};
		
		Comparator<Programa> comparatorPrograma = new Comparator<Programa>() {
			public int compare(Programa o1, Programa o2) {
				return o1.getDescricao().compareTo(o2.getDescricao());
			}
		};

		TreeMap<InstituicaoEnsino, Collection<Programa>> mapa = new TreeMap<InstituicaoEnsino, Collection<Programa>>(comparatorIes);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int i = 0;
			
			InstituicaoEnsino ies = new InstituicaoEnsino(parseLong(obj[i++]));
			ies.setSgInstituicaoEnsino((String)obj[i++]);
			ies.setNmPessoa((String)obj[i++]);
			
			Programa programa = new Programa(parseLong(obj[i++]));
			programa.setNome((String)obj[i++]);
			programa.setCodigo((String)obj[i++]);
			
			programa.setSituacaoPrograma(new SituacaoPrograma());
			programa.getSituacaoPrograma().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			programa.getSituacaoPrograma().getTipoSituacao().setDenominacao((String)obj[i++]);
		
			programa.setAreaConhecimento(new AreaConhecimento());
			programa.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
			programa.getAreaConhecimento().getAreaAvaliacao().setNome((String)obj[i++]);
		
			if(!mapa.containsKey(ies)){
				mapa.put(ies, new TreeSet<Programa>(comparatorPrograma));
			}
			
			mapa.get(ies).add(programa);
		}
		
		return mapa;
	}
	
	public boolean isClientelaNaFilaProcessamento(long idClientelaPrograma) {
		
		String sql = " SELECT fila.id_fila_processamento " +
			     " FROM ppg_coleta.fila_processamento fila " +
			     " WHERE fila.id_clientela_programa = :idClientelaPrograma ";
		
	Query q = getEntityManager().createNativeQuery(sql);
	q.setParameter("idClientelaPrograma", idClientelaPrograma);
	
	return q.getResultList().isEmpty() ? false: true;
		
	}
}
