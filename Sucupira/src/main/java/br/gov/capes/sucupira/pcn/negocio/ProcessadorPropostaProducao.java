package br.gov.capes.sucupira.pcn.negocio;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.componente.ComponenteFormulario;
import br.gov.capes.sucupira.pcn.dominio.PropostaItemValorProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaProducaoAutor;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve as 
 * produções vinculadas à proposta
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorPropostaProducao extends ProcessadorSucupira{
	
	@Inject
	private ComponenteFormulario compFormulario;
	
	/**
	 * Responsável por cadastrar as produções intelectuais da proposta
	 * 
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public void cadastrar(PropostaPrograma proposta) throws NegocioException, DAOException{

	}
	
	/**
	 * Método que salva/atualiza uma lista dos autores da produção
	 * @param PropostaProducaoAutor
	 * @throws DAOException
	 * */
	
	public void cadastrarPropostaProducaoAutores(List<PropostaProducaoAutor> autores) throws DAOException{
		for(PropostaProducaoAutor aa: autores)
			cadastrarPropostaProducaoAutor(aa);
	}
	
	/**
	 * Método que realiza o cadastro da PropostaProducaoAutor
	 * @param PropostaProducaoAutor
	 * @throws DAOExecption
	 * */
	
	public void cadastrarPropostaProducaoAutor(PropostaProducaoAutor autor) throws DAOException{
		saveOrUpdate(autor);
	}
	
	/**
	 * Método que salva/atualiza uma lista de produções
	 * 
	 * @param producoes
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void cadastrarProducoes(List<PropostaProducao> producoes) throws DAOException, NegocioException {
		for(PropostaProducao pp: producoes)
			cadastrarProducao(pp);
	}
	
	/**
	 * Método que realia o cadastro da produção intelectual
	 * 
	 * @param producao
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void cadastrarProducao(PropostaProducao producao) throws DAOException, NegocioException{
		
		if (ValidatorUtil.isEmpty(producao.getItens()))
			throw new NegocioException("O formulário informado não possui itens preenchidos.");
		
		saveOrUpdate(producao);
		
		if(!ValidatorUtil.isEmpty(producao.getItens())){
			for(PropostaItemValorProducao item : producao.getItensMap().values()){
				item.setProducao(producao);
				saveOrUpdate(item);
			}
		}
	}
	
	/**
	 * Método responsável por remover o Autor Proposta Produção
	 * @param producao
	 * @thrwos DAOException
	 * */
	public void removeAutorProposta(PropostaProducaoAutor autor) throws DAOException{
		if(autor.getId()>0)
			remove(autor);
	}
	
	
	/**
	 * Método que remove a produção intelectual
	 * 
	 * @param producao
	 * @throws DAOException
	 */
	public void removeProducao(PropostaProducao producao) throws DAOException{
		if(!ValidatorUtil.isEmpty(producao)){
			producao.setItens(getGenericDao().findByField(PropostaItemValorProducao.class, "producao.id", producao.getId()));
			List<PropostaProducaoAutor> autores = new ArrayList<PropostaProducaoAutor>();
			autores=(getGenericDao().findByField(PropostaProducaoAutor.class, "propostaProducao.id", producao.getId()));
			for(PropostaProducaoAutor autor : autores){
				if(autor.getId()>0)
					remove(autor);
			}
			for(PropostaItemValorProducao item : producao.getItens())
				if(item.getId() > 0)
					remove(item);
			
			remove(producao);
		}
	}
	
	public void removerProducoes(List<PropostaProducao> listaProducoes) throws DAOException {
		if (ValidatorUtil.isNotEmpty(listaProducoes)) {
			List<Long> idsProducoes = SucupiraUtil.getIdsObjetos(listaProducoes);
			
			getGenericDao().remove(PropostaProducaoAutor.class, "propostaProducao.id", idsProducoes);
			getGenericDao().remove(PropostaItemValorProducao.class, "producao.id", idsProducoes);
			getGenericDao().remove(PropostaProducao.class, "id", idsProducoes);
		}
	}
}