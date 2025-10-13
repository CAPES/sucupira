package br.gov.capes.sucupira.pcn.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocumento;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorDocumento;

/**
 * MBean responsável em realizar as consultas gerais referente a proposta de documento
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PropostaDocumentoMBean extends AbstractPropostaMBean{
	
	private final static String PROPOSTA_DOCUMENTO = "/public/proposta/propostaDocumento";
	
	/** Responsável em realizar as validações de regra relacionada a Documento */
	@EJB
	private ProcessadorDocumento processador;
	
	/** Responsável pelas operações de arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Indica o documento do regimento da instituição de ensino */
	private UploadedFile anexoRegimentoIes;
	
	/** Representa o regimento de Instituição de Ensino */
	private Arquivo regimentoIes;
	
	/** Indica o documento de regimento/regulamento do curso */
	private UploadedFile anexoRegimentoCurso;
	
	private Arquivo regimentoCurso;
	
//	/** Indica o documento de autorização de criação do curso */
//	private UploadedFile anexoAutorizacao;
//	
//	private Arquivo autorizacao;
	
	/** Indica o documento de autorização de todas as instituições participantes */
	private UploadedFile anexoAutorizacaoIesParcipantes;
	
	/** Indica o documento de autorização de Instituição de Ensino participante */
	private Arquivo autorizacaoIesParcipantes;
	
	/** Indica outros documentos a serem adicionados */
	private UploadedFile anexoDocumento;
	
	/** Representa o documento */
	private Arquivo documento;
	
	/** Indica o documento do credenciamento institucional para oferta de cursos EaD */
	private UploadedFile anexoCredenciamentoIesEad;
	
	/** Indica o documento do credenciamento institucional para oferta de cursos EaD */
	private Arquivo credenciamentoIesEad;
	
	/** Representa a lista de documento */
	private List<Arquivo> documentos;
	
	/** Atributo que indica se a proposta possui mais de uma instituição associada */
	private boolean associacao;
	
	private Arquivo planoDesenvolvimentoInstitucional;
	
	private UploadedFile anexoPlanoDesenvolvimentoInstitucional;
	
	
	/**
	 * Construtor padrão
	 */
	public PropostaDocumentoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		regimentoIes = null;
		regimentoCurso = null;
