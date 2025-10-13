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
public class InfoPropostasBuilder extends AbstractComponentSucupiraReport{

	public static final String NUMERO_DA_PROPOSTA = "Número da proposta";
	public static final String MODALIDADE_DE_ENSINO = "Modalidade de ensino";
	public static final String AREA_DE_AVALIACAO_DA_SUBMISSAO = "Área de Avaliação da Submissão";
	public static final String CALENDARIO = "Calendário";
	public static final String PERIODO_DE_AVALIACAO = "Período de Avaliação";
	public final Map<String,Object> map = new LinkedHashMap<>();
	
	private AbstractFichaAvaliacao conteudo;
	
	/**
	 * Construtor parametrizado
	 * 	
	 * @param conteudo
	 * @throws DocumentException 
	 * @throws FileNotFoundException 
	 */
	public InfoPropostasBuilder(AbstractFichaAvaliacao conteudo) throws FileNotFoundException, DocumentException{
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
		
		if (ValidatorUtil.isNotEmpty(getConteudo()) && ValidatorUtil.isNotEmpty(getConteudo().getInstituicaoEnsino())) {
			addTextoLabelConteudo("Instituição de Ensino", getConteudo().getInstituicaoEnsino());
			map.put("Instituição de Ensino", getConteudo().getInstituicaoEnsino());
		}else{
			addTextoLabelConteudo("Instituição de Ensino", "-");
			map.put("Instituição de Ensino", "-");
		}
		if (ValidatorUtil.isNotEmpty(getConteudo()) && ValidatorUtil.isNotEmpty(getConteudo().getNomePrograma())) {
			addTextoLabelConteudo("Programa", getConteudo().getNomePrograma());
			map.put("Programa", getConteudo().getNomePrograma());
		}else{
			addTextoLabelConteudo("Programa", "-");
			map.put("Programa", "-");
		}
		if (ValidatorUtil.isNotEmpty(getConteudo()) && ValidatorUtil.isNotEmpty(getConteudo().getNumeroAno())) {
			addTextoLabelConteudo(NUMERO_DA_PROPOSTA, getConteudo().getNumeroAno());
			map.put(NUMERO_DA_PROPOSTA, getConteudo().getNumeroAno());
		}else{
			addTextoLabelConteudo(NUMERO_DA_PROPOSTA, "-");
			map.put(NUMERO_DA_PROPOSTA, "-");
		}
		if (ValidatorUtil.isNotEmpty(getConteudo()) && ValidatorUtil.isNotEmpty(getConteudo().getModalidade())) {
			addTextoLabelConteudo("Modalidade", getConteudo().getModalidade());
			map.put("Modalidade", getConteudo().getModalidade());
		}else{
			addTextoLabelConteudo("Modalidade", "-");
			map.put("Modalidade", "-");
		}
		if (ValidatorUtil.isNotEmpty(((FichaAvaliacaoProposta) getConteudo())) && ValidatorUtil.isNotEmpty(((FichaAvaliacaoProposta) getConteudo()).getProposta()) && ValidatorUtil.isNotEmpty(((FichaAvaliacaoProposta) getConteudo()).getProposta().getModalidadeEnsino())) {
			addTextoLabelConteudo(MODALIDADE_DE_ENSINO, ((FichaAvaliacaoProposta) getConteudo()).getProposta().getModalidadeEnsino().getNome());
			map.put(MODALIDADE_DE_ENSINO, ((FichaAvaliacaoProposta) getConteudo()).getProposta().getModalidadeEnsino().getNome());
        }else{
        	addTextoLabelConteudo(MODALIDADE_DE_ENSINO, "-");
        	map.put(MODALIDADE_DE_ENSINO, "-");
        }
		if (ValidatorUtil.isNotEmpty(getConteudo()) && ValidatorUtil.isNotEmpty(getConteudo().getAreaAvaliacao())) {
			addTextoLabelConteudo("Área de Avaliação", getConteudo().getAreaAvaliacao());
			map.put("Área de Avaliação", getConteudo().getAreaAvaliacao());
		}else{
			addTextoLabelConteudo("Área de Avaliação", "-");
			map.put("Área de Avaliação", "-");
		}
		if (ValidatorUtil.isNotEmpty(((FichaAvaliacaoProposta) getConteudo())) && ValidatorUtil.isNotEmpty(((FichaAvaliacaoProposta) getConteudo()).getProposta()) && ValidatorUtil.isNotEmpty(((FichaAvaliacaoProposta) getConteudo()).getProposta().getAreaAvaliacaoSubmissao())&& ValidatorUtil.isNotEmpty(((FichaAvaliacaoProposta) getConteudo()).getProposta().getAreaAvaliacaoSubmissao().getNome())){
			addTextoLabelConteudo(AREA_DE_AVALIACAO_DA_SUBMISSAO, ((FichaAvaliacaoProposta) getConteudo()).getProposta().getAreaAvaliacaoSubmissao().getNome());
			map.put(AREA_DE_AVALIACAO_DA_SUBMISSAO, ((FichaAvaliacaoProposta) getConteudo()).getProposta().getAreaAvaliacaoSubmissao().getNome());
		}else{
			addTextoLabelConteudo(AREA_DE_AVALIACAO_DA_SUBMISSAO, "-");
			map.put(AREA_DE_AVALIACAO_DA_SUBMISSAO, "-");
		}
		if (ValidatorUtil.isNotEmpty(((FichaAvaliacaoProposta) getConteudo())) && ValidatorUtil.isNotEmpty(((FichaAvaliacaoProposta) getConteudo()).getProposta()) && ValidatorUtil.isNotEmpty(((FichaAvaliacaoProposta) getConteudo()).getProposta().getCalendario())&& ValidatorUtil.isNotEmpty(((FichaAvaliacaoProposta) getConteudo()).getProposta().getCalendario().getDenominacao())) {
			addTextoLabelConteudo(CALENDARIO, ((FichaAvaliacaoProposta) getConteudo()).getProposta().getCalendario().getDenominacao());
			map.put(CALENDARIO, ((FichaAvaliacaoProposta) getConteudo()).getProposta().getCalendario().getDenominacao());
		}else{
			addTextoLabelConteudo(CALENDARIO, ((FichaAvaliacaoProposta) getConteudo()).getProposta().getCalendario().getDenominacao());
			map.put(CALENDARIO, ((FichaAvaliacaoProposta) getConteudo()).getProposta().getCalendario().getDenominacao());
		}
		if (ValidatorUtil.isNotEmpty(getConteudo()) &&ValidatorUtil.isNotEmpty(getConteudo().getPreenchimentoFicha()) && ValidatorUtil.isNotEmpty(getConteudo().getPreenchimentoFicha().getDataDisponivel())) {
			addTextoLabelConteudo("Data da Publicação", StringUtil.formataData(getConteudo().getPreenchimentoFicha().getDataDisponivel()));			
			map.put("Data da Publicação", StringUtil.formataData(getConteudo().getPreenchimentoFicha().getDataDisponivel()));			
		}else{
		     addTextoLabelConteudo("Data da Publicação", "-");			
		     map.put("Data da Publicação", "-");			
		}
		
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
		addTextoLabelConteudo("Instituição de Ensino", getConteudo().getInstituicaoEnsino());
		map.put("Instituição de Ensino", getConteudo().getInstituicaoEnsino());
		addTextoLabelConteudo("Programa", getConteudo().getNomePrograma());
		map.put("Programa", getConteudo().getNomePrograma());
		addTextoLabelConteudo("Modalidade", getConteudo().getModalidade());
		map.put("Modalidade", getConteudo().getModalidade());
		addTextoLabelConteudo("Área de Avaliação", getConteudo().getAreaAvaliacao());
		map.put("Área de Avaliação", getConteudo().getAreaAvaliacao());
		addTextoLabelConteudo(PERIODO_DE_AVALIACAO, getConteudo().getFicha().getEtapa().getPeriodoAvaliacao().getNmPeriodoAvaliacao());
		map.put(PERIODO_DE_AVALIACAO, getConteudo().getFicha().getEtapa().getPeriodoAvaliacao().getNmPeriodoAvaliacao());
		
		addTextoLabelConteudo("Data da Publicação", ValidatorUtil.isNotEmpty(getConteudo().getPreenchimentoFicha().getDataDisponivel()) ? 
				StringUtil.formataData(getConteudo().getPreenchimentoFicha().getDataDisponivel()) : "-");			
		map.put("Data da Publicação", ValidatorUtil.isNotEmpty(getConteudo().getPreenchimentoFicha().getDataDisponivel()) ? 
				StringUtil.formataData(getConteudo().getPreenchimentoFicha().getDataDisponivel()) : "-");			
		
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
		addTextoLabelConteudo("Número/Ano", getConteudo().getNumeroAno());
		map.put("Número/Ano", getConteudo().getNumeroAno());
		addTextoLabelConteudo("Modalidade", getConteudo().getModalidade());
		map.put("Modalidade", getConteudo().getModalidade());
		addTextoLabelConteudo("Área de Avaliação", getConteudo().getAreaAvaliacao());
		map.put("Área de Avaliação", getConteudo().getAreaAvaliacao());
		addTextoLabelConteudo(PERIODO_DE_AVALIACAO, getConteudo().getFicha().getEtapa().getPeriodoAvaliacao().getNmPeriodoAvaliacao());
		map.put(PERIODO_DE_AVALIACAO, getConteudo().getFicha().getEtapa().getPeriodoAvaliacao().getNmPeriodoAvaliacao());
		
		addTextoLabelConteudo("Data da Publicação", ValidatorUtil.isNotEmpty(getConteudo().getPreenchimentoFicha().getDataDisponivel()) ? 
				StringUtil.formataData(getConteudo().getPreenchimentoFicha().getDataDisponivel()) : "-");			
		map.put("Data da Publicação", ValidatorUtil.isNotEmpty(getConteudo().getPreenchimentoFicha().getDataDisponivel()) ? 
				StringUtil.formataData(getConteudo().getPreenchimentoFicha().getDataDisponivel()) : "-");			
		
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
		List<Object[]> lista = new ArrayList<>();
		List<Map<String,Object>> listCurso = new ArrayList<>();
		for(PropostaCurso curso : cursos) {
			lista.add(new Object[]{curso.getNomeCurso(), curso.getGrauAcademico().getDenominacao(), curso.getDenominacaoSituacao()});
			Map<String, Object> mapCurso = new LinkedHashMap<>();
			mapCurso.put("Nome", curso.getNomeCurso());
			mapCurso.put("Nível", curso.getGrauAcademico().getDenominacao());
			mapCurso.put("Situação", curso.getDenominacaoSituacao());
			
			listCurso.add(mapCurso);
		}
		map.put("Cursos", listCurso);
		return lista;
	}

	public AbstractFichaAvaliacao getConteudo() {
		return conteudo;
	}
	
}