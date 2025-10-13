package br.gov.capes.eleicao.dominio;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class DadosRelatorioIndicacaoArea {
	
	private String identificador;
	
	private String nomePessoa;
	
	private String codigoPrograma;
	
	private String nomePrograma;
	
	private String siglaIes;
	
	private String nomeIes;
	
	private Long idDocente;
	
	private String categoriaDocente;
	
	private int indicacoes;
	
	private long idEvento;
	
	private long idArea;
	
	private String nomePessoaEleitor;
	
	private String identificadorEleitor;
	
	private String codigoProgramaEleitor;
	
	private String nomeProgramaEleitor;
	
	private String siglaIesEleitor;
	
	private String nomeIesEleitor;
	
	private String sociedade;
	
	private String modalidade;
	
	private String nota;
	
	private String area;
	
	private boolean isCoordPpg;
	
	private boolean isProReitor;
	
	private String municipio;
	
	private String estado;
	
	private String regiao;
	
	private String sexo;
	
	private String email;
	
	public String getPrograma(){
		return "(" + nomePrograma + " - " + codigoPrograma + ")";
	}

	public String getInstituicao(){
		String nomeSigla = "";
		if(!isEmpty(nomeIes))
			nomeSigla += nomeIes;
		if(!isEmpty(siglaIes))
			nomeSigla += " ("+siglaIes+")";
		return nomeSigla;
	}
	
	public String getInstituicaoEleitor(){
		String nomeSigla = "";
		if(!isEmpty(nomeIesEleitor))
			nomeSigla += nomeIesEleitor;
		if(!isEmpty(siglaIesEleitor))
			nomeSigla += " ("+siglaIesEleitor+")";
		return nomeSigla;
	}
	
	public String getDescricaoNomeDocumento(){
		return nomePessoa + " (" + identificador + ") ";
	}
	
	public String getDescricaoNomeDocumentoEleitor(){
		return nomePessoaEleitor + " (" + identificadorEleitor + ") ";
	}

	public String getIdentificador() {
		return identificador;
	}

	public void setIdentificador(String identificador) {
		this.identificador = identificador;
	}

	public String getNomePessoa() {
		return nomePessoa;
	}

	public void setNomePessoa(String nomePessoa) {
		this.nomePessoa = nomePessoa;
	}

	public String getCodigoPrograma() {
		return codigoPrograma;
	}

	public void setCodigoPrograma(String codigoPrograma) {
		this.codigoPrograma = codigoPrograma;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public String getSiglaIes() {
		return siglaIes;
	}

	public void setSiglaIes(String siglaIes) {
		this.siglaIes = siglaIes;
	}

	public String getNomeIes() {
		return nomeIes;
	}

	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}

	public Long getIdDocente() {
		return idDocente;
	}

	public void setIdDocente(Long idDocente) {
		this.idDocente = idDocente;
	}

	public String getCategoriaDocente() {
		return categoriaDocente;
	}

	public void setCategoriaDocente(String categoriaDocente) {
		this.categoriaDocente = categoriaDocente;
	}

	public int getIndicacoes() {
		return indicacoes;
	}

	public void setIndicacoes(int indicacoes) {
		this.indicacoes = indicacoes;
	}
	
	public long getIdEvento() {
		return idEvento;
	}

	public void setIdEvento(long idEvento) {
		this.idEvento = idEvento;
	}

	public long getIdArea() {
		return idArea;
	}

	public void setIdArea(long idArea) {
		this.idArea = idArea;
	}

	public String getNomePessoaEleitor() {
		return nomePessoaEleitor;
	}

	public void setNomePessoaEleitor(String nomePessoaEleitor) {
		this.nomePessoaEleitor = nomePessoaEleitor;
	}

	public String getIdentificadorEleitor() {
		return identificadorEleitor;
	}

	public void setIdentificadorEleitor(String identificadorEleitor) {
		this.identificadorEleitor = identificadorEleitor;
	}

	public String getCodigoProgramaEleitor() {
		return codigoProgramaEleitor;
	}

	public void setCodigoProgramaEleitor(String codigoProgramaEleitor) {
		this.codigoProgramaEleitor = codigoProgramaEleitor;
	}

	public String getNomeProgramaEleitor() {
		return nomeProgramaEleitor;
	}

	public void setNomeProgramaEleitor(String nomeProgramaEleitor) {
		this.nomeProgramaEleitor = nomeProgramaEleitor;
	}

	public String getSiglaIesEleitor() {
		return siglaIesEleitor;
	}

	public void setSiglaIesEleitor(String siglaIesEleitor) {
		this.siglaIesEleitor = siglaIesEleitor;
	}

	public String getNomeIesEleitor() {
		return nomeIesEleitor;
	}

	public void setNomeIesEleitor(String nomeIesEleitor) {
		this.nomeIesEleitor = nomeIesEleitor;
	}

	public String getSociedade() {
		return sociedade;
	}

	public void setSociedade(String sociedade) {
		this.sociedade = sociedade;
	}

	public String getModalidade() {
		return modalidade;
	}

	public void setModalidade(String modalidade) {
		this.modalidade = modalidade;
	}

	public String getNota() {
		return nota;
	}

	public void setNota(String nota) {
		this.nota = nota;
	}

	public String getArea() {
		return area;
	}

	public void setArea(String area) {
		this.area = area;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + idDocente);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof DadosRelatorioIndicacaoArea){
			if(this.getIdDocente() != 0)
				return ((DadosRelatorioIndicacaoArea)obj).getIdDocente() == this.getIdDocente();
		}
		
		return false;
	}

	public boolean isCoordPpg() {
		return isCoordPpg;
	}

	public void setCoordPpg(boolean isCoordPpg) {
		this.isCoordPpg = isCoordPpg;
	}

	public boolean isProReitor() {
		return isProReitor;
	}

	public void setProReitor(boolean isProReitor) {
		this.isProReitor = isProReitor;
	}

	public String getMunicipio() {
		return municipio;
	}

	public void setMunicipio(String municipio) {
		this.municipio = municipio;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public String getRegiao() {
		return regiao;
	}

	public void setRegiao(String regiao) {
		this.regiao = regiao;
	}

	public String getSexo() {
		return sexo;
	}

	public void setSexo(String sexo) {
		this.sexo = sexo;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
}