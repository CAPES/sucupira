package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.io.Serializable;
import java.util.Date;

public class FiltroRelatorioSintetizadoMinterDinterTFSDTO implements Serializable {
	
	private static final long serialVersionUID = 5119440362316148163L;

	private Boolean checkTipoProjeto;
	
	private Boolean checkIESPromotora;
	
	private Boolean checkPrograma;
	
	private Boolean checkIESReceptora;
	
	private Boolean checkAreaAvaliacao;
	
	private Boolean checkPeriodo;
	
	private Long idTipoProjeto;
	
	private String nomeIESPromotora;
	
	private Long idIESPromotora;
	
	private String nomePrograma;
	
	private String nomeIESReceptora;
	
	private Long idIESReceptora;
	
	private String nomeAreaAvaliacao;
	
	private Long idAreaAvaliacao;
	
	private Date periodoVigenciaInicial;
	
	private Date periodoVigenciaFinal;

	public Boolean getCheckTipoProjeto() {
		return checkTipoProjeto;
	}

	public void setCheckTipoProjeto(Boolean checkTipoProjeto) {
		this.checkTipoProjeto = checkTipoProjeto;
	}

	public Boolean getCheckIESPromotora() {
		return checkIESPromotora;
	}

	public void setCheckIESPromotora(Boolean checkIESPromotora) {
		this.checkIESPromotora = checkIESPromotora;
	}

	public Boolean getCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(Boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public Boolean getCheckIESReceptora() {
		return checkIESReceptora;
	}

	public void setCheckIESReceptora(Boolean checkIESReceptora) {
		this.checkIESReceptora = checkIESReceptora;
	}

	public Boolean getCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(Boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public Boolean getCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(Boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public Long getIdTipoProjeto() {
		return idTipoProjeto;
	}

	public void setIdTipoProjeto(Long idTipoProjeto) {
		this.idTipoProjeto = idTipoProjeto;
	}

	public String getNomeIESPromotora() {
		return nomeIESPromotora;
	}

	public void setNomeIESPromotora(String nomeIESPromotora) {
		this.nomeIESPromotora = nomeIESPromotora;
	}

	public Long getIdIESPromotora() {
		return idIESPromotora;
	}

	public void setIdIESPromotora(Long idIESPromotora) {
		this.idIESPromotora = idIESPromotora;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public String getNomeIESReceptora() {
		return nomeIESReceptora;
	}

	public void setNomeIESReceptora(String nomeIESReceptora) {
		this.nomeIESReceptora = nomeIESReceptora;
	}

	public Long getIdIESReceptora() {
		return idIESReceptora;
	}

	public void setIdIESReceptora(Long idIESReceptora) {
		this.idIESReceptora = idIESReceptora;
	}

	public String getNomeAreaAvaliacao() {
		return nomeAreaAvaliacao;
	}

	public void setNomeAreaAvaliacao(String nomeAreaAvaliacao) {
		this.nomeAreaAvaliacao = nomeAreaAvaliacao;
	}

	public Long getIdAreaAvaliacao() {
		return idAreaAvaliacao;
	}

	public void setIdAreaAvaliacao(Long idAreaAvaliacao) {
		this.idAreaAvaliacao = idAreaAvaliacao;
	}

	public Date getPeriodoVigenciaInicial() {
		return periodoVigenciaInicial;
	}

	public void setPeriodoVigenciaInicial(Date periodoVigenciaInicial) {
		this.periodoVigenciaInicial = periodoVigenciaInicial;
	}

	public Date getPeriodoVigenciaFinal() {
		return periodoVigenciaFinal;
	}

	public void setPeriodoVigenciaFinal(Date periodoVigenciaFinal) {
		this.periodoVigenciaFinal = periodoVigenciaFinal;
	}

}
