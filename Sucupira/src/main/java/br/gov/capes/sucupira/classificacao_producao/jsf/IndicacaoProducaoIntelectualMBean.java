package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.io.IOException;

import javax.enterprise.context.ConversationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.helper.AutorizacaoHelper;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.sucupira.avaliacao.dominio.Recurso;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ConversationScoped
public class IndicacaoProducaoIntelectualMBean extends SucupiraMBean<Recurso> {
	
	private static final String COMPLEMENTO_URL = "/auth#access_token=%s&state=%s";
	public final static String PRODUCOES_PARA_CLASSIFICACAO = "/portal-coordenador/programa/:idPrograma/producoes-relevantes/:idIes";
	
	@Inject
	private PortalColetaOnlineMBean portalColetaMBean;

	@Inject
	private AutorizacaoHelper authHelper;

	public String inicia() throws NegocioException, IOException{
		ProgramaInstituicaoEnsinoAdapter programaIes = portalColetaMBean.getProgramaIes();
		if (ValidatorUtil.isEmpty(programaIes)
				|| ValidatorUtil.isEmpty(programaIes.getPrograma())
				|| ValidatorUtil.isEmpty(programaIes.getInstituicaoEnsino())) {
			throw new NegocioException("É necessário selecionar um Programa de Pós-Graduação para acessar a funcionalidade");
		}
		
		//redirectNovoPortalSucupira(getLinkProducoesParaClassificacao());
		
		String token = authHelper.getAccessToken(getCurrentSession(false));
		String url = ParametroHelper.getInstance().getParametro(ParametrosGerais.URL_NOVO_PORTAL_SUCUPIRA);
		url += COMPLEMENTO_URL;
		
		if (ValidatorUtil.isNotEmpty(getUsuarioLogado().getUsuarioLogado())) {
			url += "&logado_como=%s";
			return String.format(url,token,getLinkProducoesParaClassificacao(),getUsuarioLogado().getLogin());
		}
		return String.format(url,token,getLinkProducoesParaClassificacao());
	}
	
	private String getLinkProducoesParaClassificacao () {
		long idPrograma = portalColetaMBean.getProgramaIes().getPrograma().getId();
		long idIes = portalColetaMBean.getProgramaIes().getInstituicaoEnsino().getId();
		return PRODUCOES_PARA_CLASSIFICACAO.replace(":idPrograma", Long.toString(idPrograma)).replace(":idIes", Long.toString(idIes));
	}
	
}
