package br.gov.capes.sucupira.coletaonline.negocio;

import static org.mockito.Mockito.when;

import java.io.IOException;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoRelevanteDao;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;

public class ProcessadorProducaoRelevanteTest extends AbstractSucupiraTeste{
	
	@InjectMocks
	private ProcessadorProducaoRelevante producaoRelevante;
	
	
	@Mock
	private ProducaoRelevanteDao producaoDao;
	
	@Override
	public void inicializaProcessador() {
		
	}

	@Override
	public void inicializaDao() {
		final ProducaoRelevante pr = getProducaoRelevante();
		
		when(producaoDao.findByPrimaryKey(pr)).thenReturn(pr);
	}

	@Test
	public void cadastro_producaoRelevanteNull_excecao() throws DAOException, NegocioException, IOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados da produção estão nulos."));
		
		producaoRelevante.cadastrar(null, 0);
	}
	
	@Test
	public void cadastro_producaoRelevanteRepetidaAno_excecao() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("A produção não poderá ser inserida como relevante pois já foi inserida para o ano citado."));
		ProducaoRelevante pr = getProducaoRelevante();
		pr.setProducao(new Producao(1));
		
		when(producaoDao.isProducaoRelevante(pr.getProducao().getId())).thenReturn(true);

		producaoRelevante.cadastrar(pr, 0);
	}
	
	@Test
	public void cadastro_qtdMaximaProducoesRelevantesPrograma_excecao() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("A produção não poderá ser inserida como relevante pois o programa já possui " + ProducaoRelevante.MAX_PRODUCOES + " produções releventes inseridas para o ano citado."));
		ProducaoRelevante pr = getProducaoRelevante();
		
		when(producaoDao.findByPrimaryKey(pr)).thenReturn(null);

		producaoRelevante.cadastrar(pr, ProducaoRelevante.MAX_PRODUCOES);
	}
	
	private ProducaoRelevante getProducaoRelevante() {
		ProducaoRelevante pr = new ProducaoRelevante();
		pr.setId(1);
		pr.setNrOrdem(413);
		pr.setProducao(getProducao());
		return pr;
		
	}
	
	private Producao getProducao() {
		return null;
		
	}
	
	
}
