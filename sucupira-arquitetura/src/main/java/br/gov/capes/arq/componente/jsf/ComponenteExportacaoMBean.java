package br.gov.capes.arq.componente.jsf;

import java.util.List;

import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.componente.dominio.ETipoExportacao;
import br.gov.capes.arq.jsf.AbstractMBean;

@Named
public class ComponenteExportacaoMBean extends AbstractMBean {

	public List<ETipoExportacao> getListaItemExportacao(){
		return ETipoExportacao.valuesAsList();
	}
	
	public List<SelectItem> getItemExportacao(){
		return toSelectItens(ETipoExportacao.valuesAsList(), "nome");
	}
	
}
