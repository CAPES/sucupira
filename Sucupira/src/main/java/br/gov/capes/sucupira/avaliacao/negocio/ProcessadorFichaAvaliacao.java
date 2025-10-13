package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.Date;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.FichaAreaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreenchidaDao;
import br.gov.capes.sucupira.avaliacao.dao.QuesitoFichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ItemQuesitoFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.QuesitoFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoFichaAreaAvaliacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve a 
 * ficha de avaliação
 *  
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorFichaAvaliacao extends ProcessadorSucupira{
	
	/** Responsável pela consulta de ficha de avaliação */
	@Inject
	private FichaAvaliacaoDao dao;
	
	/**
	 * Responsável por realizar o cadastro da ficha de avaliação.
	 * 
	 * @param ficha
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrar(FichaAvaliacao ficha) throws NegocioException, DAOException{
		validate(ficha);
		
		ficha.setAtivo(true);
		
		Map<Long,Boolean> quesitosPreenchidos = getDao(FichaAvaliacaoPreenchidaDao.class).existePreenchimentoQuesitoByFichaAvaliacao(ficha.getId());
		Map<Long,Boolean> itensPreenchidos = getDao(FichaAvaliacaoPreenchidaDao.class).existePreenchimentoItemQuesitoByFichaAvaliacao(ficha.getId());
		
		Map<Long,Boolean> existeFichaAreaQuesito = getDao(FichaAreaAvaliacaoDao.class).existeFichaAreaQuesitoAssociada(ficha.getId());
		Map<Long,Boolean> existeFichaAreaItem = getDao(FichaAreaAvaliacaoDao.class).existeFichaAreaItemAssociada(ficha.getId());
		
		/* Remove os itens de quesitos. */
		if(!ValidatorUtil.isEmpty(ficha.getQuesitos())){
			for(QuesitoFichaAvaliacao quesito : ficha.getQuesitos())
				if(!ValidatorUtil.isEmpty(quesito) && !ValidatorUtil.isEmpty(quesito.getItensRemovidos()))
					for(ItemQuesitoFichaAvaliacao item : quesito.getItensRemovidos())
						if(!ValidatorUtil.isEmpty(item)){
							if (itensPreenchidos.containsKey(item.getId())){
								if (itensPreenchidos.get(item.getId()))
									throw new NegocioException("O item '"+item.getNome().toUpperCase()
											+"' do quesito '"+quesito.getNome().toUpperCase()
											+"' não pode ser removido, pois o mesmo já se encontra preenchido em uma ficha de avaliação.");
							} 
							if (existeFichaAreaItem.containsKey(item.getId())){
								if (existeFichaAreaItem.get(item.getId()))
									throw new NegocioException("O item '"+item.getNome().toUpperCase()
											+"' do quesito '"+quesito.getNome().toUpperCase()
											+"' não pode ser removido, pois a ficha já se encontra associada a uma ou mais áreas de avaliação.");
							}
							
							remove(item);
						}
									
		}
		
		/* Remove os quesitos e itens de quesitos. */
		if(!ValidatorUtil.isEmpty(ficha.getQuesitosRemovidos())){
			for(QuesitoFichaAvaliacao quesito : ficha.getQuesitosRemovidos()){
				if(!ValidatorUtil.isEmpty(quesito)){
					for(ItemQuesitoFichaAvaliacao item : quesito.getItens()){
						if(!ValidatorUtil.isEmpty(item)){
							if (itensPreenchidos.containsKey(item.getId())){
								if (itensPreenchidos.get(item.getId()))
									throw new NegocioException("O quesito '"+quesito.getNome().toUpperCase()
											+"' não pode ser removido, pois o item '"+item.getNome().toUpperCase()
											+"' já se encontra preenchido em uma ficha de avaliação.");
							} 
							if (existeFichaAreaItem.containsKey(item.getId())){
								if (existeFichaAreaItem.get(item.getId()))
									throw new NegocioException("O quesito '"+quesito.getNome().toUpperCase()
											+"' não pode ser removido, pois a ficha já se encontra associada a uma ou mais áreas de avaliação.");
							}
							remove(item);
						}
					}
					
					if (quesitosPreenchidos.containsKey(quesito.getId())){
						if (quesitosPreenchidos.get(quesito.getId()))
							throw new NegocioException("O quesito '"+quesito.getNome().toUpperCase()
									+"' não pode ser removido, pois o mesmo já se encontra preenchido em uma ficha de avaliação.");
					} 
					if (existeFichaAreaQuesito.containsKey(quesito.getId())){
						if (existeFichaAreaQuesito.get(quesito.getId()))
							throw new NegocioException("O quesito '"+quesito.getNome().toUpperCase()
									+"' não pode ser removido, pois a ficha já se encontra associada a uma ou mais áreas de avaliação.");
					}
					remove(quesito);
				}
			}
		}
		
		saveOrUpdate(ficha);
		
		for(QuesitoFichaAvaliacao quesito : ficha.getQuesitos()){
			quesito.setFicha(ficha);
			saveOrUpdate(quesito);
			
			for(ItemQuesitoFichaAvaliacao item : quesito.getItens()){
				item.setQuesito(quesito);
				saveOrUpdate(item);
			}
		}
		
	}
	
	/**
	 * Responsável por remover uma ficha de avaliação
	 * 
	 * @param ficha
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void remover(FichaAvaliacao ficha) throws NegocioException, DAOException{
		if(getDao(FichaAreaAvaliacaoDao.class).existeFichaAssociada(ficha.getId()))
			throw new NegocioException("Não é possível remover a ficha de avaliação, pois ela está vinculada a uma área de avaliação.");
		
		ficha.setQuesitos(getDao(QuesitoFichaAvaliacaoDao.class).findByFichaAvaliacao(ficha.getId()));
		
		Map<Long,Boolean> quesitosPreenchidos = getDao(FichaAvaliacaoPreenchidaDao.class).existePreenchimentoQuesitoByFichaAvaliacao(ficha.getId());
		Map<Long,Boolean> itensPreenchidos = getDao(FichaAvaliacaoPreenchidaDao.class).existePreenchimentoItemQuesitoByFichaAvaliacao(ficha.getId());
		
		Map<Long,Boolean> existeFichaAreaQuesito = getDao(FichaAreaAvaliacaoDao.class).existeFichaAreaQuesitoAssociada(ficha.getId());
		Map<Long,Boolean> existeFichaAreaItem = getDao(FichaAreaAvaliacaoDao.class).existeFichaAreaItemAssociada(ficha.getId());
		
		for(QuesitoFichaAvaliacao q : ficha.getQuesitos()){
			for(ItemQuesitoFichaAvaliacao i : q.getItens()){
				if (itensPreenchidos.containsKey(i.getId())){
					if (itensPreenchidos.get(i.getId()))
						throw new NegocioException("A ficha '"+ficha.getNome().toUpperCase()
								+"' não pode ser removida, pois o item '"+i.getNome().toUpperCase()
								+"' do quesito '"+q.getNome().toUpperCase()
								+"' já se encontra preenchido para essa ficha de avaliação.");
				} 
				if (existeFichaAreaItem.containsKey(i.getId())){
					if (existeFichaAreaItem.get(i.getId()))
						throw new NegocioException("A ficha '"+ficha.getNome().toUpperCase()
								+"' não pode ser removida, pois o item '"+i.getNome().toUpperCase()
								+"' do quesito '"+q.getNome().toUpperCase()
								+"' já se encontra associada a uma ou mais áreas de avaliação.");
				}
				remove(i);
			}
			if (quesitosPreenchidos.containsKey(q.getId())){
				if (quesitosPreenchidos.get(q.getId()))
					throw new NegocioException("A ficha '"+ficha.getNome().toUpperCase()
							+"' não pode ser removida, pois o quesito '"+q.getNome().toUpperCase()
							+"' já se encontra preenchido para essa ficha de avaliação.");
			} 
			if (existeFichaAreaQuesito.containsKey(q.getId())){
				if (existeFichaAreaQuesito.get(q.getId()))
					throw new NegocioException("A ficha '"+ficha.getNome().toUpperCase()
							+"' não pode ser removida, pois o quesito '"+q.getNome().toUpperCase()
							+"' já se encontra associada a uma ou mais áreas de avaliação.");
			}
			remove(q);
		}
		
		remove(ficha);
	}
	
	/**
	 * Responsável por ativar/inativar uma ficha de avaliação.
	 * 
	 * @param ficha
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void ativarDesativar(FichaAvaliacao ficha) throws NegocioException, DAOException{
		ficha.setAtivo(!ficha.isAtivo());
		update(ficha);
	}
	
	/**
	 * Responsável por realizar a validação de dados obrigatórios e regras de negócio.
	 * 
	 * @throws NegocioException
	 */
	private void validate(FichaAvaliacao ficha) throws NegocioException{
		ListaMensagens erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(ficha.getNome(), "Denominação", erros);
		ValidatorUtil.validateRequired(ficha.getEtapa().getTipoAvaliacao(), "Tipo da Avaliação", erros);
		ValidatorUtil.validateRequired(ficha.getEtapa().getPeriodoAvaliacao(), "Período de Avaliação", erros);
		ValidatorUtil.validateRequired(ficha.getEtapa(), "Etapa da Avaliação", erros);
		ValidatorUtil.validateRequired(ficha.getModalidade(), "Modalidade do Programa", erros);
		ValidatorUtil.validateRequired(ficha.getGrupoConceito(), "Grupo de Conceito", erros);
		
		if(ValidatorUtil.isEmpty(ficha.getQuesitos()))
			erros.addErro("É necessário informar pelo menos um quesito.");
		
		if(!erros.isEmpty())
			throw new NegocioException("Existem dados obrigatórios não informados para a ficha de avaliação.");
		
		for(QuesitoFichaAvaliacao q : ficha.getQuesitos()){
			erros = new ListaMensagens();
			
			ValidatorUtil.validateRequired(q.getNome(), "Denominação do Quesito", erros);
			
			if(q.isPonderavel()){
				if(q.getPesoMinimo() < 0 || q.getPesoMaximo() < 0)
				erros.addErro("Peso mínimo ou máximo de quesito menor que zero");
			}
			
			if(!erros.isEmpty())
				throw new NegocioException("Existem quesitos com dados obrigatórios não informados.");
			
			if(ValidatorUtil.isEmpty(q.getItens()))
				throw new NegocioException("É necessário informar pelo menos um item para cada quesito.");
			else{
				erros = new ListaMensagens();
				
				for(ItemQuesitoFichaAvaliacao item : q.getItens()){
					ValidatorUtil.validateRequired(item.getNome(), "Denominação do Item", erros);
					
					if(item.isPonderavel()){
						if(item.getPesoMinimo() < 0 || item.getPesoMaximo() < 0)
							erros.addErro("Existem itens de quesitos com dados obrigatórios não informados.");
						
					}
					
					if(!erros.isEmpty())
						throw new NegocioException("Existem itens de quesitos com dados obrigatórios não informados.");
				}
			}
		}
		
		if(!ficha.getEtapa().getPeriodoAvaliacao().getTipoAvaliacao().isPrograma()) {
			if(dao.existeFichaAvaliacao(ficha.getId(), ficha.getEtapa().getId(), ficha.getModalidade().getId(), ficha.getNome()))
				throw new NegocioException("Já existe uma ficha de avaliação para a etapa de avaliação, nome e modalidade de programa informados.");
		} else {
			if(dao.existeFichaAvaliacao(ficha.getId(), ficha.getEtapa().getId(), 0, ficha.getNome()))
				throw new NegocioException("Já existe uma ficha de avaliação para a etapa de avaliação e nome informados.");
		}
	}
	
	/**
	 * Responsável por atualizar a situação da ficha de avaliação.
	 * 
	 * @param ficha
	 * @param tipoSituacao
	 * @throws DAOException
	 */
	public void atualizarSituacao(FichaAreaAvaliacao ficha, long tipoSituacao) throws DAOException{
		if(ficha.getSituacao().getTipo() != tipoSituacao){
			SituacaoFichaAreaAvaliacao situacao = new SituacaoFichaAreaAvaliacao();
			situacao.setFichaArea(ficha);
			situacao.setPessoa(getUsuarioLogado().getPessoaFisica());
			situacao.setDataCadastro(new Date());
			situacao.setTipo(tipoSituacao);
			
			save(situacao);
			
			getGenericDao().updateField(FichaAreaAvaliacao.class, ficha.getId(), "situacao.id", situacao.getId());
		}
	}

}