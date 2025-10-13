package br.gov.capes.sucupira.classificacao_producao.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.inject.Inject;
import javax.persistence.Query;
import javax.sql.DataSource;

import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.classificacao_producao.dominio.AgendaAvaliacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.ConsultorAgendaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dto.ConsultorAgendaDestaqueDto;

public class AgendaAvaliacaoDestaqueDao extends GenericDao{

	
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 8224216953063049382L;

	@Inject
	private DataSource ds;
	
	@Inject
	private Connection con;
	
	private QueryRunner q;
	
	
	
		
	
	public List<AgendaAvaliacaoDestaque> findAllAgendasDestaque(Long idEventoIndicacao, Long idAreaAvaliacao, Date inicioAgenda, Date fimAgenda, PaginacaoListagem paginacao){
		
		StringBuilder projecao = new StringBuilder();
		projecao.append("SELECT 	AG.ID_AGENDA_AVALIACAO_DESTAQUE, AG.ID_AREA_AVALIACAO, AG.ID_EVENTO_INDICACAO, AG.DT_INICIO, AG.DT_FIM, ");
		projecao.append("		evento.NM_EVENTO_INDICACAO, Area.NM_AREA_AVALIACAO, ");
		projecao.append("		CASE WHEN " + 
						"  (SELECT COUNT(1) " + 
						"    FROM PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE consultor " + 
						"    INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_PREENCHIDA ficha ON ficha.ID_CONSULTOR_AGENDA_DESTAQUE = consultor.ID_CONSULTOR_AGENDA_DESTAQUE " + 
						"    WHERE consultor.ID_AGENDA_AVALIACAO_DESTAQUE = AG.ID_AGENDA_AVALIACAO_DESTAQUE) > 0 " + 
						"    THEN  " + 
						"      1  " + 
						"    ELSE " + 
						"      0 " + 
						"   END AS POSSUI_FICHAS ");
		
		StringBuilder sql= new StringBuilder();
		sql.append(" FROM PPG_CLASSIFICACAO_PRODUCAO.AGENDA_AVALIACAO_DESTAQUE AG ");
		sql.append("	 JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO evento ON ag.ID_EVENTO_INDICACAO = evento.ID_EVENTO_INDICACAO ");
		sql.append("	 JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = ag.ID_AREA_AVALIACAO ");
		
		if(ValidatorUtil.isNotEmpty(idEventoIndicacao) || ValidatorUtil.isNotEmpty(idAreaAvaliacao) || (ValidatorUtil.isNotEmpty(inicioAgenda) && ValidatorUtil.isNotEmpty(fimAgenda)))
		sql.append(" WHERE ");
		
		if(ValidatorUtil.isNotEmpty(idEventoIndicacao))
			sql.append("AG.ID_EVENTO_INDICACAO = :idEventoIndicacao");

		if(ValidatorUtil.isNotEmpty(idAreaAvaliacao))
			if(ValidatorUtil.isNotEmpty(idEventoIndicacao))
				sql.append(" AND AG.ID_AREA_AVALIACAO =  :idAreaAvaliacao");
			else 
				sql.append(" AG.ID_AREA_AVALIACAO =  :idAreaAvaliacao");

		if(ValidatorUtil.isNotEmpty(inicioAgenda) && ValidatorUtil.isNotEmpty(fimAgenda))
			if(ValidatorUtil.isNotEmpty(idEventoIndicacao) || ValidatorUtil.isNotEmpty(idAreaAvaliacao))
				sql.append(" AND AG.DT_INICIO >= :inicioAgenda  AND AG.DT_FIM <= :fimAgenda ");
			else
				sql.append(" AG.DT_INICIO >= :inicioAgenda  AND AG.DT_FIM <= :fimAgenda ");

		
		Query q = getEntityManager().createNativeQuery(projecao.toString() + sql.toString());
		
		if(ValidatorUtil.isNotEmpty(idEventoIndicacao))
			q.setParameter("idEventoIndicacao", idEventoIndicacao);
		
		if(ValidatorUtil.isNotEmpty(idAreaAvaliacao))
			q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		
		if(ValidatorUtil.isNotEmpty(inicioAgenda) && ValidatorUtil.isNotEmpty(fimAgenda)){
			q.setParameter("inicioAgenda", inicioAgenda);
			q.setParameter("fimAgenda", fimAgenda);
		}
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT Count(distinct AG.ID_AGENDA_AVALIACAO_DESTAQUE) " + sql.toString());
			
			if(ValidatorUtil.isNotEmpty(idEventoIndicacao))
				count.setParameter("idEventoIndicacao", idEventoIndicacao);
			
			if(ValidatorUtil.isNotEmpty(idAreaAvaliacao))
				count.setParameter("idAreaAvaliacao", idAreaAvaliacao);
			
			if(ValidatorUtil.isNotEmpty(inicioAgenda) && ValidatorUtil.isNotEmpty(fimAgenda)){
				count.setParameter("inicioAgenda", inicioAgenda);
				count.setParameter("fimAgenda", fimAgenda);
			}
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		List<AgendaAvaliacaoDestaque> listAgendaDestaque = new ArrayList<AgendaAvaliacaoDestaque>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			AgendaAvaliacaoDestaque agendaDestaque = new AgendaAvaliacaoDestaque();
			agendaDestaque.setId(parseLong(parseLong(obj[i++])));
			agendaDestaque.setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
			agendaDestaque.setEvento(new EventoIndicacaoDestaque(parseLong(obj[i++])));
			agendaDestaque.setInicioAgenda((Date)obj[i++]);
			agendaDestaque.setFimAgenda((Date)obj[i++]);
			agendaDestaque.getEvento().setDescricao(parseString(obj[i++]));
			agendaDestaque.getAreaAvaliacao().setNome(parseString(obj[i++]));
			agendaDestaque.setPossuiFichasPreenchidas(parseBoolean(obj[i++]));
			
			listAgendaDestaque.add(agendaDestaque);
		}
		
