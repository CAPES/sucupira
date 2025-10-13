package br.gov.capes.sucupira.ppgcoleta.dominio;

import br.gov.capes.arq.arquivos.dominio.Arquivo;

public class DadosIndicacaoDestaqueDto {
	
	private long idAddProducao;
	
	private String justificativa;
	
	private long idDocumento;
	
	private String nomeDocumento;
	
	private Arquivo arquivo;

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(long idDocumento) {
		this.idDocumento = idDocumento;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	public String getNomeDocumento() {
		return nomeDocumento;
	}

	public void setNomeDocumento(String nomeDocumento) {
		this.nomeDocumento = nomeDocumento;
	}

	public long getIdAddProducao() {
		return idAddProducao;
	}

	public void setIdAddProducao(long idAddProducao) {
		this.idAddProducao = idAddProducao;
	}
	
}
