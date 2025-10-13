package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import org.apache.commons.lang.ArrayUtils;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_avaliacao.adapter.dao.IContextoRelacionamentoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.Consultor;
import br.gov.capes.corporativo.dominio.ConsultorCtc;
import br.gov.capes.corporativo.dominio.CoordenacaoArea;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sae.dominio.EventoSAE;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoRelacionamento;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

/**
 * Dao que realiza consultas sobre os consultores envolvidos em clientelas
 * 
 * @author Jusabe Samuel, Thalisson Muriel
 *
 */
public class ContextoRelacionamentoDao extends GenericDao implements IContextoRelacionamentoDao{
	
	private long[] etapasAvaliacao = new long[]{TipoEtapa.AVALIACAO, TipoEtapa.TRIAGEM};
	private long[] etapasCtc = new long[]{TipoEtapa.HOMOLOGACAO_CTC, TipoEtapa.HOMOLOGACAO_RECONSIDERACAO};
	private long[] etapasReconsideracao = new long[]{TipoEtapa.RECONSIDERACAO};
	private long[] etapas = ArrayUtils.addAll(etapasAvaliacao, etapasReconsideracao);
	
	/**
	 * Verifica se uma pessoa é {@link Consultor} em determinada etapa
	 * 
	 * @param idPessoa
	 * @param idTipoEtapa
	 * @return
	 */
	public boolean isConsultor(long idPessoa, long[] idTipoEtapa, List<Long> eventosSAE){
		String hql = "SELECT COUNT(relContexto.id) " +
				"FROM ContextoRelacionamento relContexto " +
				"WHERE (relContexto.relacionamento.subPapel.pessoa.id = :idPessoa ";
				
				if(!ValidatorUtil.isEmpty(eventosSAE))
					hql +=" or "+SQLUtil.gerarStringIn("relContexto.contextoAvaliacao.idEventoSAE", eventosSAE);
				
				hql += " ) AND relContexto.contextoAvaliacao.dataFinal >= :hoje ";
		
		if(ValidatorUtil.isNotEmpty(idTipoEtapa))
			hql += "AND relContexto.contextoAvaliacao.etapaAvaliacao.tipoEtapa.id IN "+SQLUtil.gerarStringIn(idTipoEtapa);
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("hoje", new Date());
		
		Long consultores = (Long)q.getSingleResult();
		
		return consultores > 0;
	}
	
	/**
	 * Verifica se uma pessoa é {@link Consultor}
	 * 
	 * @param idPessoa
	 * @return
	 */
	public boolean isConsultorArea(long idPessoa){
		return isConsultor(idPessoa, etapasAvaliacao,null);
	}
	
	/**
	 * Verifica se a {@link Pessoa} está em uma comissão do CTC
	 * 
	 * @param idPessoa
	 * @return
	 */
	public boolean isComissaoCTC(long idPessoa){
		return isConsultor(idPessoa, etapasCtc,null);
	}
	
	/**
	 * Verifica se a {@link Pessoa} está em uma comissão de reconsideração
	 * 
	 * @param idPessoa
	 * @return
	 */
	public boolean isComissaoReconsideracao(long idPessoa){
		return isConsultor(idPessoa, etapasReconsideracao,null);
	}
	
	/**
	 * Responsável por recuperar um {@link Consultor} de determinado tipo de etapa
	 * 
	 * @param idPessoa
	 * @param etapasAvaliacao2
	 * @return
	 */
	public RelacionamentoPessoa findConsultor(long idPessoa, long[] etapasAvaliacao2){
		
		String hql = "SELECT DISTINCT relContexto.relacionamento " +
				"FROM ContextoRelacionamento relContexto " +
				"WHERE relContexto.relacionamento.subPapel.pessoa.id = :idPessoa " +
				"AND relContexto.contextoAvaliacao.dataFinal >= :hoje ";
		
		if(ValidatorUtil.isNotEmpty(etapasAvaliacao2))
			hql += "AND relContexto.contextoAvaliacao.etapaAvaliacao.tipoEtapa.id IN "+SQLUtil.gerarStringIn(etapasAvaliacao2);
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("hoje", new Date());
		
		@SuppressWarnings("unchecked")
		List<RelacionamentoPessoa> lista = q.getResultList();
		
		if(lista != null && lista.size() > 0)
			return lista.get(0);
		
		return null;
	}
	
	/**
	 * Responsável por recuperar um {@link Consultor}
	 * 
	 * @param idPessoa
	 * @return
	 */
	public RelacionamentoPessoa findConsultor(long idPessoa){
		return findConsultor(idPessoa, etapasAvaliacao);
	}
	
	/**
	 * Responsável por recuperar um {@link ConsultorCtc}
	 * 
	 * @param idPessoa
	 * @return
	 */
	public RelacionamentoPessoa findConsultorCtc(long idPessoa){
		return findConsultor(idPessoa, etapasCtc);
	}
	
	/**
	 * Responsável por recuperar um {@link Consultor} de reconsideração
	 * 
	 * @param idPessoa
	 * @return
	 */
	public RelacionamentoPessoa findConsultorReconsideracao(long idPessoa){
		return findConsultor(idPessoa, etapasReconsideracao);
	}
	
	/**
	 * Responsável por recuperar as {@link AreaAvaliacao} de um {@link Consultor} em determinado 
	 * tipo de etapa
	 * 
	 * @param idConsultor
	 * @param etapasAvaliacao2
	 * @return
	 */
	public List<AreaAvaliacao> findAreasConsultor(long idConsultor, long[] etapasAvaliacao2, boolean relator){
		String hql = "SELECT DISTINCT relContexto.contextoAvaliacao.areaAvaliacao.id, " +
				"relContexto.contextoAvaliacao.areaAvaliacao.nome " +
				"FROM ContextoRelacionamento relContexto " +
				"WHERE relContexto.relacionamento.id = :idConsultor " +
				"AND relContexto.contextoAvaliacao.dataFinal >= :hoje ";
		
		if(ValidatorUtil.isNotEmpty(etapasAvaliacao2))
			hql += "AND relContexto.contextoAvaliacao.etapaAvaliacao.tipoEtapa.id IN "+SQLUtil.gerarStringIn(etapasAvaliacao2);
		
		if(relator)
			hql += "AND relContexto.relatorCtc = 1 ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idConsultor", idConsultor);
		q.setParameter("hoje", new Date());
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			AreaAvaliacao area = new AreaAvaliacao();
			area.setId((Long)obj[i++]);
			area.setNome((String)obj[i++]);
			
