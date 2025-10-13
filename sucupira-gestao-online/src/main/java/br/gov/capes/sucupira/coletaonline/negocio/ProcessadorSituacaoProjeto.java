package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.sucupira.coletaonline.dao.SituacaoProjetoDao;
import br.gov.capes.sucupira.coletaonline.dominio.SituacaoProjeto;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve a situação do projeto
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorSituacaoProjeto extends ProcessadorSucupira{

	/** Responsável pelas consultas referente a situação do projeto */
	@Inject
	private SituacaoProjetoDao dao;

	/**
	 * Método responsável por salvar uma {@link SituacaoProjeto}
	 * 
	 * @param obj
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void salvar(SituacaoProjeto obj) throws DAOException, NegocioException {
		obj.setSigla(obj.getNome().substring(0, 3));
		
		SituacaoProjeto natBanco = dao.existeSituacaoByName(obj.getNome());
		if(natBanco != null)
			throw new NegocioException(MensagensArquitetura.CAMPO_JA_INFORMADO, "Situação de Projeto de Pesquisa");
		
		obj.setDataInicio(new Date());
		
		save(obj);
	}
	
	/**
	 * Método responsável pela alteração de {@link SituacaoProjeto}
	 * 
	 * @param obj
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void alterar(SituacaoProjeto obj) throws DAOException, NegocioException {
		obj.setSigla(obj.getNome().substring(0, 3));
		
		SituacaoProjeto natBanco = dao.existeSituacaoByName(obj.getNome());
		if(natBanco != null && natBanco.getId() != obj.getId())
			throw new NegocioException(MensagensArquitetura.CAMPO_JA_INFORMADO, "Situação de Projeto de Pesquisa");
		
		update(obj);
	}
	
	/**
	 * Ativa ou Desativa uma {@link SituacaoProjeto}
	 * 
	 * @param obj
	 * @throws DAOException
	 */
	public void ativarDesativar(SituacaoProjeto obj) throws DAOException {
		update(obj);
	}
}
