package br.gov.capes.sucupirabase.seguranca.autorizacao;

import java.util.Properties;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.seguranca.autenticacao.sp.Autorizador;
import br.gov.capes.seguranca.autenticacao.sp.InformacoesAutenticacao;
import br.gov.capes.seguranca.util.processos.Contexto;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.jsf.LoginMBean;
import br.gov.capes.sucupirabase.seguranca.jsf.PortaisMBean;

public class AutorizadorEntrada implements Autorizador{

	@Override
	public boolean autorizar(Contexto ctx) {
		try{
			LoginMBean loginMBean = BeanUtil.getBean(LoginMBean.class);
			Properties prop = (Properties) ctx.get("configuracoes");
			InformacoesAutenticacao info = ctx.get("informacoesAutenticacao");			
			HttpServletRequest req =(HttpServletRequest) ctx.get("request");
			HttpServletResponse resp =(HttpServletResponse) ctx.get("response");
			loginMBean.setUrlLogout(prop.getProperty("urlLogout"));
			loginMBean.logonSSO(req,resp, info.getIdentificador());		
			
			
			UsuarioSucupira usuario = (UsuarioSucupira) req.getSession().getAttribute("usuario");
			if( usuario == null || !usuario.isUsuario() || !usuario.isPossuiAcessoModulos() ) {				
				req.getSession().invalidate();
				resp.sendRedirect(req.getContextPath()+"/public/autorizacao_negada.xhtml");
				return false;
			}
			
			String url = req.getContextPath()+PortaisMBean.INDEX + ".xhtml";

			resp.sendRedirect(url);
			resp.flushBuffer();
			return true;
		}catch(Exception e){
			e.printStackTrace();
			return false;
		}
	}

}
