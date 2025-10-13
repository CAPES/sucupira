package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.io.IOException;
import java.sql.SQLException;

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
import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.arq.jsf.IBaseMBean;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.negocio.IProcessador;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueTrabalhoConclusaoDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueTrabalhoConclusao;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueDocumentoDto;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueTrabalhoConclusaoDto;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@SucupiraScoped
public class JustificativaIndicacaoTrabalhoConclusaoMBean extends AbstractMBean implements IBaseMBean<IndicacaoDestaqueTrabalhoConclusaoDto>{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private static final String TRANSACAO = "sucupira_indicarTrabalhoConclusaoRelevante_gerenciar";
	
	private static final String LISTAGEM_INDICACAO = "/classificacao_producao/indicacao_trabalho_conclusao/formIndicacaoDestaqueTrabalhoConclusao.xhtml";
	
	//10 MB
	public static final long TAMANHO_MAXIMO_ANEXO = 10485760;
	
	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@Inject
	private IndicacaoDestaqueTrabalhoConclusaoDao dao;
	
	@Inject
	private AddProducaoDao daoProducao;
	
	@Inject
	private EventoIndicacaoDestaqueDao daoEvento;
	
	@Inject
	private PortalColetaOnlineMBean portalColetaMBean;
	
	@Inject
	private ArquivoMBean arquivoMBean;
	
	@EJB(beanName="ProcessadorIndicacaoDestaqueTrabalhoConclusao")
	private IProcessador<IndicacaoDestaqueTrabalhoConclusaoDto> processador;
	
	private IndicacaoDestaqueTrabalhoConclusaoDto dto;
	
	private AddProducao producao;
	private UploadedFile anexo;
	private Arquivo arquivo;
	
	private boolean eventoTCC;
	
	private String filtroAplicado;

	
	@PostConstruct
	public void init() throws NegocioException {
		SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());
		
		HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance()
				.getExternalContext().getRequest();

		dto = new IndicacaoDestaqueTrabalhoConclusaoDto();
		
		String eventoId = request.getParameter("evento");
		String producaoId = request.getParameter("producao");
		String indicacaoId = request.getParameter("indicacao");
		String idProgramaOrigemMigracao = request.getParameter("idProgramaOrigemMigracao");
		
		eventoTCC = request.getParameter("eventoTCC").equals("true");
				
		setFiltroAplicado(request.getParameter("filtroAplicado"));
		
		ProgramaInstituicaoEnsinoAdapter programaIes = portalColetaMBean.getProgramaIes();
		if (ValidatorUtil.isEmpty(programaIes)
				|| ValidatorUtil.isEmpty(programaIes.getPrograma())
				|| ValidatorUtil.isEmpty(programaIes.getInstituicaoEnsino())) {
			throw new NegocioException("É necessário selecionar um Programa de Pós-Graduação para acessar a funcionalidade");
		}
		
		if (ValidatorUtil.isNotEmpty(eventoId) && ValidatorUtil.isNotEmpty(producaoId)) {
			
			daoEvento.checkExitencia(EventoIndicacaoDestaque.class, new Long(eventoId));
			daoProducao.checkExitencia(AddProducao.class, new Long(producaoId));
			
			producao = daoProducao.findTrabalhoConclusaoProducaoById(new Long(producaoId));
			
			dto.setEventoIndicacaoId(new Long(eventoId));
			dto.setAddProducaoId(new Long(producaoId));
			dto.setInstituicaoEnsinoId(programaIes.getInstituicaoEnsino().getId());
			dto.setProgramaId(programaIes.getPrograma().getId());
			
			if(idProgramaOrigemMigracao != null)
				dto.setProgramaOrigemMigracaoId(new Long(idProgramaOrigemMigracao));
			
		} else if (ValidatorUtil.isNotEmpty(indicacaoId)) {
			
			dao.checkExitencia(IndicacaoDestaqueTrabalhoConclusao.class, new Long(indicacaoId));
			
			IndicacaoDestaqueTrabalhoConclusao indicacao = dao.findByPrimaryKey(IndicacaoDestaqueTrabalhoConclusao.class, new Long(indicacaoId));
			dto.dominioToDto(indicacao);
			
			producao = daoProducao.findTrabalhoConclusaoProducaoById(indicacao.getAddProducao().getId());
			
			if (ValidatorUtil.isNotEmpty(indicacao.getDocumento())) {
				arquivo = new Arquivo(indicacao.getDocumento().getIdDocumento());
				arquivo.setNome(indicacao.getDocumento().getNomeDocumento());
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
				IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueTrabalhoConclusao> docDto = new  IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueTrabalhoConclusao>();
				docDto.setArquivo(arquivo);
				docDto.setIdDocumento(arquivo.getId());
				dto.setDocumento(docDto);
			}
			processador.altera(dto);
			ListaMensagemUtil.addMensagemSucesso(String.format(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Indicação de Trabalho de Conclusão"));
		} else {
			processador.cadastro(dto);
			ListaMensagemUtil.addMensagemSucesso(String.format(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Indicação de Trabalho de Conclusão"));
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
		
		IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueTrabalhoConclusao> documento =new  IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueTrabalhoConclusao>();
		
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

	public boolean isAlteracao() {
		boolean isAlteracao = this.dto.getId() > 0;
		return isAlteracao;
	}

	public String getListagemIndicacao() {
		return LISTAGEM_INDICACAO;
	}
	
	public String getTituloMigalha() {
		return isEventoTCC() ? "Indicar trabalhos de conclusão de destaque" : "Indicar produções intelectuais de destaque";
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

	public String getFiltroAplicado() {
		return filtroAplicado;
	}

	public void setFiltroAplicado(String filtroUsadoTemp) {
		if(this.filtroAplicado != null)
			this.filtroAplicado = "";
		if(filtroUsadoTemp != null)
				this.filtroAplicado = filtroUsadoTemp;
	}
	
}
