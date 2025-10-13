package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import javax.ejb.EJB;
import javax.inject.Inject;
import javax.inject.Named;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.DocumentoAvaliacaoAreaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DocumentoAvaliacaoArea;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.ReconsideracaoDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.helper.FichaAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPreenchimentoFicha;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorRelatorioFichaRecomendacao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.minter_dinter.dao.DiligenciaPciDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DiligenciaPci;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaSituacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

/**
 * Responsável por centralizar o processo de visualização do preenchimento das fichas de avaliação
 * 
 * @author taeko
 *
 */
@Named
@ViewScoped
public class VisualizacaoAvaliacaoMBean extends AbstractPreenchimentoFichaMBean {

	private boolean exibirHistoricoFicha;

	private boolean permiteProReitorVerReconsideracao = true ;

	private boolean gestorDavVerNotaCTC = true;

	private DocumentoAvaliacaoArea relatorioArea;

	private DocumentoAvaliacaoArea relatorioAreaReconsideracao;

	private Future<SucupiraTempFile> result;

	private SucupiraTempFile arquivo;

	private boolean erroRelatorio;

	private boolean existeDiligenciaAvaliacao;

	private FichaAvaliacaoProposta informacoesFichaProposta;

	private FichaAvaliacaoPrograma informacoesFichaPrograma;

	@EJB
	private ProcessadorRelatorioFichaRecomendacao processadorRelatorio;

	@EJB
	private ProcessadorPreenchimentoFicha processador;

	@Inject
	private FichaAvaliacaoHelper fichaAvaliacaohelper;

	private String situacaoAvaliacaoPrograma;

	private List<AbstractDiligencia> diligencias;

	private boolean propostaSuspensa;

	private List<DiligenciaPci> diligenciasPci;

	private TipoAvaliacao tipoAval;
	
	private List<PropostaSituacaoMinterDinter> diligenciasTecnicasSituacao;
	
	private List<PropostaSituacaoMinterDinter> diligenciasDocumentalSituacao;
	
	private boolean possuiDiligenciaTecnica;
	
	private boolean possuiDiligenciaDocumental;
	

	public String visualizar(AbstractFichaAvaliacao ficha) throws DAOException, ConfiguracaoAmbienteException, ServicoDocumentosException, IOException{

		informacoesFichaProposta = new FichaAvaliacaoProposta();

		exibirHistoricoFicha = permiteExibirHistorico(false);

		if (ficha.isAvaliacaoCursosNovos()){
			getGenericDao().checkExitencia(FichaAvaliacaoProposta.class,ficha.getId());
			ficha = getGenericDao().findByPrimaryKey(FichaAvaliacaoProposta.class, ficha.getId());
		} else if (ficha.isAvaliacaoMinterDinter()) {
			getGenericDao().checkExitencia(FichaAvaliacaoMinterDinter.class,ficha.getId());
			ficha = getGenericDao().findByPrimaryKey(FichaAvaliacaoMinterDinter.class, ficha.getId());
		} else if (ficha.isAvaliacaoPrograma()) {
			getGenericDao().checkExitencia(FichaAvaliacaoPrograma.class,ficha.getId());
			ficha = getGenericDao().findByPrimaryKey(FichaAvaliacaoPrograma.class, ficha.getId());
			relatorioArea = getDao(DocumentoAvaliacaoAreaDao.class).findByPeriodoAreaAvaliacao(ficha.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().getPeriodoAvaliacao().getId(), 
					ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().getArea().getId(), TipoEtapa.AVALIACAO);
			if (fichaAvaliacaohelper.mostraRelatorioAreaReconsideracao(ficha))
				relatorioAreaReconsideracao = getDao(DocumentoAvaliacaoAreaDao.class).findByPeriodoAreaAvaliacao(ficha.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().getPeriodoAvaliacao().getId(), 
						ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().getArea().getId(), TipoEtapa.RECONSIDERACAO);

			informacoesFichaProposta = getDao(FichaAvaliacaoPropostaDao.class).findByIdPrograma(ficha.getPrograma().getId());
			if (ValidatorUtil.isNotEmpty(informacoesFichaProposta)) {
				informacoesFichaProposta.setProposta(getGenericDao().findByPrimaryKey(PropostaPrograma.class, informacoesFichaProposta.getProposta().getId()));
				informacoesFichaProposta.setRecursos(getDao(RecursoAvaliacaoPropostaDao.class).findByPrograma(ficha.getPrograma().getId()));
			}

			if (relatorioArea != null)
				relatorioArea.setArquivo(BeanUtil.getBean(ArquivoMBean.class).getArquivo(relatorioArea.getIdDocumento()));

			if (relatorioAreaReconsideracao != null)
				relatorioAreaReconsideracao.setArquivo(BeanUtil.getBean(ArquivoMBean.class).getArquivo(relatorioAreaReconsideracao.getIdDocumento()));
		}

		ficha.getPreenchimentoFicha().setVisualizacao(true);
		super.carregaDadosFichaAreaAvaliacao(ficha);
		super.carregarDadosComplementares(false);

		processador.registrarVisualizacaoLupa(ficha);

		return null;
	}

