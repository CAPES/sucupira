package br.gov.capes.sucupira.qualis.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.annotation.Resource;
import javax.ejb.Asynchronous;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;
import javax.transaction.UserTransaction;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.MovimentoAcesso;
import br.gov.capes.sucupira.qualis.dominio.MovimentoAcessoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.SituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorCadastroAcessoClassificacoes extends ProcessadorSucupira{
	
	@Resource
	private UserTransaction userTransaction;
	
	@Inject
    private BoundSessionContext sessionContext;
	
	@EJB
	private ProcessadorAcessoVeiculoPublicacao processadorAcessoClassificacoes;
	
	@Asynchronous
	public void processar(List<FaseEventoArea> fases, UsuarioSucupira usuario) throws Exception{
		if(ValidatorUtil.isEmpty(fases))
			throw new NegocioException("É necessário selecionar pelo menos uma área de avaliação para a liberação dos acessos aos coordenadores.");
		
		List<MovimentoAcessoVeiculo> movimentos = new ArrayList<MovimentoAcessoVeiculo>();
		
		for(FaseEventoArea f : fases){
			if(!getDao(FaseEventoAreaDao.class).isLiberandoAcesso(f.getArea().getId(), f.getEvento().getId()) 
				&& getDao(FaseEventoAreaDao.class).isPermiteAlterarFaseEventoArea(f.getArea().getId(), f.getEvento().getId())){
				
				MovimentoAcessoVeiculo movimento = new MovimentoAcessoVeiculo();
				movimento.setEvento(f.getEvento());
				movimento.setArea(f.getArea());
				movimento.setUsuario(usuario);
				movimento.setMarcarTodos(true);
				
				movimentos.add(movimento);
				
				atualizaSituacaoLiberandoAcesso(movimento.getArea(), movimento.getEvento(), usuario);
			}
		}
		
		executar(movimentos);
	}
	
	@Asynchronous
	public void processar(MovimentoAcessoVeiculo movimento) throws Exception{
		validate(movimento);
		
		atualizaSituacaoLiberandoAcesso(movimento.getArea(), movimento.getEvento(), movimento.getUsuario());
		
		List<MovimentoAcessoVeiculo> movimentos = new ArrayList<MovimentoAcessoVeiculo>();
		movimentos.add(movimento);
		
		executar(movimentos);
	}
	
	private void executar(List<MovimentoAcessoVeiculo> movimentos){
		List<List<MovimentoAcessoVeiculo>> partition = getPartition(movimentos);
		
		List<ThreadAcessoClassificacoes> threads = new ArrayList<ThreadAcessoClassificacoes>();
		
		for(int i = 0; i < partition.size(); i++){
			ThreadAcessoClassificacoes thread = new ThreadAcessoClassificacoes();
			thread.setProcessador(processadorAcessoClassificacoes);
			thread.setSessionContext(sessionContext);
			thread.setUserTransaction(userTransaction);
			thread.setMovimentos(partition.get(i));
			
			threads.add(thread);
		}
		
		ExecutorService executorService = Executors.newCachedThreadPool();
		ExecutorCompletionService<String> completionService = new ExecutorCompletionService<String>(executorService);
		
		for(ThreadAcessoClassificacoes thread : threads)
			completionService.submit(thread);
		
        for(int i = 0; i < threads.size(); i++){
            try {
            	String thread = completionService.take().get();
            	System.out.println(thread);
            } catch (Exception e){
                e.printStackTrace();
            }
        }
		
		executorService.shutdown();
	}
	
	private List<List<MovimentoAcessoVeiculo>> getPartition(List<MovimentoAcessoVeiculo> movimentos){
		List<MovimentoAcessoVeiculo> listaInterDisc = new ArrayList<MovimentoAcessoVeiculo>();
		
		for(MovimentoAcessoVeiculo m : movimentos){
			if(m.getArea().getId() == 45){
				listaInterDisc.add(movimentos.remove(movimentos.indexOf(m)));
				break;
			}
		}
		
		List<List<MovimentoAcessoVeiculo>> partition = getChunkList(movimentos, 4);
		
		if(ValidatorUtil.isNotEmpty(listaInterDisc))
			partition.add(listaInterDisc);
		
		return partition;
	}
	
	private <T> List<List<T>> getChunkList(List<T> largeList , int chunkSize) {
        List<List<T>> chunkList = new ArrayList<>();
        for (int i = 0 ; i <  largeList.size() ; i += chunkSize) {
            chunkList.add(largeList.subList(i , i + chunkSize >= largeList.size() ? largeList.size() : i + chunkSize));
        }
        return chunkList;
    }
	
	/**
	 * Responsável por realizar a validação de dados obrigatórios e regras de negócio.
	 * 
	 * @param evento
	 * @return
	 * @throws NegocioException 
	 */
	public void validate(MovimentoAcesso movimento) throws NegocioException{
		if(getDao(FaseEventoAreaDao.class).isLiberandoAcesso(movimento.getArea().getId(), movimento.getEvento().getId()))
			throw new NegocioException("Não é possível liberar o acesso ao coordenador devido existir uma liberação em andamento para este evento e área de avaliação.");
		
		if(!getDao(FaseEventoAreaDao.class).isPermiteAlterarFaseEventoArea(movimento.getArea().getId(), movimento.getEvento().getId()))
			throw new NegocioException("Não é possível liberar o acesso ao coordenador em razão de alguns veículos deste evento e área de avaliação já terem sido homologados.");
	}
	
	private void atualizaSituacaoLiberandoAcesso(AreaAvaliacao area, EventoClassificacao evento, UsuarioSucupira usuario) throws DAOException{
		if(ValidatorUtil.isNotEmpty(area) && ValidatorUtil.isNotEmpty(evento)){
			FaseEventoArea faseEventoArea = getDao(FaseEventoAreaDao.class).findByAreaEvento(area.getId(), evento.getId());
			
			if(ValidatorUtil.isNotEmpty(faseEventoArea)){
				
				if(ValidatorUtil.isNotEmpty(faseEventoArea.getSituacao()) 
					&& ValidatorUtil.isNotEmpty(faseEventoArea.getSituacao().getTipo())
					&& faseEventoArea.getSituacao().getTipo().getId() == TipoSituacaoFaseEventoArea.LIBERANDO_ACESSO)
					return;
				
				SituacaoFaseEventoArea situacao = new SituacaoFaseEventoArea();
				situacao.setFase(faseEventoArea);
				situacao.setTipo(new TipoSituacaoFaseEventoArea(TipoSituacaoFaseEventoArea.LIBERANDO_ACESSO));
				situacao.setDsUsuarioUltimaAlteracao(usuario.getLogin());
				situacao.setDhUltimaAlteracao(new Date());
				
				if(ValidatorUtil.isNotEmpty(null))
					situacao.setJustificativa(null);
				
				HashMap<String, Object> map = new HashMap<String, Object>();
				
				try {
					sessionContext.associate(map);
					sessionContext.activate();
					getInfoUsuario().newUsuario(usuario);
					
					save(situacao);
					
					getGenericDao().updateField(FaseEventoArea.class, faseEventoArea.getId(), "situacao.id", situacao.getId());
					
					faseEventoArea.setSituacao(situacao);
				} finally {
					sessionContext.invalidate();
					sessionContext.deactivate();
					sessionContext.dissociate(map);
				}
			}
		}
	}
	
}