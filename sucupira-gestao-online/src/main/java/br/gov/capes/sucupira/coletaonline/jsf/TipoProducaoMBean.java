package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.ListDataModel;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorTipoProducao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações que envolvem os tipos de produção
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class TipoProducaoMBean extends SucupiraMBean<TipoProducao>{
	
	public final static String CADASTRAR = "/coleta_online/tipoProducao/formTipoProducao";
	
	public final static String LISTAGEM = "/coleta_online/tipoProducao/listaTipoProducao";
	
	/** Indica os tipos encontrados na consulta */
	private List<TipoProducao> tipos;
	
	/** Realiza as validações de regra referente ao tipo de produção */
	@Inject
	private ProcessadorTipoProducao processador;
	
	/**
	 * Construtor padrão
	 */
	public TipoProducaoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new TipoProducao();
		tipos = new ArrayList<TipoProducao>();
		model = new ListDataModel<TipoProducao>(tipos);
	}
	
	/**
	 * Responsável por iniciar o cadastro de um tipo de produção
	 * 
	 * @return
	 */
	public String preCadastrar(){
		iniciarOperacao();
		reset();
		
		return redirect(CADASTRAR);
	}
	
	/**
	 * Responsável por realizar a consulta dos tipos de produção
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultar() throws DAOException{
		iniciarOperacao();
		reset();
		
		tipos = getGenericDao().findAll(TipoProducao.class, "descricao", "ASC");
		
		if(tipos.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		model = new ListDataModel<TipoProducao>(tipos);
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por cadastrar um tipo de produção
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String cadastrar() throws DAOException{
		try {

			if(!validate())
				return null;
			
			if(!isAlterar()){
				processador.cadastrar(obj);
				addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Tipo de Produção");
			}
			else {
				processador.alterar(obj);
				addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Tipo de Produção");
			}
			
			finalizarOperacao();	
			
			consultar();
			
			return LISTAGEM;
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	private boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Tipo de Produção", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getNome(), 255, "Tipo de Produção", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	
	/**
	 * Responsável por recuperar um tipo de produção que será alterado
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String preAlterar() throws DAOException{
	
		iniciarOperacao();
		obj = model.getRowData();
		
		return redirect(CADASTRAR);
	}
	
	/**
	 * Responsável por visualizar os dados de um tipo de produção
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public void visualizar() throws DAOException{
	
		obj = new TipoProducao();
		
		long idTipo = getParameterLong("idTipo");
		
		if(idTipo > 0)
			obj = getGenericDao().findByPrimaryKey(TipoProducao.class, idTipo);
	}
	
	/**
	 * Realiza a ativação ou desativação de um Tipo de Produção
	 *  
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void ativarDesativar() throws DAOException, NegocioException{
	
		obj = model.getRowData();
		
		if(obj.isAtivo())
			obj.setDataFim(new Date());
		else
			obj.setDataFim(null);

		processador.alterar(obj);
		
		if(obj.isAtivo())
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Tipo de Produção");
		else
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Tipo de Produção");
	}
	
	/**
	 * Método responsável por cancelar uma alteração, redireciona para a página de listagem
	 * 
	 * @return
	 */
	public String cancelarAlterar(){
		return LISTAGEM;
	}

	public List<TipoProducao> getTipos() {
		return tipos;
	}

	public void setTipos(List<TipoProducao> tipos) {
		this.tipos = tipos;
	}

	public long getIdTipoArtistica(){
		return TipoProducao.ARTISTICA;
	}
	
	public long getIdTipoTecnica(){
		return TipoProducao.TECNICA;
	}
	
	public long getIdTipoBibliografica(){
		return TipoProducao.BIBLIOGRAFICA;
	}
	
}
