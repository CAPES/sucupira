package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.Stateless;
import javax.ejb.TransactionManagement;
import javax.ejb.TransactionManagementType;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sae.dao.ConsultasSAEDao;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.ClientelaVisitaDao;
import br.gov.capes.sucupira.avaliacao.dao.ContextoRelacionamentoDao;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAreaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoMinterDinterDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreencMetadadoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreenchidaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.GrupoConceitoDao;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dao.SituacaoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.SubDiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.ClientelaVisita;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoRelacionamento;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DocumentoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocumento;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por auxiliar alguns casos de uso e realizar algumas validações de 
 * negócio em comum
 *
 * @author Thalisson Muriel
 *
 */

@Stateless
@TransactionManagement(TransactionManagementType.BEAN)
public class ProcessadorAvaliacaoHelper extends ProcessadorSucupira{
	
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/**
	 * Verifica se é possível acessar a solicitação de reconsideração de uma proposta
	 * 
	 * @return
	 * @throws DAOException
	 */
	public boolean isPermiteReconsideracao(AbstractFichaAvaliacao abstractFicha) throws DAOException{
		if(abstractFicha == null)
			return false;
		
		if (!isPeriodoReconsideracao(abstractFicha))
			return false;
		
		boolean existeReconsideracao = getDao(ReconsideracaoDao.class).existeReconsideracao(abstractFicha.getPreenchimentoFicha().getId());
		
		if(abstractFicha.isAvaliacaoPrograma()){
			EtapaAvaliacao etapaAvaliacao = getDao(FichaAvaliacaoDao.class).findEtapaByFichaAvaliacaoPreenchida(((FichaAvaliacaoPrograma)abstractFicha).getPreenchimentoFicha().getId());
			AvaliacaoPrograma avaliacao = getDao(AvaliacaoProgramaDao.class).findByProgramaPeriodo(((FichaAvaliacaoPrograma)abstractFicha).getPrograma().getId(), etapaAvaliacao.getPeriodoAvaliacao().getId());
			SituacaoAvaliacaoPrograma sitAval = getDao(SituacaoAvaliacaoProgramaDao.class).findAtualByAvaliacaoPrograma(avaliacao.getId());
			
			if (sitAval.getTipo().isResultadoPublicadoAnalise() || (existeReconsideracao && sitAval.getTipo().isRetornadaProReitoria()))
				return true;
		} else if (abstractFicha.isAvaliacaoCursosNovos()){
			PropostaSituacao sitAtual = getDao(PropostaSituacaoDao.class).findSituacaoAtualPropostaPrograma(((FichaAvaliacaoProposta) abstractFicha).getProposta().getId());
			
			if (sitAtual.getTipo().isResultadoPublicadoAnalise() || (existeReconsideracao && sitAtual.getTipo().isRetornadaReconsideracaoProReitoria()))
				return true;
		}
		
		return false;
	}
	
	/**
	 * Verifica se é possível acessar a solicitação de reconsideração de uma proposta
	 * 
	 * @return
	 * @throws DAOException
	 */
	public boolean isPermiteReconsideracao(FichaAvaliacaoPreenchida ficha){
		if(ficha == null)
			return false;
		
		return !getDao(ReconsideracaoDao.class).existeReconsideracao(ficha.getId());
	}
	
