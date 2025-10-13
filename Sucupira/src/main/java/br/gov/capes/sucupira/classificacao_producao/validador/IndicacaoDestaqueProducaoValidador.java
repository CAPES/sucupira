package br.gov.capes.sucupira.classificacao_producao.validador;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.negocio.IValidador;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueProducaoDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoAno;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoSubtipo;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueProducao;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueProducaoDocumento;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueTrabalhoConclusao;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueTrabalhoConclusaoDocumento;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueProducaoDto;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

public class IndicacaoDestaqueProducaoValidador implements IValidador<IndicacaoDestaqueProducaoDto> {

	private final static int MAX_NUM_INDICACAO = 10;
	
	@Inject
	private IndicacaoDestaqueProducaoDao dao;
	
	@Inject
	private AddProducaoDao daoAddProducao;
	
	@Inject
	private EventoIndicacaoDestaqueDao daoEventoIndicacao;
	
	@Override
	public void validaCadastro(IndicacaoDestaqueProducaoDto entidade) throws NegocioException {
		validaDadosObrigatorios(entidade);
		
		validaProducaoTrabalhoConclusao(entidade);
		
		validaEventoIndicacaoDestaque(entidade);
		
		validaDuplicidade(entidade);
		
		Integer count = dao.count(entidade.getEventoIndicacaoId(), entidade.getProgramaId());
		if (count == MAX_NUM_INDICACAO) {
			throw new NegocioException(String.format("Já foi indicada a quantidade máxima de produções intelectuais/trabalhos de conclusão de destaque para o evento."));
		}
		
		validaAnexos(entidade);
	}
	
	@Override
	public void validaAlteracao(IndicacaoDestaqueProducaoDto entidade) throws NegocioException {
		validaDadosObrigatorios(entidade);

		try {
			dao.checkExitencia(IndicacaoDestaqueTrabalhoConclusao.class, entidade.getId());			
		} catch (ContentNotFoundException e) {
			throw new NegocioException("A indicação de destaque de trabalho de conclusão informada não existe.");
		}
		
		validaProducaoTrabalhoConclusao(entidade);
		
		validaEventoIndicacaoDestaque(entidade);
		
		validaDuplicidade(entidade);
		
		validaAnexos(entidade);
	}
	
	@Override
	public void validaRemocao(IndicacaoDestaqueProducaoDto entidade) throws NegocioException {
		try {
			dao.checkExitencia(IndicacaoDestaqueTrabalhoConclusao.class, entidade.getId());			
		} catch (ContentNotFoundException e) {
			throw new NegocioException("A indicação de destaque de trabalho de conclusão informada não existe.");
		}
	}

	private void validaEventoIndicacaoDestaque(IndicacaoDestaqueProducaoDto entidade) throws NegocioException {
		EventoIndicacaoDestaque evento = daoEventoIndicacao.findByPrimaryKey(EventoIndicacaoDestaque.class, entidade.getEventoIndicacaoId());
		
		if (ValidatorUtil.isNotEmpty(evento)) {
			
			ListaMensagemNegocio erros = new ListaMensagemNegocio();
			
			if (!evento.getTipoEvento().isEventoIndicacaoCicloAvaliativo()) {
				erros.addErro("%s: O evento de indicação de destaque informado não corresponde a um evento para indicação de produções do ciclo avaliativo.", 
						"Evento de Indicação de Destaque");
			}
			
			if (!CalendarUtil.isContidoPeriodo(new Date(), evento.getInicioIndicacao(), evento.getFimIndicacao())) {
				erros.addErro("%s: O evento de indicação de destaque informado não encontra-se disponível ( de "
						+CalendarUtil.formatDate(evento.getInicioIndicacao())+" a "+CalendarUtil.formatDate(evento.getFimIndicacao())
						+").", "Evento de Indicação de Destaque");
			}
			
			AddProducao producao = daoAddProducao.findByPrimaryKey(AddProducao.class, entidade.getAddProducaoId());
			
			List<EventoIndicacaoAno> eventosAno = daoEventoIndicacao.findEventoIndicacaoAnoByEventoIndicacaoId(evento.getId());
			List<Integer> anos = new ArrayList<Integer>();
			for (EventoIndicacaoAno eventoAno : eventosAno) {
				anos.add(eventoAno.getAnoBase());
			}
			
			if (!anos.contains(CalendarUtil.getAno(producao.getDataProducao()))) {
				erros.addErro("%s: A produção intelectual/trabalho de conclusão informado não se enquandra nos anos-base ("+StringUtil.geraStringUnicaSeparadaPorVirgulaNumero(anos)
					+") selecionados para o evento de indicação de destaque.", "Evento de Indicação de Destaque");
			}
			
			List<EventoIndicacaoSubtipo> eventosSubtipo = daoEventoIndicacao.findEventoIndicacaoSubtipoByEventoIndicacaoId(evento.getId());
			List<Long> subtipos = new ArrayList<Long>();
			for (EventoIndicacaoSubtipo eventoSubtipo : eventosSubtipo) {
				subtipos.add(eventoSubtipo.getSubtipoProducao().getId());
			}
			
			if (!subtipos.contains(producao.getIdSubtipoProducao())) {
				erros.addErro("%s: A produção intelectual/trabalho de conclusão informado não se enquandra nos subtipos selecionados para o evento de indicação de destaque.", 
						"Evento de Indicação de Destaque");
			}
			
			if (!erros.isEmpty()) {
				throw new NegocioException(erros);
			}
		} else {
			throw new NegocioException("O evento de indicação de destaque informado não foi encontrado na base de dados.");
		}
	}

