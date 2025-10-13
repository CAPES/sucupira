package br.gov.capes.eleicao.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.eleicao.dominio.Eleitor;
import br.gov.capes.eleicao.dominio.Indicacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve as indicações de coordenadores de área.
 *
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorIndicarCoordenadorArea extends ProcessadorSucupira{
	
	/**
	 * Responsável por cadastrar as indicações de coordenador de área.
	 * 
	 * @param pessoaEleitor
	 * @param indicacoes
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	public void cadastrar(Eleitor pessoaEleitor, List<Indicacao> indicacoes, List<Indicacao> indicacoesRemovidas) throws NegocioException, DAOException{
		validate(pessoaEleitor, indicacoes);
		
		if(ValidatorUtil.isNotEmpty(indicacoesRemovidas)){
			for(Indicacao indicacaoRemovida : indicacoesRemovidas){
				if(ValidatorUtil.isNotEmpty(indicacaoRemovida))
					remove(indicacaoRemovida);
			}
		}
		
		if(ValidatorUtil.isNotEmpty(indicacoes)){
			for(Indicacao indicacao : indicacoes){
				if(ValidatorUtil.isEmpty(indicacao.getDataCadastro()))
					indicacao.setDataCadastro(new Date());
				indicacao.setAtivo(true);
			}
			save(indicacoes);
		}
	}
	
	/**
	 * Responsável por realizar a validação de dados obrigatórios e regras de negócio.
	 * 
	 * @param pessoaEleitor
	 * @param indicacoes
	 * @throws NegocioException
	 */
	private void validate(Eleitor pessoaEleitor, List<Indicacao> indicacoes) throws NegocioException{
		if((indicacoes.size() < pessoaEleitor.getGrupo().getQtdMinIndicacoes() && indicacoes.size() > pessoaEleitor.getGrupo().getQtdMaxIndicacoes()))
			throw new NegocioException("Deverão ser indicados no mínimo " + pessoaEleitor.getGrupo().getQtdMinIndicacoes() + " e no máximo " + pessoaEleitor.getGrupo().getQtdMaxIndicacoes() + " docentes.");
			
		else if(indicacoes.size() > pessoaEleitor.getGrupo().getQtdMaxIndicacoes())
			throw new NegocioException("Indique no máximo " + pessoaEleitor.getGrupo().getQtdMaxIndicacoes() + " docentes.");
	}
	
}