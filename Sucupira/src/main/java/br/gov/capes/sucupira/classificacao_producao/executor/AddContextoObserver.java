package br.gov.capes.sucupira.classificacao_producao.executor;

import java.util.List;

import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;

public class AddContextoObserver {

	private List<AddContexto> allContexto;
	
	private boolean cargaContextoFinalizada;

	public List<AddContexto> getAllContexto() {
		return allContexto;
	}

	public void setAllContexto(List<AddContexto> allContexto) {
		this.allContexto = allContexto;
	}

	public boolean isCargaContextoFinalizada() {
		return cargaContextoFinalizada;
	}

	public void setCargaContextoFinalizada(boolean cargaContextoFinalizada) {
		this.cargaContextoFinalizada = cargaContextoFinalizada;
	}
	
}
