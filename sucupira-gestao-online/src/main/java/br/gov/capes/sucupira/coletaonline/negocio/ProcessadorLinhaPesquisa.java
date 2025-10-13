package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.validador.LinhaPesquisaValidador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.StatusMigracaoNotificacao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolvem linhas de pesquisa
 * 
 * @author Bernardo Souza
 *
 */
@Stateless
public class ProcessadorLinhaPesquisa extends ProcessadorSucupira {
	
	@Inject 
	private LinhaPesquisaValidador validador;
	
	public ProcessadorLinhaPesquisa(LinhaPesquisaValidador validador) {
		super();
		this.validador = validador;
	}

	public ProcessadorLinhaPesquisa() {
		super();
	}
	
	/**
	 * Método responsável pelo cadastro de uma {@link LinhaPesquisa}
	 * 
	 * @param linhaPesquisa
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrar(LinhaPesquisa linhaPesquisa) throws NegocioException, DAOException {
		validate(linhaPesquisa);
		linhaPesquisa.setNome(linhaPesquisa.getNome().toUpperCase().trim());
		save(linhaPesquisa);
	}
	
	/**
	 * Valida o save de uma linha de pesquisa
	 * @param linhaPesquisa
	 * @throws NegocioException
	 */
	private void validate(LinhaPesquisa linhaPesquisa) throws NegocioException {
		validador.validaCadastro(linhaPesquisa);
	}
	
	/**
	 * Responsável por remover uma {@link LinhaPesquisa}
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public void remover(LinhaPesquisa linhaPesquisa) throws NegocioException, DAOException {
		validateRemocao(linhaPesquisa);
		remove(linhaPesquisa);
	}
	
	/**
	 * Responsável por realizar a validação no momento da remoção da {@link LinhaPesquisa}, 
	 * verificando se há algum projeto, trabalho de conclusão ou produção intelectual associados.
	 * 
	 * @param linhaPesquisa
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	private void validateRemocao(LinhaPesquisa linhaPesquisa) throws NegocioException, DAOException {
		validador.validaRemocao(linhaPesquisa);
	}
	
	public Map<LinhaPesquisa,LinhaPesquisa> migraLinhaPesquisa(List<LinhaPesquisa> linhas, Programa programaOrigem, 
			Programa programaDestino, Map<AreaConcentracaoPrograma, AreaConcentracaoPrograma> areaDePara,
			StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(linhas))
			throw new NegocioException("Não foram informadas linhas de pesquisa para migração.");
		
		List<LinhaPesquisa> linhasBD = getDao(LinhaPesquisaDao.class).findByPrograma(programaOrigem.getId());
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (LinhaPesquisa linha : linhas){
			if (!linhasBD.contains(linha))
				erros.addErro("A linha de pesquisa "+linha.getNome().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		Map<LinhaPesquisa,LinhaPesquisa> linhaDePara = new HashMap<>();
		for (LinhaPesquisa linha : linhasBD){
			
			try {
				if (linhas.contains(linha) && areaDePara.containsKey(linha.getAreaConcentracaoPrograma())){
					LinhaPesquisa novaLinha = CloneUtil.clone(linha);
					novaLinha.setId(0);
					novaLinha.setPrograma(programaDestino);
					novaLinha.setAreaConcentracaoPrograma(areaDePara.get(linha.getAreaConcentracaoPrograma()));
					
					if (novaLinha.getDhInicio().before(novaLinha.getAreaConcentracaoPrograma().getDataInclusao()))
						novaLinha.setDhInicio(novaLinha.getAreaConcentracaoPrograma().getDataInclusao());
					
					cadastrar(novaLinha);
					linhaDePara.put(linha, novaLinha);
					
					if (status != null)
						status.notificaValorStatusMigracao(LinhaPesquisa.class,linha.getId(), novaLinha.getId());
				}
			} catch (Exception e) {
				
				if (e instanceof NegocioException){
					NegocioException ex = new NegocioException("Ocorreu um erro ao tentar salvar a linha de pesquisa "+linha.getNome().toUpperCase()+" migrada.", e);
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
					throw ex;
				}
				
				throw new NegocioException("Ocorreu um erro ao tentar salvar a linha de pesquisa "+linha.getNome().toUpperCase()+" migrada.", e);
			}
		}
		return linhaDePara;
			
	}
	
	public Map<LinhaPesquisa,LinhaPesquisa> fundiLinhaPesquisa(List<LinhaPesquisa> linhas, Programa programaOrigem, 
			Programa programaDestino, Date dataReferencia,Map<AreaConcentracaoPrograma, AreaConcentracaoPrograma> areaDePara, 
			StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(linhas))
			throw new NegocioException("Não foram informadas linhas de pesquisa para migração.");
		
		List<LinhaPesquisa> linhasBD = getDao(LinhaPesquisaDao.class).findByPrograma(programaOrigem.getId());
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (LinhaPesquisa linha : linhas){
			if (!linhasBD.contains(linha))
				erros.addErro("A linha de pesquisa "+linha.getNome().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
			
			if (!MigracaoProgramaHelper.isDataReferenciaNoPeriodo(dataReferencia, linha.getDhInicio(), linha.getDhFim()))
				erros.addErro("O período da linha de pesquisa "+linha.getNome().toUpperCase()+" está fora da data de referência da fusão ("+CalendarUtil.formatDate(dataReferencia)+").");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		List<LinhaPesquisa> linhasDestino = getDao(LinhaPesquisaDao.class).findByPrograma(programaDestino.getId());
		
		Map<LinhaPesquisa,LinhaPesquisa> linhaDePara = new HashMap<>();
		origem:for (LinhaPesquisa linha : linhasBD){
			
			try {
				if (linhas.contains(linha) && areaDePara.containsKey(linha.getAreaConcentracaoPrograma())){
					
					for (LinhaPesquisa linhaDestino : linhasDestino){
						if (linha.getNome().equalsIgnoreCase(linhaDestino.getNome())
								&& PeriodoUtil.isConcomitanteDescartandoHoras(linhaDestino.getDhInicio(), linhaDestino.getDhFim(), linha.getDhInicio(), linha.getDhFim())){
							linhaDePara.put(linha, linhaDestino);
							
							if (status != null)
								status.notificaValorStatusMigracao(LinhaPesquisa.class,linha.getId(), linhaDestino.getId());
							
							continue origem;
						}
					}
					
					LinhaPesquisa novaLinha = CloneUtil.clone(linha);
					novaLinha.setId(0);
					novaLinha.setPrograma(programaDestino);
					novaLinha.setAreaConcentracaoPrograma(areaDePara.get(linha.getAreaConcentracaoPrograma()));
					novaLinha.setDhInicio(dataReferencia);
					
					cadastrar(novaLinha);
					linhaDePara.put(linha, novaLinha);
					
					if (status != null)
						status.notificaValorStatusMigracao(LinhaPesquisa.class,linha.getId(), novaLinha.getId());
				}
			} catch (Exception e) {
				if (e instanceof NegocioException){
					NegocioException ex = new NegocioException("Ocorreu um erro ao tentar salvar a fusão da linha de pesquisa "+linha.getNome().toUpperCase()+".", e);
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
					throw ex;
				}
				
				throw new NegocioException("Ocorreu um erro ao tentar salvar a fusão da linha de pesquisa "+linha.getNome().toUpperCase()+" migrada.", e);
			}
		}
		return linhaDePara;
			
	}
	
	public void validaDadosObrigatorios(LinhaPesquisa linhaPesquisa) throws NegocioException {
		validador.validaDadosObrigatorios(linhaPesquisa);
	}
}
