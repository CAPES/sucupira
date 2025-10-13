package br.gov.capes.sucupira.pcn.negocio.concluirProposta;

import java.util.Date;

import javax.ejb.EJB;
import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorCoordenadorPrograma;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado pela conclusão da proposta de programa, salvando um novo coordenador para o programa 
 * @author Jusabe Samuel
 */
@Stateless
public class ProcessadorConcluirPropostaCoordenador extends ProcessadorSucupira{

	@EJB
	private ProcessadorCoordenadorPrograma processadorCoordenador;
	
	/**
	 * Cadastra um novo coordenador para o programa e a IES principal da proposta
	 * @param propostaPrograma
	 * @param programa
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrarCoordenador(PropostaPrograma propostaPrograma, Programa programa) throws NegocioException, DAOException{
		
		PropostaInstituicaoEnsino propostaIesPrincipal = getDao(PropostaInstituicaoEnsinoDao.class).findPrincipalByProposta(propostaPrograma.getId());
		
		//Se já existe o coordenador, então vai embora
		if(isExisteCoordenadorVigente(programa, propostaIesPrincipal.getInstituicao())){
			return;
		}
		
		CoordenadorPrograma coordenador = new CoordenadorPrograma();
		coordenador.setPrograma(programa);
		coordenador.setRelacionamento(new RelacionamentoPessoa());
		coordenador.getRelacionamento().setSubPapel(new PapelPessoa());
		coordenador.getRelacionamento().getSubPapel().setPessoa(propostaPrograma.getPessoa());
		coordenador.setInicioVigencia(new Date());
		
		processadorCoordenador.cadastrar(coordenador, propostaIesPrincipal.getInstituicao());
	}

	/**
	 * Verifica se já existe um coordenador vigente para o programa a IES
	 * @param programa
	 * @param instituicaoEnsino
	 * @return
	 */
	private boolean isExisteCoordenadorVigente(Programa programa, InstituicaoEnsino instituicaoEnsino) {

		CoordenadorPrograma coordenadorAtual = getDao(CoordenadorProgramaDao.class).findCoordenadorProgramaVigenteByProgramaIes(programa.getId(), instituicaoEnsino.getId(), null);
		if(coordenadorAtual != null){
			return true;
		}
		
		return false;
	}
	
}
