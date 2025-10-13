package br.gov.capes.sucupira.gestaoppg.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.SecretarioProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SecretarioPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador que realiza as operações de persistência relativas a Coordenador de Programa.
 * 
 * @author Thiago Adelino
 *
 */
@Stateless
public class ProcessadorCoordenadorPrograma extends ProcessadorSucupira{
	
	/** Responsável pelas consultas de coordenador de programa */
	@Inject
	private CoordenadorProgramaDao daoCoordenador;
	
	/** Responsável pelas consultas de Papel Pessoa */
	@Inject
	private PapelPessoaDao daoPapelPessoa;
	
	/** Responsável pelas consultas de Relacionamento Pessoa */
	@Inject
	private RelacionamentoPessoaDao relPessoaDao;
	
	/** Realiza a gerência de pessoas */
	@Inject
	private ServicoPessoa servico;
	
	@Inject
	private SecretarioProgramaDao secretarioProgramaDao;
	@Inject
	private InstituicaoEnsino instituicaoEnsino;
	@Inject
	private ProcessadorSecretarioPrograma processadorSecretario;
	/**
	 * Método cadastrar que recebe o coordenador
	 * 
	 * @param coordenador
	 * @throws DAOException 
	 */
	public void cadastrar(CoordenadorPrograma coordenador, InstituicaoEnsino ies) throws NegocioException, DAOException{
		
		RelacionamentoPessoa relacionamento = relPessoaDao.findRelacionamentoPessoaBySubPapelSuperPapel(  	coordenador.getPessoa().getId(), 
																											TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA, 
																											ies.getId(), 
																											TipoPapelPessoa.TIPO_PAPEL_IES,TipoRelacionamentoPessoa.COORDENADOR_PROGRAMA_GERAL);	
		
		if(!ValidatorUtil.isEmpty(relacionamento)){
			coordenador.setRelacionamento(getGenericDao().findByPrimaryKey(relacionamento));
		}
		
		validate(coordenador,ies);
			
		if(ValidatorUtil.isEmpty(relacionamento)){
			
			relacionamento = new RelacionamentoPessoa();
			relacionamento.setSubPapel(criaAlteraPapelPessoa(coordenador.getPessoa().getId(), TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA, getUsuarioLogado().getLogin()));
			relacionamento.setSuperPapel(criaAlteraPapelPessoa(ies.getId(), TipoPapelPessoa.TIPO_PAPEL_IES, getUsuarioLogado().getLogin()));
			relacionamento.setTipoRelacionamento(new TipoRelacionamentoPessoa(TipoRelacionamentoPessoa.COORDENADOR_PROGRAMA_GERAL));
			
			relacionamento.setDhUltimaAlteracao(new Date());
			relacionamento.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		}
		
		servico.ativarRelacionamento(relacionamento);
		
		coordenador.setRelacionamento(relacionamento);
		coordenador.setSituacao(CoordenadorPrograma.SIT_ATIVO);		
		coordenador.setIdPrograma(coordenador.getPrograma().getId());
		save(coordenador);
		
		enviarEmailCoordenador(coordenador);
		
		if(secretarioProgramaDao.findSecretarioProgramaByProgramaIes(coordenador.getPrograma().getId(), ies.getId(), coordenador.getPessoaFisica().getId()) != null) {
			
			SecretarioPrograma secretarioP = secretarioProgramaDao.findSecretarioProgramaByProgramaIes(coordenador.getPrograma().getId(), ies.getId(), coordenador.getPessoaFisica().getId());
			SecretarioPrograma sec = getDao(SecretarioProgramaDao.class).findByPrimaryKey(secretarioP.getId());
			
			sec.setProgramaIes(getDao(ProgramaInstituicaoEnsinoDao.class)
					.findAtivoByProgramaInstituicaoEnsino(sec.getPessoaIes().getId(), sec.getPrograma().getId()));
			
			if(sec.getFimVigencia() == null) {
				instituicaoEnsino = sec.getProgramaIes().getInstituicaoEnsino();
				sec.setFimVigencia(coordenador.getInicioVigencia());
				sec.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
				sec.setDhUltimaAlteracao(new Date());
			
				processadorSecretario.alterar(sec, instituicaoEnsino);
			}
		};
	}
	
