package br.gov.capes.sucupira.mobile.util;

import java.util.Date;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.mobile.dao.TokenAutenticacaoDao;
import br.gov.capes.sucupira.mobile.dominio.TokenAutenticacao;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * 
 * @author Thiago Adelino
 *
 */
public class TokenUtil {

	public static String gerarToken(UsuarioSucupira usuario){
		return SucupiraUtil.toMD5(usuario.getLogin()+new Date().getTime());
	}
	
	public static boolean isTokenValido(long idUsuario, String token, TokenAutenticacaoDao dao){
		TokenAutenticacao tokenAuth = dao.findTokenByUsuario(idUsuario, token);
		if (ValidatorUtil.isNotEmpty(tokenAuth)){
			Date dataLimite = CalendarUtil.decrementarDias(TokenAutenticacao.VALIDADE_TOKEN_DIAS);
			
			if (CalendarUtil.setHoraMinutos(dataLimite, "23:59").before(tokenAuth.getData()))
				return true;
			else
				return false;
		}
		
		return false;
	}
	
	public static boolean validaTokenUsuario(String header, TokenAutenticacaoDao dao, Long idUser){
		
		if ( header != null ) {
			String[] headers = header.split(":");
			String idUsuario = headers[0];
			String token = headers[1];
		
			if(!isTokenValido(Long.parseLong(idUsuario), token, dao)){
				return false;
			}
			if(!ValidatorUtil.isEmpty(idUser)){
				if(!idUser.equals(Long.parseLong(idUsuario))){
					return false;
				}
			}
		}else{
			return false;
		}
		return true;
	}
	
	public static Long getIdUsuarioByHeader(String header){
		
		if ( header != null ) {
			String[] headers = header.split(":");
			String token = headers[1];
		
			TokenAutenticacaoDao dao = BeanUtil.getBean(TokenAutenticacaoDao.class);
			TokenAutenticacao tokenAuth = dao.findUsuarioByToken(token);
			if(ValidatorUtil.isNotEmpty(tokenAuth))
				return tokenAuth.getIdUsuario();
		}
		
		return null;
	}
}
