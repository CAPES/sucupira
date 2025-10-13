package br.gov.capes.sucupira.minter_dinter.solicitacao.negocio;

import static br.gov.capes.sucupira.minter_dinter.solicitacao.helper.TipoMinterDinterHelper.getDenominacaoGrausByTipo;
import static br.gov.capes.sucupira.minter_dinter.solicitacao.helper.TipoMinterDinterHelper.getTiposByModalidade;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.helper.CorporativoConverter;
import br.gov.capes.corporativo_pre.dao.CorreioEletronicoPreDao;
import br.gov.capes.corporativo_pre.dao.IdentificadorRegistradoPreDao;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.negocio.ProcessadorPessoaPre;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.HistoricoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorPromotor;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorReceptor;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterDetalhamento;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorSolicitacaoDocumento;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoMinterDinterInstituicao;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoProgramaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.solicitacao.dao.SolicitacaoProgramaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.solicitacao.mensagem.MensagemNegocioSolicitacaoMinterDinter;

@Stateless
public class ProcessadorSolicitacaoMinterDinter extends ProcessadorSolicitacao<SolicitacaoProgramaMinterDinter> {

	public static final int NOTA_MINIMA_SOLICITACAO = 4;
	
	public static final int NOTA_MINIMA_SOLICITACAO_DOUTORADO = 5;
	
	/** programas avaliados com nota 6 ou 7 poderão cadastrar uma turma excedente em cada nível concomitantemente */
	public static final int NOTA_MINIMA_SOLICITACAO_UNICA = 5;
	
	public static final int TAMANHO_MAXIMO_ANEXO_MB = 10;
	
	public static final List<String> EXTENSAO_VALIDAS = Arrays.asList("doc", "docx", "odt", "pdf", "jpeg", "jpg", "png", "gif", "bmp", "xls", "xlsx");

	@Inject
	private SolicitacaoProgramaMinterDinterDao dao;
	
	@Inject
	private CoordenadorProgramaDao daoCoordenadorPrograma;
	
	@Inject
	private ProgramaInstituicaoEnsinoDao daoProgramaIes;
	
	@Inject
	private ProgramaDao daoPrograma;
	
	@Inject
	private DocenteDao daoDocente;
	
	@Inject
	private CursoDao daoCurso;
	
	@Inject
	private ProgramaMinterDinterDao daoMinterDinter;
	
	@Inject
	private HistoricoSolicitacaoDao daoHistoricoSolicitacao;
	
	@Inject
	private ProReitorDao daoProReitor;
	
	@EJB
	private ProcessadorPessoaPre processadorPessoaPre;
	
	@EJB
	private ProcessadorSolicitacaoDocumento processadorDocumento;
	
	@EJB
	public ProcessadorSolicitacaoInstituicaoMinterDinter processadorSolicitacaoInstituicaoMinterDinter;

	@EJB
	private ProcessadorProgramaMinterDinter processadorMinterDinter;
	
	@Override
	public void solicitar(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException, DAOException, ArqException {
		
		valida(solicitacao);
		
		for (SolicitacaoMinterDinterInstituicao solInst : solicitacao.getInstituicoes()) {
			for (SolicitacaoMinterDinterInstituicao solInstIds : solicitacao.getInstituicoes()) {
				if (ValidatorUtil.isNotEmpty(solInstIds.getCoordenadorReceptora()) && solInstIds.getCoordenadorReceptora().getIdentificador().getNumero().equals(solInst.getCoordenadorReceptora().getIdentificador().getNumero())) {
					solInst.getCoordenadorReceptora().setId(solInstIds.getCoordenadorReceptora().getId());
					break;
				}
			}
			
			if (ValidatorUtil.isEmpty(solInst.getCoordenadorReceptora()))
				//30/06/22 - Forçando o pais expedidor para evitar erros de validação.
				solInst.getCoordenadorReceptora().getIdentificador().setPaisExpedidor(solInst.getCoordenadorReceptora().getIdentificador().getPaisExpedidor());
				processadorPessoaPre.cadastraPessoaFisicaPre(solInst.getCoordenadorReceptora());
		}
		
		ProgramaInstituicaoEnsino programaIes = daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId());
		
		CoordenadorPrograma coordenador = daoCoordenadorPrograma.findCoordenadorProgramaVigenteByProgramaIes(
				programaIes.getPrograma().getId(), programaIes.getInstituicaoEnsino().getId(), getUsuarioLogado().getId());
		
		solicitacao.getSolicitacao().getTipo().setId(TipoSolicitacao.PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES);
		solicitacao.getSolicitacao().setNumero(processadorSequencial.gerarProximoNumeroSequencial(solicitacao.getSolicitacao().getTipo()));
		solicitacao.getSolicitacao().setAno(CalendarUtil.getAnoAtual());
		solicitacao.getSolicitacao().setDataSolicitacao(new Date());
		solicitacao.getSolicitacao().setRelacionamento(coordenador.getRelacionamento());
		
		save(solicitacao.getSolicitacao());
		
		if (solicitacao.getSolicitacao().getDocumentos() == null)
			solicitacao.getSolicitacao().setDocumentos(new ArrayList<SolicitacaoDocumento>());
		
		List<SolicitacaoDocumento> sol = new ArrayList<>();
		sol.add(solicitacao.getDocumentoFirmado());
		sol.add(solicitacao.getDocumentoFormaCaptacao());
		sol.addAll(solicitacao.getSolicitacao().getDocumentos());
		
		processadorDocumento.cadastrar(solicitacao.getSolicitacao(), sol);
		
		solicitacao.getSolicitacao().setObservacao(solicitacao.getSolicitacao().getDescricao());
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.ENVIADA);
		
		save(solicitacao);
		
