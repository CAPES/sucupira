package br.gov.capes.sucupira.avaliacao.analise_ficha.helper;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.persistence.Lob;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.davi.dto.GrupoTextoProcessado;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dto.ProcessamentoTexto;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreencItemQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQualidade;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQuesito;

public class AnaliseFichaHelper {

	public static Map<String, Object> limpaCampo(Object objectBD, String key) throws Exception {
		Map<String, Object> map = new HashMap<String, Object>();
		
		Class clazz = objectBD.getClass();
		Field[] fields = clazz.getDeclaredFields();
		for (Field field : fields) {
			field.setAccessible(true);

			String path = field.getName();
			if ( !key.isEmpty() ) {
				path = key + "." + field.getName();
			}  
			  
	        Class<?> fieldType = field.getType();
			if ( !Modifier.isStatic(field.getModifiers()) ) {
				if ( fieldType.equals(List.class) ) {
					List list = (List) field.get(objectBD);
					List<Map> listMapTmp = new ArrayList<>();
					if ( list != null ) {
						for (Object tmp : list) {
							Map maplob = limpaCampo(tmp, field.getName());
							if ( !maplob.isEmpty() ) {
								listMapTmp.add(maplob);
							}
						}
						
						if ( !listMapTmp.isEmpty() ) {
							map.put(path, listMapTmp);
						}
					}
				}

				if ( fieldType.equals(String.class) && field.isAnnotationPresent(Lob.class)) {
					map.put(path, field.get(objectBD));
				}
				
				if ( PersistDB.class.isAssignableFrom(fieldType) && field.get(objectBD) != null) {
					if (path.split("\\.").length < 2) {					
						map.putAll(limpaCampo(field.get(objectBD), path));
					}
				}
			}
		}
		
		return map;
	}
	
	public static GrupoTextoProcessado getInconscistenciaFicha(final AbstractFichaAvaliacao ficha, final LinkedHashMap<String,Object> processamento) throws Exception {
		if (processamento == null || ficha == null)
			throw new IllegalArgumentException("A ficha de avaliação e os dados da análise são obrigatórios.");
		
		if (ficha.getPreenchimentoFicha() == null)
			throw new IllegalArgumentException("O preenchimento da ficha de avaliação deve está preenchido.");

		GrupoTextoProcessado grupo = getInconscistencia(ficha, ficha.getPreenchimentoFicha(), "", processamento);
		
		return grupo;
	}
	
	private static GrupoTextoProcessado getInconscistencia(final AbstractFichaAvaliacao ficha, final Object data, final String parent, final LinkedHashMap<String,Object> processamento) throws Exception {
		
		if (processamento == null || ficha == null || data == null)
			return null;
		
		int ocorrenciasGerais = 0;
		LinkedHashMap<String,Object> novoProcessamento = new LinkedHashMap<String,Object>();
		for (Entry<String,Object> par : processamento.entrySet()) {
			
			String[] keys = par.getKey().split("\\.");
			String key = keys[0];
			if (parent != null && !parent.trim().equals("")) {
				key = par.getKey().replace(parent+".","");
			}
				
			Field field = data.getClass().getDeclaredField(key);
			field.setAccessible(true);
			if (field.getType().equals(String.class)) {
				String content = (String) field.get(data);
				if (content != null) {							
					
					ObjectMapper mapper = new ObjectMapper();
					mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
					JavaType type = mapper.getTypeFactory().constructParametricType(List.class, ProcessamentoTexto.class);
					
					String temp = mapper.writeValueAsString(par.getValue());
					List<ProcessamentoTexto> processados = mapper.readValue(temp, type);
					if (processados != null) {
						ordenaERemoveSobreposicoesProcessamento(processados);
						Iterator<ProcessamentoTexto> it = processados.iterator();
						while(it.hasNext()) {
							ProcessamentoTexto processado = it.next();
							if (!AnaliseFichaHelper.isExisteInconsistenciaFicha(ficha, content, par.getKey(), processado)) {
								it.remove();								
							}
						}
						
						ocorrenciasGerais += processados.size();
						novoProcessamento.put(par.getKey(), processados);
					}
					
				}
			} else if (field.getType().equals(List.class)) {
				
				List list = (List) field.get(data);
				LinkedHashMap<String,Object> processados = (LinkedHashMap<String, Object>) par.getValue();
				LinkedHashMap<String, Object> novo = new LinkedHashMap<>();
				for (int i = 0; i < list.size(); i++) {
					Object obj = list.get(i);
					LinkedHashMap<String,Object> processado = (LinkedHashMap<String, Object>) processados.get(String.valueOf(i));
					GrupoTextoProcessado grupo = getInconscistencia(ficha,obj,field.getName(),processado);
					ocorrenciasGerais += grupo.getCount();
					novo.put(String.valueOf(i), grupo.getProcessado());
				}
				novoProcessamento.put(par.getKey(), novo);
			} else if (PersistDB.class.isAssignableFrom(field.getType())) {
				
				Object obj = field.get(data);
				LinkedHashMap<String,Object> processados = new LinkedHashMap<>();
				processados.put(par.getKey(), par.getValue());
				GrupoTextoProcessado grupo = getInconscistencia(ficha,obj,key,processados);
				ocorrenciasGerais += grupo.getCount();
				novoProcessamento.put(par.getKey(), grupo.getProcessado().get(par.getKey()));
			}
		}
		
		GrupoTextoProcessado grupo = new GrupoTextoProcessado();
		grupo.setCount(ocorrenciasGerais);
		grupo.setProcessado(novoProcessamento);
		return grupo;
	}
	
