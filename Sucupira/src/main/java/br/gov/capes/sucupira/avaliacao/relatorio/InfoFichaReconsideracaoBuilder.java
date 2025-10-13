package br.gov.capes.sucupira.avaliacao.relatorio;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;

/**
 * Responsável por montar as informações específicas referentes às propostas
 * (novos cursos, minter/dinter, programa)
 * 
 * @author Thalisson Muriel
 *
 */
public class InfoFichaReconsideracaoBuilder extends AbstractComponentSucupiraReport{

	public static final String INSTITUICAO_DE_ENSINO = "Instituição de Ensino";
	public static final String NUMERO_ANO = "Número/Ano";
	public final Map<String,Object> map = new LinkedHashMap<>();
	
	private AbstractFichaAvaliacao conteudo;
	
	/**
	 * Construtor parametrizado
	 * 	
	 * @param conteudo
	 * @throws DocumentException 
	 * @throws FileNotFoundException 
	 */
	public InfoFichaReconsideracaoBuilder(AbstractFichaAvaliacao conteudo) throws FileNotFoundException, DocumentException{
		this.conteudo = conteudo;
	}
	
	@Override
	public void montaEstruturaComponenteRelatorio(Document report) throws DAOException, DocumentException {
		setDocument(report);
		
		if(conteudo instanceof FichaAvaliacaoProposta )
			 gerarInfoProposta();
		else if(conteudo instanceof FichaAvaliacaoPrograma)
			 gerarInfoPrograma();
		else if(conteudo instanceof FichaAvaliacaoMinterDinter)
			 gerarInfoMinterDinter();
		
	}
	
	/**
	 * Método responsável pela geração de informações referente a proposta
	 * @throws DocumentException 
	 */
	private void gerarInfoProposta() throws DocumentException{
		
		addTitulo(getConteudo().getAreaAvaliacao());
		
		addLinha();
		
		addTextoLabelConteudo("Tipo de Avaliação", "Avaliação de Cursos Novos".toUpperCase());
		map.put("Tipo de Avaliação", "Avaliação de Cursos Novos".toUpperCase());
		addTextoLabelConteudo(INSTITUICAO_DE_ENSINO, getConteudo().getInstituicaoEnsino());
		map.put(INSTITUICAO_DE_ENSINO, getConteudo().getInstituicaoEnsino());
		addTextoLabelConteudo("Programa", getConteudo().getNomePrograma());
		map.put("Programa", getConteudo().getNomePrograma());
		addTextoLabelConteudo(NUMERO_ANO, getConteudo().getNumeroAno());
		map.put(NUMERO_ANO, getConteudo().getNumeroAno());
		addTextoLabelConteudo("Modalidade", getConteudo().getModalidade());
		map.put("Modalidade", getConteudo().getModalidade());
		addTextoLabelConteudo("Área de Avaliação", getConteudo().getAreaAvaliacao());
		map.put("Área de Avaliação", getConteudo().getAreaAvaliacao());
		addTextoLabelConteudo("Período de Avaliação", getConteudo().getFicha().getEtapa().getPeriodoAvaliacao().getNmPeriodoAvaliacao());
		map.put("Período de Avaliação", getConteudo().getFicha().getEtapa().getPeriodoAvaliacao().getNmPeriodoAvaliacao());
		
		addTextoLabelConteudo(new String[]{"Data da Publicação (Avaliação)","Data da Publicação (Reconsideração)"}, 
					new String[]{StringUtil.formataData(getConteudo().getPreenchimentoFicha().getDataDisponivel()),
							ValidatorUtil.isNotEmpty(getConteudo().getPreenchimentoFicha().getReconsideracao().getDataDisponivel()) ?
									StringUtil.formataData(getConteudo().getPreenchimentoFicha().getReconsideracao().getDataDisponivel()) : "-"});
		map.put("Data da Publicação (Avaliação)", StringUtil.formataData(getConteudo().getPreenchimentoFicha().getDataDisponivel()));
		map.put("Data da Publicação (Reconsideração)", ValidatorUtil.isNotEmpty(getConteudo().getPreenchimentoFicha().getReconsideracao().getDataDisponivel()) ?
				StringUtil.formataData(getConteudo().getPreenchimentoFicha().getReconsideracao().getDataDisponivel()) : "-");
		
		addQuebraLinha();
		
		addTabela("Cursos", getIndicesCursos(), getConteudoCursos(((FichaAvaliacaoProposta)getConteudo()).getProposta().getPropostasCurso()));
		
		addQuebraLinha();
		
	}
	
