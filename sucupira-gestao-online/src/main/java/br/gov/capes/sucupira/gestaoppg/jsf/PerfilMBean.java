package br.gov.capes.sucupira.gestaoppg.jsf;


import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.imageio.ImageIO;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.converter.CnpjConverter;
import br.gov.capes.arq.jsf.converter.CpfConverter;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.PerfilPessoaFisicaDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.PerfilPessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorPerfil;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar operações no que diz respeito ao perfil
 * 
 * @author Mário Melo
 *
 */
@Named("perfilMBean")
@SessionScoped
public class PerfilMBean extends SucupiraMBean<PessoaFisica> {

	private static final String INDEX = "/portais/menu_portal";

	private static final String CADASTRO = "/portais/perfil/formPerfil";

	/** Reponsável pelas validações de regra de negócio referente ao perfil */
	@EJB
	private ProcessadorPerfil processadorPerfil;

	/** Representa uma lista de emails */
	private List<CorreioEletronico> correiosEletronicos;

	/** Representa uma lista de emails removidos */
	private List<CorreioEletronico> correiosEletronicosRemovidos;
	
	/** Representa uma lista de endereços eletrônicos */
	private List<EnderecoURL> enderecosURLs;

	/** Representa uma lista de endereços eletrônicos removidos */
	private List<EnderecoURL> enderecosURLsRemovidos;

	/** Representa um email adicionado ao perfil */
	private CorreioEletronico emailAdicionado;

	/** Representa um email removido do perfil */
	private CorreioEletronico emailRemovido;
	
	/** Representa um email alterado no perfil */
	private CorreioEletronico emailAlterado;

	/** Representa o endereço eletrônico adicionado ao perfil */
	private EnderecoURL homePageAdicionada;

	/** Representa o endereço eletrônico removido do perfil */
	private EnderecoURL homePageRemovida;
	
	/** Representa uma lista de abreviaturas */
	private List<NomeAbnt> abreviaturas;
	
	/** Representa uma lista de abreviaturas removidas */
	private List<NomeAbnt> abreviaturasRemovidas;
	
	/** Representa uma abreviatura adicionada ao perfil */
	private NomeAbnt abreviaturaAdicionada;
	
	/** Representa uma abreviatura removida do perfil */
	private NomeAbnt abreviaturaRemovida;

	/** Representa os documentos */
	private IdentificadorRegistrado identificador;

	/** Representa o usuário associado ao perfil */
	private UsuarioSucupira usuario;

	/** Representa o perfil de pessoa física */
	private PerfilPessoaFisica perfilPessoa;

	/** Responsável pelo anexo de arquivos */
	private UploadedFile uploadedFile;

	/** Responsável pelo armazenamento e recuperação de arquivos */
	private Arquivo arquivo;
	
	/** Indica a remoção de foto do perfil */
	private boolean fotoRemovida;
	
	private Map<Integer, Boolean> abreviaturasPrincipal, emailsPrincipal, homePagesPrincipal;
	
	/** Responsável pelas operações de arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;

	/**
	 * Construtor
	 * 
	 * @throws IOException
	 */
	public PerfilMBean() throws IOException{
		init();
	}

	/**
	 * Inicializa os objetos
	 */
	public void init() {
		obj = new PessoaFisica();

		identificador = new IdentificadorRegistrado();

		enderecosURLs = new ArrayList<EnderecoURL>();
		enderecosURLsRemovidos = new ArrayList<EnderecoURL>();

		correiosEletronicos = new ArrayList<CorreioEletronico>();
		correiosEletronicosRemovidos = new ArrayList<CorreioEletronico>();
		
		abreviaturas = new ArrayList<NomeAbnt>();
		abreviaturasRemovidas = new ArrayList<NomeAbnt>();
		
		emailAdicionado = new CorreioEletronico();
		emailRemovido = new CorreioEletronico();
		
		abreviaturaAdicionada = new NomeAbnt();
		abreviaturaRemovida = new NomeAbnt();

		homePageAdicionada = new EnderecoURL();
		homePageRemovida = new EnderecoURL();
		
		abreviaturasPrincipal = new HashMap<Integer,Boolean>();
		emailsPrincipal = new HashMap<Integer,Boolean>();
		homePagesPrincipal = new HashMap<Integer,Boolean>();

		fotoRemovida = false;
		
	}

