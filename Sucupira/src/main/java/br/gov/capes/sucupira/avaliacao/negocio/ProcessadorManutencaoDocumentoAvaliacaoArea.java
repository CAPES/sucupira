package br.gov.capes.sucupira.avaliacao.negocio;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.DocumentoAvaliacaoArea;
import br.gov.capes.sucupira.avaliacao.dominio.HistoricoDocumentoAvaliacaoArea;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorManutencaoDocumentoAvaliacaoArea extends ProcessadorSucupira {
	
	@Inject
	private EnvioArquivoService envioArquivoService;
	
	public void substituirDocumentoAvaliacaoArea(DocumentoAvaliacaoArea documentoAvaliacaoArea, Arquivo arquivo) throws DAOException, NegocioException {
		long idArquivo = envioArquivoService.inserirArquivo(arquivo, getUsuarioLogado().getId(), getUsuarioLogado().getLogin(), TipoDocumento.RELATORIO_AVALIACAO_AREA);
		
		if (idArquivo != documentoAvaliacaoArea.getIdDocumento()) {
			if (idArquivo == 0)
				throw new NegocioException("Ocorreu um erro ao anexar o arquivo informado.");
			
			getGenericDao().updateField(DocumentoAvaliacaoArea.class, documentoAvaliacaoArea.getId(), "idDocumento", idArquivo);
			
		} else {
			throw new NegocioException("O documento que você deseja inserir é o mesmo Documento de Avaliação de Área para esse Período e Etapa de Avaliação.");
		}
	}
	
	public void substituirDocumentoRegistrarHistoricoAvaliacaoArea(DocumentoAvaliacaoArea documentoAvaliacaoArea, Arquivo arquivo) throws DAOException, NegocioException {
		long idArquivo = envioArquivoService.inserirArquivo(arquivo, getUsuarioLogado().getId(), getUsuarioLogado().getLogin(), TipoDocumento.RELATORIO_AVALIACAO_AREA);
		
		if (idArquivo != documentoAvaliacaoArea.getIdDocumento()) {
			if (idArquivo == 0)
				throw new NegocioException("Ocorreu um erro ao anexar o arquivo informado.");
			
			HistoricoDocumentoAvaliacaoArea historico = new HistoricoDocumentoAvaliacaoArea();
			historico.setDocumento(documentoAvaliacaoArea);
			historico.setIdDocumento(documentoAvaliacaoArea.getIdDocumento());
			historico.setDhCadastro(documentoAvaliacaoArea.getDhUltimaAlteracao());
			
			save(historico);
			
			documentoAvaliacaoArea.setIdDocumento(idArquivo);
			
			update(documentoAvaliacaoArea);
			
		} else {
			throw new NegocioException("O documento que você deseja inserir é o mesmo Documento de Avaliação de Área para esse Período e Etapa de Avaliação.");
		}
	}

}