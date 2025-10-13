package br.gov.capes.comum.ppg_avaliacao.adapter.dominio;


/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface TipoComissaoAdapter {
	
  public Long getTipoComissaoSAE(Long idTipoEtapa);
	
  public Long getTipoComissao(Long idTipoEtapaSAE);
	
  public String getTituloTipoComissaoVisita(Long idTipoComissao);
	
  public String getTituloComissaoQualis(Long idTipoComissao);
	
  public long getTipoAvaliacaoSAE();
	
  public long getTipoTriagemSAE();
	
  public long getTipoReconsideracaoSAE();
	
  public long getTipoAvaliacaoCTCSAE();
	
  public long getTipoAvaliacaoMinterDinterSAE();
	
  public long getTipoVisitaArea();
	
  public long getTipoVisitaCTC();
	
  public long getTipoQualis();
	
}