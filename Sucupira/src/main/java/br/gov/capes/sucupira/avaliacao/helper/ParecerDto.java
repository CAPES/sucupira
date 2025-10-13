package br.gov.capes.sucupira.avaliacao.helper;

import java.io.Serializable;

public class ParecerDto implements Serializable{

	private int ordem;
	
	private String texto;

	private boolean aprovacaoMestrado;

	private long notaMestrado;

	private boolean aprovacaoDoutorado;

	private long notaDoutorado;
	
	private long pessoa;
	
	private boolean parecerFinal;
	
	public ParecerDto() {
	}
	
	public ParecerDto(int ordem) {
		this.ordem = ordem;
	}
	
	public ParecerDto(int ordem,String texto, boolean aprovacaoMestrado,
			long notaMestrado, boolean aprovacaoDoutorado, long notaDoutorado,
			long pessoa, boolean parecerFinal) {
		super();
		this.ordem = ordem;
		this.texto = texto;
		this.aprovacaoMestrado = aprovacaoMestrado;
		this.notaMestrado = notaMestrado;
		this.aprovacaoDoutorado = aprovacaoDoutorado;
		this.notaDoutorado = notaDoutorado;
		this.pessoa = pessoa;
		this.parecerFinal = parecerFinal;
	}

	public int getOrdem() {
		return ordem;
	}

	public void setOrdem(int ordem) {
		this.ordem = ordem;
	}

	public String getTexto() {
		return texto;
	}
	
	public void setTexto(String texto) {
		this.texto = texto;
	}

	public boolean isAprovacaoMestrado() {
		return aprovacaoMestrado;
	}

	public void setAprovacaoMestrado(boolean aprovacaoMestrado) {
		this.aprovacaoMestrado = aprovacaoMestrado;
	}

	public long getNotaMestrado() {
		return notaMestrado;
	}

	public void setNotaMestrado(long notaMestrado) {
		this.notaMestrado = notaMestrado;
	}

	public boolean isAprovacaoDoutorado() {
		return aprovacaoDoutorado;
	}

	public void setAprovacaoDoutorado(boolean aprovacaoDoutorado) {
		this.aprovacaoDoutorado = aprovacaoDoutorado;
	}

	public long getNotaDoutorado() {
		return notaDoutorado;
	}

	public void setNotaDoutorado(long notaDoutorado) {
		this.notaDoutorado = notaDoutorado;
	}

	public long getPessoa() {
		return pessoa;
	}

	public void setPessoa(long pessoa) {
		this.pessoa = pessoa;
	}

	public boolean isParecerFinal() {
		return parecerFinal;
	}

	public void setParecerFinal(boolean parecerFinal) {
		this.parecerFinal = parecerFinal;
	}
	
	@Override
	public String toString() {
		return "{ordem:"+this.ordem+", " +
				"texto:'"+this.getTexto()+"'," +
				"notaMestrado:"+this.getNotaMestrado()+"," +
				"aprovacaoMestrado:"+Boolean.toString(this.isAprovacaoMestrado())+"," +
				"notaDoutorado:"+this.getNotaDoutorado()+"," +
				"aprovacaoDoutorado:"+Boolean.toString(this.isAprovacaoDoutorado())+"," +
				"pessoa:'"+this.getPessoa()+"'," +
				"parecerFinal:"+Boolean.toString(this.parecerFinal)+"}";
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == null)
			return false;
		else if (obj instanceof ParecerDto){
			ParecerDto dto = (ParecerDto) obj;
			return (this.ordem == dto.getOrdem() 
					&& this.texto.equals(dto.getTexto())
					&& this.aprovacaoMestrado == dto.isAprovacaoMestrado()
					&& this.notaMestrado == dto.getNotaMestrado()
					&& this.aprovacaoDoutorado == dto.isAprovacaoDoutorado()
					&& this.notaDoutorado == dto.getNotaDoutorado()
					&& this.parecerFinal == dto.isParecerFinal());
		}else
			return false;
	}
	
}
