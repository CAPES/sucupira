package br.gov.capes.sucupira.qualis.dao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;
import br.gov.capes.sucupira.qualis.dominio.IdentificadorVeiculo;
import br.gov.capes.sucupira.qualis.dominio.TipoIdentificadorVeiculoPublicacao;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;

/**
 * 
 * 
 * @author Thalisson Muriel
 *
 */
public class ColetaDao extends GenericDao{
	
	@SuppressWarnings("unchecked")
	public List<Long> findIdsVeiculosColetaByAreaAno(long idArea, Collection<Integer> anos){
		String selectIdentificadores = "SELECT /*+PARALLEL(optimizer_index_caching,20)*/ DISTINCT pd.id_valor_lista " +
				"FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma " +
				" JOIN ppg_gestao.calendario_evento calendario ON calendario.id_calendario_evento = addPrograma.id_calendario_evento " +
				" JOIN ppg_coleta.add_producao_intelectual p ON p.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA " +
				" JOIN ppg_coleta.add_producao_detalhe pd ON p.id_add_producao_intelectual = pd.id_add_producao_intelectual " +
				"WHERE pd.id_valor_lista IS NOT NULL " +
				" AND pd.id_lista = :idLista " +
				" AND pd.id_tipo_dado = :idTipoDado " +
				" AND addPrograma.ID_AREA_AVALIACAO = :idArea " +
				" AND addPrograma.TP_SITUACAO = :homologadaProReitoria " +
				" AND " + SQLUtil.gerarStringIn("EXTRACT(YEAR FROM p.dt_producao)", anos) +
				" AND " + SQLUtil.gerarStringIn("calendario.an_base", anos);
		
		Query q = getEntityManager().createNativeQuery(selectIdentificadores);
		q.setParameter("idLista", ListaValorItem.ID_VEICULO);
		q.setParameter("idTipoDado", TipoDadoItemFormulario.AUTOCOMPLETE);
		q.setParameter("idArea", idArea);
		q.setParameter("homologadaProReitoria", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		List<Object> lista = q.getResultList();
		
		List<Long> idsVeiculos = new ArrayList<Long>();
		
		for(Object id : lista)
			idsVeiculos.add(parseLong(id));
		
		return idsVeiculos;
	}
	
	public List<VeiculoPublicacao> findVeiculosColetaByAreaAno(int ano, long idArea, String issn, String titulo, long idTipo, PaginacaoListagem paginacao){
		boolean whereIssn = (issn != null && !issn.isEmpty() ? true : false);
		boolean whereTitulo = (titulo != null && !titulo.isEmpty() ? true : false);
		
		String selectIdentificadores = "(SELECT DISTINCT pd.id_valor_lista AS ID_VEICULO " +
				"FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma " +
				" JOIN ppg_gestao.calendario_evento calendario ON calendario.id_calendario_evento = addPrograma.id_calendario_evento " +
				" JOIN ppg_coleta.add_producao_intelectual p ON p.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA " +
				" JOIN ppg_coleta.add_producao_detalhe pd ON p.id_add_producao_intelectual = pd.id_add_producao_intelectual " +
				"WHERE pd.id_valor_lista IS NOT NULL " +
				" AND pd.id_lista = :idLista " +
				" AND pd.id_tipo_dado = :idTipoDado " +
				" AND addPrograma.ID_AREA_AVALIACAO = :idArea " +
				" AND addPrograma.TP_SITUACAO = :homologadaProReitoria " +
				" AND EXTRACT(YEAR FROM p.dt_producao) = :ano" +
				" AND calendario.an_base = :ano) veiculosColeta ";
		
		String select = "SELECT v.id_veiculo_publicacao, v.ds_titulo_padronizado, " +
				"i.id_identificador_veiculo, i.cd_identificador_veiculo ";
		
		String sql = "FROM " + selectIdentificadores +
				"JOIN ppg_qualis.veiculo_publicacao v " +
				"	ON veiculosColeta.ID_VEICULO = v.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.identificador_veiculo i " +
				"	ON i.id_identificador_veiculo = v.id_identificador_veiculo " +
				"WHERE v.id_tp_subtp_producao = :artigoEmPeriodico " +
				"AND i.id_tipo_identificador = :ISSN ";
		
		if(whereTitulo)
			sql += "AND TRIM(UPPER(v.ds_titulo_padronizado)) LIKE :titulo ";
		
		if(whereIssn)
			sql += "AND (TRIM(UPPER(REPLACE(i.cd_identificador_veiculo, '-'))) = :issn " +
					"OR TRIM(UPPER(i.cd_identificador_veiculo)) = :issn) ";
		
		sql += "ORDER BY v.ds_titulo_padronizado";

		Query q = getEntityManager().createNativeQuery(select+sql);
		q.setParameter("idLista", ListaValorItem.ID_VEICULO);
		q.setParameter("idTipoDado", TipoDadoItemFormulario.AUTOCOMPLETE);
		q.setParameter("idArea", idArea);
		q.setParameter("ano", ano);
		q.setParameter("homologadaProReitoria", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		q.setParameter("artigoEmPeriodico", SubtipoProducao.ARTIGO_EM_PERIODICO);
		q.setParameter("ISSN", TipoIdentificadorVeiculoPublicacao.ISSN);
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+titulo.trim().toUpperCase()+"%");
		
		if(whereIssn)
			q.setParameter("issn", issn.trim().toUpperCase());
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT v.id_veiculo_publicacao) " + sql);
			count.setParameter("idLista", ListaValorItem.ID_VEICULO);
			count.setParameter("idTipoDado", TipoDadoItemFormulario.AUTOCOMPLETE);
			count.setParameter("idArea", idArea);
			count.setParameter("ano", ano);
			count.setParameter("homologadaProReitoria", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
			count.setParameter("artigoEmPeriodico", SubtipoProducao.ARTIGO_EM_PERIODICO);
			count.setParameter("ISSN", TipoIdentificadorVeiculoPublicacao.ISSN);
			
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
			v.setTitulo((String)obj[j++]);
			v.getIdentificador().setId(parseLong(obj[j++]));
			v.getIdentificador().setCodigo((String)obj[j++]);
			
			veiculos.add(v);
		}
		
		return veiculos;
	}
	
