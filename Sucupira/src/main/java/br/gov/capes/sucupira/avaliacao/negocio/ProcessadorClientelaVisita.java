package br.gov.capes.sucupira.avaliacao.negocio;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dao.TelefoneDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sae.dao.ConsultasSAEDao;
import br.gov.capes.sucupira.avaliacao.dao.ClientelaVisitaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.ClientelaVisita;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por persistir e realizar as validações das regras de negócio que envolvem a
 * Clientela Visita
 * 
 * @author Taeko Elias
 *
 */
@Stateless
public class ProcessadorClientelaVisita extends ProcessadorSucupira {

	/** Responsável por realizar as validações de regra de negócio de sub diligências */
	@EJB
	private ProcessadorSubDiligencia processadorSubDiligencia;
	
	/** Responsável por realizar as consultas referentes a clientela */
	@Inject
	private ClientelaVisitaDao dao;
	
	/**
	 * Método responsável por salvar as informações referentes a clientela vista no 
	 * banco de dados
	 *   
	 * @param clientela
	 * @param diligencia
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public void cadastrar(ClientelaVisita clientela, AbstractDiligencia diligencia) throws NegocioException, DAOException, IOException, SQLException{
		
		validar(clientela);
		
		List<ClientelaVisita> clientelas = dao.findGeral(clientela.getAreaAvaliacao().getId(), 
												clientela.getInstituicao().getId(), clientela.getSubDiligencia().getId(), null,0,0, null);
		
		if (clientelas != null && !clientelas.isEmpty())
			throw new NegocioException("Uma clientela de visita já foi criada para a mesma Área de Avaliação, Instituição de Ensino e/ou Diligência selecionada.");
		
		save(clientela);
		
		clientela.getSubDiligencia().getDiligencia().setJustificativa("Diligência Incluida em Clientela de Visita.");
		processadorSubDiligencia.atualizarSituacaoSubDiligencia(clientela.getSubDiligencia(), diligencia, 
				TipoSituacaoSubDiligencia.AGUARDANDO_DEFINICAO_DATA_VISITA, Modulo.PORTAL_GESTOR_CAPES);
		
		enviarEmailConsultor(clientela, diligencia,false);
		enviarEmailCoordenadorPPG(clientela, diligencia,false);
		
	}
	
	/**
	 * Método responsável pelo retorno da clientela visita
	 * 
	 * @param clientela
	 * @param diligencia
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public void retornar(ClientelaVisita clientela, AbstractDiligencia diligencia) throws NegocioException, DAOException, IOException, SQLException{
		validar(clientela);
		
		processadorSubDiligencia.atualizarSituacaoSubDiligencia(clientela.getSubDiligencia(), diligencia, 
				TipoSituacaoSubDiligencia.AGUARDANDO_DEFINICAO_DATA_VISITA, Modulo.PORTAL_GESTOR_CAPES);
		
		enviarEmailConsultor(clientela, diligencia,false);
		enviarEmailCoordenadorPPG(clientela, diligencia,false);
	}
	
	public void alterar(ClientelaVisita clientela, AbstractDiligencia diligencia) throws NegocioException, DAOException, IOException, SQLException{
		validar(clientela);
		
		ClientelaVisita clientelaAtual = getGenericDao().findByPrimaryKey(ClientelaVisita.class, clientela.getId());
		
		if (ValidatorUtil.isEmpty(clientelaAtual))
			throw new NegocioException("Não foi possível recuperar a clientela de visita original.");
		
		SituacaoSubDiligencia sitSub = getGenericDao().findByPrimaryKey(SituacaoSubDiligencia.class, clientela.getSubDiligencia().getSituacaoSubDiligencia().getId());
		
		if (!clientela.getSubDiligencia().equals(clientelaAtual.getSubDiligencia())){
			if (!clientelaAtual.getSubDiligencia().getSituacaoSubDiligencia().getTipo().isAguardandoDefinicaoDataVisita())
				throw new NegocioException("A diligência não pode ser desassociada da clientela, pois a mesma já passou da fase de cadastro da data.");
			if (!sitSub.getTipo().isSolicitacaoAprovadaCapes())
				throw new NegocioException("A diligência selecionada não possui a situação apropriada para ser inserida em uma clientela de visita.");
			
			List<ClientelaVisita> clientelas = dao.findGeral(clientela.getAreaAvaliacao().getId(), 
					clientela.getInstituicao().getId(), clientela.getSubDiligencia().getId(), null,0,0,null);

			if (clientelas != null && !clientelas.isEmpty())
				throw new NegocioException("Uma clientela de visita já foi criada para a mesma Área de Avaliação, Instituição de Ensino e/ou Diligência selecionada.");
			
			processadorSubDiligencia.retornarSituacaoAnterior(clientelaAtual.getSubDiligencia());
			
			getGenericDao().detach(clientelaAtual);
			
			update(clientela);
			
			clientela.getSubDiligencia().getDiligencia().setJustificativa("Diligência Incluida em Clientela de Visita.");
			processadorSubDiligencia.atualizarSituacaoSubDiligencia(clientela.getSubDiligencia(), diligencia, 
					TipoSituacaoSubDiligencia.AGUARDANDO_DEFINICAO_DATA_VISITA, Modulo.GESTAO_CURSOS_NOVOS);
			
			AbstractDiligencia diligenciaAtual = getGenericDao().findByExactField(DiligenciaProposta.class, "diligencia.id", clientelaAtual.getSubDiligencia().getDiligencia().getId());
			
			List<PessoaFisica> consultoresSae = getDao(ConsultasSAEDao.class).findConsultoresByIdEvento(clientelaAtual.getIdEventoSAE());
			
			if (ValidatorUtil.isNotEmpty(consultoresSae))
				clientelaAtual.setConsultores(getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoasTipoSubPapelTipoSuperPapelTipoRelacionamento(SucupiraUtil.getIdsObjetos(consultoresSae),TipoPapelPessoa.CONSULTOR,TipoPapelPessoa.REFERENCIA_CONSULTOR,TipoRelacionamentoPessoa.CONSULTORIA));
			
			enviarEmailConsultor(clientelaAtual, diligenciaAtual,true);
			enviarEmailCoordenadorPPG(clientelaAtual, diligenciaAtual,true);
			
			enviarEmailConsultor(clientela, diligencia,false);
			enviarEmailCoordenadorPPG(clientela, diligencia,false);
			
		} else {
			if (!sitSub.getTipo().isAguardandoDefinicaoDataVisita() 
					&& !sitSub.getTipo().isAguardadoRelatorio() 
					&& !sitSub.getTipo().isPendenteHomologacaoProReitor())
				throw new NegocioException("A clientela de visita não pode ser alterada, pois a diligência associada não possui a situação apropriada para essa operação.");
			
			getGenericDao().detach(clientelaAtual);
			
			update(clientela);
			
			if (clientelaAtual.getIdEventoSAE() != clientela.getIdEventoSAE()){
				AbstractDiligencia diligenciaAtual = getGenericDao().findByExactField(DiligenciaProposta.class, "diligencia.id", clientelaAtual.getSubDiligencia().getDiligencia().getId());

				List<PessoaFisica> consultoresSae = getDao(ConsultasSAEDao.class).findConsultoresByIdEvento(clientelaAtual.getIdEventoSAE());
				
				if (ValidatorUtil.isNotEmpty(consultoresSae))
					clientelaAtual.setConsultores(getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoasTipoSubPapelTipoSuperPapelTipoRelacionamento(SucupiraUtil.getIdsObjetos(consultoresSae),TipoPapelPessoa.CONSULTOR,TipoPapelPessoa.REFERENCIA_CONSULTOR,TipoRelacionamentoPessoa.CONSULTORIA));
				
				
				enviarEmailConsultor(clientelaAtual, diligenciaAtual,true);
				
				enviarEmailConsultor(clientela, diligencia,false);
				enviarEmailCoordenadorPPG(clientela, diligencia,false);
			}
		}
		
	}
	
	public void remover(ClientelaVisita clientela) throws NegocioException, DAOException, IOException, SQLException{
		validar(clientela);
		
		AbstractDiligencia diligencia = getGenericDao().findByExactField(DiligenciaProposta.class, "diligencia.id", clientela.getSubDiligencia().getDiligencia().getId());
		SituacaoSubDiligencia sitSub = getGenericDao().findByPrimaryKey(SituacaoSubDiligencia.class, clientela.getSubDiligencia().getSituacaoSubDiligencia().getId());
		
		if (!sitSub.getTipo().isAguardandoDefinicaoDataVisita() || !diligencia.getDiligencia().isEmProcessoDiligencia())
			throw new NegocioException("A diligência "+diligencia.getDiligencia().getNumeroAno()+" associada  a clientela de visita não possui a situação apropriada para remoção.");

		processadorSubDiligencia.retornarSituacaoAnterior(clientela.getSubDiligencia());
		remove(clientela);
		

		List<PessoaFisica> consultoresSae = getDao(ConsultasSAEDao.class).findConsultoresByIdEvento(clientela.getIdEventoSAE());
		
		if (ValidatorUtil.isNotEmpty(consultoresSae))
			clientela.setConsultores(getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoasTipoSubPapelTipoSuperPapelTipoRelacionamento(SucupiraUtil.getIdsObjetos(consultoresSae),TipoPapelPessoa.CONSULTOR,TipoPapelPessoa.REFERENCIA_CONSULTOR,TipoRelacionamentoPessoa.CONSULTORIA));
		
		enviarEmailConsultor(clientela, diligencia,true);
		enviarEmailCoordenadorPPG(clientela, diligencia,true);
	}
	
	/**
	 * Método responsável pelas informações de retorno ao usuário referentes a clientela visita
	 *  
	 * @param diligencia
	 * @throws DAOException
	 */
	public void comunicarClientelaDataVisita(AbstractDiligencia diligencia) throws DAOException{
		
		ClientelaVisita clientela = dao.findClientelaVisitaByDiligencia(diligencia.getDiligencia().getId());
		
		if (clientela != null){

			List<PessoaFisica> consultoresSae = getDao(ConsultasSAEDao.class).findConsultoresByIdEvento(clientela.getIdEventoSAE());
			
			if (ValidatorUtil.isNotEmpty(consultoresSae))
				clientela.setConsultores(getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoasTipoSubPapelTipoSuperPapelTipoRelacionamento(SucupiraUtil.getIdsObjetos(consultoresSae),TipoPapelPessoa.CONSULTOR,TipoPapelPessoa.REFERENCIA_CONSULTOR,TipoRelacionamentoPessoa.CONSULTORIA));
			
			
			if (diligencia.isDiligenciaProposta()) {
				
				DiligenciaProposta diligenciaProp = (DiligenciaProposta) diligencia;
				
				if (ValidatorUtil.isNotEmpty(diligenciaProp)){
				
					PropostaPrograma prop = getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(diligenciaProp.getProposta().getId());
					
					String introConsultor = "Prezado(a) Consultor(a) de Área,<br><br> " +
							"Foi cadastrada a data de visita de uma diligência cujo o(a) sr(a). foi convocado a fazer parte da comissão.<br>";
					String introCoord = "Prezado(a) Coordenador(a) de Proposta,<br><br> " +
							"Foi cadastrada a data de visita de uma diligência cuja a proposta de curso novo do(a) sr(a). é participante.<br>";
					
					String complemento = "A visita está prevista para o dia <b>"+StringUtil.formataData(clientela.getSubDiligencia().getDataVisita())+"</b>. ";
					
					String conteudo = 
							"<br>A diligência solicitada contém as seguintes informações:<br><br>" +
							"Número/Ano: <b>" + diligencia.getDiligencia().getNumeroAno() + "</b><br> " +
							"Tipo de Diligência: <b>" + clientela.getSubDiligencia().getTipoSubDiligencia().getNome() + "</b><br>" +
							"<br> Dados da Proposta: <br>" +
							"Número/Ano da proposta: <b>" + prop.getNumeroAno() + "</b><br>" +
							"Instituição de Ensino: <b>" + prop.getIntituicaoEnsino().getInstituicao().getNmPessoa() + "</b><br>" +
							"Programa: <b>" + prop.getDescricaoPrograma() + "</b><br>" +
							"Coordenador(a): <b>" + prop.getPessoa().getNmPessoa() + "</b><br><br>";
					
					
					String complementoConsultor = "O Relatório de Visita deverá ser cadastrado na Plataforma Sucupira no Portal do Consultor > Diligência > Cadastrar Relatório de Visita.";
					
					List<Long> idsPessoa = new ArrayList<Long>();
					for (RelacionamentoPessoa rel : clientela.getConsultores()){
						idsPessoa.add(rel.getSubPapel().getPessoa().getId());
					}
					
					Map<Long, String> emailsConsultores = getDao(CorreioEletronicoDao.class).emailPrincipalContato(idsPessoa,TipoFinalidadeEndereco.CONTATO);
					
					for (RelacionamentoPessoa rel : clientela.getConsultores())
						if (emailsConsultores.get(rel.getSubPapel().getPessoa().getId()) != null)
							enviarEmail(emailsConsultores.get(rel.getSubPapel().getPessoa().getId()), "Confirmação de Data para Visita de Avaliação", introConsultor+complemento+complementoConsultor+conteudo);
					
					String emailCoord = getDao(CorreioEletronicoDao.class).findEmailPrincipal(prop.getPessoa().getId());
					enviarEmail(emailCoord, "Confirmação de Data para Visita de Avaliação", introCoord+complemento+conteudo);
				}
			
			}
		}
		
	}
	
