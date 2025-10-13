package br.gov.capes.sucupira.gestaoppg.solicitacoes.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.sucupira.gestaoppg.dominio.HistoricoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.InteressadoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoFinanciador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;

/**
 * Realiza as consultas que diz respeito as solicitações de financiador
 * 
 * @author Thalisson Muriel
 *
 */
public class SolicitacaoFinanciadorDao extends GenericDao {
	
	//Select que recupera alterações de status mais recentes das solicitações.
	private final static String STATUS_SOLICITACAO = 
			"(" +
				"SELECT " +
				"	s.id_solicitacao AS ID_SOLICITACAO, " +
				"	s.ST_SOLICITACAO_ALTERACAO AS ID_SITUACAO " +
				"FROM ppg_gestao.sol_alteracao_situacao s " +
				"INNER JOIN (" +
				"	SELECT " +
				"		s.id_solicitacao AS ID_SOL, " +
				"		MAX(s.id_sol_alteracao_situacao) AS MAX_SIT " +
				"	FROM ppg_gestao.sol_alteracao_situacao s " +
				"	GROUP BY s.id_solicitacao" +
				") situacao ON s.id_solicitacao = situacao.ID_SOL " +
				"WHERE situacao.MAX_SIT = s.id_sol_alteracao_situacao" +
			")";
	
