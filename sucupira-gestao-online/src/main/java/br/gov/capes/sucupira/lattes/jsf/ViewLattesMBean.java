package br.gov.capes.sucupira.lattes.jsf;

import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;

import org.apache.commons.lang.math.NumberUtils;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.ServiceException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.lattes.dao.DocenteCurriculoDao;
import br.gov.capes.sucupira.lattes.dominio.PessoaConsultaLattes;
import br.gov.capes.sucupira.lattes.exception.LeituraCurriculoLattesException;
import br.gov.capes.sucupira.lattes.exception.MensagemExceptionLattes;
import br.gov.capes.sucupira.webservice.lattes.ServiceCurriculoLattes;
import br.gov.capes.sucupira.webservice.lattes.dominio.APRESENTACAODETRABALHO;
import br.gov.capes.sucupira.webservice.lattes.dominio.ARTIGOPUBLICADO;
import br.gov.capes.sucupira.webservice.lattes.dominio.ATUACAOPROFISSIONAL;
import br.gov.capes.sucupira.webservice.lattes.dominio.AUTORES;
import br.gov.capes.sucupira.webservice.lattes.dominio.CAPITULODELIVROPUBLICADO;
import br.gov.capes.sucupira.webservice.lattes.dominio.CARTAMAPAOUSIMILAR;
import br.gov.capes.sucupira.webservice.lattes.dominio.CURRICULOVITAE;
import br.gov.capes.sucupira.webservice.lattes.dominio.CURSODECURTADURACAOMINISTRADO;
import br.gov.capes.sucupira.webservice.lattes.dominio.DADOSGERAIS;
import br.gov.capes.sucupira.webservice.lattes.dominio.DEMAISTIPOSDEPRODUCAOTECNICA;
import br.gov.capes.sucupira.webservice.lattes.dominio.DESENVOLVIMENTODEMATERIALDIDATICOOUINSTRUCIONAL;
import br.gov.capes.sucupira.webservice.lattes.dominio.DOUTORADO;
import br.gov.capes.sucupira.webservice.lattes.dominio.EDITORACAO;
import br.gov.capes.sucupira.webservice.lattes.dominio.ENDERECOPROFISSIONAL;
import br.gov.capes.sucupira.webservice.lattes.dominio.FORMACAOCOMPLEMENTAR;
import br.gov.capes.sucupira.webservice.lattes.dominio.FORMACAOCOMPLEMENTARCURSODECURTADURACAO;
import br.gov.capes.sucupira.webservice.lattes.dominio.GRADUACAO;
import br.gov.capes.sucupira.webservice.lattes.dominio.LIVROPUBLICADOOUORGANIZADO;
import br.gov.capes.sucupira.webservice.lattes.dominio.MANUTENCAODEOBRAARTISTICA;
import br.gov.capes.sucupira.webservice.lattes.dominio.MAQUETE;
import br.gov.capes.sucupira.webservice.lattes.dominio.MESTRADO;
import br.gov.capes.sucupira.webservice.lattes.dominio.MIDIASOCIALWEBSITEBLOG;
import br.gov.capes.sucupira.webservice.lattes.dominio.ORGANIZACAODEEVENTO;
import br.gov.capes.sucupira.webservice.lattes.dominio.OUTRAPRODUCAOBIBLIOGRAFICA;
import br.gov.capes.sucupira.webservice.lattes.dominio.OUTRAPRODUCAOTECNICA;
import br.gov.capes.sucupira.webservice.lattes.dominio.PARTICIPACAOEMPROJETO;
import br.gov.capes.sucupira.webservice.lattes.dominio.POSDOUTORADO;
import br.gov.capes.sucupira.webservice.lattes.dominio.PROGRAMADERADIOOUTV;
import br.gov.capes.sucupira.webservice.lattes.dominio.PROJETODEPESQUISA;
import br.gov.capes.sucupira.webservice.lattes.dominio.RELATORIODEPESQUISA;
import br.gov.capes.sucupira.webservice.lattes.dominio.TRABALHOEMEVENTOS;
import br.gov.capes.sucupira.webservice.lattes.dominio.TRABALHOTECNICO;
import br.gov.capes.sucupira.webservice.lattes.dominio.VINCULOS;

@Named
@RequestScoped
public class ViewLattesMBean extends ProgramaIesMBean<Docente>{	
	
	private static final String TRANSACAO = "portais.coordPrograma.importarCurriculoLattes";
	
	@Inject
	private ServiceCurriculoLattes serviceLattes;
	
	@Inject
	private LeitorCurriculoLattes leitor;
	
	private CURRICULOVITAE curriculoVitae = new CURRICULOVITAE();
	
	/**
	 * @first indica o id da pessoa
	 * @second indica o número do docuemnto
	 */
	private Pair<Long, String> documentoPessoa;
	
	public String visualizarCurriculoLattes() throws ServiceException, IOException{
		checkTransacao(TRANSACAO);
		
		long idDocente = getParameterLong("id_docente");
		
		Docente docente = getDao(DocenteDao.class).findByPrimaryKey(Docente.class,idDocente);
		
		String idLattes = getIdentificadorLattes(docente.getPessoa().getId());
		
		if(ValidatorUtil.isEmpty(idLattes)){
			addMensagemAviso(MensagemExceptionLattes.USUARIO_SEM_IDENTIFICADOR_LATTES_NO_SUCUPIRA);
			return null;
		}else{
			ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
			externalContext.redirect("http://lattes.cnpq.br/" + idLattes);
			return null;
		}
	}
	
	private String getIdentificadorLattes(long idPessoa) throws ServiceException {
		PessoaConsultaLattes pessoa = getDao(DocenteCurriculoDao.class).findByPessoa(idPessoa);
		
		String idLattes = new String();
		
		if(ValidatorUtil.isNotEmpty(pessoa.getLattes()))
			idLattes = pessoa.getLattes();
		
		if(ValidatorUtil.isEmpty(idLattes) && ValidatorUtil.isNotEmpty(pessoa.getCpf()))
			idLattes = serviceLattes.getService().getIdentificadorCNPq(pessoa.getCpf());
		
		if(ValidatorUtil.isEmpty(idLattes) && ValidatorUtil.isNotEmpty(pessoa.getPassaporte()))
			idLattes = serviceLattes.getService().getIdentificadorCNPq(pessoa.getPassaporte());
		
		return idLattes;
	}
	
	public void visualizar() throws ConfiguracaoAmbienteException, JAXBException, UnsupportedEncodingException, FileNotFoundException, ArqException{
		documentoPessoa = getPessoaDocumento();
		
		Long idPessoa = documentoPessoa.getFirst();
//		String documento = documentoPessoa.getSecond();
		
		try {
			String xmlCurriculo = leitor.getXMLCurriculoLattes(idPessoa);
			
			if(!ValidatorUtil.isEmpty(xmlCurriculo)) {
				JAXBContext jc = JAXBContext.newInstance( "br.gov.capes.sucupira.webservice.lattes.dominio" );
				Unmarshaller u = jc.createUnmarshaller();		
				curriculoVitae =  (CURRICULOVITAE) u.unmarshal(new ByteArrayInputStream(xmlCurriculo.getBytes("ISO-8859-1")));				
			} else {
				addMensagemAviso(MensagemExceptionLattes.DOCENTE_SEM_CURRICULO_SUCUPIRA);
				return;
			}	
		} catch (LeituraCurriculoLattesException e) {
			addMensagemAviso(e.getMessage());
			return;
		}
	}
	
	private Pair<Long, String> getPessoaDocumento(){
		Pessoa pessoa = getPessoa();
		
		if(ValidatorUtil.isEmpty(pessoa))
			new Pair<Long, String>(null, null);
		
		String documento = null;
		if(pessoa.getTipoIdentificador() != null && pessoa.getTipoIdentificador().isCPF())
			documento = pessoa.getDsIdentificadorRegistrado();
		
		return new Pair<Long, String>(pessoa.getId(), documento);
	}
	
	private Pessoa getPessoa(){
		Long idPessoa = getParameterLong("id_pessoa");
		if(ValidatorUtil.isNotEmpty(idPessoa))
			return getDao(DocenteDao.class).findByPrimaryKey(Pessoa.class,idPessoa);
		
		Long idDocente = getParameterLong("id_docente");
		if(ValidatorUtil.isNotEmpty(idDocente)){
			Docente docente = getDao(DocenteDao.class).findByPrimaryKey(Docente.class,idDocente);
			return docente.getPessoa();
		}
		
		return null;
	}
	