	public static FichaAvaliacaoPreenchida aplicaAnaliseFicha(final AbstractFichaAvaliacao ficha, LinkedHashMap<String,Object> processamento, AnaliseFichaRetorno retorno) throws Exception {
		if (processamento == null || ficha == null)
			throw new IllegalArgumentException("A ficha de avaliação e os dados da análise são obrigatórios.");
		
		if (ficha.getPreenchimentoFicha() == null)
			throw new IllegalArgumentException("O preenchimento da ficha de avaliação deve está preenchido.");

		FichaAvaliacaoPreenchida preenchimento = CloneUtil.cloneCloneable(ficha.getPreenchimentoFicha());
		Map<String,Object> novoProcessamento = AnaliseFichaHelper.reconstroiProcessamento(processamento, "");
		montaRetorno(ficha, novoProcessamento, preenchimento, "", retorno);
		
		return preenchimento;
	}
	
	private static <T> void montaRetorno(final AbstractFichaAvaliacao ficha, Map<String,Object> processamento, T objeto, String key, AnaliseFichaRetorno retorno) throws Exception {
		
		if (processamento == null || objeto == null)
			return;
		
		Class clazz = objeto.getClass();
		Field[] fields = clazz.getDeclaredFields();
		
		for (Field field : fields) {
			String path = field.getName();
			if ( !key.isEmpty() ) {
				path = key + "." + field.getName();
			}
			Class<?> fieldType = field.getType();
			if ( !Modifier.isStatic(field.getModifiers())) {
				field.setAccessible(true);
				
				if ( fieldType.equals(List.class) ) {
					List list = (List) field.get(objeto);
					
					if ( list != null) {
						
						int i = 0;
						for (Object tmp : list) {
							montaRetorno(ficha,processamento, tmp, path+"."+(i++)+"."+field.getName(), retorno);
						}
					}
				}
				
				if (fieldType.equals(String.class) && field.isAnnotationPresent(Lob.class)){
					String conteudo = null;
					try {
						conteudo = (String) field.get(objeto);
					} catch (Exception e) {
						e.printStackTrace();
					}
					
					if (conteudo != null && processamento.containsKey(path) ) {							
						
						ObjectMapper mapper = new ObjectMapper();
						mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
						JavaType type = mapper.getTypeFactory().constructParametricType(List.class, ProcessamentoTexto.class);
						
						String temp = mapper.writeValueAsString(processamento.get(path));
						List<ProcessamentoTexto> processados = mapper.readValue(temp, type);
						if (processados != null) {
							ordenaERemoveSobreposicoesProcessamento(processados);
							
							String conteudoAlterado = retorno.processaTextoRetorno(ficha, path, conteudo, processados);
							try {
								field.set(objeto, conteudoAlterado);
							} catch (Exception e) {
								e.printStackTrace();
							}
						}
						
					}
				}
				
				if (PersistDB.class.isAssignableFrom(fieldType) && field.get(objeto) != null) {
					if (path.split("\\.").length < 2) {	
						montaRetorno(ficha,processamento, field.get(objeto), path, retorno);
					}
				}
			}
		}
		
	}

