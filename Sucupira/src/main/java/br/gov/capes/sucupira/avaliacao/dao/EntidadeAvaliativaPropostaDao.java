package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.Consultor;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.EntidadeAvaliativaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.SituacaoTriagem;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoTriagem;

/**
 * Dao responsável por realizar as consultas referentes a Entidade Avaliativa
 * 
 * @author Taeko Elias
 *
 */
public class EntidadeAvaliativaPropostaDao extends GenericDao {
	
	/**
	 * Recupera as {@link EntidadeAvaliativaProposta} pelo o id do contexto
	 * 19/01/24 - https://redmine.capes.gov.br/issues/56069 - Novo campo recuperado na consulta, para informar o indicador da proposta suspensa.
	 * @param idContexto
	 * @return
	 */
	public List<EntidadeAvaliativaProposta> findEntidadesByContexto (Long idContexto){
		
		String sql = "SELECT PROP.NR_SOLICITACAO, PROP.AN_SOLICITACAO, "+
						" prop.id_prop_programa, COALESCE(prop.nm_programa, ''), "+
						" PROP.in_suspensa ,"+
						"ies.id_instituicao_ensino, ies.sg_instituicao_ensino, "+
						"pessoa.nm_pessoa, COALESCE(programa.id_programa, 0), "+
						"COALESCE(programa.nm_programa, ''), modal.nm_programa_modalidade, area.id_area_avaliacao,  "+
						"area.nm_area_avaliacao, CONHEC.ID_AREA_CONHECIMENTO, CONHEC.NM_AREA_CONHECIMENTO,  "+
						"SIT.ID_PROP_SITUACAO, SIT.DH_CADASTRO, TP_SIT.ID_PROP_TP_SITUACAO,TP_SIT.NM_PROP_TP_SITUACAO, "+
						"coord.ID_PESSOA as idCoord, coord.NM_PESSOA as nmCoord,"+
						"CON.ID_CONTEXTO_AVALIACAO, ENT.ID_ENT_AVALIATIVA_PROPOSTA, ENT.IN_ATIVO, " +
						"ETAPA.ID_ETAPA_AVALIACAO, TP_ETAPA.ID_TP_ETAPA, ETAPA.ID_SUBTP_ETAPA "+ 
					 "FROM PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ENT  "+
					 " JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO CON ON CON.ID_CONTEXTO_AVALIACAO = ENT.ID_CONTEXTO_AVALIACAO  "+
					 " JOIN PPG_AVALIACAO.ETAPA_AVALIACAO ETAPA ON ETAPA.ID_ETAPA_AVALIACAO = CON.ID_ETAPA_AVALIACAO  "+
					 " JOIN PPG_AVALIACAO.TP_ETAPA TP_ETAPA ON ETAPA.ID_TP_ETAPA = TP_ETAPA.ID_TP_ETAPA  "+
					 " JOIN PPG_PCN.PROP_PROGRAMA PROP ON PROP.ID_PROP_PROGRAMA = ENT.ID_PROP_PROGRAMA  "+
					 " JOIN CORPORATIVO.AREA_AVALIACAO AREA ON AREA.ID_AREA_AVALIACAO = PROP.ID_AREA_AVALIACAO "+ 
					 " JOIN PPG_GESTAO.PROGRAMA_MODALIDADE MODAL ON MODAL.ID_PROGRAMA_MODALIDADE = PROP.ID_PROGRAMA_MODALIDADE "+ 
					 " JOIN CORPORATIVO.AREA_CONHECIMENTO CONHEC ON CONHEC.ID_AREA_CONHECIMENTO = PROP.ID_AREA_CONHECIMENTO  "+
					 " JOIN PPG_PCN.PROP_SITUACAO SIT ON SIT.id_prop_situacao = PROP.id_prop_situacao "+
					 " JOIN PPG_PCN.PROP_TP_SITUACAO TP_SIT ON TP_SIT.ID_PROP_TP_SITUACAO = SIT.ID_PROP_TP_SITUACAO  "+
					 " JOIN ppg_pcn.prop_programa_ies propostaIes ON prop.id_prop_programa = propostaIes.id_prop_programa "+
					 " JOIN corporativo.instituicao_ensino ies ON propostaIes.id_instituicao_ensino = ies.id_instituicao_ensino "+ 
					 " JOIN corporativo.pessoa pessoa ON ies.id_instituicao_ensino = pessoa.id_pessoa "+
					 " JOIN CORPORATIVO.PESSOA coord on coord.ID_PESSOA = PROP.ID_PESSOA_FISICA_COORDENADOR "+
					 " LEFT JOIN ppg_gestao.programa_ppg programa ON prop.id_programa = programa.id_programa ";
		
		sql += "WHERE propostaIes.IN_IES_PRINCIPAL = :principal "
				+ " AND CON.ID_CONTEXTO_AVALIACAO = :idContexto ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("principal", 1);
		q.setParameter("idContexto", idContexto);
		
		List<Object[]> lista = q.getResultList();
		
		List<EntidadeAvaliativaProposta> propostas = new ArrayList<EntidadeAvaliativaProposta>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			PropostaPrograma proposta = new PropostaPrograma();
			Programa programa = new Programa();
			PropostaInstituicaoEnsino propIES = new PropostaInstituicaoEnsino();
			AreaAvaliacao area = new AreaAvaliacao();
			AreaConhecimento conhec = new AreaConhecimento();
			ProgramaModalidade modalidade = new ProgramaModalidade();
			PropostaSituacao situacao = new PropostaSituacao();
			PessoaFisica pessoa = new PessoaFisica();
			
			proposta.setNumero(((BigDecimal)obj[i++]).longValue());
			proposta.setAno(((BigDecimal)obj[i++]).longValue());
			proposta.setId(((BigDecimal)obj[i++]).longValue());
			proposta.setNomePrograma(((String)obj[i++]));
			
			BigDecimal indicadorSuspensa = (BigDecimal)obj[i++];
			if(indicadorSuspensa != null && indicadorSuspensa.intValue() == 1) {
				proposta.setSuspensa(true);
			}else {
				proposta.setSuspensa(false);
			}
			
			propIES.setInstituicao(new InstituicaoEnsino());
			propIES.getInstituicao().setId(((BigDecimal)obj[i++]).longValue());
			propIES.getInstituicao().setSgInstituicaoEnsino(((String)obj[i++]));
			propIES.getInstituicao().setNmPessoa(((String)obj[i++]));
			
			programa.setId(((BigDecimal)obj[i++]).longValue());
			programa.setNome(((String)obj[i++]));
			
			modalidade.setNome(((String)obj[i++]));
			
			area.setId(((BigDecimal)obj[i++]).longValue());
			area.setNome(((String)obj[i++]));
			
			conhec.setId(((BigDecimal)obj[i++]).longValue());
			conhec.setNome(((String)obj[i++]));
			conhec.setAreaAvaliacao(area);
			
			situacao.setId(((BigDecimal)obj[i++]).longValue());
			situacao.setDataCadastro((Date)obj[i++]);
			situacao.setTipo(new TipoSituacaoProposta());
			situacao.getTipo().setId(((BigDecimal)obj[i++]).longValue());
			situacao.getTipo().setNome(((String)obj[i++]));
			
			pessoa.setId(((BigDecimal)obj[i++]).longValue());
			pessoa.setNmPessoa(((String)obj[i++]));
			
			proposta.setAreaAvaliacao(area);
			proposta.setAreaConhecimento(conhec);
			proposta.setIntituicaoEnsino(propIES);
			proposta.setPrograma(programa);
			proposta.setModalidade(modalidade);
			proposta.setSituacao(situacao);
			proposta.setPessoa(pessoa);
			
			EntidadeAvaliativaProposta ent = new EntidadeAvaliativaProposta();
			ent.setContextoAvaliacao(new ContextoAvaliacao());
			ent.getContextoAvaliacao().setId(((BigDecimal)obj[i++]).longValue());
			ent.setId(((BigDecimal)obj[i++]).longValue());
			boolean ativo = (((BigDecimal)obj[i++]).longValue() == 1L) ? Boolean.TRUE : Boolean.FALSE;
			ent.setAtivo(ativo);
			ent.getContextoAvaliacao().setEtapaAvaliacao(new EtapaAvaliacao());
			ent.getContextoAvaliacao().getEtapaAvaliacao().setId(((BigDecimal)obj[i++]).longValue());
			ent.getContextoAvaliacao().getEtapaAvaliacao().setTipoEtapa(new TipoEtapa());
			ent.getContextoAvaliacao().getEtapaAvaliacao().getTipoEtapa().setId(((BigDecimal)obj[i++]).longValue());
			ent.getContextoAvaliacao().getEtapaAvaliacao().setSubtipoEtapa(new SubtipoEtapa());
			ent.getContextoAvaliacao().getEtapaAvaliacao().getSubtipoEtapa().setId(((BigDecimal)obj[i++]).longValue());
			ent.setPropostaPrograma(proposta);
			
			propostas.add(ent);
			
		}
		