	public DADOSGERAIS getDADOSGERAIS() {
		return curriculoVitae.getDADOSGERAIS();
	}
	
	public List<GRADUACAO> getGRADUACAO() {		
		if(curriculoVitae.getDADOSGERAIS()!=null && curriculoVitae.getDADOSGERAIS().getFORMACAOACADEMICATITULACAO()!=null) {
			return curriculoVitae.getDADOSGERAIS().getFORMACAOACADEMICATITULACAO().getGRADUACAO();
		}
		return null;		
	}
	
	public List<MESTRADO> getMESTRADO() {
		if(curriculoVitae.getDADOSGERAIS()!=null && curriculoVitae.getDADOSGERAIS().getFORMACAOACADEMICATITULACAO()!=null) {
			return curriculoVitae.getDADOSGERAIS().getFORMACAOACADEMICATITULACAO().getMESTRADO();
		}
		return null;
	}
	
	public List<DOUTORADO> getDOUTORADO() {
		if(curriculoVitae.getDADOSGERAIS()!=null && curriculoVitae.getDADOSGERAIS().getFORMACAOACADEMICATITULACAO()!=null) {
			return curriculoVitae.getDADOSGERAIS().getFORMACAOACADEMICATITULACAO().getDOUTORADO();
		}
		return null;
	}
	
	public List<POSDOUTORADO> getPOSDOUTORADO() {
		if(curriculoVitae.getDADOSGERAIS() !=null &&curriculoVitae.getDADOSGERAIS().getFORMACAOACADEMICATITULACAO() != null) {
			return curriculoVitae.getDADOSGERAIS().getFORMACAOACADEMICATITULACAO().getPOSDOUTORADO();
		}
		return null;		
	}	
	
	public List<FORMACAOCOMPLEMENTARCURSODECURTADURACAO> getFORMACAOCOMPLEMENTARCURSODECURTADURACAO() {
		ArrayList<FORMACAOCOMPLEMENTARCURSODECURTADURACAO> lista = new ArrayList<FORMACAOCOMPLEMENTARCURSODECURTADURACAO>();
		
		if(curriculoVitae.getDADOSCOMPLEMENTARES() !=null && curriculoVitae.getDADOSCOMPLEMENTARES() !=null) {
			for(FORMACAOCOMPLEMENTAR fc : curriculoVitae.getDADOSCOMPLEMENTARES().getFORMACAOCOMPLEMENTAR()) {
				for(FORMACAOCOMPLEMENTARCURSODECURTADURACAO cursoCurtaDuracao : fc.getFORMACAOCOMPLEMENTARCURSODECURTADURACAO()) {
					lista.add(cursoCurtaDuracao);
				}
			}
		}
		
		return lista;
	}
	
	public List<ATUACAOPROFISSIONAL> getATUACAOPROFISSIONAL() {
		if(curriculoVitae.getDADOSGERAIS() !=null && curriculoVitae.getDADOSGERAIS().getATUACOESPROFISSIONAIS() !=null) {
			return curriculoVitae.getDADOSGERAIS().getATUACOESPROFISSIONAIS().getATUACAOPROFISSIONAL(); 
		}
		return null;		
	}
	
	public List<PROJETODEPESQUISA> getPROJETODEPESQUISA() {		
		List<PROJETODEPESQUISA> projetos = new ArrayList<PROJETODEPESQUISA>();		
		if(getATUACAOPROFISSIONAL()!= null) {
			for(ATUACAOPROFISSIONAL atuacaoProf : getATUACAOPROFISSIONAL()) {				
				if(atuacaoProf.getATIVIDADESDEPARTICIPACAOEMPROJETO() != null && atuacaoProf.getATIVIDADESDEPARTICIPACAOEMPROJETO().getPARTICIPACAOEMPROJETO() != null) {
					for(PARTICIPACAOEMPROJETO partProjetos : atuacaoProf.getATIVIDADESDEPARTICIPACAOEMPROJETO().getPARTICIPACAOEMPROJETO()) {						
						if(partProjetos.getPROJETODEPESQUISA()!=null) {
							for(PROJETODEPESQUISA proj : partProjetos.getPROJETODEPESQUISA()) {
								projetos.add(proj);
							}
						}
					}
				}
			}
						
			if(ValidatorUtil.isNotEmpty(projetos)){
				Collections.sort((List<PROJETODEPESQUISA>)projetos, new Comparator<PROJETODEPESQUISA>() {
					@Override
					public int compare(PROJETODEPESQUISA a1, PROJETODEPESQUISA a2) {
						return comparaAnos(a1.getANOFIM(), a2.getANOFIM());
					}
				});
			}
		}
		return projetos;		
	}
	
	public List<ARTIGOPUBLICADO> getARTIGOPUBLICADO() {
		if(curriculoVitae.getPRODUCAOBIBLIOGRAFICA() !=null && curriculoVitae.getPRODUCAOBIBLIOGRAFICA().getARTIGOSPUBLICADOS()!=null) {
			List<ARTIGOPUBLICADO> lista = curriculoVitae.getPRODUCAOBIBLIOGRAFICA().getARTIGOSPUBLICADOS().getARTIGOPUBLICADO();
			
			if(ValidatorUtil.isNotEmpty(lista)){
				Collections.sort((List<ARTIGOPUBLICADO>)lista, new Comparator<ARTIGOPUBLICADO>() {
					@Override
					public int compare(ARTIGOPUBLICADO a1, ARTIGOPUBLICADO a2) {
						return comparaAnos(a1.getDADOSBASICOSDOARTIGO().getANOPRODUCAO(), a2.getDADOSBASICOSDOARTIGO().getANOPRODUCAO());
					}
				});
			}
			
			return lista;
		}
		return null;
	}
	
	public List<LIVROPUBLICADOOUORGANIZADO> getLIVROPUBLICADOOUORGANIZADO() {
		if(curriculoVitae.getPRODUCAOBIBLIOGRAFICA()!= null && curriculoVitae.getPRODUCAOBIBLIOGRAFICA().getLIVROSECAPITULOS() != null 
				&& curriculoVitae.getPRODUCAOBIBLIOGRAFICA().getLIVROSECAPITULOS().getLIVROSPUBLICADOSOUORGANIZADOS() != null) {
			List<LIVROPUBLICADOOUORGANIZADO> lista = curriculoVitae.getPRODUCAOBIBLIOGRAFICA().getLIVROSECAPITULOS().getLIVROSPUBLICADOSOUORGANIZADOS().getLIVROPUBLICADOOUORGANIZADO();
			
			if(ValidatorUtil.isNotEmpty(lista)){
				Collections.sort((List<LIVROPUBLICADOOUORGANIZADO>)lista, new Comparator<LIVROPUBLICADOOUORGANIZADO>() {
					@Override
					public int compare(LIVROPUBLICADOOUORGANIZADO a1, LIVROPUBLICADOOUORGANIZADO a2) {
						return comparaAnos(a1.getDADOSBASICOSDOLIVRO().getANOPRODUCAO(), a2.getDADOSBASICOSDOLIVRO().getANOPRODUCAO());
					}
				});
			}
			
			return lista;
		} 
		return null;		
	}
	
	public List<CAPITULODELIVROPUBLICADO> getCAPITULODELIVROPUBLICADO() {
		if(curriculoVitae.getPRODUCAOBIBLIOGRAFICA() != null && curriculoVitae.getPRODUCAOBIBLIOGRAFICA().getLIVROSECAPITULOS() != null && 
				curriculoVitae.getPRODUCAOBIBLIOGRAFICA().getLIVROSECAPITULOS().getCAPITULOSDELIVROSPUBLICADOS() != null) {
			List<CAPITULODELIVROPUBLICADO> lista = curriculoVitae.getPRODUCAOBIBLIOGRAFICA().getLIVROSECAPITULOS().getCAPITULOSDELIVROSPUBLICADOS().getCAPITULODELIVROPUBLICADO();
			
			if(ValidatorUtil.isNotEmpty(lista)){
				Collections.sort((List<CAPITULODELIVROPUBLICADO>)lista, new Comparator<CAPITULODELIVROPUBLICADO>() {
					@Override
					public int compare(CAPITULODELIVROPUBLICADO a1, CAPITULODELIVROPUBLICADO a2) {
						return comparaAnos(a1.getDADOSBASICOSDOCAPITULO().getANOPRODUCAO(), a2.getDADOSBASICOSDOCAPITULO().getANOPRODUCAO());
					}
				});
			}
			
			return lista;
		}
		return null;		
	}
	
