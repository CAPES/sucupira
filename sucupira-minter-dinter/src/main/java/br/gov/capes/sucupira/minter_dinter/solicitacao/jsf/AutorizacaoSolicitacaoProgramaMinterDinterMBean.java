package br.gov.capes.sucupira.minter_dinter.solicitacao.jsf;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;
import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.componente.interfaces.ComponenteFileUploadListener;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoMinterDinterInstituicao;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoProgramaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.solicitacao.dao.SolicitacaoProgramaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.solicitacao.helper.SolicitacaoProgramaMinterDinterHelper;
import br.gov.capes.sucupira.minter_dinter.solicitacao.mensagem.MensagemNegocioSolicitacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.solicitacao.negocio.ProcessadorSolicitacaoMinterDinter;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

@Named
@ViewScoped
public class AutorizacaoSolicitacaoProgramaMinterDinterMBean extends SucupiraMBean<SolicitacaoProgramaMinterDinter> implements Serializable, ComponenteFileUploadListener{
	
	private static final String LISTAGEM = "/gestao_minter_dinter/solicitacao/listagemAutorizacao";
	
	private static final String FORMULARIO = "/gestao_minter_dinter/solicitacao/formAutorizacao";
	
	@Inject
	private ConsultadorSolicitacaoProgramaMinterDinterMBean consultador;
	
	@Inject
	private SolicitacaoProgramaMinterDinterDao dao;
	
	@Inject
	private ArquivoMBean arquivoMBean;
	
	@Inject
	private ConfirmacaoCpfSenha confirmacao;
	
	@Inject
	private ComprovanteSolicitacaoProgramaMinterDinterMBean comprovante;
	
	@EJB
	private ProcessadorSolicitacaoMinterDinter processador;
	
	private UploadedFile uploadedFile;
	
	private List<SolicitacaoDocumento> anexos;
	
	private int quantidadePendentes;
	
	private boolean concordaComProposta;
	
	@PostConstruct
	public void inicia() throws NegocioException{
		checkTransacao(SolicitacaoProgramaMinterDinterHelper.TRANSACAO_AUTORIZACAO_HOMOLOGACAO);
		
		obj = new SolicitacaoProgramaMinterDinter();
		objView = new SolicitacaoProgramaMinterDinter();
		anexos = new ArrayList<>();
		concordaComProposta = false;
		
		long idPrograma = 0;
		List<Long> idIes = new ArrayList<>();
		if (getUsuarioLogado().proReitor() && getModuloObjAtual().isPortalProReitor()){
			idIes = SucupiraUtil.getIdsObjetos(getUsuarioLogado().getProReitor().getInstituicoes());
			if (ValidatorUtil.isNotEmpty(getUsuarioLogado().getPrograma()))
				idPrograma = getUsuarioLogado().getPrograma().getId();
		}
			
		quantidadePendentes = dao.getQuantidadeGeral(0, 0, 0, Arrays.asList(StatusSolicitacao.ENVIADA), null, null, 0, idPrograma, null, 0, 0, idIes);
		
		if (isExisteParametro("idSolicitacao")){
			long idSolicitacao = getParameterLong("idSolicitacao");
			getGenericDao().checkExitencia(SolicitacaoProgramaMinterDinter.class, idSolicitacao);
			obj = getGenericDao().findByPrimaryKey(SolicitacaoProgramaMinterDinter.class, idSolicitacao);
			obj.getSolicitacao().setDocumentos(getGenericDao().findByField(SolicitacaoDocumento.class, "solicitacao.id", obj.getSolicitacao().getId()));
			obj.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setCoordenadorPrograma(
					getDao(CoordenadorProgramaDao.class).findPrincipalByPrograma(obj.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId()));
			
			for (SolicitacaoDocumento doc : obj.getSolicitacao().getDocumentos()){
				try {
					doc.setArquivo(new Arquivo(arquivoMBean.recuperaInformacoesArquivo(doc.getIdDocumento())));
				} catch (ServicoDocumentosException e) {
					throw new NegocioException("Ocorreu um erro ao carregar os anexos da solicitação.",e);
				}
			}
			
			Iterator<SolicitacaoDocumento> docs = obj.getSolicitacao().getDocumentos().iterator();
			while(docs.hasNext()) {
				SolicitacaoDocumento doc = docs.next();
				
				if(doc.getTipoDocumento().getId() == TipoDocumento.DOC_FIRMADO_RECEPTORA_PROMOTORA_MINTER_DINTER) {
					obj.setDocumentoFirmado(doc);
					docs.remove();
				}
					
				if(doc.getTipoDocumento().getId() == TipoDocumento.INDICACAO_FORMA_FINANCIAMENTO_MINTER_DINTER) {
					obj.setDocumentoFormaCaptacao(doc);
					docs.remove();
				}
			}
			
			obj.setInstituicoes(getGenericDao().findByField(SolicitacaoMinterDinterInstituicao.class, "solicitacaoMinterDinter.id", obj.getId()));
		} 
		
		iniciarConversacao();
	}

