package br.gov.capes.sucupira.coletaonline.dominio;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Classe responsável pela abstração da produção
 * 
 * @author Thalisson Muriel
 *
 */
public abstract class AbstractProducao implements PersistDB{
	
	protected long id;
	
	/** Associa a produção intelectual com o abstract */
	protected Producao producao;
	
	/** Associa o tipo de produção intelectual com o abstract */
	protected TipoProducao tipoProducao;
	
	public abstract long getId();

	public void setId(long id) {
		this.id = id;
	}
	
	public abstract Producao getProducao();

	public void setProducao(Producao producao) {
		this.producao = producao;
		this.id = producao.getId();
	}

	public abstract TipoProducao getTipoProducao();

	public void setTipoProducao(TipoProducao tipoProducao) {
		this.tipoProducao = tipoProducao;
	}

}
