package br.gov.capes.sucupira.avaliacao.analise_ficha.dto;

public class ProcessamentoTexto {

	private int inicio;
	
	private int fim;
	
	private String mensagem;
	
	private boolean ocultado;

	public ProcessamentoTexto() {
	}
	
	public ProcessamentoTexto(int inicio, int fim, String mensagem) {
		super();
		this.inicio = inicio;
		this.fim = fim;
		this.mensagem = mensagem;
	}

	public int getInicio() {
		return inicio;
	}

	public void setInicio(int inicio) {
		this.inicio = inicio;
	}

	public int getFim() {
		return fim;
	}

	public void setFim(int fim) {
		this.fim = fim;
	}

	public String getMensagem() {
		return mensagem;
	}

	public void setMensagem(String mensagem) {
		this.mensagem = mensagem;
	}

	public boolean isOcultado() {
		return ocultado;
	}

	public void setOcultado(boolean ocultado) {
		this.ocultado = ocultado;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + fim;
		result = prime * result + inicio;
		result = prime * result + ((mensagem == null) ? 0 : mensagem.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ProcessamentoTexto other = (ProcessamentoTexto) obj;
		if (fim != other.fim)
			return false;
		if (inicio != other.inicio)
			return false;
		if (mensagem == null) {
			if (other.mensagem != null)
				return false;
		} else if (!mensagem.equals(other.mensagem))
			return false;
		return true;
	}
	
}