	@SuppressWarnings("unlikely-arg-type")
	public void visualizar() throws ConfiguracaoAmbienteException, DAOException, ServicoDocumentosException, IOException{
		Long idFicha = getParameterLong("idFicha");
		Long idTipoAvaliacao = getParameterLong("idTipoAvaliacao");
		boolean isPublico = false;
		situacaoAvaliacaoPrograma = "";

		if (isExisteParametro("publico"))
			isPublico = getParameterBoolean("publico");

		exibirHistoricoFicha = permiteExibirHistorico(isPublico);

		getGenericDao().checkExitencia(TipoAvaliacao.class, idTipoAvaliacao);

		tipoAval = new TipoAvaliacao(idTipoAvaliacao);
		AbstractFichaAvaliacao abstractFicha = null;
		if (tipoAval.isCursosNovos()){
			getGenericDao().checkExitencia(FichaAvaliacaoProposta.class,idFicha);
			abstractFicha = getGenericDao().findByPrimaryKey(FichaAvaliacaoProposta.class, idFicha);

			FichaAvaliacaoProposta isSuspensaFicha = getGenericDao().findByPrimaryKey(FichaAvaliacaoProposta.class, idFicha);
			propostaSuspensa = isSuspensaFicha.getProposta().isSuspensa();

		} else if (tipoAval.isMinterDinter()) {
			getGenericDao().checkExitencia(FichaAvaliacaoMinterDinter.class,idFicha);
			abstractFicha = getGenericDao().findByPrimaryKey(FichaAvaliacaoMinterDinter.class, idFicha);
			diligenciasPci = getDao(DiligenciaPciDao.class).findDiligenciasProjeto(((FichaAvaliacaoMinterDinter) abstractFicha).getProposta().getId());
			
			diligenciasTecnicasSituacao = new ArrayList<PropostaSituacaoMinterDinter>();
			List<Long> tiposTecnica = new ArrayList<>();
			tiposTecnica.add(TipoSituacaoProjeto.DILIGENCIA_TECNICA_JUSTIFICATIVA_CRIACAO);
			tiposTecnica.add(TipoSituacaoProjeto.DILIGENCIA_TECNICA_JUSTIFICATIVA_RESPOSTA);
			diligenciasTecnicasSituacao = getDao(PropostaSituacaoMinterDinterDao.class).findHistoricoWithDocumentoByProjetoAndTipos(((FichaAvaliacaoMinterDinter) abstractFicha).getProposta().getId(), tiposTecnica);
			if(ValidatorUtil.isNotEmpty(diligenciasTecnicasSituacao)) {
				possuiDiligenciaTecnica = true;
			}
			diligenciasDocumentalSituacao = new ArrayList<PropostaSituacaoMinterDinter>();
			List<Long> tiposDocumental = new ArrayList<>();
			tiposDocumental.add(TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_JUSTIFICATIVA_CRIACAO);
			tiposDocumental.add(TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_JUSTIFICATIVA_RESPOSTA);
			diligenciasDocumentalSituacao = getDao(PropostaSituacaoMinterDinterDao.class).findHistoricoWithDocumentoByProjetoAndTipos(((FichaAvaliacaoMinterDinter) abstractFicha).getProposta().getId(), tiposDocumental);
			if(ValidatorUtil.isNotEmpty(diligenciasDocumentalSituacao)) {
				possuiDiligenciaDocumental = true;
			}
		} else if (tipoAval.isPrograma()) {
			getGenericDao().checkExitencia(FichaAvaliacaoPrograma.class,idFicha);
			abstractFicha = getGenericDao().findByPrimaryKey(FichaAvaliacaoPrograma.class, idFicha);
			if (ValidatorUtil.isNotEmpty(abstractFicha.getPreenchimentoFicha().getReconsideracao()))
				abstractFicha.getPreenchimentoFicha().getReconsideracao().setDocumentos(getGenericDao().findByField(ReconsideracaoDocumento.class, "reconsideracao.id", abstractFicha.getPreenchimentoFicha().getReconsideracao().getId()));

			relatorioArea = getDao(DocumentoAvaliacaoAreaDao.class).findByPeriodoAreaAvaliacao(abstractFicha.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().getPeriodoAvaliacao().getId(), 
					abstractFicha.getPreenchimentoFicha().getFichaAreaAvaliacao().getArea().getId(), TipoEtapa.AVALIACAO);

			if (fichaAvaliacaohelper.mostraRelatorioAreaReconsideracao(abstractFicha))
				relatorioAreaReconsideracao = getDao(DocumentoAvaliacaoAreaDao.class).findByPeriodoAreaAvaliacao(abstractFicha.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().getPeriodoAvaliacao().getId(), 
						abstractFicha.getPreenchimentoFicha().getFichaAreaAvaliacao().getArea().getId(), TipoEtapa.RECONSIDERACAO);

			informacoesFichaProposta = getDao(FichaAvaliacaoPropostaDao.class).findByIdPrograma(abstractFicha.getPrograma().getId());
			if (ValidatorUtil.isNotEmpty(informacoesFichaProposta)) {
				informacoesFichaProposta.setProposta(getGenericDao().findByPrimaryKey(PropostaPrograma.class, informacoesFichaProposta.getProposta().getId()));
				informacoesFichaProposta.setRecursos(getDao(RecursoAvaliacaoPropostaDao.class).findRecursoPrograma(abstractFicha.getPrograma().getId()));
			}

			informacoesFichaPrograma = getDao(FichaAvaliacaoProgramaDao.class).findFichaRecursoByIdPrograma(abstractFicha.getPrograma().getId());
			if (ValidatorUtil.isNotEmpty(informacoesFichaPrograma)) {
				informacoesFichaPrograma.setPrograma(getGenericDao().findByPrimaryKey(Programa.class, informacoesFichaPrograma.getPrograma().getId()));
				informacoesFichaPrograma.setRecursos(getDao(RecursoAvaliacaoProgramaDao.class).findByPrograma(abstractFicha.getPrograma().getId()));
			}

			if (relatorioArea != null)
				relatorioArea.setArquivo(BeanUtil.getBean(ArquivoMBean.class).getArquivo(relatorioArea.getIdDocumento()));

			if (relatorioAreaReconsideracao != null)
				relatorioAreaReconsideracao.setArquivo(BeanUtil.getBean(ArquivoMBean.class).getArquivo(relatorioAreaReconsideracao.getIdDocumento()));
		}


		//se for ficha de cursos novos ele verifica se a fase é a que o pro-reitor pode ver 
		if (getUsuarioLogado().proReitor() && tipoAval.isCursosNovos()) {
			if ((abstractFicha.getSituacaoEntidade().equals("Solicitado Reconsideração"))
					|| (abstractFicha.getSituacaoEntidade().equals("Homologada Reconsideração pela Pró-Reitoria"))
					|| (abstractFicha.getSituacaoEntidade().equals("Pendente Avaliação da Reconsideração"))
					|| (abstractFicha.getSituacaoEntidade().equals("Reconsideração Analisada pela Área"))
					|| (abstractFicha.getSituacaoEntidade().equals("Pendente Análise da Reconsideração pelo CTC"))
					|| (abstractFicha.getSituacaoEntidade().equals("Reconsideração Analisada pelo CTC-ES"))) {
				permiteProReitorVerReconsideracao = false;
			}else {
				permiteProReitorVerReconsideracao = true;
			}


		}


		abstractFicha.getPreenchimentoFicha().setVisualizacao(true);
		super.carregaDadosFichaAreaAvaliacao(abstractFicha);

		//se for ficha de programas ele verifica se a fase é a que o pro-reitor pode ver os dados de reconsideracao 
		if (ValidatorUtil.isNotEmpty(getUsuarioLogado().getProReitor()) && tipoAval.isPrograma()) {
			if ((obj.getSituacaoEntidade()
					.equals(TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO_DESC))
					|| (obj.getSituacaoEntidade()
							.equals(TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO_RECONSIDERACAO_DESC))
					|| (obj.getSituacaoEntidade()
							.equals(TipoSituacaoAvaliacaoPrograma.PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO_DESC))
					|| (obj.getSituacaoEntidade()
							.equals(TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_RECONSIDERACAO_DESC))
					|| (obj.getSituacaoEntidade()
							.equals(TipoSituacaoAvaliacaoPrograma.ESTORNADA_AVALIACAO_AREA_RECONSIDERACAO_DESC))
					|| (obj.getSituacaoEntidade()
							.equals(TipoSituacaoAvaliacaoPrograma.ESTORNADA_HOMOLOGACAO_CTC_RECONSIDERACAO_DESC))) {

				permiteProReitorVerReconsideracao = false;
			} else {

				permiteProReitorVerReconsideracao = true;
			}
		}

		super.carregarDadosComplementares(isPublico);
		processador.registrarVisualizacaoLupa(abstractFicha);

		if(isPublico || tipoAval.isCursosNovos()) {
			diligencias = getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByFichaPreencStatusTipoEtapa(obj.getPreenchimentoFicha().getId(), 
					Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA, null, SubtipoEtapa.ANALISE, null);
		}

		existeDiligenciaAvaliacao = ValidatorUtil.isNotEmpty(diligencias);

		if(tipoAval.isPrograma()){
			AvaliacaoPrograma avaliacao = getDao(AvaliacaoProgramaDao.class).findByProgramaPeriodo(abstractFicha.getPrograma().getId(), abstractFicha.getFicha().getEtapa().getPeriodoAvaliacao().getId());
			situacaoAvaliacaoPrograma = avaliacao.getSituacao().getTipo().getDescricao();
		}else {
			situacaoAvaliacaoPrograma="";
		}

	}

