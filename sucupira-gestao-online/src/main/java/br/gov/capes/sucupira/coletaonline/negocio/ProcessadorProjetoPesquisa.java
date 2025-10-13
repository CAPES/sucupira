package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.negocio.AcessoPermitido;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.HistoricoProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoLinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.FinanciadorProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.HistoricoProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoLinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SituacaoProjeto;
import br.gov.capes.sucupira.coletaonline.jsf.ColetaHelper;
import br.gov.capes.sucupira.coletaonline.validador.ProjetoPesquisaValidador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.StatusMigracaoNotificacao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;

/**
 * Responsável por realizar as validações das regras de negócio que envolve 
 * Projetos de Pesquisa
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorProjetoPesquisa extends ProcessadorEntidadeRelacionamento{
	
	@Inject
	private ColetaHelper coletaHelper;

	@Inject
    private EgressoDao egressoDao;
	
	@Inject
    private ProjetoPesquisaValidador validador;
	
	/**
	 * Cadastra um {@link ProjetoPesquisa}
	 * 
	 * @param projeto
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrar(ProjetoPesquisa projeto) throws NegocioException, DAOException{
		
		validaCadastro(projeto);
		
		//A situação irá ser salva em saveHistoricoSituacao
		projeto.setSituacaoAtual(null);

		egressoDao.clearSession();
		
		save(projeto);
		
		saveHistoricoLinhaPesquisa(projeto);
		
		saveHistoricoSituacao(projeto);
		
		saveMembrosProjeto(projeto);	
		
		saveFinanciadores(projeto);
	}
	
	/**
	 * Salva e atualiza os histórico de linhas de pesquisa no projeto
	 * @param projeto
	 * @throws DAOException
	 */
	private void saveHistoricoLinhaPesquisa(ProjetoPesquisa projeto) throws DAOException {
		//Primeiro remove os que foram tirados do histórico
		List<ProjetoLinhaPesquisa> listaParaDelete = getDao(ProjetoLinhaPesquisaDao.class).findByProjetoPesquisaNotInProjetoLinhaPesquisa(projeto.getId(), SucupiraUtil.getIdsObjetos(projeto.getHistoricoLinha()));
		for(ProjetoLinhaPesquisa pToDelete : listaParaDelete){
			remove(pToDelete);
		}
		//Agora adiciona os novos
		for(ProjetoLinhaPesquisa p : projeto.getHistoricoLinha()){
			if(p.getId() == 0){
				p.setProjetoPesquisa(projeto);
				save(p);
			}
		}
	}

	/**
	 * Responsável por realizar a validação de um {@link ProjetoPesquisa}
	 * 
	 * @param projeto
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	private void validaCadastro(ProjetoPesquisa projeto) throws NegocioException, DAOException{
		validador.validaCadastro(projeto);
	}

	/**
	 * Valida o histórico de {@link LinhaPesquisa} antes de efetuar o cadastro
	 * @param projeto
	 * @throws NegocioException
	 */
	private void validateHistoricoLinhaPesquisa(ProjetoPesquisa projeto) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(projeto.getHistoricoLinha())){
			lista.addErro("É necessário que o projeto tenha pelo menos uma linha de pesquisa/área de concentração.");
		}else{
			
			Date dataAtual = new Date();
			Date dataInicioProjeto = projeto.getDataInicio();
			HistoricoProjetoPesquisa ultimaSituacao = projeto.getHistorico().get(projeto.getHistorico().size()-1);
			Date dataFimProjeto = ultimaSituacao.getSituacao().isInativo() ? ultimaSituacao.getDataSituacao() : null;
			
			ProjetoLinhaPesquisa ultimaPlp = null;
			
			for(ProjetoLinhaPesquisa projetoLinhaPesquisa : projeto.getHistoricoLinha()){
				
				LinhaPesquisa linha = projetoLinhaPesquisa.getLinhaPesquisa();
				
				if(!CalendarUtil.isOrdemTemporal(projetoLinhaPesquisa.getDataInicio(), dataAtual, true)){
					lista.addErro("O início da vigência da linha de pesquisa/área de concentração no projeto deve ser anterior ou igual a data atual.");
				}
				if(!PeriodoUtil.isDataContidoPeriodoDescartandoHoras(projetoLinhaPesquisa.getDataInicio(), dataInicioProjeto, dataFimProjeto)){
					lista.addErro(String.format("A data de início da linha de pesquisa/área de concentração %s deve ser igual ou posterior à data de início do projeto", 
															 linha.getNomeLinhaArea()));
				}
				if(!PeriodoUtil.isDataContidoPeriodoDescartandoHoras(projetoLinhaPesquisa.getDataInicio(), linha.getDhInicio(), linha.getDhFim())){
					lista.addErro(String.format("A linha de pesquisa/área de concentração %s deve respeitar sua vigência no programa que é de %s a %s.", 
							 linha.getNomeLinhaArea(),
							 StringUtil.formataData(linha.getDhInicio()),
							 StringUtil.formataData(linha.getDhFim(), "-")));
				}
			
				ultimaPlp = projetoLinhaPesquisa;
			}
			
			if(ultimaPlp.getLinhaPesquisa().getDhFim() != null){
				if(dataFimProjeto == null || !CalendarUtil.isOrdemTemporal(dataFimProjeto, ultimaPlp.getLinhaPesquisa().getDhFim(), true)){
					lista.addErro(String.format("A última linha de pesquisa/área de concentração (%s - %s) associada ao projeto foi finalizada no dia %s. É necessário adicionar uma nova linha ou finalizar o projeto até esta data.", 
							   ultimaPlp.getLinhaPesquisa().getNome(),
							   ultimaPlp.getLinhaPesquisa().getNomeArea(),
							   StringUtil.formataData(ultimaPlp.getLinhaPesquisa().getDhFim())));
				}
			}
			
		}
		
		if(!lista.isEmpty()){
			throw new NegocioException(lista);
		}
	}

	/**
	 * Responsável por validar os dados dos financiadores do projeto
	 * @param projeto
	 * @throws NegocioException 
	 */
	private void validateFinanciadoresProjeto(ProjetoPesquisa projeto) throws NegocioException {
		
		HistoricoProjetoPesquisa ultimaSituacao = null;
		if(isNotEmpty(projeto.getHistorico()))
			ultimaSituacao = projeto.getHistorico().get(projeto.getHistorico().size()-1);
		
		if(isNotEmpty(projeto.getFinanciadores())){
			for(FinanciadorProjeto fp : projeto.getFinanciadores()){
				if(isEmpty(fp.getDataInicio())){
					throw new NegocioException("O financiamento deve possuir uma data de início.");
				}else if(!CalendarUtil.isOrdemTemporal(projeto.getDataInicio(), fp.getDataInicio(), true))
					throw new NegocioException("A data de início do financiamento deve ser maior ou igual à data de início do projeto de pesquisa.");
				if(ultimaSituacao != null && ultimaSituacao.getSituacao().isInativo()){
					if (isEmpty(fp.getDataFim()) || !CalendarUtil.isOrdemTemporal(fp.getDataFim(), ultimaSituacao.getDataSituacao(), true))
						throw new NegocioException("Um ou mais financiadores associados possuem data de fim em aberto ou posterior a data de desativação/conclusão do projeto de pesquisa.");
				}
			}
		}
	}

	/**
	 * Responsável por validar os dados dos membros de projeto
	 * @param projeto
	 * @throws NegocioException
	 */
	private void validateMembrosProjeto(ProjetoPesquisa projeto) throws NegocioException {
		
		ListaMensagens listaMembros = new ListaMensagens();

		List<Pair<Date, Date>> datasMembrosResponsaveis = new ArrayList<Pair<Date,Date>>();
		HashMap<Pessoa, ArrayList<Pair<Date,Date>>> mapDatasPessoa = new HashMap<Pessoa, ArrayList<Pair<Date,Date>>>();
		HistoricoProjetoPesquisa ultimaSituacao = null;

		if(isNotEmpty(projeto.getHistorico()))
			ultimaSituacao = projeto.getHistorico().get(projeto.getHistorico().size()-1);
		
		for(MembroProjeto m : projeto.getMembros()){
			
			if(m.isResponsavelProjeto())
				datasMembrosResponsaveis.add(new Pair<Date, Date>(m.getDataInicio(), m.getDataFim()));
			
			if(!mapDatasPessoa.containsKey(m.getRelacionamento().getPessoa()))
				mapDatasPessoa.put(m.getRelacionamento().getPessoa(), new ArrayList<Pair<Date, Date>>());
			
			mapDatasPessoa.get(m.getRelacionamento().getPessoa()).add(new Pair<Date, Date>(m.getDataInicio(), m.getDataFim()));

			
			if(!coletaHelper.isPeriodoContidoVigenciaPrograma(m.getIPessoaCategoriaMembro(), m.getDataInicio(), m.getDataFim())){
				listaMembros.addErro(	"A vigência do(a) " +
										m.getDescricaoCategoria().toLowerCase() + " " +
										m.getPessoa().getNmPessoa() +
										" no projeto de pesquisa(" +
										StringUtil.formataData(m.getDataInicio()) + " a " + (isEmpty(m.getDataFim()) ? "-" : StringUtil.formataData(m.getDataFim())) +
										") deve estar compreendida no período de seu registro no programa. " +
										"Caso a vigência não seja contínua, o(a) " +
										m.getDescricaoCategoria().toLowerCase() +
										" será considerado(a) inativo(a) durante este período que estiver em aberto.");
			}

            if (m.getIPessoaCategoriaMembro() instanceof Egresso){
                List<Long> idsEgresso = new ArrayList<Long>();
                idsEgresso.add(m.getIPessoaCategoriaMembro().getId());
                Map<Long, Date> mapaEgressoDataTitulacao = egressoDao.findMapIdEgressoDataTitulacao(idsEgresso);
                Date dataTitulacaoEgresso = mapaEgressoDataTitulacao.get(m.getIPessoaCategoriaMembro().getId());
                Date dataTitulacaoMaisUm = CalendarUtil.incrementarDias(dataTitulacaoEgresso,1);
                
                if (m.getDataInicio().before(dataTitulacaoMaisUm)) {
                	String erro = "O período da participação do egresso " + m.getPessoa().getNmPessoa() + " no projeto de pesquisa (" + CalendarUtil.format(m.getDataInicio(), "dd/MM/yyyy");
                	if (ValidatorUtil.isNotEmpty(m.getDataFim()))
                		erro += " a " + CalendarUtil.format(m.getDataFim(), "dd/MM/yyyy");
                	erro+= ") deve ser posterior à sua titulação como discente no programa.";
                	listaMembros.addErro(erro);
                }
            }
			
			if(ultimaSituacao != null && ultimaSituacao.getSituacao().isInativo()){
				if(!CalendarUtil.isOrdemTemporal(m.getDataInicio(), ultimaSituacao.getDataSituacao(), true))
					listaMembros.addErro(m.getPessoa().getNmPessoa()+" : início do vínculo deve ser igual ou anterior à data de inativação do projeto "+CalendarUtil.formatDate(ultimaSituacao.getDataSituacao())+".");
			}
		}
		
		ValidatorUtil.validaDatasConcomitantes(datasMembrosResponsaveis, "Os membros responsáveis não podem ter períodos de vigência concomitantes.", listaMembros);
		for(Pessoa pessoaMembro : mapDatasPessoa.keySet())
			ValidatorUtil.validaDatasConcomitantes(mapDatasPessoa.get(pessoaMembro), pessoaMembro.getNmPessoa()+" : não pode haver período de vigência concomitante para a mesma pessoa.", listaMembros);
		
		if(!listaMembros.isEmpty())
			throw new NegocioException(listaMembros);
	}
	
	/**
	 * Salva os financiadores do projeto de pesquisa
	 * @param projeto
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	private void saveFinanciadores(ProjetoPesquisa projeto) throws DAOException, NegocioException {
		/** Atualiza os financiamentos que foram removidos. */
		if(!isEmpty(projeto.getFinanciadoresRemovidos())){
			for(FinanciadorProjeto financiador : projeto.getFinanciadoresRemovidos())
				remove(financiador);
			projeto.setFinanciadoresRemovidos(new ArrayList<FinanciadorProjeto>());
		}
		
		/** Atualiza os financiadores que foram adicionados ao projeto. */
		for(FinanciadorProjeto financiador : projeto.getFinanciadores()){
			financiador.setProjeto(projeto);
			save(financiador);
		}
	}

	/**
	 * Responsável por salvar os membros do projeto de pesquisa
	 * @param projeto
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	private void saveMembrosProjeto(ProjetoPesquisa projeto) throws DAOException, NegocioException {
		/** Remove os membros que foram removidos. */
		if(!isEmpty(projeto.getMembrosRemovidos())){
			for(MembroProjeto membro : projeto.getMembrosRemovidos())
				if(membro.getId() > 0)
					remove(membro);
		}
		
		/** Salvando os membros do projeto */
		for(MembroProjeto m : projeto.getMembros()) {
			if(projeto.getSituacaoAtual().getSituacao().isInativo()){
				if(m.getDataFim() == null || !CalendarUtil.isOrdemTemporal(m.getDataFim(), projeto.getSituacaoAtual().getDataSituacao(), true))
					m.setDataFim(projeto.getSituacaoAtual().getDataSituacao());
				
				if(!CalendarUtil.isOrdemTemporal(m.getDataInicio(), m.getDataFim(), true))
					m.setDataInicio(m.getDataFim());
			}
			
			m.setProjeto(projeto);
			m.setPrograma(projeto.getPrograma());
			
			if(isEmpty(m.getDiscente()))
				m.setDiscente(null);
			if(isEmpty(m.getDocente()))
				m.setDocente(null);
			if(isEmpty(m.getPartExterno()))
				m.setPartExterno(null);
			if(isEmpty(m.getPosDoc()))
				m.setPosDoc(null);
            if(isEmpty(m.getEgresso()))
                m.setEgresso(null);
			
			save(m);
		}
		
	}

	/**
	 * sava o histórico de situação do projeto de pesquisa
	 * @param projeto
	 * @throws DAOException 
	 */
	private void saveHistoricoSituacao(ProjetoPesquisa projeto) throws DAOException {

		//Primeiro remove as situações removidas
		if(ValidatorUtil.isNotEmpty(projeto.getHistoricoRemovido())) {
			for(HistoricoProjetoPesquisa h : projeto.getHistoricoRemovido()) {
				if(h.getId() > 0)
					remove(h);
			}
			projeto.setHistoricoRemovido(new ArrayList<HistoricoProjetoPesquisa>());
		}
		
		//Salva a situação inicial de em andamento
		saveSituacaoInicial(projeto.getId(), projeto.getDataInicio());
		
		if(isNotEmpty(projeto.getHistorico()) && projeto.getHistorico().size() > 1){
			
			//Salva o histórico de situações do projeto, excluindo a primeira de Em andamento
			for(int i=1; i < projeto.getHistorico().size(); i++){
				
				HistoricoProjetoPesquisa h = projeto.getHistorico().get(i);
				if(h.getId() == 0){
					h.setProjeto(projeto);
					h.setDataAlteracao(new Date());
				}
				save(h);
			}
		}

		//Salva a situação atual no projeto
		projeto.setSituacaoAtual(getDao(HistoricoProjetoPesquisaDao.class).findSituacaoAtual(projeto.getId()));
		save(projeto);
	}

	/**
	 * 
	 * @param idProjeto
	 * @param dataInicio
	 * @throws DAOException 
	 */
	private void saveSituacaoInicial(long idProjeto, Date dataInicio) throws DAOException {
		HistoricoProjetoPesquisa situacao = getDao(HistoricoProjetoPesquisaDao.class).findSituacaoInicial(idProjeto);
		if(isEmpty(situacao))
			situacao = new HistoricoProjetoPesquisa();
		
		situacao.setProjeto(new ProjetoPesquisa(idProjeto));
		situacao.setDataAlteracao(new Date());
		situacao.setDataSituacao(dataInicio);
		situacao.setSituacao(new SituacaoProjeto(SituacaoProjeto.EM_ANDAMENTO));
		
		save(situacao);
		getGenericDao().detach(situacao);
	}

	/**
	 * Responsável por remover um {@link ProjetoPesquisa}
	 * 
	 * @param projeto
	 * @throws NegocioException
	 * @throws DAOException
	 */
	@AcessoPermitido
	public void remover(ProjetoPesquisa projeto) throws NegocioException, DAOException{
		
		validateRemocao(projeto);
		
		List<FinanciadorProjeto> financiadores = getDao(FinanciadorProjetoDao.class).findByProjeto(projeto.getId());		
		for(FinanciadorProjeto fp : financiadores ) {
			remove(fp);
		}		
		
		List<MembroProjeto> membrosProjeto = getDao(MembroProjetoDao.class).findByProjeto(projeto.getId());		
		for(MembroProjeto mp : membrosProjeto ) {
			remove(mp);
		}
		
		TreeSet<ProjetoLinhaPesquisa> listaProjetoLinha = getDao(ProjetoLinhaPesquisaDao.class).findByProjetoPesquisa(projeto.getId());
		for(ProjetoLinhaPesquisa p : listaProjetoLinha){
			remove(p);
		}

		getGenericDao().updateField(ProjetoPesquisa.class, projeto.getId(), "situacaoAtual", null);		
		
		List<HistoricoProjetoPesquisa> historico = getDao(HistoricoProjetoPesquisaDao.class).findHistorico(projeto.getId());		
		for(HistoricoProjetoPesquisa h : historico ) {
			remove(h);
		}
		
		remove(projeto);
	}
	
	/**
	 * Responsável por realizar a validação no momento da remoção da linha de pesquisa, verificando se há algum
	 * trabalho de conclusão ou produção intelectual associados
	 * 
	 * @param linhaPesquisa
	 * @throws NegocioException
	 */
	private void validateRemocao(ProjetoPesquisa projeto) throws NegocioException, DAOException {
		validador.validaRemocao(projeto);
	}
	
	public Map<ProjetoPesquisa,ProjetoPesquisa> migraProjetoPesquisa(List<ProjetoPesquisa> projetos, Map<ProgramaFinanciador,ProgramaFinanciador> financiadorDePara, 
			Map<LinhaPesquisa,LinhaPesquisa> linhaDePara, Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, Map<Docente,Docente> docenteDePara, 
			Map<Discente,Discente> discenteDePara, Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara, Programa programaOrigem, 
			Programa programaDestino, StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(projetos))
			throw new NegocioException("Não foram informados projetos de pesquisa para migração.");
		
		List<ProjetoPesquisa> projetosBD = getGenericDao().findByField(ProjetoPesquisa.class, "programa.id", programaOrigem.getId());
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (ProjetoPesquisa projeto : projetosBD){
			if (!projetosBD.contains(projeto))
				erros.addErro("O projeto de pesquisa "+projeto.getNome().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		Map<ProjetoPesquisa, ProjetoPesquisa> projetoPesquisaDePara = new HashMap<>();	
		for (ProjetoPesquisa projeto : projetosBD){
			try {
				if (projetos.contains(projeto)){
					
					ProjetoPesquisa novoProjeto = CloneUtil.clone(projeto);
					novoProjeto.setId(0);
					novoProjeto.setPrograma(programaDestino);
					novoProjeto.setFinanciadores(new ArrayList<FinanciadorProjeto>());
					novoProjeto.setHistoricoLinha(new ArrayList<ProjetoLinhaPesquisa>());
					novoProjeto.setHistorico(new ArrayList<HistoricoProjetoPesquisa>());
					novoProjeto.setMembros(new ArrayList<MembroProjeto>());
					
					if (ValidatorUtil.isNotEmpty(projeto.getFinanciadores())){
						for (FinanciadorProjeto financiador : projeto.getFinanciadores()){
							
							if (financiadorDePara.containsKey(financiador.getProgramaFinanciador())){
								FinanciadorProjeto novoFinanciador = CloneUtil.clone(financiador);
								novoFinanciador.setId(0);
								novoFinanciador.setProjeto(null);
								novoFinanciador.setPrograma(programaDestino);
								novoFinanciador.setProgramaFinanciador(financiadorDePara.get(financiador.getProgramaFinanciador()));
								
								novoProjeto.getFinanciadores().add(novoFinanciador);
							}
						}
					}
					
					if (ValidatorUtil.isNotEmpty(projeto.getHistoricoLinha())){
						for (ProjetoLinhaPesquisa linha : projeto.getHistoricoLinha()){
							if (linhaDePara.containsKey(linha.getLinhaPesquisa())){
								ProjetoLinhaPesquisa novaLinha = CloneUtil.clone(linha);
								novaLinha.setId(0);
								novaLinha.setPrograma(programaDestino);
								novaLinha.setLinhaPesquisa(linhaDePara.get(linha.getLinhaPesquisa()));
								novaLinha.setProjetoPesquisa(null);
								
								novoProjeto.getHistoricoLinha().add(novaLinha);
							}
						}
					}
					
					if (ValidatorUtil.isNotEmpty(projeto.getHistorico())){
						for (HistoricoProjetoPesquisa historico : projeto.getHistorico()){
							HistoricoProjetoPesquisa novoHistorico = CloneUtil.clone(historico);
							novoHistorico.setId(0);
							novoHistorico.setProjeto(null);
							
							novoProjeto.getHistorico().add(novoHistorico);
						}
					}
					
					if (ValidatorUtil.isNotEmpty(projeto.getMembros())){
						for (MembroProjeto membro : projeto.getMembros()){
							if (relacionamentoDePara.containsKey(membro.getRelacionamento())){
								MembroProjeto novoMembro = CloneUtil.clone(membro);
								novoMembro.setId(0);
								novoMembro.setPrograma(programaDestino);
								novoMembro.setRelacionamento(relacionamentoDePara.get(membro.getRelacionamento()));
								novoMembro.setDocente(null);
								novoMembro.setDiscente(null);
								novoMembro.setPartExterno(null);
								
								if (ValidatorUtil.isNotEmpty(membro.getDocente()))
									novoMembro.setDocente(docenteDePara.get(membro.getDocente()));
								else if (ValidatorUtil.isNotEmpty(membro.getDiscente()))
									novoMembro.setDiscente(discenteDePara.get(membro.getDiscente()));
								else if (ValidatorUtil.isNotEmpty(membro.getPartExterno()))
									novoMembro.setPartExterno(participanteDePara.get(membro.getPartExterno()));
								
								novoProjeto.getMembros().add(novoMembro);
							}
						}
					}
					
					cadastrar(novoProjeto);
					projetoPesquisaDePara.put(projeto, novoProjeto);
					
					if (status != null)
						status.notificaValorStatusMigracao(ProjetoPesquisa.class, projeto.getId(), novoProjeto.getId());
				}
			} catch (Exception e){
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar o projeto de pesquisa "+projeto.getNome().toUpperCase()+" migrado.", e);
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				
				throw ex;
			}
		}
		return projetoPesquisaDePara;
			
	}
	
	public Map<ProjetoPesquisa,ProjetoPesquisa> fundiProjetoPesquisa(List<ProjetoPesquisa> projetos, Map<ProgramaFinanciador,ProgramaFinanciador> financiadorDePara, 
			Map<LinhaPesquisa,LinhaPesquisa> linhaDePara, Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, Map<Docente,Docente> docenteDePara, 
			Map<Discente,Discente> discenteDePara, Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara, Programa programaOrigem, 
			Programa programaDestino, Date dataReferencia, StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(projetos))
			throw new NegocioException("Não foram informados projetos de pesquisa para migração.");
		
		List<ProjetoPesquisa> projetosBD = getGenericDao().findByField(ProjetoPesquisa.class, "programa.id", programaOrigem.getId());
		for (ProjetoPesquisa p : projetosBD) {
			ValidatorUtil.isNotEmpty(p.getFinanciadores());
			ValidatorUtil.isNotEmpty(p.getHistoricoLinha());
			ValidatorUtil.isNotEmpty(p.getHistorico());
			ValidatorUtil.isNotEmpty(p.getMembros());
		}
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (ProjetoPesquisa projeto : projetos){
			if (!projetosBD.contains(projeto))
				erros.addErro("O projeto de pesquisa "+projeto.getNome().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
			
			if (!projeto.getSituacaoAtual().getSituacao().isEmAndamento() && projeto.getSituacaoAtual().getDataSituacao().before(dataReferencia)){
				erros.addErro("A situação atual do projeto de pesquisa "+projeto.getNome().toUpperCase()+" é anterior a data de referência da fusão ("
						+CalendarUtil.formatDate(dataReferencia)+").");
			}
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		Map<ProjetoPesquisa, ProjetoPesquisa> projetoPesquisaDePara = new HashMap<>();	
		for (ProjetoPesquisa projeto : projetosBD){
			if (projetos.contains(projeto)){
				
				try {
					ProjetoPesquisa novoProjeto = CloneUtil.clone(projeto);
					novoProjeto.setId(0);
					novoProjeto.setPrograma(programaDestino);
					novoProjeto.setFinanciadores(new ArrayList<FinanciadorProjeto>());
					novoProjeto.setHistoricoLinha(new ArrayList<ProjetoLinhaPesquisa>());
					novoProjeto.setHistorico(new ArrayList<HistoricoProjetoPesquisa>());
					novoProjeto.setMembros(new ArrayList<MembroProjeto>());
					
					if (ValidatorUtil.isNotEmpty(projeto.getFinanciadores())){
						for (FinanciadorProjeto financiador : projeto.getFinanciadores()){
							
							if (MigracaoProgramaHelper.isDataReferenciaNoPeriodo(dataReferencia, financiador.getDataInicio(), financiador.getDataFim())
									&& financiadorDePara.containsKey(financiador.getProgramaFinanciador())){
								FinanciadorProjeto novoFinanciador = CloneUtil.clone(financiador);
								novoFinanciador.setId(0);
								novoFinanciador.setProjeto(null);
								novoFinanciador.setPrograma(programaDestino);
								novoFinanciador.setProgramaFinanciador(financiadorDePara.get(financiador.getProgramaFinanciador()));
								
								novoProjeto.getFinanciadores().add(novoFinanciador);
							}
						}
					}
					
					if (ValidatorUtil.isNotEmpty(projeto.getHistoricoLinha())){
						
						List<ProjetoLinhaPesquisa> linhaProjeto = new ArrayList<>(projeto.getHistoricoLinha());
						Collections.sort(linhaProjeto);
						
						for (ProjetoLinhaPesquisa linha : linhaProjeto){
							
							if (linhaDePara.containsKey(linha.getLinhaPesquisa())){
								ProjetoLinhaPesquisa novaLinha = CloneUtil.clone(linha);
								novaLinha.setId(0);
								novaLinha.setPrograma(programaDestino);
								novaLinha.setLinhaPesquisa(linhaDePara.get(linha.getLinhaPesquisa()));
								novaLinha.setProjetoPesquisa(null);
								
								if (novaLinha.getDataInicio().before(novaLinha.getLinhaPesquisa().getDhInicio()))
									novaLinha.setDataInicio(novaLinha.getLinhaPesquisa().getDhInicio());
								
								novoProjeto.getHistoricoLinha().add(novaLinha);
							}
						}
						
						if (novoProjeto.getHistoricoLinha().isEmpty()){
							ProjetoLinhaPesquisa linha = linhaProjeto.get(linhaProjeto.size()-1);
							
							if (linhaDePara.containsKey(linha.getLinhaPesquisa())){
								ProjetoLinhaPesquisa novaLinha = CloneUtil.clone(linha);
								novaLinha.setId(0);
								novaLinha.setPrograma(programaDestino);
								novaLinha.setLinhaPesquisa(linhaDePara.get(linha.getLinhaPesquisa()));
								novaLinha.setProjetoPesquisa(null);
								
								if (novaLinha.getDataInicio().before(novaLinha.getLinhaPesquisa().getDhInicio()))
									novaLinha.setDataInicio(novaLinha.getLinhaPesquisa().getDhInicio());
								
								novoProjeto.getHistoricoLinha().add(novaLinha);
							}
						}
					}
					
					if (ValidatorUtil.isNotEmpty(projeto.getHistorico())){
						for (HistoricoProjetoPesquisa historico : projeto.getHistorico()){
							
							if (historico.getSituacao().isEmAndamento() || historico.getDataSituacao().after(dataReferencia)){
								HistoricoProjetoPesquisa novoHistorico = CloneUtil.clone(historico);
								novoHistorico.setId(0);
								novoHistorico.setProjeto(null);
								
								novoProjeto.getHistorico().add(novoHistorico);
							}
						}
					}
					
					if (ValidatorUtil.isNotEmpty(projeto.getMembros())){
						for (MembroProjeto membro : projeto.getMembros()){
							
							if (MigracaoProgramaHelper.isDataReferenciaNoPeriodo(dataReferencia, membro.getDataInicio(), membro.getDataFim())
									&& relacionamentoDePara.containsKey(membro.getRelacionamento())){
								MembroProjeto novoMembro = CloneUtil.clone(membro);
								novoMembro.setId(0);
								novoMembro.setPrograma(programaDestino);
								novoMembro.setRelacionamento(relacionamentoDePara.get(membro.getRelacionamento()));
								novoMembro.setDocente(null);
								novoMembro.setDiscente(null);
								novoMembro.setPartExterno(null);
								
								if (ValidatorUtil.isNotEmpty(membro.getDocente()))
									novoMembro.setDocente(docenteDePara.get(membro.getDocente()));
								else if (ValidatorUtil.isNotEmpty(membro.getDiscente()))
									novoMembro.setDiscente(discenteDePara.get(membro.getDiscente()));
								else if (ValidatorUtil.isNotEmpty(membro.getPartExterno()))
									novoMembro.setPartExterno(participanteDePara.get(membro.getPartExterno()));
								
								if(coletaHelper.isPeriodoContidoVigenciaPrograma(novoMembro.getIPessoaCategoriaMembro(), novoMembro.getDataInicio(), novoMembro.getDataFim()))
									novoProjeto.getMembros().add(novoMembro);
							}
						}
					}
					
					cadastrar(novoProjeto);
					projetoPesquisaDePara.put(projeto, novoProjeto);
					
					if (status != null)
						status.notificaValorStatusMigracao(ProjetoPesquisa.class, projeto.getId(), novoProjeto.getId());
				} catch (Exception e){
					NegocioException ex = new NegocioException("Ocorreu um erro ao salvar a fusão do projeto de pesquisa "+projeto.getNome().toUpperCase()+".", e);
					if (e instanceof NegocioException)
						ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
					
					throw ex;
				}
			}
		}
		return projetoPesquisaDePara;
			
	}
	
	public void validaDadosObrigatorios(ProjetoPesquisa obj, boolean isAlterar, Programa programa) throws NegocioException {
		validador.validaDadosObrigatorios(obj, isAlterar, programa);
	}

	public ListaMensagemNegocio validaAddMembro(MembroProjeto membro, ProjetoPesquisa obj) throws NegocioException {
		return validador.validaAddMembro(membro, obj);
	}
	
	public ListaMensagemNegocio validaAddFinanciador(FinanciadorProjeto financiador, ProjetoPesquisa obj) throws NegocioException {
		return validador.validaAddFinanciador(financiador, obj);
	}
	
	public void validaAddSituacao(HistoricoProjetoPesquisa historicoSituacao, ProjetoPesquisa obj) throws NegocioException {
		validador.validaAddSituacao(historicoSituacao, obj);
	}
	
	public ListaMensagemNegocio validaAddLinhaPesquisa(ProjetoPesquisa obj, ProjetoLinhaPesquisa projetoLinhaPesquisa) throws NegocioException {
		return validador.validaAddLinhaPesquisa(obj, projetoLinhaPesquisa);
	}
	
	public ListaMensagemNegocio validaRemocaoLinhaPesquisa(long idLinhaPesquisa, long idProjeto) {
		return validador.validaRemocaoLinhaPesquisa(idLinhaPesquisa, idProjeto);
	}
}
