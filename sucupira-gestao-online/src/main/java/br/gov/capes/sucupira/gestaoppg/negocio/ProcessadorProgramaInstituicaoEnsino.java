package br.gov.capes.sucupira.gestaoppg.negocio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import org.hibernate.exception.ConstraintViolationException;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.parametrizacao.Parametro;
import br.gov.capes.arq.parametrizacao.ParametroDao;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.exceptions.FalhaDeValidacao;
import br.gov.capes.cadastropessoas.exceptions.FalhaDominio;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.TelefoneDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EPrincipalFinalidade;
import br.gov.capes.corporativo.dominio.ETipoFisicoTelefone;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorCadastroDocente;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorParticipanteExterno;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoTelefoneDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPrincipal;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsinoTelefone;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupira.gestaoppg.validador.DadosCadastraisValidador;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador que cuida das regras de negócio do programa instituição de ensino
 * @author Jusabe Samuel
 */
@Stateless
public class ProcessadorProgramaInstituicaoEnsino extends ProcessadorSucupira {
	
	/** Responsável pela gerência de pessoas */
	@Inject
	private ServicoPessoa servicoPessoa;
	
	@Inject
	private ProgramaInstituicaoEnsinoDao programaIesDao;
	
	@Inject
	private ParametroDao parametroDao;
	
	@Inject
	private TelefoneDao telefoneDao;
	
	public void setValidador(DadosCadastraisValidador validador) {
		this.validador = validador;
	}

	@Inject
	private EnderecoURLDao enderecoUrlDao;
	
	@Inject
	private CorreioEletronicoDao correioDao;
	
	@Inject
	private EnderecoFisicoDao enderecoFisicoDao;
	
	@Inject
	private ProgramaInstituicaoEnsinoTelefoneDao programaIesTelefoneDao;
	
	@Inject
	private InfoUsuarioBean usuarioInfo;

	@Inject
	private CoordenadorProgramaDao coordenadorProgramaDao;

	@Inject
	ProcessadorCoordenadorPrograma processadorCoordenadorPrograma;

	@Inject
	ProcessadorParticipanteExterno processadorParticipanteExterno;
	
	@EJB
	private ProcessadorCadastroDocente processadorDocente;
	
	@Inject
	private DadosCadastraisValidador validador;


	public void setGenericDao(GenericDao dao){
		this.genericDao = dao;
	}
	
	private List<Pair<Date, Date>> getPeriodosPair(List<ProgramaIesPeriodo> periodos) {
		if(periodos==null)
			return null;
		
		List<Pair<Date, Date>> datas = new ArrayList<Pair<Date, Date>>();
		
		for(ProgramaIesPeriodo p: periodos)
			datas.add(new Pair<Date, Date>(p.getDataInclusao(), p.getDataExclusao()));
		
		return datas;
	}

	/**
	 * Valida o email inserido no programa instituição de ensino
	 * @param programaIes
	 * @param lista
	 */
	private void validateEmail(ProgramaInstituicaoEnsino programaIes, ListaMensagemNegocio lista) {
		if(programaIes.getCorreioEletronico() != null){
			
			String email = programaIes.getCorreioEletronico().getDsCorreioEletronico();
			int indexArroba = email.indexOf('@');
			int indexPonto = email.substring(indexArroba).indexOf(".");
			
			Parametro paramEmailsInvalidos = parametroDao.findByCodigo(ParametrosGerais.EMAILS_INVALIDOS);
			if(paramEmailsInvalidos != null){
				String dominiosInvalidos = paramEmailsInvalidos.getValor();
				String[] listaDominiosInvalidos = dominiosInvalidos.split(",");
				for(String i : listaDominiosInvalidos){
					if(email.substring(indexArroba+1, indexArroba+indexPonto).equalsIgnoreCase(i)){
						lista.addErro("O e-mail informado é inválido. Por favor, informe um e-mail pertencente à instituição do programa.");
						break;
					}
				}
			}
			
		}
	}
	
