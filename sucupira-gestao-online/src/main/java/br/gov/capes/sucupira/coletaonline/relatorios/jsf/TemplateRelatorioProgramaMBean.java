package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * Template para os relatórios de conferência.
 * 
 * @author Jusabe Samuel
 *
 */
public abstract class TemplateRelatorioProgramaMBean<T> extends ProgramaIesMBean<T>{
	
	/** Constantes para o combo de categorias */
	public static final int DADOS_CADASTRAIS = 1;
	public static final int PROPOSTA = 2;
	public static final int LINHA_PESQUISA = 3;
	public static final int PROJETO_PESQUISA = 4;
	public static final int DISCIPLINA = 5;
	public static final int TURMA = 6;
	public static final int DOCENTE = 7;
	public static final int DISCENTE = 8;
	public static final int PARTICIPANTE_EXTERNO = 9;
	public static final int FINANDICADOR = 10;
	public static final int TRABALHO_CONCLUSAO = 11;
	public static final int PRODUCAO_INTELECTUAL = 12;
	public static final int POS_DOC = 13;
	public static final int EGRESSO = 14;
	
	/** Constantes para o combo de Agrupar por*/
	public static final int AGRUPAR_NOME = 1;
	public static final int AGRUPAR_CATEGORIA = 2;
	
	/** Constantes para informar o tipo de relatorio gerado */
	public static final int HTML = 1;
	public static final int PDF = 2;
	public static final int XLS = 3;
	
	/** ProgramaIes que é usado para as consultas */
	protected ProgramaInstituicaoEnsino programaIes;

	/** Indica se o relatório está com erro */
	protected boolean erro; 
	
	/** Responsável pelo arquivo em envio */ 
	protected SucupiraTempFile arquivo;
	
	protected Future<SucupiraTempFile> result;
	
	public abstract String realizarConsulta(ProgramaInstituicaoEnsino programaIes, Integer ano, Long[] params, int tipoExibicaoRelatorio, boolean todosProReitor) throws Exception;

	public ProgramaInstituicaoEnsino getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(ProgramaInstituicaoEnsino programaIes) {
		this.programaIes = programaIes;
	}
	
	public SucupiraTempFile getArquivo() {
		return arquivo;
	}

	public void setArquivo(SucupiraTempFile arquivo) {
		this.arquivo = arquivo;
	}
	
	/**
	 * Informa se o relatório foi concluído
	 * 
	 * @return
	 * @throws Exception
	 */
	public boolean isRelatorioPronto() throws Exception{
		if(arquivo != null )
			return true;
					
		if(result != null && result.isDone()){
			
			try {
				arquivo =  result.get();
			} catch (CancellationException | InterruptedException | ExecutionException e) {
				erro = true;
				result = null;
				throw new Exception(e);
			}
			
			erro = false;
			result = null;
			return true;
		}else{
			return false;
		}
	}
	
	public boolean isDownloadPronto() throws Exception{
		
		if(isRelatorioPronto()){
			if(arquivo.length() != 0)
				return true;
		}
		
		return false;
	}

	public boolean isErro() {
		return erro;
	}

	public void setErro(boolean erro) {
		this.erro = erro;
	}	

	/**
	 * Método responsável por realizar o downlioad do arquivo
	 * 
	 * @return
	 * @throws Exception
	 */
	public String realizarDownload() throws Exception{
		
		realizarDownloadArquivo(arquivo, "xls", "relatorio");
		
		arquivo = null;
		
		return null;
	}

	
}