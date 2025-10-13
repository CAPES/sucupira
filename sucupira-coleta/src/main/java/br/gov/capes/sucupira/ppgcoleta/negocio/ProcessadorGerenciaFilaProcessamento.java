package br.gov.capes.sucupira.ppgcoleta.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dao.FilaProcessamentoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.FilaProcessamento;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador que gerencia a fila de processamento
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorGerenciaFilaProcessamento extends ProcessadorSucupira{

	/**
	 * Responsável por adicionar o programa a fila de processamento do coleta
	 * @param clientelaPrograma
	 * @param coordenador
	 * @param emailCoordenador
	 * @param loginCoordenador
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public FilaProcessamento addProgramaFilaProcessamento(ClientelaPrograma clientelaPrograma, CoordenadorPrograma coordenador, String emailCoordenador, String loginCoordenador) throws DAOException, NegocioException {
		validate(clientelaPrograma.getPrograma(), emailCoordenador);
		
		FilaProcessamento fila = new FilaProcessamento();
		
		fila.setPrograma(clientelaPrograma.getPrograma());
		fila.setClientelaPrograma(clientelaPrograma);
		fila.setCoordenador(coordenador);
		fila.setLoginCoordenador(loginCoordenador);
		fila.setEmailCoordenador(emailCoordenador);
		
		fila.setSituacao(FilaProcessamento.NAO_PROCESSADO);
		fila.setNumero(getDao(FilaProcessamentoDao.class).getNextNumeroSolicitacao());
		fila.setAno(CalendarUtil.getAnoAtual());

		save(fila);

		return fila;
	}
	
	/**
	 * Valida os dados do envio do coleta
	 * @param programa
	 * @param emailCoordenador
	 * @throws NegocioException
	 */
	public void validate(Programa programa, String emailCoordenador) throws NegocioException{
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(!getDao(FilaProcessamentoDao.class).isPermiteColeta(programa.getId()))
			lista.addErro("Não é possível realizar sua solicitação, pois já existe um envio de dados para o seu programa em processamento. Por favor, aguarde sua finalização para posterior reenvio.");
		
		if(ValidatorUtil.isEmpty(emailCoordenador))
			lista.addErro("Não foi possível localizar um email para o coordenador. Favor informar.");

		if(!lista.isEmpty())
			throw new NegocioException(lista);
	}
}
