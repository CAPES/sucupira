package br.gov.capes.sucupira.coletaonline.producao.seletores.dao;

import java.lang.reflect.Field;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.Query;

import br.gov.capes.arq.util.ReflectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.DescritorSeletor;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.EOperadorComparacao;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.ParametroClausula;
import br.gov.capes.sucupira.coletaonline.producao.seletores.helper.DescritorSeletorHelper;

@Stateless
public class SeletorDinamicoDao {

	@Inject
	private EntityManager entityManager;
	
	public List<Object[]> realizaConsulta(DescritorSeletor consulta, Object valor) {
		
		String query = DescritorSeletorHelper.controiConsulta(consulta);
		
		List<ParametroClausula> params = DescritorSeletorHelper.getParametrosConsulta(consulta);
		
		Query q = entityManager.createQuery(query,Object[].class);
		if (ValidatorUtil.isNotEmpty(params)) {
			
			Object obj = ReflectionUtil.newInstance(consulta.getClasse());
			for (ParametroClausula param : params) {
				setParametro(q, obj, param, valor);
			}
		}
		
		return q.getResultList();
	}
	
	private void setParametro(Query q, Object obj, ParametroClausula param, Object valor) {
		
		Object valorParam = param.getValor();
		if (param.getClausula().isFiltro())
			valorParam = valor;
		
		Field f = ReflectionUtil.getField(obj.getClass(), param.getClausula().getAtributo());
		if (f.getType().isInstance(new String()) 
				&& param.getClausula().getComparador().equals(EOperadorComparacao.SIMILAR)) {
			q.setParameter(param.getPosicao(), "%"+valorParam+"%");
		} else {
			if (f.getType().isEnum()) {
				Object[] enums = f.getType().getEnumConstants();
				
				for (Object e : enums) {
					if (((Enum) e).name().equals(param.getValor()))
						valorParam = e;
				}
			}
				
			q.setParameter(param.getPosicao(), valorParam);
		}
	}
	
}
