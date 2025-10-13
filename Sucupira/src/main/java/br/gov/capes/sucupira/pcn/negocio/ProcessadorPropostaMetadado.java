package br.gov.capes.sucupira.pcn.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dominio.PropostaConteudoMetadado;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve os 
 * metadados vinculados à proposta
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorPropostaMetadado extends ProcessadorSucupira{
	
	/**
	 * Responsável por cadastrar os metadados
	 * 
	 * @param conteudoMetadado
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrar(List<PropostaConteudoMetadado> conteudoMetadado) throws NegocioException, DAOException{
		validate();
		
		for(PropostaConteudoMetadado conteudo : conteudoMetadado){
			conteudo.setDhInicio(new Date());
			conteudo.setDhFim(null);
			
			// Pergunta Sim/Não sem conteúdo adicional
			if (conteudo.getDetalhe().isInHabilitaConteudo() && ValidatorUtil.isEmpty(conteudo.getDetalhe().getDescricao())) {
				if (conteudo.getDetalhe().isInRespostaSim())
					conteudo.setConteudo("SIM");
				else
					conteudo.setConteudo("NÃO");
			}
			
			// Pergunta Sim/Não com conteúdo adicional
			if (conteudo.getDetalhe().isInHabilitaConteudo() && ValidatorUtil.isNotEmpty(conteudo.getDetalhe().getDescricao()))
				if (!conteudo.getDetalhe().isInRespostaSim())
					conteudo.setConteudo("  ");
			
			// Verificação para evitar restrição de conteúdo nulo
			if(conteudo.getConteudo().isEmpty())
				conteudo.setConteudo("  ");
			
			saveOrUpdate(conteudo);
		}
	}
	
	/**
	 * Responsável por validar os dados dos metadados
	 * 
	 * @throws NegocioException
	 */
	private void validate() throws NegocioException{
		
	}

}
