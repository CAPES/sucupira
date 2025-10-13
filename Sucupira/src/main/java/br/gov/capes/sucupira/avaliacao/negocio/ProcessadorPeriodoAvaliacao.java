package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacaoCalendario;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por persistir os dados de Período de Avaliação 
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorPeriodoAvaliacao extends ProcessadorSucupira {

	/** Responsável pelas consultas de período de avaliação */
	@Inject
	private PeriodoAvaliacaoDao periodoAvaliacaoDao;
	
	public void cadastrar(PeriodoAvaliacao periodoAvaliacao) throws DAOException, NegocioException {
		validateCadastrar(periodoAvaliacao);
		
		periodoAvaliacao.setDtCadastro(new Date());
		periodoAvaliacaoDao.save(periodoAvaliacao);
		
		if (ValidatorUtil.isNotEmpty(periodoAvaliacao.getCalendarioEventosRemovidos())) {
			for (CalendarioEvento calendarioEvento : periodoAvaliacao.getCalendarioEventosRemovidos()) {
				PeriodoAvaliacaoCalendario pacRemovido = periodoAvaliacaoDao.findPeriodoAvaliacaoCalendario(periodoAvaliacao.getId(), calendarioEvento.getId());
				
				if(ValidatorUtil.isNotEmpty(pacRemovido))
					remove(pacRemovido);
			}
		}
		
		if (ValidatorUtil.isNotEmpty(periodoAvaliacao.getCalendarioEventos())) {
			for (CalendarioEvento calendarioEvento : periodoAvaliacao.getCalendarioEventos()) {
				PeriodoAvaliacaoCalendario pac = periodoAvaliacaoDao.findPeriodoAvaliacaoCalendario(periodoAvaliacao.getId(), calendarioEvento.getId());
				
				if(ValidatorUtil.isEmpty(pac)){
					PeriodoAvaliacaoCalendario periodoCalendario = new PeriodoAvaliacaoCalendario();
					
					periodoCalendario.setCalendarioEvento(calendarioEvento);
					periodoCalendario.setPeriodoAvaliacao(periodoAvaliacao);
					
					periodoAvaliacaoDao.save(periodoCalendario);
				}
			}
		}
	}
	
	/**
	 * Método responsável pela remoção de períodos de avaliação
	 *  
	 * @param periodoAvaliacao
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void remover(PeriodoAvaliacao periodoAvaliacao) throws DAOException, NegocioException {
		validateRemover(periodoAvaliacao);

		periodoAvaliacao = periodoAvaliacaoDao.findByPrimaryKey(periodoAvaliacao);
		
		for (PeriodoAvaliacaoCalendario pCalendario : periodoAvaliacao.getPeriodosAvaliacaoCanlendario())
			periodoAvaliacaoDao.remove(pCalendario);
		periodoAvaliacaoDao.remove(periodoAvaliacao);
	}
	
	public void validateRemover(PeriodoAvaliacao periodoAvaliacao) throws NegocioException {
		List<CalendarioEvento> calendariosPeriodo = periodoAvaliacaoDao.findCalendarios(periodoAvaliacao.getId());
		
		for (CalendarioEvento calendario : calendariosPeriodo) {
			if(calendario.getDataFinal().before(new Date()))
				throw new NegocioException("O período de avaliação não pode ser removido, pois ele já se encontra fechado.");
		}

		if(periodoAvaliacaoDao.existeEtapaAssociada(periodoAvaliacao.getId()))
			throw new NegocioException("O período de avaliação não pode ser removido, pois ele está atualmente em uso.");
	}
	
	/**
	 * Método responsável por validar o cadastro do período de avaliação
	 * 
	 * @param periodoAvaliacao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	private void validateCadastrar(PeriodoAvaliacao periodoAvaliacao) throws NegocioException, DAOException{
		if(periodoAvaliacao == null)
			throw new NegocioException("Dados do período de avaliação não preenchidos");
		
		if(ValidatorUtil.isEmpty(periodoAvaliacao.getNmPeriodoAvaliacao()) || ValidatorUtil.isEmpty(periodoAvaliacao.getTipoAvaliacao())
				|| (((periodoAvaliacao.getTipoAvaliacao().isPrograma()) || (periodoAvaliacao.getTipoAvaliacao().isQualis())) && ValidatorUtil.isEmpty(periodoAvaliacao.getCalendarioEventos())))
			throw new NegocioException("Dados Obrigatórios não preenchidos");
		
		if(periodoAvaliacaoDao.existePeriodoAvaliacao(periodoAvaliacao.getId(), periodoAvaliacao.getNmPeriodoAvaliacao(), periodoAvaliacao.getTipoAvaliacao().getId()))
			throw new NegocioException("Já existe um período de avaliação cadastrado com esse nome para este tipo de avaliação.");
		
		if(periodoAvaliacaoDao.existeEtapaAssociada(periodoAvaliacao.getId()))
			throw new NegocioException("O tipo de avaliação deste período não pode ser alterado, pois este período está atualmente em uso.");
	}
	
}