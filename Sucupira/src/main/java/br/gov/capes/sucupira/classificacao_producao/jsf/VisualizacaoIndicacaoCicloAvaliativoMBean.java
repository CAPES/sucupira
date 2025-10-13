package br.gov.capes.sucupira.classificacao_producao.jsf;

import javax.annotation.PostConstruct;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.IBaseMBean;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueProducaoDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueProducao;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueProducaoDto;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddAutorProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@SucupiraScoped
public class VisualizacaoIndicacaoCicloAvaliativoMBean implements IBaseMBean<IndicacaoDestaqueProducaoDto>{

	//private static final String TRANSACAO = "sucupira_indicarTrabalhoConclusaoRelevante_gerenciar";
	
	private static final String VIEW_INDICACAO = "/classificacao_producao/indicacao_ciclo_avaliativo/viewIndicacaoCicloAvaliativo.xhtml";
	
	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@Inject
	private IndicacaoDestaqueProducaoDao dao;
	
	@Inject
	private AddProducaoDao daoProducao;
	
	@Inject
	private AddAutorProducaoDao daoAutor;
	
	@Inject
	private ArquivoMBean arquivoMBean;
	
	private IndicacaoDestaqueProducaoDto dto;
	
	private AddProducao producao;
	private Arquivo arquivo;
	
	@PostConstruct
	public void init() throws NegocioException {
		//SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());
		
		HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance()
				.getExternalContext().getRequest();

		dto = new IndicacaoDestaqueProducaoDto();
		
		String indicacaoId = request.getParameter("indicacao");
		
		if (ValidatorUtil.isNotEmpty(indicacaoId)) {
			
			dao.checkExitencia(IndicacaoDestaqueProducao.class, new Long(indicacaoId));
			
			IndicacaoDestaqueProducao indicacao = dao.findByPrimaryKey(IndicacaoDestaqueProducao.class, new Long(indicacaoId));
			dto.dominioToDto(indicacao);
			
			producao = daoProducao.findTrabalhoConclusaoProducaoById(indicacao.getAddProducao().getId());
			producao.setAutores(daoAutor.findByField(AddAutorProducao.class, "addProducao.id", indicacao.getAddProducao().getId(), "numeroOrdem", "ASC"));
			
			if (ValidatorUtil.isNotEmpty(indicacao.getDocumento())) {
				arquivo = new Arquivo(indicacao.getDocumento().getIdDocumento());
				arquivo.setNome(indicacao.getDocumento().getNomeDocumento());
			}
		}
	}
	
	public String downloadAnexo() throws NegocioException {
		try {
			arquivoMBean.recuperaArquivo(arquivo.getId());
		} catch (Exception e1) {
			e1.printStackTrace();
			throw new NegocioException("Erro ao recuperar o arquivo.");
		}
		return null;
	}
	
	public AddProducao getProducao() {
		return producao;
	}

	public void setProducao(AddProducao producao) {
		this.producao = producao;
	}

	public IndicacaoDestaqueProducaoDto getDto() {
		return dto;
	}

	public void setDto(IndicacaoDestaqueProducaoDto dto) {
		this.dto = dto;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}
	
}
