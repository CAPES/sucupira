package br.gov.capes.sae.dao;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Named;
import javax.sql.DataSource;

import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sae.dominio.EventoSAE;
import br.gov.capes.sae.dominio.ModalidadeSAE;
import br.gov.capes.sae.dominio.SituacaoEventoSAE;
import br.gov.capes.sae.dominio.SituacaoPagamentoSAE;

/**
 * Dao que centraliza as consultas do SAE (Sistema de Auxílio Educacional)
 * 
 * @author Taeko Elias 
 *
 */
@Named
public class ConsultasSAEDao implements Serializable {
	
	private static final long serialVersionUID = 7136372193526771219L;

	@Inject
	private DataSource ds;
	
	@Inject
	private Connection con;
	
	private QueryRunner q;

	/**
	 * Responsável por recuperar o EventoSAE de acordo com a área de avaliação e o tipo de comissão.
	 * 
	 * @param idAreaAvaliacao
	 * @param idTipoComissao
	 * @return
	 * @throws DAOException
	 */
	public List<EventoSAE> findEvetosSAEByAreaAvaliacaoTipoComissao (long idAreaAvaliacao, long idTipoComissao , boolean considerarPeriodoSAE) throws DAOException {
		
			StringBuilder sql = new StringBuilder(" SELECT E.ID_EVENTO as idEvento, E.NM_EVENTO as nmEvento ");
			sql.append(" FROM SAE.EVENTO E  ");
			sql.append(" INNER JOIN SAE.EVENTO_AREA_AVALIACAO EAA ON E.ID_EVENTO = EAA.ID_EVENTO ");
			sql.append(" INNER JOIN SAE.MODALIDADE_EVENTO ME ON ME.ID_EVENTO = E.ID_EVENTO ");
			sql.append(" INNER JOIN SAE.MODALIDADE M ON M.ID_MODALIDADE = ME.ID_MODALIDADE ");
			sql.append(" INNER JOIN CORPORATIVO.AREA_AVALIACAO AA ON AA.ID_AREA_AVALIACAO = EAA.ID_AREA_AVALIACAO  ");
			sql.append(" INNER JOIN SAE.PESSOA_EVENTO PE ON  PE.ID_EVENTO = E.ID_EVENTO AND PE.IN_CONSULTOR_RESPONSAVEL = 'S' AND PE.ID_SITUACAO_PAGAMENTO NOT IN (?,?,?,?,?)  ");
			sql.append(" WHERE E.ID_SITUACAO_EVENTO <> ? ");
			sql.append(" AND ME.ID_MODALIDADE = ? ");
			
			if(idAreaAvaliacao > 0)
				sql.append(" AND AA.ID_AREA_AVALIACAO = ? ");
				
			if(considerarPeriodoSAE)
				sql.append(" AND trunc(e.dt_fim_evento )>= trunc(sysdate) ");
			
		List<Object[]> lista = null;
		
		try {
			int i = 0;
			Object[] param = new Object[7];
			
			if(idAreaAvaliacao > 0)
				param = new Object[8];
			
			param[i++] = SituacaoPagamentoSAE.PENDENTE;
			param[i++] = SituacaoPagamentoSAE.CANCELADA;
			param[i++] = SituacaoPagamentoSAE.DEVOLVIDO;
			param[i++] = SituacaoPagamentoSAE.SUPLENTE;
			param[i++] = SituacaoPagamentoSAE.NAO_INDICADO;
			param[i++] = SituacaoEventoSAE.CANCELADO;
			param[i++] = idTipoComissao;
			
			if(idAreaAvaliacao > 0)
				param[i++] = idAreaAvaliacao;
			
			lista = createQuery().query(getConnection(), sql.toString(), getResultSetList(), param);
		} catch (SQLException e) {
			throw new DAOException(e);
		}
		
		List<EventoSAE> result = new ArrayList<EventoSAE>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			EventoSAE evento = new EventoSAE();
			evento.setId(Long.valueOf(((BigDecimal)obj[i++]).longValue()));
			evento.setNmEvento((String)obj[i++]);

			result.add(evento);
			
		}
		