	/**
	 * Método responsável por iniciar as operações de alteração do perfil
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String preAlterar() throws DAOException{
		checkTransacao("portais.editarPefil");
		
		init();
		
		obj = getGenericDao().findByPrimaryKey(PessoaFisica.class, getUsuarioLogado().getPessoaFisica().getId());
		obj.setPerfilPessoaFisica(getDao(PerfilPessoaFisicaDao.class).findFotoByPessoa(obj.getId()));

		identificador = obj.getCPFouPassaporte();

		correiosEletronicos = getDao(CorreioEletronicoDao.class).findAllCorreioEletronicoByPessoa(obj.getId());

		Integer cont = 0;
		boolean jaExistePrincipal = false;
		if(correiosEletronicos != null){
			for(CorreioEletronico c : correiosEletronicos){
				if(jaExistePrincipal)
					c.setEmailPrincipal(false);
				
				if(c.isEmailPrincipal())
					jaExistePrincipal = true;
				
				emailsPrincipal.put(cont++, c.isEmailPrincipal());
			}
		}
		
		enderecosURLs = getDao(EnderecoURLDao.class).findAllEnderecosByPessoa(obj.getId());
		
		cont = -1;
		if(enderecosURLs != null){
			for(EnderecoURL e : enderecosURLs){
				cont++;
				homePagesPrincipal.put(cont, e.getInPrincipalFinalidade().equals("S"));
			}
		}
		
		abreviaturas = (List<NomeAbnt>) obj.getNomesAbreviados();
		
		cont = -1;
		for(NomeAbnt n : abreviaturas){
			cont++;
			abreviaturasPrincipal.put(cont, n.getInPrincipal().equals('S'));
		}

		arquivo = null;
		fotoRemovida = false;

		return redirect(CADASTRO);
	}

	/**
	 * Edita o Perfil
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String alterar() throws Exception{
		checkTransacao("portais.editarPefil");

		for(Integer index : emailsPrincipal.keySet()){
			if(emailsPrincipal.get(index)){
				correiosEletronicos.get(index.intValue()).setInPrincipalFinalidade('S');
			}else
				correiosEletronicos.get(index.intValue()).setInPrincipalFinalidade('N');
		}

		for(Integer index : homePagesPrincipal.keySet()){
			if(homePagesPrincipal.get(index)){
				enderecosURLs.get(index.intValue()).setInPrincipalFinalidade("S");
			}else
				enderecosURLs.get(index.intValue()).setInPrincipalFinalidade("N");
		}
		
		for(Integer index : abreviaturasPrincipal.keySet()){
			if(abreviaturasPrincipal.get(index)){
				abreviaturas.get(index.intValue()).setInPrincipal('S');
			}else
				abreviaturas.get(index.intValue()).setInPrincipal('N');
		}
		
		if(!validate())
			return null;

		
		PerfilPessoaFisica ppf = processadorPerfil.alterarPerfil(getUsuarioLogado() ,obj, correiosEletronicos, correiosEletronicosRemovidos, 
				enderecosURLs, enderecosURLsRemovidos, abreviaturas, abreviaturasRemovidas, arquivo, fotoRemovida);
		
		if(fotoRemovida)
			getUsuarioLogado().getPessoaFisica().setPerfilPessoaFisica(null);
		else
			getUsuarioLogado().getPessoaFisica().setPerfilPessoaFisica(ppf);
		
		arquivo = null;
		fotoRemovida = false;
		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Perfil");
		getUsuarioLogado().setEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(getUsuarioLogado().getPessoaFisica().getId()));

		return redirect(INDEX);
	}

	/**
	 * Reponsável por adicionar email ao perfil
	 */
	public void adicionarEmail(){
		
		if(emailAdicionado != null && emailAdicionado.getDsCorreioEletronico() != null){
			emailAdicionado.setDsCorreioEletronico(emailAdicionado.getDsCorreioEletronico().trim());
		}
		
		if(validateCorreioEletronico(emailAdicionado)){
			emailAdicionado.setDhUltimaAlteracao(new Date());
			emailAdicionado.setDsUsuarioUltimaAlteracao("Sucupira");
			emailAdicionado.setFinalidadeEndereco(new TipoFinalidadeEndereco(5));
			emailAdicionado.setPessoa(obj);
			
			correiosEletronicos.add(emailAdicionado);
			emailsPrincipal.put(emailsPrincipal.size(), false);
			
			emailAdicionado = new CorreioEletronico();
		}
	}

