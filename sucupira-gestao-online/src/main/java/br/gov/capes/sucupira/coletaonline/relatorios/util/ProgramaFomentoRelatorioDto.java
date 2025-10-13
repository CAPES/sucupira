package br.gov.capes.sucupira.coletaonline.relatorios.util;

/**
 * Entidade responsável pelos dados necessários para a geração de relatório de Programa de 
 * Fomento
 * 
 * @author Jusabe Samuel
 *
 */
public class ProgramaFomentoRelatorioDto {

	/** Identificador da entidade */
	public long id;
	
	/** Indica o nome do programa de fomento */
	public String nome;
	
	/** Indica a sigla do nome do programa de fomento */
	public String sigla;

	public long getId() {
		return id;
	}

	/**
	 * Recupera o nome e a sigla do nome do programa de fomento
	 * 
	 * @return
	 */
	public String getNomeSigla() {
		return nome + "/" + sigla;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof ProgramaFomentoRelatorioDto){
			if(this.id != 0)
				return ((ProgramaFomentoRelatorioDto)obj).id == this.id;
		}
		return false;
	}
}
