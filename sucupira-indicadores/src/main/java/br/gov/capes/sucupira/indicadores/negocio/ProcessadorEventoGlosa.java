package br.gov.capes.sucupira.indicadores.negocio;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.negocio.ProcessadorCadastro;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.indicadores.dao.EventoGlosaDao;
import br.gov.capes.sucupira.indicadores.dominio.AnoEventoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.EventoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.FaseEventoGlosaArea;
import br.gov.capes.sucupira.indicadores.dominio.SituacaoFaseEventoGlosaArea;

/**
 * Processador responsável pelas operações do evento de glosa
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorEventoGlosa extends ProcessadorCadastro {
	
	@Inject
	private ProcessadorFaseEventoGlosaArea processadorFaseEventoGlosaArea;
	
	@Inject
	private EventoGlosaDao dao;
	
	/**
	 * Cadastra um novo evento de glosa
	 * @param evento
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void cadastrar(EventoGlosa evento, List<AreaAvaliacao> areas, List<AnoEventoGlosa> anos) throws DAOException, NegocioException{
		evento.setNome(evento.getNome().trim());
		evento.setDescricao(evento.getDescricao().trim());
		
		validate(evento, anos);
		
		evento.setEvento(new Evento(Evento.GLOSA));
		
		save(evento);
		
		List<FaseEventoGlosaArea> fases = new ArrayList<FaseEventoGlosaArea>();
		
		for(AreaAvaliacao area : areas){
			FaseEventoGlosaArea fase = new FaseEventoGlosaArea();
			fase.setEvento(evento);
			fase.setArea(area);
			fases.add(fase);
		}
		
		save(fases);
		
		for(FaseEventoGlosaArea fase : fases)
			processadorFaseEventoGlosaArea.atualizaSituacaoAberto(fase);
		
		for(AnoEventoGlosa a: anos)
			a.setEvento(evento);
		
		save(anos);
		
	}
	
	/**
	 * Remove um evento de glosa
	 * @param evento
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public void remover(EventoGlosa evento) throws NegocioException, DAOException{
		
		validateRemover(evento);
				
		evento.setFasesEventoArea(getGenericDao().findByField(FaseEventoGlosaArea.class, "evento.id", evento.getId()));
		
		for(FaseEventoGlosaArea fase : evento.getFasesEventoArea()){
			fase.setSituacao(null);
			getGenericDao().updateField(FaseEventoGlosaArea.class, fase.getId(), "situacao.id", null);
			
			List<SituacaoFaseEventoGlosaArea> situacoes = getGenericDao().findByField(SituacaoFaseEventoGlosaArea.class, "fase.id", fase.getId());
			
			if(ValidatorUtil.isNotEmpty(situacoes))
				remove(situacoes);
			
			remove(fase);
		}
				
		List<AnoEventoGlosa> anos = getGenericDao().findByField(AnoEventoGlosa.class, "evento.id", evento.getId());
		
		for (AnoEventoGlosa ano : anos)
			remove(ano);
		
		
		remove(evento);		
	}
	
	/**
	 * Altera um evento de glosa
	 * @param evento
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void alterar(EventoGlosa evento, List<AreaAvaliacao> areas, List<AnoEventoGlosa> anos, List<AnoEventoGlosa> anosRemovidos) throws DAOException, NegocioException{
		evento.setNome(evento.getNome().trim());
		evento.setDescricao(evento.getDescricao().trim());
		
		validate(evento, anos);
		
		update(evento);
		
		if(!anosRemovidos.isEmpty())
			remove(anosRemovidos);
				
		for(AnoEventoGlosa a: anos)
			a.setEvento(evento);
		
		save(anos);
		
		//Remove as áreas
		for(FaseEventoGlosaArea fase : evento.getFasesEventoArea()){
			if(!areas.contains(fase.getArea())){
				fase.setSituacao(null);
				getGenericDao().updateField(FaseEventoGlosaArea.class, fase.getId(), "situacao.id", null);
				
				List<SituacaoFaseEventoGlosaArea> situacoes = getGenericDao().findByField(SituacaoFaseEventoGlosaArea.class, "fase.id", fase.getId());
				
				if(ValidatorUtil.isNotEmpty(situacoes))
					remove(situacoes);
				
				remove(fase);
			}
		}
		
		//Adiciona novas áreas
		List<FaseEventoGlosaArea> fases = new ArrayList<FaseEventoGlosaArea>();
		for(AreaAvaliacao area : areas){
			if(!evento.getAreas().contains(area)){
				FaseEventoGlosaArea fase = new FaseEventoGlosaArea();
				fase.setEvento(evento);
				fase.setArea(area);
				fases.add(fase);
			}
		}
		
		save(fases);
		
		for(FaseEventoGlosaArea fase : fases)
			processadorFaseEventoGlosaArea.atualizaSituacaoAberto(fase.getArea(), fase.getEvento());
		
		evento.setFasesEventoArea(getGenericDao().findByField(FaseEventoGlosaArea.class, "id_evento_glosa", evento.getId()));
		
	}
		
	private void validate(EventoGlosa e, List<AnoEventoGlosa> anos) throws NegocioException, DAOException {
		
		List<Integer> anoInt = new ArrayList<Integer>();
		for(AnoEventoGlosa a: anos)
			anoInt.add(a.getAno());
		
		if (dao.existeEventoGlosaByNome(e))
			throw new NegocioException("Já existe um Evento de Glosa com o nome informado.");
		
		if (dao.existeEventoGlosaByAnoPeriodo(e, anoInt))
			throw new NegocioException("Já existe um Evento de Glosa para o ano base e período selecionado");
		
	}
	
	private void validateRemover(EventoGlosa e) throws NegocioException{
		
		if (dao.existeHistoricoByEvento(e.getId()))
			throw new NegocioException("Não é possível remover o evento, pois já existe(m) operação(ões) realizada(s) neste evento");
		
	}

}