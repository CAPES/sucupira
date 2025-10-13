package br.gov.capes.sucupira.pcn.factory;

import br.gov.capes.comum.factory_dominio.interfaces.IFabricaDominioPcn;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.AcessoPropostasCoordArea;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FabricaPcn implements IFabricaDominioPcn{

	@Override
	public AcessoPropostasCoordArea newAcessoPropostasCoordArea() {
		return new AcessoPropostasCoordArea();
	}
	
	@Override
	public PropostaPrograma newPropostaPrograma() {
		return new PropostaPrograma();
	}
	
	@Override
	public ProgramaInstituicaoEnsino newProgramaInstituicaoEnsino() {
		return new ProgramaInstituicaoEnsino();
	}
	
	@Override
	public TipoSituacaoProposta newTipoSituacaoProposta() {
		return new TipoSituacaoProposta();
	}
	
}