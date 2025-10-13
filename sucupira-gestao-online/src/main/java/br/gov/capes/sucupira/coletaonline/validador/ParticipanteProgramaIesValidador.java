package br.gov.capes.sucupira.coletaonline.validador;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoParticipacaoParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.coletaonline.mensagemnegocio.ParticipanteProgramaIesMensagemNegocio;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * Validador de regras de negócio sobre a manutenção de participante externo.
 * São cobertas regras sobre a pessoa, titulação, tipos de participação e vigências.
 * @author taeko
 *
 */
public class ParticipanteProgramaIesValidador implements Serializable{

	private static final long serialVersionUID = -8778702923109579957L;

	@Inject
	@Named("genericDao")
	private GenericDao genericDao;
	
	@Inject
	private IdentificadorRegistradoDao identificadorRegistradoDao;
	
	@Inject
	private ParticipanteExternoDao daoParticipante;
	
	@Inject
	private TipoParticipacaoParticipanteExternoDao daoParticipacao;

	@Inject
    private CorreioEletronicoDao correioEletronicoDao;
	
	@Inject
	private ProgramaDao programaDao;
	
	@Inject
	private DocenteDao docenteDao;
	
	@Inject
	private DiscenteDao discenteDao;
	
	@Inject
	private PosDocVinculoDao posDocVinculoDao;
	
	@Inject
	private AutorProducaoDao daoAutorProducao;
	
	@Inject
	private BancaExaminadoraDao bancaDao;
	
	@Inject
	private MembroProjetoDao membroProjetoDao;
	
	@Inject
	private DocenteTurmaDao docenteTurmaDao;
	
	@Inject
	private OrientacaoDao orientacaoDao;
	
	/**
	 * Valida o participante externo em todas as regras de negócio se obedecer as verificações de dados obrigatórios, inicialmente. 
	 * @param participante
	 * @throws NegocioException
	 */
	public void valida(ParticipanteProgramaIes participante) throws NegocioException {
		
		List<String> erros = validaRegrasDadosObrigatorios(participante);
		
		if (erros.isEmpty()) {
			erros.addAll(validaRegrasPessoa(participante.getPessoaFisica()));
			erros.addAll(validaRegrasParticipacao(participante));
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
	}
	
	public void validaRemocao(ParticipanteProgramaIes participante) throws NegocioException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();

		if (ValidatorUtil.isEmpty(participante))
			throw new NegocioException(ParticipanteProgramaIesMensagemNegocio.NAO_POSSIVEL_IDENTIFICAR.getMensagem());
		
		ParticipanteProgramaIes participanteBD = daoParticipante.findByPrimaryKey(participante);
		
		if(ValidatorUtil.isNotEmpty(daoAutorProducao.findByRelacionamentoPrograma(participanteBD.getRelacionamentoPessoa().getId(), participanteBD.getPrograma().getId()))) 			
			erros.addErro(ParticipanteProgramaIesMensagemNegocio.ASSOCIACAO_AUTOR_PRODUCAO_REMOCAO.getMensagem());			

		if(bancaDao.findQtdParticipacaoByCategoriaPrograma(0, 0, participanteBD.getId(), 0, 0) > 0)
			erros.addErro(ParticipanteProgramaIesMensagemNegocio.ASSOCIACAO_AVALIADOR_BANCA_REMOCAO.getMensagem());			

		if(membroProjetoDao.findQtdParticipacaoByCategoriaPrograma(0, 0, participanteBD.getId(), 0, 0) > 0)
			erros.addErro(ParticipanteProgramaIesMensagemNegocio.ASSOCIACAO_MEMBRO_PROJETO_REMOCAO.getMensagem());			

		if(docenteTurmaDao.findQtdParticipacaoByCategoriaPrograma(0, participanteBD.getId(), 0, 0, 0) > 0)
			erros.addErro(ParticipanteProgramaIesMensagemNegocio.ASSOCIACAO_DOCENCIA_TURMA_REMOCAO.getMensagem());			

		if(orientacaoDao.findQntOrientacaoByCategoriaPrograma(0, participanteBD.getId(),0, participanteBD.getPrograma().getId(), null) > 0)
			erros.addErro(ParticipanteProgramaIesMensagemNegocio.ASSOCIACAO_ORIENTACAO_REMOCAO.getMensagem());
		
		if( ! erros.isEmpty()) 
			throw new NegocioException(erros);
	}
	
	public void validaDataDesvinculacao(ParticipanteProgramaIes participante, Date dataDesvinculacao) throws NegocioException {
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if (dataDesvinculacao == null)
			throw new NegocioException(ParticipanteProgramaIesMensagemNegocio.DATA_INVALIDA_DESVINCULACAO.getMensagem());
		
		if (ValidatorUtil.isEmpty(participante))
			throw new NegocioException(ParticipanteProgramaIesMensagemNegocio.NAO_POSSIVEL_IDENTIFICAR.getMensagem());
		
		if (CalendarUtil.isPosteriorDataAtual(dataDesvinculacao))
			erros.addErro(ParticipanteProgramaIesMensagemNegocio.DATA_DESVINCULACAO_POSTERIOR_ATUAL.getMensagem());
		
		if(ValidatorUtil.isEmpty(participante.getTiposParticipacao())){
			erros.addErro(ParticipanteProgramaIesMensagemNegocio.PARTICIPANTE_SEM_PARTICIPACAO_VINCULACAO_DESVINCULACAO.getMensagem());
		} else {
			for (TipoParticipacaoParticipanteExterno participacao : participante.getTiposParticipacao()) { 
				if (CalendarUtil.descartarHoras(participacao.getDataInicio()).after(CalendarUtil.descartarHoras(dataDesvinculacao)))
					erros.addErro(String.format(ParticipanteProgramaIesMensagemNegocio.DATA_DESVINCULACAO_ANTERIOR_INICIO_PARTICIPACAO.getMensagem(),participacao.getDescricao()));
			}
		}
		
		if( ! erros.isEmpty()) 
			throw new NegocioException(erros);
	}
	
