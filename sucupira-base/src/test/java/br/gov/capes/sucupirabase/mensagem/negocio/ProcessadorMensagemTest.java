package br.gov.capes.sucupirabase.mensagem.negocio;

import java.util.Calendar;
import java.util.Date;

import org.junit.Test;
import org.mockito.InjectMocks;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.sucupirabase.mensagem.dominio.Mensagem;

public class ProcessadorMensagemTest extends AbstractSucupiraTeste {

	@InjectMocks
	ProcessadorMensagem processadorMensagem;
	
	@Override
	public void inicializaProcessador() {
	}

	@Override
	public void inicializaDao() {
	}
	
	@Test
	public void cadastro_mensagemNula_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Os dados da mensagem não foram preenchidos."));
		processadorMensagem.cadastrar(null);
	}
	
	@Test
	public void cadastro_mensagemCamposObrigatoriosNaoPreenchidos_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios da mensagem não foram preenchidos."));
		
		Mensagem m = new Mensagem();
		processadorMensagem.cadastrar(m);
	}
	
	@Test
	public void cadastro_mensagemDatasForaOrdemTemporal_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("A data/hora de ínicio da mensagem deve ser anterior ou igual a data/hora de fim."));
		
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.MINUTE, -1);
		
		Mensagem m = getMensagem(1, "titulo", "descricao", Calendar.getInstance().getTime(), cal.getTime());
		
		processadorMensagem.cadastrar(m);
	}
	
	private Mensagem getMensagem(long id, String titulo, String descricao, Date dhInicio, Date dhFim) {
		Mensagem m = new Mensagem();
		
		m.setId(id);
		m.setTitulo(titulo);
		m.setDescricao(descricao);
		m.setDhInicio(dhInicio);
		m.setDhFim(dhFim);
		
		return m;
	}
	
}