package br.gov.capes.sucupira.gestaoppg.negocio;

import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.DocumentacaoDetalheDao;
import br.gov.capes.sucupira.gestaoppg.dao.DocumentacaoDetalhePersistDao;
import br.gov.capes.sucupira.gestaoppg.dao.DocumentacaoDocumentoDao;
import br.gov.capes.sucupira.gestaoppg.dao.DocumentacaoProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentacaoDetalhe;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por validas as regras de négocio e executas as operações sobre o caso de uso Documentação de Programas
 * 
 * @author taeko
 *
 */
@Stateless
public class ProcessadorDocumentacaoPrograma extends ProcessadorSucupira {

	@Inject
	private DocumentacaoDetalheDao daoDetalhe;
	
	@Inject
	private DocumentacaoDetalhePersistDao dao;
	
	@Inject
	private DocumentacaoDocumentoDao daoDocumento;
	
	@Inject
	private DocumentacaoProgramaDao daoPrograma;
	
	/** Responsável pelo envio de arquivo */
	@Inject
	private EnvioArquivoService envioArquivoService;
	
	public void cadastra(DocumentacaoDetalhe detalhe, List<DocumentacaoDocumento> documentos, List<Programa> programas) throws NegocioException, DAOException{

		valida(detalhe, documentos, programas);
		
		dao.save(detalhe);
		inseriDocumentos(detalhe, documentos);
		inseriProgramas(detalhe, programas);
		
		dao.finalizarProcesso();
			
	}

	public void remove(DocumentacaoDetalhe detalhe) throws DAOException {
		
		List<DocumentacaoPrograma> programasBase = daoPrograma.findByDocumentacaoDetalhe(detalhe.getId());
		for (DocumentacaoPrograma docPrograma : programasBase)
			dao.remove(docPrograma);
		
		List<DocumentacaoDocumento> documentosBase = daoDocumento.findByDocumentacaoDetalhe(detalhe.getId());
		for (DocumentacaoDocumento docDocumento : documentosBase)
			dao.remove(docDocumento);
		
		dao.remove(detalhe);
		
	}
	
	/**
	 * Responsável pelo cadastro/remoção das associações de programas e documentação
	 * @param detalhe
	 * @param programas
	 * @throws DAOException
	 */
	private void inseriProgramas(DocumentacaoDetalhe detalhe,
			List<Programa> programas) throws DAOException {
		List<DocumentacaoPrograma> programasBase = daoPrograma.findByDocumentacaoDetalhe(detalhe.getId());
		for (Programa programa : programas){
			boolean existe = false;
			for (DocumentacaoPrograma entidade : programasBase){
				if (programa.equals(entidade.getPrograma())){
					existe = true;
					break;
				}
			}
			
			if (!existe){
				DocumentacaoPrograma entidade = new DocumentacaoPrograma();
				entidade.setDetalhe(detalhe);
				entidade.setPrograma(programa);
				
				dao.save(entidade);
			}
			
		}
		
		for (DocumentacaoPrograma entidade : programasBase){
			boolean existe = false;
			for (Programa programa : programas){
				if (programa.equals(entidade.getPrograma())){
					existe = true;
					break;
				}
			}
			
			if (!existe){
				dao.remove(entidade);
			}
		}
	}

	/**
	 * Responsável pelo cadastro/remoção das associações de anexos e documentação
	 * @param detalhe
	 * @param documentos
	 * @throws DAOException
	 */
	private void inseriDocumentos(DocumentacaoDetalhe detalhe, List<DocumentacaoDocumento> documentos) throws DAOException {
		
		List<DocumentacaoDocumento> documentosBase = daoDocumento.findByDocumentacaoDetalhe(detalhe.getId());
		for (DocumentacaoDocumento docBase : documentosBase){
			if (!documentos.contains(docBase))
				dao.remove(docBase);
		}
		
		for (DocumentacaoDocumento doc : documentos){
			if (doc.getId() == 0){
				long idArquivo = envioArquivoService.inserirArquivo(doc.getArquivo(), getUsuarioLogado().getId(), 
						getUsuarioLogado().getLogin(), doc.getTipoDocumento().getId());
				doc.setIdDocumento(idArquivo);
				doc.setDetalhe(detalhe);
				
				dao.save(doc);
			} else {
				dao.update(doc);
			}
		}
	}

	/**
	 * Validas as regras para inserção/alteração de documentação de programas
	 * @param detalhe
	 * @param documentos
	 * @param programas
	 * @throws NegocioException
	 */
	private void valida(DocumentacaoDetalhe detalhe, List<DocumentacaoDocumento> documentos, List<Programa> programas) throws NegocioException {
		validaDetalhe(detalhe);
		validaDocumentos(documentos);
		if (programas.isEmpty()) 
			throw new NegocioException("É necessário associar, ao menos, um programa para continuar o cadastro.");
	}

	/**
	 * Validas as regras para inserção/alteração, especificamente, dos documentos
	 * @param documentos
	 * @throws NegocioException
	 */
	private void validaDocumentos(List<DocumentacaoDocumento> documentos) throws NegocioException {

		if (!documentos.isEmpty()) {
			for (DocumentacaoDocumento documento : documentos){
				if (documento.getId() == 0){
					validaAnexo(documento.getArquivo());
				}
			}			
		} else { 
			throw new NegocioException("É necessário adicionar, ao menos, um documento para continuar o cadastro.");
		}
	}

	/**
	 * Validas as regras para inserção/alteração, especificamente, dos arquivos. 
	 * Seu tamanho, extenção e etc..
	 * @param arquivo
	 * @throws NegocioException
	 */
	private void validaAnexo(Arquivo arquivo) throws NegocioException{
		ListaMensagens lista = new ListaMensagens();
		
		if(arquivo != null){
			if(arquivo.getTamanho() > (DocumentacaoDocumento.LIMITE_TAMANHO_ARQUIVO*2))		
				lista.addErro("Não é possível anexar o arquivo '"+arquivo.getNome()+"', pois seu tamanho é superior a "+((DocumentacaoDocumento.LIMITE_TAMANHO_ARQUIVO*2)/1024/1024)+"MB.");
			
			try {
				if(!envioArquivoService.existeExtensaoArquivo(arquivo))
					lista.addErro("O arquivo '"+arquivo.getNome()+"' possui uma extensão não suportada pela plataforma (." + arquivo.getExtensao()+").");
			} catch (ServicoDocumentosException e) {
				throw new NegocioException("Erro ao validar a extensão do arquivo '"+arquivo.getNome()+"'", e);
			}
		} else {
			lista.addErro("Nenhum arquivo foi anexado.");
		}
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	/**
	 * Validas as regras para inserção/alteração, especificamente, dos detalhes da documentação
	 * 
	 * @param detalhe
	 * @throws NegocioException
	 */
	private void validaDetalhe(DocumentacaoDetalhe detalhe)
			throws NegocioException {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(detalhe.getAssunto(), "Assunto", lista);
		ValidatorUtil.validateMaxCaracteres(detalhe.getAssunto(), 1000, "Assunto", lista);
		ValidatorUtil.validateNumeroInteiro(String.valueOf(detalhe.getAnoBase()), "Ano Base", lista);
		ValidatorUtil.validateRequired(detalhe.getAnoBase(),lista,String.format(MensagensArquitetura.CAMPO_MAIOR_ZERO, "Ano Base"));
		
		if(daoDetalhe.existeDocumentacaoDetalhe(detalhe.getId(), detalhe.getAssunto(), detalhe.getAnoBase()))
			lista.addErro("Já existe outra documentação com o mesmo assunto e ano base cadastrada.");
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
}
