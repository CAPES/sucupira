package br.gov.capes.sucupira.qualis.negocio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.qualis.dao.ClientelaQualisDao;
import br.gov.capes.sucupira.qualis.dao.ConsultorSubtipoProducaoDao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dominio.ClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.ComissaoClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.ConsultorSubtipoProducao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve as clientelas do qualis.
 *
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorClientelaQualis extends ProcessadorSucupira{
	
	@Inject
	private ClientelaQualisDao dao;
	
	/**
	 * Responsável por cadastrar uma clientela do qualis.
	 * 
	 * @param clientela
	 * @param consultores
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	public void cadastrar(ClientelaQualis clientela, List<RelacionamentoPessoa> consultores) throws NegocioException, DAOException{
		validate(clientela);
		
		save(clientela);
		
		Collection<ComissaoClientelaQualis> comissaoQualis = new ArrayList<ComissaoClientelaQualis>();
		
		for(RelacionamentoPessoa c : consultores){
			ComissaoClientelaQualis consultor = new ComissaoClientelaQualis();
			consultor.setClientela(clientela);
			consultor.setRelacionamento(c);
			consultor.setAcessoClientela(true);
			comissaoQualis.add(consultor);
		}
		
		save(comissaoQualis);
	}
	
	/**
	 * Responsável por alterar uma clientela do qualis.
	 * 
	 * @param clientela
	 * @param consultores
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	public void alterar(ClientelaQualis clientela, Map<RelacionamentoPessoa, Boolean> consultores) throws NegocioException, DAOException{
		validate(clientela);
		
		update(clientela);
		List<ConsultorSubtipoProducao> consultoresSubtipo = getDao(ConsultorSubtipoProducaoDao.class).findByClientela(clientela.getId());
		
		List<ComissaoClientelaQualis> comissaoRemocao = new ArrayList<ComissaoClientelaQualis>();
		List<ConsultorSubtipoProducao> consultoresRemocao = new ArrayList<ConsultorSubtipoProducao>();
		
		//Remove os consultores da comissão
		for(ComissaoClientelaQualis c : clientela.getComissao()){
			if(consultores.containsKey(c.getRelacionamento()))
				getGenericDao().updateField(ComissaoClientelaQualis.class, c.getId(), "acessoClientela", consultores.get(c.getRelacionamento()));
			else if(c.getClientela().getIdEventoSAE() == clientela.getIdEventoSAE()){
				comissaoRemocao.add(c);
				for (ConsultorSubtipoProducao cst : consultoresSubtipo){
					if (cst.getConsultor().getId() == c.getId())
						consultoresRemocao.add(cst);
				}
			}
		}
		
		if(ValidatorUtil.isNotEmpty(consultoresRemocao))
			remove(consultoresRemocao);
		if(ValidatorUtil.isNotEmpty(comissaoRemocao))
			remove(comissaoRemocao);
		
		List<ComissaoClientelaQualis> comissaoConsultores = new ArrayList<ComissaoClientelaQualis>();
		
		//Adiciona novos consultores à comissão
		List<RelacionamentoPessoa> relacionamentosComissao = clientela.getRelacionamentosComissao();
		for(RelacionamentoPessoa r : consultores.keySet()){
			if(consultores.get(r) && !relacionamentosComissao.contains(r)){
				ComissaoClientelaQualis consultor = new ComissaoClientelaQualis();
				consultor.setClientela(clientela);
				consultor.setRelacionamento(r);
				consultor.setAcessoClientela(true);
				comissaoConsultores.add(consultor);
			}
		}
		
		save(comissaoConsultores);
		
		clientela.setComissao(getGenericDao().findByField(ComissaoClientelaQualis.class, "clientela.id", clientela.getId()));
	}
	
	/**
	 * Responsável por remover uma clientela do qualis.
	 * 
	 * @param clientela
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public void remover(ClientelaQualis clientela) throws NegocioException, DAOException{
		if(dao.verificaRemocaoClientela(clientela.getEvento().getId(), clientela.getArea().getId(), clientela.getEvento().getTipoProducao().getId()))
			throw new NegocioException("Não é possível remover a Agenda/Clientela Qualis selecionada.");
		
		clientela.setComissao(getGenericDao().findByField(ComissaoClientelaQualis.class, "clientela.id", clientela.getId()));
		
		if(clientela.getEvento().getTipoProducao().isArtistica()){
			List<ConsultorSubtipoProducao> consultorSubtipo = getDao(ConsultorSubtipoProducaoDao.class).findIdsByClientela(clientela.getId());
			if(ValidatorUtil.isNotEmpty(consultorSubtipo))
				remove(consultorSubtipo);
		}
		
		if(ValidatorUtil.isNotEmpty(clientela.getComissao()))
			remove(clientela.getComissao());
		
		remove(clientela);
	}
	
	/**
	 * Responsável por realizar a validação de dados obrigatórios e regras de negócio.
	 * 
	 * @param clientela
	 * @return
	 * @throws NegocioException 
	 */
	private void validate(ClientelaQualis clientela) throws NegocioException{
		if(dao.existeClientelaQualis(clientela.getId(), clientela.getEvento().getId(), clientela.getArea().getId()))
			throw new NegocioException("Já existe uma clientela agendada para este Evento de Classificação e Área de Avaliação.");
		
		if(!getDao(EventoClassificacaoDao.class).existePeriodoContido(clientela.getEvento().getId(), clientela.getDataInicial(), clientela.getDataFinal()))
			throw new NegocioException("O período da clientela deve está contido no período do evento de classificação associado.");
	}
	
}