package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado no estorno da ficha
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorEstorno extends ProcessadorSucupira{

	/** Responsável por realizar as validações de regra de negócio de proposta de programa */
	@Inject
	private ProcessadorPropostaPrograma processadorProposta;
	
	/** Responsável por realizar as validações de regra de negócio de proposta Minter/Dinter */
	@Inject
	private ProcessadorPropostaMinterDinter processadorMinterDinter;
	
	@Inject
	private ProcessadorSituacaoAvaliacaoPrograma processadorPrograma;
	
	/** Responsável por realizar as validações de regra de negócio referente a ficha */
	@Inject
	private ProcessadorPreenchimentoFicha processadorFicha;

	@Inject
	private ProcessadorContextoAvaliacao processadorContexto;
	
	@Inject
	private ProcessadorClientelaMinterDinter processadorClientelaMinterDinter;
	
	@Inject
	private ProcessadorClientelaAvaliacaoPrograma processadorClientelaProgramas;
	
	/**
	 * Estorna a proposta e a ficha de preenchimento
	 * 
	 * @param ficha
	 * @param justificativa
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void estornar(AbstractFichaAvaliacao ficha, String justificativa) throws DAOException, NegocioException {
		
		if (ficha.isAvaliacaoCursosNovos()) {
			PropostaPrograma proposta = getGenericDao().findByPrimaryKey(PropostaPrograma.class, ((FichaAvaliacaoProposta) ficha).getProposta().getId());
			proposta.setIntituicaoEnsino(getDao(PropostaInstituicaoEnsinoDao.class).findPrincipalByProposta(proposta.getId()));
			
			long tpEtapa = 0;
			long tpSituacaoFicha = 0;
			long tpSituacao = 0;
			
			if(proposta.getSituacao().getTipo().isAnalisadaCtc()){
				tpEtapa = TipoEtapa.HOMOLOGACAO_CTC;
				tpSituacao = TipoSituacaoProposta.ANALISE_CTC_ESTORNADA;
				tpSituacaoFicha = TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO;
			} else if (proposta.getSituacao().getTipo().isAnalisadaAreaAvaliacao()){
				tpEtapa = TipoEtapa.AVALIACAO;
				tpSituacao = TipoSituacaoProposta.ANALISE_AREA_ESTORNADA;
				tpSituacaoFicha = TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE;
			} else {
				throw new NegocioException("A proposta não apresenta um situação apropriada para avaliação sofrer estorno.");
			}
	
			proposta.setJustificativa(justificativa);
			processadorProposta.atualizarSituacao(proposta, tpSituacao);
			processadorFicha.atualizarSituacaoPreenchimento(ficha, tpSituacaoFicha);
			processadorContexto.removerPropostaUltimaClientela(proposta, tpEtapa);
		} else if (ficha.isAvaliacaoMinterDinter()) {
			
			PropostaMinterDinter proposta = getGenericDao().findByPrimaryKey(PropostaMinterDinter.class,((FichaAvaliacaoMinterDinter) ficha).getProposta().getId());
			
			long tpEtapa = 0;
			long tpSituacao = 0;
			long tpSituacaoFicha = 0;
			
			if (proposta.getSituacao().getTipo().isAnalisadaAreaAvaliacao()){
				tpEtapa = TipoEtapa.AVALIACAO;
				tpSituacao = TipoSituacaoProjeto.ANALISE_AREA_ESTORNADA;
				tpSituacaoFicha = TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE;
			} else {
				throw new NegocioException("O projeto minter/dinter não apresenta um situação apropriada para avaliação sofrer estorno.");
			}
			
			processadorMinterDinter.atualizarSituacao(proposta, tpSituacao, justificativa);
			processadorFicha.atualizarSituacaoPreenchimento(ficha, tpSituacaoFicha);
			processadorClientelaMinterDinter.removerPropostaUltimaClientela(proposta, tpEtapa);
		} else if (ficha.isAvaliacaoPrograma()) {
			AvaliacaoPrograma avaliacao = getDao(AvaliacaoProgramaDao.class).findById(((FichaAvaliacaoPrograma) ficha).getAvaliacaoPrograma().getId());
			
			long tpEtapa = 0;
			long tpSituacao = 0;
			long tpSituacaoFicha = 0;
			
			if (avaliacao.getSituacao().getTipo().isAnalisadaAreaAvaliacao()){
				tpEtapa = TipoEtapa.AVALIACAO;
				tpSituacao = TipoSituacaoAvaliacaoPrograma.ESTORNADA_AVALIACAO_AREA;
				tpSituacaoFicha = TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE;
			} else if (avaliacao.getSituacao().getTipo().isHomologadoCTC()) {
				tpEtapa = TipoEtapa.HOMOLOGACAO_CTC;
				tpSituacao = TipoSituacaoAvaliacaoPrograma.ESTORNADA_HOMOLOGACAO_CTC;
				tpSituacaoFicha = TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO;
			} else if (avaliacao.getSituacao().getTipo().isAnalisadoPelaAreaReconsideracao()) {
				tpEtapa = TipoEtapa.RECONSIDERACAO;
				tpSituacao = TipoSituacaoAvaliacaoPrograma.ESTORNADA_AVALIACAO_AREA_RECONSIDERACAO;
				tpSituacaoFicha = TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE;
			} else if (avaliacao.getSituacao().getTipo().isHomologadoCTCReconsideracao()) {
				tpEtapa = TipoEtapa.HOMOLOGACAO_CTC;
				tpSituacao = TipoSituacaoAvaliacaoPrograma.ESTORNADA_HOMOLOGACAO_CTC_RECONSIDERACAO;
				tpSituacaoFicha = TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO;
			} else {
				throw new NegocioException("A avaliação do programa não apresenta um situação apropriada para avaliação sofrer estorno.");
			}
			
			processadorPrograma.atualizarSituacao(avaliacao, new TipoSituacaoAvaliacaoPrograma(tpSituacao), justificativa);
			processadorFicha.atualizarSituacaoPreenchimento(ficha, tpSituacaoFicha);
			processadorClientelaProgramas.removerProgramaUltimaClientela(avaliacao.getPrograma(), avaliacao.getPeriodoAvaliacao().getId(), tpEtapa);
		} else {
			throw new NegocioException("Não foi possível identificar o tipo de avaliação da ficha selecionada.");
		}
	}
	
	/**
	 * Estorna a proposta e a ficha de preenchimento
	 * 
	 * @param ficha
	 * @param justificativa
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void estornarReconsideracao(AbstractFichaAvaliacao ficha, String justificativa) throws DAOException, NegocioException {
		
		if (ficha.isAvaliacaoCursosNovos()) {
			PropostaPrograma proposta = getGenericDao().findByPrimaryKey(PropostaPrograma.class, ((FichaAvaliacaoProposta) ficha).getProposta().getId());
			proposta.setIntituicaoEnsino(getDao(PropostaInstituicaoEnsinoDao.class).findPrincipalByProposta(proposta.getId()));
			
			long tpEtapa = 0;
			long tpSituacaoFicha = 0;
			long tpSituacao = 0;
			
			if (proposta.getSituacao().getTipo().isReconsideracaoAnalisadaCTC()){
				tpEtapa = TipoEtapa.HOMOLOGACAO_CTC;
				tpSituacao = TipoSituacaoProposta.ANALISE_RECONSIDERACAO_CTC_ESTORNADA;
				tpSituacaoFicha = TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO;
			}else if (proposta.getSituacao().getTipo().isReconsideracaoAnalisadaArea()) {
				tpEtapa = TipoEtapa.RECONSIDERACAO;
				tpSituacao = TipoSituacaoProposta.ANALISE_RECONSIDERACAO_ESTORNADA;
				tpSituacaoFicha = TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE;
			}else {
				throw new NegocioException("A proposta não apresenta um situação apropriada para reconsideração sofrer estorno.");
			}
				
				
			proposta.setJustificativa(justificativa);
			processadorProposta.atualizarSituacao(proposta, tpSituacao);
			processadorFicha.atualizarSituacaoPreenchimento(ficha, tpSituacaoFicha);
			processadorContexto.removerPropostaUltimaClientela(proposta, tpEtapa);
		} else if (ficha.isAvaliacaoMinterDinter()) {
			
			PropostaMinterDinter proposta = getGenericDao().findByPrimaryKey(PropostaMinterDinter.class,((FichaAvaliacaoMinterDinter) ficha).getProposta().getId());
			
			long tpEtapa = 0;
			long tpSituacao = 0;
			long tpSituacaoFicha = 0;
			
			if (proposta.getSituacao().getTipo().isReconsideracaoAnalisadaArea()) {
				tpEtapa = TipoEtapa.RECONSIDERACAO;
				tpSituacao = TipoSituacaoProjeto.ANALISE_RECONSIDERACAO_ESTORNADA;
				tpSituacaoFicha = TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE;
			} else if(proposta.getSituacao().getTipo().isReconsideracaoAnalisadaCTC()) {
				tpEtapa = TipoEtapa.HOMOLOGACAO_RECONSIDERACAO;
				tpSituacao = TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_AREA;
				tpSituacaoFicha = TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO;
			} else {
				throw new NegocioException("O projeto minter/dinter não apresenta um situação apropriada para reconsideração sofrer estorno.");
			}
			
			processadorMinterDinter.atualizarSituacao(proposta, tpSituacao, justificativa);
			processadorFicha.atualizarSituacaoPreenchimento(ficha, tpSituacaoFicha);
			processadorClientelaMinterDinter.removerPropostaUltimaClientela(proposta, tpEtapa);
		}
	}
	
	public void estornarVarias(List<AbstractFichaAvaliacao> fichas, String justificativa) throws DAOException, NegocioException {
		
		if (fichas.get(0).isAvaliacaoCursosNovos()) {
			
			List<Long> idsPropostas = new ArrayList<>();
			
			Map<PropostaPrograma, Long> mapTpEtapa = new HashMap<PropostaPrograma, Long>();
			Map<PropostaPrograma, Long> mapTpSituacao = new HashMap<PropostaPrograma, Long>();
			Map<AbstractFichaAvaliacao, Long> mapTpSituacaoFicha = new HashMap<AbstractFichaAvaliacao, Long>();
			Map<AbstractFichaAvaliacao, PropostaPrograma> mapFichaEProposta = new HashMap<AbstractFichaAvaliacao, PropostaPrograma>();
			
			for(AbstractFichaAvaliacao f : fichas) {
				idsPropostas.add(((FichaAvaliacaoProposta) f).getProposta().getId());
			}
			
			List<PropostaPrograma> propostas = getDao(PropostaProgramaDao.class).findPropostasByPropostasIds(idsPropostas);
			
			for(AbstractFichaAvaliacao f : fichas) {
				for(PropostaPrograma p : propostas) {
					if( ((FichaAvaliacaoProposta) f).getProposta().getId() == p.getId())
						mapFichaEProposta.put(f, p);
				}
			}
			
			for(AbstractFichaAvaliacao ficha : mapFichaEProposta.keySet()) {
				PropostaPrograma proposta = mapFichaEProposta.get(ficha);
				proposta.setIntituicaoEnsino(getDao(PropostaInstituicaoEnsinoDao.class).findPrincipalByProposta(proposta.getId()));
				proposta.setJustificativa(justificativa);
				
				if(proposta.getSituacao().getTipo().isAnalisadaCtc()){
					mapTpEtapa.put(proposta, TipoEtapa.HOMOLOGACAO_CTC);
					mapTpSituacao.put(proposta, TipoSituacaoProposta.ANALISE_CTC_ESTORNADA);
					mapTpSituacaoFicha.put(ficha, TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO);
				} else if (proposta.getSituacao().getTipo().isAnalisadaAreaAvaliacao()){
					mapTpEtapa.put(proposta, TipoEtapa.AVALIACAO);
					mapTpSituacao.put(proposta, TipoSituacaoProposta.ANALISE_AREA_ESTORNADA);
					mapTpSituacaoFicha.put(ficha, TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE);
				} else {
					throw new NegocioException("A proposta não apresenta um situação apropriada para avaliação sofrer estorno.");
				}
		
			}
			
			processadorProposta.atualizarSituacao(mapTpSituacao);
			processadorFicha.atualizarSituacaoPreenchimento(mapTpSituacaoFicha);
			processadorContexto.removerPropostaUltimaClientela(mapTpEtapa);
			
		} else if (fichas.get(0).isAvaliacaoPrograma()) {
			
			List<Long> idsAvaliacoes = new ArrayList<>();
			
			Map<AvaliacaoPrograma, Long> mapTpEtapa = new HashMap<AvaliacaoPrograma, Long>();
			Map<AvaliacaoPrograma, Long> mapTpSituacao = new HashMap<AvaliacaoPrograma, Long>();
			Map<AbstractFichaAvaliacao, Long> mapTpSituacaoFicha = new HashMap<AbstractFichaAvaliacao, Long>();
			Map<AbstractFichaAvaliacao, AvaliacaoPrograma> mapFichaEAvaliacao = new HashMap<AbstractFichaAvaliacao, AvaliacaoPrograma>();
			
			for(AbstractFichaAvaliacao f: fichas)
				idsAvaliacoes.add(((FichaAvaliacaoPrograma) f).getAvaliacaoPrograma().getId());
					
			List<AvaliacaoPrograma> avaliacoes = getDao(AvaliacaoProgramaDao.class).findByIds(idsAvaliacoes);
			
			for(AbstractFichaAvaliacao f: fichas) {
				for(AvaliacaoPrograma a : avaliacoes) {
					if(((FichaAvaliacaoPrograma) f).getAvaliacaoPrograma().getId() == a.getId())
						mapFichaEAvaliacao.put(f, a);
				}
			}
			
			for(AbstractFichaAvaliacao fa : mapFichaEAvaliacao.keySet()) {
				
				AvaliacaoPrograma avaliacao = mapFichaEAvaliacao.get(fa);
				
				if (avaliacao.getSituacao().getTipo().isAnalisadaAreaAvaliacao()){
					mapTpEtapa.put(avaliacao, TipoEtapa.AVALIACAO);
					mapTpSituacao.put(avaliacao, TipoSituacaoAvaliacaoPrograma.ESTORNADA_AVALIACAO_AREA);
					mapTpSituacaoFicha.put(fa, TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE);
				} else if (avaliacao.getSituacao().getTipo().isHomologadoCTC()) {
					mapTpEtapa.put(avaliacao, TipoEtapa.HOMOLOGACAO_CTC);
					mapTpSituacao.put(avaliacao, TipoSituacaoAvaliacaoPrograma.ESTORNADA_HOMOLOGACAO_CTC);
					mapTpSituacaoFicha.put(fa, TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO);
				} else if (avaliacao.getSituacao().getTipo().isAnalisadoPelaAreaReconsideracao()) {
					mapTpEtapa.put(avaliacao, TipoEtapa.RECONSIDERACAO);
					mapTpSituacao.put(avaliacao, TipoSituacaoAvaliacaoPrograma.ESTORNADA_AVALIACAO_AREA_RECONSIDERACAO);
					mapTpSituacaoFicha.put(fa, TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE);
				} else if (avaliacao.getSituacao().getTipo().isHomologadoCTCReconsideracao()) {
					mapTpEtapa.put(avaliacao, TipoEtapa.HOMOLOGACAO_CTC);
					mapTpSituacao.put(avaliacao, TipoSituacaoAvaliacaoPrograma.ESTORNADA_HOMOLOGACAO_CTC_RECONSIDERACAO);
					mapTpSituacaoFicha.put(fa, TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO);
				} else {
					throw new NegocioException("A avaliação do programa não apresenta um situação apropriada para avaliação sofrer estorno.");
				}
			}
			
			processadorPrograma.atualizarSituacao(mapTpSituacao, justificativa);
			processadorFicha.atualizarSituacaoPreenchimento(mapTpSituacaoFicha);
			processadorClientelaProgramas.removerProgramaUltimaClientela(mapTpEtapa);
			
		} else if (fichas.get(0).isAvaliacaoMinterDinter()) {
			
			List<PropostaMinterDinter> propostas = new ArrayList<>();
			Map<AbstractFichaAvaliacao, Long> mapTpSituacaoFicha = new HashMap<AbstractFichaAvaliacao, Long>();
			
			for(AbstractFichaAvaliacao ficha : fichas) {
				propostas.add(((FichaAvaliacaoMinterDinter) ficha).getProposta());
				mapTpSituacaoFicha.put(ficha, TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE);
				
				if(!((FichaAvaliacaoMinterDinter) ficha).getProposta().getSituacao().getTipo().isAnalisadaAreaAvaliacao()) {					
					throw new NegocioException("O projeto minter/dinter não apresenta um situação apropriada para avaliação sofrer estorno.");
				}
			}
			
			processadorMinterDinter.atualizarSituacao(propostas, TipoSituacaoProjeto.ANALISE_AREA_ESTORNADA, justificativa);
			processadorFicha.atualizarSituacaoPreenchimento(mapTpSituacaoFicha);
			processadorClientelaMinterDinter.removerPropostaUltimaClientela(propostas, TipoEtapa.AVALIACAO);
		} else {
			throw new NegocioException("Não foi possível identificar o tipo de avaliação da ficha selecionada.");
		}
	}
}
