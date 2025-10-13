package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve a situação do Discente
 * 
 * @author Daniel Cunha
 *
 */

@Stateless
public class ProcessadorSituacaoDiscente extends ProcessadorSucupira{

	/**
	 * Método que realiza o cadastro das informações da {@link DiscenteSituacao}
	 * 
	 * @param situacaoDiscente
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrar(DiscenteSituacao situacaoDiscente) throws NegocioException, DAOException{
		situacaoDiscente.setDataInicio(new Date());
		validaNome(situacaoDiscente);
		save(situacaoDiscente);
	}
	
	/**
	 * Método que atualiza as informações do {@link DiscenteSituacao} na operação de alteração
	 * 
	 * @param statusDiscente
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void alterar(DiscenteSituacao statusDiscente) throws NegocioException, DAOException{
		validaNome(statusDiscente);
		update(statusDiscente);
	}
	
	/**
	 * Realiza a ativação/desativação do status do {@link DiscenteSituacao}
	 * 
	 * @param statusDiscente
	 * @throws DAOException
	 */
	public void ativarDesativar(DiscenteSituacao statusDiscente) throws DAOException{
		update(statusDiscente);
	}
	
	/**
	 * Valida se já existe algum {@link DiscenteSituacao} com o mesmo nome, 
	 * caso exista critica e não permite cadastrar
	 * 
	 * @param obj
	 * @throws NegocioException
	 */
	public void validaNome(DiscenteSituacao obj) throws NegocioException{
		List<DiscenteSituacao> situacao = getDao(DiscenteSituacaoDao.class).findStatusDiscenteByDenominacao(obj.getDenominacao().trim());
		
		if(!ValidatorUtil.isEmpty(situacao)){
			for(DiscenteSituacao sd: situacao){
				if(sd.getId() != obj.getId())
					throw new NegocioException("Situação do discente informado(a) já existe no sistema.");
			}
		}
	}

}
