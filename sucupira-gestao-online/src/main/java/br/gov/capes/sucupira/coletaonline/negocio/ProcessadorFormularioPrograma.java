package br.gov.capes.sucupira.coletaonline.negocio;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dao.FormularioDinamicoProgramaDao;
import br.gov.capes.sucupira.coletaonline.validador.FormularioMetadadoAvancadoValidator;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorFormularioPrograma extends ProcessadorSucupira{
	
	/** Responsável por realizar as consultas referentes ao Formulário de Produção */
	@Inject
	private FormularioDinamicoProgramaDao dao;	
	
	@Inject
	private FormularioMetadadoAvancadoValidator validador;
	
	
	

	
		
}
