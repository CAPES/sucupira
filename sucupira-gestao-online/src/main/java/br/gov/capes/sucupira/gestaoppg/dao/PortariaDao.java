package br.gov.capes.sucupira.gestaoppg.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.sucupira.gestaoppg.dominio.AssuntoNormativo;
import br.gov.capes.sucupira.gestaoppg.dominio.Portaria;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoAssuntoNormativo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.dto.PortariaPerdaEficaciaDTO;

/**
 * Responsável por consultas relacionadas a {@link Portaria}
 * 
 * @author Bernardo Souza
 *
 */
public class PortariaDao extends GenericDao{
	
	/**
	 * Consulta geral que retorna as {@link Portaria}
	 * @param idAssuntoNormativo
	 * @param idPrograma
	 * @return
	 */
	public List<Portaria> findGeral(long idAssuntoNormativo, long idPrograma){
		return findGeral(null, 0, null, idPrograma, null, idAssuntoNormativo, 0, null, null, 0, null);
	}
	
	/**
	 * Consulta geral que retorna as {@link Portaria}
	 * @param nrPortaria
	 * @param idAssuntoNormativo
	 * @param idTipoAssuntoNormativo
	 * @param anoPublicacao
	 * @return
	 */
	public List<Portaria> findGeral(long idAssuntoNormativo, String nrPortaria, int anoPublicacao){
		return findGeral(nrPortaria, 0, null, 0, null, idAssuntoNormativo, 0, null, null, anoPublicacao, null);
	}
	
	/**
	 * Consulta geral que retorna as {@link Portaria}
	 * @param nrPortaria
	 * @param idIes
	 * @param nomePrograma
	 * @param idPrograma
	 * @param nomeCurso
	 * @param idAssuntoNormativo
	 * @param idTipoAssuntoNormativo
	 * @param dtInicio
	 * @param dtFim
	 * @param anoPublicacao
	 * @param paginacao
	 * @return
	 */
	public List<Portaria> findGeral(String nrPortaria, long idIes, String nomePrograma, long idPrograma, String nomeCurso, long idAssuntoNormativo, long idTipoAssuntoNormativo, Date dtInicio, Date dtFim, int anoPublicacao, PaginacaoListagem paginacao){

		String select = " SELECT DISTINCT portaria.id, portaria.nrPortaria, " +
						" portaria.descricao, portaria.dataPubicacao, portaria.dataPortaria, " +
						" assuntoNormativo.nome, tipoAssuntoNormativo.nome ";
		
		String hql = 	" FROM Portaria portaria " +
						" JOIN portaria.assuntoNormativo assuntoNormativo " +
						" JOIN portaria.tipoAssuntoNormativo tipoAssuntoNormativo " +
						" LEFT JOIN portaria.detalhes detalhe " +
						" LEFT JOIN detalhe.curso curso " +
						" LEFT JOIN curso.programa programa " +
						" LEFT JOIN programa.programasInstituicaoEnsino pies " +
						" LEFT JOIN pies.instituicaoEnsino ies " +
						" WHERE 1=1 ";
		
		if(isNotEmpty(nrPortaria)){
			hql += " AND portaria.nrPortaria LIKE :nrPortaria ";
		}
		if(idIes > 0){
			hql += " AND ies.id = :idIes ";
		}
		if(isNotEmpty(nomePrograma)){
			hql += 	" AND ( " + SQLUtil.gerarLikeSemAcentos("programa.nome", ":nomePrograma") +
					"		OR " + SQLUtil.gerarLikeSemAcentos("programa.codigo", ":nomePrograma") +
					" ) ";
		}
		if(idPrograma > 0){
			hql += " AND programa.id = :idPrograma ";
		}
		if(isNotEmpty(nomeCurso)){
			hql += " AND " + SQLUtil.gerarLikeSemAcentos("curso.nome", ":nomeCurso");
		}
		if(idAssuntoNormativo > 0){
			hql += " AND assuntoNormativo.id = :idAssuntoNormativo ";
		}
		if(idTipoAssuntoNormativo > 0){
			hql += " AND tipoAssuntoNormativo.id = :idTipoAssuntoNormativo ";
		}
		if(dtInicio != null){
			hql += " AND portaria.dataPubicacao >= :dtInicio ";
		}
		if(dtFim != null){
			hql += " AND portaria.dataPubicacao <= :dtFim ";
		}
		if(anoPublicacao > 0){
			hql += " AND EXTRACT(YEAR FROM portaria.dataPubicacao) = :anoPublicacao ";
		}
		
		hql += " ORDER BY assuntoNormativo.nome, TO_NUMBER(TRIM(portaria.nrPortaria)) ";
		
		Query q = getEntityManager().createQuery(select + hql);

		setParametrosFindGeral(nrPortaria, idIes, nomePrograma, idPrograma, nomeCurso, idAssuntoNormativo, idTipoAssuntoNormativo, dtInicio, dtFim, anoPublicacao, q);
		
		if(paginacao != null){
			
			Query count = getEntityManager().createQuery(" SELECT COUNT(DISTINCT portaria.id) " + hql);
			
			setParametrosFindGeral(nrPortaria, idIes, nomePrograma, idPrograma, nomeCurso, idAssuntoNormativo, idTipoAssuntoNormativo, dtInicio, dtFim, anoPublicacao, count);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<Portaria> portarias = new ArrayList<Portaria>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			Portaria p = new Portaria();
			p.setAssuntoNormativo(new AssuntoNormativo());
			p.setTipoAssuntoNormativo(new TipoAssuntoNormativo());
			
			p.setId((Long)obj[i++]);
			p.setNrPortaria((String)obj[i++]);
			p.setDescricao((String)obj[i++]);
			p.setDataPubicacao((Date)obj[i++]);
			p.setDataPortaria((Date)obj[i++]);
			
			p.getAssuntoNormativo().setNome((String)obj[i++]);
			p.getTipoAssuntoNormativo().setNome((String)obj[i++]);
			
			portarias.add(p);
		}
		
		return portarias;
	}

