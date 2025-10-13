package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.inject.Inject;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueEgressoDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoEgressoDocumentoDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoAno;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueEgresso;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoEgressoDocumento;
import br.gov.capes.sucupira.classificacao_producao.dto.EgressoIndicacaoDto;
import br.gov.capes.sucupira.classificacao_producao.negocio.ProcessadorIndicacaoDestaqueEgresso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao.MigracaoProgramaDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDiscenteDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@SucupiraScoped
public class JustificativaIndicacaoEgressoMBean extends SucupiraMBean<IndicacaoDestaqueEgresso>{

	private static final long serialVersionUID = -440245654623736748L;

	private static final String TRANSACAO = "sucupira_indicacaoEgressoDestaque_gerenciar";
	
	private static final String LISTAGEM_INDICACAO = "/classificacao_producao/indicacao_egresso/formIndicacaoEgresso.xhtml";
	
	// 10 MB
	public static final long TAMANHO_MAXIMO_ANEXO = 10485760;
	
	public static final int QUANTIDADE_MAXIMA_POR_PERIODO = 5;

	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@Inject
	private IndicacaoDestaqueEgressoDao dao;
	
	@Inject
	private AddDiscenteDao addDiscenteDao;
	
	@Inject
	private EventoIndicacaoDestaqueDao daoEvento;
	
	@Inject
	private PortalColetaOnlineMBean portalColetaMBean;
	
	@EJB
	private ProcessadorIndicacaoDestaqueEgresso processador;
	
	@Inject
	private ArquivoMBean arquivoMBean;
	
	private IndicacaoDestaqueEgresso indicacao;
	
	private AddDiscente addDiscente;
	private EgressoIndicacaoDto egresso;
	private UploadedFile anexo;
	private Arquivo arquivo;
	
	private boolean visualizacao;
	
	private long periodoEgresso;
	private EventoIndicacaoAno eventoIndicacaoAno;
	private Long eventoId;
	private long idPessoa;
	
	private String filtroUsado;
	
	List<EgressoIndicacaoDto> listaIndicacoes;
	
	@PostConstruct
	public void init() throws NegocioException {
		if(getModuloAtual() != Modulo.PORTAL_COORDENADOR_AREA && getModuloAtual() != Modulo.PORTAL_CONSULTOR)
			SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());
				
		indicacao = new IndicacaoDestaqueEgresso();
		egresso = new EgressoIndicacaoDto();
		periodoEgresso = 0;
		
		eventoId = getParameterLong("idEvento");
		Long idAddDiscente = getParameterLong("idAddDiscente");
		Long indicacaoId = getParameterLong("idIndicacao");
		Long idAddDiscenteIndicado = getParameterLong("idAddDiscenteIndicado");
		Long idProgramaMigracao = getParameterLong("idProgramaMigracao");
		idPessoa = getParameterLong("idPessoa");
		
		setFiltroUsado(getCurrentRequest().getParameter("filtroUsado"));
		
		ProgramaInstituicaoEnsinoAdapter programaIes = portalColetaMBean.getProgramaIes();
		if(getModuloAtual() != Modulo.PORTAL_COORDENADOR_AREA && getModuloAtual() != Modulo.PORTAL_CONSULTOR) {
			if (ValidatorUtil.isEmpty(programaIes)
					|| ValidatorUtil.isEmpty(programaIes.getPrograma())
					|| ValidatorUtil.isEmpty(programaIes.getInstituicaoEnsino())) {
				throw new NegocioException("É necessário selecionar um Programa de Pós-Graduação para acessar a funcionalidade");
			}
		}
		
