package br.gov.capes.sucupira.ppgcoleta.relatoriogeral;

import java.util.Date;

import br.gov.capes.arq.util.StringUtil;

/**
 * Dados necessários para geração de um relatório contendo mebro de projeto, orientação, autor 
 * produção
 * 
 * @author Jusabe Samuel
 *
 */
public class MembroRelatorioDto {

	/** Identificador da entidade */
	public long id;
	
	/** Indica o nome de membro de projeto, orientação ou autor */
	public String nome;
	
	/** Indica a categoria do membro */
	public String categoria;
	
	/** Verifica se é o principal responsável */
	public boolean principalResponsavel;
	
	/** Indica a data de início de projeto, orientação ou produção */
	public Date dataInicio;
	
	/** Indica a data de fim de projeto, orientação ou produção */
	public Date dataFim;
	
	/** Indica a carga horária de projeto ou orientação */
	public long cargaHoraria;
	
	/** Indica o número da ordem */
	public long numeroOrdem;
	
	/** Indica os dados necessários para a geração de relatório de Instituição de Ensino */
	public InstituicaoEnsinoRelatorioDto ies;

	/**
	 * Retorna a data de período do membro
	 * 
	 * @return
	 */
	public String getPeriodo(){
		String retorno = "";
		
		if(dataInicio != null)
			retorno += StringUtil.formataData(dataInicio) + " a ";
		if(dataFim != null)
			retorno += StringUtil.formataData(dataFim);
		
		return retorno;
	}
	
	public long getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public String getCategoria() {
		return categoria;
	}

	public boolean isPrincipalResponsavel() {
		return principalResponsavel;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}
	
	public long getCargaHoraria() {
		return cargaHoraria;
	}
	
	public InstituicaoEnsinoRelatorioDto getIes() {
		return ies;
	}
	
	public long getNumeroOrdem() {
		return numeroOrdem;
	}
	
	public String nomeDescricao(){
		if (principalResponsavel)
			return nome +" (Responsável)";
		
		return nome;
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
		
		if(obj instanceof MembroRelatorioDto){
			if(this.id != 0)
				return ((MembroRelatorioDto)obj).id == this.id;
		}
		return false;
	}
}
