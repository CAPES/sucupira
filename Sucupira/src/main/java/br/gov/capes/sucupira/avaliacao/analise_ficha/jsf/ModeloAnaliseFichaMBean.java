package br.gov.capes.sucupira.avaliacao.analise_ficha.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.annotation.PostConstruct;
import javax.faces.event.BehaviorEvent;
import javax.faces.model.DataModel;
import javax.faces.model.ListDataModel;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.davi.DaviService;
import br.gov.capes.davi.modelo.ECategoriaAnalise;
import br.gov.capes.davi.modelo.ModeloAnalise;
import br.gov.capes.davi.modelo.ModeloTipoAnalise;
import br.gov.capes.davi.modelo.TipoAnalise;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dto.SentencaModeloDto;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dto.TagDto;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

@SucupiraScoped
public class ModeloAnaliseFichaMBean extends AbstractSucupiraMBean {
	
	private static final String TAG_TOOLTIP_INICIO = "<div class='tooltip'>";
	private static final String TAG_TOOLTIP_FIM = "<span class='tooltiptext'> %s <span class='close'></span></span></div>";
	
	private static final String TAG_MODELO_INICIO = "<START:%s>";
	private static final String TAG_MODELO_FIM = "<END>";
	
	private Pattern patternRegexSaida = Pattern.compile("<div class='tooltip'>(.*?)<span class='tooltiptext'>(.*?)<span class='close'></span></span></div>");
	
	@Inject
	private DaviService service;
	
	private List<SentencaModeloDto> modeloAsList;
	
	private DataModel<SentencaModeloDto> modeloList;
	
	private ModeloAnalise modelo;
	
	private long modeloTipoId;
	
	private Integer index;
	
	private String frase;
	
	private Map<String,List<TagDto>> palavrasPorCategoria;
	
	private Map<String,String> categoria;
	
	private List<String> categorias;
	
	private List<ModeloTipoAnalise> modelosTipo;
	
	private void inicializaDados() {
		modelo = new ModeloAnalise();
		modeloAsList = new ArrayList<SentencaModeloDto>();
		modeloList = new ListDataModel<SentencaModeloDto>();
		categorias = new ArrayList<String>();
		categoria = new HashMap<String, String>();
		
		setFrase(null);
		setIndex(null);
		palavrasPorCategoria = new HashMap<String,List<TagDto>>();
	}
	
	@PostConstruct
	public void init() throws NegocioException {
		inicializaDados();
		
		modelosTipo =  service.getModelosTipoAnalise(0, 0, null);
		List<ModeloAnalise> modelos = service.getModelosAnalise();
		List<TipoAnalise> tipos = service.getTiposAnalise();
		
		for (ModeloTipoAnalise modeloTipo : modelosTipo) {
			if (tipos.contains(modeloTipo.getTipoAnalise())) {				
				modeloTipo.setTipoAnalise(tipos.get(tipos.indexOf(modeloTipo.getTipoAnalise())));
			}
			
			if (modelos.contains(modeloTipo.getModeloAnalise())) {				
				modeloTipo.setModeloAnalise(modelos.get(modelos.indexOf(modeloTipo.getModeloAnalise())));
			}
		}
	}

	public void atualizaModeloSelecionado(BehaviorEvent event) {
		inicializaDados();
		
		for (ModeloTipoAnalise m : modelosTipo) {
			if (m.getId() == modeloTipoId) {				
				modelo = m.getModeloAnalise();
				if (m.getTipoAnalise().getCategoriaAnalise().equals(ECategoriaAnalise.NLP.toString())) {
					categorias = modelo.getTags();
				}
				break;
			}
		}
		
		if (modelo.getId() != 0) {
			processaModelo();
		}
	}
	
