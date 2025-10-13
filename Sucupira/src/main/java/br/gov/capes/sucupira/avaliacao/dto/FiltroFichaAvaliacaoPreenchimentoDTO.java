package br.gov.capes.sucupira.avaliacao.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import br.gov.capes.arq.jsf.PaginacaoListagem;

public class FiltroFichaAvaliacaoPreenchimentoDTO implements Serializable {

	private static final long serialVersionUID = 6049983812361847389L;

	private List<Long> idIes;
	private String nomePrograma; 
	private Long idModalidade; 
	private List<Long> idsArea; 
	private List<Long> idsAreaSubmissao; 
	private Long idTipo; 
	private Long idPeriodo; 
	private Long idEtapa; 
	private Long idPessoaCoord; 
	private Boolean disponivel; 
	private Boolean publicados; 
	private List<Long> idsSituacaoPreenchimento; 
	private List<Long> idsSituacaoAvaliacao; 
	private long idConsultor;
	private boolean trazerNaoPreenchidas;
	private boolean considerarPeriodo; 
	private long numProposta;
	private long anoProposta; 
	private PaginacaoListagem paginacao;
	private boolean trazerFichaEmUsoPeloCtc;
	private List<Long> idsSituacaoProposta;
	private Boolean suspensa; 
	
	public List<Long> getIdIes() {
		return idIes;
	}

	public void setIdIes(List<Long> idIes) {
		this.idIes = idIes;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public Long getIdModalidade() {
		return idModalidade;
	}

	public void setIdModalidade(Long idModalidade) {
		this.idModalidade = idModalidade;
	}

	public List<Long> getIdsArea() {
		if (idsArea == null) {
			idsArea = new ArrayList<Long>();
		}
		return idsArea;
	}

	public void setIdsArea(List<Long> idsArea) {
		this.idsArea = idsArea;
	}

	public List<Long> getIdsAreaSubmissao() {
		if (idsAreaSubmissao == null) {
			idsAreaSubmissao = new ArrayList<Long>();
		}
		return idsAreaSubmissao;
	}

	public void setIdsAreaSubmissao(List<Long> idsAreaSubmissao) {
		this.idsAreaSubmissao = idsAreaSubmissao;
	}

	public Long getIdTipo() {
		return idTipo;
	}

	public void setIdTipo(Long idTipo) {
		this.idTipo = idTipo;
	}

	public Long getIdPeriodo() {
		return idPeriodo;
	}

	public void setIdPeriodo(Long idPeriodo) {
		this.idPeriodo = idPeriodo;
	}

	public Long getIdEtapa() {
		return idEtapa;
	}

	public void setIdEtapa(Long idEtapa) {
		this.idEtapa = idEtapa;
	}

	public Long getIdPessoaCoord() {
		return idPessoaCoord;
	}

	public void setIdPessoaCoord(Long idPessoaCoord) {
		this.idPessoaCoord = idPessoaCoord;
	}

	public Boolean getDisponivel() {
		return disponivel;
	}

	public void setDisponivel(Boolean disponivel) {
		this.disponivel = disponivel;
	}

	public Boolean getPublicados() {
		return publicados;
	}

	public void setPublicados(Boolean publicados) {
		this.publicados = publicados;
	}

	public List<Long> getIdsSituacaoPreenchimento() {
		if (idsSituacaoPreenchimento == null) {
			idsSituacaoPreenchimento = new ArrayList<Long>();
		}
		return idsSituacaoPreenchimento;
	}

	public void setIdsSituacaoPreenchimento(List<Long> idsSituacaoPreenchimento) {
		this.idsSituacaoPreenchimento = idsSituacaoPreenchimento;
	}

	public List<Long> getIdsSituacaoAvaliacao() {
		if (idsSituacaoAvaliacao == null) {
			idsSituacaoAvaliacao = new ArrayList<Long>();
		}
		return idsSituacaoAvaliacao;
	}

	public void setIdsSituacaoAvaliacao(List<Long> idsSituacaoAvaliacao) {
		this.idsSituacaoAvaliacao = idsSituacaoAvaliacao;
	}

	public long getIdConsultor() {
		return idConsultor;
	}

	public void setIdConsultor(long idConsultor) {
		this.idConsultor = idConsultor;
	}

	public boolean isTrazerNaoPreenchidas() {
		return trazerNaoPreenchidas;
	}

	public void setTrazerNaoPreenchidas(boolean trazerNaoPreenchidas) {
		this.trazerNaoPreenchidas = trazerNaoPreenchidas;
	}

	public boolean isConsiderarPeriodo() {
		return considerarPeriodo;
	}

	public void setConsiderarPeriodo(boolean considerarPeriodo) {
		this.considerarPeriodo = considerarPeriodo;
	}

	public long getNumProposta() {
		return numProposta;
	}

	public void setNumProposta(long numProposta) {
		this.numProposta = numProposta;
	}

	public long getAnoProposta() {
		return anoProposta;
	}

	public void setAnoProposta(long anoProposta) {
		this.anoProposta = anoProposta;
	}

	public PaginacaoListagem getPaginacao() {
		return paginacao;
	}

	public void setPaginacao(PaginacaoListagem paginacao) {
		this.paginacao = paginacao;
	}

	public boolean isTrazerFichaEmUsoPeloCtc() {
		return trazerFichaEmUsoPeloCtc;
	}

	public void setTrazerFichaEmUsoPeloCtc(boolean trazerFichaEmUsoPeloCtc) {
		this.trazerFichaEmUsoPeloCtc = trazerFichaEmUsoPeloCtc;
	}

	public List<Long> getIdsSituacaoProposta() {
		if(idsSituacaoProposta == null) {
			idsSituacaoProposta = new ArrayList<Long>();
		}
		return idsSituacaoProposta;
	}
	
	public void setIdsSituacaoPropostas(List<Long> idsSituacaoProposta) {
		this.idsSituacaoProposta = idsSituacaoProposta;
	}

	public Boolean getSuspensa() {
		return suspensa;
	}

	public void setSuspensa(Boolean suspensa) {
		this.suspensa = suspensa;
	}

}
