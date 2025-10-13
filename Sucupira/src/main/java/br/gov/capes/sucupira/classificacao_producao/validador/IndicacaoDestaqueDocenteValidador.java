package br.gov.capes.sucupira.classificacao_producao.validador;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.negocio.IValidador;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueDocenteDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoAno;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueDocente;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueTrabalhoConclusaoDocumento;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueDocenteDto;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDocenteDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

public class IndicacaoDestaqueDocenteValidador implements IValidador<IndicacaoDestaqueDocenteDto> {

	@Inject
	private IndicacaoDestaqueDocenteDao dao;
	
	@Inject
	private AddProducaoDao daoAddProducao;
	
	@Inject
	private AddDocenteDao daoAddDocente;
	
	@Inject
	private EventoIndicacaoDestaqueDao daoEventoIndicacao;
	
	
	private static final int MAX_DESTAQUE_POR_DOCENTE = 10;  
	
	@Override
	public void validaCadastro(IndicacaoDestaqueDocenteDto entidade) throws NegocioException {
		validaDadosObrigatorios(entidade);
		validaEvento(entidade);
		validaQuantitativos(entidade);
		validaDuplicidade(entidade);
		validaAnexos(entidade);
	}

	@Override
	public void validaAlteracao(IndicacaoDestaqueDocenteDto entidade) throws NegocioException {
		validaDadosObrigatorios(entidade);
		validaDuplicidade(entidade);
		validaAnexos(entidade);
	}

	@Override
	public void validaRemocao(IndicacaoDestaqueDocenteDto entidade) throws NegocioException {

	}
	
	private void validaQuantitativos(IndicacaoDestaqueDocenteDto entidade) throws NegocioException {

		
		if(entidade.getId()==0) {
			AddDocente docente = daoAddDocente.findByPrimaryKey(AddDocente.class, entidade.getIdAddDocente());
	
			Map<Long, List<Integer>> limite = dao.findQuantitativoDocentes(entidade.getIdEventoIndicacao(), entidade.getIdProgramaOrigemMigracao() > 0 ? entidade.getIdProgramaOrigemMigracao() : entidade.getIdPrograma(), 0);
			
			List<Integer> anos = limite.get(docente.getIdDocente());
			Integer quantidadeLimite = anos.size();
			
			Map<Long, Integer> quantidade = dao.findQuantitativoDestacado(entidade.getIdProgramaOrigemMigracao() > 0 ? entidade.getIdProgramaOrigemMigracao() : entidade.getIdPrograma(), 0,
							entidade.getIdEventoIndicacao(), docente.getIdDocente());
			
			Integer quantidadeDestacada = quantidade.get(docente.getIdDocente());
			
			if(quantidadeDestacada!=null && quantidadeDestacada>=quantidadeLimite) {
				throw new NegocioException("Já foi indicada a quantidade máxima de produções de destaque para o docente.");
			}
		}
	}
	
