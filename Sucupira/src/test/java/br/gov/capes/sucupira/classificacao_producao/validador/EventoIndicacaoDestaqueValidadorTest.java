package br.gov.capes.sucupira.classificacao_producao.validador;

import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dto.EventoIndicacaoAnoDto;
import br.gov.capes.sucupira.classificacao_producao.dto.EventoIndicacaoDestaqueDto;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;

public class EventoIndicacaoDestaqueValidadorTest extends AbstractSucupiraTeste {

	@InjectMocks
	EventoIndicacaoDestaqueValidador validador;
	
	@Mock
	private SubtipoProducaoDao subtipoProducaoDao;
	
	@Mock
	private PeriodoAvaliacaoDao periodoAvaliacaoDao;
	
	@Mock
	private EventoIndicacaoDestaqueDao dao;
	
	@Override
	public void inicializaProcessador() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void inicializaDao() {
		when(subtipoProducaoDao.findAll())
			.thenReturn(Arrays.asList(subtipoArtistico(),subtipoBibliografico(), subtipoTecnico(), subtipoTrabalhoConclusao()));
		
		when(dao.findByTipoEvento(TipoEventoIndicacaoDestaque.INDICACAO_CICLO_AVALIATIVO))
			.thenReturn(new ArrayList<EventoIndicacaoDestaque>());
	}