//		autorizacao = null;
		autorizacaoIesParcipantes = null;
		documento = null;
		associacao = false;
		documentos = new ArrayList<Arquivo>();
	}

	@Override
	public String iniciar() throws ArqException {
		if(!isAtivo())
			setAtivo(true);
		
		reset();
		carregarDocumentos();
		
		if(!ValidatorUtil.isEmpty(proposta.getInstituicoes()))
			associacao = proposta.getInstituicoes().size() > 1;
		
		for(PropostaDocumento d : proposta.getDocumentos()){
			Arquivo arquivo = null;
			
			try {
				arquivo = arquivoMBean.getArquivo(d.getIdDocumento());
			} catch (Exception e) {
				e.printStackTrace();
				throw new ArqException();
			}
			
			if(!ValidatorUtil.isEmpty(arquivo)){
				if(arquivo.getTipo() == TipoDocumento.CREDENCIAMENTO_IES_EAD)
					credenciamentoIesEad = arquivo;
				else if(arquivo.getTipo() == TipoDocumento.REGIMENTO_IES)
					regimentoIes = arquivo;
				else if(arquivo.getTipo() == TipoDocumento.REGIMENTO_REGULAMENTO_CURSO)
					regimentoCurso = arquivo;
//				else if(arquivo.getTipo() == TipoDocumento.AUTORIZACAO_CRIACAO_CURSO)
//					autorizacao = arquivo;
				else if(arquivo.getTipo() == TipoDocumento.AUTORIZACAO_TODAS_IES)
					autorizacaoIesParcipantes = arquivo;
				else if(arquivo.getTipo() == TipoDocumento.OUTROS_DOCUMENTOS_PROPOSTA)
					documentos.add(arquivo);
				else if(arquivo.getTipo() == TipoDocumento.PLANO_DESENVOLVIMENTO_INSTITUICIONAL)
					planoDesenvolvimentoInstitucional = arquivo;
			}
			
		}
		
		return redirect(PROPOSTA_DOCUMENTO);
	}
	
	/**
	 * Responsável por fazer o upload de uma arquivo
	 * 
	 * @param anexo
	 * @param arquivo
	 * @return
	 * @throws IOException
	 */
	private Arquivo anexarArquivo(UploadedFile anexo) throws Exception{
		if(anexo == null){
			addMensagemErro("É necessário informar um arquivo para enviar.");
			return null;
		}
		
		if(!validaExtensao(anexo)){
			addMensagemErro("Não é possível anexar este documento. Extensão inválida.");
			return null;
		}
		
		if(anexo.getSize() > 5242880){
			addMensagemErro("Não é possível enviar um arquivo cujo tamanho seja superior a 5MB.");
			return null;
		}
		
		return new Arquivo(anexo);
	}
	
	/**
	 * Responsável por validar quais tipos de arquivos é possível anexar
	 * 
	 * @param anexo
	 * @return
	 */
	public boolean validaExtensao(UploadedFile anexo){
		List<String> extensoes = new ArrayList<String>();
		extensoes.add("txt");
		extensoes.add("doc");
		extensoes.add("docx");
		extensoes.add("odt");
		extensoes.add("pdf");
		extensoes.add("jpeg");
		extensoes.add("jpg");
		extensoes.add("png");
		extensoes.add("gif");
		extensoes.add("bmp");
		
		for(String extensao : extensoes)
			if(anexo.getName().toLowerCase().endsWith(extensao))
				return true;
		
		return false;
	}
	
	/**
	 * Responsável por fazer o upload do documento do regimento da instituição de ensino
	 * 
	 * @return
	 * @throws IOException
	 * @throws DAOException 
	 */
	public String anexarRegimentoIes() throws Exception, ArqException{
		regimentoIes = anexarArquivo(anexoRegimentoIes);
		
		if(isExisteRegimentoIes()){
			try{
				processador.cadastrar(proposta, regimentoIes, TipoDocumento.REGIMENTO_IES);
			}catch(Exception ne){
				regimentoIes = null;
				addMensagemErro(ne.getMessage());
			}
		}
		return null;
	}
	
	/**
	 * Responsável por remover o documento anexado do regimento da instituição de ensino
	 * 
	 * @throws DAOException 
	 */
	public void removerRegimentoIes() throws Exception{
		processador.remover(proposta, regimentoIes);
		regimentoIes = null;
	}
	
	public String anexarCredenciamentoIesEad() throws Exception, ArqException{
		credenciamentoIesEad = anexarArquivo(anexoCredenciamentoIesEad);
		
		if(isExisteCredenciamentoIesEad()){
			try{
				processador.cadastrar(proposta, credenciamentoIesEad, TipoDocumento.CREDENCIAMENTO_IES_EAD);
			}catch(Exception ne){
				credenciamentoIesEad = null;
				addMensagemErro(ne.getMessage());
			}
		}
		return null;
	}
	
	public void removerCredenciamentoIesEad() throws Exception{
		processador.remover(proposta, credenciamentoIesEad);
		credenciamentoIesEad = null;
	}
	
	/**
	 * Responsável por fazer o upload do documento do regimento/regulamento do curso
	 * 
	 * @return
	 * @throws IOException
	 * @throws DAOException 
	 */
	public String anexarRegimentoCurso() throws Exception, ArqException{
		regimentoCurso = anexarArquivo(anexoRegimentoCurso);
		
		if(isExisteRegimentoCurso()){
			try{
				processador.cadastrar(proposta, regimentoCurso, TipoDocumento.REGIMENTO_REGULAMENTO_CURSO);
			}catch(Exception ne){
				regimentoCurso = null;
				addMensagemErro(ne.getMessage());
			}
		}
		
		return null;
	}
	
	/**
	 * Responsável por remover o documento anexado do regimento/regulamento do curso
	 * 
	 * @throws DAOException 
	 */
	public void removerRegimentoCurso() throws Exception{
		processador.remover(proposta, regimentoCurso);
		regimentoCurso = null;
	}
	
