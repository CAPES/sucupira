package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.sucupira.coletaonline.dao.EditoraDao;
import br.gov.capes.sucupira.coletaonline.dominio.Editora;
import br.gov.capes.sucupira.coletaonline.dominio.TelefoneEditora;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador responsável pelas operações relativas a entidade Editora
 * @author thiagoadelino
 *
 */
@Stateless
public class ProcessadorCadastroEditora extends ProcessadorSucupira{
	
	@Inject
	EditoraDao editoraDao;

	/**
	 * Método que realiza a validação no cadastro da editora passada como parâmetro.
	 * @param e
	 * @throws NegocioException
	 */
	public void validarCadastroEditora(Editora e) throws NegocioException {
		if (e == null)
			throw new NegocioException("Dados da editora não foram preenchidos.");
		
		if (ValidatorUtil.isEmpty(e.getSiglaEditora()) || ValidatorUtil.isEmpty(e.getNomeEditora()) || ValidatorUtil.isEmpty(e.getMunicipio()) || 
				ValidatorUtil.isEmpty(e.getTipoEditora()) || ValidatorUtil.isEmpty(e.getTipoNatureza()))
			throw new NegocioException("Dados obrigatórios da editora não foram preenchidos.");
		
		if (ValidatorUtil.isEmpty(e.getId()))
			if(editoraDao.existeEditora(e.getSiglaEditora(), e.getNomeEditora(), e.getMunicipio().getId()))
				throw new NegocioException("A editora com os dados informados já existe na base de dados.");
		
		for (TelefoneEditora te : e.getTelefones()) {
			if (ValidatorUtil.isEmpty(te.getCdArea()) || ValidatorUtil.isEmpty(te.getNrTelefone()))
				throw new NegocioException("Dados obrigatórios do(s) telefone(s) da editora não foram preenchidos.");
		}
	}
	
	/**
	 * Método que realiza o cadastro da editora.
	 * @param editora
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void cadastrarEditora(Editora editora) throws DAOException, NegocioException{
		validarCadastroEditora(editora);
		saveOrUpdate(editora);
		
		if(ValidatorUtil.isNotEmpty(editora.getTelefonesRemovidos()))
			removerTelefones(editora.getTelefonesRemovidos());
		
		if(ValidatorUtil.isNotEmpty(editora.getTelefones()))
			salvarTelefones(editora.getTelefones(), editora);
	}
	
	public void validarRemoverEditora(Editora e) throws DAOException, NegocioException {
		if (e == null)
			throw new NegocioException("Dados da editora não foram preenchidos.");
	}
	
	/**
	 * Método que realiza a remoção de uma editora.
	 * @param editora
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void removerEditora(Editora e) throws DAOException, NegocioException {
		validarRemoverEditora(e);
		
		removerTelefones(e.getTelefones());
		remove(e);
	}
	
	/**
	 * Método que realiza a remoção dos telefones passados como parâmetro.
	 * @param telefones
	 * @throws DAOException
	 */
	private void removerTelefones(List<TelefoneEditora> telefones) throws DAOException{
		for(TelefoneEditora te: telefones){
			remove(te);
		}
	}

	/**
	 * Método que realiza a persistência dos telefones passados como parâmetro, e os associam a editora.
	 * @param telefones
	 * @param editora
	 * @throws DAOException
	 */
	private void salvarTelefones(List<TelefoneEditora> telefones, Editora editora) throws DAOException{
		for(TelefoneEditora te: telefones){
			te.setEditora(editora);
			te.setCdPais(Telefone.CD_PAIS_BRASIL);
			saveOrUpdate(te);
		}
	}
}
