package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoProducao;

/**
 * DAO responsável por consultas que retornam a associação do trabalho de conclusão com produções
 * @author Jusabe Samuel
 *
 */
public class TrabalhoConclusaoProducaoDao extends GenericDao{

	/**
	 * Retornar as produções associadas a um trabalho de conclusão
	 * 
	 * @return
	 */
	public List<TrabalhoConclusaoProducao> findByTrabalhoConclusao(long idTrab){

		List<TrabalhoConclusaoProducao> lista = new ArrayList<TrabalhoConclusaoProducao>();
		
		HashMap<Long,List<TrabalhoConclusaoProducao>> map = findByTrabalhoConclusaoAno(Arrays.asList(idTrab), 0);
		if(!map.isEmpty() && map.containsKey(idTrab))
			lista = map.get(idTrab);
		
		return lista;
	}

	/**
	 * Retorna um mapa contendo a lista de produção associada a data Trabalho de Conclusão
	 * @param idsTrabalhoConclusao
	 * @param ano
	 * @return
	 */
	public HashMap<Long, List<TrabalhoConclusaoProducao>> findByTrabalhoConclusaoAno(Collection<Long> idsTrabalhoConclusao, int ano) {
		
		String sql =  	" SELECT DISTINCT trabProd.ID_TRAB_CONCLUSAO_PRODUCAO, trabProd.id_trabalho_conclusao, "+
		                " trabProd.id_producao_intelectual,  prod.nm_producao, prod.dt_producao, "+
		                " prod.ID_TP_PRODUCAO, tpProd.NM_TP_PRODUCAO, "+
		                " prod.ID_TP_SUBTP_PRODUCAO, tpSubProd.NM_TP_SUBTP_PRODUCAO "+
		                
		                " FROM ppg_online.trab_conclusao_producao trabProd "+
		                " JOIN ppg_online.producao prod ON prod.id_producao_intelectual = trabProd.id_producao_intelectual "+
		                " JOIN PPG_ONLINE.TP_PRODUCAO tpProd ON tpProd.ID_TP_PRODUCAO = prod.ID_TP_PRODUCAO "+
		                " JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO tpSubProd ON tpSubProd.ID_TP_SUBTP_PRODUCAO = prod.ID_TP_SUBTP_PRODUCAO "+
		                " WHERE prod.dh_exclusao IS NULL " +
		                " AND " + SQLUtil.gerarStringIn("trabProd.id_trabalho_conclusao", idsTrabalhoConclusao);
		
		if(ano > 0)
			sql += " AND EXTRACT(YEAR FROM prod.dt_producao) = :ano ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(ano > 0)
			q.setParameter("ano", ano);
		
		HashMap<Long, List<TrabalhoConclusaoProducao>> map = new HashMap<Long, List<TrabalhoConclusaoProducao>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			TrabalhoConclusaoProducao tcp = new TrabalhoConclusaoProducao();
			tcp.setId(((BigDecimal)obj[i++]).longValue());
			tcp.setTrabalhoConclusao(new TrabalhoConclusao());
			tcp.getTrabalhoConclusao().setId(((BigDecimal)obj[i++]).longValue());
			
			tcp.setProducao(new Producao());
			tcp.getProducao().setId(((BigDecimal)obj[i++]).longValue());
			tcp.getProducao().setNome((String)obj[i++]);
			tcp.getProducao().setDataProducao((Date)obj[i++]);
			tcp.getProducao().setTipo(new TipoProducao(((BigDecimal)obj[i++]).longValue()));
			tcp.getProducao().getTipo().setNome((String)obj[i++]);
			tcp.getProducao().setSubtipo(new SubtipoProducao(((BigDecimal)obj[i++]).longValue()));
			tcp.getProducao().getSubtipo().setNome((String)obj[i++]);
			
			if(!map.containsKey(tcp.getTrabalhoConclusao().getId()))
				map.put(tcp.getTrabalhoConclusao().getId(), new ArrayList<TrabalhoConclusaoProducao>());
			
			map.get(tcp.getTrabalhoConclusao().getId()).add(tcp);
		}
		