	public String iniciaListagem() throws Exception{
		checkTransacao(SolicitacaoProgramaMinterDinterHelper.TRANSACAO_AUTORIZACAO_HOMOLOGACAO);
		
		consultador.reset();
		consultador.setStatusSolicitacao(new StatusSolicitacao(StatusSolicitacao.ENVIADA));
		consultador.setCheckStatusSolicitacao(true);
		consultador.setDisabledCheckStatusSolicitacao(true);
		consultador.setDisabledStatusSolicitacao(true);
		
		if (getUsuarioLogado().proReitor() && getModuloObjAtual().isPortalProReitor()){
			if (getUsuarioLogado().getProReitor().getInstituicoes().size() == 1){
				consultador.setDisabledCheckInstituicao(true);
				consultador.setDisabledInstituicao(true);
				consultador.setCheckInstituicao(true);
				consultador.setInstituicao(getUsuarioLogado().getProReitor().getInstituicoes().get(0));
			}
			consultador.setListaIes(getUsuarioLogado().getProReitor().getInstituicoes());
			
			if (ValidatorUtil.isNotEmpty(getUsuarioLogado().getPrograma())){
				consultador.setPrograma((Programa) getUsuarioLogado().getPrograma());
				consultador.setCheckPrograma(true);
			}
		}
		
		consultador.iniciarConversacao();
		consultador.consulta();
		return redirect(LISTAGEM);
	}
	
	public String iniciaAutorizacao(){
		checkTransacao(SolicitacaoProgramaMinterDinterHelper.TRANSACAO_AUTORIZACAO_HOMOLOGACAO);
		return redirect(FORMULARIO);
	}
	
