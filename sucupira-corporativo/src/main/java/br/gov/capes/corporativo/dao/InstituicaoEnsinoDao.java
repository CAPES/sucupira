package br.gov.capes.corporativo.dao;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.persistence.NoResultException;
import javax.persistence.NonUniqueResultException;
import javax.persistence.Query;
import javax.sql.DataSource;

import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;
import org.apache.commons.dbutils.handlers.AbstractListHandler;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;

/**
 * Classe Dao que centraliza as consultas referentes a Instituição de Ensino
 * 
 * @author Mário Melo, Thiago Adelino
 *
 */
public class InstituicaoEnsinoDao extends GenericDao {

	@Inject
	protected DataSource dataSource;

	/**
	 * Lista a {@link InstituicaoEnsino} de acordo com seu código, sigla ou nome
	 * 
	 * @param codigoSiglaNome
	 * @return
	 */
	public List<InstituicaoEnsino> findCodigoSiglaNome(final String codigoSiglaNome, final Long idPais) {
		// @formatter:off
		String sql = 
				"select /*+ INDEX(pessoa I_PESSOA_5) */ " +
				"       distinct ies.id_instituicao_ensino , " + 
		        "       pessoa.nm_pessoa , ies.sg_instituicao_ensino , " +
				"       ies.cd_instituicao_capes, pais.nm_pais " +
				"  from corporativo.instituicao_ensino ies " +
		        "  join corporativo.pessoa pessoa on ies.id_instituicao_ensino = pessoa.id_pessoa " +
				"  join corporativo.pais pais on pessoa.id_pais=pais.id_pais " +
		        " where ies.cs_situacao_instituicao = ? " +
				"   and pessoa.tp_pessoa = ? " +
		        "   and ( " + 
							SQLUtil.gerarLikeSemAcentos("pessoa.nm_pessoa", "?") + " or " +
				            SQLUtil.gerarLikeSemAcentos("ies.sg_instituicao_ensino", "?") + " or " +
		                    SQLUtil.gerarLikeSemAcentos("ies.cd_instituicao_capes", "?") + " or " +
				"           ies.cd_instituicao_capes = ? " +
				"       ) " + 
		        "   and (ies.cd_instituicao_capes is not null or pessoa.id_pais <> ?) ";

		if (idPais != null && idPais > 0)
			sql += " and pessoa.id_pais=?";

		sql += " order by pessoa.nm_pessoa";
		// @formatter:on
		
		QueryRunner run = new QueryRunner(dataSource);

		ResultSetHandler<List<InstituicaoEnsino>> rsh = new AbstractListHandler<InstituicaoEnsino>() {

			@Override
			protected InstituicaoEnsino handleRow(ResultSet rs) throws SQLException {
				InstituicaoEnsino ies = new InstituicaoEnsino();

				ies.setId(rs.getLong("id_instituicao_ensino"));
				ies.setNmPessoa(rs.getString("nm_pessoa"));
				ies.setSgInstituicaoEnsino(rs.getString("sg_instituicao_ensino"));
				ies.setCdInstituicaoCapes(rs.getString("cd_instituicao_capes"));

				if (idPais == null || idPais == 0) {
					Pais p = new Pais();
					p.setNmPais(rs.getString("nm_pais"));
					ies.setPais(p);
				}
				return ies;
			}
		};

		try {
			String queryStr = "%" + codigoSiglaNome.toUpperCase() + "%";
			if (idPais != null && idPais > 0)
				return run.query(sql, rsh, "A", Pessoa.TIPO_IES, queryStr, queryStr, queryStr, queryStr,
						Pais.PAIS_BRASIL, idPais);
			else
				return run.query(sql, rsh, "A", Pessoa.TIPO_IES, queryStr, queryStr, queryStr, queryStr,
						Pais.PAIS_BRASIL);
		} catch (SQLException ex) {
			throw new RuntimeException(ex);
		}
	}
	
	
	/**
	 * Lista a {@link InstituicaoEnsino} de acordo com seu código, sigla ou nome
	 * 
	 * @param codigoSiglaNome
	 * @return
	 */
	public List<InstituicaoEnsino> findIesExcludeInativos(final String codigoSiglaNome, final Long idPais) {
		// @formatter:off
		String sql = 
				"select /*+ INDEX(pessoa I_PESSOA_5) */ " +
				"       distinct ies.id_instituicao_ensino , " + 
		        "       pessoa.nm_pessoa , ies.sg_instituicao_ensino , " +
				"       ies.cd_instituicao_capes, pais.nm_pais " +
				"  from corporativo.instituicao_ensino ies " +
		        "  join corporativo.pessoa pessoa on ies.id_instituicao_ensino = pessoa.id_pessoa " +
				"  join corporativo.pais pais on pessoa.id_pais=pais.id_pais " +
		        " where ies.cs_situacao_instituicao = ? " +
				"   and pessoa.tp_pessoa = ? " +
		        "   and ( " + 
							SQLUtil.gerarLikeSemAcentos("pessoa.nm_pessoa", "?") + " or " +
				            SQLUtil.gerarLikeSemAcentos("ies.sg_instituicao_ensino", "?") + " or " +
		                    SQLUtil.gerarLikeSemAcentos("ies.cd_instituicao_capes", "?") + " or " +
				"           ies.cd_instituicao_capes = ? " +
				"       ) " + 
		        "   and (ies.cd_instituicao_capes is not null or pessoa.id_pais <> ?) ";

		if (idPais != null && idPais > 0) {
			sql += " and pessoa.id_pais=?";
		}
		//adicionado para para retornar somente IES que contenham programas. História de Usuário #67479
		sql += "and  exists ( select 1 "
						+ "from ppg_gestao.programa_instituicao_ensino ppgIes "
						+ "where ppgIes.id_instituicao_ensino = ies.id_instituicao_ensino ) ";

		sql += " order by pessoa.nm_pessoa";
		// @formatter:on
		
		QueryRunner run = new QueryRunner(dataSource);

		ResultSetHandler<List<InstituicaoEnsino>> rsh = new AbstractListHandler<InstituicaoEnsino>() {

			@Override
			protected InstituicaoEnsino handleRow(ResultSet rs) throws SQLException {
				InstituicaoEnsino ies = new InstituicaoEnsino();

				ies.setId(rs.getLong("id_instituicao_ensino"));
				ies.setNmPessoa(rs.getString("nm_pessoa"));
				ies.setSgInstituicaoEnsino(rs.getString("sg_instituicao_ensino"));
				ies.setCdInstituicaoCapes(rs.getString("cd_instituicao_capes"));

				if (idPais == null || idPais == 0) {
					Pais p = new Pais();
					p.setNmPais(rs.getString("nm_pais"));
					ies.setPais(p);
				}
				return ies;
			}
		};

		try {
			String queryStr = "%" + codigoSiglaNome.toUpperCase() + "%";
			if (idPais != null && idPais > 0)
				return run.query(sql, rsh, "A", Pessoa.TIPO_IES, queryStr, queryStr, queryStr, queryStr,
						Pais.PAIS_BRASIL, idPais);
			else
				return run.query(sql, rsh, "A", Pessoa.TIPO_IES, queryStr, queryStr, queryStr, queryStr,
						Pais.PAIS_BRASIL);
		} catch (SQLException ex) {
			throw new RuntimeException(ex);
		}
	}
	
	
	/**
	 * Lista a {@link InstituicaoEnsino} de acordo com seu código, sigla ou nome
	 * 
	 * @param codigoSiglaNome
	 * @return
	 */
	public List<InstituicaoEnsino> findIesInativadas(final String codigoSiglaNome, final Long idPais) {
		// @formatter:off
		String sql = 
				"select /*+ INDEX(pessoa I_PESSOA_5) */ " +
				"       distinct ies.id_instituicao_ensino , " + 
		        "       pessoa.nm_pessoa , ies.sg_instituicao_ensino , " +
				"       ies.cd_instituicao_capes, pais.nm_pais " +
				"  from corporativo.instituicao_ensino ies " +
		        "  join corporativo.pessoa pessoa on ies.id_instituicao_ensino = pessoa.id_pessoa " +
				"  join corporativo.pais pais on pessoa.id_pais=pais.id_pais " +
		        " where ies.cs_situacao_instituicao = ? " +
				"   and pessoa.tp_pessoa = ? " +
		        "   and ( " + 
							SQLUtil.gerarLikeSemAcentos("pessoa.nm_pessoa", "?") + " or " +
				            SQLUtil.gerarLikeSemAcentos("ies.sg_instituicao_ensino", "?") + " or " +
		                    SQLUtil.gerarLikeSemAcentos("ies.cd_instituicao_capes", "?") + " or " +
				"           ies.cd_instituicao_capes = ? " +
				"       ) " + 
		        "   and  pessoa.id_pais = ? ";

		if (idPais != null && idPais > 0) {
			sql += " and pessoa.id_pais=?";
		}

		//adicionado para para retornar somente IES que contenham programas. História de Usuário #67479
		sql += "and  exists ( select 1 "
				+ "from ppg_gestao.programa_instituicao_ensino ppgIes "
				+ "where ppgIes.id_instituicao_ensino = ies.id_instituicao_ensino ) ";
		
		sql += " order by pessoa.nm_pessoa";
		// @formatter:on
		
		QueryRunner run = new QueryRunner(dataSource);

		ResultSetHandler<List<InstituicaoEnsino>> rsh = new AbstractListHandler<InstituicaoEnsino>() {

			@Override
			protected InstituicaoEnsino handleRow(ResultSet rs) throws SQLException {
				InstituicaoEnsino ies = new InstituicaoEnsino();

				ies.setId(rs.getLong("id_instituicao_ensino"));
				ies.setNmPessoa(rs.getString("nm_pessoa"));
				ies.setSgInstituicaoEnsino(rs.getString("sg_instituicao_ensino"));
				ies.setCdInstituicaoCapes(rs.getString("cd_instituicao_capes"));

				if (idPais == null || idPais == 0) {
					Pais p = new Pais();
					p.setNmPais(rs.getString("nm_pais"));
					ies.setPais(p);
				}
				return ies;
			}
		};

		try {
			String queryStr = "%" + codigoSiglaNome.toUpperCase() + "%";
			if (idPais != null && idPais > 0)
				return run.query(sql, rsh, "I", Pessoa.TIPO_IES, queryStr, queryStr, queryStr, queryStr,
						Pais.PAIS_BRASIL, idPais);
			else
				return run.query(sql, rsh, "I", Pessoa.TIPO_IES, queryStr, queryStr, queryStr, queryStr,
						Pais.PAIS_BRASIL);
		} catch (SQLException ex) {
			throw new RuntimeException(ex);
		}
	}