	/**
	 * Seta os pametros da consulta FindGeral
	 * @param nrPortaria
	 * @param idIes
	 * @param nomePrograma
	 * @param idPrograma
	 * @param nomeCurso
	 * @param idAssuntoNormativo
	 * @param idTipoAssuntoNormativo
	 * @param dtInicio
	 * @param dtFim
	 * @param anoPublicacao
	 * @param q
	 */
	private void setParametrosFindGeral(String nrPortaria, long idIes, String nomePrograma, long idPrograma,
			String nomeCurso, long idAssuntoNormativo, long idTipoAssuntoNormativo, Date dtInicio, Date dtFim,
			int anoPublicacao, Query q) {
		if(isNotEmpty(nrPortaria)){
			q.setParameter("nrPortaria", "%"+nrPortaria+"%");
		}
		if(idIes > 0){
			q.setParameter("idIes", idIes);
		}
		if(isNotEmpty(nomePrograma)){
			q.setParameter("nomePrograma", "%"+nomePrograma.toUpperCase()+"%");
		}
		if(idPrograma > 0){
			q.setParameter("idPrograma", idPrograma);
		}
		if(isNotEmpty(nomeCurso)){
			q.setParameter("nomeCurso", "%"+nomeCurso.toUpperCase()+"%");
		}
		if(idAssuntoNormativo > 0){
			q.setParameter("idAssuntoNormativo", idAssuntoNormativo);
		}
		if(idTipoAssuntoNormativo > 0){
			q.setParameter("idTipoAssuntoNormativo", idTipoAssuntoNormativo);
		}
		if(dtInicio != null){
			q.setParameter("dtInicio", dtInicio);
		}
		if(dtFim != null){
			q.setParameter("dtFim", dtFim);
		}
		if(anoPublicacao > 0){
			q.setParameter("anoPublicacao", anoPublicacao);
		}
	}

	/**
	 * Retorna a útilma portaria associada ao curso
	 * @param idCurso
	 * @return
	 */
	public List<Portaria> findByCurso(long idCurso){
		HashMap<Long, ArrayList<Portaria>> portarias = findByCurso(Arrays.asList(idCurso));
		return portarias.get(idCurso);
	}
	
