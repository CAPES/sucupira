package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.List;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteAfastamento;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador responsável por realizar o processamento e persistência do 
 * afastamento para o Docente
 * 
 * @author Thiago Adelino
 *
 */
@Stateless
public class ProcessadorAfastamentoDocente extends ProcessadorSucupira{

	
	/**
	 * Valida o cadastro ou alteração de um afastamento
	 * 
	 * @param docAfastamento
	 * @param afastamentos
	 * @throws NegocioException
	 */
	public void validate(DocenteAfastamento docAfastamento, List<DocenteAfastamento> afastamentos) throws NegocioException{
		
		for(DocenteAfastamento da : afastamentos){
			if(da.getId() != docAfastamento.getId()){
				
				if(ValidatorUtil.existeConcomitancia(docAfastamento.getDataInicioAfastamento(), docAfastamento.getDataFimAfastamento(), da.getDataInicioAfastamento(), da.getDataFimAfastamento()))
					throw new NegocioException("Não pode haver afastamentos com períodos concomitantes.");
			}
		}
	}
	
	/**
	 * Cadastra ou altera um afastamento para o docente
	 * 
	 * @param docenteAfastamento
	 * @param afastamentos
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void cadastrarAlterar(DocenteAfastamento docenteAfastamento, List<DocenteAfastamento> afastamentos) throws DAOException, NegocioException{
		
		validate(docenteAfastamento, afastamentos);

		docenteAfastamento.setMotivoAfastamento(getGenericDao().findByPrimaryKey(docenteAfastamento.getMotivoAfastamento()));
		
		if(docenteAfastamento.getMotivoAfastamento().isEstagioPosDoutoralOuSenior())
			docenteAfastamento.setIesAfastamento(getGenericDao().findByPrimaryKey(docenteAfastamento.getIesAfastamento()));
		else
			docenteAfastamento.setIesAfastamento(null);
		
		save(docenteAfastamento);
		
		if(!afastamentos.contains(docenteAfastamento))
			afastamentos.add(docenteAfastamento);
		else
			afastamentos.set(afastamentos.indexOf(docenteAfastamento), docenteAfastamento);
	}
	
	/**
	 * Remove um docente afastamento
	 * 
	 * @param docenteAfastamento
	 * @throws DAOException
	 */
	public void remover(DocenteAfastamento docenteAfastamento) throws DAOException{
		remove(docenteAfastamento);
	}
}
