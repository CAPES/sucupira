package br.gov.capes.sucupira.classificacao_producao.validador;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.negocio.IValidador;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoAno;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoSubtipo;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dto.EventoIndicacaoAnoDto;
import br.gov.capes.sucupira.classificacao_producao.dto.EventoIndicacaoDestaqueDto;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;

@Named
public class EventoIndicacaoDestaqueValidador implements IValidador<EventoIndicacaoDestaqueDto> {
	
	@Inject
	private SubtipoProducaoDao subtipoProducaoDao;
	
	@Inject
	private PeriodoAvaliacaoDao periodoAvaliacaoDao;
	
	@Inject
	private EventoIndicacaoDestaqueDao dao;
	
	@Inject
	private IndicacaoDestaqueDao daoIndicacao;
	
	@Override
	public void validaCadastro(EventoIndicacaoDestaqueDto entidade) throws NegocioException {
		if (entidade == null)
			throw new NegocioException("O evento de indicação de destaque não foi informado.");
		
		validaDadosObrigatorios(entidade);
		
		validaTipoEventoDestaque(entidade);
		
		validaPeriodoAvaliacao(entidade);
		
		validaDuplicidade(entidade);
	}

	@Override
	public void validaAlteracao(EventoIndicacaoDestaqueDto entidade) throws NegocioException {
		if (entidade == null)
			throw new NegocioException("O evento de indicação de destaque não foi informado.");
		
		try {
			dao.checkExitencia(EventoIndicacaoDestaque.class, entidade.getId());			
		} catch (ContentNotFoundException e) {
			throw new NegocioException("O evento de indicação de destaque informado não existe.");
		}
		
		validaDadosObrigatorios(entidade);
		
		validaTipoEventoDestaque(entidade);
		
		validaPeriodoAvaliacao(entidade);
		
		validaDuplicidade(entidade);
		
		validaAlteracaoAposIndicacao(entidade);
	}

	@Override
	public void validaRemocao(EventoIndicacaoDestaqueDto entidade) throws NegocioException {
		if (entidade == null)
			throw new NegocioException("O evento de indicação de destaque não foi informado.");
		
		try {
			dao.checkExitencia(EventoIndicacaoDestaque.class, entidade.getId());
		} catch (ContentNotFoundException e) {
			throw new NegocioException("O evento de indicação de destaque informado não existe.");
		}
		
		Long count = daoIndicacao.countByEventoIndicacao(entidade.getId());
		if (count > 0)
			throw new NegocioException("Não é possivel remover o evento, pois foi realizada indicação de destaque para o evento selecionado.");
	}

	public void validaAlteracaoAposIndicacao(EventoIndicacaoDestaqueDto entidade) throws NegocioException {
		EventoIndicacaoDestaque evento = dao.findByPrimaryKey(EventoIndicacaoDestaque.class, entidade.getId());
		dao.detach(evento);
		List<EventoIndicacaoAno> eventoAno = dao.findEventoIndicacaoAnoByEventoIndicacaoId(entidade.getId());
		List<EventoIndicacaoSubtipo> eventoSubtipo = dao.findEventoIndicacaoSubtipoByEventoIndicacaoId(entidade.getId());
		
		Long count = daoIndicacao.countByEventoIndicacao(entidade.getId());
		if (count > 0) {
			boolean mesmoTipo = entidade.getTipoEventoDestaqueId() == evento.getTipoEvento().getId();
			
			List<Integer> anos = new ArrayList<Integer>();
			for (EventoIndicacaoAnoDto anoDto : entidade.getAnosBase()) {
				anos.add(anoDto.getAnoBase());
			}
			
			List<Integer> anosEvento = new ArrayList<Integer>();
			for (EventoIndicacaoAno ano : eventoAno) {
				anosEvento.add(ano.getAnoBase());
			}
			
			boolean mesmoAnos = anos.containsAll(anosEvento) && anosEvento.containsAll(anos);
			
			List<Long> subtipos = new ArrayList<Long>();
			for (EventoIndicacaoSubtipo subtipo : eventoSubtipo) {
				subtipos.add(subtipo.getSubtipoProducao().getId());
			}
			
			boolean mesmoSubtipo = true ;
			if (ValidatorUtil.isNotEmpty(subtipos) && ValidatorUtil.isEmpty(entidade.getSubtiposProducao())) {
				mesmoSubtipo = false;
			} else if (ValidatorUtil.isEmpty(subtipos) && ValidatorUtil.isNotEmpty(entidade.getSubtiposProducao())) {
				mesmoSubtipo = false;
			} else {				
				mesmoSubtipo = entidade.getSubtiposProducao().containsAll(subtipos) && subtipos.containsAll(entidade.getSubtiposProducao());
			}
				
			if (!mesmoTipo || !mesmoAnos || !mesmoSubtipo) {				
				throw new NegocioException("Não é possivel alterar o evento, pois foi realizada indicação de destaque para o evento selecionado.");
			}
		}
	}
	
