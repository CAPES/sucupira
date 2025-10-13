package br.gov.capes.sucupira.gestaoppg.negocio;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaDetalhePeriodoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio da Clientela do Envio do Coleta
 * @author Jusabe Samuel
 */
@Stateless
public class ProcessadorClientelaEnvioColeta extends ProcessadorSucupira{
	
	@Inject
	private ClientelaDetalhePeriodoDao dao;
	
	@Inject
	private ClientelaProgramaDao clientelaProgramaDao;
	
	/**
	 * Responsável por fazer a validação das regras de negócio da clientela
	 * 
	 * @param clientela
	 * @throws NegocioException
	 */
	private void validate(ClientelaDetalhePeriodo clientela) throws NegocioException{
		/* Verifica se já existe uma clientela associada a um programa, dentro do período informado. */
		List<ClientelaDetalhePeriodo> clientelasFromDB = dao.findGeralAtivo(clientela.getDataInicio(), 
																			clientela.getDataFim(), 
																			clientela.getCalendario().getId(), 
																			SucupiraUtil.getIdsObjetos(clientela.getClientelaPrograma(), "programa.id"));
		for(ClientelaDetalhePeriodo clientelaDB : clientelasFromDB){
			if(clientelaDB.getId() != clientela.getId()){
				throw new NegocioException("Já existe uma clientela associada para um ou mais programas, dentro do período informado.");
			}
		}
	}
	
	/**
	 * Responsável por realizar o cadastro ou alteração da clientela
	 * @param clientela
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	public void cadastrarOuAlterar(ClientelaDetalhePeriodo clientela) throws NegocioException, DAOException{
		validate(clientela);
		
		save(clientela);
		
		saveListaClientelaPrograma(clientela);
	}

	/**
	 * Atualiza a lista dos programas presentes na clientela
	 * @param clientela
	 * @throws DAOException
	 */
	private void saveListaClientelaPrograma(ClientelaDetalhePeriodo clientela) throws DAOException {
		HashSet<ClientelaPrograma> listaParaRemover = clientelaProgramaDao.findGeralNotInClientelaPrograma(clientela.getId(), SucupiraUtil.getIdsObjetos(clientela.getClientelaPrograma()));
		
		if(isNotEmpty(listaParaRemover)){
			remove(listaParaRemover);
		}
		
		List<ClientelaPrograma> listaParaSerSalva = new ArrayList<>();
		
		for(ClientelaPrograma clientelaPrograma : clientela.getClientelaPrograma()){
			if(clientelaPrograma.getId() == 0){
				clientelaPrograma.setClientela(clientela);
				clientelaPrograma.setCalendario(clientela.getCalendario());
				listaParaSerSalva.add(clientelaPrograma);
			}
		}
		
		save(listaParaSerSalva);
	}
	
	/**
	 * Responsável por remover uma clientela
	 * 
	 * @param clientela
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	public void remover(ClientelaDetalhePeriodo clientela) throws NegocioException, DAOException{
		
		if(FacadeFabricaDao.getFabricaColeta().getAddProgramaDao().existeEnvioParaClientelaDetalhePeriodo(clientela.getId())){
			throw new NegocioException("Não foi possível remover esta clientela, pois há um ou mais programas que enviaram o coleta usando a mesma.");
		}
		
		genericDao.remove(ClientelaPrograma.class, "clientela", clientela);
		
		remove(clientela);
	}
	
}
