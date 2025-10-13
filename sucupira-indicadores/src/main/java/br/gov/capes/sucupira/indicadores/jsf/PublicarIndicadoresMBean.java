package br.gov.capes.sucupira.indicadores.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.indicadores.dao.IndicadorDao;
import br.gov.capes.sucupira.indicadores.dominio.CategoriaIndicador;
import br.gov.capes.sucupira.indicadores.dominio.Indicador;
import br.gov.capes.sucupira.indicadores.dominio.IndicadorParametro;
import br.gov.capes.sucupira.indicadores.dominio.TipoSituacaoIndicador;
import br.gov.capes.sucupira.indicadores.dominio.ValorParametro;
import br.gov.capes.sucupira.indicadores.negocio.ProcessadorIndicadores;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar a publicação dos indicadores.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PublicarIndicadoresMBean extends SucupiraMBean<Indicador>{
	
	private final static int PUBLICAR = 1;
	
	private final static int ESTORNAR = 2;
	
	private final static String TRANSACAO = "indicadores_publicarIndicadores_publicar";
	
	private final static String LISTAGEM = "/indicadores/publicar/listaIndicadores";
	
	private final static String VISUALIZAR = "/indicadores/publicar/viewIndicadores";
	
	private int operacao;
	
	@EJB
	private ProcessadorIndicadores processador;
	
	/** Indica o nome do indicador utilizado na consulta. */
	private String nome;
	
	/** Indica a categoria do indicador utilizado na consulta. */
	private CategoriaIndicador categoria;
	
	/** Indica a categoria do indicador utilizado na consulta. */
	private TipoSituacaoIndicador tipoSituacao;
	
	/** Indica se a consulta é pelo nome do indicador. */
	private boolean checkNome;
	
	/** Indica se a consulta é pela categoria do indicador. */
	private boolean checkCategoria;
	
	/** Indica se a consulta é pela situação do indicador. */
	private boolean checkSituacao;
	
	private List<Indicador> indicadores;
	
	private Map<Indicador, Boolean> checkedSelecionados;
	
	/**
	 * Construtor padrão.
	 */
	public PublicarIndicadoresMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		obj = new Indicador();
		
		nome = new String();
		categoria = new CategoriaIndicador();
		tipoSituacao = new TipoSituacaoIndicador();
		
		checkNome = false;
		checkCategoria = false;
		checkSituacao = false;
		
		indicadores = new ArrayList<Indicador>();
		checkedSelecionados = new HashMap<Indicador, Boolean>();
	}
	
	public String iniciarPublicar() throws Exception{
		operacao = PUBLICAR;
		return iniciar();
	}
	
	public String iniciarEstornar() throws Exception{
		operacao = ESTORNAR;
		return iniciar();
	}
	
	/**
	 * Responsável por redirecionar para a listagem de indicadores.
	 * 
	 * @return
	 * @throws Exception 
	 */
	private String iniciar() throws Exception{
		checkTransacao(TRANSACAO);
		
		iniciarOperacao();
		
		reset();
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por realizar a consulta dos indicadores.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultar() throws DAOException{
		String nomeIndicador = null;
		Long idCategoria = null;
		Long idTipo = 0L;
		List<Long> idsTipos = new ArrayList<Long>();
				
		erros = new ListaMensagens();
		
		if(checkNome){
			ValidatorUtil.validateRequiredFiltroBusca(nome, "Nome", erros);
			nomeIndicador = nome;
		}
		
		if(checkCategoria){
			ValidatorUtil.validateRequiredFiltroBusca(categoria, "Categoria", erros);
			idCategoria = categoria.getId();
		}
		
		if(checkSituacao){
			ValidatorUtil.validateRequiredFiltroBusca(tipoSituacao, "Situação", erros);
			idTipo = tipoSituacao.getId();
		}
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return LISTAGEM;
		}
		
		if(isPublicar()){
			idsTipos.add(TipoSituacaoIndicador.PENDENTE_PUBLICACAO);
			idsTipos.add(TipoSituacaoIndicador.ESTORNADO);
		} else{
			idsTipos.add(TipoSituacaoIndicador.PUBLICADO);
		}
						
		indicadores = getDao(IndicadorDao.class).findGeral(nomeIndicador, idCategoria, idTipo, idsTipos);
		
		if(ValidatorUtil.isEmpty(indicadores))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		checkedSelecionados = new HashMap<Indicador, Boolean>();
		
		for(Indicador i : indicadores)
			checkedSelecionados.put(i, false);
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por selecionar um indicador para publicar/despublicar.
	 * 
	 * @param indicador
	 * @return
	 * @throws DAOException
	 */
	public String visualizar(Indicador indicador) throws DAOException{
		checkTransacao(TRANSACAO);
		
		obj = getGenericDao().findByPrimaryKey(indicador);
		obj.setSituacaoAtual(indicador.getSituacaoAtual());
		obj.setParametros(getGenericDao().findByField(IndicadorParametro.class, "indicador.id", obj.getId()));
		obj.setParametrosRemovidos(new ArrayList<IndicadorParametro>());
		
		for(IndicadorParametro i : obj.getParametros()){
			i.setValores(getGenericDao().findByField(ValorParametro.class, "indicadorParametro.id", i.getId()));
			i.setValoresRemovidos(new ArrayList<ValorParametro>());
			i.setValor(new ValorParametro());
			
			for(ValorParametro v : i.getValores()){
				if(v.getDescricao() == null)
					v.setValor(new String());
				
				if(v.getDescricao().toUpperCase().equalsIgnoreCase(i.getValor().getDescricao())){
					v.setPadrao(true);
					break;
				}
			}
		}
		
		return redirect(VISUALIZAR);
	}
	
	/**
	 * Responsável por publicar/despublicar um indicador.
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String cadastrar() throws DAOException{
		try {
			checkTransacao(TRANSACAO);
			
			if(!checkedSelecionados.containsValue(true)){
				addMensagemErro("É necessário informar pelo menos um indicador para realizar a operação.");
				return null;
			}
			
			List<Indicador> indicadores = new ArrayList<Indicador>();
			for(Entry<Indicador, Boolean> e : checkedSelecionados.entrySet()){
				if(e.getValue())
					indicadores.add(e.getKey());
			}
			
			if(isPublicar()){
				processador.publicar(indicadores);
				addMensagemInformacao("Indicador(es) publicado(s) com sucesso.");
			}
			else if(isEstornar()){
				processador.estornar(indicadores);
				addMensagemInformacao("Indicador(es) estornado(s) com sucesso.");
			}
			
			finalizarOperacao();
			
			return consultar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por recuperar todas as categorias de indicadores.
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getCategorias() throws DAOException{
		return toSelectItens(getGenericDao().findAll(CategoriaIndicador.class, "nome", "asc"), "id", "nome");
	}
	
	public List<SelectItem> getSituacoes() throws DAOException{
		List<SelectItem> tipos = new ArrayList<SelectItem>();
		
		if(isPublicar()){
			tipos.add(new SelectItem(TipoSituacaoIndicador.PENDENTE_PUBLICACAO, "Pendente de Publicação"));
			tipos.add(new SelectItem(TipoSituacaoIndicador.ESTORNADO, "Estornado"));			
		} else
			tipos.add(new SelectItem(TipoSituacaoIndicador.PUBLICADO, "Publicado"));
				
		return tipos;		
	}
	
	public boolean isPublicar(){
		return operacao == PUBLICAR;
	}
	
	public boolean isEstornar(){
		return operacao == ESTORNAR;
	}
	
	public String getDescricao(){
		if(isPublicar())
			return "Publicar";
		else if(isEstornar())
			return "Estornar";
		else
			return "";
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public CategoriaIndicador getCategoria() {
		return categoria;
	}

	public void setCategoria(CategoriaIndicador categoria) {
		this.categoria = categoria;
	}

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public boolean isCheckCategoria() {
		return checkCategoria;
	}

	public void setCheckCategoria(boolean checkCategoria) {
		this.checkCategoria = checkCategoria;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public List<Indicador> getIndicadores() {
		return indicadores;
	}

	public void setIndicadores(List<Indicador> indicadores) {
		this.indicadores = indicadores;
	}

	public Map<Indicador, Boolean> getCheckedSelecionados() {
		return checkedSelecionados;
	}

	public void setCheckedSelecionados(Map<Indicador, Boolean> checkedSelecionados) {
		this.checkedSelecionados = checkedSelecionados;
	}

	public TipoSituacaoIndicador getTipoSituacao() {
		return tipoSituacao;
	}

	public void setTipoSituacao(TipoSituacaoIndicador tipoSituacao) {
		this.tipoSituacao = tipoSituacao;
	}
	
}