package br.gov.capes.sucupira.coletaonline.producao.seletores;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.List;

import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dao.SeletorDinamicoDao;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.DescritorSeletor;
import br.gov.capes.sucupira.coletaonline.producao.seletores.helper.DescritorSeletorHelper;
import br.gov.capes.sucupirabase.abstracoes.AbstractSeletor;

@Named
public class SeletorDinamico extends AbstractSeletor implements Serializable{

	private DescritorSeletor base;
	
	public SeletorDinamico(DescritorSeletor base) {
		this.base = base;
	}
	
	public List<SelectItem> listaItens(String valor) throws Exception {
		SeletorDinamicoDao dao = BeanUtil.getBean(SeletorDinamicoDao.class);
		List<Object[]> retorno = dao.realizaConsulta(base, valor);
		return DescritorSeletorHelper.constroiAutocomplete(base, retorno);
	}

	public String getValor(String valor) throws Exception {
		GenericDao genericDao = BeanUtil.getBean(GenericDao.class);
		
		String identificador = DescritorSeletorHelper.getIdentificadorSeletor(base);
		
		Class classe = Class.forName(base.getClasse());
		Field f = classe.getDeclaredField(identificador);
		
		Object obj = null;
		if (f.getType().isPrimitive() || f.getType().isInstance(new Long(0)) || f.getType().isInstance(new Integer(0)))
			obj = genericDao.findUniqueByField(classe, identificador, Long.valueOf(valor));
		else
			obj = genericDao.findUniqueByField(classe, identificador, valor);
		
		if (obj != null)
			return DescritorSeletorHelper.getLabelSeletor(base,obj);
		
		return null;
	}

	public DescritorSeletor getBase() {
		return base;
	}

	public void setBase(DescritorSeletor base) {
		this.base = base;
	}

}