	public void gerarRelatorio() throws Exception{
		Long idFicha = getParameterLong("idFicha");
		Long idTipoAvaliacao = getParameterLong("idTipoAvaliacao");
		boolean isPublico = false;

		if (isExisteParametro("publico"))
			isPublico = getParameterBoolean("publico");

		if (ValidatorUtil.isNotEmpty(idTipoAvaliacao)){

			getGenericDao().checkExitencia(TipoAvaliacao.class, idTipoAvaliacao);

			TipoAvaliacao tipoAval = new TipoAvaliacao(idTipoAvaliacao);
			AbstractFichaAvaliacao abstractFicha = null;
			if (tipoAval.isCursosNovos()){
				getGenericDao().checkExitencia(FichaAvaliacaoProposta.class,idFicha);
				abstractFicha = getGenericDao().findByPrimaryKey(FichaAvaliacaoProposta.class, idFicha);
			} else if (tipoAval.isMinterDinter()) {
				getGenericDao().checkExitencia(FichaAvaliacaoMinterDinter.class,idFicha);
				abstractFicha = getGenericDao().findByPrimaryKey(FichaAvaliacaoMinterDinter.class, idFicha);
			} else if (tipoAval.isPrograma()) {
				getGenericDao().checkExitencia(FichaAvaliacaoPrograma.class,idFicha);
				abstractFicha = getGenericDao().findByPrimaryKey(FichaAvaliacaoPrograma.class, idFicha);
			}

			if (ValidatorUtil.isNotEmpty(abstractFicha)){
				addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de páginas a serem geradas.");
				setObj(abstractFicha);
				result = processadorRelatorio.gerarRelatorioFicha(abstractFicha, isPublico, getUsuarioRequisicao(isPublico), getAcessoCoordArea());
			}

		}
	}

