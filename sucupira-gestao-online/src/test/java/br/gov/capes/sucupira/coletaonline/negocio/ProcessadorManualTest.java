package br.gov.capes.sucupira.coletaonline.negocio;

import static org.mockito.Mockito.when;

import java.io.IOException;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.sucupira.coletaonline.dao.ManualDao;
import br.gov.capes.sucupira.coletaonline.dominio.Manual;
import br.gov.capes.sucupira.coletaonline.dominio.TipoManual;

public class ProcessadorManualTest extends AbstractSucupiraTeste{
	
	@InjectMocks
	private ProcessadorManual processadorManual; 
	
	@InjectMocks
	private ArquivoMBean arquivoMBean;
	
	@Mock
	private ManualDao manualDao;

	@Override
	public void inicializaProcessador() {
		
	}

	@Override
	public void inicializaDao() {
		final Manual m = getManual();
		m.getTipoManual().setId(TipoManual.MANUAL_APCN);
		
		when(manualDao.findUltimoManualByTipoManual(TipoManual.MANUAL_COLETA)).thenReturn(m);
	}

	@Test
	public void cadastro_manualNulo_excecao() throws ArqException, NegocioException, ServicoDocumentosException, IOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Dados do manual não foram preenchidos."));
		
		processadorManual.cadastrar(null);
	}
	
	@Test
	public void cadastro_manualDadosObrigatoriosNaoPreenchidos_excecao() throws ArqException, NegocioException, ServicoDocumentosException, IOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios do manual não foram preenchidos."));
		
		Manual m = new Manual();
		
		processadorManual.cadastrar(m);
	}
	
	@Test
	public void cadastro_arquivoManualNulo_excecao() throws NegocioException, ArqException, ServicoDocumentosException, IOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possivel criar um manual sem o arquivo anexado"));
		Manual m = getManual();
		m.setArquivo(null);
		
		processadorManual.cadastrar(m);
	}
	
	@Test
	public void cadastro_manualAnexoTamanhoSuperior_excecao() throws NegocioException, ArqException, ServicoDocumentosException, IOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível enviar um arquivo cujo tamanho seja superior a 400 MB."));
		
		Manual manual = getManual();
		manual.setArquivo(getArquivo(1, "exemplo.pdf", Manual.TAMANHO_MAXIMO_ARQUIVO_BYTE + 1));
		
		processadorManual.cadastrar(manual);
	}
	
	@Test
	public void cadastro_manualAnexoExtensaoInvalida_excecao() throws NegocioException, ArqException, ServicoDocumentosException, IOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível anexar este documento pois o mesmo possui extensão inválida."));
		
		Manual manual = getManual();
		manual.setArquivo(getArquivo(1, "exemplo.tar", ArquivoUtil.mbyteToByte(1)));
		
		processadorManual.cadastrar(manual);
	}
	
	private Manual getManual() {
		Manual m = new Manual();
		
		m.setId(1);
		m.setDescricao("Descrição");
		m.setTipoManual(getTipoManual(TipoManual.MANUAL_COLETA, "Manual Coleta"));
		m.setArquivo(getArquivo(1, "exemplo1.pdf", ArquivoUtil.mbyteToByte(1)));
		
		return m;
	}
	
	private TipoManual getTipoManual(long id, String nome) {
		TipoManual t = new TipoManual();
		t.setId(id);
		t.setNome(nome);
		
		return t;
	}
	
	private Arquivo getArquivo(long id, String nome, long tamanho){
		Arquivo a = new Arquivo(id);
		a.setNome(nome);
		a.setTamanho(tamanho);
		
		return a;
	}
	
}