package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.classificacao_producao.dao.AcompanhamentoIndicacaoDestaquesDao;
import br.gov.capes.sucupira.classificacao_producao.dto.AcompanhamentoIndicacaoDestaquesDto;

@Named
@RequestScoped
public class VisualizacaoEventosPorDestaques extends AbstractMBean {
	
	private static final long serialVersionUID = 1L;

	@Inject
	private AcompanhamentoIndicacaoDestaquesDao dao;
	
	private List<AcompanhamentoIndicacaoDestaquesDto> eventos;
	
	private long eventoId;
	
	public void visualizar() {
		
		long idAddDiscente = getParameterLong("idAddDiscente");
		long idAddProducao = getParameterLong("idAddProducao");
		eventoId = getParameterLong("eventoId");
		
		if(ValidatorUtil.isNotEmpty(idAddDiscente))
			eventos = dao.findEventosByDestaqueEgresso(idAddDiscente, eventoId);
		else if(ValidatorUtil.isNotEmpty(idAddProducao))
			eventos = dao.findEventosByDestaqueProducao(idAddProducao, eventoId);
		
	}
	
	public boolean isDestaqueDocente() {
		if(ValidatorUtil.isNotEmpty(eventos)) {
			for(AcompanhamentoIndicacaoDestaquesDto e : eventos) {
				if(e.getNomeDocente() != null)
					return true;
			}
		} 
		
		return false;
	}

	public List<AcompanhamentoIndicacaoDestaquesDto> getEventos() {
		return eventos;
	}

	public void setEventos(List<AcompanhamentoIndicacaoDestaquesDto> eventos) {
		this.eventos = eventos;
	}

}
