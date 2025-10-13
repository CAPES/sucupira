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
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioEgressoConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioEgressoConferenciaDTO;

/**
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelConfEgresso extends ProcessadorRelatorioConferenciaExcel {
	
	private static final String NOME_RELATORIO_EGRESSOS = "Egressos";
	
	private static final String[] RELATORIOS_EXCEL = new String[] {
			NOME_RELATORIO_EGRESSOS
		}; 
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorio(int ano, long idPrograma, long idIes) throws IOException, InterruptedException, NegocioException{
		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_EGRESSOS);
			preencherPlanilhaDoRelatorioDeConferenciaDeEgressos(builder, planilha, ano, idPrograma, idIes);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}

	private void preencherPlanilhaDoRelatorioDeConferenciaDeEgressos(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes) {
		List<RegistroRelatorioEgressoConferenciaDTO> registros = getDao(RelatorioEgressoConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idIes);
		Collections.sort(registros);
		builder.addReport(planilha, new EgressoConferenciaXlsReportBuilder(registros));	
	}
	
	private class EgressoConferenciaXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioEgressoConferenciaDTO>{

		List<RegistroRelatorioEgressoConferenciaDTO> listaDTOs;
		
		public EgressoConferenciaXlsReportBuilder(List<RegistroRelatorioEgressoConferenciaDTO> listaDTOs) {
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
					"Identificador do Egresso",
					"Identificador da Pessoa do Egresso",
					"Nome do Egresso",
					"Tipo de Documento",
					"Número do Documento",
					"Data de Nascimento",
					"Gênero",
					"País",
					"Nacionalidade",
					"ORCID",
					"Abreviatura",
					"E-mail",
					"Nível Titulação",
					"Ano Titulação",
					"Área de Conhecimento Titulação",
					"País Titulação",
					"Sigla IES Titulação",
					"Nome IES Titulação");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioEgressoConferenciaDTO registro) {
			
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao().trim(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getIdEgresso(),
					registro.getIdPessoa(),
					registro.getNomeEgresso(),
					registro.getTipoDocumento(),
					registro.getNumeroDocumento(),
					registro.getDataNascimento(),
					registro.getGenero(),
					registro.getPais(),
					registro.getNacionalidade(),
					registro.getOrcid(),
					registro.getAbreviatura(),
					registro.getEmail(),
					registro.getTitulacao(),
					registro.getAnoTitulacao(),
					registro.getAreaConhecimentoTitulacao(),
					registro.getPaisTitulacao(),
					registro.getSiglaIesTitulacao(),
					registro.getNomeIesTitulacao());
					
		}
		
	}

	public List<String> getNomesDosRelatoriosEmExcel() {
		return Arrays.asList(RELATORIOS_EXCEL);
	}

	public Boolean preencherPlanilha(XlsReportBuilder builder, Sheet planilha, Integer ano, Long idIes, Long idPrograma) {
//		Date inicio = new Date(); 
//		System.out.println("Gerando relatório: " + planilha.getSheetName());
		if (NOME_RELATORIO_EGRESSOS.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeEgressos(builder, planilha, ano, idPrograma, idIes);
		}
//		Date fim = new Date();
//		System.out.println("Relatório Gerado em " + ((fim.getTime() - inicio.getTime()) / 1000) + " segundos: " + planilha.getSheetName());
		return true;
	}
	
}