	/**
	 * Responsável por validar as regras de negócio do coordenador
	 * 
	 * @param coordenador
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void validate(CoordenadorPrograma coordenador, InstituicaoEnsino ies)throws NegocioException, DAOException{
		
		List<CoordenadorPrograma> coordenadores = daoCoordenador.findCoordenadorByProgramaPeriodo(coordenador.getPrograma().getId(), ies.getId(), coordenador.getInicioVigencia(), coordenador.getFimVigencia(), false);
		
		for(CoordenadorPrograma coordBanco : coordenadores){
			if(coordBanco.getId() != coordenador.getId()){
				
				if(		coordBanco.getFimVigencia() == null 
					|| !CalendarUtil.descartarHoras(coordenador.getInicioVigencia()).equals(CalendarUtil.descartarHoras(coordBanco.getFimVigencia())))
					throw new NegocioException("Já existe um coordenador vigente no período informado.");
			
			}else{
				if(coordBanco.getId() != coordenador.getId() || (coordenador.getId() == 0 && coordenador.getInicioVigencia().equals(coordBanco.getInicioVigencia())))
					throw new NegocioException("Já existe um coordenador vigente no período informado.");
				
			}
		}
		
		Date dataInicioFuncionamento = getDao(CursoDao.class).findInicioFuncionamentoByIdPrograma(coordenador.getPrograma().getId());
			
		if(dataInicioFuncionamento != null && coordenador.getInicioVigencia().before(dataInicioFuncionamento))
			throw new NegocioException("A data de início da vigência não pode ser inserida, pois é anterior ao início do programa.");
		
		CoordenadorPrograma coordenadorAtual = daoCoordenador.findCoordenadorVigenteByProgramaIes(coordenador.getPrograma().getId(), ies.getId());
		if(coordenadorAtual != null && coordenadorAtual.getId() != coordenador.getId()){
			
			//Não é permitido que haja mais de um coordenador com a mesma data de fim de vigência 
			if(	   coordenadorAtual.getFimVigencia() != null 
				&& coordenador.getFimVigencia() != null 
				&& coordenadorAtual.getFimVigencia().equals(coordenador.getFimVigencia())){
					throw new NegocioException("Informe um fim de vigência maior que o fim da vigência do coordenador atual.");
			}
		}
		
		ListaMensagens erros = new ListaMensagens();
		if (!ValidatorUtil.validateRequired(coordenador.getInicioVigencia(), "Início da Vigência", erros))
			throw new NegocioException(erros);
		
		erros = new ListaMensagens();
		if(coordenador.getFimVigencia() != null && 
				!ValidatorUtil.validaOrdemTemporalDatas(CalendarUtil.descartarHoras(coordenador.getInicioVigencia()), 
													   CalendarUtil.descartarHoras(coordenador.getFimVigencia()), false, "Período de Vigência", erros))
			throw new NegocioException(erros);
	}
	
	/**
	 * Responsável por altrar um coordenador de programa
	 * 
	 * @param coordenador
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void alterar(CoordenadorPrograma coordenador, InstituicaoEnsino ies) throws NegocioException, DAOException {
		validate(coordenador,ies);
		save(coordenador);
	}
	
	public void remove(CoordenadorPrograma coordenador) throws NegocioException, DAOException {		
		servico.desativarRelacionamentoDate(coordenador.getRelacionamento().getId(), new Date(), getUsuarioLogado().getLogin());
		getGenericDao().remove(coordenador);
	}
	
	/**
	 * Método que retorna um papel pessoa existente, e caso não exista o cria
	 * 
	 * @param idPessoa
	 * @param idTipoPapelPessoa
	 * @return
	 * @throws DAOException
	 */
	private PapelPessoa criaAlteraPapelPessoa(long idPessoa, long idTipoPapelPessoa, String loginUsuario) throws DAOException{
		PapelPessoa papel = daoPapelPessoa.findPapelPessoaByPessoaTipoPapel(idPessoa, idTipoPapelPessoa);
		if(isEmpty(papel)){
			papel = new PapelPessoa();
			
			Pessoa p = new PessoaFisica();
			p.setId(idPessoa);
			papel.setPessoa(p);

			papel.setTipoPapel(new TipoPapelPessoa(idTipoPapelPessoa));
			papel.setNrVersao(1);
			
			papel.setDsUsuarioUltimaAlteracao(loginUsuario);
			papel.setDhUltimaAlteracao(new Date());
			
			servico.cadastrarPapel(papel);
		}
		return papel;
	}
	
	/**
	 * Responsável por enviar um email ao coordenador cadastrado
	 * 
	 * @param coordenador
	 * @throws DAOException
	 */
	private void enviarEmailCoordenador(CoordenadorPrograma coordenador) throws DAOException {

		Programa prog = getDao(ProgramaDao.class).findNomePrograma(coordenador.getPrograma().getId());
		
		String conteudo = 	"Caro(a) coordenador(a), \nseu perfil de coordenador de programa foi gerado na Plataforma Sucupira pelo usuário " + 
							getUsuarioLogado().getNome()+ " para o programa " +
							prog.getDescricao() + 
							". Caso não possua login de acesso, favor solicitar através do link abaixo: " +
							"\n\n" +ParametroHelper.getInstance().getParametro("sucupira.segurancaService.cadastroUsuario") + 
							"\n\nAtenciosamente, " +
							"\n\nDiretoria de Tecnologia da Informação " +
							"\nMEC/CAPES/DTI " +
							"\nCAU - Central de Atendimento ao Usuário no telefone " + ParametroHelper.getInstance().getParametro(ParametrosGerais.TELEFONE_CENTRAL_ATENDIMENTO) +
							" (abroad: "+ ParametroHelper.getInstance().getParametro(ParametrosGerais.TELEFONE_CENTRAL_ATENDIMENTO_INTERNACIONAL) +")"; 
		
		
		String emailCoordenador = getDao(CorreioEletronicoDao.class).findEmailPrincipal(coordenador.getPessoa().getId());
		if(!emailCoordenador.equals(""))
			enviarEmail(emailCoordenador, "Cadastro Coordenador Plataforma Sucupira", conteudo);
	}

	/**
	 * Finaliza as vigências dos coordenadores ativos de um programa,
	 * Colocando como dataFim  a data informada.
	 * @param programa
	 * @param dataFimVinculo
	 * @throws DAOException
	 */
	public void finalizarVigenciaAtivos(Programa programa, Date dataFimVinculo) throws DAOException {
		List<CoordenadorPrograma> coordenadores = daoCoordenador.findAtivosByPrograma(programa.getId());
		for(CoordenadorPrograma c :coordenadores){
			c.setFimVigencia(dataFimVinculo);
			if(c.getInicioVigencia().after(c.getFimVigencia())){
				c.setInicioVigencia(c.getFimVigencia());
			}
			save(c);
		}
	}
	
}