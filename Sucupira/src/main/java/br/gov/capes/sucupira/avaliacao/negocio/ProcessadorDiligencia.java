package br.gov.capes.sucupira.avaliacao.negocio;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.avaliacao.dao.ContextoRelacionamentoDao;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 *  Responsável por realizar as validaçõees das regras de negócio que 
 *  envolve a criação e manutenção das diligências.
 *  
 *  @author Taeko Elias
 *
 */

@Stateless
public class ProcessadorDiligencia extends ProcessadorSucupira{

	/** Responsável pelas validações de negócio das subdiligências */
	@EJB
	private ProcessadorSubDiligencia processadorSubDiligencia;
	
	/** Responsável pelas validações de negócio subDiligencias de visita */
	@EJB
	private ProcessadorDiligenciaVisita processadorDiligenciaVisita;
	
	/** Responsável por realizar as ações de regra de negócio referente a proposta de programa */
	@EJB
	private ProcessadorPropostaPrograma processadorPropostaPrograma;
	
	/** Responsável por realizar as ações de regra de negócio referente a clientela */
	@EJB
	private ProcessadorContextoAvaliacao processadorClientela;
	
	/** Responsável pelas consultas referentes a proposta de diligência */
	@Inject
	private DiligenciaPropostaDao daoDiligenciaProposta;
	
	/** Responsável pelas consultas referente a diligência */
	@Inject
	private DiligenciaDao daoDiligencia;
	
	/**
	 * Método responsável pelo cadastro de diligência
	 * 
	 * @param diligencia
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws IOException
	 * @throws SQLException
	 */
	public void cadastrarDiligencia(AbstractDiligencia diligencia, Boolean separarPorSubtipo) throws NegocioException, DAOException, IOException, SQLException{
				
		if (separarPorSubtipo) {
			List<SubDiligencia> subs = new ArrayList<SubDiligencia>();
			subs.addAll(diligencia.getSubDiligencias());
			for (SubDiligencia sub : subs) {
				diligencia.setSubDiligencias(new ArrayList<SubDiligencia>());
				diligencia.getSubDiligencias().add(sub);
				diligencia.setId(0L);
				diligencia.getDiligencia().setId(0);
				cadastrarDiligencia(diligencia, false);
			}
		} else {
			validarDiligencia(diligencia);
			
			getGenericDao().clearSession();
			
			Long numero = daoDiligencia.getNextNumeroDiligencia();
			Long ano = new Long(CalendarUtil.getAnoAtual());
			
			Diligencia dilig = diligencia.getDiligencia();
			dilig.setNumeroDiligencia(numero);
			dilig.setAnoDiligencia(ano);
			dilig.setStatusDiligencia(Diligencia.EM_PROCESSO_DILIGENCIA);
			dilig.setDataCadastro(Calendar.getInstance().getTime());
			
			save(dilig);
			
			diligencia.setDiligencia(dilig);
			
			save(diligencia);
			
			for (SubDiligencia sub : diligencia.getSubDiligencias()){
				sub.setDiligencia(dilig);
				processadorSubDiligencia.cadastrarSubDiligencia(sub, diligencia);
			}
		}
		
	}

	public void alterarSituacaoProposta(AbstractDiligencia diligencia)
			throws SQLException, DAOException, NegocioException {
		List<AbstractDiligencia> diligencias = daoDiligenciaProposta.findDiligenciaPropostaByFichaPreencStatusTipoEtapa(diligencia.getDiligencia().getFichaAvalPreenchida().getId(),
				Diligencia.EM_PROCESSO_DILIGENCIA, diligencia.getDiligencia().getTipoEtapa().getId(), diligencia.getDiligencia().getSubtipoEtapa().getId(), null);
		
		if (diligencias.isEmpty()) {
		
			if (diligencia.isDiligenciaProposta()){
				
				PropostaPrograma prop = ((DiligenciaProposta) diligencia).getProposta();
				prop.setJustificativa("Proposta Saiu de Diligência.");
				
				if (diligencia.getDiligencia().getTipoEtapa().getId() == TipoEtapa.AVALIACAO)
					processadorPropostaPrograma.atualizarSituacao(prop, TipoSituacaoProposta.PENDENTE_ANALISE_MERITO_APOS_DILIGENCIA);
				else if (diligencia.getDiligencia().getTipoEtapa().getId() == TipoEtapa.HOMOLOGACAO_CTC){
					Reconsideracao recon = getGenericDao().findByExactField(Reconsideracao.class, "preenchimentoFicha.id", diligencia.getDiligencia().getFichaAvalPreenchida().getId());
					if (ValidatorUtil.isEmpty(recon))
						processadorPropostaPrograma.atualizarSituacao(prop, TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_CTC);
					else
						processadorPropostaPrograma.atualizarSituacao(prop, TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO_CTC);
				}else if (diligencia.getDiligencia().getTipoEtapa().getId() == TipoEtapa.RECONSIDERACAO){
					processadorPropostaPrograma.atualizarSituacao(prop, TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO);
				}else
					throw new NegocioException("Diligência não pertence a uma etapa válida.");
			}
			
		}
	}
	
