package br.gov.capes.sucupira.avaliacao.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.enterprise.context.ConversationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.QuesitoFichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.RelatorioNotasConceitosDao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ItemQuesitoFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.QuesitoFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.helper.RelatorioConceitoDto;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Responsável por realizar uma consulta geral das fichas de avaliações
 * 
 * @author Luciano Santos
 *
 */
@Named
@ConversationScoped
public class RelatorioConsultaConceitoMBean extends AbstractPreenchimentoFichaMBean{

    private final static String CONSULTA = "/avaliacao/relatorioConceito/consultaConceito";
	
	private final static String RELATORIO = "/avaliacao/relatorioConceito/relatorio";
	
	public final static String RELATORIOXLS = "xls";
	
	public final static String TRANSACAO = "cursosNovos_relatorioConceito_gerenciar";
    public static final String INSTITUICAO_DE_ENSINO = "Instituição de Ensino";
    public static final String MODALIDADE = "Modalidade";
    public static final String AREA_AVALIACAO = "Área de Avaliação";
    public static final String CONCEITO = "Conceito";

    /** Responsável pelas consultas referente a ficha de avaliação */
	@Inject
	private RelatorioNotasConceitosDao dao;
	
	/** Indica os filtros considerados na consulta */
	private boolean checkIes;
	private boolean checkPrograma;
	private boolean checkModalidade;
	private boolean checkArea;
	private boolean checkPeriodo;
	private boolean checkEtapa;
	private boolean checkNivel;
	private boolean checkNumeroAno;
	private boolean checkTipoProjeto;
	
	/** Indica uma ficha de avaliação */
	private FichaAvaliacao fichaAvaliacao;
	
	/** Armazena a instituição de ensino utilizada na consulta */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Armazena o programa utilizado na consulta */
	private Programa programa;
	
	/** Indica a modalidade do programa utilizada na consulta */
	private ProgramaModalidade modalidade;
	
	/** Indica o Grau o Academico /Nivel Usado na Consulta */
	private GrauAcademico grauAcademico;
	
	/** Armazena a AreaAvaliacao utilizada na consulta */
	private AreaAvaliacao areaAvaliacao;
	
	/** Indica o tipo da avaliação utilizado na consulta */
	private TipoAvaliacao tipo;
	
	/** Indica o período da avaliação utilizado na consulta */
	private PeriodoAvaliacao periodo;
	
	/** Indica a etapa da avaliação utilizada na consulta */
	private EtapaAvaliacao etapa;

	private TipoMinterDinter tipoProjeto;
	
	private long nrProposta;
	
	private long ano;
	
	/** Indica às fichas de avaliações recuperadas na consulta */
	private List<FichaAvaliacao> fichasAvaliacao;
	
	private boolean exibirTipoRelatorio;

	private String tipoExibicaoRelatorio;
	
	private List<AreaAvaliacao> areasAvaliacaoMarcadas;
	
	private List<RelatorioConceitoDto> conceitos;
	
	/** Variavéis utilizadas na consulta */
	private long idFichaConsulta;
	private long numeroConsulta;
	private long anoConsulta;
	private String nomeProgramaConsulta;
	private long iesConsulta;
	private long nivelConsulta;
	private List<Long> areasConsulta;
	private long modalidadeConsulta;
	private long etapaConsulta;
	private long periodoConsulta;
	private long tipoProjetoConsulta;
	/**
	 * Indica se está sendo realizada a consulta via Módulo do Coordenador de Área
	 */
	private boolean consultaCoordenadorArea;
	
	/**
	 * Construtor padrão
	 */
	public RelatorioConsultaConceitoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		
		fichaAvaliacao = new FichaAvaliacao();
		programa = new Programa();
		modalidade = new ProgramaModalidade();
		areaAvaliacao = new AreaAvaliacao();
		tipo = new TipoAvaliacao();
		periodo = new PeriodoAvaliacao();
		etapa = new EtapaAvaliacao();
		grauAcademico = new GrauAcademico();
		tipoProjeto = new TipoMinterDinter();
		nrProposta = 0;
		ano = 0;
		instituicaoEnsino = new InstituicaoEnsino();
		modalidade = new ProgramaModalidade();
		tipoExibicaoRelatorio = "xls";
		
