package br.gov.capes.davi.dto;

import javax.ws.rs.FormParam;
import javax.ws.rs.core.MediaType;

import org.jboss.resteasy.annotations.providers.multipart.PartType;

public class SolicitacaoAnaliseArquivoDto {
	@FormParam("arquivo")
	@PartType(MediaType.APPLICATION_OCTET_STREAM)
	private byte[] arquivo;

	@FormParam("solicitacao")
	@PartType(MediaType.APPLICATION_JSON)
	private SolicitacaoAnaliseFichaDTO solicitacao;
	
	public SolicitacaoAnaliseArquivoDto() {}
	
	public void setArquivo(byte[] arquivo) {
		this.arquivo = arquivo;
	}
	
	public byte[] getArquivo() {
		return arquivo;
	}
	
	public void setSolicitacao(SolicitacaoAnaliseFichaDTO solicitacao) {
		this.solicitacao = solicitacao;
	}
	
	public SolicitacaoAnaliseFichaDTO getSolicitacao() {
		return solicitacao;
	}
}