	/**
	 * Método responsável pela geração de informações referente ao programas
	 * @throws DocumentException 
	 */
	private void gerarInfoPrograma() throws DocumentException{
		
		addTitulo(getConteudo().getAreaAvaliacao());
		
		addLinha();
		
		addTextoLabelConteudo("Tipo de Avaliação", "Avaliação de Programas".toUpperCase());
		map.put("Tipo de Avaliação", "Avaliação de Programas".toUpperCase());
		addTextoLabelConteudo(INSTITUICAO_DE_ENSINO, getConteudo().getInstituicaoEnsino());
		map.put(INSTITUICAO_DE_ENSINO, getConteudo().getInstituicaoEnsino());
		addTextoLabelConteudo("Programa", getConteudo().getNomePrograma());
		map.put("Programa", getConteudo().getNomePrograma());
		addTextoLabelConteudo("Modalidade", getConteudo().getModalidade());
		map.put("Modalidade", getConteudo().getModalidade());
		addTextoLabelConteudo("Área de Avaliação", getConteudo().getAreaAvaliacao());
		map.put("Área de Avaliação", getConteudo().getAreaAvaliacao());
		addTextoLabelConteudo("Período de Avaliação", getConteudo().getFicha().getEtapa().getPeriodoAvaliacao().getNmPeriodoAvaliacao());
		map.put("Período de Avaliação", getConteudo().getFicha().getEtapa().getPeriodoAvaliacao().getNmPeriodoAvaliacao());
		
		addTextoLabelConteudo(new String[]{"Data da Publicação (Avaliação)","Data da Publicação (Reconsideração)"}, 
				new String[]{StringUtil.formataData(getConteudo().getPreenchimentoFicha().getDataDisponivel()),
						ValidatorUtil.isNotEmpty(getConteudo().getPreenchimentoFicha().getReconsideracao().getDataDisponivel()) ?
								StringUtil.formataData(getConteudo().getPreenchimentoFicha().getReconsideracao().getDataDisponivel()) : "-"});
		
		map.put("Data da Publicação (Avaliação)", StringUtil.formataData(getConteudo().getPreenchimentoFicha().getDataDisponivel()));
		map.put("Data da Publicação (Reconsideração)", ValidatorUtil.isNotEmpty(getConteudo().getPreenchimentoFicha().getReconsideracao().getDataDisponivel()) ?
				StringUtil.formataData(getConteudo().getPreenchimentoFicha().getReconsideracao().getDataDisponivel()) : "-");
		
		addQuebraLinha();
		
	}
	
	/**
	 * Método responsável pela geração de informações reference a avaliação Minter/Dinter
	 * @throws DocumentException 
	 */
	private void gerarInfoMinterDinter() throws DocumentException{
		
		addTitulo(getConteudo().getAreaAvaliacao());
		
		addLinha();
		
		FichaAvaliacaoMinterDinter ficha = (FichaAvaliacaoMinterDinter) getConteudo();
		PropostaMinterDinter proposta = ficha.getProposta();
		
		addTextoLabelConteudo("Tipo de Avaliação", "Avaliação de Minter/Dinter".toUpperCase());
		map.put("Tipo de Avaliação", "Avaliação de Minter/Dinter".toUpperCase());
		addTextoLabelConteudo("Instituição de Ensino Promotora", proposta.getIesPromotora());
		map.put("Instituição de Ensino Promotora", proposta.getIesPromotora());
		addTextoLabelConteudo("Instituição de Ensino Receptora", proposta.getIesReceptora());
		map.put("Instituição de Ensino Receptora", proposta.getIesReceptora());
		addTextoLabelConteudo("Tipo", proposta.getTipo().getDenominacao());
		map.put("Tipo", proposta.getTipo().getDenominacao());
		addTextoLabelConteudo("Programa", getConteudo().getNomePrograma());
		map.put("Programa", getConteudo().getNomePrograma());
		addTextoLabelConteudo(NUMERO_ANO, getConteudo().getNumeroAno());
		map.put(NUMERO_ANO, getConteudo().getNumeroAno());
		addTextoLabelConteudo("Modalidade", getConteudo().getModalidade());
		map.put("Modalidade", getConteudo().getModalidade());
		addTextoLabelConteudo("Área de Avaliação", getConteudo().getAreaAvaliacao());
		map.put("Área de Avaliação", getConteudo().getAreaAvaliacao());
		addTextoLabelConteudo("Período de Avaliação", getConteudo().getFicha().getEtapa().getPeriodoAvaliacao().getNmPeriodoAvaliacao());
		map.put("Período de Avaliação", getConteudo().getFicha().getEtapa().getPeriodoAvaliacao().getNmPeriodoAvaliacao());
		
		addTextoLabelConteudo(new String[]{"Data da Publicação (Avaliação)","Data da Publicação (Reconsideração)"}, 
				new String[]{StringUtil.formataData(getConteudo().getPreenchimentoFicha().getDataDisponivel()),
						ValidatorUtil.isNotEmpty(getConteudo().getPreenchimentoFicha().getReconsideracao().getDataDisponivel()) ?
								StringUtil.formataData(getConteudo().getPreenchimentoFicha().getReconsideracao().getDataDisponivel()) : "-"});
		
		map.put("Data da Publicação (Avaliação)", StringUtil.formataData(getConteudo().getPreenchimentoFicha().getDataDisponivel()));
		map.put("Data da Publicação (Reconsideração)", ValidatorUtil.isNotEmpty(getConteudo().getPreenchimentoFicha().getReconsideracao().getDataDisponivel()) ?
				StringUtil.formataData(getConteudo().getPreenchimentoFicha().getReconsideracao().getDataDisponivel()) : "-");
		
		addQuebraLinha();
		
	}
	
	/**
	 * Responsável por retornar os dados sobre o curso
	 * 
	 * @return
	 */
	public String[] getIndicesCursos(){
		return new String[]{"Nome", "Nível", "Situação"};
	}
	
	/**
	 * Responsável por retornar o conteúdo sobre o curso
	 * 
	 * @param cursos
	 * @return
	 */
	public List<Object[]> getConteudoCursos(List<PropostaCurso> cursos){
		List<Object[]> lista = new ArrayList<Object[]>();
		List<Map<String,Object>> listCurso = new ArrayList<>();
		for(PropostaCurso curso : cursos) {
			lista.add(new Object[]{curso.getNomeCurso(), curso.getGrauAcademico().getDenominacao(), curso.getDenominacaoSituacao()});
			Map<String, Object> mapCurso = new LinkedHashMap<>();
			mapCurso.put("Nome", curso.getNomeCurso());
			mapCurso.put("Nível", curso.getGrauAcademico().getDenominacao());
			mapCurso.put("Situação", curso.getDenominacaoSituacao());
			
			listCurso.add(mapCurso);			
		}
		
		return lista;
	}

	public AbstractFichaAvaliacao getConteudo() {
		return conteudo;
	}
	
}