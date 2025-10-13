package br.gov.capes.sucupira.gestaoppg.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.Transient;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.email.MailBody;
import br.gov.capes.arq.email.ServiceEmail;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.exceptions.SegurancaException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.CoordenacaoAreaDao;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.CoordenacaoArea;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.saclegado.dao.SicaBolsaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.SicaBolsaPessoa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * ManagedBean responsável por controlar o fluxo da listagem de coordenadores de Área de Avaliação.
 * 
 * @author Thiago Adelino
 *
 */
@Named
@SessionScoped
public class ManutencaoCoordenadoresAreaAvaliacaoMBean extends SucupiraMBean<AreaAvaliacao>{
	
	/** String que representa o caminho para a página de listagem */
	private static final String LISTAGEM = "/gestaoppg/coordenadorAreaAvaliacao/listaCoordenadorAreaAvaliacao";
	
	/** String que representa o caminho para a página de cadastro */
	private static final String CADASTRO = "/gestaoppg/coordenadorAreaAvaliacao/formCoordenadorAreaAvaliacao";
	
	/** String que representa a visualização de envio de mensagem */
	private static final String VIEW_ENVIO_MENSAGEM = "/gestaoppg/coordenadorAreaAvaliacao/envioMensagem";
	
	private static final String VISUALIZAR = "/gestaoppg/coordenadorAreaAvaliacao/viewCoordenadorAreaAvaliacao";
	
	/** Atributos utilizados no filtro */
	private AreaAvaliacao areaConsulta;
	private String nomePessoaCoordenador;
	
	/** Booleans utilizados nos checkbox de filtro */
	private boolean filtroAreaAvaliacao;
	private boolean filtroPessoaCoordenador;
	
	/** Atributos que serão populados para visualização no popup */
	private AreaAvaliacao areaAvaliacaoVisualizada;
	private TituloPessoaFisica titulacaoCoordenador;
	private TituloPessoaFisica titulacaoAdjunto;
	private TituloPessoaFisica titulacaoAdjuntoProfissional;
	private CoordenacaoArea coordenacaoArea;

	/** Boolean que indica se a operação atual é de alteração do Docente */
	private boolean alterarPessoa;
	
	/** Boolean que indica se os dados da pessoa devem ser desativados*/
	private boolean disableDados;
	
	/** Representa as áreas de avaliação */
	private AreaAvaliacao areaAvaliacaoCadastro;
	
	private br.gov.capes.corporativo.dominio.PessoaFisica coordenador;
	
	/** Representa as informações de envio de email pelo coordenador */
	private CorreioEletronico correioEletronicoCoordenador;
	
	/** Responsável pelas informações de Documento de Coordenador */
	private IdentificadorRegistrado identificadorRegistradoCoordenador;
	
	/** Representa os dados de Coordenador Adjunto */
	private br.gov.capes.corporativo.dominio.PessoaFisica coordenadorAdjunto;
	
	/** Responsável pelas informações de envio de email de Coordenador Adjunto */
	private CorreioEletronico correioEletronicoAdjunto;
	
	/** Responsável pelos dados de documento de Coordenador Adjunto */
	private IdentificadorRegistrado identificadorRegistradoAdjunto;
	
	/** Lista os coordenadores */
	private List<AreaAvaliacao> coordArea;
	
	/** Representa o início da data de vigência do coordenador */
	private Date inicioVigencia;
	
	/** Representa o fim da data de vigência do coordenador */
	private Date fimVigencia;
	
	/** Representa os dados de uma Instituição de Ensino */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Verifica o cadastro de um coordenador adjunto */
	private boolean cadastrarAdjunto;
	
	/** Verifica se é permitido alteração */
	private boolean alterar;
	
	/** Atributos utilizados no envio do e-mail. */
	private String cc;
	private String mensagem;
	private String titulo;
	private UploadedFile uploadedFile;
	private List<UploadedFile> files;
	
	/** Atributos que serão populados nas informações referentes a 
	 * Instituição de Ensino */
	private boolean checkInstituicao;
	private InstituicaoEnsino iesConsulta;
	
	//@EJB
	//private ProcessadorCoordenadorArea processadorCoordenador;
	
	/** Coleção de Áreas de Avaliação. Utilizada na listagem. */
	private Collection<AreaAvaliacao> areasAvaliacao;
	
	/** Atributo responsável pelas consultas referenes ao Correio Eletrônico */
	@Inject 
	private CorreioEletronicoDao correioEletronicoDao;
	
	/** Atributo responsável pelo gerenciamento de pessoas */
	@Inject
	private ServicoPessoa servicoPessoa;
	
	/** Responsável pelo envio de email */
	@EJB
	private ServiceEmail serviceEmail;
	
	@Transient
	private SicaBolsaPessoa sicaBolsaPessoaCoordenador, sicaBolsaPessoaAdjunto, sicaBolsaPessoaAdjuntoProfissional;
	
