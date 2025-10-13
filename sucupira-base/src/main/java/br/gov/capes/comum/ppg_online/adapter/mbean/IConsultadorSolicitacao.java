package br.gov.capes.comum.ppg_online.adapter.mbean;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.comum.ppg_online.adapter.dominio.SolicitacaoCoordenadorAdapter;

public interface IConsultadorSolicitacao<T extends SolicitacaoCoordenadorAdapter> {

	/**
	 * Utilizado para entrar na tela de consultas das solciitações do coordenador
	 * Neste método deve ser chamado o MBean de que irá fazer a busca das solicitações do coordenador
	 * 
	 * @return
	 * @throws ArqException
	 */
	public String iniciarConsulta() throws Exception;
	
	/**
	 * Este método será utilizado para setar a solicitação selecionada no MBean
	 * 
	 * @param obra
	 */
	public void setSolicitacaoSelecionada(T solicitacao);
	
	/**
	 * Ação para onde o caso de uso deve redirecionar quando a solicitação for selecionada
	 * 
	 * @return
	 * @throws ArqException
	 */
	public String finalizarConsulta() throws ArqException;
	
	public String visualizacao() throws ArqException;
	
}
