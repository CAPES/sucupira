package br.gov.capes.sucupira.classificacao_producao.negocio;

import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.negocio.IProcessador;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueDocumentoDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueTrabalhoConclusaoDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueTrabalhoConclusao;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueTrabalhoConclusaoDocumento;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueTrabalhoConclusaoDto;
import br.gov.capes.sucupira.classificacao_producao.validador.IndicacaoDestaqueTrabalhoConclusaoValidador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao.MigracaoProgramaDao;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorIndicacaoDestaqueTrabalhoConclusao extends ProcessadorSucupira implements IProcessador<IndicacaoDestaqueTrabalhoConclusaoDto>, IProcessadorIndicacaoOrdenacao<IndicacaoDestaqueTrabalhoConclusaoDto> {

	@Inject
	private IndicacaoDestaqueTrabalhoConclusaoValidador validador;
	
	@Inject
	private IndicacaoDestaqueTrabalhoConclusaoDao dao;
	
	@Inject
	private IndicacaoDestaqueDocumentoDao daoDocumento;
	
	@Inject
	private EnvioArquivoService servicoDocumento;
	
	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@Override
	public void cadastro(IndicacaoDestaqueTrabalhoConclusaoDto entidade) throws NegocioException {
		validador.validaCadastro(entidade);
		
		List<Long> idsProgramaOrigem = getDao(MigracaoProgramaDao.class).findProgramaOrigemByDestino(entidade.getProgramaId());
		
		Integer nrOrdem = dao.count(entidade.getEventoIndicacaoId(), entidade.getProgramaId(), idsProgramaOrigem) + 1;

		IndicacaoDestaqueTrabalhoConclusao indicacao = entidade.dtoToDominio();
		indicacao.setNumeroOrdem(nrOrdem);
		
		if(ValidatorUtil.isNotEmpty(entidade.getProgramaOrigemMigracaoId())) {
			indicacao.setPrograma(new Programa(getUsuarioLogado().getPrograma().getId()));
		    indicacao.setInstituicaoEnsino(new InstituicaoEnsino(getUsuarioLogado().getIes().getId()));
		}
		
		try {
			dao.save(indicacao);
			
			if (entidade.getDocumento() != null && entidade.getDocumento().getArquivo() != null) {				
				
				if (indicacao.getDocumento() == null)
					indicacao.setDocumento(new IndicacaoDestaqueTrabalhoConclusaoDocumento());
				
				indicacao.getDocumento().setIndicacaoDestaqueProducao(indicacao);
				anexarArquivo(indicacao.getDocumento(), null, entidade.getDocumento().getArquivo());
				
			}
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao cadastrar a indicação de destaque para o trabalho de conclusão selecionado.",e);
		}
		
	}
	
	@Override
	public void altera(IndicacaoDestaqueTrabalhoConclusaoDto entidade) throws NegocioException {
		validador.validaAlteracao(entidade);

		IndicacaoDestaqueTrabalhoConclusaoDocumento documentoBanco = daoDocumento.findByExactField(IndicacaoDestaqueTrabalhoConclusaoDocumento.class, "indicacaoDestaqueProducao.id", entidade.getId());
		
		try {
			dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, entidade.getId(), "justificativa", entidade.getJustificativa());
			dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, entidade.getId(), "dsUsuarioUltimaAlteracao", infoUsuario.getUsuario().getLogin());
			dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, entidade.getId(), "dhUltimaAlteracao", new Date());
			
			if (entidade.getDocumento() != null) {
				
				if ( documentoBanco == null || entidade.getDocumento().getIdDocumento() == null || entidade.getDocumento().getIdDocumento().longValue() != documentoBanco.getIdDocumento().longValue()) {
					
					IndicacaoDestaqueTrabalhoConclusaoDocumento documento = new IndicacaoDestaqueTrabalhoConclusaoDocumento();
					documento.setIndicacaoDestaqueProducao(new IndicacaoDestaqueTrabalhoConclusao(entidade.getId()));
					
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

	@Override
	public void remove(IndicacaoDestaqueTrabalhoConclusaoDto entidade) throws NegocioException {
		validador.validaRemocao(entidade);
		
		IndicacaoDestaqueTrabalhoConclusao indicacao = dao.findByPrimaryKey(IndicacaoDestaqueTrabalhoConclusao.class, entidade.getId());
		
		IndicacaoDestaqueTrabalhoConclusaoDocumento documento = daoDocumento.findByExactField(
				IndicacaoDestaqueTrabalhoConclusaoDocumento.class, "indicacaoDestaqueProducao.id", entidade.getId());
		
		reordenaIndicacoesAposRemocao(indicacao);

		try {
			
			if (ValidatorUtil.isNotEmpty(documento)) {
				daoDocumento.remove(documento);
			}
			
			dao.remove(indicacao);
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao remover a indicação de destaque para o trabalho de conclusão selecionado.",e);
		}
	}

	public void reordenaIndicacoesAposRemocao(IndicacaoDestaqueTrabalhoConclusao indicacaoRemovida) throws NegocioException {
		List<IndicacaoDestaqueTrabalhoConclusao> indicacoes = dao.findGeral(indicacaoRemovida.getEventoIndicacao().getId(), 
				indicacaoRemovida.getPrograma().getId(), null, 0, 0, null, null, null, 
				null, null, 0, 0, 0, null, null, new PaginacaoListagem(1, Integer.MAX_VALUE));
		Collections.sort(indicacoes);
		
		int ordemAtual = indicacaoRemovida.getNumeroOrdem();
		Iterator<IndicacaoDestaqueTrabalhoConclusao> i = indicacoes.iterator();
		while (i.hasNext()) {
			IndicacaoDestaqueTrabalhoConclusao atual = i.next();
			if (atual.getNumeroOrdem() > ordemAtual) {
				try {
					dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, atual.getId(), "numeroOrdem", atual.getNumeroOrdem()-1);
					dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, atual.getId(), "dsUsuarioUltimaAlteracao", infoUsuario.getUsuario().getLogin());
					dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, atual.getId(), "dhUltimaAlteracao", new Date());
				} catch (DAOException e) {
					e.printStackTrace();
					throw new NegocioException("Ocorreu um erro ao reordenar as indicações de trabalho de conclusão após a remoção.",e);
				}
			}
		}
	}

	@Override
	public void moveParaCima(IndicacaoDestaqueTrabalhoConclusaoDto entidade) throws NegocioException {
		try {
			dao.checkExitencia(IndicacaoDestaqueTrabalhoConclusao.class, entidade.getId());			
		} catch (ContentNotFoundException e) {
			throw new NegocioException("A indicação de destaque de trabalho de conclusão informada não existe.");
		}
		
		IndicacaoDestaqueTrabalhoConclusao indicacao = dao.findByPrimaryKey(IndicacaoDestaqueTrabalhoConclusao.class, entidade.getId());
		
		if (indicacao.getNumeroOrdem() == 1)
			throw new NegocioException("A indicação de trabalho de conclusão selecionada já possui número de ordem '1'.");
		
		IndicacaoDestaqueTrabalhoConclusao indicacaoAcima = dao.findUnica(indicacao.getEventoIndicacao().getId(), 
				indicacao.getPrograma().getId(), indicacao.getInstituicaoEnsino().getId(), indicacao.getNumeroOrdem()-1);
		
		try {
			dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, indicacao.getId(), "numeroOrdem", indicacaoAcima.getNumeroOrdem());
			dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, indicacao.getId(), "dsUsuarioUltimaAlteracao", infoUsuario.getUsuario().getLogin());
			dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, indicacao.getId(), "dhUltimaAlteracao", new Date());
			
			dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, indicacaoAcima.getId(), "numeroOrdem", indicacao.getNumeroOrdem());
			dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, indicacaoAcima.getId(), "dsUsuarioUltimaAlteracao", infoUsuario.getUsuario().getLogin());
			dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, indicacaoAcima.getId(), "dhUltimaAlteracao", new Date());
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao alterar o número de ordem da indicação de destaque para o trabalho de conclusão selecionado.",e);
		}
	}

	@Override
	public void moveParaBaixo(IndicacaoDestaqueTrabalhoConclusaoDto entidade) throws NegocioException {
		try {
			dao.checkExitencia(IndicacaoDestaqueTrabalhoConclusao.class, entidade.getId());			
		} catch (ContentNotFoundException e) {
			throw new NegocioException("A indicação de destaque de trabalho de conclusão informada não existe.");
		}
		
		IndicacaoDestaqueTrabalhoConclusao indicacao = dao.findByPrimaryKey(IndicacaoDestaqueTrabalhoConclusao.class, entidade.getId());
		
		List<Long> idsProgramaOrigem = getDao(MigracaoProgramaDao.class).findProgramaOrigemByDestino(entidade.getProgramaId());
		
		Integer nrOrdem = dao.count(entidade.getEventoIndicacaoId(), entidade.getProgramaId(), idsProgramaOrigem);
		if (indicacao.getNumeroOrdem() == nrOrdem)
			throw new NegocioException("A indicação de trabalho de conclusão selecionada já é a ultima na ordenação.");
		
		IndicacaoDestaqueTrabalhoConclusao indicacaoAbaixo = dao.findUnica(indicacao.getEventoIndicacao().getId(), 
				indicacao.getPrograma().getId(), indicacao.getInstituicaoEnsino().getId(), indicacao.getNumeroOrdem()+1);
		
		try {
			dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, indicacao.getId(), "numeroOrdem", indicacaoAbaixo.getNumeroOrdem());
			dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, indicacao.getId(), "dsUsuarioUltimaAlteracao", infoUsuario.getUsuario().getLogin());
			dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, indicacao.getId(), "dhUltimaAlteracao", new Date());
			
			dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, indicacaoAbaixo.getId(), "numeroOrdem", indicacao.getNumeroOrdem());
			dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, indicacaoAbaixo.getId(), "dsUsuarioUltimaAlteracao", infoUsuario.getUsuario().getLogin());
			dao.updateField(IndicacaoDestaqueTrabalhoConclusao.class, indicacaoAbaixo.getId(), "dhUltimaAlteracao", new Date());
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao alterar o número de ordem da indicação de destaque para o trabalho de conclusão selecionado.",e);
		}
	}
	
	@Override
	public void moveDePara(IndicacaoDestaqueTrabalhoConclusaoDto entidade, Integer destino) throws NegocioException {

		
	}
	
	private IndicacaoDestaqueTrabalhoConclusaoDocumento criaAssociacaoIndicacaoDocumento(
			IndicacaoDestaqueTrabalhoConclusaoDto entidade) throws NegocioException {
		IndicacaoDestaqueTrabalhoConclusaoDocumento documento = null;
		if (entidade.getDocumento() != null) {
			
			documento = new IndicacaoDestaqueTrabalhoConclusaoDocumento();
			if (ValidatorUtil.isEmpty(entidade.getDocumento().getIdDocumento()) && entidade.getDocumento().getArquivo() != null) {
				Arquivo arquivo = entidade.getDocumento().getArquivo();
				
				documento.setNomeDocumento(arquivo.getNome());
				
				enviaArquivoServicoDocumento(documento, arquivo);				
			} else {
				documento.setIdDocumento(entidade.getDocumento().getIdDocumento());
				documento.setNomeDocumento(entidade.getDocumento().getNomeDocumento());
			}
			
		}
		return documento;
	}
	
	private void enviaArquivoServicoDocumento(IndicacaoDestaqueTrabalhoConclusaoDocumento documento, Arquivo arquivo)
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
	
	private void anexarArquivo(IndicacaoDestaqueTrabalhoConclusaoDocumento documento, IndicacaoDestaqueTrabalhoConclusaoDocumento documentoBanco, Arquivo arquivo) throws DAOException {
		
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