//	/**
//	 * Responsável por fazer o upload do documento de autorização de criação do curso
//	 * 
//	 * @return
//	 * @throws IOException
//	 * @throws DAOException 
//	 */
//	public String anexarAutorizacao() throws Exception, ArqException{
//		autorizacao = anexarArquivo(anexoAutorizacao);
//		
//		if(isExisteAutorizacao()){
//			try{
//				processador.cadastrar(proposta, autorizacao, TipoDocumento.AUTORIZACAO_CRIACAO_CURSO);
//			}catch(Exception ne){
//				autorizacao = null;
//				addMensagemErro(ne.getMessage());
//			}
//		}
//		
//		return null;
//	}
//	
//	/**
//	 * Responsável por remover o documento anexado de autorização de criação do curso
//	 * 
//	 * @throws DAOException 
//	 */
//	public void removerAutorizacao() throws Exception{
//		processador.remover(proposta, autorizacao);
//		autorizacao = null;
//	}
	
	/**
	 * Responsável por fazer o upload do documento de autorização de todas as 
	 * instituições participantes
	 * 
	 * @return
	 * @throws IOException
	 * @throws DAOException 
	 */
	public String anexarAutorizacaoIesParcipantes() throws Exception, ArqException{
		autorizacaoIesParcipantes = anexarArquivo(anexoAutorizacaoIesParcipantes);
		
		if(isExisteAutorizacaoIesParcipantes()){
			try{
				processador.cadastrar(proposta, autorizacaoIesParcipantes, TipoDocumento.AUTORIZACAO_TODAS_IES);
			}catch(Exception ne){
				autorizacaoIesParcipantes = null;
				addMensagemErro(ne.getMessage());
			}
		}
		return null;
	}
	
	/**
	 * Responsável por remover o documento anexado de autorização de todas as 
	 * instituições participantes
	 * 
	 * @throws DAOException 
	 */
	public void removerAutorizacaoIesParcipantes() throws Exception{
		processador.remover(proposta, autorizacaoIesParcipantes);
		autorizacaoIesParcipantes = null;
	}
	
	/**
	 * Responsável por fazer o upload de outro documento relevante
	 * 
	 * @return
	 * @throws IOException
	 * @throws DAOException 
	 */
	public String anexarDocumento() throws Exception, ArqException{
		documento = anexarArquivo(anexoDocumento);
		
		if(!isExisteDocumento())
			return null;
		try{
			processador.cadastrar(proposta, documento, TipoDocumento.OUTROS_DOCUMENTOS_PROPOSTA);
		}catch(Exception ne){
			documento = null;
			addMensagemErro(ne.getMessage());
			return null;
		}
		documentos.add(documento);
		
		return null;
	}
	
	/**
	 * Responsável por remover um documento anexado
	 * 
	 * @throws DAOException 
	 */
	public void removerDocumento(Arquivo arquivo) throws Exception{
		if(arquivo != null && !arquivo.isEmpty()){
			processador.remover(proposta, arquivo);
			documentos.remove(arquivo);
		}
	}
	
	public String anexarPlanoDesenvolvimentoInstitucional() throws Exception, ArqException{
		planoDesenvolvimentoInstitucional = anexarArquivo(anexoPlanoDesenvolvimentoInstitucional);
		
		if(isExistePlanoDesenvolvimentoInstitucional()){
			try{
				processador.cadastrar(proposta, planoDesenvolvimentoInstitucional, TipoDocumento.PLANO_DESENVOLVIMENTO_INSTITUICIONAL);
			}catch(Exception ne){
				planoDesenvolvimentoInstitucional = null;
				addMensagemErro(ne.getMessage());
			}
		}
		return null;
	}
	
	public void removerPlanoDesenvolvimentoInstitucional() throws Exception{
		if(planoDesenvolvimentoInstitucional.getId() > 0)
			processador.remover(proposta, planoDesenvolvimentoInstitucional);
		
		planoDesenvolvimentoInstitucional = null;
	}

	/**
	 * Método responsável pelo carregamento de documentos
	 * 
	 * @throws DAOException
	 */
	private void carregarDocumentos() throws DAOException{
		proposta.setDocumentos(getGenericDao().findByField(PropostaDocumento.class, "proposta.id", proposta.getId()));
	}
	
	@Override
	public ListaMensagens validate() throws ArqException {
		erros = new ListaMensagens();
		
		carregarDocumentos();
		
		if(ValidatorUtil.isEmpty(proposta.getDocumentos()))
			erros.addErro("É necessário anexar um ou mais documentos à proposta.");
		
		if(!erros.isEmpty())
			return erros;
		
		boolean existeRegimentoCurso = false;
		boolean existeRegimentoIes = false;
		boolean existePlanoDesenvolvimentoInstitucional = false;
//		boolean existeAutorizacao = false;
		boolean existeAutorizacaoIes = false;
		boolean existeCredenciamentoEaD = false;
		
		for(PropostaDocumento d : proposta.getDocumentos()){
			Arquivo documento;
			
			try {
				documento = arquivoMBean.getArquivo(d.getIdDocumento());
			} catch (Exception e) {
				documento = null;
			}
			
			if(documento != null && documento.getTipo() == TipoDocumento.REGIMENTO_REGULAMENTO_CURSO)
				existeRegimentoCurso = true;
			
			if(documento != null && documento.getTipo() == TipoDocumento.REGIMENTO_IES)
				existeRegimentoIes = true;
			
//			if(documento != null && documento.getTipo() == TipoDocumento.AUTORIZACAO_CRIACAO_CURSO)
//				existeAutorizacao = true;
			
			if(documento != null && documento.getTipo() == TipoDocumento.AUTORIZACAO_TODAS_IES)
				existeAutorizacaoIes = true;
			
			if(documento != null && documento.getTipo() == TipoDocumento.CREDENCIAMENTO_IES_EAD)
				existeCredenciamentoEaD = true;
			

			if(documento != null && documento.getTipo() == TipoDocumento.PLANO_DESENVOLVIMENTO_INSTITUICIONAL)
				existePlanoDesenvolvimentoInstitucional = true;
		}

		if(!existeRegimentoIes)
			erros.addErro("Regimento da instituição de ensino: Documento obrigatório não anexado.");
			
		if(!existeRegimentoCurso)
			erros.addErro("Regimento/regulamento do curso: Documento obrigatório não anexado.");
		
		if(proposta.isEnsinoDistancia() && !existeCredenciamentoEaD)
			erros.addErro("Credenciamento institucional para oferta de cursos EAD: Documento obrigatório não anexado.");
		
		if(!proposta.isEnsinoDistancia() && existeCredenciamentoEaD)
			erros.addErro("Não é possível anexar um credenciamento institucional para oferta de cursos EAD para a modalidade Presencial.");
		
//		if(!existeAutorizacao)
//			erros.addErro("Autorização da Pró-Reitoria para a criação do curso: Documento obrigatório não anexado.");
		
		if(!existePlanoDesenvolvimentoInstitucional)
			erros.addErro("Plano de Desenvolvimento Institucional: Documento obrigatório não anexado.");
		
		if(!ValidatorUtil.isEmpty(proposta.getInstituicoes()))
			associacao = proposta.getInstituicoes().size() > 1;
		
		if(associacao && !existeAutorizacaoIes)
			erros.addErro("Autorização de todas as instituições participantes: Documento obrigatório não anexado.");
		
		return erros;
	}

	public boolean isPropostaEmDiligenciaTecnica(){
		return proposta.getSituacao().getTipo().isEmDiligenciaTecnica();
	}
	
	@Override
	public String cadastrar() throws ArqException {
		return null;
	}

	@Override
	public String getTitulo(){
		return "Documentos";
	}

	public UploadedFile getAnexoRegimentoIes() {
		return anexoRegimentoIes;
	}

	public void setAnexoRegimentoIes(UploadedFile anexoRegimentoIes) {
		this.anexoRegimentoIes = anexoRegimentoIes;
	}

	public Arquivo getRegimentoIes() {
		return regimentoIes;
	}

	public void setRegimentoIes(Arquivo regimentoIes) {
		this.regimentoIes = regimentoIes;
	}
	
	public boolean isExisteRegimentoIes(){
		return regimentoIes != null && !regimentoIes.getNome().isEmpty();
	}

	public UploadedFile getAnexoRegimentoCurso() {
		return anexoRegimentoCurso;
	}

	public void setAnexoRegimentoCurso(UploadedFile anexoRegimentoCurso) {
		this.anexoRegimentoCurso = anexoRegimentoCurso;
	}

	public Arquivo getRegimentoCurso() {
		return regimentoCurso;
	}

	public void setRegimentoCurso(Arquivo regimentoCurso) {
		this.regimentoCurso = regimentoCurso;
	}
	
	public boolean isExisteRegimentoCurso(){
		return regimentoCurso != null && !regimentoCurso.getNome().isEmpty();
	}

