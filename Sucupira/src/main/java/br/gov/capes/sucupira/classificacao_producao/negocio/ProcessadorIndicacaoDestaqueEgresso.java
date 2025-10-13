package br.gov.capes.sucupira.classificacao_producao.negocio;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueEgresso;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoEgressoDocumento;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorIndicacaoDestaqueEgresso extends ProcessadorSucupira {
	
	@Inject
	private EnvioArquivoService service;

	public void cadastrar(IndicacaoDestaqueEgresso indicacao) throws DAOException {

		validateCadastro(indicacao);
		
		save(indicacao);
		
		IndicacaoEgressoDocumento documentoBanco = getGenericDao().findByExactField(IndicacaoEgressoDocumento.class, "indicacaoDestaqueEgresso.id", indicacao.getId());
		
		if (indicacao.getDocumento() != null) {
			
			if ( documentoBanco == null || indicacao.getDocumento().getId() != documentoBanco.getId()) {
				indicacao.getDocumento().setIndicacaoDestaqueEgresso(indicacao);
				anexarArquivo(indicacao.getDocumento(), documentoBanco);
			}
				
		} else if (documentoBanco != null) {
			
			remove(documentoBanco);
		}
		
	}
	
	public void remover(IndicacaoDestaqueEgresso indicacao) throws DAOException {
		
		IndicacaoEgressoDocumento documentoBanco = getGenericDao().findByExactField(IndicacaoEgressoDocumento.class, "indicacaoDestaqueEgresso.id", indicacao.getId());
		if (documentoBanco != null)
			remove(documentoBanco);
		
		remove(indicacao);
	}
	
	private void validateCadastro(IndicacaoDestaqueEgresso indicacao)  throws DAOException {
		
	}
	
	private void anexarArquivo(IndicacaoEgressoDocumento documento, IndicacaoEgressoDocumento documentoBanco) throws DAOException {
		
		long idArquivo = service.inserirArquivo(documento.getArquivo(), 
								getUsuarioLogado().getPessoaFisica().getId(), 
								getUsuarioLogado().getPessoaFisica().getNmPessoa(), 
								TipoDocumento.ANEXO);
		
		if (documentoBanco == null) {
			documento.setIdDocumento(idArquivo);
			save(documento);
		} else {
			documentoBanco.setIdDocumento(idArquivo);
			documentoBanco.setNomeDocumento(documento.getNomeDocumento());
			save(documentoBanco);
		}
	}
	
}
