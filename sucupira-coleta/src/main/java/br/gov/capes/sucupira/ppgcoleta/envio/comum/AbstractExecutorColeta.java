package br.gov.capes.sucupira.ppgcoleta.envio.comum;

import br.gov.capes.arq.util.ValidatorUtil;

public abstract class AbstractExecutorColeta {
	
	/** Parametros do verificador */
	protected ParametrosExecutorEnvioColeta parametros;
	
	/**
	 * Retorna o ano base do calendário em questão
	 * @return
	 */
	public int getAnoBaseCalendario(){
		return parametros.getCalendario().getAnoBase();
	}
	
	/**
	 * Retorna o ID do programa
	 * @return
	 */
	public long getIdPrograma(){
		return parametros.getPrograma().getId();
	}
	
	/**
	 * Retorna o ID do tipo da situação do programa
	 * @return
	 */
	public long getIdTpSituacaoPrograma(){
		return parametros.getPrograma().getSituacaoPrograma().getTipoSituacao().getId();
	}
	
	/**
	 * Retorna o ID do calendário
	 * @return
	 */
	public long getIdCalendario(){
		return parametros.getCalendario().getId();
	}
	
	/**
	 * Retorna se o programa passado é em rede ou não
	 * @return
	 */
	public boolean isProgramaEmRede(){
		return parametros.getPrograma().isRede();
	}
	
	/**
	 * Retorna se o programa passado é de formação para professores (PROFS)
	 * @return
	 */
	public boolean isProgramaFormacao(){
		return parametros.getPrograma().isProgramaFormacao();
	}
	
	/**
	 * Retorna o ID da modalidade do programa
	 * @return
	 */
	public long getIdModalidade(){
		return parametros.getPrograma().getModalidade().getId();
	}
	
	/**
	 * Verifica se um objeto é vazio
	 * @param o
	 * @return
	 */
	public static boolean isEmpty(Object o){
		return ValidatorUtil.isEmpty(o);
	}
	
	/**
	 * Verifica se um objeto não é vazio
	 * @param o
	 * @return
	 */
	public static boolean isNotEmpty(Object o){
		return ValidatorUtil.isNotEmpty(o);
	}

}
