package br.gov.capes.sucupira.indicadores.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.indicadores.dao.FaseEventoGlosaAreaDao;
import br.gov.capes.sucupira.indicadores.dao.SituacaoFaseEventoGlosaAreaDao;
import br.gov.capes.sucupira.indicadores.dominio.EventoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.FaseEventoGlosaArea;
import br.gov.capes.sucupira.indicadores.dominio.SituacaoFaseEventoGlosaArea;
import br.gov.capes.sucupira.indicadores.dominio.TipoSituacaoFaseEventoGlosaArea;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve as fases de eventos/áreas de glosa.
 *
 * @author Alysson Lima
 *
 */
@Stateless
public class ProcessadorFaseEventoGlosaArea extends ProcessadorSucupira{

	private void atualizarSituacao(FaseEventoGlosaArea faseEventoGlosaArea, long idSituacaoFaseEventoGlosaArea, String justificativa) throws DAOException{
		if(ValidatorUtil.isNotEmpty(faseEventoGlosaArea)){
			
			if(ValidatorUtil.isNotEmpty(faseEventoGlosaArea.getSituacao()) 
				&& ValidatorUtil.isNotEmpty(faseEventoGlosaArea.getSituacao().getTipo())
				&& faseEventoGlosaArea.getSituacao().getTipo().getId() == idSituacaoFaseEventoGlosaArea)
				return;
			
			SituacaoFaseEventoGlosaArea situacao = new SituacaoFaseEventoGlosaArea();
			situacao.setFase(faseEventoGlosaArea);
			situacao.setTipo(new TipoSituacaoFaseEventoGlosaArea(idSituacaoFaseEventoGlosaArea));
			
			if(ValidatorUtil.isNotEmpty(justificativa))
				situacao.setJustificativa(justificativa);
			
			save(situacao);
			
			getGenericDao().updateField(FaseEventoGlosaArea.class, faseEventoGlosaArea.getId(), "situacao.id", situacao.getId());
			
			faseEventoGlosaArea.setSituacao(situacao);
		}
	}
	
	public void atualizarSituacao(AreaAvaliacao area, EventoGlosa evento, long idSituacaoFaseEventoGlosaArea) throws DAOException{
		if(ValidatorUtil.isNotEmpty(area) && ValidatorUtil.isNotEmpty(evento)){
			FaseEventoGlosaArea faseEventoGlosaArea = getDao(FaseEventoGlosaAreaDao.class).findByAreaEvento(area.getId(), evento.getId());
			atualizarSituacao(faseEventoGlosaArea, idSituacaoFaseEventoGlosaArea, null);
		}
	}
	
	private void atualizarSituacao(AreaAvaliacao area, EventoGlosa evento, long idSituacaoFaseEventoGlosaArea, String justificativa) throws DAOException{
		if(ValidatorUtil.isNotEmpty(area) && ValidatorUtil.isNotEmpty(evento)){
			FaseEventoGlosaArea faseEventoGlosaArea = getDao(FaseEventoGlosaAreaDao.class).findByAreaEvento(area.getId(), evento.getId());
			atualizarSituacao(faseEventoGlosaArea, idSituacaoFaseEventoGlosaArea, null);
		}
	}
	
	public void atualizaSituacaoAnterior(AreaAvaliacao area, EventoGlosa evento) throws DAOException{
		TipoSituacaoFaseEventoGlosaArea tipo = getDao(SituacaoFaseEventoGlosaAreaDao.class).findSituacaoAnteriorASituacaoAtual(evento.getId(), area.getId());
		atualizarSituacao(area, evento, tipo.getId(), null);
	}
	
	public void atualizaSituacaoAberto(FaseEventoGlosaArea faseEventoArea) throws DAOException{
		atualizarSituacao(faseEventoArea, TipoSituacaoFaseEventoGlosaArea.ABERTO, null);
	}
	
	public void atualizaSituacaoAberto(AreaAvaliacao area, EventoGlosa evento) throws DAOException{
		atualizarSituacao(area, evento, TipoSituacaoFaseEventoGlosaArea.ABERTO, null);
	}
	
	public void atualizaSituacaoLiberadoCoordenador(FaseEventoGlosaArea faseEventoArea) throws DAOException{
		atualizarSituacao(faseEventoArea, TipoSituacaoFaseEventoGlosaArea.LIBERADO_COORDENADOR, null);
	}
	
	public void atualizaSituacaoLiberadoCoordenador(AreaAvaliacao area, EventoGlosa evento) throws DAOException{
		atualizarSituacao(area, evento, TipoSituacaoFaseEventoGlosaArea.LIBERADO_COORDENADOR, null);
	}
	
	public void atualizaSituacaoLiberadoConsultor(FaseEventoGlosaArea faseEventoArea) throws DAOException{
		atualizarSituacao(faseEventoArea, TipoSituacaoFaseEventoGlosaArea.LIBERADO_CONSULTOR, null);
	}
	
	public void atualizaSituacaoLiberadoConsultor(AreaAvaliacao area, EventoGlosa evento) throws DAOException{
		atualizarSituacao(area, evento, TipoSituacaoFaseEventoGlosaArea.LIBERADO_CONSULTOR, null);
	}
	
	public void atualizaSituacaoGlosado(FaseEventoGlosaArea faseEventoArea) throws DAOException{
		atualizarSituacao(faseEventoArea, TipoSituacaoFaseEventoGlosaArea.GLOSADO, null);
	}
	
	public void atualizaSituacaoGlosado(AreaAvaliacao area, EventoGlosa evento) throws DAOException{
		atualizarSituacao(area, evento, TipoSituacaoFaseEventoGlosaArea.GLOSADO, null);
	}
	
	public void atualizaSituacaoHomologado(FaseEventoGlosaArea faseEventoArea) throws DAOException{
		atualizarSituacao(faseEventoArea, TipoSituacaoFaseEventoGlosaArea.HOMOLOGADO, null);
	}
	
	public void atualizaSituacaoHomologado(AreaAvaliacao area, EventoGlosa evento) throws DAOException{
		atualizarSituacao(area, evento, TipoSituacaoFaseEventoGlosaArea.HOMOLOGADO, null);
	}
}
