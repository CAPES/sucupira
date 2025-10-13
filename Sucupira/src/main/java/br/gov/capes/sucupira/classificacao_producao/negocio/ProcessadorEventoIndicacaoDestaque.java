package br.gov.capes.sucupira.classificacao_producao.negocio;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.negocio.IProcessador;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoAno;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoSubtipo;
import br.gov.capes.sucupira.classificacao_producao.dto.EventoIndicacaoDestaqueDto;
import br.gov.capes.sucupira.classificacao_producao.validador.EventoIndicacaoDestaqueValidador;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;

@Stateless
public class ProcessadorEventoIndicacaoDestaque implements IProcessador<EventoIndicacaoDestaqueDto>{

	@Inject
	private SubtipoProducaoDao subtipoProducaoDao;
	
	@Inject
	private EventoIndicacaoDestaqueValidador validador;
	
	@Inject
	private EventoIndicacaoDestaqueDao dao;
	
	public void cadastro(EventoIndicacaoDestaqueDto entidade) throws NegocioException {
		validador.validaCadastro(entidade);
		
		EventoIndicacaoDestaque evento = entidade.dtoToDominio();
		
		try {
			dao.save(evento);
		} catch (DAOException e) {
			throw new NegocioException("Ocorreu um erro ao salvar o evento de indicação de destaque informado.", e);
		}
		
		cadastraEventoIndicacaoAnoBase(evento);
		
		cadastraEventoIndicacaoSubtipo(evento);
	}


	public void altera(EventoIndicacaoDestaqueDto entidade) throws NegocioException {
		validador.validaAlteracao(entidade);
		
		EventoIndicacaoDestaque evento = entidade.dtoToDominio();
		
		try {
			dao.save(evento);
		} catch (DAOException e) {
			throw new NegocioException("Ocorreu um erro ao alterar o evento de indicação de destaque informado.", e);
		}
		
		alteraEventoIndicacaoAnoBase(evento);
		
		alteraEventoIndicacaoSubtipo(evento);
	}
	
	public void remove(EventoIndicacaoDestaqueDto entidade) throws NegocioException {
		validador.validaRemocao(entidade);
		
		EventoIndicacaoDestaque evento = entidade.dtoToDominio();
		
		List<EventoIndicacaoAno> anosBase = dao.findEventoIndicacaoAnoByEventoIndicacaoId(evento.getId());
		for (EventoIndicacaoAno anoBase : anosBase) {
			anoBase.setEventoDestaqueId(anoBase.getEvento().getId());
		}
		
		List<EventoIndicacaoSubtipo> subtiposBase = dao.findEventoIndicacaoSubtipoByEventoIndicacaoId(evento.getId());
		for (EventoIndicacaoSubtipo subtipoBase : subtiposBase) {
			subtipoBase.setEventoDestaqueId(subtipoBase.getEvento().getId());
			subtipoBase.setTipoProducaoId(subtipoBase.getTipoProducao().getId());
			subtipoBase.setSubtipoProducaoId(subtipoBase.getSubtipoProducao().getId());
		}
		
		try {
			dao.deleteAno(anosBase);
			dao.deleteSubtipo(subtiposBase);
			dao.remove(evento);			
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao remover o evento de indicação de destaque informado.", e);
		}
	}
	
	private void cadastraEventoIndicacaoSubtipo(EventoIndicacaoDestaque evento) throws NegocioException {
		if (ValidatorUtil.isNotEmpty(evento.getSubtipos())) {
			List<SubtipoProducao> subtipos = subtipoProducaoDao.findAll();
			
			for (EventoIndicacaoSubtipo subtipo : evento.getSubtipos()) {
				subtipo.setEventoDestaqueId(evento.getId());
				
				subtipo.setEvento(null);
				subtipo.setTipoProducao(null);
				subtipo.setSubtipoProducao(null);
				
				for (SubtipoProducao subtp : subtipos) {
					if (subtp.getId() == subtipo.getSubtipoProducaoId()) {
						subtipo.setSubtipoProducaoId(subtp.getId());
						subtipo.setTipoProducaoId(subtp.getTipo().getId());
					}
				}
			}
			
			try {
				dao.persistSubtipo(evento.getSubtipos());
			} catch (DAOException e) {
				e.printStackTrace();
				throw new NegocioException("Ocorreu um erro ao salvar as associações do evento de indicação de destaque com os subtipos de produção informado.", e);
			}
		}
	}

	private void cadastraEventoIndicacaoAnoBase(EventoIndicacaoDestaque evento) throws NegocioException {
		for (EventoIndicacaoAno ano : evento.getAnos()) {
			ano.setId(0);
			ano.setEventoDestaqueId(evento.getId());
			ano.setEvento(null);
		}
		
		try {
			dao.persistAno(evento.getAnos());
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao salvar as associações do evento de indicação de destaque com os anos-base informado.", e);
		}
	}

