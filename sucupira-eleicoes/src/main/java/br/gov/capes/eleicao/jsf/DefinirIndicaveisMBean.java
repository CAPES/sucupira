package br.gov.capes.eleicao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.eleicao.dominio.GrupoElegivel;
import br.gov.capes.eleicao.negocio.ProcessadorDefinirIndicaveis;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ViewScoped
public class DefinirIndicaveisMBean extends SucupiraMBean<GrupoElegivel> {

	public final static String CADASTRAR = "/eleicao/definirIndicaveis/formDefinirIndicaveis";
	public final static String LISTAGEM = "/eleicao/definirIndicaveis/listaDefinirIndicaveis";
	public final static String VIEW = "/eleicao/definirIndicaveis/viewDefinirIndicaveis";
	
	private final static String TRANSACAO_GERENCIAR = "eleicoes_definirIndicaveis_gerenciar";
	
	private Integer idGrupoElegivel;
	
	private boolean voltarListagem;
	
	private GrupoElegivel objConsulta;
	
	private boolean filtroNome;
	
	private boolean filtroDesc;
	
	@EJB
	private ProcessadorDefinirIndicaveis processador;
	
	private List<GrupoElegivel> lista;

	
	public DefinirIndicaveisMBean() {
		init();
	}
	
	@PostConstruct
	public void init() {
		
		resetDadosCadastro();
		resetDadosListagem();
		
		idGrupoElegivel = getParameterInt("idGrupoElegivel");
		voltarListagem = getParameterBoolean("voltarListagem");
		
		if(idGrupoElegivel != null && idGrupoElegivel > 0)
			//obj = processador.findbyPrimaryKey(idGrupoEleitor.longValue());
			obj = getGenericDao().findByPrimaryKey(GrupoElegivel.class,idGrupoElegivel.longValue());
		
	}
	
	public String cadastrar() throws DAOException, NegocioException {
		checkTransacao(TRANSACAO_GERENCIAR);

		if (!validateCadastrar()){
			return null;
		}
		
		boolean alterar = obj.getId() > 0;
		
		processador.salvarAlterar(obj);
		
		addMensagemInformacao(alterar ? MensagensArquitetura.ALTERADO_COM_SUCESSO : MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Grupo de Indicáveis");
		
		finalizarOperacao();
	
		return listar();
	}

	public boolean validateCadastrar() {
		ListaMensagens lista = new ListaMensagens();

		ValidatorUtil.validateRequired(obj.getNome(), "Nome", lista);
		ValidatorUtil.validateRequired(obj.getDescricao(),"Descrição", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Descrição", lista);
		ValidatorUtil.validateRequired(obj.getConsulta(), "Consulta", lista);

		addMensagens(lista);

		return lista.isEmpty();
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

	
	public String preCadastrar() {
		checkTransacao(TRANSACAO_GERENCIAR);
		resetDadosCadastro();
		return redirect(CADASTRAR);
	}

	public String listar() throws DAOException {
		resetDadosListagem();
		consultar();
		return redirect(LISTAGEM);
	}
	
	public String preAlterar(GrupoElegivel g) {
		
		addMensagemAviso("Ao alterar ou remover um grupo, para que as alterações tenham impacto no evento é necessário acessar a funcionalidade Listar/Alterar Evento de Indicação e clicar em atualizar.");
		
		return redirect(CADASTRAR) + "&idGrupoElegivel=" + g.getId() + "&voltarListagem=true";
	}
	
	public String remover(GrupoElegivel g) throws DAOException {
		
		processador.remove(g);
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO,"Grupo de Indicáveis");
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

	private void resetDadosCadastro() {
		obj = new GrupoElegivel();		
	}
	
	private void resetDadosListagem() {
		lista = new ArrayList<>();
		objConsulta = new GrupoElegivel();
		filtroNome = false;
		filtroDesc = false;
	}

	public List<GrupoElegivel> getLista() throws DAOException {
		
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

	public void setLista(List<GrupoElegivel> lista) {
		this.lista = lista;
	}

	public Integer getIdGrupoElegivel() {
		return idGrupoElegivel;
	}

	public void setIdGrupoElegivel(Integer idGrupoElegivel) {
		this.idGrupoElegivel = idGrupoElegivel;
	}

	public boolean isVoltarListagem() {
		return voltarListagem;
	}

	public void setVoltarListagem(boolean voltarListagem) {
		this.voltarListagem = voltarListagem;
	}

	public GrupoElegivel getObjConsulta() {
		return objConsulta;
	}

	public void setObjConsulta(GrupoElegivel objConsulta) {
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
