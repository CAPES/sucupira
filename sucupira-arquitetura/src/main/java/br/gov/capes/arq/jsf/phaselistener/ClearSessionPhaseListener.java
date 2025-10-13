package br.gov.capes.arq.jsf.phaselistener;

import javax.faces.event.PhaseEvent;
import javax.faces.event.PhaseId;
import javax.faces.event.PhaseListener;

/**
 * Utilizado para limpar uma sessão do PhaseListener
 * 
 * @author Mário Melo
 *
 */
public class ClearSessionPhaseListener implements PhaseListener{

	@Override
	public void afterPhase(PhaseEvent event) {
		System.out.println("Entrou");
	}

	@Override
	public void beforePhase(PhaseEvent event) {
		System.out.println("SAIU");
	}

	@Override
	public PhaseId getPhaseId() {
		return PhaseId.INVOKE_APPLICATION;
	}

}
