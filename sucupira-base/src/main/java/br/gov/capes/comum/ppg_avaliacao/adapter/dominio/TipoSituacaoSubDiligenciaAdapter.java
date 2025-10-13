package br.gov.capes.comum.ppg_avaliacao.adapter.dominio;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface TipoSituacaoSubDiligenciaAdapter extends IAdapterDominioLog{
	
	public long subDiligenciaEnviada();
	
	public long pendenteHomologacaoProReitor();
	
	public long pendenteHomCoordArea();
	
	public long homologadoCoordArea();
	
	public long aguardandoDefinicaoDataVisita();
	
	public long retornadoProReitor();
	
	public long pendenteAnaliseCapes();
	
	public long solicitacaoAprovadaCapes();
	
	public long solicitacaoRecusadaCapes();
	
	public long solicitacaoRetornadaCapes();
	
	public long aguardandoRelatorioConsultor();
	
	public long desacordoDataVisita();
	
	public long pendenteAnaliseCoordArea();
	
	public long solicitacaoRecusadaPeloCoordArea();
	
	public long diligenciaComissaoRespondida();
	
	public long solicitacaoRetornadaCoordArea();
	
	public long prazoDeRespostaExpirado();
	
	public long retornadaCoordArea();
	
	public long pendenteAnaliseCapesRelatorio();
	
}