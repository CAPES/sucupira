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
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueDocumentoDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueProducaoDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueProducao;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueProducaoDocumento;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueProducaoDto;
import br.gov.capes.sucupira.classificacao_producao.validador.IndicacaoDestaqueProducaoValidador;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorIndicacaoDestaqueProducao extends ProcessadorSucupira implements IProcessador<IndicacaoDestaqueProducaoDto>, IProcessadorIndicacaoOrdenacao<IndicacaoDestaqueProducaoDto> {

	@Inject
	private IndicacaoDestaqueProducaoValidador validador;
	
	@Inject
	private IndicacaoDestaqueProducaoDao dao;
	
	@Inject
	private IndicacaoDestaqueDocumentoDao daoDocumento;
	
	@Inject
	private EnvioArquivoService servicoDocumento;
	
	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@Override
	public void cadastro(IndicacaoDestaqueProducaoDto entidade) throws NegocioException {
		validador.validaCadastro(entidade);
		
		Integer nrOrdem = dao.count(entidade.getEventoIndicacaoId(), entidade.getProgramaId()) + 1;

		IndicacaoDestaqueProducao indicacao = entidade.dtoToDominio();
		indicacao.setNumeroOrdem(nrOrdem);
		
		try {
			dao.save(indicacao);
			
			if (entidade.getDocumento() != null && entidade.getDocumento().getArquivo() != null) {				
				
				if (indicacao.getDocumento() == null)
					indicacao.setDocumento(new IndicacaoDestaqueProducaoDocumento());
				
				indicacao.getDocumento().setIndicacaoDestaqueProducao(indicacao);
				anexarArquivo(indicacao.getDocumento(), null, entidade.getDocumento().getArquivo());
				
			}
			
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao cadastrar a indicação de destaque para a produção intelectual/trabalho de conclusão selecionado.",e);
		}
		
	}

	@Override
	public void altera(IndicacaoDestaqueProducaoDto entidade) throws NegocioException {
		validador.validaAlteracao(entidade);

		IndicacaoDestaqueProducaoDocumento documentoBanco = daoDocumento.findByExactField(
				IndicacaoDestaqueProducaoDocumento.class, "indicacaoDestaqueProducao.id", entidade.getId());
		
		try {
			dao.updateField(IndicacaoDestaqueProducao.class, entidade.getId(), "justificativa", entidade.getJustificativa());
			dao.updateField(IndicacaoDestaqueProducao.class, entidade.getId(), "dsUsuarioUltimaAlteracao", infoUsuario.getUsuario().getLogin());
			dao.updateField(IndicacaoDestaqueProducao.class, entidade.getId(), "dhUltimaAlteracao", new Date());
			
			if (entidade.getDocumento() != null) {
				
				if ( documentoBanco == null || entidade.getDocumento().getIdDocumento() == null || entidade.getDocumento().getIdDocumento().longValue() != documentoBanco.getIdDocumento().longValue()) {
					
					IndicacaoDestaqueProducaoDocumento documento = new IndicacaoDestaqueProducaoDocumento();
					documento.setIndicacaoDestaqueProducao(new IndicacaoDestaqueProducao(entidade.getId()));
					
					anexarArquivo(documento, documentoBanco, entidade.getDocumento().getArquivo());
				}
				
			} else if (documentoBanco != null) {
				
				remove(documentoBanco);
			}
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao alterar a indicação de destaque para a produção intelectual/trabalho de conclusão selecionado.",e);
		}
	}

	@Override
	public void remove(IndicacaoDestaqueProducaoDto entidade) throws NegocioException {
		validador.validaRemocao(entidade);
		validaExistenciaFichaPreenchida(entidade.getId());
		
		IndicacaoDestaqueProducao indicacao = dao.findByPrimaryKey(IndicacaoDestaqueProducao.class, entidade.getId());
		
		IndicacaoDestaqueProducaoDocumento documento = daoDocumento.findByExactField(
				IndicacaoDestaqueProducaoDocumento.class, "indicacaoDestaqueProducao.id", entidade.getId());
		
		indicacao.setProgramaIes(entidade.getProgramaIes());
		
		reordenaIndicacoesAposRemocao(indicacao);

		try {
			
			if (ValidatorUtil.isNotEmpty(documento)) {
				daoDocumento.remove(documento);
			}
			
			dao.remove(indicacao);
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao remover a indicação de destaque para a produção intelectual/trabalho de conclusão selecionado.",e);
		}
	}
	
	public void validaExistenciaFichaPreenchida(long idIndicacaoDestaqueProducao) throws NegocioException {
		
		boolean possuiFichaAvaliacaoPreenchida = dao.verificarExistenciaFichaAvaliacaoPreenchida(idIndicacaoDestaqueProducao);
		if(possuiFichaAvaliacaoPreenchida)
			throw new NegocioException("Não é possível a remoção. Já existe ficha de avaliação associada à produção/TCC.");
		
	}


	public void reordenaIndicacoesAposRemocao(IndicacaoDestaqueProducao indicacaoRemovida) throws NegocioException {
		List<IndicacaoDestaqueProducao> indicacoes = dao.findGeral(indicacaoRemovida.getEventoIndicacao().getId(), 
				indicacaoRemovida.getPrograma().getId(),null, indicacaoRemovida.getProgramaIes().getPrincipal() ? 0 :indicacaoRemovida.getProgramaIes().getInstituicaoEnsino().getId() , 0, null, 
				null, null, null, null, 0, 0, 0, new PaginacaoListagem(1, Integer.MAX_VALUE));
		
		Collections.sort(indicacoes);
		
		int ordemAtual = indicacaoRemovida.getNumeroOrdem();
		Iterator<IndicacaoDestaqueProducao> i = indicacoes.iterator();
		while (i.hasNext()) {
			IndicacaoDestaqueProducao atual = i.next();
			if (atual.getNumeroOrdem() > ordemAtual ) {
				try {
					dao.updateField(IndicacaoDestaqueProducao.class, atual.getId(), "numeroOrdem", atual.getNumeroOrdem()-1);
					dao.updateField(IndicacaoDestaqueProducao.class, atual.getId(), "dsUsuarioUltimaAlteracao", infoUsuario.getUsuario().getLogin());
					dao.updateField(IndicacaoDestaqueProducao.class, atual.getId(), "dhUltimaAlteracao", new Date());
				} catch (DAOException e) {
					e.printStackTrace();
					throw new NegocioException("Ocorreu um erro ao reordenar as indicações de produção intelectual/trabalho de conclusão após a remoção.",e);
				}
			}
		}
	}

	@Override
	public void moveParaCima(IndicacaoDestaqueProducaoDto entidade) throws NegocioException {
		try {
			dao.checkExitencia(IndicacaoDestaqueProducao.class, entidade.getId());			
		} catch (ContentNotFoundException e) {
			throw new NegocioException("A indicação de destaque de produção intelectual/trabalho de conclusão informada não existe.");
		}
		
		IndicacaoDestaqueProducao indicacao = dao.findByPrimaryKey(IndicacaoDestaqueProducao.class, entidade.getId());
		
		if (indicacao.getNumeroOrdem() == 1)
			throw new NegocioException("A indicação de produção intelectual/trabalho de conclusão selecionada já possui número de ordem '1'.");
		
		IndicacaoDestaqueProducao indicacaoAcima = dao.findUnica(indicacao.getEventoIndicacao().getId(), 
				indicacao.getPrograma().getId(), indicacao.getInstituicaoEnsino().getId(), indicacao.getNumeroOrdem()-1);
		
		try {
			dao.updateField(IndicacaoDestaqueProducao.class, indicacao.getId(), "numeroOrdem", indicacaoAcima.getNumeroOrdem());
			dao.updateField(IndicacaoDestaqueProducao.class, indicacao.getId(), "dsUsuarioUltimaAlteracao", infoUsuario.getUsuario().getLogin());
			dao.updateField(IndicacaoDestaqueProducao.class, indicacao.getId(), "dhUltimaAlteracao", new Date());
			
			dao.updateField(IndicacaoDestaqueProducao.class, indicacaoAcima.getId(), "numeroOrdem", indicacao.getNumeroOrdem());
			dao.updateField(IndicacaoDestaqueProducao.class, indicacaoAcima.getId(), "dsUsuarioUltimaAlteracao", infoUsuario.getUsuario().getLogin());
			dao.updateField(IndicacaoDestaqueProducao.class, indicacaoAcima.getId(), "dhUltimaAlteracao", new Date());
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao alterar o número de ordem da indicação de destaque para a produção intelectual/trabalho de conclusão selecionado.",e);
		}
	}

	@Override
	public void moveParaBaixo(IndicacaoDestaqueProducaoDto entidade) throws NegocioException {
		try {
			dao.checkExitencia(IndicacaoDestaqueProducao.class, entidade.getId());			
		} catch (ContentNotFoundException e) {
			throw new NegocioException("A indicação de destaque da produção intelectual/trabalho de conclusão informada não existe.");
		}
		
		IndicacaoDestaqueProducao indicacao = dao.findByPrimaryKey(IndicacaoDestaqueProducao.class, entidade.getId());
		Integer nrOrdem = dao.count(entidade.getEventoIndicacaoId(), entidade.getProgramaId());
		if (indicacao.getNumeroOrdem() == nrOrdem)
			throw new NegocioException("A indicação de produção intelectual/trabalho de conclusão selecionada já é a ultima na ordenação.");
		
		IndicacaoDestaqueProducao indicacaoAbaixo = dao.findUnica(indicacao.getEventoIndicacao().getId(), 
				indicacao.getPrograma().getId(), indicacao.getInstituicaoEnsino().getId(), indicacao.getNumeroOrdem()+1);
		
		try {
			dao.updateField(IndicacaoDestaqueProducao.class, indicacao.getId(), "numeroOrdem", indicacaoAbaixo.getNumeroOrdem());
			dao.updateField(IndicacaoDestaqueProducao.class, indicacao.getId(), "dsUsuarioUltimaAlteracao", infoUsuario.getUsuario().getLogin());
			dao.updateField(IndicacaoDestaqueProducao.class, indicacao.getId(), "dhUltimaAlteracao", new Date());
			
			dao.updateField(IndicacaoDestaqueProducao.class, indicacaoAbaixo.getId(), "numeroOrdem", indicacao.getNumeroOrdem());
			dao.updateField(IndicacaoDestaqueProducao.class, indicacaoAbaixo.getId(), "dsUsuarioUltimaAlteracao", infoUsuario.getUsuario().getLogin());
			dao.updateField(IndicacaoDestaqueProducao.class, indicacaoAbaixo.getId(), "dhUltimaAlteracao", new Date());
		} catch (DAOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao alterar o número de ordem da indicação de destaque para a produção intelectual/trabalho de conclusão selecionado.",e);
		}
	}
	
	@Override
	public void moveDePara(IndicacaoDestaqueProducaoDto entidade, Integer destino) throws NegocioException {
		try {
			dao.checkExitencia(IndicacaoDestaqueProducao.class, entidade.getId());			
		} catch (ContentNotFoundException e) {
			throw new NegocioException("A indicação de destaque da produção intelectual/trabalho de conclusão informada não existe.");
		}
		
		if (destino <= 0)
			throw new NegocioException("A posição de destino da indicação é anterior a primeira posição.");

		IndicacaoDestaqueProducao indicacao = dao.findByPrimaryKey(IndicacaoDestaqueProducao.class, entidade.getId());
		Integer nrOrdem = dao.count(indicacao.getEventoIndicacao().getId(), indicacao.getPrograma().getId());
		if (destino > nrOrdem)
			throw new NegocioException("A posição de destino da indicação é maior que o número de itens indicados.");
		
		List<IndicacaoDestaqueProducao> indicacoes = dao.findGeral(indicacao.getEventoIndicacao().getId(), 
				indicacao.getPrograma().getId(),null, indicacao.getInstituicaoEnsino().getId(), 0, null, 
				null, null, null, null, 0, 0, 0, new PaginacaoListagem(1, Integer.MAX_VALUE));
		Collections.sort(indicacoes);
		
		
		int ordemAtual = indicacao.getNumeroOrdem();
		if (ordemAtual > destino) {
			// move para cima
			for (int i = ordemAtual-1; i > destino-1 ; i--) {
				try {
					IndicacaoDestaqueProducao indicacaoAcima = indicacoes.get(i-1);
					dao.updateField(IndicacaoDestaqueProducao.class, indicacao.getId(), "numeroOrdem", indicacaoAcima.getNumeroOrdem());
					dao.updateField(IndicacaoDestaqueProducao.class, indicacao.getId(), "dsUsuarioUltimaAlteracao", infoUsuario.getUsuario().getLogin());
					dao.updateField(IndicacaoDestaqueProducao.class, indicacao.getId(), "dhUltimaAlteracao", new Date());
					
					dao.updateField(IndicacaoDestaqueProducao.class, indicacaoAcima.getId(), "numeroOrdem", indicacao.getNumeroOrdem());
					dao.updateField(IndicacaoDestaqueProducao.class, indicacaoAcima.getId(), "dsUsuarioUltimaAlteracao", infoUsuario.getUsuario().getLogin());
					dao.updateField(IndicacaoDestaqueProducao.class, indicacaoAcima.getId(), "dhUltimaAlteracao", new Date());
					
					indicacao.setNumeroOrdem(indicacaoAcima.getNumeroOrdem());
				} catch (DAOException e) {
					e.printStackTrace();
					throw new NegocioException("Ocorreu um erro ao alterar o número de ordem da indicação de destaque do ciclo avaliativo selecionado.",e);
				}
			}
			
		} else {
			// move para baixo
			for (int i = ordemAtual-1; i < destino-1 ; i++) {
				try {
					IndicacaoDestaqueProducao indicacaoAcima = indicacoes.get(i+1);
					dao.updateField(IndicacaoDestaqueProducao.class, indicacao.getId(), "numeroOrdem", indicacaoAcima.getNumeroOrdem());
					dao.updateField(IndicacaoDestaqueProducao.class, indicacao.getId(), "dsUsuarioUltimaAlteracao", infoUsuario.getUsuario().getLogin());
					dao.updateField(IndicacaoDestaqueProducao.class, indicacao.getId(), "dhUltimaAlteracao", new Date());
					
					dao.updateField(IndicacaoDestaqueProducao.class, indicacaoAcima.getId(), "numeroOrdem", indicacao.getNumeroOrdem());
					dao.updateField(IndicacaoDestaqueProducao.class, indicacaoAcima.getId(), "dsUsuarioUltimaAlteracao", infoUsuario.getUsuario().getLogin());
					dao.updateField(IndicacaoDestaqueProducao.class, indicacaoAcima.getId(), "dhUltimaAlteracao", new Date());
					
					indicacao.setNumeroOrdem(indicacaoAcima.getNumeroOrdem());
				} catch (DAOException e) {
					e.printStackTrace();
					throw new NegocioException("Ocorreu um erro ao alterar o número de ordem da indicação de destaque do ciclo avaliativo selecionado.",e);
				}
			}
		}
		
	}
	
	private IndicacaoDestaqueProducaoDocumento criaAssociacaoIndicacaoDocumento(
			IndicacaoDestaqueProducaoDto entidade) throws NegocioException {
		IndicacaoDestaqueProducaoDocumento documento = null;
		if (entidade.getDocumento() != null) {
			
			documento = new IndicacaoDestaqueProducaoDocumento();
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
	
	private void enviaArquivoServicoDocumento(IndicacaoDestaqueProducaoDocumento documento, Arquivo arquivo)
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
	
	private void anexarArquivo(IndicacaoDestaqueProducaoDocumento documento, IndicacaoDestaqueProducaoDocumento documentoBanco, Arquivo arquivo) throws DAOException {
		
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
