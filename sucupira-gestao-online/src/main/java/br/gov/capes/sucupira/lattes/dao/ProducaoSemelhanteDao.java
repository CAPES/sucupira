package br.gov.capes.sucupira.lattes.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.lattes.dominio.ParametrosLattes;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class ProducaoSemelhanteDao extends GenericDao{
	
	/**
	 * Retorna uma lista de {@link Producao} de produções semelhantes sem referência.
	 * 
	 * @param titulo
	 * @param idPrograma
	 * @param idInstituicaoEnsino
	 * @param idTipo
	 * @param idSubtipo
	 * @param ano
	 * @return
	 */
	public List<Producao> findProducaoSemelhanteSemReferencia(String titulo, Long idPrograma, Long idInstituicaoEnsino, Long idTipo, Long idSubtipo, Integer ano){
		boolean whereTitulo = ((titulo != null && !titulo.isEmpty())? true : false);
		boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
		boolean whereInstituicaoEnsino = (idInstituicaoEnsino != null && idInstituicaoEnsino > 0 ? true : false);
		boolean whereTipo = (idTipo != null && idTipo > 0 ? true : false);
		boolean whereSubtipo = (idSubtipo != null && idSubtipo > 0 ? true : false);
		boolean whereAno = (ano != null && ano > 0 ? true : false);
		
		String select = " SELECT distinct(producao.ID_PRODUCAO_INTELECTUAL), " +
						" producao.nm_producao, producao.dt_producao, " +
						" tipo_producao.ID_TP_PRODUCAO, tipo_producao.NM_TP_PRODUCAO, " +
						" sub_tipo_producao.ID_TP_SUBTP_PRODUCAO, sub_tipo_producao.NM_TP_SUBTP_PRODUCAO " ;

		
		String sql = 	" FROM ppg_online.producao producao " +
						" JOIN ppg_online.tp_producao tipo_producao ON tipo_producao.ID_TP_PRODUCAO = producao.id_tp_producao " +
						" JOIN ppg_online.TP_SUBTP_PRODUCAO sub_tipo_producao ON sub_tipo_producao.ID_TP_SUBTP_PRODUCAO = producao.id_tp_subtp_producao " +
						
						//Programa e Ies
						" JOIN ppg_gestao.PROGRAMA_PPG programa ON programa.id_programa = producao.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = producao.id_instituicao_ensino " + 
						" WHERE producao.dh_exclusao IS NULL " + 
						" AND tipo_producao.ID_TP_PRODUCAO <> " + TipoProducao.TRABALHO_CONCLUSAO;
		
		if(whereTitulo)
			sql += " AND UTL_MATCH.JARO_WINKLER(UPPER(producao.nm_producao), :titulo) > :semelhanca ";
		
		if(wherePrograma)
			sql += " AND programa.id_programa = :idPrograma ";
		
		if(whereInstituicaoEnsino)
			sql += " AND ies.id_instituicao_ensino = :idInstituicaoEnsino ";
		
		if(whereTipo)
			sql += " AND tipo_producao.ID_TP_PRODUCAO = :idTipo ";
		
		if(whereSubtipo)
			sql += " AND sub_tipo_producao.ID_TP_SUBTP_PRODUCAO = :idSubtipo ";
		
		if(whereAno)
			sql += " AND EXTRACT(YEAR FROM producao.dt_producao) = :ano ";
		
		sql += " ORDER BY producao.nm_producao ";
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		q.setParameter("semelhanca", ParametrosLattes.TAXA_SEMELHANCA_PRODUCAO);
		
		if(whereTitulo)
			q.setParameter("titulo", titulo.toUpperCase());
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(whereInstituicaoEnsino)
			q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
		
		if(whereTipo)
			q.setParameter("idTipo", idTipo);
		
		if(whereSubtipo)
			q.setParameter("idSubtipo", idSubtipo);
		
		if(whereAno)
			q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		List<Producao> producoes = new ArrayList<Producao>();
		for(Object[] obj : lista){
			int i = 0;
			
			Producao producao = new Producao();
			producao.setId(((BigDecimal)obj[i++]).longValue());
			producao.setNome((String) obj[i++]);
			producao.setDataProducao((Date) obj[i++]);
			
			TipoProducao tipo = new TipoProducao();
			tipo.setId(((BigDecimal)obj[i++]).longValue());
			tipo.setNome((String) obj[i++]);
			producao.setTipo(tipo);
			
			SubtipoProducao subTipo = new SubtipoProducao();
			subTipo.setId(((BigDecimal)obj[i++]).longValue());
			subTipo.setNome((String) obj[i++]);
			producao.setSubtipo(subTipo);
						
			boolean existe = false;
			for(Producao p : producoes){
				if(p.getId() == producao.getId()){
					existe = true;
					break;
				}
			}
			
			if(!existe)
				producoes.add(producao);
		}
		
		return producoes;
	}
	
}