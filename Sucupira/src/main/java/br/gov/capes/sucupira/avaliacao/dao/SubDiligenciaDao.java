package br.gov.capes.sucupira.avaliacao.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSubDiligencia;

/**
 * Dao que centraliza as consultas da Sub Diligência
 * 
 * @author Taeko Elias
 *
 */
public class SubDiligenciaDao extends GenericDao {

	/**
	 * Responsável em recuperar as {@link SubDiligencia} basedo no id da {@link Diligencia}, 
	 * no id do {@link TipoSituacaoSubDiligencia} e no {@link SituacaoSubDiligencia}
	 * 
	 * @param idDiligencia
	 * @param idTipoSubDiligencia
	 * @param tipoSituacaoSubDiligencia
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public List<SubDiligencia> findSubDiligenciaByDiligenciaTipoSubDiligencia(Long idDiligencia, Long idTipoSubDiligencia, List<Long> tipoSituacaoSubDiligencia) {
		String sql = "SELECT subDiligencia.ID_SUB_DILIGENCIA, " +
				" subDiligencia.DT_VISITA, " +
				" subDiligencia.DT_FIM, " +
				" subDiligencia.ID_DILIGENCIA, " +
				" tpSubDiligencia.ID_TP_SUB_DILIGENCIA, " +
				" tpSubDiligencia.NM_TP_SUB_DILIGENCIA, " +
				" sitSubDiligencia.ID_SITUACAO_SUB_DILIGENCIA, " +
				" sitSubDiligencia.DS_DILIGENCIA_SITUACAO, " +
				" pessoaSit.NM_PESSOA AS pessoaSolicitacao, " +
				" tpSitSubDiligencia.ID_TP_SITUACAO_SUB_DILIGENCIA, " +
				" tpSitSubDiligencia.NM_TP_SITUACAO_SUB_DILIGENCIA " +
				"FROM PPG_AVALIACAO.SUB_DILIGENCIA subDiligencia " +
				" INNER JOIN PPG_AVALIACAO.DILIGENCIA dil ON subDiligencia.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				" INNER JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA tpSubDiligencia ON tpSubDiligencia.ID_TP_SUB_DILIGENCIA = subDiligencia.ID_TP_SUB_DILIGENCIA " +
				" INNER JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDiligencia ON subDiligencia.ID_SITUACAO_SUB_DILIGENCIA = sitSubDiligencia.ID_SITUACAO_SUB_DILIGENCIA " +
				" INNER JOIN PPG_AVALIACAO.TP_SITUACAO_SUB_DILIGENCIA tpSitSubDiligencia ON tpSitSubDiligencia.ID_TP_SITUACAO_SUB_DILIGENCIA = sitSubDiligencia.ID_TP_SITUACAO_SUB_DILIGENCIA " +
				" INNER JOIN CORPORATIVO.PESSOA pessoaSit ON pessoaSit.ID_PESSOA = sitSubDiligencia.ID_PESSOA_FISICA " +
				"WHERE dil.ID_DILIGENCIA = :idDiligencia ";
		
		if (ValidatorUtil.isNotEmpty(idTipoSubDiligencia))		
			sql += " AND tpSubDiligencia.ID_TP_SUB_DILIGENCIA = :idTipoSub";
		if (ValidatorUtil.isNotEmpty(tipoSituacaoSubDiligencia))
			sql += " AND "+SQLUtil.gerarStringIn("sitSubDiligencia.ID_TP_SITUACAO_SUB_DILIGENCIA", tipoSituacaoSubDiligencia);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idDiligencia", idDiligencia);
		
		if (ValidatorUtil.isNotEmpty(idTipoSubDiligencia))
			q.setParameter("idTipoSub", idTipoSubDiligencia);
		
		List<Object[]> objetos = q.getResultList();
		
		List<SubDiligencia> listaSub = new ArrayList<SubDiligencia>();
		
		for (Object[] obj : objetos){
			int i = 0;
			
			SubDiligencia subDil = new SubDiligencia();
			subDil.setDiligencia(new Diligencia());
			subDil.setSituacaoSubDiligencia(new SituacaoSubDiligencia());
			subDil.setTipoSubDiligencia(new TipoSubDiligencia());
			
			subDil.setId(((BigDecimal) obj[i++]).longValue());
			subDil.setDataVisita((Date) obj[i++]);
			subDil.setDataFim((Date) obj[i++]);
			subDil.getDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			subDil.getTipoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			subDil.getTipoSubDiligencia().setNome((String) obj[i++]);
			subDil.getSituacaoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			subDil.getSituacaoSubDiligencia().setDescricao(parseString(obj[i++]));
			subDil.getSituacaoSubDiligencia().setPessoa(new PessoaFisica());
			subDil.getSituacaoSubDiligencia().getPessoa().setNmPessoa((String) obj[i++]);
			subDil.getSituacaoSubDiligencia().setTipo(new TipoSituacaoSubDiligencia());
			subDil.getSituacaoSubDiligencia().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			subDil.getSituacaoSubDiligencia().getTipo().setNome((String) obj[i++]);
			
			listaSub.add(subDil);
		}
		
		return listaSub;
	}
	
	/**
	 * Realiza a busca das Justificativas baseado no id da {@link SubDiligencia}
	 * 
	 * @param idSubDiligencia
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public String findJustificativaConsultorBySubDiligencia(Long idSubDiligencia, Long tipoSituacao) {
			boolean whereTipo = ValidatorUtil.isNotEmpty(tipoSituacao) ? Boolean.TRUE : Boolean.FALSE;
			
			String sql_base = "SELECT sitSub.DS_DILIGENCIA_SITUACAO " +
					" FROM PPG_AVALIACAO.SUB_DILIGENCIA sub " +
					" 	INNER JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSub ON sub.ID_SUB_DILIGENCIA = sitSub.ID_SUB_DILIGENCIA " +
					" WHERE sub.ID_SUB_DILIGENCIA = :idSub";
			
		try {
			String sql = sql_base;
			if (whereTipo) {
				sql += " AND sitSub.ID_TP_SITUACAO_SUB_DILIGENCIA = :tipoSituacao "+
					   " ORDER BY sitSub.ID_SITUACAO_SUB_DILIGENCIA DESC";
			} else 
				sql += " ORDER BY sitSub.ID_SITUACAO_SUB_DILIGENCIA ASC ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("idSub", idSubDiligencia);
			
			if (whereTipo)
				q.setParameter("tipoSituacao", tipoSituacao);
				
			q.setMaxResults(1);
			
			return parseString(q.getSingleResult());
		} catch (NoResultException e) {
			String sql = sql_base += " ORDER BY sitSub.ID_SITUACAO_SUB_DILIGENCIA ASC ";
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("idSub", idSubDiligencia);
			
			q.setMaxResults(1);
			
			return parseString(q.getSingleResult());
		}
	}
	
	/**
	 * Método responsável por recuperar o histórico referente a {@link Diligencia}
	 * 
	 * @param idDiligencia
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public Map<Long,List<SituacaoSubDiligencia>> findHistoricoPublicoByDiligencia(Long idDiligencia) {
		String sql = "SELECT subDil.ID_SUB_DILIGENCIA, " +
				"			 subDil.ID_TP_SUB_DILIGENCIA, " +
				"			 sitSubDil.DH_CADASTRO, " +
				"			 tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA, " +
				"			 tpSitSubDil.NM_TP_SITUACAO_SUB_DILIGENCIA, " +
				"			 sitSubDil.DS_DILIGENCIA_SITUACAO " +
				"	  FROM PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDil " +
				"		JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDil ON subDil.ID_SUB_DILIGENCIA = sitSubDil.ID_SUB_DILIGENCIA " +
				"		JOIN PPG_AVALIACAO.TP_SITUACAO_SUB_DILIGENCIA tpSitSubDil ON tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA = sitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA " +
				"	  WHERE subDil.ID_DILIGENCIA = :diligencia " +
				"		AND tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA IN (:enviada,:pendenteProReitor,:retornadaProReitor,:desacordo,:aguardadoData, " +
				"															:prazoRespostaExpirado,:pendenteCoordArea,:aguardandoRelatorio, :retornoCoordArea) " +
				"	  ORDER BY sitSubDil.DH_CADASTRO DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("diligencia", idDiligencia);
		q.setParameter("enviada", TipoSituacaoSubDiligencia.ENVIADA);
		q.setParameter("retornadaProReitor", TipoSituacaoSubDiligencia.RETORNADO_PRO_REITOR);
		q.setParameter("pendenteProReitor", TipoSituacaoSubDiligencia.PENDENTE_HOMOLOGACAO_PROREITOR);
		q.setParameter("desacordo", TipoSituacaoSubDiligencia.DESACORDO_DATA_VISITA);
		q.setParameter("aguardadoData", TipoSituacaoSubDiligencia.AGUARDANDO_DEFINICAO_DATA_VISITA);
		q.setParameter("prazoRespostaExpirado", TipoSituacaoSubDiligencia.PRAZO_DE_RESPOSTA_EXPIRADO);
		q.setParameter("pendenteCoordArea", TipoSituacaoSubDiligencia.PENDENTE_HOMOLOGACAO_COORD_AREA);
		q.setParameter("aguardandoRelatorio", TipoSituacaoSubDiligencia.AGUARDANDO_RELATORIO_CONSULTOR);
		q.setParameter("retornoCoordArea", TipoSituacaoSubDiligencia.RETORNADA_COORD_AREA);
		
		List<Object[]> lista = q.getResultList();
		
		Map<Long,List<SituacaoSubDiligencia>> resultado = new HashMap<Long,List<SituacaoSubDiligencia>>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			SituacaoSubDiligencia situacao = new SituacaoSubDiligencia();
			situacao.inicializarDados();
			situacao.getSubDiligencia().inicializarDados();
			
			situacao.getSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			situacao.getSubDiligencia().getTipoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			situacao.setDataCadastro((Date) obj[i++]);
			situacao.getTipo().setId(((BigDecimal) obj[i++]).longValue());
			situacao.getTipo().setNome((String) obj[i++]);
			situacao.setDescricao(parseString(obj[i++]));
			
			if (!(situacao.getSubDiligencia().getTipoSubDiligencia().isSubDiligenciaVisita() && situacao.getTipo().isPendenteHomologacaoCoordenador())){
			
				if (!resultado.containsKey(situacao.getSubDiligencia().getId()))
					resultado.put(situacao.getSubDiligencia().getId(), new ArrayList<SituacaoSubDiligencia>());
				
				if(!resultado.get(situacao.getSubDiligencia().getId()).contains(situacao))
					resultado.get(situacao.getSubDiligencia().getId()).add(situacao);
			
			}
		}
		
		return resultado;
	}
	
	/**
	 * Método responsável por recuperar a situação de {@link SubDiligencia}
	 * 
	 * @param idSubDil
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public SituacaoSubDiligencia findSituacaoAnteriorSubDiligencia(Long idSubDil) throws IOException, SQLException{
		
		String sql = "SELECT sitSub.ID_SITUACAO_SUB_DILIGENCIA, sitSub.ID_TP_SITUACAO_SUB_DILIGENCIA, sitSub.DH_CADASTRO,sitSub.DS_DILIGENCIA_SITUACAO " +
				"	  FROM PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSub" +
				"		  JOIN PPG_AVALIACAO.SUB_DILIGENCIA sub ON sub.ID_SUB_DILIGENCIA = sitSub.ID_SUB_DILIGENCIA " +
				"	  WHERE sub.ID_SUB_DILIGENCIA = :idSubDiligencia" +
				"		 AND sitSub.ID_SITUACAO_SUB_DILIGENCIA <> sub.ID_SITUACAO_SUB_DILIGENCIA " +
				"	  ORDER BY DH_CADASTRO DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idSubDiligencia", idSubDil);
		q.setMaxResults(1);
		try {
		Object[] result = (Object[]) q.getSingleResult();
		
		int i = 0;
		
		SituacaoSubDiligencia situacao = new SituacaoSubDiligencia();
		situacao.inicializarDados();
		
		situacao.setId(((BigDecimal) result[i++]).longValue());
		situacao.getTipo().setId(((BigDecimal) result[i++]).longValue());
		situacao.setDataCadastro((Date) result[i++]);
		situacao.setDescricao(parseString(result[i++]));
		
		return situacao;
		
		} catch (NoResultException nre){
			return null;			
		}
		
	}
	
	public DiligenciaDocumento findRelatorioVisitaSubDiligencia(Long idSubDiligencia){
		
		try {
			String sql = "SELECT dilDoc.ID_DILIGENCIA_DOCUMENTO, " +
					"			 dilDoc.ID_DOCUMENTO " +
					"	  FROM PPG_AVALIACAO.DILIGENCIA_DOCUMENTO dilDoc" +
					"	  WHERE dilDoc.ID_SUB_DILIGENCIA = :subDil " +
					"		AND dilDoc.IN_RELATORIO_VISITA = :relatorio";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("subDil", idSubDiligencia);
			q.setParameter("relatorio", Boolean.TRUE);
			
			q.setMaxResults(1);
			
			Object[] obj = (Object[]) q.getSingleResult();
			
			DiligenciaDocumento dilDoc = new DiligenciaDocumento();
			dilDoc.setId(parseLong(obj[0]));
			dilDoc.setIdDocumento(parseLong(obj[1]));
			dilDoc.setSubDiligencia(new SubDiligencia());
			dilDoc.getSubDiligencia().setId(idSubDiligencia);
			
			return dilDoc;
		} catch (NoResultException e) {
			return null;
		}
	}
}