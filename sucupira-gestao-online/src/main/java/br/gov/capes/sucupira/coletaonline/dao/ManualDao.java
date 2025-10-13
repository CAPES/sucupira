package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;
import javax.persistence.TypedQuery;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Manual;
import br.gov.capes.sucupira.coletaonline.dominio.TipoManual;

/**
 * DAO responsável pelas consultas referentes aos manuais
 * 
 * @author Rafael Amorim
 *
 */
public class ManualDao extends GenericDao{


	/**
	 * Retorna o Manual pelo id
	 * 
	 * @param idManual
	 * @return
	 */
	public Manual findManual(long idManual){
		String sql = " SELECT manual.id_manual, id_documento, dh_cadastro, ds_manual, manual.in_publicado " +
				" FROM ppg_online.manual manual " +
				" WHERE manual.ID_MANUAL =:idManual ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idManual", idManual);

		Manual manual = new Manual();
		List<Object[]> lista = q.getResultList();

		if (!ValidatorUtil.isEmpty(lista)){
			int i = 0;
			for (Object[] obj : lista){
				manual.setId(((BigDecimal)obj[i++]).longValue());
				manual.setIdArquivo(((BigDecimal)obj[i++]).longValue());
				manual.setDhCadastro((Date) obj[i++]);
				manual.setDescricao((String) obj[i++]);
				manual.setPublicado(((BigDecimal) obj[i++]).longValue() == 1 ? true : false);
			}
		}

