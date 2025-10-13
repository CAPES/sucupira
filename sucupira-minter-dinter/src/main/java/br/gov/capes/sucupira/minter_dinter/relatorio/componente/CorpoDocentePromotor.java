package br.gov.capes.sucupira.minter_dinter.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteMinterDinter;

public class CorpoDocentePromotor extends AbstractComponentSucupiraReport {

	private List<DocenteMinterDinter> docentes;
	
	public CorpoDocentePromotor(List<DocenteMinterDinter> docentes) {
		super();
		this.docentes = docentes;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloSecao("CORPO DOCENTE PROMOTOR");
		addSubTopicoSecao("Corpo Docente - Titulação e Vínculo");
		
		List<Object[]> content = getPreenchimento();
		
		addTabelaAgrupada(indicesTabela(), ValidatorUtil.isEmpty(content) ? new ArrayList<Object[]>(): content);
		addQuebraPagina();
	}

	private LinkedHashMap<String,String[]> indicesTabela(){
		LinkedHashMap<String,String[]> indices = new LinkedHashMap<String, String[]>();
		indices.put("Dados Pessoais", new String[]{"Nome","E-mail","Abreviatura(s)"});
		indices.put("Vínculo", new String[]{"Categoria no Programa","Horas Dedicação Semanal Instituição","Horas Dedicação Semanal Programa","Instituição"});
		indices.put("Titulação", new String[]{"Nível","Ano","País","Instituição","Área"});
		
		return indices;
	}
	
	private List<Object[]> getPreenchimento(){
		List<Object[]> ds = new ArrayList<Object[]>();
		
		for (DocenteMinterDinter doc : docentes){
			
			String nomeDoc = doc.getPessoaFisica().getNmPessoa();
			String emailDoc = doc.getPessoaFisica().getEmail();
			String abreviaturaDoc = " - ";
			if(ValidatorUtil.isNotEmpty(((PessoaFisica) doc.getPessoaFisica()).getNomesAbreviados()))
				abreviaturaDoc = ((PessoaFisica) doc.getPessoaFisica()).getNomesAbreviados().get(0).getNmAbreviadoAbnt();
			String categoriaDoc = " - ";
			if (doc.getComplemento() != null && doc.getComplemento().getCategoria() != null)
				categoriaDoc = doc.getComplemento().getCategoria().getDenominacao().substring(0, 5).concat(".");
			long iesHorasDoc = doc.getQtHorasIes();
			long programaHorasDoc = doc.getQtHorasPrograma();
			String iesVinculoDoc = doc.getIes().getSgInstituicaoEnsino();
			
			String nivelDoc = " - ";
			Object dataDoc = " - ";
			String paisDoc = " - ";
			String iesTituloDoc = " - ";
			String areaTituloDoc = " - ";

			if (ValidatorUtil.isNotEmpty(doc.getComplemento())){
				nivelDoc = (doc.getComplemento().getGrauTitulo() != null ? doc.getComplemento().getGrauTitulo().getDenominacao() : " - ");
				dataDoc = (doc.getComplemento().getDataTitulo() != null ? CalendarUtil.getAno(doc.getComplemento().getDataTitulo()) : " - ");
				paisDoc = (doc.getComplemento().getPaisTitulo() != null ? doc.getComplemento().getPaisTitulo().getNmPais() : " - ");
				iesTituloDoc = (doc.getComplemento().getInstituicaoTitulo() != null ? doc.getComplemento().getInstituicaoTitulo().getNmPessoa() : " - ");
				areaTituloDoc = (doc.getComplemento().getAreaTitulo() != null ? doc.getComplemento().getAreaTitulo().getNome() : " - ");
			}
			
			ds.add(new Object[]{nomeDoc, emailDoc, abreviaturaDoc, categoriaDoc, iesHorasDoc, programaHorasDoc, iesVinculoDoc, 
					nivelDoc, dataDoc, paisDoc, iesTituloDoc, areaTituloDoc});
			
		}
		
		return ds;
	}
	
}
