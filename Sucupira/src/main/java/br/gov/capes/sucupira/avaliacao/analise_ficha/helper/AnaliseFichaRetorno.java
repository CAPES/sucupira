package br.gov.capes.sucupira.avaliacao.analise_ficha.helper;

import java.util.List;

import br.gov.capes.sucupira.avaliacao.analise_ficha.dto.ProcessamentoTexto;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;

public interface AnaliseFichaRetorno {

	public String processaTextoRetorno(AbstractFichaAvaliacao ficha, String campo, String conteudo, List<ProcessamentoTexto> processados);
	
}
