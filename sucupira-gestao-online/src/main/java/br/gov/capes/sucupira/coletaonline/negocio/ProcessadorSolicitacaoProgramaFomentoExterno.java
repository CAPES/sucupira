package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.sucupira.coletaonline.dao.SolicitacaoProgramaFomentoExternoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.InteressadoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.InteressadoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorSolicitacao;

/**
 * Responsável por realizar as validações das regras de negócio que envolvem as
 * solicitações do programa formento externo
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorSolicitacaoProgramaFomentoExterno
		extends ProcessadorSolicitacao<SolicitacaoProgramaFomentoExterno> {

	/**
	 * Responsável pelas consultas referente a solicitação de programa de
	 * fomento externo
	 */
	@Inject
	private SolicitacaoProgramaFomentoExternoDao solicitacaoProgFormentoDao;

	/** Responsável pelas consultas referente a Pessoa */
	@Inject
	private PessoaDao pessoaDao;

	/** Realiza as validações de regra de programa de fomento externo */
	@Inject
	private ProcessadorProgramaFomentoExterno processadorProgFomentoExterno;

	/**
	 * Método responsável por realizar a alteração de
	 * {@link SolicitacaoProgramaFomentoExterno}
	 * 
	 * @param solicitacaoProgramaFomentoExterno
	 * @throws DAOException
	 */
	public void alterarSolicitacaoProgramaFomentoExterno(
			SolicitacaoProgramaFomentoExterno solicitacaoProgramaFomentoExterno) throws DAOException {

		update(solicitacaoProgramaFomentoExterno);
	}

	/**
	 * Método responsável pela solicitação de
	 * {@link SolicitacaoProgramaFomentoExterno}
	 */
	public void solicitar(SolicitacaoProgramaFomentoExterno solicitacao) throws DAOException, NegocioException {

		solicitacao.getSolicitacao().setTipo(getGenericDao().findByPrimaryKey(TipoSolicitacao.class,
				TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO));

		SolicitacaoProgramaFomentoExterno testeExistencia = solicitacaoProgFormentoDao
				.findSolicitacaoProgFomentoExistente(solicitacao.getNmProgramaExterno(),
						solicitacao.getFinanciador().getId());

		solicitacao.getSolicitacao().setDataSolicitacao(new Date());
		solicitacao.getSolicitacao().setObservacao(solicitacao.getSolicitacao().getDescricao());

		if (testeExistencia != null) {
			solicitacao.getSolicitacao().setId(testeExistencia.getSolicitacao().getId());

			if (getDao(InteressadoSolicitacaoDao.class).existeInteressado(solicitacao.getSolicitacao().getId(),
					solicitacao.getSolicitacao().getRelacionamento().getId())) {
				throw new NegocioException(
						"O interesse deste programa ou instituição de ensino nesta solicitação já foi contabilizada e enviada para a CAPES.");
			}

			InteressadoSolicitacao interessado = registrarInteressado(solicitacao.getSolicitacao());
			if (solicitacao.getInteressados() == null) {
				solicitacao.setInteressados(new ArrayList<InteressadoSolicitacao>());
				solicitacao.getInteressados().add(interessado);
			}
		} else {

			solicitacao.getSolicitacao().setNumero(
					processadorSequencial.gerarProximoNumeroSequencial(solicitacao.getSolicitacao().getTipo()));
			solicitacao.getSolicitacao().setAno(CalendarUtil.getAnoAtual());
			save(solicitacao.getSolicitacao());
			save(solicitacao);

			// Alteração solicitada. Não deve mais passar pelo portal do
			// pro-reitor e sim ir direto para a capes.
			// alterarStatus(solicitacao.getSolicitacao(),
			// StatusSolicitacao.ENVIADA);
			alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.AUTORIZADA);
		}
	}

	/**
	 * Responsável por reenviar uma {@link SolicitacaoProgramaFomentoExterno} de
	 * descredenciamento através do coordenador de programa
	 * 
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void reEnviar(SolicitacaoProgramaFomentoExterno solicitacao) throws NegocioException, DAOException {
		String justificativa = solicitacao.getSolicitacao().getDescricao();
		String usuario = solicitacao.getSolicitacao().getUsuarioUltimaAlteracao();

		solicitacao.getSolicitacao().setObservacao(solicitacao.getSolicitacao().getDescricao());
		solicitacao.getSolicitacao().setDescricao(justificativa);
		solicitacao.getSolicitacao().setUsuarioUltimaAlteracao(usuario);

		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.AUTORIZADA);
		getGenericDao().clearSession();

		update(solicitacao.getSolicitacao());

		update(solicitacao);
	}

	/**
	 * Método responsável pela homologação
	 * {@link SolicitacaoProgramaFomentoExterno}
	 */
	public void homologar(SolicitacaoProgramaFomentoExterno solicitacao) throws NegocioException, DAOException {

		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.HOMOLOGADA);

		update(solicitacao);

		ProgramaFomentoExterno programaFomentoExterno = new ProgramaFomentoExterno();

		programaFomentoExterno.setNmProgramaExterno(solicitacao.getNmProgramaExterno());
		programaFomentoExterno.setSgProgramaExterno(solicitacao.getSgProgramaExterno());
		programaFomentoExterno.setFinanciador(solicitacao.getFinanciador());
		programaFomentoExterno.setDataInicio(new Date());
		programaFomentoExterno.setSolicitacao(solicitacao);

		processadorProgFomentoExterno.salvarProgramaFomentoExterno(programaFomentoExterno);

		notificarUsuario(solicitacao);
	}

	/**
	 * Método responsável pelo retorno {@link SolicitacaoProgramaFomentoExterno}
	 */
	public void retornar(SolicitacaoProgramaFomentoExterno solicitacao) throws NegocioException, DAOException {
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.RETORNADA);
		notificarUsuario(solicitacao);
	}

	/**
	 * Método responsável pela recusa de
	 * {@link SolicitacaoProgramaFomentoExterno}
	 */
	public void recusar(SolicitacaoProgramaFomentoExterno solicitacao) throws NegocioException, DAOException {
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.RECUSADA);
		notificarUsuario(solicitacao);
	}

	/**
	 * Método responsável pelo o autorizo de
	 * {@link SolicitacaoProgramaFomentoExterno}
	 */
	public void autorizar(SolicitacaoProgramaFomentoExterno solicitacao) throws NegocioException, DAOException {
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.AUTORIZADA);
		notificarUsuario(solicitacao);
	}

	/**
	 * Responsável por enviar um email de notificação.
	 * 
	 * @param solicitacaoPrograma
	 * @throws DAOException
	 */
	protected void notificarUsuario(SolicitacaoProgramaFomentoExterno solicitacaoPrograma) throws DAOException{
		SolicitacaoCoordenador solicitacao = solicitacaoPrograma.getSolicitacao();
		
		String conteudo = "";		
		
		if(solicitacaoPrograma.getSolicitacao().getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
			conteudo =	"Caro Coordenador de Programa,<br><br>" +
					"Sua solicitação de cadastro de programa fomento externo, com os seguintes dados:<br><br>" +
					"Instituição de Ensino: <b>" + solicitacao.getIes().getNmPessoa() + "</b><br>" +
					"Programa: <b>" + solicitacao.getPrograma().getDescricao() + "</b><br>" +
					"Financiador: <b>" + solicitacaoPrograma.getFinanciador().getPessoa().getNmPessoa() + "</b><br>" +
					"Programa Fomento Externo: <b>" + solicitacaoPrograma.getNmProgramaExterno() + "</b><br>" +
					"Sigla: <b>" + solicitacaoPrograma.getSgProgramaExterno() + "</b><br>" +
					"Data da Solicitação: <b>" + StringUtil.formataData(solicitacao.getDataSolicitacao()) + "</b><br>" +
					"Justificativa: <b>" + solicitacao.getDescricao() + "</b><br><br>" +
					"foi analisada por <b>" + pessoaDao.findNomeByIdentificador(solicitacao.getUsuarioUltimaAlteracao()) + 
					"</b>, no dia <b>" + StringUtil.formataData(new Date()) + "</b>, na qual " +
					"apresenta a situação atual de <b>" + solicitacao.getStatus().getDescricao() + "</b>.<br>" +
					"Parecer: <b>" + solicitacao.getObservacao() + "</b>";
			
		} else {
			
			conteudo = "Caro Pró-Reitor,<br><br>" +
					"Sua solicitação de cadastro de programa fomento externo, com os seguintes dados:<br><br>" +
					"Instituição de Ensino: <b>" + solicitacao.getIes().getNmPessoa() + "</b><br>" +					
					"Financiador: <b>" + solicitacaoPrograma.getFinanciador().getPessoa().getNmPessoa() + "</b><br>" +
					"Programa Fomento Externo: <b>" + solicitacaoPrograma.getNmProgramaExterno() + "</b><br>" +
					"Sigla: <b>" + solicitacaoPrograma.getSgProgramaExterno() + "</b><br>" +
					"Data da Solicitação: <b>" + StringUtil.formataData(solicitacao.getDataSolicitacao()) + "</b><br>" +
					"Justificativa: <b>" + solicitacao.getDescricao() + "</b><br><br>" +
					"foi analisada por <b>" + pessoaDao.findNomeByIdentificador(solicitacao.getUsuarioUltimaAlteracao()) + 
					"</b>, no dia <b>" + StringUtil.formataData(new Date()) + "</b>, na qual " +
					"apresenta a situação atual de <b>" + solicitacao.getStatus().getDescricao() + "</b>.<br>" +
					"Parecer: <b>" + solicitacao.getObservacao() + "</b>";
			
		}
		
		CorreioEletronico ce = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(solicitacaoPrograma.getSolicitacao().getRelacionamento().getSubPapel().getPessoa().getId());
		String contatos = ce.getDsCorreioEletronico();		
		
		if(solicitacaoPrograma.getInteressados() != null && !solicitacaoPrograma.getInteressados().isEmpty())
			for(InteressadoSolicitacao i : solicitacaoPrograma.getInteressados())
				contatos += "; " + i.getEmail();	
		
		enviarEmail(contatos, "Solicitação de Cadastro de Programa Fomento Externo", conteudo);
	}

	public void sincronizaPostgres(ProgramaFomentoExterno pfe) {

	}

}