	private static void ordenaERemoveSobreposicoesProcessamento(List<ProcessamentoTexto> processados) {
	
		Collections.sort(processados, new Comparator<ProcessamentoTexto>() {

			@Override
			public int compare(ProcessamentoTexto o1, ProcessamentoTexto o2) {
				return o1.getInicio() - o2.getInicio();
			}
		});
		
		for (int i = 0; i < processados.size(); i++) {
			ProcessamentoTexto current = processados.get(i);
		    for (int j = i + 1; j < processados.size(); j++) {
		    	ProcessamentoTexto other = processados.get(j);
		        if (current.getFim() > other.getInicio() && other.getFim() > current.getInicio()) {
		            // Existindo sobreposição, remove a menor sentença entre elas
		            int currentLength = current.getFim() - current.getInicio();
		            int otherLength = other.getFim() - other.getInicio();
		            if (currentLength > otherLength) {
		            	processados.remove(j);
		                j--;
		            } else {
		            	processados.remove(i);
		                i--;
		                break;
		            }
		        }
		    }
		}
	}
	
	public static boolean isExisteInconsistenciaFicha(AbstractFichaAvaliacao ficha, String conteudo, String key, ProcessamentoTexto processado) {
		
		if (conteudo.length() < processado.getInicio() || conteudo.length() < processado.getFim())
			return false;
		
		String texto = conteudo.substring(processado.getInicio(), processado.getFim());
		if ((processado.getMensagem().equalsIgnoreCase("ies") && ficha.getInstituicaoEnsino().toUpperCase().contains(texto.toUpperCase()))
				|| (processado.getMensagem().equalsIgnoreCase("ppg") && ficha.getNomePrograma().toUpperCase().contains(texto.toUpperCase()))) {
			return false;
		} else if (processado.getMensagem().equalsIgnoreCase("conceitoNota")) {
			Map<String,List<String>> mapaConceitos = AnaliseFichaHelper.montaMapaConceitos(ficha);
			if (mapaConceitos.containsKey(key)) {
				String termoBusca = StringUtil.geraStringComSeparador(mapaConceitos.get(key), "|");
				Pattern pattern = Pattern.compile("\\b("+termoBusca.toUpperCase()+")\\b");
				Matcher matcher = pattern.matcher(texto.toUpperCase());
				
				if (matcher.find()) {
					return false;						
				}
			}
		}
		
		return true;
	}
	
	private static <T> void montaRetornoTransformado(Map<String, Object> processamento, T objeto, String key, AnaliseFichaRetorno retorno) throws Exception {
		
		if (processamento == null)
			return;
		
		Class clazz = objeto.getClass();
		Field[] fields = clazz.getDeclaredFields();
		
		for (Field field : fields) {
			String path = field.getName();
			if ( !key.isEmpty() ) {
				path = key + "." + field.getName();
			}
			Class<?> fieldType = field.getType();
			if ( !Modifier.isStatic(field.getModifiers())) {
				field.setAccessible(true);
				
				if ( fieldType.equals(List.class) ) {
					List list = (List) field.get(objeto);
					
					if ( list != null) {
						int i = 0;
						for (Object tmp : list) {
							montaRetornoTransformado(processamento, tmp, path+"."+i+"."+field.getName(), retorno);
							i++;
						}
					}
				}
				
				if (fieldType.equals(String.class) && field.isAnnotationPresent(Lob.class)){
					String conteudo = null;
					try {
						conteudo = (String) field.get(objeto);
					} catch (Exception e) {
						e.printStackTrace();
					}
					
					if (conteudo != null && processamento.containsKey(path) ) {							
						
						ObjectMapper mapper = new ObjectMapper();
						mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
						JavaType type = mapper.getTypeFactory().constructParametricType(List.class, ProcessamentoTexto.class);
						
						String temp = mapper.writeValueAsString(processamento.get(path));
						List<ProcessamentoTexto> processados = mapper.readValue(temp, type);
						if (processados != null) {
							String conteudoAlterado = retorno.processaTextoRetorno(null, path, conteudo, processados);
							try {
								field.set(objeto, conteudoAlterado);
							} catch (Exception e) {
								e.printStackTrace();
							}
						}
						
					}
				}
				
				if (PersistDB.class.isAssignableFrom(fieldType) && field.get(objeto) != null) {
					if (path.split("\\.").length < 2) {	
						montaRetornoTransformado(processamento, field.get(objeto), path, retorno);
					}
				}
			}
		}
		
	}
	
