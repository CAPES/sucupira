package br.gov.capes.sucupira.classificacao_producao.negocio;

import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.classificacao_producao.dao.FichaDestaquePreenchidaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueDocenteDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueDocumentoDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueDocente;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueDocenteDocumento;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueDocenteDto;
import br.gov.capes.sucupira.classificacao_producao.validador.IndicacaoDestaqueDocenteValidador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorIndicacaoDestaqueDocente extends ProcessadorSucupira {
	
	@Inject
	IndicacaoDestaqueDocenteDao indicacaoDestaqueDocentedao;
	
	@Inject
	IndicacaoDestaqueDocenteValidador validator;
	
	@Inject
	private EnvioArquivoService servicoDocumento;
	
	@Inject
	private IndicacaoDestaqueDocumentoDao daoDocumento;
	
	@Inject
	private InfoUsuarioBean infoUsuario;
	
//	@Override
	public void cadastro(IndicacaoDestaqueDocenteDto entidade) throws NegocioException {
		validator.validaCadastro(entidade);
		
		IndicacaoDestaqueDocente indicacao = entidade.dtoToDominio();
		
		if(ValidatorUtil.isNotEmpty(entidade.getIdProgramaOrigemMigracao())) {
			indicacao.setPrograma(new Programa(getUsuarioLogado().getPrograma().getId()));
			indicacao.setInstituicaoEnsino(new InstituicaoEnsino(getUsuarioLogado().getIes().getId()));
		}	
		try {
			indicacaoDestaqueDocentedao.save(indicacao);
			
			if (entidade.getDocumento() != null && entidade.getDocumento().getArquivo() != null) {				
				
				if (indicacao.getDocumento() == null)
					indicacao.setDocumento(new IndicacaoDestaqueDocenteDocumento());
				
				indicacao.getDocumento().setIndicacaoDestaqueProducao(indicacao);
				anexarArquivo(indicacao.getDocumento(), null, entidade.getDocumento().getArquivo());
				
			}
			
			
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao salvar o a indicação de destaque informado.", e);
		}
	}

//	@Override
	public void altera(IndicacaoDestaqueDocenteDto entidade) throws NegocioException {
		validator.validaAlteracao(entidade);

		IndicacaoDestaqueDocenteDocumento documentoBanco = daoDocumento.findByExactField(IndicacaoDestaqueDocenteDocumento.class, "indicacaoDestaqueProducao.id", entidade.getId());
		
		try {
			indicacaoDestaqueDocentedao.updateField(IndicacaoDestaqueDocente.class, entidade.getId(), "justificativa", entidade.getJustificativa());
			indicacaoDestaqueDocentedao.updateField(IndicacaoDestaqueDocente.class, entidade.getId(), "dsUsuarioUltimaAlteracao", infoUsuario.getUsuario().getLogin());
			indicacaoDestaqueDocentedao.updateField(IndicacaoDestaqueDocente.class, entidade.getId(), "dhUltimaAlteracao", new Date());
			
			if (entidade.getDocumento() != null && entidade.getDocumento().getArquivo() != null) {
				
				if ( documentoBanco == null || entidade.getDocumento().getIdDocumento() == null || entidade.getDocumento().getIdDocumento().longValue() != documentoBanco.getIdDocumento().longValue()) {
					
					IndicacaoDestaqueDocenteDocumento documento = new IndicacaoDestaqueDocenteDocumento();
					documento.setIndicacaoDestaqueProducao(new IndicacaoDestaqueDocente(entidade.getId()));
					
					anexarArquivo(documento, documentoBanco, entidade.getDocumento().getArquivo());
				}
				
			} else if (documentoBanco != null) {
				
				remove(documentoBanco);
			}
			
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao alterar a indicação de destaque para o trabalho de conclusão selecionado.",e);
		}
	}

//	@Override
	public void remove(IndicacaoDestaqueDocenteDto entidade) throws NegocioException {
		validator.validaRemocao(entidade);
		
		IndicacaoDestaqueDocente indicacao = indicacaoDestaqueDocentedao.findByPrimaryKey(IndicacaoDestaqueDocente.class, entidade.getId());
		
		IndicacaoDestaqueDocenteDocumento documento = daoDocumento.findByExactField(
				IndicacaoDestaqueDocenteDocumento.class, "indicacaoDestaqueProducao.id", entidade.getId());
		
		boolean existeFichaPreenchida = getDao(FichaDestaquePreenchidaDao.class).existeFichaIndicacao(entidade.getId());
		
		if(existeFichaPreenchida)
			throw new NegocioException("Não é possível remover um destaque: fora do prazo para remoção.");
		
		try {
			
			if (ValidatorUtil.isNotEmpty(documento)) {
				daoDocumento.remove(documento);
			}
			
			indicacaoDestaqueDocentedao.remove(indicacao);
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao remover a indicação de destaque para o docente selecionado.",e);
		}
	}
	
	private void enviaArquivoServicoDocumento(IndicacaoDestaqueDocenteDocumento documento, Arquivo arquivo)
			throws NegocioException {
		try {
			long documentoId = servicoDocumento.inserirArquivo(arquivo, infoUsuario.getUsuario().getId(), 
					infoUsuario.getUsuario().getLogin(), TipoDocumento.ANEXO);
			
			documento.setIdDocumento(documentoId);
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao anexar o documento informado. Tente Novamente.",e);
		}
	}
	
	private void anexarArquivo(IndicacaoDestaqueDocenteDocumento documento, IndicacaoDestaqueDocenteDocumento documentoBanco, Arquivo arquivo) throws DAOException {
		
		long idArquivo = servicoDocumento.inserirArquivo(arquivo, 
								getUsuarioLogado().getPessoaFisica().getId(), 
								getUsuarioLogado().getPessoaFisica().getNmPessoa(), 
								TipoDocumento.ANEXO);
		
		if (documentoBanco == null) {
			documento.setIdDocumento(idArquivo);
			documento.setNomeDocumento(arquivo.getNome());
			save(documento);
		} else {
			documentoBanco.setIdDocumento(idArquivo);
			documentoBanco.setNomeDocumento(arquivo.getNome());
			save(documentoBanco);
		}
	}

}
