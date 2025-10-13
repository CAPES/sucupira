package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ConversationScoped;
import javax.faces.component.UIComponent;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.helper.CorporativoConverter;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.corporativo_pre.dao.CorreioEletronicoPreDao;
import br.gov.capes.corporativo_pre.dao.IdentificadorRegistradoPreDao;
import br.gov.capes.corporativo_pre.dao.NomeAbntPreDao;
import br.gov.capes.corporativo_pre.dao.PessoaFisicaPreDao;
import br.gov.capes.corporativo_pre.dao.TituloPessoaFisicaPreDao;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.corporativo_pre.dominio.TituloPessoaFisicaPre;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Componente responsável por recuperar os dados de uma pessoa fisíca caso esta já exista
 * 
 * @author Thalisson Muriel
 *
 */
@Named("componenteCadastroPessoa")
@ConversationScoped
public class CadastrarPessoa extends SucupiraMBean<PessoaFisica>{
	
	private static final long serialVersionUID = 1773788645137848149L;

	/** Indica o serviço da receita federal responsável por consultar os dados de uma pessoa fisíca */
	private ServicoPessoa servicePessoa;
	
	/** Indica o identificador(cpf/passaporte) de uma determinada pessoa */
	private IdentificadorRegistrado identificador;
	
	/** Indica a pessoa física manipulada */
	private PessoaFisica pessoa;
	
	/** Indica se existe uma pessoa de acordo com o número do identificador informado */
	private boolean existePessoa;
	
	/** Indica se o sistema está habilitado para utilizar o serviço da receita federal */
	private boolean utilizaService;
	
	/** Boolean que indica se a busca pelo documento será realizada primeiro no banco corporativo */
	private boolean buscarCorporativo;
	
	/**
	 * Construtor padrão
	 */
	public CadastrarPessoa(){
		
	}
	
	@PostConstruct
    public void iniciarService() throws DAOException{
		servicePessoa = new ServicoPessoa();
		reset();
    }
	
	/**
	 * Inicializa os dados da pessoa
	 * 
	 * @throws DAOException 
	 */
	public void reset() throws DAOException{
		inicializaPessoa();
		inicializaIdentificador();
		inicializaDados();
		existePessoa = false;
		buscarCorporativo = false;
	}
	
