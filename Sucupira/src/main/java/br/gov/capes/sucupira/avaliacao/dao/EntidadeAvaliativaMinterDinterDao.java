package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.EntidadeAvaliativaMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.EntidadeAvaliativaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.minter_dinter.dominio.CoordenadorMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;

/**
 * Responsável realizar as consultas que diz respeito às entidades avaliativas de minter/dinter
 *
 * @author Thalisson Muriel
 *
 */
public class EntidadeAvaliativaMinterDinterDao extends GenericDao{
	
	/**
	 * Responsável por recuperar as {@link EntidadeAvaliativaMinterDinter} de acordo com o 
	 * contexto
	 * 
	 * @param idContexto
	 * @return
	 */
	public List<EntidadeAvaliativaMinterDinter> findEntidadesByContexto(Long idContexto){
		String sql = " SELECT proposta.id_proposta_minter_dinter, proposta.nr_prop_minter_dinter, " +
					 " proposta.an_prop_minter_dinter, programa.id_programa, programa.nm_programa, " +
					 " area.ID_AREA_AVALIACAO, area.NM_AREA_AVALIACAO, " +
					 " modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, " +
					"  situacao.id_situacao_prop_minter_dinter, situacao.dh_cadastro, " +
					"  tipoSituacao.id_prop_tp_situacao, tipoSituacao.nm_prop_tp_situacao, " +
					"  iesPromotora.id_instituicao_ensino AS idIesPromotora, " +
					"  iesPromotora.sg_instituicao_ensino AS siglaIesPromotora, "+
					"  pessoaIesPromotora.nm_pessoa AS nomePessoaIesPromotora, " +
					"  coordenadorIesPromotora.id_pessoa AS idCoordenadorIesPromotora, " +
					"  coordenadorIesPromotora.nm_pessoa AS nomeCoordenadorIesPromotora, " +
					"  iesReceptora.id_instituicao_ensino AS idIesReceptora, " +
					"  iesReceptora.sg_instituicao_ensino AS siglaIesReceptora, "+
					"  pessoaIesReceptora.nm_pessoa AS nomePessoaIesReceptora, " +
					"  coordenadorIesReceptora.id_pessoa AS idCoordenadorIesReceptora, " +
					"  coordenadorIesReceptora.nm_pessoa AS nomeCoordenadorIesReceptora, " +
					"  coordenadorIesReceptoraPre.ID_PESSOA AS idCoordenadorIesReceptoraPre, " +
					"  coordenadorIesReceptoraPre.nm_pessoa AS nomeCoordenadorIesReceptoraPre, " +
					"  entidade.id_entidade_aval_minter_dinter, entidade.in_ativo , contexto.id_contexto_avaliacao " +
					"  FROM ppg_minter_dinter.entidade_aval_minter_dinter entidade " +
					"	JOIN ppg_avaliacao.contexto_avaliacao contexto ON contexto.id_contexto_avaliacao = entidade.id_contexto_avaliacao " +
					"	JOIN ppg_minter_dinter.proposta_minter_dinter proposta ON proposta.id_proposta_minter_dinter = entidade.id_proposta_minter_dinter " +
					"	JOIN ppg_minter_dinter.situacao_prop_minter_dinter situacao ON situacao.id_situacao_prop_minter_dinter = proposta.id_situacao_prop_minter_dinter " +
					"	JOIN ppg_MINTER_DINTER.prop_tp_situacao tipoSituacao ON tipoSituacao.id_prop_tp_situacao = situacao.id_prop_tp_situacao " +
					"	JOIN ppg_gestao.programa_ppg programa ON proposta.id_programa = programa.id_programa " +
					"	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					"	JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO " +
					"	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					"	JOIN corporativo.instituicao_ensino iesPromotora ON proposta.id_ies_promotora = iesPromotora.id_instituicao_ensino " + 
					"	JOIN corporativo.pessoa pessoaIesPromotora ON iesPromotora.id_instituicao_ensino = pessoaIesPromotora.id_pessoa " +
					"	JOIN PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordPromotora ON proposta.ID_PROPOSTA_MINTER_DINTER = coordPromotora.ID_PROPOSTA_MINTER_DINTER " +
					"		AND coordPromotora.IN_COORDENADOR_PROMOTORA = :promotora " +
					"	JOIN corporativo.pessoa coordenadorIesPromotora	ON coordPromotora.ID_PESSOA = coordenadorIesPromotora.id_pessoa  " +
					"	JOIN corporativo.instituicao_ensino iesReceptora ON proposta.id_ies_receptora = iesReceptora.id_instituicao_ensino " + 
					"	JOIN corporativo.pessoa pessoaIesReceptora ON iesReceptora.id_instituicao_ensino = pessoaIesReceptora.id_pessoa " +
					"	JOIN PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordReceptora ON proposta.ID_PROPOSTA_MINTER_DINTER = coordReceptora.ID_PROPOSTA_MINTER_DINTER " +
					"		AND coordReceptora.IN_COORDENADOR_PROMOTORA <> :promotora " +
					"	LEFT JOIN corporativo.pessoa coordenadorIesReceptora ON coordReceptora.ID_PESSOA = coordenadorIesReceptora.id_pessoa " +
					"	LEFT JOIN corporativo_pre.pessoa coordenadorIesReceptoraPre ON coordReceptora.ID_PESSOA_FISICA_PRE = coordenadorIesReceptoraPre.ID_PESSOA " +
					" WHERE contexto.id_contexto_avaliacao = :idContexto";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idContexto", idContexto);
		q.setParameter("promotora", Boolean.TRUE);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<EntidadeAvaliativaMinterDinter> entidades = new ArrayList<EntidadeAvaliativaMinterDinter>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			PropostaMinterDinter proposta = new PropostaMinterDinter();
			proposta.inicializaDados();
			proposta.getSituacao().setTipo(new TipoSituacaoProjeto());

			proposta.setId(((BigDecimal)obj[i++]).longValue());
			proposta.setNumeroProposta(((BigDecimal)obj[i++]).longValue());
			proposta.setAnoProposta(((BigDecimal)obj[i++]).longValue());
			
			proposta.getPrograma().setId(((BigDecimal)obj[i++]).longValue());
			proposta.getPrograma().setNome((String)obj[i++]);
			proposta.getPrograma().setAreaConhecimento(new AreaConhecimento());
			proposta.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			proposta.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			proposta.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			proposta.getSituacao().setId(((BigDecimal)obj[i++]).longValue());
			proposta.getSituacao().setDataCadastro((Date)obj[i++]);
			proposta.getSituacao().getTipo().setId(((BigDecimal)obj[i++]).longValue());
			proposta.getSituacao().getTipo().setNome(((String)obj[i++]));
			
			proposta.getIesPromotora().setId(((BigDecimal)obj[i++]).longValue());
			proposta.getIesPromotora().setSgInstituicaoEnsino((String)obj[i++]);
			proposta.getIesPromotora().setNmPessoa((String)obj[i++]);
			
			Object idCoordPromotora = obj[i++];
			Object nmCoordPromotora = obj[i++];
			proposta.setCoordenadorPromotora(new CoordenadorMinterDinter());
			proposta.getCoordenadorPromotora().setPessoa(new PessoaFisica(((BigDecimal)idCoordPromotora).longValue()));
			proposta.getCoordenadorPromotora().getPessoa().setNmPessoa((String)nmCoordPromotora);
			
			proposta.getIesReceptora().setId(((BigDecimal)obj[i++]).longValue());
			proposta.getIesReceptora().setSgInstituicaoEnsino((String)obj[i++]);
			proposta.getIesReceptora().setNmPessoa((String)obj[i++]);
			
			Object idCoordReceptora = obj[i++];
			Object nmCoordReceptora = obj[i++];
			Object idCoordReceptoraPre = obj[i++];
			Object nmCoordReceptoraPre = obj[i++];
			proposta.setCoordenadorReceptora(new CoordenadorMinterDinter());
			if (ValidatorUtil.isNotEmpty(idCoordReceptora)){
				proposta.getCoordenadorReceptora().setPessoa(new PessoaFisica(((BigDecimal)idCoordReceptora).longValue()));
				proposta.getCoordenadorReceptora().getPessoa().setNmPessoa((String)nmCoordReceptora);
			} else {
				proposta.getCoordenadorReceptora().setPessoaFisicaPre(new PessoaFisicaPre());
				proposta.getCoordenadorReceptora().getPessoaFisicaPre().setId((((BigDecimal)idCoordReceptoraPre).longValue()));
				proposta.getCoordenadorReceptora().getPessoaFisicaPre().setNome((String)nmCoordReceptoraPre);
			}
			
			EntidadeAvaliativaMinterDinter entidade = new EntidadeAvaliativaMinterDinter();
			entidade.inicializaDados();
			
			entidade.setId(((BigDecimal)obj[i++]).longValue());
			entidade.setAtivo(parseBoolean(obj[i++]));
			entidade.getContextoAvaliacao().setId(((BigDecimal)obj[i++]).longValue());
			entidade.setProposta(proposta);
			
			entidades.add(entidade);
		}
		