	/**
	 * Método que realiza a inicialização dos dados da listagem
	 */
	public void reset(){
		areaAvaliacaoCadastro = new AreaAvaliacao();
		coordenador = new br.gov.capes.corporativo.dominio.PessoaFisica();
		identificadorRegistradoCoordenador = new IdentificadorRegistrado();
		TipoIdentificadorRegistrado tir = new TipoIdentificadorRegistrado();
		tir.setId(TipoIdentificadorRegistrado.CPF);
		identificadorRegistradoCoordenador.setTipoIdentificadorRegistrado(tir);
		correioEletronicoCoordenador = new CorreioEletronico();

		coordenadorAdjunto = new br.gov.capes.corporativo.dominio.PessoaFisica();
		identificadorRegistradoAdjunto  = new IdentificadorRegistrado();
		identificadorRegistradoAdjunto.setTipoIdentificadorRegistrado(tir);
		correioEletronicoAdjunto  = new CorreioEletronico();

		alterarPessoa = false;
		disableDados = false;
		inicioVigencia = null;
		fimVigencia = null;
		cadastrarAdjunto = false;
		alterar = false;
		checkInstituicao = false;
		iesConsulta = new InstituicaoEnsino();
		titulacaoAdjuntoProfissional = new TituloPessoaFisica();
		
		coordArea = new ArrayList<AreaAvaliacao>();
		
		instituicaoEnsino = new InstituicaoEnsino();
		
		areasAvaliacao = new ArrayList<AreaAvaliacao>();
		filtroAreaAvaliacao = false;
		filtroPessoaCoordenador = false;
		nomePessoaCoordenador = "";
		areaConsulta = new AreaAvaliacao();
		
		resetSicaBolsa();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Limpa os dados das bolsas de produtividade
	 */
	public void resetSicaBolsa(){
		sicaBolsaPessoaCoordenador = new SicaBolsaPessoa();
		sicaBolsaPessoaCoordenador.inicializaDados();
		
		sicaBolsaPessoaAdjunto = new SicaBolsaPessoa();
		sicaBolsaPessoaAdjunto.inicializaDados();
		
		sicaBolsaPessoaAdjuntoProfissional = new SicaBolsaPessoa();
		sicaBolsaPessoaAdjuntoProfissional.inicializaDados();
	}

	/**
	 * Método responsável pela realização de busca
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public String buscar() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao("gestaoppg.coordAreaAvaliacao.gerenciar");
		
		setPaginacao(new PaginacaoListagem(1));
		
		
		validaCamposConsulta();
		if(isExisteMensagens())
			return LISTAGEM;
		
		carregarDadosListagem();
		
		if(isEmpty(coordArea))
			addMensagemErro("Nenhum coordenador ou adjunto de área de avaliação está associado aos dados informados.");
		
		return LISTAGEM;
	}
	
	/**
	 * Método responsável pela atualização de dados de CPF
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void atualizarValoresPessoaCPF(AjaxBehaviorEvent e ) throws DAOException {
		
		if(identificadorRegistradoCoordenador.getNumeroIdentificadorRegistrado() != null){
			atualizarCPFCoordenador(e);
		}
		if(identificadorRegistradoAdjunto.getNumeroIdentificadorRegistrado() != null){
			atualizarCPFAjdunto(e);
		}
	}
	
	/**
	 * Método responsável pela atualização de dados de CPF do coordenador
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void atualizarCPFCoordenador(AjaxBehaviorEvent e) throws DAOException {
	
		coordenador = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(
				identificadorRegistradoCoordenador.getNumeroIdentificadorRegistrado(), 
				identificadorRegistradoCoordenador.getTipoIdentificadorRegistrado().getId());
		
		if(isEmpty(coordenador)){
			coordenador = new br.gov.capes.corporativo.dominio.PessoaFisica();
			correioEletronicoCoordenador = new CorreioEletronico();
	
			Pais pais = getGenericDao().findByPrimaryKey(Pais.class, Pais.PAIS_BRASIL);
			coordenador.setPais(pais);
			
		}else{
			
			if(coordenador.getEnderecosFisicos() != null){
				coordenador.getEnderecosFisicos().iterator();
			}
			if(coordenador.getTelefones() != null){
				coordenador.getTelefones().iterator();
			}
			
			correioEletronicoCoordenador = correioEletronicoDao.findCorreioEletronicoByPessoa(coordenador.getId());
			
			if(coordenador.getEmails() != null && !coordenador.getEmails().isEmpty()){
				correioEletronicoCoordenador = ((List<CorreioEletronico>) coordenador.getEmails()).get(0);
			}
			
			if(correioEletronicoCoordenador == null)
				correioEletronicoCoordenador = new CorreioEletronico();		
		}
		
		getGenericDao().clearSession();

		//Se for CPF faz a busca na receita
		if(identificadorRegistradoCoordenador.getTipoIdentificadorRegistrado().isCPF()){
			//Se for CPF blokeia a edicao dos dados
			disableDados = true;
			//Se os CPF nao for vazio busca na receita
			if(identificadorRegistradoCoordenador.getNumeroIdentificadorRegistrado() != null && !identificadorRegistradoCoordenador.getNumeroIdentificadorRegistrado().isEmpty()){
				try {
					disableDados = servicoPessoa.carregarPessoaFisica(identificadorRegistradoCoordenador.getNumeroIdentificadorRegistrado(), coordenador, getUsuarioLogado().getLogin());
					
				} catch (Exception e1) {
					addMensagemErroAjax("CPF informado é inválido e/ou não consta na base de dados da receita Federal", e.getComponent().getClientId());
	
					e1.printStackTrace();
				}
			}
		}else{
			//Caso seja Passaporte desblokeia os dados
			coordenador.setPais(new Pais());
			disableDados = false;
		}
		
	}
	
	/**
	 * Responsável pela atualização de dados de CPF de coordenador adjunto
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void atualizarCPFAjdunto(AjaxBehaviorEvent e) throws DAOException {
		
		coordenadorAdjunto = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(
				identificadorRegistradoAdjunto.getNumeroIdentificadorRegistrado(), 
				identificadorRegistradoAdjunto.getTipoIdentificadorRegistrado().getId());
		
		if(isEmpty(coordenadorAdjunto)){
			coordenadorAdjunto = new br.gov.capes.corporativo.dominio.PessoaFisica();
			correioEletronicoAdjunto = new CorreioEletronico();
	
			Pais pais = getGenericDao().findByPrimaryKey(Pais.class, Pais.PAIS_BRASIL);
			coordenadorAdjunto.setPais(pais);
			
		}else{
			
			if(coordenadorAdjunto.getEnderecosFisicos() != null){
				coordenadorAdjunto.getEnderecosFisicos().iterator();
			}
			if(coordenadorAdjunto.getTelefones() != null){
				coordenadorAdjunto.getTelefones().iterator();
			}
			
			
			correioEletronicoAdjunto = correioEletronicoDao.findCorreioEletronicoByPessoa(coordenadorAdjunto.getId());
			
			if(coordenadorAdjunto.getEmails() != null && !coordenadorAdjunto.getEmails().isEmpty()){
				correioEletronicoAdjunto = ((List<CorreioEletronico>) coordenadorAdjunto.getEmails()).get(0);
			}
			
			if(correioEletronicoAdjunto == null)
				correioEletronicoAdjunto = new CorreioEletronico();		
		}
		
		getGenericDao().clearSession();

		//Se for CPF faz a busca na receita
		if(identificadorRegistradoAdjunto.getTipoIdentificadorRegistrado().isCPF()){
			//Se for CPF blokeia a edicao dos dados
			disableDados = true;
			//Se os CPF nao for vazio busca na receita
			if(identificadorRegistradoAdjunto.getNumeroIdentificadorRegistrado() != null && !identificadorRegistradoAdjunto.getNumeroIdentificadorRegistrado().isEmpty()){
				try {
					disableDados = servicoPessoa.carregarPessoaFisica(identificadorRegistradoAdjunto.getNumeroIdentificadorRegistrado(), coordenadorAdjunto, getUsuarioLogado().getLogin());
					
				} catch (Exception e1) {
					addMensagemErroAjax("CPF informado é inválido e/ou não consta na base de dados da receita Federal", e.getComponent().getClientId());
	
					e1.printStackTrace();
				}
			}
		}else{
			//Caso seja Passaporte desblokeia os dados
			coordenadorAdjunto.setPais(new Pais());
			disableDados = false;
		}
		
	}
	
	public boolean soContemNumeros(String texto) {  
		if(texto == null)  
			return false;  
		for (char letra : texto.toCharArray())  
			if(letra < '0' || letra > '9')  
		    return false;  
		return true;  
		
	} 
	
	/**
	 * Método responsável pela validação de dados de cadastro do coordenador
	 */
	public void validarCamposCadastroCoordenador(){
		
		if(identificadorRegistradoCoordenador == null)
			identificadorRegistradoCoordenador = new IdentificadorRegistrado();
		
		if(isEmpty(identificadorRegistradoCoordenador.getTipoIdentificadorRegistrado()))
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Tipo de Documento (Coordenador)");
		if(isEmpty(identificadorRegistradoCoordenador.getNumeroIdentificadorRegistrado())){
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Número do Documento (Coordenador)");
		}else{
			if(!isEmpty(identificadorRegistradoCoordenador.getTipoIdentificadorRegistrado())){
				if(identificadorRegistradoCoordenador.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.CPF){
					if(!soContemNumeros(identificadorRegistradoCoordenador.getNumeroIdentificadorRegistrado())){
						addMensagemErro("Número do Documento (Coordenador): O valor informado é inválido.");
					}
				}	
			}
			
		}
		if(coordenador == null)
			coordenador = new br.gov.capes.corporativo.dominio.PessoaFisica();
			
		if(isEmpty(coordenador.getNmPessoa()))
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nome (Coordenador)");
		if(isEmpty(coordenador.getDtNascimento()))
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Data de Nascimento (Coordenador) ");
		if(isEmpty(coordenador.getPais()))
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nacionalidade (Coordenador)");
		if(isEmpty(coordenador.getTpGenero()))
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Sexo (Coordenador)");
		if(coordenador.getDtNascimento() != null){
			if(CalendarUtil.getIdade(coordenador.getDtNascimento()) < 18){
				addMensagemErro("A data de nascimento (Coordenador) deve ser no mínimo dezoito anos em relação à data atual.");
			}
		}
		
		if(correioEletronicoCoordenador == null)
			correioEletronicoCoordenador = new CorreioEletronico();
		
		if(isEmpty(correioEletronicoCoordenador.getDsCorreioEletronico()))
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "E-mail (Coordenador)");
		
		if(!validaEmail(correioEletronicoCoordenador))
			addMensagemErro("O formato do e-mail (Coordenador) informado não é válido.");
		
		if(isEmpty(instituicaoEnsino.getId()))
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Instituição de Ensino (Coordenador)");

	}
	
