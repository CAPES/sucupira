package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;

import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.PeriodoAvaliacaoAdapter;

public class PeriodoAvaliacao implements PeriodoAvaliacaoAdapter{
	
	private long id;
	
	private String label;
	
	private int anoBase;

	@Override
	public String getDsUsuarioUltimaAlteracao() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public Date getDhUltimaAlteracao() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public long getId() {
		return this.id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public int getAnoBase() {
		return anoBase;
	}

	public void setAnoBase(int anoBase) {
		this.anoBase = anoBase;
	}

}