	/**
	 * Responsável por remover email do perfil
	 */
	public void removerEmail(){
		Integer cont = Integer.valueOf(-1);
		if(emailRemovido.getId() == 0){
			for(CorreioEletronico c : correiosEletronicos){
				cont++;
				if(c.getDsCorreioEletronico().trim().equals(emailRemovido.getDsCorreioEletronico().trim())){
					correiosEletronicos.remove(c);
					for(int i=cont; i<emailsPrincipal.size()-1; i++){
						emailsPrincipal.put(cont, emailsPrincipal.get(i+1));
					}
					emailsPrincipal.remove(emailsPrincipal.size()-1);
					break;
				}
			}
		}else{
			for(CorreioEletronico c : correiosEletronicos){
				cont++;
				if(c.getId() == emailRemovido.getId()){
					correiosEletronicos.remove(c);
					for(int i=cont; i<emailsPrincipal.size()-1; i++){
						emailsPrincipal.put(cont, emailsPrincipal.get(i+1));
					}
					emailsPrincipal.remove(emailsPrincipal.size()-1);
					break;
				}
			}
			correiosEletronicosRemovidos.add(emailRemovido);
		}
	}

	/**
	 * Responsável por adicionar endereço eletrônico ao perfil
	 */
	public void adicionarEnderecoURL(){
		homePageAdicionada.setDsUrl(homePageAdicionada.getDsUrl());

		if(validateEnderecoURL(homePageAdicionada)){
			homePageAdicionada.setDhUltimaAlteracao(new Date());
			homePageAdicionada.setDsUsuarioUltimaAlteracao("carga_sybase");
			homePageAdicionada.setFinalidadeEndereco(new TipoFinalidadeEndereco(5));
			homePageAdicionada.setPessoa(obj);
			
			enderecosURLs.add(homePageAdicionada);
			homePagesPrincipal.put(homePagesPrincipal.size(), false);
			
			homePageAdicionada = new EnderecoURL();
		}
	}
	
	/**
	 * Método responsável em retirar um enreço eletrônico associado ao perfil
	 */
	public void removerEnderecoURL(){
		Integer cont = Integer.valueOf(-1);
		if(homePageRemovida.getId() == 0)
			for(EnderecoURL e : enderecosURLs){
				cont++;
				if(e.getDsUrl().trim().equals(homePageRemovida.getDsUrl().trim())){
					enderecosURLs.remove(e);
					for(int i=cont; i<homePagesPrincipal.size()-1; i++){
						homePagesPrincipal.put(cont, homePagesPrincipal.get(i+1));
					}
					homePagesPrincipal.remove(homePagesPrincipal.size()-1);
					break;
				}
			}
		else{
			for(EnderecoURL e : enderecosURLs){
				cont++;
				if(e.getId() == homePageRemovida.getId()){
					enderecosURLs.remove(e);
					for(int i=cont; i<homePagesPrincipal.size()-1; i++){
						homePagesPrincipal.put(cont, homePagesPrincipal.get(i+1));
					}
					homePagesPrincipal.remove(homePagesPrincipal.size()-1);
					break;
				}
			}
			enderecosURLsRemovidos.add(homePageRemovida);
		}
	}
	
	/**
	 * Método responsável em adicionar um nome abreviado ao perfil
	 */
	public void adicionarAbreviatura(){
		if(validateAbreviatura(abreviaturaAdicionada)){
			abreviaturaAdicionada.setPessoaFisica(obj);
			abreviaturaAdicionada.setInPrincipal('N');
			abreviaturaAdicionada.setNomeAbntPrincipal(false);

			abreviaturas.add(abreviaturaAdicionada);
			abreviaturasPrincipal.put(abreviaturasPrincipal.size(), false);
			
			abreviaturaAdicionada = new NomeAbnt();
		}
	}
	
	/**
	 * Método responsável em remover uma abreviatura do perfil
	 */
	public void removerAbreviatura(){
		Integer cont = Integer.valueOf(-1);
		if(abreviaturaRemovida.getId() == 0){
			for(NomeAbnt n : abreviaturas){
				cont++;
				if(n.getNmAbreviadoAbnt().trim().equals(abreviaturaRemovida.getNmAbreviadoAbnt().trim())){
					abreviaturas.remove(n);
					for(int i=cont; i<abreviaturasPrincipal.size()-1; i++){
						abreviaturasPrincipal.put(cont, abreviaturasPrincipal.get(i+1));
					}
					abreviaturasPrincipal.remove(abreviaturasPrincipal.size()-1);
					break;
				}
			}
		}else{
			for(NomeAbnt n : abreviaturas){
				cont++;
				if(n.getId() == abreviaturaRemovida.getId()){
					abreviaturas.remove(n);
					for(int i=cont; i<abreviaturasPrincipal.size()-1; i++){
						abreviaturasPrincipal.put(cont, abreviaturasPrincipal.get(i+1));
					}
					abreviaturasPrincipal.remove(abreviaturasPrincipal.size()-1);
					break;
				}
			}
			
			abreviaturasRemovidas.add(abreviaturaRemovida);
		}
	}

