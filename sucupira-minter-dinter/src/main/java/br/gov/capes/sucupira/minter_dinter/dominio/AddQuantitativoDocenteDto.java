package br.gov.capes.sucupira.minter_dinter.dominio;

/**
 * 
 * DTO responsável por manter as informações de quantitativo docente vindas da foto do programa.
 * 
 * ATENÇÃO - Objeto usado apenas para montagem do resultado de consulta.
 * 
 * @author taeko
 *
 */

public class AddQuantitativoDocenteDto {

	private long idDocente;
	
	private int anoBase;
	
	private int orientacaoMestrado;
	
	private int orientacaoMestradoProf;
	
	private int orientacaoDoutorado;
	
	private int orientacaoTutotia;
	
	private int orientacaoProjetoFinal;
	
	private int orientacaoIniciacao;

	public long getIdDocente() {
		return idDocente;
	}

	public void setIdDocente(long idDocente) {
		this.idDocente = idDocente;
	}

	public int getAnoBase() {
		return anoBase;
	}

	public void setAnoBase(int anoBase) {
		this.anoBase = anoBase;
	}

	public int getOrientacaoMestrado() {
		return orientacaoMestrado;
	}

	public void setOrientacaoMestrado(int orientacaoMestrado) {
		this.orientacaoMestrado = orientacaoMestrado;
	}

	public int getOrientacaoMestradoProf() {
		return orientacaoMestradoProf;
	}

	public void setOrientacaoMestradoProf(int orientacaoMestradoProf) {
		this.orientacaoMestradoProf = orientacaoMestradoProf;
	}

	public int getOrientacaoDoutorado() {
		return orientacaoDoutorado;
	}

	public void setOrientacaoDoutorado(int orientacaoDoutorado) {
		this.orientacaoDoutorado = orientacaoDoutorado;
	}

	public int getOrientacaoTutotia() {
		return orientacaoTutotia;
	}

	public void setOrientacaoTutotia(int orientacaoTutotia) {
		this.orientacaoTutotia = orientacaoTutotia;
	}

	public int getOrientacaoProjetoFinal() {
		return orientacaoProjetoFinal;
	}

	public void setOrientacaoProjetoFinal(int orientacaoProjetoFinal) {
		this.orientacaoProjetoFinal = orientacaoProjetoFinal;
	}

	public int getOrientacaoIniciacao() {
		return orientacaoIniciacao;
	}

	public void setOrientacaoIniciacao(int orientacaoIniciacao) {
		this.orientacaoIniciacao = orientacaoIniciacao;
	}
	
}
