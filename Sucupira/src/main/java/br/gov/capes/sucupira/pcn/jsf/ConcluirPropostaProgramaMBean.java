package br.gov.capes.sucupira.pcn.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dao.CalendarioCursosNovosDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.concluirProposta.ProcessadorConcluirProposta;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

@Named
@SessionScoped
public class ConcluirPropostaProgramaMBean extends SucupiraMBean<List<AbstractFichaAvaliacao>> {

	private static final String TRANSACAO_APCN = "cursosNovos_concluirPropostasReconsideracao_gerenciar";
	
	private static final String TRANSACAO_MD = "minterDinter_concluirPropostasReconsideracao_gerenciar";
	
	private static final String LISTAGEM = "/cursos_novos/resultados/listaPropostasConclusao";
	
	private static final String LISTAGEM_MD = "/gestao_minter_dinter/concluirProposta/listaProjetosConclusao";
	
	private static final String LISTAGEM_RELATORIO = "/cursos_novos/resultados/listaPropostasConclusaoRelatorio";
	
	@EJB
	private ProcessadorConcluirProposta processador;
	
	@Inject
	private FichaAvaliacaoPropostaDao dao;
	
	@Inject
	private ConfirmacaoCpfSenha confirmacao;
	
	/** Indica se a consulta é pelo número/ano da proposta */
	private boolean checkNumeroAno;

	/** Indica se a consulta é pela instituição de ensino */
	private boolean checkIes;

	/** Indica se a consulta é pelo programa */
	private boolean checkPrograma;

	/** Indica se a consulta é pelo modalidade da proposta */
	private boolean checkModalidade;

	/** Indica se a consulta é pelo calendário associado à proposta */
	private boolean checkCalendario;

	/** Indica se a consulta é pela área de avaliação associado à proposta */
	private boolean checkAreaAvaliacao;

	/** Indica se a consulta é pela situação da proposta */
	private boolean checkSituacao;

	/** Indica se a consulta é pelo período da proposta */
	private boolean checkPeriodo;

	private boolean checkTrazerProgramas;
	
	private boolean checkEtapaAvaliacao;

	private boolean disabledSituacao;
	
	/** Armazena o número da proposta utilizado na consulta */
	private Long numero;

	/** Armazena o ano da proposta utilizado na consulta */
	private Integer ano;

	/** Armazena a instituição de ensino utilizada na consulta */
	private InstituicaoEnsino instituicaoEnsino;

	/** Armazena o programa utilizado na consulta */
	private String programa;

	/** Armazena a modalidade do programa utilizado na consulta */
	private ProgramaModalidade modalidade;

	/** Armazena o calendário utilizado na consulta */
	private CalendarioEvento calendario;

	/** Armazena a área de avaliação utilizada na consulta */
	private AreaAvaliacao areaAvaliacao;

	/** Armazena a situação da proposta utilizada na consulta */
	private TipoSituacaoProposta situacao;

	/** Armazena as situações das propostas em caso de multiplas situações consultadas */
	private List<TipoSituacaoProposta> tiposSituacoes;

	/** Indica o período inicial utilizado na consulta */
	private Date dataInicial;

	/** Indica o período final utilizado na consulta */
	private Date dataFinal;
	
	private EtapaAvaliacao etapa;
	
	private List<AbstractFichaAvaliacao> fichasAvaliacao;
	
	private Map<PropostaPrograma, Boolean> mapaCheckedProposta;
	
	private Map<PropostaPrograma, Programa> mapaPropostaPrograma;
	
	private boolean reconsideracao;
	
	private Long tipoAvaliacao;
	
	private boolean prazoReconsideracao;
	
