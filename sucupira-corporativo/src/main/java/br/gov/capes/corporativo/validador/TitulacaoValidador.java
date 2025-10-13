package br.gov.capes.corporativo.validador;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import javax.inject.Inject;
import javax.inject.Named;
import javax.validation.Valid;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;

@Named
public class TitulacaoValidador {
	
	@Inject
	private InstituicaoEnsinoDao daoIes;
	
	@Inject
	private AreaConhecimentoDao daoAreaConhecimento;
	
	@Inject
	private TituloPessoaFisicaDao dao;
	
	public TitulacaoValidador() {
		super();
		// TODO Auto-generated constructor stub
	}

	public TitulacaoValidador(InstituicaoEnsinoDao daoIes, AreaConhecimentoDao daoAreaConhecimento,
			TituloPessoaFisicaDao dao) {
		super();
		this.daoIes = daoIes;
		this.daoAreaConhecimento = daoAreaConhecimento;
		this.dao = dao;
	}

	public void validaCadastro(TituloPessoaFisica entidade) throws NegocioException {
		if (entidade == null)
			throw new NegocioException("Dados de titulação não informado.");

		validaDadosObrigatorios(entidade);
		validaAssociacao(entidade);
		validaDuplicidade(entidade);
	}

	private void validaDuplicidade(TituloPessoaFisica entidade) throws NegocioException {
		if (entidade.getPessoaFisica().getId() != 0) {
			
			TituloPessoaFisica tituloBase = dao.findTituloByPessoaPeriodoAreaProgramaIesGrau(
					entidade.getPessoaFisica().getId(), 0, 0, entidade.getAreaConhecimento().getId(), 0, 
					entidade.getInstituicaoEnsino().getId(), entidade.getGrauAcademico().getId());
			
			if (ValidatorUtil.isNotEmpty(tituloBase) && tituloBase.getId() != entidade.getId()) {
				throw new NegocioException("Já existe uma titulação cadastrada para pessoa com a mesma instituição, área de conhecimento e grau acadêmico.");
			}
		}
	}

	private void validaAssociacao(TituloPessoaFisica entidade) throws NegocioException {
		InstituicaoEnsino ies = daoIes.findByIdOrCodigoCapes(entidade.getInstituicaoEnsino().getId(), 
				entidade.getInstituicaoEnsino().getCdInstituicaoCapes());
		
		if (ies == null) {
			throw new NegocioException("%s: A instituição de ensino da titulação não existe ou é inválida.", "Titulação");
		}
		
		AreaConhecimento area = daoAreaConhecimento.findByIdOrCodigo(entidade.getAreaConhecimento().getId(), 
				entidade.getAreaConhecimento().getCodigo());
		
		if (area == null) {
			throw new NegocioException("%s: A área de conhecimento da titulação não existe ou é inválida.", "Titulação");
		}
		
		if (entidade.getGrauAcademico().getId() == GrauAcademico.DOUTORADO_PROFISSIONAL
				&& entidade.getInstituicaoEnsino().getPais().isPaisBrasil() && CalendarUtil.getAno(entidade.getDataFimTitulo()) < 2019)
			throw new NegocioException("Verifique a titulação do docente, o doutorado profissional foi regulamentado pela CAPES em 2019.");
		
		if (!isEmpty(entidade.getDataFimTitulo())
				&& !isEmpty(entidade.getPessoaFisica().getDtNascimento()) && entidade
						.getDataFimTitulo().before(entidade.getPessoaFisica().getDtNascimento()))
			throw new NegocioException("Data de Início da Titulação não pode ser menor que a data de nascimento.");
		
		if(CalendarUtil.getAno(entidade.getDataFimTitulo()) > CalendarUtil.getAnoAtual())
			throw new NegocioException("Ano da Titulação: Deve ser menor ou igual ao ano atual.");
		
		if (Integer.toString(CalendarUtil.getAno(entidade.getDataFimTitulo())).length() != 4) 
			throw new NegocioException("Ano da Titulação: Não é um valor válido.");
		
	}

	private void validaDadosObrigatorios(TituloPessoaFisica entidade) throws NegocioException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if (entidade.getPessoaFisica() == null) {
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Pessoa Física");
		}
		if (ValidatorUtil.isEmpty(entidade.getDataFimTitulo())) {
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Ano da Titulação");
		}
		if (ValidatorUtil.isEmpty(entidade.getGrauAcademico())) {
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nível");
		}
		if (ValidatorUtil.isEmpty(entidade.getAreaConhecimento())) {
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Área de Conhecimento");
		}
		if (ValidatorUtil.isEmpty(entidade.getInstituicaoEnsino())) {
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Instituição de Ensino");
		}
		if (ValidatorUtil.isEmpty(entidade.getInstituicaoEnsino().getPais())) {
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "País da Instituição");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

	public boolean isPermiteAlterarTitulacao(TituloPessoaFisica tituloPessoaFisica) throws NegocioException {
		
		validaDadosObrigatorios(tituloPessoaFisica);
			
		TituloPessoaFisica tituloPessoaFisicaBase = dao.findTituloMaisRecenteSucupiraByPessoa(tituloPessoaFisica.getPessoaFisica().getId());
		
		if(ValidatorUtil.isEmpty(tituloPessoaFisicaBase))
			return true;
		
		return (!CalendarUtil.getAno(tituloPessoaFisica.getDataFimTitulo()).equals(CalendarUtil.getAno(tituloPessoaFisicaBase.getDataFimTitulo())) ||
				   !tituloPessoaFisica.getAreaConhecimento().getCodigoNome().equals(tituloPessoaFisicaBase.getAreaConhecimento().getCodigoNome()) ||
				   !tituloPessoaFisica.getGrauAcademico().equals(tituloPessoaFisicaBase.getGrauAcademico()) ||
				   !tituloPessoaFisica.getInstituicaoEnsino().getPais().getNmPais().equals(tituloPessoaFisicaBase.getInstituicaoEnsino().getPais().getNmPais()) ||
				   !tituloPessoaFisica.getInstituicaoEnsino().getNmPessoa().equals(tituloPessoaFisicaBase.getInstituicaoEnsino().getNmPessoa()))
				|| !tituloPessoaFisica.getInstituicaoEnsino().getPais().getNmPais().equals("Brasil");
	}
	
}
