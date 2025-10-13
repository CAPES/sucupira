package br.gov.capes.comum.ppg_qualis.adapter.dominio;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;
import br.gov.capes.comum.ppg_online.adapter.dominio.SubtipoProducaoAdapter;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface VeiculoPublicacaoAdapter extends IAdapterDominioLog{
	
	public SubtipoProducaoAdapter getSubtipoProducao();

	public void setSubtipoProducao(SubtipoProducaoAdapter subtipoProducao);
	
	public String getTitulo();

	public void setTitulo(String titulo);
	
	public IdentificadorVeiculoAdapter getIdentificador();

	public void setIdentificador(IdentificadorVeiculoAdapter identificador);
	
	public String getIdentificadorTitulo();
	
	public ClassificacaoVeiculoAdapter getClassificacao();

	public void setClassificacao(ClassificacaoVeiculoAdapter classificacao);
	
}