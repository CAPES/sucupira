package br.gov.capes.sucupira.qualis.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.qualis.dominio.HistoricoAlteracaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.IdentificadorVeiculo;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class HistoricoAlteracaoVeiculoDao extends GenericDao{
	
	/**
	 * Recupera o histórico de alteração de um veículo de publicação.
	 * 
	 * @param idVeiculo
	 * @return
	 */
	public List<HistoricoAlteracaoVeiculo> findByVeiculo(long idVeiculo){
		String hql = "SELECT h.id, h.identificadorAnterior, h.identificadorAtual, " +
				"h.tituloAnterior, h.tituloAtual, h.dhUltimaAlteracao " +
				"FROM HistoricoAlteracaoVeiculo h " +
				"JOIN h.veiculo veiculo " +
				"WHERE veiculo.id = :idVeiculo " +
				"ORDER BY h.dhUltimaAlteracao DESC, h.id DESC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idVeiculo", idVeiculo);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<HistoricoAlteracaoVeiculo> historico = new ArrayList<HistoricoAlteracaoVeiculo>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			HistoricoAlteracaoVeiculo h = new HistoricoAlteracaoVeiculo();
			h.setId(parseLong(obj[i++]));
			h.setIdentificadorAnterior(parseString(obj[i++]));
			h.setIdentificadorAtual(parseString(obj[i++]));
			h.setTituloAnterior(parseString(obj[i++]));
			h.setTituloAtual(parseString(obj[i++]));
			h.setDhUltimaAlteracao(parseDate(obj[i++]));
			
			historico.add(h);
		}
		
		return historico;
	}
	
	/**
	 * 
	 * @param titulo
	 * @param issn
	 * @param idVeiculo
	 * @param historico
	 * @param situacao 
	 * @param paginacao
	 * @return
	 */
	public List<VeiculoPublicacao> findByTituloIssn(String titulo, String issn, Long idVeiculo, boolean historico, boolean checkAtivos, boolean situacao, PaginacaoListagem paginacao){
		boolean whereIssn = ValidatorUtil.isNotEmpty(issn);
		boolean whereTitulo = ValidatorUtil.isNotEmpty(titulo);
		boolean whereIdVeiculo = ValidatorUtil.isNotEmpty(idVeiculo);
		boolean whereHistorico = historico;
		
		String translateComAcento = "ÂÀÁÄÃâãàáäÊÈÉËêèéëÎÍÌÏîíìïÔÕÒÓÖôõòóöÛÙÚÜûúùüÇçÑñÝŸýÿ";
		String translateSemAcento = StringUtil.normaliza(translateComAcento);
		
		String tituloVeiculo = whereTitulo ? StringUtil.normaliza(titulo).trim().toUpperCase() : titulo;
		String issnVeiculo = whereIssn ? issn.trim().toUpperCase() : issn;
		
		String select = "SELECT /*+PARALLEL(optimizer_index_caching,20)*/ " + 
				(historico ? "DISTINCT(v.id_veiculo_publicacao) " : "v.id_veiculo_publicacao ") + ", v.ds_titulo_padronizado, " +
				"i.id_identificador_veiculo, i.cd_identificador_veiculo, v.IN_ATIVO, issnPrincipal.id_identificador_veiculo AS idIssnPrincipal ";
		
		String sql = "FROM ppg_qualis.veiculo_publicacao v " +
				(historico ? "LEFT JOIN ppg_qualis.historico_alteracao_veiculo h ON h.id_veiculo_publicacao = v.id_veiculo_publicacao " : "") +
				"LEFT JOIN ppg_qualis.identificador_veiculo i " +
				"	ON i.id_identificador_veiculo = v.id_identificador_veiculo " +
				"LEFT JOIN ppg_qualis.identificador_veiculo issnPrincipal " +
				"	ON v.id_veiculo_publicacao = issnPrincipal.id_veiculo_publicacao " +
				"WHERE 1 = 1 ";
		
		if(whereTitulo && !whereHistorico)
			sql += "AND (" +
					"	translate(TRIM(UPPER(v.ds_titulo_padronizado)), '" + translateComAcento + "','" + translateSemAcento + "') LIKE :titulo " +
					"	OR translate(TRIM(UPPER(v.ds_titulo_padronizado_ascii)), '" + translateComAcento + "','" + translateSemAcento + "') LIKE :titulo " +
					")";
		
		if(whereTitulo && whereHistorico)
			sql += "AND (" +
					"	translate(TRIM(UPPER(v.ds_titulo_padronizado)), '" + translateComAcento + "','" + translateSemAcento + "') LIKE :titulo " +
					"   OR translate(TRIM(UPPER(h.DS_TITULO_ANTERIOR)), '" + translateComAcento + "','" + translateSemAcento + "') LIKE :titulo " +
					"	OR translate(TRIM(UPPER(h.DS_TITULO_ATUAL)), '" + translateComAcento + "','" + translateSemAcento + "') LIKE :titulo " +
					") ";
		
		if(whereIssn && !whereHistorico)
			sql += "AND TRIM(UPPER(i.cd_identificador_veiculo)) = :issn ";
		
		if(whereIssn && whereHistorico)
			sql += "AND (" +
					"	TRIM(UPPER(i.cd_identificador_veiculo)) = :issn " +
					"	OR TRIM(UPPER(h.CD_IDENTIFICADOR_ANTERIOR)) = :issn " +
					"	OR TRIM(UPPER(h.CD_IDENTIFICADOR_ATUAL)) = :issn" +
					") ";
		
		if(whereIdVeiculo)
			sql += "AND v.id_veiculo_publicacao = :idVeiculo ";
		
		if(checkAtivos)
		    sql += "AND v.IN_ATIVO = :situacao ";
		
		sql += "ORDER BY v.ds_titulo_padronizado";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+tituloVeiculo+"%");
		
		if(whereIssn)
			q.setParameter("issn", issnVeiculo);
		
		if(whereIdVeiculo)
			q.setParameter("idVeiculo", idVeiculo);
		
		if(checkAtivos)
		    q.setParameter("situacao", situacao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT v.id_veiculo_publicacao) " + sql);
			
			if(whereTitulo)
				count.setParameter("titulo", "%"+tituloVeiculo+"%");
			
			if(whereIssn)
				count.setParameter("issn", issnVeiculo);
			
			if(whereIdVeiculo)
				count.setParameter("idVeiculo", idVeiculo);
			
			if(checkAtivos)
				count.setParameter("situacao", situacao);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<VeiculoPublicacao> veiculos = new ArrayList<VeiculoPublicacao>();
		
		for(int i = 0; i < lista.size(); i++){
			VeiculoPublicacao v = new VeiculoPublicacao();
			v.setIdentificador(new IdentificadorVeiculo());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			v.setId(parseLong(obj[j++]));
			v.setTitulo(parseString(obj[j++]).trim());
			v.getIdentificador().setId(parseLong(obj[j++]));
			v.getIdentificador().setCodigo(parseString(obj[j++]));
			v.setAtivo(parseBoolean(obj[j++]));
			
			Long idIssnPrincipal = parseLong(obj[j++]);
			if(ValidatorUtil.isNotEmpty(idIssnPrincipal) && v.getIdentificador().getId() == idIssnPrincipal)
				v.setPrincipal(true);
			
			veiculos.add(v);
		}
		
		return veiculos;
	}
	
}