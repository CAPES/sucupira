package br.gov.capes.sucupira.pcn.relatorio;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.apache.poi.ss.usermodel.Sheet;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.report.xls.XlsReportBuilder;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * Entidade responsável pela geração de relatório de propostas de programa em formato XLS
 * 
 * @author Taeko Elias
 *
 */
public class RelatorioPropostaProgramaXLS{

	public static final long RELATORIO_DADOS_GERAIS_DOCENTE = 1;
	public static final long RELATORIO_PRODUCAO_DOCENTE_COMPARATIVO = 2;
	public static final long RELATORIO_PRODUCAO_DOCENTE_RECENTE_BIBLIOGRAFICA = 3;
	public static final long RELATORIO_PRODUCAO_DOCENTE_RECENTE_TECNICA = 4;
	public static final long RELATORIO_PRODUCAO_DOCENTE_RECENTE_ARTISTICA = 5;
	public static final long RELATORIO_ATUACAO_DOCENTE = 6;
	public static final long RELATORIO_PRODUCOES_DOCENTE = 7;
	
	private XlsReportBuilder xlsBuilder;
	
	private PropostaPrograma proposta;
	
	public RelatorioPropostaProgramaXLS(PropostaPrograma proposta) {
		this.proposta = proposta;
		xlsBuilder = new XlsReportBuilder();
	}
	
	public <T extends AbstractXlsReportBuilder<?>> void addReport(String sheetName, T relatorio) {
		Sheet planilha = xlsBuilder.createSheet(sheetName);
		xlsBuilder.addReport(planilha, new CabecalhoReport(proposta));
		xlsBuilder.addReport(planilha, relatorio);
	}
	
	public SucupiraTempFile finish() throws IOException {
		return xlsBuilder.finish();
	}
	
	/**
	 * Método responsável pelo retorno dos tipos de relatório em formato xls
	 * 
	 * @return
	 */
	public static Map<Long,String> getTiposRelatorioXLS(){

		Map<Long,String> tipos = new HashMap<Long,String>();
		tipos.put(RELATORIO_DADOS_GERAIS_DOCENTE, "Dados Gerais do Docente");
		tipos.put(RELATORIO_PRODUCAO_DOCENTE_COMPARATIVO, "Quantitativo de Produções Docente - Comparativo");
		tipos.put(RELATORIO_PRODUCAO_DOCENTE_RECENTE_BIBLIOGRAFICA, "Quantitativo de Produções Docente Recentes - Bibliografica");
		tipos.put(RELATORIO_PRODUCAO_DOCENTE_RECENTE_TECNICA, "Quantitativo de Produções Docente Recentes - Técnica");
		tipos.put(RELATORIO_PRODUCAO_DOCENTE_RECENTE_ARTISTICA, "Quantitativo de Produções Docente Recentes - Artística");
		tipos.put(RELATORIO_ATUACAO_DOCENTE, "Atuação Docente em Outras Propostas e Programas");
		tipos.put(RELATORIO_PRODUCOES_DOCENTE, "Produções Docente Associado a Proposta");
		
		return tipos;
		
	}

	/**
	 * Classe responsável na construção do cabeçalho do relatório
	 */
	private class CabecalhoReport extends AbstractXlsReportBuilder<PropostaPrograma>{
		
		private PropostaPrograma proposta;
		
		public CabecalhoReport(PropostaPrograma proposta) {
			this.proposta = proposta;
		}
		
		@Override
		public void buildHeader() {
			
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			buildRow(proposta);			
		}

		@Override
		public void buildRow(PropostaPrograma obj) {
			String numAno = ValidatorUtil.isNotEmpty(proposta.getNumeroAno()) ? proposta.getNumeroAno() : "-";
			String ies = ValidatorUtil.isNotEmpty(proposta.getIntituicaoEnsino().getInstituicao()) ? proposta.getIntituicaoEnsino().getInstituicao().getNomeSigla() : "-";
			String nmPrograma = ValidatorUtil.isNotEmpty(proposta.getDescricaoPrograma()) ? proposta.getDescricaoPrograma() : "-";
			String coord = ValidatorUtil.isNotEmpty(proposta.getPessoa()) ? proposta.getPessoa().getNomeCpf() : "-";
			String area = ValidatorUtil.isNotEmpty(proposta.getAreaAvaliacao()) ? proposta.getAreaAvaliacao().getNome().trim() : "-";
			String basica = ValidatorUtil.isNotEmpty(proposta.getAreaConhecimento()) ? proposta.getAreaConhecimento().getNome().trim() : "-";
			String modal = ValidatorUtil.isNotEmpty(proposta.getModalidade()) ? proposta.getModalidade().getNome() : "-";
			
			addRow("Número/Ano: "+numAno);
			addRow("Instituição de Ensino: "+ies);
			addRow("Nome do Programa: "+nmPrograma);
			addRow("Coordenador: "+coord);
			addRow(new Object[]{"Área de Avaliação: "+area, "Área Básica: "+ basica});
			addRow("Modalidade: "+modal);
			addRow("");
		}
		
	}

}
