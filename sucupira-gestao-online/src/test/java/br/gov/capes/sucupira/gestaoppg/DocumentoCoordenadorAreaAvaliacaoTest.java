package br.gov.capes.sucupira.gestaoppg;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyLong;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.services.ServicoDocumento;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dao.DocumentosCoordenadorAreaAvaliacaoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ArquivoDto;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentoCoordenadorAreaAvaliacao;
import br.gov.capes.sucupira.gestaoppg.jsf.ProcessadorInserirArquivosAreaAvaliacao;

/**
 * Classe que realiza os testes unitários referentes ao processo de cadastro/alteração de um documentos de coordenação de area de avaliação.
 * @author fernandau
 *
 */
public class DocumentoCoordenadorAreaAvaliacaoTest extends AbstractSucupiraTeste {

    @InjectMocks
    private ProcessadorInserirArquivosAreaAvaliacao processadorDocumentosAvaliacao;

    @Mock
    private DocumentosCoordenadorAreaAvaliacaoDao documentosAvaliacaoDao;

    @Mock
    private EnvioArquivoService service;

    @Mock
    private ServicoDocumento servicoDocumento;

    @Override
    public void inicializaProcessador() {
        processadorDocumentosAvaliacao.setDocumentosAreaAvaliacaoDao(documentosAvaliacaoDao);
        processadorDocumentosAvaliacao.setService(service);
        processadorDocumentosAvaliacao.setServicoDocumento(servicoDocumento);

    }

    @Override
    public void inicializaDao() {
    }

    @Test
    public void cadastroDocumentoCoordAreaArquivoNulo_excecao() throws DAOException, NegocioException, ServicoDocumentosException {
        exception.expect(NegocioException.class);
        exception.expectMessage("É necessário indicar um arquivo a ser anexado.");

        processadorDocumentosAvaliacao.cadastrarDocumentos(null, AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO);
    }

    @Test
    public void cadastroDocumentoCoordAreaArquivoDuplicado_excecao() throws DAOException, NegocioException, ServicoDocumentosException {
        exception.expect(NegocioException.class);
        exception.expectMessage("Este arquivo já foi anexado anteriormente");

        DocumentoCoordenadorAreaAvaliacao documentoCoordenadorAreaAvaliacao = instanciaDocCoordenadorArea();
        List<DocumentoCoordenadorAreaAvaliacao> listaDocumento = new ArrayList<>();
        listaDocumento.add(documentoCoordenadorAreaAvaliacao);

        List<ArquivoDto> arquivoDtos = new ArrayList<>();
        ArquivoDto arquivoDTO = instanciaArquivo();
        arquivoDTO.getArquivo().setNome("ArquivoMesmoNome.tmp");
        arquivoDtos.add(arquivoDTO);

        Map<String, Object> loadedArquivo = loadedArquivoDuplicado(0);

        when(documentosAvaliacaoDao.findAllDocumentosCoordAreaAvaliacao(anyLong(), anyInt(), any(Date.class), any(Date.class), anyString(), anyString(), any(PaginacaoListagem.class)))
                .thenReturn(listaDocumento);

        when(servicoDocumento.infoArquivo(anyLong()))
                .thenReturn(loadedArquivo);

        processadorDocumentosAvaliacao.cadastrarDocumentos(arquivoDtos, AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO);
    }

    @Test
    public void alterarDocumentoCoordAreaArquivoDuplicado_excecao() throws DAOException, NegocioException, ServicoDocumentosException {
        exception.expect(NegocioException.class);
        exception.expectMessage("Este arquivo já foi anexado anteriormente");

        DocumentoCoordenadorAreaAvaliacao documentoCoordenadorAreaAvaliacao = instanciaDocCoordenadorArea();
        List<DocumentoCoordenadorAreaAvaliacao> listaDocumento = new ArrayList<>();
        listaDocumento.add(documentoCoordenadorAreaAvaliacao);

        List<ArquivoDto> arquivoDtos = new ArrayList<>();
        ArquivoDto arquivoDTO = instanciaArquivo();
        arquivoDTO.getArquivo().setNome("ArquivoMesmoNome.tmp");
        arquivoDtos.add(arquivoDTO);

        Map<String, Object> loadedArquivo = loadedArquivoDuplicado(1);

        when(documentosAvaliacaoDao
                .findAllDocumentosCoordAreaAvaliacao(anyLong(), anyInt(), any(Date.class), any(Date.class), anyString(), anyString(), any(PaginacaoListagem.class)))
                .thenReturn(listaDocumento);

        when(servicoDocumento.infoArquivo(anyLong())).thenReturn(loadedArquivo);

        processadorDocumentosAvaliacao.cadastrarDocumentos(arquivoDtos, AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO);
    }

