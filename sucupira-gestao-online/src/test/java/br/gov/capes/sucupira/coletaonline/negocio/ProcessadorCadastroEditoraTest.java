package br.gov.capes.sucupira.coletaonline.negocio;

import static org.mockito.Mockito.when;

import java.util.ArrayList;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.sucupira.coletaonline.dao.EditoraDao;
import br.gov.capes.sucupira.coletaonline.dominio.ETipoEditora;
import br.gov.capes.sucupira.coletaonline.dominio.ETipoNaturezaEditora;
import br.gov.capes.sucupira.coletaonline.dominio.Editora;
import br.gov.capes.sucupira.coletaonline.dominio.TelefoneEditora;

public class ProcessadorCadastroEditoraTest extends AbstractSucupiraTeste {
	
	@InjectMocks
	ProcessadorCadastroEditora processadorEditora;
	
	@Mock
	private EditoraDao editoraDao;
	
	@Mock
	private BeanUtil beanUtil;

	@Override
	public void inicializaProcessador() {
	}

	@Override
	public void inicializaDao() {
		final Editora e = getEditora(1);
		
		when(editoraDao.existeEditora(e.getSiglaEditora(), e.getNomeEditora(), e.getMunicipio().getId())).thenReturn(false);
	}

	@Test
	public void cadastro_editoraNula_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados da editora não foram preenchidos."));
		processadorEditora.cadastrarEditora(null);
	}
	
	@Test
	public void cadastro_editoraCamposObrigatoriosNaoPreenchidos_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios da editora não foram preenchidos."));
		
		Editora e = new Editora();
		processadorEditora.cadastrarEditora(e);
	}
	
	@Test
	public void cadastro_editoraJaExistenteNoBanco_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("A editora com os dados informados já existe na base de dados."));
		
		Editora e = getEditora(0);
		when(editoraDao.existeEditora(e.getSiglaEditora(), e.getNomeEditora(), e.getMunicipio().getId())).thenReturn(true);
		
		processadorEditora.cadastrarEditora(e);
	}
	
	@Test
	public void cadastro_telefonesEditoraCamposObrigatoriosNaoPreenchidos_excecao() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios do(s) telefone(s) da editora não foram preenchidos."));
		
		Editora e = getEditora(1);
		
		processadorEditora.cadastrarEditora(e);
	}
	
	private Editora getEditora(long idEditora) {
		Editora e = new Editora();
		
		e.setId(idEditora);
		e.setSiglaEditora("sigla");
		e.setNomeEditora("nome");
		e.setMunicipio(new Municipio(1));
		e.setTipoEditora(ETipoEditora.PRIVADO);
		e.setTipoNatureza(ETipoNaturezaEditora.UNIVERSITARIO);
		
		e.setTelefones(new ArrayList<TelefoneEditora>());
		e.getTelefones().add(new TelefoneEditora());
		
		return e;
	}
	
}