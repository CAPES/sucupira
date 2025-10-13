package br.gov.capes.sucupira.qualis.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_qualis.adapter.dao.IVeiculoPublicacaoDao;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.qualis.dominio.AcessoVeiculoPublicacao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.IdentificadorVeiculo;
import br.gov.capes.sucupira.qualis.dominio.SituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.SugestaoClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.TipoIdentificadorVeiculoPublicacao;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;

/**
 * Responsável realizar as consultas que diz respeito aos veículos de publicação.
 *
 * @author Thalisson Muriel
 *
 */
public class VeiculoPublicacaoQualisDao extends QualisDao implements IVeiculoPublicacaoDao{
	
	private static final long serialVersionUID = 4289722801896824594L;

	/**
	 * Responsável por recuperar o identificador de um veículo de publicação.
	 * 
	 * @param idVeiculo
	 * @return
	 */
	public IdentificadorVeiculo findIdentificadorByVeiculo(long idVeiculo){
		String hql = "SELECT i " +
				"FROM IdentificadorVeiculo i " +
				"WHERE i.veiculo.id = :idVeiculo";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idVeiculo", idVeiculo);
		
		@SuppressWarnings("unchecked")
		List<Object> list = q.getResultList();
		
		IdentificadorVeiculo identificador = new IdentificadorVeiculo();
		
		if(! list.isEmpty())
			identificador = (IdentificadorVeiculo) list.get(0);
		
		return identificador;
	}
	
