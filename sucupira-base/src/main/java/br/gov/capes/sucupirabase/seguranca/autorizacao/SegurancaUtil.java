package br.gov.capes.sucupirabase.seguranca.autorizacao;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import br.gov.capes.arq.exceptions.SegurancaException;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Classe que representa as funções utilitárias de segurança
 * 
 * @author Gleydson
 *
 */
public class SegurancaUtil {
	
	private static Properties transacoes = new Properties();
    private static final Logger log = LoggerFactory.getLogger(SegurancaUtil.class);

    static {
        try (InputStream input = SegurancaUtil.class.getClassLoader().getResourceAsStream("transacoes.properties")) {
            if (input == null) {
                log.warn("Arquivo 'transacoes.properties' não encontrado no classpath.");
            } else {
                transacoes.load(input);
                log.info("Arquivo 'transacoes.properties' carregado com sucesso.");
            }
        } catch (IOException e) {
            log.error("Erro ao carregar 'transacoes.properties': {}", e.getMessage(), e);
        } catch (Exception e) {
            log.error("Erro inesperado ao inicializar propriedades de segurança.", e);
        }
    }
	
	/**
	 * Verifica se o usuário passado é válido. 
	 * @param usuarioLogado
	 */
	private static void validateUser(UsuarioSucupira usuarioLogado) {
		if(usuarioLogado == null)
			throw new SegurancaException("Não foi encontrado um usuário logado.");
	}
	
	/**
	 * Verifica se o usuário está autorizado a acessar uma determinada transação
	 * 
	 * @param operacao
	 * @return
	 */
	public static boolean isAutorizado(String operacao,UsuarioSucupira usuarioLogado) {
		validateUser(usuarioLogado);
		return usuarioLogado.getTransacao(operacao) != null;
	}
	
	/**
	 * Verifica se o usuário possui pelo menos uma das transações passadas
	 * @param usuarioLogado
	 * @param operacoes
	 */
	public static void checkTransaction(UsuarioSucupira usuarioLogado, String... operacoes){
		
		validateUser(usuarioLogado);
		
		boolean permitir = false;
		for(String operacao : operacoes) {
			if(usuarioLogado.getTransacao(operacao) != null){
				permitir = true;
				break;
			}
		}
		
		if(!permitir)
			throwPermissaoNegada();
	}
	
	/**
	 * Verifica se um usuário possui determinada transação
	 * @param operacao
	 * @param usuarioLogado
	 */
	public static void checkTransaction(String operacao, UsuarioSucupira usuarioLogado){
		validateUser(usuarioLogado);
		if(usuarioLogado.getTransacao(operacao) == null)
			throwPermissaoNegada();
	}
	
	/**
	 * Lança a exceção de permissão negada
	 */
	public static void throwPermissaoNegada(){
		throw new SegurancaException("O usuário não possui permissão para acessar esta operação.");
	}

	public static void main(String[] args) {
		System.out.println("Começou");
	}
}
