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
import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.StatusRecurso;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFicha;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

/**
 * Responsável realizar as consultas que diz respeito às reconsiderações das propostas
 * 
 * @author Thalisson Muriel
 *
 */
public class ReconsideracaoDao extends GenericDao{

	/**
	 * Verifica se já existe uma solicitação de {@link Reconsideracao} para a proposta
	 * 
	 * @param idFichaPreenchida
	 * @return
	 */
	public boolean existeReconsideracao(long idFichaPreenchida) {
		String hql = "SELECT COUNT(DISTINCT re.id) " +
				"FROM Reconsideracao re " +
				"WHERE re.preenchimentoFicha.id = :idFichaPreenchida";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idFichaPreenchida", idFichaPreenchida);
		
		return ((Long)q.getSingleResult()).longValue() > 0;
	}
	
	
	/**
	 * Método responsável por recuperar as reconsiderações de acordo com as
	 * {@link PropostaPrograma}
	 * 
	 * @param propostas
	 * @return
	 */
	public Map<Long, Reconsideracao> findReconsideracaoByPropostas(List<Long> propostas){
		String sql =" SELECT prop.ID_PROP_PROGRAMA ,recon.ID_RECONSIDERACAO, recon.IN_APROVADA_MESTRADO , " + 
					" recon.IN_APROVADA_MESTRADO_CTC, recon.VL_NOTA_MESTRADO , recon.VL_NOTA_MESTRADO_CTC , recon.IN_APROVADA_DOUTORADO,  " +
					" recon.IN_APROVADA_DOUTORADO_CTC, recon.VL_NOTA_DOUTORADO, recon.VL_NOTA_DOUTORADO_CTC " + 
					" FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProp " +
					" 	JOIN PPG_PCN.PROP_PROGRAMA prop ON fichaProp.id_prop_programa = prop.id_prop_programa " +
					" 	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreen ON fichaProp.id_ficha_avaliacao_preenchida = fichaPreen.id_ficha_avaliacao_preenchida " +
					" 	JOIN PPG_AVALIACAO.RECONSIDERACAO recon ON recon.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA " +
					" WHERE "+ SQLUtil.gerarStringIn("prop.ID_PROP_PROGRAMA", propostas) +
					" 	AND (SELECT COUNT(sit.ID_PROP_SITUACAO) FROM PPG_PCN.PROP_SITUACAO sit WHERE sit.ID_PROP_PROGRAMA = fichaProp.ID_PROP_PROGRAMA AND sit.ID_PROP_TP_SITUACAO = " + TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA + ") > 0 ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Map<Long, Reconsideracao> resultado = new HashMap<Long, Reconsideracao>();
		
		for (Object[] obj : result){
			int i = 0;
			
			Reconsideracao reconsideracao = new Reconsideracao();
			PropostaPrograma prop = new PropostaPrograma();
			
			prop.setId(((BigDecimal) obj[i++]).longValue());
			
			reconsideracao.setId(((BigDecimal) obj[i++]).longValue());
			reconsideracao.setAprovadaMestrado((((BigDecimal) obj[i++]).longValue()) == 0 ? Boolean.FALSE : Boolean.TRUE);
			reconsideracao.setAprovadaMestradoCtc((((BigDecimal) obj[i++]).longValue()) == 0 ? Boolean.FALSE : Boolean.TRUE);
			reconsideracao.setNotaMestrado(((BigDecimal) obj[i++]).longValue());
			reconsideracao.setNotaMestradoCtc(((BigDecimal) obj[i++]).longValue());
			reconsideracao.setAprovadaDoutorado((((BigDecimal) obj[i++]).longValue()) == 0 ? Boolean.FALSE : Boolean.TRUE);
			reconsideracao.setAprovadaDoutoradoCtc((((BigDecimal) obj[i++]).longValue()) == 0 ? Boolean.FALSE : Boolean.TRUE);
			reconsideracao.setNotaDoutorado(((BigDecimal) obj[i++]).longValue());
			reconsideracao.setNotaDoutoradoCtc(((BigDecimal) obj[i++]).longValue());
			
			if (!resultado.containsKey(prop.getId()))
				resultado.put(prop.getId(), reconsideracao);
		}
		
		return resultado;
		
	}
	
	/**
	 * Responsável por realizar uma {@link Reconsideracao} de proposta
	 * 
	 * @param proposta
	 * @return
	 */
	public Reconsideracao findReconsideracao(Object proposta){
		try {
			String hql = "SELECT r ";
			
			if(proposta instanceof PropostaPrograma)
				hql += "FROM FichaAvaliacaoProposta fp ";
			
			if(proposta instanceof PropostaMinterDinter)
				hql += "FROM FichaAvaliacaoMinterDinter fp ";
			
			hql += "JOIN fp.preenchimentoFicha preenchimentoFicha " +
				"JOIN fp.proposta proposta " +
				"JOIN preenchimentoFicha.reconsideracao r " +
				"WHERE proposta.id = :idProposta ";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idProposta", ((PersistDB)proposta).getId());
			
			return (Reconsideracao)q.getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
	}
	
	public Reconsideracao findByPreenchimentoFicha(long idPreenchimento){
		try{
			String hql = " SELECT r FROM Reconsideracao r WHERE r.preenchimentoFicha.id = :idPreenchimento";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idPreenchimento", idPreenchimento);
			
			return (Reconsideracao) q.getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Recupera a data da publicação do resultado de uma proposta
	 * 
	 * @param proposta
	 * @return
	 */
	public Date findDataSolicitacaoReconsideracao(Object proposta){
		if(ValidatorUtil.isEmpty(proposta)
			|| !(proposta instanceof PropostaPrograma
					|| proposta instanceof PropostaMinterDinter
					|| proposta instanceof FichaAvaliacaoPreenchida))
			return null;
		
		String sql = "SELECT f.dt_disponivel " +
				"FROM ppg_avaliacao.ficha_avaliacao_preenchida f ";
		
		if(proposta instanceof PropostaPrograma)
			sql +=	"JOIN ppg_avaliacao.ficha_avaliacao_proposta fp " +
					"	ON f.id_ficha_avaliacao_preenchida = fp.id_ficha_avaliacao_preenchida " +
					"JOIN ppg_pcn.prop_programa p " +
					"	ON fp.id_prop_programa = p.id_prop_programa " +
					"WHERE p.id_prop_programa = :idProposta";
		
		if(proposta instanceof PropostaMinterDinter)
			sql +=	"JOIN ppg_minter_dinter.ficha_avaliacao_minter_dinter fmd " +
					"	ON f.id_ficha_avaliacao_preenchida = fmd.id_ficha_avaliacao_preenchida " +
					"JOIN ppg_minter_dinter.proposta_minter_dinter pmd " +
					"	ON fmd.id_proposta_minter_dinter = pmd.id_proposta_minter_dinter " +
					"WHERE pmd.id_proposta_minter_dinter = :idProposta";
		
		if(proposta instanceof FichaAvaliacaoPreenchida)
			sql+= 	"WHERE f.id_ficha_avaliacao_preenchida = :idProposta";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProposta", ((PersistDB)proposta).getId());
		
		return (Date)q.getSingleResult();
	}
	
	private static class BaseQuery{
		static String from = "FROM PPG_AVALIACAO.RECONSIDERACAO recons " +
				"			JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preench ON recons.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA " +
				"			JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitFichaPreenc ON sitFichaPreenc.ID_SITUACAO_FICHA_PREENCHIDA = preench.ID_SITUACAO_FICHA_PREENCHIDA " +
				"			JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitFichaPreenc ON tpSitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCH " +
				"			JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea ON preench.ID_FICHA_AREA_AVALIACAO = fichaArea.ID_FICHA_AREA_AVALIACAO " +
				"			JOIN PPG_AVALIACAO.SITUACAO_FICHA_AREA_AVALIACAO sitFichaArea ON sitFichaArea.ID_SIT_FICHA_AREA_AVALIACAO = fichaArea.ID_SIT_FICHA_AREA_AVALIACAO " +
				"			JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON fichaArea.ID_FICHA_AVALIACAO = ficha.ID_FICHA_AVALIACAO " +
				"			JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapaFicha ON etapaFicha.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO AND etapaFicha.ID_TP_AVALIACAO = :tipoAval" +
				"			JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO clientela ON clientela.ID_AREA_AVALIACAO = fichaArea.ID_AREA_AVALIACAO " +
				"			JOIN CORPORATIVO.AREA_AVALIACAO area ON fichaArea.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO " +
				"			JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = ficha.ID_PROGRAMA_MODALIDADE " +
				"			JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = clientela.ID_ETAPA_AVALIACAO " +
				"			JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON periodo.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO ";
		
		static String joinAPCN = "	JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA entAval ON entAval.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
				"			JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = entAval.ID_PROP_PROGRAMA " +
				"				AND modalidade.ID_PROGRAMA_MODALIDADE = proposta.ID_PROGRAMA_MODALIDADE " +
				"				AND area.ID_AREA_AVALIACAO = proposta.ID_AREA_AVALIACAO " +
				"			JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON proposta.ID_PROP_PROGRAMA = propIes.ID_PROP_PROGRAMA AND propIes.IN_IES_PRINCIPAL = :principal " +
				"			JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO " +
				"			JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"			LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA " +
				"			JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta ON fichaProposta.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
				"				AND fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA " +
				"			JOIN PPG_PCN.PROP_SITUACAO sitProposta ON sitProposta.ID_PROP_SITUACAO = proposta.ID_PROP_SITUACAO " +
				" 			JOIN PPG_PCN.PROP_TP_SITUACAO tpSitProposta ON tpSitProposta.ID_PROP_TP_SITUACAO = sitProposta.ID_PROP_TP_SITUACAO ";
		
		static String joinAvaliacaoPrograma = 
				"			JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROGRAMA entAval ON entAval.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
				"			JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = entAval.ID_PROGRAMA " +
				"			JOIN corporativo.area_conhecimento areaC ON programa.id_area_conhecimento_atual = areaC.id_area_conhecimento " +
				"			JOIN PPG_GESTAO.programa_instituicao_ensino programaIes ON ( " +
				"				programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
				"				AND programaIes.IN_IES_PRINCIPAL = :principal" +
				"			) " + 
				"			JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
				"			JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"			JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaAvaliacaoPrograma ON ( " +
				"				fichaAvaliacaoPrograma.ID_PROGRAMA = programa.ID_PROGRAMA " +
				"				AND fichaAvaliacaoPrograma.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA " +
				"			) " +
				"			JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacaoPrograma ON ( " +
				"				avaliacaoPrograma.id_programa = programa.id_programa " +
				"				AND avaliacaoPrograma.ID_PERIODO_AVALIACAO = etapaFicha.ID_PERIODO_AVALIACAO " +
				"			) " +
				"			JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAvaliacaoPrograma ON situacaoAvaliacaoPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacaoPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA " +
				" 			JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAvaliacaoPrograma ON tpSituacaoAvaliacaoPrograma.ID_TP_SITUACAO_AVAL_PROG = situacaoAvaliacaoPrograma.ID_TP_SITUACAO_AVAL_PROG ";
		
		static String joinMinterDinter = "	JOIN PPG_MINTER_DINTER.ENTIDADE_AVAL_MINTER_DINTER entAval ON entAval.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
				"					JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER proposta ON proposta.ID_PROPOSTA_MINTER_DINTER = entAval.ID_PROPOSTA_MINTER_DINTER " +
				"					JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = proposta.ID_IES_PROMOTORA " +
				"					JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"					JOIN CORPORATIVO.INSTITUICAO_ENSINO iesR ON proposta.ID_IES_RECEPTORA = iesR.ID_INSTITUICAO_ENSINO" +
				"			 		JOIN CORPORATIVO.PESSOA pessoaIesR ON pessoaIesR.ID_PESSOA = iesR.ID_INSTITUICAO_ENSINO " +
				"					JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA " +
				"						AND modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
				"					JOIN PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProposta ON fichaProposta.ID_PROPOSTA_MINTER_DINTER = proposta.ID_PROPOSTA_MINTER_DINTER " +
				"						AND preench.ID_FICHA_AVALIACAO_PREENCHIDA = fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA " +
				"			 		JOIN PPG_GESTAO.TIPO_MINTER_DINTER tpMD ON tpMD.ID_TIPO_MINTER_DINTER = proposta.ID_TIPO_MINTER_DINTER " +
				"					JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER sitProposta ON sitProposta.ID_SITUACAO_PROP_MINTER_DINTER = proposta.ID_SITUACAO_PROP_MINTER_DINTER " +
				" 					JOIN PPG_MINTER_DINTER.PROP_TP_SITUACAO tpSitProposta ON tpSitProposta.ID_PROP_TP_SITUACAO = sitProposta.ID_PROP_TP_SITUACAO ";
		
	}
	
	/** Responsável por verificar se uma ficha está suspensa*/
	
	public boolean verificaSuspensaoAvaliacaoReconsideracaoGeral(long idFicha){
		String sql = " SELECT PROPOSTA.IN_SUSPENSA FROM PPG_AVALIACAO.ficha_avaliacao_proposta ficha " + 
		" JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = ficha.ID_PROP_PROGRAMA " +
		" WHERE ficha.ID_FICHA_AVALIACAO_PROPOSTA = :idFicha ";
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idFicha", idFicha);
		BigDecimal result = (BigDecimal) q.getSingleResult();
		boolean isSuspensa = result.intValue() == 0  ? false: true; 
		return isSuspensa;
		
	}
	/**
	 * Responsável por recuperar as fichas de avaliação
	 * 
	 * @param numero
	 * @param ano
	 * @param nomePrograma
	 * @param modalidade
	 * @param periodo
	 * @param etapa
	 * @param tipoAvaliacao
	 * @param relacionamento
	 * @param ies
	 * @param area
	 * @param situacaoFicha
	 * @param situacaoProp
	 * @param considerarClientelaValida
	 * @return
	 * @throws DAOException
	 */
	public List<AbstractFichaAvaliacao> findFichasAvaliacaoReconsideracaoGeral(Long numero, Integer ano, String nomePrograma, Long modalidade, 
			Long periodo, Long etapa, Long tipoAvaliacao, Long relacionamento,List<Long> ies, List<Long> area, List<Long> situacaoFicha, 
			List<Long> situacaoProp, boolean considerarClientelaValida, boolean homologacaoCTCOuListagemHomologacaoCTC, PaginacaoListagem paginacao, boolean estornoHomologacaoCtcMinterDinter) throws DAOException{
		
		boolean whereIes = ValidatorUtil.isNotEmpty(ies) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereModalidade = (modalidade != null && modalidade > 0 ? true : false);
		boolean whereArea = ValidatorUtil.isNotEmpty(area) ? true : false;
		boolean wherePeriodo = (periodo != null && periodo > 0 ? true : false);
		boolean whereEtapa = (etapa != null && etapa > 0 ? true : false);
		boolean whereSituacaoPreenchimento = (ValidatorUtil.isNotEmpty(situacaoFicha) ? true : false);
		boolean whereSituacaoProposta = (ValidatorUtil.isNotEmpty(situacaoProp) ? true : false);
		boolean whereNumProposta = (numero != null && ano != null && numero > 0 && ano > 0);
		boolean whereRelacionamento = (relacionamento != null && relacionamento > 0 ? true : false);
		
		String projecao = "";
		String sql = "";

		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS) {
			projecao = "	SELECT DISTINCT " +
					"				proposta.ID_PROP_PROGRAMA, " +
					"				proposta.NR_SOLICITACAO, " +
					"				proposta.AN_SOLICITACAO, " +
					"				ies.id_instituicao_ensino, " +
					"				ies.sg_instituicao_ensino, " +
					"				pessoaIes.nm_pessoa, " +
					"				programa.id_programa, " +
					"				programa.nm_programa, " +
					"				proposta.nm_programa AS nmProposta, " +
					"				modalidade.ID_PROGRAMA_MODALIDADE, " +
					"				modalidade.NM_PROGRAMA_MODALIDADE, " +
					"				area.ID_AREA_AVALIACAO," +
					"				area.nm_area_avaliacao, " +
					"				sitProposta.ID_PROP_SITUACAO, " +
					"				tpSitProposta.id_prop_tp_situacao, " +
					"				tpSitProposta.NM_PROP_TP_SITUACAO, " +
					"				fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA, " +
					" 				ficha.id_ficha_avaliacao, " +
					"				fichaArea.ID_FICHA_AREA_AVALIACAO, " +
					"				sitFichaArea.id_sit_ficha_area_avaliacao, " +
					"				sitFichaArea.tp_sit_ficha_area_avaliacao, " +
					"				recons.ID_RECONSIDERACAO, " +
					"				preench.id_ficha_avaliacao_preenchida, " +
					"				sitFichaPreenc.id_situacao_ficha_preenchida, " +
					"				sitFichaPreenc.id_relacionamento," +
					"				tpSitFichaPreenc.id_tp_situacao_ficha_preenchid, " +
					"				tpSitFichaPreenc.ds_tp_situacao_ficha_preenchid ";
			
			sql = BaseQuery.from + BaseQuery.joinAPCN;
			
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS) {
			projecao = " SELECT DISTINCT ficha.id_ficha_avaliacao, " +
					" ficha.NM_FICHA_AVALIACAO, " +
					" programa.ID_PROGRAMA, " +
					" programa.NM_PROGRAMA, " +
					" programa.CD_PROGRAMA_PPG, " +
					" ies.id_instituicao_ensino, " +
					" ies.sg_instituicao_ensino, " +
					" pessoaIes.nm_pessoa, " +
					" areaC.ID_AREA_CONHECIMENTO, " +
					" areaC.NM_AREA_CONHECIMENTO, " +
					" area.id_area_avaliacao, " +
					" area.nm_area_avaliacao, " +
					" modalidade.ID_PROGRAMA_MODALIDADE, " +
					" modalidade.NM_PROGRAMA_MODALIDADE, " +
					" avaliacaoPrograma.ID_AVALIACAO_PROGRAMA, " +
					" situacaoAvaliacaoPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA, " +
					" tpSituacaoAvaliacaoPrograma.ID_TP_SITUACAO_AVAL_PROG, " +
					" tpSituacaoAvaliacaoPrograma.DS_TP_SITUACAO_AVAL_PROG, " +
					" sitFichaArea.id_sit_ficha_area_avaliacao, " +
					" sitFichaArea.tp_sit_ficha_area_avaliacao, " +
					" fichaAvaliacaoPrograma.id_ficha_avaliacao_preenchida, " +
					" sitFichaPreenc.id_situacao_ficha_preenchida, " +
					" tpSitFichaPreenc.id_tp_situacao_ficha_preenchid, " +
					" tpSitFichaPreenc.ds_tp_situacao_ficha_preenchid, " +
					" sitFichaPreenc.id_relacionamento, " +
					" fichaAvaliacaoPrograma.ID_FICHA_AVALIACAO_PROGRAMA," +
					" recons.ID_RECONSIDERACAO ";
			
			sql = BaseQuery.from + BaseQuery.joinAvaliacaoPrograma;
			
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER) {
			projecao = "	SELECT DISTINCT proposta.id_proposta_minter_dinter, " +
					"					   proposta.nr_prop_minter_dinter, " +
					"					   proposta.an_prop_minter_dinter, " +
					"					   tpMD.ID_TIPO_MINTER_DINTER, " +
					"					   tpMD.DS_TIPO_MINTER_DINTER, " +
					"					   tpMD.SG_TIPO_MINTER_DINTER, " +
					"					   ies.id_instituicao_ensino, " +
					"					   ies.sg_instituicao_ensino, " +
					"					   pessoaIes.nm_pessoa, " +
					"					   iesR.id_instituicao_ensino AS idIesR, " +
					"					   iesR.sg_instituicao_ensino AS sgIesR, " +
					"					   pessoaIesR.nm_pessoa AS nmIesR, " +
					"					   programa.id_programa, " +
					"					   programa.nm_programa, " +
					"					   modalidade.ID_PROGRAMA_MODALIDADE, " +
					"					   modalidade.NM_PROGRAMA_MODALIDADE, " +
					"					   area.ID_AREA_AVALIACAO," +
					"					   area.nm_area_avaliacao, " +
					"					   sitProposta.ID_SITUACAO_PROP_MINTER_DINTER, " +
					"					   tpSitProposta.id_prop_tp_situacao, " +
					"					   tpSitProposta.NM_PROP_TP_SITUACAO, " +
					"					   fichaProposta.id_ficha_aval_minter_dinter, " +
					"					   ficha.id_ficha_avaliacao, " +
					"					   fichaArea.ID_FICHA_AREA_AVALIACAO, " +
					"					   sitFichaArea.id_sit_ficha_area_avaliacao, " +
					"					   sitFichaArea.tp_sit_ficha_area_avaliacao, " +
					"					   recons.ID_RECONSIDERACAO, " +
					"					   preench.id_ficha_avaliacao_preenchida, " +
					"					   sitFichaPreenc.id_situacao_ficha_preenchida, " +
					"					   sitFichaPreenc.id_relacionamento, " +
					"					   tpSitFichaPreenc.id_tp_situacao_ficha_preenchid, " +
					"					   tpSitFichaPreenc.ds_tp_situacao_ficha_preenchid "; 
			sql = BaseQuery.from + BaseQuery.joinMinterDinter;
			
		} else
			throw new DAOException("Não é possível realizar a consulta sem um tipo de avaliação válido.");
		
		sql += " WHERE ficha.IN_ATIVO = :fichaAtiva " +
					 " AND sitFichaArea.TP_SIT_FICHA_AREA_AVALIACAO = :chancelada " +
					 " AND ( " +
					 "	etapa.ID_TP_ETAPA = :tpRecon " +
					 "	OR ( " +
					 "		etapa.ID_TP_ETAPA = :tpCTC " +
					 "		AND etapa.ID_SUBTP_ETAPA = :subtpRecon " +
					 "	) " +
					 " ) " +
					 " AND periodo.ID_TP_AVALIACAO = :tipoAval ";
		
		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS) {
			if (whereNumProposta)
				sql += " AND proposta.nr_solicitacao = :numeroProposta AND proposta.an_solicitacao = :anoProposta ";
			
			if (wherePrograma) {
				sql += " AND ( " + 
									SQLUtil.gerarLikeSemAcentos("proposta.nm_programa", "'%' || :nomePrograma || '%'") + 
									" OR " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + 
							 " ) ";
			}
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS) {
			if(wherePrograma){
				sql += " AND ( " + 
									SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + 
									" OR " + SQLUtil.gerarLikeSemAcentos("programa.cd_programa_ppg", "'%' || :nomePrograma || '%'") + 
							 " ) ";
			}
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER) {
			if (whereNumProposta){
				sql += " AND proposta.nr_prop_minter_dinter = :numeroProposta " +
							 " AND proposta.an_prop_minter_dinter = :anoProposta ";
			}
			if(wherePrograma)
				sql += " AND " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + " ";
		}
		
		if (whereArea)
			sql += " AND " + SQLUtil.gerarStringIn("area.ID_AREA_AVALIACAO", area);
		
		if (whereIes)
			sql += " AND " + SQLUtil.gerarStringIn("ies.ID_INSTITUICAO_ENSINO", ies);
		
		if (whereSituacaoProposta){
			if(tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS){
				sql += " AND " + SQLUtil.gerarStringIn("tpSituacaoAvaliacaoPrograma.ID_TP_SITUACAO_AVAL_PROG", situacaoProp);
			}else{
				sql += " AND " + SQLUtil.gerarStringIn("tpSitProposta.id_prop_tp_situacao", situacaoProp);
			}
		}
		
		if (whereSituacaoPreenchimento)
			sql += " AND " + SQLUtil.gerarStringIn("tpSitFichaPreenc.id_tp_situacao_ficha_preenchid", situacaoFicha);
		
		if(wherePeriodo)
			sql += " AND periodo.ID_PERIODO_AVALIACAO = :idPeriodo ";
		
		if (whereEtapa)
			sql += " AND etapa.ID_ETAPA_AVALIACAO = :etapa ";
		
		if (whereRelacionamento){
			if (homologacaoCTCOuListagemHomologacaoCTC)
				sql += " AND EXISTS (SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO relContexto " +
						"			 WHERE relContexto.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
						"				AND relContexto.ID_RELACIONAMENTO = :rel" +
						"				AND relContexto.IN_RELATOR_CTC = :relator) ";
			else
				sql += " AND EXISTS (SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO relContexto " +
						"			 WHERE relContexto.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
						"				AND relContexto.ID_RELACIONAMENTO = :rel) ";
		}
		
		if (whereModalidade)
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		
		if (considerarClientelaValida && !estornoHomologacaoCtcMinterDinter) {
			sql += " AND ( " +
					 	 "	clientela.dh_inicio_contexto <= :hoje " +
					 	 "	AND clientela.dh_fim_contexto >= :hoje " +
					 	 " ) " +
					 	 " AND entAval.IN_ATIVO = :ativo ";
		}
		
		if (considerarClientelaValida && estornoHomologacaoCtcMinterDinter) {
			sql += " AND ( " +
					 	 "	clientela.dh_inicio_contexto <= :hoje " +
					 	 "	AND clientela.dh_fim_contexto >= :hoje " +
					 	 " ) ";
		}
		
		Query q = getEntityManager().createNativeQuery(projecao + sql);
		
		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS || tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS)
			q.setParameter("principal", Boolean.TRUE);
		
		q.setParameter("fichaAtiva", Boolean.TRUE);
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		q.setParameter("tipoAval", tipoAvaliacao);
		q.setParameter("tpRecon", TipoEtapa.RECONSIDERACAO);
		q.setParameter("tpCTC", TipoEtapa.HOMOLOGACAO_CTC);
		q.setParameter("subtpRecon", SubtipoEtapa.RECONSIDERACAO);
		
		if (wherePeriodo)
			q.setParameter("idPeriodo", periodo);
		
		if (whereEtapa)
			q.setParameter("etapa", etapa);
		
		if (whereRelacionamento)
			q.setParameter("rel", relacionamento);
		
		if(whereModalidade)
			q.setParameter("idModalidade", modalidade);
		
		if (whereNumProposta) {
			q.setParameter("numeroProposta", numero);
			q.setParameter("anoProposta", ano);
		}
		
		if (wherePrograma)
			q.setParameter("nomePrograma", nomePrograma);
		
		if (considerarClientelaValida && !estornoHomologacaoCtcMinterDinter){
			q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
			q.setParameter("ativo", Boolean.TRUE);
		}
		
		if(considerarClientelaValida && estornoHomologacaoCtcMinterDinter)
			q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
		
		if (homologacaoCTCOuListagemHomologacaoCTC)
			q.setParameter("relator", Boolean.TRUE);
		
		if(tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER && (homologacaoCTCOuListagemHomologacaoCTC || estornoHomologacaoCtcMinterDinter))
			q.setParameter("tpRecon", TipoEtapa.HOMOLOGACAO_RECONSIDERACAO);
			
		if (paginacao != null && tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS) {
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT fichaAvaliacaoPrograma.ID_FICHA_AVALIACAO_PROGRAMA) " + sql);
			
			qCount.setParameter("principal", Boolean.TRUE);
			
			qCount.setParameter("fichaAtiva", Boolean.TRUE);
			qCount.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
			qCount.setParameter("tipoAval", tipoAvaliacao);
			qCount.setParameter("tpRecon", TipoEtapa.RECONSIDERACAO);
			qCount.setParameter("tpCTC", TipoEtapa.HOMOLOGACAO_CTC);
			qCount.setParameter("subtpRecon", SubtipoEtapa.RECONSIDERACAO);
			
			if (wherePeriodo)
				qCount.setParameter("idPeriodo", periodo);

			if (whereEtapa)
				qCount.setParameter("etapa", etapa);
			
			if (whereRelacionamento)
				qCount.setParameter("rel", relacionamento);
			
			if (whereModalidade)
				qCount.setParameter("idModalidade", modalidade);
			
			if (whereNumProposta) {
				qCount.setParameter("numeroProposta", numero);
				qCount.setParameter("anoProposta", ano);
			}
			
			if (wherePrograma)
				qCount.setParameter("nomePrograma", nomePrograma);
			
			if (considerarClientelaValida){
				qCount.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
				qCount.setParameter("ativo", Boolean.TRUE);
			}
			
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		} else if (paginacao != null && tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER) {
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT proposta.id_proposta_minter_dinter) " + sql);
			
			qCount.setParameter("fichaAtiva", Boolean.TRUE);
			qCount.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
			qCount.setParameter("tipoAval", tipoAvaliacao);
			
			if(homologacaoCTCOuListagemHomologacaoCTC || estornoHomologacaoCtcMinterDinter)
				qCount.setParameter("tpRecon", TipoEtapa.HOMOLOGACAO_RECONSIDERACAO);
			else 
				qCount.setParameter("tpRecon", TipoEtapa.RECONSIDERACAO);
			
			qCount.setParameter("tpCTC", TipoEtapa.HOMOLOGACAO_CTC);
			qCount.setParameter("subtpRecon", SubtipoEtapa.RECONSIDERACAO);
			
			if (wherePeriodo)
				qCount.setParameter("idPeriodo", periodo);

			if (whereEtapa)
				qCount.setParameter("etapa", etapa);
			
			if (whereRelacionamento)
				qCount.setParameter("rel", relacionamento);
			
			if (whereModalidade)
				qCount.setParameter("idModalidade", modalidade);
			
			if (whereNumProposta) {
				qCount.setParameter("numeroProposta", numero);
				qCount.setParameter("anoProposta", ano);
			}
			
			if (wherePrograma)
				qCount.setParameter("nomePrograma", nomePrograma);
			
			if (considerarClientelaValida && !estornoHomologacaoCtcMinterDinter) {
				qCount.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
				qCount.setParameter("ativo", Boolean.TRUE);
			}
			
			if(considerarClientelaValida && estornoHomologacaoCtcMinterDinter)
				qCount.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
			
			if (homologacaoCTCOuListagemHomologacaoCTC)
				qCount.setParameter("relator", Boolean.TRUE);
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		} else if (paginacao != null && tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS) {
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA) " + sql);
			qCount.setParameter("principal", Boolean.TRUE);
			
