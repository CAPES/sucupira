package br.gov.capes.sucupira.qualis.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dominio.DocumentoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.HistoricoAlteracaoDocumentoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class DocumentoClassificacaoDao extends GenericDao{
	
	/**
	 * 
	 * @param idTipoQualis
	 * @param idEvento
	 * @param idArea
	 * @param idTipoDocumento
	 * @param paginacao
	 * @return
	 */
	public List<DocumentoClassificacao> findGeral(long idTipoQualis, long idEvento, long idArea, long idTipoDocumento, PaginacaoListagem paginacao){
		boolean whereArea = (idArea > 0);
		
		String sql = "SELECT dc.id_documento_classificacao, dc.id_documento, dc.id_fase_evento_area, " +
				"a.id_area_avaliacao, a.nm_area_avaliacao, e.id_evento_classificacao, e.nm_evento_classificacao, " +
				"tp.id_tp_producao, tp.nm_tp_producao " +
				"FROM ppg_qualis.documento_classificacao dc " +
				"JOIN ppg_qualis.fase_evento_area f " +
				"	ON dc.id_fase_evento_area = f.id_fase_evento_area " +
				"JOIN ppg_qualis.situacao_fase_evento_area s " +
				"	ON f.id_situacao_fase_evento_area = s.id_situacao_fase_evento_area " +
				"JOIN ppg_qualis.evento_classificacao e " +
				"	ON f.id_evento_classificacao = e.id_evento_classificacao " +
				"JOIN ppg_online.tp_producao tp " +
				"	ON e.id_tp_producao = tp.id_tp_producao " +
				"JOIN corporativo.area_avaliacao a " +
				"	ON f.id_area_avaliacao = a.id_area_avaliacao " +
				"JOIN doc.documento d " +
				"	ON dc.id_documento = d.id_documento " +
				"WHERE s.id_tp_sit_fase_evento_area = :publicado " +
				"AND d.id_tipo_documento = :idTipoDocumento " +
				"AND e.id_tp_producao = :idTipoQualis " +
				"AND f.id_evento_classificacao = :idEvento ";
		
		if(whereArea)
			sql += "AND f.id_area_avaliacao = :idArea ";
		
		sql += "ORDER BY a.nm_area_avaliacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("publicado", TipoSituacaoFaseEventoArea.PUBLICADO);
		q.setParameter("idTipoQualis", idTipoQualis);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idTipoDocumento", idTipoDocumento);
		
		if(whereArea)
			q.setParameter("idArea", idArea);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<DocumentoClassificacao> documentos = new ArrayList<DocumentoClassificacao>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			DocumentoClassificacao d = new DocumentoClassificacao();
			d.inicializaDados();
			
			d.setId(parseLong(obj[i++]));
			d.setIdDocumento(parseLong(obj[i++]));
			d.getFaseEventoArea().setId(parseLong(obj[i++]));
			d.getFaseEventoArea().getArea().setId(parseLong(obj[i++]));
			d.getFaseEventoArea().getArea().setNome(parseString(obj[i++]));
			d.getFaseEventoArea().getEvento().setId(parseLong(obj[i++]));
			d.getFaseEventoArea().getEvento().setNome(parseString(obj[i++]));
			d.getFaseEventoArea().getEvento().setTipoProducao(new TipoProducao(parseLong(obj[i++])));
			d.getFaseEventoArea().getEvento().getTipoProducao().setNome(parseString(obj[i++]));
			
			documentos.add(d);
		}
		
		return documentos;
	}
	
	/**
	 * 
	 * @param idFaseEventoArea
	 * @param idDocumento
	 * @return
	 */
	public long findIdDocumento(long idFaseEventoArea, long idDocumento){
		try {
			String hql = "SELECT arquivo.id " +
					"FROM DocumentoClassificacao arquivo " +
					"WHERE arquivo.faseEventoArea.id = :idFaseEventoArea " +
					"AND arquivo.idDocumento = :idDocumento";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idFaseEventoArea", idFaseEventoArea);
			q.setParameter("idDocumento", idDocumento);
			
			return parseLong(q.getSingleResult());
		} catch (NoResultException e) {
			return 0;
		}
	}
	
	/**
	 * 
	 * @param idEvento
	 * @param idsArea
	 * @return
	 */
	public Map<Long, Long> findCriteriosAvaliacaoByEventoAreas(long idEvento, List<Long> idsArea){
		String sql = "SELECT f.id_area_avaliacao, dc.id_documento " +
				"FROM ppg_qualis.documento_classificacao dc " +
				"JOIN ppg_qualis.fase_evento_area f " +
				"	ON f.id_fase_evento_area = dc.id_fase_evento_area " +
				"JOIN doc.documento d " +
				"	ON dc.id_documento = d.id_documento " +
				"WHERE d.id_tipo_documento = :idTipoDocumento " +
				"AND f.id_evento_classificacao = :idEvento " +
				"AND " + SQLUtil.gerarStringIn("f.id_area_avaliacao", idsArea);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idTipoDocumento", TipoDocumento.CRITERIOS_AVALIACAO_QUALIS);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, Long> mapaAreasDocumentos = new HashMap<Long, Long>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[]) lista.get(i);
			mapaAreasDocumentos.put(parseLong(obj[0]), parseLong(obj[1]));
		}
		
		return mapaAreasDocumentos;
	}
	
	/**
	 * Responsável por recuperar o histórico de alterações dos critérios de avaliação.
	 * 
	 * @param idFaseEventoArea
	 * @return
	 */
	public List<HistoricoAlteracaoDocumentoClassificacao> findHistoricoCriteriosAvaliacao(long idFaseEventoArea){
		String sql = "SELECT h.id_historico_alteracao_doc, h.id_fase_evento_area, h.id_documento, " +
				"d.nm_arquivo, h.tx_motivo_alteracao, h.dh_ultima_alteracao, p.nm_pessoa " +
				"FROM ppg_qualis.historico_alteracao_documento h " +
				"JOIN doc.documento d " +
				"	ON h.id_documento = d.id_documento " +
				"LEFT JOIN corporativo.identificador_registrado i " +
				"	ON i.ds_identificador_registrado = h.ds_usuario_ultima_alteracao " +
				"LEFT JOIN corporativo.pessoa p " +
				"	ON p.id_pessoa = i.id_pessoa " +
				"WHERE i.id_tipo_identificador = :cpf " +
				"AND d.id_tipo_documento = :idTipoDocumento " +
				"AND h.id_fase_evento_area = :idFaseEventoArea " +
				"ORDER BY h.dh_ultima_alteracao DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idFaseEventoArea", idFaseEventoArea);
		q.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
		q.setParameter("idTipoDocumento", TipoDocumento.CRITERIOS_AVALIACAO_QUALIS);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<HistoricoAlteracaoDocumentoClassificacao> historico = new ArrayList<HistoricoAlteracaoDocumentoClassificacao>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			HistoricoAlteracaoDocumentoClassificacao h = new HistoricoAlteracaoDocumentoClassificacao();
			h.setFaseEventoArea(new FaseEventoArea());
			
			h.setId(parseLong(obj[i++]));
			h.getFaseEventoArea().setId(parseLong(obj[i++]));
			h.setIdDocumento(parseLong(obj[i++]));
			h.setTituloDocumento(parseString(obj[i++]));
			h.setMotivo(parseString(obj[i++]));
			h.setDhUltimaAlteracao(parseDate(obj[i++]));
			h.setDsUsuarioUltimaAlteracao(parseString(obj[i++]));
			
			historico.add(h);
		}
		
		return historico;
	}


}