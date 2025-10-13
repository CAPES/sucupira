package br.gov.capes.sucupira.apcn.service;

import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import javax.ws.rs.client.Entity;
import javax.ws.rs.core.Response;

import org.jboss.resteasy.client.jaxrs.ResteasyClient;
import org.jboss.resteasy.client.jaxrs.ResteasyClientBuilder;
import org.jboss.resteasy.client.jaxrs.ResteasyWebTarget;

import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.sucupira.pcn.dto.MensagemGeappDTO;

@RequestScoped
@Named
public class GeappMensageiroService {
	
	private final static String URL_POST_MENSAGEM = ParametroHelper.getInstance().getParametro(ParametrosGerais.ENDERECO_GEAPP_SERVICO) + "mensagem";
	
	public boolean enviarMensagem(MensagemGeappDTO dto){
		
		setarValoresApcn(dto);
		
		ResteasyClient client = new ResteasyClientBuilder().build();
		ResteasyWebTarget target = client.target(URL_POST_MENSAGEM);
		
		Response response = target.request().post(Entity.entity(dto, "application/json"));
		
		return response.getStatus() == 200;
	}
	
	private void setarValoresApcn(MensagemGeappDTO dto) {
		
		dto.setNmOnesignalAppId(ParametroHelper.getInstance().getParametro(ParametrosGerais.TOKEN_ONESIGNAL_APP_ID));
		dto.setNmOnesignalRestApiKey(ParametroHelper.getInstance().getParametro(ParametrosGerais.TOKEN_ONESIGNAL_REST_API_KEY));
		dto.setNmAppBundle(ParametroHelper.getInstance().getParametro(ParametrosGerais.NM_APP_APCN));
		dto.setNrCpf(ParametroHelper.getInstance().getParametro(ParametrosGerais.CPF_ACESSO_APP_APCN));
		dto.setStMural(1);
		dto.setStNotificar(1);
		dto.setIdMobileApp(Integer.valueOf(ParametroHelper.getInstance().getParametro(ParametrosGerais.ID_MOBILE_APP)));
		
	}

}
