package br.gov.capes.sucupira.avaliacao.jsf;

import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;

/**
 * Controla as consultas referentes as Diligências
 * 
 * @author Taeko Elias
 *
 */
public interface ConsultadorDiligencia {

	public void setDiligencia(AbstractDiligencia abstractDiligencia) throws Exception;
	
	public String iniciarConsulta() throws Exception;
	
	public String iniciarOperacaoDiligencia() throws Exception;
	
	public String finalizarOperacaoDiligencia() throws Exception;
	
}
