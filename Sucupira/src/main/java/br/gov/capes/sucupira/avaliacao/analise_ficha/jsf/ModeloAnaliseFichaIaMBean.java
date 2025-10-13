package br.gov.capes.sucupira.avaliacao.analise_ficha.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.event.BehaviorEvent;
import javax.faces.model.DataModel;
import javax.faces.model.ListDataModel;
import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.davi.DaviService;
import br.gov.capes.davi.dto.ModeloAnaliseDTO;
import br.gov.capes.davi.modelo.BaseConhecimento;
import br.gov.capes.davi.modelo.BaseConhecimentoModeloTipoAnalise;
import br.gov.capes.davi.modelo.ECategoriaAnalise;
import br.gov.capes.davi.modelo.ModeloAnalise;
import br.gov.capes.davi.modelo.ModeloTipoAnalise;
import br.gov.capes.davi.modelo.TipoAnalise;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dao.ModeloAnaliseFichaDao;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dominio.ModeloAnaliseFicha;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

@SucupiraScoped
public class ModeloAnaliseFichaIaMBean extends AbstractSucupiraMBean {
	
	private final Logger log = LoggerFactory.getLogger(getClass());
	
	@Inject
	private ModeloAnaliseFichaDao dao;
	
	@Inject
	private DaviService service;
	
	private List<String> modeloAsList;
	
	private DataModel<String> modeloList;
	
	private transient ModeloTipoAnalise modeloTipo;
	
	private Integer index;
	
	private String frase;
	
	private List<ModeloTipoAnalise> modelosTipo;
	
	private Map<String,Object> parametrizacao;
	
	private final ObjectMapper mapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	
	private boolean alterarConfiguracao;
	
	private ModeloAnaliseFicha atual;
	
	private transient List<BaseConhecimento> basesConhecimento;
	
	private transient BaseConhecimentoModeloTipoAnalise baseModeloTipo;
	
	private long novaBaseConhecimento;
	
	private long atualBaseConhecimento;
	
	private String usuarioUltimaAlteracao;
	
	private Date dataUltimaAlteracao;
	
	private void inicializaDados() {
		modeloAsList = new ArrayList<String>();
		modeloList = new ListDataModel<String>();
		
		baseModeloTipo = null;
		
		setFrase(null);
		setIndex(null);
		
		atual = null;
		alterarConfiguracao = false;
		parametrizacao = new HashMap<>();
		parametrizacao.put("opcao", "LLM_01");
		parametrizacao.put("temperatura", 0.5f);
		parametrizacao.put("topK", 40);
		parametrizacao.put("topP", 0.9f);
		
		novaBaseConhecimento = 0;
		atualBaseConhecimento = 0;
	}
	
	@PostConstruct
	public void init() throws NegocioException {
		inicializaDados();
		modeloTipo = new ModeloTipoAnalise();
		
		List<ECategoriaAnalise> categoriasIA = Arrays.asList(ECategoriaAnalise.LLM, ECategoriaAnalise.RAG);
		List<TipoAnalise> tipos = service.getTiposAnalise();

		modelosTipo = new ArrayList<>();
		for (TipoAnalise tipo : tipos) {
			if (categoriasIA.contains(tipo.getCategoriaAnalise())) {
				modelosTipo.addAll(service.getModelosTipoAnalise(tipo.getId(),0,null));
			}
		}
		
		List<ModeloAnalise> modelos = service.getModelosAnalise();
		
		for (ModeloTipoAnalise modeloTipo : modelosTipo) {
			if (tipos.contains(modeloTipo.getTipoAnalise())) {
				modeloTipo.setTipoAnalise(tipos.get(tipos.indexOf(modeloTipo.getTipoAnalise())));
			}
			
			if (modelos.contains(modeloTipo.getModeloAnalise())) {
				modeloTipo.setModeloAnalise(modelos.get(modelos.indexOf(modeloTipo.getModeloAnalise())));
			}
		}
		
		basesConhecimento = service.getAllBaseConhecimento();
	}