	/**
	 * Método responsável em validar o campo com os nomes abreviados no perfil
	 * 
	 * @param abreviaturaAdicionada2
	 * @return
	 */
	private boolean validateAbreviatura(NomeAbnt abreviaturaAdicionada2) {
		ListaMensagens lista = new ListaMensagens();

		ValidatorUtil.validateRequired(abreviaturaAdicionada2.getNmAbreviadoAbnt(), "Abreviatura", lista);
		
		for(NomeAbnt n : abreviaturas){
			if(n.getNmAbreviadoAbnt().trim().equals(abreviaturaAdicionada2.getNmAbreviadoAbnt().trim()))
				lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Abreviatura");
		}
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}

	/**
	 * Método que submete o arquivo para o mbean
	 * 
	 * @throws IOException
	 */
	public String atualizarFotoPerfil() throws Exception{
		arquivo = null;
		if(uploadedFile != null){
			if(!(uploadedFile.getContentType().trim().equals("image/jpeg") 
					|| uploadedFile.getContentType().trim().equals("image/jpg")
					|| uploadedFile.getContentType().trim().equals("image/png"))){

				addMensagemErro("Apenas arquivos png, jpg ou jpeg são permitidos.");
			}else if((uploadedFile.getSize()/1024) >= 2048){
				addMensagemErro("O arquivo que está tentando enviar ultrapassa o limite de 2MB");
				return null;
			}else{
				arquivo = new Arquivo(uploadedFile);
				fotoRemovida = false;
			}
		}else{
			addMensagemErro("É necessário Adicionar uma foto para upload.");
		}

		return null;
	}
	
	/**
	 * Método responsável em remover a foto existen no perfil
	 * 
	 * @throws Exception
	 */
	public void removerFotoPerfil() throws Exception{
		arquivo = null;
		fotoRemovida = true;
//		processadorPerfil.alterarPerfil(getUsuarioLogado() ,obj, correiosEletronicos, correiosEletronicosRemovidos, 
//				enderecosURLs, enderecosURLsRemovidos, abreviaturas, abreviaturasRemovidas, arquivo, fotoRemovida);
	}

	/** Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		int contadorPrincipal = 0;


		if(correiosEletronicos.isEmpty())
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "E-mail");
		else{
			contadorPrincipal=0;
			for(CorreioEletronico c : correiosEletronicos){
				if(c.getInPrincipalFinalidade().equals('S'))
					contadorPrincipal++;
				
			}
			
			if(contadorPrincipal>1)
				lista.addErro("Só é permitido um email como principal.");
			
			if(contadorPrincipal == 0)
				lista.addErro("É necessário indicar um e-mail como principal.");
			
		}
		
		contadorPrincipal=0;
		for(NomeAbnt n : abreviaturas){
			if(n.getInPrincipal().equals('S'))
				contadorPrincipal++;
		}
			
		if(contadorPrincipal>1)
			lista.addErro("Só é permitido uma Abrevitura como principal.");
		
		if(contadorPrincipal == 0)
			lista.addErro("É necessário indicar uma Abreviatura como principal.");
		
		
		if(!enderecosURLs.isEmpty()){
			contadorPrincipal = 0;
			for(EnderecoURL c : enderecosURLs){
				if(c.getInPrincipalFinalidade().equals("S")){
					contadorPrincipal++;
				}
			}
			
			if(contadorPrincipal>1)
				lista.addErro("Só é permitido uma Homepage como principal.");
			
			if(contadorPrincipal == 0)
				lista.addErro("É necessário indicar uma Homepage como principal.");
		}
		
		addMensagens(lista);

		if(lista.isEmpty())
			return true;
		return false;
	}

	/**
	 * Método responsável em verificar se o email associado ao perfil é válido
	 * 
	 * @param correioEletronico
	 * @return
	 */
	public boolean validateCorreioEletronico(CorreioEletronico correioEletronico){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(correioEletronico.getDsCorreioEletronico(), "E-mail", lista);
		ValidatorUtil.validateEmail(correioEletronico.getDsCorreioEletronico(), lista);

		for(CorreioEletronico c : correiosEletronicos){
			if(c.getDsCorreioEletronico().trim().equalsIgnoreCase(correioEletronico.getDsCorreioEletronico().trim())){
				lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Email");
				break;
			}
		}

		addMensagens(lista);

		return lista.isEmpty();
	}

