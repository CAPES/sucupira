package br.gov.capes.sucupira.avaliacao.analise_ficha.jsf;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;

import org.apache.commons.io.FileUtils;
import org.apache.commons.text.diff.CommandVisitor;
import org.apache.commons.text.diff.StringsComparator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dto.ComparadorQuesitoFichaDto;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoMinterDinterDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.TipoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreencMetadado;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.helper.FichaAvaliacaoHelper;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

@SucupiraScoped
public class ComparacaoFichaAvaliacaoMBean extends AbstractSucupiraMBean {
	
	private Logger log = LoggerFactory.getLogger(this.getClass());
	
	@Inject
	private TipoAvaliacaoDao tipoAvaliacaoDao;
	
	@Inject
	private PeriodoAvaliacaoDao periodoAvaliacaoDao;
	
	@Inject
	private AreaAvaliacaoDao areaAvaliacaoDao;
	
	@Inject
	private FichaAvaliacaoProgramaDao fichaProgramaDao;
	
	@Inject
	private FichaAvaliacaoPropostaDao fichaPropostaDao;
	
	@Inject
	private FichaAvaliacaoMinterDinterDao fichaMinterDinterDao;
	
	@Inject
	private FichaAvaliacaoHelper helper;
	
	@Inject
	private ControladorPaginacaoListagem controlador;
	
	private TipoAvaliacao tipoAvaliacao;
	private PeriodoAvaliacao periodo;
	private AreaAvaliacao area;
	private String nomePrograma;
	private TipoSituacaoFichaPreenchida tipoSituacao;
	private ProgramaModalidade modalidade;
	
	private boolean checkArea;
	private boolean checkNomePrograma;
	private boolean checkTipoSituacao;
	private boolean checkModalidade;
	
	private long tipoAvaliacaoId; 
	private long periodoId; 
	private long situacaoId;
	private long areaId;
	private String nomeProgramaConsulta;
	private long modalidadeId;
	
	private List<AbstractFichaAvaliacao> fichas;
	
	private AbstractFichaAvaliacao fichaA;
	
	private AbstractFichaAvaliacao fichaB;
	
	private List<ComparadorQuesitoFichaDto> quesitos;
	
	private List<ComparadorQuesitoFichaDto> quesitosExcelencia;
	
	private ComparadorQuesitoFichaDto qualidade;
	
	private ComparadorQuesitoFichaDto conceito;
	
	private ComparadorQuesitoFichaDto ctc;
	
	private List<ComparadorQuesitoFichaDto> complementos;
	
	private char fichaSelecionada;
	
	private int percentualSimilaridade = 50;
	
