package br.gov.capes.sucupira.avaliacao.helper;

import java.util.Map;

/**
 * 
 * @author luciano
 *
 */
public class RelatorioConceitoDto {
	
	private String nomeFicha;
	
	private long idProposta;
	
	private long nrProposta;
	
	private long anoProposta;
	
	private String nomeIes;
	
	private String nomePrograma;
	
	private String cdPrograma;
	
	private String nivel;
	
	private boolean aprovadoMestrado;
	
	private long notaMestrado;
	
	private boolean aprovadoMestradoCTC;
	
	private long notaMestradoCtcEs;
	
	private boolean aprovadoDoutorado;
	
	private long notaDoutorado;
	
	private boolean aprovadoDoutoradoCTC;
	
	private long notaDoutoradoCtc;
	
	private boolean aprovadoMestradoRecon;
	
	private long notaMestradoRecon;
	
	private boolean aprovadoMestradoCTCRecon;
	
	private long notaMestradoCtcEsRecon;
	
	private boolean aprovadoDoutoradoRecon;
	
	private long notaDoutoradoRecon;
	
	private boolean aprovadoDoutoradoCTCRecon;
	
	private long notaDoutoradoCtcRecon;
	
	private String situacaoFicha;
	
	private String situacaoAvaliacao;
	
	private String nomeEtapaAvaliacao;
	
	private String siglaIes;
	
	private String modalidade;
	
	private String periodoAvaliacao;
	
	private String nomeAreaAvaliacao;
	
	private long idTipoMinterDinter;
	
	private String conceitoPrograma;
	
	private long idReconsideracao;
	
	private boolean descredenciamentoPrograma;
	
	private boolean descredenciamentoProgramaCTC;
	
	private boolean descredenciamentoProgramaRecon;
	
	private boolean descredenciamentoProgramaReconCTC;
	
	private String nomeColegio;
	
	private Long idGrauAcademico;
	
	/** 
	 * Mapa com o preenchimento de cada quesito da ficha. Chave : id_quesito_ficha, Valor: Preenchimento do quesito 
	 **/
	private Map<Long, String> preenchimentoQuesito;
	
	/** 
	 * Mapa com o preenchimento de cada item do quesito da ficha. Chave : id_item_quesito_ficha, Valor: Preenchimento do item quesito 
	 **/
	private Map<Long, String> preenchimentoItemQuesito;
	
	
	private Map<Long, String> preenchimentoQuesitoRecon;
	
	private Map<Long, String> preenchimentoItemQuesitoRecon;
	
	public String getNomeFicha() {
		return nomeFicha;
	}

	public void setNomeFicha(String nomeFicha) {
		this.nomeFicha = nomeFicha;
	}

