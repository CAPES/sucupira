package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.NoResultException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.sucupira.avaliacao.dao.FichaAreaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAreaItemQuesitoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAreaQuesitoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreenchidaDao;
import br.gov.capes.sucupira.avaliacao.dao.MudancaAreaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreencItemQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.MudancaAreaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoMudancaAreaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 *  Responsável por realizar as validações das regras de negócio que envolve a mudança 
 *  de área de avaliação de uma proposta
 *  
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorMudancaAreaProposta extends ProcessadorSucupira{
	
	/** Responsável pelas validações de regra de negócio de clientela */
	@EJB
	private ProcessadorContextoAvaliacao processadorClientela;
	
	/** Responsável pelas validações de regra de negócio de proposta de programa */
	@Inject
	private ProcessadorPropostaPrograma processadorProposta;
	
	/**
	 * Responsável por cadastrar uma solicitação de mudança de área de proposta de novos cursos
	 * 
	 * @param abstractFicha
	 * @param proposta
	 * @param areaDestino
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void solicitarMudancaArea(AbstractFichaAvaliacao abstractFicha, PropostaPrograma proposta, AreaConhecimento areaDestino, long situacao) throws DAOException, NegocioException{
		if(ValidatorUtil.isEmpty(areaDestino) || ValidatorUtil.isEmpty(areaDestino.getAreaAvaliacao()))
			throw new NegocioException("É necessário informar uma área de avaliação.");
		
		if(proposta.getAreaAvaliacao().equals(areaDestino.getAreaAvaliacao()))
			throw new NegocioException("As áreas de avaliação informadas devem ser diferentes da área de avaliação da proposta.");
		
		if(getDao(MudancaAreaPropostaDao.class).existeSolicitacaoMudancaAreaEmAndamento(proposta.getId(), abstractFicha.getId()))
			throw new NegocioException("Já existe uma solicitação de mudança de área em andamento.");
		
		MudancaAreaProposta solicitacao = new MudancaAreaProposta();
		solicitacao.setAreaOrigem(proposta.getAreaConhecimento()); 
		solicitacao.setAreaDestino(areaDestino);
		solicitacao.setProposta(proposta);
		solicitacao.setFicha(abstractFicha.getPreenchimentoFicha());
		solicitacao.setSituacao(new SituacaoMudancaAreaProposta(situacao));
		solicitacao.setDataCadastro(new Date());
		
		save(solicitacao);
		
		processadorProposta.atualizarSituacao(proposta, TipoSituacaoProposta.MUDANCA_AREA_AVALIACAO);
		
		processadorClientela.inativarPropostaClientela(proposta, TipoEtapa.AVALIACAO);
	}
	
	/**
	 * Responsável por cadastrar uma solicitação de mudança de área de proposta de novos cursos
	 * 
	 * @param abstractFicha
	 * @param proposta
	 * @param areaDestino
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void solicitarMudancaAreaCTC(AbstractFichaAvaliacao abstractFicha, PropostaPrograma proposta, AreaConhecimento areaDestino, long situacao) throws DAOException, NegocioException{
		if(ValidatorUtil.isEmpty(areaDestino) || ValidatorUtil.isEmpty(areaDestino.getAreaAvaliacao()))
			throw new NegocioException("É necessário informar uma área de avaliação.");
		
		if(proposta.getAreaAvaliacao().equals(areaDestino.getAreaAvaliacao()))
			throw new NegocioException("As áreas de avaliação informadas devem ser diferentes da área de avaliação da proposta.");
		
		if(getDao(MudancaAreaPropostaDao.class).existeSolicitacaoMudancaAreaEmAndamento(proposta.getId(), abstractFicha.getId()))
			throw new NegocioException("Já existe uma solicitação de mudança de área em andamento.");
		
		MudancaAreaProposta solicitacao = new MudancaAreaProposta();
		solicitacao.setAreaOrigem(proposta.getAreaConhecimento()); 
		solicitacao.setAreaDestino(areaDestino);
		solicitacao.setProposta(proposta);
		solicitacao.setFicha(abstractFicha.getPreenchimentoFicha());
		solicitacao.setSituacao(new SituacaoMudancaAreaProposta(situacao));
		solicitacao.setDataCadastro(new Date());
		
		save(solicitacao);
		
		processadorProposta.atualizarSituacao(proposta, TipoSituacaoProposta.MUDANCAO_AREA_AVALIACAO_CTC);
		
		processadorClientela.inativarPropostaClientela(proposta, TipoEtapa.HOMOLOGACAO_CTC);
	}
	
	/**
	 * Responsável por aceitar a mudança de área sugerida por algum consultor
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	public void aceitar(MudancaAreaProposta solicitacao) throws DAOException{
		solicitacao.setSituacao(new SituacaoMudancaAreaProposta(SituacaoMudancaAreaProposta.SOLICITADA_PELO_COORDENADOR));
		solicitacao.getProposta().getSituacao().setDescricao(solicitacao.getProposta().getJustificativa());
		update(solicitacao.getProposta().getSituacao());
		update(solicitacao);
	}
	
	/**
	 * Responsável por aceitar a mudança de área sugerida por algum consultor
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void recusarCoordenadorAreaOrigem(MudancaAreaProposta solicitacao) throws DAOException, NegocioException{
		remove(solicitacao);
		processadorProposta.recusarMudancaAreaProposta(solicitacao.getProposta());
		processadorClientela.ativarPropostaUltimaClientela(solicitacao.getProposta(), 0L);
	}
	
	/**
	 * Responsável por homologar a mudança de área da proposta
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void homologar(MudancaAreaProposta solicitacao) throws DAOException, NegocioException{
		FichaAreaAvaliacao fichaArea = getDao(FichaAreaAvaliacaoDao.class).
				findByFichaArea(solicitacao.getFicha().getFichaAvaliacao().getId(), solicitacao.getAreaDestino().getAreaAvaliacao().getId());
		
		if (ValidatorUtil.isEmpty(fichaArea))
			throw new NegocioException("A área de destino não possui uma ficha de avaliação cadastrada. Entre em contato com algum membro da DAV para tomar as medidas necessárias.");
		
		FichaAvaliacaoPreenchida fichaPreenchida = solicitacao.getFicha();
		fichaPreenchida.setFichaAreaAvaliacao(fichaArea);
		fichaPreenchida.setFichaAvaliacao(fichaArea.getFicha());
		
		fichaPreenchida.setPreenchimentoQuesitos(getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitos(fichaPreenchida.getId()));
		fichaPreenchida.setPreenchimentoQuesitosExcelencia(getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitosExcelencia(fichaPreenchida.getId()));
		
		List<FichaPreenchidaQuesito> quesistos = (List<FichaPreenchidaQuesito>) CloneUtil.cloneCloneable(fichaPreenchida.getPreenchimentoQuesitos());
		List<FichaPreenchidaQuesito> quesistosExcelencia = (List<FichaPreenchidaQuesito>) CloneUtil.cloneCloneable(fichaPreenchida.getPreenchimentoQuesitosExcelencia());
		
		for(FichaPreenchidaQuesito quesito : fichaPreenchida.getPreenchimentoQuesitos()){
			for(FichaPreencItemQuesito item : quesito.getPreenchimentoItens())
				remove(item);
			
			remove(quesito);
		}
		
		for(FichaPreenchidaQuesito quesito : fichaPreenchida.getPreenchimentoQuesitosExcelencia())
			remove(quesito);
		
		getGenericDao().updateFields(FichaAvaliacaoPreenchida.class, fichaPreenchida.getId(), 
				new String[]{"fichaAreaAvaliacao.id", "fichaAvaliacao.id"}, 
				new Object[]{fichaArea.getId(), fichaArea.getFicha().getId()});
		
		for(FichaPreenchidaQuesito quesito : quesistos){
			try {
				quesito.setId(0);
				quesito.setFichaAreaAvaliacao(fichaArea);
				quesito.setFichaAvaliacao(fichaArea.getFicha());
				quesito.setQuesito(getDao(FichaAreaQuesitoDao.class).findByQuesitoFichaArea(quesito.getQuesitoFicha().getId(), fichaArea.getId(), false));
				quesito.setQuesitoFicha(quesito.getQuesito().getQuesito());
				
				save(quesito);
				
				for(FichaPreencItemQuesito item : quesito.getPreenchimentoItens()){
					try {
						item.setId(0);
						item.setPreenchimentoQuesito(quesito);
						item.setFichaAreaAvaliacao(fichaArea);
						item.setQuesitoFicha(quesito.getQuesitoFicha());
						item.setItemQuesito(getDao(FichaAreaItemQuesitoDao.class).findByItemQuesitoFichaArea(item.getItemQuesitoFicha().getId(), quesito.getQuesito().getId()));
						item.setItemQuesitoFicha(item.getItemQuesito().getItemQuesito());
						
						save(item);
					} catch (NoResultException e) {
						
					}
				}
			} catch (NoResultException e) {
				
			}
		}
		
		for(FichaPreenchidaQuesito quesito : quesistosExcelencia){
			try {
				quesito.setId(0);
				quesito.setFichaAreaAvaliacao(fichaArea);
				quesito.setFichaAvaliacao(fichaArea.getFicha());
				quesito.setQuesito(getDao(FichaAreaQuesitoDao.class).findByQuesitoFichaArea(quesito.getQuesitoFicha().getId(), fichaArea.getId(), false));
				quesito.setQuesitoFicha(quesito.getQuesito().getQuesito());
				
				save(quesito);
				
				for(FichaPreencItemQuesito item : quesito.getPreenchimentoItens()){
					try {
						item.setId(0);
						item.setPreenchimentoQuesito(quesito);
						item.setFichaAreaAvaliacao(fichaArea);
						item.setQuesitoFicha(quesito.getQuesitoFicha());
						item.setItemQuesito(getDao(FichaAreaItemQuesitoDao.class).findByItemQuesitoFichaArea(item.getItemQuesitoFicha().getId(), quesito.getQuesito().getId()));
						item.setItemQuesitoFicha(item.getItemQuesito().getItemQuesito());
						
						save(item);
					} catch (NoResultException e) {
						
					}
				}
			} catch (NoResultException e) {
				
			}
		}
		
		solicitacao.setSituacao(new SituacaoMudancaAreaProposta(SituacaoMudancaAreaProposta.HOMOLOGADA));
		update(solicitacao);
		
		processadorProposta.executarMudancaAreaProposta(solicitacao.getProposta(), solicitacao);
	}
	
	/**
	 * Responsável por recusar a mudança de área da proposta
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void recusar(MudancaAreaProposta solicitacao) throws DAOException, NegocioException{
		solicitacao.setSituacao(new SituacaoMudancaAreaProposta(SituacaoMudancaAreaProposta.RECUSADA));
		update(solicitacao);
		processadorProposta.recusarMudancaAreaProposta(solicitacao.getProposta());
		processadorClientela.ativarPropostaUltimaClientela(solicitacao.getProposta(), 0L);
	}
	
}