		return listAgendaDestaque;	
	}


/*	public List<ConsultorAgendaDestaque> findConsultoresByAgendaPessoaSae(long idAgenda, long idPessoa){
		
		String sql = "SELECT ID_CONSULTOR_AGENDA_DESTAQUE, "
				+ " 		ID_AGENDA_AVALIACAO_DESTAQUE, "
				+ " 		ID_AREA_AVALIACAO, "
				+ " 		ID_INSTITUICAO_ENSINO_SAE, "
				+ " 		ID_PESSOA_SAE,ID_COMISSAO_SAE, "
				+ " 		ID_EVENTO_ASSOCIADO_SAE  "
				+ " FROM PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE  "
				+ " WHERE ID_AGENDA_AVALIACAO_DESTAQUE = :idAgenda AND ID_PESSOA_SAE  = :idPessoa";
		
		List<Object[]> lista= null;

		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idAgenda", idAgenda);
		q.setParameter("idPessoa", idPessoa);
		
		lista = q.getResultList();
		
		List<ConsultorAgendaDestaque> listConsultores = new ArrayList<ConsultorAgendaDestaque>();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			
			ConsultorAgendaDestaque consultor = new ConsultorAgendaDestaque();
			consultor.setId(parseLong(parseLong(obj[i++])));
			consultor.setAgendaDestaque(new Agenda);
			consultor.setAreaAvaliacao(new AreaAvaliacao(parseLong(parseLong(obj[i++]))));
			consultor.s
			
			
			
			
			listConsultores.add(consultor);
		}
		
	}*/
	
	public boolean existeConsultorAgendaDestaque(long idConsultorSae, long idAgenda) {
		String sql = "SELECT 1 FROM PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE cad "
				+ "   WHERE CAD.ID_PESSOA_SAE = :idConsultorSae ";
		if(idAgenda > 0)
			sql += " AND CAD.ID_AGENDA_AVALIACAO_DESTAQUE = :idAgenda ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idConsultorSae", idConsultorSae);
		if(idAgenda > 0)
			q.setParameter("idAgenda", idAgenda);
		
		
		return q.getResultList().size() > 0;
		
	}
	
	public Long findIdConsultorAgendaDestaque(long idConsultorSae, long idAgenda) {
		String sql = "SELECT ID_CONSULTOR_AGENDA_DESTAQUE " 
				+ "FROM PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE cad "
				+ "WHERE CAD.ID_PESSOA_SAE = :idConsultorSae "
				+ "AND CAD.ID_AGENDA_AVALIACAO_DESTAQUE = :idAgenda ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idConsultorSae", idConsultorSae);
		q.setParameter("idAgenda", idAgenda);
		
		List<Object[]> result = q.getResultList();
		
		return parseLong(parseLong(result.get(0)));
	}
	
	public List<PessoaFisica>  findConsultoresAssociadosByAreaAvaliacaoEEventoAssociado(long idEventoAssociado, long idAreaAvaliacao) throws DAOException{

		String sql = "SELECT DISTINCT cad.ID_PESSOA_SAE "
				+ "	FROM PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE cad "
				+ "      	JOIN PPG_CLASSIFICACAO_PRODUCAO.AGENDA_AVALIACAO_DESTAQUE aad ON aad.ID_AREA_AVALIACAO = CAD.ID_AREA_AVALIACAO "
				+ "	WHERE cad.ID_AREA_AVALIACAO = :idAreaAvaliacao AND AAD.ID_EVENTO_INDICACAO  = :idEventoAssociado ";
		
		
		List<Object[]> lista = null;
		
		try {
			int i = 0;
			Object[] param = new Object[2];
			
			param[i++] = idAreaAvaliacao;
			param[i++] = idEventoAssociado;
			
			
			lista = createQuery().query(getConnection(), sql, getResultSetList(), param);
		} catch (SQLException e) {
			
			throw new DAOException(e);
		}
		
		List<PessoaFisica> result = new ArrayList<PessoaFisica>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			PessoaFisica p = new PessoaFisica(Long.valueOf(((BigDecimal)obj[i++]).longValue()));
			
			result.add(p);
		}
		
		return result;
	}
	
	
	public QueryRunner createQuery(){
		
		if (q == null)
			q =  new QueryRunner(ds);
		
		
		return q;
		
	}
	
	public Connection getConnection() {
		return con;
	}
	
	public DataSource getDataSource() {
		return ds;
	}

	public ResultSetHandler<Object[]> getResultSetObject() {
		return resultSetObject;
	}

	public ResultSetHandler<List<Object[]>> getResultSetList() {
		return resultSetList;
	}
	
	/**
	 * Resultset utilizado pra retornar consultas de uma única linha 
	 */
	private ResultSetHandler<Object[]> resultSetObject = new ResultSetHandler<Object[]>(){
		
		@Override
		public Object[] handle(ResultSet rs) throws SQLException{
			ResultSetMetaData meta = rs.getMetaData();
	    	
			if(!rs.next())
				return null;
			
    		int cols = meta.getColumnCount();
    		Object[] linha = new Object[cols];
    		
    		for(int i = 0; i < cols; i++)
    			linha[i] = rs.getObject(i + 1);
    		
    		return linha;
	    }
	};
	
	/**
	 * Resultset utilizado pra retornar consultas de multiplas linhas. 
	 */
	private ResultSetHandler<List<Object[]>> resultSetList = new ResultSetHandler<List<Object[]>>(){
		
		@Override
		public List<Object[]> handle(ResultSet rs) throws SQLException{
	    	
	    	List<Object[]> retorno = new ArrayList<Object[]>();

	    	while(rs.next())
	    		retorno.add(processLine(rs));
	        
	        return retorno;
	    }

		public Object[] processLine(ResultSet rs) throws SQLException {
    		ResultSetMetaData meta = rs.getMetaData();
    		int cols = meta.getColumnCount();
    		Object[] linha = new Object[cols];
    		
    		for(int i = 0; i < cols; i++)
    			linha[i] = rs.getObject(i + 1);
    		
    		return linha;
		}
	};

	public boolean existeAgenda(long idEventoDestaque, long idAreaAvaliacao) {
		String sql = "SELECT 1 FROM PPG_CLASSIFICACAO_PRODUCAO.AGENDA_AVALIACAO_DESTAQUE aad  WHERE aad.ID_EVENTO_INDICACAO = :idEventoDestaque AND aad.ID_AREA_AVALIACAO = :idAreaAvaliacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idEventoDestaque", idEventoDestaque);
		q.setParameter("idAreaAvaliacao", idAreaAvaliacao);

		
		
		return q.getResultList().size() > 0;
		
	}
	

	public List<PessoaFisica> findConsultoresByEventoIndicacaoAreaComAgendasAtivas(long idEvento, long idArea){
		
		String sql = " SELECT distinct pessoa.ID_PESSOA, pessoa.NM_PESSOA " +
					 " FROM PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE consultor " +
					 " JOIN PPG_CLASSIFICACAO_PRODUCAO.AGENDA_AVALIACAO_DESTAQUE agenda ON consultor.ID_AGENDA_AVALIACAO_DESTAQUE = agenda.ID_AGENDA_AVALIACAO_DESTAQUE " +
					 " JOIN CORPORATIVO.PESSOA pessoa ON consultor.ID_PESSOA_SAE = pessoa.ID_PESSOA " +
					 " WHERE agenda.ID_EVENTO_INDICACAO = :idEvento " +
					 " AND agenda.ID_AREA_AVALIACAO = :idArea " +
					 " AND agenda.DT_INICIO <= :dataAtual " +
					 " AND agenda.DT_FIM >= :dataAtual " +
					 " ORDER BY pessoa.NM_PESSOA ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idEvento", idEvento);
		q.setParameter("idArea", idArea);
		q.setParameter("dataAtual", new Date());
		
		List<Object[]> lista = q.getResultList();
		List<PessoaFisica> pessoas = new ArrayList<>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			PessoaFisica p = new PessoaFisica(parseLong(obj[i++]));
			p.setNmPessoa(parseString(obj[i++]));
			
			pessoas.add(p);
		}
		
		return pessoas;
	}

	public List<AreaAvaliacao> findAreasDeAgendasByIdEventoIndicacao(long idEventoIndicacao) {
		String sql = "SELECT aa.id_area_avaliacao, aa.nm_area_avaliacao  " +
					 "FROM PPG_CLASSIFICACAO_PRODUCAO.AGENDA_AVALIACAO_DESTAQUE aad " +
					 "INNER JOIN corporativo.area_avaliacao aa " +
					 "    ON aad.id_area_avaliacao = aa.id_area_avaliacao " +
					 "WHERE aad.ID_EVENTO_INDICACAO = :idEventoIndicacao " +
					 " ORDER BY aa.nm_area_avaliacao";

		Query query = getEntityManager().createNativeQuery(sql);
		query.setParameter("idEventoIndicacao", idEventoIndicacao);

		List<AreaAvaliacao> areas = new ArrayList<>();
		List<Object[]> rows = query.getResultList();
		for (Object[] row : rows) {
			areas.add(new AreaAvaliacao(parseLong(row[0]), parseString(row[1])));
		}
		return areas;
	}
	
	public List<AreaAvaliacao> findAreasDeAgendasAtivasByConsultor(long idPessoa){
		
		String sql = " SELECT distinct area.ID_AREA_AVALIACAO, area.NM_AREA_AVALIACAO " +
					 " FROM PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE consultor " +
					 " JOIN PPG_CLASSIFICACAO_PRODUCAO.AGENDA_AVALIACAO_DESTAQUE agenda ON consultor.ID_AGENDA_AVALIACAO_DESTAQUE = agenda.ID_AGENDA_AVALIACAO_DESTAQUE " +
					 " JOIN CORPORATIVO.AREA_AVALIACAO area ON consultor.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO " +
					 " WHERE consultor.ID_PESSOA_SAE = :idPessoa " +
					 " AND agenda.DT_INICIO <= :dataAtual " +
					 " AND agenda.DT_FIM >= :dataAtual ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("dataAtual", new Date());
		
		List<Object[]> lista = q.getResultList();
		List<AreaAvaliacao> areas = new ArrayList<>();
		
		for (Object[] obj : lista) {
			areas.add(new AreaAvaliacao(parseLong(obj[0]), parseString(obj[1])));
		}
		
		return areas;
	}
	
	public ConsultorAgendaDestaque findConsultorByEventoAreaPessoa(long idEvento, long idArea, long idPessoa) {
		
		String sql = " SELECT consultor.ID_CONSULTOR_AGENDA_DESTAQUE " +
					 " FROM PPG_CLASSIFICACAO_PRODUCAO.AGENDA_AVALIACAO_DESTAQUE agenda " +
					 " JOIN PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE consultor ON agenda.ID_AGENDA_AVALIACAO_DESTAQUE = consultor.ID_AGENDA_AVALIACAO_DESTAQUE " +
					 " WHERE agenda.ID_AREA_AVALIACAO = :idArea " +
					 " AND agenda.ID_EVENTO_INDICACAO = :idEvento  " +
					 " AND consultor.ID_PESSOA_SAE = :idPessoa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idArea", idArea);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idPessoa", idPessoa);
		
		List<Object> lista = q.getResultList();
		
		for (Object obj : lista) {
			return new ConsultorAgendaDestaque(parseLong(obj));
		}
		
		return null;
	}
	
	public boolean existeAgendaAtivaByAreaEvento(long idEvento, long idArea) {
		
		String sql = " SELECT count(1) " +
					 " FROM PPG_CLASSIFICACAO_PRODUCAO.AGENDA_AVALIACAO_DESTAQUE agenda " +
					 " WHERE agenda.ID_AREA_AVALIACAO = :idArea " +
					 " AND agenda.ID_EVENTO_INDICACAO = :idEvento  " +
					 " AND agenda.DT_INICIO <= :dataAtual " +
					 " AND (agenda.DT_FIM IS NULL OR agenda.DT_fim >= :dataAtual ) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idArea", idArea);
		q.setParameter("idEvento", idEvento);
		q.setParameter("dataAtual", new Date());
		
		return parseLong(q.getSingleResult()) > 0;
		
	}
	
	public List<ConsultorAgendaDestaqueDto> findConsultoresByIdsPessoaSAE(List<Long> ids){
		
		String sql = "SELECT distinct pessoa.ID_PESSOA AS idConsultor, "
				+ "       pessoa.NM_PESSOA AS nomeConsultor, "
				+ "       pessoa.DS_IDENTIFICADOR_REGISTRADO AS documento, "
				+ "       pessoaIes.ID_PESSOA AS idInstituicao, "
				+ "       pessoaIes.NM_PESSOA AS nomeInstituicao, "
				+ "       CASE "
				+ "           WHEN (coordenador.ID_COORDENACAO_AREA IS NOT NULL) THEN 1 ELSE 0 "
				+ "       END AS COORDENADOR_AREA "
				+ "FROM CORPORATIVO.RELACIONAMENTO_OCORRENCIA contRel "
				+ "JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = contRel.ID_RELACIONAMENTO "
				+ "JOIN corporativo.tipo_relacionamento_pessoa tp ON tp.ID_TIPO_RELACIONAMENTO = rel.ID_TIPO_RELACIONAMENTO "
				+ "JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL "
				+ "JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = subPapel.ID_PESSOA "
				+ "JOIN CORPORATIVO.PAPEL_PESSOA superPapel ON superPapel.ID_PAPEL_PESSOA = rel.ID_SUPER_PAPEL "
				+ "JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = superPapel.ID_PESSOA "
				+ "INNER JOIN ( "  
				+ "            SELECT MAX(relacionamento.ID_RELACIONAMENTO) AS ID_REL, p.ID_PESSOA " 
				+ "            FROM CORPORATIVO.RELACIONAMENTO_PESSOA relacionamento "  
				+ "			   JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA rel on rel.ID_RELACIONAMENTO  = relacionamento.ID_RELACIONAMENTO"
				+ "            JOIN CORPORATIVO.PAPEL_PESSOA sub ON sub.ID_PAPEL_PESSOA = relacionamento.ID_SUB_PAPEL "  
				+ "            JOIN CORPORATIVO.PESSOA p ON p.ID_PESSOA = sub.ID_PESSOA " 
				+ "            JOIN CORPORATIVO.PAPEL_PESSOA super ON super.ID_PAPEL_PESSOA = relacionamento.ID_SUPER_PAPEL "  
				+ "            JOIN CORPORATIVO.PESSOA pies ON pies.ID_PESSOA = super.ID_PESSOA " 
				+ "            WHERE  relacionamento.ID_TIPO_RELACIONAMENTO IN (1, 12) " 
				+ "			   AND (rel.DT_FIM_RELACIONAMENTO IS NULL "
				+ "				OR rel.DT_FIM_RELACIONAMENTO  >= SYSDATE)"			
				+ "            GROUP BY p.ID_PESSOA " 
				+ "            ) relMax ON relMax.ID_REL = rel.ID_RELACIONAMENTO " 
				+ "          AND pessoa.ID_PESSOA = relMax.ID_PESSOA "
				+ "LEFT JOIN "
				+ "  (SELECT coordenacao.id_coordenacao_area, "
				+ "          coordenacao.id_area_avaliacao, "
				+ "          subPapel.ID_PESSOA, "
				+ "          coordenacao.dt_fim_coordenacao, "
				+ "          coordenacao.dt_inicio_coordenacao "
				+ "   FROM corporativo.coordenacao_area coordenacao "
				+ "   JOIN corporativo.relacionamento_pessoa relacionamento ON relacionamento.ID_RELACIONAMENTO = coordenacao.ID_RELACIONAMENTO_PESSOA "
				+ "   JOIN corporativo.papel_pessoa subPapel ON subPapel.ID_PAPEL_PESSOA = relacionamento.ID_SUB_PAPEL "
				+ "   WHERE coordenacao.tp_coordenacao_area = 'C' ) coordenador ON coordenador.ID_PESSOA = pessoa.ID_PESSOA "
				+ "AND coordenador.dt_fim_coordenacao IS NULL "
				+ "LEFT JOIN "
				+ "  (SELECT coordenacao.id_coordenacao_area, "
				+ "          coordenacao.id_area_avaliacao, "
				+ "          subPapel.ID_PESSOA, "
				+ "          coordenacao.dt_fim_coordenacao, "
				+ "          coordenacao.dt_inicio_coordenacao "
				+ "   FROM corporativo.coordenacao_area coordenacao "
				+ "   JOIN corporativo.relacionamento_pessoa relacionamento ON relacionamento.ID_RELACIONAMENTO = coordenacao.ID_RELACIONAMENTO_PESSOA "
				+ "   JOIN corporativo.papel_pessoa subPapel ON subPapel.ID_PAPEL_PESSOA = relacionamento.ID_SUB_PAPEL "
				+ "   WHERE coordenacao.tp_coordenacao_area = 'A' ) adjunto ON adjunto.ID_PESSOA = pessoa.ID_PESSOA "
				+ "AND adjunto.dt_fim_coordenacao IS NULL "
				+ "LEFT JOIN "
				+ "  (SELECT coordenacao.id_coordenacao_area, "
				+ "          coordenacao.id_area_avaliacao, "
				+ "          subPapel.ID_PESSOA, "
				+ "          coordenacao.dt_fim_coordenacao, "
				+ "          coordenacao.dt_inicio_coordenacao "
				+ "   FROM corporativo.coordenacao_area coordenacao "
				+ "   JOIN corporativo.relacionamento_pessoa relacionamento ON relacionamento.ID_RELACIONAMENTO = coordenacao.ID_RELACIONAMENTO_PESSOA "
				+ "   JOIN corporativo.papel_pessoa subPapel ON subPapel.ID_PAPEL_PESSOA = relacionamento.ID_SUB_PAPEL "
				+ "   WHERE coordenacao.tp_coordenacao_area = 'F' ) adjProf ON adjProf.ID_PESSOA = pessoa.ID_PESSOA "
				+ "AND adjProf.dt_fim_coordenacao IS NULL "
				+ "WHERE "+  SQLUtil.gerarStringIn("pessoa.ID_PESSOA", ids)
				+ "  AND tp.ID_TIPO_RELACIONAMENTO IN (1, 12) and contRel.dt_fim_relacionamento IS NULL"
				+ "  ORDER BY pessoa.NM_PESSOA ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> objetos = q.getResultList();
		
		List<ConsultorAgendaDestaqueDto> consultores = new ArrayList<ConsultorAgendaDestaqueDto>();
		
		for (Object[] obj : objetos){
			int i = 0;
			
			ConsultorAgendaDestaqueDto consultor = new ConsultorAgendaDestaqueDto();
			
			consultor.setIdConsultor(parseLong(parseLong(obj[i++])));
			consultor.setNomeConsultor(parseString(obj[i++]));
			consultor.setDocumento(StringUtil.formatarCpfOutput(parseString(obj[i++])));
			consultor.setIdInstituicao(parseLong(parseLong(obj[i++])));
			consultor.setInstituicao(parseString(obj[i++]));
			consultor.setCoordenardor(parseBoolean(obj[i++]));
			
			consultores.add(consultor);
		}

		return consultores;
		
		
	}
	
	public boolean isAcompanhaFichaAvaliacaoDestaque(long idPessoa) throws DAOException {
		
		String sql = "SELECT DISTINCT ID_PESSOA_SAE "
				+ " FROM PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE consultor "
				+ " JOIN PPG_CLASSIFICACAO_PRODUCAO.AGENDA_AVALIACAO_DESTAQUE agenda ON "
				+ "	(consultor.ID_AREA_AVALIACAO = agenda.ID_AREA_AVALIACAO) "
				+ " WHERE ID_PESSOA_SAE = ? "
				+ "       AND agenda.DT_INICIO <= sysdate "
				+ "       AND agenda.DT_FIM >= sysdate ";
		
		Object[] lista = null;
		
		try {
			
			lista = createQuery().query(getConnection(), sql, getResultSetObject(), new Object[]{idPessoa});
		} catch (SQLException e) {
			throw new DAOException(e);
		}
		return lista != null ? Boolean.TRUE : Boolean.FALSE;
	}

	public boolean isConsultorPossuiFichaPreenchida(long idConsultor, long idAgenda) {
		
		String sql = "SELECT COUNT(1)  " + 
				" FROM PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE consultor     " + 
				" INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_PREENCHIDA ficha " +
				" ON ficha.ID_CONSULTOR_AGENDA_DESTAQUE = consultor.ID_CONSULTOR_AGENDA_DESTAQUE " + 
				" WHERE consultor.ID_CONSULTOR_AGENDA_DESTAQUE = :idConsultor " + 
				" AND consultor.ID_AGENDA_AVALIACAO_DESTAQUE = :idAgenda ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idConsultor", idConsultor);
		q.setParameter("idAgenda", idAgenda);
		
		return parseLong(q.getSingleResult()) > 0;
	}


	public String getNomeConsultor(long idConsultorSae) {
		String sql = "SELECT DISTINCT(p.nm_pessoa) " +
				" FROM PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE cad  " + 
				" INNER JOIN CORPORATIVO.PESSOA p ON p.ID_PESSOA = cad.ID_PESSOA_SAE " + 
				" WHERE CAD.ID_PESSOA_SAE = :idConsultorSae";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idConsultorSae", idConsultorSae);
		
		String result = ""; 
				
		try {
			result = parseString(q.getSingleResult());
			
		}catch (Exception e) {
			
		}
		
		return result;
	}
	
}
