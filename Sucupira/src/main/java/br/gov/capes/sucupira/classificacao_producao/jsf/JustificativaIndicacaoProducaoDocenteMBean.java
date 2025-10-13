package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.IBaseMBean;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueDocenteDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueDocente;
import br.gov.capes.sucupira.classificacao_producao.dto.DocenteProducaoDto;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueDocenteDto;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueDocumentoDto;
import br.gov.capes.sucupira.classificacao_producao.negocio.ProcessadorIndicacaoDestaqueDocente;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddAutorProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDocenteDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddOrientacaoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTrabalhoProducao;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;


@SucupiraScoped
public class JustificativaIndicacaoProducaoDocenteMBean implements IBaseMBean<IndicacaoDestaqueDocenteDto>{

	private static final String TRANSACAO = "sucupira_indicarTrabalhoConclusaoRelevante_gerenciar";
	
	private static final String LISTAGEM_INDICACAO = "/classificacao_producao/indicacao_producao_docente/formIndicacaoProducaoDocente.xhtml";
	
	//10 MB
	public static final long TAMANHO_MAXIMO_ANEXO = 10485760;
		
	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@Inject
	private IndicacaoDestaqueDocenteDao dao;
	
	@Inject
	private AddProducaoDao daoProducao;
	
	@Inject
	private EventoIndicacaoDestaqueDao daoEvento;
	
	@Inject
	private PortalColetaOnlineMBean portalColetaMBean;
	
	@Inject
	private ArquivoMBean arquivoMBean;
	
	private boolean producaoJaDestacada;
	
	@EJB
	private ProcessadorIndicacaoDestaqueDocente processador;
	
	private IndicacaoDestaqueDocenteDto dto;
	
	private AddProducao producao;
	
	@Inject
	private AddDocenteDao daoAddDocente;
	
	@Inject
	private AddAutorProducaoDao daoAutorProducao;
	
	@Inject
	private AddOrientacaoDao daoAddOrientacao;
	
	private AddTrabalhoProducao trabalhoConclusao;
	
	private boolean trabConclusao;
	
	private UploadedFile anexo;
	private Arquivo arquivo;
	
	private String filtroAplicado;

	
	@PostConstruct
	public void init() throws NegocioException {
		

		SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());
		
		HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance()
				.getExternalContext().getRequest();

		dto = new IndicacaoDestaqueDocenteDto();
		
		String eventoId = request.getParameter("evento");
		String producaoId = request.getParameter("producao");
		String docenteId = request.getParameter("docente");
		String indicacaoId = request.getParameter("indicacao");
		String idProgramaOrigemMigracao = request.getParameter("idProgramaOrigemMigracao");
		
		setFiltroAplicado(request.getParameter("filtroAplicado"));
		
		
		ProgramaInstituicaoEnsinoAdapter programaIes = portalColetaMBean.getProgramaIes();
		if (ValidatorUtil.isEmpty(programaIes)
				|| ValidatorUtil.isEmpty(programaIes.getPrograma())
				|| ValidatorUtil.isEmpty(programaIes.getInstituicaoEnsino())) {
			throw new NegocioException("É necessário selecionar um Programa de Pós-Graduação para acessar a funcionalidade");
		}
		
		if(ValidatorUtil.isNotEmpty(idProgramaOrigemMigracao))
			dto.setIdProgramaOrigemMigracao(new Long(idProgramaOrigemMigracao));
		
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
			
