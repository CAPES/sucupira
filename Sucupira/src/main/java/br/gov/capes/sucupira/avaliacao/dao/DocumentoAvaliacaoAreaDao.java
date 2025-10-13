package br.gov.capes.sucupira.avaliacao.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.NonUniqueResultException;
import javax.persistence.Query;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.DocumentoAvaliacaoArea;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;

/**
 * Responsável por conter as consultas referentes ao relatório da avaliação de área
 * 
 * @author taeko
 *
 */
public class DocumentoAvaliacaoAreaDao extends GenericDao {

	/**
	 * Recupera o Relatório de avaliação da área dado período e área.
	 * 
	 * @param periodo
	 * @param areaAvaliacao
	 * @return
	 * @throws DAOException
	 */
	public DocumentoAvaliacaoArea findByPeriodoAreaAvaliacao(long periodo, long areaAvaliacao, long tpEtapa) throws DAOException{
		String sql = " SELECT documento.ID_DOCUMENTO_AVALIACAO_AREA, " +
					 "		  documento.ID_DOCUMENTO " +
					 " FROM PPG_AVALIACAO.DOCUMENTO_AVALIACAO_AREA documento " +
					 " WHERE documento.ID_AREA_AVALIACAO = :area " +
					 "	AND documento.ID_PERIODO_AVALIACAO = :perido " +
					 "	AND documento.ID_TP_ETAPA = :tipoEtapa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("area", areaAvaliacao);
		q.setParameter("perido", periodo);
		q.setParameter("tipoEtapa", tpEtapa);
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			
			DocumentoAvaliacaoArea documento = new DocumentoAvaliacaoArea();
			documento.setId(parseLong(obj[0]));
			documento.setIdDocumento(parseLong(obj[1]));
			return documento;
		} catch (NoResultException nre) {
			return null;
		} catch (NonUniqueResultException nure) {
			throw new DAOException("Foram encontrados mais de um arquivo associados ao período de avaliação e a área.");
		}
	}
	
	/**
	 * Recupera todos os Relatórios de avaliação da área dado período e área.
	 * 
	 * @param idPeriodo
	 * @param areaAvaliacao
	 * @return
	 * @throws DAOException
	 */
	public List<DocumentoAvaliacaoArea> findHistoricoByIdDocumentoAvaliacaoArea(long idDocumentoAvaliacaoArea ) throws DAOException{
		String sql = " SELECT DISTINCT documentoarea.id_documento_avaliacao_area, historico.id_documento, documento.nm_arquivo, " +
					 "   	areaavaliacao.id_area_avaliacao, areaavaliacao.nm_area_avaliacao, " +
					 " 		historico.dh_cadastro, pessoa.nm_pessoa, " + 
					 " 		periodo.id_periodo_avaliacao, periodo.nm_periodo_avaliacao " +
					 " FROM ppg_avaliacao.documento_avaliacao_area documentoarea " +
					 "		JOIN ppg_avaliacao.historico_documento_area historico ON historico.id_documento_avaliacao_area = documentoarea.id_documento_avaliacao_area " + 
					 " 		JOIN corporativo.pessoa pessoa on pessoa.ds_identificador_registrado = historico.ds_usuario_ultima_alteracao " +
					 " 		JOIN doc.documento documento on documento.id_documento = historico.id_documento" +
					 " 		JOIN corporativo.area_avaliacao areaavaliacao on areaavaliacao.id_area_avaliacao = documentoarea.id_area_avaliacao "+
					 " 		JOIN ppg_avaliacao.periodo_avaliacao periodo on periodo.id_periodo_avaliacao = documentoarea.id_periodo_avaliacao " +
					 " WHERE documentoarea.id_documento_avaliacao_area = :idDocumentoAvaliacaoArea  ";
	
		
		sql += " ORDER BY historico.dh_cadastro desc ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idDocumentoAvaliacaoArea", idDocumentoAvaliacaoArea);
		
		List<DocumentoAvaliacaoArea> documentosAvaliacao = new ArrayList<DocumentoAvaliacaoArea>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			DocumentoAvaliacaoArea documento = new DocumentoAvaliacaoArea();
			documento.setId(parseLong(obj[i++]));
			documento.setIdDocumento(parseLong(obj[i++]));
			documento.setArquivo(new Arquivo(documento.getIdDocumento()));
			documento.getArquivo().setNome(parseString(obj[i++]));
			
			documento.setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
			documento.getAreaAvaliacao().setNome(parseString(obj[i++]));
			documento.setDhUltimaAlteracao(parseDate(obj[i++]));
			documento.setDsUsuarioUltimaAlteracao(parseString(obj[i++]));
			documento.setPeriodo(new PeriodoAvaliacao());
			documento.getPeriodo().setId(parseLong(obj[i++]));
			documento.getPeriodo().setNmPeriodoAvaliacao(parseString(obj[i++]));
			
			documento.setDocumentoVigente(false);
			
			documentosAvaliacao.add(documento);
		}
		
		return documentosAvaliacao;
	}
	
	public List<DocumentoAvaliacaoArea> findByPeriodoEtapaAreaAvaliacao(long idPeriodo, long idEtapaAvaliacao, long idTpEtapa, long idAreaAvaliacao) throws DAOException{
		String sql = " SELECT DISTINCT documentoarea.id_documento_avaliacao_area, documentoarea.id_documento, documento.nm_arquivo, " +
					 "   	areaavaliacao.id_area_avaliacao, areaavaliacao.nm_area_avaliacao, " +
					 " 		documentoarea.dh_ultima_alteracao, pessoa.nm_pessoa, " + 
					 " 		periodo.id_periodo_avaliacao, periodo.nm_periodo_avaliacao" +
					 " FROM ppg_avaliacao.documento_avaliacao_area documentoarea " +
					 " 		JOIN corporativo.pessoa pessoa on pessoa.ds_identificador_registrado = documentoarea.ds_usuario_ultima_alteracao " +
					 " 		JOIN corporativo.area_avaliacao areaavaliacao on areaavaliacao.id_area_avaliacao = documentoarea.id_area_avaliacao "+
					 " 		JOIN ppg_avaliacao.periodo_avaliacao periodo on periodo.id_periodo_avaliacao = documentoarea.id_periodo_avaliacao " +
					 " 		JOIN ppg_avaliacao.etapa_avaliacao etapa on etapa.id_periodo_avaliacao = documentoarea.id_periodo_avaliacao" +
					 " 		JOIN doc.documento documento on documento.id_documento = documentoarea.id_documento" +
					 " WHERE documentoarea.id_periodo_avaliacao = :idPeriodo  ";
		
		if(ValidatorUtil.isNotEmpty(idAreaAvaliacao))
			sql += " AND documentoArea.ID_AREA_AVALIACAO = :idArea";
		
		if(idEtapaAvaliacao > 0)
			sql += " AND etapa.ID_ETAPA_AVALIACAO = :idEtapaAvaliacao";
		
		if(idTpEtapa > 0)
			sql += " AND documentoArea.ID_TP_ETAPA = :idTipoEtapa";
		
		sql += " ORDER BY areaAvaliacao.NM_AREA_AVALIACAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPeriodo", idPeriodo);
		
		if(idEtapaAvaliacao > 0)
			q.setParameter("idEtapaAvaliacao", idEtapaAvaliacao);
		
		if(idTpEtapa > 0)
			q.setParameter("idTipoEtapa", idTpEtapa);
		
		if (ValidatorUtil.isNotEmpty(idAreaAvaliacao))
			q.setParameter("idArea", idAreaAvaliacao);
		
		List<DocumentoAvaliacaoArea> documentosAvaliacao = new ArrayList<DocumentoAvaliacaoArea>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			DocumentoAvaliacaoArea documento = new DocumentoAvaliacaoArea();
			documento.setId(parseLong(obj[i++]));
			documento.setIdDocumento(parseLong(obj[i++]));
			documento.setArquivo(new Arquivo(documento.getIdDocumento()));
			documento.getArquivo().setNome(parseString(obj[i++]));
			
			documento.setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
			documento.getAreaAvaliacao().setNome(parseString(obj[i++]));
			documento.setDhUltimaAlteracao(parseDate(obj[i++]));
			documento.setDsUsuarioUltimaAlteracao(parseString(obj[i++]));
			documento.setPeriodo(new PeriodoAvaliacao());
			documento.getPeriodo().setId(parseLong(obj[i++]));
			documento.getPeriodo().setNmPeriodoAvaliacao(parseString(obj[i++]));
			
			documento.setDocumentoVigente(true);
			
			documentosAvaliacao.add(documento);
		}
		
		return documentosAvaliacao;
	}
}
