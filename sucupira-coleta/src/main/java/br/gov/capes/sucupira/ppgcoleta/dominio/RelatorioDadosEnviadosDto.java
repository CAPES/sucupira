package br.gov.capes.sucupira.ppgcoleta.dominio;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.Date;
import java.util.Map;

public class RelatorioDadosEnviadosDto {

	private long idPrograma;
	
	private String nomePrograma;
	
	private String codigoPrograma;
	
	private String nomeModalidade;
	
	private String nomeAreaAvaliacao;
	
	private String situacao;
	
	private Date dataInicio;
	
	private String nomeInstituicao;
 	
	private String siglaInstituicao;
	
	private String telefoneCoordenador;
	
	private String emailCoordenador;
	
	private String telefonePrograma;
	
	private String emailPrograma;
	
	private Map<Long,Integer> qntEnvios;
	
	private boolean retorno;
	
	private boolean recusa;
	
	private boolean erroProcessamento;

	public long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public String getCodigoPrograma() {
		return codigoPrograma;
	}

	public void setCodigoPrograma(String codigoPrograma) {
		this.codigoPrograma = codigoPrograma;
	}

	public String getNomeModalidade() {
		return nomeModalidade;
	}

	public void setNomeModalidade(String nomeModalidade) {
		this.nomeModalidade = nomeModalidade;
	}

	public String getNomeAreaAvaliacao() {
		return nomeAreaAvaliacao;
	}

	public void setNomeAreaAvaliacao(String nomeAreaAvaliacao) {
		this.nomeAreaAvaliacao = nomeAreaAvaliacao;
	}
	
	public Map<Long, Integer> getQntEnvios() {
		return qntEnvios;
	}

	public void setQntEnvios(Map<Long, Integer> qntEnvios) {
		this.qntEnvios = qntEnvios;
	}

	public boolean isRetorno() {
		return retorno;
	}

	public void setRetorno(boolean retorno) {
		this.retorno = retorno;
	}

	public boolean isRecusa() {
		return recusa;
	}

	public void setRecusa(boolean recusa) {
		this.recusa = recusa;
	}

	public boolean isErroProcessamento() {
		return erroProcessamento;
	}

	public void setErroProcessamento(boolean erroProcessamento) {
		this.erroProcessamento = erroProcessamento;
	}

	public String getSituacao() {
		return situacao;
	}

	public void setSituacao(String situacao) {
		this.situacao = situacao;
	}

	public String getNomeInstituicao() {
		return nomeInstituicao;
	}

	public void setNomeInstituicao(String nomeInstituicao) {
		this.nomeInstituicao = nomeInstituicao;
	}

	public String getSiglaInstituicao() {
		return siglaInstituicao;
	}

	public void setSiglaInstituicao(String siglaInstituicao) {
		this.siglaInstituicao = siglaInstituicao;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public String getTelefoneCoordenador() {
		return telefoneCoordenador;
	}

	public void setTelefoneCoordenador(String telefoneCoordenador) {
		this.telefoneCoordenador = telefoneCoordenador;
	}

	public String getEmailCoordenador() {
		return emailCoordenador;
	}

	public void setEmailCoordenador(String emailCoordenador) {
		this.emailCoordenador = emailCoordenador;
	}

	public String getTelefonePrograma() {
		return telefonePrograma;
	}

	public void setTelefonePrograma(String telefonePrograma) {
		this.telefonePrograma = telefonePrograma;
	}

	public String getEmailPrograma() {
		return emailPrograma;
	}

	public void setEmailPrograma(String emailPrograma) {
		this.emailPrograma = emailPrograma;
	}

	public String getNomeSiglaInstituicao(){
		String nomeSigla = "";
		if(!isEmpty(nomeInstituicao))
			nomeSigla += nomeInstituicao;
		if(!isEmpty(siglaInstituicao))
			nomeSigla += " ("+siglaInstituicao+")";
		return nomeSigla;
	}
	
	public String getNomeCodigoPrograma(){
		String nomeCodigo = "";
		if(!isEmpty(nomePrograma))
			nomeCodigo += nomePrograma;
		if(!isEmpty(codigoPrograma))
			nomeCodigo += " ("+codigoPrograma+")";
		return nomeCodigo;
	}
	
	@Override
	public String toString() {
		return nomePrograma + " ("+codigoPrograma+") - "+nomeModalidade+" - "+nomeAreaAvaliacao;
	}
	
	@Override
	public boolean equals(Object obj) {
		
		if (obj == null)
			return false;
		
		if (!(obj instanceof RelatorioDadosEnviadosDto))
			return false;
		
		if (((RelatorioDadosEnviadosDto) obj).idPrograma == 0)
			return false;
		
		return (((RelatorioDadosEnviadosDto) obj).idPrograma == this.idPrograma);
	}
}