	@PostConstruct
	public void init() throws NegocioException {
		Long idFichaA = getParameterLong("fichaA");
		Long idFichaB = getParameterLong("fichaB");
		Long tipoAvaliacaoId = getParameterLong("tipoAvaliacao");
		
		tipoAvaliacao = new TipoAvaliacao(tipoAvaliacaoId);
		resetFiltroConsulta();
		resetComparacao();
		
		if (idFichaA != 0 && idFichaB != 0 && tipoAvaliacaoId != 0) {
			try {
				fichaA = carregaFicha(idFichaA, tipoAvaliacaoId);
				fichaB = carregaFicha(idFichaB, tipoAvaliacaoId);
				comparaFichas();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	private void resetFiltroConsulta() {

		checkArea = 
		checkTipoSituacao =
		checkModalidade =
		checkNomePrograma = false;
		
		periodo = new PeriodoAvaliacao();
		area = new AreaAvaliacao();
		nomePrograma= "";
		tipoSituacao = new TipoSituacaoFichaPreenchida();
		modalidade = new ProgramaModalidade();
	}
	
	public void comparaFichas() {
		quesitos = diffCheckQuesitos();
		quesitosExcelencia = diffCheckQuesitosExcelencia();
		qualidade = diffCheckQualidade();
		conceito = diffCheckConceito();
		ctc = diffCheckCtc();
		complementos = diffCheckComplementos();
	}
	
	public void resetComparacao() {
		quesitos = 
		quesitosExcelencia = 
		complementos = null;
		
		qualidade =
		conceito =
		ctc = null;
	}
	
	public void selecaoFicha(ActionEvent e) {
		String opcao = getParameter("opcao");
		
		resetFiltroConsulta();
		fichaSelecionada = opcao.charAt(0);
	}
	
	public void selecionaFicha(ActionEvent e) {
		Long idTipo = getParameterLong("tipo");
		Long idFicha = getParameterLong("ficha");
		try {
			if (fichaSelecionada == 'A') {
				fichaA = carregaFicha(idFicha, idTipo);
			}
			if (fichaSelecionada == 'B') {
				fichaB = carregaFicha(idFicha, idTipo);
			}
		} catch (Exception ex) {
			addMensagemErroAjax("Ocorreu um erro ao carregar os dados da ficha selecionada", "mensagensConsulta");
			ex.printStackTrace();
		}
		resetComparacao();
	}
	
	public void consulta() {
		
		if (ValidatorUtil.isEmpty(tipoAvaliacao)) {
			ListaMensagemUtil.addMensagemErro("mensagensConsulta",String.format(MensagensArquitetura.CAMPO_OBRIGATORIO,"Tipo de avaliação"));
			return;
		}
		
		if (ValidatorUtil.isEmpty(periodo)) {
			ListaMensagemUtil.addMensagemErro("mensagensConsulta",String.format(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Período de avaliação"));
			return;
		}
		
		ListaMensagens erros = new ListaMensagens();
		if (checkArea && ValidatorUtil.isEmpty(area)) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Área de avaliação");
		}
		
		if (checkNomePrograma && ValidatorUtil.isEmpty(nomePrograma)) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Programa");
		}
		
		if (checkTipoSituacao && ValidatorUtil.isEmpty(tipoSituacao)) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Situação do preenchimento");
		}
		
		if (checkModalidade && ValidatorUtil.isEmpty(modalidade)) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Modalidade do programa");
		}
		
		if (!erros.isEmpty()) {
			ListaMensagemUtil.addMensagens("mensagensConsulta",erros);
			return;
		}
		
		tipoAvaliacaoId = tipoAvaliacao.getId(); 
		periodoId = periodo.getId(); 
		situacaoId = checkTipoSituacao ? tipoSituacao.getId() : 0;
		areaId = checkArea ? area.getId() : 0;
		nomeProgramaConsulta = checkNomePrograma ? nomePrograma : null;
		modalidadeId = checkModalidade ? modalidade.getId() : 0;
		
		controlador.setPaginacao(new PaginacaoListagem(1,10));
		carregaDadosListagem();
	}
	
	public void carregaDadosListagem() {
		List<Long> situacoes = situacaoId == 0 ? null :  Arrays.asList(situacaoId);
		List<Long> areas = areaId == 0 ? null :  Arrays.asList(areaId);
		if (tipoAvaliacaoId == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS) {
			fichas = fichaProgramaDao.findGeral(null, nomeProgramaConsulta, modalidadeId, periodoId, null, null, null, situacoes, null, areaId, false, false, false, false, controlador.getPaginacao());
		} else if (tipoAvaliacaoId == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS) {
			fichas = fichaPropostaDao.findGeral(null, nomeProgramaConsulta, periodoId, 0, modalidadeId, situacoes, 0, 0, 0, areas, false, null,controlador.getPaginacao());
		} else if (tipoAvaliacaoId == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER) {
			fichas = fichaMinterDinterDao.findGeral(null, nomeProgramaConsulta, periodoId, 0, modalidadeId, situacoes, 0, 0, 0, areas, false, controlador.getPaginacao());
		}
		
		if (ValidatorUtil.isEmpty(fichas))
			ListaMensagemUtil.addMensagemAviso("mensagensConsulta",MensagensArquitetura.BUSCA_SEM_RESULTADOS_2);
	}
	
	private AbstractFichaAvaliacao carregaFicha(long fichaId, long tipoAvaliacaoId) throws Exception {
		TipoAvaliacao tipoAval = new TipoAvaliacao(tipoAvaliacaoId);
		AbstractFichaAvaliacao ficha = null;
		
		if (tipoAval.isCursosNovos()){
			getGenericDao().checkExitencia(FichaAvaliacaoProposta.class,fichaId);
			ficha = getGenericDao().findByPrimaryKey(FichaAvaliacaoProposta.class, fichaId);
			
			long idProposta = ((FichaAvaliacaoProposta) ficha).getProposta().getId();
			((FichaAvaliacaoProposta) ficha).getProposta().setPropostasCurso(getDao(PropostaProgramaDao.class).findPropostasCurso(idProposta));
			((FichaAvaliacaoProposta) ficha).getProposta().setIntituicaoEnsino(getDao(PropostaInstituicaoEnsinoDao.class).findPrincipalByProposta(idProposta));
			for(PropostaCurso curso : ((FichaAvaliacaoProposta) ficha).getProposta().getPropostasCurso()){
				if(curso.getGrauAcademico().isMestradoAcademicoOrProfissional())
					ficha.setPossuiMestrado(true);
				
				if(curso.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
					ficha.setPossuiDoutorado(true);
			}
		} else if (tipoAval.isMinterDinter()) {
			getGenericDao().checkExitencia(FichaAvaliacaoMinterDinter.class,fichaId);
			ficha = getGenericDao().findByPrimaryKey(FichaAvaliacaoMinterDinter.class, fichaId);
			
			if(((FichaAvaliacaoMinterDinter) ficha).getProposta().getTipo().isMestrado())
				ficha.setPossuiMestrado(true);
			if(((FichaAvaliacaoMinterDinter) ficha).getProposta().getTipo().isDoutorado())
				ficha.setPossuiDoutorado(true);
		} else if (tipoAval.isPrograma()) {
			getGenericDao().checkExitencia(FichaAvaliacaoPrograma.class,fichaId);
			ficha = getGenericDao().findByPrimaryKey(FichaAvaliacaoPrograma.class, fichaId);
			
			long idPrograma = ((FichaAvaliacaoPrograma) ficha).getPrograma().getId();
			((FichaAvaliacaoPrograma) ficha).getPrograma().setIesPrincipal(getDao(ProgramaInstituicaoEnsinoDao.class).findIesPrincipalByProgramas(Arrays.asList(idPrograma)).get(idPrograma));
			((FichaAvaliacaoPrograma) ficha).getPrograma().setCursos(getDao(CursoDao.class).findAtivosByPrograma(idPrograma, true));
			for (Curso c : ((FichaAvaliacaoPrograma) ficha).getPrograma().getCursos()){
				if (c.getGrauAcademico().isDoutorado())
					ficha.setPossuiDoutorado(true);
				if (c.getGrauAcademico().isMestradoAcademicoOrProfissional())
					ficha.setPossuiMestrado(true);
			}
		}
		if(ficha != null) {
			helper.carregarDadosComplementares(ficha.getPreenchimentoFicha(),false);
			ficha.setEmReconsideracao(ValidatorUtil.isNotEmpty(ficha.getPreenchimentoFicha().getReconsideracao()));
		}
		return ficha;
	}
	
	private List<Pair<String,String>> diffChecker(String itemA, String itemB) {
		double percentualAceitacao = percentualSimilaridade/100.0;
		
		List<Pair<String,String>> pares = new ArrayList<Pair<String,String>>();
		
		log.debug("Inciando diff check de textos");
		
		String[] splitA = itemA.split("\\r?\\n");
		String[] splitB = itemB.split("\\r?\\n");
		
		log.debug("Texto 1: {}, Texto 2: {}",splitA.length, splitB.length);
		
		int i = 0, j = 0;
		
		while (i < splitA.length || j < splitB.length) {
			log.debug("Indice 1: {}, Indice 2: {}",i, j);
			
			String left = i < splitA.length ? splitA[i]+"\n" : "\n";
			String right = j < splitB.length ? splitB[j]+"\n" : "\n";
			
			FileCommandsVisitor fileCommandsVisitor = new FileCommandsVisitor();
			StringsComparator comparator = new StringsComparator(left, right);
			if (comparator.getScript().getLCSLength() > (Math.max(left.length(), right.length()) * percentualAceitacao)) {
				comparator.getScript().visit(fileCommandsVisitor);
				i++;
				j++;
			} else {
				if (i < splitA.length) {
					StringsComparator leftComparator = new StringsComparator(left, "\n");
					leftComparator.getScript().visit(fileCommandsVisitor);
					i++;
				} else {
					StringsComparator rightComparator = new StringsComparator("\n", right);
					rightComparator.getScript().visit(fileCommandsVisitor);
					j++;
				}
			}
			
			pares.add(new Pair<String, String>(fileCommandsVisitor.getLeft(), fileCommandsVisitor.getRight()));
		}
		
		return pares;
	}
	
	private List<ComparadorQuesitoFichaDto> diffCheckQuesitos() {
		List<ComparadorQuesitoFichaDto> quesitos = new ArrayList<ComparadorQuesitoFichaDto>();
		log.debug("Inciando diff check de quesitos");
		int i = 0, j = 0;
		while (i < fichaA.getPreenchimentoFicha().getPreenchimentoQuesitos().size() || j < fichaB.getPreenchimentoFicha().getPreenchimentoQuesitos().size()) {
			log.debug("Indice Quesito 1: {}, Indice Quesito 2: {}",i, j);
			
			FichaPreenchidaQuesito left = i < fichaA.getPreenchimentoFicha().getPreenchimentoQuesitos().size() ? fichaA.getPreenchimentoFicha().getPreenchimentoQuesitos().get(i) : null;
			FichaPreenchidaQuesito right = j < fichaB.getPreenchimentoFicha().getPreenchimentoQuesitos().size() ? fichaB.getPreenchimentoFicha().getPreenchimentoQuesitos().get(j) : null;
			
			String apreciacaoLeft = left != null && left.getApreciacao() != null ? left.getApreciacao() : "";
			String apreciacaoRight = right != null && right.getApreciacao() != null ? right.getApreciacao() : "";
			
			List<Pair<String,String>> apreciacao = diffChecker(apreciacaoLeft, apreciacaoRight);
			
			String reconsideracaoLeft = left != null && left.getApreciacaoReconsideracao() != null ? left.getApreciacaoReconsideracao() : "";
			String reconsideracaoRight = right != null && right.getApreciacaoReconsideracao() != null ? right.getApreciacaoReconsideracao() : "";
			
			List<Pair<String,String>> reconsideracao = diffChecker(reconsideracaoLeft, reconsideracaoRight);
			
			ComparadorQuesitoFichaDto dto = new ComparadorQuesitoFichaDto();
			dto.setTituloLeft(left != null ? left.getQuesitoFicha().getNome() : "");
			dto.setTituloRight(right != null ? right.getQuesitoFicha().getNome() : "");
			dto.setApreciacao(apreciacao);
			dto.setReconsideracao(reconsideracao);
			
			quesitos.add(dto);
			i++; j++;
		}
		
		return quesitos;
	}
	
	private List<ComparadorQuesitoFichaDto> diffCheckQuesitosExcelencia() {
		List<ComparadorQuesitoFichaDto> quesitos = new ArrayList<ComparadorQuesitoFichaDto>();
		log.debug("Inciando diff check de quesitos de excelencia");
		int i = 0, j = 0;
		while (i < fichaA.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia().size() || j < fichaB.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia().size()) {
			log.debug("Indice Quesito 1: {}, Indice Quesito 2: {}",i, j);
			
			FichaPreenchidaQuesito left = i < fichaA.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia().size() ? fichaA.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia().get(i) : null;
			FichaPreenchidaQuesito right = j < fichaB.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia().size() ? fichaB.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia().get(j) : null;
			
			String apreciacaoLeft = left != null && left.getApreciacao() != null ? left.getApreciacao() : "";
			String apreciacaoRight = right != null && right.getApreciacao() != null ? right.getApreciacao() : "";
			
			List<Pair<String,String>> apreciacao = diffChecker(apreciacaoLeft, apreciacaoRight);
			
			String reconsideracaoLeft = left != null && left.getApreciacaoReconsideracao() != null ? left.getApreciacaoReconsideracao() : "";
			String reconsideracaoRight = right != null && right.getApreciacaoReconsideracao() != null ? right.getApreciacaoReconsideracao() : "";
			
			List<Pair<String,String>> reconsideracao = diffChecker(reconsideracaoLeft, reconsideracaoRight);
			
			ComparadorQuesitoFichaDto dto = new ComparadorQuesitoFichaDto();
			dto.setTituloLeft(left != null ? left.getQuesitoFicha().getNome() : "");
			dto.setTituloRight(right != null ? right.getQuesitoFicha().getNome() : "");
			dto.setApreciacao(apreciacao);
			dto.setReconsideracao(reconsideracao);
			
			quesitos.add(dto);
			i++; j++;
		}
		
		return quesitos;
	}
	
	private ComparadorQuesitoFichaDto diffCheckQualidade() {
		log.debug("Inciando diff check de qualidade dos dados");
		
		String apreciacaoLeft = fichaA.getPreenchimentoFicha().getQualidadeDados() != null ? fichaA.getPreenchimentoFicha().getQualidadeDados() : "";
		String apreciacaoRight = fichaB.getPreenchimentoFicha().getQualidadeDados() != null ? fichaB.getPreenchimentoFicha().getQualidadeDados() : "";
		
		List<Pair<String,String>> apreciacao = diffChecker(apreciacaoLeft, apreciacaoRight);
		
		String reconsideracaoLeft = fichaA.getPreenchimentoFicha().getReconsideracao() != null && fichaA.getPreenchimentoFicha().getReconsideracao().getQualidadeDados() != null 
				? fichaA.getPreenchimentoFicha().getReconsideracao().getQualidadeDados() : "";
		String reconsideracaoRight = fichaB.getPreenchimentoFicha().getReconsideracao() != null && fichaB.getPreenchimentoFicha().getReconsideracao().getQualidadeDados() != null 
				? fichaB.getPreenchimentoFicha().getReconsideracao().getQualidadeDados() : "";
		
		List<Pair<String,String>> reconsideracao = diffChecker(reconsideracaoLeft, reconsideracaoRight);
		
		ComparadorQuesitoFichaDto dto = new ComparadorQuesitoFichaDto();
		dto.setApreciacao(apreciacao);
		dto.setReconsideracao(reconsideracao);
			
		return dto;
	}
	
	private ComparadorQuesitoFichaDto diffCheckConceito() {
		log.debug("Inciando diff check de conceito");
		
		String apreciacaoLeft = fichaA.getPreenchimentoFicha().getConceitoNota() != null ? fichaA.getPreenchimentoFicha().getConceitoNota() : "";
		String apreciacaoRight = fichaB.getPreenchimentoFicha().getConceitoNota() != null ? fichaB.getPreenchimentoFicha().getConceitoNota() : "";
		
		List<Pair<String,String>> apreciacao = diffChecker(apreciacaoLeft, apreciacaoRight);
		
		String reconsideracaoLeft = fichaA.getPreenchimentoFicha().getReconsideracao() != null && fichaA.getPreenchimentoFicha().getReconsideracao().getJustificativa() != null 
				? fichaA.getPreenchimentoFicha().getReconsideracao().getJustificativa() : "";
		String reconsideracaoRight = fichaB.getPreenchimentoFicha().getReconsideracao() != null && fichaB.getPreenchimentoFicha().getReconsideracao().getJustificativa() != null 
				? fichaB.getPreenchimentoFicha().getReconsideracao().getJustificativa() : "";
		
		List<Pair<String,String>> reconsideracao = diffChecker(reconsideracaoLeft, reconsideracaoRight);
		
		ComparadorQuesitoFichaDto dto = new ComparadorQuesitoFichaDto();
		dto.setApreciacao(apreciacao);
		dto.setReconsideracao(reconsideracao);
			
		return dto;
	}
	
	private ComparadorQuesitoFichaDto diffCheckCtc() {
		log.debug("Inciando diff check do CTC");
		
		String apreciacaoLeft = fichaA.getPreenchimentoFicha().getJustificativaCtc() != null ? fichaA.getPreenchimentoFicha().getJustificativaCtc() : "";
		String apreciacaoRight = fichaB.getPreenchimentoFicha().getJustificativaCtc() != null ? fichaB.getPreenchimentoFicha().getJustificativaCtc() : "";
		
		List<Pair<String,String>> apreciacao = diffChecker(apreciacaoLeft, apreciacaoRight);
		
		String reconsideracaoLeft = fichaA.getPreenchimentoFicha().getReconsideracao() != null && fichaA.getPreenchimentoFicha().getReconsideracao().getJustificativaCtc() != null 
				? fichaA.getPreenchimentoFicha().getReconsideracao().getJustificativaCtc() : "";
		String reconsideracaoRight = fichaB.getPreenchimentoFicha().getReconsideracao() != null && fichaB.getPreenchimentoFicha().getReconsideracao().getJustificativaCtc() != null 
				? fichaB.getPreenchimentoFicha().getReconsideracao().getJustificativaCtc() : "";
		
		List<Pair<String,String>> reconsideracao = diffChecker(reconsideracaoLeft, reconsideracaoRight);
		
		ComparadorQuesitoFichaDto dto = new ComparadorQuesitoFichaDto();
		dto.setApreciacao(apreciacao);
		dto.setReconsideracao(reconsideracao);
			
		return dto;
	}
	
	private List<ComparadorQuesitoFichaDto> diffCheckComplementos() {
		List<ComparadorQuesitoFichaDto> complementos = new ArrayList<ComparadorQuesitoFichaDto>();
		log.debug("Inciando diff check de complemento");
		int i = 0, j = 0;
		while (i < fichaA.getPreenchimentoFicha().getConteudoMetadados().size() || j < fichaB.getPreenchimentoFicha().getConteudoMetadados().size()) {
			log.debug("Indice Quesito 1: {}, Indice Quesito 2: {}",i, j);
			
			FichaAvaliacaoPreencMetadado left = i < fichaA.getPreenchimentoFicha().getConteudoMetadados().size() ? fichaA.getPreenchimentoFicha().getConteudoMetadados().get(i) : null;
			FichaAvaliacaoPreencMetadado right = j < fichaB.getPreenchimentoFicha().getConteudoMetadados().size() ? fichaB.getPreenchimentoFicha().getConteudoMetadados().get(j) : null;
			
			String apreciacaoLeft = left != null && left.getConteudo() != null ? left.getConteudo() : "";
			String apreciacaoRight = right != null && right.getConteudo() != null ? right.getConteudo() : "";
			
			List<Pair<String,String>> apreciacao = diffChecker(apreciacaoLeft, apreciacaoRight);
			
			ComparadorQuesitoFichaDto dto = new ComparadorQuesitoFichaDto();
			dto.setTituloLeft(left != null ? left.getDetalhe().getDescricao() : "");
			dto.setTituloRight(right != null ? right.getDetalhe().getDescricao() : "");
			dto.setApreciacao(apreciacao);
			
			complementos.add(dto);
			i++; j++;
		}
		
		return complementos;
	}
	
	public List<SelectItem> getTiposAvaliacao(){
		List<TipoAvaliacao> tipos = tipoAvaliacaoDao.findAll();
		return ComboBoxUtil.toSelectItens(tipos, "id", "nmTipoAvaliacao");
	}
	
	public List<SelectItem> getSituacoesFicha(){
		List<TipoSituacaoFichaPreenchida> tiposSituacao = getGenericDao().findAll(TipoSituacaoFichaPreenchida.class);
		return ComboBoxUtil.toSelectItens(tiposSituacao, "id", "descricao");
	}
	
	public List<SelectItem> getPeriodosAvaliacao() {
		List<PeriodoAvaliacao> periodos = periodoAvaliacaoDao.findPeriodoAvaliacao(tipoAvaliacao.getId(), TipoEtapa.AVALIACAO, 0);
		return ComboBoxUtil.toSelectItens(periodos, "id", "nmPeriodoAvaliacao");
	}
	
	public List<SelectItem> getAreasAvaliacao() {
		List<AreaAvaliacao> areasAvaliacoa = areaAvaliacaoDao.findAllAtivos();
		return ComboBoxUtil.toSelectItens(areasAvaliacoa, "id", "nome");
	}
	
	public List<SelectItem> getModalidades() {
		return ComboBoxUtil.toSelectItens(getGenericDao().findAll(ProgramaModalidade.class), "id", "nome");
	}
	
	public int getPercentualSimilaridade() {
		return percentualSimilaridade;
	}

	public void setPercentualSimilaridade(int percentualSimilaridade) {
		this.percentualSimilaridade = percentualSimilaridade;
	}

	public List<AbstractFichaAvaliacao> getFichas() {
		return fichas;
	}

	public void setFichas(List<AbstractFichaAvaliacao> fichas) {
		this.fichas = fichas;
	}

	public TipoAvaliacao getTipoAvaliacao() {
		return tipoAvaliacao;
	}

	public void setTipoAvaliacao(TipoAvaliacao tipoAvaliacao) {
		this.tipoAvaliacao = tipoAvaliacao;
	}

	public PeriodoAvaliacao getPeriodo() {
		return periodo;
	}

	public void setPeriodo(PeriodoAvaliacao periodo) {
		this.periodo = periodo;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public TipoSituacaoFichaPreenchida getTipoSituacao() {
		return tipoSituacao;
	}

	public void setTipoSituacao(TipoSituacaoFichaPreenchida tipoSituacao) {
		this.tipoSituacao = tipoSituacao;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public boolean isCheckNomePrograma() {
		return checkNomePrograma;
	}

	public void setCheckNomePrograma(boolean checkNomePrograma) {
		this.checkNomePrograma = checkNomePrograma;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public boolean isCheckTipoSituacao() {
		return checkTipoSituacao;
	}

	public void setCheckTipoSituacao(boolean checkTipoSituacao) {
		this.checkTipoSituacao = checkTipoSituacao;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public AbstractFichaAvaliacao getFichaA() {
		return fichaA;
	}

	public void setFichaA(AbstractFichaAvaliacao fichaA) {
		this.fichaA = fichaA;
	}

	public AbstractFichaAvaliacao getFichaB() {
		return fichaB;
	}

	public void setFichaB(AbstractFichaAvaliacao fichaB) {
		this.fichaB = fichaB;
	}
	
	public List<ComparadorQuesitoFichaDto> getQuesitos() {
		return quesitos;
	}

	public List<ComparadorQuesitoFichaDto> getQuesitosExcelencia() {
		return quesitosExcelencia;
	}

	public void setQuesitosExcelencia(List<ComparadorQuesitoFichaDto> quesitosExcelencia) {
		this.quesitosExcelencia = quesitosExcelencia;
	}

	public ComparadorQuesitoFichaDto getQualidade() {
		return qualidade;
	}

	public void setQualidade(ComparadorQuesitoFichaDto qualidade) {
		this.qualidade = qualidade;
	}

	public ComparadorQuesitoFichaDto getConceito() {
		return conceito;
	}

	public void setConceito(ComparadorQuesitoFichaDto conceito) {
		this.conceito = conceito;
	}

	public ComparadorQuesitoFichaDto getCtc() {
		return ctc;
	}

	public void setCtc(ComparadorQuesitoFichaDto ctc) {
		this.ctc = ctc;
	}

	public List<ComparadorQuesitoFichaDto> getComplementos() {
		return complementos;
	}

	public void setComplementos(List<ComparadorQuesitoFichaDto> complementos) {
		this.complementos = complementos;
	}

	public void setQuesitos(List<ComparadorQuesitoFichaDto> quesitos) {
		this.quesitos = quesitos;
	}

	public ControladorPaginacaoListagem getControlador() {
		return controlador;
	}

	public void setControlador(ControladorPaginacaoListagem controlador) {
		this.controlador = controlador;
	}

	/*
	 * https://itsallbinary.com/compare-files-side-by-side-and-hightlight-diff-using-java-apache-commons-text-diff-myers-algorithm/
	 * 
	 * Custom visitor for file comparison which stores comparison & also generates
	 * HTML in the end.
	 */
	private class FileCommandsVisitor implements CommandVisitor<Character> {
		
		// Spans with red & green highlights to put highlighted characters in HTML
		private static final String DELETION = "<span style=\"background-color: #FB504B\">${text}</span>";
		private static final String INSERTION = "<span style=\"background-color: #45EA85\">${text}</span>";
		
		private String left = "";
		private String right = "";
		
		@Override
		public void visitKeepCommand(Character c) {
			// For new line use <br/> so that in HTML also it shows on next line.
			String toAppend = "\n".equals("" + c) ? "<br/>" : "" + c;
			// KeepCommand means c present in both left & right. So add this to both without
			// any
			// highlight.
			left = left + toAppend;
			right = right + toAppend;
		}
		
		@Override
		public void visitInsertCommand(Character c) {
			// For new line use <br/> so that in HTML also it shows on next line.
			String toAppend = "\n".equals("" + c) ? "<br/>" : "" + c;
			// InsertCommand means character is present in right file but not in left. Show
			// with green highlight on right.
			right = right + INSERTION.replace("${text}", "" + toAppend);
		}
		
		@Override
		public void visitDeleteCommand(Character c) {
			// For new line use <br/> so that in HTML also it shows on next line.
			String toAppend = "\n".equals("" + c) ? "<br/>" : "" + c;
			// DeleteCommand means character is present in left file but not in right. Show
			// with red highlight on left.
			left = left + DELETION.replace("${text}", "" + toAppend);
		}
		
		public void generateHTML() throws IOException {
			
			// Get template & replace placeholders with left & right variables with actual
			// comparison
			String template = FileUtils.readFileToString(new File("difftemplate.html"), "utf-8");
			String out1 = template.replace("${left}", left);
			String output = out1.replace("${right}", right);
			// Write file to disk.
			FileUtils.write(new File("finalDiff.html"), output, "utf-8");
			System.out.println("HTML diff generated.");
		}
		
		public String getLeft() {
			return left;
		}
		
		public String getRight() {
			return right;
		}
		
	}
}