	public List<TRABALHOEMEVENTOS> getTRABALHOEMEVENTOS() {		
		if(curriculoVitae.getPRODUCAOBIBLIOGRAFICA() != null && curriculoVitae.getPRODUCAOBIBLIOGRAFICA().getTRABALHOSEMEVENTOS() != null) {
			List<TRABALHOEMEVENTOS> lista = curriculoVitae.getPRODUCAOBIBLIOGRAFICA().getTRABALHOSEMEVENTOS().getTRABALHOEMEVENTOS();
			
			if(ValidatorUtil.isNotEmpty(lista)){
				Collections.sort((List<TRABALHOEMEVENTOS>)lista, new Comparator<TRABALHOEMEVENTOS>() {
					@Override
					public int compare(TRABALHOEMEVENTOS a1, TRABALHOEMEVENTOS a2) {
						return comparaAnos(a1.getDADOSBASICOSDOTRABALHO().getANOPRODUCAO(), a2.getDADOSBASICOSDOTRABALHO().getANOPRODUCAO());
					}
				});
			}
			
			return lista;
		}
		return null;		
	}
	
	public List<TRABALHOEMEVENTOS> getTRABALHOEMEVENTOS(String natureza) {
		List<TRABALHOEMEVENTOS> lista = new ArrayList<TRABALHOEMEVENTOS>();
		
		if(curriculoVitae.getPRODUCAOBIBLIOGRAFICA() != null && curriculoVitae.getPRODUCAOBIBLIOGRAFICA().getTRABALHOSEMEVENTOS()!= null &&
				curriculoVitae.getPRODUCAOBIBLIOGRAFICA().getTRABALHOSEMEVENTOS().getTRABALHOEMEVENTOS() !=null) {
			
			for(TRABALHOEMEVENTOS t : curriculoVitae.getPRODUCAOBIBLIOGRAFICA().getTRABALHOSEMEVENTOS().getTRABALHOEMEVENTOS())
				if(t.getDADOSBASICOSDOTRABALHO().getNATUREZA().equals(natureza))
					lista.add(t);
			
			if(ValidatorUtil.isNotEmpty(lista)){
				Collections.sort((List<TRABALHOEMEVENTOS>)lista, new Comparator<TRABALHOEMEVENTOS>() {
					@Override
					public int compare(TRABALHOEMEVENTOS a1, TRABALHOEMEVENTOS a2) {
						return comparaAnos(a1.getDADOSBASICOSDOTRABALHO().getANOPRODUCAO(), a2.getDADOSBASICOSDOTRABALHO().getANOPRODUCAO());
					}
				});
			}
		}
		
		return lista;	
	}
	
	public List<APRESENTACAODETRABALHO> getAPRESENTACAODETRABALHO() {
		ArrayList<APRESENTACAODETRABALHO> lista = new ArrayList<APRESENTACAODETRABALHO>();
		
		if(curriculoVitae.getPRODUCAOTECNICA() !=null && curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA() !=null) {
			for(DEMAISTIPOSDEPRODUCAOTECNICA demaisProdTec : curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA())
				for(APRESENTACAODETRABALHO at : demaisProdTec.getAPRESENTACAODETRABALHO())
					lista.add(at);
						
			if(ValidatorUtil.isNotEmpty(lista)){
				Collections.sort((List<APRESENTACAODETRABALHO>)lista, new Comparator<APRESENTACAODETRABALHO>() {
					@Override
					public int compare(APRESENTACAODETRABALHO a1, APRESENTACAODETRABALHO a2) {
						return comparaAnos(a1.getDADOSBASICOSDAAPRESENTACAODETRABALHO().getANOPRODUCAO(), a2.getDADOSBASICOSDAAPRESENTACAODETRABALHO().getANOPRODUCAO());
					}
				});
			}
		}
		
		return lista;
	}
	
	public List<TRABALHOTECNICO> getTRABALHOTECNICO() {
		if(curriculoVitae.getPRODUCAOTECNICA() != null){
			List<TRABALHOTECNICO> lista = curriculoVitae.getPRODUCAOTECNICA().getTRABALHOTECNICO();
			
			if(ValidatorUtil.isNotEmpty(lista)){
				Collections.sort((List<TRABALHOTECNICO>)lista, new Comparator<TRABALHOTECNICO>() {
					@Override
					public int compare(TRABALHOTECNICO a1, TRABALHOTECNICO a2) {
						return comparaAnos(a1.getDADOSBASICOSDOTRABALHOTECNICO().getANOPRODUCAO(), a2.getDADOSBASICOSDOTRABALHOTECNICO().getANOPRODUCAO());
					}
				});
			}
			
			return lista;
		}
		return null;
	}
	
	public List<TRABALHOTECNICO> getTRABALHOTECNICO(String natureza) {
		List<TRABALHOTECNICO> lista = new ArrayList<TRABALHOTECNICO>();
		
		String[] tipos = natureza.split(";");		
		
		if(curriculoVitae.getPRODUCAOTECNICA() !=null && curriculoVitae.getPRODUCAOTECNICA().getTRABALHOTECNICO()!=null) {
			for(TRABALHOTECNICO t : curriculoVitae.getPRODUCAOTECNICA().getTRABALHOTECNICO() ) {
				String naturezaObj = t.getDADOSBASICOSDOTRABALHOTECNICO().getNATUREZA();			
				for(String n : tipos) {
					if(n.equals(naturezaObj)) {
						lista.add(t);
					}
				}			
			}
			
			if(ValidatorUtil.isNotEmpty(lista)){
				Collections.sort((List<TRABALHOTECNICO>)lista, new Comparator<TRABALHOTECNICO>() {
					@Override
					public int compare(TRABALHOTECNICO a1, TRABALHOTECNICO a2) {
						return comparaAnos(a1.getDADOSBASICOSDOTRABALHOTECNICO().getANOPRODUCAO(), a2.getDADOSBASICOSDOTRABALHOTECNICO().getANOPRODUCAO());
					}
				});
			}
		}	
		
		return lista;
	}
	
	public List<OUTRAPRODUCAOBIBLIOGRAFICA> getOUTRAPRODUCAOBIBLIOGRAFICA() {
		if(curriculoVitae.getPRODUCAOBIBLIOGRAFICA() !=null && curriculoVitae.getPRODUCAOBIBLIOGRAFICA().getDEMAISTIPOSDEPRODUCAOBIBLIOGRAFICA() !=null) {
			List<OUTRAPRODUCAOBIBLIOGRAFICA> lista = curriculoVitae.getPRODUCAOBIBLIOGRAFICA().getDEMAISTIPOSDEPRODUCAOBIBLIOGRAFICA().getOUTRAPRODUCAOBIBLIOGRAFICA();
			
			if(ValidatorUtil.isNotEmpty(lista)){
				Collections.sort((List<OUTRAPRODUCAOBIBLIOGRAFICA>)lista, new Comparator<OUTRAPRODUCAOBIBLIOGRAFICA>() {
					@Override
					public int compare(OUTRAPRODUCAOBIBLIOGRAFICA a1, OUTRAPRODUCAOBIBLIOGRAFICA a2) {
						return comparaAnos(a1.getDADOSBASICOSDEOUTRAPRODUCAO().getANOPRODUCAO(), a2.getDADOSBASICOSDEOUTRAPRODUCAO().getANOPRODUCAO());
					}
				});
			}
			
			return lista;
		}
		return null;		
	}
	
	public ENDERECOPROFISSIONAL getENDERECOPROFISSIONAL() {
		if(curriculoVitae.getDADOSGERAIS() !=null && curriculoVitae.getDADOSGERAIS().getENDERECO()!=null) {
			return curriculoVitae.getDADOSGERAIS().getENDERECO().getENDERECOPROFISSIONAL();
		}
		return null;
	}
	