	public void validaVinculos(ParticipanteProgramaIes participante, Date dataDesvinculacao) throws NegocioException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();

		if (ValidatorUtil.isEmpty(participante))
			throw new NegocioException(ParticipanteProgramaIesMensagemNegocio.NAO_POSSIVEL_IDENTIFICAR.getMensagem());
		
		List<Integer> anosTurmaSemParticipacao = validateVinculosTurmas(participante, dataDesvinculacao);
		List<Integer> anosProjetoSemParticipacao = validateVinculoProjeto(participante, dataDesvinculacao);
		List<Integer> anosBancaSemParticipacao = validateVinculoMembroBanca(participante, dataDesvinculacao);
		List<Integer> anosProducaoSemParticipacao = validateVinculoProducao(participante, dataDesvinculacao);
		List<Integer> anosOrientacaoSemParticipacao = validateVinculoOrientacao(participante, dataDesvinculacao);

		if (ValidatorUtil.isNotEmpty(anosTurmaSemParticipacao))
			erros.addErro(ParticipanteProgramaIesMensagemNegocio.PARTICIPACAO_FORA_DATA_REFERENCIAS.getMensagem(),
					"turma(s)", getStringAnos(anosTurmaSemParticipacao));
		
		if (ValidatorUtil.isNotEmpty(anosProjetoSemParticipacao))
			erros.addErro(ParticipanteProgramaIesMensagemNegocio.PARTICIPACAO_FORA_DATA_REFERENCIAS.getMensagem(),
					"projeto(s) de pesquisa", getStringAnos(anosProjetoSemParticipacao));
		
		if (ValidatorUtil.isNotEmpty(anosBancaSemParticipacao))
			erros.addErro(ParticipanteProgramaIesMensagemNegocio.PARTICIPACAO_FORA_DATA_REFERENCIAS.getMensagem(),
					"banca(s) de trabalho de conclusão", getStringAnos(anosBancaSemParticipacao));
		
		if (ValidatorUtil.isNotEmpty(anosProducaoSemParticipacao))
			erros.addErro(ParticipanteProgramaIesMensagemNegocio.PARTICIPACAO_FORA_DATA_REFERENCIAS.getMensagem(),
					"produção(ões)", getStringAnos(anosProducaoSemParticipacao));
		
		if (ValidatorUtil.isNotEmpty(anosOrientacaoSemParticipacao))
			erros.addErro(ParticipanteProgramaIesMensagemNegocio.PARTICIPACAO_FORA_DATA_REFERENCIAS.getMensagem(),
					"orientação(ões)", getStringAnos(anosOrientacaoSemParticipacao));
		
