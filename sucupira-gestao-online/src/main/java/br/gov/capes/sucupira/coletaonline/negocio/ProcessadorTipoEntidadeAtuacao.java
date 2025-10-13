package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Date;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.coletaonline.dominio.TipoEntidadeAtuacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve a 
 * entidade do tipo de atuação
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorTipoEntidadeAtuacao extends ProcessadorSucupira {
	
	/**
	 * Método responsável por salvar o {@link TipoEntidadeAtuacao}
	 * 
	 * @param tipoEntidadeAtuacao
	 * @throws DAOException
	 */
	public void salvar(TipoEntidadeAtuacao tipoEntidadeAtuacao) throws DAOException{
		tipoEntidadeAtuacao.setDhUltimaAlteracao(new Date());
		tipoEntidadeAtuacao.setInAtivo(true);
		save(tipoEntidadeAtuacao);
	}
	
	/**
	 * Método responsável pela alteração de {@link TipoEntidadeAtuacao}
	 * 
	 * @param tipoEntidadeAtuacao
	 * @throws DAOException
	 */
	public void alterar(TipoEntidadeAtuacao tipoEntidadeAtuacao) throws DAOException{
		tipoEntidadeAtuacao.setDhUltimaAlteracao(new Date());
		tipoEntidadeAtuacao.setDsUsuarioUltimaAlteracao(tipoEntidadeAtuacao.getDsUsuarioUltimaAlteracao());
		
		save(tipoEntidadeAtuacao);
	}
	
	/**
	 * Método responsável por remover um {@link TipoEntidadeAtuacao}
	 * 
	 * @param tipoEntidadeAtuacao
	 * @throws DAOException
	 */
	public void remover(TipoEntidadeAtuacao tipoEntidadeAtuacao) throws DAOException{
		remove(tipoEntidadeAtuacao);
	}
	
}