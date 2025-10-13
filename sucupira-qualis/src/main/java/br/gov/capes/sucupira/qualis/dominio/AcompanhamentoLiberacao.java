package br.gov.capes.sucupira.qualis.dominio;

import java.util.Date;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class AcompanhamentoLiberacao {
	
	private FaseEventoArea fase;
	
	private SituacaoFaseEventoArea situacao;
	
	public String getStatus(){
		String status = "";
		
		if(isEmProcessoLiberacao())
			status = "EM PROCESSO DE LIBERAÇÃO";
		else if(isErroLiberacao())
			status = "ERRO NA LIBERAÇÃO";
		else if(isAcessoNaoLiberado())
			status = "ACESSO NÃO LIBERADO";
		else if(isLiberadoCoordenador())
			status = "LIBERADO PARA O COORDENADOR";
		
		return status;
	}
	
	public String getStyle(){
		String status = "";
		
		if(isEmProcessoLiberacao())
			status = "blue";
		else if(isErroLiberacao())
			status = "red";
		else if(isAcessoNaoLiberado())
			status = "black";
		else if(isLiberadoCoordenador())
			status = "green";
		
		return status;
	}
	
	public boolean isEmProcessoLiberacao(){
		return situacao.getTipo().isLiberandoAcesso();
	}
	
	public boolean isErroLiberacao(){
		return situacao.getTipo().isErroLiberacaoCoordenador();
	}
	
	public boolean isAcessoNaoLiberado(){
		return situacao.getTipo().isAberto();
	}
	
	public boolean isLiberadoCoordenador(){
		return !isEmProcessoLiberacao() && !isErroLiberacao() && !isAcessoNaoLiberado();
	}
	
	public String getArea(){
		return fase.getArea().getNome();
	}
	
	public String getEvento(){
		return fase.getEvento().getNome();
	}
	
	public String getUsuario(){
		if(fase.getSituacao().getTipo().isAberto())
			return "";
		else
			return fase.getSituacao().getDsUsuarioUltimaAlteracao();
	}
	
	public Date getDataLiberacao(){
		if(fase.getSituacao().getTipo().isAberto())
			return null;
		else
			return fase.getSituacao().getDhUltimaAlteracao();
	}

	public FaseEventoArea getFase() {
		return fase;
	}

	public void setFase(FaseEventoArea fase) {
		this.fase = fase;
	}

	public SituacaoFaseEventoArea getSituacao() {
		return situacao;
	}

	public void setSituacao(SituacaoFaseEventoArea situacao) {
		this.situacao = situacao;
	}
	
}