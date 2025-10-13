package br.gov.capes.sucupira.classificacao_producao.dao;

import java.util.List;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;

public class TipoEventoIndicacaoDestaqueDao extends GenericDao {

	public List<TipoEventoIndicacaoDestaque> findAll(){
		return super.findAll(TipoEventoIndicacaoDestaque.class);
	}
	
	public List<TipoEventoIndicacaoDestaque> findAllAtivo(){
		return super.getAllAtivos(TipoEventoIndicacaoDestaque.class);
	}
}
