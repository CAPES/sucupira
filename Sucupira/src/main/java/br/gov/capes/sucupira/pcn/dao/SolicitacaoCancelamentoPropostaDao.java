package br.gov.capes.sucupira.pcn.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dominio.HistoricoSolCancelamento;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.SolicitacaoCancelamentoProposta;
import br.gov.capes.sucupira.pcn.dominio.StatusSolicitacaoCancelamento;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.helper.PropostaProgramaHelper;

/**
 * Classe dao que centraliza as consultas relativas a entidade SolicitacaoCancelamentoProposta.
 * @author thiagoad
 *
 */
public class SolicitacaoCancelamentoPropostaDao extends GenericDao{
	
	/**
	 * Método que retorna se existe uma solicitação 
	 * @param idPropostaPrograma
	 * @return
	 */
	public boolean existeSolicitacaoCancelamentoByProposta(long idPropostaPrograma){
		
		String sql = " SELECT count(1) " +
					 "	FROM ppg_pcn.SOLICITACAO_CANCELAMENTO_PROP solicitacao " +
					 " JOIN ppg_pcn.HISTORICO_SOLICITACAO_CANC situacao ON situacao.ID_HISTORICO_SOLICITACAO_CANC = solicitacao.ID_SITUACAO_ATUAL_SOLICITACAO " +
					 " WHERE solicitacao.ID_PROPOSTA_PROGRAMA =  :idPropostaPrograma " +
					 " AND situacao.ST_SOLICITACAO = :idSituacao ";
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPropostaPrograma", idPropostaPrograma);
		q.setParameter("idSituacao", StatusSolicitacaoCancelamento.AGUARDANDO_HOMOLOGACAO);
		return ((BigDecimal)q.getSingleResult()).longValue() > 0;
	}

	/**
	 * Consulta geral de solicitações
	 */
	public List<SolicitacaoCancelamentoProposta> findSolicitacoesCancelamentoBySituacao(
			Long nrSolCancelamento,
			Long anSolCancelamento,
			Long nrProposta,
			Long anProposta,
			Long idIes,
			Long idPrograma,
			String nomePrograma,
			Long idAreaAvaliacao,
			Long idCalendario,
			Integer situacaoSolicitacao,
			Long idModalidade,
			Date inicioPeriodo,
			Date fimPeriodo,
			boolean considerarTodasSituacoes,
			PaginacaoListagem paginacao
			){
		
		boolean whereNrSolCancelamento = (nrSolCancelamento != null && nrSolCancelamento > 0 ? true : false);
		boolean whereAnSolCancelamento = (anSolCancelamento != null && anSolCancelamento > 0 ? true : false);
		boolean whereNrProposta = (nrProposta != null && nrProposta > 0 ? true : false);
		boolean whereAnProposta = (anProposta != null && anProposta > 0 ? true : false);
		boolean whereIes = (idIes != null && idIes > 0 ? true : false);
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereIdAreaAvaliacao = (idAreaAvaliacao != null && idAreaAvaliacao > 0 ? true : false);
		boolean whereIdCalendario = (idCalendario != null && idCalendario > 0 ? true : false);
		boolean whereSituacaoSolicitacao = (situacaoSolicitacao != null && situacaoSolicitacao > 0 ? true : false);
		boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);
		boolean wherePeriodo = (inicioPeriodo != null && fimPeriodo != null ? true : false);
		
