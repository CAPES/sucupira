package br.gov.capes.sucupira.avaliacao.jsf;

import java.awt.image.BufferedImage;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.RequestScoped;
import javax.faces.context.FacesContext;
import javax.imageio.ImageIO;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.http.HttpServletRequest;

import com.google.zxing.WriterException;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.google_auth.GoogleAuthenticatorUtil;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.sucupira.avaliacao.dao.TokenAcessoFichaDao;
import br.gov.capes.sucupira.avaliacao.dominio.TokenAcessoFicha;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorTokenAcessoFicha;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@Named
@RequestScoped
public class VerificacaoAcessoFichaMBean implements Serializable {
	
	@Inject
	private InfoUsuarioBean info;
	
	@Inject
	private TokenAcessoFichaDao dao;
	
	@EJB
	private ProcessadorTokenAcessoFicha processador;
	
	private final static String FICHA_PREENCHIMENTO = "/avaliacao/preenchimentoFichaAvaliacao/formPreenchimentoFicha";
	private final static String LISTA_FICHA_PREENCHIMENTO = "/avaliacao/preenchimentoFichaAvaliacao/listaPreenchimentoFicha";
	
	private final static String FICHA_RECONSIDERACAO = "/avaliacao/reconsideracao/formPreenchimentoFicha";
	private final static String LISTA_FICHA_RECONSIDERACAO = "/avaliacao/reconsideracao/listaPreenchimentoReconsideracao";
	
	private final static String VERIFICACAO = "/avaliacao/acessoFicha/verificacao";
	
	private String codigo;
	
	private boolean isReconsideracao;
	
	@PostConstruct
	private void init() throws NegocioException {
		if(!dao.existeTokenAtivo(info.getUsuario().getPessoaFisica().getId())) {
			processador.geraTokenAcesso(info.getUsuario().getPessoaFisica());
		}
		
		this.isReconsideracao = Boolean.valueOf(getRequest().getParameter("reconsideracao"));
	}
	
	private HttpServletRequest getRequest() {
		return (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
	}
	
	private SucupiraTempFile getQrcode() throws NegocioException {
		
		TokenAcessoFicha token = dao.findAtivoByIdPessoa(info.getUsuario().getPessoaFisica().getId());
		if (token == null)
			throw new NegocioException("Ocorreu um erro ao recuperar o código de acesso.");
		
		String barcode = GoogleAuthenticatorUtil.getGoogleAuthenticatorBarCode(token.getSecretKey(), info.getUsuario().getLogin(), "Capes: Acesso a Ficha de Avaliação");
		SucupiraTempFile file = new SucupiraTempFile();
		try {
			GoogleAuthenticatorUtil.createQRCode(barcode, file, 400, 400);
		} catch (WriterException | IOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao gerar o código de acesso.");
		}
		
		return file;
	}

	public void processaImagem(OutputStream os, Object data) throws NegocioException, IOException {
		
		InputStream is = new FileInputStream(getQrcode());
		BufferedImage img = ImageIO.read(is);
		if(img != null){
			ImageIO.write(img, "png", os);
		}
	}
	
	public boolean isExibeQrcode() {
		TokenAcessoFicha token = dao.findAtivoByIdPessoa(info.getUsuario().getPessoaFisica().getId());
		return token != null && !token.isUtilizado();
	}
	
	public String acesso() throws NegocioException {
		
		TokenAcessoFicha token = dao.findAtivoByIdPessoa(info.getUsuario().getPessoaFisica().getId());
		if (token == null)
			throw new NegocioException("Ocorreu um erro ao recuperar o código de acesso.");
		
		if (GoogleAuthenticatorUtil.getTOTPCode(token.getSecretKey()).equals(codigo)) {
			HttpServletRequest req = (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
			req.getSession().setAttribute("acessoFicha", System.currentTimeMillis());
			processador.marcaAcesso(info.getUsuario().getPessoaFisica());
			if (isReconsideracao)
				return FICHA_RECONSIDERACAO;
				
			return FICHA_PREENCHIMENTO;
		}
		ListaMensagemUtil.addMensagemErro("O código informado é inválido.");
		return null;
	}
	
	public String renova() throws NegocioException {
		TokenAcessoFicha token = dao.findAtivoByIdPessoa(info.getUsuario().getPessoaFisica().getId());
		if (token == null)
			throw new NegocioException("Ocorreu um erro ao recuperar o código de acesso.");
		
		processador.inativarTokenAcesso(info.getUsuario().getPessoaFisica());
		
		return VERIFICACAO;
	}
	
	public String cancelar() {
		if (isReconsideracao)
			return LISTA_FICHA_RECONSIDERACAO;
			
		return LISTA_FICHA_PREENCHIMENTO;
	}
	
	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public boolean isReconsideracao() {
		return isReconsideracao;
	}

	public void setReconsideracao(boolean isReconsideracao) {
		this.isReconsideracao = isReconsideracao;
	}
	
}
