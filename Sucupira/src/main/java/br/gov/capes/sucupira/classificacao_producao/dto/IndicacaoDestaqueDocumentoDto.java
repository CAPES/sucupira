package br.gov.capes.sucupira.classificacao_producao.dto;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dominio.IDto;
import br.gov.capes.sucupira.classificacao_producao.dominio.AbstractIndicacaoDestaqueDocumento;
import br.gov.capes.sucupira.classificacao_producao.dominio.AbstractIndicacaoDestaqueProducao;

public class IndicacaoDestaqueDocumentoDto<T extends AbstractIndicacaoDestaqueProducao> implements IDto<AbstractIndicacaoDestaqueDocumento<T>> {

	private long id;
	
	private long indicacaoDestaqueId;
	
	private String nomeDocumento;
	
	private Long idDocumento;
	
	private Arquivo arquivo;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIndicacaoDestaqueId() {
		return indicacaoDestaqueId;
	}

	public void setIndicacaoDestaqueId(long indicacaoDestaqueId) {
		this.indicacaoDestaqueId = indicacaoDestaqueId;
	}

	public String getNomeDocumento() {
		return nomeDocumento;
	}

	public void setNomeDocumento(String nomeDocumento) {
		this.nomeDocumento = nomeDocumento;
	}

	public Long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(Long idDocumento) {
		this.idDocumento = idDocumento;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	@Override
	public AbstractIndicacaoDestaqueDocumento<T> dtoToDominio() {
		return null;
	}

	@Override
	public void dominioToDto(AbstractIndicacaoDestaqueDocumento<T> entidade) {

		this.id = entidade.getId();
		this.indicacaoDestaqueId = entidade.getIndicacaoDestaqueProducao().getId();
		this.nomeDocumento = entidade.getNomeDocumento();
		this.idDocumento = entidade.getIdDocumento();
	}

}