		fichasAvaliacao = new ArrayList<FichaAvaliacao>();
		areasAvaliacaoMarcadas = new ArrayList<AreaAvaliacao>();
		checkNivel = false;
		checkIes = false;
		checkNumeroAno = false;
		checkPrograma = false;
		checkNumeroAno = false;
		checkPeriodo = false;
		checkEtapa = false;
		checkArea = false;
		checkModalidade = false;
		checkTipoProjeto = false;
		
		consultaCoordenadorArea = false;
		exibirTipoRelatorio = true;
		
		setPaginacao(new PaginacaoListagem(1));
	}
	
	
	public String iniciarCursosNovos() throws DAOException {
		checkTransacao(TRANSACAO);
		reset();
		
		tipo = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
		obterFichasAvaliacao();
		
		iniciarConversacao();
		return redirect(CONSULTA);
	}
	
	public String iniciarMinterDinter() throws DAOException {
		reset();
		
		tipo = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER);
		obterFichasAvaliacao();
		
		iniciarConversacao();
		return redirect(CONSULTA);
	}
	
	public String iniciarProgramas() throws DAOException {
		checkTransacao("avaliacaoPrograma_notasConceitos_consultar");
		reset();
		
		tipo = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		obterFichasAvaliacao();
		
		iniciarConversacao();
		return redirect(CONSULTA);
	}
	
	public String iniciarProgramasCoordenadorArea() throws DAOException {
		checkTransacao("avaliacaoPrograma_notasConceitos_consultar");
		reset();
		
		tipo = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		obterFichasAvaliacao();

		areasAvaliacaoMarcadas.add(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
		consultaCoordenadorArea = true;
		checkArea = true;
		iniciarConversacao();
		return redirect(CONSULTA);
	}
	
	
	
	
	/**
	 * Responsável pelas consultas das fichas de avaliação
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String abrirHtml() throws Exception{
		if(!conceitos.isEmpty())
		  return redirect(LISTAGEM);
		return "Não há Informações para serem exibidas.";
	}
	
	private void resetFiltrosConsulta(){
		idFichaConsulta = 0;
		numeroConsulta = 0;
		anoConsulta = 0;
		nomeProgramaConsulta = "";
		iesConsulta = 0;
		nivelConsulta = 0;
		areasConsulta = new ArrayList<Long>();
		modalidadeConsulta = 0;
		etapaConsulta = 0;
		periodoConsulta = 0;
		tipoProjetoConsulta = 0;
	}
	
	private boolean validaFiltrosPesquisa() {
		resetFiltrosConsulta();
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(tipo, "Tipo da Avaliação", erros);
		
		if(ValidatorUtil.validateRequiredFiltroBusca(fichaAvaliacao, "Ficha de Avaliação", erros))
			idFichaConsulta = fichaAvaliacao.getId();
		
		if(checkNumeroAno) {
			if (ValidatorUtil.isEmpty(nrProposta) && ValidatorUtil.isEmpty(ano))
				erros.addErro(String.format(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Número/Ano"));
			if (ValidatorUtil.isNotEmpty(nrProposta))
				numeroConsulta = nrProposta;
			if (ValidatorUtil.isNotEmpty(ano))
				anoConsulta = ano;
		}
		
		if(checkIes && ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, INSTITUICAO_DE_ENSINO, erros))
			iesConsulta = instituicaoEnsino.getId();
		
		if(checkPrograma && ValidatorUtil.validateRequiredFiltroBusca(programa.getNome(), "Programa", erros))
			nomeProgramaConsulta = programa.getNome();
				
		if(checkNivel && ValidatorUtil.validateRequiredFiltroBusca(grauAcademico, "Grau Acadêmico", erros))
			nivelConsulta = grauAcademico.getId();
		
		if(checkArea){
			if (areasAvaliacaoMarcadas.isEmpty()){
				if(ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área Avaliação", erros))
					areasConsulta.add(areaAvaliacao.getId());
			}else{
				areasConsulta.addAll(SucupiraUtil.getIdsObjetos(areasAvaliacaoMarcadas));
			}
		}
		
		if(checkPeriodo && ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período de Avaliação", erros))
			periodoConsulta = periodo.getId();
			
		if(checkEtapa && ValidatorUtil.validateRequiredFiltroBusca(etapa, "Período/Etapa da Avaliação", erros))
			etapaConsulta = etapa.getId();
		
		if(checkModalidade && ValidatorUtil.validateRequiredFiltroBusca(modalidade, MODALIDADE, erros))
			modalidadeConsulta = modalidade.getId();
		
		if(checkTipoProjeto && ValidatorUtil.validateRequiredFiltroBusca(tipoProjeto, "Tipo do Projeto", erros))
			tipoProjetoConsulta = tipoProjeto.getId();
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
			
	}
	
	/**
	 * Responsável por realizar a consulta e gerar o relatório
	 * 
	 * @return
	 * @throws IOException
	 */
	public String gerarRelatorio() throws IOException{
		
		if(!validaFiltrosPesquisa())
			return null;
		conceitos = new ArrayList<RelatorioConceitoDto>();
		
		if (tipo.isCursosNovos())
			conceitos = dao.findCursosNovos(idFichaConsulta, periodoConsulta, etapaConsulta, areasConsulta, 
					modalidadeConsulta, nomeProgramaConsulta, iesConsulta, numeroConsulta, anoConsulta, nivelConsulta);
		else if (tipo.isMinterDinter())
			conceitos = dao.findMinterDinter(idFichaConsulta, periodoConsulta, etapaConsulta, areasConsulta, 
					modalidadeConsulta, nomeProgramaConsulta, iesConsulta, numeroConsulta, anoConsulta, tipoProjetoConsulta);
		else if (tipo.isPrograma())
			conceitos = dao.findProgramas(idFichaConsulta, periodoConsulta, etapaConsulta, areasConsulta, 
					modalidadeConsulta, nomeProgramaConsulta, iesConsulta);
		
		if(isEmpty(conceitos)){
			addMensagemAviso("Não foi possível gerar o relatório com os dados informados.");
			return null;
		}
		
		if (getTipoExibicaoRelatorio().equals(RELATORIOXLS)) {
			if (tipo.isMinterDinter()) {
				return gerarXLSMinterDinter();
			} else {
				return gerarXLS();
			}
		} else {
			return gerarRelatorioHtml();
		}
	}
	
	public void obterFichasAvaliacao() throws DAOException {
		fichasAvaliacao = getDao(FichaAvaliacaoDao.class).findGeral(tipo.getId(), null, null, null);
		
	}

	/**
	 * Adiciona um conceito a lista do filtro
	 * 
	 */
	public void adicionarAreasAvaliacao() {
		ListaMensagens lista = new ListaMensagens();

		ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, AREA_AVALIACAO, lista);

		if (lista.isEmpty()) {
				if (areasAvaliacaoMarcadas.contains(areaAvaliacao)) {
					lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, AREA_AVALIACAO);
				}
			}

		if (lista.isEmpty()) {
			AreaAvaliacao area = getDao(AreaAvaliacaoDao.class).findAreaAvaliacao(areaAvaliacao.getId());
			if(validaAreaAvaliacao(area)){ 
			 areasAvaliacaoMarcadas.add (area);
			 checkArea = true;
			}
			
		}

		addMensagens(lista);
	}
	
	private boolean validaAreaAvaliacao (AreaAvaliacao areaAvaliacao) {
		ListaMensagens lista = new ListaMensagens();
		boolean validou = true;
		if(areasAvaliacaoMarcadas.contains(areaAvaliacao)) {
			validou = false;
			lista.addWarning("A aŕea de avaliação " + areaAvaliacao.getNome() + "já foi selecionada");
		}
		
		return validou;
	}
	
	/**
	 * Remove area de avaliacao da lista da consulta
	 * @param ar
	 */
	public void removerArea(AreaAvaliacao ar){
		
		if (areasAvaliacaoMarcadas.contains(ar)){
			areasAvaliacaoMarcadas.remove(ar);
			areaAvaliacao = new  AreaAvaliacao();
		}
		
	}
	
	/**
	 * Responsável por gerar o relatório em xls
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		
		List<QuesitoFichaAvaliacao> quesitosItens = getDao(QuesitoFichaAvaliacaoDao.class).findByFichaAvaliacao(idFichaConsulta);
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		List<String> nomeFicha = new ArrayList<String>();
		List<String> header = new ArrayList<String>();
		List<String> header2 = new ArrayList<String>();
		
		nomeFicha.add(conceitos.get(0).getNomeFicha());
		
		if (!tipo.isPrograma()){
			header.add("");
			header2.add("Número");
			header.add("");
			header2.add("Ano");
		}
		
		header.add("");
		header2.add("Nome do Programa");
		header.add("");
		header2.add("Código do Programa");
		header.add("");
		header2.add(INSTITUICAO_DE_ENSINO);
		header.add("");
		header2.add("Sigla Instituição de Ensino");
		header.add("");
		header2.add(AREA_AVALIACAO);
		header.add("");
		header2.add("Colégio");
		header.add("");
		header2.add(MODALIDADE);
		header.add("");
		header2.add("Nível");
		header.add("");
		header2.add("Situação da Avaliação");
		header.add("");
		header2.add("Situação da Ficha");
		header.add("");
		header2.add("Período da Avaliação");
		header.add("");
		header2.add("Etapa da Avaliação");
		if (tipo.isMinterDinter()){
			header.add("");
			header2.add("Aprovado CA");
		} else if (tipo.isCursosNovos()) {
			header.add("");
			header2.add("Aprovado Mestrado CA");
			header.add("");
			header2.add("Nota Mestrado CA");
			header.add("");
			header2.add("Aprovado Mestrado CTC-ES");
			header.add("");
			header2.add("Nota Mestrado CTC-ES");
			header.add("");
			header2.add("Aprovado Doutorado CA");
			header.add("");
			header2.add("Nota Doutorado CA");
			header.add("");
			header2.add("Aprovado Doutorado CTC_ES");
			header.add("");
			header2.add("Nota Doutorado CTC-ES");
		} else if (tipo.isPrograma()){
			header.add("");
			header2.add("Nota PPG");
			header.add("Conceitos da Avaliação");
			header2.add("Nota CA");
			header.add("");
			header2.add("Nota CTC-ES");
			header.add("");
			header2.add("Descredenciar o Doutorado - CA");
			header.add("");
			header2.add("Descredenciar o Doutorado - CTC-ES");
		}
		
		for (QuesitoFichaAvaliacao q : quesitosItens){
			header.add(q.getNome());
			header2.add(CONCEITO);
			for (ItemQuesitoFichaAvaliacao i : q.getItens()){
				header.add("");
				header2.add(i.getNome());
			}
		}
		
		if (tipo.isPrograma()) {
			header.add("Conceitos da Reconsideração");
			header2.add("Nota CR");
			header.add("");
			header2.add("Nota CTC-ES - Reconsideração");
			header.add("");
			header2.add("Descredenciar o Doutorado - CR");
			header.add("");
			header2.add("Descredenciar o Doutorado - CTC-ES - Reconsideração");
			
			for (QuesitoFichaAvaliacao q : quesitosItens) {
				header.add(q.getNome());
				header2.add(CONCEITO);
				for (ItemQuesitoFichaAvaliacao i : q.getItens()){
					header.add("");
					header2.add(i.getNome());
				}
			}
			
		}
		
		linhas.add(nomeFicha.toArray(new String[nomeFicha.size()]));
		linhas.add(header.toArray(new String[header.size()]));
		linhas.add(header2.toArray(new String[header2.size()]));

		for(RelatorioConceitoDto pr: conceitos){
			
			List<String> linha = new ArrayList<String>();
			if (!tipo.isPrograma()){
				linha.add(String.valueOf(pr.getNrProposta()));
				linha.add(String.valueOf(pr.getAnoProposta()));
			}
			linha.add(pr.getNomePrograma());
			linha.add(pr.getCdPrograma());
			linha.add(pr.getNomeIes());
			linha.add(pr.getSiglaIes());
			linha.add(pr.getNomeAreaAvaliacao());
			linha.add(pr.getNomeColegio());
			linha.add(pr.getModalidade());
			linha.add(pr.getNivel());
			linha.add(pr.getSituacaoAvaliacao());
			linha.add(pr.getSituacaoFicha());
			linha.add(pr.getPeriodoAvaliacao());
			linha.add(pr.getNomeEtapaAvaliacao());
			if (tipo.isMinterDinter()){
				TipoMinterDinter tipo = new TipoMinterDinter(pr.getIdTipoMinterDinter());
				if(tipo.isTipoDoutorado())
					linha.add(pr.isAprovadoDoutorado() ? "SIM" : "NÃO");
				else
					linha.add(pr.isAprovadoMestrado() ? "SIM" : "NÃO");
			} else if (tipo.isCursosNovos()) {
				linha.add(pr.isAprovadoMestrado() ? "SIM" : "NÃO");
				linha.add(String.valueOf(pr.getNotaMestrado()));
				linha.add(pr.isAprovadoMestradoCTC() ? "SIM" : "NÃO");
				linha.add(String.valueOf(pr.getNotaMestradoCtcEs()));
				linha.add(pr.isAprovadoDoutorado() ? "SIM" : "NÃO");
				linha.add(String.valueOf(pr.getNotaDoutorado()));
				linha.add(pr.isAprovadoDoutoradoCTC() ? "SIM" : "NÃO");
				linha.add(String.valueOf(pr.getNotaDoutoradoCtc()));
			} else if (tipo.isPrograma()) {
				linha.add(pr.getConceitoPrograma());
				linha.add(String.valueOf(pr.getNotaMestrado()));
				linha.add(String.valueOf(pr.getNotaMestradoCtcEs()));
				if(pr.getNotaMestrado() == 3 && (pr.getNivel().equals("ME/DO") || pr.getNivel().equals("MP/DP")))
					linha.add(pr.isDescredenciamentoPrograma() ? "SIM" : "NÃO");
				else
					linha.add("-");
				if(pr.getNotaMestradoCtcEs() == 3 && (pr.getNivel().equals("ME/DO") || pr.getNivel().equals("MP/DP")))
					linha.add(pr.isDescredenciamentoProgramaCTC () ? "SIM" : "NÃO");
				else
					linha.add("-");
			}
			
			for (QuesitoFichaAvaliacao q : quesitosItens){
				linha.add(pr.getPreenchimentoQuesito().get(q.getId()));
				for (ItemQuesitoFichaAvaliacao i : q.getItens())
					linha.add(pr.getPreenchimentoItemQuesito().get(i.getId()));
			}
			
			if (tipo.isPrograma()) {
				if (ValidatorUtil.isNotEmpty(pr.getIdReconsideracao())) {
					linha.add(String.valueOf(pr.getNotaMestradoRecon()));
					linha.add(String.valueOf(pr.getNotaMestradoCtcEsRecon()));
					if(pr.getNotaMestradoRecon() == 3 && (pr.getNivel().equals("ME/DO") || pr.getNivel().equals("MP/DP")))
						linha.add(pr.isDescredenciamentoProgramaRecon() ? "SIM" : "NÃO");
					else
						linha.add("-");
					if(pr.getNotaMestradoCtcEsRecon() == 3 && (pr.getNivel().equals("ME/DO") || pr.getNivel().equals("MP/DP")))
						linha.add(pr.isDescredenciamentoProgramaReconCTC() ? "SIM" : "NÃO");
					else
						linha.add("-");
					
					for (QuesitoFichaAvaliacao q : quesitosItens){
						if (ValidatorUtil.isNotEmpty(pr.getPreenchimentoQuesitoRecon().get(q.getId())))
							linha.add(pr.getPreenchimentoQuesitoRecon().get(q.getId()));
						else
							linha.add("-");
						for (ItemQuesitoFichaAvaliacao i : q.getItens())
							if (ValidatorUtil.isNotEmpty(pr.getPreenchimentoItemQuesitoRecon().get(i.getId())))
								linha.add(pr.getPreenchimentoItemQuesitoRecon().get(i.getId()));
							else
								linha.add("-");
					}
				} else {
					linha.add("-");
					linha.add("-");
					linha.add("-");
					linha.add("-");
					for (QuesitoFichaAvaliacao q : quesitosItens){
						linha.add("-");
						for (ItemQuesitoFichaAvaliacao i : q.getItens())
							linha.add("-");
					}
				}
			}
			
			linhas.add(linha.toArray(new String[linha.size()]));
		}
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
		   return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
		
		return gerarRelatorioHtml();
	}
	
	/**
	 * Responsável por gerar o relatório em xls de tipo Minter e Dinter
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLSMinterDinter() throws IOException {

		List<QuesitoFichaAvaliacao> quesitosItens = getDao(QuesitoFichaAvaliacaoDao.class)
				.findByFichaAvaliacao(idFichaConsulta);

		List<String[]> linhas = new ArrayList<String[]>();

		List<String> nomeFicha = new ArrayList<String>();
		List<String> header = new ArrayList<String>();
		List<String> header2 = new ArrayList<String>();

		nomeFicha.add(conceitos.get(0).getNomeFicha());

		header.add("");
		header2.add("Número");
		header.add("");
		header2.add("Ano");
		header.add("");
		header2.add("Nome do Programa");
		header.add("");
		header2.add("Código do Programa");
		header.add("");
		header2.add(INSTITUICAO_DE_ENSINO);
		header.add("");
		header2.add("Sigla Instituição de Ensino");
		header.add("");
		header2.add(AREA_AVALIACAO);
		header.add("");
		header2.add("Colégio");
		header.add("");
		header2.add(MODALIDADE);
		header.add("");
		header2.add("Nível");
		header.add("");
		header2.add("Situação da Avaliação");
		header.add("");
		header2.add("Situação da Ficha");
		header.add("");
		header2.add("Período da Avaliação");
		header.add("");
		header2.add("Etapa da Avaliação");

		header.add("");
		header2.add("Aprovado CA");

		for (QuesitoFichaAvaliacao q : quesitosItens) {
			header.add(q.getNome());
			header2.add(CONCEITO);
			for (ItemQuesitoFichaAvaliacao i : q.getItens()) {
				header.add("");
				header2.add(i.getNome());
			}
		}

		header.add("");
		header2.add("Aprovado CA - Reconsideração");
		header.add("");
		header2.add("Aprovado CTC-ES - Reconsideração");

		for (QuesitoFichaAvaliacao q : quesitosItens) {
			header.add(q.getNome());
			header2.add(CONCEITO);
			for (ItemQuesitoFichaAvaliacao i : q.getItens()) {
				header.add("");
				header2.add(i.getNome());
			}
		}

		linhas.add(nomeFicha.toArray(new String[nomeFicha.size()]));
		linhas.add(header.toArray(new String[header.size()]));
		linhas.add(header2.toArray(new String[header2.size()]));

		for (RelatorioConceitoDto pr : conceitos) {

			List<String> linha = new ArrayList<String>();
			if (!tipo.isPrograma()) {
				linha.add(String.valueOf(pr.getNrProposta()));
				linha.add(String.valueOf(pr.getAnoProposta()));
			}
			linha.add(pr.getNomePrograma());
			linha.add(pr.getCdPrograma());
			linha.add(pr.getNomeIes());
			linha.add(pr.getSiglaIes());
			linha.add(pr.getNomeAreaAvaliacao());
			linha.add(pr.getNomeColegio());
			linha.add(pr.getModalidade());
			linha.add(pr.getNivel());
			linha.add(pr.getSituacaoAvaliacao());
			linha.add(pr.getSituacaoFicha());
			linha.add(pr.getPeriodoAvaliacao());
			linha.add(pr.getNomeEtapaAvaliacao());

			TipoMinterDinter tipo = new TipoMinterDinter(pr.getIdTipoMinterDinter());
			if (tipo.isTipoDoutorado())
				linha.add(pr.isAprovadoDoutorado() ? "SIM" : "NÃO");
			else
				linha.add(pr.isAprovadoMestrado() ? "SIM" : "NÃO");

			for (QuesitoFichaAvaliacao q : quesitosItens) {
				linha.add(pr.getPreenchimentoQuesito().get(q.getId()));
				for (ItemQuesitoFichaAvaliacao i : q.getItens())
					linha.add(pr.getPreenchimentoItemQuesito().get(i.getId()));
			}

			if (ValidatorUtil.isNotEmpty(pr.getIdReconsideracao())) {
				if (tipo.isTipoDoutorado()) {
					linha.add(pr.isAprovadoDoutoradoRecon() ? "SIM" : "NÃO");
					linha.add(pr.isAprovadoDoutoradoCTCRecon() ? "SIM" : "NÃO");
				} else {
					linha.add(pr.isAprovadoMestradoRecon() ? "SIM" : "NÃO");
					linha.add(pr.isAprovadoMestradoCTCRecon() ? "SIM" : "NÃO");
				}

				for (QuesitoFichaAvaliacao q : quesitosItens) {
					if (ValidatorUtil.isNotEmpty(pr.getPreenchimentoQuesitoRecon().get(q.getId())))
						linha.add(pr.getPreenchimentoQuesitoRecon().get(q.getId()));
					else
						linha.add("-");
					for (ItemQuesitoFichaAvaliacao i : q.getItens())
						if (ValidatorUtil.isNotEmpty(pr.getPreenchimentoItemQuesitoRecon().get(i.getId())))
							linha.add(pr.getPreenchimentoItemQuesitoRecon().get(i.getId()));
						else
							linha.add("-");
				}
			} else {
				linha.add("-");
				linha.add("-");
				linha.add("-");
				linha.add("-");
				for (QuesitoFichaAvaliacao q : quesitosItens) {
					linha.add("-");
					for (ItemQuesitoFichaAvaliacao i : q.getItens())
						linha.add("-");
				}
			}

			linhas.add(linha.toArray(new String[linha.size()]));
		}
		if (getTipoExibicaoRelatorio().equals(RELATORIOXLS))
			return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());

		return gerarRelatorioHtml();
	}
	
	/**
	 * Retorna o relatório no formato Html
	 * @return
	 * @throws IOException
	 */
	public String gerarRelatorioHtml() throws IOException {

		if(isEmpty(conceitos)){
			addMensagemAviso("Não foi possível gerar o relatório com os dados informados.");
			return null;
		}
		return RELATORIO;
		
	}
	
	public String getNomeColuna(String nome){
		
		if (nome.length() > 10){
			return nome.substring(0,10).concat("...");
		} 
		
		return nome;
	}
	
	/**
	 * Recupera todas as modalidades existentes
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidades() throws Exception {
		return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class, "nome", "ASC"), "id", "nome");
	}
	
	
	/**
	 * Recupera todas as áreas de avaliação ativas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		List<AreaAvaliacao> areasCombo = getDao(AreaAvaliacaoDao.class).findAllAtivos();
		if(ValidatorUtil.isNotEmpty(areasAvaliacaoMarcadas) ) {
			areasCombo.removeAll(areasAvaliacaoMarcadas);
		}
		return toSelectItens(areasCombo, "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todos os tipos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getTiposAvaliacao() throws Exception {
		return toSelectItens(getGenericDao().findAll(TipoAvaliacao.class, "nmTipoAvaliacao", "ASC"), "id", "nmTipoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todos os períodos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
		return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(getTipo().getId(), TipoEtapa.AVALIACAO, 0), "id", "nmPeriodoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todas as etapas de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoSubtipoEtapa(getTipo().getId(), 0, TipoEtapa.AVALIACAO), "id", "nmEtapaAvaliacao");
	}
	
	public Collection<SelectItem> getTiposProjeto() throws DAOException{
		return toSelectItens(getGenericDao().findAll(TipoMinterDinter.class), "id", "denominacao");
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}

	public FichaAvaliacao getFichaAvaliacao() {
		return fichaAvaliacao;
	}

	public void setFichaAvaliacao(FichaAvaliacao fichaAvaliacao) {
		this.fichaAvaliacao = fichaAvaliacao;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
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

	public TipoAvaliacao getTipo() {
		return tipo;
	}

	public void setTipo(TipoAvaliacao tipo) {
		this.tipo = tipo;
	}

	public PeriodoAvaliacao getPeriodo() {
		return periodo;
	}

	public void setPeriodo(PeriodoAvaliacao periodo) {
		this.periodo = periodo;
	}

	public EtapaAvaliacao getEtapa() {
		return etapa;
	}

	public void setEtapa(EtapaAvaliacao etapa) {
		this.etapa = etapa;
	}

	public List<FichaAvaliacao> getFichasAvaliacao() {
		return fichasAvaliacao;
	}

	public void setFichasAvaliacao(List<FichaAvaliacao> fichasAvaliacao) {
		this.fichasAvaliacao = fichasAvaliacao;
	}

	public List<RelatorioConceitoDto> getConceitos() {
		return conceitos;
	}

	public void setConceitos(List<RelatorioConceitoDto> conceitos) {
		this.conceitos = conceitos;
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

	
	public long getNrProposta() {
		return nrProposta;
	}

	public void setNrProposta(long nrProposta) {
		this.nrProposta = nrProposta;
	}

	public GrauAcademico getGrauAcademico() {
		return grauAcademico;
	}

	public void setGrauAcademico(GrauAcademico grauAcademico) {
		this.grauAcademico = grauAcademico;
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

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public boolean isCheckEtapa() {
		return checkEtapa;
	}

	public void setCheckEtapa(boolean checkEtapa) {
		this.checkEtapa = checkEtapa;
	}

	public boolean isCheckNivel() {
		return checkNivel;
	}

	public void setCheckNivel(boolean checkNivel) {
		this.checkNivel = checkNivel;
	}

	public List<AreaAvaliacao> getAreasAvaliacaoMarcadas() {
		return areasAvaliacaoMarcadas;
	}

	public void setAreasAvaliacaoMarcadas(List<AreaAvaliacao> areasAvaliacaoMarcadas) {
		this.areasAvaliacaoMarcadas = areasAvaliacaoMarcadas;
	}

	public long getAno() {
		return ano;
	}

	public void setAno(long ano) {
		this.ano = ano;
	}

	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isCheckTipoProjeto() {
		return checkTipoProjeto;
	}

	public void setCheckTipoProjeto(boolean checkTipoProjeto) {
		this.checkTipoProjeto = checkTipoProjeto;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public TipoMinterDinter getTipoProjeto() {
		return tipoProjeto;
	}

	public void setTipoProjeto(TipoMinterDinter tipoProjeto) {
		this.tipoProjeto = tipoProjeto;
	}

	public boolean isConsultaCoordenadorArea() {
		return consultaCoordenadorArea;
	}

	public void setConsultaCoordenadorArea(boolean consultaCoordenadorArea) {
		this.consultaCoordenadorArea = consultaCoordenadorArea;
	}
	
}