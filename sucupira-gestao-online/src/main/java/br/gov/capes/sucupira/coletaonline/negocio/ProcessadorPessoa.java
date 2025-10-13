package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.ejb.Asynchronous;
import javax.ejb.EJBException;
import javax.inject.Inject;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.ServiceException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.seguranca.dominio.Usuario;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.exceptions.FalhaDeValidacao;
import br.gov.capes.cadastropessoas.exceptions.FalhaDominio;
import br.gov.capes.cadastropessoas.exceptions.MensagemErro;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EPrincipalFinalidade;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoOrientadorDao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.BancaExaminadora;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoOrientador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.webservice.lattes.ServiceCurriculoLattes;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve Pessoa Física
 * 
 * @author Mário Melo
 *
 */
public class ProcessadorPessoa extends ProcessadorSucupira{
	
	/** Representa a gerência de pessoas */
	@Inject
	protected ServicoPessoa servicoPessoa;
	
	@Inject
	private ServiceCurriculoLattes serviceLattes;
	
	@Inject
	private IdentificadorRegistradoDao identificadorRegistradoDao;

	@Inject
    private CorreioEletronicoDao correioEletronicoDao;

	@Inject
    private EnderecoFisicoDao enderecoFisicoDao;
	
	/**
	 * Responsável por validar e atualizar os emails de {@link PessoaFisica}
	 * 
	 * @param pessoaFisica
	 * @param correioEletronico
	 */
	protected void atualizarEmails(PessoaFisica pessoaFisica, CorreioEletronico correioEletronico){
		if(correioEletronico != null){
			
			CorreioEletronico emailBase = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoaDs(pessoaFisica.getId(), 
					correioEletronico.getDsCorreioEletronico());
			
			if (ValidatorUtil.isNotEmpty(emailBase)) 
				correioEletronico = emailBase;
			
			if(correioEletronico.getId() == 0){
				correioEletronico.setEmailPrincipal(true);
				correioEletronico.setInPrincipalFinalidade(EPrincipalFinalidade.SIM.getCodigo());
				correioEletronico.setDhUltimaAlteracao(new Date());
				correioEletronico.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			}
			
			if(correioEletronico.getFinalidadeEndereco() == null){
				correioEletronico.setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.CONTATO));
			}
			
			if(correioEletronico.getPessoa() == null){
				correioEletronico.setPessoa(pessoaFisica);
			}
			
			if(pessoaFisica.getEmails() == null){
				pessoaFisica.setEmails(new ArrayList<CorreioEletronico>());
			}
			
			List<CorreioEletronico> emailsExistente = correioEletronicoDao.findAllCorreioEletronicoByPessoaTipoContato(pessoaFisica.getId(),0, null);
			
			if(emailsExistente.isEmpty()){
				emailsExistente.add(correioEletronico);
			}else{
				
				CorreioEletronico correioIgualDescricao_e_Finalidade = null;
				for(CorreioEletronico e : emailsExistente){
					if(e.getFinalidadeEndereco().equals(correioEletronico.getFinalidadeEndereco())){
						if(e.getDsCorreioEletronico().trim().equalsIgnoreCase(correioEletronico.getDsCorreioEletronico().trim())){
							e.setEmailPrincipal(true);
							e.setInPrincipalFinalidade(EPrincipalFinalidade.SIM.getCodigo());
							correioIgualDescricao_e_Finalidade = e;
						}else{
							e.setEmailPrincipal(false);
							e.setInPrincipalFinalidade(EPrincipalFinalidade.NAO.getCodigo());
						}
					}
				}
				
				CorreioEletronico correioIgualId = null;
				for(CorreioEletronico e : emailsExistente){
					if(correioEletronico.getId() == e.getId()){
						correioIgualId = e;
						break;
					}
				}
				
				if(correioIgualDescricao_e_Finalidade == null){
					
					//Se não existe por ID e não tem pela descrição, então adiciona um novo
					if(correioIgualId == null){
						emailsExistente.add(correioEletronico);
					}else{
						//Caso contrário atualiza o correio com ID existente
						correioIgualId.setEmailPrincipal(true);
						correioIgualId.setInPrincipalFinalidade(EPrincipalFinalidade.SIM.getCodigo());
						correioIgualId.setDsCorreioEletronico(correioEletronico.getDsCorreioEletronico());
					}
				}else{
					//Se existe com descrição igual e ID diferente, então remove o correio com ID de origem.
					if(correioIgualId != null && correioIgualId.getId() != correioIgualDescricao_e_Finalidade.getId()){
						emailsExistente.remove(correioIgualId);
					}
				}
				
			}
			