	/**
	 * Verifica se ainda está no período de realizar algum operação de reconsideração
	 * 
	 * @param dataPublicacao
	 * @return
	 * @throws DAOException
	 */
	public boolean isPeriodoReconsideracao(AbstractFichaAvaliacao abstractFicha) throws DAOException{
		
		Date dataPublicacao = getDao(FichaAvaliacaoPreenchidaDao.class)
				.findDataPublicacao(abstractFicha.getPreenchimentoFicha().getId());
		
		if(dataPublicacao == null)
			return false;
		
		int numMaximoDias = -1;
		
		if (abstractFicha.isAvaliacaoCursosNovos())
			numMaximoDias = ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RECONSIDERACAO_APCN);
		else if (abstractFicha.isAvaliacaoMinterDinter())
			numMaximoDias = ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RECONSIDERACAO_MINTER_DINTER);
		else if (abstractFicha.isAvaliacaoPrograma())
			numMaximoDias = ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RECONSIDERACAO_PROGRAMA);
		
		int numDias = CalendarUtil.calculoDias(dataPublicacao, null);
		if(numDias <= numMaximoDias)
			return true;

		return false;
	}
	
	public boolean isPermiteResponderDiligenciaTecnica(PropostaPrograma proposta) throws DAOException, NegocioException{
		
		if (ValidatorUtil.isEmpty(proposta.getSituacao()))
			proposta.setSituacao(getDao(PropostaSituacaoDao.class).findSituacaoAtualPropostaPrograma(proposta.getId()));
		
		if (!proposta.getSituacao().getTipo().isEmDiligenciaTecnica())
			throw new NegocioException("A proposta não está, atualmente, em diligência técnica.");
		
		int numMaximoDias = ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RESPOSTA_DILIGENCIA_TECNICA_APCN);
		int numDias = CalendarUtil.calculoDias(proposta.getSituacao().getDataCadastro(), null);
		
		if(numDias <= numMaximoDias)
			return true;

		return false;
		
	}
	
	public boolean isPermiteResponderDiligenciaTecnica(PropostaMinterDinter projeto) throws DAOException, NegocioException{
		
		if (ValidatorUtil.isEmpty(projeto.getSituacao()))
			projeto.setSituacao(getDao(PropostaSituacaoMinterDinterDao.class).findSituacaoAtualProjetoMinterDinter(projeto.getId()));
		
		if (ValidatorUtil.isEmpty(projeto.getSituacaoAnterior()))
			projeto.setSituacaoAnterior(getDao(PropostaSituacaoMinterDinterDao.class).findSituacaoAnteriorByProposta(projeto.getId()));
		
		if (!projeto.getSituacao().getTipo().isEmDiligenciaTecnica() 
				&& !(projeto.getSituacao().getTipo().isPendenteCoordenadorPrograma() && projeto.getSituacaoAnterior().getTipo().isEmDiligenciaTecnica()))
			throw new NegocioException("O Projeto não está, atualmente, em diligência técnica.");
		
		int numMaximoDias = ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RESPOSTA_DILIGENCIA_TECNICA_MINTER_DINTER);
		int numDias = CalendarUtil.calculoDias(projeto.getSituacao().getDataCadastro(), null);
		
		if(numDias <= numMaximoDias)
			return true;

		return false;
		
	}
	
	public Date getDataPublicacaoMaximaConclusaoCursosNovos() throws DAOException{
		return getDataPublicacaoMaximaConclusao(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
	}
	
	public Date getDataPublicacaoMaximaConclusaoMinterDinter() throws DAOException{
		return getDataPublicacaoMaximaConclusao(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
	}
	
	public Date getDataPublicacaoMaximaConclusaoProgramas() throws DAOException{
		return getDataPublicacaoMaximaConclusao(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
	}
	
	private Date getDataPublicacaoMaximaConclusao(TipoAvaliacao tipo) throws DAOException{
		int diasReconsideracao = 0;
		
		if (tipo.isCursosNovos()){
			diasReconsideracao = ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RECONSIDERACAO_APCN);
		} else if (tipo.isMinterDinter()) {
			diasReconsideracao = ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RECONSIDERACAO_MINTER_DINTER);
		} else if (tipo.isPrograma()){
			diasReconsideracao = ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RECONSIDERACAO_PROGRAMA);
		}
		
		return CalendarUtil.decrementarDias(diasReconsideracao);
	}
	
	/**
	 * Responsável por recuperar a AbstractFichaAvaliacao de acordo com a ficha preenchida.
	 * 
	 * @param ficha
	 * @return
	 * @throws DAOException
	 */
	public AbstractFichaAvaliacao getFicha(FichaAvaliacaoPreenchida ficha) throws DAOException{
		Object abstractFiha = null;
		
		if(ValidatorUtil.isEmpty(ficha))
			return null;
		
		abstractFiha = getDao(FichaAvaliacaoPropostaDao.class).findByExactField(FichaAvaliacaoProposta.class, "preenchimentoFicha.id", ficha.getId());
		
		if(abstractFiha == null)
			abstractFiha = getDao(FichaAvaliacaoMinterDinterDao.class).findByExactField(FichaAvaliacaoMinterDinter.class, "preenchimentoFicha.id", ficha.getId());
		if(abstractFiha == null)
			abstractFiha = getDao(FichaAvaliacaoProgramaDao.class).findByExactField(FichaAvaliacaoPrograma.class, "preenchimentoFicha.id", ficha.getId());
		
		return abstractFiha != null ? (AbstractFichaAvaliacao)abstractFiha : null;
	}
	
	public void carregarDadosFichaAvaliacao(AbstractFichaAvaliacao abstractFicha, boolean carregarDocumentos) throws ConfiguracaoAmbienteException, Exception{
		if(abstractFicha instanceof FichaAvaliacaoProposta)
			carregaDadosFichaAvaliacaoProposta((FichaAvaliacaoProposta)abstractFicha, carregarDocumentos);
		else if(abstractFicha instanceof FichaAvaliacaoMinterDinter)
			carregaDadosFichaAvaliacaoMinterDinter((FichaAvaliacaoMinterDinter)abstractFicha, carregarDocumentos);
		else if(abstractFicha instanceof FichaAvaliacaoPrograma)
			carregaDadosFichaAvaliacaoPrograma((FichaAvaliacaoPrograma)abstractFicha, carregarDocumentos);
		
		if(!ValidatorUtil.isEmpty(abstractFicha.getFicha()))
			abstractFicha.setFicha(getGenericDao().findByPrimaryKey(FichaAvaliacao.class, abstractFicha.getFicha().getId()));
		else if(!ValidatorUtil.isEmpty(abstractFicha.getPreenchimentoFicha().getFichaAreaAvaliacao().getFicha()))
			abstractFicha.setFicha(getGenericDao().findByPrimaryKey(FichaAvaliacao.class, abstractFicha.getPreenchimentoFicha().getFichaAreaAvaliacao().getFicha().getId()));
		
		abstractFicha.getFicha().getGrupoConceito().setItens(getDao(GrupoConceitoDao.class).findAllByGrupo(abstractFicha.getFicha().getGrupoConceito().getId()));
		abstractFicha.getPreenchimentoFicha().setFichaAreaAvaliacao(getDao(FichaAreaAvaliacaoDao.class).findByFichaArea(abstractFicha.getFicha().getId(), getAreaAvaliacao(abstractFicha).getId()));
		
		abstractFicha.getPreenchimentoFicha().setPreenchimentoQuesitos(getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitos(abstractFicha.getPreenchimentoFicha().getId()));
		abstractFicha.getPreenchimentoFicha().setPreenchimentoQuesitosExcelencia(getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitosExcelencia(abstractFicha.getPreenchimentoFicha().getId()));
		abstractFicha.getPreenchimentoFicha().setConteudoMetadados(getDao(FichaAvaliacaoPreencMetadadoDao.class).findByFichaPreenchimento(abstractFicha.getPreenchimentoFicha().getId()));
		abstractFicha.getPreenchimentoFicha().setReconsideracao(getDao(ReconsideracaoDao.class).findByExactField(Reconsideracao.class, "preenchimentoFicha.id", abstractFicha.getPreenchimentoFicha().getId()));
		
		if (abstractFicha.getPreenchimentoFicha().getId() != 0){
			
			Map<Long, List<ContextoRelacionamento>> comissao = getDao(ContextoRelacionamentoDao.class).findConsultoresDiligenciaByFicha(abstractFicha.getPreenchimentoFicha().getId(),TipoEtapa.AVALIACAO);
			abstractFicha.getPreenchimentoFicha().setComissaoAvaliacao(getDao(ContextoRelacionamentoDao.class).findConsultoresAvaliacaoAPCN(abstractFicha.getPreenchimentoFicha().getId()));
			
			List<ClientelaVisita> clientelasVisita = getDao(ClientelaVisitaDao.class).findClientelaVisitaByFicha(abstractFicha.getPreenchimentoFicha().getId());
			Map<Long, List<RelacionamentoPessoa>> comissaoVisita = new HashMap<Long, List<RelacionamentoPessoa>>();
			
			if (!clientelasVisita.isEmpty()){
				List<Long> idsEventos = new ArrayList<Long>();
				for (ClientelaVisita c : clientelasVisita)
					idsEventos.add(c.getIdEventoSAE());
				
				Map<Long, List<PessoaFisica>> comissaoVisitaSAE = getDao(ConsultasSAEDao.class).findConsultoresByEventos(idsEventos);
				
				for (Entry<Long, List<PessoaFisica>> e : comissaoVisitaSAE.entrySet())
					comissaoVisita.put(e.getKey(), getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoasTipoSubPapelTipoSuperPapelTipoRelacionamento(SucupiraUtil.getIdsObjetos(e.getValue()), TipoPapelPessoa.CONSULTOR,TipoPapelPessoa.REFERENCIA_CONSULTOR,TipoRelacionamentoPessoa.CONSULTORIA));
				
				
			}
			
			List<Long> situacoes = null;
			if (getUsuarioLogado() == null && (getUsuarioPublico() != null && getUsuarioPublico().isAcessoPublico())) {
				situacoes = TipoSituacaoSubDiligencia.getSituacoesDisponivelCoordenadorPPG();
			}
			
			abstractFicha.getPreenchimentoFicha().setDiligenciasAvaliacao(getDao(DiligenciaPropostaDao.class).
					findDiligenciaPropostaByFichaPreencStatusTipoEtapa(abstractFicha.getPreenchimentoFicha().getId(), null, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE, situacoes));
			
			for (AbstractDiligencia diligencia : abstractFicha.getPreenchimentoFicha().getDiligenciasAvaliacao()){
				
				if (comissao.containsKey(diligencia.getDiligencia().getId()))
					diligencia.setComissaoSolicitante(comissao.get(diligencia.getDiligencia().getId()));
				
				for (SubDiligencia sub : diligencia.getSubDiligencias()){
					
					if (sub.getSituacaoSubDiligencia().getTipo().isSolicitacaoRecusadaCoordArea())
						sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_COORD_AREA));
					else
						sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES));

					if (sub.getTipoSubDiligencia().isSubDiligenciaVisita()){
						for (ClientelaVisita c : clientelasVisita){
							if (c.getSubDiligencia().equals(sub) && comissaoVisita.containsKey(c.getIdEventoSAE()))
								sub.setComissaoVisita(comissaoVisita.get(c.getIdEventoSAE()));
						}
					}
					

				}
			}
			
			abstractFicha.getPreenchimentoFicha().setDiligenciasCTC(getDao(DiligenciaPropostaDao.class).
					findDiligenciaPropostaByFichaPreencStatusTipoEtapa(abstractFicha.getPreenchimentoFicha().getId(), null, TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.ANALISE, situacoes));
			
			for (AbstractDiligencia diligencia : abstractFicha.getPreenchimentoFicha().getDiligenciasCTC()){
				for (SubDiligencia sub : diligencia.getSubDiligencias()){
					if (sub.getTipoSubDiligencia().isSubDiligenciaComissao())
						sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES));
					else {
						if (sub.getSituacaoSubDiligencia().getTipo().isSolicitacaoRecusadaCoordArea())
							sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_COORD_AREA));
						else
							sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES));
					}
				}
			}
		}
	}
	
	/**
	 * Responsável por recuperar os dados da ficha de avaliação de cursos novos
	 * 
	 * @param fichaProposta
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	private void carregaDadosFichaAvaliacaoProposta(FichaAvaliacaoProposta fichaProposta, boolean carregarArquivos) throws ConfiguracaoAmbienteException, Exception{
		PropostaInstituicaoEnsino propostaIes = (PropostaInstituicaoEnsino) fichaProposta.getProposta().getIntituicaoEnsino();
		
		fichaProposta.setFichaArea(fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao());
		fichaProposta.setFicha(fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao().getFicha());
		
		fichaProposta.getProposta().setIntituicaoEnsino(propostaIes);
		
		fichaProposta.getProposta().setPropostasCurso(getDao(PropostaProgramaDao.class).findPropostasCurso(fichaProposta.getProposta().getId()));
		for(PropostaCurso curso : fichaProposta.getProposta().getPropostasCurso()){
			if(curso.getGrauAcademico().isMestradoAcademicoOrProfissional())
				fichaProposta.setPossuiMestrado(true);
			
			if(curso.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
				fichaProposta.setPossuiDoutorado(true);
		}
		
		fichaProposta.getProposta().setDocumentos(getGenericDao().findByField(PropostaDocumento.class, "proposta.id", fichaProposta.getProposta().getId()));
		if (carregarArquivos) {
			for(PropostaDocumento p : fichaProposta.getProposta().getDocumentos())
				p.setDocumento(arquivoMBean.getArquivo(p.getIdDocumento()));
		}
	}
	
	/**
	 * Responsável por recuperar os dados da ficha de avaliação de programas
	 * 
	 * @param fichaPrograma
	 */
	private void carregaDadosFichaAvaliacaoPrograma(FichaAvaliacaoPrograma fichaPrograma, boolean carregarArquivos){

	}
	
	/**
	 * Responsável por recuperar os dados da ficha de avaliação de propostas minter/dinter
	 * 
	 * @param fichaMinterDinter
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	private void carregaDadosFichaAvaliacaoMinterDinter(FichaAvaliacaoMinterDinter fichaMinterDinter, boolean carregarArquivos) throws ConfiguracaoAmbienteException, Exception{
		if(fichaMinterDinter.getId() == 0){
			fichaMinterDinter = new FichaAvaliacaoMinterDinter();
			fichaMinterDinter.inicializaDados();
			fichaMinterDinter.getPreenchimentoFicha().inicializaDados();
			
			//Recupera a proposta de minter/dinter.
			fichaMinterDinter.setProposta(getGenericDao().findByPrimaryKey(fichaMinterDinter.getProposta()));
			
			//Recupera a associação entre a ficha de avaliação e a área de avaliação.
			fichaMinterDinter.getPreenchimentoFicha().setFichaAreaAvaliacao(getDao(FichaAreaAvaliacaoDao.class).
					findByFichaArea(fichaMinterDinter.getFicha().getId(), fichaMinterDinter.getProposta().getAreaAvaliacao().getId()));
			
			//Recupera a ficha de avaliação.
			fichaMinterDinter.getPreenchimentoFicha().setFichaAvaliacao(fichaMinterDinter.getPreenchimentoFicha().getFichaAreaAvaliacao().getFicha());
		}
		
		fichaMinterDinter.setFicha(fichaMinterDinter.getFicha());
		fichaMinterDinter.setFichaArea(fichaMinterDinter.getPreenchimentoFicha().getFichaAreaAvaliacao());
		
		if(fichaMinterDinter.getProposta().getTipo().isMestrado())
			fichaMinterDinter.setPossuiMestrado(true);
		
		if(fichaMinterDinter.getProposta().getTipo().isDoutorado())
			fichaMinterDinter.setPossuiDoutorado(true);
								
		fichaMinterDinter.getProposta().setDocumentos(getGenericDao().findByField(DocumentoMinterDinter.class, "proposta.id", fichaMinterDinter.getProposta().getId()));
		if (carregarArquivos) {
			for(DocumentoMinterDinter p : fichaMinterDinter.getProposta().getDocumentos())
				p.setArquivo(arquivoMBean.getArquivo(p.getIdDocumento()));
		}
	}
	
	private FichaAvaliacaoProposta getFichaProposta(AbstractFichaAvaliacao abstractFicha){
		return (FichaAvaliacaoProposta) abstractFicha;
	}
	
	private FichaAvaliacaoMinterDinter getFichaMinterDinter(AbstractFichaAvaliacao abstractFicha){
		return (FichaAvaliacaoMinterDinter) abstractFicha;
	}
	
	private AreaAvaliacao getAreaAvaliacao(AbstractFichaAvaliacao abstractFicha){
		if(abstractFicha instanceof FichaAvaliacaoProposta)
			return getFichaProposta(abstractFicha).getProposta().getAreaAvaliacao();
		else if(abstractFicha instanceof FichaAvaliacaoPrograma)
			return null;
		else if(abstractFicha instanceof FichaAvaliacaoMinterDinter)
			return getFichaMinterDinter(abstractFicha).getProposta().getAreaAvaliacao();
		else
			return null;
	}
}