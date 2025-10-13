package br.gov.capes.sucupira.lattes.dominio;

import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;

public class RelacionamentoPessoaDto {
	
	private long id;
	
	private TipoRelacionamentoPessoa tipoRelacionamento;
	
	private PapelPessoa subPapel;
	
	private String categoria;
	
	public boolean isDiscente(){
		return tipoRelacionamento != null &&  tipoRelacionamento.getId() == TipoRelacionamentoPessoa.TIPO_DISCENCIA;
	}

    public boolean isEgresso(){
        return tipoRelacionamento != null &&  tipoRelacionamento.getId() == TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO;
    }

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public TipoRelacionamentoPessoa getTipoRelacionamento() {
		return tipoRelacionamento;
	}

	public void setTipoRelacionamento(TipoRelacionamentoPessoa tipoRelacionamento) {
		this.tipoRelacionamento = tipoRelacionamento;
	}

	public PapelPessoa getSubPapel() {
		return subPapel;
	}

	public void setSubPapel(PapelPessoa subPapel) {
		this.subPapel = subPapel;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}
	
	public RelacionamentoPessoa dtoToDominio() {
		RelacionamentoPessoa rel = new RelacionamentoPessoa();
		rel.setId(getId());
		rel.setTipoRelacionamento(getTipoRelacionamento());
		rel.setSubPapel(getSubPapel());

		return rel;
	}
	
	public static RelacionamentoPessoaDto dominioToDto(RelacionamentoPessoa rel) {
		RelacionamentoPessoaDto dto = new RelacionamentoPessoaDto();
		dto.setId(rel.getId());
		dto.setTipoRelacionamento(rel.getTipoRelacionamento());
		dto.setSubPapel(rel.getSubPapel());

		return dto;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((categoria == null) ? 0 : categoria.hashCode());
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		RelacionamentoPessoaDto other = (RelacionamentoPessoaDto) obj;
		if (categoria == null) {
			if (other.categoria != null)
				return false;
		} else if (!categoria.equals(other.categoria))
			return false;
		if (id != other.id)
			return false;
		return true;
	}
	
}
