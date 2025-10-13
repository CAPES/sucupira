package br.gov.capes.eleicao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.eleicao.dominio.GrupoEleitor;
import br.gov.capes.eleicao.negocio.ProcessadorDefinirPublico;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ViewScoped
public class DefinirPublicoMBean extends SucupiraMBean<GrupoEleitor> {

	public final static String CADASTRAR = "/eleicao/definirPublico/formDefinirPublico";
	public final static String LISTAGEM = "/eleicao/definirPublico/listaDefinirPublico";
	public final static String VIEW = "/eleicao/definirPublico/viewDefinirPublico";
	
	private final static String TRANSACAO_GERENCIAR = "eleicoes_definirPublico_gerenciar";
	
	private boolean voltarListagem;
	
	private Integer idGrupoEleitor;
	
	private GrupoEleitor objConsulta;
	
	private boolean filtroNome;
	
	private boolean filtroDesc;
	
	@EJB
	private ProcessadorDefinirPublico processador;
	
	private List<GrupoEleitor> lista;

	
	public DefinirPublicoMBean() {
		init();
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	@PostConstruct
	public void init() {
		
		resetDadosCadastro();
		resetDadosListagem();
		
		idGrupoEleitor = getParameterInt("idGrupoEleitor");
		voltarListagem = getParameterBoolean("voltarListagem");
		
		if(idGrupoEleitor != null && idGrupoEleitor > 0)
			//obj = processador.findbyPrimaryKey(idGrupoEleitor.longValue());
			obj = getGenericDao().findByPrimaryKey(GrupoEleitor.class,idGrupoEleitor.longValue());
		
		
	}
	
	public String cadastrar() throws DAOException, NegocioException {
		checkTransacao(TRANSACAO_GERENCIAR);

		if (!validateCadastrar()){
			return null;
		}
		
		boolean alterar = obj.getId() > 0;
		
		processador.salvarAlterar(obj);
		
		addMensagemInformacao(alterar ? MensagensArquitetura.ALTERADO_COM_SUCESSO : MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Público");
		
		finalizarOperacao();
	
		return listar();
	}

	public boolean validateCadastrar() throws NegocioException {
		ListaMensagens lista = new ListaMensagens();

		ValidatorUtil.validateRequired(obj.getNome(), "Nome", lista);
		
		if(obj.getQtdMaxIndicacoes() == null || obj.getQtdMaxIndicacoes() <= 0)
			lista.addErro("A Quantidade Máxima de Indicações precisa ser maior que zero.");
		
		ValidatorUtil.validateNumeroInteiro(obj.getQtdMinIndicacoes().toString(),"Quantidade Mínima de Indicações", lista);
			
		if(obj.getQtdMaxIndicacoes() != null && obj.getQtdMinIndicacoes() != null && obj.getQtdMinIndicacoes() > obj.getQtdMaxIndicacoes())
			lista.addErro("Quantidade Mínima de Indicações não pode ser maior que Quantidade Máxima de Indicações");
		
						
		
		ValidatorUtil.validateRequired(obj.getDescricao(), "Descrição", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Descrição", lista);
		ValidatorUtil.validateRequired(obj.getConsulta(), "Consulta", lista);

	
			
		addMensagens(lista);

		return lista.isEmpty();
	}
	
	public String preCadastrar() {
		checkTransacao(TRANSACAO_GERENCIAR);
		resetDadosCadastro();
		return redirect(CADASTRAR);
	}

	public String listar() throws DAOException {
		checkTransacao(TRANSACAO_GERENCIAR);
		resetDadosListagem();
		consultar();
		return redirect(LISTAGEM);
	}
	
	public String preAlterar(GrupoEleitor g) {
		
		addMensagemAviso("Ao alterar ou remover um grupo, para que as alterações tenham impacto no evento é necessário acessar a funcionalidade Listar/Alterar Evento de Indicação e clicar em atualizar.");
		
		return redirect(CADASTRAR) + "&idGrupoEleitor=" + g.getId() + "&voltarListagem=true";
	}
	
	public String remover(GrupoEleitor g) throws DAOException {
		
		processador.remove(g);
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO,"Público");
		getExternalContext().getFlash().setKeepMessages(true);
		consultar();
		return null;
	}
	
	public void carregarDadosListagem() throws DAOException{
		lista = processador.consultar(objConsulta,getPaginacao());
	}

	public void consultar() throws DAOException {
		
		ListaMensagens validarConsulta = validarConsulta();
		
		if(!validarConsulta.isEmpty()) {
			addMensagens(validarConsulta);
			return;
		}
		
		getPaginacao().setPaginaAtual(1);		
		carregarDadosListagem();
		if(lista.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
	}

	private ListaMensagens validarConsulta() {
		
		ListaMensagens erros = new ListaMensagens();
		
		if (filtroNome){
			ValidatorUtil.validateRequired(objConsulta.getNome(), "Nome", erros);
		}
		
		if (filtroDesc){
			ValidatorUtil.validateRequired(objConsulta.getDescricao(), "Descrição", erros);
		}
		
		return erros;
		
	}

	private void resetDadosCadastro() {
		obj = new GrupoEleitor();		
	}
	
	private void resetDadosListagem() {
		lista = new ArrayList<>();
		objConsulta = new GrupoEleitor();
		filtroDesc = false;
		filtroNome = false;
	}

	public List<GrupoEleitor> getLista() throws DAOException {
		
		if(lista.isEmpty())
			consultar();
		
		return lista;
	}
	
	@Override
	public String cancelar() {
		
		if(voltarListagem)
			return redirect(LISTAGEM);
		else return super.cancelar();
	}

	public void setLista(List<GrupoEleitor> lista) {
		this.lista = lista;
	}

	public Integer getIdGrupoEleitor() {
		return idGrupoEleitor;
	}

	public void setIdGrupoEleitor(Integer idGrupoEleitor) {
		this.idGrupoEleitor = idGrupoEleitor;
	}

	public boolean isVoltarListagem() {
		return voltarListagem;
	}

	public void setVoltarListagem(boolean voltarListagem) {
		this.voltarListagem = voltarListagem;
	}

	public GrupoEleitor getObjConsulta() {
		return objConsulta;
	}

	public void setObjConsulta(GrupoEleitor objConsulta) {
		this.objConsulta = objConsulta;
	}

	public boolean isFiltroNome() {
		return filtroNome;
	}

	public void setFiltroNome(boolean filtroNome) {
		this.filtroNome = filtroNome;
	}

	public boolean isFiltroDesc() {
		return filtroDesc;
	}

	public void setFiltroDesc(boolean filtroDesc) {
		this.filtroDesc = filtroDesc;
	}
}
