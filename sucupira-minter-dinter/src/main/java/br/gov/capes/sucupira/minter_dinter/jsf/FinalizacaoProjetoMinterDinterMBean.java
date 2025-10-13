package br.gov.capes.sucupira.minter_dinter.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaSituacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.negocio.CalendarioProjetoMinterDinterHelper;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;

/**
 * MBean responsável pelas informações gerais do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@ConversationScoped
public class FinalizacaoProjetoMinterDinterMBean extends AbstractCadastroProjetoMinterDinterMBean<PropostaMinterDinter> {

	private final static String FORM = "/gestao_minter_dinter/cadastro/formFinalizacaoMinterDinter";
	
	private final static String FORM_PUBLICO = "/public/minter_dinter/formFinalizacaoMinterDinter";
	
	private final static String COMPROVANTE = "/gestao_minter_dinter/cadastro/comprovanteFinalizacao";
	
	private final static String COMPROVANTE_PUBLICO = "/public/minter_dinter/comprovanteFinalizacao";

	/** Indica as pendências da proposta */
	private List<PendenciaProjetoMinterDinter> pendencias;
	
	/** Responsavel pelas verificações de vigencia de calendário para projetos minter/dinter*/
	@Inject
	private CalendarioProjetoMinterDinterHelper calendarioHelper;
	
	@EJB
	private ProcessadorPropostaMinterDinter processador;
	
	@Override
	public String getTitulo() {
		return "Finalização";
	}
	
	@Override
	public String iniciar() throws ArqException, ConfiguracaoAmbienteException {
		obj = projetoMBean.getObj();
		validate();
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}

	@Override
	public ListaMensagens validate() throws ArqException, ConfiguracaoAmbienteException {
		pendencias = new ArrayList<PendenciaProjetoMinterDinter>();
		for(AbaMinterDinter aba : projetoMBean.getAbas()){
			if(!(aba.getMbean() instanceof FinalizacaoProjetoMinterDinterMBean)){
				PendenciaProjetoMinterDinter pendencia = new PendenciaProjetoMinterDinter(aba);
				pendencia.addPendencias(aba.getMbean().validate());
				pendencias.add(pendencia);
			}
		}
		
		return null;
	}
	
	public String enviar() throws ArqException, ConfiguracaoAmbienteException{
		
		if (projetoMBean.isUsuarioPublico() && getUsuarioLogado() != null){
			addMensagemErro("Um usuário está no momento logado no sistema. Por favor, faça o logout para continuar.");
			return null;
		}
		
		validate();
		
		String msg = "Não é possível acessar a solicitação, pois o prazo de envio para o projeto minter/dinter foi encerrado.";
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if (!isProjetoEmDiligenciaTecnica() && !projetoMBean.getObj().getSituacao().getTipo().isEmDiligenciaDocumental() 
				&& !projetoMBean.getObj().getSituacao().getTipo().isDiligenciaDocumentalRetornada())
			erros = calendarioHelper.validaPeriodoCalendarioSubmissaoProjeto(projetoMBean.getObj(), msg);
		else {
			if (isProjetoEmDiligenciaTecnica() && !processador.isPermiteResponderDiligencia(projetoMBean.getObj())){
				addMensagemErro("O prazo para resposta da diligência técnica solicitado a seu projeto foi expirado. " +
						"A plataforma automaticamente encaminhará seu caso para análise da CAPES.");
				return null;
			} else if(isProjetoEmDiligenciaDocumental() && !processador.isPermiteResponderDiligencia(projetoMBean.getObj())) {
				addMensagemErro("O prazo para resposta da diligência documental solicitado a seu projeto foi expirado. " +
						"A plataforma automaticamente encaminhará seu caso para análise da CAPES.");
				return null;
			}
		}
		
		if(erros != null && !erros.isEmpty()){
			addMensagemErro(erros);
			return null;
		}
		
		if(isExistePendencias()){
			addMensagemErro("Não é possível enviar o projeto pois existem pendências a serem resolvidas.");
			return null;
		}
		
		PropostaSituacaoMinterDinter sit = getDao(PropostaSituacaoMinterDinterDao.class).findSituacaoAtualProjetoMinterDinter(projetoMBean.getObj().getId());
		if(sit.getTipo().isEnviada()){
			addMensagemErro("Não é possível enviar um projeto com a situação de ENVIADA.");
			return null;
		}
		
		projetoMBean.getObj().getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(projetoMBean.getObj().getPrograma().getId(), projetoMBean.getObj().getIesPromotora().getId()));
		
		 if(isProjetoEmDiligenciaDocumental()) {
			if(isModuloCoordenadorPrograma()) {
				processador.atualizarSituacao(projetoMBean.getObj(), TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_ENVIADA_PRO_REITORIA);
			}else {
				processador.atualizarSituacao(projetoMBean.getObj(), TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_HOMOLOGADA_PRO_REITORIA);
			}
			addMensagemInformacao("Diligência respondida com sucesso.");
		} if(isModuloProReitor() && !isProjetoEmDiligenciaDocumental()) {
			processador.atualizarSituacao(projetoMBean.getObj(), TipoSituacaoProjeto.HOMOLOGADA_PRO_REITOR, TipoSituacaoProjeto.HOMOLOGADA_PRO_REITOR_DESC);
			addMensagemInformacao("O Projeto Minter/Dinter foi enviado com sucesso.");
		} else if ((!isProjetoEmDiligenciaDocumental())
					&& getUsuarioLogado() != null && (isModuloCoordenadorPrograma() 
						|| (projetoMBean.getObj().getPrograma().getId() == getUsuarioLogado().getCoordenador().getPrograma().getId() 
							&& projetoMBean.getObj().getSituacao().getTipo().getId() == TipoSituacaoProjeto.PENDENTE_COORDENADOR_PROGRAMA))){
			
			processador.atualizarSituacao(projetoMBean.getObj(), TipoSituacaoProjeto.ENVIADA, TipoSituacaoProjeto.ENVIADA_DESC);
			addMensagemInformacao("O Projeto Minter/Dinter foi enviado com sucesso para análise da Pró-Reitoria.");
		} else if (!isProjetoEmDiligenciaDocumental()) {
			processador.atualizarSituacao(projetoMBean.getObj(), TipoSituacaoProjeto.PENDENTE_COORDENADOR_PROGRAMA, TipoSituacaoProjeto.PENDENTE_COORDENADOR_PROGRAMA_DESC);
			addMensagemInformacao("O Projeto Minter/Dinter foi enviado com sucesso para análise do Coordenador do Programa Promotor.");
		}
		
		finalizarConversacao();
		
		if (getUsuarioLogado() != null)
			return redirect(COMPROVANTE);
		else
			return redirect(COMPROVANTE_PUBLICO);
		
	}

	@Override
	public String cadastrar() throws ArqException {
		// TODO Auto-generated method stub
		return null;
	}
	
	/**
	 * Verifica se existe alguma pendência para o projeto
	 * 
	 * @return
	 * @throws ArqException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public boolean isExistePendencias() throws ConfiguracaoAmbienteException, ArqException{
		if (ValidatorUtil.isEmpty(pendencias))
			validate();
		for(PendenciaProjetoMinterDinter p : pendencias)
			if(p.isExistePendencia())
				return true;
		return false;
	}

	public boolean isProjetoEmDiligenciaTecnica(){
		return projetoMBean.getObj().getSituacao().getTipo().isEmDiligenciaTecnica() || projetoMBean.getObj().getSituacaoAnterior().getTipo().isEmDiligenciaTecnica();
	}
	
	public boolean isProjetoEmDiligenciaDocumental(){
		return projetoMBean.getObj().getSituacao().getTipo().isEmDiligenciaDocumental() 
				|| projetoMBean.getObj().getSituacao().getTipo().isDiligenciaDocumentalEnviadaProReitoria()
				|| projetoMBean.getObj().getSituacao().getTipo().isDiligenciaDocumentalHomologadaProReitoria()
				|| projetoMBean.getObj().getSituacao().getTipo().isDiligenciaDocumentalRetornada();
	}
	
	public List<PendenciaProjetoMinterDinter> getPendencias() {
		return pendencias;
	}

	public void setPendencias(List<PendenciaProjetoMinterDinter> pendencias) {
		this.pendencias = pendencias;
	}
	
	
	
}
