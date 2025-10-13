package br.gov.capes.sucupira.webservice.lattes;

import java.io.Serializable;

import javax.enterprise.context.RequestScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ServiceException;
import br.gov.capes.sucupira.webservice.lattes.curriculo.WSExtracaoCVLattesService;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@RequestScoped
public class ServiceCurriculoLattes implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	private WSCurriculoService service;
	
	private WSExtracaoCVLattesService serviceExtracaoLattes;
	
	public ServiceCurriculoLattes() throws ServiceException {
		
	}
	
	public WSCurriculoService getService() throws ServiceException {
		if(service == null) {
			try {
				service = new WSCurriculoService();
			} catch (Exception e) {
				e.printStackTrace();
				service = null;
				throw new ServiceException("Erro de comunicação com o serviço Lattes.");
			}
		}
		
		return service;
	}
	
	public WSExtracaoCVLattesService getServiceExtracaoLattes() throws ServiceException {
		if(serviceExtracaoLattes == null) {
			try {
				serviceExtracaoLattes = new WSExtracaoCVLattesService();
			} catch (Exception e) {
				e.printStackTrace();
				serviceExtracaoLattes = null;
				throw new ServiceException("Erro de comunicação com o serviço Lattes.");
			}
		}
		
		return serviceExtracaoLattes;
	}
	
}