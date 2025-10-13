package br.gov.capes.arq.util;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.Enumeration;

/**
 * Classe com métodos utilitários para acesso a informações
 * de rede
 * 
 * @author Mário Melo
 * 
 */
public class AmbienteUtil {

	
	/**
	 * Retorna o endereço MAC da primeira placa de rede
	 * da máquina onde o método for executado
	 * 
	 * @return
	 */
	public static String getLocalMacAddress() {
		try {
			return getMacAddress(InetAddress.getLocalHost());
		} catch (UnknownHostException e) {
			return null;
		}
	}
	
	/**
	 * Retorna o endereço MAC da placa de rede com endereço passado como
	 * parâmetro
	 * 
	 * @param address
	 * @return
	 */
	public static String getMacAddress(InetAddress address) {
		
		try {
			String ip = address.getHostAddress();
			String loopBack = ip.substring(0, 3);
			if (loopBack.equals("127")) {
				ip = getFirstIP();
			}
			
			InetAddress localHost = InetAddress.getByName(ip);
			NetworkInterface netInter = NetworkInterface.getByInetAddress(localHost);
			byte[] macAddressBytes = netInter.getHardwareAddress();
	
			String macAddress = String.format("%1$02x-%2$02x-%3$02x-%4$02x-%5$02x-%6$02x", 
					macAddressBytes[0], macAddressBytes[1], macAddressBytes[2],
					macAddressBytes[3], macAddressBytes[4], macAddressBytes[5])
					.toUpperCase();
	
			return macAddress;
		} catch(SocketException e) {
			return null;
		} catch (UnknownHostException e) {
			return null;
		}
	}

	/**
	 * Retorna o primeiro IP da máquina onde o método for executado
	 * 
	 * @return
	 */
	private static String getFirstIP() {
		Enumeration<NetworkInterface> ifaces = null;

		try {
			ifaces = NetworkInterface.getNetworkInterfaces();
		} catch (java.net.SocketException e) {
		}

		if (ifaces != null) {
			for ( ; ifaces.hasMoreElements(); ) {
				Enumeration<InetAddress> addrs = ifaces.nextElement().getInetAddresses();
				for (; addrs.hasMoreElements();) {
					InetAddress addr = addrs.nextElement();
					if (!addr.isLoopbackAddress() && !(addr instanceof java.net.Inet6Address))
						return addr.getHostName();
				}
	
			}
		}
		
		return "127.0.0.1";
	}

	/**
	 * Retorna o nome da máquina em que o método é executado
	 *
	 * @return
	 */
	public static String getLocalName() {
		try {
			return InetAddress.getLocalHost().getHostName();
		} catch (UnknownHostException e) {
			return null;
		}
	}

	/**
	 * Retorna o endereço da máquina onde o método foi executado
	 *
	 * @return
	 */
	public static String getLocalAddress() {
		try {
			return InetAddress.getLocalHost().getHostAddress();
		} catch (UnknownHostException e) {
			return null;
		}
	}
	
	/**
	 * Retorna a instância atual do JBoss em que o sistema está rodando
	 * 
	 * @return
	 */
	public static String getNodeName() {
		return System.getProperty("jboss.node.name");
	}
	
	/**
	 * Retorna a instância atual do JBoss em que o sistema está rodando
	 * 
	 * @return
	 */
	public static String getBalancerName() {
		return System.getProperty("capes.balanceador");
	}
	
	/**
	 * Retorna a instância atual do JBoss em que o sistema está rodando
	 * 
	 * @return
	 */
	public static String getIPBind() {
		return System.getProperty("jboss.bind.address.management");
	}
	
	/**
	 * Retorna a instância atual do JBoss em que o sistema está rodando
	 * 
	 * @return
	 */
	public static String getAmbiente() {
		return System.getProperty("capes.ambiente");
	}
}