	/**
	 * Verifica se já existe alguma solicitação de cadastro de financiador
	 * 
	 * @param cnpj
	 * @param idPrograma
	 * @return
	 * @throws Exception 
	 */
	public boolean existeSolicitacaoFinanciadorCoordenadorProgramaProReitor(String documento, Long idPrograma, Long idIes) throws DAOException{
		try {
			String sql = "SELECT COUNT(solicitacao.id_solicitacao_agencia_fomento) " +
					"FROM ppg_gestao.solicitacao_agencia_fomento solicitacao " +
					"LEFT JOIN ppg_gestao.sol_agencia_fomento_pj dados_pj ON " +
					"	dados_pj.id_sol_agencia_fomento_pj = solicitacao.id_solicitacao_agencia_fomento " +
					"LEFT JOIN ppg_gestao.sol_agencia_fomento_pf dados_pf ON " +
					"	dados_pf.id_sol_agencia_fomento_pf = solicitacao.id_solicitacao_agencia_fomento " +
					"INNER JOIN ppg_gestao.solicitacao_alteracao solCoordenadorProReitor ON " +
					"	solicitacao.id_solicitacao = solCoordenadorProReitor.id_solicitacao " +
					
					"INNER JOIN corporativo.relacionamento_pessoa rel_pessoa ON " +
					"	(rel_pessoa.id_relacionamento = solCoordenadorProReitor.id_relacionamento) " +
					"INNER JOIN corporativo.papel_pessoa super_papel ON " +
					"	(super_papel.id_papel_pessoa = rel_pessoa.id_super_papel) " +
					"INNER JOIN corporativo.papel_pessoa sub_papel ON " +
					"	(sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel) ";
					
			if (idPrograma != null && idPrograma > 0)
				sql +=	"INNER JOIN ppg_gestao.programa_instituicao_ensino pIes ON " +
						"	(solCoordenadorProReitor.ID_PROGRAMA_INSTITUICAO_ENSINO = pIes.ID_PROGRAMA_INSTITUICAO_ENSINO) ";
					
			sql +=	"INNER JOIN " + STATUS_SOLICITACAO + " status ON " +
					"	solicitacao.id_solicitacao = status.id_solicitacao " +
					"WHERE status.id_situacao != :status " +
					" AND (dados_pf.ds_identificador_registrado = :documento OR dados_pj.ds_identificador_registrado = :documento) " +
					" AND sub_papel.id_tipo_papel = :papel ";
			
			if(idPrograma != null && idPrograma > 0)
				sql += "AND pIes.id_programa = :idPrograma ";
			
			if(idIes != null && idIes > 0)
				sql += "AND super_papel.id_pessoa = :idIes ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("status", StatusSolicitacao.RECUSADA);
			q.setParameter("documento", documento);
			
			if(idPrograma != null && idPrograma > 0) {
				q.setParameter("idPrograma", idPrograma);
				q.setParameter("papel", TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA);
			} else if(idIes != null && idIes > 0) {
				q.setParameter("idIes", idIes);
				q.setParameter("papel", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
			}
			
			Long solicitacoes = ((BigDecimal)q.getSingleResult()).longValue();
			
			if(solicitacoes > 0)
				return true;
			else
				return false;
		} catch (Exception e) {
			throw new DAOException(e);
		}
	}
	
	
	/**
	 * Verifica se já existe um interessado de cadastro de financiador
	 * 
	 * @param cnpj
	 * @param idPrograma
	 * @return
	 * @throws Exception 
	 */
	public boolean existeInteressado(String cnpj, Long idInteressado) throws DAOException{
		try {
			String sql = "SELECT COUNT(interessado.id_interessado_solicitacao) " +
					" FROM ppg_gestao.interessado_solicitacao interessado" +
					" INNER JOIN ppg_gestao.solicitacao_agencia_fomento solicitacao" +
					"	ON solicitacao.id_solicitacao = interessado.id_solicitacao" +
					" INNER JOIN " + STATUS_SOLICITACAO + " status ON " +
					"	solicitacao.id_solicitacao = status.id_solicitacao " +
					
					" WHERE status.id_situacao != :status AND " +
					" interessado.id_solicitacao = :idSolicitacao " +
					" AND interessado.id_coordenador_interessado = :idInteressado";
			
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("status", StatusSolicitacao.RECUSADA);
			
			Long idSol = findPrimaryKeyByCnpj(cnpj,null); 
			if(idSol == 0){
				return false;
			}
			
			q.setParameter("idSolicitacao", idSol);
			q.setParameter("idInteressado", idInteressado);
			Long solicitacoes = 0l;
			solicitacoes = ((BigDecimal)q.getSingleResult()).longValue();
			
			if(solicitacoes > 0)
				return true;
			else
				return false;
		} catch (Exception e) {
			throw new DAOException(e);
		}
	}
	
	
	/**
	 * Verifica se já existe alguma solicitação de cadastro de financiador
	 * 
	 * @param cnpj
	 * @param idPrograma
	 * @return
	 * @throws Exception 
	 */
	public boolean existeSolicitacaoFinanciadorRecusadaPrograma(String cnpj, Long idPrograma) throws DAOException{
		try {
			String sql = "SELECT COUNT(solicitacao.id_solicitacao_agencia_fomento) " +
					"FROM ppg_gestao.solicitacao_agencia_fomento solicitacao " +
					"INNER JOIN corporativo_pre.papel_pessoa papelPessoa ON " +
					"	solicitacao.id_papel_pessoa = papelPessoa.id_papel_pessoa " +
					"INNER JOIN corporativo.tipo_papel_pessoa tipoPapel ON " +
					"	papelPessoa.id_tipo_papel = tipoPapel.id_tipo_papel " +
					"INNER JOIN corporativo_pre.pessoa pessoa ON " +
					"	papelPessoa.id_pessoa = pessoa.id_pessoa " +
					"INNER JOIN corporativo_pre.identificador_registrado identificador ON " +
					"	pessoa.id_pessoa = identificador.id_pessoa " +
					"INNER JOIN ppg_gestao.solicitacao_alteracao solCoordenadorProReitor ON " +
					"	solicitacao.id_solicitacao = solCoordenadorProReitor.id_solicitacao " +
					
					
					"INNER JOIN corporativo.relacionamento_pessoa rel_pessoa ON " +
					"	(rel_pessoa.id_relacionamento = solCoordenadorProReitor.id_relacionamento) " +
					"INNER JOIN corporativo.papel_pessoa super_papel ON " +
					"	(super_papel.id_papel_pessoa = rel_pessoa.id_super_papel) " +
					
					"INNER JOIN ppg_gestao.programa_instituicao_ensino pIes ON " +
					"	(solCoordenadorProReitor.id_programa_instituicao_ensino = pIes.id_programa_instituicao_ensino) " +
					
					"INNER JOIN " + STATUS_SOLICITACAO + " status ON " +
					"	solicitacao.id_solicitacao = status.id_solicitacao " +
					"WHERE tipoPapel.id_tipo_papel = :tipoPapel AND " +
					"status.id_situacao = :status AND " +
					"identificador.ds_identificador_registrado = :numero ";
			
			if(idPrograma != null && idPrograma > 0)
				sql += "AND pIes.id_programa = :idPrograma ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("tipoPapel", TipoPapelPessoa.TIPO_PAPEL_FINANCIADOR);
			q.setParameter("status", StatusSolicitacao.RECUSADA);
			q.setParameter("numero", cnpj);
			
			if(idPrograma != null && idPrograma > 0)
				q.setParameter("idPrograma", idPrograma);
			
			Long solicitacoes = ((BigDecimal)q.getSingleResult()).longValue();
			
			if(solicitacoes > 0)
				return true;
			else
				return false;
		} catch (Exception e) {
			throw new DAOException(e);
		}
	}
	
	
	
	
	
	/**
	 * Verifica se já existe alguma solicitação de cadastro de financiador
	 * 
	 * @param cnpj
	 * @param idPrograma
	 * @return
	 * @throws Exception 
	 */
	public boolean existeSolicitacaoFinanciadorRecusadaIes(String cnpj, Long idIes) throws DAOException{
		try {
			String sql = "SELECT COUNT(solicitacao.id_solicitacao_agencia_fomento) " +
					"FROM ppg_gestao.solicitacao_agencia_fomento solicitacao " +
					"INNER JOIN corporativo_pre.papel_pessoa papelPessoa ON " +
					"	solicitacao.id_papel_pessoa = papelPessoa.id_papel_pessoa " +
					"INNER JOIN corporativo.tipo_papel_pessoa tipoPapel ON " +
					"	papelPessoa.id_tipo_papel = tipoPapel.id_tipo_papel " +
					"INNER JOIN corporativo_pre.pessoa pessoa ON " +
					"	papelPessoa.id_pessoa = pessoa.id_pessoa " +
					"INNER JOIN corporativo_pre.identificador_registrado identificador ON " +
					"	pessoa.id_pessoa = identificador.id_pessoa " +
					"INNER JOIN ppg_gestao.solicitacao_alteracao solCoordenadorProReitor ON " +
					"	solicitacao.id_solicitacao = solCoordenadorProReitor.id_solicitacao " +
					
					
					"INNER JOIN corporativo.relacionamento_pessoa rel_pessoa ON " +
					"	(rel_pessoa.id_relacionamento = solCoordenadorProReitor.id_relacionamento) " +
					"INNER JOIN corporativo.papel_pessoa super_papel ON " +
					"	(super_papel.id_papel_pessoa = rel_pessoa.id_super_papel) " +
					"INNER JOIN corporativo.papel_pessoa sub_papel ON " +
					"	(sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel) " +
					
					
					"INNER JOIN " + STATUS_SOLICITACAO + " status ON " +
					"	solicitacao.id_solicitacao = status.id_solicitacao " +
					"WHERE tipoPapel.id_tipo_papel = :tipoPapel AND " +
					" status.id_situacao = :status AND " +
					" identificador.ds_identificador_registrado = :numero " +
					"  AND sub_papel.id_tipo_papel = :proReitor ";
			
			if(idIes != null && idIes > 0)
				sql += "AND super_papel.id_pessoa = :idIes ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("tipoPapel", TipoPapelPessoa.TIPO_PAPEL_FINANCIADOR);
			q.setParameter("status", StatusSolicitacao.RECUSADA);
			q.setParameter("numero", cnpj);
			q.setParameter("proReitor", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
			
			if(idIes != null && idIes > 0)
				q.setParameter("idIes", idIes);
			
			Long solicitacoes = ((BigDecimal)q.getSingleResult()).longValue();
			
			if(solicitacoes > 0)
				return true;
			else
				return false;
		} catch (Exception e) {
			throw new DAOException(e);
		}
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	/**
	 * Recupera o identificador da solicitação de acordo com o cnpj do financiador
	 * 
	 * @param cnpj
	 * @return
	 */
	public long findPrimaryKeyByCnpj(String cnpj, Long tipoSolicitante){
		String sql = "SELECT solicitacao.id_solicitacao " +
				"FROM ppg_gestao.solicitacao_agencia_fomento solicitacao " +
				"INNER JOIN ppg_gestao.solicitacao_alteracao solAlt on solAlt.id_solicitacao =  solicitacao.id_solicitacao " +
				"INNER JOIN corporativo.relacionamento_pessoa rel on rel.id_relacionamento = solAlt.id_relacionamento " +
				"INNER JOIN corporativo.papel_pessoa sub_papel on sub_papel.id_papel_pessoa = rel.id_sub_papel " +				
				"INNER JOIN corporativo_pre.papel_pessoa papelPessoa ON " +
				"	solicitacao.id_papel_pessoa = papelPessoa.id_papel_pessoa " +
				"INNER JOIN corporativo.tipo_papel_pessoa tipoPapel ON " +
				"	papelPessoa.id_tipo_papel = tipoPapel.id_tipo_papel " +
				"INNER JOIN corporativo_pre.pessoa pessoa ON " +
				"	papelPessoa.id_pessoa = pessoa.id_pessoa " +
				"INNER JOIN corporativo_pre.identificador_registrado identificador ON " +
				"	pessoa.id_pessoa = identificador.id_pessoa " +
				"INNER JOIN " + STATUS_SOLICITACAO + " status ON " +
				"	solicitacao.id_solicitacao = status.id_solicitacao " +
				"WHERE tipoPapel.id_tipo_papel = :tipoPapel AND " +
				"status.id_situacao != :status AND " +
				"identificador.ds_identificador_registrado = :numero ";
		
		if(tipoSolicitante != null && tipoSolicitante >0) {
			sql +=" AND sub_papel.id_tipo_papel = :tipoSolicitante ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("tipoPapel", TipoPapelPessoa.TIPO_PAPEL_FINANCIADOR);
		q.setParameter("status", StatusSolicitacao.RECUSADA);
		q.setParameter("numero", cnpj);
		
		if(tipoSolicitante != null && tipoSolicitante >0) {
			q.setParameter("tipoSolicitante", tipoSolicitante);
		}
		
		try{
			return ((BigDecimal)q.getSingleResult()).longValue();
		}catch (NoResultException e) {
			return 0;
		}
	}
	
	
	/**
	 * Recupera o identificador da solicitação de acordo com o cnpj do financiador
	 * 
	 * @param cnpj
	 * @return
	 */
	public long findPrimaryKeyPapelByIdentificador(String cnpj, long tipoIdentificador){
		String sql = " SELECT papelPessoa.id_papel_pessoa " +
				" FROM  corporativo_pre.papel_pessoa papelPessoa "+
				" INNER JOIN corporativo.tipo_papel_pessoa tipoPapel ON " +
				"	papelPessoa.id_tipo_papel = tipoPapel.id_tipo_papel " +
				" INNER JOIN corporativo_pre.pessoa pessoa ON " +
				"	papelPessoa.id_pessoa = pessoa.id_pessoa " +
				" INNER JOIN corporativo_pre.identificador_registrado identificador ON " +
				"	pessoa.id_pessoa = identificador.id_pessoa " +
				" WHERE tipoPapel.id_tipo_papel = :tipoPapel AND " +
				" identificador.ds_identificador_registrado = :numero and identificador.id_tipo_identificador = :tipoIdentificador ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("tipoPapel", TipoPapelPessoa.TIPO_PAPEL_FINANCIADOR);
		q.setParameter("numero", cnpj);
		q.setParameter("tipoIdentificador", tipoIdentificador);
		
		List<BigDecimal> ids = (List<BigDecimal>) q.getResultList();
		if(ValidatorUtil.isNotEmpty(ids)) {
			return ids.get(0).longValue();
		}
		return 0L;
	}
	
	/**
	 * Recupera o site do financiador de acordo com seu cnpj
	 * 
	 * @param cnpj
	 * @return
	 */
	public String findSiteByCnpj(String cnpj){
		String sql = "SELECT site.ds_url " +
				"FROM corporativo_pre.endereco_url site " +
				"INNER JOIN corporativo_pre.pessoa pessoa ON " +
				"	site.id_pessoa = pessoa.id_pessoa " +
				"INNER JOIN corporativo_pre.identificador_registrado identificador ON " +
				"	pessoa.id_pessoa = identificador.id_pessoa " +
				"WHERE identificador.ds_identificador_registrado = :numero ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("numero", cnpj);
		
		@SuppressWarnings("unchecked")
		List<String> sites = q.getResultList();
		
		if(sites != null && !sites.isEmpty())
			return sites.get(0);
		else
			return "";
	}
	
	/**
	 * Recupera a solicitacao do financiador de acordo com seu cnpj
	 * 
	 * @param cnpj
	 * @return
	 */
	public SolicitacaoFinanciador findSolicitacaoByCnpj(String cnpj){
		String sql = "SELECT solicitacao " +
				"FROM SolicitacaoFinanciador solicitacao" +
				"WHERE solicitacao.papelPessoa.pessoa.dsIdentificadorRegistrado = :numero ";
		
		Query q = getEntityManager().createQuery(sql);
		
		q.setParameter("numero", cnpj);
		
		@SuppressWarnings("unchecked")
		List<SolicitacaoFinanciador> sol = q.getResultList();
		
		if(sol != null && !sol.isEmpty())
			return sol.get(0);
		else
			return null;
	}	
	
	/**
	 * Retorna a quantidade se solicitações pendentes de homologação da CAPES
	 * 
	 * @return
	 */
	public long qtdSolicitacoesPendentesHomologacaoCapes(){
		String sql = "SELECT COUNT(solicitacao.id_solicitacao_agencia_fomento) " +
			"FROM ppg_gestao.solicitacao_agencia_fomento solicitacao " +
			"INNER JOIN " + STATUS_SOLICITACAO + " status ON " +
			"	solicitacao.id_solicitacao_agencia_fomento = status.id_solicitacao " +
			"WHERE status.id_situacao = :status";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("status", StatusSolicitacao.AUTORIZADA);
		
		return ((BigDecimal)q.getSingleResult()).longValue();
	}
	
	/**
	 * Responsável por recuperar os interessados na solicitação do cadastro do financiador
	 * 
	 * @param idSolicitacao
	 * @return
	 */
	public Collection<InteressadoSolicitacao> findInteressados(long idSolicitacao, long idTipoSolicitante){
		String hql = "SELECT DISTINCT(interessado), email.dsCorreioEletronico " +
				"FROM InteressadoSolicitacao interessado, " +
				"CorreioEletronico email " +
				"INNER JOIN interessado.solicitacao solicitacao " +
				"INNER JOIN interessado.relacionamento relacionamento " +				
				"INNER JOIN relacionamento.subPapel papel " +
				"INNER JOIN papel.tipoPapel tipoPapel " +
				"INNER JOIN papel.pessoa pessoa " +
				"WHERE email.pessoa.id = pessoa.id AND " +
				"solicitacao.id = :idSolicitacao AND " +
				"email.inPrincipalFinalidade = 'S' " +
				" AND tipoPapel.id = :idTipoSolicitante  " +
				"ORDER BY interessado.dataSolicitacao DESC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSolicitacao", idSolicitacao);
		q.setParameter("idTipoSolicitante", idTipoSolicitante);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<InteressadoSolicitacao> interessados = new ArrayList<InteressadoSolicitacao>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[])lista.get(i);
			
			InteressadoSolicitacao h = (InteressadoSolicitacao)obj[0];
			h.setEmail((String)obj[1]);
			
			if( ! interessados.contains(h)) {
				interessados.add(h);
			}
			
		}
		
		return interessados;
	}
	
	
	public Collection<InteressadoSolicitacao> findInteressados(String identificador, Long idTipoPapel){
		String hql = "SELECT DISTINCT(interessado), email.dsCorreioEletronico " +
				"FROM InteressadoSolicitacao interessado, SolicitacaoFinanciador solicitacaoFinanciador, " +
				"CorreioEletronico email " +
				"INNER JOIN interessado.solicitacao solicitacao " +
				"INNER JOIN solicitacao.relacionamento relacionamento " +				
				"INNER JOIN relacionamento.subPapel papel " +
				"INNER JOIN papel.tipoPapel tipoPapel "+
				"INNER JOIN papel.pessoa pessoa " +
				"WHERE solicitacaoFinanciador.solicitacao.id = solicitacao.id and email.pessoa.id = pessoa.id AND " +
				" solicitacaoFinanciador.papelPessoa.pessoa.dsIdentificadorRegistrado = :identificador AND " +
				" email.inPrincipalFinalidade = 'S' AND " +
				" email.finalidadeEndereco.id = :tipoContato " +
				" AND tipoPapel.id = :idTipoPapel "+
				" ORDER BY interessado.dataSolicitacao DESC   ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("identificador", identificador);
		q.setParameter("tipoContato", TipoFinalidadeEndereco.CONTATO);
		q.setParameter("idTipoPapel", idTipoPapel);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<InteressadoSolicitacao> interessados = new ArrayList<InteressadoSolicitacao>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[])lista.get(i);
			
			InteressadoSolicitacao h = (InteressadoSolicitacao)obj[0];
			h.setEmail((String)obj[1]);
			
			if( ! interessados.contains(h)) {
				interessados.add(h);
			}
			
		}
		
