package br.gov.capes.comum.ppg_avaliacao.adapter.dominio;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface TipoAvaliacaoAdapter extends IAdapterDominioLog {
  public long isAvaliacaoDeCursosNovos();
  public long isAvaliacaoDeProgramas();
  public long isAvaliacaoMinterDinter();
  public long isAvaliacaoQualis();
}
