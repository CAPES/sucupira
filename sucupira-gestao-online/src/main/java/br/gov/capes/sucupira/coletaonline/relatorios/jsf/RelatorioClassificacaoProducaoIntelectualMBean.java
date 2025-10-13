package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.SQLException;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorRelatorioClassificacaoProducaoIntelectual;
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioClassificacaoProducaoIntelectualDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

@Named
@SessionScoped
public class RelatorioClassificacaoProducaoIntelectualMBean extends ProgramaIesMBean<Programa> {

	private static final long serialVersionUID = -2717680835383779062L;
	
	private static final String TRANSACAO = "coletaOnline_relatorioProducaoQualis_visualizar";
	
	private static final String FORM_CONSULTA = "/coleta_online/relatorios/relatorioClassificacaoProducaoIntelectual/formRelatorioClassificacaoProducaoIntelectual.xhtml";
	private static final String FORM_DOWNLOAD = "/coleta_online/relatorios/relatorioClassificacaoProducaoIntelectual/formDownloadRelatorio";
	
	private SucupiraTempFile arquivo;
	
	private Future<SucupiraTempFile> result;
	
	private boolean erro;
	
	private Programa programa;
	
	@EJB
	private ProcessadorRelatorioClassificacaoProducaoIntelectual processador;
	
	private void reset() {
		arquivo = null;
		result = null;
		erro = false;

		programa = getProgramaAtual();
		
		addMensagemAviso("Este relatório apresenta as produções intelectuais enviadas pelo programa no coleta de cada ano base do quadriênio 2017-2020, "
				+ "e seus respectivos estratos. Reforçamos que serão encontrados registros sem estrato, "
				+ "pois a comissão de área pode ter optado por analisar apenas uma parte das produções de determinado evento de classificação. "
				+ "Para esses casos, o estrato da produção estará vazio.");
	}
	
	public String entrarConsultaRelatorio()  {
		checkTransacao(TRANSACAO);
		reset();
		
		return redirect(FORM_CONSULTA);
	}
	
	public String consultar() throws ConfiguracaoAmbienteException, SQLException, NegocioException, InterruptedException {
		
		if(!validaConsulta())
			return null;
		
		result = processador.gerarXlsx(programa.getCodigoSNPG());

		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de páginas a serem geradas.");
		
		return redirect(FORM_DOWNLOAD);
	}

	private boolean validaConsulta() throws SQLException {
		
		if(result != null && !result.isDone()) {
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return false;
		}
		
		if(!getDao(RelatorioClassificacaoProducaoIntelectualDao.class).checkExistenciaProducoesByPrograma(programa.getCodigoSNPG())) { 
			addMensagemAviso("Não existem dados cadastrados para a pesquisa realizada.");
			return false;
		}
		
		return true;
	}
	
	public boolean isRelatorioPronto() throws Exception{
		if(arquivo != null )
			return true;
					
		if(result != null && result.isDone()){
			
			try {
				arquivo =  result.get();
			} catch (CancellationException | InterruptedException | ExecutionException e) {
				erro = true;
				result = null;
				arquivo = null;
				throw new Exception(e);
			}
			
			erro = false;
			result = null;
			return true;
		}else{
			return false;
		}
	}
	
	public void realizarDownloadExcel() throws FileNotFoundException, IOException {
		getCurrentResponse().setContentType("application/"+ "xlsx");

		try(InputStream is = new FileInputStream(arquivo)){
			OutputStream out = getCurrentResponse().getOutputStream();
        	int c = 0;
        	byte[] buf = new byte[8192];
        	while((c = is.read(buf, 0, buf.length)) > 0){
        		out.write(buf, 0, c);
        		out.flush();
        	}
        }

		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"relatorio_producao_intelectual.xlsx\""); 

		getFacesContext().responseComplete();
	}

	public boolean isErro() {
		return erro;
	}

	public void setErro(boolean erro) {
		this.erro = erro;
	}
	
}