		return interessados;
	}
	
	
	
	/**
	 * Responsável por recuperar o historico de situações de uma solicitação
	 * 
	 * @param idSolicitacao
	 * @return
	 */
	public Collection<HistoricoSolicitacao> findHistorico(long idSolicitacao){
		String hql = "SELECT DISTINCT(historico) " +
				" FROM SolicitacaoFinanciador sol " +
				" JOIN sol.solicitacao.historicoSolicitacao historico " +
				" WHERE sol.id = :idSolicitacao " +
				" ORDER BY historico.dataCadastro DESC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSolicitacao", idSolicitacao);
		return q.getResultList();
	}
	
	/**
	 * Responsável por recuperar o historico de situações de uma solicitação
	 * 
	 * @param idSolicitacao
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public Collection<HistoricoSolicitacao> findHistoricoSolicitacao(long idSolicitacao){
		String hql = "SELECT DISTINCT(historico) " +
				"FROM HistoricoSolicitacao historico " +
				"WHERE historico.solicitacao.id = :idSolicitacao " +
				"ORDER BY historico.dataCadastro DESC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSolicitacao", idSolicitacao);
		return q.getResultList();
	}
	
	/**
	 * Responsável por recuperar o identificador registrado pelo identificador da pessoa passado
	 * como parâmetro
	 * 
	 * @param idPessoa
	 * @return
	 */
	public IdentificadorRegistradoPre findIdentificadorByIdPessoa(long idPessoa){
		String hql = " SELECT identificador " +
					 " FROM IdentificadorRegistradoPre identificador " +
					 " WHERE identificador.pessoa.id = :idPessoa ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		
		return (IdentificadorRegistradoPre) q.getSingleResult();
	}
	
	
	public Long findSolicitacaoExistenteEmProgresso(String numeroIdentificador, Long tipoIdentificador) throws DAOException {
		try {
			String sql = " SELECT distinct solCoordenadorProReitor.id_solicitacao " +
					" FROM ppg_gestao.solicitacao_agencia_fomento solicitacao " +
					
					"LEFT JOIN ppg_gestao.sol_agencia_fomento_pj dados_pj ON " +
					"	dados_pj.id_sol_agencia_fomento_pj = solicitacao.id_solicitacao_agencia_fomento " +
					"LEFT JOIN ppg_gestao.sol_agencia_fomento_pf dados_pf ON " +
					"	dados_pf.id_sol_agencia_fomento_pf = solicitacao.id_solicitacao_agencia_fomento " +
					" INNER JOIN ppg_gestao.solicitacao_alteracao solCoordenadorProReitor ON " +
					"	solicitacao.id_solicitacao = solCoordenadorProReitor.id_solicitacao " +
					" INNER JOIN corporativo.relacionamento_pessoa rel_pessoa ON " +
					"	(rel_pessoa.id_relacionamento = solCoordenadorProReitor.id_relacionamento) " +
					
					" INNER JOIN " + STATUS_SOLICITACAO + " status ON " +
					"	solicitacao.id_solicitacao = status.id_solicitacao " +
					" WHERE status.id_situacao != :status " +
					" AND (	" +
					"		(dados_pf.ds_identificador_registrado = :numero AND dados_pf.id_tp_identificador_registrado = :tipoIdentificador) OR " +
					"		(dados_pj.ds_identificador_registrado = :numero AND dados_pj.id_tp_identificador_registrado = :tipoIdentificador) " +
					"	  )";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("status", StatusSolicitacao.RECUSADA);
			q.setParameter("numero", numeroIdentificador);
			q.setParameter("tipoIdentificador", tipoIdentificador);		
			
			
			List<BigDecimal> solicitacoes = ((List<BigDecimal>)q.getResultList());			
			if( ! ValidatorUtil.isEmpty(solicitacoes)) {
				return	solicitacoes.get(0).longValue();
			}
			return null;
			
		} catch (Exception e) {
			throw new DAOException(e);
		}
	}
	

}
