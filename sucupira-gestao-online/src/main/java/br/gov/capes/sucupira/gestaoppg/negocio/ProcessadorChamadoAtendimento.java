package br.gov.capes.sucupira.gestaoppg.negocio;

import java.sql.SQLException;
import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.email.MailBody;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dao.ChamadoAtendimentoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ChamadoAtendimento;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoChamado;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusChamado;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoChamado;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador responsável por realizar o processamento e persistência do chamado de atendimento
 * 
 * @author Jusabe Samuel
 *
 */

@Stateless
public class ProcessadorChamadoAtendimento extends ProcessadorSucupira{

	@Inject
	private EnvioArquivoService envioArquivoService;
	/** Assunto do e-mail gerado */
	private final static String ASSUNTO_EMAIL = "Uma nova chamada de atendimento foi aberta";
	
	
	/**
	 * Cadastra um chamado de atendimento
	 * 
	 * @param chamado
	 * @throws ArqException 
	 */
	public void cadastrar(ChamadoAtendimento chamado, UsuarioSucupira usuario) throws ArqException {
		chamado.setSituacaoAtual(new SituacaoChamado());
		chamado.getSituacaoAtual().setPessoaFisica(usuario.getPessoaFisica());
		chamado.setMensagem(chamado.getCabecalho() + chamado.getMensagem());
		validate(chamado);
		chamado.setSituacaoAtual(null);
		
		TipoChamado tipo = getDao(GenericDao.class).findByPrimaryKey(chamado.getTipo());
		
		String conteudo = 	"Caro Usuário,<br><br>" +
				"Uma nova chamada de atendimento foi aberta com as seguintes informações:<br><br>" +
				"Assunto: <b>" + chamado.getAssunto() + "</b><br>" +
				"Tipo de Chamado: <b>" + tipo.getNome() + "</b><br>" +
				"Aberto por: <b>" + getUsuarioLogado().getPessoaFisica().getNmPessoa() + "</b><br>" +
				"Data: <b>" + StringUtil.formataData(new Date()) + "</b><br>" +
				"Mensagem: <b>" + chamado.getMensagem() + "</b><br>" +
				"Por favor, acesse o caminho: <b>Painel de Módulos > Gestão da Informação > Consultas e Relatórios > Chamados de Atendimento > Consultar</b> para responder a este chamado<br>";
		
		chamado.setAno(CalendarUtil.getAnoAtual());
		chamado.setNumero(getDao(ChamadoAtendimentoDao.class).getNextNumeroChamado(chamado.getAno()));
		
		save(chamado);
		
		enviarEmail(ParametroHelper.getInstance().getParametro(ParametrosGerais.EMAIL_CHAMADO), ASSUNTO_EMAIL, conteudo);
		
		SituacaoChamado situacao = new SituacaoChamado();
		situacao.setChamado(chamado);
		situacao.setDataSituacao(new Date());
		situacao.setDescricao(chamado.getMensagem());
		situacao.setSituacao(StatusChamado.ABERTO);
		situacao.setPessoaFisica(usuario.getPessoaFisica());
		
		if(chamado.getArquivo() != null && chamado.getArquivo().getNome() != null){
			long idArquivo = envioArquivoService.inserirArquivo(chamado.getArquivo(), usuario.getPessoaFisica().getId(), 
					usuario.getPessoaFisica().getNmPessoa(), TipoDocumento.ARQUIVO_ANEXO_CHAMADO);
			
			situacao.setIdDocumento(idArquivo);
		}else
			situacao.setIdDocumento(null);

		save(situacao);
		
		getGenericDao().updateField(ChamadoAtendimento.class, chamado.getId(), "ID_SITUACAO_CHAMADO_ULTIMA", situacao.getId());
	}
	
	/**
	 * Altera um chamado de atendimento
	 * 
	 * @param chamado
	 * @param usuario
	 * @throws DAOException
	 * @throws NegocioException
	 * @throws SQLException 
	 */
	public void alterar(ChamadoAtendimento chamado, UsuarioSucupira usuario) throws ArqException, NegocioException, SQLException {
		validate(chamado);
		
		/**Salvo o novo arquivo*/
		if( chamado.getArquivo()!= null &&  chamado.getArquivo().getId() == 0  && chamado.getArquivo().getNome() != null  ){
			long idArquivo = envioArquivoService.inserirArquivo(chamado.getArquivo(), usuario.getPessoaFisica().getId(), 
						usuario.getPessoaFisica().getNmPessoa(), TipoDocumento.ARQUIVO_ANEXO_CHAMADO);
			
			chamado.getSituacaoAtual().setIdDocumento(idArquivo);
		}			
		
		if( chamado.getArquivo() == null ) {
			chamado.getSituacaoAtual().setIdDocumento(null);
		}
		
		chamado.setMensagem(chamado.getCabecalho() + chamado.getMensagem());
		chamado.getSituacaoAtual().setDescricao(chamado.getMensagem());
		update(chamado.getSituacaoAtual());
		
		update(chamado);
	}

