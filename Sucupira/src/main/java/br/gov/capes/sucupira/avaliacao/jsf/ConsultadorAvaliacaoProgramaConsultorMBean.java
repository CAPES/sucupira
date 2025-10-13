package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dao.EnvioColetaDao;
import br.gov.capes.sucupira.ppgcoleta.dao.RelatorioGeralEnvioColetaDao;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.ProcessadorRelatorioGeralEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.ProgramaRelatorioDto;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

@Named
@ConversationScoped
public class ConsultadorAvaliacaoProgramaConsultorMBean extends AbstractConsultadorAvaliacaoPrograma {
	
	private static final String TRANSACAO = "avaliacaoPrograma_acessarProgramas_gerenciar";
	
	private static final String LISTAGEM = "/avaliacao_programas/consulta/listaAvaliacaoProgramaConsultor";
	
	private static final String RELATORIO = "/avaliacao_programas/consulta/gerarRelatorio";
	
	@Inject
	private AvaliacaoProgramaDao dao;

	@EJB
	private ProcessadorRelatorioGeralEnvioColeta geradorRelatorioPdf;
	
	/** Usados na geração do pdf ou xls */
	private Future<SucupiraTempFile> result;
	private SucupiraTempFile arquivo;
	
	/** Indica a finalização do relatório e se houve algum erro */
	private boolean geracaoRelatorioFinalizada, erroGeracaoRelatorio;
	
	public String iniciarListagem(){
		checkTransacao(TRANSACAO);
		
		reset();
		
		iniciarConversacao();
		return redirect(LISTAGEM);
	}
	
	public String iniciarConsultaACoordArea() {
		reset();
		
		checkAreaAvaliacao = true;
		disabledAreaAvaliacao = true;
		areaAvaliacao = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
		
		iniciarConversacao();
		return redirect(LISTAGEM);
	}
	
	public String consultar() throws Exception{
		if(!consultarFiltros())
			return null;
				
		getPaginacao().setPaginaAtual(1);
		carregarDadosPeriodo();
		carregarDadosListagem();
		
		if (listaProgramas.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}

	private void carregarDadosPeriodo() {
		periodo.setCalendarioEventos(getDao(PeriodoAvaliacaoDao.class).findCalendarios(periodo.getId()));
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		long idConsultor = getUsuarioLogado().getId();
		listaProgramas = new ArrayList<AvaliacaoPrograma>();
		mapaColetaCalendario = new HashMap<Programa, Map<CalendarioEvento,Long>>();
		
		if (getModuloAtual() == Modulo.PORTAL_CONSULTOR) 
			listaProgramas = dao.findGeralByConsultor(idConsultor, idProgramaConsulta, nmProgramaConsulta, idIesConsulta, idAreaConConsulta, idAreaAvalConsulta, 
					idModalidadeConsulta, idTpSituacaoConsulta, idTpSituacaoAvalConsulta, periodo.getId(), getPaginacao());
		else if (getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA)
			listaProgramas = dao.findGeralByAreaAvaliacao(idAreaAvalConsulta, idProgramaConsulta, nmProgramaConsulta, idIesConsulta, idAreaConConsulta,
					idModalidadeConsulta, idTpSituacaoConsulta, idTpSituacaoAvalConsulta, periodo.getId(), getPaginacao());
			
		if (!listaProgramas.isEmpty()){
			List<Long> idProgramas = SucupiraUtil.getIdsObjetos(listaProgramas, "programa.id");
			List<Long> idCalendarios = SucupiraUtil.getIdsObjetos(periodo.getCalendarioEventos());
			mapaColetaCalendario = getDao(EnvioColetaDao.class).findIdEnvioHomologadoAgrupadoPorProgramaCalendario(idProgramas, idCalendarios);
		}
	}
	
	/**
	 * Informa a quantidade de fichas de avaliacao pci disponiveis
	 * @return
	 */
	public long getQtdAvaliacaoByArea(){
		long qtdAvaliacoes = 0;
		if (getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA) {
			areaAvaliacao = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
			qtdAvaliacoes = dao.findQtdAvaliacaoByArea(areaAvaliacao.getId());
		}
		
		return qtdAvaliacoes;
	}
	
	@Override
	public String cancelar() {
		finalizarConversacao();
		return super.cancelar();
	}
	
	/**
	 * Responsável por gerar o relatório pdf
	 * @return
	 * @throws Exception
	 */
	public String gerarRelatorio() throws Exception{
		
		iniciarConversacao();
		
		Long calendario = getParameterLong("calendario");
		Long programa = getParameterLong("programa");
		
		if (ValidatorUtil.isEmpty(calendario) || ValidatorUtil.isEmpty(programa))
			return null;

		ProgramaRelatorioDto programaRelDto = getDao(RelatorioGeralEnvioColetaDao.class).findProgramaByProgramaCalendario(calendario, programa);
		if(programaRelDto == null || programaRelDto.id == 0){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		result = geradorRelatorioPdf.gerarRelatorio(programaRelDto);
		resetArquivo();
		
		return RELATORIO;
	}
	
	/**
	 * Reseta o arquivo caso o mesmo exista e coloca para NULL a referência
	 */
	private void resetArquivo() {
		if(arquivo != null){
			if(arquivo.exists()){
				arquivo.delete();
			}
		}
		arquivo = null;
	}
	
	/**
	 * Verifica se o relatório ja está pronto
	 * 
	 * @return
	 * @throws Exception
	 */
	public boolean isRelatorioPronto() throws Exception{
		
		if(result.isDone()){
			
			geracaoRelatorioFinalizada = true;
			
			try {
				arquivo = result.get();
			} catch (Exception e) {
				erroGeracaoRelatorio = true;
				throw e;
			}
			
		}
		
		return geracaoRelatorioFinalizada;
	}
	
	/**
	 * Realiza o download para o usuário
	 * 
	 * @return
	 * @throws Exception
	 */
	public String realizarDownload() throws Exception{
		realizarDownloadArquivo(arquivo, "pdf", "relatorio_dados_enviados_coleta");
		finalizarConversacao();
		return null;
	}

	public boolean isErroGeracaoRelatorio() {
		return erroGeracaoRelatorio;
	}

	public void setErroGeracaoRelatorio(boolean erroGeracaoRelatorio) {
		this.erroGeracaoRelatorio = erroGeracaoRelatorio;
	}
	
}
