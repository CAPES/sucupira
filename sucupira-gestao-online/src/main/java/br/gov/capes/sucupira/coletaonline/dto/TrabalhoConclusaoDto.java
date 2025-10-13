package br.gov.capes.sucupira.coletaonline.dto;

import java.util.Date;

public class TrabalhoConclusaoDto {
	
	private Long idProducao;
	
	private Boolean isOrienPartBanca;
	
	private String nmProducao;
	
	private String nmTipoProducao;
	
	private Date dtProducao;
	
	private String nmAutor;
	
	private Long idRelMembroBanca;
	
	private Long idRelOrientador;
	
	private String tipoParticipacao;

	public Long getIdProducao() {
		return idProducao;
	}

	public void setIdProducao(Long idProducao) {
		this.idProducao = idProducao;
	}

	public Boolean getIsOrienPartBanca() {
		return isOrienPartBanca;
	}

	public void setIsOrienPartBanca(Boolean isOrienPartBanca) {
		this.isOrienPartBanca = isOrienPartBanca;
	}

	public String getNmProducao() {
		return nmProducao;
	}

	public void setNmProducao(String nmProducao) {
		this.nmProducao = nmProducao;
	}

	public String getNmTipoProducao() {
		return nmTipoProducao;
	}

	public void setNmTipoProducao(String nmTipoProducao) {
		this.nmTipoProducao = nmTipoProducao;
	}

	public Date getDtProducao() {
		return dtProducao;
	}

	public void setDtProducao(Date dtProducao) {
		this.dtProducao = dtProducao;
	}

	public String getNmAutor() {
		return nmAutor;
	}

	public void setNmAutor(String nmAutor) {
		this.nmAutor = nmAutor;
	}

	public Long getIdRelMembroBanca() {
		return idRelMembroBanca;
	}

	public void setIdRelMembroBanca(Long idRelMembroBanca) {
		this.idRelMembroBanca = idRelMembroBanca;
	}

	public Long getIdRelOrientador() {
		return idRelOrientador;
	}

	public void setIdRelOrientador(Long idRelOrientador) {
		this.idRelOrientador = idRelOrientador;
	}

	public String getTipoParticipacao() {
		return tipoParticipacao;
	}

	public void setTipoParticipacao(String tipoParticipacao) {
		this.tipoParticipacao = tipoParticipacao;
	}
	
}
