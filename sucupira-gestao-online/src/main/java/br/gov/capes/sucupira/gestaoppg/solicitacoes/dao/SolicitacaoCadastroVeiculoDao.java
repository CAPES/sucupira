package br.gov.capes.sucupira.gestaoppg.solicitacoes.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.IdentificadorSolicitacaoCadastroVeiculo;
import br.gov.capes.sucupira.coletaonline.dominio.SolicitacaoCadastroVeiculo;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.HistoricoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.InteressadoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.webqualislegado.dominio.TipoProducaoQualis;

/**
 * Realiza as consultas que diz respeito as solicitações de veículo.
 * 
 * @author Bernardo Souza
 *
 */
public class SolicitacaoCadastroVeiculoDao extends GenericDao {
	
	private final static String STATUS_SOLICITACAO = "(SELECT s.id_solicitacao AS ID_SOLICITACAO, s.ST_SOLICITACAO_ALTERACAO AS ID_SITUACAO  " +
										              "FROM ppg_gestao.sol_alteracao_situacao s " +
										              "INNER JOIN ( " +
										                "SELECT " +
										                  "s.id_solicitacao AS ID_SOL, " +
										                  "MAX(s.ID_SOL_ALTERACAO_SITUACAO) AS MAX_SIT " +
										                "FROM ppg_gestao.sol_alteracao_situacao s " +
										                "GROUP BY s.id_solicitacao " +
										              ") situacao ON s.id_solicitacao = situacao.ID_SOL " +
										              "WHERE situacao.MAX_SIT = s.ID_SOL_ALTERACAO_SITUACAO " +
										            ")";
	
	private static final String CONSULTA_GERAL = "FROM ppg_online.sol_cadastro_veiculo sol " +
														"INNER JOIN ppg_online.identificador_sol_cad_veiculo ident ON (sol.id_sol_cadastro_veiculo = ident.id_sol_cadastro_veiculo) " +
														"INNER JOIN " + STATUS_SOLICITACAO + " status ON sol.id_solicitacao = status.id_solicitacao ";
	
	private static final String WHERE_GERAL = 	"WHERE status.id_situacao != :status AND " +
												"ident.id_tipo_identificador_veiculo = :tipoIdentificador AND " +
												"sol.id_tp_subtp_producao = :subtipoProducao ";
	
	/** TAG que representa um título-chave */
	private static final long TITULO_CHAVE = 245;
	
	/** TAG que representa um ISSN */
	private static final long TAG_ISSN = 22;
	
	/** Tipo do código que deve ser buscado para achar o titulo */
	private static final char NM_CODIGO = 'a';
	
	private static final int MAXIMO_TITULOS_SUGERIDOS = 1;
	
	/**
	 * Responsável por recuperar a solicitação de cadastro de veículo associada ao 
	 * id de solicitação de coordenador passado
	 * 
	 * @param idSolicitacao
	 * @return
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public SolicitacaoCadastroVeiculo findBySolicitacaoCoordenador(long idSolicitacao)  {
		String sql = "SELECT 	sol.id_sol_cadastro_veiculo, sol.nm_veiculo, sub.ID_TP_SUBTP_PRODUCAO, sub.NM_TP_SUBTP_PRODUCAO, " +
				"				tipo.id_tipo_identificador, tipo.sg_tipo_identificador, ident.cd_identificador_registrado, ident.ID_IDENTIFICADOR_SOLICITACAO, " +
				"				solCoo.ds_solicitacao, sol.id_tp_producao_qualis, tipoQualis.nm_tipo_producao, " +
				"				sol.ID_PROP_PROGRAMA, sol.ID_VEICULO_PUBLICACAO " +
						"FROM ppg_online.sol_cadastro_veiculo sol " +
						  "INNER JOIN ppg_gestao.solicitacao_alteracao solCoo ON (solCoo.id_solicitacao = sol.id_solicitacao) " +
						  "INNER JOIN ppg_online.TP_SUBTP_PRODUCAO sub ON (sub.ID_TP_SUBTP_PRODUCAO = sol.ID_TP_SUBTP_PRODUCAO) " +
						  "INNER JOIN ppg_online.identificador_sol_cad_veiculo ident ON (ident.id_sol_cadastro_veiculo = sol.id_sol_cadastro_veiculo) " +
						  "INNER JOIN ppg_qualis.tipo_identificador_veiculo tipo ON (tipo.id_tipo_identificador = ident.id_tipo_identificador_veiculo) " +
						  "INNER JOIN webqualis.tipo_producao tipoQualis on tipoQualis.id_tipo_producao = sol.id_tp_producao_qualis  " +
						  "INNER JOIN " + STATUS_SOLICITACAO + " status ON sol.id_solicitacao = status.id_solicitacao " +
				  		  "INNER JOIN ppg_gestao.tipo_sol_alteracao tipoSol ON (tipoSol.ID_TP_SOL_ALTERACAO = solCoo.id_tipo_solicitacao_alteracao) " +
						"WHERE solCoo.id_solicitacao = :idSolicitacao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idSolicitacao", idSolicitacao);
		
		@SuppressWarnings("unchecked")
		List<Object[]> list = q.getResultList();
		for(Object[] obj : list){
			int idx = 0;
			
			SolicitacaoCadastroVeiculo result = new SolicitacaoCadastroVeiculo();
			result.setSolicitacao(new SolicitacaoCoordenador());
			result.setTipoProducaoQualis(new TipoProducaoQualis());
			
			result.setId(((BigDecimal) obj[idx++]).longValue());
			result.setNmVeiculo((String) obj[idx++]);
			
			result.setSubtipoProducao(new SubtipoProducao());
			result.getSubtipoProducao().setId(((BigDecimal) obj[idx++]).intValue());
			result.getSubtipoProducao().setNome((String) obj[idx++]);
			
			IdentificadorSolicitacaoCadastroVeiculo identificador = new IdentificadorSolicitacaoCadastroVeiculo();
			identificador.setTipoIdentificadorVeiculo(FacadeFabricaDominio.getFabricaQualis().newTipoIdentificadorVeiculoPublicacao());
			identificador.getTipoIdentificadorVeiculo().setId(((BigDecimal) obj[idx++]).intValue());
			identificador.setIdTipoIdentificadorVeiculo(result.getIdentificadorSolicitacaoCadastroVeiculo().getTipoIdentificadorVeiculo().getId());
			identificador.getTipoIdentificadorVeiculo().setSigla((String) obj[idx++]);
			identificador.setCdIdentificadorRegistrado((String) obj[idx++]);			
			identificador.setId(((BigDecimal) obj[idx++]).longValue());
			result.setIdentificadorSolicitacaoCadastroVeiculo(identificador);

			result.getSolicitacao().setId(idSolicitacao);
			result.setDescricao(parseString(obj[idx++]));			
			
			result.getTipoProducaoQualis().setId(((BigDecimal) obj[idx++]).intValue());
			result.getTipoProducaoQualis().setNmTipoProducao((String) obj[idx++]);
			
			BigDecimal idPropostaPrograma = (BigDecimal) obj[idx++];
			if(idPropostaPrograma != null){
				result.setIdPropostaPrograma(idPropostaPrograma.longValue());
			}
			
			BigDecimal idVeiculoGerado = ((BigDecimal) obj[idx++]);
			if(idVeiculoGerado != null) {
				VeiculoPublicacaoAdapter veiculo = FacadeFabricaDominio.getFabricaQualis().newVeiculoPublicacao();
				veiculo.setId(idVeiculoGerado.longValue());
				result.setVeiculoPublicacao(veiculo);
				result.setIdVeiculoPublicacao(veiculo.getId());
			}
			
			return result;
		}
		
		return null;
	}
	
	/**
	 * Responsável por recuperar o email do coordenador quando ele não tem email principal
	 * 
	 * @param idCoordenador
	 * @return
	 */
	public String findEmail(long idCoordenador){
		String sql = "SELECT email.ds_correio_eletronico " +
				"FROM corporativo.relacionamento_programa_ies coordenador " +
				"JOIN corporativo.relacionamento_pessoa relacionamento " +
				"	ON coordenador.id_relacionamento = relacionamento.id_relacionamento " +
				"JOIN corporativo.papel_pessoa subPapel " +
				"	ON relacionamento.id_sub_papel = subPapel.id_papel_pessoa " +
				"JOIN corporativo.correio_eletronico email " +
				"	ON subPapel.id_pessoa = email.id_pessoa " +
				"WHERE coordenador.id_relacionamento_programa_ies = :idCoordenador " +
				"ORDER BY email.id_correio_eletronico DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCoordenador", idCoordenador);
		
