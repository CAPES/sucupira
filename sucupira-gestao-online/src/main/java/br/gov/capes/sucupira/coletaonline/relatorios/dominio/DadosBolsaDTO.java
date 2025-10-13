package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.util.List;
import java.util.Objects;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.scpb.webservice.DadosBolsa;

public class DadosBolsaDTO implements Comparable {
	
	private String nomeDiscente;
	private String identificadorRegistrado;
	private String tpIdentificadorRegistrado;
	private String situacaoDiscente;
	private GrauAcademico grauAcademicoDiscente;
	private String instituicaoEnsino;

	/** Bolsas CAPES **/
	private List<BolsaSacDTO> bolsasSacDTO;
	private List<BolsaSacLegadoDTO> bolsasSacLegadoDTO;
	private List<BolsaExteriorLegadoDTO> bolsasExteriorLegadoDTO;
	private List<BolsaSgbCapesDTO> bolsasSgbCapesDTO;
	private List<BolsaScbaDTO> bolsasScbaDTO;
	
	/** Bolsas Declaratórias **/
	private List<BolsaDeclaratoriaDTO> bolsasDeclaratoriaDTO;
	
	/** Bolsas de outras agências de fomento **/
	private List<BolsaSgbFndeDTO> bolsasSgbFndeDTO;
	private List<BolsaCnpqDTO> bolsasCnpqDTO;

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o instanceof DadosBolsa) return identificadorRegistrado.equals(((DadosBolsa) o).getIdentificadorDeReferencia());
		if (!(o instanceof DadosBolsaDTO)) return false;
		DadosBolsaDTO that = (DadosBolsaDTO) o;
		return Objects.equals(identificadorRegistrado, that.identificadorRegistrado);
	}

	@Override
	public int hashCode() {
		return Objects.hash(identificadorRegistrado);
	}

	@Override
	public int compareTo(Object o) {
	    if( ValidatorUtil.isNotEmpty(this.getNomeDiscente()) && ValidatorUtil.isNotEmpty(((DadosBolsaDTO) o).getNomeDiscente()) ) {
            return this.getNomeDiscente().compareTo(((DadosBolsaDTO) o).getNomeDiscente());
        } else {
	        return 0;
        }
	}

	public String getNomeDiscente() {
		return nomeDiscente;
	}
	public void setNomeDiscente(String nomeDiscente) {
		this.nomeDiscente = nomeDiscente;
	}
	public String getIdentificadorRegistrado() {
		return identificadorRegistrado;
	}
	public void setIdentificadorRegistrado(String identificadorRegistrado) {
		this.identificadorRegistrado = identificadorRegistrado;
	}
	public String getTpIdentificadorRegistrado() {
		return tpIdentificadorRegistrado;
	}
	public void setTpIdentificadorRegistrado(String tpIdentificadorRegistrado) {
		this.tpIdentificadorRegistrado = tpIdentificadorRegistrado;
	}
	public List<BolsaSacDTO> getBolsasSacDTO() {
		return bolsasSacDTO;
	}
	public void setBolsasSacDTO(List<BolsaSacDTO> bolsasSacDTO) {
		this.bolsasSacDTO = bolsasSacDTO;
	}
	public List<BolsaSacLegadoDTO> getBolsasSacLegadoDTO() {
		return bolsasSacLegadoDTO;
	}
	public void setBolsasSacLegadoDTO(List<BolsaSacLegadoDTO> bolsasSacLegadoDTO) {
		this.bolsasSacLegadoDTO = bolsasSacLegadoDTO;
	}
	public List<BolsaExteriorLegadoDTO> getBolsasExteriorLegadoDTO() {
		return bolsasExteriorLegadoDTO;
	}
	public void setBolsasExteriorLegadoDTO(List<BolsaExteriorLegadoDTO> bolsasExteriorLegadoDTO) {
		this.bolsasExteriorLegadoDTO = bolsasExteriorLegadoDTO;
	}
	public List<BolsaSgbCapesDTO> getBolsasSgbCapesDTO() {
		return bolsasSgbCapesDTO;
	}
	public void setBolsasSgbCapesDTO(List<BolsaSgbCapesDTO> bolsasSgbCapesDTO) {
		this.bolsasSgbCapesDTO = bolsasSgbCapesDTO;
	}
	public List<BolsaScbaDTO> getBolsasScbaDTO() {
		return bolsasScbaDTO;
	}
	public void setBolsasScbaDTO(List<BolsaScbaDTO> bolsasScbaDTO) {
		this.bolsasScbaDTO = bolsasScbaDTO;
	}
	public List<BolsaSgbFndeDTO> getBolsasSgbFndeDTO() {
		return bolsasSgbFndeDTO;
	}
	public void setBolsasSgbFndeDTO(List<BolsaSgbFndeDTO> bolsasSgbFndeDTO) {
		this.bolsasSgbFndeDTO = bolsasSgbFndeDTO;
	}
	public List<BolsaCnpqDTO> getBolsasCnpqDTO() {
		return bolsasCnpqDTO;
	}
	public void setBolsasCnpqDTO(List<BolsaCnpqDTO> bolsasCnpqDTO) {
		this.bolsasCnpqDTO = bolsasCnpqDTO;
	}
	public List<BolsaDeclaratoriaDTO> getBolsasDeclaratoriaDTO() {
		return bolsasDeclaratoriaDTO;
	}
	public void setBolsasDeclaratoriaDTO(List<BolsaDeclaratoriaDTO> bolsasDeclaratoriaDTO) {
		this.bolsasDeclaratoriaDTO = bolsasDeclaratoriaDTO;
	}
	public String getSituacaoDiscente() {
		return situacaoDiscente;
	}
	public void setSituacaoDiscente(String situacaoDiscente) {
		this.situacaoDiscente = situacaoDiscente;
	}
	public GrauAcademico getGrauAcademicoDiscente() {
		return grauAcademicoDiscente;
	}
	public void setGrauAcademicoDiscente(GrauAcademico grauAcademicoDiscente) {
		this.grauAcademicoDiscente = grauAcademicoDiscente;
	}
	public String getInstituicaoEnsino() {
		return instituicaoEnsino;
	}
	public void setInstituicaoEnsino(String instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}
}