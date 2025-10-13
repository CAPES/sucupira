package br.gov.capes.sucupira.classificacao_producao.validador;

import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueTrabalhoConclusaoDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoAno;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoSubtipo;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueTrabalhoConclusao;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueDocumentoDto;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueTrabalhoConclusaoDto;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaSituacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;

public class IndicacaoDestaqueTrabalhoConclusaoValidadorTest extends AbstractSucupiraTeste {

	@InjectMocks
	IndicacaoDestaqueTrabalhoConclusaoValidador validador;
	
	@Mock
	IndicacaoDestaqueTrabalhoConclusaoDao dao;
	
	@Mock
	EventoIndicacaoDestaqueDao daoEvento;
	
	@Mock
	AddProducaoDao daoAddProducao;
	
	@Override
	public void inicializaProcessador() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void inicializaDao() {
		
		IndicacaoDestaqueTrabalhoConclusaoDto dto = getIndicacaoDto();
		
		when(dao.findGeral(dto.getEventoIndicacaoId(), dto.getProgramaId(), null, dto.getInstituicaoEnsinoId(), dto.getAddProducaoId(), 
				null, null, null, null, null, 0, 0, 0, null, null, null))
			.thenReturn(new ArrayList<IndicacaoDestaqueTrabalhoConclusao>());
		
		AddProducao addProducao = getAddProducao(dto);
		
		when(daoAddProducao.findByPrimaryKey(AddProducao.class, dto.getAddProducaoId()))
			.thenReturn(addProducao);
		
		EventoIndicacaoDestaque evento = getEventoIndicacao(dto);
		
		when(daoEvento.findByPrimaryKey(EventoIndicacaoDestaque.class, dto.getEventoIndicacaoId()))
			.thenReturn(evento);
		
		EventoIndicacaoAno eventoAno = new EventoIndicacaoAno();
		eventoAno.setAnoBase(CalendarUtil.getAno(addProducao.getDataProducao()));
		
		when(daoEvento.findEventoIndicacaoAnoByEventoIndicacaoId(dto.getEventoIndicacaoId()))
			.thenReturn(Arrays.asList(eventoAno));
		
		EventoIndicacaoSubtipo eventoSubtipo = new EventoIndicacaoSubtipo();
		eventoSubtipo.setSubtipoProducao(new SubtipoProducao(addProducao.getIdSubtipoProducao()));
		
		when(daoEvento.findEventoIndicacaoSubtipoByEventoIndicacaoId(dto.getEventoIndicacaoId()))
			.thenReturn(Arrays.asList(eventoSubtipo));
	}

	@Test
	public void validaDadosObrigatorios() throws NegocioException {
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Instituição de Ensino"));
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Programa"));
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Trabalho de Conclusão"));
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Justificativa"));
		validador.validaCadastro(new IndicacaoDestaqueTrabalhoConclusaoDto());
	}
	
	@Test
	public void validaDuplicidade() throws NegocioException {
		lancaNegocioException("O trabalho de conclusão selecionado já foi indicado como destaque anteriormente.");
		
		IndicacaoDestaqueTrabalhoConclusaoDto dto = getIndicacaoDto();
		
		IndicacaoDestaqueTrabalhoConclusaoDto dtoRetorno = getIndicacaoDto();
		dtoRetorno.setId(1);
		
		when(dao.findGeral(dto.getEventoIndicacaoId(), dto.getProgramaId(), null, dto.getInstituicaoEnsinoId(), dto.getAddProducaoId(), 
				null, null, null, null, null, 0, 0, 0, null, null, null))
		.thenReturn(Arrays.asList(dtoRetorno.dtoToDominio()));
		
		validador.validaCadastro(dto);
	}
	
	@Test
	public void validaTrabalhoConclusaoNaoEncontrado() throws NegocioException {
		lancaNegocioException("O trabalho de conclusão informado não foi encontrado na base de dados.");
		
		IndicacaoDestaqueTrabalhoConclusaoDto dto = getIndicacaoDto();
		
		when(daoAddProducao.findByPrimaryKey(AddProducao.class, dto.getAddProducaoId()))
			.thenReturn(null);
		
		validador.validaCadastro(dto);
	}
	
