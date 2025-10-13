package br.gov.capes.davi;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.UriBuilder;

import org.apache.commons.io.IOUtils;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.jboss.resteasy.client.jaxrs.ResteasyClient;
import org.jboss.resteasy.client.jaxrs.ResteasyClientBuilder;
import org.jboss.resteasy.client.jaxrs.ResteasyWebTarget;
import org.jboss.resteasy.client.jaxrs.engines.ApacheHttpClient4Engine;
import org.jboss.resteasy.client.jaxrs.internal.ClientInvocation;
import org.jboss.resteasy.plugins.providers.jackson.CustomResteasyJacksonJsonProvider;
import org.jboss.resteasy.plugins.providers.jackson.CustomResteasyJacksonXmlProvider;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataOutput;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.UsuarioMBean;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.helper.AutorizacaoHelper;
import br.gov.capes.davi.dto.ModeloAnaliseDTO;
import br.gov.capes.davi.dto.ModeloTipoAnaliseDTO;
import br.gov.capes.davi.dto.SolicitacaoAnaliseArquivoDto;
import br.gov.capes.davi.dto.SolicitacaoAnaliseFichaDTO;
import br.gov.capes.davi.dto.SolicitacaoNovaPerguntaDTO;
import br.gov.capes.davi.modelo.BaseConhecimento;
import br.gov.capes.davi.modelo.BaseConhecimentoDocumento;
import br.gov.capes.davi.modelo.BaseConhecimentoModeloTipoAnalise;
import br.gov.capes.davi.modelo.ModeloAnalise;
import br.gov.capes.davi.modelo.ModeloDaviAnalisador;
import br.gov.capes.davi.modelo.ModeloTipoAnalise;
import br.gov.capes.davi.modelo.TipoAnalise;
import br.gov.capes.davi.service.AnalisadorServico;

public class DaviService implements Serializable {

	private static final Logger LOG = LoggerFactory.getLogger(DaviService.class);
	
	@Inject
	private UsuarioMBean usuarioMBean;
	
	@Inject
	private AutorizacaoHelper authHelper;
	
	private AnalisadorServico proxy;
	
	private ObjectMapper mapper;
	
	private String accessToken;
	
	private static ResteasyClient client;
	
	static {		
		PoolingHttpClientConnectionManager cm = new PoolingHttpClientConnectionManager();
		cm.setMaxTotal(20);
		cm.setDefaultMaxPerRoute(2);
		
		final RequestConfig config = RequestConfig.custom()
	        .setConnectTimeout(5*60*1000)
	        .setConnectionRequestTimeout(5*60*1000)
	        .setSocketTimeout(5*60*1000)
	        .build();
		
		CloseableHttpClient httpClient = HttpClients.custom()
			.setConnectionManager(cm)
			.setDefaultRequestConfig(config)
			.build();
		
		ApacheHttpClient4Engine engine = new ApacheHttpClient4Engine(httpClient) {
			@Override
			protected void loadHttpMethod(ClientInvocation request, HttpRequestBase httpMethod) throws Exception {
				httpMethod.setConfig(config);
				super.loadHttpMethod(request, httpMethod);
			}
		};

		client = new ResteasyClientBuilder()
			.httpEngine(engine)
			.register(CustomResteasyJacksonJsonProvider.class)
			.register(CustomResteasyJacksonXmlProvider.class)
			.build();
	}
	