	/**
	 * Responsável por inicializar o identificador
	 */
	private void inicializaIdentificador(){
		identificador = new IdentificadorRegistrado();
		identificador.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF));
	}
	
	/**
	 * Responsável por inicializar a pessoa
	 */
	private void inicializaPessoa(){
		pessoa = new PessoaFisica();
		pessoa.setIdentificadorRegistrado(new IdentificadorRegistrado());
		pessoa.setAbreviatura(new NomeAbnt());
		pessoa.getAbreviatura().setInPrincipal('N');
		pessoa.setCorreioEletronico(new CorreioEletronico());
		
		pessoa.setPais(new Pais());
		pessoa.getPais().setId(Pais.PAIS_BRASIL);
		
		pessoa.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(
				new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF));
		
		pessoa.setTituloPessoaFisica(new TituloPessoaFisica());
		pessoa.getTituloPessoaFisica().setAreaConhecimento(new AreaConhecimento());
		pessoa.getTituloPessoaFisica().setInstituicaoEnsino(new InstituicaoEnsino());
		pessoa.getTituloPessoaFisica().getInstituicaoEnsino().setPais(new Pais());
		pessoa.getTituloPessoaFisica().setGrauAcademico(new GrauAcademico());
		
		pessoa.setNomesAbreviados(new ArrayList<NomeAbnt>());
		pessoa.setNomesAbreviadosRemovidos(new ArrayList<NomeAbnt>());
	}
	
	/**
	 * Responsável por inicializar as variáveis NULL da pessoa
	 */
	private void inicializaDados(){
		if(ValidatorUtil.isEmpty(pessoa.getIdentificadorRegistrado())){
			pessoa.setIdentificadorRegistrado(new IdentificadorRegistrado());
			pessoa.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF));
		}
		
		if(ValidatorUtil.isEmpty(pessoa.getAbreviatura())){
			pessoa.setAbreviatura(new NomeAbnt());
			pessoa.setNomesAbreviados(new ArrayList<NomeAbnt>());
			pessoa.setNomesAbreviadosRemovidos(new ArrayList<NomeAbnt>());
		}
		
		if(ValidatorUtil.isEmpty(pessoa.getCorreioEletronico())){
			pessoa.setCorreioEletronico(new CorreioEletronico());
		}
		
		if(ValidatorUtil.isEmpty(pessoa.getTituloPessoaFisica())){
			pessoa.setTituloPessoaFisica(new TituloPessoaFisica());
			pessoa.getTituloPessoaFisica().setAreaConhecimento(new AreaConhecimento());
			pessoa.getTituloPessoaFisica().setInstituicaoEnsino(new InstituicaoEnsino());
			pessoa.getTituloPessoaFisica().getInstituicaoEnsino().setPais(new Pais());
			pessoa.getTituloPessoaFisica().setGrauAcademico(new GrauAcademico());
		}
		
		if(ValidatorUtil.isEmpty(pessoa.getPais())){
			pessoa.setPais(new Pais());
			pessoa.getPais().setId(Pais.PAIS_BRASIL);
		}
		
		pessoa.setNomesAbreviados(new ArrayList<NomeAbnt>());
		pessoa.setNomesAbreviadosRemovidos(new ArrayList<NomeAbnt>());
		utilizaService = true;
	}
	
	/**
	 * Inicializa todos os dados da pessoa ao alterar o tipo do documento
	 * 
	 * @param e
	 * @throws Exception 
	 */
	public void alterarTipoDocumento(PessoaFisica pessoa) throws Exception{
		inicializaPessoa();
		inicializaDados();
		
		existePessoa = false;
		
		atualizaDados(pessoa);
		
		copiarDados(pessoa);
	}
	
	/**
	 * Responsável por recuperar os dados de uma pessoa de acordo com o cpf/passaporte
	 * 
	 * @param e
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * @throws Exception 
	 * 13/07/22 - Alterado o código para setar o objeto Pessoa com os dados do País expedidor.
	 */
	public void atualizaDados(PessoaFisica pes) throws DAOException, ConfiguracaoAmbienteException {
		inicializaPessoa();
		inicializaDados();
		existePessoa = false;
		copiarDados(pes);
		
		PessoaFisica pessoaBancoCorp = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(	identificador.getNumeroIdentificadorRegistrado(), 
																									identificador.getTipoIdentificadorRegistrado().getId());
		
		
		PessoaFisicaPre pessoaBancoPre = getDao(PessoaFisicaPreDao.class).findPessoaFisicaByIdentificador(	identificador.getTipoIdentificadorRegistrado().getId(), 
																											identificador.getNumeroIdentificadorRegistrado());
		
		if(buscarCorporativo){
			//Busca primeiro no CORPORATIVO.
			if(ValidatorUtil.isEmpty(pessoaBancoCorp)){
				
				if(ValidatorUtil.isEmpty(pessoaBancoPre))
					inicializaPessoa();	
				else{
					pessoa = CorporativoConverter.parsePessoaFisica(pessoaBancoPre);
					
					IdentificadorRegistrado identificadorBanco = getDao(IdentificadorRegistradoDao.class).findByTipoNumero(	identificador.getTipoIdentificadorRegistrado().getId(),
																															identificador.getNumeroIdentificadorRegistrado());
					
					if(!ValidatorUtil.isEmpty(identificadorBanco))
						identificador = identificadorBanco;
				}
			}else{
				pessoa = pessoaBancoCorp;
				identificador = getDao(IdentificadorRegistradoDao.class).findByTipoNumero(	identificador.getTipoIdentificadorRegistrado().getId(),
																							identificador.getNumeroIdentificadorRegistrado());
			}
		}else{
			//Busca primeiro no corporativo PRE.
			IdentificadorRegistrado identificadorBanco = identificador;
			
			if(!ValidatorUtil.isEmpty(pessoaBancoPre)){
				
				if(ValidatorUtil.isEmpty(pessoaBancoPre))
					inicializaPessoa();	
				else{
					pessoa = CorporativoConverter.parsePessoaFisica(pessoaBancoPre);
					
					IdentificadorRegistradoPre identificadorBancoPre = getDao(IdentificadorRegistradoPreDao.class).findByTipoNumero(identificador.getTipoIdentificadorRegistrado().getId(),
																															identificador.getNumeroIdentificadorRegistrado());
					
					if(!ValidatorUtil.isEmpty(identificadorBancoPre))
						identificadorBanco = CorporativoConverter.parseIdentificador(identificadorBancoPre);
				}
			}else{
				pessoa = pessoaBancoCorp;
				if(ValidatorUtil.isNotEmpty(identificador.getNumeroIdentificadorRegistrado()))
					identificadorBanco = getDao(IdentificadorRegistradoDao.class).findByTipoNumero(identificador.getTipoIdentificadorRegistrado().getId(),
																							identificador.getNumeroIdentificadorRegistrado());
			}
			
			if(identificadorBanco != null)
				identificador = identificadorBanco;
		}
		
		inicializaDados();
		
		if(utilizaService && isCpf()){
			PessoaFisica pessoaFisica = new PessoaFisica();
			
			boolean carregou = false;
			
			try{
				String login = "SUCUPIRA";
				if ( ValidatorUtil.isNotEmpty(getUsuarioLogado()) && ValidatorUtil.isNotEmpty(getUsuarioLogado().getLogin()) )
					login = getUsuarioLogado().getLogin();
				else if ( ValidatorUtil.isNotEmpty(getUsuarioPublico()) && ValidatorUtil.isNotEmpty(getUsuarioPublico().getLogin()) )
					login = getUsuarioPublico().getLogin();
				
				carregou = servicePessoa.carregarPessoaFisica(identificador.getNumeroIdentificadorRegistrado(), pessoaFisica, login);
			}catch(Exception e){
				addMensagemErroAjax("CPF informado é inválido e/ou não consta na base de dados da receita Federal", UIComponent.getCurrentComponent(getFacesContext()).getClientId());
				return;
			}
			
			if(!carregou){
				identificador.setNumeroIdentificadorRegistrado(new String());
				return;
			}
			
			if(pessoaFisica != null){
				pessoa.setNmPessoa(pessoaFisica.getNmPessoa());
				pessoa.setDtNascimento(pessoaFisica.getDtNascimento());
				pessoa.setTpGenero(pessoaFisica.getTpGenero());
				pessoa.setPais(pessoaFisica.getPais());
				pessoa.setPaisExpedidor(pessoaFisica.getPaisExpedidor());
			}
		}
		
		pessoa.setIdentificadorRegistrado(identificador);
		
		if(buscarCorporativo){
			if(!ValidatorUtil.isEmpty(pessoaBancoCorp))
				recuperaDadosPessoaCorp(pessoaBancoCorp);
			else if(!ValidatorUtil.isEmpty(pessoaBancoPre))
				recuperaDadosPessoaPre(pessoaBancoPre);
		}else{
			if(!ValidatorUtil.isEmpty(pessoaBancoPre))
				recuperaDadosPessoaPre(pessoaBancoPre);
			else if(!ValidatorUtil.isEmpty(pessoaBancoCorp))
				recuperaDadosPessoaCorp(pessoaBancoCorp);
		}
		
		if(ValidatorUtil.isEmpty(pessoaBancoCorp) && ValidatorUtil.isEmpty(pessoaBancoPre))
			geraAbreviatura(pessoa);
		
		if(pessoa != null && !ValidatorUtil.isEmpty(pessoa.getNmPessoa()))
			existePessoa = true;
		else{
			existePessoa = false;
			
			inicializaPessoa();
			inicializaDados();
			
			if(isCpf()){
				if(!identificador.getNumeroIdentificadorRegistrado().isEmpty())
					addMensagemErroAjax("O CPF informado não existe.", UIComponent.getCurrentComponent(getFacesContext()).getClientId());
				copiarDados(pes);
				return;
			}
		}
		
		copiarDados(pes);
	}
	
	/**
	 * Recupera os dados de uma pessoa já existente no corporativo
	 */
	private void recuperaDadosPessoaCorp(PessoaFisica pessoaFisica){
		List<NomeAbnt> abreviaturas = getDao(NomeAbntDao.class).findAllByPessoaFisica(pessoaFisica.getId());
		if(!ValidatorUtil.isEmpty(abreviaturas)){
			pessoa.setNomesAbreviados(abreviaturas);
			for(NomeAbnt a : abreviaturas)
				a.setNomeAbntPrincipal(a.isPrincipal());
		}
		else{
			geraAbreviatura(pessoa);
		}
		
		CorreioEletronico email = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(pessoaFisica.getId());
		if(!ValidatorUtil.isEmpty(email))
			pessoa.setCorreioEletronico(email);
		
		TituloPessoaFisica titulo = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoa(pessoaFisica.getId());
		if(!ValidatorUtil.isEmpty(titulo))
			pessoa.setTituloPessoaFisica(titulo);
	}
	
	/**
	 * Recupera os dados de uma pessoa já existente no corporativo_pre
	 */
	private void recuperaDadosPessoaPre(PessoaFisicaPre pessoaPre){
		List<NomeAbntPre> abreviaturas = getDao(NomeAbntPreDao.class).findAllByPessoaFisica(pessoaPre.getId());
		if(!ValidatorUtil.isEmpty(abreviaturas)){
			pessoa.setNomesAbreviados(CorporativoConverter.parseNomesAbnt(abreviaturas));
			for(NomeAbntPre a : abreviaturas)
				a.setInPrincipal(a.getInPrincipal());
		}
		else
			geraAbreviatura(pessoa);
		
		CorreioEletronicoPre email = getDao(CorreioEletronicoPreDao.class).findCorreioEletronicoByPessoa(pessoaPre.getId());
		if(!ValidatorUtil.isEmpty(email))
			pessoa.setCorreioEletronico(CorporativoConverter.parseCorreioEletronico(email));
		
		TituloPessoaFisicaPre titulo = getDao(TituloPessoaFisicaPreDao.class).findTituloMaisRecenteByPessoa(pessoaPre.getId());
		if(!ValidatorUtil.isEmpty(titulo))
			pessoa.setTituloPessoaFisica(CorporativoConverter.parseTituloPessoaFisica(titulo));
	}
	
	/**
	 * Responsável por gerar uma abreviatura a partir do nome da pessoa
	 */
	private void geraAbreviatura(PessoaFisica pessoa){
		pessoa.setAbreviatura(new NomeAbnt());
		
		if(pessoa.getAbreviatura() != null && !isEmpty(pessoa.getNmPessoa())){
			pessoa.setAbreviatura(new NomeAbnt());
			pessoa.getAbreviatura().setNmAbreviadoAbnt(StringUtil.geraAbreviaturaNome(pessoa.getNmPessoa()));
		}
	}
	
	/**
	 * Responsável por validar uma abreviatura
	 * 
	 * @param e
	 * @return
	 */
	private boolean validateAbreviatura(PessoaFisica pessoa){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(pessoa.getAbreviatura().getNmAbreviadoAbnt(), "Abreviatura", lista);
		ValidatorUtil.validateMaxCaracteres(pessoa.getAbreviatura().getNmAbreviadoAbnt(), 255, "Abreviatura", lista);
		
		if(lista.isEmpty()){
			for(NomeAbnt n : pessoa.getNomesAbreviados()){
				if(n.getNmAbreviadoAbnt().toLowerCase().equals(pessoa.getAbreviatura().getNmAbreviadoAbnt().toLowerCase())){
					lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Abreviatura");
					break;
				}
			}
		}
		
		if(!lista.isEmpty()){
			addMensagensAjax(lista, UIComponent.getCurrentComponent(getFacesContext()).getClientId());
			return false;
		}
		
		return true;
	}
	
	/**
	 * Responsável por adicionar uma abreviatura à lista de abreviaturas de uma pessoa
	 * 
	 * @param e
	 */
	public void adicionarAbreviatura(PessoaFisica pessoa){
		pessoa.getAbreviatura().setNmAbreviadoAbnt(pessoa.getAbreviatura().getNmAbreviadoAbnt().trim());
		
		if(!validateAbreviatura(pessoa))
			return;
		
		pessoa.getNomesAbreviados().add(pessoa.getAbreviatura());
		
		pessoa.setAbreviatura(new NomeAbnt());
	}
	
	/**
	 * Responsável por remover uma abreviatura da pessoa
	 * 
	 * @param e
	 */
	public void removerAbreviatura(PessoaFisica pessoa){
		String nomeAbreviatura = getParameter("nome_abreviatura");
		NomeAbnt abreviaturaAremover = new NomeAbnt();
		
		for(NomeAbnt abreviatura : pessoa.getNomesAbreviados()){
			if(abreviatura.getNmAbreviadoAbnt().toLowerCase().equals(nomeAbreviatura.toLowerCase())){
				abreviaturaAremover = abreviatura;
				
				if(ValidatorUtil.isEmpty(pessoa.getNomesAbreviadosRemovidos()))
					pessoa.setNomesAbreviadosRemovidos(new ArrayList<NomeAbnt>());
				
				pessoa.getNomesAbreviadosRemovidos().add(abreviatura);
				
				break;
			}
		}
		
		pessoa.getNomesAbreviados().remove(abreviaturaAremover);
	}
	
	/**
	 * Responsável por copiar os dados da pessoa física manipulada pelo componente 
	 * para uma outra váriavel que utiliza este componente
	 * 
	 * @param pessoaFisica
	 */
	public void copiarDados(PessoaFisica pessoaFisica){
					
		pessoaFisica.setId(pessoa.getId());
		pessoaFisica.setNmPessoa(pessoa.getNmPessoa());
		pessoaFisica.setDtNascimento(pessoa.getDtNascimento());
		pessoaFisica.setTpGenero(pessoa.getTpGenero());
		pessoaFisica.setPais(pessoa.getPais());
		pessoaFisica.setPaisExpedidor(pessoa.getPaisExpedidor());
		pessoaFisica.setIdentificadorRegistrado(identificador);
		pessoaFisica.setNomesAbreviados(pessoa.getNomesAbreviados());
		pessoaFisica.setAbreviatura(pessoa.getAbreviatura());
		pessoaFisica.setCorreioEletronico(pessoa.getCorreioEletronico());
		
		if(ValidatorUtil.isEmpty(pessoaFisica.getNomesAbreviados())){
			pessoaFisica.setNomesAbreviados(new ArrayList<NomeAbnt>());
			pessoaFisica.setNomesAbreviadosRemovidos(new ArrayList<NomeAbnt>());
		}
		
		if(pessoaFisica.getCorreioEletronico() == null)
			pessoaFisica.setCorreioEletronico(new CorreioEletronico());
		
		if(pessoaFisica.getPais() == null){
			pessoaFisica.setPais(new Pais());
			pessoaFisica.getPais().setId(Pais.PAIS_BRASIL);
		}
		
		if(pessoaFisica.getTituloPessoaFisica() == null || ValidatorUtil.isEmpty(pessoaFisica.getTituloPessoaFisica().getGrauAcademico())){
			pessoaFisica.setTituloPessoaFisica(new TituloPessoaFisica());
			pessoaFisica.getTituloPessoaFisica().setPessoaFisica(pessoaFisica);
			pessoaFisica.getTituloPessoaFisica().setAreaConhecimento(new AreaConhecimento());
			pessoaFisica.getTituloPessoaFisica().setInstituicaoEnsino(new InstituicaoEnsino());
			pessoaFisica.getTituloPessoaFisica().getInstituicaoEnsino().setPais(new Pais());
			pessoaFisica.getTituloPessoaFisica().setGrauAcademico(new GrauAcademico());
		}
	}
	
	/**
	 * Responsável por preencher os dados da pessoa q é usado pelo componente
	 * para uma outra váriavel que utiliza este componente
	 * 
	 * @param pessoaFisica
	 */
	public void preencherPessoa(PessoaFisica pessoaFisica){
		pessoa.setId(pessoaFisica.getId());
		pessoa.setNmPessoa(pessoaFisica.getNmPessoa());
		pessoa.setDtNascimento(pessoaFisica.getDtNascimento());
		pessoa.setTpGenero(pessoaFisica.getTpGenero());
		pessoa.setPais(pessoaFisica.getPais());
		pessoa.setIdentificadorRegistrado(pessoaFisica.getIdentificadorRegistrado());
		pessoa.setTituloPessoaFisica(pessoaFisica.getTituloPessoaFisica());
		pessoa.setNomesAbreviados(pessoaFisica.getNomesAbreviados());
		pessoa.setAbreviatura(pessoaFisica.getAbreviatura());
		pessoa.setCorreioEletronico(pessoaFisica.getCorreioEletronico());
		
		if(ValidatorUtil.isEmpty(pessoaFisica.getNomesAbreviados())){
			pessoaFisica.setNomesAbreviados(new ArrayList<NomeAbnt>());
			pessoaFisica.setNomesAbreviadosRemovidos(new ArrayList<NomeAbnt>());
		}
		
		if(pessoaFisica.getCorreioEletronico() == null)
			pessoaFisica.setCorreioEletronico(new CorreioEletronico());
		
		if(pessoaFisica.getPais() == null){
			pessoaFisica.setPais(new Pais());
			pessoaFisica.getPais().setId(Pais.PAIS_BRASIL);
		}
		
		if(pessoaFisica.getTituloPessoaFisica() == null){
			pessoa.setTituloPessoaFisica(new TituloPessoaFisica());
			pessoa.getTituloPessoaFisica().setPessoaFisica(pessoaFisica);
			pessoa.getTituloPessoaFisica().setAreaConhecimento(new AreaConhecimento());
			pessoa.getTituloPessoaFisica().setInstituicaoEnsino(new InstituicaoEnsino());
			pessoa.getTituloPessoaFisica().getInstituicaoEnsino().setPais(new Pais());
			pessoa.getTituloPessoaFisica().setGrauAcademico(new GrauAcademico());
		}else{
			pessoa.setTituloPessoaFisica(pessoaFisica.getTituloPessoaFisica());
		}
	}
	
	
	public boolean isEmptyEmail(){
		return ((pessoa.getCorreioEletronico() == null) 
				| (ValidatorUtil.isEmpty(pessoa.getCorreioEletronico().getId()) 
						&& ValidatorUtil.isEmpty(pessoa.getCorreioEletronico().getDsCorreioEletronico())));
	}
	
	public boolean isCpf(){
		return identificador != null && identificador.getTipoIdentificadorRegistrado().isCPF();
	}
	
	public boolean isPassaporte(){
		return identificador.getTipoIdentificadorRegistrado().isPassaporte();
	}
	
	public boolean isOrcid(){
		return identificador.getTipoIdentificadorRegistrado().isORCID();
	}

	public IdentificadorRegistrado getIdentificador() {
		return identificador;
	}

	public void setIdentificador(IdentificadorRegistrado identificador) {
		this.identificador = identificador;
	}

	public PessoaFisica getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFisica pessoa) {
		this.pessoa = pessoa;
	}
	
	public boolean isExistePessoa() {
		return existePessoa;
	}

	public void setExistePessoa(boolean existePessoa) {
		this.existePessoa = existePessoa;
	}

	public boolean isBuscarCorporativo() {
		return buscarCorporativo;
	}

	public void setBuscarCorporativo(boolean buscarCorporativo) {
		this.buscarCorporativo = buscarCorporativo;
	}

}