	/**
	 * Recupera  {@link InstituicaoEnsino} inativadas de acordo com seu código, sigla ou
	 * nome 
	 * 
	 * @param codigoSiglaNome
	 * @param idPais
	 * @return
	 */
	public List<InstituicaoEnsino> findByIESInativadas(String codigoSiglaNome, Long idPais) {
		return findIesInativadas(codigoSiglaNome, idPais);
	}
	
	
	/**
	 * Recupera {@link InstituicaoEnsino} de acordo com seu código, sigla ou
	 * nome
	 * 
	 * @param codigoSiglaNome
	 * @param idPais
	 * @return
	 */
	public List<InstituicaoEnsino> findByCodigoSiglaNomePais(String codigoSiglaNome, Long idPais) {
		return findCodigoSiglaNome(codigoSiglaNome, idPais);
	}
	
	/**
	 * Recupera {@link InstituicaoEnsino} de acordo com seu código, sigla ou
	 * nome
	 * 
	 * @param codigoSiglaNome
	 * @param idPais
	 * @return
	 */
	public List<InstituicaoEnsino> findByIesExcludeInativos(String codigoSiglaNome, Long idPais) {
		return findIesExcludeInativos(codigoSiglaNome, idPais);
	}

	/**
	 * Consulta que retorna uma {@link InstituicaoEnsino} a partir do seu código
	 * 
	 * @param nome
	 * @return
	 */
	public InstituicaoEnsino findProjetadoByCodigo(String codigo) {

		try {
			String hql = " SELECT ie.id FROM InstituicaoEnsino ie " + " WHERE ie.cdInstituicaoEnsino = :codigo ";

			Query q = getEntityManager().createQuery(hql);
			q.setParameter("codigo", codigo);
			q.setMaxResults(1);

			Long idIes = (Long) q.getSingleResult();
			if (idIes > 0) {
				InstituicaoEnsino ies = new InstituicaoEnsino(idIes);
				return ies;
			}
			return null;
		} catch (NoResultException nre) {
			return null;
		}
	}

