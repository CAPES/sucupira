package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.sucupira.coletaonline.dao.ConteudoMetadadoDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoLinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.ConteudoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaCurso;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoLinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.dominio.TurmaDisciplinaCurso;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaIdiomaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaTipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIdioma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.negocio.ProgramaHelper;
import br.gov.capes.sucupira.ppgcoleta.dao.DadosColetaDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.FilaProcessamento;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DiscenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DisciplinaColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DocenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.EgressoColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.FinanciadorColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.LinhaPesquisaColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.MinterDinterColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ParticipanteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ProducaoColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ProducaoRelevanteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ProgramaColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ProjetoPesquisaColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.TrabalhoConclusaoColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.TurmaColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.jsf.VerificadorPendenciaColetaMBean;
import br.gov.capes.sucupira.ppgcoleta.negocio.ProcessadorEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.util.EgressoUtil;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

@Named
@SessionScoped
public class ColetaDadosMBean extends VerificadorPendenciaColetaMBean{

	private final String TRANSACAO_SOLICITAR = "portais.coordPrograma.solicitarDadosColeta";
	
	private final String COMPROVANTE_ENVIO_COLETA = "/ppg_coleta/verificacao_pendencia_envio/comprovanteEnvioColeta";
	
	private final String CONFERENCIA_DADOS_ENVIO = "/ppg_coleta/verificacao_pendencia_envio/conferenciaDadosEnvioColeta";

	/** Representa a validações de informações de senha e CPF */
	@Inject
	private ConfirmacaoCpfSenha confirm;

	@Inject
	private PosDocDao posDocDao;

    @Inject
    private EgressoDao egressoDao;

    @Inject
    private EgressoUtil egressoUtil;

    @Inject
    private MinterDinterColetaDao minterDinterColetaDao;
	
	/** Responsável pelas validações de regra de negócio de envio do coleta */
	@EJB
	private ProcessadorEnvioColeta processadorEnvioColeta;

	private FilaProcessamento filaProcessamento;
	
	private boolean leuTermosEnvioDadosColeta, exibirProducoesRelevantes;
	
	/** Lista dos itens e respostas do proposta do programa */
	private List<MetadadosPrograma> listaMetadadosPrograma;
	
	/** Lista das linhas de pesquisa do programa */
	private List<LinhaPesquisa> linhas;
	
	/** Lista dos projetos de pesquisa do programa */
	private List<ProjetoPesquisa> projetos;
	
	/** Lista das disciplinas do programa */
	private List<Disciplina> disciplinas;
	
	/** Lista das turmas do programa */
	private List<Turma> turmas;
	
	/** Lista dos docentes do programa */
	private List<Docente> docentes;
	
	/** Lista dos discentes do programa */
	private List<Discente> discentes;
	
	/** Lista dos participantes externos do programa */
	private List<ParticipanteProgramaIes> participantes;
	
	/** Lista dos financiadores do programa */
	private List<ProgramaFinanciador> financiadores;
	
	/** Lista das produçães intelectuais do programa */
	private Map<Long, List<Producao>> producoes;
	
	/** Lista das produçães relevantes do programa */
	private Map<Long, List<ProducaoRelevante>> producoesRelevantes;
	
	/** Lista dos trabalhos de conclusão do programa */
	private List<TrabalhoConclusao> trabalhos;

	/** Lista de cursos do programa */
	private List<Curso> cursos;
	
	/** Clientela associada ao programa */
	private ClientelaPrograma clientelaPrograma;
	
	private List<PosDoc> listaPosDocs;

    private List<Egresso> listaEgresso;

    private List<ProgramaMinterDinter> listaMinterDinter;
	
