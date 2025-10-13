package br.gov.capes.sucupira.classificacao_producao.dto;

import java.util.Date;

public class AcompanhamentoIndicacaoDestaquesDto {
	
	private String nomeAreaAvaliacao;
	private String nomeTipoEvento;
	private String nomeEvento;
	private String nomeEgressoOuProducao;
	private String nomeDocente;
	private String nomeIes;
	private String siglaIes;
	private String codigoPPG;
	private String nomePPG;
	private String nivel;
	private String modalidade;
	private String nomeOutrosEventos;
	private long idAreaAvaliacao;
	private long totalProgramasComIndicacao;
	private long totalProgramasHabilitadosParaIndicacao;
	private long totalIndicados;
	private long eventoId;
	private long idAddProducao;
	private long idAddDiscente;
	private long idIndicacao;
	private long idTipoProducao;
	private Date dtProducao;
	
	public String getNomeAreaAvaliacao() {
		return nomeAreaAvaliacao;
	}
	
	public void setNomeAreaAvaliacao(String nomeAreaAvaliacao) {
		this.nomeAreaAvaliacao = nomeAreaAvaliacao;
	}
	
	public long getTotalProgramasComIndicacao() {
		return totalProgramasComIndicacao;
	}
	
	public void setTotalProgramasComIndicacao(long totalProgramasComIndicacao) {
		this.totalProgramasComIndicacao = totalProgramasComIndicacao;
	}
	
	public long getTotalProgramasHabilitadosParaIndicacao() {
		return totalProgramasHabilitadosParaIndicacao;
	}
	
	public void setTotalProgramasHabilitadosParaIndicacao(long totalProgramasHabilitadosParaIndicacao) {
		this.totalProgramasHabilitadosParaIndicacao = totalProgramasHabilitadosParaIndicacao;
	}

	public long getTotalIndicados() {
		return totalIndicados;
	}

	public void setTotalIndicados(long totalIndicados) {
		this.totalIndicados = totalIndicados;
	}

	public String getNomeTipoEvento() {
		return nomeTipoEvento;
	}

	public void setNomeTipoEvento(String nomeTipoEvento) {
		this.nomeTipoEvento = nomeTipoEvento;
	}

	public String getNomeEvento() {
		return nomeEvento;
	}

	public void setNomeEvento(String nomeEvento) {
		this.nomeEvento = nomeEvento;
	}

	public String getCodigoPPG() {
		return codigoPPG;
	}

	public void setCodigoPPG(String codigoPPG) {
		this.codigoPPG = codigoPPG;
	}

	public String getNomePPG() {
		return nomePPG;
	}

	public void setNomePPG(String nomePPG) {
		this.nomePPG = nomePPG;
	}

	public String getNomeEgressoOuProducao() {
		return nomeEgressoOuProducao;
	}

	public void setNomeEgressoOuProducao(String nomeEgressoOuProducao) {
		this.nomeEgressoOuProducao = nomeEgressoOuProducao;
	}

	public String getNomeOutrosEventos() {
		return nomeOutrosEventos;
	}

	public void setNomeOutrosEventos(String nomeOutrosEventos) {
		this.nomeOutrosEventos = nomeOutrosEventos;
	}

	public long getIdAreaAvaliacao() {
		return idAreaAvaliacao;
	}

	public void setIdAreaAvaliacao(long idAreaAvaliacao) {
		this.idAreaAvaliacao = idAreaAvaliacao;
	}

	public String getNomeIes() {
		return nomeIes;
	}

	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}

	public String getSiglaIes() {
		return siglaIes;
	}

	public void setSiglaIes(String siglaIes) {
		this.siglaIes = siglaIes;
	}

	public long getEventoId() {
		return eventoId;
	}

	public void setEventoId(long eventoId) {
		this.eventoId = eventoId;
	}

	public String getNomeDocente() {
		return nomeDocente;
	}

	public void setNomeDocente(String nomeDocente) {
		this.nomeDocente = nomeDocente;
	}

	public long getIdAddProducao() {
		return idAddProducao;
	}

	public void setIdAddProducao(long idAddProducao) {
		this.idAddProducao = idAddProducao;
	}

	public long getIdAddDiscente() {
		return idAddDiscente;
	}

	public void setIdAddDiscente(long idAddDiscente) {
		this.idAddDiscente = idAddDiscente;
	}

	public long getIdIndicacao() {
		return idIndicacao;
	}

	public void setIdIndicacao(long idIndicacao) {
		this.idIndicacao = idIndicacao;
	}

	public long getIdTipoProducao() {
		return idTipoProducao;
	}

	public void setIdTipoProducao(long idTipoProducao) {
		this.idTipoProducao = idTipoProducao;
	}

	public String getNivel() {
		return nivel;
	}

	public void setNivel(String nivel) {
		this.nivel = nivel;
	}

	public String getModalidade() {
		return modalidade;
	}

	public void setModalidade(String modalidade) {
		this.modalidade = modalidade;
	}

	public Date getDtProducao() {
		return dtProducao;
	}

	public void setDtProducao(Date dtProducao) {
		this.dtProducao = dtProducao;
	}

	
	
}
