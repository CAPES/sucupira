package br.gov.capes.sucupira.gestaoppg.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IClientelaEnvioColetaDao;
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
 * Responsável por realizar as consultas que diz respeito é clientela do envio do coleta
 * 
 * @author Thalisson Muriel
 *
 */
public class ClientelaDetalhePeriodoDao extends GenericDao implements IClientelaEnvioColetaDao{
	
	/**
	 * Responsável por realizar uma consulta geral de programas agrupando-os por 
	 * {@link InstituicaoEnsino}
	 * 
	 * @param idIes
	 * @param idPrograma
	 * @param idSituacao
	 * @param idGrauAcademico
	 * @param idRegiao
	 * @param idEstado
	 * @param natureza
	 * @param anoBase
	 * @param novoPrograma
	 * @param idsAreas
	 * @return
	 */
	public Map<InstituicaoEnsino, List<Programa>> findProgramas(long idIes, String nomeCodigoPrograma, long idSituacao, long idGrauAcademico,
			long idRegiao, long idEstado, Character csStatusJuridico, long idCalendario, Boolean novoPrograma, Collection<Long> idsAreas,
			long idModalidade, Date dtInicioFuncionamento, Date dtFimFuncionamento, boolean findProgramasRemovendoSemDiscentes, List<Long> idsProgramaParaExcluir){
		
		String sql = " SELECT DISTINCT ies.id_instituicao_ensino, pessoaIes.nm_pessoa, ies.sg_instituicao_ensino, " +
				" programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
				" tipoSituacao.id_tp_situacao_curso_programa, tipoSituacao.nm_tipo_situacao, " +
				" areaAvaliacao.id_area_avaliacao, areaAvaliacao.nm_area_avaliacao " +
				
				" FROM ppg_gestao.programa_instituicao_ensino pIes " +
				" JOIN ppg_gestao.programa_ppg programa ON pIes.id_programa = programa.id_programa " +
				" JOIN corporativo.instituicao_ensino ies ON pIes.id_instituicao_ensino = ies.id_instituicao_ensino " +
				" JOIN corporativo.pessoa pessoaIes ON ies.id_instituicao_ensino = pessoaIes.id_pessoa " +
				" JOIN ppg_gestao.programa_situacao situacao ON programa.id_programa_situacao_atual = situacao.id_programa_situacao " +
				" JOIN ppg_gestao.tp_situacao_curso_programa tipoSituacao ON situacao.id_tp_situacao_programa = tipoSituacao.id_tp_situacao_curso_programa " +
				" JOIN curso.curso_ppg cursoPpg	ON programa.id_programa = cursoPpg.id_programa " +
				" JOIN corporativo.area_conhecimento areaConhecimento ON programa.id_area_conhecimento_atual = areaConhecimento.id_area_conhecimento " +
				" JOIN corporativo.area_avaliacao areaAvaliacao ON areaConhecimento.id_area_avaliacao = areaAvaliacao.id_area_avaliacao ";
				
		if(idEstado > 0 || idRegiao > 0){
			sql += " JOIN corporativo.endereco_fisico endereco ON pIes.id_endereco_fisico = endereco.id_endereco_fisico " +
				   " JOIN corporativo.municipio municipio ON endereco.id_municipio = municipio.id_municipio " + 
				   " JOIN corporativo.uf estado ON ( " +
				   "	estado.id_uf = municipio.id_uf " +
				   (idRegiao > 0 ? " AND estado.id_regiao = :idRegiao " : "") +
				   (idEstado > 0 ? " AND estado.id_uf = :idEstado " : "") +
				   " ) ";
		}
				
		sql +=	" WHERE pIes.in_ies_principal = :principal " +
				" AND situacao.id_tp_situacao_programa NOT IN (:desativado) ";
		
		if(idModalidade > 0) {
			sql += " AND programa.id_programa_modalidade = :idModalidade ";
		}		
		if(idIes > 0){
			sql += " AND pIes.id_instituicao_ensino = :idIes ";
		}
		if(isNotEmpty(nomeCodigoPrograma)){
			sql += " AND ( " + 
						SQLUtil.gerarLikeSemAcentos("programa.nm_programa", ":nomeCodigoPrograma") +
						" OR " + SQLUtil.gerarLikeSemAcentos("programa.cd_programa_ppg", ":nomeCodigoPrograma") +
					" ) ";
		}
		if(idSituacao > 0){
			sql += " AND situacao.id_tp_situacao_programa = :idSituacao ";
		}
		if(idGrauAcademico > 0){
			sql += " AND cursoPpg.id_grau_academico = :idGrauAcademico ";
		}
		if(isNotEmpty(csStatusJuridico)){
			sql += " AND ies.cs_status_juridico = :csStatusJuridico ";
		}
		if(idCalendario > 0){
			sql += 	" AND pIes.id_programa NOT IN ( " +
					"	SELECT addPrograma_f.id_programa " +
					"	FROM PPG_COLETA.add_foto_programa addPrograma_f " +
					"	WHERE addPrograma_f.id_calendario_evento = :idCalendario " +
					" ) ";
		}
		if(isNotEmpty(idsAreas)){
			sql += " AND " + SQLUtil.gerarStringIn("areaConhecimento.id_area_avaliacao", idsAreas);
		}
		if(isNotEmpty(idsProgramaParaExcluir)){
			sql += " AND NOT " + SQLUtil.gerarStringIn("programa.id_programa", idsProgramaParaExcluir);
		}
		
		if(dtInicioFuncionamento!= null) {
			sql += 	" AND ( " +
					"	TRUNC (:inicio) <= TRUNC ( " +
					"		(SELECT MIN(curso_dt.DT_FUNCIONAMENTO_PREVISTA) " +
					"		FROM curso.curso_ppg curso_dt " +
					"		WHERE curso_dt.id_programa = programa.id_programa) " +
					" 	) " +
					" )   ";
		}
		if(dtFimFuncionamento != null) {
			sql += 	" AND ( " +
					"	TRUNC (:fim) >= TRUNC ( " +
					"		(SELECT MIN(curso_dt.DT_FUNCIONAMENTO_PREVISTA) " +
					"		FROM curso.curso_ppg curso_dt " +
					"		WHERE curso_dt.id_programa = programa.id_programa) " +
					" 	) " +
					" )   ";
		}
		
		sql += " ORDER BY pessoaIes.nm_pessoa, programa.nm_programa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("desativado", TipoSituacao.DESATIVADO);
		
		if(dtInicioFuncionamento!= null) {
			q.setParameter("inicio", dtInicioFuncionamento, TemporalType.DATE);
		}
		if(dtFimFuncionamento != null) {
			q.setParameter("fim", dtFimFuncionamento, TemporalType.DATE);
		}		
		if(idModalidade > 0){
			q.setParameter("idModalidade", idModalidade);
		}
		if(idIes > 0){
			q.setParameter("idIes", idIes);
		}
		if(isNotEmpty(nomeCodigoPrograma)){
			q.setParameter("nomeCodigoPrograma", "%"+nomeCodigoPrograma+"%");
		}
		if(idSituacao > 0){
			q.setParameter("idSituacao", idSituacao);
		}
		if(idGrauAcademico > 0){
			q.setParameter("idGrauAcademico", idGrauAcademico);
		}
		if(idRegiao > 0){
			q.setParameter("idRegiao", idRegiao);
		}
		if(idEstado > 0){
			q.setParameter("idEstado", idEstado);
		}
		if(isNotEmpty(csStatusJuridico)){
			q.setParameter("csStatusJuridico", csStatusJuridico);
		}
		if(idCalendario > 0){
			q.setParameter("idCalendario", idCalendario);
		}
		
		Comparator<InstituicaoEnsino> comparatorIes = new Comparator<InstituicaoEnsino>() {
			public int compare(InstituicaoEnsino o1, InstituicaoEnsino o2) {
				return o1.getNomeSigla().compareTo(o2.getNomeSigla());
			}
		};
		
		Map<InstituicaoEnsino, List<Programa>> mapaProgramaIes = new TreeMap<InstituicaoEnsino, List<Programa>>(comparatorIes);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			
			int i = 0;
			
			InstituicaoEnsino ies = new InstituicaoEnsino(parseLong(obj[i++]));
			ies.setNmPessoa(parseString(obj[i++]));
			ies.setSgInstituicaoEnsino(parseString(obj[i++]));
			ies.setSelecionado(true);
			
			Programa programa = new Programa(parseLong(obj[i++]));
			programa.setNome(parseString(obj[i++]));
			programa.setCodigo(parseString(obj[i++]));
			programa.setSelecionado(true);
			
			programa.setSituacaoPrograma(new SituacaoPrograma());
			programa.getSituacaoPrograma().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			programa.getSituacaoPrograma().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			
			programa.setAreaConhecimento(new AreaConhecimento());
			programa.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
			programa.getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
			
			
			if(!mapaProgramaIes.containsKey(ies)){
				mapaProgramaIes.put(ies, new ArrayList<Programa>());
			}
			
			mapaProgramaIes.get(ies).add(programa);
		}
		