	/**
	 * Método responsável por recuperar as Instituições de Ensino
	 * 
	 * @param idsIes
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<InstituicaoEnsino> findInstituicoesEnsinoByIds(List<Long> idsIes) {

		String hql = " SELECT ie FROM InstituicaoEnsino ie " + " WHERE " + SQLUtil.gerarStringIn("ie.id", idsIes)
				+ " ORDER BY ie.nmPessoa ";

		return getEntityManager().createQuery(hql).getResultList();
	}

	/**
	 * Retorna {@link InstituicaoEnsino} e {@link Pais} projetado, baseado no id
	 * da IES
	 *
	 * @param idInstituicaoEnsino
	 * @return
	 */
	public InstituicaoEnsino findByIdInstituicaoEnsino(long idInstituicaoEnsino) {
		String hql = " SELECT ies.id, ies.nmPessoa, ies.sgInstituicaoEnsino, " + " pais.id, pais.nmPais "
				+ " FROM InstituicaoEnsino ies" + " JOIN ies.pais pais " + " where ies.id = :idInstituicaoEnsino ";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int i = 0;

			InstituicaoEnsino ies = new InstituicaoEnsino();
			ies.setId((Long) obj[i++]);
			ies.setNmPessoa((String) obj[i++]);
			ies.setSgInstituicaoEnsino((String) obj[i++]);

			Pais pais = new Pais();
			pais.setId((Long) obj[i++]);
			pais.setNmPais((String) obj[i++]);
			ies.setPais(pais);

			return ies;
		}

