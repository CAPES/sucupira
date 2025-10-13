package br.gov.capes.discentelegado.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.dbutils.QueryRunner;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.discentelegado.dominio.DiscenteLegado;
import br.gov.capes.discentelegado.dominio.DiscenteSituacaoLegado;
import br.gov.capes.discentelegado.dominio.PessoaBolsaLegado;

/**
 * Dao responsável por consultar os dados do discente legado no banco Postgres
 * 
 * @author Jusabe Samuel
 *
 */
@SuppressWarnings("serial")
public class DiscenteLegadoDao extends GenericDiscenteLegadoDao{
	
	/**
	 * Retorna a PessBolsa diferente de cancelada baseada no {@link DiscenteLegado}
	 * 
	 * @return
	 * @throws DAOException
	 */
	public PessoaBolsaLegado findBolsaNaoCanceladaByDiscente(long idDiscenteLegado) throws DAOException{
		try {
			QueryRunner q = new QueryRunner(dataSourcePostgres);
			
			String sql = 	" SELECT A.idbolsa, A.situacao, A.iniciobolsa, A.fimbolsa,  " +
							" prog_capes.nm_programa_capes, prog_capes.sg_programa_capes, ies.sg_instituicao_ensino, " + 
							" A.idbeneficiado, A.idrelacionamento " +
							" FROM sac_legado.sac_bolsa A1   " +
							" JOIN sac_legado.pess_bolsa A ON A.idbolsa = A1.idbolsacapes " +  
							" LEFT JOIN corporativo.programa_capes prog_capes ON A.idprogramacapes = prog_capes.id_programa_capes " +  
							" LEFT JOIN corporativo.instituicao_ensino ies ON A.idinstituicaoensino = ies.id_instituicao_ensino   " +
							" WHERE A.idbeneficiado = ? " +
							" AND A.situacao <> ? " ;
			
			Object[] obj = q.query(con, sql, resultSetObject, idDiscenteLegado, PessoaBolsaLegado.CANCELADA);
			
			if(obj != null){
				int i = 0;
				
				PessoaBolsaLegado bolsa = new PessoaBolsaLegado();
				
				bolsa.setId(((BigDecimal)obj[i++]).intValue());
				bolsa.setSituacao(((String)obj[i++]).charAt(0));
				bolsa.setInicioBolsa((Date)obj[i++]);
				bolsa.setFimBolsa((Date)obj[i++]);
				bolsa.setNmProgramCapes((String)obj[i++]);
				bolsa.setSgProgramCapes((String)obj[i++]);
				bolsa.setSgIes((String)obj[i++]);
				bolsa.setIdBeneficiado(obj[i++]!=null ? ((BigDecimal)obj[i-1]).intValue() : 0);
				bolsa.setRelacionamento(new RelacionamentoPessoa(((Integer)obj[i++]).intValue()));
				
				return bolsa;
			}
			
			return null;
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Retorna as bolsas declaratorias associadas ao discente
	 * 
	 * @param idDiscenteLegado
	 * @return
	 * @throws DAOException
	 */
	public List<PessoaBolsaLegado> findBolsasDeclaratorias(long idDiscenteLegado, boolean inSituacao, Character situacao) throws DAOException{
		try {
			QueryRunner q = new QueryRunner(dataSourcePostgres);
			
			String sql = 	" SELECT DISTINCT bolsa.idbolsa, bolsa.situacao, bolsa.datasituacao, bolsa.iniciobolsa, bolsa.fimbolsa, " +
							" ies.sg_instituicao_ensino, bolsa.idbeneficiado, bolsa.idprogramaies, bolsa.idinstituicaoensino, bolsa.idrelacionamento, " +
							" super.id_papel_pessoa, pess_financiador.id_pessoa as id_pess_financiador, " +
							" pess_financiador.nm_pessoa as nm_financiador, ir.id_tipo_identificador, ir.ds_identificador_registrado " +
							
							" FROM sac_legado.pess_bolsa bolsa " +
							" JOIN corporativo.relacionamento_pessoa rel ON bolsa.idrelacionamento = rel.id_relacionamento " +
							" LEFT JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = bolsa.idinstituicaoensino " +
							
							//SuperPapel
							" JOIN corporativo.papel_pessoa super ON super.id_papel_pessoa = rel.id_super_papel " +
							" JOIN corporativo.pessoa pess_financiador ON pess_financiador.id_pessoa = super.id_pessoa " +
							" JOIN corporativo.identificador_registrado ir ON ir.id_pessoa = pess_financiador.id_pessoa" +
							
							//SubPapel
							" JOIN corporativo.papel_pessoa sub ON sub.id_papel_pessoa = rel.id_sub_papel " +
							" JOIN corporativo.pessoa pess_discente ON pess_discente.id_pessoa = sub.id_pessoa " +
							
							" WHERE bolsa.idbeneficiado = ? " + 
							" AND bolsa.idprogramacapes IS NULL " +
							" AND ir.id_tipo_identificador IN " + SQLUtil.gerarStringIn(TipoIdentificadorRegistrado.CNPJ, 
																						TipoIdentificadorRegistrado.CPF, 
																						TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL, 
																						TipoIdentificadorRegistrado.PASSAPORTE);
			
			if(situacao != null)
				sql += " AND bolsa.situacao "+(inSituacao ? "=" : "<>")+" ? ";
			
			List<PessoaBolsaLegado> bolsas = new ArrayList<PessoaBolsaLegado>();
			List<Object[]> lista = null;
			
			if(situacao != null)
				lista = q.query(con, sql, resultSetList, idDiscenteLegado, situacao);
			else
				lista = q.query(con, sql, resultSetList, idDiscenteLegado);
			
			for(Object[] obj : lista){
				int i = 0;
				
				PessoaBolsaLegado p = new PessoaBolsaLegado();
				
				p.setId(((BigDecimal)obj[i++]).intValue());
				p.setSituacao(((String)obj[i++]).charAt(0));
				p.setDataSituacao((Date)obj[i++]);
				p.setInicioBolsa((Date)obj[i++]);
				p.setFimBolsa((Date)obj[i++]);
				p.setSgIes((String)obj[i++]);
				p.setIdBeneficiado(((BigDecimal)obj[i++]).intValue());
				
				if(obj[i] != null)
					p.setPrograma(((Integer)obj[i++]).longValue());
				else
					i++;
				
				p.setInstituicaoEnsino(new InstituicaoEnsino(((BigDecimal)obj[i++]).longValue()));
				
				p.setRelacionamento(new RelacionamentoPessoa(((Integer)obj[i++]).intValue()));
				p.getRelacionamento().setSuperPapel(new PapelPessoa(((Integer)obj[i++]).intValue()));
				
				p.getRelacionamento().getSuperPapel().setPessoa(new PessoaFisica());
				p.getRelacionamento().getSuperPapel().getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
				
				p.getRelacionamento().getSuperPapel().getPessoa().setId(((Integer)obj[i++]).intValue());
				p.getRelacionamento().getSuperPapel().getPessoa().setNmPessoa((String)obj[i++]);
				p.getRelacionamento().getSuperPapel().getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(((Integer)obj[i++]).intValue()));
				p.getRelacionamento().getSuperPapel().getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[i++]);
				
				p.setDeclaratoria(true);
				
				bolsas.add(p);
			}
			
			return bolsas;
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Retorna as {@link PessoaBolsaLegado} de um discente baseado no seu ID e situação
	 * 
	 * @param idDiscenteLegado
	 * @param inSituacao
	 * @param situacao
	 * @return
	 * @throws DAOException
	 */
	public List<PessoaBolsaLegado> findBolsasDiscenteLegadoSituacao(long idDiscenteLegado, boolean inSituacao, Character situacao) throws DAOException{
		try {
			QueryRunner q = new QueryRunner(dataSourcePostgres);
			
			String sql = 	" SELECT A.idbolsa, A.situacao, A.iniciobolsa, A.fimbolsa, " +
							" A.idprogramacapes, f.nm_programa_capes, F.sg_programa_capes, G.sg_instituicao_ensino, " +
							" A.idbeneficiado, A.idrelacionamento, E.nm_pessoa, D.nr_cpf " +
							" FROM sac_legado.sac_bolsa A1 " +
							" LEFT JOIN sac_legado.pess_bolsa A ON A.idbolsa = A1.idbolsacapes " +
							" LEFT JOIN corporativo.relacionamento_pessoa B ON A.idrelacionamento = B.id_relacionamento " +
							" LEFT JOIN corporativo.papel_pessoa C ON B.id_sub_papel = C.id_papel_pessoa " +
							" LEFT JOIN corporativo.pessoa_fisica D ON C.id_pessoa = D.id_pessoa_fisica " +
							" LEFT JOIN corporativo.pessoa E ON D.id_pessoa_fisica = E.id_pessoa " +
							" LEFT JOIN corporativo.programa_capes F ON A.idprogramacapes = F.id_programa_capes " +
							" LEFT JOIN corporativo.instituicao_ensino G ON A.idinstituicaoensino = G.id_instituicao_ensino " +
							" WHERE A.idbeneficiado = ? " ;
			
			if(situacao != null)
				sql += " AND A.situacao "+(inSituacao ? "=" : "<>")+" ? ";
			
			List<PessoaBolsaLegado> bolsas = new ArrayList<PessoaBolsaLegado>();
			List<Object[]> lista = null;
			
			if(situacao != null)
				lista = q.query(con, sql, resultSetList, idDiscenteLegado, situacao);
			else
				lista = q.query(con, sql, resultSetList, idDiscenteLegado);
			
			for(Object[] obj : lista){
				int i = 0;
				
				PessoaBolsaLegado p = new PessoaBolsaLegado();
				
				p.setId(((BigDecimal)obj[i++]).intValue());
				p.setSituacao(((String)obj[i++]).charAt(0));
				p.setInicioBolsa((Date)obj[i++]);
				p.setFimBolsa((Date)obj[i++]);
				p.setIdProgramaCapes(obj[i++]!=null ? ((Integer)obj[i-1]).intValue() : 0);
				p.setNmProgramCapes((String)obj[i++]);
				p.setSgProgramCapes((String)obj[i++]);
				p.setSgIes((String)obj[i++]);
				p.setIdBeneficiado(obj[i++]!=null ? ((BigDecimal)obj[i-1]).intValue() : 0);
				p.setRelacionamento(new RelacionamentoPessoa(((Integer)obj[i++]).intValue()));
				p.setDeclaratoria(false);
				
				bolsas.add(p);
			}
			
			return bolsas;
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Retorna as {@link PessoaBolsaLegado} de um discente baseado no seu ID e ano
	 * 
	 * @param idsPessoas
	 * @param idsIes
	 * @param ano
	 * @return
	 * @throws DAOException
	 */
	public HashMap<Long, List<PessoaBolsaLegado>> findBolsasByPessoaAno(Collection<Long> idsIes, Collection<Long> idsPessoas, int ano) throws DAOException{
		try {
			QueryRunner q = new QueryRunner(dataSourcePostgres);
			
			String sql = 	" SELECT DISTINCT bolsa.idbolsa, bolsa.situacao, bolsa.iniciobolsa, bolsa.fimbolsa, bolsa.idnivelbolsa, " +  
							" prog_capes.id_programa_capes, prog_capes.nm_programa_capes, prog_capes.sg_programa_capes,  " +
							" ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pess_ies.nm_pessoa as nm_pessoa_ies, " +
							" super.id_papel_pessoa as id_financiador, " +
							" pess_fin.id_pessoa as id_pess_fin, pess_fin.nm_pessoa as nm_pess_fin, " +
							" ir.id_tipo_identificador, ir.ds_identificador_registrado, " +
							" pessoa_dis.id_pessoa, pessoa_dis.nm_pessoa " +

							" FROM sac_legado.pess_bolsa bolsa  " +
							" JOIN corporativo.relacionamento_pessoa rel 		ON bolsa.idrelacionamento = rel.id_relacionamento " +
							" LEFT JOIN corporativo.programa_capes prog_capes 	ON bolsa.idprogramacapes = prog_capes.id_programa_capes " + 
						
						//Financiador
							" JOIN corporativo.papel_pessoa super 				ON super.id_papel_pessoa = rel.id_super_papel " +
							" JOIN corporativo.pessoa pess_fin 					ON pess_fin.id_pessoa = super.id_pessoa " +
							" JOIN corporativo.identificador_registrado ir 		ON ir.id_pessoa = pess_fin.id_pessoa " +
						
						//Pessoa Bolsista
							" JOIN corporativo.papel_pessoa sub					ON rel.id_sub_papel = sub.id_papel_pessoa   " +
							" JOIN corporativo.pessoa pessoa_dis 				ON sub.id_pessoa = pessoa_dis.id_pessoa " +  
						
						//Instituicao Ensino
							" LEFT JOIN corporativo.instituicao_ensino ies 		ON bolsa.idinstituicaoensino = ies.id_instituicao_ensino " +
							" LEFT JOIN corporativo.pessoa pess_ies 			ON pess_ies.id_pessoa = ies.id_instituicao_ensino " +
							
							" WHERE 1=1 " +
							" AND " + SQLUtil.gerarStringIn("ies.id_instituicao_ensino", idsIes) +
							" AND " + SQLUtil.gerarStringIn("pessoa_dis.id_pessoa", idsPessoas) + 
							" AND " + SQLUtil.gerarStringIn("bolsa.idnivelbolsa", 	PessoaBolsaLegado.NIVEL_MESTRADO, 
																					PessoaBolsaLegado.NIVEL_MESTRADO_PROF, 
																					PessoaBolsaLegado.NIVEL_DOUTORADO) + 
							" AND " + SQLUtil.gerarStringIn("ir.id_tipo_identificador",  TipoIdentificadorRegistrado.CNPJ, 
																						 TipoIdentificadorRegistrado.CPF, 
																						 TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL, 
																						 TipoIdentificadorRegistrado.PASSAPORTE);
			
			if(ano > 0)
				sql += " AND (EXTRACT(YEAR FROM bolsa.iniciobolsa) <= ? AND EXTRACT(YEAR FROM bolsa.fimbolsa) >= ?) ";
			
			HashMap<Long, List<PessoaBolsaLegado>> mapa = new HashMap<Long, List<PessoaBolsaLegado>>();
			
			List<Object[]> lista = null;
			
			if(ano > 0)
				lista = q.query(con, sql, resultSetList, ano, ano);
			else
				lista = q.query(con, sql, resultSetList);
			
			for(Object[] obj : lista){
				int i = 0;
				
				PessoaBolsaLegado p = new PessoaBolsaLegado();
				p.setInstituicaoEnsino(new InstituicaoEnsino());
				p.setRelacionamento(new RelacionamentoPessoa());
				p.getRelacionamento().setSuperPapel(new PapelPessoa());
				p.getRelacionamento().getSuperPapel().setPessoa(new PessoaFisica());
				p.getRelacionamento().getSuperPapel().getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
				p.getRelacionamento().setSubPapel(new PapelPessoa());
				p.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
				
				p.setId(((BigDecimal)obj[i++]).intValue());
				p.setSituacao(((String)obj[i++]).charAt(0));
				p.setInicioBolsa((Date)obj[i++]);
				p.setFimBolsa((Date)obj[i++]);
				p.setIdNivelBolsa(((BigDecimal)obj[i++]).longValue());
				
				Integer idProgramaCapes = (Integer)obj[i++];
				p.setIdProgramaCapes(idProgramaCapes != null ? idProgramaCapes.intValue() : 0);
				p.setNmProgramCapes((String)obj[i++]);
				p.setSgProgramCapes((String)obj[i++]);
				
				p.setDeclaratoria(p.getIdProgramaCapes() > 0);
				
				p.getInstituicaoEnsino().setId(((Integer)obj[i++]).intValue());
				p.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
				p.getInstituicaoEnsino().setNmPessoa((String)obj[i++]);
				
				p.getRelacionamento().getSuperPapel().setId(((Integer)obj[i++]).intValue());
				p.getRelacionamento().getSuperPapel().getPessoa().setId(((Integer)obj[i++]).intValue());
				p.getRelacionamento().getSuperPapel().getPessoa().setNmPessoa((String)obj[i++]);
				p.getRelacionamento().getSuperPapel().getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(((Integer)obj[i++]).intValue()));
				p.getRelacionamento().getSuperPapel().getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[i++]);
				
				p.getRelacionamento().getPessoa().setId(((Integer)obj[i++]).intValue());
				p.getRelacionamento().getPessoa().setNmPessoa((String)obj[i++]);
				
				if(!mapa.containsKey(p.getRelacionamento().getPessoa().getId()))
					mapa.put(p.getRelacionamento().getPessoa().getId(), new ArrayList<PessoaBolsaLegado>());
				
				if(!mapa.get(p.getRelacionamento().getPessoa().getId()).contains(p))
					mapa.get(p.getRelacionamento().getPessoa().getId()).add(p);
			}
			
			return mapa;
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Retorna as {@link PessoaBolsaLegado} de um discente baseado no seu ID e ano
	 * 
	 * @param listaIdDiscenteLegado
	 * @param ano
	 * @return
	 * @throws DAOException
	 */
	public Map<Long, List<PessoaBolsaLegado>> findBolsasByDiscenteLegadoAno(Collection<Long> listaIdDiscenteLegado, int ano) throws DAOException{
		try {
			QueryRunner q = new QueryRunner(dataSourcePostgres);
			
			String sql = 	" SELECT DISTINCT bolsa.idbolsa, bolsa.situacao, bolsa.iniciobolsa, bolsa.fimbolsa, " +
							" COALESCE(programa_capes.id_programa_capes, 0), COALESCE(programa_capes.nm_programa_capes, ''), " +
							" COALESCE(programa_capes.sg_programa_capes, ''), " +
							
							" ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pess_ies.nm_pessoa, " +
							
							" bolsa.idbeneficiado, super.id_papel_pessoa, pess_financiador.id_pessoa as id_pess_financiador, " +
							" pess_financiador.nm_pessoa as nm_financiador, ir.id_tipo_identificador, tipo_identificador.ds_tipo_identificador, " +
							" ir.ds_identificador_registrado " +
							
							" FROM sac_legado.pess_bolsa bolsa " +
							
							//IES e Programa CAPES
							" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = bolsa.idinstituicaoensino " +
							" JOIN corporativo.pessoa pess_ies ON pess_ies.id_pessoa = ies.id_instituicao_ensino " +
							" LEFT JOIN corporativo.programa_capes programa_capes ON bolsa.idprogramacapes = programa_capes.id_programa_capes " +
							
							//Relacionamento do Financiador (super) com o discente (sub)
							" JOIN corporativo.relacionamento_pessoa rel ON bolsa.idrelacionamento = rel.id_relacionamento " +
							" JOIN corporativo.papel_pessoa super ON super.id_papel_pessoa = rel.id_super_papel " +
							" JOIN corporativo.pessoa pess_financiador ON pess_financiador.id_pessoa = super.id_pessoa " +
							" JOIN corporativo.identificador_registrado ir ON ir.id_pessoa = pess_financiador.id_pessoa " +
							" JOIN corporativo.tipo_identificador_registrado tipo_identificador ON tipo_identificador.id_tipo_identificador = ir.id_tipo_identificador " +
							
							" WHERE (1=1) " +
							(ano > 0 ? " AND (EXTRACT(YEAR FROM bolsa.iniciobolsa) <= ? AND EXTRACT(YEAR FROM bolsa.fimbolsa) >= ?) " : "") +
							" AND " +  SQLUtil.gerarStringIn("bolsa.idbeneficiado", listaIdDiscenteLegado) + " " +
							" AND ir.id_tipo_identificador IN " + SQLUtil.gerarStringIn(TipoIdentificadorRegistrado.CNPJ, 
																						TipoIdentificadorRegistrado.CPF, 
																						TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL, 
																						TipoIdentificadorRegistrado.PASSAPORTE);
			Map<Long, List<PessoaBolsaLegado>> mapa = new HashMap<Long, List<PessoaBolsaLegado>>();
			
			List<Object[]> lista = null;
			
			if(ano > 0)
				lista = q.query(con, sql, resultSetList, ano, ano);
			else
				lista = q.query(con, sql, resultSetList);
			
			for(Object[] obj : lista){
				int i = 0;
				
				PessoaBolsaLegado p = new PessoaBolsaLegado();
				p.setInstituicaoEnsino(new InstituicaoEnsino());
				p.setRelacionamento(new RelacionamentoPessoa());
				p.getRelacionamento().setSuperPapel(new PapelPessoa());
				p.getRelacionamento().getSuperPapel().setPessoa(new PessoaFisica());
				p.getRelacionamento().getSuperPapel().getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
				
				p.setId(((BigDecimal)obj[i++]).intValue());
				p.setSituacao(((String)obj[i++]).charAt(0));
				p.setInicioBolsa((Date)obj[i++]);
				p.setFimBolsa((Date)obj[i++]);
				
				p.setIdProgramaCapes(((Integer)obj[i++]).intValue());
				p.setNmProgramCapes((String)obj[i++]);
				p.setSgProgramCapes((String)obj[i++]);
				
				p.setDeclaratoria(p.getIdProgramaCapes() > 0);
				
				p.getInstituicaoEnsino().setId(((Integer)obj[i++]).intValue());
				p.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
				p.getInstituicaoEnsino().setNmPessoa((String)obj[i++]);
				
				p.setIdBeneficiado(((BigDecimal)obj[i++]).intValue());
				
				p.getRelacionamento().getSuperPapel().setId(((Integer)obj[i++]).intValue());
				p.getRelacionamento().getSuperPapel().getPessoa().setId(((Integer)obj[i++]).intValue());
				p.getRelacionamento().getSuperPapel().getPessoa().setNmPessoa((String)obj[i++]);
				p.getRelacionamento().getSuperPapel().getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(((Integer)obj[i++]).intValue()));
				p.getRelacionamento().getSuperPapel().getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setDsTipoIdentificador((String)obj[i++]);
				p.getRelacionamento().getSuperPapel().getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[i++]);
				
				if(!mapa.containsKey(p.getIdBeneficiado()))
					mapa.put(p.getIdBeneficiado(), new ArrayList<PessoaBolsaLegado>());
				
				boolean existe = false;
				for(PessoaBolsaLegado b : mapa.get(p.getIdBeneficiado())){
					
					if(b.getId() == p.getId()){
						existe = true;
						break;
					}
				}
				
				if(!existe)
					mapa.get(p.getIdBeneficiado()).add(p);
			}
			
			return mapa;
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Responsável por preencher o tempo de utilização da {@link PessoaBolsaLegado}, 
	 * juntamente com a data da ultima utilização
	 * 
	 * 
	 * @param bolsa
	 * @throws DAOException
	 */
	public void findTempoDataUtilizacao(PessoaBolsaLegado bolsa) throws DAOException {

		try {
			QueryRunner q = new QueryRunner(dataSourcePostgres);
			
			String sql = 	" SELECT COUNT(DISTINCT idhistoricopagamento) as tempo_utilizado, max(anomesbase) as ultimo_recebimento "+
							" FROM sac_legado.pag_historico_pagamento "+ 
							" WHERE idbolsacapes = ? ";
			
			Object[] obj = q.query(con, sql, resultSetObject, bolsa.getId());
			
			if(obj != null){
				
				bolsa.setTempoUtilizadoMeses(((Long) obj[0]).intValue());
				bolsa.setFimBolsa((Date) obj[1]);
			}else{
				
				bolsa.setTempoUtilizadoMeses(0);
				bolsa.setFimBolsa(null);
			}
			
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Método que verifica se o SAC País está fechado
	 * 
	 * @param cpf
	 * @param idNivelBolsa
	 * @param idsProgramaCapes
	 * @return
	 * @throws DAOException
	 */
	public boolean isSacPaisFechado(String cpf, long idNivelBolsa, List<Long> idsProgramaCapes) throws DAOException{
		try {
			QueryRunner q = new QueryRunner(dataSourcePostgres);
			
			String sql =	" SELECT K.folhaaberta, A.situacao " +
							" FROM sac_legado.sac_bolsa A1  " +
							" LEFT JOIN sac_legado.pess_bolsa A ON A.idbolsa = A1.idbolsacapes " +
							" LEFT JOIN corporativo.relacionamento_pessoa B ON A.idrelacionamento = B.id_relacionamento " +
							" LEFT JOIN corporativo.papel_pessoa C ON B.id_sub_papel = C.id_papel_pessoa " +
							" LEFT JOIN corporativo.pessoa_fisica D ON C.id_pessoa = D.id_pessoa_fisica " +
							" LEFT JOIN corporativo.pessoa E ON D.id_pessoa_fisica = E.id_pessoa " +
							" LEFT JOIN corporativo.programa_capes F ON A.idprogramacapes = F.id_programa_capes " +
							" LEFT JOIN corporativo.instituicao_ensino G ON A.idinstituicaoensino = G.id_instituicao_ensino " +
							" LEFT JOIN sac_legado.conc_item_concessao H ON A1.iditemconcessao = H.iditemconcessao " +
							" LEFT JOIN sac_legado.conc_periodo_concessao I ON H.idperiodoconcessao = I.idperiodoconcessao " +
							" LEFT JOIN sac_legado.conc_processo_concessao J ON I.idprocesso = J.idprocesso " +
							" LEFT JOIN sac_legado.pag_controle_folha K ON J.idprocesso = K.idprocessoconcessao " +
							" WHERE D.nr_cpf = ? " +
							" AND K.folhaaberta = ? " +
							" AND A.situacao <> ? " + 
							" AND A.idnivelbolsa = ? " +
							" AND " + SQLUtil.gerarStringIn("A.idprogramaies", idsProgramaCapes);
		
			List<Object[]> obj=  q.query(con, sql, resultSetList, cpf, PessoaBolsaLegado.FOLHA_ABERTA, PessoaBolsaLegado.CANCELADA, idNivelBolsa);
			
			return (!obj.isEmpty());
			
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Método que verifica se o SAC está fechado conforme o gatilho sac_legado.fc_pess_bolsa_u() existente na base do postgres. 
	 * 
	 * @param cpf
	 * @param idNivelBolsa
	 * @param idsProgramaCapes
	 * @return
	 * @throws DAOException
	 */
	public boolean isSacFechado(long idBolsaCapes) throws DAOException{
		try {
			QueryRunner q = new QueryRunner(dataSourcePostgres);
			
			String sql = " select pcf.folhaaberta " +
			             " from sac_legado.sac_bolsa sacb " +
					     " inner join sac_legado.conc_item_concessao cic ON sacb.iditemconcessao = cic.iditemconcessao " + 
			             " inner join sac_legado.conc_periodo_concessao cpc ON  cic.idperiodoconcessao = cpc.idperiodoconcessao " +
					     " inner join sac_legado.pag_controle_folha pcf ON  cpc.idprocesso = pcf.idprocessoconcessao" +
					     " where sacb.idbolsacapes  = ? " +
					     " and pcf.folhaaberta = ?";
		
			List<Object[]> obj=  q.query(con, sql, resultSetList, idBolsaCapes, PessoaBolsaLegado.FOLHA_ABERTA);
			
			return (!obj.isEmpty());
			
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Retorna a situação do {@link DiscenteSituacaoLegado}. Baseado no discente
	 * 
	 * @param idDiscenteLegado
	 * @return
	 * @throws DAOException
	 */
	public DiscenteSituacaoLegado findSituacaoAtualByDiscente(long idDiscenteLegado) throws DAOException{
		try {
			QueryRunner q = new QueryRunner(dataSourcePostgres);
			
			String sql = 	" SELECT situacao.idsituacaodiscente, situacao.situacao, situacao.datasituacao, " +
							" situacao.evidenciaalteracao as evidencia_situacao " +
							" FROM discente_legado.pess_situacao_discente situacao " + 
							" WHERE situacao.iddiscente = ? " +
							" ORDER BY situacao.idsituacaodiscente DESC " +
							" LIMIT 1 ";

			
			List<Object[]> lista =  q.query(con, sql, resultSetList, idDiscenteLegado);
			
			for(Object[] obj : lista){
				int i = 0;
				
				DiscenteSituacaoLegado dsl = new DiscenteSituacaoLegado();
				
				dsl.setId(((Integer)obj[i++]).intValue());
				dsl.setIdDiscente(idDiscenteLegado);
				dsl.setSituacao(((String)obj[i++]).charAt(0));
				dsl.setDataSituacao((Date)obj[i++]);
				dsl.setEvidenciaAlteracao((String)obj[i++]);
					
				return dsl;
			}
			
			return null;
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Retorna as bolsas que não estão contidas nas declaratórias, nem as bolsas normais
	 * 
	 * @param idPessa
	 * @param idIes
	 * @param bolsas
	 * @param bolsasDeclaratorias
	 * @return
	 * @throws DAOException 
	 */
	public List<PessoaBolsaLegado> findBolsasDiversas(long idPessoa, long idNivel, long idIes, List<PessoaBolsaLegado> bolsasNormais, List<PessoaBolsaLegado> bolsasDeclaratorias) throws DAOException {

		try {
			QueryRunner q = new QueryRunner(dataSourcePostgres);
			
			String sql = 	" SELECT pess_bolsa.idbolsa, pess_bolsa.situacao, pess_bolsa.iniciobolsa, pess_bolsa.fimbolsa, " +
							" pess_bolsa.idprogramacapes, f.nm_programa_capes, F.sg_programa_capes, G.sg_instituicao_ensino, " +
							" pess_bolsa.idbeneficiado, pess_bolsa.idrelacionamento, E.nm_pessoa " +
							" FROM sac_legado.sac_bolsa sac_bolsa " +
							" LEFT JOIN sac_legado.pess_bolsa pess_bolsa ON pess_bolsa.idbolsa = sac_bolsa.idbolsacapes " +
							" LEFT JOIN corporativo.relacionamento_pessoa B ON pess_bolsa.idrelacionamento = B.id_relacionamento " +
							" LEFT JOIN corporativo.papel_pessoa C ON B.id_sub_papel = C.id_papel_pessoa " +
							" LEFT JOIN corporativo.pessoa E ON C.id_pessoa = E.id_pessoa " +
							" LEFT JOIN corporativo.programa_capes F ON pess_bolsa.idprogramacapes = F.id_programa_capes " +
							" LEFT JOIN corporativo.instituicao_ensino G ON pess_bolsa.idinstituicaoensino = G.id_instituicao_ensino " +
							" WHERE E.id_pessoa = ? " +
							" AND ( " +
							"	G.id_instituicao_ensino = ? " +
							"	OR pess_bolsa.idiesdestino = ?" +
							" ) " +
							" AND pess_bolsa.idnivelbolsa = ? ";
			
			if(ValidatorUtil.isNotEmpty(bolsasNormais))
				sql += " AND " + SQLUtil.gerarStringNotInPersistDB("pess_bolsa.idbolsa", bolsasNormais);
			
			if(ValidatorUtil.isNotEmpty(bolsasDeclaratorias))
				sql += " AND " + SQLUtil.gerarStringNotInPersistDB("pess_bolsa.idbolsa", bolsasDeclaratorias);
			
			List<PessoaBolsaLegado> bolsas = new ArrayList<PessoaBolsaLegado>();
			
			List<Object[]> lista = q.query(con, sql, resultSetList, idPessoa, idIes, idIes, idNivel);
			
			for(Object[] obj : lista){
				int i = 0;
				
				PessoaBolsaLegado p = new PessoaBolsaLegado();
				
				p.setId(((BigDecimal)obj[i++]).intValue());
				p.setSituacao(((String)obj[i++]).charAt(0));
				p.setInicioBolsa((Date)obj[i++]);
				p.setFimBolsa((Date)obj[i++]);
				p.setIdProgramaCapes(obj[i++]!=null ? ((Integer)obj[i-1]).intValue() : 0);
				p.setNmProgramCapes((String)obj[i++]);
				p.setSgProgramCapes((String)obj[i++]);
				p.setSgIes((String)obj[i++]);
				p.setIdBeneficiado(obj[i++]!=null ? ((BigDecimal)obj[i-1]).intValue() : 0);
				p.setRelacionamento(new RelacionamentoPessoa(((Integer)obj[i++]).intValue()));
				p.setDeclaratoria(false);
				
				bolsas.add(p);
			}
			
			return bolsas;
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Retorna as situações associadas ao discente
	 * 
	 * @param idDiscenteLegado
	 * @return
	 * @throws DAOException
	 */
	public List<DiscenteSituacaoLegado> findSituacoesByDiscente(long idDiscenteLegado) throws DAOException{
		try {
			QueryRunner q = new QueryRunner(dataSourcePostgres);
			
			String sql = 	" SELECT situacao.idsituacaodiscente, situacao.situacao, situacao.datasituacao, " +
							" situacao.evidenciaalteracao as evidencia_situacao " +
							" FROM discente_legado.pess_situacao_discente situacao " + 
							" WHERE situacao.iddiscente = ? " +
							" ORDER BY situacao.datasituacao DESC";

			
			List<Object[]> lista =  q.query(con, sql, resultSetList, idDiscenteLegado);
			List<DiscenteSituacaoLegado> situacoes = new ArrayList<>();
			
			for(Object[] obj : lista){
				int i = 0;
				
				DiscenteSituacaoLegado dsl = new DiscenteSituacaoLegado();
				
				dsl.setId(((Integer)obj[i++]).intValue());
				dsl.setIdDiscente(idDiscenteLegado);
				dsl.setSituacao(((String)obj[i++]).charAt(0));
				dsl.setDataSituacao((Date)obj[i++]);
				dsl.setEvidenciaAlteracao((String)obj[i++]);
					
				situacoes.add(dsl);
			}
			
			return situacoes;
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
}