    @Test
    public void cadastroDocumentoCoordAreaArquivoInvalido_excecao() throws DAOException, NegocioException, ServicoDocumentosException {
        exception.expect(NegocioException.class);
        exception.expectMessage("Extensão de arquivo inválido.");
        List<ArquivoDto> arquivoDtos = new ArrayList<>();
        ArquivoDto arquivoDTO = instanciaArquivo();
        arquivoDTO.getArquivo().setNome("ArquivoInvalido.exe");
        arquivoDtos.add(arquivoDTO);
        processadorDocumentosAvaliacao.cadastrarDocumentos(arquivoDtos, AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO);
    }

    @Test
    public void cadastroDocumentoCoordAreaArquivoVariosAnexos_excecao() throws DAOException, NegocioException, ServicoDocumentosException {
        exception.expect(NegocioException.class);
        exception.expectMessage("Não é possivel anexar mais de um arquivo.");
        List<ArquivoDto> arquivoDtos = new ArrayList<>();
        ArquivoDto arquivoDTO = instanciaArquivo();
        arquivoDtos.add(arquivoDTO);
        arquivoDtos.add(arquivoDTO);

        processadorDocumentosAvaliacao.cadastrarDocumentos(arquivoDtos, AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO);

    }


    @Test
    public void cadastroDocumentoCoordAreaNulo_excecao() throws DAOException, NegocioException, ServicoDocumentosException {
        exception.expect(NegocioException.class);
        exception.expectMessage("documentoCoordenadorAreaAvaliacao não pode ser nulo.");

        processadorDocumentosAvaliacao.salvarDocumentoAreaAvaliacao(null);
    }


    @Test
    public void atualizaDocumentoCoordAreaNulo_excecao() throws DAOException, NegocioException, ServicoDocumentosException {
        exception.expect(NegocioException.class);
        exception.expectMessage("documentoCoordenadorAreaAvaliacao não pode ser nulo.");

        processadorDocumentosAvaliacao.atualizarDocumentoAreaAvaliacao(null);
    }

    @Test
    public void cadastroDocumentoCoordAreaArquivoAnoEmpty_excecao() throws DAOException, NegocioException, ServicoDocumentosException {
        exception.expect(NegocioException.class);
        exception.expectMessage("Ano documento: campo deve ser de preenchimento obrigatório.");

        DocumentoCoordenadorAreaAvaliacao documentoCoordenadorAreaAvaliacao = instanciaDocCoordenadorArea();
        documentoCoordenadorAreaAvaliacao.setAnoDocumento(null);

        processadorDocumentosAvaliacao.salvarDocumentoAreaAvaliacao(documentoCoordenadorAreaAvaliacao);
    }

    @Test
    public void atualizaDocumentoCoordAreaArquivoAnoEmpty_excecao() throws DAOException, NegocioException, ServicoDocumentosException {
        exception.expect(NegocioException.class);
        exception.expectMessage("Ano documento: campo deve ser de preenchimento obrigatório.");

        DocumentoCoordenadorAreaAvaliacao documentoCoordenadorAreaAvaliacao = instanciaDocCoordenadorArea();
        documentoCoordenadorAreaAvaliacao.setAnoDocumento(null);

        processadorDocumentosAvaliacao.atualizarDocumentoAreaAvaliacao(documentoCoordenadorAreaAvaliacao);
    }

    @Test
    public void cadastroDocumentoCoordAreaArquivoAssuntoEmpty_excecao() throws DAOException, NegocioException, ServicoDocumentosException {
        exception.expect(NegocioException.class);
        exception.expectMessage("Assunto documento: campo deve ser de preenchimento obrigatório.");

        DocumentoCoordenadorAreaAvaliacao documentoCoordenadorAreaAvaliacao = instanciaDocCoordenadorArea();
        documentoCoordenadorAreaAvaliacao.setDsAssuntoDocumento(null);
        List<ArquivoDto> arquivoDtos = new ArrayList<>();
        arquivoDtos.add(instanciaArquivo());

        processadorDocumentosAvaliacao.salvarDocumentoAreaAvaliacao(documentoCoordenadorAreaAvaliacao);
    }

    @Test
    public void atualizaDocumentoCoordAreaArquivoAssuntoEmpty_excecao() throws DAOException, NegocioException, ServicoDocumentosException {
        exception.expect(NegocioException.class);
        exception.expectMessage("Assunto documento: campo deve ser de preenchimento obrigatório.");

        DocumentoCoordenadorAreaAvaliacao documentoCoordenadorAreaAvaliacao = instanciaDocCoordenadorArea();
        documentoCoordenadorAreaAvaliacao.setDsAssuntoDocumento(null);
        List<ArquivoDto> arquivoDtos = new ArrayList<>();
        arquivoDtos.add(instanciaArquivo());

        processadorDocumentosAvaliacao.atualizarDocumentoAreaAvaliacao(documentoCoordenadorAreaAvaliacao);
    }


