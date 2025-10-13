package br.gov.capes.sucupira.coletaonline.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.gestaoppg.dominio.RegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve o regime letivo
 * 
 * @author Daniel Cunha
 *
 */
@Stateless
public class ProcessadorRegimeLetivo extends ProcessadorSucupira{

	/**
	 * Cadastra os regimes letivos e seu respectivo {@link TipoRegimeLetivo}
	 * 
	 * @param tipoRegimeLetivo
	 * @throws DAOException
	 */
	public void cadastrarRegimeLetivo(TipoRegimeLetivo tipoRegimeLetivo) throws DAOException{
		save(tipoRegimeLetivo);
		
		for(int i =1; i<=tipoRegimeLetivo.getQuantidadeOcorrenciasAnual().intValue(); i++){
			RegimeLetivo regimeLetivo = new RegimeLetivo();
			
			regimeLetivo.setTipoRegimeLetivo(tipoRegimeLetivo);
			regimeLetivo.setCodigoRegimeLetivo(i);
			
			save(regimeLetivo);
		}
	}
	
	/**
	 * Altera um {@link TipoRegimeLetivo}
	 * 
	 * @param obj
	 * @param usuario
	 * @throws DAOException
	 */
	public void alterar(TipoRegimeLetivo obj) throws DAOException{
		update(obj);
	}
	
}