		if (ValidatorUtil.isNotEmpty(eventoId) && ValidatorUtil.isNotEmpty(idAddDiscente)) {
			
			daoEvento.checkExitencia(EventoIndicacaoDestaque.class, new Long(eventoId));
			
			List<AddDiscente> lista = addDiscenteDao.findByIds(Arrays.asList(idAddDiscente), false);
			if (ValidatorUtil.isNotEmpty(lista))
				addDiscente = lista.get(0);
			
			egresso.dominioToDto(addDiscente);
			
			indicacao.setAddDiscente(addDiscente);
			indicacao.setEventoIndicacao(new EventoIndicacaoDestaque());
			indicacao.getEventoIndicacao().setId(eventoId);
			indicacao.setPrograma(new Programa(programaIes.getPrograma().getId()));
			
			if(idProgramaMigracao != null && idProgramaMigracao > 0)
				indicacao.setPrograma(new Programa(idProgramaMigracao));
						
		} else if (ValidatorUtil.isNotEmpty(indicacaoId)) {
			
			visualizacao = isExisteParametro("visualizar");
			
			dao.checkExitencia(IndicacaoDestaqueEgresso.class, new Long(indicacaoId));
			
			indicacao = dao.findById(indicacaoId);
						
			List<AddDiscente> lista = addDiscenteDao.findByIds(Arrays.asList(idAddDiscenteIndicado), false);
			if (ValidatorUtil.isNotEmpty(lista))
				addDiscente = lista.get(0);
			
			indicacao.setAddDiscente(addDiscente);
			
			egresso.dominioToDto(addDiscente);
			
			IndicacaoEgressoDocumento documento = getDao(IndicacaoEgressoDocumentoDao.class).findByIndicacao(indicacaoId);
			
			if (ValidatorUtil.isNotEmpty(documento)) {
				arquivo = new Arquivo(documento.getIdDocumento());
				arquivo.setNome(documento.getNomeDocumento());
				documento.setArquivo(arquivo);
				indicacao.setDocumento(documento);
			}
		} else {
			throw new NegocioException("A operação não poderá ser executada.");
		}
	}
	
	public void removeAnexo() {
		this.anexo = null;
		this.arquivo = null;
		indicacao.setDocumento(null);
	}
	
	private boolean validate() {
		
		if (indicacao.getJustificativa() == null || indicacao.getJustificativa().trim().length() == 0) {
			addMensagemErro("Justificativa: Campo de preenchimento obrigatório.");
			return false;
		}

		if (!isAlteracao() && !validaMaximoEventoPeriodo()) {
//			if (eventoId == null || eventoId == 0 || periodoEgresso == 0)
			if (listaIndicacoes.size() >= QUANTIDADE_MAXIMA_POR_PERIODO)
				addMensagemErro("Já foi indicada a quantidade máxima de egressos para o período.");
			else {
				List<Long> programasOrigemMigracao = getDao(MigracaoProgramaDao.class).findProgramaOrigemByDestino(indicacao.getPrograma().getId());

				List<EgressoIndicacaoDto> egressos = dao.findIndicados(
						eventoId, 
						indicacao.getPrograma().getId(), 
						null, 
						null, 
						null, 
						null, 
						programasOrigemMigracao, 
						0); 
				
				int primeiroAno = 0;
				String nivel = "";
				for (EgressoIndicacaoDto item : egressos) {
					if ((primeiroAno==0 || primeiroAno>item.getAnoTitulacao()) && idPessoa==item.getIdPessoa()) {
						primeiroAno=item.getAnoTitulacao();
						nivel = item.getNivel();
					}
				}
				if (primeiroAno==0) {
					return true;
				}
				addMensagemErro("O egresso já foi destacado no nível " + nivel + ", ano base "+primeiroAno+".");
				
			}
			return false;
		}

		if (!isAlteracao() && !validaMaximoIndicacoesMesmoEgressoPorPrograma()) {
//			addMensagemErro("O egresso "+ egresso.getNome() +" já foi indicado com destaque.");
			List<Long> programasOrigemMigracao = getDao(MigracaoProgramaDao.class).findProgramaOrigemByDestino(indicacao.getPrograma().getId());

			List<EgressoIndicacaoDto> egressos = dao.findIndicados(
					eventoId, 
					indicacao.getPrograma().getId(), 
					null, 
					null, 
					null, 
					null, 
					programasOrigemMigracao, 
					0); 
			
			int primeiroAno = 0;
			String nivel = "";
			for (EgressoIndicacaoDto item : egressos) {
				if ((primeiroAno==0 || primeiroAno>item.getAnoTitulacao()) && idPessoa==item.getIdPessoa()) {
					primeiroAno=item.getAnoTitulacao();
					nivel = item.getNivel();
				}
			}
			if (primeiroAno==0) {
				return true;
			}
			addMensagemErro("O egresso já foi destacado no nível " + nivel + ", ano base "+primeiroAno+".");			
			return false;
		}

			return true;
	}
	
	public String cadastrar() throws NegocioException, DAOException {
		
		if (!validate())
            return null;
		
		processador.cadastrar(indicacao);
		ListaMensagemUtil.addMensagemSucesso("A indicação do egresso " + getEgresso().getNome() + " como destaque foi realizada com sucesso");
		
		return LISTAGEM_INDICACAO;
	}
	
	public String anexarDocumento() throws DAOException, IOException, SQLException, ServicoDocumentosException {
		
		// 10 MB
		if (anexo != null && anexo.getSize() > TAMANHO_MAXIMO_ANEXO) {
			addMensagemErro("Não é possível anexar um arquivo cujo tamanho seja superior a 10 MB");
			return null;
		}			
		
		if (!arquivoMBean.validateDocumento(anexo))
			return null;
		
		IndicacaoEgressoDocumento documento = new  IndicacaoEgressoDocumento();
		
		documento.setArquivo(new Arquivo(anexo));
		
		String extensao = documento.getArquivo().getExtensao();
        
		if (!extensao.equalsIgnoreCase("doc") && !extensao.equalsIgnoreCase("docx") && !extensao.equals("xls") && !extensao.equals("xlsx") &&
                !extensao.equalsIgnoreCase("odt") && !extensao.equalsIgnoreCase("pdf")) {
            addMensagemErro("Não é possível anexar este arquivo. Extensão inválida.");
            return null;
        }
		
		documento.setNomeDocumento(documento.getArquivo().getNome());
		indicacao.setDocumento(documento);
		
		arquivo = documento.getArquivo();
		
		return null;
	}

	public boolean isAlteracao() {
		return !isVisualizacao() && indicacao.getId() > 0;
	}
	
	private boolean validaMaximoEventoPeriodo() {
		long idEvento = indicacao.getEventoIndicacao().getId();
		List<Long> idsProgramasMigrados = getDao(MigracaoProgramaDao.class).findProgramaOrigemByDestino(getUsuarioLogado().getPrograma().getId());

		periodoEgresso = 0;
		List<EventoIndicacaoAno> periodosAnos = dao.findByField(EventoIndicacaoAno.class, "evento.id", idEvento, "anoBase", "DESC");
		for (EventoIndicacaoAno p : periodosAnos) {
			if (p.getAnoBase() == CalendarUtil.getAno(indicacao.getAddDiscente().getDataSituacao())) {
				periodoEgresso = p.getPeriodo();
				eventoIndicacaoAno = p;
				break;
			}
		}

		List<EgressoIndicacaoDto> indicacoes = dao.findIndicados(idEvento, getUsuarioLogado().getPrograma().getId(), new ArrayList<Long>(){{add(periodoEgresso);}}  , null, null, null, idsProgramasMigrados, 0);
		listaIndicacoes = indicacoes;
		
		return ValidatorUtil.isEmpty(indicacoes) || indicacoes.size() < QUANTIDADE_MAXIMA_POR_PERIODO;
	}

	private boolean validaMaximoIndicacoesMesmoEgressoPorPrograma() {
		long idEvento = indicacao.getEventoIndicacao().getId();
		List<Long> idsProgramasMigrados = getDao(MigracaoProgramaDao.class).findProgramaOrigemByDestino(getUsuarioLogado().getPrograma().getId());

		List<EgressoIndicacaoDto> indicacoes = dao.findIndicados(idEvento, getUsuarioLogado().getPrograma().getId(), null , null, null, null , idsProgramasMigrados, egresso.getIdPessoa());

		return ValidatorUtil.isEmpty(indicacoes);
	}
	
	private String getStringAnos(List<Integer> listaAnos) {
		
		if (listaAnos.size() == 0)
			return null;
		
		if (listaAnos.size() == 1)
			return listaAnos.get(0).toString();
		
		List<Integer> anos = new ArrayList<Integer>();
		for (Integer ano : listaAnos)
			if (!anos.contains(ano))
				anos.add(ano);
		
		String str = "";
		
		Collections.sort(anos);
		
		if (anos.size() == 0)
			return null;
		
		if (anos.size() == 1)
			return listaAnos.get(0).toString();
		
		for (Integer ano : anos) {
			if (ano == anos.get(anos.size()-1))
				str += " e " + ano;
			else if (ano == anos.get(0))
				str += ano;
			else
				str += ", " + ano;
		}
			
		
		return str;		
	}

	public String getListagemIndicacao() {
		return LISTAGEM_INDICACAO;
	}
	
	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	public IndicacaoDestaqueEgresso getIndicacao() {
		return indicacao;
	}

	public void setIndicacao(IndicacaoDestaqueEgresso indicacao) {
		this.indicacao = indicacao;
	}

	public AddDiscente getAddDiscente() {
		return addDiscente;
	}

	public void setAddDiscente(AddDiscente addDiscente) {
		this.addDiscente = addDiscente;
	}

	public EgressoIndicacaoDto getEgresso() {
		return egresso;
	}

	public void setEgresso(EgressoIndicacaoDto egresso) {
		this.egresso = egresso;
	}

	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}

	public boolean isVisualizacao() {
		return visualizacao;
	}

	public String getFiltroUsado() {
		return filtroUsado;
	}


	public void setFiltroUsado(String filtroUsadoTemp) {
		if(this.filtroUsado != null)
			this.filtroUsado = "";
		if(filtroUsadoTemp != null)
			this.filtroUsado = filtroUsadoTemp;
			
	}

	public void setVisualizacao(boolean visualizacao) {
		this.visualizacao = visualizacao;
	}
	public static String retiraCaracteres(String palavra) {
		palavra.replaceAll("[", "").replaceAll("]", "");
		return palavra.replaceAll("[", "").replaceAll("]", "");
	}

	
	
}
