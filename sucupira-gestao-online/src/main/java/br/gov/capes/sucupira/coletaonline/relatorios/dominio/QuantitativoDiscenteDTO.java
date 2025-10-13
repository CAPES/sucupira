package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.util.List;

import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;

/**
 * DTO para quantitatovos de discente
 * 
 * @author Jusabe Samuel
 *
 */
public class QuantitativoDiscenteDTO {

	private String nomeGrauAcademico;
	
	private int tempoMedioTitulacao;
	
	private List<QuantitativoDiscenteSituacaoDTO> situacoes;
	
	/**
	 * Retorna o total de discentes
	 * @return
	 */
	public int getTotalDiscente(){
		return getTotalAtivos() + getTotalInativos();
	}
	
	/**
	 * Retorna o total de discentes ativos
	 * @return
	 */
	public int getTotalAtivos(){
		int total = 0;
		if(situacoes != null){
			for(QuantitativoDiscenteSituacaoDTO q : situacoes)
				if(q.getIdDiscenteSituacao() == DiscenteSituacao.MATRICULADO)
					total += q.getQtDiscente();
		}
		return total;
	}
	
	/**
	 * Retorna o total de discentes inativos
	 * @return
	 */
	public int getTotalInativos(){
		int total = 0;
		if(situacoes != null){
			for(QuantitativoDiscenteSituacaoDTO q : situacoes)
				if(q.getIdDiscenteSituacao() != DiscenteSituacao.MATRICULADO)
					total += q.getQtDiscente();
		}
		return total;
	}

	public int getTempoMedioTitulacao() {
		return tempoMedioTitulacao;
	}

	public void setTempoMedioTitulacao(int tempoMedioTitulacao) {
		this.tempoMedioTitulacao = tempoMedioTitulacao;
	}

	public List<QuantitativoDiscenteSituacaoDTO> getSituacoes() {
		return situacoes;
	}

	public void setSituacoes(List<QuantitativoDiscenteSituacaoDTO> situacoes) {
		this.situacoes = situacoes;
	}

	public String getNomeGrauAcademico() {
		return nomeGrauAcademico;
	}

	public void setNomeGrauAcademico(String nomeGrauAcademico) {
		this.nomeGrauAcademico = nomeGrauAcademico;
	}
}
