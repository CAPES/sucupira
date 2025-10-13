package br.gov.capes.sucupira.pcn.scheduler;

import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.ejb.EJB;
import javax.ejb.Schedule;
import javax.ejb.SessionContext;
import javax.ejb.Singleton;
import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaSituacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaSituacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorScheduler;

/**
 * Scheduler responsável de conter todos os processos de execução periodicos sobre a analise técnica
 * @author Taeko Elias
 *
 */

@Singleton
public class AnaliseTecnicaScheduler extends ProcessadorScheduler {
	
	@Inject
    private BoundSessionContext sessionContext;
	
	@Resource
	private SessionContext session;
	
	@EJB
	private ProcessadorPropostaSituacao processadorProposta;
	
	@EJB
	private ProcessadorPropostaMinterDinter processadorProjeto;
	
	/**
	 * Responsável por verificar periodicamente se existem diligências técnicas que ultrapassaram os prazos máximos de resposta
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	@Schedule(hour = "0", minute = "5", persistent=false)
	public void verificaPrazoResposta() throws NegocioException, DAOException {
		sessionContext.associate(session.getContextData());
		sessionContext.activate();
		try {
			
			if (verificarPermissaoProcessamentoServidor(ParametroHelper.getInstance().getParametro(ParametrosGerais.SERVIDOR_ENVIO_EMAIL_NOTIFICACAO_CURSO))) {
				
				verificarPrazoCursosNovos();
				verificarPrazoMinterDinter();
				verificarPrazoCursosNovosAprovacaoReitor();
			}
		} finally {
			sessionContext.invalidate();
            sessionContext.deactivate();
		}
	}

	private void verificarPrazoMinterDinter()
			throws DAOException, NegocioException {
		
		int diasMaxResposta = ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RESPOSTA_DILIGENCIA_TECNICA_MINTER_DINTER);
		List<PropostaMinterDinter> projetos = getDao(PropostaMinterDinterDao.class).findProjetosDiligenciaTecnicaPrazoExpirado(diasMaxResposta);
		
		if (!projetos.isEmpty()){
			
			Map<PropostaMinterDinter, PropostaSituacaoMinterDinter>  situacoesAtuais = getDao(PropostaSituacaoMinterDinterDao.class)
					.findSituacaoAtualByPropostas(SucupiraUtil.getIdsObjetos(projetos));
			
			for (PropostaMinterDinter p : projetos){
				processadorProjeto.atualizarSituacao(p, TipoSituacaoProposta.PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO, 
						"O prazo máximo para resposta da diligência técnica por parte do solicitante do projeto minter/dinter expirou.",
						situacoesAtuais.get(p).getPessoa());
			}
		}
		
		int diasMaxRespostaDiligenciaDocumental = ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RESPOSTA_DILIGENCIA_DOCUMENTAL_MINTER_DINTER);
		List<PropostaMinterDinter> projetosDiligenciaDocumental = getDao(PropostaMinterDinterDao.class).findProjetosDiligenciaDocumentalPrazoExpirado(diasMaxRespostaDiligenciaDocumental);
		
		if (!projetosDiligenciaDocumental.isEmpty()){
			
			Map<PropostaMinterDinter, PropostaSituacaoMinterDinter>  situacoesAtuais = getDao(PropostaSituacaoMinterDinterDao.class)
					.findSituacaoAtualByPropostas(SucupiraUtil.getIdsObjetos(projetos));
			
			for (PropostaMinterDinter p : projetos){
				processadorProjeto.atualizarSituacao(p, TipoSituacaoProjeto.PRAZO_RESPOSTA_DILIGENCIA_DOCUMENTAL_EXPIRADO, 
						"O prazo máximo para resposta da diligência documental por parte do solicitante do projeto minter/dinter expirou.",
						situacoesAtuais.get(p).getPessoa());
			}
		}
	}

	private void verificarPrazoCursosNovos()
			throws DAOException, NegocioException {
		
		int diasMaxResposta = ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RESPOSTA_DILIGENCIA_TECNICA_APCN);
		List<PropostaPrograma> propostas = getDao(PropostaProgramaDao.class).findPropostaDiligenciaTecnicaPrazoExpirado(diasMaxResposta);
		
		if (!propostas.isEmpty()) {
			
			Map<PropostaPrograma, PropostaSituacao> situacoesAtuais = getDao(PropostaSituacaoDao.class).findSituacaoAtualByPropostas(SucupiraUtil.getIdsObjetos(propostas));
			for (PropostaPrograma p : propostas){
				processadorProposta.salvaAtribuiNovaSituacaoProposta("O prazo máximo para resposta da diligência técnica por parte do solicitante da proposta de curso novo expirou.", 
						new TipoSituacaoProposta(TipoSituacaoProposta.PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO), situacoesAtuais.get(p).getPessoa(), p);
			}
		}
	}
	private void verificarPrazoCursosNovosAprovacaoReitor()
			throws DAOException, NegocioException {
		
		int diasMaxResposta = ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RESPOSTA_DILIGENCIA_TECNICA_APCN);
		List<PropostaPrograma> propostas = getDao(PropostaProgramaDao.class).findPropostaPrazoExpirado(diasMaxResposta);
		
		if (!propostas.isEmpty()) {
			
			Map<PropostaPrograma, PropostaSituacao> situacoesAtuais = getDao(PropostaSituacaoDao.class).findSituacaoAtualByPropostas(SucupiraUtil.getIdsObjetos(propostas));
			for (PropostaPrograma p : propostas){
				processadorProposta.salvaAtribuiNovaSituacaoProposta("O prazo máximo para resposta da diligência técnica por parte da pró-reitoria da proposta de curso novo expirou.", 
						new TipoSituacaoProposta(TipoSituacaoProposta.PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO), situacoesAtuais.get(p).getPessoa(), p);
			}
		}
	}
	
}
