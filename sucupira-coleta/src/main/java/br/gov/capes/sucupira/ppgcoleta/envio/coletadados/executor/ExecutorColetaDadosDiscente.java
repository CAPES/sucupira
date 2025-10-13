package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroDao;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.discentelegado.dao.DiscenteLegadoDao;
import br.gov.capes.discentelegado.dominio.PessoaBolsaLegado;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaCnpqDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaDeclaratoriaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaExteriorLegadoDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSacDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSacLegadoDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaScbaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSgbCapesDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSgbFndeDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.DadosBolsaDTO;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.helper.BolsaServiceHelper;
import br.gov.capes.sucupira.ppgcoleta.dao.DadosColetaDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBolsaDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscenteAfastamento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.InformacoesContextoEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DiscenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DocenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.OrientacaoColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ParticipanteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.PosDocColetaDao;

/**
 * Executor responsável por extrair as informações dos Discentes para enviar o coleta
 * 
 * @author Jusabe Samuel
 *
 */
public class ExecutorColetaDadosDiscente extends AbstractExecutorColetaDados {

	@Inject
	private DadosColetaDao coletaDao;
	
	@Inject
	private DiscenteColetaDao discenteColetaDao;
	
	@Inject
	private OrientacaoColetaDao orientacaoColetaDao;
	
	@Inject
	private DocenteColetaDao docenteColetaDao;
	
	@Inject
	private ParticipanteColetaDao participanteColetaDao;
	
	@Inject
	private DiscenteLegadoDao discenteLegadoDao;
	
	@Inject
	private BolsaServiceHelper bolsaServiceHelper;

	@Inject
	private PosDocColetaDao posDocColetaDao;
	
	@Inject
	private FinanciadorDao financiadorDao;
	
	@Inject
	private ParametroDao parametroDao;
	
	@Override
	public void executarColetaDados() throws DAOException {

		List<Discente> discentes = discenteColetaDao.findGeral(getAnoBaseCalendario(), getIdPrograma(), 0);
		
		if(isNotEmpty(discentes)){
			
			InformacoesContextoEnvioColeta info = preencherInfo(discentes);
			
			for(Discente discente : discentes){
				
				if(!validate(info, discente)){
					continue;
				}
				
				AddDiscente addDiscente = coletarDiscente(	discente, 
															info.getIdentificadoresPessoa().get(discente.getPessoa()), 
															info.getEmailsPessoa().get(discente.getPessoa()), 
															info.getAbreviaturasPessoa().get(discente.getPessoa()));
				
				List<AddOrientacao> listaAddOrientacao = coletarOrientadores(	addDiscente, 
																			info.getOrientacaoDiscente().get(discente), 
																			info.getRelacionamentoDocente(), 
																			info.getRelacionamentoParticipanteExterno(),
																			info.getRelacionamentoPosDoc());
				
				List<AddBolsaDiscente> listaAddBolsa = new ArrayList<AddBolsaDiscente>();
				if (ValidatorUtil.isNotEmpty(addDiscente.getIdDiscenteLegado())) {
				    if(info.getBolsaDiscente().get(addDiscente.getNumeroDocumento())!= null) {
                        listaAddBolsa = coletarBolsas(addDiscente, info.getBolsaDiscente().get(addDiscente.getNumeroDocumento()));
                    }
                }
				
				coletaAfastamentosDiscente(info.getAfastamentosDiscente().get(discente), addDiscente);
				
				getDadosEnvioColeta().getListaAddDiscente().add(addDiscente);
				getDadosEnvioColeta().getListaAddOrientacao().addAll(listaAddOrientacao);
				getDadosEnvioColeta().getListaAddBolsaDiscente().addAll(listaAddBolsa);
			}
			
		}
	}