//	public UploadedFile getAnexoAutorizacao() {
//		return anexoAutorizacao;
//	}
//
//	public void setAnexoAutorizacao(UploadedFile anexoAutorizacao) {
//		this.anexoAutorizacao = anexoAutorizacao;
//	}
//
//	public Arquivo getAutorizacao() {
//		return autorizacao;
//	}
//
//	public void setAutorizacao(Arquivo autorizacao) {
//		this.autorizacao = autorizacao;
//	}
//	
//	public boolean isExisteAutorizacao(){
//		return autorizacao != null && !autorizacao.getNome().isEmpty();
//	}

	public UploadedFile getAnexoAutorizacaoIesParcipantes() {
		return anexoAutorizacaoIesParcipantes;
	}

	public void setAnexoAutorizacaoIesParcipantes(
			UploadedFile anexoAutorizacaoIesParcipantes) {
		this.anexoAutorizacaoIesParcipantes = anexoAutorizacaoIesParcipantes;
	}

	public Arquivo getAutorizacaoIesParcipantes() {
		return autorizacaoIesParcipantes;
	}

	public void setAutorizacaoIesParcipantes(Arquivo autorizacaoIesParcipantes) {
		this.autorizacaoIesParcipantes = autorizacaoIesParcipantes;
	}
	
	public boolean isExisteAutorizacaoIesParcipantes(){
		return autorizacaoIesParcipantes != null 
			&& !autorizacaoIesParcipantes.getNome().isEmpty();
	}

	public UploadedFile getAnexoDocumento() {
		return anexoDocumento;
	}

	public void setAnexoDocumento(UploadedFile anexoDocumento) {
		this.anexoDocumento = anexoDocumento;
	}

	public Arquivo getDocumento() {
		return documento;
	}

	public void setDocumento(Arquivo documento) {
		this.documento = documento;
	}
	
	public boolean isExisteDocumento(){
		return documento != null && !documento.getNome().isEmpty();
	}

	public List<Arquivo> getDocumentos() {
		return documentos;
	}

	public void setDocumentos(List<Arquivo> documentos) {
		this.documentos = documentos;
	}
	
	public boolean isExisteDocumentos(){
		return !ValidatorUtil.isEmpty(documentos);
	}

	public boolean isAssociacao() {
		return associacao;
	}

	public void setAssociacao(boolean associacao) {
		this.associacao = associacao;
	}

	public UploadedFile getAnexoCredenciamentoIesEad() {
		return anexoCredenciamentoIesEad;
	}

	public void setAnexoCredenciamentoIesEad(UploadedFile anexoCredenciamentoIesEad) {
		this.anexoCredenciamentoIesEad = anexoCredenciamentoIesEad;
	}

	public Arquivo getCredenciamentoIesEad() {
		return credenciamentoIesEad;
	}

	public void setCredenciamentoIesEad(Arquivo credenciamentoIesEad) {
		this.credenciamentoIesEad = credenciamentoIesEad;
	}
	
	public boolean isExisteCredenciamentoIesEad(){
		return credenciamentoIesEad != null && !credenciamentoIesEad.getNome().isEmpty();
	}

	public Arquivo getPlanoDesenvolvimentoInstitucional() {
		return planoDesenvolvimentoInstitucional;
	}

	public void setPlanoDesenvolvimentoInstitucional(Arquivo planoDesenvolvimentoInstitucional) {
		this.planoDesenvolvimentoInstitucional = planoDesenvolvimentoInstitucional;
	}

	public UploadedFile getAnexoPlanoDesenvolvimentoInstitucional() {
		return anexoPlanoDesenvolvimentoInstitucional;
	}

	public void setAnexoPlanoDesenvolvimentoInstitucional(UploadedFile anexoPlanoDesenvolvimentoInstitucional) {
		this.anexoPlanoDesenvolvimentoInstitucional = anexoPlanoDesenvolvimentoInstitucional;
	}
	
	public boolean isExistePlanoDesenvolvimentoInstitucional() {
		return planoDesenvolvimentoInstitucional != null && !planoDesenvolvimentoInstitucional.getNome().isEmpty();
	}

}
