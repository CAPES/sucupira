package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocenteDisciplina;

/**
 * Classe responsável na criação da estrutura do relatório referente a Disciplina 
 * 
 * @author Taeko Elias
 *
 */
public class DisciplinasRelatorioBuilder extends AbstractComponentSucupiraReport {
	
	private List<PropostaDisciplina> conteudo;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param map
	 */
	public DisciplinasRelatorioBuilder(List<PropostaDisciplina> conteudo) {
		this.conteudo = conteudo;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		if (ValidatorUtil.isNotEmpty(conteudo)) {
			addSubTopicoSecao("Disciplina(s) do Curso");
			for (PropostaDisciplina disciplina : conteudo){
				List<Object[]> dadosBasicos = new ArrayList<Object[]>();
				dadosBasicos.add(getDadosBasicosPreenchimento(disciplina));
				
				addTabela(new String[]{"Nome","Grau Acadêmico","Obrigatória?","Carga Horária", "Créditos", "Área(s) de Concentração","Docente(s)"}, 
						dadosBasicos, new int[]{20,10,10,10,10,20,20});
				
				List<Object[]> dadosOutros = new ArrayList<Object[]>();
				dadosOutros.add(new Object[]{StringUtil.unescapeHTML(StringUtil.stripHtmlTags(disciplina.getEmenta())),
						StringUtil.unescapeHTML(StringUtil.stripHtmlTags(disciplina.getBibliografia()))});
				addTabela(new String[]{"Ementa","Bibliografia"}, dadosOutros, true);
			}
			
			addQuebraPagina();
		}
		
	}
	
	private Object[] getDadosBasicosPreenchimento(PropostaDisciplina disc) {

		int i = 0;
		Object[] ds = new Object[7];
			
		ds[i++] = disc.getNome();
		ds[i++] = disc.getPropostaCurso().getGrauAcademico().getDenominacao();
		ds[i++] = disc.isObrigatorio() ? "SIM" : "NÃO";
		ds[i++] = disc.getCargaHoraria();
		ds[i++] = disc.getCreditos();
		
		String areas = "";
		if (disc.getAreas() != null){
			for (PropostaAreaConcentracao area : disc.getAreas()){
				if (areas.equals(""))
					areas = area.getNome();
				else 
					areas += ", "+area.getNome();
			}
		}
		ds[i++] = areas;
		
		String docente = "";
		if (disc.getDocentesDiciplina() != null){
			for (PropostaDocenteDisciplina doc : disc.getDocentesDiciplina()){
				if (docente.equals(""))
					docente = doc.getPropostaDocente().getPessoa().getNome();
				else 
					docente += ", "+doc.getPropostaDocente().getPessoa().getNome();
			}
		}
		ds[i++] = docente;

		return ds;
	}

}
