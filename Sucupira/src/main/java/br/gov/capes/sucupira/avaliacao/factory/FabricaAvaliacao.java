package br.gov.capes.sucupira.avaliacao.factory;

import br.gov.capes.comum.factory_dominio.interfaces.IFabricaDominioAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoComissao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FabricaAvaliacao implements IFabricaDominioAvaliacao{
	
	@Override
	public TipoEtapa newTipoEtapa() {
		return new TipoEtapa();
	}

	@Override
	public TipoAvaliacao newTipoAvaliacao() {
		return new TipoAvaliacao();
	}
	
	@Override
	public TipoAvaliacao newTipoAvaliacao(long id) {
		return new TipoAvaliacao(id);
	}

	@Override
	public TipoSituacaoSubDiligencia newTipoSituacaoSubDiligencia() {
		return new TipoSituacaoSubDiligencia();
	}

	@Override
	public ParametrosGeraisAvaliacao newParametrosGeraisAvaliacao() {
		return new ParametrosGeraisAvaliacao();
	}
	
	@Override
	public TipoComissao newTipoComissao() {
		return new TipoComissao();
	}
	
}