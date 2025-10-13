package br.gov.capes.sucupira.pcn.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.apcn.service.GeappMensageiroService;
import br.gov.capes.sucupira.avaliacao.dominio.MudancaAreaProposta;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioModalidadeProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioModalidadePrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dao.SolicitacaoCancelamentoPropostaDao;
import br.gov.capes.sucupira.pcn.dao.VisibilidadeTipoSituacaoPropostaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocumento;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.SolicitacaoCancelamentoProposta;
import br.gov.capes.sucupira.pcn.dominio.StatusAdmissibilidade;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.dto.MensagemGeappDTO;
import br.gov.capes.sucupira.pcn.helper.PropostaProgramaHelper;
import br.gov.capes.sucupirabase.jsf.UsuarioLogadoService;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve a 
 * solicitação de proposta de programa/curso
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorPropostaPrograma extends ProcessadorSucupira{
	
	@Inject
	private PropostaProgramaDao dao;
	
	@Inject
	private ServicoPessoa servicoPessoa;
	
	/** Responsável pela inserção, remoção e recuperação de arquivos do banco de dados */
	@Inject
	private EnvioArquivoService service;
	
	@Inject
	private GeappMensageiroService geappMensageiroService;
	
	@EJB
	private ProcessadorDocumento processadorDocumento;
	
	@EJB
	private ProcessadorPropostaSituacao processadorSituacao;
	
	@EJB
	private ProcessadorPropostaDocente processadorPropostaDocente;
	
	/**
	 * Responsável por cadastrar uma proposta de programa
	 * 
	 * @param proposta
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrar(PropostaPrograma proposta) throws NegocioException, DAOException{
		proposta.setNumero(dao.getNextNumeroProposta());
		proposta.setAno(CalendarUtil.getAnoAtual());
	
		proposta.setDataCadastro(new Date());
		
		CalendarioModalidadePrograma calendarioModalidade = getDao(CalendarioModalidadeProgramaDao.class).getCalendarioVigentePropostaByModalidade(proposta.getModalidade().getId());
		
		if (ValidatorUtil.isEmpty(calendarioModalidade))
			throw new NegocioException("Não existe calendário vigente na modalidade selecionada para proposta.");
		
		proposta.setCalendario(calendarioModalidade.getCalendario());
		proposta.setSituacao(null);
		
		validate(proposta);
		
		if(ValidatorUtil.isEmpty(proposta.getPrograma())){
			proposta.setPrograma(null);
			proposta.setAreaAvaliacao(null);
			proposta.setAreaConhecimento(null);
		}else{
			proposta.setAreaAvaliacao(proposta.getPrograma().getAreaConhecimento().getAreaAvaliacao());
			proposta.setAreaConhecimento(proposta.getPrograma().getAreaConhecimento());
			proposta.setAreaAvaliacaoSubmissao(proposta.getPrograma().getAreaConhecimento().getAreaAvaliacao());
			proposta.setAreaConhecimentoSubmissao(proposta.getPrograma().getAreaConhecimento());
		}
		
		cadastraPessoa(proposta.getPessoa());
		
		// A modalidade é criada como presencial mas pode ser alterada no preenchimento
		proposta.setModalidadeEnsino(new ModalidadeEnsino(ModalidadeEnsino.MODALIDADE_PRESENCIAL));
		
		save(proposta);
		
		String nomeInstituicao = null;
		
		if(!ValidatorUtil.isEmpty(proposta.getPrograma())){
			
			List<ProgramaInstituicaoEnsino> pies = getDao(ProgramaInstituicaoEnsinoDao.class).findByPrograma(proposta.getPrograma().getId());
			
			for(ProgramaInstituicaoEnsino p: pies){
				PropostaInstituicaoEnsino propostaIes = new PropostaInstituicaoEnsino();
				propostaIes.setPrincipal(p.getPrincipal());
				propostaIes.setProposta(proposta);
				propostaIes.setInstituicao(p.getInstituicaoEnsino());
				save(propostaIes);
				
				if(p.getPrincipal()){
					nomeInstituicao = proposta.getIntituicaoEnsino().getInstituicao().getNmPessoa();
				}
			}
			
		}else{
			PropostaInstituicaoEnsino propostaIes = new PropostaInstituicaoEnsino();
			propostaIes.setPrincipal(true);
			propostaIes.setProposta(proposta);
			propostaIes.setInstituicao(proposta.getIntituicaoEnsino().getInstituicao());
			nomeInstituicao = propostaIes.getInstituicao().getNmPessoa();
			save(propostaIes);
		}
		
		PropostaSituacao situacao = new PropostaSituacao();
		situacao.setDescricao("Cadastro da Proposta de Programa");
		situacao.setDataCadastro(proposta.getDataCadastro());
		situacao.setProposta(proposta);
		situacao.setPessoa(proposta.getPessoa());
		situacao.setTipo(getGenericDao().findByPrimaryKey(TipoSituacaoProposta.class, TipoSituacaoProposta.EM_PREENCHIMENTO));
		save(situacao);
		
		getGenericDao().updateField(PropostaPrograma.class, proposta.getId(), "situacao.id", situacao.getId());
		
		proposta.setSituacao(situacao);
		
		if(ValidatorUtil.isNotEmpty(proposta.getPrograma()))
			processadorPropostaDocente.copiarDocentesPrograma(proposta, proposta.getPessoa().getCorreioEletronico().getDsCorreioEletronico());
		
		String conteudo = 
			"Prezado(a) Coordenador(a) de Proposta,<br><br>" +
			"Sua solicitação de proposta de programa, com as seguintes informações:<br><br>" +
			"Número/Ano: <b>" + proposta.getNumeroAno() + "</b><br>" +
			"Calendário: <b>" + proposta.getCalendario().getDenominacao() + "</b><br>" +
			"Instituição de Ensino: <b>" + nomeInstituicao + "</b><br>" +
			"Programa: <b>" + (ValidatorUtil.isEmpty(proposta.getPrograma()) ? proposta.getNomePrograma() : proposta.getPrograma().getNome()) + "</b><br>" +
			"Coordenador(a): <b>" + proposta.getPessoa().getNmPessoa() + "</b><br><br>" +
			"foi cadastrada com sucesso, no dia <b>" + StringUtil.formataData(proposta.getDataCadastro()) + "</b>, na qual " +
			"apresenta a situação atual de <b>EM PROCESSO DE PREENCHIMENTO</b>.";
		
		enviarEmail(proposta.getPessoa().getCorreioEletronico().getDsCorreioEletronico(), "Solicitação de Proposta de Programa", conteudo);
	}
	
	/**
	 * Responsável por realizar a validação de dados obrigatórios e regras de negócio
	 * 
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	private void validate(PropostaPrograma proposta) throws NegocioException, DAOException{
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio(); 

		String msg = "Não é possível realizar esta operação pois o calendário encontra-se encerrado.";
		
		if(ValidatorUtil.isNotEmpty(proposta.getSituacao())){
			proposta.setSituacaoAnterior(getDao(PropostaSituacaoDao.class).findSituacaoAnteriorPropostaPrograma(proposta.getId()));
			if(proposta.getSituacaoAnterior() != null && proposta.getSituacaoAnterior().getTipo().isEmDiligenciaTecnica())
				return;
		}
		
		erros.addAll(CalendarioPropostaHelper.validaPeriodoCalendarioSubmissaoProposta(proposta, msg));
		
//		if(ValidatorUtil.isNotEmpty(proposta.getPrograma()))
//			PropostaProgramaHelper.validaGrauAcademicoEConceitoPrograma(proposta.getPrograma().getId(), erros);

		if(erros != null && !erros.isEmpty()){
			throw new NegocioException(erros);
		}
	}
	
	
	/**
	 * Responsável por cadastrar a pessoa(coordenador) informada na proposta do programa
	 * 
	 * @param pessoa
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	private void cadastraPessoa(PessoaFisica pessoa) throws NegocioException, DAOException{
		if(ValidatorUtil.isEmpty(pessoa)){
			pessoa.setNmPessoa(pessoa.getNmPessoa().toUpperCase());
			pessoa.setTipoIdentificador(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado());
			pessoa.setDsIdentificadorRegistrado(pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
			
			if(pessoa.getPais().isPaisBrasil()){
				pessoa.getIdentificadorRegistrado().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
				if(ValidatorUtil.isEmpty(pessoa.getPaisExpedidor()))
					pessoa.setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
					
			}else{
				pessoa.getIdentificadorRegistrado().setPaisExpedidor(pessoa.getPais());
				if(ValidatorUtil.isEmpty(pessoa.getPaisExpedidor()))
					pessoa.setPaisExpedidor(pessoa.getPais());
			}
			pessoa.getIdentificadorRegistrado().setPessoa(pessoa);
			pessoa.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(pessoa.getTipoIdentificador());
			
			
			pessoa.setTpPessoa('F');
			
			if(pessoa.getId() == 0){
				pessoa.setNmPessoa(pessoa.getNmPessoa().toUpperCase());
			}else{
				pessoa = (PessoaFisica) servicoPessoa.recuperarPessoaServico(pessoa.getId());
				pessoa.setDsIdentificadorRegistrado(pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
				pessoa.setTipoIdentificador(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado());
			}
			
			if(pessoa.getIdentificadoresRegistrados() == null || pessoa.getIdentificadoresRegistrados().size() == 0){
				pessoa.setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
				pessoa.getIdentificadoresRegistrados().add(pessoa.getIdentificadorRegistrado());
			}
			
			if(pessoa.getEmails() == null)
				pessoa.setEmails(new ArrayList<CorreioEletronico>());
			
			if(pessoa.getCorreioEletronico().getId() == 0){
				pessoa.getCorreioEletronico().setPessoa(pessoa);
				pessoa.getCorreioEletronico().setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.CONTATO));
			}
			
			pessoa.getCorreioEletronico().setInPrincipalFinalidade('S');
			pessoa.getCorreioEletronico().setDhUltimaAlteracao(new Date());
			pessoa.getCorreioEletronico().setDsUsuarioUltimaAlteracao(pessoa.getDsIdentificadorRegistrado());
			
			if(pessoa.getEmails() == null)
				pessoa.setEmails(new ArrayList<CorreioEletronico>());
			
			pessoa.getEmails().remove(pessoa.getCorreioEletronico());
	
			for(CorreioEletronico e : pessoa.getEmails())
				e.setInPrincipalFinalidade('N');
			
			pessoa.getEmails().add(pessoa.getCorreioEletronico());
			
			pessoa.setDhUltimaAlteracao(new Date());
			pessoa.setDsUsuarioUltimaAlteracao(pessoa.getDsIdentificadorRegistrado());
			
			if (pessoa.getTelefone().getId() == 0) {
				pessoa.getTelefone().setCdPais("55");
				pessoa.getTelefone().setDsRamal("000");
				pessoa.getTelefone().setCsTipoFisico('F');
				pessoa.getTelefone().setInPrincipalFinalidade('S');
				pessoa.getTelefone().setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.CONTATO));
				pessoa.getTelefone().setDhUltimaAlteracao(new Date());
				pessoa.getTelefone().setDsUsuarioUltimaAlteracao(pessoa.getDsIdentificadorRegistrado());
			}
			
			if (pessoa.getTelefones() == null){
				pessoa.setTelefones(new ArrayList<Telefone>());
				pessoa.getTelefones().add(pessoa.getTelefone());
			}else if (!pessoa.getTelefones().contains(pessoa.getTelefone()))
				pessoa.getTelefones().add(pessoa.getTelefone());
			
			servicoPessoa.cadastrarPessoaFisica(pessoa, pessoa.getDsIdentificadorRegistrado());
		}

	}
	
	/**
	 * Responsável por atualizar os dados dos cursos
	 * 
	 * @param proposta
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void atualizarCursos(PropostaPrograma proposta) throws NegocioException, DAOException{
		for(PropostaCurso curso : proposta.getPropostasCurso()){
			if(!ValidatorUtil.isEmpty(curso.getTipoRegime())){
				if(!curso.getTipoRegime().isOutroNaoInformado())
					curso.setOutroTipoRegime(0);
			}else{
				curso.setTipoRegime(null);
			}
			
			update(curso);
			
			if(!ValidatorUtil.isEmpty(curso.getAreasCursoRemovidas())){
				for(PropostaAreaConcCurso areaCurso : curso.getAreasCursoRemovidas())
					if(areaCurso.getId() > 0)
						remove(areaCurso);
				curso.setAreasCursoRemovidas(new ArrayList<PropostaAreaConcCurso>());
			}
			
			for(PropostaAreaConcCurso area : curso.getAreasCurso()){
				area.setPropostaPrograma(proposta);
				area.setPropostaCurso(curso);
				saveOrUpdate(area);
			}
		}
	}
	
	/**
	 * Responsável por atualizar a situação da proposta
	 * 
	 * @param proposta
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void atualizarSituacao(PropostaPrograma proposta, long tipoSituacao) throws DAOException, NegocioException{
		if(proposta.getSituacao().getTipo().isEmPreenchimento() || proposta.getSituacao().getTipo().isEnviada())
			validate(proposta);
		
		PropostaSituacao situacaoAtual = getDao(PropostaSituacaoDao.class).findSituacaoAtualPropostaPrograma(proposta.getId());
		if (situacaoAtual.getTipo().getId() == tipoSituacao)
			throw new NegocioException("O processo requisitado já foi executado e a proposta já se encontra na situação '"+
					situacaoAtual.getTipo().getNome()+"'.");
		
		PropostaSituacao situacaoAnterior = proposta.getSituacao();
		
		PropostaSituacao situacao = new PropostaSituacao();
		situacao.setDescricao(proposta.getJustificativa());
		situacao.setDataCadastro(new Date());
		situacao.setProposta(proposta);
		situacao.setTipo(getGenericDao().findByPrimaryKey(TipoSituacaoProposta.class, tipoSituacao));
		
		if (situacaoAnterior.getTipo().getId() == TipoSituacaoProposta.EM_DILIGENCIA_TECNICA 
				|| situacaoAnterior.getTipo().getId() == TipoSituacaoProposta.EM_PREENCHIMENTO
				|| situacaoAnterior.getTipo().getId() == TipoSituacaoProposta.RETORNADA_PRO_REITORIA
				|| situacao.getTipo().isSolicitadoReconsideracao()
				|| situacao.getTipo().isPrazoRespostaDiligenciaTecnicaExpirado())
			situacao.setPessoa(proposta.getPessoa());
		else{
			if(getUsuarioLogado() != null)
				situacao.setPessoa(getUsuarioLogado().getPessoaFisica());
			else if (getUsuarioPublico() != null)
				situacao.setPessoa(getUsuarioPublico().getPessoaFisica());
			else if (BeanUtil.getBean(UsuarioLogadoService.class).getUsuarioSucupira()!=null)
				situacao.setPessoa(BeanUtil.getBean(UsuarioLogadoService.class).getUsuarioSucupira().getPessoaFisica());
				
		}
		save(situacao);
		
		if(proposta.getArquivoAnalise() != null){
			try {
				long idArquivo = service.inserirArquivo(proposta.getArquivoAnalise(), getUsuarioLogado().getPessoaFisica().getId(), 
						getUsuarioLogado().getPessoaFisica().getNmPessoa(), TipoDocumento.ANALISE_TECNICA_CURSOS_NOVOS);
				PropostaDocumento propDoc = new PropostaDocumento();
				propDoc.setIdDocumento(idArquivo);
				propDoc.setProposta(proposta);
				save(propDoc);
			} catch (ArqException e) {
				e.printStackTrace();
			}
		}
		
		dao.updateField(PropostaPrograma.class, proposta.getId(), "situacao.id", situacao.getId());
		
		proposta.setSituacao(situacao);
		proposta.setSituacaoAnterior(situacaoAnterior);
		
		PropostaPrograma propPrograma = getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(proposta.getId());
		TipoSituacaoProposta visibilidadeSituacao = getDao(VisibilidadeTipoSituacaoPropostaDao.class).findTipoSituacaoByCalendarioTipoSituacao(propPrograma.getCalendario().getId(), tipoSituacao);
		if(situacao.getTipo().isSituacaoVisivelProReitor() && situacao.getTipo().isPrazoRespostaDiligenciaTecnicaExpirado() && !situacao.getTipo().isResultadoPublicado()) {
			String conteudo = 
					"Número/Ano: <b>" + propPrograma.getNumeroAno() + "</b><br>" +
					"Instituição de Ensino: <b>" + propPrograma.getIntituicaoEnsino().getInstituicao().getNomeSigla() + "</b><br>" +
					"Programa: <b>" + propPrograma.getDescricaoPrograma() + "</b><br>" +
					"Área Básica: <b>" + propPrograma.getAreaConhecimento().getNome() + "</b><br>" +
					"Área de Avaliação: <b>" + propPrograma.getAreaAvaliacao().getNome() + "</b><br>" +
					"Coordenador(a): <b>" + propPrograma.getPessoa().getNmPessoa() + "</b><br>" +
					"Data do envio: <b>" + StringUtil.formataData(proposta.getSituacao().getDataCadastro()) + "</b><br>" +
					"Situação: Houve atualização da situação da proposta para <b>Prazo de Resposta da Diligência Técnica Expirado.</b><br><br>";					
			
			List<String> identificadoresDestinatarios = new ArrayList<>();
			
			StringBuilder sb = new StringBuilder();
		
			ProReitor pro = getDao(ProReitorDao.class).findByIes(proposta.getIntituicaoEnsino().getInstituicao().getId());
			identificadoresDestinatarios.add(pro.getPessoa().getDsIdentificadorRegistrado());
			
			
			String textoExpirado = "Acesse os dados da proposta na página inicial da Plataforma Sucupira, em 'APCN', aba 'Minhas Propostas'." +
					" Caso tenha esquecido a senha, clique no link 'Esqueceu a senha? > Clique aqui para recuperá-la.'.<br>" +
					" Para visualizar o parecer técnico, acesse o ícone 'Visualizar', e em seguida, o campo 'Histórico da Proposta'.<br>";
			
			conteudo += textoExpirado;
			sb.append("Prezado(a) Pró-Reitor(a), <br><br>" +
					"Sua solicitação de proposta de cursos novos, com os seguintes dados:<br><br>");
			sb.append(conteudo);
			enviarEmailProReitor(pro, sb.toString());
				
		}
		if (visibilidadeSituacao.isVisivel() && !situacao.getTipo().isEmDiligencia() && !situacao.getTipo().isResultadoPublicado() && !situacao.getTipo().isPrazoRespostaDiligenciaTecnicaExpirado()) {
			
			String intro = "Prezado(a) Coordenador(a) de Proposta,<br><br>" +
					"Sua solicitação de proposta de curso novo, com os seguintes dados:<br><br>";
			String conteudo = 
					"Número/Ano: <b>" + propPrograma.getNumeroAno() + "</b><br>" +
					"Instituição de Ensino: <b>" + propPrograma.getIntituicaoEnsino().getInstituicao().getNomeSigla() + "</b><br>" +
					"Programa: <b>" + propPrograma.getDescricaoPrograma() + "</b><br>" +
					"Área Básica: <b>" + propPrograma.getAreaConhecimento().getNome() + "</b><br>" +
					"Área de Avaliação: <b>" + propPrograma.getAreaAvaliacao().getNome() + "</b><br>" +
					"Coordenador(a): <b>" + propPrograma.getPessoa().getNmPessoa() + "</b><br>" +
					"Data do envio: <b>" + StringUtil.formataData(proposta.getSituacao().getDataCadastro()) + "</b><br>" +
					"Situação: <b>" + proposta.getSituacao().getTipo().getNome() + "</b><br><br>"+
					"sofreu atualização na situação, no dia <b>" + StringUtil.formataData(situacao.getDhUltimaAlteracao()) + "</b>, "+
					"passando de <b>"+situacaoAnterior.getTipo().getNome().toUpperCase()+"</b> para <b>"+situacao.getTipo().getNome().toUpperCase()+"</b>. Consulte a Plataforma Sucupira para maiores informações.<br><br>";
			
			List<String> identificadoresDestinatarios = new ArrayList<>();
			
			if (situacao.getTipo().isEmDiligenciaTecnica()){
				
				StringBuilder sb = new StringBuilder();
				sb.append("Prezado(a) Pró-Reitor(a), <br><br>" +
						"Uma proposta de curso novo vinculada à sua instituição de ensino, com os seguintes dados:<br><br>");
				sb.append(conteudo);
				sb.append("Propostas enviadas à pró-reitoria após diligência técnica podem ser homologadas mesmo fora do período de solicitação de propostas de cursos novos.");
			
				ProReitor pro = getDao(ProReitorDao.class).findByIes(proposta.getIntituicaoEnsino().getInstituicao().getId());
				enviarEmailProReitor(pro, sb.toString());
				identificadoresDestinatarios.add(pro.getPessoa().getDsIdentificadorRegistrado());
				
				int numDiasDiligencia = ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RESPOSTA_DILIGENCIA_TECNICA_APCN);
				String textoDiligencia = "Acesse a página inicial da Plataforma Sucupira, e na aba 'Solicitações', o link 'Minhas Propostas'." +
						" Caso tenha esquecido a senha, clique no link 'Esqueceu a senha? Clique aqui para recuperá-la.'.<br>" +
						" Para visualizar o parecer técnico, acesse o ícone 'Visualizar', e em seguida, o campo 'Histórico da Proposta'.<br>" +
						" O prazo para envio dos documentos solicitados por meio da diligência técnica é de <b>"+numDiasDiligencia+" dia(s) útil(eis)</b>."; 
				
				conteudo += textoDiligencia;
				
			}
			
			if (situacao.getTipo().isSituacaoVisivelProReitor()){
				StringBuilder sb = new StringBuilder();
				sb.append("Prezado(a) Pró-Reitor(a), <br><br>" +
						"Uma proposta de curso novo vinculada à sua instituição de ensino, com os seguintes dados:<br><br>");
				sb.append(conteudo);
				
				if(situacao.getTipo().isSolicitadoReconsideracao()){
					sb.append("<b>Tal situação depende da sua homologação para dar continuidade ao fluxo de avaliação da proposta.<br>");
					sb.append("Para realizar a homologação, acesse: Plataforma Sucupira >> Avaliação >> Reconsideração de Cursos Novos >> Homologar.</b>");
				}
				
				ProReitor pro = getDao(ProReitorDao.class).findByIes(proposta.getIntituicaoEnsino().getInstituicao().getId());
				enviarEmailProReitor(pro, sb.toString());
				identificadoresDestinatarios.add(pro.getPessoa().getDsIdentificadorRegistrado());
			}
			
			if(propPrograma.getPessoa() != null) {
				enviarEmail(getDao(CorreioEletronicoDao.class).
					findEmailPrincipal(propPrograma.getPessoa().getId()), 
					"Solicitação de Proposta de Cursos Novos", intro + conteudo);
				identificadoresDestinatarios.add(propPrograma.getPessoa().getDsIdentificadorRegistrado());
			}
			
			if (ParametroHelper.getInstance().getParametro(ParametrosGerais.GEAPP_USAR_PUSH).equals("true")) {
				if (ValidatorUtil.isNotEmpty(identificadoresDestinatarios)) {
					String msg = "A proposta " + propPrograma.getNumeroAno() + " mudou de situação.";
					enviarNotificacaoApp("Mudança de situação", msg, identificadoresDestinatarios);
				}
			}
			
		}
	}
	
	public void atualizarSituacao(Map<PropostaPrograma, Long> mapTpSituacao) throws DAOException, NegocioException {
		for(PropostaPrograma p : mapTpSituacao.keySet()) {
			atualizarSituacao(p, mapTpSituacao.get(p));
		}
	}
	
	private void enviarNotificacaoApp(String titulo, String msg, List<String> identificadores) throws NegocioException {
		
		MensagemGeappDTO dto = new MensagemGeappDTO();
		
		dto.setDsMensagem(msg);
		dto.setDsTitulo(titulo);
		dto.setIdentificadores(identificadores);
		
		geappMensageiroService.enviarMensagem(dto);
		
	}
	
	public void recusarProposta(PropostaPrograma proposta) throws NegocioException, DAOException{
		
		validatePreenchimentoCamposHomologarProposta(proposta);
		validaCalendario(proposta);
		
		atualizarSituacao(proposta, TipoSituacaoProposta.RECUSADA_PRO_REITORIA);
		
	}
	
	public void retornarProposta(PropostaPrograma proposta) throws NegocioException, DAOException{
		
		validatePreenchimentoCamposHomologarProposta(proposta);
		validaCalendario(proposta);
		
		atualizarSituacao(proposta, TipoSituacaoProposta.RETORNADA_PRO_REITORIA);
		
	}
	
	public void homologarProposta(PropostaPrograma proposta) throws NegocioException, DAOException{
		
		validatePreenchimentoCamposHomologarProposta(proposta);
		validaCalendario(proposta);
		
		atualizarSituacao(proposta, TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR);
		
	}
	
	private void validaCalendario(PropostaPrograma proposta) throws DAOException, NegocioException{
		String msg = "Não é possível acessar a solicitação, pois o prazo de envio para a " +
					"proposta de cursos novos foi encerrada.";
		
		proposta.setSituacaoAnterior(getDao(PropostaSituacaoDao.class).findSituacaoAnteriorPropostaPrograma(proposta.getId()));
		if(proposta.getSituacaoAnterior().getTipo().isEmDiligenciaTecnica())
			return;
		
		ListaMensagemNegocio erros = CalendarioPropostaHelper.
				validaPeriodoCalendarioSubmissaoProposta(proposta, msg);
		
		if(erros != null && !erros.isEmpty()){
			throw new NegocioException(erros.getMensagens().toArray(new String[1])[0]);
		}
		
		return;
	}
	
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	public void validatePreenchimentoCamposHomologarProposta(PropostaPrograma proposta) throws NegocioException{
		ListaMensagens lista = new ListaMensagens();
		
		if(ValidatorUtil.isEmpty(proposta))
			throw new NegocioException("É necessário informar uma proposta.");
		
		ValidatorUtil.validateRequired(proposta.getJustificativa(), "Justificativa", lista);
		
		if(!ValidatorUtil.isEmpty(proposta.getJustificativa()))
			ValidatorUtil.validateMaxCaracteres(proposta.getJustificativa(), 4000, "Justificativa", lista);
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	
	private void enviarEmailProReitor(ProReitor pro, String mensagem) throws DAOException{
		String emailPro = null;
		if (pro != null)
			emailPro = getDao(CorreioEletronicoDao.class).findEmailPrincipal(pro.getPessoa().getId());
		
		if (ValidatorUtil.isNotEmpty(emailPro))
			enviarEmail(emailPro,"Solicitação de Proposta de Cursos Novos", mensagem);
	}
	
	/**
	 * Responsável por recusar uma mudança de área pelo coordenador da área de origem
	 * 
	 * @param proposta
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void recusarMudancaAreaProposta(PropostaPrograma proposta) throws DAOException, NegocioException{
		PropostaSituacao situacaoAnterior = getDao(PropostaSituacaoDao.class).findSituacaoAnteriorPropostaPrograma(proposta.getId());
		
		PropostaSituacao situacaoAtual = proposta.getSituacao();
		
		proposta.setSituacao(situacaoAnterior);
		
		update(proposta);
		remove(situacaoAtual);
	}
	
	/**
	 * Responsável por atualizar a área de conhecimento e avaliação de uma proposta
	 * 
	 * @param proposta
	 * @param area
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void executarMudancaAreaProposta(PropostaPrograma proposta, MudancaAreaProposta solicitacao) throws DAOException, NegocioException{
		proposta.setAreaConhecimento(solicitacao.getAreaDestino());
		proposta.setAreaAvaliacao(solicitacao.getAreaDestino().getAreaAvaliacao());
		
		update(proposta);
		
		atualizarSituacao(proposta, TipoSituacaoProposta.ANALISADA_MUDANCA_AREA_AVALIACAO);
	}
	
	/**
	 * Método que envia a proposta para a situação de 'Solicitado Cancelamento', passando para a DAV a responsabilidade de homologar o cancelamento.
	 * @param proposta
	 * @param anexo
	 * @param justificativa
	 * @throws Exception
	 */
	public void solicitarCancelamentoPropostaPrograma(PropostaPrograma proposta, Arquivo documento, String justificativa, PessoaFisica pessoa) throws NegocioException, Exception{
		PropostaPrograma prop = getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(proposta.getId());
		prop.setDocumentos(getGenericDao().findByField(PropostaDocumento.class, "proposta.id", proposta.getId()));
		validateSolicitacaoCancelamentoPropostaPrograma(prop);
		
		PropostaSituacao situacaoAnterior = getDao(PropostaSituacaoDao.class).findSituacaoAtualPropostaPrograma(prop.getId());
		
		if(documento != null)
			processadorDocumento.cadastrar(prop, documento, TipoDocumento.ARQUIVO_ANEXO_SOLICITACAO);
		
		//processadorSituacao.salvaAtribuiNovaSituacaoProposta(justificativa, new TipoSituacaoProposta(TipoSituacaoProposta.PROPOSTA_SOLICITADA_CANCELAMENTO), pessoa, prop);
		
		prop.setSituacao(getDao(PropostaSituacaoDao.class).findSituacaoAtualPropostaPrograma(prop.getId()));
		
		String introCoordenador = "Prezado(a) Coordenador(a) de Proposta,<br><br>" +
				"Sua solicitação de proposta de curso novo, com os seguintes dados:<br><br>";
		
		String introProReitor = "Prezado(a) Pró-Reitor(a), <br><br>" +
				"Uma proposta de curso novo vinculada à sua instituição de ensino, com os seguintes dados:<br><br>";
		
		String conteudo = 
				"Número/Ano: <b>" + prop.getNumeroAno() + "</b><br>" +
				"Instituição de Ensino: <b>" + prop.getIntituicaoEnsino().getInstituicao().getNomeSigla() + "</b><br>" +
				"Programa: <b>" + prop.getDescricaoPrograma() + "</b><br>" +
				"Área Básica: <b>" + prop.getAreaConhecimento().getNome() + "</b><br>" +
				"Área de Avaliação: <b>" + prop.getAreaAvaliacao().getNome() + "</b><br>" +
				"Coordenador(a): <b>" + prop.getPessoa().getNmPessoa() + "</b><br>" +
				"Data do envio: <b>" + StringUtil.formataData(prop.getSituacao().getDataCadastro()) + "</b><br>" +
				"Situação: <b>" + prop.getSituacao().getTipo().getNome() + "</b><br><br>"+
				"sofreu atualização na situação, no dia <b>" + StringUtil.formataData(prop.getSituacao().getDhUltimaAlteracao()) + "</b>, "+
				"passando de <b>"+situacaoAnterior.getTipo().getNome().toUpperCase()+"</b> para <b>"+prop.getSituacao().getTipo().getNome().toUpperCase()+"</b>. Consulte a Plataforma Sucupira para maiores informações.<br><br>";
		
		if(prop.getPessoa() != null)
			enviarEmail(getDao(CorreioEletronicoDao.class).
				findEmailPrincipal(prop.getPessoa().getId()), 
				"Solicitação de Proposta de Cursos Novos", introCoordenador + conteudo);
		
		ProReitor pro = getDao(ProReitorDao.class).findByIes(proposta.getIntituicaoEnsino().getInstituicao().getId());
		enviarEmailProReitor(pro, introProReitor + conteudo);
	}
	
	/**
	 * Método que realiza a validação da solicitação de cancelamento de proposta de programa.
	 * @param proposta
	 * @throws NegocioException
	 */
	private void validateSolicitacaoCancelamentoPropostaPrograma(PropostaPrograma proposta) throws NegocioException{
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		PropostaSituacao sitAtual = getGenericDao().findByPrimaryKey(proposta).getSituacao();
		
//		if(sitAtual.getTipo().isPropostaSolicitadaCancelamento())
//			erros.addErro("A proposta "+proposta.getNumeroAno()+" já foi solicitada cancelamento.");

		if(!erros.isEmpty())
			throw new NegocioException(erros);
		
		if (sitAtual.getTipo().isEmPreenchimento() || sitAtual.getTipo().isEnviada() || sitAtual.getTipo().isPropostaRecomendada()){
			erros.addErro("Só é possível solicitar o cancelamento de propostas que tenham sido homologadas pela Pró-Reitoria.");
		}else if (!PropostaProgramaHelper.isSituacaoPermitidaCancelamento(sitAtual.getTipo().getId())){
			erros.addErro("Não é possível solicitar o cancelamento da proposta de programa na situação " + sitAtual.getTipo().getNome());
		}
		
		if(!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	private void validateCancelarPropostaPrograma(PropostaPrograma proposta) throws NegocioException{
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		PropostaPrograma prop = getGenericDao().findByPrimaryKey(proposta);
		PropostaSituacao sitAtual = getGenericDao().findByPrimaryKey(proposta).getSituacao();
		if (sitAtual.getTipo().isPropostaCancelada())
			erros.addErro("A proposta "+prop.getNumeroAno()+" já foi cancelada.");
		else if (sitAtual.getTipo().isEmPreenchimento() 
				|| sitAtual.getTipo().isEnviada()){
			erros.addErro("Propostas nas situações anteriores a " +
					"fase de Análise Técnica ("+TipoSituacaoProposta.EM_PREENCHIMENTO_DESC+" e "
							+TipoSituacaoProposta.ENVIADA_DESC+") não poderão ser canceladas.");
		}else if (!PropostaProgramaHelper.isSituacaoPermitidaCancelamento(sitAtual.getTipo().getId())){
			erros.addErro("Não é possível realizar o cancelamento da proposta de programa na situação " + sitAtual.getTipo().getNome());
		}
		
		if (ValidatorUtil.isEmpty(proposta.getJustificativa()))
			erros.addErro("A justificativa é necessária para o cancelamento da proposta.", "Justificativa");
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	public void validateAnexo(Arquivo anexo) throws NegocioException{
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if (ValidatorUtil.isEmpty(anexo)) {
			erros.addErro("Arquivo anexo não foi encontrado.", "Anexo");
			throw new NegocioException(erros);
		}
	}
	
	public void cancelarPropostaPrograma(SolicitacaoCancelamentoProposta sol, Arquivo anexo) throws NegocioException, Exception{
		validateCancelarPropostaPrograma(sol.getPropostaPrograma());
		operacaoCancelamentoProposta(sol.getPropostaPrograma(), anexo);
	}

	public void cancelarPropostaPrograma(PropostaPrograma proposta, Arquivo anexo) throws Exception {
		validateCancelarPropostaPrograma(proposta);
		validateAnexo(anexo);
		
		if(getDao(SolicitacaoCancelamentoPropostaDao.class).existeSolicitacaoCancelamentoByProposta(proposta.getId()))
			throw new NegocioException("Não é possível realizar o cancelamento da proposta "+proposta.getNumeroAno()+", pois existe uma solicitação de cancelamento pendente de homologação.");	
		
		operacaoCancelamentoProposta(proposta, anexo);
		
		String conteudoEmail = montaConteudoEmail(proposta.getNumeroAno(), proposta.getIntituicaoEnsino().getInstituicao().getNomeSigla(),
				proposta.getPrograma().getDescricao(), new Date(), getUsuarioLogado().getPessoaFisica(),
				proposta.getJustificativa());

		enviarEmail("cavp@capes.gov.br", "Cancelamento da Proposta "+proposta.getNumeroAno(), conteudoEmail);
	}
	
	public static String montaConteudoEmail(String numeroAno, String nomeSigla, String descricao, Date dataSolicitacao, PessoaFisica pessoaFisica, String justificativa){
		StringBuilder conteudoEmail = new StringBuilder();

		conteudoEmail.append("Caro Coordenador de Avaliação da Pós-Graduação;<br> <br>");

		conteudoEmail.append("Foi solicitado o cancelamento da seguinte proposta de curso:<br>");
		conteudoEmail.append("Número da proposta: "+ numeroAno +"<br>");
		conteudoEmail.append("Instituição de Ensino: "+ nomeSigla +"<br>");
		conteudoEmail.append("Programa: "+ descricao +  " <br>");
		conteudoEmail.append("Data/hora da solicitação: " + dataSolicitacao.toString() +"<br>");
		conteudoEmail.append("Solicitante: "+ pessoaFisica.getNmPessoa() +" <br>");
		conteudoEmail.append("Justificativa: "+ justificativa +"<br>");



		return conteudoEmail.toString();
	}
	
	private void operacaoCancelamentoProposta(PropostaPrograma proposta, Arquivo anexo) throws NegocioException, Exception{
		if(ValidatorUtil.isNotEmpty(anexo))
			processadorDocumento.cadastrar(proposta, anexo, TipoDocumento.CANCELAMENTO_PROPOSTA_APCN);
		atualizarSituacao(proposta, TipoSituacaoProposta.PROPOSTA_CANCELADA);
	}
	
	public void admitirProposta(List<PropostaPrograma> propostas, String justificativa, Long statusAdmissibilidade) throws NegocioException, DAOException{
		
		validaAdmissibilidade(propostas, justificativa, statusAdmissibilidade);
		
		salvaStatusAdmissibilidadeProposta(propostas, justificativa, statusAdmissibilidade);
		
		processadorSituacao.salvaAtribuiNovaSituacaoProposta(justificativa, 
				new TipoSituacaoProposta(TipoSituacaoProposta.EM_ANALISE_MERITO,TipoSituacaoProposta.EM_ANALISE_MERITO_DESC), 
				getUsuarioLogado().getPessoaFisica(), propostas);
	}

	private void salvaStatusAdmissibilidadeProposta(List<PropostaPrograma> propostas, String justificativa, Long statusAdmissibilidade) throws DAOException, NegocioException {
		if (ValidatorUtil.isEmpty(statusAdmissibilidade))
			throw new NegocioException("Não foi informado o status da admissibilidade.");
		
		Map<PropostaPrograma, StatusAdmissibilidade> mapaStatusAdmissibilidadeProposta = new HashMap<>();
		
		for (PropostaPrograma proposta : propostas) {
			StatusAdmissibilidade status = new StatusAdmissibilidade();
			status.setPropostaPrograma(proposta);
			status.setStatusAdmissibilidade(statusAdmissibilidade);
			status.setJustificativa(justificativa);
			
			mapaStatusAdmissibilidadeProposta.put(proposta, status);
		}
		
		save(mapaStatusAdmissibilidadeProposta.values());
	}
	
	private void validaAdmissibilidade(List<PropostaPrograma> propostas, String justificativa, Long statusAdmissibilidade) throws NegocioException{
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if (ValidatorUtil.isNotEmpty(propostas)){
			
			if (statusAdmissibilidade == StatusAdmissibilidade.NAO_ATENDE && ValidatorUtil.isEmpty(justificativa))
				erros.addErro("O campo de justificativa não foi preenchido.");
			
			Map<PropostaPrograma, PropostaSituacao> sitsAtual = getDao(PropostaSituacaoDao.class).findSituacaoAtualByPropostas(SucupiraUtil.getIdsObjetos(propostas));
			
			for (PropostaPrograma p : propostas){
				
				PropostaSituacao sitAtual = sitsAtual.get(p);
				
				if (sitAtual.getTipo().isEmAnaliseMerito() || sitAtual.getTipo().isRecusadaAdmissibilidade())
					erros.addErro("A proposta "+p.getNumeroAno()+" já passou pela fase de admissibilidade.");
				
				if (!(sitAtual.getTipo().isValidadoTecnicamente() || sitAtual.getTipo().isValidadoTecnicamentePendencias()))
					erros.addErro("A proposta "+p.getNumeroAno()+" não se encontra na situação adequada para fase de admissibilidade ("
							+TipoSituacaoProposta.VALIDADO_TECNICAMENTE_DESC+" ou "+TipoSituacaoProposta.VALIDADO_TECNICAMENTE_PENDENCIAS_DESC+").");
			}
			
		} else {
			erros.addErro("É necessário selecionar, ao menos, uma proposta para realizar o processo de admissibilidade.");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
	}
}