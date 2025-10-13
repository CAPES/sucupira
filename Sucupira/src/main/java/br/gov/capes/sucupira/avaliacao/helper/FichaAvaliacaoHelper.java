package br.gov.capes.sucupira.avaliacao.helper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Named;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.AbstractSucupiraHelper;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAreaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoMinterDinterDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreencMetadadoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreenchidaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaPreenchidaQualidadeDao;
import br.gov.capes.sucupira.avaliacao.dao.GrupoConceitoDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDocumentoDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.SituacaoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreencMetadado;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreencItemQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQualidade;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.GrupoConceito;
import br.gov.capes.sucupira.avaliacao.dominio.ItemGrupoConceito;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.ReconsideracaoDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.DocumentoMetadado;
import br.gov.capes.sucupira.curso.dao.CursoConceitoDao;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dao.DocumentacaoDetalheDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DocumentoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.pcn.dao.PropostaCursoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocumento;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.StatusAdmissibilidade;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.ppgcoleta.dao.EnvioColetaDao;

@Named
public class FichaAvaliacaoHelper extends AbstractSucupiraHelper {

	private static final long serialVersionUID = -8245691826663419235L;
	
	@Inject
	private ArquivoMBean arquivoMBean;

	/**
	 * Responsável por recuperar os dados da ficha de avaliação, independente do seu tipo, 
	 * de acordo com a área de avaliação em questão
	 * 
	 * @param abstractFicha
	 * @throws ConfiguracaoAmbienteException 
	 * @throws ServicoDocumentosException 
	 * @throws DAOException 
	 */
	public AbstractFichaAvaliacao carregaDadosFichaAreaAvaliacao(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, DAOException, ServicoDocumentosException{
		if(abstractFicha instanceof FichaAvaliacaoProposta)
			abstractFicha = carregaDadosFichaAvaliacaoProposta((FichaAvaliacaoProposta)abstractFicha);
		else if(abstractFicha instanceof FichaAvaliacaoMinterDinter)
			abstractFicha = carregaDadosFichaAvaliacaoMinterDinter((FichaAvaliacaoMinterDinter)abstractFicha);
		else if(abstractFicha instanceof FichaAvaliacaoPrograma)
			abstractFicha = carregaDadosFichaAvaliacaoPrograma((FichaAvaliacaoPrograma)abstractFicha);
		
		if(!ValidatorUtil.isEmpty(abstractFicha.getFicha()))
			abstractFicha.setFicha(genericDao.findByPrimaryKey(FichaAvaliacao.class, abstractFicha.getFicha().getId()));
		else if(!ValidatorUtil.isEmpty(abstractFicha.getPreenchimentoFicha().getFichaAreaAvaliacao().getFicha()))
			abstractFicha.setFicha(genericDao.findByPrimaryKey(FichaAvaliacao.class, abstractFicha.getPreenchimentoFicha().getFichaAreaAvaliacao().getFicha().getId()));
		
		abstractFicha.getFicha().getGrupoConceito().setItens(getDao(GrupoConceitoDao.class).findAllByGrupo(abstractFicha.getFicha().getGrupoConceito().getId()));
		abstractFicha.getPreenchimentoFicha().setFichaAreaAvaliacao(getDao(FichaAreaAvaliacaoDao.class).findByFichaArea(abstractFicha.getFicha().getId(), getAreaAvaliacao(abstractFicha).getId()));
		return abstractFicha;
	}
	
	/**
	 * Responsável por recuperar os dados complementares da ficha de avaliação
	 * 
	 * @param abstractFicha
	 * @throws ConfiguracaoAmbienteException 
	 * @throws ServicoDocumentosException 
	 * @throws DAOException 
	 */
	public void carregarDadosComplementares(FichaAvaliacaoPreenchida preenchimento, boolean publico) throws IOException {
		preenchimento.setPreenchimentoQuesitos(getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitos(preenchimento.getId()));
		preenchimento.setPreenchimentoQualidade(getDao(FichaPreenchidaQualidadeDao.class).findByPreenchimentoFicha(preenchimento.getId()));
		preenchimento.setPreenchimentoQuesitosExcelencia(getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitosExcelencia(preenchimento.getId()));
		preenchimento.setConteudoMetadados(getDao(FichaAvaliacaoPreencMetadadoDao.class).findByFichaPreenchimento(preenchimento.getId()));
		preenchimento.setHistorico(getDao(FichaAvaliacaoPreenchidaDao.class).findHistorico(preenchimento.getId()));
		preenchimento.getReconsideracao();
		
		for (FichaAvaliacaoPreencMetadado c : preenchimento.getConteudoMetadados()) {
			if(c.getDetalhe().isInHabilitaConteudo()) {
				String conteudo = c.getConteudo();
				if (ValidatorUtil.isEmpty(c.getDetalhe().getDescricao())) {
					if (ValidatorUtil.isNotEmpty(conteudo)) {
						if ("Sim".equalsIgnoreCase(conteudo))
							c.getDetalhe().setInRespostaSim(true);
						else
							c.getDetalhe().setInRespostaSim(false);
					}
				} else {
					if (ValidatorUtil.isNotEmpty(conteudo)) {
						c.getDetalhe().setInRespostaSim(true);
					}
				}
			}
		}
		
		if (ValidatorUtil.isNotEmpty(preenchimento.getReconsideracao())){
			preenchimento.getReconsideracao().setDocumentos(
					getDao(ReconsideracaoDocumentoDao.class).findByField(ReconsideracaoDocumento.class, "reconsideracao.id", preenchimento.getReconsideracao().getId()));
		}
		
		if (preenchimento.getId() != 0) {
			if (publico){
				
				carregarDiligenciasAssociadas(preenchimento,TipoSituacaoSubDiligencia.getSituacoesDisponivelCoordenadorPPG());
				
				if (ParecerCtcHelper.isConjuntoPareceres(preenchimento.getJustificativaCtc()))
					preenchimento.setJustificativaCtc(ParecerCtcHelper.getParecerFinal(preenchimento.getJustificativaCtc()).getTexto());
				
				if (ValidatorUtil.isNotEmpty(preenchimento.getReconsideracao()) 
						&& ParecerCtcHelper.isConjuntoPareceres(preenchimento.getReconsideracao().getJustificativaCtc()))
					preenchimento.getReconsideracao().setJustificativaCtc(ParecerCtcHelper.getParecerFinal(preenchimento.getReconsideracao().getJustificativaCtc()).getTexto());
					
			} else {
				carregarDiligenciasAssociadas(preenchimento,null);
				deserializarParecerAvaliacao(preenchimento);
				if (ValidatorUtil.isNotEmpty(preenchimento.getReconsideracao()))
					deserializarParecerReconsideracao(preenchimento); 
				
			}

		}
	}
	
	/**
	 * Responsável por recuperar os dados da ficha de avaliação de cursos novos
	 * 
	 * @param fichaProposta
	 * @throws ConfiguracaoAmbienteException
	 * @throws DAOException 
	 * @throws ServicoDocumentosException 
	 */
	private FichaAvaliacaoProposta carregaDadosFichaAvaliacaoProposta(FichaAvaliacaoProposta fichaProposta) throws ConfiguracaoAmbienteException, DAOException, ServicoDocumentosException{
	
		if(fichaProposta.getId() > 0)
			fichaProposta = genericDao.findByPrimaryKey(fichaProposta);
		else{
			long idFicha = fichaProposta.getFicha().getId();
			long idProposta = fichaProposta.getProposta().getId();
			
			fichaProposta = new FichaAvaliacaoProposta();
			fichaProposta.inicializaDados();
			fichaProposta.getPreenchimentoFicha().inicializaDados();
			
			//Recupera a proposta de cursos novos.
			fichaProposta.setProposta(getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(idProposta));
			
			//Recupera a associação entre a ficha de avaliação e a área de avaliação.
			fichaProposta.getPreenchimentoFicha().setFichaAreaAvaliacao(getDao(FichaAreaAvaliacaoDao.class).
					findByFichaArea(idFicha, fichaProposta.getProposta().getAreaAvaliacao().getId()));
			
			//Recupera a ficha de avaliação.
			fichaProposta.getPreenchimentoFicha().setFichaAvaliacao(fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao().getFicha());
			
			fichaProposta.getProposta().setStatusAdmissibilidade(genericDao.findByExactField(StatusAdmissibilidade.class, "propostaPrograma.id", fichaProposta.getProposta().getId()));
			
		}
		
		validaCamposAprovada(fichaProposta.getPreenchimentoFicha());

		fichaProposta.setFichaArea(fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao());
		fichaProposta.setFicha(fichaProposta.getPreenchimentoFicha().getFichaAreaAvaliacao().getFicha());
		
		fichaProposta.getProposta().setPropostasCurso(getDao(PropostaProgramaDao.class).findPropostasCurso(fichaProposta.getProposta().getId()));
		fichaProposta.getProposta().setIntituicaoEnsino(getDao(PropostaInstituicaoEnsinoDao.class).findPrincipalByProposta(fichaProposta.getProposta().getId()));
		for(PropostaCurso curso : fichaProposta.getProposta().getPropostasCurso()){
			if(curso.getGrauAcademico().isMestradoAcademicoOrProfissional())
				fichaProposta.setPossuiMestrado(true);
			
			if(curso.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
				fichaProposta.setPossuiDoutorado(true);
		}
		
		fichaProposta.getProposta().setDocumentos(genericDao.findByField(PropostaDocumento.class, "proposta.id", fichaProposta.getProposta().getId()));
		for(PropostaDocumento p : fichaProposta.getProposta().getDocumentos())
			p.setDocumento(BeanUtil.getBean(ArquivoMBean.class).getArquivo(p.getIdDocumento()));
		
		return fichaProposta;
	}
	
	private void validaCamposAprovada(FichaAvaliacaoPreenchida fichaAvaliacaoPreenchida) {
		if (fichaAvaliacaoPreenchida.getAprovadaB()==null) {
			fichaAvaliacaoPreenchida.setAprovadaB(2);			
		}
		if (fichaAvaliacaoPreenchida.getAprovadaCtcB()==null) {
			fichaAvaliacaoPreenchida.setAprovadaCtcB(2);
		}
		if (fichaAvaliacaoPreenchida.getAprovadaDoutoradoB()==null) {
			fichaAvaliacaoPreenchida.setAprovadaDoutoradoB(2);
		}
		if (fichaAvaliacaoPreenchida.getAprovadaDoutoradoCtcB()==null) {
			fichaAvaliacaoPreenchida.setAprovadaDoutoradoCtcB(2);
		}
		if (fichaAvaliacaoPreenchida.getAprovadaAposDiligenciaB()==null){
			fichaAvaliacaoPreenchida.setAprovadaAposDiligenciaB(2);
		}
		if (fichaAvaliacaoPreenchida.getAprovadaDoutoradoAposDiligenciaB()==null) {
			fichaAvaliacaoPreenchida.setAprovadaDoutoradoAposDiligenciaB(2);
		}
		
		if (fichaAvaliacaoPreenchida.getReconsideracao()!=null) {
			if (fichaAvaliacaoPreenchida.getReconsideracao().getAprovadaDoutoradoB()==null){
				fichaAvaliacaoPreenchida.getReconsideracao().setAprovadaDoutoradoB(2);
			}
			if (fichaAvaliacaoPreenchida.getReconsideracao().getAprovadaMestradoB()==null){
				fichaAvaliacaoPreenchida.getReconsideracao().setAprovadaMestradoB(2);
			}
			if (fichaAvaliacaoPreenchida.getReconsideracao().getAprovadaMestradoCtcB()==null){
				fichaAvaliacaoPreenchida.getReconsideracao().setAprovadaMestradoCtcB(2);
			}
			if (fichaAvaliacaoPreenchida.getReconsideracao().getAprovadaDoutoradoCtcB()==null){
				fichaAvaliacaoPreenchida.getReconsideracao().setAprovadaDoutoradoCtcB(2);
			}
			
		}
	}
	
	/**
	 * Responsável por recuperar os dados da ficha de avaliação de propostas minter/dinter
	 * 
	 * @param fichaMinterDinter
	 * @throws ConfiguracaoAmbienteException
	 * @throws DAOException 
	 * @throws ServicoDocumentosException 
	 * @throws Exception
	 */
	private FichaAvaliacaoMinterDinter carregaDadosFichaAvaliacaoMinterDinter(FichaAvaliacaoMinterDinter fichaMinterDinter) throws ConfiguracaoAmbienteException, DAOException, ServicoDocumentosException{
		if(fichaMinterDinter.getId() > 0)
			fichaMinterDinter = genericDao.findByPrimaryKey(fichaMinterDinter);
		else{
			long idFicha = fichaMinterDinter.getFicha().getId();
			long idProjeto = fichaMinterDinter.getProposta().getId();
			
			fichaMinterDinter = new FichaAvaliacaoMinterDinter();
			fichaMinterDinter.inicializaDados();
			fichaMinterDinter.getPreenchimentoFicha().inicializaDados();
			
			//Recupera a proposta de minter/dinter.
			fichaMinterDinter.setProposta(getDao(PropostaMinterDinterDao.class).findProjetadaById(idProjeto));
			
			//Recupera a associação entre a ficha de avaliação e a área de avaliação.
			fichaMinterDinter.getPreenchimentoFicha().setFichaAreaAvaliacao(getDao(FichaAreaAvaliacaoDao.class).
					findByFichaArea(idFicha, fichaMinterDinter.getProposta().getAreaAvaliacao().getId()));
			
			//Recupera a ficha de avaliação.
			fichaMinterDinter.getPreenchimentoFicha().setFichaAvaliacao(fichaMinterDinter.getPreenchimentoFicha().getFichaAreaAvaliacao().getFicha());
			
			validaCamposAprovada(fichaMinterDinter.getPreenchimentoFicha());
		}
		
		fichaMinterDinter.setFicha(fichaMinterDinter.getFicha());
		fichaMinterDinter.setFichaArea(fichaMinterDinter.getPreenchimentoFicha().getFichaAreaAvaliacao());
		
		if(fichaMinterDinter.getProposta().getTipo().isMestrado())
			fichaMinterDinter.setPossuiMestrado(true);
		
		if(fichaMinterDinter.getProposta().getTipo().isDoutorado())
			fichaMinterDinter.setPossuiDoutorado(true);
								
		fichaMinterDinter.getProposta().setDocumentos(genericDao.findByField(DocumentoMinterDinter.class, "proposta.id", fichaMinterDinter.getProposta().getId()));
		for(DocumentoMinterDinter p : fichaMinterDinter.getProposta().getDocumentos())
			p.setArquivo(BeanUtil.getBean(ArquivoMBean.class).getArquivo(p.getIdDocumento()));
		
		return fichaMinterDinter;
	}
	
	/**
	 * Responsável por recuperar os dados da ficha de avaliação de programas
	 * 
	 * @param fichaPrograma
	 */
	private FichaAvaliacaoPrograma carregaDadosFichaAvaliacaoPrograma(FichaAvaliacaoPrograma fichaPrograma){
		if(fichaPrograma.getId() > 0){
			fichaPrograma = genericDao.findByPrimaryKey(fichaPrograma);
			fichaPrograma.setPrograma(getDao(ProgramaDao.class).findById(fichaPrograma.getPrograma().getId()));
		} else {
			long idFicha = fichaPrograma.getFicha().getId();
			long idPrograma = fichaPrograma.getPrograma().getId();
			
			fichaPrograma = new FichaAvaliacaoPrograma();
			fichaPrograma.inicializaDados();
			fichaPrograma.getPreenchimentoFicha().inicializaDados();

			fichaPrograma.setPrograma(getDao(ProgramaDao.class).findById(idPrograma));
			
			//Recupera a associação entre a ficha de avaliação e a área de avaliação.
			fichaPrograma.getPreenchimentoFicha().setFichaAreaAvaliacao(getDao(FichaAreaAvaliacaoDao.class).
					findByFichaArea(idFicha, fichaPrograma.getPrograma().getAreaConhecimento().getAreaAvaliacao().getId()));
			
			//Recupera a ficha de avaliação.
			fichaPrograma.getPreenchimentoFicha().setFichaAvaliacao(fichaPrograma.getPreenchimentoFicha().getFichaAreaAvaliacao().getFicha());
			
			validaCamposAprovada(fichaPrograma.getPreenchimentoFicha());
		}
		
		fichaPrograma.setFichaArea(fichaPrograma.getPreenchimentoFicha().getFichaAreaAvaliacao());
		fichaPrograma.setFicha(fichaPrograma.getPreenchimentoFicha().getFichaAreaAvaliacao().getFicha());
		fichaPrograma.setAvaliacaoPrograma(getDao(AvaliacaoProgramaDao.class).findByProgramaPeriodo(fichaPrograma.getPrograma().getId(), fichaPrograma.getFicha().getEtapa().getPeriodoAvaliacao().getId()));
		fichaPrograma.setRecursos(getDao(RecursoAvaliacaoProgramaDao.class).findByPrograma(fichaPrograma.getPrograma().getId()));
		
		Map<Curso, Map<Integer,CursoConceito>> conceitos = getDao(CursoConceitoDao.class).findAnoConceitoByPrograma(fichaPrograma.getPrograma().getId());
		fichaPrograma.getPrograma().setCursos(getDao(CursoDao.class).findCursosByPrograma(fichaPrograma.getPrograma().getId()));
		for (Curso c : fichaPrograma.getPrograma().getCursos()){
			if (conceitos.containsKey(c))
				c.setAnoConceito(conceitos.get(c));
			if (c.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
				fichaPrograma.setPossuiDoutorado(true);
			if (c.getGrauAcademico().isMestradoAcademicoOrProfissional())
				fichaPrograma.setPossuiMestrado(true);
		}
		
		List<CalendarioEvento> calendarios = getDao(PeriodoAvaliacaoDao.class).findCalendarios(fichaPrograma.getFicha().getEtapa().getPeriodoAvaliacao().getId());
		fichaPrograma.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().getPeriodoAvaliacao().setCalendarioEventos(calendarios);
		List<Integer> anosBase = new ArrayList<Integer>();
		for (CalendarioEvento cal : calendarios)
			anosBase.add(cal.getAnoBase());
			
		fichaPrograma.setDocumentacaoAvaliacao(getDao(DocumentacaoDetalheDao.class).findByAvaliacaoPrograma(fichaPrograma.getPrograma().getId(),anosBase));
		fichaPrograma.setEnvios(getDao(EnvioColetaDao.class).findIdEnvioHomologadoAgrupadoPorCalendarioByProgramaCalendario(fichaPrograma.getPrograma().getId(), 
				SucupiraUtil.getIdsObjetos(calendarios)));
		fichaPrograma.setDocumentosAnexados(genericDao.findByFields(DocumentoMetadado.class, new String[] {"programa.id", "periodoAvaliacao"}, new Object[] {fichaPrograma.getPrograma().getId(), fichaPrograma.getFicha().getEtapa().getPeriodoAvaliacao().getId()}));
		setInfoDocumentosAnexados(fichaPrograma);
		
		return fichaPrograma;
	}

	private void setInfoDocumentosAnexados(FichaAvaliacaoPrograma fichaPrograma) {
		try {
			for (DocumentoMetadado doc : fichaPrograma.getDocumentosAnexados())
				doc.setArquivo(arquivoMBean.getArquivo(doc.getIdDocumento()));
		} catch (ServicoDocumentosException e) {
			e.printStackTrace();
		}
		
		Collections.sort(fichaPrograma.getDocumentosAnexados(), new Comparator<DocumentoMetadado>() {
			@Override
			public int compare(DocumentoMetadado a1, DocumentoMetadado a2) {
				return a1.getArquivo().getNome().compareToIgnoreCase(a2.getArquivo().getNome());
			}
			
		});

	}

	private void carregarDiligenciasAssociadas(FichaAvaliacaoPreenchida preenchimento,List<Long> situacoesDiligencia) {
		preenchimento.setDiligenciasAvaliacao(getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByFichaPreencStatusTipoEtapa(preenchimento.getId(), 
				null, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE, situacoesDiligencia));
		preenchimento.getDiligenciasAvaliacao().addAll(getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByFichaPreencStatusTipoEtapa(preenchimento.getId(), 
				null, TipoEtapa.AVALIACAO, SubtipoEtapa.RECONSIDERACAO, situacoesDiligencia));
		preenchimento.setDiligenciasCTC(getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByFichaPreencStatusTipoEtapa(preenchimento.getId(), 
				null, TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.ANALISE, situacoesDiligencia));
		preenchimento.getDiligenciasCTC().addAll(getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByFichaPreencStatusTipoEtapa(preenchimento.getId(), 
				null, TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.RECONSIDERACAO, situacoesDiligencia));
	}

	public void deserializarParecerAvaliacao(FichaAvaliacaoPreenchida preenchimento) throws IOException {
		if (ValidatorUtil.isNotEmpty(preenchimento.getJustificativaCtc()) && ParecerCtcHelper.isConjuntoPareceres(preenchimento.getJustificativaCtc())){
			
			List<ParecerDto> pareceres = ParecerCtcHelper.parseObjeto("");
			if (ParecerCtcHelper.isConjuntoPareceres(preenchimento.getJustificativaCtc())){
				pareceres = ParecerCtcHelper.parseObjeto(preenchimento.getJustificativaCtc());
			}
			for (ParecerDto parecer : pareceres){
				if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_PRIMEIRO_PARECER)
					preenchimento.setParecerPrimeiroRelator(parecer);
				else if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_SEGUNDO_PARECER)
					preenchimento.setParecerSegundoRelator(parecer);
				else if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_PARECER_FINAL) {
						preenchimento.setJustificativaCtc(parecer.getTexto());
				}
			}
		}
	}
	
