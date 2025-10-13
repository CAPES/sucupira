package br.gov.capes.sucupira.minter_dinter.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.minter_dinter.dao.DocumentoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DocumentoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado nas operações dos anexos do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorAnexosProjetoMinterDinter extends ProcessadorSucupira {
	
	/** Responsável pela inserção, remoção e recuperação de arquivos do banco de dados */
	@Inject
	private EnvioArquivoService service;
	
	public void cadastrar(PropostaMinterDinter obj,List<DocumentoMinterDinter> docs) throws Exception {
		
		List<DocumentoMinterDinter> anexosBase = getDao(DocumentoMinterDinterDao.class).findAnexosByProjeto(obj.getId());
		
		for (DocumentoMinterDinter doc : docs){
			doc.setProposta(obj);
			boolean existe = false;
			if (doc.getId() != 0){
				for (DocumentoMinterDinter docBase : anexosBase){
					if (doc.getTipoDocumento().getId() == docBase.getTipoDocumento().getId()){
						existe = true;
						if (doc.getArquivo() == null)
							remove(doc);
						else if (doc.getArquivo().getId() != docBase.getIdDocumento())
							anexar(doc);
					}
				}
			}
			
			if (!existe && doc.getArquivo() != null){
				anexar(doc);
			}
		}
		
		getGenericDao().updateField(PropostaMinterDinter.class, obj.getId(), "justificativaDiligencia", obj.getJustificativaDiligencia());
		
	}

	private void anexar(DocumentoMinterDinter documento) throws DAOException, ArqException{
		
		documento.setDhUltimaAlteracao(new Date());
		long idArquivo = 0;
		if (getUsuarioLogado() != null){
			documento.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			idArquivo = service.inserirArquivo(documento.getArquivo(), getUsuarioLogado().getPessoaFisica().getId(), 
					getUsuarioLogado().getPessoaFisica().getNmPessoa(), documento.getArquivo().getTipo());			
		}
		else {
			documento.setDsUsuarioUltimaAlteracao(getUsuarioPublico().getLogin());
			idArquivo = service.inserirArquivo(documento.getArquivo(), getUsuarioPublico().getPessoaFisica().getId(), 
					getUsuarioPublico().getPessoaFisica().getNmPessoa(), documento.getArquivo().getTipo());
		}
		documento.setIdDocumento(idArquivo);
		
		save(documento);
		
	}
	
}