	public void cadastrar(ProgramaInstituicaoEnsino programaIes) throws DAOException, NegocioException{
		
		validador.validaCadastroProgramaInstituicaoEnsino(programaIes);
		
		saveEnderecoFisico(programaIes);
		
		saveEnderecoUrl(programaIes);
		
		saveCorreioEletronico(programaIes);

		saveTelefones(programaIes);
		
		if(programaIes.getId() == 0){
			if(programaIes.getPrincipal() == null){
				programaIes.setPrincipal(false);
			}
			programaIes.setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.REFERENCIA_PROGRAMA));
		}
		
		configLatitudeLongitude(programaIes);
		
		try {
			save(programaIes);			
		}catch (Exception e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao tentar cadastrar a instituição.");
		}
		
		savePeriodos(programaIes);
		
		saveProgramaInstituicaoEnsinoTelefone(programaIes);
	}

	private void configLatitudeLongitude(ProgramaInstituicaoEnsino programaIes) {
		
		if(programaIes.getNrLatitude() != null && programaIes.getNrLongitude() != null) {
			String latitude = new String(programaIes.getNrLatitude().toString());
			String longitude = new String(programaIes.getNrLongitude().toString());
			
			if(latitude.length() > 9) {
				latitude = latitude.substring(0, 9);
				Double d = Double.valueOf(latitude);
				programaIes.setNrLatitude(d);
			}
			
			if(longitude.length() > 9) {
				longitude = longitude.substring(0, 9);
				Double d = Double.valueOf(longitude);
				programaIes.setNrLongitude(d);
			}
		}
		
	}
	
	private void savePeriodos(ProgramaInstituicaoEnsino programaIes) throws DAOException, NegocioException {
		getGenericDao().updateField(ProgramaInstituicaoEnsino.class, programaIes.getId(), "periodoAtual.id" , null);
		
		if(isNotEmpty(programaIes.getPeriodosRemovidos())){
			for(ProgramaIesPeriodo obj: programaIes.getPeriodosRemovidos()){
				if(obj.getId() > 0){
					remove(obj);
				}
			}
		}
		
		if(isNotEmpty(programaIes.getPeriodos())){
			for(ProgramaIesPeriodo obj: programaIes.getPeriodos()){
				obj.setProgramaInstituicaoEnsino(programaIes);
				save(obj);
			}
		}
		
		programaIes.setPeriodos(getGenericDao().findByField(ProgramaIesPeriodo.class, "programaInstituicaoEnsino.id", programaIes.getId()));
		
		ordenarDatas(programaIes.getPeriodos());
		
		programaIes.setPeriodoAtual(programaIes.getPeriodos().get(programaIes.getPeriodos().size()-1));

		getGenericDao().updateField(ProgramaInstituicaoEnsino.class, programaIes.getId(), "periodoAtual.id" , programaIes.getPeriodoAtual().getId());

		if(programaIes.getPeriodoAtual().getDataExclusao() != null ){
			List<ParticipanteProgramaIes> participanteProgramaIesList = (List<ParticipanteProgramaIes>) programaIes.getParticipantesExterno();
			List<Docente> docentes = (List<Docente>) programaIes.getDocentes();
			
			if(participanteProgramaIesList != null){
				for (ParticipanteProgramaIes participanteProgramaIes : participanteProgramaIesList ) {
					processadorParticipanteExterno.desvinculacao(participanteProgramaIes, programaIes.getPeriodoAtual().getDataExclusao());
				}
			}
			
			if(docentes != null) {
				for(Docente d : docentes)
					processadorDocente.atualizarVinculo(d, d.getCategorias().get(0).getDtInicio(), programaIes.getPeriodoAtual().getDataExclusao(), d.getCategoriaDocente());
			}

			if(ValidatorUtil.isNotEmpty(programaIes.getCoordenadorPrograma())){

				programaIes.getCoordenadorPrograma().setFimVigencia(programaIes.getPeriodoAtual().getDataExclusao());
				programaIes.getCoordenadorPrograma().setIdPrograma(programaIes.getPrograma().getId());
				
				try {
					processadorCoordenadorPrograma.alterar(programaIes.getCoordenadorPrograma(), programaIes.getInstituicaoEnsino());
				} catch (Exception e) {
					e.printStackTrace();
					throw new NegocioException("Ocorreu um erro ao tentar finalizar relacionamento do coordenador com a IES");
				}
				/*List<RelacionamentoOcorrencia> relacionamentoOcorrenciaCoordenadorPrograma = programaIes.getCoordenadorPrograma().getRelacionamento().getRelacionamentosOcorrencia();
				if(relacionamentoOcorrenciaCoordenadorPrograma != null){
					for (RelacionamentoOcorrencia relacionamentoOcorrenciaCoordenador : relacionamentoOcorrenciaCoordenadorPrograma ) {
						Timestamp ts = new Timestamp(programaIes.getPeriodoAtual().getDataExclusao().getTime());
						relacionamentoOcorrenciaCoordenador.setDtFimRelacionamento(ts);
						relacionamentoOcorrenciaCoordenador.setDhUltimaAlteracao(new Date());
						relacionamentoOcorrenciaCoordenador.setDsUsuarioUltimaAlteracao(getUsuarioInfo().getUsuario().getLogin());
						for (RelacionamentoOcorrencia relOcorrencia : relacionamentoOcorrenciaCoordenador.getRelacionamento().getRelacionamentosOcorrencia() ) {
							relOcorrencia.setDtFimRelacionamento(ts);
							relOcorrencia.setDhUltimaAlteracao(new Date());
							relOcorrencia.setDsUsuarioUltimaAlteracao(getUsuarioInfo().getUsuario().getLogin());
							relacionamentoOcorrenciaListUpdate.add(relOcorrencia);
						}
						relacionamentoOcorrenciaCoordenador.getRelacionamento().setRelacionamentosOcorrencia(relacionamentoOcorrenciaListUpdate);
						update(relacionamentoOcorrenciaCoordenador);
					}
				}*/
			}
		}
	}
	
	private void ordenarDatas(List<ProgramaIesPeriodo> perioIes){
		Collections.sort(perioIes, new Comparator<ProgramaIesPeriodo>() {
			@Override
			public int compare(ProgramaIesPeriodo o1, ProgramaIesPeriodo o2) {
				return o1.getDataInclusao().compareTo(o2.getDataInclusao());
			}
		});
	}

	private void saveProgramaInstituicaoEnsinoTelefone(ProgramaInstituicaoEnsino programaIes) throws DAOException {
		if(isNotEmpty(programaIes.getProgramaInstituicaoEnsinoTelefoneRemovidos())){
			for(ProgramaInstituicaoEnsinoTelefone obj : programaIes.getProgramaInstituicaoEnsinoTelefoneRemovidos()){
				if(obj.getId() > 0){
					remove(obj);
				}
			}
		}

		if(programaIes.getFax() != null){
			if(isNotEmpty(programaIes.getFax().getTelefone().getCdArea()) && isNotEmpty(programaIes.getFax().getTelefone().getNrTelefone())){
				if(programaIes.getFax().getId() == 0){
					programaIes.getFax().setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.REFERENCIA_PROGRAMA));
					programaIes.getFax().setProgramaInstituicaoEnsino(programaIes);
					programaIes.getFax().setInstituicaoEnsino(programaIes.getInstituicaoEnsino());
				}
				
				save(programaIes.getFax());
			}
		}
		
		if(isNotEmpty(programaIes.getProgramaInstituicaoEnsinoTelefone())){
			for(ProgramaInstituicaoEnsinoTelefone obj : programaIes.getProgramaInstituicaoEnsinoTelefone()){
				if(obj.getId() == 0){
					obj.setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.REFERENCIA_PROGRAMA));
					obj.setProgramaInstituicaoEnsino(programaIes);
					obj.setInstituicaoEnsino(programaIes.getInstituicaoEnsino());
				}
				save(obj);
			}
		}
	}

	private void saveTelefones(ProgramaInstituicaoEnsino programaIes) {
		
		if(isNotEmpty(programaIes.getProgramaInstituicaoEnsinoTelefone())){
			for(ProgramaInstituicaoEnsinoTelefone ptelefone : programaIes.getProgramaInstituicaoEnsinoTelefone()){
				Telefone telefoneFromDB = telefoneDao.findReferenciaPrograma(	programaIes.getInstituicaoEnsino().getId(), 
																							ptelefone.getTelefone().getCdArea(), 
																							ptelefone.getTelefone().getNrTelefone(), 
																							ptelefone.getTelefone().getDsRamal(), 
																							ETipoFisicoTelefone.FIXO.getCodigo());
				
				if(telefoneFromDB != null){
					ptelefone.setTelefone(telefoneFromDB);
				}else{
					
					Telefone telefone = ptelefone.getTelefone();
					
					telefone.setId(0);
					telefone.setPessoa(programaIes.getInstituicaoEnsino());
					telefone.setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.REFERENCIA_PROGRAMA));
					telefone.setInPrincipalFinalidade(EPrincipalFinalidade.NAO.getCodigo());
					telefone.setCsTipoFisico(ETipoFisicoTelefone.FIXO.getCodigo());
					telefone.setCdPais(Telefone.CD_PAIS_BRASIL);
					telefone.setCdArea(telefone.getCdArea().trim());
					telefone.setNrTelefone(telefone.getNrTelefone().trim());
					telefone.setDsUsuarioUltimaAlteracao(usuarioInfo.getUsuario().getLogin());
					if(isNotEmpty(telefone.getDsRamal())){
						telefone.setDsRamal(telefone.getDsRamal().trim());
					}else{
						telefone.setDsRamal(null);
					}
					
					servicoPessoa.cadastrarTelefone(telefone);
					
					ptelefone.setTelefone(telefone);
				}
			}
		}
		
		if(programaIes.getFax() != null){
			if(isNotEmpty(programaIes.getFax().getTelefone().getCdArea()) && isNotEmpty(programaIes.getFax().getTelefone().getNrTelefone())){
				
				Telefone faxFromDB = telefoneDao.findReferenciaPrograma(	programaIes.getInstituicaoEnsino().getId(), 
																						programaIes.getFax().getTelefone().getCdArea(), 
																						programaIes.getFax().getTelefone().getNrTelefone(), 
																						null, 
																						ETipoFisicoTelefone.FAX.getCodigo());
		
				if(faxFromDB != null){
					programaIes.getFax().setTelefone(faxFromDB);
				}else{
					Telefone fax = programaIes.getFax().getTelefone();
					
					fax.setId(0);
					fax.setPessoa(programaIes.getInstituicaoEnsino());
					fax.setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.REFERENCIA_PROGRAMA));
					fax.setInPrincipalFinalidade(EPrincipalFinalidade.NAO.getCodigo());
					fax.setCsTipoFisico(ETipoFisicoTelefone.FAX.getCodigo());
					fax.setCdPais(Telefone.CD_PAIS_BRASIL);
					fax.setCdArea(fax.getCdArea().trim());
					fax.setNrTelefone(fax.getNrTelefone().trim());
					fax.setDsUsuarioUltimaAlteracao(usuarioInfo.getUsuario().getLogin());
					fax.setDsRamal(null);
					
					servicoPessoa.cadastrarTelefone(fax);
					
					programaIes.getFax().setTelefone(fax);
				}
				
			}
		}
		
	}

	private void saveEnderecoUrl(ProgramaInstituicaoEnsino programaIes) {
		
		if(programaIes.getEnderecoURL() != null){
			
			EnderecoURL enderecoFromDB = enderecoUrlDao.findReferenciaPrograma(programaIes.getInstituicaoEnsino().getId(), programaIes.getEnderecoURL().getDsUrl());
			
			if(enderecoFromDB != null){
				programaIes.setEnderecoURL(enderecoFromDB);
			}else{
				
				EnderecoURL endereco = programaIes.getEnderecoURL();
				
				endereco.setId(0);
				endereco.setDsUrl(endereco.getDsUrl().trim());
				endereco.setInPrincipalFinalidade(String.valueOf(EPrincipalFinalidade.NAO.getCodigo()));
				endereco.setPessoa(programaIes.getInstituicaoEnsino());
				endereco.setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.REFERENCIA_PROGRAMA));
				endereco.setDsUsuarioUltimaAlteracao(usuarioInfo.getUsuario().getLogin());
				
				servicoPessoa.cadastrarEnderecoURL(endereco);
				
				programaIes.setEnderecoURL(endereco);
			}
			
		}
	}

	private void saveCorreioEletronico(ProgramaInstituicaoEnsino programaIes) {
		
		if(programaIes.getCorreioEletronico() != null){
			
			CorreioEletronico correioFromDB = correioDao.findReferenciaPrograma(programaIes.getInstituicaoEnsino().getId(), programaIes.getCorreioEletronico().getDsCorreioEletronico());
			
			if(correioFromDB != null){
				programaIes.setCorreioEletronico(correioFromDB);
			}else{
				
				CorreioEletronico correioEletronico = programaIes.getCorreioEletronico();
				
				correioEletronico.setId(0);
				correioEletronico.setDsCorreioEletronico(correioEletronico.getDsCorreioEletronico().trim());
				correioEletronico.setInPrincipalFinalidade(EPrincipalFinalidade.NAO.getCodigo());
				correioEletronico.setPessoa(programaIes.getInstituicaoEnsino());
				correioEletronico.setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.REFERENCIA_PROGRAMA));
				correioEletronico.setDsUsuarioUltimaAlteracao(usuarioInfo.getUsuario().getLogin());
				
				servicoPessoa.cadastrarEmail(correioEletronico);
				
				programaIes.setCorreioEletronico(correioEletronico);
			}
			
		}
	}

	private void saveEnderecoFisico(ProgramaInstituicaoEnsino programaIes) throws NegocioException {
		
		if(programaIes.getEnderecoFisico() != null){
			EnderecoFisico enderecoFisico = programaIes.getEnderecoFisico();
			
			EnderecoFisico enderecoFisicoFromDB  = enderecoFisicoDao.findReferenciaPrograma(	programaIes.getInstituicaoEnsino().getId(), 
																											enderecoFisico.getDsLogradouro(), 
																											enderecoFisico.getDsNumeroEndereco(), 
																											enderecoFisico.getDsComplemento(), 
																											enderecoFisico.getNmBairro(), 
																											enderecoFisico.getNrCep(), 
																											enderecoFisico.getMunicipio().getId());
			
			if(enderecoFisicoFromDB != null)
				programaIes.setEnderecoFisico(enderecoFisicoFromDB);
			else{
				validateCepEndereco(enderecoFisico, programaIes.getInstituicaoEnsino());
				enderecoFisico.setId(0);
				enderecoFisico.setPais(new Pais(Pais.PAIS_BRASIL));
				enderecoFisico.setInPrincipalFinalidade(EPrincipalFinalidade.NAO.getCodigo());
				enderecoFisico.setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.REFERENCIA_PROGRAMA));
				enderecoFisico.setPessoa(programaIes.getInstituicaoEnsino());
				enderecoFisico.setDsUsuarioUltimaAlteracao(usuarioInfo.getUsuario().getLogin());
				enderecoFisico.setNrCep(enderecoFisico.getNrCep().replaceAll("([.-])+", "").trim());
				
				try {
					servicoPessoa.cadastrarEnderecoFisico(enderecoFisico);
				} catch (Exception e){
					String msg = null;
					if (e instanceof FalhaDominio)
						msg = "Não é possível realizar o cadastro da instituição com os dados informados.";
					else if (e instanceof FalhaDeValidacao)
						msg = "Alguns dados da instituição estão inconsistentes.";
					else
						msg = "Erro ao cadastrar instituição.";
					
					e.printStackTrace();
					throw new NegocioException(msg,e.getCause());
				}
				
				
				programaIes.setEnderecoFisico(enderecoFisico);
			}
		}
		
	}
	
	public void validateCepEndereco(EnderecoFisico enderecoFisico, InstituicaoEnsino ies) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		EnderecoFisico endereco = enderecoFisicoDao.findEnderecoByEndereco(enderecoFisico.getDsLogradouro(), 
																		enderecoFisico.getDsNumeroEndereco(),
																		enderecoFisico.getDsComplemento(),
																		enderecoFisico.getNmBairro(),
																		enderecoFisico.getMunicipio().getId(),
																		ies.getId());
		
		if(ValidatorUtil.isNotEmpty(endereco) && !enderecoFisico.getNrCep().replace(".", "").replace("-", "").equals(endereco.getNrCep().replace(".", "").replace("-", ""))) 
				lista.addErro("Não é possível cadastrar esse endereço pois ele já está associado com outro cep");

		if(!lista.isEmpty()){
			throw new NegocioException(lista);
		}
	}

	/**
	 * Valida se é permitido remover uma IES do programa
	 * @param programaIes
	 * @throws NegocioException
	 */
	private void validateRemoverProgramaInstituicaoEnsino(ProgramaInstituicaoEnsino programaIes) throws NegocioException {
		validador.validaRemoverProgramaInstituicaoEnsino(programaIes);
	}
	
	/**
	 * Remove uma instituição de ensino associada ao programa
	 * @param programaIes
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void removerProgramaInstituicaoEnsino(ProgramaInstituicaoEnsino programaIes) throws DAOException, NegocioException{
		
		validateRemoverProgramaInstituicaoEnsino(programaIes);
		
		try{
			List<ProgramaInstituicaoEnsinoTelefone> telefones = programaIesTelefoneDao.findGeralProjetado(programaIes.getId());
			for(ProgramaInstituicaoEnsinoTelefone t : telefones){
				remove(t);
			}
			remove(programaIes);
		} catch (DAOException e) {
			if (e.getCause() instanceof ConstraintViolationException || e.getCause().getCause() instanceof ConstraintViolationException){
				throw new NegocioException("Não foi possível remover o registro, pois existem associações com dados do coleta.");
			}
			throw new DAOException(e);
		}
		
	}
	/**
	 * Atualiza quem é a IES principal da rede
	 * @param programasInstituicaoEnsino
	 * @throws DAOException
	 */
	public void atualizarInstituicaoEnsinoPrincipal(List<ProgramaInstituicaoEnsino> programasInstituicaoEnsino,
		long idPrograma) throws DAOException {
		long idProgramaIESprincipalAtual = 0;
		boolean isMudouIesPrincipal;
		isMudouIesPrincipal = preparaIesAntiga(idPrograma, programasInstituicaoEnsino);

		String[] campos = { "principal", "dhUltimaAlteracao", "dsUsuarioUltimaAlteracao" };
		for (ProgramaInstituicaoEnsino pies : programasInstituicaoEnsino) {
			Object[] valores = { pies.getPrincipal(), new Date(), usuarioInfo.getUsuario().getLogin() };
			genericDao.updateFields(ProgramaInstituicaoEnsino.class, pies.getId(), campos, valores);
			if (pies.getPrincipal()) {
				idProgramaIESprincipalAtual = pies.getId();
			}
		}

		// se estiver mudando de IES principal ele grava na tabela de historico a nova
		// IES principal
		if (isMudouIesPrincipal) {
			ManterHistoricoInstituicaoEnsinoPrincipalAtual(idProgramaIESprincipalAtual, programasInstituicaoEnsino);
		}

	}
	
	// faz uma busca no banco para verificar quem é a IES principal e verifica se
	// está mudando de IES principal se nao tiver nao grava no historico
	private boolean preparaIesAntiga(long idPrograma, List<ProgramaInstituicaoEnsino> programasInstituicaoEnsino)
			throws DAOException {
		long idIesPrincipalAntiga = 0;
		long idProgramaIESprincipalAtual = 0;
		List<ProgramaInstituicaoEnsino> listaIes = getDao(ProgramaInstituicaoEnsinoDao.class)
				.findProgramaIesComEnderecoFisicoByPrograma(idPrograma);
		for (ProgramaInstituicaoEnsino pies : listaIes) {
			if (pies.getPrincipal()) {
				idIesPrincipalAntiga = pies.getId();
				break;
			}
		}
		for (ProgramaInstituicaoEnsino programaIes : programasInstituicaoEnsino) {
			if (programaIes.getPrincipal()) {
				idProgramaIESprincipalAtual = programaIes.getId();
			}
		}

		if (idIesPrincipalAntiga != idProgramaIESprincipalAtual) {
			ManterHistoricoInstituicaoEnsinoPrincipalAntiga(idIesPrincipalAntiga);
			return true;
		} else {
			return false;
		}
	}
	/**
	 * Atualiza a tabela de historico de IES principal com idProgramaIESprincipal Atual
	 * @param programasInstituicaoEnsino
	 * @throws DAOException
	 */
	private void ManterHistoricoInstituicaoEnsinoPrincipalAtual(long idIESprincipalAtual , List<ProgramaInstituicaoEnsino> programasInstituicaoEnsino) throws DAOException {
	    if (programasInstituicaoEnsino != null && !programasInstituicaoEnsino.isEmpty() && usuarioInfo != null && genericDao != null) {
	        ProgramaInstituicaoEnsino programaInstituicaoEnsino = new ProgramaInstituicaoEnsino();
	        programaInstituicaoEnsino.setId(idIESprincipalAtual);

	        ProgramaIesPrincipal piesPrincipal = new ProgramaIesPrincipal();
	        piesPrincipal.setId(0);
	        piesPrincipal.setProgramaInstituicaoEnsino(programaInstituicaoEnsino);
	        piesPrincipal.setDataInclusao(new Date());
	        piesPrincipal.setDataExclusao(null);
	        piesPrincipal.setDsUsuarioUltimaAlteracao(usuarioInfo.getUsuario().getLogin());
	        piesPrincipal.setDhUltimaAlteracao(new Date());
	        

	      try {
	            genericDao.save(piesPrincipal);
	        } catch (DAOException e) {
	            e.printStackTrace();
	        }
	    }
	}

	/**
	 * Atualiza a tabela de historico de IES principal com idProgramaIESprincipal Antigo
	 * @param idProgramaIes
	 * @throws DAOException
	 */
	private void ManterHistoricoInstituicaoEnsinoPrincipalAntiga(long idProgramaIes) throws DAOException {
	    
		 List<ProgramaIesPrincipal> IesPrincipalAntiga = getDao(ProgramaInstituicaoEnsinoDao.class).findProgramaIesPrincipal(idProgramaIes); 
		
		 //se já tiver dados na tabela ele altera se nao ele grava um novo
		 if(!IesPrincipalAntiga.isEmpty()) {
			 for (ProgramaIesPrincipal pies : IesPrincipalAntiga) {
			      pies.setDataExclusao(new Date());
			      try {
			            genericDao.save(pies);
			        } catch (DAOException e) {
			            e.printStackTrace();
			        }
			   }
		 }else {
			 ProgramaIesPrincipal piesPrincipal = new ProgramaIesPrincipal();
				
		        piesPrincipal.setId(0);
		        piesPrincipal.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
		        piesPrincipal.getProgramaInstituicaoEnsino().setId(idProgramaIes);
		        piesPrincipal.setDataInclusao(new Date());
		        piesPrincipal.setDataExclusao(new Date());
		        piesPrincipal.setDsUsuarioUltimaAlteracao(usuarioInfo.getUsuario().getLogin());
		        piesPrincipal.setDhUltimaAlteracao(new Date());

		        try {
		            genericDao.save(piesPrincipal);
		        } catch (DAOException e) {
		            e.printStackTrace();
		        }
		 }
		 
	
		
	    }
	


	public Map<ProgramaInstituicaoEnsino,ProgramaInstituicaoEnsino> migraProgramaInstituicaoEnsino(InstituicaoEnsino iesDestino, 
			Programa programaOrigem, Programa programaDestino) throws NegocioException{

		if (ValidatorUtil.isEmpty(iesDestino))
			throw new NegocioException("A instituição de destino da migração não foi informada.");
		
		if (ValidatorUtil.isEmpty(programaOrigem))
			throw new NegocioException("O programa de origem da migração não foi informado.");
		
		if (ValidatorUtil.isEmpty(programaDestino))
			throw new NegocioException("O programa de destino da migração não foi informado.");
		
		List<ProgramaInstituicaoEnsino> programasIes = getGenericDao().findByField(ProgramaInstituicaoEnsino.class, "programa.id", programaOrigem.getId());
		Map<ProgramaInstituicaoEnsino,ProgramaInstituicaoEnsino> programaIesDePara = new HashMap<>();
		
		for (ProgramaInstituicaoEnsino programaIes : programasIes){
			
			try {
				ProgramaInstituicaoEnsino novoProgramaIes = null;
				if (programaIes.getPrincipal())
					novoProgramaIes = MigracaoProgramaHelper.buildProgramaInstituicaoEnsino(programaDestino, iesDestino, 
							programaIes.getPeriodoAtual().getDataInclusao(),programaIes.getPrincipal());
				else
					novoProgramaIes = MigracaoProgramaHelper.buildProgramaInstituicaoEnsino(programaDestino, programaIes.getInstituicaoEnsino(), 
							programaIes.getPeriodoAtual().getDataInclusao(),programaIes.getPrincipal());
				
				cadastrar(novoProgramaIes);
				
				programaIesDePara.put(programaIes, novoProgramaIes);
			} catch (Exception e) {
				NegocioException ex = new NegocioException("Ocorreu um erro ao associar a instituição "+programaIes.getInstituicaoEnsino().getNomeSigla()+" ao programa de destino.", e);
				
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll(((NegocioException) e).getListaMensagens());
				
				throw ex;
			}
		}
		return programaIesDePara;
	}
	
	public ProgramaInstituicaoEnsinoDao getProgramaIesDao() {
		return programaIesDao;
	}

	public void setProgramaIesDao(ProgramaInstituicaoEnsinoDao programaIesDao) {
		this.programaIesDao = programaIesDao;
	}

	public ParametroDao getParametroDao() {
		return parametroDao;
	}

	public void setParametroDao(ParametroDao parametroDao) {
		this.parametroDao = parametroDao;
	}

	public TelefoneDao getTelefoneDao() {
		return telefoneDao;
	}

	public void setTelefoneDao(TelefoneDao telefoneDao) {
		this.telefoneDao = telefoneDao;
	}

	public EnderecoURLDao getEnderecoUrlDao() {
		return enderecoUrlDao;
	}

	public void setEnderecoUrlDao(EnderecoURLDao enderecoUrlDao) {
		this.enderecoUrlDao = enderecoUrlDao;
	}

	public CorreioEletronicoDao getCorreioDao() {
		return correioDao;
	}

	public void setCorreioDao(CorreioEletronicoDao correioDao) {
		this.correioDao = correioDao;
	}

	public EnderecoFisicoDao getEnderecoFisicoDao() {
		return enderecoFisicoDao;
	}

	public void setEnderecoFisicoDao(EnderecoFisicoDao enderecoFisicoDao) {
		this.enderecoFisicoDao = enderecoFisicoDao;
	}

	public ProgramaInstituicaoEnsinoTelefoneDao getProgramaIesTelefoneDao() {
		return programaIesTelefoneDao;
	}

	public void setProgramaIesTelefoneDao(ProgramaInstituicaoEnsinoTelefoneDao programaIesTelefoneDao) {
		this.programaIesTelefoneDao = programaIesTelefoneDao;
	}

	public ServicoPessoa getServicoPessoa() {
		return servicoPessoa;
	}

	public void setServicoPessoa(ServicoPessoa servicoPessoa) {
		this.servicoPessoa = servicoPessoa;
	}

	public InfoUsuarioBean getUsuarioInfo() {
		return usuarioInfo;
	}

	public void setUsuarioInfo(InfoUsuarioBean usuarioInfo) {
		this.usuarioInfo = usuarioInfo;
	}

	public void validaDadosObrigatoriosProgramaInstituicaoEnsino(ProgramaInstituicaoEnsino obj) throws NegocioException {
		validador.validaDadosObrigatoriosProgramaInstituicaoEnsino(obj);
	}
	
}