package br.gov.capes.sucupira.indicadores.dominio;

import java.util.Date;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class RelatorioGlosa implements Comparable<RelatorioGlosa>{
	
	private long idAddProducao;
	
	private String nomeProducao;
	
	private String nomeTipoProducao;
	
	private String nomeResponsavel;
	
	private Date data;
	
	public long getIdAddProducao() {
		return idAddProducao;
	}

	public void setIdAddProducao(long idAddProducao) {
		this.idAddProducao = idAddProducao;
	}

	public String getNomeProducao() {
		return nomeProducao;
	}

	public void setNomeProducao(String nomeProducao) {
		this.nomeProducao = nomeProducao;
	}

	public String getNomeTipoProducao() {
		return nomeTipoProducao;
	}

	public void setNomeTipoProducao(String nomeTipoProducao) {
		this.nomeTipoProducao = nomeTipoProducao;
	}	

	public String getNomeResponsavel() {
		return nomeResponsavel;
	}

	public void setNomeResponsavel(String nomeResponsavel) {
		this.nomeResponsavel = nomeResponsavel;
	}

	public Date getData() {
		return data;
	}

	public void setData(Date data) {
		this.data = data;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + idAddProducao);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof RelatorioGlosa){
			if(this.getIdAddProducao() != 0)
				return ((RelatorioGlosa)obj).getIdAddProducao() == this.getIdAddProducao();
		}
		
		return false;
	}
	
	@Override
	public int compareTo(RelatorioGlosa r) {
		return nomeProducao.compareToIgnoreCase(r.getNomeProducao());
	}
	
}