			qCount.setParameter("fichaAtiva", Boolean.TRUE);
			qCount.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
			qCount.setParameter("tipoAval", tipoAvaliacao);
			qCount.setParameter("tpCTC", TipoEtapa.HOMOLOGACAO_CTC);
			qCount.setParameter("subtpRecon", SubtipoEtapa.RECONSIDERACAO);
			
			if(tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS && homologacaoCTCOuListagemHomologacaoCTC)
				qCount.setParameter("tpRecon", TipoEtapa.HOMOLOGACAO_RECONSIDERACAO);
			else 
				qCount.setParameter("tpRecon", TipoEtapa.RECONSIDERACAO);
			if (wherePeriodo)
				qCount.setParameter("idPeriodo", periodo);
			if (whereEtapa)
				qCount.setParameter("etapa", etapa);
			
			if (whereRelacionamento)
				qCount.setParameter("rel", relacionamento);
			
			if (whereModalidade)
				qCount.setParameter("idModalidade", modalidade);
			
			if (whereNumProposta) {
				qCount.setParameter("numeroProposta", numero);
				qCount.setParameter("anoProposta", ano);
			}
			
			if (wherePrograma)
				qCount.setParameter("nomePrograma", nomePrograma);
			
			if (considerarClientelaValida){
				qCount.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
				qCount.setParameter("ativo", Boolean.TRUE);
			}
			
