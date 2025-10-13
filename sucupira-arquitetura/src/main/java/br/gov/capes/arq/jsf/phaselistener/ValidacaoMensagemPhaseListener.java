package br.gov.capes.arq.jsf.phaselistener;

import java.util.ArrayList;
import java.util.Iterator;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.event.PhaseEvent;
import javax.faces.event.PhaseId;
import javax.faces.event.PhaseListener;

import br.gov.capes.arq.mensagem.MensagensArquitetura;

/**
 * PhaseListener utilizado para gerar as mensagens enviadas pelo JSF de maneira amigável
 * 
 * @author Mário Melo
 *
 */
public class ValidacaoMensagemPhaseListener implements PhaseListener{

	@Override
	public void beforePhase(PhaseEvent event) {
		FacesContext context = event.getFacesContext();
		
		Iterator<String> ui = context.getClientIdsWithMessages();
		
		ArrayList<String> components = new ArrayList<String>();

		while(ui.hasNext()){
			String id = ui.next();
			if(id != null && !components.contains(id) ){
				for(FacesMessage fm: context.getMessageList(id)){
					UIComponent c = context.getViewRoot().findComponent(id);
					
					if(c != null){
						String title = (String) c.getAttributes().get("title");
						
						boolean isDate = (fm.getDetail().toLowerCase().contains("data") 
											|| fm.getDetail().toLowerCase().contains("date"));
						
						if(title != null && !title.isEmpty() && isDate)
							fm.setSummary(String.format(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, title));
					}
					
				}
				components.add(id);
			}
				
		}
	}
	
	@Override
	public void afterPhase(PhaseEvent event) {
	}
	
	@Override
	// execute the logic before rendering the view
	public PhaseId getPhaseId() {
		return PhaseId.RENDER_RESPONSE;
	}

}