	/**
	 * Método responsável em verificar se endereço eletrônico associado ao perfil é válido
	 * 
	 * @param enderecoURL
	 * @return
	 */
	public boolean validateEnderecoURL(EnderecoURL enderecoURL){
		ListaMensagens lista = new ListaMensagens();

		for(EnderecoURL e : enderecosURLs){
			if(e.getDsUrl().trim().equals(enderecoURL.getDsUrl().trim())){
				lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Homepage");
			}
		}

		ValidatorUtil.validateRequired(enderecoURL.getDsUrl(), "Homepage", lista);
		ValidatorUtil.validateUrl(enderecoURL.getDsUrl(), lista);

		addMensagens(lista);

		if(lista.isEmpty())
			return true;
		return false;
	}

	/**
	 * Responsável na visualização da foto existente no perfil
	 * 
	 * @throws Exception
	 */
	public void mostrarFotoPerfil() throws Exception{
		if(ValidatorUtil.isEmpty(perfilPessoa)){
			perfilPessoa = getDao(PerfilPessoaFisicaDao.class).findFotoByPessoa(obj.getId());
		}
		arquivoMBean.recuperaArquivo(perfilPessoa.getIdArquivo());
	}

	public void paint() throws Exception{
		paint(getExternalContext().getResponseOutputStream());
	}

	/**
	 * Responsável na edição da foto asociada ao perfil
	 * 
	 * @param out
	 * @throws Exception
	 */
	public void paint(OutputStream out) throws Exception{  
		BufferedImage img = ImageIO.read(arquivo.getConteudo());  
		ImageIO.write(img,arquivo.getExtensao(),out);  
	}  

	/**
	 * Método responsável na visualização da titulação do usuário
	 * 
	 * @return
	 */
	public String mostrarTitulacao(){
		String tituloPessoaFisica = (String) getDao(TituloPessoaFisicaDao.class).findTitulacaoMaisRecenteByPessoa(obj.getId());

		if(tituloPessoaFisica != null)
			return tituloPessoaFisica;
		
		return null;
	}

	/**
	 * Responsável pela exibição das Instituições de Ensino associada ao usuário
	 * 
	 * @return
	 * @throws Exception
	 */
	public String mostrarNomeIes() throws Exception{
		if(getUsuarioLogado().getCoordenador() != null)
			return getUsuarioLogado().getCoordenador().getPessoaIes().getNmPessoa();
		else if(getUsuarioLogado().getIes() != null)
			return getUsuarioLogado().getIes().getNmPessoa();
		else
			return null;
	}

	/**
	 * Método responsável pela exibição do tipo de documento passado
	 * 
	 * @return
	 */
	public String mostrarTipoDocumento(){
		if(identificador == null)
			return "";
		return identificador.getDescricaoTipoIdentificador();
	}

	/**
	 * Método responsável pela exibição de documento passado
	 * 
	 * @return
	 */
	public String mostrarNumeroDocumento(){
		String retorno = "";
		if(identificador != null && identificador.getTipoIdentificadorRegistrado() != null){
			if(identificador.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.CPF){
				CpfConverter cpf = new CpfConverter();
				
				retorno = cpf.getAsString(null, null, identificador.getNumeroIdentificadorRegistrado());
			}else{
				CnpjConverter cnpj = new CnpjConverter();
				
				retorno = cnpj.getAsString(null, null, identificador.getNumeroIdentificadorRegistrado());
			}
		}
			
		return retorno;
	}
	
	/**
	 * Método responsável pelo link de alteração de senha do usuário
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public String getLinkAlteracaoSenha() throws DAOException, ConfiguracaoAmbienteException{
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.LINK_ALTERAR_SENHA);
	}

	/**
	 * Cancela a operação de edição do perfil do usuário
	 * 
	 * @return
	 */
	public String cancelar(){
		init();
		return INDEX;
	}
	