	/**
	 * Método responsável pela validação de dados de cadastro de coordenador adjunto
	 */
	public void validarCamposCadastroAdjunto(){
		
		if(identificadorRegistradoAdjunto == null)
			identificadorRegistradoAdjunto = new IdentificadorRegistrado();
		
		if(isEmpty(identificadorRegistradoAdjunto.getTipoIdentificadorRegistrado()))
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Tipo de Documento (Coordenador Adjunto de Programas Acadêmicos)");
		if(isEmpty(identificadorRegistradoAdjunto.getNumeroIdentificadorRegistrado())){
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Número do Documento (Coordenador Adjunto de Programas Acadêmicos)");
		}else{
			if(!isEmpty(identificadorRegistradoAdjunto.getTipoIdentificadorRegistrado())){
				if(identificadorRegistradoAdjunto.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.CPF){
					if(!soContemNumeros(identificadorRegistradoAdjunto.getNumeroIdentificadorRegistrado())){
						addMensagemErro("Número do Documento (Coordenador Adjunto de Programas Acadêmicos): O valor informado é inválido.");
					}
				}	
			}
			
		}
		if(coordenadorAdjunto == null)
			coordenadorAdjunto = new br.gov.capes.corporativo.dominio.PessoaFisica();
			
		if(isEmpty(coordenadorAdjunto.getNmPessoa()))
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nome (Coordenador Adjunto de Programas Acadêmicos)");
		if(isEmpty(coordenadorAdjunto.getDtNascimento()))
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Data de Nascimento (Coordenador Adjunto de Programas Acadêmicos)");
		if(isEmpty(coordenadorAdjunto.getPais()))
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nacionalidade (Coordenador Adjunto de Programas Acadêmicos)");
		if(isEmpty(coordenadorAdjunto.getTpGenero()))
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Sexo (Coordenador Adjunto de Programas Acadêmicos)");
		if(coordenadorAdjunto.getDtNascimento() != null){
			if(CalendarUtil.getIdade(coordenadorAdjunto.getDtNascimento()) < 18){
				addMensagemErro("A data de nascimento (Coordenador Adjunto de Programas Acadêmicos) deve ser no mínimo dezoito anos em relação à data atual.");
			}
		}
		
		if(correioEletronicoAdjunto == null)
			correioEletronicoAdjunto = new CorreioEletronico();
		
		if(isEmpty(correioEletronicoAdjunto.getDsCorreioEletronico()))
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "E-mail (Coordenador Adjunto de Programas Acadêmicos)");
		