		String select = "SELECT " +
				 " solicitacao.id_solicitacao_canc_prop, " +
				 " solicitacao.an_solicitacao as ano_sol, " +
				 " solicitacao.nr_solicitacao as num_sol, " +
				 " solicitacao.id_pessoa_fisica, " +
				 " solicitacao.dh_solicitacao, " +
				 " solicitacao.ds_solicitacao, " +
				 " solicitacao.dh_ultima_alteracao, " +
				 " solicitacao.ds_usuario_ultima_alteracao, " +
				 " propostaIes.id_prop_programa_ies, " +
				 " instituicao.id_instituicao_ensino, " +
				 " pessoaIes.nm_pessoa AS nmPessoaIes, " +
				 " instituicao.sg_instituicao_ensino, " +
				 " proposta.id_prop_programa, " +
				 " proposta.an_solicitacao, " +
				 " proposta.nr_solicitacao,    " +
				 " sit_atual.id_historico_solicitacao_canc, " +
				 " sit_atual.st_solicitacao, " +
				 " sit_atual.dh_situacao, "+
				 " sit_atual.ds_observacao, "+
				 " pessoa.id_pessoa,  " +
				 " pessoa.nm_pessoa,  " +
				 " modalidade.id_programa_modalidade, " +
				 " modalidade.nm_programa_modalidade,  " +
				 " prog.id_programa, " +
				 " prog.nm_programa AS nomePrograma," +
				 " prog.CD_PROGRAMA_PPG," +
				 " proposta.nm_programa, " +
				 " areaAvaliacao.id_area_avaliacao, " +
				 " areaAvaliacao.nm_area_avaliacao, " +
				 " situacao.id_prop_situacao,  " +
				 " tipoSit.id_prop_tp_situacao,  " +
				 " tipoSit.nm_prop_tp_situacao , " +
				 " proposta.id_calendario_evento ";
		String sql = " FROM ppg_pcn.prop_programa_ies propostaIes " +
				 " JOIN corporativo.instituicao_ensino instituicao ON propostaIes.id_instituicao_ensino = instituicao.id_instituicao_ensino " +
				 " JOIN corporativo.pessoa pessoaIes ON instituicao.id_instituicao_ensino = pessoaIes.id_pessoa " +
				 " JOIN ppg_pcn.prop_programa proposta ON propostaIes.id_prop_programa = proposta.id_prop_programa " +
				 " JOIN corporativo.pessoa pessoa ON proposta.id_pessoa_fisica_coordenador = pessoa.id_pessoa " +
				 " JOIN ppg_gestao.programa_modalidade modalidade ON proposta.id_programa_modalidade = modalidade.id_programa_modalidade " +
				 " JOIN ppg_pcn.prop_situacao situacao ON proposta.id_prop_situacao = situacao.id_prop_situacao " +
				 " JOIN ppg_pcn.prop_tp_situacao tipoSit ON situacao.id_prop_tp_situacao = tipoSit.id_prop_tp_situacao  " +
				 " JOIN ppg_pcn.SOLICITACAO_CANCELAMENTO_PROP solicitacao ON proposta.ID_PROP_PROGRAMA = solicitacao.ID_PROPOSTA_PROGRAMA " +
				 " JOIN ppg_pcn.HISTORICO_SOLICITACAO_CANC sit_atual ON sit_atual.ID_HISTORICO_SOLICITACAO_CANC = solicitacao.ID_SITUACAO_ATUAL_SOLICITACAO " +
				 " LEFT JOIN corporativo.area_avaliacao areaAvaliacao ON proposta.id_area_avaliacao = areaAvaliacao.id_area_avaliacao " +
				 " LEFT JOIN ppg_gestao.programa_ppg prog ON proposta.id_programa = prog.id_programa "+
				 " WHERE 1=1 " +
				 " AND propostaIes.in_ies_principal = 1 ";
		
		if (!considerarTodasSituacoes)
				 sql += " AND  " + SQLUtil.gerarStringIn("tipoSit.id_prop_tp_situacao", PropostaProgramaHelper.idsSitPropostasConsideradosParaCancelamento) + " ";
		
		if(whereNrSolCancelamento)
			sql += "AND solicitacao.nr_solicitacao = :nrSolCancelamento ";
		
		if(whereAnSolCancelamento)
			sql += "AND solicitacao.an_solicitacao = :anSolCancelamento ";

		if(whereNrProposta)
			sql += "AND proposta.nr_solicitacao = :nrProposta ";
		
		if(whereAnProposta)
			sql += "AND proposta.an_solicitacao = :anProposta ";
		
		if(whereIes)
			sql += " AND instituicao.id_instituicao_ensino = :idIes ";
		
		if(wherePrograma)
			sql += "AND (" +
					"	" + SQLUtil.gerarLikeSemAcentos("proposta.nm_programa", "'%' || :nomePrograma || '%'") + " " +
					"	OR " + SQLUtil.gerarLikeSemAcentos("prog.nm_programa", "'%' || :nomePrograma || '%'") + " " +
					") ";
		
		if(whereModalidade)
			sql += "AND modalidade.id_programa_modalidade = :idModalidade ";
		
		if(whereIdCalendario)
			sql += "AND proposta.id_calendario_evento = :idCalendario ";
		
		if(whereSituacaoSolicitacao)
			sql += "AND sit_atual.st_solicitacao = :situacaoSolicitacao ";
		
		if(whereIdAreaAvaliacao)
			sql += "AND areaAvaliacao.id_area_avaliacao = :idAreaAvaliacao ";
		
		if(wherePeriodo){
			sql += "AND TRUNC(solicitacao.dh_solicitacao) BETWEEN :inicioPeriodo AND :fimPeriodo ";
		} else if(inicioPeriodo != null){
			sql += "AND :inicioPeriodo <= TRUNC(solicitacao.dh_solicitacao) ";
		} else if(fimPeriodo !=null){
			sql += "AND TRUNC(solicitacao.dh_solicitacaoo) <= :fimPeriodo ";
		}
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		if(whereNrProposta)
			q.setParameter("nrProposta", nrProposta);
		
