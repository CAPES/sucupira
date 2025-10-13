package br.gov.capes.sucupira.lattes.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.lattes.dao.AssociacaoProducaoDao;
import br.gov.capes.sucupira.lattes.dominio.AssociacaoProducao;
import br.gov.capes.sucupira.lattes.dominio.HistoricoAssociacaoProducao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorAssociarProducao extends ProcessadorSucupira{
	
	public void atualizaAssociacoesProducoes(Producao producao, List<AssociacaoProducao> producoesAssociadas, List<AssociacaoProducao> producoesDesassociadas) throws DAOException {
		if(ValidatorUtil.isNotEmpty(producoesDesassociadas)){
			for(AssociacaoProducao associacao : producoesDesassociadas)
				if(ValidatorUtil.isNotEmpty(associacao))
					removerAssociacaoProducao(associacao);
		}
		
		if(ValidatorUtil.isNotEmpty(producoesAssociadas)){
			List<Producao> producoes = new ArrayList<Producao>();
			for(AssociacaoProducao associacao : producoesAssociadas)
				producoes.add(associacao.getProducao());
			
			if(ValidatorUtil.isNotEmpty(producoes))
				associarProducoes(producao, producoes);
		}
	}
	
	public void associarProducoes(Producao producaoLattes, List<Producao> producoes) throws DAOException{
		List<AssociacaoProducao> associacoesAtivas = getDao(AssociacaoProducaoDao.class).findAssociacaoProducao(producaoLattes.getAno(), getUsuarioLogado().getPrograma().getId(), producaoLattes.getTipo().getId(), producaoLattes.getSubtipo().getId(), producaoLattes.getNome(), true);
				
		for(Producao p : producoes){
			boolean existeAssociacao = false;
			
			if(ValidatorUtil.isNotEmpty(associacoesAtivas)){
				for(AssociacaoProducao a: associacoesAtivas){
					if(p.getId() == a.getProducao().getId()){
						existeAssociacao = true;
						
						// ATIVAR
						HistoricoAssociacaoProducao historico = new HistoricoAssociacaoProducao();
						
						historico.setAssociacao(a);
						historico.setAtivo(true);
						historico.setDhUltimaAlteracao(new Date());
						historico.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
						historico.setPessoaOperacao(getUsuarioLogado().getPessoaFisica());
						
						save(historico);
						
						// Atualiza o historico atual da situação
						a.setHistoricoAtual(historico);
						save(a);
					}
				}
			}
			
			if(!existeAssociacao){
				// CADASTRAR
				AssociacaoProducao a = new AssociacaoProducao();
				
				a.setAno(Integer.parseInt(producaoLattes.getAnoProducao()));
				a.setDhCadastro(new Date());
				a.setDhUltimaAlteracao(new Date());
				a.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
				a.setHistoricoAtual(null);
				a.setProducao(p);
				a.setSubTipoProducaoLattes(producaoLattes.getSubtipo());
				a.setTipoProducaoLattes(producaoLattes.getTipo());
				a.setTituloProducaoLattes(producaoLattes.getNome());
				
				save(a);
				
				HistoricoAssociacaoProducao historico = new HistoricoAssociacaoProducao();
				
				historico.setAssociacao(a);
				historico.setAtivo(true);
				historico.setDhUltimaAlteracao(new Date());
				historico.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
				historico.setPessoaOperacao(getUsuarioLogado().getPessoaFisica());
				
				save(historico);
				
				a.setHistoricoAtual(historico);
				save(historico);
			}
		}
	}
	
	private void removerAssociacaoProducao(AssociacaoProducao associacao) throws DAOException{
		HistoricoAssociacaoProducao historico = new HistoricoAssociacaoProducao();
		
		historico.setAssociacao(associacao);
		historico.setAtivo(false);
		historico.setDhUltimaAlteracao(new Date());
		historico.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		historico.setPessoaOperacao(getUsuarioLogado().getPessoaFisica());
		
		save(historico);
		
		// Atualiza o historico atual da situação
		associacao.setHistoricoAtual(historico);
		save(associacao);
	}
	
	public void removerAssociacoesByProducao(Producao producao) throws DAOException{
		if(ValidatorUtil.isNotEmpty(producao)){
			List<AssociacaoProducao> associacoes = getDao(AssociacaoProducaoDao.class).findByProducao(producao.getId());
			
			if(ValidatorUtil.isNotEmpty(associacoes)){
				List<Long> idsAssociacao = new ArrayList<Long>();
				
				for(AssociacaoProducao associacao : associacoes)
					idsAssociacao.add(associacao.getId());
				
				getGenericDao().updateField(AssociacaoProducao.class, idsAssociacao, "historicoAtual", null);
				
				for(AssociacaoProducao a : associacoes){
					getGenericDao().remove(HistoricoAssociacaoProducao.class, "associacao.id", a.getId());
					
					getGenericDao().remove(AssociacaoProducao.class, "id", a.getId());
				}
			}
		}
	}
	
}