		return mapaProgramaIes;
	}
	
	
	public List<ClientelaDetalhePeriodo> findAtivosByEvento(long idEvento){
		return findGeralAtivo(null, null, idEvento, 0, 0, 0, null, null, null, null);
	}
	
	
	/**
	 * Recupera a {@link ClientelaDetalhePeriodo} de acordo com o calendário
	 * @param idCalendario
	 * @return
	 */
	public List<ClientelaDetalhePeriodo> findByCalendario (long idCalendario){
		return findGeralAtivo(idCalendario, 0);
	}
	
	/**
	 * Recupera a {@link ClientelaDetalhePeriodo} de acordo com o calendário e programa
	 * @param idCalendario
	 * @param idPrograma
	 * @return
	 */
	public List<ClientelaDetalhePeriodo> findGeralAtivo(long idCalendario, long idPrograma){
		List<Long> idsPrograma = idPrograma > 0 ? Arrays.asList(idPrograma) : null;
		return findGeralAtivo(null, null, idCalendario, idsPrograma);
	}
	
	/**
	 * Recupera a {@link ClientelaDetalhePeriodo} de acordo com os filtros passados
	 * @param dataInicial
	 * @param dataFinal
	 * @param idCalendario
	 * @param idsProgramas
	 * @return
	 */
	public List<ClientelaDetalhePeriodo> findGeralAtivo(Date dataInicial, Date dataFinal, long idCalendario, Collection<Long> idsProgramas){
		return findGeralAtivo(dataInicial, dataFinal, 0, idCalendario, 0, 0, null, idsProgramas, null, null);
	}
	
	/**
	 * Retorna todas as clientelas baseadas nos filtros passados
	 * @param dataInicial
	 * @param dataFinal
	 * @param idCalendario
	 * @param idsProgramas
	 * @return
	 */
	public List<ClientelaDetalhePeriodo> findGeralAtivo(Date dataInicial, Date dataFinal, long idEvento, long idCalendario, long idIes, long idAreaAvaliacao, 
														String nomeClientela, Collection<Long> idsProgramas, String nomeCodigoPrograma, PaginacaoListagem paginacao){
		
		String select =	" SELECT DISTINCT clientela.id, clientela.denominacao, " +
						" clientela.dataInicio, clientela.dataFim, " +
						" calendario.id, calendario.anoBase, calendario.denominacao ";
				
		String hql = 	" FROM ClientelaDetalhePeriodo clientela " +
						" JOIN clientela.calendario calendario " +
						" LEFT JOIN clientela.clientelaPrograma clientelaPrograma " +
						" LEFT JOIN clientelaPrograma.programa programa " +
						" LEFT JOIN programa.areaConhecimento areaConhecimento " +
						" LEFT JOIN programa.programasInstituicaoEnsino programaIes " +
						
						" WHERE clientela.dataExclusao IS NULL ";
		
		if(idEvento > 0) {
			hql += " AND calendario.evento.id =:idEvento ";
		}
		
		if(dataInicial != null && dataFinal != null){
			hql +=  " AND ( " +
					"	(:dataInicial BETWEEN clientela.dataInicio AND clientela.dataFim) " +
					"	OR (:dataFinal BETWEEN clientela.dataInicio AND clientela.dataFim) " +
					"	OR (clientela.dataInicio BETWEEN :dataInicial AND :dataFinal) " +
					"	OR (clientela.dataFim BETWEEN :dataInicial AND :dataFinal) " +
					" ) ";
		}
		if(idCalendario > 0){
			hql += " AND calendario.id = :idCalendario ";
		}
		if(isNotEmpty(idsProgramas)){
			hql +=  " AND EXISTS ( " +
					"	SELECT 1 " +
					"	FROM ClientelaPrograma clientelaPrograma_w " +
					"	WHERE clientelaPrograma_w.clientela.id = clientela.id " +
					"	AND " + SQLUtil.gerarStringIn("clientelaPrograma_w.programa.id", idsProgramas) +
					" ) ";
		}
		if(isNotEmpty(nomeCodigoPrograma)){
			hql += " AND ( " + 
						SQLUtil.gerarLikeSemAcentos("programa.nome", ":nomeCodigoPrograma") +
					" 	OR " + SQLUtil.gerarLikeSemAcentos("programa.codigo", ":nomeCodigoPrograma") +
					" ) ";
		}
		if(idIes > 0){
			hql += " AND programaIes.instituicaoEnsino.id = :idIes ";
		}
		if(idAreaAvaliacao > 0){
			hql += "AND areaConhecimento.areaAvaliacao.id = :idAreaAvaliacao ";
		}
		if(isNotEmpty(nomeClientela)){
			hql += "AND " + SQLUtil.gerarLikeSemAcentos("clientela.denominacao", ":nomeClientela") + " ";
		}
		
		hql += " ORDER BY calendario.anoBase, clientela.id, calendario.denominacao, clientela.denominacao ";
		
		Query q = getEntityManager().createQuery(select + hql);
		setParametersFindGeralAtivo(dataInicial, dataFinal, idCalendario, idIes, idAreaAvaliacao, nomeClientela, idsProgramas, nomeCodigoPrograma, idEvento, q);
		
		if(paginacao != null){
			
			Query count = getEntityManager().createQuery("SELECT COUNT(DISTINCT clientela.id)  " + hql);
			setParametersFindGeralAtivo(dataInicial, dataFinal, idCalendario, idIes, idAreaAvaliacao, nomeClientela, idsProgramas, nomeCodigoPrograma, idEvento, count);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		List<ClientelaDetalhePeriodo> clientelas = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			ClientelaDetalhePeriodo clientela = new ClientelaDetalhePeriodo();
			clientela.setId(parseLong(obj[i++]));
			clientela.setDenominacao((String)obj[i++]);
			clientela.setDataInicio(parseDate(obj[i++]));
			clientela.setDataFim(parseDate(obj[i++]));
			
			clientela.setCalendario(new CalendarioColetaDados(parseLong(obj[i++])));
			clientela.getCalendario().setAnoBase(parseInteger(obj[i++]));
			clientela.getCalendario().setDenominacao((String)obj[i++]);
			
			clientelas.add(clientela);
		}
		
		return clientelas;
	}

	private void setParametersFindGeralAtivo(Date dataInicial, Date dataFinal, long idCalendario, long idIes,
											long idAreaAvaliacao, String nomeClientela, Collection<Long> idsProgramas, String nomeCodigoPrograma,
											long idEvento, Query q) {
		if(idIes > 0){
			q.setParameter("idIes", idIes);
		}
		if(idAreaAvaliacao > 0){
			q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		}
		if(isNotEmpty(nomeClientela)){
			q.setParameter("nomeClientela", "%"+nomeClientela+"%");
		}
		if(isNotEmpty(nomeCodigoPrograma)){
			q.setParameter("nomeCodigoPrograma", "%"+nomeCodigoPrograma+"%");
		}
		if(idEvento > 0) {
			q.setParameter("idEvento", idEvento);
		}
		if(idCalendario > 0){
			q.setParameter("idCalendario", idCalendario);
		}
		if(dataInicial != null && dataFinal != null){
			q.setParameter("dataInicial", dataInicial, TemporalType.DATE);
			q.setParameter("dataFinal", dataFinal, TemporalType.DATE);
		}
	}
	
	/**
	 * Verifica se já existe alguma clientela vigente para programa e calendário
	 * 
	 * @param idCalendario
	 * @param idPrograma
	 * @return
	 */
	public boolean isExisteClientelaVigente(Collection<Long> idsCalendarios, long idPrograma){
		String hql = "SELECT COUNT(clientela.id) " +
				"FROM ClientelaDetalhePeriodo clientela " +
				"JOIN clientela.clientelaPrograma clientelaPrograma " +
				"WHERE clientela.dataExclusao IS NULL " +
				"AND " +SQLUtil.gerarStringIn("clientela.calendario.id", idsCalendarios)+
				"AND clientelaPrograma.programa.id = :idPrograma " +
				"AND (SYSDATE BETWEEN clientela.dataInicio AND clientela.dataFim)";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		
		long qtdClientela = parseLong(q.getSingleResult());
		
		return qtdClientela > 0;
	}
	
	public boolean isClientelaDeProducaoVigente(long idAddProducao) {
		String sql = 	" SELECT count(1) " + 
						" FROM PPG_COLETA.ADD_PRODUCAO_INTELECTUAL prod " + 
						" JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON prod.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA " + 
						" JOIN PPG_GESTAO.CALENDARIO_EVENTO cal ON foto.ID_CALENDARIO_EVENTO = cal.ID_CALENDARIO_EVENTO " + 
						" JOIN PPG_GESTAO.CLIENTELA_DETALHE_PERIODO clientela ON foto.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO " + 
						" WHERE prod.ID_ADD_PRODUCAO_INTELECTUAL = :idAddProducao " + 
						" AND ((SYSDATE BETWEEN clientela.DH_INICIO AND clientela.DH_FIM)  " + 
						"		OR (SYSDATE BETWEEN clientela.DH_INICIO AND clientela.DH_FIM_HOMOLOGACAO))";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idAddProducao", idAddProducao);
		
		return parseLong(q.getSingleResult()) > 0;
	}
	
	public boolean isClientelaDeDiscenteVigente(long idAddDiscente) {
		String sql = 	" SELECT count(1) " + 
						" FROM PPG_COLETA.ADD_DISCENTE discente " + 
						" JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON discente.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA " + 
						" JOIN PPG_GESTAO.CALENDARIO_EVENTO cal ON foto.ID_CALENDARIO_EVENTO = cal.ID_CALENDARIO_EVENTO " + 
						" JOIN PPG_GESTAO.CLIENTELA_DETALHE_PERIODO clientela ON foto.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO " +
						" WHERE discente.ID_ADD_DISCENTE = :idAddDiscente " + 
						" AND ((SYSDATE BETWEEN clientela.DH_INICIO AND clientela.DH_FIM)  " + 
						"		OR (SYSDATE BETWEEN clientela.DH_INICIO AND clientela.DH_FIM_HOMOLOGACAO))";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idAddDiscente", idAddDiscente);
		
		return parseLong(q.getSingleResult()) > 0;
	}
	
	/**
	 * Responsável por recuperar as {@link InstituicaoEnsino} de acordo com o
	 * período
	 * 
	 * @param idClientelaDetalhePeriodo
	 * @return
	 */
	public List<InstituicaoEnsino> findIesByClientelaDetalhePeriodo(Long idClientelaDetalhePeriodo){
		String sql = 	" SELECT distinct ies.id_instituicao_ensino, pessoaIes.nm_pessoa " +
			    
						" FROM ppg_gestao.clientela_programa clientelaProg " +
						" JOIN ppg_gestao.programa_ppg prog on prog.id_programa = clientelaProg.id_programa " +
						" JOIN ppg_gestao.programa_instituicao_ensino progIes on progIes.ID_PROGRAMA = prog.ID_PROGRAMA " +
						" JOIN corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = progIes.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoaIes on pessoaIes.id_pessoa = ies.id_instituicao_ensino "+
						
						" WHERE clientelaProg.id_clientela_detalhe_periodo = :idClientelaDetalhePeriodo " +
						
						" ORDER BY pessoaIes.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idClientelaDetalhePeriodo", idClientelaDetalhePeriodo);
		
		List<InstituicaoEnsino> listaIes = new ArrayList<InstituicaoEnsino>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			InstituicaoEnsino ies = new InstituicaoEnsino(parseLong(obj[0]));
			ies.setNmPessoa((String) obj[1]);
			listaIes.add(ies);
		}
		
		return listaIes;
	}
	
	/**
	 * Responsável por montar o mapa com as instituições dos programas informados no portal público
	 * 
	 * @param programas
	 * @return
	 */
	public Map<InstituicaoEnsino, List<Programa>> findMapaProgramaIesPUBLICO(List<Programa> programas){
		String sql = "SELECT ies.id_instituicao_ensino, pessoaIes.nm_pessoa, " +
				"ies.sg_instituicao_ensino, programa.id_programa " +
				"FROM ppg_gestao.programa_instituicao_ensino pIes " +
				"JOIN ppg_gestao.programa_ppg programa  " +
				"	ON pIes.id_programa = programa.id_programa " +
				"JOIN corporativo.instituicao_ensino ies " +
				"	ON pIes.id_instituicao_ensino = ies.id_instituicao_ensino " +
				"JOIN corporativo.pessoa pessoaIes " +
				"	ON ies.id_instituicao_ensino = pessoaIes.id_pessoa " +
				"WHERE pIes.in_ies_principal = :principal " +
				"AND " + SQLUtil.gerarStringInPersistDB("programa.id_programa", programas);
		
		sql += "ORDER BY pessoaIes.nm_pessoa, programa.nm_programa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("principal", Boolean.TRUE);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<InstituicaoEnsino, List<Programa>> mapaProgramaIes = new HashMap<InstituicaoEnsino, List<Programa>>();
		
		for(int i = 0; i < lista.size(); i++){
			InstituicaoEnsino ies = new InstituicaoEnsino();
			Programa programa = new Programa();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			ies.setId(((BigDecimal)obj[j++]).longValue());
			ies.setNmPessoa((String)obj[j++]);
			ies.setSgInstituicaoEnsino((String)obj[j++]);
			
			programa.setId(((BigDecimal)obj[j++]).longValue());
			programa = programas.get(programas.indexOf(programa));
			
			if(!mapaProgramaIes.containsKey(ies))
				mapaProgramaIes.put(ies, new ArrayList<Programa>());
		
			if(!mapaProgramaIes.get(ies).contains(programa))
				mapaProgramaIes.get(ies).add(programa);
		}
		
		return mapaProgramaIes;
	}

	/**
	 * Retorna a quantidade de {@link ClientelaPrograma} agrupado pela {@link ClientelaDetalhePeriodo}
	 * @param idsClientelaDetalhePeriodo
	 * @return
	 */
	public HashMap<ClientelaDetalhePeriodo, Long> findQuantidadeClientelaPrograma(Collection<Long> idsClientelaDetalhePeriodo){
		
		String hql = " SELECT clientelaPrograma.clientela.id, COUNT(clientelaPrograma.id) " +
					 " FROM ClientelaPrograma clientelaPrograma " +
					 " WHERE " + SQLUtil.gerarStringIn("clientelaPrograma.clientela.id", idsClientelaDetalhePeriodo) +
					 " GROUP BY clientelaPrograma.clientela.id ";
		
		Query q = getEntityManager().createQuery(hql);
		
		HashMap<ClientelaDetalhePeriodo, Long> mapa = new HashMap<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			ClientelaDetalhePeriodo clientela = new ClientelaDetalhePeriodo();
			clientela.setId(parseLong(obj[0]));
			mapa.put(clientela, parseLong(obj[1]));
		}
		
		return mapa;
	}
	
	public List<ClientelaDetalhePeriodo> findClientelasByCalendario(List<Long> idsCalendario){
		String sql = 	" SELECT clientela.id_clientela_detalhe_periodo, " + 
						" clientela.nm_clientela " + 
						" FROM ppg_gestao.clientela_detalhe_periodo clientela" + 
						" INNER JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.id_calendario_evento = clientela.id_calendario_evento" + 
						" WHERE " + SQLUtil.gerarStringIn("clientela.id_calendario_evento ", idsCalendario);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> list = q.getResultList();
		List<ClientelaDetalhePeriodo> clientelas = new ArrayList<>();

		for (Object[] obj : list) {
			ClientelaDetalhePeriodo c = new ClientelaDetalhePeriodo();
			c.setId(parseLong(obj[0]));
			c.setDenominacao(parseString(obj[1]));
			
			clientelas.add(c);
		}
		
		return clientelas;
	}

	/**
	 * Responsável por realizar uma consulta geral de programas agrupando-os por 
	 * {@link InstituicaoEnsino}
	 * 
	 * @param idIes
	 * @param idPrograma
	 * @param idSituacao
	 * @param idGrauAcademico
	 * @param idRegiao
	 * @param idEstado
	 * @param natureza
	 * @param anoBase
	 * @param novoPrograma
	 * @param idsAreas
	 * @return
	 */
	public Map<InstituicaoEnsino, List<Programa>> findProgramasRemovendoSemDiscentes(long idIes, String nomeCodigoPrograma, long idSituacao, long idGrauAcademico,
			long idRegiao, long idEstado, Character csStatusJuridico, long idCalendario, Boolean novoPrograma, Collection<Long> idsAreas,
			long idModalidade, Date dtInicioFuncionamento, Date dtFimFuncionamento, boolean checkProgramasSemDiscentes, List<Long> idsProgramaParaExcluir){
		
		String sql = " SELECT DISTINCT ies.id_instituicao_ensino, pessoaIes.nm_pessoa, ies.sg_instituicao_ensino, " +
				" programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
				" tipoSituacao.id_tp_situacao_curso_programa, tipoSituacao.nm_tipo_situacao, " +
				" areaAvaliacao.id_area_avaliacao, areaAvaliacao.nm_area_avaliacao " +
				
				" FROM ppg_gestao.programa_instituicao_ensino pIes " +
				" JOIN ppg_gestao.programa_ppg programa ON pIes.id_programa = programa.id_programa " +
				" JOIN corporativo.instituicao_ensino ies ON pIes.id_instituicao_ensino = ies.id_instituicao_ensino " +
				" JOIN corporativo.pessoa pessoaIes ON ies.id_instituicao_ensino = pessoaIes.id_pessoa " +
				" JOIN ppg_gestao.programa_situacao situacao ON programa.id_programa_situacao_atual = situacao.id_programa_situacao " +
				" JOIN ppg_gestao.tp_situacao_curso_programa tipoSituacao ON situacao.id_tp_situacao_programa = tipoSituacao.id_tp_situacao_curso_programa " +
				" JOIN curso.curso_ppg cursoPpg	ON programa.id_programa = cursoPpg.id_programa " +
				" JOIN corporativo.area_conhecimento areaConhecimento ON programa.id_area_conhecimento_atual = areaConhecimento.id_area_conhecimento " +
				" JOIN corporativo.area_avaliacao areaAvaliacao ON areaConhecimento.id_area_avaliacao = areaAvaliacao.id_area_avaliacao ";
				
		
		if(idEstado > 0 || idRegiao > 0){
			sql += " JOIN corporativo.endereco_fisico endereco ON pIes.id_endereco_fisico = endereco.id_endereco_fisico " +
				   " JOIN corporativo.municipio municipio ON endereco.id_municipio = municipio.id_municipio " + 
				   " JOIN corporativo.uf estado ON ( " +
				   "	estado.id_uf = municipio.id_uf " +
				   (idRegiao > 0 ? " AND estado.id_regiao = :idRegiao " : "") +
				   (idEstado > 0 ? " AND estado.id_uf = :idEstado " : "") +
				   " ) ";
		}
				
		sql +=	" WHERE pIes.in_ies_principal = :principal " +
				" AND situacao.id_tp_situacao_programa NOT IN (:desativado) ";
		
		if(idModalidade > 0) {
			sql += " AND programa.id_programa_modalidade = :idModalidade ";
		}		
		if(idIes > 0){
			sql += " AND pIes.id_instituicao_ensino = :idIes ";
		}
		if(isNotEmpty(nomeCodigoPrograma)){
			sql += " AND ( " + 
						SQLUtil.gerarLikeSemAcentos("programa.nm_programa", ":nomeCodigoPrograma") +
						" OR " + SQLUtil.gerarLikeSemAcentos("programa.cd_programa_ppg", ":nomeCodigoPrograma") +
					" ) ";
		}
		
		if(checkProgramasSemDiscentes) {
			sql += 	" AND EXISTS ( SELECT 1 "
					+ " FROM ppg_online.discente discente "
					+ " JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente_situacao_curso = discente.id_discente_sit_curso_atual "
					+ " WHERE 1=1 "
					+ " AND discente.id_programa = programa.id_programa "
					+ " AND dsc_ano.id_tp_discente_situacao = 1 "
					+ " ) ";
			}
		if(idSituacao > 0){
			sql += " AND situacao.id_tp_situacao_programa = :idSituacao ";
		}
		if(idGrauAcademico > 0){
			sql += " AND cursoPpg.id_grau_academico = :idGrauAcademico ";
		}
		if(isNotEmpty(csStatusJuridico)){
			sql += " AND ies.cs_status_juridico = :csStatusJuridico ";
		}
		if(idCalendario > 0){
			sql += 	" AND pIes.id_programa NOT IN ( " +
					"	SELECT addPrograma_f.id_programa " +
					"	FROM PPG_COLETA.add_foto_programa addPrograma_f " +
					"	WHERE addPrograma_f.id_calendario_evento = :idCalendario " +
					" ) ";
		}
		if(isNotEmpty(idsAreas)){
			sql += " AND " + SQLUtil.gerarStringIn("areaConhecimento.id_area_avaliacao", idsAreas);
		}
		if(isNotEmpty(idsProgramaParaExcluir)){
			sql += " AND NOT " + SQLUtil.gerarStringIn("programa.id_programa", idsProgramaParaExcluir);
		}
		
		if(dtInicioFuncionamento!= null) {
			sql += 	" AND ( " +
					"	TRUNC (:inicio) <= TRUNC ( " +
					"		(SELECT MIN(curso_dt.DT_FUNCIONAMENTO_PREVISTA) " +
					"		FROM curso.curso_ppg curso_dt " +
					"		WHERE curso_dt.id_programa = programa.id_programa) " +
					" 	) " +
					" )   ";
		}
		if(dtFimFuncionamento != null) {
			sql += 	" AND ( " +
					"	TRUNC (:fim) >= TRUNC ( " +
					"		(SELECT MIN(curso_dt.DT_FUNCIONAMENTO_PREVISTA) " +
					"		FROM curso.curso_ppg curso_dt " +
					"		WHERE curso_dt.id_programa = programa.id_programa) " +
					" 	) " +
					" )   ";
		}
		
		
		sql += " ORDER BY pessoaIes.nm_pessoa, programa.nm_programa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("desativado", TipoSituacao.DESATIVADO);
		
		if(dtInicioFuncionamento!= null) {
			q.setParameter("inicio", dtInicioFuncionamento, TemporalType.DATE);
		}
		if(dtFimFuncionamento != null) {
			q.setParameter("fim", dtFimFuncionamento, TemporalType.DATE);
		}		
		if(idModalidade > 0){
			q.setParameter("idModalidade", idModalidade);
		}
		if(idIes > 0){
			q.setParameter("idIes", idIes);
		}
		if(isNotEmpty(nomeCodigoPrograma)){
			q.setParameter("nomeCodigoPrograma", "%"+nomeCodigoPrograma+"%");
		}
		if(idSituacao > 0){
			q.setParameter("idSituacao", idSituacao);
		}
		if(idGrauAcademico > 0){
			q.setParameter("idGrauAcademico", idGrauAcademico);
		}
		if(idRegiao > 0){
			q.setParameter("idRegiao", idRegiao);
		}
		if(idEstado > 0){
			q.setParameter("idEstado", idEstado);
		}
		if(isNotEmpty(csStatusJuridico)){
			q.setParameter("csStatusJuridico", csStatusJuridico);
		}
		if(idCalendario > 0){
			q.setParameter("idCalendario", idCalendario);
		}
		
		Comparator<InstituicaoEnsino> comparatorIes = new Comparator<InstituicaoEnsino>() {
			public int compare(InstituicaoEnsino o1, InstituicaoEnsino o2) {
				return o1.getNomeSigla().compareTo(o2.getNomeSigla());
			}
		};
		
		Map<InstituicaoEnsino, List<Programa>> mapaProgramaIes = new TreeMap<InstituicaoEnsino, List<Programa>>(comparatorIes);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			
			int i = 0;
			
			InstituicaoEnsino ies = new InstituicaoEnsino(parseLong(obj[i++]));
			ies.setNmPessoa(parseString(obj[i++]));
			ies.setSgInstituicaoEnsino(parseString(obj[i++]));
			ies.setSelecionado(false);
			
			Programa programa = new Programa(parseLong(obj[i++]));
			programa.setNome(parseString(obj[i++]));
			programa.setCodigo(parseString(obj[i++]));
			programa.setSelecionado(false);
			
			programa.setSituacaoPrograma(new SituacaoPrograma());
			programa.getSituacaoPrograma().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			programa.getSituacaoPrograma().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			
			programa.setAreaConhecimento(new AreaConhecimento());
			programa.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
			programa.getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
			
			
			if(!mapaProgramaIes.containsKey(ies)){
				mapaProgramaIes.put(ies, new ArrayList<Programa>());
			}
			
			mapaProgramaIes.get(ies).add(programa);
		}
		
		return mapaProgramaIes;
	}
	
}
