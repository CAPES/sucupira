package br.gov.capes.sucupirabase.seguranca.autorizacao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

/**
 * Managed-Bean chamado nas Views para verificar se o usuário possui permissão
 * para visualizar o link de chama da transação.
 *
 * @author Gleydson
 *
 */
@Named
@ApplicationScoped
public class SegurancaMBean extends AbstractSucupiraMBean{

	public boolean isAutorizado(String operacao) {
		// Verifica se o usuário logado tem permissão na operação passada
		return SegurancaUtil.isAutorizado(operacao,getUsuarioLogado());
	}
	
}