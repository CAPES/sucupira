package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.CoordenadorProgramaLocalDao;
import br.gov.capes.sucupira.coletaonline.dominio.CoordenadorProgramaLocal;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;


/**
 * Responsável por realizar as validações das regras de negócio que envolve a 
 * manutenção de Coordenadores Locais
 * 
 * @author Igor Linnik
 *
 */
@Stateless
public class ProcessadorCoordenadorLocal extends ProcessadorSucupira{
	
	
	/** Responsável por realizar as consultas referentes ao coordenador de programa local */
	@Inject
	private CoordenadorProgramaLocalDao coordenadorProgramaLocalDao;
	
	/**
	 * Método responsável pelo cadastro de {@link CoordenadorProgramaLocal}
	 * 
	 * @param obj
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void cadastrar(CoordenadorProgramaLocal obj) throws DAOException, NegocioException {		
		validate(obj);
		save(obj);
	}
	
	/**
	 * Método responsável pela alteração de {@link CoordenadorProgramaLocal}
	 * 
	 * @param obj
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void alterar(CoordenadorProgramaLocal obj) throws DAOException, NegocioException {		
		validate(obj);
		update(obj);
	}
	
	/**
	 * Método no qual remove um {@link CoordenadorProgramaLocal}
	 * 
	 * @param obj
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void remover(CoordenadorProgramaLocal obj) throws DAOException, NegocioException {
		validate(obj);
		obj.setDataFim(new Date());		
		update(obj);
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @param obj
	 * @throws NegocioException
	 */
	private void validate(CoordenadorProgramaLocal obj) throws NegocioException {
		
		if(coordenadorProgramaLocalDao.temCoordenadorLocalVigente(obj.getProgramaInstituicaoEnsino().getId(), obj.getId())) {
			throw new NegocioException("Já tem um Coordenador Local vigente.");
		}
		
		
		if(ValidatorUtil.isEmpty(obj.getRelacionamentoPessoa())) {			
			throw new NegocioException("Docente: Campo Obrigatório não informado.");
		}
		
		if(ValidatorUtil.isEmpty(obj.getDataInicio())) {			
			throw new NegocioException("Início da Vigência: Campo Obrigatório não informado.");
		}
		
		if(ValidatorUtil.isEmpty(obj.getDataFim())) {			
			throw new NegocioException("Fim da Vigência: Campo Obrigatório não informado.");
		}
		
		if(ValidatorUtil.isEmpty(obj.getProgramaInstituicaoEnsino())) {			
			throw new NegocioException("Instituição de Ensino: Campo Obrigatório não informado.");
		}		
		
		
	}

}