	/**
	 * Retorna a ultma portaria associada a cada curso
	 * @param idsCurso
	 * @return
	 */
	public HashMap<Long, ArrayList<Portaria>> findByCurso(List<Long> idsCurso){
		String sql = 	" SELECT DISTINCT detalhe.ID_CURSO, portaria.ID_PORTARIA, portaria.NR_PORTARIA, " +
					 	" assunto.nm_assunto_normativo, tp_assunto.nm_tp_assunto_normativo, " +
						" portaria.DS_DESCRICAO, portaria.DT_PUBLICACAO, portaria.DS_URL_PORTARIA " +
						
						" FROM PPG_GESTAO.DETALHE_PORTARIA detalhe " +
						" JOIN PPG_GESTAO.PORTARIA portaria ON portaria.ID_PORTARIA = detalhe.ID_PORTARIA " +
						" JOIN ppg_gestao.assunto_normativo assunto ON assunto.id_assunto_normativo = portaria.id_assunto_normativo " +
						" JOIN ppg_gestao.tp_assunto_normativo tp_assunto ON tp_assunto.id_tp_assunto_normativo = portaria.id_tp_assunto_normativo " +
						
						" WHERE " + SQLUtil.gerarStringIn("detalhe.ID_CURSO", idsCurso) +
						" ORDER BY portaria.DT_PUBLICACAO DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		
		HashMap<Long, ArrayList<Portaria>> map = new HashMap<Long, ArrayList<Portaria>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultado = q.getResultList();
		for(Object[] obj : resultado){
			int i = 0;

			long idCurso = ((BigDecimal)obj[i++]).longValue();
			
			if(!map.containsKey(idCurso))
				map.put(idCurso, new ArrayList<Portaria>());
			
			Portaria portaria = new Portaria();	
			portaria.setAssuntoNormativo(new AssuntoNormativo());
			portaria.setTipoAssuntoNormativo(new TipoAssuntoNormativo());
			
			portaria.setId(((BigDecimal)obj[i++]).longValue());
			portaria.setNrPortaria((String)obj[i++]);
			portaria.getAssuntoNormativo().setNome((String)obj[i++]);
			portaria.getTipoAssuntoNormativo().setNome((String)obj[i++]);
			portaria.setDescricao((String)obj[i++]);
			portaria.setDataPubicacao((Date)obj[i++]);
			portaria.setUrlPortaria((String)obj[i++]);
			
			map.get(idCurso).add(portaria);
		}
		
		return map;
	}
	
	/**
	 * Retorna a quantidade de {@link Portaria} associadas a um {@link AssuntoNormativo} ou {@link TipoAssuntoNormativo}
	 * @param idAssuntoNormativo
	 * @param idTipoAssuntoNormativo
	 * @return
	 */
	public long getQtdPortarias(long idAssuntoNormativo, long idTipoAssuntoNormativo){
		String hql = " SELECT COUNT(p.id) " +
					 " FROM Portaria p " +
					 " WHERE 1=1 ";

		if(idAssuntoNormativo > 0){
			hql += " AND p.assuntoNormativo.id = :idAssuntoNormativo ";
		}
		if(idTipoAssuntoNormativo > 0){
			hql += " AND p.tipoAssuntoNormativo.id = :idTipoAssuntoNormativo ";
		}
		
		Query q = getEntityManager().createQuery(hql);
		
		if(idAssuntoNormativo > 0){
			q.setParameter("idAssuntoNormativo", idAssuntoNormativo);
		}
		if(idTipoAssuntoNormativo > 0){
			q.setParameter("idTipoAssuntoNormativo", idTipoAssuntoNormativo);
		}
	
		return parseLong(q.getSingleResult());
	}
	