	/**
	 * Responsável por validar se é permitido o envio dos dados do coleta
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private boolean validatePreEnviarDadosColeta() throws DAOException{
		
		ListaMensagens lista = new ListaMensagens();
		
		clientelaPrograma = getDao(ClientelaProgramaDao.class).findVigente(getProgramaAtual().getId(), calendarioAtualColeta.getId());
		
		if (ValidatorUtil.isEmpty(clientelaPrograma)) {
			if(FacadeFabricaDao.getFabricaColeta().getAddProgramaDao().existeSituacaoRetornadaParaProgramaNoCalendario(getProgramaAtual().getId(), calendarioAtualColeta.getId())){
				clientelaPrograma = getDao(ClientelaProgramaDao.class).findClientelaDeProgramaColetadoComCalendarioEmPeriodoDeHomologacao(getProgramaAtual().getId(), calendarioAtualColeta.getId());
			}	
		}
		
		if(CalendarUtil.getAno(getProgramaAtual().getDataInicioFuncionamento()) > getAnoBaseCalendario()){
			lista.addErro("A data de início do programa deve ser menor que o ano base de referência do envio do coleta.");
		}
		
		if(ValidatorUtil.isEmpty(clientelaPrograma)){
			lista.addErro("Não é possível realizar o envio do coleta, pois o programa não está alocado para o envio dos dados ou o prazo do envio foi ultrapassado.");
		}
		
		if(!isPermiteEnviarDadosColeta()){
			if(getObserver().existeMensagemErro()){
				lista.addErro("Não é possível prosseguir, pois existem dados pendentes de atualização no programa.");
			}
            if(getObserver().isOcorreuErro()){
                lista.addErro("Não é possível prosseguir, pois ocorreu erro na verificação de dados do coleta.");
            }
			if(!getObserver().isProcessamentoFinalizado()){
				lista.addErro("Não é possível prosseguir, pois a verificação de pendências ainda não terminou.");
			}
		}
		
		ProgramaInstituicaoEnsino piesPrincipal = getDao(ProgramaInstituicaoEnsinoDao.class).findPrincipalProjetadoByPrograma(getProgramaAtual().getId());
		if(ValidatorUtil.isEmpty(piesPrincipal) || piesPrincipal.getInstituicaoEnsino().getId() != getIesAtual().getId()){
			lista.addErro("É preciso ser o coordenador da instituição principal para enviar os dados do coleta.");
		}
		
		Programa programa = getGenericDao().findByPrimaryKey(Programa.class, getProgramaAtual().getId());
		TipoSituacao tipoSituacao = ProgramaHelper.situacaoProgramaDeAcordoComSituacaoDosCursos(programa, programa.getCursos(),true); 
		
		if(	programa.getSituacaoPrograma().getTipoSituacao().isEmProjeto() || programa.getSituacaoPrograma().getTipoSituacao().isDesativado() ||  
				tipoSituacao.isDesativado() || tipoSituacao.isEmProjeto()){
			lista.addErro("Não é possível prosseguir, pois o programa encontra-se com status " + tipoSituacao.getDenominacao().toUpperCase() + ".");
		}
		
		if(lista.isEmpty() && getObserver().isExecutouVerificacaoParcial()){
			lista.addErro(	"Foi detectada uma verificação parcial de erros antes do envio, o que pode acarretar em novas pendências nas outras categorias. " +
							"Por favor, execute uma verificação de erros completa antes de realizar o envio dos dados.");
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método de entrada para a tela de conferência de dados para o envio do coleta
	 * @return
	 * @throws DAOException
	 */
	public String preEnviarDadosColeta() throws DAOException{
		
		checkTransacao(TRANSACAO_SOLICITAR);
		
		leuTermosEnvioDadosColeta = false;
		
		clientelaPrograma = new ClientelaPrograma();
		
		if(!validatePreEnviarDadosColeta()){
			return null;
		}
		
		if(!ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.HABILITA_ENVIO_COLETA)){
			addMensagemAviso("O envio da coleta de dados dos programas de pós-graduação encontra-se bloqueado.");
			return null;
		}
		
		resetListas();
		carregaDadosPrograma();
		carregarProposta();
		carregarParticipantes();
		