	private void alteraEventoIndicacaoSubtipo(EventoIndicacaoDestaque evento) throws NegocioException {
		List<EventoIndicacaoSubtipo> subtiposBase = dao.findEventoIndicacaoSubtipoByEventoIndicacaoId(evento.getId());
		if (ValidatorUtil.isNotEmpty(evento.getSubtipos())) {
			
			List<EventoIndicacaoSubtipo> subtiposAdicao = new ArrayList<EventoIndicacaoSubtipo>();
			List<EventoIndicacaoSubtipo> subtiposExclusao = new ArrayList<EventoIndicacaoSubtipo>();
			for (EventoIndicacaoSubtipo subtipo : evento.getSubtipos()) {
				
				boolean existe = false;
				for (EventoIndicacaoSubtipo subtipoBase : subtiposBase) {
					if (subtipoBase.getSubtipoProducao().getId() == subtipo.getSubtipoProducaoId()) {
						existe = true;
						break;
					}
				}
				
				if (!existe) {
					subtiposAdicao.add(subtipo);
				}
			}
			for (EventoIndicacaoSubtipo subtipoBase : subtiposBase) {
				
				boolean existe = false;
				for (EventoIndicacaoSubtipo subtipo : evento.getSubtipos()) {
					if (subtipoBase.getSubtipoProducao().getId() == subtipo.getSubtipoProducaoId()) {
						subtipo.setId(1);
						existe = true;
						break;
					}
				}
				
				if (!existe) {
					subtipoBase.setEventoDestaqueId(subtipoBase.getEvento().getId());
					subtipoBase.setTipoProducaoId(subtipoBase.getTipoProducao().getId());
					subtipoBase.setSubtipoProducaoId(subtipoBase.getSubtipoProducao().getId());
					subtipoBase.setTipoProducao(null);
					subtipoBase.setSubtipoProducao(null);
					subtipoBase.setEvento(null);
					subtiposExclusao.add(subtipoBase);
				}
			}
			
			List<SubtipoProducao> subtipos = subtipoProducaoDao.findAll();
			
			for (EventoIndicacaoSubtipo subtipo : subtiposAdicao) {
				subtipo.setEventoDestaqueId(evento.getId());
				
				subtipo.setEvento(null);
				subtipo.setTipoProducao(null);
				subtipo.setSubtipoProducao(null);
				
				for (SubtipoProducao subtp : subtipos) {
					if (subtp.getId() == subtipo.getSubtipoProducaoId()) {
						subtipo.setSubtipoProducaoId(subtp.getId());
						subtipo.setTipoProducaoId(subtp.getTipo().getId());
					}
				}
			}
			
			try {
				if (!subtiposExclusao.isEmpty())
					dao.deleteSubtipo(subtiposExclusao);
				
				if (!subtiposAdicao.isEmpty())
					dao.persistSubtipo(subtiposAdicao);
			} catch (DAOException e) {
				e.printStackTrace();
				throw new NegocioException("Ocorreu um erro ao salvar as associações do evento de indicação de destaque com os subtipos de produção informado.", e);
			}
		} else if (!subtiposBase.isEmpty()) {
			try {
				dao.deleteSubtipo(subtiposBase);
			} catch (DAOException e) {
				e.printStackTrace();
				throw new NegocioException("Ocorreu um erro ao salvar as associações do evento de indicação de destaque com os subtipos de produção informado.", e);
			}
		}
	}

	private void alteraEventoIndicacaoAnoBase(EventoIndicacaoDestaque evento) throws NegocioException {
		List<EventoIndicacaoAno> anosBase = dao.findEventoIndicacaoAnoByEventoIndicacaoId(evento.getId());
		List<EventoIndicacaoAno> anosAdicao = new ArrayList<EventoIndicacaoAno>();
		List<EventoIndicacaoAno> anosExclusao = new ArrayList<EventoIndicacaoAno>();
		for (EventoIndicacaoAno ano : evento.getAnos()) {
			
			boolean existe = false;
			for (EventoIndicacaoAno anoBase : anosBase) {
				if (anoBase.getAnoBase() == ano.getAnoBase()) {
					ano.setEventoDestaqueId(evento.getId());
					ano.setEvento(null);
					anosAdicao.add(ano);
					existe = true;
					break;
				}
			}
			
			if (!existe) {
				ano.setEventoDestaqueId(evento.getId());
				ano.setEvento(null);
				anosAdicao.add(ano);
			}
		}
		for (EventoIndicacaoAno anoBase : anosBase) {
			
			boolean existe = false;
			for (EventoIndicacaoAno ano : evento.getAnos()) {
				if (anoBase.getAnoBase() == ano.getAnoBase()) {
					existe = true;
					break;
				}
			}
			
			if (!existe) {
				anoBase.setEventoDestaqueId(evento.getId());
				anoBase.setEvento(null);
				anosExclusao.add(anoBase);
			}
		}
		
		try {
			if (!anosExclusao.isEmpty())
				dao.deleteAno(anosExclusao);
			
			if (!anosAdicao.isEmpty())
				dao.persistAno(anosAdicao);
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao salvar as associações do evento de indicação de destaque com os anos-base informado.", e);
		}
	}
	
}