	/**
	 * Verifica se já existe um chamado igual
	 * 
	 * @param chamado
	 * @throws NegocioException
	 */
	private void validate(ChamadoAtendimento chamado) throws NegocioException {
		ChamadoAtendimento fromBanco = getDao(ChamadoAtendimentoDao.class)
				.findByPessoaAssuntoTipo(chamado.getSituacaoAtual().getPessoaFisica().getId(), chamado.getAssunto(), chamado.getTipo().getId());
		
		if(fromBanco != null && fromBanco.getId() != chamado.getId())
			throw new NegocioException(MensagensArquitetura.CAMPO_JA_INFORMADO, "Chamado");
	}

	/**
	 * Cadastra uma movimentação para o chamado indicando que o mesmo foi cancelado
	 * 
	 * @param chamado
	 * @throws DAOException
	 */
	public void cancelarChamado(ChamadoAtendimento chamado, PessoaFisica pessoaFisica) throws DAOException{
		SituacaoChamado situacao = new SituacaoChamado();
		situacao.setChamado(chamado);
		situacao.setDataSituacao(new Date());
		situacao.setDescricao("Chamada de atendimento cancelada.");
		situacao.setSituacao(StatusChamado.CANCELADO);
		situacao.setPessoaFisica(pessoaFisica);
		save(situacao);
		
		chamado.setSituacaoAtual(situacao);
		update(chamado);
	}

	/**
	 * Avisa para quem abriu o chamado que o mesmo foi lido
	 * 
	 * @param chamado
	 * @throws DAOException 
	 */
	public void avisarLeitura(ChamadoAtendimento chamado) throws DAOException {
		
		CorreioEletronico email = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(chamado.getPrimeiraSituacao().getPessoaFisica().getId());
		if(email != null){
			MailBody mailBody = new MailBody();
			
			mailBody.setEmail(email.getDsCorreioEletronico());
			mailBody.setAssunto("Chamado ("+chamado.getNumero()+") "+chamado.getAssunto());
			mailBody.setMensagem("Informamos que o chamado de número " + chamado.getNumero() + ", aberto no dia " + 
									StringUtil.formataData(chamado.getPrimeiraSituacao().getDataSituacao()) + 
								", foi lido pelo usuário " + getUsuarioLogado().getPessoaFisica().getNmPessoa() + ".");
			
			serviceEmail.send(mailBody);
		}
		save(chamado);
	}
	
	/**
	 * Avisa quem realizou o chamado de atendimento
	 * 
	 * @param chamado
	 * @throws DAOException 
	 */
	public void avisarResposta(ChamadoAtendimento chamado) throws DAOException{
		
		CorreioEletronico email = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(chamado.getPrimeiraSituacao().getPessoaFisica().getId());
		if (email != null){
			MailBody mailBody = new MailBody();
			
			mailBody.setEmail(email.getDsCorreioEletronico());
			mailBody.setAssunto("Chamado (" + chamado.getNumero()+ ") " + chamado.getAssunto());
			mailBody.setMensagem(	"Informamos que o chamado de número " + chamado.getNumero() + ", aberto no dia " + 
									StringUtil.formataData(chamado.getPrimeiraSituacao().getDataSituacao()) + 
									", foi respondido pelo usuário " + getUsuarioLogado().getPessoaFisica().getNmPessoa() + ".<br>" +
									"Para visualizar a resposta acesse no menu Chamadas de Atendimento do sistema.");
			serviceEmail.send(mailBody);
		}
		
	}

	/**
	 * Regista uma situação para o chamado com o status de respondido
	 * 
	 * @param chamado
	 * @param pessoaFisica
	 * @throws DAOException
	 */
	public void responderChamado(ChamadoAtendimento chamado, PessoaFisica pessoaFisica) throws DAOException {
		SituacaoChamado situacao = new SituacaoChamado();
		situacao.setChamado(chamado);
		situacao.setDataSituacao(new Date());
		situacao.setDescricao(chamado.getMensagem());
		situacao.setSituacao(StatusChamado.FINALIZADO);
		situacao.setPessoaFisica(pessoaFisica);
		save(situacao);
		
		chamado.setSituacaoAtual(situacao);
		update(chamado);
		avisarResposta(chamado);
	}
}