	private static Map<String, Object> reconstroiProcessamento(LinkedHashMap<String,Object> processamento, String path){
		Map<String, Object> mapa = new LinkedHashMap<String, Object>();
		
		for (Entry<String,Object> pares : processamento.entrySet()) {
			String pathTmp = path != null && !path.isEmpty() ? path+"."+pares.getKey() : pares.getKey();
			if (pares.getValue() == null || pares.getValue() instanceof List) {
				mapa.put(pathTmp, pares.getValue());
			} else {
				LinkedHashMap<String, Object> processamentoTmp = (LinkedHashMap<String, Object>) pares.getValue();
				for (Entry<String,Object> internos :  processamentoTmp.entrySet()) {
					mapa.putAll(reconstroiProcessamento((LinkedHashMap<String, Object>)internos.getValue(), pathTmp+"."+internos.getKey()));
				}
			}
		}
		
		return mapa;
	}

	public static Map<String, List<String>> montaMapaConceitos(AbstractFichaAvaliacao ficha) {
		Map<String, List<String>> mapaConceitos = new HashMap<String, List<String>>();
		
		mapaConceitos.put("conceitoNota",new ArrayList<String>());
		mapaConceitos.put("justificativaCtc", new ArrayList<String>());
		mapaConceitos.put("reconsideracao.justificativa", new ArrayList<String>());
		mapaConceitos.put("reconsideracao.justificativaCtc", new ArrayList<String>());
		
		if (ValidatorUtil.isEmpty(ficha.getPreenchimentoFicha()))
			return mapaConceitos;
		
		if (ficha.getPreenchimentoFicha().getNota() > 0) {
			mapaConceitos.get("conceitoNota").add(String.valueOf(ficha.getPreenchimentoFicha().getNota()));			
		}
		if (ficha.getPreenchimentoFicha().getNotaCtc() > 0) {			
			mapaConceitos.get("justificativaCtc").add(String.valueOf(ficha.getPreenchimentoFicha().getNotaCtc()));
		}
		if (ficha.getPreenchimentoFicha().getNotaDoutorado() > 0) {
			mapaConceitos.get("conceitoNota").add(String.valueOf(ficha.getPreenchimentoFicha().getNotaDoutorado()));
		}
		if (ficha.getPreenchimentoFicha().getNotaDoutoradoCtc() > 0) {			
			mapaConceitos.get("justificativaCtc").add(String.valueOf(ficha.getPreenchimentoFicha().getNotaDoutoradoCtc()));
		}
		if (ficha.getPreenchimentoFicha().getConceitoQualidade() != null) {			
			mapaConceitos.put("qualidadeDados", Arrays.asList(String.valueOf(ficha.getPreenchimentoFicha().getConceitoQualidade().getNome())));
		}
		
		if (ValidatorUtil.isNotEmpty(ficha.getPreenchimentoFicha().getPreenchimentoQualidade())) {			
			for (int i = 0; i < ficha.getPreenchimentoFicha().getPreenchimentoQualidade().size(); i++) {
				FichaPreenchidaQualidade quesito = ficha.getPreenchimentoFicha().getPreenchimentoQualidade().get(i);
				if (quesito.getConceitoComissao() != null) {		
					
					String key = "preenchimentoQualidade."+i+".preenchimentoQualidade.apreciacao";
					
					mapaConceitos.put(key, new ArrayList<String>());
					mapaConceitos.get(key).add(String.valueOf(quesito.getConceitoComissao().getNome()));
				}
				if (quesito.getConceitoReconsideracao() != null) {
					
					String key = "preenchimentoQualidade."+i+".preenchimentoQualidade.apreciacaoReconsideracao";
					
					mapaConceitos.put(key, new ArrayList<String>());
					mapaConceitos.get(key).add(String.valueOf(quesito.getConceitoReconsideracao().getNome()));
				}
			}
		}
		
		if (ValidatorUtil.isNotEmpty(ficha.getPreenchimentoFicha().getPreenchimentoQuesitos())) {			
			for (int i = 0; i < ficha.getPreenchimentoFicha().getPreenchimentoQuesitos().size(); i++) {
				FichaPreenchidaQuesito quesito = ficha.getPreenchimentoFicha().getPreenchimentoQuesitos().get(i);
				if (quesito.getConceitoComissao() != null) {		
					
					String key = "preenchimentoQuesitos."+i+".preenchimentoQuesitos.apreciacao";
					
					mapaConceitos.put(key, new ArrayList<String>());
					mapaConceitos.get(key).add(String.valueOf(quesito.getConceitoComissao().getNome()));
					mapaConceitos.get("conceitoNota").add(String.valueOf(quesito.getConceitoComissao().getNome()));
					for (FichaPreencItemQuesito item : quesito.getPreenchimentoItens()) {
						if (item.getAvaliacao() != null) {						
							mapaConceitos.get(key).add(String.valueOf(item.getAvaliacao().getNome()));
						}
					}
				}
				if (quesito.getConceitoReconsideracao() != null) {
					
					String key = "preenchimentoQuesitos."+i+".preenchimentoQuesitos.apreciacaoReconsideracao";
					
					mapaConceitos.put(key, new ArrayList<String>());
					mapaConceitos.get(key).add(String.valueOf(quesito.getConceitoReconsideracao().getNome()));
					mapaConceitos.get("reconsideracao.justificativa").add(String.valueOf(quesito.getConceitoReconsideracao().getNome()));
					for (FichaPreencItemQuesito item : quesito.getPreenchimentoItens()) {
						if (item.getAvaliacaoReconsideracao() != null) {						
							mapaConceitos.get(key).add(String.valueOf(item.getAvaliacaoReconsideracao().getNome()));
						}
					}
				}
			}
		}
		
		if (ValidatorUtil.isNotEmpty(ficha.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia())) {			
			for (int i = 0; i < ficha.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia().size(); i++) {
				FichaPreenchidaQuesito quesito = ficha.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia().get(i);
				if (quesito.getConceitoComissao() != null) {		
					
					String key = "preenchimentoQuesitosExcelencia."+i+".preenchimentoQuesitosExcelencia.apreciacao";
					
					mapaConceitos.put(key, new ArrayList<String>());
					mapaConceitos.get(key).add(String.valueOf(quesito.getConceitoComissao().getNome()));
					for (FichaPreencItemQuesito item : quesito.getPreenchimentoItens()) {
						if (item.getAvaliacao() != null) {						
							mapaConceitos.get(key).add(String.valueOf(item.getAvaliacao().getNome()));
						}
					}
				}
				if (quesito.getConceitoReconsideracao() != null) {
					
					String key = "preenchimentoQuesitosExcelencia."+i+".preenchimentoQuesitosExcelencia.apreciacaoReconsideracao";
					
					mapaConceitos.put(key, new ArrayList<String>());
					mapaConceitos.get(key).add(String.valueOf(quesito.getConceitoReconsideracao().getNome()));
					for (FichaPreencItemQuesito item : quesito.getPreenchimentoItens()) {
						if (item.getAvaliacaoReconsideracao() != null) {						
							mapaConceitos.get(key).add(String.valueOf(item.getAvaliacaoReconsideracao().getNome()));
						}
					}
				}
			}
		}
		
		if (ficha.getPreenchimentoFicha().getReconsideracao() != null) {
			
			if (ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestrado() > 0) {
				mapaConceitos.get("reconsideracao.justificativa").add(String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestrado()));
			}
			if (ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc() > 0) {				
				mapaConceitos.get("reconsideracao.justificativaCtc").add(String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc()));
			}
			if (ficha.getPreenchimentoFicha().getReconsideracao().getNotaDoutorado() > 0) {
				mapaConceitos.get("reconsideracao.justificativa").add(String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaDoutorado()));
			}
			if (ficha.getPreenchimentoFicha().getReconsideracao().getNotaDoutoradoCtc() > 0) {				
				mapaConceitos.get("reconsideracao.justificativaCtc").add(String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaDoutoradoCtc()));
			}
			
			if (ficha.getPreenchimentoFicha().getReconsideracao().getConceitoQualidade() != null) {
				mapaConceitos.put("reconsideracao.qualidadeDados", Arrays.asList(String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getConceitoQualidade().getNome())));
			}
		}
		
		return mapaConceitos;
	}
	
	public static int[] findSentence(String text, int wordIndex) {
        // Create a BreakIterator for sentence boundary detection
        BreakIterator sentenceIterator = BreakIterator.getSentenceInstance(new Locale("pt", "BR"));

        // Set the input text
        sentenceIterator.setText(text);

        // Loop through each sentence
        int sentenceStart = sentenceIterator.first();
        for (int sentenceEnd = sentenceIterator.next(); sentenceEnd != BreakIterator.DONE; sentenceStart = sentenceEnd, sentenceEnd = sentenceIterator.next()) {

            if (sentenceStart <= wordIndex && sentenceEnd >= wordIndex) {
            	return new int[] {sentenceStart,sentenceEnd};
            }
        }

        // If the word is not found in any sentence, return null
        return null;
    }

}