		return redirect(CONFERENCIA_DADOS_ENVIO);
	}
	
	/**
	 * Valida os dados para o envio do coleta
	 * @return
	 */
	private boolean validateEnviarDadosColeta() {
		
		ListaMensagens lista = new ListaMensagens();
		
		confirm.validate(lista);
		
		Programa programa = getGenericDao().findByPrimaryKey(Programa.class, getProgramaAtual().getId());
		
		if(programa.getSituacaoPrograma().getTipoSituacao().isEmFuncionamento()){
			if(CalendarUtil.getAno(programa.getDataCadastro()) > calendarioAtualColeta.getAnoBase()){
				lista.addErro("Não é possível enviar os dados da coleta para o ano base de " + calendarioAtualColeta.getAnoBase() + ", pois o programa não estava em funcionamento neste ano.");
			}
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por persistir os dados do coleta
	 * 
	 * @return
	 * @throws ArqException
	 */
	public String enviarDadosColeta() throws ArqException{
		
		if(!validateEnviarDadosColeta()){
			return null;
		}
		
		if(!ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.HABILITA_ENVIO_COLETA)){
			addMensagemAviso("O envio da coleta de dados dos programas de pós-graduação encontra-se bloqueado.");
			return null;
		}
		
		if(isEmpty(getUsuarioLogado().getEmail())){
			getUsuarioLogado().setEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(getUsuarioLogado().getPessoaFisica().getId()));
		}
		
		
		ClientelaPrograma clientelaPrograma = getDao(ClientelaProgramaDao.class).findVigente(getProgramaAtual().getId(), calendarioAtualColeta.getId());
		
		if (ValidatorUtil.isEmpty(clientelaPrograma)) {
			if(FacadeFabricaDao.getFabricaColeta().getAddProgramaDao().existeSituacaoRetornadaParaProgramaNoCalendario(getProgramaAtual().getId(), calendarioAtualColeta.getId())){
				clientelaPrograma = getDao(ClientelaProgramaDao.class).findClientelaDeProgramaColetadoComCalendarioEmPeriodoDeHomologacao(getProgramaAtual().getId(), calendarioAtualColeta.getId());
			}	
		}
		
		filaProcessamento = processadorEnvioColeta.addProgramaFilaProcessamento(clientelaPrograma, 
																				(CoordenadorPrograma) getUsuarioLogado().getCoordenador(), 
																				getUsuarioLogado().getEmail(), 
																				getUsuarioLogado().getLogin());
		
		getMBean(PortalColetaOnlineMBean.class).setPermiteColeta(false);
		
		addMensagemAviso("A solicitação do envio do Coleta de Dados " + calendarioAtualColeta.getAnoBase() + 
						 " foi efetuada com sucesso. O processamento poderá demorar até 72 horas. " +
						 "Será possível acompanhar o andamento da solicitação no caminho " +
						 "Painel de Módulos -> Portal do Coordenador -> Coleta Online -> Coleta de Dados -> Acompanhamento do Envio de Dados, " +
						 "assim que o processamento for finalizado.");
			
		
		return redirect(COMPROVANTE_ENVIO_COLETA);
	}
	
	/**
	 * Limpa as listas da tela de conferência de dados
	 */
	private void resetListas(){
		cursos = new ArrayList<>();
		listaMetadadosPrograma = new ArrayList<>();
		linhas = new ArrayList<>();
		projetos = new ArrayList<>();
		disciplinas = new ArrayList<>();
		turmas = new ArrayList<>();
		docentes = new ArrayList<>();
		discentes = new ArrayList<>();
		participantes = new ArrayList<>();
		financiadores = new ArrayList<>();
		producoes = new HashMap<>();
		producoesRelevantes = new HashMap<>();
		trabalhos = new ArrayList<>();
		listaPosDocs = new ArrayList<>();
		
		exibirProducoesRelevantes = false; 
	}
	
	/**
	 * Responsável por carregar todos os dados de um programa
	 */
	private void carregaDadosPrograma() {
		objView = getGenericDao().findByPrimaryKey(getProgramaAtual());
		
		objView.setProgramaTipoRegimeLetivo(getDao(ProgramaTipoRegimeLetivoDao.class).findByProgramaAno(objView.getId(), calendarioAtualColeta.getAnoBase()));
		objView.setAreasConcentracaoPrograma(getDao(DadosColetaDao.class).findViewAreasConcentracaoByPrograma(getProgramaAtual().getId(), calendarioAtualColeta.getAnoBase()));
		objView.setProgramasInstituicaoEnsino(getDao(ProgramaColetaDao.class).findProgramaIesByPrograma(calendarioAtualColeta.getAnoBase(), getProgramaAtual().getId(), 0));
		
		cursos = getDao(ProgramaColetaDao.class).findCursosByPrograma(getProgramaAtual().getId(), calendarioAtualColeta.getAnoBase());

		ProgramaIdioma progIdioma = getDao(ProgramaIdiomaDao.class).findProgramaIdiomaByIdPrograma(objView.getId());
		if(ValidatorUtil.isNotEmpty(progIdioma)) {
			objView.setNomeIngles(progIdioma.getNomeIngles());
		}
	}
	
	/**
	 * Gera arquivo XLS com as informações do Programa (Cursos)
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSProgramaCursos() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Nome", "Nível", "Data de Início", "Situação"});
		
		if(!ValidatorUtil.isEmpty(objView.getCursos())){
			for (Curso curso : objView.getCursos()){
				linhasXLS.add(new String[]{	curso.getNome(), 
											curso.getGrauAcademico().getDenominacao(), 
											curso.getInicioFuncionamento() == null ? "-" : CalendarUtil.format(curso.getInicioFuncionamento(),"dd/MM/yyyy"), 
											curso.getSituacaoCurso().getTipoSituacao().getDenominacao()
										});
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Gera arquivo XLS com as informações do Programa (Instituiçõees de Ensino)
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSProgramaIes() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Principal", "InstituiÃ§Ã£o de Ensino", "MunicÃ­pio", "UF"});
		
		if(!ValidatorUtil.isEmpty(objView.getProgramasInstituicaoEnsino())){
			for (ProgramaInstituicaoEnsino pies : objView.getProgramasInstituicaoEnsino()){
				String principal = (pies.getPrincipal() ? "Sim" : "Não");
				linhasXLS.add(new String[]{principal, pies.getInstituicaoEnsino().getNomeSigla(), pies.getMunicipio().getNmMunicipio(), pies.getMunicipio().getUf().getNmUf()});
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}	
	
	/**
	 * Responsável por carregar os dados da proposta do programa
	 */
	public void carregarProposta() {
		if(ValidatorUtil.isEmpty(listaMetadadosPrograma)){
			listaMetadadosPrograma = new ArrayList<MetadadosPrograma>();
			
			FormularioMetadadoPrograma formulario = getDao(FormularioMetadadoProgramaDao.class).findProjetadoColetaOnline(calendarioAtualColeta.getAnoBase(), 0,
					getProgramaAtual().getModalidade().getId(), getProgramaAtual().isRede(), getProgramaAtual().isProgramaFormacao());
			
			if(formulario != null && ValidatorUtil.isNotEmpty(formulario.getMetadados())){
				
				List<DetalheMetadadoPrograma> detalhes = new ArrayList<DetalheMetadadoPrograma>(); 
				for(MetadadosPrograma m : formulario.getMetadados()){
					detalhes.addAll(m.getDetalhesMetadadoPrograma());
				}
				
				HashMap<Long, List<ConteudoMetadado>> mapConteudo = getDao(ConteudoMetadadoDao.class).findByDetalhesProgramaMap(detalhes, getProgramaAtual().getId());
				for(MetadadosPrograma m : formulario.getMetadados()){
					for(DetalheMetadadoPrograma d : m.getDetalhesMetadadoPrograma()){
						if(mapConteudo.containsKey(d.getId())){
							d.setConteudosMetadado(mapConteudo.get(d.getId()));
						}
					}
				}
				
				listaMetadadosPrograma = formulario.getMetadados();
			}
		}
	}
	
	/**
	 * Responsável por carregar os dados das linhas de pesquisa
	 */
	public void carregarLinhas() {
		if(ValidatorUtil.isEmpty(linhas)){
			linhas = getDao(LinhaPesquisaDao.class).findGeral(false, null, null, null, calendarioAtualColeta.getAnoBase(), null, null, getProgramaAtual().getId(), true, false, null, false);
		}
	}
	
	/**
	 * Gera arquivo XLS com as informações das linhas de pesquisa
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSLinhas() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Nome", "Data de Início", "Data de Fim", "Área de Concentração"});
		
		if(!ValidatorUtil.isEmpty(linhas)){
			for (LinhaPesquisa linha : linhas){
				linhasXLS.add(new String[]{linha.getNome(), StringUtil.formataData(linha.getDhInicio()), StringUtil.formataData(linha.getDhFim()), linha.getAreaConcentracaoPrograma().getNome()});
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Responsável por carregar os dados dos projetos de pesquisa
	 * @throws DAOException 
	 */
	public void carregarProjetos() throws DAOException {
		if(ValidatorUtil.isEmpty(projetos)){
			projetos = getDao(ProjetoPesquisaDao.class).findGeral(calendarioAtualColeta.getAnoBase(), null, 0, 0, 0, 0, getProgramaAtual().getId(), 0, 0, null, null, null, null, null, null);
			if(ValidatorUtil.isNotEmpty(projetos)){
				HashMap<ProjetoPesquisa, ProjetoLinhaPesquisa> mapaProjetoLinhaPesquisa = getDao(ProjetoLinhaPesquisaDao.class).findByProjetoPesquisaAno(SucupiraUtil.getIdsObjetos(projetos), calendarioAtualColeta.getAnoBase());
				for(ProjetoPesquisa projeto : projetos){
					ProjetoLinhaPesquisa projetoLinhaPesquisa = mapaProjetoLinhaPesquisa.get(projeto);
					if(projetoLinhaPesquisa != null){
						projeto.setLinhaPesquisa(projetoLinhaPesquisa.getLinhaPesquisa());
					}
				}
			}
		}
	}
	
	/**
	 * Gera arquivo XLS com as informações dos projetos de pesquisa
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSProjetos() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Projeto de Pesquisa", "Linha de Pesquisa", "Área de Concentração", "Natureza do Projeto", "Situação"});
		
		if(!ValidatorUtil.isEmpty(projetos)){
			for (ProjetoPesquisa projeto : projetos){
				linhasXLS.add(new String[]{projeto.getNome(), projeto.getLinhaPesquisa().getNome(), projeto.getLinhaPesquisa().getAreaConcentracaoPrograma().getNome(), projeto.getNatureza().getNome(), projeto.getSituacao().getNome()});
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Responsável por carregar os dados das disciplinas
	 */
	public void carregarDisciplinas() {
		if(ValidatorUtil.isEmpty(disciplinas)){
			disciplinas = getDao(DisciplinaColetaDao.class).findViewByPrograma(getProgramaAtual().getId(), calendarioAtualColeta.getAnoBase());
		}
	}
	
	/**
	 * Gera arquivo XLS com as informações das Disciplinas
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSDisciplinas() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Disciplina", "Curso(Carga Horária)", "Créditos", "Nível"});
		
		if(!ValidatorUtil.isEmpty(disciplinas)){
			for (Disciplina disciplina : disciplinas){
				for (DisciplinaCurso dc :disciplina.getDisciplinasCurso()){
					String descricaoCurso = "";
					dc.getCurso().setCreditos(disciplina.getCreditos());
					descricaoCurso += dc.getCurso().getNome();
					descricaoCurso += " (" + dc.getCurso().getEquivalenciaCreditoCargaHoraria() * disciplina.getCreditos();
					if(dc.getCurso().getEquivalenciaCreditoCargaHoraria() * disciplina.getCreditos() <= 1)
						descricaoCurso += " h)";
					else
						descricaoCurso += " hs)";
					linhasXLS.add(new String[]{disciplina.getNome(), descricaoCurso, String.valueOf(disciplina.getCreditos()), dc.getCurso().getGrauAcademico().getDenominacao()});
				}
				
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Responsável por carregar os dados das turmas
	 */
	public void carregarTurmas() {
		if(ValidatorUtil.isEmpty(turmas)){
			turmas = getDao(TurmaColetaDao.class).findViewByPrograma(getProgramaAtual().getId(), calendarioAtualColeta.getAnoBase());
		}
	}
	
	/**
	 * Gera arquivo XLS com as informações das Turmas
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSTurmas() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Período/Ano", "Nome", "Disciplina", "Curso - Mestrado", "Curso - Doutorado", "Docentes"});
		
		if(!ValidatorUtil.isEmpty(turmas)){			
			for (Turma turma : turmas){
				String descricaoCursoMestrado = "", descricaoCursoDoutorado = "";
				for (TurmaDisciplinaCurso tdc : turma.getTurmaDisciplinaCurso()){
					if (tdc.getDisciplinaCurso().getCurso().getGrauAcademico().isMestradoAcademicoOrProfissional())
						descricaoCursoMestrado = tdc.getDisciplinaCurso().getCurso().getNome();
					if (tdc.getDisciplinaCurso().getCurso().getGrauAcademico().isDoutorado())
						descricaoCursoDoutorado = tdc.getDisciplinaCurso().getCurso().getNome();
				}
				String nomeDocentes = "";
				int qtdDocentes = 0;
				for (DocenteTurma dt : turma.getDocentesTurma()){
					if(dt.isInResponsavel())
						nomeDocentes += (dt.getRelacionamento().getPessoa().getNmPessoa() + " (Responsável)");
					else
						nomeDocentes += dt.getRelacionamento().getPessoa().getNmPessoa();
					
					qtdDocentes++;

					if(qtdDocentes < turma.getDocentesTurma().size())
						nomeDocentes += " / ";
					
				}
				
				linhasXLS.add(new String[]{turma.getPeriodoAno(), turma.getNome(), turma.getDisciplina().getNome(), descricaoCursoMestrado, descricaoCursoDoutorado, nomeDocentes});
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Responsável por carregar os dados dos docentes.
	 */
	public void carregarDocentes() {
		if(ValidatorUtil.isEmpty(docentes)){
			docentes = getDao(DocenteColetaDao.class).findGeral(calendarioAtualColeta.getAnoBase(), getProgramaAtual().getId(), 0);
			if(!docentes.isEmpty()){
				getDao(DocenteRelacionamentoCategoriaDao.class).fillCategorias(docentes, calendarioAtualColeta.getAnoBase(), false);
			}
		}
	}
	
	/**
	 * Gera arquivo XLS com as informações dos Docentes
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSDocentes() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Docente", "Categoria"});
		
		if(!ValidatorUtil.isEmpty(docentes)){
			for (Docente docente : docentes){
				for(DocenteRelacionamentoCategoria drc : docente.getCategorias())
					linhasXLS.add(new String[]{docente.getNome(), drc.getCategoriaDocente().getDenominacao()});
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Responsável por carregar os dados dos discentes
	 */
	public void carregarDiscentes() {
		if(ValidatorUtil.isEmpty(discentes)){
			discentes = getDao(DiscenteColetaDao.class).findGeral(calendarioAtualColeta.getAnoBase(), getProgramaAtual().getId(), 0);
		}
	}
	
	/**
	 * Gera arquivo XLS com as informações dos Discentes
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSDiscentes() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Discente", "Nível", "Situação"});
		
		if(!ValidatorUtil.isEmpty(discentes)){
			for (Discente discente : discentes){
				linhasXLS.add(new String[]{discente.getNome(), discente.getGrauAcademico().getDenominacao(), discente.getSituacaoAtual().getDiscenteSituacao().getDenominacao()});
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Responsável por carregar os dados dos participantes externos
	 */
	public void carregarParticipantes() {
		if(ValidatorUtil.isEmpty(participantes)){
			participantes = getDao(ParticipanteColetaDao.class).findViewByPrograma(getProgramaAtual().getId(), calendarioAtualColeta.getAnoBase());
			if(ValidatorUtil.isNotEmpty(participantes)){
				Map<ParticipanteProgramaIes, List<TipoParticipacaoParticipanteExterno>> tiposParticipacoes = getDao(ParticipanteColetaDao.class).findTiposParticipacao(CollectionUtil.getIds(participantes), calendarioAtualColeta.getAnoBase());
				for(ParticipanteProgramaIes p : participantes){
					p.setTiposParticipacao(tiposParticipacoes.get(p));
				}
			}
		}
	}
	
	/**
	 * Gera arquivo XLS com as informações dos Participantes Externos
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSParticipantes() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Participante Externo", "Tipo de Participação"});
		
		if(!ValidatorUtil.isEmpty(participantes)){
			for (ParticipanteProgramaIes participante : participantes){
				linhasXLS.add(new String[]{participante.getPessoa().getNmPessoa(), participante.getDescricaoTipoParticipacao()});
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}

	public void carregarPosDoc() {
		if (ValidatorUtil.isEmpty(listaPosDocs))
			listaPosDocs = posDocDao.findGeral(calendarioAtualColeta.getAnoBase(), null, null, null, getProgramaAtual().getId(), null, null, null);
	}

    public void carregarEgresso() {

        listaEgresso = getDao(EgressoColetaDao.class).findGeral(calendarioAtualColeta.getAnoBase(), null, null, getProgramaAtual().getId(), null);
        
        if(ValidatorUtil.isNotEmpty(listaEgresso)) {
            egressoUtil.setarEgressosComParticipacoes(listaEgresso, calendarioAtualColeta.getAnoBase(), getProgramaAtual().getId());
            List<Egresso> egressosParticipacao = new ArrayList<Egresso>();
            for(Egresso e : listaEgresso) {
                if(e.isComParticipacoes()) {
                    egressosParticipacao.add(e);
                }
            }
            listaEgresso = egressosParticipacao;
        }
    }

    public void carregarMinterDinter() {
        if(ValidatorUtil.isEmpty(listaMinterDinter)) {
            listaMinterDinter = minterDinterColetaDao.findByAnoProgramaIes(calendarioAtualColeta.getAnoBase(), getProgramaAtual().getId(), 0);
        }
    }

	public String geraXLSPosDoc() throws IOException {
		List<String[]> linhasXLS = new ArrayList<>();
		linhasXLS.add(new String[] {"Pós-Doc"});

		if (ValidatorUtil.isNotEmpty(listaPosDocs)) {
			for (PosDoc posDoc : listaPosDocs) {
				linhasXLS.add(new String[] {posDoc.getPessoa().getNmPessoa()});
			}
		}

		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Responsável por carregar os dados dos financiadores
	 */
	public void carregarFinanciadores() {
		if(ValidatorUtil.isEmpty(financiadores)){
				
			financiadores = getDao(FinanciadorColetaDao.class).findViewByPrograma(getProgramaAtual().getId());
			if(!financiadores.isEmpty()){
				Map<Pessoa, IdentificadorRegistrado> identificadoresFinanciador = getDao(DadosColetaDao.class).findUltimoIdentificadorByPessoa(SucupiraUtil.getIdsObjetos(financiadores, "financiador.pessoa.id"));
				
				for(ProgramaFinanciador pf : financiadores)
					pf.getFinanciador().getPessoa().setIdentificadorRegistrado(identificadoresFinanciador.get(pf.getFinanciador().getPessoa()));
			}
			
		}
	}
	
	/**
	 * Gera arquivo XLS com as informações dos Financiadores
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSFinanciadores() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"CNPJ/Código Governamental Internacional", "Financiador", "Programa de Fomento"});
		
		if(!ValidatorUtil.isEmpty(financiadores)){
			for (ProgramaFinanciador pf : financiadores){
				String ir = "";
				if (pf.getFinanciador().getPapelPessoa().getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCNPJ())
					ir = pf.getFinanciador().getPapelPessoa().getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistradoFormatado();
				else
					ir = pf.getFinanciador().getPapelPessoa().getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado();
				
				String prog = "";
				
				if (pf.getProgramaCapes() != null)
					prog = pf.getProgramaCapes().getNmProgramaCapes();
				
				if (pf.getProgramaExterno() != null)
					prog = pf.getProgramaExterno().getNmProgramaExterno();
				
				linhasXLS.add(new String[]{ir, pf.getFinanciador().getPapelPessoa().getPessoa().getNmPessoa(), prog});
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Responsável por carregar os dados das produçães intelectuais.
	 */
	public void carregarProducoes() {
		if(ValidatorUtil.isEmpty(producoes)){
			List<Producao> listaProducoes = getDao(ProducaoColetaDao.class).findViewByPrograma(getProgramaAtual().getId(), calendarioAtualColeta.getAnoBase());
			producoes = new HashMap<Long, List<Producao>>();
			for (Producao p : listaProducoes){
				if (!producoes.containsKey(p.getTipo().getId())){
					producoes.put(p.getTipo().getId(), new ArrayList<Producao>());
				}
				producoes.get(p.getTipo().getId()).add(p);
				
			}
		}
	}
	
	/**
	 * Gera arquivo XLS com as informações das produções intelectuais
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSProducoes() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Título", "Autor Principal", "Tipo da Produção", "Subtipo da Produção", "Ano da Publicação"});
		
		if(!ValidatorUtil.isEmpty(producoes)){
			for (Long item : producoes.keySet()){
				for (Producao p : producoes.get(item)){
					linhasXLS.add(new String[]{p.getNome(), p.getAutorPrincipal().getNome(), p.getTipo().getNome(), p.getSubtipo().getNome(), CalendarUtil.getAno(p.getDataProducao()).toString()});
				}
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Responsável por carregar os dados das produçães relevantes
	 */
	public void carregarProducoesRelevantes() {
		if(ValidatorUtil.isEmpty(producoesRelevantes)){
			List<ProducaoRelevante> listaProducoesRelevantes = getDao(ProducaoRelevanteColetaDao.class).findViewByPrograma(getProgramaAtual().getId(), calendarioAtualColeta.getAnoBase());
			producoesRelevantes = new HashMap<Long, List<ProducaoRelevante>>();
			for (ProducaoRelevante p : listaProducoesRelevantes){
				if (!producoesRelevantes.containsKey(p.getProducao().getTipo().getId()))
					producoesRelevantes.put(p.getProducao().getTipo().getId(), new ArrayList<ProducaoRelevante>());
				producoesRelevantes.get(p.getProducao().getTipo().getId()).add(p);
			}
		}
		
		if(!ValidatorUtil.isEmpty(producoesRelevantes)) {
			exibirProducoesRelevantes = true;
		}
	}
	
	/**
	 * Gera arquivo XLS com as informações das produções relevantes
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSProducoesRelevantes() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Ordem", "Título", "Autor Principal", "Tipo da Produção", "Subtipo da Produção", "Ano da Publicação"});
		
		if(!ValidatorUtil.isEmpty(producoesRelevantes)){
			for (Long item : producoesRelevantes.keySet()){
				int nrOrdem = 1;
				for (ProducaoRelevante p : producoesRelevantes.get(item)){
					linhasXLS.add(new String[]{String.valueOf(nrOrdem++), p.getProducao().getNome(), p.getProducao().getAutorPrincipal().getNome(), p.getProducao().getTipo().getNome(), p.getProducao().getSubtipo().getNome(),CalendarUtil.getAno(p.getProducao().getDataProducao()).toString()});
				}
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Responsável por carregar os dados dos trabalhos de conclusão
	 */
	public void carregarTrabalhos() {
		if(ValidatorUtil.isEmpty(trabalhos)){
			trabalhos = getDao(TrabalhoConclusaoColetaDao.class).findViewByPrograma(getProgramaAtual().getId(), calendarioAtualColeta.getAnoBase());
		}
	}
	
	/**
	 * Gera arquivo XLS com as informações dos trabalhos de conclusão
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSTrabalhos() throws IOException{
		
		List<String[]> linhasXLS = new ArrayList<String[]>();
		
		linhasXLS.add(new String[]{"Título", "Autor", "Tipo de Produção", "Data da Defesa"});
		
		
		if(!ValidatorUtil.isEmpty(trabalhos)){
			for (TrabalhoConclusao trab : trabalhos){
				linhasXLS.add(new String[]{trab.getProducao().getNome(), trab.getAutorSelecionado().getNome(), trab.getProducao().getSubtipo().getNome(), CalendarUtil.format(trab.getProducao().getDataProducao(),"dd/MM/yyyy")});
			}
		}
		
		return SucupiraUtil.gerarXLS(linhasXLS, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Verifica se permite enviar os dados do coleta
	 * @return
	 */
	public boolean isPermiteEnviarDadosColeta(){
		return 	getObserver() != null && 
				getObserver().isProcessamentoFinalizado() && 
				!getObserver().isOcorreuErro() && 
				!getObserver().existeMensagemErro();
	}
	
	public long getQtdLinhas() {
		return getDao(LinhaPesquisaColetaDao.class).findQtdByPrograma(getProgramaAtual().getId(), calendarioAtualColeta.getAnoBase());
	}
	
	public long getQtdProjetos(){
		return getDao(ProjetoPesquisaColetaDao.class).findQtdByPrograma(getProgramaAtual().getId(), calendarioAtualColeta.getAnoBase());
	}
	
	public long getQtdDisciplinas(){
		return getDao(DisciplinaColetaDao.class).findQtdByPrograma(getProgramaAtual().getId(), calendarioAtualColeta.getAnoBase());
	}
	
	public long getQtdTurmas(){
		return getDao(TurmaColetaDao.class).findQtdByPrograma(getProgramaAtual().getId(), calendarioAtualColeta.getAnoBase());
	}
	
	public long getQtdDocentes(){
		return getDao(DocenteColetaDao.class).findQtdByPrograma(getProgramaAtual().getId(), calendarioAtualColeta.getAnoBase());
	}
	
	public long getQtdDiscentes(){
		return getDao(DiscenteColetaDao.class).findQtdByPrograma(getProgramaAtual().getId(), calendarioAtualColeta.getAnoBase());
	}
	
	public long getQtdParticipantes(){
		if(participantes == null){
			return 0;
		}
		return participantes.size();
	}
	
	public long getQtdFinanciadores(){
		return getDao(FinanciadorColetaDao.class).findQtdByPrograma(getProgramaAtual().getId());
	}
	
	public long getQtdProducoes(){
		return getDao(ProducaoColetaDao.class).findQtdByPrograma(getProgramaAtual().getId(), calendarioAtualColeta.getAnoBase());
	}
	
	public long getQtdProducoesRelevantes(){
		return getDao(ProducaoRelevanteColetaDao.class).findQtdByPrograma(getProgramaAtual().getId(), calendarioAtualColeta.getAnoBase());
	}
	
	public long getQtdTrabalhos(){
		return getDao(TrabalhoConclusaoColetaDao.class).findQtdByPrograma(getProgramaAtual().getId(), calendarioAtualColeta.getAnoBase());
	}

	public long getQtdPosDoc() {
		return posDocDao.findQtdByProgramaAno(calendarioAtualColeta.getAnoBase(), getProgramaAtual().getId());
	}

    public long getQtdEgresso() {
    	listaEgresso = getDao(EgressoColetaDao.class).findGeral(calendarioAtualColeta.getAnoBase(), null, null, getProgramaAtual().getId(), null);
    	
	    long total = 0;
	    if(ValidatorUtil.isNotEmpty(listaEgresso)) {
            egressoUtil.setarEgressosComParticipacoes(listaEgresso, calendarioAtualColeta.getAnoBase(), getProgramaAtual().getId());
            for(Egresso e : listaEgresso) {
                if(e.isComParticipacoes()) {
                    total++;
                }
            }
            return total;
	    }
        return 0;
    }

    public long getQtdMinterDinter() {
        List<ProgramaMinterDinter> propostas = minterDinterColetaDao.findByAnoProgramaIes(calendarioAtualColeta.getAnoBase(), getProgramaAtual().getId(), 0);
        return propostas.size();
    }

	/**
	 * Corresponde ao texto de confirmação para que o coordenador esteja ciente do que 
	 * está enviando no coleta
	 * 
	 * @return
	 */
	public String getTextoConfirmacaoEnvioDadosColeta() {
		
		clientelaPrograma = getDao(ClientelaProgramaDao.class).findVigente(getProgramaAtual().getId(), calendarioAtualColeta.getId());
		
		if (ValidatorUtil.isEmpty(clientelaPrograma)) {
			if(FacadeFabricaDao.getFabricaColeta().getAddProgramaDao().existeSituacaoRetornadaParaProgramaNoCalendario(getProgramaAtual().getId(), calendarioAtualColeta.getId())){
				clientelaPrograma = getDao(ClientelaProgramaDao.class).findClientelaDeProgramaColetadoComCalendarioEmPeriodoDeHomologacao(getProgramaAtual().getId(), calendarioAtualColeta.getId());
			}	
		}


		return "<p><b>Conforme estabelece " + 
			ParametroHelper.getInstance().getParametro(ParametrosGerais.NUMERO_PORTARIA) + ", de " +
			ParametroHelper.getInstance().getParametro(ParametrosGerais.DATA_PUBLICACAO_PORTARIA) + 
			", o prazo para envio do relatório Coleta de Dados do ano base " + calendarioAtualColeta.getAnoBase() +
			" encerrará no dia " + StringUtil.formataData(clientelaPrograma.getClientela().getDataFim()) + " às 18h00" +
			".</b> O envio definitivo do relatório é feito exclusivamente pelas Pró-Reitorias de Pesquisa " +
			"e pós-Graduação (ou órgãos equivalentes).</p>" +
			"<p>Os dados aqui informados são de total responsabilidade do respectivo coordenador que os forneceu, " +
			"onde considera-se que sejam verdadeiros e representem a real situação do programa, possibilitando " +
			"assim uma avaliação justa e um melhor acompanhamento da expectativa do programa junto a CAPES.</p>";
	}
	
	/**
	 * Indica que a visualização não é da foto e sim do online
	 * @return
	 */
	public boolean isVisualizacaoFoto(){
		return false;
	}

	public List<MetadadosPrograma> getListaMetadadosPrograma() {
		return listaMetadadosPrograma;
	}

	public void setListaMetadadosPrograma(
			List<MetadadosPrograma> listaMetadadosPrograma) {
		this.listaMetadadosPrograma = listaMetadadosPrograma;
	}

	public List<LinhaPesquisa> getLinhas() {
		return linhas;
	}

	public void setLinhas(List<LinhaPesquisa> linhas) {
		this.linhas = linhas;
	}

	public List<ProjetoPesquisa> getProjetos() {
		return projetos;
	}

	public void setProjetos(List<ProjetoPesquisa> projetos) {
		this.projetos = projetos;
	}

	public List<Disciplina> getDisciplinas() {
		return disciplinas;
	}

	public void setDisciplinas(List<Disciplina> disciplinas) {
		this.disciplinas = disciplinas;
	}

	public List<Turma> getTurmas() {
		return turmas;
	}

	public void setTurmas(List<Turma> turmas) {
		this.turmas = turmas;
	}

	public List<Docente> getDocentes() {
		return docentes;
	}

	public void setDocentes(List<Docente> docentes) {
		this.docentes = docentes;
	}

	public List<Discente> getDiscentes() {
		return discentes;
	}

	public void setDiscentes(List<Discente> discentes) {
		this.discentes = discentes;
	}

	public List<ParticipanteProgramaIes> getParticipantes() {
		return participantes;
	}

	public void setParticipantes(List<ParticipanteProgramaIes> participantes) {
		this.participantes = participantes;
	}

	public List<ProgramaFinanciador> getFinanciadores() {
		return financiadores;
	}

	public void setFinanciadores(List<ProgramaFinanciador> financiadores) {
		this.financiadores = financiadores;
	}

	public Map<Long, List<Producao>> getProducoes() {
		return producoes;
	}

	public void setProducoes(Map<Long, List<Producao>> producoes) {
		this.producoes = producoes;
	}

	public Map<Long, List<ProducaoRelevante>> getProducoesRelevantes() {
		return producoesRelevantes;
	}

	public void setProducoesRelevantes(
			Map<Long, List<ProducaoRelevante>> producoesRelevantes) {
		this.producoesRelevantes = producoesRelevantes;
	}

	public List<TrabalhoConclusao> getTrabalhos() {
		return trabalhos;
	}

	public void setTrabalhos(List<TrabalhoConclusao> trabalhos) {
		this.trabalhos = trabalhos;
	}

	public boolean isLeuTermosEnvioDadosColeta() {
		return leuTermosEnvioDadosColeta;
	}

	public void setLeuTermosEnvioDadosColeta(boolean leuTermosEnvioDadosColeta) {
		this.leuTermosEnvioDadosColeta = leuTermosEnvioDadosColeta;
	}

	public List<Curso> getCursos() {
		return cursos;
	}

	public void setCursos(List<Curso> cursos) {
		this.cursos = cursos;
	}

	public FilaProcessamento getFilaProcessamento() {
		return filaProcessamento;
	}

	public void setFilaProcessamento(FilaProcessamento filaProcessamento) {
		this.filaProcessamento = filaProcessamento;
	}

	public List<PosDoc> getListaPosDocs() {
		return listaPosDocs;
	}

	public void setListaPosDocs(List<PosDoc> listaPosDocs) {
		this.listaPosDocs = listaPosDocs;
	}

    public List<ProgramaMinterDinter> getListaMinterDinter() { return listaMinterDinter;  }

    public void setListaMinterDinter(List<ProgramaMinterDinter> listaMinterDinter) {  this.listaMinterDinter = listaMinterDinter; }

    public List<Egresso> getListaEgresso() {    return listaEgresso;  }

    public void setListaEgresso(List<Egresso> listaEgresso) {     this.listaEgresso = listaEgresso;  }

	public boolean isExibirProducoesRelevantes() {
		return exibirProducoesRelevantes;
	}

	public void setExibirProducoesRelevantes(boolean exibirProducoesRelevantes) {
		this.exibirProducoesRelevantes = exibirProducoesRelevantes;
	}
}
