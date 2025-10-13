package br.gov.capes.sucupira.indicadores.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.indicadores.dao.IndicadorDao;
import br.gov.capes.sucupira.indicadores.dominio.CategoriaIndicador;
import br.gov.capes.sucupira.indicadores.dominio.Indicador;
import br.gov.capes.sucupira.indicadores.dominio.IndicadorParametro;
import br.gov.capes.sucupira.indicadores.dominio.ParametroInd;
import br.gov.capes.sucupira.indicadores.dominio.TipoParametro;
import br.gov.capes.sucupira.indicadores.dominio.TipoSituacaoIndicador;
import br.gov.capes.sucupira.indicadores.dominio.ValorParametro;
import br.gov.capes.sucupira.indicadores.negocio.ProcessadorIndicadores;
import br.gov.capes.sucupira.parametros.ParametrosIndicadores;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações que envolve a manipulação dos indicadores.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class IndicadoresMBean extends SucupiraMBean<Indicador>{
	
	private final static String TRANSACAO = "indicadores_manutencaoIndicadores_gerenciar";

	private final static String FORM = "/indicadores/indicadores/formIndicadores";
	
	private final static String LISTAGEM = "/indicadores/indicadores/listaIndicadores";
	
	private final static String VISUALIZAR = "/indicadores/indicadores/viewIndicadores";
	
	private final static String AVALIAR_COORD = "/indicadores/indicadores/avaliar_coord";
	
	private String URL_BASE = new String();
	
	@EJB
	private ProcessadorIndicadores processador;
	
	/** Indica o nome do indicador utilizado na consulta. */
	private String nome;
	
	/** Indica a categoria do indicador utilizado na consulta. */
	private CategoriaIndicador categoria;
	
	/** Indica se a consulta é pelo nome do indicador. */
	private boolean checkNome;
	
	/** Indica se a consulta é pela categoria do indicador. */
	private boolean checkCategoria;
	
	/** Indica se a consulta é pela situação do indicador. */
	private boolean checkSituacao;
	
	/** Indica a categoria do indicador utilizado na consulta. */
	private TipoSituacaoIndicador tipoSituacao;
	
	private boolean aceitarCoord;	
		

	/** Armazena a observação do parecer do coordenador de área. */
	private String obs;
	
	private ParametroInd parametro;
	
	private List<Indicador> indicadores;
	
	/** URL utilizada para importar parâmetros */
	private String urlImportar;
	
	/**
	 * Construtor padrão.
	 */
	public IndicadoresMBean(){
		reset();
		resetConsulta();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		obj = new Indicador();
		obj.inicializaDados();
		
		obj.setParametros(new ArrayList<IndicadorParametro>());
		obj.setParametrosRemovidos(new ArrayList<IndicadorParametro>());
		
		urlImportar = "";
		
		parametro = new ParametroInd();

		obs = new String();
		aceitarCoord = true;
	}
	
	/**
	 * Inicializa os objetos da consulta.
	 */
	private void resetConsulta(){
		nome = new String();
		categoria = new CategoriaIndicador();
		tipoSituacao = new TipoSituacaoIndicador();
		
		checkNome = false;
		checkCategoria = false;
		checkSituacao = false;
		
		indicadores = new ArrayList<Indicador>();
	}
	
	private void recuperaUrlBase() throws DAOException{
		URL_BASE = ParametroHelper.getInstance().getParametro(ParametrosIndicadores.URL_SAS);
	}
	
	/**
	 * Responsável por redirecionar para o cadastro do indicador.
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String preCadastrar() throws Exception{
		checkTransacao(TRANSACAO);
		
		iniciarOperacao();
		
		reset();
		
		recuperaUrlBase();
		
		return redirect(FORM);
	}
	
	
	/**
	 * 
	 * Este método envia um comando para que seja iniciado processo de atualzição da base do SAS.
	 * 
	 * @return
	 * @throws Exception
	 */
	public String enviarComandoAtualizarIndicadoresBaseSAS() throws Exception{
		checkTransacao(TRANSACAO);		
		
		try {
			String exec = ParametroHelper.getInstance().getParametro(ParametrosIndicadores.COMANDO_ATUALIZAR_BASE_SAS);		
			Process p = Runtime.getRuntime().exec(exec);
			p.waitFor();
			
			//caso seja necessário saber o retorno podemos usar os inputstreams
			//IOUtils.copy(p.getErrorStream(),System.err);
			//IOUtils.copy(p.getInputStream(),System.out);		
			
			if(p != null && p.exitValue() == 0) {
				addMensagemAviso("O comando foi enviado e executado com sucesso.");
			} else {
				addMensagemErro("O comando foi enviado, mas processado com erro.");
			}	
		} catch(Exception e) {
			addMensagemErro("Erro ao enviar comando para atualização da base do SAS.");
		}
		
		return null;
	}
	
	
	
	/**
	 * Responsável por recuperar os dados de um determinado indicador.
	 *  
	 * @param indicador
	 * @throws DAOException
	 */
	private void recuperarIndicador(Indicador indicador) throws DAOException{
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
	}
	
	/**
	 * Responsável por redirecionar para a página de alteração do indicador.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String preAlterar(Indicador indicador) throws DAOException{
		checkTransacao(TRANSACAO);
		
		iniciarOperacao();
		
		reset();
		
		recuperarIndicador(indicador);
		
		recuperaUrlBase();
		
		getUrl();
		
		return redirect(FORM);
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String listar() throws DAOException{
		checkTransacao(TRANSACAO);
		reset();
		resetConsulta();
		return consultar();
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem.
	 * 
	 * @return
	 */
	public String voltarListagem(){
		return redirect(LISTAGEM);
	}
	
	/**
	 * Adiciona um parâmetro ao indicador.
	 * 
	 * @throws DAOException 
	 */
	public void adicionarParametro() throws DAOException{
		erros = new ListaMensagens();
		
		if(ValidatorUtil.isNotEmpty(parametro))
			parametro = getGenericDao().findByPrimaryKey(parametro);
		else
			parametro = new ParametroInd();
		
		ValidatorUtil.validateRequired(parametro, "Parâmetro", erros);
		
		if(obj.getParametros().contains(parametro))
			erros.addErro("Este parâmetro já foi adicionado.");
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return;
		}
		
		IndicadorParametro ip = new IndicadorParametro();
		ip.inicializaDados();
		ip.inicializaDadosTransientes();
		ip.setParametro(parametro);
		
		if(!obj.getParametros().contains(ip)){
			obj.getParametros().add(ip);
			parametro = new ParametroInd();
		}else{
			erros.addErro("Este parâmetro já foi adicionado.");
			addMensagens(erros);
			return;
		}
	}
	
	/**
	 * Importa parâmetros a partir da URL informada
	 * 
	 */
	public void importarParametros(){
		
		urlImportar = urlImportar.replace(" ", "");

		erros = new ListaMensagens();
		
		if (urlImportar == null || urlImportar.equals("")){
			addMensagemErro("É necessário informar uma URL para a importação de parâmetros.");
			return;
		}
		
		
		ValidatorUtil.validateUrl(urlImportar, erros);

		// Verificar se a URL é válida
		if (erros.isEmpty() && (!urlImportar.contains(URL_BASE) || !urlImportar.startsWith(URL_BASE)))
			erros.addErro("A URL informada não possui um formato válido");
		
		if (erros.isEmpty()){
			String formato = urlImportar.replace(URL_BASE, "");
			
			while (formato.length() > 0){
				if (	formato.startsWith("&") || formato.startsWith("=") || 
						(!formato.contains("=")) ||
						(formato.contains("&") && ( formato.indexOf("&") < formato.indexOf("="))) ||
						(formato.substring(formato.length()-1).equals("&") || formato.substring(formato.length()-1).equals("=") )
				){
					erros.addErro("A URL informada não possui um formato válido");
					break;
				}
				
				if (formato.contains("&"))
					formato = formato.substring(formato.indexOf("&")+1);
				else
					formato = "";
			}
			
		}
		if(!erros.isEmpty()){
			addMensagens(erros);
			return;
		}
		
		String parametros = urlImportar.replace(URL_BASE, "");
		
		// Verifica os parâmetros já existentes
		List<ParametroInd> parametrosExistentes = getGenericDao().findByField(ParametroInd.class, "ativo", true, "nome", "asc");
		
		while (parametros.length() > 0){
			
			int fim = 0;
			
			// Nome do parâmetro
			if (!parametros.isEmpty() && parametros.contains("="))
				fim = parametros.indexOf("=");
			else 
				fim = parametros.length();
			
			String p = parametros.substring(0, fim);
			if (parametros.length() > fim)
				parametros = parametros.substring(fim+1);
			else
				parametros = "";
			
			// Valor padrão do parâmetro		
			if (parametros.contains("&"))
				fim = parametros.indexOf("&");
			else {
				fim = parametros.length();
			}
						
			String valor = parametros.substring(0, fim);
			if (parametros.length() > fim)
				parametros = parametros.substring(fim+1);
			else
				parametros = "";
						
			// Validação do parâmetro
			IndicadorParametro i = new IndicadorParametro();
			i.setParametro(new ParametroInd());
			i.getParametro().setNome(p);
			boolean temErro = false;
			
			if (p.length() > 255){
				erros.addErro("O nome do parâmetro deve ter até 255 caracteres.");
				temErro = true;
			}
			
			if (!temErro){
				for (IndicadorParametro par : obj.getParametros()){
					if (par.getParametro().getUrl().equals(p) || getStringParametro(par).equals(getStringParametro(i))){
						erros.addErro("O parâmetro \"" + p + "\" já foi adicionado com o nome \"" + par.getParametro().getNome() + "\"");
						temErro = true;
					}
				}
			}
			
			if (!temErro){
				for (ParametroInd pe : parametrosExistentes){
					if (pe.getNome().equals(p)){
						erros.addErro("Já existe um parâmetro com o nome \"" + p + "\".");
						break;
					}
					if (pe.getUrl().equals(p)){
						erros.addErro("Já existe um parâmetro com o nome na URL \"" + p + "\".");
						break;
					}
						
				}
			}
			
			if(!erros.isEmpty()){
				addMensagens(erros);
				return;
			}
			
			// Cria o parametro
			ParametroInd parametro = new ParametroInd();
			parametro.setAtivo(true);
			parametro.setNome(p);
			parametro.setTipoParametro(new TipoParametro(TipoParametro.TEXTO));
			parametro.setUrl(p);
			parametro.setVisivel(true);
			
			// Criar o valor padrão do parâmetro
			ValorParametro v = new ValorParametro();
			v.setDescricao(valor);
			v.setValor(valor);
			v.setPadrao(true);
			
			// Importa o parâmetro
			IndicadorParametro ip = new IndicadorParametro();
			ip.inicializaDados();
			ip.inicializaDadosTransientes();
			ip.setParametro(parametro);
			ip.getValores().add(v);
			
			if(!obj.getParametros().contains(ip)){
				obj.getParametros().add(ip);
				parametro = new ParametroInd();
			}else{
				erros.addErro("Este parâmetro já foi adicionado.");
				addMensagens(erros);
				return;
			}
			
		}
		
		
	}
	
	/**
	 * Remove um parâmetro do indicador.
	 * 
	 * @param p
	 */
	public void removerParametro(IndicadorParametro p){
		if(ValidatorUtil.isNotEmpty(p))
			obj.getParametrosRemovidos().add(p);
		
		obj.getParametros().remove(p);
	}
	
	/**
	 * Responsável por formatar o valor do parâmetro que será utilizado na url.
	 * 
	 * @param valor
	 * @return
	 */
	private String getValorFormatado(String valor){
		String valorFormatado = valor;
		
		valorFormatado = valorFormatado.trim();
		valorFormatado = valorFormatado.toUpperCase();
		valorFormatado = valorFormatado.replace(" ", "+");
		
		return valorFormatado;
	}
	
	/**
	 * Adiciona um valor a um parâmetro do indicador.
	 * 
	 * @param i
	 * @throws DAOException
	 */
	public void adicionarValor(IndicadorParametro i) throws DAOException{
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(i.getValor().getDescricao(), "Valor do Parâmetro", erros);
		//ValidatorUtil.validateRequiredId(i.getParametro().getId(), "Valor do Parâmetro", erros);
		
		if(i.getValores().contains(i.getValor()))
			erros.addErro("Este valor de parâmetro já foi adicionado.");
		
		if(isParametroEspecial(i) && !isCombo(i) && ValidatorUtil.isEmpty(i.getValor().getValor())){
			erros.addErro("É necessário selecionar um dos valores exibidos na listagem.");
		}
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return;
		}
		
		if(isParametroEspecial(i) && ValidatorUtil.isNotEmpty(i.getValores())){
			addMensagemErro("O parametro escolhido não permite mais de um valor.");
			return;
		}
		
		if(!i.getValores().contains(i.getValor())){
			if(i.getParametro().getTipoParametro().isPrograma())
				i.getValor().setValor(getValorFormatado(i.getValor().getValor()));
			else
				i.getValor().setValor(getValorFormatado(i.getValor().getDescricao()));
			
			i.getValores().add(i.getValor());
			
			definirValorPadrao(i, i.getValor().getValor().toString());
			
			i.setValor(new ValorParametro());
			
		}else{
			erros.addErro("Este valor de parâmetro já foi adicionado.");
			addMensagens(erros);
			return;
		}
		
	}
	
	/**
	 * Remove um valor de um parâmetro do indicador.
	 * 
	 * @param i
	 * @param v
	 */
	public void removerValor(IndicadorParametro i, ValorParametro v){
		if(ValidatorUtil.isNotEmpty(v))
			i.getValoresRemovidos().add(v);
		
		i.getValores().remove(v);
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos.
	 * 
	 * @return
	 */
	private boolean validate(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Nome", erros);
		ValidatorUtil.validateRequired(obj.getCategoria(), "Categoria", erros);
		
		if (obj.getParametros() == null || obj.getParametros().isEmpty()){
			erros.addErro("É necessário informar pelo menos um parâmetro.");
		}
		
		if(ValidatorUtil.isNotEmpty(obj.getParametros())){
			for(IndicadorParametro i : obj.getParametros()){
				if(ValidatorUtil.isEmpty(i.getValores()))
					erros.addErro("É necessário informar pelo menos um valor para o parâmetro " + i.getParametro().getNome().toUpperCase() + ".");
				else{
					boolean existeValorPadrao = false;
					for(ValorParametro v : i.getValores())
						if(v.isPadrao())
							existeValorPadrao = true;
					
					if(!existeValorPadrao)
						erros.addErro("É necessário informar um valor padrão para o parâmetro " + i.getParametro().getNome().toUpperCase() + ".");
				}
			}
		}
		
		if(!erros.isEmpty())
			addMensagens(erros);
		
		return erros.isEmpty();
	}
	
	/**
	 * Responsável por cadastrar um indicador.
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public String cadastrar() throws NegocioException, DAOException{
		try {
			checkTransacao(TRANSACAO);
			
			if(!validate())
				return null;
			
			processador.cadastrar(obj);
			
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Indicador");
			
			finalizarOperacao();
			
			resetConsulta();
			
			return consultar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por alterar um indicador.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String alterar() throws DAOException{
		try {
			checkTransacao(TRANSACAO);
			
			if(!validate())
				return null;

			obj.setCategoria(getGenericDao().findByExactField(CategoriaIndicador.class, "id", obj.getCategoria().getId()));
			
			processador.alterar(obj);
			
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Indicador");
			
			finalizarOperacao();
			
			return consultar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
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
		
		indicadores = getDao(IndicadorDao.class).findGeral(nomeIndicador, idCategoria, idTipo, new ArrayList<Long>());
		
		if(ValidatorUtil.isEmpty(indicadores))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por visualizar um indicador.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String visualizar(Indicador indicador) throws DAOException{
		checkTransacao(TRANSACAO);
		recuperarIndicador(indicador);
		return redirect(VISUALIZAR);
	}
	
	public String preAvaliarCoordenador(Indicador indicador) throws DAOException{
		checkTransacao(TRANSACAO);
		recuperarIndicador(indicador);
		
		return redirect(AVALIAR_COORD);
	}
	
	public String avaliarCoordenador(){
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por remover um indicador.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String remover(Indicador indicador) throws DAOException{
		try {
			checkTransacao(TRANSACAO);
			
			iniciarOperacao();
			
			processador.remover(indicador);
			
			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Indicador");
			
			finalizarOperacao();
			
			return consultar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Seleciona um dos valores informados como valor padrão do parâmetro.
	 * 
	 * @param i
	 * @throws DAOException
	 */
	public void definirValorPadrao(IndicadorParametro i, String valor) throws DAOException{
		
		for(ValorParametro v : i.getValores())
			if(v.getValor() == valor)
				v.setPadrao(true);
			else
				v.setPadrao(false);

	}
	
	/**
	 * Responsável por gerar a url de acordo com os parâmetros adicionados.
	 * 
	 * @return
	 */
	public String getUrl(){
		String url = URL_BASE;
		
		if(ValidatorUtil.isNotEmpty(obj.getParametros())){
			int j = 0;
			
			for(IndicadorParametro i : obj.getParametros()){
				j++;
				
				url += i.getParametro().getUrl();
				
				if(ValidatorUtil.isNotEmpty(i.getValores())){
					boolean naoPossuiValorPadrao = true;
					for(ValorParametro v : i.getValores()){
						if(v.isPadrao()){
							url += "=" + v.getValor();
							naoPossuiValorPadrao = false;
							break;
						}
					}
					if(naoPossuiValorPadrao)
						url += "=" + null;
				}
				else
					url += "=" + null;
				
				if(j < obj.getParametros().size())
					url += "&";
			}
		}
		return url;
	}
	
	/**
	 * 
	 * @param i
	 * @return
	 */
	public String getStringParametro(IndicadorParametro i){
		String valor = new String();
		
		if(i != null && i.getParametro() != null && i.getParametro().getNome() != null){
			valor = i.getParametro().getNome();
			valor = valor.replace(" ", "_");
			valor = StringUtil.normaliza(valor);
			valor = valor.replaceAll("[-+=*&;%$#@!^~]", "");
			valor = valor.replaceAll("['\"]", "");
			valor = valor.replaceAll("[<>()\\{\\}]", "");
			valor = valor.replaceAll("['\\\\.,()|/]", "");
			valor = valor.replaceAll("[^!-ÿ]{1}[^ -ÿ]{0,}[^!-ÿ]{1}|[^!-ÿ]{1}", "");
			valor = valor.replaceAll("[´^~¹²³£¢¬7]", "");
			valor = valor.replaceAll("[\\],\\[]", "");
			valor += i.getParametro().getId();
		}
		
		return valor;
	}
	
	/**
	 * Combom com os valores de área de avaliação e níveis de ensino acadêmico.
	 * 
	 * @param i
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getComboValores(IndicadorParametro i) throws DAOException{
		if(i.getParametro().getTipoParametro().isAreaAvaliacao())
			return toSelectItens(getGenericDao().findAll(AreaAvaliacao.class, "nome", "asc"), "nome", "nome");
		else if(i.getParametro().getTipoParametro().isNivel())
			return toSelectItens(getGenericDao().findAll(GrauAcademico.class, "nome", "asc"), "nome", "nome");
		else
			return toSelectItens(null, "nome", "nome");
	}
	
	/**
	 * Autocomplete com os valores de instituição de ensino.
	 * 
	 * @param valorAutocomplete
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public List<SelectItem> getAutocompleteValoresIes(String valorAutocomplete) throws ConfiguracaoAmbienteException, Exception{
		return toSelectItens(getDao(InstituicaoEnsinoDao.class).findByCodigoSiglaNomePais(valorAutocomplete.trim(),null), "id", "nmPessoa");
	}
	
	/**
	 * Autocomplete com os valores de programa.
	 * 
	 * @param valorAutocomplete
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public List<SelectItem> getAutocompleteValoresPrograma(String valorAutocomplete) throws ConfiguracaoAmbienteException, Exception{
		return toSelectItens(getDao(ProgramaDao.class).findCodigoNome(valorAutocomplete, true), "codigo", "descricao");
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
	
	/**
	 * Responsável por recuperar todos os parâmetros de indicadores.
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getParametrosIndicadores() throws DAOException{
		return toSelectItens(getGenericDao().findByField(ParametroInd.class, "ativo", true, "nome", "asc"), "id", "nome");
	}
	
	public Collection<SelectItem> getSituacoes() throws DAOException{
		List<SelectItem> itens = new ArrayList<SelectItem>();
			
		itens.add(new SelectItem(TipoSituacaoIndicador.PENDENTE_PUBLICACAO, "Pendente de Publicação"));
		itens.add(new SelectItem(TipoSituacaoIndicador.ESTORNADO, "Estornado"));
		itens.add(new SelectItem(TipoSituacaoIndicador.PUBLICADO, "Publicado"));
				
		return itens;		
	}
	
	public boolean isParametroEspecial(IndicadorParametro i){
		return isCombo(i) || isAutocompleteIes(i) || isAutocompletePrograma(i);
	}
	
	public boolean isAutocompleteIes(IndicadorParametro i){
		return i.getParametro().getTipoParametro().isIes();
	}
	
	public boolean isAutocompletePrograma(IndicadorParametro i){
		return i.getParametro().getTipoParametro().isPrograma();
	}
	
	public boolean isCombo(IndicadorParametro i){
		return i.getParametro().getTipoParametro().isAreaAvaliacao() 
			|| i.getParametro().getTipoParametro().isNivel();
	}
	
	public boolean isTexto(IndicadorParametro i){
		return i.getParametro().getTipoParametro().isTexto();
	}
	
	public String getMsgAjudaParametros(){
		return "Para os parâmetros Área de Avaliação, Instituição de Ensino, Nivel de Ensino e Programa " +
			"é permitido informar apenas um valor para que fique caracterizado como o valor padrão.";
	}
	
	public String getMsgAjudaImportarParametros(){
		return "Ao inserir uma URL no formato correto, o sistema identificará automaticamente o(s) parâmetro(s) e será(ão) adicionado(s) ao indicador.";
	}
	
	public boolean isCoordenador(){
		return getUsuarioLogado().coordenadorArea();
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

	public ParametroInd getParametro() {
		return parametro;
	}

	public void setParametro(ParametroInd parametro) {
		this.parametro = parametro;
	}

	public List<Indicador> getIndicadores() {
		return indicadores;
	}

	public void setIndicadores(List<Indicador> indicadores) {
		this.indicadores = indicadores;
	}
	
	public boolean isAceitarCoord() {
		return aceitarCoord;
	}

	public void setAceitarCoord(boolean aceitarCoord) {
		this.aceitarCoord = aceitarCoord;
	}

	public String getObs() {
		return obs;
	}

	public void setObs(String obs) {
		this.obs = obs;
	}

	public String getUrlImportar() {
		return urlImportar;
	}

	public void setUrlImportar(String urlImportar) {
		this.urlImportar = urlImportar;
	}

	public TipoSituacaoIndicador getTipoSituacao() {
		return tipoSituacao;
	}

	public void setTipoSituacao(TipoSituacaoIndicador tipoSituacao) {
		this.tipoSituacao = tipoSituacao;
	}
	
	
	
}