		processadorSolicitacaoInstituicaoMinterDinter.cadastrarSolicitacao(solicitacao);
	}
	
	private void valida(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException{
		
		if (solicitacao == null)
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG001.getMensagem());
		
		if (ValidatorUtil.isEmpty(solicitacao.getInstituicoes())
				|| ValidatorUtil.isEmpty(solicitacao.getTipo())
				|| ValidatorUtil.isEmpty(solicitacao.getCoordenadorPromotora())
				|| !ValidatorUtil.validaDate(solicitacao.getDataInicio()))
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG001.getMensagem());
		
		if (solicitacao.getSolicitacao() == null)
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG001.getMensagem());
		else if (ValidatorUtil.isEmpty(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino())
						|| ValidatorUtil.isEmpty(solicitacao.getSolicitacao().getDescricao()))
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG001.getMensagem());

		ProgramaInstituicaoEnsino programaIes = daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId());
		
		validaCoordenadorSolicitante(programaIes);
		
		validaMinterDinterJaSolicitados(solicitacao, programaIes);
		
		validaCompatibilidade(solicitacao, programaIes);
		
		validaCoordenadorPromotora(solicitacao, programaIes);
		
		validaDataInicio(solicitacao);
		
		validaCursoEConceito(solicitacao, programaIes);
		
		validaSolicitacoesEmAndamentoEProgramasVigentes(solicitacao, programaIes);
		
		validaDocumentos(solicitacao);
		
		validaDocumentosObrigatorios(solicitacao);
		
		processadorSolicitacaoInstituicaoMinterDinter.validaCadastroSolicitacao(solicitacao);
	}

	private void validaMinterDinterJaSolicitados(SolicitacaoProgramaMinterDinter solicitacao, ProgramaInstituicaoEnsino programaIes) throws NegocioException{
		
		if(solicitacao.getTipo().getId() == TipoMinterDinter.PCI_MESTRADO || solicitacao.getTipo().getId() == TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL) {
			List<Integer> tipos = new ArrayList<>();
			tipos.add(TipoMinterDinter.PCI_MESTRADO);
			tipos.add(TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL);
			validaSolicitacaoJaExistente(solicitacao, programaIes, tipos);
		}
		
		if(solicitacao.getTipo().getId() == TipoMinterDinter.PCI_DOUTORADO || solicitacao.getTipo().getId() == TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL) {
			List<Integer> tipos = new ArrayList<>();
			tipos.add(TipoMinterDinter.PCI_DOUTORADO);
			tipos.add(TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL);
			validaSolicitacaoJaExistente(solicitacao, programaIes, tipos);
		}
	}
	
	private void validaSolicitacaoJaExistente(SolicitacaoProgramaMinterDinter solicitacao, ProgramaInstituicaoEnsino programaIes, List<Integer> tipos) throws NegocioException{
			List<Integer> situacoes = new ArrayList<Integer>();
			situacoes.add(StatusSolicitacao.ENVIADA);
			situacoes.add(StatusSolicitacao.AUTORIZADA);
			situacoes.add(StatusSolicitacao.RETORNADA);
			situacoes.add(StatusSolicitacao.HOMOLOGADA);
			
			int notaConceitoPrograma = 0;
			String notaConceito = daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId());
			if(notaConceito.equals("A"))
				throw new NegocioException("O programa promotor deverá ter passado por pelo menos uma Avaliação de Permanência e recebido, no mínimo, nota 4 (quatro), para oferta de turma de mestrado, ou nota 5 (cinco), para oferta de turma de doutorado.");
			else
				notaConceitoPrograma = Integer.valueOf(notaConceito);
						
			List<SolicitacaoProgramaMinterDinter> sol = dao.findByProgramaInstituicaoEnsinoTipoMinterDinterNivel(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), tipos, situacoes, programaIes.getPrograma().getId());

			/**
			 * 28/04/23 - Redmine 51255 - Permitir q os ppg nota 6 e 7 possam solicitar outro PCI do mesmo tipo em período concomitante
			 * 
			 * */
			if(notaConceitoPrograma <= NOTA_MINIMA_SOLICITACAO_UNICA) {
					
				if(!periodoSolicitacaoPermitido(solicitacao, programaIes)) {
					throw new NegocioException(String.format("Não é possível fazer outra solicitação do tipo %s, pois o programa já possui um projeto do mesmo nível com conflito de datas.", new TipoMinterDinter(solicitacao.getTipo().getId()).getDescricao()));
				} 
				
			}
			/*if(notaConceitoPrograma <= NOTA_MINIMA_SOLICITACAO_UNICA && ValidatorUtil.isNotEmpty(sol)) {
				throw new NegocioException(
						String.format(MensagemNegocioSolicitacaoMinterDinter.MSG024.getMensagem(), new TipoMinterDinter(solicitacao.getTipo().getId()).getDescricao()));
			}*/
			if(sol.size() >= 2) {
				throw new NegocioException(
						String.format(MensagemNegocioSolicitacaoMinterDinter.MSG022.getMensagem(), new TipoMinterDinter(solicitacao.getTipo().getId()).getDescricao()));
			}
	}
	
	private boolean periodoSolicitacaoPermitido(SolicitacaoProgramaMinterDinter solicitacao, ProgramaInstituicaoEnsino programaIes) {
		List<ProgramaMinterDinter> listaProgramasMinterDinter = daoMinterDinter.findPropostasByProgramaIesSemVigencia(programaIes.getId());
		
		for(ProgramaMinterDinter programaMinterDinter: listaProgramasMinterDinter) {
			boolean existeDataFimPrograma = ValidatorUtil.isNotEmpty(programaMinterDinter.getFim());
			
			if(solicitacao.getTipo().getId() == programaMinterDinter.getTipoPrograma().getId()) {
				if(!existeDataFimPrograma || (existeDataFimPrograma && solicitacao.getDataInicio().before(programaMinterDinter.getFim()) && 
						solicitacao.getDataFim().after(programaMinterDinter.getInicio()))) {
					return false;
				}
			}
		}
		
		return true;
	}
	
	private void validaCoordenadorSolicitante(ProgramaInstituicaoEnsino programaIes) throws NegocioException {
		CoordenadorPrograma coordenador = daoCoordenadorPrograma.findCoordenadorProgramaVigenteByProgramaIes(
				programaIes.getPrograma().getId(), programaIes.getInstituicaoEnsino().getId(), getUsuarioLogado().getPessoaFisica().getId());
		
		if (ValidatorUtil.isEmpty(coordenador))
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG003.getMensagem());
	}

	@Override
	public void reEnviar(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException, DAOException, ArqException {

		validaReEnvio(solicitacao);

		for (SolicitacaoMinterDinterInstituicao solInst : solicitacao.getInstituicoes())
		    if(ValidatorUtil.isEmpty(solInst.getCoordenadorReceptora())) {
                processadorPessoaPre.cadastraPessoaFisicaPre(solInst.getCoordenadorReceptora());
            }


        getGenericDao().clearSession();
		save(solicitacao.getSolicitacao());
		
		if (solicitacao.getSolicitacao().getDocumentos() == null)
			solicitacao.getSolicitacao().setDocumentos(new ArrayList<SolicitacaoDocumento>());
		
		List<SolicitacaoDocumento> sol = new ArrayList<>();
		sol.add(solicitacao.getDocumentoFirmado());
		sol.add(solicitacao.getDocumentoFormaCaptacao());
		sol.addAll(solicitacao.getSolicitacao().getDocumentos());
		
		processadorDocumento.cadastrar(solicitacao.getSolicitacao(), sol);
		
		solicitacao.getSolicitacao().setObservacao(solicitacao.getSolicitacao().getDescricao());
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.ENVIADA);
		
		save(solicitacao);
		
		processadorSolicitacaoInstituicaoMinterDinter.cadastrarSolicitacao(solicitacao);
	}

	private void validaReEnvio(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException{
		
		if (solicitacao == null)
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG001.getMensagem());
		
		if (ValidatorUtil.isEmpty(solicitacao)
				|| ValidatorUtil.isEmpty(solicitacao.getInstituicoes())
				|| ValidatorUtil.isEmpty(solicitacao.getTipo())
				|| ValidatorUtil.isEmpty(solicitacao.getCoordenadorPromotora())
				|| !ValidatorUtil.validaDate(solicitacao.getDataInicio()))
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG001.getMensagem());
		
		if (solicitacao.getSolicitacao() == null)
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG001.getMensagem());
		else if (ValidatorUtil.isEmpty(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino())
						|| ValidatorUtil.isEmpty(solicitacao.getSolicitacao().getDescricao()))
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG001.getMensagem());

		ProgramaInstituicaoEnsino programaIes = daoProgramaIes.findByPrimaryKey(
				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId());
		
		validaCoordenadorSolicitante(programaIes);
		
		boolean isMinterDinter = solicitacao.getTipo().getId() == TipoMinterDinter.DINTER || solicitacao.getTipo().getId() == TipoMinterDinter.MINTER 
				|| solicitacao.getTipo().getId() == TipoMinterDinter.MINTER_INTERNACIONAL || solicitacao.getTipo().getId() == TipoMinterDinter.DINTER_INTERNACIONAL
				|| solicitacao.getTipo().getId() == TipoMinterDinter.MINTER_DINTER;

		if (!isMinterDinter) {
			validaCompatibilidade(solicitacao, programaIes);			
		}
		
		validaCoordenadorPromotora(solicitacao, programaIes);
		
		validaDataInicioReEnvio(solicitacao);
		
		if (!isMinterDinter) {
			validaCursoEConceito(solicitacao, programaIes);
		}
		