    @Test
    public void cadastroDocumentoCoordAreaArquivoPalavraChaveEmpty_excecao() throws DAOException, NegocioException, ServicoDocumentosException {
        exception.expect(NegocioException.class);
        exception.expectMessage("Palavra chave: campo deve ser de preenchimento obrigatório.");

        DocumentoCoordenadorAreaAvaliacao documentoCoordenadorAreaAvaliacao = instanciaDocCoordenadorArea();
        documentoCoordenadorAreaAvaliacao.setDsPalavrachave(null);
        List<ArquivoDto> arquivoDtos = new ArrayList<>();
        arquivoDtos.add(instanciaArquivo());

        processadorDocumentosAvaliacao.salvarDocumentoAreaAvaliacao(documentoCoordenadorAreaAvaliacao);
    }

    @Test
    public void atualizaDocumentoCoordAreaArquivoPalavraChaveEmpty_excecao() throws DAOException, NegocioException, ServicoDocumentosException {
        exception.expect(NegocioException.class);
        exception.expectMessage("Palavra chave: campo deve ser de preenchimento obrigatório.");

        DocumentoCoordenadorAreaAvaliacao documentoCoordenadorAreaAvaliacao = instanciaDocCoordenadorArea();
        documentoCoordenadorAreaAvaliacao.setDsPalavrachave(null);
        List<ArquivoDto> arquivoDtos = new ArrayList<>();
        arquivoDtos.add(instanciaArquivo());

        processadorDocumentosAvaliacao.atualizarDocumentoAreaAvaliacao(documentoCoordenadorAreaAvaliacao);
    }


    @Test
    public void criaDocumentoCoordAreaArquivoCriar_ok() throws DAOException, NegocioException, ServicoDocumentosException {
        DocumentoCoordenadorAreaAvaliacao documentoCoordenadorAreaAvaliacao = instanciaDocCoordenadorArea();
        doNothing().when(documentosAvaliacaoDao).save(documentoCoordenadorAreaAvaliacao);
        processadorDocumentosAvaliacao.salvarDocumentoAreaAvaliacao(documentoCoordenadorAreaAvaliacao);
    }

    @Test
    public void atualizaDocumentoCoordAreaArquivoCriar_ok() throws DAOException, NegocioException, ServicoDocumentosException {
        DocumentoCoordenadorAreaAvaliacao documentoCoordenadorAreaAvaliacao = instanciaDocCoordenadorArea();
        doNothing().when(documentosAvaliacaoDao).update(documentoCoordenadorAreaAvaliacao);
        processadorDocumentosAvaliacao.atualizarDocumentoAreaAvaliacao(documentoCoordenadorAreaAvaliacao);
    }

    private ArquivoDto instanciaArquivo() {
        Arquivo arquivo = new Arquivo(0);
        arquivo.setTipo(0L);

        ArquivoDto anexo = new ArquivoDto();
        anexo.setIdTipoDoc(TipoDocumento.OUTRO_DOCUMENTO);
        anexo.setArquivo(arquivo);
        return anexo;

    }

    private static DocumentoCoordenadorAreaAvaliacao instanciaDocCoordenadorArea() {
        DocumentoCoordenadorAreaAvaliacao documentoCoordenadorAreaAvaliacao = new DocumentoCoordenadorAreaAvaliacao();
        documentoCoordenadorAreaAvaliacao.setId(0);
        documentoCoordenadorAreaAvaliacao.setAnoDocumento(9999L);
        AreaAvaliacao areaAvaliacao = new AreaAvaliacao();
        areaAvaliacao.setId(AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO);
        documentoCoordenadorAreaAvaliacao.setAreaAvaliacao(areaAvaliacao);
        documentoCoordenadorAreaAvaliacao.setDsAssuntoDocumento("Teste Unitario");
        documentoCoordenadorAreaAvaliacao.setDsPalavrachave("testeUnitario");
        return documentoCoordenadorAreaAvaliacao;
    }

    private static Map<String, Object> loadedArquivoDuplicado(Integer id) {
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("id", id);
        mapa.put("nome", "ArquivoMesmoNome.tmp");
        mapa.put("contentType", "");
        mapa.put("tamanho", 0);
        mapa.put("tipo", 0);

        return mapa;
    }

}
