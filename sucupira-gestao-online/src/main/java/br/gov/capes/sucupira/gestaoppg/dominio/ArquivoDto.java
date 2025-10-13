package br.gov.capes.sucupira.gestaoppg.dominio;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;

public class ArquivoDto implements EntidadeArquivo {
	
	private Arquivo arquivo;
	
	private String nomePessoa;

	private long idPessoa;
	
	private long idTipoDoc;

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	public String getNomePessoa() {
		return nomePessoa;
	}

	public void setNomePessoa(String nomePessoa) {
		this.nomePessoa = nomePessoa;
	}

	public long getIdPessoa() {
		return idPessoa;
	}

	public void setIdPessoa(long idPessoa) {
		this.idPessoa = idPessoa;
	}

	public long getIdTipoDoc() {
		return idTipoDoc;
	}

	public void setIdTipoDoc(long idTipoDoc) {
		this.idTipoDoc = idTipoDoc;
	}

	@Override
	public long getId() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public void setId(long id) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public long getIdDocumento() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public Long getLimiteArquivo() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setLimiteArquivo(Long limite) {
		// TODO Auto-generated method stub
		
	}
	

}