	/**
	 * Consulta geral que retorna as {@link Portaria}
	 * @param nrPortaria
	 * @param idIes
	 * @param nomePrograma
	 * @param nmPrograma
	 * @param nomeCurso
	 * @param idAssuntoNormativo
	 * @param idTipoAssuntoNormativo
	 * @param dtInicio
	 * @param dtFim
	 * @param anoPublicacao
	 * @param paginacao
	 * @return
	 */
	public List<Portaria> findGeralPortariaProgramaPerdaEficacia(long idIes, String nmPrograma, long idAreaAvaliacao,long idModalidade,boolean acimaDozeMesesPortaria,boolean filtroPPgEmProjeto, 
			Date dataInicioPublicacaPortaria,Date dataFimPublicacaPortaria, PaginacaoListagem paginacao){

		String sqlPortaria =" SELECT DISTINCT "
						    +" programa5_.ID_PROGRAMA, " 
						    +"programa5_.NM_PROGRAMA, "
						    +"programa5_.CD_PROGRAMA_PPG," 
						    +"pm.NM_PROGRAMA_MODALIDADE, "
						    +"aa.NM_AREA_AVALIACAO,"
						    +"portaria.ID_PORTARIA, "
						    +"portaria.NR_PORTARIA, "
						    +"portaria.DT_PUBLICACAO," 
						    +"assunto.nm_assunto_normativo," 
						    +"tipo_assunto.nm_tp_assunto_normativo," 
						    +"instituicao_ies.sg_instituicao_ensino," 
						    +"instituicao_ies2_.NM_PESSOA, "
						    +"ps.ID_TP_SITUACAO_PROGRAMA, "
							+"programa5_.DT_PRORROGACAO_PERDA_EFICACIA ";
		
		String clausulaFrom = " FROM ppg_gestao.PROGRAMA_PPG programa5_ "
						    +" LEFT JOIN ppg_gestao.programa_instituicao_ensino programasi6_ ON programa5_.ID_PROGRAMA = programasi6_.ID_PROGRAMA "  
						    +" LEFT JOIN corporativo.instituicao_ensino instituicao_ies ON programasi6_.id_instituicao_ensino = instituicao_ies.id_instituicao_ensino "  
						    +" LEFT JOIN corporativo.pessoa_juridica instituicao_ensino ON instituicao_ies.id_instituicao_ensino = instituicao_ensino.id_pessoa_juridica "  
						    +" LEFT JOIN corporativo.pessoa instituicao_ies2_ ON instituicao_ies.id_instituicao_ensino = instituicao_ies2_.id_pessoa  " 
						    +" LEFT JOIN ppg_gestao.PROGRAMA_SITUACAO ps ON ps.ID_PROGRAMA_SITUACAO = programa5_.ID_PROGRAMA_SITUACAO_ATUAL  "
						    
						    +" LEFT JOIN ppg_gestao.PROGRAMA_MODALIDADE pm ON pm.ID_PROGRAMA_MODALIDADE = programa5_.ID_PROGRAMA_MODALIDADE "  
						    +" LEFT JOIN CORPORATIVO.AREA_CONHECIMENTO ac ON ac.ID_AREA_CONHECIMENTO = programa5_.ID_AREA_CONHECIMENTO_ATUAL  " 
						    +" LEFT JOIN CORPORATIVO.AREA_AVALIACAO aa ON aa.ID_AREA_AVALIACAO = ac.ID_AREA_AVALIACAO "
						 	
						    +" LEFT JOIN curso.curso_ppg curso_ppg ON curso_ppg.ID_PROGRAMA = programa5_.id_programa  "
						    +" LEFT JOIN curso.curso curso ON curso_ppg.id_curso=curso.id_curso  "
						    +" LEFT JOIN ppg_gestao.DETALHE_PORTARIA detalhes3_ ON detalhes3_.ID_CURSO = curso_ppg.id_curso "
						    +" LEFT JOIN ppg_gestao.PORTARIA portaria ON portaria.ID_PORTARIA = detalhes3_.ID_PORTARIA " 
						    
						    +" LEFT JOIN ppg_gestao.assunto_normativo assunto ON portaria.id_assunto_normativo = assunto.id_assunto_normativo " 	
						    +" LEFT JOIN ppg_gestao.tp_assunto_normativo tipo_assunto ON portaria.id_tp_assunto_normativo = tipo_assunto.id_tp_assunto_normativo "  
						    +"  WHERE 1 = 1 ";
		
		if(filtroPPgEmProjeto) {
			clausulaFrom +=" AND ps.ID_TP_SITUACAO_PROGRAMA != " + TipoSituacao.DESATIVADO; 
			
		}else {
			clausulaFrom +=" AND ps.ID_TP_SITUACAO_PROGRAMA != " + TipoSituacao.PERDA_EFICACIA;
		}

		clausulaFrom +=" AND assunto.id_assunto_normativo = 1 " 
		+ " AND curso_ppg.DT_FUNCIONAMENTO_PREVISTA IS NULL";
	 
		clausulaFrom += " AND portaria.DT_PUBLICACAO = ( SELECT MAX(port.DT_PUBLICACAO)"
					+ " FROM CURSO.CURSO_PPG cr"
					+ " JOIN PPG_GESTAO.DETALHE_PORTARIA detPort ON  detPort.ID_CURSO = cr.ID_CURSO "
					+ " JOIN ppg_gestao.PORTARIA port ON port.ID_PORTARIA = detPort.ID_PORTARIA "
					+ " WHERE cr.ID_CURSO = curso_ppg.id_curso ) ";
		
		if(idIes > 0){
			clausulaFrom += " AND instituicao_ies.id_instituicao_ensino = :idIes ";
		}
		
		if(nmPrograma != null && !nmPrograma.isEmpty()) {
			clausulaFrom += " AND (programa5_.CD_PROGRAMA_PPG = :nmPrograma  " +
							" OR " + SQLUtil.gerarLikeSemAcentos("programa5_.NM_PROGRAMA", "('%' || :nmPrograma || '%')") + " )";
		}
		
		if(idAreaAvaliacao > 0) {
			clausulaFrom +=" AND aa.ID_AREA_AVALIACAO = :idAreaAvaliacao";
		}
		
		if(idModalidade > 0) {
			clausulaFrom +=" AND pm.ID_PROGRAMA_MODALIDADE = :idModalidade";
		}
		
		if(acimaDozeMesesPortaria) {
			clausulaFrom +=" AND portaria.DT_PUBLICACAO >= ADD_MONTHS(SYSDATE, -12) "; 
		}else {
			clausulaFrom +=" AND portaria.DT_PUBLICACAO <= ADD_MONTHS(SYSDATE, -12) ";
		}

		if(dataInicioPublicacaPortaria != null) {
			clausulaFrom +=" AND portaria.DT_PUBLICACAO >= TO_DATE('"+CalendarUtil.formatDate(dataInicioPublicacaPortaria)+"00:00:00"+"'"+","+"'"+"DD-MM-YYYY HH24:MI:SS"+"'"+")";
		}

		if (dataFimPublicacaPortaria != null) {
			clausulaFrom +=" AND portaria.DT_PUBLICACAO <= TO_DATE('"+CalendarUtil.formatDate(dataFimPublicacaPortaria)+"00:00:00"+"'"+","+"'"+"DD-MM-YYYY HH24:MI:SS"+"'"+")";
		}
		
		clausulaFrom += " ORDER BY portaria.DT_PUBLICACAO, programa5_.NM_PROGRAMA, TO_NUMBER(TRIM(portaria.NR_PORTARIA)) ";
		
		Query q = getEntityManager().createNativeQuery(sqlPortaria + clausulaFrom);

		if(idIes > 0) 	
			q.setParameter("idIes",  idIes);
		
		if(nmPrograma != null && !nmPrograma.isEmpty()) 	
			q.setParameter("nmPrograma",  nmPrograma);
		
		if(idAreaAvaliacao > 0)
			q.setParameter("idAreaAvaliacao",  idAreaAvaliacao);
		
		if(idModalidade > 0) 
			q.setParameter("idModalidade",  idModalidade);
		
		if(paginacao != null) {
			
			Query count = getEntityManager().createNativeQuery(" SELECT COUNT(DISTINCT programa5_.ID_PROGRAMA) " + clausulaFrom);
			if(idIes > 0) 	
				count.setParameter("idIes",  idIes);
			
			if(nmPrograma != null && !nmPrograma.isEmpty()) 	
				count.setParameter("nmPrograma",  nmPrograma);
			
			if(idAreaAvaliacao > 0)
				count.setParameter("idAreaAvaliacao",  idAreaAvaliacao);
			
			if(idModalidade > 0) 
				count.setParameter("idModalidade",  idModalidade);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<Portaria> portarias = new ArrayList<Portaria>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			Portaria p = new Portaria();
			p.setAssuntoNormativo(new AssuntoNormativo());
			p.setTipoAssuntoNormativo(new TipoAssuntoNormativo());
			
			BigDecimal idProgramaTemp = (BigDecimal)obj[i++];
			
			p.setPrograma(new Programa(idProgramaTemp.longValue()));
			p.getPrograma().setNome(parseString(obj[i++]));
			p.getPrograma().setCodigo(parseString(obj[i++]));
			p.getPrograma().setModalidade(new ProgramaModalidade());
			p.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			p.getPrograma().setAreaConhecimento(new AreaConhecimento());
			p.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			p.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));