	private void processaModelo() {
		modeloAsList = new ArrayList<SentencaModeloDto>();
		String[] lines = modelo.getModelo().split("\\r?\\n");
		for (String str : lines) {
			if (!str.trim().isEmpty()) {
				String entrada = converteTextoEntrada(str,null);
				modeloAsList.add(new SentencaModeloDto(entrada,str));
			}
		}
		modeloList = new ListDataModel<SentencaModeloDto>(modeloAsList);
		
		if (categoria != null) {			
			for (String cat : categorias) {
				categoria.put(cat, "");
				palavrasPorCategoria.put(cat, new ArrayList<TagDto>());
			}
		}
	}
/*
 * Procedimentos utilizados na alteração completa do modelo que inclui adicionar, alterar e remover sentenças
 * 
 * 
	private boolean validaCadastro() {
		ListaMensagens erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(modelo.getNome(), "Nome do modelo", erros);
		
		if (modeloAsList.isEmpty()) {
			erros.addErro("Ao menos uma expressão deve ser adicionada no modelo.");
		}
		
		if (!erros.isEmpty()) {
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	public String cadastrar() throws NegocioException {
		
		if (!validaCadastro()) {
			return null;
		}
		
		StringBuilder sb = new StringBuilder();
		for (SentencaModeloDto sentenca : modeloAsList) {		
			sb.append(sentenca.getSentencaOriginal());
			sb.append("\n");
		}
		
		modelo.setModelo(sb.toString());
		
		ModeloAnaliseDTO dto = new ModeloAnaliseDTO();
		dto.setModelo(modelo.getModelo());
		dto.setNome(modelo.getNome());
		dto.setTipoModelo(modelo.getEtipoModelo());
		dto.setTags(modelo.getTags().toArray(new String[modelo.getTags().size()]));
		
		service.alteraModeloAnalise(modelo.getId(), dto);
		
		addMensagemInformacao("Modelo de análise salvo com sucesso!");
		
		return cancelar();
	}
	
	public String alteraFrase() {
		setIndex(modeloList.getRowIndex());
		setFrase(converteTextoSaida(modeloList.getRowData().getSentencaView(), null));
		
		String fraseAtual = modeloList.getRowData().getSentencaOriginal();
		palavrasPorCategoria = new HashMap<String, List<TagDto>>();
		converteTextoEntrada(fraseAtual, palavrasPorCategoria);
		categoria = new HashMap<String, String>();
		ObjectMapper mapper = new ObjectMapper();
		for (Entry<String, List<TagDto>> pares : palavrasPorCategoria.entrySet()) {			
			try {
				categoria.put(pares.getKey(), mapper.writeValueAsString(pares.getValue()));
			} catch (JsonProcessingException e) {
				e.printStackTrace();
			}
		}
		
		return null;
	}
	
	public String adicionaFrase() throws NegocioException {
		
		String texto = converteTextoSaida(getFrase(), palavrasPorCategoria);
		
		if (texto.trim().isEmpty()) {
			addMensagemErro("Expressão: É necessário informar uma expressão para compor o modelo.");
			return null;
		}
		
		String entrada = converteTextoEntrada(texto, null);
		SentencaModeloDto dto = new SentencaModeloDto(entrada, texto);
		if (getIndex() != null) {
			modeloAsList.set(getIndex(),dto);
		} else {
			modeloAsList.add(dto);
		}
		
		setFrase(null);
		setIndex(null);
		palavrasPorCategoria = new HashMap<String,List<TagDto>>();
		categoria = new HashMap<String,String>();
		
		return null;
	}
	
	public String removeFrase() {
		modeloAsList.remove(modeloList.getRowIndex());
		setFrase(null);
		setIndex(null);
		palavrasPorCategoria = new HashMap<String,List<TagDto>>();
		
		return null;
	}
*/
	
	public String adicionaFrase() throws NegocioException {
		
		String texto = converteTextoSaida(getFrase(), palavrasPorCategoria);
		
		if (texto.trim().isEmpty()) {
			addMensagemErro("Sentença: É necessário informar uma expressão para compor o modelo.");
			return null;
		}
		
		if (modelo == null || modelo.getId() == 0) {
			addMensagemErro("Modelo de treinamento: É necessário selecionar o modelo antes de adicionar uma sentença.");
			return null;
		}
		
		modelo = service.adicionaSentencaModeloAnalise(modelo.getId(), Arrays.asList(texto));
		for (ModeloTipoAnalise m : modelosTipo) {
			if (m.getModeloAnalise().getId() == modelo.getId()) {				
				m.setModeloAnalise(modelo);
			}
		}
		
		processaModelo();
		addMensagemInformacao("Sentença adicionada ao modelo com sucesso.");
		
		setFrase(null);
		setIndex(null);
		palavrasPorCategoria = new HashMap<String,List<TagDto>>();
		categoria = new HashMap<String,String>();
		
		return null;
	}

	public String cancelaFrase() {
		setFrase(null);
		setIndex(null);
		palavrasPorCategoria = new HashMap<String,List<TagDto>>();
		return null;
	}
	
	public void addTag() {
		String categoria = getParameter("categoria");
		String palavra = getParameter("palavra");
		
		if (!palavrasPorCategoria.containsKey(categoria))
			palavrasPorCategoria.put(categoria, new ArrayList<TagDto>());
			
		palavrasPorCategoria.get(categoria).add(new TagDto(palavra.trim()));
	}
	
	public void deleteTag() {
		String categoria = getParameter("categoria");
		String palavra = getParameter("palavra");
		
		if (palavrasPorCategoria.containsKey(categoria))
			palavrasPorCategoria.get(categoria).remove(new TagDto(palavra.trim()));
	}
	