	public String viewObj(Object obj) {
		String string = "";
		
		if( obj instanceof ARTIGOPUBLICADO ) {			
			ARTIGOPUBLICADO ap = (ARTIGOPUBLICADO)obj;			
			String tituloArt = ap.getDADOSBASICOSDOARTIGO().getNOMEPRODUCAO();
			String tituloPeriodRevista =ap.getDETALHAMENTODOARTIGO().getTITULODOPERIODICOOUREVISTA();
			String volume = ap.getDETALHAMENTODOARTIGO().getVOLUME();
			String paginaInicial = ap.getDETALHAMENTODOARTIGO().getPAGINAINICIAL();
			String paginaFinal = ap.getDETALHAMENTODOARTIGO().getPAGINAFINAL();
			String anoArtigo = ap.getDADOSBASICOSDOARTIGO().getANOPRODUCAO();		
			string = getAutoresString(ap.getAUTORES());			
			string = adicionarInformacao(string, ".", tituloArt);
			string = adicionarInformacao(string, ".", tituloPeriodRevista);
			string = adicionarInformacao(string, ".", "v. " + volume);
			string = adicionarInformacao(string, ".", "p. " + paginaInicial + "-" + paginaFinal);
			string = adicionarInformacao(string, ".", anoArtigo);
			
		} else if( obj instanceof LIVROPUBLICADOOUORGANIZADO)  {
			
			LIVROPUBLICADOOUORGANIZADO livro = (LIVROPUBLICADOOUORGANIZADO) obj;
			
			String titulo				= livro.getDADOSBASICOSDOLIVRO().getNOMEPRODUCAO();			
			String numPaginas 			= livro.getDETALHAMENTODOLIVRO().getNUMERODEPAGINAS();
			String cidadeEdicao 		= livro.getDETALHAMENTODOLIVRO().getCIDADEDAEDITORA();
			String editora 				= livro.getDETALHAMENTODOLIVRO().getNOMEDAEDITORA();
			String numEdicao 			= livro.getDETALHAMENTODOLIVRO().getNUMERODAEDICAOREVISAO();
			String ano 					= livro.getDADOSBASICOSDOLIVRO().getANOPRODUCAO();
			
			string = getAutoresString(livro.getAUTORES());			
			string = adicionarInformacao(string, ".", titulo);						
			string = adicionarInformacao(string, ".", numEdicao+" Ed.");
			string = adicionarInformacao(string, ".", cidadeEdicao+": " + editora);
			string = adicionarInformacao(string, ".", ano);
			string = adicionarInformacao(string, ".", numPaginas + "p.");	
			
		} else if(obj instanceof CAPITULODELIVROPUBLICADO) {
			
			CAPITULODELIVROPUBLICADO cap = (CAPITULODELIVROPUBLICADO) obj;
			
			String titulo 				= cap.getDADOSBASICOSDOCAPITULO().getNOMEPRODUCAO();			
			String paginaInicial		= cap.getDETALHAMENTODOCAPITULO().getPAGINAINICIAL();
			String paginaFinal			= cap.getDETALHAMENTODOCAPITULO().getPAGINAFINAL();
			String numEdicao 			= cap.getDETALHAMENTODOCAPITULO().getNUMERODAEDICAOREVISAO();
			String ano 					= cap.getDADOSBASICOSDOCAPITULO().getANOPRODUCAO();
			
			string = getAutoresString(cap.getAUTORES());			
			string = adicionarInformacao(string, ".", titulo);						
			string = adicionarInformacao(string, ".", numEdicao+" Ed.");			
			string = adicionarInformacao(string, ".", ano);
			string = adicionarInformacao(string, ".", "p. " + paginaInicial + "-" + paginaFinal);
			
		} else if(obj instanceof TRABALHOEMEVENTOS) {
			
			TRABALHOEMEVENTOS trabEvento = (TRABALHOEMEVENTOS) obj;
			
			String titulo 		= trabEvento.getDADOSBASICOSDOTRABALHO().getNOMEPRODUCAO();
			String natureza 	= trabEvento.getDADOSBASICOSDOTRABALHO().getNATUREZA();			
			String nomeEvento 	= trabEvento.getDETALHAMENTODOTRABALHO().getNOMEDOEVENTO();							
			String anoEvento 	= trabEvento.getDETALHAMENTODOTRABALHO().getANODEREALIZACAO();
			String cidadeEvento = trabEvento.getDETALHAMENTODOTRABALHO().getCIDADEDOEVENTO();
			String ano 			= trabEvento.getDADOSBASICOSDOTRABALHO().getANOPRODUCAO();
			
			string = getAutoresString(trabEvento.getAUTORES());			
			string = adicionarInformacao(string, ".", titulo);
			string = adicionarInformacao(string, ".", nomeEvento);			
			string = adicionarInformacao(string, ":", cidadeEvento);
			string = adicionarInformacao(string, ",", anoEvento);			
			string = adicionarInformacao(string, ".", "Ano da produção: "+ano);			
			
		} else if(obj instanceof APRESENTACAODETRABALHO) {
			
			APRESENTACAODETRABALHO at = (APRESENTACAODETRABALHO) obj;
			
			String titulo 		= at.getDADOSBASICOSDAAPRESENTACAODETRABALHO().getNOMEPRODUCAO();
			String natureza 	= at.getDADOSBASICOSDAAPRESENTACAODETRABALHO().getNATUREZA();													
			String ano 			= at.getDADOSBASICOSDAAPRESENTACAODETRABALHO().getANOPRODUCAO();
			
			string = getAutoresString(at.getAUTORES());			
			string = adicionarInformacao(string, ".", titulo);						
			string = adicionarInformacao(string, ".", "Ano da produção: "+ano);
			
		} else if(obj instanceof OUTRAPRODUCAOBIBLIOGRAFICA) {
			
			OUTRAPRODUCAOBIBLIOGRAFICA outroProducao = (OUTRAPRODUCAOBIBLIOGRAFICA) obj;
			
			String titulo 				= outroProducao.getDADOSBASICOSDEOUTRAPRODUCAO().getNOMEPRODUCAO();
			String natureza 			= outroProducao.getDADOSBASICOSDEOUTRAPRODUCAO().getNATUREZA();													
			String ano 					= outroProducao.getDADOSBASICOSDEOUTRAPRODUCAO().getANOPRODUCAO();
			
			string = getAutoresString(outroProducao.getAUTORES());			
			string = adicionarInformacao(string, ".", titulo);						
			string = adicionarInformacao(string, ".", ano);
			string = adicionarInformacao(string, ".", "("+natureza+")");
			
		} else if( obj instanceof TRABALHOTECNICO ) { 
			
			TRABALHOTECNICO t = (TRABALHOTECNICO) obj;			
			
			String titulo 	= t.getDADOSBASICOSDOTRABALHOTECNICO().getNOMEPRODUCAO();																
			String ano 		= t.getDADOSBASICOSDOTRABALHOTECNICO().getANOPRODUCAO();			
			String natureza	= t.getDADOSBASICOSDOTRABALHOTECNICO().getNATUREZA();
			
			string = getAutoresString(t.getAUTORES());			
			string = adicionarInformacao(string, ".", titulo);						
			string = adicionarInformacao(string, ".", ano);
			
		} else if( obj instanceof CARTAMAPAOUSIMILAR ) {
			
			CARTAMAPAOUSIMILAR aux = (CARTAMAPAOUSIMILAR) obj;			
			String titulo 				= aux.getDADOSBASICOSDECARTAMAPAOUSIMILAR().getNOMEPRODUCAO();
			String natureza 			= aux.getDADOSBASICOSDECARTAMAPAOUSIMILAR().getNATUREZA();													
			String ano 					= aux.getDADOSBASICOSDECARTAMAPAOUSIMILAR().getANOPRODUCAO();			
			
			string = getAutoresString(aux.getAUTORES());			
			string = adicionarInformacao(string, ".", titulo);						
			string = adicionarInformacao(string, ".", ano);
			string = adicionarInformacao(string, ".", "("+natureza+")");
			
		} else if( obj instanceof CURSODECURTADURACAOMINISTRADO ) {
			
			CURSODECURTADURACAOMINISTRADO aux = (CURSODECURTADURACAOMINISTRADO) obj;			
			String titulo 				= aux.getDADOSBASICOSDECURSOSCURTADURACAOMINISTRADO().getNOMEPRODUCAO();																
			String ano 					= aux.getDADOSBASICOSDECURSOSCURTADURACAOMINISTRADO().getANOPRODUCAO();			
			
			string = getAutoresString(aux.getAUTORES());			
			string = adicionarInformacao(string, ".", titulo);						
			string = adicionarInformacao(string, ".", ano);
			
		} else if( obj instanceof DESENVOLVIMENTODEMATERIALDIDATICOOUINSTRUCIONAL ) {
			
			DESENVOLVIMENTODEMATERIALDIDATICOOUINSTRUCIONAL aux = (DESENVOLVIMENTODEMATERIALDIDATICOOUINSTRUCIONAL) obj;			
			String titulo 				= aux.getDADOSBASICOSDOMATERIALDIDATICOOUINSTRUCIONAL().getNOMEPRODUCAO();
			String natureza 			= aux.getDADOSBASICOSDOMATERIALDIDATICOOUINSTRUCIONAL().getNATUREZA();													
			String ano 					= aux.getDADOSBASICOSDOMATERIALDIDATICOOUINSTRUCIONAL().getANOPRODUCAO();			
			
			string = getAutoresString(aux.getAUTORES());			
			string = adicionarInformacao(string, ".", titulo);						
			string = adicionarInformacao(string, ".", ano);
			string = adicionarInformacao(string, ".", "("+natureza+")");
			
		} else if( obj instanceof EDITORACAO ) {
			
			EDITORACAO aux = (EDITORACAO) obj;			
			String titulo 				= aux.getDADOSBASICOSDEEDITORACAO().getNOMEPRODUCAO();
			String natureza 			= aux.getDADOSBASICOSDEEDITORACAO().getNATUREZA();													
			String ano 					= aux.getDADOSBASICOSDEEDITORACAO().getANOPRODUCAO();			
			
			string = getAutoresString(aux.getAUTORES());			
			string = adicionarInformacao(string, ".", titulo);						
			string = adicionarInformacao(string, ".", ano);
			string = adicionarInformacao(string, ".", "("+natureza+")");
			
		} else if( obj instanceof MANUTENCAODEOBRAARTISTICA ) {
			
			MANUTENCAODEOBRAARTISTICA aux = (MANUTENCAODEOBRAARTISTICA) obj;			
			String titulo 				= aux.getDADOSBASICOSDEMANUTENCAODEOBRAARTISTICA().getNOMEPRODUCAO();
			String natureza 			= aux.getDADOSBASICOSDEMANUTENCAODEOBRAARTISTICA().getNATUREZA();													
			String ano 					= aux.getDADOSBASICOSDEMANUTENCAODEOBRAARTISTICA().getANOPRODUCAO();			
			
			string = getAutoresString(aux.getAUTORES());			
			string = adicionarInformacao(string, ".", titulo);						
			string = adicionarInformacao(string, ".", ano);
			string = adicionarInformacao(string, ".", "("+natureza+")");
			
		} else if( obj instanceof MAQUETE ) {
			
			MAQUETE aux = (MAQUETE) obj;			
			String titulo 				= aux.getDADOSBASICOSDAMAQUETE().getNOMEPRODUCAO();																
			String ano 					= aux.getDADOSBASICOSDAMAQUETE().getANOPRODUCAO();			
			
			string = getAutoresString(aux.getAUTORES());			
			string = adicionarInformacao(string, ".", titulo);						
			string = adicionarInformacao(string, ".", ano);
			
		} else if( obj instanceof ORGANIZACAODEEVENTO ) {
			
			ORGANIZACAODEEVENTO aux = (ORGANIZACAODEEVENTO) obj;			
			String titulo 				= aux.getDADOSBASICOSDAORGANIZACAODEEVENTO().getNOMEPRODUCAO();
			String natureza 			= aux.getDADOSBASICOSDAORGANIZACAODEEVENTO().getNATUREZA();													
			String ano 					= aux.getDADOSBASICOSDAORGANIZACAODEEVENTO().getANOPRODUCAO();			
			
			string = getAutoresString(aux.getAUTORES());			
			string = adicionarInformacao(string, ".", titulo);						
			string = adicionarInformacao(string, ".", ano);
			string = adicionarInformacao(string, ".", "("+natureza+")");
			
		} else if( obj instanceof PROGRAMADERADIOOUTV ) {
			
			PROGRAMADERADIOOUTV aux = (PROGRAMADERADIOOUTV) obj;			
			String titulo 				= aux.getDADOSBASICOSDOPROGRAMADERADIOOUTV().getNOMEPRODUCAO();
			String natureza 			= aux.getDADOSBASICOSDOPROGRAMADERADIOOUTV().getNATUREZA();													
			String ano 					= aux.getDADOSBASICOSDOPROGRAMADERADIOOUTV().getANOPRODUCAO();			
			
			string = getAutoresString(aux.getAUTORES());			
			string = adicionarInformacao(string, ".", titulo);						
			string = adicionarInformacao(string, ".", ano);
			string = adicionarInformacao(string, ".", "("+natureza+")");
			
		} else if( obj instanceof RELATORIODEPESQUISA ) {
			
			RELATORIODEPESQUISA aux = (RELATORIODEPESQUISA) obj;			
			String titulo 				= aux.getDADOSBASICOSDORELATORIODEPESQUISA().getNOMEPRODUCAO();																
			String ano 					= aux.getDADOSBASICOSDORELATORIODEPESQUISA().getANOPRODUCAO();			
			
			string = getAutoresString(aux.getAUTORES());			
			string = adicionarInformacao(string, ".", titulo);						
			string = adicionarInformacao(string, ".", ano);
			
		}else if( obj instanceof MIDIASOCIALWEBSITEBLOG ) {
			
			MIDIASOCIALWEBSITEBLOG aux = (MIDIASOCIALWEBSITEBLOG) obj;			
			String titulo 				= aux.getDADOSBASICOSDAMIDIASOCIALWEBSITEBLOG().getTITULO();
			String natureza 			= aux.getDADOSBASICOSDAMIDIASOCIALWEBSITEBLOG().getNATUREZA();													
			String ano 					= aux.getDADOSBASICOSDAMIDIASOCIALWEBSITEBLOG().getANO();			
			
			string = getAutoresString(aux.getAUTORES());			
			string = adicionarInformacao(string, ".", titulo);						
			string = adicionarInformacao(string, ".", ano);
			string = adicionarInformacao(string, ".", "("+natureza+")");
			
		} else if( obj instanceof OUTRAPRODUCAOTECNICA ) {
			
			OUTRAPRODUCAOTECNICA aux = (OUTRAPRODUCAOTECNICA) obj;			
			String titulo 				= aux.getDADOSBASICOSDEOUTRAPRODUCAOTECNICA().getNOMEPRODUCAO();
			String natureza 			= aux.getDADOSBASICOSDEOUTRAPRODUCAOTECNICA().getNATUREZA();													
			String ano 					= aux.getDADOSBASICOSDEOUTRAPRODUCAOTECNICA().getANOPRODUCAO();			
			
			string = getAutoresString(aux.getAUTORES());			
			string = adicionarInformacao(string, ".", titulo);						
			string = adicionarInformacao(string, ".", ano);
			string = adicionarInformacao(string, ".", "("+natureza+")");
			
		} else if(obj instanceof POSDOUTORADO) {
			
			POSDOUTORADO posdoutorado = (POSDOUTORADO) obj;								
			String nomeInstituicao 	 	= posdoutorado.getNOMEINSTITUICAO();
			String tituloTrab 	 		= posdoutorado.getTITULODOTRABALHO();					
			String nomeAgenciaFinanciadora	 = posdoutorado.getNOMEAGENCIA();
			String flagBolsa 	 		= posdoutorado.getFLAGBOLSA();			
			string = "Pós-Doutorado" + "<br/>";
			string += nomeInstituicao + "<br/>";			
			if(ValidatorUtil.isNotEmpty(nomeAgenciaFinanciadora)) {
				string += "Bolsista do(a): " + nomeAgenciaFinanciadora  + "<br/>";
			}		
			
			if(posdoutorado.getAREASDOCONHECIMENTO() != null) {
				String grandeAreaConhecimento1 = posdoutorado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO1() != null ? posdoutorado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO1().getNOMEGRANDEAREADOCONHECIMENTO() : "";
				String grandeAreaConhecimento2 = posdoutorado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO2() != null ? posdoutorado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO2().getNOMEGRANDEAREADOCONHECIMENTO() : "";
				String grandeAreaConhecimento3 = posdoutorado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO3() != null ? posdoutorado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO3().getNOMEGRANDEAREADOCONHECIMENTO() : "";
				
				string += "Grande área: " + grandeAreaConhecimento1;
				if(ValidatorUtil.isNotEmpty(grandeAreaConhecimento2)) {
					string = adicionarInformacao(string, ",", grandeAreaConhecimento2);
				}
				if(ValidatorUtil.isNotEmpty(grandeAreaConhecimento3)) {
					string = adicionarInformacao(string, ",", grandeAreaConhecimento3);
				}				
				string +="<br/>"; 
			}					
			
			if( posdoutorado.getSETORESDEATIVIDADE() !=null ) {
				String setorAtividade1 = posdoutorado.getSETORESDEATIVIDADE().getSETORDEATIVIDADE1();
				String setorAtividade2 = posdoutorado.getSETORESDEATIVIDADE().getSETORDEATIVIDADE2();
				String setorAtividade3 = posdoutorado.getSETORESDEATIVIDADE().getSETORDEATIVIDADE3();
				
				string += "Setor de Atividade: " + setorAtividade1;
				if(ValidatorUtil.isNotEmpty(setorAtividade2)) {
					string = adicionarInformacao(string, ",", setorAtividade2);
				}
				if(ValidatorUtil.isNotEmpty(setorAtividade3)) {
					string = adicionarInformacao(string, ",", setorAtividade3);
				}
				
				string +="<br/>";				
			}
			
		} else if(obj instanceof DOUTORADO) {			
			
			DOUTORADO doutorado = (DOUTORADO) obj;								
			String nomeInstituicao 	 	= doutorado.getNOMEINSTITUICAO();								
			String nomeAgenciaFinanciadora	 = doutorado.getNOMEAGENCIA();
			String flagBolsa 	 		= doutorado.getFLAGBOLSA();			
			string = "Doutorado" + "<br/>";
			string += nomeInstituicao + "<br/>";			
			if(ValidatorUtil.isNotEmpty(nomeAgenciaFinanciadora)) {
				string += "Bolsista do(a): " + nomeAgenciaFinanciadora  + "<br/>";
			}		
			
			if(doutorado.getAREASDOCONHECIMENTO() != null) {
				String grandeAreaConhecimento1 = doutorado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO1() != null ? doutorado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO1().getNOMEGRANDEAREADOCONHECIMENTO() : "";
				String grandeAreaConhecimento2 = doutorado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO2() != null ? doutorado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO2().getNOMEGRANDEAREADOCONHECIMENTO() : "";
				String grandeAreaConhecimento3 = doutorado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO3() != null ? doutorado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO3().getNOMEGRANDEAREADOCONHECIMENTO() : "";
				
				string += "Grande área: " + grandeAreaConhecimento1;
				if(ValidatorUtil.isNotEmpty(grandeAreaConhecimento2)) {
					string = adicionarInformacao(string, ",", grandeAreaConhecimento2);
				}
				if(ValidatorUtil.isNotEmpty(grandeAreaConhecimento3)) {
					string = adicionarInformacao(string, ",", grandeAreaConhecimento3);
				}				
				string +="<br/>"; 
			}					
			
			if( doutorado.getSETORESDEATIVIDADE() !=null ) {
				String setorAtividade1 = doutorado.getSETORESDEATIVIDADE().getSETORDEATIVIDADE1();
				String setorAtividade2 = doutorado.getSETORESDEATIVIDADE().getSETORDEATIVIDADE2();
				String setorAtividade3 = doutorado.getSETORESDEATIVIDADE().getSETORDEATIVIDADE3();
				
				string += "Setor de Atividade: " + setorAtividade1;
				if(ValidatorUtil.isNotEmpty(setorAtividade2)) {
					string = adicionarInformacao(string, ",", setorAtividade2);
				}
				if(ValidatorUtil.isNotEmpty(setorAtividade3)) {
					string = adicionarInformacao(string, ",", setorAtividade3);
				}
				
				string +="<br/>";				
			}
			
		} else if(obj instanceof MESTRADO) {			
			
			MESTRADO mestrado = (MESTRADO) obj;								
			String nomeInstituicao 	 	= mestrado.getNOMEINSTITUICAO();								
			String nomeAgenciaFinanciadora	 = mestrado.getNOMEAGENCIA();
			String flagBolsa 	 		= mestrado.getFLAGBOLSA();			
			string = "Mestrado" + "<br/>";
			string += nomeInstituicao + "<br/>";			
			if(ValidatorUtil.isNotEmpty(nomeAgenciaFinanciadora)) {
				string += "Bolsista do(a): " + nomeAgenciaFinanciadora  + "<br/>";
			}		
			
			if(mestrado.getAREASDOCONHECIMENTO() != null) {
				String grandeAreaConhecimento1 = mestrado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO1() != null ? mestrado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO1().getNOMEGRANDEAREADOCONHECIMENTO() : "";
				String grandeAreaConhecimento2 = mestrado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO2() != null ? mestrado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO2().getNOMEGRANDEAREADOCONHECIMENTO() : "";
				String grandeAreaConhecimento3 = mestrado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO3() != null ? mestrado.getAREASDOCONHECIMENTO().getAREADOCONHECIMENTO3().getNOMEGRANDEAREADOCONHECIMENTO() : "";
				
				string += "Grande área: " + grandeAreaConhecimento1;
				if(ValidatorUtil.isNotEmpty(grandeAreaConhecimento2)) {
					string = adicionarInformacao(string, ",", grandeAreaConhecimento2);
				}
				if(ValidatorUtil.isNotEmpty(grandeAreaConhecimento3)) {
					string = adicionarInformacao(string, ",", grandeAreaConhecimento3);
				}				
				string +="<br/>"; 
			}					
			
			if( mestrado.getSETORESDEATIVIDADE() !=null ) {
				String setorAtividade1 = mestrado.getSETORESDEATIVIDADE().getSETORDEATIVIDADE1();
				String setorAtividade2 = mestrado.getSETORESDEATIVIDADE().getSETORDEATIVIDADE2();
				String setorAtividade3 = mestrado.getSETORESDEATIVIDADE().getSETORDEATIVIDADE3();
				
				string += "Setor de Atividade: " + setorAtividade1;
				if(ValidatorUtil.isNotEmpty(setorAtividade2)) {
					string = adicionarInformacao(string, ",", setorAtividade2);
				}
				if(ValidatorUtil.isNotEmpty(setorAtividade3)) {
					string = adicionarInformacao(string, ",", setorAtividade3);
				}
				
				string +="<br/>";				
			}
			
		} else if(obj instanceof GRADUACAO) {			
			
			GRADUACAO graduacao = (GRADUACAO) obj;								
			String nomeInstituicao 	 	= graduacao.getNOMEINSTITUICAO();								
			String nomeAgenciaFinanciadora	 = graduacao.getNOMEAGENCIA();
			String flagBolsa 	 		= graduacao.getFLAGBOLSA();			
			String titulo 	 			= graduacao.getTITULODOTRABALHODECONCLUSAODECURSO();
			String nomeOrientador 	 			= graduacao.getNOMEDOORIENTADOR();
			string = "Graduação" + "<br/>";
			string += nomeInstituicao + "<br/>";			
			if(ValidatorUtil.isNotEmpty(nomeAgenciaFinanciadora)) {
				string += "Bolsista do(a): " + nomeAgenciaFinanciadora  + "<br/>";
			}
			
			if(ValidatorUtil.isNotEmpty(titulo)) {
				string += "Título: " + titulo  + "<br/>";
			}
			
			if(ValidatorUtil.isNotEmpty(nomeOrientador)) {
				string += "Orientador(a): " + nomeOrientador  + "<br/>";
			}
			
		} else if(obj instanceof VINCULOS) {
			//2003 - 2005	Vínculo: Estudante de Doutorado, Enquadramento Funcional: Bolsista, Carga horária: 0, Regime: Dedicação exclusiva.
			
			VINCULOS vinculo = (VINCULOS) obj;		
			
			String anoInicial = vinculo.getANOINICIO();
			String anoFinal = vinculo.getANOFIM();
			String enquadramento = vinculo.getENQUADRAMENTOFUNCIONAL();
			String tipoVinculo = vinculo.getTIPODEVINCULO();
			String ch = vinculo.getCARGAHORARIASEMANAL();
			
			string +=anoInicial + " - " + (ValidatorUtil.isEmpty(anoFinal) ? "Atual." : anoFinal + ".");
			string += " Vínculo: " + tipoVinculo + ", Enquadramento Funcional: " + enquadramento + ", Carga Horária: " + (ValidatorUtil.isEmpty(ch) ? "Não Informada." : ch);
			
		} else if(obj instanceof ENDERECOPROFISSIONAL) {
			
			ENDERECOPROFISSIONAL end = (ENDERECOPROFISSIONAL) obj;
			String nomeInstituicaoEmpresa = end.getNOMEINSTITUICAOEMPRESA();
			String nomeOrgao = end.getNOMEORGAO();
			String nomeUnidade = end.getNOMEUNIDADE();
			String logradouroComplemento = end.getNOMEUNIDADE();
			String pais = end.getPAIS();
			String uf = end.getUF();
			String cep = end.getCEP();
			String cidade = end.getCIDADE();
			String bairro = end.getBAIRRO();
			String ramal = end.getRAMAL();
			String homePage = end.getHOMEPAGE();
			String tel = end.getTELEFONE();
			
			if(ValidatorUtil.isEmpty(nomeInstituicaoEmpresa) && 	ValidatorUtil.isEmpty(nomeOrgao) &&	ValidatorUtil.isEmpty(nomeUnidade) && 
					ValidatorUtil.isEmpty(logradouroComplemento) &&	ValidatorUtil.isEmpty(pais) &&	ValidatorUtil.isEmpty(uf) &&
					ValidatorUtil.isEmpty(cep) &&	ValidatorUtil.isEmpty(cidade) && ValidatorUtil.isEmpty(bairro) &&
					ValidatorUtil.isEmpty(ramal) &&	ValidatorUtil.isEmpty(homePage) ) {
				string +="Nenhuma informação do endereço profissional foi fornecida.";					
			} else {				
				string =  "<b>Instituição</b>: " + (ValidatorUtil.isEmpty(nomeInstituicaoEmpresa) ? "Não informado." : nomeInstituicaoEmpresa + ". ") ;
				string += "<b>Orgão</b>: " + (ValidatorUtil.isEmpty(nomeOrgao) ? "Não informado." : nomeOrgao + ". ") ;				
				string += "<b>Unidade</b>: " + (ValidatorUtil.isEmpty(nomeUnidade) ? "Não informado.<br/>" : nomeUnidade + ". <br/>") ;				
				string += "<b>Bairro</b>: " + (ValidatorUtil.isEmpty(bairro) ? "Não informado.<br/>" : bairro + ". <br/>") ;
				string += "<b>CEP</b>: " + (ValidatorUtil.isEmpty(cep) ? "Não informado. " : cep + ". ") ;
				string += "<b>Cidade</b>: " + (ValidatorUtil.isEmpty(cidade) ? "Não informado. " : cidade + ". ") ;
				string += "<b>Estado</b>: " + (ValidatorUtil.isEmpty(uf) ? "Não informado. " : uf + "<br/>") ;				
				string += "<b>Pais</b>: " + (ValidatorUtil.isEmpty(pais) ? "Não informado. " : pais + "<br/>") ;
				string += "<b>Telefone</b>: " + (ValidatorUtil.isEmpty(tel) ? "Não informado. " : tel + "<br/>") ;
				string += "<b>Ramal</b>: " + (ValidatorUtil.isEmpty(ramal) ? "Não informado. " : ramal + "<br/>") ;
				string += "<b>URL da Homepage</b>: " + (ValidatorUtil.isEmpty(homePage) ? "Não informado. " : homePage + "<br/>") ;				
			}
		}
		
		return string;
	}
	
