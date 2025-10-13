package br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio;

import java.util.ArrayList;

import org.junit.Test;
import org.mockito.InjectMocks;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;

public class ProcessadorSolicitacaoDocumentoTest extends AbstractSucupiraTeste {
	
	@InjectMocks
	ProcessadorSolicitacaoDocumento processador;

	@Override
	public void inicializaProcessador() {
	}

	@Override
	public void inicializaDao() {
	}
	
	@Test
	public final void cadastrar_documentosSolicitacaoNula_excecao() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados de documento da solicitação não informados."));
		
		processador.cadastrar(new SolicitacaoCoordenador());
	}
	
	@Test
	public final void cadastrar_documentosSolicitacaoTipoDocumentoNaoInformado_excecao() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("Arquivo a ser anexado não possui tipo de documento informado."));
		
		SolicitacaoCoordenador solicitacao = new SolicitacaoCoordenador();
		solicitacao.setDocumentos(new ArrayList<SolicitacaoDocumento>());
		SolicitacaoDocumento sd = new SolicitacaoDocumento();
		sd.setArquivo(new Arquivo(1));
		solicitacao.getDocumentos().add(sd);
		
		processador.cadastrar(solicitacao);
	}
}