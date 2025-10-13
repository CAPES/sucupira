package br.gov.capes.arq.dominio;

import java.util.Date;

/**
 * 
 * @author Mário Melo
 *
 */
public interface PersistDBLog extends PersistDB{
	
	public String getDsUsuarioUltimaAlteracao();

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao);
	
	public Date getDhUltimaAlteracao();
	
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao);
}
