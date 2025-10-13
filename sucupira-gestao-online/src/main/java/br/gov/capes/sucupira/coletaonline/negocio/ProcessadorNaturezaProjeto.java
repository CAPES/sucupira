package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.sucupira.coletaonline.dao.NaturezaProjetoDao;
import br.gov.capes.sucupira.coletaonline.dominio.NaturezaProjeto;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve a 
 * natureza do projeto
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorNaturezaProjeto extends ProcessadorSucupira{
	
	/** Responsável pelas consultas referentes a Natureza de Projeto */
	@Inject
	private NaturezaProjetoDao dao;

	/**
	 * Método responsável por salvar a {@link NaturezaProjeto}
	 * 
	 * @param obj
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void salvar(NaturezaProjeto obj) throws DAOException, NegocioException {
		if(obj.getNome().length() >= 3)
			obj.setSigla(obj.getNome().substring(0, 3));
		else
			obj.setSigla(obj.getNome());

		NaturezaProjeto natBanco = dao.existeNaturezaByName(obj.getNome());
		if(natBanco != null)
			throw new NegocioException(MensagensArquitetura.CAMPO_JA_INFORMADO, "Natureza de Projeto");
		
		obj.setDataInicio(new Date());
		
		save(obj);
	}
	
	/**
	 * Método responsável pela alteração de uma {@link NaturezaProjeto}
	 * 
	 * @param obj
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void alterar(NaturezaProjeto obj) throws DAOException, NegocioException {
		if(obj.getNome().length() >= 3)
			obj.setSigla(obj.getNome().substring(0, 3));
		else
			obj.setSigla(obj.getNome());
		
		NaturezaProjeto natBanco = dao.existeNaturezaByName(obj.getNome());
		if(natBanco != null && natBanco.getId() != obj.getId())
			throw new NegocioException(MensagensArquitetura.CAMPO_JA_INFORMADO, "Natureza de Projeto");
		
		update(obj);
	}
	
	/**
	 * Ativa ou Desativa as {@link NaturezaProjeto}
	 * 
	 * @param obj
	 * @throws DAOException
	 */
	public void ativarDesativar(NaturezaProjeto obj) throws DAOException {
		update(obj);
	}
}
