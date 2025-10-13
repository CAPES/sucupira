package br.gov.capes.sucupira.lattes.negocio;

import java.util.Date;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.lattes.dominio.SituacaoImportacaoLattes;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve as fases de eventos/áreas.
 *
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorSituacaoImportacaoLattes extends ProcessadorSucupira{
	
	private void atualizarSituacao(SituacaoImportacaoLattes situacao, long idTipoSituacao, UsuarioSucupira usuario) throws DAOException{
		if(ValidatorUtil.isNotEmpty(situacao)){
			getGenericDao().updateFields(SituacaoImportacaoLattes.class, situacao.getId(), new String[]{"tipo", "dhUltimaAlteracao", "dsUsuarioUltimaAlteracao"}, new Object[]{idTipoSituacao, new Date(), usuario.getLogin()});
		}else{
			situacao.setTipo(idTipoSituacao);
			situacao.setDhUltimaAlteracao(new Date());
			situacao.setDsUsuarioUltimaAlteracao(usuario.getLogin());
			save(situacao);
		}
	}
	
	public void atualizaSituacaoEmProcessamento(SituacaoImportacaoLattes situacao, UsuarioSucupira usuario) throws DAOException{
		atualizarSituacao(situacao, SituacaoImportacaoLattes.EM_PROCESSAMENTO, usuario);
	}
	
	public void atualizaSituacaoProcessado(SituacaoImportacaoLattes situacao, UsuarioSucupira usuario) throws DAOException{
		atualizarSituacao(situacao, SituacaoImportacaoLattes.PROCESSAMENTO_CONCLUIDO, usuario);
	}
	
	public void atualizaSituacaoErro(SituacaoImportacaoLattes situacao, UsuarioSucupira usuario) throws DAOException{
		atualizarSituacao(situacao, SituacaoImportacaoLattes.ERRO_PROCESSAMENTO, usuario);
	}
	
}