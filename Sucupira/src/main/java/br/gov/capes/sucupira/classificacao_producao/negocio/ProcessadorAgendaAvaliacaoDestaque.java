package br.gov.capes.sucupira.classificacao_producao.negocio;

import java.util.List;

import javax.annotation.Resource;
import javax.ejb.Stateless;
import javax.transaction.UserTransaction;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.classificacao_producao.dominio.AgendaAvaliacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.ConsultorAgendaDestaque;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorAgendaAvaliacaoDestaque extends ProcessadorSucupira {

	@Resource
	private UserTransaction userTransaction;

	public void salvarAgendaDestaque(AgendaAvaliacaoDestaque agendaDestaque, List<ConsultorAgendaDestaque> listConsultoresARemover) throws DAOException {
		
		for (ConsultorAgendaDestaque consultorRemover : listConsultoresARemover) {
			remove(consultorRemover);
		}
		
		saveOrUpdate(agendaDestaque);		
		
		for (ConsultorAgendaDestaque consultor : agendaDestaque.getConsultores()) {
			consultor.setAgendaDestaque(agendaDestaque);
			saveOrUpdate(consultor);
			
		}
		
	}

	public void remover(AgendaAvaliacaoDestaque agenda) throws DAOException {

		removeConsultores(agenda.getConsultores());
		remove(agenda);

	}

	public void removeConsultores(List<ConsultorAgendaDestaque> consultores) throws DAOException {

		for (ConsultorAgendaDestaque consultor : consultores) {
			if (consultor.getId() > 0)
				remove(consultor);

		}

	}

}