	/** Indica se o campo de tipo de relatório será exibido na consulta. */
	private boolean exibirTipoRelatorio;

	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS). */
	private String tipoExibicaoRelatorio;
	
	private List<AbstractFichaAvaliacao> propostasRelatorio;
	
	private Long numConsulta;
	private Long anoConsulta;
	private Long iesConsulta;
	private String programaConsulta;
	private Long modConsulta;
	private Long calConsulta;
	private Long areaConsulta;
	private List<Long> situacaoConsulta;
	private Date dataInicioConsulta;
	private Date dataFimConsulta;
	private Long etapaConsulta;
	
	private long numeroRegistros;
	
	public ConcluirPropostaProgramaMBean() {
		reset();
	}
	
	private void reset(){
		obj = new ArrayList<AbstractFichaAvaliacao>();
		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
		mapaCheckedProposta = new HashMap<PropostaPrograma, Boolean>();
		mapaPropostaPrograma = new HashMap<PropostaPrograma, Programa> ();
		
		checkNumeroAno = false;
		checkIes = false;
		checkPrograma = false;
		checkModalidade = false;
		checkCalendario = false;
		checkAreaAvaliacao = false;
		checkSituacao = false;
		checkPeriodo = false;
		checkTrazerProgramas = false;
		checkEtapaAvaliacao = false;
		disabledSituacao = false;
		
		numero = null;
		ano = null;
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new String();
		modalidade = new ProgramaModalidade();
		calendario = new CalendarioEvento();
		areaAvaliacao = new AreaAvaliacao();
		situacao = new TipoSituacaoProposta();
		dataInicial = null;
		dataFinal = null;
		etapa = new EtapaAvaliacao();
		
		reconsideracao = false;
		prazoReconsideracao = false;
		tipoAvaliacao = null;
		
		tiposSituacoes = new ArrayList<TipoSituacaoProposta>();
		
		exibirTipoRelatorio = false;
		tipoExibicaoRelatorio = "html";
		
		propostasRelatorio = new ArrayList<AbstractFichaAvaliacao>();
		
		numeroRegistros = 0;
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM_RELATORIO);
	}
	
	public String iniciar(){
		reset();
		return redirect(LISTAGEM);
	}
	
	public String iniciarCursosNovos(boolean reconsideracao){
		checkTransacao(TRANSACAO_APCN);
		
		reset();
		
		this.reconsideracao = reconsideracao;
		
		tipoAvaliacao = TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS;
		
		if (!reconsideracao) {
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO_DESC));
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA, TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA_DESC));
		} else {
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO_DESC));
		}
		
		return redirect(LISTAGEM);
	}
	
	public String iniciarMinterDinter(boolean reconsideracao){
		checkTransacao(TRANSACAO_MD);
		
		reset();
		
		this.reconsideracao = reconsideracao;
		
		tipoAvaliacao = TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER;
		
		if (!reconsideracao) {
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO_DESC));
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA, TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA_DESC));
		} else {
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO_DESC));
		}
			
		return redirect(LISTAGEM_MD);
	}
	
	public String iniciarRelatorioCursosNovos(){
		checkTransacao(TRANSACAO_APCN);
		
		reset();
		
		exibirTipoRelatorio = true;
		
		tipoAvaliacao = TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER;
		checkSituacao = true;
		disabledSituacao = true;
		tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.PROPOSTA_RECOMENDADA, TipoSituacaoProposta.PROPOSTA_RECOMENDADA_DESC));
		situacao = tiposSituacoes.get(0);
		
		return redirect(LISTAGEM_RELATORIO);
	}
	
	public void propostasSolicitadas(ValueChangeEvent e){
		
		boolean trazerSolicitadas = (boolean) e.getNewValue();
		
		if (trazerSolicitadas){
			tiposSituacoes = new ArrayList<TipoSituacaoProposta>();
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO,TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO_DESC));
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RETORNADA_RECONSIDERACAO_PRO_REITORIA, TipoSituacaoProposta.RETORNADA_RECONSIDERACAO_PRO_REITORIA_DESC));
			
			checkSituacao = false;
			disabledSituacao = false;
		} else {
			
			checkSituacao = false;
			disabledSituacao = false;
			
			tiposSituacoes = new ArrayList<TipoSituacaoProposta>();
			situacao = new TipoSituacaoProposta();
			
			if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS){

				if (reconsideracao) {
					disabledSituacao = true;
					checkSituacao = true;
					
					tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO_DESC));
			
					situacao = tiposSituacoes.get(0);
				} else {
					tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO_DESC));
					tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA, TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA_DESC));

				}
			} else if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER) {
				if (reconsideracao) {
					disabledSituacao = true;
					checkSituacao = true;
					
					tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO_DESC));
					
					situacao = tiposSituacoes.get(0);
				} else {
					
					tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO_DESC));
					tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA, TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA_DESC));
					
				}
			}
		}
		
	}
	
	public String consultar() throws DAOException, ConfiguracaoAmbienteException{
		
		numConsulta = null;
		anoConsulta = null;
		iesConsulta = null;
		programaConsulta = null;
		modConsulta = null;
		calConsulta = null;
		areaConsulta = null;
		situacaoConsulta= new ArrayList<Long>();
		dataInicioConsulta = null;
		dataFimConsulta = null;
		etapaConsulta = null;
		
		erros = new ListaMensagens();
		
		if(checkNumeroAno) {
			ValidatorUtil.validateRequiredFiltroBusca(numero, "Número/Ano", erros);
			ValidatorUtil.validateRequiredFiltroBusca(ano, "Número/Ano", erros);
			numConsulta = numero;
			anoConsulta = ano.longValue();
		}
		
		if (checkIes){
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", erros);
			iesConsulta = instituicaoEnsino.getId();
		} 
		
		if (checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", erros);
			programaConsulta = programa;
		}
		
		if (checkModalidade){
			ValidatorUtil.validateRequiredFiltroBusca(modalidade,"Modalidade",erros);
			modConsulta = modalidade.getId();
		}
		
		if (checkCalendario){
			ValidatorUtil.validateRequiredFiltroBusca(calendario, "Calendário", erros);
			calConsulta = calendario.getId();
		}
		
		if (checkAreaAvaliacao){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", erros);
			areaConsulta = areaAvaliacao.getId();
		}
			
		if (checkSituacao){
			ValidatorUtil.validateRequiredFiltroBusca(situacao, "Situação", erros);
			situacaoConsulta.add(situacao.getId());
		} else {
			situacaoConsulta = SucupiraUtil.getIdsObjetos(tiposSituacoes);
		}
		
		if (checkPeriodo){
			if (dataInicial != null)
				ValidatorUtil.validateCampoDate(dataInicial, "Período Inicial", erros);
			if (dataFinal != null)
				ValidatorUtil.validateCampoDate(dataFinal, "Período Final", erros);
			
			if (dataInicial != null && dataFinal != null)
				ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período de Solicitação", erros);
			
			dataInicioConsulta = dataInicial;
			dataFimConsulta = dataFinal;
		}
		
		if (checkTrazerProgramas){
			situacaoConsulta = new ArrayList<Long>();
			situacaoConsulta.add(TipoSituacaoProposta.PROPOSTA_RECOMENDADA);
		}
		
		if (checkEtapaAvaliacao) {
			ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa de Avaliação", erros);
			etapaConsulta = etapa.getId();
		}
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
			
		if (!reconsideracao){
			
			Date dataMax = null;
			if (prazoReconsideracao){
				int diasReconsideracao = ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RECONSIDERACAO_APCN);
				dataMax = CalendarUtil.decrementarDias(diasReconsideracao);
			}
			
			fichasAvaliacao = dao.findPropostasDisponiveisConclusao(numConsulta, anoConsulta, iesConsulta, programaConsulta, 
					modConsulta, calConsulta, areaConsulta, dataInicioConsulta, dataFimConsulta, situacaoConsulta, checkTrazerProgramas, 
					dataMax, etapaConsulta);
		} else
			fichasAvaliacao = getDao(ReconsideracaoDao.class).findPropostasReconsideradasDisponivelConclusao(numConsulta,anoConsulta,programaConsulta,
					modConsulta,tipoAvaliacao,iesConsulta,areaConsulta, situacaoConsulta,checkTrazerProgramas,etapaConsulta);
		
		if (fichasAvaliacao.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		else
			mapaPropostaPrograma = getDao(PropostaProgramaDao.class).findProgramasCriadosByPropostas(SucupiraUtil.getIdsObjetos(fichasAvaliacao, "proposta.id"));
		
		mapaCheckedProposta = new HashMap<PropostaPrograma, Boolean>();
		
		numeroRegistros = fichasAvaliacao.size();
		
		return LISTAGEM;
	}

	public String consultarRelatorio() throws DAOException, ConfiguracaoAmbienteException, IOException{
		
		numConsulta = null;
		anoConsulta = null;
		iesConsulta = null;
		programaConsulta = null;
		modConsulta = null;
		calConsulta = null;
		areaConsulta = null;
		situacaoConsulta= new ArrayList<Long>();
		dataInicioConsulta = null;
		dataFimConsulta = null;
		etapaConsulta = null;
		
		erros = new ListaMensagens();
		
		if(checkNumeroAno) {
			ValidatorUtil.validateRequiredFiltroBusca(numero, "Número/Ano", erros);
			ValidatorUtil.validateRequiredFiltroBusca(ano, "Número/Ano", erros);
			numConsulta = numero;
			anoConsulta = ano.longValue();
		}
		
		if (checkIes){
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", erros);
			iesConsulta = instituicaoEnsino.getId();
		} 
		
		if (checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", erros);
			programaConsulta = programa;
		}
		
		if (checkModalidade){
			ValidatorUtil.validateRequiredFiltroBusca(modalidade,"Modalidade",erros);
			modConsulta = modalidade.getId();
		}
		
		if (checkCalendario){
			ValidatorUtil.validateRequiredFiltroBusca(calendario, "Calendário", erros);
			calConsulta = calendario.getId();
		}
		
		if (checkAreaAvaliacao){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", erros);
			areaConsulta = areaAvaliacao.getId();
		}
			
		if (checkSituacao){
			ValidatorUtil.validateRequiredFiltroBusca(situacao, "Situação", erros);
			situacaoConsulta.add(situacao.getId());
		} else {
			situacaoConsulta = SucupiraUtil.getIdsObjetos(tiposSituacoes);
		}
		
		if (checkPeriodo){
				ValidatorUtil.validateCampoDate(dataInicial, "Período Inicial", erros);
				ValidatorUtil.validateCampoDate(dataFinal, "Período Final", erros);
			
			if (dataInicial != null && dataFinal != null)
				ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período de Solicitação", erros);
			
			dataInicioConsulta = dataInicial;
			dataFimConsulta = dataFinal;
		}
		
		if (checkEtapaAvaliacao) {
			ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa de Avaliação", erros);
			etapaConsulta = etapa.getId();
		}
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		if(tipoExibicaoRelatorio.equals("xls")){
			return gerarXLS();
		}
		
		carregarDadosListagem();

		if(propostasRelatorio.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return redirect(LISTAGEM_RELATORIO);
		} 
		
		return LISTAGEM_RELATORIO;
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{
		propostasRelatorio = getDao(FichaAvaliacaoPropostaDao.class).findPropostasRecomendadasRelatorio(numConsulta, anoConsulta, 
				programaConsulta, iesConsulta, modConsulta, areaConsulta, calConsulta, dataInicioConsulta, dataFimConsulta, etapaConsulta, getPaginacao());
		
		numeroRegistros = propostasRelatorio.size();
		
	}

	
	private String gerarXLS() throws IOException{
		
		propostasRelatorio = getDao(FichaAvaliacaoPropostaDao.class).findPropostasRecomendadasRelatorio(numConsulta, anoConsulta, 
				programaConsulta, iesConsulta, modConsulta, areaConsulta, calConsulta, dataInicioConsulta, dataFimConsulta, etapaConsulta, null);
		
		if(propostasRelatorio.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return redirect(LISTAGEM_RELATORIO);
		}
		
		List<Long> idsObjetos = SucupiraUtil.getIdsObjetos(propostasRelatorio, "proposta.id");
		
		Map<PropostaPrograma, List<Curso>> mapaPropostaCurso = getDao(PropostaProgramaDao.class).findCursoByProposta(idsObjetos);
		
		List<String[]> linhas = new ArrayList<String[]>();
		linhas.add(new String[]{"Instituição de Ensino", "Sigla" ,"Número/Ano", "Nome do Programa", "Código do Programa",
				"Identificador - Coordenador","Coordenador","Telefone - Coordenador","Email - Coordenador", "Área de Avaliação", 
				"Área Básica" , "Modalidade", "Nível(eis) Criado(s)", "Data da Conclusão", "Etapa da Homologação"});
		
		for (AbstractFichaAvaliacao ficha : propostasRelatorio){
			
			PropostaPrograma prop = ((FichaAvaliacaoProposta) ficha).getProposta();
			
			String nivel = "";
			
			for (Curso c : mapaPropostaCurso.get(prop)){
				String temp = "";

				if (c.getGrauAcademico().getIdentificadorLetra() != null)
					temp = String.valueOf(c.getGrauAcademico().getIdentificadorLetra());

				if (!nivel.equals(""))
					nivel = nivel+"/"+temp;
				else
					nivel = temp;
			}
			
			
			linhas.add(new String[]{
				prop.getProgramaCriado().getIesPrincipal().getNmPessoa(),
				prop.getProgramaCriado().getIesPrincipal().getSgInstituicaoEnsino(),
				prop.getNumeroAno(),
				prop.getProgramaCriado().getNome(),
				prop.getProgramaCriado().getCodigo(),
				ValidatorUtil.isNotEmpty(prop.getProgramaCriado().getCoordenadorPrograma().getRelacionamento().getSubPapel().getPessoa().getIdentificadorRegistrado()) ? prop.getProgramaCriado().getCoordenadorPrograma().getRelacionamento().getSubPapel().getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado() : "-",
				ValidatorUtil.isNotEmpty(prop.getProgramaCriado().getCoordenadorPrograma().getRelacionamento().getSubPapel().getPessoa()) ? prop.getProgramaCriado().getCoordenadorPrograma().getRelacionamento().getSubPapel().getPessoa().getNmPessoa() : "-",
				ValidatorUtil.isNotEmpty(prop.getProgramaCriado().getCoordenadorPrograma().getRelacionamento().getSubPapel().getPessoa().getTelefone()) ? prop.getProgramaCriado().getCoordenadorPrograma().getRelacionamento().getSubPapel().getPessoa().getTelefone().getDescricao() : "-",
				ValidatorUtil.isNotEmpty(prop.getProgramaCriado().getCoordenadorPrograma().getRelacionamento().getSubPapel().getPessoa().getCorreioEletronico()) ? prop.getProgramaCriado().getCoordenadorPrograma().getRelacionamento().getSubPapel().getPessoa().getCorreioEletronico().getDsCorreioEletronico() : "-",
				prop.getProgramaCriado().getAreaConhecimento().getAreaAvaliacao().getNome(),
				prop.getProgramaCriado().getAreaConhecimento().getNome(),
				prop.getProgramaCriado().getModalidade().getNome(),
				nivel,
				StringUtil.formataData(prop.getSituacao().getDataCadastro()),
				((FichaAvaliacaoProposta) ficha).getEtapaHomologacao().getNmEtapaAvaliacao()
			});
			
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	public boolean validar() throws Exception{
		
		erros = new ListaMensagens();
		
		if (!mapaCheckedProposta.values().contains(Boolean.TRUE))
			erros.addErro("É necessário selecionar pelo menos uma proposta");
		
		confirmacao.validate(getUsuarioLogado().getPessoaFisica(), erros);
		
		if (erros.isEmpty())
			return true;
		else 
			addMensagens(erros);
		
		return false;
	}
	
	public String criarPrograma() throws Exception{
		if (tipoAvaliacao == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS)
			checkTransacao(TRANSACAO_APCN);
		else
			checkTransacao(TRANSACAO_MD);
		
		iniciarOperacao();
		
		if (!validar())
			return null;
		
		for (AbstractFichaAvaliacao ficha : fichasAvaliacao){
			if (mapaCheckedProposta.containsKey(((FichaAvaliacaoProposta) ficha).getProposta()) && mapaCheckedProposta.get(((FichaAvaliacaoProposta) ficha).getProposta()))
				obj.add(ficha);
		}
		
		try{
			processador.processarConclusao(obj,getUsuarioLogado(),reconsideracao);
			addMensagemInformacao("O processo de criação dos programas foi iniciado. A conclusão ou qualquer anormalidade será informada por e-mail.");
		} catch (Exception e){
			throw new NegocioException(e);
		}
		finalizarOperacao();
		return cancelar();
	}
	
	public boolean isPossuiProgramaCriado(PropostaPrograma proposta){
		if (ValidatorUtil.isEmpty(mapaPropostaPrograma))
			return false;
		
		return mapaPropostaPrograma.containsKey(proposta) && ValidatorUtil.isNotEmpty(mapaPropostaPrograma.get(proposta));
		
	}
	
	/**
	 * Recupera todas as modalidades das propostas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidades() throws Exception {
		return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class, "nome", "ASC"), "id", "nome");
	}

	/**
	 * Recupera todos os calendários de proposta de programa/curso
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getCalendarios() throws Exception {
		return toSelectItens(getDao(CalendarioCursosNovosDao.class).findGeral(null,0,null,null,null), "id", "denominacao");
	}

	/**
	 * Recupera todas as situações das propostas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getSituacoes() throws Exception {
		if (tiposSituacoes != null && !tiposSituacoes.isEmpty()){
			return toSelectItens(tiposSituacoes, "id", "nome");
		}

		return toSelectItens(getGenericDao().findAll(TipoSituacaoProposta.class, "nome", "ASC"), "id", "nome");
	}

	/**
	 * Recupera todas as áreas de avaliação ativas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}

	public Collection<SelectItem> getEtapasHomologacao() throws ConfiguracaoAmbienteException, IOException, SQLException{
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findGeral(null, null, null, null, TipoEtapa.HOMOLOGACAO_CTC, !reconsideracao ? SubtipoEtapa.ANALISE : SubtipoEtapa.RECONSIDERACAO, null, null), "id", "nmEtapaAvaliacao");
	}
	
	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isCheckCalendario() {
		return checkCalendario;
	}

	public void setCheckCalendario(boolean checkCalendario) {
		this.checkCalendario = checkCalendario;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckTrazerProgramas() {
		return checkTrazerProgramas;
	}

	public void setCheckTrazerProgramas(boolean checkTrazerProgramas) {
		this.checkTrazerProgramas = checkTrazerProgramas;
	}

	public Long getNumero() {
		return numero;
	}

	public void setNumero(Long numero) {
		this.numero = numero;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public String getPrograma() {
		return programa;
	}

	public void setPrograma(String programa) {
		this.programa = programa;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public CalendarioEvento getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioEvento calendario) {
		this.calendario = calendario;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public TipoSituacaoProposta getSituacao() {
		return situacao;
	}

	public void setSituacao(TipoSituacaoProposta situacao) {
		this.situacao = situacao;
	}

	public List<TipoSituacaoProposta> getTiposSituacoes() {
		return tiposSituacoes;
	}

	public void setTiposSituacoes(List<TipoSituacaoProposta> tiposSituacoes) {
		this.tiposSituacoes = tiposSituacoes;
	}

	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public List<AbstractFichaAvaliacao> getFichasAvaliacao() {
		return fichasAvaliacao;
	}

	public void setFichasAvaliacao(List<AbstractFichaAvaliacao> fichasAvaliacao) {
		this.fichasAvaliacao = fichasAvaliacao;
	}

	public Map<PropostaPrograma, Boolean> getMapaCheckedProposta() {
		return mapaCheckedProposta;
	}

	public void setMapaCheckedProposta(
			Map<PropostaPrograma, Boolean> mapaCheckedProposta) {
		this.mapaCheckedProposta = mapaCheckedProposta;
	}

	public boolean isDisabledSituacao() {
		return disabledSituacao;
	}

	public void setDisabledSituacao(boolean disabledSituacao) {
		this.disabledSituacao = disabledSituacao;
	}

	public boolean isReconsideracao() {
		return reconsideracao;
	}

	public void setReconsideracao(boolean reconsideracao) {
		this.reconsideracao = reconsideracao;
	}

	public boolean isPrazoReconsideracao() {
		return prazoReconsideracao;
	}

	public void setPrazoReconsideracao(boolean prazoReconsideracao) {
		this.prazoReconsideracao = prazoReconsideracao;
	}

	public boolean isExibirTipoRelatorio() {
		return exibirTipoRelatorio;
	}

	public void setExibirTipoRelatorio(boolean exibirTipoRelatorio) {
		this.exibirTipoRelatorio = exibirTipoRelatorio;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public List<AbstractFichaAvaliacao> getPropostasRelatorio() {
		return propostasRelatorio;
	}

	public void setPropostasRelatorio(List<AbstractFichaAvaliacao> propostasRelatorio) {
		this.propostasRelatorio = propostasRelatorio;
	}

	public boolean isCheckEtapaAvaliacao() {
		return checkEtapaAvaliacao;
	}

	public void setCheckEtapaAvaliacao(boolean checkEtapaAvaliacao) {
		this.checkEtapaAvaliacao = checkEtapaAvaliacao;
	}

	public EtapaAvaliacao getEtapa() {
		return etapa;
	}

	public void setEtapa(EtapaAvaliacao etapa) {
		this.etapa = etapa;
	}

	public Long getNumConsulta() {
		return numConsulta;
	}

	public void setNumConsulta(Long numConsulta) {
		this.numConsulta = numConsulta;
	}

	public Long getAnoConsulta() {
		return anoConsulta;
	}

	public void setAnoConsulta(Long anoConsulta) {
		this.anoConsulta = anoConsulta;
	}

	public Long getIesConsulta() {
		return iesConsulta;
	}

	public void setIesConsulta(Long iesConsulta) {
		this.iesConsulta = iesConsulta;
	}

	public String getProgramaConsulta() {
		return programaConsulta;
	}

	public void setProgramaConsulta(String programaConsulta) {
		this.programaConsulta = programaConsulta;
	}

	public Long getModConsulta() {
		return modConsulta;
	}

	public void setModConsulta(Long modConsulta) {
		this.modConsulta = modConsulta;
	}

	public Long getCalConsulta() {
		return calConsulta;
	}

	public void setCalConsulta(Long calConsulta) {
		this.calConsulta = calConsulta;
	}

	public Long getAreaConsulta() {
		return areaConsulta;
	}

	public void setAreaConsulta(Long areaConsulta) {
		this.areaConsulta = areaConsulta;
	}

	public List<Long> getSituacaoConsulta() {
		return situacaoConsulta;
	}

	public void setSituacaoConsulta(List<Long> situacaoConsulta) {
		this.situacaoConsulta = situacaoConsulta;
	}

	public Date getDataInicioConsulta() {
		return dataInicioConsulta;
	}

	public void setDataInicioConsulta(Date dataInicioConsulta) {
		this.dataInicioConsulta = dataInicioConsulta;
	}

	public Date getDataFimConsulta() {
		return dataFimConsulta;
	}

	public void setDataFimConsulta(Date dataFimConsulta) {
		this.dataFimConsulta = dataFimConsulta;
	}

	public Long getEtapaConsulta() {
		return etapaConsulta;
	}

	public void setEtapaConsulta(Long etapaConsulta) {
		this.etapaConsulta = etapaConsulta;
	}

	public long getNumeroRegistros() {
		return numeroRegistros;
	}

	public void setNumeroRegistros(long numeroRegistros) {
		this.numeroRegistros = numeroRegistros;
	}	
}
