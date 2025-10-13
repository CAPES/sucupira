package br.gov.capes.sucupira.avaliacao.jsf.recurso;

import java.util.TreeMap;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.sucupira.avaliacao.dao.*;
import br.gov.capes.sucupira.avaliacao.dominio.*;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.pcn.dao.PropostaCursoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.mensagem.MensagemNegocioRecurso;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorRecurso;
import br.gov.capes.sucupirabase.jsf.componente.AbstractNavigationTabButtons;
import br.gov.capes.sucupirabase.jsf.componente.Tab;
import br.gov.capes.sucupirabase.jsf.componente.TabButtonMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

@Named
@ConversationScoped
public class ControladorManterRecursoMBean extends AbstractNavigationTabButtons<Recurso>{

	private static final String TRANSACAO = "gestaoRecurso_recursos_gerenciar";
	
	private static final String LISTAGEM = "/gestao_recursos/manutencaoRecurso/listagem";
	
	@EJB
	private ProcessadorRecurso processador;
	
	@Inject
	private RecursoDocumentoDao recursoDocumentoDao;
	
	@Inject
	private ArquivoMBean arquivoMBean;
	
	private TabButtonMBean mBean;
	
	private boolean alteracao;
	
	public void reset(){
		obj = null;
		alteracao = false;
		setMapaAbas(new TreeMap<Integer,Tab>());
	}
	
	private void adicionaAba(String titulo, boolean habilitada, Class<? extends TabButtonMBean> mbean){
		if (ValidatorUtil.isEmpty(mapaAbas))
			setMapaAbas(new TreeMap<Integer,Tab>());
		
		int index = 1;
		if (!getMapaAbas().keySet().isEmpty())
			index = getMapaAbas().lastKey() + 1;
		
		getMapaAbas().put(index, new Tab(titulo, habilitada, mbean));
	}
	
	public String iniciaCadastro(){
		
		reset();
		adicionaAba("Dados Gerais", true, ManterRecursoDadosGeraisMBean.class);
		adicionaAba("Documentos", true, ManterRecursoDocumentosMBean.class);
		adicionaAba("Parecer", true, ManterRecursoNotaParecerMBean.class);
		
		iniciarConversacao();
		return mudarAba(1, 1);
	}
	
	public String iniciaAlteracao(Recurso r) throws ServicoDocumentosException{
		reset();
		
		alteracao = true;
		
		r.setDocumentos(recursoDocumentoDao.findByRecurso(r.getId()));
		
		for (RecursoDocumento rd : r.getDocumentos()) {
			Arquivo a = arquivoMBean.getArquivo(rd.getIdDocumento());
			rd.setArquivo(a);
		}
		setObj(r);
		adicionaAba("Dados Gerais", true, ManterRecursoDadosGeraisMBean.class);
		adicionaAba("Documentos", true, ManterRecursoDocumentosMBean.class);
		adicionaAba("Parecer", true, ManterRecursoNotaParecerMBean.class);
		
		iniciarConversacao();
		return mudarAba(1, 1);
	}
	
	public String iniciaRemocao(Recurso r) throws Exception{
		checkTransacao(TRANSACAO);
		
		processador.remove(r);
		addMensagemInformacao("Recurso removido com sucesso.");
		
		BeanUtil.getBean(ConsultadorRecursoMBean.class).carregarDadosListagem();
		return null;
	}
	
	public String iniciaListagem(){
		iniciarConversacao();
		return redirect(LISTAGEM);
	}
	
	@Override
	public String mudarAba(int abaOrigem, int abaDestino){
		
		if (!mapaAbas.containsKey(abaDestino)) 
			return null;
		
		if (mBean != null){
			if (!mBean.valida())
				return null;
			mBean.carregaObj();
		}
		
		if (mapaAbas.containsKey(abaOrigem))
			((Tab) mapaAbas.get(abaOrigem)).setHabilitada(true);
		
		((Tab) mapaAbas.get(abaDestino)).setHabilitada(false);	
		
		mBean = BeanUtil.getBean(((Tab) mapaAbas.get(abaDestino)).getClassMBean());
		return mBean.iniciaAba();
	}

	@Override
	public String salvar(int abaAtual) throws ArqException {
		
		if (!mBean.valida())
			return null;
		
		mBean.carregaObj();
		
		processador.cadastra(obj);
		addMensagemInformacao(MensagemNegocioRecurso.MSG005.getMsg());
		return null;
	}

	@Override
	public String finalizar() throws ArqException {
		
		if (!mBean.valida()){
			return null;
		}
		
		mBean.carregaObj();
		processador.cadastra(getObj());
		processador.concluiCadastro(obj);
		
		if (alteracao)
			addMensagemInformacao(MensagemNegocioRecurso.MSG016.getMsg());
		else
			addMensagemInformacao(MensagemNegocioRecurso.MSG014.getMsg());
		
		BeanUtil.getBean(ConsultadorRecursoMBean.class).finalizarConversacao();
		finalizarConversacao();
		return getPaginaModuloAtual();
	}

	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}
}
