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
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoMinterDinterDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.pcn.dao.CalendarioCursosNovosDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorFinalizarPropostaNaoRecomendada;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

@Named
@SessionScoped
public class ConcluirPropostaNaoRecomendadaMBean extends
		SucupiraMBean<PropostaPrograma>{

	private static final String LISTAGEM = "/cursos_novos/resultados/listaPropostasConclusaoNaoRecomendada";
	
	private static final String LISTAGEM_RELATORIO = "/cursos_novos/resultados/listaPropostasConclusaoNaoRecomendadasRelatorio";
	
	private static final String LISTAGEM_MD = "/gestao_minter_dinter/concluirProposta/listaPropostasConclusaoNaoRecomendada";
	
	private static final String LISTAGEM_RELATORIO_MD = "/gestao_minter_dinter/relatorios/listaPropostasConclusaoNaoRecomendadasRelatorio";
	
	private static final String TRANSACAO_APCN = "cursosNovos_finalizarPropostasNaoRecomendadas_gerenciar";
	
	private static final String TRANSACAO_MD = "minterDinter_finalizarPropostasNaoRecomendadas_gerenciar";
	
	private static final String TRANSACAO_APCN_RELATORIO = "cursosNovos_relatorioPropostasNaoRecomendadas_gerar";
	
	private static final String TRANSACAO_MD_RELATORIO = "minterDinter_relatorioPropNaoRecomendadas_gerar";
	
	@EJB
	private ProcessadorFinalizarPropostaNaoRecomendada processador;
	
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
	
	/** Indica se a consulta utilizara a etapa de homologação*/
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

	/** Armazena a área de avaliação utilizada na consulta */
	private AreaAvaliacao areaAvaliacao;

	/** Armazena a situação da proposta utilizada na consulta */
	private TipoSituacaoProposta situacao;
	
	/** Armazena o calendário utilizado na consulta */
	private CalendarioEvento calendario;
	
	/** Indica o período inicial utilizado na consulta */
	private Date dataInicial;

	/** Indica o período final utilizado na consulta */
	private Date dataFinal;
	
	private EtapaAvaliacao etapa;
	
	private Long tipoAvaliacao;
	
	/** Armazena as situações das propostas em caso de multiplas situações consultadas */
	private List<TipoSituacaoProposta> tiposSituacoes;
	
	private List<AbstractFichaAvaliacao> fichasAvaliacao;
	
	private List<AbstractFichaAvaliacao> fichasSelecionadas;
	
	private Map<PropostaPrograma, Boolean> mapaCheckedProposta;
	
	private boolean reconsideracao;
	
	private boolean minterDinter;
	
	private boolean prazoReconsideracao;
	
	/** Indica se o campo de tipo de relatório será exibido na consulta. */
	private boolean exibirTipoRelatorio;

	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS). */
	private String tipoExibicaoRelatorio;
	
	private List<AbstractFichaAvaliacao> propostaRelatorio;
	
	private long numeroRegistros;
	
	public ConcluirPropostaNaoRecomendadaMBean() {
		reset();
	}
	
	private void reset(){
		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
		fichasSelecionadas = new ArrayList<AbstractFichaAvaliacao>();
		mapaCheckedProposta = new HashMap<PropostaPrograma, Boolean>();
		
		checkNumeroAno = false;
		checkIes = false;
		checkPrograma = false;
		checkModalidade = false;
		checkAreaAvaliacao = false;
		checkSituacao = false;
		checkPeriodo = false;
		checkCalendario = false;
		checkEtapaAvaliacao = false;
		
		disabledSituacao = false;
		
		numero = null;
		ano = null;
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new String();
		modalidade = new ProgramaModalidade();
		areaAvaliacao = new AreaAvaliacao();
		situacao = new TipoSituacaoProposta();
		tipoAvaliacao = null;
		calendario = new CalendarioEvento();
		etapa = new EtapaAvaliacao();
		
		reconsideracao = false;
		minterDinter = false;
		prazoReconsideracao = false;
		
		tiposSituacoes = new ArrayList<TipoSituacaoProposta>();
		
		exibirTipoRelatorio = false;
		tipoExibicaoRelatorio = "html";
		propostaRelatorio = new ArrayList<AbstractFichaAvaliacao>();
		
		numeroRegistros = 0;
	}
	
	public String iniciarCursosNovos(boolean reconsideracao){
		checkTransacao(TRANSACAO_APCN);
		
		reset();
		
		tipoAvaliacao = TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS;
		this.reconsideracao = reconsideracao;
		this.minterDinter = false;
		
		if (reconsideracao) {
			disabledSituacao = true;
			checkSituacao = true;
			
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO_DESC));
	
			situacao = tiposSituacoes.get(0);
		} else {

			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO_DESC));
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA, TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA_DESC));
			//tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO,TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO_DESC));

		}
		
		return redirect(LISTAGEM);
	}
	
	public String iniciarMinterDinter(boolean reconsideracao){
		checkTransacao(TRANSACAO_MD);
		
		reset();
		
		tipoAvaliacao = TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER;
		this.reconsideracao = reconsideracao;
		this.minterDinter = true;
		
		if (reconsideracao) {
			disabledSituacao = true;
			checkSituacao = true;
			
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO_DESC));
			
			situacao = tiposSituacoes.get(0);
		} else {
			
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO_DESC));
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA, TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA_DESC));
			//tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO,TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO_DESC));
			
		}
		
		return redirect(LISTAGEM_MD);
	}
	
	public String iniciarCursosNovosRelatorio(boolean reconsideracao){
		checkTransacao(TRANSACAO_APCN_RELATORIO);
		
		reset();
		
		exibirTipoRelatorio = true;
		tipoAvaliacao = TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS;
		this.minterDinter = false;
		this.reconsideracao = reconsideracao;
		
		if (reconsideracao) {
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO_DESC));
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC, TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC_DESC));
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.PROPOSTA_NAO_RECOMENDADA, TipoSituacaoProposta.PROPOSTA_NAO_RECOMENDADA_DESC));

		} else {
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.PROPOSTA_NAO_RECOMENDADA, TipoSituacaoProposta.PROPOSTA_NAO_RECOMENDADA_DESC));
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.ANALISADA_CTC, TipoSituacaoProposta.ANALISADA_CTC_DESC));
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO_DESC));
			
		}
		
		return redirect(LISTAGEM_RELATORIO);
	}
	
	public String iniciarMinterDinterRelatorio(boolean reconsideracao){
		checkTransacao(TRANSACAO_MD_RELATORIO);
		
		reset();
		
		exibirTipoRelatorio = true;
		tipoAvaliacao = TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER;
		this.minterDinter = true;
		this.reconsideracao = reconsideracao;
		
		if (reconsideracao) {
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO_DESC));
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_AREA, TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_AREA_DESC));
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.PROPOSTA_NAO_RECOMENDADA, TipoSituacaoProposta.PROPOSTA_NAO_RECOMENDADA_DESC));

		} else {
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.PROPOSTA_NAO_RECOMENDADA, TipoSituacaoProposta.PROPOSTA_NAO_RECOMENDADA_DESC));
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO, TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO_DESC));
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO_DESC));
			
		}
		
		return redirect(LISTAGEM_RELATORIO_MD);
	}
	
	public void propostasSolicitadas(ValueChangeEvent e){
		
		boolean trazerSolicitadas = (boolean) e.getNewValue();
		
		if (trazerSolicitadas){
			tiposSituacoes = new ArrayList<TipoSituacaoProposta>();
			tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO,TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO_DESC));
			
			if (!minterDinter){
				tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RETORNADA_RECONSIDERACAO_PRO_REITORIA,TipoSituacaoProposta.RETORNADA_RECONSIDERACAO_PRO_REITORIA_DESC));
			
				situacao = new TipoSituacaoProposta();
				
				checkSituacao = false;
				disabledSituacao = false;
			} else {
				situacao = tiposSituacoes.get(0);
				
				checkSituacao = true;
				disabledSituacao = true;
			}
		} else {
			
			checkSituacao = false;
			disabledSituacao = false;
			
			tiposSituacoes = new ArrayList<TipoSituacaoProposta>();
			situacao = new TipoSituacaoProposta();
			
			if (!minterDinter){

				if (reconsideracao) {
					disabledSituacao = true;
					checkSituacao = true;
					
					tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO_DESC));
			
					situacao = tiposSituacoes.get(0);
				} else {

					tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO_DESC));
					tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA, TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA_DESC));
					//tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO,TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO_DESC));

				}
			} else {
				if (reconsideracao) {
					disabledSituacao = true;
					checkSituacao = true;
					
					tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO_DESC));tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_AREA, TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_AREA_DESC));
					
					situacao = tiposSituacoes.get(0);
				} else {
					
					tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO_DESC));
					tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA, TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA_DESC));
					//tiposSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO,TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO_DESC));
					
				}
			}
		}
		
	}
	
	public String consultar() throws DAOException, ConfiguracaoAmbienteException{
		Long numConsulta = null;
		Long anoConsulta = null;
		Long iesConsulta = null;
		String programaConsulta = null;
		Long modConsulta = null;
		Long areaConsulta = null;
		List<Long> situacaoConsulta= new ArrayList<Long>();
		Long etapaConsulta = null;
		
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
		
		if (checkEtapaAvaliacao){
			if (!minterDinter)
				ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Homologação", erros);
			else
				ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Avaliação", erros);
			etapaConsulta = etapa.getId();
		}
			
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		if (reconsideracao){
			fichasAvaliacao = getDao(ReconsideracaoDao.class).findFichaReconsideracaoNaoRecomendadasDisponivelConclusao(numConsulta, anoConsulta, programaConsulta, 
					modConsulta, tipoAvaliacao, iesConsulta, areaConsulta,etapaConsulta);
		} else {
			
			Date dataMax = null;
			if (prazoReconsideracao){
				int diasReconsideracao = ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RECONSIDERACAO_APCN);
				dataMax = CalendarUtil.decrementarDias(diasReconsideracao);
			}
			
			if (!minterDinter)
				fichasAvaliacao = getDao(FichaAvaliacaoPropostaDao.class).findPropostasDisponivelConclusaoNaoRecomendadas(numConsulta, anoConsulta, iesConsulta, 
						programaConsulta, modConsulta, areaConsulta, situacaoConsulta, dataMax, etapaConsulta);
			else
				fichasAvaliacao = getDao(FichaAvaliacaoMinterDinterDao.class).findPropostasDisponivelConclusaoNaoRecomendadas(numConsulta, anoConsulta, iesConsulta, 
						programaConsulta, modConsulta, areaConsulta, situacaoConsulta, dataMax, etapaConsulta);
		}
		
		if (fichasAvaliacao.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		mapaCheckedProposta = new HashMap<PropostaPrograma, Boolean>();
		
		numeroRegistros = fichasAvaliacao.size();
		
		if (!minterDinter)
			return LISTAGEM;
		else
			return LISTAGEM_MD;
	}
	
	public String consultarRelatorio() throws DAOException, ConfiguracaoAmbienteException, IOException{
		
		Long numConsulta = null;
		Long anoConsulta = null;
		Long iesConsulta = null;
		String programaConsulta = null;
		Long modConsulta = null;
		Long calConsulta = null;
		Long areaConsulta = null;
		List<Long> situacaoConsulta= new ArrayList<Long>();
		Date dataInicioConsulta = null;
		Date dataFimConsulta = null;
		Long etapaConsulta = null;
		
		erros = new ListaMensagens();
		
		if(checkNumeroAno) {
			if (ValidatorUtil.isEmpty(numero) && ValidatorUtil.isEmpty(ano))
				erros.addErro(String.format(MensagensArquitetura.CAMPO_FILTRO_BUSCA,"Número/Ano"));
			if (ValidatorUtil.isNotEmpty(numero))
				numConsulta = numero;	
			if (ValidatorUtil.isNotEmpty(ano))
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
			
			if (dataInicial == null && dataFinal == null){
				erros.addErro(MensagensArquitetura.DATA_INICIAL_FINAL_INFORMADA, "Período");
			} else {
			
				ValidatorUtil.validateCampoDate(dataInicial, "Período Inicial", erros);
				ValidatorUtil.validateCampoDate(dataFinal, "Período Final", erros);
			
				if (dataInicial != null && dataFinal != null)
					ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período de Solicitação", erros);
			}
			
			dataInicioConsulta = dataInicial;
			dataFimConsulta = dataFinal;
		}
		
		if (checkEtapaAvaliacao){
			if (!minterDinter)
				ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Homologação", erros);
			else
				ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Avaliação", erros);
			etapaConsulta = etapa.getId();
		}
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		if (!reconsideracao)
			if (!minterDinter)
				propostaRelatorio = getDao(FichaAvaliacaoPropostaDao.class).findPropostasNaoRecomendadas(numConsulta, anoConsulta, programaConsulta, iesConsulta, 
						modConsulta, areaConsulta, calConsulta, dataInicioConsulta, dataFimConsulta,situacaoConsulta,etapaConsulta);
			else
				propostaRelatorio = getDao(FichaAvaliacaoMinterDinterDao.class).findPropostaNaoRecomendada(numConsulta, anoConsulta, programaConsulta, iesConsulta, 
						areaConsulta, situacaoConsulta, etapaConsulta);
		else
			if (!minterDinter)
				propostaRelatorio = getDao(ReconsideracaoDao.class).findPropostasNaoRecomendadas(numConsulta, anoConsulta, programaConsulta, iesConsulta, modConsulta, 
						areaConsulta, calConsulta, dataInicioConsulta, dataFimConsulta,situacaoConsulta, etapaConsulta);
			else
				propostaRelatorio = getDao(ReconsideracaoDao.class).findPropostasMinterDinterNaoRecomendadas(numConsulta, anoConsulta, programaConsulta, iesConsulta, 
						areaConsulta, situacaoConsulta, etapaConsulta);
			
		if(tipoExibicaoRelatorio.equals("xls")){
			return gerarXLS();
		}
		
		if (propostaRelatorio.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		numeroRegistros = propostaRelatorio.size();
		
		if (!minterDinter)
			return LISTAGEM_RELATORIO;
		else
			return LISTAGEM_RELATORIO_MD;
	}
	
	private String gerarXLS() throws IOException{
		if (!minterDinter)
			checkTransacao(TRANSACAO_APCN_RELATORIO);
		else
			checkTransacao(TRANSACAO_MD_RELATORIO);
		
		if(propostaRelatorio.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			if (!minterDinter)
				return redirect(LISTAGEM_RELATORIO);
			else
				return redirect(LISTAGEM_RELATORIO_MD);
		}
		
		List<String[]> linhas = new ArrayList<String[]>();
		if (!minterDinter)
			linhas.add(new String[]{"Instituição de Ensino", "Sigla" ,"Número/Ano", "Nome do Programa",
				"Coordenador","Identificador","Telefone","Email","Área de Avaliação" , "Modalidade", 
				"Nível(eis)", "Situação","Etapa da Homologação"});
		else
			linhas.add(new String[]{"Instituição de Ensino", "Sigla" ,"Número/Ano", "Nome do Programa",
					"Coordenador","Identificador","Telefone","Email","Área de Avaliação" , "Tipo", "Situação", "Etapa da Avaliação"});
		
		if (!minterDinter) {
			for (AbstractFichaAvaliacao ficha : propostaRelatorio){
				
				FichaAvaliacaoProposta fichaProp = (FichaAvaliacaoProposta) ficha;
				
				PropostaPrograma prop = fichaProp.getProposta();
				
				String grau = "";
				
				for (PropostaCurso c : prop.getPropostasCurso()){
					String temp = "";
	
					if (c.getGrauAcademico().getIdentificadorLetra() != null)
						temp = String.valueOf(c.getGrauAcademico().getIdentificadorLetra());
	
					if (!grau.equals(""))
						grau = grau+"/"+temp;
					else
						grau = temp;
				}
				
				
				linhas.add(new String[]{
					prop.getIntituicaoEnsino().getInstituicao().getNmPessoa(),
					prop.getIntituicaoEnsino().getInstituicao().getSgInstituicaoEnsino(),
					prop.getNumeroAno(),
					prop.getDescricaoPrograma(),
					prop.getPessoa().getNmPessoa(),
					ValidatorUtil.isNotEmpty(prop.getPessoa().getIdentificadorRegistrado()) ? prop.getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado() : "-",
					ValidatorUtil.isNotEmpty(prop.getPessoa().getTelefone()) ? prop.getPessoa().getTelefone().getDescricao() : "-",
					ValidatorUtil.isNotEmpty(prop.getPessoa().getCorreioEletronico()) ? prop.getPessoa().getCorreioEletronico().getDsCorreioEletronico() : "-",
					prop.getAreaAvaliacao().getNome(),
					prop.getModalidade().getNome(),
					grau,
					prop.getSituacao().getTipo().getNome(),
					((FichaAvaliacaoProposta) ficha).getEtapaHomologacao().getNmEtapaAvaliacao()
				});
				
			}
		} else {
			for (AbstractFichaAvaliacao ficha : propostaRelatorio){
				
				FichaAvaliacaoMinterDinter fichaMD = (FichaAvaliacaoMinterDinter) ficha;
				
				PropostaMinterDinter prop = fichaMD.getProposta();
				
				linhas.add(new String[]{
					prop.getIesPromotora().getNmPessoa(),
					prop.getIesPromotora().getSgInstituicaoEnsino(),
					prop.getNumeroAno(),
					prop.getDescricaoPrograma(),
					prop.getPrograma().getCoordenadorPrograma().getPessoa().getNmPessoa(),
					ValidatorUtil.isNotEmpty(prop.getPrograma().getCoordenadorPrograma().getPessoa().getIdentificadorRegistrado()) ? prop.getPrograma().getCoordenadorPrograma().getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado() : "-",
					ValidatorUtil.isNotEmpty(prop.getPrograma().getCoordenadorPrograma().getPessoa().getTelefone()) ? prop.getPrograma().getCoordenadorPrograma().getPessoa().getTelefone().getDescricao() : "-",
					ValidatorUtil.isNotEmpty(prop.getPrograma().getCoordenadorPrograma().getPessoa().getCorreioEletronico()) ? prop.getPrograma().getCoordenadorPrograma().getPessoa().getCorreioEletronico().getDsCorreioEletronico() : "-",
					prop.getAreaAvaliacao().getNome(),
					prop.getTipo().getDenominacao(),
					prop.getSituacao().getTipo().getNome(),
					((FichaAvaliacaoMinterDinter) ficha).getEtapaAvaliacao().getNmEtapaAvaliacao()
				});
				
			}
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	private boolean validar() throws Exception{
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
	
	public String finalizar() throws Exception{
		
		if(minterDinter)
			checkTransacao(TRANSACAO_MD);
		else
			checkTransacao(TRANSACAO_APCN);
		
		iniciarOperacao();
		
		if (!validar())
			return null;
		
		if (!minterDinter){
			for (AbstractFichaAvaliacao ficha : fichasAvaliacao){
				if (mapaCheckedProposta.containsKey(((FichaAvaliacaoProposta) ficha).getProposta()) && mapaCheckedProposta.get(((FichaAvaliacaoProposta) ficha).getProposta()))
					fichasSelecionadas.add(ficha);
			}
			
		} else if (minterDinter){
			for (AbstractFichaAvaliacao ficha : fichasAvaliacao){
				if (mapaCheckedProposta.containsKey(((FichaAvaliacaoMinterDinter) ficha).getProposta()) && mapaCheckedProposta.get(((FichaAvaliacaoMinterDinter) ficha).getProposta()))
					fichasSelecionadas.add(ficha);
			}
		}
		
		processador.finalizarPropostas(fichasSelecionadas, getUsuarioLogado(), reconsideracao);
		
		addMensagemInformacao("O processo de finalização das propostas foi iniciado. A conclusão ou qualquer anormalidade será informada por e-mail.");
		
		finalizarOperacao();
		
		return cancelar();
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

	public Collection<SelectItem> getEtapasAvaliacao() throws ConfiguracaoAmbienteException, IOException, SQLException{
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoSubtipoEtapa(tipoAvaliacao, 
				reconsideracao ? SubtipoEtapa.RECONSIDERACAO : SubtipoEtapa.ANALISE, 
				reconsideracao ? TipoEtapa.RECONSIDERACAO : TipoEtapa.AVALIACAO), "id", "nmEtapaAvaliacao");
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

	public boolean isDisabledSituacao() {
		return disabledSituacao;
	}

	public void setDisabledSituacao(boolean disabledSituacao) {
		this.disabledSituacao = disabledSituacao;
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

	public boolean isCheckCalendario() {
		return checkCalendario;
	}

	public void setCheckCalendario(boolean checkCalendario) {
		this.checkCalendario = checkCalendario;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public CalendarioEvento getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioEvento calendario) {
		this.calendario = calendario;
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

	public List<AbstractFichaAvaliacao> getPropostaRelatorio() {
		return propostaRelatorio;
	}

	public void setPropostaRelatorio(List<AbstractFichaAvaliacao> propostaRelatorio) {
		this.propostaRelatorio = propostaRelatorio;
	}

	public EtapaAvaliacao getEtapa() {
		return etapa;
	}

	public void setEtapa(EtapaAvaliacao etapa) {
		this.etapa = etapa;
	}

	public long getNumeroRegistros() {
		return numeroRegistros;
	}

	public void setNumeroRegistros(long numeroRegistros) {
		this.numeroRegistros = numeroRegistros;
	}

	public boolean isCheckEtapaAvaliacao() {
		return checkEtapaAvaliacao;
	}

	public void setCheckEtapaAvaliacao(boolean checkEtapaAvaliacao) {
		this.checkEtapaAvaliacao = checkEtapaAvaliacao;
	}
	
}