	private void validaAnexos(IndicacaoDestaqueDocenteDto entidade) throws NegocioException {
		if (entidade.getDocumento() != null && entidade.getDocumento().getArquivo() != null) {
			ListaMensagemNegocio erros = new ListaMensagemNegocio();
			if (ValidatorUtil.isEmpty(entidade.getDocumento().getIdDocumento())) {
				try {
					if (entidade.getDocumento().getArquivo() == null || entidade.getDocumento().getArquivo().isEmpty()) {
						erros.addErro("%s: É necessário indicar um arquivo a ser anexado.","Anexos");
					} else {
						if (!IndicacaoDestaqueTrabalhoConclusaoDocumento.CONTENT_TYPE_VALID
								.contains(entidade.getDocumento().getArquivo().getContentType().toLowerCase()))
							erros.addErro("%s: Não é possível anexar o arquivo. Extensão inválida.","Anexos");
						
						if (entidade.getDocumento().getArquivo().getTamanho() > ArquivoUtil.mbyteToByte(IndicacaoDestaqueTrabalhoConclusaoDocumento.MAX_SIZE_FILE_MB))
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
	
	
	private void validaDuplicidade(IndicacaoDestaqueDocenteDto entidade) throws NegocioException {

		AddDocente docente = daoAddDocente.findByPrimaryKey(AddDocente.class, entidade.getIdAddDocente());
		
		List<IndicacaoDestaqueDocente> indicacoes = dao.findGeral(entidade.getIdEventoIndicacao(), 
				entidade.getIdPrograma(), null, entidade.isIesPrincipal() ? 0 : entidade.getIdInstituicaoEnsino(), entidade.getIdAddProducao(), null,
				Arrays.asList(docente.getIdDocente()), 
				null, 
				null, 
				null, 
				0, 
				0, 
				0, 
				null);
		
		if (indicacoes != null && !indicacoes.isEmpty()) {
			for (IndicacaoDestaqueDocente indicacao : indicacoes) {
				if (indicacao.getId() != entidade.getId()) {					
					throw new NegocioException("O docente selecionado já foi indicado como destaque anteriormente.");
				}
			}
		}
	}
	/*
	 * 007 <nome do campo>: Campo de preenchimento obrigatório
	 * 014 A indicação da produção <nome da produção>, como destaque foi realizada com sucesso.
	 * 
	 * 025 A produção foi indicada como de destaque para mais de um docente. Confirma a indicação? Sim Não
	 * 
	 */
	
	public void validaEvento(IndicacaoDestaqueDocenteDto entidade) throws NegocioException {
		EventoIndicacaoDestaque evento = daoEventoIndicacao.findByPrimaryKey(EventoIndicacaoDestaque.class, entidade.getIdEventoIndicacao());
		
		if (ValidatorUtil.isNotEmpty(evento)) {
			ListaMensagemNegocio errors = new ListaMensagemNegocio();
			
			if(!evento.getTipoEvento().isEventoIndicacaoDocente()) {
				errors.addErro("%s: O evento de indicação de destaque informado não corresponde a um evento para indicação de trabalhos de docente.", 
						"Evento de Indicação de Destaque");
			}
			
			if (!CalendarUtil.isContidoPeriodo(new Date(), evento.getInicioIndicacao(), evento.getFimIndicacao())) {
				errors.addErro("%s: O evento de indicação de destaque informado não encontra-se disponível ( de "
						+CalendarUtil.formatDate(evento.getInicioIndicacao())+" a "+CalendarUtil.formatDate(evento.getFimIndicacao())
						+").", 
						"Evento de Indicação de Destaque");
			}
			
			AddProducao producao = daoAddProducao.findByPrimaryKey(AddProducao.class, entidade.getIdAddProducao());
			
			List<EventoIndicacaoAno> eventosAno = daoEventoIndicacao.findEventoIndicacaoAnoByEventoIndicacaoId(evento.getId());
			List<Integer> anos = new ArrayList<Integer>();
			for (EventoIndicacaoAno eventoAno : eventosAno) {
				anos.add(eventoAno.getAnoBase());
			}
			
			if (!anos.contains(CalendarUtil.getAno(producao.getDataProducao()))) {
				throw new NegocioException("O ano referênte a Produção/Trabalho de Conclusão não é compatível com o(s) ano(s) do evento.");
			}
			
		} else {
			throw new NegocioException("O evento de indicação de destaque informado não foi encontrado na base de dados.");
		}
	}
	
	
	private void validaDadosObrigatorios(IndicacaoDestaqueDocenteDto entidade) throws NegocioException {
		if(entidade == null)
			throw new NegocioException("Indicação para destaque de docente não informado.");
		
		ListaMensagemNegocio errors = new ListaMensagemNegocio();
		if(entidade.getIdEventoIndicacao() <= 0)
			errors.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Evento de indicação de destaque");
		if(entidade.getIdPrograma() <= 0) 
			errors.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Programa");
		if(entidade.getIdInstituicaoEnsino() <= 0)
			errors.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Instituição de Ensino");
		if(entidade.getIdAddDocente() <= 0)
			errors.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Docente");
		if(entidade.getIdAddProducao() <= 0)
			errors.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Produção/Trabalho de Conclusão");
		if (entidade.getJustificativa() == null || entidade.getJustificativa().trim().isEmpty())
			errors.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Justificativa");
		else if (entidade.getJustificativa().length() > 4000)
			errors.addErro(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Justificativa", "4000");
		
		if (!errors.isEmpty())
			throw new NegocioException(errors);
	}
}