		if(!validaEmail(correioEletronicoAdjunto))
			addMensagemErro("O formato do e-mail (Coordenador Adjunto de Programas Acadêmicos) informado não é válido.");
		
	}
	
	/**
	 * Método responsável pela validação de dados de cadastro da área de avaliação
	 */
	public void validarCamposCadastroAreaAvaliacao(){
		if(isEmpty(areaAvaliacaoCadastro.getId()))
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Área de Avaliação");
		
		if(isEmpty(inicioVigencia))
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Data Inicial");
				
		if(inicioVigencia != null && fimVigencia != null){
			if(inicioVigencia.getTime() > fimVigencia.getTime())
				addMensagemErro(MensagensArquitetura.DATA_INICIAL_MENOR_FINAL, "Data Final");
		}
	}
	
	/**
	 * Método responsável pela validação de email
	 * 
	 * @param correioEletronico
	 * @return
	 */
	public boolean validaEmail(CorreioEletronico correioEletronico){
		if(isEmpty(correioEletronico.getDsCorreioEletronico()))
			return false;
		
		String email = correioEletronico.getDsCorreioEletronico();
		
		String[] partes = email.split("@");
		String restanteEmail = null;
		
		if(partes.length < 2)
			return false;
			
		String emailUser = partes[0];
		restanteEmail = partes[1];
		
		if(isEmpty(emailUser))
			return false;
		
		if(isEmpty(restanteEmail))
			return false;
		
		if(!restanteEmail.contains("."))
			return false;
		
		return true;
	}
	
	/**
	 * Método responsável pelo cadastro de coordenador e coordenador adjunto
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws SegurancaException
	 */
	public String cadastrar () throws NegocioException, DAOException, SegurancaException{
		checkTransacao("gestaoppg.coordAreaAvaliacao.gerenciar");
		
		validarCamposCadastroCoordenador();
		if (cadastrarAdjunto)
			validarCamposCadastroAdjunto();	
		validarCamposCadastroAreaAvaliacao();
		
		if(isExisteMensagens())
			return null;
		
		processaCoordenador();
		processaAdjunto();
		
		finalizarOperacao();
		addMensagemInformacao("Coordenador(a) e/ou Adjunto(a) cadastrados com sucesso.");
		
		reset();
		return null;
	}
	
	/**
	 * Método responsável pelo processamento de informações de coordenador
	 * 
	 * @throws DAOException
	 */
	private void processaCoordenador() throws DAOException{
		coordenador.setTpPessoa('F');
		coordenador.setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
		coordenador.getIdentificadoresRegistrados().add(identificadorRegistradoCoordenador);
		coordenador.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		coordenador.setDsIdentificadorRegistrado(identificadorRegistradoCoordenador.getNumeroIdentificadorRegistrado());
		
		correioEletronicoCoordenador.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		correioEletronicoCoordenador.setDhUltimaAlteracao(new Date());
		correioEletronicoCoordenador.setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.CONTATO));
		correioEletronicoCoordenador.setInPrincipalFinalidade('S');
		coordenador.setCorreioEletronico(correioEletronicoCoordenador);
	}
	
	/**
	 * Inicializa a alteração de dados de coordenador e de coordenador adjunto
	 * 
	 * @return
	 * @throws Exception
	 */
	public String preAlterar() throws Exception {

		checkTransacao("gestaoppg.coordAreaAvaliacao.gerenciar");
		iniciarOperacao();
		
		setAlterar(true);
			
		long idAreaAvaliacao = getParameterLong("idAreaAvaliacao");
			
		AreaAvaliacao areaAlterar = getGenericDao().findByPrimaryKey(AreaAvaliacao.class, idAreaAvaliacao);
		coordenador = areaAlterar.getCoordenador();
		coordenadorAdjunto = areaAlterar.getAdjunto();
		
		if(coordenador.getPais().getId() == Pais.PAIS_BRASIL){
			identificadorRegistradoCoordenador = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador
				(coordenador.getId(), TipoIdentificadorRegistrado.CPF);
		}
		if(coordenadorAdjunto.getPais().getId() == Pais.PAIS_BRASIL)
			identificadorRegistradoAdjunto =  getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador
					(coordenadorAdjunto.getId(), TipoIdentificadorRegistrado.CPF);
		
		correioEletronicoCoordenador = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(coordenador.getId());
		correioEletronicoAdjunto = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(coordenadorAdjunto.getId());
		
		Pessoa pessoa = new Pessoa() {};
		pessoa = getDao(PessoaDao.class).findCoordenacaoAreaByAreaAvaliacao(idAreaAvaliacao);
		if(pessoa!= null){
			if(pessoa.getId() != 0){
				instituicaoEnsino.setId(pessoa.getId());
				instituicaoEnsino.setNmPessoa(pessoa.getNmPessoa());
			}
		}
		
		areaAvaliacaoCadastro.setId(idAreaAvaliacao);
		
		coordenacaoArea = getDao(CoordenacaoAreaDao.class).findCoordenacaoAreaMaisRecente(idAreaAvaliacao);
		inicioVigencia = coordenacaoArea.getDtInicioCoordenacao();
		fimVigencia = coordenacaoArea.getDtFimCoordenacao();
		
		alterarPessoa = true;
		return CADASTRO;
	}

	/**
	 * Realiza a alteração de dados de coordenador e de coordenador adjunto
	 * 	
	 * @return
	 * @throws Exception
	 */
	public String alterar() throws Exception {
		checkTransacao("gestaoppg.coordAreaAvaliacao.gerenciar");
			
		validarCamposCadastroCoordenador();
		if (cadastrarAdjunto)
			validarCamposCadastroAdjunto();	
		validarCamposCadastroAreaAvaliacao();
		
		if(isExisteMensagens())
			return null;
		
		AreaAvaliacao areaAvaliacao = new AreaAvaliacao();
		areaAvaliacao = getGenericDao().findByPrimaryKey(AreaAvaliacao.class, areaAvaliacaoCadastro.getId());
		getGenericDao().detach(areaAvaliacao);
		
		processaCoordenador();
		if(cadastrarAdjunto)
			processaAdjunto();
		
//		if(cadastrarAdjunto)
//			processadorCoordenador.alterar(areaAvaliacao, coordenacaoArea, inicioVigencia, fimVigencia, coordenador, coordenadorAdjunto);
//		else
//			processadorCoordenador.alterar(areaAvaliacao, coordenacaoArea, inicioVigencia, fimVigencia, coordenador, null);
//		
		finalizarOperacao();
		
		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Coordenador(a) e/ou Adjunto(a)");
		
		reset();
		return buscar();
	}
	
	/**
	 * Realiza o processamento de informações de coordenador adjunto
	 * 
	 * @throws DAOException
	 */
	private void processaAdjunto() throws DAOException{
		coordenadorAdjunto.setTpPessoa('F');
		coordenadorAdjunto.setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
		coordenadorAdjunto.getIdentificadoresRegistrados().add(identificadorRegistradoAdjunto);
		coordenadorAdjunto.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		coordenadorAdjunto.setDsIdentificadorRegistrado(identificadorRegistradoAdjunto.getNumeroIdentificadorRegistrado());
		
		correioEletronicoAdjunto.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		correioEletronicoAdjunto.setDhUltimaAlteracao(new Date());
		correioEletronicoAdjunto.setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.CONTATO));
		correioEletronicoAdjunto.setInPrincipalFinalidade('S');
		coordenadorAdjunto.setCorreioEletronico(correioEletronicoAdjunto);

	}
	
	/**
	 * Método que direciona para a tela de envio de mensagem ao pro reitor
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String entrarEnvioMensagem(AreaAvaliacao area) throws DAOException{
		checkTransacao("gestaoppg.proReitor.gerenciar");
		
		if (ValidatorUtil.isEmpty(area)){
			addMensagemErro("Não foi possível recuperar as informaçãoes da área de avaliação selecionada.");
			return null;
		}
		
		if (ValidatorUtil.isEmpty(area.getCoordenador()))
			area.setCoordenador(getDao(CoordenacaoAreaDao.class).findPessoaCoordenadorAreaByAreaAvaliacao(area.getId()));
		
		if (ValidatorUtil.isEmpty(area.getCoordenador())) {
			addMensagemErro("Não foi possível encontrar as informações do coordenador para a área selecionada.");
			return null;
		}
		
		area.getCoordenador().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(area.getCoordenador().getId()));
		
		if (ValidatorUtil.isEmpty(area.getCoordenador().getCorreioEletronico())) {
			addMensagemErro("O coordenador selecionado não possui e-mail de contato cadastrado.");
			return null;
		}
		
		coordenacaoArea = area.getCoordenadorArea();
		coordenacaoArea.getRelacionamentoPessoa().getSubPapel().setPessoa(area.getCoordenador());

		mensagem = "";
		titulo = "";
		cc = "";
		
		files = new ArrayList<UploadedFile>();
		
		return redirect(VIEW_ENVIO_MENSAGEM);
	}
	
	/**
	 * Método que realiza a validação dos campos para envio de e-mail
	 */
	private boolean validarCamposEmail(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(getEmailCoordenadorArea(), "E-mail", lista);
		ValidatorUtil.validateRequired(titulo, "Título", lista);
		if(ValidatorUtil.validateRequired(mensagem, "Corpo da Mensagem", lista)){
			ValidatorUtil.validateMaxCaracteres(mensagem, 4000, "Corpo da Mensagem", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método que retorna o tamanho total em bytes dos arquivos anexados
	 * 
	 * @return
	 */
	public long getTotalTamanhoArquivos(){
		if(ValidatorUtil.isNotEmpty(files)){
			long total = 0;
			for(UploadedFile f: files){
				total += f.getSize();
			}
			return total;
		}
		return 0;
	}
	
	/**
	 * Método que retorna a quantidade de arquivos anexados
	 * 
	 * @return
	 */
	public int getQuantTotalArquivos(){
		if(ValidatorUtil.isNotEmpty(files)){
			return files.size();
		}
		return 0;
	}

	/**
	 * Valida a submissão de um arquivo para lista de anexos
	 * @param uploadedFile
	 * @return
	 */
	public boolean validateSubmeterArquivo(UploadedFile uploadedFile){
		ListaMensagens lista = new ListaMensagens();
		
		if(uploadedFile == null){
			lista.addErro("É necessário Adicionar um arquivo para upload.");
		}else if((getTotalTamanhoArquivos() + uploadedFile.getSize())/1024 > 2048){
			lista.addErro("O(s) arquivo(s) que está tentando anexar ultrapassa(ram) o limite de 2MB");
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método que submete o arquivo para o MBean
	 * 
	 * @throws IOException
	 */
	public String submeterArquivo() throws Exception{
		
		if(files == null){
			files = new ArrayList<UploadedFile>();
		}
		
		if(validateSubmeterArquivo(uploadedFile)){
			files.add(uploadedFile);
			uploadedFile = null;
		}
		
		return null;
	}
	
	/**
	 * Método responsável pelo envio de e-mail
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String enviarEmail() throws Exception{
		
		if(!validarCamposEmail()){
			return null;
		}
		
		MailBody mailBody = new MailBody();
		mailBody.setEmail(getEmailCoordenadorArea());
		mailBody.setAssunto(titulo);
		mailBody.setMensagem(mensagem);
		mailBody.setCc(cc.trim());
		
		if(ValidatorUtil.isNotEmpty(getUsuarioLogado().getEmail())){
			mailBody.setCc(getUsuarioLogado().getEmail() + ";" + mailBody.getCc());
		}
		
		for(UploadedFile uf:files){
			mailBody.addAttachment(uf.getBytes(), uf.getName());
		}
		
		serviceEmail.send(mailBody);
		
		addMensagemInformacao("Mensagem enviada com sucesso. Uma cópia da mensagem foi enviada ao usuário logado.");
		
		return LISTAGEM;
	}
	
	/** 
	 * Método que realiza a consulta para popular a listagem de Coordenador de Área de Avaliação
	 * 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	@Override
	public void carregarDadosListagem() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao("gestaoppg.coordAreaAvaliacao.gerenciar");
		
		coordArea = new ArrayList<AreaAvaliacao>();
		
		coordArea = getDao(CoordenacaoAreaDao.class).findAreaAvaliacaoByPessoaArea(getNomePessoaCoordenador(), 
				areaConsulta.getId(), iesConsulta.getId(), getPaginacao());			
	}
	
	public String voltarListagem(){
		checkTransacao("gestaoppg.coordAreaAvaliacao.gerenciar");
		return LISTAGEM;
	}
	
	/**
	 * Método que realiza a validação no preenchimento dos filtros da consulta
	 */
	private void validaCamposConsulta() {
		if(filtroAreaAvaliacao){
			if(isEmpty(areaConsulta)){
				addMensagemErro("Área de Avaliação: Campo selecionado deve ser de preenchimento obrigatório."); 
			}
		}else{
			areaConsulta = new AreaAvaliacao();
		}
		
		if(filtroPessoaCoordenador){
			if(isEmpty(getNomePessoaCoordenador())){
				addMensagemErro("Coordenador/Adjunto: Campo selecionado deve ser de preenchimento obrigatório.");
			}
		}else{
			setNomePessoaCoordenador("");
		}
		
		if(checkInstituicao){
			if(isEmpty(iesConsulta.getId())){
				addMensagemErro("Instituição de Ensino: Campo selecionado deve ser de preenchimento obrigatório.");
			}
		}else{
			iesConsulta = new InstituicaoEnsino();
		}
	}
	
	/**
	 * Método que remove um arquivo anexado
	 * 
	 * @return
	 */
	public String removerItem(){
		int index = getParameterInt("index");
		
		files.remove(index);
		
		return null;
	}
	
	/**
	 * Método que realiza a consulta para exibir o detalhamento do Coordenador de Avaliação 
	 * selecionado
	 * 
	 * @throws DAOException 
	 */
	public String visualizaCoordenadorAreaAvaliacao(AreaAvaliacao area) throws DAOException{
		
		areaAvaliacaoVisualizada = area;
		
		resetSicaBolsa();
		
		if(areaAvaliacaoVisualizada.getCoordenador() != null){
			areaAvaliacaoVisualizada.setCoordenador(getGenericDao().findByPrimaryKey(areaAvaliacaoVisualizada.getCoordenador()));
			areaAvaliacaoVisualizada.getCoordenador().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(areaAvaliacaoVisualizada.getCoordenador().getId()));
			
			sicaBolsaPessoaCoordenador.setPessoa(areaAvaliacaoVisualizada.getCoordenador());
			sicaBolsaPessoaCoordenador.setSicaBolsa(getDao(SicaBolsaDao.class).findByDocumento(areaAvaliacaoVisualizada.getCoordenador().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()));
			
			areaAvaliacaoVisualizada.getCoordenador().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(areaAvaliacaoVisualizada.getCoordenador().getId()));
			titulacaoCoordenador = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoa(areaAvaliacaoVisualizada.getCoordenador().getId()) ;
		}
		
		if(areaAvaliacaoVisualizada.getAdjunto() != null){
			areaAvaliacaoVisualizada.setAdjunto(getGenericDao().findByPrimaryKey(areaAvaliacaoVisualizada.getAdjunto()));
			areaAvaliacaoVisualizada.getAdjunto().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(areaAvaliacaoVisualizada.getAdjunto().getId()));
			
			sicaBolsaPessoaAdjunto.setPessoa(areaAvaliacaoVisualizada.getAdjunto());
			sicaBolsaPessoaAdjunto.setSicaBolsa(getDao(SicaBolsaDao.class).findByDocumento(areaAvaliacaoVisualizada.getCoordenador().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()));
			
			areaAvaliacaoVisualizada.getAdjunto().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(areaAvaliacaoVisualizada.getAdjunto().getId()));
			titulacaoAdjunto = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoa(areaAvaliacaoVisualizada.getAdjunto().getId()) ;		
		}
		
		if(areaAvaliacaoVisualizada.getAdjuntoProfissional() != null){
			areaAvaliacaoVisualizada.setAdjuntoProfissional(getGenericDao().findByPrimaryKey(areaAvaliacaoVisualizada.getAdjuntoProfissional()));
			areaAvaliacaoVisualizada.getAdjuntoProfissional().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(areaAvaliacaoVisualizada.getAdjuntoProfissional().getId()));
			
			sicaBolsaPessoaAdjuntoProfissional.setPessoa(areaAvaliacaoVisualizada.getAdjuntoProfissional());
			sicaBolsaPessoaAdjuntoProfissional.setSicaBolsa(getDao(SicaBolsaDao.class).findByDocumento(areaAvaliacaoVisualizada.getAdjuntoProfissional().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()));
			
			areaAvaliacaoVisualizada.getAdjuntoProfissional().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(areaAvaliacaoVisualizada.getAdjuntoProfissional().getId()));
			titulacaoAdjuntoProfissional = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoa(areaAvaliacaoVisualizada.getAdjuntoProfissional().getId()) ;		
		}
		
		return redirect(VISUALIZAR);
	}

	/**
	 * Método que direciona para a página de listagem
	 * 
	 * @return
	 */
	public String entrarListagem(){
		checkTransacao("gestaoppg.coordAreaAvaliacao.gerenciar");
		
		reset();
		return LISTAGEM;
	}
	
	/**
	 * Método que reridiciona para a página de cadastro
	 * 
	 * @return
	 */
	public String entrarCadastro(){
		checkTransacao("gestaoppg.coordAreaAvaliacao.gerenciar");
		
		reset();
		return CADASTRO;
	}
	
	public Long getCpfId(){
		return TipoIdentificadorRegistrado.CPF;
	}
	
	public boolean isRenderizaAbreviatura(){
		return false;
	}
	
	public String getNomeCoordenador(AreaAvaliacao ca){
		
		String nome = ca.getCoordenador().getNmPessoa();
		
		String sgIes = "-";
		
		if (ca.getCoordenadorArea() != null)
			sgIes = ((InstituicaoEnsino) ca.getCoordenadorArea().getRelacionamentoPessoa().getSuperPapel().getPessoa()).getSgInstituicaoEnsino();
		
		return nome+" ("+sgIes+")";
	}
	
	public String getNomeAdjunto(AreaAvaliacao ca){
		
		if (ValidatorUtil.isNotEmpty(ca.getAdjunto())){
			String nome = ca.getAdjunto().getNmPessoa();
			
			String sgIes = "-";
			if (ca.getCoordenadorAdjunto() != null)
				sgIes = ((InstituicaoEnsino) ca.getCoordenadorAdjunto().getRelacionamentoPessoa().getSuperPapel().getPessoa()).getSgInstituicaoEnsino();
			
			return nome+" ("+sgIes+")";
		} else
			return "-";
	}

	public String getNomeAdjuntoProfissional(AreaAvaliacao ca){
	
		if (ValidatorUtil.isNotEmpty(ca.getAdjuntoProfissional())){
			String nome = ca.getAdjuntoProfissional().getNmPessoa();
			
			String sgIes = "-";
			if (ca.getCoordenadorAdjuntoProfissional() != null)
				sgIes = ((InstituicaoEnsino) ca.getCoordenadorAdjuntoProfissional().getRelacionamentoPessoa().getSuperPapel().getPessoa()).getSgInstituicaoEnsino();
			
			
			return nome+" ("+sgIes+")";
		} else
			return "-";
	}

	/**
	 * Retorna o email do coordenador de área
	 * @return
	 */
	public String getEmailCoordenadorArea(){
		if(coordenacaoArea != null && coordenacaoArea.getRelacionamentoPessoa() != null){
			Pessoa pessoa = coordenacaoArea.getRelacionamentoPessoa().getPessoa();
			if(pessoa != null && pessoa.getCorreioEletronico() != null){
				CorreioEletronico email = pessoa.getCorreioEletronico();
				if(ValidatorUtil.isNotEmpty(email.getDsCorreioEletronico())){
					return email.getDsCorreioEletronico();
				}
			}
		}
		return "";
	}
	
	public Collection <SelectItem> getAreaAvaliacao() throws ConfiguracaoAmbienteException, Exception{
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAreasAvaliacao(), "id", "nome");
	}
	
	public Collection<SelectItem> getAllComboPais() throws Exception {
		return toSelectItens(getGenericDao().findAll(Pais.class, "nmPais", "asc"), "id", "nmPais");
	}
	
	public void atualizarIesTitulo(AjaxBehaviorEvent e) throws DAOException{
		setInstituicaoEnsino(getGenericDao().findByPrimaryKey(InstituicaoEnsino.class, getInstituicaoEnsino().getId()));
	}
	
	public boolean isFiltroAreaAvaliacao() {
		return filtroAreaAvaliacao;
	}

	public void setFiltroAreaAvaliacao(boolean filtroAreaAvaliacao) {
		this.filtroAreaAvaliacao = filtroAreaAvaliacao;
	}

	public boolean isFiltroPessoaCoordenador() {
		return filtroPessoaCoordenador;
	}

	public void setFiltroPessoaCoordenador(boolean filtroPessoaCoordenador) {
		this.filtroPessoaCoordenador = filtroPessoaCoordenador;
	}

	public Collection<AreaAvaliacao> getAreasAvaliacao() {
		return areasAvaliacao;
	}

	public void setAreasAvaliacao(Collection<AreaAvaliacao> areasAvaliacao) {
		this.areasAvaliacao = areasAvaliacao;
	}

	public String getNomePessoaCoordenador() {
		return nomePessoaCoordenador;
	}

	public void setNomePessoaCoordenador(String nomePessoaCoordenador) {
		this.nomePessoaCoordenador = nomePessoaCoordenador;
	}

	public AreaAvaliacao getAreaAvaliacaoVisualizada() {
		return areaAvaliacaoVisualizada;
	}

	public void setAreaAvaliacaoVisualizada(AreaAvaliacao areaAvaliacaoVisualizada) {
		this.areaAvaliacaoVisualizada = areaAvaliacaoVisualizada;
	}

	public TituloPessoaFisica getTitulacaoCoordenador() {
		return titulacaoCoordenador;
	}

	public void setTitulacaoCoordenador(TituloPessoaFisica titulacaoCoordenador) {
		this.titulacaoCoordenador = titulacaoCoordenador;
	}

	public TituloPessoaFisica getTitulacaoAdjunto() {
		return titulacaoAdjunto;
	}

	public void setTitulacaoAdjunto(TituloPessoaFisica titulacaoAdjunto) {
		this.titulacaoAdjunto = titulacaoAdjunto;
	}

	public CoordenacaoArea getCoordenacaoArea() {
		return coordenacaoArea;
	}

	public void setCoordenacaoArea(CoordenacaoArea coordenacaoArea) {
		this.coordenacaoArea = coordenacaoArea;
	}

	public AreaAvaliacao getAreaConsulta() {
		return areaConsulta;
	}

	public void setAreaConsulta(AreaAvaliacao areaConsulta) {
		this.areaConsulta = areaConsulta;
	}

	public boolean isAlterarPessoa() {
		return alterarPessoa;
	}

	public void setAlterarPessoa(boolean alterarPessoa) {
		this.alterarPessoa = alterarPessoa;
	}

	public boolean isDisableDados() {
		return disableDados;
	}

	public void setDisableDados(boolean disableDados) {
		this.disableDados = disableDados;
	}

	public br.gov.capes.corporativo.dominio.PessoaFisica getCoordenador() {
		return coordenador;
	}

	public void setCoordenador(
			br.gov.capes.corporativo.dominio.PessoaFisica coordenador) {
		this.coordenador = coordenador;
	}
	
	public CorreioEletronico getCorreioEletronicoCoordenador() {
		return correioEletronicoCoordenador;
	}

	public void setCorreioEletronicoCoordenador(
			CorreioEletronico correioEletronicoCoordenador) {
		this.correioEletronicoCoordenador = correioEletronicoCoordenador;
	}

	public IdentificadorRegistrado getIdentificadorRegistradoCoordenador() {
		return identificadorRegistradoCoordenador;
	}

	public void setIdentificadorRegistradoCoordenador(
			IdentificadorRegistrado identificadorRegistradoCoordenador) {
		this.identificadorRegistradoCoordenador = identificadorRegistradoCoordenador;
	}

	public CorreioEletronico getCorreioEletronicoAdjunto() {
		return correioEletronicoAdjunto;
	}

	public void setCorreioEletronicoAdjunto(
			CorreioEletronico correioEletronicoAdjunto) {
		this.correioEletronicoAdjunto = correioEletronicoAdjunto;
	}

	public IdentificadorRegistrado getIdentificadorRegistradoAdjunto() {
		return identificadorRegistradoAdjunto;
	}

	public void setIdentificadorRegistradoAdjunto(
			IdentificadorRegistrado identificadorRegistradoAdjunto) {
		this.identificadorRegistradoAdjunto = identificadorRegistradoAdjunto;
	}

	public br.gov.capes.corporativo.dominio.PessoaFisica getCoordenadorAdjunto() {
		return coordenadorAdjunto;
	}

	public void setCoordenadorAdjunto(
			br.gov.capes.corporativo.dominio.PessoaFisica coordenadorAdjunto) {
		this.coordenadorAdjunto = coordenadorAdjunto;
	}

	public AreaAvaliacao getAreaAvaliacaoCadastro() {
		return areaAvaliacaoCadastro;
	}

	public void setAreaAvaliacaoCadastro(AreaAvaliacao areaAvaliacaoCadastro) {
		this.areaAvaliacaoCadastro = areaAvaliacaoCadastro;
	}

	public Date getInicioVigencia() {
		return inicioVigencia;
	}

	public void setInicioVigencia(Date inicioVigencia) {
		this.inicioVigencia = inicioVigencia;
	}

	public Date getFimVigencia() {
		return fimVigencia;
	}

	public void setFimVigencia(Date fimVigencia) {
		this.fimVigencia = fimVigencia;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public boolean isCadastrarAdjunto() {
		return cadastrarAdjunto;
	}

	public void setCadastrarAdjunto(boolean cadastrarAdjunto) {
		this.cadastrarAdjunto = cadastrarAdjunto;
	}
	public boolean isAlterar() {
		return alterar;
	}

	public void setAlterar(boolean alterar) {
		this.alterar = alterar;
	}

	public String getCc() {
		return cc;
	}

	public void setCc(String cc) {
		this.cc = cc;
	}

	public String getMensagem() {
		return mensagem;
	}

	public void setMensagem(String mensagem) {
		this.mensagem = mensagem;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public UploadedFile getUploadedFile() {
		return uploadedFile;
	}

	public void setUploadedFile(UploadedFile uploadedFile) {
		this.uploadedFile = uploadedFile;
	}

	public List<UploadedFile> getFiles() {
		return files;
	}

	public void setFiles(List<UploadedFile> files) {
		this.files = files;
	}

	public List<AreaAvaliacao> getCoordArea() {
		return coordArea;
	}

	public void setCoordArea(List<AreaAvaliacao> coordArea) {
		this.coordArea = coordArea;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public InstituicaoEnsino getIesConsulta() {
		return iesConsulta;
	}

	public void setIesConsulta(InstituicaoEnsino iesConsulta) {
		this.iesConsulta = iesConsulta;
	}

	public TituloPessoaFisica getTitulacaoAdjuntoProfissional() {
		return titulacaoAdjuntoProfissional;
	}

	public void setTitulacaoAdjuntoProfissional(
			TituloPessoaFisica titulacaoAdjuntoProfissional) {
		this.titulacaoAdjuntoProfissional = titulacaoAdjuntoProfissional;
	}

	public SicaBolsaPessoa getSicaBolsaPessoaCoordenador() {
		return sicaBolsaPessoaCoordenador;
	}

	public void setSicaBolsaPessoaCoordenador(
			SicaBolsaPessoa sicaBolsaPessoaCoordenador) {
		this.sicaBolsaPessoaCoordenador = sicaBolsaPessoaCoordenador;
	}

	public SicaBolsaPessoa getSicaBolsaPessoaAdjunto() {
		return sicaBolsaPessoaAdjunto;
	}

	public void setSicaBolsaPessoaAdjunto(SicaBolsaPessoa sicaBolsaPessoaAdjunto) {
		this.sicaBolsaPessoaAdjunto = sicaBolsaPessoaAdjunto;
	}

	public SicaBolsaPessoa getSicaBolsaPessoaAdjuntoProfissional() {
		return sicaBolsaPessoaAdjuntoProfissional;
	}

	public void setSicaBolsaPessoaAdjuntoProfissional(
			SicaBolsaPessoa sicaBolsaPessoaAdjuntoProfissional) {
		this.sicaBolsaPessoaAdjuntoProfissional = sicaBolsaPessoaAdjuntoProfissional;
	}

}