			if (homologacaoCTCOuListagemHomologacaoCTC)
				qCount.setParameter("relator", Boolean.TRUE);
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}		
		
		List<AbstractFichaAvaliacao> listaFichas = new ArrayList<AbstractFichaAvaliacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for (Object[] obj : result) {
			
			AbstractFichaAvaliacao ficha = montarFicha(obj, tipoAvaliacao).getFirst();
			
			if (ValidatorUtil.isNotEmpty(ficha) && !listaFichas.contains(ficha)){
				listaFichas.add(ficha);
			}
		}
		
		return listaFichas;
	}
	
	/**
	 * Recupera a quantidade de fichas de Reconsideração
	 * 
	 * @param idRelacionamento
	 * @param tipoAvaliacao
	 * @return
	 * @throws DAOException
	 */
	public long qntFichasReconsideracao(Long idPessoa , Long tipoAvaliacao) throws DAOException{

		String query = "";
		
		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS) {
			query = " SELECT COUNT(DISTINCT fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA) " + 
					BaseQuery.from + 
					BaseQuery.joinAPCN;
		
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS){
			query = " SELECT COUNT(DISTINCT fichaAvaliacaoPrograma.id_ficha_avaliacao_programa) " + 
					BaseQuery.from + 
					BaseQuery.joinAvaliacaoPrograma;
			
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER){
			query = " SELECT COUNT(DISTINCT fichaProposta.id_ficha_aval_minter_dinter) " + 
					BaseQuery.from + 
					BaseQuery.joinMinterDinter;
			
		} else {
			throw new DAOException("Não é possível realizar a consulta sem um tipo de avaliação válido.");
		}
		
		query += " WHERE ficha.IN_ATIVO = :fichaAtiva " +
				"			AND sitFichaArea.TP_SIT_FICHA_AREA_AVALIACAO = :chancelada " +
				"			AND etapa.ID_TP_ETAPA = :tipoEtapa " +
				"			AND tpSitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCHID IN  ( 10,2,3,4 )" +
				" 		    AND periodo.ID_TP_AVALIACAO = :tipoAval " +
				"			AND ( " +
				"				clientela.dh_inicio_contexto <= :hoje " +
				"				AND clientela.dh_fim_contexto >= :hoje " +
				"			) " +
				"			AND entAval.IN_ATIVO = :ativo "+
				" AND EXISTS (SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO relContexto " +
				"				JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = relContexto.ID_RELACIONAMENTO " +
				"				JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
				"				JOIN CORPORATIVO.PESSOA pessoaConsultor ON pessoaConsultor.ID_PESSOA = subPapel.ID_PESSOA " +
				"			 WHERE relContexto.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
				"				AND pessoaConsultor.ID_PESSOA = :pessoaConsultor ) ";
		
		if(tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS){
			query += " AND tpSituacaoAvaliacaoPrograma.ID_TP_SITUACAO_AVAL_PROG IN (:pendenteReconMerito) ";
		}else{
			query += " AND tpSitProposta.id_prop_tp_situacao IN (:pendenteAvaliacaoRecon) ";
		}
		
		Query q = getEntityManager().createNativeQuery(query);
		
		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS || tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS){
			q.setParameter("principal", Boolean.TRUE);
		}
		
		q.setParameter("fichaAtiva", Boolean.TRUE);
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		q.setParameter("tipoEtapa", TipoEtapa.RECONSIDERACAO);
		q.setParameter("tipoAval", tipoAvaliacao);
		q.setParameter("pessoaConsultor", idPessoa);
		q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
		q.setParameter("ativo", Boolean.TRUE);
		
		if(tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS){
			q.setParameter("pendenteReconMerito", TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO);
		}else{
			q.setParameter("pendenteAvaliacaoRecon", TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO);
		}
		
		return ((BigDecimal) q.getSingleResult()).longValue();
		
	}
	
	/**
	 * Recupera a quantidade de fichas de Reconsideração Curso Novo
	 * 
	 * @param idRelacionamento
	 * @param tipoAvaliacao
	 * @return
	 * @throws DAOException
	 */
	public long qntFichasReconsideracaoCursoNovo(Long idPessoa , Long tipoAvaliacao) throws DAOException{

		String query = "";
		
		query = " SELECT COUNT(DISTINCT fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA) " + 
					BaseQuery.from + 
					BaseQuery.joinAPCN;

		query += " WHERE ficha.IN_ATIVO = :fichaAtiva " +
				"			AND sitFichaArea.TP_SIT_FICHA_AREA_AVALIACAO = :chancelada " +
				" AND ( " +
				"	        etapa.ID_TP_ETAPA = :tipoEtapa " +
				"	OR ( " +
				"		etapa.ID_TP_ETAPA = :tpCTC " +
				"		AND etapa.ID_SUBTP_ETAPA = :subtpRecon " +
				"	     ) " +
				"          ) " +
				"			AND tpSitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCHID IN  (2,3)" +
				" 		    AND periodo.ID_TP_AVALIACAO = :tipoAval " +
				"			AND ( " +
				"				clientela.dh_inicio_contexto <= :hoje " +
				"				AND clientela.dh_fim_contexto >= :hoje " +
				"			) " +
				"			AND entAval.IN_ATIVO = :ativo "+
				" AND EXISTS (SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO relContexto " +
				"				JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = relContexto.ID_RELACIONAMENTO " +
				"				JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
				"				JOIN CORPORATIVO.PESSOA pessoaConsultor ON pessoaConsultor.ID_PESSOA = subPapel.ID_PESSOA " +
				"			 WHERE relContexto.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
				"				AND pessoaConsultor.ID_PESSOA = :pessoaConsultor ) ";
		
		if(tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS){
			query += " AND tpSituacaoAvaliacaoPrograma.ID_TP_SITUACAO_AVAL_PROG IN (:pendenteReconMerito) ";
		}else{
			query += " AND tpSitProposta.id_prop_tp_situacao IN (:pendenteAvaliacaoRecon) ";
		}
		
		Query q = getEntityManager().createNativeQuery(query);
		
		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS || tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS){
			q.setParameter("principal", Boolean.TRUE);
		}
		
		q.setParameter("fichaAtiva", Boolean.TRUE);
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		q.setParameter("tipoEtapa", TipoEtapa.RECONSIDERACAO);
		q.setParameter("tpCTC", TipoEtapa.HOMOLOGACAO_CTC);
		q.setParameter("subtpRecon", SubtipoEtapa.RECONSIDERACAO);
		q.setParameter("tipoAval", tipoAvaliacao);
		q.setParameter("pessoaConsultor", idPessoa);
		q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
		q.setParameter("ativo", Boolean.TRUE);
		
		if(tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS){
			q.setParameter("pendenteReconMerito", TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO);
		}else{
			q.setParameter("pendenteAvaliacaoRecon", TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO);
		}
		
		return ((BigDecimal) q.getSingleResult()).longValue();
		
	}
	
	private static class BaseQueryPublicacao {
		static String fromBase = "FROM PPG_AVALIACAO.RECONSIDERACAO recons  " +
				"			JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preench ON recons.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA  " +
				"			JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitFichaPreenc ON sitFichaPreenc.ID_SITUACAO_FICHA_PREENCHIDA = preench.ID_SITUACAO_FICHA_PREENCHIDA  " +
				"			JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitFichaPreenc ON tpSitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCH  " +
				"			JOIN PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea ON preench.ID_FICHA_AREA_AVALIACAO = fichaArea.ID_FICHA_AREA_AVALIACAO  " +
				"			JOIN PPG_AVALIACAO.SITUACAO_FICHA_AREA_AVALIACAO sitFichaArea ON sitFichaArea.ID_SIT_FICHA_AREA_AVALIACAO = fichaArea.ID_SIT_FICHA_AREA_AVALIACAO  " +
				"			JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON preench.ID_FICHA_AVALIACAO = ficha.ID_FICHA_AVALIACAO AND fichaArea.ID_FICHA_AVALIACAO = ficha.ID_FICHA_AVALIACAO " +
				"			JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapaFicha ON etapaFicha.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO ";
		
		static String joinAPCN = "JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta ON fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA  " +
				"			   JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA  " +
				"			   JOIN CORPORATIVO.AREA_AVALIACAO area ON proposta.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO  " +
				"			   JOIN CORPORATIVO.AREA_AVALIACAO areaSubmissao ON proposta.ID_AREA_AVALIACAO_SUBMISSAO = areaSubmissao.ID_AREA_AVALIACAO  " +
				"			   JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = proposta.ID_PROGRAMA_MODALIDADE   " +
				"			   JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON proposta.ID_PROP_PROGRAMA = propIes.ID_PROP_PROGRAMA AND propIes.IN_IES_PRINCIPAL = :principal  " +
				"			   JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO  " +
				"			   LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA  " +
				"			   JOIN PPG_PCN.PROP_SITUACAO sitProposta ON sitProposta.ID_PROP_SITUACAO = proposta.ID_PROP_SITUACAO   " +
				"			   JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO  " +
				"			   JOIN CORPORATIVO.PESSOA pessoaCoord ON pessoaCoord.ID_PESSOA = proposta.ID_PESSOA_FISICA_COORDENADOR " +
				"			   JOIN PPG_PCN.PROP_TP_SITUACAO tpSitProposta ON tpSitProposta.ID_PROP_TP_SITUACAO = sitProposta.ID_PROP_TP_SITUACAO ";
		
		static String joinMD = "JOIN PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProposta ON fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA" +
				"			 JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER proposta ON proposta.ID_PROPOSTA_MINTER_DINTER = fichaProposta.ID_PROPOSTA_MINTER_DINTER" +
				"			 JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA" +
				"			 JOIN PPG_GESTAO.TIPO_MINTER_DINTER tpMD ON tpMD.ID_TIPO_MINTER_DINTER = proposta.ID_TIPO_MINTER_DINTER " +
				"			 JOIN CORPORATIVO.AREA_CONHECIMENTO areaCon ON areaCon.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL" +
				"			 JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaCon.ID_AREA_AVALIACAO" +
				"			 JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON programa.ID_PROGRAMA_MODALIDADE = modalidade.ID_PROGRAMA_MODALIDADE" +
				"			 JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON proposta.ID_IES_PROMOTORA = ies.ID_INSTITUICAO_ENSINO" +
				"			 JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"			 JOIN CORPORATIVO.INSTITUICAO_ENSINO iesR ON proposta.ID_IES_RECEPTORA = iesR.ID_INSTITUICAO_ENSINO" +
				"			 JOIN CORPORATIVO.PESSOA pessoaIesR ON pessoaIesR.ID_PESSOA = iesR.ID_INSTITUICAO_ENSINO " +
				"			 JOIN CORPORATIVO.RELACIONAMENTO_PROGRAMA_IES relProgIes ON relProgIes.ID_PROGRAMA_SNPG = programa.ID_PROGRAMA " +
				"				AND (relProgIes.DT_FIM_VIGENCIA IS NULL OR relProgIes.DT_FIM_VIGENCIA >= :hoje ) " +
				"			 JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = relProgIes.ID_RELACIONAMENTO " +
				"			 JOIN CORPORATIVO.PAPEL_PESSOA papel ON papel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
				"			 JOIN CORPORATIVO.PESSOA pessoaCoord ON pessoaCoord.ID_PESSOA = papel.ID_PESSOA " +
				"			 JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER sitProposta ON sitProposta.ID_SITUACAO_PROP_MINTER_DINTER = proposta.ID_SITUACAO_PROP_MINTER_DINTER" +
				"			 JOIN PPG_PCN.PROP_TP_SITUACAO tpSitProposta ON tpSitProposta.ID_PROP_TP_SITUACAO = sitProposta.ID_PROP_TP_SITUACAO";
		
		static String joinAP = " JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaAvaliacaoPrograma ON fichaAvaliacaoPrograma.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA " +
				"			 JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacaoPrograma ON avaliacaoPrograma.ID_PROGRAMA = fichaAvaliacaoPrograma.ID_PROGRAMA AND avaliacaoPrograma.ID_PERIODO_AVALIACAO = etapaFicha.ID_PERIODO_AVALIACAO" +
				"			 JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacaoAvaliacaoPrograma ON situacaoAvaliacaoPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacaoPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA " +
				"			 JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacaoAvaliacaoPrograma ON tpSituacaoAvaliacaoPrograma.ID_TP_SITUACAO_AVAL_PROG = situacaoAvaliacaoPrograma.ID_TP_SITUACAO_AVAL_PROG " +
				"			 JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = ficha.ID_PROGRAMA_MODALIDADE " +
				"			 JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = avaliacaoPrograma.ID_PROGRAMA " +
				"			 JOIN corporativo.area_conhecimento areaC ON programa.id_area_conhecimento_atual = areaC.id_area_conhecimento " +
				"			 JOIN PPG_GESTAO.programa_instituicao_ensino programaIes ON (programaIes.ID_PROGRAMA = programa.ID_PROGRAMA AND programaIes.IN_IES_PRINCIPAL = :principal) " +
				"			 JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
				"			 JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"			 JOIN CORPORATIVO.AREA_AVALIACAO area ON fichaArea.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO ";
	}
	
	public List<AbstractFichaAvaliacao> findFichaReconsideracaoPossivelPublicacao(Long numero, Integer ano, String nomePrograma, Long modalidade, 
			Long tipoAvaliacao,List<Long> ies, Long area, Long areaSubmissao,boolean apenasResultadosPublicados, List<Long> idSituacaoFicha) throws DAOException{
		
		boolean whereIes = ValidatorUtil.isNotEmpty(ies) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereModalidade = (modalidade != null && modalidade > 0 ? true : false);
		boolean whereArea = (area != null && area > 0 ? true : false);
		boolean whereNumProposta = (numero != null && ano != null && numero > 0 && ano > 0);
		
		String select = "SELECT DISTINCT ";
		
		String projecaoAPCN = "	proposta.ID_PROP_PROGRAMA, " +
				"				proposta.NR_SOLICITACAO, " +
				"				proposta.AN_SOLICITACAO, " +
				"				ies.id_instituicao_ensino, " +
				"				ies.sg_instituicao_ensino, " +
				"				pessoaIes.nm_pessoa, " +
				"				programa.id_programa, " +
				"				programa.nm_programa, " +
				"				proposta.nm_programa AS nmProposta, " +
				"				modalidade.ID_PROGRAMA_MODALIDADE, " +
				"				modalidade.NM_PROGRAMA_MODALIDADE, " +
				"				area.ID_AREA_AVALIACAO," +
				"				area.nm_area_avaliacao, " +
				"				sitProposta.ID_PROP_SITUACAO, " +
				"				tpSitProposta.id_prop_tp_situacao, " +
				"				tpSitProposta.NM_PROP_TP_SITUACAO, " +
				"				fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA, " +
				" 				ficha.id_ficha_avaliacao, " +
				"				fichaArea.ID_FICHA_AREA_AVALIACAO, " +
				"				sitFichaArea.id_sit_ficha_area_avaliacao, " +
				"				sitFichaArea.tp_sit_ficha_area_avaliacao, " +
				"				recons.ID_RECONSIDERACAO, " +
				"				preench.id_ficha_avaliacao_preenchida, " +
				"				sitFichaPreenc.id_situacao_ficha_preenchida, " +
				"				sitFichaPreenc.id_relacionamento," +
				"				tpSitFichaPreenc.id_tp_situacao_ficha_preenchid, " +
				"				tpSitFichaPreenc.ds_tp_situacao_ficha_preenchid, " +
				"				areaSubmissao.ID_AREA_AVALIACAO AS ID_AREA_SUBMISSAO," +
				"				areaSubmissao.nm_area_avaliacao AS NM_AREA_SUBMISSAO ";
		
		String projecaoMinterDinter = "proposta.id_proposta_minter_dinter, " +
				"					   proposta.nr_prop_minter_dinter, " +
				"					   proposta.an_prop_minter_dinter, " +
				"					   tpMD.ID_TIPO_MINTER_DINTER, " +
				"					   tpMD.DS_TIPO_MINTER_DINTER, " +
				"					   tpMD.SG_TIPO_MINTER_DINTER, " +
				"					   ies.id_instituicao_ensino, " +
				"					   ies.sg_instituicao_ensino, " +
				"					   pessoaIes.nm_pessoa, " +
				"					   iesR.id_instituicao_ensino AS idIesR, " +
				"					   iesR.sg_instituicao_ensino AS sgIesR, " +
				"					   pessoaIesR.nm_pessoa AS nmIesR, " +
				"					   programa.id_programa, " +
				"					   programa.nm_programa, " +
				"					   modalidade.ID_PROGRAMA_MODALIDADE, " +
				"					   modalidade.NM_PROGRAMA_MODALIDADE, " +
				"					   area.ID_AREA_AVALIACAO," +
				"					   area.nm_area_avaliacao, " +
				"					   sitProposta.ID_SITUACAO_PROP_MINTER_DINTER, " +
				"					   tpSitProposta.id_prop_tp_situacao, " +
				"					   tpSitProposta.NM_PROP_TP_SITUACAO, " +
				"					   fichaProposta.id_ficha_aval_minter_dinter, " +
				"					   ficha.id_ficha_avaliacao, " +
				"					   fichaArea.ID_FICHA_AREA_AVALIACAO, " +
				"					   sitFichaArea.id_sit_ficha_area_avaliacao, " +
				"					   sitFichaArea.tp_sit_ficha_area_avaliacao, " +
				"					   recons.ID_RECONSIDERACAO, " +
				"					   preench.id_ficha_avaliacao_preenchida, " +
				"					   sitFichaPreenc.id_situacao_ficha_preenchida, " +
				"					   sitFichaPreenc.id_relacionamento, " +
				"					   tpSitFichaPreenc.id_tp_situacao_ficha_preenchid, " +
				"					   tpSitFichaPreenc.ds_tp_situacao_ficha_preenchid ";
		
		String projecaoAvalProg = " ficha.id_ficha_avaliacao, " +
				" 					ficha.NM_FICHA_AVALIACAO, " +
				" 					programa.ID_PROGRAMA, " +
				" 					programa.NM_PROGRAMA, " +
				" 					programa.CD_PROGRAMA_PPG, " +
				" 					ies.id_instituicao_ensino, " +
				" 					ies.sg_instituicao_ensino, " +
				" 					pessoaIes.nm_pessoa, " +
				" 					areaC.ID_AREA_CONHECIMENTO, " +
				" 					areaC.NM_AREA_CONHECIMENTO, " +
				" 					area.id_area_avaliacao, " +
				" 					area.nm_area_avaliacao, " +
				" 					modalidade.ID_PROGRAMA_MODALIDADE, " +
				" 					modalidade.NM_PROGRAMA_MODALIDADE, " +
				" 					avaliacaoPrograma.ID_AVALIACAO_PROGRAMA, " +
				" 					situacaoAvaliacaoPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA, " +
				" 					tpSituacaoAvaliacaoPrograma.ID_TP_SITUACAO_AVAL_PROG, " +
				" 					tpSituacaoAvaliacaoPrograma.DS_TP_SITUACAO_AVAL_PROG, " +
				" 					sitFichaArea.id_sit_ficha_area_avaliacao, " +
				" 					sitFichaArea.tp_sit_ficha_area_avaliacao, " +
				" 					fichaAvaliacaoPrograma.id_ficha_avaliacao_preenchida, " +
				" 					sitFichaPreenc.id_situacao_ficha_preenchida, " +
				" 					tpSitFichaPreenc.id_tp_situacao_ficha_preenchid, " +
				" 					tpSitFichaPreenc.ds_tp_situacao_ficha_preenchid, " +
				" 					sitFichaPreenc.id_relacionamento, " +
				" 					fichaAvaliacaoPrograma.ID_FICHA_AVALIACAO_PROGRAMA," +
				"					recons.ID_RECONSIDERACAO ";		
		
		String where = " WHERE ficha.IN_ATIVO = :fichaAtiva  " +
				"			AND sitFichaArea.TP_SIT_FICHA_AREA_AVALIACAO = :chancelada  " +
				"			AND etapaFicha.ID_TP_AVALIACAO = :tipoAval  ";
		
		if(apenasResultadosPublicados){
			projecaoAPCN += ", recons.DT_DISPONIVEL ";
			projecaoMinterDinter += ", recons.DT_DISPONIVEL ";
			projecaoAvalProg += ", recons.DT_DISPONIVEL ";
			where += " AND recons.DT_DISPONIVEL IS NOT NULL ";
		} else 
			where += " AND recons.DT_DISPONIVEL IS NULL ";
		
		if (whereArea)
			where += " AND area.ID_AREA_AVALIACAO = :areaAval ";
		if (whereIes)
			where += "AND " + SQLUtil.gerarStringIn("ies.ID_INSTITUICAO_ENSINO", ies);
		if(whereModalidade)
			where += " 			AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";

		
		String query = "";
		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS) {
			
			if (whereNumProposta)
				where += "			AND proposta.nr_solicitacao = :numeroProposta AND proposta.an_solicitacao = :anoProposta ";
			if(wherePrograma)
				where += " 			AND ( " + SQLUtil.gerarLikeSemAcentos("proposta.nm_programa", "'%' || :nomePrograma || '%'") + " OR " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + ") ";
			
			if(ValidatorUtil.isNotEmpty(areaSubmissao))
				where += "			AND areaSubmissao.ID_AREA_AVALIACAO = :areaSubmissao ";
			
			if(!apenasResultadosPublicados){
				where += "AND tpSitProposta.id_prop_tp_situacao = :reconsideracaoHomologadaCTC ";
				where += "AND tpSitFichaPreenc.id_tp_situacao_ficha_preenchid = :fichaHomologadaCTC ";
			}
			
			where += " AND proposta.IN_SUSPENSA = :suspensa ";
			
			query = select + projecaoAPCN + BaseQueryPublicacao.fromBase + BaseQueryPublicacao.joinAPCN + where;
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER){
			if (whereNumProposta)
				where += "			AND proposta.nr_prop_minter_dinter = :numeroProposta AND proposta.an_prop_minter_dinter = :anoProposta ";
			if(wherePrograma)
				where += " 			AND " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + " ";

			if (!apenasResultadosPublicados) {
				List<TipoSituacaoProposta> tipoSituacaoPropostas = new ArrayList<>();
				tipoSituacaoPropostas.add(new TipoSituacaoProposta(TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_AREA, TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_AREA_DESC));
				tipoSituacaoPropostas.add(new TipoSituacaoProposta(TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC, TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC_DESC));
				where += "AND " + SQLUtil.gerarStringIn("tpSitProposta.id_prop_tp_situacao", tipoSituacaoPropostas);
//				where += " AND (recons.IN_APROVADA_MESTRADO = 1 OR recons.IN_APROVADA_DOUTORADO = 1 OR recons.IN_APROVADA_MESTRADO_CTC = 1 OR recons.IN_APROVADA_DOUTORADO_CTC = 1) ";
				
				where += "        AND ( ( tpmd.id_tipo_minter_dinter IN ( 10, 12, 14, 15 )  " + 
						"            AND ( recons.in_aprovada_mestrado = 1   " + 
						"                    AND tpsitproposta.id_prop_tp_situacao = 30   " + 
						"                        AND tpsitfichapreenc.id_tp_situacao_ficha_preenchid = 6 )  " + 
						"            OR ( recons.in_aprovada_mestrado = 0  " + 
						"                    AND tpsitproposta.id_prop_tp_situacao = 33  " + 
						"                        AND tpsitfichapreenc.id_tp_situacao_ficha_preenchid = 7 )  " + 
						"          )  " + 
						"                    " + 
						"          OR ( tpmd.id_tipo_minter_dinter IN ( 11, 13, 16, 17 )  " + 
						"               AND ( recons.in_aprovada_doutorado = 1   " + 
						"                       AND tpsitproposta.id_prop_tp_situacao = 30   " + 
						"                         AND tpsitfichapreenc.id_tp_situacao_ficha_preenchid = 6)  " + 
						"               OR ( recons.in_aprovada_doutorado = 0  " + 
						"                    AND tpsitproposta.id_prop_tp_situacao = 33  " + 
						"                        AND tpsitfichapreenc.id_tp_situacao_ficha_preenchid = 7 )  " + 
						"             )  " + 
						"          )";

				if (ValidatorUtil.isNotEmpty(idSituacaoFicha))
					where += "AND " + SQLUtil.gerarStringIn("tpSitFichaPreenc.id_tp_situacao_ficha_preenchid", idSituacaoFicha);
			}
			
			query = select + projecaoMinterDinter + BaseQueryPublicacao.fromBase + BaseQueryPublicacao.joinMD +  where;
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS){
			if(wherePrograma)
				where += " AND " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + " ";
			
			if(!apenasResultadosPublicados){
				where += " AND tpSituacaoAvaliacaoPrograma.id_tp_situacao_aval_prog = :reconsideracaoHomologadaCTC ";
				where += " AND tpSitFichaPreenc.id_tp_situacao_ficha_preenchid = :fichaHomologadaCTC ";
			} else
				where += " AND (recons.DT_DISPONIVEL IS NOT NULL AND recons.DT_DISPONIVEL <= :hoje) ";
			
			query = select + projecaoAvalProg + BaseQueryPublicacao.fromBase + BaseQueryPublicacao.joinAP + where;
		} else {
			throw new DAOException("Não é possível realizar a consulta sem um tipo de avaliação válido.");
		}
		
		Query q = getEntityManager().createNativeQuery(query);
		
		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS){
			q.setParameter("principal", Boolean.TRUE);
			q.setParameter("suspensa", Boolean.FALSE);
			
			if (ValidatorUtil.isNotEmpty(areaSubmissao))
				q.setParameter("areaSubmissao", areaSubmissao);
			
			if(!apenasResultadosPublicados){
				q.setParameter("reconsideracaoHomologadaCTC", TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC);
				q.setParameter("fichaHomologadaCTC", TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC);
			}
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER){
			q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS){
			q.setParameter("principal", Boolean.TRUE);
			if(!apenasResultadosPublicados){
				q.setParameter("reconsideracaoHomologadaCTC", TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_RECONSIDERACAO);
				q.setParameter("fichaHomologadaCTC", TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC);
			} else
				q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
		}
		
		q.setParameter("fichaAtiva", Boolean.TRUE);
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		q.setParameter("tipoAval", tipoAvaliacao);
		
		if(whereArea)
			q.setParameter("areaAval", area);
		
		if(whereModalidade)
			q.setParameter("idModalidade", modalidade);
		if (whereNumProposta){
			q.setParameter("numeroProposta", numero);
			q.setParameter("anoProposta", ano);
		}
		if(wherePrograma)
			q.setParameter("nomePrograma", nomePrograma);		
		
		List<Object[]> result = q.getResultList();
		
		List<AbstractFichaAvaliacao> listaFichas = new ArrayList<AbstractFichaAvaliacao>();
		
		for (Object[] obj : result) {
			
			Pair<AbstractFichaAvaliacao,Integer> par = montarFicha(obj,tipoAvaliacao);
			
			AbstractFichaAvaliacao ficha = par.getFirst();
			int i = par.getSecond();
			
			if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS)
				((FichaAvaliacaoProposta) ficha).getProposta().setAreaAvaliacaoSubmissao(new AreaAvaliacao(parseLong(obj[i++]),parseString(obj[i++])));
			
			if (apenasResultadosPublicados)
				ficha.getPreenchimentoFicha().getReconsideracao().setDataDisponivel(parseDate(obj[i++]));
			
			if (ValidatorUtil.isNotEmpty(ficha) && !listaFichas.contains(ficha))
				listaFichas.add(ficha);
				
		}
		
		return listaFichas;
	}
	
	/**
	 * Recupera as fichas de avaliação responsáveis pelo Coordenador de Área
	 * de acordo com o {@link TipoAvaliacao} 
	 * 
	 * @param coord
	 * @param tipoAvaliacao
	 * @return
	 * @throws DAOException
	 */
	public List<AbstractFichaAvaliacao> findFichaReconsideracaoPublicadaByCoordenadorTipoAvaliacao(Long coord, Long tipoAvaliacao) throws DAOException{
		
		String select = "SELECT DISTINCT ";
		
		String projecaoAPCN = "	proposta.ID_PROP_PROGRAMA, " +
				"				proposta.NR_SOLICITACAO, " +
				"				proposta.AN_SOLICITACAO, " +
				"				ies.id_instituicao_ensino, " +
				"				ies.sg_instituicao_ensino, " +
				"				pessoaIes.nm_pessoa, " +
				"				programa.id_programa, " +
				"				programa.nm_programa, " +
				"				proposta.nm_programa AS nmProposta, " +
				"				modalidade.ID_PROGRAMA_MODALIDADE, " +
				"				modalidade.NM_PROGRAMA_MODALIDADE, " +
				"				area.ID_AREA_AVALIACAO," +
				"				area.nm_area_avaliacao, " +
				"				sitProposta.ID_PROP_SITUACAO, " +
				"				tpSitProposta.id_prop_tp_situacao, " +
				"				tpSitProposta.NM_PROP_TP_SITUACAO, " +
				"				fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA, " +
				" 				ficha.id_ficha_avaliacao, " +
				"				fichaArea.ID_FICHA_AREA_AVALIACAO, " +
				"				sitFichaArea.id_sit_ficha_area_avaliacao, " +
				"				sitFichaArea.tp_sit_ficha_area_avaliacao, " +
				"				recons.ID_RECONSIDERACAO, " +
				"				preench.id_ficha_avaliacao_preenchida, " +
				"				sitFichaPreenc.id_situacao_ficha_preenchida, " +
				"				sitFichaPreenc.id_relacionamento," +
				"				tpSitFichaPreenc.id_tp_situacao_ficha_preenchid, " +
				"				tpSitFichaPreenc.ds_tp_situacao_ficha_preenchid, " +
				"				areaSubmissao.ID_AREA_AVALIACAO AS id_area_avaliacao_submissao, " +
				"				areaSubmissao.NM_AREA_AVALIACAO AS nm_area_avaliacao_submissao ";
		
		String projecaoMinterDinter = "proposta.id_proposta_minter_dinter, " +
				"					   proposta.nr_prop_minter_dinter, " +
				"					   proposta.an_prop_minter_dinter, " +
				"					   tpMD.ID_TIPO_MINTER_DINTER, " +
				"					   tpMD.DS_TIPO_MINTER_DINTER, " +
				"					   tpMD.SG_TIPO_MINTER_DINTER, " +
				"					   ies.id_instituicao_ensino, " +
				"					   ies.sg_instituicao_ensino, " +
				"					   pessoaIes.nm_pessoa, " +
				"					   iesR.id_instituicao_ensino AS idIesR, " +
				"					   iesR.sg_instituicao_ensino AS sgIesR, " +
				"					   pessoaIesR.nm_pessoa AS nmIesR, " +
				"					   programa.id_programa, " +
				"					   programa.nm_programa, " +
				"					   modalidade.ID_PROGRAMA_MODALIDADE, " +
				"					   modalidade.NM_PROGRAMA_MODALIDADE, " +
				"					   area.ID_AREA_AVALIACAO," +
				"					   area.nm_area_avaliacao, " +
				"					   sitProposta.ID_SITUACAO_PROP_MINTER_DINTER, " +
				"					   tpSitProposta.id_prop_tp_situacao, " +
				"					   tpSitProposta.NM_PROP_TP_SITUACAO, " +
				"					   fichaProposta.id_ficha_aval_minter_dinter, " +
				"					   ficha.id_ficha_avaliacao, " +
				"					   fichaArea.ID_FICHA_AREA_AVALIACAO, " +
				"					   sitFichaArea.id_sit_ficha_area_avaliacao, " +
				"					   sitFichaArea.tp_sit_ficha_area_avaliacao, " +
				"					   recons.ID_RECONSIDERACAO, " +
				"					   preench.id_ficha_avaliacao_preenchida, " +
				"					   sitFichaPreenc.id_situacao_ficha_preenchida, " +
				"					   sitFichaPreenc.id_relacionamento, " +
				"					   tpSitFichaPreenc.id_tp_situacao_ficha_preenchid, " +
				"					   tpSitFichaPreenc.ds_tp_situacao_ficha_preenchid ";
		
		String where = " WHERE ficha.IN_ATIVO = :fichaAtiva  " +
				"			AND sitFichaArea.TP_SIT_FICHA_AREA_AVALIACAO = :chancelada  " +
				"			AND etapaFicha.ID_TP_AVALIACAO = :tipoAval  " +
				"			AND (recons.DT_DISPONIVEL IS NOT NULL AND recons.DT_DISPONIVEL <= :hoje) " +
				"			AND pessoaCoord.ID_PESSOA = :coord " +
				"			AND tpSitProposta.id_prop_tp_situacao IN (:resultadoPublicado, :recomendada, :naoRecomendada)";
				
		
		String query = "";
		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS) {
			query = select + projecaoAPCN + BaseQueryPublicacao.fromBase + BaseQueryPublicacao.joinAPCN + where;
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER){
			query = select + projecaoMinterDinter + BaseQueryPublicacao.fromBase + BaseQueryPublicacao.joinMD + where;
		} else {
			throw new DAOException("Não é possível realizar a consulta sem um tipo de avaliação válido.");
		}
		
		Query q = getEntityManager().createNativeQuery(query);
		
		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS)
			q.setParameter("principal", Boolean.TRUE);
		
		q.setParameter("fichaAtiva", Boolean.TRUE);
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		q.setParameter("tipoAval", tipoAvaliacao);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		q.setParameter("coord", coord);
		q.setParameter("resultadoPublicado", TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO);
		q.setParameter("recomendada", TipoSituacaoProposta.PROPOSTA_RECOMENDADA);
		q.setParameter("naoRecomendada", TipoSituacaoProposta.PROPOSTA_NAO_RECOMENDADA);
		
		List<Object[]> result = q.getResultList();
		
		List<AbstractFichaAvaliacao> listaFichas = new ArrayList<AbstractFichaAvaliacao>();
		
		for (Object[] obj : result) {
			
			Pair<AbstractFichaAvaliacao,Integer> par = montarFicha(obj,tipoAvaliacao);
			AbstractFichaAvaliacao ficha = par.getFirst();
			int i = par.getSecond();
			
			if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS){
				((FichaAvaliacaoProposta) ficha).getProposta().setAreaAvaliacaoSubmissao(new AreaAvaliacao());
				((FichaAvaliacaoProposta) ficha).getProposta().getAreaAvaliacaoSubmissao().setId(parseLong(obj[i++]));
				((FichaAvaliacaoProposta) ficha).getProposta().getAreaAvaliacaoSubmissao().setNome(parseString(obj[i]));
			}
			
			if (ValidatorUtil.isNotEmpty(ficha) && !listaFichas.contains(ficha))
				listaFichas.add(ficha);
			
		}
		
		return listaFichas;
	}
	
	/**
	 * Recupera as {@link AreaAvaliacao} vinculadas à propostas não publicadas
	 * 
	 * @param idArea
	 * @param minterDinter
	 * @param idsSituacoes
	 * @return
	 */
	public List<AreaAvaliacao> findAreaAvaliacaoVinculadasPropostaNaoPublicada(boolean minterDinter){
		String hql = 	" SELECT DISTINCT area.id, area.nome ";
		
		if(minterDinter){
			hql +=	" FROM FichaAvaliacaoMinterDinter fichaProposta " +
					" JOIN fichaProposta.proposta proposta " +
					" JOIN proposta.programa programa " +
					" JOIN programa.areaConhecimento areaConhecimento " +
					" JOIN areaConhecimento.areaAvaliacao area ";
		}else{
			 hql +=	" FROM FichaAvaliacaoProposta fichaProposta " +
			 		" JOIN fichaProposta.proposta proposta " +
					" JOIN proposta.areaAvaliacao area ";
		}
		
		hql += 	" JOIN fichaProposta.preenchimentoFicha preenchimentoFicha " +
				" JOIN preenchimentoFicha.reconsideracao recons " +
				" WHERE area.id < :idAreaMaxima " +
				" AND recons.dataDisponivel IS NULL ";
		
		if (minterDinter) {
			hql += " AND ( (proposta.situacao.tipo.id = :sitPropReconsArea and preenchimentoFicha.situacao.tipo.id = :sitFichaChanceladaArea )"
					+ " OR (proposta.situacao.tipo.id = :sitPropReconsCTC and preenchimentoFicha.situacao.tipo.id = :sitFichaHomCTC) )";
		} else {
			hql +=	" AND proposta.situacao.tipo.id = :situacao ";
			hql += " AND proposta.isSuspensa = " + Boolean.FALSE;
		}
		hql += " ORDER BY area.nome ";	
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAreaMaxima", AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO);
		
		if (minterDinter) {
			//aprovada por AREA
			q.setParameter("sitPropReconsArea", TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_AREA);
			q.setParameter("sitFichaChanceladaArea", TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO);
			
			//homologada por CTC
			q.setParameter("sitPropReconsCTC", TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC);
			q.setParameter("sitFichaHomCTC", TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC);
		}else {
			q.setParameter("situacao", TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC);
		}
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();	
		for(Object[] obj : lista){
			int i = 0;
			
			AreaAvaliacao a = new AreaAvaliacao();
			a.setId((Long)obj[i++]);
			a.setNome((String)obj[i++]);
			
			areas.add(a);
		}
		
		return areas;
	}
	
	public List<AreaAvaliacao> findAreaAvaliacaoVinculadasProgramaReconsideracao() {
		String hql = " SELECT DISTINCT areaA.ID_AREA_AVALIACAO, areaA.NM_AREA_AVALIACAO " +
					 " FROM PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = preenchimento.ID_FICHA_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = ficha.ID_ETAPA_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avaliacao ON avaliacao.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA" +
					 "		AND avaliacao.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacao ON situacao.ID_SITUACAO_AVALIACAO_PROGRAMA = avaliacao.ID_SITUACAO_AVALIACAO_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = avaliacao.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO " +
					 " WHERE areaA.ID_AREA_AVALIACAO < :idAreaMaxima " +
					 "	AND situacao.ID_TP_SITUACAO_AVAL_PROG = :homologadoCTC " +
					 "	ORDER BY areaA.NM_AREA_AVALIACAO ";	
		
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("idAreaMaxima", AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO);
		q.setParameter("homologadoCTC", TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_RECONSIDERACAO);
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();	
		for(Object[] obj : lista){
			int i = 0;
			
			AreaAvaliacao a = new AreaAvaliacao();
			a.setId(parseLong(obj[i++]));
			a.setNome(parseString(obj[i++]));
			
			areas.add(a);
		}
		
		return areas;
	}
	
	/**
	 * Recupera uma lista de  fichas de avaliação de acordo com as fichas de 
	 * reconsideação não recomendadas
	 * 
	 * @param numero
	 * @param ano
	 * @param nomePrograma
	 * @param modalidade
	 * @param tipoAvaliacao
	 * @param ies
	 * @param area
	 * @param etapa
	 * @return
	 * @throws DAOException
	 */
	public List<AbstractFichaAvaliacao> findFichaReconsideracaoNaoRecomendadasDisponivelConclusao(Long numero, Long ano, String nomePrograma, 
		Long modalidade, Long tipoAvaliacao,Long ies, Long area, Long etapa) throws DAOException{
		
		boolean whereIes = (ies != null && ies > 0) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereModalidade = (modalidade != null && modalidade > 0 ? true : false);
		boolean whereArea = (area != null && area > 0 ? true : false);
		boolean whereNumProposta = (numero != null && ano != null && numero > 0 && ano > 0);
		boolean whereEtapa = (etapa != null && etapa > 0);
		
		String select = "SELECT DISTINCT ";
		
		String projecaoAPCN = "	proposta.ID_PROP_PROGRAMA, " +
				"				proposta.NR_SOLICITACAO, " +
				"				proposta.AN_SOLICITACAO, " +
				"				ies.id_instituicao_ensino, " +
				"				ies.sg_instituicao_ensino, " +
				"				pessoaIes.nm_pessoa, " +
				"				programa.id_programa, " +
				"				programa.nm_programa, " +
				"				proposta.nm_programa AS nmProposta, " +
				"				modalidade.ID_PROGRAMA_MODALIDADE, " +
				"				modalidade.NM_PROGRAMA_MODALIDADE, " +
				"				area.ID_AREA_AVALIACAO," +
				"				area.nm_area_avaliacao, " +
				"				sitProposta.ID_PROP_SITUACAO, " +
				"				tpSitProposta.id_prop_tp_situacao, " +
				"				tpSitProposta.NM_PROP_TP_SITUACAO, " +
				"				fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA, " +
				" 				ficha.id_ficha_avaliacao, " +
				"				fichaArea.ID_FICHA_AREA_AVALIACAO, " +
				"				sitFichaArea.id_sit_ficha_area_avaliacao, " +
				"				sitFichaArea.tp_sit_ficha_area_avaliacao, " +
				"				recons.ID_RECONSIDERACAO, " +
				"				preench.id_ficha_avaliacao_preenchida, " +
				"				sitFichaPreenc.id_situacao_ficha_preenchida, " +
				"				sitFichaPreenc.id_relacionamento," +
				"				tpSitFichaPreenc.id_tp_situacao_ficha_preenchid, " +
				"				tpSitFichaPreenc.ds_tp_situacao_ficha_preenchid," +
				"				grau.ID_grau_academico," +
				"				etapa.ID_ETAPA_AVALIACAO," +
				"				etapa.NM_ETAPA_AVALIACAO ";
		
		String projecaoMinterDinter = "proposta.id_proposta_minter_dinter, " +
				"					   proposta.nr_prop_minter_dinter, " +
				"					   proposta.an_prop_minter_dinter, " +
				"					   tpMD.ID_TIPO_MINTER_DINTER, " +
				"					   tpMD.DS_TIPO_MINTER_DINTER, " +
				"					   tpMD.SG_TIPO_MINTER_DINTER, " +
				"					   ies.id_instituicao_ensino, " +
				"					   ies.sg_instituicao_ensino, " +
				"					   pessoaIes.nm_pessoa, " +
				"					   iesR.id_instituicao_ensino AS idIesR, " +
				"					   iesR.sg_instituicao_ensino AS sgIesR, " +
				"					   pessoaIesR.nm_pessoa AS nmIesR, " +
				"					   programa.id_programa, " +
				"					   programa.nm_programa, " +
				"					   modalidade.ID_PROGRAMA_MODALIDADE, " +
				"					   modalidade.NM_PROGRAMA_MODALIDADE, " +
				"					   area.ID_AREA_AVALIACAO," +
				"					   area.nm_area_avaliacao, " +
				"					   sitProposta.ID_SITUACAO_PROP_MINTER_DINTER, " +
				"					   tpSitProposta.id_prop_tp_situacao, " +
				"					   tpSitProposta.NM_PROP_TP_SITUACAO, " +
				"					   fichaProposta.id_ficha_aval_minter_dinter, " +
				"					   ficha.id_ficha_avaliacao, " +
				"					   fichaArea.ID_FICHA_AREA_AVALIACAO, " +
				"					   sitFichaArea.id_sit_ficha_area_avaliacao, " +
				"					   sitFichaArea.tp_sit_ficha_area_avaliacao, " +
				"					   recons.ID_RECONSIDERACAO, " +
				"					   preench.id_ficha_avaliacao_preenchida, " +
				"					   sitFichaPreenc.id_situacao_ficha_preenchida, " +
				"					   sitFichaPreenc.id_relacionamento, " +
				"					   tpSitFichaPreenc.id_tp_situacao_ficha_preenchid, " +
				"					   tpSitFichaPreenc.ds_tp_situacao_ficha_preenchid," +
				"					   etapa.ID_ETAPA_AVALIACAO," +
				"					   etapa.NM_ETAPA_AVALIACAO ";
		
		String where = " WHERE ficha.IN_ATIVO = :fichaAtiva  " +
				"			AND sitFichaArea.TP_SIT_FICHA_AREA_AVALIACAO = :chancelada  " +
				"			AND etapaFicha.ID_TP_AVALIACAO = :tipoAval  " +
				"			AND recons.DT_DISPONIVEL IS NOT NULL " +
				"			AND tpSitProposta.id_prop_tp_situacao = :resultadoPublicado ";
		
		if (whereArea)
			where += " AND area.ID_AREA_AVALIACAO = :areaAval ";
		if (whereIes)
			where += "	AND ies.ID_INSTITUICAO_ENSINO = :ies ";
		if(whereModalidade)
			where += " 			AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		if (whereEtapa)
			where += "			AND etapa.ID_ETAPA_AVALIACAO = :etapa ";
		
		String query = "";
		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS) {
			
			String join = "	JOIN PPG_PCN.PROP_CURSO propCurso ON propCurso.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
					"	   	JOIN CORPORATIVO.grau_academico grau ON grau.ID_grau_academico = propCurso.ID_grau_academico " +
					"		JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ent ON ent.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
					"			AND ent.DH_ULTIMA_ALTERACAO = (SELECT MAX(DH_ULTIMA_ALTERACAO) FROM PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA WHERE ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA)" +
					"		JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO con ON con.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO " +
					"		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO ";
			
			if (whereNumProposta)
				where += "			AND proposta.nr_solicitacao = :numeroProposta AND proposta.an_solicitacao = :anoProposta ";
			if(wherePrograma)
				where += " 			AND (" + SQLUtil.gerarLikeSemAcentos("proposta.nm_programa", "'%' || :nomePrograma || '%'") + " OR " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + ") ";
			
			where += "AND tpSitFichaPreenc.id_tp_situacao_ficha_preenchid = :fichaHomologadaCTC ";
			where += "			AND ((recons.VL_NOTA_MESTRADO_CTC < :nota AND recons.IN_APROVADA_MESTRADO_CTC != :aprovado) " +
					 "					AND (recons.VL_NOTA_DOUTORADO_CTC < :nota AND recons.IN_APROVADA_DOUTORADO_CTC != :aprovado)) " +
					 "  AND NOT EXISTs(SELECT 1 FROM PPG_AVALIACAO.RECURSO_AVALIACAO_PROPOSTA rap " +
					 "					JOIN PPG_AVALIACAO.RECURSO r ON r.ID_RECURSO = rap.ID_RECURSO_AVALIACAO_PROPOSTA " +
					 "				   WHERE rap.ID_FICHA_AVALIACAO_PROPOSTA = fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA " +
					 "					AND r.ST_RECURSO <> :recursoPublicado ) ";
			where += " AND proposta.in_suspensa = :naoSuspensa ";
			
			
			query = select + projecaoAPCN + BaseQueryPublicacao.fromBase + BaseQueryPublicacao.joinAPCN + join + where;
			
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER){
			
			String join = "		JOIN PPG_MINTER_DINTER.ENTIDADE_AVAL_MINTER_DINTER ent ON ent.ID_PROPOSTA_MINTER_DINTER = proposta.ID_PROPOSTA_MINTER_DINTER " +
						  "			AND ent.DH_ULTIMA_ALTERACAO = (SELECT MAX(DH_ULTIMA_ALTERACAO) FROM PPG_MINTER_DINTER.ENTIDADE_AVAL_MINTER_DINTER WHERE ID_PROPOSTA_MINTER_DINTER = proposta.ID_PROPOSTA_MINTER_DINTER) " +
						  "		JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO con ON con.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO " +
						  "		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO ";
			
			if (whereNumProposta)
				where += "			AND proposta.nr_prop_minter_dinter = :numeroProposta AND proposta.an_prop_minter_dinter = :anoProposta ";
			if(wherePrograma)
				where += " 			AND " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + " ";
			 
			where += "AND tpSitFichaPreenc.id_tp_situacao_ficha_preenchid = :fichachanceladaAvaliacao ";
			where += "			AND (recons.IN_APROVADA_MESTRADO != :aprovado AND recons.IN_APROVADA_DOUTORADO != :aprovado) ";
			
			query = select + projecaoMinterDinter + BaseQueryPublicacao.fromBase + BaseQueryPublicacao.joinMD + join +  where;
			
		} else {
			throw new DAOException("Não é possível realizar a consulta sem um tipo de avaliação válido.");
		}
		
		Query q = getEntityManager().createNativeQuery(query);
		
		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS){
			q.setParameter("principal", Boolean.TRUE);
			q.setParameter("fichaHomologadaCTC", TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC);
			q.setParameter("nota", 3);
			q.setParameter("recursoPublicado", StatusRecurso.PUBLICADO.name());
			q.setParameter("naoSuspensa", Boolean.FALSE);
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER){
			q.setParameter("fichachanceladaAvaliacao", TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC);
			q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
		}
		
		q.setParameter("resultadoPublicado", TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO);
		q.setParameter("fichaAtiva", Boolean.TRUE);
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		q.setParameter("tipoAval", tipoAvaliacao);
		q.setParameter("aprovado", Boolean.TRUE);
		
		if (whereArea)
			q.setParameter("areaAval", area);
		if(whereModalidade)
			q.setParameter("idModalidade", modalidade);
		if (whereNumProposta){
			q.setParameter("numeroProposta", numero);
			q.setParameter("anoProposta", ano);
		}
		if(wherePrograma)
			q.setParameter("nomePrograma", nomePrograma);		
		if(whereIes)
			q.setParameter("ies", ies);
		if (whereEtapa)
			q.setParameter("etapa", etapa);
		
		
		List<Object[]> result = q.getResultList();
		
		List<AbstractFichaAvaliacao> listaFichas = new ArrayList<AbstractFichaAvaliacao>();
		
		for (Object[] obj : result) {
			
			AbstractFichaAvaliacao ficha = montarFicha(obj,tipoAvaliacao).getFirst();
			
			if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS){
				int i = obj.length-3;
				
				long grau = getLongObject(obj[i++]);
				long idEtapa = getLongObject(obj[i++]);
				String nmEtapa = getStringObject(obj[i++]);
				
				((FichaAvaliacaoProposta) ficha).setEtapaHomologacao(new EtapaAvaliacao());
				((FichaAvaliacaoProposta) ficha).getEtapaHomologacao().setId(idEtapa);
				((FichaAvaliacaoProposta) ficha).getEtapaHomologacao().setNmEtapaAvaliacao(nmEtapa);
				
				if (ValidatorUtil.isNotEmpty(ficha) && !listaFichas.contains(ficha)){
					
					if (grau == GrauAcademico.MESTRADO_ACADEMICO || grau == GrauAcademico.MESTRADO_PROFISSIONAL)
						ficha.setPossuiMestrado(true);
					else if (grau == GrauAcademico.DOUTORADO || grau == GrauAcademico.DOUTORADO_PROFISSIONAL)
						ficha.setPossuiDoutorado(true);
					
					listaFichas.add(ficha);
				}else{
					
					if (grau == GrauAcademico.MESTRADO_ACADEMICO || grau == GrauAcademico.MESTRADO_PROFISSIONAL)
						listaFichas.get(listaFichas.indexOf(ficha)).setPossuiMestrado(true);
					else if (grau == GrauAcademico.DOUTORADO || grau == GrauAcademico.DOUTORADO_PROFISSIONAL)
						listaFichas.get(listaFichas.indexOf(ficha)).setPossuiDoutorado(true);
					
				}
			} else {
				int i = obj.length - 2;
				long idEtapa = getLongObject(obj[i++]);
				String nmEtapa = getStringObject(obj[i++]);
				
				((FichaAvaliacaoMinterDinter) ficha).setEtapaAvaliacao(new EtapaAvaliacao());
				((FichaAvaliacaoMinterDinter) ficha).getEtapaAvaliacao().setId(idEtapa);
				((FichaAvaliacaoMinterDinter) ficha).getEtapaAvaliacao().setNmEtapaAvaliacao(nmEtapa);
				
				listaFichas.add(ficha);
			}
		}
		
		return listaFichas;
	}
	
	/**
	 * Responsável por recuperar as fichas de avaliação por propostas de reconsideração
	 * disponíveis de conclusão
	 * 
	 * @param numero
	 * @param ano
	 * @param nomePrograma
	 * @param modalidade
	 * @param tipoAvaliacao
	 * @param ies
	 * @param area
	 * @param situacoes
	 * @param trazerProgramas
	 * @param etapa
	 * @return
	 * @throws DAOException
	 */
	public List<AbstractFichaAvaliacao> findPropostasReconsideradasDisponivelConclusao(Long numero, Long ano, String nomePrograma, 
			Long modalidade, Long tipoAvaliacao,Long ies, Long area, List<Long> situacoes, boolean trazerProgramas, Long etapa) throws DAOException{
		boolean whereIes = (ies != null && ies > 0) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereModalidade = (modalidade != null && modalidade > 0 ? true : false);
		boolean whereArea = (area != null && area > 0 ? true : false);
		boolean whereNumProposta = (numero != null && ano != null && numero > 0 && ano > 0);
		boolean whereEtapa = (etapa != null && etapa > 0 ? true : false);
		
		String select = "SELECT DISTINCT ";
		
		String projecaoAPCN = "	proposta.ID_PROP_PROGRAMA, " +
				"				proposta.NR_SOLICITACAO, " +
				"				proposta.AN_SOLICITACAO, " +
				"				ies.id_instituicao_ensino, " +
				"				ies.sg_instituicao_ensino, " +
				"				pessoaIes.nm_pessoa, " +
				"				programa.id_programa, " +
				"				programa.nm_programa, " +
				"				proposta.nm_programa AS nmProposta, " +
				"				modalidade.ID_PROGRAMA_MODALIDADE, " +
				"				modalidade.NM_PROGRAMA_MODALIDADE, " +
				"				area.ID_AREA_AVALIACAO," +
				"				area.nm_area_avaliacao, " +
				"				sitProposta.ID_PROP_SITUACAO, " +
				"				tpSitProposta.id_prop_tp_situacao, " +
				"				tpSitProposta.NM_PROP_TP_SITUACAO, " +
				"				fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA, " +
				" 				ficha.id_ficha_avaliacao, " +
				"				fichaArea.ID_FICHA_AREA_AVALIACAO, " +
				"				sitFichaArea.id_sit_ficha_area_avaliacao, " +
				"				sitFichaArea.tp_sit_ficha_area_avaliacao, " +
				"				recons.ID_RECONSIDERACAO, " +
				"				preench.id_ficha_avaliacao_preenchida, " +
				"				sitFichaPreenc.id_situacao_ficha_preenchida, " +
				"				sitFichaPreenc.id_relacionamento," +
				"				tpSitFichaPreenc.id_tp_situacao_ficha_preenchid, " +
				"				tpSitFichaPreenc.ds_tp_situacao_ficha_preenchid," +
				"				grau.ID_grau_academico, " +
				"			 	etapa.ID_ETAPA_AVALIACAO, " +
				"			 	etapa.NM_ETAPA_AVALIACAO ";
		
		if (trazerProgramas)
			projecaoAPCN += ", cursoProposta.ID_PROGRAMA AS programaGerado ";
		
		String projecaoMinterDinter = "proposta.id_proposta_minter_dinter, " +
				"					   proposta.nr_prop_minter_dinter, " +
				"					   proposta.an_prop_minter_dinter, " +
				"					   tpMD.ID_TIPO_MINTER_DINTER, " +
				"					   tpMD.DS_TIPO_MINTER_DINTER, " +
				"					   tpMD.SG_TIPO_MINTER_DINTER, " +
				"					   ies.id_instituicao_ensino, " +
				"					   ies.sg_instituicao_ensino, " +
				"					   pessoaIes.nm_pessoa, " +
				"					   iesR.id_instituicao_ensino AS idIesR, " +
				"					   iesR.sg_instituicao_ensino AS sgIesR, " +
				"					   pessoaIesR.nm_pessoa AS nmIesR, " +
				"					   programa.id_programa, " +
				"					   programa.nm_programa, " +
				"					   modalidade.ID_PROGRAMA_MODALIDADE, " +
				"					   modalidade.NM_PROGRAMA_MODALIDADE, " +
				"					   area.ID_AREA_AVALIACAO," +
				"					   area.nm_area_avaliacao, " +
				"					   sitProposta.ID_SITUACAO_PROP_MINTER_DINTER, " +
				"					   tpSitProposta.id_prop_tp_situacao, " +
				"					   tpSitProposta.NM_PROP_TP_SITUACAO, " +
				"					   fichaProposta.id_ficha_aval_minter_dinter, " +
				"					   ficha.id_ficha_avaliacao, " +
				"					   fichaArea.ID_FICHA_AREA_AVALIACAO, " +
				"					   sitFichaArea.id_sit_ficha_area_avaliacao, " +
				"					   sitFichaArea.tp_sit_ficha_area_avaliacao, " +
				"					   recons.ID_RECONSIDERACAO, " +
				"					   preench.id_ficha_avaliacao_preenchida, " +
				"					   sitFichaPreenc.id_situacao_ficha_preenchida, " +
				"					   sitFichaPreenc.id_relacionamento, " +
				"					   tpSitFichaPreenc.id_tp_situacao_ficha_preenchid, " +
				"					   tpSitFichaPreenc.ds_tp_situacao_ficha_preenchid ";
		
		String where = " WHERE etapaFicha.ID_TP_AVALIACAO = :tipoAval  " +
					   "	AND recons.DT_DISPONIVEL IS NOT NULL " +
					  "			AND "+SQLUtil.gerarStringIn("tpSitProposta.id_prop_tp_situacao", situacoes);
		
		if (whereArea)
			where += " AND area.ID_AREA_AVALIACAO = :areaAval ";
		if (whereIes)
			where += "	AND ies.ID_INSTITUICAO_ENSINO = :ies ";
		if(whereModalidade)
			where += " 	AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";

		
		String query = "";
		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS) {
			
			String join = "	JOIN PPG_PCN.PROP_CURSO propCurso ON propCurso.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
					"	   	JOIN CORPORATIVO.grau_academico grau ON grau.ID_grau_academico = propCurso.ID_grau_academico " +
					"		JOIN (" +
					"				SELECT MAX(contexto.ID_CONTEXTO_AVALIACAO) AS MAX_CONTEXTO, " +
					"					   proposta.ID_PROP_PROGRAMA AS ID_PROPOSTA " +
					"				FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO contexto " +
					"					JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = contexto.ID_ETAPA_AVALIACAO " +
					"						AND etapa.ID_TP_ETAPA = :etapaCtc " +
					"					JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA entidade ON entidade.ID_CONTEXTO_AVALIACAO = contexto.ID_CONTEXTO_AVALIACAO " +
					"					JOIN PPG_PCN.PROP_PROGRAMA proposta on proposta.ID_PROP_PROGRAMA = entidade.ID_PROP_PROGRAMA " +
					"					JOIN PPG_PCN.PROP_SITUACAO situacao ON situacao.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
					"						AND ID_PROP_TP_SITUACAO IN (:analisadaCTC,:reconsideracaoCTC) " +
					"				WHERE (situacao.DH_CADASTRO BETWEEN contexto.DH_INICIO_CONTEXTO AND contexto.DH_FIM_CONTEXTO) " +
					"				GROUP BY proposta.ID_PROP_PROGRAMA " +
					"			) ultimoContexto ON ultimoContexto.ID_PROPOSTA = proposta.ID_PROP_PROGRAMA " +
					"		JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ent ON ent.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
					"			AND ent.ID_CONTEXTO_AVALIACAO = ultimoContexto.MAX_CONTEXTO " +
					"		JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO con ON con.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO " +
					"		JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO ";
			
			if (trazerProgramas)
				join += " JOIN CURSO.CURSO_PPG cursoProposta ON cursoProposta.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA  ";
			
			if (whereNumProposta)
				where += "	AND proposta.nr_solicitacao = :numeroProposta AND proposta.an_solicitacao = :anoProposta ";
			if(wherePrograma)
				where += " 	AND (" + SQLUtil.gerarLikeSemAcentos("proposta.nm_programa", "'%' || :nomePrograma || '%'") + 
						 " OR " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + ") ";
			if (whereEtapa)
				where += " AND etapa.ID_ETAPA_AVALIACAO = :etapa ";
			 
			where += "	AND ((recons.VL_NOTA_MESTRADO_CTC >= :nota AND recons.IN_APROVADA_MESTRADO_CTC = :aprovado) " +
					 "		OR (recons.VL_NOTA_DOUTORADO_CTC >= :nota AND recons.IN_APROVADA_DOUTORADO_CTC = :aprovado)) " +
					 "  AND NOT EXISTs(SELECT 1 FROM PPG_AVALIACAO.RECURSO_AVALIACAO_PROPOSTA rap " +
					 "					JOIN PPG_AVALIACAO.RECURSO r ON r.ID_RECURSO = rap.ID_RECURSO_AVALIACAO_PROPOSTA " +
					 "				   WHERE rap.ID_FICHA_AVALIACAO_PROPOSTA = fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA " +
					 "					AND r.ST_RECURSO <> :recursoPublicado) ";
			
			where += " AND proposta.in_suspensa = :naoSuspensa ";
			
			
			query = select + projecaoAPCN + BaseQueryPublicacao.fromBase + BaseQueryPublicacao.joinAPCN + join + where;
			
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER){
			
			if (whereNumProposta)
				where += "			AND proposta.nr_prop_minter_dinter = :numeroProposta AND proposta.an_prop_minter_dinter = :anoProposta ";
			if(wherePrograma)
				where += " 			AND " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + " ";
			 
			where += " AND (" +
					 "		(recons.IN_APROVADA_MESTRADO = :aprovado) " +
					 "		OR (recons.IN_APROVADA_DOUTORADO = :aprovado)" +
					 "	) ";
			
			query = select + projecaoMinterDinter + BaseQueryPublicacao.fromBase + BaseQueryPublicacao.joinMD +  where;
			
		} else {
			throw new DAOException("Não é possível realizar a consulta sem um tipo de avaliação válido.");
		}
		
		Query q = getEntityManager().createNativeQuery(query);
		
		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS){
			q.setParameter("principal", Boolean.TRUE);
			q.setParameter("nota", 3);
			q.setParameter("analisadaCTC", TipoSituacaoProposta.ANALISADA_CTC);
			q.setParameter("reconsideracaoCTC", TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC);
			q.setParameter("etapaCtc", TipoEtapa.HOMOLOGACAO_CTC);
			q.setParameter("recursoPublicado", StatusRecurso.PUBLICADO.name());
			q.setParameter("naoSuspensa", Boolean.FALSE);
		} 
		
		q.setParameter("tipoAval", tipoAvaliacao);
		q.setParameter("aprovado", Boolean.TRUE);
		
		if (whereArea)
			q.setParameter("areaAval", area);
		if(whereModalidade)
			q.setParameter("idModalidade", modalidade);
		if (whereNumProposta){
			q.setParameter("numeroProposta", numero);
			q.setParameter("anoProposta", ano);
		}
		if(wherePrograma)
			q.setParameter("nomePrograma", nomePrograma);		
		if(whereIes)
			q.setParameter("ies", ies);
		if(whereEtapa)
			q.setParameter("etapa", etapa);
		
		List<Object[]> result = q.getResultList();
		
		List<AbstractFichaAvaliacao> listaFichas = new ArrayList<AbstractFichaAvaliacao>();
		
		for (Object[] obj : result) {
			
			int i = 0;
			
			AbstractFichaAvaliacao ficha = montarFicha(obj,tipoAvaliacao).getFirst();
			
			if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS){
				long grau = 0;
				long idEtapa = 0;
				String nmEtapa = null;
				
				if (trazerProgramas){
					i = obj.length-4;
					
					grau = getLongObject(obj[i++]);
					idEtapa = getLongObject(obj[i++]);
					nmEtapa = getStringObject(obj[i++]);
					Long idProgramaCriado = getLongObject(obj[i++]);
					
					if (ValidatorUtil.isNotEmpty(idProgramaCriado))
						((FichaAvaliacaoProposta) ficha).getProposta().setProgramaCriado(new Programa(idProgramaCriado));
					
				} else {
					i = obj.length-3;
					
					grau = getLongObject(obj[i++]);
					idEtapa = getLongObject(obj[i++]);
					nmEtapa = getStringObject(obj[i++]);
				}
				
				if (ValidatorUtil.isNotEmpty(ficha) && !listaFichas.contains(ficha)){
					
					if (grau == GrauAcademico.MESTRADO_ACADEMICO || grau == GrauAcademico.MESTRADO_PROFISSIONAL)
						ficha.setPossuiMestrado(true);
					else if (grau == GrauAcademico.DOUTORADO || grau == GrauAcademico.DOUTORADO_PROFISSIONAL)
						ficha.setPossuiDoutorado(true);
					
					((FichaAvaliacaoProposta) ficha).setEtapaHomologacao(new EtapaAvaliacao());
					((FichaAvaliacaoProposta) ficha).getEtapaHomologacao().setId(idEtapa);
					((FichaAvaliacaoProposta) ficha).getEtapaHomologacao().setNmEtapaAvaliacao(nmEtapa);
					listaFichas.add(ficha);
				}else{
					
					if (grau == GrauAcademico.MESTRADO_ACADEMICO || grau == GrauAcademico.MESTRADO_PROFISSIONAL)
						listaFichas.get(listaFichas.indexOf(ficha)).setPossuiMestrado(true);
					else if (grau == GrauAcademico.DOUTORADO || grau == GrauAcademico.DOUTORADO_PROFISSIONAL)
						listaFichas.get(listaFichas.indexOf(ficha)).setPossuiDoutorado(true);
					
				}
			} else {
				listaFichas.add(ficha);
			}
		}
		
		return listaFichas;
	}

	/**
	 * Recupera as fichas de avaliação por propostas não recomendadas
	 * 
	 * @param num
	 * @param ano
	 * @param nomePrograma
	 * @param ies
	 * @param modalidade
	 * @param area
	 * @param calendario
	 * @param periodoInicial
	 * @param periodoFinal
	 * @param situacoes
	 * @param etapa
	 * @return
	 */
	public List<AbstractFichaAvaliacao> findPropostasNaoRecomendadas(Long num, Long ano, String nomePrograma, Long ies, 
			Long modalidade, Long area, Long calendario, Date periodoInicial, Date periodoFinal, List<Long> situacoes,
			Long etapa){
		
		boolean whereIes = (ies != null && ies > 0) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereModalidade = (modalidade != null && modalidade > 0 ? true : false);
		boolean whereArea = (area != null && area > 0 ? true : false);
		boolean whereNumProposta = (num != null && ano != null && num > 0 && ano > 0);
		boolean whereCalendario = (calendario != null && calendario>0) ? true : false;
		boolean wherePeriodo = (periodoInicial != null || periodoFinal != null ? true : false);
		boolean whereEtapa = (etapa != null && etapa > 0);
		
		String selectAPCN = "SELECT proposta.ID_PROP_PROGRAMA," +
				"			 proposta.NR_SOLICITACAO, " +
				"			 proposta.AN_SOLICITACAO, " +
				"			 programa.ID_PROGRAMA," +
				"			 programa.CD_PROGRAMA_PPG, " +
				"			 programa.NM_PROGRAMA," +
				"			 proposta.NM_PROGRAMA AS NM_PROPOSTA," +
				"			 propIes.ID_PROP_PROGRAMA_IES, " +
				"			 ies.ID_INSTITUICAO_ENSINO," +
				"			 ies.SG_INSTITUICAO_ENSINO," +
				"			 pessoaIes.NM_PESSOA AS nm_ies," +
				"			 area.ID_AREA_AVALIACAO," +
				"			 area.NM_AREA_AVALIACAO," +
				"			 pessoaCoord.ID_PESSOA," +
				"			 pessoaCoord.NM_PESSOA AS nm_coord," +
				"			 ir.ID_IDENTIFICADOR_REGISTRADO, " +
				"			 ir.DS_IDENTIFICADOR_REGISTRADO, " +
				"			 email.ID_CORREIO_ELETRONICO, " +
				"			 email.DS_CORREIO_ELETRONICO, " +
				"			 tel.ID_TELEFONE, " +
				"			 tel.CD_AREA, " +
				"			 tel.NR_TELEFONE, " +
				"			 modalidade.ID_PROGRAMA_MODALIDADE," +
				"			 modalidade.NM_PROGRAMA_MODALIDADE," +
				"			 sitProposta.ID_PROP_SITUACAO," +
				"			 tpSitProposta.ID_PROP_TP_SITUACAO," +
				"			 tpSitProposta.NM_PROP_TP_SITUACAO," +
				"			 propCurso.ID_PROP_CURSO," +
				"			 grau.ID_grau_academico," +
				"			 grau.NM_grau_academico, " +
				"			 fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA," +
				"			 preench.ID_FICHA_AVALIACAO_PREENCHIDA," +
				"			 sitFichaPreenc.ID_SITUACAO_FICHA_PREENCHIDA, " +
				"			 tpSitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCHID," +
				"			 tpSitFichaPreenc.DS_TP_SITUACAO_FICHA_PREENCHID, " +
				"			 recons.VL_NOTA_MESTRADO_CTC," +
				"			 recons.VL_NOTA_DOUTORADO_CTC, " +
				"			 etapa.ID_ETAPA_AVALIACAO," +
				"			 etapa.NM_ETAPA_AVALIACAO " ;
		
		String fromAPCN = "FROM PPG_AVALIACAO.RECONSIDERACAO recons   " +
				"				JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preench ON recons.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA   " +
				"				JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitFichaPreenc ON sitFichaPreenc.ID_SITUACAO_FICHA_PREENCHIDA = preench.ID_SITUACAO_FICHA_PREENCHIDA   " +
				"				JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitFichaPreenc ON tpSitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCH   " +
				"				JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta ON fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA   " +
				"				JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA   " +
				"				JOIN CORPORATIVO.AREA_AVALIACAO area ON proposta.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO  " +
				"				JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = proposta.ID_PROGRAMA_MODALIDADE    " +
				"				JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON proposta.ID_PROP_PROGRAMA = propIes.ID_PROP_PROGRAMA AND propIes.IN_IES_PRINCIPAL = :principal   " +
				"				JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO   " +
				"				LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA  " +
				"				JOIN PPG_PCN.PROP_SITUACAO sitProposta ON sitProposta.ID_PROP_SITUACAO = proposta.ID_PROP_SITUACAO    " +
				"				JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO   " +
				"				JOIN CORPORATIVO.PESSOA pessoaCoord ON pessoaCoord.ID_PESSOA = proposta.ID_PESSOA_FISICA_COORDENADOR  " +
				"				JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON ir.ID_PESSOA = pessoaCoord.ID_PESSOA AND ir.ID_TIPO_IDENTIFICADOR = :cpf " +
				"				LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email ON email.ID_PESSOA = pessoaCoord.ID_PESSOA AND email.ID_FINALIDADE_ENDERECO IN (:comercial,:contato) AND email.IN_PRINCIPAL_FINALIDADE = :finalidade " +
				"				LEFT JOIN CORPORATIVO.TELEFONE tel ON tel.ID_PESSOA = pessoaCoord.ID_PESSOA AND tel.ID_FINALIDADE_ENDERECO IN (:comercial,:contato) AND tel.IN_PRINCIPAL_FINALIDADE = :finalidade " +
				"				JOIN PPG_PCN.PROP_TP_SITUACAO tpSitProposta ON tpSitProposta.ID_PROP_TP_SITUACAO = sitProposta.ID_PROP_TP_SITUACAO " +
				"				JOIN PPG_GESTAO.CALENDARIO_EVENTO cal ON cal.ID_CALENDARIO_EVENTO = proposta.ID_CALENDARIO_EVENTO   " +
				"				JOIN PPG_PCN.PROP_CURSO propCurso ON propCurso.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA   " +
				"				JOIN CORPORATIVO.grau_academico grau ON grau.ID_grau_academico = propCurso.ID_grau_academico " +
				"				JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA ent ON ent.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
				"					AND ent.DH_ULTIMA_ALTERACAO = (SELECT MAX(DH_ULTIMA_ALTERACAO) FROM PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA WHERE ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA)" +
				"				JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO con ON con.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO " +
				"				JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO ";
		
		String whereAPCN = "WHERE " + SQLUtil.gerarStringIn("tpSitProposta.ID_PROP_TP_SITUACAO", situacoes) +
				"			AND ((recons.VL_NOTA_MESTRADO_CTC < :nota AND recons.IN_APROVADA_MESTRADO_CTC != :aprovado) " +
				"			AND (recons.VL_NOTA_DOUTORADO_CTC < :nota AND recons.IN_APROVADA_DOUTORADO_CTC != :aprovado)) ";
		
		if (whereNumProposta){
			whereAPCN += " AND proposta.NR_SOLICITACAO = :numero AND  proposta.AN_SOLICITACAO = :ano ";
		}
		if (wherePrograma)
			whereAPCN += " AND (" +
					"	" + SQLUtil.gerarLikeSemAcentos("proposta.nm_programa", "'%' || :nomePrograma || '%'") + " " +
					"	OR " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + " " +
					") ";
		if (whereArea)
			whereAPCN += " AND area.ID_AREA_AVALIACAO = :area ";
		if (whereIes)
			whereAPCN += "	AND ies.ID_INSTITUICAO_ENSINO = :ies ";
		if(whereModalidade)
			whereAPCN += " 	AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		if (whereCalendario)
			whereAPCN += " AND cal.ID_CALENDARIO_EVENTO = :calendario ";
		if(wherePeriodo){
			whereAPCN += "AND TRUNC(proposta.dh_cadastro) BETWEEN :periodoInicial AND :periodoFinal ";
		} else if(periodoInicial != null){
			whereAPCN += "AND :periodoInicial <= TRUNC(proposta.dh_cadastro) ";
		} else if(periodoFinal !=null){
			whereAPCN += "AND TRUNC(proposta.dh_cadastro) <= :periodoFinal ";
		}
		if (whereEtapa)
			whereAPCN += " AND etapa.ID_ETAPA_AVALIACAO = :etapa ";
		
		whereAPCN  += " ORDER BY  proposta.NR_SOLICITACAO ASC, proposta.AN_SOLICITACAO ASC ";
		
		Query q = getEntityManager().createNativeQuery(selectAPCN+fromAPCN+whereAPCN);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("nota", 3);
		q.setParameter("aprovado", Boolean.TRUE);
		q.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
		q.setParameter("comercial", TipoFinalidadeEndereco.COMERCIAL);
		q.setParameter("contato", TipoFinalidadeEndereco.CONTATO);
		q.setParameter("finalidade", new Character('S'));
		
		if (whereNumProposta) {
			q.setParameter("numero", num);
			q.setParameter("ano", ano);
		}
		
		if (wherePrograma)
			q.setParameter("nomePrograma", nomePrograma);
		
		if (whereModalidade)
			q.setParameter("idModalidade", modalidade);
		
		if (whereArea)
			q.setParameter("area", area);
		
		if (whereCalendario)
			q.setParameter("calendario", calendario);
		
		if (whereIes)
			q.setParameter("ies", ies);
		
		if(wherePeriodo){
			q.setParameter("periodoInicial", periodoInicial,TemporalType.DATE);
			q.setParameter("periodoFinal", periodoFinal,TemporalType.DATE);
		} else if(periodoInicial != null){
			q.setParameter("periodoInicial", periodoInicial,TemporalType.DATE);
		} else if(periodoFinal !=null){
			q.setParameter("periodoFinal", periodoFinal,TemporalType.DATE);
		}
		
		if (whereEtapa)
			q.setParameter("etapa", etapa);
		
		List<AbstractFichaAvaliacao> resultado = new ArrayList<AbstractFichaAvaliacao>();
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			FichaAvaliacaoProposta fichaProp = new FichaAvaliacaoProposta();
			fichaProp.inicializaDados();
			
			fichaProp.getProposta().setId(parseLong(obj[i++]));
			fichaProp.getProposta().setNumero(parseLong(obj[i++]));
			fichaProp.getProposta().setAno(parseLong(obj[i++]));
			
			Object idPrograma = obj[i++];
			Object cdPrograma = obj[i++];
			Object nmPrograma = obj[i++];
			Object nmProposta = obj[i++];
			
			if (ValidatorUtil.isNotEmpty(idPrograma)){
				
				fichaProp.getProposta().getPrograma().setId(parseLong(idPrograma));
				fichaProp.getProposta().getPrograma().setCodigo(parseString(cdPrograma));
				fichaProp.getProposta().getPrograma().setNome(parseString(nmPrograma));
				
			} else
				fichaProp.getProposta().setNomePrograma(parseString(nmProposta));
			
			fichaProp.getProposta().setIntituicaoEnsino(new PropostaInstituicaoEnsino());
			fichaProp.getProposta().getIntituicaoEnsino().setId(parseLong(obj[i++]));
			fichaProp.getProposta().getIntituicaoEnsino().setInstituicao(new InstituicaoEnsino(parseLong(obj[i++])));
			fichaProp.getProposta().getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino(parseString(obj[i++]));
			fichaProp.getProposta().getIntituicaoEnsino().getInstituicao().setNmPessoa(parseString(obj[i++]));
			fichaProp.getProposta().getAreaAvaliacao().setId(parseLong(obj[i++]));
			fichaProp.getProposta().getAreaAvaliacao().setNome(parseString(obj[i++]));
			
			PessoaFisica coord = new PessoaFisica(((BigDecimal) obj[i++]).longValue());
			coord.setNmPessoa((String) obj[i++]);
			coord.setIdentificadorRegistrado(new IdentificadorRegistrado());
			coord.getIdentificadorRegistrado().setId(((BigDecimal) obj[i++]).longValue());
			coord.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String) obj[i++]);
			coord.setCorreioEletronico(new CorreioEletronico());
			coord.setTelefone(new Telefone());
			
			Object idEmail = obj[i++];
			Object dsEmail = obj[i++];
			Object idTel = obj[i++];
			Object cdTel = obj[i++];
			Object nrTel = obj[i++];
			
			if (ValidatorUtil.isNotEmpty(idEmail)){
				coord.getCorreioEletronico().setId(((BigDecimal) idEmail).longValue());
				coord.getCorreioEletronico().setDsCorreioEletronico((String) dsEmail);
			}
			
			if (ValidatorUtil.isNotEmpty(idTel)){
				coord.getTelefone().setId(((BigDecimal) idTel).longValue());
				coord.getTelefone().setCdArea((String) cdTel);
				coord.getTelefone().setNrTelefone((String) nrTel);
			}
			
			fichaProp.getProposta().setPessoa(coord);
			fichaProp.getProposta().getModalidade().setId(parseLong(obj[i++]));
			fichaProp.getProposta().getModalidade().setNome(parseString(obj[i++]));
			fichaProp.getProposta().getSituacao().setId(parseLong(obj[i++]));
			fichaProp.getProposta().getSituacao().getTipo().setId(parseLong(obj[i++]));
			fichaProp.getProposta().getSituacao().getTipo().setNome(parseString(obj[i++]));
			
			PropostaCurso propCurso = new PropostaCurso();
			propCurso.inicializaDados();
			propCurso.setId(parseLong(obj[i++]));
			propCurso.getGrauAcademico().setId(parseLong(obj[i++]));
			propCurso.getGrauAcademico().setNome(parseString(obj[i++]));
			fichaProp.getProposta().setPropostasCurso(new ArrayList<PropostaCurso>());
			fichaProp.getProposta().getPropostasCurso().add(propCurso);
			
			fichaProp.setId(parseLong(obj[i++]));
			
			fichaProp.getPreenchimentoFicha().setId(parseLong(obj[i++]));
			fichaProp.getPreenchimentoFicha().getSituacao().setId(parseLong(obj[i++]));
			fichaProp.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida());
			fichaProp.getPreenchimentoFicha().getSituacao().getTipo().setId(parseLong(obj[i++]));
			fichaProp.getPreenchimentoFicha().getSituacao().getTipo().setDescricao(parseString(obj[i++]));
			fichaProp.getPreenchimentoFicha().getReconsideracao().setNotaMestradoCtc(parseLong(obj[i++]));
			fichaProp.getPreenchimentoFicha().getReconsideracao().setNotaDoutoradoCtc(parseLong(obj[i++]));
			
			fichaProp.setEtapaHomologacao(new EtapaAvaliacao());
			fichaProp.getEtapaHomologacao().setId(parseLong(obj[i++]));
			fichaProp.getEtapaHomologacao().setNmEtapaAvaliacao(parseString(obj[i++]));
			
			if (!resultado.contains(fichaProp)){
				
				if (propCurso.getGrauAcademico().isMestradoAcademicoOrProfissional())
					fichaProp.setPossuiMestrado(true);
				else if (propCurso.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
					fichaProp.setPossuiDoutorado(true);
				
				resultado.add(fichaProp);
			}else 
				if (!((FichaAvaliacaoProposta) resultado.get(resultado.indexOf(fichaProp))).getProposta().getPropostasCurso().contains(propCurso)){
					((FichaAvaliacaoProposta) resultado.get(resultado.indexOf(fichaProp))).getProposta().getPropostasCurso().add(propCurso);
					if (propCurso.getGrauAcademico().isMestradoAcademicoOrProfissional())
						resultado.get(resultado.indexOf(fichaProp)).setPossuiMestrado(true);
					else if (propCurso.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
						resultado.get(resultado.indexOf(fichaProp)).setPossuiDoutorado(true);
				}
		}
		
		return resultado;
	}
	
	/**
	 * Recupera as fichas de avaliação de acordo com as propostas Minter/Dinter
	 * não recomendadas
	 * 
	 * @param num
	 * @param ano
	 * @param nomePrograma
	 * @param ies
	 * @param area
	 * @param situacoes
	 * @param etapa
	 * @return
	 */
	public List<AbstractFichaAvaliacao> findPropostasMinterDinterNaoRecomendadas(Long num, Long ano, 
			String nomePrograma, Long ies, Long area, List<Long> situacoes, Long etapa){
		
		boolean whereIes = (ies != null && ies > 0) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereArea = (area != null && area > 0 ? true : false);
		boolean whereNumProposta = (num != null && ano != null && num > 0 && ano > 0);
		boolean whereEtapa = (etapa != null && etapa > 0);
		
		String selectMD = "SELECT   proposta.ID_PROPOSTA_MINTER_DINTER," +
				"					proposta.nr_prop_minter_dinter, " +
				"					proposta.an_prop_minter_dinter, " +
				"					programa.ID_PROGRAMA," +
				"					programa.nm_programa," +
				"					programa.CD_PROGRAMA_PPG," +
				"					pessoaCoord.ID_PESSOA AS idCoord," +
				"					pessoaCoord.NM_PESSOA AS nmCoord," +
				"					ir.ID_IDENTIFICADOR_REGISTRADO, " +
				"					ir.DS_IDENTIFICADOR_REGISTRADO, " +
				"					email.ID_CORREIO_ELETRONICO, " +
				"					email.DS_CORREIO_ELETRONICO, " +
				"					tel.ID_TELEFONE, " +
				"					tel.CD_AREA, " +
				"					tel.NR_TELEFONE," +
				"					tpMD.ID_TIPO_MINTER_DINTER," +
				"					tpMD.DS_TIPO_MINTER_DINTER," +
				"					ies.ID_INSTITUICAO_ENSINO," +
				"					ies.sg_instituicao_ensino, " +
				"					pessoaIes.nm_pessoa," +
				"					iesR.ID_INSTITUICAO_ENSINO AS idIesR," +
				"					iesR.sg_instituicao_ensino AS sgIesR, " +
				"					pessoaIesR.nm_pessoa AS nmIesR, " +
				"					modalidade.ID_PROGRAMA_MODALIDADE," +
				"					modalidade.NM_PROGRAMA_MODALIDADE, " +
				"					area.ID_AREA_AVALIACAO," +
				"					area.nm_area_avaliacao," +
				"					sitProposta.ID_SITUACAO_PROP_MINTER_DINTER, " +
				"					tpSitProposta.ID_PROP_TP_SITUACAO," +
				"					tpSitProposta.NM_PROP_TP_SITUACAO," +
				"					fichaProposta.ID_FICHA_AVAL_MINTER_DINTER, " +
				"					preench.ID_FICHA_AVALIACAO_PREENCHIDA," +
				"					etapa.ID_ETAPA_AVALIACAO," +
				"					etapa.NM_ETAPA_AVALIACAO ";
		
		String fromMD = "FROM PPG_AVALIACAO.RECONSIDERACAO recons   " +
				"				JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preench ON recons.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA   " +
				"				JOIN PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA sitFichaPreenc ON sitFichaPreenc.ID_SITUACAO_FICHA_PREENCHIDA = preench.ID_SITUACAO_FICHA_PREENCHIDA   " +
				"				JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpSitFichaPreenc ON tpSitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCHID = sitFichaPreenc.ID_TP_SITUACAO_FICHA_PREENCH  " + 
				"				JOIN PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProposta ON fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA = preench.ID_FICHA_AVALIACAO_PREENCHIDA " +
				"				JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER proposta ON proposta.ID_PROPOSTA_MINTER_DINTER = fichaProposta.ID_PROPOSTA_MINTER_DINTER " +
				"				JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA " +
				"				JOIN PPG_GESTAO.TIPO_MINTER_DINTER tpMD ON tpMD.ID_TIPO_MINTER_DINTER = proposta.ID_TIPO_MINTER_DINTER " +
				"				JOIN CORPORATIVO.AREA_CONHECIMENTO areaCon ON areaCon.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
				"				JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaCon.ID_AREA_AVALIACAO " +
				"				JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON programa.ID_PROGRAMA_MODALIDADE = modalidade.ID_PROGRAMA_MODALIDADE " +
				"				JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON proposta.ID_IES_PROMOTORA = ies.ID_INSTITUICAO_ENSINO " +
				"				JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"				JOIN CORPORATIVO.INSTITUICAO_ENSINO iesR ON proposta.ID_IES_RECEPTORA = iesR.ID_INSTITUICAO_ENSINO " +
				"				JOIN CORPORATIVO.PESSOA pessoaIesR ON pessoaIesR.ID_PESSOA = iesR.ID_INSTITUICAO_ENSINO " +
				"				JOIN CORPORATIVO.RELACIONAMENTO_PROGRAMA_IES relProgIes ON relProgIes.ID_PROGRAMA_SNPG = programa.ID_PROGRAMA " +
				"					AND relProgIes.DT_FIM_VIGENCIA IS NULL " +
				"				JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = relProgIes.ID_RELACIONAMENTO " +
				"				JOIN CORPORATIVO.PAPEL_PESSOA papel ON papel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
				"				JOIN CORPORATIVO.PESSOA pessoaCoord ON pessoaCoord.ID_PESSOA = papel.ID_PESSOA " +
				"				JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON ir.ID_PESSOA = pessoaCoord.ID_PESSOA " +
				"					AND ir.ID_TIPO_IDENTIFICADOR = :cpf " +
				"				LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email ON email.ID_PESSOA = pessoaCoord.ID_PESSOA " +
				"					AND email.ID_FINALIDADE_ENDERECO IN (:comercial,:contato) " +
				"					AND email.IN_PRINCIPAL_FINALIDADE = :finalidade " +
				"				LEFT JOIN CORPORATIVO.TELEFONE tel ON tel.ID_PESSOA = pessoaCoord.ID_PESSOA " +
				"					AND tel.ID_FINALIDADE_ENDERECO IN (:comercial,:contato) " +
				"					AND tel.IN_PRINCIPAL_FINALIDADE = :finalidade " +
				"				JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER sitProposta ON sitProposta.ID_SITUACAO_PROP_MINTER_DINTER = proposta.ID_SITUACAO_PROP_MINTER_DINTER " +
				"				JOIN PPG_PCN.PROP_TP_SITUACAO tpSitProposta ON tpSitProposta.ID_PROP_TP_SITUACAO = sitProposta.ID_PROP_TP_SITUACAO " +
				"				JOIN PPG_MINTER_DINTER.ENTIDADE_AVAL_MINTER_DINTER ent ON ent.ID_PROPOSTA_MINTER_DINTER = proposta.ID_PROPOSTA_MINTER_DINTER " +
				"					AND ent.DH_ULTIMA_ALTERACAO = (SELECT MAX(DH_ULTIMA_ALTERACAO) FROM PPG_MINTER_DINTER.ENTIDADE_AVAL_MINTER_DINTER WHERE ID_PROPOSTA_MINTER_DINTER = proposta.ID_PROPOSTA_MINTER_DINTER) " +
				"				JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO con ON con.ID_CONTEXTO_AVALIACAO = ent.ID_CONTEXTO_AVALIACAO " +
				"				JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = con.ID_ETAPA_AVALIACAO ";
		
		String whereMD = "WHERE " + SQLUtil.gerarStringIn("tpSitProposta.ID_PROP_TP_SITUACAO", situacoes) +
				" AND (recons.IN_APROVADA_MESTRADO !=:aprovado AND recons.IN_APROVADA_DOUTORADO != :aprovado) ";
		
		if (whereNumProposta){
			whereMD += " AND proposta.nr_prop_minter_dinter = :numero AND  proposta.an_prop_minter_dinter = :ano ";
		}
		if (wherePrograma)
			whereMD += " AND (" +
					"	" + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + " " +
					") ";
		if (whereArea)
			whereMD += " AND area.ID_AREA_AVALIACAO = :area ";
		if (whereIes)
			whereMD += "	AND ies.ID_INSTITUICAO_ENSINO = :ies ";
		if (whereEtapa)
			whereMD += " AND etapa.ID_ETAPA_AVALIACAO = :etapa ";
		
		whereMD  += " ORDER BY  proposta.nr_prop_minter_dinter ASC, proposta.an_prop_minter_dinter ASC ";
		
		Query q = getEntityManager().createNativeQuery(selectMD+fromMD+whereMD);
		
		q.setParameter("aprovado", Boolean.TRUE);
		q.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
		q.setParameter("comercial", TipoFinalidadeEndereco.COMERCIAL);
		q.setParameter("contato", TipoFinalidadeEndereco.CONTATO);
		q.setParameter("finalidade", new Character('S'));
		
		if (whereNumProposta) {
			q.setParameter("numero", num);
			q.setParameter("ano", ano);
		}
		
		if (wherePrograma)
			q.setParameter("nomePrograma", nomePrograma);
		
		if (whereArea)
			q.setParameter("area", area);
		
		if (whereIes)
			q.setParameter("ies", ies);
		
		if (whereEtapa)
			q.setParameter("etapa", etapa);
		
		List<AbstractFichaAvaliacao> resultado = new ArrayList<AbstractFichaAvaliacao>();
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			PropostaMinterDinter prop = new PropostaMinterDinter();
			prop.inicializaDados();
			
			prop.setId(parseLong(obj[i++]));
			prop.setNumeroProposta(parseLong(obj[i++]));
			prop.setAnoProposta(parseLong(obj[i++]));
			
			Object idPrograma = obj[i++];
			Object nmPrograma = obj[i++];
			Object cdPrograma = obj[i++];
			
			prop.getPrograma().setId(parseLong(idPrograma));
			prop.getPrograma().setCodigo(parseString(cdPrograma));
			prop.getPrograma().setNome(parseString(nmPrograma));
	
			PessoaFisica coord = new PessoaFisica(((BigDecimal) obj[i++]).longValue());
			coord.setNmPessoa((String) obj[i++]);
			coord.setIdentificadorRegistrado(new IdentificadorRegistrado());
			coord.getIdentificadorRegistrado().setId(((BigDecimal) obj[i++]).longValue());
			coord.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String) obj[i++]);
			coord.setCorreioEletronico(new CorreioEletronico());
			coord.setTelefone(new Telefone());
			
			Object idEmail = obj[i++];
			Object dsEmail = obj[i++];
			Object idTel = obj[i++];
			Object cdTel = obj[i++];
			Object nrTel = obj[i++];
			
			if (ValidatorUtil.isNotEmpty(idEmail)){
				coord.getCorreioEletronico().setId(((BigDecimal) idEmail).longValue());
				coord.getCorreioEletronico().setDsCorreioEletronico((String) dsEmail);
			}
			
			if (ValidatorUtil.isNotEmpty(idTel)){
				coord.getTelefone().setId(((BigDecimal) idTel).longValue());
				coord.getTelefone().setCdArea((String) cdTel);
				coord.getTelefone().setNrTelefone((String) nrTel);
			}
			
			prop.getPrograma().setCoordenadorPrograma(new CoordenadorPrograma());
			prop.getPrograma().getCoordenadorPrograma().inicializaDados();
			prop.getPrograma().getCoordenadorPrograma().getRelacionamento().getSubPapel().setPessoa(coord);
			
			prop.setTipo(new TipoMinterDinter());
			prop.getTipo().setId(parseLong(obj[i++]));
			prop.getTipo().setDenominacao(parseString(obj[i++]));
			prop.setIesPromotora(new InstituicaoEnsino(parseLong(obj[i++])));
			prop.getIesPromotora().setSgInstituicaoEnsino(parseString(obj[i++]));
			prop.getIesPromotora().setNmPessoa(parseString(obj[i++]));
			prop.setIesReceptora(new InstituicaoEnsino(parseLong(obj[i++])));
			prop.getIesReceptora().setSgInstituicaoEnsino(parseString(obj[i++]));
			prop.getIesReceptora().setNmPessoa(parseString(obj[i++]));
			prop.getPrograma().setModalidade(new ProgramaModalidade());
			prop.getPrograma().getModalidade().setId(parseLong(obj[i++]));
			prop.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			prop.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
			prop.getAreaAvaliacao().setNome(parseString(obj[i++]));
			prop.getSituacao().setId(parseLong(obj[i++]));
			prop.getSituacao().setTipo(new TipoSituacaoProjeto(parseLong(obj[i++])));
			prop.getSituacao().getTipo().setNome(parseString(obj[i++]));
			
			FichaAvaliacaoMinterDinter ficha = new FichaAvaliacaoMinterDinter();
			ficha.inicializaDados();
			ficha.setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().setId(parseLong(obj[i++]));
			ficha.setProposta(prop);
			ficha.setEtapaAvaliacao(new EtapaAvaliacao());
			ficha.getEtapaAvaliacao().setId(parseLong(obj[i++]));
			ficha.getEtapaAvaliacao().setNmEtapaAvaliacao(parseString(obj[i++]));
			
			if (!resultado.contains(ficha))
				resultado.add(ficha);

		}
		
		return resultado;
	}
	
	/**
	 * Método responsável pela a estutura da ficha de avaliação
	 * 
	 * @param obj
	 * @param tipoAvaliacao
	 * @return
	 */
	private Pair<AbstractFichaAvaliacao, Integer> montarFicha (Object[] obj, Long tipoAvaliacao){

		int i = 0;
		
		AbstractFichaAvaliacao fichaProposta = null;
		
		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS) {
			
			fichaProposta = new FichaAvaliacaoProposta();
			((FichaAvaliacaoProposta) fichaProposta).inicializaDados();
			
			((FichaAvaliacaoProposta) fichaProposta).getProposta().inicializaDados();
			((FichaAvaliacaoProposta) fichaProposta).getProposta().setId(getLongObject(obj[i++]));
			((FichaAvaliacaoProposta) fichaProposta).getProposta().setNumero(getLongObject(obj[i++]));
			((FichaAvaliacaoProposta) fichaProposta).getProposta().setAno(getLongObject(obj[i++]));
			((FichaAvaliacaoProposta) fichaProposta).getProposta().getIntituicaoEnsino().inicializaDados();
			((FichaAvaliacaoProposta) fichaProposta).getProposta().getIntituicaoEnsino().getInstituicao().setId(getLongObject(obj[i++]));
			((FichaAvaliacaoProposta) fichaProposta).getProposta().getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino(getStringObject(obj[i++]));
			((FichaAvaliacaoProposta) fichaProposta).getProposta().getIntituicaoEnsino().getInstituicao().setNmPessoa(getStringObject(obj[i++]));
			
			Object idProg = obj[i++];
			Object nmProg = obj[i++];
			Object nmProp = obj[i++];
			
			if (ValidatorUtil.isNotEmpty(idProg)){
				((FichaAvaliacaoProposta) fichaProposta).getProposta().getPrograma().setId(getLongObject(idProg));
				((FichaAvaliacaoProposta) fichaProposta).getProposta().getPrograma().setNome(getStringObject(nmProg));
				((FichaAvaliacaoProposta) fichaProposta).getProposta().setNomePrograma("");
			} else {
				((FichaAvaliacaoProposta) fichaProposta).getProposta().getPrograma().setId(0);
				((FichaAvaliacaoProposta) fichaProposta).getProposta().getPrograma().setNome("");
				((FichaAvaliacaoProposta) fichaProposta).getProposta().setNomePrograma(getStringObject(nmProp));
			}
			
			((FichaAvaliacaoProposta) fichaProposta).getProposta().getModalidade().setId(getLongObject(obj[i++]));
			((FichaAvaliacaoProposta) fichaProposta).getProposta().getModalidade().setNome(getStringObject(obj[i++]));
			((FichaAvaliacaoProposta) fichaProposta).getProposta().getAreaAvaliacao().setId(getLongObject(obj[i++]));
			((FichaAvaliacaoProposta) fichaProposta).getProposta().getAreaAvaliacao().setNome(getStringObject(obj[i++]));
			((FichaAvaliacaoProposta) fichaProposta).getProposta().getSituacao().setId(getLongObject(obj[i++]));
			((FichaAvaliacaoProposta) fichaProposta).getProposta().getSituacao().getTipo().setId(getLongObject(obj[i++]));
			((FichaAvaliacaoProposta) fichaProposta).getProposta().getSituacao().getTipo().setNome(getStringObject(obj[i++]));
			
			fichaProposta.setId(getLongObject(obj[i++]));
			fichaProposta.setFicha(new FichaAvaliacao());
			fichaProposta.getFicha().inicializaDados();
			fichaProposta.getFicha().setId(getLongObject(obj[i++]));
			fichaProposta.setFichaArea(new FichaAreaAvaliacao());
			fichaProposta.getFichaArea().inicializaDados();
			fichaProposta.getFichaArea().setId(getLongObject(obj[i++]));
			fichaProposta.getFichaArea().getSituacao().setId(getLongObject(obj[i++]));
			fichaProposta.getFichaArea().getSituacao().setTipo(getLongObject(obj[i++]));
			fichaProposta.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			fichaProposta.getPreenchimentoFicha().inicializaDados();
			fichaProposta.getPreenchimentoFicha().getReconsideracao().setId(getLongObject(obj[i++]));
			fichaProposta.getPreenchimentoFicha().setId(getLongObject(obj[i++]));
			fichaProposta.getPreenchimentoFicha().getSituacao().setId(getLongObject(obj[i++]));
			fichaProposta.getPreenchimentoFicha().getSituacao().setConsultor(new RelacionamentoPessoa(getLongObject(obj[i++])));
			
			fichaProposta.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida());
			fichaProposta.getPreenchimentoFicha().getSituacao().getTipo().setId(getLongObject(obj[i++]));
			fichaProposta.getPreenchimentoFicha().getSituacao().getTipo().setDescricao(getStringObject(obj[i++]));
		
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS) {
			
			fichaProposta = new FichaAvaliacaoPrograma();
			
			FichaAvaliacaoPrograma ficha = (FichaAvaliacaoPrograma)fichaProposta;
			
			ficha.setFicha(new FichaAvaliacao());
			ficha.getFicha().setId(parseLong(obj[i++]));
			ficha.getFicha().setNome(parseString(obj[i++]));
			ficha.setPrograma(new Programa(parseLong(obj[i++])));
			ficha.getPrograma().setNome(parseString(obj[i++]));
			ficha.getPrograma().setCodigo(parseString(obj[i++]));
			ficha.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ficha.getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ficha.getPrograma().getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			ficha.getPrograma().setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			ficha.getPrograma().getAreaConhecimento().setNome(parseString(obj[i++]));
			ficha.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			ficha.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ficha.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			ficha.setAvaliacaoPrograma(new AvaliacaoPrograma(parseLong(obj[i++])));
			ficha.getAvaliacaoPrograma().setSituacao(new SituacaoAvaliacaoPrograma());
			ficha.getAvaliacaoPrograma().getSituacao().setId(parseLong(obj[i++]));
			ficha.getAvaliacaoPrograma().getSituacao().setTipo(new TipoSituacaoAvaliacaoPrograma(parseLong(obj[i++]), parseString(obj[i++])));
			
			ficha.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			ficha.getPreenchimentoFicha().inicializaDados();
			ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().inicializaDados();
			ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().getSituacao().setId(((BigDecimal)obj[i++]).longValue());
			ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().getSituacao().setTipoSituacao(new TipoSituacaoFicha(((BigDecimal)obj[i++]).longValue()));
			ficha.getPreenchimentoFicha().setId(((BigDecimal)obj[i++]).longValue());
			ficha.getPreenchimentoFicha().getSituacao().setId(((BigDecimal)obj[i++]).longValue());
			ficha.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida(((BigDecimal)obj[i++]).intValue()));
			ficha.getPreenchimentoFicha().getSituacao().getTipo().setDescricao((String)obj[i++]);
			ficha.getPreenchimentoFicha().getSituacao().setConsultor(new RelacionamentoPessoa(((BigDecimal)obj[i++]).longValue()));
			ficha.setId(parseLong(obj[i++]));
			ficha.getPreenchimentoFicha().setReconsideracao(new Reconsideracao());
			ficha.getPreenchimentoFicha().getReconsideracao().setId(parseLong(obj[i++]));
			
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER) {
			
			fichaProposta = new FichaAvaliacaoMinterDinter();
			((FichaAvaliacaoMinterDinter) fichaProposta).inicializaDados();
			
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().inicializaDados();
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().setId(getLongObject(obj[i++]));
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().setNumeroProposta(getLongObject(obj[i++]));
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().setAnoProposta(getLongObject(obj[i++]));
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().setTipo(new TipoMinterDinter());
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getTipo().setId(getLongObject(obj[i++]));
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getTipo().setDenominacao(getStringObject(obj[i++]));
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getTipo().setSigla(getStringObject(obj[i++]));
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().setIesPromotora(new InstituicaoEnsino());
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getIesPromotora().inicializarVariaveis();
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getIesPromotora().setId(getLongObject(obj[i++]));
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getIesPromotora().setSgInstituicaoEnsino(getStringObject(obj[i++]));
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getIesPromotora().setNmPessoa(getStringObject(obj[i++]));
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().setIesReceptora(new InstituicaoEnsino());
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getIesReceptora().inicializarVariaveis();
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getIesReceptora().setId(getLongObject(obj[i++]));
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getIesReceptora().setSgInstituicaoEnsino(getStringObject(obj[i++]));
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getIesReceptora().setNmPessoa(getStringObject(obj[i++]));
			
			Object idProg = obj[i++];
			Object nmProg = obj[i++];
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().setPrograma(new Programa());
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getPrograma().inicializarVariaveis();
			
			if (ValidatorUtil.isNotEmpty(idProg)){
				((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getPrograma().setId(getLongObject(idProg));
				((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getPrograma().setNome(getStringObject(nmProg));
			}
			
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getPrograma().setModalidade(new ProgramaModalidade());
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getPrograma().getModalidade().setId(getLongObject(obj[i++]));
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getPrograma().getModalidade().setNome(getStringObject(obj[i++]));
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getPrograma().setAreaConhecimento(new AreaConhecimento());
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getAreaAvaliacao().setId(getLongObject(obj[i++]));
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getAreaAvaliacao().setNome(getStringObject(obj[i++]));
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getSituacao().setId(getLongObject(obj[i++]));
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getSituacao().setTipo(new TipoSituacaoProjeto());
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getSituacao().getTipo().setId(getLongObject(obj[i++]));
			((FichaAvaliacaoMinterDinter) fichaProposta).getProposta().getSituacao().getTipo().setNome(getStringObject(obj[i++]));
			
			fichaProposta.setId(getLongObject(obj[i++]));
			fichaProposta.setFicha(new FichaAvaliacao());
			fichaProposta.getFicha().inicializaDados();
			fichaProposta.getFicha().setId(getLongObject(obj[i++]));
			fichaProposta.setFichaArea(new FichaAreaAvaliacao());
			fichaProposta.getFichaArea().inicializaDados();
			fichaProposta.getFichaArea().setId(getLongObject(obj[i++]));
			fichaProposta.getFichaArea().getSituacao().setId(getLongObject(obj[i++]));
			fichaProposta.getFichaArea().getSituacao().setTipo(getLongObject(obj[i++]));
			fichaProposta.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			fichaProposta.getPreenchimentoFicha().inicializaDados();
			fichaProposta.getPreenchimentoFicha().getReconsideracao().setId(getLongObject(obj[i++]));
			fichaProposta.getPreenchimentoFicha().setId(getLongObject(obj[i++]));
			fichaProposta.getPreenchimentoFicha().getSituacao().setId(getLongObject(obj[i++]));
			fichaProposta.getPreenchimentoFicha().getSituacao().setConsultor(new RelacionamentoPessoa(getLongObject(obj[i++])));
			fichaProposta.getPreenchimentoFicha().getSituacao().setTipo(new TipoSituacaoFichaPreenchida());
			fichaProposta.getPreenchimentoFicha().getSituacao().getTipo().setId(getLongObject(obj[i++]));
			fichaProposta.getPreenchimentoFicha().getSituacao().getTipo().setDescricao(getStringObject(obj[i++]));
		}
		return new Pair<AbstractFichaAvaliacao, Integer>(fichaProposta,i);
	}
	
	private Long getLongObject(Object obj){
		return ((BigDecimal) obj).longValue();
	}
	
	private String getStringObject(Object obj){
		return ((String) obj);
	}
	
	/**
	 * Responsável pelas propostas Minter/Dinter de acordo com com os projetos
	 * Minter/Dinter
	 * 
	 * @param projetos
	 * @return
	 */
	public Map<PropostaMinterDinter, Reconsideracao> findReconsideracaoByProjetosMinterDinter(List<Long> projetos) {
		
		String sql =" SELECT prop.ID_PROPOSTA_MINTER_DINTER ," +
				"			 prop.ID_TIPO_MINTER_DINTER, " +
				"			 recon.ID_RECONSIDERACAO, " +
				"			 recon.IN_APROVADA_MESTRADO , " +
				"			 recon.IN_APROVADA_DOUTORADO  " +
				"	  FROM PPG_MINTER_DINTER.FICHA_AVALIACAO_MINTER_DINTER fichaProp " +
				"		JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER prop ON fichaProp.ID_PROPOSTA_MINTER_DINTER = prop.ID_PROPOSTA_MINTER_DINTER " +
				"		JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA fichaPreen ON fichaProp.id_ficha_avaliacao_preenchida = fichaPreen.id_ficha_avaliacao_preenchida " +
				"		JOIN PPG_AVALIACAO.RECONSIDERACAO recon ON  recon.ID_FICHA_AVALIACAO_PREENCHIDA = fichaPreen.ID_FICHA_AVALIACAO_PREENCHIDA " +
				"	  WHERE "+ SQLUtil.gerarStringIn("prop.ID_PROPOSTA_MINTER_DINTER", projetos) ;
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Map<PropostaMinterDinter, Reconsideracao> resultado = new HashMap<PropostaMinterDinter, Reconsideracao>();
		
		for (Object[] obj : result){
			int i = 0;
			
			Reconsideracao reconsideracao = new Reconsideracao();
			PropostaMinterDinter prop = new PropostaMinterDinter();
			
			prop.setId(((BigDecimal) obj[i++]).longValue());
			prop.setTipo(new TipoMinterDinter(((BigDecimal) obj[i++]).longValue()));
			reconsideracao.setId(((BigDecimal) obj[i++]).longValue());
			reconsideracao.setAprovadaMestrado((((BigDecimal) obj[i++]).longValue()) == 0 ? Boolean.FALSE : Boolean.TRUE);
			reconsideracao.setAprovadaDoutorado((((BigDecimal) obj[i++]).longValue()) == 0 ? Boolean.FALSE : Boolean.TRUE);
			
			if (!resultado.containsKey(prop))
				resultado.put(prop, reconsideracao);
		}
		
		return resultado;
	}
	
	public Map<FichaAvaliacaoPreenchida, Reconsideracao> findByPreenchimentoFicha(List<Long> idPreenchimento){
		String hql = " SELECT r " +
					 " FROM Reconsideracao r " +
					 " WHERE " + SQLUtil.gerarStringIn("r.preenchimentoFicha.id", idPreenchimento);
		
		Query q = getEntityManager().createQuery(hql);
		
		Map<FichaAvaliacaoPreenchida, Reconsideracao> resultado = new HashMap<FichaAvaliacaoPreenchida, Reconsideracao>();
		List<Reconsideracao> lista = q.getResultList();
		
		for (Reconsideracao r : lista){
			
			resultado.put(r.getPreenchimentoFicha(), r);
			
		}
		
		return resultado;
	}
	
	public List<AbstractFichaAvaliacao> findFichasAvaliacaoProgramaGeral(String nomePrograma, Long modalidade,Long periodo, Long etapa, 
			Long relacionamento,List<Long> ies, List<Long> area, List<Long> situacaoFicha, List<Long> situacaoProp, 
			boolean considerarClientelaValida, boolean homologacaoCTCOuListagemHomologacaoCTC, PaginacaoListagem paginacao) throws DAOException{
		
		boolean whereIes = ValidatorUtil.isNotEmpty(ies) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereModalidade = (modalidade != null && modalidade > 0 ? true : false);
		boolean whereArea = ValidatorUtil.isNotEmpty(area) ? true : false;
		boolean wherePeriodo = (periodo != null && periodo > 0 ? true : false);
		boolean whereEtapa = (etapa != null && etapa > 0 ? true : false);
		boolean whereSituacaoPreenchimento = (ValidatorUtil.isNotEmpty(situacaoFicha) ? true : false);
		boolean whereSituacaoProposta = (ValidatorUtil.isNotEmpty(situacaoProp) ? true : false);
		boolean whereRelacionamento = (relacionamento != null && relacionamento > 0 ? true : false);
		
		String projecao = "";
		String sql = "";

		projecao =  " SELECT DISTINCT ficha.id_ficha_avaliacao, " +
					" ficha.NM_FICHA_AVALIACAO, " +
					" programa.ID_PROGRAMA, " +
					" programa.NM_PROGRAMA, " +
					" programa.CD_PROGRAMA_PPG, " +
					" ies.id_instituicao_ensino, " +
					" ies.sg_instituicao_ensino, " +
					" pessoaIes.nm_pessoa, " +
					" areaC.ID_AREA_CONHECIMENTO, " +
					" areaC.NM_AREA_CONHECIMENTO, " +
					" area.id_area_avaliacao, " +
					" area.nm_area_avaliacao, " +
					" modalidade.ID_PROGRAMA_MODALIDADE, " +
					" modalidade.NM_PROGRAMA_MODALIDADE, " +
					" avaliacaoPrograma.ID_AVALIACAO_PROGRAMA, " +
					" situacaoAvaliacaoPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA, " +
					" tpSituacaoAvaliacaoPrograma.ID_TP_SITUACAO_AVAL_PROG, " +
					" tpSituacaoAvaliacaoPrograma.DS_TP_SITUACAO_AVAL_PROG, " +
					" sitFichaArea.id_sit_ficha_area_avaliacao, " +
					" sitFichaArea.tp_sit_ficha_area_avaliacao, " +
					" fichaAvaliacaoPrograma.id_ficha_avaliacao_preenchida, " +
					" sitFichaPreenc.id_situacao_ficha_preenchida, " +
					" tpSitFichaPreenc.id_tp_situacao_ficha_preenchid, " +
					" tpSitFichaPreenc.ds_tp_situacao_ficha_preenchid, " +
					" sitFichaPreenc.id_relacionamento, " +
					" fichaAvaliacaoPrograma.ID_FICHA_AVALIACAO_PROGRAMA," +
					" recons.ID_RECONSIDERACAO ";
		
		sql = BaseQuery.from + BaseQuery.joinAvaliacaoPrograma;
		
		sql += " WHERE ( " +
			   "	etapa.ID_TP_ETAPA = :tpRecon " +
			   "	OR ( " +
			   "		etapa.ID_TP_ETAPA = :tpCTC " +
			   "		AND etapa.ID_SUBTP_ETAPA = :subtpRecon " +
			   "	) " +
			   " ) ";
		
		if(wherePrograma){
			sql += " AND ( " + 
								SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + 
								" OR " + SQLUtil.gerarLikeSemAcentos("programa.cd_programa_ppg", "'%' || :nomePrograma || '%'") + 
						 " ) ";
		}
		
		if (whereArea)
			sql += " AND " + SQLUtil.gerarStringIn("area.ID_AREA_AVALIACAO", area);
		
		if (whereIes)
			sql += " AND " + SQLUtil.gerarStringIn("ies.ID_INSTITUICAO_ENSINO", ies);
		
		if (whereSituacaoProposta){
			sql += " AND " + SQLUtil.gerarStringIn("tpSituacaoAvaliacaoPrograma.ID_TP_SITUACAO_AVAL_PROG", situacaoProp);
		}
		
		if (whereSituacaoPreenchimento)
			sql += " AND " + SQLUtil.gerarStringIn("tpSitFichaPreenc.id_tp_situacao_ficha_preenchid", situacaoFicha);
		
		if(wherePeriodo)
			sql += " AND periodo.ID_PERIODO_AVALIACAO = :idPeriodo ";
		
		if (whereEtapa)
			sql += " AND etapa.ID_ETAPA_AVALIACAO = :etapa ";
		
		if (whereRelacionamento){
			if (homologacaoCTCOuListagemHomologacaoCTC)
				sql += " AND EXISTS (SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO relContexto " +
						"			 WHERE relContexto.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
						"				AND relContexto.ID_RELACIONAMENTO = :rel" +
						"				AND relContexto.IN_RELATOR_CTC = :relator) ";
			else
				sql += " AND EXISTS (SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO relContexto " +
						"			 WHERE relContexto.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
						"				AND relContexto.ID_RELACIONAMENTO = :rel) ";
		}
		if (whereModalidade)
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		
		if (considerarClientelaValida) {
			sql += " AND ( " +
					 	 "	clientela.dh_inicio_contexto <= :hoje " +
					 	 "	AND clientela.dh_fim_contexto >= :hoje " +
					 	 " ) " +
					 	 " AND entAval.IN_ATIVO = :ativo ";
		}
		
		String order = " ORDER BY fichaAvaliacaoPrograma.ID_FICHA_AVALIACAO_PROGRAMA ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql + order);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("tpRecon", TipoEtapa.RECONSIDERACAO);
		q.setParameter("tpCTC", TipoEtapa.HOMOLOGACAO_CTC);
		q.setParameter("subtpRecon", SubtipoEtapa.RECONSIDERACAO);
		q.setParameter("tipoAval", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		
		if (wherePeriodo)
			q.setParameter("idPeriodo", periodo);
		
		if (whereEtapa)
			q.setParameter("etapa", etapa);
		
		if (whereRelacionamento)
			q.setParameter("rel", relacionamento);
		
		if(whereModalidade)
			q.setParameter("idModalidade", modalidade);

		if (wherePrograma)
			q.setParameter("nomePrograma", nomePrograma);
		
		if (considerarClientelaValida){
			q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
			q.setParameter("ativo", Boolean.TRUE);
		}
		
		if (homologacaoCTCOuListagemHomologacaoCTC)
			q.setParameter("relator", Boolean.TRUE);
		
		if (paginacao != null) {
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM (" +projecao + sql + order+ ") ");
			
			qCount.setParameter("principal", Boolean.TRUE);
			qCount.setParameter("tpRecon", TipoEtapa.RECONSIDERACAO);
			qCount.setParameter("tpCTC", TipoEtapa.HOMOLOGACAO_CTC);
			qCount.setParameter("subtpRecon", SubtipoEtapa.RECONSIDERACAO);
			qCount.setParameter("tipoAval", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
			
			if (wherePeriodo)
				qCount.setParameter("idPeriodo", periodo);

			if (whereEtapa)
				qCount.setParameter("etapa", etapa);
			
			if (whereRelacionamento)
				qCount.setParameter("rel", relacionamento);
			
			if (whereModalidade)
				qCount.setParameter("idModalidade", modalidade);
			
			if (wherePrograma)
				qCount.setParameter("nomePrograma", nomePrograma);
			
			if (considerarClientelaValida){
				qCount.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
				qCount.setParameter("ativo", Boolean.TRUE);
			}
			
			if (homologacaoCTCOuListagemHomologacaoCTC)
				qCount.setParameter("relator", Boolean.TRUE);
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<AbstractFichaAvaliacao> listaFichas = new ArrayList<AbstractFichaAvaliacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for (Object[] obj : result) {
			AbstractFichaAvaliacao ficha = montarFicha(obj, TipoAvaliacao.AVALIACAO_DE_PROGRAMAS).getFirst();
			if (ValidatorUtil.isNotEmpty(ficha) && !listaFichas.contains(ficha)){
				listaFichas.add(ficha);
			}
		}
		
		return listaFichas;
	}
	
	public int isRelatorHomologacaoCtc(Long tipoAvaliacao, Long relacionamento, List<Long> situacaoFicha, 
			List<Long> situacaoProp, boolean considerarClientelaValida, boolean homologacaoCTCOuListagemHomologacaoCTC) throws DAOException{
		
		boolean whereSituacaoPreenchimento = (ValidatorUtil.isNotEmpty(situacaoFicha) ? true : false);
		boolean whereRelacionamento = (relacionamento != null && relacionamento > 0 ? true : false);
		
		String projecao = "	SELECT count(1)"; 
		
		String sql = BaseQuery.from + BaseQuery.joinMinterDinter;
			
		sql += " WHERE ficha.IN_ATIVO = :fichaAtiva " +
					 " AND sitFichaArea.TP_SIT_FICHA_AREA_AVALIACAO = :chancelada " +
					 " AND ( " +
					 "	etapa.ID_TP_ETAPA = :tpRecon " +
					 "	OR ( " +
					 "		etapa.ID_TP_ETAPA = :tpCTC " +
					 "		AND etapa.ID_SUBTP_ETAPA = :subtpRecon " +
					 "	) " +
					 " ) " +
					 " AND periodo.ID_TP_AVALIACAO = :tipoAval ";
		
		
		sql += " AND " + SQLUtil.gerarStringIn("tpSitProposta.id_prop_tp_situacao", situacaoProp);
		
		if (whereSituacaoPreenchimento)
			sql += " AND " + SQLUtil.gerarStringIn("tpSitFichaPreenc.id_tp_situacao_ficha_preenchid", situacaoFicha);
		
		if (whereRelacionamento){
			sql += " AND EXISTS (SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO relContexto " +
					"			 WHERE relContexto.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
					"				AND relContexto.ID_RELACIONAMENTO = :rel" +
					"				AND relContexto.IN_RELATOR_CTC = :relator) ";
		}
		
		if (considerarClientelaValida) {
			sql += " AND ( " +
					 	 "	clientela.dh_inicio_contexto <= :hoje " +
					 	 "	AND clientela.dh_fim_contexto >= :hoje " +
					 	 " ) " +
					 	 " AND entAval.IN_ATIVO = :ativo ";
		}
		
		Query q = getEntityManager().createNativeQuery(projecao + sql);
		q.setParameter("fichaAtiva", Boolean.TRUE);
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		q.setParameter("tipoAval", tipoAvaliacao);
		q.setParameter("tpRecon", TipoEtapa.HOMOLOGACAO_RECONSIDERACAO);
		q.setParameter("tpCTC", TipoEtapa.HOMOLOGACAO_CTC);
		q.setParameter("subtpRecon", SubtipoEtapa.RECONSIDERACAO);
		
		if (whereRelacionamento)
			q.setParameter("rel", relacionamento);
		
		if (considerarClientelaValida){
			q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
			q.setParameter("ativo", Boolean.TRUE);
		}
		
		if (homologacaoCTCOuListagemHomologacaoCTC)
			q.setParameter("relator", Boolean.TRUE);
		
		if(tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER)
			q.setParameter("tpRecon", TipoEtapa.HOMOLOGACAO_RECONSIDERACAO);
			
		Object result = q.getResultList().get(0); 
		
		return parseInteger(result);
	}
	
	/**
	 * Responsável por recuperar as fichas de avaliação de reconsideração
	 * 
	 * @param numero
	 * @param ano
	 * @param nomePrograma
	 * @param modalidade
	 * @param periodo
	 * @param etapa
	 * @param tipoAvaliacao
	 * @param relacionamento
	 * @param ies
	 * @param area
	 * @param situacaoFicha
	 * @param situacaoProp
	 * @param considerarClientelaValida
	 * @param habilitarRelator - Novo parametro para considerar o indicador de relator somente para consultores relatores.
	 * @return
	 * @throws DAOException
	 */
	public List<AbstractFichaAvaliacao> findFichasAvaliacaoReconsideracaoMinterDinterGeral(Long numero, Integer ano, String nomePrograma, Long modalidade, 
			Long periodo, Long etapa, Long tipoAvaliacao, Long relacionamento,List<Long> ies, List<Long> area, List<Long> situacaoFicha, 
			List<Long> situacaoProp, boolean considerarClientelaValida, boolean homologacaoCTCOuListagemHomologacaoCTC,PaginacaoListagem paginacao, boolean estornoHomologacaoCtcMinterDinter,boolean habilitarRelator) throws DAOException{
		
		boolean whereIes = ValidatorUtil.isNotEmpty(ies) ? true : false;
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereModalidade = (modalidade != null && modalidade > 0 ? true : false);
		boolean whereArea = ValidatorUtil.isNotEmpty(area) ? true : false;
		boolean wherePeriodo = (periodo != null && periodo > 0 ? true : false);
		boolean whereEtapa = (etapa != null && etapa > 0 ? true : false);
		boolean whereSituacaoPreenchimento = (ValidatorUtil.isNotEmpty(situacaoFicha) ? true : false);
		boolean whereSituacaoProposta = (ValidatorUtil.isNotEmpty(situacaoProp) ? true : false);
		boolean whereNumProposta = (numero != null && ano != null && numero > 0 && ano > 0);
		boolean whereRelacionamento = (relacionamento != null && relacionamento > 0 ? true : false);
		
		String projecao = "";
		String sql = "";

		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS) {
			projecao = "	SELECT DISTINCT " +
					"				proposta.ID_PROP_PROGRAMA, " +
					"				proposta.NR_SOLICITACAO, " +
					"				proposta.AN_SOLICITACAO, " +
					"				ies.id_instituicao_ensino, " +
					"				ies.sg_instituicao_ensino, " +
					"				pessoaIes.nm_pessoa, " +
					"				programa.id_programa, " +
					"				programa.nm_programa, " +
					"				proposta.nm_programa AS nmProposta, " +
					"				modalidade.ID_PROGRAMA_MODALIDADE, " +
					"				modalidade.NM_PROGRAMA_MODALIDADE, " +
					"				area.ID_AREA_AVALIACAO," +
					"				area.nm_area_avaliacao, " +
					"				sitProposta.ID_PROP_SITUACAO, " +
					"				tpSitProposta.id_prop_tp_situacao, " +
					"				tpSitProposta.NM_PROP_TP_SITUACAO, " +
					"				fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA, " +
					" 				ficha.id_ficha_avaliacao, " +
					"				fichaArea.ID_FICHA_AREA_AVALIACAO, " +
					"				sitFichaArea.id_sit_ficha_area_avaliacao, " +
					"				sitFichaArea.tp_sit_ficha_area_avaliacao, " +
					"				recons.ID_RECONSIDERACAO, " +
					"				preench.id_ficha_avaliacao_preenchida, " +
					"				sitFichaPreenc.id_situacao_ficha_preenchida, " +
					"				sitFichaPreenc.id_relacionamento," +
					"				tpSitFichaPreenc.id_tp_situacao_ficha_preenchid, " +
					"				tpSitFichaPreenc.ds_tp_situacao_ficha_preenchid ";
			
			sql = BaseQuery.from + BaseQuery.joinAPCN;
			
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS) {
			projecao = " SELECT DISTINCT ficha.id_ficha_avaliacao, " +
					" ficha.NM_FICHA_AVALIACAO, " +
					" programa.ID_PROGRAMA, " +
					" programa.NM_PROGRAMA, " +
					" programa.CD_PROGRAMA_PPG, " +
					" ies.id_instituicao_ensino, " +
					" ies.sg_instituicao_ensino, " +
					" pessoaIes.nm_pessoa, " +
					" areaC.ID_AREA_CONHECIMENTO, " +
					" areaC.NM_AREA_CONHECIMENTO, " +
					" area.id_area_avaliacao, " +
					" area.nm_area_avaliacao, " +
					" modalidade.ID_PROGRAMA_MODALIDADE, " +
					" modalidade.NM_PROGRAMA_MODALIDADE, " +
					" avaliacaoPrograma.ID_AVALIACAO_PROGRAMA, " +
					" situacaoAvaliacaoPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA, " +
					" tpSituacaoAvaliacaoPrograma.ID_TP_SITUACAO_AVAL_PROG, " +
					" tpSituacaoAvaliacaoPrograma.DS_TP_SITUACAO_AVAL_PROG, " +
					" sitFichaArea.id_sit_ficha_area_avaliacao, " +
					" sitFichaArea.tp_sit_ficha_area_avaliacao, " +
					" fichaAvaliacaoPrograma.id_ficha_avaliacao_preenchida, " +
					" sitFichaPreenc.id_situacao_ficha_preenchida, " +
					" tpSitFichaPreenc.id_tp_situacao_ficha_preenchid, " +
					" tpSitFichaPreenc.ds_tp_situacao_ficha_preenchid, " +
					" sitFichaPreenc.id_relacionamento, " +
					" fichaAvaliacaoPrograma.ID_FICHA_AVALIACAO_PROGRAMA," +
					" recons.ID_RECONSIDERACAO ";
			
			sql = BaseQuery.from + BaseQuery.joinAvaliacaoPrograma;
			
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER) {
			projecao = "	SELECT DISTINCT proposta.id_proposta_minter_dinter, " +
					"					   proposta.nr_prop_minter_dinter, " +
					"					   proposta.an_prop_minter_dinter, " +
					"					   tpMD.ID_TIPO_MINTER_DINTER, " +
					"					   tpMD.DS_TIPO_MINTER_DINTER, " +
					"					   tpMD.SG_TIPO_MINTER_DINTER, " +
					"					   ies.id_instituicao_ensino, " +
					"					   ies.sg_instituicao_ensino, " +
					"					   pessoaIes.nm_pessoa, " +
					"					   iesR.id_instituicao_ensino AS idIesR, " +
					"					   iesR.sg_instituicao_ensino AS sgIesR, " +
					"					   pessoaIesR.nm_pessoa AS nmIesR, " +
					"					   programa.id_programa, " +
					"					   programa.nm_programa, " +
					"					   modalidade.ID_PROGRAMA_MODALIDADE, " +
					"					   modalidade.NM_PROGRAMA_MODALIDADE, " +
					"					   area.ID_AREA_AVALIACAO," +
					"					   area.nm_area_avaliacao, " +
					"					   sitProposta.ID_SITUACAO_PROP_MINTER_DINTER, " +
					"					   tpSitProposta.id_prop_tp_situacao, " +
					"					   tpSitProposta.NM_PROP_TP_SITUACAO, " +
					"					   fichaProposta.id_ficha_aval_minter_dinter, " +
					"					   ficha.id_ficha_avaliacao, " +
					"					   fichaArea.ID_FICHA_AREA_AVALIACAO, " +
					"					   sitFichaArea.id_sit_ficha_area_avaliacao, " +
					"					   sitFichaArea.tp_sit_ficha_area_avaliacao, " +
					"					   recons.ID_RECONSIDERACAO, " +
					"					   preench.id_ficha_avaliacao_preenchida, " +
					"					   sitFichaPreenc.id_situacao_ficha_preenchida, " +
					"					   sitFichaPreenc.id_relacionamento, " +
					"					   tpSitFichaPreenc.id_tp_situacao_ficha_preenchid, " +
					"					   tpSitFichaPreenc.ds_tp_situacao_ficha_preenchid "; 
			sql = BaseQuery.from + BaseQuery.joinMinterDinter;
			
		} else
			throw new DAOException("Não é possível realizar a consulta sem um tipo de avaliação válido.");
		
		sql += " WHERE ficha.IN_ATIVO = :fichaAtiva " +
					 " AND sitFichaArea.TP_SIT_FICHA_AREA_AVALIACAO = :chancelada " +
					 " AND ( " +
					 "	etapa.ID_TP_ETAPA = :tpRecon " +
					 "	OR ( " +
					 "		etapa.ID_TP_ETAPA = :tpCTC " +
					 "		AND etapa.ID_SUBTP_ETAPA = :subtpRecon " +
					 "	) " +
					 " ) " +
					 " AND periodo.ID_TP_AVALIACAO = :tipoAval ";
		
		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS) {
			if (whereNumProposta)
				sql += " AND proposta.nr_solicitacao = :numeroProposta AND proposta.an_solicitacao = :anoProposta ";
			
			if (wherePrograma) {
				sql += " AND ( " + 
									SQLUtil.gerarLikeSemAcentos("proposta.nm_programa", "'%' || :nomePrograma || '%'") + 
									" OR " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + 
							 " ) ";
			}
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS) {
			if(wherePrograma){
				sql += " AND ( " + 
									SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + 
									" OR " + SQLUtil.gerarLikeSemAcentos("programa.cd_programa_ppg", "'%' || :nomePrograma || '%'") + 
							 " ) ";
			}
		} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER) {
			if (whereNumProposta){
				sql += " AND proposta.nr_prop_minter_dinter = :numeroProposta " +
							 " AND proposta.an_prop_minter_dinter = :anoProposta ";
			}
			if(wherePrograma)
				sql += " AND " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + " ";
		}
		
		if (whereArea)
			sql += " AND " + SQLUtil.gerarStringIn("area.ID_AREA_AVALIACAO", area);
		
		if (whereIes)
			sql += " AND " + SQLUtil.gerarStringIn("ies.ID_INSTITUICAO_ENSINO", ies);
		
		if (whereSituacaoProposta){
			if(tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS){
				sql += " AND " + SQLUtil.gerarStringIn("tpSituacaoAvaliacaoPrograma.ID_TP_SITUACAO_AVAL_PROG", situacaoProp);
			}else{
				sql += " AND " + SQLUtil.gerarStringIn("tpSitProposta.id_prop_tp_situacao", situacaoProp);
			}
		}
		
		if (whereSituacaoPreenchimento)
			sql += " AND " + SQLUtil.gerarStringIn("tpSitFichaPreenc.id_tp_situacao_ficha_preenchid", situacaoFicha);
		
		if(wherePeriodo)
			sql += " AND periodo.ID_PERIODO_AVALIACAO = :idPeriodo ";
		
		if (whereEtapa)
			sql += " AND etapa.ID_ETAPA_AVALIACAO = :etapa ";
		
		if (whereRelacionamento){
			if (homologacaoCTCOuListagemHomologacaoCTC && habilitarRelator)
				sql += " AND EXISTS (SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO relContexto " +
						"			 WHERE relContexto.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
						"				AND relContexto.ID_RELACIONAMENTO = :rel"+
						"				AND relContexto.IN_RELATOR_CTC = :relator) ";
			else
				sql += " AND EXISTS (SELECT 1 FROM PPG_AVALIACAO.CONTEXTO_RELACIONAMENTO relContexto " +
						"			 WHERE relContexto.ID_CONTEXTO_AVALIACAO = clientela.ID_CONTEXTO_AVALIACAO " +
						"				AND relContexto.ID_RELACIONAMENTO = :rel) ";
		}
		
		if (whereModalidade)
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		
		if (considerarClientelaValida && !estornoHomologacaoCtcMinterDinter) {
			sql += " AND ( " +
					 	 "	clientela.dh_inicio_contexto <= :hoje " +
					 	 "	AND clientela.dh_fim_contexto >= :hoje " +
					 	 " ) " +
					 	 " AND entAval.IN_ATIVO = :ativo ";
		}
		
		if (considerarClientelaValida && estornoHomologacaoCtcMinterDinter) {
			sql += " AND ( " +
					 	 "	clientela.dh_inicio_contexto <= :hoje " +
					 	 "	AND clientela.dh_fim_contexto >= :hoje " +
					 	 " ) ";
		}
		
		Query q = getEntityManager().createNativeQuery(projecao + sql);
		
		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS || tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS)
			q.setParameter("principal", Boolean.TRUE);
		
		q.setParameter("fichaAtiva", Boolean.TRUE);
		q.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
		q.setParameter("tipoAval", tipoAvaliacao);
		q.setParameter("tpRecon", TipoEtapa.RECONSIDERACAO);
		q.setParameter("tpCTC", TipoEtapa.HOMOLOGACAO_CTC);
		q.setParameter("subtpRecon", SubtipoEtapa.RECONSIDERACAO);
		
		if (wherePeriodo)
			q.setParameter("idPeriodo", periodo);
		
		if (whereEtapa)
			q.setParameter("etapa", etapa);
		
		if (whereRelacionamento)
			q.setParameter("rel", relacionamento);
		
		if(whereModalidade)
			q.setParameter("idModalidade", modalidade);
		
		if (whereNumProposta) {
			q.setParameter("numeroProposta", numero);
			q.setParameter("anoProposta", ano);
		}
		
		if (wherePrograma)
			q.setParameter("nomePrograma", nomePrograma);
		
		if (considerarClientelaValida && !estornoHomologacaoCtcMinterDinter){
			q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
			q.setParameter("ativo", Boolean.TRUE);
		}
		
		if(considerarClientelaValida && estornoHomologacaoCtcMinterDinter)
			q.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
		
		if (homologacaoCTCOuListagemHomologacaoCTC && habilitarRelator)
			q.setParameter("relator", Boolean.TRUE);
		
		if(tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER && (homologacaoCTCOuListagemHomologacaoCTC || estornoHomologacaoCtcMinterDinter))
			q.setParameter("tpRecon", TipoEtapa.HOMOLOGACAO_RECONSIDERACAO);
			
		if (paginacao != null && tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS) {
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT fichaAvaliacaoPrograma.ID_FICHA_AVALIACAO_PROGRAMA) " + sql);
			
			qCount.setParameter("principal", Boolean.TRUE);
			
			qCount.setParameter("fichaAtiva", Boolean.TRUE);
			qCount.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
			qCount.setParameter("tipoAval", tipoAvaliacao);
			qCount.setParameter("tpRecon", TipoEtapa.RECONSIDERACAO);
			qCount.setParameter("tpCTC", TipoEtapa.HOMOLOGACAO_CTC);
			qCount.setParameter("subtpRecon", SubtipoEtapa.RECONSIDERACAO);
			
			if (wherePeriodo)
				qCount.setParameter("idPeriodo", periodo);

			if (whereEtapa)
				qCount.setParameter("etapa", etapa);
			
			if (whereRelacionamento)
				qCount.setParameter("rel", relacionamento);
			
			if (whereModalidade)
				qCount.setParameter("idModalidade", modalidade);
			
			if (whereNumProposta) {
				qCount.setParameter("numeroProposta", numero);
				qCount.setParameter("anoProposta", ano);
			}
			
			if (wherePrograma)
				qCount.setParameter("nomePrograma", nomePrograma);
			
			if (considerarClientelaValida){
				qCount.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
				qCount.setParameter("ativo", Boolean.TRUE);
			}
			
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		} else if (paginacao != null && tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER) {
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT proposta.id_proposta_minter_dinter) " + sql);
			
			qCount.setParameter("fichaAtiva", Boolean.TRUE);
			qCount.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
			qCount.setParameter("tipoAval", tipoAvaliacao);
			
			if(homologacaoCTCOuListagemHomologacaoCTC || estornoHomologacaoCtcMinterDinter)
				qCount.setParameter("tpRecon", TipoEtapa.HOMOLOGACAO_RECONSIDERACAO);
			else 
				qCount.setParameter("tpRecon", TipoEtapa.RECONSIDERACAO);
			
			qCount.setParameter("tpCTC", TipoEtapa.HOMOLOGACAO_CTC);
			qCount.setParameter("subtpRecon", SubtipoEtapa.RECONSIDERACAO);
			
			if (wherePeriodo)
				qCount.setParameter("idPeriodo", periodo);

			if (whereEtapa)
				qCount.setParameter("etapa", etapa);
			
			if (whereRelacionamento)
				qCount.setParameter("rel", relacionamento);
			
			if (whereModalidade)
				qCount.setParameter("idModalidade", modalidade);
			
			if (whereNumProposta) {
				qCount.setParameter("numeroProposta", numero);
				qCount.setParameter("anoProposta", ano);
			}
			
			if (wherePrograma)
				qCount.setParameter("nomePrograma", nomePrograma);
			
			if (considerarClientelaValida && !estornoHomologacaoCtcMinterDinter) {
				qCount.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
				qCount.setParameter("ativo", Boolean.TRUE);
			}
			
			if(considerarClientelaValida && estornoHomologacaoCtcMinterDinter)
				qCount.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
			
			if (homologacaoCTCOuListagemHomologacaoCTC && habilitarRelator)
				qCount.setParameter("relator", Boolean.TRUE);
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		} else if (paginacao != null && tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS) {
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA) " + sql);
			qCount.setParameter("principal", Boolean.TRUE);
			
			qCount.setParameter("fichaAtiva", Boolean.TRUE);
			qCount.setParameter("chancelada", TipoSituacaoFicha.CHANCELADA_PESOS);
			qCount.setParameter("tipoAval", tipoAvaliacao);
			qCount.setParameter("tpCTC", TipoEtapa.HOMOLOGACAO_CTC);
			qCount.setParameter("subtpRecon", SubtipoEtapa.RECONSIDERACAO);
			
			if(tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS && homologacaoCTCOuListagemHomologacaoCTC)
				qCount.setParameter("tpRecon", TipoEtapa.HOMOLOGACAO_RECONSIDERACAO);
			else 
				qCount.setParameter("tpRecon", TipoEtapa.RECONSIDERACAO);
			if (wherePeriodo)
				qCount.setParameter("idPeriodo", periodo);
			if (whereEtapa)
				qCount.setParameter("etapa", etapa);
			
			if (whereRelacionamento)
				qCount.setParameter("rel", relacionamento);
			
			if (whereModalidade)
				qCount.setParameter("idModalidade", modalidade);
			
			if (whereNumProposta) {
				qCount.setParameter("numeroProposta", numero);
				qCount.setParameter("anoProposta", ano);
			}
			
			if (wherePrograma)
				qCount.setParameter("nomePrograma", nomePrograma);
			
			if (considerarClientelaValida){
				qCount.setParameter("hoje", new Date(), TemporalType.TIMESTAMP);
				qCount.setParameter("ativo", Boolean.TRUE);
			}
			
			if (homologacaoCTCOuListagemHomologacaoCTC && habilitarRelator)
				qCount.setParameter("relator", Boolean.TRUE);
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}		
		
		List<AbstractFichaAvaliacao> listaFichas = new ArrayList<AbstractFichaAvaliacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for (Object[] obj : result) {
			
			AbstractFichaAvaliacao ficha = montarFicha(obj, tipoAvaliacao).getFirst();
			
			if (ValidatorUtil.isNotEmpty(ficha) && !listaFichas.contains(ficha)){
				listaFichas.add(ficha);
			}
		}
		
		return listaFichas;
	}

}