			BigDecimal idPortaria = (BigDecimal)obj[i++];
			
			p.setId(idPortaria.longValue());
			p.setNrPortaria((String)obj[i++]);
			
			p.setDataPubicacao((Date)obj[i++]);
			
			p.getAssuntoNormativo().setNome((String)obj[i++]);
			p.getTipoAssuntoNormativo().setNome((String)obj[i++]);
			
			Object ies = obj[i++];
			if(ies != null) {
				p.setSiglaIes((String)ies);
				p.setNomeInstituicaoEnsino((String)obj[i++]);
			}
			
			p.getPrograma().setSituacaoPrograma(new SituacaoPrograma());
			p.getPrograma().getSituacaoPrograma().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			p.getPrograma().setDataProrrogacaoPerdaEficacia(parseDate(obj[i++]));
			
			portarias.add(p);
		}
		
		return portarias;
	}
	
		public List<PortariaPerdaEficaciaDTO> findPortariasPerdaEficacia(Integer periodo, boolean mes){
		String sql = "SELECT DISTINCT  portaria.ID_PORTARIA,\n" +
				"                 portaria.NR_PORTARIA,\n" +
				"                 portaria.DT_PUBLICACAO,\n" +
				"                 assunto.nm_assunto_normativo,\n" +
				"                 tipo_assunto.nm_tp_assunto_normativo,\n" +
				"				  instituicao_ies.ID_INSTITUICAO_ENSINO,\n" +
				"                 instituicao_ies.sg_instituicao_ensino,\n" +
				"                 instituicao_ies2_.NM_PESSOA,\n" +
				"                 programa5_.ID_PROGRAMA,\n" +
				"                 programa5_.NM_PROGRAMA,\n" +
				"                 programa5_.CD_PROGRAMA_PPG,\n" +
				"                 pm.NM_PROGRAMA_MODALIDADE,\n" +
				"                 aa.NM_AREA_AVALIACAO,\n" +
				"                 proposta.NR_SOLICITACAO,\n" +
				"                 proposta.AN_SOLICITACAO,\n" +
				"                 curso.ID_CURSO,\n" +
				"                 curso.ID_NIVEL_ACADEMICO,\n" +
				"                 nivel.NM_NIVEL_ACADEMICO\n" +
				"FROM ppg_gestao.PORTARIA portaria\n" +
				"    INNER JOIN ppg_gestao.assunto_normativo assunto ON portaria.id_assunto_normativo = assunto.id_assunto_normativo\n" +
				"    INNER JOIN ppg_gestao.tp_assunto_normativo tipo_assunto ON portaria.id_tp_assunto_normativo = tipo_assunto.id_tp_assunto_normativo\n" +
				"    LEFT OUTER JOIN ppg_gestao.DETALHE_PORTARIA detalhes3_ ON portaria.ID_PORTARIA = detalhes3_.ID_PORTARIA\n" +
				"    LEFT OUTER JOIN curso.curso_ppg curso_ppg ON detalhes3_.ID_CURSO = curso_ppg.id_curso\n" +
				"    LEFT OUTER JOIN curso.curso curso ON curso_ppg.id_curso=curso.id_curso\n" +
				"    LEFT OUTER JOIN ppg_gestao.PROGRAMA_PPG programa5_ ON curso_ppg.ID_PROGRAMA = programa5_.ID_PROGRAMA\n" +
				"    LEFT OUTER JOIN ppg_gestao.PROGRAMA_SITUACAO ps ON ps.ID_PROGRAMA = programa5_.ID_PROGRAMA\n" +
				"    LEFT OUTER JOIN ppg_gestao.PROGRAMA_MODALIDADE pm ON pm.ID_PROGRAMA_MODALIDADE = programa5_.ID_PROGRAMA_MODALIDADE\n" +
				"    LEFT OUTER JOIN CORPORATIVO.AREA_CONHECIMENTO ac ON ac.ID_AREA_CONHECIMENTO = programa5_.ID_AREA_CONHECIMENTO_ATUAL\n" +
				"    LEFT OUTER JOIN CORPORATIVO.AREA_AVALIACAO aa ON aa.ID_AREA_AVALIACAO = ac.ID_AREA_AVALIACAO\n" +
				"    LEFT OUTER JOIN ppg_gestao.programa_instituicao_ensino programasi6_ ON programa5_.ID_PROGRAMA = programasi6_.ID_PROGRAMA\n" +
				"    LEFT OUTER JOIN corporativo.instituicao_ensino instituicao_ies ON programasi6_.id_instituicao_ensino = instituicao_ies.id_instituicao_ensino\n" +
				"    LEFT OUTER JOIN corporativo.pessoa_juridica instituicao_ensino ON instituicao_ies.id_instituicao_ensino = instituicao_ensino.id_pessoa_juridica\n" +
				"    LEFT OUTER JOIN corporativo.pessoa instituicao_ies2_ ON instituicao_ies.id_instituicao_ensino = instituicao_ies2_.id_pessoa\n" +
				"    INNER JOIN  PPG_PCN.PROP_PROGRAMA proposta ON curso_ppg.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA\n" +
				"    INNER JOIN CORPORATIVO.NIVEL_ACADEMICO nivel on curso.ID_NIVEL_ACADEMICO = nivel.ID_NIVEL_ACADEMICO\n" +
				" WHERE 1 = 1\n" +
				" AND assunto.id_assunto_normativo = 1\n" +
				"AND curso_ppg.DT_FUNCIONAMENTO_PREVISTA IS NULL\n" +
				"AND programa5_.ID_PROGRAMA IS NOT NULL\n" +
				"AND ps.ID_TP_SITUACAO_PROGRAMA != 6\n" +
				"AND portaria.DT_PUBLICACAO = ( SELECT MAX(port.DT_PUBLICACAO)\n" +
				"\t\t\t\t\t\t\t\tFROM CURSO.CURSO_PPG cr\n" +
				"\t\t\t\t\t\t\t\tJOIN PPG_GESTAO.DETALHE_PORTARIA detPort ON  detPort.ID_CURSO = cr.ID_CURSO\n" +
				"\t\t\t\t\t\t\t\tJOIN ppg_gestao.PORTARIA port ON port.ID_PORTARIA = detPort.ID_PORTARIA\n" +
				"\t\t\t\t\t\t\t\tWHERE cr.ID_CURSO = curso_ppg.id_curso )";

				if(mes)
					sql = sql +  "AND (ADD_MONTHS(portaria.DT_PUBLICACAO, :periodo)) = TRUNC(SYSDATE)\n";
				else
					sql = sql +  "AND ((ADD_MONTHS(portaria.DT_PUBLICACAO, 18))) -:periodo = TRUNC(SYSDATE) \n";

				sql = sql + "ORDER BY assunto.nm_assunto_normativo, TO_NUMBER(TRIM(portaria.NR_PORTARIA))";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("periodo", periodo);



		List<PortariaPerdaEficaciaDTO> portariaPerdaEficaciaDTOList = new ArrayList<>();


		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;

			PortariaPerdaEficaciaDTO p = new PortariaPerdaEficaciaDTO();
			p.setIdPortaria(parseLong(obj[i++]));
			p.setNrPortaria(parseString(obj[i++]));
			p.setDtPublicacao(parseDate(obj[i++]));
			p.setNmAssuntoNormativo(parseString(obj[i++]));
			p.setNmTipoAssuntoNormativo(parseString(obj[i++]));
			p.setIdInstituicaoEnsino(parseLong(obj[i++]));
			p.setSgInstituicaoEnsino(parseString(obj[i++]));
			p.setNmPessoa(parseString(obj[i++]));
			p.setIdPrograma(parseLong(obj[i++]));
			p.setNmPrograma(parseString(obj[i++]));
			p.setCdPorgramaPPG(parseString(obj[i++]));
			p.setNmProgramaModalidade(parseString(obj[i++]));
			p.setNmAreaAvaliacao(parseString(obj[i++]));
			p.setNrSolicitacao(parseLong(obj[i++]));
			p.setAnSolicitacao(parseLong(obj[i++]));
			p.setIdCurso(parseLong(obj[i++]));
			p.setIdNivelAcademico(parseLong(obj[i++]));
			p.setNmNivelAcademico(parseString(obj[i++]));


			portariaPerdaEficaciaDTOList.add(p);
		}

		return portariaPerdaEficaciaDTOList;
	}

}