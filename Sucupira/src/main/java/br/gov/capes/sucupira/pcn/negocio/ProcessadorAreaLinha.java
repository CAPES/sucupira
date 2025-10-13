package br.gov.capes.sucupira.pcn.negocio;

import java.util.List;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaLinhaPesquisa;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaProjetoPesquisa;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve 
 * as áreas de concentração e linhas de pesquisa vinculadas à proposta
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorAreaLinha extends ProcessadorSucupira{
	

	/**
	 * Método que realiza o cadastro/alteração de uma linha de pesquisa presente na proposta
	 * 
	 * @param linhaPesquisa
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void cadastrarAlterarLinha(PropostaLinhaPesquisa linhaPesquisa) throws DAOException, NegocioException{
		validateCadastroAlteracaoLinha(linhaPesquisa);
		save(linhaPesquisa);
	}
	
	/**
	 * Método que remove uma linha presente na proposta
	 * 
	 * @param linhaPesquisa
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void removerLinha(PropostaLinhaPesquisa linhaPesquisa) throws DAOException, NegocioException{
		validateRemocaoLinha(linhaPesquisa);
		if(linhaPesquisa.getId() > 0)
			remove(linhaPesquisa);
	}
	
	/**
	 * Método que valida o cadastro/alteração de uma linha de pesquisa
	 * 
	 * @param linhaPesquisa
	 * @throws DAOException 
	 */
	private void validateCadastroAlteracaoLinha(PropostaLinhaPesquisa linhaPesquisa) throws NegocioException, DAOException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		List<PropostaLinhaPesquisa> linhas = getGenericDao().findByFields(PropostaLinhaPesquisa.class, 
				new String[]{"nome", "propostaPrograma.id"}, 
				new Object[]{linhaPesquisa.getNome(), linhaPesquisa.getPropostaPrograma().getId()});
		
		PropostaLinhaPesquisa plp = new PropostaLinhaPesquisa();
		
		if(!ValidatorUtil.isEmpty(linhas)){
			plp = linhas.get(0);
			
			if(plp.getNome().toUpperCase().equals(linhaPesquisa.getNome().toUpperCase()) && plp.getId() != linhaPesquisa.getId()){
				erros.addErro("A linha de pesquisa " + linhaPesquisa.getNome() + " já foi adicionada.");
			}
			getGenericDao().detach(plp);
		}
		if(!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	/**
	 * Método que valida a remoção de uma linha de pesquisa da proposta
	 * 
	 * @param linhaPesquisa
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	private void validateRemocaoLinha(PropostaLinhaPesquisa linhaPesquisa) throws NegocioException, DAOException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if(!ValidatorUtil.isEmpty(getGenericDao().findByField(PropostaProjetoPesquisa.class, "propostaLinha.id", linhaPesquisa.getId()))){
			erros.addErro("Esta linha de pesquisa está associada a um projeto de pesquisa.");
		}
		if(!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	/**
	 * Método que realiza o cadastro/alteração de uma área de concentração presente na proposta
	 * 
	 * @param linhaPesquisa
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void cadastrarAlterarArea(PropostaAreaConcentracao area) throws DAOException, NegocioException{
		validateCadastroAlteracaoArea(area);
		getGenericDao().clearSession();
		save(area);
	}
	
	/**
	 * Método que remove uma área de concentração presente na proposta
	 * 
	 * @param linhaPesquisa
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void removerArea(PropostaAreaConcentracao area) throws DAOException, NegocioException{
		validateRemocaoArea(area);
		if(area.getId() > 0)
			remove(area);
	}
	
	/**
	 * Método que valida o cadastro/alteração de uma área de concentração
	 * 
	 * @param linhaPesquisa
	 * @throws DAOException 
	 */
	private void validateCadastroAlteracaoArea(PropostaAreaConcentracao area) throws NegocioException, DAOException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		List<PropostaAreaConcentracao> areas = getGenericDao().findByFields(PropostaAreaConcentracao.class, 
				new String[]{"nome", "propostaPrograma.id"}, 
				new Object[]{area.getNome(), area.getPropostaPrograma().getId()});
		
		PropostaAreaConcentracao pac = new PropostaAreaConcentracao();
		
		if(!ValidatorUtil.isEmpty(areas)){
			pac = areas.get(0);
			
			if(pac.getNome().toUpperCase().equals(area.getNome().toUpperCase()) && pac.getId() != area.getId()){
				erros.addErro("A área de concentração " + area.getNome() + " já foi adicionada.");
			}
		}
		if(!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	/**
	 * Método que valida a remoção de uma área de concentração da proposta
	 * 
	 * @param linhaPesquisa
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	private void validateRemocaoArea(PropostaAreaConcentracao area) throws NegocioException, DAOException {
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if(!ValidatorUtil.isEmpty(getGenericDao().findByField(PropostaLinhaPesquisa.class, "areaConcentracao.id", area.getId()))){
			erros.addErro("Esta área de concentração está associada a uma linha de pesquisa.");
		}
		
		if(!ValidatorUtil.isEmpty(getGenericDao().findByFields(PropostaAreaConcCurso.class, 
				new String[]{"propostaArea.id", "propostaPrograma.id"}, 
				new Object[]{area.getId(), area.getPropostaPrograma().getId()}))){
			erros.addErro("Esta área de concentração está associada a um curso.");
		}
		
		if(!ValidatorUtil.isEmpty(getGenericDao().findByFields(PropostaAreaConcDisciplina.class, 
				new String[]{"areaConcCurso.propostaArea.id"}, 
				new Object[]{area.getId()}))){
			erros.addErro("Esta área de concentração está associada a uma disciplina.");
		}
		if(!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	/**
	 * Responsável por cadastrar as áreas de concentração e linhas de pesquisa
	 * 
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public void cadastrar(PropostaPrograma proposta) throws NegocioException, DAOException{

	}
	
}