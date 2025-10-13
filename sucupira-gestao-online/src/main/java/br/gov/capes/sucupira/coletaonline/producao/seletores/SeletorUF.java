package br.gov.capes.sucupira.coletaonline.producao.seletores;

import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.sucupirabase.abstracoes.AbstractSeletor;

/**
 * Classe utilizada para indicar a abstração de um seletor de um UF
 * 
 * @author Mário Melo
 *
 */
@Named
@ApplicationScoped
public class SeletorUF extends AbstractSeletor{
	
	public List<SelectItem> listaItens(String valor) throws Exception {
		return toSelectItens(getGenericDao().findAll(Uf.class, "sgUf", "ASC"), "id", "sgUf");
	}
	
	public String getValor(String valor) throws Exception {
		if(!ValidatorUtil.isEmpty(valor) && !valor.equals("0"))
			return getGenericDao().findByPrimaryKey(Uf.class, Long.parseLong(valor)).getSgUf();
		else
			return "";
	}
}
