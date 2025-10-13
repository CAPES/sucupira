package br.gov.capes.comum.ppg_minter_dinter.adapter.mbean;

import java.io.IOException;
import java.util.Date;

public interface IRelatorioSolicitacaoProgramaMinterDinterMBean {

	String gerarRelatorioDeSolicitacoesMinterDinter(Long idIes, Long idPrograma, Long idAreaAvaliacao, Integer idStatusSituacao, Date dataInicio, Date dataFim) throws IOException;
	
}