	public DaviService() throws Exception {
		String urlDAVi = ParametroHelper.getInstance().getParametro(ParametrosGerais.ENDERECO_SERVICO_DAVI);

		ResteasyWebTarget target = client.target(UriBuilder.fromPath(urlDAVi));
		proxy = target.proxy(AnalisadorServico.class);
		
		mapper = new ObjectMapper();
		DateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS");
		mapper.setDateFormat(df);
		mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
		mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
	}
	
	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}
	
	private <T extends ModeloDaviAnalisador> List<T> converteLista(List<Map<String, Object>> map, Class<T> classe) throws NegocioException {
		try {
			JavaType type = mapper.getTypeFactory().constructParametricType(List.class, classe);
			return mapper.convertValue(map, type);
		} catch (IllegalArgumentException e) {
			throw new NegocioException("Erro ao recuperar dados do serviço.", e);
		}
	}
	
	private <T extends ModeloDaviAnalisador> T converteObjeto(Map<String, Object> map, Class<T> classe) throws NegocioException {
		if (map == null)
			return null;
		
		try {
			JavaType type = mapper.getTypeFactory().constructType(classe);
			return mapper.convertValue(map, type);
		} catch (IllegalArgumentException e) {
			throw new NegocioException("Erro ao recuperar dados do serviço.", e);
		}
	}
	
	private String getTokenUsuario() throws NegocioException {
		String token = accessToken != null ? accessToken : authHelper.getAccessToken(usuarioMBean.getCurrentSession());
		return "Bearer" + " " + token;
	}
	
	private void addQueryParamEquals(StringBuilder query, String key, String param) {
		
		if (key == null || param == null)
			return;
		
		if (query == null)
			query = new StringBuilder();
		
		if (!query.toString().trim().isEmpty()) {
			query.append(" AND ");
		}
		query.append(key+" : "+param);
	}
	
	public List<BaseConhecimento> getAllBaseConhecimento() throws NegocioException{
		
		try {
			List<Map<String, Object>> list = proxy.getAllBaseConhecimento(getTokenUsuario());
			return converteLista(list,BaseConhecimento.class);
		} catch (Exception e) {
			LOG.error("Erro ao acessar o serviço do DAVi-Analisador", e);
			throw new NegocioException("Ocorreu um erro ao recuperar as base de conhecimento no serviço do DAVi-Analisador.");
		}
	}

	public List<BaseConhecimentoDocumento> getArquivosBaseConhecimento(long baseConhecimentoId) throws NegocioException{
		
		try {
			List<Map<String, Object>> list = proxy.getArquivosBaseConhecimento(baseConhecimentoId, getTokenUsuario());
			return converteLista(list,BaseConhecimentoDocumento.class);
		} catch (Exception e) {
			LOG.error("Erro ao acessar o serviço do DAVi-Analisador", e);
			throw new NegocioException("Ocorreu um erro ao recuperar os arquivos da base de conhecimento no serviço do DAVi-Analisador.");
		}
	}
	
	public InputStream getDadosArquivos(long baseConhecimentoId, long documentoId) throws NegocioException {
		try {
			return proxy.downloadArquivosBaseConhecimento(baseConhecimentoId, documentoId, getTokenUsuario());
		} catch (Exception e) {
			LOG.error("Erro ao acessar o serviço do DAVi-Analisador", e);
			throw new NegocioException("Ocorreu um erro ao recuperar o conteúdo do arquivo da base de conhecimento no serviço do DAVi-Analisador.");
		}
	}
	
	public void addArquivosBaseConhecimento(long baseConhecimentoId, long tipoDocumentoId, File file) throws NegocioException{
		MultipartFormDataOutput output = new MultipartFormDataOutput();
		output.addFormData("arquivo", file, MediaType.APPLICATION_OCTET_STREAM_TYPE, file.getName());
		proxy.addArquivosBaseConhecimento(baseConhecimentoId, tipoDocumentoId,output,getTokenUsuario());
	}
	
	public void deleteArquivosBaseConhecimento(long baseConhecimentoId, long documentoId) throws NegocioException{
		proxy.deleteArquivosBaseConhecimento(baseConhecimentoId, documentoId,getTokenUsuario());
	}
	
	public BaseConhecimentoModeloTipoAnalise getBaseConhecimentoModeloTipoAnalise(long modeloAnalise, long tipoAnalise) throws NegocioException {
		try {
			Map<String, Object> map = proxy.getBaseConhecimentoModeloTipoAnalise(modeloAnalise, tipoAnalise, getTokenUsuario());
			return converteObjeto(map,BaseConhecimentoModeloTipoAnalise.class);
		} catch (Exception e) {
			LOG.error("Erro ao acessar o serviço do DAVi-Analisador", e);
			throw new NegocioException("Ocorreu um erro ao recuperar a base de conhecimento associada ao modelo de análise no serviço do DAVi-Analisador.");
		}
	}
	
	public void vinculaBaseConhecimento(long modeloAnalise, long tipoAnalise, long baseConhecimento) throws NegocioException {
		proxy.vinculaBaseConhecimentoModeloTipoAnalise(baseConhecimento, modeloAnalise, tipoAnalise, getTokenUsuario());
	}
	
	public void desvinculaBaseConhecimento(long modeloAnalise, long tipoAnalise, long baseConhecimento) throws NegocioException {
		proxy.desvinculaBaseConhecimentoModeloTipoAnalise(baseConhecimento, modeloAnalise, tipoAnalise, getTokenUsuario());
	}
	
	public Map<String, Object> solicitarNovaPergunta(long numeroSolicitacao, long tipoModeloAnalise, String pergunta, Map<String,Object> parametrizacao) throws NegocioException{
		return proxy.solicitarNovaPergunta(numeroSolicitacao, tipoModeloAnalise, new SolicitacaoNovaPerguntaDTO(pergunta, parametrizacao), getTokenUsuario());
	}
	
	public Map<String, Object> getSolicitaAnalise(SolicitacaoAnaliseFichaDTO analiseFichaDTO) throws NegocioException{
		return proxy.solicitarAnalise(analiseFichaDTO, getTokenUsuario());
	}
	
	public Map<String, Object> getSolicitaAnaliseArquivo(SolicitacaoAnaliseFichaDTO analiseFichaDTO, InputStream inputStream) throws NegocioException{
		SolicitacaoAnaliseArquivoDto solicitacao = new SolicitacaoAnaliseArquivoDto();
		solicitacao.setSolicitacao(analiseFichaDTO);
		try {
			solicitacao.setArquivo(IOUtils.toByteArray(inputStream));
		} catch (IOException e) {
			throw new NegocioException("Ocorreu um erro ao transformar o arquivo para envio a analise pelo DAVi", e.getCause());
		}
		MultipartFormDataOutput output = new MultipartFormDataOutput();
		output.addFormData("arquivo", solicitacao.getArquivo(), MediaType.APPLICATION_OCTET_STREAM_TYPE, "arquivo.pdf");
		output.addFormData("solicitacao", solicitacao.getSolicitacao(), MediaType.APPLICATION_JSON_TYPE, "solicitacoa.json");
		return proxy.solicitarAnaliseArquivo(output, getTokenUsuario());
	}
	
	public boolean isPossivelAtualizaSolicitacaoAnalise(long numeroSolicitacaoDavi) throws NegocioException {
		try {
			Map<String,Object> map = proxy.possivelAtualizaSolicitacaoAnalise(numeroSolicitacaoDavi, getTokenUsuario());
			return map.containsKey("possivelAtualizacao") && ((boolean) map.get("possivelAtualizacao"));
		} catch (Exception e) {
			LOG.error("Erro ao verificar a possibilidade de atualização da solicitação", e);
		}
		
		return false;
	}
	
	public Map<String, Object> atualizaSolicitacaoAnalise(long numeroSolicitacaoDavi,
			SolicitacaoAnaliseFichaDTO analiseFichaDTO) throws NegocioException {
		return proxy.atualizaSolicitacaoAnalise(numeroSolicitacaoDavi, analiseFichaDTO, getTokenUsuario());
	}
	
	public List<Map<String, Object>> getDadosAnalise(long numeroSolicitacao, long tipoAnalise, Long tipoModeloAnalise){
		StringBuilder query = new StringBuilder();
		addQueryParamEquals(query, "solicitacaoAnalise.id", String.valueOf(numeroSolicitacao));
		addQueryParamEquals(query, "tipoAnalise.id",  String.valueOf(tipoAnalise));
		addQueryParamEquals(query, "solicitacaoTipoAnalise.modeloTipoAnalise.id", tipoModeloAnalise != null ? tipoModeloAnalise.toString() : null);
		
		return proxy.dadosAnalise(query.toString());
	}
	
	public List<ModeloTipoAnalise> getModelosTipoAnalise(long tipoAnalise, long modeloAnalise, Boolean padrao) throws NegocioException{
		StringBuilder query = new StringBuilder();
		
		if (tipoAnalise != 0) {
			addQueryParamEquals(query, "tipoAnalise.id", String.valueOf(tipoAnalise));
		}
		
		if (modeloAnalise != 0) {
			addQueryParamEquals(query, "modeloAnalise.id", String.valueOf(modeloAnalise));
		}
		
		if (padrao != null) {
			addQueryParamEquals(query, "padrao", padrao.toString());
		}
		
		List<Map<String, Object>> map = new ArrayList<Map<String,Object>>();
		try {
			map = proxy.modelosTipoAnaliseList(query.toString(), getTokenUsuario());
		} catch (Exception e) {
			LOG.error("Erro ao acessar o serviço do DAVi-Analisador", e);
			throw new NegocioException("Ocorreu um erro ao recuperar dados no serviço do DAVi-Analisador.");
		}
		return converteLista(map,ModeloTipoAnalise.class);
	}

	public ModeloAnalise getOneModeloAnalise(long id) throws NegocioException{
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			map = proxy.getOneModeloAnalise(id,getTokenUsuario());
		} catch (Exception e) {
			LOG.error("Erro ao acessar o serviço do DAVi-Analisador", e);
			throw new NegocioException("Ocorreu um erro ao recuperar dados no serviço do DAVi-Analisador.");
		}
		return converteObjeto(map,ModeloAnalise.class);
	}
	
	public List<ModeloAnalise> getModelosAnalise() throws NegocioException{
		List<Map<String, Object>> map = new ArrayList<Map<String,Object>>();
		try {
			map = proxy.modelosAnaliseList(null, getTokenUsuario());
		} catch (Exception e) {
			LOG.error("Erro ao acessar o serviço do DAVi-Analisador", e);
			throw new NegocioException("Ocorreu um erro ao recuperar dados no serviço do DAVi-Analisador.");
		}
		return converteLista(map,ModeloAnalise.class);
	}
	
	public List<TipoAnalise> getTiposAnalise() throws NegocioException{
		List<Map<String, Object>> map = new ArrayList<Map<String,Object>>();
		try {
			map = proxy.tiposAnalise(null, getTokenUsuario());
		} catch (Exception e) {
			LOG.error("Erro ao acessar o serviço do DAVi-Analisador", e);
			throw new NegocioException("Ocorreu um erro ao recuperar dados no serviço do DAVi-Analisador.");
		}
		return converteLista(map,TipoAnalise.class);
	}
	
	public ModeloAnalise criaModeloAnalise(ModeloAnaliseDTO dto) throws NegocioException {
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			map = proxy.criaModeloAnalise(getTokenUsuario(),dto);
		} catch (Exception e) {
			LOG.error("Erro ao acessar o serviço do DAVi-Analisador", e);
			throw new NegocioException("Ocorreu um erro ao criar o modelo de treinamento no serviço do DAVi-Analisador.");
		}
		return converteObjeto(map,ModeloAnalise.class);
	}
	
	public ModeloAnalise alteraModeloAnalise(long id, ModeloAnaliseDTO dto) throws NegocioException {
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			map = proxy.alteraModeloAnalise(id,getTokenUsuario(),dto);
		} catch (Exception e) {
			LOG.error("Erro ao acessar o serviço do DAVi-Analisador", e);
			throw new NegocioException("Ocorreu um erro ao alterar o modelo de treinamento no serviço do DAVi-Analisador.");
		}
		return converteObjeto(map,ModeloAnalise.class);
	}
	
	public ModeloAnalise adicionaSentencaModeloAnalise(long id, List<String> sentencas) throws NegocioException {
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			Map<String,List<String>> dto = new HashMap<String,List<String>>();
			dto.put("sentencas", sentencas);
			map = proxy.adicionaSentencaModelo(id,getTokenUsuario(),dto);
		} catch (Exception e) {
			LOG.error("Erro ao acessar o serviço do DAVi-Analisador", e);
			throw new NegocioException("Ocorreu um erro ao adicionar sentenças ao modelo de treinamento no serviço do DAVi-Analisador.");
		}
		return converteObjeto(map,ModeloAnalise.class);
	}
	
	public ModeloTipoAnalise criaModetloTipoAnalise(ModeloTipoAnaliseDTO dto) throws NegocioException {
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			map = proxy.criaModelosTipoAnalise(getTokenUsuario(),dto);
		} catch (Exception e) {
			LOG.error("Erro ao acessar o serviço do DAVi-Analisador", e);
			throw new NegocioException("Ocorreu um erro ao associar o modelo de treinamento no serviço do DAVi-Analisador.");
		}
		return converteObjeto(map,ModeloTipoAnalise.class);
	}

}