		return entidades;
	}
	
	/**
	 * Verifica se existe proposta alterada de acordo com o contexto
	 * 
	 * @param idContexto
	 * @param idSituacao
	 * @return
	 */
	public Map<Long, Boolean> existePropostaAlteradaByContexto(List<Long> idContexto, Long idSituacao) {
		String sql = "SELECT contexto.id_contexto_avaliacao, COUNT(proposta.id_proposta_minter_dinter) " +
				"FROM ppg_minter_dinter.entidade_aval_minter_dinter entidade " +
				"JOIN ppg_avaliacao.contexto_avaliacao contexto " +
				"	ON contexto.id_contexto_avaliacao = entidade.id_contexto_avaliacao " +
				"JOIN ppg_minter_dinter.proposta_minter_dinter proposta " +
				"	ON proposta.id_proposta_minter_dinter = entidade.id_proposta_minter_dinter " +
				"JOIN ppg_minter_dinter.situacao_prop_minter_dinter situacao " +
				"	ON situacao.id_situacao_prop_minter_dinter = proposta.id_situacao_prop_minter_dinter " +
				"JOIN ppg_pcn.prop_tp_situacao tipoSituacao " +
				"	ON tipoSituacao.id_prop_tp_situacao = situacao.id_prop_tp_situacao  " +
				"WHERE "+SQLUtil.gerarStringIn("contexto.id_contexto_avaliacao", idContexto) +
				" AND tipoSituacao.id_prop_tp_situacao <> :situacao " +
				"GROUP BY contexto.id_contexto_avaliacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("situacao", idSituacao);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Map<Long, Boolean> mapaContextoPropostas = new HashMap<Long, Boolean>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			Long contexto = ((BigDecimal)obj[i++]).longValue();
			Long qntPropostas = ((BigDecimal)obj[i++]).longValue();
			
			if(!mapaContextoPropostas.containsKey(contexto))
				mapaContextoPropostas.put(contexto, qntPropostas > 0 ? Boolean.TRUE : Boolean.FALSE);
		}
		
		return mapaContextoPropostas;
	}
	
	/**
	 * Recupera as {@link PropostaMinterDinter} agrupando por instituição de ensino promotora
	 * 
	 * @param idContexto
	 * @return
	 */
	public Map <InstituicaoEnsino, List<PropostaMinterDinter>> findIesEntidadesByContexto (Long idContexto){
		String hql = "SELECT proposta " + 
				"FROM EntidadeAvaliativaMinterDinter entidade " +
				"JOIN entidade.contextoAvaliacao contexto " +
				"JOIN entidade.proposta proposta " +
				"WHERE contexto.id = :idContexto";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idContexto", idContexto);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<InstituicaoEnsino, List<PropostaMinterDinter>> mapaPropostas = new HashMap<InstituicaoEnsino, List<PropostaMinterDinter>>();
		
		for(Object obj : lista){
			PropostaMinterDinter proposta = (PropostaMinterDinter)obj;
			
			if(!mapaPropostas.containsKey(proposta.getIesPromotora()))
				mapaPropostas.put(proposta.getIesPromotora(), new ArrayList<PropostaMinterDinter>());
			
			mapaPropostas.get(proposta.getIesPromotora()).add(proposta);
		}
		
		return mapaPropostas;
	}
	
	/**
	 * Recupera uma {@link EntidadeAvaliativaMinterDinter} que esteja ativa de acordo com a 
	 * proposta e o tipo da etapa
	 * 
	 * @param idProposta
	 * @param idTipoEtapa
	 * @return
	 */
	public EntidadeAvaliativaMinterDinter findByPropostaTipoEtapa(long idProposta, long idTipoEtapa){
		try {
			String hql = "SELECT entidade " +
					"FROM EntidadeAvaliativaMinterDinter entidade " +
					"WHERE entidade.ativo = :ativo " +
					"AND entidade.proposta.id = :idProposta " +
					"AND entidade.contextoAvaliacao.etapaAvaliacao.tipoEtapa.id = :idTipoEtapa";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("ativo", Boolean.TRUE);
			q.setParameter("idProposta", idProposta);
			q.setParameter("idTipoEtapa", idTipoEtapa);
			
			EntidadeAvaliativaMinterDinter entidade = (EntidadeAvaliativaMinterDinter)q.getSingleResult();
			
			return entidade;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Recupera uma {@link EntidadeAvaliativaProposta} que esteja ativa de acordo com a proposta e o tipo da etapa.
	 * 
	 * @param idProposta
	 * @param idTipoEtapa
	 * @return
	 */
	public EntidadeAvaliativaMinterDinter findUltimaByPropostaTipoEtapa(long idProposta, Long idTipoEtapa){
		boolean whereTipoEtapa = (idTipoEtapa != null && idTipoEtapa > 0) ? Boolean.TRUE : Boolean.FALSE;
		
		try {
			String hql = "SELECT entidade " +
					"FROM EntidadeAvaliativaMinterDinter entidade " +
					"WHERE entidade.ativo = :ativo " +
					"AND entidade.proposta.id = :idProposta ";
			
			if (whereTipoEtapa)
				hql += "AND entidade.contextoAvaliacao.etapaAvaliacao.tipoEtapa.id = :idTipoEtapa ";
			
			hql += "ORDER BY entidade.id DESC";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("ativo", Boolean.FALSE);
			q.setParameter("idProposta", idProposta);
			
			if (whereTipoEtapa)
				q.setParameter("idTipoEtapa", idTipoEtapa);
			
			q.setMaxResults(1);
			
			EntidadeAvaliativaMinterDinter entidade = (EntidadeAvaliativaMinterDinter)q.getSingleResult();
			
			return entidade;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	public EntidadeAvaliativaMinterDinter findUltimaAnalise(long idProjeto, boolean ativa) {
		return findUltimaByPropostaTipoEtapa(idProjeto, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE, ativa);
	}
	
	public EntidadeAvaliativaMinterDinter findUltimaReconsideracao(long idProjeto, boolean ativa) {
		return findUltimaByPropostaTipoEtapa(idProjeto, TipoEtapa.RECONSIDERACAO, SubtipoEtapa.RECONSIDERACAO, ativa);
	}
	
	public EntidadeAvaliativaMinterDinter findUltimaHomologacaoReconsideracao(long idProjeto, boolean ativa) {
		return findUltimaByPropostaTipoEtapa(idProjeto, TipoEtapa.HOMOLOGACAO_RECONSIDERACAO, SubtipoEtapa.RECONSIDERACAO, ativa);
	}
	
	/**
	 * Recupera a ultima {@link EntidadeAvaliativaMinterDinter} que esteja de acordo com a 
	 * projeto, ativo ou não e o tipo da etapa
	 * 
	 * @param idProjeto
	 * @param idTipoEtapa
	 * @return
	 */
	public EntidadeAvaliativaMinterDinter findUltimaByPropostaTipoEtapa(long idProjeto, long idTipoEtapa, long idSubTipoEtapa, boolean ativa) {
		
		boolean whereTipoEtapa = ValidatorUtil.isNotEmpty(idTipoEtapa);
		boolean whereSubTipoEtapa = ValidatorUtil.isNotEmpty(idSubTipoEtapa);
		
		try {
			String hql = "SELECT entidade " +
					"FROM EntidadeAvaliativaMinterDinter entidade " +
					"WHERE entidade.ativo = :ativo " +
					" AND entidade.proposta.id = :idProjeto ";
			
			if (whereTipoEtapa)
				hql += "AND entidade.contextoAvaliacao.etapaAvaliacao.tipoEtapa.id = :idTipoEtapa ";
			
			if (whereSubTipoEtapa)
				hql += " AND entidade.contextoAvaliacao.etapaAvaliacao.subtipoEtapa.id = :idSubTipoEtapa ";
			
			hql += "ORDER BY entidade.id DESC";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("ativo", ativa);
			q.setParameter("idProjeto", idProjeto);
			
			if (whereTipoEtapa)
				q.setParameter("idTipoEtapa", idTipoEtapa);
			
			if (whereSubTipoEtapa)
				q.setParameter("idSubTipoEtapa", idSubTipoEtapa);
			
			q.setMaxResults(1);
			
			EntidadeAvaliativaMinterDinter entidade = (EntidadeAvaliativaMinterDinter)q.getSingleResult();
			
			return entidade;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Verifica se existem {@link PropostaMinterDinter} que sofreram alteração de situação na clientela
	 * 
	 * @param idContexto
	 * @param idSituacao
	 * @return
	 */
	public Map<ContextoAvaliacao,Boolean> existeProjetoAlteradaByContexto(Long tpEtapa, Long faseEtapa, Long idSituacao, boolean remocao) {
		
		String sql = " SELECT CON.ID_CONTEXTO_AVALIACAO, " +
					 " 		  COUNT(DISTINCT ent.ID_ENTIDADE_AVAL_MINTER_DINTER) " +
					 " FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO CON " +
					 "	JOIN PPG_MINTER_DINTER.ENTIDADE_AVAL_MINTER_DINTER ENT ON CON.ID_CONTEXTO_AVALIACAO = ENT.ID_CONTEXTO_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO " +
					 "	JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER PROP ON PROP.ID_PROPOSTA_MINTER_DINTER = ENT.ID_PROPOSTA_MINTER_DINTER " +
					 "	JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER SIT ON SIT.ID_SITUACAO_PROP_MINTER_DINTER = PROP.ID_SITUACAO_PROP_MINTER_DINTER " +
					 "	JOIN PPG_MINTER_DINTER.PROP_TP_SITUACAO TP_SIT ON TP_SIT.ID_PROP_TP_SITUACAO = SIT.ID_PROP_TP_SITUACAO " +
					 ", PPG_AVALIACAO.CONTEXTO_AVALIACAO contexto " +
					 "		JOIN PPG_MINTER_DINTER.ENTIDADE_AVAL_MINTER_DINTER entidade ON contexto.ID_CONTEXTO_AVALIACAO = entidade.ID_CONTEXTO_AVALIACAO ";
		
		sql += 	 " WHERE etapa.ID_TP_ETAPA = :tpEtapa " +
				 "	AND etapa.ID_SUBTP_ETAPA = :faseEtapa " +
				 " AND contexto.ID_CONTEXTO_AVALIACAO = con.ID_CONTEXTO_AVALIACAO ";
		if (!remocao){
			sql += " AND (TP_SIT.ID_PROP_TP_SITUACAO <> :situacao OR ENT.IN_ATIVO = :ativo) ";
		} else
			sql += " AND TP_SIT.ID_PROP_TP_SITUACAO <> :situacao ";

		sql += " HAVING COUNT(DISTINCT ent.ID_ENTIDADE_AVAL_MINTER_DINTER) = COUNT(DISTINCT entidade.ID_ENTIDADE_AVAL_MINTER_DINTER) " +
			   " GROUP BY CON.ID_CONTEXTO_AVALIACAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);

		q.setParameter("tpEtapa", tpEtapa);
		q.setParameter("faseEtapa", faseEtapa);
		q.setParameter("situacao", idSituacao);
		if (!remocao) q.setParameter("ativo", Boolean.FALSE);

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
	 * Responsável por recuperar as {@link EntidadeAvaliativaMinterDinter} de acordo com o 
	 * contexto
	 * 
	 * @param idContexto
	 * @return
	 */
	public Map<PropostaMinterDinter,EntidadeAvaliativaMinterDinter> findByContextoProjeto(Long idContexto, List<Long> idProjetos){
		String sql = " SELECT proposta.id_proposta_minter_dinter, proposta.nr_prop_minter_dinter, " +
					 " proposta.an_prop_minter_dinter, programa.id_programa, programa.nm_programa, " +
					 " area.ID_AREA_AVALIACAO, area.NM_AREA_AVALIACAO, " +
					 " modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, " +
					"  situacao.id_situacao_prop_minter_dinter, situacao.dh_cadastro, " +
					"  tipoSituacao.id_prop_tp_situacao, tipoSituacao.nm_prop_tp_situacao, " +
					"  iesPromotora.id_instituicao_ensino AS idIesPromotora, " +
					"  iesPromotora.sg_instituicao_ensino AS siglaIesPromotora, "+
					"  pessoaIesPromotora.nm_pessoa AS nomePessoaIesPromotora, " +
					"  coordenadorIesPromotora.id_pessoa AS idCoordenadorIesPromotora, " +
					"  coordenadorIesPromotora.nm_pessoa AS nomeCoordenadorIesPromotora, " +
					"  iesReceptora.id_instituicao_ensino AS idIesReceptora, " +
					"  iesReceptora.sg_instituicao_ensino AS siglaIesReceptora, "+
					"  pessoaIesReceptora.nm_pessoa AS nomePessoaIesReceptora, " +
					"  coordenadorIesReceptora.id_pessoa AS idCoordenadorIesReceptora, " +
					"  coordenadorIesReceptora.nm_pessoa AS nomeCoordenadorIesReceptora, " +
					"  coordenadorIesReceptoraPre.ID_PESSOA AS idCoordenadorIesReceptoraPre, " +
					"  coordenadorIesReceptoraPre.nm_pessoa AS nomeCoordenadorIesReceptoraPre, " +
					"  entidade.id_entidade_aval_minter_dinter, entidade.in_ativo , contexto.id_contexto_avaliacao " +
					"  FROM ppg_minter_dinter.entidade_aval_minter_dinter entidade " +
					"	JOIN ppg_avaliacao.contexto_avaliacao contexto ON contexto.id_contexto_avaliacao = entidade.id_contexto_avaliacao " +
					"	JOIN ppg_minter_dinter.proposta_minter_dinter proposta ON proposta.id_proposta_minter_dinter = entidade.id_proposta_minter_dinter " +
					"	JOIN ppg_minter_dinter.situacao_prop_minter_dinter situacao ON situacao.id_situacao_prop_minter_dinter = proposta.id_situacao_prop_minter_dinter " +
					"	JOIN ppg_MINTER_DINTER.prop_tp_situacao tipoSituacao ON tipoSituacao.id_prop_tp_situacao = situacao.id_prop_tp_situacao " +
					"	JOIN ppg_gestao.programa_ppg programa ON proposta.id_programa = programa.id_programa " +
					"	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					"	JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO " +
					"	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					"	JOIN corporativo.instituicao_ensino iesPromotora ON proposta.id_ies_promotora = iesPromotora.id_instituicao_ensino " + 
					"	JOIN corporativo.pessoa pessoaIesPromotora ON iesPromotora.id_instituicao_ensino = pessoaIesPromotora.id_pessoa " +
					"	JOIN PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordPromotora ON proposta.ID_PROPOSTA_MINTER_DINTER = coordPromotora.ID_PROPOSTA_MINTER_DINTER " +
					"		AND coordPromotora.IN_COORDENADOR_PROMOTORA = :promotora " +
					"	JOIN corporativo.pessoa coordenadorIesPromotora	ON coordPromotora.ID_PESSOA = coordenadorIesPromotora.id_pessoa  " +
					"	JOIN corporativo.instituicao_ensino iesReceptora ON proposta.id_ies_receptora = iesReceptora.id_instituicao_ensino " + 
					"	JOIN corporativo.pessoa pessoaIesReceptora ON iesReceptora.id_instituicao_ensino = pessoaIesReceptora.id_pessoa " +
					"	JOIN PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordReceptora ON proposta.ID_PROPOSTA_MINTER_DINTER = coordReceptora.ID_PROPOSTA_MINTER_DINTER " +
					"		AND coordReceptora.IN_COORDENADOR_PROMOTORA <> :promotora " +
					"	LEFT JOIN corporativo.pessoa coordenadorIesReceptora ON coordReceptora.ID_PESSOA = coordenadorIesReceptora.id_pessoa " +
					"	LEFT JOIN corporativo_pre.pessoa coordenadorIesReceptoraPre ON coordReceptora.ID_PESSOA_FISICA_PRE = coordenadorIesReceptoraPre.ID_PESSOA " +
					" WHERE contexto.id_contexto_avaliacao = :idContexto " +
					"	AND "+SQLUtil.gerarStringIn("proposta.ID_PROPOSTA_MINTER_DINTER", idProjetos);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idContexto", idContexto);
		q.setParameter("promotora", Boolean.TRUE);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Map<PropostaMinterDinter,EntidadeAvaliativaMinterDinter> entidades = new HashMap<PropostaMinterDinter, EntidadeAvaliativaMinterDinter>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			PropostaMinterDinter proposta = new PropostaMinterDinter();
			proposta.inicializaDados();
			proposta.getSituacao().setTipo(new TipoSituacaoProjeto());

			proposta.setId(((BigDecimal)obj[i++]).longValue());
			proposta.setNumeroProposta(((BigDecimal)obj[i++]).longValue());
			proposta.setAnoProposta(((BigDecimal)obj[i++]).longValue());
			
			proposta.getPrograma().setId(((BigDecimal)obj[i++]).longValue());
			proposta.getPrograma().setNome((String)obj[i++]);
			proposta.getPrograma().setAreaConhecimento(new AreaConhecimento());
			proposta.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			proposta.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			proposta.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			proposta.getSituacao().setId(((BigDecimal)obj[i++]).longValue());
			proposta.getSituacao().setDataCadastro((Date)obj[i++]);
			proposta.getSituacao().getTipo().setId(((BigDecimal)obj[i++]).longValue());
			proposta.getSituacao().getTipo().setNome(((String)obj[i++]));
			
			proposta.getIesPromotora().setId(((BigDecimal)obj[i++]).longValue());
			proposta.getIesPromotora().setSgInstituicaoEnsino((String)obj[i++]);
			proposta.getIesPromotora().setNmPessoa((String)obj[i++]);
			
			Object idCoordPromotora = obj[i++];
			Object nmCoordPromotora = obj[i++];
			proposta.setCoordenadorPromotora(new CoordenadorMinterDinter());
			proposta.getCoordenadorPromotora().setPessoa(new PessoaFisica(((BigDecimal)idCoordPromotora).longValue()));
			proposta.getCoordenadorPromotora().getPessoa().setNmPessoa((String)nmCoordPromotora);
			
			proposta.getIesReceptora().setId(((BigDecimal)obj[i++]).longValue());
			proposta.getIesReceptora().setSgInstituicaoEnsino((String)obj[i++]);
			proposta.getIesReceptora().setNmPessoa((String)obj[i++]);
			
			Object idCoordReceptora = obj[i++];
			Object nmCoordReceptora = obj[i++];
			Object idCoordReceptoraPre = obj[i++];
			Object nmCoordReceptoraPre = obj[i++];
			proposta.setCoordenadorReceptora(new CoordenadorMinterDinter());
			if (ValidatorUtil.isNotEmpty(idCoordReceptora)){
				proposta.getCoordenadorReceptora().setPessoa(new PessoaFisica(((BigDecimal)idCoordReceptora).longValue()));
				proposta.getCoordenadorReceptora().getPessoa().setNmPessoa((String)nmCoordReceptora);
			} else {
				proposta.getCoordenadorReceptora().setPessoaFisicaPre(new PessoaFisicaPre());
				proposta.getCoordenadorReceptora().getPessoaFisicaPre().setId((((BigDecimal)idCoordReceptoraPre).longValue()));
				proposta.getCoordenadorReceptora().getPessoaFisicaPre().setNome((String)nmCoordReceptoraPre);
			}
			
			EntidadeAvaliativaMinterDinter entidade = new EntidadeAvaliativaMinterDinter();
			entidade.inicializaDados();
			
			entidade.setId(((BigDecimal)obj[i++]).longValue());
			entidade.setAtivo(parseBoolean(obj[i++]));
			entidade.getContextoAvaliacao().setId(((BigDecimal)obj[i++]).longValue());
			entidade.setProposta(proposta);
			
			entidades.put(proposta, entidade);
		}
		
		return entidades;
	}
	
	public Map<ContextoAvaliacao,Boolean> existeFichaAvaliada(Long tpEtapa, Long faseEtapa) {
		
		String sql = " SELECT DISTINCT clientela.id_contexto_avaliacao, " +
				"      COUNT(DISTINCT preench.id_ficha_avaliacao_preenchida) " +
				" FROM ppg_avaliacao.contexto_avaliacao                 clientela " + 
				" JOIN ppg_avaliacao.etapa_avaliacao                    etapa ON etapa.id_etapa_avaliacao = clientela.id_etapa_avaliacao " + 
				" JOIN ppg_minter_dinter.entidade_aval_minter_dinter    entaval ON entaval.id_contexto_avaliacao = clientela.id_contexto_avaliacao " + 
				" JOIN ppg_minter_dinter.proposta_minter_dinter proposta ON proposta.id_proposta_minter_dinter = entaval.id_proposta_minter_dinter " + 
				" JOIN ppg_minter_dinter.ficha_avaliacao_minter_dinter fichaMD ON fichaMD.id_proposta_minter_dinter = proposta.id_proposta_minter_dinter " + 
				" JOIN ppg_avaliacao.ficha_avaliacao_preenchida         preench ON fichaMD.id_ficha_avaliacao_preenchida = preench.id_ficha_avaliacao_preenchida " + 
				" JOIN ppg_avaliacao.situacao_ficha_preenchida          sitfichapreenc ON sitfichapreenc.id_situacao_ficha_preenchida = preench.id_situacao_ficha_preenchida " + 
				" JOIN ppg_avaliacao.tp_situacao_ficha_preenchida       tpsitfichapreenc ON tpsitfichapreenc.id_tp_situacao_ficha_preenchid = sitfichapreenc.id_tp_situacao_ficha_preench" + 
				" WHERE etapa.id_tp_etapa = :tpEtapa " + 
				" AND etapa.id_subtp_etapa = :faseEtapa " +
				" GROUP by clientela.id_contexto_avaliacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tpEtapa", tpEtapa);
		q.setParameter("faseEtapa", faseEtapa);
			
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
	
	public Map<ContextoAvaliacao,Boolean> existeFichaAvaliadaReconsideracao(Long tpEtapa, Long faseEtapa) {
		
		String sql = "SELECT DISTINCT clientela.id_contexto_avaliacao, " +
				"      COUNT(DISTINCT preench.id_ficha_avaliacao_preenchida) " +
				" FROM ppg_avaliacao.contexto_avaliacao                 clientela " + 
				" JOIN ppg_avaliacao.etapa_avaliacao                    etapa ON etapa.id_etapa_avaliacao = clientela.id_etapa_avaliacao " + 
				" JOIN ppg_minter_dinter.entidade_aval_minter_dinter    entaval ON entaval.id_contexto_avaliacao = clientela.id_contexto_avaliacao " + 
				" JOIN ppg_minter_dinter.proposta_minter_dinter proposta ON proposta.id_proposta_minter_dinter = entaval.id_proposta_minter_dinter " + 
				" JOIN ppg_minter_dinter.ficha_avaliacao_minter_dinter fichaMD ON fichaMD.id_proposta_minter_dinter = proposta.id_proposta_minter_dinter " + 
				" JOIN ppg_avaliacao.ficha_avaliacao_preenchida         preench ON fichaMD.id_ficha_avaliacao_preenchida = preench.id_ficha_avaliacao_preenchida " + 
				" JOIN ppg_avaliacao.reconsideracao recons ON recons.id_ficha_avaliacao_preenchida = preench.id_ficha_avaliacao_preenchida " + 
				" JOIN ppg_avaliacao.situacao_ficha_preenchida          sitfichapreenc ON sitfichapreenc.id_situacao_ficha_preenchida = preench.id_situacao_ficha_preenchida " + 
				" JOIN ppg_avaliacao.tp_situacao_ficha_preenchida       tpsitfichapreenc ON tpsitfichapreenc.id_tp_situacao_ficha_preenchid = sitfichapreenc.id_tp_situacao_ficha_preench" + 
				" WHERE etapa.id_tp_etapa = :tpEtapa" + 
				" AND etapa.id_subtp_etapa = :faseEtapa " +
				" AND " + SQLUtil.gerarStringNotIn("sitfichapreenc.id_tp_situacao_ficha_preench", 
						Arrays.asList(TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO,
										TipoSituacaoFichaPreenchida.RECONSIDERACAO_ENVIADA))+
				" GROUP by clientela.id_contexto_avaliacao";

		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tpEtapa", tpEtapa);
		q.setParameter("faseEtapa", faseEtapa);
			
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
}