package br.gov.capes.sucupira.ppgcoleta.negocio;

import java.util.Date;
import java.util.List;

import javax.annotation.Resource;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.ejb.TransactionManagement;
import javax.ejb.TransactionManagementType;
import javax.inject.Inject;
import javax.transaction.UserTransaction;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaSituacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.FilaProcessamento;
import br.gov.capes.sucupira.ppgcoleta.envio.coletadados.dao.DadosColetaSaverDao;
import br.gov.capes.sucupira.ppgcoleta.envio.coletadados.util.DadosPersistenciaEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.ParametrosExecutorEnvioColeta;

/**
 * Responsável por persistir os dados do envio do coleta.
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
@TransactionManagement(TransactionManagementType.BEAN)
public class ProcessadorEnvioColeta extends ProcessadorGerenciaFilaProcessamento{

	@Resource
	private UserTransaction tx;
	
	@Inject
	private DadosColetaSaverDao dadosColetaSaverDao;
	
	/**
	 * Responsável por enviar os dados do coleta. 
	 * Esse método não deve ser chamado dentro de um contexto transacional, pois ele possui a sua própria transação
	 * @param params
	 * @param dados
	 * @return
	 * @throws Exception
	 */
	@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
	public AddPrograma cadastrar(ParametrosExecutorEnvioColeta params, DadosPersistenciaEnvioColeta dados) throws Exception{
		
		try {
			tx.setTransactionTimeout(10*60);

			tx.begin();
			
			//Salva os dados do coleta no PPG_COLETA
			AddPrograma addPrograma = dadosColetaSaverDao.salvarDadosEnvioColeta(params, dados);
			
			//Atualiza a fila para processamento com sucesso
			params.getFilaProcessamento().setSituacao(FilaProcessamento.PROCESSAMENTO_CONCLUIDO);
			save(params.getFilaProcessamento());
			
			tx.commit();
			
			return addPrograma;
			
		} catch (Exception e) {
			tx.rollback();
			throw e;
		}
		
	}

	/**
	 * Responsável por atualizar a situação das solicitações de envio do coleta
	 * @param listaAddPrograma
	 * @param tipoSituacao
	 * @param observacao
	 * @param papel
	 * @throws DAOException
	 */
	public void atualizarSituacao(List<AddPrograma> listaAddPrograma, ETipoSituacaoAddPrograma tipoSituacao, String observacao, PapelPessoa papel) throws DAOException{
		for(AddPrograma addPrograma : listaAddPrograma){
			atualizarSituacao(addPrograma, tipoSituacao, observacao, papel);
		}
	}
	
	/**
	 * Responsável por atualizar a situação de uma solicitação de envio do coleta
	 * @param addPrograma
	 * @param tipoSituacao
	 * @param observacao
	 * @param papel
	 * @throws DAOException
	 */
	public void atualizarSituacao(AddPrograma addPrograma, ETipoSituacaoAddPrograma tipoSituacao, String observacao, PapelPessoa papel) throws DAOException{

		AddProgramaSituacao addProgramaSituacao = new AddProgramaSituacao();
		
		addProgramaSituacao.setIdPapelPessoa(papel.getId());
		addProgramaSituacao.setDsTipoPapel(papel.getTipoPapel().getDescricao());
		addProgramaSituacao.setNmPessoa(papel.getPessoa().getNmPessoa());
		addProgramaSituacao.setDataSituacao(new Date());
		addProgramaSituacao.setTipoSituacao(tipoSituacao.getId());
		addProgramaSituacao.setObservacao(observacao);
		addProgramaSituacao.setAddPrograma(addPrograma);

		save(addProgramaSituacao);

		//Guarda a situação anterior
		AddProgramaSituacao situacaoAnterior = addPrograma.getSituacaoAtual();
		
		addPrograma.setSituacaoAtual(addProgramaSituacao);
		
		getGenericDao().updateFields(	AddPrograma.class, 
										addPrograma.getId(), 
										new String[]{"situacaoAtual", "dsUsuarioUltimaAlteracao", "dhUltimaAlteracao"}, 
										new Object[]{addProgramaSituacao, getUsuarioLogado().getLogin(), new Date()});

		notificarCoordenador(addPrograma);
		
		if(addPrograma.getSituacaoAtual().isNegada()){
			if(situacaoAnterior.isHomologada() || situacaoAnterior.isRetornada()){ //Ou seja, o pró-reitor buliu nela, então envia email pra ele tb
				notificarProReitor(addPrograma);
			}
		}
	}

	/**
	 * Notifica o coordenador a mudança de situação
	 * @param addPrograma
	 */
	private void notificarCoordenador(AddPrograma addPrograma) {
		String emailCoordenador = getDao(CorreioEletronicoDao.class).findEmailPrincipal(addPrograma.getAddProgramaIesPrincipal().getIdPessoaCoordenador());
		notificarUsuarioMudancaSituacaoEnvio(addPrograma, "Coordenador(a) de Programa", emailCoordenador);
	}
	
	/**
	 * Notifica o pró-reitor a mudança de situação
	 * @param addPrograma
	 */
	private void notificarProReitor(AddPrograma addPrograma) {
		String emailProReitor = getDao(CorreioEletronicoDao.class).findEmailPrincipal(addPrograma.getAddProgramaIesPrincipal().getIdPessoaDirigente());
		notificarUsuarioMudancaSituacaoEnvio(addPrograma, "Pró-Reitor(a)", emailProReitor);
	}

	/**
	 * Responsável por enviar um email de notificação ao usuário
	 * @param addPrograma
	 */
	private void notificarUsuarioMudancaSituacaoEnvio(AddPrograma addPrograma, String tipoUsuario, String emailUsuario) {
		StringBuilder conteudo = new StringBuilder();
		
		conteudo.append(
				"Caro(a) "+tipoUsuario+",<br><br>" +
						"A solicitação de envio dos dados do coleta, com as seguintes informações:<br><br>" +
						"Instituição de Ensino: <b>" + addPrograma.getAddProgramaIesPrincipal().getNomeIes() + "</b><br>" +
						"Programa: <b>" + addPrograma.getNomeCodigoPrograma() + "</b><br>" +
						"Data da situação: <b>" + StringUtil.formataData(addPrograma.getSituacaoAtual().getDataSituacao()) + "</b><br>");
		
		if(ValidatorUtil.isNotEmpty(addPrograma.getSituacaoAtual().getObservacao())){
			conteudo.append("Parecer: <b>" + addPrograma.getSituacaoAtual().getObservacao() + "</b><br>");
		}
		
		conteudo.append("<br>foi analisada por <b>" + addPrograma.getSituacaoAtual().getNmPessoa() + 
						"</b>, no dia <b>" + StringUtil.formataData(addPrograma.getSituacaoAtual().getDataSituacao()) + "</b>, na qual " +
						"apresenta a situação atual de <b>" + addPrograma.getSituacaoAtual().getNomeSituacao() + "</b>.");

		if(ValidatorUtil.isNotEmpty(emailUsuario)){
			enviarEmail(emailUsuario, "Solicitação de Envio dos Dados do Coleta", conteudo.toString());
		}
	}

}