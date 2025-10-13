package br.gov.capes.sucupira.coletaonline.producao.seletores;

import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.MunicipioDao;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.sucupirabase.abstracoes.AbstractSeletor;

/**
 * Classe utilizada para indicar a abstração de um seletor de um município
 * 
 * @author Mário Melo
 *
 */
@Named
@ApplicationScoped
public class SeletorMunicipio extends AbstractSeletor{
	
	public List<SelectItem> listaItens(String valor) throws Exception {
		if(ValidatorUtil.isEmpty(valor))
			return toSelectItens(getGenericDao().findAll(Municipio.class, "nmMunicipio", "ASC"), "id", "descricao");
		else
			return toSelectItens(getDao(MunicipioDao.class).findByNome(valor), "id", "nmMunicipio");
	}
	
	public String getValor(String valor) throws Exception {
		if(!ValidatorUtil.isEmpty(valor) && !valor.equals("0"))
			return getGenericDao().findByPrimaryKey(Municipio.class, Long.parseLong(valor)).getNmMunicipio();
		else
			return "";
	}
}
