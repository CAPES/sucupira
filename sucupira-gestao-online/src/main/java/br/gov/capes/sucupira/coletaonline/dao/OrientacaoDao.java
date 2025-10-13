package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;

/**
 * DAO responsável por realizar consultas referentes as orientações
 * 
 * @author Jusabe Samuel
 *
 */
public class OrientacaoDao extends GenericDao{
		
	/**
	 * Retorna o orientador principal baseado no discente
	 * 
	 * @param idRelDiscente
	 * @return
	 */
	public Orientacao findOrientadorPrincipalByDiscente(long idDiscente,Date dataTrabalho){
		
		String hql =   " SELECT orientacao.id, orientacao.inicio, orientacao.fim, orientacao.inPrincipal, orientacao.dataExclusao," +
					   " d.id, d.associacaoIesDiscenteAtual.idDiscenteLegado, d.grauAcademico.id, " +
					   " relDiscente.id, " +
					   " relOrientador.id, pessoa.nmPessoa " +
					   " FROM Orientacao orientacao" +
					   " JOIN orientacao.relacionamentoOrientador relOrientador " +
					   " JOIN relOrientador.subPapel subPapelOri " +
					   " JOIN subPapelOri.pessoa pessoa " +
					   " JOIN orientacao.relacionamentoDiscente relDiscente " +
					   " JOIN orientacao.discente d " +
					   " WHERE orientacao.inicio <= :dataAtual " +
					   " AND ((orientacao.fim IS NULL) OR (orientacao.fim >= :dataAtual)) " +
					   " AND orientacao.inPrincipal = :principal " + 
					   " AND d.id = :idDiscente ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("dataAtual", dataTrabalho);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idDiscente", idDiscente);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){

			int i = 0;
			Orientacao o = new Orientacao();
			o.setDiscente(new Discente());
			o.getDiscente().setGrauAcademico(new GrauAcademico());
			o.setRelacionamentoOrientador(new RelacionamentoPessoa());
			o.getRelacionamentoOrientador().setSubPapel(new PapelPessoa());
			o.getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica());

			o.setId((Long)obj[i++]);
			o.setInicio((Date)obj[i++]);
			o.setFim((Date)obj[i++]);
			o.setInPrincipal((Boolean)obj[i++]);
			o.setDataExclusao((Date)obj[i++]);
			o.getDiscente().setId((Long)obj[i++]);
			o.getDiscente().getAssociacaoIesDiscenteAtual().setIdDiscenteLegado((Long)obj[i++]);
			o.getDiscente().getGrauAcademico().setId((Long)obj[i++]);
			o.setRelacionamentoDiscente(new RelacionamentoPessoa((Long)obj[i++]));
			o.getRelacionamentoOrientador().setId((Long)obj[i++]);
			o.getRelacionamentoOrientador().getPessoa().setNmPessoa((String)obj[i++]);
			
			return o;
		}
		
		return null;
	}
	
	/**
	 * Responsável por popular os orientadores principais vigentes dos {@link Discente}
	 * 
	 * @param discentes
	 * @return
	 */
	public List<Discente> fillOrientadorPrincipalByDiscentes(List<Discente> discentes, int ano){
		StringBuilder hql = new StringBuilder();
		
		hql.append(" SELECT discente.id, orientacao.id, pessoa.nmPessoa, " +
				   " orientacao.inicio, orientacao.fim " +
				   " FROM Orientacao orientacao" +
				   " JOIN orientacao.relacionamentoOrientador relOrientador " +				   
				   " JOIN orientacao.discente discente " +
				   " JOIN relOrientador.subPapel subPapel" +
				   " JOIN subPapel.pessoa pessoa "+				   
				   " WHERE EXTRACT(YEAR FROM orientacao.inicio) <= :ano " +
				   " AND ( " +
				   "	orientacao.fim IS NULL " +
				   "	OR EXTRACT(YEAR FROM orientacao.fim) >= :ano" +
				   " ) " +
				   " AND orientacao.inPrincipal = :principal " + 
				   " AND " + SQLUtil.gerarStringInPersistDB("discente.id", discentes) +
				   " ORDER BY orientacao.inicio DESC ");
		
		Query q = getEntityManager().createQuery(hql.toString());
		q.setParameter("ano", ano);
		q.setParameter("principal", Boolean.TRUE);		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){			
			for(Discente d: discentes){
				int i=0;
				if(d.getId() == (long)obj[i++] && isEmpty(d.getOrientador())){
						
					Orientacao orientador = new Orientacao();
					orientador.setId((long)obj[i++]);
					orientador.setRelacionamentoOrientador(new RelacionamentoPessoa());
					orientador.getRelacionamentoOrientador().setSubPapel(new PapelPessoa());
					orientador.getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica());
					orientador.getRelacionamentoOrientador().getSubPapel().getPessoa().setNmPessoa((String) obj[i++]);								
					orientador.setInicio((Date) obj[i++]);
					orientador.setFim((Date) obj[i++]);
					d.setOrientador(orientador);
						
				}
			}
		}		

		return discentes;
	}	
	
	/**
	 * Retorna o quantitativo de {@link Orientacao} de um docente no programa
	 * 
	 * @param idPrograma
	 * @param inPrograma
	 * @param idPessoa
	 * @param ano
	 * @param principal
	 * @return
	 */
	public HashMap<Long, HashMap<Long, Integer>> findOrientacoesDocenteAtivoByPrograma(long idPrograma, boolean inPrograma, long idPessoa, int ano, boolean principal) {
		
		String sql = " SELECT COUNT(DISTINCT orientacao.id_discente), discente.id_grau_academico, discente.id_programa "
				+ " FROM ppg_online.orientacao orientacao "
				+ " JOIN ppg_online.docente d ON d.id_relacionamento = orientacao.id_rel_orientador "
				+ " JOIN ppg_online.docente_categoria dc ON dc.id_docente = d.id_docente "
				+ " JOIN ppg_online.discente discente on discente.id_discente = orientacao.id_discente "
				+ " JOIN corporativo.relacionamento_pessoa rel_orientador on rel_orientador.id_relacionamento = orientacao.id_rel_orientador "
				+ " JOIN corporativo.papel_pessoa sub_papel on sub_papel.id_papel_pessoa = rel_orientador.id_sub_papel "
				+ " WHERE discente.id_programa " + (inPrograma ? "=" : "<>") + " :idPrograma " 
				+ " AND orientacao.in_principal = :principal "
				+ " AND rel_orientador.id_tipo_relacionamento = :idTipoRelacionamento "
				+ " AND sub_papel.id_pessoa = :idPessoa " 
				+ " AND ( "
				+ " 	(EXTRACT(YEAR FROM orientacao.dt_inicio_orientacao) <= :ano "
				+ "  	AND ("
				+ "			orientacao.dt_fim_orientacao IS NULL  "
				+ "  		OR "
				+ "			EXTRACT(YEAR FROM orientacao.dt_fim_orientacao) >= :ano   "
				+ "			)  "
				+ "		) "
				+ " 	OR EXTRACT(YEAR FROM orientacao.dt_inicio_orientacao) = :ano "
				+ " 	OR EXTRACT(YEAR FROM orientacao.dt_fim_orientacao) = :ano  "
				+ "	) "
				+ " AND EXTRACT(YEAR FROM dc.dt_inicio) <= :ano " 
				+ " AND ( " 
				+ " 	dc.dt_fim IS NULL "
				+ " 	OR EXTRACT(YEAR FROM dc.dt_fim) >= :ano " 
				+ " ) "
				+ " GROUP BY discente.id_programa, discente.id_grau_academico ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoRelacionamento", TipoRelacionamentoPessoa.TIPO_DOCENCIA);
		q.setParameter("principal", principal ? 1 : 0);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idPessoa", idPessoa);

		if (ano > 0) {
			q.setParameter("ano", ano);
		}

		HashMap<Long, HashMap<Long, Integer>> mapa = new HashMap<Long, HashMap<Long, Integer>>();

		@SuppressWarnings("unchecked")
		List<Object[]> results = q.getResultList();
		for (Object[] obj : results) {
			int i = 0;

			Integer qtdOrientacoes = ((BigDecimal) obj[i++]).intValue();
			Long idGrauAcademico = ((BigDecimal) obj[i++]).longValue();
			Long idProgramaRetorno = ((BigDecimal) obj[i++]).longValue();

			if (!mapa.containsKey(idProgramaRetorno))
				mapa.put(idProgramaRetorno, new HashMap<Long, Integer>());

			mapa.get(idProgramaRetorno).put(idGrauAcademico, qtdOrientacoes);
		}
		return mapa;
	}

	public HashMap<Long, Long> findOrientacoesPosDoc(long idRelacionamento, long ano) {
		String sql = " SELECT COUNT(orientacao.ID_DISCENTE), discente.ID_GRAU_ACADEMICO " +
				" FROM PPG_ONLINE.ORIENTACAO orientacao " +
				"	JOIN PPG_ONLINE.POS_DOC posDoc ON posDoc.ID_RELACIONAMENTO = orientacao.ID_REL_ORIENTADOR " +
				"	JOIN PPG_ONLINE.DISCENTE discente ON discente.ID_DISCENTE = orientacao.ID_DISCENTE " +
				" WHERE posDoc.ID_RELACIONAMENTO = :idRelacionamento";
		
		if (ano > 0)
			sql += "	AND ( " +
						"      (EXTRACT(YEAR FROM orientacao.dt_inicio_orientacao) <= :ano AND (orientacao.dt_fim_orientacao IS NULL OR EXTRACT(YEAR FROM orientacao.dt_fim_orientacao) >= :ano)) " +
						"      OR EXTRACT(YEAR FROM orientacao.dt_inicio_orientacao) = :ano " +
						"      OR EXTRACT(YEAR FROM orientacao.dt_fim_orientacao) = :ano " +
						" 	) ";
		
		sql += " GROUP BY discente.ID_GRAU_ACADEMICO ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idRelacionamento", idRelacionamento);
		
		if (ano > 0)
			q.setParameter("ano", ano);

		HashMap<Long, Long> mapaQtdOrientacoes = new HashMap<>();

		List<Object[]> results = q.getResultList();
		for (Object[] obj : results) {
			mapaQtdOrientacoes.put(parseLong(obj[1]), parseLong(obj[0]));
		}

		return mapaQtdOrientacoes;
	}
	
	
	/**
	 * Retorna o quantitativo de {@link Orientacao} de um participante externo no programa
	 * @param idPrograma
	 * @param inPrograma
	 * @param idPessoa
	 * @param ano
	 * @param principal
	 * @return
	 */
	public HashMap<Long, HashMap<Long, Integer>> findOrientacoesParticipanteExternoAtivoByPrograma(long idPrograma, boolean inPrograma, long idPessoa, int ano, boolean principal) {

		String sql = " SELECT COUNT(DISTINCT orientacao.id_discente), discente.id_grau_academico, discente.id_programa "
				+ " FROM ppg_online.orientacao orientacao "
				
				+ " JOIN ppg_online.participante_ppg_ies partProgIes ON orientacao.ID_REL_ORIENTADOR = partProgIes.ID_RELACIONAMENTO "
				+ " LEFT JOIN ppg_online.TP_PARTICIPACAO_PARTICIPANTE tipoPartExt ON partProgIes.ID_PARTICIPANTE_PPG_IES = tipoPartExt.ID_PARTICIPANTE_PPG_IES "
				
				+ " JOIN ppg_online.discente discente on discente.id_discente = orientacao.id_discente "
				+ " JOIN corporativo.relacionamento_pessoa rel_orientador on rel_orientador.id_relacionamento = orientacao.id_rel_orientador "
				+ " JOIN corporativo.papel_pessoa sub_papel on sub_papel.id_papel_pessoa = rel_orientador.id_sub_papel "
				+ " WHERE discente.id_programa " + (inPrograma ? "=" : "<>") + " :idPrograma " 
				+ " AND orientacao.in_principal = :principal "
				+ " AND rel_orientador.id_tipo_relacionamento = :idTipoRelacionamento "
				+ " AND sub_papel.id_pessoa = :idPessoa ";
		
		if(ano > 0){
			sql+=" AND ( "
				+ " 	(EXTRACT(YEAR FROM orientacao.dt_inicio_orientacao) <= :ano "
				+ "  	AND ("
				+ "			orientacao.dt_fim_orientacao IS NULL  "
				+ "  		OR "
				+ "			EXTRACT(YEAR FROM orientacao.dt_fim_orientacao) >= :ano   "
				+ "			)  "
				+ "		) "
				+ " 	OR EXTRACT(YEAR FROM orientacao.dt_inicio_orientacao) = :ano "
				+ " 	OR EXTRACT(YEAR FROM orientacao.dt_fim_orientacao) = :ano  "
				+ "	) "
				
				+ " AND ((EXTRACT(YEAR FROM tipoPartExt.dh_inicio) <= :ano " 
				+ "		AND (tipoPartExt.dh_fim IS NULL "
				+ "			OR EXTRACT(YEAR FROM tipoPartExt.dh_fim) >= :ano "
				+ "		) "
				+ " 	) OR partProgIes.id_participante_ppg_ies not in ( "
				+ "		select tipoPartExt2.id_participante_ppg_ies "
				+ "		from ppg_online.tp_participacao_participante tipoPartExt2 " 
				+ "	) "
				+ " ) ";
		}
		
		sql+=" GROUP BY discente.id_programa, discente.id_grau_academico ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoRelacionamento", TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO);
		q.setParameter("principal", principal ? 1 : 0);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idPessoa", idPessoa);
		
		if (ano > 0) {
			q.setParameter("ano", ano);
		}
		
		HashMap<Long, HashMap<Long, Integer>> mapa = new HashMap<Long, HashMap<Long, Integer>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> results = q.getResultList();
		for (Object[] obj : results) {
			int i = 0;
			
			Integer qtdOrientacoes = ((BigDecimal) obj[i++]).intValue();
			Long idGrauAcademico = ((BigDecimal) obj[i++]).longValue();
			Long idProgramaRetorno = ((BigDecimal) obj[i++]).longValue();
			
			if (!mapa.containsKey(idProgramaRetorno))
				mapa.put(idProgramaRetorno, new HashMap<Long, Integer>());
			
			mapa.get(idProgramaRetorno).put(idGrauAcademico, qtdOrientacoes);
		}
		return mapa;
	}
	
	private String selectByProgTipoRelacionamento() {
		boolean anoPeriodo = false;
		StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
		StackTraceElement element = stackTrace[2];
		if( element.getMethodName().equals("findByProgramaPessoaTipoRelacionamentoAnoPeriodo" ))
			anoPeriodo = true;
		
		String sql = " SELECT orientacao.id_orientacao, orientacao.in_principal, pessoadiscente.nm_pessoa, " +
					 " grauDiscente.id_grau_academico, grauDiscente.nm_grau_academico, " +
					 " discente.id_discente, orientacao.dt_inicio_orientacao, orientacao.dt_fim_orientacao " + 
					 
					 " FROM PPG_ONLINE.orientacao orientacao " +
					 " JOIN PPG_ONLINE.discente discente ON orientacao.id_discente = discente.id_discente " +
					 " JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente " +
					 " JOIN corporativo.relacionamento_pessoa relPessoaDiscente ON relPessoaDiscente.id_relacionamento = dis_ies.id_relacionamento " +
					 " JOIN corporativo.papel_pessoa papelPessoaDiscente ON papelPessoaDiscente.id_papel_pessoa = relPessoaDiscente.id_sub_papel " +
					 " JOIN corporativo.pessoa pessoaDiscente ON pessoaDiscente.id_pessoa = papelPessoaDiscente.id_pessoa " +
					 " JOIN corporativo.grau_academico grauDiscente on grauDiscente.id_grau_academico = discente.id_grau_academico " +
					 " JOIN CORPORATIVO.relacionamento_pessoa relOrientador ON orientacao.id_rel_orientador = relorientador.id_relacionamento " +
					 " JOIN CORPORATIVO.papel_pessoa papelOrientador ON relorientador.id_sub_papel = papelorientador.id_papel_pessoa " +
					 
					 " WHERE discente.id_programa = :idPrograma	" +
					 " AND relorientador.id_tipo_relacionamento = :idTipoRelacionamento " +
				 " AND papelorientador.id_pessoa = :idPessoaDocente " ;

	  			 if(anoPeriodo) {
					sql += DiscenteDao.FILTRO_SITUACAO_PERIODO_IES;
				 }else{
					sql += DiscenteDao.FILTRO_SITUACAO_ANO_IES;
				 }

		return sql;
	}

	public List<Orientacao> findByProgramaPessoaTipoRelacionamentoAnoPeriodo(Long idPrograma, Long idPessoaDocente, Long idTipoRelacionamento, Date dataInicial, Date dataFinal){
		String sql = selectByProgTipoRelacionamento();

		if(isNotEmpty(dataInicial) && isNotEmpty(dataFinal)){
			sql += " AND ( " +
					"		(orientacao.dt_inicio_orientacao >= :dataInicial " +
					"		 AND (orientacao.dt_fim_orientacao IS NULL  OR orientacao.dt_fim_orientacao <= :dataFinal ))) ";
		}


		Query q = getEntityManager().createNativeQuery(sql);

		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idTipoRelacionamento", idTipoRelacionamento);
		q.setParameter("idPessoaDocente", idPessoaDocente);

		if(isNotEmpty(dataInicial) && isNotEmpty(dataFinal)){
			q.setParameter("dataInicial", dataInicial);
			q.setParameter("dataFinal", dataFinal);
		}

		@SuppressWarnings("unchecked")
		List<Object[]> results = q.getResultList();

		return preparaListaByResultado(results);
	}

	/**
	 * Retorna as {@link Orientacao} de um participante externo no programa de um determinado
	 * ano
	 *
	 * @param idPrograma
	 * @param idPessoaDocente
	 * @param ano
	 * @return
	 */
	public List<Orientacao> findByProgramaPessoaTipoRelacionamentoAno(Long idPrograma, Long idPessoaDocente, Long idTipoRelacionamento, int ano){

		String sql = selectByProgTipoRelacionamento();


		if(ano > 0) {
			sql += " AND ( " +
					 "		(EXTRACT(YEAR FROM orientacao.dt_inicio_orientacao) <= :ano " +
					 "		 AND (orientacao.dt_fim_orientacao IS NULL  " +
					 "			  OR EXTRACT(YEAR FROM orientacao.dt_fim_orientacao) >= :ano " +
					 "			 ) " +
					 "		) " +
					 "		OR EXTRACT(YEAR FROM orientacao.dt_inicio_orientacao) = :ano " +
					 "		OR EXTRACT(YEAR FROM orientacao.dt_fim_orientacao) = :ano " +
					 "	  ) ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idTipoRelacionamento", idTipoRelacionamento);
		q.setParameter("idPessoaDocente", idPessoaDocente);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object[]> results = q.getResultList();

		return preparaListaByResultado(results);
	}
	private List<Orientacao> preparaListaByResultado(List<Object[]> results){
		List<Orientacao> orientacoes = new ArrayList<Orientacao>();
		for(Object[] obj: results){
			Orientacao o = new Orientacao();
			int i = 0;
			o.setId(((BigDecimal)obj[i++]).longValue());
			o.setInPrincipal(((BigDecimal)obj[i++]).intValue() == 1);
			o.setDiscente(new Discente());
			o.getDiscente().setPessoa(new PessoaFisica());
			o.getDiscente().getPessoa().setNmPessoa((String) obj[i++]);
			o.getDiscente().setGrauAcademico(new GrauAcademico(parseLong(obj[i++])));
			o.getDiscente().getGrauAcademico().setNome((String) obj[i++]);
			o.getDiscente().setId(((BigDecimal) obj[i++]).longValue());
			o.setInicio(parseDate(obj[i++]));
			o.setFim(parseDate(obj[i++]));
			
			orientacoes.add(o);
		}
		
		return orientacoes;
	}
	
	/**
	 * Retorna as orientações de um docente no programa
	 * @param idRelacionamentoDocente
	 * @param idPrograma
	 * @return
	 */
	public List<Orientacao> findByRelacionamentoPrograma(long idRelacionamentoOrientador, long idRelacionamentoDiscente, long idPrograma){
		
		String sql = 	" SELECT DISTINCT ori.id_orientacao, " +
						" ori.dt_inicio_orientacao, ori.dt_fim_orientacao, ori.in_principal, ori.DH_EXCLUSAO, " +
						" ori.id_rel_orientador, ori.id_rel_discente, ori.id_discente " + 
						" FROM ppg_online.orientacao ori " +
						" JOIN ppg_online.discente discente ON discente.id_discente = ori.id_discente " +					 
						" WHERE discente.id_programa = :idPrograma ";
		
		if(idRelacionamentoOrientador > 0)
			sql += " AND ori.id_rel_orientador = :idRelacionamentoOrientador ";
		
		if(idRelacionamentoDiscente > 0)
			sql += " AND ori.id_rel_discente = :idRelacionamentoDiscente ";
		
		Query q = getEntityManager().createNativeQuery(sql);		
		q.setParameter("idPrograma", idPrograma);
		
		if(idRelacionamentoOrientador > 0)
			q.setParameter("idRelacionamentoOrientador", idRelacionamentoOrientador);
		if(idRelacionamentoDiscente > 0)
			q.setParameter("idRelacionamentoDiscente", idRelacionamentoDiscente);
		
		List<Orientacao> orientacoes = new ArrayList<Orientacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int i = 0;
			
			Orientacao o = new Orientacao();
			o.setId(parseLong(obj[i++]));
			o.setInicio(parseDate(obj[i++]));
			o.setFim(parseDate(obj[i++]));
			o.setInPrincipal(parseBoolean(obj[i++]));
			o.setDataExclusao(parseDate(obj[i++]));

			o.setRelacionamentoOrientador(new RelacionamentoPessoa(parseLong(obj[i++])));
			o.setRelacionamentoDiscente(new RelacionamentoPessoa(parseLong(obj[i++])));
			o.setDiscente(new Discente(parseLong(obj[i++])));
			
			orientacoes.add(o);
		}		
		return orientacoes;
	}
	
	public List<Orientacao> findByProgramaDocentePeriodo(Long idPrograma, Long idDocente, Date dataInicial, Date dataFinal, int ano) {
		String sql =" SELECT DISTINCT orientacao.id_orientacao,  " + 
				"                discente.id_discente,  " + 
				"                pessoaDiscente.nm_pessoa AS nm_discente,  " + 
				"                grau.id_grau_academico,  " + 
				"                grau.nm_grau_academico,  " + 
				"                orientacao.dt_inicio_orientacao,  " + 
				"                orientacao.dt_fim_orientacao,  " + 
				"                orientacao.in_principal " +
				" FROM ppg_online.orientacao orientacao  " + 
				" JOIN corporativo.relacionamento_pessoa relDocente ON relDocente.id_relacionamento = orientacao.id_rel_orientador  " + 
				" JOIN ppg_online.docente docente                 ON docente.id_relacionamento = relDocente.id_relacionamento  " + 
				" JOIN ppg_gestao.programa_instituicao_ensino    progiesdocente ON progiesdocente.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino  " + 
				" JOIN ppg_gestao.programa_ppg                   programa ON programa.id_programa = progiesdocente.id_programa  " + 
				" JOIN ppg_online.discente                       discente ON discente.id_discente = orientacao.id_discente  " + 
				" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente  " + 
				" JOIN corporativo.relacionamento_pessoa         relDiscente ON relDiscente.id_relacionamento = dis_ies.id_relacionamento  " + 
				" JOIN corporativo.papel_pessoa                  papelDiscente ON papelDiscente.id_papel_pessoa = relDiscente.id_sub_papel  " + 
				" JOIN corporativo.pessoa                        pessoaDiscente ON pessoaDiscente.id_pessoa = papelDiscente.id_pessoa  " + 
				" JOIN corporativo.grau_academico                grau ON grau.id_grau_academico = discente.id_grau_academico " +
				" WHERE programa.id_programa = :idPrograma " + 
				" AND discente.id_programa = :idPrograma " + 
				" AND docente.id_docente = :idDocente ";
		

		if(dataInicial != null && dataFinal != null){
			sql += "  AND (  " + 
					"        (orientacao.dt_inicio_orientacao <= :dataInicial  " + 
					"            AND (orientacao.dt_fim_orientacao >= :dataInicial OR orientacao.dt_fim_orientacao IS NULL) )   " + 
					"        OR (orientacao.dt_inicio_orientacao >= :dataInicial " + 
					"            AND orientacao.dt_inicio_orientacao <= :dataFinal )    " + 
					"        )";
		}
		
		if(ano > 0)
			sql += "  AND ( (EXTRACT(YEAR FROM orientacao.dt_inicio_orientacao) <= :ano) " + 
					"        AND (orientacao.dt_fim_orientacao IS NULL " + 
					"        OR EXTRACT(YEAR FROM orientacao.dt_fim_orientacao) >= :ano " + 
					"        ) " + 
					"      )";

		sql += " ORDER BY orientacao.dt_inicio_orientacao, orientacao.dt_fim_orientacao" ;

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idDocente", idDocente);
		
		if(ano > 0)
			q.setParameter("ano", ano);

		if(dataInicial != null && dataFinal != null) {
			q.setParameter("dataInicial", dataInicial);
			q.setParameter("dataFinal", dataFinal);
		}

		List<Orientacao> orientacoes = new ArrayList<Orientacao>();
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista) {
			int i =0;

			Orientacao orientacao =  new Orientacao();
			orientacao.setId(parseLong(obj[i++]));
			orientacao.setDiscente(new Discente(parseLong(obj[i++])));
			orientacao.getDiscente().init();
			orientacao.getDiscente().setGrauAcademico(new GrauAcademico());
			orientacao.getDiscente().setPessoaFisica(new PessoaFisica());
			orientacao.getDiscente().getPessoaFisica().setNmPessoa(parseString(obj[i++]));
			orientacao.getDiscente().getGrauAcademico().setId(parseLong(obj[i++]));
			orientacao.getDiscente().getGrauAcademico().setNome(parseString(obj[i++]));

			orientacao.setInicio(parseDate(obj[i++]));
			orientacao.setFim(parseDate(obj[i++]));
			orientacao.setInPrincipal(parseBoolean(obj[i++]));

			orientacoes.add(orientacao);
		}
	
		return orientacoes;
	}
	
	
	
	/**
	 * Retorna as {@link Orientacao} de um docente no programa em um determinado ano
	 * 
	 * @param idPrograma
	 * @param idDocente
	 * @param ano
	 * @return
	 */
	public List<Orientacao> findByProgramaDocenteAno(Long idPrograma, Long idDocente, int ano, Boolean principal) {
		
		String sql =" SELECT DISTINCT orientacaoDocente.id_orientacao, pessoaDiscenteOrientado.nm_pessoa as nm_discente, " +
					" pessoaIesDiscenteOrientado.nm_pessoa as nm_ies_discente, " +
					" grau.id_grau_academico, grau.nm_grau_academico,  orientacaoDocente.dt_inicio_orientacao, " +
					" orientacaoDocente.dt_fim_orientacao,  orientacaoDocente.in_principal, discenteOrientado.id_discente " +
	                
					//Docente
					" FROM ppg_online.docente docente " +
					" JOIN corporativo.relacionamento_pessoa relPessoaDocente on relPessoaDocente.id_relacionamento = docente.id_relacionamento " +
					
					//Programa e Instituição de Ensino do Docente
					" JOIN ppg_gestao.programa_instituicao_ensino progIesDocente on progIesDocente.ID_PROGRAMA_INSTITUICAO_ENSINO = docente.ID_PROGRAMA_INSTITUICAO_ENSINO " +
					" JOIN ppg_gestao.PROGRAMA_PPG programaDocente on programaDocente.id_programa = progIesDocente.id_programa " +
					" JOIN corporativo.instituicao_ensino iesDocente on iesDocente.id_instituicao_ensino = progIesDocente.id_instituicao_ensino " +
					
					" JOIN ppg_online.orientacao orientacaoDocente on orientacaoDocente.id_rel_orientador = relPessoaDocente.id_relacionamento " +
					
					//Relacionamento, PapelPessoa e Discente
					" JOIN ppg_online.discente discenteOrientado on discenteOrientado.id_discente = orientacaoDocente.id_discente " +
					" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discenteOrientado.id_discente "+
					" JOIN corporativo.relacionamento_pessoa relPessoaOrientado on relPessoaOrientado.id_relacionamento = dis_ies.id_relacionamento " +
					" JOIN corporativo.papel_pessoa papelPessoaDiscenteOrientado on papelPessoaDiscenteOrientado.id_papel_pessoa = relPessoaOrientado.id_sub_papel " +
					" JOIN corporativo.pessoa pessoaDiscenteOrientado on pessoaDiscenteOrientado.id_pessoa = papelPessoaDiscenteOrientado.id_pessoa " +
					
					//Instituição de Ensino e Nível do Discente
					" JOIN corporativo.instituicao_ensino iesDiscenteOrientado on iesDiscenteOrientado.id_instituicao_ensino = dis_ies.id_instituicao_ensino " +
					" JOIN corporativo.pessoa pessoaIesDiscenteOrientado on pessoaIesDiscenteOrientado.id_pessoa = iesDiscenteOrientado.id_instituicao_ensino " +
					" JOIN corporativo.grau_academico grau on grau.id_grau_academico = discenteOrientado.id_grau_academico " +
					
					" WHERE programaDocente.id_programa = :idPrograma " +
					" AND discenteOrientado.id_programa = :idPrograma " +
					" AND docente.id_docente = :idDocente ";
					
		if(ano > 0){
			sql += " AND ( " +
					"		(EXTRACT(YEAR FROM orientacaoDocente.dt_inicio_orientacao) <= :ano " +
					"		 AND (orientacaoDocente.dt_fim_orientacao IS NULL  " +
					"			  OR EXTRACT(YEAR FROM orientacaoDocente.dt_fim_orientacao) >= :ano " +
					"			 ) " +
					"		) " +
					"		OR EXTRACT ( YEAR FROM orientacaoDocente.dt_inicio_orientacao ) = :ano " +
					"		OR EXTRACT ( YEAR FROM orientacaoDocente.dt_fim_orientacao ) = :ano " +
					"	  ) " ;
		}
		
		if( principal != null ) {
			sql += " AND ( orientacaoDocente.in_principal = :principal ) " ;
		}
		
		sql += " ORDER BY grau.nm_grau_academico, orientacaoDocente.dt_fim_orientacao desc, orientacaoDocente.dt_inicio_orientacao desc, pessoaDiscenteOrientado.nm_pessoa " ;

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idDocente", idDocente);
		
		if( principal != null ) {
			q.setParameter( "principal", principal );
		}
		
		if(ano > 0)
			q.setParameter("ano", ano);		

		List<Orientacao> orientacoes = new ArrayList<Orientacao>();

		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();		
		for (int i = 0; i < lista.size(); i++) {
			int j =0;
			Object[] obj = (Object[]) lista.get(i);
						
			BigDecimal idOrientacao = ((BigDecimal)obj[j++]);
			String nomeDiscenteOrientado = ((String)obj[j++]);
			String nomeIesDiscenteOrientado = ((String)obj[j++]);
			long idGrauAcademico = parseLong(obj[j++]);
			String nmGrauAcademico = ((String)obj[j++]);
			Date dataInicioOrientacao = ((Date)obj[j++]);
			Date dataFimOrientacao = ((Date)obj[j++]);
			BigDecimal bigDecimalOrientPrincipal =  ((BigDecimal)obj[j++]);
			Boolean orientacaoPrincipal = ( ( bigDecimalOrientPrincipal == null || bigDecimalOrientPrincipal.longValue() == 0  ? false : true ));
			
			Orientacao orientacao =  new Orientacao();
			orientacao.setId(idOrientacao.longValue());
			orientacao.setDiscente(new Discente());
			orientacao.getDiscente().setGrauAcademico(new GrauAcademico());
			orientacao.getDiscente().setPessoa(new PessoaFisica());
//			orientacao.getDiscente().setAssociacaoIesDiscenteAtual(new DiscenteIes());
//			orientacao.getDiscente().getAssociacaoIesDiscenteAtual().inicializarDados();
			orientacao.getDiscente().getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(new InstituicaoEnsino());
//			orientacao.getDiscente().getAssociacaoIesDiscenteAtual().setRelacionamento(new RelacionamentoPessoa());
//			orientacao.getDiscente().getAssociacaoIesDiscenteAtual().getRelacionamento().setSubPapel(new PapelPessoa());
			
			orientacao.setRelacionamentoDiscente(new RelacionamentoPessoa());				
			orientacao.getRelacionamentoDiscente().setSubPapel(new PapelPessoa());
			orientacao.getRelacionamentoDiscente().getSubPapel().setPessoa(new PessoaFisica());
			orientacao.getRelacionamentoDiscente().setSuperPapel(new PapelPessoa());
			orientacao.getRelacionamentoDiscente().getSuperPapel().setPessoa(new PessoaFisica());
			
			orientacao.setInicio(dataInicioOrientacao);
			orientacao.setFim(dataFimOrientacao);
			orientacao.setInPrincipal(orientacaoPrincipal);
			orientacao.getDiscente().getGrauAcademico().setId(idGrauAcademico);
			orientacao.getDiscente().getGrauAcademico().setNome(nmGrauAcademico);
			orientacao.getDiscente().getPessoa().setNmPessoa(nomeDiscenteOrientado);
			orientacao.getDiscente().getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setNmPessoa(nomeIesDiscenteOrientado);	
			orientacao.getDiscente().setId(((BigDecimal)obj[j++]).longValue());

			if( ! orientacoes.contains(orientacao)) {
				orientacoes.add(orientacao);
			}
		}
		
		return orientacoes;
	}

	/**
	 * Retorna a quantidade de orientações que o membro do programa esta associado dada uma data de verificação
	 * @param idDocente
	 * @param idParticipante
	 * @param dataVerificacao
	 * @param idPrograma 
	 * @return
	 */
	public long findQntOrientacaoByCategoriaPrograma(long idDocente, long idParticipante, long idPosDoc, long idPrograma, Date dataVerificacao){
		
		String sql = " SELECT COUNT(DISTINCT orientacao.ID_ORIENTACAO) " +
					 " FROM ppg_online.ORIENTACAO orientacao" +
					 " JOIN ppg_online.discente dis ON dis.ID_DISCENTE = orientacao.ID_DISCENTE " +
					 "	LEFT JOIN ppg_online.DOCENTE docente ON docente.ID_RELACIONAMENTO = orientacao.ID_REL_ORIENTADOR" +
					 "	LEFT JOIN ppg_online.PARTICIPANTE_PPG_IES participante ON participante.ID_RELACIONAMENTO = orientacao.ID_REL_ORIENTADOR" +
                     "  LEFT JOIN PPG_ONLINE.POS_DOC posDoc ON posDoc.ID_RELACIONAMENTO = orientacao.ID_REL_ORIENTADOR " +
					 " WHERE orientacao.DH_EXCLUSAO IS NULL " +
					 " AND dis.id_programa = :idPrograma ";
		
		if (isNotEmpty(idDocente))
			sql += " AND docente.ID_DOCENTE = :idDocente";
		if (isNotEmpty(idParticipante))
			sql += " AND participante.ID_PARTICIPANTE_PPG_IES = :idParticipante ";
		if (isNotEmpty(idPosDoc))
		    sql += " AND posDoc.ID_POS_DOC = :idPosDoc ";
		if (isNotEmpty(dataVerificacao))
			sql += " AND (orientacao.DT_FIM_ORIENTACAO IS NULL OR orientacao.DT_INICIO_ORIENTACAO > :dataVerificacao OR DT_FIM_ORIENTACAO > :dataVerificacao)";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		if (isNotEmpty(idDocente))
			q.setParameter("idDocente", idDocente);
		if (isNotEmpty(idParticipante))
			q.setParameter("idParticipante", idParticipante);
		if (isNotEmpty(idPosDoc))
			q.setParameter("idPosDoc", idPosDoc);
		if (isNotEmpty(dataVerificacao))
			q.setParameter("dataVerificacao", dataVerificacao);
		
		
		return parseLong(q.getSingleResult());
	}
	
	

	public List<Orientacao> findOrientacaoByCategoriaPrograma(long idDocente, long idParticipante, long idPosDoc, long idPrograma, Date dataVerificacao){
		
		String sql = " SELECT DISTINCT orientacao.ID_ORIENTACAO, orientacao.DT_INICIO_ORIENTACAO, orientacao.DT_FIM_ORIENTACAO, pess_discente.nm_pessoa " +
					 " FROM ppg_online.ORIENTACAO orientacao" +
					 " JOIN ppg_online.discente dis ON dis.ID_DISCENTE = orientacao.ID_DISCENTE " +
					 " JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = dis.id_discente " + 
					 " JOIN corporativo.relacionamento_pessoa rel_pessoa ON dis_ies.id_relacionamento = rel_pessoa.id_relacionamento " + 
					 " JOIN corporativo.papel_pessoa sub on sub.id_papel_pessoa = rel_pessoa.id_sub_papel " + 
					 " JOIN corporativo.pessoa pess_discente on pess_discente.id_pessoa = sub.id_pessoa " +
					 "	LEFT JOIN ppg_online.DOCENTE docente ON docente.ID_RELACIONAMENTO = orientacao.ID_REL_ORIENTADOR" +
					 "	LEFT JOIN ppg_online.PARTICIPANTE_PPG_IES participante ON participante.ID_RELACIONAMENTO = orientacao.ID_REL_ORIENTADOR" +
                     "  LEFT JOIN PPG_ONLINE.POS_DOC posDoc ON posDoc.ID_RELACIONAMENTO = orientacao.ID_REL_ORIENTADOR " +
					 " WHERE orientacao.DH_EXCLUSAO IS NULL " +
					 " AND dis.id_programa = :idPrograma ";
		
		if (isNotEmpty(idDocente))
			sql += " AND docente.ID_DOCENTE = :idDocente";
		if (isNotEmpty(idParticipante))
			sql += " AND participante.ID_PARTICIPANTE_PPG_IES = :idParticipante ";
		if (isNotEmpty(idPosDoc))
		    sql += " AND posDoc.ID_POS_DOC = :idPosDoc ";
		if (isNotEmpty(dataVerificacao))
			sql += " AND (orientacao.DT_FIM_ORIENTACAO IS NULL OR orientacao.DT_INICIO_ORIENTACAO > :dataVerificacao OR DT_FIM_ORIENTACAO > :dataVerificacao)";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		if (isNotEmpty(idDocente))
			q.setParameter("idDocente", idDocente);
		if (isNotEmpty(idParticipante))
			q.setParameter("idParticipante", idParticipante);
		if (isNotEmpty(idPosDoc))
			q.setParameter("idPosDoc", idPosDoc);
		if (isNotEmpty(dataVerificacao))
			q.setParameter("dataVerificacao", dataVerificacao);
		
		List<Orientacao> orientacoes = new ArrayList<Orientacao>();

		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();		
		for (int i = 0; i < lista.size(); i++) {
			int j =0;
			
			Object[] obj = (Object[]) lista.get(i);
						
			Long idOrientacao = parseLong(obj[j++]);			
			
			Orientacao orientacao =  new Orientacao();
			orientacao.setId(idOrientacao.longValue());
			orientacao.setInicio(parseDate(obj[j++]));
			orientacao.setFim(parseDate(obj[j++]));
			orientacao.setRelacionamentoDiscente(new RelacionamentoPessoa());
			orientacao.getRelacionamentoDiscente().setSubPapel(new PapelPessoa());
			orientacao.getRelacionamentoDiscente().getSubPapel().setPessoa(new PessoaFisica());
			orientacao.getRelacionamentoDiscente().getSubPapel().getPessoa().setNmPessoa(parseString(obj[j++]));
			
			if( ! orientacoes.contains(orientacao)) {
				orientacoes.add(orientacao);
			}
		}
		
		return orientacoes;
	}
	
	
	public Map<Discente,List<Orientacao>> findByDiscentes(List<Long> idsdiscente){
		String sql = "SELECT orientacao FROM Orientacao orientacao WHERE "+SQLUtil.gerarStringIn("orientacao.discente.id", idsdiscente);
		
		Query q = getEntityManager().createQuery(sql);
		List<Orientacao> orientadores = q.getResultList();
		Map<Discente,List<Orientacao>> resultado = new HashMap<>();
		
		for (Orientacao o : orientadores){
			if (!resultado.containsKey(o.getDiscente()))
				resultado.put(o.getDiscente(), new ArrayList<Orientacao>());
			
			resultado.get(o.getDiscente()).add(o);
		}
		
		return resultado;
	}
}