	/**
	 * Método responsável por realizar o downlioad do pdf de ficha
	 * 
	 * @return
	 * @throws Exception
	 */
	public String realizarDownload() throws Exception{

		getCurrentResponse().setContentType("application/pdf");

		OutputStream out = getCurrentResponse().getOutputStream();

		byte[] buf = new byte[8192];

		try(InputStream is = new FileInputStream(arquivo)) {

			int c = 0;

			while((c = is.read(buf, 0, buf.length)) > 0){
				out.write(buf, 0, c);
				out.flush();
			}
		}

		String nome = "ficha_recomendacao";

		if(obj != null){
			if(isAvaliacaoCursosNovos()) {
				if(getFichaProposta().getProposta().getSituacao().getTipo().isHomologadaPelaProReitoria())
					nome = "comprovante";
				else
					nome = nome + "_proposta_" + getFichaProposta().getProposta().getNumero()+"_"+getFichaProposta().getProposta().getAno();
			}

			else if(isAvaliacaoMinterDinter())
				nome = nome + "_proposta_" + getFichaMinterDinter().getProposta().getNumeroProposta()+"_"+getFichaMinterDinter().getProposta().getAnoProposta();
			else if(isAvaliacaoPrograma())
				nome = nome + "_" + getFichaPrograma().getPrograma().getCodigo();
		}

		if(isAvaliacaoCursosNovos() && getFichaProposta().getProposta().getSituacao().getTipo().isHomologadaPelaProReitoria())
			nome = "comprovante";

		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + nome + ".pdf\""); 