	/**
	 * Método responsável pelo envio de email automátio ao consultor
	 * 
	 * @param clientela
	 * @param diligencia
	 * @throws DAOException 
	 */
	private void enviarEmailConsultor(ClientelaVisita clientela, AbstractDiligencia diligencia, boolean remover) throws DAOException{
		
		if (diligencia.isDiligenciaProposta()) {
			
			DiligenciaProposta diligenciaProp = (DiligenciaProposta) diligencia;
			
			if (ValidatorUtil.isNotEmpty(diligenciaProp)){
			
				PropostaPrograma prop = getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(diligenciaProp.getProposta().getId());
				
				String email = null;
				String titulo = null;
				if (!remover){
				
					String conteudo = 
							"Prezado(a) Consultor(a) de Área,<br><br>" +
							"O(A) Sr(a) foi convocado a participar da comissão que visitará a instituição de ensino de uma proposta de curso novo. " +
							"Uma diligência foi solicitada com as seguintes informações:<br><br>" +
							"Número/Ano: <b>" + diligencia.getDiligencia().getNumeroAno() + "</b><br> " +
							"Tipo de Diligência: <b>" + clientela.getSubDiligencia().getTipoSubDiligencia().getNome() + "</b><br>" +
							"<br> Dados da Proposta: <br>" +
							"Número/Ano da proposta: <b>" + prop.getNumeroAno() + "</b><br>" +
							"Instituição de Ensino: <b>" + prop.getIntituicaoEnsino().getInstituicao().getNmPessoa() + "</b><br>" +
							"Programa: <b>" + prop.getDescricaoPrograma() + "</b><br>" +
							"Coordenador(a): <b>" + prop.getPessoa().getNmPessoa() + "</b><br><br>";
					
					String complemento = 
							"Solicitamos que entre em contato com o coordenador da proposta através dos contatos abaixo, para que haja um acordo a respeito sobre a  data da visita. " +
							"Essa data deve ser cadastrada pelo coordenador da proposta com um prazo mínimo de <b>30 dias de antecedência a data da visita</b>.<br><br>";
					
					List<CorreioEletronico> emails = getDao(CorreioEletronicoDao.class).findAllCorreioEletronicoByPessoaTipoContato(prop.getPessoa().getId(), TipoFinalidadeEndereco.CONTATO, null);
					
					Collection<Telefone> telefones = getDao(TelefoneDao.class).findTelefonesByPessoa(prop.getPessoa().getId());
					String contatos = 
							"Nome: <b>"+prop.getPessoa().getNmPessoa()+"</b><br><br>";
							
					contatos += "E-mail: ";
					if(ValidatorUtil.isNotEmpty(emails)) {
					for (CorreioEletronico ce : emails){
						contatos += "<b><p style='padding-left:5px;'>"+ce.getDsCorreioEletronico()+"</p></b>";
					}
					}
					String tels = "";
					for (Telefone tel : telefones){
						if (tel.getTipoFinalidadeEndereco().getId() == TipoFinalidadeEndereco.CONTATO 
								|| tel.getTipoFinalidadeEndereco().getId() == TipoFinalidadeEndereco.COMERCIAL)
							tels += "<b><p style='padding-left:5px;'>"+tel.getDescricao()+"</p></b>";
					}
					
					if (!tels.isEmpty())
						contatos += "Telefone(s): "+tels;
					titulo = "Comunicado de Convocação para Visita de Avaliação";
					email = conteudo+complemento+contatos;
				} else {
					String conteudo = 
							"Prezado(a) Consultor(a) de Área,<br><br>" +
							"A diligência abaixo sofreu alteração e o sr. deixou de fazer parte da comissão de visita.<br><br>" +
							"Número/Ano: <b>" + diligencia.getDiligencia().getNumeroAno() + "</b><br> " +
							"Tipo de Diligência: <b>" + clientela.getSubDiligencia().getTipoSubDiligencia().getNome() + "</b><br>" +
							"<br> Dados da Proposta: <br>" +
							"Número/Ano da proposta: <b>" + prop.getNumeroAno() + "</b><br>" +
							"Instituição de Ensino: <b>" + prop.getIntituicaoEnsino().getInstituicao().getNmPessoa() + "</b><br>" +
							"Programa: <b>" + prop.getDescricaoPrograma() + "</b><br>" +
							"Coordenador(a): <b>" + prop.getPessoa().getNmPessoa() + "</b><br><br>";
					
					String complemento = 
							"Em caso de dúvidas, entre em contato com a CAPES para maiores esclarecimentos.";
				
					titulo = "Comunicado de Cancelamento na Participar de Comissão de Visita para Avaliação";
					email = conteudo+complemento;
				}
					
				List<Long> idsPessoa = new ArrayList<Long>();
				
				for (RelacionamentoPessoa rel : clientela.getConsultores()){
					idsPessoa.add(rel.getSubPapel().getPessoa().getId());
				}
				
				Map<Long, String> emailsConsultores = getDao(CorreioEletronicoDao.class).emailPrincipalContato(idsPessoa,TipoFinalidadeEndereco.CONTATO);
				
				for (RelacionamentoPessoa rel : clientela.getConsultores())
					if (emailsConsultores.get(rel.getSubPapel().getPessoa().getId()) != null)
						enviarEmail(emailsConsultores.get(rel.getSubPapel().getPessoa().getId()), titulo, email);
			}
		}
		
	}
	