	public VeiculoPublicacao findByVeiculo(long idVeiculo){
		try {
			String sql = "SELECT identificador.id_identificador_veiculo, identificador.cd_identificador_veiculo, " +
					"veiculo.id_veiculo_publicacao, veiculo.ds_titulo_padronizado " +
					"FROM ppg_qualis.identificador_veiculo identificador " +
					"JOIN ppg_qualis.veiculo_publicacao veiculo " +
					"	ON identificador.id_veiculo_publicacao = veiculo.id_veiculo_publicacao " +
					"WHERE veiculo.id_veiculo_publicacao = :idVeiculo";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idVeiculo", idVeiculo);
			
			VeiculoPublicacao veiculo = new VeiculoPublicacao();
			veiculo.setIdentificador(new IdentificadorVeiculo());
			
			Object[] obj = (Object[]) q.getSingleResult();
			
			if(ValidatorUtil.isNotEmpty(obj)){
				int i = 0;
				veiculo.getIdentificador().setId(parseLong(obj[i++]));
				veiculo.getIdentificador().setCodigo(parseString(obj[i++]));
				veiculo.setId(parseLong(obj[i++]));
				veiculo.setTitulo(parseString(obj[i++]));
			}
			
			return veiculo;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	public VeiculoPublicacao findVeiculoComIdentificadorVinculadoByIdVeiculo(Long idVeiculo){
		String sql = "SELECT v.id_veiculo_publicacao, v.in_ativo, v.ds_titulo_padronizado, " +
				"issnAssociado.id_identificador_veiculo, issnAssociado.cd_identificador_veiculo, " +
				"issnPrincipal.id_identificador_veiculo AS idIssnPrincipal " +
				 "FROM ppg_qualis.veiculo_publicacao v " +
				 "LEFT JOIN ppg_qualis.identificador_veiculo issnAssociado " +
				 "	ON v.id_identificador_veiculo = issnAssociado.id_identificador_veiculo " +
				 "LEFT JOIN ppg_qualis.identificador_veiculo issnPrincipal " +
				 "	ON v.id_veiculo_publicacao = issnPrincipal.id_veiculo_publicacao " +
				 "WHERE v.id_veiculo_publicacao = :idVeiculo";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idVeiculo", idVeiculo);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			VeiculoPublicacao  v = new VeiculoPublicacao();
			v.setIdentificador(new IdentificadorVeiculo());
			
			int i = 0;
			
			v.setId(parseLong(obj[i++]));
			v.setAtivo(parseBoolean(obj[i++]));
			v.setTitulo(parseString(obj[i++]));
			v.getIdentificador().setId(parseLong(obj[i++]));
			v.getIdentificador().setCodigo(parseString(obj[i++]));
			
			Long idIssnPrincipal = parseLong(obj[i++]);
			if(ValidatorUtil.isNotEmpty(idIssnPrincipal) && v.getIdentificador().getId() == idIssnPrincipal)
				v.setPrincipal(true);
			
			return v;
		}
		
		return null;
	}
	
	/**
	 * Verifica se já existe um veículo cadastrado com o mesmo título.
	 * 
	 * @param idVeiculo
	 * @param titulo
	 * @return
	 */
	public boolean existeVeiculoMesmoTitulo(long idVeiculo, String titulo){
		try {
			String sql = "SELECT COUNT(v.id_veiculo_publicacao) " +
					"FROM ppg_qualis.veiculo_publicacao v " +
					"WHERE v.id_veiculo_publicacao != :idVeiculo " +
					"AND TRIM(UPPER(v.ds_titulo_padronizado)) = :titulo ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idVeiculo", idVeiculo);
			q.setParameter("titulo", titulo.trim().toUpperCase());
			
			Long veiculos = parseLong(q.getSingleResult());
			
			if(veiculos > 0)
				return true;
			else
				return false;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Verifica se já existe um veículo cadastrado com o mesmo issn.
	 * 
	 * @param idVeiculo
	 * @param issn
	 * @return
	 */
	public boolean existeVeiculoMesmoIssn(long idVeiculo, String issn){
		try {
			String sql = "SELECT COUNT(v.id_veiculo_publicacao) " +
					"FROM ppg_qualis.veiculo_publicacao v " +
					"JOIN ppg_qualis.identificador_veiculo i " +
					"	ON v.id_veiculo_publicacao = i.id_veiculo_publicacao " +
					"WHERE v.id_veiculo_publicacao != :idVeiculo " +
					"AND TRIM(UPPER(REPLACE(i.cd_identificador_veiculo, '-'))) = :issn";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idVeiculo", idVeiculo);
			q.setParameter("issn", issn.trim().toUpperCase().replace("-", ""));
			
			Long veiculos = parseLong(q.getSingleResult());
			
			if(veiculos > 0)
				return true;
			else
				return false;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	public boolean existeVeiculoAssociadoTabelaIdentificador(long idVeiculo){
		try {
			String sql = "SELECT COUNT(i.id_veiculo_publicacao) " +
					"FROM ppg_qualis.identificador_veiculo i " +
					"WHERE i.id_veiculo_publicacao = :idVeiculo";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idVeiculo", idVeiculo);
			
			Long veiculos = parseLong(q.getSingleResult());
			
			if(veiculos > 0)
				return true;
			else
				return false;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	public boolean existeVeiculoAssociadoTabelaIdentificador(long idVeiculo, String issn){
		try {
			String sql = "SELECT COUNT(i.id_veiculo_publicacao) " +
					"FROM ppg_qualis.identificador_veiculo i " +
					"WHERE i.id_veiculo_publicacao = :idVeiculo " +
					"AND TRIM(UPPER(REPLACE(i.cd_identificador_veiculo, '-'))) != :issn";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idVeiculo", idVeiculo);
			q.setParameter("issn", issn.trim().toUpperCase().replace("-", ""));
			
			Long veiculos = parseLong(q.getSingleResult());
			
			if(veiculos > 0)
				return true;
			else
				return false;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Responsável por recuperar as publicações de veículos de acordo com o código ou nome.
	 * 
	 * @param nomeCodigo
	 * @return
	 */
	public List<VeiculoPublicacaoAdapter> findByTituloCodigoOtimizado(String nomeCodigo){
		
		String sql = "WITH tb1 AS ( SELECT ID_VEICULO_PUBLICACAO " + 
					" FROM PPG_QUALIS.VEICULO_PUBLICACAO " + 
					" WHERE CONTAINS(DS_TITULO_PADRONIZADO, :nomeCodigo) > 0), " + 
					" tb2 as ( SELECT ID_identificador_veiculo FROM PPG_QUALIS.identificador_veiculo " + 
					" 	WHERE CONTAINS(cd_identificador_veiculo, :nomeCodigo2) > 0) " + 
					" SELECT v.id_veiculo_publicacao, " + 
					" v.ds_titulo_padronizado, i.id_identificador_veiculo, " + 
					" i.cd_identificador_veiculo, i.id_veiculo_publicacao AS id_veiculo_principal " + 
					" 	FROM ppg_qualis.identificador_veiculo i " + 
					" 	JOIN tb1 ON tb1.id_Veiculo_publicacao = I.ID_VEICULO_PUBLICACAO " + 
					" 	JOIN ppg_qualis.veiculo_publicacao v ON i.id_veiculo_publicacao = v.id_veiculo_publicacao " + 
					"		WHERE v.id_tp_subtp_producao = :artigoEmPeriodico " + 
					"		AND v.in_ativo               = 1 " +
					"		AND i.id_tipo_identificador  = :ISSN " + 
					"		AND i.in_ativo               = 1 " +
					"		AND i.id_veiculo_publicacao IS NOT NULL " + 
					" UNION " + 
					" SELECT v.id_veiculo_publicacao, v.ds_titulo_padronizado, " + 
					"  i.id_identificador_veiculo, i.cd_identificador_veiculo, " + 
					"  i.id_veiculo_publicacao AS id_veiculo_principal " + 
					"	FROM ppg_qualis.identificador_veiculo i " + 
					"	JOIN ppg_qualis.veiculo_publicacao v ON i.id_veiculo_publicacao = v.id_veiculo_publicacao " + 
					"	JOIN tb2 ON tb2.ID_identificador_veiculo = v.id_identificador_veiculo " + 
					"	AND i.id_veiculo_publicacao   = v.id_veiculo_publicacao " + 
					" 		WHERE v.id_tp_subtp_producao = :artigoEmPeriodico " + 
					"		AND v.in_ativo               = 1 " +
					"		AND i.id_tipo_identificador  = :ISSN " +
					"		AND i.id_veiculo_publicacao IS NOT NULL" +
					"		AND i.in_ativo               = 1";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("artigoEmPeriodico", SubtipoProducao.ARTIGO_EM_PERIODICO);
		q.setParameter("ISSN", TipoIdentificadorVeiculoPublicacao.ISSN);
		q.setParameter("nomeCodigo", "%"+StringUtil.normaliza(nomeCodigo.toUpperCase().trim())+"%");
		q.setParameter("nomeCodigo2", StringUtil.normaliza(nomeCodigo.toUpperCase().trim())+"%");
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<VeiculoPublicacaoAdapter> veiculos = new ArrayList<VeiculoPublicacaoAdapter>();
		
		for(int i = 0; i < lista.size(); i++){
			VeiculoPublicacao v = new VeiculoPublicacao();
			v.setIdentificador(new IdentificadorVeiculo());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			v.setId(parseLong(obj[j++]));
			v.setTitulo(parseString(obj[j++]));
			v.getIdentificador().setId(parseLong(obj[j++]));
			v.getIdentificador().setCodigo(parseString(obj[j++]));
			
			Long idVeiculoPrincipal = parseLong(obj[j++]);
			if(ValidatorUtil.isNotEmpty(idVeiculoPrincipal))
				v.setId(idVeiculoPrincipal);
			
			veiculos.add(v);
		}
		
		return veiculos;
	}
	
	public List<VeiculoPublicacaoAdapter> findByTituloCodigo(String nomeCodigo) {
		String translateComAcento = "ÂÀÁÄÃâãàáäÊÈÉËêèéëÎÍÌÏîíìïÔÕÒÓÖôõòóöÛÙÚÜûúùüÇçÑñÝŸýÿ";
		String translateSemAcento = StringUtil.normaliza(translateComAcento);
		
		String sql = "SELECT v.id_veiculo_publicacao, v.ds_titulo_padronizado, " +
				"i.id_identificador_veiculo, i.cd_identificador_veiculo, " +
				"i.id_veiculo_publicacao AS id_veiculo_principal " +
				"FROM ppg_qualis.identificador_veiculo i " +
				"JOIN ppg_qualis.veiculo_publicacao v " +
				"	ON i.id_veiculo_publicacao = v.id_veiculo_publicacao " +
				"WHERE v.id_tp_subtp_producao = :artigoEmPeriodico " +
				"AND v.in_ativo = 1 " +
				"AND i.id_tipo_identificador = :ISSN " +
				"AND i.in_ativo = 1 AND i.id_veiculo_publicacao IS NOT NULL " +
				"AND (" +
				"translate(v.ds_titulo_padronizado, '" + translateComAcento + "','" + translateSemAcento + "') LIKE :nomeCodigo " +
				"OR REPLACE(i.cd_identificador_veiculo, '-') LIKE :nomeCodigo " +
				"OR i.cd_identificador_veiculo LIKE :nomeCodigo" +
				") " +
				"ORDER BY v.ds_titulo_padronizado";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("artigoEmPeriodico", SubtipoProducao.ARTIGO_EM_PERIODICO);
		q.setParameter("ISSN", TipoIdentificadorVeiculoPublicacao.ISSN);
		q.setParameter("nomeCodigo", "%"+StringUtil.normaliza(nomeCodigo.toUpperCase().trim())+"%");
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<VeiculoPublicacaoAdapter> veiculos = new ArrayList<VeiculoPublicacaoAdapter>();
		
		for(int i = 0; i < lista.size(); i++){
			VeiculoPublicacao v = new VeiculoPublicacao();
			v.setIdentificador(new IdentificadorVeiculo());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			v.setId(parseLong(obj[j++]));
			v.setTitulo(parseString(obj[j++]));
			v.getIdentificador().setId(parseLong(obj[j++]));
			v.getIdentificador().setCodigo(parseString(obj[j++]));
			
			Long idVeiculoPrincipal = parseLong(obj[j++]);
			if(ValidatorUtil.isNotEmpty(idVeiculoPrincipal))
				v.setId(idVeiculoPrincipal);
			
			veiculos.add(v);
		}
		
		return veiculos;
	} 
	
	/**
	 * Responsável por recuperar os veículos de publicação de acordo com o título e issn.
	 * 
	 * @param titulo
	 * @param issn
	 * @return
	 */
	public List<VeiculoPublicacao> findByTituloIssn(String titulo, String issn, PaginacaoListagem paginacao){
		boolean whereIssn = (issn != null && !issn.isEmpty() ? true : false);
		boolean whereTitulo = (titulo != null && !titulo.isEmpty() ? true : false);
		
		String select = "SELECT v.id_veiculo_publicacao, v.ds_titulo_padronizado, " +
				"i.id_identificador_veiculo, i.cd_identificador_veiculo ";
		
		String sql = "FROM ppg_qualis.veiculo_publicacao v " +
				"LEFT JOIN ppg_qualis.identificador_veiculo i " +
				"	ON i.id_identificador_veiculo = v.id_identificador_veiculo " +
				"WHERE 1 = 1 ";
		
		if(whereTitulo)
			sql += "AND TRIM(UPPER(v.ds_titulo_padronizado)) LIKE :titulo ";
		
		if(whereIssn)
			sql += "AND (TRIM(UPPER(REPLACE(i.cd_identificador_veiculo, '-'))) = :issn " +
					"OR TRIM(UPPER(i.cd_identificador_veiculo)) = :issn) ";
		
		sql += "ORDER BY v.ds_titulo_padronizado";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+titulo.trim().toUpperCase()+"%");
		
		if(whereIssn)
			q.setParameter("issn", issn.trim().toUpperCase());
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT v.id_veiculo_publicacao) " + sql);
			
			if(whereTitulo)
				count.setParameter("titulo", "%"+titulo.trim().toUpperCase()+"%");
			
			if(whereIssn)
				count.setParameter("issn", issn.trim().toUpperCase());
			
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
			
			veiculos.add(v);
		}
		
		return veiculos;
	}
	
	/**
	 * Busca pelos veículos com mesmo ISSN se já existe um veículo cadastrado com o mesmo issn.
	 * 
	 * @param idVeiculo
	 * @param issn
	 * @return
	 */
	public List<VeiculoPublicacao> findVeiculoMesmoIssn(long idVeiculo, String issn){
		String sql =  "SELECT v.ID_VEICULO_PUBLICACAO, v.DS_TITULO_PADRONIZADO, id.ID_IDENTIFICADOR_VEICULO, " +
				"id.CD_IDENTIFICADOR_VEICULO, issnPrincipal.id_identificador_veiculo AS idIssnPrincipal " +
				"FROM ppg_qualis.veiculo_publicacao v " +
				"LEFT JOIN PPG_QUALIS.IDENTIFICADOR_VEICULO id " +
				"	ON v.ID_IDENTIFICADOR_VEICULO = id.ID_IDENTIFICADOR_VEICULO " +
				"LEFT JOIN ppg_qualis.identificador_veiculo issnPrincipal " +
				"	ON v.id_veiculo_publicacao = issnPrincipal.id_veiculo_publicacao " +
				"WHERE id.cd_identificador_veiculo = :issn " +
				"AND v.ID_VEICULO_PUBLICACAO != :idVeiculo";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idVeiculo", idVeiculo);
		q.setParameter("issn", issn.trim().toUpperCase());
		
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
			
			Long idIssnPrincipal = parseLong(obj[j++]);
			if(ValidatorUtil.isNotEmpty(idIssnPrincipal) && v.getIdentificador().getId() == idIssnPrincipal)
				v.setPrincipal(true);
			
			veiculos.add(v);
		}
		
		return veiculos;
	}
	
	/**
	 * Recupera os veículos de acordo com a área de avaliação.
	 * 
	 * @param idArea
	 * @return
	 */
	public List<VeiculoPublicacao> findByArea(long idArea, String issn, String titulo, Long idSubtipoProducao, List<Long> idsVeiculos, PaginacaoListagem paginacao){
		boolean whereIssn = (issn != null && !issn.isEmpty() ? true : false);
		boolean whereTitulo = (titulo != null && !titulo.isEmpty() ? true : false);
		boolean whereSubtipoProducao = (idSubtipoProducao != null && idSubtipoProducao > 0 ? true : false);
		
		String select = "SELECT /*+PARALLEL(optimizer_index_caching,20)*/ v.id_veiculo_publicacao, v.ds_titulo_padronizado, " +
				"i.id_identificador_veiculo, i.cd_identificador_veiculo, " +
				"subtipoProducao.id_tp_subtp_producao, subtipoProducao.nm_tp_subtp_producao ";
		
		String sql = "FROM ppg_qualis.veiculo_publicacao v " +
				"JOIN ppg_online.tp_subtp_producao subtipoProducao " +
				"	ON v.id_tp_subtp_producao = subtipoProducao.id_tp_subtp_producao " +
				"LEFT JOIN ppg_qualis.identificador_veiculo i " +
				"	ON i.id_identificador_veiculo = v.id_identificador_veiculo " +
				"WHERE " + SQLUtil.gerarStringIn("v.id_veiculo_publicacao", idsVeiculos);
		
		if(whereIssn)
			sql += "AND UPPER(i.cd_identificador_veiculo) = UPPER(:issn) ";
		
		if(whereTitulo)
			sql += "AND UPPER(v.ds_titulo_padronizado) LIKE UPPER(:titulo) ";
		
		if(whereSubtipoProducao)
			sql += "AND subtipoProducao.id_tp_subtp_producao = :idSubtipoProducao ";
		
		sql += "ORDER BY v.ds_titulo_padronizado";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		if(whereIssn)
			q.setParameter("issn", issn.trim().toUpperCase());
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+titulo.trim().toUpperCase()+"%");
		
		if(whereSubtipoProducao)
			q.setParameter("idSubtipoProducao", idSubtipoProducao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT /*+PARALLEL(optimizer_index_caching,20)*/ COUNT(v.id_veiculo_publicacao) " + sql);
			
			if(whereIssn)
				count.setParameter("issn", issn.trim().toUpperCase());
			
			if(whereTitulo)
				count.setParameter("titulo", "%"+titulo.trim().toUpperCase()+"%");
			
			if(whereSubtipoProducao)
				count.setParameter("idSubtipoProducao", idSubtipoProducao);
			
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<VeiculoPublicacao> veiculos = new ArrayList<VeiculoPublicacao>();
		
		for(int i = 0; i < lista.size(); i++){
			VeiculoPublicacao v = new VeiculoPublicacao();
			v.setIdentificador(new IdentificadorVeiculo());
			v.setSubtipoProducao(new SubtipoProducao());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			v.setId((Long)parseLong(obj[j++]));
			v.setTitulo(parseString(obj[j++]));
			v.getIdentificador().setId(parseLong(obj[j++]));
			v.getIdentificador().setCodigo(parseString(obj[j++]));
			v.getSubtipoProducao().setId(parseLong(obj[j++]));
			v.getSubtipoProducao().setNome(parseString(obj[j++]));
			
			veiculos.add(v);
		}
		
		return veiculos;
	}
	
	/**
	 * Recupera os veículos de publicação onde o coordenador da área de avaliação informada possui permissão para o acesso.
	 * 
	 * @param idArea
	 * @param idEvento
	 * @param issn
	 * @param titulo
	 * @param idSubtipoProducao
	 * @param paginacao
	 * @return
	 */
	public List<AcessoVeiculoPublicacao> findComPermissaoAcesso(long idArea, long idEvento, String issn, String titulo, Long idSubtipoProducao, PaginacaoListagem paginacao){
		boolean whereIssn = (issn != null && !issn.isEmpty() ? true : false);
		boolean whereTitulo = (titulo != null && !titulo.isEmpty() ? true : false);
		boolean whereSubtipoProducao = (idSubtipoProducao != null && idSubtipoProducao > 0 ? true : false);
		
		String select = "SELECT /*+PARALLEL(optimizer_index_caching,20)*/ acesso.id_acesso_veiculo_publicacao, " +
				"acesso.in_acesso_comissao, v.id_veiculo_publicacao, v.ds_titulo_padronizado, " +
				"i.id_identificador_veiculo, i.cd_identificador_veiculo, " +
				"subtipoProducao.id_tp_subtp_producao, subtipoProducao.nm_tp_subtp_producao, " +
				"classificacao.id_classificacao_veiculo, estrato.id_estrato, estrato.sg_estrato, " +
				"fase.id_fase_evento_area ";
		
		String sql = "FROM ppg_qualis.acesso_veiculo_publicacao acesso " +
				"JOIN ppg_qualis.fase_evento_area fase " +
				"	ON acesso.id_evento_area_avaliacao = fase.id_fase_evento_area " +
				"	 AND fase.id_area_avaliacao = :idArea " +
				"	 AND fase.id_evento_classificacao = :idEvento " +
				"JOIN ppg_qualis.veiculo_publicacao v " +
				"	ON acesso.id_veiculo_publicacao = v.id_veiculo_publicacao " +
				"JOIN ppg_online.tp_subtp_producao subtipoProducao " +
				"	ON v.id_tp_subtp_producao = subtipoProducao.id_tp_subtp_producao " +
				"LEFT JOIN ppg_qualis.identificador_veiculo i " +
				"	ON i.id_identificador_veiculo = v.id_identificador_veiculo " +
				"LEFT JOIN (" + getUltimasClassificacoes(idArea) + ") ultimasClassificacao " +
				"	ON v.id_veiculo_publicacao = ultimasClassificacao.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.classificacao_veiculo classificacao " +
				"	ON ultimasClassificacao.id_classificacao_veiculo = classificacao.id_classificacao_veiculo " +
				"LEFT JOIN ppg_qualis.estrato estrato " +
				"	ON classificacao.id_estrato = estrato.id_estrato " +
				"WHERE acesso.in_acesso_coordenador = :acessoCoordenador ";
		
		if(whereIssn)
			sql += "AND UPPER(i.cd_identificador_veiculo) = UPPER(:issn) ";
		
		if(whereTitulo)
			sql += "AND UPPER(v.ds_titulo_padronizado) LIKE UPPER(:titulo) ";
		
		if(whereSubtipoProducao)
			sql += "AND subtipoProducao.id_tp_subtp_producao = :idSubtipoProducao ";
		
		sql += "ORDER BY v.ds_titulo_padronizado, estrato.nr_estrato DESC";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("acessoCoordenador", Boolean.TRUE);
		q.setParameter("idArea", idArea);
		q.setParameter("idEvento", idEvento);
		
		if(whereIssn)
			q.setParameter("issn", issn.trim().toUpperCase());
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+titulo.trim().toUpperCase()+"%");
		
		if(whereSubtipoProducao)
			q.setParameter("idSubtipoProducao", idSubtipoProducao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT /*+PARALLEL(optimizer_index_caching,20)*/ COUNT(acesso.id_acesso_veiculo_publicacao) " + sql);
			count.setParameter("acessoCoordenador", Boolean.TRUE);
			count.setParameter("idArea", idArea);
			count.setParameter("idEvento", idEvento);
			
			if(whereIssn)
				count.setParameter("issn", issn.trim().toUpperCase());
			
			if(whereTitulo)
				count.setParameter("titulo", "%"+titulo.trim().toUpperCase()+"%");
			
			if(whereSubtipoProducao)
				count.setParameter("idSubtipoProducao", idSubtipoProducao);
			
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<AcessoVeiculoPublicacao> acessoComissao = new ArrayList<AcessoVeiculoPublicacao>();
		
		for(int i = 0; i < lista.size(); i++){
			AcessoVeiculoPublicacao acesso = new AcessoVeiculoPublicacao();
			acesso.setVeiculo(new VeiculoPublicacao());
			acesso.getVeiculo().setIdentificador(new IdentificadorVeiculo());
			acesso.getVeiculo().setSubtipoProducao(new SubtipoProducao());
			acesso.getVeiculo().setClassificacao(new ClassificacaoVeiculo());
			acesso.getVeiculo().getClassificacao().setEstrato(new Estrato());
			acesso.getVeiculo().getClassificacao().setFaseEvento(new FaseEventoArea());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			acesso.setId(parseLong(obj[j++]));
			acesso.setAcessoComissao(parseBoolean(obj[j++]));
			acesso.getVeiculo().setId(parseLong(obj[j++]));
			acesso.getVeiculo().setTitulo(parseString(obj[j++]));
			acesso.getVeiculo().getIdentificador().setId(parseLong(obj[j++]));
			acesso.getVeiculo().getIdentificador().setCodigo(parseString(obj[j++]));
			acesso.getVeiculo().getSubtipoProducao().setId(parseLong(obj[j++]));
			acesso.getVeiculo().getSubtipoProducao().setNome(parseString(obj[j++]));
			acesso.getVeiculo().getClassificacao().setId(parseLong(obj[j++]));
			acesso.getVeiculo().getClassificacao().getEstrato().setId(parseLong(obj[j++]));
			acesso.getVeiculo().getClassificacao().getEstrato().setSigla(parseString(obj[j++]));
			acesso.getVeiculo().getClassificacao().getFaseEvento().setId(parseLong(obj[j++]));
			
			acessoComissao.add(acesso);
		}
		
		return acessoComissao;
	}
	
	/**
	 * Recupera os veículos de publicação onde a comissão possui permissão para o acesso.
	 * 
	 * @param idArea
	 * @param idEvento
	 * @param issn
	 * @param titulo
	 * @param idSubtipoProducao
	 * @param paginacao
	 * @return
	 */
	public List<VeiculoPublicacao> findComPermissaoComissao(long idArea, long idEvento, String issn, String titulo, Long idEstrato, Long idSubtipoProducao, Long idRelacionamento, Boolean periodico, boolean trazerApenasPontaDaUnificacao, List<Long> idsVeiculosUnificados , PaginacaoListagem paginacao){
		boolean whereIssn = (issn != null && !issn.isEmpty() ? true : false);
		boolean whereTitulo = (titulo != null && !titulo.isEmpty() ? true : false);
		boolean whereEstrato = (idEstrato != null ? true : false);
		boolean whereSubtipoProducao = (idSubtipoProducao != null && idSubtipoProducao > 0 ? true : false);
		boolean whereUnificados = !idsVeiculosUnificados.isEmpty();
				
		String select = "SELECT /*+PARALLEL(optimizer_index_caching,20)*/ v.id_veiculo_publicacao, v.ds_titulo_padronizado, i.id_identificador_veiculo, i.cd_identificador_veiculo, " +
				"iL.id_identificador_veiculo AS idIssnL, iL.cd_identificador_veiculo AS IssnL, subtipoProducao.id_tp_subtp_producao, subtipoProducao.nm_tp_subtp_producao, " +
				"ultimaClassificacao.id_classificacao_veiculo, estratoUltimaClassificacao.id_estrato, estratoUltimaClassificacao.sg_estrato, " +
				"classificacao.id_classificacao_veiculo as id, COALESCE(classificacao.in_periodico, 1), classificacao.id_veiculo_unificado AS idVeiculoUnificado, " +
				"eventoArea.id_fase_evento_area, COALESCE(sugestao.id_sugestao_classificacao_veic, 0), COALESCE(estratoSugestao.id_estrato, 0), " +
				"COALESCE(estratoSugestao.sg_estrato, ''), COALESCE(estratoSugestao.nr_estrato, 0) ";
		
		String sql = "FROM ppg_qualis.acesso_veiculo_publicacao acesso " +
				"JOIN ppg_qualis.veiculo_publicacao v " +
				"	ON acesso.id_veiculo_publicacao = v.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.identificador_veiculo i " +
				"	ON i.id_identificador_veiculo = v.id_identificador_veiculo " +
				"LEFT JOIN ppg_qualis.identificador_veiculo iL " +
				"	ON iL.id_identificador_veiculo = v.id_identificador_veiculo_l " +
				"JOIN ppg_online.tp_subtp_producao subtipoProducao " +
				"	ON v.id_tp_subtp_producao = subtipoProducao.id_tp_subtp_producao " +
				"JOIN ppg_qualis.fase_evento_area eventoArea " +
				"	ON acesso.id_evento_area_avaliacao = eventoArea.id_fase_evento_area " +
				"JOIN ppg_qualis.situacao_fase_evento_area situacao " +
				"	ON eventoArea.id_situacao_fase_evento_area = situacao.id_situacao_fase_evento_area " +
				"LEFT JOIN (" + getUltimasClassificacoes(idArea) + ") ultimasClassificacao " +
				"	ON v.id_veiculo_publicacao = ultimasClassificacao.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.classificacao_veiculo ultimaClassificacao " +
				"	ON ultimasClassificacao.id_classificacao_veiculo = ultimaClassificacao.id_classificacao_veiculo " +
				"LEFT JOIN ppg_qualis.estrato estratoUltimaClassificacao " +
				"	ON ultimaClassificacao.id_estrato = estratoUltimaClassificacao.id_estrato " +
				"LEFT JOIN ppg_qualis.classificacao_veiculo classificacao " +
				"	ON v.id_veiculo_publicacao = classificacao.id_veiculo_publicacao " +
				"	  AND classificacao.id_evento_area_avaliacao = eventoArea.id_fase_evento_area " +
				"LEFT JOIN ppg_qualis.sugestao_classificacao_veiculo sugestao " +
				"   ON classificacao.id_classificacao_veiculo = sugestao.id_classificacao_veiculo " +
				"		AND sugestao.id_comissao_clientela_qualis = :idRelacionamento " +
				"LEFT JOIN ppg_qualis.estrato estratoSugestao " +
				"	ON sugestao.id_estrato = estratoSugestao.id_estrato " +
				"WHERE situacao.id_tp_sit_fase_evento_area IN (:liberadoCoordenador, :liberadoConsultor, :emClassificacao, :estornado) " +
				"AND acesso.in_acesso_coordenador = :acessoComissao " +
				"AND acesso.in_acesso_comissao = :acessoComissao " +
				"AND eventoArea.id_area_avaliacao = :idArea " +
				"AND eventoArea.id_evento_classificacao = :idEvento ";
				
				if(trazerApenasPontaDaUnificacao && !whereIssn && !whereTitulo)
					sql += "AND (classificacao.id_classificacao_veiculo IS NULL OR classificacao.id_veiculo_unificado IS NULL) ";
		
		if(whereUnificados)
			sql += " AND " + SQLUtil.gerarStringIn("v.id_veiculo_publicacao", idsVeiculosUnificados);
				
		if(whereIssn)
			sql += "AND UPPER(i.cd_identificador_veiculo) LIKE UPPER(:issn) ";
		
		if(whereTitulo)
			sql += "AND UPPER(v.ds_titulo_padronizado) LIKE UPPER(:titulo) ";
		
		if(whereEstrato){
			if(idEstrato > 0)
				sql += "AND classificacao.in_periodico = 1 AND sugestao.id_estrato = :idEstrato ";
			else
				sql += "AND classificacao.in_periodico = 1 AND sugestao.id_estrato IS NULL ";
		}
		
		if(whereSubtipoProducao)
			sql += "AND subtipoProducao.id_tp_subtp_producao = :idSubtipoProducao ";
		
		if(periodico != null)
			sql += "AND classificacao.in_periodico = :periodico ";
		
		sql += "ORDER BY v.ds_titulo_padronizado ASC, eventoArea.id_evento_classificacao DESC, v.id_veiculo_publicacao";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("liberadoCoordenador", TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_COORDENADOR);
		q.setParameter("liberadoConsultor", TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_CONSULTOR);
		q.setParameter("emClassificacao", TipoSituacaoFaseEventoArea.EM_CLASSIFICACAO);
		q.setParameter("estornado", TipoSituacaoFaseEventoArea.ESTORNADO);
		q.setParameter("acessoComissao", Boolean.TRUE);
		q.setParameter("idArea", idArea);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idRelacionamento", idRelacionamento);
		
		if(whereIssn)
			q.setParameter("issn", "%"+issn.trim()+"%");
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+titulo.trim()+"%");
		
		if(whereEstrato && idEstrato > 0)
			q.setParameter("idEstrato", idEstrato);
		
		if(whereSubtipoProducao)
			q.setParameter("idSubtipoProducao", idSubtipoProducao);
		
		if(periodico != null)
			q.setParameter("periodico", periodico);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT /*+PARALLEL(optimizer_index_caching,20)*/ COUNT(DISTINCT acesso.id_acesso_veiculo_publicacao) " + sql);
			count.setParameter("liberadoCoordenador", TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_COORDENADOR);
			count.setParameter("liberadoConsultor", TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_CONSULTOR);
			count.setParameter("emClassificacao", TipoSituacaoFaseEventoArea.EM_CLASSIFICACAO);
			count.setParameter("estornado", TipoSituacaoFaseEventoArea.ESTORNADO);
			count.setParameter("acessoComissao", Boolean.TRUE);
			count.setParameter("idArea", idArea);
			count.setParameter("idEvento", idEvento);
			count.setParameter("idRelacionamento", idRelacionamento);
			
			if(whereIssn)
				count.setParameter("issn", "%"+issn.trim()+"%");
			
			if(whereTitulo)
				count.setParameter("titulo", "%"+titulo.trim()+"%");
			
			if(whereEstrato && idEstrato > 0)
				count.setParameter("idEstrato", idEstrato);
			
			if(whereSubtipoProducao)
				count.setParameter("idSubtipoProducao", idSubtipoProducao);
			
			if(periodico != null)
				count.setParameter("periodico", periodico);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<VeiculoPublicacao> veiculos = new ArrayList<VeiculoPublicacao>();
		
		for(int i = 0; i < lista.size(); i++){
			VeiculoPublicacao veiculo = new VeiculoPublicacao();
			veiculo.setIdentificador(new IdentificadorVeiculo());
			veiculo.setIdentificadorL(new IdentificadorVeiculo());
			veiculo.setSubtipoProducao(new SubtipoProducao());
			veiculo.setUltimaClassificacao(new ClassificacaoVeiculo());
			veiculo.getUltimaClassificacao().setEstrato(new Estrato());
			veiculo.setSugestao(new SugestaoClassificacaoVeiculo());
			veiculo.getSugestao().inicializaDados();
			veiculo.getSugestao().getClassificacao().setVeiculoUnificado(new VeiculoPublicacao());
			veiculo.getSugestao().getClassificacao().setFaseEvento(new FaseEventoArea());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			veiculo.setId(parseLong(obj[j++]));
			veiculo.setTitulo(parseString(obj[j++]));
			veiculo.getIdentificador().setId(parseLong(obj[j++]));
			veiculo.getIdentificador().setCodigo(parseString(obj[j++]));
			veiculo.getIdentificadorL().setId(parseLong(obj[j++]));
			veiculo.getIdentificadorL().setCodigo(parseString(obj[j++]));
			veiculo.getSubtipoProducao().setId(parseLong(obj[j++]));
			veiculo.getSubtipoProducao().setNome(parseString(obj[j++]));
			veiculo.getUltimaClassificacao().setId(parseLong(obj[j++]));
			veiculo.getUltimaClassificacao().getEstrato().setId(parseLong(obj[j++]));
			veiculo.getUltimaClassificacao().getEstrato().setSigla(parseString(obj[j++]));
			veiculo.getSugestao().getClassificacao().setId(parseLong(obj[j++]));
			veiculo.getSugestao().getClassificacao().setPeriodico(parseBoolean(obj[j++]));
			veiculo.getSugestao().getClassificacao().getVeiculoUnificado().setId(parseLong(obj[j++]));
			veiculo.getSugestao().getClassificacao().getFaseEvento().setId(parseInteger(obj[j++]));
			veiculo.getSugestao().setId(parseLong(obj[j++]));
			veiculo.getSugestao().getEstrato().setId(parseLong(obj[j++]));
			veiculo.getSugestao().getEstrato().setSigla(parseString(obj[j++]));
			veiculo.getSugestao().getEstrato().setValor(parseInteger(obj[j++]));
			
			if(!veiculos.contains(veiculo))
				veiculos.add(veiculo);
		}
		
		return veiculos;
	}
	
	public List<VeiculoPublicacao> findComPermissaoComissaoApenasUnificados(long idArea, long idEvento, Long idRelacionamento){
		String sql = "SELECT v.id_veiculo_publicacao, classificacao.id_veiculo_unificado AS idVeiculoUnificado " +
				"FROM ppg_qualis.acesso_veiculo_publicacao acesso " +
				"JOIN ppg_qualis.veiculo_publicacao v " +
				"	ON acesso.id_veiculo_publicacao = v.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.identificador_veiculo i " +
				"	ON i.id_identificador_veiculo = v.id_identificador_veiculo " +
				"LEFT JOIN ppg_qualis.identificador_veiculo iL " +
				"	ON iL.id_identificador_veiculo = v.id_identificador_veiculo_l " +
				"JOIN ppg_online.tp_subtp_producao subtipoProducao " +
				"	ON v.id_tp_subtp_producao = subtipoProducao.id_tp_subtp_producao " +
				"JOIN ppg_qualis.fase_evento_area eventoArea " +
				"	ON acesso.id_evento_area_avaliacao = eventoArea.id_fase_evento_area " +
				"JOIN ppg_qualis.situacao_fase_evento_area situacao " +
				"	ON eventoArea.id_situacao_fase_evento_area = situacao.id_situacao_fase_evento_area " +
				"LEFT JOIN (" + getUltimasClassificacoes(idArea) + ") ultimasClassificacao " +
				"	ON v.id_veiculo_publicacao = ultimasClassificacao.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.classificacao_veiculo ultimaClassificacao " +
				"	ON ultimasClassificacao.id_classificacao_veiculo = ultimaClassificacao.id_classificacao_veiculo " +
				"LEFT JOIN ppg_qualis.estrato estratoUltimaClassificacao " +
				"	ON ultimaClassificacao.id_estrato = estratoUltimaClassificacao.id_estrato " +
				"LEFT JOIN ppg_qualis.classificacao_veiculo classificacao " +
				"	ON v.id_veiculo_publicacao = classificacao.id_veiculo_publicacao " +
				"	  AND classificacao.id_evento_area_avaliacao = eventoArea.id_fase_evento_area " +
				"LEFT JOIN ppg_qualis.sugestao_classificacao_veiculo sugestao " +
				"   ON classificacao.id_classificacao_veiculo = sugestao.id_classificacao_veiculo " +
				"		AND sugestao.id_comissao_clientela_qualis = :idRelacionamento " +
				"LEFT JOIN ppg_qualis.estrato estratoSugestao " +
				"	ON sugestao.id_estrato = estratoSugestao.id_estrato " +
				"WHERE situacao.id_tp_sit_fase_evento_area IN (:liberadoCoordenador, :liberadoConsultor, :emClassificacao, :estornado) " +
				"AND acesso.in_acesso_coordenador = :acessoComissao " +
				"AND acesso.in_acesso_comissao = :acessoComissao " +
				"AND eventoArea.id_area_avaliacao = :idArea " +
				"AND eventoArea.id_evento_classificacao = :idEvento " +
				"ORDER BY v.ds_titulo_padronizado ASC, eventoArea.id_evento_classificacao DESC, v.id_veiculo_publicacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("liberadoCoordenador", TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_COORDENADOR);
		q.setParameter("liberadoConsultor", TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_CONSULTOR);
		q.setParameter("emClassificacao", TipoSituacaoFaseEventoArea.EM_CLASSIFICACAO);
		q.setParameter("estornado", TipoSituacaoFaseEventoArea.ESTORNADO);
		q.setParameter("acessoComissao", Boolean.TRUE);
		q.setParameter("idArea", idArea);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idRelacionamento", idRelacionamento);
						
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<VeiculoPublicacao> veiculos = new ArrayList<VeiculoPublicacao>();
		
		for(int i = 0; i < lista.size(); i++){
			VeiculoPublicacao veiculo = new VeiculoPublicacao();
			veiculo.setSugestao(new SugestaoClassificacaoVeiculo());
			veiculo.getSugestao().inicializaDados();
			veiculo.getSugestao().getClassificacao().setVeiculoUnificado(new VeiculoPublicacao());
						
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			veiculo.setId(parseLong(obj[j++]));			
			veiculo.getSugestao().getClassificacao().getVeiculoUnificado().setId(parseLong(obj[j++]));
					
			if(!veiculos.contains(veiculo))
				veiculos.add(veiculo);
		}
		
		return veiculos;
	}
	
	/**
	 * Responsável por realizar uma consulta geral das classificações dos periódicos.
	 * 
	 * @param issn
	 * @param titulo
	 * @param estrato
	 * @param classificacao
	 * @param evento
	 * @param idAreas
	 * @param paginacao
	 * @return
	 */
	public List<ClassificacaoVeiculo> findClassificacaoByEvento(String issn, String titulo, Long estrato, long classificacao, long idEvento, long idArea, PaginacaoListagem paginacao, boolean todasAsAreas){
		String translateComAcento = "ÂÀÁÄÃâãàáäÊÈÉËêèéëÎÍÌÏîíìïÔÕÒÓÖôõòóöÛÙÚÜûúùüÇçÑñÝŸýÿ";
		String translateSemAcento = StringUtil.normaliza(translateComAcento);
		
		boolean whereIssn = ValidatorUtil.isNotEmpty(issn);
		boolean whereTitulo = ValidatorUtil.isNotEmpty(titulo);
		boolean whereEstrato = (estrato != null);
		boolean whereClassificacao = ValidatorUtil.isNotEmpty(classificacao);
		
		StringBuilder select = new StringBuilder(	
					" SELECT distinct(classificacao.ID_CLASSIFICACAO_VEICULO), veiculo.DS_TITULO_PADRONIZADO, identificador.CD_IDENTIFICADOR_VEICULO, estrato.SG_ESTRATO, " +
					" area.NM_AREA_AVALIACAO, tipoSituacao.NM_TP_SIT_FASE_EVENTO_AREA " );
			
		StringBuilder from = new StringBuilder(
					"FROM PPG_QUALIS.CLASSIFICACAO_VEICULO classificacao " +
					"INNER JOIN PPG_QUALIS.FASE_EVENTO_AREA fase ON fase.ID_FASE_EVENTO_AREA = classificacao.ID_EVENTO_AREA_AVALIACAO " +
					"INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = fase.ID_AREA_AVALIACAO " +					
					"INNER JOIN PPG_QUALIS.SITUACAO_FASE_EVENTO_AREA situacao ON situacao.ID_SITUACAO_FASE_EVENTO_AREA = fase.ID_SITUACAO_FASE_EVENTO_AREA " +
					"INNER JOIN PPG_QUALIS.TIPO_SITUACAO_FASE_EVENTO_AREA tipoSituacao ON tipoSituacao.ID_TP_SIT_FASE_EVENTO_AREA = situacao.ID_TP_SIT_FASE_EVENTO_AREA " +
					"INNER JOIN PPG_QUALIS.VEICULO_PUBLICACAO veiculo ON veiculo.ID_VEICULO_PUBLICACAO = classificacao.ID_VEICULO_PUBLICACAO " +
					"LEFT JOIN PPG_QUALIS.IDENTIFICADOR_VEICULO identificador ON identificador.id_identificador_veiculo = veiculo.id_identificador_veiculo " +
					"JOIN ppg_qualis.acesso_veiculo_publicacao acesso " +
					"	ON fase.id_fase_evento_area = acesso.id_evento_area_avaliacao " +
					"		AND veiculo.id_veiculo_publicacao = acesso.id_veiculo_publicacao " +
					"LEFT JOIN PPG_QUALIS.ESTRATO estrato ON classificacao.ID_ESTRATO = estrato.ID_ESTRATO " +
					"LEFT JOIN PPG_QUALIS.DOCUMENTO_CLASSIFICACAO doc " +
					"	ON fase.id_fase_evento_area = doc.id_fase_evento_area " +
					"   INNER JOIN ppg_qualis.identificador_veiculo issnPrincipal " +
					"	ON veiculo.id_veiculo_publicacao = issnPrincipal.id_veiculo_publicacao " +
					"WHERE 1 = 1 "+ 
					"AND fase.ID_EVENTO_CLASSIFICACAO = :idEvento " +
					"AND issnPrincipal.id_identificador_veiculo  IS NOT NULL "+
					(todasAsAreas ? " " : "AND area.id_area_avaliacao = :idArea ") +
					"AND acesso.in_acesso_coordenador = :acessoCoordenador ");
				
		if(whereIssn)
			from.append(" AND UPPER(identificador.CD_IDENTIFICADOR_VEICULO) LIKE UPPER(:issn) ");
		
		if(whereTitulo)
			from.append(" AND translate(TRIM(UPPER(veiculo.DS_TITULO_PADRONIZADO)), '" + translateComAcento + "','" + translateSemAcento + "') LIKE :titulo ");
		
		if(whereEstrato){
			if(estrato > 0)
				from.append(" AND estrato.id_estrato = :estrato ");
			else
				from.append(" AND estrato.id_estrato IS NULL ");
		}
		
		if(whereClassificacao)
			from.append(" AND tipoSituacao.id_tp_sit_fase_evento_area = :classificacao ");
		
		from.append("ORDER BY area.nm_area_avaliacao, veiculo.ds_titulo_padronizado ");
	
		Query q = getEntityManager().createNativeQuery(select.toString() + from.toString());
		q.setParameter("idEvento", idEvento);
		q.setParameter("acessoCoordenador", Boolean.TRUE);
		
		if(!todasAsAreas)
			q.setParameter("idArea", idArea);
		
		if(whereIssn)
			q.setParameter("issn", "%"+issn.toUpperCase().trim()+"%");
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+StringUtil.normaliza(titulo.toUpperCase().trim())+"%");
		
		if(whereEstrato && estrato > 0)
			q.setParameter("estrato", estrato);
		
		if(whereClassificacao)
			q.setParameter("classificacao", classificacao);
				
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery(" SELECT Count(distinct classificacao.ID_CLASSIFICACAO_VEICULO) " + from.toString());
			count.setParameter("idEvento", idEvento);
			count.setParameter("acessoCoordenador", Boolean.TRUE);
			
			if(!todasAsAreas)
				count.setParameter("idArea", idArea);
			
			if(whereIssn)
				count.setParameter("issn", "%"+issn.toUpperCase().trim()+"%");
			
			if(whereTitulo)
				count.setParameter("titulo", "%"+StringUtil.normaliza(titulo.toUpperCase().trim())+"%");
			
			if(whereEstrato && estrato > 0)
				count.setParameter("estrato", estrato);
			
			if(whereClassificacao)
				count.setParameter("classificacao", classificacao);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultado = q.getResultList();
		
		List<ClassificacaoVeiculo> classificacoes = new ArrayList<ClassificacaoVeiculo>();
		
		for(Object[] obj : resultado){
			int i = 0;
			
			ClassificacaoVeiculo c = new ClassificacaoVeiculo();
			c.inicializaDados();
			c.setVeiculo(new VeiculoPublicacao());
			c.getVeiculo().setIdentificador(new IdentificadorVeiculo());
			c.setEstrato(new Estrato());
			c.setFaseEvento(new FaseEventoArea());
			c.getFaseEvento().setArea(new AreaAvaliacao());
			c.getFaseEvento().setSituacao(new SituacaoFaseEventoArea());
			c.getFaseEvento().getSituacao().setTipo(new TipoSituacaoFaseEventoArea());
			
			c.setId(parseLong(obj[i++]));
			c.getVeiculo().setTitulo(parseString(obj[i++]));
			c.getVeiculo().getIdentificador().setCodigo(parseString(obj[i++]));
			
			String sigla = parseString(obj[i++]);
			
			if(ValidatorUtil.isNotEmpty(sigla))
				c.getEstrato().setSigla(sigla);
			else
				c.getEstrato().setSigla("-");
			
			c.getFaseEvento().getArea().setNome(parseString(obj[i++]));
			c.getFaseEvento().getSituacao().getTipo().setNome(parseString(obj[i++]));
			
			classificacoes.add(c);			
		}		
		
		return classificacoes;
	}
	
	/**
	 * Método para buscar o documento da classificação
	 * @param classificacoes
	 * @return
	 */
	public Long findDocumentoByClassificacao(List<ClassificacaoVeiculo> classificacoes){
		Long idDocumento = null;

		StringBuilder select = new StringBuilder(	
				" SELECT * FROM ( " );

		StringBuilder from = new StringBuilder(
				"SELECT doc.id_documento FROM PPG_QUALIS.CLASSIFICACAO_VEICULO classificacao " +
						"INNER JOIN PPG_QUALIS.FASE_EVENTO_AREA fase ON fase.ID_FASE_EVENTO_AREA = classificacao.ID_EVENTO_AREA_AVALIACAO " +
						"LEFT JOIN PPG_QUALIS.DOCUMENTO_CLASSIFICACAO doc " +
						"	ON fase.id_fase_evento_area = doc.id_fase_evento_area " +
						"WHERE classificacao.ID_CLASSIFICACAO_VEICULO = " + classificacoes.get(0).getId() +
				" ORDER BY doc.DH_ULTIMA_ALTERACAO DESC ) WHERE ROWNUM = 1 ");
		
		Query q = getEntityManager().createNativeQuery(select.toString() + from.toString());

		idDocumento = parseLong(q.getSingleResult());

		return idDocumento;
	}
	
	/**
	 * Recupera uma mapa de veículos de publicação e a sua última classificação de veículos de acordo com o evento e as áreas de avaliação.
	 * 
	 * @param idEventoClassificacao
	 * @param areas
	 * @return
	 */
	public Map<ClassificacaoVeiculo, VeiculoPublicacao> findMapaVeiculosUltimaslassificacao(long idEventoClassificacao, Collection<AreaAvaliacao> areas){
		String sql = "SELECT id_veiculo_publicacao, f.id_area_avaliacao, " +
				"MAX(c.id_classificacao_veiculo), MAX(f.id_situacao_fase_evento_area) " +
				"FROM ppg_qualis.classificacao_veiculo c " +
				"JOIN ppg_qualis.fase_evento_area f " +
				"  ON c.id_evento_area_avaliacao = f.id_fase_evento_area " +
				"JOIN ppg_qualis.situacao_fase_evento_area s " +
				"  ON f.id_situacao_fase_evento_area = s.id_situacao_fase_evento_area " +
				"WHERE " + SQLUtil.gerarStringInPersistDB("f.id_area_avaliacao", areas) +
				"AND f.id_evento_classificacao = :idEventoClassificacao " +
				"GROUP BY id_veiculo_publicacao, f.id_area_avaliacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEventoClassificacao", idEventoClassificacao);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<ClassificacaoVeiculo, VeiculoPublicacao> mapaVeiculosClassificacao = new HashMap<ClassificacaoVeiculo, VeiculoPublicacao>();
		
		for(int i = 0; i < lista.size(); i++){
			VeiculoPublicacao v = new VeiculoPublicacao();
			ClassificacaoVeiculo c = new ClassificacaoVeiculo();
			
			Object[] obj = (Object[]) lista.get(i);
			
			v.setId(((BigDecimal)obj[0]).longValue());
			c.setId(((BigDecimal)obj[2]).longValue());
			
			mapaVeiculosClassificacao.put(c, v);
		}
		
		return mapaVeiculosClassificacao;
	}
	
	/**
	 * Recupera uma mapa de veículos de publicação e a sua última classificação de veículos de acordo com o evento e as áreas de avaliação.
	 * 
	 * @param idEventoClassificacao
	 * @param areas
	 * @return
	 */
	public Map<ClassificacaoVeiculo, VeiculoPublicacao> findMapaVeiculosUltimasClassificacao(long idArea, List<VeiculoPublicacao> idsVeiculos){
		String sql = "SELECT id_veiculo_publicacao, f.id_area_avaliacao,  " +
				"MAX(c.id_classificacao_veiculo), MAX(f.id_situacao_fase_evento_area) " +
				"FROM ppg_qualis.classificacao_veiculo c " +
				"JOIN ppg_qualis.fase_evento_area f " +
				"  ON c.id_evento_area_avaliacao = f.id_fase_evento_area " +
				"JOIN ppg_qualis.situacao_fase_evento_area s " +
				"  ON f.id_situacao_fase_evento_area = s.id_situacao_fase_evento_area " +
				"WHERE " + SQLUtil.gerarStringInPersistDB("c.id_veiculo_publicacao", idsVeiculos) +
				"AND f.id_area_avaliacao = :idArea " +
				"GROUP BY id_veiculo_publicacao, f.id_area_avaliacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idArea", idArea);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<ClassificacaoVeiculo, VeiculoPublicacao> mapaVeiculosClassificacao = new HashMap<ClassificacaoVeiculo, VeiculoPublicacao>();
		
		for(int i = 0; i < lista.size(); i++){
			VeiculoPublicacao v = new VeiculoPublicacao();
			ClassificacaoVeiculo c = new ClassificacaoVeiculo();
			
			Object[] obj = (Object[]) lista.get(i);
			
			v.setId(((BigDecimal)obj[0]).longValue());
			c.setId(((BigDecimal)obj[2]).longValue());
			
			mapaVeiculosClassificacao.put(c, v);
		}
		
		return mapaVeiculosClassificacao;
	}