	private String adicionarInformacao(String stringoriginal, String separadoPor, String informacao) {
		if(ValidatorUtil.isNotEmpty(informacao)) {
			if(stringoriginal.endsWith(separadoPor)) {
				stringoriginal += " " + informacao;
			} else {
				stringoriginal += separadoPor+ " " + informacao;
			}
		}		
		return stringoriginal;
	}
	
	private String adicionarInformacaoComNovaLinha(String stringoriginal, String separadoPor, String informacao) {
		if(ValidatorUtil.isNotEmpty(informacao)) {
			if(stringoriginal.endsWith(separadoPor)) {
				stringoriginal += " " + informacao + "<br/>";
			} else {
				stringoriginal += separadoPor+ " " + informacao + "<br/>";
			}
		}		
		return stringoriginal;
	}
	
	private String getAutoresString(List<AUTORES> autores) {		
		String string = "";
		for(int i = 0; i < autores.size() ; i++) { 			
			String[] nomesCitacao = autores.get(i).getNOMEPARACITACAO().split(";");
			string += nomesCitacao[0];			
			if(i < autores.size()-1) {					
				string +="; ";					
			}			
		}
		return string;
	}
	
	public List<Object> getDEMAISTIPOSDEPRODUCAOTECNICA(String tipos) {		
		/*
		List<APRESENTACAODETRABALHO> apresentacaodetrabalho = new ArrayList<APRESENTACAODETRABALHO>();		
		for(DEMAISTIPOSDEPRODUCAOTECNICA demaisProdTecnica : curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()) {			
			for(APRESENTACAODETRABALHO obj : demaisProdTecnica.getAPRESENTACAODETRABALHO()) {
				apresentacaodetrabalho.add(obj);
			}
		}		
		*/
		
		List<CARTAMAPAOUSIMILAR> cartamapaousimilar = new ArrayList<CARTAMAPAOUSIMILAR>();		
		if(curriculoVitae.getPRODUCAOTECNICA()!=null && curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()!=null) {
			for(DEMAISTIPOSDEPRODUCAOTECNICA demaisProdTecnica : curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()) {
				if(ValidatorUtil.isNotEmpty(demaisProdTecnica.getCARTAMAPAOUSIMILAR())) {
					for(CARTAMAPAOUSIMILAR obj : demaisProdTecnica.getCARTAMAPAOUSIMILAR()) {
						cartamapaousimilar.add(obj);
					}
				}
			}
		}		
		
		List<CURSODECURTADURACAOMINISTRADO> cursodecurtaduracaoministrado = new ArrayList<CURSODECURTADURACAOMINISTRADO>();
		if(curriculoVitae.getPRODUCAOTECNICA()!=null && curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()!=null) {
			for(DEMAISTIPOSDEPRODUCAOTECNICA demaisProdTecnica : curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()) {
				if(ValidatorUtil.isNotEmpty(demaisProdTecnica.getCURSODECURTADURACAOMINISTRADO())) {
					for(CURSODECURTADURACAOMINISTRADO obj : demaisProdTecnica.getCURSODECURTADURACAOMINISTRADO()) {
						cursodecurtaduracaoministrado.add(obj);
					}
				}
			}
		}
		
		List<DESENVOLVIMENTODEMATERIALDIDATICOOUINSTRUCIONAL> desenvolvimentodematerialdidaticoouinstrucional = new ArrayList<DESENVOLVIMENTODEMATERIALDIDATICOOUINSTRUCIONAL>();
		
		if(curriculoVitae.getPRODUCAOTECNICA()!=null && curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()!=null) {
			for(DEMAISTIPOSDEPRODUCAOTECNICA demaisProdTecnica : curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()) {
				if(ValidatorUtil.isNotEmpty(demaisProdTecnica.getDESENVOLVIMENTODEMATERIALDIDATICOOUINSTRUCIONAL())) {
					for(DESENVOLVIMENTODEMATERIALDIDATICOOUINSTRUCIONAL obj : demaisProdTecnica.getDESENVOLVIMENTODEMATERIALDIDATICOOUINSTRUCIONAL()) {
						desenvolvimentodematerialdidaticoouinstrucional.add(obj);
					}
				}
			}
		}
		
		List<EDITORACAO> editoracao = new ArrayList<EDITORACAO>();
		if(curriculoVitae.getPRODUCAOTECNICA()!=null && curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()!=null) {
			for(DEMAISTIPOSDEPRODUCAOTECNICA demaisProdTecnica : curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()) {
				if(ValidatorUtil.isNotEmpty(demaisProdTecnica.getEDITORACAO())) {
					for(EDITORACAO obj : demaisProdTecnica.getEDITORACAO()) {
						editoracao.add(obj);
					}
				}
			}
		}
		
		List<MANUTENCAODEOBRAARTISTICA> manutencaodeobraartistica = new ArrayList<MANUTENCAODEOBRAARTISTICA>();
		if(curriculoVitae.getPRODUCAOTECNICA()!=null && curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()!=null) {
			for(DEMAISTIPOSDEPRODUCAOTECNICA demaisProdTecnica : curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()) {
				if(ValidatorUtil.isNotEmpty(demaisProdTecnica.getMANUTENCAODEOBRAARTISTICA())) {
					for(MANUTENCAODEOBRAARTISTICA obj : demaisProdTecnica.getMANUTENCAODEOBRAARTISTICA()) {
						manutencaodeobraartistica.add(obj);
					}
				}
			}
		}
		
		List<MAQUETE> maquete = new ArrayList<MAQUETE>();
		if(curriculoVitae.getPRODUCAOTECNICA()!=null && curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()!=null) {
			for(DEMAISTIPOSDEPRODUCAOTECNICA demaisProdTecnica : curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()) {
				if(ValidatorUtil.isNotEmpty(demaisProdTecnica.getMAQUETE())) {
					for(MAQUETE obj : demaisProdTecnica.getMAQUETE()) {
						maquete.add(obj);
					}
				}
			}
		}
		
		List<ORGANIZACAODEEVENTO> organizacaodeevento = new ArrayList<ORGANIZACAODEEVENTO>();
		if(curriculoVitae.getPRODUCAOTECNICA()!=null && curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()!=null) {
			for(DEMAISTIPOSDEPRODUCAOTECNICA demaisProdTecnica : curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()) {
				if(ValidatorUtil.isNotEmpty(demaisProdTecnica.getORGANIZACAODEEVENTO())) {
					for(ORGANIZACAODEEVENTO obj : demaisProdTecnica.getORGANIZACAODEEVENTO()) {
						organizacaodeevento.add(obj);
					}
				}
			}
		}
		
		List<PROGRAMADERADIOOUTV> programaderadiooutv = new ArrayList<PROGRAMADERADIOOUTV>();
		if(curriculoVitae.getPRODUCAOTECNICA()!=null && curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()!=null) {
			for(DEMAISTIPOSDEPRODUCAOTECNICA demaisProdTecnica : curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()) {
				if(ValidatorUtil.isNotEmpty(demaisProdTecnica.getPROGRAMADERADIOOUTV())) {
					for(PROGRAMADERADIOOUTV obj : demaisProdTecnica.getPROGRAMADERADIOOUTV()) {
						programaderadiooutv.add(obj);
					}
				}
			}		
		}
		
		List<RELATORIODEPESQUISA> relatoriodepesquisa = new ArrayList<RELATORIODEPESQUISA>();
		if(curriculoVitae.getPRODUCAOTECNICA()!=null && curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()!=null) {
			for(DEMAISTIPOSDEPRODUCAOTECNICA demaisProdTecnica : curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()) {
				if(ValidatorUtil.isNotEmpty(demaisProdTecnica.getRELATORIODEPESQUISA())) {
					for(RELATORIODEPESQUISA obj : demaisProdTecnica.getRELATORIODEPESQUISA()) {
						relatoriodepesquisa.add(obj);
					}
				}
			}
		}
		
		List<MIDIASOCIALWEBSITEBLOG> midiasocialwebsiteblog = new ArrayList<MIDIASOCIALWEBSITEBLOG>();		
		if(curriculoVitae.getPRODUCAOTECNICA()!=null && curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()!=null) {
			for(DEMAISTIPOSDEPRODUCAOTECNICA demaisProdTecnica : curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()) {
				if(ValidatorUtil.isNotEmpty(demaisProdTecnica.getMIDIASOCIALWEBSITEBLOG())) {
					for(MIDIASOCIALWEBSITEBLOG obj : demaisProdTecnica.getMIDIASOCIALWEBSITEBLOG()) {
						midiasocialwebsiteblog.add(obj);
					}
				}
			}
		}
		
		List<OUTRAPRODUCAOTECNICA> outraproducaotecnica = new ArrayList<OUTRAPRODUCAOTECNICA>();
		if(curriculoVitae.getPRODUCAOTECNICA()!=null && curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()!=null) {
			for(DEMAISTIPOSDEPRODUCAOTECNICA demaisProdTecnica : curriculoVitae.getPRODUCAOTECNICA().getDEMAISTIPOSDEPRODUCAOTECNICA()) {
				if(ValidatorUtil.isNotEmpty(demaisProdTecnica.getOUTRAPRODUCAOTECNICA())) {
					for(OUTRAPRODUCAOTECNICA obj : demaisProdTecnica.getOUTRAPRODUCAOTECNICA()) {
						outraproducaotecnica.add(obj);
					}
				}
			}
		}
		
		List<Object> objetos = new ArrayList<Object>();
		//objetos.addAll(apresentacaodetrabalho);		
		objetos.addAll(cartamapaousimilar);
		objetos.addAll(cursodecurtaduracaoministrado);
		objetos.addAll(desenvolvimentodematerialdidaticoouinstrucional);
		objetos.addAll(editoracao);
		objetos.addAll(manutencaodeobraartistica);
		objetos.addAll(maquete);
		objetos.addAll(organizacaodeevento);
		objetos.addAll(programaderadiooutv);
		objetos.addAll(relatoriodepesquisa);
		objetos.addAll(midiasocialwebsiteblog);
		objetos.addAll(outraproducaotecnica);
		
		return objetos;		
	}
	
