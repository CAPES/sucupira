package br.gov.capes.sucupira.gestaoppg.solicitacoes.schedule;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.annotation.Resource;
import javax.ejb.Lock;
import javax.ejb.LockType;
import javax.ejb.Schedule;
import javax.ejb.SessionContext;
import javax.ejb.Singleton;
import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.dominio.Usuario;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPrincipal;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoAlteracaoCursoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorInicioFuncionamentoCurso;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorSolicitacaoAlteracaoProgCurso;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorScheduler;

/**
 * Schedule responsável por verificar se o programa existe na tabela de 
 * PROGRAMA_INSTITUICAO_ENSINO e nao existe na tabela PROGRAMA_IES_PRINCIPAL 
 * se nao existir ele grava na PROGRAMA_IES_PRINCIPAL
 * @author Udson Domingos da Silva
 */
@Singleton
public class IesPrincipalScheduler extends ProcessadorScheduler{

	@Inject
    private BoundSessionContext sessionContext;
	
	@Resource
	private SessionContext session;
	
	@Inject
	private ProgramaDao programaDao;
	
	
	private AtomicBoolean busy = new AtomicBoolean(false);
	
	@Schedule(hour="0", minute="5", persistent=false)
	@Lock(LockType.READ)
	public void run() {
	    if (!busy.compareAndSet(false, true)) {
	        return;
	    }
	    sessionContext.associate(new HashMap<String, Object>());
	    sessionContext.activate();

	    try {
	        List<ProgramaIesPrincipal> pPrincipals = programaDao.findExistePrograma(); 
	        if (pPrincipals != null && !pPrincipals.isEmpty()) {
	            for (ProgramaIesPrincipal principal : pPrincipals) {
	                try {
	                    genericDao.save(principal);
	                } catch (Exception e) {
	                  
	                    e.printStackTrace();
	                }
	            }
	        }
	    } catch (Exception e) {
	       
	        e.printStackTrace();
	    } finally {
	        busy.set(false);
	        sessionContext.invalidate();
	        sessionContext.deactivate();
	    }
	}

	
}
