package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoLinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.FinanciadorProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoLinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.InformacoesContextoEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DocenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.HistoricoProjetoPesquisaColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ParticipanteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.PosDocColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ProjetoPesquisaColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

/**
 * Verificador de pendências para a categoria projeto de pesquisa
 * @author Jusabe Samuel
 */
public class ExecutorVerificacaoPendenciaProjetoPesquisa extends AbstractExecutorVerificacaoPendencia {

	@Inject
	private ProjetoPesquisaColetaDao projetoDao;
	
	@Inject
	private DocenteColetaDao docenteColetaDao;
	
	@Inject
	private ParticipanteColetaDao participanteColetaDao;
	
	@Inject
	private HistoricoProjetoPesquisaColetaDao historicoProjetoPesquisaColetaDao;
	
	@Inject
	private ProjetoLinhaPesquisaDao projetoLinhaPesquisaDao;
	
	@Inject
	private InformacoesContextoEnvioColeta info;

	@Inject
	private PosDocColetaDao posDocColetaDao;
	
	@Inject
	private EgressoDao egressoDao;
	
	@Override
	public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
		this.categoria = ECategoriaVerificacaoPendencia.PROJETOPESQUISA;
		this.parametros = parametros;
		this.observer = observer;
	}

	@Override
	public void executarVerificacao() throws SQLException {
		
		List<ProjetoPesquisa> projetos = projetoDao.findByPrograma(getIdPrograma(), getAnoBaseCalendario(), false);
		
		if(isEmpty(projetos)){
			
			addPendenciaErro("O programa deve possuir ao menos um projeto de pesquisa associado.");
			
		}else{
			
			preencherInformacoesContextoEnvioColeta(projetos);
			
			Map<Long, Boolean> naturezasProjeto = projetoDao.findNaturezasAtivas();
			
			HashMap<ProjetoPesquisa, List<ProjetoLinhaPesquisa>> mapaProjetoLinhaPesquisa = projetoLinhaPesquisaDao.findByProjetoPesquisa(SucupiraUtil.getIdsObjetos(projetos));
			
			for(ProjetoPesquisa projeto : projetos){

				Pendencia pendencias = criarPendencia(projeto.getNome().toUpperCase(), projeto);
				
				projeto.setSituacaoInicial(info.getSituacaoInicialProjeto().get(projeto));
				projeto.setMembros(info.getMembrosProjeto().get(projeto));
				projeto.setFinanciadores(info.getFinanciadoresProjeto().get(projeto));
				
				validateDadosObrigatorios(projeto, pendencias);
					
				validateContextoProjeto(mapaProjetoLinhaPesquisa.get(projeto), naturezasProjeto, projeto, pendencias);
				
				validateMembrosProjeto(info, projeto, pendencias);
				
				validateFinanciadoresProjeto(projeto, pendencias);
				
				addPendencia(pendencias);
			}
			
		}
	}

	/**
	 * Preenche os dados necessários para a validação do projeto de pesquisa
	 * @param projetos
	 * @return
	 */
	private InformacoesContextoEnvioColeta preencherInformacoesContextoEnvioColeta(List<ProjetoPesquisa> projetos) {
		List<Long> idsProjeto = SucupiraUtil.getIdsObjetos(projetos);
		
		info.setSituacaoInicialProjeto(historicoProjetoPesquisaColetaDao.findSituacaoInicial(idsProjeto));
		
		//Sem o ano base para se verificar pendências sobre todos os membros e financiadores
		info.setMembrosProjeto(projetoDao.findMembros(idsProjeto, getAnoBaseCalendario()));
		info.setFinanciadoresProjeto(projetoDao.findFinanciadores(idsProjeto, 0));
		
		HashSet<Long> idsParticipante = new HashSet<Long>();
		HashSet<Long> idsDocente = new HashSet<Long>();
		HashSet<Long> idsPosDoc = new HashSet<>();
		for(ProjetoPesquisa projeto : projetos){
			List<MembroProjeto> membros = info.getMembrosProjeto().get(projeto);
			if(isNotEmpty(membros)){
				for(MembroProjeto m : membros){
					if(isNotEmpty(m.getDocente()))
						idsDocente.add(m.getDocente().getId());
					else if(isNotEmpty(m.getPartExterno()))
						idsParticipante.add(m.getPartExterno().getId());
					else if (isNotEmpty(m.getPosDoc()))
						idsPosDoc.add(m.getPosDoc().getId());
				}
			}
		}
		
		if(isNotEmpty(idsDocente))
			info.setDatasDocentePrograma(docenteColetaDao.findDatasPrograma(idsDocente));
		if(isNotEmpty(idsParticipante))
			info.setDatasParticipantePrograma(participanteColetaDao.findDatasPrograma(idsParticipante));
		if(isNotEmpty(idsPosDoc))
			info.setDatasPosDocPrograma(posDocColetaDao.findDatasPosDoc(idsPosDoc));
		
		return info;
	}

	/**
	 * Valida o contexto do projeto (linha, natureza e area de concentração)
	 * @param listaProjetoLinhaPesquisa
	 * @param naturezasProjeto
	 * @param projeto
	 * @param pendencias
	 */
	private void validateContextoProjeto(List<ProjetoLinhaPesquisa> listaProjetoLinhaPesquisa, Map<Long, Boolean> naturezasProjeto, ProjetoPesquisa projeto, Pendencia pendencias) {

		validateProjetoLinhaPesquisa(listaProjetoLinhaPesquisa, projeto, pendencias);
		
		if(!isEmpty(projeto.getNatureza()) && !naturezasProjeto.containsKey(projeto.getNatureza().getId())){
			pendencias.addMensagemErro("A natureza do projeto associada ao projeto não existe.");
		}
		
	}

	/**
	 * Valida se a lista de {@link ProjetoLinhaPesquisa} está de acordo com as regras do programa
	 * @param listaProjetoLinhaPesquisa
	 * @param projeto
	 * @param pendencias
	 */
	private void validateProjetoLinhaPesquisa(List<ProjetoLinhaPesquisa> listaProjetoLinhaPesquisa, ProjetoPesquisa projeto, Pendencia pendencias) {
		if(isEmpty(listaProjetoLinhaPesquisa)){
			
			pendencias.addMensagemErro("O projeto não possui uma linha de pesquisa/área de concentração.");
			
		}else{
			
			Date dataInicioProjeto = projeto.getDataInicio();
			Date dataFimProjeto = projeto.getSituacao().isInativo() ? projeto.getSituacaoAtual().getDataSituacao() : null;

			for(ProjetoLinhaPesquisa plp : listaProjetoLinhaPesquisa){
				LinhaPesquisa linha = plp.getLinhaPesquisa();
				if(!PeriodoUtil.isDataContidoPeriodoDescartandoHoras(plp.getDataInicio(), dataInicioProjeto, dataFimProjeto)){
					pendencias.addMensagemErro(String.format("A linha de pesquisa/área de concentração %s tem início no projeto dia %s o qual deve está compreendida na vigência do projeto que é de %s a %s.", 
															 linha.getNomeLinhaArea(),
															 StringUtil.formataData(plp.getDataInicio()),
															 StringUtil.formataData(dataInicioProjeto),
															 StringUtil.formataData(dataFimProjeto, "-")));
				}
				if(!PeriodoUtil.isDataContidoPeriodoDescartandoHoras(plp.getDataInicio(), linha.getDhInicio(), linha.getDhFim())){
					pendencias.addMensagemErro(String.format("A linha de pesquisa/área de concentração %s deve respeitar sua vigência no programa que é de %s a %s.", 
							 linha.getNomeLinhaArea(),
							 StringUtil.formataData(linha.getDhInicio()),
							 StringUtil.formataData(linha.getDhFim(), "-")));
				}
			}

			ProjetoLinhaPesquisa plpParaSerColetado = getProjetoLinhaPesquisaParaSerColetado(listaProjetoLinhaPesquisa, getAnoBaseCalendario());
			if(plpParaSerColetado == null){
				pendencias.addMensagemErro(String.format("O projeto não possui uma linha de pesquisa/área de concentração para o ano base %s.", getAnoBaseCalendario()));
			}
			
			ProjetoLinhaPesquisa ultimaPlp = listaProjetoLinhaPesquisa.get(listaProjetoLinhaPesquisa.size()-1);
			if(ultimaPlp.getLinhaPesquisa().getDhFim() != null){
				if(CalendarUtil.getAno(ultimaPlp.getLinhaPesquisa().getDhFim()) <= getAnoBaseCalendario() && 
						(dataFimProjeto == null || !CalendarUtil.isOrdemTemporal(dataFimProjeto, ultimaPlp.getLinhaPesquisa().getDhFim(), true))){
					pendencias.addMensagemErro(String.format("A última linha de pesquisa/área de concentração (%s - %s) associada ao projeto foi finalizada no dia %s. É necessário adicionar uma nova linha ou finalizar o projeto até esta data.", 
											   ultimaPlp.getLinhaPesquisa().getNome(),
											   ultimaPlp.getLinhaPesquisa().getNomeArea(),
											   StringUtil.formataData(ultimaPlp.getLinhaPesquisa().getDhFim())));
				}
			}
			
		}
	}

	/**
	 * Retorna o {@link ProjetoLinhaPesquisa} a ser coletado no ano base, ou seja,
	 * será a ultima linha com o ano de início menor ou igual ao ano base
	 * @param listaProjetoLinhaPesquisa
	 * @param anoBaseCalendario
	 * @return
	 */
	private ProjetoLinhaPesquisa getProjetoLinhaPesquisaParaSerColetado(List<ProjetoLinhaPesquisa> listaProjetoLinhaPesquisa, int anoBaseCalendario) {
		ProjetoLinhaPesquisa plpParaSerColetado = null;
		for(ProjetoLinhaPesquisa plp : listaProjetoLinhaPesquisa){
			if(CalendarUtil.getAno(plp.getDataInicio()) <= anoBaseCalendario){
				plpParaSerColetado = plp;
			}
		}
		return plpParaSerColetado;
	}

	/**
	 * Valida os membros do projeto
	 * @param info
	 * @param projeto
	 * @param pendencias
	 */
	private void validateMembrosProjeto(InformacoesContextoEnvioColeta info, ProjetoPesquisa projeto, Pendencia pendencias) {
		
		if(isEmpty(projeto.getMembros())){
			pendencias.addMensagemErro("O projeto não possui membros vigentes no período coletado de "+getAnoBaseCalendario()+".");
		
		}else{
			/* Verifica se o projeto possui algum Responsável. */
			if(projeto.getSituacaoInicial() != null && !projeto.isPossuiResponsavel(projeto.getSituacaoInicial().getDataSituacao())){
				pendencias.addMensagemErro(	"O projeto deve possuir um responsável, sendo este um docente ou participante externo do programa, " +
											" no período coletado de "+getAnoBaseCalendario()+". Caso exista um responsável selecionado, verificar " +
											"se o período de participação do mesmo está contido no período de coleta.");
			}
			
			List<Pair<Date, Date>> datasMembrosResponsaveis = new ArrayList<Pair<Date,Date>>();
			HashMap<Pessoa, ArrayList<Pair<Date,Date>>> mapDatasPessoa = new HashMap<Pessoa, ArrayList<Pair<Date,Date>>>();
			
			for(MembroProjeto m : projeto.getMembros()){
				
				if(m.isResponsavelProjeto())
					datasMembrosResponsaveis.add(new Pair<Date, Date>(m.getDataInicio(), m.getDataFim()));
				
				if(!mapDatasPessoa.containsKey(m.getRelacionamento().getPessoa()))
					mapDatasPessoa.put(m.getRelacionamento().getPessoa(), new ArrayList<Pair<Date, Date>>());
				
				mapDatasPessoa.get(m.getRelacionamento().getPessoa()).add(new Pair<Date, Date>(m.getDataInicio(), m.getDataFim()));

				validateVigenciaMembro(info, pendencias, projeto, m);
				
				if(m.isResponsavelProjeto() && m.getCategoria().isDiscente()){
					pendencias.addMensagemErro("O responsável pelo projeto deve ser um docente ou um participante externo.");
				}
			}
			
			if(CalendarUtil.isConcomitante(datasMembrosResponsaveis)){
				pendencias.addMensagemErro("Os membros responsáveis não podem ter períodos de vigência concomitantes.");
			}
			
			for(Pessoa pessoaMembro : mapDatasPessoa.keySet()){
				if(CalendarUtil.isConcomitante(mapDatasPessoa.get(pessoaMembro))){
					pendencias.addMensagemErro("O membro do projeto "+pessoaMembro.getNmPessoa()+" possui períodos de vigência concomitantes.");
				}
			}
		}
	}

	/**
	 * Valida a vigência do membro do projeto no programa
	 * @param info
	 * @param pendencias
	 * @param m
	 * @param dataFimConsiderada
	 */
	private void validateVigenciaMembro(InformacoesContextoEnvioColeta info, Pendencia pendencias, ProjetoPesquisa projeto, MembroProjeto m) {
		
		if(!info.isEntidadeAtiva(m, m.getDataInicio(), m.getDataFim())){
			pendencias.addMensagemErro("A vigência do(a) " +
										m.getDescricaoCategoria().toLowerCase() + " " +
										m.getPessoa().getNmPessoa() +
										" no projeto de pesquisa(" +
										StringUtil.formataData(m.getDataInicio()) + " a " + (isEmpty(m.getDataFim()) ? "-" : StringUtil.formataData(m.getDataFim())) +
										") deve estar compreendida no período de seu registro no programa. " +
										"Caso a vigência não seja contínua, o(a) " +
										m.getDescricaoCategoria().toLowerCase() +
										" será considerado inativo(a) durante este período que estiver em aberto.");
		}
		
		if(projeto.getSituacaoInicial() != null){
			if(!CalendarUtil.isOrdemTemporal(projeto.getSituacaoInicial().getDataSituacao(), m.getDataInicio(), true)){
				pendencias.addMensagemErro("O "+TipoRelacionamentoPessoa.getTipoDescricao(m.getRelacionamento().getTipoRelacionamento().getId()).toLowerCase() +
										" " +m.getRelacionamento().getPessoa().getNmPessoa() + " membro do projeto" +
										" possui sua data de início de participação no projeto anterior a data de início do mesmo.");
			}
		}
		
		if (m.getIPessoaCategoriaMembro() instanceof Egresso){
            List<Long> idsEgresso = new ArrayList<Long>();
            idsEgresso.add(m.getIPessoaCategoriaMembro().getId());
            Map<Long, Date> mapaEgressoDataTitulacao = egressoDao.findMapIdEgressoDataTitulacao(idsEgresso);
            Date dataTitulacaoEgresso = mapaEgressoDataTitulacao.get(m.getIPessoaCategoriaMembro().getId());
            Date dataTitulacaoMaisUm = CalendarUtil.incrementarDias(dataTitulacaoEgresso,1);
            if (m.getDataInicio().before(dataTitulacaoMaisUm)) {
            	String erro = "O período da participação do egresso " + m.getPessoa().getNmPessoa() + " no projeto de pesquisa (" + CalendarUtil.format(m.getDataInicio(), "dd/MM//yyyy");
            	if (ValidatorUtil.isNotEmpty(m.getDataFim()))
            		erro += " a " + CalendarUtil.format(m.getDataFim(), "dd/MM//yyyy");
            	erro+= ") deve ser posterior à sua titulação como discente no programa.";
            	pendencias.addMensagemErro(erro);
            }
        }
		
	}

	/**
	 * Valida os financiadores do projeto
	 * @param info
	 * @param projeto
	 * @param pendencias
	 */
	private void validateFinanciadoresProjeto(ProjetoPesquisa projeto, Pendencia pendencias) {
		if(isNotEmpty(projeto.getFinanciadores())){
			
			for(FinanciadorProjeto f : projeto.getFinanciadores()){
				/* Verifica se o financiador ainda está associado ao programa. */
				if(f.getProgramaFinanciador().getDtFim() != null){
					pendencias.addMensagemErro(" O financiador " + f.getProgramaFinanciador().getFinanciador().getPessoa().getNmPessoa() + 
											" com o programa fomento " + f.getProgramaFinanciador().getNomeProgramaFomento() +
											" não está associado ao programa. Caso o mesmo apareça em sua " +
											"listagem, remova a associação e a faça novamente.");
				}
				/* Verifica se o financiador foi removido. */
				else if(f.getProgramaFinanciador().getFinanciador().getDhFim() != null){
					pendencias.addMensagemErro("O financiador " + f.getProgramaFinanciador().getFinanciador().getPessoa().getNmPessoa() + 
											" foi removido pela CAPES.");
				}
				
				/* Verifica se o financiador possui um programa de fomento associado. */
				if(isEmpty(f.getProgramaFinanciador().getProgramaCapes()) && isEmpty(f.getProgramaFinanciador().getProgramaExterno())){
					pendencias.addMensagemErro("O financiador " + f.getProgramaFinanciador().getFinanciador().getPessoa().getNmPessoa() + 
											" vinculado ao projeto de pesquisa não possui um programa de fomento associado.");
				}
				
				if(!isEmpty(f.getProgramaFinanciador().getProgramaExterno()) && !isEmpty(f.getProgramaFinanciador().getProgramaExterno().getDataFim())){
					pendencias.addMensagemErro("O programa de fomento externo " + 
											f.getProgramaFinanciador().getProgramaExterno().getNmProgramaExterno().toUpperCase() +
											" vinculado ao financiador " + 
											f.getProgramaFinanciador().getFinanciador().getPessoa().getNmPessoa() +
											" é inválido.");
				}
			}
		}
	}

	/**
	 * Valida os dados obrigatórios
	 * @param info
	 * @param projeto
	 * @param pendencias
	 */
	private void validateDadosObrigatorios(ProjetoPesquisa projeto, Pendencia pendencias) {
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(projeto.getNome(), "Nome", lista);
		ValidatorUtil.validateRequired(projeto.getDescricao(), "Descrição", lista);
		ValidatorUtil.validateRequired(projeto.getSituacao(), "Situação", lista);
		ValidatorUtil.validateRequired(projeto.getNatureza(), "Natureza", lista);
		
		if(!lista.isEmpty()){
			pendencias.addMensagemErro("Há dados obrigatórios que não foram informados.");
		}
		
		if(isEmpty(projeto.getSituacaoInicial())){
			pendencias.addMensagemErro("A data de início do projeto não foi informada.");
		}
	}
	
}
