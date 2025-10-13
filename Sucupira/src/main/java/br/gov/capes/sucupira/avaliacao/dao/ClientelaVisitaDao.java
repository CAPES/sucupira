package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_avaliacao.adapter.dao.IClientelaVisitaDao;
import br.gov.capes.corporativo.dominio.CoordenacaoArea;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.avaliacao.dominio.ClientelaVisita;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSubDiligencia;

/**
 * Dao que centraliza as consultas referentes a Clientela
 * 
 * @author Taeko Elias
 *
 */
public class ClientelaVisitaDao extends GenericDao implements IClientelaVisitaDao{

	/**
	 * Método responsável por recuperar todas as {@link ClientelaVisita}
	 * 
	 * @param idArea
	 * @param idIes
	 * @param idSubDil
	 * @param tipoSituacao
	 * @param num
	 * @param ano
	 * @return
	 */
	public List<ClientelaVisita> findGeral(Long idArea, Long idIes, Long idSubDil, List<Long> tipoSituacao, long num, long ano, List<Long> eventos){
		
		boolean whereArea = ValidatorUtil.isNotEmpty(idArea);
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes);
		boolean whereSubDil = ValidatorUtil.isNotEmpty(idSubDil);
		boolean whereTipo = ValidatorUtil.isNotEmpty(tipoSituacao);
		boolean whereNumAno = (num == 0 || ano == 0) ? Boolean.FALSE : Boolean.TRUE;
		boolean whereEventos = ValidatorUtil.isNotEmpty(eventos);
		
		String sql = "SELECT clientela.ID_CLIENTELA_VISITA, clientela.ID_EVENTO_SAE," +
				" 			 area.ID_AREA_AVALIACAO, area.NM_AREA_AVALIACAO, " +
				" 			 ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA, " +
				" 			 subDil.ID_SUB_DILIGENCIA, tpSubDil.ID_TP_SUB_DILIGENCIA, tpSubDil.NM_TP_SUB_DILIGENCIA, " +
				" 			 sitSubDil.ID_SITUACAO_SUB_DILIGENCIA, tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA, tpSitSubDil.NM_TP_SITUACAO_SUB_DILIGENCIA, " +
				" 			 dil.ID_DILIGENCIA, dil.NR_DILIGENCIA, dil.AN_DILIGENCIA, dil.ST_DILIGENCIA, dil.DH_CADASTRO " +
				"	  FROM PPG_AVALIACAO.CLIENTELA_VISITA clientela " +
				"		INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON clientela.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO " +
				"		INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = clientela.ID_INSTITUICAO_ENSINO  " +
				"		INNER JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"		INNER JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDil ON subDil.ID_SUB_DILIGENCIA = clientela.ID_SUB_DILIGENCIA " +
				"		INNER JOIN PPG_AVALIACAO.DILIGENCIA dil ON subDil.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				"		INNER JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA tpSubDil ON tpSubDil.ID_TP_SUB_DILIGENCIA = subDil.ID_TP_SUB_DILIGENCIA " +
				"		INNER JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDil ON subDil.ID_SITUACAO_SUB_DILIGENCIA = sitSubDil.ID_SITUACAO_SUB_DILIGENCIA " +
				"		INNER JOIN PPG_AVALIACAO.TP_SITUACAO_SUB_DILIGENCIA tpSitSubDil ON tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA = sitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA " +
				"	  WHERE 1 = 1 ";
		
		if (whereArea)
			sql += "		AND area.ID_AREA_AVALIACAO = :area ";
		
		if (whereIes)
			sql += "		AND ies.ID_INSTITUICAO_ENSINO = :ies ";
		
		if (whereSubDil)
			sql += "		AND subDil.ID_SUB_DILIGENCIA = :subDil ";
		
		if (whereTipo)
			sql += "		AND "+SQLUtil.gerarStringIn("tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA", tipoSituacao);
		
		if (whereNumAno)
			sql += "		AND dil.NR_DILIGENCIA = :num AND dil.AN_DILIGENCIA = :ano ";
		