	/**
	 * Preenche as informações dos discentes
	 * @param discentes
	 * @return
	 * @throws DAOException
	 */
	private InformacoesContextoEnvioColeta preencherInfo(List<Discente> discentes) throws DAOException {
		
		HashSet<Long> idsDiscente = new HashSet<Long>();
		HashSet<Long> idsPessoa = new HashSet<Long>();
		HashSet<Long> idsDiscenteLegado = new HashSet<Long>();
		
		for(Discente discente : discentes){
			idsDiscente.add(discente.getId());
			idsPessoa.add(discente.getRelacionamentoPessoa().getPessoaFisica().getId());
			if(isNotEmpty(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado())){
				idsDiscenteLegado.add(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado());
			}
		}
		
		InformacoesContextoEnvioColeta info = new InformacoesContextoEnvioColeta();
		
		info.setIdentificadoresPessoa(coletaDao.findUltimoIdentificadorByPessoa(idsPessoa));
		info.setAbreviaturasPessoa(coletaDao.findAbreviaturasByPessoa(idsPessoa));
		info.setEmailsPessoa(coletaDao.findEmailsByPessoa(idsPessoa));
		info.setOrientacaoDiscente(orientacaoColetaDao.findGeral(idsDiscente, getAnoBaseCalendario()));
		
		// novo 23/06
		info.setAfastamentosDiscente(discenteColetaDao.findAfastamentoAtual(idsDiscente, getAnoBaseCalendario()));
		
		if(isNotEmpty(info.getOrientacaoDiscente())){
			HashSet<Long> idsRelacionamentoDocente = new HashSet<Long>();
			HashSet<Long> idsRelacionamentoParticipante = new HashSet<Long>();
			HashSet<Long> idsRelacionamentoPosDoc = new HashSet<>();
			for(List<Orientacao> orientacoes : info.getOrientacaoDiscente().values()){
				for(Orientacao ori : orientacoes){
					if(ori.getRelacionamentoOrientador().isDocente()){
						idsRelacionamentoDocente.add(ori.getRelacionamentoOrientador().getId());
					}else if(ori.getRelacionamentoOrientador().isParticipanteExterno()){
						idsRelacionamentoParticipante.add(ori.getRelacionamentoOrientador().getId());
					} else if (ori.getRelacionamentoOrientador().isPosDoc())
						idsRelacionamentoPosDoc.add(ori.getRelacionamentoOrientador().getId());
				}
			}
			if(isNotEmpty(idsRelacionamentoDocente)){
				info.setRelacionamentoDocente(docenteColetaDao.findGeral(idsRelacionamentoDocente, getAnoBaseCalendario(), getIdPrograma(), 0));
			}
			if(isNotEmpty(idsRelacionamentoParticipante)){
				info.setRelacionamentoParticipanteExterno(participanteColetaDao.findGeral(idsRelacionamentoParticipante, getAnoBaseCalendario(), getIdPrograma(), 0));
			}

			if (isNotEmpty(idsRelacionamentoPosDoc))
				info.setRelacionamentoPosDoc(posDocColetaDao.findMapaRelacionamentoPosDoc(idsRelacionamentoPosDoc, getAnoBaseCalendario(), getIdPrograma()));
		}
		
		preencherInformacoesBolsa(info);
		
		return info;
	}
	
	

