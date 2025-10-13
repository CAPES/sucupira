package br.gov.capes.sucupirabase.mensagem.negocio;

import org.junit.Test;
import org.mockito.InjectMocks;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.sucupirabase.mensagem.dominio.MensagemTipoPapel;

public class ProcessadorMensagemTipoPapelTest extends AbstractSucupiraTeste {
	
	@InjectMocks
	ProcessadorMensagemTipoPapel processadorMTP;

	@Override
	public void inicializaProcessador() {
	}

	@Override
	public void inicializaDao() {
	}
	
	@Test
	public void cadastro_mensagemTipoPapelNulo_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Os dados da mensagem tipo papel não foram preenchidos."));
		processadorMTP.validate(null);
	}
	
	@Test
	public void cadastro_mensagemTipoPapelCamposObrigatoriosNaoPreenchidos_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios da mensagem tipo papel não foram preenchidos."));
		
		MensagemTipoPapel mTP = new MensagemTipoPapel();
		
		processadorMTP.validate(mTP);
	}
	
}