package br.gov.capes.sucupira.ppgcoleta.negocio;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.ejb.Stateless;
import javax.ejb.TransactionManagement;
import javax.ejb.TransactionManagementType;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.servlet.http.HttpServletResponse;
import javax.transaction.UserTransaction;

import org.joda.time.LocalDateTime;

import com.google.common.base.Joiner;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroDao;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dto.ColetaBolsaAnoIes;
import br.gov.capes.sucupira.coletaonline.dto.ColetaDiscenteBolsaAnoIes;
import br.gov.capes.sucupira.coletaonline.dto.SituacaoAddDiscenteDto;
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
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBolsaDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.TratadorDiscentesColetaBolsa;
import br.gov.capes.sucupira.ppgcoleta.envio.coletadados.util.DadosPersistenciaEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.InformacoesContextoEnvioColeta;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por persistir os dados do envio do coleta.
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
@TransactionManagement(TransactionManagementType.BEAN)
public class ProcessadorColetaBolsaDiscente extends ProcessadorSucupira{

	@Resource
	private UserTransaction tx;
	
	@Inject
	private DiscenteDao discenteDao;
		
	@Inject
	private BolsaServiceHelper bolsaServiceHelper;
	
	@Inject
	private FinanciadorDao financiadorDao;
	
	@Inject
	private ParametroDao parametroDao;
	
	public DadosPersistenciaEnvioColeta executarColetaDados(List<Integer> listaSituacaoDiscente) throws DAOException {
		DadosPersistenciaEnvioColeta dados = new DadosPersistenciaEnvioColeta();
		String listaIdsSituacao = Joiner.on(',').join(listaSituacaoDiscente);
		List<ColetaBolsaAnoIes> coletaBolsaAnoIes = discenteDao.getListaAnosIes(listaIdsSituacao);
		
		String cnpjCnpq = parametroDao.getParametro(ParametrosGerais.CNPJ_CNPQ);
		
		Financiador financiadorCNPQ = financiadorDao.findFinanciadorByCnpj(cnpjCnpq);
		
		Integer numeroBolsas = Integer.parseInt(parametroDao.findByCodigo(ParametrosGerais.NUMERO_DISCENTES_SERVICO_BOLSA).getValor());
		
		int i = 0;
		List<Long> codigoDiscente = new ArrayList<>();
		List<TratadorDiscentesColetaBolsa> listaTratador = new ArrayList<>();
		for (ColetaBolsaAnoIes coleta : coletaBolsaAnoIes) {
			InformacoesContextoEnvioColeta info = new InformacoesContextoEnvioColeta();
			TratadorDiscentesColetaBolsa tratador = new TratadorDiscentesColetaBolsa();
			tratador.setAnoBase(coleta.getAnoBase());
			List<ColetaDiscenteBolsaAnoIes> discentes = discenteDao.getListaDiscentesPorIesAnoBase(listaIdsSituacao, coleta.getAnoBase());	
			Map<Pessoa, IdentificadorRegistrado> mapPessoa = new HashMap<Pessoa, IdentificadorRegistrado>();
			List<AddDiscente> listaDiscentes = new ArrayList<>();
			for(ColetaDiscenteBolsaAnoIes discente : discentes) {
				i++;
				IdentificadorRegistrado identificador = new IdentificadorRegistrado();
				identificador.setNumeroIdentificadorRegistrado(discente.getNumeroIdentificador());
				TipoIdentificadorRegistrado tipo = getGenericDao().findByPrimaryKey(TipoIdentificadorRegistrado.class, discente.getTipoIdentificador());
				identificador.setTipoIdentificadorRegistrado(tipo);
				@SuppressWarnings("serial")
				Pessoa pessoa = getGenericDao().findByPrimaryKey(Pessoa.class, discente.getIdPessoa());
				if (pessoa!=null) {
					pessoa.setNmPessoa(discente.getNmPessoa());
					identificador.setPessoa(pessoa);
					mapPessoa.put(pessoa, identificador);
					
					AddDiscente addDiscente = getGenericDao().findByPrimaryKey(AddDiscente.class, discente.getIdAddDiscente());
					codigoDiscente.add(addDiscente.getId());
					listaDiscentes.add(addDiscente);
				}
			}
			info.setIdentificadoresPessoa(mapPessoa);
						
			preencherInformacoesBolsa(info, coleta.getAnoBase(), numeroBolsas);

			tratador.setListaAddDiscentes(listaDiscentes);
			tratador.setInfo(info);
			listaTratador.add(tratador);
		}
		List<AddBolsaDiscente> listaAddBolsa = new ArrayList<>();
		for (TratadorDiscentesColetaBolsa tratador : listaTratador) {
			InformacoesContextoEnvioColeta info = tratador.getInfo();
			for(AddDiscente addDiscente : tratador.getListaAddDiscentes()) {
				if (info.getBolsaDiscente().get(addDiscente.getNumeroDocumento())!=null) {
					listaAddBolsa = coletarBolsas(addDiscente, info.getBolsaDiscente().get(addDiscente.getNumeroDocumento()), financiadorCNPQ, tratador.getAnoBase());
					dados.getListaAddBolsaDiscente().addAll(listaAddBolsa);
				}
			}
		}

		try {
			for(AddBolsaDiscente bolsa : dados.getListaAddBolsaDiscente()) {
				Calendar cal = Calendar.getInstance();
			    cal.setTime(bolsa.getDataInicio());
			    int ano = cal.get(Calendar.YEAR);
				if (ano<=(bolsa.getAddDiscente().getAddPrograma().getCalendario().getAnoBase()))
					save(bolsa);
			}
			getArquivo(dados);
		}catch(Exception e) {
			System.out.println(e.getLocalizedMessage());
		}
		return dados;
	}
	
