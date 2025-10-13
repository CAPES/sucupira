package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.util.Map;

import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Responsável por gerar o relatório quantitativo de Discentes
 * 
 * @author Breno Pessoa
 *
 */
public class RelatorioQuantitativoDiscente implements Comparable<RelatorioQuantitativoDiscente>{
	
	public RelatorioQuantitativoDiscente(int ano, InstituicaoEnsino ies, Programa programa, AreaConhecimento area, GrauAcademico grauAcademico, Map<DiscenteSituacao, Long> quantidadePorSituacao) {
		super();
		this.ano = ano;
		this.ies = ies;
		this.programa = programa;
		this.area = area;
		this.grauAcademico = grauAcademico;
		this.quantidadePorSituacao = quantidadePorSituacao;
	}

	private int ano;
	
	private InstituicaoEnsino ies;
	
	private Programa programa;
	
	private AreaConhecimento area;
	
	private GrauAcademico grauAcademico;
	
	private Map<DiscenteSituacao,Long> quantidadePorSituacao;

	public void atualizaQuantidade(DiscenteSituacao situacao , Long quantidade){
		Long acumulado = quantidadePorSituacao.get(situacao);
		quantidadePorSituacao.put(situacao, acumulado + quantidade);
	}
	
	public int getAno() {
		return ano;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public Programa getPrograma() {
		return programa;
	}

	public AreaConhecimento getArea() {
		return area;
	}

	public GrauAcademico getGrauAcademico() {
		return grauAcademico;
	}

	public Map<DiscenteSituacao, Long> getQuantidadePorSituacao() {
		return quantidadePorSituacao;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ano;
		result = prime * result + ((area == null) ? 0 : area.hashCode());
		result = prime * result + ((ies == null) ? 0 : ies.hashCode());
		result = prime * result + ((grauAcademico == null) ? 0 : grauAcademico.hashCode());
		result = prime * result
				+ ((programa == null) ? 0 : programa.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		RelatorioQuantitativoDiscente other = (RelatorioQuantitativoDiscente) obj;
		if (ano != other.ano)
			return false;
		if (area == null) {
			if (other.area != null)
				return false;
		} else if (!area.equals(other.area))
			return false;
		if (ies == null) {
			if (other.ies != null)
				return false;
		} else if (!ies.equals(other.ies))
			return false;
		if (grauAcademico == null) {
			if (other.grauAcademico != null)
				return false;
		} else if (!grauAcademico.equals(other.grauAcademico))
			return false;
		if (programa == null) {
			if (other.programa != null)
				return false;
		} else if (!programa.equals(other.programa))
			return false;
		return true;
	}

	@Override
	public int compareTo(RelatorioQuantitativoDiscente o) {
		
		Integer ano1 = new Integer(this.ano);
		Integer ano2 = new Integer(o.getAno());
		
		int compareToAno = ano1.compareTo(ano2);
		if(compareToAno != 0)
			return compareToAno;
		else{
			
			int compareToIes = this.getIes().compareTo(o.getIes());
			if(compareToIes != 0)
				return compareToIes;
			
			else{
				
				int compareToPrograma = this.programa.compareTo(o.getPrograma());
				if(compareToPrograma != 0)
					return compareToPrograma;
				else{
					
					int compareToArea = this.area.compareTo(o.getArea());
					if(compareToArea != 0)
						return compareToArea;
					else{
						
						int compareToNivel = this.getGrauAcademico().compareTo(o.getGrauAcademico());
						return compareToNivel;
					}
				}
			}
		}
	}
}
