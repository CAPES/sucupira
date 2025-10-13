package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaItemValorProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

public class ProducaoDocenteRelatorioXLSBuilder extends AbstractXlsReportBuilder<PropostaDocente> {

	private Map<PropostaDocente, Map<SubtipoProducao, List<PropostaProducao>>> producoes; 
	private Map<Long, List<String>> autores;
	private Map<Long, Map<String, String>> detalhes;
	private Map<Long, VeiculoPublicacaoAdapter> veiculos;
	private PropostaPrograma proposta;
	private List<PropostaDocente> conteudo;
	private List<PropostaCurso> propCursos;
	
	public ProducaoDocenteRelatorioXLSBuilder(PropostaPrograma proposta, List<PropostaDocente> docentes, Map<PropostaDocente, Map<SubtipoProducao, List<PropostaProducao>>> producoes, 
			Map<Long, List<String>> autores, Map<Long, Map<String, String>> detalhes, Map<Long, VeiculoPublicacaoAdapter> veiculos, List<PropostaCurso> propCursos) throws DAOException {
		super();
		this.producoes = producoes;
		this.autores = autores;
		this.detalhes = detalhes;
		this.veiculos = veiculos;
		this.proposta = proposta;
		this.conteudo = docentes;
		this.propCursos = propCursos;
		
	}

	@Override
	public void buildHeader() {
		
		Workbook xls = getSheet().getWorkbook();
		
		Font fontTitulo = xls.createFont();
		fontTitulo.setBoldweight(Font.BOLDWEIGHT_BOLD);
		fontTitulo.setFontHeightInPoints((short) 14);
		CellStyle styleTitulo = xls.createCellStyle();
		styleTitulo.setFont(fontTitulo);
		styleTitulo.setAlignment(CellStyle.ALIGN_CENTER);
		
		Font font = xls.createFont();
		font.setBoldweight(Font.BOLDWEIGHT_BOLD);
		font.setFontHeightInPoints((short) 10);
		CellStyle style = xls.createCellStyle();
		style.setFont(font);
		
		Row cabecalho0 = getSheet().createRow(0);
		cabecalho0.createCell(0).setCellValue("Nº/Ano:");
		cabecalho0.getCell(0).setCellStyle(style);
		cabecalho0.createCell(1).setCellValue(proposta.getNumeroAno());
		Row cabecalho1 = getSheet().createRow(1);
		cabecalho1.createCell(0).setCellValue("Instituição de Ensino:");
		cabecalho1.getCell(0).setCellStyle(style);
		cabecalho1.createCell(1).setCellValue(proposta.getIntituicaoEnsino().getInstituicao().getNomeSigla());
		cabecalho1.createCell(2).setCellValue("Área de Avaliação:");
		cabecalho1.getCell(2).setCellStyle(style);
		cabecalho1.createCell(3).setCellValue(proposta.getAreaAvaliacao().getNome());
		Row cabecalho2 = getSheet().createRow(2);
		cabecalho2.createCell(0).setCellValue("Nome Programa:");
		cabecalho2.getCell(0).setCellStyle(style);
		cabecalho2.createCell(1).setCellValue(proposta.getDescricaoPrograma());
		
		String nivelCurso = "";
		
		for (PropostaCurso pc : propCursos){
			if (nivelCurso.equals(""))
				nivelCurso = String.valueOf(pc.getGrauAcademico().getIdentificadorLetra());
			else
				nivelCurso += "/" + String.valueOf(pc.getGrauAcademico().getIdentificadorLetra());
		}
		
		cabecalho2.createCell(2).setCellValue("Grau Acadêmico:");
		cabecalho2.getCell(2).setCellStyle(style);
		cabecalho2.createCell(3).setCellValue(nivelCurso);
		
		getSheet().createRow(3);
		
		Row titulo = getSheet().createRow(4);
		titulo.createCell(0).setCellValue("Produções Docentes Associadas a Proposta");
		titulo.getCell(0).setCellStyle(styleTitulo);
		titulo.setHeightInPoints(20);
		getSheet().addMergedRegion(new CellRangeAddress(4, 4, 0, 9));
		
		int i = 5;
		Row propostaHeader = getSheet().createRow(i++);

		propostaHeader.createCell(0).setCellValue("Docente");
		propostaHeader.createCell(1).setCellValue("Identificador");
		propostaHeader.createCell(2).setCellValue("Tipo Produção");
		propostaHeader.createCell(3).setCellValue("Subtipo Produção");
		propostaHeader.createCell(4).setCellValue("Título da Publicação");
		propostaHeader.createCell(5).setCellValue("Ano de Publicação");
		propostaHeader.createCell(6).setCellValue("ISSN");
		propostaHeader.createCell(7).setCellValue("Título do Periódico");
		propostaHeader.createCell(8).setCellValue("Estrato");
		propostaHeader.createCell(9).setCellValue("Co-autores");
		
	}

	@Override
	public void buildBody(ParametrosRelatorio parametros) {
		buildRows(conteudo);
		
	}

	@Override
	public void buildRow(PropostaDocente obj) {
			
		for ( Entry<SubtipoProducao,List<PropostaProducao>> entry : producoes.get(obj).entrySet()){
			
			for (PropostaProducao prod : entry.getValue()){
				int i =0;
				
				String[] propostaValor = new String[10];
				
				propostaValor[i++] =(obj.getPessoa().getNome());
				propostaValor[i++] = (obj.getPessoa().getIdentificador().getNumero());
				
				
				propostaValor[i++] = (entry.getKey().getTipo().getNome());
				propostaValor[i++] = (entry.getKey().getNome());
				propostaValor[i++] = (prod.getNome());
				propostaValor[i++] = String.valueOf(CalendarUtil.getAno(prod.getData()));
				
				
				String issn = " - ";
				String tituloVeiculo = " - ";
				String estrato = " - ";
				if (ValidatorUtil.isNotEmpty(prod.getItens())){
					PropostaItemValorProducao item = prod.getItens().get(0);
					VeiculoPublicacaoAdapter veiculo = veiculos.get(item.getId());
					
					issn = veiculo != null ? veiculo.getIdentificador().getCodigo() : " - ";
					tituloVeiculo = veiculo != null ? veiculo.getTitulo() : " - ";
					estrato = (veiculo != null && veiculo.getClassificacao().getEstrato() != null) ? veiculo.getClassificacao().getEstrato().getSigla() : " - ";
				}
				
				propostaValor[i++] = (issn);
				propostaValor[i++] = (tituloVeiculo);
				propostaValor[i++] = (estrato);
				
				String coautores = "-";
				if (autores.containsKey(prod.getId())){
					for (String autor : autores.get(prod.getId())){
						if (!StringUtil.toAscii(autor).equalsIgnoreCase(StringUtil.toAscii(obj.getPessoa().getNome()))){
							if (coautores.equals("-"))
								coautores = autor;
							else
								coautores += ", "+autor;
						}
					}
				}
				propostaValor[i++] = (coautores);
				addRow(propostaValor);
			}				
		}
	}
}
