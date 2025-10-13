package br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio;

import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações de regras de negócio que envolvem os
 * documentos vinculados as solicitações de alteração.
 * 
 * @author Gabriel Rodrigues
 *
 */
@Stateless
public class ProcessadorSolicitacaoDocumento extends ProcessadorSucupira {

	/**
	 * Responsável pela inserção, remoção e recuperação de arquivos do banco de
	 * dados
	 */
	@Inject
	private EnvioArquivoService service;

	/**
	 * Responsável por fazer as validações de regras de negócio em relação ao
	 * Documento vinculado a Solicitação e fazer as operações no banco de dados
	 * 
	 * @param solicitacao
	 * @param tipoDocumento
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void cadastrar(SolicitacaoCoordenador solicitacao) throws DAOException, NegocioException {
		validarCadastro(solicitacao);
		
		cadastrarNovosDocumentos(solicitacao);
		removerDocumentos(solicitacao);
	}
	
	public void cadastrar(SolicitacaoCoordenador solicitacao, List<SolicitacaoDocumento> docs) throws DAOException, NegocioException {
		validarCadastro(docs);
		
		cadastrarNovosDocumentos(solicitacao, docs);
		removerDocumentos(solicitacao, docs);
	}

	private void validarCadastro(SolicitacaoCoordenador solicitacao) throws NegocioException {
		if (solicitacao.getDocumentos() == null)
			throw new NegocioException("Dados de documento da solicitação não informados.");
		
		for (SolicitacaoDocumento sd : solicitacao.getDocumentos()) {
			if (ValidatorUtil.isEmpty(sd.getTipoDocumento()))
				throw new NegocioException("Arquivo a ser anexado não possui tipo de documento informado.");
		}
	}
	
	private void validarCadastro(List<SolicitacaoDocumento> docs) throws NegocioException {
		if (docs == null)
			throw new NegocioException("Dados de documento da solicitação não informados.");
		
		for (SolicitacaoDocumento sd : docs) {
			if (sd != null  && sd.getId() > 0 && ValidatorUtil.isEmpty(sd.getTipoDocumento()))
				throw new NegocioException("Arquivo a ser anexado não possui tipo de documento informado.");
		}
	}
	
	private void cadastrarNovosDocumentos(SolicitacaoCoordenador solicitacao) throws DAOException {
		for (SolicitacaoDocumento sd : solicitacao.getDocumentos()) {
			if (ValidatorUtil.isEmpty(sd)) {
				long idDocumento = service.inserirArquivo(sd.getArquivo(),
						solicitacao.getRelacionamento().getPessoa().getId(),
						solicitacao.getRelacionamento().getPessoa().getNmPessoa(), sd.getTipoDocumento().getId());
				sd.getArquivo().setId(idDocumento);
				sd.setSolicitacao(solicitacao);
				sd.setIdDocumento(idDocumento);

				save(sd);
			}
		}
	}
	
	private void cadastrarNovosDocumentos(SolicitacaoCoordenador solicitacao, List<SolicitacaoDocumento> docs) throws DAOException {
		for (SolicitacaoDocumento sd : docs) {
			if (sd != null && sd.getArquivo() != null && ValidatorUtil.isEmpty(sd)) {
				long idDocumento = service.inserirArquivo(sd.getArquivo(),
						solicitacao.getRelacionamento().getPessoa().getId(),
						solicitacao.getRelacionamento().getPessoa().getNmPessoa(), sd.getTipoDocumento().getId());
				sd.getArquivo().setId(idDocumento);
				sd.setSolicitacao(solicitacao);
				sd.setIdDocumento(idDocumento);

				save(sd);
			}
		}
	}

	private void removerDocumentos(SolicitacaoCoordenador solicitacao) throws DAOException {
		List<SolicitacaoDocumento> documentosBanco = getGenericDao().findByField(SolicitacaoDocumento.class, "solicitacao.id", solicitacao.getId());
		for (SolicitacaoDocumento sdBanco : documentosBanco) {
			if (!solicitacao.getDocumentos().contains(sdBanco))
				remove(sdBanco);
		}
	}
	
	private void removerDocumentos(SolicitacaoCoordenador solicitacao, List<SolicitacaoDocumento> docs) throws DAOException {
		List<SolicitacaoDocumento> documentosBanco = getGenericDao().findByField(SolicitacaoDocumento.class, "solicitacao.id", solicitacao.getId());
		for (SolicitacaoDocumento sdBanco : documentosBanco) {
			if (!docs.contains(sdBanco))
				remove(sdBanco);
		}
	}
}