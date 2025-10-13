package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorAvaliacaoHelper;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.CalendarioPropostaHelper;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;

/**
 * MBean responsável pelas consultas gerais de finalização de proposta
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class FinalizacaoPropostaMBean extends AbstractPropostaMBean{
	
	private final static String FINALIZACAO_PROPOSTA = "/public/proposta/finalizacaoProposta";
	
	private final static String COMPROVANTE = "/public/proposta/comprovanteProposta";
	
	/** Realiza as validações de regra referentes a propostas de programa */
	@EJB
	private ProcessadorPropostaPrograma processador;
	
	@EJB
	private ProcessadorAvaliacaoHelper avaliacaoHelper;
	
	/** Indica as pendências da proposta */
	private List<PendenciaProposta> pendencias;
	
	/**
	 * Construtor padrão
	 */
	public FinalizacaoPropostaMBean(){
		
	}

	@Override
	public String iniciar() throws ArqException{
		validate();
		return redirect(FINALIZACAO_PROPOSTA);
	}
	
	@Override
	public ListaMensagens validate() throws ArqException{
		pendencias = new ArrayList<PendenciaProposta>();
		
		for(Aba aba : propostaMBean.getAbas()){
			if(!(aba.getMbean() instanceof FinalizacaoPropostaMBean)){
				PendenciaProposta pendencia = new PendenciaProposta(aba);
				pendencia.addPendencias(aba.getMbean().validate());
				pendencias.add(pendencia);
			}
		}
		
		return null;
	}
	
	@Override
	public String cadastrar() throws ArqException{
		validate();
		
		if(isExistePendencias())
			return redirect(FINALIZACAO_PROPOSTA);
		
		return redirect(COMPROVANTE);
	}
	
	/**
	 * Responsável por enviar uma proposta de programa
	 * 
	 * @return
	 * @throws ArqException
	 */
	public String enviar() throws ArqException{
		validate();
		
		if(isExistePendencias()){
			addMensagemErro("Não é possível enviar a proposta pois existem pendências a serem resolvidas.");
			return redirect(FINALIZACAO_PROPOSTA);
		}
		
		if(proposta.getSituacao().getTipo().isEnviada()){
			addMensagemErro("Não é possível enviar uma proposta com a situação de ENVIADA.");
			return redirect(FINALIZACAO_PROPOSTA);
		}
		
		String msg = "Não é possível acessar a solicitação, pois o prazo de envio para a " +
				"proposta de cursos novos foi encerrada.";
		
		ListaMensagemNegocio erros = CalendarioPropostaHelper.
				validaPeriodoCalendarioSubmissaoProposta(proposta, msg);
		
		if(erros != null && !erros.isEmpty()){
			addMensagemErro(erros);
			return redirect(FINALIZACAO_PROPOSTA);
		}
		
		proposta.setJustificativa("Envio da Proposta de Programa");
		
		processador.atualizarSituacao(proposta, TipoSituacaoProposta.ENVIADA);
		
		addMensagemInformacao("A proposta de solicitação de novo(s) curso(s) foi enviada com sucesso para análise da Pró-Reitoria.");
		
		finalizarOperacao();
		
		return redirect(COMPROVANTE);
	}
	
	/**
	 * Responsável por enviar uma proposta de programa
	 * 
	 * @return
	 * @throws ArqException
	 */
	public String enviarDiligencia(PropostaPrograma prop) throws ArqException{
		
		if (!avaliacaoHelper.isPermiteResponderDiligenciaTecnica(prop)){
			addMensagemErro("O prazo para resposta da diligência técnica solicitado a sua proposta foi expirado. " +
					"A plataforma automaticamente encaminhará seu caso para análise da CAPES.");
			return null;
		}
		
		proposta = prop;
		
		validate();
		
		if(isExistePendencias())
			for(PendenciaProposta pendencia : pendencias){
				for(String mensagem : pendencia.getMensagens())
					addMensagemErro(mensagem);
				return null;
			}
		
		proposta.setJustificativa("Diligência Técnica Respondida.");
		
		processador.atualizarSituacao(proposta, TipoSituacaoProposta.ENVIADA);
		
		addMensagemInformacao("A proposta de solicitação de novo(s) curso(s) foi enviada com sucesso para análise da Pró-Reitoria.");
		
		finalizarOperacao();
		
		return redirect(COMPROVANTE);
	}
	
	/**
	 * Verifica se existe alguma pendência para a proposta
	 * 
	 * @return
	 */
	public boolean isExistePendencias(){
		for(PendenciaProposta p : pendencias)
			if(p.isExistePendencia())
				return true;
		return false;
	}

	@Override
	public String getTitulo(){
		return "Finalizar Proposta";
	}

	public List<PendenciaProposta> getPendencias() {
		return pendencias;
	}

	public void setPendencias(List<PendenciaProposta> pendencias) {
		this.pendencias = pendencias;
	}

}