	private void getArquivo(DadosPersistenciaEnvioColeta dados) throws IOException {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        facesContext.responseComplete();
        
        HttpServletResponse response = (HttpServletResponse) facesContext.getExternalContext().getResponse();

        response.setContentType("text/plain");
        response.setHeader("Content-Disposition", "attachment;filename=retorno_coleta_bolsa.txt");
        List<String> listaCodigos = new ArrayList<>();
        try (OutputStream out = response.getOutputStream()) {
        	out.write(("ANO_BASE;PROGRAMA;ID_DISCENTE;ID_ADD_DISCENTE;NOME;NM_FINANCIADOR;NM_PROGRAMA_CAPES;SG_PROGRAMA_CAPES;DT_INICIO;DT_FIM"+"\n").getBytes());
            for (AddBolsaDiscente bolsa : dados.getListaAddBolsaDiscente()) {
                out.write((bolsa.getAddDiscente().getAddPrograma().getCalendario().getAnoBase()+";"+
	   			           bolsa.getAddDiscente().getAddPrograma().getCodigoPrograma()+";"+
	   			           bolsa.getAddDiscente().getIdDiscente()+";"+
            	           bolsa.getAddDiscente().getId()+";"+
		                   bolsa.getAddDiscente().getNome()+";"+
                		   bolsa.getNomeFinanciador()+";"+
	   			           bolsa.getNmProgramaCapes()+";"+
	   			           bolsa.getSgProgramaCapes()+";"+
	   			           CalendarUtil.formatDate(bolsa.getDataInicio())+";"+
	   			           CalendarUtil.formatDate(bolsa.getDataFim())+"\n").getBytes());
            }
            out.flush();
        }
	}
	
	private void preencherInformacoesBolsa(InformacoesContextoEnvioColeta info, int anoBase, Integer numeroBolsas) throws DAOException {
		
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
			
			System.out.println("Iniciando serviço de recuperação de bolsas. "+LocalDateTime.now());
			
			List<DadosBolsaDTO> listaBolsasDiscenteDTO = bolsaServiceHelper.recuperaDadosBolsasEmLote(listaDadosBolsaDTO, anoBase, numeroBolsas);
			
			System.out.println("Bolsas Recuperadas. "+LocalDateTime.now());
			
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

public List<AddBolsaDiscente> coletarBolsas(AddDiscente addDiscente, DadosBolsaDTO dadosBolsa, Financiador financiadorCNPQ, Integer anoBase) {
		
		List<AddBolsaDiscente> listaAddBolsa = new ArrayList<>();
		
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
			System.out.println("Bolsas Exterior Legado capturadas. "+LocalDateTime.now());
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

	public List<SituacaoAddDiscenteDto> getListaSituacaoDiscentes(){
		return discenteDao.retornaListaSituacaoAddDiscente();
	}
}