	private void validaProducaoTrabalhoConclusao(IndicacaoDestaqueProducaoDto entidade) throws NegocioException {
		AddProducao producao = daoAddProducao.findByPrimaryKey(AddProducao.class, entidade.getAddProducaoId());
		
		if (ValidatorUtil.isNotEmpty(producao)) {
			
			ListaMensagemNegocio erros = new ListaMensagemNegocio();
// Redmine - 64567 Regra comentada para permitir a indicação de produções do ppg de origem.			
//			if (producao.getAddPrograma().getIdPrograma() != entidade.getProgramaId())
//				erros.addErro("%s: O programa informado é diferente do associado a produção intelectual/trabalho de conclusão selecionado.", "Programa");
			
			if (!producao.getAddPrograma().getSituacaoAtual().isHomologada()) {
				erros.addErro("%s: A produção intelectual/trabalho de conclusão selecionado não está associada a uma coleta de dados homologada pela pró-reitoria.", "Coleta de dados");
			}
			
			if (!erros.isEmpty()) {
				throw new NegocioException(erros);
			}
		} else {
			throw new NegocioException("A produção intelectual/trabalho de conclusão informado não foi encontrado na base de dados.");
		}
	}

	private void validaAnexos(IndicacaoDestaqueProducaoDto entidade) throws NegocioException {
		if (entidade.getDocumento() != null && entidade.getDocumento().getArquivo() != null) {
			ListaMensagemNegocio erros = new ListaMensagemNegocio();
			if (ValidatorUtil.isEmpty(entidade.getDocumento().getIdDocumento())) {
				try {
					if (entidade.getDocumento().getArquivo() == null || entidade.getDocumento().getArquivo().isEmpty()) {
						erros.addErro("%s: É necessário indicar um arquivo a ser anexado.","Anexos");
					} else {
						if (!IndicacaoDestaqueProducaoDocumento.CONTENT_TYPE_VALID
								.contains(entidade.getDocumento().getArquivo().getContentType().toLowerCase()))
							erros.addErro("%s: Não é possível anexar o arquivo. Extensão inválida.","Anexos");
						
						if (entidade.getDocumento().getArquivo().getTamanho() > ArquivoUtil.mbyteToByte(IndicacaoDestaqueProducaoDocumento.MAX_SIZE_FILE_MB))
							erros.addErro("%s: Não é possível anexar um arquivo cujo tamanho seja superior a "
									+IndicacaoDestaqueTrabalhoConclusaoDocumento.MAX_SIZE_FILE_MB+"MB.","Anexos");
					}
				} catch (Exception e) {
					erros.addErro("%s: Erro ao recuperar o arquivo anexado.","Anexos");
				}
			}
			
			if (!erros.isEmpty())
				throw new NegocioException(erros);
		}
	}

	private void validaDuplicidade(IndicacaoDestaqueProducaoDto entidade) throws NegocioException {
		List<IndicacaoDestaqueProducao> indicacoes = dao.findGeral(entidade.getEventoIndicacaoId(), 
				entidade.getProgramaId(),null, entidade.getInstituicaoEnsinoId(), entidade.getAddProducaoId(),
				null, null, null, null, null, 0, 0, 0, null);
		
		if (indicacoes != null && !indicacoes.isEmpty()) {
			for (IndicacaoDestaqueProducao indicacao : indicacoes) {
				if (indicacao.getId() != entidade.getId()) {					
					throw new NegocioException("A produção intelectual/trabalho de conclusão selecionado já foi indicado como destaque anteriormente.");
				}
			}
		}
	}

	private void validaDadosObrigatorios(IndicacaoDestaqueProducaoDto entidade) throws NegocioException {
		if (entidade == null)
			throw new NegocioException("Indicação para destaque de produções do ciclo avaliativo não informado.");
		
		ListaMensagemNegocio errors = new ListaMensagemNegocio();
		if (entidade.getProgramaId() <= 0)
			errors.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Programa");
		if (entidade.getInstituicaoEnsinoId() <= 0)
			errors.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Instituição de Ensino");
		if (entidade.getAddProducaoId() <= 0)
			errors.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Trabalho de Conclusão");
		if (entidade.getJustificativa() == null || entidade.getJustificativa().trim().isEmpty())
			errors.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Justificativa");
		else if(ValidatorUtil.isNotEmpty(entidade.getJustificativa()) && ((entidade.getJustificativa().replaceAll("\\n|\\r", "")).length() > 4000))
			errors.addErro(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES,"Justificativa",4000);
		
		if (!errors.isEmpty())
			throw new NegocioException(errors);
	}
	
	
	public void validaRemocaoProducaoDestaque(IndicacaoDestaqueProducaoDto entidade) throws NegocioException {
		try {
			dao.checkExitencia(IndicacaoDestaqueTrabalhoConclusao.class, entidade.getId());			
		} catch (ContentNotFoundException e) {
			throw new NegocioException("A indicação de destaque de trabalho de conclusão informada não existe.");
		}
	}

}
