package br.gov.capes.sucupira.classificacao_producao.dto;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import br.gov.capes.arq.dominio.IDto;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoAno;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoSubtipo;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;

public class EventoIndicacaoDestaqueDto implements IDto<EventoIndicacaoDestaque> {

	private long id;
	
	private String nome;
	
	private String descricao;
	
	private Long tipoProducaoId;
	
	private Long periodoAvaliacaoId;
	
	private long tipoEventoDestaqueId;
	
	private Date dataInicioIndicacao;
	
	private Date dataFimIndicacao;
	
	private List<EventoIndicacaoAnoDto> anosBase;
	
	private List<Long> subtiposProducao;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public Long getTipoProducaoId() {
		return tipoProducaoId;
	}

	public void setTipoProducaoId(Long tipoProducaoId) {
		this.tipoProducaoId = tipoProducaoId;
	}

	public Long getPeriodoAvaliacaoId() {
		return periodoAvaliacaoId;
	}

	public void setPeriodoAvaliacaoId(Long periodoAvaliacaoId) {
		this.periodoAvaliacaoId = periodoAvaliacaoId;
	}

	public long getTipoEventoDestaqueId() {
		return tipoEventoDestaqueId;
	}

	public void setTipoEventoDestaqueId(long tipoEventoDestaqueId) {
		this.tipoEventoDestaqueId = tipoEventoDestaqueId;
	}

	public Date getDataInicioIndicacao() {
		return dataInicioIndicacao;
	}

	public void setDataInicioIndicacao(Date dataInicioIndicacao) {
		this.dataInicioIndicacao = dataInicioIndicacao;
	}

	public Date getDataFimIndicacao() {
		return dataFimIndicacao;
	}

	public void setDataFimIndicacao(Date dataFimIndicacao) {
		this.dataFimIndicacao = dataFimIndicacao;
	}

	public List<EventoIndicacaoAnoDto> getAnosBase() {
		return anosBase;
	}

	public void setAnosBase(List<EventoIndicacaoAnoDto> anosBase) {
		this.anosBase = anosBase;
	}

	public List<Long> getSubtiposProducao() {
		return subtiposProducao;
	}

	public void setSubtiposProducao(List<Long> subtiposProducao) {
		this.subtiposProducao = subtiposProducao;
	}

	@Override
	public EventoIndicacaoDestaque dtoToDominio() {
		
		EventoIndicacaoDestaque evento = new EventoIndicacaoDestaque();
		evento.setId(this.id);
		evento.setNome(this.nome);
		evento.setDescricao(this.descricao);
		evento.setInicioIndicacao(this.dataInicioIndicacao);
		evento.setFimIndicacao(this.dataFimIndicacao);
		evento.setTipoEvento(new TipoEventoIndicacaoDestaque());
		evento.getTipoEvento().setId(this.tipoEventoDestaqueId);
		
		if (ValidatorUtil.isNotEmpty(tipoProducaoId)) {
			evento.setTipoProducao(new TipoProducao(this.tipoProducaoId));
		}
		
		if (ValidatorUtil.isNotEmpty(periodoAvaliacaoId)) {
			evento.setPeriodoAvaliacao(new PeriodoAvaliacao());
			evento.getPeriodoAvaliacao().setId(this.periodoAvaliacaoId);
		}
		
		if (ValidatorUtil.isNotEmpty(anosBase)) {
			evento.setAnos(new ArrayList<EventoIndicacaoAno>());
			
			for (EventoIndicacaoAnoDto ano : anosBase) {
				EventoIndicacaoAno anoIndicacao = new EventoIndicacaoAno();
				anoIndicacao.setEvento(new EventoIndicacaoDestaque());
				anoIndicacao.getEvento().setId(this.id);
				anoIndicacao.setAnoBase(ano.getAnoBase());
				if (ValidatorUtil.isNotEmpty(ano.getPeriodo()))
					anoIndicacao.setPeriodo(ano.getPeriodo());
				
				evento.getAnos().add(anoIndicacao);
			}
		}
		
		if (ValidatorUtil.isNotEmpty(subtiposProducao)) {
			evento.setSubtipos(new ArrayList<EventoIndicacaoSubtipo>());
			
			for (long subtipoId : subtiposProducao) {
				EventoIndicacaoSubtipo subtipoIndicacao = new EventoIndicacaoSubtipo();
				subtipoIndicacao.setEvento(new EventoIndicacaoDestaque());
				subtipoIndicacao.getEvento().setId(this.id);
				subtipoIndicacao.setSubtipoProducao(new SubtipoProducao(subtipoId));
				subtipoIndicacao.setSubtipoProducaoId(subtipoId);
				evento.getSubtipos().add(subtipoIndicacao);
			}
		}
		
		return evento;
	}

	@Override
	public void dominioToDto(EventoIndicacaoDestaque entidade) {
		
		if (entidade != null) {
			this.id = entidade.getId();
			this.nome = entidade.getNome();
			this.descricao = entidade.getDescricao();
			this.dataInicioIndicacao = entidade.getInicioIndicacao();
			this.dataFimIndicacao = entidade.getFimIndicacao();
			
			if (ValidatorUtil.isNotEmpty(entidade.getTipoEvento())) {				
				this.tipoEventoDestaqueId = entidade.getTipoEvento().getId();
			}
			
			if (ValidatorUtil.isNotEmpty(entidade.getTipoProducao())) {
				this.tipoProducaoId = entidade.getTipoProducao().getId();
			}
			
			if (ValidatorUtil.isNotEmpty(entidade.getPeriodoAvaliacao())) {
				this.periodoAvaliacaoId = entidade.getPeriodoAvaliacao().getId();
			}
			
			this.anosBase = new ArrayList<EventoIndicacaoAnoDto>();
			if (ValidatorUtil.isNotEmpty(entidade.getAnos())) {
				for (EventoIndicacaoAno eventoAno : entidade.getAnos()) {
					EventoIndicacaoAnoDto ano = new EventoIndicacaoAnoDto();
					ano.setAnoBase(eventoAno.getAnoBase());
					if (ValidatorUtil.isNotEmpty(eventoAno.getPeriodo()))
						ano.setPeriodo(eventoAno.getPeriodo());
					
					this.anosBase.add(ano);
				}
			}
			
			this.subtiposProducao = new ArrayList<Long>();
			if (ValidatorUtil.isNotEmpty(entidade.getSubtipos())) {
				for (EventoIndicacaoSubtipo eventoSubtipo : entidade.getSubtipos()) {
					this.subtiposProducao.add(eventoSubtipo.getSubtipoProducao().getId());
				}
			}
		}
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		EventoIndicacaoDestaqueDto other = (EventoIndicacaoDestaqueDto) obj;
		if (id != other.id)
			return false;
		return true;
	}

}