	public void atualizaModeloSelecionado(BehaviorEvent event) {
		inicializaDados();
		
		for (ModeloTipoAnalise m : modelosTipo) {
			if (m.getId() == modeloTipo.getId()) {				
				modeloTipo.setModeloAnalise(m.getModeloAnalise());
				modeloTipo.setTipoAnalise(m.getTipoAnalise());
				modeloTipo.setPadrao(m.isPadrao());
				modeloTipo.setDataUltimaAlteracao(m.getDataUltimaAlteracao());
				modeloTipo.setUsuarioUltimaAlteracao(m.getUsuarioUltimaAlteracao());
				break;
			}
		}
		
		usuarioUltimaAlteracao = null;
		dataUltimaAlteracao = null;
		if (modeloTipo != null) {
			if (modeloTipo.getModeloAnalise().getId() != 0) {
				processaModelo();
			}
			
			if (modeloTipo.getModeloAnalise() != null) {
				usuarioUltimaAlteracao = modeloTipo.getModeloAnalise().getUsuarioUltimaAlteracao();
				dataUltimaAlteracao = modeloTipo.getModeloAnalise().getDataUltimaAlteracao();
			}
			
			if (ECategoriaAnalise.RAG.equals(modeloTipo.getTipoAnalise().getCategoriaAnalise())) {				
				try {
					baseModeloTipo = service.getBaseConhecimentoModeloTipoAnalise(modeloTipo.getModeloAnalise().getId(), modeloTipo.getTipoAnalise().getId());
				} catch (NegocioException e) {
					log.error("Erro ao recuperar base de conhecimento", e);
				}
				
				novaBaseConhecimento = 0;
				atualBaseConhecimento = 0;
				if (baseModeloTipo != null) {
					if (dataUltimaAlteracao == null || (baseModeloTipo.getDataUltimaAlteracao() != null && baseModeloTipo.getDataUltimaAlteracao().after(dataUltimaAlteracao))) {
						dataUltimaAlteracao = baseModeloTipo.getDataUltimaAlteracao();
						usuarioUltimaAlteracao = baseModeloTipo.getUsuarioUltimaAlteracao();
					}
					if (baseModeloTipo.getUsuarioUltimaAlteracao() != null) {				
						String nome = getDao(PessoaDao.class).findNomeByIdentificador(baseModeloTipo.getUsuarioUltimaAlteracao());
						if (ValidatorUtil.isNotEmpty(nome)) {
							baseModeloTipo.setUsuarioUltimaAlteracao(nome);
						}
					}
					
					atualBaseConhecimento = baseModeloTipo.getBaseConhecimento().getId();
				}
			}
			
			if (usuarioUltimaAlteracao != null) {				
				String nome = getDao(PessoaDao.class).findNomeByIdentificador(usuarioUltimaAlteracao);
				if (ValidatorUtil.isNotEmpty(nome)) {
					usuarioUltimaAlteracao = nome;
				}
			}
		}
	}
	
	public void desvinculaBaseConhecimento() {
		novaBaseConhecimento = 0;
		if (baseModeloTipo != null) {
			novaBaseConhecimento = baseModeloTipo.getBaseConhecimento().getId();
		}
		
		baseModeloTipo = null;
	}
	