	/**
	 * Método responsável pela finalização de diligência 
	 * 
	 * @param diligencia
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws IOException
	 * @throws SQLException
	 */
	public void finalizarDiligenciaComissao(AbstractDiligencia diligencia) throws NegocioException, DAOException, IOException, SQLException{
		if (diligencia.getDiligencia().isDiligenciaFinalizada())
			throw new NegocioException("A Diligência já foi finalizada.");
		
		getGenericDao().updateField(Diligencia.class, diligencia.getDiligencia().getId(), "statusDiligencia", Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA);
		
		List<AbstractDiligencia> diligencias = daoDiligenciaProposta.findDiligenciaPropostaByFichaPreencStatusTipoEtapa(diligencia.getDiligencia().getFichaAvalPreenchida().getId(),
				Diligencia.EM_PROCESSO_DILIGENCIA, diligencia.getDiligencia().getTipoEtapa().getId(), diligencia.getDiligencia().getSubtipoEtapa().getId(), null);
		
		if (diligencias.isEmpty()){
			
			if (diligencia.isDiligenciaProposta()){
				PropostaPrograma prop = ((DiligenciaProposta) diligencia).getProposta();
				prop.setJustificativa("Proposta Saiu de Diligência.");
				
				if (diligencia.getDiligencia().getTipoEtapa().isHomologacaoCTC()){
					Reconsideracao recon = getGenericDao().findByExactField(Reconsideracao.class, "preenchimentoFicha.id", diligencia.getDiligencia().getFichaAvalPreenchida().getId());
					if (ValidatorUtil.isEmpty(recon))
						processadorPropostaPrograma.atualizarSituacao(prop, TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_CTC);
					else
						processadorPropostaPrograma.atualizarSituacao(prop, TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO_CTC);
				} else
					throw new NegocioException("Diligência não pertence a uma etapa valida.");
					
//				processadorClientela.removerPropostaUltimaClientela(prop, diligencia.getDiligencia().getTipoEtapa().getId());
			}
		}
		
		
	}
	