	@SuppressWarnings("unchecked")
	public List<Long> findIdsProducoesArtisticasColetaByAreaAno(long idArea, Collection<Integer> anos){
		String selectProducoes = "SELECT /*+PARALLEL(optimizer_index_caching,20)*/ DISTINCT p.id_add_producao_intelectual " +
				"FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma " +
				" JOIN ppg_gestao.calendario_evento calendario ON calendario.id_calendario_evento = addPrograma.id_calendario_evento " +
				" JOIN ppg_coleta.add_producao_intelectual p ON p.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA " +
				"WHERE p.id_tipo_producao = :idTipoArtistica " +
				" AND addPrograma.ID_AREA_AVALIACAO = :idArea " +
				" AND addPrograma.TP_SITUACAO = :homologadaProReitoria " +
				" AND " + SQLUtil.gerarStringIn("EXTRACT(YEAR FROM p.dt_producao)", anos) +
				" AND " + SQLUtil.gerarStringIn("calendario.an_base", anos);
		
		Query q = getEntityManager().createNativeQuery(selectProducoes);
		q.setParameter("idTipoArtistica", TipoProducao.ARTISTICA);
		q.setParameter("idArea", idArea);
		q.setParameter("homologadaProReitoria", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		List<Object> lista = q.getResultList();
		
		List<Long> idsProducoes = new ArrayList<Long>();
		
		for(Object id : lista)
			idsProducoes.add(parseLong(id));
		
		return idsProducoes;
	}
	
	@SuppressWarnings("unchecked")
	public List<AddProducao> findInfoProducoesArtisticasColetaByAreaAno(long idArea, Collection<Integer> anos){
		String selectProducoes = "SELECT /*+PARALLEL(optimizer_index_caching,20)*/ DISTINCT p.id_add_producao_intelectual, p.nm_producao, p.dt_producao, p.id_subtipo_producao " +
				"FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma " +
				" JOIN ppg_gestao.calendario_evento calendario ON calendario.id_calendario_evento = addPrograma.id_calendario_evento " +
				" JOIN ppg_coleta.add_producao_intelectual p ON p.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA " +
				"WHERE p.id_tipo_producao = :idTipoArtistica " +
				" AND addPrograma.ID_AREA_AVALIACAO = :idArea " +
				" AND addPrograma.TP_SITUACAO = :homologadaProReitoria " +
				" AND " + SQLUtil.gerarStringIn("EXTRACT(YEAR FROM p.dt_producao)", anos) +
				" AND " + SQLUtil.gerarStringIn("calendario.an_base", anos);
		
		Query q = getEntityManager().createNativeQuery(selectProducoes);
		q.setParameter("idTipoArtistica", TipoProducao.ARTISTICA);
		q.setParameter("idArea", idArea);
		q.setParameter("homologadaProReitoria", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		List<AddProducao> producoes = new ArrayList<AddProducao>();
		
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			AddProducao p = new AddProducao();
			p.setId(parseLong(obj[i++]));
			p.setNome(parseString(obj[i++]));
			p.setDataProducao(parseDate(obj[i++]));
			p.setIdSubtipoProducao(parseLong(obj[i++]));
			
			producoes.add(p);
		}
		
		return producoes;
	}
	
}