	private String converteTextoEntrada(String frase, Map<String,List<TagDto>> palavras) {
		String texto = frase;
		
		for (String categoria : categorias) {			
			String tag = String.format(TAG_MODELO_INICIO,categoria);
			
			if (palavras != null && !palavras.containsKey(categoria)) {
				palavras.put(categoria, new ArrayList<TagDto>());
			}
			
			while (texto.contains(tag)) {
				
				int inicio = texto.indexOf(tag);
				int fim = texto.indexOf(TAG_MODELO_FIM, inicio);

				String str = texto.substring(inicio+tag.length(), fim).trim();
				
				if (palavras != null) {					
					palavras.get(categoria).add(new TagDto(str));
				}
				
				StringBuilder sb = new StringBuilder(texto);
				String tagToolTipFim = String.format(TAG_TOOLTIP_FIM, categoria);
				sb.replace(fim, fim+TAG_MODELO_FIM.length(), tagToolTipFim);
				sb.replace(inicio, inicio+tag.length(), TAG_TOOLTIP_INICIO);
				
				texto = sb.toString();
			}
		}
		
		return texto;
	}
	
	private String converteTextoSaida(String entrada, Map<String,List<TagDto>> palavras) {
		
		String texto = entrada;
		StringBuffer entradaSB = new StringBuffer();
		Matcher matcher = patternRegexSaida.matcher(entrada);
		while (matcher.find()) {
			matcher.appendReplacement(entradaSB, "$1");
		}
		matcher.appendTail(entradaSB);
		
		if (!entradaSB.toString().trim().isEmpty())
			texto = entradaSB.toString();
			
		
		for (String categoria : categorias) {			
			String tag = String.format(TAG_MODELO_INICIO,categoria);
			
			if (palavras != null && palavras.containsKey(categoria)) {				
				for (TagDto word : palavras.get(categoria)) {
					
					int offset = 0;
					while (texto.toUpperCase().indexOf(word.getValue().toUpperCase(), offset) > -1) {
						
						int inicio = texto.toUpperCase().indexOf(word.getValue().toUpperCase(), offset);
						int fim = inicio + word.getValue().length();
						
						if (texto.toUpperCase().indexOf(tag.toUpperCase()) > -1 || texto.toUpperCase().indexOf(TAG_MODELO_FIM.toUpperCase()) > -1) {						
							boolean existeTag = verificaOutraTag(texto, tag, TAG_MODELO_FIM, inicio, fim);
							
							if (existeTag) {
								offset = fim;
								continue;
							}
						}
						
						StringBuilder sb = new StringBuilder(texto);
						String str = tag + word.getValue() + TAG_MODELO_FIM;
						sb.replace(inicio, fim, str);
						
						texto = sb.toString();
						
						offset = inicio + str.length();
					}
				}
			}
			
		}
		
		return texto;
	}

	private boolean verificaOutraTag(String texto, String tagInicio, String tagFim, int inicio, int fim) {
		boolean existeTagInicio = texto.substring(0, inicio).matches("(<START:)\\w*(>)");
		boolean existeTagFim = texto.substring(fim).matches("(<END>)");
		/*
		boolean existeTag = false;
		int i = inicio, k = fim;
		while (i > 0 && k < texto.length()) {
			if (i-tagInicio.length() >= 0 
					&& texto.substring(i-tagInicio.length(),i).equalsIgnoreCase(tagInicio)) {
				existeTag = true;
				break;
			}
			if (k+tagFim.length() <= texto.length() 
					&& texto.substring(k, k+tagFim.length()).equalsIgnoreCase(tagFim)) {
				existeTag = true;
				break;
			}
			
			if (i > 0) {
				i--;
			}
			if (k < texto.length()) {
				k++;
			}
		}
		return existeTag;
		*/
		return existeTagInicio || existeTagFim;
	}

	public Map<String, String> getCategoria() {
		return categoria;
	}

	public void setCategoria(Map<String, String> categoria) {
		this.categoria = categoria;
	}

	public Integer getIndex() {
		return index;
	}

	public void setIndex(Integer index) {
		this.index = index;
	}

	public String getFrase() {
		return frase;
	}

	public void setFrase(String frase) {
		this.frase = frase;
	}
	
	public DataModel<SentencaModeloDto> getModeloList() {
		return modeloList;
	}

	public void setModeloList(DataModel<SentencaModeloDto> modeloList) {
		this.modeloList = modeloList;
	}

	public ModeloAnalise getModelo() {
		return modelo;
	}

	public void setModelo(ModeloAnalise modelo) {
		this.modelo = modelo;
	}

	public List<String> getCategorias() {
		return categorias;
	}

	public void setCategorias(List<String> categorias) {
		this.categorias = categorias;
	}

	public List<ModeloTipoAnalise> getModelosTipo() {
		return modelosTipo;
	}

	public void setModelosTipo(List<ModeloTipoAnalise> modelosTipo) {
		this.modelosTipo = modelosTipo;
	}

	public long getModeloTipoId() {
		return modeloTipoId;
	}

	public void setModeloTipoId(long modeloTipoId) {
		this.modeloTipoId = modeloTipoId;
	}
	
}