			dto.setIdPrograma(programaIes.getPrograma().getId());
			dto.setNomePrograma(programaIes.getPrograma().getNome());
			dto.setIdInstituicaoEnsino(programaIes.getInstituicaoEnsino().getId());
			dto.setNomeInstituicaoEnsino(programaIes.getInstituicaoEnsino().getNomeSigla());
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
			dto.setIesPrincipal(programaIes.getPrincipal());
			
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

		} else if (ValidatorUtil.isNotEmpty(eventoId) && ValidatorUtil.isNotEmpty(producaoId) && ValidatorUtil.isNotEmpty(docenteId)) {
			daoEvento.checkExitencia(EventoIndicacaoDestaque.class, new Long(eventoId));
			daoProducao.checkExitencia(AddProducao.class, new Long(producaoId));
			
			producao = daoProducao.findByPrimaryKey(AddProducao.class, new Long(producaoId));
			AddDocente docente = daoAddDocente.findByPrimaryKey(AddDocente.class, new Long(docenteId));
			List<Long> ids = Arrays.asList(producao.getId());
			
			Map<Long, AddAutorProducao> autorPrincipalProducao = daoAutorProducao.findAutorPrincipalProducao(ids);
			AddAutorProducao autor = autorPrincipalProducao.get(producao.getId());
			
			dto.setIdAutorPrincipal(autor.getId());
			dto.setNomeAutorPrincipal(autor.getNome());
			
			dto.setIdPrograma(programaIes.getPrograma().getId());
			dto.setNomePrograma(programaIes.getPrograma().getNome());
			dto.setIdInstituicaoEnsino(programaIes.getInstituicaoEnsino().getId());
			dto.setNomeInstituicaoEnsino(programaIes.getInstituicaoEnsino().getNomeSigla());
			dto.setIdEventoIndicacao(new Long(eventoId));
			dto.setIdAddProducao(producao.getId());
			dto.setTituloProducao(producao.getNome());
			dto.setIdAddDocente(docente.getId());
			dto.setNomeDocente(docente.getNome());
			dto.setIdPessoa(docente.getIdPessoa());
			dto.setIdTipoProducao(producao.getIdTipoProducao());
			dto.setNomeTipoProducao(producao.getTipoProducao());
			dto.setIdSubtipoProducao(producao.getIdSubtipoProducao());
			dto.setNomeSubtipoProducao(producao.getSubtipoProducao());
			dto.setIesPrincipal(programaIes.getPrincipal());
			
			if(producao.getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO)
				dto.setAnoPublicacao(CalendarUtil.getAno(producao.getDataDefesa()));
			else
				dto.setAnoPublicacao(CalendarUtil.getAno(producao.getDataProducao()));
			
			dto.setJustificativa("");
			
			dto.setDocumento(new IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueDocente>());
			
			List<IndicacaoDestaqueDocente> producaoDestacada = dao.findGeral(
					new Long(eventoId), 
					programaIes.getPrograma().getId(),
					null,
					programaIes.getPrincipal() ? 0 : programaIes.getInstituicaoEnsino().getId(), 
					new Long(producaoId), 
					null, 
					null,  
					null, 
					null,
					null, 0, 0, 0,null);
			
			if(ValidatorUtil.isNotEmpty(producaoDestacada)) {
				if(!isAlteracao()) {
					if(producaoDestacada.size()>=1) {
						producaoJaDestacada = true;
					}
				}else {
					if(producaoDestacada.size()>1) {
						producaoJaDestacada = true;
					}	
				}
			}
			
		} else {
			throw new NegocioException("A operação não poderá ser executada.");
		}
	}
		
	public void removeAnexo() {
		this.anexo = null;
		this.arquivo = null;
	}
	
	public String cadastra() throws NegocioException {


		if (isAlteracao()) {
			if (arquivo != null && arquivo.getId() > 0) {
				IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueDocente> docDto = new  IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueDocente>();
				docDto.setArquivo(arquivo);
				docDto.setIdDocumento(arquivo.getId());
				dto.setDocumento(docDto);
			}
			processador.altera(dto);
			ListaMensagemUtil.addMensagemSucesso("Alteração de destaque do docente realizado com sucesso.");
		} else {
			processador.cadastro(dto);
			ListaMensagemUtil.addMensagemSucesso("A indicação da produção "+dto.getTituloProducao()+", como destaque foi realizada com sucesso.");
		}
		
		return LISTAGEM_INDICACAO;
	}


	public String anexarDocumento() throws DAOException, IOException, SQLException, ServicoDocumentosException {
		
		// 10 MB
		if (anexo != null && anexo.getSize() > TAMANHO_MAXIMO_ANEXO) {
			ListaMensagemUtil.addMensagemErro("Não é possível anexar um arquivo cujo tamanho seja superior a 10 MB");
			return null;
		}			
		
		if (!arquivoMBean.validateDocumento(anexo))
			return null;
		
		IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueDocente> documento =new  IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueDocente>();
		
		documento.setArquivo(new Arquivo(anexo));
		
		String extensao = documento.getArquivo().getExtensao();
		if (!extensao.equals("doc") && !extensao.equals("docx") && !extensao.equals("xls") && !extensao.equals("xlsx") &&
				!extensao.equals("odt") && !extensao.equals("pdf")) {
			ListaMensagemUtil.addMensagemErro("Não é possível anexar este arquivo. Extensão inválida.");
			return null;
		}
		
		documento.setNomeDocumento(documento.getArquivo().getNome());
		dto.setDocumento(documento);
		
		arquivo = documento.getArquivo();
		
		return null;
	}
	
	private List<DocenteProducaoDto> preencherDocentesProducao(Long producaoId, Long eventoId) {
		
		List<Map<String, Object>> autoresDocentes = daoAutorProducao.findAutoresDocenteProducaoByIdEventoProducao(producaoId, eventoId);
		
		List<DocenteProducaoDto> docs = new ArrayList<DocenteProducaoDto>();
		
		for(Map<String, Object> obj: autoresDocentes) {
			DocenteProducaoDto docDto = new DocenteProducaoDto();
			docDto.setCategoria("Docente");
			docDto.setChecked(obj.get("idIndicacaoDestaque")!=null);
			docDto.setIdAddDocente(((BigDecimal)obj.get("idAddDocente")).longValue());
			if(obj.get("idIndicacaoDestaque")!=null)
				docDto.setIdIndicacaoDestaqueDocente(((BigDecimal)obj.get("idIndicacaoDestaque")).longValue());
			else
				docDto.setIdIndicacaoDestaqueDocente(null);
			
			docDto.setNomeAutor((String)obj.get("nomeDocente"));
			
			docs.add(docDto);
		}
		
		return docs;
	}
	
	private List<DocenteProducaoDto> preencherDocentesTcc(Long producaoId, Long eventoId) {
		List<Map<String, Object>> autores = daoAddOrientacao.findByIdProducaoIdEventoProducao(producaoId, eventoId);
		
		List<DocenteProducaoDto> docentes = new ArrayList<DocenteProducaoDto>();
		
		for(Map<String, Object> res: autores) {

			DocenteProducaoDto docDto = new DocenteProducaoDto();
			docDto.setIdAddDocente(((BigDecimal)res.get("idAddDocente")).longValue());
			docDto.setCategoria("Docente");
			
			Object idIndicacao = res.get("idIndicacaoDestaque");
			Long idIndicacaoLong = null;
			
			if(idIndicacao==null) {
				idIndicacaoLong = 0L;
			} else {
				idIndicacaoLong = ((BigDecimal)idIndicacao).longValue();
			}
			
			docDto.setIdIndicacaoDestaqueDocente(idIndicacaoLong);
			docDto.setChecked(idIndicacaoLong>0?false:true);
			docDto.setNomeAutor((String) res.get("nomeDocente"));
			
			boolean orientadorPrincipal = false;
			Object orientadorPrinc = res.get("principal");
			if(orientadorPrinc!=null && ((BigDecimal)orientadorPrinc).longValue()==1) {
				orientadorPrincipal = true;
			}
			
			docDto.setOrientadorPrincipal(orientadorPrincipal);
			docentes.add(docDto);
		}
		return docentes;
	}
	
	
	public boolean isAlteracao() {
		boolean isAlteracao = this.dto.getId() > 0;
		return isAlteracao;
	}

	public String getListagemIndicacao() {
		return LISTAGEM_INDICACAO;
	}
	
	public AddProducao getProducao() {
		return producao;
	}

	public void setProducao(AddProducao producao) {
		this.producao = producao;
	}

	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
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

	public AddTrabalhoProducao getTrabalhoConclusao() {
		return trabalhoConclusao;
	}

	public void setTrabalhoConclusao(AddTrabalhoProducao trabalhoConclusao) {
		this.trabalhoConclusao = trabalhoConclusao;
	}

//	public ProducaoIndicacaoDto getProducaoIndicacaoDto() {
//		return producaoIndicacaoDto;
//	}
//
//	public void setProducaoIndicacaoDto(ProducaoIndicacaoDto producaoIndicacaoDto) {
//		this.producaoIndicacaoDto = producaoIndicacaoDto;
//	}

	public boolean isTrabConclusao() {
		return trabConclusao;
	}

	public void setTrabConclusao(boolean trabConclusao) {
		this.trabConclusao = trabConclusao;
	}

	public boolean isProducaoJaDestacada() {
		return producaoJaDestacada;
	}

	public void setProducaoJaDestacada(boolean producaoJaDestacada) {
		this.producaoJaDestacada = producaoJaDestacada;
	}

	public String getFiltroAplicado() {
		return filtroAplicado;
	}

	public void setFiltroAplicado(String filtroUsadoTemp) {
		if(this.filtroAplicado != null)
			this.filtroAplicado =  "";
		if(filtroUsadoTemp != null)
			this.filtroAplicado = filtroUsadoTemp;
	}
	
	
}
