package br.gov.capes.arq.seguranca.cliente;

import java.io.Serializable;

import javax.enterprise.context.RequestScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.NegocioException;

/**
 * Entidade que realiza o serviço de autenticação do usuário
 * 
 * @author Mário Melo
 *
 */
@Named
@RequestScoped
public class ServicoAutenticacao implements Serializable {

	private static final long serialVersionUID = 1L;

	private SegurancaService service;

	public ServicoAutenticacao() throws NegocioException {
	}

	public SegurancaService getService() throws NegocioException {
		if (service == null) {
			System.out
					.println("\nServiço criado para ser chamado.\n");
			try {
				service = new SegurancaService();
			} catch (Exception e) {
				e.printStackTrace();
				service = null;

				throw new NegocioException(
						"Erro de comunicação com serviço de autenticação.");
			}
		}

		return service;
	}
}