			areas.add(area);
		}
		
		return areas;
	}
	
	/**
	 * Responsável por recuperar a {@link AreaAvaliacao} de um {@link Consultor} de área
	 * 
	 * @param idConsultor
	 * @return
	 */
	public List<AreaAvaliacao> findAreasConsultor(long idConsultor){
		return findAreasConsultor(idConsultor, etapas, false);
	}
	
	/**
	 * Responsável por recuperar as {@link AreaAvaliacao} de um {@link ConsultorCtc}
	 * 
	 * @param idConsultor
	 * @return
	 */
	public List<AreaAvaliacao> findAreasConsultorCtc(long idConsultor){
		return findAreasConsultor(idConsultor, etapasCtc, false);
	}
	
	/**
	 * Responsável por recuperar as {@link AreaAvaliacao} de um {@link ConsultorCtc}
	 * 
	 * @param idConsultor
	 * @return
	 */
	public List<AreaAvaliacao> findAreasConsultorCtcRelator(long idConsultor){
		return findAreasConsultor(idConsultor, etapasCtc, true);
	}
	
	/**
	 * Responsável por recuperar a {@link AreaAvaliacao} de um {@link Consultor} de reconsideração
	 * 
	 * @param idConsultor
	 * @return
	 */
	public List<AreaAvaliacao> findAreasConsultorReconsideracao(long idConsultor){
		return findAreasConsultor(idConsultor, etapasReconsideracao, false);
	}
	
	/**
	 * Retorna os {@link ContextoRelacionamento} baseado no contexto
	 * 
	 * @param idContextoAvaliacao
	 * @return
	 */
	public ContextoRelacionamento findByPessoaContextoAvaliacao(long idPessoa, long idContextoAvaliacao){
		
		String hql = " SELECT cr " +
					" FROM ContextoRelacionamento cr " +
					"  JOIN cr.relacionamento rel " +
					" WHERE cr.contextoAvaliacao.id = :idContextoAvaliacao " +
					"	AND rel.subPapel.pessoa.id = :idPessoa ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idContextoAvaliacao", idContextoAvaliacao);
		q.setParameter("idPessoa", idPessoa);
		
		try {
			return (ContextoRelacionamento) q.getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Retorna os {@link ContextoRelacionamento} baseado no contexto
	 * 
	 * @param idContextoAvaliacao
	 * @return
	 */
	public List<ContextoRelacionamento> findByContextoAvaliacao(long idContextoAvaliacao){
		
		String hql = " SELECT DISTINCT cr.id, " +
					 " cr.relacionamento.id, " +
					 " rel.subPapel.id, rel.subPapel.pessoa.id, rel.subPapel.pessoa.nmPessoa, " +
					 " rel.superPapel.id, rel.superPapel.pessoa.id, rel.superPapel.pessoa.nmPessoa, " +
					 " cr.relatorCtc " +
					" FROM ContextoRelacionamento cr " +
					"  JOIN cr.relacionamento rel " +
					" WHERE cr.contextoAvaliacao.id = :idContextoAvaliacao " +
					" ORDER BY rel.subPapel.pessoa.nmPessoa ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idContextoAvaliacao", idContextoAvaliacao);
		
		List<ContextoRelacionamento> retorno = new ArrayList<ContextoRelacionamento>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			ContextoRelacionamento cr = new ContextoRelacionamento();
			cr.setId((Long)obj[i++]);
			cr.setRelacionamento(new RelacionamentoPessoa((Long)obj[i++]));
			cr.getRelacionamento().inicializarDados();
			cr.getRelacionamento().getSubPapel().setId((Long)obj[i++]);
			cr.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica((Long)obj[i++]));
			cr.getRelacionamento().getSubPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			cr.getRelacionamento().getSuperPapel().setId(parseLong(obj[i++]));
			cr.getRelacionamento().getSuperPapel().setPessoa(new PessoaJuridica());
			cr.getRelacionamento().getSuperPapel().getPessoa().setId(parseLong(obj[i++]));
			cr.getRelacionamento().getSuperPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			cr.setRelatorCtc((Boolean)obj[i++]);
			cr.getRelacionamento().setSelecionado(true);
			cr.getRelacionamento().setRelator(cr.isRelatorCtc());
			
			retorno.add(cr);
		}
		
		return retorno;
	}

	/**
	 * Retorna um boolean referente ao resultado da query executada
	 *
	 * @param idPessoaSubPapel
	 * @return
	 */
	public boolean consultorPossuiClientela(long idPessoaSubPapel){

		long[] tiposEtapa = {TipoEtapa.AVALIACAO,TipoEtapa.RECONSIDERACAO, TipoEtapa.HOMOLOGACAO_RECONSIDERACAO };

		String hql = "SELECT count(contextoRelacionamento.ID_CONTEXTO_RELACIONAMENTO) " +
				"FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO contextAvaliacao " +
				"         JOIN CORPORATIVO.AREA_AVALIACAO area ON contextAvaliacao.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO " +
				"         JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = contextAvaliacao.ID_ETAPA_AVALIACAO " +
				"         JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON periodo.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO " +
				"         inner join PPG_AVALIACAO.contexto_relacionamento contextoRelacionamento " +
				"                    on contextAvaliacao.ID_CONTEXTO_AVALIACAO = contextoRelacionamento.ID_CONTEXTO_AVALIACAO " +
				"         inner join corporativo.relacionamento_pessoa relacionamentoPessoa " +
				"                    on contextoRelacionamento.id_relacionamento = relacionamentoPessoa.id_relacionamento " +
				"         inner join corporativo.papel_pessoa subPapel on relacionamentoPessoa.ID_SUB_PAPEL = subPapel.ID_PAPEL_PESSOA " +
				"         inner join corporativo.pessoa pessoaSubPapel on pessoaSubPapel.ID_PESSOA = subPapel.ID_PESSOA " +
				"WHERE etapa.ID_TP_AVALIACAO = :idTipoAvaliacao " +
				"  and relacionamentoPessoa.ID_TIPO_RELACIONAMENTO = :idTipoRelacionamento " +
				"  and pessoaSubPapel.id_pessoa = :idPessoa " +
				"  AND etapa.ID_TP_ETAPA IN " + SQLUtil.gerarStringIn(tiposEtapa);

		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("idTipoAvaliacao", TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER);
		q.setParameter("idTipoRelacionamento", TipoRelacionamentoPessoa.CONSULTORIA);
		q.setParameter("idPessoa", idPessoaSubPapel);

		BigDecimal result = (BigDecimal) q.getSingleResult();
		return result != null && result.intValue() > 0;
	}

	/**
	 * Retorna os {@link ContextoRelacionamento} baseado no {@link EventoSAE}
	 * 
	 * @param idEventoSae
	 * @param etapasCtc2
	 * @return
	 */
	public List<ContextoRelacionamento> findByEvento(long idEventoSae, long[] etapasCtc2){
		String hql = " SELECT DISTINCT cr.id, cr.relacionamento.id " +
					" FROM ContextoRelacionamento cr " +
					" WHERE cr.contextoAvaliacao.idEventoSAE = :idEventoSae ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEventoSae", idEventoSae);
		
		if(ValidatorUtil.isNotEmpty(etapasCtc2))
			hql += "AND relContexto.contextoAvaliacao.etapaAvaliacao.tipoEtapa.id IN "+SQLUtil.gerarStringIn(etapasCtc2);
		
		List<ContextoRelacionamento> retorno = new ArrayList<ContextoRelacionamento>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			ContextoRelacionamento cr = new ContextoRelacionamento();
			cr.setId((Long)obj[i++]);
			cr.setRelacionamento(new RelacionamentoPessoa((Long)obj[i++]));
			
			retorno.add(cr);
		}
		
		return retorno;
	}
	
	/**
	 * Responsável por recuperar os {@link Consultor} de avaliação de acordo com o 
	 * {@link EventoSAE}
	 * 
	 * @param idEventoSae
	 * @return
	 */
	public List<ContextoRelacionamento> findConsultoresByEvento(long idEventoSae){
		return findByEvento(idEventoSae, etapasAvaliacao);
	}
	
	/**
	 * Responsável por recuperar os {@link ConsultorCtc} de acordo com o {@link EventoSAE}
	 * 
	 * @param idEventoSae
	 * @return
	 */
	public List<ContextoRelacionamento> findConsultoresCtcByEvento(long idEventoSae){
		return findByEvento(idEventoSae, etapasCtc);
	}
	
	/**
	 * Responsável por recuperar os {@link Consultor} de reconsideração de acordo com o 
	 * {@link EventoSAE}
	 * 
	 * @param idEventoSae
	 * @return
	 */
	public List<ContextoRelacionamento> findConsultoresReconsideracaoByEvento(long idEventoSae){
		return findByEvento(idEventoSae, etapasReconsideracao);
	}
	
	/**
	 * Método responsável por verificar se é relator
	 * 
	 * @param idRelacionamentoPessoa
	 * @return
	 */
	public boolean isRelator(long idRelacionamentoPessoa){
		String hql = "SELECT COUNT(relContexto.id) " +
					"FROM ContextoRelacionamento relContexto " +
					"WHERE relContexto.relacionamento.id = :idRelacionamentoPessoa " +
					"AND relContexto.relatorCtc = :relator " +
					"AND relContexto.contextoAvaliacao.etapaAvaliacao.tipoEtapa.id IN "+SQLUtil.gerarStringIn(etapasCtc);
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("relator", Boolean.TRUE);
		q.setParameter("idRelacionamentoPessoa", idRelacionamentoPessoa);
		
		Long relatores = (Long) q.getSingleResult();
		
		return relatores > 0;
	}
	
	private final String FROM_COMUM_CONSULTORES =  
			" FROM PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO contRel " +
			"	JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela ON clientela.ID_CONTEXTO_AVALIACAO = contRel.ID_CONTEXTO_AVALIACAO " +
			"	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON clientela.ID_ETAPA_AVALIACAO = etapa.ID_ETAPA_AVALIACAO " +
			"	JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = contRel.ID_RELACIONAMENTO " +
			"	JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
			"	JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = subPapel.ID_PESSOA " +
			"	JOIN CORPORATIVO.PAPEL_PESSOA superPapel ON superPapel.ID_PAPEL_PESSOA = rel.ID_SUPER_PAPEL " +
			"	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA  = superPapel.ID_PESSOA " ;
	
	private final String JOIN_COMUM_COORDENACAO = 
			"		LEFT JOIN ( " +
			"		  SELECT  " +
			"			coordenacao.id_coordenacao_area, " + 
			"			coordenacao.id_area_avaliacao,  " +
			"			subPapel.ID_PESSOA, " +
			"			coordenacao.dt_fim_coordenacao, " + 
			"			coordenacao.dt_inicio_coordenacao " +
			"		  FROM corporativo.coordenacao_area coordenacao " + 
			"			JOIN corporativo.relacionamento_pessoa relacionamento ON relacionamento.ID_RELACIONAMENTO = coordenacao.ID_RELACIONAMENTO_PESSOA " +
			"			JOIN corporativo.papel_pessoa subPapel ON subPapel.ID_PAPEL_PESSOA = relacionamento.ID_SUB_PAPEL " +
			"		  WHERE coordenacao.tp_coordenacao_area = :tipoCoordenador " + 
			"		) coordenador ON coordenador.ID_AREA_AVALIACAO = clientela.ID_AREA_AVALIACAO " +
			"			AND coordenador.ID_PESSOA = pessoa.ID_PESSOA " +
			"			AND ( " +
			"					TRUNC(clientela.DH_INICIO_CONTEXTO) >= TRUNC(coordenador.dt_inicio_coordenacao) " +
			"					AND (coordenador.dt_fim_coordenacao IS NULL OR TRUNC(clientela.DH_FIM_CONTEXTO) <= TRUNC(coordenador.dt_fim_coordenacao)) " +
			"				) ";
	
	private final String PROJECAO_COMUM_COORDENADOR = 
			"CASE WHEN (coordenador.ID_COORDENACAO_AREA IS NOT NULL) THEN 1 ELSE 0 END AS coordenador_area";
	
	private final String JOIN_COMUM_ADJUNTO =
			"		LEFT JOIN ( " +
			"		  SELECT " + 
			"			coordenacao.id_coordenacao_area, " + 
			"			coordenacao.id_area_avaliacao, " + 
			"			subPapel.ID_PESSOA, " +
			"			coordenacao.dt_fim_coordenacao, " + 
			"			coordenacao.dt_inicio_coordenacao " +
			"		  FROM corporativo.coordenacao_area coordenacao " + 
			"			JOIN corporativo.relacionamento_pessoa relacionamento ON relacionamento.ID_RELACIONAMENTO = coordenacao.ID_RELACIONAMENTO_PESSOA " +
			"			JOIN corporativo.papel_pessoa subPapel ON subPapel.ID_PAPEL_PESSOA = relacionamento.ID_SUB_PAPEL " +
			"		  WHERE coordenacao.tp_coordenacao_area = :tipoAdjunto " + 
			"		) adjunto ON adjunto.ID_AREA_AVALIACAO = clientela.ID_AREA_AVALIACAO " +
			"			AND adjunto.ID_PESSOA = pessoa.ID_PESSOA " +
			"			AND ( " +
			"					TRUNC(clientela.DH_INICIO_CONTEXTO) >= TRUNC(adjunto.dt_inicio_coordenacao) " +
			"					AND (adjunto.dt_fim_coordenacao IS NULL OR TRUNC(clientela.DH_FIM_CONTEXTO) <= TRUNC(adjunto.dt_fim_coordenacao)) " +
			"				) ";
	
	private final String PROJECAO_COMUM_ADJUNTO = 
			"CASE WHEN (adjunto.ID_COORDENACAO_AREA IS NOT NULL) THEN 1 ELSE 0 END AS coordenador_adjunto ";
	
	private final String JOIN_COMUM_ADJ_PROF =				
			"		LEFT JOIN ( " +
			"		  SELECT " + 
			"			coordenacao.id_coordenacao_area, " + 
			"			coordenacao.id_area_avaliacao, " + 
			"			subPapel.ID_PESSOA, " +
			"			coordenacao.dt_fim_coordenacao, " + 
			"			coordenacao.dt_inicio_coordenacao " +
			"		  FROM corporativo.coordenacao_area coordenacao " + 
			"			JOIN corporativo.relacionamento_pessoa relacionamento ON relacionamento.ID_RELACIONAMENTO = coordenacao.ID_RELACIONAMENTO_PESSOA " +
			"			JOIN corporativo.papel_pessoa subPapel ON subPapel.ID_PAPEL_PESSOA = relacionamento.ID_SUB_PAPEL " +
			"		  WHERE coordenacao.tp_coordenacao_area = :tipoAdjuntoProf " + 
			"		) adjProf ON adjProf.ID_AREA_AVALIACAO = clientela.ID_AREA_AVALIACAO " +
			"			AND adjProf.ID_PESSOA = pessoa.ID_PESSOA " +
			"			AND ( " +
			"					TRUNC(clientela.DH_INICIO_CONTEXTO) >= TRUNC(adjProf.dt_inicio_coordenacao) " +
			"					AND (adjProf.dt_fim_coordenacao IS NULL OR TRUNC(clientela.DH_FIM_CONTEXTO) <= TRUNC(adjProf.dt_fim_coordenacao)) " +
			"				)" ;
	
	private final String PROJECAO_COMUM_ADJUNTO_PROF = 
			"CASE WHEN (adjProf.ID_COORDENACAO_AREA IS NOT NULL) THEN 1 ELSE 0 END AS coordenador_prof";
	
	private void aplicaValoresCoordenador(Query q){
		if (q != null){
			q.setParameter("tipoCoordenador", CoordenacaoArea.TIPO_COORDENADOR);
		}
	}
	
	private void aplicaValoresAdjunto(Query q){
		if (q != null){
			q.setParameter("tipoAdjunto", CoordenacaoArea.TIPO_ADJUNTO);
		}
	}
	
	private void aplicaValoresAdjuntoProf(Query q){
		if (q != null){
			q.setParameter("tipoAdjuntoProf", CoordenacaoArea.TIPO_ADJUNTO_PROFISSIONAL);
		}
	}
	
	/**
	 * Responsável por recuperar os {@link Consultor} de diligência de acordo com a 
	 * {@link FichaAreaAvaliacao}
	 * 
	 * @param fichaPreenc
	 * @return
	 */
	public Map<Long, List<ContextoRelacionamento>> findConsultoresDiligenciaByFicha(Long fichaPreenc, Long tipoEtapa){
		String sql = "SELECT contRel.id_contexto_relacionamento, " +
				"			 clientela.ID_CONTEXTO_AVALIACAO, "
				+ "			 rel.ID_RELACIONAMENTO, "
				+ "			 pessoa.ID_PESSOA AS idPessoa, "
				+ "			 pessoa.NM_PESSOA AS nmPessoa, "
				+ "			 pessoaIes.ID_PESSOA AS idIes,"
				+ "			 pessoaIes.NM_PESSOA AS nmIes,"
				+ "			 dil.ID_DILIGENCIA , "
				+ "		   "+PROJECAO_COMUM_COORDENADOR+","
				+ "		   "+PROJECAO_COMUM_ADJUNTO+","
				+ "		   "+PROJECAO_COMUM_ADJUNTO_PROF;
		sql += FROM_COMUM_CONSULTORES;
		sql += JOIN_COMUM_COORDENACAO;
		sql += JOIN_COMUM_ADJUNTO;
		sql += JOIN_COMUM_ADJ_PROF;
		sql +=  "	JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA entidade ON entidade.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO" +
				"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProp ON fichaProp.ID_PROP_PROGRAMA = entidade.ID_PROP_PROGRAMA" +
				"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preench ON preench.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProp.ID_FICHA_AVALIACAO_PREENCHIDA" +
				"	JOIN PPG_AVALIACAO.DILIGENCIA dil ON preench.ID_FICHA_AVALIACAO_PREENCHIDA = dil.ID_FICHA_AVALIACAO_PREENCHIDA ";
		sql += " WHERE  preench.ID_FICHA_AVALIACAO_PREENCHIDA = :idFichaPreenc " +
				"	AND etapa.id_tp_etapa = :idTipoEtapa " +
				"	AND etapa.ID_TP_ETAPA = dil.ID_TP_ETAPA" +
				"	AND (dil.DH_CADASTRO BETWEEN clientela.DH_INICIO_CONTEXTO AND clientela.DH_FIM_CONTEXTO) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idFichaPreenc", fichaPreenc);
		q.setParameter("idTipoEtapa", tipoEtapa);
		
		aplicaValoresCoordenador(q);
		aplicaValoresAdjunto(q);
		aplicaValoresAdjuntoProf(q);
		
		List<Object[]> lista = q.getResultList();
		
		Map<Long, List<ContextoRelacionamento>> resultado = new HashMap<Long, List<ContextoRelacionamento>>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			ContextoRelacionamento contRel = new ContextoRelacionamento();
			ContextoAvaliacao contexto = new ContextoAvaliacao();
			RelacionamentoPessoa rel = new RelacionamentoPessoa();
			rel.setSubPapel(new PapelPessoa());
			rel.getSubPapel().setPessoa(new PessoaFisica());
			rel.setSuperPapel(new PapelPessoa());
			rel.getSuperPapel().setPessoa(new InstituicaoEnsino());
			
			contRel.setId(((BigDecimal) obj[i++]).longValue());
			contexto.setId(((BigDecimal) obj[i++]).longValue());
			rel.setId(((BigDecimal) obj[i++]).longValue());
			rel.getSubPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rel.getSubPapel().getPessoa().setNmPessoa((String) obj[i++]);
			rel.getSuperPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rel.getSuperPapel().getPessoa().setNmPessoa((String) obj[i++]);
			
			Long diligencia = ((BigDecimal) obj[i++]).longValue();
			
			contRel.setCoordenadorArea(parseBoolean(obj[i++]));
			contRel.setCoordenadorAdjunto(parseBoolean(obj[i++]));
			contRel.setCoordenadorAdjuntoProfissional(parseBoolean(obj[i++]));
			contRel.setRelacionamento(rel);
			contRel.setContextoAvaliacao(contexto);
			
			if (!resultado.containsKey(diligencia))
				resultado.put(diligencia, new ArrayList<ContextoRelacionamento>());
			
			if (!resultado.get(diligencia).contains(contRel))
				resultado.get(diligencia).add(contRel);
		}
		
		return resultado;
	}
	
	/**
	 * Responsável por recuperar os {@link Consultor} de mudança de área
	 * 
	 * @param fichaPreenc
	 * @return
	 */
	public Map<Long, List<ContextoRelacionamento>> findConsultoresMudancaArea(Long fichaPreenc){
		String sql = "SELECT contRel.id_contexto_relacionamento," +
				"			 clientela.ID_CONTEXTO_AVALIACAO, "
				+ "			 rel.ID_RELACIONAMENTO, "
				+ "			 pessoa.ID_PESSOA AS idPessoa, "
				+ "			 pessoa.NM_PESSOA AS nmPessoa, "
				+ "			 pessoaIes.ID_PESSOA AS idIes, "
				+ "			 pessoaIes.NM_PESSOA AS nmIes, "
				+ "			 mudancaArea.ID_PROP_MUDANCA_AREA, "
				+ "		   "+PROJECAO_COMUM_COORDENADOR+","
				+ "		   "+PROJECAO_COMUM_ADJUNTO+","
				+ "		   "+PROJECAO_COMUM_ADJUNTO_PROF;
		sql += FROM_COMUM_CONSULTORES;
		sql += JOIN_COMUM_COORDENACAO;
		sql += JOIN_COMUM_ADJUNTO;
		sql += JOIN_COMUM_ADJ_PROF;
		sql +=  "	JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA entidade ON entidade.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO" +
				"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProp ON fichaProp.ID_PROP_PROGRAMA = entidade.ID_PROP_PROGRAMA" +
				"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preench ON preench.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProp.ID_FICHA_AVALIACAO_PREENCHIDA" +
				"	JOIN PPG_AVALIACAO.PROP_MUDANCA_AREA mudancaArea ON preench.ID_FICHA_AVALIACAO_PREENCHIDA = mudancaArea.ID_FICHA_AVALIACAO_PREENCHIDA " +
				"		AND mudancaArea.ID_PROP_PROGRAMA = entidade.ID_PROP_PROGRAMA";
		sql += " WHERE  preench.ID_FICHA_AVALIACAO_PREENCHIDA = :idFichaPreenc " +
				"	AND etapa.id_tp_etapa = :idTipoEtapa " +
				"	AND etapa.ID_TP_ETAPA = mudancaArea.ID_TP_ETAPA" +
				"	AND (mudancaArea.DH_CADASTRO BETWEEN clientela.DH_INICIO_CONTEXTO AND clientela.DH_FIM_CONTEXTO) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idFichaPreenc", fichaPreenc);
		q.setParameter("idTipoEtapa", TipoEtapa.AVALIACAO);
		aplicaValoresCoordenador(q);
		aplicaValoresAdjunto(q);
		aplicaValoresAdjuntoProf(q);
		
		List<Object[]> lista = q.getResultList();
		
		Map<Long, List<ContextoRelacionamento>> resultado = new HashMap<Long, List<ContextoRelacionamento>>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			ContextoRelacionamento contRel = new ContextoRelacionamento();
			ContextoAvaliacao contexto = new ContextoAvaliacao();
			RelacionamentoPessoa rel = new RelacionamentoPessoa();
			rel.setSubPapel(new PapelPessoa());
			rel.getSubPapel().setPessoa(new PessoaFisica());
			rel.setSuperPapel(new PapelPessoa());
			rel.getSuperPapel().setPessoa(new InstituicaoEnsino());
			
			contRel.setId(((BigDecimal) obj[i++]).longValue());
			contexto.setId(((BigDecimal) obj[i++]).longValue());
			rel.setId(((BigDecimal) obj[i++]).longValue());
			rel.getSubPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rel.getSubPapel().getPessoa().setNmPessoa((String) obj[i++]);
			rel.getSuperPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rel.getSuperPapel().getPessoa().setNmPessoa((String) obj[i++]);
			
			Long mudancaArea = ((BigDecimal) obj[i++]).longValue();
			
			contRel.setCoordenadorArea(parseBoolean(obj[i++]));
			contRel.setCoordenadorAdjunto(parseBoolean(obj[i++]));
			contRel.setCoordenadorAdjuntoProfissional(parseBoolean(obj[i++]));
			contRel.setRelacionamento(rel);
			contRel.setContextoAvaliacao(contexto);
			
			if (!resultado.containsKey(mudancaArea))
				resultado.put(mudancaArea, new ArrayList<ContextoRelacionamento>());
			
			if (!resultado.get(mudancaArea).contains(contRel))
				resultado.get(mudancaArea).add(contRel);
		}
		
		return resultado;
	}
	
	/**
	 * Método responsável por recuperar os consultores de {@link AreaAvaliacao} que participaram da comissão da avaliação de APCN
	 * 
	 * @param fichaPreenc
	 * @return
	 */
	public List<ContextoRelacionamento> findConsultoresAvaliacaoAPCN(long fichaPreenc){
		return findConsultoresAPCN(fichaPreenc, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE, TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO);
	}
	
	public Map<FichaAvaliacaoPreenchida,List<ContextoRelacionamento>> findConsultoresAvaliacaoAPCN(List<Long> fichaPreenc){
		return findConsultoresAPCN(fichaPreenc, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE, TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO);
	}
	
	private List<ContextoRelacionamento> findConsultoresAPCN(Long fichaPreenc, long idTipoEtapa, long idSubTpEtapa, long situacao){
		String sql = "SELECT contRel.id_contexto_relacionamento," +
				"			 clientela.ID_CONTEXTO_AVALIACAO, "
				+ "			 rel.ID_RELACIONAMENTO, "
				+ "			 pessoa.ID_PESSOA AS idPessoa, "
				+ "			 pessoa.NM_PESSOA AS nmPessoa, "
				+ "			 pessoaIes.ID_PESSOA AS idIes, "
				+ "			 pessoaIes.NM_PESSOA AS nmIes, "
				+ "		   "+PROJECAO_COMUM_COORDENADOR+","
				+ "		   "+PROJECAO_COMUM_ADJUNTO+","
				+ "		   "+PROJECAO_COMUM_ADJUNTO_PROF;
		sql += FROM_COMUM_CONSULTORES;
		sql += JOIN_COMUM_COORDENACAO;
		sql += JOIN_COMUM_ADJUNTO;
		sql += JOIN_COMUM_ADJ_PROF;
		sql +=  "	JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA entidade ON entidade.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO" +
				"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProp ON fichaProp.ID_PROP_PROGRAMA = entidade.ID_PROP_PROGRAMA" +
				"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preench ON preench.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProp.ID_FICHA_AVALIACAO_PREENCHIDA" +
				"	JOIN (SELECT MAX(situacao.DH_CADASTRO) AS DH_CADASTRO, situacao.ID_PROP_PROGRAMA " +
				"		  FROM PPG_PCN.PROP_SITUACAO situacao " +
				"		  WHERE situacao.ID_PROP_TP_SITUACAO = :homologadoCoordArea " +
				"		  GROUP BY situacao.ID_PROP_PROGRAMA) sit ON sit.ID_PROP_PROGRAMA = entidade.ID_PROP_PROGRAMA ";
		sql += " WHERE preench.ID_FICHA_AVALIACAO_PREENCHIDA = :idFichaPreenc "
			+ "		AND etapa.id_tp_etapa = :idTipoEtapa "
			+ "		AND etapa.ID_SUBTP_ETAPA = :idSubTpEtapa "
			+ "		AND (sit.DH_CADASTRO BETWEEN clientela.DH_INICIO_CONTEXTO AND clientela.DH_FIM_CONTEXTO) ";

		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idFichaPreenc", fichaPreenc);
		q.setParameter("idTipoEtapa", idTipoEtapa);
		q.setParameter("idSubTpEtapa", idSubTpEtapa);
		q.setParameter("homologadoCoordArea", situacao);
		
		aplicaValoresCoordenador(q);
		aplicaValoresAdjunto(q);
		aplicaValoresAdjuntoProf(q);
		
		List<Object[]> lista = q.getResultList();
		
		List<ContextoRelacionamento> resultado = new ArrayList<ContextoRelacionamento>();
				
		for (Object[] obj : lista){
			
			int i = 0;
			
			ContextoRelacionamento contRel = new ContextoRelacionamento();
			ContextoAvaliacao contexto = new ContextoAvaliacao();
			RelacionamentoPessoa rel = new RelacionamentoPessoa();
			rel.setSubPapel(new PapelPessoa());
			rel.getSubPapel().setPessoa(new PessoaFisica());
			rel.setSuperPapel(new PapelPessoa());
			rel.getSuperPapel().setPessoa(new InstituicaoEnsino());
			
			contRel.setId(((BigDecimal) obj[i++]).longValue());
			contexto.setId(((BigDecimal) obj[i++]).longValue());
			rel.setId(((BigDecimal) obj[i++]).longValue());
			rel.getSubPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rel.getSubPapel().getPessoa().setNmPessoa((String) obj[i++]);
			rel.getSuperPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rel.getSuperPapel().getPessoa().setNmPessoa((String) obj[i++]);
			
			contRel.setCoordenadorArea(parseBoolean(obj[i++]));
			contRel.setCoordenadorAdjunto(parseBoolean(obj[i++]));
			contRel.setCoordenadorAdjuntoProfissional(parseBoolean(obj[i++]));
			
			contRel.setRelacionamento(rel);
			contRel.setContextoAvaliacao(contexto);
			
			if (!resultado.contains(contRel))
				resultado.add(contRel);
		}
		return resultado;
	}
	
	private Map<FichaAvaliacaoPreenchida,List<ContextoRelacionamento>> findConsultoresAPCN(List<Long> fichaPreenc, long idTipoEtapa, long idSubTpEtapa, long situacao){
		String sql = "SELECT preench.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				"			 contRel.id_contexto_relacionamento," +
				"			 clientela.ID_CONTEXTO_AVALIACAO, "
				+ "			 rel.ID_RELACIONAMENTO, "
				+ "			 pessoa.ID_PESSOA AS idPessoa, "
				+ "			 pessoa.NM_PESSOA AS nmPessoa, "
				+ "			 pessoaIes.ID_PESSOA AS idIes, "
				+ "			 pessoaIes.NM_PESSOA AS nmIes, "
				+ "		   "+PROJECAO_COMUM_COORDENADOR+","
				+ "		   "+PROJECAO_COMUM_ADJUNTO+","
				+ "		   "+PROJECAO_COMUM_ADJUNTO_PROF;
		sql += FROM_COMUM_CONSULTORES;
		sql += JOIN_COMUM_COORDENACAO;
		sql += JOIN_COMUM_ADJUNTO;
		sql += JOIN_COMUM_ADJ_PROF;
		sql +=  "	JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA entidade ON entidade.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO" +
				"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProp ON fichaProp.ID_PROP_PROGRAMA = entidade.ID_PROP_PROGRAMA" +
				"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preench ON preench.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProp.ID_FICHA_AVALIACAO_PREENCHIDA" +
				"	JOIN (SELECT MAX(situacao.DH_CADASTRO) AS DH_CADASTRO, situacao.ID_PROP_PROGRAMA " +
				"		  FROM PPG_PCN.PROP_SITUACAO situacao " +
				"		  WHERE situacao.ID_PROP_TP_SITUACAO = :homologadoCoordArea " +
				"		  GROUP BY situacao.ID_PROP_PROGRAMA) sit ON sit.ID_PROP_PROGRAMA = entidade.ID_PROP_PROGRAMA ";
		sql += " WHERE "+SQLUtil.gerarStringIn("preench.ID_FICHA_AVALIACAO_PREENCHIDA", fichaPreenc)
			+ "		AND etapa.id_tp_etapa = :idTipoEtapa "
			+ "		AND etapa.ID_SUBTP_ETAPA = :idSubTpEtapa "
			+ "		AND (sit.DH_CADASTRO BETWEEN clientela.DH_INICIO_CONTEXTO AND clientela.DH_FIM_CONTEXTO) ";

		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idTipoEtapa", idTipoEtapa);
		q.setParameter("idSubTpEtapa", idSubTpEtapa);
		q.setParameter("homologadoCoordArea", situacao);
		
		aplicaValoresCoordenador(q);
		aplicaValoresAdjunto(q);
		aplicaValoresAdjuntoProf(q);
		
		List<Object[]> lista = q.getResultList();
		
		Map<FichaAvaliacaoPreenchida,List<ContextoRelacionamento>> resultado = new HashMap<FichaAvaliacaoPreenchida,List<ContextoRelacionamento>>();
				
		for (Object[] obj : lista){
			
			int i = 0;
			
			FichaAvaliacaoPreenchida preenchimento = new FichaAvaliacaoPreenchida();
			preenchimento.setId(parseLong(obj[i++]));
			
			if (!resultado.containsKey(preenchimento))
				resultado.put(preenchimento, new ArrayList<ContextoRelacionamento>());
			
			ContextoRelacionamento contRel = new ContextoRelacionamento();
			ContextoAvaliacao contexto = new ContextoAvaliacao();
			RelacionamentoPessoa rel = new RelacionamentoPessoa();
			rel.setSubPapel(new PapelPessoa());
			rel.getSubPapel().setPessoa(new PessoaFisica());
			rel.setSuperPapel(new PapelPessoa());
			rel.getSuperPapel().setPessoa(new InstituicaoEnsino());
			
			contRel.setId(((BigDecimal) obj[i++]).longValue());
			contexto.setId(((BigDecimal) obj[i++]).longValue());
			rel.setId(((BigDecimal) obj[i++]).longValue());
			rel.getSubPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rel.getSubPapel().getPessoa().setNmPessoa((String) obj[i++]);
			rel.getSuperPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rel.getSuperPapel().getPessoa().setNmPessoa((String) obj[i++]);
			
			contRel.setCoordenadorArea(parseBoolean(obj[i++]));
			contRel.setCoordenadorAdjunto(parseBoolean(obj[i++]));
			contRel.setCoordenadorAdjuntoProfissional(parseBoolean(obj[i++]));
			
			contRel.setRelacionamento(rel);
			contRel.setContextoAvaliacao(contexto);
			
			if (!resultado.get(preenchimento).contains(contRel))
				resultado.get(preenchimento).add(contRel);
		}
		return resultado;
	}
	
	/**
	 * Método responsável por recuperar os consultores de {@link AreaAvaliacao} que participaram das comissões de avaliação 
	 * e reconsideração de programa
	 * 
	 * @param fichaPreenc
	 * @return
	 */
	private List<ContextoRelacionamento> findConsultoresPrograma(long fichaPreenc, long tipoEtapa, long subTpEtapa, long tpSituacao){
		String sql = "SELECT contRel.id_contexto_relacionamento," +
				"			 clientela.ID_CONTEXTO_AVALIACAO, "
				+ "			 rel.ID_RELACIONAMENTO, "
				+ "			 pessoa.ID_PESSOA AS idPessoa, "
				+ "			 pessoa.NM_PESSOA AS nmPessoa, "
				+ "			 pessoaIes.ID_PESSOA AS idIes,"
				+ "			 pessoaIes.NM_PESSOA AS nmIes, "
				+ "		   "+PROJECAO_COMUM_COORDENADOR+","
				+ "		   "+PROJECAO_COMUM_ADJUNTO+","
				+ "		   "+PROJECAO_COMUM_ADJUNTO_PROF;
		sql += FROM_COMUM_CONSULTORES;
		sql += JOIN_COMUM_COORDENACAO;
		sql += JOIN_COMUM_ADJUNTO;
		sql += JOIN_COMUM_ADJ_PROF;
		sql +=  "	JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROGRAMA entidade ON entidade.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO" +
				" JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma ON fichaPrograma.ID_PROGRAMA = entidade.ID_PROGRAMA" +
				" JOIN ppg_avaliacao.ficha_avaliacao_preenchida fap ON fap.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA " +
				" JOIN ppg_avaliacao.ficha_avaliacao ficha ON ficha.ID_FICHA_AVALIACAO = fap.ID_FICHA_AVALIACAO " +
				" AND clientela.id_etapa_avaliacao = ficha.id_etapa_avaliacao ";
		sql += " WHERE fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA = :idFichaPreenc "
			+ "		AND etapa.id_tp_etapa = :idTipoEtapa "
			+ "		AND etapa.ID_SUBTP_ETAPA = :idSubTpEtapa "
			+ " ORDER BY coordenador_area desc, coordenador_adjunto desc, coordenador_prof desc, nmpessoa asc ";

		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idFichaPreenc", fichaPreenc);
		q.setParameter("idTipoEtapa", tipoEtapa);
		q.setParameter("idSubTpEtapa", subTpEtapa);
		aplicaValoresCoordenador(q);
		aplicaValoresAdjunto(q);
		aplicaValoresAdjuntoProf(q);
		
		List<Object[]> lista = q.getResultList();
		
		List<ContextoRelacionamento> resultado = new ArrayList<ContextoRelacionamento>();
				
		for (Object[] obj : lista){
			
			int i = 0;
			
			ContextoRelacionamento contRel = new ContextoRelacionamento();
			ContextoAvaliacao contexto = new ContextoAvaliacao();
			RelacionamentoPessoa rel = new RelacionamentoPessoa();
			rel.setSubPapel(new PapelPessoa());
			rel.getSubPapel().setPessoa(new PessoaFisica());
			rel.setSuperPapel(new PapelPessoa());
			rel.getSuperPapel().setPessoa(new InstituicaoEnsino());
			
			contRel.setId(((BigDecimal) obj[i++]).longValue());
			contexto.setId(((BigDecimal) obj[i++]).longValue());
			rel.setId(((BigDecimal) obj[i++]).longValue());
			rel.getSubPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rel.getSubPapel().getPessoa().setNmPessoa((String) obj[i++]);
			rel.getSuperPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rel.getSuperPapel().getPessoa().setNmPessoa((String) obj[i++]);
			
			contRel.setCoordenadorArea(parseBoolean(obj[i++]));
			contRel.setCoordenadorAdjunto(parseBoolean(obj[i++]));
			contRel.setCoordenadorAdjuntoProfissional(parseBoolean(obj[i++]));
			contRel.setRelacionamento(rel);
			contRel.setContextoAvaliacao(contexto);
			
			if (!resultado.contains(contRel))
				resultado.add(contRel);
		}
		return resultado;
	}
	
	private Map<FichaAvaliacaoPreenchida,List<ContextoRelacionamento>> findConsultoresPrograma(List<Long> fichaPreenc, long tipoEtapa, long subTpEtapa, long tpSituacao){
		String sql = "SELECT fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				"			 contRel.id_contexto_relacionamento," +
				"			 clientela.ID_CONTEXTO_AVALIACAO, "
				+ "			 rel.ID_RELACIONAMENTO, "
				+ "			 pessoa.ID_PESSOA AS idPessoa, "
				+ "			 pessoa.NM_PESSOA AS nmPessoa, "
				+ "			 pessoaIes.ID_PESSOA AS idIes,"
				+ "			 pessoaIes.NM_PESSOA AS nmIes, "
				+ "		   "+PROJECAO_COMUM_COORDENADOR+","
				+ "		   "+PROJECAO_COMUM_ADJUNTO+","
				+ "		   "+PROJECAO_COMUM_ADJUNTO_PROF;
		sql += FROM_COMUM_CONSULTORES;
		sql += JOIN_COMUM_COORDENACAO;
		sql += JOIN_COMUM_ADJUNTO;
		sql += JOIN_COMUM_ADJ_PROF;
		sql +=  "	JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROGRAMA entidade ON entidade.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO" +
				" JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma ON fichaPrograma.ID_PROGRAMA = entidade.ID_PROGRAMA" +
				" JOIN ppg_avaliacao.ficha_avaliacao_preenchida fap ON fap.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA " +
				" JOIN ppg_avaliacao.ficha_avaliacao ficha ON ficha.ID_FICHA_AVALIACAO = fap.ID_FICHA_AVALIACAO " +
				" AND clientela.id_etapa_avaliacao = ficha.id_etapa_avaliacao ";
		sql += " WHERE "+SQLUtil.gerarStringIn("fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA", fichaPreenc)
			+ "		AND etapa.id_tp_etapa = :idTipoEtapa "
			+ "		AND etapa.ID_SUBTP_ETAPA = :idSubTpEtapa ";

		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idTipoEtapa", tipoEtapa);
		q.setParameter("idSubTpEtapa", subTpEtapa);
		aplicaValoresCoordenador(q);
		aplicaValoresAdjunto(q);
		aplicaValoresAdjuntoProf(q);
		
		List<Object[]> lista = q.getResultList();
		
		Map<FichaAvaliacaoPreenchida,List<ContextoRelacionamento>> resultado = new HashMap<FichaAvaliacaoPreenchida,List<ContextoRelacionamento>>();
				
		for (Object[] obj : lista){
			
			int i = 0;
			
			FichaAvaliacaoPreenchida preenchimento = new FichaAvaliacaoPreenchida();
			preenchimento.setId(parseLong(obj[i++]));
			
			if (!resultado.containsKey(preenchimento))
				resultado.put(preenchimento, new ArrayList<ContextoRelacionamento>());
			
			ContextoRelacionamento contRel = new ContextoRelacionamento();
			ContextoAvaliacao contexto = new ContextoAvaliacao();
			RelacionamentoPessoa rel = new RelacionamentoPessoa();
			rel.setSubPapel(new PapelPessoa());
			rel.getSubPapel().setPessoa(new PessoaFisica());
			rel.setSuperPapel(new PapelPessoa());
			rel.getSuperPapel().setPessoa(new InstituicaoEnsino());
			
			contRel.setId(((BigDecimal) obj[i++]).longValue());
			contexto.setId(((BigDecimal) obj[i++]).longValue());
			rel.setId(((BigDecimal) obj[i++]).longValue());
			rel.getSubPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rel.getSubPapel().getPessoa().setNmPessoa((String) obj[i++]);
			rel.getSuperPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rel.getSuperPapel().getPessoa().setNmPessoa((String) obj[i++]);
			
			contRel.setCoordenadorArea(parseBoolean(obj[i++]));
			contRel.setCoordenadorAdjunto(parseBoolean(obj[i++]));
			contRel.setCoordenadorAdjuntoProfissional(parseBoolean(obj[i++]));
			contRel.setRelacionamento(rel);
			contRel.setContextoAvaliacao(contexto);
			
			if (!resultado.get(preenchimento).contains(contRel))
				resultado.get(preenchimento).add(contRel);
		}
		return resultado;
	}
	
	/**
	 * Método responsável por recuperar os consultores de {@link AreaAvaliacao} que participaram das comissões de avaliação de programa
	 * 
	 * @param fichaPreenc
	 * @return
	 */
	public List<ContextoRelacionamento> findConsultoresAvaliacaoPrograma(long fichaPreenc){
		return findConsultoresPrograma(fichaPreenc, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE, 
				TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO);
	}
	
	public Map<FichaAvaliacaoPreenchida,List<ContextoRelacionamento>> findConsultoresAvaliacaoPrograma(List<Long> fichaPreenc){
		return findConsultoresPrograma(fichaPreenc, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE, 
				TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO);
	}
	
	/**
	 * Método responsável por recuperar os consultores de {@link AreaAvaliacao} que participaram das comissões de reconsideração de programa
	 * 
	 * @param fichaPreenc
	 * @return
	 */
	public List<ContextoRelacionamento> findConsultoresReconsideracaoPrograma(long fichaPreenc){
		return findConsultoresPrograma(fichaPreenc, TipoEtapa.RECONSIDERACAO, SubtipoEtapa.RECONSIDERACAO,
				TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO_RECONSIDERACAO);
	}
	
	public Map<FichaAvaliacaoPreenchida,List<ContextoRelacionamento>> findConsultoresReconsideracaoPrograma(List<Long> fichaPreenc){
		return findConsultoresPrograma(fichaPreenc, TipoEtapa.RECONSIDERACAO, SubtipoEtapa.RECONSIDERACAO,
				TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO_RECONSIDERACAO);
	}
	
	/**
	 * Método responsável por recuperar os consultor que participaram da comissão de reconsideração da área de avaliação no APCN
	 * 
	 * @param fichaPreenc
	 * @return
	 */
	public List<ContextoRelacionamento> findConsultoresReconsideracaoAPCN(Long fichaPreenc){
		return findConsultoresAPCN(fichaPreenc, TipoEtapa.RECONSIDERACAO, SubtipoEtapa.RECONSIDERACAO, TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_AREA);
	}
	
	public Map<FichaAvaliacaoPreenchida,List<ContextoRelacionamento>> findConsultoresReconsideracaoAPCN(List<Long> fichaPreenc){
		return findConsultoresAPCN(fichaPreenc, TipoEtapa.RECONSIDERACAO, SubtipoEtapa.RECONSIDERACAO, TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_AREA);
	}
	
	/**
	 * Método responsável por recuperar os consultores de {@link AreaAvaliacao} que participaram das comissões de avaliação 
	 * e reconsideração de projetos minter/dinter
	 * 
	 * @param fichaPreenc
	 * @return
	 */
	private List<ContextoRelacionamento> findConsultoresMinterDinter(long fichaPreenc, long tipoEtapa, long subTpEtapa, long tpSituacao){
		String sql = "SELECT contRel.id_contexto_relacionamento," +
				"			 clientela.ID_CONTEXTO_AVALIACAO, "
				+ "			 rel.ID_RELACIONAMENTO, "
				+ "			 pessoa.ID_PESSOA AS idPessoa, "
				+ "			 pessoa.NM_PESSOA AS nmPessoa, "
				+ "			 pessoaIes.ID_PESSOA AS idIes,"
				+ "			 pessoaIes.NM_PESSOA AS nmIes, "
				+ "		   "+PROJECAO_COMUM_COORDENADOR+","
				+ "		   "+PROJECAO_COMUM_ADJUNTO+","
				+ "		   "+PROJECAO_COMUM_ADJUNTO_PROF;
		sql += FROM_COMUM_CONSULTORES;
		sql += JOIN_COMUM_COORDENACAO;
		sql += JOIN_COMUM_ADJUNTO;
		sql += JOIN_COMUM_ADJ_PROF;
		sql +=  "	JOIN PPG_MINTER_DINTER.ENTIDADE_AVAL_MINTER_DINTER entidade ON entidade.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO" +
				"	JOIN PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProjeto ON fichaProjeto.ID_PROPOSTA_MINTER_DINTER = entidade.ID_PROPOSTA_MINTER_DINTER" +
				"	JOIN (" +
				"		SELECT projeto.ID_PROPOSTA_MINTER_DINTER, MAX(situacao.DH_CADASTRO) AS DH_CADASTRO " +
				"		FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto" +
				"			JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao ON situacao.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER" +
				"		WHERE situacao.ID_PROP_TP_SITUACAO = :homologadoCoordArea" +
				"		GROUP BY projeto.ID_PROPOSTA_MINTER_DINTER" +
				"		) situacaoClientela ON situacaoClientela.ID_PROPOSTA_MINTER_DINTER = fichaProjeto.ID_PROPOSTA_MINTER_DINTER ";
		sql += " WHERE fichaProjeto.ID_FICHA_AVALIACAO_PREENCHIDA = :idFichaPreenc "
			+ "		AND etapa.id_tp_etapa = :idTipoEtapa "
			+ "		AND etapa.ID_SUBTP_ETAPA = :idSubTpEtapa "
			+ "		AND (situacaoClientela.DH_CADASTRO BETWEEN clientela.DH_INICIO_CONTEXTO AND clientela.DH_FIM_CONTEXTO) ";

		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idFichaPreenc", fichaPreenc);
		q.setParameter("idTipoEtapa", tipoEtapa);
		q.setParameter("idSubTpEtapa", subTpEtapa);
		q.setParameter("homologadoCoordArea", tpSituacao);
		aplicaValoresCoordenador(q);
		aplicaValoresAdjunto(q);
		aplicaValoresAdjuntoProf(q);
		
		List<Object[]> lista = q.getResultList();
		
		List<ContextoRelacionamento> resultado = new ArrayList<ContextoRelacionamento>();
				
		for (Object[] obj : lista){
			
			int i = 0;
			
			ContextoRelacionamento contRel = new ContextoRelacionamento();
			ContextoAvaliacao contexto = new ContextoAvaliacao();
			RelacionamentoPessoa rel = new RelacionamentoPessoa();
			rel.setSubPapel(new PapelPessoa());
			rel.getSubPapel().setPessoa(new PessoaFisica());
			rel.setSuperPapel(new PapelPessoa());
			rel.getSuperPapel().setPessoa(new InstituicaoEnsino());
			
			contRel.setId(((BigDecimal) obj[i++]).longValue());
			contexto.setId(((BigDecimal) obj[i++]).longValue());
			rel.setId(((BigDecimal) obj[i++]).longValue());
			rel.getSubPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rel.getSubPapel().getPessoa().setNmPessoa((String) obj[i++]);
			rel.getSuperPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rel.getSuperPapel().getPessoa().setNmPessoa((String) obj[i++]);
			
			contRel.setCoordenadorArea(parseBoolean(obj[i++]));
			contRel.setCoordenadorAdjunto(parseBoolean(obj[i++]));
			contRel.setCoordenadorAdjuntoProfissional(parseBoolean(obj[i++]));
			contRel.setRelacionamento(rel);
			contRel.setContextoAvaliacao(contexto);
			
			if (!resultado.contains(contRel))
				resultado.add(contRel);
		}
		return resultado;
	}
	
	private Map<FichaAvaliacaoPreenchida, List<ContextoRelacionamento>> findConsultoresMinterDinter(List<Long> fichaPreenc, long tipoEtapa, long subTpEtapa, long tpSituacao){
		String sql = "SELECT fichaProjeto.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				"			 contRel.id_contexto_relacionamento," +
				"			 clientela.ID_CONTEXTO_AVALIACAO, "
				+ "			 rel.ID_RELACIONAMENTO, "
				+ "			 pessoa.ID_PESSOA AS idPessoa, "
				+ "			 pessoa.NM_PESSOA AS nmPessoa, "
				+ "			 pessoaIes.ID_PESSOA AS idIes,"
				+ "			 pessoaIes.NM_PESSOA AS nmIes, "
				+ "		   "+PROJECAO_COMUM_COORDENADOR+","
				+ "		   "+PROJECAO_COMUM_ADJUNTO+","
				+ "		   "+PROJECAO_COMUM_ADJUNTO_PROF;
		sql += FROM_COMUM_CONSULTORES;
		sql += JOIN_COMUM_COORDENACAO;
		sql += JOIN_COMUM_ADJUNTO;
		sql += JOIN_COMUM_ADJ_PROF;
		sql +=  "	JOIN PPG_MINTER_DINTER.ENTIDADE_AVAL_MINTER_DINTER entidade ON entidade.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO" +
				"	JOIN PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProjeto ON fichaProjeto.ID_PROPOSTA_MINTER_DINTER = entidade.ID_PROPOSTA_MINTER_DINTER" +
				"	JOIN (" +
				"		SELECT projeto.ID_PROPOSTA_MINTER_DINTER, MAX(situacao.DH_CADASTRO) AS DH_CADASTRO " +
				"		FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER projeto" +
				"			JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao ON situacao.ID_PROPOSTA_MINTER_DINTER = projeto.ID_PROPOSTA_MINTER_DINTER" +
				"		WHERE situacao.ID_PROP_TP_SITUACAO = :homologadoCoordArea" +
				"		GROUP BY projeto.ID_PROPOSTA_MINTER_DINTER" +
				"		) situacaoClientela ON situacaoClientela.ID_PROPOSTA_MINTER_DINTER = fichaProjeto.ID_PROPOSTA_MINTER_DINTER ";
		sql += " WHERE "+SQLUtil.gerarStringIn("fichaProjeto.ID_FICHA_AVALIACAO_PREENCHIDA", fichaPreenc)
			+ "		AND etapa.id_tp_etapa = :idTipoEtapa "
			+ "		AND etapa.ID_SUBTP_ETAPA = :idSubTpEtapa "
			+ "		AND (situacaoClientela.DH_CADASTRO BETWEEN clientela.DH_INICIO_CONTEXTO AND clientela.DH_FIM_CONTEXTO) ";

		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idTipoEtapa", tipoEtapa);
		q.setParameter("idSubTpEtapa", subTpEtapa);
		q.setParameter("homologadoCoordArea", tpSituacao);
		aplicaValoresCoordenador(q);
		aplicaValoresAdjunto(q);
		aplicaValoresAdjuntoProf(q);
		
		List<Object[]> lista = q.getResultList();
		
		Map<FichaAvaliacaoPreenchida, List<ContextoRelacionamento>> resultado = new HashMap<FichaAvaliacaoPreenchida, List<ContextoRelacionamento>>();
				
		for (Object[] obj : lista){
			
			int i = 0;
			
			FichaAvaliacaoPreenchida preenchimento = new FichaAvaliacaoPreenchida();
			preenchimento.setId(parseLong(obj[i++]));
			
			if (!resultado.containsKey(preenchimento))
				resultado.put(preenchimento, new ArrayList<ContextoRelacionamento>());
			
			ContextoRelacionamento contRel = new ContextoRelacionamento();
			ContextoAvaliacao contexto = new ContextoAvaliacao();
			RelacionamentoPessoa rel = new RelacionamentoPessoa();
			rel.setSubPapel(new PapelPessoa());
			rel.getSubPapel().setPessoa(new PessoaFisica());
			rel.setSuperPapel(new PapelPessoa());
			rel.getSuperPapel().setPessoa(new InstituicaoEnsino());
			
			contRel.setId(((BigDecimal) obj[i++]).longValue());
			contexto.setId(((BigDecimal) obj[i++]).longValue());
			rel.setId(((BigDecimal) obj[i++]).longValue());
			rel.getSubPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rel.getSubPapel().getPessoa().setNmPessoa((String) obj[i++]);
			rel.getSuperPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rel.getSuperPapel().getPessoa().setNmPessoa((String) obj[i++]);
			
			contRel.setCoordenadorArea(parseBoolean(obj[i++]));
			contRel.setCoordenadorAdjunto(parseBoolean(obj[i++]));
			contRel.setCoordenadorAdjuntoProfissional(parseBoolean(obj[i++]));
			contRel.setRelacionamento(rel);
			contRel.setContextoAvaliacao(contexto);
			
			if (!resultado.get(preenchimento).contains(contRel))
				resultado.get(preenchimento).add(contRel);
		}
		return resultado;
	}
	
	/**
	 * Método responsável por recuperar os consultores de {@link AreaAvaliacao} que participaram das comissões de avaliação de projeto minter/dinter
	 * 
	 * @param fichaPreenc
	 * @return
	 */
	public List<ContextoRelacionamento> findConsultoresAvaliacaoMinterDinter(long fichaPreenc){
		return findConsultoresMinterDinter(fichaPreenc, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE, 
				TipoSituacaoProjeto.ANALISADA_AREA_AVALIACAO);
	}
	
	public Map<FichaAvaliacaoPreenchida, List<ContextoRelacionamento>> findConsultoresAvaliacaoMinterDinter(List<Long> fichaPreenc){
		return findConsultoresMinterDinter(fichaPreenc, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE, 
				TipoSituacaoProjeto.ANALISADA_AREA_AVALIACAO);
	}
	
	/**
	 * Método responsável por recuperar os consultores de {@link AreaAvaliacao} que participaram das comissões de reconsideração de projeto minter/dinter
	 * 
	 * @param fichaPreenc
	 * @return
	 */
	public List<ContextoRelacionamento> findConsultoresReconsideracaoMinterDinter(long fichaPreenc){
		return findConsultoresMinterDinter(fichaPreenc, TipoEtapa.RECONSIDERACAO, SubtipoEtapa.RECONSIDERACAO,
				TipoSituacaoProjeto.PENDENTE_AVALIACAO_RECONSIDERACAO);
	}
	
	public Map<FichaAvaliacaoPreenchida, List<ContextoRelacionamento>> findConsultoresReconsideracaoMinterDinter(List<Long> fichaPreenc){
		return findConsultoresMinterDinter(fichaPreenc, TipoEtapa.RECONSIDERACAO, SubtipoEtapa.RECONSIDERACAO,
				TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_AREA);
	}
	/**
	 * Busca o {@link RelacionamentoPessoa} pelo contexto de avaliação
	 * 
	 * @param idContextoAvaliacao
	 * @return
	 */
	public List<RelacionamentoPessoa> findRelacionamentoPessoaByContextoAvaliacao(long idContextoAvaliacao){
		
		String hql = " SELECT DISTINCT relacionamento " +
					" FROM ContextoRelacionamento cr" +
					" JOIN cr.relacionamento relacionamento " +
					" WHERE cr.contextoAvaliacao.id = :idContextoAvaliacao ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idContextoAvaliacao", idContextoAvaliacao);
		
		@SuppressWarnings("unchecked")
		List<RelacionamentoPessoa> retorno = q.getResultList();
		
		return retorno;
	}

	/**
	 * Responsável por recuperar um {@link Consultor} de determinado tipo de etapa paraa o modulo do CTC
	 * 
	 * @param idPessoa
	 * @param etapasAvaliacao2
	 * @return
	 */
	public RelacionamentoPessoa findConsultorCTCReconsideracao(long idPessoa, long[] etapasAvaliacao2){
		
		String hql = "SELECT DISTINCT relContexto.relacionamento " +
				"FROM ContextoRelacionamento relContexto " +
				" JOIN relContexto.relacionamento rel " +
				" JOIN rel.relacionamentosOcorrencia relOcor " +
				" WHERE rel.subPapel.pessoa.id = :idPessoa " +
				" AND relOcor.dtFimRelacionamento IS NULL OR relOcor.dtFimRelacionamento >= :hoje "+
				" AND relContexto.contextoAvaliacao.dataFinal >= :hoje ";
				
		
		if(ValidatorUtil.isNotEmpty(etapasAvaliacao2))
			hql += "AND relContexto.contextoAvaliacao.etapaAvaliacao.tipoEtapa.id IN "+SQLUtil.gerarStringIn(etapasAvaliacao2);
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("hoje", new Date());
		
		@SuppressWarnings("unchecked")
		List<RelacionamentoPessoa> lista = q.getResultList();
		
		if(lista != null && lista.size() > 0)
			return lista.get(0);
		
		return null;
	}
	
}