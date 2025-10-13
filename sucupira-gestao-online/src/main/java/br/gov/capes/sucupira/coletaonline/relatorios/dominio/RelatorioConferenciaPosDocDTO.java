package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.util.List;

import br.gov.capes.sucupira.coletaonline.dominio.PosDocVinculo;

public class RelatorioConferenciaPosDocDTO implements Comparable<RelatorioConferenciaPosDocDTO> {
	
	private Long idProg;
	private String cdProg;
	private String nmProg;
	private String nmAreaAvaliacao;
	private String sgIes;
	private String nmIes;
	public Long idPosDoc;
	public Long idPessoa;
	private String nmPosDoc;
	private String tpDocumento;
	private String nrDocumento;
	private String dtNascimento;
	private String gereno;
	private String nmPais;
	private String nacionalidade;
	private String orcid;
	private String abreviatura;
	private String email;
	private String sgIesPosDoc;
	private String nmIesPosDoc;
	private List<PosDocVinculo> vinculos;
	private String sgIesOrigem;
	private String nmIesOrigem;
	private String nivelTitulacao;
	private Long anoTitulacao;
	private String areaTitulacao;
	private String sgIesTitulacao;
	private String nmIesTitulacao;
	private String paisTitulacao;
	
	
	
	public RelatorioConferenciaPosDocDTO(Long idProg, String cdProg, String nmProg, String nmAreaAvaliacao,
			String sgIes, String nmIes, Long idPosDoc, Long idPessoa, String nmPosDoc, String tpDocumento, String nrDocumento, String dtNascimento,
			String gereno, String nmPais, String nacionalidade, String orcid, String abreviatura, String email,
			String sgIesPosDoc, String nmIesPosDoc, List<PosDocVinculo> vinculos, String sgIesOrigem,
			String nmIesOrigem, String nivelTitulacao, Long anoTitulacao, String areaTitulacao, String sgIesTitulacao,
			String nmIesTitulacao, String paisTitulacao) {
		super();
		this.idProg = idProg;
		this.cdProg = cdProg;
		this.nmProg = nmProg;
		this.nmAreaAvaliacao = nmAreaAvaliacao;
		this.sgIes = sgIes;
		this.nmIes = nmIes;
		this.idPosDoc = idPosDoc;
		this.idPessoa = idPessoa;
		this.nmPosDoc = nmPosDoc;
		this.tpDocumento = tpDocumento;
		this.nrDocumento = nrDocumento;
		this.dtNascimento = dtNascimento;
		this.gereno = gereno;
		this.nmPais = nmPais;
		this.nacionalidade = nacionalidade;
		this.orcid = orcid;
		this.abreviatura = abreviatura;
		this.email = email;
		this.sgIesPosDoc = sgIesPosDoc;
		this.nmIesPosDoc = nmIesPosDoc;
		this.vinculos = vinculos;
		this.sgIesOrigem = sgIesOrigem;
		this.nmIesOrigem = nmIesOrigem;
		this.nivelTitulacao = nivelTitulacao;
		this.anoTitulacao = anoTitulacao;
		this.areaTitulacao = areaTitulacao;
		this.sgIesTitulacao = sgIesTitulacao;
		this.nmIesTitulacao = nmIesTitulacao;
		this.paisTitulacao = paisTitulacao;
	}
	public Long getIdProg() {
		return idProg;
	}
	public void setIdProg(Long idProg) {
		this.idProg = idProg;
	}
	public String getCdProg() {
		return cdProg;
	}
	public void setCdProg(String cdProg) {
		this.cdProg = cdProg;
	}
	public String getNmProg() {
		return nmProg;
	}
	public void setNmProg(String nmProg) {
		this.nmProg = nmProg;
	}
	public String getNmAreaAvaliacao() {
		return nmAreaAvaliacao;
	}
	public void setNmAreaAvaliacao(String nmAreaAvaliacao) {
		this.nmAreaAvaliacao = nmAreaAvaliacao;
	}
	public String getSgIes() {
		return sgIes;
	}
	public void setSgIes(String sgIes) {
		this.sgIes = sgIes;
	}
	public String getNmIes() {
		return nmIes;
	}
	public void setNmIes(String nmIes) {
		this.nmIes = nmIes;
	}
	public Long getIdPosDoc() {
		return idPosDoc;
	}
	public void setIdPosDoc(Long idPosDoc) {
		this.idPosDoc = idPosDoc;
	}
	public Long getIdPessoa() {
		return idPessoa;
	}
	public void setIdPessoa(Long idPessoa) {
		this.idPessoa = idPessoa;
	}
	public String getNmPosDoc() {
		return nmPosDoc;
	}
	public void setNmPosDoc(String nmPosDoc) {
		this.nmPosDoc = nmPosDoc;
	}
	public String getTpDocumento() {
		return tpDocumento;
	}
	public void setTpDocumento(String tpDocumento) {
		this.tpDocumento = tpDocumento;
	}
	public String getNrDocumento() {
		return nrDocumento;
	}
	public void setNrDocumento(String nrDocumento) {
		this.nrDocumento = nrDocumento;
	}
	public String getDtNascimento() {
		return dtNascimento;
	}
	public void setDtNascimento(String dtNascimento) {
		this.dtNascimento = dtNascimento;
	}
	public String getGereno() {
		return gereno;
	}
	public void setGereno(String gereno) {
		this.gereno = gereno;
	}
	public String getNmPais() {
		return nmPais;
	}
	public void setNmPais(String nmPais) {
		this.nmPais = nmPais;
	}
	public String getNacionalidade() {
		return nacionalidade;
	}
	public void setNacionalidade(String nacionalidade) {
		this.nacionalidade = nacionalidade;
	}
	public String getOrcid() {
		return orcid;
	}
	public void setOrcid(String orcid) {
		this.orcid = orcid;
	}
	public String getAbreviatura() {
		return abreviatura;
	}
	public void setAbreviatura(String abreviatura) {
		this.abreviatura = abreviatura;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getSgIesPosDoc() {
		return sgIesPosDoc;
	}
	public void setSgIesPosDoc(String sgIesPosDoc) {
		this.sgIesPosDoc = sgIesPosDoc;
	}
	public String getNmIesPosDoc() {
		return nmIesPosDoc;
	}
	public void setNmIesPosDoc(String nmIesPosDoc) {
		this.nmIesPosDoc = nmIesPosDoc;
	}
	public List<PosDocVinculo> getVinculos() {
		return vinculos;
	}
	public void setVinculos(List<PosDocVinculo> vinculos) {
		this.vinculos = vinculos;
	}
	public String getSgIesOrigem() {
		return sgIesOrigem;
	}
	public void setSgIesOrigem(String sgIesOrigem) {
		this.sgIesOrigem = sgIesOrigem;
	}
	public String getNmIesOrigem() {
		return nmIesOrigem;
	}
	public void setNmIesOrigem(String nmIesOrigem) {
		this.nmIesOrigem = nmIesOrigem;
	}
	public String getNivelTitulacao() {
		return nivelTitulacao;
	}
	public void setNivelTitulacao(String nivelTitulacao) {
		this.nivelTitulacao = nivelTitulacao;
	}
	public Long getAnoTitulacao() {
		return anoTitulacao;
	}
	public void setAnoTitulacao(Long anoTitulacao) {
		this.anoTitulacao = anoTitulacao;
	}
	public String getAreaTitulacao() {
		return areaTitulacao;
	}
	public void setAreaTitulacao(String areaTitulacao) {
		this.areaTitulacao = areaTitulacao;
	}
	public String getSgIesTitulacao() {
		return sgIesTitulacao;
	}
	public void setSgIesTitulacao(String sgIesTitulacao) {
		this.sgIesTitulacao = sgIesTitulacao;
	}
	public String getNmIesTitulacao() {
		return nmIesTitulacao;
	}
	public void setNmIesTitulacao(String nmIesTitulacao) {
		this.nmIesTitulacao = nmIesTitulacao;
	}
	public String getPaisTitulacao() {
		return paisTitulacao;
	}
	public void setPaisTitulacao(String paisTitulacao) {
		this.paisTitulacao = paisTitulacao;
	}
	@Override
	public int compareTo(RelatorioConferenciaPosDocDTO o) {
		if (o != null) {
			int cNomeIes = this.getNmIes().compareTo(o.getNmIes());
			if (cNomeIes != 0) {
				return cNomeIes;
			} else {
				int cNomePrograma = this.getNmProg().compareTo(o.getNmProg());
				if (cNomePrograma != 0) {
					return cNomePrograma;
				} else {
					return this.getNmPosDoc().compareTo(o.getNmPosDoc());
				}
			}
		}
		return 0;
	}
	
}