	private void preencherInformacoesBolsa(InformacoesContextoEnvioColeta info) throws DAOException {
		
		info.setBolsaDiscente(new HashMap<String,DadosBolsaDTO>());

		try {
					
			List<DadosBolsaDTO> listaDadosBolsaDTO = new ArrayList<DadosBolsaDTO>();
			for(IdentificadorRegistrado identificador : info.getIdentificadoresPessoa().values()) {								
				String dsIdentificadorRegistrado = identificador.getNumeroIdentificadorRegistrado();
				String   tipoIdentificadorRegistrado = identificador.getTipoIdentificadorRegistrado().getDsTipoIdentificador();
				String nmPessoa = identificador.getPessoa().getNmPessoa();
				DadosBolsaDTO dadosBolsaDTO = new DadosBolsaDTO();				
				dadosBolsaDTO.setIdentificadorRegistrado(dsIdentificadorRegistrado);
				dadosBolsaDTO.setTpIdentificadorRegistrado(tipoIdentificadorRegistrado);
				dadosBolsaDTO.setNomeDiscente(nmPessoa);
				listaDadosBolsaDTO.add(dadosBolsaDTO);
			}
			
			List<DadosBolsaDTO> listaBolsasDiscenteDTO = bolsaServiceHelper.recuperaDadosBolsasEmLote(listaDadosBolsaDTO,getAnoBaseCalendario());
			
			if(ValidatorUtil.isNotEmpty(listaBolsasDiscenteDTO)) {
				for(DadosBolsaDTO dadosBolsa: listaBolsasDiscenteDTO) {					
					if(  ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasSacDTO()) ||
							ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasSacLegadoDTO()) ||
							ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasExteriorLegadoDTO()) || 
							ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasSgbCapesDTO()) ||						
							ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasScbaDTO()) ||						
							ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasDeclaratoriaDTO()) || 
							ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasSgbFndeDTO()) ||						
							ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasCnpqDTO())			) {				
						
						if(ValidatorUtil.isNotEmpty(dadosBolsa.getIdentificadorRegistrado())) {
							info.getBolsaDiscente().put(dadosBolsa.getIdentificadorRegistrado(), dadosBolsa);
						}
					}
				}				
			}
		} catch(Exception e) {
			throw new DAOException(e);
		}
	}

	/**
	 * Valida o discente para a coleta de dados
	 * @param info
	 * @param discente
	 * @return
	 */
	private boolean validate(InformacoesContextoEnvioColeta info, Discente discente) {
		return isNotEmpty(info.getIdentificadoresPessoa().get(discente.getPessoa()));
	}

	/**
	 * Coleta os dados do discente
	 * @param discente
	 * @param identificadorRegistrado
	 * @param email
	 * @param nomeAbnt
	 * @return
	 */
	public AddDiscente coletarDiscente(Discente discente, IdentificadorRegistrado identificadorRegistrado, String email, NomeAbnt nomeAbnt) {
		AddDiscente addDiscente = new AddDiscente();
		addDiscente.setAddProgramaIes(new AddProgramaIes());
		
		addDiscente.setIdCurso(discente.getCurso().getId());
		addDiscente.setIdDiscente(discente.getId());
		addDiscente.setIdDiscenteLegado(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado());
		addDiscente.setIdPessoa(discente.getPessoa().getId());
		
		addDiscente.getAddProgramaIes().setIdIes(discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId());
		
		addDiscente.setIdTipoDocumento(identificadorRegistrado.getTipoIdentificadorRegistrado().getId());
		addDiscente.setTipoDocumento(identificadorRegistrado.getTipoIdentificadorRegistrado().getDsTipoIdentificador());
		addDiscente.setNumeroDocumento(identificadorRegistrado.getNumeroIdentificadorRegistrado());
		
		if(isNotEmpty(identificadorRegistrado.getPaisExpedidor())){
			addDiscente.setIdPaisDocumento(identificadorRegistrado.getPaisExpedidor().getId());
			addDiscente.setPaisDocumento(identificadorRegistrado.getPaisExpedidor().getNmPais());
		}
		
		addDiscente.setNome(discente.getNome());
		if(discente.getRelacionamentoPessoa().getPessoaFisica().getRacaCor() != null){
			addDiscente.setIdRacaCor(discente.getRelacionamentoPessoa().getPessoaFisica().getRacaCor().getId());
			addDiscente.setNmRacaCor(discente.getRelacionamentoPessoa().getPessoaFisica().getRacaCor().getNome());
		}
		addDiscente.setNecessidadeEspecial(discente.getRelacionamentoPessoa().getPessoaFisica().getNecessidadeEspecial());
		addDiscente.setSexo(discente.getRelacionamentoPessoa().getPessoaFisica().getTpGenero());
		addDiscente.setDataNascimento(discente.getRelacionamentoPessoa().getPessoaFisica().getDtNascimento());
		addDiscente.setIdPaisNacionalidade(discente.getPessoa().getPais().getId());
		addDiscente.setPaisNacionalidade(discente.getPessoa().getPais().getNmPais());
		addDiscente.setIdSituacao(discente.getSituacaoAtual().getDiscenteSituacao().getId());
		addDiscente.setSituacao(discente.getSituacaoAtual().getDiscenteSituacao().getDenominacao());
		addDiscente.setDataSituacao(discente.getSituacaoAtual().getData());
		addDiscente.setIdGrauAcademico(discente.getGrauAcademico().getId());
		addDiscente.setNmGrauAcademico(discente.getGrauAcademico().getNome());
		addDiscente.setDataMatricula(discente.getDataMatricula());
		addDiscente.setAutorizaComplFinanceira(discente.isAutorizaComplFinanceira());
		addDiscente.setIdMinterDinter(discente.getMinterDinter().getId());
		addDiscente.setEmail(email);
		addDiscente.setNumeroORCid(discente.getPessoaFisica().getNumeroOrcid());
		
		if(nomeAbnt != null){
			addDiscente.setAbreviatura(nomeAbnt.getNmAbreviadoAbnt());
		}
		
		
		return addDiscente;
	}

	/**
	 * Coleta as bolsas do discente
	 * @param addDiscente
	 * @param bolsas
	 * @return
	 * @throws DAOException 
	 */
	public List<AddBolsaDiscente> coletarBolsas(AddDiscente addDiscente, DadosBolsaDTO dadosBolsa) {
		
		List<AddBolsaDiscente> listaAddBolsa = new ArrayList<AddBolsaDiscente>();
		
		if(ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasSacDTO())) {
			for(BolsaSacDTO bolsa : dadosBolsa.getBolsasSacDTO()) {				
				
				AddBolsaDiscente addBolsa = new AddBolsaDiscente();
                addBolsa.setTipoBolsa(AddBolsaDiscente.BOLSA_SAC);
				addBolsa.setAddDiscente(addDiscente);
				addBolsa.setSituacao(bolsa.getSituacaoBolsa());
				addBolsa.setDataInicio(bolsa.getInicioBolsa()!= null ? bolsa.getInicioBolsa().toGregorianCalendar().getTime() : null);
				addBolsa.setDataFim(bolsa.getFimBolsa() != null ? bolsa.getFimBolsa().toGregorianCalendar().getTime() : null);
				//No servico as vezes vem o nome da IES no campo sigla
				addBolsa.setNmIes(bolsa.getSiglaIes());	
				addBolsa.setModalidadeBolsa(bolsa.getModalidadeBolsa());					
				
				addBolsa.setIdProgramaCapes(bolsa.getIdBolsa());
				addBolsa.setNmProgramaCapes(bolsa.getNomeBolsa());
				addBolsa.setSgProgramaCapes(bolsa.getSiglaBolsa());				
				
				addBolsa.setIdFinanciador(bolsa.getIdAgenciaFomento());
				addBolsa.setNomeFinanciador(bolsa.getNomeAgenciaFomento());
				addBolsa.setIdTipoDocumento(bolsa.getTipoDocumentoAgenciaFomento()!= null ? TipoIdentificadorRegistrado.getIdTipoIdentificador(bolsa.getTipoDocumentoAgenciaFomento()) : null);
				addBolsa.setTipoDocumento(bolsa.getTipoDocumentoAgenciaFomento());
				addBolsa.setNumeroDocumento(bolsa.getDocumentoAgenciaFomento());
				
				listaAddBolsa.add(addBolsa);
				
					
			}
		}
		
		if(ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasSacLegadoDTO())) {
			for(BolsaSacLegadoDTO bolsa : dadosBolsa.getBolsasSacLegadoDTO()) {
				
				AddBolsaDiscente addBolsa = new AddBolsaDiscente();
                addBolsa.setTipoBolsa(AddBolsaDiscente.BOLSA_SAC_LEGADO);
				addBolsa.setAddDiscente(addDiscente);
				addBolsa.setSituacao(bolsa.getSituacaoBolsa());
				addBolsa.setDataInicio(bolsa.getInicioBolsa() != null ? bolsa.getInicioBolsa().toGregorianCalendar().getTime(): null);
				addBolsa.setDataFim(bolsa.getFimBolsa() != null ?  bolsa.getFimBolsa().toGregorianCalendar().getTime(): null);
				//No servico as vezes vem o nome da IES no campo sigla
				addBolsa.setNmIes(bolsa.getSiglaIes());
				addBolsa.setModalidadeBolsa(bolsa.getModalidadeBolsa());				
				addBolsa.setNmProgramaCapes(bolsa.getNomeBolsa());
				addBolsa.setSgProgramaCapes(bolsa.getSiglaBolsa());

                addBolsa.setIdFinanciador(bolsa.getIdAgenciaFomento());
                addBolsa.setNomeFinanciador(bolsa.getNomeAgenciaFomento());
                addBolsa.setIdTipoDocumento(bolsa.getTipoDocumentoAgenciaFomento() != null ? TipoIdentificadorRegistrado.getIdTipoIdentificador( bolsa.getTipoDocumentoAgenciaFomento() ) : null);
                addBolsa.setTipoDocumento(bolsa.getTipoDocumentoAgenciaFomento());
                addBolsa.setNumeroDocumento(bolsa.getDocumentoAgenciaFomento());
				
				listaAddBolsa.add(addBolsa);
				
							
			}
		}
		
		
		if(ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasExteriorLegadoDTO())) {
			for(BolsaExteriorLegadoDTO bolsa : dadosBolsa.getBolsasExteriorLegadoDTO()) {
				
				AddBolsaDiscente addBolsa = new AddBolsaDiscente();
                addBolsa.setTipoBolsa(AddBolsaDiscente.BOLSA_EXTERIOR_LEGADO);
				addBolsa.setAddDiscente(addDiscente);
				addBolsa.setSituacao(bolsa.getSituacaoBolsa());
				addBolsa.setDataInicio(bolsa.getInicioBolsa() != null ? bolsa.getInicioBolsa().toGregorianCalendar().getTime() : null);
				addBolsa.setDataFim(bolsa.getFimBolsa()!= null ? bolsa.getFimBolsa().toGregorianCalendar().getTime(): null);
				//No servico as vezes vem o nome da IES no campo sigla
				addBolsa.setNmIes(bolsa.getSiglaIes());
				addBolsa.setModalidadeBolsa(bolsa.getModalidadeBolsa());
				
				addBolsa.setIdProgramaCapes(bolsa.getIdBolsa());
				addBolsa.setNmProgramaCapes(bolsa.getNomeBolsa());
				addBolsa.setSgProgramaCapes(bolsa.getSiglaBolsa());
				
				listaAddBolsa.add(addBolsa);
				
				
							
			}
		}
		
		if(ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasSgbCapesDTO())) {
			for(BolsaSgbCapesDTO bolsa : dadosBolsa.getBolsasSgbCapesDTO()) {
				
				AddBolsaDiscente addBolsa = new AddBolsaDiscente();
                addBolsa.setTipoBolsa(AddBolsaDiscente.BOLSA_SGB_CAPES);
				addBolsa.setAddDiscente(addDiscente);
				addBolsa.setSituacao(bolsa.getSituacaoBolsa());
				addBolsa.setDataInicio(bolsa.getInicioBolsa() != null ? bolsa.getInicioBolsa().toGregorianCalendar().getTime(): null);
				addBolsa.setDataFim(bolsa.getFimBolsa() != null ? bolsa.getFimBolsa().toGregorianCalendar().getTime() : null);
				//No servico as vezes vem o nome da IES no campo sigla
				addBolsa.setNmIes(bolsa.getSiglaIes());
				addBolsa.setModalidadeBolsa(bolsa.getModalidadeBolsa());
				addBolsa.setIdProgramaCapes(bolsa.getIdBolsa());
				addBolsa.setNmProgramaCapes(bolsa.getNomeBolsa());
				addBolsa.setSgProgramaCapes(bolsa.getSiglaBolsa());

                addBolsa.setIdFinanciador(bolsa.getIdAgenciaFomento());
                addBolsa.setNomeFinanciador(bolsa.getNomeAgenciaFomento());
                addBolsa.setIdTipoDocumento(bolsa.getTipoDocumentoAgenciaFomento() != null ? TipoIdentificadorRegistrado.getIdTipoIdentificador(bolsa.getTipoDocumentoAgenciaFomento()):null);
                addBolsa.setTipoDocumento(bolsa.getTipoDocumentoAgenciaFomento());
                addBolsa.setNumeroDocumento(bolsa.getDocumentoAgenciaFomento());

				
				listaAddBolsa.add(addBolsa);
				
				
							
			}
		}
		
		if(ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasScbaDTO())) {
			for(BolsaScbaDTO bolsa : dadosBolsa.getBolsasScbaDTO()) {
				
				AddBolsaDiscente addBolsa = new AddBolsaDiscente();
                addBolsa.setTipoBolsa(AddBolsaDiscente.BOLSA_SCBA);
				addBolsa.setAddDiscente(addDiscente);
				addBolsa.setSituacao(bolsa.getSituacaoBolsa());
				addBolsa.setDataInicio(bolsa.getInicioBolsa()!=null ? bolsa.getInicioBolsa().toGregorianCalendar().getTime() : null);
				addBolsa.setDataFim(bolsa.getFimBolsa().toGregorianCalendar().getTime());
				//No servico as vezes vem o nome da IES no campo sigla
				addBolsa.setNmIes(bolsa.getSiglaIes());
				addBolsa.setModalidadeBolsa(bolsa.getModalidadeBolsa());				
				addBolsa.setNmProgramaCapes(bolsa.getNomeBolsa());
				addBolsa.setSgProgramaCapes(bolsa.getSiglaBolsa());

                addBolsa.setIdFinanciador(bolsa.getIdAgenciaFomento());
                addBolsa.setNomeFinanciador(bolsa.getNomeAgenciaFomento());
                addBolsa.setIdTipoDocumento(bolsa.getTipoDocumentoAgenciaFomento() != null ? TipoIdentificadorRegistrado.getIdTipoIdentificador(bolsa.getTipoDocumentoAgenciaFomento()):null);
                addBolsa.setTipoDocumento(bolsa.getTipoDocumentoAgenciaFomento());
                addBolsa.setNumeroDocumento(bolsa.getDocumentoAgenciaFomento());
				
				listaAddBolsa.add(addBolsa);				
							
			}
		}
		
		if(ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasDeclaratoriaDTO())) {
			for(BolsaDeclaratoriaDTO bolsa : dadosBolsa.getBolsasDeclaratoriaDTO()) {				
				
				AddBolsaDiscente addBolsa = new AddBolsaDiscente();
                addBolsa.setTipoBolsa(AddBolsaDiscente.BOLSA_DECLARATORIA);
				addBolsa.setAddDiscente(addDiscente);
				addBolsa.setSituacao(bolsa.getSituacaoBolsa());
				addBolsa.setDataInicio(bolsa.getInicioBolsa() != null ? bolsa.getInicioBolsa().toGregorianCalendar().getTime():null);
				addBolsa.setDataFim(bolsa.getFimBolsa() != null ? bolsa.getFimBolsa().toGregorianCalendar().getTime():null);
				//No servico as vezes vem o nome da IES no campo sigla
				addBolsa.setNmIes(bolsa.getSiglaIes());
				addBolsa.setModalidadeBolsa(bolsa.getModalidadeBolsa());				
				addBolsa.setIdProgramaCapes(bolsa.getIdBolsa());
				addBolsa.setNmProgramaCapes("DECLARATORIA");
				addBolsa.setSgProgramaCapes("DEC");

                addBolsa.setIdFinanciador(bolsa.getIdAgenciaFomento());
                addBolsa.setNomeFinanciador(bolsa.getNomeAgenciaFomento());
                addBolsa.setIdTipoDocumento(bolsa.getTipoDocumentoAgenciaFomento()!=null? TipoIdentificadorRegistrado.getIdTipoIdentificador(bolsa.getTipoDocumentoAgenciaFomento()):null);
                addBolsa.setTipoDocumento(bolsa.getTipoDocumentoAgenciaFomento());
                addBolsa.setNumeroDocumento(bolsa.getDocumentoAgenciaFomento());


				
				listaAddBolsa.add(addBolsa);
				
							
			}
		}
		
		if(ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasSgbFndeDTO())) {
			for(BolsaSgbFndeDTO bolsa : dadosBolsa.getBolsasSgbFndeDTO()) {
				
				AddBolsaDiscente addBolsa = new AddBolsaDiscente();
                addBolsa.setTipoBolsa(AddBolsaDiscente.BOLSA_SGB_FNDE);
				addBolsa.setAddDiscente(addDiscente);
				addBolsa.setSituacao(bolsa.getSituacaoBolsa());
				addBolsa.setDataInicio(bolsa.getInicioBolsa()!=null    ?  bolsa.getInicioBolsa().toGregorianCalendar().getTime() : null);
				addBolsa.setDataFim(   bolsa.getFimBolsa() != null     ?  bolsa.getFimBolsa().toGregorianCalendar().getTime() : null);
				//No servico as vezes vem o nome da IES no campo sigla
				addBolsa.setNmIes(bolsa.getSiglaIes());
				addBolsa.setModalidadeBolsa(bolsa.getModalidadeBolsa());				
				addBolsa.setNmProgramaCapes(bolsa.getNomeBolsa());
				addBolsa.setSgProgramaCapes(bolsa.getSiglaBolsa());
				
				listaAddBolsa.add(addBolsa);
							
			}
		}
		
		if(ValidatorUtil.isNotEmpty(dadosBolsa.getBolsasCnpqDTO())) {
			String cnpjCnpq = parametroDao.getParametro(ParametrosGerais.CNPJ_CNPQ);
			Financiador financiadorCNPQ = financiadorDao.findFinanciadorByCnpj(cnpjCnpq);
			
			for(BolsaCnpqDTO bolsa : dadosBolsa.getBolsasCnpqDTO()) {
				
				AddBolsaDiscente addBolsa = new AddBolsaDiscente();
				addBolsa.setAddDiscente(addDiscente);
                addBolsa.setTipoBolsa(AddBolsaDiscente.BOLSA_CNPQ);
				addBolsa.setModalidadeBolsa(bolsa.getModalidadeBolsa());
				addBolsa.setDataInicio(bolsa.getInicioBolsa()!=null ? CalendarUtil.criarData(bolsa.getInicioBolsa(), "yyyyMM"):null);
				addBolsa.setDataFim(bolsa.getFimBolsa()!=null ? CalendarUtil.criarData(bolsa.getFimBolsa(), "yyyyMM"):null);
				
				addBolsa.setIdFinanciador(financiadorCNPQ.getId());
				addBolsa.setNomeFinanciador(financiadorCNPQ.getPessoa().getNmPessoa());
                addBolsa.setIdTipoDocumento(financiadorCNPQ.getPessoa().getTipoIdentificador().getId());
                addBolsa.setTipoDocumento(financiadorCNPQ.getPessoa().getTipoIdentificador().getDsTipoIdentificador());
                addBolsa.setNumeroDocumento(financiadorCNPQ.getPessoa().getDsIdentificadorRegistrado());
				
				listaAddBolsa.add(addBolsa);
							
			}
		}
		
		return listaAddBolsa;
	}

	/**
	 * Coleta as informações das orientações do discente
	 * @param addDiscente
	 * @param orientadores
	 * @param mapaDocente
	 * @param mapaParticipante
	 * @return
	 */
	public List<AddOrientacao> coletarOrientadores(AddDiscente addDiscente, List<Orientacao> orientadores, Map<RelacionamentoPessoa, Docente> mapaDocente,
												   Map<RelacionamentoPessoa, ParticipanteProgramaIes> mapaParticipante, Map<RelacionamentoPessoa, PosDoc> mapaPosDoc) {
		
		List<AddOrientacao> listaAddOrientacao = new ArrayList<>();
		
		if(isNotEmpty(orientadores)){
			
			for(Orientacao orientador : orientadores){
				
				AddOrientacao addOrientador = new AddOrientacao();
				addOrientador.setAddDiscente(addDiscente);
				addOrientador.setAddPrograma(addDiscente.getAddPrograma());
				addOrientador.setIdOrientacao(orientador.getId());
				addOrientador.setDataInicio(orientador.getInicio());
				addOrientador.setDataFim(orientador.getFim());
				addOrientador.setPrincipal(orientador.isInPrincipal());
				
				if(orientador.getRelacionamentoOrientador().isDocente()){
					
					Docente docente = mapaDocente.get(orientador.getRelacionamentoOrientador());
					if(isNotEmpty(docente)){
						addOrientador.setIdDocente(docente.getId());
					}
					
				}else if(orientador.getRelacionamentoOrientador().isParticipanteExterno()){
					
					ParticipanteProgramaIes part = mapaParticipante.get(orientador.getRelacionamentoOrientador());
					if(isNotEmpty(part)){
						addOrientador.setIdParticipante(part.getId());
					}
					
				} else if (orientador.getRelacionamentoOrientador().isPosDoc()) {
					PosDoc posDoc = mapaPosDoc.get(orientador.getRelacionamentoOrientador());
					if (isNotEmpty(posDoc))
						addOrientador.setIdPosDoc(posDoc.getId());
				}
				
				//Adiciona apenas se existe o docente, participante externo ou o pós-doc
				if(isNotEmpty(addOrientador.getIdDocente()) || isNotEmpty(addOrientador.getIdParticipante()) || isNotEmpty(addOrientador.getIdPosDoc())){
					listaAddOrientacao.add(addOrientador);
				}
			}
		}
		
		return listaAddOrientacao;
	}
	
	/**
	 * Coleta os afastamentos do discente
	 * @param d
	 * @param addDiscente
	 */
	public void coletaAfastamentosDiscente(List<DiscenteAfastamento> afastamentos, AddDiscente addDiscente) {
		if(isNotEmpty(afastamentos)){
			addDiscente.setAddDiscenteAfastamentos(new ArrayList<AddDiscenteAfastamento>());
			for (DiscenteAfastamento discenteAfastamento : afastamentos) {
				AddDiscenteAfastamento addDiscenteAfastamento = new AddDiscenteAfastamento();
				addDiscenteAfastamento.setIdMotivoAfastamento(discenteAfastamento.getId());
				addDiscenteAfastamento.setAddDiscente(addDiscente);
				addDiscenteAfastamento.setDsMotivoAfastamento(discenteAfastamento.getMotivoAfastamento().getDenominacao());
				addDiscenteAfastamento.setDtInicioAfastamento(discenteAfastamento.getDtInicioAfastamento());
				addDiscenteAfastamento.setDtFimAfastamento(discenteAfastamento.getDtFimAfastamento());
				addDiscenteAfastamento.setDhUltimaAlteracao(discenteAfastamento.getDhUltimaAlteracao());
				if(discenteAfastamento.getDsUsuarioUltimaAlteracao() != null) {
				addDiscenteAfastamento.setDsUsuarioUltimaAlteracao(discenteAfastamento.getDsUsuarioUltimaAlteracao());
				}else {
					addDiscenteAfastamento.setDsUsuarioUltimaAlteracao("WEBSUCUPIRA");
				}
				addDiscente.getAddDiscenteAfastamentos().add(addDiscenteAfastamento);
				
			}
			
		}
	}

}
