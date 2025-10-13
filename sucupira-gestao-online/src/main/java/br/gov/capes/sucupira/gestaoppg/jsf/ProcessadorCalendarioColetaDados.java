package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.negocio.ProcessadorCadastro;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioColetaDadosDao;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaDetalhePeriodoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioColetaDados;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;

/**
 * Processador para cuidar do sabe e das regras de negócio do {@link CalendarioColetaDados} 
 * @author Jusabe Samuel
 */
@Stateless
public class ProcessadorCalendarioColetaDados extends ProcessadorCadastro{

	@Inject
	private CalendarioColetaDadosDao calendarioColetaDao;
	
	@Inject
	private ClientelaDetalhePeriodoDao clientelaDetalhePeriodoDao;
	
	/**
	 * Valida os campos informados para o cadastro ou alteração {@link CalendarioColetaDados}
	 * @param calendario
	 * @throws NegocioException
	 */
	private void validateCadastrar(CalendarioColetaDados calendario) throws NegocioException{
		if(calendario == null)
			throw new NegocioException("Dados do calendário de coletas não preenchido.");
		
		if (ValidatorUtil.isEmpty(calendario.getDenominacao()) || ValidatorUtil.isEmpty(calendario.getAnoBase()) || ValidatorUtil.isEmpty(calendario.getEvento()))
			throw new NegocioException("Dados obrigatórios do calendário não foram preeenchidos");
		
		List<CalendarioColetaDados> calendarios = calendarioColetaDao.findGeral(null, calendario.getAnoBase());
		for(CalendarioColetaDados c : calendarios){
			if(c.getId() != calendario.getId()){
				throw new NegocioException("Já existe um calendário de coleta de dados para o ano base informado.");
			}
		}
	}
	
	/**
	 * Cadastra ou altera um {@link CalendarioColetaDados}
	 * @param calendario
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrar(CalendarioColetaDados calendario) throws NegocioException, DAOException {
		validateCadastrar(calendario);
		preencherDadosObrigatoriosNaoInformados(calendario);
		save(calendario);
	}

	/**
	 * Preencher os dados default para esse tipo de calendário
	 * @param calendario
	 */
	private void preencherDadosObrigatoriosNaoInformados(CalendarioColetaDados calendario) {
		if(calendario.getId() == 0){
			calendario.setDataInicial(new Date());
			calendario.setDataFinal(new Date());
		}
		calendario.setPublico(true);
		calendario.setDataExclusao(null);
	}

	private void validateRemover(CalendarioColetaDados calendario) throws NegocioException {
		List<ClientelaDetalhePeriodo> clientelas = clientelaDetalhePeriodoDao.findByCalendario(calendario.getId());
		if(!clientelas.isEmpty()){
			throw new NegocioException("O calendário não pode ser removido, pois possui associação com clientelas.");
		}
	}
	/**
	 * Remove um {@link CalendarioColetaDados}
	 * @param calendario
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void remover(CalendarioColetaDados calendario) throws NegocioException, DAOException {
		validateRemover(calendario);
		remove(calendario);
	}

}