		return result;
	}
	
	/**
	 * Responsável em retornar os {Consultor} de acordo com o {Evento} passado
	 * como parâmetro
	 * 
	 * @param idEvento
	 * @return
	 * @throws DAOException
	 */
	public List<PessoaFisica> findConsultoresByIdEvento (long idEvento) throws DAOException {
		
		String sql = "SELECT DISTINCT PF.ID_PESSOA_FISICA "
					+ " FROM SAE.EVENTO E "
						+ " INNER JOIN SAE.PESSOA_EVENTO PE ON  PE.ID_EVENTO = E.ID_EVENTO AND PE.id_situacao_pagamento NOT IN (?,?,?,?,?)"
						+ " INNER JOIN CORPORATIVO.PESSOA P ON P.ID_PESSOA = PE.ID_PESSOA "
						+ " INNER JOIN CORPORATIVO.PESSOA_FISICA PF ON PF.ID_PESSOA_FISICA = P.ID_PESSOA "
					+ " WHERE E.ID_EVENTO = ? "
					+ " ORDER BY PF.ID_PESSOA_FISICA DESC";
		
		List<Object[]> lista = null;
		
		try {
			int i = 0;
			Object[] param = new Object[6];
			
			param[i++] = SituacaoPagamentoSAE.PENDENTE;
			param[i++] = SituacaoPagamentoSAE.CANCELADA;
			param[i++] = SituacaoPagamentoSAE.DEVOLVIDO;
			param[i++] = SituacaoPagamentoSAE.SUPLENTE;
			param[i++] = SituacaoPagamentoSAE.NAO_INDICADO;
			param[i++] = idEvento;
			
			lista = createQuery().query(getConnection(), sql, getResultSetList(), param);
		} catch (SQLException e) {
			throw new DAOException(e);
		}
		
		List<PessoaFisica> result = new ArrayList<PessoaFisica>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			PessoaFisica p = new PessoaFisica(Long.valueOf(((BigDecimal)obj[i++]).longValue()));
			
			result.add(p);
		}
		
		return result;
	}
	
	/**
	 * Responsável em retornar o {Consultor} de acordo com a {Pessoa} e o 
	 * {Evento} passados como parâmetros
	 * 
	 * @param idEvento
	 * @return
	 * @throws DAOException
	 */
	public Boolean existeConsultorByPessoaAndIdEvento (long idPessoa , List<Long> idEvento) throws DAOException {
		
		String sql = "SELECT DISTINCT PF.ID_PESSOA_FISICA "
					+ " FROM SAE.EVENTO E "
						+ " INNER JOIN SAE.PESSOA_EVENTO PE ON  PE.ID_EVENTO = E.ID_EVENTO " +
						"		AND PE.id_situacao_pagamento NOT IN (?,?,?,?,?)"
						+ " INNER JOIN CORPORATIVO.PESSOA P ON P.ID_PESSOA = PE.ID_PESSOA " +
						" INNER JOIN CORPORATIVO.PESSOA_FISICA PF ON PF.ID_PESSOA_FISICA = P.ID_PESSOA " +
						""
					+ " WHERE P.ID_PESSOA = ? "
					+ " AND E.ID_TIPO_EVENTO <> 8 "; //excluindo o id_tipo_evento 8 que representa os eventos do prêmio Capes.
					
		if(ValidatorUtil.isNotEmpty(idEvento)){
			sql += "and " + SQLUtil.gerarStringIn(" E.ID_EVENTO ", idEvento);
		}
					
		sql += " ORDER BY PF.ID_PESSOA_FISICA DESC";
		
		Object[] lista = null;
		
		try {
			int i = 0;
			Object[] param = new Object[6];
			
			param[i++] = SituacaoPagamentoSAE.PENDENTE;
			param[i++] = SituacaoPagamentoSAE.CANCELADA;
			param[i++] = SituacaoPagamentoSAE.DEVOLVIDO;
			param[i++] = SituacaoPagamentoSAE.SUPLENTE;
			param[i++] = SituacaoPagamentoSAE.NAO_INDICADO;
			param[i++] = idPessoa;
			
			lista = createQuery().query(getConnection(), sql, getResultSetObject(), param);
		} catch (SQLException e) {
			throw new DAOException(e);
		}
		
		return lista != null ? Boolean.TRUE : Boolean.FALSE;
	}
	
	/**
	 * Responsável por recuperar as ModalidadeSAE de acordo com o EventoSAE.
	 * 
	 * @param idEventoSAE
	 * @param idModalidadeSAE
	 * @return
	 * @throws DAOException
	 */
	public List<ModalidadeSAE> findTipoComissaoByEventoModalidadeSAE(Long idEventoSAE,List<Long> idModalidadeSAE) throws DAOException{
		
		String sql = "SELECT M.ID_MODALIDADE , M.DS_MODALIDADE "
					+ "FROM SAE.EVENTO E "
						+ "INNER JOIN SAE.MODALIDADE_EVENTO ME ON ME.ID_EVENTO = E.ID_EVENTO "
						+ "INNER JOIN SAE.MODALIDADE M ON M.ID_MODALIDADE = ME.ID_MODALIDADE "
					+ " WHERE E.ID_EVENTO = ? ";
		
		if (ValidatorUtil.isNotEmpty(idModalidadeSAE))
			sql += " AND "+SQLUtil.gerarStringIn("M.ID_MODALIDADE", idModalidadeSAE);
		
		List<Object[]> lista = null;
		
		try {
			lista = createQuery().query(getConnection(), sql, getResultSetList(), new Object[]{idEventoSAE});
		} catch (SQLException e) {
			throw new DAOException(e);
		}
		
		List<ModalidadeSAE> mods = new ArrayList<ModalidadeSAE>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			ModalidadeSAE mod = new ModalidadeSAE();
			mod.setId(Long.valueOf(((BigDecimal) obj[i++]).longValue()));
			mod.setNmModalidade((String) obj[i++]);
			
			if (!mods.contains(mod))
				mods.add(mod);
			
		} 
		
		return mods;
	}
	
	/**
	 * Responsável em recuperar o nome de {Evento} de acordo com o {EventoSAE}
	 * 
	 * @param idEventoSAE
	 * @return
	 * @throws DAOException
	 */
	public String findNomeEventoByEventoSAE (Long idEventoSAE) throws DAOException{
		
		String sql = "SELECT E.NM_EVENTO "
					+ "FROM SAE.EVENTO E "
					+ "WHERE E.ID_EVENTO = ?";
		
		Object[] result = null;
		
		try {
			result = createQuery().query(getConnection(), sql, getResultSetObject(), new Object[]{idEventoSAE});
		} catch (SQLException e) {
			throw new DAOException(e);
		}
		
		if (result.length == 1){
			return (String)result[0];
		} else {
			return null;
		}
		
	}
	
	/**
	 * Responsável em recuperar {AreaAvaliacao} de acordo com o {Consultor}
	 * 
	 * @param idPessoa
	 * @return
	 * @throws DAOException
	 */
	public List<AreaAvaliacao> findAreaByIdPessoaConsultor(Long idPessoa , boolean considerarPeriodoSAE) throws DAOException{
		
		StringBuilder sql = new StringBuilder(" SELECT DISTINCT AVA.id_area_avaliacao, AVA.NM_AREA_AVALIACAO  ");
		sql.append(" FROM SAE.EVENTO E ");
		sql.append(" INNER JOIN SAE.PESSOA_EVENTO PE ON PE.ID_EVENTO = E.ID_EVENTO AND PE.ID_SITUACAO_PAGAMENTO NOT IN (?, ?, ?, ?, ?) ");
		sql.append(" INNER JOIN SAE.EVENTO_AREA_AVALIACAO EAA ON EAA.ID_EVENTO = E.ID_EVENTO  ");
		sql.append(" INNER JOIN CORPORATIVO.AREA_AVALIACAO AVA ON AVA.ID_AREA_AVALIACAO = EAA.ID_AREA_AVALIACAO ");
		sql.append(" INNER JOIN CORPORATIVO.PESSOA P ON P.ID_PESSOA = PE.ID_PESSOA ");
		sql.append(" WHERE E.ID_SITUACAO_EVENTO != ? ");
		
		if(considerarPeriodoSAE)
			sql.append(" AND trunc(e.dt_fim_evento) >= trunc(sysdate)  ");
		
		
		sql.append(" AND p.id_pessoa = ? ");
		
		List<Object[]> lista = null;
		
		try {
			int i = 0;
			Object[] param = new Object[7];
			
			param[i++] = SituacaoPagamentoSAE.PENDENTE;
			param[i++] = SituacaoPagamentoSAE.CANCELADA;
			param[i++] = SituacaoPagamentoSAE.DEVOLVIDO;
			param[i++] = SituacaoPagamentoSAE.SUPLENTE;
			param[i++] = SituacaoPagamentoSAE.NAO_INDICADO;
			param[i++] = SituacaoEventoSAE.CANCELADO;
			
			param[i++] = idPessoa;
			
			lista = createQuery().query(getConnection(), sql.toString(), getResultSetList(), param);
		} catch (SQLException e) {
			throw new DAOException(e);
		}
		List<AreaAvaliacao> result = new ArrayList<AreaAvaliacao>();
		
		if(!lista.isEmpty()){
		
			for (Object[] obj : lista) {
				int i = 0;
				AreaAvaliacao area = new AreaAvaliacao();
				area.setId(Long.valueOf(((BigDecimal)obj[i++]).longValue()));
				area.setNome((String)obj[i++]);
				
				if (!result.contains(area))
					result.add(area);

			}
			
		}
		
		return result;
	}
	
	/**
	 * Responsável em recuperar o {Evento} de acordo com a {Pessoa} passada como parâmetro.
	 * 
	 * @param idPessoa
	 * @param considerarPeriodoSAE
	 * @return
	 * @throws DAOException
	 */
	public List<EventoSAE> findEventosByPessoa(Long idPessoa, boolean considerarPeriodoSAE) throws DAOException{

				StringBuilder sql = new StringBuilder(" SELECT DISTINCT E.ID_EVENTO, E.nm_evento, AVA.id_area_avaliacao, AVA.NM_AREA_AVALIACAO ");
				sql.append(" FROM SAE.PESSOA_EVENTO PE  ");
				sql.append(" JOIN SAE.EVENTO E ON E.ID_EVENTO = PE.ID_EVENTO AND E.ID_SITUACAO_EVENTO <> ? ");
				sql.append(" JOIN SAE.EVENTO_AREA_AVALIACAO EAA ON EAA.ID_EVENTO = E.ID_EVENTO ");
				sql.append(" JOIN CORPORATIVO.AREA_AVALIACAO AVA ON AVA.ID_AREA_AVALIACAO = EAA.ID_AREA_AVALIACAO ");
				sql.append(" WHERE PE.ID_PESSOA = ? ");
				
				if(considerarPeriodoSAE)
					sql.append(" AND trunc(e.dt_fim_evento) >= trunc(sysdate)  ");
				
				sql.append(" AND PE.ID_SITUACAO_PAGAMENTO NOT IN (?,?,?,?,?) ");
				
		
		List<Object[]> lista = null;
		
		int i = 0;
		try {
			Object[] param = new Object[7];
			
			param[i++] = SituacaoEventoSAE.CANCELADO;
			param[i++] = idPessoa;
			param[i++] = SituacaoPagamentoSAE.PENDENTE;
			param[i++] = SituacaoPagamentoSAE.CANCELADA;
			param[i++] = SituacaoPagamentoSAE.DEVOLVIDO;
			param[i++] = SituacaoPagamentoSAE.SUPLENTE;
			param[i++] = SituacaoPagamentoSAE.NAO_INDICADO;
			
			lista = createQuery().query(getConnection(), sql.toString(), getResultSetList(), param);
		} catch (SQLException e) {
			throw new DAOException(e);
		}
		
		List<EventoSAE> idEventos = new ArrayList<EventoSAE>();
		
		for (Object[] obj : lista){
			i = 0;
			EventoSAE evento = new EventoSAE();
			evento.setId(Long.valueOf(((BigDecimal) obj[i++]).longValue()));
			evento.setNmEvento((String) obj[i++]);
			evento.setIdArea(Long.valueOf(((BigDecimal) obj[i++]).longValue()));
			evento.setNomeArea((String) obj[i++]);
			
			idEventos.add(evento);
		}
		
		return idEventos;
	}
	
	/**
	 * Responsável em recuperar os {EventoSAE} vigentes.
	 * 
	 * @param considerarPeriodoSAE
	 * @return
	 * @throws DAOException
	 */
	public List<EventoSAE> findEventosCTC(boolean considerarPeriodoSAE) throws DAOException{
		try {
			
			StringBuilder sql = new StringBuilder(" SELECT evento.id_evento, evento.nm_evento  ");
			sql.append(" FROM sae.evento evento  ");
			sql.append(" INNER JOIN sae.modalidade_evento modalidadeEvento ON modalidadeEvento.id_evento = evento.id_evento ");
			sql.append(" INNER JOIN sae.modalidade modalidade ON modalidade.id_modalidade = modalidadeEvento.id_modalidade ");
			sql.append(" WHERE evento.id_situacao_evento != ?  ");
			sql.append(" AND modalidade.id_modalidade IN (?,?) ");
			
			if(considerarPeriodoSAE)
				sql.append(" AND trunc(evento.dt_fim_evento) >= trunc(sysdate) ");
			
			int i = 0;
			Object[] param = new Object[3];
			param[i++] = SituacaoPagamentoSAE.NAO_INDICADO;
			param[i++] = ModalidadeSAE.CTC;
			param[i++] = ModalidadeSAE.CTC_ES;
			
			List<Object[]> lista = createQuery().query(getConnection(), sql.toString(), getResultSetList(), param);
			
			List<EventoSAE> eventos = new ArrayList<EventoSAE>();
			
			for(Object[] obj : lista){
				int j = 0;
				
				EventoSAE evento = new EventoSAE();
				evento.setId(Long.valueOf(((BigDecimal)obj[j++]).longValue()));
				evento.setNmEvento((String)obj[j++]);

				eventos.add(evento);
			}
			
			return eventos;
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Responsável em recuperar os {Consultor} de acordo com o {EventoSAE}.
	 * 
	 * @param idEventoSAE
	 * @return
	 * @throws DAOException
	 */
	public Map<Long, List<PessoaFisica>> findConsultoresByEventos(List<Long> idEventoSAE) throws DAOException{
		String sql = "SELECT DISTINCT E.ID_EVENTO, PF.ID_PESSOA_FISICA "
				+ " FROM SAE.EVENTO E "
				+ " INNER JOIN SAE.PESSOA_EVENTO PE ON  PE.ID_EVENTO = E.ID_EVENTO " +
				"		AND PE.id_situacao_pagamento NOT IN (?,?,?,?,?)"
				+ " INNER JOIN CORPORATIVO.PESSOA P ON P.ID_PESSOA = PE.ID_PESSOA " +
				"	INNER JOIN CORPORATIVO.PESSOA_FISICA PF ON PF.ID_PESSOA_FISICA = P.ID_PESSOA "
			+ " WHERE " + SQLUtil.gerarStringIn("E.ID_EVENTO", idEventoSAE)
			+ " ORDER BY E.ID_EVENTO ASC";
		
		List<Object[]> lista = null;
		
		try {
			int i = 0;
			Object[] param = new Object[5];
			
			param[i++] = SituacaoPagamentoSAE.PENDENTE;
			param[i++] = SituacaoPagamentoSAE.CANCELADA;
			param[i++] = SituacaoPagamentoSAE.DEVOLVIDO;
			param[i++] = SituacaoPagamentoSAE.SUPLENTE;
			param[i++] = SituacaoPagamentoSAE.NAO_INDICADO;
			
			lista = createQuery().query(getConnection(), sql, getResultSetList(), param);
		} catch (SQLException e) {
			throw new DAOException(e);
		}
		
		Map<Long, List<PessoaFisica>> result = new HashMap<Long, List<PessoaFisica>>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			Long idEvento = Long.valueOf(((BigDecimal)obj[i++]).longValue());
			
			PessoaFisica p = new PessoaFisica(Long.valueOf(((BigDecimal)obj[i++]).longValue()));
			
			if (!result.containsKey(idEvento))
				result.put(idEvento, new ArrayList<PessoaFisica>());
			
			if (!result.get(idEvento).contains(p))
				result.get(idEvento).add(p);
		}
		
		return result;
	}
	
	/**
	 * 
	 * 
	 * @param idsModalidadeSAE
	 * @return
	 * @throws DAOException
	 */
	public List<ModalidadeSAE> findModalidadeSAEByMoodalidadesSAE(List<Long> idsModalidadeSAE) throws DAOException{
		String sql = "SELECT M.ID_MODALIDADE , M.DS_MODALIDADE "
				+ " FROM SAE.MODALIDADE M "
				+ " WHERE " + SQLUtil.gerarStringIn("M.ID_MODALIDADE", idsModalidadeSAE);
	
		List<Object[]> lista = null;
		
		try {
			lista = createQuery().query(getConnection(), sql, getResultSetList());
		} catch (SQLException e) {
			throw new DAOException(e);
		}
		
		List<ModalidadeSAE> modalidades = new ArrayList<ModalidadeSAE>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			ModalidadeSAE mod = new ModalidadeSAE();
			mod.setId(Long.valueOf(((BigDecimal) obj[i++]).longValue()));
			mod.setNmModalidade((String) obj[i++]);
			
			if (!modalidades.contains(mod))
				modalidades.add(mod);
		}
		return modalidades;
	}
	
	/**
	 * 
	 * 
	 * @param idModalidadeSAE
	 * @return
	 * @throws DAOException
	 */
	public ModalidadeSAE findModalidadeSAEByModalidadesSAE(Long idModalidadeSAE) throws DAOException{
		String sql = "SELECT M.ID_MODALIDADE , M.DS_MODALIDADE "
				+ " FROM SAE.MODALIDADE M "
				+ " WHERE M.ID_MODALIDADE = "+idModalidadeSAE;
	
		Object[] lista = null;
		
		try {
			lista = createQuery().query(getConnection(), sql, getResultSetObject());
		} catch (SQLException e) {
			throw new DAOException(e);
		}
		
		ModalidadeSAE mod = new ModalidadeSAE();
		mod.setId(Long.valueOf(((BigDecimal) lista[0]).longValue()));
		mod.setNmModalidade((String) lista[1]);
			
		return mod;
	}
	
	/**
	 * 
	 * 
	 * @param idEventoSAE
	 * @return
	 * @throws DAOException
	 */
	public EventoSAE findEventoSAEByEventoSAE (Long idEventoSAE) throws DAOException{
		String sql = "SELECT E.NM_EVENTO, E.ID_EVENTO "
					+ "FROM SAE.EVENTO E "
					+ "WHERE E.ID_EVENTO = ?";
		
		Object[] result = null;
		
		try {
			result = createQuery().query(getConnection(), sql, getResultSetObject(), new Object[]{idEventoSAE});
		} catch (SQLException e) {
			throw new DAOException(e);
		}

		if(result == null){
			return null;
		}
		
		EventoSAE evento = new EventoSAE();
		evento.setNmEvento((String)result[0]);
		evento.setId(Long.valueOf(((BigDecimal) result[1]).longValue()));
		
		return evento;
	}
	
	/**
	 * Busca as Áreas de Avaliação de um usuário de acordo com a Modalidade 
	 * 
	 */
	public List<AreaAvaliacao> findAreaByIdPessoaByModalidade(Long idPessoa , boolean considerarPeriodoSAE, Long modalidade) throws DAOException{
		
		StringBuilder sql = new StringBuilder(" SELECT DISTINCT AVA.id_area_avaliacao, AVA.NM_AREA_AVALIACAO  ");
		sql.append(" FROM SAE.EVENTO E ");
		sql.append(" INNER JOIN SAE.modalidade_evento modalidadeEvento ON modalidadeEvento.id_evento = E.id_evento ");
		sql.append(" INNER JOIN SAE.PESSOA_EVENTO PE ON PE.ID_EVENTO = E.ID_EVENTO ");
		sql.append(" INNER JOIN SAE.EVENTO_AREA_AVALIACAO EAA ON EAA.ID_EVENTO = E.ID_EVENTO  ");
		sql.append(" INNER JOIN CORPORATIVO.AREA_AVALIACAO AVA ON AVA.ID_AREA_AVALIACAO = EAA.ID_AREA_AVALIACAO ");
		sql.append(" INNER JOIN CORPORATIVO.PESSOA P ON P.ID_PESSOA = PE.ID_PESSOA ");
		sql.append(" WHERE E.ID_SITUACAO_EVENTO != ? ");
		sql.append(" AND modalidadeEvento.id_modalidade = ? ");
		
		if(considerarPeriodoSAE)
			sql.append(" AND trunc(e.dt_fim_evento )>= trunc(sysdate)  ");
		
		sql.append(" AND p.id_pessoa = ? ");
		
		List<Object[]> lista = null;
		
		try {
			int i = 0;
			Object[] param = new Object[3];
						
			param[i++] = SituacaoEventoSAE.CANCELADO;			
			param[i++] = modalidade;			
			param[i++] = idPessoa;
			
			lista = createQuery().query(getConnection(), sql.toString(), getResultSetList(), param);
		} catch (SQLException e) {
			throw new DAOException(e);
		}
		List<AreaAvaliacao> result = new ArrayList<AreaAvaliacao>();
		
		if(!lista.isEmpty()){
		
			for (Object[] obj : lista) {
				int i = 0;
				AreaAvaliacao area = new AreaAvaliacao();
				area.setId(Long.valueOf(((BigDecimal)obj[i++]).longValue()));
				area.setNome((String)obj[i++]);
				
				if (!result.contains(area))
					result.add(area);

			}			
		}
		
		return result;
	}
				
	public boolean findPermissaoIndicadores(Long idPessoa , Long modalidade) throws DAOException{
				
		StringBuilder sql = new StringBuilder(" SELECT COUNT(E.id_evento)");
		sql.append(" FROM SAE.EVENTO E ");
		sql.append(" INNER JOIN SAE.modalidade_evento modalidadeEvento ON modalidadeEvento.id_evento = E.id_evento ");
		sql.append(" INNER JOIN SAE.PESSOA_EVENTO PE ON PE.ID_EVENTO = E.ID_EVENTO ");			
		sql.append(" INNER JOIN CORPORATIVO.PESSOA P ON P.ID_PESSOA = PE.ID_PESSOA ");
		sql.append(" WHERE E.ID_SITUACAO_EVENTO != ? ");
		sql.append(" AND modalidadeEvento.id_modalidade = ? ");		
		sql.append(" AND trunc(e.dt_fim_evento) >= trunc(sysdate) ");		
		sql.append(" AND p.id_pessoa = ? ");
		
		List<Object[]> lista = null;
		
		try {
			int i = 0;
			Object[] param = new Object[3];
						
			param[i++] = SituacaoEventoSAE.CANCELADO;			
			param[i++] = modalidade;			
			param[i++] = idPessoa;
			
			lista = createQuery().query(getConnection(), sql.toString(), getResultSetList(), param);
		} catch (SQLException e) {
			throw new DAOException(e);
		}
				
		
		for (Object[] obj : lista)
			return ((BigDecimal)obj[0]).intValue() > 0;
			
		return false;
	}
	
	public QueryRunner createQuery(){
		
		if (q == null)
			q =  new QueryRunner(ds);
		
		
		return q;
		
	}

	public Connection getConnection() {
		return con;
	}
	
	public DataSource getDataSource() {
		return ds;
	}

	public ResultSetHandler<Object[]> getResultSetObject() {
		return resultSetObject;
	}

	public ResultSetHandler<List<Object[]>> getResultSetList() {
		return resultSetList;
	}
	
	/**
	 * Resultset utilizado pra retornar consultas de uma única linha 
	 */
	private ResultSetHandler<Object[]> resultSetObject = new ResultSetHandler<Object[]>(){
		
		@Override
		public Object[] handle(ResultSet rs) throws SQLException{
			ResultSetMetaData meta = rs.getMetaData();
	    	
			if(!rs.next())
				return null;
			
    		int cols = meta.getColumnCount();
    		Object[] linha = new Object[cols];
    		
    		for(int i = 0; i < cols; i++)
    			linha[i] = rs.getObject(i + 1);
    		
    		return linha;
	    }
	};
	
	/**
	 * Resultset utilizado pra retornar consultas de multiplas linhas. 
	 */
	private ResultSetHandler<List<Object[]>> resultSetList = new ResultSetHandler<List<Object[]>>(){
		
		@Override
		public List<Object[]> handle(ResultSet rs) throws SQLException{
	    	
	    	List<Object[]> retorno = new ArrayList<Object[]>();

	    	while(rs.next())
	    		retorno.add(processLine(rs));
	        
	        return retorno;
	    }

		public Object[] processLine(ResultSet rs) throws SQLException {
    		ResultSetMetaData meta = rs.getMetaData();
    		int cols = meta.getColumnCount();
    		Object[] linha = new Object[cols];
    		
    		for(int i = 0; i < cols; i++)
    			linha[i] = rs.getObject(i + 1);
    		
    		return linha;
		}
	};
	
	
	
	/**
	 * Responsável por recuperar os tipos de comissão de acordo com a modalidade.
	 * 
	 * @param idModalidadeSAE
	 * @return
	 * @throws DAOException
	 */
	public List<ModalidadeSAE> findTipoComissaoByIdModalidadeSAE(Long idModalidade) throws DAOException{
		
		String sql = "SELECT M.ID_MODALIDADE , M.DS_MODALIDADE "
					+ "FROM SAE.EVENTO E "
						+ "INNER JOIN SAE.MODALIDADE_EVENTO ME ON ME.ID_EVENTO = E.ID_EVENTO "
						+ "INNER JOIN SAE.MODALIDADE M ON M.ID_MODALIDADE = ME.ID_MODALIDADE "
					+ " WHERE M.ID_MODALIDADE= :idModalidade ";
		

		List<Object[]> lista = null;
		
		try {
			lista = createQuery().query(getConnection(), sql, getResultSetList(), new Object[]{idModalidade});
		} catch (SQLException e) {
			throw new DAOException(e);
		}
		
		List<ModalidadeSAE> mods = new ArrayList<ModalidadeSAE>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			ModalidadeSAE mod = new ModalidadeSAE();
			mod.setId(Long.valueOf(((BigDecimal) obj[i++]).longValue()));
			mod.setNmModalidade((String) obj[i++]);
			
			if (!mods.contains(mod))
				mods.add(mod);
			
		} 
		
		return mods;
	}


}