	/**
	 * Método responsável pelo retorno de diligência
	 * 
	 * @param diligencia
	 * @throws IOException
	 * @throws SQLException
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void retornarPropostaClientela(AbstractDiligencia diligencia) throws DAOException, NegocioException, SQLException{
		if (diligencia.isDiligenciaProposta()){
			
			PropostaPrograma prop = ((DiligenciaProposta) diligencia).getProposta();
			
			List<AbstractDiligencia> diligencias = daoDiligenciaProposta.findDiligenciaPropostaByFichaPreencStatusTipoEtapa(diligencia.getDiligencia().getFichaAvalPreenchida().getId(),
					Diligencia.EM_PROCESSO_DILIGENCIA, diligencia.getDiligencia().getTipoEtapa().getId(), diligencia.getDiligencia().getSubtipoEtapa().getId(), null);
			
			if (diligencias.isEmpty()){
				prop.setJustificativa("Proposta Saiu de Diligência.");
				prop.setSituacaoAnterior(getDao(PropostaSituacaoDao.class).findSituacaoAnteriorPropostaPrograma(prop.getId()));
				processadorPropostaPrograma.atualizarSituacao(prop, prop.getSituacaoAnterior().getTipo().getId());
				processadorClientela.ativarPropostaUltimaClientela(prop, diligencia.getDiligencia().getTipoEtapa().getId());
			}
		}
	}
	
	public void responderComissaoComDiligencia(AbstractDiligencia obj, SubDiligencia subDiligencia, SubDiligencia subDiligenciaExtra) throws IOException, SQLException, NegocioException, DAOException {
		List<AbstractDiligencia> diligencias = daoDiligenciaProposta.findDiligenciaPropostaByFichaPreencStatusTipoEtapa(obj.getDiligencia().getFichaAvalPreenchida().getId(),
				Diligencia.EM_PROCESSO_DILIGENCIA, obj.getDiligencia().getTipoEtapa().getId(), obj.getDiligencia().getSubtipoEtapa().getId(), null);
		
		diligencias.remove(obj);
		
		if (!diligencias.isEmpty()){
			
			for (AbstractDiligencia dil : diligencias){
				
				for (SubDiligencia subDil : dil.getSubDiligencias())
					if (subDil.getTipoSubDiligencia().equals(subDiligenciaExtra.getTipoSubDiligencia()))
						throw new NegocioException("Já existe uma diligência do tipo "+subDiligenciaExtra.getTipoSubDiligencia().getNome()+" em progresso para a proposta associada.");
				
			}
		}
		
		if (obj.getDiligencia().isDiligenciaFinalizada())
			throw new NegocioException("A Diligência já foi finalizada.");
		
		processadorSubDiligencia.atualizarSituacaoSubDiligencia(subDiligencia, obj, TipoSituacaoSubDiligencia.DILIGENCIA_A_COMISSAO_RESPONDIDA, Modulo.PORTAL_COORDENADOR_AREA);
		
		getGenericDao().updateField(Diligencia.class, obj.getDiligencia().getId(), "statusDiligencia", Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA);
		
		AbstractDiligencia novaDiligencia = null;
		if (obj instanceof DiligenciaProposta)
			novaDiligencia = ((DiligenciaProposta) obj).clone();
		else
			throw new NegocioException("Tipo de diligência não tratado adequadamente pelo sistema.");
			
		novaDiligencia.setId(0);
		
		Long numero = daoDiligencia.getNextNumeroDiligencia();
		Long ano = new Long(CalendarUtil.getAnoAtual());
		
		Diligencia dilig = novaDiligencia.getDiligencia();
		dilig.setId(0);
		dilig.setJustificativa(null);
		dilig.setNumeroDiligencia(numero);
		dilig.setAnoDiligencia(ano);
		dilig.setStatusDiligencia(Diligencia.EM_PROCESSO_DILIGENCIA);
		dilig.setDataCadastro(Calendar.getInstance().getTime());
		
		if (ValidatorUtil.isEmpty(dilig.getTipoEtapa()))
			throw new NegocioException("Não foi selecionada uma etapa de avaliação para diligência.");
		
		if (ValidatorUtil.isEmpty(subDiligenciaExtra.getTipoSubDiligencia()))
			throw new NegocioException("Não foram selecionadas os tipos de diligência que faram parte da diligência.");
		
		save(dilig);
		
		novaDiligencia.setDiligencia(dilig);
		
		save(novaDiligencia);
	
		subDiligenciaExtra.setDiligencia(novaDiligencia.getDiligencia());
		subDiligenciaExtra.setSituacaoSubDiligencia(new SituacaoSubDiligencia());
		subDiligenciaExtra.getSituacaoSubDiligencia().setDescricao(subDiligenciaExtra.getJustificativa());
		processadorSubDiligencia.cadastrarSubDiligencia(subDiligenciaExtra, novaDiligencia);
		
	}
	
	/**
	 * Método responsável pela validação de diligência
	 * 
	 * @param diligencia
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	private void validarDiligencia(AbstractDiligencia diligencia) throws NegocioException, DAOException{
		
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (ValidatorUtil.isEmpty(diligencia.getDiligencia().getTipoEtapa()))
			lista.addErro("Não foi selecionada uma etapa de avaliação para diligência.");
		
		if (ValidatorUtil.isEmpty(diligencia.getSubDiligencias()))
			lista.addErro("Não foram selecionadas os tipos de diligência que faram parte da diligência.");
		
		if (diligencia.isDiligenciaProposta()) {
			
			DiligenciaProposta diligenciaProp = (DiligenciaProposta) diligencia;
			if (ValidatorUtil.isEmpty(diligenciaProp.getProposta()))
				lista.addErro("Não foi possível obter a associação entre a ficha e a proposta.");
			else {
				FichaAvaliacaoPreenchida preenchimento = getGenericDao().findByPrimaryKey(FichaAvaliacaoPreenchida.class, diligencia.getDiligencia().getFichaAvalPreenchida().getId());
				if (ValidatorUtil.isNotEmpty(preenchimento)){
					
					RelacionamentoPessoa consultor = getDao(ContextoRelacionamentoDao.class).findConsultor(getUsuarioLogado().getId());
					
					if (preenchimento.getSituacao().getTipo().isEmUso() && !preenchimento.getSituacao().getConsultor().equals(consultor))
						lista.addErro("A diligência não pode ser solicitada para a proposta pois a ficha esta EM USO no momento.");
				} else {
					lista.addErro("Não foi possível obter a associação entre a ficha e a proposta.");
				}
			}
		}
		
		if (diligencia.getSubDiligencias() == null || diligencia.getSubDiligencias().isEmpty()){
			lista.addErro("Não foi associada nenhuma atividade para a diligência criada.");
		}
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
}