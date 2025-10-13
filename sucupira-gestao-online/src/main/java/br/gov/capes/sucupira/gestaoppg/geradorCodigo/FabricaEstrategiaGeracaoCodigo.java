package br.gov.capes.sucupira.gestaoppg.geradorCodigo;


/**
 * Fábrica para criar o gerador de código de programa e curso
 *  
 * @author Jusabe Samuel
 */
public class FabricaEstrategiaGeracaoCodigo {

	private static NovaFormaGeracaoCodigo novaForma;
	
	private static AntigaFormaGeracaoCodigo antigaForma;  
	
	/**
	 * Cria uma estratégia de geração de código de programa e curso
	 * 
	 * Caso o parametro de NOVA_GERACAO_CODIGO esteja ativado, então será instanciado uma {@link NovaFormaGeracaoCodigo}}
	 * caso contrário será instanciado uma {@link AntigaFormaGeracaoCodigo}
	 * 
	 * @return IEstrategiaGeracaoCodigo
	 */
	public static IEstrategiaGeracaoCodigo createEstrategiaGeracao(EEstrategiaGeracaoCodigo estrategiaSolicitada) {
		IEstrategiaGeracaoCodigo estrategia = null;
		
		if(estrategiaSolicitada == EEstrategiaGeracaoCodigo.NOVA){
			if(novaForma == null){
				novaForma = new NovaFormaGeracaoCodigo();
			}
			estrategia = novaForma;
		}else if(estrategiaSolicitada == EEstrategiaGeracaoCodigo.ANTIGA){
			if(antigaForma == null){
				antigaForma = new AntigaFormaGeracaoCodigo();
			}
			estrategia = antigaForma;
		}
		
		return estrategia;
	}
	
}
