package br.gov.capes.sucupira.coletaonline.relatorios.util;

import java.util.Date;


/**
 * Dados necessários para geração de um relatório contendo áreas de concentração
 * 
 * @author Jusabe Samuel
 *
 */
public class AreaConcentracaoRelatorioDto {

	/** Identificador da entidade */
	public long id;
	
	/** Indica o nome da área de concentração */
	public String nome;
	
	/** Data de início da área */
	public Date dataInicio;
	
	/** Data fim da área */
	public Date dataFim;
	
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
		
		if(obj instanceof AreaConcentracaoRelatorioDto){
			if(this.id != 0)
				return ((AreaConcentracaoRelatorioDto)obj).id == this.id;
		}
		return false;
	}

	public long getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

}