	private void processaModelo() {
		modeloAsList = new ArrayList<String>();
		String[] lines = modeloTipo.getModeloAnalise().getModelo().split("\\r?\\n");
		for (String str : lines) {
			if (!str.trim().isEmpty()) {
				modeloAsList.add(str);
			}
		}
		modeloList = new ListDataModel<String>(modeloAsList);
		atual = dao.findByModeloTipoAnaliseId(modeloTipo.getId());
		if (atual != null && atual.getParametrizacao() != null) {
			alterarConfiguracao = true;
			try {
				parametrizacao = mapper.readValue(atual.getParametrizacao(), new TypeReference<Map<String,Object>>() {});
			} catch (IOException e) {
				log.error("Erro no processamento da análide da ficha.", e.getMessage());
			}
		}
	}
/*
 * Procedimentos utilizados na alteração completa do modelo que inclui adicionar, alterar e remover sentenças
 * 
 */
	private boolean validaCadastro() {
		ListaMensagens erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(modeloTipo.getModeloAnalise().getNome(), "Nome do modelo", erros);
		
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
		for (String sentenca : modeloAsList) {		
			sb.append(sentenca);
			sb.append("\n");
		}
		
		modeloTipo.getModeloAnalise().setModelo(sb.toString());
		
		ModeloAnaliseDTO dto = new ModeloAnaliseDTO();
		dto.setModelo(modeloTipo.getModeloAnalise().getModelo());
		dto.setNome(modeloTipo.getModeloAnalise().getNome());
		dto.setTipoModelo(modeloTipo.getModeloAnalise().getEtipoModelo());
		if (modeloTipo.getModeloAnalise().getTags() != null && !modeloTipo.getModeloAnalise().getTags().isEmpty())
			dto.setTags(modeloTipo.getModeloAnalise().getTags().toArray(new String[modeloTipo.getModeloAnalise().getTags().size()]));
		else
			dto.setTags(new String[]{modeloTipo.getModeloAnalise().getEtipoModelo()});
		
		modeloTipo.setModeloAnalise(service.alteraModeloAnalise(modeloTipo.getModeloAnalise().getId(), dto));
		
		if (atual == null) {
			criaModeloAnaliseFicha();
		}
		
		if (atual != null) {
			if (alterarConfiguracao) {				
				try {
					String parametrizacaoString = mapper.writeValueAsString(parametrizacao);
					dao.atualizaCampo(atual.getId(), "parametrizacao", parametrizacaoString);
				} catch (JsonProcessingException e) {
					log.error("Erro ao converter parametrização padrão do modelo",e);
				} catch (DAOException e) {
					log.error("Erro ao salvar parametrização padrão do modelo",e);
				}
			} else {
				try {
					dao.atualizaCampo(atual.getId(), "parametrizacao", null);
				} catch (DAOException e) {
					log.error("Erro ao salvar parametrização padrão do modelo",e);
				}
			}
		} 
		
		if (ECategoriaAnalise.RAG.equals(modeloTipo.getTipoAnalise().getCategoriaAnalise()) && baseModeloTipo == null) {
			if (atualBaseConhecimento != novaBaseConhecimento) {
				if (atualBaseConhecimento > 0) {
					try {
						service.desvinculaBaseConhecimento(modeloTipo.getModeloAnalise().getId(), modeloTipo.getTipoAnalise().getId(), atualBaseConhecimento);
					} catch (Exception e) {
						log.error("Ocorreu um erro ao desvincular a base de conhecimento anterior do modelo",e);
						addMensagemErro("Ocorreu um erro ao desvincular a base de conhecimento anterior do modelo");
						return null;
					}					
				}
				
				if (novaBaseConhecimento > 0) {
					try {
						service.vinculaBaseConhecimento(modeloTipo.getModeloAnalise().getId(), modeloTipo.getTipoAnalise().getId(), novaBaseConhecimento);
					} catch (Exception e) {
						log.error("Ocorreu um erro ao vincular a base de conhecimento no modelo",e);
						addMensagemErro("Ocorreu um erro ao vincular a base de conhecimento no modelo");
						return null;
					}
				}
			}
		}
		
		addMensagemInformacao("Modelo de análise salvo com sucesso!");
		
		return cancelar();
	}

	private void criaModeloAnaliseFicha() {
		
		if (modeloTipo != null) {				
			atual = new ModeloAnaliseFicha();
			atual.setModelo(modeloTipo.getModeloAnalise().getModelo());
			atual.setNome(modeloTipo.getModeloAnalise().getNome());
			atual.setModeloAnaliseId(modeloTipo.getModeloAnalise().getId());
			atual.setModeloTipoAnaliseId(modeloTipo.getId());
			atual.setAtivo(true);
			atual.setTipoAnaliseId(modeloTipo.getTipoAnalise().getId());
			try {
				dao.saveOrUpdate(atual);
			} catch (DAOException e) {
				log.error("Erro ao criar a análise do modelo na ficha.", e.getMessage());
			}
		}
	}
	