	/**
	 * Retorna o titulo do veículo publicação
	 * @param idVeiculo
	 */
	public String findTituloById(long idVeiculo) {
		String sql = "SELECT DISTINCT veiculo.ds_titulo_padronizado " +
				"FROM ppg_qualis.veiculo_publicacao veiculo " +
				"LEFT JOIN ppg_qualis.identificador_veiculo i " +
				"	ON i.id_identificador_veiculo = veiculo.id_identificador_veiculo " +
				"WHERE veiculo.id_tp_subtp_producao = :artigoEmPeriodico " +
				"AND i.id_tipo_identificador = :ISSN " +
				"AND veiculo.id_veiculo_publicacao = :idVeiculo";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("artigoEmPeriodico", SubtipoProducao.ARTIGO_EM_PERIODICO);
		q.setParameter("ISSN", TipoIdentificadorVeiculoPublicacao.ISSN);
		q.setParameter("idVeiculo", idVeiculo);
		
		String titulo = null;
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		if(!lista.isEmpty())
			titulo = (String)lista.get(0);
		
		return titulo != null ? titulo : "";
	}
	
	/**
	 * Recupera as informações principais dos veículos: título e issn.
	 * 
	 * @param idsVeiculos
	 * @return
	 */
	public Map<Long, VeiculoPublicacao> findMapaInfoVeiculos(Collection<Long> idsVeiculos){
		String sql = "SELECT v.id_veiculo_publicacao, v.ds_titulo_padronizado, issn.cd_identificador_veiculo " +
				"FROM ppg_qualis.veiculo_publicacao v " +
				"LEFT JOIN ppg_qualis.identificador_veiculo issn " +
				"	ON v.id_identificador_veiculo = issn.id_identificador_veiculo " +
				"WHERE " + SQLUtil.gerarStringIn("v.id_veiculo_publicacao", idsVeiculos);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, VeiculoPublicacao> mapaInfoVeiculos = new HashMap<Long, VeiculoPublicacao>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			VeiculoPublicacao v = new VeiculoPublicacao();
			v.setIdentificador(new IdentificadorVeiculo());
			
			v.setId(parseLong(obj[j++]));
			v.setTitulo(parseString(obj[j++]));
			v.getIdentificador().setCodigo(parseString(obj[j++]));
			
			mapaInfoVeiculos.put(v.getId(), v);
		}
		