		if( ! erros.isEmpty()) 
			throw new NegocioException(erros);
	}
	
	public void validaVinculacao(ParticipanteProgramaIes participante, TipoParticipacaoParticipanteExterno novoVinculo) throws NegocioException {
		
		if (ValidatorUtil.isEmpty(participante))
			throw new NegocioException(ParticipanteProgramaIesMensagemNegocio.NAO_POSSIVEL_IDENTIFICAR.getMensagem());
		
		ParticipanteProgramaIes participanteBD = daoParticipante.findByPrimaryKey(participante);
		List<TipoParticipacaoParticipanteExterno> participacoes = daoParticipacao.findByParticipanteProgIes(participanteBD.getId());
		
		for (TipoParticipacaoParticipanteExterno participacao : participacoes) {
			if (ValidatorUtil.isEmpty(participacao.getDataFim())) {
				throw new NegocioException(ParticipanteProgramaIesMensagemNegocio.VINCULO_EM_ANDAMENTO.getMensagem());
			}
		}
		
		participacoes.add(novoVinculo);
		List<String> erros = validaRegrasConcomitanciaTipoParticipacao(participacoes);
		
		participanteBD.setTiposParticipacao(participacoes);
		
		boolean emAssociacao = programaDao.isProgramaEmAssociacao(participanteBD.getProgramaInstituicaoEnsino().getPrograma().getId());
		validaParticipanteMesmaIesPrograma(participanteBD, emAssociacao);
		validaRegrasConcomitaciaOutrasParticipacoes(participanteBD, erros, emAssociacao);
		validaRegrasConcomitanciaDocencia(participanteBD, erros, emAssociacao, false);
		validaRegrasConcomitanciaDiscencia(participanteBD, erros, emAssociacao, false);
		validaRegrasConcomitanciaPosDoc(participanteBD, erros, false);
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
	}
	
	/**
	 * Validação de dados obrigatorios do participante externo. Verifica o preenchimento do objeto em si, ProgramaInstituicaoEnsino, Participações e PessoaFisica.
	 * @param participante
	 * @return
	 */
	private List<String> validaRegrasDadosObrigatorios(ParticipanteProgramaIes participante){
		List<String> erros = new ArrayList<>();
		if (participante == null
				|| ValidatorUtil.isEmpty(participante.getProgramaInstituicaoEnsino())
				|| ValidatorUtil.isEmpty(participante.getPrograma())
				|| ValidatorUtil.isEmpty(participante.getInstituicaoEnsino())
				|| ValidatorUtil.isEmpty(participante.getTiposParticipacao())
				|| participante.getRelacionamentoPessoa() == null
				|| participante.getRelacionamentoPessoa().getSubPapel() == null
				|| participante.getRelacionamentoPessoa().getSubPapel().getPessoa() == null)
			erros.add(ParticipanteProgramaIesMensagemNegocio.DADOS_OBRIGATORIOS.getMensagem());
		
		return erros;
	}
	
	/**
	 * Retorna a ListaMensagens com as inconsistência encontradas nos dados obrigatórios (ProgramaInstituicaoEnsino, Participações e PessoaFisica).
	 * @param participante
	 * @return
	 */
	public ListaMensagens validaDadosObrigatorios(ParticipanteProgramaIes participante){
		ListaMensagens erros = new ListaMensagens();
		erros.addAllErro(validaRegrasDadosObrigatorios(participante));
		
		return erros;
	}

	/**
	 * Validação de dados de pessoa do participante. São verificados dados obrigatórios para o cadastro/alteração da pessoa, 
	 * além de IdentificadorRegistrado, CorreioEletronico e Abreviatura.
	 * @param pessoaFisica
	 * @return
	 */
	private List<String> validaRegrasPessoa(PessoaFisica pessoaFisica){
		List<String> erros = new ArrayList<>();
		
		if (pessoaFisica == null
				|| ValidatorUtil.isEmpty(pessoaFisica.getNmPessoa())
				|| ValidatorUtil.isEmpty(pessoaFisica.getDtNascimento())
				|| ValidatorUtil.isEmpty(pessoaFisica.getTpGenero())
				|| ValidatorUtil.isEmpty(pessoaFisica.getNomesAbreviados())
				|| ValidatorUtil.isEmpty(pessoaFisica.getPais())
				|| pessoaFisica.getCorreioEletronico() == null
				|| ValidatorUtil.isEmpty(pessoaFisica.getCorreioEletronico().getDsCorreioEletronico()))
			erros.add(ParticipanteProgramaIesMensagemNegocio.DADOS_OBRIGATORIOS_PESSOA.getMensagem());
		else {
			
			IdentificadorRegistrado identificador = pessoaFisica.getIdentificadorRegistrado();
			
			if( identificador != null ) {
				
				validaRegrasIdentificadorRegistrado(pessoaFisica, erros, identificador);
			}
			
			validaRegrasAbreviatura(pessoaFisica, erros);
			
			if(CalendarUtil.getIdade(pessoaFisica.getDtNascimento()) < 18)
				erros.add(ParticipanteProgramaIesMensagemNegocio.DATA_NASCIMENTO_MENOR_18_ANOS.getMensagem());
			
			validaRegrasEmail(pessoaFisica, erros);
			
			if (pessoaFisica.getIdentificadoresRegistrados() != null) {
				this.verificaIdentificadorPessoaFisica(pessoaFisica, erros);
			}
			
		}
		
		return erros;
	}
	
	private void verificaIdentificadorPessoaFisica(PessoaFisica pessoaFisica, List<String> erros) {
		for (IdentificadorRegistrado ir : pessoaFisica.getIdentificadoresRegistrados()) {
			//se a pessoa tiver cpf, o mesmo será preferencial
			if(TipoIdentificadorRegistrado.CPF == ir.getTipoIdentificadorRegistrado().getId()) {
				pessoaFisica.setDsIdentificadorRegistrado(ir.getTipoIdentificadorRegistrado().getDsTipoIdentificador());
				pessoaFisica.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(ir.getTipoIdentificadorRegistrado());
				pessoaFisica.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(ir.getNumeroIdentificadorRegistrado());
				pessoaFisica.setPaisExpedidor(ir.getPaisExpedidor());
			}
			if (TipoIdentificadorRegistrado.ORCID == ir.getTipoIdentificadorRegistrado().getId() && ir.getId() == 0 
					&& ValidatorUtil.isNotEmpty(ir.getNumeroIdentificadorRegistrado()) 
					&& !ValidatorUtil.isORCIdValido(ir.getNumeroIdentificadorRegistrado())) {
				erros.add(ParticipanteProgramaIesMensagemNegocio.ORCID_INVALIDO.getMensagem());
			}
		}
	}
	/**
	 * Validação sobre os email da pessoa. Verifica regras email.
	 * @param pessoaFisica
	 * @param erros
	 */	
	private void validaRegrasEmail(PessoaFisica pessoaFisica, List<String> erros) {
        if (!ValidatorUtil.isEmailValido(pessoaFisica.getCorreioEletronico().getDsCorreioEletronico()))
            erros.add(MensagensArquitetura.EMAIL_INVALIDO);
        
        
        List<CorreioEletronico> correios = correioEletronicoDao.findEmailNaCapes(pessoaFisica.getId(), pessoaFisica.getCorreioEletronico().getDsCorreioEletronico());
        for(CorreioEletronico c : correios) {
        	if (c.getTpPessoa().equals('F')) erros.add(MensagensArquitetura.JA_EXISTE_EMAIL);	
        }
	}
        
	/**
	 * Validação sobre as abreviaturas da pessoa. Verifica se existe alguma marcada como principal.
	 * @param pessoaFisica
	 * @param erros
	 */
	private void validaRegrasAbreviatura(PessoaFisica pessoaFisica, List<String> erros) {
		boolean existePrincipal = false;
		for(NomeAbnt n: pessoaFisica.getNomesAbreviados())
			if(n.isNomeAbntPrincipal()){
				existePrincipal = true;
				break;
			}
		
		if(!existePrincipal)
			erros.add(ParticipanteProgramaIesMensagemNegocio.ABREVIATURA_PRINCIPAL.getMensagem());
	}

	/**
	 * Validação sobre o preenchimento do IdentificadorRegistrado. Verifica existência dele associado a uma pessoa diferente e a relação 
	 * entre o TipoIdentificadorRegistrado, o PaisExpedidor e o valor preenchido.
	 * @param pessoaFisica
	 * @param erros
	 * @param identificador
	 */
	private void validaRegrasIdentificadorRegistrado(PessoaFisica pessoaFisica, List<String> erros,
			IdentificadorRegistrado identificador) {
		if (ValidatorUtil.isEmpty(identificador.getTipoIdentificadorRegistrado())) 
			erros.add(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Tipo de Documento"));
		else if(pessoaFisica.getPais().getId() == Pais.PAIS_BRASIL && !identificador.getTipoIdentificadorRegistrado().isCPF() && identificador.getTipoIdentificadorRegistrado().isPassaporte()) 
			erros.add(ParticipanteProgramaIesMensagemNegocio.PARTICIPANTE_BRASILEIRO_SEM_CPF.getMensagem());
		else if (identificador.getTipoIdentificadorRegistrado().isCPF() && !ValidatorUtil.isCpfValido(identificador.getNumeroIdentificadorRegistrado()))
			erros.add(ParticipanteProgramaIesMensagemNegocio.CPF_INVALIDO.getMensagem());
		
		if (ValidatorUtil.isEmpty(identificador.getNumeroIdentificadorRegistrado())) 
			erros.add(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Número do Documento"));
		
		if (erros.isEmpty() && (identificadorRegistradoDao.existeIdentificador(pessoaFisica.getId(), 
					identificador.getTipoIdentificadorRegistrado().getId(), 
					identificador.getNumeroIdentificadorRegistrado(), 
					pessoaFisica.getPaisExpedidor() != null ? pessoaFisica.getPaisExpedidor().getId() : Pais.PAIS_BRASIL))) {
				erros.add(String.format(ParticipanteProgramaIesMensagemNegocio.EXISTE_IDENTIFICADOR_REGISTRADO.getMensagem(), 
						identificador.getTipoIdentificadorRegistrado().getDsTipoIdentificador(), identificador.getNumeroIdentificadorRegistrado(),
						pessoaFisica.getPaisExpedidor() != null ? pessoaFisica.getPaisExpedidor().getNmPais() : "Brasil"));
		}
	}
	
	/**
	 * Retorna a ListaMensagens com as inconsistência encontradas nos dados da pessoa, 
	 * além de IdentificadorRegistrado, CorreioEletronico e Abreviatura.
	 * @param pessoaFisica
	 * @return
	 */
	public ListaMensagens validaPessoa(PessoaFisica pessoaFisica) {
		ListaMensagens erros = new ListaMensagens();
		erros.addAllErro(validaRegrasPessoa(pessoaFisica));
		
		return erros;
	}

	/**
	 * Validação dos dados de TituloPessoaFisica do participante. Verifica o preenchimento dos dados obrigatórios 
	 * e a data de titulação com relação ano atual e a data de nascimento da pessoa.
	 * @param tituloPessoaFisica
	 * @param pessoaFisica
	 * @return
	 */
	private List<String> validaRegrasTitulacaoPessoa(TituloPessoaFisica tituloPessoaFisica, PessoaFisica pessoaFisica){
		List<String> erros = new ArrayList<>();
		
		if (tituloPessoaFisica == null
				|| pessoaFisica == null
				|| !ValidatorUtil.validaDate(pessoaFisica.getDtNascimento())
				|| ValidatorUtil.isEmpty(tituloPessoaFisica.getGrauAcademico())
				|| ValidatorUtil.isEmpty(tituloPessoaFisica.getDataFimTitulo())
				|| !ValidatorUtil.validaDate(tituloPessoaFisica.getDataFimTitulo())
				|| ValidatorUtil.isEmpty(tituloPessoaFisica.getAreaConhecimento())
				|| ValidatorUtil.isEmpty(tituloPessoaFisica.getInstituicaoEnsino())
				|| ValidatorUtil.isEmpty(tituloPessoaFisica.getInstituicaoEnsino().getPais()))
			erros.add(ParticipanteProgramaIesMensagemNegocio.DADOS_OBRIGATORIOS_TITULO_PESSOA.getMensagem());
		else {
		
			int anoTitulacao = CalendarUtil.getAno(tituloPessoaFisica.getDataFimTitulo());
			
			if(anoTitulacao > CalendarUtil.getAnoAtual() && (!ValidatorUtil.isEmpty(tituloPessoaFisica.getGrauAcademico()) && !tituloPessoaFisica.getGrauAcademico().isGraduacao()))
				erros.add(ParticipanteProgramaIesMensagemNegocio.DATA_TITULACAO_POSTERIOR_ANO_ATUAL.getMensagem());
				
			if(anoTitulacao <= CalendarUtil.getAno(pessoaFisica.getDtNascimento()))
				erros.add(ParticipanteProgramaIesMensagemNegocio.DATA_TITULACAO_ANTERIOR_NASCIMENTO.getMensagem());
		}
		return erros;
	}
	
	/**
	 * Retorna a ListaMensagens com as inconsistências encontradas nos dados de TituloPessoaFisica.
	 * @param tituloPessoaFisica
	 * @param pessoaFisica
	 * @return
	 */
	public ListaMensagens validaTitulo(TituloPessoaFisica tituloPessoaFisica, PessoaFisica pessoaFisica) {
		ListaMensagens erros = new ListaMensagens();
		erros.addAllErro(validaRegrasTitulacaoPessoa(tituloPessoaFisica,pessoaFisica));
		
		return erros;
	}

	/**
	 * Validação dos dados de Participação do participante externo. Verifica os campos obrigatórios, 
	 * concomitancia entre tipos iguais, outros registros de participante ou demais categorias no programa 
	 * e a vigencia dentro da associação do programa com a instituição de ensino e o proprio inicio de funcionamento do programa.
	 * @param participante
	 * @return
	 * @throws NegocioException 
	 */
	private List<String> validaRegrasParticipacao(ParticipanteProgramaIes participante) throws NegocioException{
		List<String> erros = new ArrayList<>();
		
		if (participante == null
				|| ValidatorUtil.isEmpty(participante.getTiposParticipacao()))
			erros.add(ParticipanteProgramaIesMensagemNegocio.DADOS_OBRIGATORIOS.getMensagem());
		else {
			
			for (TipoParticipacaoParticipanteExterno tpp : participante.getTiposParticipacao()) {
				erros.addAll(validaRegrasTipoParticipacao(tpp));
			}
			
			if (!erros.isEmpty())
				return erros;
		
			erros.addAll(validaRegrasConcomitanciaTipoParticipacao(participante.getTiposParticipacao()));
			
			boolean emAssociacao = programaDao.isProgramaEmAssociacao(participante.getPrograma().getId());
			validaParticipanteMesmaIesPrograma(participante, emAssociacao);
			validaRegrasConcomitaciaOutrasParticipacoes(participante, erros, emAssociacao);
			
			/** Verifica se existe outros registros nas demais categorias para a pessoa no programa*/
			if (ValidatorUtil.isNotEmpty(participante.getPessoaFisica())) {
				
				validaRegrasConcomitanciaDocencia(participante, erros, emAssociacao, true);
				
				validaRegrasConcomitanciaDiscencia(participante, erros, emAssociacao, true);

				validaRegrasConcomitanciaPosDoc(participante, erros, true);
			}
			
			validaRegrasInicioFuncionamentoPrograma(participante, erros);
			
			validaRegrasVigenciaInstituicaoPrograma(participante, erros, emAssociacao);
		}
		
		return erros;
	}

	/**
	 * Retorna a {@link ListaMensagens} com as inconsistências apresentadas nas participações. 
	 * @param participante
	 * @return
	 * @throws NegocioException 
	 */
	public ListaMensagens validaParticipacao(ParticipanteProgramaIes participante) throws NegocioException {
		ListaMensagens erros = new ListaMensagens();
		erros.addAllErro(validaRegrasParticipacao(participante));
		
		return erros;
	}
	
	private void validaRegrasVigenciaInstituicaoPrograma(ParticipanteProgramaIes participante, List<String> erros,
			boolean emAssociacao) {
		if (emAssociacao){
			ProgramaInstituicaoEnsino pies = genericDao.findByPrimaryKey(participante.getProgramaInstituicaoEnsino());
			for(TipoParticipacaoParticipanteExterno tppe : participante.getTiposParticipacao()){
				if(CalendarUtil.descartarHoras(tppe.getDataInicio()).before(CalendarUtil.descartarHoras(pies.getPeriodoAtual().getDataInclusao()))) {
					erros.add(String.format(ParticipanteProgramaIesMensagemNegocio.PARTICIPACAO_PROGRAMA_IES.getMensagem(),
							StringUtil.formataData(pies.getPeriodoAtual().getDataInclusao(), "dd/MM/yyyy")));
					break;
				}
			}
		}
	}

	private void validaRegrasInicioFuncionamentoPrograma(ParticipanteProgramaIes participante, List<String> erros) {
		Date dataInicioPrograma = programaDao.findDataInicioFuncionamento(participante.getPrograma().getId());
		
		for(TipoParticipacaoParticipanteExterno tppe : participante.getTiposParticipacao()){
			if(CalendarUtil.descartarHoras(tppe.getDataInicio()).before(CalendarUtil.descartarHoras(dataInicioPrograma))) {
				erros.add(String.format(ParticipanteProgramaIesMensagemNegocio.PARTICIPACAO_PROGRAMA.getMensagem(), 
						StringUtil.formataData(dataInicioPrograma, "dd/MM/yyyy")));
				break;
			}
		}
	}

	private void validaRegrasConcomitanciaPosDoc(ParticipanteProgramaIes participante, List<String> erros, boolean isAlterar) {
		List<Pair<Date, Date>> datasPosDocPrograma = posDocVinculoDao.findByProgramaPessoa(participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId());
		
		
		ParticipanteProgramaIes participanteBanco = daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), participante.getPrograma().getId());
		if(participanteBanco.getTiposParticipacao() == null) {
			@SuppressWarnings("unused")
			boolean isConcomitantePosDoc = false;	
		}else {
		List<TipoParticipacaoParticipanteExterno> listaTiposBanco = participanteBanco.getTiposParticipacao();
		List<Pair<Date, Date>> datasTiposBanco = new ArrayList<>();
		for(TipoParticipacaoParticipanteExterno tipo : listaTiposBanco) {
			Pair<Date, Date> pairTipo = new Pair(tipo.getDataInicio(), tipo.getDataFim());
			datasTiposBanco.add(pairTipo);
		}
		
		List<Pair<Date, Date>> datasTiposParticipacao = new ArrayList<>();
		for(TipoParticipacaoParticipanteExterno tppe : participante.getTiposParticipacao()) {
			datasTiposParticipacao.add(new Pair(tppe.getDataInicio(), tppe.getDataFim()));
		}
		
		List<Pair<Date, Date>> datasValidacao = new ArrayList<>();
		for (Pair<Date, Date> datas : datasTiposParticipacao) {
			if (!datasTiposBanco.contains(datas)) {
				datasValidacao.add(datas);
			}
		}
		
		
		boolean isConcomitantePosDoc = false;
		List<Pair<Date, Date>> datas = new ArrayList<>();
		datas.addAll(datasPosDocPrograma);
		datas.addAll(datasValidacao);

		if (CalendarUtil.isConcomitante(datas)) {
			isConcomitantePosDoc = true;
		}
		
		if (isConcomitantePosDoc)
			erros.add(isAlterar ? 	ParticipanteProgramaIesMensagemNegocio.EXISTE_CONCOMITANCIA_POSDOC_PROGRAMA.getMensagem() : 
									ParticipanteProgramaIesMensagemNegocio.VINCULAR_EXISTE_CONCOMITANCIA_POSDOC_PROGRAMA.getMensagem());
		}
	}

	private void validaRegrasConcomitanciaDiscencia(ParticipanteProgramaIes participante, List<String> erros, boolean emAssociacao, boolean isAlterar) {
		
		if (!emAssociacao) {
			Map<Long, List<DiscenteSituacaoCurso>> mapaDiscente = discenteDao.findByPessoaPrograma(participante.getPessoaFisica().getId(), participante.getPrograma().getId());
			
			this.verificaRegrasMapaDiscente(participante, mapaDiscente, erros, isAlterar);
		}
	}

	private void verificaRegrasMapaDiscente(ParticipanteProgramaIes participante, Map<Long, List<DiscenteSituacaoCurso>> mapaDiscente, List<String> erros, boolean isAlterar) {
		if (ValidatorUtil.isNotEmpty(mapaDiscente)) {
			
			List<Pair<Date, Date>> datas = new ArrayList<>();
			Date dataEntrada = null;
			
			boolean isConcomitanteDiscencia = false;
			boolean isParticipanteTitulado = false;
			
			Discente d = discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(participante.getPessoaFisica().getId(), participante.getPrograma().getId(), 0, null);
			if (d.getSituacaoAtual().getDiscenteSituacao().isTitulado() || 
				d.getSituacaoAtual().getDiscenteSituacao().isDesligado() || 
				d.getSituacaoAtual().getDiscenteSituacao().isAbandonado()|| 
				d.getSituacaoAtual().getDiscenteSituacao().isMudancaComDefesa()) {
				isParticipanteTitulado=true;
			}
			
			for (Long id : mapaDiscente.keySet()) {
				isConcomitanteDiscencia = this.verificaMapaDiscente(participante, mapaDiscente, id, dataEntrada, datas, isParticipanteTitulado);
				
				datas = new ArrayList<>();
			}
			
			if (isConcomitanteDiscencia)
				erros.add(isAlterar ? 	ParticipanteProgramaIesMensagemNegocio.EXISTE_CONCOMITANCIA_DISCENCIA_PROGRAMA.getMensagem() : 
										ParticipanteProgramaIesMensagemNegocio.VINCULAR_EXISTE_CONCOMITANCIA_DISCENCIA_PROGRAMA.getMensagem());
				
		}
	}
	
	private boolean verificaMapaDiscente(ParticipanteProgramaIes participante, Map<Long, List<DiscenteSituacaoCurso>> mapaDiscente,  Long id, Date dataEntrada, List<Pair<Date, Date>> datas, boolean isParticipanteTitulado) {
		boolean isConcomitanteDiscencia = false;
		for (DiscenteSituacaoCurso sit : mapaDiscente.get(id)) {
			if (sit.isEntrada()) {
				dataEntrada = sit.getData();
			} else {
				if (dataEntrada != null) {
					datas.add(new Pair<Date, Date>(dataEntrada, sit.getData()));
					dataEntrada = null;
				}
			}
		}
		if (dataEntrada != null) {
			datas.add(new Pair<Date, Date>(dataEntrada, null));
		}
		for(TipoParticipacaoParticipanteExterno tppe: participante.getTiposParticipacao()){
			isConcomitanteDiscencia = this.verificaIsConcomitanteDiscencia(tppe, datas, isParticipanteTitulado);
		}
		
		return isConcomitanteDiscencia;
	}
	
	private boolean verificaIsConcomitanteDiscencia(TipoParticipacaoParticipanteExterno tppe, List<Pair<Date, Date>> datas, boolean isParticipanteTitulado){
		boolean isConcomitanteDiscencia = false;
		for(Pair<Date, Date> discente : datas) {	
			if (!isParticipanteTitulado && 
			   ((	!discente.getFirst().after(tppe.getDataInicio()) && (discente.getSecond() == null || !discente.getSecond().before(tppe.getDataInicio()))) ||
				(	!tppe.getDataInicio().after(discente.getFirst()) && (tppe.getDataFim() == null || !tppe.getDataFim().before(discente.getFirst()))))) {
				isConcomitanteDiscencia = true;
				break;
			}
		}
		return isConcomitanteDiscencia;
	}
	
	private void validaRegrasConcomitanciaDocencia(ParticipanteProgramaIes participante, List<String> erros, boolean emAssociacao, boolean isAlterar) {
		List<Pair<Date, Date>> datasNoPrograma = docenteDao.findDatasNoPrograma(0, participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId());

		boolean isConcomitanteDocencia = false;
		for(TipoParticipacaoParticipanteExterno tppe: participante.getTiposParticipacao()){
			List<Pair<Date, Date>> datas = new ArrayList<Pair<Date, Date>>();
			datas.addAll(datasNoPrograma);
			datas.add(new Pair<Date, Date>(tppe.getDataInicio(), tppe.getDataFim()));
			if (CalendarUtil.isConcomitante(datas)) {
				isConcomitanteDocencia = true;
				break;
			}
		}
		
		if(isConcomitanteDocencia) {
			if (emAssociacao)
					erros.add(String.format(isAlterar ? ParticipanteProgramaIesMensagemNegocio.EXISTE_CONCOMITANCIA_DOCENCIA_PROGRAMA_REDE.getMensagem() : 
														ParticipanteProgramaIesMensagemNegocio.VINCULAR_EXISTE_CONCOMITANCIA_DOCENCIA_PROGRAMA_REDE.getMensagem(), 
							participante.getInstituicaoEnsino().getNomeSigla()));
			else
				erros.add(isAlterar ?   ParticipanteProgramaIesMensagemNegocio.EXISTE_CONCOMITANCIA_DOCENCIA_PROGRAMA.getMensagem() :
										ParticipanteProgramaIesMensagemNegocio.VINCULAR_EXISTE_CONCOMITANCIA_DOCENCIA_PROGRAMA.getMensagem());
			
		}
	}

	private void validaRegrasConcomitaciaOutrasParticipacoes(ParticipanteProgramaIes participante, List<String> erros,
			boolean emAssociacao) {
		
		List<ParticipanteProgramaIes> partBanco = daoParticipante.findByParticipantePrograma(participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId(), participante.getId());
		
		/** Verifica se existe outro registro de participante externo para a pessoa no programa*/
		if(ValidatorUtil.isNotEmpty(partBanco)){
			
			for (ParticipanteProgramaIes p : partBanco) {
				Long anoDesativacao = p.anoDesativacao();
				if (ValidatorUtil.isEmpty(anoDesativacao))
					erros.add(String.format(ParticipanteProgramaIesMensagemNegocio.EXISTE_PARTICIPACAO_ATIVO_PROGRAMA.getMensagem(),
							p.getInstituicaoEnsino().getNomeSigla()));
				else {
					if (emAssociacao)
						erros.add(String.format(ParticipanteProgramaIesMensagemNegocio.EXISTE_PARTICIPACAO_PROGRAMA_REDE.getMensagem(),
								p.getInstituicaoEnsino().getNomeSigla(), String.valueOf(anoDesativacao)));
					else
						erros.add(String.format(ParticipanteProgramaIesMensagemNegocio.EXISTE_PARTICIPACAO_INATIVO_PROGRAMA.getMensagem(),
								String.valueOf(anoDesativacao)));
				}
			}
		}
	}

	
	
	private void validaParticipanteMesmaIesPrograma(ParticipanteProgramaIes participante, boolean emAssociacao) throws NegocioException {
		
		List<ParticipanteProgramaIes> partBanco = daoParticipante.findAnoByPessoaProgramaIes(participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId(), participante.getId(), participante.getInstituicaoEnsino().getId());
		
		/** Verifica se existe outro registro de participante externo para a pessoa no programa*/
		if(ValidatorUtil.isNotEmpty(partBanco)){
			
			for (ParticipanteProgramaIes p : partBanco) {
				Long anoDesativacao = p.anoDesativacao();
				if (ValidatorUtil.isEmpty(anoDesativacao))
					throw new NegocioException(String.format(ParticipanteProgramaIesMensagemNegocio.EXISTE_PARTICIPACAO_ATIVO_PROGRAMA.getMensagem(),
							p.getInstituicaoEnsino().getNomeSigla()));
				else {
					if (emAssociacao)
						throw new NegocioException(String.format(ParticipanteProgramaIesMensagemNegocio.EXISTE_PARTICIPACAO_PROGRAMA_REDE.getMensagem(),
								p.getInstituicaoEnsino().getNomeSigla(), String.valueOf(anoDesativacao)));
					else
						throw new NegocioException(String.format(ParticipanteProgramaIesMensagemNegocio.EXISTE_PARTICIPACAO_INATIVO_PROGRAMA.getMensagem(),
								String.valueOf(anoDesativacao)));
				}
			}
		}
	}
	
	private List<String> validaRegrasConcomitanciaTipoParticipacao(List<TipoParticipacaoParticipanteExterno> participacoes) {
		List<String> erros = new ArrayList<>();
		
		Map<TipoParticipacao,List<Pair<Date,Date>>> tiposDatas = new HashMap<>();
		
		for (TipoParticipacaoParticipanteExterno tppComparacao : participacoes) {
			if (!tiposDatas.containsKey(tppComparacao.getTipoParticipacao()))
				tiposDatas.put(tppComparacao.getTipoParticipacao(), new ArrayList<Pair<Date,Date>>());
			
			tiposDatas.get(tppComparacao.getTipoParticipacao()).add(new Pair<>(tppComparacao.getDataInicio(), tppComparacao.getDataFim()));
		}
		
		for (Entry<TipoParticipacao,List<Pair<Date,Date>>> pares : tiposDatas.entrySet()) {
			if (CalendarUtil.isConcomitante(pares.getValue())) {
				erros.add(ParticipanteProgramaIesMensagemNegocio.EXISTE_CONCOMITANCIA_MESMO_TIPO_PARTICIPACAO.getMensagem());
				break;
			}
		}
		
		return erros;
	}

	public ListaMensagens validaConcomitanciaTipoParticipacao(List<TipoParticipacaoParticipanteExterno> participacoes) {
		
		ListaMensagens erros = new ListaMensagens();
		erros.addAllErro(validaRegrasConcomitanciaTipoParticipacao(participacoes));

		return erros;
	}
	
	private List<String> validaRegrasTipoParticipacao(TipoParticipacaoParticipanteExterno tpp) {
		List<String> erros = new ArrayList<>();
		
		if (ValidatorUtil.isEmpty(tpp.getTipoParticipacao())
				|| !ValidatorUtil.validaDate(tpp.getDataInicio()))
			erros.add(ParticipanteProgramaIesMensagemNegocio.DADOS_OBRIGATORIOS_PARTICIPACAO.getMensagem());
		else if (tpp.getDataFim() != null && !ValidatorUtil.isObedeceOrdemTemporal(tpp.getDataInicio(), tpp.getDataFim()))
			erros.add(ParticipanteProgramaIesMensagemNegocio.ORDEM_TEMPORAL_PARTICIPACAO_DESOBEDECIDA.getMensagem());
		
		return erros;
	}

	public ListaMensagens validaTipoParticipacao(TipoParticipacaoParticipanteExterno participacao) {
		
		ListaMensagens erros = new ListaMensagens();
		erros.addAllErro(validaRegrasTipoParticipacao(participacao));

		return erros;
	}
	
	private List<Integer> validateVinculoOrientacao(ParticipanteProgramaIes participante, Date dataDesvinculo) {
		
		List<Orientacao> orientacoes = orientacaoDao.findOrientacaoByCategoriaPrograma(0, participante.getId(), 0, participante.getPrograma().getId(), null);
		List<Pair<Date, Date>> datas = new ArrayList<>();
		
		for(TipoParticipacaoParticipanteExterno vinculo : participante.getTiposParticipacao()) {
			datas.add(new Pair<Date, Date>(vinculo.getDataInicio(), (vinculo.getDataFim() == null ? dataDesvinculo : vinculo.getDataFim())));
		}
		
		List<Pair<Date, Date>> datasValidacao = PeriodoUtil.getPeriodoContinuo(datas);
		List<Integer> anos = new ArrayList<>();
		
		for (Orientacao orientacao : orientacoes) {
			
			if (!isPeriodoContidoEmAlgumaParticipacao(orientacao.getInicio(), orientacao.getFim(), datasValidacao))
				anos.addAll(getAnosPeriodo(orientacao.getInicio(), orientacao.getFim()));
			
		}
		return anos;
	}
	
	private List<Integer> validateVinculoProducao(ParticipanteProgramaIes participante, Date dataDesvinculacao) {
		
		List<AutorProducao> autorias = daoAutorProducao.findByRelacionamentoPrograma(participante.getRelacionamentoPessoa().getId(), participante.getPrograma().getId());
		
		List<Integer> anos = new ArrayList<>();
		List<Integer> anosSemPeriodo = new ArrayList<>();
		
		for (AutorProducao autor : autorias) {
			if (!anos.contains(autor.getProducao().getAno()))
				anos.add(autor.getProducao().getAno());
		}
		
		for (Integer ano : anos) {
			if (!isAnoContidoAlgumaParticipacao(ano, participante.getTiposParticipacao(), dataDesvinculacao))
				anosSemPeriodo.add(ano);
		}
		
		return anosSemPeriodo;		
	}
	
	private List<Integer> validateVinculoMembroBanca(ParticipanteProgramaIes participante, Date dataDesvinculacao) {
		List<Date> producoes = bancaDao.findQtdParticipacaoByParticipanteExterno(participante.getId());
		
		List<Integer> anosSemPeriodo = new ArrayList<>();
		
		for (Date p : producoes) {
			if (!isDataContidaAlgumaParticipacao(p, participante.getTiposParticipacao(), dataDesvinculacao) && 
					!anosSemPeriodo.contains(CalendarUtil.getAno(p)))
				anosSemPeriodo.add(CalendarUtil.getAno(p));
		}
		
		return anosSemPeriodo;
		
	}
	
	private List<Integer> validateVinculoProjeto(ParticipanteProgramaIes participante, Date dataDesvinculacao) {
		
		List<MembroProjeto> projetos = membroProjetoDao.findByProgramaParticipanteExterno(participante.getId(), participante.getPrograma().getId());
		List<Pair<Date, Date>> datas = new ArrayList<>();
		
		for(TipoParticipacaoParticipanteExterno vinculo : participante.getTiposParticipacao()) {
			datas.add(new Pair<Date, Date>(vinculo.getDataInicio(), (vinculo.getDataFim() != null ? vinculo.getDataFim() : dataDesvinculacao)));
		}
		
		List<Pair<Date, Date>> datasValidacao = PeriodoUtil.getPeriodoContinuo(datas);
		
		List<Integer> anos = new ArrayList<>();
		
    	for (MembroProjeto membro : projetos) {
    		
    		if (!isPeriodoContidoEmAlgumaParticipacao(membro.getDataInicio(), membro.getDataFim(), datasValidacao))
    			anos.addAll(getAnosPeriodo(membro.getDataInicio(), membro.getDataFim()));
    	}
    	
		return anos;
	}
	
	private List<Integer> validateVinculosTurmas(ParticipanteProgramaIes participante, Date dataDesvinculacao) {
		
		List<DocenteTurma> turmas = docenteTurmaDao.findDocenteTurmaProjetadoByDocente(0, participante.getRelacionamentoPessoa().getId(), participante.getPrograma().getId(), 0);
		
		List<Integer> anos = new ArrayList<>();
		List<Integer> anosSemPeriodo = new ArrayList<>();
		
		for (DocenteTurma turma : turmas) {
			if (!anos.contains(turma.getTurma().getAno()))
				anos.add(turma.getTurma().getAno());
		}
		

		for (Integer ano : anos) {
			if (!isAnoContidoAlgumaParticipacao(ano, participante.getTiposParticipacao(), dataDesvinculacao))
				anosSemPeriodo.add(ano);
		}
		
		return anosSemPeriodo;		
	}
	
	private boolean isPeriodoContidoEmAlgumaParticipacao(Date inicio, Date fim, List<Pair<Date, Date>> participacoes) {
		
		for (Pair<Date, Date> participacao : participacoes) {
			if (!participacao.getFirst().after(inicio) && 
					(participacao.getSecond() == null || 
					(fim == null && !participacao.getSecond().before(inicio)) || 
					(fim != null && !participacao.getSecond().before(fim))
					) 
				)
				return true;
		}
		
		return false;
	}
	
	private boolean isAnoContidoAlgumaParticipacao(int ano, List<TipoParticipacaoParticipanteExterno> participacoes, Date dataDesvinculacao) {
		
		for (TipoParticipacaoParticipanteExterno p : participacoes) {
			if (CalendarUtil.isAnoContindoPeriodo(ano, p.getDataInicio(),	(p.getDataFim() != null ? p.getDataFim() : dataDesvinculacao)	)	) {
				return true;
			}
		}
		
		return false;
	}
	
	private boolean isDataContidaAlgumaParticipacao(Date data, List<TipoParticipacaoParticipanteExterno> participacoes, Date dataDesvinculacao) {
		
		for (TipoParticipacaoParticipanteExterno p : participacoes) {
			if (CalendarUtil.isContidoPeriodo(data, p.getDataInicio(),	(p.getDataFim() != null ? p.getDataFim() : dataDesvinculacao)	)	) {
				return true;
			}
		}
		
		return false;
	}
	
	private List<Integer> getAnosPeriodo(Date inicio, Date fim) {
		
		List<Integer> anos = new ArrayList<>();
		
		Date dataAtual = new Date();
		
		if (!inicio.after(fim != null ? fim : dataAtual)) {
			int ano = CalendarUtil.getAno(inicio);
			while (ano <= CalendarUtil.getAno(fim != null ? fim : dataAtual)) {
				anos.add(ano);
				ano++;
			}
		}
		
		return anos;
	}
	
	
	private String getStringAnos(List<Integer> listaAnos) {
		
		if (listaAnos.isEmpty())
			return null;
		
		if (listaAnos.size() == 1)
			return listaAnos.get(0).toString();
		
		List<Integer> anos = new ArrayList<>();
		for (Integer ano : listaAnos)
			if (!anos.contains(ano))
				anos.add(ano);
		
		StringBuilder str = new StringBuilder();
		
		Collections.sort(anos);
		
		if (anos.isEmpty())
			return null;
		
		if (anos.size() == 1)
			return listaAnos.get(0).toString();

		for (Integer ano : anos) {
			if (ano.equals(anos.get(anos.size()-1)))
				str.append(" e " + ano);
			else if (ano.equals(anos.get(0)))
				str.append(ano);
			else
				str.append(", " + ano);
		}
			
		
		return str.toString();		
	}
	
}