		if(whereAnProposta)
			q.setParameter("anProposta", anProposta);

		if(whereNrSolCancelamento)
			q.setParameter("nrSolCancelamento", nrSolCancelamento);
		
		if(whereAnSolCancelamento)
			q.setParameter("anSolCancelamento",anSolCancelamento);
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		
		if(wherePrograma)
			q.setParameter("nomePrograma", nomePrograma);
			
		if(whereModalidade)
			q.setParameter("idModalidade", idModalidade);
		
		if(whereIdCalendario)
			q.setParameter("idCalendario", idCalendario);
		
		if(whereSituacaoSolicitacao)
			q.setParameter("situacaoSolicitacao", situacaoSolicitacao);
		
		if(whereIdAreaAvaliacao)
			q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		
		if(wherePeriodo){
			q.setParameter("inicioPeriodo", inicioPeriodo);
			q.setParameter("fimPeriodo", fimPeriodo);
		} else if(inicioPeriodo != null){
			q.setParameter("inicioPeriodo", inicioPeriodo);
		} else if(fimPeriodo !=null){
			q.setParameter("fimPeriodo", fimPeriodo);
		}
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery(" SELECT COUNT(solicitacao.id_solicitacao_canc_prop) " + sql);
			

			if(whereNrProposta)
				count.setParameter("nrProposta", nrProposta);
			
			if(whereAnProposta)
				count.setParameter("anProposta", anProposta);

			if(whereNrSolCancelamento)
				count.setParameter("nrSolCancelamento", nrSolCancelamento);
			
			if(whereAnSolCancelamento)
				count.setParameter("anSolCancelamento",anSolCancelamento);
			
			if(whereIes)
				count.setParameter("idIes", idIes);
			
			if(wherePrograma)
				count.setParameter("nomePrograma", nomePrograma);
				
			if(whereModalidade)
				count.setParameter("idModalidade", idModalidade);
			
			if(whereIdCalendario)
				count.setParameter("idCalendario", idCalendario);
			
			if(whereSituacaoSolicitacao)
				count.setParameter("situacaoSolicitacao", situacaoSolicitacao);
			
			if(whereIdAreaAvaliacao)
				count.setParameter("idAreaAvaliacao", idAreaAvaliacao);
			
			if(wherePeriodo){
				count.setParameter("inicioPeriodo", inicioPeriodo);
				count.setParameter("fimPeriodo", fimPeriodo);
			} else if(inicioPeriodo != null){
				count.setParameter("inicioPeriodo", inicioPeriodo);
			} else if(fimPeriodo !=null){
				count.setParameter("fimPeriodo", fimPeriodo);
			}
			
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		
		List<Object[]> result = q.getResultList();
		
		List<SolicitacaoCancelamentoProposta> solicitacoes = new ArrayList<SolicitacaoCancelamentoProposta>();

		for(Object[] obj: result){
			int i = 0;
			SolicitacaoCancelamentoProposta sol = new SolicitacaoCancelamentoProposta();
			sol.setId(parseLong(obj[i++]));
			sol.setAno(parseLong(obj[i++]));
			sol.setNumero(parseLong(obj[i++]));
			sol.setPessoaFisica(new PessoaFisica(parseLong(obj[i++])));
			sol.setDataSolicitacao((Date)obj[i++]);
			sol.setDescricao(parseString(obj[i++]));
			sol.setDhUltimaAlteracao((Date)obj[i++]);
			sol.setDsUsuarioUltimaAlteracao((String)obj[i++]);
			
			PropostaPrograma proposta = new PropostaPrograma();
			
			PropostaInstituicaoEnsino pies = new PropostaInstituicaoEnsino();
			pies.setId(parseLong(obj[i++]));
			pies.setInstituicao(new InstituicaoEnsino(parseLong(obj[i++])));
			pies.getInstituicao().setNmPessoa((String)obj[i++]);
			pies.getInstituicao().setSgInstituicaoEnsino((String)obj[i++]);
			
			proposta.setId(parseLong(obj[i++]));
			proposta.setAno(parseLong(obj[i++]));
			proposta.setNumero(parseLong(obj[i++]));
			proposta.setIntituicaoEnsino(pies);
			
			HistoricoSolCancelamento situacaoAtual = new HistoricoSolCancelamento();
			situacaoAtual.setId(parseLong(obj[i++]));
			situacaoAtual.setStatus(parseInteger(obj[i++]));
			situacaoAtual.setDataSituacao((Date)obj[i++]);
			situacaoAtual.setObservacao(parseString(obj[i++]));
			sol.setSituacaoAtualSolicitacao(situacaoAtual);
			
			proposta.setPessoa(new PessoaFisica());
			proposta.getPessoa().setId(parseLong(obj[i++]));
			proposta.getPessoa().setNmPessoa((String)obj[i++]);
			ProgramaModalidade modalidade = new ProgramaModalidade();
			modalidade.setId(parseLong(obj[i++]));
			modalidade.setNome((String)obj[i++]);
			
			proposta.setModalidade(modalidade);
			
			Object idProg = obj[i++];
			Object nmProg = obj[i++];
			Object cdProg = obj[i++];
			
			if(idProg != null){
				proposta.setPrograma(new Programa());
				proposta.getPrograma().setId(parseLong(idProg));
				proposta.getPrograma().setNome((String)nmProg);
				proposta.getPrograma().setCodigo((String)cdProg);
			}
			Object o = obj[i++];
			proposta.setNomePrograma((String)o);
			
			AreaAvaliacao area = new AreaAvaliacao(parseLong(obj[i++]));
			area.setNome((String)obj[i++]);
			
			proposta.setAreaAvaliacao(area);
			
			PropostaSituacao situacaoProp = new PropostaSituacao();
			situacaoProp.setId(parseLong(obj[i++]));
			situacaoProp.setTipo(new TipoSituacaoProposta(parseLong(obj[i++]), (String) obj[i++]));

			proposta.setSituacao(situacaoProp);
			
			CalendarioEvento c = new CalendarioEvento(parseLong(obj[i++]));
			proposta.setCalendario(c);
			
			sol.setPropostaPrograma(proposta);
			
			solicitacoes.add(sol);
			
		}
		
