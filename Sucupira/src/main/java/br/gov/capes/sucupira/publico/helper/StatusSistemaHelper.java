package br.gov.capes.sucupira.publico.helper;

import java.net.HttpURLConnection;
import java.net.URL;

import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletRequest;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.dao.GenericPostgresDao;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.cliente.ServicoAutenticacao;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.services.ServicoDocumento;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.webservice.ServicoPeriodicos;
import br.gov.capes.sucupira.webservice.lattes.ServiceCurriculoLattes;
import br.gov.capes.sucupira.webservice.scpb.ScpbBolsaService;

public class StatusSistemaHelper {

	/**
	 * CPF utilizado para teste dos serviço de pessoas e Lattes. Esse é um CPF válido independente de ambiente.
	 */
	private static final String CPF = "05934513419";
	/**
	 * ISSN utilizado para teste dos serviço de periódicos. Esse é um ISSN válido independente de ambiente.
	 */
	private static final String ISSN = "05934513419";
	/**
	 * Extensão utilizado para teste dos serviço de documentos. Essa é uma extensão válido independente de ambiente.
	 */
	private static final String EXTENSAO = "pdf";
	
	public boolean isStatusOkBDOracle(){
		GenericDao genericDao = BeanUtil.getBean(GenericDao.class);
		if (genericDao.isBancoDisponivel())
			return true;
		return false;
	}

	public  boolean isStatusOkBDPostgres(){
		GenericPostgresDao genericDao = BeanUtil.getBean(GenericPostgresDao.class);
		if (genericDao.isBancoDisponivel())
			return true;
		return false;
	}
	
	public boolean isStatusOkCadastroPessoas(){
		try {
			BeanUtil.getBean(ServicoPessoa.class).carregarPessoaFisica(CPF, new PessoaFisica(), CPF);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}
	
	public boolean isStatusOkCadastroDocumentos(){
		try {
			BeanUtil.getBean(ServicoDocumento.class).existeExtensao(EXTENSAO);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}
	
	public boolean isStatusOkSSO(){
		URL url;
		HttpURLConnection con = null;
		try {
			ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
			HttpServletRequest req = (HttpServletRequest) externalContext.getRequest();
			
			String serverName = req.getServerName();
			String porta = req.getLocalPort()+"";
			
			String host = (req.isSecure()?"https":"http")+"://"+serverName+":"+porta+"/sso";
			url = new URL(host);
			con = (HttpURLConnection) url.openConnection();
			con.setRequestMethod("GET");
			if (con.getResponseCode() == 200){
				con.disconnect();
				return true;
			} else {
				throw new Exception("Status SSO para host "+host+" retornou "+con.getResponseCode());
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (con != null)
				con.disconnect();
		}
		return false;
	}
	
	public boolean isStatusOkPeriodicos(){
		try {
			BeanUtil.getBean(ServicoPeriodicos.class).buscarTitulo(ISSN);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}
	
	public boolean isStatusOkLattes(){
		try {
			BeanUtil.getBean(ServiceCurriculoLattes.class).getService().getIdentificadorCNPq(CPF);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}
	
	public boolean isStatusOkSeguranca(){
		try {
			BeanUtil.getBean(ServicoAutenticacao.class).getService().configuracaoGrupo(Grupo.GERENTE_DTI);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}
	
	public boolean isStatusOkSCPB(){
		try {
			String wsdl = ParametroHelper.getInstance().getParametro(ParametrosGerais.SCPB_SERVICE_WSDL);
			ScpbBolsaService bolsasService = new ScpbBolsaService(wsdl);
			bolsasService.getBolsasByIdentificadorRegistrado(CPF);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}
	
}
