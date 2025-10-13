package br.gov.capes.discentelegado.dao;

import java.sql.SQLException;
import java.sql.Timestamp;

import org.apache.commons.dbutils.QueryRunner;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.negocio.AcessoPermitido;
import br.gov.capes.discentelegado.dominio.DiscenteLegado;
import br.gov.capes.discentelegado.dominio.DiscenteSituacaoLegado;
import br.gov.capes.discentelegado.dominio.PessoaBolsaLegado;

/**
 * Dao responsável por persistir os dados do discente legado no banco Postgres
 * 
 * @author Jusabe Samuel
 *
 */
public class DiscenteLegadoPersistDao extends GenericDiscenteLegadoDao {

	/**
	 * Salva ou atualiza o {@link DiscenteSituacaoLegado}
	 * 
	 * @param discente
	 * @throws DAOException
	 */
	@AcessoPermitido
	public void saveUpdateDiscenteLegado(DiscenteLegado discente) throws DAOException{
		
		try{	
			QueryRunner q = new QueryRunner(dataSourcePostgres);
			
			if(discente.getId() > 0){
				
				String sql = 	" UPDATE discente_legado.pess_discente SET " +
						 		" datamatricula = ?, estagio = ?, idprogramaies = ?, previsaoconclusao = ?, " +
								" nivel = ?, tipocurso = ?, vinculoempregaticio = ?, idrelacionamento = ?, dataultalteracao = ?, usuarioultalteracao = ? " +
								" WHERE iddiscente = ? ";
				
				q.update(sql, 	new Timestamp(discente.getDataMatricula().getTime()), 
								discente.getEstagio(), 
								discente.getIdPrograma(), 
								discente.getPrevisaoConclusao(), 
								discente.getNivel(), 
								discente.getTipoCurso(),
								discente.getVinculoEmpregaticio(), 
								discente.getIdRelacionamento(), 
								new Timestamp(discente.getDhUltimaAlteracao().getTime()), 
								discente.getDsUsuarioUltimaAlteracao(), 
								discente.getId());
			
			}else{

				String sqlSequence = "SELECT NEXTVAL('discente_legado.sq_discente')";
				
				Object[] idDiscenteSequence =  q.query(con, sqlSequence, resultSetObject);
				discente.setId(((Long) idDiscenteSequence[0]).longValue());
				
				String sql = 	" INSERT INTO discente_legado.pess_discente " +
						 		"(iddiscente, datamatricula, estagio, idprogramaies, previsaoconclusao, " +
								" nivel, tipocurso, vinculoempregaticio, idrelacionamento, dataultalteracao, usuarioultalteracao) " +
								" VALUES (?,?,?,?,?,?,?,?,?,?,?) ";
				
				
				q.update(sql, 	discente.getId(), 
								new Timestamp(discente.getDataMatricula().getTime()),
								discente.getEstagio(), 
								discente.getIdPrograma(), 
								discente.getPrevisaoConclusao(), 
								discente.getNivel(), 
								discente.getTipoCurso(),
								discente.getVinculoEmpregaticio(), 
								discente.getIdRelacionamento(), 
								new Timestamp(discente.getDhUltimaAlteracao().getTime()), 
								discente.getDsUsuarioUltimaAlteracao());
					
			}
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}

	/**
	 * Salva ou atualiza uma situação no {@link DiscenteSituacaoLegado}
	 * 
	 * @param situacao
	 * @throws DAOException
	 */
	@AcessoPermitido
	public void saveSituacaoLegado(DiscenteSituacaoLegado situacao) throws DAOException {
		try{	
			
			if(situacao.getId() == 0){
				
				QueryRunner q = new QueryRunner(dataSourcePostgres);
				
				String sqlSequence = "SELECT NEXTVAL('discente_legado.sq_pess_situacao_discente')";
				
				Object[] idSituacaoSequence =  q.query(con, sqlSequence, resultSetObject);
				situacao.setId(((Long)idSituacaoSequence[0]).longValue());
				
				String sql = 	" INSERT INTO discente_legado.pess_situacao_discente " +
						" (idsituacaodiscente, iddiscente, situacao, datasituacao, dataultalteracao, usuarioultalteracao, evidenciaalteracao) " +
						" VALUES (?,?,?,?,?,?,?) ";
				
				
				q.update(sql, 	situacao.getId(), 
						situacao.getIdDiscente(), 
						situacao.getSituacao(), 
						new Timestamp(situacao.getDhUltimaAlteracao().getTime()), 
						new Timestamp(situacao.getDhUltimaAlteracao().getTime()), 
						situacao.getDsUsuarioUltimaAlteracao(), 
						situacao.getEvidenciaAlteracao());
			}
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Atualiza a data de matricula do {@link DiscenteLegado}
	 * 
	 * @param discente
	 * @throws DAOException 
	 */
	@AcessoPermitido
	public void updateMatricula(DiscenteLegado discente) throws DAOException{
		
		try{	
			QueryRunner q = new QueryRunner(dataSourcePostgres);
			
			if(discente.getId() > 0){
				
				String sql = 	" UPDATE discente_legado.pess_discente SET " +
						 		" datamatricula = ?, dataultalteracao = ?, usuarioultalteracao = ? " +
								" WHERE iddiscente = ? ";
				
				q.update(sql, 	new Timestamp(discente.getDataMatricula().getTime()), 
								new Timestamp(discente.getDhUltimaAlteracao().getTime()), 
								discente.getDsUsuarioUltimaAlteracao(), 
								discente.getId());
			
			}
		} catch (SQLException e) {
			throw new DAOException(e);
		}
		
	}
	
	/**
	 * Salva ou atualiza uma bolsa no banco legado
	 * 
	 * @param discente
	 * @throws DAOException
	 */
	@AcessoPermitido
	public void saveUpdateBolsa(PessoaBolsaLegado bolsa) throws DAOException{
		
		try{	
			QueryRunner q = new QueryRunner(dataSourcePostgres);
			
			if(bolsa.getId() > 0){
				
				String sql = 	" UPDATE sac_legado.pess_bolsa SET iniciobolsa = ?, fimbolsa = ?, " +
								" datasituacao = ?, situacao = ?, idrelacionamento = ?, idinstituicaoensino = ?, " +
								" dataultalteracao = ?, usuarioultalteracao = ? " +
								" WHERE idbolsa = ? ";
				
				q.update(sql, 	new Timestamp(bolsa.getInicioBolsa().getTime()), 
								new Timestamp(bolsa.getFimBolsa().getTime()),
								new Timestamp(bolsa.getDataSituacao().getTime()),
								bolsa.getSituacao(),
								bolsa.getRelacionamento().getId(),
								bolsa.getInstituicaoEnsino().getId(),
								new Timestamp(bolsa.getDataUltAlteracao().getTime()),
								bolsa.getUsuarioUltAlteracao(),
								bolsa.getId());
			
			}else{

				String sqlSequence = "SELECT NEXTVAL('sac_legado.sq_pess_bolsa')";
				
				Object[] idBolsaSequence =  q.query(con, sqlSequence, resultSetObject);
				bolsa.setId(((Long) idBolsaSequence[0]).longValue());
				
				String sql = 	" INSERT INTO sac_legado.pess_bolsa " +
						 		"(idbolsa, iniciobolsa, fimbolsa, datasituacao, situacao, idbeneficiado, idnivelbolsa, " +
								" idprogramaies, idrelacionamento, idinstituicaoensino, dataultalteracao, usuarioultalteracao) " +
								" VALUES (?,?,?,?,?,?,?,?,?,?,?,?) ";
				
				
				q.update(sql, 	bolsa.getId(), 
								new Timestamp(bolsa.getInicioBolsa().getTime()), 
								new Timestamp(bolsa.getFimBolsa().getTime()),
								new Timestamp(bolsa.getDataSituacao().getTime()),
								bolsa.getSituacao(),
								bolsa.getIdBeneficiado(),
								bolsa.getIdNivelBolsa(),
								bolsa.getPrograma(),
								bolsa.getRelacionamento().getId(),
								bolsa.getInstituicaoEnsino().getId(),
								new Timestamp(bolsa.getDataUltAlteracao().getTime()),
								bolsa.getUsuarioUltAlteracao());
					
			}
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Responsável por remover uma bolsa
	 * 
	 * @param idBolsa
	 */
	public void removerBolsa(long idBolsa) throws DAOException{
		try{
			QueryRunner q = new QueryRunner(dataSourcePostgres);
			
			String sql = 	" DELETE FROM sac_legado.pess_bolsa " +
							" WHERE idbolsa = ? " +
							" AND idprogramacapes IS NULL ";
			
			q.update(sql, 	idBolsa);
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}

	/**
	 * Remove as situações de uma bolsa
	 * @param idBolsa
	 * @throws DAOException 
	 */
	public void removerSituacoesBolsa(long idBolsa) throws DAOException {
		try{
			QueryRunner q = new QueryRunner(dataSourcePostgres);
			
			String sql = 	" DELETE FROM sac_legado.sac_situacao_bolsa situacao " +
							" WHERE situacao.idbolsa IN ( " +
							"	SELECT bolsa.idbolsa " +
							"	FROM sac_legado.pess_bolsa bolsa " +
							"	WHERE bolsa.idbolsa = ? " +
							"	AND bolsa.idprogramacapes IS NULL " +
							" ) ";
			
			q.update(sql, 	idBolsa);
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Responsável por remover uma situação
	 * 
	 * @param idSituacao
	 */
	public void removerSituacao(long idSituacao) throws DAOException{
		try{
			QueryRunner q = new QueryRunner(dataSourcePostgres);
			
			String sql = 	" DELETE FROM DISCENTE_LEGADO.PESS_SITUACAO_DISCENTE " +
							" WHERE idsituacaodiscente = ? ";
			
			q.update(sql, 	idSituacao);
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
}
