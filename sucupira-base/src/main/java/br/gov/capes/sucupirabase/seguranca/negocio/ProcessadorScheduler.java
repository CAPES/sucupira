package br.gov.capes.sucupirabase.seguranca.negocio;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.Enumeration;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.negocio.ProcessadorCadastro;

public class ProcessadorScheduler extends ProcessadorCadastro {

	/**
	 * Método que verifica se a instância atual de servidores tem permissão para executar os schedulers.
	 * @param listaIp
	 * @return
	 * @throws NegocioException 
	 */
	protected boolean verificarPermissaoProcessamentoServidor(String listaIp) throws NegocioException{
		
		try {
			if(listaIp.contains(InetAddress.getLocalHost().getHostAddress()))  
				return true;
			
			Enumeration<NetworkInterface> n = NetworkInterface.getNetworkInterfaces();
			for (; n.hasMoreElements();)
			{
			    NetworkInterface e = n.nextElement();

			    Enumeration<InetAddress> a = e.getInetAddresses();
			    for (; a.hasMoreElements();)
			    {
			        InetAddress addr = a.nextElement();
			        if(listaIp.contains(addr.getHostAddress())) 
						return true;
			    }
			}
			
			return false;
		} catch (UnknownHostException |SocketException e) {
			throw new NegocioException("Erro ao verificar o host de origem na execução de um scheduler.",e);
		}
	}
	
}
