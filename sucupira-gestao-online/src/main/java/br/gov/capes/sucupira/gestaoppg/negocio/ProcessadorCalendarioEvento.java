package br.gov.capes.sucupira.gestaoppg.negocio;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaDetalhePeriodoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Entidade responsável por realizar as validações de regra de negócio referentes ao Calendário 
 * de Evento
 * 
 * @author Mário Melo
 *
 */
@Stateless
public class ProcessadorCalendarioEvento extends ProcessadorSucupira {
	
	@Inject
	private CalendarioEventoDao daoCalendarioEvento;
	
	/**
	 * Método responsável no ajuste da hora no calendário
	 * 
	 * @param calendario
	 */
	private void setarHoraCalendario(CalendarioEvento calendario){
		
		if(ValidatorUtil.isNotEmpty(calendario.getHoraInicial()) && ValidatorUtil.isNotEmpty(calendario.getHoraFinal())){
				
			String horaMinutosInicio = CalendarUtil.getHoraMinutosSegundos(calendario.getHoraInicial());
			String horaMinutosFinal = CalendarUtil.getHoraMinutosSegundos(calendario.getHoraFinal());
				
			calendario.setDataInicial(CalendarUtil.setHoraMinutosSegundos(calendario.getDataInicial(), horaMinutosInicio));
			calendario.setDataFinal(CalendarUtil.setHoraMinutosSegundos(calendario.getDataFinal(), horaMinutosFinal));
				
		}
		else{
			calendario.setDataInicial(CalendarUtil.setHoraMinutosSegundos(calendario.getDataInicial(), "00:00:00"));
			calendario.setDataFinal(CalendarUtil.setHoraMinutosSegundos(calendario.getDataFinal(), "23:59:59"));
		}
	}
	
	/**
	 * Responsável por salvar um calendário evento
	 * 
	 * @param calendario
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void salvar(CalendarioEvento calendario) throws DAOException, NegocioException{
		validateCalendario(calendario);
		
		setarHoraCalendario(calendario);
		
		save(calendario);
		
	}

	/**
	 * Verifica e validas os campos obrigatórios em calendário
	 * 
	 * @param calendario
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void validateCalendario(CalendarioEvento calendario) throws NegocioException, DAOException{
		Integer anoBase = null;
		if(calendario.getEvento()!= null && (calendario.getEvento().isColetaInformacao() || calendario.getEvento().isQualis())) {
			anoBase = calendario.getAnoBase();
		}
		
		if(daoCalendarioEvento.existeCalendario(calendario.getDataInicial(), calendario.getDataFinal(), calendario.getEvento().getId(), calendario.getId(),anoBase))
			throw new NegocioException("Não é possível cadastrar um novo calendário, pois ainda existe um calendário vigente.");
	}
	/**
	 * Responsável por alterar um calendário de evento
	 * 
	 * @param calendario
	 * @param areasRemovidas
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void alterar(CalendarioEvento calendario) throws DAOException, NegocioException{
		
		setarHoraCalendario(calendario);
		validateCalendario(calendario);
		
		update(calendario);
		
	}
	
	/**
	 * Responsável por remover um calendário de evento
	 * 
	 * @param calendario
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void remover(CalendarioEvento calendario) throws DAOException, NegocioException{
					
		if (getDao(CalendarioEventoDao.class).getQtdPropProgramaByCalendario(calendario.getId()) > 0)
			throw new NegocioException("O calendário não pode ser removido, pois existe(m) proposta(s) de curso novo submetidas nele.");
		else if (getDao(CalendarioEventoDao.class).getQtdProjetosMinterDinterByCalendario(calendario.getId()) > 0)
			throw new NegocioException("O calendário não pode ser removido, pois existe(m) projetos(s) de minter e/ou dinter submetidos nele.");
		else if(getDao(ClientelaDetalhePeriodoDao.class).findByCalendario(calendario.getId()).size() > 0)
			throw new NegocioException("O calendário não pode ser removido, pois ele está vinculado a uma ou mais clientelas.");						
		
		remove(calendario);
	}
	
	/**
	 * Responsável por ativar ou desativar um calendário de evento
	 * 
	 * @param calendario
	 * @throws DAOException
	 */
	public void ativarDesativar(CalendarioEvento calendario) throws DAOException{
		update(calendario);
	}
	
}