	private void validaDuplicidade(EventoIndicacaoDestaqueDto entidade) throws NegocioException {
		
		List<EventoIndicacaoDestaque> eventos = dao.findByTipoEvento(entidade.getTipoEventoDestaqueId());
		
		if (!eventos.isEmpty()) {
			for (EventoIndicacaoDestaque evento : eventos) {
				
				if (evento.getId() != entidade.getId()) {
					
					List<Pair<Date,Date>> datasIndicacao = new ArrayList<Pair<Date,Date>>();
					datasIndicacao.add(new Pair<Date, Date>(entidade.getDataInicioIndicacao(), entidade.getDataFimIndicacao()));
					datasIndicacao.add(new Pair<Date, Date>(evento.getInicioIndicacao(),evento.getFimIndicacao()));
					
					boolean isConcomitante = CalendarUtil.isConcomitante(datasIndicacao);
					
					List<Integer> anos = new ArrayList<Integer>();
					for (EventoIndicacaoAno ano : evento.getAnos()) anos.add(ano.getAnoBase());

					List<Integer> anosEvento = new ArrayList<Integer>();
					for (EventoIndicacaoAnoDto anoDto : entidade.getAnosBase()) anosEvento.add(anoDto.getAnoBase());
					
					if (isConcomitante && (anosEvento.containsAll(anos) || anos.containsAll(anosEvento)) 
							&& evento.getTipoEvento().getId() != TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO) {
						
						List<SubtipoProducao> subtipos = subtipoProducaoDao.findAll();
						Boolean isEntidadeTCC = null;
						Boolean isSubtipoExistente = false;
						
						for (SubtipoProducao subtipo : subtipos) {
							for (Long subtipoId : entidade.getSubtiposProducao()) {
								if (subtipo.getId() == subtipoId) {
									isEntidadeTCC = subtipo.getTipo().isTrabalhoConclusao();
									break;
								}
							}
						}
						
						for(EventoIndicacaoSubtipo s : evento.getSubtipos()) {
							for(Long e : entidade.getSubtiposProducao()) {
								if(s.getSubtipoProducao().getId() == e) {
									isSubtipoExistente = true;
									break;
								}
							}
						}
						
						if (isSubtipoExistente && entidade.getTipoEventoDestaqueId() == TipoEventoIndicacaoDestaque.INDICACAO_TCC_PRODUCAO)
							throw new NegocioException("Já existe outro evento para o mesmo tipo de evento, " + (isEntidadeTCC ? "trabalho de conclusão" : "produção intelectual")
									+ ", ano(s) base e período para indicação dos destaques.");
						else if (isSubtipoExistente && entidade.getTipoEventoDestaqueId() != TipoEventoIndicacaoDestaque.INDICACAO_TCC_PRODUCAO)
							throw new NegocioException("Já existe outro evento para o mesmo tipo de evento, ano(s) base e período para indicação dos destaques.");

					} else if(isConcomitante && (anosEvento.containsAll(anos) || anos.containsAll(anosEvento)) 
							&& evento.getTipoEvento().getId() == TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO)
						throw new NegocioException("Já existe outro evento para o mesmo tipo de evento, ano(s) base e período para indicação dos destaques.");
				}
			}
		}
	}

	private void validaPeriodoAvaliacao(EventoIndicacaoDestaqueDto entidade) throws NegocioException {
		if (ValidatorUtil.isNotEmpty(entidade.getPeriodoAvaliacaoId()) 
				&& entidade.getTipoEventoDestaqueId() != TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO) {
			List<CalendarioEvento> calendarios = periodoAvaliacaoDao.findCalendarios(entidade.getPeriodoAvaliacaoId());
			List<Integer> anosPeriodo = new ArrayList<Integer>();
			for (CalendarioEvento calendario : calendarios) {
				anosPeriodo.add(calendario.getAnoBase());
			}
			
			List<Integer> anosEvento = new ArrayList<Integer>();
			for (EventoIndicacaoAnoDto anoDto : entidade.getAnosBase()) {
				anosEvento.add(anoDto.getAnoBase());
			}
			
			if (!anosPeriodo.containsAll(anosEvento)) {
				throw new NegocioException("%s: Os anos-base informados não correspondem aos anos do período de avaliação.",
						"Ano-Base");
			}
		}
	}

