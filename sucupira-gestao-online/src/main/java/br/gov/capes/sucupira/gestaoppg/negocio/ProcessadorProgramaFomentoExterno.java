package br.gov.capes.sucupira.gestaoppg.negocio;

import java.util.Date;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.corporativo.dominio.ProgramaFomento;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaFomentoExternoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador que realiza as validações de regra de negócio referente ao programa de 
 * fomento externo
 * 
 * @author
 *
 */

@Stateless
public class ProcessadorProgramaFomentoExterno extends ProcessadorSucupira{
	
	/**
	 * Valida as regras de negócio do {@link ProgramaFomentoExterno}
	 * 
	 * @param progFormentoExterno
	 * @return
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public void validate(ProgramaFomentoExterno progFormentoExterno) throws NegocioException, DAOException{
		ProgramaFomentoExterno progAux = getDao(ProgramaFomentoExternoDao.class).findProgramaFomentoExternoByFinanciador(progFormentoExterno.getFinanciador().getId(), progFormentoExterno.getNmProgramaExterno());
		
		ListaMensagemNegocio listaNegocios = new ListaMensagemNegocio();
		
		if( progAux != null && progAux.getId() != progFormentoExterno.getId())
			listaNegocios.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Programa de fomento");
		
		if(progFormentoExterno.getFinanciador().getPessoa().getId() == ParametroHelper.getInstance().getParametroLong(ParametrosGerais.ID_PESSOA_CAPES))
			listaNegocios.addErro("O financiador CAPES não é permitido.");
		
		if(!listaNegocios.isEmpty())
			throw new NegocioException(listaNegocios);
	}
	
	/**
	 * Método responsável por cadastrar um {@link ProgramaFomentoExterno}
	 * 
	 * @param programaFomentoExterno
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void salvarProgramaFomentoExterno(ProgramaFomentoExterno programaFomentoExterno) throws DAOException, NegocioException{
		validate(programaFomentoExterno);
		
		programaFomentoExterno.setDataInicio(new Date());
		
		ProgramaFomento programaFomento = new ProgramaFomento();
		save(programaFomento);
		
		programaFomentoExterno.setId(programaFomento.getId());
		programaFomentoExterno.setProgramaFomento(programaFomento);
		getGenericDao().persist(programaFomentoExterno);
		
//		getDao(ProgramaFomentoPostgresDao.class).saveProgramaFomento(programaFomento);
	}
	
	/**
	 * Método responsável por alterar um {@link ProgramaFomentoExterno}
	 * 
	 * @param programaFomentoExterno
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void alterarProgramaFomentoExterno(ProgramaFomentoExterno programaFomentoExterno) throws DAOException, NegocioException{
		validate(programaFomentoExterno);
		getGenericDao().clearSession();
		getGenericDao().update(programaFomentoExterno);
	}
	
	/**
	 * Método responsável por ativar ou desativar um {@link ProgramaFomentoExterno}
	 * 
	 * @param programaFomentoExterno
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void ativarDesativarProgFomentoExterno(ProgramaFomentoExterno programaFomentoExterno) throws NegocioException, DAOException{
		validateAtivarDesativar(programaFomentoExterno);
		
		if(programaFomentoExterno.getDataFim() == null)
			programaFomentoExterno.setDataFim(new Date());
		else
			programaFomentoExterno.setDataFim(null);
		
		update(programaFomentoExterno);
	}

	/**
	 * Método responsável por validar a ativação ou desativação do {@link ProgramaFomentoExterno}
	 * 
	 * @param programaFomentoExterno
	 * @throws NegocioException
	 */
	private void validateAtivarDesativar(ProgramaFomentoExterno programaFomentoExterno) throws NegocioException {
		if(programaFomentoExterno.getDataFim() == null){
			if(!getDao(ProgramaFomentoExternoDao.class).findDependenciaFinanciadorPrograma(programaFomentoExterno.getFinanciador().getId(), false, TipoSituacao.DESATIVADO).isEmpty())
				throw new NegocioException("Não é possível desativar este programa, pois ele possui associação com financiador(es) utilizado(s) em programa(s).");
		}
	}
}
