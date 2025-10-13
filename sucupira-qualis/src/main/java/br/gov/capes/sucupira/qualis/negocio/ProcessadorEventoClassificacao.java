package br.gov.capes.sucupira.qualis.negocio;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.qualis.dao.AcessoProducaoDao;
import br.gov.capes.sucupira.qualis.dao.AcessoVeiculoPublicacaoDao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.AnoEventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.SituacaoFaseEventoArea;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve os Eventos de Classificação.
 *
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorEventoClassificacao extends ProcessadorSucupira{
	
	@Inject
	private ProcessadorFaseEventoArea processadorFaseEventoArea;
	
	@Inject
	private EventoClassificacaoDao dao;
	
	/**
	 * Responsável por cadastrar um evento de classificação.
	 * 
	 * @param evento
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrar(EventoClassificacao evento, List<AreaAvaliacao> areas, List<AnoEventoClassificacao> anos) throws NegocioException, DAOException{
		evento.setNome(evento.getNome().trim());
		evento.setDescricao(evento.getDescricao().trim());
		
		validate(evento);
		
		evento.setEvento(new Evento(Evento.QUALIS));
		
		save(evento);
		
		List<FaseEventoArea> fases = new ArrayList<FaseEventoArea>();
		
		for(AreaAvaliacao area : areas){
			FaseEventoArea fase = new FaseEventoArea();
			fase.setEvento(evento);
			fase.setArea(area);
			fases.add(fase);
		}
		
		save(fases);
		
		for(FaseEventoArea fase : fases)
			processadorFaseEventoArea.atualizaSituacaoAberto(fase);
		
		for(AnoEventoClassificacao ano : anos)
			ano.setEvento(evento);
		
		save(anos);
	}
	
	/**
	 * Responsável por alterar um evento de classificação.
	 * 
	 * @param evento
	 * @param areas
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	public void alterar(EventoClassificacao evento, List<AreaAvaliacao> areas, List<AnoEventoClassificacao> anos) throws NegocioException, DAOException{
		evento.setNome(evento.getNome().trim());
		evento.setDescricao(evento.getDescricao().trim());
		
		validate(evento);
		
		update(evento);
		
		for(AnoEventoClassificacao ano : anos)
			ano.setEvento(evento);
		
		save(anos);
		
		//Remove as áreas
		for(FaseEventoArea fase : evento.getFasesEventoArea()){
			if(!areas.contains(fase.getArea())){
				fase.setSituacao(null);
				getGenericDao().updateField(FaseEventoArea.class, fase.getId(), "situacao.id", null);
				
				List<SituacaoFaseEventoArea> situacoes = getGenericDao().findByField(SituacaoFaseEventoArea.class, "fase.id", fase.getId());
				
				if(ValidatorUtil.isNotEmpty(situacoes))
					remove(situacoes);
				
				remove(fase);
			}
		}
		
		//Adiciona novas áreas
		List<FaseEventoArea> fases = new ArrayList<FaseEventoArea>();
		for(AreaAvaliacao area : areas){
			if(!evento.getAreas().contains(area)){
				FaseEventoArea fase = new FaseEventoArea();
				fase.setEvento(evento);
				fase.setArea(area);
				fases.add(fase);
			}
		}
		
		save(fases);
		
		for(FaseEventoArea fase : fases)
			processadorFaseEventoArea.atualizaSituacaoAberto(fase.getArea(), fase.getEvento());
		
		evento.setFasesEventoArea(getDao(FaseEventoAreaDao.class).findByEvento(evento.getId()));
	}
	
	/**
	 * Responsável por remover um evento de classificação.
	 * 
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public void remover(EventoClassificacao evento) throws NegocioException, DAOException{
		if(dao.existeClientelaAssociada(evento.getId()))
			throw new NegocioException("Não é possível remover este evento de classificação pois o mesmo está associado à uma clientela.");
		
		if(evento.getTipoProducao().getId() == TipoProducao.ARTISTICA && getDao(AcessoProducaoDao.class).existeAcessoByEventolong(evento.getId()))
			throw new NegocioException("Não é possível remover este evento de classificação pois o mesmo já possui produções liberadas para o coordenador de área.");
		
		if(evento.getTipoProducao().getId() == TipoProducao.BIBLIOGRAFICA && getDao(AcessoVeiculoPublicacaoDao.class).existeAcessoByEventolong(evento.getId()))
			throw new NegocioException("Não é possível remover este evento de classificação pois o mesmo já possui veiculos liberados para o coordenador de área.");
		
		evento.setFasesEventoArea(getGenericDao().findByField(FaseEventoArea.class, "evento.id", evento.getId()));
		
		for(FaseEventoArea fase : evento.getFasesEventoArea()){
			fase.setSituacao(null);
			getGenericDao().updateField(FaseEventoArea.class, fase.getId(), "situacao.id", null);
			
			List<SituacaoFaseEventoArea> situacoes = getGenericDao().findByField(SituacaoFaseEventoArea.class, "fase.id", fase.getId());
			
			if(ValidatorUtil.isNotEmpty(situacoes))
				remove(situacoes);
			
			remove(fase);
		}
		
		List<AnoEventoClassificacao> anos = getGenericDao().findByField(AnoEventoClassificacao.class, "evento.id", evento.getId());
		
		for (AnoEventoClassificacao ano : anos)
			remove(ano);
		
		remove(evento);
	}
	
	/**
	 * Responsável por realizar a validação de dados obrigatórios e regras de negócio.
	 * 
	 * @param evento
	 * @return
	 * @throws NegocioException 
	 */
	private void validate(EventoClassificacao evento) throws NegocioException{
		if(dao.existeEventoClassificacao(evento.getId(), evento.getNome(), evento.getTipoProducao().getId()))
			throw new NegocioException("Este Evento já existe no sistema.");
	}
	
}