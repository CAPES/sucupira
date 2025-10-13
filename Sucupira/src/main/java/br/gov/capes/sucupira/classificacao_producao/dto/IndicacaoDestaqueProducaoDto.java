package br.gov.capes.sucupira.classificacao_producao.dto;

import br.gov.capes.arq.dominio.IDto;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

public class IndicacaoDestaqueProducaoDto implements IDto<IndicacaoDestaqueProducao> {

	private long id;
	
	private long eventoIndicacaoId;

	private long programaId;
	
	private long instituicaoEnsinoId;
	
	private long addProducaoId;
	
	private String justificativa;
	
	private int numeroOrdem;
	
	private IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueProducao> documento;
	
	private ProgramaInstituicaoEnsinoAdapter programaIes;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getEventoIndicacaoId() {
		return eventoIndicacaoId;
	}

	public void setEventoIndicacaoId(long eventoIndicacaoId) {
		this.eventoIndicacaoId = eventoIndicacaoId;
	}

	public long getProgramaId() {
		return programaId;
	}

	public void setProgramaId(long programaId) {
		this.programaId = programaId;
	}

	public long getInstituicaoEnsinoId() {
		return instituicaoEnsinoId;
	}

	public void setInstituicaoEnsinoId(long instituicaoEnsinoId) {
		this.instituicaoEnsinoId = instituicaoEnsinoId;
	}

	public long getAddProducaoId() {
		return addProducaoId;
	}

	public void setAddProducaoId(long addProducaoId) {
		this.addProducaoId = addProducaoId;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public int getNumeroOrdem() {
		return numeroOrdem;
	}

	public void setNumeroOrdem(int numeroOrdem) {
		this.numeroOrdem = numeroOrdem;
	}

	public IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueProducao> getDocumento() {
		return documento;
	}

	public void setDocumento(IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueProducao> documento) {
		this.documento = documento;
	}

	@Override
	public IndicacaoDestaqueProducao dtoToDominio() {
		IndicacaoDestaqueProducao indicacao = new IndicacaoDestaqueProducao();
		indicacao.setId(this.id);
		indicacao.setAddProducao(new AddProducao(this.addProducaoId));
		indicacao.setPrograma(new Programa(this.programaId));
		indicacao.setInstituicaoEnsino(new InstituicaoEnsino(this.instituicaoEnsinoId));
		indicacao.setEventoIndicacao(new EventoIndicacaoDestaque(this.eventoIndicacaoId));
		indicacao.setJustificativa(this.justificativa);
		indicacao.setNumeroOrdem(this.numeroOrdem);
		
		return indicacao;
	}

	@Override
	public void dominioToDto(IndicacaoDestaqueProducao entidade) {

		if (entidade != null) {			
			
			this.id = entidade.getId();
			this.justificativa = entidade.getJustificativa();
			this.numeroOrdem = entidade.getNumeroOrdem();
			
			if (ValidatorUtil.isNotEmpty(entidade.getAddProducao()))
				this.addProducaoId = entidade.getAddProducao().getId();
			
			if (ValidatorUtil.isNotEmpty(entidade.getEventoIndicacao()))
				this.eventoIndicacaoId = entidade.getEventoIndicacao().getId();
			
			if (ValidatorUtil.isNotEmpty(entidade.getPrograma()))
				this.programaId = entidade.getPrograma().getId();
			
			if (ValidatorUtil.isNotEmpty(entidade.getInstituicaoEnsino()))
				this.instituicaoEnsinoId = entidade.getInstituicaoEnsino().getId();
			
		}
	}

	public ProgramaInstituicaoEnsinoAdapter getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(ProgramaInstituicaoEnsinoAdapter programaIes) {
		this.programaIes = programaIes;
	}

	
	
	

}
