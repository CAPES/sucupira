package br.gov.capes.arq.services;

import java.io.InputStream;
import java.util.Map;

import javax.enterprise.context.RequestScoped;
import javax.inject.Named;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;
import org.cadastrodocumentos.modelo.Documento;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.dominio.Aplicacao;
import br.gov.capes.cadastrodocumentos.ServicoDocumentos;

/**
 * A classe tem por finalidade reunir todos os métodos relacionados a gerência de Documentos
 * que são feitos utilziando os webservices da receita e da capes 
 * 
 * @author Caio César
 *
 */
@RequestScoped
@Named
public class ServicoDocumento {

	private ServicoDocumentos servicoDocumentos;

	public ServicoDocumento() throws DAOException {
		String pontoEntrada = ParametroHelper.getInstance().getParametro(ParametrosGerais.ENDRECO_CADASTRO_DOCUMENTOS);
		//String pontoEntrada = "http://172.19.200.88:8080/cadastrodocumentos/rest";
		//Criar classe com ponto de entarda
		servicoDocumentos = new ServicoDocumentos(pontoEntrada);
	}
	
	/**
	 * Método responsável pela inserção de um Documento
	 * 
	 * @param doc
	 * @return
	 * @throws ArqException
	 * @throws DAOException
	 * @throws ServicoDocumentosException
	 */
	public long inserirDocumento(Documento doc) throws ArqException,DAOException, ServicoDocumentosException {
		
		doc.setIdSistema(Aplicacao.SUCUPIRA);
		
		long idArquivo = servicoDocumentos.upload(doc);

		return idArquivo;

	}

	public Map<String, Object> infoArquivo(Long idArquivo) throws ServicoDocumentosException{
		return servicoDocumentos.infoDocumento(idArquivo,Aplicacao.SUCUPIRA);
	}
	
	public Map<String, Object> infoArquivoFoto(Long idArquivo) throws ServicoDocumentosException{
		return servicoDocumentos.infoDocumento(idArquivo, Aplicacao.MEUS_DADOS);
	}

	public InputStream recuperarArquivo(Long idArquivo) throws ServicoDocumentosException{
		return servicoDocumentos.recuperarArquivo(idArquivo,Aplicacao.SUCUPIRA);
	}
	
	public InputStream recuperarArquivoFoto(Long idArquivo) throws ServicoDocumentosException{
		return servicoDocumentos.recuperarArquivo(idArquivo, Aplicacao.MEUS_DADOS);
	}

	public void removeArquivo(Long idArquivo) throws ServicoDocumentosException{
		servicoDocumentos.removerDocumento(idArquivo,Aplicacao.SUCUPIRA);
	}

	public Boolean existeExtensao(String extensao) throws ServicoDocumentosException{
		return servicoDocumentos.existeExtensao(extensao);
	}


}