	public String getNomeIes() {
		return nomeIes;
	}

	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}

	public String getCdPrograma() {
		return cdPrograma;
	}

	public void setCdPrograma(String cdPrograma) {
		this.cdPrograma = cdPrograma;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public String getNivel() {
		return nivel;
	}

	public void setNivel(String nivel) {
		this.nivel = nivel;
	}

	public long getNotaMestrado() {
		return notaMestrado;
	}

	public void setNotaMestrado(long notaMestrado) {
		this.notaMestrado = notaMestrado;
	}

	public long getNotaMestradoCtcEs() {
		return notaMestradoCtcEs;
	}

	public void setNotaMestradoCtcEs(long notaMestradoCtcEs) {
		this.notaMestradoCtcEs = notaMestradoCtcEs;
	}

	public String getSituacaoFicha() {
		return situacaoFicha;
	}

	public void setSituacaoFicha(String situacaoFicha) {
		this.situacaoFicha = situacaoFicha;
	}

	public String getSituacaoAvaliacao() {
		return situacaoAvaliacao;
	}

	public void setSituacaoAvaliacao(String situacaoAvaliacao) {
		this.situacaoAvaliacao = situacaoAvaliacao;
	}

	public String getNomeEtapaAvaliacao() {
		return nomeEtapaAvaliacao;
	}

	public void setNomeEtapaAvaliacao(String nomeEtapaAvaliacao) {
		this.nomeEtapaAvaliacao = nomeEtapaAvaliacao;
	}

	public long getNotaDoutorado() {
		return notaDoutorado;
	}

	public void setNotaDoutorado(long notaDoutorado) {
		this.notaDoutorado = notaDoutorado;
	}

	public long getNotaDoutoradoCtc() {
		return notaDoutoradoCtc;
	}

	public void setNotaDoutoradoCtc(long notaDoutoradoCtc) {
		this.notaDoutoradoCtc = notaDoutoradoCtc;
	}

	public Map<Long, String> getPreenchimentoQuesito() {
		return preenchimentoQuesito;
	}

	public void setPreenchimentoQuesito(Map<Long, String> preenchimentoQuesito) {
		this.preenchimentoQuesito = preenchimentoQuesito;
	}

	public Map<Long, String> getPreenchimentoItemQuesito() {
		return preenchimentoItemQuesito;
	}

	public void setPreenchimentoItemQuesito(
			Map<Long, String> preenchimentoItemQuesito) {
		this.preenchimentoItemQuesito = preenchimentoItemQuesito;
	}

	public long getIdProposta() {
		return idProposta;
	}

	public void setIdProposta(long idProposta) {
		this.idProposta = idProposta;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + idProposta);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if (obj == null)
			return false;
		
		if (obj instanceof RelatorioConceitoDto)
			return this.idProposta == ((RelatorioConceitoDto) obj).getIdProposta();
		
		return false;
	}

	public String getSiglaIes() {
		return siglaIes;
	}

	public void setSiglaIes(String siglaIes) {
		this.siglaIes = siglaIes;
	}

	public String getModalidade() {
		return modalidade;
	}

	public void setModalidade(String modalidade) {
		this.modalidade = modalidade;
	}

	public String getPeriodoAvaliacao() {
		return periodoAvaliacao;
	}

	public void setPeriodoAvaliacao(String periodoAvaliacao) {
		this.periodoAvaliacao = periodoAvaliacao;
	}

	public String getNomeAreaAvaliacao() {
		return nomeAreaAvaliacao;
	}

	public void setNomeAreaAvaliacao(String nomeAreaAvaliacao) {
		this.nomeAreaAvaliacao = nomeAreaAvaliacao;
	}

	public long getNrProposta() {
		return nrProposta;
	}

	public void setNrProposta(long nrProposta) {
		this.nrProposta = nrProposta;
	}

	public long getAnoProposta() {
		return anoProposta;
	}

	public void setAnoProposta(long anoProposta) {
		this.anoProposta = anoProposta;
	}

	public boolean isAprovadoMestrado() {
		return aprovadoMestrado;
	}

	public void setAprovadoMestrado(boolean aprovadoMestrado) {
		this.aprovadoMestrado = aprovadoMestrado;
	}

	public boolean isAprovadoMestradoCTC() {
		return aprovadoMestradoCTC;
	}

	public void setAprovadoMestradoCTC(boolean aprovadoMestradoCTC) {
		this.aprovadoMestradoCTC = aprovadoMestradoCTC;
	}

	public boolean isAprovadoDoutorado() {
		return aprovadoDoutorado;
	}

	public void setAprovadoDoutorado(boolean aprovadoDoutorado) {
		this.aprovadoDoutorado = aprovadoDoutorado;
	}

	public boolean isAprovadoDoutoradoCTC() {
		return aprovadoDoutoradoCTC;
	}

	public void setAprovadoDoutoradoCTC(boolean aprovadoDoutoradoCTC) {
		this.aprovadoDoutoradoCTC = aprovadoDoutoradoCTC;
	}

	public long getIdTipoMinterDinter() {
		return idTipoMinterDinter;
	}

	public void setIdTipoMinterDinter(long idTipoMinterDinter) {
		this.idTipoMinterDinter = idTipoMinterDinter;
	}

	public String getConceitoPrograma() {
		return conceitoPrograma;
	}

	public void setConceitoPrograma(String conceitoPrograma) {
		this.conceitoPrograma = conceitoPrograma;
	}

	public boolean isDescredenciamentoPrograma() {
		return descredenciamentoPrograma;
	}

	public void setDescredenciamentoPrograma(boolean descredenciamentoPrograma) {
		this.descredenciamentoPrograma = descredenciamentoPrograma;
	}

	public boolean isDescredenciamentoProgramaCTC() {
		return descredenciamentoProgramaCTC;
	}

	public void setDescredenciamentoProgramaCTC(boolean descredenciamentoProgramaCTC) {
		this.descredenciamentoProgramaCTC = descredenciamentoProgramaCTC;
	}

	public boolean isDescredenciamentoProgramaRecon() {
		return descredenciamentoProgramaRecon;
	}

	public void setDescredenciamentoProgramaRecon(
			boolean descredenciamentoProgramaRecon) {
		this.descredenciamentoProgramaRecon = descredenciamentoProgramaRecon;
	}

	public boolean isDescredenciamentoProgramaReconCTC() {
		return descredenciamentoProgramaReconCTC;
	}

	public void setDescredenciamentoProgramaReconCTC(
			boolean descredenciamentoProgramaReconCTC) {
		this.descredenciamentoProgramaReconCTC = descredenciamentoProgramaReconCTC;
	}

	public boolean isAprovadoMestradoRecon() {
		return aprovadoMestradoRecon;
	}

	public void setAprovadoMestradoRecon(boolean aprovadoMestradoRecon) {
		this.aprovadoMestradoRecon = aprovadoMestradoRecon;
	}

	public long getNotaMestradoRecon() {
		return notaMestradoRecon;
	}

	public void setNotaMestradoRecon(long notaMestradoRecon) {
		this.notaMestradoRecon = notaMestradoRecon;
	}

	public boolean isAprovadoMestradoCTCRecon() {
		return aprovadoMestradoCTCRecon;
	}

	public void setAprovadoMestradoCTCRecon(boolean aprovadoMestradoCTCRecon) {
		this.aprovadoMestradoCTCRecon = aprovadoMestradoCTCRecon;
	}

	public long getNotaMestradoCtcEsRecon() {
		return notaMestradoCtcEsRecon;
	}

	public void setNotaMestradoCtcEsRecon(long notaMestradoCtcEsRecon) {
		this.notaMestradoCtcEsRecon = notaMestradoCtcEsRecon;
	}

	public boolean isAprovadoDoutoradoRecon() {
		return aprovadoDoutoradoRecon;
	}

	public void setAprovadoDoutoradoRecon(boolean aprovadoDoutoradoRecon) {
		this.aprovadoDoutoradoRecon = aprovadoDoutoradoRecon;
	}

	public long getNotaDoutoradoRecon() {
		return notaDoutoradoRecon;
	}

	public void setNotaDoutoradoRecon(long notaDoutoradoRecon) {
		this.notaDoutoradoRecon = notaDoutoradoRecon;
	}

	public boolean isAprovadoDoutoradoCTCRecon() {
		return aprovadoDoutoradoCTCRecon;
	}

	public void setAprovadoDoutoradoCTCRecon(boolean aprovadoDoutoradoCTCRecon) {
		this.aprovadoDoutoradoCTCRecon = aprovadoDoutoradoCTCRecon;
	}

	public long getNotaDoutoradoCtcRecon() {
		return notaDoutoradoCtcRecon;
	}

	public void setNotaDoutoradoCtcRecon(long notaDoutoradoCtcRecon) {
		this.notaDoutoradoCtcRecon = notaDoutoradoCtcRecon;
	}

	public Map<Long, String> getPreenchimentoQuesitoRecon() {
		return preenchimentoQuesitoRecon;
	}

	public void setPreenchimentoQuesitoRecon(Map<Long, String> preenchimentoQuesitoRecon) {
		this.preenchimentoQuesitoRecon = preenchimentoQuesitoRecon;
	}

	public Map<Long, String> getPreenchimentoItemQuesitoRecon() {
		return preenchimentoItemQuesitoRecon;
	}

	public void setPreenchimentoItemQuesitoRecon(Map<Long, String> preenchimentoItemQuesitoRecon) {
		this.preenchimentoItemQuesitoRecon = preenchimentoItemQuesitoRecon;
	}

	public long getIdReconsideracao() {
		return idReconsideracao;
	}

	public void setIdReconsideracao(long idReconsideracao) {
		this.idReconsideracao = idReconsideracao;
	}

	public String getNomeColegio() {
		return nomeColegio;
	}

	public void setNomeColegio(String nomeColegio) {
		this.nomeColegio = nomeColegio;
	}

	public Long getIdGrauAcademico() {
		return idGrauAcademico;
	}

	public void setIdGrauAcademico(Long idGrauAcademico) {
		this.idGrauAcademico = idGrauAcademico;
	}

}