		return mapaInfoVeiculos;
	}
	
	/**
	 * 
	 * @param idsVeiculos
	 * @return
	 */
	public Map<Long, String> findMapaIssnL(Collection<Long> idsVeiculos){
		String sql = "SELECT v.id_veiculo_publicacao, issnL.cd_identificador_veiculo " +
				"FROM ppg_qualis.veiculo_publicacao v " +
				"LEFT JOIN ppg_qualis.identificador_veiculo issnL " +
				"	ON v.id_identificador_veiculo_l = issnL.id_identificador_veiculo " +
				"WHERE " + SQLUtil.gerarStringIn("v.id_veiculo_publicacao", idsVeiculos);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, String> mapaVeiculosIssnL = new HashMap<Long, String>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			Long idVeiculo = parseLong(obj[j++]);
			String issnL = parseString(obj[j++]);
			
			mapaVeiculosIssnL.put(idVeiculo, issnL);
		}
		
		return mapaVeiculosIssnL;
	}
	
	/**
	 * Recupera as classificações das produções de docentes que estão vinculadas a algum veículo de publicação de acordo com a área de avaliação.
	 * 
	 * @param idArea
	 * @param idsDocente
	 * @return
	 */
	public Map<Long, VeiculoPublicacaoAdapter> findClassificacaoQualisProducoes(long idArea, long idProposta, long idIssn){
		String sql = "SELECT propItem.ID_PROP_ITEM_FORM_PROD_DOCENTE, " +
				"			 COALESCE(veiculo.DS_TITULO_PADRONIZADO,veiculoAux.DS_TITULO_PADRONIZADO)," +
				"			 COALESCE(veiculo.CD_IDENTIFICADOR_VEICULO,veiculoAux.CD_IDENTIFICADOR_VEICULO),  " +
				"			 estrato.sg_estrato " +
				"	  FROM ppg_pcn.prop_producao_docente propProdDocente" +
				"		JOIN ppg_pcn.prop_docente propDocente ON propDocente.ID_PROP_DOCENTE = propProdDocente.ID_PROP_DOCENTE " +
				"		JOIN ppg_pcn.prop_item_form_prod_docente propItem ON propItem.ID_PROP_PRODUCAO_DOCENTE = propProdDocente.ID_PROP_PRODUCAO_DOCENTE" +
				"			AND propItem.id_lista = :idISSN" +
				"		LEFT JOIN ( " +
				"					SELECT v.ID_VEICULO_PUBLICACAO," +
				"						   v.DS_TITULO_PADRONIZADO," +
				"						   identificador.ID_IDENTIFICADOR_VEICULO," +
				"						   identificador.CD_IDENTIFICADOR_VEICULO" +
				"					FROM ppg_qualis.veiculo_publicacao v " +
				"						LEFT JOIN ppg_qualis.identificador_veiculo identificador ON v.id_identificador_veiculo = identificador.id_identificador_veiculo " +
				"				  ) veiculo ON veiculo.id_veiculo_publicacao = propItem.id_valor_classe " +
				"		LEFT JOIN ( " +
				"					SELECT v.ID_VEICULO_PUBLICACAO," +
				"						   v.DS_TITULO_PADRONIZADO," +
				"						   identificador.ID_IDENTIFICADOR_VEICULO," +
				"						   identificador.CD_IDENTIFICADOR_VEICULO" +
				"					FROM ppg_qualis.veiculo_publicacao v " +
				"						LEFT JOIN ppg_qualis.identificador_veiculo identificador ON v.id_identificador_veiculo = identificador.id_identificador_veiculo " +
				"				  ) veiculoAux ON ((propItem.ID_VALOR_CLASSE IS NULL OR propItem.ID_VALOR_CLASSE = 0) " +
				"									AND (propItem.TX_VALOR IS NOT NULL OR propItem.TX_VALOR != 'null') " +
				"									AND (veiculoAux.cd_identificador_veiculo = " +
				"										(substr(substr(REPLACE(propItem.TX_VALOR,'-'),1,8),1,4)||'-'||substr(substr(REPLACE(propItem.TX_VALOR,'-'),1,8),5,4))))" +
				"		LEFT JOIN (" +
				"					SELECT classificacao.id_veiculo_publicacao as idVeiculo, " +
				"						   MAX(classificacao.id_classificacao_veiculo) as idClassificacao " +
				"					FROM ppg_qualis.classificacao_veiculo classificacao " +
				"						JOIN ppg_qualis.fase_evento_area fase ON classificacao.id_evento_area_avaliacao = fase.id_fase_evento_area " +
				"						JOIN ppg_qualis.situacao_fase_evento_area situacao ON fase.id_situacao_fase_evento_area = situacao.id_situacao_fase_evento_area " +
				"					WHERE fase.id_area_avaliacao = :idArea " +
				"						AND situacao.id_tp_sit_fase_evento_area = :publicado" +
				"					GROUP BY classificacao.id_veiculo_publicacao " +
				"				  ) classificacaoAux ON classificacaoAux.idVeiculo = COALESCE(veiculo.ID_VEICULO_PUBLICACAO,veiculoAux.ID_VEICULO_PUBLICACAO) " +
				"		LEFT JOIN ppg_qualis.classificacao_veiculo classificacao ON classificacao.id_classificacao_veiculo = classificacaoAux.idClassificacao " +
				"		LEFT JOIN ppg_qualis.estrato estrato ON estrato.id_estrato = classificacao.id_estrato " +
				"	WHERE propDocente.ID_PROP_PROGRAMA = :idProposta";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idArea", idArea);
		q.setParameter("publicado", TipoSituacaoFaseEventoArea.PUBLICADO);
		q.setParameter("idISSN", idIssn);
		q.setParameter("idProposta", idProposta);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Map<Long, VeiculoPublicacaoAdapter> mapaVeiculos = new HashMap<Long, VeiculoPublicacaoAdapter>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			VeiculoPublicacao v = new VeiculoPublicacao();
			v.inicializaDados();
			v.getClassificacao().setEstrato(new Estrato());
			
			Long idItem = ((BigDecimal) obj[i++]).longValue();
			v.setTitulo((String)obj[i++]);
			v.getIdentificador().setCodigo((String)obj[i++]);
			v.getClassificacao().getEstrato().setSigla((String)obj[i++]);
			
			if (v.getTitulo() != null && v.getIdentificador().getCodigo() != null) 
				if (!mapaVeiculos.containsKey(idItem))
					mapaVeiculos.put(idItem, v);
			
		}
		
		return mapaVeiculos;
	}
	
	/**
	 * 
	 * @param idProducao
	 * @param issn
	 * @return
	 */
	public VeiculoPublicacao findIdentificadorVeiculoByPropostaProducao(Long idProducao, Long issn){
		try {
			String sql = "SELECT coalesce(veiculo.ID_VEICULO_PUBLICACAO,veiculoAux.ID_VEICULO_PUBLICACAO)," +
					"	  	coalesce(veiculo.DS_TITULO_PADRONIZADO,veiculoAux.DS_TITULO_PADRONIZADO)," +
					"       Coalesce(veiculo.ID_IDENTIFICADOR_VEICULO,veiculoAux.ID_IDENTIFICADOR_VEICULO)," +
					"	  	coalesce(veiculo.CD_IDENTIFICADOR_VEICULO,veiculoAux.CD_IDENTIFICADOR_VEICULO)" + 
					"	  FROM PPG_PCN.PROP_ITEM_FORM_PROD_DOCENTE propItem" +
					"		LEFT JOIN ( " +
					"					SELECT v.ID_VEICULO_PUBLICACAO," +
					"						   v.DS_TITULO_PADRONIZADO," +
					"						   identificador.ID_IDENTIFICADOR_VEICULO," +
					"						   identificador.CD_IDENTIFICADOR_VEICULO" +
					"				    FROM ppg_qualis.veiculo_publicacao v " +
					"						LEFT JOIN ppg_qualis.identificador_veiculo identificador ON v.id_identificador_veiculo = identificador.id_identificador_veiculo " +
					"				  ) veiculo ON veiculo.id_veiculo_publicacao = propItem.id_valor_classe " +
					"		LEFT JOIN ( " +
					"					SELECT v.ID_VEICULO_PUBLICACAO," +
					"						   v.DS_TITULO_PADRONIZADO," +
					"						   identificador.ID_IDENTIFICADOR_VEICULO," +
					"						   identificador.CD_IDENTIFICADOR_VEICULO" +
					"					FROM ppg_qualis.veiculo_publicacao v " +
					"						LEFT JOIN ppg_qualis.identificador_veiculo identificador ON v.id_identificador_veiculo = identificador.id_identificador_veiculo" +
					"				  ) veiculoAux ON ((propItem.ID_VALOR_CLASSE IS NULL OR propItem.ID_VALOR_CLASSE = 0) " +
					"									AND (propItem.TX_VALOR IS NOT NULL OR propItem.TX_VALOR != 'null') " +
					"									AND (veiculoAux.cd_identificador_veiculo = " +
					"											(substr(substr(REPLACE(propItem.TX_VALOR,'-'),1,8),1,4)||'-'||substr(substr(REPLACE(propItem.TX_VALOR,'-'),1,8),5,4))))" +
					"	   WHERE propItem.ID_PROP_PRODUCAO_DOCENTE = :idProducao " +
					"		AND propItem.ID_LISTA = :issn ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idProducao", idProducao);
			q.setParameter("issn", issn);
			
			q.setMaxResults(1);
			
			Object[] obj = (Object[]) q.getSingleResult();
			
			int i = 0;
			
			VeiculoPublicacao v = new VeiculoPublicacao();
			v.inicializaDados();
			v.setId(parseLong(obj[i++]));
			v.setTitulo(parseString(obj[i++]));
			v.getIdentificador().setId(parseLong(obj[i++]));
			v.getIdentificador().setCodigo(parseString(obj[i++]));
			
			return v;
		} catch (NoResultException e) {
			return null;
		}
	}
	
}