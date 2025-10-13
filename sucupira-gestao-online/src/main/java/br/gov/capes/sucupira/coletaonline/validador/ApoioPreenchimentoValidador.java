package br.gov.capes.sucupira.coletaonline.validador;

import java.util.Date;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.comum.ppg_avaliacao.adapter.dao.IContextoRelacionamentoDao;
import br.gov.capes.corporativo.dao.CoordenacaoAreaDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.validador.PessoaFisicaValidador;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dao.SecretarioProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.SecretarioPrograma;

@Named
public class ApoioPreenchimentoValidador {
	
	@Inject
	private SecretarioProgramaDao daoSecretario;
	
	@Inject
	private CoordenadorProgramaDao coordenadorProgramaDao;
	
	@Inject
	private ProReitorDao proReitorDao;
	
	@Inject
	private CoordenacaoAreaDao coordenacaoDao;
	
	@Inject
	private PessoaDao pessoaDao;
	
	@Inject
	private CursoDao cursoDao;
	
	@Inject
	private PessoaFisicaValidador validadorPessoa;

	public void validaCadastro(SecretarioPrograma secretario, PessoaFisica pessoaFisica, InstituicaoEnsino ies) throws NegocioException, DAOException {
		
		validaIes(ies);
		
		validadorPessoa.validaCadastroSemAbreviatura(pessoaFisica);
		
		validateDataVigencia(secretario);
		
		List<SecretarioPrograma> secretarios = daoSecretario.findSecretarioByPrograma(secretario.getPrograma().getId(), false);
		
		long idPessoa = secretario.getRelacionamento().getSubPapel().getPessoaFisica().getId();
		
		if(!ValidatorUtil.isEmpty(idPessoa)) {
			CoordenadorPrograma  coordenador = coordenadorProgramaDao.findCoordenadorProgramaVigenteByPessoa(idPessoa);
			if(!ValidatorUtil.isEmpty(coordenador))
				throw new NegocioException("Não é possível cadastrar coordenador de programa como Apoio ao Preenchimento.");
			
			RelacionamentoPessoa proReitor = proReitorDao.findByPessoa(idPessoa);
			
			if(!ValidatorUtil.isEmpty(proReitor))
				throw new NegocioException("Não é possível cadastrar pró-reitor como Apoio ao Preenchimento.");
			
			if(pessoaDao.isSociedadeCientifica(idPessoa))
				throw new NegocioException("Não é possível cadastrar Dirigente de Sociedade Científica como Apoio ao Preenchimento.");
			
			if(pessoaDao.isGestorDav(idPessoa)) 
				throw new NegocioException("Não é possível cadastrar Gestor DAV como Apoio ao Preenchimento.");
			
			IContextoRelacionamentoDao papelConsultor = FacadeFabricaDao.getFabricaAvaliacao().getContextoRelacionamentoDao();
			
			if(papelConsultor.isConsultor(idPessoa,null,null))
				throw new NegocioException("Não é possível cadastrar Consultor como Apoio ao Preenchimento.");
			
			boolean papelCoordArea = coordenacaoDao.isCordenadorArea(idPessoa);
			
			if(papelCoordArea)
				throw new NegocioException("Não é possível cadastrar Coordenador de Área como Apoio ao Preenchimento.");
			
			for(SecretarioPrograma secretarioBanco : secretarios) {
				boolean isIgualPessoa = secretarioBanco.getPessoa().getId() == secretario.getRelacionamento().getSubPapel().getPessoaFisica().getId();
				if(isIgualPessoa) {
					throw new NegocioException("Apoio ao Preenchimento já está associado ao programa.");							
				}
			}
			
		}
	}

	public void validaIes(InstituicaoEnsino ies) throws NegocioException {
		if(ValidatorUtil.isEmpty(ies))
			throw new NegocioException(MensagensArquitetura.CAMPO_OBRIGATORIO, "Instituição de Ensino Superior");
	}
	
	public void validateDataVigencia(SecretarioPrograma secretario) throws NegocioException {
		Date dataInicioFuncionamento = cursoDao.findInicioFuncionamentoByIdPrograma(secretario.getPrograma().getId());
		Date inicioVigencia = secretario.getInicioVigencia();
		
		ListaMensagens erros = new ListaMensagens();
		
		if(inicioVigencia != null && dataInicioFuncionamento != null && inicioVigencia.before(dataInicioFuncionamento))
			erros.addErro("A data de início da vigência não pode ser inserida, pois é anterior ao início do programa.");

		if(ValidatorUtil.isEmpty(secretario.getInicioVigencia()))
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Início da Vigência");
		
		if(ValidatorUtil.isNotEmpty(secretario.getInicioVigencia()) && ValidatorUtil.isNotEmpty(secretario.getFimVigencia())) {
			ValidatorUtil.validaOrdemTemporalDatas(CalendarUtil.descartarHoras(secretario.getInicioVigencia()), 
					CalendarUtil.descartarHoras(secretario.getFimVigencia()), false, "Período de Vigência", erros);
		}
			
		if(!erros.isEmpty())
			throw new NegocioException(erros);
			   	
	}
}
