package br.gov.capes.sucupira.avaliacao.negocio;

import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;

public class ProcessadorPeriodoAvaliacaoTest extends AbstractSucupiraTeste {

	@InjectMocks
	ProcessadorPeriodoAvaliacao  processadorPeriodoAvaliacao;
	
	@Mock
	PeriodoAvaliacaoDao periodoAvaliacaoDao;
	
	@Mock
	CalendarioEvento calendario;
	
	@Override
	public void inicializaProcessador() {
		
	}

	@Override
	public void inicializaDao() {
		final PeriodoAvaliacao periodoAvaliacao = getPeriodoAvaliacao();
		final TipoAvaliacao tipoAvaliacao = new TipoAvaliacao();
		
		when(periodoAvaliacaoDao.existePeriodoAvaliacao(periodoAvaliacao.getId(), periodoAvaliacao.getNmPeriodoAvaliacao(), periodoAvaliacao.getTipoAvaliacao().getId())).thenReturn(false);
		when(periodoAvaliacaoDao.existeEtapaAssociada(periodoAvaliacao.getId())).thenReturn(false);

	}
	
	@Test
	public void cadastro_periodoAvaliacaoNulo_excecao() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados do período de avaliação não preenchidos"));	

		processadorPeriodoAvaliacao.cadastrar(null);
	}
	
	@Test
	public void cadastro_periodoAvaliacaoDadosObrigatoriosNaoPreenchidos_excecao() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados Obrigatórios não preenchidos"));	
		PeriodoAvaliacao periodoAvaliacao = new PeriodoAvaliacao();

		processadorPeriodoAvaliacao.cadastrar(periodoAvaliacao);
	}
	
	@Test
	public void cadastro_periodoAvaliacaoJaExistente_excecao() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("Já existe um período de avaliação cadastrado com esse nome para este tipo de avaliação."));	
		
		PeriodoAvaliacao periodoAvaliacao = getPeriodoAvaliacao();
		
		when(periodoAvaliacaoDao.existePeriodoAvaliacao(periodoAvaliacao.getId(), periodoAvaliacao.getNmPeriodoAvaliacao(), periodoAvaliacao.getTipoAvaliacao().getId())).thenReturn(true);
		processadorPeriodoAvaliacao.cadastrar(periodoAvaliacao);
	}
	
	@Test
	public void cadastro_periodoAvaliacaoTipoAvaliacaoEmUso_excecao() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("O tipo de avaliação deste período não pode ser alterado, pois este período está atualmente em uso."));	
		
		PeriodoAvaliacao periodoAvaliacao = getPeriodoAvaliacao();

		when(periodoAvaliacaoDao.existeEtapaAssociada(periodoAvaliacao.getId())).thenReturn(true);
		processadorPeriodoAvaliacao.cadastrar(periodoAvaliacao);
	}
	
	@Test
	public void remover_periodoAvaliacaoFechado_excecao() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("O período de avaliação não pode ser removido, pois ele já se encontra fechado."));
		PeriodoAvaliacao periodoAvaliacao = getPeriodoAvaliacao();
		CalendarioEvento calendarioEvento = periodoAvaliacao.getCalendarioEventos().get(0);
		Date dataFinal = CalendarUtil.criarData("01/01/1900");
		calendarioEvento.setDataFinal(dataFinal);
		ArrayList<CalendarioEvento> calendarioEventos = new ArrayList<CalendarioEvento>();
		calendarioEventos.add(calendarioEvento);
		
		when(periodoAvaliacaoDao.findCalendarios(periodoAvaliacao.getId())).thenReturn(calendarioEventos);
		processadorPeriodoAvaliacao.remover(periodoAvaliacao);
	}
	
	@Test
	public void remove_periodoAvaliacaoEmUso_excecao() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("O período de avaliação não pode ser removido, pois ele está atualmente em uso."));
		
		PeriodoAvaliacao periodoAvaliacao = getPeriodoAvaliacao();
		
		when(periodoAvaliacaoDao.existeEtapaAssociada(periodoAvaliacao.getId())).thenReturn(true);
		processadorPeriodoAvaliacao.remover(periodoAvaliacao);
	}
	
	private PeriodoAvaliacao getPeriodoAvaliacao() {
		PeriodoAvaliacao periodoAvaliacao = new PeriodoAvaliacao();
		TipoAvaliacao tipoAvaliacao = new TipoAvaliacao();
		
		tipoAvaliacao.setId(1);
		tipoAvaliacao.setNmTipoAvaliacao("Tipo Avaliacao");
		periodoAvaliacao.setNmPeriodoAvaliacao("Periodo");
		periodoAvaliacao.setTipoAvaliacao(tipoAvaliacao);
		periodoAvaliacao.setCalendarioEventos(getListCalendarioEventos());
		
		return periodoAvaliacao;
		
	}

	private List<CalendarioEvento> getListCalendarioEventos(){
		ArrayList<CalendarioEvento> calendarioEventos = new ArrayList<>();
		
		CalendarioEvento calendarioEvento = getCalendarioEventos();
		
		calendarioEventos.add(calendarioEvento);
		
		return calendarioEventos;
		
	}

	private CalendarioEvento getCalendarioEventos() {
		CalendarioEvento calendarioEvento = new CalendarioEvento();
		
		calendarioEvento.setId(1);
		calendarioEvento.setAnoBase(2012);
		calendarioEvento.setDataFinal(CalendarUtil.descartarHoras(new Date()));
		calendarioEvento.setDenominacao("Denominação");
		return calendarioEvento;
	}

}