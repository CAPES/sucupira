package br.gov.capes.sucupira.minter_dinter.dominio;

import java.util.List;

public class RelatorioGeralProjetoDTO {
	
	long numero;
	
	long ano;
	
	String codigoPrograma;
	
	String nomePrograma;
	
	String tipoProjeto;
	
	String areaAvaliacao;
	
	String areaConhecimento;
	
	String grandeArea;
	
	String modalidade;
	
	List<CursoRelatorioGeralProjetoDTO> cursos;
	
	PessoaRelatorioGeralProjetoDTO coordenadorPromotora;
	
	PessoaRelatorioGeralProjetoDTO coordenadorReceptora;
	
	InstituicaoRelatorioGeralProjetoDTO iesPromotora;
	
	InstituicaoRelatorioGeralProjetoDTO iesReceptora;
	
	List<String> instituicoesAssociadas;
	
	String situacao;
	
	String situcaoFicha;
	
	String aprovadoMestradoAvaliacao;
	
	String aprovadoDoutoradoAvaliacao;
	
	String dataAvaliacaoArea;
	
	String dataPublicacaoAvaliacao;
	
	String solicitouReconsideracao;
	
	String aprovadoMestradoReconsideracao;
	
	String aprovadoDoutoradoReconsideracao;

	String dataReconsideracaoArea;
	
	String dataPublicacaoReconsideracao;
	
	String solicitouDiligencia;
	
	String situacaoDiligencia;

	public long getNumero() {
		return numero;
	}

	public void setNumero(long numero) {
		this.numero = numero;
	}

	public long getAno() {
		return ano;
	}

	public void setAno(long ano) {
		this.ano = ano;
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

	public String getTipoProjeto() {
		return tipoProjeto;
	}

	public void setTipoProjeto(String tipoProjeto) {
		this.tipoProjeto = tipoProjeto;
	}

	public String getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(String areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public String getAreaConhecimento() {
		return areaConhecimento;
	}

	public void setAreaConhecimento(String areaConhecimento) {
		this.areaConhecimento = areaConhecimento;
	}

	public String getGrandeArea() {
		return grandeArea;
	}

	public void setGrandeArea(String grandeArea) {
		this.grandeArea = grandeArea;
	}

	public String getModalidade() {
		return modalidade;
	}

	public void setModalidade(String modalidade) {
		this.modalidade = modalidade;
	}

	public List<CursoRelatorioGeralProjetoDTO> getCursos() {
		return cursos;
	}

	public void setCursos(List<CursoRelatorioGeralProjetoDTO> cursos) {
		this.cursos = cursos;
	}

	public PessoaRelatorioGeralProjetoDTO getCoordenadorPromotora() {
		return coordenadorPromotora;
	}

	public void setCoordenadorPromotora(
			PessoaRelatorioGeralProjetoDTO coordenadorPromotora) {
		this.coordenadorPromotora = coordenadorPromotora;
	}

	public PessoaRelatorioGeralProjetoDTO getCoordenadorReceptora() {
		return coordenadorReceptora;
	}

	public void setCoordenadorReceptora(
			PessoaRelatorioGeralProjetoDTO coordenadorReceptora) {
		this.coordenadorReceptora = coordenadorReceptora;
	}

	public InstituicaoRelatorioGeralProjetoDTO getIesPromotora() {
		return iesPromotora;
	}

	public void setIesPromotora(InstituicaoRelatorioGeralProjetoDTO iesPromotora) {
		this.iesPromotora = iesPromotora;
	}

	public InstituicaoRelatorioGeralProjetoDTO getIesReceptora() {
		return iesReceptora;
	}

	public void setIesReceptora(InstituicaoRelatorioGeralProjetoDTO iesReceptora) {
		this.iesReceptora = iesReceptora;
	}

	public List<String> getInstituicoesAssociadas() {
		return instituicoesAssociadas;
	}

	public void setInstituicoesAssociadas(List<String> instituicoesAssociadas) {
		this.instituicoesAssociadas = instituicoesAssociadas;
	}

	public String getSituacao() {
		return situacao;
	}

	public void setSituacao(String situacao) {
		this.situacao = situacao;
	}

	public String getSitucaoFicha() {
		return situcaoFicha;
	}

	public void setSitucaoFicha(String situcaoFicha) {
		this.situcaoFicha = situcaoFicha;
	}

	public String getAprovadoMestradoAvaliacao() {
		return aprovadoMestradoAvaliacao;
	}

	public void setAprovadoMestradoAvaliacao(String aprovadoMestradoAvaliacao) {
		this.aprovadoMestradoAvaliacao = aprovadoMestradoAvaliacao;
	}

	public String getAprovadoDoutoradoAvaliacao() {
		return aprovadoDoutoradoAvaliacao;
	}

	public void setAprovadoDoutoradoAvaliacao(String aprovadoDoutoradoAvaliacao) {
		this.aprovadoDoutoradoAvaliacao = aprovadoDoutoradoAvaliacao;
	}

	public String getDataAvaliacaoArea() {
		return dataAvaliacaoArea;
	}

	public void setDataAvaliacaoArea(String dataAvaliacaoArea) {
		this.dataAvaliacaoArea = dataAvaliacaoArea;
	}

	public String getDataPublicacaoAvaliacao() {
		return dataPublicacaoAvaliacao;
	}

	public void setDataPublicacaoAvaliacao(String dataPublicacaoAvaliacao) {
		this.dataPublicacaoAvaliacao = dataPublicacaoAvaliacao;
	}

	public String getSolicitouReconsideracao() {
		return solicitouReconsideracao;
	}

	public void setSolicitouReconsideracao(String solicitouReconsideracao) {
		this.solicitouReconsideracao = solicitouReconsideracao;
	}

	public String getAprovadoMestradoReconsideracao() {
		return aprovadoMestradoReconsideracao;
	}

	public void setAprovadoMestradoReconsideracao(
			String aprovadoMestradoReconsideracao) {
		this.aprovadoMestradoReconsideracao = aprovadoMestradoReconsideracao;
	}

	public String getAprovadoDoutoradoReconsideracao() {
		return aprovadoDoutoradoReconsideracao;
	}

	public void setAprovadoDoutoradoReconsideracao(
			String aprovadoDoutoradoReconsideracao) {
		this.aprovadoDoutoradoReconsideracao = aprovadoDoutoradoReconsideracao;
	}

	public String getDataReconsideracaoArea() {
		return dataReconsideracaoArea;
	}

	public void setDataReconsideracaoArea(String dataReconsideracaoArea) {
		this.dataReconsideracaoArea = dataReconsideracaoArea;
	}

	public String getDataPublicacaoReconsideracao() {
		return dataPublicacaoReconsideracao;
	}

	public void setDataPublicacaoReconsideracao(String dataPublicacaoReconsideracao) {
		this.dataPublicacaoReconsideracao = dataPublicacaoReconsideracao;
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == null)
			return false;
		
		if (obj instanceof RelatorioGeralProjetoDTO)
			return ((RelatorioGeralProjetoDTO) obj).numero == this.numero && ((RelatorioGeralProjetoDTO) obj).ano == this.ano;
		
		return false;
	}

	public String getSolicitouDiligencia() {
		return solicitouDiligencia;
	}

	public void setSolicitouDiligencia(String solicitouDiligencia) {
		this.solicitouDiligencia = solicitouDiligencia;
	}

	public String getSituacaoDiligencia() {
		return situacaoDiligencia;
	}

	public void setSituacaoDiligencia(String situacaoDiligencia) {
		this.situacaoDiligencia = situacaoDiligencia;
	}
	
}
