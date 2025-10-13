package br.gov.capes.sucupira.classificacao_producao.dto;

import java.util.Date;

import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;

public class ProducaoListagemDto {
	
	private Long idAddProducao;
	
	private Long idAddFotoPrograma;
	
	private String nomeProducao;
	
	private Long idSubtipoProducao;
	
	private String nomeSubtipoProducao;
	
	private Long idTipoProducao;
	
	private String nomeTipoProducao;
	
	private Date dataProducao;
	
	private Integer ano;
	
	private Long idAddDocente;
	
	private String nomeDocente;
	
	private Long idAreaConcentracao;
	
	private Long idLinhaPesquisa;
	
	private Long idProjeto;
	
	private String nomeAutor;

	private Long idProgramaOrigemMigracao;

	private Long idDocumento;
	
	public boolean isTrabalhoConclusao() {
		if(idTipoProducao==null)
			return false;
		return idTipoProducao.equals(TipoProducao.TRABALHO_CONCLUSAO);
	}
	
	public Long getIdAddProducao() {
		return idAddProducao;
	}

	public void setIdAddProducao(Long idAddProducao) {
		this.idAddProducao = idAddProducao;
	}

	public Long getIdAddFotoPrograma() {
		return idAddFotoPrograma;
	}

	public void setIdAddFotoPrograma(Long idAddFotoPrograma) {
		this.idAddFotoPrograma = idAddFotoPrograma;
	}

	public String getNomeProducao() {
		return nomeProducao;
	}

	public void setNomeProducao(String nomeProducao) {
		this.nomeProducao = nomeProducao;
	}

	public Long getIdSubtipoProducao() {
		return idSubtipoProducao;
	}

	public void setIdSubtipoProducao(Long idSubtipoProducao) {
		this.idSubtipoProducao = idSubtipoProducao;
	}

	public String getNomeSubtipoProducao() {
		return nomeSubtipoProducao;
	}

	public void setNomeSubtipoProducao(String nomeSubtipoProducao) {
		this.nomeSubtipoProducao = nomeSubtipoProducao;
	}

	public Long getIdTipoProducao() {
		return idTipoProducao;
	}

	public void setIdTipoProducao(Long idTipoProducao) {
		this.idTipoProducao = idTipoProducao;
	}

	public String getNomeTipoProducao() {
		return nomeTipoProducao;
	}

	public void setNomeTipoProducao(String nomeTipoProducao) {
		this.nomeTipoProducao = nomeTipoProducao;
	}

	public Date getDataProducao() {
		return dataProducao;
	}

	public void setDataProducao(Date dataProducao) {
		this.dataProducao = dataProducao;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public Long getIdAddDocente() {
		return idAddDocente;
	}

	public void setIdAddDocente(Long idAddDocente) {
		this.idAddDocente = idAddDocente;
	}

	public String getNomeDocente() {
		return nomeDocente;
	}

	public void setNomeDocente(String nomeDocente) {
		this.nomeDocente = nomeDocente;
	}

	public Long getIdAreaConcentracao() {
		return idAreaConcentracao;
	}

	public void setIdAreaConcentracao(Long idAreaConcentracao) {
		this.idAreaConcentracao = idAreaConcentracao;
	}

	public Long getIdLinhaPesquisa() {
		return idLinhaPesquisa;
	}

	public void setIdLinhaPesquisa(Long idLinhaPesquisa) {
		this.idLinhaPesquisa = idLinhaPesquisa;
	}

	public Long getIdProjeto() {
		return idProjeto;
	}

	public void setIdProjeto(Long idProjeto) {
		this.idProjeto = idProjeto;
	}

	public String getNomeAutor() {
		return nomeAutor;
	}

	public void setNomeAutor(String nomeAutor) {
		this.nomeAutor = nomeAutor;
	}

	public Long getIdProgramaOrigemMigracao() {
		return idProgramaOrigemMigracao;
	}

	public void setIdProgramaOrigemMigracao(Long idProgramaOrigemMigracao) {
		this.idProgramaOrigemMigracao = idProgramaOrigemMigracao;
	}

	public Long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(Long idDocumento) {
		this.idDocumento = idDocumento;
	}
}