	public static ParecerDto deserializaParecerCtcFinal(String parecerCtc) throws IOException {
		if (ValidatorUtil.isNotEmpty(parecerCtc) && ParecerCtcHelper.isConjuntoPareceres(parecerCtc)){
			
			List<ParecerDto> pareceres = ParecerCtcHelper.parseObjeto("");
			if (ParecerCtcHelper.isConjuntoPareceres(parecerCtc)){
				pareceres = ParecerCtcHelper.parseObjeto(parecerCtc);
			}
			for (ParecerDto parecer : pareceres){
				if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_PARECER_FINAL)
					return parecer;
			}
		}
		return null;
	}

	public void deserializarParecerReconsideracao(FichaAvaliacaoPreenchida preenchimento) throws IOException {
		if (ValidatorUtil.isNotEmpty(preenchimento.getReconsideracao()) && ValidatorUtil.isNotEmpty(preenchimento.getReconsideracao().getJustificativaCtc())){
			
			List<ParecerDto> pareceres = ParecerCtcHelper.parseObjeto("");
			if (ParecerCtcHelper.isConjuntoPareceres(preenchimento.getReconsideracao().getJustificativaCtc())){
				pareceres = ParecerCtcHelper.parseObjeto(preenchimento.getReconsideracao().getJustificativaCtc());
				for (ParecerDto parecer : pareceres){
					if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_PRIMEIRO_PARECER){
						preenchimento.getReconsideracao().setParecerPrimeiroRelator(parecer);
					} else if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_SEGUNDO_PARECER){
						preenchimento.getReconsideracao().setParecerSegundoRelator(parecer);
					} else if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_PARECER_FINAL && parecer.isParecerFinal()){
						preenchimento.getReconsideracao().setJustificativaCtc(parecer.getTexto());
					}
				}
			}
		}
	}
	
	/**
	 * Responsável pela area de avaliação
	 * 
	 * @return
	 */
	private AreaAvaliacao getAreaAvaliacao(AbstractFichaAvaliacao abstractFicha){
		if(abstractFicha instanceof FichaAvaliacaoProposta)
			return ((FichaAvaliacaoProposta) abstractFicha).getProposta().getAreaAvaliacao();
		else if(abstractFicha instanceof FichaAvaliacaoPrograma)
			return ((FichaAvaliacaoPrograma) abstractFicha).getPrograma().getAreaConhecimento().getAreaAvaliacao();
		else if(abstractFicha instanceof FichaAvaliacaoMinterDinter)
			return ((FichaAvaliacaoMinterDinter) abstractFicha).getProposta().getAreaAvaliacao();
		else
			return null;
	}
	
	/**
	 * Responsável por calcular a tendência dominante dos itens de quesitos
	 * 
	 * @param e
	 * @throws Exception 
	 */
	public String tendenciaDominanteItens(FichaPreenchidaQuesito preenchimentoQuesitos){
		
		if(!ValidatorUtil.isEmpty(preenchimentoQuesitos.getPreenchimentoItens())){

			double tendenciaDominante = calculoTendenciaItem(preenchimentoQuesitos,false);
			
			if(tendenciaDominante == 0){
				return " - ";
			}
			
			String tendenciaDominanteQuesitos = " - ";
			List<ItemGrupoConceito> conceitos = getDao(GrupoConceitoDao.class).findAllByGrupo(preenchimentoQuesitos.getQuesitoFicha().getGrupo().getId());
			for(ItemGrupoConceito ig : conceitos){
				if(ig.getValorInicio() <= tendenciaDominante && tendenciaDominante <= ig.getValorFim())
					if (tendenciaDominanteQuesitos.equals(" - "))
						tendenciaDominanteQuesitos = ig.getNome();
					else
						tendenciaDominanteQuesitos += "/"+ig.getNome();
			}
			return tendenciaDominanteQuesitos;
		}
		
		return " - ";
	}
	
	/**
	 * Responsável por calcular a tendência dominante dos itens de quesitos
	 * 
	 * @param e
	 * @throws Exception 
	 */
	public String tendenciaDominanteItensReconsideracao(FichaPreenchidaQuesito preenchimentoQuesitos){
		
		if(!ValidatorUtil.isEmpty(preenchimentoQuesitos.getPreenchimentoItens())){

			double tendenciaDominante = calculoTendenciaItem(preenchimentoQuesitos,true);
			
			if(tendenciaDominante == 0){
				return " - ";
			}
			
			String tendenciaDominanteQuesitos = " - ";
			List<ItemGrupoConceito> conceitos = getDao(GrupoConceitoDao.class).findAllByGrupo(preenchimentoQuesitos.getQuesitoFicha().getGrupo().getId());
			for(ItemGrupoConceito ig : conceitos){
				if(ig.getValorInicio() <= tendenciaDominante && tendenciaDominante <= ig.getValorFim())
					if (tendenciaDominanteQuesitos.equals(" - "))
						tendenciaDominanteQuesitos = ig.getNome();
					else
						tendenciaDominanteQuesitos += "/"+ig.getNome();
			}
			return tendenciaDominanteQuesitos;
		}
		
		return " - ";
	}
	
	public List<ItemGrupoConceito> faixaConceitoQuesito(FichaPreenchidaQuesito preenchimentoQuesitos){
		
		if(!ValidatorUtil.isEmpty(preenchimentoQuesitos.getPreenchimentoItens())){
			
			double tendenciaDominante = calculoTendenciaItem(preenchimentoQuesitos,false);
			
			List<ItemGrupoConceito> conceitos = getDao(GrupoConceitoDao.class).findAllByGrupo(preenchimentoQuesitos.getQuesitoFicha().getGrupo().getId());
			if (tendenciaDominante == 0){
				return conceitos;
			} else {
				List<ItemGrupoConceito> faixaConceitos = new ArrayList<ItemGrupoConceito>();
				for(ItemGrupoConceito ig : conceitos){
					if(ig.getValorInicio() <= tendenciaDominante && tendenciaDominante <= ig.getValorFim()){
						if (!faixaConceitos.contains(ig))
							faixaConceitos.add(ig);
					}
				}
				
				return faixaConceitos;
			}	
		}
		
		return new ArrayList<ItemGrupoConceito>();
	}
	
	private Double calculoTendenciaItem(FichaPreenchidaQuesito preenchimentoQuesitos, boolean isReconsideracao){
		double totalNotas = 0;
		double totalPesos = 0;
		List<ItemGrupoConceito> conceitos = getDao(GrupoConceitoDao.class).findAllByGrupo(preenchimentoQuesitos.getQuesitoFicha().getGrupo().getId());
		
		for(FichaPreencItemQuesito itemQuesito : preenchimentoQuesitos.getPreenchimentoItens()){
			//só é calculado caso o item quesito seja ponderável
			if(itemQuesito.getItemQuesito().getItemQuesito().isPonderavel()){
				//verifica se o quesito já foi avaliado, ou seja, se já foi informado alguma nota pra ele.
				if(isReconsideracao){
					if(!ValidatorUtil.isEmpty(itemQuesito.getAvaliacaoReconsideracao())){
						//O cálculo desconsidera o Conceito do Item caso o mesmo for "Não aplicável"
						if (conceitos.get(conceitos.indexOf(itemQuesito.getAvaliacaoReconsideracao())).getValorItem() != 0.0) {
							totalNotas += conceitos.get(conceitos.indexOf(itemQuesito.getAvaliacaoReconsideracao())).getValorItem() * itemQuesito.getItemQuesito().getPeso();
							totalPesos += itemQuesito.getItemQuesito().getPeso();
						}
					}
				}else{
					if(!ValidatorUtil.isEmpty(itemQuesito.getAvaliacao())){
						//O cálculo desconsidera o Conceito do Item caso o mesmo for "Não aplicável"
						if (conceitos.get(conceitos.indexOf(itemQuesito.getAvaliacao())).getValorItem() != 0.0) {
							totalNotas += conceitos.get(conceitos.indexOf(itemQuesito.getAvaliacao())).getValorItem() * itemQuesito.getItemQuesito().getPeso();
							totalPesos += itemQuesito.getItemQuesito().getPeso();
						}
					}
				}
			}
		}
		
		return totalPesos != 0 ? totalNotas/totalPesos : 0;
	}
	
	/**
	 * Responsável por calcular a tendência dominante dos quesitos
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String calculaTendenciaDominanteQuesitos(List<FichaPreenchidaQuesito> preenchimentoQuesitos, boolean reconsideracao){
		
		if(!ValidatorUtil.isEmpty(preenchimentoQuesitos)){
			double totalNotas = 0;
			double totalPesos = 0;
			Map<GrupoConceito, List<ItemGrupoConceito>> grupoConceitos = getDao(GrupoConceitoDao.class).findAll();
			List<ItemGrupoConceito> conceitosFicha = grupoConceitos.get(preenchimentoQuesitos.get(0).getFichaAvaliacao().getGrupoConceito());
			for(FichaPreenchidaQuesito q : preenchimentoQuesitos){
				List<ItemGrupoConceito> conceitos = grupoConceitos.get(q.getQuesitoFicha().getGrupo());
				//só é calculado caso o quesito seja ponderável
				if(q.getQuesito().getQuesito().isPonderavel()){
					//verifica se o quesito já foi avaliado, ou seja, se já foi informado alguma nota pra ele.
					if(reconsideracao){
						if(!ValidatorUtil.isEmpty(q.getConceitoReconsideracao())){
							//O cálculo desconsidera o Conceito do Quesito caso o mesmo for "Não aplicável"
							if (conceitos.get(conceitos.indexOf(q.getConceitoReconsideracao())).getValorItem() != 0.0) {
								totalNotas += conceitos.get(conceitos.indexOf(q.getConceitoReconsideracao())).getValorItem() * q.getQuesito().getPeso();
								totalPesos += q.getQuesito().getPeso();
							}
						}
					}else{
						if(!ValidatorUtil.isEmpty(q.getConceitoComissao())){
							//O cálculo desconsidera o Conceito do Quesito caso o mesmo for "Não aplicável"
							if (conceitos.get(conceitos.indexOf(q.getConceitoComissao())).getValorItem() != 0.0) {
								totalNotas += conceitos.get(conceitos.indexOf(q.getConceitoComissao())).getValorItem() * q.getQuesito().getPeso();
								totalPesos += q.getQuesito().getPeso();
							}
						}
					}
				}
			}
			
			double tendenciaDominante = totalPesos != 0 ? totalNotas/totalPesos : 0;
			
			if(tendenciaDominante == 0)
				return " - ";
			
			String tendenciaDominanteQuesitos = " - ";
			for(ItemGrupoConceito ig : conceitosFicha){
				if(ig.getValorInicio() <= tendenciaDominante && tendenciaDominante <= ig.getValorFim())
					if (tendenciaDominanteQuesitos.equals(" - "))
						tendenciaDominanteQuesitos = ig.getNome();
					else
						tendenciaDominanteQuesitos += "/"+ig.getNome();
			}
			return tendenciaDominanteQuesitos;
		}
		return " - ";
	}

	public String calculaTendenciaDominanteQualidade(List<FichaPreenchidaQualidade> preenchimentoQualidade) {
		return calculaTendenciaDominanteQualidade(preenchimentoQualidade, false);
	}
	
	public String calculaTendenciaDominanteQualidadeReconsideracao(List<FichaPreenchidaQualidade> preenchimentoQualidade) {
		return calculaTendenciaDominanteQualidade(preenchimentoQualidade, true);
	}
	
	private String calculaTendenciaDominanteQualidade(List<FichaPreenchidaQualidade> preenchimentoQualidade, boolean reconsideracao) {
		if(!ValidatorUtil.isEmpty(preenchimentoQualidade)){
			double totalNotas = 0;
			double totalPesos = 0;
			List<ItemGrupoConceito> conceitos = getDao(GrupoConceitoDao.class).findAllByGrupo(preenchimentoQualidade.get(0).getFichaAvaliacao().getGrupoConceito().getId());
			
			for(FichaPreenchidaQualidade q : preenchimentoQualidade){
				//só é calculado caso o quesito seja ponderável
				if(q.getQuesitoFicha().isPonderavel()){
					//verifica se o quesito já foi avaliado, ou seja, se já foi informado alguma nota pra ele.
					if(reconsideracao){
						if(!ValidatorUtil.isEmpty(q.getConceitoReconsideracao())){
							//O cálculo desconsidera o Conceito de Qualidade caso o mesmo for "Não aplicável"
							if (conceitos.get(conceitos.indexOf(q.getConceitoReconsideracao())).getValorItem() != 0.0) {
								totalNotas += conceitos.get(conceitos.indexOf(q.getConceitoReconsideracao())).getValorItem() * q.getQuesito().getPeso();
								totalPesos += q.getQuesito().getPeso();
							}
						}
					}else{
						if(!ValidatorUtil.isEmpty(q.getConceitoComissao())){
							//O cálculo desconsidera o Conceito de Qualidade caso o mesmo for "Não aplicável"
							if (conceitos.get(conceitos.indexOf(q.getConceitoComissao())).getValorItem() != 0.0) {
								totalNotas += conceitos.get(conceitos.indexOf(q.getConceitoComissao())).getValorItem() * q.getQuesito().getPeso();
								totalPesos += q.getQuesito().getPeso();
							}
						}
					}
				}
			}
			
			double tendenciaDominante = totalPesos != 0 ? totalNotas/totalPesos : 0;
			
			if(tendenciaDominante == 0)
				return " - ";
			
			String tendenciaDominanteQualidade = " - ";
			for(ItemGrupoConceito ig : conceitos){
				if(ig.getValorInicio() <= tendenciaDominante && tendenciaDominante <= ig.getValorFim())
					if (tendenciaDominanteQualidade.equals(" - "))
						tendenciaDominanteQualidade = ig.getNome();
					else
						tendenciaDominanteQualidade += "/"+ig.getNome();
			}
			return tendenciaDominanteQualidade;
		}
		return " - ";
	}
	
	public boolean isExibiDesmembramentoCurso(AbstractFichaAvaliacao abstractFicha){
		if (abstractFicha.isAvaliacaoPrograma()){
			
			Map<Long,Long> mapaGrauCurso = ((FichaAvaliacaoPrograma) abstractFicha).getPrograma().mapCursosGrauId();
			return (abstractFicha.getPreenchimentoFicha().getNota() == 3 
					&& ( mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_ACADEMICO) && mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO)
							|| mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_PROFISSIONAL) && mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL)));
		}
		return false;
	}
	
	public boolean isExibiDesmembramentoCursoCTC(AbstractFichaAvaliacao abstractFicha){
		if (abstractFicha.isAvaliacaoPrograma()){
			Map<Long,Long> mapaGrauCurso = ((FichaAvaliacaoPrograma) abstractFicha).getPrograma().mapCursosGrauId();
			return (abstractFicha.getPreenchimentoFicha().getNotaCtc() == 3 
					&& (mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_ACADEMICO) && mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO)
							|| mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_PROFISSIONAL) && mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL)));
			
		}
		return false;
	}
	
	public boolean isExibiDesmembramentoCursoReconsideracao(AbstractFichaAvaliacao abstractFicha){
		if (abstractFicha.isAvaliacaoPrograma() && ValidatorUtil.isNotEmpty(abstractFicha.getPreenchimentoFicha().getReconsideracao())){
			
			Map<Long,Long> mapaGrauCurso = ((FichaAvaliacaoPrograma) abstractFicha).getPrograma().mapCursosGrauId();
			return (abstractFicha.getPreenchimentoFicha().getReconsideracao().getNotaMestrado() == 3 
					&& (mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_ACADEMICO) && mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO)
							|| mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_PROFISSIONAL) && mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL)));
		}
		return false;
	}
	
	public boolean isExibiDesmembramentoCursoReconsideracaoCTC(AbstractFichaAvaliacao abstractFicha){
		if (abstractFicha.isAvaliacaoPrograma() && ValidatorUtil.isNotEmpty(abstractFicha.getPreenchimentoFicha().getReconsideracao())){
			
			Map<Long,Long> mapaGrauCurso = ((FichaAvaliacaoPrograma) abstractFicha).getPrograma().mapCursosGrauId();
			return (abstractFicha.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc() == 3 
					&& (mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_ACADEMICO) && mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO)
							|| mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_PROFISSIONAL) && mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL)));
		}
		return false;
	}
	
	public boolean isExecutaSalvamentoAutomatico(){
		return isSalvamentoAutomaticoaAtivado() && (getIntervaloSalvamentoAutomatico() > 0);
	}
	
	public boolean isSalvamentoAutomaticoaAtivado(){
		try {
			return ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.SALVAMENTO_AUTOMATICO_FICHA).isAtivo();
		} catch (DAOException e) {
			e.printStackTrace();
			return false;
		}
	}
	
	public int getIntervaloSalvamentoAutomatico(){
		try {
			return (Integer.valueOf(ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.SALVAMENTO_AUTOMATICO_FICHA).getValor()))*1000;
		} catch (DAOException e) {
			e.printStackTrace();
			return 0;
		}
	}
	
	public List<AbstractFichaAvaliacao> carregaDadosFichasAreaAvaliacao(List<AbstractFichaAvaliacao> fichas) throws IOException{
		
		List<AbstractFichaAvaliacao> listaFichas = new ArrayList<>();
		List<AbstractFichaAvaliacao> fichasProposta = new ArrayList<>();
		List<AbstractFichaAvaliacao> fichasProjeto = new ArrayList<>();
		List<AbstractFichaAvaliacao> fichasPrograma = new ArrayList<>();
		
		for (AbstractFichaAvaliacao abst : fichas){
			if (abst instanceof FichaAvaliacaoProposta){
				fichasProposta.add(abst);
			} else if (abst instanceof FichaAvaliacaoMinterDinter){
				fichasProjeto.add(abst);
			} else if (abst instanceof FichaAvaliacaoPrograma){
				fichasPrograma.add(abst);
			}
		}
		
		if (!fichasProposta.isEmpty()){
			fichasProposta = getDao(FichaAvaliacaoPropostaDao.class).findByFichasProposta(SucupiraUtil.getIdsObjetos(fichasProposta));
			Map<Long, List<PropostaCurso>> propCursos = getDao(PropostaCursoDao.class).findPropostaCursoByProposta(SucupiraUtil.getIdsObjetos(fichasProposta, "proposta.id"));
			
			for (AbstractFichaAvaliacao fichaProp : fichasProposta){
				
				List<PropostaCurso> propCurso = propCursos.get(((FichaAvaliacaoProposta) fichaProp).getProposta().getId());
				((FichaAvaliacaoProposta) fichaProp).getProposta().setPropostasCurso(propCurso);
				for (PropostaCurso pc : propCurso){
					if (pc.getGrauAcademico().isMestradoAcademicoOrProfissional())
						fichaProp.setPossuiMestrado(true);
					else if (pc.getGrauAcademico().isDoutorado())
						fichaProp.setPossuiDoutorado(true);
				}
			}
			
			listaFichas.addAll(fichasProposta);
		}
		if (!fichasProjeto.isEmpty()){
			
			fichasProjeto = getDao(FichaAvaliacaoMinterDinterDao.class).findByFichaProjeto(SucupiraUtil.getIdsObjetos(fichasProjeto));
			
			for (AbstractFichaAvaliacao fichaProj : fichasProjeto){
				if(((FichaAvaliacaoMinterDinter) fichaProj).getProposta().getTipo().isTipoMestrado())
					fichaProj.setPossuiMestrado(true);
				
				if(((FichaAvaliacaoMinterDinter) fichaProj).getProposta().getTipo().isTipoDoutorado())
					fichaProj.setPossuiDoutorado(true);
			}
			
			listaFichas.addAll(fichasProjeto);
			
		}
		if (!fichasPrograma.isEmpty()){
			listaFichas.addAll(getDao(FichaAvaliacaoProgramaDao.class).findByFichaPrograma(SucupiraUtil.getIdsObjetos(fichasPrograma)));
		}
		
		return listaFichas;
		
	}

	public void carregaDadosComplementares(List<AbstractFichaAvaliacao> listaFichas) throws IOException {
		List<Long> idsPreenc = SucupiraUtil.getIdsObjetos(listaFichas,"preenchimentoFicha.id");
		
		List<AreaAvaliacao> listaAreas = getDao(AreaAvaliacaoDao.class).findAllProjetada();
		
		Map<Long, FichaAvaliacaoPreenchida> mapaPreenchimento = getDao(FichaAvaliacaoPreenchidaDao.class).findByIds(idsPreenc);
		Map<FichaAvaliacaoPreenchida,List<FichaPreenchidaQuesito>> mapaQuesito = getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitosByPreenchimentos(idsPreenc);
		Map<FichaAvaliacaoPreenchida,List<FichaPreenchidaQuesito>> mapaQuesitoExc = getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitosExcelenciaByPreenchimentos(idsPreenc);
		Map<FichaAvaliacaoPreenchida,List<FichaPreenchidaQualidade>> mapaQualidade = getDao(FichaPreenchidaQualidadeDao.class).findByPreenchimentoFicha(idsPreenc);
		Map<FichaAvaliacaoPreenchida,List<FichaAvaliacaoPreencMetadado>> mapaMetadado = getDao(FichaAvaliacaoPreencMetadadoDao.class).findByFichaPreenchimento(idsPreenc);
		Map<FichaAvaliacaoPreenchida,Reconsideracao> mapaReconsideracao = getDao(ReconsideracaoDao.class).findByPreenchimentoFicha(idsPreenc);
		
		for (AbstractFichaAvaliacao abst : listaFichas){
			abst.getFichaArea().setArea(listaAreas.get(listaAreas.indexOf(abst.getFichaArea().getArea())));
			
			abst.getPrograma().setCursos(getDao(CursoDao.class).findByPrograma(abst.getPrograma().getId()));
			abst.setPreenchimentoFicha(mapaPreenchimento.get(abst.getPreenchimentoFicha().getId()));
			abst.getPreenchimentoFicha().setPreenchimentoQuesitos(mapaQuesito.get(abst.getPreenchimentoFicha()) != null ? mapaQuesito.get(abst.getPreenchimentoFicha()) : new ArrayList<FichaPreenchidaQuesito>());
			
			if (mapaQuesitoExc.containsKey(abst.getPreenchimentoFicha()))
				abst.getPreenchimentoFicha().setPreenchimentoQuesitosExcelencia(mapaQuesitoExc.get(abst.getPreenchimentoFicha()));
			
			if (mapaQualidade.containsKey(abst.getPreenchimentoFicha()))
				abst.getPreenchimentoFicha().setPreenchimentoQualidade(mapaQualidade.get(abst.getPreenchimentoFicha()));
			
			if (mapaMetadado.containsKey(abst.getPreenchimentoFicha())){
				abst.getPreenchimentoFicha().setConteudoMetadados(mapaMetadado.get(abst.getPreenchimentoFicha()));
				for (FichaAvaliacaoPreencMetadado c : abst.getPreenchimentoFicha().getConteudoMetadados()) {
					if(c.getDetalhe().isInHabilitaConteudo()) {
						String conteudo = c.getConteudo();
						if (ValidatorUtil.isEmpty(c.getDetalhe().getDescricao())) {
							if (ValidatorUtil.isNotEmpty(conteudo)) {
								if ("Sim".equalsIgnoreCase(conteudo))
									c.getDetalhe().setInRespostaSim(true);
								else
									c.getDetalhe().setInRespostaSim(false);
							}
						} else {
							if (ValidatorUtil.isNotEmpty(conteudo)) {
								c.getDetalhe().setInRespostaSim(true);
							}
						}
					}
				}
			}
			
			if (mapaReconsideracao.containsKey(abst.getPreenchimentoFicha()))
				abst.getPreenchimentoFicha().setReconsideracao(mapaReconsideracao.get(abst.getPreenchimentoFicha()));
			
			deserializarParecerAvaliacao(abst.getPreenchimentoFicha());
			if (ValidatorUtil.isNotEmpty(abst.getPreenchimentoFicha().getReconsideracao()))
				deserializarParecerReconsideracao(abst.getPreenchimentoFicha()); 
		}
		
		carregarDiligenciasAssociadas(listaFichas,null);
	}
	
	private void carregarDiligenciasAssociadas(List<AbstractFichaAvaliacao> listaFichas,List<Long> situacoesDiligencia) {
		List<Long> idsPreenc = SucupiraUtil.getIdsObjetos(listaFichas,"preenchimentoFicha.id");
		
		Map<FichaAvaliacaoPreenchida,List<AbstractDiligencia>> diligenciaAvaliacao = getDao(DiligenciaPropostaDao.class)
				.findByFichaPreencStatusTipoEtapa(idsPreenc, null, TipoEtapa.AVALIACAO, situacoesDiligencia);
		
		Map<FichaAvaliacaoPreenchida,List<AbstractDiligencia>> diligenciaCtc = getDao(DiligenciaPropostaDao.class)
				.findByFichaPreencStatusTipoEtapa(idsPreenc, null, TipoEtapa.HOMOLOGACAO_CTC, situacoesDiligencia);
		
		for (AbstractFichaAvaliacao abst : listaFichas){
			if (diligenciaAvaliacao.containsKey(abst.getPreenchimentoFicha()))
				abst.getPreenchimentoFicha().setDiligenciasAvaliacao(diligenciaAvaliacao.get(abst.getPreenchimentoFicha()));
			
			if (diligenciaCtc.containsKey(abst.getPreenchimentoFicha()))
				abst.getPreenchimentoFicha().setDiligenciasCTC(diligenciaCtc.get(abst.getPreenchimentoFicha()));
		}
	}
	
	public boolean isEmReconsideracao(AbstractFichaAvaliacao ficha){
		if (ficha.isAvaliacaoCursosNovos()){
			return getDao(PropostaSituacaoDao.class).existeSituacaoHistoricoProposta(((FichaAvaliacaoProposta) ficha).getProposta().getId(), 
					TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA);
		} else if (ficha.isAvaliacaoMinterDinter()){
			return getDao(PropostaSituacaoMinterDinterDao.class).existeSituacaoHistoricoProjeto(((FichaAvaliacaoMinterDinter) ficha).getProposta().getId(), 
					TipoSituacaoProjeto.ANALISADA_RECONSIDERACAO_PRO_REITORIA);
		} else if (ficha.isAvaliacaoPrograma()){
			if (ValidatorUtil.isEmpty(ficha.getPreenchimentoFicha()))
				return false;
			
			EtapaAvaliacao etapa = getDao(FichaAvaliacaoDao.class).findEtapaByFichaAvaliacaoPreenchida(ficha.getPreenchimentoFicha().getId());
			
			return getDao(SituacaoAvaliacaoProgramaDao.class).isExisteSituacaoHistorico(((FichaAvaliacaoPrograma) ficha).getPrograma().getId(), 
					etapa.getPeriodoAvaliacao().getId(), TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO);
		}
		
		return false;
	}
	
	public boolean mostraRelatorioAreaReconsideracao(AbstractFichaAvaliacao ficha) {
		EtapaAvaliacao etapa = getDao(FichaAvaliacaoDao.class).findEtapaByFichaAvaliacaoPreenchida(ficha.getPreenchimentoFicha().getId());
		return getDao(SituacaoAvaliacaoProgramaDao.class).isExisteSituacaoHistorico(((FichaAvaliacaoPrograma) ficha).getPrograma().getId(), 
				etapa.getPeriodoAvaliacao().getId(), TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO);
	}
	
	public Map<AbstractFichaAvaliacao, Boolean> isEmReconsideracao(List<AbstractFichaAvaliacao> fichas){
		Map<AbstractFichaAvaliacao, Boolean> listaFichas = new HashMap<AbstractFichaAvaliacao, Boolean>();
		List<FichaAvaliacaoProposta> fichasProposta = new ArrayList<>();
		List<FichaAvaliacaoMinterDinter> fichasProjeto = new ArrayList<>();
		List<FichaAvaliacaoPrograma> fichasPrograma = new ArrayList<>();
		
		for (AbstractFichaAvaliacao abst : fichas){
			if (abst instanceof FichaAvaliacaoProposta){
				fichasProposta.add((FichaAvaliacaoProposta) abst);
			} else if (abst instanceof FichaAvaliacaoMinterDinter){
				fichasProjeto.add((FichaAvaliacaoMinterDinter) abst);
			} else if (abst instanceof FichaAvaliacaoPrograma){
				fichasPrograma.add((FichaAvaliacaoPrograma) abst);
			}
		}
		
		if (!fichasProposta.isEmpty()){
			
			Map<PropostaPrograma, Boolean> situacaoApcn = getDao(PropostaSituacaoDao.class).existeSituacaoHistoricoProposta(
					SucupiraUtil.getIdsObjetos(fichasProposta, "proposta.id"), 
					TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA);
			
			for (FichaAvaliacaoProposta fichaProp : fichasProposta){
				if (situacaoApcn.containsKey(fichaProp.getProposta()))
					listaFichas.put(fichaProp, situacaoApcn.get(fichaProp.getProposta()));
				else
					listaFichas.put(fichaProp, false);
			}
		}
		if (!fichasProjeto.isEmpty()){
			
			Map<PropostaMinterDinter, Boolean> situacaoMinter = getDao(PropostaSituacaoMinterDinterDao.class).existeSituacaoHistoricoProjeto(
					SucupiraUtil.getIdsObjetos(fichasProjeto, "proposta.id"), 
					TipoSituacaoProjeto.ANALISADA_RECONSIDERACAO_PRO_REITORIA);
			
			for (FichaAvaliacaoMinterDinter fichaProj : fichasProjeto){
				if (situacaoMinter.containsKey(fichaProj.getProposta()))
					listaFichas.put(fichaProj, situacaoMinter.get(fichaProj.getProposta()));
				else
					listaFichas.put(fichaProj, false);
			}
			
		}
		if (!fichasPrograma.isEmpty()){
			Map<FichaAvaliacaoPreenchida, AvaliacaoPrograma> avalProgramas = getDao(AvaliacaoProgramaDao.class)
					.findByPreenchimentoFicha(SucupiraUtil.getIdsObjetos(fichasPrograma,"preenchimentoFicha.id"));
			
			Map<AvaliacaoPrograma,Boolean> situacaoAval = getDao(SituacaoAvaliacaoProgramaDao.class).isExisteSituacaoHistorico(SucupiraUtil.getIdsObjetos(avalProgramas.values()), 
					TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA);
			
			for (FichaAvaliacaoPrograma fichaProg : fichasPrograma){
				
				if (ValidatorUtil.isEmpty(fichaProg.getPreenchimentoFicha())) {
					listaFichas.put(fichaProg, false);
					continue;
				}
				
				AvaliacaoPrograma aval = avalProgramas.get(fichaProg.getPreenchimentoFicha());
				
				if (situacaoAval.containsKey(aval))
					listaFichas.put(fichaProg, situacaoAval.get(aval));
				else
					listaFichas.put(fichaProg, false);
			}
		}
		
		return listaFichas;
	}
	
	public List<Integer> getNotasAvaliacao(boolean possuiDoutorado){
		List<Integer> notas = new ArrayList<Integer>();
		notas.add(1);
		notas.add(2);
		notas.add(3);
		notas.add(4);
		notas.add(5);
		
		if (possuiDoutorado){
			notas.add(6);
			notas.add(7);
		}
		
		return notas;
	}
	
}
