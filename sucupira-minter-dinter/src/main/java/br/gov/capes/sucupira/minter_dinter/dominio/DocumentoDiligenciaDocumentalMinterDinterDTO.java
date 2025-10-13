package br.gov.capes.sucupira.minter_dinter.dominio;

import java.util.Date;

import javax.persistence.Transient;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.corporativo.dominio.TipoDocumento;

public class DocumentoDiligenciaDocumentalMinterDinterDTO implements EntidadeArquivo {

	public static final long TAMANHO_MAXIMO = 5242880;

	long idDocumento;

	private String justificativa;

	PropostaSituacaoMinterDinter situacao;

	Date dhUltimaAlteracao;
	
	String dsUsuarioUltimaAlteracao;
	
	Arquivo arquivo;
	
	@Transient
	private TipoDocumento tipoDocumento;

	public long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(long idDocumento) {
		this.idDocumento = idDocumento;
	}

	public PropostaSituacaoMinterDinter getSituacao() {
		return situacao;
	}

	public void setSituacao(PropostaSituacaoMinterDinter situacao) {
		this.situacao = situacao;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == null)
			return false;

		if (obj instanceof DocumentoDiligenciaDocumentalMinterDinterDTO)
			return ((DocumentoDiligenciaDocumentalMinterDinterDTO) obj).getIdDocumento() == this.idDocumento &&
					((DocumentoDiligenciaDocumentalMinterDinterDTO) obj).situacao == this.situacao;

		return false;
	}


	@Override
	public Long getLimiteArquivo() {
		return TAMANHO_MAXIMO;
	}

	@Override
	public void setLimiteArquivo(Long limite) {
		
	}

	public TipoDocumento getTipoDocumento() {
		return tipoDocumento;
	}

	public void setTipoDocumento(TipoDocumento tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}

	@Override
	public long getId() {
		return 0;
	}

	@Override
	public void setId(long id) {

	}
}
