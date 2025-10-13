package br.gov.capes.sucupira.ppgcoleta.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.ppgcoleta.dao.FilaProcessamentoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.FilaProcessamento;

/**
 * MBean responsável por criar relatórios do envio do coleta
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
public class RelatorioEnvioColetaMBean extends ProgramaIesMBean<FilaProcessamento>{

	public final static String FORM = "/coleta_online/envioColeta/relatorio/formRelatorioEnvioColeta";
	public final static String RELATORIO = "/coleta_online/envioColeta/relatorio/relatorioEnvioColeta";
	
	/** Variáveis usadas na consulta */
	private CalendarioEvento calendario;
	
	/** Retorno da consulta para montagem do relatório */
	private List<FilaProcessamento> listaFila;
	
	/** Indica o tipo de Relatório que será gerado (HTML, XLS)*/
	private String tipoExibicaoRelatorio;
	
	/**
	 * Limpa os dados para o relatório ser gerado
	 * 
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	private void reset() throws DAOException, ConfiguracaoAmbienteException{
		
		listaFila = new ArrayList<FilaProcessamento>();
		
		calendario = new CalendarioEvento();
		
		tipoExibicaoRelatorio = "html";
	}
	
	/**
	 * Ponto de entrada para a geração do relatório
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public String preGerarRelatorio() throws DAOException, ConfiguracaoAmbienteException{
		
		reset();
		
		return redirect(FORM);
	}
	
	/**
	 * Valida os campos de filtro
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequiredFiltroBusca(calendario, "Calendário", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por gerar o relatório
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws IOException 
	 */
	public String gerarRelatorio() throws DAOException, IOException{
		
		if(!validate())
			return null;
		
		calendario = getGenericDao().findByPrimaryKey(calendario);

		listaFila = getDao(FilaProcessamentoDao.class).findGeral(0, 0, 0, calendario.getId(), 0 , 0, 0,false, null);
		
		if(listaFila.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		if(tipoExibicaoRelatorio.equals("xls"))
			return gerarXLS();
		
		return redirect(RELATORIO);
	}
	
	/**
	 * Responsável por gerar o relatório em XLS
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Código", "Programa", "Situação Programa", "Número/Ano", "Email", "Situação Processamento"});
		
		for(FilaProcessamento f : listaFila){
			linhas.add(new String[]{f.getPrograma().getCodigo(),
									f.getPrograma().getNome(),
									f.getPrograma().getSituacaoPrograma().getTipoSituacao().getDenominacao(),
									f.getNumeroAno(),
									(f.getEmailCoordenador() != null ? f.getEmailCoordenador() : "-"),
									f.getDsSituacao()});
		}

		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}

	public CalendarioEvento getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioEvento calendario) {
		this.calendario = calendario;
	}

	public List<FilaProcessamento> getListaFila() {
		return listaFila;
	}

	public void setListaFila(List<FilaProcessamento> listaFila) {
		this.listaFila = listaFila;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}
}
