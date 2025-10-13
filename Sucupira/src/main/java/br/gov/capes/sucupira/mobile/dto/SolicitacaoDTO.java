package br.gov.capes.sucupira.mobile.dto;

import java.util.Date;
import java.util.List;

/**
 * Entidade responsável pela manipulação de dados referente a manipulação de solicitação
 * no mobile do Sucupira
 * 
 * @author Thiago Adelino
 *
 */
public class SolicitacaoDTO {

	/** Identificador da entidade */
	private long idSolicitacao;
	
	/** Indica o número da solicitação */
	private long numSolicitacao;
	
	/** Indica o ano em que foi feita a solicitação */
	private long anoSolicitacao;
	
	/** Indica o nome da Instituição de Ensino */
	private String nomeInstituicaoEnsino;
	
	/** Indica o nome do programa de pós-graduação */
	private String nomePrograma;
	
	/** Indica a data da solicitação */
	private Date dataSolicitacao;
	
	/** Indica o identificador da Situação atual da solicitação. */
	private Long idTipoSituacao;
	
	/** Indica a situação da solicitação */
	private String nomeSituacao;
	
	/** Indica a modalidade da situação */
	private String nomeModalidade;
	
	/** Indica o coordenador de área */
	private String coordenador;
	
	private String emailCoordenador;
	
	private String telefoneCoordenador;
	
	/** Indica o nome do Pró-reitor */
	private String proReitor;
	
	/** Indica a área básica */
	private String areaBasica;
	
	/** Indica a área de avaliação */
	private String areaAvaliacao;
	
	/** Indica a justificativa referente a solicitação */
	private String justificativa;
	
	/** Representa uma lista de dados de histórico */
	private List<HistoricoDTO> historico;
	
	public long getIdSolicitacao() {
		return idSolicitacao;
	}

	public void setIdSolicitacao(long idSolicitacao) {
		this.idSolicitacao = idSolicitacao;
	}

	public String getNomeInstituicaoEnsino() {
		return nomeInstituicaoEnsino;
	}

	public void setNomeInstituicaoEnsino(String nomeInstituicaoEnsino) {
		this.nomeInstituicaoEnsino = nomeInstituicaoEnsino;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public Date getDataSolicitacao() {
		return dataSolicitacao;
	}

	public void setDataSolicitacao(Date dataSolicitacao) {
		this.dataSolicitacao = dataSolicitacao;
	}

	public String getNomeSituacao() {
		return nomeSituacao;
	}

	public void setNomeSituacao(String nomeSituacao) {
		this.nomeSituacao = nomeSituacao;
	}

	public String getNomeModalidade() {
		return nomeModalidade;
	}

	public void setNomeModalidade(String nomeModalidade) {
		this.nomeModalidade = nomeModalidade;
	}

	public long getNumSolicitacao() {
		return numSolicitacao;
	}

	public void setNumSolicitacao(long numSolicitacao) {
		this.numSolicitacao = numSolicitacao;
	}

	public long getAnoSolicitacao() {
		return anoSolicitacao;
	}

	public void setAnoSolicitacao(long anoSolicitacao) {
		this.anoSolicitacao = anoSolicitacao;
	}

	public String getCoordenador() {
		return coordenador;
	}

	public void setCoordenador(String coordenador) {
		this.coordenador = coordenador;
	}

	public String getAreaBasica() {
		return areaBasica;
	}

	public void setAreaBasica(String areaBasica) {
		this.areaBasica = areaBasica;
	}

	public String getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(String areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public List<HistoricoDTO> getHistorico() {
		return historico;
	}

	public void setHistorico(List<HistoricoDTO> historico) {
		this.historico = historico;
	}

	public String getProReitor() {
		return proReitor;
	}

	public void setProReitor(String proReitor) {
		this.proReitor = proReitor;
	}

	public String getEmailCoordenador() {
		return emailCoordenador;
	}

	public void setEmailCoordenador(String emailCoordenador) {
		this.emailCoordenador = emailCoordenador;
	}

	public String getTelefoneCoordenador() {
		return telefoneCoordenador;
	}

	public void setTelefoneCoordenador(String telefoneCoordenador) {
		this.telefoneCoordenador = telefoneCoordenador;
	}

	public Long getIdTipoSituacao() {
		return idTipoSituacao;
	}

	public void setIdTipoSituacao(Long idTipoSituacao) {
		this.idTipoSituacao = idTipoSituacao;
	}
	
}
