package br.gov.capes.sucupira.coletaonline.relatorios.util;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;

/**
 * Dados necessários para geração de um relatório contendo Docente
 * 
 * @author Jusabe Samuel
 *
 */
public class DocenteRelatorioDto extends PessoaRelatorioDto{

	/** Identificador da entidade */
	public long id;

	/** Indica o início de vínculo do Docente */
	public Date inicioVinculo;
	
	/** Indica o fim de vínculo do Docente */
	public Date fimVinculo;
	
	/** Indica o tipo de vínculo do Docente */
	public String tipoVinculo;
	
	/** Indica o quantitativo em relação ao ano */
	public int anoQuantitativo;
	
	/** Indica a acarga horária anual de graduação */
	public long cargaHorariaAnualGraduacao;
	
	/** Indica o tempo de orientação em Doutorado */
	public long qtdOrientacaoDoutorado;
	
	/** Indica o tempo de orientação em Mestrado */
	public long qtdOrientacaoMestrado;
	
	/** Indica o tempo de orientação em Mestrado Profissional */
	public long qtdOrientacaoMestradoProf;
	
	/** Indica a quantidade de Disciplinas */
	public long qtdDisciplinas;
	
	/** Indica o tempo de orientação em iniciação científica */
	public long qtdOrientandoIniciacaoCientifica;
	
	/** Indica o tempo de orientação de projeto final de curso */
	public long qtdOrientandoProjetoFinal;
	
	/** Indica o tempo de orientação em tutoria */
	public long qtdOrientandoTutoria;
	
	/** Indica a CH do vínculo */
	public String qtdCargaHorariaVinculo;
	
	/** Indica o motivo de afastamento */
	public String motivoAfastamento;
	
	/** Indica a data de início de afastamento */
	public Date inicioAfastamento;
	
	/** Indica a data de fim de afastamento */
	public Date fimAfastamento;
	
	/** Indica o nome da IES do afastamento */
	public String iesAfastamento;
	
	/** Armazena as categorias do docente no ano da coleta */
	private List<AddCategoriaDocenteDto> categoriasDocente;
	
	private List<Pair<Object, Object>> getQuantitativo() {
		List<Pair<Object, Object>> lista = new ArrayList<Pair<Object, Object>>();
		
		lista.add(new Pair<Object, Object>("Ano", anoQuantitativo)); 
		lista.add(new Pair<Object, Object>("Mestrado Acadêmico", qtdOrientacaoMestrado));
		lista.add(new Pair<Object, Object>("Monografia em Grad.", qtdOrientandoProjetoFinal));
		lista.add(new Pair<Object, Object>("Mestrado Profissional", qtdOrientacaoMestradoProf));
		lista.add(new Pair<Object, Object>("Iniciação Científica", qtdOrientandoIniciacaoCientifica));
		lista.add(new Pair<Object, Object>("Doutorado", qtdOrientacaoDoutorado));
		lista.add(new Pair<Object, Object>("Disciplinas na Grad.", qtdDisciplinas));
		lista.add(new Pair<Object, Object>("Tutoria", qtdOrientandoTutoria));
		lista.add(new Pair<Object, Object>("C.H. Anual na Grad.", cargaHorariaAnualGraduacao));
		
		return lista;
	}

	public List<AddCategoriaDocenteDto> getCategoriasDocente() {
		return categoriasDocente;
	}

	public void setCategoriasDocente(List<AddCategoriaDocenteDto> categoriasDocente) {
		this.categoriasDocente = categoriasDocente;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof DocenteRelatorioDto){
			if(id != 0)
				return ((DocenteRelatorioDto)obj).id == id;
		}
		return false;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloTopico("Docente: "+nome);
		addTextoLabelConteudo("Abreviatura", abreviatura);
		addTextoLabelConteudo("Nacionalidade", nacionalidade);
		addTextoLabelConteudo(	new String[]{"Data de Nascimento", "Sexo"},  
								new Object[]{dataNascimento, getDsSexo()});
		
		
		addTextoLabelConteudo("E-mail", email);
		
		addTextoLabelConteudo(	new String[]{"Tipo de Documento", "Número do Documento"},  
								new Object[]{tipoDocumento, TipoIdentificadorRegistrado.formatarDocumento(numeroDocumento, idTipoDocumento)});
		
		addTextoLabelConteudo("País do Documento", paisDocumento);
		
		addQuebraLinha();
		addSubTitulo("Titulação");
		addTextoLabelConteudo(	new String[]{"Nível", "Ano da Titulação"},  
								new Object[]{nivelTitulacao, CalendarUtil.getAno(dataTitulacao)});
		addTextoLabelConteudo("Área de Conhecimento", areaConhecimentoTitulo);
		addTextoLabelConteudo("Instituição", nomeIesTitulo);
		addTextoLabelConteudo("País da Instituição", paisIesTitulo);
		
		addQuebraLinha();
		addSubTitulo("Vínculo com a IES");
		
		
		addTextoLabelConteudo("Tipo de Vínculo com a Instituição", tipoVinculo);				

		List<Object[]> categorias = new ArrayList<Object[]>();
		if( ! ValidatorUtil.isEmpty(categoriasDocente)) {
			for(AddCategoriaDocenteDto addCat : categoriasDocente) {
				categorias.add(new Object[]{addCat.getDenominacao(), addCat.getCargaHorariaSemanal(), addCat.getDataInicio(), addCat.getDataFim()});
			}
		}		

		addQuebraLinha();
		addTabela("Vínculo com o Programa", new String[]{"Categoria","Carga Horária Semanal", "Início", "Fim"}, categorias);
		
		
		
		addQuebraLinha();
		addTabela(	"Quantitativos", 
					new int[]{1, 2, 2, 2, 2}, 
					getQuantitativo());		
		
		List<Object[]> afastamento = new ArrayList<Object[]>();
		if(motivoAfastamento != null)
			afastamento.add(new Object[]{motivoAfastamento, inicioAfastamento, fimAfastamento, iesAfastamento});

		addQuebraLinha();
		addTabela("Afastamentos", new String[]{"Motivo", "Início", "Fim", "Instituição de Ensino"}, afastamento);
		
	}
	
	
	
}