		getFacesContext().responseComplete();

		return null;
	}

	/**
	 * Método responsável em verificar o término da geração de relatório
	 * 
	 * @return
	 * @throws Exception
	 */
	public boolean isRelatorioPronto() throws Exception{
		if(arquivo != null )
			return true;

		if(result != null && result.isDone()){

			try {
				arquivo =  result.get();
			} catch (CancellationException | InterruptedException | ExecutionException e) {
				result = null;
				erroRelatorio = true;
				throw new Exception(e);
			}

			result = null;
			return true;
		}else{
			return false;
		}
	}

	public boolean isLoadAtivo(){
		return result != null && !result.isDone();
	}

	private boolean permiteExibirHistorico(boolean isPublico){
		return (!isPublico && (getModuloObjAtual().isGestaoCursos()
				|| getModuloObjAtual().isGestaoMinterDinter() 
				|| getModuloObjAtual().isAvaliacaoProgramas()
				|| getModuloObjAtual().isPortalCoordenadorArea() 
				|| getModuloObjAtual().isPortalCtc()));
	}

	public boolean isExibirHistoricoFicha(){
		return exibirHistoricoFicha;
	}

	public DocumentoAvaliacaoArea getRelatorioArea(){
		return relatorioArea;
	}

	public DocumentoAvaliacaoArea getRelatorioAreaReconsideracao() {
		return relatorioAreaReconsideracao;
	}

	public boolean isExisteReconsideracao(){
		return ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getReconsideracao());
	}

	public boolean isExisteDiligencia(){
		return ValidatorUtil.isNotEmpty(diligencias);
	}

	public boolean isProReitor() {

		return ValidatorUtil.isEmpty(getUsuarioLogado().getProReitor());
	}

	public boolean isExisteReconsideracaoCTC(){
		return((isModuloCoordenadorArea() && ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getReconsideracao()) &&
				obj.getPreenchimentoFicha().getReconsideracao().getDataDisponivel() != null) 
				|| !isModuloCoordenadorArea() && ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getReconsideracao()));
	}

	public boolean isExibeParecerCTC(){
		boolean permiteVerReconsideracao = false;

		if(getUsuarioLogado().isUsuarioDav() && (ValidatorUtil.isNotEmpty(tipoAval) && tipoAval.isMinterDinter()) && ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getReconsideracao())
				&& ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getReconsideracao().getJustificativaCtc()))
			return true;

		if (ValidatorUtil.isNotEmpty(getUsuarioLogado().getProReitor()) && ValidatorUtil.isNotEmpty(tipoAval) && tipoAval.isAvaliacaoDeProgramas() == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS ) {
			if ((obj.getSituacaoEntidade()
					.equals(TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO_DESC))
					|| (obj.getSituacaoEntidade()
							.equals(TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO_RECONSIDERACAO_DESC))
					|| (obj.getSituacaoEntidade()
							.equals(TipoSituacaoAvaliacaoPrograma.PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO_DESC))
					|| (obj.getSituacaoEntidade()
							.equals(TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_RECONSIDERACAO_DESC))
					|| (obj.getSituacaoEntidade()
							.equals(TipoSituacaoAvaliacaoPrograma.ESTORNADA_AVALIACAO_AREA_RECONSIDERACAO_DESC))
					|| (obj.getSituacaoEntidade()
							.equals(TipoSituacaoAvaliacaoPrograma.ESTORNADA_HOMOLOGACAO_CTC_RECONSIDERACAO_DESC))) {
				permiteVerReconsideracao = false;
				permiteProReitorVerReconsideracao = false;
			} else {
				permiteVerReconsideracao = true;
				permiteProReitorVerReconsideracao = true;
			}
		}else {
			permiteVerReconsideracao = true;
			permiteProReitorVerReconsideracao = true;
		}

		if (permiteVerReconsideracao) {
			permiteProReitorVerReconsideracao = true;
			return (isModuloCoordenadorArea()
					&& ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getJustificativaCtc())
					&& obj.getPreenchimentoFicha().getDataDisponivel() != null
					&& !CalendarUtil.isPosteriorDataAtual(obj.getPreenchimentoFicha().getDataDisponivel()))
					|| !isModuloCoordenadorArea() && (ValidatorUtil
							.isNotEmpty(obj.getPreenchimentoFicha().getJustificativaCtc())
							|| ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getParecerPrimeiroRelator())
							|| ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getParecerSegundoRelator()));
		} else {
			permiteProReitorVerReconsideracao = false;
			return false;
		}	

	}

	public String calculaTendenciaDominanteQualidade() throws DAOException, NegocioException{
		if (isExibeTendenciaDominante()){
			return fichaAvaliacaohelper.calculaTendenciaDominanteQualidadeReconsideracao(obj.getPreenchimentoFicha().getPreenchimentoQualidade());
		}
		return " - ";
	}

	/**
	 * Método que permite que o usuário logado tenha acesso aos anexos associados ao programa.
	 * @return
	 */
	public boolean isPermiteVisualizarAnexo(){
		if(getModuloAtual() == Modulo.PORTAL_PRO_REITOR || getModuloAtual() == Modulo.PORTAL_COORDENADOR_PPG)
			return false;
		return true;
	}

	public boolean isExibeTendenciaDominante() throws DAOException{
		if(obj.isAvaliacaoCursosNovos())
			return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.TENDENCIA_DOMINANTE_PROPOSTA);
		else if(obj.isAvaliacaoMinterDinter())
			return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.TENDENCIA_DOMINANTE_MINTER_DINTER);
		else if(obj.isAvaliacaoPrograma())
			return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.TENDENCIA_DOMINANTE_PROGRAMA);
		else
			return false;
	}

	/**
	 * Retorna os anos que os cursos do programa avaliado receberam conceitos
	 * obs.: utilizar apenas quando na avaliação de programa
	 * 
	 * @return
	 */
	public List<Integer> getAnosCursoConceito(){
		List<Integer> anos = new ArrayList<Integer>();
		if(isAvaliacaoPrograma() && ValidatorUtil.isNotEmpty(getFichaPrograma().getPrograma().getCursos())){
			for (Curso c : getFichaPrograma().getPrograma().getCursos())
				if (ValidatorUtil.isNotEmpty(c.getAnoConceito())){
					for (Entry<Integer,CursoConceito> par : c.getAnoConceito().entrySet())
						if (!anos.contains(par.getKey()))
							anos.add(par.getKey());
				}
		}
		Collections.sort(anos);
		return anos;
	}
	
	public boolean tipoFichaMinterDinter() {
		

		Long idTipoAvaliacao = getParameterLong("idTipoAvaliacao");
		boolean ficha = false;


		if (ValidatorUtil.isNotEmpty(idTipoAvaliacao)){
			getGenericDao().checkExitencia(TipoAvaliacao.class, idTipoAvaliacao);
			TipoAvaliacao tipoAval = new TipoAvaliacao(idTipoAvaliacao);

            ficha = tipoAval.isMinterDinter();
		
		}
		return ficha;
		
		
		
		/*Long idFicha = getParameterLong("idFicha");
		AbstractFichaAvaliacao abstractFicha = null;
		abstractFicha = getGenericDao().findByPrimaryKey(FichaAvaliacaoMinterDinter.class, idFicha);
		if (ValidatorUtil.isNotEmpty(abstractFicha)) {
			return true;	
		}else {
			return false;
		}*/
	}
	
	
	public boolean emDiligenciaTecnica() throws DAOException {
		Long idFicha = getParameterLong("idFicha");
		AbstractFichaAvaliacao abstractFicha = null;
		abstractFicha = getGenericDao().findByPrimaryKey(FichaAvaliacaoMinterDinter.class, idFicha);
		PropostaMinterDinter proposta = ((FichaAvaliacaoMinterDinter) abstractFicha).getProposta();
		List<PropostaSituacaoMinterDinter> sitDiligencia = getGenericDao().findByFields(
				PropostaSituacaoMinterDinter.class, new String[] { "proposta.id", "tipo.id" },
				new Object[] { proposta.getId(), TipoSituacaoProjeto.EM_DILIGENCIA_TECNICA });

		if (ValidatorUtil.isNotEmpty(sitDiligencia))
			return true;

		return false;

	}

	public boolean emDiligenciaDocumental() throws DAOException {
		Long idFicha = getParameterLong("idFicha");
		AbstractFichaAvaliacao abstractFicha = null;
		abstractFicha = getGenericDao().findByPrimaryKey(FichaAvaliacaoMinterDinter.class, idFicha);
		PropostaMinterDinter proposta = ((FichaAvaliacaoMinterDinter) abstractFicha).getProposta();
		if (proposta.getSituacao().getTipo().isEmDiligenciaDocumental()
				|| proposta.getSituacao().getTipo().isDiligenciaDocumentalEnviadaProReitoria())
			return true;

		return false;
	}
	
	

	public boolean isMostraNotaProReitor() throws DAOException {
		return isHabilitaNotaCTC() || ValidatorUtil.isEmpty(getUsuarioLogado().getProReitor());
	}

	public boolean isPermiteProReitorVerReconsideracao() {
		return permiteProReitorVerReconsideracao;

	}

	public SucupiraTempFile getArquivo() {
		return arquivo;
	}

	public void setArquivo(SucupiraTempFile arquivo) {
		this.arquivo = arquivo;
	}

	public boolean isErroRelatorio() {
		return erroRelatorio;
	}

	public void setErroRelatorio(boolean erroRelatorio) {
		this.erroRelatorio = erroRelatorio;
	}

	public FichaAvaliacaoProposta getInformacoesFichaProposta() {
		return informacoesFichaProposta;
	}

	public void setInformacoesFichaProposta(FichaAvaliacaoProposta informacoesFichaProposta) {
		this.informacoesFichaProposta = informacoesFichaProposta;
	}

	public boolean getAcessoCoordArea(){
		return getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA;
	}

	public String getSituacaoAvaliacaoPrograma() {
		return situacaoAvaliacaoPrograma;
	}

	public void setSituacaoAvaliacaoPrograma(String situacaoAvaliacaoPrograma) {
		this.situacaoAvaliacaoPrograma = situacaoAvaliacaoPrograma;
	}

	public FichaAvaliacaoPrograma getInformacoesFichaPrograma() {
		return informacoesFichaPrograma;
	}

	public void setInformacoesFichaPrograma(FichaAvaliacaoPrograma informacoesFichaPrograma) {
		this.informacoesFichaPrograma = informacoesFichaPrograma;
	}

	public boolean isExisteDiligenciaAvaliacao() {
		return existeDiligenciaAvaliacao;
	}

	public void setExisteDiligenciaAvaliacao(boolean existeDiligenciaAvaliacao) {
		this.existeDiligenciaAvaliacao = existeDiligenciaAvaliacao;
	}

	public boolean isPropostaSuspensa() {
		return propostaSuspensa;
	}

	public void setPropostaSuspensa(boolean propostaSuspensa) {
		this.propostaSuspensa = propostaSuspensa;
	}

	public List<AbstractDiligencia> getDiligencias() {
		return diligencias;
	}

	public void setDiligencias(List<AbstractDiligencia> diligencias) {
		this.diligencias = diligencias;
	}

	public List<DiligenciaPci> getDiligenciasPci() {
		return diligenciasPci;
	}

	public void setDiligenciasPci(List<DiligenciaPci> diligenciasPci) {
		this.diligenciasPci = diligenciasPci;
	}

	public boolean isGestorDavVerNotaCTC() {
		return gestorDavVerNotaCTC;
	}

	public void setGestorDavVerNotaCTC(boolean gestorDavVerNotaCTC) {
		this.gestorDavVerNotaCTC = gestorDavVerNotaCTC;
	}


	public List<PropostaSituacaoMinterDinter> getDiligenciasTecnicasSituacao() {
		return diligenciasTecnicasSituacao;
	}

	public void setDiligenciasTecnicasSituacao(List<PropostaSituacaoMinterDinter> diligenciasTecnicasSituacao) {
		this.diligenciasTecnicasSituacao = diligenciasTecnicasSituacao;
	}

	public List<PropostaSituacaoMinterDinter> getDiligenciasDocumentalSituacao() {
		return diligenciasDocumentalSituacao;
	}

	public void setDiligenciasDocumentalSituacao(List<PropostaSituacaoMinterDinter> diligenciasDocumentalSituacao) {
		this.diligenciasDocumentalSituacao = diligenciasDocumentalSituacao;
	}

	public boolean isPossuiDiligenciaTecnica() {
		return possuiDiligenciaTecnica;
	}

	public void setPossuiDiligenciaTecnica(boolean possuiDiligenciaTecnica) {
		this.possuiDiligenciaTecnica = possuiDiligenciaTecnica;
	}

	public boolean isPossuiDiligenciaDocumental() {
		return possuiDiligenciaDocumental;
	}

	public void setPossuiDiligenciaDocumental(boolean possuiDiligenciaDocumental) {
		this.possuiDiligenciaDocumental = possuiDiligenciaDocumental;
	}

	
	

}
