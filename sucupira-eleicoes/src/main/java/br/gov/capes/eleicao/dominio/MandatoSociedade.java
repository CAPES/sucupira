package br.gov.capes.eleicao.dominio;

import java.util.Date;

import br.gov.capes.arq.dominio.PersistDB;

public class MandatoSociedade implements PersistDB {
	
	private long id;
	private SociedadeCientifica sociedadeCientifica;
	private Date dataInicioVigencia;
	private Date dataFimVigencia;

	public long getId() {
		return id;
	}
	public void setId(long id) {
		this.id = id;
	}
	public SociedadeCientifica getSociedadeCientifica() {
		return sociedadeCientifica;
	}
	public void setSociedadeCientifica(SociedadeCientifica sociedadeCientifica) {
		this.sociedadeCientifica = sociedadeCientifica;
	}
	public Date getDataInicioVigencia() {
		return dataInicioVigencia;
	}
	public void setDataInicioVigencia(Date dataInicioVigencia) {
		this.dataInicioVigencia = dataInicioVigencia;
	}
	public Date getDataFimVigencia() {
		return dataFimVigencia;
	}
	public void setDataFimVigencia(Date dataFimVigencia) {
		this.dataFimVigencia = dataFimVigencia;
	}
}