	@Test
	public void validaDadosTrabalhoConclusao() throws NegocioException {
		lancaNegocioException(String.format("%s: O programa informado é diferente do associado ao trabalho de conclusão selecionado.", "Programa"));
		lancaNegocioException(String.format("%s: O trabalho de conclusão selecionado não está associada a uma coleta de dados homologada pela pró-reitoria.", "Coleta de dados"));
		
		IndicacaoDestaqueTrabalhoConclusaoDto dto = getIndicacaoDto();
		
		AddProducao producao = getAddProducao(dto);
		producao.getAddPrograma().setIdPrograma(100);
		producao.getAddPrograma().getSituacaoAtual().setTipoSituacao(ETipoSituacaoAddPrograma.ENVIADA.getId());
		
		when(daoAddProducao.findByPrimaryKey(AddProducao.class, dto.getAddProducaoId()))
			.thenReturn(producao);
		
		validador.validaCadastro(dto);
	}
	
	@Test
	public void validaEventoIndicacaoDestaqueNaoEncontrado() throws NegocioException {
		lancaNegocioException("O evento de indicação de destaque informado não foi encontrado na base de dados.");
		
		IndicacaoDestaqueTrabalhoConclusaoDto dto = getIndicacaoDto();
		
		when(daoEvento.findByPrimaryKey(EventoIndicacaoDestaque.class, dto.getEventoIndicacaoId()))
		.thenReturn(null);
		
		validador.validaCadastro(dto);
	}
	
	@Test
	public void validaDadosEventoIndicacaoDestaque() throws NegocioException {
		
		IndicacaoDestaqueTrabalhoConclusaoDto dto = getIndicacaoDto();
		
		AddProducao addProducao = getAddProducao(dto);
		when(daoAddProducao.findByPrimaryKey(AddProducao.class, dto.getAddProducaoId()))
			.thenReturn(addProducao);
		
		EventoIndicacaoDestaque evento = getEventoIndicacao(dto);
		evento.setTipoEvento(new TipoEventoIndicacaoDestaque(TipoEventoIndicacaoDestaque.INDICACAO_CICLO_AVALIATIVO));
		evento.setInicioIndicacao(CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()-1));
		evento.setFimIndicacao(CalendarUtil.criarData(31, 12, CalendarUtil.getAnoAtual()-1));
		
		when(daoEvento.findByPrimaryKey(EventoIndicacaoDestaque.class, dto.getEventoIndicacaoId()))
			.thenReturn(evento);
		
		EventoIndicacaoAno eventoAno = new EventoIndicacaoAno();
		eventoAno.setAnoBase(CalendarUtil.getAno(addProducao.getDataProducao())-1);
		List<Integer> anos = Arrays.asList(CalendarUtil.getAno(addProducao.getDataProducao())-1);
		
		when(daoEvento.findEventoIndicacaoAnoByEventoIndicacaoId(dto.getEventoIndicacaoId()))
			.thenReturn(Arrays.asList(eventoAno));
		
		EventoIndicacaoSubtipo eventoSubtipo = new EventoIndicacaoSubtipo();
		eventoSubtipo.setSubtipoProducao(new SubtipoProducao(2));
		
		when(daoEvento.findEventoIndicacaoSubtipoByEventoIndicacaoId(dto.getEventoIndicacaoId()))
			.thenReturn(Arrays.asList(eventoSubtipo));
		
