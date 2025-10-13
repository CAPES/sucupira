package br.gov.capes.sucupira.lattes.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.sucupira.lattes.dominio.CurriculoErroAtualizacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorCurriculoErroAtualizacao extends ProcessadorSucupira {
	
	public long cadastrar(Pessoa pessoa, String usuario, String motivo) {
		
		CurriculoErroAtualizacao er = new CurriculoErroAtualizacao();
		
		er.setDataErro(new Date());
		er.setPessoa(pessoa);
		er.setMotivo(motivo);
		er.setDhUltimaAlteracao(new Date());
		er.setDsUsuarioUltimaAlteracao(usuario);
		
		try {
			save(er);
			return er.getId();
		} catch (DAOException e) {
			e.printStackTrace();
		}
		
		return 0;
	}
	
	/**
	 * Remover todos os erros de uma pessoa
	 * @param pessoa
	 * @throws DAOException
	 */
	public void remover(Pessoa pessoa) throws DAOException {
		List<CurriculoErroAtualizacao> errosAtualizacao = getGenericDao().findByField(CurriculoErroAtualizacao.class, "pessoa.id", pessoa.getId());
		
		if (ValidatorUtil.isNotEmpty(errosAtualizacao))
			remove(errosAtualizacao);
	}
	
	/**
	 * Remove todos os erros de uma pessoa para um determinado motivo
	 * @param pessoa
	 * @param motivo
	 * @throws DAOException
	 */
	public void remover(Pessoa pessoa, String motivo) throws DAOException {
		
		List<CurriculoErroAtualizacao> errosAtualizacao = getGenericDao().findByFields(CurriculoErroAtualizacao.class, 
																				new String[] {"pessoa.id", "motivo"}, 
																				new Object[] {pessoa.getId(), motivo});
		
		if (ValidatorUtil.isNotEmpty(errosAtualizacao))
			remove(errosAtualizacao);		
	}
	
	

}
