package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.util.List;
import java.util.Map;

/**
 * DTO para o relatórios de consolidação de programa
 * 
 * @author Jusabe Samuel
 */
public class ConsolidacaoProgramaDTO {

	private String descricaoInstituicaoEnsino;
	
	private String descricaoPrograma;
	
	private int ano;
	
	private int qtParticipanteExterno;
	
	private int qtPosDoc;
	
	private int qtAreaConcentracao;
	
	private int qtLinhaPesquisa;
	
	private int qtProjetoAndamento;
	
	private int qtProjetoConcluido;
	
	private int qtDisciplina;
	
	private int qtFinanciador;
	
	private int qtTurma;
	
	private int qtTurmaMinterDinter;
	
	private QuantitativoDocenteDTO docente;
	
	List<QuantitativoDiscenteDTO> discentes;
	
	List<QuantitativoProducaoIntelectualDTO> producoes;
	
	List<QuantitativoTrabalhoConclusaoDTO> trabalhos;
	
	/** A chave do mapa é o grau acadêmico e o valor é a quantidade de egressos para o grau correspondente */
	Map<String, Integer> grauAcademicoEgresso;
	
	/**
	 * Retorna a quantidade total de trabalhos de conclusão
	 * @return
	 */
	public int getTotalTrabalhoConclusao(){
		int total = 0;
		if(trabalhos != null){
			for(QuantitativoTrabalhoConclusaoDTO t : trabalhos){
				total += t.getQtTrabalhoConclusao();
			}
		}
		return total;
	}
	
	public String getDescricaoInstituicaoEnsino() {
		return descricaoInstituicaoEnsino;
	}

	public void setDescricaoInstituicaoEnsino(String descricaoInstituicaoEnsino) {
		this.descricaoInstituicaoEnsino = descricaoInstituicaoEnsino;
	}

	public String getDescricaoPrograma() {
		return descricaoPrograma;
	}

	public void setDescricaoPrograma(String descricaoPrograma) {
		this.descricaoPrograma = descricaoPrograma;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public int getQtParticipanteExterno() {
		return qtParticipanteExterno;
	}

	public void setQtParticipanteExterno(int qtParticipanteExterno) {
		this.qtParticipanteExterno = qtParticipanteExterno;
	}

	public int getQtAreaConcentracao() {
		return qtAreaConcentracao;
	}

	public void setQtAreaConcentracao(int qtAreaConcentracao) {
		this.qtAreaConcentracao = qtAreaConcentracao;
	}

	public int getQtLinhaPesquisa() {
		return qtLinhaPesquisa;
	}

	public void setQtLinhaPesquisa(int qtLinhaPesquisa) {
		this.qtLinhaPesquisa = qtLinhaPesquisa;
	}

	public int getQtProjetoAndamento() {
		return qtProjetoAndamento;
	}

	public void setQtProjetoAndamento(int qtProjetoAndamento) {
		this.qtProjetoAndamento = qtProjetoAndamento;
	}

	public int getQtProjetoConcluido() {
		return qtProjetoConcluido;
	}

	public void setQtProjetoConcluido(int qtProjetoConcluido) {
		this.qtProjetoConcluido = qtProjetoConcluido;
	}

	public QuantitativoDocenteDTO getDocente() {
		return docente;
	}

	public void setDocente(QuantitativoDocenteDTO docente) {
		this.docente = docente;
	}

	public List<QuantitativoDiscenteDTO> getDiscentes() {
		return discentes;
	}

	public void setDiscentes(List<QuantitativoDiscenteDTO> discentes) {
		this.discentes = discentes;
	}

	public List<QuantitativoProducaoIntelectualDTO> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<QuantitativoProducaoIntelectualDTO> producoes) {
		this.producoes = producoes;
	}

	public int getQtDisciplina() {
		return qtDisciplina;
	}

	public void setQtDisciplina(int qtDisciplina) {
		this.qtDisciplina = qtDisciplina;
	}

	public int getQtFinanciador() {
		return qtFinanciador;
	}

	public void setQtFinanciador(int qtFinanciador) {
		this.qtFinanciador = qtFinanciador;
	}

	public int getQtTurma() {
		return qtTurma;
	}

	public void setQtTurma(int qtTurma) {
		this.qtTurma = qtTurma;
	}

	public int getQtTurmaMinterDinter() {
		return qtTurmaMinterDinter;
	}

	public void setQtTurmaMinterDinter(int qtTurmaMinterDinter) {
		this.qtTurmaMinterDinter = qtTurmaMinterDinter;
	}

	public List<QuantitativoTrabalhoConclusaoDTO> getTrabalhos() {
		return trabalhos;
	}

	public void setTrabalhos(List<QuantitativoTrabalhoConclusaoDTO> trabalhos) {
		this.trabalhos = trabalhos;
	}

	public int getQtPosDoc() {
		return qtPosDoc;
	}

	public void setQtPosDoc(int qtPosDoc) {
		this.qtPosDoc = qtPosDoc;
	}

	public Map<String, Integer> getGrauAcademicoEgresso() {
		return grauAcademicoEgresso;
	}

	public void setGrauAcademicoEgresso(Map<String, Integer> grauAcademicoEgresso) {
		this.grauAcademicoEgresso = grauAcademicoEgresso;
	}
	
	public int getTotalEgressos(){
		
		int qt = 0;
		
		for (String grau : grauAcademicoEgresso.keySet()){
			qt += grauAcademicoEgresso.get(grau);
		}
		
		return qt;
	}
	
	
}
