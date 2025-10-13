package br.gov.capes.sucupira.coletaonline.negocio;

import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.sucupira.gestaoppg.dao.PortariaDao;
import br.gov.capes.sucupira.gestaoppg.dao.TipoAssuntoNormativoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoAssuntoNormativo;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorTipoAssuntoNormativo;

public class ProcessadorTipoAssuntoNormativoTest extends AbstractSucupiraTeste{

	@InjectMocks
	ProcessadorTipoAssuntoNormativo processadorTAN;
	
	@Mock
	private TipoAssuntoNormativoDao tAssuntoDao;
	
	@Mock
	private PortariaDao portariaDao;
	
	@Override
	public void inicializaProcessador() {
		
	}
 
	@Override
	public void inicializaDao() {
		final TipoAssuntoNormativo tAssunto = getTipoAssuntoNormativo();
		
		final List<TipoAssuntoNormativo> listaTA = new ArrayList<TipoAssuntoNormativo>();
		listaTA.add(tAssunto);
		
		when(tAssuntoDao.findGeral(tAssunto.getNome(), false)).thenReturn(listaTA);
		when(portariaDao.getQtdPortarias(0, tAssunto.getId())).thenReturn(0L);
	}

	@Test
	public void cadastro_assuntoNormativoNulo_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados do ato normativo não preenchidos."));
		
		processadorTAN.salvarAlterar(null);
	}
	
	@Test
	public void cadastro_assuntoNormativoCamposObrigatoriosNaoInformados_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios do ato normativo não foram preenchidos."));
		
		TipoAssuntoNormativo tAssunto = getTipoAssuntoNormativo();
		tAssunto.setNome("");
		
		processadorTAN.salvarAlterar(tAssunto);
	}
	
	@Test
	public void cadastro_assuntoNormativoJaExistente_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("O nome do ato normativo informado já existe no sistema."));
		
		TipoAssuntoNormativo tAssunto = getTipoAssuntoNormativo();
		
		TipoAssuntoNormativo tAssuntoMesmoNome = CloneUtil.clone(tAssunto);
		tAssuntoMesmoNome.setId(2);
		
		ArrayList<TipoAssuntoNormativo> listaTA = new ArrayList<TipoAssuntoNormativo>();
		listaTA.add(tAssuntoMesmoNome);
		
		when(tAssuntoDao.findGeral(tAssunto.getNome(), false)).thenReturn(listaTA);
		
		processadorTAN.salvarAlterar(tAssunto);
	}
	
	@Test
	public void remover_assuntoNormativoPortariasAssociadas_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível remover o tipo de ato normativo pois o mesmo possui portarias associadas."));
		
		TipoAssuntoNormativo tAssunto = getTipoAssuntoNormativo();
		when(portariaDao.getQtdPortarias(0, tAssunto.getId())).thenReturn(1L);

		processadorTAN.remover(tAssunto);
	}

	private TipoAssuntoNormativo getTipoAssuntoNormativo() {
		TipoAssuntoNormativo tAN = new TipoAssuntoNormativo();

		tAN.setId(1);
		tAN.setNome("Nome");
		tAN.setDescricao("Descrição");
		return tAN;
	}
}
