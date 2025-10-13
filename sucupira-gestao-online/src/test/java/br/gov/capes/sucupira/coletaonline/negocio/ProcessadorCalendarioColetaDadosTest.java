package br.gov.capes.sucupira.coletaonline.negocio;

import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioColetaDadosDao;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaDetalhePeriodoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioColetaDados;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.jsf.ProcessadorCalendarioColetaDados;

public class ProcessadorCalendarioColetaDadosTest extends AbstractSucupiraTeste{

	@InjectMocks
	ProcessadorCalendarioColetaDados processadorCalendarioColetaDados;
	
	@Mock 
	CalendarioColetaDadosDao calendarioColetaDadosDao;
	
	@Mock
	ClientelaDetalhePeriodoDao clientelaDetalhePeriodoDao;
	
	@Override
	public void inicializaProcessador() {
		
	}

	@Override
	public void inicializaDao() {
		final CalendarioColetaDados calendarioColetaDados = getCalendarioColetaDados();
		
		final List<CalendarioColetaDados> listaCCD = new ArrayList<CalendarioColetaDados>();
		final List<ClientelaDetalhePeriodo> listaCDP = new ArrayList<ClientelaDetalhePeriodo>();

		
		when(calendarioColetaDadosDao.findGeral(calendarioColetaDados.getDenominacao(), calendarioColetaDados.getAnoBase())).thenReturn(listaCCD);
		when(clientelaDetalhePeriodoDao.findByCalendario(calendarioColetaDados.getId())).thenReturn(listaCDP);
	}

	@Test
	public void cadastro_calendarioColetasDadosNulo_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados do calendário de coletas não preenchido."));
		
		processadorCalendarioColetaDados.cadastrar(null);
	}
	
	@Test
	public void cadastro_calendarioColetasDadosDadosObrigatoriosNaoPreenchido_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios do calendário não foram preeenchidos"));
		
		processadorCalendarioColetaDados.cadastrar(new CalendarioColetaDados());
	}
	
	@Test
	public void cadastro_calendarioColetasDadosAnoJaExistente_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Já existe um calendário de coleta de dados para o ano base informado."));
		
		CalendarioColetaDados calendarioColetaDados = getCalendarioColetaDados();
		CalendarioColetaDados calendarioColetaDadosClone = CloneUtil.clone(calendarioColetaDados);
		calendarioColetaDados.setId(2);
		
		ArrayList<CalendarioColetaDados> listaCCD = new ArrayList<CalendarioColetaDados>();
		listaCCD.add(calendarioColetaDadosClone);
		
		when(calendarioColetaDadosDao.findGeral(null, calendarioColetaDados.getAnoBase())).thenReturn(listaCCD);
		
		processadorCalendarioColetaDados.cadastrar(calendarioColetaDados);
	}
	
	@Test
	public void remover_calendarioColetasDadosAssociado_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("O calendário não pode ser removido, pois possui associação com clientelas."));
		
		CalendarioColetaDados calendarioColetaDados = getCalendarioColetaDados();
		
		ClientelaDetalhePeriodo clientelaDetalhePeriodo = new ClientelaDetalhePeriodo();
		clientelaDetalhePeriodo.setCalendario(calendarioColetaDados);
		
		ArrayList<ClientelaDetalhePeriodo> listaCDP = new ArrayList<ClientelaDetalhePeriodo>();
		listaCDP.add(clientelaDetalhePeriodo);
		
		when(clientelaDetalhePeriodoDao.findByCalendario(calendarioColetaDados.getId())).thenReturn(listaCDP);
		
		processadorCalendarioColetaDados.remover(calendarioColetaDados);
	}
	
	private CalendarioColetaDados getCalendarioColetaDados() {
		CalendarioColetaDados calendarioColetaDados = new CalendarioColetaDados();
		calendarioColetaDados.setId(1);
		calendarioColetaDados.setAnoBase(2012);
		calendarioColetaDados.setDenominacao("denominacao");
		
		return calendarioColetaDados;
	}
}