	public boolean isMostrarProducoesBibliograficas() {
		if(	ValidatorUtil.isEmpty(getARTIGOPUBLICADO()) &&
		ValidatorUtil.isEmpty(getLIVROPUBLICADOOUORGANIZADO()) &&
		ValidatorUtil.isEmpty(getCAPITULODELIVROPUBLICADO()) &&
		ValidatorUtil.isEmpty(getTRABALHOEMEVENTOS("COMPLETO")) &&
		ValidatorUtil.isEmpty(getTRABALHOEMEVENTOS("RESUMO_EXPANDIDO")) &&
		ValidatorUtil.isEmpty(getTRABALHOEMEVENTOS("RESUMO")) &&
		ValidatorUtil.isEmpty(getAPRESENTACAODETRABALHO()) &&
		ValidatorUtil.isEmpty(getOUTRAPRODUCAOBIBLIOGRAFICA())) {
			return false;
		}
		
		return true;
	}
	
	public boolean isMostrarProducoesTecnicas() {
		if(ValidatorUtil.isEmpty(getTRABALHOTECNICO("CONSULTORIA;ASSESSORIA")) &&
		ValidatorUtil.isEmpty(getTRABALHOTECNICO("PARECER;OUTRA")) &&
		ValidatorUtil.isEmpty(getDEMAISTIPOSDEPRODUCAOTECNICA("TODAS"))
		) {
			return false;
		}
		return true;
	}
	
	public boolean isMostrarProducoes() {
		if(isMostrarProducoesBibliograficas() || isMostrarProducoesTecnicas()) {
			return true;
		}
		return false;
	}
	
	private int comparaAnos(String anoString1, String anoString2){
		int ano1 = (ValidatorUtil.isEmpty(anoString1) || !NumberUtils.isNumber(anoString1)) ? 0 : Integer.parseInt(anoString1);
		int ano2 = (ValidatorUtil.isEmpty(anoString2) || !NumberUtils.isNumber(anoString2)) ? 0 : Integer.parseInt(anoString2);
		
		if(ano1 < ano2) 
			return 1;
		else if(ano1 == ano2)
			return 0;
		else
			return -1;
	}
	
}