	public String alteraFrase() {
		setIndex(modeloList.getRowIndex());
		setFrase(modeloList.getRowData());
		
		return null;
	}
	
//	public String adicionaFrase() throws NegocioException {
//		
//		String texto = converteTextoSaida(getFrase(), palavrasPorCategoria);
//		
//		if (texto.trim().isEmpty()) {
//			addMensagemErro("Expressão: É necessário informar uma expressão para compor o modelo.");
//			return null;
//		}
//		
//		String entrada = converteTextoEntrada(texto, null);
//		SentencaModeloDto dto = new SentencaModeloDto(entrada, texto);
//		if (getIndex() != null) {
//			modeloAsList.set(getIndex(),dto);
//		} else {
//			modeloAsList.add(dto);
//		}
//		
//		setFrase(null);
//		setIndex(null);
//		palavrasPorCategoria = new HashMap<String,List<TagDto>>();
//		categoria = new HashMap<String,String>();
//		
//		return null;
//	}
	
	public String removeFrase() {
		modeloAsList.remove(modeloList.getRowIndex());
		setFrase(null);
		setIndex(null);
		
		return null;
	}
	
	public String adicionaFrase() throws NegocioException {
		
		String texto = getFrase();
		
		if (texto.trim().isEmpty()) {
			addMensagemErro("Questionamento: É necessário informar uma expressão para compor o modelo.");
			return null;
		}
		
		if (modeloTipo.getModeloAnalise() == null || modeloTipo.getModeloAnalise().getId() == 0) {
			addMensagemErro("Modelo de questionamento: É necessário selecionar o modelo antes de adicionar uma sentença.");
			return null;
		}
		
		if (getIndex() == null) {			
			modeloAsList.add(texto);
		} else {
			modeloAsList.set(getIndex(),texto);
		}
		
		for (ModeloTipoAnalise m : modelosTipo) {
			if (m.getModeloAnalise().getId() == modeloTipo.getModeloAnalise().getId()) {				
				m.setModeloAnalise(modeloTipo.getModeloAnalise());
			}
		}
		
		//processaModelo();
		//addMensagemInformacao("Sentença adicionada ao modelo com sucesso.");
		
		setFrase(null);
		setIndex(null);
		
		return null;
	}

	public String cancelaFrase() {
		setFrase(null);
		setIndex(null);
		return null;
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
	
	public DataModel<String> getModeloList() {
		return modeloList;
	}

	public void setModeloList(DataModel<String> modeloList) {
		this.modeloList = modeloList;
	}

	public List<ModeloTipoAnalise> getModelosTipo() {
		return modelosTipo;
	}

	public void setModelosTipo(List<ModeloTipoAnalise> modelosTipo) {
		this.modelosTipo = modelosTipo;
	}

	public Map<String, Object> getParametrizacao() {
		return parametrizacao;
	}

	public void setParametrizacao(Map<String, Object> parametrizacao) {
		this.parametrizacao = parametrizacao;
	}

	public boolean isAlterarConfiguracao() {
		return alterarConfiguracao;
	}

	public void setAlterarConfiguracao(boolean alterarConfiguracao) {
		this.alterarConfiguracao = alterarConfiguracao;
	}

	public List<BaseConhecimento> getBasesConhecimento() {
		return basesConhecimento;
	}

	public void setBasesConhecimento(List<BaseConhecimento> basesConhecimento) {
		this.basesConhecimento = basesConhecimento;
	}

	public BaseConhecimentoModeloTipoAnalise getBaseModeloTipo() {
		return baseModeloTipo;
	}

	public void setBaseModeloTipo(BaseConhecimentoModeloTipoAnalise baseModeloTipo) {
		this.baseModeloTipo = baseModeloTipo;
	}

	public ModeloTipoAnalise getModeloTipo() {
		return modeloTipo;
	}

	public void setModeloTipo(ModeloTipoAnalise modeloTipo) {
		this.modeloTipo = modeloTipo;
	}

	public long getNovaBaseConhecimento() {
		return novaBaseConhecimento;
	}

	public void setNovaBaseConhecimento(long novaBaseConhecimento) {
		this.novaBaseConhecimento = novaBaseConhecimento;
	}

	public String getUsuarioUltimaAlteracao() {
		return usuarioUltimaAlteracao;
	}

	public void setUsuarioUltimaAlteracao(String usuarioUltimaAlteracao) {
		this.usuarioUltimaAlteracao = usuarioUltimaAlteracao;
	}

	public Date getDataUltimaAlteracao() {
		return dataUltimaAlteracao;
	}

	public void setDataUltimaAlteracao(Date dataUltimaAlteracao) {
		this.dataUltimaAlteracao = dataUltimaAlteracao;
	}
	
}
