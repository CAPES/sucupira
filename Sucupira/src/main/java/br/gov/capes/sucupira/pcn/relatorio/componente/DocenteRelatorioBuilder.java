package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;

/**
 * Classe responsável por realizar a construção da estrutura do relatório referente
 * ao Docente
 * 
 * @author Taeko Elias
 *
 */
public class DocenteRelatorioBuilder extends AbstractComponentSucupiraReport {

	private List<PropostaDocente> conteudo;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param conteudo
	 * @param qntProducaoReal
	 * @param qntParticipacaoDocente
	 * @param qntDisciplinasDocente
	 * @param outrasPropostas
	 * @param outrosProgramas
	 */
	public DocenteRelatorioBuilder(List<PropostaDocente> conteudo) {
		
		this.conteudo = conteudo;
		
	}


	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		
		setDocument(report);
		
		addTituloSecao("CORPO DOCENTE");
		addSubTopicoSecao("Corpo Docente - Titulação e Vínculo");
		
		List<Object[]> content = getDadosPreenchimentoRelatorio();
		
		addTabelaAgrupada(indicesTabela(), ValidatorUtil.isEmpty(content) ? new ArrayList<Object[]>(): content);
		
		addQuebraPagina();
		
	}
	
	private LinkedHashMap<String,String[]> indicesTabela(){
		LinkedHashMap<String,String[]> indices = new LinkedHashMap<String, String[]>();
		indices.put("Dados Pessoais", new String[]{"Nome","E-mail","Abreviatura(s)"});
		indices.put("Vínculo", new String[]{"Categoria no Programa","Horas Dedicação Semanal Instituição","Horas Dedicação Semanal Programa","Instituição","Data Início Vínculo"});
		indices.put("Titulação", new String[]{"Nível","Ano","País","Instituição","Área"});
		
		return indices;
	}

	private List<Object[]> getDadosPreenchimentoRelatorio() {
		
		List<Object[]> ds = new ArrayList<Object[]>();
		
		for (PropostaDocente doc : conteudo){
			
			String nome = doc.getPessoa().getNome();
			String email = ValidatorUtil.isEmpty(doc.getPessoa().getCorreioEletronico()) ? "-" : doc.getPessoa().getCorreioEletronico().getDsCorreioEletronico();
			String abreviatura = "-";
			
			if (ValidatorUtil.isNotEmpty(doc.getPessoa().getNomesAbreviados())){
			
				for (NomeAbntPre abrev : doc.getPessoa().getNomesAbreviados()){
					if(abreviatura.equals("-"))
						abreviatura = abrev.getNmAbreviadoAbnt();
					else
						abreviatura += "; "+abrev.getNmAbreviadoAbnt();
				}
			}
			
			String categoria = doc.getCategoria().getDenominacao();
			Long iesHoras = doc.getHorasDedicacaoIes();
			Long programaHoras = doc.getHorasDedicacaoPrograma();
			String iesVinculo = doc.getPessoaJuridica().getNmPessoa();
			String dataInicioVinculoIes = doc.getDtInicioVinculoIes() != null ? CalendarUtil.formatDate(doc.getDtInicioVinculoIes()) :"-" ;
			
			String nivel = "-";
			String data = "-";
			String pais =  "-";
			String iesTitulacao = "-";
			String areaTitulacao = "-";
			
			
			if (ValidatorUtil.isNotEmpty(doc.getPessoa().getTituloPessoaFisica())){
				nivel = doc.getPessoa().getTituloPessoaFisica().getGrauAcademico().getDenominacao();
				
				Calendar cal = Calendar.getInstance();
				cal.setTime(doc.getPessoa().getTituloPessoaFisica().getDataFimTitulo());
				
				data = String.valueOf(cal.get(Calendar.YEAR));
				pais = ValidatorUtil.isNotEmpty(doc.getPessoa().getTituloPessoaFisica().getInstituicaoEnsino().getPais()) ? doc.getPessoa().getTituloPessoaFisica().getInstituicaoEnsino().getPais().getNmPais() : "-";
				iesTitulacao = doc.getPessoa().getTituloPessoaFisica().getInstituicaoEnsino().getNmPessoa();
				areaTitulacao = ValidatorUtil.isNotEmpty(doc.getPessoa().getTituloPessoaFisica().getAreaConhecimento()) ? doc.getPessoa().getTituloPessoaFisica().getAreaConhecimento().getNome() : "-";
			}
			ds.add(new Object[]{nome,email,abreviatura,categoria,iesHoras,programaHoras,iesVinculo,dataInicioVinculoIes,nivel,data,pais,iesTitulacao,areaTitulacao});
		}
		
		return ds;
	}

}