		if(ValidatorUtil.isEmpty(solicitacoes))
			return null;
		
		return solicitacoes;
	}
	
	/**
	 * Quantidade de solicitações pendentes de homologação.
	 */
	public long qtSolicitacoesPendentes(){
		String sql = " SELECT count(solicitacao.id_solicitacao_canc_prop) " +
				 " FROM ppg_pcn.prop_programa_ies propostaIes " +
				 " JOIN corporativo.instituicao_ensino instituicao ON propostaIes.id_instituicao_ensino = instituicao.id_instituicao_ensino " +
				 " JOIN corporativo.pessoa pessoaIes ON instituicao.id_instituicao_ensino = pessoaIes.id_pessoa " +
				 " JOIN ppg_pcn.prop_programa proposta ON propostaIes.id_prop_programa = proposta.id_prop_programa " +
				 " JOIN corporativo.pessoa pessoa ON proposta.id_pessoa_fisica_coordenador = pessoa.id_pessoa " +
				 " JOIN ppg_gestao.programa_modalidade modalidade ON proposta.id_programa_modalidade = modalidade.id_programa_modalidade " +
				 " JOIN ppg_pcn.prop_situacao situacao ON proposta.id_prop_situacao = situacao.id_prop_situacao " +
				 " JOIN ppg_pcn.prop_tp_situacao tipoSit ON situacao.id_prop_tp_situacao = tipoSit.id_prop_tp_situacao  " +
				 " JOIN ppg_pcn.SOLICITACAO_CANCELAMENTO_PROP solicitacao ON proposta.ID_PROP_PROGRAMA = solicitacao.ID_PROPOSTA_PROGRAMA " +
				 " JOIN ppg_pcn.HISTORICO_SOLICITACAO_CANC situacao ON situacao.ID_HISTORICO_SOLICITACAO_CANC = solicitacao.ID_SITUACAO_ATUAL_SOLICITACAO " +
				 " LEFT JOIN corporativo.area_avaliacao areaAvaliacao ON proposta.id_area_avaliacao = areaAvaliacao.id_area_avaliacao " +
				 " LEFT JOIN ppg_gestao.programa_ppg prog ON proposta.id_programa = prog.id_programa " +
				 " WHERE situacao.st_solicitacao = :situacaoSolicitacao " +
				 " and propostaIes.in_ies_principal = 1 " + 
				 " AND " + SQLUtil.gerarStringIn("tipoSit.id_prop_tp_situacao", PropostaProgramaHelper.idsSitPropostasConsideradosParaCancelamento);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("situacaoSolicitacao", StatusSolicitacaoCancelamento.AGUARDANDO_HOMOLOGACAO);
		return ((BigDecimal) q.getSingleResult()).longValue();
	}
	
	
	/**
	 * Método que retorna o maior número atribuido a uma solicitação de cancelamento de proposta. 
	 * @param ano
	 * @return
	 */
	public long findMaxNumeroSolicitacaoByAno(long ano){
		
		String sql = " SELECT max(nr_solicitacao) FROM ppg_pcn.SOLICITACAO_CANCELAMENTO_PROP WHERE AN_SOLICITACAO = :ano ";
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		Object result = q.getSingleResult(); 
		
		if(result==null)
			return 0;
			
		return ((BigDecimal)result).longValue();
	}
	
}
