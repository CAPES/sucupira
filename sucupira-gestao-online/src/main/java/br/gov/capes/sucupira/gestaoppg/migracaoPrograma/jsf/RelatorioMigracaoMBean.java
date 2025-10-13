package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.jsf;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao.MigracaoProgramaDao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.TipoMigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.negocio.ProcessadorMigracaoPrograma;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@SessionScoped
public class RelatorioMigracaoMBean extends SucupiraMBean<MigracaoPrograma> {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 3989200333083573402L;

	private static final String DOWNLOAD_RELATORIO_DISCENTE = "/gestaoppg/migracaoPrograma/downloadRelatorioDiscentes";
	
	private SucupiraTempFile arquivo;
	private Future<SucupiraTempFile> result;
	private boolean erro;
	
	@Inject
	private MigracaoProgramaDao dao;
	
	@EJB
	private ProcessadorMigracaoPrograma processador;
	
	public String gerarRelatorioDiscente(long iesOrigem, long programaOrigem, long iesDestino,
			long programaDestino, TipoMigracaoPrograma tipo, long idAreaAvaliacaoDestino, long idAreaAvaliacaoOrigem) 
					throws NegocioException, IOException {
		
		if(result != null && !result.isDone()){
			ListaMensagemUtil.addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return null;
		}
		
		arquivo = null;
		
		List<MigracaoPrograma> migracoesXls = dao.findGeral(iesOrigem, programaOrigem, 0l,
				iesDestino, programaDestino, tipo, idAreaAvaliacaoDestino, idAreaAvaliacaoOrigem, null);
		
		if (ValidatorUtil.isEmpty(migracoesXls)){
			ListaMensagemUtil.addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		result = processador.gerarRelatorioDiscentes(migracoesXls);
		
		return DOWNLOAD_RELATORIO_DISCENTE + "?faces-redirect=true";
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
	
	public String realizarDownloadExcel() throws Exception{
		
		realizarDownloadArquivo(arquivo, "xlsx", "relatorio_discentes_migrados");
		
		return null;
	}


	public boolean isErro() {
		return erro;
	}


	public void setErro(boolean erro) {
		this.erro = erro;
	}
}