	/**
	 * Link parametrizado para o link de editar perfil
	 * 
	 * @return
	 */
	public String getLinkEditarPerfil() {
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.LINK_EDITAR_PERFIL);
	}
	
	public UsuarioSucupira getUsuario() {
		return usuario;
	}

	public void setUsuario(UsuarioSucupira usuario) {
		this.usuario = usuario;
	}

	public List<CorreioEletronico> getCorreiosEletronicos() {
		return correiosEletronicos;
	}

	public void setCorreiosEletronicos(List<CorreioEletronico> correiosEletronicos) {
		this.correiosEletronicos = correiosEletronicos;
	}

	public CorreioEletronico getEmailAdicionado() {
		return emailAdicionado;
	}

	public void setEmailAdicionado(CorreioEletronico emailAdicionado) {
		this.emailAdicionado = emailAdicionado;
	}

	public CorreioEletronico getEmailRemovido() {
		return emailRemovido;
	}

	public void setEmailRemovido(CorreioEletronico emailRemovido) {
		this.emailRemovido = emailRemovido;
	}

	public List<EnderecoURL> getEnderecosURLs() {
		return enderecosURLs;
	}

	public void setEnderecosURLs(List<EnderecoURL> enderecosURLs) {
		this.enderecosURLs = enderecosURLs;
	}

	public EnderecoURL getHomePageAdicionada() {
		return homePageAdicionada;
	}

	public void setHomePageAdicionada(EnderecoURL homePageAdicionada) {
		this.homePageAdicionada = homePageAdicionada;
	}

	public EnderecoURL getHomePageRemovida() {
		return homePageRemovida;
	}

	public void setHomePageRemovida(EnderecoURL homePageRemovida) {
		this.homePageRemovida = homePageRemovida;
	}

	public UploadedFile getUploadedFile() {
		return uploadedFile;
	}

	public void setUploadedFile(UploadedFile uploadedFile) {
		this.uploadedFile = uploadedFile;
	}

	public PerfilPessoaFisica getPerfilPessoa() {
		return perfilPessoa;
	}

	public void setPerfilPessoa(PerfilPessoaFisica perfilPessoa) {
		this.perfilPessoa = perfilPessoa;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	public CorreioEletronico getEmailAlterado() {
		return emailAlterado;
	}

	public void setEmailAlterado(CorreioEletronico emailAlterado) {
		this.emailAlterado = emailAlterado;
	}

	public boolean isFotoRemovida() {
		return fotoRemovida;
	}

	public void setFotoRemovida(boolean fotoRemovida) {
		this.fotoRemovida = fotoRemovida;
	}

	public List<NomeAbnt> getAbreviaturas() {
		return abreviaturas;
	}

	public void setAbreviaturas(List<NomeAbnt> abreviaturas) {
		this.abreviaturas = abreviaturas;
	}

	public NomeAbnt getAbreviaturaRemovida() {
		return abreviaturaRemovida;
	}

	public void setAbreviaturaRemovida(NomeAbnt abreviaturaRemovida) {
		this.abreviaturaRemovida = abreviaturaRemovida;
	}

	public NomeAbnt getAbreviaturaAdicionada() {
		return abreviaturaAdicionada;
	}

	public void setAbreviaturaAdicionada(NomeAbnt abreviaturaAdicionada) {
		this.abreviaturaAdicionada = abreviaturaAdicionada;
	}

	public List<NomeAbnt> getAbreviaturasRemovidas() {
		return abreviaturasRemovidas;
	}

	public void setAbreviaturasRemovidas(List<NomeAbnt> abreviaturasRemovidas) {
		this.abreviaturasRemovidas = abreviaturasRemovidas;
	}

	public Map<Integer, Boolean> getAbreviaturasPrincipal() {
		return abreviaturasPrincipal;
	}

	public void setAbreviaturasPrincipal(Map<Integer, Boolean> abreviaturasPrincipal) {
		this.abreviaturasPrincipal = abreviaturasPrincipal;
	}

	public Map<Integer, Boolean> getEmailsPrincipal() {
		return emailsPrincipal;
	}

	public void setEmailsPrincipal(Map<Integer, Boolean> emailsPrincipal) {
		this.emailsPrincipal = emailsPrincipal;
	}

	public Map<Integer, Boolean> getHomePagesPrincipal() {
		return homePagesPrincipal;
	}

	public void setHomePagesPrincipal(Map<Integer, Boolean> homePagesPrincipal) {
		this.homePagesPrincipal = homePagesPrincipal;
	}


}
