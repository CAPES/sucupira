package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.IBaseMBean;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueDocenteDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueDocente;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueDocenteDto;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueDocumentoDto;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueTrabalhoConclusaoDto;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddAutorProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDocenteDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@SucupiraScoped
public class VisualizacaoIndicacaoDestaqueDocenteMBean implements IBaseMBean<IndicacaoDestaqueTrabalhoConclusaoDto> {

	private static final String TRANSACAO = "sucupira_indicarTrabalhoConclusaoRelevante_gerenciar";

	private static final String VIEW_INDICACAO = "/classificacao_producao/indicacao_producao_docente/viewIndicacaoProducaoDocente.xhtml";

	@Inject
	private InfoUsuarioBean infoUsuario;

	@Inject
	private IndicacaoDestaqueDocenteDao dao;

	@Inject
	private AddProducaoDao daoProducao;

	@Inject
	private ArquivoMBean arquivoMBean;
	
	@Inject
	private AddDocenteDao daoAddDocente;
	
	@Inject
	private AddAutorProducaoDao daoAutorProducao;
	
	private IndicacaoDestaqueDocenteDto dto;

	private AddProducao producao;
	private Arquivo arquivo;

	@PostConstruct
	public void init() throws NegocioException {
		//SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());

		HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext()
				.getRequest();

		dto = new IndicacaoDestaqueDocenteDto();

		String indicacaoId = request.getParameter("indicacao");

		if (ValidatorUtil.isNotEmpty(indicacaoId)) {

			dao.checkExitencia(IndicacaoDestaqueDocente.class, new Long(indicacaoId));
			IndicacaoDestaqueDocente indicacao = dao.findByPrimaryKey(IndicacaoDestaqueDocente.class, new Long(indicacaoId));
			
			
			producao = daoProducao.findByPrimaryKey(AddProducao.class, indicacao.getAddProducao().getId());
			AddDocente docente = daoAddDocente.findByPrimaryKey(AddDocente.class, indicacao.getAddDocente().getId());
			List<Long> ids = Arrays.asList(producao.getId());
			
			Map<Long, AddAutorProducao> autorPrincipalProducao = daoAutorProducao.findAutorPrincipalProducao(ids);
			AddAutorProducao autor = autorPrincipalProducao.get(producao.getId());
			dto.setId(indicacao.getId());
			dto.setIdAutorPrincipal(autor.getId());
			dto.setNomeAutorPrincipal(autor.getNome());
			
			dto.setIdPrograma(indicacao.getPrograma().getId());
			dto.setNomePrograma(indicacao.getPrograma().getNome());
			dto.setIdInstituicaoEnsino(indicacao.getInstituicaoEnsino().getId());
			dto.setNomeInstituicaoEnsino(indicacao.getInstituicaoEnsino().getNomeSigla());
			dto.setIdEventoIndicacao(indicacao.getEventoIndicacao().getId());
			dto.setIdAddProducao(producao.getId());
			dto.setTituloProducao(producao.getNome());
			dto.setIdAddDocente(docente.getId());
			dto.setNomeDocente(docente.getNome());
			dto.setIdPessoa(docente.getIdPessoa());
			dto.setIdTipoProducao(producao.getIdTipoProducao());
			dto.setNomeTipoProducao(producao.getTipoProducao());
			dto.setIdSubtipoProducao(producao.getIdSubtipoProducao());
			dto.setNomeSubtipoProducao(producao.getSubtipoProducao());
			
			if(producao.getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO)
				dto.setAnoPublicacao(CalendarUtil.getAno(producao.getDataDefesa()));
			else
				dto.setAnoPublicacao(CalendarUtil.getAno(producao.getDataProducao()));
			
			dto.setJustificativa(indicacao.getJustificativa());
			
			dto.setDocumento(new IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueDocente>());
			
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

	public IndicacaoDestaqueDocenteDto getDto() {
		return dto;
	}

	public void setDto(IndicacaoDestaqueDocenteDto dto) {
		this.dto = dto;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

}