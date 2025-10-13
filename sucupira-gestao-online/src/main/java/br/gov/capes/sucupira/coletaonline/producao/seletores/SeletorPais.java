package br.gov.capes.sucupira.coletaonline.producao.seletores;

import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.PaisDao;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.sucupirabase.abstracoes.AbstractSeletor;

/**
 * Classe utilizada para indicar a abstração de um seletor de um país
 * 
 * @author Mário Melo
 *
 */
@Named
@ApplicationScoped
public class SeletorPais extends AbstractSeletor{
	
	public List<SelectItem> listaItens(String valor) throws Exception {
		if(ValidatorUtil.isEmpty(valor))
			return toSelectItens(getGenericDao().findAll(Pais.class, "nmPais", "ASC"), "id", "nmPais");
		else
			return toSelectItens(getDao(PaisDao.class).findByNome(valor), "id", "nmPais");
	}
	
	public String getValor(String valor) throws Exception {
		if(!ValidatorUtil.isEmpty(valor) && !valor.equals("0"))
			return getGenericDao().findByPrimaryKey(Pais.class, Long.parseLong(valor)).getNmPais();
		else
			return "";
	}
}