		return manual;
	}

	/**
	 * Retorna o atual manual de acordo com o tipo passado
	 * 
	 * @param idTipoManual
	 * @return
	 */
	public Manual findUltimoManualByTipoManual(long idTipoManual){

		String sql = " SELECT m.ID_MANUAL, m.DS_MANUAL, m.DH_CADASTRO, m.IN_PUBLICADO, m.ID_DOCUMENTO  " +
				" FROM PPG_ONLINE.MANUAL m " +
				" WHERE m.ID_TIPO_MANUAL = :idTipoManual " +
				" ORDER BY m.ID_MANUAL DESC ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoManual", idTipoManual);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Manual manual = new Manual();

		if (ValidatorUtil.isNotEmpty(lista)){
			for (Object[] obj : lista){
				int i = 0;
				
				manual.setId(parseLong(obj[i++]));
				manual.setDescricao(parseString(obj[i++]));
				manual.setDhCadastro(parseDate(obj[i++]));
				manual.setPublicado(parseBoolean(obj[i++]));
				manual.setIdArquivo(parseLong(obj[i++]));
			}
		}
		
		return manual;
	}
	
	/**
	 * Retorna todos os manuais
	 * 
	 * 
	 * @return
	 */
	public List<Manual> findManualPublicado(){
		String sql = " SELECT manual.id_manual, id_documento, dh_cadastro, ds_manual, " +
				" manual.in_publicado, tipoManual.ID_TIPO_MANUAL , tipoManual.NM_TIPO_MANUAL " +
				" FROM ppg_online.manual manual " +
				" JOIN ppg_online.tipo_manual tipoManual " +
				" ON tipoManual.ID_TIPO_MANUAL = manual.ID_TIPO_MANUAL "+
				" WHERE manual.IN_PUBLICADO = 1 "; 

		Query q = getEntityManager().createNativeQuery(sql);


		List<Object[]> lista = q.getResultList();
		List<Manual> result = new ArrayList<Manual>();
		for (Object[] obj : lista){
			int i = 0;
			Manual manual = new Manual();
			manual.setId(((BigDecimal)obj[i++]).longValue());
			manual.setIdArquivo(((BigDecimal)obj[i++]).longValue());
			manual.setDhCadastro((Date) obj[i++]);
			manual.setDescricao((String) obj[i++]);
			manual.setPublicado(((BigDecimal) obj[i++]).longValue() == 1 ? true : false);
			TipoManual tipo = new TipoManual();
			tipo.setId(((BigDecimal) obj[i++]).longValue());
			tipo.setNome((String) obj[i++]);
			manual.setTipoManual(tipo);
			result.add(manual);
		}


		return result;

	}
	

	/**
	 * Retorna todos os manuais
	 * @param paginacaoListagem 
	 * 
	 * 
	 * @return
	 */
	public List<Manual> findAllManual(PaginacaoListagem paginacaoListagem){
		String select = " SELECT manual.id_manual, id_documento, dh_cadastro, ds_manual, " +
				" manual.in_publicado, manual.AN_MANUAL, manual.NR_MANUAL, " +
				" tipoManual.ID_TIPO_MANUAL , tipoManual.NM_TIPO_MANUAL ";
		
		String sql = " FROM ppg_online.manual manual " +
				" JOIN ppg_online.tipo_manual tipoManual " +
				" ON tipoManual.ID_TIPO_MANUAL = manual.ID_TIPO_MANUAL " +
				" ORDER BY manual.ds_manual DESC"; 

		Query q = getEntityManager().createNativeQuery(select + sql);
		
		if(paginacaoListagem != null){
			Query count = getEntityManager().createNativeQuery("SELECT count(distinct manual.id_manual)" + sql);
			
			Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			paginacaoListagem.setTotalRegistros(Integer.parseInt(""+quant));
			
			q.setFirstResult(paginacaoListagem.getFirstResult());
			q.setMaxResults(paginacaoListagem.getMaxResult());
		}

		
		List<Object[]> lista = q.getResultList();
		List<Manual> result = new ArrayList();
		for (Object[] obj : lista){
			int i = 0;
			Manual manual = new Manual();
			manual.setId(((BigDecimal)obj[i++]).longValue());
			manual.setIdArquivo(((BigDecimal)obj[i++]).longValue());
			manual.setDhCadastro((Date) obj[i++]);
			manual.setDescricao((String) obj[i++]);
			manual.setPublicado(((BigDecimal) obj[i++]).longValue() == 1 ? true : false);
			manual.setAnoManual(parseInteger(obj[i++]));
			manual.setNrManual(parseInteger(obj[i++]));
			
			TipoManual tipo = new TipoManual();
			tipo.setId(((BigDecimal) obj[i++]).longValue());
			tipo.setNome((String) obj[i++]);
			manual.setTipoManual(tipo);
			
			if(!result.contains(manual.getId()))
				result.add(manual);
		}


		return result;

	}

	public List<TipoManual> findAllTipoManual(){
		String sql = " SELECT ID_TIPO_MANUAL, NM_TIPO_MANUAL "+
				" FROM PPG_ONLINE.TIPO_MANUAL " +
				" ORDER BY NM_TIPO_MANUAL";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<TipoManual> result = new ArrayList<TipoManual>();
		for(Object[] obj : lista){
			int i = 0;
			
			TipoManual tipo = new TipoManual();
			tipo.setId(parseLong(obj[i++]));
			tipo.setNome(parseString(obj[i++]));
			
			result.add(tipo);
		}

		return result;
	}

	public List<Manual> findManuais(int ano, String palavraChave, long tipoManual, Integer nrManual, 
										String descricaoConsulta, PaginacaoListagem paginacao, 
										boolean acessoCoordArea, boolean acessoCoordPpg, boolean acessoPortalIes,boolean acessoCoordAdjunto) {
		
		String select = "SELECT manual.id_manual, manual.id_documento," + 
				"  manual.dh_cadastro, manual.ds_manual," + 
				"  manual.in_publicado, manual.AN_MANUAL," + 
				"  manual.NR_MANUAL, manual.TX_PALAVRA_CHAVE," +
				"  tipoManual.ID_TIPO_MANUAL, tipoManual.NM_TIPO_MANUAL";
				
		String sql = " FROM PPG_ONLINE.MANUAL manual" +
				" JOIN PPG_ONLINE.TIPO_MANUAL tipoManual " +
				" ON tipoManual.ID_TIPO_MANUAL = manual.ID_TIPO_MANUAL " +
				" WHERE 1 = 1 "; 
		
		if(acessoCoordPpg)
			sql += " AND manual.IN_COORDENADOR_PPG = 1";
		
		if(acessoCoordArea)
			sql += " AND manual.IN_COORDENADOR_AREA = 1";

		if(acessoCoordAdjunto)
			sql += " AND manual.IN_COORDENADOR_ADJUNTO = 1";
		
		if(acessoPortalIes)
			sql += " AND manual.IN_IES = 1";
		
		if(ano > 0)
			sql += " AND manual.an_manual = :ano";
		
		if(ValidatorUtil.isNotEmpty(palavraChave))
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("manual.tx_palavra_chave", "'%' || :palavraChave || '%'");
		
		if(ValidatorUtil.isNotEmpty(descricaoConsulta))
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("manual.ds_manual", "'%' || :descricaoConsulta || '%'");
		
		if(tipoManual > 0)
			sql += " AND tipoManual.id_tipo_manual = :tipoManual";
		
		if(nrManual > 0)
			sql += " AND manual.nr_manual = :nrManual";
		
		
		sql += " ORDER BY manual.ds_manual DESC";

		Query q = getEntityManager().createNativeQuery(select + sql);
		
		if(ano > 0)
			q.setParameter("ano", ano);
		
		if(ValidatorUtil.isNotEmpty(palavraChave))
			q.setParameter("palavraChave", palavraChave);
		
		if(ValidatorUtil.isNotEmpty(descricaoConsulta))
			q.setParameter("descricaoConsulta", descricaoConsulta);
		
		if(tipoManual > 0)
			q.setParameter("tipoManual", tipoManual);
		
		if(nrManual > 0)
			q.setParameter("nrManual", nrManual);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT count(distinct manual.id_manual)" + sql);
			
			if(ano > 0)
				count.setParameter("ano", ano);
			
			if(ValidatorUtil.isNotEmpty(palavraChave))
				count.setParameter("palavraChave", palavraChave);
			
			if(ValidatorUtil.isNotEmpty(descricaoConsulta))
				count.setParameter("descricaoConsulta", descricaoConsulta);
			
			if(tipoManual > 0)
				count.setParameter("tipoManual", tipoManual);
			
			if(nrManual > 0)
				count.setParameter("nrManual", nrManual);
			
			Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			paginacao.setTotalRegistros(Integer.parseInt(""+quant));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<Object[]> lista = q.getResultList();
		List<Manual> result = new ArrayList();
		for (Object[] obj : lista){
			int i = 0;
			Manual manual = new Manual();
			manual.setId(((BigDecimal)obj[i++]).longValue());
			manual.setIdArquivo(((BigDecimal)obj[i++]).longValue());
			manual.setDhCadastro((Date) obj[i++]);
			manual.setDescricao((String) obj[i++]);
			manual.setPublicado(((BigDecimal) obj[i++]).longValue() == 1 ? true : false);
			manual.setAnoManual(parseInteger(obj[i++]));
			manual.setNrManual(parseInteger(obj[i++]));
			manual.setPalavrasChave(parseString(obj[i++]));
			
			TipoManual tipo = new TipoManual();
			tipo.setId(((BigDecimal) obj[i++]).longValue());
			tipo.setNome((String) obj[i++]);
			manual.setTipoManual(tipo);
			
			if(!result.contains(manual.getId()))
				result.add(manual);
		}
		return result;
	}
	
	public List<Manual> findManuaisAvaliacao() {

		String hql = new String(" Select m from Manual m where m.isModuloAvaliacao = 1");
		return getEntityManager().createQuery(hql, Manual.class).getResultList();
	}
	
	public List<Manual> findManuaisCursosAvaliados() {

		String hql = new String(" Select m from Manual m where m.isModuloCursosAvaliados = 1");
		return getEntityManager().createQuery(hql, Manual.class).getResultList();
	}
	
	public List<Manual> findManuaisColeta(){

		String hql = new String(" Select m from Manual m where m.isModuloColeta = 1");
		return getEntityManager().createQuery(hql, Manual.class).getResultList();
		
	}
	
	public List<Manual> findManuaisQuadrienal() {

		String hql = new String(" Select m from Manual m where m.isModuloAvaliacaoQuadrienal = 1");
		return getEntityManager().createQuery(hql, Manual.class).getResultList();
	}
	
	public List<Manual> findManuaisAPCN(){

		String hql = new String(" Select m from Manual m where m.isModuloApcn = 1");
		return getEntityManager().createQuery(hql, Manual.class).getResultList();
		
	}
	
	public List<Manual> findManuaisPci() {

		String hql = new String(" Select m from Manual m where m.isModuloPci = 1");
		return getEntityManager().createQuery(hql, Manual.class).getResultList();
	}
	
	public List<Manual> findManuaisQualis() {

		String hql = new String(" Select m from Manual m where m.isModuloQualis = 1");
		return getEntityManager().createQuery(hql, Manual.class).getResultList();
	}
	
	public List<Manual> findManuaisDadosEstatisticas() {

		String hql = new String(" Select m from Manual m where m.isModuloDadosEstatisticas = 1");
		return getEntityManager().createQuery(hql, Manual.class).getResultList();
	}
	
	public List<Long> findIdsArquivosByTipoManual(long tipoManual, boolean isAcessoCoordArea, boolean isAcessoCoordPpg, boolean isAcessoIes, boolean isAcessoCoordAdjunto){
		
		String hql = "SELECT m.idArquivo" +
		" FROM Manual m " +
		" JOIN m.tipoManual tp " +
		" WHERE tp.id =:tipoManual ";
		
		if(isAcessoCoordArea)
			hql += " AND m.portalCoordArea = 1";
		
		if(isAcessoCoordPpg)
			hql += " AND m.portalCoordPpg = 1";
		
		if(isAcessoIes)
			hql += " AND m.portalIes = 1";
		
		if(isAcessoCoordAdjunto)
			hql += " AND m.portalCoordAdjunto = 1";
		
		TypedQuery<Long> q = getEntityManager().createQuery(hql,  Long.class);
		q.setParameter("tipoManual", tipoManual);
		
		return q.getResultList();
	}

	public List<Long> findIdsArquivosManuais(boolean isAcessoCoordArea, boolean isAcessoCoordPpg, boolean isAcessoIes, boolean isAcessoCoordAdjunto){
	
		List<Long> tipos = new ArrayList();
		tipos.add(TipoManual.OFICIO);
		tipos.add(TipoManual.BOLETIM);
		
		String hql = "SELECT m.idArquivo" +
		" FROM Manual m " +
		" JOIN m.tipoManual tp " +
		" WHERE " + SQLUtil.gerarStringIn("tp.id", tipos);
		
		if(isAcessoCoordArea)
			hql += " AND m.portalCoordArea = 1";
		
		if(isAcessoCoordPpg)
			hql += " AND m.portalCoordPpg = 1";
		
		if(isAcessoIes)
			hql += " AND m.portalIes = 1";
		
		if(isAcessoCoordAdjunto)
			hql += "AND m.portalCoordAdjunto = 1";
		
		TypedQuery<Long> q = getEntityManager().createQuery(hql,  Long.class);
		
		return q.getResultList();
	}
	
	public long findQtdOficioByPortal(boolean isAcessoCoordArea, boolean isAcessoCoordPpg, boolean isAcessoIes){
		
		String hql = "SELECT COUNT(DISTINCT m.id)" +
		" FROM Manual m " +
		" JOIN m.tipoManual tp " +
		" WHERE tp.id = :tipo";
		
		if(isAcessoCoordArea)
			hql += " AND m.portalCoordArea = 1";
		
		if(isAcessoCoordPpg)
			hql += " AND m.portalCoordPpg = 1";
		
		if(isAcessoIes)
			hql += " AND m.portalIes = 1";
		
		TypedQuery<Long> q = getEntityManager().createQuery(hql,  Long.class);
		q.setParameter("tipo", TipoManual.OFICIO);
		
		return q.getSingleResult();
	}
}