		return map;
	}
	
	/** 
	 *  Retorna um mapa contendo os Trabalhos de Conlusão associados à produção no caso de uso Produção Intelectual
	 *  @param idsProducoes
	 *  @param ano
	 *  
	 * */
	public HashMap<Long, List<TrabalhoConclusaoProducao>> findByProducaoAno(Collection<Long> idsProducoes, int ano) {
		
		String sql =  	" SELECT DISTINCT trabProd.ID_TRAB_CONCLUSAO_PRODUCAO, trabProd.id_trabalho_conclusao, "+
		                " trabProd.id_producao_intelectual,  prod.nm_producao, prod.dt_producao, "+
		                " prod.ID_TP_PRODUCAO, tpProd.NM_TP_PRODUCAO, "+
		                " prod.ID_TP_SUBTP_PRODUCAO, tpSubProd.NM_TP_SUBTP_PRODUCAO "+
		                
		                " FROM ppg_online.trab_conclusao_producao trabProd "+
		                " JOIN ppg_online.producao prod ON prod.id_producao_intelectual = trabProd.id_producao_intelectual "+
		                " JOIN PPG_ONLINE.TP_PRODUCAO tpProd ON tpProd.ID_TP_PRODUCAO = prod.ID_TP_PRODUCAO "+
		                " JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO tpSubProd ON tpSubProd.ID_TP_SUBTP_PRODUCAO = prod.ID_TP_SUBTP_PRODUCAO "+
		                " WHERE prod.dh_exclusao IS NULL " +
		                " AND trabProd.IN_PRODUCAO_PPG_ACADEMICO = 1 " +
		                " AND " + SQLUtil.gerarStringIn("trabProd.ID_PRODUCAO_INTELECTUAL", idsProducoes);
		
		if(ano > 0)
			sql += " AND EXTRACT(YEAR FROM prod.dt_producao) = :ano ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(ano > 0)
			q.setParameter("ano", ano);
		
		HashMap<Long, List<TrabalhoConclusaoProducao>> map = new HashMap<Long, List<TrabalhoConclusaoProducao>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			TrabalhoConclusaoProducao tcp = new TrabalhoConclusaoProducao();
			tcp.setId(((BigDecimal)obj[i++]).longValue());
			tcp.setTrabalhoConclusao(new TrabalhoConclusao());
			tcp.getTrabalhoConclusao().setId(((BigDecimal)obj[i++]).longValue());
			
			tcp.setProducao(new Producao());
			tcp.getProducao().setId(((BigDecimal)obj[i++]).longValue());
			tcp.getProducao().setNome((String)obj[i++]);
			tcp.getProducao().setDataProducao((Date)obj[i++]);
			tcp.getProducao().setTipo(new TipoProducao(((BigDecimal)obj[i++]).longValue()));
			tcp.getProducao().getTipo().setNome((String)obj[i++]);
			tcp.getProducao().setSubtipo(new SubtipoProducao(((BigDecimal)obj[i++]).longValue()));
			tcp.getProducao().getSubtipo().setNome((String)obj[i++]);
			
			if(!map.containsKey(tcp.getProducao().getId()))
				map.put(tcp.getProducao().getId(), new ArrayList<TrabalhoConclusaoProducao>());
			
			map.get(tcp.getProducao().getId()).add(tcp);
		}
		
		return map;
	}
	
	/**
	 * 
	 * Retorna os trabalhos de conclusão associados a produção intelectual passada.
	 * 
	 * @param idProducao
	 * @return
	 */
	public List<TrabalhoConclusao> findTrabalhoConclusaoAssociadoProducaoByProducao(long idProducao){
		
		String sql = "SELECT tcc.ID_PRODUCAO_INTELECTUAL, tcc.NM_PRODUCAO " +
				"	  FROM PPG_ONLINE.TRAB_CONCLUSAO_PRODUCAO tcp" +
				"		JOIN PPG_ONLINE.PRODUCAO tcc ON tcc.ID_PRODUCAO_INTELECTUAL = tcp.ID_TRABALHO_CONCLUSAO" +
				"	  WHERE tcp.ID_PRODUCAO_INTELECTUAL = :idProducao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProducao", idProducao);
		
		List<TrabalhoConclusao> resultado = new ArrayList<TrabalhoConclusao>();
		
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			TrabalhoConclusao tcc = new TrabalhoConclusao();
			tcc.setId(parseLong(obj[i++]));
			tcc.setProducao(new Producao());
			tcc.getProducao().setNome(parseString(obj[i++]));
			resultado.add(tcc);
		}
			
		return resultado;
		
	}
	
	/**
	 * 
	 * Retorna os trabalhos de conclusão associados a produção intelectual passada.
	 * 
	 * @param idProducao
	 * @return
	 */
	public Map<Long,List<TrabalhoConclusao>> findTrabalhoConclusaoAssociadoProducaoByProducao(List<Long> idProducoes){
		
		String sql = "SELECT tcp.ID_PRODUCAO_INTELECTUAL, " +
				"			 tcc.ID_TRABALHO_CONCLUSAO, " +
				"			 producaoTCC.NM_PRODUCAO, " +
				"			 producaoTCC.DT_PRODUCAO, " +
				"			 autor.ID_PESSOA, " +
				"			 autor.NM_PESSOA, " +
				"			 subTipo.ID_TP_SUBTP_PRODUCAO, " +
				"			 subTipo.NM_TP_SUBTP_PRODUCAO" +
				"	   FROM PPG_ONLINE.TRAB_CONCLUSAO_PRODUCAO tcp" +
				"		JOIN PPG_ONLINE.TRABALHO_CONCLUSAO tcc ON tcc.ID_TRABALHO_CONCLUSAO = tcp.ID_TRABALHO_CONCLUSAO" +
				"		JOIN PPG_ONLINE.PRODUCAO producaoTCC ON producaoTCC.ID_PRODUCAO_INTELECTUAL = tcc.ID_TRABALHO_CONCLUSAO" +
				"		JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO subTipo ON subTipo.ID_TP_SUBTP_PRODUCAO = producaoTCC.ID_TP_SUBTP_PRODUCAO" +
				"		JOIN PPG_ONLINE.TRABALHO_CONCLUSAO_ORIENTACAO tco ON tco.ID_TRABALHO_CONCLUSAO = tcc.ID_TRABALHO_CONCLUSAO" +
				"		JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relAutor ON relAutor.ID_RELACIONAMENTO = tco.ID_REL_AUTOR" +
				"		JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = relAutor.ID_SUB_PAPEL" +
				"		JOIN CORPORATIVO.PESSOA autor ON autor.ID_PESSOA = subPapel.ID_PESSOA" +
				"	   WHERE " + SQLUtil.gerarStringIn("tcp.ID_PRODUCAO_INTELECTUAL", idProducoes);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		Map<Long,List<TrabalhoConclusao>> resultado = new HashMap<Long,List<TrabalhoConclusao>>();
		
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			Long idProducao = parseLong(obj[i++]);
			
			TrabalhoConclusao tcc = new TrabalhoConclusao();
			tcc.setProducao(new Producao());
			tcc.setAutorSelecionado(new AutorProducao());
			tcc.setId(parseLong(obj[i++]));
			tcc.getProducao().setNome(parseString(obj[i++]));
			tcc.getProducao().setDataProducao(parseDate(obj[i++]));
			tcc.getAutorSelecionado().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			tcc.getAutorSelecionado().getPessoa().setNmPessoa(parseString(obj[i++]));
			tcc.getProducao().setSubtipo(new SubtipoProducao(parseLong(obj[i++])));
			tcc.getProducao().getSubtipo().setNome(parseString(obj[i++]));
			
			if (!resultado.containsKey(idProducao))
				resultado.put(idProducao, new ArrayList<TrabalhoConclusao>());
			
			if (!resultado.get(idProducao).contains(tcc))
				resultado.get(idProducao).add(tcc);
		}
			
		return resultado;
		
	}
	
	public List<TrabalhoConclusaoProducao> findTrabalhoConclusaoProducaoByProducao(Long idProducao){
		
		String sql = "SELECT tcp.ID_TRAB_CONCLUSAO_PRODUCAO, tcc.ID_TRABALHO_CONCLUSAO, " +
				"			 producaoTCC.NM_PRODUCAO, " +
				"			 producaoTCC.DT_PRODUCAO, " +
				"			 autor.ID_PESSOA, " +
				"			 autor.NM_PESSOA " +
				"	   FROM PPG_ONLINE.TRAB_CONCLUSAO_PRODUCAO tcp" +
				"		JOIN PPG_ONLINE.TRABALHO_CONCLUSAO tcc ON tcc.ID_TRABALHO_CONCLUSAO = tcp.ID_TRABALHO_CONCLUSAO" +
				"		JOIN PPG_ONLINE.PRODUCAO producaoTCC ON producaoTCC.ID_PRODUCAO_INTELECTUAL = tcc.ID_TRABALHO_CONCLUSAO" +
				"		JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO subTipo ON subTipo.ID_TP_SUBTP_PRODUCAO = producaoTCC.ID_TP_SUBTP_PRODUCAO" +
				"		JOIN PPG_ONLINE.TRABALHO_CONCLUSAO_ORIENTACAO tco ON tco.ID_TRABALHO_CONCLUSAO = tcc.ID_TRABALHO_CONCLUSAO" +
				"		JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relAutor ON relAutor.ID_RELACIONAMENTO = tco.ID_REL_AUTOR" +
				"		JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = relAutor.ID_SUB_PAPEL" +
				"		JOIN CORPORATIVO.PESSOA autor ON autor.ID_PESSOA = subPapel.ID_PESSOA" +
				"	   WHERE tcp.ID_PRODUCAO_INTELECTUAL = :idProducao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProducao", idProducao);

		 List<TrabalhoConclusaoProducao> trabalhos = new ArrayList<>();
		
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			TrabalhoConclusaoProducao tcc = new TrabalhoConclusaoProducao();
			
			tcc.setId(parseLong(obj[i++]));
			tcc.setTrabalhoConclusao(new TrabalhoConclusao());
			tcc.getTrabalhoConclusao().setProducao(new Producao());
			tcc.getTrabalhoConclusao().setId(parseLong(obj[i++]));
			tcc.getTrabalhoConclusao().getProducao().setNome(parseString(obj[i++]));
			tcc.getTrabalhoConclusao().getProducao().setDataProducao(parseDate(obj[i++]));
			tcc.getTrabalhoConclusao().setAutorSelecionado(new AutorProducao());
			tcc.getTrabalhoConclusao().getAutorSelecionado().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			tcc.getTrabalhoConclusao().getAutorSelecionado().getPessoa().setNmPessoa(parseString(obj[i++]));
	
			trabalhos.add(tcc);
		}
			
		return trabalhos;
	}
	
	public boolean isTrabalhoConclusaoColetado(long idTrabalho) {
		
		String sql = " SELECT 1 " +
					 " FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma " +
					 " JOIN ppg_coleta.add_producao_intelectual addProducao ON addProducao.id_add_foto_programa = addPrograma.id_add_foto_programa " +
					 " JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON addProgramaIes.id_add_foto_programa_ies = addProducao.id_add_foto_programa_ies " +
					 " JOIN ppg_coleta.add_producao_autor addAutor ON addAutor.id_add_producao_intelectual = addProducao.id_add_producao_intelectual " +
					 " JOIN ppg_coleta.add_discente addDiscente ON addDiscente.id_add_discente = addAutor.id_add_discente " +
					 " JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addPrograma.ID_CALENDARIO_EVENTO " +
					 " WHERE addProducao.ID_PRODUCAO_INTELECTUAL = :idTrabalho " +
					 " AND addProducao.id_tipo_producao = :idTipoTrabalho";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTrabalho", idTrabalho);
		q.setParameter("idTipoTrabalho", TipoProducao.TRABALHO_CONCLUSAO);
		
		return q.getResultList().isEmpty() ? false : true;
	}
}