		@SuppressWarnings("unchecked")
		List<String> emails = q.getResultList();
		
		if(emails != null && !emails.isEmpty())
			return emails.get(0);
		else
			return "";
	}
	
	/**
	 * Responsável por recuperar a solicitação de cadastro de veículo associada ao 
	 * id de solicitação de coordenador passado com VALOR DO IDENTIFICADOR nulo
	 * 
	 * @param idSolicitacao
	 * @return
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public SolicitacaoCadastroVeiculo findBySolicitacaoCoordenadorIdentNull(long idSolicitacao) {
		String sql = "SELECT 	sol.id_sol_cadastro_veiculo, sol.nm_veiculo, sub.ID_TP_SUBTP_PRODUCAO, sub.NM_TP_SUBTP_PRODUCAO, " +
				"				solCoo.ds_solicitacao, sol.id_tp_producao_qualis, tipoQualis.nm_tipo_producao, " +
				" 				sol.ID_PROP_PROGRAMA, sol.ID_VEICULO_PUBLICACAO " +
						"FROM ppg_online.sol_cadastro_veiculo sol " +
						  "INNER JOIN ppg_gestao.solicitacao_alteracao solCoo ON (solCoo.id_solicitacao = sol.id_solicitacao) " +
						  "INNER JOIN ppg_online.TP_SUBTP_PRODUCAO sub ON (sub.ID_TP_SUBTP_PRODUCAO = sol.ID_TP_SUBTP_PRODUCAO) " +
						  "INNER JOIN webqualis.tipo_producao tipoQualis on tipoQualis.id_tipo_producao = sol.id_tp_producao_qualis  " +
						  "INNER JOIN " + STATUS_SOLICITACAO + " status ON sol.id_solicitacao = status.id_solicitacao " +
				  		  "INNER JOIN ppg_gestao.tipo_sol_alteracao tipoSol ON (tipoSol.ID_TP_SOL_ALTERACAO = solCoo.id_tipo_solicitacao_alteracao) " +
						"WHERE solCoo.id_solicitacao = :idSolicitacao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idSolicitacao", idSolicitacao);
		
		@SuppressWarnings("unchecked")
		List<Object[]> list = q.getResultList();
		for(Object[] obj : list){
			int idx = 0;
			
			SolicitacaoCadastroVeiculo result = new SolicitacaoCadastroVeiculo();
			result.setSolicitacao(new SolicitacaoCoordenador());
			result.setTipoProducaoQualis(new TipoProducaoQualis());
			
			result.setId(((BigDecimal) obj[idx++]).longValue());
			result.setNmVeiculo((String) obj[idx++]);
			
			result.setSubtipoProducao(new SubtipoProducao());
			result.getSubtipoProducao().setId(((BigDecimal) obj[idx++]).intValue());
			result.getSubtipoProducao().setNome((String) obj[idx++]);
			
			result.getSolicitacao().setId(idSolicitacao);
			result.setDescricao(parseString(obj[idx++]));
			
			result.getTipoProducaoQualis().setId(((BigDecimal) obj[idx++]).intValue());
			result.getTipoProducaoQualis().setNmTipoProducao((String) obj[idx++]);
			
			BigDecimal idPropostaPrograma = (BigDecimal) obj[idx++];
			if(idPropostaPrograma != null){
				result.setIdPropostaPrograma(idPropostaPrograma.longValue());
			}
			
			BigDecimal idVeiculoGerado = ((BigDecimal) obj[idx++]);
			if(idVeiculoGerado != null) {
				VeiculoPublicacaoAdapter veiculo = FacadeFabricaDominio.getFabricaQualis().newVeiculoPublicacao();
				veiculo.setId(idVeiculoGerado.longValue());
				result.setVeiculoPublicacao(veiculo);
				result.setIdVeiculoPublicacao(veiculo.getId());
			}
			
			return result;
		}
		
		return null;
	}
	
	/**
	 * 
	 * 
	 * @param idSolicitacao
	 * @return
	 */
	public boolean temValor(Long idSolicitacao){
		String sql = " select count(*) from PPG_ONLINE.identificador_sol_cad_veiculo ident_sol " +
					 " join PPG_ONLINE.sol_cadastro_veiculo  sol " +
					 " on sol.id_sol_cadastro_veiculo = ident_sol.id_sol_cadastro_veiculo " +
					 " where sol.id_solicitacao = :idSolicitacao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idSolicitacao", idSolicitacao);
		
		Long result = ((BigDecimal) q.getSingleResult()).longValue();
		
		return (result > 0);
	}
	
	/**
	 * Verifica se já existe alguma solicitação de cadastro de veículo para o identificador passado,
	 * ignorando a solcitação com id passado
	 * 
	 * @param identificador
	 * @param exclude
	 * @return
	 */
	public boolean existeSolicitacaoVeiculo(String identificador, Long idRelacionamento, Long exclude, String nmVeiculo, Long idTipoIdentificador, Long idSubTipoProducao) {
		try {
			String sql = "";
			if (!ValidatorUtil.isEmpty(identificador))
				sql += " SELECT COUNT(sol.id_sol_cadastro_veiculo) ";
			else
				sql += " SELECT sol.id_sol_cadastro_veiculo ";

			if (!ValidatorUtil.isEmpty(identificador))
				sql += CONSULTA_GERAL;
			else 
				sql += " FROM ppg_online.sol_cadastro_veiculo sol " +
					   " INNER JOIN " + STATUS_SOLICITACAO + " status ON sol.id_solicitacao = status.id_solicitacao";
			if (!ValidatorUtil.isEmpty(identificador)){
				if(!ValidatorUtil.isEmpty(idRelacionamento)) {
					sql += " INNER JOIN ppg_gestao.solicitacao_alteracao solCoord ON (sol.id_solicitacao = solCoord.id_solicitacao) " +
						   " INNER JOIN corporativo.relacionamento_pessoa rel_solicitante ON (solCoord.id_relacionamento = rel_solicitante.id_relacionamento) " +
							WHERE_GERAL + " AND rel_solicitante.id_relacionamento = :idRelacionamento ";
					if(!ValidatorUtil.isEmpty(nmVeiculo))
						sql += " AND sol.nm_veiculo = :nmVeiculo ";
				} else {
					sql += WHERE_GERAL;
					if(!ValidatorUtil.isEmpty(nmVeiculo))
						sql += " AND sol.nm_veiculo = :nmVeiculo ";
				}
			} else {
				if(!ValidatorUtil.isEmpty(idRelacionamento)) {
					sql += " INNER JOIN ppg_gestao.solicitacao_alteracao solCoord ON (sol.id_solicitacao = solCoord.id_solicitacao) " +
							" INNER JOIN corporativo.relacionamento_pessoa rel_solicitante ON (solCoord.id_relacionamento = rel_solicitante.id_relacionamento) " +
						   " WHERE status.id_situacao != :status AND " +
						   " sol.id_tp_subtp_producao = :subtipoProducao AND " +
						   " rel_solicitante.id_relacionamento = :idRelacionamento ";
					if(!ValidatorUtil.isEmpty(nmVeiculo))
						sql += " AND sol.nm_veiculo = :nmVeiculo ";
						   
				} else {
					sql +=  " WHERE status.id_situacao != :status  AND " +
							" sol.id_tp_subtp_producao = :subtipoProducao ";
					if(!ValidatorUtil.isEmpty(nmVeiculo))
						sql += " AND sol.nm_veiculo = :nmVeiculo ";
				}
			}
			
			if (!ValidatorUtil.isEmpty(identificador))
				sql += " and ident.cd_identificador_registrado = :identificador ";
			
			if(!ValidatorUtil.isEmpty(exclude))
				sql += " AND sol.id_sol_cadastro_veiculo != :exclude ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			if (!ValidatorUtil.isEmpty(identificador)){
				q.setParameter("identificador", identificador);
				q.setParameter("tipoIdentificador", idTipoIdentificador);
			}
			q.setParameter("status", StatusSolicitacao.RECUSADA);
			if(!ValidatorUtil.isEmpty(exclude))
				q.setParameter("exclude", exclude);
			if(!ValidatorUtil.isEmpty(idRelacionamento)){
				q.setParameter("idRelacionamento", idRelacionamento);
			}
			if(!ValidatorUtil.isEmpty(nmVeiculo)){
				q.setParameter("nmVeiculo", nmVeiculo);
			}
			if(!ValidatorUtil.isEmpty(idSubTipoProducao)){
				q.setParameter("subtipoProducao", idSubTipoProducao);
			}
			
			
			if (!ValidatorUtil.isEmpty(identificador)){
				Long solicitacoes = ((BigDecimal) q.getSingleResult()).longValue();
				return (solicitacoes > 0);
			}
			// verifica se todos encontrados possuem cdIdentificador
			else {
				// lista com os ids encontrados
				@SuppressWarnings("unchecked")
				List<BigDecimal> lista = q.getResultList();
				if (ValidatorUtil.isEmpty(lista))
					return false;
				sql = "select count(*) from PPG_ONLINE.identificador_sol_cad_veiculo where id_sol_cadastro_veiculo IN ( ";
				for (BigDecimal i : lista){
					if (i == lista.get(0))
						sql += "" + i.longValue();
					else 
						sql += ", " + i.longValue();
				}
				sql += " )";
				Query q2 = getEntityManager().createNativeQuery(sql);
				Long quantidade = ((BigDecimal) q2.getSingleResult()).longValue();
				return (lista.size() != quantidade);
			}
			
		} catch (Exception e) {
			return true;
		}
	}
	
	/**
	 * Verifica se ja existe uma solicitação igual recusada
	 * 
	 * @param idTpSubTipo
	 * @param idTipoIdentificador
	 * @param cdIdentificador
	 * @param nmVeiculo
	 * @return
	 */
	public boolean existeSolicitacaoVeiculoRecusada(Long idTpSubTipo, Long idTipoIdentificador, String cdIdentificador, String nmVeiculo){
		
		String select = "";
		
		if (!ValidatorUtil.isEmpty(cdIdentificador)){
			select += " SELECT COUNT(*) ";
		} else
			select += " SELECT solicitacao.id_sol_cadastro_veiculo ";
		
		String sql = "  from PPG_ONLINE.sol_cadastro_veiculo solicitacao" +
					 " join PPG_ONLINE.tp_subtp_producao tpSubTipo " +
					 " on tpsubtipo.id_tp_subtp_producao = solicitacao.id_tp_subtp_producao ";
		if (!ValidatorUtil.isEmpty(cdIdentificador)){
			sql +=	 " join PPG_ONLINE.identificador_sol_cad_veiculo identificador_sol " +
					 " on identificador_sol.id_sol_cadastro_veiculo = solicitacao.id_sol_cadastro_veiculo ";
		}
			sql +=	 "		INNER JOIN (   " +
					 "		              SELECT s.id_solicitacao AS ID_SOLICITACAO, s.ST_SOLICITACAO_ALTERACAO AS ID_SITUACAO " +  
					 "		              FROM ppg_gestao.sol_alteracao_situacao s  " +
					 "		              INNER JOIN (   " +
					 "		                            SELECT s.id_solicitacao AS ID_SOL, MAX(s.ID_SOL_ALTERACAO_SITUACAO) AS MAX_SIT " + 
					 " 		                            FROM ppg_gestao.sol_alteracao_situacao s  " +
					 "		                            GROUP BY s.id_solicitacao  " +
					 "		                         ) situacao ON s.id_solicitacao = situacao.ID_SOL " + 
					 "		              WHERE situacao.MAX_SIT = s.ID_SOL_ALTERACAO_SITUACAO  " +
					 "		           ) status ON solicitacao.id_solicitacao = status.id_solicitacao  ";
		if (!ValidatorUtil.isEmpty(cdIdentificador)){
			sql +=	 " join ppg_qualis.tipo_identificador_veiculo tipo_identificador " +
					 " on identificador_sol.id_tipo_identificador_veiculo = tipo_identificador.id_tipo_identificador ";
		}
			sql +=	 " where tpsubtipo.id_tp_subtp_producao = :idTpSubTipo " +
					 " and solicitacao.nm_veiculo = :nmVeiculo " +
					 " and status.id_situacao = :status";
			
		if (!ValidatorUtil.isEmpty(cdIdentificador)){
			sql +=   " and tipo_identificador.id_tipo_identificador = :idTipoIdentificador " +
					 " and identificador_sol.cd_identificador_registrado = :cdIdentificador ";
		}
					 
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		q.setParameter("idTpSubTipo", idTpSubTipo);
		q.setParameter("status", StatusSolicitacao.RECUSADA);
		q.setParameter("nmVeiculo", nmVeiculo);
		if (!ValidatorUtil.isEmpty(cdIdentificador)){
			q.setParameter("idTipoIdentificador", idTipoIdentificador);
			q.setParameter("cdIdentificador", cdIdentificador);
		}
		
		if (!ValidatorUtil.isEmpty(cdIdentificador)){
			Long solicitacoes = ((BigDecimal) q.getSingleResult()).longValue();
			return (solicitacoes > 0);
		}
		// verifica se todos encontrados possuem cdIdentificador
		else {
			// lista com os ids encontrados
			@SuppressWarnings("unchecked")
			List<BigDecimal> lista = q.getResultList();
			if (ValidatorUtil.isEmpty(lista))
				return false;
			sql = "select count(*) from PPG_ONLINE.identificador_sol_cad_veiculo where id_sol_cadastro_veiculo IN ( ";
			for (BigDecimal i : lista){
				if (i == lista.get(0))
					sql += "" + i.longValue();
				else 
					sql += ", " + i.longValue();
			}
			sql += " )";
			Query q2 = getEntityManager().createNativeQuery(sql);
			Long quantidade = ((BigDecimal) q2.getSingleResult()).longValue();
			return (lista.size() != quantidade);
		}
	}
	
	/**
	 * Verifica se existe solicitação pendente
	 * 
	 * @param identificador
	 * @param idRelacionamento
	 * @param idTipoIdentificador
	 * @param nmVeiculo
	 * @return
	 */
	public boolean existeSolicitacaoVeiculoPendente(String identificador, Long idRelacionamento, Long idTipoIdentificador, String nmVeiculo) {
		
			String sql = "	SELECT COUNT(sol.id_sol_cadastro_veiculo) " + 
					"		FROM ppg_online.sol_cadastro_veiculo sol  ";
			if (!ValidatorUtil.isEmpty(identificador))		
				sql += "		INNER JOIN ppg_online.identificador_sol_cad_veiculo ident ON (sol.id_sol_cadastro_veiculo = ident.id_sol_cadastro_veiculo) ";
				sql +=	"		INNER JOIN (   " +
						"		              SELECT s.id_solicitacao AS ID_SOLICITACAO, s.ST_SOLICITACAO_ALTERACAO AS ID_SITUACAO " +  
						"		              FROM ppg_gestao.sol_alteracao_situacao s  " +
						"		              INNER JOIN (   " +
						"		                            SELECT s.id_solicitacao AS ID_SOL, MAX(s.ID_SOL_ALTERACAO_SITUACAO) AS MAX_SIT " + 
						"		                            FROM ppg_gestao.sol_alteracao_situacao s  " +
						"		                            GROUP BY s.id_solicitacao  " +
						"		                         ) situacao ON s.id_solicitacao = situacao.ID_SOL " + 
						"		              WHERE situacao.MAX_SIT = s.ID_SOL_ALTERACAO_SITUACAO  " +
						"		           ) status ON sol.id_solicitacao = status.id_solicitacao  " +
						"		INNER JOIN ppg_gestao.solicitacao_alteracao solCoord ON (sol.id_solicitacao = solCoord.id_solicitacao) " + 
						" 		WHERE status.id_situacao not in ( :status ) AND  " +
						"		solCoord.id_relacionamento <> :idRelacionamento ";
			
			if(!ValidatorUtil.isEmpty(nmVeiculo))
				sql += " AND sol.nm_veiculo = :nmVeiculo ";
			
			if (!ValidatorUtil.isEmpty(identificador)){
				sql +=	"	AND ident.id_tipo_identificador_veiculo = :idTipoIdentificador " +
						"	AND ident.cd_identificador_registrado = :identificador ";
			}			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("status", StatusSolicitacao.RECUSADA);
			q.setParameter("idRelacionamento", idRelacionamento);
			if(!ValidatorUtil.isEmpty(nmVeiculo))
				q.setParameter("nmVeiculo", nmVeiculo);
			if (!ValidatorUtil.isEmpty(identificador)){
				q.setParameter("idTipoIdentificador", idTipoIdentificador);
				q.setParameter("identificador", identificador);
			}
			Long solicitacoes = ((BigDecimal) q.getSingleResult()).longValue();
			
			return solicitacoes > 0;
		
	}
	
	/**
	 * Verifica se existe solicitação homologada para identificador
	 * 
	 * @param identificador
	 * @param idTipoIdentificador
	 * @param status
	 * @return
	 */
	public boolean existeSolicitacaoHomologadaParaIdentificador(String identificador, Long idTipoIdentificador, Long status) {
		
		String sql = 	" select  count(sol.ID_SOL_CADASTRO_VEICULO) " +
						" from ppg_online.sol_cadastro_veiculo sol " +
						" inner join ppg_online.identificador_sol_cad_veiculo ident on ident.ID_SOL_CADASTRO_VEICULO = sol.ID_SOL_CADASTRO_VEICULO " +
						" inner join ppg_gestao.solicitacao_alteracao solCoord on solCoord.id_solicitacao = sol.id_solicitacao " +
						" inner join ppg_gestao.sol_alteracao_situacao sit on  solCoord.id_sol_alt_situacao_atual = sit.ID_SOL_ALTERACAO_SITUACAO        " +
						" where ident.id_tipo_identificador_veiculo = :idTipoIdentificador and sit.ST_SOLICITACAO_ALTERACAO = :status and ident.cd_identificador_registrado = :identificador ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("identificador", identificador);
		q.setParameter("status", status);		
		q.setParameter("idTipoIdentificador", idTipoIdentificador);

		Long solicitacoes = ((BigDecimal) q.getSingleResult()).longValue();
		
		return solicitacoes > 0;
	
	}
	
	/**
	 * Verifica se existe usuário interessado em solicitação
	 * 
	 * @param identificador
	 * @param idRelacionamento
	 * @param nmVeiculo
	 * @param idTipoIdentificador
	 * @param idSubTipoProducao
	 * @return
	 */
	public boolean existeInteressadoSolicitacao(String identificador, Long idRelacionamento, String nmVeiculo, Long idTipoIdentificador, Long idSubTipoProducao) {
		try {
			String sql = "SELECT COUNT(inte.id_interessado_solicitacao) " +
							"FROM ppg_gestao.interessado_solicitacao inte " +
							  "INNER JOIN ppg_gestao.solicitacao_alteracao solCoord ON (inte.id_solicitacao = solCoord.id_solicitacao) " +
							  "INNER JOIN ppg_online.sol_cadastro_veiculo sol ON (sol.id_solicitacao = solCoord.id_solicitacao) " +
							  "INNER JOIN ppg_online.identificador_sol_cad_veiculo ident ON (sol.id_sol_cadastro_veiculo = ident.id_sol_cadastro_veiculo) " +
							"WHERE inte.id_relacionamento = :idRelacionamento AND " +
							"sol.nm_veiculo = :nmVeiculo AND " +
							"ident.id_tipo_identificador_veiculo = :tipoIdentificador AND " +
							"sol.id_tp_subtp_producao = :subtipoProducao ";
			
			if (!ValidatorUtil.isEmpty(identificador))
				sql += " AND ident.cd_identificador_registrado = :identificador ";
			else 
				sql += " AND ident.cd_identificador_registrado is null ";
			
			Query q = getEntityManager().createNativeQuery(sql);
						
			if (!ValidatorUtil.isEmpty(identificador))
				q.setParameter("identificador", identificador);
			q.setParameter("identificador", identificador); 
			q.setParameter("idRelacionamento", idRelacionamento);
			if(!ValidatorUtil.isEmpty(nmVeiculo)){
				q.setParameter("nmVeiculo", nmVeiculo);
			}
			if(!ValidatorUtil.isEmpty(idTipoIdentificador)){
				q.setParameter("tipoIdentificador", idTipoIdentificador);
			}
			if(!ValidatorUtil.isEmpty(idSubTipoProducao)){
				q.setParameter("subtipoProducao", idSubTipoProducao);
			}
			
			Long inte = ((BigDecimal) q.getSingleResult()).longValue();
			
			return inte > 0;
		} catch (Exception e) {
			return false;
		}
	}
	
	/**
	 * Verifica se já existe alguma solicitação homologada de cadastro de veículo e o veículo 
	 * em si para o identificador passado
	 * 
	 * @param idSolicitacao
	 * @param exclude
	 * @return
	 */
	public boolean existeVeiculoHomologado(String cdIdentificador) {
		try {
			String sql = "SELECT v.id_veiculo " +
							"FROM ppg_online.veiculo v " +
								"INNER JOIN ppg_online.sol_cadastro_veiculo sol ON (v.id_sol_cad_veiculo = sol.id_sol_cad_veiculo) "  +
								"INNER JOIN ppg_online.identificador_sol_cad_veiculo ident ON (sol.id_sol_cad_veiculo = ident.id_sol_cad_veiculo) " +
							"WHERE ident.cd_identificador_registrado = :cdIdentificador";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("cdIdentificador", cdIdentificador);

			Long id = ((BigDecimal) q.getSingleResult()).longValue();
			
			return id > 0;
		} catch (Exception e) {
			return false;
		}
	}
	
	/**
	 * Recupera o identificador da solicitação de acordo com o identificador do veículo
	 * 
	 * @param identificador
	 * @return
	 */
	public long findPrimaryKeyByIdentificador(String identificador, String nmVeiculo, Long idTipoIdentificador, Long idSubTipoProducao) {
		String sql = 	" SELECT sol.id_solicitacao " +  
						" FROM ppg_online.sol_cadastro_veiculo sol ";
		if (!ValidatorUtil.isEmpty(identificador))
			sql += " INNER JOIN ppg_online.identificador_sol_cad_veiculo ident ON (sol.id_sol_cadastro_veiculo = ident.id_sol_cadastro_veiculo) ";
		
		sql += 	" INNER JOIN " + STATUS_SOLICITACAO + " status ON sol.id_solicitacao = status.id_solicitacao " +
				" WHERE status.id_situacao != :status AND";
		if(!ValidatorUtil.isEmpty(nmVeiculo))
			sql += " sol.nm_veiculo = :nmVeiculo AND ";
		if (!ValidatorUtil.isEmpty(identificador))
			sql += " ident.id_tipo_identificador_veiculo = :tipoIdentificador AND ";
				
		sql += " sol.id_tp_subtp_producao = :subtipoProducao ";
		
		if (!ValidatorUtil.isEmpty(identificador))
			sql += " and ident.cd_identificador_registrado = :identificador ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (!ValidatorUtil.isEmpty(identificador)){
			q.setParameter("identificador", identificador);
			q.setParameter("tipoIdentificador", idTipoIdentificador);
		}
		q.setParameter("status", StatusSolicitacao.RECUSADA);
		if(!ValidatorUtil.isEmpty(nmVeiculo)){
			q.setParameter("nmVeiculo", nmVeiculo);
		}
		if(!ValidatorUtil.isEmpty(idSubTipoProducao)){
			q.setParameter("subtipoProducao", idSubTipoProducao);
		}
		
		@SuppressWarnings("unchecked")
		List<BigDecimal> lista = q.getResultList();
		
		if (!ValidatorUtil.isEmpty(identificador)){
			return lista.get(0).longValue();
		}
		//verifica se foi encontrado mais de um resultado
		if (lista.size() == 0)
			return lista.get(0).longValue();
		// verifica qual dos resultados encontrados nao tem identificador
		else {
			sql = 	" SELECT solicitacao.id_solicitacao FROM PPG_ONLINE.identificador_sol_cad_veiculo ident " +
					" JOIN PPG_ONLINE.sol_cadastro_veiculo solicitacao " +
					" ON solicitacao.id_sol_cadastro_veiculo = ident.id_sol_cadastro_veiculo " +
					" WHERE solicitacao.id_solicitacao IN (";	
			boolean primeiro = true;
			for (BigDecimal i : lista){
				if (!primeiro){
					sql += "," + i;
				} else {
					sql += i;
					primeiro = false;
				}
			}
			sql += ")";
			
			@SuppressWarnings("unchecked")
			List<BigDecimal> resultado = q.getResultList();
			
			for (BigDecimal i : lista){
				if (!resultado.contains(i))
					return i.longValue();
			}
		}
		return lista.get(0).longValue();
	}
	
	/**
	 * Recupera o status atual da solicitação baseado no identificador da solicitação
	 * 
	 * @param idSolicitacao
	 * @return
	 */
	public StatusSolicitacao findStatusAtualBySolicitacao(long idSolicitacao) {
		String sql = " SELECT sitAtual.ST_SOLICITACAO_ALTERACAO " +
					 " FROM ppg_online.sol_cadastro_veiculo solV " +
					 " JOIN PPG_GESTAO.SOLICITACAO_ALTERACAO sol ON sol.ID_SOLICITACAO = solV.ID_SOLICITACAO " +
					 " JOIN PPG_GESTAO.SOL_ALTERACAO_SITUACAO sitAtual ON sitAtual.ID_SOL_ALTERACAO_SITUACAO = sol.ID_SOL_ALT_SITUACAO_ATUAL" +
					 " WHERE solV.id_sol_cadastro_veiculo = :idSolicitacao ";

		Query q = getEntityManager().createNativeQuery(sql);

		q.setParameter("idSolicitacao", idSolicitacao);

		@SuppressWarnings("unchecked")
		List<Object> list = q.getResultList();

		StatusSolicitacao result = new StatusSolicitacao(((BigDecimal) list.get(0)).intValue());

		return result;
	}

	/**
	 * Responsável por recuperar os interessados na solicitação do cadastro do veículo
	 * 
	 * @param idSolicitacao
	 * @return
	 */
	public Collection<InteressadoSolicitacao> findInteressados(long idSolicitacao) {
		String hql = "SELECT interessado, email.dsCorreioEletronico " +
				"FROM InteressadoSolicitacao interessado, " +
				"CorreioEletronico email " +
				"INNER JOIN interessado.solicitacao solicitacao " +
				"INNER JOIN solicitacao.relacionamento relacionamento " +
				"INNER JOIN relacionamento.subPapel papel " +
				"INNER JOIN papel.pessoa pessoa " +
				"WHERE email.pessoa.id = pessoa.id AND " +
				"solicitacao.id = :idSolicitacao " +
				"ORDER BY email.id DESC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSolicitacao", idSolicitacao);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<InteressadoSolicitacao> interessados = new ArrayList<InteressadoSolicitacao>();
		
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[])lista.get(i);
			
			InteressadoSolicitacao h = (InteressadoSolicitacao)obj[0];
			h.setEmail((String)obj[1]);
			
			interessados.add(h);
		}
		
		// retira as repetiçoes de email
		List<InteressadoSolicitacao> interessadosUnico = new ArrayList<InteressadoSolicitacao>();
		for (InteressadoSolicitacao is : interessados){
			boolean temInteressado = false;
			for (InteressadoSolicitacao isu : interessadosUnico){
				if (isu.getUsuarioInteressado().getId() == is.getUsuarioInteressado().getId())
					temInteressado = true;
			}
			if (!temInteressado)
				interessadosUnico.add(is);
		}
		
		return interessadosUnico;
	}
	
	/**
	 * Responsável por recuperar o historico de situações de uma solicitação
	 * 
	 * @param idSolicitacao
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public Collection<HistoricoSolicitacao> findHistorico(long idSolicitacao) {
		String hql = "SELECT historico " +
				"FROM SolicitacaoCadastroVeiculo sol " +
				"JOIN sol.solicitacao.historicoSolicitacao historico " +
				"WHERE sol.id = :idSolicitacao " +
				"ORDER BY historico.dataCadastro DESC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSolicitacao", idSolicitacao);
		return q.getResultList();
	}
	
	public SolicitacaoCadastroVeiculo findSolicitacaoCadastroVeiculo(String identificador) {
		String sql = " SELECT solCad.ID_SOL_CADASTRO_VEICULO, ident.ID_IDENTIFICADOR_SOLICITACAO, ident.CD_IDENTIFICADOR_REGISTRADO, sol.ID_SOLICITACAO, sol.DH_SOLICITACAO, sol.ID_RELACIONAMENTO, sit.ST_SOLICITACAO_ALTERACAO " +
				" FROM PPG_ONLINE.SOL_CADASTRO_VEICULO solCad " +
				" JOIN (SELECT MAX(solVei.ID_SOL_CADASTRO_VEICULO) AS ID_SOL_CADASTRO_VEICULO, identSol.CD_IDENTIFICADOR_REGISTRADO " +
				" 		FROM PPG_ONLINE.SOL_CADASTRO_VEICULO solVei " +
				"		JOIN PPG_ONLINE.IDENTIFICADOR_SOL_CAD_VEICULO identSol ON identSol.ID_SOL_CADASTRO_VEICULO = solVei.ID_SOL_CADASTRO_VEICULO " +
				" 		GROUP BY identSol.CD_IDENTIFICADOR_REGISTRADO " +
				" ) ultSol ON ultSol.ID_SOL_CADASTRO_VEICULO = solCad.ID_SOL_CADASTRO_VEICULO " +
				" JOIN PPG_ONLINE.IDENTIFICADOR_SOL_CAD_VEICULO ident ON ident.ID_SOL_CADASTRO_VEICULO = ultSol.ID_SOL_CADASTRO_VEICULO " +
				" JOIN PPG_GESTAO.SOLICITACAO_ALTERACAO sol ON sol.ID_SOLICITACAO = solCad.ID_SOLICITACAO " +
				" JOIN PPG_GESTAO.SOL_ALTERACAO_SITUACAO sit ON sit.ID_SOL_ALTERACAO_SITUACAO = sol.ID_SOL_ALT_SITUACAO_ATUAL " +
				" WHERE UPPER(ident.CD_IDENTIFICADOR_REGISTRADO) = UPPER(:identificador) " +
				" ORDER BY sol.ID_SOLICITACAO DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("identificador", identificador);
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultado = q.getResultList();
		
		if (ValidatorUtil.isNotEmpty(resultado)) {
		SolicitacaoCadastroVeiculo solCad = new SolicitacaoCadastroVeiculo();
			for (Object[] obj : resultado) {
				int i = 0;
				
				solCad.setId(parseLong(obj[i++]));
				solCad.setIdentificadorSolicitacaoCadastroVeiculo(new IdentificadorSolicitacaoCadastroVeiculo());
				solCad.getIdentificadorSolicitacaoCadastroVeiculo().setId(parseLong(obj[i++]));
				solCad.getIdentificadorSolicitacaoCadastroVeiculo().setCdIdentificadorRegistrado(parseString(obj[i++]));
				solCad.setSolicitacao(new SolicitacaoCoordenador(parseLong(obj[i++])));
				solCad.getSolicitacao().setDataSolicitacao(parseDate(obj[i++]));
				solCad.getSolicitacao().setRelacionamento(new RelacionamentoPessoa(parseLong(obj[i++])));
				solCad.setStatus(new StatusSolicitacao(parseInteger(obj[i++])));
			}
			return solCad;
		}
		
		return null;
	}
	
	/**
	 * Método que verifica se um veículo está cadastrado
	 * 
	 * @param codigoIdenRegistrado
	 * @param idTipoIden
	 * @return
	 */
	public boolean existeVeiculoCadastrado (String codigoIdenRegistrado, Long idTipoIden, String nmVeiculo){
		String sql = "";
		
		if(!ValidatorUtil.isEmpty(codigoIdenRegistrado)){
			sql += "SELECT COUNT(*) " +
				"FROM ppg_qualis.identificador_veiculo identificadorVeiculo " +
				"JOIN ppg_qualis.tipo_identificador_veiculo tipoIdentificador " +
				"	ON tipoIdentificador.id_tipo_identificador = identificadorVeiculo.id_tipo_identificador " +
				"JOIN ppg_qualis.veiculo_publicacao veiculo " +
				"	ON identificadorveiculo.id_veiculo_publicacao = veiculo.id_veiculo_publicacao " +
				"WHERE identificadorVeiculo.cd_identificador_veiculo = :codigoIdenRegistrado " +
				"AND tipoIdentificador.id_tipo_identificador = :idTipoIden ";
			if (!ValidatorUtil.isEmpty(nmVeiculo))
				sql += "AND veiculo.ds_titulo_padronizado = :nmVeiculo ";
		} else {
			sql += "SELECT COUNT(*) " +
				"FROM ppg_qualis.veiculo_publicacao veiculo " +
				"WHERE veiculo.ds_titulo_padronizado = :nmVeiculo ";
		}
				
		Query q = getEntityManager().createNativeQuery(sql);
		if (!ValidatorUtil.isEmpty(codigoIdenRegistrado)){
			q.setParameter("codigoIdenRegistrado", codigoIdenRegistrado);
			q.setParameter("idTipoIden", idTipoIden);
		}
		
		if(!ValidatorUtil.isEmpty(nmVeiculo))
			q.setParameter("nmVeiculo", nmVeiculo);
		
		Long resultado = ((BigDecimal)q.getSingleResult()).longValue();
		
		if (resultado == 0)
			return false;
		
		if (ValidatorUtil.isEmpty(codigoIdenRegistrado)){
			sql = "SELECT COUNT(*) " +
				"FROM ppg_qualis.veiculo_publicacao veiculo " +
				"JOIN ppg_qualis.identificador_veiculo ident " +
				"	ON ident.id_veiculo_publicacao = veiculo.id_veiculo_publicacao " +
				"WHERE veiculo.ds_titulo_padronizado = :nmVeiculo ";
			
			Query q2 = getEntityManager().createNativeQuery(sql);
			q2.setParameter("nmVeiculo", nmVeiculo);
			
			Long resultadoIdent = ((BigDecimal) q.getSingleResult()).longValue();
			return (resultado == resultadoIdent);
		}
		
		return (resultado > 0);			
	}
	/**
	 * Verifica se o coordenador ja tem interesse cadastrado na solicitação
	 * 
	 * @param idSolicitacao
	 * @param idRelacionamento
	 * @return
	 */
	public boolean coordenadorInteressadoSolicitacao(Long idSolicitacao, Long idRelacionamento){
		
		String sql = " SELECT count(*) FROM PPG_GESTAO.interessado_solicitacao interessado" +
					 " WHERE interessado.id_solicitacao = :idSolicitacao " +
					 " AND interessado.id_relacionamento = :idRelacionamento ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idSolicitacao", idSolicitacao);
		q.setParameter("idRelacionamento", idRelacionamento);
		
		Long resultado = ((BigDecimal) q.getSingleResult()).longValue();
		
		return (resultado > 0);
		
	}
	
	/**
	 * Recupera os títulos de obras pelo número serial
	 * 
	 * @param issn
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public List<String> findTitulosByISSN(String issn) throws IOException, SQLException{
		
				
		String sql = " SELECT tx_valor FROM PPG_ISSN.issn_registro " +
					 " WHERE nr_tag = :idTituloChave AND cd_campo = :idCodigo AND rownum <= :maxTitulosSugeridos AND id_lider IN " + 
					 	" (SELECT id_lider FROM PPG_ISSN.issn_registro WHERE nr_tag = :idTagISSN AND " +
					 	" cd_campo = :idCodigo AND rownum <= :maxTitulosSugeridos AND tx_valor like :issn) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTituloChave", TITULO_CHAVE);
		q.setParameter("idTagISSN", TAG_ISSN);
		q.setParameter("idCodigo", NM_CODIGO);
		q.setParameter("issn", issn);
		q.setParameter("maxTitulosSugeridos", MAXIMO_TITULOS_SUGERIDOS);
		q.setMaxResults(MAXIMO_TITULOS_SUGERIDOS);
		
 		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
 		
 		List<String> resultado = new ArrayList<String>();
 		
 		for (Object obj : lista){
 			resultado.add(parseString(obj));
 		}
		
		return resultado;
	}

}
