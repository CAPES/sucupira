package br.gov.capes.sucupira.minter_dinter.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.commons.io.FilenameUtils;
import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.minter_dinter.dao.DiligenciaPciDao;
import br.gov.capes.sucupira.minter_dinter.dao.DocumentoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DiligenciaPci;
import br.gov.capes.sucupira.minter_dinter.dominio.DocumentoDiligenciaDocumentalMinterDinterDTO;
import br.gov.capes.sucupira.minter_dinter.dominio.DocumentoDiligenciaTecnicaMinterDinterDTO;
import br.gov.capes.sucupira.minter_dinter.dominio.DocumentoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaSituacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorAnexosProjetoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorDiligenciaPci;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProjetoMinterDinterHelper;

/**
 * MBean responsável pelos anexos do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@ConversationScoped
public class AnexosProjetoMinterDinterMBean extends AbstractCadastroProjetoMinterDinterMBean<PropostaMinterDinter> {

	private final static String FORM = "/gestao_minter_dinter/cadastro/formAnexosProjetoMinterDinter";
	
	private final static String FORM_PUBLICO = "/public/minter_dinter/formAnexosProjetoMinterDinter";
	
	@EJB
	private ProcessadorAnexosProjetoMinterDinter processador;
	
	@EJB
	private ProcessadorDiligenciaPci processadorDiligencia;
	
	@Inject
	private ProjetoMinterDinterHelper projetoHelper;

	@Inject
	private ProcessadorPropostaMinterDinter processadorPropostaMinterDinter;
	
	@EJB
	private ProcessadorPropostaMinterDinter processadorPropostas;
	
	/** Indica o arquivo anexado para carta de encaminhamento */
	private UploadedFile anexoCartaEncaminhamento;
	
	/** Indica o arquivo anexado para compromisso da ies promotora */
	private UploadedFile anexoCompromissoIesPromotora;
	
	/** Indica o arquivo anexado para compromisso da ies receptora */
	private UploadedFile anexoCompromissoIesReceptora;
	
	/** Indica o arquivo anexado para o plano acadêmico */
	private UploadedFile anexoPlanoAcademico;
	
	/** Indica o arquivo anexado do documento firmado entre receptora e promotora */
	private UploadedFile anexoFirmadoReceptoraPromotora;
	
	/** Indica um dos arquivos anexados em outros */
	private UploadedFile anexoOutros1;
	
	/** Indica um dos arquivos anexados em outros */
	private UploadedFile anexoOutros2;
	
	/** Indica um dos arquivos anexados em outros */
	private UploadedFile anexoOutros3;
	
	/** Responsável pelas operações referente aos arquivos */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Documento referente à carta de encaminhamento */
	private DocumentoMinterDinter docCartaEncaminhamento;
	
	/** Documento referente ao compromisso da ies promotora */
	private DocumentoMinterDinter docCompromissoIesPromotora;
	
	/** Documento referente ao compromisso da ies receptora */
	private DocumentoMinterDinter docCompromissoIesReceptora;
	
	/** Documento referente ao plano acadêmico */
	private DocumentoMinterDinter docPlanoAcademico;
	
	/** Documento firmado entre receptora e promotora */
	private DocumentoMinterDinter docFirmadoReceptoraPromotora;
	
	/** Documento referente a outros */
	private DocumentoMinterDinter docOutros1;
	
	/** Documento referente a outros */
	private DocumentoMinterDinter docOutros2;
	
	/** Documento referente a outros */
	private DocumentoMinterDinter docOutros3;

	private UploadedFile anexoDiligencia;
	
	private String justificativaDiligencia;
	
	private UploadedFile anexoDiligenciaDocumental;

	private UploadedFile anexoDiligenciaTecnica;

	private Arquivo arquivoDiligenciaDocumental;

	private Arquivo arquivoDiligenciaTecnica;

	private DiligenciaPci diligenciaDocumentalPci;

	private DocumentoDiligenciaTecnicaMinterDinterDTO diligenciaTecnicaPci;
	
	private DocumentoDiligenciaDocumentalMinterDinterDTO diligenciaDocPci;

	private DocumentoMinterDinter docCurriculoCoordenador;
	
	private UploadedFile anexoCurriculoCoordenador;
	
	private DocumentoMinterDinter docLiberacaoAlunos;
	
	private UploadedFile anexoLiberacaoAlunos;
	
	private List<PropostaMinterDinter> diligencias;
	private List<PropostaSituacaoMinterDinter> diligenciaTecnicaList;

	
	private void reset(){
		 docCartaEncaminhamento = new DocumentoMinterDinter();
		 docCompromissoIesPromotora = new DocumentoMinterDinter();
		 docCompromissoIesReceptora = new DocumentoMinterDinter();
		 docFirmadoReceptoraPromotora = new DocumentoMinterDinter();
		 docLiberacaoAlunos = new DocumentoMinterDinter();
		 docCurriculoCoordenador = new DocumentoMinterDinter();
		 docPlanoAcademico = new DocumentoMinterDinter();
		 docOutros1 = new DocumentoMinterDinter();
		 docOutros2 = new DocumentoMinterDinter();
		 docOutros3 = new DocumentoMinterDinter();
		 diligenciaTecnicaPci = new DocumentoDiligenciaTecnicaMinterDinterDTO();
		 diligenciaDocumentalPci = new DiligenciaPci();
	}
	
	@Override
	public String getTitulo() {
		return "Anexos";
	}

	@Override
	public String iniciar() throws ArqException {
		reset();
		obj = projetoMBean.getObj();
		obj.setHistorico(projetoHelper.carregarHistoricoProjeto(projeto.getId()));
		
		carregarListaDiligenciasTecnicas();
		
		Map<Long, DocumentoMinterDinter> anexos = getDao(DocumentoMinterDinterDao.class).findMapaAnexosByProjeto(obj.getId());
			
		try {
			
			if (anexos.containsKey(TipoDocumento.CARTA_ENCAMINHAMENTO_MINTER_DINTER)){
				docCartaEncaminhamento = anexos.get(TipoDocumento.CARTA_ENCAMINHAMENTO_MINTER_DINTER);
				docCartaEncaminhamento.setArquivo(arquivoMBean.getArquivo(docCartaEncaminhamento.getIdDocumento()));
			} else 
				docCartaEncaminhamento.setTipoDocumento(new TipoDocumento(TipoDocumento.CARTA_ENCAMINHAMENTO_MINTER_DINTER));

			if (anexos.containsKey(TipoDocumento.DOC_FIRMADO_RECEPTORA_PROMOTORA_MINTER_DINTER)){
				docFirmadoReceptoraPromotora = anexos.get(TipoDocumento.DOC_FIRMADO_RECEPTORA_PROMOTORA_MINTER_DINTER);
				docFirmadoReceptoraPromotora.setArquivo(arquivoMBean.getArquivo(docFirmadoReceptoraPromotora.getIdDocumento()));
			} else 
				docFirmadoReceptoraPromotora.setTipoDocumento(new TipoDocumento(TipoDocumento.DOC_FIRMADO_RECEPTORA_PROMOTORA_MINTER_DINTER));

			if (anexos.containsKey(TipoDocumento.OUTRO_MINTER_DINTER_1)){
				docOutros1 = anexos.get(TipoDocumento.OUTRO_MINTER_DINTER_1);
				docOutros1.setArquivo(arquivoMBean.getArquivo(docOutros1.getIdDocumento()));
			} else 
				docOutros1.setTipoDocumento(new TipoDocumento(TipoDocumento.OUTRO_MINTER_DINTER_1));
			
			if (anexos.containsKey(TipoDocumento.OUTRO_MINTER_DINTER_2)){
				docOutros2 = anexos.get(TipoDocumento.OUTRO_MINTER_DINTER_2);
				docOutros2.setArquivo(arquivoMBean.getArquivo(docOutros2.getIdDocumento()));
			} else 
				docOutros2.setTipoDocumento(new TipoDocumento(TipoDocumento.OUTRO_MINTER_DINTER_2));
			
			if (anexos.containsKey(TipoDocumento.OUTRO_MINTER_DINTER_3)){
				docOutros3 = anexos.get(TipoDocumento.OUTRO_MINTER_DINTER_3);
				docOutros3.setArquivo(arquivoMBean.getArquivo(docOutros3.getIdDocumento()));
			} else 
				docOutros3.setTipoDocumento(new TipoDocumento(TipoDocumento.OUTRO_MINTER_DINTER_3));
			
			if (anexos.containsKey(TipoDocumento.CURRICULO_COORDENADOR_RECEPTORA)){
				docCurriculoCoordenador = anexos.get(TipoDocumento.CURRICULO_COORDENADOR_RECEPTORA);
				docCurriculoCoordenador.setArquivo(arquivoMBean.getArquivo(docCurriculoCoordenador.getIdDocumento()));
			} else 
				docCurriculoCoordenador.setTipoDocumento(new TipoDocumento(TipoDocumento.CURRICULO_COORDENADOR_RECEPTORA));
			
			if (anexos.containsKey(TipoDocumento.DOCUMENTO_LIBERACAO_ALUNOS)){
				docLiberacaoAlunos = anexos.get(TipoDocumento.DOCUMENTO_LIBERACAO_ALUNOS);
				docLiberacaoAlunos.setArquivo(arquivoMBean.getArquivo(docLiberacaoAlunos.getIdDocumento()));
			} else 
				docLiberacaoAlunos.setTipoDocumento(new TipoDocumento(TipoDocumento.DOCUMENTO_LIBERACAO_ALUNOS));
			
			if(obj.getSituacao().getTipo().isEmDiligenciaDocumental() || obj.getSituacao().getTipo().isDiligenciaDocumentalRetornada()) {
				diligenciaDocumentalPci = getDao(DiligenciaPciDao.class).findUltimaDiligenciaProjeto(obj.getId());
				
				if(ValidatorUtil.isNotEmpty(diligenciaDocumentalPci.getIdDocumento()))
					arquivoDiligenciaDocumental = arquivoMBean.getArquivo(diligenciaDocumentalPci.getIdDocumento());
			}
			
		} catch (ServicoDocumentosException e) {
			throw new NegocioException("Ocorreu algum erro ao recuperar os arquivos anexados. Por favor, tente novamente.");
		}


		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}

	@Override
	public ListaMensagens validate() throws ArqException {
		erros = new ListaMensagens();
		
		if(ValidatorUtil.isEmpty(obj))
			obj = projetoMBean.getObj();
		
		if(obj.getSituacao().getTipo().isEmDiligenciaDocumental() && arquivoDiligenciaDocumental == null)
			erros.addErro("Arquivo da Diligência Documental é obrigatório.");
		
		if(obj.getSituacao().getTipo().isEmDiligenciaDocumental() && ValidatorUtil.isEmpty(diligenciaDocumentalPci.getJustificativaResposta()))
			erros.addErro("Justificativa na resposta à Diligência é obrigatório.");
		
		DocumentoMinterDinter curriculo = getDao(DocumentoMinterDinterDao.class).findAnexoByProjetoTipo(obj.getId(), TipoDocumento.CURRICULO_COORDENADOR_RECEPTORA);
		
		if(ValidatorUtil.isEmpty(curriculo) && ValidatorUtil.isEmpty(docCurriculoCoordenador) && (!isProjetoEmDiligenciaTecnica() && !isProjetoEmDiligenciaDocumental()))
			ValidatorUtil.validateRequired(curriculo, "Anexo 4: Currículo do(a) Coordenador(a) na Receptora", erros);

		return erros;
	}
	
	private boolean validarAnexo(UploadedFile arquivo){
		if (arquivo == null){
			addMensagemErro("É necessário informar algum arquivo para enviar.");
			return false;
		} else {
			if(!validaExtensao(arquivo)){
				addMensagemErro("Não é possível anexar este documento. Extensão inválida.");
				return false;
			}
			
			if(arquivo.getSize() > DocumentoMinterDinter.TAMANHO_MAXIMO){
				addMensagemErro("Não é possível enviar um arquivo cujo tamanho seja superior a 5MB.");
				return false;
			}
		}
		return true;
	}
	
	private void carregarListaDiligenciasTecnicas(){
		obj.setDocumentos(new ArrayList<DocumentoMinterDinter>());
		List<Long> tipos = new ArrayList<>();
		diligenciaTecnicaPci = new DocumentoDiligenciaTecnicaMinterDinterDTO();
		tipos.add(TipoSituacaoProjeto.DILIGENCIA_TECNICA_JUSTIFICATIVA_CRIACAO);
		tipos.add(TipoSituacaoProjeto.DILIGENCIA_TECNICA_JUSTIFICATIVA_RESPOSTA);
		diligenciaTecnicaPci = new DocumentoDiligenciaTecnicaMinterDinterDTO();
		diligenciaTecnicaList = getDao(PropostaSituacaoMinterDinterDao.class).findHistoricoWithDocumentoByProjetoAndTipos(obj.getId(), tipos);
		if (!diligenciaTecnicaList.isEmpty()) {
			PropostaSituacaoMinterDinter ultimaProposta = diligenciaTecnicaList.get(diligenciaTecnicaList.size() - 1);
			if (ultimaProposta.getTipo().isDiligenciaTecnicaResposta()) {
				diligenciaTecnicaPci.setSituacao(ultimaProposta);
				if (ValidatorUtil.isNotEmpty(ultimaProposta.getDescricao())) diligenciaTecnicaPci.setJustificativa(ultimaProposta.getDescricao());
				if (ValidatorUtil.isNotEmpty(ultimaProposta.getIdDocumento())) diligenciaTecnicaPci.setIdDocumento(ultimaProposta.getIdDocumento());
			}
		}
	}
	
	/**
	 * Responsável por validar quais tipos de arquivos é possível anexar
	 * 
	 * @param anexo
	 * @return
	 */
	private boolean validaExtensao(UploadedFile anexo){
		List<String> extensoes = new ArrayList<String>();
		extensoes.add("pdf");
		
		return extensoes.contains(FilenameUtils.getExtension(anexo.getName()));
	}
	
	public String anexarCartaEncaminhamento() throws IOException, DAOException, ArqException{
		if (!validarAnexo(anexoCartaEncaminhamento))
			return null;
		
		docCartaEncaminhamento.setArquivo(new Arquivo(anexoCartaEncaminhamento));
		docCartaEncaminhamento.getArquivo().setTipo(docCartaEncaminhamento.getTipoDocumento().getId());
		return null;
	}
	
	public String anexarCompromissoIesPromotora() throws IOException, DAOException, ArqException{
		if (!validarAnexo(anexoCompromissoIesPromotora))
			return null;
		
		docCompromissoIesPromotora.setArquivo(new Arquivo(anexoCompromissoIesPromotora));
		docCompromissoIesPromotora.getArquivo().setTipo(docCompromissoIesPromotora.getTipoDocumento().getId());
		return null;
	}
	
	public String anexarCompromissoIesReceptora() throws IOException, DAOException, ArqException{
		if (!validarAnexo(anexoCompromissoIesReceptora))
			return null;
		
		docCompromissoIesReceptora.setArquivo(new Arquivo(anexoCompromissoIesReceptora));
		docCompromissoIesReceptora.getArquivo().setTipo(docCompromissoIesReceptora.getTipoDocumento().getId());
		return null;
	}
	
	public String anexarFirmadoReceptoraPromotora() throws IOException, DAOException, ArqException{
		if (!validarAnexo(anexoFirmadoReceptoraPromotora))
			return null;
		
		docFirmadoReceptoraPromotora.setArquivo(new Arquivo(anexoFirmadoReceptoraPromotora));
		docFirmadoReceptoraPromotora.getArquivo().setTipo(docFirmadoReceptoraPromotora.getTipoDocumento().getId());
		return null;
	}

	public String anexarPlanoAcademico() throws IOException, DAOException, ArqException{
		if (!validarAnexo(anexoPlanoAcademico))
			return null;
		
		docPlanoAcademico.setArquivo(new Arquivo(anexoPlanoAcademico));
		docPlanoAcademico.getArquivo().setTipo(docPlanoAcademico.getTipoDocumento().getId());
		return null;
	}
	
	public String anexarOutros1() throws IOException, DAOException, ArqException{
		if (!validarAnexo(anexoOutros1))
			return null;
		
		docOutros1.setArquivo(new Arquivo(anexoOutros1));
		docOutros1.getArquivo().setTipo(docOutros1.getTipoDocumento().getId());
		return null;
	}
	
	public String anexarOutros2() throws IOException, DAOException, ArqException{
		if (!validarAnexo(anexoOutros2))
			return null;
		
		docOutros2.setArquivo(new Arquivo(anexoOutros2));
		docOutros2.getArquivo().setTipo(docOutros2.getTipoDocumento().getId());
		return null;
	}
	
	public String anexarOutros3() throws IOException, DAOException, ArqException{
		if (!validarAnexo(anexoOutros3))
			return null;
		
		docOutros3.setArquivo(new Arquivo(anexoOutros3));
		docOutros3.getArquivo().setTipo(docOutros3.getTipoDocumento().getId());
		return null;
	}
	
	public String anexarDiligenciaTecnica() throws IOException, DAOException, ArqException{
		if (!validarAnexo(anexoDiligenciaTecnica))
			return null;
		
		arquivoDiligenciaTecnica = new Arquivo(anexoDiligenciaTecnica);
		arquivoDiligenciaTecnica.setTipo(TipoDocumento.DILIGENCIA_TECNICA_PCI);
		return null;
	}
	
	public String anexarDiligenciaDocumental() throws IOException, DAOException, ArqException{
		if (!validarAnexo(anexoDiligenciaDocumental))
			return null;
		
		arquivoDiligenciaDocumental = new Arquivo(anexoDiligenciaDocumental);
		arquivoDiligenciaDocumental.setTipo(TipoDocumento.DILIGENCIA_TECNICA_PCI);
		
		return null;
	}

	
	public String anexarCurriculoCoordenador() throws IOException, DAOException, ArqException{
		if (!validarAnexo(anexoCurriculoCoordenador))
			return null;
		
		docCurriculoCoordenador.setArquivo(new Arquivo(anexoCurriculoCoordenador));
		docCurriculoCoordenador.getArquivo().setTipo(docCurriculoCoordenador.getTipoDocumento().getId());
		
		return null;
	}
	
	public String anexarDocLiberacaoAlunos() throws IOException, DAOException, ArqException{
		if (!validarAnexo(anexoLiberacaoAlunos))
			return null;
		
		docLiberacaoAlunos.setArquivo(new Arquivo(anexoLiberacaoAlunos));
		docLiberacaoAlunos.getArquivo().setTipo(docLiberacaoAlunos.getTipoDocumento().getId());
		
		return null;
	}
	
	public void removerCartaEncaminhamento() throws DAOException{
		docCartaEncaminhamento.setArquivo(null);
	}
	
	public void removerCompromissoIesPromotora() throws DAOException{
		docCompromissoIesPromotora.setArquivo(null);
	}
	
	public void removerCompromissoIesReceptora() throws DAOException{
		docCompromissoIesReceptora.setArquivo(null);
	}
	
	public void removerPlanoAcademico() throws DAOException{
		docPlanoAcademico.setArquivo(null);
	}
	
	public void removerFirmadoReceptoraPromotora() throws DAOException{
		docFirmadoReceptoraPromotora.setArquivo(null);
	}
	
	public void removerOutros1() throws DAOException{
		docOutros1.setArquivo(null);
	}
	
	public void removerOutros2() throws DAOException{
		docOutros2.setArquivo(null);
	}
	
	public void removerOutros3() throws DAOException{
		docOutros3.setArquivo(null);
	}

	
	public void removerCurriculoCoordenador() throws DAOException{
		docCurriculoCoordenador.setArquivo(null);
	}
	
	public void removerDocLiberacaoAlunos() throws DAOException{
		docLiberacaoAlunos.setArquivo(null);
	}
	
	public void removerDiligenciaDocumental() throws DAOException{
		setArquivoDiligenciaDocumental(null);
	}

	public void removerDiligenciaTecnica() throws DAOException{
		setArquivoDiligenciaTecnica(null);
	}
	
	@Override
	public String cadastrar() throws ArqException {
		
		List<DocumentoMinterDinter> docs = new ArrayList<DocumentoMinterDinter>();
		docs.add(docCartaEncaminhamento);
		docs.add(docCompromissoIesPromotora);
		docs.add(docCompromissoIesReceptora);
		docs.add(docFirmadoReceptoraPromotora);
		docs.add(docPlanoAcademico);
		docs.add(docOutros1);
		docs.add(docOutros2);
		docs.add(docOutros3);
		docs.add(docCurriculoCoordenador);
		docs.add(docLiberacaoAlunos);
		
		try {
			processador.cadastrar(obj,docs);
			
			if(obj.getSituacao().getTipo().isEmDiligenciaDocumental() || obj.getSituacao().getTipo().isDiligenciaDocumentalRetornada()) {
				if(ValidatorUtil.isNotEmpty(diligenciaDocumentalPci.getJustificativaResposta()) && !diligenciaDocumentalPci.getJustificativaResposta().isEmpty()) {
					obj.setJustificativa(diligenciaDocumentalPci.getJustificativaResposta());
				}
				processadorDiligencia.responderDiligencia(diligenciaDocumentalPci, arquivoDiligenciaDocumental, getModuloAtual());
			}

			if ((obj.getSituacao().getTipo().isEmDiligenciaTecnica())) {
				if (arquivoDiligenciaTecnica != null) {
					diligenciaTecnicaPci.setArquivo(arquivoDiligenciaTecnica);
				}
				processadorPropostaMinterDinter.cadastraSituacaoDiligenciaTecnica(obj, new TipoSituacaoProjeto(TipoSituacaoProjeto.DILIGENCIA_TECNICA_JUSTIFICATIVA_RESPOSTA), diligenciaTecnicaPci);

			}else if(obj.getSituacao().getTipo().isEmDiligenciaDocumental()) {
				if (arquivoDiligenciaDocumental != null) {
					diligenciaDocPci = new DocumentoDiligenciaDocumentalMinterDinterDTO();
					diligenciaDocPci.setArquivo(arquivoDiligenciaDocumental);
					processadorPropostas.cadastraSituacaoDiligenciaDocumental(projetoMBean.getObj(), new TipoSituacaoProjeto(TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_JUSTIFICATIVA_RESPOSTA) , diligenciaDocPci);
				}else {
					erros.addErro("Arquivo da Diligência Documental é obrigatório.");
				}
				
			}
		} catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao tentar executar a operação. Por favor, tente novamente.");
		}
		
		return null;
	}
	
	public boolean isProjetoEmDiligenciaTecnica(){
		return projeto.getSituacao().getTipo().isEmDiligenciaTecnica() || projeto.getSituacaoAnterior().getTipo().isEmDiligenciaTecnica();
	}
	
	public boolean isProjetoEmDiligenciaDocumental(){
		return projeto.getSituacao().getTipo().isEmDiligenciaDocumental() || projeto.getSituacao().getTipo().isDiligenciaDocumentalRetornada();
	}
	
	public UploadedFile getAnexoCartaEncaminhamento() {
		return anexoCartaEncaminhamento;
	}

	public void setAnexoCartaEncaminhamento(UploadedFile anexoCartaEncaminhamento) {
		this.anexoCartaEncaminhamento = anexoCartaEncaminhamento;
	}

	public DocumentoMinterDinter getDocCartaEncaminhamento() {
		return docCartaEncaminhamento;
	}

	public void setDocCartaEncaminhamento(
			DocumentoMinterDinter docCartaEncaminhamento) {
		this.docCartaEncaminhamento = docCartaEncaminhamento;
	}

	public UploadedFile getAnexoCompromissoIesPromotora() {
		return anexoCompromissoIesPromotora;
	}

	public void setAnexoCompromissoIesPromotora(
			UploadedFile anexoCompromissoIesPromotora) {
		this.anexoCompromissoIesPromotora = anexoCompromissoIesPromotora;
	}

	public UploadedFile getAnexoCompromissoIesReceptora() {
		return anexoCompromissoIesReceptora;
	}

	public void setAnexoCompromissoIesReceptora(
			UploadedFile anexoCompromissoIesReceptora) {
		this.anexoCompromissoIesReceptora = anexoCompromissoIesReceptora;
	}

	public UploadedFile getAnexoPlanoAcademico() {
		return anexoPlanoAcademico;
	}

	public void setAnexoPlanoAcademico(UploadedFile anexoPlanoAcademico) {
		this.anexoPlanoAcademico = anexoPlanoAcademico;
	}

	public UploadedFile getAnexoFirmadoReceptoraPromotora() {
		return anexoFirmadoReceptoraPromotora;
	}

	public void setAnexoFirmadoReceptoraPromotora(
			UploadedFile anexoFirmadoReceptoraPromotora) {
		this.anexoFirmadoReceptoraPromotora = anexoFirmadoReceptoraPromotora;
	}

	public DocumentoMinterDinter getDocCompromissoIesPromotora() {
		return docCompromissoIesPromotora;
	}

	public void setDocCompromissoIesPromotora(
			DocumentoMinterDinter docCompromissoIesPromotora) {
		this.docCompromissoIesPromotora = docCompromissoIesPromotora;
	}

	public DocumentoMinterDinter getDocCompromissoIesReceptora() {
		return docCompromissoIesReceptora;
	}

	public void setDocCompromissoIesReceptora(
			DocumentoMinterDinter docCompromissoIesReceptora) {
		this.docCompromissoIesReceptora = docCompromissoIesReceptora;
	}

	public DocumentoMinterDinter getDocPlanoAcademico() {
		return docPlanoAcademico;
	}

	public void setDocPlanoAcademico(DocumentoMinterDinter docPlanoAcademico) {
		this.docPlanoAcademico = docPlanoAcademico;
	}

	public DocumentoMinterDinter getDocFirmadoReceptoraPromotora() {
		return docFirmadoReceptoraPromotora;
	}

	public void setDocFirmadoReceptoraPromotora(
			DocumentoMinterDinter docFirmadoReceptoraPromotora) {
		this.docFirmadoReceptoraPromotora = docFirmadoReceptoraPromotora;
	}

	public UploadedFile getAnexoOutros1() {
		return anexoOutros1;
	}

	public void setAnexoOutros1(UploadedFile anexoOutros1) {
		this.anexoOutros1 = anexoOutros1;
	}

	public UploadedFile getAnexoOutros2() {
		return anexoOutros2;
	}

	public void setAnexoOutros2(UploadedFile anexoOutros2) {
		this.anexoOutros2 = anexoOutros2;
	}

	public UploadedFile getAnexoOutros3() {
		return anexoOutros3;
	}

	public void setAnexoOutros3(UploadedFile anexoOutros3) {
		this.anexoOutros3 = anexoOutros3;
	}

	public DocumentoMinterDinter getDocOutros1() {
		return docOutros1;
	}

	public void setDocOutros1(DocumentoMinterDinter docOutros1) {
		this.docOutros1 = docOutros1;
	}

	public DocumentoMinterDinter getDocOutros2() {
		return docOutros2;
	}

	public void setDocOutros2(DocumentoMinterDinter docOutros2) {
		this.docOutros2 = docOutros2;
	}

	public DocumentoMinterDinter getDocOutros3() {
		return docOutros3;
	}

	public void setDocOutros3(DocumentoMinterDinter docOutros3) {
		this.docOutros3 = docOutros3;
	}

	public UploadedFile getAnexoDiligencia() {
		return anexoDiligencia;
	}

	public void setAnexoDiligencia(UploadedFile anexoDiligencia) {
		this.anexoDiligencia = anexoDiligencia;
	}

	public String getJustificativaDiligencia() {
		return justificativaDiligencia;
	}

	public void setJustificativaDiligencia(String justificativaDiligencia) {
		this.justificativaDiligencia = justificativaDiligencia;
	}

	public UploadedFile getAnexoDiligenciaDocumental() {
		return anexoDiligenciaDocumental;
	}

	public void setAnexoDiligenciaDocumental(UploadedFile anexoDiligenciaDocumental) {
		this.anexoDiligenciaDocumental = anexoDiligenciaDocumental;
	}

	public Arquivo getArquivoDiligenciaDocumental() {
		return arquivoDiligenciaDocumental;
	}

	public void setArquivoDiligenciaDocumental(Arquivo arquivoDiligenciaDocumental) {
		this.arquivoDiligenciaDocumental = arquivoDiligenciaDocumental;
	}

	public DiligenciaPci getDiligenciaDocumentalPci() {
		return diligenciaDocumentalPci;
	}

	public void setDiligenciaDocumentalPci(DiligenciaPci diligenciaDocumentalPci) {
		this.diligenciaDocumentalPci = diligenciaDocumentalPci;
	}

	public DocumentoMinterDinter getDocLiberacaoAlunos() {
		return docLiberacaoAlunos;
	}

	public void setDocLiberacaoAlunos(DocumentoMinterDinter docLiberacaoAlunos) {
		this.docLiberacaoAlunos = docLiberacaoAlunos;
	}

	public DocumentoMinterDinter getDocCurriculoCoordenador() {
		return docCurriculoCoordenador;
	}

	public void setDocCurriculoCoordenador(DocumentoMinterDinter docCurriculoCoordenador) {
		this.docCurriculoCoordenador = docCurriculoCoordenador;
	}

	public UploadedFile getAnexoCurriculoCoordenador() {
		return anexoCurriculoCoordenador;
	}

	public void setAnexoCurriculoCoordenador(UploadedFile anexoCurriculoCoordenador) {
		this.anexoCurriculoCoordenador = anexoCurriculoCoordenador;
	}

	public UploadedFile getAnexoLiberacaoAlunos() {
		return anexoLiberacaoAlunos;
	}

	public void setAnexoLiberacaoAlunos(UploadedFile anexoLiberacaoAlunos) {
		this.anexoLiberacaoAlunos = anexoLiberacaoAlunos;
	}

	public List<PropostaMinterDinter> getDiligencias() {
		return diligencias;
	}

	public void setDiligencias(List<PropostaMinterDinter> diligencias) {
		this.diligencias = diligencias;
	}

	public DocumentoDiligenciaTecnicaMinterDinterDTO getDiligenciaTecnicaPci() {
		return diligenciaTecnicaPci;
	}

	public void setDiligenciaTecnicaPci(DocumentoDiligenciaTecnicaMinterDinterDTO diligenciaTecnicaPci) {
		this.diligenciaTecnicaPci = diligenciaTecnicaPci;
	}

	public Arquivo getArquivoDiligenciaTecnica() {
		return arquivoDiligenciaTecnica;
	}

	public void setArquivoDiligenciaTecnica(Arquivo arquivoDiligenciaTecnica) {
		this.arquivoDiligenciaTecnica = arquivoDiligenciaTecnica;
	}

	public UploadedFile getAnexoDiligenciaTecnica() {
		return anexoDiligenciaTecnica;
	}

	public void setAnexoDiligenciaTecnica(UploadedFile anexoDiligenciaTecnica) {
		this.anexoDiligenciaTecnica = anexoDiligenciaTecnica;
	}

	public List<PropostaSituacaoMinterDinter> getDiligenciaTecnicaList() {
		return diligenciaTecnicaList;
	}

	public void setDiligenciaTecnicaList(List<PropostaSituacaoMinterDinter> diligenciaTecnicaList) {
		this.diligenciaTecnicaList = diligenciaTecnicaList;
	}

	public DocumentoDiligenciaDocumentalMinterDinterDTO getDiligenciaDocPci() {
		return diligenciaDocPci;
	}

	public void setDiligenciaDocPci(DocumentoDiligenciaDocumentalMinterDinterDTO diligenciaDocPci) {
		this.diligenciaDocPci = diligenciaDocPci;
	}

}
