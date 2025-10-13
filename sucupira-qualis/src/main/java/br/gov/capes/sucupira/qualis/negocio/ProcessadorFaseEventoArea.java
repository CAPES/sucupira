package br.gov.capes.sucupira.qualis.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dao.SituacaoFaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.SituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve as fases de eventos/áreas.
 *
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorFaseEventoArea extends ProcessadorSucupira{
	
	private void atualizarSituacao(FaseEventoArea faseEventoArea, long idSituacaoFaseEventoArea, String justificativa) throws DAOException{
		if(ValidatorUtil.isNotEmpty(faseEventoArea)){
			
			if(ValidatorUtil.isNotEmpty(faseEventoArea.getSituacao()) 
				&& ValidatorUtil.isNotEmpty(faseEventoArea.getSituacao().getTipo())
				&& faseEventoArea.getSituacao().getTipo().getId() == idSituacaoFaseEventoArea)
				return;
			
			SituacaoFaseEventoArea situacao = new SituacaoFaseEventoArea();
			situacao.setFase(faseEventoArea);
			situacao.setTipo(new TipoSituacaoFaseEventoArea(idSituacaoFaseEventoArea));
			
			if(ValidatorUtil.isNotEmpty(justificativa))
				situacao.setJustificativa(justificativa);
			
			save(situacao);
			
			getGenericDao().updateField(FaseEventoArea.class, faseEventoArea.getId(), "situacao.id", situacao.getId());
			
			faseEventoArea.setSituacao(situacao);
		}
	}
	
	public void atualizarSituacao(AreaAvaliacao area, EventoClassificacao evento, long idSituacaoFaseEventoArea) throws DAOException{
		if(ValidatorUtil.isNotEmpty(area) && ValidatorUtil.isNotEmpty(evento)){
			FaseEventoArea faseEventoArea = getDao(FaseEventoAreaDao.class).findByAreaEvento(area.getId(), evento.getId());
			atualizarSituacao(faseEventoArea, idSituacaoFaseEventoArea, null);
		}
	}
	
	private void atualizarSituacao(AreaAvaliacao area, EventoClassificacao evento, long idSituacaoFaseEventoArea, String justificativa) throws DAOException{
		if(ValidatorUtil.isNotEmpty(area) && ValidatorUtil.isNotEmpty(evento)){
			FaseEventoArea faseEventoArea = getDao(FaseEventoAreaDao.class).findByAreaEvento(area.getId(), evento.getId());
			atualizarSituacao(faseEventoArea, idSituacaoFaseEventoArea, null);
		}
	}
	
	public void atualizaSituacaoAnterior(AreaAvaliacao area, EventoClassificacao evento) throws DAOException{
		TipoSituacaoFaseEventoArea tipo = getDao(SituacaoFaseEventoAreaDao.class).findSituacaoAnteriorASituacaoAtual(evento.getId(), area.getId());
		atualizarSituacao(area, evento, tipo.getId(), null);
	}
	
	public void atualizaSituacaoAberto(FaseEventoArea faseEventoArea) throws DAOException{
		atualizarSituacao(faseEventoArea, TipoSituacaoFaseEventoArea.ABERTO, null);
	}
	
	public void atualizaSituacaoAberto(AreaAvaliacao area, EventoClassificacao evento) throws DAOException{
		atualizarSituacao(area, evento, TipoSituacaoFaseEventoArea.ABERTO, null);
	}
	
	public void atualizaSituacaoLiberandoAcesso(FaseEventoArea faseEventoArea) throws DAOException{
		atualizarSituacao(faseEventoArea, TipoSituacaoFaseEventoArea.LIBERANDO_ACESSO, null);
	}
	
	public void atualizaSituacaoLiberandoAcesso(AreaAvaliacao area, EventoClassificacao evento) throws DAOException{
		atualizarSituacao(area, evento, TipoSituacaoFaseEventoArea.LIBERANDO_ACESSO, null);
	}
	
	public void atualizaSituacaoAguardandoLiberacaoCoordenador(FaseEventoArea faseEventoArea) throws DAOException{
		atualizarSituacao(faseEventoArea, TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_COORDENADOR, null);
	}
	
	public void atualizaSituacaoAguardandoLiberacaoCoordenador(AreaAvaliacao area, EventoClassificacao evento) throws DAOException{
		atualizarSituacao(area, evento, TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_COORDENADOR, null);
	}
	
	public void atualizaSituacaoErroLiberacaoCoordenador(FaseEventoArea faseEventoArea) throws DAOException{
		atualizarSituacao(faseEventoArea, TipoSituacaoFaseEventoArea.ERRO_LIBERACAO_COORDENADOR, null);
	}
	
	public void atualizaSituacaoErroLiberacaoCoordenador(AreaAvaliacao area, EventoClassificacao evento) throws DAOException{
		atualizarSituacao(area, evento, TipoSituacaoFaseEventoArea.ERRO_LIBERACAO_COORDENADOR, null);
	}
	
	public void atualizaSituacaoAguardandoLiberacaoConsultor(FaseEventoArea faseEventoArea) throws DAOException{
		atualizarSituacao(faseEventoArea, TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_CONSULTOR, null);
	}
	
	public void atualizaSituacaoAguardandoLiberacaoConsultor(AreaAvaliacao area, EventoClassificacao evento) throws DAOException{
		atualizarSituacao(area, evento, TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_CONSULTOR, null);
	}
	
	public void atualizaSituacaoEmClassificacao(FaseEventoArea faseEventoArea) throws DAOException{
		atualizarSituacao(faseEventoArea, TipoSituacaoFaseEventoArea.EM_CLASSIFICACAO, null);
	}
	
	public void atualizaSituacaoEmClassificacao(AreaAvaliacao area, EventoClassificacao evento) throws DAOException{
		atualizarSituacao(area, evento, TipoSituacaoFaseEventoArea.EM_CLASSIFICACAO);
	}
	
	public void atualizaSituacaoHomologada(FaseEventoArea faseEventoArea) throws DAOException{
		atualizarSituacao(faseEventoArea, TipoSituacaoFaseEventoArea.CHANCELADO, null);
	}
	
	public void atualizaSituacaoHomologada(AreaAvaliacao area, EventoClassificacao evento) throws DAOException{
		atualizarSituacao(area, evento, TipoSituacaoFaseEventoArea.CHANCELADO);
	}
	
	public void atualizaSituacaoEstornada(AreaAvaliacao area, EventoClassificacao evento, String justificativa) throws DAOException{
		atualizarSituacao(area, evento, TipoSituacaoFaseEventoArea.ESTORNADO, justificativa);
	}
	
	public void atualizaSituacaoPublicada(AreaAvaliacao area, EventoClassificacao evento) throws DAOException{
		atualizarSituacao(area, evento, TipoSituacaoFaseEventoArea.PUBLICADO);
	}
	
}