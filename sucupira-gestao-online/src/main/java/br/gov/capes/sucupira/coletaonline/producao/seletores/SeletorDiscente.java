package br.gov.capes.sucupira.coletaonline.producao.seletores;

import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.jsf.AutocompleteColetaMBean;
import br.gov.capes.sucupirabase.abstracoes.AbstractSeletor;

/**
 * Classe utilizada para indicar a abstração de um seletor de um discente a ser utilizado em um 
 * combo box ou autocomplete
 * 
 * @author Mário Melo
 *
 */
@Named
@ApplicationScoped
public class SeletorDiscente extends AbstractSeletor{

	public List<SelectItem> listaItens(String valor) throws Exception {
		return getMBean(AutocompleteColetaMBean.class).discentesByProgramaAno(valor, false, CalendarUtil.getAnoAtual(), null, 0);
	}
	
	public String getValor(String valor) throws Exception {
		if(!ValidatorUtil.isEmpty(valor) && !valor.equals("0"))
			return getGenericDao().findByPrimaryKey(Discente.class, Long.parseLong(valor)).getNome();
		else
			return "";
	}

}