		return propostas;
		
	}
	
	/**
	 * Recupera entidades das {@link InstituicaoEnsino} de acordo com o id do contexto
	 * 
	 * @param idContexto
	 * @return
	 */
	public Map <InstituicaoEnsino, List<PropostaPrograma>> findIesEntidadesByContexto (Long idContexto){
		
		String sql = "SELECT pp.id "
				   + "FROM EntidadeAvaliativaProposta ent "
				   	+ "JOIN ent.contextoAvaliacao con "
				   	+ "JOIN ent.propostaPrograma pp "
				   + "WHERE con.id = :idContexto";
		
		Query q = getEntityManager().createQuery(sql);
		q.setParameter("idContexto", idContexto);
		List<Object> list = q.getResultList();
		
		StringBuffer hql = new StringBuffer();
		
		hql.append("SELECT ies ");
		hql.append("FROM PropostaInstituicaoEnsino ies ");
		hql.append(" JOIN ies.proposta proposta WITH proposta.id IN (:propostas)");
		hql.append("WHERE ies.principal = :principal ");
		
		q = getEntityManager().createQuery(hql.toString());
		
		q.setParameter("propostas", list);
		q.setParameter("principal", Boolean.TRUE);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<InstituicaoEnsino, List<PropostaPrograma>> mapaPropostas = new HashMap<InstituicaoEnsino, List<PropostaPrograma>>();
		
		for(Object obj : lista){
			PropostaInstituicaoEnsino propostaIes = (PropostaInstituicaoEnsino)obj;
			
			if(!mapaPropostas.containsKey(propostaIes.getInstituicao()))
				mapaPropostas.put(propostaIes.getInstituicao(), new ArrayList<PropostaPrograma>());
			
			propostaIes.getProposta().setIntituicaoEnsino(propostaIes);
			mapaPropostas.get(propostaIes.getInstituicao()).add(propostaIes.getProposta());
		}
		
		return mapaPropostas;
		
	}
	
	/**
	 * Recupera todas as {@link PropostaPrograma} de acordo com o {@link Consultor} de programa
	 *    
	 * @param numero
	 * @param ano
	 * @param idEtapa
	 * @param idArea
	 * @param idModalidade
	 * @param idPeriodo
	 * @param nmPrograma
	 * @param idIES
	 * @param idSituacao
	 * @param idEventosSAE
	 * @return
	 */
	public Map<InstituicaoEnsino,List<PropostaPrograma>> findGeralByConsultor(Long numero, Long ano, Long idEtapa, List<AreaAvaliacao> idArea, Long idModalidade, Long idPeriodo, String nmPrograma, Long idIES, List<Long> idSituacao, List<Long> idEventosSAE){
		
		StringBuffer hql = new StringBuffer();
		StringBuffer select = new StringBuffer();
		
		select.append("SELECT PROP.NR_SOLICITACAO, PROP.AN_SOLICITACAO, PROP.ID_CALENDARIO_EVENTO, "); 
		select.append("prop.id_prop_programa, COALESCE(prop.nm_programa, ''),"); 
		select.append("ies.id_instituicao_ensino, ies.sg_instituicao_ensino,"); 
		select.append("pessoa.nm_pessoa, COALESCE(programa.id_programa, 0),"); 
		select.append("COALESCE(programa.nm_programa, ''), modal.nm_programa_modalidade, area.id_area_avaliacao, "); 
		select.append("area.nm_area_avaliacao, CONHEC.ID_AREA_CONHECIMENTO, CONHEC.NM_AREA_CONHECIMENTO, "); 
		select.append("SIT.ID_PROP_SITUACAO, SIT.DH_CADASTRO, TP_SIT.ID_PROP_TP_SITUACAO,TP_SIT.NM_PROP_TP_SITUACAO, ");
		select.append("coord.ID_PESSOA as idCoord, coord.NM_PESSOA as nmCoord, ");
		select.append("COALESCE(situacaoTriagem.id_situacao_triagem, 0), COALESCE(situacaoTriagem.id_pessoa_fisica, 0), ");
		select.append("COALESCE(tipoSituacaoTriagem.id_tp_situacao_triagem, :idNaoPreenchida), " +
				"COALESCE(tipoSituacaoTriagem.ds_tp_situacao_triagem, :naoPreenchida) ");
		
		hql.append("FROM PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ENT "); 
		hql.append("JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO CON ON CON.ID_CONTEXTO_AVALIACAO = ENT.ID_CONTEXTO_AVALIACAO "); 
		hql.append("JOIN PPG_AVALIACAO.ETAPA_AVALIACAO ETAPA ON ETAPA.ID_ETAPA_AVALIACAO = CON.ID_ETAPA_AVALIACAO "); 
		hql.append("JOIN PPG_AVALIACAO.TP_ETAPA TP_ETAPA ON ETAPA.ID_TP_ETAPA = TP_ETAPA.ID_TP_ETAPA "); 
		hql.append("JOIN CORPORATIVO.AREA_AVALIACAO AREA ON AREA.ID_AREA_AVALIACAO = CON.ID_AREA_AVALIACAO "); 
		hql.append("JOIN PPG_PCN.PROP_PROGRAMA PROP ON PROP.ID_PROP_PROGRAMA = ENT.ID_PROP_PROGRAMA "); 
		hql.append("JOIN PPG_GESTAO.PROGRAMA_MODALIDADE MODAL ON MODAL.ID_PROGRAMA_MODALIDADE = PROP.ID_PROGRAMA_MODALIDADE "); 
		hql.append("JOIN CORPORATIVO.AREA_CONHECIMENTO CONHEC ON CONHEC.ID_AREA_CONHECIMENTO = PROP.ID_AREA_CONHECIMENTO "); 
		hql.append("JOIN PPG_PCN.PROP_SITUACAO SIT ON SIT.ID_PROP_SITUACAO = PROP.ID_PROP_SITUACAO ");
		hql.append("JOIN PPG_PCN.PROP_TP_SITUACAO TP_SIT ON TP_SIT.ID_PROP_TP_SITUACAO = SIT.ID_PROP_TP_SITUACAO "); 
		hql.append("JOIN ppg_pcn.prop_programa_ies propostaIes ON prop.id_prop_programa = propostaIes.id_prop_programa AND propostaIes.IN_IES_PRINCIPAL = 1 "); 
		hql.append("JOIN corporativo.instituicao_ensino ies ON propostaIes.id_instituicao_ensino = ies.id_instituicao_ensino "); 
		hql.append("JOIN corporativo.pessoa pessoa ON ies.id_instituicao_ensino = pessoa.id_pessoa ");
		hql.append("JOIN CORPORATIVO.PESSOA coord on coord.ID_PESSOA = PROP.ID_PESSOA_FISICA_COORDENADOR ");
		hql.append("LEFT JOIN ppg_gestao.programa_ppg programa ON prop.id_programa = programa.id_programa ");
		hql.append("LEFT JOIN ppg_pcn.situacao_triagem situacaoTriagem ON prop.id_prop_programa = situacaoTriagem.id_prop_programa ");
		hql.append("LEFT JOIN ppg_pcn.tp_situacao_triagem tipoSituacaoTriagem " +
				"ON situacaoTriagem.id_tp_situacao_triagem = tipoSituacaoTriagem.id_tp_situacao_triagem ");
		hql.append("WHERE (:data BETWEEN CON.DH_INICIO_CONTEXTO AND CON.DH_FIM_CONTEXTO)"); 
		
		if (ValidatorUtil.isNotEmpty(numero))
			hql.append(" AND PROP.NR_SOLICITACAO = :numero ");
		if (ValidatorUtil.isNotEmpty(ano))
			hql.append(" AND PROP.AN_SOLICITACAO = :ano ");
		if (ValidatorUtil.isNotEmpty(idEtapa))
			hql.append(" AND CON.ID_ETAPA_AVALIACAO = :idEtapa ");
		if (idArea != null && ValidatorUtil.isNotEmpty(idArea))
			hql.append(" AND " + SQLUtil.gerarStringInPersistDB("CON.ID_AREA_AVALIACAO", idArea));
		if (ValidatorUtil.isNotEmpty(idModalidade))
			hql.append(" AND CON.ID_PROGRAMA_MODALIDADE = :idMod ");
		if (ValidatorUtil.isNotEmpty(idPeriodo))
			hql.append(" AND ETAPA.ID_PERIODO_AVALIACAO = :idPeriodo ");
		if (ValidatorUtil.isNotEmpty(nmPrograma))
			hql.append(" AND ( UPPER(proposta.nm_programa) LIKE '%"+StringUtil.upperCase(nmPrograma)+"%'  OR UPPER(programa.nm_programa) LIKE '%"+StringUtil.upperCase(nmPrograma)+"%' ) ");
		if (ValidatorUtil.isNotEmpty(idIES))
			hql.append(" AND IES.ID_INSTITUICAO_ENSINO = :idIES ");
		if (idEventosSAE != null && ValidatorUtil.isNotEmpty(idEventosSAE))
			hql.append(" AND " + SQLUtil.gerarStringIn("CON.ID_EVENTO_SAE", idEventosSAE));
		if (idSituacao != null && ValidatorUtil.isNotEmpty(idSituacao))
			hql.append(" AND " + SQLUtil.gerarStringIn("SIT.ID_PROP_TP_SITUACAO", idSituacao));
		
		
		Query q = getEntityManager().createNativeQuery(select.toString() + hql.toString());
		q.setParameter("idNaoPreenchida", TipoSituacaoTriagem.NAO_PREENCHIDA);
		q.setParameter("naoPreenchida", "NÃO PREENCHIDA");

		if (ValidatorUtil.isNotEmpty(numero))
			q.setParameter("numero", numero);
		if (ValidatorUtil.isNotEmpty(ano))
			q.setParameter("ano", ano );
		if (ValidatorUtil.isNotEmpty(idEtapa))
			q.setParameter("idEtapa", idEtapa);
		if (ValidatorUtil.isNotEmpty(idModalidade))
			q.setParameter("idMod", idModalidade);
		if (ValidatorUtil.isNotEmpty(idPeriodo))
			q.setParameter("idPeriodo", idPeriodo);
		if (ValidatorUtil.isNotEmpty(idIES))
			q.setParameter("idIES", idIES);
		q.setParameter("data", new Date(), TemporalType.TIMESTAMP);
		
		List<Object[]> lista = q.getResultList();
		
		Map<InstituicaoEnsino,List<PropostaPrograma>> propostas = new HashMap<InstituicaoEnsino,List<PropostaPrograma>>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			PropostaPrograma proposta = new PropostaPrograma();
			proposta.setCalendario(new CalendarioEvento());
			Programa programa = new Programa();
			PropostaInstituicaoEnsino propIES = new PropostaInstituicaoEnsino();
			AreaAvaliacao area = new AreaAvaliacao();
			AreaConhecimento conhec = new AreaConhecimento();
			ProgramaModalidade modalidade = new ProgramaModalidade();
			PropostaSituacao situacao = new PropostaSituacao();
			PessoaFisica pessoa = new PessoaFisica();
			
			proposta.setNumero(((BigDecimal)obj[i++]).longValue());
			proposta.setAno(((BigDecimal)obj[i++]).longValue());
			proposta.getCalendario().setId(((BigDecimal)obj[i++]).longValue());
			proposta.setId(((BigDecimal)obj[i++]).longValue());
			proposta.setNomePrograma(((String)obj[i++]));
			
			propIES.setInstituicao(new InstituicaoEnsino());
			propIES.getInstituicao().setId(((BigDecimal)obj[i++]).longValue());
			propIES.getInstituicao().setSgInstituicaoEnsino(((String)obj[i++]));
			propIES.getInstituicao().setNmPessoa(((String)obj[i++]));
			
			programa.setId(((BigDecimal)obj[i++]).longValue());
			programa.setNome(((String)obj[i++]));
			
			modalidade.setNome(((String)obj[i++]));
			
			area.setId(((BigDecimal)obj[i++]).longValue());
			area.setNome(((String)obj[i++]));
			
			conhec.setId(((BigDecimal)obj[i++]).longValue());
			conhec.setNome(((String)obj[i++]));
			conhec.setAreaAvaliacao(area);
			
			situacao.setId(((BigDecimal)obj[i++]).longValue());
			situacao.setDataCadastro((Date)obj[i++]);
			situacao.setTipo(new TipoSituacaoProposta());
			situacao.getTipo().setId(((BigDecimal)obj[i++]).longValue());
			situacao.getTipo().setNome(((String)obj[i++]));
			
			pessoa.setId(((BigDecimal)obj[i++]).longValue());
			pessoa.setNmPessoa(((String)obj[i++]));
			
			proposta.setSituacaoTriagem(new SituacaoTriagem());
			proposta.getSituacaoTriagem().inicializaDados();
			proposta.getSituacaoTriagem().setId(((BigDecimal)obj[i++]).longValue());
			proposta.getSituacaoTriagem().getConsultor().setId(((BigDecimal)obj[i++]).longValue());
			proposta.getSituacaoTriagem().getTipo().setId(((BigDecimal)obj[i++]).longValue());
			proposta.getSituacaoTriagem().getTipo().setDescricao((String)obj[i++]);
			
			proposta.setAreaAvaliacao(area);
			proposta.setAreaConhecimento(conhec);
			proposta.setIntituicaoEnsino(propIES);
			proposta.setPrograma(programa);
			proposta.setModalidade(modalidade);
			proposta.setSituacao(situacao);
			proposta.setPessoa(pessoa);
			
			if (!propostas.containsKey(propIES.getInstituicao()))
				propostas.put(propIES.getInstituicao(), new ArrayList<PropostaPrograma>());
			
			propostas.get(propIES.getInstituicao()).add(proposta);
			
		}
		
		return propostas;
	}
	
	/**
	 * Recupera uma {@link EntidadeAvaliativaProposta} que esteja ativa de acordo com a 
	 * proposta e o tipo da etapa
	 * 
	 * @param idProposta
	 * @param idTipoEtapa
	 * @return
	 */
	public EntidadeAvaliativaProposta findByPropostaTipoEtapa(long idProposta, long idTipoEtapa){
		try {
			String hql = "SELECT entidade " +
					"FROM EntidadeAvaliativaProposta entidade " +
					"WHERE entidade.ativo = :ativo " +
					"AND entidade.propostaPrograma.id = :idProposta " +
					"AND entidade.contextoAvaliacao.etapaAvaliacao.tipoEtapa.id = :idTipoEtapa " +
					"ORDER BY entidade.dhUltimaAlteracao DESC";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("ativo", Boolean.TRUE);
			q.setParameter("idProposta", idProposta);
			q.setParameter("idTipoEtapa", idTipoEtapa);
			
			@SuppressWarnings("unchecked")
			List<EntidadeAvaliativaProposta> entidades = (List<EntidadeAvaliativaProposta>)q.getResultList();
			
			if(ValidatorUtil.isNotEmpty(entidades))
				return entidades.get(0);
			else
				return null;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Recupera uma {@link EntidadeAvaliativaProposta} que esteja ativa de acordo com a 
	 * proposta e o tipo da etapa
	 * 
	 * @param idProposta
	 * @param idTipoEtapa
	 * @return
	 */
	public EntidadeAvaliativaProposta findUltimaDesativadaByPropostaTipoEtapa(long idProposta, long idTipoEtapa) {
		return findUltimaByPropostaTipoSubTipoEtapa(idProposta, idTipoEtapa, 0, Boolean.FALSE);
	}
	
	public EntidadeAvaliativaProposta findUltimaAnalise(long idProposta, boolean ativa) {
		return findUltimaByPropostaTipoSubTipoEtapa(idProposta, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE, ativa);
	}
	
	public EntidadeAvaliativaProposta findUltimaReconsideracao(long idProposta, boolean ativa) {
		return findUltimaByPropostaTipoSubTipoEtapa(idProposta, TipoEtapa.RECONSIDERACAO, SubtipoEtapa.RECONSIDERACAO, ativa);
	}
	
	public EntidadeAvaliativaProposta findUltimaCTCAnalise(long idProposta, boolean ativa) {
		return findUltimaByPropostaTipoSubTipoEtapa(idProposta, TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.ANALISE, ativa);
	}
	
	public EntidadeAvaliativaProposta findUltimaCTCReconsideracao(long idProposta, boolean ativa) {
		return findUltimaByPropostaTipoSubTipoEtapa(idProposta, TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.RECONSIDERACAO, ativa);
	}
	
	/**
	 * Recupera a ultima {@link EntidadeAvaliativaProposta} que esteja de acordo com a 
	 * proposta, ativo ou não e o tipo da etapa
	 * 
	 * @param idProposta
	 * @param idTipoEtapa
	 * @return
	 */
	public EntidadeAvaliativaProposta findUltimaByPropostaTipoSubTipoEtapa(long idProposta, long idTipoEtapa, long idSubTipoEtapa, boolean ativa){
		
		boolean whereTipoEtapa = ValidatorUtil.isNotEmpty(idTipoEtapa);
		boolean whereSubTipoEtapa = ValidatorUtil.isNotEmpty(idSubTipoEtapa);
		
		try {
			String hql = " SELECT entidade " +
					" FROM EntidadeAvaliativaProposta entidade " +
					" WHERE entidade.ativo = :ativo " +
					" AND entidade.propostaPrograma.id = :idProposta ";
			
			if (whereTipoEtapa)
				hql += " AND entidade.contextoAvaliacao.etapaAvaliacao.tipoEtapa.id = :idTipoEtapa ";
			if (whereSubTipoEtapa)
				hql += " AND entidade.contextoAvaliacao.etapaAvaliacao.subtipoEtapa.id = :idSubTipoEtapa ";
			
			hql += " ORDER BY entidade.id DESC";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("ativo", ativa);
			q.setParameter("idProposta", idProposta);
			
			if (whereTipoEtapa)
				q.setParameter("idTipoEtapa", idTipoEtapa);
			
			if (whereSubTipoEtapa)
				q.setParameter("idSubTipoEtapa", idSubTipoEtapa);
			
			q.setMaxResults(1);
			
			EntidadeAvaliativaProposta entidade = (EntidadeAvaliativaProposta)q.getSingleResult();
			
			return entidade;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Verifica se existem {@link PropostaPrograma} que sofreram alteração de situação na clientela
	 * 
	 * @param idContexto
	 * @param idSituacao
	 * @return
	 */
	public Map<ContextoAvaliacao,Boolean> existePropostaAlteradaByContexto(Long tpEtapa, Long faseEtapa, Long idSituacao, boolean remocao) {
		
		String sql = " SELECT CON.ID_CONTEXTO_AVALIACAO, " +
					 " 		  COUNT(DISTINCT ent.ID_ENT_AVALIATIVA_PROPOSTA) " +
					 " FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO CON " +
					 "	JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ENT ON CON.ID_CONTEXTO_AVALIACAO = ENT.ID_CONTEXTO_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO " +
					 "	JOIN PPG_PCN.PROP_PROGRAMA PROP ON PROP.ID_PROP_PROGRAMA = ENT.ID_PROP_PROGRAMA " +
					 "	JOIN PPG_PCN.PROP_SITUACAO SIT ON SIT.ID_PROP_SITUACAO = PROP.ID_PROP_SITUACAO " +
					 "	JOIN PPG_PCN.PROP_TP_SITUACAO TP_SIT ON TP_SIT.ID_PROP_TP_SITUACAO = SIT.ID_PROP_TP_SITUACAO ";
		
		if (!remocao){
			sql += ", PPG_AVALIACAO.CONTEXTO_AVALIACAO contexto " +
					 "		JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA entidade ON contexto.ID_CONTEXTO_AVALIACAO = entidade.ID_CONTEXTO_AVALIACAO ";
		}
		
		sql += 	 " WHERE etapa.ID_TP_ETAPA = :tpEtapa " +
				 "	AND etapa.ID_SUBTP_ETAPA = :faseEtapa " +
				 "	AND (TP_SIT.ID_PROP_TP_SITUACAO <> :situacao " +
				 "		OR ENT.IN_ATIVO = :ativo) ";
		
		if (!remocao){
			sql += "	AND contexto.ID_CONTEXTO_AVALIACAO = con.ID_CONTEXTO_AVALIACAO "+
			 		" HAVING COUNT(DISTINCT ent.ID_ENT_AVALIATIVA_PROPOSTA) = COUNT(DISTINCT entidade.ID_ENT_AVALIATIVA_PROPOSTA) ";
		} else
			sql += " HAVING COUNT(DISTINCT ent.ID_ENT_AVALIATIVA_PROPOSTA) > 0 ";
		
		sql += " GROUP BY CON.ID_CONTEXTO_AVALIACAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);

		q.setParameter("tpEtapa", tpEtapa);
		q.setParameter("faseEtapa", faseEtapa);
		q.setParameter("ativo", Boolean.FALSE);
		q.setParameter("situacao", idSituacao);
			
		List<Object[]> result = q.getResultList();
		
		Map<ContextoAvaliacao,Boolean> resultado = new HashMap<ContextoAvaliacao,Boolean>();
		
		for (Object[] obj : result){
		
			int i = 0;
			
			ContextoAvaliacao contexto = new ContextoAvaliacao(((BigDecimal) obj[i++]).longValue());
			Long qnt = ((BigDecimal) obj[i++]).longValue();
			
			if (!resultado.containsKey(contexto))
				resultado.put(contexto, false);
			
		}
		
		return resultado;
		
	}
	
	/**
	 * Recupera as {@link EntidadeAvaliativaProposta} pelo o id do contexto
	 * 
	 * @param idContexto
	 * @return
	 */
	public Map<PropostaPrograma,EntidadeAvaliativaProposta> findEntidadesByContextoProposta (Long idContexto,List<Long> idsProposta){
		
		String sql = "SELECT PROP.NR_SOLICITACAO, PROP.AN_SOLICITACAO, "+
						"prop.id_prop_programa, COALESCE(prop.nm_programa, ''), "+
						"ies.id_instituicao_ensino, ies.sg_instituicao_ensino, "+
						"pessoa.nm_pessoa, COALESCE(programa.id_programa, 0), "+
						"COALESCE(programa.nm_programa, ''), modal.nm_programa_modalidade, area.id_area_avaliacao,  "+
						"area.nm_area_avaliacao, CONHEC.ID_AREA_CONHECIMENTO, CONHEC.NM_AREA_CONHECIMENTO,  "+
						"SIT.ID_PROP_SITUACAO, SIT.DH_CADASTRO, TP_SIT.ID_PROP_TP_SITUACAO,TP_SIT.NM_PROP_TP_SITUACAO, "+
						"coord.ID_PESSOA as idCoord, coord.NM_PESSOA as nmCoord,"+
						"CON.ID_CONTEXTO_AVALIACAO, ENT.ID_ENT_AVALIATIVA_PROPOSTA, ENT.IN_ATIVO, " +
						"ETAPA.ID_ETAPA_AVALIACAO, TP_ETAPA.ID_TP_ETAPA, ETAPA.ID_SUBTP_ETAPA "+ 
					 "FROM PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ENT  "+
					 " JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO CON ON CON.ID_CONTEXTO_AVALIACAO = ENT.ID_CONTEXTO_AVALIACAO  "+
					 " JOIN PPG_AVALIACAO.ETAPA_AVALIACAO ETAPA ON ETAPA.ID_ETAPA_AVALIACAO = CON.ID_ETAPA_AVALIACAO  "+
					 " JOIN PPG_AVALIACAO.TP_ETAPA TP_ETAPA ON ETAPA.ID_TP_ETAPA = TP_ETAPA.ID_TP_ETAPA  "+
					 " JOIN CORPORATIVO.AREA_AVALIACAO AREA ON AREA.ID_AREA_AVALIACAO = CON.ID_AREA_AVALIACAO "+ 
					 " LEFT JOIN PPG_GESTAO.PROGRAMA_MODALIDADE MODAL ON MODAL.ID_PROGRAMA_MODALIDADE = CON.ID_PROGRAMA_MODALIDADE "+ 
					 " JOIN PPG_PCN.PROP_PROGRAMA PROP ON PROP.ID_PROP_PROGRAMA = ENT.ID_PROP_PROGRAMA  "+
					 " JOIN CORPORATIVO.AREA_CONHECIMENTO CONHEC ON CONHEC.ID_AREA_CONHECIMENTO = PROP.ID_AREA_CONHECIMENTO  "+
					 " JOIN PPG_PCN.PROP_SITUACAO SIT ON SIT.id_prop_situacao = PROP.id_prop_situacao "+
					 " JOIN PPG_PCN.PROP_TP_SITUACAO TP_SIT ON TP_SIT.ID_PROP_TP_SITUACAO = SIT.ID_PROP_TP_SITUACAO  "+
					 " JOIN ppg_pcn.prop_programa_ies propostaIes ON prop.id_prop_programa = propostaIes.id_prop_programa "+
					 " JOIN corporativo.instituicao_ensino ies ON propostaIes.id_instituicao_ensino = ies.id_instituicao_ensino "+ 
					 " JOIN corporativo.pessoa pessoa ON ies.id_instituicao_ensino = pessoa.id_pessoa "+
					 " JOIN CORPORATIVO.PESSOA coord on coord.ID_PESSOA = PROP.ID_PESSOA_FISICA_COORDENADOR "+
					 " LEFT JOIN ppg_gestao.programa_ppg programa ON prop.id_programa = programa.id_programa ";
		
		sql += "WHERE propostaIes.IN_IES_PRINCIPAL = :principal "
				+ " AND CON.ID_CONTEXTO_AVALIACAO = :idContexto "
				+ " AND "+SQLUtil.gerarStringIn("prop.id_prop_programa",idsProposta);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("principal", 1);
		q.setParameter("idContexto", idContexto);
		
		List<Object[]> lista = q.getResultList();
		
		Map<PropostaPrograma,EntidadeAvaliativaProposta> propostas = new HashMap<PropostaPrograma,EntidadeAvaliativaProposta>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			PropostaPrograma proposta = new PropostaPrograma();
			Programa programa = new Programa();
			PropostaInstituicaoEnsino propIES = new PropostaInstituicaoEnsino();
			AreaAvaliacao area = new AreaAvaliacao();
			AreaConhecimento conhec = new AreaConhecimento();
			ProgramaModalidade modalidade = new ProgramaModalidade();
			PropostaSituacao situacao = new PropostaSituacao();
			PessoaFisica pessoa = new PessoaFisica();
			
			proposta.setNumero(((BigDecimal)obj[i++]).longValue());
			proposta.setAno(((BigDecimal)obj[i++]).longValue());
			proposta.setId(((BigDecimal)obj[i++]).longValue());
			proposta.setNomePrograma(((String)obj[i++]));
			
			propIES.setInstituicao(new InstituicaoEnsino());
			propIES.getInstituicao().setId(((BigDecimal)obj[i++]).longValue());
			propIES.getInstituicao().setSgInstituicaoEnsino(((String)obj[i++]));
			propIES.getInstituicao().setNmPessoa(((String)obj[i++]));
			
			programa.setId(((BigDecimal)obj[i++]).longValue());
			programa.setNome(((String)obj[i++]));
			
			modalidade.setNome(((String)obj[i++]));
			
			area.setId(((BigDecimal)obj[i++]).longValue());
			area.setNome(((String)obj[i++]));
			
			conhec.setId(((BigDecimal)obj[i++]).longValue());
			conhec.setNome(((String)obj[i++]));
			conhec.setAreaAvaliacao(area);
			
			situacao.setId(((BigDecimal)obj[i++]).longValue());
			situacao.setDataCadastro((Date)obj[i++]);
			situacao.setTipo(new TipoSituacaoProposta());
			situacao.getTipo().setId(((BigDecimal)obj[i++]).longValue());
			situacao.getTipo().setNome(((String)obj[i++]));
			
			pessoa.setId(((BigDecimal)obj[i++]).longValue());
			pessoa.setNmPessoa(((String)obj[i++]));
			
			proposta.setAreaAvaliacao(area);
			proposta.setAreaConhecimento(conhec);
			proposta.setIntituicaoEnsino(propIES);
			proposta.setPrograma(programa);
			proposta.setModalidade(modalidade);
			proposta.setSituacao(situacao);
			proposta.setPessoa(pessoa);
			
			EntidadeAvaliativaProposta ent = new EntidadeAvaliativaProposta();
			ent.setContextoAvaliacao(new ContextoAvaliacao());
			ent.getContextoAvaliacao().setId(((BigDecimal)obj[i++]).longValue());
			ent.setId(((BigDecimal)obj[i++]).longValue());
			boolean ativo = (((BigDecimal)obj[i++]).longValue() == 1L) ? Boolean.TRUE : Boolean.FALSE;
			ent.setAtivo(ativo);
			ent.getContextoAvaliacao().setEtapaAvaliacao(new EtapaAvaliacao());
			ent.getContextoAvaliacao().getEtapaAvaliacao().setId(((BigDecimal)obj[i++]).longValue());
			ent.getContextoAvaliacao().getEtapaAvaliacao().setTipoEtapa(new TipoEtapa());
			ent.getContextoAvaliacao().getEtapaAvaliacao().getTipoEtapa().setId(((BigDecimal)obj[i++]).longValue());
			ent.getContextoAvaliacao().getEtapaAvaliacao().setSubtipoEtapa(new SubtipoEtapa());
			ent.getContextoAvaliacao().getEtapaAvaliacao().getSubtipoEtapa().setId(((BigDecimal)obj[i++]).longValue());
			ent.setPropostaPrograma(proposta);
			
			if (!propostas.containsKey(proposta))
				propostas.put(proposta, ent);
			
		}
		
		return propostas;
		
	}
}