	private boolean valida(){
		
		erros = new ListaMensagens();
		
		if (ValidatorUtil.validateRequired(obj.getSolicitacao().getObservacao(), "Justificativa", erros))
			ValidatorUtil.validateMaxCaracteres(obj.getSolicitacao().getObservacao(), 4000, "Justificativa", erros);
		
		confirmacao.validate(erros);
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	public String autorizar() throws NegocioException, DAOException, ArqException{
		checkTransacao(SolicitacaoProgramaMinterDinterHelper.TRANSACAO_AUTORIZACAO_HOMOLOGACAO);
		
		if (!valida())
			return null;
		
		if (ValidatorUtil.isNotEmpty(anexos))
			obj.getSolicitacao().getDocumentos().addAll(anexos);
		
		processador.autorizar(obj);
		addMensagemInformacao("A solicitação de %s foi autorizada com sucesso.",obj.getTipo().getDescricao());
		
		finalizarConversacao();
		
		return comprovante.iniciaComprovante(obj);
	}
	
	public String retornar() throws NegocioException, DAOException, ArqException{
		checkTransacao(SolicitacaoProgramaMinterDinterHelper.TRANSACAO_AUTORIZACAO_HOMOLOGACAO);
		
		if (!valida())
			return null;
		
		if (ValidatorUtil.isNotEmpty(anexos))
			obj.getSolicitacao().getDocumentos().addAll(anexos);
		
		processador.retornar(obj);
		addMensagemInformacao("A solicitação de %s foi retornada com sucesso.",obj.getTipo().getDescricao());
		
		finalizarConversacao();
		
		return comprovante.iniciaComprovante(obj);
	}
	
	public String recusar() throws NegocioException, DAOException, ArqException{
		checkTransacao(SolicitacaoProgramaMinterDinterHelper.TRANSACAO_AUTORIZACAO_HOMOLOGACAO);
		
		if (!valida())
			return null;
		
		if (ValidatorUtil.isNotEmpty(anexos))
			obj.getSolicitacao().getDocumentos().addAll(anexos);
		
		processador.recusar(obj);
		addMensagemInformacao("A solicitação de %s foi recusada com sucesso.",obj.getTipo().getDescricao());
		
		finalizarConversacao();
		
		return comprovante.iniciaComprovante(obj);
	}
	
	public String getTextoAjudaAnexo(){
		return String.format(MensagemNegocioSolicitacaoMinterDinter.MSG013.getMensagem(),
				StringUtil.geraStringUnicaSeparadaPorVirgula(ProcessadorSolicitacaoMinterDinter.EXTENSAO_VALIDAS),
				ProcessadorSolicitacaoMinterDinter.TAMANHO_MAXIMO_ANEXO_MB);
	}
	
	public boolean isPermiteAcessoProReitor(int status){
		return status == StatusSolicitacao.ENVIADA;
	}
	
	public int getQuantidadePendentes(){
		return quantidadePendentes;
	}
	
	public ConsultadorSolicitacaoProgramaMinterDinterMBean getConsultador() {
		return consultador;
	}

	public void setConsultador(ConsultadorSolicitacaoProgramaMinterDinterMBean consultador) {
		this.consultador = consultador;
	}

	public void adicionaAnexo(){
		
		if (uploadedFile == null){
			addMensagemErro(MensagemNegocioSolicitacaoMinterDinter.MSG012.getMensagem());
			return;
		}

		try {
			Arquivo arquivo = new Arquivo(uploadedFile);
			if (!validaAnexo(arquivo))
				return;
			
			SolicitacaoDocumento anexo = new SolicitacaoDocumento();
			anexo.setTipoDocumento(new TipoDocumento(TipoDocumento.ARQUIVO_ANEXO_SOLICITACAO));
			anexo.setArquivo(arquivo);
			anexos.add(anexo);
			
		} catch (IOException e) {
			addMensagemErro("Ocorreu um erro ao anexar o arquivo informado.");
			e.printStackTrace();
		}

	}

	private boolean validaAnexo(Arquivo arquivo) {
		try {
			
			if (arquivo.isEmpty()){
				addMensagemErro(MensagemNegocioSolicitacaoMinterDinter.MSG012.getMensagem());
				return false;
			}
			
			ListaMensagens erroAnexo = new ListaMensagens();
			
			if (arquivo.getTamanho() > ArquivoUtil.mbyteToByte(ProcessadorSolicitacaoMinterDinter.TAMANHO_MAXIMO_ANEXO_MB))
				erroAnexo.addErro(MensagemNegocioSolicitacaoMinterDinter.MSG011.getMensagem(),ProcessadorSolicitacaoMinterDinter.TAMANHO_MAXIMO_ANEXO_MB);
			
			if (!ProcessadorSolicitacaoMinterDinter.EXTENSAO_VALIDAS.contains(arquivo.getExtensao().toLowerCase()))
				erroAnexo.addErro(MensagemNegocioSolicitacaoMinterDinter.MSG010.getMensagem());
			
			for ( int i = 0; i < obj.getSolicitacao().getDocumentos().size(); i++){
				if (obj.getSolicitacao().getDocumentos().get(i).getArquivo().getNome().equalsIgnoreCase(arquivo.getNome())){
					erroAnexo.addErro("O arquivo já foi anexado anteriormente.");
					break;
				}
			}
			
			for ( int i = 0; i < anexos.size(); i++){
				if (anexos.get(i).getArquivo().getNome().equalsIgnoreCase(arquivo.getNome())){
					erroAnexo.addErro("O arquivo já foi anexado anteriormente.");
					break;
				}
			}
			
			if (!erroAnexo.isEmpty()){
				addMensagens(erroAnexo);
				return false;
			}
			
		} catch (Exception e1) {
			addMensagemErro("Ocorreu um erro ao anexar o arquivo informado.");
			e1.printStackTrace();
			return false;
		}
		
		return true;
	}
	
	public void removeAnexo(EntidadeArquivo a){
		
		if (a.getId() != 0){
			anexos.remove(a);
			return;
		}
		
		for ( int i = 0; i < anexos.size(); i++){
			if (anexos.get(i).getArquivo().getNome().equalsIgnoreCase(a.getArquivo().getNome())){
				anexos.remove(i);
				break;
			}
		}
	}

	@Override
	public List<? extends EntidadeArquivo> getAnexos() {
		return anexos;
	}

	@Override
	public UploadedFile getUploadedFile() {
		return uploadedFile;
	}

	@Override
	public void setUploadedFile(UploadedFile uploaded) {
		this.uploadedFile = uploaded;
	}
	
	public boolean isConcordaComProposta() {
		return concordaComProposta;
	}

	public void setConcordaComProposta(boolean concordaComProposta) {
		this.concordaComProposta = concordaComProposta;
	}
	
}
