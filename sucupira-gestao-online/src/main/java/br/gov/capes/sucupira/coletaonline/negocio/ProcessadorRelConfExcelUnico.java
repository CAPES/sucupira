package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;

import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

import org.apache.poi.ss.usermodel.Sheet;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.report.xls.XlsReportBuilder;
import br.gov.capes.sucupira.coletaonline.relatorios.jsf.TemplateRelatorioProgramaMBean;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelConfExcelUnico extends ProcessadorSucupira {
	
	@EJB
	private ProcessadorRelConfDocente processadorRelatorioDocente;
	
	@EJB
	private ProcessadorRelConfDiscente processadorRelatorioDiscente;
	
	@EJB
	private ProcessadorRelConfEgresso processadorRelatorioEgresso;
	
	@EJB
	private ProcessadorRelConfPosDoc processadorRelatorioPosDoc;
	
	@EJB
	private ProcessadorRelConfParticipanteExterno processadorRelatorioParticipante;
	
	@EJB
	private ProcessadorRelConfTurma processadorRelatorioTurma;
	
	@EJB
	private ProcessadorRelConfDisciplina processadorRelatorioDisciplina;
	
	@EJB
	private ProcessadorRelConfProjetoPesquisa processadorRelatorioProjetoPesquisa;
	
	@EJB
	private ProcessadorRelConfTrabalhoConclusao processadorRelatorioTrabalhoConclusao;
	
	@EJB
	private ProcessadorRelConfProducaoIntelectual processadorRelatorioProducaoIntelectual;
	
	@EJB
	private ProcessadorRelConfLinhaPesquisa processadorRelatorioLinhaPesquisa;
	
	@Asynchronous
	public Future<SucupiraTempFile> processarExcelUnicoDoPrograma(List<Integer> relatoriosComExcel, ProgramaInstituicaoEnsino programaIes, boolean isModuloProReitor, boolean todosProgramas, final Integer ano) throws InterruptedException, NegocioException {
		return new AsyncResult<SucupiraTempFile>(criarXls(relatoriosComExcel, programaIes, isModuloProReitor, todosProgramas, ano));
	}

	private SucupiraTempFile criarXls(List<Integer> relatoriosComExcel, ProgramaInstituicaoEnsino programaIes, boolean isModuloProReitor, boolean todosProgramas, final Integer ano) throws InterruptedException, NegocioException {
		SucupiraTempFile xls = null;
		try {
			final XlsReportBuilder builder = new XlsReportBuilder();
			
			Map<Integer, List<Sheet>> planilhasPorBean = adicionarPlanilhasVaziasAoRelatorio(builder, relatoriosComExcel);
			int quantidadeRelatorios = contarRelatorios(planilhasPorBean);
			ExecutorService executor = Executors.newFixedThreadPool(quantidadeRelatorios);
	        List<FutureTask<Boolean>> taskList = new ArrayList<FutureTask<Boolean>>();
	        
	        final long idIes = programaIes.getInstituicaoEnsino().getId();
			final long idPrograma = todosProgramas && isModuloProReitor ? 0 : programaIes.getPrograma().getId();
	        
	        for (final Integer chaveProcessador : planilhasPorBean.keySet()) {
				for (final Sheet planilha : planilhasPorBean.get(chaveProcessador)) {
					
					FutureTask<Boolean> futureTask = new FutureTask<Boolean>(new Callable<Boolean>() {
						@Override
						public Boolean call() {
							return ((ProcessadorRelatorioConferenciaExcel) getProcessadorDeRelatorio(chaveProcessador)).preencherPlanilha(builder, planilha, ano, idIes, idPrograma);
						}
					});
					taskList.add(futureTask);
					executor.execute(futureTask);
				}
			}
	        
	        for (int j = 0; j < quantidadeRelatorios; j++) {
	            FutureTask<Boolean> futureTask = taskList.get(j);
	            Boolean resultado = futureTask.get();
	            if (resultado == null || !futureTask.get()) {
	            	System.out.println("Relatório não executado");
	            }
	        }
	        
			xls = builder.finish();
			executor.shutdown();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return xls;
	}

	private int contarRelatorios(Map<Integer, List<Sheet>> planilhasPorBean) {
		int quantidade = 0;
		for (Integer chaveMBean : planilhasPorBean.keySet()) {
			quantidade += planilhasPorBean.get(chaveMBean).size();
		}
		return quantidade;
	}

	private Map<Integer, List<Sheet>> adicionarPlanilhasVaziasAoRelatorio(XlsReportBuilder builder, List<Integer> relatoriosComExcel) {
		Map<Integer, List<Sheet>> planilhasPorBean = new LinkedHashMap<>();
		for (Integer chaveProcessador : relatoriosComExcel) {
			ProcessadorSucupira mbean = getProcessadorDeRelatorio(chaveProcessador);
			if (mbean instanceof ProcessadorRelatorioConferenciaExcel) {
				List<String> nomesRelatorios = ((ProcessadorRelatorioConferenciaExcel) mbean).getNomesDosRelatoriosEmExcel();
				if (nomesRelatorios != null && !nomesRelatorios.isEmpty()) {
					if (!planilhasPorBean.containsKey(chaveProcessador)) {
						planilhasPorBean.put(chaveProcessador, new ArrayList<Sheet>());
					}
					for (String nomeRelatorio : nomesRelatorios) {
						planilhasPorBean.get(chaveProcessador).add(builder.createSheet(nomeRelatorio));
					}
				}
			}
		}
		return planilhasPorBean;
	}
	
	private ProcessadorSucupira getProcessadorDeRelatorio(int chaveProcessador) {
		if (TemplateRelatorioProgramaMBean.DOCENTE == chaveProcessador) {
			return processadorRelatorioDocente;
		} else if (TemplateRelatorioProgramaMBean.DISCENTE == chaveProcessador) {
			return processadorRelatorioDiscente;
		} else if (TemplateRelatorioProgramaMBean.EGRESSO == chaveProcessador) {
			return processadorRelatorioEgresso;
		} else if (TemplateRelatorioProgramaMBean.POS_DOC == chaveProcessador) {
			return processadorRelatorioPosDoc;
		} else if (TemplateRelatorioProgramaMBean.PARTICIPANTE_EXTERNO == chaveProcessador) {
			return processadorRelatorioParticipante;
		} else if (TemplateRelatorioProgramaMBean.TURMA == chaveProcessador) {
			return processadorRelatorioTurma;
		} else if (TemplateRelatorioProgramaMBean.DISCIPLINA == chaveProcessador) {
			return processadorRelatorioDisciplina;
		} else if (TemplateRelatorioProgramaMBean.PROJETO_PESQUISA == chaveProcessador) {
			return processadorRelatorioProjetoPesquisa;
		} else if (TemplateRelatorioProgramaMBean.TRABALHO_CONCLUSAO == chaveProcessador) {
			return processadorRelatorioTrabalhoConclusao;
		} else if (TemplateRelatorioProgramaMBean.PRODUCAO_INTELECTUAL == chaveProcessador) {
			return processadorRelatorioProducaoIntelectual;
		} else if (TemplateRelatorioProgramaMBean.LINHA_PESQUISA == chaveProcessador) {
			return processadorRelatorioLinhaPesquisa;
		}
		return null;
	}
	
}