			pessoaFisica.setEmails(emailsExistente);
			pessoaFisica.setCorreioEletronico(correioEletronico);
			
		}
	}
	
	
	/**
	 * Responsável por validar e atualizar os emails de {@link PessoaFisica}
	 * 
	 * @param pessoaFisica
	 * @param correioEletronico
	 */
	protected void atualizarEndereco(List<EnderecoFisico> enderecos, Programa programa){

		
		String CEPPadrao = "00000000";
		
		String cep = null;
		
		if(enderecos != null){
			for(EnderecoFisico e : enderecos){
				if(e.getNrCep() == null || e.getNrCep().trim().isEmpty()){
					if(cep == null){
						List<String> ceps = enderecoFisicoDao.findCEPByPrograma(programa.getId());
						
						if(ValidatorUtil.isNotEmpty(ceps)){
							cep = ceps.get(0);
						}else{
							cep = CEPPadrao;
						}
					}
					e.setNrCep(cep);
				}
			}
		}
	}
	
	/**
	 * Responsável por atualizar todas as referências do docente
	 * @param idRelacionamentoAntigo
	 * @param idRelacionamentoNovo
	 * @param idPrograma
	 * @param idDiscente
	 * @param idDocente
	 * @param idParticipante
	 * @throws DAOException
	 */
	protected void atualizarReferenciasPrograma(long idRelacionamentoAntigo, long idRelacionamentoNovo, long idPrograma, long idDiscente, long idDocente, long idParticipante, long idPosDoc) throws DAOException {
		
		//é obrigatório a passagem do programa
		if(idPrograma <= 0)
			throw new DAOException("É necessário informar o programa para que seja possível atualizar as suas referências.");
		
		if(idRelacionamentoAntigo > 0 && idRelacionamentoNovo > 0 && idRelacionamentoAntigo != idRelacionamentoNovo) {

			RelacionamentoPessoa novoRelacionamento = new RelacionamentoPessoa(idRelacionamentoNovo);
			
			//Turmas
			List<DocenteTurma> docentesTurma = getDao(DocenteTurmaDao.class).findByRelacionamentoPrograma(idRelacionamentoAntigo, idPrograma, idDiscente, idDocente, idParticipante, idPosDoc);
			for(DocenteTurma dt : docentesTurma) {
				dt.setRelacionamento(novoRelacionamento);
				update(dt);
			}					
			
			//Orientações
			List<Orientacao> orientacoes = null;
			if(idDocente > 0 || idParticipante > 0)
				orientacoes = getDao(OrientacaoDao.class).findByRelacionamentoPrograma(idRelacionamentoAntigo, 0, idPrograma);
			else if(idDiscente > 0)
				orientacoes = getDao(OrientacaoDao.class).findByRelacionamentoPrograma(0, idRelacionamentoAntigo, idPrograma);
			for(Orientacao o : orientacoes) {
				if(idDocente > 0 || idParticipante > 0)
					o.setRelacionamentoOrientador(novoRelacionamento);
				else if (idDiscente > 0)
					o.setRelacionamentoDiscente(novoRelacionamento);
				update(o);
				genericDao.detach(o);
			}					

			//Autores
			List<AutorProducao> autores = getDao(AutorProducaoDao.class).findByRelacionamentoPrograma(idRelacionamentoAntigo, idPrograma);
			for(AutorProducao a : autores) {
				a.setRelacionamento(novoRelacionamento);
				update(a);
			}					
			
			//Membro de Projeto
			List<MembroProjeto> membrosProjeto = getDao(MembroProjetoDao.class).findByCategoriaPrograma(idDiscente, idDocente, idParticipante, idPosDoc, 0);
			for(MembroProjeto mp : membrosProjeto) {
				mp.setRelacionamento(novoRelacionamento);
				update(mp);
			}					
			
			//Banca Examinadora
			List<BancaExaminadora> membrosBanca = getDao(BancaExaminadoraDao.class).findByCategoriaPrograma(idDiscente, idDocente, idParticipante, idPosDoc);
			for(BancaExaminadora be : membrosBanca) {
				be.setRelacionamentoPessoa(novoRelacionamento);
				update(be);
			}
			
			//Trabalho de Conclusao				
			List<TrabalhoConclusaoOrientador> orientacoesTrabalho = getDao(TrabalhoConclusaoOrientadorDao.class).findByRelacionamentoPrograma(idRelacionamentoAntigo, idPrograma);
			for(TrabalhoConclusaoOrientador tco : orientacoesTrabalho) {
				tco.setRelacionamentoPessoa(novoRelacionamento);
				update(tco);
			}					
		}
	}
	
	/**
	 * Método responsável por fechar os vinculos das pessoas pelo sistema
	 * @param idDiscente
	 * @param idDocente
	 * @param idParticipanteExterno
	 * @param dtFimVinculo
	 * @throws DAOException
	 */
	public void fecharVinculos(long idDiscente, long idDocente, long idParticipanteExterno, long idPosDoc, Date dtFimVinculo) throws DAOException{
		
		fecharVinculoProjetoPesquisa(idDiscente, idDocente, idParticipanteExterno, idPosDoc, dtFimVinculo);
		
	}

	/**
	 * Responsável por fechar os vinculos de projeto de pesquisa
	 * @param idDiscente
	 * @param idDocente
	 * @param idParticipanteExterno
	 * @param dtFimVinculo
	 * @throws DAOException
	 */
	private void fecharVinculoProjetoPesquisa(long idDiscente, long idDocente, long idParticipanteExterno, long idPosDoc, Date dtFimVinculo) throws DAOException {
		List<MembroProjeto> membros = getDao(MembroProjetoDao.class).findByCategoriaPrograma(idDiscente, idDocente, idParticipanteExterno, idPosDoc, 0);
		
		if(isNotEmpty(membros)){
			for(MembroProjeto m : membros){
				if(isEmpty(m.getDataFim()) || !CalendarUtil.isOrdemTemporal(m.getDataFim(), dtFimVinculo, true)){
					m.setDataFim(dtFimVinculo);
					
					if(!CalendarUtil.isOrdemTemporal(m.getDataInicio(), m.getDataFim(), true))
						m.setDataInicio(m.getDataFim());
					
					update(m);
				}
			}
		}
	}
	
	/**
	 * Cria um identificador Lattes para a pessoa caso não exista no banco
	 * @param idPessoa
	 * @param usuarioLogado
	 * @throws ServiceException 
	 */
	@Asynchronous
	public void asynchInsertIdentLattesSeNaoExistir(long idPessoa, Usuario usuarioLogado) throws ServiceException {
		
		IdentificadorRegistrado identLattes = identificadorRegistradoDao.findByPessoaTipoIdentificador(idPessoa, TipoIdentificadorRegistrado.LATTES);
		if(identLattes == null){
			
			IdentificadorRegistrado cpf = identificadorRegistradoDao.findByPessoaTipoIdentificador(idPessoa, TipoIdentificadorRegistrado.CPF);
			if(cpf != null){
				
				String idLattes = serviceLattes.getService().getIdentificadorCNPq(cpf.getNumeroIdentificadorRegistrado());
				if(ValidatorUtil.isNotEmpty(idLattes)){
					identLattes = new IdentificadorRegistrado();
					identLattes.setNumeroIdentificadorRegistrado(idLattes);
					identLattes.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.LATTES));
					identLattes.setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
					identLattes.setPessoa(cpf.getPessoa());
					identLattes.setDsUsuarioUltimaAlteracao(usuarioLogado.getLogin());
					identLattes.setDhUltimaAlteracao(new Date());
					servicoPessoa.cadastrarIdentificadorRegistrado(identLattes, usuarioLogado);
				}
				
			}
			
		}
			
	}
	
	public ListaMensagemNegocio extractCadastroPessoasError(Exception e) {
		ListaMensagemNegocio error = new ListaMensagemNegocio();
		if (e instanceof FalhaDeValidacao) {
			FalhaDeValidacao fv = (FalhaDeValidacao) e;
			
			if (ValidatorUtil.isNotEmpty(fv.getMensagensErro())) {				
				for (MensagemErro message : fv.getMensagensErro()) {						
					error.addErro(message.getCampo()+": "+message.getMensagem());
				}
			}
		} else if (e instanceof FalhaDominio) {
			try {
				ObjectMapper mapper = new ObjectMapper();
				List<Map<String,Object>> messages = mapper.readValue(e.getMessage(), new TypeReference<List<Map<String,Object>>>() {});
				for (Map<String,Object> message : messages) {						
					error.addErro(message.get("campo")+": "+message.get("mensagem"));
				}
			} catch (Exception e1) {					
				error.addErro(e.toString());
			}
		}
		
		return error;
	}
}