	@Test
	public void validaCamposObrigatorios() throws NegocioException {
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO,"Nome do Evento"));
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO,"Tipo do Evento"));
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO,"Anos-Base"));
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO,"Data de Início para Indicação"));
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO,"Data de Fim para Indicação"));
		
		validador.validaCadastro(new EventoIndicacaoDestaqueDto());
	}
	
	@Test
	public void validaEventoIndicacaoDocente_camposObrigatorios() throws NegocioException {
		lancaNegocioException(String.format("%s: É necessário selecionar, ao menos, um subtipo de produção.","Subtipo de Produção Intelectual"));
		
		EventoIndicacaoDestaqueDto dto = mockEventoIndicacao();
		dto.setTipoEventoDestaqueId(TipoEventoIndicacaoDestaque.INDICACAO_DOCENTE);
		dto.setSubtiposProducao(new ArrayList<Long>());
		
		validador.validaCadastro(dto);
	}
	
	@Test
	public void validaEventoIndicacaoDocente_comSubtipoProducaoInvalido() throws NegocioException {
		lancaNegocioException(String.format("%s: Algum(ns) subtipo(s) de produção informado(s) não existe(m).","Subtipo de Produção Intelectual"));
		
		EventoIndicacaoDestaqueDto dto = mockEventoIndicacao();
		dto.setTipoEventoDestaqueId(TipoEventoIndicacaoDestaque.INDICACAO_DOCENTE);
		dto.setSubtiposProducao(Arrays.asList(new Long(Integer.MAX_VALUE)));
		
		validador.validaCadastro(dto);
	}
	
	@Test
	public void validaEventoIndicacaoTrabalhoConclusao_camposObrigatorios() throws NegocioException {
		lancaNegocioException(String.format("%s: É necessário selecionar, ao menos, um subtipo de produção.","Subtipo de Produção Intelectual"));
		
		EventoIndicacaoDestaqueDto dto = mockEventoIndicacao();
		dto.setTipoEventoDestaqueId(TipoEventoIndicacaoDestaque.INDICACAO_TCC_PRODUCAO);
		dto.setSubtiposProducao(new ArrayList<Long>());
		
		validador.validaCadastro(dto);
	}

	@Test
	public void validaEventoIndicacaoCicloAvaliativo_camposObrigatorios() throws NegocioException {
		lancaNegocioException(String.format("%s: É necessário selecionar, ao menos, um subtipo de produção.","Subtipo de Produção Intelectual"));
		
		EventoIndicacaoDestaqueDto dto = mockEventoIndicacao();
		dto.setTipoEventoDestaqueId(TipoEventoIndicacaoDestaque.INDICACAO_CICLO_AVALIATIVO);
		dto.setSubtiposProducao(new ArrayList<Long>());
		
		validador.validaCadastro(dto);
	}
	
	@Test
	public void validaEventoIndicacaoCicloAvaliativo_comSubtipoProducaoInvalido() throws NegocioException {
		lancaNegocioException(String.format("%s: Algum(ns) subtipo(s) de produção informado(s) não existe(m).","Subtipo de Produção Intelectual"));
		
		EventoIndicacaoDestaqueDto dto = mockEventoIndicacao();
		dto.setTipoEventoDestaqueId(TipoEventoIndicacaoDestaque.INDICACAO_CICLO_AVALIATIVO);
		dto.setSubtiposProducao(Arrays.asList(new Long(Integer.MAX_VALUE)));
		
		validador.validaCadastro(dto);
	}
	
	@Test
	public void validaEventoIndicacaoEgresso_camposObrigatorios() throws NegocioException {
		lancaNegocioException(String.format("%s: Evento de indicação para egressos de destaque não possui associação com subtipo de produção intelectual",
				"Subtipo de Produção Intelectual"));
		
		EventoIndicacaoDestaqueDto dto = mockEventoIndicacao();
		dto.setTipoEventoDestaqueId(TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO);
		dto.setSubtiposProducao(Arrays.asList(SubtipoProducao.APRESENTACAO_TRABALHO));
		
		validador.validaCadastro(dto);
	}
	
	@Test
	public void validaEventoIndicacaoEgresso_periodoAnoBase() throws NegocioException {
		lancaNegocioException(String.format("%s: Os anos-base para um evento de indicação para egressos de destaque devem ser agrupados em períodos.",
				"Anos-base"));
		
		EventoIndicacaoDestaqueDto dto = mockEventoIndicacao();
		dto.setTipoEventoDestaqueId(TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO);
		
		validador.validaCadastro(dto);
	}
	
	@Test
	public void validaAnosPeriodoAvaliacao() throws NegocioException {
		lancaNegocioException(String.format("%s: Os anos-base informados não correspondem aos anos do período de avaliação.","Ano-Base"));
		
		EventoIndicacaoDestaqueDto dto = mockEventoIndicacao();
		dto.setPeriodoAvaliacaoId(1l);
		dto.setTipoEventoDestaqueId(TipoEventoIndicacaoDestaque.INDICACAO_CICLO_AVALIATIVO);
		dto.setSubtiposProducao(Arrays.asList(subtipoArtistico().getId()));
		
		CalendarioEvento calendario = new CalendarioEvento();
		calendario.setId(1);
		calendario.setAnoBase(2000);
		
		when(periodoAvaliacaoDao.findCalendarios(dto.getPeriodoAvaliacaoId()))
			.thenReturn(Arrays.asList(calendario));
		
		validador.validaCadastro(dto);
	}
	
	@Test
	public void validaDuplicidade() throws NegocioException {
		lancaNegocioException("Já existe outro evento para o mesmo tipo de evento, "
				+ "ano(s) base e período para indicação dos destaques.");
		
		EventoIndicacaoDestaque evento = mockEventoIndicacao().dtoToDominio();
		evento.setId(1);
		when(dao.findByTipoEvento(evento.getTipoEvento().getId()))
			.thenReturn(Arrays.asList(evento));
		
		EventoIndicacaoDestaqueDto dto = mockEventoIndicacao();
		
		validador.validaCadastro(dto);
	}

	private EventoIndicacaoDestaqueDto mockEventoIndicacao() {
		EventoIndicacaoDestaqueDto dto = new EventoIndicacaoDestaqueDto();
		dto.setNome("EVENTO INDICACAO DESTAQUE");
		dto.setDataInicioIndicacao(new Date());
		dto.setDataFimIndicacao(new Date());
		dto.setTipoEventoDestaqueId(TipoEventoIndicacaoDestaque.INDICACAO_CICLO_AVALIATIVO);
		dto.setAnosBase(new ArrayList<EventoIndicacaoAnoDto>());
		dto.getAnosBase().add(new EventoIndicacaoAnoDto(CalendarUtil.getAnoAtual(),null));
		dto.setSubtiposProducao(new ArrayList<Long>());
		dto.getSubtiposProducao().add(subtipoBibliografico().getId());
		return dto;
	}

	private SubtipoProducao subtipoTrabalhoConclusao() {
		SubtipoProducao subtipoTcc = new SubtipoProducao(SubtipoProducao.TESE);
		subtipoTcc.setTipo(new TipoProducao(TipoProducao.TRABALHO_CONCLUSAO));
		subtipoTcc.setInAtivo(true);
		return subtipoTcc;
	}

	private SubtipoProducao subtipoTecnico() {
		SubtipoProducao subtipoTecnico = new SubtipoProducao(SubtipoProducao.CURSO_TEC_CURTA_DURACAO);
		subtipoTecnico.setTipo(new TipoProducao(TipoProducao.TECNICA));
		subtipoTecnico.setInAtivo(true);
		return subtipoTecnico;
	}

	private SubtipoProducao subtipoBibliografico() {
		SubtipoProducao subtipoBibliografico = new SubtipoProducao(SubtipoProducao.ARTIGO_EM_PERIODICO);
		subtipoBibliografico.setTipo(new TipoProducao(TipoProducao.BIBLIOGRAFICA));
		subtipoBibliografico.setInAtivo(true);
		return subtipoBibliografico;
	}

	private SubtipoProducao subtipoArtistico() {
		SubtipoProducao subtipoArtistico = new SubtipoProducao(SubtipoProducao.ARTES_CENICAS);
		subtipoArtistico.setTipo(new TipoProducao(TipoProducao.ARTISTICA));
		subtipoArtistico.setInAtivo(true);
		return subtipoArtistico;
	}
}
