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
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioParticipanteExternoConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioParticipanteExternoConferenciaDTO;

/**
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelConfParticipanteExterno extends ProcessadorRelatorioConferenciaExcel {
	
	private static final String NOME_RELATORIO_PARTICIPANTE = "Participante Externo";
	
	private static final String[] RELATORIOS_EXCEL = new String[] {
			NOME_RELATORIO_PARTICIPANTE
		}; 
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorio(int ano, long idPrograma, long idIes) throws IOException, NegocioException, InterruptedException{

		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_PARTICIPANTE);
			preencherPlanilhaDoRelatorioDeConferenciaDeParticipantes(builder, planilha, ano, idPrograma, idIes);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeParticipantes(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes) {
		List<RegistroRelatorioParticipanteExternoConferenciaDTO> registros = getDao(RelatorioParticipanteExternoConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idIes);
		Collections.sort(registros);
		builder.addReport(planilha, new ParticipanteExternoConferenciaXlsReportBuilder(registros));	
	}
	
	private class ParticipanteExternoConferenciaXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioParticipanteExternoConferenciaDTO>{

		List<RegistroRelatorioParticipanteExternoConferenciaDTO> listaDTOs;
		
		public ParticipanteExternoConferenciaXlsReportBuilder(List<RegistroRelatorioParticipanteExternoConferenciaDTO> listaDTOs) {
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
					"Identificador da Pessoa do Participante",
					"Identificador do Participante",
					"Nome do Participante",
					"Tipo de Documento",
					"Número do Documento",
					"ORCID",
					"E-mail",
					"Abreviatura",
					"Data de Nascimento",
					"Gênero",
					"País",
					"Nacionalidade",
					"País da Instituição de Origem",
					"Instituição de Origem",
					"Tipos de Participação",
					"Nível Titulação",
					"Área de Conhecimento Titulação",
					"Nome IES Titulação",
					"Ano Titulação",
					"País Titulação");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioParticipanteExternoConferenciaDTO registro) {
			
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getIdPessoa(),
					registro.getIdParticipanteExterno(),
					registro.getNomeParticipanteExterno(),
					registro.getTipoDocumento(),
					registro.getNumeroDocumento(),
					registro.getOrcid(),
					registro.getEmail(),
					registro.getAbreviatura(),
					registro.getDataNascimento(),
					registro.getGenero(),
					registro.getPais(),
					registro.getNacionalidade(),
					registro.getPaisInstituicaoOrigem(),
					registro.getNomeInstituicaoOrigem(),
					registro.getTiposParticipacao(),
					registro.getTitulacao(),
					registro.getAreaConhecimentoTitulacao(),
					registro.getNomeIesTitulacao(),
					registro.getAnoTitulacao(),
					registro.getPaisTitulacao());
					
		}
		
	}
	
	public List<String> getNomesDosRelatoriosEmExcel() {
		return Arrays.asList(RELATORIOS_EXCEL);
	}

	public Boolean preencherPlanilha(XlsReportBuilder builder, Sheet planilha, Integer ano, Long idIes, Long idPrograma) {
//		Date inicio = new Date(); 
//		System.out.println("Gerando relatório: " + planilha.getSheetName());
		if (NOME_RELATORIO_PARTICIPANTE.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeParticipantes(builder, planilha, ano, idPrograma, idIes);
		}
//		Date fim = new Date();
//		System.out.println("Relatório Gerado em " + ((fim.getTime() - inicio.getTime()) / 1000) + " segundos: " + planilha.getSheetName());
		return true;
	}
	
}
