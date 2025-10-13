package br.gov.capes.sucupira.publico.dw.dominio;


@EntidadeRelatorio(nome="Nota")
public class DwConceito extends DWDObjeto {
	
	private Long idConceitoPrograma;
	
	@CampoRelatorio(nome="Nota")
	private String codigoConceitoPrograma;

	public Long getIdConceitoPrograma() {
		return idConceitoPrograma;
	}

	public void setIdConceitoPrograma(Long idConceitoPrograma) {
		this.idConceitoPrograma = idConceitoPrograma;
	}

	public String getCodigoConceitoPrograma() {
		return codigoConceitoPrograma;
	}

	public void setCodigoConceitoPrograma(String codigoConceitoPrograma) {
		this.codigoConceitoPrograma = codigoConceitoPrograma;
	}

	@Override
	public Object getChave() {
		return codigoConceitoPrograma;
	}

}
