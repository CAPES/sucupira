package br.gov.capes.sucupira.avaliacao.analise_ficha.jsf;

import java.io.IOException;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.model.ListDataModel;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.davi.DaviService;
import br.gov.capes.davi.modelo.TipoAnalise;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dao.ModeloAnaliseFichaDao;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dominio.ModeloAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.analise_ficha.negocio.ProcessadorModeloAnaliseFicha;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SucupiraScoped
public class ListaModeloAnaliseFichaIaMBean extends AbstractSucupiraMBean {
	
	@Inject
	private DaviService service;
	
	@Inject
	private ModeloAnaliseFichaDao dao;
	
	@EJB
	private ProcessadorModeloAnaliseFicha processador;
	
	private ListDataModel<ModeloAnaliseFicha> modelos;
	
	List<TipoAnalise> tipos;

	private static final Logger LOG = LoggerFactory.getLogger(ListaModeloAnaliseFichaIaMBean.class);

	@PostConstruct
	public void init() throws IOException {
		
		try {
			tipos = service.getTiposAnalise();
			processador.atualizaCarga();
		} catch (NegocioException e) {
			LOG.error("Erro ao recuperar tipos de analise.", e.getMessage());
			addMensagemErro(e.getListaMensagens());
			getExternalContext().redirect(getCurrentRequest().getContextPath() + getModuloObjAtual().getPagina() + ".xhmtl");
		}
		
		List<ModeloAnaliseFicha> list = dao.findAll();
		for (TipoAnalise tipo : tipos) {
			for (ModeloAnaliseFicha modelo : list) {
				if (modelo.getTipoAnaliseId() == tipo.getId()) {
					modelo.setTipoAnaliseNome(tipo.getNome());
				}
			}
		}
		modelos = new ListDataModel<ModeloAnaliseFicha>(list);
	}

	public String ativaDesativa() throws NegocioException { 
		ModeloAnaliseFicha modelo = modelos.getRowData();
		processador.ativaDesativa(modelo);
		addMensagemInformacao("Modelo "+(modelo.isAtivo()?"ativado":"desativado")+" com sucesso.", ListaMensagemUtil.ID_MSG_GERAL_SISTEMA);
		return null;
	}
	
	public ListDataModel<ModeloAnaliseFicha> getModelos() {
		return modelos;
	}

	public void setModelos(ListDataModel<ModeloAnaliseFicha> modelos) {
		this.modelos = modelos;
	}

	
}
