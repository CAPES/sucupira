package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util;

import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioColetaDados;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.ParametrosExecutorEnvioColeta;

/**
 * Parametros usados para a verificação de pendências
 * @author Jusabe Samuel
 */
public class ParametrosExecutorVerificacaoPendencia extends ParametrosExecutorEnvioColeta {
	
	/** Programa e Instituição de Ensino que solicitou a verificação de pendências */
	private ProgramaInstituicaoEnsino programaIes;
	
	/** Categorias a serem executadas as verificações de pendência */
	private final ECategoriaVerificacaoPendencia[] categorias;

	public ParametrosExecutorVerificacaoPendencia(ProgramaInstituicaoEnsino programaIes, CalendarioColetaDados calendario, ECategoriaVerificacaoPendencia[] categorias) {
		super(calendario, null);
		this.programaIes = programaIes;
		this.categorias = categorias;
	}

	@Override
	public Programa getPrograma(){
		return programaIes.getPrograma();
	}
	
	public ECategoriaVerificacaoPendencia[] getCategorias() {
		return categorias;
	}

	public ProgramaInstituicaoEnsino getProgramaIes() {
		return programaIes;
	}
	
}