	/**
	 * Método responsável pelo envio de email automátio ao coordenador de proposta
	 * 
	 * @param clientela
	 * @param diligencia
	 * @throws DAOException 
	 */
	private void enviarEmailCoordenadorPPG(ClientelaVisita clientela, AbstractDiligencia diligencia,boolean remover) throws DAOException{
		if (diligencia.isDiligenciaProposta()) {
			
			DiligenciaProposta diligenciaProp = (DiligenciaProposta) diligencia;
			
			if (ValidatorUtil.isNotEmpty(diligenciaProp)){
			
				PropostaPrograma prop = getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(diligenciaProp.getProposta().getId());

				String emailCoord = getDao(CorreioEletronicoDao.class).findEmailPrincipal(prop.getPessoa().getId());
				
				String email = null;
				String titulo = null;
				
				if (!remover){
					String conteudo = 
							"Prezado(a) Coordenador(a) de Proposta,<br><br>" +
							"Uma comissão formada por consultores de área visitará a instituição de ensino de sua proposta de curso novo. " +
							"Uma diligência foi solicitada com as seguintes informações:<br><br>" +
							"Número/Ano: <b>" + diligencia.getDiligencia().getNumeroAno() + "</b><br> " +
							"Tipo de Diligência: <b>" + clientela.getSubDiligencia().getTipoSubDiligencia().getNome() + "</b><br>" +
							"<br> Dados da Proposta: <br>" +
							"Número/Ano da proposta: <b>" + prop.getNumeroAno() + "</b><br>" +
							"Instituição de Ensino: <b>" + prop.getIntituicaoEnsino().getInstituicao().getNmPessoa() + "</b><br>" +
							"Programa: <b>" + prop.getDescricaoPrograma() + "</b><br>" +
							"Coordenador(a): <b>" + prop.getPessoa().getNmPessoa() + "</b><br><br>";
					
					String complemento = 
							"Solicitamos que entre em contato com os consultores através dos contatos abaixo, para que haja um acordo com respeito a data da visita. " +
							"Essa data deve ser cadastrada pelo sr(a). com um prazo mínimo de <b>30 dias de antecedência a data da visita</b>.<br> " +
							"O Cadastro é realizado no portal público 'Minhas Propostas', na aba 'Diligência'. <br><br>";
					
					List<Long> idsPessoa = new ArrayList<Long>();
					
					for (RelacionamentoPessoa rel : clientela.getConsultores()){
						idsPessoa.add(rel.getSubPapel().getPessoa().getId());
					}
					
					Map<Long, String> emails = getDao(CorreioEletronicoDao.class).emailPrincipalContato(idsPessoa,TipoFinalidadeEndereco.CONTATO);
					
					List<Long> tipos = new ArrayList<Long>();
					tipos.add(TipoFinalidadeEndereco.COMERCIAL);
					tipos.add(TipoFinalidadeEndereco.CONTATO);
					
					Map<Long, Telefone> telefones = getDao(TelefoneDao.class).findTelefonesByPessoaJuridicas(idsPessoa,false,TipoFinalidadeEndereco.COMERCIAL,TipoFinalidadeEndereco.CONTATO);
					
					String contatos = "";
					for (RelacionamentoPessoa rel : clientela.getConsultores()) {
						
						contatos += "Nome: <b>"+rel.getSubPapel().getPessoa().getNmPessoa()+"</b><br><br>";
						
						if (emails.get(rel.getSubPapel().getPessoa().getId()) != null){
							contatos += "E-mail: ";
							contatos += "<b><p style='padding-left:5px;'>"+emails.get(rel.getSubPapel().getPessoa().getId())+"</p></b>";
						}
						
						if (telefones.get(rel.getSubPapel().getPessoa().getId()) != null){
							contatos += "Telefone(s): ";
							contatos += "<b><p style='padding-left:5px;'>"+telefones.get(rel.getSubPapel().getPessoa().getId()).getDescricao()+"</p></b>";
						}
						contatos += "<br>";
					}
					
					titulo = "Comunicado de Convocação para Visita de Avaliação";
					email = conteudo+complemento+contatos;
				} else {
					String conteudo = 
							"Prezado(a) Coordenador(a) de Proposta,<br><br>" +
							"Uma diligência solicitada para sua proposta sofreu alteração e a visita será reagendada em um momento mais oportuno. " +
							"Aguarde o recebimento de novo e-mail confirmando a próxima comissão de visita.<br>" +
							"A diligência em questão apresenta as seguintes informações:<br><br>" +
							"Número/Ano: <b>" + diligencia.getDiligencia().getNumeroAno() + "</b><br> " +
							"Tipo de Diligência: <b>" + clientela.getSubDiligencia().getTipoSubDiligencia().getNome() + "</b><br>" +
							"<br> Dados da Proposta: <br>" +
							"Número/Ano da proposta: <b>" + prop.getNumeroAno() + "</b><br>" +
							"Instituição de Ensino: <b>" + prop.getIntituicaoEnsino().getInstituicao().getNmPessoa() + "</b><br>" +
							"Programa: <b>" + prop.getDescricaoPrograma() + "</b><br>" +
							"Coordenador(a): <b>" + prop.getPessoa().getNmPessoa() + "</b><br><br>";
					
					String complemento = 
							"Em caso de dúvidas, entre em contato com a CAPES para maiores esclarecimentos.";
				
					titulo = "Comunicado de Cancelamento da Visita para Avaliação";
					email = conteudo+complemento;
				}
				
				enviarEmail(emailCoord, titulo, email);
				
			}
		}
	}
	
	/**
	 * Método responsável pela validação dos campos referentes ao clientela visita
	 * 
	 * @param clientela
	 * @throws NegocioException
	 */
	private void validar(ClientelaVisita clientela) throws NegocioException{
		
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (clientela != null) {
		
			if (ValidatorUtil.isEmpty(clientela.getAreaAvaliacao()))
				lista.addErro("É necessário informar uma Área de Avaliação para concluir o cadastro da clientela.");
			
			if (ValidatorUtil.isEmpty(clientela.getInstituicao()))
				lista.addErro("É necessário informar uma Instituição de Ensino para concluir o cadastro da clientela.");
			
			if (ValidatorUtil.isEmpty(clientela.getSubDiligencia()))
				lista.addErro("É necessário selecionar uma Diligência para concluir o cadastro da clientela.");
			else {
				if (!clientela.getSubDiligencia().getTipoSubDiligencia().isSubDiligenciaVisita())
					lista.addErro("É necessário selecionar uma diligência do tipo visita para concluir o cadastro da clientela.");
			}
			
		} else {
			lista.addErro("Não é possível recuperar as informações da clientela.");
		}
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
}