		lancaNegocioException(String.format("%s: O evento de indicação de destaque informado não corresponde a um evento para indicação de trabalhos de conclusão.", 
				"Evento de Indicação de Destaque"));
		lancaNegocioException(String.format("%s: O evento de indicação de destaque informado não encontra-se disponível ( de "
				+CalendarUtil.formatDate(evento.getInicioIndicacao())+" a "+CalendarUtil.formatDate(evento.getFimIndicacao())
				+").", "Evento de Indicação de Destaque"));
		lancaNegocioException(String.format("%s: O trabalho de conclusão informado não se enquandra nos anos-base ("+StringUtil.geraStringUnicaSeparadaPorVirgulaNumero(anos)
				+") selecionados para o evento de indicação de destaque.", "Evento de Indicação de Destaque"));
		lancaNegocioException(String.format("%s: O trabalho de conclusão informado não se enquandra nos subtipos de trabalho de conclusão selecionados para o evento de indicação de destaque.", 
				"Evento de Indicação de Destaque"));
		
		validador.validaCadastro(dto);
	}
	
	public void validaAnexo() throws NegocioException {
		lancaNegocioException(String.format("Anexos", "%s: É necessário indicar um arquivo a ser anexado."));
		
		IndicacaoDestaqueTrabalhoConclusaoDto dto = getIndicacaoDto();
		
		IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueTrabalhoConclusao> 
			documentoDto = new IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueTrabalhoConclusao>();
		
		Arquivo arquivo = new Arquivo(0);
		documentoDto.setArquivo(arquivo);
		
		dto.setDocumento(documentoDto);
		
		validador.validaCadastro(dto);
	}
	
	public void validaConteudoAnexo() throws NegocioException {
		lancaNegocioException(String.format("Anexos", "%s: Não é possível anexar o arquivo. Extensão inválida."));
		lancaNegocioException(String.format("Anexos", "%s: Não é possível anexar um arquivo cujo tamanho seja superior a 10MB."));
		
		IndicacaoDestaqueTrabalhoConclusaoDto dto = getIndicacaoDto();
		
		IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueTrabalhoConclusao> 
			documentoDto = new IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueTrabalhoConclusao>();
		
		Arquivo arquivo = new Arquivo(0);
		arquivo.setContentType("image/jpeg");
		arquivo.setNome("test.jpg");
		arquivo.setTamanho(ArquivoUtil.mbyteToByte(11));
		documentoDto.setArquivo(arquivo);
		
		dto.setDocumento(documentoDto);
		
		validador.validaCadastro(dto);
	}

	private IndicacaoDestaqueTrabalhoConclusaoDto getIndicacaoDto() {
		IndicacaoDestaqueTrabalhoConclusaoDto dto = new IndicacaoDestaqueTrabalhoConclusaoDto();
		dto.setInstituicaoEnsinoId(1);
		dto.setProgramaId(1);
		dto.setAddProducaoId(1);
		dto.setEventoIndicacaoId(1);
		dto.setJustificativa("JUSTIFICATIVA");
		return dto;
	}

	private EventoIndicacaoDestaque getEventoIndicacao(IndicacaoDestaqueTrabalhoConclusaoDto dto) {
		EventoIndicacaoDestaque evento = new EventoIndicacaoDestaque(dto.getEventoIndicacaoId());
		evento.setTipoEvento(new TipoEventoIndicacaoDestaque(TipoEventoIndicacaoDestaque.INDICACAO_TCC_PRODUCAO));
		evento.setInicioIndicacao(CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()));
		evento.setFimIndicacao(CalendarUtil.criarData(31, 12, CalendarUtil.getAnoAtual()));
		return evento;
	}

	private AddProducao getAddProducao(IndicacaoDestaqueTrabalhoConclusaoDto dto) {
		AddProducao addProducao = new AddProducao(dto.getAddProducaoId());
		addProducao.setDataProducao(CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()));
		addProducao.setIdSubtipoProducao(1);
		addProducao.setAddPrograma(new AddPrograma());
		addProducao.getAddPrograma().setIdPrograma(dto.getProgramaId());
		addProducao.getAddPrograma().setSituacaoAtual(new AddProgramaSituacao());
		addProducao.getAddPrograma().getSituacaoAtual().setTipoSituacao(ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		addProducao.setAddProgramaIes(new AddProgramaIes());
		addProducao.getAddProgramaIes().setIdIes(dto.getInstituicaoEnsinoId());
		return addProducao;
	}
}
