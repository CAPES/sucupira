package br.gov.capes.sucupira.gestaoppg.factory;

import br.gov.capes.comum.factory_dominio.interfaces.IFabricaDominioGestao;
import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.PeriodoAvaliacaoAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.SociedadeAdapter;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioModalidadePrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.SociedadeCientifica;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FabricaGestao implements IFabricaDominioGestao{
	
	@Override
	public Programa newPrograma() {
		return new Programa();
	}
	
	@Override
	public Programa newPrograma(long id) {
		return new Programa(id);
	}
	
	@Override
	public ProgramaInstituicaoEnsino newProgramaInstituicaoEnsino() {
		return new ProgramaInstituicaoEnsino();
	}

	@Override
	public ProgramaInstituicaoEnsino newProgramaInstituicaoEnsino(long id) {
		return new ProgramaInstituicaoEnsino(id);
	}

	@Override
	public ProReitor newProReitor() {
		return new ProReitor();
	}

	@Override
	public ProReitor newProReitor(RelacionamentoPessoa relacionamento) {
		return new ProReitor(relacionamento);
	}
	
	@Override
	public CoordenadorPrograma newCoordenadorPrograma() {
		return new CoordenadorPrograma();
	}
	
	@Override
	public CalendarioEvento newCalendarioEvento() {
		return new CalendarioEvento();
	}
	
	@Override
	public CalendarioModalidadePrograma newCalendarioModalidadePrograma() {
		return new CalendarioModalidadePrograma();
	}
	
	@Override
	public TipoSituacao newTipoSituacao() {
		return new TipoSituacao();
	}
	
	@Override
	public TipoSituacao newTipoSituacao(long id) {
		return new TipoSituacao(id);
	}

	@Override
	public SituacaoPrograma newSituacaoPrograma() {
		return new SituacaoPrograma();
	}

	@Override
	public SociedadeAdapter newSociedade() {
		return new SociedadeCientifica();
	}
	
	@Override
	public PeriodoAvaliacaoAdapter newPeriodoAvaliacao() {
		return new PeriodoAvaliacao();
	}
	
}