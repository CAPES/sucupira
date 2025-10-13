package br.gov.capes.sucupira.qualis.relatorio;

import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class DadosRelatorioFaseEvento {
	
	private FaseEventoArea fase;
	
	private boolean aberto;
	
	private boolean liberadoCoordenador;
	
	private boolean liberadoConsultor;
	
	private boolean classificacao;
	
	private boolean retornado;
	
	private boolean chancelado;
	
	private boolean estornado;
	
	private boolean publicado;
	
	private boolean arquivado;
	
	public DadosRelatorioFaseEvento(){
		fase = new FaseEventoArea();
		fase.inicializaDados();
	}

	public FaseEventoArea getFase() {
		return fase;
	}

	public void setFase(FaseEventoArea fase) {
		this.fase = fase;
	}

	public boolean isAberto() {
		return aberto;
	}

	public void setAberto(boolean aberto) {
		this.aberto = aberto;
	}

	public boolean isLiberadoCoordenador() {
		return liberadoCoordenador;
	}

	public void setLiberadoCoordenador(boolean liberadoCoordenador) {
		this.liberadoCoordenador = liberadoCoordenador;
	}
	
	public boolean isLiberadoConsultor() {
		return liberadoConsultor;
	}

	public void setLiberadoConsultor(boolean liberadoConsultor) {
		this.liberadoConsultor = liberadoConsultor;
	}

	public boolean isClassificacao() {
		return classificacao;
	}

	public void setClassificacao(boolean classificacao) {
		this.classificacao = classificacao;
	}

	public boolean isRetornado() {
		return retornado;
	}

	public void setRetornado(boolean retornado) {
		this.retornado = retornado;
	}

	public boolean isChancelado() {
		return chancelado;
	}

	public void setChancelado(boolean chancelado) {
		this.chancelado = chancelado;
	}

	public boolean isPublicado() {
		return publicado;
	}

	public void setPublicado(boolean publicado) {
		this.publicado = publicado;
	}

	public boolean isArquivado() {
		return arquivado;
	}

	public void setArquivado(boolean arquivado) {
		this.arquivado = arquivado;
	}
	
	public boolean isEstornado() {
		return estornado;
	}

	public void setEstornado(boolean estornado) {
		this.estornado = estornado;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + getFase().getId());
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null || ((DadosRelatorioFaseEvento)obj).getFase() == null)
			return false;
		
		if(this.getFase() == null)
			return false;
		
		if(obj instanceof DadosRelatorioFaseEvento){
			if(this.getFase().getId() != 0)
				return ((DadosRelatorioFaseEvento)obj).getFase().getId() == this.getFase().getId();
		}
		
		return false;
	}

}