	private void validaTipoEventoDestaque(EventoIndicacaoDestaqueDto entidade) throws NegocioException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if (entidade.getTipoEventoDestaqueId() == TipoEventoIndicacaoDestaque.INDICACAO_DOCENTE
				|| entidade.getTipoEventoDestaqueId() == TipoEventoIndicacaoDestaque.INDICACAO_CICLO_AVALIATIVO) {
			
			if (ValidatorUtil.isEmpty(entidade.getSubtiposProducao())) {
				erros.addErro("%s: É necessário selecionar, ao menos, um subtipo de produção.","Subtipo de Produção Intelectual");
			} else {
				List<SubtipoProducao> subtipos = subtipoProducaoDao.findAll();
				for (Long subtipoId : entidade.getSubtiposProducao()) {
					boolean existe = false;
					for (SubtipoProducao subtipo : subtipos) {
						if (subtipo.getId() == subtipoId) {
							existe = true;
							if (!subtipo.isAtivo()) {
								erros.addErro("%s: O subtipo de produção '"+subtipo.getNome()+"' encontra-se inativo.",
										"Subtipo de Produção Intelectual");
							}
							break;
						}
					}
					
					if (!existe) {
						erros.addErro("%s: Algum(ns) subtipo(s) de produção informado(s) não existe(m).",
								"Subtipo de Produção Intelectual");
						break;
					}
				}
			}
				
			if (!erros.isEmpty())
				throw new NegocioException(erros);
		} else if (entidade.getTipoEventoDestaqueId() == TipoEventoIndicacaoDestaque.INDICACAO_TCC_PRODUCAO) {
			
			if (ValidatorUtil.isEmpty(entidade.getSubtiposProducao())) {
				erros.addErro("%s: É necessário selecionar, ao menos, um subtipo de produção.","Subtipo de Produção Intelectual");
			} else {
				
				List<SubtipoProducao> subtipos = subtipoProducaoDao.findAll();
				Boolean isTcc = null;
				for (Long subtipoId : entidade.getSubtiposProducao()) {
					for (SubtipoProducao subtipo : subtipos) {
						if (subtipo.getId() == subtipoId) {
							if (isTcc == null) {
								isTcc = subtipo.getTipo().isTrabalhoConclusao();
							} else {
								if ((subtipo.getTipo().isTrabalhoConclusao() && !isTcc) ||
									(!subtipo.getTipo().isTrabalhoConclusao() && isTcc))
										erros.addErro("Não é possível selecionar subtipo(s) de trabalho de conclusão e de produção no mesmo evento");
							}
							if (!subtipo.isAtivo()) {
								erros.addErro("%s: O subtipo de produção '"+subtipo.getNome()+"' encontra-se inativo.",
										"Subtipo de Produção Intelectual");
							}
							break;
						}
					}
				}
			}
			 
		} else if (entidade.getTipoEventoDestaqueId() == TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO) {
			
			if (ValidatorUtil.isNotEmpty(entidade.getSubtiposProducao())) {
				erros.addErro("%s: Evento de indicação para egressos de destaque não possui associação com subtipo de produção intelectual",
						"Subtipo de Produção Intelectual");
			}
			
			for (EventoIndicacaoAnoDto eventoAno : entidade.getAnosBase()) {
				if (ValidatorUtil.isEmpty(eventoAno.getPeriodo())) {
					erros.addErro("%s: Os anos-base para um evento de indicação para egressos de destaque devem ser agrupados em períodos.",
							"Anos-base");
				}
			}
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

	private void validaDadosObrigatorios(EventoIndicacaoDestaqueDto entidade) throws NegocioException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		if (ValidatorUtil.isEmpty(entidade.getNome())) {
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Nome do Evento");
		}
		if (ValidatorUtil.isEmpty(entidade.getTipoEventoDestaqueId())) {
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Tipo do Evento");
		}
		if (ValidatorUtil.isEmpty(entidade.getDataInicioIndicacao())) {
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Data de Início para Indicação");
		}
		if (ValidatorUtil.isEmpty(entidade.getDataFimIndicacao())) {
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Data de Fim para Indicação");
		}
		if (ValidatorUtil.isEmpty(entidade.getAnosBase())) {
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Anos-Base");
		}
		
		if (ValidatorUtil.isNotEmpty(entidade.getDataInicioIndicacao())
				&& ValidatorUtil.isNotEmpty(entidade.getDataFimIndicacao())
				&& !CalendarUtil.isOrdemTemporal(entidade.getDataInicioIndicacao(), entidade.getDataFimIndicacao(), true)) {
			erros.addErro(MensagensArquitetura.DATA_INICIAL_MENOR_FINAL,"Período para indicação");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

}