		return null;
	}

	/**
	 * Recupera a {@link InstituicaoEnsino} baseado no id da pessoa, informando
	 * se ela é coordenador, coordenador adjunto ou profissional
	 * 
	 * @param idPessoa
	 * @param coordenador
	 * @param adjunto
	 * @param profissional
	 * @return
	 */
	public InstituicaoEnsino findIesByPessoa(long idPessoa, boolean coordenador, boolean adjunto,
			boolean profissional) {
		String sql = " SELECT pessoaIes.id_pessoa, pessoaIes.nm_pessoa, ies.sg_instituicao_ensino  "
				+ " FROM corporativo.area_avaliacao c ";
		if (coordenador)
			sql += "JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = c.id_pessoa_coordenador ";
		if (adjunto)
			sql += "JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = c.id_pessoa_adjunto ";
		if (profissional)
			sql += "JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = c.ID_PESSOA_ADJUNTO_PROFIS ";

		sql += " JOIN CORPORATIVO.papel_pessoa pp ON pp.id_pessoa = pessoa.id_pessoa AND pp.id_tipo_papel = "
				+ TipoPapelPessoa.CONSULTOR
				+ " JOIN CORPORATIVO.relacionamento_pessoa relPessoa ON relpessoa.id_sub_papel = "
				+ " pp.id_papel_pessoa AND relpessoa.id_tipo_relacionamento = " + TipoRelacionamentoPessoa.CONSULTORIA
				+ " JOIN CORPORATIVO.papel_pessoa ppIes ON ppIes.id_papel_pessoa = relpessoa.id_super_papel "
				+ " JOIN corporativo.pessoa pessoaIes ON pessoaIes.id_pessoa = ppIes.id_pessoa"
				+ " JOIN CORPORATIVO.instituicao_ensino ies ON ies.ID_INSTITUICAO_ENSINO = pessoaIes.id_pessoa "
				+ " WHERE pessoa.id_pessoa = :idPessoa " + " ORDER BY pessoaIes.nm_pessoa ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		if (!ValidatorUtil.isEmpty(lista)) {
			Object[] objLista = lista.get(0);
			InstituicaoEnsino ies = new InstituicaoEnsino();
			BigDecimal id = (BigDecimal) objLista[0];
			ies.setId(id.longValue());
			ies.setNmPessoa((String) objLista[1]);
			ies.setSgInstituicaoEnsino((String) objLista[2]);
			return ies;
		}
		return null;

	}

	/**
	 * Retorna o nome das IES
	 * 
	 * @param idsIes
	 * @return
	 */
	public HashMap<Long, String> findNomeByIds(Set<Long> idsIes) {

		String sql = " SELECT DISTINCT ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoa.nm_pessoa "
				+ " FROM corporativo.instituicao_ensino ies "
				+ " JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = ies.id_instituicao_ensino " + " WHERE "
				+ SQLUtil.gerarStringIn("ies.id_instituicao_ensino", idsIes);

		Query q = getEntityManager().createNativeQuery(sql);

		HashMap<Long, String> map = new HashMap<Long, String>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {

			int i = 0;

			long idIes = ((BigDecimal) obj[i++]).longValue();
			String sigla = (String) obj[i++];
			String nome = (String) obj[i++];

			map.put(idIes, sigla + " - " + nome);
		}

		return map;
	}
	
	/**
	 * Método responsável por buscar todas as IES que possuem programas de pós-graduação cadastrados na CAPES 
	 * 	nas seguintes situações: Desativado, Em Funcionamento, Em Projeto e em Desativação
	 * 
	 * @param codigoSiglaNome
	 * @return
	 */
	public List<InstituicaoEnsino> findBySituacaoPrograma(final String codigoSiglaNome) {
		String sql = " SELECT /*+ INDEX(pessoa I_PESSOA_5) */ " +
					" 		DISTINCT ies.ID_INSTITUICAO_ENSINO, pessoa.NM_PESSOA, " +
					" 		ies.SG_INSTITUICAO_ENSINO, ies.CD_INSTITUICAO_CAPES" +
					" FROM CORPORATIVO.INSTITUICAO_ENSINO ies " +
					" JOIN CORPORATIVO.PESSOA pessoa ON ies.ID_INSTITUICAO_ENSINO = pessoa.ID_PESSOA " +
					" JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes ON progIes.ID_INSTITUICAO_ENSINO = ies.ID_INSTITUICAO_ENSINO " +
					" JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO periodo ON periodo.id_programa_ies_periodo = progIes.id_programa_ies_periodo "+
					" JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = progIes.ID_PROGRAMA" +
					" JOIN PPG_GESTAO.PROGRAMA_SITUACAO sitProg ON sitProg.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
					" WHERE sitProg.ID_TP_SITUACAO_PROGRAMA IN (1,2,3,5)" + 
					"	AND ies.CS_SITUACAO_INSTITUICAO = ? " +
					"   AND pessoa.TP_PESSOA = ? " +
			        "   AND ( " + 
								SQLUtil.gerarLikeSemAcentos("pessoa.NM_PESSOA", "?") + " or " +
					            SQLUtil.gerarLikeSemAcentos("ies.SG_INSTITUICAO_ENSINO", "?") + " or " +
			                    SQLUtil.gerarLikeSemAcentos("ies.CD_INSTITUICAO_CAPES", "?") + " or " +
					"           ies.CD_INSTITUICAO_CAPES = ? " +
					"       ) " + 
					" AND (ies.CD_INSTITUICAO_CAPES IS NOT NULL)" +
					" AND (periodo.DH_FIM >= SYSDATE OR periodo.DH_FIM IS NULL) "+
					" ORDER BY pessoa.NM_PESSOA ";
		
		QueryRunner run = new QueryRunner(dataSource);
		
		ResultSetHandler<List<InstituicaoEnsino>> rsh = new AbstractListHandler<InstituicaoEnsino>() {
		
			@Override
			protected InstituicaoEnsino handleRow(ResultSet rs) throws SQLException {
				InstituicaoEnsino ies = new InstituicaoEnsino();
	
				ies.setId(rs.getLong("id_instituicao_ensino"));
				ies.setNmPessoa(rs.getString("nm_pessoa"));
				ies.setSgInstituicaoEnsino(rs.getString("sg_instituicao_ensino"));
				ies.setCdInstituicaoCapes(rs.getString("cd_instituicao_capes"));
				
				return ies;
			}
		};
		
		try {
			String queryStr = "%" + codigoSiglaNome.toUpperCase() + "%";
				return run.query(sql, rsh, "A", Pessoa.TIPO_IES, queryStr, queryStr, queryStr, queryStr);
		} catch (SQLException ex) {
			throw new RuntimeException(ex);
		}
		
	}

	public List<InstituicaoEnsino> findCodigoSiglaNomeComoPromotoraMinterDinter(String codigoSiglaNome) {
		String sql = " SELECT /*+ INDEX(pessoa I_PESSOA_5) */ " +
				" 		DISTINCT ies.ID_INSTITUICAO_ENSINO, pessoa.NM_PESSOA, " +
				" 		ies.SG_INSTITUICAO_ENSINO, ies.CD_INSTITUICAO_CAPES" +
				" FROM CORPORATIVO.INSTITUICAO_ENSINO ies " +
				" JOIN CORPORATIVO.PESSOA pessoa ON ies.ID_INSTITUICAO_ENSINO = pessoa.ID_PESSOA " +
				" JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes ON progIes.ID_INSTITUICAO_ENSINO = ies.ID_INSTITUICAO_ENSINO " +
				" JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO periodo ON periodo.id_programa_ies_periodo = progIes.id_programa_ies_periodo "+
				" JOIN ppg_gestao.minter_dinter minterdinter on minterdinter.id_programa_instituicao_ensino = progIes.id_programa_instituicao_ensino " +
				" JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = progIes.ID_PROGRAMA" +
				" JOIN PPG_GESTAO.PROGRAMA_SITUACAO sitProg ON sitProg.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
				" WHERE sitProg.ID_TP_SITUACAO_PROGRAMA IN (1,2,3,5)" + 
				" 	AND (minterdinter.dt_fim > sysdate or minterdinter.dt_fim is null) " +
				"	AND ies.CS_SITUACAO_INSTITUICAO = ? " +
				"   AND pessoa.TP_PESSOA = ? " +
		        "   AND ( " + 
							SQLUtil.gerarLikeSemAcentos("pessoa.NM_PESSOA", "?") + " or " +
				            SQLUtil.gerarLikeSemAcentos("ies.SG_INSTITUICAO_ENSINO", "?") + " or " +
		                    SQLUtil.gerarLikeSemAcentos("ies.CD_INSTITUICAO_CAPES", "?") + " or " +
				"           ies.CD_INSTITUICAO_CAPES = ? " +
				"       ) " + 
				" AND (ies.CD_INSTITUICAO_CAPES IS NOT NULL)" +
				" AND (periodo.DH_FIM >= SYSDATE OR periodo.DH_FIM IS NULL) "+
				" ORDER BY pessoa.NM_PESSOA ";
	
	QueryRunner run = new QueryRunner(dataSource);
	
	ResultSetHandler<List<InstituicaoEnsino>> rsh = new AbstractListHandler<InstituicaoEnsino>() {
	
		@Override
		protected InstituicaoEnsino handleRow(ResultSet rs) throws SQLException {
			InstituicaoEnsino ies = new InstituicaoEnsino();

			ies.setId(rs.getLong("id_instituicao_ensino"));
			ies.setNmPessoa(rs.getString("nm_pessoa"));
			ies.setSgInstituicaoEnsino(rs.getString("sg_instituicao_ensino"));
			ies.setCdInstituicaoCapes(rs.getString("cd_instituicao_capes"));
			
			return ies;
		}
	};
	
	try {
		String queryStr = "%" + codigoSiglaNome.toUpperCase() + "%";
			return run.query(sql, rsh, "A", Pessoa.TIPO_IES, queryStr, queryStr, queryStr, queryStr);
	} catch (SQLException ex) {
		throw new RuntimeException(ex);
	}
	}
	
	
	public List<InstituicaoEnsino> findCodigoSiglaNomeComoReceptoraMinterDinter(String codigoSiglaNome) {
		String sql = " SELECT /*+ INDEX(pessoa I_PESSOA_5) */ " +
				" 		DISTINCT ies.ID_INSTITUICAO_ENSINO, pessoa.NM_PESSOA, " +
				" 		ies.SG_INSTITUICAO_ENSINO, ies.CD_INSTITUICAO_CAPES" +
				" FROM ppg_gestao.minter_dinter minterdinter " +
				" JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON minterdinter.ID_INSTITUICAO_ENSINO = ies.ID_INSTITUICAO_ENSINO " +
				" JOIN CORPORATIVO.PESSOA pessoa ON ies.ID_INSTITUICAO_ENSINO = pessoa.ID_PESSOA " +
				" JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes on minterdinter.id_programa_instituicao_ensino = progIes.id_programa_instituicao_ensino " +
				" JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO periodo ON periodo.id_programa_ies_periodo = progIes.id_programa_ies_periodo " +
				" JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = progIes.ID_PROGRAMA" +
				" JOIN PPG_GESTAO.PROGRAMA_SITUACAO sitProg ON sitProg.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
				" WHERE sitProg.ID_TP_SITUACAO_PROGRAMA IN (1,2,3,5)" + 
				" 	AND (minterdinter.dt_fim > sysdate or minterdinter.dt_fim is null) " +
				"	AND ies.CS_SITUACAO_INSTITUICAO = ? " +
				"   AND pessoa.TP_PESSOA = ? " +
		        "   AND ( " + 
							SQLUtil.gerarLikeSemAcentos("pessoa.NM_PESSOA", "?") + " or " +
				            SQLUtil.gerarLikeSemAcentos("ies.SG_INSTITUICAO_ENSINO", "?") + " or " +
		                    SQLUtil.gerarLikeSemAcentos("ies.CD_INSTITUICAO_CAPES", "?") + " or " +
				"           ies.CD_INSTITUICAO_CAPES = ? " +
				"       ) " + 
				" AND (ies.CD_INSTITUICAO_CAPES IS NOT NULL)" +
				" AND (periodo.DH_FIM >= SYSDATE OR periodo.DH_FIM IS NULL) "+
				" ORDER BY pessoa.NM_PESSOA ";
	
	QueryRunner run = new QueryRunner(dataSource);
	
	ResultSetHandler<List<InstituicaoEnsino>> rsh = new AbstractListHandler<InstituicaoEnsino>() {
	
		@Override
		protected InstituicaoEnsino handleRow(ResultSet rs) throws SQLException {
			InstituicaoEnsino ies = new InstituicaoEnsino();

			ies.setId(rs.getLong("id_instituicao_ensino"));
			ies.setNmPessoa(rs.getString("nm_pessoa"));
			ies.setSgInstituicaoEnsino(rs.getString("sg_instituicao_ensino"));
			ies.setCdInstituicaoCapes(rs.getString("cd_instituicao_capes"));
			
			return ies;
		}
	};
	
	try {
		String queryStr = "%" + codigoSiglaNome.toUpperCase() + "%";
			return run.query(sql, rsh, "A", Pessoa.TIPO_IES, queryStr, queryStr, queryStr, queryStr);
	} catch (SQLException ex) {
		throw new RuntimeException(ex);
	}
	}
	
	public InstituicaoEnsino findByNome(String nomeIes) {
		String hql = "SELECT ies " + 
				" FROM InstituicaoEnsino ies "+
				" WHERE ies.nmPessoa = :nomeIes";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("nomeIes", nomeIes);
		
		InstituicaoEnsino ies = (InstituicaoEnsino) q.getSingleResult();
		
		return ies;
	}
	
	public List<InstituicaoEnsino> findBySiglaInstituicaoEnsino(List<String> siglas) {
		String sql = " SELECT ies.id_instituicao_ensino " +
				 	" FROM corporativo.instituicao_ensino ies " +
				 	" JOIN CORPORATIVO.PESSOA pessoa ON pessoa.id_pessoa = ies.id_instituicao_ensino " +
				 	" WHERE ies.cd_instituicao_capes is not null " +
				 	" AND pessoa.id_pais =  " + Pais.PAIS_BRASIL +
				 	" AND " + SQLUtil.gerarStringInAsString("UPPER(ies.sg_instituicao_ensino)", siglas);

		Query q = getEntityManager().createNativeQuery(sql);

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		List<InstituicaoEnsino> instituicoes = new ArrayList<>();
		
		for(Object obj : lista) {
			instituicoes.add(new InstituicaoEnsino(parseLong(obj)));
		}

		return instituicoes;
	}
	
	public InstituicaoEnsino findByIdOrCodigoCapes(long id, String codigo) {
		String sql = " SELECT " + 
					 "	ies.ID_INSTITUICAO_ENSINO, " + 
					 "	ies.CD_INSTITUICAO_CAPES, " + 
					 "	ies.CD_INSTITUICAO_ENSINO, " +
					 "	ies.SG_INSTITUICAO_ENSINO, " + 
					 "	pessoaIes.NM_PESSOA " + 
					 " FROM CORPORATIVO.INSTITUICAO_ENSINO ies " + 
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " + 
					 " WHERE 1 = 2 ";
		
		if (id > 0) {			
			sql += "	OR ies.ID_INSTITUICAO_ENSINO = :id ";
		}
		if (ValidatorUtil.isNotEmpty(codigo)) {			
			sql += "	OR ies.CD_INSTITUICAO_CAPES = :codigo ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (id > 0) {			
			q.setParameter("id", id);
		}
		if (ValidatorUtil.isNotEmpty(codigo)) {			
			q.setParameter("codigo", codigo);
		}
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			InstituicaoEnsino ies  = new InstituicaoEnsino();
			ies.setId(parseLong(obj[0]));
			ies.setCdInstituicaoCapes(parseString(obj[1]));
			ies.setCdInstituicaoEnsino(parseString(obj[2]));
			ies.setSgInstituicaoEnsino(parseString(obj[3]));
			ies.setNmPessoa(parseString(obj[4]));
			return ies;
		}catch (NoResultException | NonUniqueResultException e) {
			return null;
		}
	}
}