//		validaSolicitacoesEmAndamentoEProgramasVigentes(solicitacao, programaIes);
		
		validaDocumentos(solicitacao);
		
		validaSituacao(solicitacao,StatusSolicitacao.RETORNADA);
		
		SolicitacaoProgramaMinterDinter solicitacaoBD = dao.findByPrimaryKey(solicitacao.getId());
		if (!solicitacaoBD.getTipo().equals(solicitacao.getTipo()))
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG018.getMensagem());
		
	}
	
	@Override
	public void autorizar(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException, DAOException, ArqException {
		
		validaAposEnvio(solicitacao);
		validaDataInicioHomologacao(solicitacao);
		
		List<SolicitacaoDocumento> sol = new ArrayList<>();
		sol.add(solicitacao.getDocumentoFirmado());
		sol.add(solicitacao.getDocumentoFormaCaptacao());
		sol.addAll(solicitacao.getSolicitacao().getDocumentos());
		
		validaDocumentos(solicitacao);
		
		validaDocumentosObrigatorios(solicitacao);
		
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.AUTORIZADA);
		
		if (solicitacao.getSolicitacao().getDocumentos() == null)
			solicitacao.getSolicitacao().setDocumentos(new ArrayList<SolicitacaoDocumento>());
		
		processadorDocumento.cadastrar(solicitacao.getSolicitacao(), sol);
		
		notificarUsuario(solicitacao);
	}

	@Override
	public void retornar(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException, DAOException, ArqException {
		
		validaAposEnvioOuAutorizacao(solicitacao);
		
		List<SolicitacaoDocumento> sol = new ArrayList<>();
		sol.add(solicitacao.getDocumentoFirmado());
		sol.add(solicitacao.getDocumentoFormaCaptacao());
		sol.addAll(solicitacao.getSolicitacao().getDocumentos());
		
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.RETORNADA);
		
		if (solicitacao.getSolicitacao().getDocumentos() == null)
			solicitacao.getSolicitacao().setDocumentos(new ArrayList<SolicitacaoDocumento>());
		
		processadorDocumento.cadastrar(solicitacao.getSolicitacao(), sol);
		
		notificarUsuario(solicitacao);
	}

	@Override
	public void recusar(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException, DAOException, ArqException {
		
		validaAposEnvioOuAutorizacao(solicitacao);
		
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.RECUSADA);
		
		if (solicitacao.getSolicitacao().getDocumentos() == null)
			solicitacao.getSolicitacao().setDocumentos(new ArrayList<SolicitacaoDocumento>());
		
		List<SolicitacaoDocumento> sol = new ArrayList<>();
		sol.add(solicitacao.getDocumentoFirmado());
		sol.add(solicitacao.getDocumentoFormaCaptacao());
		sol.addAll(solicitacao.getSolicitacao().getDocumentos());
		
		processadorDocumento.cadastrar(solicitacao.getSolicitacao(), sol);
		
		notificarUsuario(solicitacao);
	}

	@Override
	public void homologar(SolicitacaoProgramaMinterDinter solicitacao)
			throws NegocioException, DAOException, ArqException, Exception {
		
		validaHomologacao(solicitacao);

		processadorMinterDinter.cadastroPorSolicitacao(carregaDadosProgramaMinterDinter(solicitacao));
		
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.HOMOLOGADA);
		
		if (solicitacao.getSolicitacao().getDocumentos() == null)
			solicitacao.getSolicitacao().setDocumentos(new ArrayList<SolicitacaoDocumento>());
		
		List<SolicitacaoDocumento> sol = new ArrayList<>();
		sol.add(solicitacao.getDocumentoFirmado());
		sol.add(solicitacao.getDocumentoFormaCaptacao());
		sol.addAll(solicitacao.getSolicitacao().getDocumentos());
		
		processadorDocumento.cadastrar(solicitacao.getSolicitacao(), sol);
		
		//processadorSolicitacaoInstituicaoMinterDinter.cadastrar(solicitacao, programaMinterDinter);
		
		notificarCoordenadorArea(solicitacao);
		notificarUsuario(solicitacao);

	}

	private ProgramaMinterDinter carregaDadosProgramaMinterDinter(SolicitacaoProgramaMinterDinter solicitacao) throws ArqException {
		/** Dados gerais do projeto */
		ProgramaMinterDinter programaMinterDinter = new ProgramaMinterDinter();
		programaMinterDinter.setProgramaIes(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino());
		programaMinterDinter.setCodigoProposta(solicitacao.getSolicitacao().getNumeroAno());
		programaMinterDinter.setInicio(solicitacao.getDataInicio());
		programaMinterDinter.setTipoPrograma(solicitacao.getTipo());
		
		/** Coordenador na promotora */
		programaMinterDinter.setCoordenadorAtual(new MinterDinterCoordenadorPromotor());
		programaMinterDinter.getCoordenadorAtual().setCoordenador(solicitacao.getCoordenadorPromotora());
		
		/** Detalhamento parcial do projeto */
		programaMinterDinter.setDetalhamento(new MinterDinterDetalhamento());
		if (ValidatorUtil.isNotEmpty(solicitacao.getQuantidadeVagas()))
			programaMinterDinter.getDetalhamento().setNumeroVagasPrevisto(new Integer(solicitacao.getQuantidadeVagas()).longValue());
		
		programaMinterDinter.getDetalhamento().setInicioPrevisto(solicitacao.getDataInicio());
		programaMinterDinter.getDetalhamento().setFimPrevisto(solicitacao.getDataFim());
		programaMinterDinter.getDetalhamento().setMunicipio(solicitacao.getMunicipio());
		
		/** Instituições receptoras e seus respectivos coordenadores */
		List<SolicitacaoMinterDinterInstituicao> instituicoes = getGenericDao().findByField(SolicitacaoMinterDinterInstituicao.class, "solicitacaoMinterDinter.id", solicitacao.getId());
		programaMinterDinter.setInstituicoes(new ArrayList<MinterDinterInstituicao>());
		
		 List<Long> idsPessoa = new ArrayList<Long>();
         for (SolicitacaoMinterDinterInstituicao solicitacaoMinterDinterInstituicao : instituicoes) {
             idsPessoa.add(solicitacaoMinterDinterInstituicao.getCoordenadorReceptora().getId());
         }
         Map<Long, CorreioEletronicoPre> mapaEmails = getDao(CorreioEletronicoPreDao.class).findMapaCorreioEletronicoByPessoa(idsPessoa);
         Map<Long, IdentificadorRegistradoPre> mapaIdentificadores = getDao(IdentificadorRegistradoPreDao.class).findUltimoIdentificadorByPessoas(idsPessoa);

         for (SolicitacaoMinterDinterInstituicao solicitacaoMinterDinterInstituicao : instituicoes) {
             solicitacaoMinterDinterInstituicao.getCoordenadorReceptora().setCorreioEletronico(mapaEmails.get(solicitacaoMinterDinterInstituicao.getCoordenadorReceptora().getId()));
             solicitacaoMinterDinterInstituicao.getCoordenadorReceptora().setIdentificador(mapaIdentificadores.get(solicitacaoMinterDinterInstituicao.getCoordenadorReceptora().getId()));
         }
		
		for (SolicitacaoMinterDinterInstituicao ies : instituicoes) {
			MinterDinterInstituicao iesR = new MinterDinterInstituicao();
			iesR.setInstituicao(ies.getInstituicao());
			iesR.setCoordenadorAtual(new MinterDinterCoordenadorReceptor());
			
			PessoaFisica coordenador = CorporativoConverter.parsePessoaFisica(ies.getCoordenadorReceptora());
			try {
				servicoPessoa.carregarPessoaFisicaPorIdentificadorTipo(coordenador.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(), 
						coordenador.getIdentificadorRegistrado().getTipoIdentificadorRegistrado(), coordenador);
			} catch (Exception e) {
				e.printStackTrace();
			}
			
			iesR.getCoordenadorAtual().setCoordenador(coordenador);
			iesR.getCoordenadorAtual().getCoordenador().setEnderecosFisicos(null);
			iesR.getCoordenadorAtual().getCoordenador().setTelefones(null);
			
			programaMinterDinter.getInstituicoes().add(iesR);
		}
		return programaMinterDinter;
	}

	private void validaHomologacao(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException {
		
		validaAposAutorizacao(solicitacao);

		SolicitacaoProgramaMinterDinter solicitacaoBD = dao.findByPrimaryKey(solicitacao.getId());
		
		ProgramaInstituicaoEnsino programaIes = daoProgramaIes.findByPrimaryKey(
				solicitacaoBD.getSolicitacao().getProgramaInstituicaoEnsino().getId());
		
		validaCompatibilidade(solicitacaoBD, programaIes);
		
		validaCoordenadorPromotora(solicitacaoBD, programaIes);
		
		validaCursoEConceito(solicitacaoBD, programaIes);
		
		validaSolicitacoesEmAndamentoEProgramasVigentes(solicitacaoBD, programaIes);
		
		validaDocumentos(solicitacao);
		
		List<Long> listaIds = new ArrayList<Long>();
		for (SolicitacaoMinterDinterInstituicao solInst : solicitacao.getInstituicoes())
			listaIds.add(solInst.getInstituicao().getId());
		
		if (daoMinterDinter.existePrograma(0, solicitacaoBD.getSolicitacao().getProgramaInstituicaoEnsino().getId(), listaIds, 
				Long.valueOf(solicitacaoBD.getTipo().getId()).intValue(), solicitacaoBD.getSolicitacao().getNumeroAno()))
			throw new NegocioException("O programa Minter/Dinter/Turma Fora de Sede já foi criado.");
	}
	
	private void validaAposEnvioOuAutorizacao(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException{
		if (ValidatorUtil.isEmpty(solicitacao)
				|| ValidatorUtil.isEmpty(solicitacao.getSolicitacao())
				|| ValidatorUtil.isEmpty(solicitacao.getSolicitacao().getObservacao()))
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG001.getMensagem());
		
		HistoricoSolicitacao situacaoAtual = daoHistoricoSolicitacao.findAtualBySolicitacao(solicitacao.getSolicitacao().getId());
		
		if (situacaoAtual.getStatus() == StatusSolicitacao.ENVIADA)
			validaAposEnvio(solicitacao);
		else if (situacaoAtual.getStatus() == StatusSolicitacao.AUTORIZADA)
			validaAposAutorizacao(solicitacao);
		else
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG021.getMensagem());
		
		validaDocumentos(solicitacao);
	}
	
	private void validaAposEnvio(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException {
		if (ValidatorUtil.isEmpty(solicitacao)
				|| ValidatorUtil.isEmpty(solicitacao.getSolicitacao())
				|| ValidatorUtil.isEmpty(solicitacao.getSolicitacao().getObservacao()))
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG001.getMensagem());
		
		validaSituacao(solicitacao,StatusSolicitacao.ENVIADA);
		
		validaProReitor(solicitacao);
	}

	private void validaAposAutorizacao(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException {
		if (ValidatorUtil.isEmpty(solicitacao)
				|| ValidatorUtil.isEmpty(solicitacao.getSolicitacao())
				|| ValidatorUtil.isEmpty(solicitacao.getSolicitacao().getObservacao()))
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG001.getMensagem());
		
		validaSituacao(solicitacao,StatusSolicitacao.AUTORIZADA);
		
		validaGestorDav();
	}
	
	private void validaGestorDav() throws NegocioException {

		if (!getUsuarioLogado().isUsuarioInGrupo(Grupo.GESTOR_DAV_CGI,Grupo.GESTOR_DAV_CGPA,
				Grupo.GESTOR_DAV_CGAA,Grupo.TECNICO_DAV_CAA,Grupo.TECNICO_DAV_CGI,Grupo.TECNICO_DAV_CGPA,Grupo.DIRETOR_AVALIACAO))
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG020.getMensagem());
	}
	
	private void validaProReitor(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException {
		ProReitor proReitor = daoProReitor.findByIes(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId());
		if (ValidatorUtil.isEmpty(proReitor) || !proReitor.getPessoaFisica().equals(getUsuarioLogado().getPessoaFisica()))
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG019.getMensagem());
	}
	
	private void validaSituacao(SolicitacaoProgramaMinterDinter solicitacao, int status) throws NegocioException {
		HistoricoSolicitacao situacaoAtual = daoHistoricoSolicitacao.findAtualBySolicitacao(solicitacao.getSolicitacao().getId());
		
		if (ValidatorUtil.isEmpty(situacaoAtual))
			throw new NegocioException("Não foi possível recuperar a situação atual da solicitação.");
		
		if (situacaoAtual.getStatus() != status)
			throw new NegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG016.getMensagem(),(new StatusSolicitacao(status)).getDescricao()));
	}
	
	private void validaDocumentos(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException {
		ListaMensagemNegocio listaErros = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(solicitacao.getSolicitacao().getDocumentos())) 
			return;
		
		for (SolicitacaoDocumento solDoc : solicitacao.getSolicitacao().getDocumentos()){
			
			try {
				if (solDoc.getId() == 0){
					if (solDoc.getArquivo() == null || solDoc.getArquivo().isEmpty())
						throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG012.getMensagem());
					else {
						if (solDoc.getArquivo().getTamanho() > ArquivoUtil.mbyteToByte(TAMANHO_MAXIMO_ANEXO_MB))
							listaErros.addErro(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG011.getMensagem(),TAMANHO_MAXIMO_ANEXO_MB));
						
						if (!EXTENSAO_VALIDAS.contains(solDoc.getArquivo().getExtensao()))
							listaErros.addErro(MensagemNegocioSolicitacaoMinterDinter.MSG010.getMensagem());
					}
				}
			} catch (Exception e) {
				throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG012.getMensagem(),e);
			}
			
		}
		
		if (!listaErros.isEmpty())
			throw new NegocioException(listaErros);
	}
	
	private void validaDocumentosObrigatorios(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException {
		ListaMensagemNegocio listaErros = new ListaMensagemNegocio();
		
		if (solicitacao.getTipo().getId() == TipoMinterDinter.PCI_DOUTORADO || solicitacao.getTipo().getId() == TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL
				|| solicitacao.getTipo().getId() == TipoMinterDinter.PCI_MESTRADO || solicitacao.getTipo().getId() == TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL) {
			if(ValidatorUtil.isEmpty(solicitacao.getDocumentoFirmado().getArquivo())) 
				listaErros.addErro("É necessário anexar o documento firmado entre instituição promotora e receptora.");
			
			if(ValidatorUtil.isEmpty(solicitacao.getDocumentoFormaCaptacao().getArquivo())) 
				listaErros.addErro("É necessário anexar o documento de indicação da forma de captação de recursos.");
		}
		
		if(!listaErros.isEmpty())
			throw new NegocioException(listaErros);
		
		if (solicitacao.getTipo().getId() == TipoMinterDinter.PCI_DOUTORADO || solicitacao.getTipo().getId() == TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL
				|| solicitacao.getTipo().getId() == TipoMinterDinter.PCI_MESTRADO || solicitacao.getTipo().getId() == TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL) {
			List<SolicitacaoDocumento> documentos= new ArrayList<>();
			documentos.add(solicitacao.getDocumentoFirmado());
			documentos.add(solicitacao.getDocumentoFormaCaptacao());
			
			for (SolicitacaoDocumento solDoc : documentos){	
				try {
					if (solDoc.getId() == 0){
						if (solDoc.getArquivo() == null || solDoc.getArquivo().isEmpty())
							throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG012.getMensagem());
						else {
							if (solDoc.getArquivo().getTamanho() > ArquivoUtil.mbyteToByte(TAMANHO_MAXIMO_ANEXO_MB))
								listaErros.addErro(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG011.getMensagem(),TAMANHO_MAXIMO_ANEXO_MB));
							
							if (!EXTENSAO_VALIDAS.contains(solDoc.getArquivo().getExtensao()))
								listaErros.addErro(MensagemNegocioSolicitacaoMinterDinter.MSG010.getMensagem());
						}
					}
				} catch (Exception e) {
					throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG012.getMensagem(),e);
				}
			}
		}
		
		if (!listaErros.isEmpty())
			throw new NegocioException(listaErros);
	}

	private void validaSolicitacoesEmAndamentoEProgramasVigentes(SolicitacaoProgramaMinterDinter solicitacao,
			ProgramaInstituicaoEnsino programaIes) throws NegocioException {
		
		int notaConceitoPrograma = 0;
		String notaConceito = daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId());
		
		if(notaConceito.equals("A"))
			throw new NegocioException("O programa promotor deverá ter passado por pelo menos uma Avaliação de Permanência e recebido, no mínimo, nota 4 (quatro), para oferta de turma de mestrado, ou nota 5 (cinco), para oferta de turma de doutorado.");
		else
			notaConceitoPrograma = Integer.valueOf(notaConceito);

		if(notaConceitoPrograma <= NOTA_MINIMA_SOLICITACAO_UNICA) {
			
			ProgramaMinterDinter minterDinter = daoMinterDinter.findByProgramaInstituicaoEnsinoTipoMinterDinter(
					programaIes.getId(), (new Long(solicitacao.getTipo().getId())).intValue());
			
			if (ValidatorUtil.isNotEmpty(minterDinter))
				throw new NegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG008.getMensagem(),solicitacao.getTipo().getDescricao()));
			
			List<SolicitacaoProgramaMinterDinter> solicitacoes = dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(
					programaIes.getId(), solicitacao.getTipo().getId(), Arrays.asList(StatusSolicitacao.ENVIADA,StatusSolicitacao.AUTORIZADA,StatusSolicitacao.RETORNADA));
			
			if (ValidatorUtil.isNotEmpty(solicitacoes)){
				for (SolicitacaoProgramaMinterDinter solDB : solicitacoes){
					if (!solDB.equals(solicitacao))
						throw new NegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG009.getMensagem(),solicitacao.getTipo().getDescricao()));
				}
			}
			
		} else {
			int minterDinter = daoMinterDinter.findProgramaMinterDinterAtivoByProgramaIes(programaIes.getId(), (new Long(solicitacao.getTipo().getId())).intValue());
			
			if (minterDinter == 2)
				throw new NegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG008.getMensagem(),solicitacao.getTipo().getDescricao()));
			
			List<SolicitacaoProgramaMinterDinter> solicitacoes = dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(
					programaIes.getId(), solicitacao.getTipo().getId(), Arrays.asList(StatusSolicitacao.ENVIADA,StatusSolicitacao.AUTORIZADA,StatusSolicitacao.RETORNADA));
			
			if (ValidatorUtil.isNotEmpty(solicitacoes)){
				if (solicitacoes.size() >= 2)
					throw new NegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG009.getMensagem(),solicitacao.getTipo().getDescricao()));
			}
		}
	}

	private void validaCursoEConceito(SolicitacaoProgramaMinterDinter solicitacao, ProgramaInstituicaoEnsino programaIes) throws NegocioException {
		
		GrauAcademico grau = findGrauByTipoEModalidade(solicitacao.getTipo().getId(), programaIes.getPrograma().getModalidade().getId());
		Map<GrauAcademico,Curso> cursos = daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId(), grau.getId());

		if (ValidatorUtil.isEmpty(cursos)){
			throw new NegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG007.getMensagem(),
					solicitacao.getTipo().getDescricao(),
					getDenominacaoGrausByTipo(solicitacao.getTipo()),
					ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO));
		} else {

			Set<Long> idsCursos = new HashSet<Long>();
			for(Curso curso : cursos.values()){
				idsCursos.add(curso.getId());
			}
			
			List<Curso> cursoConceitos = daoCurso.findConceitosByCursos(idsCursos);
			
			for(Curso curso : cursoConceitos){
				
				if(!curso.getCursoConceito().getOrigemConceito().trim().equals("AVALIACAO")) {
					throw new NegocioException("O programa promotor deverá ter passado por pelo menos uma Avaliação de Permanência e recebido, no mínimo, nota 4 (quatro), para oferta de turma de mestrado, ou nota 5 (cinco), para oferta de turma de doutorado.");
				}
				
				int notaConceito = Integer.valueOf(curso.getCursoConceito().getCsConceito());
			
				if(solicitacao.getTipo().getId() == TipoMinterDinter.PCI_MESTRADO || solicitacao.getTipo().getId() == TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL) {
					if(notaConceito < ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO) {
						throw new NegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG006.getMensagem(),
								solicitacao.getTipo().getDescricao(), getDenominacaoGrausByTipo(solicitacao.getTipo()), ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO));
					}
					
				} else if(solicitacao.getTipo().getId() == TipoMinterDinter.PCI_DOUTORADO || solicitacao.getTipo().getId() == TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL) {
					if(notaConceito < ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO_DOUTORADO) {
						throw new NegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG006.getMensagem(),
								solicitacao.getTipo().getDescricao(), getDenominacaoGrausByTipo(solicitacao.getTipo()), ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO_DOUTORADO));
					}
				}
			
				if (!cursos.keySet().contains(grau))
					throw new NegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG007.getMensagem(),
							solicitacao.getTipo().getDescricao(), getDenominacaoGrausByTipo(solicitacao.getTipo()), ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO));
			}
		}
	}

	private GrauAcademico findGrauByTipoEModalidade(long idTipoMinterDinter, long idModalidade) {
		
		if(idModalidade == ProgramaModalidade.ACADEMICO 
				&& (idTipoMinterDinter == TipoMinterDinter.PCI_MESTRADO 
					|| idTipoMinterDinter == TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL))
			return new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO);
		if(idModalidade == ProgramaModalidade.PROFISSIONAL 
				&& (idTipoMinterDinter == TipoMinterDinter.PCI_MESTRADO
					||	idTipoMinterDinter == TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL))
			return new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL);
		if(idModalidade == ProgramaModalidade.ACADEMICO
				&& (idTipoMinterDinter == TipoMinterDinter.PCI_DOUTORADO
					||	idTipoMinterDinter == TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL))
			return new GrauAcademico(GrauAcademico.DOUTORADO);
		if(idModalidade == ProgramaModalidade.PROFISSIONAL 
				&& (idTipoMinterDinter == TipoMinterDinter.PCI_DOUTORADO
					||	idTipoMinterDinter == TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL))
			return new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL);
		
		return null;
	}

	private void validaDataInicio(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException {
		Date dataInicio = CalendarUtil.descartarHoras(solicitacao.getDataInicio());
		Date dataSolicitacao = ValidatorUtil.isNotEmpty(solicitacao.getSolicitacao().getDataSolicitacao()) 
				? CalendarUtil.descartarHoras(solicitacao.getSolicitacao().getDataSolicitacao()) : CalendarUtil.descartarHoras(new Date());
		
		if (CalendarUtil.equals(dataInicio,dataSolicitacao)
				|| dataInicio.before(dataSolicitacao))
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG005.getMensagem());
	}

	private void validaDataInicioReEnvio(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException {
		Date dataInicio = CalendarUtil.descartarHoras(solicitacao.getDataInicio());
		Date dataSolicitacao = CalendarUtil.descartarHoras(new Date());
		
		if (CalendarUtil.equals(dataInicio,dataSolicitacao)
				|| dataInicio.before(dataSolicitacao))
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG017.getMensagem());
	}
	
	private void validaDataInicioHomologacao(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException {
		Date dataInicio = CalendarUtil.descartarHoras(solicitacao.getDataInicio());
		Date dataHomologacao = CalendarUtil.descartarHoras(new Date());
		
		if (CalendarUtil.equals(dataInicio,dataHomologacao)
				|| dataInicio.before(dataHomologacao))
			throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG025.getMensagem());
	}
	
	private void validaCoordenadorPromotora(SolicitacaoProgramaMinterDinter solicitacao,
			ProgramaInstituicaoEnsino programaIes) throws NegocioException {
		CoordenadorPrograma coordenador = daoCoordenadorPrograma.findCoordenadorVigenteByProgramaIes(
				programaIes.getPrograma().getId(), programaIes.getInstituicaoEnsino().getId());
		
		if (ValidatorUtil.isEmpty(coordenador))
			throw new NegocioException("O programa não possui coordenador vigente.");
		
		if (!coordenador.getPessoaFisica().equals(solicitacao.getCoordenadorPromotora())){
		
			Docente coordenadorPromotora = daoDocente.findPermanenteByPessoaProgramaInstituicaoEnsino(
					solicitacao.getCoordenadorPromotora().getId(),programaIes.getPrograma().getId(),
					programaIes.getInstituicaoEnsino().getId());
			
			if (ValidatorUtil.isEmpty(coordenadorPromotora))
				throw new NegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG004.getMensagem());
		}
	}

	private void validaCompatibilidade(SolicitacaoProgramaMinterDinter solicitacao, ProgramaInstituicaoEnsino programaIes) throws NegocioException {
		if (!getTiposByModalidade(programaIes.getPrograma().getModalidade()).contains(solicitacao.getTipo())){
			throw new NegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG002.getMensagem(),
				solicitacao.getTipo().getDescricao(),programaIes.getPrograma().getModalidade().getNome()));
		}
	}


	private void notificarCoordenadorArea(SolicitacaoProgramaMinterDinter solicitacao) {
		Date envio = null;
		String ciencia = CalendarUtil.getDataHoraMinutosSegundos(new Date());
		for( HistoricoSolicitacao historico : solicitacao.getSolicitacao().getHistoricoSolicitacao()){
			if(historico.getStatus() == StatusSolicitacao.ENVIADA)
				if(ValidatorUtil.isEmpty(envio))
					envio = historico.getDataCadastro();
				else if(historico.getDataCadastro().after(envio))
					envio = historico.getDataCadastro();
		}

		String envioData = CalendarUtil.getDataHoraMinutosSegundos(envio);

		String conteudo = "Prezado(a) Coordenador(a) de Área,<br><br>"+
							"Notificamos o registro de projeto de Minter/Dinter/Turma fora de Sede, com os seguintes dados:<br><br>"+
							"Número/Ano: "+ solicitacao.getSolicitacao().getNumero() +"/"+ solicitacao.getSolicitacao().getAno() +"<br>"+
							"Tipo de Projeto: "+ solicitacao.getTipo().getDescricao() +"<br>"+
							"Instituição de Ensino Promotora: "+ solicitacao.getSolicitacao().getIes().getNmPessoa() +"<br>"+
							"Programa: "+ solicitacao.getSolicitacao().getPrograma().getNome() +"<br>"+
							"Coordenador(a) do projeto na IES promotora: "+ solicitacao.getCoordenadorPromotora().getNmPessoa() +"<br>";
		for(SolicitacaoMinterDinterInstituicao ies : solicitacao.getInstituicoes())
			conteudo +="Instituição de Ensino Receptora: "+ ies.getInstituicao().getNmPessoa() +"<br>"+
						"Coordenador(a) do projeto na IES receptora: "+ies.getCoordenadorReceptora().getNome() +"<br>";

		if(ValidatorUtil.isNotEmpty(solicitacao.getQuantidadeVagas()))
			conteudo +="Oferta de vagas prevista: "+ solicitacao.getQuantidadeVagas() +"<br>";

			conteudo += "Data de início prevista: "+ CalendarUtil.formatDate(solicitacao.getDataInicio()) +"<br>";

		if(ValidatorUtil.isNotEmpty(solicitacao.getDataFim()))
			conteudo+="Data de fim prevista: "+ CalendarUtil.formatDate(solicitacao.getDataFim()) +"<br>";

		if(ValidatorUtil.isNotEmpty(solicitacao.getMunicipio()))
			conteudo+="Local de execução: "+ solicitacao.getMunicipio().getNmMunicipio() +"<br>";

			conteudo+="Data do envio: "+ envioData +"<br>"+
						"Data de ciência da DAV: "+ ciencia +"<br>";

		CorreioEletronico email = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getAreaConhecimento().getAreaAvaliacao().getCoordenador().getId());
		enviarEmail(email.getDsCorreioEletronico(), "Homologação de solicitação de projeto Minter/Dinter/Turma Fora de Sede", conteudo);
	}

	@Override
	protected void notificarUsuario(SolicitacaoProgramaMinterDinter s) throws NegocioException, DAOException, ArqException {
		
		SolicitacaoProgramaMinterDinter solicitacao = getGenericDao().findByPrimaryKey(s);
		solicitacao.setInstituicoes(getGenericDao().findByField(SolicitacaoMinterDinterInstituicao.class, "solicitacaoMinterDinter.id", solicitacao.getId()));
		solicitacao.getSolicitacao().setSituacao(s.getSolicitacao().getSituacao());

		String conteudo = 
			"Caro(a) <b>"+ solicitacao.getSolicitacao().getRelacionamento().getSubPapel().getTipoPapel().getDescricao() +"</b>,<br><br>" +
			"A solicitação de "+solicitacao.getTipo().getDescricao()+":" +"<br><br>" +
			"Número da Solicitação: <b>" + solicitacao.getSolicitacao().getNumero() +"/"+ solicitacao.getSolicitacao().getAno() +"</b><br>" +
			"Instituição de Ensino: <b>" + solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino().getNomeSigla() + "</b><br>"+
			"Programa: <b>" + solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getDescricao() + "</b><br>"+
			"Data da Solicitação: <b>"+ CalendarUtil.formatDate(solicitacao.getSolicitacao().getDataSolicitacao()) + "</b><br>" +
			"Instituição(ões) Receptora(s):<br> ";
			
			for (SolicitacaoMinterDinterInstituicao solInst : solicitacao.getInstituicoes())
				conteudo += "<b>"+ solInst.getInstituicao().getNmPessoa() +"</b><br>";
			
			conteudo += "Justificativa: <b>"+ solicitacao.getSolicitacao().getDescricao() +"</b><br><br>" +
			"Teve seu status alterado para <b>"+ solicitacao.getSolicitacao().getSituacao().getDescricaoStatus() +"</b> em " +
			"<b>"+CalendarUtil.formatDate(solicitacao.getSolicitacao().getSituacao().getDataCadastro())+"</b>.<br>" +
			"Em caso de dúvidas, consulte a Plataforma Sucupira." ;
		
		enviarEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(solicitacao.getSolicitacao().getRelacionamento().getSubPapel().getPessoa().getId())
				, "Solicitação de Minter/Dinter/Turma Fora de Sede", conteudo);
		
	}

	public void cancelar(SolicitacaoProgramaMinterDinter solicitacao) throws NegocioException, DAOException, ArqException {
		validaAposEnvioOuAutorizacao(solicitacao);
		
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.CANCELADA);
		
		if (solicitacao.getSolicitacao().getDocumentos() == null)
			solicitacao.getSolicitacao().setDocumentos(new ArrayList<SolicitacaoDocumento>());
		
		List<SolicitacaoDocumento> sol = new ArrayList<>();
		sol.add(solicitacao.getDocumentoFirmado());
		sol.add(solicitacao.getDocumentoFormaCaptacao());
		sol.addAll(solicitacao.getSolicitacao().getDocumentos());
		
		processadorDocumento.cadastrar(solicitacao.getSolicitacao(), sol);
		
		notificarUsuario(solicitacao);
	}
}
