package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.avaliacao.dao.SubDiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações de proposta de negócio que
 * envolve a Diligência de Documento
 * 
 * @author Taeko Elias
 *
 */
@Stateless
public class ProcessadorDiligenciaDocumento extends ProcessadorSucupira {
	
	/** Responsável pelo envio de arquivos */
	@Inject
	private EnvioArquivoService service;
	
	/**
	 * Método responsável pelo cadastro de sub Diligências
	 * 
	 * @param subDiligencia
	 * @param documento
	 * @param tipoDocumento
	 * @throws ArqException 
	 * @throws DAOException 
	 */
	public void cadastrar(SubDiligencia subDiligencia, Arquivo documento, Long tipoDocumento, boolean isRelatorioVisita) throws DAOException, ArqException{
		
		validarSubDiligencia(subDiligencia);
		if (documento != null) {
		cadastrarArquivo(documento, tipoDocumento);
		associarArquivo(subDiligencia, documento, isRelatorioVisita);
		}
	}
	
	private void associarArquivo(SubDiligencia subDiligencia, Arquivo documento, boolean isRelatorioVisita) throws DAOException, NegocioException{
		List<DiligenciaDocumento> dilDoc = getGenericDao().findByFields(DiligenciaDocumento.class, 
				new String[]{"subDiligencia.id","idDocumento"}, new Object[]{subDiligencia.getId(), documento.getId()});
		if (ValidatorUtil.isNotEmpty(dilDoc))
			throw new NegocioException("Não foi possível realizar o upload do arquivo '"+documento.getNome()+"', pois o mesmo já foi associado a diligência.");
		
		if (isRelatorioVisita){
			DiligenciaDocumento relatorio = getDao(SubDiligenciaDao.class).findRelatorioVisitaSubDiligencia(subDiligencia.getId());
			
			if (ValidatorUtil.isNotEmpty(relatorio))
				throw new NegocioException("Já existe um relatório de visita associado a diligência selecionada.");
			
		}
		
		DiligenciaDocumento diligenciaDoc = new DiligenciaDocumento();
		diligenciaDoc.setSubDiligencia(subDiligencia);
		diligenciaDoc.setIdDocumento(documento.getId());
		diligenciaDoc.setArquivo(documento);
		diligenciaDoc.setRelatorioVisita(isRelatorioVisita);
		
		saveOrUpdate(diligenciaDoc);
		
		subDiligencia.getDocumentos().add(diligenciaDoc);
	}
	
	private void cadastrarArquivo (Arquivo documento, long tipoDocumento) throws DAOException, ArqException{
		
		
		validarArquivo(documento);
		
		
		PessoaFisica pessoa = new PessoaFisica();
		
		if (getUsuarioLogado() != null)
			pessoa = getUsuarioLogado().getPessoaFisica();
		else if (getUsuarioPublico() != null)
			pessoa = getUsuarioPublico().getPessoaFisica();
		else
			throw new NegocioException("Não foi possível recuperar as informações do usuário logado.");
		
		
		long idDocumento = service.inserirArquivo(documento, 
							pessoa.getId(),pessoa.getNmPessoa(),
							tipoDocumento);
		
		Arquivo arq = getArquivo(idDocumento);
		
		if (arq != null){
			if(arq.getTipo() != tipoDocumento){
				idDocumento = 0;
				throw new NegocioException("Não foi possível realizar o upload do arquivo, pois o mesmo " +
						   "já se encontra associado a outro tipo de documento na base de dados.");
			}
		} else {
			throw new NegocioException("Não foi possível recuperar as informações do arquivo.");
		}
		
		documento.setId(idDocumento);
		
	}
	
	/**
	 * Método responsável pela remoção de sub Diligências
	 * 
	 * @param subDiligencia
	 * @param documento
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void remover(SubDiligencia subDiligencia, Arquivo documento) throws NegocioException, DAOException {
		
		validarArquivo(documento);
		validarSubDiligencia(subDiligencia);
		
		List<DiligenciaDocumento> dilDoc = getGenericDao().findByFields(DiligenciaDocumento.class, new String[]{"subDiligencia.id","idDocumento"}, new Object[]{subDiligencia.getId(), documento.getId()});
		
		if (ValidatorUtil.isEmpty(dilDoc))
			throw new NegocioException("Não foi encontrada a associado entre o arquivo informado e a diligência.");
		else if (dilDoc.size() == 1){
			DiligenciaDocumento diligenciaDoc = dilDoc.get(0);
			remove(diligenciaDoc);
			
			subDiligencia.getDocumentos().remove(diligenciaDoc);
		}
		
		
	}
	
	/**
	 * Método responsável pela associação de arquivos a sub Diligência
	 * 
	 * @param subDiligencia
	 * @throws NegocioException
	 */
	private void validarSubDiligencia(SubDiligencia subDiligencia) throws NegocioException{
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		if (ValidatorUtil.isEmpty(subDiligencia))
			lista.addErro("O arquivo não pode ser associado/desassociado, pois não foi possível recuperar as informações necessárias da diligência.");
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	/**
	 * Método responsável por associar o documento a uma Diligência
	 * 
	 * @param documento
	 * @throws NegocioException
	 */
	private void validarArquivo(Arquivo documento) throws NegocioException{
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (ValidatorUtil.isEmpty(documento))
			lista.addErro("Não foi encontrado arquivo para associar/desassociar a diligência.");
		else {
			if (ValidatorUtil.isEmpty(documento.getNome()))
				lista.addErro("Não foi possivel associar/desassociar um arquivo sem nome.");
		}
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	/**
	 * Responsável por recuperar o arquivo para envio
	 * 
	 * @param idArquivo
	 * @return
	 * @throws NegocioException 
	 */
	private Arquivo getArquivo(long idArquivo) throws NegocioException {
		if(idArquivo == 0)
			return null;
		
		Map<String, Object> info = null;
		try {
			info = service.infoArquivo(idArquivo);
		} catch (ServicoDocumentosException e) {
			throw new NegocioException("Ocorreu algum erro ao tentar recuperar informações do arquivo anexado.");
		}
		
		if(info == null || info.isEmpty() || info.get("nome") == null)
			return null;
		
		Arquivo arquivo = new Arquivo(info);
		
		return arquivo;
	}

}