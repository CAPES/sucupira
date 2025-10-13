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
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueTrabalhoConclusaoDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueTrabalhoConclusao;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueTrabalhoConclusaoDto;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@SucupiraScoped
public class VisualizacaoIndicacaoTrabalhoConclusaoMBean extends SucupiraMBean<IndicacaoDestaqueTrabalhoConclusaoDto> implements IBaseMBean<IndicacaoDestaqueTrabalhoConclusaoDto>{

	private static final String TRANSACAO = "sucupira_indicarTrabalhoConclusaoRelevante_gerenciar";
	
	private static final String VIEW_INDICACAO = "/classificacao_producao/indicacao_trabalho_conclusao/viewIndicacaoDestaqueTrabalhoConclusao.xhtml";
	
	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@Inject
	private IndicacaoDestaqueTrabalhoConclusaoDao dao;
	
	@Inject
	private AddProducaoDao daoProducao;
	
	@Inject
	private ArquivoMBean arquivoMBean;
	
	private IndicacaoDestaqueTrabalhoConclusaoDto dto;
	
	private AddProducao producao;
	private Arquivo arquivo;
	
	private boolean eventoTCC;
	
	@PostConstruct
	public void init() throws NegocioException {
		if(getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA && getModuloAtual() == Modulo.PORTAL_CONSULTOR)
			SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());
		
		HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance()
				.getExternalContext().getRequest();

		dto = new IndicacaoDestaqueTrabalhoConclusaoDto();
		
		String indicacaoId = request.getParameter("indicacao");
		eventoTCC = request.getParameter("eventoTCC").equals("true");
		
		if (ValidatorUtil.isNotEmpty(indicacaoId)) {
			
			dao.checkExitencia(IndicacaoDestaqueTrabalhoConclusao.class, new Long(indicacaoId));
			
			IndicacaoDestaqueTrabalhoConclusao indicacao = dao.findByPrimaryKey(IndicacaoDestaqueTrabalhoConclusao.class, new Long(indicacaoId));
			dto.dominioToDto(indicacao);
			
			producao = daoProducao.findTrabalhoConclusaoProducaoById(indicacao.getAddProducao().getId());
			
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

	public IndicacaoDestaqueTrabalhoConclusaoDto getDto() {
		return dto;
	}

	public void setDto(IndicacaoDestaqueTrabalhoConclusaoDto dto) {
		this.dto = dto;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	public boolean isEventoTCC() {
		return eventoTCC;
	}

	public void setEventoTCC(boolean eventoTCC) {
		this.eventoTCC = eventoTCC;
	}
	
	
	
}
