package br.gov.capes.sucupira.coletaonline.producao.seletores;

import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.IdiomaDao;
import br.gov.capes.corporativo.dominio.Idioma;
import br.gov.capes.sucupirabase.abstracoes.AbstractSeletor;

/**
 * Classe utilizada para indicar a abstração de um seletor de um município
 * 
 * @author Anelisa Diógenes
 *
 */
@Named
@ApplicationScoped
public class SeletorIdioma extends AbstractSeletor{
	
	public List<SelectItem> listaItens(String valor) throws Exception {
		if(ValidatorUtil.isEmpty(valor))	
			return toSelectItens(getGenericDao().findAll(Idioma.class, "nmIdioma", "ASC"), "id", "nmIdioma");
		else
			return toSelectItens(getDao(IdiomaDao.class).findListIdiomaByNome(valor), "id", "nmIdioma");
	}
	
	public String getValor(String valor) throws Exception {
		if(!ValidatorUtil.isEmpty(valor) && !valor.equals("0"))
			return getGenericDao().findByPrimaryKey(Idioma.class, Long.parseLong(valor)).getNmIdioma();
		else
			return "";
	}
}