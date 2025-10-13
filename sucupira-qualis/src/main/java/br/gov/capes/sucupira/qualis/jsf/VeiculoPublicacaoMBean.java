package br.gov.capes.sucupira.qualis.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_negocio.facade.FacadeFabricaNegocio;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.qualis.dao.TipoIdentificadorVeiculoPublicacaoDao;
import br.gov.capes.sucupira.qualis.dao.VeiculoPublicacaoQualisDao;
import br.gov.capes.sucupira.qualis.dominio.IdentificadorVeiculo;
import br.gov.capes.sucupira.qualis.dominio.TipoIdentificadorVeiculoPublicacao;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por realizar as operações de veículos de publicação.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class VeiculoPublicacaoMBean extends SucupiraMBean<VeiculoPublicacao> {
	
	private static final long serialVersionUID = -6591078691196621158L;

	private final static String TRANSACAO = "qualis_veiculoPublicacao_gerenciar";
	
	private final static String FORM = "/gestao_qualis/veiculoPublicacao/formVeiculoPublicacao";
	
	private final static String LISTAGEM = "/gestao_qualis/veiculoPublicacao/listaVeiculoPublicacao";
	
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	private boolean checkIssn;
	
	private boolean checkTitulo;
	
	private String issn;
	
	private String titulo;
	
	private String issnConsulta;
	
	private String tituloConsulta;
	
	private List<VeiculoPublicacao> veiculos;
	
	/**
	 * Construtor padrão.
	 */
	public VeiculoPublicacaoMBean(){
		reset();
		resetConsulta();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		inicializaVeiculo();
	}
	
	/**
	 * Inicializa os objetos da consulta.
	 */
	private void resetConsulta(){
		checkTitulo = false;
		checkIssn = false;
		
		titulo = new String();
		issn = new String();
		
		issnConsulta = null;
		tituloConsulta = null;
		
		veiculos = new ArrayList<VeiculoPublicacao>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	private void inicializaVeiculo(){
		obj = new VeiculoPublicacao();
		obj.setSubtipoProducao(new SubtipoProducao(SubtipoProducao.ARTIGO_EM_PERIODICO));
		obj.setIdentificador(new IdentificadorVeiculo());
		obj.getIdentificador().setTipo(new TipoIdentificadorVeiculoPublicacao(TipoIdentificadorVeiculoPublicacao.ISSN));
	}
	
	public String iniciar(){
//		checkTransacao(TRANSACAO);
		reset();
		iniciarOperacao();
		return redirect(FORM);
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos.
	 * 
	 * @return
	 */
	public boolean validate(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getTitulo(), "Título", erros);
		ValidatorUtil.validateRequired(obj.getSubtipoProducao(), "Tipo do veículo", erros);
		ValidatorUtil.validateRequired(obj.getIdentificador().getTipo(), "Tipo do identificador", erros);
		ValidatorUtil.validateRequired(obj.getIdentificador().getCodigo(), "Valor do identificador", erros);
		ValidatorUtil.validateRequired(obj.getJustificativa(), "Justificativa", erros);
		
		confirm.validate(erros);
		
		if(!erros.isEmpty())
			addMensagens(erros);
		
		return erros.isEmpty();
	}
	
	/**
	 * Responsável por cadastrar um veículo de publicação.
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String cadastrar() throws DAOException {
		try {
//			checkTransacao(TRANSACAO);
			
			if(!validate())
				return null;
			
			FacadeFabricaNegocio.getFabricaQualis().getProcessadorVeiculo().cadastrarVeiculoPeriodico(obj.getTitulo(), obj.getIdentificador().getCodigo(), obj.getJustificativa());
			
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Veículo de Publicação");
			
			finalizarOperacao();
			
			return iniciar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	public String listar(){
		resetConsulta();
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por realizar a consultas dos veículos de publicação.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultar() throws DAOException{
		erros = new ListaMensagens();
		
		if(!checkTitulo && !checkIssn)
			erros.addErro("É necessário selecionar pelo menos um filtro de busca.");
		
		if(checkIssn)
			ValidatorUtil.validateRequiredFiltroBusca(issn, "ISSN", erros);
		
		if(checkTitulo)
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		setCamposConsulta();
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(veiculos))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Seta as variáveis para consulta dos veículos de publicação.
	 */
	private void setCamposConsulta() {
		issnConsulta = null;
		tituloConsulta = null;
		
		if(checkIssn)
			issnConsulta = issn;
		
		if(checkTitulo)
			tituloConsulta = titulo;
		
		setPaginacao(new PaginacaoListagem(1));
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{
		veiculos = getDao(VeiculoPublicacaoQualisDao.class).findByTituloIssn(tituloConsulta, issnConsulta, getPaginacao());
	}
	
	public List<SelectItem> getSubtiposProducao(){
		return toSelectItens(getDao(SubtipoProducaoDao.class).findAtivosQualis(), "id", "nome");
	}
	
	public List<SelectItem> getTiposIdentificadores() throws DAOException, ConfiguracaoAmbienteException{
		return toSelectItens(getDao(TipoIdentificadorVeiculoPublicacaoDao.class).findAll(TipoIdentificadorVeiculoPublicacao.class), "id", "sigla");
	}

	public boolean isCheckIssn() {
		return checkIssn;
	}

	public void setCheckIssn(boolean checkIssn) {
		this.checkIssn = checkIssn;
	}

	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public String getIssn() {
		return issn;
	}

	public void setIssn(String issn) {
		this.issn = issn;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public List<VeiculoPublicacao> getVeiculos() {
		return veiculos;
	}

	public void setVeiculos(List<VeiculoPublicacao> veiculos) {
		this.veiculos = veiculos;
	}
	
}