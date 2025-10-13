package br.gov.capes.sucupira.ppgcoleta.envio.comum;

import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioColetaDados;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dominio.FilaProcessamento;

/**
 * Parametros usado nos executores do envio do coleta
 * @author Jusabe Samuel
 */
public class ParametrosExecutorEnvioColeta {

	private final CalendarioColetaDados calendario;
	
	private final ClientelaPrograma clientelaPrograma;
	
	private final FilaProcessamento filaProcessamento;

	public ParametrosExecutorEnvioColeta(FilaProcessamento filaProcessamento){
		this.calendario = filaProcessamento.getClientelaPrograma().getCalendario();
		this.clientelaPrograma = filaProcessamento.getClientelaPrograma();
		this.filaProcessamento = filaProcessamento;
	}
	
	public ParametrosExecutorEnvioColeta(CalendarioColetaDados calendario, ClientelaPrograma clientelaPrograma){
		this.calendario = calendario;
		this.clientelaPrograma = clientelaPrograma;
		this.filaProcessamento = null;
	}

	public Programa getPrograma(){
		return clientelaPrograma.getPrograma();
	}

	public CalendarioColetaDados getCalendario() {
		return calendario;
	}

	public ClientelaPrograma getClientelaPrograma() {
		return clientelaPrograma;
	}

	public FilaProcessamento getFilaProcessamento() {
		return filaProcessamento;
	}

}