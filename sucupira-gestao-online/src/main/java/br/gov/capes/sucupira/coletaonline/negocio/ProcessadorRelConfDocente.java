package br.gov.capes.sucupira.coletaonline.negocio;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Future;

import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

import org.apache.poi.ss.usermodel.Sheet;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.report.xls.XlsReportBuilder;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioDocenteConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioDocenteConferenciaDTO;

/**
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelConfDocente extends ProcessadorRelatorioConferenciaExcel {
	
	private static final String NOME_RELATORIO_DOCENTES = "Docentes";
	
	private static final String[] RELATORIOS_EXCEL = new String[] {
			NOME_RELATORIO_DOCENTES
		}; 
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorio(int ano, long idPrograma, long idIes) throws IOException, InterruptedException, NegocioException{
		
		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_DOCENTES);
			preencherPlanilhaDoRelatorioDeConferenciaDeDocentes(builder, planilha, ano, idPrograma, idIes);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeDocentes(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes) {
		List<RegistroRelatorioDocenteConferenciaDTO> registros = getDao(RelatorioDocenteConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idIes);
		Collections.sort(registros);
		builder.addReport(planilha, new DocenteConferenciaXlsReportBuilder(registros));	
	}

	private class DocenteConferenciaXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioDocenteConferenciaDTO>{

		List<RegistroRelatorioDocenteConferenciaDTO> listaDTOs;
		
		public DocenteConferenciaXlsReportBuilder(List<RegistroRelatorioDocenteConferenciaDTO> listaDTOs) {
			this.listaDTOs = listaDTOs;
		}

		@Override
		public void buildHeader() {
			addRow( "Identificador do PPG",
					"Código do PPG",
					"Nome do PPG",
					"Área de Avaliação",
					"IES Sigla",
					"IES Nome",
					"Identificador do Docente",
					"Identificador da Pessoa",
					"Nome Docente",
					"Tipo de documento",
					"Número do documento",
					"Número do currículo Lattes",
					"Tipo vínculo",
					"Regime de Trabalho",
					"Data de Admissão",
					"Data de Desligamento",
					"Categoria",
					"Início da Categoria",
					"Fim da Categoria",
					"Carga Horária PG (Semanal)",
					"IES Sigla do Docente",
					"IES Nome do Docente",
					"Tipo de Bolsa CNPq",
					"Modalidade da Bolsa CNPq",
					"Categoria da Bolsa CNPq",
					"País",
					"Nacionalidade",
					"Data de Nascimento",
					"E-mail",
					"ORCID",
					"Abreviatura",
					"Titulação",
					"Ano Titulação",
					"Área de Conhecimento Titulação",
					"País da IES da Titulação",
					"IES Sigla da Titulação",
					"IES Nome da Titulação",
					"Orientações de Mestrado",
					"Orientações de Doutorado",
					"Coorientações de Mestrado",
					"Coorientações de Doutorado",
					"Orientações de Monografia",
					"Número de Disciplinas da Graduação",
					"Orientações de Iniciação Científica",
					"Orientações de Tutoria",
					"Carga Horária na Graduação (Anual)",
					"Orientações Externas de Mestrado",
					"Orientações Externas de Mestrado Profissional",
					"Orientações Externas de Doutorado",
					"Orientações Externas de Doutorado Profissional",
					"Coorientações Externas de Mestrado",
					"Coorientações Externas de Mestrado Profissional",
					"Coorientações Externas de Doutorado",
					"Coorientações Externas de Doutorado Profissional",
					"Quantidade de Afastamento(s) no Ano",
					"Último Afastamento Motivo",
					"Último Afastamento Início",
					"Último Afastamento Fim",
					"Possui vínculo com PCI?"
					);
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioDocenteConferenciaDTO registro) {
			
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao().trim(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getIdDocente(),
					registro.getIdPessoa(),
					registro.getNomeDocente(),
					registro.getTipoDocumento(),
					registro.getNumeroDocumento(),
					registro.getNumeroCurriculoLattes(),
					registro.getTipoVinculoEmpregaticio(),
					registro.getRegimeTrabalho(),
					registro.getDataAdmissao(),
					registro.getDataDesligamento(),
					registro.getCategoria(),
					registro.getInicioCategoria(),
					registro.getFimCategoria(),
					registro.getCargaHorariaSemanalPrograma(),
					registro.getSiglaIesDocente(),
					registro.getNomeIesDocente(),
					registro.getTipoBolsaCNPq(),
					registro.getModalidadeBolsaCNPq(),
					registro.getCategoriaBolsaCNPq() == null ? "" : registro.getCategoriaBolsaCNPq().trim(),
					registro.getPais(),
					registro.getNacionalidade(),
					registro.getDataNascimento(),
					registro.getEmail(),
					registro.getOrcid(),
					registro.getAbreviatura(),
					registro.getTitulacao(),
					registro.getAnoTitulacao(),
					registro.getAreaConhecimentoTitulacao(),
					registro.getPaisTitulacao(),
					registro.getSiglaIesTitulacao(),
					registro.getNomeIesTitulacao(),
					registro.getQuantidadeOrientacoesMestrado(),
					registro.getQuantidadeOrientacoesDoutorado(),
					registro.getQuantidadeCoorientacoesMestrado(),
					registro.getQuantidadeCoorientacoesDoutorado(),
					registro.getQuantidadeOrientacoesMonografia(),
					registro.getNumeroDisciplinasGraduacao(),
					registro.getQuantidadeOrientacoesIniciacaoCientifica(),
					registro.getQuantidadeOrientacoesTutoria(),
					registro.getCargaHorariaAnualGraduacao(),
					registro.getQuantidadeOrientacoesExternasMestrado(),
					registro.getQuantidadeOrientacoesExternasMestradoProfissional(),
					registro.getQuantidadeOrientacoesExternasDoutorado(),
					registro.getQuantidadeOrientacoesExternasDoutoradoProfissional(),
					registro.getQuantidadeCoorientacoesExternasMestrado(),
					registro.getQuantidadeCoorientacoesExternasMestradoProfissional(),
					registro.getQuantidadeCoorientacoesExternasDoutorado(),
					registro.getQuantidadeCoorientacoesExternasDoutoradoProfissional(),
					registro.getQuantidadeAfastamento(),
					registro.getMotivoAfastamento(),
					registro.getDataInicioAfastamento(),
					registro.getDataFimAfastamento(),
					registro.getPossuiVinculoPCI()
					);
			}

	}
	
	public List<String> getNomesDosRelatoriosEmExcel() {
		return Arrays.asList(RELATORIOS_EXCEL);
	}

	public Boolean preencherPlanilha(XlsReportBuilder builder, Sheet planilha, Integer ano, Long idIes, Long idPrograma) {
//		Date inicio = new Date(); 
//		System.out.println("Gerando relatório: " + planilha.getSheetName());
		if (NOME_RELATORIO_DOCENTES.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeDocentes(builder, planilha, ano, idPrograma, idIes);
		}
//		Date fim = new Date();
//		System.out.println("Relatório Gerado em " + ((fim.getTime() - inicio.getTime()) / 1000) + " segundos: " + planilha.getSheetName());
		return true;
	}
	
}
