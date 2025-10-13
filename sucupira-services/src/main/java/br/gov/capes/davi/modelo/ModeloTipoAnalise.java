package br.gov.capes.davi.modelo;

import java.util.Date;

public class ModeloTipoAnalise implements ModeloDaviAnalisador {
	
	private long id;
	private ModeloAnalise modeloAnalise;
	private TipoAnalise tipoAnalise;
	private boolean padrao;
	private Date dataUltimaAlteracao;
	private String usuarioUltimaAlteracao;
	
	public long getId() {
		return id;
	}
	public void setId(long id) {
		this.id = id;
	}
	public ModeloAnalise getModeloAnalise() {
		return modeloAnalise;
	}
	public void setModeloAnalise(ModeloAnalise modeloAnalise) {
		this.modeloAnalise = modeloAnalise;
	}
	public TipoAnalise getTipoAnalise() {
		return tipoAnalise;
	}
	public void setTipoAnalise(TipoAnalise tipoAnalise) {
		this.tipoAnalise = tipoAnalise;
	}
	public boolean isPadrao() {
		return padrao;
	}
	public void setPadrao(boolean padrao) {
		this.padrao = padrao;
	}
	public Date getDataUltimaAlteracao() {
		return dataUltimaAlteracao;
	}
	public void setDataUltimaAlteracao(Date dataUltimaAlteracao) {
		this.dataUltimaAlteracao = dataUltimaAlteracao;
	}
	public String getUsuarioUltimaAlteracao() {
		return usuarioUltimaAlteracao;
	}
	public void setUsuarioUltimaAlteracao(String usuarioUltimaAlteracao) {
		this.usuarioUltimaAlteracao = usuarioUltimaAlteracao;
	}
	
}
