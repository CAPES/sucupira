package br.gov.capes.sucupirabase.jsf.componente;

import java.util.List;

import br.gov.capes.corporativo.dominio.AreaAvaliacao;

public interface ControladorListagemAreaAvaliacao {
	
	String selecionaAreaAvaliacao(AreaAvaliacao a);
	
	List<AreaAvaliacao> getAreasAvaliacao();
}