		if (whereEventos)
			sql += "		AND "+SQLUtil.gerarStringIn("clientela.ID_EVENTO_SAE", eventos);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (whereArea)
			q.setParameter("area", idArea);
		
		if (whereIes)
			q.setParameter("ies", idIes);
		
		if (whereSubDil)
			q.setParameter("subDil", idSubDil);
		
		if (whereNumAno){
			q.setParameter("num", num);
			q.setParameter("ano", ano);
		}
		
		List<Object[]> result = q.getResultList();
		
		List<ClientelaVisita> resultado = new ArrayList<ClientelaVisita>();
		
		
		for (Object[] obj : result){
			
			int i = 0;

			ClientelaVisita clientela = new ClientelaVisita();
			clientela.inicializarDados();
			
			clientela.setId(((BigDecimal) obj[i++]).longValue());
			clientela.setIdEventoSAE(((BigDecimal) obj[i++]).longValue());
			clientela.getAreaAvaliacao().setId(((BigDecimal) obj[i++]).longValue());
			clientela.getAreaAvaliacao().setNome((String) obj[i++]);
			clientela.getInstituicao().setId(((BigDecimal) obj[i++]).longValue());
			clientela.getInstituicao().setSgInstituicaoEnsino((String) obj[i++]);
			clientela.getInstituicao().setNmPessoa((String) obj[i++]);
			clientela.getSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().getTipoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().getTipoSubDiligencia().setNome((String) obj[i++]);
			clientela.getSubDiligencia().getSituacaoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().getSituacaoSubDiligencia().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().getSituacaoSubDiligencia().getTipo().setNome((String) obj[i++]);
			clientela.getSubDiligencia().getDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().getDiligencia().setNumeroDiligencia(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().getDiligencia().setAnoDiligencia(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().getDiligencia().setStatusDiligencia(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().getDiligencia().setDataCadastro((Date) obj[i++]);
			
			if (!resultado.contains(clientela))
				resultado.add(clientela);
			
		}
		
		return resultado;
	}
	
	/**
	 * Responsável por recuperar a {@link ClientelaVisita} de acordo com a {@link Diligencia}
	 * 
	 * @param idDiligencia
	 * @return
	 */
	public ClientelaVisita findClientelaVisitaByDiligencia (Long idDiligencia){
		
		String sql = "SELECT clientela.ID_CLIENTELA_VISITA, clientela.ID_EVENTO_SAE," +
				"			 area.ID_AREA_AVALIACAO, area.NM_AREA_AVALIACAO, " +
				"			 ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA, " +
				"			 subDil.ID_SUB_DILIGENCIA, subDil.DT_VISITA, tpSubDil.ID_TP_SUB_DILIGENCIA, tpSubDil.NM_TP_SUB_DILIGENCIA, " +
				"			 sitSubDil.ID_SITUACAO_SUB_DILIGENCIA, tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA, tpSitSubDil.NM_TP_SITUACAO_SUB_DILIGENCIA, " +
				"			 dil.ID_DILIGENCIA, dil.NR_DILIGENCIA, dil.AN_DILIGENCIA, dil.ST_DILIGENCIA, dil.DH_CADASTRO " +
				" FROM PPG_AVALIACAO.CLIENTELA_VISITA clientela " +
				"	INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON clientela.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO " +
				"	INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = clientela.ID_INSTITUICAO_ENSINO " +
				"	INNER JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"	INNER JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDil ON subDil.ID_SUB_DILIGENCIA = clientela.ID_SUB_DILIGENCIA " +
				"	INNER JOIN PPG_AVALIACAO.DILIGENCIA dil ON subDil.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				"	INNER JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA tpSubDil ON tpSubDil.ID_TP_SUB_DILIGENCIA = subDil.ID_TP_SUB_DILIGENCIA " +
				"	INNER JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDil ON subDil.ID_SITUACAO_SUB_DILIGENCIA = sitSubDil.ID_SITUACAO_SUB_DILIGENCIA " +
				"	INNER JOIN PPG_AVALIACAO.TP_SITUACAO_SUB_DILIGENCIA tpSitSubDil ON tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA = sitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA " +
				"WHERE tpSubDil.ID_TP_SUB_DILIGENCIA = :tipoVisita " +
				"	AND dil.ID_DILIGENCIA = :diligencia";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("tipoVisita", TipoSubDiligencia.VISITA);
		q.setParameter("diligencia", idDiligencia);
		
		q.setMaxResults(1);
		
		List<Object[]> result = q.getResultList();
		
		if (result != null && !result.isEmpty()){
			Object[] obj = result.get(0);
			
			int i = 0;

			ClientelaVisita clientela = new ClientelaVisita();
			clientela.inicializarDados();
			
			clientela.setId(((BigDecimal) obj[i++]).longValue());
			clientela.setIdEventoSAE(((BigDecimal) obj[i++]).longValue());
			clientela.getAreaAvaliacao().setId(((BigDecimal) obj[i++]).longValue());
			clientela.getAreaAvaliacao().setNome((String) obj[i++]);
			clientela.getInstituicao().setId(((BigDecimal) obj[i++]).longValue());
			clientela.getInstituicao().setSgInstituicaoEnsino((String) obj[i++]);
			clientela.getInstituicao().setNmPessoa((String) obj[i++]);
			clientela.getSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().setDataVisita((Date) obj[i++]);
			clientela.getSubDiligencia().getTipoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().getTipoSubDiligencia().setNome((String) obj[i++]);
			clientela.getSubDiligencia().getSituacaoSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().getSituacaoSubDiligencia().getTipo().setId(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().getSituacaoSubDiligencia().getTipo().setNome((String) obj[i++]);
			clientela.getSubDiligencia().getDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().getDiligencia().setNumeroDiligencia(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().getDiligencia().setAnoDiligencia(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().getDiligencia().setStatusDiligencia(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().getDiligencia().setDataCadastro((Date) obj[i++]);
			
			return clientela;
		}
		
		return null;
	}
	
	/**
	 * Retorna o número de {@link ClientelaVisita} pendentes
	 * 
	 * @return
	 */
	public long qntClientelaVisitaPendenteRetorno(){
		String sql = "SELECT COUNT(clientela.ID_CLIENTELA_VISITA) " +
					"FROM PPG_AVALIACAO.CLIENTELA_VISITA clientela " +
					"	JOIN PPG_AVALIACAO.SUB_DILIGENCIA sub ON sub.ID_SUB_DILIGENCIA = clientela.ID_SUB_DILIGENCIA " +
					"	JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSub ON sub.ID_SITUACAO_SUB_DILIGENCIA = sitSub.ID_SITUACAO_SUB_DILIGENCIA " +
					"WHERE sitSub.ID_TP_SITUACAO_SUB_DILIGENCIA = :desacordo ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("desacordo", TipoSituacaoSubDiligencia.DESACORDO_DATA_VISITA);
		
		return ((BigDecimal) q.getSingleResult()).longValue();
	}
	
	/**
	 * Responsável em recuperar as {@link ClientelaVisita} de acodo com a {@link FichaAvaliacao}
	 * 
	 * @param ficha
	 * @return
	 */
	public List<ClientelaVisita> findClientelaVisitaByFicha(Long ficha){
		String sql = "SELECT clientela.ID_CLIENTELA_VISITA, clientela.ID_EVENTO_SAE, subDil.ID_SUB_DILIGENCIA, dil.ID_DILIGENCIA " +
				"	  FROM PPG_AVALIACAO.CLIENTELA_VISITA clientela " +
				"		JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDil ON subDil.ID_SUB_DILIGENCIA = clientela.ID_SUB_DILIGENCIA " +
				"		JOIN PPG_AVALIACAO.DILIGENCIA dil ON subDil.ID_DILIGENCIA = dil.ID_DILIGENCIA  " +
				"	  WHERE dil.ID_FICHA_AVALIACAO_PREENCHIDA = :preenchimento";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("preenchimento", ficha);
		
		List<ClientelaVisita> resultado = new ArrayList<ClientelaVisita>();
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			ClientelaVisita clientela = new ClientelaVisita();
			clientela.inicializarDados();
			
			clientela.setId(((BigDecimal) obj[i++]).longValue());
			clientela.setIdEventoSAE(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			clientela.getSubDiligencia().getDiligencia().setId(((BigDecimal) obj[i++]).longValue());
			
			resultado.add(clientela);
			
		}
		
		return resultado;
	}
	
	public boolean isConsultorVisita(Long idArea, Long idIes, Long idSubDil, List<Long> tipoSituacao, long num, long ano, List<Long> eventos){
		boolean whereArea = ValidatorUtil.isNotEmpty(idArea);
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes);
		boolean whereSubDil = ValidatorUtil.isNotEmpty(idSubDil);
		boolean whereTipo = ValidatorUtil.isNotEmpty(tipoSituacao);
		boolean whereNumAno = (num == 0 || ano == 0) ? Boolean.FALSE : Boolean.TRUE;
		boolean whereEventos = ValidatorUtil.isNotEmpty(eventos);
		
		String sql = "SELECT clientela.ID_CLIENTELA_VISITA, clientela.ID_EVENTO_SAE," +
				" 			 area.ID_AREA_AVALIACAO, area.NM_AREA_AVALIACAO, " +
				" 			 ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA, " +
				" 			 subDil.ID_SUB_DILIGENCIA, tpSubDil.ID_TP_SUB_DILIGENCIA, tpSubDil.NM_TP_SUB_DILIGENCIA, " +
				" 			 sitSubDil.ID_SITUACAO_SUB_DILIGENCIA, tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA, tpSitSubDil.NM_TP_SITUACAO_SUB_DILIGENCIA, " +
				" 			 dil.ID_DILIGENCIA, dil.NR_DILIGENCIA, dil.AN_DILIGENCIA, dil.ST_DILIGENCIA, dil.DH_CADASTRO " +
				"	  FROM PPG_AVALIACAO.CLIENTELA_VISITA clientela " +
				"		INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON clientela.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO " +
				"		INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = clientela.ID_INSTITUICAO_ENSINO  " +
				"		INNER JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"		INNER JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDil ON subDil.ID_SUB_DILIGENCIA = clientela.ID_SUB_DILIGENCIA " +
				"		INNER JOIN PPG_AVALIACAO.DILIGENCIA dil ON subDil.ID_DILIGENCIA = dil.ID_DILIGENCIA " +
				"		INNER JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA tpSubDil ON tpSubDil.ID_TP_SUB_DILIGENCIA = subDil.ID_TP_SUB_DILIGENCIA " +
				"		INNER JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDil ON subDil.ID_SITUACAO_SUB_DILIGENCIA = sitSubDil.ID_SITUACAO_SUB_DILIGENCIA " +
				"		INNER JOIN PPG_AVALIACAO.TP_SITUACAO_SUB_DILIGENCIA tpSitSubDil ON tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA = sitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA " +
				"	  WHERE 1 = 1 ";
		
		if (whereArea)
			sql += "		AND area.ID_AREA_AVALIACAO = :area ";
		
		if (whereIes)
			sql += "		AND ies.ID_INSTITUICAO_ENSINO = :ies ";
		
		if (whereSubDil)
			sql += "		AND subDil.ID_SUB_DILIGENCIA = :subDil ";
		
		if (whereTipo)
			sql += "		AND "+SQLUtil.gerarStringIn("tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA", tipoSituacao);
		
		if (whereNumAno)
			sql += "		AND dil.NR_DILIGENCIA = :num AND dil.AN_DILIGENCIA = :ano ";
		
		if (whereEventos)
			sql += "		AND "+SQLUtil.gerarStringIn("clientela.ID_EVENTO_SAE", eventos);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (whereArea)
			q.setParameter("area", idArea);
		
		if (whereIes)
			q.setParameter("ies", idIes);
		
		if (whereSubDil)
			q.setParameter("subDil", idSubDil);
		
		if (whereNumAno){
			q.setParameter("num", num);
			q.setParameter("ano", ano);
		}
		
		return q.getResultList().size() > 0;
	}
	
	public Map<Long, Map<Character,CoordenacaoArea>> findCoordenadorAreaByClientelaVisita(List<Long> idClientelaVisita){
		
		String sql = " SELECT clientelaVisita.ID_CLIENTELA_VISITA, " +
					 "	      COALESCE (coordenador.ID_COORDENACAO_AREA, coordenadorAtual.ID_COORDENACAO_AREA), "+
					 "	      COALESCE (coordenador.ID_PESSOA, coordenadorAtual.ID_PESSOA), "+
					 "	      COALESCE (adjunto.ID_COORDENACAO_AREA, adjuntoAtual.ID_COORDENACAO_AREA), "+
					 "	      COALESCE (adjunto.ID_PESSOA, adjuntoAtual.ID_PESSOA), "+
					 "	      COALESCE (adjProf.ID_COORDENACAO_AREA, adjProfAtual.ID_COORDENACAO_AREA), "+
					 "	      COALESCE (adjProf.ID_PESSOA, adjProfAtual.ID_PESSOA) "+
					 " FROM PPG_AVALIACAO.CLIENTELA_VISITA clientelaVisita "+
					 " JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDiligencia ON subDiligencia.ID_SUB_DILIGENCIA = clientelaVisita.ID_SUB_DILIGENCIA "+
					 "	LEFT JOIN ( "+
					 "	  SELECT  "+
					 "		coordenacao.id_coordenacao_area,  "+
					 "		coordenacao.id_area_avaliacao,  "+
					 "		subPapel.ID_PESSOA, "+
					 "		coordenacao.dt_fim_coordenacao,  "+
					 "		coordenacao.dt_inicio_coordenacao "+
					 "	  FROM corporativo.coordenacao_area coordenacao  "+
					 "		JOIN corporativo.relacionamento_pessoa relacionamento ON relacionamento.ID_RELACIONAMENTO = coordenacao.ID_RELACIONAMENTO_PESSOA "+
					 "		JOIN corporativo.papel_pessoa subPapel ON subPapel.ID_PAPEL_PESSOA = relacionamento.ID_SUB_PAPEL "+
					 "	  WHERE coordenacao.tp_coordenacao_area = :tipoCoordenador "+ 
					 "	  	AND (coordenacao.dt_fim_coordenacao IS NULL OR TRUNC(coordenacao.dt_fim_coordenacao) >= :hoje ) "+
					 "	) coordenadorAtual ON coordenadorAtual.ID_AREA_AVALIACAO = clientelaVisita.ID_AREA_AVALIACAO "+
					 "	LEFT JOIN ( "+
					 "	  SELECT "+ 
					 "		coordenacao.id_coordenacao_area, "+ 
					 "		coordenacao.id_area_avaliacao, "+ 
					 "		subPapel.ID_PESSOA, "+
					 "		coordenacao.dt_fim_coordenacao, "+ 
					 "		coordenacao.dt_inicio_coordenacao "+
					 "	  FROM corporativo.coordenacao_area coordenacao "+ 
					 "		JOIN corporativo.relacionamento_pessoa relacionamento ON relacionamento.ID_RELACIONAMENTO = coordenacao.ID_RELACIONAMENTO_PESSOA "+
					 "		JOIN corporativo.papel_pessoa subPapel ON subPapel.ID_PAPEL_PESSOA = relacionamento.ID_SUB_PAPEL "+
					 "	  WHERE coordenacao.tp_coordenacao_area = :tipoCoordenador "+ 
					 "	) coordenador ON coordenador.ID_AREA_AVALIACAO = clientelaVisita.ID_AREA_AVALIACAO "+
					 "		AND ( "+
					 "				TRUNC(subDiligencia.DT_VISITA) >= TRUNC(coordenador.dt_inicio_coordenacao) "+
					 "				AND (coordenador.dt_fim_coordenacao IS NULL OR TRUNC(subDiligencia.DT_VISITA) <= TRUNC(coordenador.dt_fim_coordenacao)) "+
					 "			) "+
					 " "+			
					 "	LEFT JOIN ( "+
					 "	  SELECT  "+
					 "		coordenacao.id_coordenacao_area, "+ 
					 "		coordenacao.id_area_avaliacao, "+ 
					 "		subPapel.ID_PESSOA, "+
					 "		coordenacao.dt_fim_coordenacao, "+ 
					 "		coordenacao.dt_inicio_coordenacao "+
					 "	  FROM corporativo.coordenacao_area coordenacao "+ 
					 "		JOIN corporativo.relacionamento_pessoa relacionamento ON relacionamento.ID_RELACIONAMENTO = coordenacao.ID_RELACIONAMENTO_PESSOA "+
					 "		JOIN corporativo.papel_pessoa subPapel ON subPapel.ID_PAPEL_PESSOA = relacionamento.ID_SUB_PAPEL "+
					 "	  WHERE coordenacao.tp_coordenacao_area = :tipoAdjunto "+ 
					 "	  	AND (coordenacao.dt_fim_coordenacao IS NULL OR TRUNC(coordenacao.dt_fim_coordenacao) >= :hoje ) "+
					 "	) adjuntoAtual ON adjuntoAtual.ID_AREA_AVALIACAO = clientelaVisita.ID_AREA_AVALIACAO "+
					 "	LEFT JOIN ( "+
					 "	  SELECT "+ 
					 "		coordenacao.id_coordenacao_area, "+ 
					 "		coordenacao.id_area_avaliacao, "+ 
					 "		subPapel.ID_PESSOA, "+
					 "		coordenacao.dt_fim_coordenacao, "+ 
					 "		coordenacao.dt_inicio_coordenacao "+
					 "	  FROM corporativo.coordenacao_area coordenacao "+ 
					 "		JOIN corporativo.relacionamento_pessoa relacionamento ON relacionamento.ID_RELACIONAMENTO = coordenacao.ID_RELACIONAMENTO_PESSOA "+
					 "		JOIN corporativo.papel_pessoa subPapel ON subPapel.ID_PAPEL_PESSOA = relacionamento.ID_SUB_PAPEL "+
					 "	  WHERE coordenacao.tp_coordenacao_area = :tipoAdjunto "+ 
					 "	) adjunto ON adjunto.ID_AREA_AVALIACAO = clientelaVisita.ID_AREA_AVALIACAO "+
					 "		AND ( "+
					 "				TRUNC(subDiligencia.DT_VISITA) >= TRUNC(adjunto.dt_inicio_coordenacao) "+
					 "				AND (adjunto.dt_fim_coordenacao IS NULL OR TRUNC(subDiligencia.DT_VISITA) <= TRUNC(adjunto.dt_fim_coordenacao)) "+
					 "			) "+
					 " "+			
					 "	LEFT JOIN ( "+
					 "	  SELECT "+ 
					 "		coordenacao.id_coordenacao_area, "+ 
					 "		coordenacao.id_area_avaliacao, "+ 
					 "		subPapel.ID_PESSOA, "+
					 "		coordenacao.dt_fim_coordenacao, "+ 
					 "		coordenacao.dt_inicio_coordenacao "+
					 "	  FROM corporativo.coordenacao_area coordenacao "+ 
					 "		JOIN corporativo.relacionamento_pessoa relacionamento ON relacionamento.ID_RELACIONAMENTO = coordenacao.ID_RELACIONAMENTO_PESSOA "+
					 "		JOIN corporativo.papel_pessoa subPapel ON subPapel.ID_PAPEL_PESSOA = relacionamento.ID_SUB_PAPEL "+
					 "	  WHERE coordenacao.tp_coordenacao_area = :tipoAdjProfissional "+ 
					 "	  	AND (coordenacao.dt_fim_coordenacao IS NULL OR TRUNC(coordenacao.dt_fim_coordenacao) >= :hoje ) "+
					 "	) adjProfAtual ON adjProfAtual.ID_AREA_AVALIACAO = clientelaVisita.ID_AREA_AVALIACAO "+
					 "	LEFT JOIN ( "+
					 "	  SELECT "+ 
					 "		coordenacao.id_coordenacao_area, "+ 
					 "		coordenacao.id_area_avaliacao, "+ 
					 "		subPapel.ID_PESSOA, "+
					 "		coordenacao.dt_fim_coordenacao, "+ 
					 "		coordenacao.dt_inicio_coordenacao "+
					 "	  FROM corporativo.coordenacao_area coordenacao "+ 
					 "		JOIN corporativo.relacionamento_pessoa relacionamento ON relacionamento.ID_RELACIONAMENTO = coordenacao.ID_RELACIONAMENTO_PESSOA "+
					 "		JOIN corporativo.papel_pessoa subPapel ON subPapel.ID_PAPEL_PESSOA = relacionamento.ID_SUB_PAPEL "+
					 "	  WHERE coordenacao.tp_coordenacao_area = :tipoAdjProfissional "+ 
					 "	) adjProf ON adjProf.ID_AREA_AVALIACAO = clientelaVisita.ID_AREA_AVALIACAO "+
					 "		AND ( "+
					 "				TRUNC(subDiligencia.DT_VISITA) >= TRUNC(adjProf.dt_inicio_coordenacao) "+
					 "				AND (adjProf.dt_fim_coordenacao IS NULL OR TRUNC(subDiligencia.DT_VISITA) <= TRUNC(adjProf.dt_fim_coordenacao)) "+
					 "			)" +
					 " WHERE "+SQLUtil.gerarStringIn("clientelaVisita.ID_CLIENTELA_VISITA", idClientelaVisita);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tipoCoordenador", CoordenacaoArea.TIPO_COORDENADOR);
		q.setParameter("tipoAdjunto", CoordenacaoArea.TIPO_ADJUNTO);
		q.setParameter("tipoAdjProfissional", CoordenacaoArea.TIPO_ADJUNTO_PROFISSIONAL);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		
		List<Object[]> lista = q.getResultList();
		Map<Long, Map<Character,CoordenacaoArea>> resultado = new HashMap<>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			Long idClientela = parseLong(obj[i++]);
			CoordenacaoArea coordenador = new CoordenacaoArea();
			coordenador.setRelacionamentoPessoa(new RelacionamentoPessoa());
			coordenador.getRelacionamentoPessoa().setSubPapel(new PapelPessoa());
			coordenador.setTpCoordenacaoArea(CoordenacaoArea.TIPO_COORDENADOR);
			coordenador.setId(parseLong(obj[i++]));
			coordenador.getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			
			CoordenacaoArea adjunto = new CoordenacaoArea();
			adjunto.setRelacionamentoPessoa(new RelacionamentoPessoa());
			adjunto.getRelacionamentoPessoa().setSubPapel(new PapelPessoa());
			adjunto.setTpCoordenacaoArea(CoordenacaoArea.TIPO_ADJUNTO);
			adjunto.setId(parseLong(obj[i++]));
			adjunto.getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			
			CoordenacaoArea adjuntoProfissional = new CoordenacaoArea();
			adjuntoProfissional.setRelacionamentoPessoa(new RelacionamentoPessoa());
			adjuntoProfissional.getRelacionamentoPessoa().setSubPapel(new PapelPessoa());
			adjuntoProfissional.setTpCoordenacaoArea(CoordenacaoArea.TIPO_ADJUNTO_PROFISSIONAL);
			adjuntoProfissional.setId(parseLong(obj[i++]));
			adjuntoProfissional.getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			
			resultado.put(idClientela, new HashMap<Character,CoordenacaoArea>());
			resultado.get(idClientela).put(CoordenacaoArea.TIPO_COORDENADOR, coordenador);
			resultado.get(idClientela).put(CoordenacaoArea.TIPO_ADJUNTO, adjunto);
			resultado.get(idClientela).put(CoordenacaoArea.TIPO_ADJUNTO_PROFISSIONAL, adjuntoProfissional);
		}
		
		return resultado;
	}
	
}