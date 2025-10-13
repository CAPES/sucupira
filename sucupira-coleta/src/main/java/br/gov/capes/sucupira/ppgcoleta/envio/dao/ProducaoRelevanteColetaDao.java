package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.jsf.AcompanhamentoEnvioColetaMBean;

/**
 * Responsável por realizar as consultas projetadas das produções relevantes no envio do coleta
 * 
 * @author Thalisson Muriel
 *
 */
public class ProducaoRelevanteColetaDao extends GenericDao{
	
	/**
	 * Recuperar em um map as {@link ProducaoRelevante}
	 * 
	 * @return
	 */
	private Map<TipoProducao, List<ProducaoRelevante>> getMapaProducoesRelevantes(){
		Map<TipoProducao, List<ProducaoRelevante>> mapa = new HashMap<TipoProducao, List<ProducaoRelevante>>();
		
		mapa.put(new TipoProducao(TipoProducao.ARTISTICA), new ArrayList<ProducaoRelevante>());
		mapa.put(new TipoProducao(TipoProducao.BIBLIOGRAFICA), new ArrayList<ProducaoRelevante>());
		mapa.put(new TipoProducao(TipoProducao.TECNICA), new ArrayList<ProducaoRelevante>());
		
		return mapa;
	}
	
	/**
	 * Recupera todas as {@link ProducaoRelevante} de acordo com o {@link Programa}
	 * 
	 * @see ProducaoRelevanteHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public Map<TipoProducao, List<ProducaoRelevante>> findByPrograma(long idPrograma, int ano){
		String sql = "SELECT producaoRel.id_relevancia_producao, producao.id_producao_intelectual, " +
				"producaoRel.id_programa, producaoRel.nr_ordem, tipo.id_tp_producao, tipo.nm_tp_producao " +
				"FROM ppg_online.relevancia_producao producaoRel " +
				"JOIN ppg_online.producao producao " +
				"	ON producaoRel.id_producao_intelectual = producao.id_producao_intelectual " +
				"JOIN ppg_online.tp_producao tipo " +
				"	ON producao.id_tp_producao = tipo.id_tp_producao " +
				"WHERE producao.dh_exclusao IS NULL " +
				"AND producaoRel.id_programa = :idPrograma " +
				"AND EXTRACT(YEAR FROM producao.dt_producao) = :ano " +
				"ORDER BY producaoRel.nr_ordem";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<TipoProducao, List<ProducaoRelevante>> mapa = getMapaProducoesRelevantes();
		
		for(int i = 0; i < lista.size(); i++){
			ProducaoRelevante producaoRelevante = new ProducaoRelevante();
			producaoRelevante.setPrograma(new Programa());
			producaoRelevante.setProducao(new Producao());
			producaoRelevante.getProducao().setTipo(new TipoProducao());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			producaoRelevante.setId(((BigDecimal)obj[j++]).longValue());
			producaoRelevante.getProducao().setId(((BigDecimal)obj[j++]).longValue());
			producaoRelevante.getPrograma().setId(((BigDecimal)obj[j++]).longValue());
			producaoRelevante.setNrOrdem(((BigDecimal)obj[j++]).longValue());
			producaoRelevante.getProducao().getTipo().setId(((BigDecimal)obj[j++]).longValue());
			producaoRelevante.getProducao().getTipo().setNome((String)obj[j++]);
			
			mapa.get(producaoRelevante.getProducao().getTipo()).add(producaoRelevante);
		}
		
		return mapa;
	}
	
	/**
	 * Recupera apenas alguns dados das {@link ProducaoRelevante} de acordo com o 
	 * {@link Programa} para exibi-los na listagem
	 * 
	 * @see AcompanhamentoEnvioColetaMBean - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<ProducaoRelevante> findViewByPrograma(long idPrograma, int ano){
		String sql = "SELECT producaoRel.id_relevancia_producao, producaoRel.nr_ordem AS ordem, " +
				"producao.id_producao_intelectual, producao.nm_producao, producao.dt_producao, " +
				"tipoProducao.id_tp_producao, tipoProducao.nm_tp_producao, " +
				"subtipoProducao.id_tp_subtp_producao, subtipoProducao.nm_tp_subtp_producao, " +
				"autor.id_autor, autor.nr_ordem, autor.NM_AUTOR, pessoa.nm_pessoa " +
				
				"FROM ppg_online.relevancia_producao producaoRel " +
				"JOIN ppg_online.producao producao " +
				"	ON producaoRel.id_producao_intelectual = producao.id_producao_intelectual " +
				"JOIN ppg_online.tp_producao tipoProducao " +
				"	ON producao.id_tp_producao = tipoProducao.id_tp_producao " +
				"JOIN ppg_online.tp_subtp_producao subtipoProducao " +
				"	ON producao.id_tp_subtp_producao = subtipoProducao.id_tp_subtp_producao " +
				
				//Autor Principal
				" JOIN ppg_online.autor autor ON producao.id_producao_intelectual = autor.id_producao_intelectual " +
				" LEFT JOIN corporativo.relacionamento_pessoa rel on rel.id_relacionamento = autor.ID_REL_AUTOR " +
				" LEFT JOIN corporativo.papel_pessoa sub on sub.id_papel_pessoa = rel.id_sub_papel " +
				" LEFT JOIN corporativo.pessoa pessoa on pessoa.id_pessoa = sub.id_pessoa " +
				
				"WHERE producao.dh_exclusao IS NULL AND producaoRel.id_programa = :idPrograma " +
				" AND EXTRACT(YEAR FROM producao.dt_producao) = :ano " +
				"ORDER BY producaoRel.nr_ordem, producao.nm_producao, autor.nr_ordem";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<ProducaoRelevante> producoes = new ArrayList<ProducaoRelevante>();
		
		for(int i = 0; i < lista.size(); i++){
			ProducaoRelevante producaoRel = new ProducaoRelevante();
			producaoRel.setProducao(new Producao());
			producaoRel.getProducao().setAutorPrincipal(new AutorProducao());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			producaoRel.setId(((BigDecimal)obj[j++]).longValue());
			producaoRel.setNrOrdem(((BigDecimal)obj[j++]).longValue());
			producaoRel.getProducao().setId(((BigDecimal)obj[j++]).longValue());
			producaoRel.getProducao().setNome((String)obj[j++]);
			producaoRel.getProducao().setDataProducao((Date)obj[j++]);
			producaoRel.getProducao().getTipo().setId(((BigDecimal)obj[j++]).longValue());
			producaoRel.getProducao().getTipo().setNome((String)obj[j++]);
			producaoRel.getProducao().getSubtipo().setId(((BigDecimal)obj[j++]).longValue());
			producaoRel.getProducao().getSubtipo().setNome((String)obj[j++]);
			producaoRel.getProducao().getAutorPrincipal().setId(((BigDecimal)obj[j++]).longValue());
			producaoRel.getProducao().getAutorPrincipal().setNumeroOrdem(((BigDecimal)obj[j++]).longValue());
			producaoRel.getProducao().getAutorPrincipal().setNomeAutor((String)obj[j++]);
			
			if(producaoRel.getProducao().getAutorPrincipal().getNomeAutor() == null)
				producaoRel.getProducao().getAutorPrincipal().setNomeAutor((String)obj[j++]);
			
			if(!producoes.contains(producaoRel))
				producoes.add(producaoRel);
		}
		
		return producoes;
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link ProducaoRelevante} do 
	 * {@link Programa}
	 * 
	 * @param idPrograma
	 * @return
	 * @throws DAOException
	 */
	public long findQtdByPrograma(long idPrograma, int ano){
		try {
			String sql = "SELECT COUNT(DISTINCT producaoRel.id_relevancia_producao) " +
					" FROM ppg_online.relevancia_producao producaoRel " +
					" JOIN ppg_online.producao producao " +
					"	ON producaoRel.id_producao_intelectual = producao.id_producao_intelectual " +
					" WHERE producao.dh_exclusao IS NULL AND producaoRel.id_programa = :idPrograma" +
					" AND EXTRACT(YEAR FROM producao.dt_producao) = :ano ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("ano", ano);
			
			Long qtdProducoes = ((BigDecimal)q.getSingleResult()).longValue();
			
			return qtdProducoes;
		} catch (NoResultException e) {
			return 0;
		}
	}

}
