package br.gov.capes.davi.modelo;

import java.util.Date;
import java.util.Objects;

public class BaseConhecimentoModeloTipoAnalise implements ModeloDaviAnalisador {

	private Long id;
	
	private BaseConhecimento baseConhecimento;
	
	private ModeloTipoAnalise modeloTipoAnalise;
	
	private Date dataUltimaAlteracao;
	
	private String usuarioUltimaAlteracao;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public BaseConhecimento getBaseConhecimento() {
		return baseConhecimento;
	}

	public void setBaseConhecimento(BaseConhecimento baseConhecimento) {
		this.baseConhecimento = baseConhecimento;
	}

	public ModeloTipoAnalise getModeloTipoAnalise() {
		return modeloTipoAnalise;
	}

	public void setModeloTipoAnalise(ModeloTipoAnalise modeloTipoAnalise) {
		this.modeloTipoAnalise = modeloTipoAnalise;
	}

	public Date getDataUltimaAlteracao() {
		return dataUltimaAlteracao;
	}

	public void setDataUltimaAlteracao(Date dataUltimaAlteracao) {
		this.dataUltimaAlteracao = dataUltimaAlteracao;
	}

	public String getUsuarioUltimaAlteracao() {
		return usuarioUltimaAlteracao;
	}

	public void setUsuarioUltimaAlteracao(String usuarioUltimaAlteracao) {
		this.usuarioUltimaAlteracao = usuarioUltimaAlteracao;
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		BaseConhecimentoModeloTipoAnalise other = (BaseConhecimentoModeloTipoAnalise) obj;
		return Objects.equals(id, other.id);
	}


}
