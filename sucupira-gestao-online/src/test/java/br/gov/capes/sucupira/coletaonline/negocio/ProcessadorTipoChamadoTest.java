package br.gov.capes.sucupira.coletaonline.negocio;

import static org.mockito.Mockito.when;

import org.apache.commons.lang.StringUtils;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.sucupira.gestaoppg.dao.TipoChamadoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoChamado;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorTipoChamado;

public class ProcessadorTipoChamadoTest extends AbstractSucupiraTeste{

	@InjectMocks
	public ProcessadorTipoChamado processadorTipoChamado;
	
	@Mock
	public TipoChamadoDao tipoChamadoDao; 
	
	@Override
	public void inicializaProcessador() {
		
	}

	@Override
	public void inicializaDao() {
		final TipoChamado tipoChamado = getTipoChamado();

		when(tipoChamadoDao.findTipoChamado(tipoChamado.getNome())).thenReturn(getTipoChamado());
		when(tipoChamadoDao.existeReferencia(tipoChamado.getId())).thenReturn(false);
	}

	@Test
	public void cadastro_TipoChamadoNulo_excecao() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados do cadastro de tipo chamado não preenchidos."));
		processadorTipoChamado.salvar(null);
	}
	
	@Test
	public void cadastro_TipoChamadoDadosObrigatoriosNaoInformados_excecao() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dado obrigatório não preenchido."));
		TipoChamado tipoChamado = getTipoChamado();
		tipoChamado.setNome("");
		
		processadorTipoChamado.salvar(tipoChamado);
	}
	
	@Test
	public void cadastro_TipoChamadoDescricaoMaiorQueLimite_excecao() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("Descrição: Limite máximo de caracteres é 4000."));
		
		TipoChamado tipoChamado = getTipoChamado();
		tipoChamado.setDescricao(StringUtils.leftPad("", 4001, '*'));
		
		processadorTipoChamado.salvar(tipoChamado);
	}
	
	@Test
	public void cadastro_TipoChamadoJaExistente_excecao() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("Tipo de chamado já existente no sistema"));
		
		TipoChamado tipoChamado = getTipoChamado();
		tipoChamado.setId(2);
		
		processadorTipoChamado.salvar(tipoChamado);
	}

	@Test
	public void remover_TipoChamadoAssociadoChamado_excecao() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("Tipo de chamado está relacionado à um chamado"));
		TipoChamado tipoChamado = getTipoChamado();

		when(tipoChamadoDao.existeReferencia(tipoChamado.getId())).thenReturn(true);
		processadorTipoChamado.remover(tipoChamado);
	}
	
	private TipoChamado getTipoChamado() {
		TipoChamado tipoChamado = new TipoChamado();
		tipoChamado.setId(1);
		tipoChamado.setNome("Nome");
		tipoChamado.setDescricao("Descrição");
		return tipoChamado;
	}
	
}