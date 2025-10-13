package br.gov.capes.sucupira.mobile.dto;

/**
 * DTO com o quantitativo por curso. 
 * 
 * @author Thiago Adelino
 * 
 * 
 */
public class CursoQuantitativoDTO {
	
	private String conceitoCurso;
	
	/** Descrição do nível do curso  */
	private String nomeNivel;
	/** Quantitativos */
	private long entradaAlunosFinalAnoAnterior;
	private long entradaAlunosNovos;
	private long saidaAlunosEntraramNestaOrdemAno;
	private long saidaTitulado;
	private long saidaDesligado;
	private long saidaAbandonou;
	private long saidaMudancaNivelSemDefesa;
	private long saidaMudancaNivelComDefesa;
	

	public long getEntradaAlunosFinalAnoAnterior() {
		return entradaAlunosFinalAnoAnterior;
	}

	public void setEntradaAlunosFinalAnoAnterior(
			long entradaAlunosFinalAnoAnterior) {
		this.entradaAlunosFinalAnoAnterior = entradaAlunosFinalAnoAnterior;
	}

	public long getEntradaAlunosNovos() {
		return entradaAlunosNovos;
	}

	public void setEntradaAlunosNovos(long entradaAlunosNovos) {
		this.entradaAlunosNovos = entradaAlunosNovos;
	}

	public long getSaidaAlunosEntraramNestaOrdemAno() {
		return saidaAlunosEntraramNestaOrdemAno;
	}

	public void setSaidaAlunosEntraramNestaOrdemAno(
			long saidaAlunosEntraramNestaOrdemAno) {
		this.saidaAlunosEntraramNestaOrdemAno = saidaAlunosEntraramNestaOrdemAno;
	}

	public long getSaidaTitulado() {
		return saidaTitulado;
	}

	public void setSaidaTitulado(long saidaTitulado) {
		this.saidaTitulado = saidaTitulado;
	}

	public long getSaidaDesligado() {
		return saidaDesligado;
	}

	public void setSaidaDesligado(long saidaDesligado) {
		this.saidaDesligado = saidaDesligado;
	}

	public long getSaidaAbandonou() {
		return saidaAbandonou;
	}

	public void setSaidaAbandonou(long saidaAbandonou) {
		this.saidaAbandonou = saidaAbandonou;
	}

	public long getSaidaMudancaNivelSemDefesa() {
		return saidaMudancaNivelSemDefesa;
	}

	public void setSaidaMudancaNivelSemDefesa(long saidaMudancaNivelSemDefesa) {
		this.saidaMudancaNivelSemDefesa = saidaMudancaNivelSemDefesa;
	}

	public long getSaidaMudancaNivelComDefesa() {
		return saidaMudancaNivelComDefesa;
	}

	public void setSaidaMudancaNivelComDefesa(long saidaMudancaNivelComDefesa) {
		this.saidaMudancaNivelComDefesa = saidaMudancaNivelComDefesa;
	}

	public String getNomeNivel() {
		return nomeNivel;
	}

	public void setNomeNivel(String nomeNivel) {
		this.nomeNivel = nomeNivel;
	}

	public String getConceitoCurso() {
		return conceitoCurso;
	}

	public void setConceitoCurso(String conceitoCurso) {
		this.conceitoCurso = conceitoCurso;
	}
}
